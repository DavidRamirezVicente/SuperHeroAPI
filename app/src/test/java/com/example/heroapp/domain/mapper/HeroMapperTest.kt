package com.example.heroapp.domain.mapper

import com.example.heroapp.data.remote.responses.HeroResponse
import com.example.heroapp.data.remote.responses.StatsResponse
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HeroMapperTest {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    @Test
    fun decodeAndMap_successSearchResponse_resolvesCdnImageAndKebabFields() {
        val payload = """
            {
              "response": "success",
              "results-for": "batman",
              "results": [
                {
                  "id": "69",
                  "name": "Batman",
                  "powerstats": {
                    "intelligence": "81",
                    "strength": "40",
                    "speed": "29",
                    "durability": "55",
                    "power": "63",
                    "combat": "90"
                  },
                  "biography": {
                    "full-name": "Terry McGinnis",
                    "alter-egos": "No alter egos found.",
                    "aliases": ["Batman II"],
                    "place-of-birth": "Gotham City",
                    "first-appearance": "Batman Beyond #1",
                    "publisher": "DC Comics",
                    "alignment": "good"
                  },
                  "appearance": {
                    "gender": "Male",
                    "race": "Human",
                    "height": ["5'10", "178 cm"],
                    "weight": ["170 lb", "77 kg"],
                    "eye-color": "Blue",
                    "hair-color": "Black"
                  },
                  "work": { "occupation": "-", "base": "Gotham" },
                  "connections": { "group-affiliation": "Justice League", "relatives": "Bruce Wayne" },
                  "image": { "url": "https://www.superherodb.com/pictures2/portraits/10/100/10441.jpg" }
                }
              ]
            }
        """.trimIndent()

        val response = json.decodeFromString<HeroResponse>(payload)
        val hero = HeroMapper.buildFrom(response.heroList!!.single())

        assertEquals("69", hero.id)
        assertEquals("Batman", hero.name)
        assertEquals("Blue", hero.appearance.eyeColor)
        assertEquals("Black", hero.appearance.hairColor)
        assertEquals(
            "https://cdn.jsdelivr.net/gh/akabab/superhero-api@0.3.0/api/images/md/69-batman.jpg",
            hero.image
        )
        assertEquals(90, hero.powerstats.valueFor("Combat"))
    }

    @Test
    fun decode_errorSearchResponse_doesNotThrow() {
        val payload = """{"response":"error","error":"character with given name not found"}"""
        val response = json.decodeFromString<HeroResponse>(payload)

        assertEquals("error", response.response)
        assertTrue(response.heroList.isNullOrEmpty())
        assertEquals("character with given name not found", response.error)
    }

    @Test
    fun mapPowerStats_copiesAllFields() {
        val mapped = HeroMapper.mapPowerStats(
            StatsResponse(
                response = "success",
                id = "69",
                name = "Batman",
                combat = "90",
                durability = "55",
                intelligence = "81",
                power = "63",
                speed = "29",
                strength = "40"
            )
        )
        assertEquals("90", mapped.combat)
        assertEquals("81", mapped.intelligence)
        assertEquals("40", mapped.strength)
    }
}
