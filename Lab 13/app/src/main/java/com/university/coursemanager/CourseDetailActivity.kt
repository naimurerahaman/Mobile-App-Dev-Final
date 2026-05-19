package com.university.coursemanager

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.university.coursemanager.databinding.ActivityCourseDetailBinding

class CourseDetailActivity : AppCompatActivity() {
    private lateinit var course: Course

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityCourseDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        course = intent.getSerializableExtra("course") as Course
        binding.textTitle.text = course.name
        binding.textCode.text = course.code
        binding.textDetails.text = "Instructor: ${course.instructor}\nCredits: ${course.credits}\nSchedule: ${course.schedule}\nRoom: ${course.room}\nSemester: ${course.semester}"
        binding.fabEdit.setOnClickListener { startActivity(Intent(this, EditCourseActivity::class.java).putExtra("course", course)) }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
