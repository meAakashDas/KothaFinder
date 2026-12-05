package com.example.kothafinder.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.kothafinder.model.UserModel
import com.example.kothafinder.repository.UserRepo

class UserViewModel(val repo: UserRepo) : ViewModel() {

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    private val _user = MutableLiveData<UserModel?>(null)
    val user: LiveData<UserModel?> get() = _user

    private val _allUsers = MutableLiveData<List<UserModel>>(emptyList())
    val allUsers: LiveData<List<UserModel>> get() = _allUsers

    private val _currentUserId = MutableLiveData<String?>(null)
    val currentUserId: LiveData<String?> get() = _currentUserId

    fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.login(email, password) { success, message ->
            _loading.postValue(false)
            if (success) {
                _currentUserId.postValue(repo.getCurrentUserId())
            }
            callback(success, message)
        }
    }

    fun register(
        email: String,
        password: String,
        callback: (Boolean, String, String?) -> Unit
    ) {
        _loading.postValue(true)
        repo.register(email, password) { success, message, uid ->
            _loading.postValue(false)
            if (success) {
                _currentUserId.postValue(uid)
            }
            callback(success, message, uid)
        }
    }

    fun logout(callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.logout { success, message ->
            _loading.postValue(false)
            if (success) {
                _user.postValue(null)
                _currentUserId.postValue(null)
            }
            callback(success, message)
        }
    }

    fun forgetPassword(email: String, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.forgetPassword(email) { success, message ->
            _loading.postValue(false)
            callback(success, message)
        }
    }

    fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        repo.addUserToDatabase(id, model) { success, message ->
            _loading.postValue(false)
            if (success) {
                _user.postValue(model)
                _currentUserId.postValue(id)
            }
            callback(success, message)
        }
    }

    fun getUserById(
        id: String,
        callback: ((Boolean, String, UserModel?) -> Unit)? = null
    ) {
        _loading.postValue(true)
        repo.getUserById(id) { success, message, data ->
            _loading.postValue(false)
            _user.postValue(if (success) data else null)
            callback?.invoke(success, message, data)
        }
    }

    fun getAllUsers(callback: ((Boolean, String, List<UserModel>) -> Unit)? = null) {
        _loading.postValue(true)
        repo.getAllUsers { success, message, list ->
            _loading.postValue(false)
            _allUsers.postValue(if (success) list else emptyList())
            callback?.invoke(success, message, list)
        }
    }

    fun editProfile(
        id: String,
        name: String,
        phone: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        repo.editProfile(id, name, phone) { success, message ->
            _loading.postValue(false)
            if (success) {
                val existing = _user.value
                if (existing != null && existing.id == id) {
                    _user.postValue(existing.copy(name = name.trim(), phone = phone.trim()))
                }
            }
            callback(success, message)
        }
    }

    fun updateVerification(
        id: String,
        isVerified: Boolean,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        repo.updateVerification(id, isVerified) { success, message ->
            _loading.postValue(false)
            if (success) {
                val updatedList = _allUsers.value.orEmpty().map { item ->
                    if (item.id == id) item.copy(isVerified = isVerified) else item
                }
                _allUsers.postValue(updatedList)
                val existing = _user.value
                if (existing != null && existing.id == id) {
                    _user.postValue(existing.copy(isVerified = isVerified))
                }
            }
            callback(success, message)
        }
    }

    fun loadCurrentUserProfile() {
        val uid = repo.getCurrentUserId()
        _currentUserId.postValue(uid)
        if (!uid.isNullOrBlank()) {
            getUserById(uid)
        } else {
            _user.postValue(null)
        }
    }
}
