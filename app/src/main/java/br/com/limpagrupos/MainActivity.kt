package br.com.limpagrupos

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val hours = listOf(1, 3, 6, 12, 24)
    private lateinit var spinner: Spinner
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        requestNotificationPermission()
    }

    private fun buildScreen() {
        val padding = (24 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding * 2, padding, padding)
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = TextView(this).apply {
            text = "Lembretes do WhatsApp"
            textSize = 26f
        }
        val description = TextView(this).apply {
            text = "Escolha de quanto em quanto tempo quer receber um lembrete para limpar uma conversa."
            textSize = 16f
            setPadding(0, padding / 2, 0, padding)
        }
        val label = TextView(this).apply {
            text = "Repetir a cada:"
            textSize = 16f
        }
        spinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                hours.map { if (it == 1) "1 hora" else if (it == 24) "1 dia" else "$it horas" }
            )
            val saved = getSharedPreferences(ReminderScheduler.PREFS, MODE_PRIVATE)
                .getInt(ReminderScheduler.KEY_HOURS, 6)
            setSelection(hours.indexOf(saved).coerceAtLeast(0))
        }
        val enable = Button(this).apply {
            text = "Ativar lembretes"
            setOnClickListener { enableReminders() }
        }
        val disable = Button(this).apply {
            text = "Desativar lembretes"
            setOnClickListener {
                ReminderScheduler.cancel(this@MainActivity)
                status.text = "Lembretes desativados."
                Toast.makeText(this@MainActivity, "Lembretes desativados", Toast.LENGTH_SHORT).show()
            }
        }
        status = TextView(this).apply {
            textSize = 14f
            setPadding(0, padding / 2, 0, 0)
            val enabled = getSharedPreferences(ReminderScheduler.PREFS, MODE_PRIVATE)
                .getBoolean(ReminderScheduler.KEY_ENABLED, false)
            text = if (enabled) "Lembretes ativados." else "Lembretes desativados."
        }
        val note = TextView(this).apply {
            text = "O app só envia lembretes. Para apagar, abra o WhatsApp e use o menu da conversa > Limpar conversa."
            textSize = 14f
            setPadding(0, padding, 0, 0)
        }

        root.addView(title)
        root.addView(description)
        root.addView(label)
        root.addView(spinner)
        root.addView(enable)
        root.addView(disable)
        root.addView(status)
        root.addView(note)
        setContentView(root)
    }

    private fun enableReminders() {
        val interval = hours[spinner.selectedItemPosition]
        getSharedPreferences(ReminderScheduler.PREFS, MODE_PRIVATE).edit()
            .putInt(ReminderScheduler.KEY_HOURS, interval)
            .putBoolean(ReminderScheduler.KEY_ENABLED, true)
            .apply()
        ReminderScheduler.schedule(this)
        status.text = "Lembrete ativado a cada $interval hora(s)."
        Toast.makeText(this, "Lembretes ativados", Toast.LENGTH_SHORT).show()
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
    }
}
