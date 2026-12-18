package com.example

import com.example.core.config.AppVersionRegistry
import com.example.core.data.DistrictRegistry
import com.example.core.data.RamadanCalendarRegistry
import com.example.core.data.RamadanTimeFormatter
import com.example.core.solar.CountdownEngine
import com.example.core.solar.HeroCountdownMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class CountdownEngineUnitTest {

    private val noakhali = DistrictRegistry.findById("noakhali")
    private val schedule = RamadanCalendarRegistry.buildSchedule(noakhali)
    private val tz = AppVersionRegistry.bangladeshTimeZone

    private fun bstMillis(year: Int, monthZeroBased: Int, day: Int, hour24: Int, minute: Int): Long =
        Calendar.getInstance(tz).apply {
            clear()
            set(year, monthZeroBased, day, hour24, minute, 0)
        }.timeInMillis

    @Test
    fun earlyMorningBeforeSehriShowsSehriCountdownAndSeparateIftarCountdown() {
        val now = bstMillis(2027, Calendar.FEBRUARY, 9, 3, 15) // Day 1, 3:15 AM BST
        val snap = CountdownEngine.compute(now, noakhali, schedule)
        assertEquals(HeroCountdownMode.UNTIL_SEHRI_END, snap.mode)
        assertTrue(snap.isSehriNext)
        // Noakhali Day 1 Sehri = 5:15 AM -> 2h 00m 00s left
        assertEquals("02:00:00", snap.sehriCountdownLabel)
        // Noakhali Day 1 Iftar = 5:50 PM -> 14h 35m 00s left
        assertEquals("14:35:00", snap.iftarCountdownLabel)
        assertEquals(snap.sehriCountdownSeconds, snap.countdownSeconds)
        assertTrue(snap.progressFraction in 0.1f..0.99f)
    }

    @Test
    fun daytimeFastingHoursShowsIftarCountdownAndTomorrowsSehri() {
        val now = bstMillis(2027, Calendar.FEBRUARY, 9, 12, 0) // Day 1, 12:00 PM BST
        val snap = CountdownEngine.compute(now, noakhali, schedule)
        assertEquals(HeroCountdownMode.UNTIL_IFTAR, snap.mode)
        assertFalse(snap.isSehriNext)
        assertTrue(snap.isCurrentlyRamadan)
        assertEquals(0L, snap.daysRemaining)
        assertEquals("Ramadan Day 1", snap.badgeEn)
        assertEquals("১ রমজান", snap.badgeBn)
        assertEquals("ইফতার হতে বাকি", snap.titleBn)
        // Noakhali Day 1 Iftar = 5:50 PM -> 5h 50m 00s left
        assertEquals("05:50:00", snap.iftarCountdownLabel)
        assertEquals(snap.iftarCountdownSeconds, snap.countdownSeconds)
        // Next Sehri is tomorrow morning (~17h+ away)
        assertTrue(snap.sehriCountdownSeconds > 16 * 3600L)
        assertTrue(snap.progressFraction in 0.4f..0.7f)
    }

    @Test
    fun afterIftarNightWindowSwitchesToNextDaySehriCountdownWithSmoothProgress() {
        val now = bstMillis(2027, Calendar.FEBRUARY, 9, 20, 0) // Day 1, 8:00 PM BST
        val snap = CountdownEngine.compute(now, noakhali, schedule)
        assertEquals(HeroCountdownMode.UNTIL_SEHRI_END, snap.mode)
        assertTrue(snap.isSehriNext)
        assertEquals(2, snap.activeDay.ramadanNumber)
        assertTrue(snap.progressFraction in 0.05f..0.5f)
        // Next Iftar is tomorrow evening (~21h+ away)
        assertTrue(snap.iftarCountdownSeconds > 20 * 3600L)
    }

    @Test
    fun taraweehNightBeforeDay1ShowsFirstSehriCountdown() {
        val now = bstMillis(2027, Calendar.FEBRUARY, 8, 21, 0) // Eve of 1 Ramadan, 9:00 PM BST
        val snap = CountdownEngine.compute(now, noakhali, schedule)
        assertEquals(HeroCountdownMode.UNTIL_SEHRI_END, snap.mode)
        assertTrue(snap.isSehriNext)
        assertEquals(1, snap.activeDay.ramadanNumber)
        assertEquals("08:15:00", snap.sehriCountdownLabel)
    }

    @Test
    fun afterDay30IftarSwitchesToEidMubarak() {
        val now = bstMillis(2027, Calendar.MARCH, 10, 20, 0) // Day 30 after Iftar
        val snap = CountdownEngine.compute(now, noakhali, schedule)
        assertEquals(HeroCountdownMode.POST_RAMADAN, snap.mode)
        assertEquals("Eid Mubarak", snap.badgeEn)
    }

    @Test
    fun preRamadanHasSeparatePositiveCountdowns() {
        val now = bstMillis(2026, Calendar.DECEMBER, 18, 22, 0)
        val snap = CountdownEngine.compute(now, noakhali, schedule)
        assertEquals(HeroCountdownMode.PRE_RAMADAN, snap.mode)
        assertTrue(snap.daysRemaining > 40)
        assertTrue(snap.sehriCountdownSeconds > 0)
        assertTrue(snap.iftarCountdownSeconds > 0)
        println("Pre-Ramadan live -> Sehri=${RamadanTimeFormatter.formatCountdown(snap.sehriCountdownSeconds)}, Iftar=${RamadanTimeFormatter.formatCountdown(snap.iftarCountdownSeconds)}, Days=${snap.daysRemaining}")
    }
}
