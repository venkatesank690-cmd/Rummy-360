package com.example.game

import kotlin.random.Random

object RummyEngine {

    const val HAND_SIZE = 13
    const val FIRST_DROP_POINTS = 20
    const val MIDDLE_DROP_POINTS = 40
    const val FULL_COUNT_POINTS = 80
    const val DEFAULT_POOL_LIMIT = 249

    /**
     * Builds two standard 52-card decks plus 2 printed jokers (106 cards total).
     */
    fun createShuffledDoubleDeck(random: Random = Random.Default): List<PlayingCard> {
        val deck = mutableListOf<PlayingCard>()
        var nextId = 1
        for (deckIdx in 0..1) {
            for (suit in listOf(Suit.SPADES, Suit.HEARTS, Suit.CLUBS, Suit.DIAMONDS)) {
                for (rank in Rank.standardRanks) {
                    deck.add(PlayingCard(id = nextId++, suit = suit, rank = rank, deckIndex = deckIdx))
                }
            }
            deck.add(PlayingCard(id = nextId++, suit = Suit.JOKER, rank = Rank.JOKER, deckIndex = deckIdx))
        }
        return deck.shuffled(random)
    }

    /**
     * If a Printed Joker is cut as the wild indicator, Aces serve as wild jokers.
     */
    fun resolveWildRank(cutCard: PlayingCard): Rank {
        return if (cutCard.isPrintedJoker) Rank.ACE else cutCard.rank
    }

    fun isWildJoker(card: PlayingCard, wildRank: Rank): Boolean {
        return card.isPrintedJoker || card.rank == wildRank
    }

    fun cardPoints(card: PlayingCard, wildRank: Rank): Int {
        return if (isWildJoker(card, wildRank)) 0 else card.rank.pointValue
    }

    /**
     * Evaluates a single group of cards as a Pure Sequence, Impure Sequence, Set, or Invalid.
     */
    fun evaluateGroup(cards: List<PlayingCard>, wildRank: Rank): MeldEvaluation {
        if (cards.isEmpty()) {
            return MeldEvaluation(MeldType.INVALID, cards, 0, "Empty")
        }
        val deadwood = cards.sumOf { cardPoints(it, wildRank) }
        if (cards.size < 3) {
            return MeldEvaluation(MeldType.INVALID, cards, deadwood, "Need 3+")
        }

        // 1. Check Pure Sequence first (uses only natural suit & consecutive rank, no joker substitution)
        if (isPureSequence(cards)) {
            return MeldEvaluation(MeldType.PURE_SEQUENCE, cards, 0, "Pure Seq")
        }

        // 2. Check Impure Sequence (jokers may substitute any gap/endpoint)
        if (isImpureSequence(cards, wildRank)) {
            return MeldEvaluation(MeldType.IMPURE_SEQUENCE, cards, 0, "Impure Seq")
        }

        // 3. Check Set (3 or 4 cards of same rank, distinct suits; jokers may substitute missing suits)
        if (isValidSet(cards, wildRank)) {
            return MeldEvaluation(MeldType.SET, cards, 0, "Valid Set")
        }

        return MeldEvaluation(MeldType.INVALID, cards, deadwood, "Invalid")
    }

    private fun isPureSequence(cards: List<PlayingCard>): Boolean {
        if (cards.size < 3 || cards.any { it.isPrintedJoker }) return false
        val suit = cards.first().suit
        if (cards.any { it.suit != suit }) return false

        val values = cards.map { it.rank.value }.distinct()
        if (values.size != cards.size) return false

        // Try Ace-low (A = 1)
        val lowSorted = values.sorted()
        if (isStrictlyConsecutive(lowSorted)) return true

        // Try Ace-high (A = 14), prevents K-A-2 wrap-around automatically
        if (values.contains(Rank.ACE.value)) {
            val highSorted = values.map { if (it == 1) 14 else it }.sorted()
            if (isStrictlyConsecutive(highSorted)) return true
        }
        return false
    }

    private fun isStrictlyConsecutive(sortedValues: List<Int>): Boolean {
        for (i in 1 until sortedValues.size) {
            if (sortedValues[i] != sortedValues[i - 1] + 1) return false
        }
        return true
    }

    private fun isImpureSequence(cards: List<PlayingCard>, wildRank: Rank): Boolean {
        if (cards.size < 3) return false
        val nonWild = cards.filterNot { isWildJoker(it, wildRank) }
        val wildCount = cards.size - nonWild.size

        // All jokers (e.g., 3 wild/printed jokers) is a valid impure sequence in Indian Rummy
        if (nonWild.isEmpty()) return true

        val suit = nonWild.first().suit
        if (nonWild.any { it.suit != suit }) return false

        // Check Ace-low and Ace-high interpretations
        if (canFormSequenceWithWilds(nonWild.map { it.rank.value }, wildCount, useAceHigh = false)) {
            return true
        }
        if (nonWild.any { it.rank == Rank.ACE }) {
            return canFormSequenceWithWilds(nonWild.map { it.rank.value }, wildCount, useAceHigh = true)
        }
        return false
    }

