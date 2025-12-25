//
//
//
//// com/example/callrecap/util/CallLogReader.kt
//package com.example.callrecap.util
//
//import android.content.ContentResolver
//import android.content.Context
//import android.provider.CallLog
//import android.provider.ContactsContract
//import com.example.callrecap.data.local.CallLogEntity
//import java.util.Calendar
//import java.util.Date
//import javax.inject.Inject
//
//class CallLogReader @Inject constructor(
//    private val context: Context
//) {
//
//    fun readCallLogsForYear(year: Int): List<CallLogEntity> {
//        val callLogs = mutableListOf<CallLogEntity>()
//        val resolver: ContentResolver = context.contentResolver
//        val calendar = Calendar.getInstance()
//
//        calendar.set(year, Calendar.JANUARY, 1, 0, 0, 0)
//        val start = calendar.timeInMillis
//        calendar.set(year + 1, Calendar.JANUARY, 1, 0, 0, 0)
//        val end = calendar.timeInMillis
//
//        val cursor = resolver.query(
//            CallLog.Calls.CONTENT_URI,
//            null,
//            "${CallLog.Calls.DATE} BETWEEN ? AND ?",
//            arrayOf(start.toString(), end.toString()),
//            null
//        )
//
//        cursor?.use {
//            while (it.moveToNext()) {
//                val number = it.getString(it.getColumnIndexOrThrow(CallLog.Calls.NUMBER))
//                val type = it.getInt(it.getColumnIndexOrThrow(CallLog.Calls.TYPE))
//                val dateMillis = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DATE))
//                val duration = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DURATION))
//
//                val date = Date(dateMillis)
//                calendar.time = date
//
//                callLogs.add(
//                    CallLogEntity(
//                        phoneNumber = number,
//                        contactName = getContactName(number),
//                        callType = type,
//                        callDate = date,
//                        callDuration = duration,
//                        year = calendar.get(Calendar.YEAR),
//                        month = calendar.get(Calendar.MONTH) + 1,
//                        dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH),
//                        hour = calendar.get(Calendar.HOUR_OF_DAY)
//                    )
//                )
//            }
//        }
//        return callLogs
//    }
//
//    private fun getContactName(phoneNumber: String): String? {
//        val uri = ContactsContract.PhoneLookup.CONTENT_FILTER_URI
//            .buildUpon()
//            .appendPath(phoneNumber)
//            .build()
//
//        context.contentResolver.query(
//            uri,
//            arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME),
//            null,
//            null,
//            null
//        )?.use {
//            if (it.moveToFirst()) return it.getString(0)
//        }
//        return null
//    }
//}




package com.example.callrecap.util

import android.content.ContentResolver
import android.content.Context
import android.provider.CallLog
import android.provider.ContactsContract
import com.example.callrecap.data.local.CallLogEntity
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

class CallLogReader @Inject constructor(
    private val context: Context
) {

    fun readCallLogsForYear(year: Int): List<CallLogEntity> {
        val callLogs = mutableListOf<CallLogEntity>()
        val resolver: ContentResolver = context.contentResolver
        val calendar = Calendar.getInstance()

        calendar.set(year, Calendar.JANUARY, 1, 0, 0, 0)
        val start = calendar.timeInMillis
        calendar.set(year + 1, Calendar.JANUARY, 1, 0, 0, 0)
        val end = calendar.timeInMillis

        val cursor = resolver.query(
            CallLog.Calls.CONTENT_URI,
            null,
            "${CallLog.Calls.DATE} BETWEEN ? AND ?",
            arrayOf(start.toString(), end.toString()),
            null
        )

        cursor?.use {
            while (it.moveToNext()) {
                val number = it.getString(it.getColumnIndexOrThrow(CallLog.Calls.NUMBER))
                val type = it.getInt(it.getColumnIndexOrThrow(CallLog.Calls.TYPE))
                val dateMillis = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DATE))
                val duration = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DURATION))

                val date = Date(dateMillis)
                calendar.time = date

                callLogs.add(
                    CallLogEntity(
                        phoneNumber = number,
                        contactName = getContactName(number),
                        callType = type,
                        callDate = date,
                        callDuration = duration,
                        year = calendar.get(Calendar.YEAR),
                        month = calendar.get(Calendar.MONTH) + 1,
                        dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH),
                        hour = calendar.get(Calendar.HOUR_OF_DAY),
                        timestamp = dateMillis  // Added this line
                    )
                )
            }
        }
        return callLogs
    }

    private fun getContactName(phoneNumber: String): String? {
        val uri = ContactsContract.PhoneLookup.CONTENT_FILTER_URI
            .buildUpon()
            .appendPath(phoneNumber)
            .build()

        context.contentResolver.query(
            uri,
            arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME),
            null,
            null,
            null
        )?.use {
            if (it.moveToFirst()) return it.getString(0)
        }
        return null
    }
}