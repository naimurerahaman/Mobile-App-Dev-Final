package com.university.studentauth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.university.studentauth.databinding.ActivityRegisterBinding

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnRegister.setOnClickListener { registerUser() }
        binding.textLogin.setOnClickListener { startActivity(Intent(this, LoginActivity::class.java)); finish() }
    }

    private fun registerUser() {
        val name = binding.editFullName.text.toString().trim()
        val email = binding.editEmail.text.toString().trim()
        val password = binding.editPassword.text.toString()
        val confirm = binding.editConfirmPassword.text.toString()
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) { showError("All fields are required"); return }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { binding.editEmail.error = "Invalid email"; return }
        if (password.length < 8) { binding.editPassword.error = "Password must be at least 8 characters"; return }
        if (password != confirm) { binding.editConfirmPassword.error = "Passwords do not match"; return }
        setLoading(true)
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            setLoading(false)
            if (task.isSuccessful) { startActivity(Intent(this, HomeActivity::class.java)); finish() }
            else showError(task.exception?.message ?: "Registration failed")
        }
    }

    private fun setLoading(show: Boolean) { binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE; binding.btnRegister.isEnabled = !show }
    private fun showError(message: String) = Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
}
