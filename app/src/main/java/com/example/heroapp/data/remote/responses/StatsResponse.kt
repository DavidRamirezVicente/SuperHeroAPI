package com.example.heroapp.data.remote.responses

import kotlinx.serialization.Serializable

@Serializable
data class StatsResponse(
    val combat: String = "0",
    val durability: String = "0",
    val id: String = "",
    val intelligence: String = "0",
    val name: String = "",
    val power: String = "0",
    val response: String = "",
    val speed: String = "0",
    val strength: String = "0",
    val error: String? = null
)