    private fun canFormSequenceWithWilds(rawValues: List<Int>, wildCount: Int, useAceHigh: Boolean): Boolean {
        val mapped = rawValues.map { if (useAceHigh && it == 1) 14 else it }.sorted()
        // Duplicate non-wild cards of same suit & rank cannot be in the same sequence
        if (mapped.distinct().size != mapped.size) return false

        var gapsNeeded = 0
        for (i in 1 until mapped.size) {
            gapsNeeded += (mapped[i] - mapped[i - 1] - 1)
        }
        if (gapsNeeded > wildCount) return false

        val minVal = mapped.first()
        val maxVal = mapped.last()
        val span = maxVal - minVal + 1
        val totalLen = rawValues.size + wildCount
        // Ensure sequence stays within legal deck range (A-2..K or 2..K-A)
        val rangeLimit = if (useAceHigh) 14 else 13
        return span <= totalLen && totalLen <= rangeLimit
    }

    private fun isValidSet(cards: List<PlayingCard>, wildRank: Rank): Boolean {
        if (cards.size !in 3..4) return false
        val nonWild = cards.filterNot { isWildJoker(it, wildRank) }
        if (nonWild.isEmpty()) return true

        val targetRank = nonWild.first().rank
        if (nonWild.any { it.rank != targetRank }) return false

        // Distinct suits required among non-wild cards
        val suits = nonWild.map { it.suit }
        return suits.distinct().size == suits.size
    }

    /**
     * Evaluates an entire grouped hand under Indian 13-Card Rummy rules:
     * - Valid Show requires 13 cards, all groups valid, >= 2 sequences, >= 1 PURE sequence.
     * - Penalty scoring:
     *   - 0 Pure sequences -> sum of all non-joker cards (capped at 80)
     *   - 1 Pure sequence, 0 other sequences -> sum of all non-pure cards (capped at 80)
     *   - >= 1 Pure + >= 1 other sequence -> sum of invalid groups only (capped at 80)
     */
    fun evaluateHand(groups: List<List<PlayingCard>>, wildRank: Rank): HandEvaluation {
        val nonEmptyGroups = groups.filter { it.isNotEmpty() }
        val evaluations = nonEmptyGroups.map { evaluateGroup(it, wildRank) }

        val pureCount = evaluations.count { it.type == MeldType.PURE_SEQUENCE }
        val impureCount = evaluations.count { it.type == MeldType.IMPURE_SEQUENCE }
        val totalSequences = pureCount + impureCount
        val totalCards = evaluations.sumOf { it.cards.size }
        val allGroupsValid = evaluations.isNotEmpty() && evaluations.all { it.type != MeldType.INVALID }

        val isValidShow = totalCards == HAND_SIZE &&
            allGroupsValid &&
            pureCount >= 1 &&
            totalSequences >= 2

        val rawPenalty = when {
            isValidShow -> 0
            pureCount == 0 -> evaluations.sumOf { eval ->
                eval.cards.sumOf { cardPoints(it, wildRank) }
            }
            totalSequences < 2 -> evaluations.sumOf { eval ->
                if (eval.type == MeldType.PURE_SEQUENCE) 0
                else eval.cards.sumOf { cardPoints(it, wildRank) }
            }
            else -> evaluations.sumOf { eval ->
                if (eval.type == MeldType.INVALID) eval.deadwoodPoints else 0
            }
        }

        val cappedScore = if (isValidShow) 0 else rawPenalty.coerceAtMost(FULL_COUNT_POINTS)

        val message = when {
            isValidShow -> "Valid 13-Card Show! Ready to Declare."
            pureCount == 0 -> "Need at least 1 Pure Sequence"
            totalSequences < 2 -> "Need a 2nd Sequence (Pure or Impure)"
            !allGroupsValid -> "Finish remaining invalid cards"
            totalCards != HAND_SIZE -> "Select 1 card to declare"
            else -> "Keep arranging"
        }

        return HandEvaluation(
            groups = evaluations,
            pureSequenceCount = pureCount,
            totalSequenceCount = totalSequences,
            isValidDeclaration = isValidShow,
            scorePoints = cappedScore,
            summaryMessage = message
        )
    }

