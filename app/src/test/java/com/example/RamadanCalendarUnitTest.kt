package com.example

import com.example.core.data.DistrictRegistry
import com.example.core.data.RamadanCalendarRegistry
import com.example.core.data.RamadanTimeFormatter
import com.example.core.solar.AsrMethod
import com.example.core.solar.CalculationStandard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RamadanCalendarUnitTest {

    @Test
    fun districtRegistryHas64DistrictsWithNoakhaliFirst() {
        assertEquals(64, DistrictRegistry.all.size)
        assertEquals("noakhali", DistrictRegistry.defaultDistrict.id)
        assertTrue(DistrictRegistry.defaultDistrict.isPrimaryDefault)
    }

    @Test
    fun dhakaMatchesOfficialIslamicFoundation1448Anchors() {
        val dhaka = DistrictRegistry.findById("dhaka")
        val schedule = RamadanCalendarRegistry.buildSchedule(
            district = dhaka,
            asrMethod = AsrMethod.HANAFI,
            standard = CalculationStandard.ISLAMIC_FOUNDATION_BD
        )

        val day1 = schedule.first()
        assertEquals(9, day1.dayOfMonth)
        assertEquals("5:18 AM", RamadanTimeFormatter.formatMinutes12h(day1.times.sehriEndMin))
        assertEquals("5:21 AM", RamadanTimeFormatter.formatMinutes12h(day1.times.fajrMin))
        assertEquals("5:52 PM", RamadanTimeFormatter.formatMinutes12h(day1.times.iftarMin))

        val day30 = schedule.last()
        assertEquals(10, day30.dayOfMonth)
        assertEquals("4:57 AM", RamadanTimeFormatter.formatMinutes12h(day30.times.sehriEndMin))
        assertEquals("5:00 AM", RamadanTimeFormatter.formatMinutes12h(day30.times.fajrMin))
        assertEquals("6:07 PM", RamadanTimeFormatter.formatMinutes12h(day30.times.iftarMin))

        println("IFB Dhaka Day 1 (Feb 9): Sehri=${RamadanTimeFormatter.formatMinutes12h(day1.times.sehriEndMin)}, Fajr=${RamadanTimeFormatter.formatMinutes12h(day1.times.fajrMin)}, Iftar=${RamadanTimeFormatter.formatMinutes12h(day1.times.iftarMin)}")
        println("IFB Dhaka Day 30 (Mar 10): Sehri=${RamadanTimeFormatter.formatMinutes12h(day30.times.sehriEndMin)}, Fajr=${RamadanTimeFormatter.formatMinutes12h(day30.times.fajrMin)}, Iftar=${RamadanTimeFormatter.formatMinutes12h(day30.times.iftarMin)}")
    }

    @Test
    fun noakhaliAppliesIfbStandardAndIsEarlierThanDhaka() {
        val noakhali = DistrictRegistry.findById("noakhali")
        val dhaka = DistrictRegistry.findById("dhaka")
        val nDay1 = RamadanCalendarRegistry.buildSchedule(noakhali).first()
        val dDay1 = RamadanCalendarRegistry.buildSchedule(dhaka).first()

        assertTrue("Fajr Azan should be +3m after Sehri end", nDay1.times.fajrMin - nDay1.times.sehriEndMin == 3)
        assertTrue("Noakhali Iftar should be earlier than Dhaka", dDay1.times.iftarMin > nDay1.times.iftarMin)
        println("IFB Noakhali Day 1 (Feb 9): Sehri=${RamadanTimeFormatter.formatMinutes12h(nDay1.times.sehriEndMin)}, Fajr=${RamadanTimeFormatter.formatMinutes12h(nDay1.times.fajrMin)}, Iftar=${RamadanTimeFormatter.formatMinutes12h(nDay1.times.iftarMin)}")
    }

    @Test
    fun scheduleGenerates30DaysWithOddLastTenNights() {
        val schedule = RamadanCalendarRegistry.buildSchedule(DistrictRegistry.defaultDistrict)
        assertEquals(30, schedule.size)
        val oddLastTen = schedule.filter { it.isOddLastTenNight }.map { it.ramadanNumber }
        assertEquals(listOf(21, 23, 25, 27, 29), oddLastTen)
    }

    @Test
    fun all64DistrictIdsAreUniqueAndSearchableByAliasesAndBengali() {
        assertEquals(64, DistrictRegistry.all.map { it.id }.toSet().size)
        assertEquals("chattogram", DistrictRegistry.search("Chittagong").first().id)
        assertEquals("cumilla", DistrictRegistry.search("Comilla").first().id)
        assertEquals("barishal", DistrictRegistry.search("Barisal").first().id)
        assertEquals("bogura", DistrictRegistry.search("Bogra").first().id)
        assertEquals("jashore", DistrictRegistry.search("Jessore").first().id)
        assertEquals("coxsbazar", DistrictRegistry.search("Coxs Bazar").first().id)
        assertEquals("lakshmipur", DistrictRegistry.search("Laxmipur").first().id)
        assertEquals("brahmanbaria", DistrictRegistry.search("B.Baria").first().id)

        // Decomposed Bengali য+় must match precomposed য়
        val decomposedNoakhali = "নো\u09AF\u09BCাখালী"
        assertEquals("noakhali", DistrictRegistry.search(decomposedNoakhali).first().id)

        // Decomposed Bengali ড+় must match বগুড়া
        val decomposedBogura = "বগু\u09A1\u09BCা"
        assertEquals("bogura", DistrictRegistry.search(decomposedBogura).first().id)

        // Searching while another division chip is active still finds the district
        val sylhetWhileDhakaSelected = DistrictRegistry.search(
            query = "Sylhet",
            division = com.example.core.data.BdDivision.DHAKA
        )
        assertEquals("sylhet", sylhetWhileDhakaSelected.first().id)
    }
}
