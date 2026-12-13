package com.chikachi.hasunosora.pilgrimage.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chikachi.hasunosora.pilgrimage.data.AuthSession
import com.chikachi.hasunosora.pilgrimage.data.LocalProfile
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import java.util.Calendar

@Composable
fun ProfileTabScreen(
    profile: LocalProfile,
    authSession: AuthSession?,
    adminRole: String?,
    localePref: String,
    strings: AppStrings,
    allSpots: List<Spot>,
    categories: List<CategoryConfig>,
    checkedIds: Set<String>,
    favoriteIds: Set<String>,
    onChangeLocale: (String) -> Unit,
    onSaveProfile: (nickname: String, handle: String, avatarUrl: String) -> Unit,
    onGoogleLogin: () -> Unit,
    onEmailMagicLink: (String) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onJumpToCategoryOnMap: (String) -> Unit,
    onGoKanazawaMap: () -> Unit,
    onCheckTodayClosedOnMap: (String) -> Unit
) {
    var editingProfile by remember { mutableStateOf(false) }
    var draftName by remember(profile.nickname) { mutableStateOf(profile.nickname) }
    var draftHandle by remember(profile.handle) { mutableStateOf(profile.handle) }
    var draftAvatar by remember(profile.avatarUrl) { mutableStateOf(profile.avatarUrl) }
    var showEmailDialog by remember { mutableStateOf(false) }
    var emailDraft by remember { mutableStateOf("") }

    val effectiveAvatarUrl = profile.avatarUrl.ifBlank { authSession?.googleAvatarUrl ?: "" }
    var avatarBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(effectiveAvatarUrl) {
        if (effectiveAvatarUrl.isBlank()) {
            avatarBitmap = null
            return@LaunchedEffect
        }
        avatarBitmap = withContext(Dispatchers.IO) {
            runCatching {
                URL(effectiveAvatarUrl).openStream().use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    val unlockedCategoriesCount = remember(allSpots, checkedIds, categories) {
        categories.count { cat ->
            allSpots.any { it.sourceTag == cat.id && checkedIds.contains(it.id) }
        }
    }

    val totalProgress = remember(allSpots, checkedIds) {
        if (allSpots.isEmpty()) 0f else checkedIds.size.toFloat() / allSpots.size
    }

    val todayCode = remember {
        when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            else -> "Sun"
        }
    }
    val todayLabel = remember(todayCode) {
        WEEKDAY_OPTIONS.find { it.first == todayCode }?.second ?: "今日"
    }
    val closedTodayCount = remember(allSpots, todayCode) {
        allSpots.count { it.regionId == "kanazawa" && it.closedDays.contains(todayCode) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F7F5))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 115.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        // Profile Header (Avatar + Nickname + Custom ID)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clickable {
                        draftName = profile.nickname
                        draftHandle = profile.handle
                        draftAvatar = effectiveAvatarUrl
                        editingProfile = true
                    }
            ) {
                val isAdmin = adminRole != null
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .then(
                            if (isAdmin) {
                                Modifier.border(
                                    width = 2.5.dp,
                                    brush = Brush.sweepGradient(
                                        listOf(
                                            Color(0xFFE11D48),
                                            Color(0xFFF59E0B),
                                            Color(0xFFEC4899),
                                            Color(0xFF8B5CF6),
                                            Color(0xFFE11D48)
                                        )
                                    ),
                                    shape = CircleShape
                                )
                            } else {
                                Modifier.border(2.dp, Color.White, CircleShape)
                            }
                        )
                        .padding(if (isAdmin) 2.5.dp else 0.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFE11D48), Color(0xFFFB7185))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = avatarBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "用户头像",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = "蓮",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE2E8F0), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "修改头像",
                        tint = Color(0xFF475569),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        draftName = profile.nickname
                        draftHandle = profile.handle
                        draftAvatar = effectiveAvatarUrl
                        editingProfile = true
                    }
                ) {
                    Text(
                        text = profile.nickname,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    if (adminRole != null) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFBE123C), Color(0xFFE11D48), Color(0xFFD97706))
                                    )
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (adminRole == "owner") "✦ 开发者" else "✦ 协作者",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "编辑资料",
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (profile.handle.isNotBlank()) "ID @${profile.handle}" else "点击设置个人 ID 与头像",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }
        }

        // Bold Stats Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(26.dp)
        ) {
            StatNumberItem(value = checkedIds.size.toString(), label = strings.statChecked)
            StatNumberItem(value = favoriteIds.size.toString(), label = strings.statFavorites)
            StatNumberItem(value = "$unlockedCategoriesCount/${categories.size}", label = strings.statCategories)
        }

        // Cloud Account Sync Card (Google & Email One-Click Login via Supabase)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = null,
                        tint = if (authSession != null) Color(0xFF10B981) else Color(0xFFE11D48),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (authSession != null) "云端账号已同步" else "云端同步（Web & Android）",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }

                if (authSession != null) {
                    Text(
                        text = authSession.email.ifBlank { authSession.userId },
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onSyncNow,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A))
                        ) {
                            Text("立即同步", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("退出登录", fontSize = 12.sp, color = Color(0xFFE11D48))
                        }
                    }
                } else {
                    Text(
                        text = "登录 Google 或邮箱后，打卡与想去清单将在网页端和手机端自动同步。",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onGoogleLogin,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                        ) {
                            Text("Google 一键登录", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { showEmailDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("邮箱一键登录", fontSize = 12.sp, color = Color(0xFF0F172A))
                        }
                    }
                }
            }
        }

        // Dual Quick-Tool Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onGoKanazawaMap() },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("金泽巡礼地图", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Spacer(Modifier.height(2.dp))
                        Text("共 ${allSpots.size} 处圣地", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = Color(0xFFE11D48),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onCheckTodayClosedOnMap(todayCode) },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("${todayLabel}定休速查", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Spacer(Modifier.height(2.dp))
                        Text("金泽 $closedTodayCount 家休息", fontSize = 11.sp, color = Color(0xFFD97706))
                    }
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Main Card: Check-in Progress by Source Category (Replaces Japan Footprint Unlock)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(strings.categoryProgressTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Text(strings.categoryProgressHint, fontSize = 11.sp, color = Color(0xFF94A3B8))
                    }
                    Text(
                        text = "${(totalProgress * 100).toInt()}%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFE11D48)
                    )
                }

                // Overall Progress Bar
                LinearProgressIndicator(
                    progress = { totalProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = Color(0xFFE11D48),
                    trackColor = Color(0xFFFFE4E6)
                )

                // 9 Source Categories Breakdown
                categories.forEach { cat ->
                    val total = allSpots.count { it.sourceTag == cat.id }
                    val done = allSpots.count { it.sourceTag == cat.id && checkedIds.contains(it.id) }
                    val progress = if (total > 0) done.toFloat() / total else 0f
                    val color = try {
                        Color(android.graphics.Color.parseColor(cat.color))
                    } catch (_: Exception) {
                        Color(0xFFE11D48)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onJumpToCategoryOnMap(cat.id) }
                            .padding(vertical = 5.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(color),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat.short,
                                fontSize = if (cat.short.length > 1) 8.sp else 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = cat.label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1E293B)
                                )
                                Text(
                                    text = "$done / $total",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF64748B)
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = color,
                                trackColor = Color(0xFFF1F5F9)
                            )
                        }

                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFFCBD5E1),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Language Settings Card (Auto / 中文 / 日本語 / English / 한국어)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(strings.languageTitle, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    Spacer(Modifier.height(2.dp))
                    Text(strings.languageHint, fontSize = 11.sp, color = Color(0xFF94A3B8))
                }
                val langOptions = listOf(
                    "auto" to strings.followSystem,
                    "zh" to "中文",
                    "ja" to "日本語",
                    "en" to "English",
                    "ko" to "한국어"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    langOptions.take(3).forEach { (code, label) ->
                        val active = localePref == code
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) Color(0xFFFFF1F2) else Color(0xFFF8FAFC),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) Color(0xFFE11D48) else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onChangeLocale(code) }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) Color(0xFFBE123C) else Color(0xFF334155)
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    langOptions.drop(3).forEach { (code, label) ->
                        val active = localePref == code
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) Color(0xFFFFF1F2) else Color(0xFFF8FAFC),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) Color(0xFFE11D48) else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onChangeLocale(code) }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (active) Color(0xFFBE123C) else Color(0xFF334155)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Offline Data Info Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("离线点位包", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "已内置莲之空 20250903 名录全量 ${allSpots.size} 处地标、营业时间与定休日信息，无网环境也可随时查阅与打卡。",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B),
                    lineHeight = 18.sp
                )
            }
        }
    }

    if (showEmailDialog) {
        AlertDialog(
            onDismissRequest = { showEmailDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    "邮箱一键登录",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                OutlinedTextField(
                    value = emailDraft,
                    onValueChange = { emailDraft = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text("输入你的邮箱地址") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = emailDraft.trim()
                        if (trimmed.isNotEmpty()) {
                            onEmailMagicLink(trimmed)
                            showEmailDialog = false
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                ) {
                    Text("发送登录链接", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmailDialog = false }) {
                    Text("取消", color = Color(0xFF64748B))
                }
            }
        )
    }

    if (editingProfile) {
        AlertDialog(
            onDismissRequest = { editingProfile = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    "编辑个人资料",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("昵称") }
                    )
                    OutlinedTextField(
                        value = draftHandle,
                        onValueChange = { draftHandle = it },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("个人 ID") },
                        prefix = { Text("@") }
                    )
                    OutlinedTextField(
                        value = draftAvatar,
                        onValueChange = { draftAvatar = it },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        label = { Text("头像链接（留空用谷歌默认）") }
                    )
                    val gUrl = authSession?.googleAvatarUrl ?: ""
                    if (gUrl.isNotBlank() && draftAvatar != gUrl) {
                        TextButton(onClick = { draftAvatar = gUrl }) {
                            Text("恢复谷歌默认头像", fontSize = 12.sp, color = Color(0xFFE11D48))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveProfile(draftName, draftHandle, draftAvatar.ifBlank { authSession?.googleAvatarUrl ?: "" })
                        editingProfile = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                ) {
                    Text("保存", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingProfile = false }) {
                    Text("取消", color = Color(0xFF64748B))
                }
            }
        )
    }
}

@Composable
private fun StatNumberItem(value: String, label: String) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 2.dp)
        )
    }
}
