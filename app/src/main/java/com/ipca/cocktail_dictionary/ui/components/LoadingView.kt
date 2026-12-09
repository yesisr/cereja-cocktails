package com.ipca.cocktail_dictionary.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ipca.cocktail_dictionary.ui.theme.Cocktail_dictionaryTheme
import com.ipca.cocktail_dictionary.ui.theme.Cream

/** Em vez de um spinner: um copo a encher. */
@Composable
fun LoadingView(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val phase = rememberWavePhase(1400)
    val fill = rememberInfiniteTransition(label = "fill").animateFloat(
        initialValue = 0.06f,
        targetValue = 0.86f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "level",
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            Modifier
                .size(width = 52.dp, height = 68.dp)
                .semantics { contentDescription = "A carregar" }
        ) {
            val inset = size.width * 0.14f
            // copo baixo (tumbler): mais largo em cima do que em baixo
            val inside = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width - inset, size.height)
                lineTo(inset, size.height)
                close()
            }
            clipPath(inside) {
                drawPath(
                    liquidBody(size, size.height * (1f - fill.value), phase.value, 0f, 2.5.dp.toPx()),
                    color = color,
                )
            }
            val walls = Path().apply {
                moveTo(0f, 0f)
                lineTo(inset, size.height)
                lineTo(size.width - inset, size.height)
                lineTo(size.width, 0f)
            }
            drawPath(
                walls,
                color = Cream.copy(alpha = 0.75f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF171513)
@Composable
private fun LoadingViewPreview() {
    Cocktail_dictionaryTheme {
        LoadingView()
    }
}