    /**
     * Automatically organizes a hand into optimal melds (Pure Sequences -> Impure Sequences -> Sets -> Rest)
     * sorted by suit & rank. Guarantees zero lost or duplicated cards.
     */
    fun autoArrangeHand(cards: List<PlayingCard>, wildRank: Rank): List<List<PlayingCard>> {
        val remaining = cards.toMutableList()
        val resultGroups = mutableListOf<List<PlayingCard>>()

        // 1. Extract natural Pure Sequences (length 3-5) prioritizing non-wild-heavy runs
        extractNaturalPureSequences(remaining, resultGroups)

        // Separate wild jokers for optimal placement in impure sequences and sets
        val availableJokers = remaining.filter { isWildJoker(it, wildRank) }.toMutableList()
        val nonWildRemaining = remaining.filterNot { isWildJoker(it, wildRank) }.toMutableList()

        // 2. Build Impure Sequences (either 2-card near-run + 1 joker, or gap-1 run + 1 joker)
        val pureCountSoFar = resultGroups.size
        var seqCount = pureCountSoFar
        if (seqCount < 2 && availableJokers.isNotEmpty()) {
            extractImpureSequencesWithJokers(nonWildRemaining, availableJokers, resultGroups)
            seqCount = resultGroups.count { evalGroupTypeQuick(it, wildRank) in listOf(MeldType.PURE_SEQUENCE, MeldType.IMPURE_SEQUENCE) }
        }

        // 3. Extract natural 3/4-of-a-kind Sets
        extractNaturalSets(nonWildRemaining, resultGroups)

        // 4. Use remaining jokers to complete additional impure sequences if still < 2 sequences
        if (seqCount < 2 && availableJokers.isNotEmpty()) {
            extractImpureSequencesWithJokers(nonWildRemaining, availableJokers, resultGroups)
        }

        // 5. Use remaining jokers to turn pairs into valid 3-card Sets
        if (availableJokers.isNotEmpty() && seqCount >= 2) {
            extractJokerSets(nonWildRemaining, availableJokers, resultGroups)
        }

        // 6. If 2+ jokers remain and we can attach to an existing valid pure/impure sequence? No, keep pure pure!
        // Attach leftover jokers into a joker group or with single highest deadwood if 2+ jokers form impure seq
        if (availableJokers.size >= 3) {
            val jSeq = availableJokers.take(3)
            resultGroups.add(jSeq)
            jSeq.forEach { availableJokers.remove(it) }
        }

        // 7. Re-combine leftover non-wild cards grouped cleanly by suit
        val bySuit = nonWildRemaining
            .sortedWith(compareBy<PlayingCard> { it.suit.sortOrder }.thenBy { it.rank.value })
            .groupBy { it.suit }

        for (suit in listOf(Suit.SPADES, Suit.HEARTS, Suit.CLUBS, Suit.DIAMONDS)) {
            val list = bySuit[suit]
            if (!list.isNullOrEmpty()) {
                resultGroups.add(list)
            }
        }

        if (availableJokers.isNotEmpty()) {
            // Try appending to an existing impure sequence (never corrupt a pure sequence)
            val jokerToAttach = availableJokers.toList()
            val impureIdx = resultGroups.indexOfFirst { evaluateGroup(it, wildRank).type == MeldType.IMPURE_SEQUENCE }
            if (impureIdx != -1) {
                val candidate = resultGroups[impureIdx] + jokerToAttach
                if (evaluateGroup(candidate, wildRank).type == MeldType.IMPURE_SEQUENCE) {
                    resultGroups[impureIdx] = candidate
                    availableJokers.clear()
                }
            }
            if (availableJokers.isNotEmpty()) {
                resultGroups.add(availableJokers.sortedBy { it.rank.value })
            }
        }

        return resultGroups.filter { it.isNotEmpty() }
    }

    private fun evalGroupTypeQuick(cards: List<PlayingCard>, wildRank: Rank): MeldType {
        return evaluateGroup(cards, wildRank).type
    }

    private fun extractNaturalPureSequences(
        pool: MutableList<PlayingCard>,
        out: MutableList<List<PlayingCard>>
    ) {
        for (suit in listOf(Suit.SPADES, Suit.HEARTS, Suit.CLUBS, Suit.DIAMONDS)) {
            var foundMore = true
            while (foundMore) {
                foundMore = false
                val suitCards = pool.filter { it.suit == suit && !it.isPrintedJoker }
                    .sortedBy { it.rank.value }
                if (suitCards.size < 3) continue

                val distinctByRank = suitCards.distinctBy { it.rank.value }
                val run = findBestPureRun(distinctByRank)
                if (run != null) {
                    out.add(run)
                    run.forEach { card -> pool.removeAll { it.id == card.id } }
                    foundMore = true
                }
            }
        }
    }

