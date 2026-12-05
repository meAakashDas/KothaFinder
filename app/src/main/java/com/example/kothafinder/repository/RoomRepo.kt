package com.example.kothafinder.repository

import com.example.kothafinder.model.RoomModel

interface RoomRepo {
    fun addRoom(model: RoomModel, callback: (Boolean, String) -> Unit)
    fun updateRoom(id: String, model: RoomModel, resetIfRejected: Boolean, callback: (Boolean, String) -> Unit)
    fun updateAvailability(id: String, isAvailable: Boolean, callback: (Boolean, String) -> Unit)
    fun moderateRoom(id: String, status: String, adminNote: String, callback: (Boolean, String) -> Unit)
    fun deleteRoom(id: String, callback: (Boolean, String) -> Unit)
    fun getApprovedRooms(callback: (Boolean, String, List<RoomModel>) -> Unit)
    fun getRoomsByOwner(ownerId: String, callback: (Boolean, String, List<RoomModel>) -> Unit)
    fun getAllRoomsForAdmin(callback: (Boolean, String, List<RoomModel>) -> Unit)
    fun getRoomById(id: String, callback: (Boolean, String, RoomModel?) -> Unit)
    fun syncOwnerVerification(ownerId: String, isVerified: Boolean, callback: (Boolean, String) -> Unit)
    fun seedSampleRooms(rooms: List<RoomModel>, callback: (Boolean, String) -> Unit)
}
