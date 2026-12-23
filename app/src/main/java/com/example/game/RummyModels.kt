package com.example.game

import androidx.compose.runtime.Immutable

enum class Suit(val symbol: String, val isRed: Boolean, val sortOrder: Int) {
    SPADES("♠", false, 0),
    HEARTS("♥", true, 1),
    CLUBS("♣", false, 2),
    DIAMONDS("♦", true, 3),
    JOKER("★", false, 4)
}

enum class Rank(val value: Int, val shortLabel: String, val pointValue: Int) {
    ACE(1, "A", 10),
    TWO(2, "2", 2),
    THREE(3, "3", 3),
    FOUR(4, "4", 4),
    FIVE(5, "5", 5),
    SIX(6, "6", 6),
    SEVEN(7, "7", 7),
    EIGHT(8, "8", 8),
    NINE(9, "9", 9),
    TEN(10, "10", 10),
    JACK(11, "J", 10),
    QUEEN(12, "Q", 10),
    KING(13, "K", 10),
    JOKER(0, "JK", 0);

    companion object {
        val standardRanks: List<Rank> = entries.filter { it != JOKER }
    }
}

@Immutable
data class PlayingCard(
    val id: Int,
    val suit: Suit,
    val rank: Rank,
    val deckIndex: Int
) {
    val isPrintedJoker: Boolean
        get() = suit == Suit.JOKER || rank == Rank.JOKER

    fun displayText(): String {
        return if (isPrintedJoker) "JOKER" else "${rank.shortLabel}${suit.symbol}"
    }
}

enum class MeldType {
    PURE_SEQUENCE,
    IMPURE_SEQUENCE,
    SET,
    INVALID
}

@Immutable
data class MeldEvaluation(
    val type: MeldType,
    val cards: List<PlayingCard>,
    val deadwoodPoints: Int,
    val reason: String
)

@Immutable
data class HandEvaluation(
    val groups: List<MeldEvaluation>,
    val pureSequenceCount: Int,
    val totalSequenceCount: Int,
    val isValidDeclaration: Boolean,
    val scorePoints: Int,
    val summaryMessage: String
)

enum class PlayerRoundStatus {
    PLAYING,
    FIRST_DROP,
    MIDDLE_DROP,
    WON_ROUND,
    LOST_SHOW,
    WRONG_SHOW,
    ELIMINATED
}

@Immutable
data class RummyPlayer(
    val id: Int,
    val name: String,
    val initials: String,
    val isHuman: Boolean,
    val accentHexIndex: Int,
    val totalPoolPoints: Int = 0,
    val isEliminated: Boolean = false,
    val roundStatus: PlayerRoundStatus = PlayerRoundStatus.PLAYING,
    val lastRoundPoints: Int = 0,
    val turnsTakenInRound: Int = 0,
    val groups: List<List<PlayingCard>> = emptyList(),
    val winningEval: HandEvaluation? = null
) {
    val handSize: Int
        get() = groups.sumOf { it.size }

    val allCards: List<PlayingCard>
        get() = groups.flatten()
}

@Immutable
data class RoundEntry(
    val playerId: Int,
    val playerName: String,
    val pointsAdded: Int,
    val cumulativeTotal: Int,
    val status: PlayerRoundStatus,
    val newlyEliminated: Boolean
)

@Immutable
data class RoundRecord(
    val roundNumber: Int,
    val winnerName: String,
    val isManualEntry: Boolean,
    val note: String,
    val entries: List<RoundEntry>
)

enum class GamePhase {
    WAITING_FOR_DRAW,
    WAITING_FOR_DISCARD,
    AI_TURN,
    ROUND_SUMMARY,
    CHAMPIONSHIP_OVER
}

enum class MainDestination {
    LOBBY,
    TABLE,
    SCOREBOARD,
    RULES
}

@Immutable
data class TableActionLog(
    val actorName: String,
    val message: String,
    val cardLabel: String? = null
)

@Immutable
data class RummyConfig(
    val playerCount: Int = 6,
    val poolLimit: Int = 249,
    val humanName: String = "You"
)

@Immutable
data class RummyUiState(
    val destination: MainDestination = MainDestination.LOBBY,
    val config: RummyConfig = RummyConfig(),
    val hasActiveMatch: Boolean = false,
    val roundNumber: Int = 1,
    val phase: GamePhase = GamePhase.WAITING_FOR_DRAW,
    val players: List<RummyPlayer> = emptyList(),
    val dealerIndex: Int = 0,
    val currentTurnIndex: Int = 0,
    val closedDeck: List<PlayingCard> = emptyList(),
    val openDiscardPile: List<PlayingCard> = emptyList(),
    val cutJokerCard: PlayingCard? = null,
    val wildRank: Rank = Rank.ACE,
    val finishSlotCard: PlayingCard? = null,
    val selectedCardIds: Set<Int> = emptySet(),
    val humanEvaluation: HandEvaluation? = null,
    val actionLog: TableActionLog? = null,
    val roundHistory: List<RoundRecord> = emptyList(),
    val lastRoundRecord: RoundRecord? = null,
    val championPlayer: RummyPlayer? = null,
    val showWrongShowBanner: String? = null,
    val showDropConfirmDialog: Boolean = false,
    val showDeclareConfirmDialog: Boolean = false,
    val showRecordRoundDialog: Boolean = false,
    val showNewMatchConfirm: Boolean = false
) {
    val activePlayersCount: Int
        get() = players.count { !it.isEliminated }

    val humanPlayer: RummyPlayer?
        get() = players.firstOrNull { it.isHuman }

    val isHumanTurn: Boolean
        get() = players.getOrNull(currentTurnIndex)?.isHuman == true &&
            (phase == GamePhase.WAITING_FOR_DRAW || phase == GamePhase.WAITING_FOR_DISCARD)

    val topOpenCard: PlayingCard?
        get() = openDiscardPile.lastOrNull()

    val canHumanDrop: Boolean
        get() {
            val human = humanPlayer ?: return false
            return isHumanTurn && phase == GamePhase.WAITING_FOR_DRAW && !human.isEliminated
        }

    val humanDropCost: Int
        get() {
            val human = humanPlayer ?: return 20
            return if (human.turnsTakenInRound == 0) 20 else 40
        }
}
