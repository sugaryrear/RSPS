package io.xeros.content.games.blackjack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

final class BlackjackRound {
    enum Result { BLACKJACK, WIN, PUSH, LOSS, SURRENDER }

    static final class Hand {
        final List<Card> cards = new ArrayList<>();
        long bet;
        boolean split;
        boolean splitAces;
        boolean surrendered;

        Hand(long bet) {
            this.bet = bet;
        }

        int total() {
            return HandValue.of(cards).total();
        }

        boolean natural() {
            return !split && HandValue.natural(cards);
        }
    }

    final List<Card> dealer = new ArrayList<>();
    final List<Hand> hands = new ArrayList<>();
    private final Supplier<Card> draw;
    private final Rules rules;
    private int active;

    BlackjackRound(Rules rules, Supplier<Card> draw, long bet) {
        this.rules = rules;
        this.draw = draw;
        Hand hand = new Hand(bet);
        hands.add(hand);
        hand.cards.add(draw.get());
        dealer.add(draw.get());
        hand.cards.add(draw.get());
        dealer.add(draw.get());
        int upcard = dealer.get(0).getRank().getValue();
        if (hand.natural() || rules.dealerPeeksForBlackjack() && upcard >= 10 && dealerHasBlackjack()) {
            active = hands.size();
        }
    }

    Hand current() {
        return hands.get(active);
    }

    int handNumber() {
        return active + 1;
    }

    boolean playerTurn() {
        return active < hands.size();
    }

    boolean dealerHasBlackjack() {
        return HandValue.natural(dealer);
    }

    boolean canDouble() {
        Hand hand = current();
        return hand.cards.size() == 2 && !hand.splitAces && (!hand.split || rules.doubleAfterSplit());
    }

    boolean canSplit() {
        Hand hand = current();
        Rank pair = HandValue.pair(hand.cards);
        return pair != null && hands.size() < Rules.MAX_HANDS
                && (pair != Rank.ACE || !hand.split || rules.resplitAces());
    }

    boolean canSurrender() {
        Hand hand = current();
        return rules.surrender() && !hand.split && hand.cards.size() == 2;
    }

    boolean canHit() {
        return !current().splitAces;
    }

    void hit() {
        current().cards.add(draw.get());
        if (current().total() >= 21) {
            stand();
        }
    }

    void stand() {
        active++;
        skipFinishedHands();
    }

    void doubleDown() {
        Hand hand = current();
        hand.bet *= 2;
        hand.cards.add(draw.get());
        stand();
    }

    void split() {
        Hand hand = current();
        Hand next = new Hand(hand.bet);
        hand.split = next.split = true;
        hand.splitAces = next.splitAces = hand.cards.get(0).getRank() == Rank.ACE;
        next.cards.add(hand.cards.remove(1));
        hand.cards.add(draw.get());
        hands.add(active + 1, next);
        skipFinishedHands();
    }

    private void skipFinishedHands() {
        while (playerTurn()) {
            Hand hand = current();
            if (hand.cards.size() == 1) {
                hand.cards.add(draw.get());
            }
            if (hand.total() < 21 && (!hand.splitAces || canSplit())) {
                return;
            }
            active++;
        }
    }

    void surrender() {
        current().surrendered = true;
        stand();
    }

    void playDealer() {
        if (!dealerHasBlackjack() && hands.stream().anyMatch(
                hand -> !hand.surrendered && !hand.natural() && hand.total() <= 21)) {
            while (HandValue.of(dealer).dealerHits(rules)) {
                dealer.add(draw.get());
            }
        }
    }

    Result result(Hand hand) {
        if (hand.surrendered) return Result.SURRENDER;
        if (hand.total() > 21) return Result.LOSS;
        if (dealerHasBlackjack()) return hand.natural() ? Result.PUSH : Result.LOSS;
        if (hand.natural()) return Result.BLACKJACK;
        int dealerTotal = HandValue.of(dealer).total();
        if (dealerTotal > 21 || hand.total() > dealerTotal) return Result.WIN;
        return hand.total() == dealerTotal ? Result.PUSH : Result.LOSS;
    }

    long returned(Hand hand, Result result) {
        return switch (result) {
            case BLACKJACK -> rules.blackjackPays().returnFor(hand.bet);
            case WIN -> hand.bet * 2;
            case PUSH -> hand.bet;
            case LOSS -> 0;
            case SURRENDER -> hand.bet / 2;
        };
    }
}
