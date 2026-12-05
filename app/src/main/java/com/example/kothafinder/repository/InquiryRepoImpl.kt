package com.example.kothafinder.repository

import com.example.kothafinder.model.InquiryModel
import com.example.kothafinder.utils.DbNodes
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.InquiryStatus
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference

class InquiryRepoImpl : InquiryRepo {
    private fun getInquiriesRef(): DatabaseReference? {
        return try {
            FirebaseStatus.getDatabase().getReference(DbNodes.INQUIRIES)
        } catch (_: Throwable) {
            null
        }
    }

    private fun parseInquiry(snapshot: DataSnapshot): InquiryModel? {
        val inquiry = try {
            snapshot.getValue(InquiryModel::class.java)
        } catch (_: Throwable) {
            null
        }
        if (inquiry != null && inquiry.id.isBlank()) {
            inquiry.id = snapshot.key.orEmpty()
        }
        return inquiry
    }

    override fun createInquiry(model: InquiryModel, callback: (Boolean, String) -> Unit) {
        if (model.roomId.isBlank() || model.seekerId.isBlank() || model.ownerId.isBlank()) {
            callback(false, "Invalid inquiry details.")
            return
        }
        if (model.seekerId == model.ownerId) {
            callback(false, "You cannot inquire on your own room listing.")
            return
        }
        val ref = getInquiriesRef()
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
            callback(false, "Unable to generate inquiry id.")
            return
        }
        model.id = key
        model.status = InquiryStatus.PENDING
        model.ownerReply = ""
        model.createdAt = System.currentTimeMillis()
        try {
            ref.child(key).setValue(model)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(true, "Viewing request sent to owner.")
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }

    private fun queryInquiries(
        userId: String,
        invalidIdMessage: String,
        successMessage: String,
        matches: (InquiryModel) -> Boolean,
        callback: (Boolean, String, List<InquiryModel>) -> Unit
    ) {
        if (userId.isBlank()) {
            callback(false, invalidIdMessage, emptyList())
            return
        }
        val ref = getInquiriesRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE, emptyList())
            return
        }
        FirebaseStatus.readOnceWithTimeout(
            query = ref,
            onData = { snapshot ->
                val result = snapshot.children.mapNotNull { parseInquiry(it) }
                    .filter(matches)
                    .sortedByDescending { it.createdAt }
                callback(true, successMessage, result)
            },
            onFailure = { message ->
                callback(false, message, emptyList())
            }
        )
    }

    override fun getSentInquiries(
        seekerId: String,
        callback: (Boolean, String, List<InquiryModel>) -> Unit
    ) {
        queryInquiries(
            userId = seekerId,
            invalidIdMessage = "Invalid user id.",
            successMessage = "Sent inquiries loaded.",
            matches = { it.seekerId == seekerId },
            callback = callback
        )
    }

    override fun getReceivedInquiries(
        ownerId: String,
        callback: (Boolean, String, List<InquiryModel>) -> Unit
    ) {
        queryInquiries(
            userId = ownerId,
            invalidIdMessage = "Invalid owner id.",
            successMessage = "Received inquiries loaded.",
            matches = { it.ownerId == ownerId },
            callback = callback
        )
    }

    override fun respondToInquiry(
        id: String,
        status: String,
        ownerReply: String,
        callback: (Boolean, String) -> Unit
    ) {
        if (id.isBlank()) {
            callback(false, "Invalid inquiry id.")
            return
        }
        if (status != InquiryStatus.ACCEPTED && status != InquiryStatus.DECLINED) {
            callback(false, "Invalid inquiry response status.")
            return
        }
        val ref = getInquiriesRef()
        if (ref == null) {
            callback(false, FirebaseStatus.NOT_CONFIGURED_MESSAGE)
            return
        }
        val updates = mapOf<String, Any?>(
            "status" to status,
            "ownerReply" to ownerReply.trim()
        )
        try {
            ref.child(id).updateChildren(updates)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        callback(
                            true,
                            if (status == InquiryStatus.ACCEPTED) "Inquiry accepted." else "Inquiry declined."
                        )
                    } else {
                        callback(false, FirebaseStatus.readableError(task.exception))
                    }
                }
        } catch (t: Throwable) {
            callback(false, FirebaseStatus.readableError(t))
        }
    }
}
