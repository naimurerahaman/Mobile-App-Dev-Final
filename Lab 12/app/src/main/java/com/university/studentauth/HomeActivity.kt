package com.university.studentauth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.university.studentauth.databinding.ActivityHomeBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        showUserInfo()
        binding.btnLogout.setOnClickListener { logout() }
        binding.btnUpdatePassword.setOnClickListener { updatePassword() }
        binding.btnDeleteAccount.setOnClickListener { confirmDelete() }
    }

    private fun showUserInfo() {
        val user = auth.currentUser ?: return logout()
        val email = user.email ?: "No email"
        binding.textAvatar.text = email.first().uppercase()
        binding.textEmail.text = email
        binding.textUid.text = "UID: ${user.uid.take(8)}"
        val created = user.metadata?.creationTimestamp ?: 0L
        binding.textCreated.text = "Created: ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(created))}"
    }

    private fun updatePassword() {
        val password = binding.editNewPassword.text.toString()
        val confirm = binding.editConfirmPassword.text.toString()
        if (password.length < 8) { binding.editNewPassword.error = "At least 8 characters"; return }
        if (password != confirm) { binding.editConfirmPassword.error = "Passwords do not match"; return }
        auth.currentUser?.updatePassword(password)?.addOnCompleteListener { task ->
            Snackbar.make(binding.root, if (task.isSuccessful) "Password updated" else task.exception?.message ?: "Update failed", Snackbar.LENGTH_LONG).show()
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("Delete Account")
            .setMessage("Are you sure? This cannot be undone.")
            .setPositiveButton("Delete") { _, _ -> auth.currentUser?.delete()?.addOnCompleteListener { logout() } }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun logout() {
        auth.signOut()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
