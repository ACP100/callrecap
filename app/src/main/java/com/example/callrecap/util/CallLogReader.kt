package com.example.callrecap.util

import android.content.Context
import android.provider.CallLog
import android.provider.ContactsContract
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import com.example.callrecap.data.local.CallLogEntity
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

// Grouping key, so +919876543210 and 09876543210 count as one person
fun normalizeNumber(number: String, countryIso: String): String =
    PhoneNumberUtils.formatNumberToE164(number, countryIso.uppercase(Locale.ROOT)) ?: number

fun deviceCountryIso(context: Context): String =
    context.getSystemService(TelephonyManager::class.java)?.simCountryIso
        ?.takeIf { it.isNotBlank() }
        ?: Locale.getDefault().country

class CallLogReader @Inject constructor(
    private val context: Context
) {

    fun newestCallTime(): Long = context.contentResolver.query(
        CallLog.Calls.CONTENT_URI,
        arrayOf(CallLog.Calls.DATE),
        null,
        null,
        "${CallLog.Calls.DATE} DESC"
    )?.use { if (it.moveToFirst()) it.getLong(0) else 0L } ?: 0L

    fun readCalls(sinceMillis: Long): List<CallLogEntity> {
        val callLogs = mutableListOf<CallLogEntity>()
        val calendar = Calendar.getInstance()
        val defaultCountry = deviceCountryIso(context)
        // One contact lookup per person, not per call
        val names = HashMap<String, String?>()

        val cursor = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            null,
            "${CallLog.Calls.DATE} > ?",
            arrayOf(sinceMillis.toString()),
            null
        )

        cursor?.use {
            val countryColumn = it.getColumnIndexOrThrow(CallLog.Calls.COUNTRY_ISO)
            val presentationColumn = it.getColumnIndexOrThrow(CallLog.Calls.NUMBER_PRESENTATION)

            while (it.moveToNext()) {
                val number = it.getString(it.getColumnIndexOrThrow(CallLog.Calls.NUMBER)).orEmpty()
                val type = it.getInt(it.getColumnIndexOrThrow(CallLog.Calls.TYPE))
                val dateMillis = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DATE))
                val duration = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DURATION))
                val isPrivate = number.isBlank() ||
                    it.getInt(presentationColumn) != CallLog.Calls.PRESENTATION_ALLOWED

                val normalized = when {
                    isPrivate -> ""
                    else -> normalizeNumber(number, it.getString(countryColumn).orEmpty().ifBlank { defaultCountry })
                }
                val name = when {
                    isPrivate -> "Private number"
                    normalized in names -> names[normalized]
                    else -> getContactName(number).also { found -> names[normalized] = found }
                }

                val date = Date(dateMillis)
                calendar.time = date

                callLogs.add(
                    CallLogEntity(
                        phoneNumber = number,
                        contactName = name,
                        callType = type,
                        callDate = date,
                        callDuration = duration,
                        year = calendar.get(Calendar.YEAR),
                        month = calendar.get(Calendar.MONTH) + 1,
                        dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH),
                        hour = calendar.get(Calendar.HOUR_OF_DAY),
                        timestamp = dateMillis,
                        normalizedNumber = normalized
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
