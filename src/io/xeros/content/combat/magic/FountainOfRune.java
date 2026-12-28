package io.xeros.content.combat.magic;

import io.xeros.Server;
import io.xeros.model.ObjectId;
import io.xeros.model.SlottedItem;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;

import static io.xeros.model.Items.*;

public final class FountainOfRune {
    private static final Position FOUNTAIN = new Position(3376, 3892, 0);
    private static final Position CENTER = new Position(3377, 3893, 0);
    private static final int SPELLBOOK_CONFIG = 19991;
    private static final String SENT_CONFIG = "fountain-of-rune-display";

    private FountainOfRune() {
    }

    public static void spawn() {
        Server.getGlobalObjects().add(new GlobalObject(ObjectId.FOUNTAIN_OF_RUNE, FOUNTAIN, 0, 10));
    }

    public static boolean suppliesRunes(Player player) {
        return player.getHeight() == 0 && player.getInstance() == null
                && player.goodDistance(player.getX(), player.getY(), CENTER.getX(), CENTER.getY(), 10)
                && PathChecker.raycast(player, player.getPosition(), CENTER, true);
    }

    public static void syncSpellbook(Player player) {
        int active = suppliesRunes(player) ? 1 : 0;
        if (player.getAttributes().getInt(SENT_CONFIG, -1) != active) {
            player.getPA().sendConfig(SPELLBOOK_CONFIG, active);
            player.getAttributes().setInt(SENT_CONFIG, active);
        }
    }

    public static void recharge(Player player, int usedItem) {
        boolean heroes = player.getQuesting().getHeroesQuest().isQuestCompleted();
        boolean legends = player.getQuesting().getQuestList().stream()
                .anyMatch(quest -> quest.getName().equalsIgnoreCase("Legends' Quest") && quest.isQuestCompleted());
        if (rechargedId(usedItem, heroes, legends) == -1) {
            player.sendMessage("Nothing interesting happens.");
            return;
        }

        boolean changed = false;
        boolean eternal = false;
        for (SlottedItem item : player.getItems().getInventoryItems()) {
            int target = rechargedId(item.getId(), heroes, legends);
            if (target < 0 || target == item.getId()) continue;
            target = rollEternalGlory(target);
            eternal |= target == AMULET_OF_ETERNAL_GLORY;
            player.playerItems[item.getSlot()] = target + 1;
            changed = true;
        }
        for (int slot = 0; slot < player.playerEquipment.length; slot++) {
            int current = player.playerEquipment[slot];
            int target = rechargedId(current, heroes, legends);
            if (target < 0 || target == current) continue;
            target = rollEternalGlory(target);
            eternal |= target == AMULET_OF_ETERNAL_GLORY;
            player.getItems().setEquipment(target, player.playerEquipmentN[slot], slot, true);
            changed = true;
        }
        if (!changed) {
            player.sendMessage("Your jewellery is already fully charged.");
            return;
        }
        player.getItems().updateItems();
        player.startAnimation(827);
        player.sendMessage(eternal ? "The fountain turned an amulet into an amulet of eternal glory."
                : "The fountain recharges your jewellery.");
    }

    private static int rollEternalGlory(int target) {
        if ((target == AMULET_OF_GLORY6 || target == AMULET_OF_GLORY_T6) && Misc.random(24_999) == 0) {
            return AMULET_OF_ETERNAL_GLORY;
        }
        return target;
    }

    static int rechargedId(int id, boolean heroes, boolean legends) {
        if (id <= 0) return -1;
        ItemDef definition = ItemDef.forId(id);
        int unnoted = definition.isNoted() ? definition.getNoteId() : id;
        int target = switch (unnoted) {
            case AMULET_OF_GLORY, AMULET_OF_GLORY1, AMULET_OF_GLORY2,
                    AMULET_OF_GLORY3, AMULET_OF_GLORY4, AMULET_OF_GLORY5,
                    AMULET_OF_GLORY_2, AMULET_OF_GLORY_3, AMULET_OF_GLORY_4,
                    AMULET_OF_GLORY1_2 -> heroes ? AMULET_OF_GLORY6 : -1;
            case AMULET_OF_GLORY_T, AMULET_OF_GLORY_T1, AMULET_OF_GLORY_T2,
                    AMULET_OF_GLORY_T3, AMULET_OF_GLORY_T4, AMULET_OF_GLORY_T5,
                    AMULET_OF_GLORY_T_2, AMULET_OF_GLORY_T_3,
                    AMULET_OF_GLORY_T1_2 -> heroes ? AMULET_OF_GLORY_T6 : -1;
            case AMULET_OF_GLORY6, AMULET_OF_GLORY6_2, AMULET_OF_GLORY_T6,
                    AMULET_OF_GLORY_T6_2 -> heroes ? unnoted : -1;
            case RING_OF_WEALTH, RING_OF_WEALTH_1, RING_OF_WEALTH_2, RING_OF_WEALTH_3,
                    RING_OF_WEALTH_4, RING_OF_WEALTH_1_2 -> RING_OF_WEALTH_5;
            case RING_OF_WEALTH_I, RING_OF_WEALTH_I1, RING_OF_WEALTH_I2,
                    RING_OF_WEALTH_I3, RING_OF_WEALTH_I4, RING_OF_WEALTH_I1_2 -> RING_OF_WEALTH_I5;
            case RING_OF_WEALTH_5, RING_OF_WEALTH_5_2, RING_OF_WEALTH_I5,
                    RING_OF_WEALTH_I5_2 -> unnoted;
            case SKILLS_NECKLACE, SKILLS_NECKLACE1, SKILLS_NECKLACE2, SKILLS_NECKLACE3,
                    SKILLS_NECKLACE4, SKILLS_NECKLACE5, SKILLS_NECKLACE6 -> legends ? SKILLS_NECKLACE6 : -1;
            case COMBAT_BRACELET, COMBAT_BRACELET1, COMBAT_BRACELET2, COMBAT_BRACELET3,
                    COMBAT_BRACELET4, COMBAT_BRACELET5, COMBAT_BRACELET6 -> legends ? COMBAT_BRACELET6 : -1;
            default -> -1;
        };
        if (!definition.isNoted()) return target;
        return switch (target) {
            case SKILLS_NECKLACE6 -> SKILLS_NECKLACE6_NOTED;
            case COMBAT_BRACELET6 -> COMBAT_BRACELET6_NOTED;
            default -> -1;
        };
    }
}

