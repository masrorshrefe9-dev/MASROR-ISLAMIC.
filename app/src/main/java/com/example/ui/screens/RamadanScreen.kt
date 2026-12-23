package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.IslamicContentData
import com.example.data.IslamicUiState
import com.example.data.RamadanDay
import com.example.ui.components.BottomScrollSpacer
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.OrnateCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.shareIslamicText
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.SuccessEmerald
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RamadanScreen(
    state: IslamicUiState,
    initialSection: Int = 0,
    onToggleFastedDay: (Int) -> Unit,
    onToggleJuz: (Int) -> Unit,
    onToggleGoodDeed: (String) -> Unit,
    onZakatCashChange: (String) -> Unit,
    onZakatGoldChange: (String) -> Unit,
    onZakatFamilyChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSection by remember(initialSection) { mutableIntStateOf(initialSection) }
    val sections = listOf("ئمساکیە", "خەتم و خێر", "دوعایێن رەمەزانێ", "زەکات و سەرڤترە")

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RamadanLanternHero(state = state)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                sections.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedSection == idx,
                        onClick = { selectedSection = idx },
                        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("ramadan_tab_$idx"),
                    )
                }
            }

            AnimatedContent(
                targetState = selectedSection,
                label = "ramadan_section",
                modifier = Modifier.weight(1f),
            ) { tab ->
                when (tab) {
                    0 -> ImsakiyahList(
                        days = state.ramadanDays,
                        onToggleFastedDay = onToggleFastedDay,
                    )
                    1 -> KhatamAndDeedsSection(
                        completedJuz = state.completedJuz,
                        completedDeeds = state.completedDeedsToday,
                        onToggleJuz = onToggleJuz,
                        onToggleGoodDeed = onToggleGoodDeed,
                    )
                    2 -> RamadanDuasList()
                    else -> ZakatCalculatorSection(
                        cashAmount = state.zakatCashAmount,
                        goldGrams = state.zakatGoldGrams,
                        familyCount = state.zakatFamilyCount,
                        onCashChange = onZakatCashChange,
                        onGoldChange = onZakatGoldChange,
                        onFamilyChange = onZakatFamilyChange,
                    )
                }
            }
        }
    }
}

@Composable
private fun RamadanLanternHero(state: IslamicUiState) {
    val fastedCount = state.fastedDays.size
    val progress = fastedCount / 30f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.45f)),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_ramadan_card),
                contentDescription = "فانوسا رەمەزانێ",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xCC061714),
                                Color(0xAA061714),
                                Color(0x44061714),
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "رەمەزانا پیرۆز",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneGold,
                        )
                        Text(
                            text = state.ramadanCountdownLabelKu,
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.85f),
                        )
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = state.ramadanCountdownValue,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = IvoryText,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "تۆمارا رۆژیا تە: $fastedCount ژ ٣٠ رۆژان",
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryText,
                        )
                        Text(
                            text = "خەتم: ${state.completedJuz.size}/30 جوز",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50.dp)),
                        color = BurnishedGold,
                        trackColor = Color(0x55FFFFFF),
                    )
                }
            }
        }
    }
}

