package com.example.heroapp.heroList

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.heroapp.data.remote.responses.models.HeroListEntry
import com.example.heroapp.repository.HeroRepository
import com.example.heroapp.util.DominantColorExtractor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class HeroListViewModel @Inject constructor(
    private val repository: HeroRepository
) : ViewModel() {

    var heroList by mutableStateOf<List<HeroListEntry>>(emptyList())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var lastQuery by mutableStateOf("a")
        private set

    private val _dominantColors = mutableStateMapOf<String, Color>()
    val dominantColors: Map<String, Color> get() = _dominantColors

    private var searchJob: Job? = null

    init {
        loadHeroList("a")
    }

    fun loadHeroList(heroName: String) {
        val query = heroName.trim()
        if (query.isEmpty()) return

        lastQuery = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            isLoading = true
            errorMessage = null

            val result = repository.getHeroesList(query)
            result.onSuccess { heroes ->
                heroList = heroes.map { hero ->
                    HeroListEntry(
                        heroName = hero.name,
                        id = hero.id,
                        imageUrl = hero.image
                    )
                }
            }.onFailure { exception ->
                Timber.tag("HeroListViewModel").e(exception, "Error loading hero list")
                errorMessage = exception.localizedMessage ?: "Error loading heroes"
            }

            isLoading = false
        }
    }

    fun retry() {
        loadHeroList(lastQuery)
    }

    fun extractDominantColor(heroId: String, bitmap: Bitmap) {
        if (_dominantColors.containsKey(heroId)) return
        viewModelScope.launch {
            DominantColorExtractor.extract(bitmap)?.let { color ->
                _dominantColors[heroId] = color
            }
        }
    }
}
