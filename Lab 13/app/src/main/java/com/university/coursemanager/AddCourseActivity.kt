package com.university.coursemanager

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import com.university.coursemanager.databinding.ActivityCourseFormBinding

class AddCourseActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCourseFormBinding
    private val dbRef = FirebaseDatabase.getInstance().getReference("courses/student_demo")
    private val credits = listOf("1", "2", "3", "4")
    private val semesters = listOf("Spring 2025", "Summer 2025", "Fall 2025")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.title = "Add Course"
        binding.spinnerCredits.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, credits)
        binding.spinnerSemester.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, semesters)
        binding.btnSave.text = "Save Course"
        binding.btnDelete.visibility = View.GONE
        binding.btnSave.setOnClickListener { saveCourse() }
        binding.btnCancel.setOnClickListener { finish() }
    }

    private fun saveCourse() {
        val course = readCourse() ?: return
        val id = dbRef.push().key ?: return
        course.id = id
        binding.progressBar.visibility = View.VISIBLE
        dbRef.child(id).setValue(course).addOnCompleteListener { task ->
            binding.progressBar.visibility = View.GONE
            if (task.isSuccessful) { Toast.makeText(this, "Course saved", Toast.LENGTH_SHORT).show(); finish() }
            else Toast.makeText(this, task.exception?.message ?: "Save failed", Toast.LENGTH_LONG).show()
        }
    }

    private fun readCourse(): Course? {
        val name = binding.editName.text.toString().trim()
        val code = binding.editCode.text.toString().trim()
        val instructor = binding.editInstructor.text.toString().trim()
        if (name.isEmpty() || code.isEmpty() || instructor.isEmpty()) { Toast.makeText(this, "Name, code, and instructor are required", Toast.LENGTH_SHORT).show(); return null }
        return Course(name = name, code = code, instructor = instructor, credits = binding.spinnerCredits.selectedItem.toString().toInt(), schedule = binding.editSchedule.text.toString().trim(), room = binding.editRoom.text.toString().trim(), semester = binding.spinnerSemester.selectedItem.toString())
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
