package com.university.newsapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.university.newsapp.databinding.ActivityMainBinding
import com.university.newsapp.model.Post
import com.university.newsapp.model.User
import com.university.newsapp.repository.PostRepository
import kotlinx.coroutines.launch
import java.io.IOException

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val repo = PostRepository()
    private val postAdapter = PostAdapter { openPost(it.id) }
    private val userAdapter = UserAdapter { openUser(it.id) }
    private var allPosts = listOf<Post>()
    private var showingUsers = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = postAdapter
        binding.swipeRefresh.setOnRefreshListener { if (showingUsers) loadUsers() else loadPosts() }
        binding.btnRetry.setOnClickListener { if (showingUsers) loadUsers() else loadPosts() }
        binding.btnPosts.setOnClickListener { showingUsers = false; binding.recyclerView.adapter = postAdapter; binding.searchView.visibility = View.VISIBLE; loadPosts() }
        binding.btnUsers.setOnClickListener { showingUsers = true; binding.recyclerView.adapter = userAdapter; binding.searchView.visibility = View.GONE; loadUsers() }
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = true
            override fun onQueryTextChange(newText: String?): Boolean { filterPosts(newText.orEmpty()); return true }
        })
        loadPosts()
    }

    private fun loadPosts() {
        showLoading()
        lifecycleScope.launch {
            try { allPosts = repo.getPosts(); binding.swipeRefresh.isRefreshing = false; showContent(); filterPosts(binding.searchView.query.toString()) }
            catch (e: IOException) { showError("Network error. Check your connection.") }
            catch (e: Exception) { showError("Something went wrong: ${e.message}") }
        }
    }

    private fun loadUsers() {
        showLoading()
        lifecycleScope.launch {
            try { val users = repo.getUsers(); binding.swipeRefresh.isRefreshing = false; userAdapter.submitList(users); showContent() }
            catch (e: IOException) { showError("Network error. Check your connection.") }
            catch (e: Exception) { showError("Something went wrong: ${e.message}") }
        }
    }

    private fun filterPosts(query: String) { postAdapter.submitList(if (query.isBlank()) allPosts else allPosts.filter { it.title.contains(query, true) }) }
    private fun openPost(id: Int) = startActivity(Intent(this, PostDetailActivity::class.java).putExtra("postId", id))
    private fun openUser(id: Int) = startActivity(Intent(this, UserProfileActivity::class.java).putExtra("userId", id))
    private fun showLoading() { binding.progressBar.visibility = View.VISIBLE; binding.recyclerView.visibility = View.GONE; binding.errorBox.visibility = View.GONE }
    private fun showContent() { binding.progressBar.visibility = View.GONE; binding.recyclerView.visibility = View.VISIBLE; binding.errorBox.visibility = View.GONE }
    private fun showError(message: String) { binding.swipeRefresh.isRefreshing = false; binding.progressBar.visibility = View.GONE; binding.recyclerView.visibility = View.GONE; binding.errorBox.visibility = View.VISIBLE; binding.textError.text = message }
}
