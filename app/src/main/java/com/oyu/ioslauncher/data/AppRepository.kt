package com.oyu.ioslauncher.data

import android.content.Context
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Process
import androidx.compose.ui.graphics.asImageBitmap
import com.oyu.ioslauncher.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * PackageManager / LauncherApps を使って端末にインストールされている
 * 起動可能なアプリの一覧を取得するリポジトリ。
 *
 * LauncherApps を使う理由: PackageManager.queryIntentActivities より
 * マルチプロファイル(仕事用プロファイル等)に対応しやすく、ランチャー実装の定石。
 */
class AppRepository(private val context: Context) {

    private val launcherApps: LauncherApps =
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps

    suspend fun loadAllApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val result = mutableListOf<AppInfo>()
        for (profile in listOf(Process.myUserHandle())) {
            val activities = launcherApps.getActivityList(null, profile)
            for (activity in activities) {
                val bitmap = drawableToBitmap(activity.getIcon(0))
                result += AppInfo(
                    label = activity.label.toString(),
                    packageName = activity.componentName.packageName,
                    className = activity.componentName.className,
                    icon = bitmap.asImageBitmap(),
                    userHandle = profile
                )
            }
        }
        result.sortedBy { it.label.lowercase() }
    }

    fun launchApp(app: AppInfo) {
        val component = android.content.ComponentName(app.packageName, app.className)
        launcherApps.startMainActivity(component, app.userHandle, null, null)
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        val width = drawable.intrinsicWidth.coerceAtLeast(1)
        val height = drawable.intrinsicHeight.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
}
