package ru.krotova.recipebook.data

import org.junit.Assert.assertEquals
import org.junit.Test

/** Юнит-тесты чистых функций: подписи, порции, сортировка. */
class ModelsTest {

    @Test
    fun categoryLabel_breakfast() {
        assertEquals("Завтрак", categoryLabel("breakfast"))
    }

    @Test
    fun difficultyLabel_medium() {
        assertEquals("Средне", difficultyLabel("medium"))
    }

    @Test
    fun scaleIngredients_doublesAmounts() {
        val scaled = scaleIngredients("Мука — 100 г\nМолоко — 200 мл", from = 2, to = 4)
        assertEquals("Мука — 200 г\nМолоко — 400 мл", scaled)
    }

    @Test
    fun scaleIngredients_samePortions_unchanged() {
        val text = "Сахар — 2 ст. л."
        assertEquals(text, scaleIngredients(text, from = 3, to = 3))
    }

    @Test
    fun sortRecipes_byTime() {
        val a = sample("Блины", 40)
        val b = sample("Омлет", 12)
        val sorted = sortRecipes(listOf(a, b), "time")
        assertEquals(listOf("Омлет", "Блины"), sorted.map { it.title })
    }

    @Test
    fun sortRecipes_byTitle() {
        val a = sample("Борщ", 90)
        val b = sample("Оладьи", 25)
        val sorted = sortRecipes(listOf(a, b), "title")
        assertEquals(listOf("Борщ", "Оладьи"), sorted.map { it.title })
    }

    private fun sample(title: String, time: Int) = Recipe(
        title = title,
        category = "lunch",
        difficulty = "easy",
        timeMinutes = time,
        servings = 2,
        rating = 4f,
        ingredients = "вода",
        steps = "варить",
        photo = "photo_soup"
    )
}
