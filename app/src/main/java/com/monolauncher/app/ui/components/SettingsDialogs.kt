package com.monolauncher.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monolauncher.app.model.AppEntry
import com.monolauncher.app.ui.theme.Mono

data class ManageItem(
    val key: String,
    val title: String,
    val subtitle: String,
    val actionLabel: String,
    val onAction: () -> Unit
)

@Composable
fun ManageDialog(
    title: String,
    items: List<ManageItem>,
    emptyText: String,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Mono.Black,
        shape = RoundedCornerShape(0.dp),
        title = {
            Text(
                title.uppercase(),
                style = TextStyle(
                    fontFamily = Mono.Mono,
                    fontSize = 13.sp,
                    letterSpacing = 2.sp,
                    color = Mono.White
                )
            )
        },
        text = {
            if (items.isEmpty()) {
                Text(
                    emptyText,
                    style = TextStyle(fontFamily = Mono.Mono, fontSize = 12.sp, color = Mono.Gray500)
                )
            } else {
                Column(
                    Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    items.forEach { item ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    item.title,
                                    style = TextStyle(
                                        fontFamily = Mono.Mono,
                                        fontSize = 13.sp,
                                        color = Mono.Gray100
                                    )
                                )
                                if (item.subtitle.isNotBlank()) {
                                    Text(
                                        item.subtitle,
                                        style = TextStyle(
                                            fontFamily = Mono.Mono,
                                            fontSize = 10.sp,
                                            color = Mono.Gray500
                                        )
                                    )
                                }
                            }
                            Text(
                                item.actionLabel,
                                style = TextStyle(
                                    fontFamily = Mono.Mono,
                                    fontSize = 11.sp,
                                    color = Mono.White
                                ),
                                modifier = Modifier
                                    .clickable { item.onAction() }
                                    .padding(start = 12.dp, top = 6.dp, bottom = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text("fechar", color = Mono.White, fontFamily = Mono.Mono)
            }
        }
    )
}

@Composable
fun AppPickerDialog(
    title: String,
    apps: List<AppEntry>,
    onPick: (AppEntry) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Mono.Black,
        shape = RoundedCornerShape(0.dp),
        title = {
            Text(
                title.uppercase(),
                style = TextStyle(
                    fontFamily = Mono.Mono,
                    fontSize = 13.sp,
                    letterSpacing = 2.sp,
                    color = Mono.White
                )
            )
        },
        text = {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(apps, key = { it.packageName }) { app ->
                    Text(
                        app.label,
                        style = TextStyle(
                            fontFamily = Mono.Mono,
                            fontSize = 13.sp,
                            color = Mono.Gray100
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(app) }
                            .padding(vertical = 10.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("cancelar", color = Mono.Gray500, fontFamily = Mono.Mono)
            }
        }
    )
}
