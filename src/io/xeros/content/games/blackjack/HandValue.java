package io.xeros.content.games.blackjack;

import java.util.List;

record HandValue(int total, boolean soft) {
    static HandValue of(List<Card> cards) {
        int total = 0;
        boolean ace = false;
        for (Card card : cards) {
            Rank rank = card.getRank();
            total += rank == Rank.ACE ? 1 : rank.getValue();
            ace |= rank == Rank.ACE;
        }
        boolean soft = ace && total <= 11;
        return new HandValue(total + (soft ? 10 : 0), soft);
    }

    static boolean natural(List<Card> cards) {
        return cards.size() == 2 && of(cards).total() == 21;
    }

    static Rank pair(List<Card> cards) {
        return cards.size() == 2 && cards.get(0).getRank() == cards.get(1).getRank()
                ? cards.get(0).getRank() : null;
    }

    boolean dealerHits(Rules rules) {
        return total < 17 || total == 17 && soft && rules.dealerSoft17() == Rules.DealerSoft17.HIT;
    }
}
