package com.chikachi.hasunosora.pilgrimage.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chikachi.hasunosora.pilgrimage.R
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot

@Composable
fun FavoritesTabScreen(
    allSpots: List<Spot>,
    categoryMap: Map<String, CategoryConfig>,
    favoriteIds: Set<String>,
    checkedIds: Set<String>,
    onJumpToSpotOnMap: (Spot) -> Unit,
    onNavigateSpot: (Spot) -> Unit,
    onGoExploreMap: () -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var mode by remember { mutableStateOf(0) } // 0 = 想去, 1 = 已打卡
    var menuOpen by remember { mutableStateOf(false) }

    val displayedSpots = remember(allSpots, favoriteIds, checkedIds, mode) {
        if (mode == 0) {
            allSpots.filter { favoriteIds.contains(it.id) }
        } else {
            allSpots.filter { checkedIds.contains(it.id) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        // Header row: Bold "收藏" + "..." menu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "收藏",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A)
            )
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreHoriz,
                        contentDescription = "更多选项",
                        tint = Color(0xFF0F172A)
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                "去金泽地图探索",
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A)
                            )
                        },
                        onClick = {
                            menuOpen = false
                            onGoExploreMap()
                        }
                    )
                }
            }
        }

        // Clean 2-tab underline bar (matching clean reference style)
        Row(modifier = Modifier.fillMaxWidth()) {
            val tabs = listOf(
                "想去" to favoriteIds.size,
                "已打卡" to checkedIds.size
            )
            tabs.forEachIndexed { index, (label, count) ->
                val selected = mode == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { mode = index }
                        .padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (count > 0) "$label ($count)" else label,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Color(0xFFE11D48) else Color(0xFF64748B)
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) Color(0xFFE11D48) else Color.Transparent)
                    )
                }
            }
        }

        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

        if (displayedSpots.isEmpty()) {
            // Centered Empty State with Hasunosora Chibi Illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 96.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.empty_hasunosora_chibi),
                        contentDescription = "莲之空 Q 版等待插画",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(196.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (mode == 0) "还没有收藏巡礼点" else "还没有打卡记录",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(Modifier.height(18.dp))
                    OutlinedButton(
                        onClick = onGoExploreMap,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = Color(0xFF1E293B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "去金泽探索",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1E293B)
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFFFAFAFA))
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 110.dp)
            ) {
                items(displayedSpots, key = { it.id }) { spot ->
                    val cat = categoryMap[spot.sourceTag]
                    val placeEmoji = PLACE_TYPE_EMOJIS[spot.placeType]?.second ?: "📍"

                    Surface(
                        onClick = { onJumpToSpotOnMap(spot) },
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RemoteThumbnailImage(
                                url = spot.image,
                                placeholderColor = parseColorSafe(cat?.placeholderColor ?: "#9F5D6E"),
                                maxDim = 240,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                Text(text = placeEmoji, fontSize = 20.sp)
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(parseColorSafe(cat?.color ?: "#E11D48"))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = cat?.short ?: "",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = spot.nameZh.ifBlank { spot.nameJa },
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF0F172A),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = spot.nameJa,
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!spot.hours.isNullOrBlank()) {
                                    Text(
                                        text = spot.hours,
                                        fontSize = 11.sp,
                                        color = Color(0xFF94A3B8),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            IconButton(onClick = { onJumpToSpotOnMap(spot) }) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "在地图查看",
                                    tint = Color(0xFF475569),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(onClick = { onNavigateSpot(spot) }) {
                                Icon(
                                    imageVector = Icons.Default.Navigation,
                                    contentDescription = "导航",
                                    tint = Color(0xFFE11D48),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun parseColorSafe(hex: String): Color =
    try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Exception) {
        Color(0xFFE11D48)
    }
