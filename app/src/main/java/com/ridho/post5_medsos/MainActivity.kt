package com.ridho.post5_medsos

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.ridho.post5_medsos.databinding.ActivityMainBinding
import com.ridho.post5_medsos.databinding.DialogAddPostBinding
import com.google.android.material.R as MaterialR

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var postAdapter: PostAdapter
    private lateinit var storyAdapter: StoryAdapter

    private val storyList = ArrayList<Story>()
    private val postList = ArrayList<Post>()

    private var selectedImageUri: Uri? = null
    private var dialogImageView: ImageView? = null

    private var newPostProfileToggle = true

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            dialogImageView?.let { iv ->
                iv.load(it)
                iv.visibility = View.VISIBLE
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadInitialData()
        setupStoryRecyclerView()
        setupPostRecyclerView()

        binding.fabAdd.setOnClickListener {
            showAddOrEditPostDialog()
        }
    }

    private fun loadInitialData() {

        storyList.add(Story("jokowin77", R.drawable.ic_profile_1))
        storyList.add(Story("ahmad_syahroni", R.drawable.ic_profile_2))
        storyList.add(Story("janggar_pranoto", R.drawable.ic_profile_3))
        storyList.add(Story("fufufafa_6113", R.drawable.ic_profile_4))
        storyList.add(Story("mega_banteng", R.drawable.ic_profile_5))
        storyList.add(Story("prabroro", R.drawable.ic_profile_6))
        storyList.add(Story("kae_sang-sang", R.drawable.ic_profile_7))

        postList.add(Post(
            "jokowin77",
            "Liburan ke pantai nih.... hehe...",
            R.drawable.ic_profile_1,
            getUriFromDrawable(R.drawable.sample_post_1)
        ))
        postList.add(Post(
            "mega_banteng",
            "Impian anak UAD! Wkwkwk... ️",
            R.drawable.ic_profile_5,
            getUriFromDrawable(R.drawable.sample_post_2)
        ))
    }

    private fun getUriFromDrawable(drawableId: Int): Uri {
        return Uri.parse("android.resource://$packageName/$drawableId")
    }

    private fun setupStoryRecyclerView() {
        storyAdapter = StoryAdapter(storyList)
        binding.rvStories.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rvStories.adapter = storyAdapter
    }

    private fun setupPostRecyclerView() {
        postAdapter = PostAdapter(postList) { view, post, position ->
            showPostMenu(view, post, position)
        }
        binding.rvPosts.layoutManager = LinearLayoutManager(this)
        binding.rvPosts.adapter = postAdapter
    }

    private fun showPostMenu(view: View, post: Post, position: Int) {
        val popup = PopupMenu(this, view)
        popup.menuInflater.inflate(R.menu.post_menu, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_edit -> {
                    showAddOrEditPostDialog(post, position)
                    true
                }
                R.id.menu_delete -> {
                    deletePost(position)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun deletePost(position: Int) {
        postList.removeAt(position)
        postAdapter.notifyItemRemoved(position)
        postAdapter.notifyItemRangeChanged(position, postList.size)
        Toast.makeText(this, "Postingan berhasil dihapus", Toast.LENGTH_SHORT).show()
    }

    private fun showAddOrEditPostDialog(postToEdit: Post? = null, position: Int = -1) {
        val dialogBinding = DialogAddPostBinding.inflate(layoutInflater)
        val isEditMode = postToEdit != null

        selectedImageUri = null
        dialogImageView = dialogBinding.ivImagePreview

        val dialog = AlertDialog.Builder(this, MaterialR.style.Theme_MaterialComponents_DayNight_Dialog_Alert)
            .setView(dialogBinding.root)
            .create()

        if (isEditMode) {
            dialogBinding.tvDialogTitle.text = "Edit Postingan"
            dialogBinding.etUsername.setText(postToEdit?.username)
            dialogBinding.etCaption.setText(postToEdit?.caption)
            selectedImageUri = postToEdit?.postImage
            dialogBinding.ivImagePreview.load(selectedImageUri)
            dialogBinding.ivImagePreview.visibility = View.VISIBLE
            dialogBinding.btnSave.text = "Update"
        } else {
            dialogBinding.tvDialogTitle.text = "Tambah Post Baru"
            dialogBinding.btnSave.text = "Simpan"
        }

        dialogBinding.btnAddImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        dialogBinding.btnSave.setOnClickListener {
            val username = dialogBinding.etUsername.text.toString().trim()
            val caption = dialogBinding.etCaption.text.toString().trim()

            if (username.isBlank() || caption.isBlank() || selectedImageUri == null) {
                Toast.makeText(this, "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
            } else {
                if (isEditMode) {
                    postToEdit?.apply {
                        this.username = username
                        this.caption = caption
                        this.postImage = selectedImageUri
                    }
                    postAdapter.notifyItemChanged(position)
                    Toast.makeText(this, "Postingan berhasil diedit", Toast.LENGTH_SHORT).show()
                } else {
                    val newProfilePicId = if (newPostProfileToggle) {
                        R.drawable.default_profile_odd
                    } else {
                        R.drawable.default_profile_even
                    }
                    newPostProfileToggle = !newPostProfileToggle

                    val newPost = Post(username, caption, newProfilePicId, selectedImageUri)
                    postList.add(0, newPost)
                    postAdapter.notifyItemInserted(0)
                    binding.rvPosts.scrollToPosition(0)
                }

                dialogImageView = null
                selectedImageUri = null
                dialog.dismiss()
            }
        }
        dialog.show()
    }
}
