package io.xeros.content.items;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.util.Misc;

import static io.xeros.model.Items.ROPE;

public class TomeOfWater {

    public static final int TOME_EMPTY = Items.TOME_OF_WATER_EMPTY;
    public static final int TOME = Items.TOME_OF_WATER;
    public static final int PAGE = Items.SOAKED_PAGE;

    public void store() {
        int pageAmount = player.getItems().getItemAmount(PAGE);

        if (pageAmount == 0) {
            player.sendMessage("You don't have any pages to store.");
            player.getPA().removeAllWindows();
            return;
        }

        int space = 1000 - player.getTomeOfWater().getPages();

        if (space == 0) {
            player.sendMessage("@blu@You have reached the maximum charges in the tome of water.");
            player.getPA().removeAllWindows();
            return;
        }

        int pagesToAdd = Math.min(space, pageAmount);
        int chargesToAdd = pagesToAdd * 20;

        player.sendMessage("@blu@You stored @red@" + chargesToAdd + "@blu@ charges in your tome of water.");
        player.getTomeOfWater().addPages(pagesToAdd);
        player.getItems().deleteItem(PAGE, pagesToAdd);

        if (player.getItems().playerHasItem(TOME_EMPTY)) {
            player.getItems().deleteItem(TOME_EMPTY, 1);
            player.getItems().addItem(TOME, 1);
        }
    }

    public void remove() {
        if (player.getItems().freeSlots() < 1) {
            player.sendMessage("You need at least 1 inventory space to do this.");
            player.getPA().removeAllWindows();
            return;
        }

        int pages = player.getTomeOfWater().getPages();

        if (pages > 0) {
            player.getItems().addItem(PAGE, pages);
            player.sendMessage("@blu@You have removed all of your pages from your tome of water.");
            player.getTomeOfWater().reset();
        }

        if (player.getItems().playerHasItem(TOME)) {
            player.getItems().deleteItem(TOME, 1);
            player.getItems().addItem(TOME_EMPTY, 1);
        }
        player.getPA().removeAllWindows();
    }


        /**
         * The Player who this Tome of Fire is bound to
         */
        private Player player;

        /**
         * The amount of pages in this Tome of water
         */
        private int pages;

        /**
         * The amount of charges in this Tome of water
         */
        private int charges;

        public TomeOfWater(Player player) {
            this.player = player;
            this.pages = 0;
            this.charges = 0;
        }

        public boolean hasPages() {
            return pages > 0;
        }

        public void decrPage() {
            this.pages -= 1;
            if (this.pages == 0)
                player.sendMessage("You have charged your Tome of Water with the last page available.");
        }

        public void incrPage() {
            this.pages += 1;
        }

        public void addPages(int amount) {
            this.pages += amount;
            if (this.pages == 1)
                this.pages = 0;

            this.charges = 20;
        }

        public void removePages(int amount) {
            this.pages -= amount;
        }

        public int getPages() {
            return pages;
        }

        public void setPages(int pages) {
            this.pages = pages;
        }

        public boolean hasCharges() {
            return charges > 0;
        }

        public void decrCharge() {
            if (this.charges == 0)
                return;

//            if (player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38084) && Misc.random(0, 100) < 10) {
//                return;
//            }

            if (--this.charges <= 0) {
                if (hasPages()) {
                    this.charges = 20;
                    this.decrPage();
                } else {
                    this.charges = 0;
                    player.sendMessage("Your Tome of Water has run out of pages and charges.");
                    replaceTomeOfWater();
                }
            }
        }

        public void replaceTomeOfWater() {
            int shield = player.playerEquipment[Player.playerShield];
            if (shield == Items.TOME_OF_WATER)
                player.getItems().setEquipment(Items.TOME_OF_WATER_EMPTY, 1, Player.playerShield, true);
        }

        public int getCharges() {
            return charges;
        }

        public void setCharges(int charges) {
            this.charges = charges;
        }

        public void reset() {
            this.pages = 0;
            this.charges = 0;
        }

    public boolean objectOptionOne(int objectType) {
        switch (objectType) {
            case 55992:
                player.start(new DialogueBuilder(player)
                        .option(
                                new DialogueOption("Convert desiccated pages to soaked pages", plr -> {
                                    convertDesiccatedPages(plr);
                                }),
                                new DialogueOption("Cancel", plr -> {
                                    plr.getPA().closeAllWindows();
                                })
                        )
                );
                break;
        }
        return false;
    }

    private void convertDesiccatedPages(Player player) {
        // Check runecrafting level requirement
        if (player.playerLevel[20] < 50) {
            player.sendMessage("You need a runecrafting level of at least 50 to do this.");
            player.getPA().closeAllWindows();
            return;
        }

        int desiccatedPages = player.getItems().getItemAmount(Items.DESICCATED_PAGE);

        if (desiccatedPages == 0) {
            player.sendMessage("You don't have any desiccated pages to convert.");
            player.getPA().closeAllWindows();
            return;
        }

        // Convert all desiccated pages to soaked pages
        player.getItems().deleteItem(Items.DESICCATED_PAGE, desiccatedPages);
        player.getItems().addItem(Items.SOAKED_PAGE, desiccatedPages);

        // Grant 50 experience per converted page
        int totalExperience = desiccatedPages * 50;
        player.getPA().addSkillXP(totalExperience, 20, true); // 20 is the Runecrafting skill ID

        player.sendMessage("You convert " + desiccatedPages + " desiccated pages to soaked pages.");
        player.getPA().closeAllWindows();
    }

}
