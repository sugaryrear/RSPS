package io.xeros.content.skills.slayer.NPCs;

import io.xeros.content.combat.common.CommonCombatMethod;
import io.xeros.content.combat.common.hit.HitBuilder;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.skills.Skill;
import io.xeros.model.CombatType;
import io.xeros.model.SoundType;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

public final class CaveHorrorNPC extends NPC {

    private static final int SCREAM_ANIMATION = 4237;
    private static final int SCREAM_PLAYER_ANIMATION = 2835;
    private static final int SCREAM_SOUND = 497;
    private static final int WITCHWOOD_ICON = 8923;
    private static final int WITCHWOOD_ICON_VARIANT = 18760;

    public CaveHorrorNPC(int index, int npcId, NpcDef definition) {
        super(index, npcId, definition);
        setCombatMethod(new CaveHorrorCombatMethod());
    }

    @Override
    public NPC provideRespawnInstance() {
        return new CaveHorrorNPC(getIndex(), getNpcId(), getDefinition());
    }

    private static final class CaveHorrorCombatMethod extends CommonCombatMethod {
        private int attackSpeed = 4;

        @Override
        public boolean prepareAttack(Entity entity, Player target) {
            if (!(entity instanceof CaveHorrorNPC npc) || target == null) return false;

            int amulet = target.playerEquipment[Player.playerAmulet];
            boolean hasIcon = amulet == WITCHWOOD_ICON || amulet == WITCHWOOD_ICON_VARIANT;
            boolean scream = !hasIcon || Misc.random(1) == 0;
            attackSpeed = hasIcon && scream ? 5 : 4;

            int hitpoints = target.getLevelForXP(target.playerXP[Skill.HITPOINTS.getId()]);
            int damage = scream && !hasIcon
                    ? Math.max(1, hitpoints / 10)
                    : Misc.random(Math.max(0, npc.maxHit));
            if (target.prayerActive[CombatPrayer.PROTECT_FROM_MELEE]) {
                damage = 0;
            }

            if (scream) {
                npc.startAnimation(SCREAM_ANIMATION);
                target.startAnimation(SCREAM_PLAYER_ANIMATION);
                target.getPA().sendSound(SCREAM_SOUND, SoundType.AREA_SOUND, npc);
            }

            HitBuilder hit = new HitBuilder(npc, target, damage, null);
            hit.setAccuracyType(CombatType.MAGE);
            hit.setPrayerType(CombatType.MELEE);
            hit.setPrayerProtectionPercentage(0);
            hit.setForceAccurate(scream && !hasIcon);
            hit.setDelay(0);
            hit.execute();
            return true;
        }

        @Override
        public int getAttackSpeed(Entity entity) {
            return attackSpeed;
        }

        @Override
        public int moveCloseToTargetTileRange(Entity entity) {
            return 1;
        }
    }
}
