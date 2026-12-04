package com.betsson.interviewtest.domain

import com.betsson.interviewtest.Bet

/**
 * Strategy interface for calculating the next state (sellIn and odds) of a [Bet].
 */
fun interface OddsUpdateStrategy {
    fun update(bet: Bet): Bet
}

object BetTypes {
    const val TOTAL_SCORE = "Total score"
    const val NUMBER_OF_FOULS = "Number of fouls"
    const val FIRST_GOAL_SCORER = "First goal scorer"
    const val WINNING_TEAM = "Winning team"
    const val PLAYER_PERFORMANCE = "Player performance"
    const val CORNER_KICKS = "Corner kicks"

    const val MIN_ODDS = 0
    const val MAX_ODDS = 50
}

/**
 * Standard bet strategy:
 * - sellIn decreases by 1 each cycle.
 * - odds decrease by 1 before expiration, and by 2 once sellIn < 0.
 * - odds never drop below 0.
 */
class StandardBetStrategy : OddsUpdateStrategy {
    override fun update(bet: Bet): Bet {
        val nextSellIn = bet.sellIn - 1
        val degradation = if (nextSellIn < 0) 2 else 1
        val nextOdds = if (bet.odds > BetTypes.MIN_ODDS) {
            (bet.odds - degradation).coerceAtLeast(BetTypes.MIN_ODDS)
        } else {
            bet.odds
        }
        return bet.copy(sellIn = nextSellIn, odds = nextOdds)
    }
}

/**
 * "Total score" strategy:
 * - sellIn decreases by 1 each cycle.
 * - odds increase by 1 before expiration, and by 2 once sellIn < 0.
 * - odds never exceed 50 (if under 50).
 */
class TotalScoreBetStrategy : OddsUpdateStrategy {
    override fun update(bet: Bet): Bet {
        val nextSellIn = bet.sellIn - 1
        val appreciation = if (nextSellIn < 0) 2 else 1
        val nextOdds = if (bet.odds < BetTypes.MAX_ODDS) {
            (bet.odds + appreciation).coerceAtMost(BetTypes.MAX_ODDS)
        } else {
            bet.odds
        }
        return bet.copy(sellIn = nextSellIn, odds = nextOdds)
    }
}

/**
 * "Number of fouls" strategy:
 * - sellIn decreases by 1 each cycle.
 * - odds increase by 1 when sellIn >= 11, by 2 when sellIn in 6..10, and by 3 when sellIn in 0..5.
 * - odds drop to 0 once sellIn < 0.
 * - odds never exceed 50.
 */
class NumberOfFoulsBetStrategy : OddsUpdateStrategy {
    override fun update(bet: Bet): Bet {
        val nextSellIn = bet.sellIn - 1
        if (nextSellIn < 0) {
            return bet.copy(sellIn = nextSellIn, odds = BetTypes.MIN_ODDS)
        }
        val increase = when {
            bet.sellIn < 6 -> 3
            bet.sellIn < 11 -> 2
            else -> 1
        }
        val nextOdds = if (bet.odds < BetTypes.MAX_ODDS) {
            (bet.odds + increase).coerceAtMost(BetTypes.MAX_ODDS)
        } else {
            bet.odds
        }
        return bet.copy(sellIn = nextSellIn, odds = nextOdds)
    }
}

/**
 * "First goal scorer" strategy:
 * - Legendary/fixed bet whose sellIn and odds never change.
 */
class FirstGoalScorerBetStrategy : OddsUpdateStrategy {
    override fun update(bet: Bet): Bet = bet.copy()
}

/**
 * Resolves the appropriate [OddsUpdateStrategy] for a given bet type and calculates updated odds.
 */
class OddsCalculator(
    private val strategies: Map<String, OddsUpdateStrategy> = mapOf(
        BetTypes.TOTAL_SCORE to TotalScoreBetStrategy(),
        BetTypes.NUMBER_OF_FOULS to NumberOfFoulsBetStrategy(),
        BetTypes.FIRST_GOAL_SCORER to FirstGoalScorerBetStrategy()
    ),
    private val defaultStrategy: OddsUpdateStrategy = StandardBetStrategy()
) {
    fun updateBet(bet: Bet): Bet {
        val strategy = strategies[bet.type] ?: defaultStrategy
        return strategy.update(bet)
    }

    fun updateOdds(bets: List<Bet>): List<Bet> {
        return bets.map { updateBet(it) }
    }
}
