package io.xeros.model.cycleevent.impl.curses;

import io.xeros.content.combat.formula.rework.MeleeCombatFormula;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.skills.Skill;
import io.xeros.model.cycleevent.Event;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;

public class Turmoil extends Event<Player> {
    private static final int TURMOIL_NPC_LEVEL_CAP = 99;

    double defenceboost = 0.0;
    double attackboost =   0.0;
    double strengthboost =    0.0;
    public Turmoil(String signature,Player attachment,int ticks) {
        super(signature,attachment,ticks);
    }

    private static int getCappedNpcLevel(int level) {
        return Math.max(0, Math.min(level, TURMOIL_NPC_LEVEL_CAP));
    }

    @Override
    public void execute() {

        if (attachment == null || attachment.isDead || attachment.isDisconnected() || attachment.getSession() == null) {
            super.stop();
            return;
        }

        if (!attachment.prayerActive[CombatPrayer.TURMOIL]) {
            attachment.turmoilattack = 0;
            attachment.turmoilstrength = 0;
            attachment.turmoildefence = 0;
            attachment.getPA().sendString(99682, "0%");
            attachment.getPA().sendString(99683, "0%");
            attachment.getPA().sendString(99684, "0%");
            super.stop();
            return;
        }

        attachment.turmoilattack = 0;
        attachment.turmoilstrength = 0;
        attachment.turmoildefence = 0;

        double defenceboost = 15.0;
        double attackboost = 15.0;
        double strengthboost = 23.0;

        if (attachment.npcAttackingIndex > 0) {
            NPC npc = NPCHandler.npcs[attachment.npcAttackingIndex];
            if (npc != null && npc.getCombatDefinition() != null) {

                int npcAtk = getCappedNpcLevel(npc.getCombatDefinition().getLevel(NpcCombatSkill.ATTACK));
                int npcStr = getCappedNpcLevel(npc.getCombatDefinition().getLevel(NpcCombatSkill.STRENGTH));
                int npcDef = getCappedNpcLevel(npc.getCombatDefinition().getLevel(NpcCombatSkill.DEFENCE));

                attackboost += npcAtk * 0.15;
                strengthboost += npcStr * 0.10;
                defenceboost += npcDef * 0.15;

                attachment.turmoilattack = (int) Math.floor(npcAtk * 0.15);
                attachment.turmoilstrength = (int) Math.floor(npcStr * 0.10);
                attachment.turmoildefence = (int) Math.floor(npcDef * 0.15);
            }

        } else if (attachment.playerAttackingIndex > 0) {
            Player other = PlayerHandler.players[attachment.playerAttackingIndex];
            if (other != null) {
                int otherAtk = other.playerLevel[Skill.ATTACK.getId()];
                int otherStr = other.playerLevel[Skill.STRENGTH.getId()];
                int otherDef = other.playerLevel[Skill.DEFENCE.getId()];

                attachment.turmoilattack = (int) Math.floor(otherAtk * 0.15);
                attachment.turmoilstrength = (int) Math.floor(otherStr * 0.10);
                attachment.turmoildefence = (int) Math.floor(otherDef * 0.15);

                attackboost += otherAtk * 0.15;
                strengthboost += otherStr * 0.10;
                defenceboost += otherDef * 0.15;
            }
        }

        attachment.getPA().sendString(99682, String.format("%.1f%%", attackboost));
        attachment.getPA().sendString(99683, String.format("%.1f%%", strengthboost));
        attachment.getPA().sendString(99684, String.format("%.1f%%", defenceboost));
    }
}
