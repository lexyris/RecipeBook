package ru.krotova.recipebook.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ru.krotova.recipebook.data.copyPickedPhoto
import ru.krotova.recipebook.ui.RecipeViewModel
import ru.krotova.recipebook.ui.components.RecipePhoto
import ru.krotova.recipebook.ui.theme.SageSoft
import ru.krotova.recipebook.ui.theme.Terracotta

@Composable
fun ProfileScreen(vm: RecipeViewModel, onAbout: () -> Unit) {
    val recipes by vm.recipes.collectAsState()
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { vm.updateCookPhoto(copyPickedPhoto(context, it)) }
    }

    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Профиль", style = MaterialTheme.typography.displayLarge, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(SageSoft)
                .clickable {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            contentAlignment = Alignment.Center
        ) {
            if (vm.cookPhoto.isNotBlank()) {
                RecipePhoto(vm.cookPhoto, Modifier.fillMaxSize(), ContentScale.Crop)
            } else {
                Icon(Icons.Outlined.Person, "Фото профиля", tint = Terracotta, modifier = Modifier.size(48.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Выбрать фото", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = vm.cookName,
            onValueChange = vm::updateCookName,
            label = { Text("Имя") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Рецептов: ${recipes.size}   ·   В избранном: ${recipes.count { it.isFavorite }}",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onAbout,
            colors = ButtonDefaults.buttonColors(containerColor = Terracotta, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) { Text("О приложении") }
        Spacer(Modifier.height(12.dp))
        Text("Настройки появятся позже", style = MaterialTheme.typography.bodyMedium)
    }
}
