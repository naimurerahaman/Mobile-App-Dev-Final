package com.university.usersettings

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.university.usersettings.PreferenceKeys.*
import com.university.usersettings.databinding.ActivitySettingsViewerBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsViewerActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsViewerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.btnEdit.setOnClickListener { startActivity(Intent(this, MainActivity::class.java)); finish() }
        showSavedSettings()
    }

    private fun showSavedSettings() {
        val prefs = getSharedPreferences(APP_SETTINGS, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY_LAST_SAVED)) {
            binding.emptyText.visibility = View.VISIBLE
            return
        }
        binding.emptyText.visibility = View.GONE
        addRow("Theme", prefs.getString(KEY_THEME, "light") ?: "light")
        addRow("Notifications", if (prefs.getBoolean(KEY_NOTIFICATIONS, true)) "Enabled" else "Disabled")
        addRow("Language", prefs.getString(KEY_LANGUAGE, "English") ?: "English")
        addRow("Font Size", "${prefs.getInt(KEY_FONT_SIZE, 16)}sp")
        val date = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(prefs.getLong(KEY_LAST_SAVED, 0)))
        addRow("Last Saved", date)
    }

    private fun addRow(label: String, value: String) {
        val card = CardView(this).apply { radius = 12f; useCompatPadding = true }
        val row = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 18, 24, 18) }
        row.addView(TextView(this).apply { text = label; typeface = Typeface.DEFAULT_BOLD; textSize = 15f })
        row.addView(TextView(this).apply { text = value; textSize = 18f })
        card.addView(row)
        binding.rowsContainer.addView(card)
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
