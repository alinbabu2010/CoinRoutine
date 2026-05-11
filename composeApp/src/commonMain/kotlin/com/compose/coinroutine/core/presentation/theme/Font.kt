package com.compose.coinroutine.core.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import coinroutine.composeapp.generated.resources.Comme_Bold
import coinroutine.composeapp.generated.resources.Comme_ExtraBold
import coinroutine.composeapp.generated.resources.Comme_ExtraLight
import coinroutine.composeapp.generated.resources.Comme_Medium
import coinroutine.composeapp.generated.resources.Comme_Regular
import coinroutine.composeapp.generated.resources.Comme_Thin
import coinroutine.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.Font

@Composable
fun commeFontFamily() = FontFamily(
    Font(Res.font.Comme_Thin, weight = FontWeight.Thin),
    Font(Res.font.Comme_ExtraLight, weight = FontWeight.ExtraLight),
    Font(Res.font.Comme_ExtraLight, weight = FontWeight.Light),
    Font(Res.font.Comme_Regular, weight = FontWeight.Normal),
    Font(Res.font.Comme_Medium, weight = FontWeight.Medium),
    Font(Res.font.Comme_Bold, weight = FontWeight.SemiBold),
    Font(Res.font.Comme_Bold, weight = FontWeight.Bold),
    Font(Res.font.Comme_ExtraBold, weight = FontWeight.ExtraBold),
    Font(Res.font.Comme_ExtraBold, weight = FontWeight.Black)
)