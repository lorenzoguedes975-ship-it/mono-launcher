package com.monolauncher.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monolauncher.app.LauncherViewModel
import com.monolauncher.app.SearchResult
import com.monolauncher.app.model.AppEntry
import com.monolauncher.app.ui.components.AppMenuOverlay
import com.monolauncher.app.ui.components.MonoAlertDialog
import com.monolauncher.app.ui.components.PixelDivider
import com.monolauncher.app.ui.components.RenameDialog
import com.monolauncher.app.ui.theme.Mono
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DrawerScreen(
    vm: LauncherViewModel,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val focusRequester = remember { FocusRequester() }
    var query by remember { mutableStateOf("") }
    var menuEntry by remember { mutableStateOf<AppEntry?>(null) }
    var renameEntry by remember { mutableStateOf<AppEntry?>(null) }
    var uninstallEntry by remember { mutableStateOf<AppEntry?>(null) }
    var resetConfirm by remember { mutableStateOf(false) }

    val results = vm.search(query)

    LaunchedEffect(Unit) {
        delay(140)
        focusRequester.requestFocus()
    }

    fun activate(result: SearchResult) {
        when (result) {
            is SearchResult.AppItem -> vm.launch(result.entry)
            is SearchResult.MathItem -> {
                clipboard.setText(AnnotatedString(result.result))
                vm.notice = "copiado: ${result.result}"
            }

            is SearchResult.CommandItem -> when (result.name) {
                "config" -> onOpenSettings()
                "foco" -> vm.toggleFocus()
                "ocultos" -> query = "/ocultos"
                "reset" -> resetConfirm = true
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Mono.Black)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                ">",
                style = TextStyle(
                    fontFamily = Mono.Mono,
                    fontSize = 20.sp,
                    color = Mono.Gray400
                )
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = Mono.Search,
                cursorBrush = SolidColor(Mono.White),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Go
                ),
                keyboardActions = KeyboardActions(
                    onGo = { results.firstOrNull()?.let { activate(it) } }
                ),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
            )
            Text(
                "✕",
                style = TextStyle(
                    fontFamily = Mono.Mono,
                    fontSize = 15.sp,
                    color = Mono.Gray500
                ),
                modifier = Modifier
                    .clickable { onBack() }
                    .padding(start = 12.dp)
            )
        }

        Spacer(Modifier.height(12.dp))
        PixelDivider()

        LazyColumn(Modifier.weight(1f)) {
            itemsIndexed(results) { index, result ->
                when (result) {
                    is SearchResult.AppItem -> AppRow(
                        entry = result.entry,
                        label = vm.displayName(result.entry),
                        hidden = vm.isHidden(result.entry.packageName),
                        focused = index == 0,
                        onClick = { activate(result) },
                        onLongClick = { menuEntry = result.entry }
                    )

                    is SearchResult.CommandItem -> Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { activate(result) }
                            .padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "/${result.name}",
                            style = TextStyle(
                                fontFamily = Mono.Mono,
                                fontSize = 16.sp,
                                color = if (index == 0) Mono.White else Mono.Gray100
                            )
                        )
                        Text(
                            result.description,
                            style = TextStyle(
                                fontFamily = Mono.Mono,
                                fontSize = 11.sp,
                                color = Mono.Gray500
                            )
                        )
                    }

                    is SearchResult.MathItem -> Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { activate(result) }
                            .padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "= ${result.result}",
                            style = TextStyle(
                                fontFamily = Mono.Mono,
                                fontSize = 18.sp,
                                color = Mono.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            result.expression,
                            style = TextStyle(
                                fontFamily = Mono.Mono,
                                fontSize = 10.sp,
                                color = Mono.Gray500
                            )
                        )
                    }
                }
            }

            if (results.isEmpty() && query.isNotEmpty()) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            "nada encontrado",
                            style = TextStyle(
                                fontFamily = Mono.Mono,
                                fontSize = 12.sp,
                                color = Mono.Gray500
                            )
                        )
                    }
                }
            }
        }

        Text(
            "enter abre · segure um app para opções · / comandos",
            style = TextStyle(
                fontFamily = Mono.Mono,
                fontSize = 10.sp,
                letterSpacing = 0.5.sp,
                color = Mono.Gray500
            )
        )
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

    if (resetConfirm) {
        MonoAlertDialog(
            title = "restaurar padrões",
            text = "apagar favoritos, ocultos, nomes e ajustes?",
            confirmLabel = "restaurar",
            onConfirm = {
                vm.resetAll()
                resetConfirm = false
                query = ""
            },
            onDismiss = { resetConfirm = false }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRow(
    entry: AppEntry,
    label: String,
    hidden: Boolean,
    focused: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(20.dp)) {
            if (focused) {
                Text(
                    "▸",
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        color = Mono.Gray400
                    )
                )
            }
        }
        Text(
            text = label,
            style = TextStyle(
                fontFamily = Mono.Mono,
                fontSize = 17.sp,
                color = if (focused) Mono.White else Mono.Gray100
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (hidden) {
            Text(
                "oculto",
                style = TextStyle(
                    fontFamily = Mono.Mono,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp,
                    color = Mono.Gray500
                )
            )
        }
    }
}
