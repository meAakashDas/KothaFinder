package com.example.kothafinder.repository

import com.example.kothafinder.model.SavedRoomModel
import com.example.kothafinder.utils.DbNodes
import com.example.kothafinder.utils.FirebaseStatus
import com.google.firebase.database.DatabaseReference

class SavedRoomRepoImpl : SavedRoomRepo {
    private fun getSavedRef(): DatabaseReference? {
        return try {
            FirebaseStatus.getDatabase().getReference(DbNodes.SAVED_ROOMS)
        } catch (_: Throwable) {
            null
        }
    }

    override fun saveRoom(userId: String, roomId: String, callback: (Boolean, String) -> Unit) {
        if (userId.isBlank() || roomId.isBlank()) {
            callback(false, "Invalid user or room id.")
            return
        }
        val ref = getSavedRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        val model = SavedRoomModel(
            roomId = roomId,
            userId = userId,
            savedAt = System.currentTimeMillis()
        )
        try {
            ref.child(userId).child(roomId).setValue(model)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, "Room saved.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun unsaveRoom(
        userId: String,
        roomId: String,
        callback: (Boolean, String) -> Unit
    ) {
        if (userId.isBlank() || roomId.isBlank()) {
            callback(false, "Invalid user or room id.")
            return
        }
        val ref = getSavedRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        try {
            ref.child(userId).child(roomId).removeValue()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, "Removed from saved rooms.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun getSavedRoomIds(
        userId: String,
        callback: (Boolean, String, Set<String>) -> Unit
    ) {
        if (userId.isBlank()) {
            callback(false, "Invalid user id.", emptySet())
            return
        }
        val ref = getSavedRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE, emptySet())
            return
        }
        FirebaseStatus.readOnceWithTimeout(
            query = ref.child(userId),
            onData = { snapshot ->
                if (!snapshot.exists()) {
                    callback(true, "No saved rooms.", emptySet())
                    return@readOnceWithTimeout
                }
                val ids = mutableSetOf<String>()
                for (child in snapshot.children) {
                    val key = child.key.orEmpty()
                    if (key.isNotBlank()) {
                        ids.add(key)
                    }
                }
                callback(true, "Saved rooms loaded.", ids)
            },
            onFailure = { message ->
                callback(false, message, emptySet())
            }
        )
    }
}
