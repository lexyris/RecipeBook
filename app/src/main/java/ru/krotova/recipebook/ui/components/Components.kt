package ru.krotova.recipebook.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.krotova.recipebook.R
import ru.krotova.recipebook.data.Recipe
import ru.krotova.recipebook.ui.theme.CardIvory
import ru.krotova.recipebook.ui.theme.InkMuted
import ru.krotova.recipebook.ui.theme.PaperDeep
import ru.krotova.recipebook.ui.theme.Sage
import ru.krotova.recipebook.ui.theme.SageSoft
import ru.krotova.recipebook.ui.theme.Terracotta
import java.io.File

@Composable
fun RecipePhoto(photo: String, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop) {
    val context = LocalContext.current
    val resId = remember(photo) {
        context.resources.getIdentifier(photo, "drawable", context.packageName)
    }
    when {
        resId != 0 -> Image(painterResource(resId), null, modifier, contentScale = contentScale)
        File(photo).exists() -> {
            val bmp = remember(photo) { BitmapFactory.decodeFile(photo) }
            if (bmp != null) Image(bmp.asImageBitmap(), null, modifier, contentScale = contentScale)
            else Image(painterResource(R.drawable.photo_placeholder), null, modifier, contentScale = contentScale)
        }
        else -> Image(painterResource(R.drawable.photo_placeholder), null, modifier, contentScale = contentScale)
    }
}

@Composable
fun SearchBar(text: String, onClick: (() -> Unit)? = null, onChange: ((String) -> Unit)? = null, placeholder: String = "Поиск рецепта…") {
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PaperDeep)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, null, tint = InkMuted)
        Spacer(Modifier.width(10.dp))
        if (onChange != null) {
            BasicTextField(
                value = text,
                onValueChange = onChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (text.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyMedium)
                    inner()
                }
            )
        } else {
            Text(placeholder, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun RecipeListCard(recipe: Recipe, onClick: () -> Unit, onHeart: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = CardIvory,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            RecipePhoto(recipe.photo, Modifier.size(86.dp).clip(RoundedCornerShape(16.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(recipe.title, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, null, Modifier.size(16.dp), tint = Sage)
                    Spacer(Modifier.width(4.dp))
                    Text("${recipe.timeMinutes} мин", style = MaterialTheme.typography.bodyMedium)
                }
            }
            IconButton(onHeart) {
                Icon(
                    if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    "Избранное",
                    tint = Terracotta
                )
            }
        }
    }
}

@Composable
fun CategoryChips(selected: String, onSelect: (String) -> Unit) {
    val items = listOf("all" to "Все", "breakfast" to "Завтрак", "lunch" to "Обед", "dinner" to "Ужин")
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (key, label) ->
            val on = selected == key
            FilterChip(
                selected = on,
                onClick = { onSelect(key) },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Sage,
                    selectedLabelColor = androidx.compose.ui.graphics.Color.White,
                    containerColor = SageSoft,
                    labelColor = Sage
                )
            )
        }
    }
}

@Composable
fun SortChips(selected: String, onSelect: (String) -> Unit) {
    val items = listOf("title" to "По названию", "time" to "По времени")
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { (key, label) ->
            val on = selected == key
            FilterChip(
                selected = on,
                onClick = { onSelect(key) },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Sage,
                    selectedLabelColor = androidx.compose.ui.graphics.Color.White,
                    containerColor = SageSoft,
                    labelColor = Sage
                )
            )
        }
    }
}

@Composable
fun EmptyHint(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.bodyLarge, color = InkMuted)
    }
}

@Composable
fun HeartDot(on: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(CardIvory.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            if (on) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            null,
            tint = Terracotta,
            modifier = Modifier.size(18.dp)
        )
    }
}
