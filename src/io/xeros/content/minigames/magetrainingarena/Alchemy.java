package io.xeros.content.minigames.magetrainingarena;

import java.util.Random;

import io.xeros.content.combat.magic.CombatSpellData;
import io.xeros.content.combat.magic.MagicRequirements;
import io.xeros.model.Npcs;
import io.xeros.model.SoundType;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;

public class Alchemy {

    private final Player player;
    private boolean warned = false;
    private boolean alchemyEventRunning = false;

    public Alchemy(Player player) {
        this.player = player;
    }

    public void searchCupboard(int objectID, int amt) {
        if (System.currentTimeMillis() - player.alchDelay <= 1000) {
            return;
        }

        int index = (objectID - firstCupboard) / 2;
        int item = items[(index + offset) % items.length];
        if (item < 0) {
            player.sendMessage("The cupboard is empty.");
        } else {
            if (player.getItems().freeSlots() <= 0 && !player.getItems().playerHasItem(item)) {
                player.sendMessage("You don't have enough space in your inventory.");
                return;
            }
            player.getItems().addItem(item, amt);
            player.startAnimation(535);
        }
    }

    public void alchItem(int itemID, int spellID) {
        if (System.currentTimeMillis() - player.alchDelay <= 1000) {
            return;
        }
        int index = -1;
        for (int i = 0; i < items.length; i++) {
            if (items[i] == itemID) {
                index = i;
            }
        }
        if (index < 0) {
            player.sendMessage("@red@You cannot alch that item while here.");
            return;
        }
        int spellIndex = spellID == 1162 ? 49 : 50;
        boolean free = index == freeAlch;
        if (!MagicRequirements.checkMagicReqs(player, spellIndex, !free)) {
            return;
        }
        int value = values[(index + valueOffset) % values.length];
        player.getItems().deleteItem(itemID, 1);
        player.getItems().addItem(995, value);
        player.alchDelay = System.currentTimeMillis();
        if (spellID == 1162) {
            player.startAnimation(CombatSpellData.MAGIC_SPELLS[49][2]);
            player.gfx100(CombatSpellData.MAGIC_SPELLS[49][3]);
            player.getPA().addSkillXPMultiplied(31, Player.playerMagic, true);
            player.getPA().sendSound(98, SoundType.SOUND);
        } else if (spellID == 1178) {
            player.startAnimation(CombatSpellData.MAGIC_SPELLS[50][2]);
            player.gfx100(CombatSpellData.MAGIC_SPELLS[50][3]);
            player.getPA().addSkillXPMultiplied(65, Player.playerMagic, true);
            player.getPA().sendSound(97, SoundType.SOUND);
        }
        player.getPA().sendFrame106(6);
        player.getPA().refreshSkill(Player.playerMagic);

        int coins = player.getItems().getItemAmount(995);
        if (!warned && coins >= 10000) {
            player.sendMessage("@red@You can only deposit up to 12,000 coins at a time.");
            player.sendMessage("@red@If you try to deposit more than 12,000 coins you won't receive any rewards.");
            warned = true;
        }
    }

    public void collectCoins() {
        int coins = player.getItems().getItemAmount(995);
        if (coins < 100) {
            player.sendMessage("@red@You need to deposit at least 100 coins.");
            return;
        }
        if (coins > 12000) {
            player.sendMessage("@red@We cannot allow you to deposit that many coins.");
            return;
        }
        int points = coins / 100;
        int bonusExp = coins * 2;
        int toBank = points * 10;
        player.getItems().deleteItem(995, coins);
        player.alchemyPoints += points;
        player.getItems().addItemToBankOrDrop(995, toBank);
        player.getPA().addSkillXPMultiplied(bonusExp, Player.playerMagic, true);
        warned = false;
        player.sendMessage("You deposit " + coins + " coins and receive " + points + " Alchemist Pizazz points.");
        updateInterface();
    }

    public void clearItems() {
        for (int item : items) {
            if (item > 0) {
                player.getItems().deleteItem(item, player.getItems().getItemAmount(item));
            }
        }
        player.getItems().deleteItem(995, player.getItems().getItemAmount(995));
    }

    /* ITEMS: 6893 boots, 6894 kite, 6895 med helm, 6896 emerald, 6897 rune sword */
    public static int[] items = { 6893, 6894, 6895, 6896, 6897, -1, -1, -1 };
    public static int[] values = { 30, 15, 8, 5, 1 };

    public static int offset = 0;
    public static int valueOffset = 0;
    public static int freeAlch = 0;
    public static int firstCupboard = 23679;
    private static final Random random = new Random();


    // Called when player clicks the entrance portal/object
    public void enterAlchemy() {
        player.getPA().movePlayer(3365, 9624, 2);

        // Start the area check after teleport
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (Boundary.isIn(player, Boundary.MAGE_TRAINING_ARENA_ALCHEMY)) {
                    startAlchemyEvent();
                    container.stop();
                }
            }
        }, 3); // Wait a few ticks for teleport to complete
    }

    // Called from movement/boundary checks
    public void checkArea() {
        boolean inArea = Boundary.isIn(player, Boundary.MAGE_TRAINING_ARENA_ALCHEMY);

        if (inArea && !alchemyEventRunning) {
            startAlchemyEvent();
        } else if (!inArea && alchemyEventRunning) {
            stopAlchemyEvent();
        }
    }

    private void startAlchemyEvent() {
        if (alchemyEventRunning) {
            return;
        }

        alchemyEventRunning = true;
        updateInterface();

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!Boundary.isIn(player, Boundary.MAGE_TRAINING_ARENA_ALCHEMY)) {
                    alchemyEventRunning = false;
                    container.stop();
                    return;
                }

                if (container.getTotalTicks() % 71 == 0) {
                    offset = random.nextInt(items.length);
                    valueOffset = random.nextInt(values.length);
                    freeAlch = random.nextInt(values.length * 4);
                    updateInterface();
                }
            }
        }, 1);
    }

    private void stopAlchemyEvent() {
        alchemyEventRunning = false;
    }

    // Call this when player exits the alchemy area
    public void exitAlchemy() {
        alchemyEventRunning = false;
    }

    public void updateInterface() {

        int startInterface = 15902;
        for (int i = 0; i < values.length; i++) {
            player.getPA().sendFrame126("" + values[(i + valueOffset) % values.length], startInterface + i);
            // Hide the arrow if that item isn't free to alch (1 = hide)
            player.getPA().sendInterfaceHidden(freeAlch != i ? 1 : 0, 15907 + i);
        }
        player.getPA().sendFrame126("" + player.alchemyPoints, 15896);
        player.getPA().walkableInterface(15892);
    }
}