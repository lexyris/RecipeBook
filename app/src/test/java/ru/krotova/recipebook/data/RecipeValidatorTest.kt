package ru.krotova.recipebook.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Юнит-тесты валидации формы. Запуск: правый клик по классу → Run, или ./gradlew test */
class RecipeValidatorTest {

    @Test
    fun emptyTitle_returnsNameError() {
        val errors = RecipeValidator.errors("", "мука", "смешать", 10, 2)
        assertTrue(errors.contains("Введите название"))
    }

    @Test
    fun emptyIngredients_returnsIngredientsError() {
        val errors = RecipeValidator.errors("Суп", "", "варить", 10, 2)
        assertTrue(errors.contains("Добавьте ингредиенты"))
    }

    @Test
    fun emptySteps_returnsStepsError() {
        val errors = RecipeValidator.errors("Суп", "вода", "", 10, 2)
        assertTrue(errors.contains("Опишите шаги приготовления"))
    }

    @Test
    fun zeroTime_returnsTimeError() {
        val errors = RecipeValidator.errors("Суп", "вода", "варить", 0, 2)
        assertTrue(errors.contains("Укажите время больше нуля"))
    }

    @Test
    fun zeroServings_returnsServingsError() {
        val errors = RecipeValidator.errors("Суп", "вода", "варить", 10, 0)
        assertTrue(errors.contains("Нужна хотя бы одна порция"))
    }

    @Test
    fun validFields_returnsNoErrors() {
        val errors = RecipeValidator.errors("Борщ", "свёкла", "сварить", 40, 4)
        assertEquals(emptyList<String>(), errors)
    }
}
