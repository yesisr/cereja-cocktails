package com.ipca.cocktail_dictionary.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ipca.cocktail_dictionary.encodeURL
import com.ipca.cocktail_dictionary.models.Cocktail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class SearchViewState(
    val cocktails: List<Cocktail> = arrayListOf(),
    val error: String? = null,
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,   // distingue "ainda não pesquisaste" de "sem resultados"
)

class SearchViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SearchViewState())
    val uiState: StateFlow<SearchViewState> = _uiState.asStateFlow()

    // Cada pesquisa tem um número. Se entretanto houver outra pesquisa (ou se o
    // utilizador limpar), a resposta antiga é ignorada quando chegar.
    private var currentSearch = 0

    /** Volta ao estado inicial (sugestões) e ignora a pesquisa que ainda estiver a decorrer. */
    fun clearSearch() {
        currentSearch++
        _uiState.value = SearchViewState()
    }

    fun searchCocktails(query: String) {
        if (query.isBlank()) {
            clearSearch()
            return
        }

        val searchId = ++currentSearch
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null,
            hasSearched = true,
        )

        viewModelScope.launch(Dispatchers.IO) {
            val client = OkHttpClient()
            val request = Request.Builder()
                .url("https://www.thecocktaildb.com/api/json/v1/1/search.php?s=${query.trim().encodeURL()}")
                .build()
            try {
                val response = client.newCall(request).execute()

                // códigos HTTP inesperados (404, 500, ...)
                if (searchId != currentSearch) return@launch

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
                    if (searchId != currentSearch) return@launch
                    _uiState.value = _uiState.value.copy(
                        cocktails = cocktailsResult,
                        isLoading = false,
                    )
                }
            } catch (e: Exception) {
                println(e.localizedMessage)
                if (searchId != currentSearch) return@launch
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage,
                )
            }
        }
    }
}
