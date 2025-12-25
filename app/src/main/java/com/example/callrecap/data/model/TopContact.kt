//package com.example.callrecap.data.model
//
//import androidx.room.ColumnInfo
//
//data class TopContact(
//    @ColumnInfo(name = "phone_number")
//    val phoneNumber: String,
//
//    @ColumnInfo(name = "contact_name")
//    val contactName: String? = null,
//
//    @ColumnInfo(name = "call_count")
//    val callCount: Int
//)

//
//package com.example.callrecap.data.model
//
//data class TopContact(
//    val name: String,           // This must match the query column name
//    val phoneNumber: String,
//    val callCount: Int,
//    val totalDuration: Long
//)


package com.example.callrecap.data.model

import androidx.room.ColumnInfo

//data class TopContact(
//    @ColumnInfo(name = "contact_name")
//    val name: String? = null,
//
//    @ColumnInfo(name = "phone_number")
//    val phoneNumber: String,
//
//    @ColumnInfo(name = "call_count")
//    val callCount: Int,
//
//    @ColumnInfo(name = "total_duration")
//    val totalDuration: Long? = null  // Make nullable since some queries don't have it
//)
//package com.example.callrecap.data.model

data class TopContact(
    val contact_name: String,
    val phone_number: String,
    val call_count: Int,
    val total_duration: Long?
)