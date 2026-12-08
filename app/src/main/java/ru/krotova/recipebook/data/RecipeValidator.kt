package ru.krotova.recipebook.data

object RecipeValidator {
    fun errors(title: String, ingredients: String, steps: String, timeMinutes: Int, servings: Int): List<String> {
        val out = mutableListOf<String>()
        if (title.isBlank()) out += "Введите название"
        if (ingredients.isBlank()) out += "Добавьте ингредиенты"
        if (steps.isBlank()) out += "Опишите шаги приготовления"
        if (timeMinutes <= 0) out += "Укажите время больше нуля"
        if (servings <= 0) out += "Нужна хотя бы одна порция"
        return out
    }
}
