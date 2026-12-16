package io.github.fun7772ei.onecompose.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PhotoAlbum
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PhotoAlbum
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.fun7772ei.onecompose.dialog.OnePopupMenu
import io.github.fun7772ei.onecompose.dialog.OnePopupMenuItem
import io.github.fun7772ei.onecompose.dialog.OneToastBanner
import io.github.fun7772ei.onecompose.navigation.OneFloatingBottomBar
import io.github.fun7772ei.onecompose.navigation.OneNavItem
import io.github.fun7772ei.onecompose.scaffold.OneBottomBarBehavior
import io.github.fun7772ei.onecompose.scaffold.OneScaffold
import io.github.fun7772ei.onecompose.scaffold.OneTopBarAction
import io.github.fun7772ei.onecompose.scaffold.OneTopBarStyle
import io.github.fun7772ei.onecompose.scaffold.rememberOneCollapsingTopBarState
import io.github.fun7772ei.onecompose.scaffold.rememberOneScrollChromeState
import io.github.fun7772ei.onecompose.theme.OneIcons
import io.github.fun7772ei.onecompose.theme.OneTheme
import kotlinx.coroutines.launch

private data class GalleryMonthSection(
    val title: String,
    val location: String,
    val count: Int,
    val hueSeed: Int,
)

/**
 * Mirrors Galaxy S25 One UI 9 Gallery (`com.sec.android.gallery3d`) scroll-reactive chrome:
 * - Slow downward scroll keeps the 4-tab floating bottom bar visible
 * - Fast downward swipe / flick fades out bottom bar, Go-To-Top (`^`) button, and top action pill
 * - Upward scroll / fling never hides the bar and immediately reveals it
 * - Stopping scroll (natural fling end or touch-stop release) immediately restores chrome
 * - 40dp circular Go-To-Top (`^`) button centered 8dp directly above the tab bar, auto-hiding 1.5s after idle
 */
