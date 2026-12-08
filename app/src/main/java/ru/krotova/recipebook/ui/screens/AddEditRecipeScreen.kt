package ru.krotova.recipebook.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ru.krotova.recipebook.data.Recipe
import ru.krotova.recipebook.data.RecipeValidator
import ru.krotova.recipebook.data.copyPickedPhoto
import ru.krotova.recipebook.ui.RecipeViewModel
import ru.krotova.recipebook.ui.components.RecipePhoto
import ru.krotova.recipebook.ui.theme.InkMuted
import ru.krotova.recipebook.ui.theme.PaperDeep
import ru.krotova.recipebook.ui.theme.Sage
import ru.krotova.recipebook.ui.theme.SageSoft
import ru.krotova.recipebook.ui.theme.Terracotta

@Composable
fun AddEditRecipeScreen(
    vm: RecipeViewModel,
    existing: Recipe?,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var ingredients by remember { mutableStateOf(existing?.ingredients ?: "") }
    var steps by remember { mutableStateOf(existing?.steps ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "dinner") }
    var difficulty by remember { mutableStateOf(existing?.difficulty ?: "easy") }
    var time by remember { mutableStateOf((existing?.timeMinutes ?: 30).toString()) }
    var servings by remember { mutableIntStateOf(existing?.servings ?: 2) }
    var photo by remember { mutableStateOf(existing?.photo ?: "photo_placeholder") }
    var error by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { photo = copyPickedPhoto(context, it) }
    }
    val hasPhoto = photo.isNotBlank() && photo != "photo_placeholder"

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") }
            Text(if (existing == null) "Новый рецепт" else "Редактирование", style = MaterialTheme.typography.titleLarge)
            IconButton({
                val minutes = time.toIntOrNull() ?: 0
                val errs = RecipeValidator.errors(title, ingredients, steps, minutes, servings)
                if (errs.isNotEmpty()) {
                    error = errs.first()
                } else {
                    error = null
                    vm.save(
                        (existing ?: Recipe(
                            title = "",
                            category = category,
                            difficulty = difficulty,
                            timeMinutes = minutes,
                            servings = servings,
                            rating = 0f,
                            ingredients = "",
                            steps = "",
                            photo = photo
                        )).copy(
                            title = title.trim(),
                            category = category,
                            difficulty = difficulty,
                            timeMinutes = minutes,
                            servings = servings,
                            ingredients = ingredients.trim(),
                            steps = steps.trim(),
                            photo = photo
                        ),
                        onSaved
                    )
                }
            }) { Icon(Icons.Default.Check, "Сохранить", tint = Terracotta) }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(PaperDeep)
                .clickable {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            contentAlignment = Alignment.Center
        ) {
            if (hasPhoto) {
                RecipePhoto(photo, Modifier.fillMaxSize())
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Image, null, tint = InkMuted, modifier = Modifier.padding(bottom = 8.dp))
                    Text("Выбрать фото", style = MaterialTheme.typography.titleMedium, color = Terracotta)
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(title, { title = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        Text("Категория", style = MaterialTheme.typography.titleMedium)
        ChipRow(
            listOf("breakfast" to "Завтрак", "lunch" to "Обед", "dinner" to "Ужин"),
            category
        ) { category = it }
        Spacer(Modifier.height(8.dp))
        Text("Сложность", style = MaterialTheme.typography.titleMedium)
        ChipRow(
            listOf("easy" to "Легко", "medium" to "Средне", "hard" to "Сложно"),
            difficulty
        ) { difficulty = it }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            time,
            { time = it.filter(Char::isDigit) },
            label = { Text("Время, мин") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            ingredients,
            { ingredients = it },
            label = { Text("Ингредиенты") },
            modifier = Modifier.fillMaxWidth().height(140.dp)
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            steps,
            { steps = it },
            label = { Text("Инструкция") },
            modifier = Modifier.fillMaxWidth().height(160.dp)
        )
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Terracotta)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ChipRow(items: List<Pair<String, String>>, selected: String, onSelect: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (key, label) ->
            FilterChip(
                selected = selected == key,
                onClick = { onSelect(key) },
                label = { Text(label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Sage,
                    selectedLabelColor = Color.White,
                    containerColor = SageSoft,
                    labelColor = Sage
                )
            )
        }
    }
}
