package com.example.kothafinder.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.kothafinder.repository.SavedRoomRepo

class SavedRoomViewModel(val repo: SavedRoomRepo) : ViewModel() {

    private val _savedIds = MutableLiveData<Set<String>>(emptySet())
    val savedIds: LiveData<Set<String>> get() = _savedIds

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    fun loadSavedIds(
        userId: String,
        callback: ((Boolean, String, Set<String>) -> Unit)? = null
    ) {
        if (userId.isBlank()) {
            _savedIds.postValue(emptySet())
            callback?.invoke(false, "Invalid user id.", emptySet())
            return
        }
        _loading.postValue(true)
        repo.getSavedRoomIds(userId) { success, message, ids ->
            _loading.postValue(false)
            if (success) {
                _savedIds.postValue(ids)
            }
            callback?.invoke(success, message, ids)
        }
    }

    fun toggleSave(
        userId: String,
        roomId: String,
        currentlySaved: Boolean,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        if (currentlySaved) {
            repo.unsaveRoom(userId, roomId) { success, message ->
                _loading.postValue(false)
                if (success) {
                    _savedIds.postValue(_savedIds.value.orEmpty() - roomId)
                }
                callback(success, message)
            }
        } else {
            repo.saveRoom(userId, roomId) { success, message ->
                _loading.postValue(false)
                if (success) {
                    _savedIds.postValue(_savedIds.value.orEmpty() + roomId)
                }
                callback(success, message)
            }
        }
    }

    fun clearSavedIds() {
        _savedIds.postValue(emptySet())
    }
}
