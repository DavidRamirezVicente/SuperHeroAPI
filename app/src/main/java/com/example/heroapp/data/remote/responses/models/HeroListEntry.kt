package com.example.heroapp.data.remote.responses.models

import androidx.compose.runtime.Immutable

@Immutable
data class HeroListEntry(
    val heroName: String,
    val id: String,
    val imageUrl: String
)
