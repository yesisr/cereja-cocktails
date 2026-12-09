package com.ipca.cocktail_dictionary.ui.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ipca.cocktail_dictionary.R
import com.ipca.cocktail_dictionary.models.Cocktail
import com.ipca.cocktail_dictionary.ui.components.LiquidIcon
import com.ipca.cocktail_dictionary.ui.components.LoadingView
import com.ipca.cocktail_dictionary.ui.components.MessageView
import com.ipca.cocktail_dictionary.ui.components.NavGlyph
import com.ipca.cocktail_dictionary.ui.home.CocktailList
import com.ipca.cocktail_dictionary.ui.theme.Ash
import com.ipca.cocktail_dictionary.ui.theme.Cocktail_dictionaryTheme
import com.ipca.cocktail_dictionary.ui.theme.Cream

// Clássicos para quem não sabe por onde começar
private val suggestions = listOf(
    "Margarita", "Mojito", "Negroni", "Daiquiri",
    "Cosmopolitan", "Old Fashioned", "Mimosa", "Bellini",
)

@Composable
fun SearchView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val viewModel: SearchViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    SearchViewContent(
        modifier = modifier,
        uiState = uiState,
        navController = navController,
        onSearch = { query -> viewModel.searchCocktails(query) },
        onClear = { viewModel.clearSearch() },
    )
}

@Composable
fun SearchViewContent(
    modifier: Modifier = Modifier,
    uiState: SearchViewState = SearchViewState(),
    navController: NavController = rememberNavController(),
    onSearch: (String) -> Unit = {},
    onClear: () -> Unit = {},
) {
    var query by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current

    val search: (String) -> Unit = { text ->
        query = text
        keyboard?.hide()                    // fecha o teclado para se verem os resultados
        focusManager.clearFocus(force = true)
        onSearch(text)
    }

    Column(modifier = modifier.fillMaxSize()) {

        SearchBar(
            query = query,
            onQueryChange = { text ->
                query = text
                // apagar o texto todo também limpa os resultados
                if (text.isBlank()) onClear()
            },
            isLoading = uiState.isLoading,
            onSearch = { search(query) },
            onClear = {
                query = ""
                onClear()
            },
        )

        when {
            uiState.isLoading -> {
                LoadingView()
            }
            uiState.error != null -> {
                MessageView(
                    title = "Não foi possível pesquisar.",
                    detail = "Verifica a ligação à internet e tenta outra vez.\n(${uiState.error})",
                    actionLabel = "Tentar outra vez",
                    onAction = { search(query) },
                )
            }
            !uiState.hasSearched -> {
                Suggestions(onPick = { name -> search(name) })
            }
            uiState.cocktails.isEmpty() -> {
                MessageView(
                    title = "Nenhum cocktail com esse nome.",
                    detail = "Confirma a ortografia ou escreve só uma parte do nome.",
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

/**
 * Barra de pesquisa em cápsula:
 * lupa (enche-se de líquido enquanto escreves ou pesquisas) · texto · limpar · botão de pesquisar.
 */
@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    isLoading: Boolean,
    onSearch: () -> Unit,
    onClear: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        if (focused) MaterialTheme.colorScheme.primary else Cream.copy(alpha = 0.10f),
        label = "border",
    )
    val shape = RoundedCornerShape(32.dp)

    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .height(64.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.5.dp, borderColor, shape)
            .padding(start = 18.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LiquidIcon(
            glyph = NavGlyph.Lens,
            selected = focused || isLoading,
            size = 28.dp,
        )
        Spacer(Modifier.width(12.dp))

        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = "Nome do cocktail" },
            textStyle = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp, color = Cream),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            singleLine = true,
            interactionSource = interaction,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Que cocktail?",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                            color = Ash.copy(alpha = 0.6f),
                        )
                    }
                    innerTextField()
                }
            },
        )

        // limpar: só aparece quando há texto
        AnimatedVisibility(
            visible = query.isNotEmpty(),
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
        ) {
            IconButton(onClick = onClear) {
                Icon(
                    painter = painterResource(R.drawable.outline_close_24),
                    contentDescription = "Limpar",
                    tint = Ash,
                )
            }
        }

        // pesquisar
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(onClickLabel = "Pesquisar", role = Role.Button, onClick = onSearch),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.baseline_arrow_forward_24),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

/** Antes da primeira pesquisa: clássicos em pílulas, um toque pesquisa. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Suggestions(onPick: (String) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp)) {
        Text(
            text = "Experimenta um clássico",
            style = MaterialTheme.typography.titleLarge,
            color = Cream,
        )
        Text(
            text = "Ou escreve o nome, ou parte dele: \"mar\" encontra Margarita.",
            style = MaterialTheme.typography.bodyMedium,
            color = Ash,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            suggestions.forEach { name ->
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge,
                    color = Cream,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, Cream.copy(alpha = 0.2f), RoundedCornerShape(50))
                        .clickable(onClickLabel = "Pesquisar $name", role = Role.Button) { onPick(name) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF171513)
@Composable
fun SearchViewPreview() {
    Cocktail_dictionaryTheme {
        SearchViewContent(
            uiState = SearchViewState(
                hasSearched = true,
                cocktails = arrayListOf(
                    Cocktail(name = "Margarita", category = "Bebida simples", alcoholic = "com álcool"),
                ),
            )
        )
    }
}
