package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IslamicUiState
import com.example.data.NotificationSettings
import com.example.ui.components.BottomScrollSpacer
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.OrnateCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.SuccessEmerald
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ToolsSettingsScreen(
    state: IslamicUiState,
    onOpenCityPicker: () -> Unit,
    onToggleTheme: () -> Unit,
    onUpdateNotifications: (NotificationSettings) -> Unit,
    onSetHijriOffset: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "qibla") {
                IslamicSectionHeader(
                    title = "قبلانما (ئاڕاستەیا کەعبەیا پیرۆز)",
                    icon = Icons.Rounded.Explore,
                )
                QiblaCompassCard(
                    cityNameKu = state.selectedCity.nameKu,
                    qiblaBearing = state.qiblaBearingDegrees,
                    distanceKm = state.distanceToKaabaKm,
                )
            }

            item(key = "city") {
                IslamicSectionHeader(
                    title = "باژێڕ و دەم",
                    icon = Icons.Rounded.LocationOn,
                )
                OrnateCard(
                    modifier = Modifier.clickable(onClick = onOpenCityPicker)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = state.selectedCity.nameKu,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${state.selectedCity.countryKu} • ${state.hijriDate.formattedKu}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenCityPicker,
                            modifier = Modifier.testTag("settings_change_city_button"),
                        ) {
                            Text("گوهۆڕین")
                        }
                    }
                }
            }

            item(key = "notifications") {
                IslamicSectionHeader(
                    title = "ئاگەهدارکرنێن بانگا و رەمەزانێ",
                    icon = Icons.Rounded.NotificationsActive,
                )
                NotificationSettingsCard(
                    settings = state.notificationSettings,
                    onUpdate = onUpdateNotifications,
                    onSendTest = onSendTestNotification,
                )
            }

            item(key = "appearance") {
                IslamicSectionHeader(
                    title = "ڕووکار و ڕێکخستن",
                    icon = Icons.Rounded.Settings,
                )
                OrnateCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.DarkMode,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.width(10.dp))
                                Text("ڕووکارێ شەڤێ (Dark Mode)", style = MaterialTheme.typography.bodyLarge)
                            }
                            Switch(
                                checked = state.darkTheme,
                                onCheckedChange = { onToggleTheme() },
                                modifier = Modifier.testTag("settings_dark_mode_switch"),
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text("ڕاستڤەکرنا رۆژا کۆچی (هیجری)", style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = state.hijriDate.formattedKu,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onSetHijriOffset(state.hijriOffsetDays - 1) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "کێمکرنا رۆژێ")
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = if (state.hijriOffsetDays > 0) "+${state.hijriOffsetDays}" else "${state.hijriOffsetDays}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp),
                                    )
                                }
                                IconButton(onClick = { onSetHijriOffset(state.hijriOffsetDays + 1) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "زێدەکرنا رۆژێ")
                                }
                            }
                        }
                    }
                }
            }

            item { BottomScrollSpacer() }
        }
    }
}

