package com.chikachi.hasunosora.pilgrimage.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chikachi.hasunosora.pilgrimage.data.AppVersionInfo
import com.chikachi.hasunosora.pilgrimage.data.BUILTIN_CHANGELOG

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProfileChangelogSheet(
    latestVersionInfo: AppVersionInfo?,
    installedVersionName: String,
    installedVersionCode: Int,
    onDismiss: () -> Unit
) {
    val changelogSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val entries = remember(latestVersionInfo) {
        latestVersionInfo?.changelog?.takeIf { it.isNotEmpty() } ?: BUILTIN_CHANGELOG
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = changelogSheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "更新日志",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "当前 v$installedVersionName (Build $installedVersionCode)",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            entries.forEachIndexed { idx, entry ->
                val isCurrent = entry.version.removePrefix("v") == installedVersionName || idx == 0
                val isLast = idx == entries.lastIndex

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(16.dp)
                    ) {
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 12.dp else 10.dp)
                                .clip(CircleShape)
                                .background(if (isCurrent) Color(0xFFFFE4E6) else Color.White)
                                .border(
                                    width = 2.5.dp,
                                    color = if (isCurrent) Color(0xFFE11D48) else Color(0xFFCBD5E1),
                                    shape = CircleShape
                                )
                        )
                        if (!isLast) {
                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height((entry.items.size * 24 + 26).dp)
                                    .background(Color(0xFFE2E8F0))
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = if (isLast) 4.dp else 18.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    text = entry.version,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A)
                                )
                                if (entry.version.removePrefix("v") == installedVersionName) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFFFFF1F2)
                                    ) {
                                        Text(
                                            text = "当前版本",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFBE123C),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (entry.date.isNotBlank()) {
                                Text(
                                    text = entry.date,
                                    fontSize = 11.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            }
                        }

                        entry.items.forEach { line ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(7.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 7.dp)
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(if (isCurrent) Color(0xFFE11D48) else Color(0xFFCBD5E1))
                                )
                                Text(
                                    text = line,
                                    fontSize = 12.5.sp,
                                    color = Color(0xFF475569),
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
