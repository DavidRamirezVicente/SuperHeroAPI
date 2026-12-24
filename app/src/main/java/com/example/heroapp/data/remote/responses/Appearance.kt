package com.example.heroapp.data.remote.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Appearance(
    @SerialName("eye-color")
    val eyeColor: String? = null,
    val gender: String = "Unknown",
    @SerialName("hair-color")
    val hairColor: String? = null,
    val height: List<String> = emptyList(),
    val race: String? = null,
    val weight: List<String> = emptyList()
)
