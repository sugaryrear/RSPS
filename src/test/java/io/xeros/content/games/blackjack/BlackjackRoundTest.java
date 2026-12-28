package io.xeros.content.games.blackjack;

import org.junit.Test;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import static io.xeros.content.games.blackjack.BlackjackRound.Result.*;
import static io.xeros.content.games.blackjack.Rank.*;
import static org.junit.Assert.*;

public class BlackjackRoundTest {
    @Test
    public void acesCanAllCountAsOneAndExactlyOneCanCountAsEleven() {
        assertEquals(new HandValue(12, true), HandValue.of(cards(ACE, ACE)));
        assertEquals(new HandValue(12, false), HandValue.of(cards(ACE, ACE, KING)));
        assertEquals(new HandValue(21, false), HandValue.of(cards(ACE, ACE, ACE, NINE, NINE)));
    }

    @Test
    public void pairDetectionUsesRanksAndIgnoresSuits() {
        assertEquals(FIVE, HandValue.pair(List.of(new Card(FIVE, Suit.CLUBS), new Card(FIVE, Suit.HEARTS))));
        assertNull(HandValue.pair(cards(JACK, KING)));
        assertNull(HandValue.pair(cards(TWO, TWO, TWO)));
    }

    @Test
    public void naturalPaysThreeToTwoAndTwentyOneAfterAHitPaysEvenMoney() {
        BlackjackRound natural = deal(Rules.DEFAULT, ACE, TEN, KING, NINE);
        BlackjackRound.Hand hand = natural.hands.get(0);
        assertFalse(natural.playerTurn());
        assertEquals(BLACKJACK, natural.result(hand));
        assertEquals(250, natural.returned(hand, BLACKJACK));

        BlackjackRound normal = deal(Rules.DEFAULT, FIVE, TEN, SIX, NINE, KING);
        normal.hit();
        normal.playDealer();
        hand = normal.hands.get(0);
        assertFalse(hand.natural());
        assertEquals(WIN, normal.result(hand));
        assertEquals(200, normal.returned(hand, WIN));
    }

    @Test
    public void dealerPeekEndsRoundAndTwoNaturalsPush() {
        BlackjackRound round = deal(Rules.DEFAULT, EIGHT, ACE, EIGHT, QUEEN);
        assertFalse(round.playerTurn());
        assertEquals(LOSS, round.result(round.hands.get(0)));
        assertEquals(100, round.hands.get(0).bet);

        round = deal(Rules.DEFAULT, ACE, KING, QUEEN, ACE);
        BlackjackRound.Hand hand = round.hands.get(0);
        assertEquals(PUSH, round.result(hand));
        assertEquals(100, round.returned(hand, PUSH));
    }

    @Test
    public void dealerDrawsBelowSeventeenEvenWhenAheadAndEqualTotalsPush() {
        BlackjackRound round = deal(Rules.DEFAULT, SEVEN, NINE, EIGHT, SEVEN, TEN);
        round.stand();
        round.playDealer();
        assertEquals(26, HandValue.of(round.dealer).total());
        assertEquals(WIN, round.result(round.hands.get(0)));

        round = deal(Rules.DEFAULT, TEN, JACK, NINE, NINE);
        round.stand();
        round.playDealer();
        assertEquals(PUSH, round.result(round.hands.get(0)));
    }

    @Test
    public void dealerSoftSeventeenRespectsRules() {
        BlackjackRound s17 = deal(Rules.DEFAULT, KING, ACE, EIGHT, SIX);
        s17.stand();
        s17.playDealer();
        assertEquals(new HandValue(17, true), HandValue.of(s17.dealer));

        BlackjackRound h17 = deal(rules(Rules.DealerSoft17.HIT, true), KING, ACE, EIGHT, SIX, THREE);
        h17.stand();
        h17.playDealer();
        assertEquals(new HandValue(20, true), HandValue.of(h17.dealer));
    }

    @Test
    public void splitAcesReceiveOneCardEachAndPayEvenMoneyOnTwentyOne() {
        BlackjackRound round = deal(Rules.DEFAULT, ACE, TEN, ACE, NINE, KING, ACE);
        round.split();
        assertFalse(round.playerTurn());
        assertEquals(2, round.hands.size());
        BlackjackRound.Hand hand = round.hands.get(0);
        assertEquals(21, hand.total());
        assertFalse(hand.natural());
        assertEquals(WIN, round.result(hand));
        assertEquals(2, round.hands.get(1).cards.size());
        assertEquals(12, round.hands.get(1).total());
    }

    @Test
    public void doubleAfterSplitFollowsRulesAndDrawsExactlyOneCard() {
        BlackjackRound round = deal(Rules.DEFAULT, EIGHT, TEN, EIGHT, SIX, THREE, KING, TWO, FIVE);
        round.split();
        assertTrue(round.canDouble());
        round.doubleDown();
        assertEquals(2, round.handNumber());
        assertEquals(200, round.hands.get(0).bet);
        assertEquals(3, round.hands.get(0).cards.size());
        round.stand();
        round.playDealer();
        assertEquals(PUSH, round.result(round.hands.get(0)));

        round = deal(rules(Rules.DealerSoft17.STAND, false), EIGHT, TEN, EIGHT, SIX, THREE);
        round.split();
        assertFalse(round.canDouble());
    }

    @Test
    public void strategyUsesTheUpcardAndFallsBackWhenDoublingIsUnavailable() {
        assertEquals("Stand", BasicStrategy.suggest(cards(FIVE, NINE), FOUR, true, false, true));
        assertEquals("Hit", BasicStrategy.suggest(cards(FIVE, NINE), ACE, true, false, true));
        assertEquals("Stand", BasicStrategy.suggest(cards(ACE, SEVEN), FOUR, true, false, false));
        assertEquals("Split", BasicStrategy.suggest(cards(SIX, SIX), SEVEN, true, true, true));
    }

    private static Rules rules(Rules.DealerSoft17 soft17, boolean das) {
        return new Rules(2, soft17, Rules.DEFAULT.blackjackPays(), das, false, false, true);
    }

    private static BlackjackRound deal(Rules rules, Rank... ranks) {
        Iterator<Card> cards = cards(ranks).iterator();
        return new BlackjackRound(rules, cards::next, 100);
    }

    private static List<Card> cards(Rank... ranks) {
        return Arrays.stream(ranks).map(rank -> new Card(rank, Suit.CLUBS)).toList();
    }
}
