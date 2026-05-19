package com.university.newsapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.university.newsapp.databinding.ItemCommentBinding
import com.university.newsapp.model.Comment

class CommentAdapter : RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {
    private val comments = mutableListOf<Comment>()
    fun submitList(newComments: List<Comment>) { comments.clear(); comments.addAll(newComments); notifyDataSetChanged() }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = CommentViewHolder(ItemCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) = holder.bind(comments[position])
    override fun getItemCount() = comments.size
    class CommentViewHolder(private val binding: ItemCommentBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(comment: Comment) { binding.textName.text = comment.name; binding.textEmail.text = comment.email; binding.textBody.text = comment.body }
    }
}
