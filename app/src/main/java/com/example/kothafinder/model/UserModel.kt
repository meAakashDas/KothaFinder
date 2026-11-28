package com.example.kothafinder.model

import com.google.firebase.database.PropertyName

data class UserModel(
    var id: String = "",
    var name: String = "",
    var email: String = "",
    var phone: String = "",
    var role: String = "seeker",
    @get:PropertyName("isVerified")
    @set:PropertyName("isVerified")
    var isVerified: Boolean = false,
    var createdAt: Long = 0L
)
