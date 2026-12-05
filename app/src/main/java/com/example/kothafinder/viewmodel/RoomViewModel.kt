package com.example.kothafinder.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.kothafinder.model.RoomModel
import com.example.kothafinder.repository.RoomRepo
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

class RoomViewModel(val repo: RoomRepo) : ViewModel() {

    private val activeLoads = AtomicInteger(0)

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    private fun beginLoad() {
        activeLoads.incrementAndGet()
        _loading.postValue(true)
    }

    private fun endLoad() {
        val remaining = activeLoads.updateAndGet { current ->
            if (current > 0) current - 1 else 0
        }
        _loading.postValue(remaining > 0)
    }

    private val _rooms = MutableLiveData<List<RoomModel>>(emptyList())
    val rooms: LiveData<List<RoomModel>> get() = _rooms

    private val _ownerRooms = MutableLiveData<List<RoomModel>>(emptyList())
    val ownerRooms: LiveData<List<RoomModel>> get() = _ownerRooms

    private val _adminRooms = MutableLiveData<List<RoomModel>>(emptyList())
    val adminRooms: LiveData<List<RoomModel>> get() = _adminRooms

    private val _selectedRoom = MutableLiveData<RoomModel?>(null)
    val selectedRoom: LiveData<RoomModel?> get() = _selectedRoom

    fun addRoom(model: RoomModel, callback: (Boolean, String) -> Unit) {
        beginLoad()
        repo.addRoom(model) { success, message ->
            endLoad()
            callback(success, message)
        }
    }

    fun updateRoom(
        id: String,
        model: RoomModel,
        resetIfRejected: Boolean = true,
        callback: (Boolean, String) -> Unit
    ) {
        beginLoad()
        repo.updateRoom(id, model, resetIfRejected) { success, message ->
            endLoad()
            if (success) {
                _selectedRoom.postValue(model)
            }
            callback(success, message)
        }
    }

    fun updateAvailability(
        id: String,
        isAvailable: Boolean,
        callback: (Boolean, String) -> Unit
    ) {
        beginLoad()
        repo.updateAvailability(id, isAvailable) { success, message ->
            endLoad()
            if (success) {
                _ownerRooms.postValue(
                    _ownerRooms.value.orEmpty().map {
                        if (it.id == id) it.copy(isAvailable = isAvailable) else it
                    }
                )
                _rooms.postValue(
                    _rooms.value.orEmpty().map {
                        if (it.id == id) it.copy(isAvailable = isAvailable) else it
                    }
                )
                val current = _selectedRoom.value
                if (current != null && current.id == id) {
                    _selectedRoom.postValue(current.copy(isAvailable = isAvailable))
                }
            }
            callback(success, message)
        }
    }

    fun moderateRoom(
        id: String,
        status: String,
        adminNote: String,
        callback: (Boolean, String) -> Unit
    ) {
        beginLoad()
        repo.moderateRoom(id, status, adminNote) { success, message ->
            endLoad()
            if (success) {
                _adminRooms.postValue(
                    _adminRooms.value.orEmpty().map {
                        if (it.id == id) it.copy(status = status, adminNote = adminNote.trim()) else it
                    }
                )
                val current = _selectedRoom.value
                if (current != null && current.id == id) {
                    _selectedRoom.postValue(current.copy(status = status, adminNote = adminNote.trim()))
                }
            }
            callback(success, message)
        }
    }

    fun deleteRoom(id: String, callback: (Boolean, String) -> Unit) {
        beginLoad()
        repo.deleteRoom(id) { success, message ->
            endLoad()
            if (success) {
                _rooms.postValue(_rooms.value.orEmpty().filterNot { it.id == id })
                _ownerRooms.postValue(_ownerRooms.value.orEmpty().filterNot { it.id == id })
                _adminRooms.postValue(_adminRooms.value.orEmpty().filterNot { it.id == id })
                if (_selectedRoom.value?.id == id) {
                    _selectedRoom.postValue(null)
                }
            }
            callback(success, message)
        }
    }

    fun getApprovedRooms(callback: ((Boolean, String, List<RoomModel>) -> Unit)? = null) {
        beginLoad()
        repo.getApprovedRooms { success, message, list ->
            endLoad()
            _rooms.postValue(if (success) list else emptyList())
            callback?.invoke(success, message, list)
        }
    }

