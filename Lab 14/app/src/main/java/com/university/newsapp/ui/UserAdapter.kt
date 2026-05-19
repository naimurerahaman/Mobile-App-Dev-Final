package com.university.newsapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.university.newsapp.databinding.ItemUserBinding
import com.university.newsapp.model.User

class UserAdapter(private val onClick: (User) -> Unit) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {
    private val users = mutableListOf<User>()
    fun submitList(newUsers: List<User>) { users.clear(); users.addAll(newUsers); notifyDataSetChanged() }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = UserViewHolder(ItemUserBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    override fun onBindViewHolder(holder: UserViewHolder, position: Int) = holder.bind(users[position])
    override fun getItemCount() = users.size
    inner class UserViewHolder(private val binding: ItemUserBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(user: User) { binding.textAvatar.text = initials(user.name); binding.textName.text = user.name; binding.textUsername.text = "@${user.username}"; binding.textEmail.text = user.email; binding.root.setOnClickListener { onClick(user) } }
        private fun initials(name: String) = name.split(" ").take(2).joinToString("") { it.first().uppercase() }
    }
}
