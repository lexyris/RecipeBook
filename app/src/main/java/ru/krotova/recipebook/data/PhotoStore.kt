package ru.krotova.recipebook.data

import android.content.Context
import android.net.Uri
import java.io.File

fun copyPickedPhoto(context: Context, uri: Uri): String {
    val dir = File(context.filesDir, "photos").apply { mkdirs() }
    val file = File(dir, "p${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(uri)?.use { input ->
        file.outputStream().use { input.copyTo(it) }
    }
    return file.absolutePath
}
