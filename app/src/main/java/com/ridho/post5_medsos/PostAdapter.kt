package com.ridho.post5_medsos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.ridho.post5_medsos.databinding.ItemPostBinding

class PostAdapter(
    private val postList: List<Post>,
    private val menuClickListener: (View, Post, Int) -> Unit
) : RecyclerView.Adapter<PostAdapter.PostViewHolder>() {

    inner class PostViewHolder(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = postList[position]

        holder.binding.tvPostUsername.text = post.username
        holder.binding.tvPostCaption.text = post.caption
        holder.binding.ivPostProfile.setImageResource(post.profileImage)

        holder.binding.ivPostImage.load(post.postImage) {
            crossfade(true)
            placeholder(android.R.drawable.ic_menu_gallery)
        }

        holder.binding.ivMenuOptions.setOnClickListener {
            menuClickListener.invoke(it, post, position)
        }
    }

    override fun getItemCount() = postList.size
}