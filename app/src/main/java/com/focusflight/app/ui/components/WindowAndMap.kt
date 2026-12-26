package com.focusflight.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusflight.app.data.Airport
import com.focusflight.app.data.AirportCatalog
import com.focusflight.app.ui.theme.AccentBlue
import com.focusflight.app.ui.theme.BgDark
import com.focusflight.app.ui.theme.TextPrimary
import kotlin.math.PI
import kotlin.math.sin

/**
 * Oval airplane window with dynamic day -> sunset -> dusk -> night sky,
 * drifting clouds, twinkling stars, and an animated window shutter (volet).
 */
@Composable
fun AirplaneWindowView(
    progress: Float, // 0f..1f across the flight
    cloudOffset: Float, // continuously advancing phase
    shutterClosed: Boolean,
    onToggleShutter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shutterFraction by animateFloatAsState(
        targetValue = if (shutterClosed) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "shutter"
    )

    val (topSky, midSky, horizonSky, cloudTint) = computeSkyPalette(progress)

    Box(
        modifier = modifier
            .width(248.dp)
            .height(322.dp)
            .clip(RoundedCornerShape(124.dp))
            .background(Color(0xFF1E222B))
            .border(10.dp, Color(0xFF282D38), RoundedCornerShape(124.dp))
            .padding(10.dp)
            .clip(RoundedCornerShape(114.dp))
            .clickable { onToggleShutter() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Sky gradient
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to topSky,
                    0.46f to midSky,
                    0.64f to horizonSky,
                    1.0f to cloudTint
                ),
                size = size
            )

            // 2. Stars during dusk/night
            val starAlpha = ((progress - 0.55f) / 0.35f).coerceIn(0f, 1f)
            if (starAlpha > 0.02f) {
                val starCoords = listOf(
                    0.18f to 0.14f, 0.34f to 0.09f, 0.52f to 0.18f, 0.71f to 0.12f,
                    0.82f to 0.24f, 0.25f to 0.27f, 0.62f to 0.29f, 0.44f to 0.07f,
                    0.14f to 0.32f, 0.77f to 0.35f, 0.39f to 0.23f, 0.58f to 0.10f
                )
                starCoords.forEachIndexed { idx, (sx, sy) ->
                    val twinkle = 0.55f + 0.45f * sin(cloudOffset * 2.5f + idx).toFloat()
                    drawCircle(
                        color = Color.White.copy(alpha = starAlpha * twinkle * 0.85f),
                        radius = if (idx % 3 == 0) 2.2f else 1.4f,
                        center = Offset(sx * w, sy * h)
                    )
                }
            }

            // 3. Soft horizon glow band
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.5f to horizonSky.copy(alpha = 0.55f),
                    1.0f to Color.Transparent
                ),
                topLeft = Offset(0f, h * 0.50f),
                size = Size(w, h * 0.18f)
            )

            // 4. Layered drifting cloud sea
            val layerColors = listOf(
                cloudTint.copy(alpha = 0.75f),
                lerp(cloudTint, Color.White, 0.18f).copy(alpha = 0.82f),
                lerp(cloudTint, Color.Black, 0.15f).copy(alpha = 0.90f)
            )
            layerColors.forEachIndexed { layerIdx, color ->
                val baseY = h * (0.64f + layerIdx * 0.10f)
                val speed = (layerIdx + 1) * 0.25f
                val count = 7
                for (i in 0..count) {
                    val normX = ((i.toFloat() / count) - ((cloudOffset * speed) % 1f) + 2f) % 1.25f - 0.12f
                    val puffW = w * (0.34f + (i % 3) * 0.08f)
                    val puffH = h * (0.14f + (layerIdx % 2) * 0.04f)
                    val wobble = sin((i + cloudOffset * speed) * PI).toFloat() * 8f
                    drawOval(
                        color = color,
                        topLeft = Offset(normX * w - puffW / 2f, baseY + wobble - puffH / 2f),
                        size = Size(puffW, puffH)
                    )
                }
            }

            // 5. Lower cloud floor fill
            drawRect(
                color = lerp(cloudTint, Color.Black, 0.22f),
                topLeft = Offset(0f, h * 0.86f),
                size = Size(w, h * 0.18f)
            )

            // 6. Subtle inner window frame shadow
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.25f),
                cornerRadius = CornerRadius(w / 2f, w / 2f),
                style = Stroke(width = 14f)
            )

            // 7. Animated shutter (volet) sliding down from top
            if (shutterFraction > 0.01f) {
                val shutterH = h * shutterFraction
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color(0xFF2B303A),
                        1f to Color(0xFF39404E)
                    ),
                    topLeft = Offset(0f, 0f),
                    size = Size(w, shutterH)
                )
                // Horizontal shutter ridges
                var ry = 22f
                while (ry < shutterH - 18f) {
                    drawLine(
                        color = Color(0xFF20242C).copy(alpha = 0.55f),
                        start = Offset(0f, ry),
                        end = Offset(w, ry),
                        strokeWidth = 2f
                    )
                    ry += 28f
                }
                // Handle bar at the bottom of the shutter
                drawRoundRect(
                    color = Color(0xFF6B7385),
                    topLeft = Offset(w * 0.34f, shutterH - 18f),
                    size = Size(w * 0.32f, 10f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
            }
        }
    }
}

private data class SkyPalette(
    val top: Color,
    val mid: Color,
    val horizon: Color,
    val cloud: Color
)

