package ru.krotova.recipebook.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import ru.krotova.recipebook.data.TimerNotifier
import ru.krotova.recipebook.data.categoryLabel
import ru.krotova.recipebook.data.difficultyLabel
import ru.krotova.recipebook.data.scaleIngredients
import ru.krotova.recipebook.ui.RecipeViewModel
import ru.krotova.recipebook.ui.components.EmptyHint
import ru.krotova.recipebook.ui.components.RecipePhoto
import ru.krotova.recipebook.ui.theme.CardIvory
import ru.krotova.recipebook.ui.theme.Gold
import ru.krotova.recipebook.ui.theme.Sage
import ru.krotova.recipebook.ui.theme.Terracotta

@Composable
fun RecipeDetailScreen(vm: RecipeViewModel, id: Long, onBack: () -> Unit, onEdit: (Long) -> Unit) {
    val recipes by vm.recipes.collectAsState()
    val recipe = recipes.find { it.id == id }
    if (recipe == null) {
        EmptyHint("Рецепт не найден")
        return
    }
    val context = LocalContext.current
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var portions by remember(recipe.id) { mutableIntStateOf(recipe.servings) }
    var seconds by remember(recipe.id) { mutableIntStateOf(recipe.timeMinutes * 60) }
    var running by remember(recipe.id) { mutableStateOf(false) }
    var askDelete by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running && seconds > 0) {
            delay(1000)
            seconds--
        }
        if (running && seconds == 0) {
            running = false
            Toast.makeText(context, "Готово! Пора снимать с плиты.", Toast.LENGTH_SHORT).show()
            TimerNotifier.showDone(context, recipe.title)
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Box {
            RecipePhoto(recipe.photo, Modifier.fillMaxWidth().height(240.dp))
            IconButton(onBack, Modifier.padding(8.dp)) {
                Surface(shape = RoundedCornerShape(20.dp), color = CardIvory) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад", modifier = Modifier.padding(8.dp))
                }
            }
        }
        Column(Modifier.padding(20.dp)) {
            Text(recipe.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text(
                "${categoryLabel(recipe.category)} · ${difficultyLabel(recipe.difficulty)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.Schedule, null, tint = Sage)
                Text("${recipe.timeMinutes} мин")
                Spacer(Modifier.padding(8.dp))
                repeat(5) { i ->
                    Icon(
                        Icons.Default.Star,
                        null,
                        tint = if (i < recipe.rating) Gold else Sage.copy(alpha = 0.35f),
                        modifier = Modifier.padding(0.dp)
                    )
                }
                Text(String.format("%.1f", recipe.rating), style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                IconButton({ vm.toggleFavorite(recipe) }) {
                    Icon(
                        if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        "Избранное",
                        tint = Terracotta
                    )
                }
                IconButton({
                    val text = "${recipe.title}\n\n${recipe.ingredients}\n\n${recipe.steps}"
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }, "Поделиться"))
                }) { Icon(Icons.Default.Share, "Поделиться", tint = Sage) }
                IconButton({ onEdit(recipe.id) }) { Icon(Icons.Default.Edit, "Изменить", tint = Sage) }
                IconButton({ askDelete = true }) { Icon(Icons.Default.Delete, "Удалить", tint = Terracotta) }
            }

            Text("Порции", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton({ if (portions > 1) portions-- }) { Icon(Icons.Default.Remove, "Меньше") }
                Text("$portions", style = MaterialTheme.typography.titleLarge)
                IconButton({ portions++ }) { Icon(Icons.Default.Add, "Больше") }
            }

            Spacer(Modifier.height(8.dp))
            Surface(shape = RoundedCornerShape(20.dp), color = CardIvory, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Таймер готовки", style = MaterialTheme.typography.titleMedium)
                        Text("%02d:%02d".format(seconds / 60, seconds % 60), style = MaterialTheme.typography.headlineMedium)
                    }
                    Row {
                        IconButton({
                            if (!running && Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            running = !running
                        }) {
                            Icon(if (running) Icons.Outlined.Pause else Icons.Default.PlayArrow, "Старт")
                        }
                        IconButton({
                            running = false
                            seconds = recipe.timeMinutes * 60
                        }) { Icon(Icons.Default.Refresh, "Сброс") }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("Ингредиенты", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(scaleIngredients(recipe.ingredients, recipe.servings, portions), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(20.dp))
            Text("Инструкция", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            recipe.steps.lines().filter { it.isNotBlank() }.forEachIndexed { i, line ->
                Text("${i + 1}. $line", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 8.dp))
            }
        }
    }

    if (askDelete) {
        AlertDialog(
            onDismissRequest = { askDelete = false },
            title = { Text("Удалить рецепт?") },
            text = { Text("«${recipe.title}» исчезнет из книги.") },
            confirmButton = {
                TextButton({
                    vm.delete(recipe)
                    askDelete = false
                    onBack()
                }) { Text("Удалить", color = Terracotta) }
            },
            dismissButton = { TextButton({ askDelete = false }) { Text("Отмена") } }
        )
    }
}
