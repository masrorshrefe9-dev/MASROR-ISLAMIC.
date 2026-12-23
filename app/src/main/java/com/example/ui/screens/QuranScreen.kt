package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AllahName
import com.example.data.AllahNamesData
import com.example.data.IslamicContentData
import com.example.data.IslamicUiState
import com.example.data.SurahInfo
import com.example.ui.components.BottomScrollSpacer
import com.example.ui.components.OrnateCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.shareIslamicText
import com.example.ui.theme.AmiriFamily
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IvoryText

@Composable
fun QuranScreen(
    state: IslamicUiState,
    onOpenSurah: (SurahInfo) -> Unit,
    onCloseSurah: () -> Unit,
    onBookmarkSurah: (Int) -> Unit,
    onChangeFontSize: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.activeSurah != null) {
        BackHandler(onBack = onCloseSurah)
        SurahReaderView(
            surah = state.activeSurah,
            state = state,
            onBack = onCloseSurah,
            onBookmark = { onBookmarkSurah(state.activeSurah.number) },
            onChangeFontSize = onChangeFontSize,
            modifier = modifier,
        )
        return
    }

    var section by remember { mutableIntStateOf(0) } // 0 = 114 Surahs, 1 = 99 Names
    var query by remember { mutableStateOf("") }

    val filteredSurahs = remember(query) {
        if (query.isBlank()) IslamicContentData.allSurahs
        else IslamicContentData.allSurahs.filter {
            it.nameAr.contains(query, ignoreCase = true) ||
                it.nameKu.contains(query, ignoreCase = true) ||
                it.meaningKu.contains(query, ignoreCase = true) ||
                it.number.toString() == query.trim()
        }
    }

    val filteredNames = remember(query) {
        if (query.isBlank()) AllahNamesData.all99
        else AllahNamesData.all99.filter {
            it.nameAr.contains(query, ignoreCase = true) ||
                it.meaningKu.contains(query, ignoreCase = true) ||
                it.descriptionKu.contains(query, ignoreCase = true)
        }
    }

    val bookmarkedSurah = remember(state.bookmarkedSurahNumber) {
        IslamicContentData.allSurahs.firstOrNull { it.number == state.bookmarkedSurahNumber }
            ?: IslamicContentData.allSurahs.first()
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            QuranHeaderBanner(
                bookmarkedSurah = bookmarkedSurah,
                onContinue = { onOpenSurah(bookmarkedSurah) },
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = section == 0,
                    onClick = { section = 0 },
                    label = { Text("قورئانا پیرۆز (١١٤ سورەت)") },
                    leadingIcon = { Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.testTag("quran_tab_surahs"),
                )
                FilterChip(
                    selected = section == 1,
                    onClick = { section = 1 },
                    label = { Text("٩٩ ناڤێن خودێ") },
                    leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.testTag("quran_tab_names"),
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(if (section == 0) "ل ناڤێ سورەتێ یان ژمارێ بگەرە..." else "ل ناڤێ خودێ بگەرە...")
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "پاقژکرن")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input"),
            )

            AnimatedContent(targetState = section, label = "quran_list_switch", modifier = Modifier.weight(1f)) { tab ->
                if (tab == 0) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 20.dp),
                    ) {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            SurahRowCard(
                                surah = surah,
                                isBookmarked = surah.number == state.bookmarkedSurahNumber,
                                hasOffline = IslamicContentData.offlineSurahs.containsKey(surah.number),
                                onClick = { onOpenSurah(surah) },
                            )
                        }
                        item { BottomScrollSpacer() }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 20.dp),
                    ) {
                        items(filteredNames, key = { it.number }) { name ->
                            AllahNameCard(name)
                        }
                        item { BottomScrollSpacer() }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuranHeaderBanner(
    bookmarkedSurah: SurahInfo,
    onContinue: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.45f)),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_quran_banner),
                contentDescription = "نەخشێ ئیسلامی بۆ قورئانێ",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xDD061714), Color(0x99061714))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "قورئانا پیرۆز",
                        fontFamily = AmiriFamily,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold,
                    )
                    Text(
                        text = "هەمی ١١٤ سورەت ب ڕێنووسا عوسمانی و ٩٩ ناڤێن خودێ",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText.copy(alpha = 0.88f),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    onClick = onContinue,
                    shape = RoundedCornerShape(16.dp),
                    color = BurnishedGold.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("continue_reading_button"),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "نیشانا تە",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                        )
                        Text(
                            text = bookmarkedSurah.nameKu,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = IvoryText,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahRowCard(
    surah: SurahInfo,
    isBookmarked: Boolean,
    hasOffline: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("surah_item_${surah.number}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isBookmarked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (isBookmarked) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${surah.number}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = surah.nameKu,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (hasOffline) {
                            Spacer(Modifier.width(6.dp))
                            StatusPillBadge(text = "ئۆفلاین")
                        }
                    }
                    Text(
                        text = "${surah.meaningKu} • ${if (surah.isMeccan) "مەککی" else "مەدەنی"} • ${surah.ayahsCount} ئایەت",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = surah.nameAr,
                fontFamily = AmiriFamily,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun AllahNameCard(item: AllahName) {
    OrnateCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${item.number}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = item.meaningKu,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = item.descriptionKu,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = item.nameAr,
                fontFamily = AmiriFamily,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun SurahReaderView(
    surah: SurahInfo,
    state: IslamicUiState,
    onBack: () -> Unit,
    onBookmark: () -> Unit,
    onChangeFontSize: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isBookmarked = state.bookmarkedSurahNumber == surah.number

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            // Reader Toolbar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("surah_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "گەڕانەوە",
                        )
                    }
                    Column {
                        Text(
                            text = "سورەتا ${surah.nameKu}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${surah.ayahsCount} ئایەت • ${if (surah.isMeccan) "مەککی" else "مەدەنی"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onChangeFontSize(-2) }) {
                        Icon(Icons.Rounded.TextDecrease, contentDescription = "بچووککرنا فۆنتێ")
                    }
                    IconButton(onClick = { onChangeFontSize(2) }) {
                        Icon(Icons.Rounded.TextIncrease, contentDescription = "مەزنکرنا فۆنتێ")
                    }
                    IconButton(onClick = onBookmark, modifier = Modifier.testTag("bookmark_surah_button")) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "دانانا نیشانێ",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (state.isLoadingSurah) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text("بارکرنا سورەتا پیرۆز...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else if (state.surahLoadErrorKu != null && state.activeSurahAyahs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    OrnateCard {
                        Text(
                            text = state.surahLoadErrorKu,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp),
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                ) {
                    if (surah.number != 1 && surah.number != 9) {
                        item(key = "bismillah") {
                            OrnateCard(highlight = true) {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontFamily = AmiriFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                )
                            }
                        }
                    }

                    items(state.activeSurahAyahs, key = { it.numberInSurah }) { ayah ->
                        OrnateCard {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = ayah.textAr,
                                    fontFamily = AmiriFamily,
                                    fontSize = state.quranFontSizeSp.sp,
                                    lineHeight = (state.quranFontSizeSp * 1.75f).sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    StatusPillBadge(text = "ئایەت ${ayah.numberInSurah}")
                                    IconButton(
                                        onClick = {
                                            shareIslamicText(
                                                context,
                                                "${ayah.textAr}\n\n— سورەتا ${surah.nameKu} (${ayah.numberInSurah})",
                                            )
                                        },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "بڵاڤکرنا ئایەتێ",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
