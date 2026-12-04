package com.betsson.interviewtest.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.betsson.interviewtest.Bet
import com.betsson.interviewtest.data.BetRepository
import com.betsson.interviewtest.data.NetworkBetRepository
import com.betsson.interviewtest.domain.OddsCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel(
    private val repository: BetRepository = NetworkBetRepository(),
    private val oddsCalculator: OddsCalculator = OddsCalculator()
) : ViewModel() {

    private val _bets = MutableStateFlow<List<Bet>>(emptyList())
    val bets: StateFlow<List<Bet>> = _bets.asStateFlow()

    init {
        loadBets()
    }

    fun loadBets() {
        _bets.value = repository.getBets().sortedBy { it.sellIn }
    }

    fun updateOdds() {
        _bets.value = oddsCalculator.updateOdds(_bets.value).sortedBy { it.sellIn }
    }

    class Factory(
        private val repository: BetRepository = NetworkBetRepository(),
        private val oddsCalculator: OddsCalculator = OddsCalculator()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                return MainViewModel(repository, oddsCalculator) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
