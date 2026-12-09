package com.ipca.cocktail_dictionary.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ipca.cocktail_dictionary.models.Cocktail
import com.ipca.cocktail_dictionary.ui.components.LiquidLetter
import com.ipca.cocktail_dictionary.ui.components.LoadingView
import com.ipca.cocktail_dictionary.ui.components.MessageView
import com.ipca.cocktail_dictionary.ui.theme.Cocktail_dictionaryTheme
import com.ipca.cocktail_dictionary.ui.theme.Ash

@Composable
fun CocktailsView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: CocktailsViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    CocktailsViewContent(
        modifier = modifier,
        uiState = uiState,
        navController = navController,
        onLetterClick = { letter -> viewModel.fetchCocktails(letter) },
    )

    LaunchedEffect(Unit) {
        // só carrega se ainda não houver dados (ao voltar do detalhe não recarrega)
        if (uiState.cocktails.isEmpty()) {
            viewModel.fetchCocktails(uiState.letter)
        }
    }
}

@Composable
fun CocktailsViewContent(
    modifier: Modifier = Modifier,
    uiState: CocktailsViewState = CocktailsViewState(),
    navController: NavController = rememberNavController(),
    onLetterClick: (String) -> Unit = {},
) {
    Column(modifier = modifier.fillMaxSize()) {

        // Cabeçalho: a letra escolhida, gigante, a encher-se de líquido
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 24.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            LiquidLetter(
                letter = uiState.letter,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.weight(1f))
            // a contagem só aparece quando há cocktails (o vazio já tem a sua mensagem)
            if (!uiState.isLoading && uiState.error == null && uiState.cocktails.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(bottom = 2.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    val count = uiState.cocktails.size
                    Text(
                        text = if (count == 1) "1 cocktail" else "$count cocktails",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "começados por ${uiState.letter.uppercase()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        LetterRail(
            selected = uiState.letter,
            onLetterClick = onLetterClick,
        )
        Spacer(Modifier.height(4.dp))

        when {
            uiState.isLoading -> {
                LoadingView()
            }
            uiState.error != null -> {
                MessageView(
                    title = "Não foi possível carregar os cocktails.",
                    detail = "Verifica a ligação à internet e tenta outra vez.\n(${uiState.error})",
                    actionLabel = "Tentar outra vez",
                    onAction = { onLetterClick(uiState.letter) },
                )
            }
            uiState.cocktails.isEmpty() -> {
                MessageView(
                    title = "Nenhum cocktail começa por ${uiState.letter.uppercase()}.",
                    detail = "Escolhe outra letra.",
                )
            }
            else -> {
                CocktailList(
                    cocktails = uiState.cocktails,
                    navController = navController,
                )
            }
        }
    }
}

/** O alfabeto, como o índice de uma carta de bar. */
@Composable
private fun LetterRail(
    selected: String,
    onLetterClick: (String) -> Unit,
) {
    val letters = ('a'..'z').map { "$it" }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        listState.scrollToItem((letters.indexOf(selected) - 3).coerceAtLeast(0))
    }

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        items(letters) { letter ->
            val isSelected = letter == selected
            val color by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Ash.copy(alpha = 0.55f),
                label = "letter",
            )
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Tab) { onLetterClick(letter) }
                    .semantics {
                        this.selected = isSelected
                        contentDescription = "Letra ${letter.uppercase()}"
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = letter.uppercase(),
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 23.sp),
                    color = color,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF171513)
@Composable
fun CocktailsViewPreview() {
    Cocktail_dictionaryTheme {
        CocktailsViewContent(
            uiState = CocktailsViewState(
                cocktails = arrayListOf(
                    Cocktail(name = "Margarita", category = "Ordinary Drink", alcoholic = "Alcoholic"),
                    Cocktail(name = "Mojito", category = "Cocktail", alcoholic = "Alcoholic"),
                ),
                letter = "m",
            )
        )
    }
}
