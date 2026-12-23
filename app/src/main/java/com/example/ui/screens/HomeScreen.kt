package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppTab
import com.example.data.IslamicUiState
import com.example.data.PrayerKey
import com.example.data.PrayerTimeItem
import com.example.ui.components.BottomScrollSpacer
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.OrnateCard
import com.example.ui.components.OrnateDivider
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.shareIslamicText
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.SuccessEmerald

@Composable
fun HomeScreen(
    state: IslamicUiState,
    onSelectTab: (AppTab) -> Unit,
    onOpenCityPicker: () -> Unit,
    onToggleTheme: () -> Unit,
    onRefreshPrayers: () -> Unit,
    onTogglePrayerCompleted: (PrayerKey) -> Unit,
    onTogglePrayerAlert: (PrayerKey) -> Unit,
    onNavigateToRamadanZakat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "hero") {
                RamadanHeroCard(
                    state = state,
                    onOpenCityPicker = onOpenCityPicker,
                    onToggleTheme = onToggleTheme,
                )
            }

            item(key = "quick_actions") {
                QuickActionsRow(
                    onQibla = { onSelectTab(AppTab.TOOLS) },
                    onTasbih = { onSelectTab(AppTab.AZKAR) },
                    onQuran = { onSelectTab(AppTab.QURAN) },
                    onZakat = onNavigateToRamadanZakat,
                )
            }

            item(key = "prayer_header") {
                IslamicSectionHeader(
                    title = "دەمێن بانگا یێن ئەمڕۆ",
                    icon = Icons.Rounded.NightsStay,
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusPillBadge(
                                text = if (state.prayerSourceIsLive) "زیندی" else "ئۆفلاین",
                                containerColor = if (state.prayerSourceIsLive) {
                                    SuccessEmerald.copy(alpha = 0.18f)
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                },
                                contentColor = if (state.prayerSourceIsLive) {
                                    SuccessEmerald
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                            )
                            Spacer(Modifier.width(4.dp))
                            IconButton(
                                onClick = onRefreshPrayers,
                                modifier = Modifier.testTag("refresh_prayers_button"),
                            ) {
                                if (state.isRefreshingPrayers) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "نووکرنا دەمێن بانگا",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    },
                )
            }

            items(state.prayerTimes, key = { it.key.id }) { item ->
                PrayerTimeRow(
                    item = item,
                    onToggleCompleted = { onTogglePrayerCompleted(item.key) },
                    onToggleAlert = { onTogglePrayerAlert(item.key) },
                )
            }

            item(key = "completed_summary") {
                val doneCount = state.completedPrayersToday.size
                OrnateCard(highlight = doneCount == 5) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "نڤێژێن ئەمڕۆ",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (doneCount == 5) {
                                    "ما شاء الله! هەمی نڤێژێن ئەمڕۆ هاتنە کرن"
                                } else {
                                    "پەنجێ ل بازنەیێ بدە بۆ تۆمارکرنا نڤێژان"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        StatusPillBadge(
                            text = "$doneCount / 5",
                            containerColor = if (doneCount == 5) {
                                SuccessEmerald.copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            },
                            contentColor = if (doneCount == 5) {
                                SuccessEmerald
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                        )
                    }
                }
            }

            item(key = "wisdom") {
                OrnateDivider()
                OrnateCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPillBadge(text = state.dailyWisdom.kindKu)
                            IconButton(
                                onClick = {
                                    shareIslamicText(
                                        context,
                                        "${state.dailyWisdom.textAr}\n\n${state.dailyWisdom.translationKu}\n(${state.dailyWisdom.sourceKu})",
                                    )
                                },
                                modifier = Modifier.testTag("share_wisdom_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "بڵاڤکرن",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        Text(
                            text = state.dailyWisdom.textAr,
                            fontFamily = AmiriFamily,
                            fontSize = 22.sp,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Text(
                            text = state.dailyWisdom.translationKu,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Text(
                            text = state.dailyWisdom.sourceKu,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            item(key = "spacer") { BottomScrollSpacer() }
        }
    }
}

@Composable
private fun RamadanHeroCard(
    state: IslamicUiState,
    onOpenCityPicker: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(254.dp),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.45f)),
        tonalElevation = 8.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_ramadan_hero),
                contentDescription = "دیمەنێ شەڤا رەمەزانێ",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x99061714),
                                Color(0x66061714),
                                Color(0xE8061714),
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top Bar: App Title + City + Theme Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onOpenCityPicker,
                        shape = RoundedCornerShape(50.dp),
                        color = Color(0x990B2A24),
                        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("city_picker_chip"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "باژێڕ",
                                tint = BurnishedGold,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = state.selectedCity.nameKu,
                                style = MaterialTheme.typography.labelLarge,
                                color = IvoryText,
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x880B2A24))
                            .testTag("theme_toggle_button"),
                    ) {
                        Icon(
                            imageVector = if (state.darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "گوهۆڕینا رەنگێ شاشێ",
                            tint = ChampagneGold,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                // Center: Next Prayer Countdown
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "بانگێ داهاتی: ${state.nextPrayerNameKu}",
                        style = MaterialTheme.typography.titleSmall,
                        color = ChampagneGold,
                    )
                    Spacer(Modifier.height(2.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = state.nextPrayerCountdown,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = IvoryText,
                            letterSpacing = 2.sp,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = BurnishedGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = state.ramadanCountdownLabelKu,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                            )
                            Spacer(Modifier.width(6.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = state.ramadanCountdownValue,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = IvoryText,
                                )
                            }
                        }
                    }
                }

                // Bottom Dates
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${state.dayOfWeekKu} • ${state.gregorianDateLabelKu}",
                        style = MaterialTheme.typography.labelMedium,
                        color = IvoryText.copy(alpha = 0.88f),
                    )
                    Text(
                        text = state.hijriDate.formattedKu,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionsRow(
    onQibla: () -> Unit,
    onTasbih: () -> Unit,
    onQuran: () -> Unit,
    onZakat: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        QuickActionTile(
            title = "قبلانما",
            icon = Icons.Rounded.Explore,
            onClick = onQibla,
            tag = "quick_qibla",
            modifier = Modifier.weight(1f),
        )
        QuickActionTile(
            title = "تەسبیح",
            icon = Icons.Rounded.Fingerprint,
            onClick = onTasbih,
            tag = "quick_tasbih",
            modifier = Modifier.weight(1f),
        )
        QuickActionTile(
            title = "قورئان",
            icon = Icons.Rounded.AutoStories,
            onClick = onQuran,
            tag = "quick_quran",
            modifier = Modifier.weight(1f),
        )
        QuickActionTile(
            title = "زەکات",
            icon = Icons.Rounded.Calculate,
            onClick = onZakat,
            tag = "quick_zakat",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(78.dp)
            .testTag(tag),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PrayerTimeRow(
    item: PrayerTimeItem,
    onToggleCompleted: () -> Unit,
    onToggleAlert: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = if (item.isNext) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "prayer_bg",
    )
    val borderColor = if (item.isNext) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = item.key.isObligatory, onClick = onToggleCompleted)
            .testTag("prayer_row_${item.key.id}"),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (item.isNext) 1.5.dp else 1.dp, borderColor),
        tonalElevation = if (item.isNext) 6.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (item.isNext) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = prayerIcon(item.key),
                        contentDescription = null,
                        tint = if (item.isNext) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.key.labelKu,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isNext) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                        )
                        if (item.isNext) {
                            Spacer(Modifier.width(8.dp))
                            StatusPillBadge(text = "داهاتی")
                        }
                    }
                    Text(
                        text = item.key.labelAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = item.formatted24h,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (item.isNext) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                    )
                }

                if (item.key.isObligatory) {
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = onToggleCompleted,
                        modifier = Modifier.testTag("prayer_check_${item.key.id}"),
                    ) {
                        Icon(
                            imageVector = if (item.isCompleted) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.RadioButtonUnchecked
                            },
                            contentDescription = "تۆمارکرنا نڤێژێ",
                            tint = if (item.isCompleted) SuccessEmerald
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = onToggleAlert,
                        modifier = Modifier.testTag("prayer_alert_${item.key.id}"),
                    ) {
                        Icon(
                            imageVector = if (item.alertEnabled) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Outlined.NotificationsOff
                            },
                            contentDescription = "ئاگەهدارکرنا بانگی",
                            tint = if (item.alertEnabled) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else {
                    Spacer(Modifier.width(12.dp))
                }
            }
        }
    }
}

private fun prayerIcon(key: PrayerKey): ImageVector = when (key) {
    PrayerKey.FAJR -> Icons.Rounded.WbTwilight
    PrayerKey.SUNRISE -> Icons.Rounded.WbSunny
    PrayerKey.DHUHR -> Icons.Rounded.WbSunny
    PrayerKey.ASR -> Icons.Rounded.WbTwilight
    PrayerKey.MAGHRIB -> Icons.Rounded.Bedtime
    PrayerKey.ISHA -> Icons.Rounded.NightsStay
}
