package com.ipca.cocktail_dictionary.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ipca.cocktail_dictionary.Screen
import com.ipca.cocktail_dictionary.encodeURL
import com.ipca.cocktail_dictionary.models.Cocktail

// Lista reutilizada nos ecrãs Cocktails, Pesquisar e Favoritos.
@Composable
fun CocktailList(
    modifier: Modifier = Modifier,
    cocktails: List<Cocktail> = arrayListOf(),
    navController: NavController = rememberNavController(),
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        itemsIndexed(
            items = cocktails
        ) { index, cocktail ->
            CocktailViewRow(
                modifier = Modifier
                    .clickable { navController.navigateToCocktail(cocktail) },
                cocktail = cocktail
            )
        }
    }
}

// Abre o detalhe passando os dados do cocktail na rota (como o MyNews faz com title/url).
// Usado pela lista e pelo ecrã de Início.
fun NavController.navigateToCocktail(cocktail: Cocktail) {
    navigate(
        Screen.CocktailDetail.route
            .replace("{id}", cocktail.id?.encodeURL() ?: "")
            .replace("{name}", cocktail.name?.encodeURL() ?: "")
            .replace("{category}", cocktail.category?.encodeURL() ?: "")
            .replace("{alcoholic}", cocktail.alcoholic?.encodeURL() ?: "")
            .replace("{glass}", cocktail.glass?.encodeURL() ?: "")
            .replace("{imageURL}", cocktail.imageURL?.encodeURL() ?: "")
    )
}
