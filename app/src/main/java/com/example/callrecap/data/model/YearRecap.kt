package com.example.callrecap.data.model

import com.example.callrecap.data.local.HourData
import com.example.callrecap.data.local.MonthData

data class YearRecap(
    val year: Int,
    val totalCalls: Int,
    val totalDuration: Long,
    val incomingCalls: Int,
    val outgoingCalls: Int,
    val missedCalls: Int,
    val totalUniqueContacts: Int,
    val topContactsOverall: List<TopContact>,
    val topCalledContacts: List<TopContact>,
    val topReceivedContacts: List<TopContact>,
    val topCallers: List<TopContact>,  // Added this line
    val longestCallDuration: Long,
    val busiestHour: Int?,
    val busiestMonth: Int?,
    val totalHoursTalked: Long,
    val differentPeopleCalled: Int,
    val differentPeopleCalledYou: Int,
    val busiestDay: String = "Unknown",
    val busiestDayCallCount: Int = 0,
    val longestCallContact: String = "Unknown",
    val conversations: Int = 0,
    val callsByMonth: List<MonthData> = emptyList(),
    val callsByHour: List<HourData> = emptyList(),
    val earliestYear: Int = year
)