package com.example.heroapp.vsHero

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.heroapp.R
import com.example.heroapp.data.room.FavoriteHero
import com.example.heroapp.domain.VSActions
import com.example.heroapp.domain.VSStates
import com.example.heroapp.repository.HeroRepository
import com.example.heroapp.repository.VSRepository
import com.example.heroapp.util.HeroParse
import com.example.heroapp.util.StateMachine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class VsViewModel @Inject constructor(
    private val vsRepository: VSRepository,
    heroRepository: HeroRepository,
    private val stateMachine: StateMachine
) : ViewModel() {

    val state: StateFlow<VSStates> = stateMachine.state
        .stateIn(viewModelScope, SharingStarted.Lazily, VSStates.NoActiveMatch)

    val allFavoriteHeroes: StateFlow<List<FavoriteHero>> = heroRepository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _isRollEnabled = MutableStateFlow(true)
    val isRollEnabled: StateFlow<Boolean> = _isRollEnabled.asStateFlow()

    private val _diceResult = MutableStateFlow(0)
    val diceResult: StateFlow<Int> = _diceResult.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun startMatch() = dispatch(VSActions.Begin)

    fun onCellSelect(slotId: Int?) = dispatch(VSActions.SearchParticipant(slotId))

    fun selectParticipant(hero: FavoriteHero, slotId: Int?) = dispatch(VSActions.SelectParticipant(hero, slotId))

    fun cancelSearch() = dispatch(VSActions.CancelSearch)

    fun startFight() {
        _errorMessage.value = null
        dispatch(VSActions.StartBattle)
    }

    fun returnToStart() {
        _diceResult.value = 0
        _errorMessage.value = null
        _isRollEnabled.value = true
        dispatch(VSActions.Return)
    }

    fun rollDice() {
        if (!_isRollEnabled.value) return
        val currentState = state.value as? VSStates.RollingDice ?: return

        val rolled = (1..6).random()
        _diceResult.value = rolled
        _isRollEnabled.value = false
        _errorMessage.value = null

        viewModelScope.launch {
            try {
                val category = getPowerStat(rolled)
                val firstDeferred = async { vsRepository.getHeroPowerStats(currentState.firstContestant.id) }
                val secondDeferred = async { vsRepository.getHeroPowerStats(currentState.secondContestant.id) }

                val firstResult = firstDeferred.await()
                val secondResult = secondDeferred.await()

                if (firstResult.isFailure || secondResult.isFailure) {
                    val cause = firstResult.exceptionOrNull() ?: secondResult.exceptionOrNull()
                    Timber.tag("VsViewModel").e(cause, "Error loading powerstats")
                    _errorMessage.value = "Couldn't load hero stats. Tap the dice to try again."
                    return@launch
                }

                val firstHeroStat = firstResult.getOrThrow().valueFor(category)
                val secondHeroStat = secondResult.getOrThrow().valueFor(category)

                // Let the user briefly see the rolled stat and dice face before advancing.
                delay(700L)
                stateMachine.dispatch(
                    VSActions.SetRoundResult(
                        category = HeroParse.parseStatToIcon(category),
                        statValue1 = firstHeroStat,
                        statValue2 = secondHeroStat
                    )
                )
            } finally {
                _isRollEnabled.value = true
            }
        }
    }

    fun getPowerStat(result: Int): String {
        return when (result) {
            1 -> "Combat"
            2 -> "Durability"
            3 -> "Intelligence"
            4 -> "Power"
            5 -> "Speed"
            6 -> "Strength"
            else -> "Tap the dice!"
        }
    }

    fun imageResource(result: Int): Int {
        return when (result) {
            1 -> R.drawable.dice_1
            2 -> R.drawable.dice_2
            3 -> R.drawable.dice_3
            4 -> R.drawable.dice_4
            5 -> R.drawable.dice_5
            else -> R.drawable.dice_6
        }
    }

    private fun dispatch(action: VSActions) {
        viewModelScope.launch {
            stateMachine.dispatch(action)
        }
    }
}
