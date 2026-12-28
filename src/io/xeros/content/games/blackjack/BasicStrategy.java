package io.xeros.content.games.blackjack;

import java.util.List;

/** Total-dependent strategy for the default double-deck S17 peek game. */
final class BasicStrategy {
    private BasicStrategy() {}

    static String suggest(List<Card> cards, Rank upcard, boolean hit, boolean split,
                          boolean doubleDown) {
        int dealer = upcard.getValue();
        Rank pair = HandValue.pair(cards);
        if (split && splitPair(pair, dealer)) return "Split";
        if (!hit) return "Stand";

        HandValue value = HandValue.of(cards);
        int total = value.total();
        if (value.soft()) {
            if (total >= 19) return "Stand";
            if (total == 18) {
                if (doubleDown && dealer >= 3 && dealer <= 6) return "Double";
                return dealer <= 8 || dealer == 11 && cards.size() > 2 ? "Stand" : "Hit";
            }
            int minimum = total == 17 ? 3 : total >= 14 ? 4 : 5;
            return doubleDown && dealer >= minimum && dealer <= 6 ? "Double" : "Hit";
        }

        if (total >= 17) return "Stand";
        if (total >= 13) return dealer <= 6 ? "Stand" : "Hit";
        if (total == 12) return dealer >= 4 && dealer <= 6 ? "Stand" : "Hit";
        if (doubleDown && (total == 11 || total == 10 && dealer <= 9
                || total == 9 && dealer <= 6)) return "Double";
        return "Hit";
    }

    private static boolean splitPair(Rank pair, int dealer) {
        return switch (pair) {
            case ACE, EIGHT -> true;
            case NINE -> dealer <= 9 && dealer != 7;
            case SEVEN -> dealer <= 8;
            case SIX -> dealer <= 7;
            case FOUR -> dealer >= 5 && dealer <= 6;
            case THREE, TWO -> dealer <= 7;
            default -> false;
        };
    }
}
