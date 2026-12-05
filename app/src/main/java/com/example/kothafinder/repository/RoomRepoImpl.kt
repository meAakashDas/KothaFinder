package com.example.kothafinder.repository

import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.utils.DbNodes
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.RoomStatus
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference

class RoomRepoImpl : RoomRepo {
    private fun getRoomsRef(): DatabaseReference? {
        return try {
            FirebaseStatus.getDatabase().getReference(DbNodes.ROOMS)
        } catch (_: Throwable) {
            null
        }
    }

    private fun parseRoom(snapshot: DataSnapshot): RoomModel? {
        val room = try {
            snapshot.getValue(RoomModel::class.java)
        } catch (_: Throwable) {
            null
        }
        if (room != null && room.id.isBlank()) {
            room.id = snapshot.key.orEmpty()
        }
        return room
    }

    override fun addRoom(model: RoomModel, callback: (Boolean, String) -> Unit) {
        val ref = getRoomsRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        val key = try {
            ref.push().key
        } catch (_: Throwable) {
            null
        }
        if (key.isNullOrBlank()) {
            callback(false, "Unable to generate room id.")
            return
        }
        val now = System.currentTimeMillis()
        model.id = key
        model.status = RoomStatus.PENDING
        model.adminNote = ""
        model.isAvailable = true
        model.createdAt = now
        model.updatedAt = now
        try {
            ref.child(key).setValue(model)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, "Room submitted for review.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun updateRoom(
        id: String,
        model: RoomModel,
        resetIfRejected: Boolean,
        callback: (Boolean, String) -> Unit
    ) {
        if (id.isBlank()) {
            callback(false, "Invalid room id")
            return
        }
        val ref = getRoomsRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        model.id = id
        if (resetIfRejected && model.status == RoomStatus.REJECTED) {
            model.status = RoomStatus.PENDING
            model.adminNote = ""
        }
        model.updatedAt = System.currentTimeMillis()
        try {
            ref.child(id).updateChildren(model.toMap())
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, "Room updated successfully.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun updateAvailability(
        id: String,
        isAvailable: Boolean,
        callback: (Boolean, String) -> Unit
    ) {
        if (id.isBlank()) {
            callback(false, "Invalid room id")
            return
        }
        val ref = getRoomsRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        val updates = mapOf<String, Any?>(
            "isAvailable" to isAvailable,
            "updatedAt" to System.currentTimeMillis()
        )
        try {
            ref.child(id).updateChildren(updates)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, if (isAvailable) "Room marked available." else "Room marked rented.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun moderateRoom(
        id: String,
        status: String,
        adminNote: String,
        callback: (Boolean, String) -> Unit
    ) {
        if (id.isBlank()) {
            callback(false, "Invalid room id")
            return
        }
        if (status != RoomStatus.APPROVED && status != RoomStatus.REJECTED) {
            callback(false, "Invalid moderation status.")
            return
        }
        val ref = getRoomsRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        val updates = mapOf<String, Any?>(
            "status" to status,
            "adminNote" to adminNote.trim(),
            "updatedAt" to System.currentTimeMillis()
        )
        try {
            ref.child(id).updateChildren(updates)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, if (status == RoomStatus.APPROVED) "Room approved." else "Room rejected.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    override fun deleteRoom(id: String, callback: (Boolean, String) -> Unit) {
        if (id.isBlank()) {
            callback(false, "Invalid room id")
            return
        }
        val ref = getRoomsRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        try {
            ref.child(id).removeValue()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, "Room deleted.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    private fun queryRooms(
        successMessage: String,
        transform: (List<RoomModel>) -> List<RoomModel>,
        callback: (Boolean, String, List<RoomModel>) -> Unit
    ) {
        val ref = getRoomsRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE, emptyList())
            return
        }
        FirebaseStatus.readOnceWithTimeout(
            query = ref,
            onData = { snapshot ->
                val parsed = snapshot.children.mapNotNull { parseRoom(it) }
                callback(true, successMessage, transform(parsed))
            },
            onFailure = { message ->
                callback(false, message, emptyList())
            }
        )
    }

    override fun getApprovedRooms(callback: (Boolean, String, List<RoomModel>) -> Unit) {
        queryRooms(
            successMessage = "Rooms loaded.",
            transform = { rooms ->
                rooms.filter { it.status == RoomStatus.APPROVED && it.isAvailable }
                    .sortedByDescending { it.createdAt }
            },
            callback = callback
        )
    }

    override fun getRoomsByOwner(
        ownerId: String,
        callback: (Boolean, String, List<RoomModel>) -> Unit
    ) {
        if (ownerId.isBlank()) {
            callback(false, "Invalid owner id.", emptyList())
            return
        }
        queryRooms(
            successMessage = "Owner rooms loaded.",
            transform = { rooms ->
                rooms.filter { it.ownerId == ownerId }.sortedByDescending { it.createdAt }
            },
            callback = callback
        )
    }

    override fun getAllRoomsForAdmin(callback: (Boolean, String, List<RoomModel>) -> Unit) {
        queryRooms(
            successMessage = "All rooms loaded.",
            transform = { rooms ->
                rooms.sortedWith(
                    compareBy<RoomModel> { if (it.status == RoomStatus.PENDING) 0 else 1 }
                        .thenByDescending { it.createdAt }
                )
            },
            callback = callback
        )
    }

    override fun getRoomById(id: String, callback: (Boolean, String, RoomModel?) -> Unit) {
        if (id.isBlank()) {
            callback(false, "Invalid room id", null)
            return
        }
        val ref = getRoomsRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE, null)
            return
        }
        FirebaseStatus.readOnceWithTimeout(
            query = ref.child(id),
            onData = { snapshot ->
                if (!snapshot.exists()) {
                    callback(false, "Room not found.", null)
                    return@readOnceWithTimeout
                }
                val room = parseRoom(snapshot)
                if (room == null) {
                    callback(false, "Room not found.", null)
                } else {
                    callback(true, "Room loaded.", room)
                }
            },
            onFailure = { message ->
                callback(false, message, null)
            }
        )
    }

    override fun syncOwnerVerification(
        ownerId: String,
        isVerified: Boolean,
        callback: (Boolean, String) -> Unit
    ) {
        if (ownerId.isBlank()) {
            callback(false, "Invalid owner id.")
            return
        }
        val ref = getRoomsRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        FirebaseStatus.readOnceWithTimeout(
            query = ref,
            onData = { snapshot ->
                val updates = mutableMapOf<String, Any?>()
                for (child in snapshot.children) {
                    val room = parseRoom(child)
                    if (room != null && room.ownerId == ownerId && room.id.isNotBlank()) {
                        updates["${room.id}/ownerVerified"] = isVerified
                    }
                }
                if (updates.isEmpty()) {
                    callback(true, "Verification synced.")
                    return@readOnceWithTimeout
                }
                ref.updateChildren(updates)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            callback(true, "Owner verification synced across rooms.")
                        } else {
                            callback(false, FirebaseStatus.readableError(task.exception))
                        }
                    }
            },
            onFailure = { message ->
                callback(false, message)
            }
        )
    }

    override fun seedSampleRooms(rooms: List<RoomModel>, callback: (Boolean, String) -> Unit) {
        val ref = getRoomsRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        if (rooms.isEmpty()) {
            callback(false, "No sample rooms to seed.")
            return
        }
        val updates = mutableMapOf<String, Any?>()
        for (room in rooms) {
            val key = room.id.ifBlank {
                try {
                    ref.push().key.orEmpty()
                } catch (_: Throwable) {
                    ""
                }
            }
            if (key.isNotBlank()) {
                updates[key] = room.copy(id = key)
            }
        }
        if (updates.isEmpty()) {
            callback(false, "Unable to prepare sample rooms.")
            return
        }
        try {
            ref.updateChildren(updates)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, "Sample rooms added to database.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }
}
