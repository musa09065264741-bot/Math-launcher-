package com.example.ui.components

import android.text.format.DateFormat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/** Hour marks written as equations: index 0 is 1 o'clock. */
private val Equations = listOf(
    "5-4", "1+1", "9÷3", "2²", "10÷2", "3×2",
    "14÷2", "2³", "3²", "5×2", "22÷2", "4×3"
)

/** Math Clock card shown at the top of the first home page. */
@Composable
fun MathClockCard(modifier: Modifier = Modifier) {
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            value = System.currentTimeMillis()
            delay(1000L - value % 1000L)
        }
    }
    val is24 = DateFormat.is24HourFormat(LocalContext.current)
    val accent = MaterialTheme.colorScheme.primary
    val measurer = rememberTextMeasurer()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0E0E2C), Color(0xFF05050F))),
                RoundedCornerShape(26.dp)
            )
            .padding(14.dp)
            .testTag("home_math_clock"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(150.dp)) {
            val r = size.minDimension / 2f
            val calendar = Calendar.getInstance().apply { timeInMillis = now }
            val hour = calendar.get(Calendar.HOUR)
            val minute = calendar.get(Calendar.MINUTE)
            val second = calendar.get(Calendar.SECOND)
            val currentMark = if (hour == 0) 12 else hour

            drawCircle(Color(0x14FFFFFF), r)
            drawCircle(Color(0x40FFFFFF), r, style = Stroke(1.5.dp.toPx()))

            Equations.forEachIndexed { index, equation ->
                val mark = index + 1
                val angle = Math.toRadians(mark * 30.0 - 90.0)
                val active = mark == currentMark
                val label = measurer.measure(
                    equation,
                    TextStyle(
                        color = if (active) accent else Color(0xCCFFFFFF),
                        fontSize = (if (active) r * 0.14f else r * 0.125f).toSp(),
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                )
                drawText(
                    label,
                    topLeft = Offset(
                        center.x + r * 0.80f * cos(angle).toFloat() - label.size.width / 2f,
                        center.y + r * 0.80f * sin(angle).toFloat() - label.size.height / 2f
                    )
                )
            }

            fun hand(degrees: Float, length: Float, width: Float, color: Color) {
                rotate(degrees) {
                    drawLine(color, center, Offset(center.x, center.y - r * length), width, StrokeCap.Round)
                }
            }
            hand((hour + minute / 60f) * 30f, 0.45f, 5.5.dp.toPx(), Color.White)
            hand((minute + second / 60f) * 6f, 0.62f, 3.5.dp.toPx(), Color.White)
            hand(second * 6f, 0.70f, 1.8.dp.toPx(), accent)
            drawCircle(accent, 5.dp.toPx())
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            val date = Date(now)
            Text(
                text = SimpleDateFormat(if (is24) "HH:mm" else "h:mm", Locale.getDefault()).format(date),
                color = Color.White,
                fontSize = 40.sp
            )
            Text(
                text = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(date),
                color = Color(0xCCFFFFFF),
                fontSize = 14.sp
            )
        }
    }
}
