package com.example.game

import kotlin.random.Random

object RummyAi {

    /**
     * Decides if an AI bot should take a strategic First Drop (20 pts) or Middle Drop (40 pts)
     * in Pool 249 to protect its pool score.
     */
    fun shouldDrop(player: RummyPlayer, wildRank: Rank, poolLimit: Int, random: Random = Random.Default): Boolean {
        val arranged = RummyEngine.autoArrangeHand(player.allCards, wildRank)
        val eval = RummyEngine.evaluateHand(arranged, wildRank)
        val jokerCount = player.allCards.count { RummyEngine.isWildJoker(it, wildRank) }

        val remainingBudget = poolLimit - player.totalPoolPoints
        val isFirstTurn = player.turnsTakenInRound == 0

        if (isFirstTurn) {
            // Never drop if holding a pure sequence or 2+ jokers
            if (eval.pureSequenceCount >= 1 || jokerCount >= 2) return false
            // Don't drop if first drop itself would eliminate unless totally hopeless
            if (remainingBudget < RummyEngine.FIRST_DROP_POINTS) return false
            // Drop weak hands with high points and no jokers roughly 38% of the time
            if (jokerCount == 0 && eval.scorePoints >= 68) {
                return random.nextFloat() < 0.42f
            }
            return false
        }

        // Middle drop only occasionally if very bad hand and plenty of buffer
        if (player.turnsTakenInRound in 2..3 &&
            eval.pureSequenceCount == 0 &&
            jokerCount == 0 &&
            eval.scorePoints >= 72 &&
            remainingBudget >= RummyEngine.FULL_COUNT_POINTS
        ) {
            return random.nextFloat() < 0.16f
        }
        return false
    }

    /**
     * Returns true if the AI wants to draw the face-up open card instead of closed deck.
     */
    fun shouldDrawOpenCard(
        hand: List<PlayingCard>,
        openCard: PlayingCard,
        wildRank: Rank
    ): Boolean {
        // Always grab a joker!
        if (RummyEngine.isWildJoker(openCard, wildRank)) return true

        val currentEval = RummyEngine.evaluateHand(RummyEngine.autoArrangeHand(hand, wildRank), wildRank)
        val simulated = hand + openCard
        val bestAfter = RummyEngine.findWinningDiscard(simulated, wildRank)
        if (bestAfter != null) return true

        val withOpenEval = RummyEngine.evaluateHand(RummyEngine.autoArrangeHand(simulated, wildRank), wildRank)
        if (withOpenEval.pureSequenceCount > currentEval.pureSequenceCount) return true
        if (withOpenEval.totalSequenceCount > currentEval.totalSequenceCount) return true

        // Grab if it significantly reduces penalty points
        return withOpenEval.scorePoints + 8 <= currentEval.scorePoints
    }

    /**
     * Picks the best card to discard from a 14-card AI hand.
     * Prioritizes preserving valid melds and jokers, and discards the highest-value deadwood card.
     */
    fun pickCardToDiscard(hand14: List<PlayingCard>, wildRank: Rank): PlayingCard {
        val arranged = RummyEngine.autoArrangeHand(hand14, wildRank)
        val evaluations = arranged.map { RummyEngine.evaluateGroup(it, wildRank) }

        val invalidCards = evaluations
            .filter { it.type == MeldType.INVALID }
            .flatMap { it.cards }
            .filterNot { RummyEngine.isWildJoker(it, wildRank) }

        if (invalidCards.isNotEmpty()) {
            // Prefer discarding isolated high-value cards with no nearby rank/suit mates
            return invalidCards.maxByOrNull { card ->
                val nearMates = invalidCards.count { other ->
                    other.id != card.id && (
                        (other.suit == card.suit && kotlin.math.abs(other.rank.value - card.rank.value) <= 2) ||
                            other.rank == card.rank
                        )
                }
                card.rank.pointValue * 10 - nearMates * 28
            } ?: invalidCards.first()
        }

        // Fallback: drop highest non-joker card from largest group
        val nonJokers = hand14.filterNot { RummyEngine.isWildJoker(it, wildRank) }
        return nonJokers.maxByOrNull { it.rank.pointValue } ?: hand14.last()
    }
}
