package com.example.ui.components

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.WeatherSnapshot
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.SpaceGrotesk
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Signature 2x2 iOS Home Screen widget grid closely modeled on the visual reference:
 * Top row: Maths Launcher Brand Hero + Calendar Date Tile
 * Bottom row: Live Open-Meteo Weather Card + Ticking Analog Clock
 */
@Composable
fun IosHomeWidgetShowcase(
    currentTimeMillis: Long,
    weather: WeatherSnapshot,
    onRefreshWeather: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenLockStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            IosBrandHeroWidget(
                onClick = onOpenStudio,
                modifier = Modifier.weight(1.42f)
            )
            IosCalendarWidget(
                currentTimeMillis = currentTimeMillis,
                onClick = onOpenLockStudio,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            IosWeatherWidget(
                weather = weather,
                onClick = onRefreshWeather,
                modifier = Modifier.weight(1.42f)
            )
            IosAnalogClockWidget(
                onClick = onOpenLockStudio,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun IosBrandHeroWidget(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(26.dp)
    val previewLogo = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ic_maths_launcher_fg)
    } else {
        null
    }

    Box(
        modifier = modifier
            .height(142.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xD90A1428), Color(0xD90E1C36))
                )
            )
            .border(0.8.dp, Color.White.copy(alpha = 0.2f), shape)
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("ios_widget_brand"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AsyncImage(
                model = R.drawable.ic_maths_launcher_fg,
                contentDescription = "Maths Launcher logo",
                placeholder = previewLogo,
                error = previewLogo,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(0.6.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Maths Launcher",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = Color.White,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Learn · Compute · Achieve",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontStyle = FontStyle.Italic,
                    fontSize = 10.sp
                ),
                color = Color(0xFF7CB7FF),
                maxLines = 1
            )
        }
    }
}

@Composable
fun IosCalendarWidget(
    currentTimeMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val date = remember(currentTimeMillis / 60_000L) { Date(currentTimeMillis) }
    val weekday = remember(date) { SimpleDateFormat("EEE", Locale.getDefault()).format(date) }
    val dayNumber = remember(date) { SimpleDateFormat("d", Locale.getDefault()).format(date) }
    val monthYear = remember(date) { SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(date) }
    val shape = RoundedCornerShape(26.dp)

    Column(
        modifier = modifier
            .height(142.dp)
            .clip(shape)
            .background(Color(0xDE0B101C))
            .border(0.8.dp, Color.White.copy(alpha = 0.18f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp)
            .testTag("ios_widget_calendar"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = weekday,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            ),
            color = Color(0xFFFF4D4F)
        )
        Text(
            text = dayNumber,
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = SpaceGrotesk,
                fontSize = 54.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 56.sp
            ),
            color = Color.White
        )
        Text(
            text = monthYear,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            color = Color.White.copy(alpha = 0.72f)
        )
    }
}

