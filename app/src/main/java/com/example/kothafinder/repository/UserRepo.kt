package com.example.kothafinder.repository

import com.example.kothafinder.model.UserModel

interface UserRepo {
    fun login(email: String, password: String, callback: (Boolean, String) -> Unit)
    fun register(email: String, password: String, callback: (Boolean, String, String?) -> Unit)
    fun logout(callback: (Boolean, String) -> Unit)
    fun forgetPassword(email: String, callback: (Boolean, String) -> Unit)
    fun addUserToDatabase(id: String, model: UserModel, callback: (Boolean, String) -> Unit)
    fun getUserById(id: String, callback: (Boolean, String, UserModel?) -> Unit)
    fun getAllUsers(callback: (Boolean, String, List<UserModel>) -> Unit)
    fun editProfile(id: String, name: String, phone: String, callback: (Boolean, String) -> Unit)
    fun updateVerification(id: String, isVerified: Boolean, callback: (Boolean, String) -> Unit)
    fun getCurrentUserId(): String?
}
