package com.example.heroapp.domain.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class PowerStats(
    val combat: String = "0",
    val durability: String = "0",
    val intelligence: String = "0",
    val power: String = "0",
    val speed: String = "0",
    val strength: String = "0"
) {
    fun valueFor(category: String): Int {
        val raw = when (category) {
            "Combat" -> combat
            "Durability" -> durability
            "Intelligence" -> intelligence
            "Power" -> power
            "Speed" -> speed
            "Strength" -> strength
            else -> return 0
        }
        return raw.toIntOrNull()?.coerceIn(0, 100) ?: 0
    }
}
