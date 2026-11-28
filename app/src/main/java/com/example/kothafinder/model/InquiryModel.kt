package com.example.kothafinder.model

data class InquiryModel(
    var id: String = "",
    var roomId: String = "",
    var roomTitle: String = "",
    var roomArea: String = "",
    var monthlyRent: Int = 0,
    var seekerId: String = "",
    var seekerName: String = "",
    var seekerEmail: String = "",
    var seekerPhone: String = "",
    var ownerId: String = "",
    var ownerName: String = "",
    var ownerPhone: String = "",
    var message: String = "",
    var preferredVisitDate: String = "",
    var status: String = "pending",
    var ownerReply: String = "",
    var createdAt: Long = 0L
)
