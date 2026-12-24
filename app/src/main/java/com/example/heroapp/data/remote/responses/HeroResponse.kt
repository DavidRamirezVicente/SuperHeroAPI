package com.example.heroapp.data.remote.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HeroResponse(
    val response: String = "",
    @SerialName("results")
    val heroList: List<HeroItemResponse>? = null,
    @SerialName("results-for")
    val resultsFor: String? = null,
    val error: String? = null
)
