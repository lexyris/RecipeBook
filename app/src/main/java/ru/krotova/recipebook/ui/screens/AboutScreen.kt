package ru.krotova.recipebook.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.krotova.recipebook.R
import ru.krotova.recipebook.ui.theme.Ink
import ru.krotova.recipebook.ui.theme.InkMuted
import ru.krotova.recipebook.ui.theme.Terracotta

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") }
        Text("RecipeBook", style = MaterialTheme.typography.displayLarge, color = Terracotta)
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.about_lead), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.about_body), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(28.dp))
        Text(stringResource(R.string.about_author), style = MaterialTheme.typography.bodyLarge, color = Ink)
        Spacer(Modifier.height(24.dp))
        Text("Версия 1.0", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
    }
}
