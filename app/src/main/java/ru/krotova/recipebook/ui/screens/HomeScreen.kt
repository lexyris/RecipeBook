package ru.krotova.recipebook.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.krotova.recipebook.ui.RecipeViewModel
import ru.krotova.recipebook.ui.components.HeartDot
import ru.krotova.recipebook.ui.components.RecipeListCard
import ru.krotova.recipebook.ui.components.RecipePhoto
import ru.krotova.recipebook.ui.components.SearchBar
import ru.krotova.recipebook.ui.theme.Terracotta
import java.util.Calendar

@Composable
fun HomeScreen(
    vm: RecipeViewModel,
    onSearch: () -> Unit,
    onRecipe: (Long) -> Unit,
    onRandom: () -> Unit
) {
    val recipes by vm.recipes.collectAsState()
    val popular = recipes.filter { it.isPopular }.ifEmpty { recipes }
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val hello = when {
        hour < 12 -> "Доброе утро"
        hour < 18 -> "Добрый день"
        else -> "Добрый вечер"
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(hello, style = MaterialTheme.typography.bodyMedium)
            Text("RecipeBook", style = MaterialTheme.typography.displayLarge)
            Spacer(Modifier.height(12.dp))
            SearchBar(text = "", onClick = onSearch)
            TextButton(onClick = onRandom) {
                Text("Что приготовить?", color = Terracotta)
            }
            Text("Популярные рецепты", style = MaterialTheme.typography.titleLarge)
        }
        popular.firstOrNull()?.let { featured ->
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { onRecipe(featured.id) }
                ) {
                    RecipePhoto(featured.photo, Modifier.fillMaxSize())
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC2C211C)))
                            )
                    )
                    Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                        Text(featured.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, null, tint = Color.White)
                            Text("  ${featured.timeMinutes} мин", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clickable { vm.toggleFavorite(featured) }
                    ) { HeartDot(featured.isFavorite) }
                }
            }
        }
        items(popular.drop(1), key = { it.id }) { recipe ->
            RecipeListCard(recipe, onClick = { onRecipe(recipe.id) }, onHeart = { vm.toggleFavorite(recipe) })
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}
