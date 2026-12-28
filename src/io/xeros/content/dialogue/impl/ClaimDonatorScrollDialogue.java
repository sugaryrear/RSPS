package io.xeros.content.dialogue.impl;

import io.xeros.content.bosses.donatorboss.DonatorBossKBD;
import io.xeros.content.deals.AccountBoosts;
import io.xeros.content.deals.DealsInterfaceIds;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.Npcs;
import io.xeros.model.SoundType;
import io.xeros.model.entity.player.Player;

import java.util.Arrays;
import java.util.Optional;

public class ClaimDonatorScrollDialogue extends DialogueBuilder {

    public static boolean clickScroll(Player player, int itemId) {
        Optional<DonationScroll> scrollOptional = Arrays.stream(DonationScroll.values()).filter(scroll -> scroll.itemId == itemId).findFirst();
        if (scrollOptional.isPresent()) {
            player.start(new ClaimDonatorScrollDialogue(player, scrollOptional.get()));
            return true;
        } else {
            return false;
        }
    }

    private static final int NPC_ID = Npcs.ELDERLY_ELF;
    private final DonationScroll scroll;

    public ClaimDonatorScrollDialogue(Player player, DonationScroll scroll) {
        super(player);
        this.scroll = scroll;
        setNpcId(NPC_ID);
        npc("Are you sure you want to claim this scroll?", "You will claim $" + scroll.donationAmount + ".");
        option(new DialogueOption("Yes, claim $" + scroll.donationAmount + " scroll.", p -> claim()),
                new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows()));
    }

    private void claim() {
        if (!getPlayer().getItems().playerHasItem(scroll.itemId))
            return;
        getPlayer().getItems().deleteItem(scroll.itemId, 1);
        getPlayer().gfx100(2259);

        getPlayer().getPA().sendQuickSong(152, 0);
        getPlayer().amDonated += scroll.donationAmount;
        getPlayer().donatorPoints += scroll.donationAmount;
        getPlayer().getPA().closeAllWindows();
//getPlayer().getPA().tha
        getPlayer().getDonationRewards().increaseDonationAmount(scroll.donationAmount);
        AccountBoosts.addWeeklyDono(getPlayer(), scroll.donationAmount);


        if (getPlayer().isInterfaceOpen(DealsInterfaceIds.BOOSTS_INTERFACE)) {
            AccountBoosts.openInterface(getPlayer());
        }
        DonatorBossKBD.addDonation(scroll.donationAmount);

        getPlayer().updateRank();
    }

    public enum DonationScroll {
        ONE(            956,        1),
        FIVE(           13190,       5),
        TEN(            2403,       10),
        TWENTY_FIVE(    2396,       25),
        FIFTY(          786,        50),
        ONE_HUNDRED(    761,        100),
        TWO_FIFTY(      607,        250),
        FIVE_HUNDRED(   608,        500)
        ;

        private final int itemId;
        private final int donationAmount;

        DonationScroll(int itemId, int donationAmount) {
            this.itemId = itemId;
            this.donationAmount = donationAmount;
        }

        public int getItemId() {
            return itemId;
        }

        public int getDonationAmount() {
            return donationAmount;
        }
    }
}
