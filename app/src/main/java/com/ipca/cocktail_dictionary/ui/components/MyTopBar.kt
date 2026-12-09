package com.ipca.cocktail_dictionary.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ipca.cocktail_dictionary.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTopBar(
    navController: NavController = rememberNavController(),
    title: String = "Cocktails",
    isBaseScreen: Boolean = true,
    actions: @Composable () -> Unit = {},
    isBrand: Boolean = false,   // no Início o título é o nome da app, maior e em vermelho-cereja
) {
    TopAppBar(
        title = {
            Text(
                title,
                style = if (isBrand) {
                    MaterialTheme.typography.titleLarge.copy(fontSize = 38.sp, lineHeight = 44.sp)
                } else {
                    MaterialTheme.typography.titleLarge
                },
                color = if (isBrand) MaterialTheme.colorScheme.primary else Color.Unspecified,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            if (!isBaseScreen) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        painter = painterResource(R.drawable.outline_arrow_back_ios_24),
                        contentDescription = "Voltar",
                    )
                }
            }
        },
        actions = { actions() },
        // transparente: deixa ver o fundo (e o grão) por trás
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
            navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
            actionIconContentColor = MaterialTheme.colorScheme.onBackground,
        ),
    )
}
