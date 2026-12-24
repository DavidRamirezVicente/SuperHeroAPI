package com.example.heroapp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PowerStatsTest {

    private val stats = PowerStats(
        combat = "90",
        durability = "null",
        intelligence = "120",
        power = "-5",
        speed = "-",
        strength = ""
    )

    @Test
    fun valueFor_parsesAndClampsStatsSafely() {
        assertEquals(90, stats.valueFor("Combat"))
        assertEquals(0, stats.valueFor("Durability"))
        assertEquals(100, stats.valueFor("Intelligence"))
        assertEquals(0, stats.valueFor("Power"))
        assertEquals(0, stats.valueFor("Speed"))
        assertEquals(0, stats.valueFor("Strength"))
        assertEquals(0, stats.valueFor("Unknown"))
    }
}
