package com.university.studentauth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.university.studentauth.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnLogin.setOnClickListener { login() }
        binding.textForgot.setOnClickListener { startActivity(Intent(this, ForgotPasswordActivity::class.java)) }
        binding.textRegister.setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }
    }

    private fun login() {
        val email = binding.editEmail.text.toString().trim()
        val password = binding.editPassword.text.toString()
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { binding.editEmail.error = "Valid email required"; return }
        if (password.isEmpty()) { binding.editPassword.error = "Password required"; return }
        setLoading(true)
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { task ->
            setLoading(false)
            if (task.isSuccessful) { startActivity(Intent(this, HomeActivity::class.java)); finish() }
            else Snackbar.make(binding.root, task.exception?.message ?: "Login failed", Snackbar.LENGTH_LONG).show()
        }
    }

    private fun setLoading(show: Boolean) { binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE; binding.btnLogin.isEnabled = !show }
}
