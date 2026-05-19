package com.university.coursemanager

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import com.university.coursemanager.databinding.ActivityCourseFormBinding

class EditCourseActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCourseFormBinding
    private lateinit var course: Course
    private val dbRef = FirebaseDatabase.getInstance().getReference("courses/student_demo")
    private val credits = listOf("1", "2", "3", "4")
    private val semesters = listOf("Spring 2025", "Summer 2025", "Fall 2025")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.title = "Edit Course"
        course = intent.getSerializableExtra("course") as Course
        binding.spinnerCredits.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, credits)
        binding.spinnerSemester.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, semesters)
        fillForm()
        binding.btnSave.text = "Update Course"
        binding.btnSave.setOnClickListener { updateCourse() }
        binding.btnCancel.setOnClickListener { finish() }
        binding.btnDelete.setOnClickListener { confirmDelete() }
    }

    private fun fillForm() {
        binding.editName.setText(course.name); binding.editCode.setText(course.code); binding.editInstructor.setText(course.instructor)
        binding.editSchedule.setText(course.schedule); binding.editRoom.setText(course.room)
        binding.spinnerCredits.setSelection(credits.indexOf(course.credits.toString()).coerceAtLeast(0))
        binding.spinnerSemester.setSelection(semesters.indexOf(course.semester).coerceAtLeast(0))
    }

    private fun updateCourse() {
        val updated = readCourse() ?: return
        updated.id = course.id
        binding.progressBar.visibility = View.VISIBLE
        dbRef.child(course.id).setValue(updated).addOnCompleteListener { task ->
            binding.progressBar.visibility = View.GONE
            if (task.isSuccessful) { Toast.makeText(this, "Course updated successfully", Toast.LENGTH_SHORT).show(); finish() }
            else Toast.makeText(this, task.exception?.message ?: "Update failed", Toast.LENGTH_LONG).show()
        }
    }

    private fun readCourse(): Course? {
        val name = binding.editName.text.toString().trim()
        val code = binding.editCode.text.toString().trim()
        val instructor = binding.editInstructor.text.toString().trim()
        if (name.isEmpty() || code.isEmpty() || instructor.isEmpty()) { Toast.makeText(this, "Name, code, and instructor are required", Toast.LENGTH_SHORT).show(); return null }
        return Course(name = name, code = code, instructor = instructor, credits = binding.spinnerCredits.selectedItem.toString().toInt(), schedule = binding.editSchedule.text.toString().trim(), room = binding.editRoom.text.toString().trim(), semester = binding.spinnerSemester.selectedItem.toString())
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this).setTitle("Delete Course").setMessage("Delete ${course.name}?")
            .setPositiveButton("Delete") { _, _ -> dbRef.child(course.id).removeValue().addOnSuccessListener { finish() } }
            .setNegativeButton("Cancel", null).show()
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
