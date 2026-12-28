package io.xeros.content.skills.slayer;

import io.xeros.content.combat.magic.CombatSpellData;
import io.xeros.content.skills.Skill;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class SlayerCombatMechanics {

    private enum Protection {
        EARMUFFS,
        NOSE_PEG,
        FACE_MASK,
        GAS_MASK,
        MIRROR_SHIELD,
        SPINY_HELMET,
        REINFORCED_GOGGLES,
        SLAYER_GLOVES
    }

    private static final class IncomingRule {
        private final Set<Protection> protections;
        private final int fixedDamage;
        private final int minDamage;
        private final int maxDamage;
        private final double hitpointsPercent;
        private final boolean bypassPrayer;
        private final Map<Skill, Integer> drainPercent;
        private final Map<Skill, DrainTo> drainTo;
        private final boolean drainCurrentLevel;
        private final String forceChat;

        private IncomingRule(Set<Protection> protections, int fixedDamage, int minDamage, int maxDamage,
                            double hitpointsPercent, boolean bypassPrayer, Map<Skill, Integer> drainPercent,
                            Map<Skill, DrainTo> drainTo, boolean drainCurrentLevel, String forceChat) {
            this.protections = protections;
            this.fixedDamage = fixedDamage;
            this.minDamage = minDamage;
            this.maxDamage = maxDamage;
            this.hitpointsPercent = hitpointsPercent;
            this.bypassPrayer = bypassPrayer;
            this.drainPercent = drainPercent;
            this.drainTo = drainTo;
            this.drainCurrentLevel = drainCurrentLevel;
            this.forceChat = forceChat;
        }

    }

    private enum DrainTo {
        ZERO,
        HALF
    }

    private static final Set<Skill> COMMON_SPECTRE_DRAIN = EnumSet.of(
            Skill.ATTACK, Skill.STRENGTH, Skill.DEFENCE, Skill.RANGED, Skill.MAGIC, Skill.PRAYER, Skill.AGILITY);
    private static final Map<Skill, Integer> TEN_PERCENT_DRAIN = percentDrain(COMMON_SPECTRE_DRAIN, 10);
    private static final Map<Skill, Integer> BASILISK_PERCENT_DRAIN = percentDrain(
            EnumSet.of(Skill.ATTACK, Skill.STRENGTH, Skill.DEFENCE, Skill.RANGED, Skill.MAGIC), 10);
    private static final Map<Skill, Integer> SOURHOG_DRAIN = percentDrain(EnumSet.of(Skill.ATTACK, Skill.DEFENCE), 90);
    private static final Map<Skill, DrainTo> DEVIL_DRAIN = devilDrain();

    private static final Set<Integer> BANSHEES = Set.of(
            Npcs.BANSHEE, Npcs.TWISTED_BANSHEE, Npcs.SCREAMING_BANSHEE, Npcs.SCREAMING_TWISTED_BANSHEE);
    private static final Set<Integer> SPECTRES = Set.of(
            Npcs.ABERRANT_SPECTRE, Npcs.ABERRANT_SPECTRE_2, Npcs.ABERRANT_SPECTRE_3,
            Npcs.ABERRANT_SPECTRE_4, Npcs.ABERRANT_SPECTRE_5, Npcs.ABERRANT_SPECTRE_6,
            Npcs.DEVIANT_SPECTRE, Npcs.ABHORRENT_SPECTRE, Npcs.REPUGNANT_SPECTRE);
    private static final Set<Integer> DUST_DEVILS = Set.of(Npcs.DUST_DEVIL, Npcs.DUST_DEVIL_2, Npcs.DUST_DEVIL_3);
    private static final Set<Integer> SMOKE_DEVILS = Set.of(
            Npcs.SMOKE_DEVIL, Npcs.SMOKE_DEVIL_2, Npcs.SMOKE_DEVIL_3, Npcs.SMOKE_DEVIL_4, Npcs.SMOKE_DEVIL_5);
    private static final Set<Integer> THERMONUCLEAR_SMOKE_DEVILS = Set.of(
            Npcs.THERMONUCLEAR_SMOKE_DEVIL, Npcs.NUCLEAR_SMOKE_DEVIL,
            Npcs.THERMONUCLEAR_SMOKE_DEVIL_15611);
    private static final Set<Integer> BASILISKS = Set.of(
            Npcs.BASILISK, Npcs.BASILISK_2, Npcs.BASILISK_3, Npcs.BASILISK_SENTINEL,
            Npcs.BASILISK_YOUNGLING, Npcs.BASILISK_4, Npcs.BASILISK_5, Npcs.BASILISK_6,
            Npcs.BASILISK_7, Npcs.BASILISK_KNIGHT,
            Npcs.MONSTROUS_BASILISK, Npcs.MONSTROUS_BASILISK_2, Npcs.MONSTROUS_BASILISK_3);
    private static final Set<Integer> COCKATRICES = Set.of(Npcs.COCKATRICE, Npcs.COCKATRICE_2, Npcs.COCKATRICE_3);
    private static final Set<Integer> SOURHOGS = Set.of(Npcs.SOURHOG, Npcs.SOURHOG_2);
    private static final Set<Integer> KURASKS = Set.of(
            Npcs.KURASK, Npcs.KURASK_2, Npcs.KURASK_3, Npcs.KING_KURASK);
    private static final Set<Integer> TUROTHS = Set.of(
            Npcs.TUROTH, Npcs.TUROTH_2, Npcs.TUROTH_3, Npcs.TUROTH_4,
            Npcs.TUROTH_5, Npcs.TUROTH_6, Npcs.TUROTH_7, Npcs.SPIKED_TUROTH);
    private static final Set<Integer> THRALL_IMMUNE_MONSTERS = Set.of(
            Npcs.KURASK, Npcs.KURASK_2, Npcs.KURASK_3,
            Npcs.TUROTH, Npcs.TUROTH_2, Npcs.TUROTH_3, Npcs.TUROTH_4,
            Npcs.TUROTH_5, Npcs.TUROTH_6, Npcs.TUROTH_7);
    private static final Set<Integer> THRALL_IMMUNE_IDS = Set.of(
            8252, 8253, 8254, 8255, 8256, 8257, 8258, 8259,
            3710, 3714, 3718, 3722, 3726, 3730, 3749, 3753, 3757, 3761,
            3711, 3715, 3719, 3723, 3727, 3731, 3750, 3754, 3758, 3762,
            3712, 3716, 3720, 3724, 3728, 3732, 3751, 3755, 3759, 3763);

    private static final IncomingRule BANSHEE_RULE = new IncomingRule(
            EnumSet.of(Protection.EARMUFFS), 6, 0, 0, 0, false,
            TEN_PERCENT_DRAIN, Map.of(), false, null);
    private static final IncomingRule SPECTRE_RULE = new IncomingRule(
            EnumSet.of(Protection.NOSE_PEG), 14, 0, 0, 0, true,
            TEN_PERCENT_DRAIN, Map.of(), false, null);
    private static final IncomingRule DUST_DEVIL_RULE = new IncomingRule(
            EnumSet.of(Protection.FACE_MASK, Protection.GAS_MASK), 16, 0, 0, 0, false,
            Map.of(), DEVIL_DRAIN, false, null);
    private static final IncomingRule DEVIL_RULE = new IncomingRule(
            EnumSet.of(Protection.FACE_MASK, Protection.GAS_MASK), 0, 0, 0, 0, false,
            Map.of(), DEVIL_DRAIN, false, null);
    private static final IncomingRule THERMONUCLEAR_RULE = new IncomingRule(
            EnumSet.of(Protection.FACE_MASK, Protection.GAS_MASK), 15, 0, 0, 0, false,
            Map.of(), DEVIL_DRAIN, false, null);
    private static final IncomingRule BASILISK_RULE = new IncomingRule(
            EnumSet.of(Protection.MIRROR_SHIELD), 0, 0, 0, 0, false,
            BASILISK_PERCENT_DRAIN, Map.of(), false, null);
    private static final IncomingRule SOURHOG_RULE = new IncomingRule(
            EnumSet.of(Protection.REINFORCED_GOGGLES), 0, 20, 30, 0, false,
            SOURHOG_DRAIN, Map.of(), true, "Argh! My eyes!");
    private static final IncomingRule FEVER_SPIDER_RULE = new IncomingRule(
            EnumSet.of(Protection.SLAYER_GLOVES), 0, 0, 0, 12.5, false,
            Map.of(), Map.of(), false, null);

    private static final Set<Integer> LEAF_BLADED_WEAPONS = Set.of(
            Items.LEAF_BLADED_SPEAR, Items.LEAF_BLADED_SPEAR_2, Items.LEAF_BLADED_SPEAR_3,
            Items.LEAF_BLADED_SWORD, Items.LEAF_BLADED_SWORD_2,
            Items.LEAF_BLADED_BATTLEAXE, Items.LEAF_BLADED_BATTLEAXE_2);
    private static final Set<Integer> BROAD_AMMUNITION = Set.of(
            Items.BROAD_ARROWS, Items.BROAD_ARROWS_3, Items.BROAD_ARROWS_4150,
            Items.BROAD_BOLTS, Items.BROAD_BOLTS_2,
            Items.AMETHYST_BROAD_BOLTS, Items.AMETHYST_BROAD_BOLTS_2);
    private static final Set<String> THRALL_IMMUNE_NAMES = Set.of(
            "kurask", "turoth", "vyrewatch sentinel", "cave kraken");

    private SlayerCombatMechanics() {
    }

    public static boolean shouldForceAccurate(NPC npc, Player player) {
        IncomingRule rule = incomingRule(npc);
        return rule != null && !isProtected(player, rule);
    }

    public static boolean shouldBypassPrayer(NPC npc, Player player) {
        IncomingRule rule = incomingRule(npc);
        return rule != null && !isProtected(player, rule) && rule.bypassPrayer;
    }

    public static int applyIncomingHit(NPC npc, Player player, int damage, boolean landed) {
        IncomingRule rule = incomingRule(npc);
        if (rule == null || !landed || isProtected(player, rule)) {
            return damage;
        }

        applyDrains(player, rule);
        if (rule.forceChat != null) {
            player.forcedChat(rule.forceChat);
        }
        if (rule.fixedDamage > 0) {
            return Math.max(damage, rule.fixedDamage);
        }
        if (rule.maxDamage > 0) {
            return Math.max(damage, Misc.random(rule.minDamage, rule.maxDamage));
        }
        if (rule.hitpointsPercent > 0) {
            int baseHitpoints = player.getLevelForXP(player.playerXP[Skill.HITPOINTS.getId()]);
            int hit = Math.max(1, (int) Math.floor(baseHitpoints * rule.hitpointsPercent / 100.0));
            return Math.max(damage, hit);
        }
        return damage;
    }

    public static boolean canDamageNpc(Player attacker, NPC npc, CombatType combatType) {
        if (npc.getNpcId() == Npcs.HARPIE_BUG_SWARM
                && !attacker.getItems().isWearingAnyItem(Items.LIT_BUG_LANTERN, Items.LIT_BUG_LANTERN_2)) {
            return false;
        }
        if (!KURASKS.contains(npc.getNpcId()) && !TUROTHS.contains(npc.getNpcId())) {
            return true;
        }

        if (combatType == CombatType.MAGE) {
            int selectedSpell = attacker.getSpellId();
            return selectedSpell >= 0
                    && selectedSpell < CombatSpellData.MAGIC_SPELLS.length
                    && CombatSpellData.getSpellId(selectedSpell) == 12037;
        }
        if (combatType == CombatType.RANGE) {
            return BROAD_AMMUNITION.contains(attacker.playerEquipment[Player.playerArrows]);
        }
        return combatType == CombatType.MELEE
                && LEAF_BLADED_WEAPONS.contains(attacker.playerEquipment[Player.playerWeapon]);
    }

    public static boolean isThrallImmune(NPC npc) {
        if (THRALL_IMMUNE_IDS.contains(npc.getNpcId()) || THRALL_IMMUNE_MONSTERS.contains(npc.getNpcId())) {
            return true;
        }
        String name = npc.getDefinition() == null ? "" : npc.getDefinition().getName();
        return name != null && THRALL_IMMUNE_NAMES.contains(name.toLowerCase(Locale.ROOT));
    }

    public static boolean isProtectedFromWallBeast(Player player) {
        return isSlayerHelmetWorn(player)
                || player.getItems().isWearingAnyItem(Items.SPINY_HELMET, Items.SPINY_HELMET_2);
    }

    private static IncomingRule incomingRule(NPC npc) {
        int npcId = npc.getNpcId();
        if (BANSHEES.contains(npcId)) return BANSHEE_RULE;
        if (SPECTRES.contains(npcId)) return SPECTRE_RULE;
        if (DUST_DEVILS.contains(npcId) || npcId == Npcs.CHOKE_DEVIL) return DUST_DEVIL_RULE;
        if (SMOKE_DEVILS.contains(npcId)) return DEVIL_RULE;
        if (THERMONUCLEAR_SMOKE_DEVILS.contains(npcId)) return THERMONUCLEAR_RULE;
        if (BASILISKS.contains(npcId) || COCKATRICES.contains(npcId)) return BASILISK_RULE;
        if (SOURHOGS.contains(npcId)) return SOURHOG_RULE;
        if (npcId == Npcs.FEVER_SPIDER) return FEVER_SPIDER_RULE;
        return null;
    }

    private static boolean isProtected(Player player, IncomingRule rule) {
        for (Protection protection : rule.protections) {
            boolean protectedByItem = switch (protection) {
                case EARMUFFS -> player.getItems().isWearingAnyItem(Items.EARMUFFS, Items.EARMUFFS_2)
                        || isSlayerHelmetWorn(player);
                case NOSE_PEG -> player.getItems().isWearingAnyItem(Items.NOSE_PEG, Items.NOSE_PEG_2)
                        || isSlayerHelmetWorn(player);
                case FACE_MASK -> player.getItems().isWearingAnyItem(Items.FACEMASK, Items.FACEMASK_2)
                        || isSlayerHelmetWorn(player);
                case GAS_MASK -> player.getItems().isWearingAnyItem(Items.GAS_MASK, Items.GAS_MASK_2)
                        || isSlayerHelmetWorn(player);
                case MIRROR_SHIELD -> player.getItems().isWearingAnyItem(Items.MIRROR_SHIELD, Items.MIRROR_SHIELD_2, 11802);
                case SPINY_HELMET -> isSlayerHelmetWorn(player)
                        || player.getItems().isWearingAnyItem(Items.SPINY_HELMET, Items.SPINY_HELMET_2);
                case REINFORCED_GOGGLES -> player.getItems().isWearingItem(Items.REINFORCED_GOGGLES);
                case SLAYER_GLOVES -> player.getItems().isWearingAnyItem(
                        Items.SLAYER_GLOVES, Items.SLAYER_GLOVES_2, Items.SLAYER_GLOVES_3);
            };
            if (protectedByItem) return true;
        }
        return false;
    }

    private static boolean isSlayerHelmetWorn(Player player) {
        return player.getItems().isWearingAnyItem(player.SLAYER_HELMETS)
                || player.getItems().isWearingAnyItem(player.IMBUED_SLAYER_HELMETS);
    }

    private static void applyDrains(Player player, IncomingRule rule) {
        for (Map.Entry<Skill, DrainTo> entry : rule.drainTo.entrySet()) {
            Skill skill = entry.getKey();
            int level = player.playerLevel[skill.getId()];
            int drained = entry.getValue() == DrainTo.ZERO ? 0 : level / 2;
            setCurrentLevel(player, skill, drained);
        }
        for (Map.Entry<Skill, Integer> entry : rule.drainPercent.entrySet()) {
            Skill skill = entry.getKey();
            int level = rule.drainCurrentLevel
                    ? player.playerLevel[skill.getId()]
                    : player.getLevelForXP(player.playerXP[skill.getId()]);
            int amount = Math.max(1, (int) Math.floor(level * entry.getValue() / 100.0));
            setCurrentLevel(player, skill, player.playerLevel[skill.getId()] - amount);
        }
    }

    private static void setCurrentLevel(Player player, Skill skill, int level) {
        int skillId = skill.getId();
        player.playerLevel[skillId] = Math.max(0, Math.min(player.playerLevel[skillId], level));
        player.getPA().refreshSkill(skillId);
        player.getPA().setSkillLevel(skillId, player.playerLevel[skillId], player.playerXP[skillId]);
    }

    private static Map<Skill, Integer> percentDrain(Set<Skill> skills, int percent) {
        Map<Skill, Integer> drain = new EnumMap<>(Skill.class);
        for (Skill skill : skills) {
            drain.put(skill, percent);
        }
        return Map.copyOf(drain);
    }

    private static Map<Skill, DrainTo> devilDrain() {
        Map<Skill, DrainTo> drain = new EnumMap<>(Skill.class);
        drain.put(Skill.ATTACK, DrainTo.ZERO);
        drain.put(Skill.STRENGTH, DrainTo.ZERO);
        drain.put(Skill.RANGED, DrainTo.ZERO);
        drain.put(Skill.MAGIC, DrainTo.ZERO);
        drain.put(Skill.AGILITY, DrainTo.HALF);
        drain.put(Skill.DEFENCE, DrainTo.HALF);
        drain.put(Skill.PRAYER, DrainTo.HALF);
        return Map.copyOf(drain);
    }
}
