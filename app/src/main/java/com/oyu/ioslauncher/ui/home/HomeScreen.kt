package com.oyu.ioslauncher.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.oyu.ioslauncher.model.AppInfo
import com.oyu.ioslauncher.ui.theme.TextSecondary
import com.oyu.ioslauncher.ui.theme.WallpaperBottom
import com.oyu.ioslauncher.ui.theme.WallpaperMid
import com.oyu.ioslauncher.ui.theme.WallpaperTop

private const val APPS_PER_PAGE = 20 // 4列 x 5行

/**
 * ホーム画面本体。
 * - iOS風グラデーション壁紙
 * - 複数ページをまたぐ4列グリッドのアプリアイコン
 * - ページインジケータ(ドット)
 * - 下部固定のガラス風 Dock
 * - 画面下端からの上方向スワイプでアプリドロワーを開く
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    allApps: List<AppInfo>,
    dockApps: List<AppInfo>,
    onAppTap: (AppInfo) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val pages = allApps.chunked(APPS_PER_PAGE)
    val pageCount = if (pages.isEmpty()) 1 else pages.size
    val pagerState = rememberPagerState(pageCount = { pageCount })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(WallpaperTop, WallpaperMid, WallpaperBottom)
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.statusBarsPadding().height(24.dp))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { pageIndex ->
                val pageApps = pages.getOrElse(pageIndex) { emptyList() }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(pageApps) { app ->
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                            AppIcon(app = app, onTap = onAppTap)
                        }
                    }
                }
            }

            PageIndicator(pageCount = pageCount, currentPage = pagerState.currentPage)

            Spacer(modifier = Modifier.height(8.dp))

            Dock(apps = dockApps, onAppTap = onAppTap)

            // ホームインジケータ相当。ここを上にドラッグしてアプリドロワーを開く。
            SwipeUpHandle(onSwipeUp = onOpenDrawer)
        }
    }
}

@Composable
private fun PageIndicator(pageCount: Int, currentPage: Int) {
    if (pageCount <= 1) return
    Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
    ) {
        repeat(pageCount) { index ->
            val active = index == currentPage
            Box(
                modifier = Modifier
                    .padding(3.dp)
                    .size(if (active) 7.dp else 6.dp)
                    .clip(CircleShape)
                    .background(if (active) Color.White else TextSecondary.copy(alpha = 0.4f))
            )
        }
    }
}

@Composable
private fun SwipeUpHandle(onSwipeUp: () -> Unit) {
    var dragged = 0f
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragged = 0f },
                    onVerticalDrag = { change, delta ->
                        dragged += delta
                        change.consume()
                    },
                    onDragEnd = {
                        if (dragged < -60f) onSwipeUp()
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(5.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.6f))
        )
    }
}
