package io.xeros.content.games.blackjack;

import io.xeros.Configuration;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Connects the blackjack round to player actions, GP, and the table interface. */
public class BJManager {
    public static final int INTERFACE = 60950;
    private static final int COINS = 995;
    // At most four split hands, each doubled and each paying back twice its stake.
    private static final long MAX_BET = Integer.MAX_VALUE / (4L * Rules.MAX_HANDS);
    private static final int DEALER_ROW = 60990;
    private static final int PLAYER_ROW = 61011;
    private static final int HAND_LABEL = 61032;
    private static final int SHOE_X = 409;
    private static final int DEALER_Y = 61;
    private static final int PLAYER_Y = 201;
    private static final int DEAL_TICKS = 20;

    private final Player player;
    private final Rules rules;
    private final Deck shoe;
    private BlackjackRound round;
    private boolean settled;
    private CycleEventContainer pendingDeal;
    private final List<Card> displayedDealer = new ArrayList<>();
    private final List<Card> displayedPlayer = new ArrayList<>();
    private final Set<Card> shownCards = new HashSet<>();

    public BJManager(Player player) {
        this(player, Rules.DEFAULT);
    }

    public BJManager(Player player, Rules rules) {
        this.player = player;
        this.rules = rules;
        this.shoe = new Deck(rules.decks());
    }

    public void open() {
        if (Configuration.DISABLE_BLACKJACK && round == null) {
            return;
        }
        boolean alreadyOpen = player.isInterfaceOpen(INTERFACE);
        player.getPA().showInterface(INTERFACE);
        if (!player.isInterfaceOpen(INTERFACE)) {
            return;
        }
        player.getPA().sendInterfaceHidden(61033, !rules.surrender());
        sendStats();
        if (round == null || settled && !alreadyOpen) {
            clearTable();
        } else if (!settled && pendingDeal == null && round.playerTurn()) {
            showDecision();
        }
    }

    public void showRules() {
        if (!player.isInterfaceOpen(INTERFACE)) return;
        player.sendMessage("[BJ] " + rules.decks() + " decks. Dealer "
                + (rules.dealerSoft17() == Rules.DealerSoft17.STAND ? "stands" : "hits") + " on soft 17.");
        player.sendMessage("[BJ] Blackjack pays " + rules.blackjackPays().profit() + ":"
                + rules.blackjackPays().stake() + ". Equal hands push.");
        player.sendMessage("[BJ] " + (rules.doubleAfterSplit() ? "Double after split allowed." : "No double after split.")
                + " Four hands maximum.");
        player.sendMessage("[BJ] Split aces receive one card each. "
                + (rules.resplitAces() ? "Ace resplits allowed." : "No ace resplits."));
        player.sendMessage("[BJ] " + (rules.dealerPeeksForBlackjack() ? "Dealer peeks on Ace or ten." : "No dealer peek.")
                + (rules.surrender() ? " Late surrender allowed." : " No surrender."));
        player.sendMessage("[BJ] No insurance or even money. Wagers must allow exact whole-GP payouts.");
    }

    public void placeBet(long amount) {
        if (Configuration.DISABLE_BLACKJACK || !player.isInterfaceOpen(INTERFACE)) return;
        if (settled && pendingDeal != null) {
            player.sendErrorMessage("Wait for the cards to return to the deck.");
            return;
        }
        if (round != null && !settled) {
            player.sendErrorMessage("Finish your current blackjack round first.");
            return;
        }
        if (amount <= 0 || amount > MAX_BET) {
            player.sendErrorMessage("Your blackjack bet must be between 1 and " + String.format(Locale.US, "%,d", MAX_BET) + " GP.");
            return;
        }
        Rules.Payout payout = rules.blackjackPays();
        if (amount * payout.profit() % payout.stake() != 0 || rules.surrender() && amount % 2 != 0) {
            player.sendErrorMessage("Choose a bet with an exact whole-GP payout. The default table requires even GP.");
            return;
        }
        if (!takeBet(amount)) return;

        shoe.prepareRound();
        round = new BlackjackRound(rules, shoe::dealCard, amount);
        settled = false;
        resetTable();
        showDealtHand(round.hands.get(0));
    }

    public void hit() {
        if (!canAct() || !round.canHit()) return;
        BlackjackRound.Hand hand = round.current();
        round.hit();
        showDealtHand(hand);
    }

    public void stand() {
        if (!canAct()) return;
        round.stand();
        advance();
    }

    public void doubleDown() {
        if (!canAct()) return;
        if (!round.canDouble()) {
            player.sendErrorMessage("You can't double this blackjack hand.");
            return;
        }
        if (!takeBet(round.current().bet)) return;

        BlackjackRound.Hand hand = round.current();
        round.doubleDown();
        showDealtHand(hand);
    }

