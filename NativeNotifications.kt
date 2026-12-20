package br.com.simulacao.notificacoes

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object NativeNotifications {
    const val CHANNEL = "simulacoes"
    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(CHANNEL, "Notificações de simulação", NotificationManager.IMPORTANCE_HIGH).apply { description = "Avisos fictícios para testes" })
        }
    }
    fun show(context: Context, platform: String, amount: Double) {
        ensureChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)
        val n = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, CHANNEL) else Notification.Builder(context)
        n.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("SIMULAÇÃO • $platform")
            .setContentText("Aviso fictício: R$ ${"%.2f".format(java.util.Locale("pt", "BR"), amount)} — sem dinheiro real.")
            .setStyle(Notification.BigTextStyle().bigText("Demonstração de teste. Nenhuma venda, pagamento ou transferência foi realizada."))
            .setAutoCancel(true).setContentIntent(open)
        manager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), n.build())
    }
}
