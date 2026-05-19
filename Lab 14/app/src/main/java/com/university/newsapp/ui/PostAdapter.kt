package com.university.newsapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.university.newsapp.databinding.ItemPostBinding
import com.university.newsapp.model.Post

class PostAdapter(private val onClick: (Post) -> Unit) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {
    private val posts = mutableListOf<Post>()
    fun submitList(newPosts: List<Post>) { posts.clear(); posts.addAll(newPosts); notifyDataSetChanged() }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = PostViewHolder(ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: PostViewHolder, position: Int) = holder.bind(posts[position])
    override fun getItemCount() = posts.size
    inner class PostViewHolder(private val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: Post) { binding.textTitle.text = post.title; binding.textBody.text = post.body; binding.textUser.text = "User ${post.userId}"; binding.textPostId.text = "#${post.id}"; binding.root.setOnClickListener { onClick(post) } }
    }
}