    fun getRoomsByOwner(
        ownerId: String,
        callback: ((Boolean, String, List<RoomModel>) -> Unit)? = null
    ) {
        beginLoad()
        repo.getRoomsByOwner(ownerId) { success, message, list ->
            endLoad()
            _ownerRooms.postValue(if (success) list else emptyList())
            callback?.invoke(success, message, list)
        }
    }

    fun getAllRoomsForAdmin(callback: ((Boolean, String, List<RoomModel>) -> Unit)? = null) {
        beginLoad()
        repo.getAllRoomsForAdmin { success, message, list ->
            endLoad()
            _adminRooms.postValue(if (success) list else emptyList())
            callback?.invoke(success, message, list)
        }
    }

    fun getRoomById(
        id: String,
        callback: ((Boolean, String, RoomModel?) -> Unit)? = null
    ) {
        beginLoad()
        repo.getRoomById(id) { success, message, room ->
            endLoad()
            _selectedRoom.postValue(if (success) room else null)
            callback?.invoke(success, message, room)
        }
    }

    fun syncOwnerVerification(
        ownerId: String,
        isVerified: Boolean,
        callback: (Boolean, String) -> Unit
    ) {
        beginLoad()
        repo.syncOwnerVerification(ownerId, isVerified) { success, message ->
            endLoad()
            callback(success, message)
        }
    }

    fun seedSampleRooms(rooms: List<RoomModel>, callback: (Boolean, String) -> Unit) {
        beginLoad()
        repo.seedSampleRooms(rooms) { success, message ->
            endLoad()
            callback(success, message)
        }
    }

    fun setSelectedRoom(room: RoomModel?) {
        _selectedRoom.postValue(room)
    }

    private fun isNoFilter(value: String): Boolean {
        val trimmed = value.trim()
        return trimmed.isEmpty() ||
            trimmed.equals("All", ignoreCase = true) ||
            trimmed.equals("All Areas", ignoreCase = true) ||
            trimmed.equals("All Types", ignoreCase = true)
    }

    fun filterRooms(
        source: List<RoomModel>,
        query: String,
        area: String,
        roomType: String,
        minRent: Int?,
        maxRent: Int?,
        waterSupply: String,
        parking: String,
        furnishedOnly: Boolean,
        wifiOnly: Boolean,
        attachedBathOnly: Boolean,
        kitchenOnly: Boolean,
        sortOption: String
    ): List<RoomModel> {
        val normalizedQuery = query.trim().lowercase(Locale.US)
        val filtered = source.filter { room ->
            val matchesQuery = normalizedQuery.isEmpty() ||
                room.title.lowercase(Locale.US).contains(normalizedQuery) ||
                room.area.lowercase(Locale.US).contains(normalizedQuery) ||
                room.address.lowercase(Locale.US).contains(normalizedQuery) ||
                room.nearbyLandmark.lowercase(Locale.US).contains(normalizedQuery)

            val matchesArea = isNoFilter(area) || room.area.equals(area.trim(), ignoreCase = true)
            val matchesType = isNoFilter(roomType) || room.roomType.equals(roomType.trim(), ignoreCase = true)
            val matchesMin = minRent == null || room.monthlyRent >= minRent
            val matchesMax = maxRent == null || room.monthlyRent <= maxRent
            val matchesWater = isNoFilter(waterSupply) || room.waterSupply.equals(waterSupply.trim(), ignoreCase = true)
            val matchesParking = isNoFilter(parking) || room.parking.equals(parking.trim(), ignoreCase = true)
            val matchesFurnished = !furnishedOnly || room.furnished
            val matchesWifi = !wifiOnly || room.wifiAvailable
            val matchesAttachedBath = !attachedBathOnly || room.attachedBathroom
            val matchesKitchen = !kitchenOnly || room.kitchenAvailable

            matchesQuery &&
                matchesArea &&
                matchesType &&
                matchesMin &&
                matchesMax &&
                matchesWater &&
                matchesParking &&
                matchesFurnished &&
                matchesWifi &&
                matchesAttachedBath &&
                matchesKitchen
        }

        return when (sortOption.trim()) {
            "Rent: Low to High" -> filtered.sortedBy { it.monthlyRent }
            "Rent: High to Low" -> filtered.sortedByDescending { it.monthlyRent }
            else -> filtered.sortedByDescending { it.createdAt }
        }
    }
}
