package com.example.heroapp.heroDetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.heroapp.data.room.FavoriteHero
import com.example.heroapp.domain.model.Hero
import com.example.heroapp.repository.HeroRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HeroDetailUiState {
    data object Loading : HeroDetailUiState
    data class Success(val hero: Hero) : HeroDetailUiState
    data class Error(val message: String) : HeroDetailUiState
}

@HiltViewModel
class HeroDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: HeroRepository
) : ViewModel() {

    val heroId: String = savedStateHandle.get<String>("heroId").orEmpty()

    private val _uiState = MutableStateFlow<HeroDetailUiState>(HeroDetailUiState.Loading)
    val uiState: StateFlow<HeroDetailUiState> = _uiState.asStateFlow()

    val isFavorite: StateFlow<Boolean> = repository.allFavorites
        .map { favorites -> favorites.any { it.id == heroId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    init {
        loadHero()
    }

    fun loadHero() {
        if (heroId.isBlank()) {
            _uiState.value = HeroDetailUiState.Error("Invalid hero ID.")
            return
        }

        viewModelScope.launch {
            _uiState.value = HeroDetailUiState.Loading
            repository.getHeroeInfo(heroId)
                .onSuccess { hero ->
                    _uiState.value = HeroDetailUiState.Success(hero)
                }
                .onFailure { error ->
                    _uiState.value = HeroDetailUiState.Error(
                        error.localizedMessage ?: "Error fetching hero data. Please try again later."
                    )
                }
        }
    }

    fun toggleFavorite(hero: Hero) {
        viewModelScope.launch {
            if (isFavorite.value) {
                repository.delete(hero.id)
            } else {
                repository.save(FavoriteHero(hero.id, hero.name, hero.image))
            }
        }
    }
}
