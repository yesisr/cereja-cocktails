package com.ipca.cocktail_dictionary.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.ipca.cocktail_dictionary.ui.theme.Charcoal
import com.ipca.cocktail_dictionary.ui.theme.Cream
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

private const val TWO_PI = (2 * PI).toFloat()

/**
 * A linha da superfície de um líquido: duas ondas somadas (dá um movimento
 * menos "mecânico" do que uma onda só) mais uma inclinação.
 *
 * @param surfaceY altura média da superfície, em px a contar do topo
 * @param phase    avança com o tempo e faz a onda andar
 * @param slope    inclinação (px na vertical por px na horizontal)
 */
fun liquidSurface(size: Size, surfaceY: Float, phase: Float, slope: Float, amplitude: Float): Path {
    val path = Path()
    val steps = 48
    for (i in 0..steps) {
        val x = size.width * i / steps
        val t = x / size.width
        val wave = sin(phase + t * TWO_PI * 1.3f) * amplitude +
            sin(phase * 2f + t * TWO_PI * 2.9f) * amplitude * 0.35f
        val y = surfaceY + slope * (x - size.width / 2f) + wave
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    return path
}

/** A superfície fechada até ao fundo: é a forma que se pinta com a cor do líquido. */
fun liquidBody(size: Size, surfaceY: Float, phase: Float, slope: Float, amplitude: Float): Path {
    val path = liquidSurface(size, surfaceY, phase, slope, amplitude)
    path.lineTo(size.width, size.height)
    path.lineTo(0f, size.height)
    path.close()
    return path
}

/** Respeita a opção "Remover animações" do Android. */
@Composable
fun isReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(
            context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f
        ) == 0f
    }
}

/** Um valor que dá a volta de 0 a 2π, para fazer a onda andar. */
@Composable
fun rememberWavePhase(durationMillis: Int = 3200): State<Float> {
    val transition = rememberInfiniteTransition(label = "wave")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(tween(durationMillis, easing = LinearEasing)),
        label = "phase",
    )
    return if (isReducedMotion()) remember { mutableFloatStateOf(0f) } else phase
}

/**
 * Inclinação do telemóvel lida do acelerómetro, já convertida
 * para a inclinação que a superfície do líquido deve ter no ecrã.
 */
@Composable
fun rememberLiquidSlope(): State<Float> {
    val context = LocalContext.current
    val reducedMotion = isReducedMotion()
    val slope = remember { mutableFloatStateOf(0f) }

    DisposableEffect(reducedMotion) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                // A gravidade vista no ecrã: values[0] = x, values[1] = y.
                // A superfície fica perpendicular a ela, por isso a inclinação é x / y.
                val target = (event.values[0] / max(event.values[1], 3f)).coerceIn(-0.32f, 0.32f)
                // filtro passa-baixo: suaviza a tremura do sensor
                slope.floatValue += (target - slope.floatValue) * 0.12f
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (sensor != null && !reducedMotion) {
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }
    return slope
}

/**
 * Letra gigante com líquido lá dentro.
 * Sempre que a letra muda, o líquido volta a encher a letra.
 */
@Composable
fun LiquidLetter(
    letter: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val phase = rememberWavePhase()
    val level = remember { Animatable(0f) }
    val emptyGlass = lerp(Charcoal, Cream, 0.10f)

    LaunchedEffect(letter) {
        level.snapTo(0.04f)
        level.animateTo(0.56f, tween(1300, easing = FastOutSlowInEasing))
    }

    Text(
        text = letter.uppercase(),
        style = MaterialTheme.typography.displayLarge,
        color = Cream,
        modifier = modifier
            // A fonte reserva muito espaço por cima (acentos) e por baixo (descendentes).
            // Aqui "cortamos" esse espaço no layout, sem cortar o desenho.
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val cutTop = (placeable.height * 0.24f).toInt()
                val cutBottom = (placeable.height * 0.30f).toInt()
                layout(placeable.width, placeable.height - cutTop - cutBottom) {
                    placeable.place(0, -cutTop)
                }
            }
            .clearAndSetSemantics { contentDescription = "Letra ${letter.uppercase()}" }
            // Offscreen + SrcAtop: o que se desenha a seguir só aparece DENTRO da letra
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                drawRect(emptyGlass, blendMode = BlendMode.SrcAtop)
                val surfaceY = size.height * (1f - level.value)
                drawPath(
                    liquidBody(size, surfaceY, phase.value, 0f, 5.dp.toPx()),
                    color = color,
                    blendMode = BlendMode.SrcAtop,
                )
            },
    )
}

private class Bubble(random: Random) {
    val x = random.nextFloat()
    val offset = random.nextFloat()
    val speed = 0.6f + random.nextFloat() * 0.9f
    val radius = 1.5f + random.nextFloat() * 3.5f
}

/**
 * O líquido do ecrã de detalhe: inclina com o telemóvel e tem bolhas a subir.
 */
@Composable
fun TiltLiquid(
    color: Color,
    modifier: Modifier = Modifier,
    agitation: () -> Float = { 0f },   // 0 = calmo, 1 = acabou de ser agitado
) {
    val phase = rememberWavePhase(2600)
    val slope = rememberLiquidSlope()
    val reducedMotion = isReducedMotion()
    val bubbles = remember { List(18) { Bubble(Random(it * 31 + 7)) } }
    val time = rememberInfiniteTransition(label = "bubbles").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "time",
    )

    Canvas(modifier) {
        val shake = agitation()
        val surfaceY = size.height * 0.38f
        // agitado: ondas mais altas e o líquido a balançar de um lado para o outro
        val amplitude = 5.dp.toPx() * (1f + shake * 5f)
        val slosh = sin(phase.value * 3f) * 0.22f * shake
        val body = liquidBody(size, surfaceY, phase.value, slope.value + slosh, amplitude)

        drawPath(
            body,
            brush = Brush.verticalGradient(
                colors = listOf(color, lerp(color, Charcoal, 0.6f)),
                startY = surfaceY - size.height * 0.2f,
                endY = size.height,
            ),
        )

        // bolhas (gás) a subir, só visíveis dentro do líquido
        if (!reducedMotion) {
            clipPath(body) {
                bubbles.forEach { bubble ->
                    val progress = (time.value * bubble.speed + bubble.offset) % 1f
                    val y = size.height - progress * (size.height - surfaceY + amplitude * 4)
                    val x = bubble.x * size.width + sin(progress * 12f + bubble.offset * 6f) * 3.dp.toPx()
                    drawCircle(
                        color = Cream.copy(alpha = 0.45f * (1f - progress) + 0.1f),
                        radius = bubble.radius.dp.toPx(),
                        center = Offset(x, y),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
            }
        }

        // menisco: o brilho fino na superfície
        drawPath(
            liquidSurface(size, surfaceY, phase.value, slope.value + slosh, amplitude),
            color = Cream.copy(alpha = 0.55f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}
