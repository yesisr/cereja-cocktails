package com.ipca.cocktail_dictionary.ui.start

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import com.ipca.cocktail_dictionary.models.Cocktail
import com.ipca.cocktail_dictionary.ui.components.LoadingView
import com.ipca.cocktail_dictionary.ui.components.MessageView
import com.ipca.cocktail_dictionary.ui.components.ShakeDetector
import com.ipca.cocktail_dictionary.ui.components.TiltLiquid
import com.ipca.cocktail_dictionary.ui.components.drinkPhotoRequest
import com.ipca.cocktail_dictionary.ui.components.extractDrinkColor
import com.ipca.cocktail_dictionary.ui.components.shortDescription
import com.ipca.cocktail_dictionary.ui.home.navigateToCocktail
import com.ipca.cocktail_dictionary.ui.theme.CharcoalLight
import com.ipca.cocktail_dictionary.ui.theme.Cherry
import com.ipca.cocktail_dictionary.ui.theme.Cocktail_dictionaryTheme
import com.ipca.cocktail_dictionary.ui.theme.Cream
import kotlinx.coroutines.launch
import kotlin.math.sin
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.Role
import com.ipca.cocktail_dictionary.ui.components.LiquidIcon
import com.ipca.cocktail_dictionary.ui.components.NavGlyph
import com.ipca.cocktail_dictionary.ui.components.isReducedMotion
import kotlin.math.max

@Composable
fun StartView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: StartViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    // 1 = acabou de ser agitado; desce até 0 enquanto o líquido acalma
    val agitation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val shake: () -> Unit = {
        scope.launch {
            agitation.snapTo(1f)
            agitation.animateTo(0f, tween(1800, easing = FastOutSlowInEasing))
        }
        viewModel.fetchRandomCocktail()
    }

    // agitar o telemóvel = pedir outro cocktail
    ShakeDetector(onShake = shake)

    StartViewContent(
        modifier = modifier,
        uiState = uiState,
        navController = navController,
        agitation = { agitation.value },
        onShake = shake,
    )

    LaunchedEffect(Unit) {
        if (uiState.cocktail == null) viewModel.fetchRandomCocktail()
    }
}

@Composable
fun StartViewContent(
    modifier: Modifier = Modifier,
    uiState: StartViewState = StartViewState(),
    navController: NavController = rememberNavController(),
    agitation: () -> Float = { 0f },
    onShake: () -> Unit = {},
) {
    val cocktail = uiState.cocktail

    when {
        cocktail == null && uiState.error != null -> {
            MessageView(
                modifier = modifier,
                title = "Não foi possível servir um cocktail.",
                detail = "Verifica a ligação à internet e tenta outra vez.\n(${uiState.error})",
                actionLabel = "Tentar outra vez",
                onAction = onShake,
            )
        }
        cocktail == null -> {
            LoadingView(modifier)
        }
        else -> {
            ServedCocktail(
                modifier = modifier,
                cocktail = cocktail,
                isLoading = uiState.isLoading,
                error = uiState.error,
                agitation = agitation,
                onOpen = { navController.navigateToCocktail(cocktail) },
                onShake = onShake,
            )
        }
    }
}

@Composable
private fun ServedCocktail(
    cocktail: Cocktail,
    isLoading: Boolean,
    error: String?,
    agitation: () -> Float,
    onOpen: () -> Unit,
    onShake: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var liquidColor by remember { mutableStateOf(Cherry) }
    val drinkColor by animateColorAsState(liquidColor, tween(1200), label = "drink")

    Box(modifier = modifier.fillMaxSize()) {

        // o líquido da bebida servida, que se agita com o telemóvel
        TiltLiquid(
            color = drinkColor,
            agitation = agitation,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .align(Alignment.BottomCenter),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 110.dp),
        ) {
            // respiro entre o nome da app e a bebida
            Spacer(Modifier.height(28.dp))

            Box(modifier = Modifier.fillMaxWidth()) {

                // cada cocktail novo entra a crescer, o anterior desvanece
                AnimatedContent(
                    targetState = cocktail,
                    contentKey = { it.id },
                    transitionSpec = {
                        (fadeIn(tween(500)) + scaleIn(tween(600), initialScale = 0.85f))
                            .togetherWith(fadeOut(tween(250)))
                    },
                    label = "served",
                ) { served ->
                    Column {
                        // a foto sai pela esquerda do ecrã (no detalhe sai pela direita)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                        ) {
                            val request = remember(served.imageURL) { drinkPhotoRequest(context, served.imageURL) }
                            AsyncImage(
                                modifier = Modifier
                                    .size(250.dp)
                                    .align(Alignment.CenterStart)
                                    .offset(x = (-50).dp)
                                    // treme um pouco enquanto o líquido está agitado
                                    .graphicsLayer {
                                        val shake = agitation()
                                        rotationZ = sin(shake * 40f) * 6f * shake
                                    }
                                    .clip(CircleShape)
                                    .border(5.dp, drinkColor, CircleShape)
                                    .clickable(onClickLabel = "Abrir ${served.name}", onClick = onOpen),
                                model = request,
                                placeholder = ColorPainter(CharcoalLight),
                                contentDescription = "Fotografia de ${served.name}",
                                contentScale = ContentScale.Crop,
                                onSuccess = { state -> extractDrinkColor(state) { liquidColor = it } },
                            )
                        }

                        Text(
                            text = served.name ?: "",
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 42.sp, lineHeight = 48.sp),
                            color = Cream,
                            modifier = Modifier
                                .padding(horizontal = 24.dp)
                                .clickable(onClickLabel = "Abrir ${served.name}", onClick = onOpen),
                        )
                        Text(
                            text = served.shortDescription(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                        )
                        TextButton(
                            onClick = onOpen,
                            modifier = Modifier.padding(start = 24.dp),
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                        ) {
                            Text("Ver receita", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // o shaker fica fixo ao lado da foto (não desvanece com cada cocktail)
                ShakerButton(
                    isLoading = isLoading,
                    agitation = agitation,
                    onClick = onShake,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 52.dp, end = 24.dp),
                )
            }

            if (error != null) {
                Text(
                    text = "Não foi possível trazer outro. Verifica a ligação.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
            }
        }
    }
}

/**
 * O botão é um shaker: toca para pedir outro cocktail.
 * Enquanto o novo cocktail não chega (ou logo depois de agitar o telemóvel), abana.
 */
@Composable
private fun ShakerButton(
    isLoading: Boolean,
    agitation: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = isReducedMotion()
    val wobble = rememberInfiniteTransition(label = "wobble").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(110, easing = LinearEasing), RepeatMode.Reverse),
        label = "wobble",
    )
    val loading by animateFloatAsState(if (isLoading) 1f else 0f, label = "loading")

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .graphicsLayer {
                    if (!reducedMotion) {
                        rotationZ = wobble.value * 14f * max(loading, agitation())
                    }
                }
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(1.5.dp, Cream.copy(alpha = 0.18f), CircleShape)
                .clickable(onClickLabel = "Outro cocktail", role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            LiquidIcon(glyph = NavGlyph.Shaker, selected = true, size = 46.dp)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Agita",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp, lineHeight = 22.sp),
            color = Cream,
        )
        Text(
            text = if (isLoading) "a preparar…" else "para outro",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF171513)
@Composable
fun StartViewPreview() {
    Cocktail_dictionaryTheme {
        StartViewContent(
            uiState = StartViewState(
                cocktail = Cocktail(
                    name = "Negroni",
                    category = "Ordinary Drink",
                    alcoholic = "Alcoholic",
                )
            )
        )
    }
}
