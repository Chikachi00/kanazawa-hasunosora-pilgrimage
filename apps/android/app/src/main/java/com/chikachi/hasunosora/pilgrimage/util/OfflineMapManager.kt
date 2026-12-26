package com.chikachi.hasunosora.pilgrimage.util

import android.content.Context
import com.chikachi.hasunosora.pilgrimage.ui.BasemapStyles
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineRegionError
import org.maplibre.android.offline.OfflineRegionStatus
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition

sealed class OfflineMapState {
    data object NotDownloaded : OfflineMapState()
    data class Downloading(val progressPct: Int, val sizeMb: Float) : OfflineMapState()
    data class Downloaded(val sizeMb: Float) : OfflineMapState()
    data class Error(val message: String) : OfflineMapState()
}

object OfflineMapManager {
    private const val REGION_METADATA_KEY = "hasutabi_kanazawa_liberty_v1"

    private val _state = MutableStateFlow<OfflineMapState>(OfflineMapState.NotDownloaded)
    val state: StateFlow<OfflineMapState> = _state.asStateFlow()

    @Volatile
    private var activeRegion: OfflineRegion? = null

    fun refreshStatus(context: Context) {
        val manager = runCatching { OfflineManager.getInstance(context.applicationContext) }.getOrNull()
            ?: return
        manager.listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
            override fun onList(offlineRegions: Array<OfflineRegion>?) {
                val matched = offlineRegions?.firstOrNull { region ->
                    runCatching { String(region.metadata, Charsets.UTF_8) }.getOrNull() == REGION_METADATA_KEY
                }
                if (matched == null) {
                    activeRegion = null
                    if (_state.value !is OfflineMapState.Downloading) {
                        _state.value = OfflineMapState.NotDownloaded
                    }
                    return
                }
                activeRegion = matched
                matched.getStatus(object : OfflineRegion.OfflineRegionStatusCallback {
                    override fun onStatus(status: OfflineRegionStatus?) {
                        if (status == null) return
                        val mb = status.completedResourceSize / (1024f * 1024f)
                        if (status.isComplete) {
                            _state.value = OfflineMapState.Downloaded(mb)
                        } else if (status.downloadState == OfflineRegion.STATE_ACTIVE) {
                            val pct = if (status.requiredResourceCount > 0) {
                                ((status.completedResourceCount * 100.0) / status.requiredResourceCount)
                                    .toInt().coerceIn(0, 99)
                            } else 0
                            _state.value = OfflineMapState.Downloading(pct, mb)
                            attachObserver(matched)
                        } else {
                            _state.value = OfflineMapState.NotDownloaded
                        }
                    }

                    override fun onError(error: String?) {
                        _state.value = OfflineMapState.Error(error ?: "读取离线地图状态失败")
                    }
                })
            }

            override fun onError(error: String) {
                // Keep existing state quietly
            }
        })
    }

    fun downloadKanazawaPack(context: Context) {
        if (_state.value is OfflineMapState.Downloading || _state.value is OfflineMapState.Downloaded) return
        val appCtx = context.applicationContext
        val manager = runCatching { OfflineManager.getInstance(appCtx) }.getOrElse {
            _state.value = OfflineMapState.Error("地图引擎尚未就绪")
            return
        }
        _state.value = OfflineMapState.Downloading(0, 0f)

        val existing = activeRegion
        if (existing != null) {
            attachObserver(existing)
            existing.setDownloadState(OfflineRegion.STATE_ACTIVE)
            return
        }

        // Kanazawa core pilgrimage area (Station, Kenrokuen, Higashi Chaya, Omicho, Utatsuyama, Korinbo, Katamachi)
        val bounds = LatLngBounds.Builder()
            .include(LatLng(36.618, 136.730))
            .include(LatLng(36.505, 136.590))
            .build()

        val definition = OfflineTilePyramidRegionDefinition(
            BasemapStyles.LIBERTY_URL,
            bounds,
            11.0,
            16.0,
            appCtx.resources.displayMetrics.density
        )
        val metadata = REGION_METADATA_KEY.toByteArray(Charsets.UTF_8)

        manager.createOfflineRegion(
            definition,
            metadata,
            object : OfflineManager.CreateOfflineRegionCallback {
                override fun onCreate(offlineRegion: OfflineRegion) {
                    activeRegion = offlineRegion
                    attachObserver(offlineRegion)
                    offlineRegion.setDownloadState(OfflineRegion.STATE_ACTIVE)
                }

                override fun onError(error: String) {
                    _state.value = OfflineMapState.Error("创建离线包失败：$error")
                }
            }
        )
    }

    fun deleteKanazawaPack(context: Context) {
        val manager = runCatching { OfflineManager.getInstance(context.applicationContext) }.getOrNull()
            ?: return
        manager.listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
            override fun onList(offlineRegions: Array<OfflineRegion>?) {
                val targets = offlineRegions?.filter {
                    runCatching { String(it.metadata, Charsets.UTF_8) }.getOrNull() == REGION_METADATA_KEY
                }.orEmpty()
                if (targets.isEmpty()) {
                    activeRegion = null
                    _state.value = OfflineMapState.NotDownloaded
                    return
                }
                val remaining = java.util.concurrent.atomic.AtomicInteger(targets.size)
                val hadError = java.util.concurrent.atomic.AtomicBoolean(false)
                targets.forEach { region ->
                    region.setDownloadState(OfflineRegion.STATE_INACTIVE)
                    region.delete(object : OfflineRegion.OfflineRegionDeleteCallback {
                        override fun onDelete() {
                            if (remaining.decrementAndGet() == 0 && !hadError.get()) {
                                activeRegion = null
                                _state.value = OfflineMapState.NotDownloaded
                            }
                        }

                        override fun onError(error: String) {
                            hadError.set(true)
                            _state.value = OfflineMapState.Error("清理失败：$error")
                        }
                    })
                }
            }

            override fun onError(error: String) {
                _state.value = OfflineMapState.Error("清理失败：$error")
            }
        })
    }

    private fun attachObserver(region: OfflineRegion) {
        region.setObserver(object : OfflineRegion.OfflineRegionObserver {
            override fun onStatusChanged(status: OfflineRegionStatus) {
                val mb = status.completedResourceSize / (1024f * 1024f)
                if (status.isComplete) {
                    region.setDownloadState(OfflineRegion.STATE_INACTIVE)
                    _state.value = OfflineMapState.Downloaded(mb)
                } else {
                    val pct = if (status.requiredResourceCount > 0) {
                        ((status.completedResourceCount * 100.0) / status.requiredResourceCount)
                            .toInt().coerceIn(0, 99)
                    } else 0
                    _state.value = OfflineMapState.Downloading(pct, mb)
                }
            }

            override fun onError(error: OfflineRegionError) {
                _state.value = OfflineMapState.Error(error.message.ifBlank { error.reason })
            }

            override fun mapboxTileCountLimitExceeded(limit: Long) {
                _state.value = OfflineMapState.Error("离线瓦片超出上限 ($limit)")
            }
        })
    }
}