    private fun findBestPureRun(distinctSorted: List<PlayingCard>): List<PlayingCard>? {
        // Check Ace-low runs first
        val bestLow = findLongestConsecutive(distinctSorted) { it.rank.value }
        if (bestLow.size >= 3) {
            return if (bestLow.size >= 6) bestLow.take(3) else bestLow.take(4)
        }
        // Check Ace-high (Q-K-A, J-Q-K-A)
        if (distinctSorted.any { it.rank == Rank.ACE }) {
            val aceHighSorted = distinctSorted.sortedBy { if (it.rank == Rank.ACE) 14 else it.rank.value }
            val bestHigh = findLongestConsecutive(aceHighSorted) { if (it.rank == Rank.ACE) 14 else it.rank.value }
            if (bestHigh.size >= 3) {
                return bestHigh.take(4)
            }
        }
        return null
    }

    private fun findLongestConsecutive(
        cards: List<PlayingCard>,
        valueOf: (PlayingCard) -> Int
    ): List<PlayingCard> {
        var best = emptyList<PlayingCard>()
        var current = mutableListOf<PlayingCard>()
        for (c in cards) {
            if (current.isEmpty() || valueOf(c) == valueOf(current.last()) + 1) {
                current.add(c)
            } else {
                if (current.size > best.size) best = current.toList()
                current = mutableListOf(c)
            }
        }
        if (current.size > best.size) best = current.toList()
        return best
    }

    private fun extractImpureSequencesWithJokers(
        nonWild: MutableList<PlayingCard>,
        jokers: MutableList<PlayingCard>,
        out: MutableList<List<PlayingCard>>
    ) {
        for (suit in listOf(Suit.SPADES, Suit.HEARTS, Suit.CLUBS, Suit.DIAMONDS)) {
            if (jokers.isEmpty()) return
            val candidates = nonWild.filter { it.suit == suit }.distinctBy { it.rank.value }
                .sortedBy { it.rank.value }
            // Look for pair with gap 1 or 2 (can be bridged by 1 joker)
            var matched: List<PlayingCard>? = null
            for (i in 0 until candidates.size - 1) {
                val a = candidates[i]
                val b = candidates[i + 1]
                val diff = b.rank.value - a.rank.value
                if (diff in 1..2) {
                    matched = listOf(a, b)
                    break
                }
            }
            // Also check K-A / Q-A near-sequence
            if (matched == null && candidates.any { it.rank == Rank.ACE }) {
                val high = candidates.firstOrNull { it.rank == Rank.KING || it.rank == Rank.QUEEN }
                val ace = candidates.first { it.rank == Rank.ACE }
                if (high != null) matched = listOf(high, ace)
            }
            if (matched != null) {
                val joker = jokers.removeAt(0)
                val group = (matched + joker).sortedBy { if (it.isPrintedJoker) 99 else it.rank.value }
                out.add(group)
                matched.forEach { card -> nonWild.removeAll { it.id == card.id } }
            }
        }
    }

    private fun extractNaturalSets(
        nonWild: MutableList<PlayingCard>,
        out: MutableList<List<PlayingCard>>
    ) {
        val byRank = nonWild.groupBy { it.rank }
        for ((_, list) in byRank.entries.sortedByDescending { it.key.pointValue }) {
            val distinctSuits = list.distinctBy { it.suit }
            if (distinctSuits.size >= 3) {
                val chosen = distinctSuits.take(4)
                out.add(chosen.sortedBy { it.suit.sortOrder })
                chosen.forEach { card -> nonWild.removeAll { it.id == card.id } }
            }
        }
    }

    private fun extractJokerSets(
        nonWild: MutableList<PlayingCard>,
        jokers: MutableList<PlayingCard>,
        out: MutableList<List<PlayingCard>>
    ) {
        val byRank = nonWild.groupBy { it.rank }
        for ((_, list) in byRank.entries.sortedByDescending { it.key.pointValue }) {
            if (jokers.isEmpty()) return
            val distinctSuits = list.distinctBy { it.suit }
            if (distinctSuits.size == 2) {
                val joker = jokers.removeAt(0)
                val chosen = distinctSuits + joker
                out.add(chosen)
                distinctSuits.forEach { card -> nonWild.removeAll { it.id == card.id } }
            }
        }
    }

    /**
     * Checks if there is any 13-card subset of a 14-card hand that forms a valid declaration.
     * Used by AI players to spot winning shows.
     */
    fun findWinningDiscard(cards14: List<PlayingCard>, wildRank: Rank): Pair<PlayingCard, HandEvaluation>? {
        if (cards14.size != HAND_SIZE + 1) return null
        val uniqueCandidates = cards14.distinctBy { "${it.suit}-${it.rank}" }
        for (candidate in uniqueCandidates) {
            val remaining = cards14.filterNot { it.id == candidate.id }
            val arranged = autoArrangeHand(remaining, wildRank)
            val eval = evaluateHand(arranged, wildRank)
            if (eval.isValidDeclaration) {
                return candidate to eval
            }
        }
        return null
    }
}
