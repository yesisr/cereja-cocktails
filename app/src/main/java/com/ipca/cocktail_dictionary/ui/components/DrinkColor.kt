package com.ipca.cocktail_dictionary.ui.components

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.palette.graphics.Palette
import coil3.compose.AsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.toBitmap
import com.ipca.cocktail_dictionary.ui.theme.Cream

/** Pedido de imagem que permite ler os píxeis (o Palette não lê imagens "hardware"). */
fun drinkPhotoRequest(context: Context, url: String?): ImageRequest =
    ImageRequest.Builder(context)
        .data(url)
        .allowHardware(false)
        .build()

/** Tira a cor viva da fotografia (o líquido) e devolve-a já legível em fundo escuro. */
fun extractDrinkColor(state: AsyncImagePainter.State.Success, onColor: (Color) -> Unit) {
    val bitmap = state.result.image.toBitmap()
    Palette.from(bitmap).generate { palette ->
        if (palette == null) return@generate
        // a primeira cor com saturação suficiente (o líquido, não o fundo cinzento da foto)
        val swatch = listOfNotNull(
            palette.vibrantSwatch,
            palette.darkVibrantSwatch,
            palette.lightVibrantSwatch,
            palette.mutedSwatch,
            palette.dominantSwatch,
        ).firstOrNull { it.hsl[1] >= 0.25f }
        // se a foto não tiver nenhuma cor viva, fica a cor por defeito (vermelho-cereja)
        if (swatch != null) onColor(readableOnDark(Color(swatch.rgb)))
    }
}

/** Garante que a cor se vê bem no fundo escuro. */
fun readableOnDark(color: Color): Color =
    if (color.luminance() < 0.22f) lerp(color, Cream, 0.35f) else color
