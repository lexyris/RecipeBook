package ru.krotova.recipebook.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val difficulty: String,
    val timeMinutes: Int,
    val servings: Int,
    val rating: Float,
    val ingredients: String,
    val steps: String,
    val photo: String,
    val isFavorite: Boolean = false,
    val isPopular: Boolean = false
)

fun categoryLabel(key: String) = when (key) {
    "breakfast" -> "Завтрак"
    "lunch" -> "Обед"
    "dinner" -> "Ужин"
    else -> "Все"
}

fun difficultyLabel(key: String) = when (key) {
    "easy" -> "Легко"
    "medium" -> "Средне"
    "hard" -> "Сложно"
    else -> key
}

/** Сортировка списка: по названию или по времени. Для каталога. */
fun sortRecipes(recipes: List<Recipe>, key: String): List<Recipe> = when (key) {
    "time" -> recipes.sortedBy { it.timeMinutes }
    else -> recipes.sortedBy { it.title.lowercase() }
}

/** Масштаб чисел в списке ингредиентов при смене порций. */
fun scaleIngredients(text: String, from: Int, to: Int): String {
    if (from <= 0 || from == to) return text
    val k = to.toFloat() / from
    return text.replace(Regex("""\d+[.,]?\d*""")) { m ->
        val n = m.value.replace(',', '.').toFloat()
        val v = n * k
        if (kotlin.math.abs(v - v.toInt()) < 0.05f) v.toInt().toString()
        else String.format("%.1f", v).replace('.', ',')
    }
}
