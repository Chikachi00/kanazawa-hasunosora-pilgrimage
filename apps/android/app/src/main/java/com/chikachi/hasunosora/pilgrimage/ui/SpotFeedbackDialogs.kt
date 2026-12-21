package com.chikachi.hasunosora.pilgrimage.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chikachi.hasunosora.pilgrimage.data.PilgrimageRepository
import com.chikachi.hasunosora.pilgrimage.data.SpotFeedbackItem
import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlinx.coroutines.launch

private val FEEDBACK_CATEGORIES = listOf(
    "closed_permanently" to "已停业/闭店",
    "hours_changed" to "营业时间/定休变动",
    "moved_or_coord" to "位置偏移/搬迁",
    "standee_changed" to "立牌/布置变动",
    "other" to "其他勘误"
)

private fun feedbackCategoryLabel(code: String): String =
    FEEDBACK_CATEGORIES.find { it.first == code }?.second ?: "其他勘误"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpotFeedbackSubmitDialog(
    spot: Spot,
    repository: PilgrimageRepository,
    strings: AppStrings = resolveAppStrings("auto"),
    onDismiss: () -> Unit
) {
    val fs = remember(strings.code) { strings.features() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedCategory by remember { mutableStateOf("hours_changed") }
    var detail by remember { mutableStateOf("") }
    var submitting by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(22.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = fs.feedbackTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = spot.localizedTitle(strings.code),
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FEEDBACK_CATEGORIES.forEach { (code, fallback) ->
                        val label = fs.feedbackCats[code] ?: fallback
                        val active = selectedCategory == code
                        Surface(
                            onClick = { selectedCategory = code },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) Color(0xFFFFF1F2) else Color(0xFFF8FAFC),
                            border = BorderStroke(
                                1.dp,
                                if (active) Color(0xFFE11D48) else Color(0xFFE2E8F0)
                            )
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) Color(0xFFBE123C) else Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 82.dp)
                            .padding(11.dp)
                    ) {
                        if (detail.isEmpty()) {
                            Text(
                                text = fs.feedbackPlaceholder,
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                        BasicTextField(
                            value = detail,
                            onValueChange = { detail = it },
                            textStyle = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, color = Color(0xFF0F172A)),
                            cursorBrush = SolidColor(Color(0xFFE11D48)),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (submitting) return@Button
                    submitting = true
                    scope.launch {
                        val res = repository.submitSpotFeedback(
                            spot = spot,
                            category = selectedCategory,
                            detail = detail.ifBlank { feedbackCategoryLabel(selectedCategory) }
                        )
                        submitting = false
                        res.onSuccess {
                            Toast.makeText(context, fs.feedbackSubmittedToast, Toast.LENGTH_LONG).show()
                            onDismiss()
                        }.onFailure { err ->
                            Toast.makeText(context, err.message ?: "Error", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                enabled = !submitting,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (submitting) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text(fs.feedbackSubmitBtn, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelBtn, color = Color(0xFF64748B))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminFeedbackReviewSheet(
    repository: PilgrimageRepository,
    strings: AppStrings = resolveAppStrings("auto"),
    onJumpToSpotId: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val fs = remember(strings.code) { strings.features() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var loading by remember { mutableStateOf(true) }
    var reports by remember { mutableStateOf<List<SpotFeedbackItem>>(emptyList()) }
    var busyId by remember { mutableStateOf<String?>(null) }

    fun reload() {
        loading = true
        scope.launch {
            reports = repository.listSpotFeedbackWithAutoRefresh().getOrDefault(emptyList())
            loading = false
        }
    }

    LaunchedEffect(Unit) { reload() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF6F5F2),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val pendingCount = reports.count { it.status == "pending" }
            Column {
                Text(
                    text = fs.feedbackReviewTitle,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "${fs.feedbackReviewHint} ($pendingCount)",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }

            if (loading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFFE11D48), strokeWidth = 2.5.dp)
                }
            } else if (reports.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(fs.feedbackEmpty, fontSize = 13.sp, color = Color(0xFF94A3B8))
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFEAECEF)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                ) {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(reports, key = { it.id }) { item ->
                            val isPending = item.status == "pending"
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onDismiss()
                                        onJumpToSpotId(item.spotId)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.spotName.ifBlank { item.spotId },
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = when (item.status) {
                                            "pending" -> Color(0xFFFEF3C7)
                                            "resolved" -> Color(0xFFECFDF5)
                                            else -> Color(0xFFF1F5F9)
                                        }
                                    ) {
                                        Text(
                                            text = when (item.status) {
                                                "pending" -> "待处理"
                                                "resolved" -> "已采纳"
                                                else -> "已忽略"
                                            },
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (item.status) {
                                                "pending" -> Color(0xFFB45309)
                                                "resolved" -> Color(0xFF059669)
                                                else -> Color(0xFF64748B)
                                            },
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "[${feedbackCategoryLabel(item.category)}] ${item.detail}",
                                    fontSize = 12.5.sp,
                                    color = Color(0xFF334155),
                                    lineHeight = 18.sp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.reporterName.ifBlank { "旅人" }} · ${item.createdAt.take(10)}",
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF94A3B8)
                                    )

                                    if (isPending) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Surface(
                                                onClick = {
                                                    if (busyId != null) return@Surface
                                                    busyId = item.id
                                                    scope.launch {
                                                        repository.resolveSpotFeedbackWithAutoRefresh(item.id, "dismissed")
                                                            .onSuccess {
                                                                reports = reports.map {
                                                                    if (it.id == item.id) it.copy(status = "dismissed") else it
                                                                }
                                                            }
                                                            .onFailure { Toast.makeText(context, it.message ?: "操作失败", Toast.LENGTH_SHORT).show() }
                                                        busyId = null
                                                    }
                                                },
                                                shape = RoundedCornerShape(999.dp),
                                                color = Color(0xFFF1F5F9)
                                            ) {
                                                Text(
                                                    text = "忽略",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF64748B),
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            Surface(
                                                onClick = {
                                                    if (busyId != null) return@Surface
                                                    busyId = item.id
                                                    scope.launch {
                                                        repository.resolveSpotFeedbackWithAutoRefresh(item.id, "resolved")
                                                            .onSuccess {
                                                                reports = reports.map {
                                                                    if (it.id == item.id) it.copy(status = "resolved") else it
                                                                }
                                                                Toast.makeText(context, "已标记为采纳处理", Toast.LENGTH_SHORT).show()
                                                            }
                                                            .onFailure { Toast.makeText(context, it.message ?: "操作失败", Toast.LENGTH_SHORT).show() }
                                                        busyId = null
                                                    }
                                                },
                                                shape = RoundedCornerShape(999.dp),
                                                color = Color(0xFFE11D48)
                                            ) {
                                                Text(
                                                    text = "已采纳",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = Color(0xFFF1F5F9),
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