    public void split() {
        if (!canAct()) return;
        if (!round.canSplit()) {
            player.sendErrorMessage("You can't split this blackjack hand.");
            return;
        }
        if (!takeBet(round.current().bet)) return;

        BlackjackRound.Hand hand = round.current();
        round.split();
        showDealtHand(hand);
    }

    public void surrender() {
        if (!canAct() || !round.canSurrender()) return;
        round.surrender();
        advance();
    }

    public void close() {
        if (player.isInterfaceOpen(INTERFACE)) {
            finishPendingRound();
            player.getPA().closeAllWindows();
        }
    }

    /** Finish outstanding hands before the player leaves the game. */
    public void finishPendingRound() {
        if (pendingDeal != null) {
            pendingDeal.stop();
            pendingDeal = null;
        }
        if (round == null || settled) return;
        while (round.playerTurn()) {
            round.stand();
        }
        round.playDealer();
        settle();
    }

    private boolean canAct() {
        return player.isInterfaceOpen(INTERFACE) && pendingDeal == null && round != null && round.playerTurn();
    }

    private boolean takeBet(long amount) {
        if (player.getItems().getInventoryCount(COINS) < amount) {
            player.sendErrorMessage("You don't have enough GP for that blackjack bet.");
            return false;
        }
        player.getItems().deleteItem2(COINS, Math.toIntExact(amount));
        sendBalance();
        return true;
    }

    private void showDealtHand(BlackjackRound.Hand hand) {
        render(hand, false);
        // Let the card reach this hand before switching hands or revealing the dealer.
        afterDeal(this::advance);
    }

