package com.example

import com.example.game.MeldType
import com.example.game.PlayingCard
import com.example.game.Rank
import com.example.game.RummyEngine
import com.example.game.Suit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RummyEngineTest {

    private var idCounter = 1
    private fun card(rank: Rank, suit: Suit): PlayingCard = PlayingCard(idCounter++, suit, rank, 0)

    @Test
    fun doubleDeckHas106UniqueCards() {
        val deck = RummyEngine.createShuffledDoubleDeck()
        assertEquals(106, deck.size)
        assertEquals(106, deck.map { it.id }.toSet().size)
        assertEquals(2, deck.count { it.isPrintedJoker })
    }

    @Test
    fun pureSequencesHandleAceLowAndAceHighButRejectWrapAround() {
        val aceLow = listOf(card(Rank.ACE, Suit.SPADES), card(Rank.TWO, Suit.SPADES), card(Rank.THREE, Suit.SPADES))
        val aceHigh = listOf(card(Rank.QUEEN, Suit.HEARTS), card(Rank.KING, Suit.HEARTS), card(Rank.ACE, Suit.HEARTS))
        val wrapAround = listOf(card(Rank.KING, Suit.CLUBS), card(Rank.ACE, Suit.CLUBS), card(Rank.TWO, Suit.CLUBS))

        assertEquals(MeldType.PURE_SEQUENCE, RummyEngine.evaluateGroup(aceLow, Rank.FIVE).type)
        assertEquals(MeldType.PURE_SEQUENCE, RummyEngine.evaluateGroup(aceHigh, Rank.FIVE).type)
        assertEquals(MeldType.INVALID, RummyEngine.evaluateGroup(wrapAround, Rank.FIVE).type)
    }

    @Test
    fun impureSequenceUsesWildAndPrintedJokers() {
        val withWild = listOf(card(Rank.FOUR, Suit.DIAMONDS), card(Rank.EIGHT, Suit.CLUBS), card(Rank.SIX, Suit.DIAMONDS))
        val evalWild = RummyEngine.evaluateGroup(withWild, wildRank = Rank.EIGHT)
        assertEquals(MeldType.IMPURE_SEQUENCE, evalWild.type)
        assertEquals(0, evalWild.deadwoodPoints)

        val withPrinted = listOf(card(Rank.TEN, Suit.SPADES), card(Rank.JOKER, Suit.JOKER), card(Rank.QUEEN, Suit.SPADES))
        assertEquals(MeldType.IMPURE_SEQUENCE, RummyEngine.evaluateGroup(withPrinted, Rank.THREE).type)
    }

    @Test
    fun setRejectsDuplicateNaturalSuits() {
        val validSet = listOf(card(Rank.KING, Suit.SPADES), card(Rank.KING, Suit.HEARTS), card(Rank.KING, Suit.CLUBS))
        val dupSuit = listOf(card(Rank.KING, Suit.SPADES), card(Rank.KING, Suit.SPADES), card(Rank.KING, Suit.CLUBS))
        assertEquals(MeldType.SET, RummyEngine.evaluateGroup(validSet, Rank.TWO).type)
        assertEquals(MeldType.INVALID, RummyEngine.evaluateGroup(dupSuit, Rank.TWO).type)
    }

    @Test
    fun valid13CardShowRequiresPureSequenceAndScoresZero() {
        val pure = listOf(card(Rank.FIVE, Suit.HEARTS), card(Rank.SIX, Suit.HEARTS), card(Rank.SEVEN, Suit.HEARTS))
        val impure = listOf(card(Rank.TWO, Suit.SPADES), card(Rank.THREE, Suit.SPADES), card(Rank.NINE, Suit.CLUBS))
        val set1 = listOf(card(Rank.JACK, Suit.SPADES), card(Rank.JACK, Suit.HEARTS), card(Rank.JACK, Suit.DIAMONDS))
        val set2 = listOf(card(Rank.KING, Suit.SPADES), card(Rank.KING, Suit.HEARTS), card(Rank.KING, Suit.CLUBS), card(Rank.KING, Suit.DIAMONDS))

        val eval = RummyEngine.evaluateHand(listOf(pure, impure, set1, set2), wildRank = Rank.NINE)
        assertTrue(eval.isValidDeclaration)
        assertEquals(0, eval.scorePoints)
        assertEquals(1, eval.pureSequenceCount)
        assertEquals(2, eval.totalSequenceCount)
    }

    @Test
    fun missingPureSequenceCapsFullCountAt80() {
        val impure1 = listOf(card(Rank.TWO, Suit.SPADES), card(Rank.THREE, Suit.SPADES), card(Rank.JOKER, Suit.JOKER))
        val bigDead = listOf(
            card(Rank.KING, Suit.HEARTS), card(Rank.QUEEN, Suit.HEARTS), card(Rank.JACK, Suit.DIAMONDS),
            card(Rank.ACE, Suit.CLUBS), card(Rank.TEN, Suit.SPADES), card(Rank.TEN, Suit.CLUBS),
            card(Rank.KING, Suit.SPADES), card(Rank.QUEEN, Suit.DIAMONDS), card(Rank.ACE, Suit.HEARTS),
            card(Rank.JACK, Suit.CLUBS)
        )
        val eval = RummyEngine.evaluateHand(listOf(impure1, bigDead), wildRank = Rank.FOUR)
        assertFalse(eval.isValidDeclaration)
        assertEquals(80, eval.scorePoints)
    }

    @Test
    fun autoArrangePreservesAll13Cards() {
        val deck = RummyEngine.createShuffledDoubleDeck()
        val hand = deck.take(13)
        val arranged = RummyEngine.autoArrangeHand(hand, Rank.SEVEN)
        assertEquals(hand.map { it.id }.toSet(), arranged.flatten().map { it.id }.toSet())
    }
}
