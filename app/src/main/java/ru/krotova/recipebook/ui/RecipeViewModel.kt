package ru.krotova.recipebook.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.krotova.recipebook.data.AppDatabase
import ru.krotova.recipebook.data.Recipe
import ru.krotova.recipebook.data.SeedData

/** Мост между экранами и Room. Имя повара — в SharedPreferences. */
class RecipeViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).recipeDao()
    private val prefs = app.getSharedPreferences("recipebook", Context.MODE_PRIVATE)

    val recipes = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    var cookName by mutableStateOf(prefs.getString("cook_name", "Кротова В.И.") ?: "Кротова В.И.")
        private set
    var cookPhoto by mutableStateOf(prefs.getString("cook_photo", "") ?: "")
        private set

    init {
        viewModelScope.launch {
            if (dao.count() == 0) dao.insertAll(SeedData.all)
        }
    }

    fun updateCookName(value: String) {
        cookName = value
        prefs.edit().putString("cook_name", value).apply()
    }

    fun updateCookPhoto(path: String) {
        cookPhoto = path
        prefs.edit().putString("cook_photo", path).apply()
    }

    fun toggleFavorite(recipe: Recipe) = viewModelScope.launch {
        dao.update(recipe.copy(isFavorite = !recipe.isFavorite))
    }

    fun save(recipe: Recipe, onSaved: (Long) -> Unit = {}) = viewModelScope.launch {
        val id = if (recipe.id == 0L) dao.insert(recipe) else {
            dao.update(recipe)
            recipe.id
        }
        onSaved(id)
    }

    fun delete(recipe: Recipe) = viewModelScope.launch { dao.delete(recipe) }

    fun randomId(): Long? = recipes.value.randomOrNull()?.id
}
