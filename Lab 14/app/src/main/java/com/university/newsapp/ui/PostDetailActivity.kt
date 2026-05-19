package com.university.newsapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.university.newsapp.databinding.ActivityPostDetailBinding
import com.university.newsapp.model.User
import com.university.newsapp.repository.PostRepository
import kotlinx.coroutines.launch

class PostDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPostDetailBinding
    private val repo = PostRepository()
    private val commentAdapter = CommentAdapter()
    private var author: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPostDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.recyclerComments.layoutManager = LinearLayoutManager(this)
        binding.recyclerComments.adapter = commentAdapter
        val postId = intent.getIntExtra("postId", 1)
        loadPost(postId)
    }

    private fun loadPost(postId: Int) = lifecycleScope.launch {
        binding.progressPost.visibility = View.VISIBLE
        val post = repo.getPost(postId)
        binding.progressPost.visibility = View.GONE
        binding.textTitle.text = post.title
        binding.textBody.text = post.body
        binding.progressAuthor.visibility = View.VISIBLE
        author = repo.getUser(post.userId)
        binding.progressAuthor.visibility = View.GONE
        binding.textAuthor.text = "${author!!.name}\n${author!!.email}\n${author!!.company.name}"
        binding.cardAuthor.setOnClickListener { startActivity(Intent(this@PostDetailActivity, UserProfileActivity::class.java).putExtra("userId", author!!.id)) }
        binding.progressComments.visibility = View.VISIBLE
        commentAdapter.submitList(repo.getComments(postId))
        binding.progressComments.visibility = View.GONE
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