@Composable
fun GalleryScrollDemoScreen(
    onNavigateBack: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val topBarState = rememberOneCollapsingTopBarState(expandable = false)

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var hideOnFastScroll by rememberSaveable { mutableStateOf(true) }
    var hideTopBarToo by rememberSaveable { mutableStateOf(true) }
    var menuExpanded by remember { mutableStateOf(false) }
    var toast by remember { mutableStateOf<String?>(null) }

    val behavior = if (hideOnFastScroll) {
        OneBottomBarBehavior.HideOnFastDownScroll
    } else {
        OneBottomBarBehavior.AlwaysVisible
    }
    val scrollChromeState = rememberOneScrollChromeState(behavior = behavior)

    val galleryTabs = remember {
        listOf(
            OneNavItem("pictures", "画像", Icons.Outlined.Image, Icons.Rounded.Image),
            OneNavItem("albums", "アルバム", Icons.Outlined.PhotoAlbum, Icons.Rounded.PhotoAlbum),
            OneNavItem("stories", "コレクション", Icons.Outlined.CollectionsBookmark, Icons.Rounded.CollectionsBookmark),
            OneNavItem("menu", "メニュー", Icons.Outlined.Menu, Icons.Rounded.Menu),
        )
    }

    val sections = remember {
        val locations = listOf("渋谷区・東京都", "倉敷市・岡山県", "京都市・京都府", "札幌市・北海道", "福岡市・福岡県", "那覇市・沖縄県")
        buildList {
            var idx = 0
            for (year in 2026 downTo 2022) {
                for (month in 12 downTo 1) {
                    if (year == 2026 && month > 12) continue
                    add(
                        GalleryMonthSection(
                            title = "${year}年${month}月",
                            location = locations[idx % locations.size],
                            count = 16,
                            hueSeed = idx * 37,
                        ),
                    )
                    idx++
                    if (size >= 32) break
                }
                if (size >= 32) break
            }
        }
    }

    OneScaffold(
        title = "ギャラリー",
        expandable = false,
        topBarStyle = OneTopBarStyle.FloatingOnScroll,
        topBarState = topBarState,
        onNavigateBack = onNavigateBack,
        bottomBarBehavior = behavior,
        scrollChromeState = scrollChromeState,
        hideTopBarOnFastDownScroll = hideTopBarToo,
        onGoToTop = {
            scope.launch {
                gridState.animateScrollToItem(0)
                topBarState.animateTo(collapsed = false)
            }
        },
        actions = {
            OneTopBarAction(onClick = { toast = "同期設定（デモ）" }) {
                Icon(Icons.Outlined.CloudOff, contentDescription = "同期設定", modifier = Modifier.size(22.dp))
            }
            OneTopBarAction(onClick = { toast = "検索（デモ）" }) {
                Icon(OneIcons.Search, contentDescription = "検索", modifier = Modifier.size(22.dp))
            }
            Box {
                OneTopBarAction(onClick = { menuExpanded = true }) {
                    Icon(OneIcons.MoreVert, contentDescription = "他のオプション", modifier = Modifier.size(22.dp))
                }
                OnePopupMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    OnePopupMenuItem(
                        text = "速い下スクロールで自動非表示",
                        selected = hideOnFastScroll,
                        onClick = {
                            hideOnFastScroll = !hideOnFastScroll
                            menuExpanded = false
                        },
                    )
                    OnePopupMenuItem(
                        text = "上部ツールバーも同時非表示",
                        selected = hideTopBarToo,
                        onClick = {
                            hideTopBarToo = !hideTopBarToo
                            menuExpanded = false
                        },
                    )
                }
            }
        },
        bottomBar = {
            OneFloatingBottomBar(
                items = galleryTabs,
                selectedIndex = selectedTab,
                onSelect = {
                    selectedTab = it
                    toast = "タブ切替：${galleryTabs[it].label}"
                },
                showLabels = true,
                useAccentSelection = false,
            )
        },
        snackbarHost = {
            toast?.let { msg ->
                OneToastBanner(message = msg, actionLabel = "OK", onActionClick = { toast = null })
            }
        },
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            state = gridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 4.dp,
                bottom = innerPadding.calculateBottomPadding() + 12.dp,
                start = 2.dp,
                end = 2.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            sections.forEachIndexed { sIdx, section ->
                item(
                    key = "header_${section.title}",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, top = if (sIdx == 0) 6.dp else 18.dp, bottom = 8.dp),
                    ) {
                        Text(
                            text = "${section.title}  ${section.location}",
                            style = OneTheme.typography.cardTitle.copy(fontWeight = FontWeight.Bold),
                            color = OneTheme.colors.textPrimary,
                            maxLines = 1,
                        )
                    }
                }
                items(
                    count = section.count,
                    key = { itemIdx -> "tile_${sIdx}_$itemIdx" },
                ) { itemIdx ->
                    val paletteIndex = (section.hueSeed + itemIdx * 13) % TilePalettes.size
                    val (c1, c2) = TilePalettes[paletteIndex]
                    val day = (section.count - itemIdx).coerceAtLeast(1)
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Brush.linearGradient(listOf(c1, c2))),
                        contentAlignment = Alignment.BottomEnd,
                    ) {
                        Text(
                            text = "${sIdx + 1}-$day",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(4.dp),
                        )
                    }
                }
            }
        }
    }
}

private val TilePalettes: List<Pair<Color, Color>> = listOf(
    Color(0xFF4A7C59) to Color(0xFF8FC0A9),
    Color(0xFF3A5A98) to Color(0xFF7CA6E0),
    Color(0xFFB56576) to Color(0xFFE56B6F),
    Color(0xFF6D597A) to Color(0xFFB56576),
    Color(0xFFD9822B) to Color(0xFFF2C14E),
    Color(0xFF2B6777) to Color(0xFF52AB98),
    Color(0xFF5B6C5D) to Color(0xFF9BB291),
    Color(0xFF7F4F24) to Color(0xFFB08968),
    Color(0xFF3D5A80) to Color(0xFF98C1D9),
    Color(0xFF9E2A2B) to Color(0xFFE09F3E),
    Color(0xFF2A9D8F) to Color(0xFFE9C46A),
    Color(0xFF264653) to Color(0xFF2A9D8F),
)
