package com.ipca.cocktail_dictionary.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ipca.cocktail_dictionary.Screen
import com.ipca.cocktail_dictionary.ui.theme.Cocktail_dictionaryTheme
import com.ipca.cocktail_dictionary.ui.theme.Cream

data class BottomBarItem(
    val glyph: NavGlyph,
    val label: String,
    val route: String,
)

@Composable
fun MyBottomBar(
    navController: NavController = rememberNavController(),
) {
    // rememberSaveable: a seleção sobrevive à rotação do ecrã (remember perdia-a)
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }

    val items = listOf(
        BottomBarItem(
            glyph = NavGlyph.Shaker,
            label = "Início",
            route = Screen.Start.route,
        ),
        BottomBarItem(
            glyph = NavGlyph.Glass,
            label = "A–Z",
            route = Screen.Home.route,
        ),
        BottomBarItem(
            glyph = NavGlyph.Lens,
            label = "Pesquisar",
            route = Screen.Search.route,
        ),
        BottomBarItem(
            glyph = NavGlyph.Heart,
            label = "Favoritos",
            route = Screen.Favorites.route,
        ),
    )

    // mantém o separador certo quando se volta atrás com o botão do sistema
    val backStackEntry by navController.currentBackStackEntryAsState()
    LaunchedEffect(backStackEntry) {
        val index = items.indexOfFirst { it.route == backStackEntry?.destination?.route }
        if (index >= 0) selectedIndex = index
    }

    NavigationBar(
        modifier = Modifier
            // sombra por cima + linha de luz na aresta: a barra parece pousada por cima do conteúdo
            .shadow(elevation = 18.dp, ambientColor = Color.Black, spotColor = Color.Black)
            .drawWithContent {
                drawContent()
                drawLine(
                    color = Cream.copy(alpha = 0.10f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx(),
                )
            },
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
    ) {
        items.forEachIndexed { index, item ->
            val selected = selectedIndex == index
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        // não empilhar separadores: o "voltar" leva sempre ao Início
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                    selectedIndex = index
                },
                // o ícone enche-se de líquido quando está selecionado
                icon = {
                    LiquidIcon(
                        glyph = item.glyph,
                        selected = selected,
                    )
                },
                // etiqueta na mesma letra dos nomes dos cocktails
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                        ),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    // sem o "comprimido" do Material: a seleção é o líquido
                    indicatorColor = Color.Transparent,
                    selectedTextColor = MaterialTheme.colorScheme.onBackground,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF171513)
@Composable
fun MyBottomBarPreview() {
    Cocktail_dictionaryTheme {
        MyBottomBar()
    }
}
