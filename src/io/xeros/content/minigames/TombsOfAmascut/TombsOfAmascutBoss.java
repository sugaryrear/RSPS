package io.xeros.content.minigames.TombsOfAmascut;

import io.xeros.content.combat.Hitmark;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.content.minigames.TombsOfAmascut.bosses.Akkha;
import io.xeros.content.minigames.TombsOfAmascut.bosses.Baba;
import io.xeros.content.minigames.TombsOfAmascut.bosses.Crondis;
import io.xeros.content.minigames.TombsOfAmascut.bosses.ElidinisWarden;
import io.xeros.content.minigames.TombsOfAmascut.bosses.Kephri;
import io.xeros.content.minigames.TombsOfAmascut.bosses.TumekensWarden;
import io.xeros.content.minigames.TombsOfAmascut.bosses.TumekensWardenFinalPhase;
import io.xeros.content.minigames.TombsOfAmascut.bosses.WardenObelisk;
import io.xeros.content.minigames.TombsOfAmascut.bosses.WardenTspsFinalPhase;
import io.xeros.content.minigames.TombsOfAmascut.bosses.WardensTspsEncounter;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public class TombsOfAmascutBoss extends NPC {

    public TombsOfAmascutBoss(int npcId, Position position, InstancedArea instancedArea) {
        super(npcId, position);
        instancedArea.add(this);//yep this is what adds it to the instance!
        getBehaviour().setRespawn(false);
        getBehaviour().setAggressive(npcId == 11693 ? false : true);
    }

    protected TombsOfAmascutInstance getTombsInstance() {
        if (getInstance() instanceof TombsOfAmascutInstance) {
            return (TombsOfAmascutInstance) getInstance();
        }

        return null;
    }

    protected boolean isFightActive() {
        TombsOfAmascutInstance instance = getTombsInstance();
        return instance != null && instance.isFightStarted();
    }

    protected double getPointsPerDamage() {
        Class<?> type = getClass();
        if (type == Baba.class || type == Akkha.class || type == Kephri.class || type == Crondis.class) {
            return 1.0;
        }
        if (type == WardenObelisk.class || type == WardensTspsEncounter.class) {
            return 1.5;
        }
        if (type == TumekensWarden.class || type == ElidinisWarden.class) {
            return 2.0;
        }
        if (type == TumekensWardenFinalPhase.class || type == WardenTspsFinalPhase.class) {
            return 2.5;
        }
        return 0.0;
    }

    @Override
    public void appendDamage(Entity entity, int damage, Hitmark hitmark) {
        int healthBefore = getHealth().getCurrentHealth();
        super.appendDamage(entity, damage, hitmark);
        if (entity instanceof Player player) {
            int appliedDamage = Math.max(0, healthBefore - getHealth().getCurrentHealth());
            double pointsPerDamage = getPointsPerDamage();
            TombsOfAmascutInstance instance = getTombsInstance();
            if (appliedDamage > 0 && pointsPerDamage > 0 && instance != null) {
                instance.recordEncounterDamage(player, this, appliedDamage * pointsPerDamage);
            }
        }
    }

    /**
     * Applies a client hitsplat without going through full {@link #appendDamage} health reduction.
     */
    public void applyDisplayedHit(Player player, int damage, Hitmark hitmark) {
        if (!hitUpdateRequired) {
            if (player != null) {
                playerHitIndex = player.getIndex();
            }
            hitUpdateRequired = true;
            hitDiff = damage;
            hitmark1 = hitmark;
        } else if (!hitUpdateRequired2) {
            if (player != null) {
                playerHitIndex2 = player.getIndex();
            }
            hitUpdateRequired2 = true;
            hitDiff2 = damage;
            hitmark2 = hitmark;
        }
        lastDamageTaken = damage;
        setUpdateRequired(true);
    }

    public void onDeath() {
        if (getInstance() != null) {
            getInstance().getPlayers().forEach(plr -> {
                plr.getPA().sendQuickSong(296, 0);
            });

            if (getInstance() instanceof TombsOfAmascutInstance instance) {
                instance.refreshRoomGuide();
            }
        }
    }

}
