package com.monolauncher.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.monolauncher.app.ui.DrawerScreen
import com.monolauncher.app.ui.HomeScreen
import com.monolauncher.app.ui.SettingsScreen
import com.monolauncher.app.ui.theme.Mono
import kotlinx.coroutines.delay

private enum class Screen { HOME, DRAWER, SETTINGS }

@Composable
fun MonoRoot(vm: LauncherViewModel, homeRequest: Int = 0) {
    var screenName by rememberSaveable { mutableStateOf(Screen.HOME.name) }
    val screen = Screen.valueOf(screenName)
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(homeRequest) {
        screenName = Screen.HOME.name
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) vm.refreshApps()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = screen != Screen.HOME) {
        screenName = Screen.HOME.name
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Mono.Black)
    ) {
        when (screen) {
            Screen.HOME -> HomeScreen(
                vm = vm,
                onOpenDrawer = { screenName = Screen.DRAWER.name },
                onOpenSettings = { screenName = Screen.SETTINGS.name }
            )

            Screen.DRAWER -> DrawerScreen(
                vm = vm,
                onBack = { screenName = Screen.HOME.name },
                onOpenSettings = { screenName = Screen.SETTINGS.name }
            )

            Screen.SETTINGS -> SettingsScreen(
                vm = vm,
                onBack = { screenName = Screen.HOME.name }
            )
        }

        vm.notice?.let { message ->
            Notice(message = message, onDismiss = { vm.notice = null })
        }
    }
}

@Composable
private fun Notice(message: String, onDismiss: () -> Unit) {
    LaunchedEffect(message) {
        delay(2400)
        onDismiss()
    }
    Box(
        Modifier
            .fillMaxSize()
            .padding(bottom = 48.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Text(
            text = message,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                letterSpacing = 0.5.sp,
                color = Mono.White
            ),
            modifier = Modifier
                .background(Mono.Gray800)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}
