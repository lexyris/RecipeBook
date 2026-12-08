package ru.krotova.recipebook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.krotova.recipebook.ui.RecipeViewModel
import ru.krotova.recipebook.ui.components.EmptyHint
import ru.krotova.recipebook.ui.components.RecipeListCard
import ru.krotova.recipebook.ui.components.SearchBar

@Composable
fun SearchScreen(vm: RecipeViewModel, onBack: () -> Unit, onRecipe: (Long) -> Unit) {
    val recipes by vm.recipes.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    val q = query.trim().lowercase()
    val shown = if (q.isEmpty()) emptyList() else recipes.filter {
        it.title.lowercase().contains(q) || it.ingredients.lowercase().contains(q)
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") }
                Text("Поиск", style = MaterialTheme.typography.titleLarge)
            }
            SearchBar(text = query, onChange = { query = it }, placeholder = "Название или ингредиент")
        }
        if (q.isEmpty()) {
            item { EmptyHint("Начните вводить название блюда", Modifier.height(180.dp)) }
        } else if (shown.isEmpty()) {
            item { EmptyHint("Ничего не нашлось", Modifier.height(180.dp)) }
        }
        items(shown, key = { it.id }) { recipe ->
            RecipeListCard(recipe, onClick = { onRecipe(recipe.id) }, onHeart = { vm.toggleFavorite(recipe) })
        }
    }
}
