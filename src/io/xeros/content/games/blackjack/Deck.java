package io.xeros.content.games.blackjack;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class Deck {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final List<Card> cards = new ArrayList<>();
    private final int decks;

    Deck(int decks) {
        this.decks = decks;
    }

    void prepareRound() {
        // Reserve enough cards for all four player hands and the dealer to finish.
        // With two decks, even the 50 lowest cards exceed five hands of 31 points.
        int reserve = decks == 2 ? 50 : 105;
        if (cards.size() > Math.max(reserve, decks * 52 / 4)) {
            return;
        }

        cards.clear();
        for (int i = 0; i < decks; i++) {
            for (Suit suit : Suit.values()) {
                for (Rank rank : Rank.values()) {
                    cards.add(new Card(rank, suit));
                }
            }
        }
        // Collections.shuffle uses the backwards Fisher-Yates shuffle.
        Collections.shuffle(cards, RANDOM);
        dealCard(); // Burn once when a new shoe is put in play.
    }

    Card dealCard() {
        return cards.remove(cards.size() - 1);
    }
}
