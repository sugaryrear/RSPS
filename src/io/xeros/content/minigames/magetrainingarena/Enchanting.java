package io.xeros.content.minigames.magetrainingarena;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import io.xeros.content.combat.magic.MagicRequirements;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;

public class Enchanting {

    private final Player player;
    private int itemsEnchanted = 0;
    private int orbsDeposited = 0;
    private boolean enchantingEventRunning = false;

    public Enchanting(Player player) {
        this.player = player;
    }

    /**
     * Spell metadata for enchanting MTA shapes (level, anim, gfx, base xp, enchant tier).
     */
    private static final class EnchantSpellData {
        final int magicReqIndex;
        final int levelReq;
        final int anim;
        final int gfx;
        final int xp;
        final int eLevel;

        EnchantSpellData(int magicReqIndex, int levelReq, int anim, int gfx, int xp, int eLevel) {
            this.magicReqIndex = magicReqIndex;
            this.levelReq = levelReq;
            this.anim = anim;
            this.gfx = gfx;
            this.xp = xp;
            this.eLevel = eLevel;
        }
    }

    private static final Map<Integer, EnchantSpellData> SPELLS = new HashMap<>();

    static {
        // spellId -> CombatSpellData index / level / anim / gfx / xp / tier
        SPELLS.put(1155, new EnchantSpellData(56, 7, 719, 114, 18, 1));
        SPELLS.put(1165, new EnchantSpellData(57, 27, 719, 114, 37, 2));
        SPELLS.put(1176, new EnchantSpellData(58, 49, 720, 115, 59, 3));
        SPELLS.put(1180, new EnchantSpellData(59, 57, 720, 115, 67, 4));
        SPELLS.put(1187, new EnchantSpellData(60, 68, 721, 116, 78, 5));
        SPELLS.put(6003, new EnchantSpellData(61, 87, 721, 452, 97, 6));
        SPELLS.put(23649, new EnchantSpellData(101, 93, 721, 452, 110, 7));
    }

    public void enchantItem(int itemID, int spellID) {
        EnchantSpellData spell = SPELLS.get(spellID);
        if (spell == null) {
            return;
        }
        if (player.playerLevel[Player.playerMagic] < spell.levelReq) {
            player.sendMessage("You need a magic level of at least " + spell.levelReq + " to cast this spell.");
            return;
        }
        int index = -1;
        for (int i = 0; i < items.length; i++) {
            if (items[i] == itemID) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            player.sendMessage("You cannot enchant that item while here.");
            return;
        }
        if (!MagicRequirements.checkMagicReqs(player, spell.magicReqIndex, true)) {
            return;
        }

        int points = spell.eLevel;
        if (++itemsEnchanted % 10 == 0) {
            points *= 2;
        }
        points += index == bonus ? 2 : 0;

        player.enchantmentPoints += points;
        player.getItems().deleteItem(itemID, 1);
        player.getItems().addItem(6902, 1);
        player.getPA().addSkillXPMultiplied((int) (spell.xp * 0.75), Player.playerMagic, true);
        player.startAnimation(spell.anim);
        player.gfx100(spell.gfx);
        player.getPA().sendFrame106(6);
        updateInterface(); // Update interface when points change
    }

    public void deposit() {
        int orbs = player.getItems().getItemAmount(6902);
        if (orbs <= 0) {
            player.sendMessage("You have no orbs to deposit.");
            return;
        }
        player.getItems().deleteItem(6902, orbs);
        orbsDeposited += orbs;
        while (orbsDeposited >= 20) {
            orbsDeposited -= 20;
            int reward = rewards[random.nextInt(rewards.length)];
            if (!player.getItems().addItem(reward, 3)) {
                player.getItems().addItemToBankOrDrop(reward, 3);
            }
            player.sendMessage("You are rewarded with 3 " + ItemDef.forId(reward).getName() + "s.");
        }
        player.sendMessage((20 - orbsDeposited) + " more Orbs until your next reward.");
    }

    public void clearItems() {
        for (int item : items) {
            player.getItems().deleteItem(item, player.getItems().getItemAmount(item));
        }
        player.getItems().deleteItem(6902, player.getItems().getItemAmount(6902));
        player.getItems().deleteItem(6903, player.getItems().getItemAmount(6903));
    }

    // Called when player clicks the entrance portal/object
    public void enterEnchanting() {
        // Teleport player to enchanting area
        player.getPA().movePlayer(3363, 9639, 0);

        // Wait 3 ticks for teleport to complete, then start event
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (Boundary.isIn(player, Boundary.MAGE_TRAINING_ARENA_ENCHANTING)) {
                    System.out.println("here");
                    startEnchantingEvent();
                    container.stop();
                }
            }
        }, 5);
    }

    // Called from movement/boundary checks
    public void checkArea() {
        boolean inArea = Boundary.isIn(player, Boundary.MAGE_TRAINING_ARENA_ENCHANTING);

        if (inArea && !enchantingEventRunning) {
            startEnchantingEvent();
        } else if (!inArea && enchantingEventRunning) {
            stopEnchantingEvent();
        }
    }

    private void startEnchantingEvent() {
        if (enchantingEventRunning) {
            return;
        }

        enchantingEventRunning = true;
        updateInterface();

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                // Check if player is still in enchanting area
                if (!Boundary.isIn(player, Boundary.MAGE_TRAINING_ARENA_ENCHANTING)) {
                    stopEnchantingEvent();
                    container.stop();
                    return;
                }

                // Update bonus item every 71 ticks
                if (container.getTotalTicks() % 71 == 0) {
                    bonus = random.nextInt(items.length);
                    updateInterface();
                }
            }
        }, 1);
    }

    private void stopEnchantingEvent() {
        enchantingEventRunning = false;
    }

    // Called when player exits (for cleanup if needed)
    public void exitEnchanting() {
        stopEnchantingEvent();
    }

    public static int[] items = { 6899, 6898, 6901, 6900 };
    public static int bonus = 0;
    public static int[] rewards = { 560, 564, 565 };
    private static final Random random = new Random();

    public void updateInterface() {
        int startInterface = 15922;
        for (int i = 0; i < items.length; i++) {
            // Hide non-bonus frames (1 = hide)
            player.getPA().sendInterfaceHidden(bonus != i ? 1 : 0, startInterface + i);
        }
        player.getPA().sendFrame126("" + player.enchantmentPoints, 15921);
        player.getPA().walkableInterface(15917);
    }
}