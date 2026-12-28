package io.xeros.content.combat.magic;

import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.SpellBook;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

public class MagicConfig {

    private static final int TWINFLAME_SECOND_HIT_PERCENT = 40;

    public static boolean isTwinflameStaff(Player player) {
        return player != null && player.playerEquipment[Player.playerWeapon] == Items.TWINFLAME_STAFF;
    }

    public static boolean isTwinflameStandardSpell(Player player, int spellIndex) {
        return isTwinflameStaff(player)
                && player.getSpellBook() == SpellBook.MODERN
                && spellIndex >= 0
                && spellIndex < CombatSpellData.MAGIC_SPELLS.length;
    }

    /** Twinflame's second spell applies to Bolt, Blast, and Wave spells only. */
    public static boolean isTwinflameSecondarySpell(Player player, int spellIndex) {
        return isTwinflameStandardSpell(player, spellIndex) && spellIndex >= 4 && spellIndex <= 15;
    }

    public static int getTwinflameSecondaryDamage(int firstHitDamage) {
        return Math.max(0, firstHitDamage) * TWINFLAME_SECOND_HIT_PERCENT / 100;
    }

    /**
     * The Twinflame staff can use the opposing elemental Blast against the Royal Titans' walls
     * when autocasting a Wave and the replacement spell is castable.
     */
    public static void resolveTwinflameAutocast(Player player, Entity target) {
        if (!isTwinflameStaff(player) || !player.autocasting || player.usingClickCast
                || target == null || !target.isNPC() || player.getSpellBook() != SpellBook.MODERN) {
            return;
        }

        int spell = player.getSpellId();
        if (spell < 0 || spell > 15) {
            return;
        }

        NPC npc = target.asNPC();
        int weakness = getWeaknessElement(npc);
        if (weakness < 0) {
            return;
        }

        int tier = spell / 4;
        int currentElement = spell % 4;
        int replacement = tier * 4 + weakness;

        boolean isRoyalTitanWall = npc.getNpcId() == Npcs.ROYAL_FIRE_ROW
                || npc.getNpcId() == Npcs.ROYAL_ICE_ROW;
        if (isRoyalTitanWall && tier == 3) {
            int blastReplacement = 8 + weakness;
            if (canCastWithoutConsuming(player, blastReplacement)) {
                replacement = blastReplacement;
            }
        }

        if (replacement != spell && canCastWithoutConsuming(player, replacement)) {
            player.setSpellId(replacement);
            player.currentSpellId = replacement;
        }
    }

    /** Returns the standard-spellbook element index: air 0, water 1, earth 2, fire 3. */
    private static int getWeaknessElement(NPC npc) {
        switch (npc.getNpcId()) {
            case Npcs.ROYAL_FIRE_ROW:
                return 1; // water
            case Npcs.ROYAL_ICE_ROW:
                return 3; // fire
            case Npcs.MOSS_GIANT:
            case Npcs.MOSS_GIANT_2:
            case Npcs.MOSS_GIANT_3:
            case Npcs.MOSS_GIANT_4:
            case Npcs.MOSS_GIANT_5:
            case Npcs.MOSS_GIANT_6:
            case Npcs.MOSS_GIANT_7:
            case Npcs.MOSS_GIANT_8:
                return 3; // fire
            default:
                return -1;
        }
    }

    private static boolean canCastWithoutConsuming(Player player, int spellIndex) {
        if (spellIndex < 0 || spellIndex >= CombatSpellData.MAGIC_SPELLS.length) {
            return false;
        }
        int[] spell = CombatSpellData.MAGIC_SPELLS[spellIndex];
        if (player.playerLevel[6] < spell[1]) {
            return false;
        }

        for (int offset = 8; offset <= 14; offset += 2) {
            int rune = spell[offset];
            int amount = spell[offset + 1];
            if (rune <= 0 || amount <= 0) {
                continue;
            }
            if (!MagicRequirements.wearingStaff(player, rune)
                    && !player.getRunePouch().hasRunes(rune, amount)
                    && !player.getItems().playerHasItem(rune, amount)) {
                return false;
            }
        }
        return true;
    }

}
