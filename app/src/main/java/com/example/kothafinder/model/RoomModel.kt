package com.example.kothafinder.model

import com.google.firebase.database.PropertyName

data class RoomModel(
    var id: String = "",
    var ownerId: String = "",
    var ownerName: String = "",
    var ownerPhone: String = "",
    var ownerVerified: Boolean = false,
    var title: String = "",
    var area: String = "",
    var address: String = "",
    var nearbyLandmark: String = "",
    var roomType: String = "Single Room",
    var monthlyRent: Int = 0,
    var deposit: Int = 0,
    var estimatedUtilities: Int = 0,
    var waterSupply: String = "Scheduled",
    var parking: String = "None",
    var furnished: Boolean = false,
    var wifiAvailable: Boolean = false,
    var attachedBathroom: Boolean = false,
    var kitchenAvailable: Boolean = false,
    var description: String = "",
    var imageUrl: String = "",
    @get:PropertyName("isAvailable")
    @set:PropertyName("isAvailable")
    var isAvailable: Boolean = true,
    var status: String = "pending",
    var adminNote: String = "",
    var createdAt: Long = 0L,
    var updatedAt: Long = 0L
) {
    fun firstMonthTotal(): Long {
        return monthlyRent.toLong() + deposit.toLong() + estimatedUtilities.toLong()
    }

    fun stayTotalWithoutDeposit(months: Int): Long {
        val safeMonths = if (months < 0) 0 else months
        return (monthlyRent.toLong() + estimatedUtilities.toLong()) * safeMonths.toLong()
    }

    fun stayTotalWithDeposit(months: Int): Long {
        return stayTotalWithoutDeposit(months) + deposit.toLong()
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "title" to title,
            "area" to area,
            "address" to address,
            "nearbyLandmark" to nearbyLandmark,
            "roomType" to roomType,
            "monthlyRent" to monthlyRent,
            "deposit" to deposit,
            "estimatedUtilities" to estimatedUtilities,
            "waterSupply" to waterSupply,
            "parking" to parking,
            "furnished" to furnished,
            "wifiAvailable" to wifiAvailable,
            "attachedBathroom" to attachedBathroom,
            "kitchenAvailable" to kitchenAvailable,
            "description" to description,
            "imageUrl" to imageUrl,
            "isAvailable" to isAvailable,
            "status" to status,
            "adminNote" to adminNote,
            "updatedAt" to updatedAt
        )
    }
}
