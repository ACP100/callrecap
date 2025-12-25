

package com.example.callrecap.data.model


data class TopContact(
    val contact_name: String,
    val phone_number: String,
    val call_count: Int,
    val total_duration: Long?
)