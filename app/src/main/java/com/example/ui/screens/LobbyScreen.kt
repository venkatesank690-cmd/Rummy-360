package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Scoreboard
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.MainDestination
import com.example.game.RummyUiState
import com.example.ui.components.EmeraldFeltBackground
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldBright
import com.example.ui.theme.BrassGoldContainer
import com.example.ui.theme.FeltDeep
import com.example.ui.theme.FeltVoid
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryText
import com.example.ui.theme.StatusPure
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceObsidian
import com.example.ui.theme.SurfaceOutline

@Composable
fun LobbyScreen(
    state: RummyUiState,
    onPlayerCountChange: (Int) -> Unit,
    onPoolLimitChange: (Int) -> Unit,
    onStartMatch: () -> Unit,
    onResumeMatch: () -> Unit,
    onNavigate: (MainDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    EmeraldFeltBackground(modifier = modifier, showTableOval = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Luxury Hero Card Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.4f)),
                tonalElevation = 8.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rummy_hero),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        FeltVoid.copy(alpha = 0.55f),
                                        FeltVoid.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                            .clip(RoundedCornerShape(50))
                            .background(FeltVoid.copy(alpha = 0.78f))
                            .border(1.dp, BrassGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(StatusPure)
                        )
                        Text(
                            text = "${state.config.playerCount}-PLAYER • ${state.config.poolLimit} POOL",
                            color = BrassGoldBright,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Rummy 249",
                            color = IvoryText,
                            style = MaterialTheme.typography.displayLarge
                        )
                        Text(
                            text = "13-Card Indian Pool Rummy • Out at ${state.config.poolLimit + 1}+ pts",
                            color = BrassGoldBright.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Primary Play Action(s)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = if (state.hasActiveMatch) onResumeMatch else onStartMatch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("play_now_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = FeltVoid
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = if (state.hasActiveMatch) {
                            "${stringResource(R.string.action_resume_game)} (Round ${state.roundNumber})"
                        } else {
                            stringResource(R.string.action_play_now)
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onNavigate(MainDestination.SCOREBOARD) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("open_scorekeeper_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceObsidian.copy(alpha = 0.7f),
                            contentColor = IvoryText
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Scoreboard,
                            contentDescription = null,
                            tint = BrassGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.action_scorekeeper),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = { onNavigate(MainDestination.RULES) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("open_rules_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SurfaceOutline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceObsidian.copy(alpha = 0.7f),
                            contentColor = IvoryText
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = IvoryMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.tab_rules),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Table Setup Panel
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SurfaceObsidian.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, SurfaceOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Groups,
                            contentDescription = null,
                            tint = BrassGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Table Configuration",
                            color = IvoryText,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    // Player count selector (2-6, default 6)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Players at Table",
                            color = IvoryMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (2..6).forEach { count ->
                                val selected = state.config.playerCount == count
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) BrassGoldContainer else SurfaceElevated)
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) BrassGold else SurfaceOutline,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onPlayerCountChange(count) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$count",
                                        color = if (selected) BrassGoldBright else IvoryMuted,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }

                    // Pool limit selector (101 / 201 / 249 default)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pool Elimination Limit",
                            color = IvoryMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(101, 201, 249).forEach { limit ->
                                val selected = state.config.poolLimit == limit
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) BrassGoldContainer else SurfaceElevated)
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) BrassGold else SurfaceOutline,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onPoolLimitChange(limit) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$limit",
                                            color = if (selected) BrassGoldBright else IvoryMuted,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            text = "pts",
                                            color = IvoryMuted.copy(alpha = 0.7f),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Scoring Rules Summary Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickStatBadge(label = "FIRST DROP", value = "20", modifier = Modifier.weight(1f))
                QuickStatBadge(label = "MID DROP", value = "40", modifier = Modifier.weight(1f))
                QuickStatBadge(label = "FULL COUNT", value = "80", modifier = Modifier.weight(1f))
                QuickStatBadge(label = "DECKS", value = "2+2", modifier = Modifier.weight(1f))
            }

            if (state.hasActiveMatch && state.roundHistory.isNotEmpty()) {
                val leader = state.players.filter { !it.isEliminated }.minByOrNull { it.totalPoolPoints }
                if (leader != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(MainDestination.SCOREBOARD) },
                        shape = RoundedCornerShape(16.dp),
                        color = FeltDeep.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = BrassGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Current Pool Leader",
                                    color = IvoryMuted,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "${leader.name} • ${leader.totalPoolPoints}/${state.config.poolLimit} pts",
                                    color = IvoryText,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = "VIEW →",
                                color = BrassGoldBright,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun QuickStatBadge(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceObsidian.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, SurfaceOutline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                color = BrassGoldBright,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = label,
                color = IvoryMuted.copy(alpha = 0.8f),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}
