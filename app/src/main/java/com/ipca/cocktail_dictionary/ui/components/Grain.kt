package com.ipca.cocktail_dictionary.ui.components

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.random.Random

/**
 * Textura de grão de filme gerada no arranque (ruído aleatório numa imagem 256x256,
 * repetida em mosaico). Tira o aspeto "plano" do fundo escuro.
 */
@Composable
fun rememberGrainBrush(): ShaderBrush = remember {
    val size = 256
    val random = Random(1979)
    val pixels = IntArray(size * size) {
        val gray = random.nextInt(256)
        android.graphics.Color.argb(random.nextInt(34), gray, gray, gray)
    }
    val bitmap = Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    ShaderBrush(ImageShader(bitmap.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
}

fun Modifier.grain(brush: ShaderBrush): Modifier = drawWithContent {
    drawContent()
    drawRect(brush, alpha = 0.6f)
}
