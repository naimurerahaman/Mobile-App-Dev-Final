package com.university.usersettings

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.university.usersettings.PreferenceKeys.*
import com.university.usersettings.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private val departments = listOf("CSE", "EEE", "BBA", "English", "Law")
    private val years = listOf("1st Year", "2nd Year", "3rd Year", "4th Year")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.spinnerDepartment.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, departments)
        binding.spinnerYear.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, years)
        binding.btnSaveProfile.setOnClickListener { saveProfile() }
        loadProfile()
    }

    private fun loadProfile() {
        val prefs = getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE)
        val name = prefs.getString(KEY_STUDENT_NAME, "") ?: ""
        binding.textWelcome.text = if (name.isBlank()) "Welcome!" else "Welcome back, $name!"
        binding.editStudentId.setText(prefs.getString(KEY_STUDENT_ID, ""))
        binding.editFullName.setText(name)
        binding.editEmail.setText(prefs.getString(KEY_EMAIL, ""))
        binding.spinnerDepartment.setSelection(departments.indexOf(prefs.getString(KEY_DEPARTMENT, "CSE")).coerceAtLeast(0))
        binding.spinnerYear.setSelection(years.indexOf(prefs.getString(KEY_YEAR, "1st Year")).coerceAtLeast(0))
    }

    private fun saveProfile() {
        val id = binding.editStudentId.text.toString().trim()
        val name = binding.editFullName.text.toString().trim()
        val email = binding.editEmail.text.toString().trim()
        if (id.isEmpty() || name.isEmpty() || email.isEmpty()) { Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show(); return }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { binding.editEmail.error = "Enter a valid email"; return }
        getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_STUDENT_ID, id)
            .putString(KEY_STUDENT_NAME, name)
            .putString(KEY_DEPARTMENT, binding.spinnerDepartment.selectedItem.toString())
            .putString(KEY_YEAR, binding.spinnerYear.selectedItem.toString())
            .putString(KEY_EMAIL, email)
            .apply()
        Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show()
        loadProfile()
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
