package br.com.limpagrupos

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences(ReminderScheduler.PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(ReminderScheduler.KEY_ENABLED, false)) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "conversation_reminders"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(channelId, "Lembretes", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }

        val openWhatsApp = context.packageManager.getLaunchIntentForPackage("com.whatsapp")
        val openPending = openWhatsApp?.let {
            PendingIntent.getActivity(
                context, 2, it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            android.app.Notification.Builder(context, channelId)
        } else {
            @Suppress("DEPRECATION")
            android.app.Notification.Builder(context)
        }
        builder.setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentTitle("Hora de limpar uma conversa?")
            .setContentText("Abra o WhatsApp e use o menu da conversa para limpar.")
            .setAutoCancel(true)
        if (openPending != null) {
            builder.setContentIntent(openPending)
            builder.addAction(android.R.drawable.ic_menu_view, "Abrir WhatsApp", openPending)
        }
        manager.notify(1001, builder.build())
        ReminderScheduler.schedule(context)
    }
}
