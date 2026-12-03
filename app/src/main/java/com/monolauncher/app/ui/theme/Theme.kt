package com.monolauncher.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

object Mono {
    val Black = Color(0xFF000000)
    val White = Color(0xFFFFFFFF)
    val Gray100 = Color(0xFFE4E4E7)
    val Gray400 = Color(0xFFA1A1AA)
    val Gray500 = Color(0xFF71717A)
    val Gray800 = Color(0xFF27272A)

    val Mono = FontFamily.Monospace

    val Clock = TextStyle(
        fontFamily = Mono,
        fontSize = 64.sp,
        lineHeight = 66.sp,
        fontWeight = FontWeight.Light,
        letterSpacing = 1.sp,
        color = White,
        fontFeatureSettings = "tnum"
    )

    val Date = TextStyle(
        fontFamily = Mono,
        fontSize = 12.sp,
        letterSpacing = 3.sp,
        color = Gray400
    )

    val AppName = TextStyle(
        fontFamily = Mono,
        fontSize = 19.sp,
        letterSpacing = 0.2.sp,
        color = Gray100
    )

    val Search = TextStyle(
        fontFamily = Mono,
        fontSize = 20.sp,
        letterSpacing = 0.5.sp,
        color = White
    )

    val Small = TextStyle(
        fontFamily = Mono,
        fontSize = 11.sp,
        letterSpacing = 1.sp,
        color = Gray500
    )
}
