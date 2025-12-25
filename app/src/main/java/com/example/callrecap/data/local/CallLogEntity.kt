package com.example.callrecap.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "phone_number")
    val phoneNumber: String,

    @ColumnInfo(name = "contact_name")
    val contactName: String?,

    @ColumnInfo(name = "call_type")
    val callType: Int, // 1=Incoming, 2=Outgoing, 3=Missed

    @ColumnInfo(name = "call_date")
    val callDate: Date,

    @ColumnInfo(name = "call_duration")
    val callDuration: Long, // in seconds

    @ColumnInfo(name = "year")
    val year: Int,

    @ColumnInfo(name = "month")
    val month: Int,

    @ColumnInfo(name = "day_of_month")
    val dayOfMonth: Int,

    @ColumnInfo(name = "hour")
    val hour: Int,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = callDate.time

)