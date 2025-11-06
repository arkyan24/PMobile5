package com.ridho.post5_medsos

import android.net.Uri

data class Post(
    var username: String,
    var caption: String,
    var profileImage: Int,
    var postImage: Uri?
)