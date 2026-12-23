package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Scoreboard
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.GamePhase
import com.example.game.MainDestination
import com.example.game.MeldType
import com.example.game.PlayingCard
import com.example.game.PlayerRoundStatus
import com.example.game.RummyEngine
import com.example.game.RummyUiState
import com.example.ui.components.EmeraldFeltBackground
import com.example.ui.components.MiniDeckStackPlaceholder
import com.example.ui.components.OpponentSeatBadge
import com.example.ui.components.PlayingCardBack
import com.example.ui.components.PlayingCardFace
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldBright
import com.example.ui.theme.FeltDeep
import com.example.ui.theme.FeltVoid
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryText
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerContainer
import com.example.ui.theme.StatusImpure
import com.example.ui.theme.StatusImpureContainer
import com.example.ui.theme.StatusPure
import com.example.ui.theme.StatusPureContainer
import com.example.ui.theme.StatusSet
import com.example.ui.theme.StatusSetContainer
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceObsidian
import com.example.ui.theme.SurfaceOutline

@Composable
fun GameTableScreen(
    state: RummyUiState,
    onBackToLobby: () -> Unit,
    onNavigate: (MainDestination) -> Unit,
    onDrawClosed: () -> Unit,
    onDrawOpen: () -> Unit,
    onToggleCard: (Int) -> Unit,
    onAutoSort: () -> Unit,
    onSortBySuit: () -> Unit,
    onGroupSelected: () -> Unit,
    onMoveSelected: (Int) -> Unit,
    onDiscard: () -> Unit,
    onRequestDrop: () -> Unit,
    onConfirmDrop: () -> Unit,
    onDismissDrop: () -> Unit,
    onRequestDeclare: () -> Unit,
    onConfirmDeclare: () -> Unit,
    onDismissDeclare: () -> Unit,
    onDismissWrongShow: () -> Unit,
    onNextRound: () -> Unit,
    onNewMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToLobby() }

    val human = state.humanPlayer
    val opponents = remember(state.players) { state.players.filterNot { it.isHuman } }
    val selectedId = state.selectedCardIds.singleOrNull()
    val selectedCard: PlayingCard? = remember(human, selectedId) {
        human?.allCards?.firstOrNull { it.id == selectedId }
    }
    // Evaluate what the hand would look like if the single selected card is discarded to Finish Slot
    val declarePreviewEval = remember(human, selectedId, state.wildRank) {
        if (human == null || selectedId == null || state.phase != GamePhase.WAITING_FOR_DISCARD) null
        else {
            val remainingGroups = human.groups.map { g -> g.filterNot { it.id == selectedId } }
                .filter { it.isNotEmpty() }
            val manual = RummyEngine.evaluateHand(remainingGroups, state.wildRank)
            val auto = RummyEngine.evaluateHand(
                RummyEngine.autoArrangeHand(remainingGroups.flatten(), state.wildRank),
                state.wildRank
            )
            if (manual.isValidDeclaration) manual else auto
        }
    }

    EmeraldFeltBackground(modifier = modifier, showTableOval = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Slim Top HUD Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceObsidian.copy(alpha = 0.88f))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBackToLobby,
                    modifier = Modifier.testTag("table_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_to_lobby),
                        tint = IvoryText
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = FeltDeep,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "R${state.roundNumber} • ${state.config.poolLimit} POOL",
                            color = BrassGoldBright,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = FeltDeep,
                        border = BorderStroke(1.dp, SurfaceOutline)
                    ) {
                        Text(
                            text = "WILD: ${state.wildRank.shortLabel}",
                            color = StatusImpure,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onNavigate(MainDestination.SCOREBOARD) },
                        modifier = Modifier.testTag("table_scoreboard_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Scoreboard,
                            contentDescription = stringResource(R.string.cd_scoreboard_open),
                            tint = BrassGold
                        )
                    }
                    IconButton(
                        onClick = { onNavigate(MainDestination.RULES) },
                        modifier = Modifier.testTag("table_rules_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = stringResource(R.string.cd_rules_open),
                            tint = IvoryMuted
                        )
                    }
                }
            }

            // 2. Opponents Arc (up to 5 seats neatly arranged)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val topRow = if (opponents.size >= 4) opponents.take(3) else opponents
                val sideRow = if (opponents.size >= 4) opponents.drop(3) else emptyList()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    topRow.forEach { opp ->
                        val seatIdx = state.players.indexOfFirst { it.id == opp.id }
                        OpponentSeatBadge(
                            player = opp,
                            poolLimit = state.config.poolLimit,
                            isCurrentTurn = seatIdx == state.currentTurnIndex &&
                                state.phase in listOf(GamePhase.AI_TURN, GamePhase.WAITING_FOR_DRAW, GamePhase.WAITING_FOR_DISCARD),
                            isDealer = seatIdx == state.dealerIndex
                        )
                    }
                }

                if (sideRow.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        sideRow.forEach { opp ->
                            val seatIdx = state.players.indexOfFirst { it.id == opp.id }
                            OpponentSeatBadge(
                                player = opp,
                                poolLimit = state.config.poolLimit,
                                isCurrentTurn = seatIdx == state.currentTurnIndex &&
                                    state.phase in listOf(GamePhase.AI_TURN, GamePhase.WAITING_FOR_DRAW, GamePhase.WAITING_FOR_DISCARD),
                                isDealer = seatIdx == state.dealerIndex
                            )
                        }
                    }
                }
            }

            // 3. Central Felt Arena (Wild Joker + Closed Deck + Open Discard + Finish Slot)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Closed Deck with tucked sideways Wild Cut Joker
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .width(86.dp)
                                    .height(84.dp)
                                    .testTag("draw_closed_deck")
                                    .semantics {
                                        contentDescription = "Closed deck, ${state.closedDeck.size} cards"
                                    }
                                    .clickable(enabled = state.isHumanTurn && state.phase == GamePhase.WAITING_FOR_DRAW) {
                                        onDrawClosed()
                                    }
                            ) {
                                // Wild Joker card tucked beneath and rotated
                                state.cutJokerCard?.let { wild ->
                                    PlayingCardFace(
                                        card = wild,
                                        wildRank = state.wildRank,
                                        width = 48.dp,
                                        height = 68.dp,
                                        isCompact = true,
                                        modifier = Modifier
                                            .offset(x = (-18).dp, y = 4.dp)
                                            .rotate(-18f)
                                    )
                                }
                                // Stacked Closed Deck Back
                                PlayingCardBack(
                                    width = 54.dp,
                                    height = 76.dp,
                                    badgeText = "${state.closedDeck.size}",
                                    modifier = Modifier
                                        .offset(x = 12.dp)
                                        .border(
                                            width = if (state.isHumanTurn && state.phase == GamePhase.WAITING_FOR_DRAW) 2.dp else 0.dp,
                                            color = if (state.isHumanTurn && state.phase == GamePhase.WAITING_FOR_DRAW) BrassGoldBright else Color.Transparent,
                                            shape = RoundedCornerShape(9.dp)
                                        )
                                )
                            }
                            Text(
                                text = "DECK • WILD",
                                color = if (state.isHumanTurn && state.phase == GamePhase.WAITING_FOR_DRAW) BrassGoldBright else IvoryMuted,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        // Open Discard Pile
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val topOpen = state.topOpenCard
                            Box(
                                modifier = Modifier
                                    .size(width = 60.dp, height = 84.dp)
                                    .testTag("draw_open_deck"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (topOpen != null) {
                                    PlayingCardFace(
                                        card = topOpen,
                                        wildRank = state.wildRank,
                                        width = 54.dp,
                                        height = 76.dp,
                                        selected = false,
                                        onClick = if (state.isHumanTurn && state.phase == GamePhase.WAITING_FOR_DRAW) {
                                            onDrawOpen
                                        } else null
                                    )
                                } else {
                                    MiniDeckStackPlaceholder(
                                        label = stringResource(R.string.label_open_pile),
                                        width = 54.dp,
                                        height = 76.dp
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.label_open_pile),
                                color = if (state.isHumanTurn && state.phase == GamePhase.WAITING_FOR_DRAW && topOpen != null) BrassGoldBright else IvoryMuted,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        // Finish / Show Slot
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 60.dp, height = 84.dp)
                                    .testTag("finish_slot"),
                                contentAlignment = Alignment.Center
                            ) {
                                val finCard = state.finishSlotCard
                                if (finCard != null) {
                                    PlayingCardFace(
                                        card = finCard,
                                        wildRank = state.wildRank,
                                        width = 54.dp,
                                        height = 76.dp
                                    )
                                } else {
                                    MiniDeckStackPlaceholder(
                                        label = stringResource(R.string.label_finish_slot),
                                        width = 54.dp,
                                        height = 76.dp,
                                        highlight = declarePreviewEval?.isValidDeclaration == true,
                                        onClick = if (state.isHumanTurn && state.phase == GamePhase.WAITING_FOR_DISCARD && selectedCard != null) {
                                            onRequestDeclare
                                        } else null
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.label_finish_slot),
                                color = if (declarePreviewEval?.isValidDeclaration == true) StatusPure else IvoryMuted,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    // Live Action Log Ticker
                    state.actionLog?.let { log ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = FeltVoid.copy(alpha = 0.68f),
                            border = BorderStroke(0.8.dp, BrassGold.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = log.actorName,
                                    color = BrassGoldBright,
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = log.message,
                                    color = IvoryMuted,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                log.cardLabel?.let { label ->
                                    Text(
                                        text = label,
                                        color = IvoryText,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Wrong Show Notification Banner
            AnimatedVisibility(
                visible = state.showWrongShowBanner != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                state.showWrongShowBanner?.let { msg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(StatusDangerContainer)
                            .border(1.dp, StatusDanger.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = msg,
                            color = StatusDanger,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissWrongShow) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = StatusDanger, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // 4. Player Hand Section (Status Header + Grouped Cards Tray + Action Dock)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                color = SurfaceObsidian.copy(alpha = 0.96f),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (state.isHumanTurn) BrassGold.copy(alpha = 0.6f) else SurfaceOutline
                ),
                tonalElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier.padding(top = 10.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Player Status Line (Pool total, Pure count, Current Hand Deadwood, Turn Cue)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val humanPts = human?.totalPoolPoints ?: 0
                            val danger = humanPts.toFloat() / state.config.poolLimit.toFloat()
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (state.isHumanTurn) BrassGoldBright
                                        else if (human?.isEliminated == true) StatusDanger
                                        else IvoryMuted.copy(alpha = 0.4f)
                                    )
                            )
                            Text(
                                text = when {
                                    human?.isEliminated == true -> "Eliminated ($humanPts/${state.config.poolLimit})"
                                    human?.roundStatus in listOf(
                                        PlayerRoundStatus.FIRST_DROP,
                                        PlayerRoundStatus.MIDDLE_DROP
                                    ) -> "Dropped • Watching Round"
                                    state.phase == GamePhase.WAITING_FOR_DRAW && state.isHumanTurn -> stringResource(R.string.label_your_turn)
                                    state.phase == GamePhase.WAITING_FOR_DISCARD && state.isHumanTurn -> stringResource(R.string.label_your_turn_discard)
                                    else -> "${state.players.getOrNull(state.currentTurnIndex)?.name ?: "Bot"}'s turn..."
                                },
                                color = if (state.isHumanTurn) BrassGoldBright else IvoryMuted,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.humanEvaluation?.let { eval ->
                                val scoreCol = when {
                                    eval.isValidDeclaration -> StatusPure
                                    eval.pureSequenceCount >= 1 -> StatusImpure
                                    else -> StatusDanger
                                }
                                Text(
                                    text = "${eval.scorePoints} pts",
                                    color = scoreCol,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Text(
                                text = "${human?.totalPoolPoints ?: 0}/${state.config.poolLimit}",
                                color = IvoryText,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    // Horizontal Grouped Card Hand Tray
                    if (human != null && human.groups.isNotEmpty() && !human.isEliminated) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            human.groups.forEach { groupCards ->
                                val meldEval = RummyEngine.evaluateGroup(groupCards, state.wildRank)
                                val (badgeText, badgeColor, badgeBg) = when (meldEval.type) {
                                    MeldType.PURE_SEQUENCE -> Triple("PURE ✓", StatusPure, StatusPureContainer)
                                    MeldType.IMPURE_SEQUENCE -> Triple("IMPURE", StatusImpure, StatusImpureContainer)
                                    MeldType.SET -> Triple("SET", StatusSet, StatusSetContainer)
                                    MeldType.INVALID -> Triple("${meldEval.deadwoodPoints} pts", IvoryMuted, SurfaceElevated)
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Meld Validity Chip
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(badgeBg)
                                            .border(0.8.dp, badgeColor.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = badgeText,
                                            color = badgeColor,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                                        )
                                    }

                                    // Fanned cards within this group
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy((-14).dp),
                                        verticalAlignment = Alignment.Bottom,
                                        modifier = Modifier.padding(top = 12.dp)
                                    ) {
                                        groupCards.forEach { card ->
                                            val isSelected = card.id in state.selectedCardIds
                                            PlayingCardFace(
                                                card = card,
                                                wildRank = state.wildRank,
                                                width = 52.dp,
                                                height = 76.dp,
                                                selected = isSelected,
                                                onClick = { onToggleCard(card.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Spectating remaining players…",
                                color = IvoryMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    // Action Dock Row 1: Hand arrangement tools
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DockChipButton(
                            label = stringResource(R.string.action_sort),
                            icon = Icons.AutoMirrored.Filled.Sort,
                            enabled = human != null && !human.isEliminated,
                            onClick = onAutoSort,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sort_button")
                        )
                        DockChipButton(
                            label = "Suits",
                            icon = Icons.Filled.Style,
                            enabled = human != null && !human.isEliminated,
                            onClick = onSortBySuit,
                            modifier = Modifier.weight(0.9f)
                        )
                        DockChipButton(
                            label = stringResource(R.string.action_group),
                            icon = Icons.Filled.Layers,
                            enabled = state.selectedCardIds.isNotEmpty(),
                            highlighted = state.selectedCardIds.size >= 2,
                            onClick = onGroupSelected,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("group_button")
                        )
                        DockChipButton(
                            label = "←",
                            icon = null,
                            enabled = state.selectedCardIds.size == 1,
                            onClick = { onMoveSelected(-1) },
                            modifier = Modifier.width(48.dp)
                        )
                        DockChipButton(
                            label = "→",
                            icon = null,
                            enabled = state.selectedCardIds.size == 1,
                            onClick = { onMoveSelected(1) },
                            modifier = Modifier.width(48.dp)
                        )
                    }

                    // Action Dock Row 2: Turn Actions (Drop OR Discard + Declare)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (state.canHumanDrop) {
                            OutlinedButton(
                                onClick = onRequestDrop,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("drop_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, StatusImpure.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = StatusImpure,
                                    containerColor = StatusImpureContainer.copy(alpha = 0.35f)
                                )
                            ) {
                                Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Drop (${state.humanDropCost} pts)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        } else if (state.isHumanTurn && state.phase == GamePhase.WAITING_FOR_DISCARD) {
                            Button(
                                onClick = onDiscard,
                                enabled = selectedCard != null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("discard_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SurfaceElevated,
                                    contentColor = IvoryText,
                                    disabledContainerColor = SurfaceElevated.copy(alpha = 0.4f),
                                    disabledContentColor = IvoryMuted.copy(alpha = 0.5f)
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (selectedCard != null) IvoryMuted else SurfaceOutline
                                )
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (selectedCard != null) "Discard ${selectedCard.displayText()}" else "Select Card",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }

                            val readyToDeclare = declarePreviewEval?.isValidDeclaration == true
                            Button(
                                onClick = onRequestDeclare,
                                enabled = selectedCard != null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("declare_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (readyToDeclare) StatusPure else BrassGold,
                                    contentColor = FeltVoid,
                                    disabledContainerColor = BrassGold.copy(alpha = 0.25f),
                                    disabledContentColor = IvoryMuted.copy(alpha = 0.4f)
                                )
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (readyToDeclare) "Declare! (0 pts)" else "Declare Show",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        } else {
                            // Subtle quick New Deal button if user is spectating
                            OutlinedButton(
                                onClick = onNewMatch,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SurfaceOutline)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = IvoryMuted)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (state.isHumanTurn) "Tap Deck or Open Pile to Draw" else "Opponents Playing…",
                                    color = if (state.isHumanTurn) BrassGoldBright else IvoryMuted,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOGS ---
    if (state.showDropConfirmDialog) {
        DropConfirmDialog(
            dropPoints = state.humanDropCost,
            currentTotal = human?.totalPoolPoints ?: 0,
            poolLimit = state.config.poolLimit,
            onConfirm = onConfirmDrop,
            onDismiss = onDismissDrop
        )
    }

    if (state.showDeclareConfirmDialog && selectedCard != null) {
        DeclareConfirmDialog(
            isHandValid = declarePreviewEval?.isValidDeclaration == true,
            reason = declarePreviewEval?.summaryMessage ?: "Incomplete melds",
            cardLabel = selectedCard.displayText(),
            onConfirm = onConfirmDeclare,
            onDismiss = onDismissDeclare
        )
    }

    if (state.phase == GamePhase.ROUND_SUMMARY && state.lastRoundRecord != null) {
        val winnerP = state.players.firstOrNull { it.name == state.lastRoundRecord.winnerName }
        RoundSummaryDialog(
            record = state.lastRoundRecord,
            winnerPlayer = winnerP,
            wildRank = state.wildRank,
            poolLimit = state.config.poolLimit,
            onNextRound = onNextRound,
            onOpenScoreboard = { onNavigate(MainDestination.SCOREBOARD) }
        )
    }

    if (state.phase == GamePhase.CHAMPIONSHIP_OVER && state.championPlayer != null) {
        ChampionshipVictoryDialog(
            champion = state.championPlayer,
            players = state.players,
            poolLimit = state.config.poolLimit,
            onPlayAgain = onNewMatch,
            onOpenScoreboard = { onNavigate(MainDestination.SCOREBOARD) }
        )
    }
}

@Composable
private fun DockChipButton(
    label: String,
    icon: ImageVector?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = when {
            !enabled -> SurfaceElevated.copy(alpha = 0.35f)
            highlighted -> BrassGold.copy(alpha = 0.22f)
            else -> SurfaceElevated
        },
        border = BorderStroke(
            width = if (highlighted && enabled) 1.4.dp else 1.dp,
            color = when {
                !enabled -> SurfaceOutline.copy(alpha = 0.4f)
                highlighted -> BrassGold
                else -> SurfaceOutline
            }
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) (if (highlighted) BrassGoldBright else IvoryText) else IvoryMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                color = if (enabled) (if (highlighted) BrassGoldBright else IvoryText) else IvoryMuted.copy(alpha = 0.4f),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                maxLines = 1
            )
        }
    }
}
