package ru.krotova.recipebook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.krotova.recipebook.data.sortRecipes
import ru.krotova.recipebook.ui.RecipeViewModel
import ru.krotova.recipebook.ui.components.CategoryChips
import ru.krotova.recipebook.ui.components.EmptyHint
import ru.krotova.recipebook.ui.components.RecipeListCard
import ru.krotova.recipebook.ui.components.SearchBar
import ru.krotova.recipebook.ui.components.SortChips

@Composable
fun CatalogScreen(vm: RecipeViewModel, onRecipe: (Long) -> Unit, onSearch: () -> Unit) {
    val recipes by vm.recipes.collectAsState()
    var category by rememberSaveable { mutableStateOf("all") }
    var sort by rememberSaveable { mutableStateOf("title") }
    val shown = sortRecipes(
        recipes.filter { category == "all" || it.category == category },
        sort
    )

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Каталог", style = MaterialTheme.typography.displayLarge)
            Spacer(Modifier.height(8.dp))
            SearchBar(text = "", onClick = onSearch, placeholder = "Поиск…")
            Spacer(Modifier.height(8.dp))
            CategoryChips(category) { category = it }
            Spacer(Modifier.height(8.dp))
            SortChips(sort) { sort = it }
        }
        if (shown.isEmpty()) {
            item { EmptyHint("В этой категории пока пусто", Modifier.height(200.dp)) }
        }
        items(shown, key = { it.id }) { recipe ->
            RecipeListCard(recipe, onClick = { onRecipe(recipe.id) }, onHeart = { vm.toggleFavorite(recipe) })
        }
    }
}
