package com.ipca.cocktail_dictionary.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ipca.cocktail_dictionary.models.Cocktail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class CocktailsViewState(
    val cocktails: List<Cocktail> = arrayListOf(),
    val error: String? = null,
    val isLoading: Boolean = false,
    val letter: String = "a",
)

class CocktailsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CocktailsViewState())
    val uiState: StateFlow<CocktailsViewState> = _uiState.asStateFlow()

    fun fetchCocktails(letter: String = "a") {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null,
            letter = letter,
        )

        viewModelScope.launch(Dispatchers.IO) {
            val client = OkHttpClient()
            val request = Request.Builder()
                .url("https://www.thecocktaildb.com/api/json/v1/1/search.php?f=$letter")
                .build()
            try {
                val response = client.newCall(request).execute()

                // códigos HTTP inesperados (404, 500, ...)
                if (!response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Erro do servidor: ${response.code}",
                    )
                    return@launch
                }

                val result = response.body!!.string()
                val resultJson = JSONObject(result)
                val cocktailsResult = arrayListOf<Cocktail>()

                if (!resultJson.isNull("drinks")) {
                    val drinksJson = resultJson.getJSONArray("drinks")
                    for (index in 0..<drinksJson.length()) {
                        val drinkJson = drinksJson.getJSONObject(index)
                        cocktailsResult.add(Cocktail.fromJson(drinkJson))
                    }
                }

                viewModelScope.launch(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        cocktails = cocktailsResult,
                        isLoading = false,
                    )
                }
            } catch (e: Exception) {
                println(e.localizedMessage)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage,
                )
            }
        }
    }
}
