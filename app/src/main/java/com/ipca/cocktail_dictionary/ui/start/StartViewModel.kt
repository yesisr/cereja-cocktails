package com.ipca.cocktail_dictionary.ui.start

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

data class StartViewState(
    val cocktail: Cocktail? = null,
    val error: String? = null,
    val isLoading: Boolean = false,
)

class StartViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(StartViewState())
    val uiState: StateFlow<StartViewState> = _uiState.asStateFlow()

    // Um cocktail ao acaso. Enquanto o novo não chega, o anterior continua no ecrã.
    fun fetchRandomCocktail() {
        if (_uiState.value.isLoading) return

        _uiState.value = _uiState.value.copy(
            isLoading = true,
            error = null,
        )

        viewModelScope.launch(Dispatchers.IO) {
            val client = OkHttpClient()
            val request = Request.Builder()
                .url("https://www.thecocktaildb.com/api/json/v1/1/random.php")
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

                var cocktailResult: Cocktail? = null
                if (!resultJson.isNull("drinks")) {
                    val drinksJson = resultJson.getJSONArray("drinks")
                    cocktailResult = Cocktail.fromJson(drinksJson.getJSONObject(0))
                }

                viewModelScope.launch(Dispatchers.Main) {
                    _uiState.value = _uiState.value.copy(
                        cocktail = cocktailResult ?: _uiState.value.cocktail,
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
