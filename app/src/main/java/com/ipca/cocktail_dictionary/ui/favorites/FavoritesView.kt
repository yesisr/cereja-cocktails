package com.ipca.cocktail_dictionary.ui.favorites

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ipca.cocktail_dictionary.models.FavoritesRepository
import com.ipca.cocktail_dictionary.ui.components.MessageView
import com.ipca.cocktail_dictionary.ui.home.CocktailList
import com.ipca.cocktail_dictionary.ui.theme.Cocktail_dictionaryTheme

@Composable
fun FavoritesView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
) {
    val favorites by FavoritesRepository.favorites.collectAsState()

    if (favorites.isEmpty()) {
        MessageView(
            modifier = modifier,
            title = "Ainda não tens favoritos.",
            detail = "Abre um cocktail e toca no coração para o guardar aqui.",
        )
    } else {
        CocktailList(
            modifier = modifier,
            cocktails = favorites,
            navController = navController,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF171513)
@Composable
fun FavoritesViewPreview() {
    Cocktail_dictionaryTheme {
        FavoritesView()
    }
}
