package com.example.kothafinder.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.kothafinder.model.InquiryModel
import com.example.kothafinder.repository.InquiryRepo

class InquiryViewModel(val repo: InquiryRepo) : ViewModel() {

    private val _sentInquiries = MutableLiveData<List<InquiryModel>>(emptyList())
    val sentInquiries: LiveData<List<InquiryModel>> get() = _sentInquiries

    private val _receivedInquiries = MutableLiveData<List<InquiryModel>>(emptyList())
    val receivedInquiries: LiveData<List<InquiryModel>> get() = _receivedInquiries

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> get() = _loading

    fun createInquiry(model: InquiryModel, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        repo.createInquiry(model) { success, message ->
            _loading.postValue(false)
            if (success) {
                val updated = listOf(model) + _sentInquiries.value.orEmpty()
                _sentInquiries.postValue(updated.sortedByDescending { it.createdAt })
            }
            callback(success, message)
        }
    }

    fun getSentInquiries(
        seekerId: String,
        callback: ((Boolean, String, List<InquiryModel>) -> Unit)? = null
    ) {
        _loading.postValue(true)
        repo.getSentInquiries(seekerId) { success, message, list ->
            _loading.postValue(false)
            _sentInquiries.postValue(if (success) list else emptyList())
            callback?.invoke(success, message, list)
        }
    }

    fun getReceivedInquiries(
        ownerId: String,
        callback: ((Boolean, String, List<InquiryModel>) -> Unit)? = null
    ) {
        _loading.postValue(true)
        repo.getReceivedInquiries(ownerId) { success, message, list ->
            _loading.postValue(false)
            _receivedInquiries.postValue(if (success) list else emptyList())
            callback?.invoke(success, message, list)
        }
    }

    fun respondToInquiry(
        id: String,
        status: String,
        ownerReply: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        repo.respondToInquiry(id, status, ownerReply) { success, message ->
            _loading.postValue(false)
            if (success) {
                val trimmedReply = ownerReply.trim()
                _receivedInquiries.postValue(
                    _receivedInquiries.value.orEmpty().map {
                        if (it.id == id) it.copy(status = status, ownerReply = trimmedReply) else it
                    }
                )
                _sentInquiries.postValue(
                    _sentInquiries.value.orEmpty().map {
                        if (it.id == id) it.copy(status = status, ownerReply = trimmedReply) else it
                    }
                )
            }
            callback(success, message)
        }
    }
}
