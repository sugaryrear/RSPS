package io.xeros.model.entity.npc.actions;

import io.xeros.model.CombatType;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

import java.util.Map;

final class LegacyNpcAttackSelector {

    @FunctionalInterface
    private interface AttackProfile {
        void select(Player player, NPC npc);
    }

    private static final Map<Integer, AttackProfile> PROFILES = Map.ofEntries(
            Map.entry(264, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(259, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(247, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(268, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(270, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(274, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(6593, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(273, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(2919, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(2918, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(9033, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(265, LegacyNpcAttackSelector::selectMeleeOrDragonfire),
            Map.entry(6349, LegacyNpcAttackSelector::selectElvarg),
            Map.entry(7273, LegacyNpcAttackSelector::selectBrutalBlueDragon),
            Map.entry(7274, LegacyNpcAttackSelector::selectBrutalRedDragon),
            Map.entry(7275, LegacyNpcAttackSelector::selectBrutalBlackDragon)
    );

    private LegacyNpcAttackSelector() {
    }

    static boolean select(Player player, NPC npc) {
        AttackProfile profile = PROFILES.get(npc.getNpcId());
        if (profile == null) {
            return false;
        }
        profile.select(player, npc);
        return true;
    }

    private static void selectMeleeOrDragonfire(Player player, NPC npc) {
        if (canMelee(player, npc) && Misc.random(1) == 0) {
            selectMelee(npc);
        } else {
            selectDragonfire(npc, 393);
        }
    }

    private static void selectElvarg(Player player, NPC npc) {
        if (canMelee(player, npc) && Misc.random(1) == 0) {
            selectMelee(npc);
        } else {
            selectDragonfire(npc, 1155);
        }
    }

    private static void selectBrutalBlueDragon(Player player, NPC npc) {
        if (Misc.random(5) <= 4) {
            selectMagic(npc);
        } else if (player.distanceToPoint(npc.getX(), npc.getY()) <= 4) {
            selectMelee(npc);
        } else {
            selectDragonfire(npc, 393);
        }
    }

    private static void selectBrutalRedDragon(Player player, NPC npc) {
        selectDragonfire(npc, 393);
    }

    private static void selectBrutalBlackDragon(Player player, NPC npc) {
        boolean canMelee = canMelee(player, npc);
        CombatType attackType = selectBrutalBlackDragonAttack(canMelee, Misc.random(5));
        switch (attackType) {
            case MELEE -> selectMelee(npc);
            case MAGE -> selectMagic(npc);
            case DRAGON_FIRE -> selectDragonfire(npc, 393);
            default -> throw new IllegalStateException("Unexpected Brutal Black Dragon attack type: " + attackType);
        }
    }

    static CombatType selectBrutalBlackDragonAttack(boolean canMelee, int roll) {
        if (roll < 0 || roll > 5) {
            throw new IllegalArgumentException("Roll must be between 0 and 5");
        }
        if (canMelee) {
            return switch (roll) {
                case 0, 1 -> CombatType.MELEE;
                case 2, 3 -> CombatType.MAGE;
                default -> CombatType.DRAGON_FIRE;
            };
        }
        return roll < 3 ? CombatType.MAGE : CombatType.DRAGON_FIRE;
    }

    private static boolean canMelee(Player player, NPC npc) {
        double meleeRange = 1.0 + (npc.getSize() > 1 ? 0.5 : 0.0);
        return npc.getDistance(player.getX(), player.getY()) <= meleeRange
                && PathChecker.hasClearMovementPath(player, npc);
    }

    private static void selectMelee(NPC npc) {
        npc.setAttackType(CombatType.MELEE);
        npc.projectileId = -1;
        npc.endGfx = -1;
    }

    private static void selectMagic(NPC npc) {
        npc.setAttackType(CombatType.MAGE);
        npc.projectileId = 396;
        npc.endGfx = 428;
    }

    private static void selectDragonfire(NPC npc, int projectileId) {
        npc.setAttackType(CombatType.DRAGON_FIRE);
        npc.projectileId = projectileId;
        npc.endGfx = 430;
    }
}
