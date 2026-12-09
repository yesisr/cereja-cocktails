package com.ipca.cocktail_dictionary.models

import org.json.JSONObject

class Cocktail (
    var id: String? = null,
    var name: String? = null,
    var category: String? = null,
    var alcoholic: String? = null,
    var glass: String? = null,
    var imageURL: String? = null,
    var instructions: String? = null,
    var ingredients: List<Ingredient> = arrayListOf(),
) {
    companion object {
        fun fromJson(cocktailJson: JSONObject): Cocktail {
            val id = cocktailJson.getString("idDrink")

            // A API não dá uma lista: dá 15 pares strIngredient1..15 / strMeasure1..15
            val ingredientsResult = arrayListOf<Ingredient>()
            for (index in 1..15) {
                if (cocktailJson.isNull("strIngredient$index")) continue
                val name = cocktailJson.getString("strIngredient$index")
                if (name.isBlank()) continue
                val measure =
                    if (cocktailJson.isNull("strMeasure$index")) ""
                    else cocktailJson.getString("strMeasure$index")
                ingredientsResult.add(
                    Ingredient(
                        name = Translations.ingredient(name),
                        measure = Translations.measure(measure),
                    )
                )
            }

            return Cocktail(
                id = id,
                name = cocktailJson.getString("strDrink"),
                category = Translations.category(cocktailJson.getString("strCategory")),
                alcoholic = Translations.alcoholic(cocktailJson.getString("strAlcoholic")),
                glass = Translations.glass(cocktailJson.getString("strGlass")),
                imageURL = cocktailJson.getString("strDrinkThumb"),
                instructions = Translations.instructions(
                    id,
                    if (cocktailJson.isNull("strInstructions")) null else cocktailJson.getString("strInstructions"),
                ),
                ingredients = ingredientsResult,
            )
        }
    }
}

class Ingredient(
    var name: String = "",
    var measure: String = "",
)
