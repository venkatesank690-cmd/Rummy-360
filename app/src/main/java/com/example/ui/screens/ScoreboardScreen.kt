package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Scoreboard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.PlayerRoundStatus
import com.example.game.RummyPlayer
import com.example.game.RummyUiState
import com.example.ui.components.EmeraldFeltBackground
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldBright
import com.example.ui.theme.BrassGoldContainer
import com.example.ui.theme.FeltDeep
import com.example.ui.theme.FeltVoid
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryText
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerContainer
import com.example.ui.theme.StatusImpure
import com.example.ui.theme.StatusPure
import com.example.ui.theme.StatusPureContainer
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceObsidian
import com.example.ui.theme.SurfaceOutline

@Composable
fun ScoreboardScreen(
    state: RummyUiState,
    onBack: () -> Unit,
    onOpenRecordDialog: () -> Unit,
    onDismissRecordDialog: () -> Unit,
    onSaveManualRound: (winnerId: Int, points: Map<Int, Int>, note: String) -> Unit,
    onUndoLastRound: () -> Unit,
    onResetPool: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val sortedPlayers = remember(state.players) {
        state.players.sortedWith(
            compareBy<RummyPlayer> { it.isEliminated }.thenBy { it.totalPoolPoints }
        )
    }
    val poolLimit = state.config.poolLimit

    EmeraldFeltBackground(modifier = modifier, showTableOval = false) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_to_lobby),
                                tint = IvoryText
                            )
                        }
                        Column {
                            Text(
                                text = "Pool $poolLimit Standings",
                                color = IvoryText,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "${state.activePlayersCount} of ${state.players.size} safe • Out at ${poolLimit + 1}+",
                                color = BrassGoldBright,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Row {
                        if (state.roundHistory.isNotEmpty()) {
                            IconButton(
                                onClick = onUndoLastRound,
                                modifier = Modifier.testTag("undo_round_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = stringResource(R.string.action_undo_round),
                                    tint = IvoryMuted
                                )
                            }
                            IconButton(
                                onClick = onResetPool,
                                modifier = Modifier.testTag("reset_pool_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = stringResource(R.string.action_reset_pool),
                                    tint = StatusDanger
                                )
                            }
                        }
                    }
                }
            }

            // Record Round CTA (for physical card table scorekeeping!)
            item {
                Button(
                    onClick = onOpenRecordDialog,
                    enabled = state.activePlayersCount >= 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("record_round_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = FeltVoid
                    )
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${stringResource(R.string.action_record_round)} #${state.roundHistory.size + 1}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Player Progress Bars toward 249 limit
            items(sortedPlayers, key = { it.id }) { player ->
                val progress = (player.totalPoolPoints.toFloat() / poolLimit.toFloat()).coerceIn(0f, 1f)
                val barColor = when {
                    player.isEliminated -> StatusDanger
                    progress >= 0.72f -> StatusImpure
                    else -> StatusPure
                }
                val rank = sortedPlayers.indexOfFirst { it.id == player.id } + 1
                val budgetLeft = (poolLimit - player.totalPoolPoints).coerceAtLeast(0)

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (player.isEliminated) StatusDangerContainer.copy(alpha = 0.4f) else SurfaceObsidian.copy(alpha = 0.9f),
                    border = BorderStroke(
                        width = if (rank == 1 && !player.isEliminated) 1.4.dp else 1.dp,
                        color = if (rank == 1 && !player.isEliminated) BrassGold.copy(alpha = 0.7f) else SurfaceOutline
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (rank == 1 && !player.isEliminated) BrassGoldContainer else SurfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (rank == 1 && !player.isEliminated) {
                                        Icon(
                                            Icons.Filled.EmojiEvents,
                                            contentDescription = "Leader",
                                            tint = BrassGoldBright,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "#$rank",
                                            color = IvoryMuted,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = player.name,
                                            color = IvoryText,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        if (player.isEliminated) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(StatusDangerContainer)
                                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                            ) {
                                                Text("OUT", color = StatusDanger, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (player.isEliminated) {
                                            "Exceeded $poolLimit pts limit"
                                        } else {
                                            "$budgetLeft pts remaining before elimination"
                                        },
                                        color = IvoryMuted,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${player.totalPoolPoints}",
                                    color = barColor,
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Text(
                                    text = "/ $poolLimit",
                                    color = IvoryMuted,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = barColor,
                            trackColor = SurfaceElevated,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }

            // Round History Log
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.label_round_history),
                    color = BrassGoldBright,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (state.roundHistory.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceObsidian.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, SurfaceOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Scoreboard,
                                contentDescription = null,
                                tint = BrassGold.copy(alpha = 0.7f),
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_no_rounds_yet),
                                color = IvoryMuted,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(state.roundHistory.reversed(), key = { it.roundNumber }) { record ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceObsidian.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, SurfaceOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Round ${record.roundNumber} • ${record.winnerName} Won",
                                    color = IvoryText,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (record.isManualEntry) "Manual" else "Table",
                                    color = BrassGold,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                record.entries.forEach { entry ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (entry.status == PlayerRoundStatus.WON_ROUND) StatusPureContainer
                                                else FeltDeep
                                            )
                                            .padding(vertical = 6.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = entry.playerName.take(3),
                                            color = IvoryMuted,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (entry.status == PlayerRoundStatus.WON_ROUND) "W"
                                            else if (entry.status == PlayerRoundStatus.ELIMINATED) "—"
                                            else "+${entry.pointsAdded}",
                                            color = when (entry.status) {
                                                PlayerRoundStatus.WON_ROUND -> StatusPure
                                                PlayerRoundStatus.ELIMINATED -> IvoryMuted.copy(alpha = 0.4f)
                                                else -> if (entry.newlyEliminated) StatusDanger else StatusImpure
                                            },
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (state.showRecordRoundDialog) {
        RecordManualRoundDialog(
            players = state.players.filter { !it.isEliminated },
            roundNumber = state.roundHistory.size + 1,
            onSave = onSaveManualRound,
            onDismiss = onDismissRecordDialog
        )
    }
}

@Composable
private fun RecordManualRoundDialog(
    players: List<RummyPlayer>,
    roundNumber: Int,
    onSave: (winnerId: Int, points: Map<Int, Int>, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    var winnerId by remember { mutableStateOf(players.firstOrNull()?.id ?: 0) }
    val pointInputs = remember {
        mutableStateMapOf<Int, String>().apply {
            players.forEach { put(it.id, "20") }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceObsidian,
            border = BorderStroke(1.2.dp, BrassGold.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Record Round #$roundNumber",
                    color = IvoryText,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Tap the winner (0 pts) and set each opponent's count (0–80 pts).",
                    color = IvoryMuted,
                    style = MaterialTheme.typography.bodySmall
                )

                players.forEach { player ->
                    val isWinner = player.id == winnerId
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isWinner) StatusPureContainer.copy(alpha = 0.55f) else SurfaceElevated,
                        border = BorderStroke(1.dp, if (isWinner) StatusPure else SurfaceOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = player.name,
                                    color = IvoryText,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isWinner) StatusPure else FeltDeep)
                                        .border(1.dp, if (isWinner) StatusPure else SurfaceOutline, RoundedCornerShape(8.dp))
                                        .clickable { winnerId = player.id }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isWinner) "WINNER • 0" else "Set Winner",
                                        color = if (isWinner) FeltVoid else IvoryMuted,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }

                            if (!isWinner) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(20 to "D20", 40 to "M40", 80 to "F80").forEach { (valPts, chipLabel) ->
                                        val isSet = pointInputs[player.id] == valPts.toString()
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSet) BrassGoldContainer else FeltDeep)
                                                .border(
                                                    1.dp,
                                                    if (isSet) BrassGold else SurfaceOutline,
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .clickable { pointInputs[player.id] = valPts.toString() }
                                                .padding(horizontal = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = chipLabel,
                                                color = if (isSet) BrassGoldBright else IvoryMuted,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = pointInputs[player.id].orEmpty(),
                                        onValueChange = { raw ->
                                            val digits = raw.filter { it.isDigit() }.take(2)
                                            val clamped = digits.toIntOrNull()?.coerceIn(0, 80)?.toString() ?: ""
                                            pointInputs[player.id] = clamped
                                        },
                                        label = { Text("Pts") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrassGold,
                                            unfocusedBorderColor = SurfaceOutline,
                                            focusedTextColor = IvoryText,
                                            unfocusedTextColor = IvoryText
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.action_cancel), color = IvoryMuted)
                    }
                    Button(
                        onClick = {
                            val map = players.associate { p ->
                                p.id to if (p.id == winnerId) 0 else (pointInputs[p.id]?.toIntOrNull() ?: 0).coerceIn(0, 80)
                            }
                            onSave(winnerId, map, "Manual scorekeeper entry")
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("save_manual_round_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassGold,
                            contentColor = FeltVoid
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.action_save_round),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
