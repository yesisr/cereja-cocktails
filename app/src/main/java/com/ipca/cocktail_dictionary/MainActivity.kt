package com.ipca.cocktail_dictionary

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ipca.cocktail_dictionary.models.Cocktail
import com.ipca.cocktail_dictionary.models.FavoritesRepository
import com.ipca.cocktail_dictionary.models.Translations
import com.ipca.cocktail_dictionary.ui.components.MyBottomBar
import com.ipca.cocktail_dictionary.ui.components.MyTopBar
import com.ipca.cocktail_dictionary.ui.components.grain
import com.ipca.cocktail_dictionary.ui.components.rememberGrainBrush
import com.ipca.cocktail_dictionary.ui.favorites.FavoritesView
import com.ipca.cocktail_dictionary.ui.home.CocktailDetailView
import com.ipca.cocktail_dictionary.ui.home.CocktailsView
import com.ipca.cocktail_dictionary.ui.search.SearchView
import com.ipca.cocktail_dictionary.ui.start.StartView
import com.ipca.cocktail_dictionary.ui.theme.Cocktail_dictionaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // traduções para português de Portugal (assets/traducoes_pt.json)
        Translations.load(applicationContext)
        // barras do sistema transparentes com ícones claros (a app é sempre escura)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            val navController = rememberNavController()
            var title by remember { mutableStateOf("Cocktails") }
            var isBaseScreen by remember { mutableStateOf(true) }
            var isBrand by remember { mutableStateOf(false) }
            var topBarActions by remember { mutableStateOf<@Composable () -> Unit>({}) }

            val grainBrush = rememberGrainBrush()

            Cocktail_dictionaryTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .grain(grainBrush),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        MyTopBar(
                            navController = navController,
                            title = title,
                            isBaseScreen = isBaseScreen,
                            actions = topBarActions,
                            isBrand = isBrand,
                        )
                    },
                    bottomBar = {
                        MyBottomBar(
                            navController = navController
                        )
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Start.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Start.route) {
                            title = "Cereja"
                            isBrand = true
                            isBaseScreen = true
                            topBarActions = {}
                            StartView(
                                navController = navController
                            )
                        }
                        composable(Screen.Home.route) {
                            title = "Cocktails"
                            isBrand = false
                            isBaseScreen = true
                            topBarActions = {}
                            CocktailsView(
                                navController = navController
                            )
                        }
                        composable(Screen.Search.route) {
                            title = "Pesquisar"
                            isBrand = false
                            isBaseScreen = true
                            topBarActions = {}
                            SearchView(
                                navController = navController
                            )
                        }
                        composable(Screen.Favorites.route) {
                            title = "Favoritos"
                            isBrand = false
                            isBaseScreen = true
                            topBarActions = {}
                            FavoritesView(
                                navController = navController
                            )
                        }
                        composable(Screen.CocktailDetail.route) { backStackEntry ->
                            // os dados vêm na rota
                            val cocktail = Cocktail(
                                id = backStackEntry.arguments?.getString("id")?.decodeURL(),
                                name = backStackEntry.arguments?.getString("name")?.decodeURL(),
                                category = backStackEntry.arguments?.getString("category")?.decodeURL(),
                                alcoholic = backStackEntry.arguments?.getString("alcoholic")?.decodeURL(),
                                glass = backStackEntry.arguments?.getString("glass")?.decodeURL(),
                                imageURL = backStackEntry.arguments?.getString("imageURL")?.decodeURL(),
                            )
                            val favorites by FavoritesRepository.favorites.collectAsState()

                            title = cocktail.name ?: ""
                            isBrand = false
                            isBaseScreen = false
                            topBarActions = {
                                val isFavorite = favorites.any { it.id == cocktail.id }

                                // bookmark
                                IconButton(
                                    onClick = { FavoritesRepository.toggle(cocktail) }
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            if (isFavorite) R.drawable.baseline_favorite_24
                                            else R.drawable.outline_favorite_border_24
                                        ),
                                        contentDescription = if (isFavorite) "Remover dos favoritos" else "Guardar nos favoritos",
                                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else LocalContentColor.current,
                                    )
                                }

                                // partilhar
                                IconButton(
                                    onClick = {
                                        val intentShare = Intent(Intent.ACTION_SEND)
                                        intentShare.setType("text/plain")
                                        intentShare.putExtra(Intent.EXTRA_SUBJECT, cocktail.name)
                                        intentShare.putExtra(
                                            Intent.EXTRA_TEXT,
                                            "https://www.thecocktaildb.com/drink/${cocktail.id}"
                                        )
                                        startActivity(Intent.createChooser(intentShare, "Partilhar"))
                                    }
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.outline_share_24),
                                        contentDescription = "Partilhar"
                                    )
                                }
                            }
                            CocktailDetailView(
                                cocktail = cocktail
                            )
                        }
                    }
                }
            }
        }
    }
}

sealed class Screen(val route: String) {
    object Start : Screen("start")
    object Home : Screen("home")
    object Search : Screen("search")
    object Favorites : Screen("favorites")
    object CocktailDetail : Screen("cocktail_detail/{id}/{name}/{category}/{alcoholic}/{glass}/{imageURL}")
}
