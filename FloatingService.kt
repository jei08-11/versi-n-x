package com.jei.estirarx

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Color
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import rikka.shizuku.Shizuku

class FloatingService : Service() {
    private lateinit var wm: WindowManager
    private var panel: LinearLayout? = null
    private var params: WindowManager.LayoutParams? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this) || !hasPermission()) { stopSelf(); return }
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val bubble = Button(this).apply {
            text = "JEI"; textSize = 12f; setTextColor(Color.WHITE); setBackgroundColor(Color.rgb(20,100,145))
            setOnClickListener { showPanel() }
        }
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val p = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT)
        p.gravity = Gravity.TOP or Gravity.END; p.x = 12; p.y = 220
        params = p; wm.addView(bubble, p)
        bubble.setOnLongClickListener { stopSelf(); true }
    }

    private fun hasPermission() = try { Shizuku.pingBinder() && Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED } catch (_: Exception) { false }

    private fun showPanel() {
        panel?.let { wm.removeView(it); panel = null; return }
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12,12,12,12); setBackgroundColor(Color.rgb(15,20,30)) }
        fun action(text: String, command: String) {
            val b = Button(this).apply { this.text = text; setOnClickListener { applyCommand(command); wm.removeView(box); panel = null } }
            box.addView(b)
        }
        action("720 × 1280", "wm size 720x1280")
        action("720 × 1440", "wm size 720x1440")
        action("RESTAURAR ORIGINAL", "wm size reset")
        val close = Button(this).apply { text = "CERRAR"; setOnClickListener { wm.removeView(box); panel = null } }
        box.addView(close)
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val p = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT)
        p.gravity = Gravity.TOP or Gravity.END; p.x = 12; p.y = 280
        wm.addView(box, p); panel = box
    }

    private fun applyCommand(command: String) {
        if (!hasPermission()) { Toast.makeText(this, "Shizuku no está autorizado", Toast.LENGTH_LONG).show(); return }
        try {
            @Suppress("DEPRECATION")
            val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
            Thread {
                val output = process.inputStream.bufferedReader().readText()
                val error = process.errorStream.bufferedReader().readText()
                val code = process.waitFor()
                android.os.Handler(mainLooper).post {
                    val msg = if (code == 0) "Comando enviado: $command" else "No se pudo aplicar: ${error.ifBlank { output }}"
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                }
            }.start()
        } catch (e: Exception) { Toast.makeText(this, "Error Shizuku: ${e.message}", Toast.LENGTH_LONG).show() }
    }

    override fun onDestroy() {
        try { panel?.let { wm.removeView(it) } } catch (_: Exception) {}
        super.onDestroy()
    }
}