@Composable
private fun ImsakiyahList(
    days: List<RamadanDay>,
    onToggleFastedDay: (Int) -> Unit,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        item(key = "header") {
            IslamicSectionHeader(
                title = "خشتێ ٣٠ رۆژێن رەمەزانێ (ئمساکیە)",
                icon = Icons.Rounded.CalendarMonth,
            )
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("رۆژ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text("پاشێڤ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text("سپێدە", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text("فتار", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("رۆژی", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(days, key = { it.dayNumber }) { day ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onToggleFastedDay(day.dayNumber) }
                    .testTag("ramadan_day_${day.dayNumber}"),
                shape = RoundedCornerShape(16.dp),
                color = when {
                    day.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    day.isFasted -> SuccessEmerald.copy(alpha = 0.12f)
                    else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (day.isToday) 1.5.dp else 1.dp,
                    color = when {
                        day.isToday -> MaterialTheme.colorScheme.primary
                        day.isFasted -> SuccessEmerald.copy(alpha = 0.45f)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    },
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.width(64.dp)) {
                        Text(
                            text = "رۆژا ${day.dayNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = day.gregorianLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(day.suhurTime, style = MaterialTheme.typography.labelLarge)
                        Text(day.fajrTime, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            day.iftarTime,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Icon(
                        imageVector = if (day.isFasted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "تۆمارکرنا رۆژیێ",
                        tint = if (day.isFasted) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        item { BottomScrollSpacer() }
    }
}

@Composable
private fun KhatamAndDeedsSection(
    completedJuz: Set<Int>,
    completedDeeds: Set<String>,
    onToggleJuz: (Int) -> Unit,
    onToggleGoodDeed: (String) -> Unit,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        item(key = "khatam_card") {
            IslamicSectionHeader(
                title = "خەتما قورئانا پیرۆز (٣٠ جوز)",
                icon = Icons.Rounded.AutoStories,
                trailing = { StatusPillBadge(text = "${completedJuz.size} / 30") },
            )
            OrnateCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LinearProgressIndicator(
                        progress = { completedJuz.size / 30f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                    Spacer(Modifier.height(4.dp))
                    for (row in 0 until 5) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            for (col in 1..6) {
                                val juz = row * 6 + col
                                val done = juz in completedJuz
                                Surface(
                                    onClick = { onToggleJuz(juz) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("juz_tile_$juz"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                    ),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$juz",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "deeds_header") {
            IslamicSectionHeader(
                title = "خێر و تاعەتێن رۆژانە",
                icon = Icons.Rounded.VolunteerActivism,
                trailing = { StatusPillBadge(text = "${completedDeeds.size} / ${IslamicContentData.dailyGoodDeeds.size}") },
            )
        }

        items(IslamicContentData.dailyGoodDeeds, key = { it.id }) { deed ->
            val done = deed.id in completedDeeds
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onToggleGoodDeed(deed.id) }
                    .testTag("deed_item_${deed.id}"),
                shape = RoundedCornerShape(16.dp),
                color = if (done) SuccessEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    if (done) SuccessEmerald.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = deed.titleKu,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = deed.subtitleKu,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (done) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
        item { BottomScrollSpacer() }
    }
}

@Composable
private fun RamadanDuasList() {
    val context = LocalContext.current
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        items(IslamicContentData.ramadanDuas, key = { it.id }) { dua ->
            OrnateCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusPillBadge(text = dua.titleKu)
                        IconButton(
                            onClick = {
                                shareIslamicText(context, "${dua.titleKu}\n\n${dua.textAr}\n\n${dua.translationKu}")
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "بڵاڤکرنا دوعایێ",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Text(
                        text = dua.textAr,
                        fontFamily = AmiriFamily,
                        fontSize = 23.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = dua.translationKu,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        item { BottomScrollSpacer() }
    }
}

@Composable
private fun ZakatCalculatorSection(
    cashAmount: String,
    goldGrams: String,
    familyCount: Int,
    onCashChange: (String) -> Unit,
    onGoldChange: (String) -> Unit,
    onFamilyChange: (Int) -> Unit,
) {
    val goldPriceUsdPerGram = 85.0
    val nisabUsd = 85.0 * goldPriceUsdPerGram // 85g gold standard
    val cash = cashAmount.toDoubleOrNull() ?: 0.0
    val goldGramsVal = goldGrams.toDoubleOrNull() ?: 0.0
    val totalWealth = cash + (goldGramsVal * goldPriceUsdPerGram)
    val zakatDue = if (totalWealth >= nisabUsd) totalWealth * 0.025 else 0.0
    val fitrPerPersonIqd = 3000L
    val totalFitrIqd = familyCount * fitrPerPersonIqd
    val nf = remember { NumberFormat.getNumberInstance(Locale.US) }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 20.dp),
    ) {
        item(key = "zakat_mal") {
            OrnateCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "حسابکەرێ زەکاتا مالێ (٢.٥٪)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    OutlinedTextField(
                        value = cashAmount,
                        onValueChange = onCashChange,
                        label = { Text("کۆمێ پارێ نەقدی (ب دۆلاری USD)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zakat_cash_input"),
                    )
                    OutlinedTextField(
                        value = goldGrams,
                        onValueChange = onGoldChange,
                        label = { Text("کێشا زێڕی (ب گرام)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zakat_gold_input"),
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "نیسابا زێڕی (٨٥ گرام): ~${nf.format(nisabUsd.toLong())} USD",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "کۆمێ سامانێ تە: ${nf.format(totalWealth.toLong())} USD",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (zakatDue > 0) {
                                    "زەکاتا فەرز: ${"%.2f".format(Locale.US, zakatDue)} USD"
                                } else {
                                    "سامانێ تە هێشتا نەگەهشتیە نیسابێ"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (zakatDue > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        item(key = "zakat_fitr") {
            OrnateCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "زەکاتا سەرڤترێ (ب دینارێ عێراقی)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "تێکڕایێ دیارکری بۆ هەر کەسەکی: ${nf.format(fitrPerPersonIqd)} دینار",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("ژمارا ئەندامێن خێزانێ:", style = MaterialTheme.typography.bodyLarge)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onFamilyChange(familyCount - 1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "کێمکرن")
                            }
                            Text(
                                text = "$familyCount",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp),
                            )
                            IconButton(onClick = { onFamilyChange(familyCount + 1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "زێدەکرن")
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SuccessEmerald.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "کۆمێ سەرڤترێ: ${nf.format(totalFitrIqd)} دینار",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = SuccessEmerald,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }
            }
        }
        item { BottomScrollSpacer() }
    }
}
