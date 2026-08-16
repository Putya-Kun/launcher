package com.oyu.ioslauncher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.oyu.ioslauncher.data.AppRepository
import com.oyu.ioslauncher.model.AppInfo
import com.oyu.ioslauncher.ui.drawer.AppDrawerScreen
import com.oyu.ioslauncher.ui.home.HomeScreen
import com.oyu.ioslauncher.ui.theme.IOSLauncherTheme
import kotlinx.coroutines.launch

private enum class Screen { HOME, DRAWER }

class MainActivity : ComponentActivity() {

    private lateinit var repository: AppRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        repository = AppRepository(applicationContext)

        setContent {
            IOSLauncherTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LauncherRoot(repository = repository)
                }
            }
        }
    }

    // ホームボタン相当の操作(このアプリがHOMEに設定されている場合、他アプリから
    // ホームへ戻ってきた時にも onNewIntent が呼ばれる。今は特別な処理はしていない)
    override fun onBackPressed() {
        // ランチャーではバックキーで自分自身を閉じない
    }
}

@androidx.compose.runtime.Composable
private fun LauncherRoot(repository: AppRepository) {
    var apps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var screen by remember { mutableStateOf(Screen.HOME) }
    val scope = rememberCoroutineScopeCompat()

    LaunchedEffect(Unit) {
        apps = repository.loadAllApps()
    }

    val dockApps = remember(apps) { apps.take(4) }
    val homeApps = remember(apps) { apps.drop(4) }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            if (targetState == Screen.DRAWER) {
                slideInVertically(initialOffsetY = { it }) togetherWith
                    slideOutVertically(targetOffsetY = { -it / 4 })
            } else {
                slideInVertically(initialOffsetY = { -it / 4 }) togetherWith
                    slideOutVertically(targetOffsetY = { it })
            }
        },
        label = "screen-transition"
    ) { target ->
        when (target) {
            Screen.HOME -> HomeScreen(
                allApps = homeApps,
                dockApps = dockApps,
                onAppTap = { app -> scope.launch { repository.launchApp(app) } },
                onOpenDrawer = { screen = Screen.DRAWER }
            )
            Screen.DRAWER -> AppDrawerScreen(
                allApps = apps,
                onAppTap = { app -> scope.launch { repository.launchApp(app) } },
                onClose = { screen = Screen.HOME }
            )
        }
    }
}

@androidx.compose.runtime.Composable
private fun rememberCoroutineScopeCompat() = androidx.compose.runtime.rememberCoroutineScope()
