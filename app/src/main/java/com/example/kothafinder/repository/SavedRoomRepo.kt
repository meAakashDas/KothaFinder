package com.example.kothafinder.repository

interface SavedRoomRepo {
    fun saveRoom(userId: String, roomId: String, callback: (Boolean, String) -> Unit)
    fun unsaveRoom(userId: String, roomId: String, callback: (Boolean, String) -> Unit)
    fun getSavedRoomIds(userId: String, callback: (Boolean, String, Set<String>) -> Unit)
}
