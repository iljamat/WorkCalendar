package com.iljamat.workcalendar

import kotlin.test.*
import kotlinx.datetime.LocalDate
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class CalendarTest {
    private val shift = Shift("2026-12-31","08:00","17:00",60,12.0,1.0)
    @Test fun shifts() {
        assertEquals(480, shift.paidMinutes())
        assertEquals(96.0, shift.earnings())
        val night = shift.copy(start="22:00",end="06:00",breakMinutes=30,multiplier=1.5)
        assertEquals(135.0, night.earnings())
        assertEquals(0, shift.copy(end="08:10").paidMinutes())
        assertEquals(night, Json.decodeFromString<Shift>(Json.encodeToString(night)))
    }
    @Test fun calendar() {
        assertEquals(29,YearMonth.from(LocalDate(2024,2,1)).lengthOfMonth())
        val jan = YearMonth.from(LocalDate(2027,1,1))
        val shifts = listOf(shift,shift.copy(date="2027-01-01"))
        assertEquals(360,overtimeMinutesForMonth(shifts,jan,"week",8.0,10.0))
        assertEquals(60,overtimeMinutesForMonth(shifts,jan,"shift",7.0,40.0))
    }
}
