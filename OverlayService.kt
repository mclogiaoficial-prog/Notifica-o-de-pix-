package br.com.simulacao.notificacoes

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView

class OverlayService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var interval = 0L
    private var platform = "Cakto (simulação)"
    private var amount = 49.90
    private var bubble: TextView? = null
    private var windowManager: WindowManager? = null
    private val repeat = object : Runnable {
        override fun run() {
            if (interval > 0) {
                NativeNotifications.show(this@OverlayService, platform, amount)
                handler.postDelayed(this, interval)
            }
        }
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        platform = intent?.getStringExtra("platform") ?: platform
        amount = intent?.getDoubleExtra("amount", amount) ?: amount
        val seconds = intent?.getIntExtra("seconds", 0) ?: 0
        interval = if (seconds > 0) seconds * 1000L else 0L
        NativeNotifications.ensureChannel(this)
        val open = PendingIntent.getActivity(this, 1, Intent(this, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, NativeNotifications.CHANNEL) else Notification.Builder(this)
        startForeground(7001, builder.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Simulação ativada").setContentText("Controle flutuante de demonstração em execução.").setContentIntent(open).build())
        showBubble()
        handler.removeCallbacks(repeat)
        if (interval > 0) { NativeNotifications.show(this, platform, amount); handler.postDelayed(repeat, interval) }
        return START_STICKY
    }
    private fun showBubble() {
        if (!Settings.canDrawOverlays(this) || bubble != null) return
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val view = TextView(this).apply {
            text = "N"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            alpha = 0.48f
            background = GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.rgb(20, 150, 90)); setStroke(1, Color.WHITE) }
            setOnClickListener { NativeNotifications.show(this@OverlayService, platform, amount) }
        }
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(48, 48, type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.END; x = 12; y = 180 }
        try { windowManager?.addView(view, params); bubble = view } catch (_: Exception) { }
    }
    override fun onDestroy() {
        handler.removeCallbacks(repeat)
        try { if (bubble != null) windowManager?.removeView(bubble) } catch (_: Exception) { }
        bubble = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
