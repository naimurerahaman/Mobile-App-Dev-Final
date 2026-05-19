package com.university.coursemanager

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.university.coursemanager.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: CourseAdapter
    private val dbRef = FirebaseDatabase.getInstance().getReference("courses/student_demo")
    private val allCourses = mutableListOf<Course>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        adapter = CourseAdapter(
            onItemClick = { openDetail(it) },
            onEditClick = { openEdit(it) },
            onDeleteClick = { confirmDelete(it) }
        )
        binding.recyclerCourses.layoutManager = LinearLayoutManager(this)
        binding.recyclerCourses.adapter = adapter
        binding.fabAdd.setOnClickListener { startActivity(Intent(this, AddCourseActivity::class.java)) }
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = true
            override fun onQueryTextChange(newText: String?): Boolean { filterCourses(newText.orEmpty()); return true }
        })
        listenForCourses()
    }

    private fun listenForCourses() {
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                allCourses.clear()
                for (child in snapshot.children) child.getValue(Course::class.java)?.let { allCourses.add(it) }
                filterCourses(binding.searchView.query.toString())
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun filterCourses(query: String) {
        val filtered = if (query.isBlank()) allCourses else allCourses.filter {
            it.name.contains(query, true) || it.code.contains(query, true)
        }
        adapter.submitList(filtered)
        binding.emptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun openDetail(course: Course) = startActivity(Intent(this, CourseDetailActivity::class.java).putExtra("course", course))
    private fun openEdit(course: Course) = startActivity(Intent(this, EditCourseActivity::class.java).putExtra("course", course))
    private fun confirmDelete(course: Course) {
        AlertDialog.Builder(this).setTitle("Delete Course").setMessage("Delete ${course.name}?")
            .setPositiveButton("Delete") { _, _ -> dbRef.child(course.id).removeValue() }
            .setNegativeButton("Cancel", null).show()
    }
}
