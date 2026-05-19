package com.university.usersettings

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.university.usersettings.PreferenceKeys.*
import com.university.usersettings.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val languages = listOf("English", "Bangla", "Arabic", "French")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        binding.spinnerLanguage.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, languages)
        binding.seekFont.max = 12
        binding.seekFont.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) = updateFontLabel(progress + 12)
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.btnSave.setOnClickListener { saveSettings() }
        binding.btnReset.setOnClickListener { resetPreferences() }
        binding.btnView.setOnClickListener { startActivity(Intent(this, SettingsViewerActivity::class.java)) }
        binding.fabProfile.setOnClickListener { startActivity(Intent(this, ProfileActivity::class.java)) }
    }

    override fun onResume() {
        super.onResume()
        loadSavedSettings()
        loadProfileName()
    }

    private fun saveSettings() {
        val theme = when (binding.radioGroupTheme.checkedRadioButtonId) {
            binding.rbDark.id -> "dark"
            binding.rbSystem.id -> "system"
            else -> "light"
        }
        getSharedPreferences(APP_SETTINGS, Context.MODE_PRIVATE).edit()
            .putString(KEY_THEME, theme)
            .putBoolean(KEY_NOTIFICATIONS, binding.switchNotifications.isChecked)
            .putString(KEY_LANGUAGE, binding.spinnerLanguage.selectedItem.toString())
            .putInt(KEY_FONT_SIZE, binding.seekFont.progress + 12)
            .putLong(KEY_LAST_SAVED, System.currentTimeMillis())
            .apply()
        Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show()
    }

    private fun loadSavedSettings() {
        val prefs = getSharedPreferences(APP_SETTINGS, Context.MODE_PRIVATE)
        when (prefs.getString(KEY_THEME, "light")) {
            "dark" -> binding.rbDark.isChecked = true
            "system" -> binding.rbSystem.isChecked = true
            else -> binding.rbLight.isChecked = true
        }
        binding.switchNotifications.isChecked = prefs.getBoolean(KEY_NOTIFICATIONS, true)
        val language = prefs.getString(KEY_LANGUAGE, "English") ?: "English"
        binding.spinnerLanguage.setSelection(languages.indexOf(language).coerceAtLeast(0))
        val fontSize = prefs.getInt(KEY_FONT_SIZE, 16)
        binding.seekFont.progress = fontSize - 12
        updateFontLabel(fontSize)
    }

    private fun loadProfileName() {
        val name = getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE).getString(KEY_STUDENT_NAME, "") ?: ""
        binding.editStudentName.setText(name)
    }

    private fun resetPreferences() {
        getSharedPreferences(APP_SETTINGS, Context.MODE_PRIVATE).edit().clear().apply()
        binding.rbLight.isChecked = true
        binding.switchNotifications.isChecked = true
        binding.spinnerLanguage.setSelection(0)
        binding.seekFont.progress = 4
        updateFontLabel(16)
        Toast.makeText(this, "Settings reset to default", Toast.LENGTH_SHORT).show()
    }

    private fun updateFontLabel(size: Int) {
        binding.textFontSize.text = "Font Size: ${size}sp"
    }
}
