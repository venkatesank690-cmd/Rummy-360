package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.PlayingCard
import com.example.game.Rank
import com.example.game.Suit
import com.example.ui.components.EmeraldFeltBackground
import com.example.ui.components.PlayingCardFace
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldBright
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryText
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusImpure
import com.example.ui.theme.StatusPure
import com.example.ui.theme.StatusSet
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceObsidian
import com.example.ui.theme.SurfaceOutline

@Composable
fun RulesScreen(
    poolLimit: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    EmeraldFeltBackground(modifier = modifier, showTableOval = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        text = "Rummy $poolLimit Guide",
                        color = IvoryText,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "6 Players • 2 Decks • 13 Cards Each",
                        color = BrassGoldBright,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Objective Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceObsidian.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("How to Win a Show", color = BrassGoldBright, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Arrange all 13 cards into valid sequences and sets. A valid declaration requires at least 2 sequences — and at least 1 of them MUST be a Pure Sequence (no joker substitution).",
                        color = IvoryMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Pure Sequence Visual Example
            RuleMeldExampleCard(
                badge = "PURE SEQUENCE",
                badgeColor = StatusPure,
                description = "3 or more consecutive cards of the same suit with zero joker substitution. Both A-2-3 and Q-K-A are valid. K-A-2 is NOT valid.",
                wildRank = Rank.EIGHT,
                sampleCards = listOf(
                    PlayingCard(901, Suit.HEARTS, Rank.FIVE, 0),
                    PlayingCard(902, Suit.HEARTS, Rank.SIX, 0),
                    PlayingCard(903, Suit.HEARTS, Rank.SEVEN, 0)
                )
            )

            // Impure Sequence Visual Example
            RuleMeldExampleCard(
                badge = "IMPURE SEQUENCE",
                badgeColor = StatusImpure,
                description = "3 or more consecutive cards of the same suit using a Printed Joker or Wild Cut Joker (e.g., 8♣ when 8 is wild) to fill a gap.",
                wildRank = Rank.EIGHT,
                sampleCards = listOf(
                    PlayingCard(911, Suit.SPADES, Rank.FOUR, 0),
                    PlayingCard(912, Suit.SPADES, Rank.FIVE, 0),
                    PlayingCard(913, Suit.CLUBS, Rank.EIGHT, 0),
                    PlayingCard(914, Suit.SPADES, Rank.SEVEN, 0)
                )
            )

            // Set Visual Example
            RuleMeldExampleCard(
                badge = "VALID SET",
                badgeColor = StatusSet,
                description = "3 or 4 cards of the same rank in different suits. Duplicate suits are not allowed among natural cards.",
                wildRank = Rank.EIGHT,
                sampleCards = listOf(
                    PlayingCard(921, Suit.SPADES, Rank.QUEEN, 0),
                    PlayingCard(922, Suit.HEARTS, Rank.QUEEN, 0),
                    PlayingCard(923, Suit.DIAMONDS, Rank.QUEEN, 0)
                )
            )

            // Pool 249 Penalties Table
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceObsidian.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, SurfaceOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Pool $poolLimit Scoring & Elimination", color = BrassGoldBright, style = MaterialTheme.typography.titleMedium)
                    PenaltyRow("Valid Show (Winner)", "0 pts", StatusPure)
                    PenaltyRow("First Drop (before 1st draw)", "20 pts", StatusImpure)
                    PenaltyRow("Middle Drop (later turns)", "40 pts", StatusImpure)
                    PenaltyRow("Wrong Show / Full Count Cap", "80 pts", StatusDanger)
                    PenaltyRow("Elimination Threshold", "${poolLimit + 1}+ pts", StatusDanger)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Card Values: A, K, Q, J = 10 pts • Number cards 2–10 = face value • Printed & Wild Jokers = 0 pts. Players remain safe up to $poolLimit points; the last player remaining wins the pool!",
                        color = IvoryMuted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun RuleMeldExampleCard(
    badge: String,
    badgeColor: Color,
    description: String,
    wildRank: Rank,
    sampleCards: List<PlayingCard>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceObsidian.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(badgeColor.copy(alpha = 0.18f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(badge, color = badgeColor, style = MaterialTheme.typography.labelSmall)
            }
            Text(description, color = IvoryMuted, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sampleCards.forEach { card ->
                    PlayingCardFace(
                        card = card,
                        wildRank = wildRank,
                        width = 48.dp,
                        height = 68.dp,
                        isCompact = true
                    )
                }
            }
        }
    }
}

@Composable
private fun PenaltyRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceElevated.copy(alpha = 0.75f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = IvoryText, style = MaterialTheme.typography.bodyMedium)
        Text(value, color = valueColor, style = MaterialTheme.typography.labelMedium)
    }
}
