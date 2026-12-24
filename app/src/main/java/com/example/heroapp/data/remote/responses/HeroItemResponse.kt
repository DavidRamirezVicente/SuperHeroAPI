package com.example.heroapp.data.remote.responses

import com.example.heroapp.domain.model.PowerStats
import kotlinx.serialization.Serializable

@Serializable
data class HeroItemResponse(
    val appearance: Appearance = Appearance(),
    val biography: Biography = Biography(),
    val connections: Connections = Connections(),
    val id: String = "",
    val image: Image = Image(),
    val name: String = "",
    val powerstats: PowerStats = PowerStats(),
    val work: Work = Work(),
    val response: String? = null,
    val error: String? = null
)
