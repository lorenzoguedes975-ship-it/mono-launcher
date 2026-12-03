package com.monolauncher.app.ui.components

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monolauncher.app.LauncherViewModel
import com.monolauncher.app.model.AppEntry
import com.monolauncher.app.ui.theme.Mono

@Composable
fun AppMenuOverlay(
    entry: AppEntry,
    vm: LauncherViewModel,
    onClose: () -> Unit,
    onRename: (AppEntry) -> Unit,
    onUninstall: (AppEntry) -> Unit
) {
    val context = LocalContext.current
    val favorite = vm.isFavorite(entry.packageName)
    val hidden = vm.isHidden(entry.packageName)
    val distraction = vm.isDistraction(entry.packageName)

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClose() }
    ) {
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Mono.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { }
                .systemBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        vm.displayName(entry).uppercase(),
                        style = TextStyle(
                            fontFamily = Mono.Mono,
                            fontSize = 14.sp,
                            letterSpacing = 1.5.sp,
                            color = Mono.White
                        )
                    )
                    Text(
                        entry.packageName,
                        style = TextStyle(
                            fontFamily = Mono.Mono,
                            fontSize = 10.sp,
                            color = Mono.Gray500
                        )
                    )
                }
                Text(
                    "✕",
                    style = TextStyle(
                        fontFamily = Mono.Mono,
                        fontSize = 16.sp,
                        color = Mono.Gray400
                    ),
                    modifier = Modifier
                        .clickable { onClose() }
                        .padding(8.dp)
                )
            }
            PixelDivider()
            MenuItem(if (favorite) "desafixar dos favoritos" else "fixar nos favoritos") {
                vm.toggleFavorite(entry.packageName)
                onClose()
            }
            MenuItem("renomear") {
                onRename(entry)
            }
            MenuItem(if (hidden) "reexibir na lista" else "ocultar da lista") {
                vm.toggleHidden(entry.packageName)
                onClose()
            }
            MenuItem(if (distraction) "remover do modo foco" else "marcar como distração") {
                vm.toggleDistraction(entry.packageName)
                onClose()
            }
            MenuItem("informações do app") {
                try {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:${entry.packageName}")
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                } catch (_: Exception) {
                }
                onClose()
            }
            MenuItem("desinstalar") {
                onUninstall(entry)
            }
        }
    }
}

@Composable
private fun MenuItem(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = TextStyle(
            fontFamily = Mono.Mono,
            fontSize = 15.sp,
            color = Mono.Gray100
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 15.dp)
    )
}