    private void afterDeal(Runnable next) {
        pendingDeal = new CycleEventContainer(-1, this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                pendingDeal = null;
                if (player.isInterfaceOpen(INTERFACE)) {
                    next.run();
                } else {
                    finishPendingRound();
                }
            }
        }, 2);
        CycleEventHandler.getSingleton().addEvent(pendingDeal);
    }

    private void advance() {
        if (round.playerTurn()) {
            showDecision();
        } else {
            round.playDealer();
            showDealerCards(2);
        }
    }

    private void showDealerCards(int visibleCount) {
        if (visibleCount == round.dealer.size()) {
            settle();
            return;
        }

        BlackjackRound.Hand hand = round.hands.get(round.hands.size() - 1);
        render(hand, round.dealer.subList(0, visibleCount + 1), true);
        afterDeal(() -> showDealerCards(visibleCount + 1));
    }

    private void settle() {
        settled = true;
        long returned = 0;
        long wagered = 0;
        int number = 0;
        if (player.debugMessage) {
            player.sendMessage("[BJ] Dealer upcard - " + describe(round.dealer.get(0)));
            sendCards("Dealer hand (" + HandValue.of(round.dealer).total() + ")", round.dealer);
        }
        for (BlackjackRound.Hand hand : round.hands) {
            BlackjackRound.Result result = round.result(hand);
            long payout = round.returned(hand, result);
            wagered += hand.bet;
            returned += payout;
            switch (result) {
                case BLACKJACK, WIN -> player.BjWins++;
                case LOSS, SURRENDER -> player.BjLoss++;
                case PUSH -> { }
            }
            String name = result.name().toLowerCase(Locale.ROOT);
            player.sendMessage("[BJ] Hand " + ++number + " (" + hand.total() + ") - " + name
                    + ". Returned " + String.format(Locale.US, "%,d", payout) + " GP.");
            if (player.debugMessage) {
                sendCards("Your cards", hand.cards);
            }
        }
        long net = returned - wagered;
        player.BjPay += net;
        if (returned > 0) {
            player.getItems().addItemUnderAnyCircumstance(COINS, Math.toIntExact(returned));
        }
        if (player.isInterfaceOpen(INTERFACE)) {
            render(round.hands.get(round.hands.size() - 1), true);
            sendStats();
            if (net < 0) {
                returnRowToShoe(DEALER_ROW, displayedDealer.size());
                returnRowToShoe(PLAYER_ROW, displayedPlayer.size());
                afterDeal(this::clearTable);
            }
        }
    }

    private void showDecision() {
        BlackjackRound.Hand hand = round.current();
        render(hand, false);
        showDebugSuggestion();
    }

    public void showDebugSuggestion() {
        if (!player.debugMessage || !canAct()) return;
        BlackjackRound.Hand hand = round.current();
        Card upcard = round.dealer.get(0);
        HandValue value = HandValue.of(hand.cards);
        player.sendMessage("[BJ] Dealer upcard - " + describe(upcard) + ". Hole card face down.");
        sendCards("Your cards (" + (value.soft() ? "soft " : "hard ") + value.total() + ")", hand.cards);
        if (Rules.DEFAULT.equals(rules)) {
            long balance = player.getItems().getInventoryCount(COINS);
            boolean canAddBet = balance >= hand.bet;
            String suggestion = BasicStrategy.suggest(hand.cards, upcard.getRank(), round.canHit(),
                    round.canSplit() && canAddBet, round.canDouble() && canAddBet);
            player.sendMessage("[BJ] Suggestion: " + suggestion);
        }
    }

    private void returnRowToShoe(int base, int count) {
        for (int i = 0; i < count; i++) {
            player.getPA().runClientScript(35, INTERFACE, base + i,
                    -10, -10, SHOE_X, DEALER_Y, DEAL_TICKS, true);
        }
    }

    private void clearTable() {
        resetTable();
        player.getPA().sendString(60983, "0");
        player.getPA().sendString(60984, "0");
        player.getPA().sendString(HAND_LABEL, "");
    }

    private void resetTable() {
        player.getPA().runClientScript(13_031);
        displayedDealer.clear();
        displayedPlayer.clear();
        shownCards.clear();
    }

    private void render(BlackjackRound.Hand hand, boolean reveal) {
        // A null slot is the face-down hole card. Its face is sent only on reveal.
        render(hand, reveal ? round.dealer : Arrays.asList(round.dealer.get(0), null), reveal);
    }

    private void render(BlackjackRound.Hand hand, List<Card> dealerRow, boolean reveal) {
        drawRow(dealerRow, displayedDealer, DEALER_ROW, DEALER_Y);
        drawRow(hand.cards, displayedPlayer, PLAYER_ROW, PLAYER_Y);
        int dealerTotal = reveal ? HandValue.of(dealerRow).total()
                : round.dealer.get(0).getRank().getValue();
        player.getPA().sendString(60983, String.valueOf(dealerTotal));
        player.getPA().sendString(60984, String.valueOf(hand.total()));
        player.getPA().sendString(HAND_LABEL, round.hands.size() == 1 ? ""
                : "Hand " + (round.hands.indexOf(hand) + 1) + " / " + round.hands.size());
    }

    private void drawRow(List<Card> cards, List<Card> displayed, int base, int y) {
        int spacing = cardSpacing(cards.size());
        int previousSpacing = cardSpacing(displayed.size());
        for (int i = 0; i < cards.size(); i++) {
            Card card = cards.get(i);
            boolean newSlot = i >= displayed.size();
            boolean changed = newSlot || displayed.get(i) != card;
            boolean revealHoleCard = base == DEALER_ROW && i == 1 && !newSlot && displayed.get(i) == null;
            int widget = base + i;
            if (changed && card != null) {
                player.getPA().runClientScript(13_030, widget, card.getSpriteId());
            }
            boolean deal = changed && shownCards.add(card) && !revealHoleCard;
            int x = 187 + spacing * i;
            if (deal) {
                player.getPA().runClientScript(35, INTERFACE, widget, SHOE_X, DEALER_Y, x, y, DEAL_TICKS, false);
            } else if (newSlot || changed && !revealHoleCard || spacing != previousSpacing) {
                player.getPA().runClientScript(35, INTERFACE, widget, -10, -10, x, y, 0, false);
            }
            if (newSlot) {
                player.getPA().sendInterfaceHidden(widget, false);
            }
        }
        for (int i = cards.size(); i < displayed.size(); i++) {
            player.getPA().sendInterfaceHidden(base + i, true);
        }
        displayed.clear();
        displayed.addAll(cards);
    }

    private static int cardSpacing(int cards) {
        return Math.min(23, 220 / Math.max(1, cards - 1));
    }

    private void sendBalance() {
        player.getPA().sendString(60982, " " + Misc.getPriceFormat(player.getItems().getInventoryCount(COINS)));
    }

    private void sendStats() {
        sendBalance();
        player.getPA().sendString(60969, "@gre@" + player.BjWins);
        player.getPA().sendString(60970, "@red@" + player.BjLoss);
        player.getPA().sendString(60971, "P: " + Misc.formatAmountWithNegative(player.BjPay));
    }

    private void sendCards(String label, List<Card> cards) {
        for (int i = 0; i < cards.size(); i += 5) {
            List<String> names = cards.subList(i, Math.min(i + 5, cards.size())).stream()
                    .map(BJManager::describe).toList();
            player.sendMessage("[BJ] " + label + " - " + String.join(", ", names));
        }
    }

    private static String describe(Card card) {
        Rank rank = card.getRank();
        String name = rank.getValue() < 10 || rank == Rank.TEN ? String.valueOf(rank.getValue())
                : rank.name().charAt(0) + rank.name().substring(1).toLowerCase(Locale.ROOT);
        Suit suit = card.getSuit();
        String color = suit == Suit.HEARTS || suit == Suit.DIAMONDS ? "red" : "black";
        return name + " " + color + " " + suit.name().toLowerCase(Locale.ROOT);
    }
}
