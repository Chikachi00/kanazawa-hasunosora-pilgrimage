package com.chikachi.hasunosora.pilgrimage.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.chikachi.hasunosora.pilgrimage.data.LocalProfile
import com.chikachi.hasunosora.pilgrimage.model.CategoryConfig
import com.chikachi.hasunosora.pilgrimage.model.Spot
import com.chikachi.hasunosora.pilgrimage.ui.resolveAppStrings
import com.chikachi.hasunosora.pilgrimage.ui.resolveRitualStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PilgrimagePosterGenerator {

    fun renderPosterBitmap(
        profile: LocalProfile,
        allSpots: List<Spot>,
        categories: List<CategoryConfig>,
        checkedIds: Set<String>,
        langCode: String = "zh"
    ): Bitmap {
        val rs = resolveRitualStrings(langCode)
        val appStrings = resolveAppStrings(langCode)
        val w = 1080
        val h = 1480
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        // Warm Hasutabi gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(
                    Color.parseColor("#FFFDF9"),
                    Color.parseColor("#FFF3F6"),
                    Color.parseColor("#F5F7FA")
                ),
                floatArrayOf(0f, 0.52f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Subtle decorative rose glow top-right
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(24, 225, 29, 72)
        }
        canvas.drawCircle(w - 110f, 120f, 240f, glowPaint)

        val pad = 72f

        // Brand Header + Date
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E11D48")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        canvas.drawText("HASUTABI · KANAZAWA", pad, 118f, brandPaint)

        val dateStr = SimpleDateFormat("yyyy.MM.dd", Locale.US).format(Date())
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(dateStr, w - pad, 118f, datePaint)

        // User Avatar Circle + Nickname
        val avaCx = pad + 56f
        val avaCy = 236f
        val avaBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                avaCx - 56f, avaCy - 56f, avaCx + 56f, avaCy + 56f,
                Color.parseColor("#F43F5E"), Color.parseColor("#F59E0B"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(avaCx, avaCy, 56f, avaBgPaint)
        val avaBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            color = Color.WHITE
        }
        canvas.drawCircle(avaCx, avaCy, 56f, avaBorderPaint)

        val displayNick = profile.nickname.trim().ifBlank { rs.posterDefaultNick }
        val initialText = displayNick.take(1)
        val initialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(initialText, avaCx, avaCy + 17f, initialPaint)

        val nickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(displayNick.take(14), pad + 140f, 228f, nickPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 28f
        }
        canvas.drawText(rs.posterSubtitle, pad + 140f, 272f, subPaint)

        // Stats Card (3 columns)
        val totalSpots = allSpots.size.coerceAtLeast(1)
        val checkedCount = allSpots.count { checkedIds.contains(it.id) }
        val pct = ((checkedCount * 100f) / totalSpots).toInt().coerceIn(0, 100)
        val unlockedCats = categories.count { cat ->
            allSpots.any { it.sourceTag == cat.id && checkedIds.contains(it.id) }
        }

        val statsRect = RectF(pad, 336f, w - pad, 500f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(235, 255, 255, 255) }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = Color.parseColor("#F1E5E8")
        }
        canvas.drawRoundRect(statsRect, 34f, 34f, cardPaint)
        canvas.drawRoundRect(statsRect, 34f, 34f, strokePaint)

        val statItems = listOf(
            Triple(checkedCount.toString(), rs.posterStatChecked, Color.parseColor("#E11D48")),
            Triple("$pct%", rs.posterStatRate, Color.parseColor("#0F172A")),
            Triple("$unlockedCats/${categories.size}", rs.posterStatCats, Color.parseColor("#0F172A"))
        )
        val colW = (w - pad * 2) / 3f
        statItems.forEachIndexed { idx, (num, label, numColor) ->
            val cx = pad + colW * idx + colW / 2f
            val numP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = numColor
                textSize = 54f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val lblP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#64748B")
                textSize = 25f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(num, cx, 418f, numP)
            canvas.drawText(label, cx, 464f, lblP)
        }

        // Section: 9-Category Progress Grid (3x3)
        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(rs.posterSectionCats, pad, 566f, secPaint)

        val gridGap = 20f
        val tileW = (w - pad * 2 - gridGap * 2) / 3f
        val tileH = 114f
        val gridTop = 594f
        categories.take(9).forEachIndexed { idx, cat ->
            val row = idx / 3
            val col = idx % 3
            val left = pad + col * (tileW + gridGap)
            val top = gridTop + row * (tileH + gridGap)
            val rect = RectF(left, top, left + tileW, top + tileH)
            canvas.drawRoundRect(rect, 22f, 22f, cardPaint)
            canvas.drawRoundRect(rect, 22f, 22f, strokePaint)

            val catSpots = allSpots.filter { it.sourceTag == cat.id }
            val catDone = catSpots.count { checkedIds.contains(it.id) }
            val catTotal = catSpots.size.coerceAtLeast(1)
            val catColor = runCatching { Color.parseColor(cat.color) }.getOrDefault(Color.parseColor("#E11D48"))

            val localizedCatName = (appStrings.categoryLabels[cat.id] ?: cat.label)
                .take(if (langCode == "en") 10 else 6)
            val nameP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1E293B")
                textSize = if (langCode == "en") 22f else 25f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val cntP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#64748B")
                textSize = 23f
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(localizedCatName, left + 22f, top + 48f, nameP)
            canvas.drawText("$catDone/$catTotal", left + tileW - 22f, top + 48f, cntP)

            val trackRect = RectF(left + 22f, top + 74f, left + tileW - 22f, top + 88f)
            val trackP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F1F5F9") }
            canvas.drawRoundRect(trackRect, 99f, 99f, trackP)

            if (catDone > 0) {
                val frac = (catDone.toFloat() / catTotal).coerceIn(0.08f, 1f)
                val fillRect = RectF(left + 22f, top + 74f, left + 22f + (tileW - 44f) * frac, top + 88f)
                val fillP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = catColor }
                canvas.drawRoundRect(fillRect, 99f, 99f, fillP)
            }
        }

        // Section: Checked-In Footprints Chips
        val footTitleY = 1044f
        canvas.drawText(rs.posterSectionFootprints, pad, footTitleY, secPaint)

        val checkedSpots = allSpots.filter { checkedIds.contains(it.id) }.take(9)
        if (checkedSpots.isEmpty()) {
            val emptyRect = RectF(pad, footTitleY + 26f, w - pad, footTitleY + 260f)
            canvas.drawRoundRect(emptyRect, 26f, 26f, cardPaint)
            canvas.drawRoundRect(emptyRect, 26f, 26f, strokePaint)
            val emptyP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#94A3B8")
                textSize = 30f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(rs.posterEmptyFootprints, w / 2f, footTitleY + 154f, emptyP)
        } else {
            val chipTop = footTitleY + 28f
            val chipH = 74f
            val chipGap = 16f
            checkedSpots.forEachIndexed { idx, spot ->
                val row = idx / 3
                val col = idx % 3
                val left = pad + col * (tileW + gridGap)
                val top = chipTop + row * (chipH + chipGap)
                val rect = RectF(left, top, left + tileW, top + chipH)
                canvas.drawRoundRect(rect, 20f, 20f, cardPaint)
                canvas.drawRoundRect(rect, 20f, 20f, strokePaint)

                val spotTitle = spot.localizedTitle(langCode).let {
                    if (it.length > 9) it.take(8) + "…" else it
                }
                val dotP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#10B981") }
                canvas.drawCircle(left + 26f, top + chipH / 2f, 7f, dotP)

                val txtP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#0F172A")
                    textSize = 24f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                canvas.drawText(spotTitle, left + 46f, top + chipH / 2f + 9f, txtP)
            }
        }

        // Footer Divider + Watermark
        val footY = h - 92f
        val divP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            strokeWidth = 2f
        }
        canvas.drawLine(pad, footY - 46f, w - pad, footY - 46f, divP)

        val fLeft = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 26f
        }
        canvas.drawText(rs.posterFooterBrand, pad, footY, fLeft)

        val fRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E11D48")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("hasunosora.pages.dev", w - pad, footY, fRight)

        return bmp
    }

    suspend fun savePosterToGallery(context: Context, bitmap: Bitmap): Result<Uri> =
        withContext(Dispatchers.IO) {
            runCatching {
                val filename = "Hasutabi_Footprint_${System.currentTimeMillis()}.png"
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Hasutabi")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("无法创建相册文件")
                resolver.openOutputStream(uri)?.use { out ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        error("图片写入失败")
                    }
                } ?: error("无法打开相册输出流")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
                uri
            }
        }
}
