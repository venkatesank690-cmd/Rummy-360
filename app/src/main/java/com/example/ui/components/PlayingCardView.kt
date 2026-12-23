package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.PlayingCard
import com.example.game.Rank
import com.example.game.RummyEngine
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldBright
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderSelected
import com.example.ui.theme.CardBorderWild
import com.example.ui.theme.CardIvory
import com.example.ui.theme.CardIvoryShadow
import com.example.ui.theme.CardJokerPurple
import com.example.ui.theme.CardSuitBlack
import com.example.ui.theme.CardSuitRed
import com.example.ui.theme.DisplaySerifFont
import com.example.ui.theme.FeltVoid

@Composable
fun PlayingCardFace(
    card: PlayingCard,
    wildRank: Rank,
    modifier: Modifier = Modifier,
    width: Dp = 54.dp,
    height: Dp = 78.dp,
    selected: Boolean = false,
    isCompact: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val isWild = RummyEngine.isWildJoker(card, wildRank)
    val liftY by animateDpAsState(
        targetValue = if (selected) (-12).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
        label = "card_lift"
    )
    val borderColor = when {
        selected -> CardBorderSelected
        isWild -> CardBorderWild
        else -> CardBorder
    }
    val borderWidth = if (selected) 2.5.dp else if (isWild) 1.5.dp else 1.dp
    val cornerRadius = if (isCompact) 6.dp else 9.dp
    val shape = RoundedCornerShape(cornerRadius)
    val suitInk = when {
        card.isPrintedJoker -> CardJokerPurple
        card.suit.isRed -> CardSuitRed
        else -> CardSuitBlack
    }

    val clickableMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else Modifier

    Surface(
        modifier = modifier
            .offset(y = liftY)
            .size(width = width, height = height)
            .shadow(
                elevation = if (selected) 10.dp else 4.dp,
                shape = shape,
                ambientColor = if (selected) BrassGold else Color.Black,
                spotColor = if (selected) BrassGold else Color.Black
            )
            .clip(shape)
            .then(clickableMod),
        shape = shape,
        color = CardIvory,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CardIvory, CardIvoryShadow.copy(alpha = 0.45f))
                    )
                )
        ) {
            if (card.isPrintedJoker) {
                PrintedJokerContent(isCompact = isCompact)
            } else {
                // Top-left rank & suit index
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = if (isCompact) 3.dp else 4.dp, top = if (isCompact) 2.dp else 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy((-3).dp)
                ) {
                    Text(
                        text = card.rank.shortLabel,
                        color = suitInk,
                        fontFamily = DisplaySerifFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isCompact) 11.sp else 14.sp,
                        lineHeight = if (isCompact) 12.sp else 15.sp
                    )
                    Text(
                        text = card.suit.symbol,
                        color = suitInk,
                        fontSize = if (isCompact) 9.sp else 12.sp,
                        lineHeight = if (isCompact) 10.sp else 12.sp
                    )
                }

                // Center large suit pip
                Text(
                    text = card.suit.symbol,
                    color = suitInk.copy(alpha = 0.92f),
                    fontSize = if (isCompact) 18.sp else 26.sp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = if (isCompact) 4.dp else 5.dp)
                )

                // Wild cut joker badge in top-right corner
                if (isWild) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(if (isCompact) 2.dp else 3.dp)
                            .size(if (isCompact) 12.dp else 16.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(BrassGoldBright, CardBorderWild))
                            )
                            .border(0.5.dp, FeltVoid.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Wild Joker",
                            tint = FeltVoid,
                            modifier = Modifier.size(if (isCompact) 8.dp else 10.dp)
                        )
                    }
                }

                // Bottom-right subtle rank mirror (only on full cards)
                if (!isCompact) {
                    Text(
                        text = card.rank.shortLabel,
                        color = suitInk.copy(alpha = 0.55f),
                        fontFamily = DisplaySerifFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 4.dp, bottom = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PrintedJokerContent(isCompact: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFFF3E8FF), CardIvory)
                )
            )
            .padding(if (isCompact) 2.dp else 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "Printed Joker",
                tint = CardJokerPurple,
                modifier = Modifier.size(if (isCompact) 16.dp else 24.dp)
            )
            Text(
                text = if (isCompact) "JK" else "JOKER",
                color = CardJokerPurple,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (isCompact) 7.sp else 9.sp,
                    letterSpacing = 0.5.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PlayingCardBack(
    modifier: Modifier = Modifier,
    width: Dp = 54.dp,
    height: Dp = 78.dp,
    badgeText: String? = null,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(9.dp)
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier
            .size(width = width, height = height)
            .shadow(6.dp, shape)
            .clip(shape)
            .then(clickMod),
        shape = shape,
        border = BorderStroke(1.2.dp, BrassGold.copy(alpha = 0.7f)),
        color = FeltVoid
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_card_back),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (badgeText != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(FeltVoid.copy(alpha = 0.85f))
                        .border(0.8.dp, BrassGold.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = BrassGoldBright,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
fun MiniDeckStackPlaceholder(
    label: String,
    modifier: Modifier = Modifier,
    width: Dp = 54.dp,
    height: Dp = 78.dp,
    highlight: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(9.dp)
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(shape)
            .background(
                if (highlight) BrassGold.copy(alpha = 0.16f) else FeltVoid.copy(alpha = 0.35f)
            )
            .border(
                width = if (highlight) 1.6.dp else 1.dp,
                color = if (highlight) BrassGold else BrassGold.copy(alpha = 0.35f),
                shape = shape
            )
            .then(clickMod),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                color = if (highlight) BrassGoldBright else BrassGold.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center
            )
        }
    }
}
