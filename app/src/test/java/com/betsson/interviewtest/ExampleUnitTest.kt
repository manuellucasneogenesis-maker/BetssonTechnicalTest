package com.betsson.interviewtest

import com.betsson.interviewtest.data.BetRepository
import com.betsson.interviewtest.data.NetworkBetRepository
import com.betsson.interviewtest.domain.BetTypes
import com.betsson.interviewtest.domain.OddsCalculator
import com.betsson.interviewtest.ui.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    private val calculator = OddsCalculator()

    @Test
    fun `standard bet decreases sellIn and odds by 1 before expiration`() {
        val bet = Bet(BetTypes.WINNING_TEAM, sellIn = 10, odds = 20, image = "")
        val updated = calculator.updateBet(bet)

        assertEquals(9, updated.sellIn)
        assertEquals(19, updated.odds)
    }

    @Test
    fun `standard bet decreases odds by 2 after sellIn passes 0`() {
        val bet = Bet(BetTypes.PLAYER_PERFORMANCE, sellIn = 0, odds = 7, image = "")
        val updated = calculator.updateBet(bet)

        assertEquals(-1, updated.sellIn)
        assertEquals(5, updated.odds)
    }

    @Test
    fun `standard bet odds never drop below 0`() {
        val bet = Bet(BetTypes.CORNER_KICKS, sellIn = 0, odds = 1, image = "")
        val updated = calculator.updateBet(bet)

        assertEquals(-1, updated.sellIn)
        assertEquals(0, updated.odds)
    }

    @Test
    fun `total score increases odds by 1 before expiration and by 2 after expiration capped at 50`() {
        val beforeExpiry = Bet(BetTypes.TOTAL_SCORE, sellIn = 2, odds = 0, image = "")
        val updatedBefore = calculator.updateBet(beforeExpiry)
        assertEquals(1, updatedBefore.sellIn)
        assertEquals(1, updatedBefore.odds)

        val afterExpiry = Bet(BetTypes.TOTAL_SCORE, sellIn = 0, odds = 49, image = "")
        val updatedAfter = calculator.updateBet(afterExpiry)
        assertEquals(-1, updatedAfter.sellIn)
        assertEquals(50, updatedAfter.odds)
    }

    @Test
    fun `number of fouls increases by 1 when sellIn is 11 or more`() {
        val bet = Bet(BetTypes.NUMBER_OF_FOULS, sellIn = 12, odds = 20, image = "")
        val updated = calculator.updateBet(bet)

        assertEquals(11, updated.sellIn)
        assertEquals(21, updated.odds)
    }

    @Test
    fun `number of fouls increases by 2 when sellIn is between 6 and 10`() {
        val bet = Bet(BetTypes.NUMBER_OF_FOULS, sellIn = 10, odds = 20, image = "")
        val updated = calculator.updateBet(bet)

        assertEquals(9, updated.sellIn)
        assertEquals(22, updated.odds)
    }

    @Test
    fun `number of fouls increases by 3 when sellIn is between 1 and 5 capped at 50`() {
        val bet = Bet(BetTypes.NUMBER_OF_FOULS, sellIn = 5, odds = 49, image = "")
        val updated = calculator.updateBet(bet)

        assertEquals(4, updated.sellIn)
        assertEquals(50, updated.odds)
    }

    @Test
    fun `number of fouls drops odds to 0 when sellIn passes 0`() {
        val bet = Bet(BetTypes.NUMBER_OF_FOULS, sellIn = 0, odds = 35, image = "")
        val updated = calculator.updateBet(bet)

        assertEquals(-1, updated.sellIn)
        assertEquals(0, updated.odds)
    }

    @Test
    fun `first goal scorer never changes sellIn or odds`() {
        val bet = Bet(BetTypes.FIRST_GOAL_SCORER, sellIn = 0, odds = 80, image = "")
        val updated = calculator.updateBet(bet)

        assertEquals(0, updated.sellIn)
        assertEquals(80, updated.odds)
    }

    @Test
    fun `refactored OddsCalculator matches legacy algorithm over 30 update cycles`() {
        var refactoredBets = NetworkBetRepository().getBets()
        val legacyBets = NetworkBetRepository().getBets().map { it.copy() }

        repeat(30) { cycle ->
            refactoredBets = calculator.updateOdds(refactoredBets)
            runLegacyCalculateOdds(legacyBets)

            assertEquals("Mismatch at cycle $cycle", legacyBets, refactoredBets)
        }
    }

    @Test
    fun `MainViewModel loads bets sorted by sellIn ascending and maintains sort after updateOdds`() {
        val viewModel = MainViewModel(
            repository = object : BetRepository {
                override fun getBets(): List<Bet> = NetworkBetRepository().getBets()
            },
            oddsCalculator = calculator
        )

        val initial = viewModel.bets.value
        assertEquals(6, initial.size)
        assertTrue(initial.zipWithNext().all { (a, b) -> a.sellIn <= b.sellIn })
        assertEquals(BetTypes.FIRST_GOAL_SCORER, initial.first().type)
        assertEquals(BetTypes.WINNING_TEAM, initial.last().type)

        repeat(5) {
            viewModel.updateOdds()
            val current = viewModel.bets.value
            assertTrue(current.zipWithNext().all { (a, b) -> a.sellIn <= b.sellIn })
        }
    }

    private fun runLegacyCalculateOdds(bets: List<Bet>) {
        for (i in bets.indices) {
            if (bets[i].type != "Total score" && bets[i].type != "Number of fouls") {
                if (bets[i].odds > 0) {
                    if (bets[i].type != "First goal scorer") {
                        bets[i].odds = bets[i].odds - 1
                    }
                }
            } else {
                if (bets[i].odds < 50) {
                    bets[i].odds = bets[i].odds + 1

                    if (bets[i].type == "Number of fouls") {
                        if (bets[i].sellIn < 11) {
                            if (bets[i].odds < 50) {
                                bets[i].odds = bets[i].odds + 1
                            }
                        }

                        if (bets[i].sellIn < 6) {
                            if (bets[i].odds < 50) {
                                bets[i].odds = bets[i].odds + 1
                            }
                        }
                    }
                }
            }

            if (bets[i].type != "First goal scorer") {
                bets[i].sellIn = bets[i].sellIn - 1
            }

            if (bets[i].sellIn < 0) {
                if (bets[i].type != "Total score") {
                    if (bets[i].type != "Number of fouls") {
                        if (bets[i].odds > 0) {
                            if (bets[i].type != "First goal scorer") {
                                bets[i].odds = bets[i].odds - 1
                            }
                        }
                    } else {
                        bets[i].odds = bets[i].odds - bets[i].odds
                    }
                } else {
                    if (bets[i].odds < 50) {
                        bets[i].odds = bets[i].odds + 1
                    }
                }
            }
        }
    }
}
