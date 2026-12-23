package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IslamicContentData
import com.example.data.IslamicUiState
import com.example.data.ZikrCategory
import com.example.data.ZikrItem
import com.example.ui.components.BottomScrollSpacer
import com.example.ui.components.OrnateCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.shareIslamicText
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.SuccessEmerald

@Composable
fun AzkarScreen(
    state: IslamicUiState,
    onIncrementZikr: (String, Int) -> Unit,
    onResetZikr: (String) -> Unit,
    onIncrementTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onSelectTasbihPreset: (Int) -> Unit,
    onSetTasbihTarget: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = Tasbih, 1 = Azkar

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Mode Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FilterChip(
                    selected = mode == 0,
                    onClick = { mode = 0 },
                    label = { Text("تەسبیحا ئەلکترۆنی", style = MaterialTheme.typography.titleSmall) },
                    leadingIcon = { Icon(Icons.Rounded.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_tasbih"),
                )
                FilterChip(
                    selected = mode == 1,
                    onClick = { mode = 1 },
                    label = { Text("ئەذکار و دوعا", style = MaterialTheme.typography.titleSmall) },
                    leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_azkar"),
                )
            }

            AnimatedContent(targetState = mode, label = "azkar_mode", modifier = Modifier.weight(1f)) { tab ->
                if (tab == 0) {
                    TasbihView(
                        state = state,
                        onIncrement = onIncrementTasbih,
                        onReset = onResetTasbih,
                        onSelectPreset = onSelectTasbihPreset,
                        onSetTarget = onSetTasbihTarget,
                    )
                } else {
                    AzkarLibraryView(
                        progressMap = state.azkarProgress,
                        onIncrementZikr = onIncrementZikr,
                        onResetZikr = onResetZikr,
                    )
                }
            }
        }
    }
}

@Composable
private fun TasbihView(
    state: IslamicUiState,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectPreset: (Int) -> Unit,
    onSetTarget: (Int) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val preset = IslamicContentData.tasbihPresets.getOrElse(state.selectedTasbihIndex) {
        IslamicContentData.tasbihPresets.first()
    }
    val rawProgress = if (state.tasbihTarget > 0) {
        (state.tasbihCount % state.tasbihTarget).let { mod ->
            if (state.tasbihCount > 0 && mod == 0) 1f else mod.toFloat() / state.tasbihTarget.toFloat()
        }
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tasbih_arc",
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val isCycleComplete = state.tasbihCount > 0 && state.tasbihTarget > 0 && state.tasbihCount % state.tasbihTarget == 0

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Preset Dhikr selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IslamicContentData.tasbihPresets.forEachIndexed { idx, pair ->
                FilterChip(
                    selected = idx == state.selectedTasbihIndex,
                    onClick = { onSelectPreset(idx) },
                    label = { Text(pair.first, fontFamily = AmiriFamily, fontSize = 15.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }

        // Selected Dhikr Display Card
        OrnateCard(highlight = isCycleComplete) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = preset.first,
                    fontFamily = AmiriFamily,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = preset.second,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Big Circular Interactive Tap Counter
        Box(
            modifier = Modifier
                .size(250.dp)
                .clip(CircleShape)
                .clickable {
                    val nextCount = state.tasbihCount + 1
                    val hitTarget = state.tasbihTarget > 0 && nextCount % state.tasbihTarget == 0
                    haptics.performHapticFeedback(
                        if (hitTarget) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                    )
                    onIncrement()
                }
                .testTag("tasbih_tap_button"),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val strokeWidth = 18.dp.toPx()
                val inset = strokeWidth / 2
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(inset, inset)

                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
                drawArc(
                    color = if (isCycleComplete) SuccessEmerald else primaryColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }

            Surface(
                modifier = Modifier.size(188.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, primaryColor.copy(alpha = 0.35f)),
                tonalElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "${state.tasbihCount}",
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCycleComplete) SuccessEmerald else primaryColor,
                    )
                    Text(
                        text = if (state.tasbihTarget > 0) "ئامانج: ${state.tasbihTarget}" else "بێ سنور",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isCycleComplete) "ما شاء الله! ✓" else "پەنجێ لێ بدە",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isCycleComplete) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Target Selector Chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(33, 99, 100, 1000).forEach { target ->
                FilterChip(
                    selected = state.tasbihTarget == target,
                    onClick = { onSetTarget(target) },
                    label = { Text("$target") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }

        // Footer Controls: Lifetime total + Reset
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusPillBadge(text = "کۆمێ گشتی: ${state.tasbihTotalLifetime}")
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.testTag("tasbih_reset_button"),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("سفرکرن")
            }
        }
    }
}

@Composable
private fun AzkarLibraryView(
    progressMap: Map<String, Int>,
    onIncrementZikr: (String, Int) -> Unit,
    onResetZikr: (String) -> Unit,
) {
    var selectedCategory by remember { mutableStateOf(ZikrCategory.MORNING) }
    val items = remember(selectedCategory) {
        IslamicContentData.azkarList.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ZikrCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.labelKu) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            items(items, key = { it.id }) { zikr ->
                ZikrCounterCard(
                    item = zikr,
                    currentCount = progressMap[zikr.id] ?: 0,
                    onTap = { onIncrementZikr(zikr.id, zikr.targetCount) },
                    onReset = { onResetZikr(zikr.id) },
                )
            }
            item { BottomScrollSpacer() }
        }
    }
}

@Composable
private fun ZikrCounterCard(
    item: ZikrItem,
    currentCount: Int,
    onTap: () -> Unit,
    onReset: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val done = currentCount >= item.targetCount
    val progress = (currentCount.toFloat() / item.targetCount.toFloat()).coerceIn(0f, 1f)

    OrnateCard(
        highlight = done,
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onTap()
            },
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = item.textAr,
                fontFamily = AmiriFamily,
                fontSize = 23.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
                color = if (done) SuccessEmerald else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = item.translationKu,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = item.virtueKu,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50.dp)),
                color = if (done) SuccessEmerald else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (done) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "تەمام بوو",
                            tint = SuccessEmerald,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    StatusPillBadge(
                        text = "$currentCount / ${item.targetCount}",
                        containerColor = if (done) SuccessEmerald.copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        contentColor = if (done) SuccessEmerald else MaterialTheme.colorScheme.primary,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onReset) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "سفرکرن",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = {
                            shareIslamicText(context, "${item.textAr}\n\n${item.translationKu}")
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "بڵاڤکرن",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
