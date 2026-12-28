package io.xeros.content.combat.core;

import io.xeros.content.bosses.DonorBoss;
import io.xeros.content.bosses.DonorBoss2;
import io.xeros.content.bosses.DonorBoss3;
import io.xeros.content.bosses.abyssalsire.AbyssalSireNPC;
import io.xeros.content.bosses.hydra.HydraStage;
import io.xeros.content.minigames.warriors_guild.WarriorsGuild;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.slayer.SlayerMaster;
import io.xeros.content.skills.slayer.Task;
import io.xeros.content.skills.slayer.TaskOnlyArea;
import io.xeros.model.Npcs;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.thrall.ThrallSystem;

import java.util.Optional;
import java.util.Set;

public class AttackNpcCheck {


    private static void sendCheckMessage(Player c, boolean sendMessages, String message) {
        if (sendMessages) {
            c.sendMessage(message);
        }
    }


    //interesting..can this be used in leviathan for the "weak spot" mechanic?
    private static boolean checkDirectionalAttackRestriction(Player player, NPC npc, boolean sendMessages) {
        switch (npc.getNpcId()) {
            case 2250:
                if (player.getY() < npc.getY()) {
                    sendCheckMessage(player, sendMessages, "You can't attack that from the south side.");
                    return false;
                }
                return true;
            case 2253:
                if (player.getX() < npc.getX() + 1) {
                    sendCheckMessage(player, sendMessages, "You can't attack that from the west side.");
                    return false;
                }
                return true;
            case 2256:
                if (player.getY() > npc.getY() - 1) {
                    sendCheckMessage(player, sendMessages, "You can't attack that from the north side.");
                    return false;
                }
                return true;
            default:
                return true;
        }
    }

    // Add this at the top of the class
    private static final Set<Integer> MULTI_COMBAT_NPCS = Set.of(
            Npcs.REVENANT_MALEDICTUS
    );

