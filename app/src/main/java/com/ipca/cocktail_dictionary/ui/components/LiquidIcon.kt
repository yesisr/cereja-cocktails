package com.ipca.cocktail_dictionary.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ipca.cocktail_dictionary.ui.theme.Ash
import com.ipca.cocktail_dictionary.ui.theme.Cream

/**
 * Os ícones da barra de baixo. Cada um tem:
 *  - vessel: a parte que pode encher-se de líquido (shaker, copo, lente, coração)
 *  - extras: traços que nunca enchem (tampa do shaker, pé do copo, cabo da lupa)
 *  - fill: até onde enche (a taça é um triângulo: quase todo o volume está em cima)
 * Desenhados numa grelha de 24x24, como os ícones Material.
 */
enum class NavGlyph(val vessel: String, val extras: String, val fill: Float) {
    Shaker(
        vessel = "M7,10 L17,10 L15.6,21 L8.4,21 Z",
        extras = "M7.6,10 L8.6,6.5 L15.4,6.5 L16.4,10 M10.4,6.5 L10.9,3.5 L13.1,3.5 L13.6,6.5",
        fill = 0.62f,
    ),
    Glass(
        vessel = "M3.5,4.5 L20.5,4.5 L12,13 Z",
        extras = "M12,13 L12,20 M8,20 L16,20",
        fill = 0.82f,
    ),
    Lens(
        vessel = "M10.5,3.5 A6.5,6.5 0 1,1 10.49,3.5 Z",
        extras = "M15.2,15.2 L20.5,20.5",
        fill = 0.6f,
    ),
    Heart(
        vessel = "M12,20.5 C12,20.5 3,15 3,8.8 C3,6.1 5.1,4 7.7,4 C9.5,4 11.1,5 12,6.5 " +
            "C12.9,5 14.5,4 16.3,4 C18.9,4 21,6.1 21,8.8 C21,15 12,20.5 12,20.5 Z",
        extras = "",
        fill = 0.62f,
    ),
}

private fun parse(svg: String, scale: Float): Path {
    if (svg.isEmpty()) return Path()
    val path = PathParser().parsePathString(svg).toPath()
    path.transform(Matrix().apply { scale(scale, scale) })
    return path
}

/**
 * Ícone que se enche de líquido quando está selecionado.
 * O nível sobe com uma mola (spring), por isso "salta" um pouco, como um líquido.
 */
@Composable
fun LiquidIcon(
    glyph: NavGlyph,
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    val liquid = MaterialTheme.colorScheme.primary
    val phase = rememberWavePhase(2200)
    val level by animateFloatAsState(
        targetValue = if (selected) glyph.fill else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "level",
    )
    val lineColor by animateColorAsState(if (selected) Cream else Ash, label = "line")

    Canvas(modifier.size(size)) {
        val scale = this.size.width / 24f
        val vessel = parse(glyph.vessel, scale)
        val extras = parse(glyph.extras, scale)
        val bounds: Rect = vessel.getBounds()

        if (level > 0.01f) {
            clipPath(vessel) {
                val surfaceY = bounds.top + bounds.height * (1f - level)
                drawPath(
                    liquidBody(
                        Size(this.size.width, bounds.bottom),
                        surfaceY,
                        phase.value,
                        0f,
                        1.2.dp.toPx(),
                    ),
                    color = liquid,
                )
            }
        }

        val stroke = Stroke(
            width = 1.6.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        )
        drawPath(vessel, lineColor, style = stroke)
        drawPath(extras, lineColor, style = stroke)
    }
}
