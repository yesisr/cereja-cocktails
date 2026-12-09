package com.ipca.cocktail_dictionary.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.ipca.cocktail_dictionary.R

// Shrikhand: itálico gordo e retro, como um letreiro pintado à mão num bar.
// Só tem um peso, por isso nunca pedimos negrito (o Android inventava um "falso negrito").
val DisplayFamily = FontFamily(
    Font(R.font.shrikhand, FontWeight.Normal),
)

private fun instrumentSans(weight: Int) = Font(
    resId = R.font.instrument_sans,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight),
        FontVariation.width(95f),
    ),
)

// Interface e texto corrido
val UiFamily = FontFamily(
    instrumentSans(400),
    instrumentSans(500),
    instrumentSans(600),
)

private val display = TextStyle(
    fontFamily = DisplayFamily,
    fontWeight = FontWeight.Normal,
    fontSynthesis = FontSynthesis.None,
)

val Typography = Typography(
    // letra gigante da Home
    displayLarge = display.copy(
        fontSize = 190.sp,
        lineHeight = 190.sp,
        letterSpacing = (-0.02).em,
    ),
    // nome no detalhe
    headlineLarge = display.copy(
        fontSize = 50.sp,
        lineHeight = 56.sp,
    ),
    // nome nas linhas da lista
    headlineSmall = display.copy(
        fontSize = 24.sp,
        lineHeight = 30.sp,
    ),
    // títulos curtos: barra de cima, contagem, letras do índice, mensagens
    titleLarge = display.copy(
        fontSize = 22.sp,
        lineHeight = 30.sp,
    ),
    // texto corrido no detalhe
    bodyLarge = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 19.sp,
        lineHeight = 28.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 24.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = UiFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp,
    ),
)