    public static boolean check(Player c, Entity targetEntity, boolean sendMessages) {
        NPC npc = targetEntity.asNPC();
        if (npc == null || npc.getHealth().getMaximumHealth() == 0) {
            System.out.println("npc (" + npc.getNpcId() + ") cant be attacked its null");
            return false;
        }
        if (npc.getNpcId() == Npcs.GRIP && !c.getQuesting().getHeroesQuest().canAttackGrip()) {
            sendCheckMessage(c, sendMessages, c.getQuesting().getHeroesQuest().needsPartner()
                    ? "Speak to Seth outside the mansion to arrange a lookout."
                    : "You have no reason to attack Grip.");
            return false;
        }
        if (!npc.canBeAttacked(c)) {
            System.out.println("npc (" + npc.getNpcId() + ") cant be attacked because something its doing right now. ");
            return false;
        }
        if (Boundary.isIn(c, Boundary.DONATOR_ZONE_BLOODY)) {
            if (npc.getNpcId() == 10532) {
                if (!c.getRights().isOrInherits(Right.DONATOR)) {
                    c.sendMessage("@red@You need Donator or higher to kill this boss!");
                    return false;
                }
                if (DonorBoss3.isOnCooldown(c)) {
                    c.sendMessage(DonorBoss3.getLimitReachedMessage(c));
                    return false;
                }
            }
            return true;
        }

        if (!TaskOnlyArea.checkAll(c, npc)) {
            return false;
        }
        if (!checkDirectionalAttackRestriction(c, npc, sendMessages)) {
            return false;
        }

//        if (!PathFinder.getPathFinder().accessable(c, npc.getX(), npc.getY())) {
//            c.sendMessage("You cannot reach that!");
//            return false;
//        }

        // Inferno pillar
        if (npc.getNpcId() == 7710) {
            return false;
        }

        // Unpoked vorkath can't attack
//        if (npc.getNpcId() == Npcs.VORKATH_5) {
//            return false;
//        }

        if (PetHandler.isPet(npc.getNpcId())) {
            System.out.println("cant attack a pet");
            return false;
        }

        if (ThrallSystem.isThrall(npc.getNpcId())) {
            return false;
        }


        // In the check method, modify the single-way combat check:
        if (!(npc instanceof AbyssalSireNPC) && !npc.getPosition().inMulti()
                && !MULTI_COMBAT_NPCS.contains(npc.getNpcId())) {
            // Existing single-way combat checks (for all other NPCs)
            if (!c.getPosition().inMulti() && (c.underAttackByPlayer > 0 && c.underAttackByNpc != npc.getIndex())
                    || (c.underAttackByNpc > 0 && c.underAttackByNpc != npc.getIndex() && npc.getIndex() != 1969 && npc.getIndex() != 7514 && npc.getIndex() != 7859)) {
                sendCheckMessage(c, sendMessages, "You are already in combat.");
                return false;
            }


        } else if (MULTI_COMBAT_NPCS.contains(npc.getNpcId())) {
            // Revenant Maledictus: Multi-combat behavior
            // Allow multiple players to attack
            // Only check if player is already in combat with another player
            if (c.underAttackByPlayer > 0 && c.underAttackByNpc != npc.getIndex()) {
                sendCheckMessage(c, sendMessages, "You are already in combat with a player.");
                return false;
            }
            // No check for npc.underAttackBy - multiple players can attack
        }

        switch (npc.getNpcId()) {

            case 7563:
            case 5916:
            case 2045:
                return true; // Skip "I am already under attack" check
            case 8781:
                if (c.getDonorBossKC() >= DonorBoss.getDonorKC(c)) {
                    c.sendMessage("You've already killed the Donor Boss Enough times today!");
                    return false;
                }
                break;
            case 10531:
                if (c.amDonated <= 249) {
                    c.sendMessage("@red@You need Extreme Donator or higher to kill this boss!");
                    return false;
                }
                if (c.getDonorBossKCx() >= DonorBoss2.getDonorKC(c)) {
                    c.sendMessage("You've already killed the Donor Boss Enough times today!");
                    return false;
                }
                break;
            case 10532:
                if (!c.getRights().isOrInherits(Right.DONATOR)) {
                    c.sendMessage("@red@You need Donator or higher to kill this boss!");
                    return false;
                }
                if (DonorBoss3.isOnCooldown(c)) {
                    c.sendMessage(DonorBoss3.getLimitReachedMessage(c));
                    return false;
                }
                break;
        }

        if ((c.underAttackByPlayer > 0 || c.underAttackByNpc > 0) && c.underAttackByNpc != npc.getIndex() && !c.getPosition().inMulti()) {
            sendCheckMessage(c, sendMessages, "I am already under attack.");
            return false;
        }

        // Zulrah
        if (npc.getNpcId() >= 2042 && npc.getNpcId() <= 2044 || npc.getNpcId() == 6720) {
            if (c.getZulrahEvent().isTransforming()) {
                return false;
            }
            if (c.getZulrahEvent().getStage() == 0) {
                return false;
            }
        }


        //craws bow
        if (c.playerEquipment[Player.playerWeapon] == 22547 || c.playerEquipment[Player.playerWeapon] == 22542 || c.playerEquipment[Player.playerWeapon] == 22552 ) {
            sendCheckMessage(c, sendMessages, "Your weapon needs more then 1000 charges to function properly.");
            return false;
        }
//toxic staff of the dead
        if (c.playerEquipment[Player.playerWeapon] == 12904 && c.usingSpecial) {
            c.usingSpecial=false;
            c.getItems().updateSpecialBar();
            c.attacking.reset();
            return false;
        }

//this is where the slayer level is checked
        Optional<Task> task = SlayerMaster.get(npc.getName());
        if (npc.getNpcId() == Npcs.KARUULM_HYDRA) {
            if (c.playerLevel[Skill.SLAYER.getId()] < 95) {
                sendCheckMessage(c, sendMessages, "You need a slayer level of 95 to attack this npc.");
                c.attacking.reset();
                return false;
            }
            if (!c.getSlayer().onTask("hydra")) {
                sendCheckMessage(c, sendMessages, "You need a Hydra task to attack this npc.");
                c.attacking.reset();
                return false;
            }
        }
        if (task.isPresent()) {
            int level = task.get().getLevel();
            if (c.playerLevel[Skill.SLAYER.getId()] < level) {
                sendCheckMessage(c, sendMessages, "You need a slayer level of " + level + " to attack this npc.");
                c.attacking.reset();
                return false;
            }
        }

//TODO: you would add npcs that are "on task" only here areas such as that one area in morytania spider cave
        //like as in: if you are attacking an npc in a BOUNDARY you CHECK if you have the task for that NPC  and only THEN
        //can you attack the NPC!
        if(Boundary.isIn(c, Boundary.DONATOR_ZONE_BLOODY) && npc.getNpcId() == 499){
            if (!c.getSlayer().onTask("thermonuclear smoke devil") && !c.getSlayer().onTask("smoke devil")) {
                sendCheckMessage(c, sendMessages, "You do not have a "+npc.getName().replace("_", " ")+" task.");
                return false;
            }
        }

        if (npc.getNpcId() == Npcs.CERBERUS) {
            if (!c.getSlayer().onTask("cerberus") && !c.getSlayer().onTask("hellhound")) {
                sendCheckMessage(c, sendMessages, "You need a Cerberus or Hellhound task to fight Cerberus.");
                return false;
            }

        }

        if (npc.getNpcId() == 492) {
            if (!c.getSlayer().onTask("kraken") ) {
                sendCheckMessage(c, sendMessages, "You do not have a cave kraken task.");
                return false;
            }
            if (!c.getSlayer().getTask().isPresent() || !c.getSlayer().getTask().get().getPrimaryName().contains("kraken")) {
                sendCheckMessage(c, sendMessages, "You do not have a cave kraken task.");
                return false;
            }
        }




        if (!(npc instanceof AbyssalSireNPC) && npc.getNpcId() != 5890 && npc.getNpcId() != 5916) {
            if ((c.underAttackByPlayer > 0 || c.underAttackByNpc > 0) && c.underAttackByNpc != npc.getIndex() && !c.getPosition().inMulti()) {
                sendCheckMessage(c, sendMessages, "I am already under attack.");
                return false;
            }
        }
        if (npc.spawnedBy != c.getIndex() && npc.spawnedBy > 0 && !Boundary.isIn(c, Boundary.XERIC)) {
            sendCheckMessage(c, sendMessages, "This monster was not spawned for you.");
            return false;
        }
        if (c.getX() == npc.getX() && c.getY() == npc.getY()) {
            c.getPA().walkTo(0, 1);
        }

        if (Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS) && !Boundary.isIn(c, Boundary.GODWARS_BOSSROOMS)) {
            sendCheckMessage(c, sendMessages, "You cannot attack that npc from outside the room.");
            return false;
        }


        return true;
    }

}
