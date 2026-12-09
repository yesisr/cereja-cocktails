package com.ipca.cocktail_dictionary.ui.components

import com.ipca.cocktail_dictionary.models.Cocktail

/** "Bebida simples, com álcool" (usado nas linhas da lista) */
fun Cocktail.shortDescription(): String =
    listOfNotNull(category, alcoholic).joinToString(", ")

/** "Bebida simples, com álcool. Serve-se em copo de cocktail." (usado no detalhe) */
fun Cocktail.sentence(): String {
    val first = shortDescription()
    val glassPart = glass?.let { "Serve-se em $it." }
    return listOfNotNull(first.ifEmpty { null }?.plus("."), glassPart).joinToString(" ")
}
