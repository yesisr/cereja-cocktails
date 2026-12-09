package com.ipca.cocktail_dictionary.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.ipca.cocktail_dictionary.models.Cocktail
import com.ipca.cocktail_dictionary.models.Ingredient
import com.ipca.cocktail_dictionary.ui.components.LoadingView
import com.ipca.cocktail_dictionary.ui.components.TiltLiquid
import com.ipca.cocktail_dictionary.ui.components.drinkPhotoRequest
import com.ipca.cocktail_dictionary.ui.components.extractDrinkColor
import com.ipca.cocktail_dictionary.ui.components.sentence
import com.ipca.cocktail_dictionary.ui.theme.Ash
import com.ipca.cocktail_dictionary.ui.theme.Charcoal
import com.ipca.cocktail_dictionary.ui.theme.CharcoalLight
import com.ipca.cocktail_dictionary.ui.theme.Cherry
import com.ipca.cocktail_dictionary.ui.theme.Cocktail_dictionaryTheme
import com.ipca.cocktail_dictionary.ui.theme.Cream

/**
 * O nome, a foto e a descrição chegam pela rota (aparecem logo).
 * A receita (ingredientes e preparação) chega do CocktailDetailViewModel.
 */
@Composable
fun CocktailDetailView(
    modifier: Modifier = Modifier,
    cocktail: Cocktail = Cocktail(),
    viewModel: CocktailDetailViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    CocktailDetailViewContent(
        modifier = modifier,
        cocktail = cocktail,
        uiState = uiState,
        onRetry = { viewModel.fetchCocktail(cocktail.id ?: "") },
    )

    LaunchedEffect(cocktail.id) {
        if (uiState.cocktail == null) viewModel.fetchCocktail(cocktail.id ?: "")
    }
}

@Composable
fun CocktailDetailViewContent(
    modifier: Modifier = Modifier,
    cocktail: Cocktail = Cocktail(),
    uiState: CocktailDetailViewState = CocktailDetailViewState(),
    onRetry: () -> Unit = {},
) {
    val context = LocalContext.current

    // A cor da bebida: começa em Cherry e passa para a cor tirada da fotografia
    var liquidColor by remember { mutableStateOf(Cherry) }
    val drinkColor by animateColorAsState(liquidColor, tween(1200), label = "drink")

    val request = remember(cocktail.imageURL) { drinkPhotoRequest(context, cocktail.imageURL) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val liquidHeight = 150.dp
        val screenHeight = maxHeight

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            // Conteúdo com, pelo menos, a altura do ecrã menos o líquido:
            // assim o líquido fica sempre no fundo (e, numa receita longa, depois dela).
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = screenHeight - liquidHeight),
            ) {
                // A foto é redonda (o copo visto de cima) e sai pela direita do ecrã
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    AsyncImage(
                        modifier = Modifier
                            .size(290.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 80.dp)
                            .clip(CircleShape)
                            .border(5.dp, drinkColor, CircleShape),
                        model = request,
                        placeholder = ColorPainter(CharcoalLight),
                        contentDescription = "Fotografia de ${cocktail.name}",
                        contentScale = ContentScale.Crop,
                        onSuccess = { state -> extractDrinkColor(state) { liquidColor = it } },
                    )
                }

                Text(
                    text = cocktail.name ?: "",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        shadow = Shadow(Charcoal.copy(alpha = 0.8f), Offset(0f, 2f), blurRadius = 24f)
                    ),
                    color = Cream,
                    modifier = Modifier
                        .offset(y = (-30).dp)
                        .padding(horizontal = 24.dp),
                )

                Text(
                    text = cocktail.sentence(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Cream.copy(alpha = 0.86f),
                    modifier = Modifier
                        .offset(y = (-18).dp)
                        .padding(horizontal = 24.dp),
                )

                Recipe(
                    uiState = uiState,
                    accent = drinkColor,
                    onRetry = onRetry,
                )
            }

            // o líquido da bebida, que inclina com o telemóvel
            TiltLiquid(
                color = drinkColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(liquidHeight),
            )
        }
    }
}

@Composable
private fun Recipe(
    uiState: CocktailDetailViewState,
    accent: Color,
    onRetry: () -> Unit,
) {
    val recipe = uiState.cocktail

    when {
        uiState.isLoading && recipe == null -> {
            LoadingView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                color = accent,
            )
        }
        uiState.error != null && recipe == null -> {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                Text(
                    text = "Não foi possível carregar a receita.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ash,
                )
                TextButton(
                    onClick = onRetry,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp),
                ) {
                    Text("Tentar outra vez", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        recipe != null -> {
            // a receita aparece com um fade, sem empurrar nada de repente
            AnimatedVisibility(visible = true, enter = fadeIn(tween(500))) {
                Column(
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (recipe.ingredients.isNotEmpty()) {
                        SectionTitle("Ingredientes")
                        recipe.ingredients.forEach { IngredientRow(it, accent) }
                        Spacer(Modifier.height(14.dp))
                    }
                    if (!recipe.instructions.isNullOrBlank()) {
                        SectionTitle("Preparação")
                        Text(
                            text = recipe.instructions ?: "",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Cream.copy(alpha = 0.9f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = Cream,
    )
}

/** Ingrediente à esquerda, medida à direita, com um ponto na cor da bebida. */
@Composable
private fun IngredientRow(ingredient: Ingredient, accent: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .border(4.dp, accent, CircleShape)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = ingredient.name,
            style = MaterialTheme.typography.titleMedium,
            color = Cream,
            modifier = Modifier.weight(1f),
        )
        if (ingredient.measure.isNotBlank()) {
            Spacer(Modifier.width(12.dp))
            Text(
                text = ingredient.measure,
                style = MaterialTheme.typography.bodyMedium,
                color = Ash,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF171513)
@Composable
fun CocktailDetailViewPreview() {
    val margarita = Cocktail(
        name = "Margarita",
        category = "Bebida simples",
        alcoholic = "com álcool",
        glass = "copo de cocktail",
        instructions = "Esfrega a borda do copo com a rodela de lima para o sal ficar agarrado.",
        ingredients = arrayListOf(
            Ingredient("Tequila", "45 ml"),
            Ingredient("Triple sec", "15 ml"),
            Ingredient("Sumo de lima", "30 ml"),
            Ingredient("Sal", ""),
        ),
    )
    Cocktail_dictionaryTheme {
        CocktailDetailViewContent(
            cocktail = margarita,
            uiState = CocktailDetailViewState(cocktail = margarita),
        )
    }
}
