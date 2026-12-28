package io.xeros.content.games.blackjack;

/** Table rules. A split can make at most four hands. Split aces receive one card each. */
public record Rules(int decks, DealerSoft17 dealerSoft17, Payout blackjackPays,
                    boolean doubleAfterSplit, boolean resplitAces, boolean surrender,
                    boolean dealerPeeksForBlackjack) {
    public enum DealerSoft17 { STAND, HIT }

    public record Payout(int profit, int stake) {
        public Payout {
            if (profit <= 0 || stake <= 0 || profit > 2L * stake) {
                throw new IllegalArgumentException("Invalid blackjack payout");
            }
        }

        long returnFor(long bet) {
            return bet + bet * profit / stake;
        }
    }

    public static final Rules DEFAULT =
            new Rules(6, DealerSoft17.STAND, new Payout(3, 2), true, false, false, true);
    static final int MAX_HANDS = 4;

    public Rules {
        if (decks != 2 && decks != 6 && decks != 8) {
            throw new IllegalArgumentException("Use a 2-, 6-, or 8-deck shoe");
        }
        java.util.Objects.requireNonNull(dealerSoft17);
        java.util.Objects.requireNonNull(blackjackPays);
        if (surrender && !dealerPeeksForBlackjack) {
            throw new IllegalArgumentException("Late surrender requires a dealer peek");
        }
    }
}
