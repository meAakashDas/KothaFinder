package com.example.kothafinder.repository

import com.example.kothafinder.model.InquiryModel

interface InquiryRepo {
    fun createInquiry(model: InquiryModel, callback: (Boolean, String) -> Unit)
    fun getSentInquiries(seekerId: String, callback: (Boolean, String, List<InquiryModel>) -> Unit)
    fun getReceivedInquiries(ownerId: String, callback: (Boolean, String, List<InquiryModel>) -> Unit)
    fun respondToInquiry(id: String, status: String, ownerReply: String, callback: (Boolean, String) -> Unit)
}
