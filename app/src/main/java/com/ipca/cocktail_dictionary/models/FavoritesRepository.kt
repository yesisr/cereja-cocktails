package com.ipca.cocktail_dictionary.models

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object FavoritesRepository {
    private val _favorites = MutableStateFlow<List<Cocktail>>(arrayListOf())
    val favorites: StateFlow<List<Cocktail>> = _favorites.asStateFlow()

    fun toggle(cocktail: Cocktail) {
        if (_favorites.value.any { it.id == cocktail.id }) {
            _favorites.value = _favorites.value.filter { it.id != cocktail.id }
        } else {
            _favorites.value = _favorites.value + cocktail
        }
    }
}