package com.monolauncher.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.monolauncher.app.ui.theme.Mono

@Composable
fun PixelDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Mono.Gray800)
    )
}

@Composable
fun PixelBattery(level: Int, charging: Boolean) {
    val fillColor = Mono.White
    val emptyColor = Mono.Gray500
    Canvas(Modifier.size(width = 26.dp, height = 14.dp)) {
        val cols = 13
        val rows = 7
        val cell = minOf(size.width / cols, size.height / rows)
        val originX = (size.width - cell * cols) / 2f
        val originY = (size.height - cell * rows) / 2f
        fun block(x: Int, y: Int, color: Color) {
            drawRect(
                color = color,
                topLeft = Offset(originX + x * cell, originY + y * cell),
                size = Size(cell, cell)
            )
        }
        // Contorno
        for (x in 0 until cols - 1) {
            block(x, 0, emptyColor)
            block(x, rows - 1, emptyColor)
        }
        for (y in 0 until rows) {
            block(0, y, emptyColor)
            block(cols - 2, y, emptyColor)
        }
        // Nub (ponta da bateria)
        for (y in 2 until rows - 2) block(cols - 1, y, emptyColor)
        // Preenchimento
        val innerWidth = (cols - 4).coerceAtLeast(1)
        val filled = (level.coerceIn(0, 100) / 100f * innerWidth).toInt()
        for (x in 2 until 2 + filled) {
            for (y in 2 until rows - 2) block(x, y, fillColor)
        }
        if (charging) {
            block(cols / 2, 2, Mono.Black)
            block(cols / 2, 3, Mono.Black)
        }
    }
}

@Composable
fun PixelLockGlyph(active: Boolean) {
    val color = if (active) Mono.White else Mono.Gray500
    Canvas(Modifier.size(width = 12.dp, height = 14.dp)) {
        val cell = size.width / 6
        fun block(x: Int, y: Int) {
            drawRect(color, Offset(x * cell, y * cell), Size(cell, cell))
        }
        // arco
        block(1, 1); block(2, 0); block(3, 0); block(4, 1)
        block(1, 2); block(4, 2)
        // corpo
        for (x in 0 until 6) for (y in 4 until 9) block(x, y)
    }
}

@Composable
fun SettingRow(label: String, value: String, onClick: (() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = Mono.Mono,
                fontSize = 13.sp,
                letterSpacing = 1.5.sp,
                color = Mono.Gray100
            )
        )
        Text(
            text = value,
            style = TextStyle(
                fontFamily = Mono.Mono,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = Mono.Gray400
            )
        )
    }
}

@Composable
fun MonoAlertDialog(
    title: String,
    text: String,
    confirmLabel: String,
    dismissLabel: String = "cancelar",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Mono.Black,
        titleContentColor = Mono.White,
        textContentColor = Mono.Gray100,
        shape = RoundedCornerShape(0.dp),
        title = {
            Text(
                title.uppercase(),
                style = TextStyle(
                    fontFamily = Mono.Mono,
                    fontSize = 14.sp,
                    letterSpacing = 2.sp,
                    color = Mono.White
                )
            )
        },
        text = {
            Text(
                text,
                style = TextStyle(
                    fontFamily = Mono.Mono,
                    fontSize = 13.sp,
                    color = Mono.Gray400
                )
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = Mono.White, fontFamily = Mono.Mono, fontSize = 13.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel, color = Mono.Gray500, fontFamily = Mono.Mono, fontSize = 13.sp)
            }
        }
    )
}

@Composable
fun RenameDialog(
    initial: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Mono.Black,
        shape = RoundedCornerShape(0.dp),
        title = {
            Text(
                "RENOMEAR",
                style = TextStyle(
                    fontFamily = Mono.Mono,
                    fontSize = 14.sp,
                    letterSpacing = 2.sp,
                    color = Mono.White
                )
            )
        },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = Mono.Mono,
                    fontSize = 16.sp,
                    color = Mono.White
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Mono.Black,
                    unfocusedContainerColor = Mono.Black,
                    focusedTextColor = Mono.White,
                    unfocusedTextColor = Mono.Gray100,
                    focusedBorderColor = Mono.White,
                    unfocusedBorderColor = Mono.Gray500,
                    cursorColor = Mono.White
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(value) }) {
                Text("salvar", color = Mono.White, fontFamily = Mono.Mono)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("cancelar", color = Mono.Gray500, fontFamily = Mono.Mono)
            }
        }
    )
}
