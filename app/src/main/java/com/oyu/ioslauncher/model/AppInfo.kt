package com.oyu.ioslauncher.model

import androidx.compose.ui.graphics.ImageBitmap
import android.content.pm.LauncherActivityInfo

/**
 * ホーム画面 / アプリドロワーで扱う1アプリ分の情報。
 */
data class AppInfo(
    val label: String,
    val packageName: String,
    val className: String,
    val icon: ImageBitmap,
    val userHandle: android.os.UserHandle
)

/**
 * LauncherActivityInfo から AppInfo を作るための一意キー
 * (パッケージ名だけだと同一アプリの複数エントリを区別できないため)
 */
fun LauncherActivityInfo.uniqueKey(): String = "${componentName.packageName}/${componentName.className}"
