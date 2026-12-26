package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.data.BundledWallpapers
import com.example.data.WallpaperOption

@Composable
fun WallpaperBackdrop(
    wallpaperId: String,
    customUri: String?,
    dimAmount: Float,
    modifier: Modifier = Modifier
) {
    val option = BundledWallpapers.byId(wallpaperId)
    val model: Any? = when {
        !customUri.isNullOrBlank() -> Uri.parse(customUri)
        option.drawableRes != null -> option.drawableRes
        else -> null
    }

    Box(modifier = modifier.fillMaxSize()) {
        when {
            model != null -> {
                val previewPainter = if (LocalInspectionMode.current && option.drawableRes != null) {
                    painterResource(option.drawableRes)
                } else {
                    null
                }
                AsyncImage(
                    model = model,
                    contentDescription = option.title,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            option.isProceduralIosWave -> {
                IosLiquidGlassBackdrop(modifier = Modifier.fillMaxSize())
            }
            else -> {
                val baseColor = Color(option.solidHex ?: 0xFF090B0F)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(baseColor, baseColor.copy(alpha = 0.96f))
                            )
                        )
                )
            }
        }

        // Subtle scrim improves icon & clock readability without dulling curated artwork
        val baseScrim = if (option.isLight && customUri.isNullOrBlank()) {
            Color.White.copy(alpha = (dimAmount * 0.45f).coerceIn(0f, 0.35f))
        } else {
            Color.Black.copy(alpha = dimAmount.coerceIn(0f, 0.6f))
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(baseScrim)
        )
    }
}

@Composable
fun WallpaperThumbnail(
    option: WallpaperOption,
    modifier: Modifier = Modifier
) {
    when {
        option.drawableRes != null -> {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(option.drawableRes)
            } else {
                null
            }
            AsyncImage(
                model = option.drawableRes,
                contentDescription = option.title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
        option.isProceduralIosWave -> {
            IosLiquidGlassBackdrop(modifier = modifier)
        }
        else -> {
            Box(modifier = modifier.background(Color(option.solidHex ?: 0xFF090B0F)))
        }
    }
}

/**
 * High-resolution procedural cobalt, royal indigo, cyan, and magenta liquid wave wallpaper
 * matching the attached iOS identity visual reference with zero APK bitmap bloat.
 */
@Composable
fun IosLiquidGlassBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Deep electric cobalt base gradient
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0E4CC4),
                    Color(0xFF143CA8),
                    Color(0xFF281F78),
                    Color(0xFF161347)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Luminous sky-cyan top-left ribbon glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xCC3B9EFF),
                    Color(0x551F63EB),
                    Color.Transparent
                ),
                center = Offset(w * 0.14f, h * 0.16f),
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = Offset(w * 0.14f, h * 0.16f)
        )

        // Vivid electric royal blue mid-right swell
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xCC1E6BFF),
                    Color(0x440D3DB8),
                    Color.Transparent
                ),
                center = Offset(w * 0.92f, h * 0.44f),
                radius = w * 0.92f
            ),
            radius = w * 0.92f,
            center = Offset(w * 0.92f, h * 0.44f)
        )

        // Sweeping diagonal dark-indigo ribbon fold for glossy glass depth
        val foldPath = Path().apply {
            moveTo(-w * 0.1f, h * 0.68f)
            cubicTo(w * 0.18f, h * 0.25f, w * 0.56f, h * 0.72f, w * 1.15f, h * 0.26f)
            lineTo(w * 1.15f, h * 1.05f)
            lineTo(-w * 0.1f, h * 1.05f)
            close()
        }
        drawPath(
            path = foldPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xAA0C1238),
                    Color(0x883A1C71),
                    Color(0xAA170A35)
                ),
                start = Offset(0f, h * 0.35f),
                end = Offset(w, h)
            )
        )

        // Signature warm magenta & violet liquid bloom at lower edge
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xD9D449B8),
                    Color(0x887C3AED),
                    Color(0x001B0E42)
                ),
                center = Offset(w * 0.62f, h * 0.86f),
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.62f, h * 0.86f)
        )

        // Secondary indigo highlight crest
        val crestPath = Path().apply {
            moveTo(-w * 0.05f, h * 0.48f)
            cubicTo(w * 0.3f, h * 0.32f, w * 0.68f, h * 0.58f, w * 1.05f, h * 0.42f)
            lineTo(w * 1.05f, h * 0.56f)
            cubicTo(w * 0.62f, h * 0.68f, w * 0.25f, h * 0.44f, -w * 0.05f, h * 0.60f)
            close()
        }
        drawPath(
            path = crestPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color(0x4460A5FA),
                    Color(0x33A78BFA),
                    Color(0x443B82F6)
                )
            )
        )
    }
}
