package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.HandEvaluation
import com.example.game.MeldType
import com.example.game.PlayerRoundStatus
import com.example.game.Rank
import com.example.game.RoundRecord
import com.example.game.RummyPlayer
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
import com.example.ui.theme.StatusPure
import com.example.ui.theme.StatusPureContainer
import com.example.ui.theme.StatusSet
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceObsidian
import com.example.ui.theme.SurfaceOutline

@Composable
fun RoundSummaryDialog(
    record: RoundRecord,
    winnerPlayer: RummyPlayer?,
    wildRank: Rank,
    poolLimit: Int,
    onNextRound: () -> Unit,
    onOpenScoreboard: () -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceObsidian,
            border = BorderStroke(1.2.dp, BrassGold.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = BrassGoldBright,
                        modifier = Modifier.size(30.dp)
                    )
                    Column {
                        Text(
                            text = "Round ${record.roundNumber} Complete",
                            color = BrassGoldBright,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "${record.winnerName} Wins!",
                            color = IvoryText,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = record.note,
                            color = IvoryMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // Show winner's winning 13-card arrangement if available
                val winningEval: HandEvaluation? = winnerPlayer?.winningEval
                if (winningEval != null && winningEval.groups.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Winning Hand Melds",
                            color = IvoryMuted,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            winningEval.groups.forEach { meld ->
                                val badgeColor = when (meld.type) {
                                    MeldType.PURE_SEQUENCE -> StatusPure
                                    MeldType.IMPURE_SEQUENCE -> StatusImpure
                                    MeldType.SET -> StatusSet
                                    MeldType.INVALID -> StatusDanger
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(badgeColor.copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = when (meld.type) {
                                                MeldType.PURE_SEQUENCE -> "PURE"
                                                MeldType.IMPURE_SEQUENCE -> "IMPURE"
                                                MeldType.SET -> "SET"
                                                MeldType.INVALID -> "DEAD"
                                            },
                                            color = badgeColor,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
                                        meld.cards.forEach { card ->
                                            PlayingCardFace(
                                                card = card,
                                                wildRank = wildRank,
                                                width = 38.dp,
                                                height = 54.dp,
                                                isCompact = true
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Player Score Breakdown
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Pool $poolLimit Standings",
                        color = IvoryMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                    record.entries.sortedBy { it.cumulativeTotal }.forEach { entry ->
                        val isWinner = entry.status == PlayerRoundStatus.WON_ROUND
                        val rowBg = when {
                            isWinner -> StatusPureContainer.copy(alpha = 0.65f)
                            entry.newlyEliminated -> StatusDangerContainer.copy(alpha = 0.7f)
                            else -> SurfaceElevated.copy(alpha = 0.8f)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(rowBg)
                                .border(
                                    0.8.dp,
                                    if (isWinner) StatusPure.copy(alpha = 0.5f)
                                    else if (entry.newlyEliminated) StatusDanger.copy(alpha = 0.5f)
                                    else SurfaceOutline,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = entry.playerName,
                                        color = IvoryText,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    if (entry.newlyEliminated) {
                                        Text(
                                            text = "OUT!",
                                            color = StatusDanger,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                                val sub = when (entry.status) {
                                    PlayerRoundStatus.WON_ROUND -> "Valid Show • 0 pts"
                                    PlayerRoundStatus.FIRST_DROP -> "First Drop"
                                    PlayerRoundStatus.MIDDLE_DROP -> "Middle Drop"
                                    PlayerRoundStatus.WRONG_SHOW -> "Wrong Show Penalty"
                                    PlayerRoundStatus.ELIMINATED -> "Previously Eliminated"
                                    else -> "Count Penalty"
                                }
                                Text(
                                    text = sub,
                                    color = IvoryMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isWinner) "0" else "+${entry.pointsAdded}",
                                    color = if (isWinner) StatusPure else StatusImpure,
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "${entry.cumulativeTotal}/$poolLimit",
                                    color = if (entry.cumulativeTotal > poolLimit) StatusDanger else IvoryText,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenScoreboard,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SurfaceOutline)
                    ) {
                        Text(
                            text = stringResource(R.string.tab_scoreboard),
                            color = IvoryText,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Button(
                        onClick = onNextRound,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("next_round_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassGold,
                            contentColor = FeltVoid
                        )
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(
                            text = stringResource(R.string.action_next_round),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChampionshipVictoryDialog(
    champion: RummyPlayer,
    players: List<RummyPlayer>,
    poolLimit: Int,
    onPlayAgain: () -> Unit,
    onOpenScoreboard: () -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(26.dp),
            color = SurfaceObsidian,
            border = BorderStroke(1.5.dp, BrassGold)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_trophy_banner),
                        contentDescription = stringResource(R.string.cd_trophy_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, SurfaceObsidian)
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$poolLimit POOL CHAMPION",
                            color = BrassGoldBright,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = champion.name,
                            color = IvoryText,
                            style = MaterialTheme.typography.displayMedium
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (champion.isHuman) {
                            "Magnificent play! You outlasted the entire table under $poolLimit points."
                        } else {
                            "${champion.name} survived the $poolLimit-point elimination pool with ${champion.totalPoolPoints} pts."
                        },
                        color = IvoryMuted,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(4.dp))

                    players.sortedBy { it.totalPoolPoints }.forEachIndexed { idx, p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (idx == 0) FeltDeep else SurfaceElevated.copy(alpha = 0.7f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${idx + 1}  ${p.name}",
                                color = if (idx == 0) BrassGoldBright else IvoryText,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${p.totalPoolPoints} pts",
                                color = if (p.isEliminated) StatusDanger else StatusPure,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassGold,
                            contentColor = FeltVoid
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.action_play_again),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    TextButton(onClick = onOpenScoreboard) {
                        Text("Inspect Full Scoreboard", color = BrassGoldBright)
                    }
                }
            }
        }
    }
}

@Composable
fun DropConfirmDialog(
    dropPoints: Int,
    currentTotal: Int,
    poolLimit: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val willEliminate = currentTotal + dropPoints > poolLimit
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceObsidian,
        icon = {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = if (willEliminate) StatusDanger else StatusImpure)
        },
        title = {
            Text(
                text = if (dropPoints == 20) "First Drop (+20 pts)?" else "Middle Drop (+40 pts)?",
                color = IvoryText
            )
        },
        text = {
            Text(
                text = buildString {
                    append("Your pool total will go from $currentTotal to ${currentTotal + dropPoints} / $poolLimit.")
                    if (willEliminate) {
                        append("\n\nWarning: This will exceed $poolLimit pts and eliminate you from the pool!")
                    }
                },
                color = IvoryMuted
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (willEliminate) StatusDanger else StatusImpure,
                    contentColor = FeltVoid
                )
            ) {
                Text(stringResource(R.string.action_drop))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = IvoryMuted)
            }
        }
    )
}

@Composable
fun DeclareConfirmDialog(
    isHandValid: Boolean,
    reason: String,
    cardLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceObsidian,
        icon = {
            Icon(
                imageVector = if (isHandValid) Icons.Filled.EmojiEvents else Icons.Filled.Warning,
                contentDescription = null,
                tint = if (isHandValid) StatusPure else StatusDanger
            )
        },
        title = {
            Text(
                text = if (isHandValid) "Declare Valid Show?" else "Risky Declaration!",
                color = IvoryText
            )
        },
        text = {
            Text(
                text = if (isHandValid) {
                    "Discard $cardLabel to the Finish Slot and claim Round Victory with 0 points!"
                } else {
                    "Warning: Your remaining 13 cards are NOT valid yet ($reason).\nDeclaring now triggers a Wrong Show penalty of +80 points!"
                },
                color = IvoryMuted
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isHandValid) StatusPure else StatusDanger,
                    contentColor = FeltVoid
                )
            ) {
                Text(if (isHandValid) "Declare Show!" else "Declare Anyway (+80)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = IvoryMuted)
            }
        }
    )
}
