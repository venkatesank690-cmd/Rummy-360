package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.PlayerRoundStatus
import com.example.game.RummyPlayer
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldBright
import com.example.ui.theme.FeltCenterGlow
import com.example.ui.theme.FeltDeep
import com.example.ui.theme.FeltPrimary
import com.example.ui.theme.FeltRail
import com.example.ui.theme.FeltVoid
import com.example.ui.theme.IvoryMuted
import com.example.ui.theme.IvoryText
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerContainer
import com.example.ui.theme.StatusImpure
import com.example.ui.theme.StatusPure
import com.example.ui.theme.StatusPureContainer
import com.example.ui.theme.SurfaceObsidian

private val SeatAvatarColors = listOf(
    Color(0xFFB38B3A),
    Color(0xFF0F766E),
    Color(0xFF9F1239),
    Color(0xFF1D4ED8),
    Color(0xFF6D28D9),
    Color(0xFFB45309)
)

@Composable
fun EmeraldFeltBackground(
    modifier: Modifier = Modifier,
    showTableOval: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(FeltCenterGlow, FeltPrimary, FeltDeep, FeltVoid),
                    radius = 1200f
                )
            )
    ) {
        if (showTableOval) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val insetX = size.width * 0.045f
                val insetY = size.height * 0.14f
                val tableW = size.width - insetX * 2
                val tableH = size.height * 0.44f

                // Outer walnut rail shadow
                drawRoundRect(
                    color = FeltRail.copy(alpha = 0.38f),
                    topLeft = Offset(insetX - 10f, insetY - 10f),
                    size = Size(tableW + 20f, tableH + 20f),
                    cornerRadius = CornerRadius(tableW * 0.25f, tableW * 0.25f),
                    style = Stroke(width = 12f)
                )
                // Inner brass inlay line
                drawRoundRect(
                    color = BrassGold.copy(alpha = 0.22f),
                    topLeft = Offset(insetX + 8f, insetY + 8f),
                    size = Size(tableW - 16f, tableH - 16f),
                    cornerRadius = CornerRadius(tableW * 0.23f, tableW * 0.23f),
                    style = Stroke(width = 2f)
                )
                // Overhead warm spotlight sheen
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            BrassGold.copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, insetY + tableH / 2f),
                        radius = tableW * 0.55f
                    ),
                    topLeft = Offset(insetX, insetY),
                    size = Size(tableW, tableH)
                )
            }
        }
        content()
    }
}

@Composable
fun OpponentSeatBadge(
    player: RummyPlayer,
    poolLimit: Int,
    isCurrentTurn: Boolean,
    isDealer: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            player.isEliminated -> StatusDanger.copy(alpha = 0.45f)
            isCurrentTurn -> BrassGoldBright
            player.roundStatus == PlayerRoundStatus.WON_ROUND -> StatusPure
            else -> BrassGold.copy(alpha = 0.22f)
        },
        animationSpec = tween(220),
        label = "seat_border"
    )
    val avatarColor = SeatAvatarColors.getOrElse(player.accentHexIndex % SeatAvatarColors.size) { BrassGold }
    val dangerRatio = (player.totalPoolPoints.toFloat() / poolLimit.toFloat()).coerceIn(0f, 1f)
    val ptsColor = when {
        player.isEliminated -> StatusDanger
        dangerRatio >= 0.72f -> StatusImpure
        else -> IvoryText
    }
    val seatAlpha = if (player.isEliminated || player.roundStatus in listOf(
            PlayerRoundStatus.FIRST_DROP,
            PlayerRoundStatus.MIDDLE_DROP
        )
    ) 0.58f else 1f

    Surface(
        modifier = modifier
            .widthIn(min = 66.dp, max = 96.dp)
            .alpha(seatAlpha),
        shape = RoundedCornerShape(12.dp),
        color = if (isCurrentTurn) SurfaceObsidian.copy(alpha = 0.96f) else SurfaceObsidian.copy(alpha = 0.80f),
        border = BorderStroke(if (isCurrentTurn) 2.dp else 1.dp, borderColor),
        tonalElevation = if (isCurrentTurn) 6.dp else 2.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(avatarColor)
                        .border(1.2.dp, if (isCurrentTurn) BrassGoldBright else Color.White.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (player.roundStatus == PlayerRoundStatus.WON_ROUND) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Winner",
                            tint = BrassGoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(
                            text = player.initials,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                        )
                    }
                }
                if (isDealer) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(BrassGold)
                            .border(0.6.dp, FeltVoid, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "D",
                            color = FeltVoid,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Text(
                text = player.name,
                color = IvoryText,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "${player.totalPoolPoints}",
                    color = ptsColor,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                )
                Text(
                    text = "/$poolLimit",
                    color = IvoryMuted.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp)
                )
            }

            when {
                player.isEliminated -> StatusTinyPill("OUT", StatusDanger, StatusDangerContainer)
                player.roundStatus == PlayerRoundStatus.FIRST_DROP -> StatusTinyPill("DROP 20", StatusImpure, SurfaceObsidian)
                player.roundStatus == PlayerRoundStatus.MIDDLE_DROP -> StatusTinyPill("DROP 40", StatusImpure, SurfaceObsidian)
                player.roundStatus == PlayerRoundStatus.WRONG_SHOW -> StatusTinyPill("WRONG 80", StatusDanger, StatusDangerContainer)
                player.roundStatus == PlayerRoundStatus.WON_ROUND -> StatusTinyPill("WIN", StatusPure, StatusPureContainer)
                else -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Layers,
                        contentDescription = null,
                        tint = BrassGold.copy(alpha = 0.8f),
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = "${player.handSize}",
                        color = IvoryMuted,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusTinyPill(text: String, textColor: Color, bg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .border(0.6.dp, textColor.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp)
        )
    }
}
