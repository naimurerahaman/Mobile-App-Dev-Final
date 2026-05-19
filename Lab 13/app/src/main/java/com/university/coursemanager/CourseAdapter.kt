package com.university.coursemanager

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.university.coursemanager.databinding.ItemCourseBinding

class CourseAdapter(
    private val onItemClick: (Course) -> Unit,
    private val onEditClick: (Course) -> Unit,
    private val onDeleteClick: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.CourseViewHolder>() {
    private val courses = mutableListOf<Course>()

    fun submitList(newCourses: List<Course>) {
        courses.clear()
        courses.addAll(newCourses)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val binding = ItemCourseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CourseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) = holder.bind(courses[position])
    override fun getItemCount(): Int = courses.size

    inner class CourseViewHolder(private val binding: ItemCourseBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(course: Course) {
            binding.textName.text = course.name
            binding.textCode.text = course.code
            binding.textInstructor.text = "Instructor: ${course.instructor}"
            binding.textMeta.text = "${course.credits} credits • ${course.schedule}"
            binding.root.setOnClickListener { onItemClick(course) }
            binding.btnEdit.setOnClickListener { onEditClick(course) }
            binding.btnDelete.setOnClickListener { onDeleteClick(course) }
        }
    }
}
