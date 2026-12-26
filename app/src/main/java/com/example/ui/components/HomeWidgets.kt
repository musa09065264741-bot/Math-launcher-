package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeviceTelemetry
import com.example.data.HomeWidgetType
import com.example.ui.theme.GlassDarkBorder
import com.example.ui.theme.GlassDarkFill
import com.example.ui.theme.GlassLightBorder
import com.example.ui.theme.GlassLightFill
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.SpaceGrotesk
import com.example.ui.theme.StatusPositive
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeWidgetCard(
    type: HomeWidgetType,
    isLightWallpaper: Boolean,
    telemetry: DeviceTelemetry,
    mathInput: String,
    mathResult: String,
    onMathInputChange: (String) -> Unit,
    onSearchTap: () -> Unit,
    onOpenLockStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (type) {
        HomeWidgetType.CLOCK_DATE -> ClockDateWidget(
            telemetry = telemetry,
            isLightWallpaper = isLightWallpaper,
            onClick = onOpenLockStudio,
            modifier = modifier
        )
        HomeWidgetType.QUICK_SEARCH -> QuickSearchWidget(
            isLightWallpaper = isLightWallpaper,
            onTap = onSearchTap,
            modifier = modifier
        )
        HomeWidgetType.BATTERY_STATUS -> BatteryWidget(
            telemetry = telemetry,
            isLightWallpaper = isLightWallpaper,
            modifier = modifier
        )
        HomeWidgetType.MATH_CALC -> QuickFormulaWidget(
            input = mathInput,
            result = mathResult,
            isLightWallpaper = isLightWallpaper,
            onInputChange = onMathInputChange,
            modifier = modifier
        )
    }
}

@Composable
private fun ClockDateWidget(
    telemetry: DeviceTelemetry,
    isLightWallpaper: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateObj = remember(telemetry.currentTimeMillis) { Date(telemetry.currentTimeMillis) }
    val timeText = remember(telemetry.currentTimeMillis / 30_000L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(dateObj)
    }
    val dateText = remember(telemetry.currentTimeMillis / 60_000L) {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(dateObj)
    }
    val fg = if (isLightWallpaper) Color(0xFF10151F) else Color(0xFFF6F8FC)
    val sub = fg.copy(alpha = 0.72f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag("widget_clock_date")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = SpaceGrotesk,
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-2.5).sp
                ),
                color = fg
            )
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                Text(
                    text = "${telemetry.batteryPercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                    color = if (telemetry.isCharging) StatusPositive else sub
                )
                Spacer(modifier = Modifier.height(2.dp))
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Customize clock in Lock Screen Studio",
                    tint = sub,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Text(
            text = dateText.uppercase(Locale.getDefault()),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMono,
                letterSpacing = 1.6.sp
            ),
            color = sub
        )
    }
}

@Composable
private fun QuickSearchWidget(
    isLightWallpaper: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fill = if (isLightWallpaper) GlassLightFill else GlassDarkFill
    val border = if (isLightWallpaper) GlassLightBorder else GlassDarkBorder
    val fg = if (isLightWallpaper) Color(0xFF151B26) else Color(0xFFEFF3FA)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(fill)
            .border(0.8.dp, border, RoundedCornerShape(26.dp))
            .clickable(onClick = onTap)
            .padding(horizontal = 18.dp)
            .testTag("widget_quick_search"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "Search installed apps",
            tint = fg.copy(alpha = 0.72f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "Search apps, utilities, studios...",
            style = MaterialTheme.typography.bodyMedium,
            color = fg.copy(alpha = 0.65f),
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "f(x)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun BatteryWidget(
    telemetry: DeviceTelemetry,
    isLightWallpaper: Boolean,
    modifier: Modifier = Modifier
) {
    val fill = if (isLightWallpaper) GlassLightFill else GlassDarkFill
    val border = if (isLightWallpaper) GlassLightBorder else GlassDarkBorder
    val fg = if (isLightWallpaper) Color(0xFF151B26) else Color(0xFFF3F6FB)
    val accent = if (telemetry.isCharging) StatusPositive else MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(fill)
            .border(0.8.dp, border, RoundedCornerShape(22.dp))
            .padding(16.dp)
            .testTag("widget_battery_status")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (telemetry.isCharging) {
                        Icons.Outlined.BatteryChargingFull
                    } else {
                        Icons.Outlined.BatteryStd
                    },
                    contentDescription = "Battery status",
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (telemetry.isCharging) "CHARGING" else "POWER",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                    color = fg.copy(alpha = 0.68f)
                )
            }
            Text(
                text = "${telemetry.batteryPercent}%",
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = SpaceGrotesk),
                color = fg
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { telemetry.batteryPercent / 100f },
            color = accent,
            trackColor = fg.copy(alpha = 0.14f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
private fun QuickFormulaWidget(
    input: String,
    result: String,
    isLightWallpaper: Boolean,
    onInputChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val fill = if (isLightWallpaper) GlassLightFill else GlassDarkFill
    val border = if (isLightWallpaper) GlassLightBorder else GlassDarkBorder
    val fg = if (isLightWallpaper) Color(0xFF151B26) else Color(0xFFF3F6FB)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(fill)
            .border(0.8.dp, border, RoundedCornerShape(22.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("widget_math_calc")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Calculate,
                contentDescription = "Quick formula calculator",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "QUICK FORMULA",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = fg.copy(alpha = 0.68f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (input.isEmpty()) {
                    Text(
                        text = "Try (14 + 28) * 3.5",
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMono),
                        color = fg.copy(alpha = 0.42f)
                    )
                }
                BasicTextField(
                    value = input,
                    onValueChange = onInputChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = JetBrainsMono,
                        color = fg
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("math_widget_input")
                )
            }
            if (input.isNotEmpty()) {
                IconButton(onClick = { onInputChange("") }) {
                    Icon(
                        imageVector = Icons.Outlined.Clear,
                        contentDescription = "Clear formula",
                        tint = fg.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        AnimatedVisibility(visible = result.isNotEmpty()) {
            Text(
                text = "= $result",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = SpaceGrotesk,
                    color = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
