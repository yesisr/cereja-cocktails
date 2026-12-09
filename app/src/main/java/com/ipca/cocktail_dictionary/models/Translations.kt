package com.ipca.cocktail_dictionary.models

import android.content.Context
import org.json.JSONObject

/**
 * A TheCocktailDB não tem português. As traduções para português de Portugal
 * estão no ficheiro assets/traducoes_pt.json (feito à mão a partir da API):
 *  - categorias, tipo de álcool, copos e ingredientes (pelo nome em inglês)
 *  - medidas, já convertidas para ml (ex.: "1 1/2 oz" -> "45 ml")
 *  - preparação de cada cocktail (pelo idDrink)
 *
 * Se algo não estiver traduzido (ex.: um cocktail novo na API), fica o texto original.
 */
object Translations {

    private var categories = mapOf<String, String>()
    private var alcohol = mapOf<String, String>()
    private var glasses = mapOf<String, String>()
    private var ingredients = mapOf<String, String>()
    private var measures = mapOf<String, String>()
    private var instructions = mapOf<String, String>()

    fun load(context: Context) {
        if (instructions.isNotEmpty()) return
        val text = context.assets.open("traducoes_pt.json").bufferedReader().use { it.readText() }
        val json = JSONObject(text)
        categories = json.getJSONObject("categorias").toMap()
        alcohol = json.getJSONObject("alcool").toMap()
        glasses = json.getJSONObject("copos").toMap()
        ingredients = json.getJSONObject("ingredientes").toMap()
        measures = json.getJSONObject("medidas").toMap()
        instructions = json.getJSONObject("preparacao").toMap()
    }

    fun category(value: String): String = categories[value] ?: value
    fun alcoholic(value: String): String = alcohol[value] ?: value.lowercase()
    fun glass(value: String): String = glasses[value.lowercase()] ?: value
    fun ingredient(value: String): String = ingredients[value.trim().lowercase()] ?: value.trim()
    fun measure(value: String): String = measures[value.trim()] ?: value.trim()
    fun instructions(id: String, original: String?): String? = instructions[id] ?: original

    private fun JSONObject.toMap(): Map<String, String> {
        val map = HashMap<String, String>()
        for (key in keys()) map[key] = getString(key)
        return map
    }
}