@Composable
fun IosWeatherWidget(
    weather: WeatherSnapshot,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(26.dp)
    val bgBrush = if (weather.isDay) {
        Brush.linearGradient(
            colors = listOf(Color(0xE62E95F5), Color(0xE61862C9))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xE61D2D5C), Color(0xE60F1730))
        )
    }

    Column(
        modifier = modifier
            .height(142.dp)
            .clip(shape)
            .background(bgBrush)
            .border(0.8.dp, Color.White.copy(alpha = 0.28f), shape)
            .clickable(onClick = onClick)
            .padding(16.dp)
            .testTag("ios_widget_weather"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val isSunny = weather.condition.contains("Clear", ignoreCase = true) ||
                weather.condition.contains("Fair", ignoreCase = true)
            when {
                weather.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.size(30.dp),
                    strokeWidth = 2.5.dp,
                    color = Color.White
                )
                !weather.isDay -> Icon(
                    imageVector = Icons.Outlined.NightsStay,
                    contentDescription = "Night",
                    tint = Color(0xFFFFE58F),
                    modifier = Modifier.size(38.dp)
                )
                isSunny -> Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = "Sunny",
                    tint = Color(0xFFFFD60A),
                    modifier = Modifier.size(40.dp)
                )
                else -> Icon(
                    imageVector = Icons.Outlined.Cloud,
                    contentDescription = weather.condition,
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }

            Text(
                text = weather.temperatureC?.let { "${it}°C" } ?: "--°",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = SpaceGrotesk,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = Color.White
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = weather.errorText ?: weather.condition,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = Color.White.copy(alpha = 0.94f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (weather.errorText != null) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Retry weather",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = weather.city,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (weather.highC != null && weather.lowC != null) {
                    Text(
                        text = "H:${weather.highC}° L:${weather.lowC}°",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
fun IosAnalogClockWidget(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .height(142.dp)
            .clip(shape)
            .background(Color(0xF005070C))
            .border(0.8.dp, Color.White.copy(alpha = 0.16f), shape)
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("ios_widget_analog_clock"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .aspectRatio(1f, matchHeightConstraintsFirst = true)
        ) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val seconds = cal.get(Calendar.SECOND)
            val minutes = cal.get(Calendar.MINUTE) + seconds / 60f
            val hours = (cal.get(Calendar.HOUR) % 12) + minutes / 60f

            // Minute tick marks
            for (i in 0 until 60) {
                val angle = (i * 6.0 - 90.0) * PI / 180.0
                val isHour = i % 5 == 0
                val outer = radius * 0.94f
                val inner = if (isHour) radius * 0.84f else radius * 0.89f
                drawLine(
                    color = if (isHour) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.35f),
                    start = Offset(
                        center.x + (cos(angle) * inner).toFloat(),
                        center.y + (sin(angle) * inner).toFloat()
                    ),
                    end = Offset(
                        center.x + (cos(angle) * outer).toFloat(),
                        center.y + (sin(angle) * outer).toFloat()
                    ),
                    strokeWidth = if (isHour) 2.2f else 1.2f,
                    cap = StrokeCap.Round
                )
            }

            // Hour numerals 1..12
            drawIntoCanvas { canvas ->
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.WHITE
                    textSize = radius * 0.22f
                    textAlign = Paint.Align.CENTER
                }
                val numRadius = radius * 0.70f
                val fontMetrics = textPaint.fontMetrics
                val textOffset = (fontMetrics.descent - fontMetrics.ascent) / 2f - fontMetrics.descent
                for (h in 1..12) {
                    val angle = (h * 30.0 - 90.0) * PI / 180.0
                    val x = center.x + (cos(angle) * numRadius).toFloat()
                    val y = center.y + (sin(angle) * numRadius).toFloat() + textOffset
                    canvas.nativeCanvas.drawText(h.toString(), x, y, textPaint)
                }
            }

            // Hour hand
            val hourAngle = (hours * 30.0 - 90.0) * PI / 180.0
            drawLine(
                color = Color.White,
                start = center,
                end = Offset(
                    center.x + (cos(hourAngle) * radius * 0.46f).toFloat(),
                    center.y + (sin(hourAngle) * radius * 0.46f).toFloat()
                ),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )

            // Minute hand
            val minAngle = (minutes * 6.0 - 90.0) * PI / 180.0
            drawLine(
                color = Color.White,
                start = center,
                end = Offset(
                    center.x + (cos(minAngle) * radius * 0.68f).toFloat(),
                    center.y + (sin(minAngle) * radius * 0.68f).toFloat()
                ),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )

            // Iconic iOS red second hand
            val secAngle = (seconds * 6.0 - 90.0) * PI / 180.0
            drawLine(
                color = Color(0xFFFF3B30),
                start = Offset(
                    center.x - (cos(secAngle) * radius * 0.14f).toFloat(),
                    center.y - (sin(secAngle) * radius * 0.14f).toFloat()
                ),
                end = Offset(
                    center.x + (cos(secAngle) * radius * 0.78f).toFloat(),
                    center.y + (sin(secAngle) * radius * 0.78f).toFloat()
                ),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round
            )

            drawCircle(color = Color(0xFFFF3B30), radius = 4.5f, center = center)
            drawCircle(color = Color.White, radius = 2f, center = center)
        }
    }
}
