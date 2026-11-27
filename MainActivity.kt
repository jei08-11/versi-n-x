package com.jei.estirarx

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private val requestCode = 501
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(24, 32, 24, 24)
            setBackgroundColor(Color.rgb(8, 11, 18))
        }
        fun label(text: String, size: Float, color: Int = Color.WHITE): TextView = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color); setPadding(0, 10, 0, 10)
        }
        root.addView(label("JEI ESTIRAR X", 28f, Color.rgb(53,215,255)))
        root.addView(label("Panel de juego · Shizuku obligatorio", 14f, Color.LTGRAY))
        status = label("Comprobando Shizuku…", 15f, Color.YELLOW)
        root.addView(status)
        val shizuku = Button(this).apply { text = "CONECTAR / DAR PERMISO SHIZUKU" }
        shizuku.setOnClickListener { requestShizuku() }; root.addView(shizuku)
        val addGame = Button(this).apply { text = "APP GAME · AGREGAR BLOOD STRIKE" }
        addGame.setOnClickListener { launchBloodStrike() }; root.addView(addGame)
        val overlay = Button(this).apply { text = "ACTIVAR BOTÓN FLOTANTE" }
        overlay.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else if (hasShizukuPermission()) {
                startService(Intent(this, FloatingService::class.java))
                Toast.makeText(this, "Botón flotante activado", Toast.LENGTH_SHORT).show()
            } else Toast.makeText(this, "Primero conecta Shizuku", Toast.LENGTH_LONG).show()
        }; root.addView(overlay)
        root.addView(label("Resoluciones de prueba", 18f, Color.rgb(53,215,255)))
        root.addView(label("720 × 1280  ·  720 × 1440  ·  Restaurar original", 14f, Color.LTGRAY))
        root.addView(label("AVISO: wm size cambia el tamaño lógico de TODO Android, no solo Blood Strike. El resultado depende del XOS y puede no ser compatible.", 13f, Color.LTGRAY))
        setContentView(root)
        updateStatus()
    }

    private fun hasShizukuPermission(): Boolean = try {
        Shizuku.pingBinder() && Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED
    } catch (_: Exception) { false }

    private fun requestShizuku() {
        try {
            if (!Shizuku.pingBinder()) {
                status.text = "Abre Shizuku e inicia el servicio primero"; return
            }
            if (Shizuku.isPreV11()) { status.text = "Actualiza Shizuku a v11 o superior"; return }
            if (Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                status.text = "Shizuku conectado y autorizado"; return
            }
            Shizuku.addRequestPermissionResultListener { code, result ->
                if (code == requestCode) runOnUiThread { updateStatus() }
            }
            Shizuku.requestPermission(requestCode)
        } catch (e: Exception) { status.text = "Shizuku: ${e.message}" }
    }

    private fun updateStatus() {
        status.text = if (hasShizukuPermission()) "● SHIZUKU CONECTADO · AUTORIZADO" else "○ Shizuku no conectado o sin permiso"
    }

    private fun launchBloodStrike() {
        val candidates = listOf("com.netease.newspike", "com.netease.bloodstrike")
        val launch = candidates.firstNotNullOfOrNull { packageManager.getLaunchIntentForPackage(it) }
        if (launch != null) startActivity(launch) else Toast.makeText(this, "Blood Strike no aparece instalado. Ábrelo desde su icono una vez.", Toast.LENGTH_LONG).show()
    }

    override fun onResume() { super.onResume(); if (::status.isInitialized) updateStatus() }
}