private fun computeSkyPalette(p: Float): SkyPalette {
    val day = SkyPalette(
        top = Color(0xFF1F5FA8),
        mid = Color(0xFF4F8CC9),
        horizon = Color(0xFFA7CBE8),
        cloud = Color(0xFF9EB4CC)
    )
    val sunset = SkyPalette(
        top = Color(0xFF6E6D82),
        mid = Color(0xFFC07F6B),
        horizon = Color(0xFFF0A265),
        cloud = Color(0xFF665D72)
    )
    val dusk = SkyPalette(
        top = Color(0xFF2D3148),
        mid = Color(0xFF4E4D6B),
        horizon = Color(0xFFC98A7A),
        cloud = Color(0xFF43465D)
    )
    val night = SkyPalette(
        top = Color(0xFF121C2E),
        mid = Color(0xFF233956),
        horizon = Color(0xFF4C6888),
        cloud = Color(0xFF3E485B)
    )
    return when {
        p < 0.33f -> lerpPalette(day, sunset, p / 0.33f)
        p < 0.66f -> lerpPalette(sunset, dusk, (p - 0.33f) / 0.33f)
        else -> lerpPalette(dusk, night, ((p - 0.66f) / 0.34f).coerceIn(0f, 1f))
    }
}

private fun lerpPalette(a: SkyPalette, b: SkyPalette, t: Float) = SkyPalette(
    top = lerp(a.top, b.top, t),
    mid = lerp(a.mid, b.mid, t),
    horizon = lerp(a.horizon, b.horizon, t),
    cloud = lerp(a.cloud, b.cloud, t)
)

/**
 * Stylized dark Europe map showing departure, destination, other airports,
 * dashed flight arc, and moving airplane icon rotated toward destination.
 */
@Composable
fun LiveFlightMapView(
    origin: Airport,
    destination: Airport,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val bearing = AirportCatalog.bearingDegrees(origin, destination)

    Box(
        modifier = modifier
            .width(340.dp)
            .height(322.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Stylized Europe landmass silhouettes
            val europeMain = Path().apply {
                moveTo(w * 0.08f, h * 0.92f)
                lineTo(w * 0.14f, h * 0.72f)
                lineTo(w * 0.34f, h * 0.56f)
                lineTo(w * 0.42f, h * 0.44f)
                lineTo(w * 0.58f, h * 0.36f)
                lineTo(w * 0.72f, h * 0.24f)
                lineTo(w * 0.96f, h * 0.26f)
                lineTo(w * 0.96f, h * 0.92f)
                lineTo(w * 0.74f, h * 0.88f)
                lineTo(w * 0.62f, h * 0.76f)
                lineTo(w * 0.46f, h * 0.82f)
                lineTo(w * 0.30f, h * 0.94f)
                close()
            }
            drawPath(europeMain, color = Color(0xFF232732))

            // UK silhouette
            val uk = Path().apply {
                moveTo(w * 0.22f, h * 0.22f)
                lineTo(w * 0.34f, h * 0.24f)
                lineTo(w * 0.38f, h * 0.46f)
                lineTo(w * 0.24f, h * 0.49f)
                close()
            }
            drawPath(uk, color = Color(0xFF232732))

            // Other airport dots
            AirportCatalog.all.forEach { ap ->
                drawCircle(
                    color = Color(0xFF6B7385).copy(alpha = 0.55f),
                    radius = 3.2f,
                    center = Offset(ap.mapX * w, ap.mapY * h)
                )
            }

            val start = Offset(origin.mapX * w, origin.mapY * h)
            val end = Offset(destination.mapX * w, destination.mapY * h)
            val current = Offset(
                x = start.x + (end.x - start.x) * progress,
                y = start.y + (end.y - start.y) * progress
            )

            // Remaining dashed path
            drawLine(
                color = AccentBlue.copy(alpha = 0.5f),
                start = start,
                end = end,
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
            )

            // Flown solid blue path
            drawLine(
                color = AccentBlue,
                start = start,
                end = current,
                strokeWidth = 4.5f
            )

            // Destination marker ring
            drawCircle(color = AccentBlue, radius = 10f, center = end, style = Stroke(width = 3f))
            drawCircle(color = BgDark, radius = 4f, center = end)

            // Origin marker
            drawCircle(color = AccentBlue.copy(alpha = 0.7f), radius = 6f, center = start)

            // Moving airplane glyph
            rotate(degrees = bearing, pivot = current) {
                val plane = Path().apply {
                    moveTo(current.x, current.y - 16f)
                    lineTo(current.x + 4f, current.y - 5f)
                    lineTo(current.x + 16f, current.y + 4f)
                    lineTo(current.x + 16f, current.y + 8f)
                    lineTo(current.x + 4f, current.y + 4f)
                    lineTo(current.x + 4f, current.y + 12f)
                    lineTo(current.x + 9f, current.y + 16f)
                    lineTo(current.x + 9f, current.y + 19f)
                    lineTo(current.x, current.y + 16f)
                    lineTo(current.x - 9f, current.y + 19f)
                    lineTo(current.x - 9f, current.y + 16f)
                    lineTo(current.x - 4f, current.y + 12f)
                    lineTo(current.x - 4f, current.y + 4f)
                    lineTo(current.x - 16f, current.y + 8f)
                    lineTo(current.x - 16f, current.y + 4f)
                    lineTo(current.x - 4f, current.y - 5f)
                    close()
                }
                drawPath(plane, color = Color.White)
            }
        }

        // Code pill for Origin
        AirportPill(
            code = origin.code,
            modifier = Modifier
                .offset(x = (origin.mapX * 340 - 26).dp, y = (origin.mapY * 322 + 12).dp)
        )
        // Code pill for Destination
        AirportPill(
            code = destination.code,
            modifier = Modifier
                .offset(x = (destination.mapX * 340 - 26).dp, y = (destination.mapY * 322 + 12).dp)
        )
    }
}

@Composable
private fun AirportPill(code: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF141820))
            .border(1.5.dp, AccentBlue, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = code,
            color = TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
