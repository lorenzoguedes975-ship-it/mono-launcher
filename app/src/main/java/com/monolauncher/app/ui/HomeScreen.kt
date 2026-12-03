package com.monolauncher.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monolauncher.app.LauncherViewModel
import com.monolauncher.app.model.AppEntry
import com.monolauncher.app.service.LockAccessibilityService
import com.monolauncher.app.ui.components.AppMenuOverlay
import com.monolauncher.app.ui.components.MonoAlertDialog
import com.monolauncher.app.ui.components.PixelBattery
import com.monolauncher.app.ui.components.RenameDialog
import com.monolauncher.app.ui.theme.Mono
import com.monolauncher.app.util.QuickActions
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    vm: LauncherViewModel,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var battery by remember { mutableIntStateOf(50) }
    var charging by remember { mutableStateOf(false) }
    var drag by remember { mutableStateOf(Offset.Zero) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var menuEntry by remember { mutableStateOf<AppEntry?>(null) }
    var renameEntry by remember { mutableStateOf<AppEntry?>(null) }
    var uninstallEntry by remember { mutableStateOf<AppEntry?>(null) }

    LaunchedEffect(Unit) {
        // Atualiza uma vez por minuto, alinhado à virada do relógio: leve na bateria.
        while (true) {
            now = LocalDateTime.now()
            battery = readBatteryLevel(context)
            charging = readCharging(context)
            val untilNextMinute = 60_000L - (System.currentTimeMillis() % 60_000L)
            delay(untilNextMinute + 50L)
        }
    }

    val clock = remember(now.hour, now.minute) {
        now.format(DateTimeFormatter.ofPattern("HH:mm", Locale("pt", "BR")))
    }
    val date = remember(now.toLocalDate()) {
        now.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale("pt", "BR")))
            .replace(".", "")
            .uppercase(Locale("pt", "BR"))
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Mono.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        val locked = QuickActions.accessibilityEnabled(context) &&
                            LockAccessibilityService.lockScreen()
                        if (!locked) vm.toggleFocus()
                    }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { drag = Offset.Zero },
                    onDragEnd = { drag = Offset.Zero },
                    onDragCancel = { drag = Offset.Zero }
                ) { change, amount ->
                    change.consume()
                    drag += amount
                    val (dx, dy) = drag
                    if (dx * dx + dy * dy > 110f * 110f) {
                        drag = Offset.Zero
                        when {
                            abs(dy) > abs(dx) && dy < 0f -> onOpenDrawer()
                            abs(dy) > abs(dx) && dy > 0f -> {
                                val handled = QuickActions.runDownAction(
                                    context,
                                    vm.settings.downAction
                                ) { vm.toggleFocus() }
                                if (!handled) vm.notice = "ação indisponível neste aparelho"
                            }

                            dx < 0f -> {
                                if (!QuickActions.runShortcut(context, vm.settings.leftAction)) {
                                    vm.notice = "atalho esquerdo não configurado"
                                }
                            }

                            else -> {
                                if (!QuickActions.runShortcut(context, vm.settings.rightAction)) {
                                    vm.notice = "atalho direito não configurado"
                                }
                            }
                        }
                    }
                }
            }
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 28.dp, vertical = 26.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    Modifier.combinedClickable(
                        onClick = { },
                        onLongClick = onOpenSettings
                    )
                ) {
                    Text(text = clock, style = Mono.Clock)
                    if (vm.settings.showDate) {
                        Spacer(Modifier.height(6.dp))
                        Text(text = date, style = Mono.Date)
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    if (vm.settings.showGlyphs) {
                        PixelBattery(level = battery, charging = charging)
                    }
                    if (vm.settings.focusMode) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "FOCO",
                            style = TextStyle(
                                fontFamily = Mono.Mono,
                                fontSize = 9.sp,
                                letterSpacing = 2.sp,
                                color = Mono.Gray400
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(64.dp))

            val favorites = vm.favorites
            if (favorites.isEmpty()) {
                Text(
                    text = "toque longo em um app\npara fixar aqui",
                    style = TextStyle(
                        fontFamily = Mono.Mono,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = Mono.Gray500
                    )
                )
            } else {
                Column {
                    favorites.forEachIndexed { index, entry ->
                        FavoriteRow(
                            label = vm.displayName(entry),
                            selected = index == selectedIndex,
                            onClick = {
                                selectedIndex = index
                                vm.launch(entry)
                            },
                            onLongClick = { menuEntry = entry }
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "> buscar",
                    style = TextStyle(
                        fontFamily = Mono.Mono,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp,
                        color = Mono.Gray400
                    ),
                    modifier = Modifier.combinedClickable(
                        onClick = onOpenDrawer,
                        onLongClick = onOpenSettings
                    )
                )
                Text(
                    text = "↑ apps",
                    style = TextStyle(
                        fontFamily = Mono.Mono,
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp,
                        color = Mono.Gray500
                    )
                )
            }
        }
    }

    menuEntry?.let { entry ->
        AppMenuOverlay(
            entry = entry,
            vm = vm,
            onClose = { menuEntry = null },
            onRename = { target ->
                menuEntry = null
                renameEntry = target
            },
            onUninstall = { target ->
                menuEntry = null
                uninstallEntry = target
            }
        )
    }

    renameEntry?.let { entry ->
        RenameDialog(
            initial = vm.displayName(entry),
            onConfirm = { newName ->
                vm.rename(entry, newName)
                renameEntry = null
            },
            onDismiss = { renameEntry = null }
        )
    }

    uninstallEntry?.let { entry ->
        MonoAlertDialog(
            title = "desinstalar",
            text = "remover ${vm.displayName(entry)} do aparelho?",
            confirmLabel = "desinstalar",
            onConfirm = {
                try {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_DELETE,
                            Uri.parse("package:${entry.packageName}")
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                } catch (_: Exception) {
                }
                uninstallEntry = null
            },
            onDismiss = { uninstallEntry = null }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoriteRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(20.dp)) {
            if (selected) {
                Text(
                    text = "▸",
                    style = TextStyle(
                        fontFamily = Mono.Mono,
                        fontSize = 16.sp,
                        color = Mono.Gray400
                    )
                )
            }
        }
        Text(
            text = label,
            style = TextStyle(
                fontFamily = Mono.Mono,
                fontSize = 20.sp,
                letterSpacing = 0.5.sp,
                color = if (selected) Mono.White else Mono.Gray100
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun readBatteryLevel(context: Context): Int {
    val manager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        ?: return 50
    return manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
}

private fun readCharging(context: Context): Boolean {
    val manager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        ?: return false
    return manager.isCharging
}
