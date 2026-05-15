package com.kavyakanaja.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.kavyakanaja.data.model.Poem
import com.kavyakanaja.data.model.Poet
import java.time.LocalDate

class PoemRepository(private val context: Context) {
    private val gson = Gson()

    val poems: List<Poem> by lazy {
        readAsset("poems.json", object : TypeToken<List<Poem>>() {})
    }

    val poets: List<Poet> by lazy {
        readAsset("poets.json", object : TypeToken<List<Poet>>() {})
    }

    fun poemOfTheDay(date: LocalDate = LocalDate.now()): Poem? {
        if (poems.isEmpty()) return null
        return poems[date.dayOfYear % poems.size]
    }

    fun searchPoems(query: String, era: String?, genre: String?): List<Poem> {
        val normalizedQuery = query.trim().lowercase()
        return poems.filter { poem ->
            val queryMatches = normalizedQuery.isBlank() ||
                poem.title.lowercase().contains(normalizedQuery) ||
                poem.poetName.lowercase().contains(normalizedQuery) ||
                poem.summary.lowercase().contains(normalizedQuery) ||
                poem.lines.joinToString(" ").lowercase().contains(normalizedQuery)
            val eraMatches = era == null || poem.era == era
            val genreMatches = genre == null || poem.genre == genre
            queryMatches && eraMatches && genreMatches
        }
    }

    fun poemById(id: String): Poem? = poems.firstOrNull { it.id == id }

    fun poetById(id: String): Poet? = poets.firstOrNull { it.id == id }

    private fun <T> readAsset(fileName: String, typeToken: TypeToken<T>): T {
        return try {
            val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
            gson.fromJson(json, typeToken.type)
        } catch (e: Exception) {
            gson.fromJson("[]", typeToken.type)
        }
    }
}