@Composable
private fun QiblaCompassCard(
    cityNameKu: String,
    qiblaBearing: Float,
    distanceKm: Int,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var azimuthDegrees by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotSensor == null && (accelSensor == null || magSensor == null)) {
            sensorAvailable = false
            return@DisposableEffect onDispose {}
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false
        val rotationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rotationOk = when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        true
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                        if (hasMag) SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic) else false
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                        if (hasGravity) SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic) else false
                    }
                    else -> false
                }
                if (!rotationOk) return

                val screenRotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                val (axisX, axisY) = when (screenRotation) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
                SensorManager.getOrientation(remappedMatrix, orientation)
                val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                azimuthDegrees = deg
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotSensor != null) {
            sensorManager.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose { sensorManager.unregisterListener(listener) }
    }

    val diffRaw = ((qiblaBearing - azimuthDegrees + 540f) % 360f) - 180f
    val isAligned = sensorAvailable && abs(diffRaw) <= 6f
    val animatedNeedleAngle by animateFloatAsState(
        targetValue = if (sensorAvailable) qiblaBearing - azimuthDegrees else qiblaBearing,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "qibla_needle",
    )

    LaunchedEffect(isAligned) {
        if (isAligned) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline

    OrnateCard(highlight = isAligned) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusPillBadge(text = "$cityNameKu • $distanceKm کم")
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    StatusPillBadge(
                        text = "${qiblaBearing.toInt()}°",
                        containerColor = if (isAligned) SuccessEmerald.copy(alpha = 0.22f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        contentColor = if (isAligned) SuccessEmerald else MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = size.minDimension / 2 - 10.dp.toPx()

                    // Outer decorative circle
                    drawCircle(
                        color = if (isAligned) SuccessEmerald else outlineColor.copy(alpha = 0.55f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = if (isAligned) 4.dp.toPx() else 2.dp.toPx()),
                    )
                    drawCircle(
                        color = (if (isAligned) SuccessEmerald else primaryColor).copy(alpha = 0.08f),
                        radius = radius - 14.dp.toPx(),
                        center = center,
                    )

                    // Degree ticks
                    for (i in 0 until 36) {
                        val angleRad = Math.toRadians((i * 10).toDouble())
                        val inner = if (i % 9 == 0) radius - 16.dp.toPx() else radius - 8.dp.toPx()
                        val start = Offset(
                            center.x + inner * cos(angleRad).toFloat(),
                            center.y + inner * sin(angleRad).toFloat(),
                        )
                        val end = Offset(
                            center.x + radius * cos(angleRad).toFloat(),
                            center.y + radius * sin(angleRad).toFloat(),
                        )
                        drawLine(
                            color = if (i % 9 == 0) BurnishedGold else outlineColor.copy(alpha = 0.5f),
                            start = start,
                            end = end,
                            strokeWidth = if (i % 9 == 0) 3.dp.toPx() else 1.dp.toPx(),
                        )
                    }

                    // Rotating Qibla Pointer Needle
                    rotate(degrees = animatedNeedleAngle, pivot = center) {
                        val arrowPath = Path().apply {
                            moveTo(center.x, center.y - radius + 18.dp.toPx())
                            lineTo(center.x - 14.dp.toPx(), center.y + 8.dp.toPx())
                            lineTo(center.x, center.y - 6.dp.toPx())
                            lineTo(center.x + 14.dp.toPx(), center.y + 8.dp.toPx())
                            close()
                        }
                        drawPath(
                            path = arrowPath,
                            color = if (isAligned) SuccessEmerald else BurnishedGold,
                        )
                    }

                    drawCircle(
                        color = if (isAligned) SuccessEmerald else primaryColor,
                        radius = 7.dp.toPx(),
                        center = center,
                    )
                }
            }

            Text(
                text = when {
                    isAligned -> "ما شاء الله! ڕوویا تە ڕاستە بەر ب کەعبەیا پیرۆز"
                    sensorAvailable -> "مۆبایلا خۆ بەر ب ئاڕاستەیا تیرێ زێڕین بزڤڕینە"
                    else -> "ئەڤ ئامیرە سێنسۆرێ موگناتیسی نینە • زاویێ قبلێ ژ باکور ${qiblaBearing.toInt()}° یە"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (isAligned) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isAligned) FontWeight.Bold else FontWeight.Normal,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun NotificationSettingsCard(
    settings: NotificationSettings,
    onUpdate: (NotificationSettings) -> Unit,
    onSendTest: () -> Unit,
) {
    OrnateCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            NotificationToggleRow(
                label = "چالاککرنا هەمی ئاگەهدارکرنان",
                checked = settings.masterEnabled,
                onCheckedChange = { onUpdate(settings.copy(masterEnabled = it)) },
                tag = "alert_master_switch",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            NotificationToggleRow(
                label = "بانگێ سپێدێ (فجر)",
                checked = settings.fajrEnabled && settings.masterEnabled,
                enabled = settings.masterEnabled,
                onCheckedChange = { onUpdate(settings.copy(fajrEnabled = it)) },
            )
            NotificationToggleRow(
                label = "بانگێ نیڤرۆ (ظهر)",
                checked = settings.dhuhrEnabled && settings.masterEnabled,
                enabled = settings.masterEnabled,
                onCheckedChange = { onUpdate(settings.copy(dhuhrEnabled = it)) },
            )
            NotificationToggleRow(
                label = "بانگێ ئێڤاری (عصر)",
                checked = settings.asrEnabled && settings.masterEnabled,
                enabled = settings.masterEnabled,
                onCheckedChange = { onUpdate(settings.copy(asrEnabled = it)) },
            )
            NotificationToggleRow(
                label = "بانگێ مەغرەب / فتارێ",
                checked = settings.maghribEnabled && settings.masterEnabled,
                enabled = settings.masterEnabled,
                onCheckedChange = { onUpdate(settings.copy(maghribEnabled = it)) },
            )
            NotificationToggleRow(
                label = "بانگێ عەیشا (عشاء)",
                checked = settings.ishaEnabled && settings.masterEnabled,
                enabled = settings.masterEnabled,
                onCheckedChange = { onUpdate(settings.copy(ishaEnabled = it)) },
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            NotificationToggleRow(
                label = "بیرئینانا پاشێڤێ (٣٠ خۆلەک بەری سپێدێ)",
                checked = settings.suhurReminderEnabled && settings.masterEnabled,
                enabled = settings.masterEnabled,
                onCheckedChange = { onUpdate(settings.copy(suhurReminderEnabled = it)) },
            )
            NotificationToggleRow(
                label = "بیرئینانا فتارێ",
                checked = settings.iftarReminderEnabled && settings.masterEnabled,
                enabled = settings.masterEnabled,
                onCheckedChange = { onUpdate(settings.copy(iftarReminderEnabled = it)) },
            )

            Text(
                text = "ئاگەهدارکرنا فتارێ چەند خۆلەک بەری بانگی بیت؟",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15, 30).forEach { min ->
                    FilterChip(
                        selected = settings.reminderMinutesBefore == min,
                        onClick = { onUpdate(settings.copy(reminderMinutesBefore = min)) },
                        label = { Text("$min خ") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onSendTest,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("test_notification_button"),
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("تێستکرنا ئاگەهدارکرنێ")
            }
        }
    }
}

@Composable
private fun NotificationToggleRow(
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
    tag: String? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            modifier = if (tag != null) Modifier.testTag(tag) else Modifier,
        )
    }
}
