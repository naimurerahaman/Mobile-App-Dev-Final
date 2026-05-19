package com.university.newsapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.university.newsapp.databinding.ActivityUserProfileBinding
import com.university.newsapp.model.Post
import com.university.newsapp.repository.PostRepository
import kotlinx.coroutines.launch

class UserProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUserProfileBinding
    private val repo = PostRepository()
    private val postAdapter = PostAdapter { openPost(it) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.recyclerPosts.layoutManager = LinearLayoutManager(this)
        binding.recyclerPosts.adapter = postAdapter
        loadUser(intent.getIntExtra("userId", 1))
    }

    private fun loadUser(userId: Int) = lifecycleScope.launch {
        binding.progressBar.visibility = View.VISIBLE
        val user = repo.getUser(userId)
        binding.progressBar.visibility = View.GONE
        binding.textAvatar.text = user.name.split(" ").take(2).joinToString("") { it.first().uppercase() }
        binding.textName.text = user.name
        binding.textUsername.text = "@${user.username}"
        binding.textContact.text = "${user.email}\n${user.phone}\n${user.website}\n${user.company.name}\n${user.company.catchPhrase}"
        postAdapter.submitList(repo.getPostsByUser(userId))
    }

    private fun openPost(post: Post) = startActivity(Intent(this, PostDetailActivity::class.java).putExtra("postId", post.id))
    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
