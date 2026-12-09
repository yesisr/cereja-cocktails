package com.ipca.cocktail_dictionary.ui.home

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ipca.cocktail_dictionary.models.Cocktail
import com.ipca.cocktail_dictionary.ui.components.shortDescription
import com.ipca.cocktail_dictionary.ui.theme.CharcoalLight
import com.ipca.cocktail_dictionary.ui.theme.Cocktail_dictionaryTheme
import com.ipca.cocktail_dictionary.ui.theme.Cream

@Composable
fun CocktailViewRow(
    modifier: Modifier = Modifier,
    cocktail: Cocktail,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = cocktail.name ?: "",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = cocktail.shortDescription(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(16.dp))
        // foto redonda: o copo visto de cima
        AsyncImage(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .border(1.dp, Cream.copy(alpha = 0.18f), CircleShape),
            placeholder = ColorPainter(CharcoalLight),
            model = cocktail.imageURL?.let { "$it/small" },
            contentDescription = null,
            contentScale = ContentScale.Crop,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF171513)
@Composable
fun CocktailViewRowPreview() {
    Cocktail_dictionaryTheme {
        CocktailViewRow(
            cocktail = Cocktail(
                name = "Margarita",
                category = "Ordinary Drink",
                alcoholic = "Alcoholic",
            )
        )
    }
}
