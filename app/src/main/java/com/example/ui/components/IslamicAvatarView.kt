package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AvatarShopCatalog
import com.example.model.Gender

@Composable
fun IslamicAvatarView(
    skinToneId: String,
    outfitId: String,
    headwearId: String,
    accessoryId: String,
    gender: Gender,
    size: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    val skin = AvatarShopCatalog.findSkinTone(skinToneId)
    val outfit = AvatarShopCatalog.findItem(outfitId)
    val headwear = AvatarShopCatalog.findItem(headwearId)
    val accessory = AvatarShopCatalog.findItem(accessoryId)

    val outfitPrimary = outfit?.primaryColor ?: if (gender == Gender.MALE) Color(0xFFF7F5EE) else Color(0xFF22252A)
    val outfitAccent = outfit?.accentColor ?: Color(0xFFD4A843)
    val headPrimary = headwear?.primaryColor ?: if (gender == Gender.MALE) Color(0xFF1D1E22) else Color(0xFF155A46)
    val headAccent = headwear?.accentColor ?: Color(0xFFD4A843)

    val isHijabStyle = headwearId.startsWith("hijab") ||
        headwearId.startsWith("pashmina") ||
        headwearId.startsWith("khimar") ||
        headwearId.startsWith("bergo")
    val isKeffiyeh = headwearId.startsWith("keffiyeh")
    val isAbayaOrGamis = outfitId.startsWith("abaya") || outfitId.startsWith("gamis")

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFFE7F4EE), Color(0xFFC5E3D5))
                )
            )
            .border(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f), CircleShape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f

            // Subtle Islamic arch backdrop
            drawCircle(
                color = Color(0xFFD4A843).copy(alpha = 0.14f),
                radius = w * 0.42f,
                center = Offset(cx, h * 0.5f)
            )

            // Back drape for Keffiyeh or Hijab behind head
            if (isKeffiyeh) {
                val keffiyehPath = Path().apply {
                    moveTo(cx - w * 0.25f, h * 0.24f)
                    quadraticTo(cx, h * 0.12f, cx + w * 0.25f, h * 0.24f)
                    lineTo(cx + w * 0.31f, h * 0.78f)
                    lineTo(cx - w * 0.31f, h * 0.78f)
                    close()
                }
                drawPath(keffiyehPath, color = headPrimary)
            } else if (isHijabStyle) {
                val outerHijab = Path().apply {
                    moveTo(cx - w * 0.25f, h * 0.26f)
                    quadraticTo(cx, h * 0.11f, cx + w * 0.25f, h * 0.26f)
                    lineTo(cx + w * 0.34f, h * 0.85f)
                    lineTo(cx - w * 0.34f, h * 0.85f)
                    close()
                }
                drawPath(outerHijab, color = headPrimary)
            }

            // Shoulders / Outfit (Koko, Gamis, Abaya)
            val bodyPath = Path().apply {
                if (isAbayaOrGamis) {
                    moveTo(cx - w * 0.38f, h * 1.02f)
                    quadraticTo(cx - w * 0.33f, h * 0.65f, cx - w * 0.14f, h * 0.60f)
                    lineTo(cx + w * 0.14f, h * 0.60f)
                    quadraticTo(cx + w * 0.33f, h * 0.65f, cx + w * 0.38f, h * 1.02f)
                } else {
                    moveTo(cx - w * 0.34f, h * 1.02f)
                    quadraticTo(cx - w * 0.30f, h * 0.67f, cx - w * 0.13f, h * 0.61f)
                    lineTo(cx + w * 0.13f, h * 0.61f)
                    quadraticTo(cx + w * 0.30f, h * 0.67f, cx + w * 0.34f, h * 1.02f)
                }
                close()
            }
            drawPath(bodyPath, color = outfitPrimary)

            // Outfit collar & embroidery details
            if (!isHijabStyle) {
                // Neck
                drawRoundRect(
                    color = skin.shadowColor,
                    topLeft = Offset(cx - w * 0.065f, h * 0.52f),
                    size = Size(w * 0.13f, h * 0.12f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                // Collar
                drawRoundRect(
                    color = outfitPrimary,
                    topLeft = Offset(cx - w * 0.095f, h * 0.59f),
                    size = Size(w * 0.19f, h * 0.055f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                )
                drawRoundRect(
                    color = outfitAccent,
                    topLeft = Offset(cx - w * 0.095f, h * 0.59f),
                    size = Size(w * 0.19f, h * 0.055f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                    style = Stroke(width = w * 0.015f)
                )
            }

            // Placket / Gamis / Abaya gold line
            drawLine(
                color = outfitAccent,
                start = Offset(cx, h * 0.64f),
                end = Offset(cx, h * 0.92f),
                strokeWidth = w * 0.02f,
                cap = StrokeCap.Round
            )
            if (outfitId.startsWith("koko")) {
                for (i in 0..2) {
                    drawCircle(
                        color = outfitAccent,
                        radius = w * 0.013f,
                        center = Offset(cx, h * (0.69f + i * 0.07f))
                    )
                }
            }

            // Hijab front chest drape (for Hijab Syar'i, Khimar, Pashmina)
            if (isHijabStyle) {
                val drapeBottom = if (headwearId.contains("syari") || headwearId.contains("khimar")) h * 0.90f else h * 0.78f
                val frontDrape = Path().apply {
                    moveTo(cx - w * 0.21f, h * 0.53f)
                    quadraticTo(cx, drapeBottom, cx + w * 0.21f, h * 0.53f)
                    quadraticTo(cx, h * 0.62f, cx - w * 0.21f, h * 0.53f)
                    close()
                }
                drawPath(frontDrape, color = headPrimary)
                drawPath(
                    frontDrape,
                    color = headAccent.copy(alpha = 0.65f),
                    style = Stroke(width = w * 0.012f)
                )
            }

            // Face
            val faceCenterY = h * 0.39f
            val faceRadius = w * 0.195f
            if (!isHijabStyle) {
                // Ears
                drawCircle(skin.shadowColor, radius = w * 0.035f, center = Offset(cx - faceRadius, faceCenterY + h * 0.01f))
                drawCircle(skin.shadowColor, radius = w * 0.035f, center = Offset(cx + faceRadius, faceCenterY + h * 0.01f))
            }
            drawCircle(
                color = skin.color,
                radius = faceRadius,
                center = Offset(cx, faceCenterY)
            )

            // Hair fringe (visible only if not wearing Hijab/Keffiyeh)
            if (!isHijabStyle && !isKeffiyeh) {
                drawArc(
                    color = Color(0xFF231F20),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = true,
                    topLeft = Offset(cx - faceRadius, faceCenterY - faceRadius),
                    size = Size(faceRadius * 2f, faceRadius * 1.4f)
                )
            }

            // Eyes
            val eyeY = faceCenterY - h * 0.01f
            val eyeOffsetX = w * 0.068f
            drawCircle(Color(0xFF1A201D), radius = w * 0.022f, center = Offset(cx - eyeOffsetX, eyeY))
            drawCircle(Color(0xFF1A201D), radius = w * 0.022f, center = Offset(cx + eyeOffsetX, eyeY))
            drawCircle(Color.White, radius = w * 0.008f, center = Offset(cx - eyeOffsetX - w * 0.006f, eyeY - w * 0.007f))
            drawCircle(Color.White, radius = w * 0.008f, center = Offset(cx + eyeOffsetX - w * 0.006f, eyeY - w * 0.007f))

            // Gentle Smile
            drawArc(
                color = Color(0xFF7D453B),
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.055f, faceCenterY + h * 0.03f),
                size = Size(w * 0.11f, h * 0.065f),
                style = Stroke(width = w * 0.016f, cap = StrokeCap.Round)
            )

            // Soft cheeks
            drawCircle(
                color = Color(0xFFE98B7C).copy(alpha = 0.25f),
                radius = w * 0.028f,
                center = Offset(cx - w * 0.10f, faceCenterY + h * 0.045f)
            )
            drawCircle(
                color = Color(0xFFE98B7C).copy(alpha = 0.25f),
                radius = w * 0.028f,
                center = Offset(cx + w * 0.10f, faceCenterY + h * 0.045f)
            )

            // Headwear Rendering
            when {
                headwearId == "peci_hitam" -> {
                    val peciPath = Path().apply {
                        moveTo(cx - w * 0.19f, h * 0.28f)
                        lineTo(cx - w * 0.17f, h * 0.14f)
                        quadraticTo(cx, h * 0.12f, cx + w * 0.17f, h * 0.14f)
                        lineTo(cx + w * 0.19f, h * 0.28f)
                        close()
                    }
                    drawPath(peciPath, color = headPrimary)
                    drawLine(
                        color = headAccent,
                        start = Offset(cx - w * 0.18f, h * 0.255f),
                        end = Offset(cx + w * 0.18f, h * 0.255f),
                        strokeWidth = w * 0.012f
                    )
                }
                headwearId == "kufi_emas" || headwearId == "taqiyah_putih" -> {
                    drawArc(
                        color = headPrimary,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - w * 0.195f, h * 0.135f),
                        size = Size(w * 0.39f, h * 0.29f)
                    )
                    drawLine(
                        color = headAccent,
                        start = Offset(cx - w * 0.19f, h * 0.275f),
                        end = Offset(cx + w * 0.19f, h * 0.275f),
                        strokeWidth = w * 0.018f
                    )
                    if (headwearId == "kufi_emas") {
                        for (dx in listOf(-0.09f, 0f, 0.09f)) {
                            drawCircle(headAccent, radius = w * 0.012f, center = Offset(cx + w * dx, h * 0.22f))
                        }
                    }
                }
                isKeffiyeh -> {
                    // Checkered accent bands + black Igal headband
                    drawLine(
                        color = headAccent.copy(alpha = 0.7f),
                        start = Offset(cx - w * 0.23f, h * 0.45f),
                        end = Offset(cx - w * 0.25f, h * 0.72f),
                        strokeWidth = w * 0.025f
                    )
                    drawLine(
                        color = headAccent.copy(alpha = 0.7f),
                        start = Offset(cx + w * 0.23f, h * 0.45f),
                        end = Offset(cx + w * 0.25f, h * 0.72f),
                        strokeWidth = w * 0.025f
                    )
                    // Black Igal double cord
                    drawRoundRect(
                        color = Color(0xFF141619),
                        topLeft = Offset(cx - w * 0.20f, h * 0.19f),
                        size = Size(w * 0.40f, h * 0.048f),
                        cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
                    )
                }
                isHijabStyle -> {
                    // Hijab crown frame around forehead
                    drawArc(
                        color = headPrimary,
                        startAngle = 175f,
                        sweepAngle = 190f,
                        useCenter = false,
                        topLeft = Offset(cx - w * 0.205f, h * 0.18f),
                        size = Size(w * 0.41f, h * 0.42f),
                        style = Stroke(width = w * 0.065f)
                    )
                    if (headwearId.contains("bergo") || headwearId.contains("khimar")) {
                        // Pet / visor accent
                        drawArc(
                            color = headAccent,
                            startAngle = 200f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(cx - w * 0.17f, h * 0.185f),
                            size = Size(w * 0.34f, h * 0.16f),
                            style = Stroke(width = w * 0.015f)
                        )
                    }
                }
            }

            // Accessories
            when (accessoryId) {
                "kacamata_bulat" -> {
                    val lensY = eyeY
                    val r = w * 0.056f
                    val frameColor = Color(0xFF1E2623)
                    val goldRimColor = Color(0xFFD4A843)
                    val frameStroke = (w * 0.022f).coerceAtLeast(2.2f)
                    val goldStroke = (w * 0.008f).coerceAtLeast(1f)
                    val leftCenter = Offset(cx - eyeOffsetX, lensY)
                    val rightCenter = Offset(cx + eyeOffsetX, lensY)

                    // Subtle translucent tinted glass lenses
                    drawCircle(Color(0x55BDEAF7), radius = r, center = leftCenter)
                    drawCircle(Color(0x55BDEAF7), radius = r, center = rightCenter)

                    // Diagonal lens glint
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(leftCenter.x - r * 0.45f, leftCenter.y - r * 0.45f),
                        end = Offset(leftCenter.x - r * 0.10f, leftCenter.y - r * 0.10f),
                        strokeWidth = (w * 0.01f).coerceAtLeast(1f),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.55f),
                        start = Offset(rightCenter.x - r * 0.45f, rightCenter.y - r * 0.45f),
                        end = Offset(rightCenter.x - r * 0.10f, rightCenter.y - r * 0.10f),
                        strokeWidth = (w * 0.01f).coerceAtLeast(1f),
                        cap = StrokeCap.Round
                    )

                    // Side temple arms
                    drawLine(
                        color = frameColor,
                        start = Offset(leftCenter.x - r, lensY - r * 0.1f),
                        end = Offset(cx - faceRadius * 0.96f, lensY - r * 0.15f),
                        strokeWidth = frameStroke * 0.85f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = frameColor,
                        start = Offset(rightCenter.x + r, lensY - r * 0.1f),
                        end = Offset(cx + faceRadius * 0.96f, lensY - r * 0.15f),
                        strokeWidth = frameStroke * 0.85f,
                        cap = StrokeCap.Round
                    )

                    // Nose bridge
                    drawLine(
                        color = frameColor,
                        start = Offset(leftCenter.x + r * 0.92f, lensY - r * 0.12f),
                        end = Offset(rightCenter.x - r * 0.92f, lensY - r * 0.12f),
                        strokeWidth = frameStroke * 0.9f,
                        cap = StrokeCap.Round
                    )

                    // High-contrast dark frame + inner gold accent rim
                    drawCircle(frameColor, radius = r, center = leftCenter, style = Stroke(frameStroke))
                    drawCircle(frameColor, radius = r, center = rightCenter, style = Stroke(frameStroke))
                    drawCircle(goldRimColor, radius = r * 0.88f, center = leftCenter, style = Stroke(goldStroke))
                    drawCircle(goldRimColor, radius = r * 0.88f, center = rightCenter, style = Stroke(goldStroke))
                }
                "tasbih_kayu" -> {
                    for (i in -3..3) {
                        val angle = i * 0.22f
                        val bx = cx + w * 0.14f * kotlin.math.sin(angle.toDouble()).toFloat()
                        val by = h * 0.65f + w * 0.06f * kotlin.math.cos(angle.toDouble()).toFloat()
                        drawCircle(Color(0xFF7D4E2D), radius = w * 0.016f, center = Offset(bx, by))
                    }
                }
                "siwak" -> {
                    drawLine(
                        color = Color(0xFFD2B48C),
                        start = Offset(cx + w * 0.11f, h * 0.72f),
                        end = Offset(cx + w * 0.15f, h * 0.85f),
                        strokeWidth = w * 0.025f,
                        cap = StrokeCap.Round
                    )
                }
                "pin_bulan_bintang" -> {
                    drawCircle(Color(0xFFD4A843), radius = w * 0.032f, center = Offset(cx - w * 0.12f, h * 0.74f))
                    drawCircle(outfitPrimary, radius = w * 0.022f, center = Offset(cx - w * 0.11f, h * 0.735f))
                }
                "bros_bunga" -> {
                    val bx = cx + w * 0.10f
                    val by = h * 0.65f
                    drawCircle(Color(0xFFD4A843), radius = w * 0.025f, center = Offset(bx, by))
                    drawCircle(Color(0xFFFFF5E1), radius = w * 0.014f, center = Offset(bx, by))
                }
            }
        }
    }
}
