package com.example.heroapp.favoriteHeroes

import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.heroapp.data.room.FavoriteHero
import com.example.heroapp.repository.HeroRepository
import com.example.heroapp.util.DominantColorExtractor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoriteHeroViewModel @Inject constructor(
    repository: HeroRepository
) : ViewModel() {

    val allFavoriteHeroes: StateFlow<List<FavoriteHero>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _dominantColors = mutableStateMapOf<String, Color>()
    val dominantColors: Map<String, Color> get() = _dominantColors

    fun extractDominantColor(heroId: String, bitmap: Bitmap) {
        if (_dominantColors.containsKey(heroId)) return
        viewModelScope.launch {
            DominantColorExtractor.extract(bitmap)?.let { color ->
                _dominantColors[heroId] = color
            }
        }
    }
}
