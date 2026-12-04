package com.betsson.interviewtest.data

import com.betsson.interviewtest.Bet
import com.betsson.interviewtest.domain.BetTypes

interface BetRepository {
    fun getBets(): List<Bet>
}

class NetworkBetRepository : BetRepository {
    override fun getBets(): List<Bet> {
        return listOf(
            Bet(BetTypes.WINNING_TEAM, 10, 20, "https://i.imgur.com/mx66SBD.jpeg"),
            Bet(BetTypes.TOTAL_SCORE, 2, 0, "https://i.imgur.com/VnPRqcv.jpeg"),
            Bet(BetTypes.PLAYER_PERFORMANCE, 5, 7, "https://i.imgur.com/Urpc00H.jpeg"),
            Bet(BetTypes.FIRST_GOAL_SCORER, 0, 80, "https://i.imgur.com/Wy94Tt7.jpeg"),
            Bet(BetTypes.NUMBER_OF_FOULS, 5, 49, "https://i.imgur.com/NMLpcKj.jpeg"),
            Bet(BetTypes.CORNER_KICKS, 3, 6, "https://i.imgur.com/TiJ8y5l.jpeg")
        )
    }
}
