package ru.krotova.recipebook.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

/** Локальное уведомление, когда таймер дошёл до нуля. Это не push. */
object TimerNotifier {
    private const val CHANNEL_ID = "cook_timer"

    fun showDone(context: Context, recipeTitle: String) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Таймер готовки", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Готово")
            .setContentText("«$recipeTitle» — пора снимать с плиты.")
            .setAutoCancel(true)
            .build()
        manager.notify(1001, notification)
    }
}
