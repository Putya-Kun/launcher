package com.oyu.ioslauncher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.oyu.ioslauncher.model.AppInfo
import com.oyu.ioslauncher.ui.theme.GlassLight
import com.oyu.ioslauncher.ui.theme.GlassStroke

/**
 * 画面下部に常時表示される「よく使うアプリ」のガラス風Dock。
 * iOS の Dock を意識し、角丸パネル + 半透明ホワイト + 薄いボーダーで
 * すりガラス風の質感を表現する。
 */
@Composable
fun Dock(
    apps: List<AppInfo>,
    onAppTap: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(34.dp))
            .background(
                Brush.verticalGradient(
                    listOf(GlassLight, GlassLight.copy(alpha = 0.25f))
                )
            )
            .border(1.dp, GlassStroke, RoundedCornerShape(34.dp))
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        apps.take(4).forEach { app ->
            AppIcon(app = app, showLabel = false, onTap = onAppTap)
        }
    }
}
