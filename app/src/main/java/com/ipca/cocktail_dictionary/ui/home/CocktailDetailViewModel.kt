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

data class CocktailDetailViewState(
    val cocktail: Cocktail? = null,
    val error: String? = null,
    val isLoading: Boolean = false,
)

// A receita (ingredientes e preparação) é demasiado longa para ir na rota,
// por isso o detalhe pede o cocktail completo à API pelo id.
class CocktailDetailViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CocktailDetailViewState())
    val uiState: StateFlow<CocktailDetailViewState> = _uiState.asStateFlow()

    fun fetchCocktail(id: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null,
        )

        viewModelScope.launch(Dispatchers.IO) {
            val client = OkHttpClient()
            val request = Request.Builder()
                .url("https://www.thecocktaildb.com/api/json/v1/1/lookup.php?i=$id")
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

                if (resultJson.isNull("drinks")) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Cocktail não encontrado",
                    )
                    return@launch
                }

                val drinksJson = resultJson.getJSONArray("drinks")
                val cocktailResult = Cocktail.fromJson(drinksJson.getJSONObject(0))

                viewModelScope.launch(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        cocktail = cocktailResult,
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
