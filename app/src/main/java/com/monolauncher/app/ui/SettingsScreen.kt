package com.monolauncher.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monolauncher.app.LauncherViewModel
import com.monolauncher.app.ui.components.AppPickerDialog
import com.monolauncher.app.ui.components.ManageDialog
import com.monolauncher.app.ui.components.ManageItem
import com.monolauncher.app.ui.components.MonoAlertDialog
import com.monolauncher.app.ui.components.PixelDivider
import com.monolauncher.app.ui.components.SettingRow
import com.monolauncher.app.ui.theme.Mono
import com.monolauncher.app.util.QuickActions

@Composable
fun SettingsScreen(vm: LauncherViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var showFavorites by remember { mutableStateOf(false) }
    var showHidden by remember { mutableStateOf(false) }
    var showNames by remember { mutableStateOf(false) }
    var showDistraction by remember { mutableStateOf(false) }
    var pickerTarget by remember { mutableStateOf<String?>(null) }
    var resetConfirm by remember { mutableStateOf(false) }

    val accessibilityOn = QuickActions.accessibilityEnabled(context)

    val downCycle = listOf(QuickActions.NOTIFICATIONS, QuickActions.FOCUS, QuickActions.NONE)
    val leftCycle = listOf(QuickActions.CAMERA, "escolher", QuickActions.NONE)
    val rightCycle = listOf(QuickActions.PHONE, "escolher", QuickActions.NONE)

    fun actionLabel(action: String): String = when {
        action == QuickActions.NOTIFICATIONS -> "NOTIFICAÇÕES"
        action == QuickActions.FOCUS -> "MODO FOCO"
        action == QuickActions.CAMERA -> "CÂMERA"
        action == QuickActions.PHONE -> "TELEFONE"
        action == QuickActions.NONE -> "NADA"
        action.startsWith(QuickActions.APP_PREFIX) -> {
            val packageName = action.removePrefix(QuickActions.APP_PREFIX)
            val app = vm.apps.firstOrNull { it.packageName == packageName }
            if (app != null) "APP: ${vm.displayName(app).uppercase()}" else "APP"
        }

        else -> "—"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Mono.Black)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 26.dp, vertical = 22.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "CONFIGURAÇÕES",
                style = TextStyle(
                    fontFamily = Mono.Mono,
                    fontSize = 13.sp,
                    letterSpacing = 3.sp,
                    color = Mono.White
                ),
                modifier = Modifier.weight(1f)
            )
            Text(
                "✕",
                style = TextStyle(
                    fontFamily = Mono.Mono,
                    fontSize = 16.sp,
                    color = Mono.Gray500
                ),
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(8.dp)
            )
        }

        Spacer(Modifier.height(18.dp))
        PixelDivider()

        SettingRow(
            label = "MODO FOCO",
            value = if (vm.settings.focusMode) "ATIVO" else "DESLIGADO"
        ) { vm.toggleFocus() }

        SettingRow(
            label = "MOSTRAR DATA",
            value = if (vm.settings.showDate) "SIM" else "NÃO"
        ) { vm.setShowDate(!vm.settings.showDate) }

        SettingRow(
            label = "GLIFOS PIXEL",
            value = if (vm.settings.showGlyphs) "SIM" else "NÃO"
        ) { vm.setShowGlyphs(!vm.settings.showGlyphs) }

        PixelDivider()
        Spacer(Modifier.height(6.dp))

        SettingRow(
            label = "GESTO ↓",
            value = when (vm.settings.downAction) {
                QuickActions.NOTIFICATIONS -> "NOTIFICAÇÕES"
                QuickActions.FOCUS -> "MODO FOCO"
                else -> "NADA"
            }
        ) {
            val index = downCycle.indexOf(vm.settings.downAction).coerceAtLeast(0)
            vm.setDownAction(downCycle[(index + 1) % downCycle.size])
        }

        SettingRow(label = "GESTO ←", value = actionLabel(vm.settings.leftAction)) {
            val current = vm.settings.leftAction
            val index = if (current.startsWith(QuickActions.APP_PREFIX)) 1
            else leftCycle.indexOf(current).coerceAtLeast(0)
            when (val next = leftCycle[(index + 1) % leftCycle.size]) {
                "escolher" -> pickerTarget = "left"
                else -> vm.setLeftAction(next)
            }
        }

        SettingRow(label = "GESTO →", value = actionLabel(vm.settings.rightAction)) {
            val current = vm.settings.rightAction
            val index = if (current.startsWith(QuickActions.APP_PREFIX)) 1
            else rightCycle.indexOf(current).coerceAtLeast(0)
            when (val next = rightCycle[(index + 1) % rightCycle.size]) {
                "escolher" -> pickerTarget = "right"
                else -> vm.setRightAction(next)
            }
        }

        PixelDivider()
        Spacer(Modifier.height(6.dp))

        SettingRow(
            label = "BLOQUEIO DE TELA",
            value = if (accessibilityOn) "ATIVO" else "ATIVAR"
        ) {
            QuickActions.openAccessibilitySettings(context)
        }

        SettingRow(
            label = "FAVORITOS (${vm.settings.favorites.size}/6)",
            value = "GERENCIAR"
        ) { showFavorites = true }

        SettingRow(
            label = "APPS OCULTOS (${vm.settings.hidden.size})",
            value = "GERENCIAR"
        ) { showHidden = true }

        SettingRow(
            label = "NOMES (${vm.settings.customNames.size})",
            value = "GERENCIAR"
        ) { showNames = true }

        SettingRow(
            label = "DISTRAÇÃO (${vm.settings.distraction.size})",
            value = "GERENCIAR"
        ) { showDistraction = true }

        PixelDivider()
        Spacer(Modifier.height(12.dp))

        SettingRow(
            label = "RESTAURAR PADRÕES",
            value = "PEDIR CONFIRMAÇÃO"
        ) { resetConfirm = true }

        Spacer(Modifier.height(30.dp))

        Text(
            "MONO LAUNCHER · 1.0",
            style = TextStyle(
                fontFamily = Mono.Mono,
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                color = Mono.Gray500
            )
        )
        Text(
            "preto, branco e pixel art",
            style = TextStyle(
                fontFamily = Mono.Mono,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = Mono.Gray800
            )
        )
        Spacer(Modifier.height(20.dp))
    }

    if (showFavorites) {
        ManageDialog(
            title = "favoritos",
            items = vm.favorites.map { entry ->
                ManageItem(
                    key = entry.packageName,
                    title = vm.displayName(entry),
                    subtitle = entry.packageName,
                    actionLabel = "remover"
                ) { vm.removeFavorite(entry.packageName) }
            },
            emptyText = "nenhum favorito fixado",
            onClose = { showFavorites = false }
        )
    }

    if (showHidden) {
        ManageDialog(
            title = "apps ocultos",
            items = vm.apps
                .filter { vm.isHidden(it.packageName) }
                .map { entry ->
                    ManageItem(
                        key = entry.packageName,
                        title = vm.displayName(entry),
                        subtitle = entry.packageName,
                        actionLabel = "reexibir"
                    ) { vm.toggleHidden(entry.packageName) }
                },
            emptyText = "nenhum app oculto",
            onClose = { showHidden = false }
        )
    }

    if (showNames) {
        ManageDialog(
            title = "nomes personalizados",
            items = vm.settings.customNames.map { (packageName, customName) ->
                val original = vm.apps.firstOrNull { it.packageName == packageName }?.label ?: packageName
                ManageItem(
                    key = packageName,
                    title = customName,
                    subtitle = original,
                    actionLabel = "resetar"
                ) { vm.clearCustomName(packageName) }
            },
            emptyText = "nenhum nome alterado",
            onClose = { showNames = false }
        )
    }

    if (showDistraction) {
        ManageDialog(
            title = "modo foco",
            items = vm.apps.map { entry ->
                ManageItem(
                    key = entry.packageName,
                    title = vm.displayName(entry),
                    subtitle = entry.packageName,
                    actionLabel = if (vm.isDistraction(entry.packageName)) "tirar" else "marcar"
                ) { vm.toggleDistraction(entry.packageName) }
            },
            emptyText = "nenhum app instalado",
            onClose = { showDistraction = false }
        )
    }

    pickerTarget?.let { target ->
        AppPickerDialog(
            title = "escolher app",
            apps = vm.apps,
            onPick = { entry ->
                if (target == "left") {
                    vm.setLeftAction(QuickActions.APP_PREFIX + entry.packageName)
                } else {
                    vm.setRightAction(QuickActions.APP_PREFIX + entry.packageName)
                }
                pickerTarget = null
            },
            onDismiss = { pickerTarget = null }
        )
    }

    if (resetConfirm) {
        MonoAlertDialog(
            title = "restaurar padrões",
            text = "apagar favoritos, ocultos, nomes e ajustes?",
            confirmLabel = "restaurar",
            onConfirm = {
                vm.resetAll()
                resetConfirm = false
            },
            onDismiss = { resetConfirm = false }
        )
    }
}
