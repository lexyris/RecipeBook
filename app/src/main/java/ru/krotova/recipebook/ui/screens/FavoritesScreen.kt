package ru.krotova.recipebook.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.krotova.recipebook.ui.RecipeViewModel
import ru.krotova.recipebook.ui.components.EmptyHint
import ru.krotova.recipebook.ui.components.RecipeListCard

@Composable
fun FavoritesScreen(vm: RecipeViewModel, onRecipe: (Long) -> Unit) {
    val recipes by vm.recipes.collectAsState()
    val liked = recipes.filter { it.isFavorite }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Text("Избранное", style = MaterialTheme.typography.displayLarge) }
        if (liked.isEmpty()) {
            item { EmptyHint("Нажмите сердечко на рецепте — и он появится здесь", Modifier.height(240.dp)) }
        }
        items(liked, key = { it.id }) { recipe ->
            RecipeListCard(recipe, onClick = { onRecipe(recipe.id) }, onHeart = { vm.toggleFavorite(recipe) })
        }
    }
}
