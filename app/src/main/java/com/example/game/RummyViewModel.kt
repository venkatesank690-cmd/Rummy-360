package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RummyViewModel : ViewModel() {

    private val botRoster = listOf(
        "Aarav" to "AA",
        "Meera" to "ME",
        "Vikram" to "VK",
        "Priya" to "PR",
        "Kabir" to "KB"
    )

    private val _uiState = MutableStateFlow(
        RummyUiState(
            players = buildInitialPlayers(RummyConfig())
        )
    )
    val uiState: StateFlow<RummyUiState> = _uiState.asStateFlow()

    private var aiTurnJob: Job? = null

    private fun buildInitialPlayers(config: RummyConfig): List<RummyPlayer> {
        val list = mutableListOf<RummyPlayer>()
        val cleanName = config.humanName.ifBlank { "You" }.trim()
        val initials = cleanName.take(2).uppercase()
        list.add(
            RummyPlayer(
                id = 0,
                name = cleanName,
                initials = initials,
                isHuman = true,
                accentHexIndex = 0
            )
        )
        for (i in 0 until (config.playerCount - 1).coerceIn(1, 5)) {
            val (botName, botInitials) = botRoster[i]
            list.add(
                RummyPlayer(
                    id = i + 1,
                    name = botName,
                    initials = botInitials,
                    isHuman = false,
                    accentHexIndex = i + 1
                )
            )
        }
        return list
    }

    fun navigateTo(destination: MainDestination) {
        _uiState.update { it.copy(destination = destination) }
    }

    fun updatePlayerCount(count: Int) {
        val clamped = count.coerceIn(2, 6)
        _uiState.update { state ->
            val updatedConfig = state.config.copy(playerCount = clamped)
            state.copy(
                config = updatedConfig,
                players = if (!state.hasActiveMatch && state.roundHistory.isEmpty()) {
                    buildInitialPlayers(updatedConfig)
                } else state.players
            )
        }
    }

    fun updatePoolLimit(limit: Int) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(poolLimit = limit))
        }
    }

    fun startNewChampionship() {
        aiTurnJob?.cancel()
        val config = _uiState.value.config
        val freshPlayers = buildInitialPlayers(config)
        _uiState.update {
            it.copy(
                players = freshPlayers,
                roundNumber = 1,
                dealerIndex = 0,
                roundHistory = emptyList(),
                lastRoundRecord = null,
                championPlayer = null,
                hasActiveMatch = true,
                destination = MainDestination.TABLE,
                showNewMatchConfirm = false,
                showWrongShowBanner = null
            )
        }
        dealCurrentRound(freshPlayers, roundNumber = 1, dealerIndex = 0)
    }

    fun resumeTable() {
        if (!_uiState.value.hasActiveMatch) {
            startNewChampionship()
        } else {
            _uiState.update { it.copy(destination = MainDestination.TABLE) }
            val current = _uiState.value
            if (current.phase == GamePhase.AI_TURN) {
                scheduleAiTurn()
            }
        }
    }

    fun setShowDropDialog(show: Boolean) {
        _uiState.update { it.copy(showDropConfirmDialog = show) }
    }

    fun setShowDeclareDialog(show: Boolean) {
        _uiState.update { it.copy(showDeclareConfirmDialog = show) }
    }

    fun setShowRecordRoundDialog(show: Boolean) {
        _uiState.update { it.copy(showRecordRoundDialog = show) }
    }

    fun setShowNewMatchConfirm(show: Boolean) {
        _uiState.update { it.copy(showNewMatchConfirm = show) }
    }

    fun dismissWrongShowBanner() {
        _uiState.update { it.copy(showWrongShowBanner = null) }
    }

    private fun dealCurrentRound(basePlayers: List<RummyPlayer>, roundNumber: Int, dealerIndex: Int) {
        aiTurnJob?.cancel()
        val deck = RummyEngine.createShuffledDoubleDeck().toMutableList()
        val dealtPlayers = basePlayers.map { player ->
            if (player.isEliminated) {
                player.copy(
                    roundStatus = PlayerRoundStatus.ELIMINATED,
                    lastRoundPoints = 0,
                    turnsTakenInRound = 0,
                    groups = emptyList(),
                    winningEval = null
                )
            } else {
                val cards = (0 until RummyEngine.HAND_SIZE).map { deck.removeAt(0) }
                // Group initial hand nicely by suit for readability (not auto-melded so player still plays!)
                val initialGroups = cards
                    .sortedWith(compareBy<PlayingCard> { it.suit.sortOrder }.thenBy { it.rank.value })
                    .groupBy { it.suit }
                    .values
                    .toList()
                player.copy(
                    roundStatus = PlayerRoundStatus.PLAYING,
                    lastRoundPoints = 0,
                    turnsTakenInRound = 0,
                    groups = initialGroups,
                    winningEval = null
                )
            }
        }

        val cutCard = deck.removeAt(0)
        val wildRank = RummyEngine.resolveWildRank(cutCard)
        val firstOpen = deck.removeAt(0)

        // First active seat after dealer begins
        val firstTurn = findNextActiveSeat(dealtPlayers, dealerIndex)
        val firstPlayer = dealtPlayers.getOrNull(firstTurn)
        val startPhase = if (firstPlayer?.isHuman == true) GamePhase.WAITING_FOR_DRAW else GamePhase.AI_TURN

        val human = dealtPlayers.firstOrNull { it.isHuman }
        val humanEval = human?.let { RummyEngine.evaluateHand(it.groups, wildRank) }

        _uiState.update {
            it.copy(
                roundNumber = roundNumber,
                dealerIndex = dealerIndex,
                currentTurnIndex = firstTurn,
                phase = startPhase,
                players = dealtPlayers,
                closedDeck = deck,
                openDiscardPile = listOf(firstOpen),
                cutJokerCard = cutCard,
                wildRank = wildRank,
                finishSlotCard = null,
                selectedCardIds = emptySet(),
                humanEvaluation = humanEval,
                lastRoundRecord = null,
                showWrongShowBanner = null,
                showDropConfirmDialog = false,
                showDeclareConfirmDialog = false,
                actionLog = TableActionLog(
                    actorName = "Dealer",
                    message = "Round $roundNumber dealt • Wild Joker is ${if (cutCard.isPrintedJoker) "A" else cutCard.rank.shortLabel}",
                    cardLabel = firstOpen.displayText()
                )
            )
        }

        if (startPhase == GamePhase.AI_TURN) {
            scheduleAiTurn()
        }
    }

    private fun findNextActiveSeat(players: List<RummyPlayer>, fromIndex: Int): Int {
        if (players.isEmpty()) return 0
        for (step in 1..players.size) {
            val idx = (fromIndex + step) % players.size
            val candidate = players[idx]
            if (!candidate.isEliminated && candidate.roundStatus == PlayerRoundStatus.PLAYING) {
                return idx
            }
        }
        return fromIndex
    }

    private fun countStillPlaying(players: List<RummyPlayer>): Int {
        return players.count { !it.isEliminated && it.roundStatus == PlayerRoundStatus.PLAYING }
    }

    // --- HUMAN PLAYER ACTIONS ---

    fun drawFromClosedDeck() {
        val state = _uiState.value
        if (!state.isHumanTurn || state.phase != GamePhase.WAITING_FOR_DRAW) return
        val working = ensureClosedDeckHasCards(state.closedDeck, state.openDiscardPile)
        val drawn = working.first.firstOrNull() ?: return
        val remainingClosed = working.first.drop(1)
        val updatedOpen = working.second

        applyHumanDraw(drawn, remainingClosed, updatedOpen, fromOpen = false)
    }

    fun drawFromOpenDeck() {
        val state = _uiState.value
        if (!state.isHumanTurn || state.phase != GamePhase.WAITING_FOR_DRAW) return
        val top = state.openDiscardPile.lastOrNull() ?: return
        val remainingOpen = state.openDiscardPile.dropLast(1)

        applyHumanDraw(top, state.closedDeck, remainingOpen, fromOpen = true)
    }

    private fun applyHumanDraw(
        drawn: PlayingCard,
        newClosed: List<PlayingCard>,
        newOpen: List<PlayingCard>,
        fromOpen: Boolean
    ) {
        _uiState.update { state ->
            val updatedPlayers = state.players.map { p ->
                if (p.isHuman) {
                    val newGroups = if (p.groups.isEmpty()) listOf(listOf(drawn))
                    else p.groups.dropLast(1) + listOf(p.groups.last() + drawn)
                    p.copy(groups = newGroups)
                } else p
            }
            val human = updatedPlayers.first { it.isHuman }
            state.copy(
                players = updatedPlayers,
                closedDeck = newClosed,
                openDiscardPile = newOpen,
                phase = GamePhase.WAITING_FOR_DISCARD,
                selectedCardIds = setOf(drawn.id),
                humanEvaluation = RummyEngine.evaluateHand(human.groups, state.wildRank),
                showWrongShowBanner = null,
                actionLog = TableActionLog(
                    actorName = human.name,
                    message = if (fromOpen) "picked from Open Pile" else "drew from Closed Deck",
                    cardLabel = if (fromOpen) drawn.displayText() else null
                )
            )
        }
    }

    fun toggleCardSelection(cardId: Int) {
        _uiState.update { state ->
            val newSet = if (cardId in state.selectedCardIds) {
                state.selectedCardIds - cardId
            } else {
                state.selectedCardIds + cardId
            }
            state.copy(selectedCardIds = newSet)
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedCardIds = emptySet()) }
    }

    fun groupSelectedCards() {
        _uiState.update { state ->
            val selected = state.selectedCardIds
            if (selected.isEmpty()) return@update state
            val human = state.humanPlayer ?: return@update state

            val chosenCards = human.allCards.filter { it.id in selected }
            if (chosenCards.isEmpty()) return@update state

            val remainingGroups = human.groups.map { group ->
                group.filterNot { it.id in selected }
            }.filter { it.isNotEmpty() }

            val newGroups = listOf(chosenCards) + remainingGroups
            val updatedPlayers = state.players.map {
                if (it.isHuman) it.copy(groups = newGroups) else it
            }
            state.copy(
                players = updatedPlayers,
                selectedCardIds = emptySet(),
                humanEvaluation = RummyEngine.evaluateHand(newGroups, state.wildRank)
            )
        }
    }

    fun moveSelectedCard(direction: Int) {
        _uiState.update { state ->
            val selectedId = state.selectedCardIds.singleOrNull() ?: return@update state
            val human = state.humanPlayer ?: return@update state
            val groups = human.groups.map { it.toMutableList() }.toMutableList()

            var gIdx = -1
            var cIdx = -1
            for (gi in groups.indices) {
                val ci = groups[gi].indexOfFirst { it.id == selectedId }
                if (ci != -1) {
                    gIdx = gi
                    cIdx = ci
                    break
                }
            }
            if (gIdx == -1) return@update state

            val targetCard = groups[gIdx][cIdx]
            val targetPos = cIdx + direction
            if (targetPos in groups[gIdx].indices) {
                groups[gIdx][cIdx] = groups[gIdx][targetPos]
                groups[gIdx][targetPos] = targetCard
            } else if (direction < 0 && gIdx > 0) {
                groups[gIdx].removeAt(cIdx)
                groups[gIdx - 1].add(targetCard)
            } else if (direction > 0 && gIdx < groups.lastIndex) {
                groups[gIdx].removeAt(cIdx)
                groups[gIdx + 1].add(0, targetCard)
            } else {
                return@update state
            }

            val cleaned = groups.filter { it.isNotEmpty() }
            val updatedPlayers = state.players.map {
                if (it.isHuman) it.copy(groups = cleaned) else it
            }
            state.copy(
                players = updatedPlayers,
                humanEvaluation = RummyEngine.evaluateHand(cleaned, state.wildRank)
            )
        }
    }

    fun autoSortHand() {
        _uiState.update { state ->
            val human = state.humanPlayer ?: return@update state
            val arranged = RummyEngine.autoArrangeHand(human.allCards, state.wildRank)
            val updatedPlayers = state.players.map {
                if (it.isHuman) it.copy(groups = arranged) else it
            }
            state.copy(
                players = updatedPlayers,
                selectedCardIds = emptySet(),
                humanEvaluation = RummyEngine.evaluateHand(arranged, state.wildRank),
                actionLog = TableActionLog(human.name, "sorted hand into optimal melds")
            )
        }
    }

    fun sortBySuitGroups() {
        _uiState.update { state ->
            val human = state.humanPlayer ?: return@update state
            val grouped = human.allCards
                .sortedWith(compareBy<PlayingCard> { it.suit.sortOrder }.thenBy { it.rank.value })
                .groupBy { it.suit }
                .values
                .toList()
            val updatedPlayers = state.players.map {
                if (it.isHuman) it.copy(groups = grouped) else it
            }
            state.copy(
                players = updatedPlayers,
                selectedCardIds = emptySet(),
                humanEvaluation = RummyEngine.evaluateHand(grouped, state.wildRank)
            )
        }
    }

    fun discardSelectedCard() {
        val state = _uiState.value
        if (!state.isHumanTurn || state.phase != GamePhase.WAITING_FOR_DISCARD) return
        val selectedId = state.selectedCardIds.singleOrNull() ?: return
        val human = state.humanPlayer ?: return
        val cardToDiscard = human.allCards.firstOrNull { it.id == selectedId } ?: return

        val remainingGroups = human.groups.map { g -> g.filterNot { it.id == selectedId } }
            .filter { it.isNotEmpty() }

        val updatedPlayers = state.players.map {
            if (it.isHuman) {
                it.copy(groups = remainingGroups, turnsTakenInRound = it.turnsTakenInRound + 1)
            } else it
        }
        val nextSeat = findNextActiveSeat(updatedPlayers, state.currentTurnIndex)
        val nextPlayer = updatedPlayers.getOrNull(nextSeat)

        _uiState.update {
            it.copy(
                players = updatedPlayers,
                openDiscardPile = it.openDiscardPile + cardToDiscard,
                selectedCardIds = emptySet(),
                currentTurnIndex = nextSeat,
                phase = if (nextPlayer?.isHuman == true) GamePhase.WAITING_FOR_DRAW else GamePhase.AI_TURN,
                humanEvaluation = RummyEngine.evaluateHand(remainingGroups, it.wildRank),
                actionLog = TableActionLog(human.name, "discarded", cardToDiscard.displayText())
            )
        }
        if (nextPlayer?.isHuman == false) {
            scheduleAiTurn()
        }
    }

    fun confirmHumanDeclare() {
        val state = _uiState.value
        if (!state.isHumanTurn || state.phase != GamePhase.WAITING_FOR_DISCARD) return
        val selectedId = state.selectedCardIds.singleOrNull() ?: return
        val human = state.humanPlayer ?: return
        val finishCard = human.allCards.firstOrNull { it.id == selectedId } ?: return

        val remainingGroups = human.groups.map { g -> g.filterNot { it.id == selectedId } }
            .filter { it.isNotEmpty() }
        // Evaluate BOTH user's manual grouping and auto-arranged grouping so players never lose to formatting!
        val manualEval = RummyEngine.evaluateHand(remainingGroups, state.wildRank)
        val autoGroups = RummyEngine.autoArrangeHand(remainingGroups.flatten(), state.wildRank)
        val autoEval = RummyEngine.evaluateHand(autoGroups, state.wildRank)

        val bestEval = if (manualEval.isValidDeclaration) manualEval
        else if (autoEval.isValidDeclaration) autoEval
        else if (autoEval.scorePoints < manualEval.scorePoints) autoEval
        else manualEval

        if (bestEval.isValidDeclaration) {
            val winnerGroups = if (manualEval.isValidDeclaration) remainingGroups else autoGroups
            concludeRoundWithWinner(
                winnerIndex = state.players.indexOfFirst { it.id == human.id },
                finishCard = finishCard,
                winnerGroups = winnerGroups,
                winnerEval = bestEval
            )
        } else {
            // Invalid Declaration -> Wrong Show penalty (+80 pts)!
            val penalty = RummyEngine.FULL_COUNT_POINTS
            val updatedPlayers = state.players.map { p ->
                if (p.isHuman) {
                    val newTotal = p.totalPoolPoints + penalty
                    val eliminated = newTotal > state.config.poolLimit
                    p.copy(
                        totalPoolPoints = newTotal,
                        isEliminated = eliminated,
                        roundStatus = PlayerRoundStatus.WRONG_SHOW,
                        lastRoundPoints = penalty,
                        groups = remainingGroups,
                        turnsTakenInRound = p.turnsTakenInRound + 1
                    )
                } else p
            }

            _uiState.update {
                it.copy(
                    players = updatedPlayers,
                    openDiscardPile = it.openDiscardPile + finishCard,
                    selectedCardIds = emptySet(),
                    showDeclareConfirmDialog = false,
                    humanEvaluation = bestEval,
                    showWrongShowBanner = "Wrong Show (+80 pts): ${bestEval.summaryMessage}"
                )
            }

            val remaining = updatedPlayers.filter { !it.isEliminated && it.roundStatus == PlayerRoundStatus.PLAYING }
            if (remaining.size == 1) {
                concludeLastStandingWinner(updatedPlayers, remaining.first().id, "All opponents out or wrong show")
            } else {
                val nextSeat = findNextActiveSeat(updatedPlayers, state.currentTurnIndex)
                _uiState.update {
                    it.copy(
                        currentTurnIndex = nextSeat,
                        phase = GamePhase.AI_TURN,
                        actionLog = TableActionLog(human.name, "Wrong Show! +80 pts penalty", finishCard.displayText())
                    )
                }
                scheduleAiTurn()
            }
        }
    }

    fun confirmHumanDrop() {
        val state = _uiState.value
        if (!state.canHumanDrop) return
        val human = state.humanPlayer ?: return
        val isFirst = human.turnsTakenInRound == 0
        val penalty = if (isFirst) RummyEngine.FIRST_DROP_POINTS else RummyEngine.MIDDLE_DROP_POINTS
        val status = if (isFirst) PlayerRoundStatus.FIRST_DROP else PlayerRoundStatus.MIDDLE_DROP

        val updatedPlayers = state.players.map { p ->
            if (p.isHuman) {
                val newTotal = p.totalPoolPoints + penalty
                val eliminated = newTotal > state.config.poolLimit
                p.copy(
                    totalPoolPoints = newTotal,
                    isEliminated = eliminated,
                    roundStatus = status,
                    lastRoundPoints = penalty
                )
            } else p
        }

        _uiState.update {
            it.copy(
                players = updatedPlayers,
                showDropConfirmDialog = false,
                selectedCardIds = emptySet(),
                actionLog = TableActionLog(
                    human.name,
                    "${if (isFirst) "First Drop" else "Middle Drop"} (+$penalty pts)"
                )
            )
        }

        val stillPlaying = updatedPlayers.filter { !it.isEliminated && it.roundStatus == PlayerRoundStatus.PLAYING }
        if (stillPlaying.size == 1) {
            concludeLastStandingWinner(updatedPlayers, stillPlaying.first().id, "All other players dropped")
        } else {
            val nextSeat = findNextActiveSeat(updatedPlayers, state.currentTurnIndex)
            _uiState.update { it.copy(currentTurnIndex = nextSeat, phase = GamePhase.AI_TURN) }
            scheduleAiTurn()
        }
    }

    // --- AI TURN EXECUTION ---

    private fun scheduleAiTurn() {
        aiTurnJob?.cancel()
        aiTurnJob = viewModelScope.launch {
            while (true) {
                delay(780L)
                val state = _uiState.value
                if (state.phase != GamePhase.AI_TURN) break
                val actor = state.players.getOrNull(state.currentTurnIndex) ?: break
                if (actor.isHuman || actor.isEliminated || actor.roundStatus != PlayerRoundStatus.PLAYING) {
                    val next = findNextActiveSeat(state.players, state.currentTurnIndex)
                    val nextP = state.players.getOrNull(next)
                    if (nextP?.isHuman == true) {
                        _uiState.update { it.copy(currentTurnIndex = next, phase = GamePhase.WAITING_FOR_DRAW) }
                        break
                    } else {
                        _uiState.update { it.copy(currentTurnIndex = next) }
                        continue
                    }
                }

                // 1. Check strategic AI Drop
                if (RummyAi.shouldDrop(actor, state.wildRank, state.config.poolLimit)) {
                    val isFirst = actor.turnsTakenInRound == 0
                    val penalty = if (isFirst) RummyEngine.FIRST_DROP_POINTS else RummyEngine.MIDDLE_DROP_POINTS
                    val dropStatus = if (isFirst) PlayerRoundStatus.FIRST_DROP else PlayerRoundStatus.MIDDLE_DROP
                    val updated = state.players.map { p ->
                        if (p.id == actor.id) {
                            val newTotal = p.totalPoolPoints + penalty
                            p.copy(
                                totalPoolPoints = newTotal,
                                isEliminated = newTotal > state.config.poolLimit,
                                roundStatus = dropStatus,
                                lastRoundPoints = penalty
                            )
                        } else p
                    }
                    _uiState.update {
                        it.copy(
                            players = updated,
                            actionLog = TableActionLog(
                                actor.name,
                                "${if (isFirst) "First Drop" else "Middle Drop"} (+$penalty pts)"
                            )
                        )
                    }
                    val remaining = updated.filter { !it.isEliminated && it.roundStatus == PlayerRoundStatus.PLAYING }
                    if (remaining.size == 1) {
                        concludeLastStandingWinner(updated, remaining.first().id, "Last player standing")
                        break
                    }
                    advanceAfterAiMove(updated, state.currentTurnIndex)
                    continue
                }

                // 2. Draw from Open or Closed
                val topOpen = state.openDiscardPile.lastOrNull()
                val takeOpen = topOpen != null && RummyAi.shouldDrawOpenCard(actor.allCards, topOpen, state.wildRank)
                val drawnCard: PlayingCard
                val nextClosed: List<PlayingCard>
                val nextOpenAfterDraw: List<PlayingCard>
                if (takeOpen && topOpen != null) {
                    drawnCard = topOpen
                    nextClosed = state.closedDeck
                    nextOpenAfterDraw = state.openDiscardPile.dropLast(1)
                } else {
                    val ensured = ensureClosedDeckHasCards(state.closedDeck, state.openDiscardPile)
                    drawnCard = ensured.first.first()
                    nextClosed = ensured.first.drop(1)
                    nextOpenAfterDraw = ensured.second
                }

                val hand14 = actor.allCards + drawnCard

                // 3. Check if AI has a valid winning show!
                val winCheck = RummyEngine.findWinningDiscard(hand14, state.wildRank)
                if (winCheck != null) {
                    val (finishCard, winEval) = winCheck
                    val finalGroups = winEval.groups.map { it.cards }
                    _uiState.update {
                        it.copy(closedDeck = nextClosed, openDiscardPile = nextOpenAfterDraw)
                    }
                    concludeRoundWithWinner(
                        winnerIndex = state.currentTurnIndex,
                        finishCard = finishCard,
                        winnerGroups = finalGroups,
                        winnerEval = winEval
                    )
                    break
                }

                // 4. Otherwise pick smartest discard
                val discard = RummyAi.pickCardToDiscard(hand14, state.wildRank)
                val remaining13 = hand14.filterNot { it.id == discard.id }
                val rearranged = RummyEngine.autoArrangeHand(remaining13, state.wildRank)
                val updatedPlayers = state.players.map { p ->
                    if (p.id == actor.id) {
                        p.copy(groups = rearranged, turnsTakenInRound = p.turnsTakenInRound + 1)
                    } else p
                }

                _uiState.update {
                    it.copy(
                        players = updatedPlayers,
                        closedDeck = nextClosed,
                        openDiscardPile = nextOpenAfterDraw + discard,
                        actionLog = TableActionLog(
                            actor.name,
                            if (takeOpen) "picked ${drawnCard.displayText()} • threw" else "drew • threw",
                            discard.displayText()
                        )
                    )
                }

                val stillPlaying = countStillPlaying(updatedPlayers)
                if (stillPlaying <= 1) break

                val shouldStop = advanceAfterAiMove(updatedPlayers, state.currentTurnIndex)
                if (shouldStop) break
            }
        }
    }

    private fun advanceAfterAiMove(updatedPlayers: List<RummyPlayer>, currentIndex: Int): Boolean {
        val nextSeat = findNextActiveSeat(updatedPlayers, currentIndex)
        val nextPlayer = updatedPlayers.getOrNull(nextSeat)
        val isHumanNext = nextPlayer?.isHuman == true
        _uiState.update {
            it.copy(
                currentTurnIndex = nextSeat,
                phase = if (isHumanNext) GamePhase.WAITING_FOR_DRAW else GamePhase.AI_TURN
            )
        }
        return isHumanNext
    }

    private fun ensureClosedDeckHasCards(
        closed: List<PlayingCard>,
        open: List<PlayingCard>
    ): Pair<List<PlayingCard>, List<PlayingCard>> {
        if (closed.isNotEmpty()) return closed to open
        if (open.size <= 1) return RummyEngine.createShuffledDoubleDeck() to open
        val top = open.last()
        val reshuffled = open.dropLast(1).shuffled()
        return reshuffled to listOf(top)
    }

    // --- ROUND CONCLUSION & POOL 249 ELIMINATION ---

    private fun concludeRoundWithWinner(
        winnerIndex: Int,
        finishCard: PlayingCard,
        winnerGroups: List<List<PlayingCard>>,
        winnerEval: HandEvaluation
    ) {
        aiTurnJob?.cancel()
        val state = _uiState.value
        val winner = state.players[winnerIndex]
        val poolLimit = state.config.poolLimit
        val entries = mutableListOf<RoundEntry>()

        val updatedPlayers = state.players.mapIndexed { idx, player ->
            when {
                player.isEliminated && player.roundStatus == PlayerRoundStatus.ELIMINATED -> {
                    entries.add(
                        RoundEntry(player.id, player.name, 0, player.totalPoolPoints, PlayerRoundStatus.ELIMINATED, false)
                    )
                    player
                }
                idx == winnerIndex -> {
                    entries.add(
                        RoundEntry(player.id, player.name, 0, player.totalPoolPoints, PlayerRoundStatus.WON_ROUND, false)
                    )
                    player.copy(
                        roundStatus = PlayerRoundStatus.WON_ROUND,
                        lastRoundPoints = 0,
                        groups = winnerGroups,
                        winningEval = winnerEval
                    )
                }
                player.roundStatus in listOf(
                    PlayerRoundStatus.FIRST_DROP,
                    PlayerRoundStatus.MIDDLE_DROP,
                    PlayerRoundStatus.WRONG_SHOW
                ) -> {
                    // Penalty already added during drop/wrong show!
                    val newlyOut = player.totalPoolPoints > poolLimit
                    entries.add(
                        RoundEntry(
                            player.id, player.name, player.lastRoundPoints,
                            player.totalPoolPoints, player.roundStatus, newlyOut
                        )
                    )
                    player.copy(isEliminated = newlyOut)
                }
                else -> {
                    // Active loser: count deadwood (auto-arrange for fair AI & player best grouping!)
                    val autoGroups = RummyEngine.autoArrangeHand(player.allCards, state.wildRank)
                    val eval = RummyEngine.evaluateHand(autoGroups, state.wildRank)
                    val pts = if (player.isHuman) {
                        val manualEval = RummyEngine.evaluateHand(player.groups, state.wildRank)
                        minOf(eval.scorePoints, manualEval.scorePoints)
                    } else eval.scorePoints

                    val newTotal = player.totalPoolPoints + pts
                    val newlyOut = !player.isEliminated && newTotal > poolLimit
                    entries.add(
                        RoundEntry(player.id, player.name, pts, newTotal, PlayerRoundStatus.LOST_SHOW, newlyOut)
                    )
                    player.copy(
                        totalPoolPoints = newTotal,
                        isEliminated = newlyOut,
                        roundStatus = PlayerRoundStatus.LOST_SHOW,
                        lastRoundPoints = pts,
                        groups = autoGroups,
                        winningEval = eval
                    )
                }
            }
        }

        val record = RoundRecord(
            roundNumber = state.roundNumber,
            winnerName = winner.name,
            isManualEntry = false,
            note = "Valid Show (${finishCard.displayText()})",
            entries = entries
        )

        finalizeRoundRecord(updatedPlayers, record, finishCard)
    }

    private fun concludeLastStandingWinner(
        playersAfterDrops: List<RummyPlayer>,
        winnerId: Int,
        reason: String
    ) {
        aiTurnJob?.cancel()
        val state = _uiState.value
        val poolLimit = state.config.poolLimit
        val winner = playersAfterDrops.first { it.id == winnerId }
        val entries = mutableListOf<RoundEntry>()

        val updatedPlayers = playersAfterDrops.map { p ->
            when {
                p.id == winnerId -> {
                    entries.add(RoundEntry(p.id, p.name, 0, p.totalPoolPoints, PlayerRoundStatus.WON_ROUND, false))
                    p.copy(roundStatus = PlayerRoundStatus.WON_ROUND, lastRoundPoints = 0)
                }
                p.roundStatus == PlayerRoundStatus.ELIMINATED -> {
                    entries.add(RoundEntry(p.id, p.name, 0, p.totalPoolPoints, PlayerRoundStatus.ELIMINATED, false))
                    p
                }
                else -> {
                    val newlyOut = p.totalPoolPoints > poolLimit
                    entries.add(
                        RoundEntry(p.id, p.name, p.lastRoundPoints, p.totalPoolPoints, p.roundStatus, newlyOut)
                    )
                    p.copy(isEliminated = newlyOut)
                }
            }
        }

        val record = RoundRecord(
            roundNumber = state.roundNumber,
            winnerName = winner.name,
            isManualEntry = false,
            note = reason,
            entries = entries
        )
        finalizeRoundRecord(updatedPlayers, record, null)
    }

    private fun finalizeRoundRecord(
        updatedPlayers: List<RummyPlayer>,
        record: RoundRecord,
        finishCard: PlayingCard?
    ) {
        val alive = updatedPlayers.filter { !it.isEliminated }
        val isChampOver = alive.size <= 1
        val champ = if (isChampOver) {
            alive.firstOrNull() ?: updatedPlayers.minByOrNull { it.totalPoolPoints }
        } else null

        _uiState.update {
            it.copy(
                players = updatedPlayers,
                finishSlotCard = finishCard,
                lastRoundRecord = record,
                roundHistory = it.roundHistory + record,
                phase = if (isChampOver) GamePhase.CHAMPIONSHIP_OVER else GamePhase.ROUND_SUMMARY,
                championPlayer = champ,
                showDeclareConfirmDialog = false,
                showDropConfirmDialog = false,
                actionLog = TableActionLog(record.winnerName, "won Round ${record.roundNumber}!")
            )
        }
    }

    fun proceedNextRound() {
        val state = _uiState.value
        val alive = state.players.filter { !it.isEliminated }
        if (alive.size <= 1) {
            startNewChampionship()
            return
        }
        val nextDealer = findNextActiveSeat(state.players, state.dealerIndex)
        dealCurrentRound(state.players, roundNumber = state.roundNumber + 1, dealerIndex = nextDealer)
    }

    // --- PHYSICAL CARD TABLE POOL 249 SCOREKEEPER ---

    fun recordManualRound(winnerId: Int, addedPoints: Map<Int, Int>, note: String) {
        val state = _uiState.value
        val poolLimit = state.config.poolLimit
        val winner = state.players.firstOrNull { it.id == winnerId } ?: return
        val nextRoundNum = state.roundHistory.size + 1
        val entries = mutableListOf<RoundEntry>()

        val updatedPlayers = state.players.map { p ->
            if (p.isEliminated) {
                entries.add(RoundEntry(p.id, p.name, 0, p.totalPoolPoints, PlayerRoundStatus.ELIMINATED, false))
                p
            } else {
                val add = if (p.id == winnerId) 0 else (addedPoints[p.id] ?: 0).coerceIn(0, 80)
                val newTotal = p.totalPoolPoints + add
                val newlyOut = newTotal > poolLimit
                val status = when {
                    p.id == winnerId -> PlayerRoundStatus.WON_ROUND
                    add == RummyEngine.FIRST_DROP_POINTS -> PlayerRoundStatus.FIRST_DROP
                    add == RummyEngine.MIDDLE_DROP_POINTS -> PlayerRoundStatus.MIDDLE_DROP
                    else -> PlayerRoundStatus.LOST_SHOW
                }
                entries.add(RoundEntry(p.id, p.name, add, newTotal, status, newlyOut))
                p.copy(
                    totalPoolPoints = newTotal,
                    isEliminated = newlyOut,
                    roundStatus = if (newlyOut) PlayerRoundStatus.ELIMINATED else status,
                    lastRoundPoints = add
                )
            }
        }

        val record = RoundRecord(
            roundNumber = nextRoundNum,
            winnerName = winner.name,
            isManualEntry = true,
            note = note.ifBlank { "Manual entry" },
            entries = entries
        )

        val alive = updatedPlayers.filter { !it.isEliminated }
        _uiState.update {
            it.copy(
                players = updatedPlayers,
                roundNumber = nextRoundNum + 1,
                roundHistory = it.roundHistory + record,
                lastRoundRecord = record,
                championPlayer = if (alive.size <= 1) alive.firstOrNull() else null,
                showRecordRoundDialog = false
            )
        }
    }

    fun undoLastRound() {
        val state = _uiState.value
        val last = state.roundHistory.lastOrNull() ?: return
        val newHistory = state.roundHistory.dropLast(1)
        val poolLimit = state.config.poolLimit

        val restoredPlayers = state.players.map { p ->
            val prevTotal = newHistory.sumOf { rec ->
                rec.entries.firstOrNull { it.playerId == p.id }?.pointsAdded ?: 0
            }
            val eliminated = prevTotal > poolLimit
            p.copy(
                totalPoolPoints = prevTotal,
                isEliminated = eliminated,
                lastRoundPoints = newHistory.lastOrNull()?.entries?.firstOrNull { it.playerId == p.id }?.pointsAdded ?: 0,
                roundStatus = if (eliminated) PlayerRoundStatus.ELIMINATED else PlayerRoundStatus.PLAYING
            )
        }

        _uiState.update {
            it.copy(
                players = restoredPlayers,
                roundHistory = newHistory,
                roundNumber = (newHistory.size + 1),
                lastRoundRecord = newHistory.lastOrNull(),
                championPlayer = null
            )
        }
    }

    fun resetPoolScores() {
        aiTurnJob?.cancel()
        _uiState.update { state ->
            state.copy(
                players = buildInitialPlayers(state.config),
                roundHistory = emptyList(),
                lastRoundRecord = null,
                roundNumber = 1,
                hasActiveMatch = false,
                championPlayer = null
            )
        }
    }

    override fun onCleared() {
        aiTurnJob?.cancel()
        super.onCleared()
    }
}
