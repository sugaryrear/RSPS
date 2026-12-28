package io.xeros.model.entity.npc;

import io.xeros.Configuration;
import io.xeros.content.bosses.*;
import io.xeros.content.bosses.donatorboss.DonatorBossKBD;
import io.xeros.content.bosses.hydra.AlchemicalHydra;
import io.xeros.content.bosses.kalphitequeen.KalphiteQueenNPC;
import io.xeros.content.bosses.nex.NexNpc;

import io.xeros.content.combat.common.CommonCombatMethod;
import io.xeros.content.combat.death.NPCDeath;
import io.xeros.content.commands.admin.dboss;
import io.xeros.content.commands.helper.vboss;
import io.xeros.content.globalboss.*;
import io.xeros.content.minigames.inferno.AncestralGlyph;
import io.xeros.content.minigames.inferno.InfernoWaveData;
import io.xeros.content.minigames.arbograve.bosses.GreatOlm;
import io.xeros.content.minigames.pest_control.PestControl;
import io.xeros.content.minigames.TombsOfAmascut.instance.TombsOfAmascutInstance;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.model.*;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.AnimationLength;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.actions.NPCHitPlayer;
import io.xeros.model.entity.npc.actions.NpcAggression;
import io.xeros.model.entity.npc.data.NpcCombatSounds;
import io.xeros.model.entity.npc.data.RespawnTime;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.thrall.ThrallSystem;
import io.xeros.util.Misc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class NPCProcess {

    private static final Logger logger = LoggerFactory.getLogger(NPCProcess.class);

    private final NPCHandler npcHandler;

    NPCProcess(NPCHandler npcHandler) {
        this.npcHandler = npcHandler;
    }

    private int i;
    private NPC npc;
    private int type;
    //private AlchemicalHydra hydraInstance;
    private boolean playersOnline = true;

    private NPC getThrallTarget(Player player, NPC thrall) {
        NPC target = getThrallTarget(player.npcAttackingIndex, thrall);
        if (target == null) {
            target = getThrallTarget(player.npcFollowingIndex, thrall);
        }
        if (target == null) {
            target = getThrallTarget(player.underAttackByNpc, thrall);
        }
        if (target == null && player.combatFollowing) {
            target = getThrallTarget(player.getTargeted(), thrall);
        }
        if (target == null && player.combatFollowing) {
            target = getThrallTarget(player.lastAttackedEntity.get(), thrall);
        }
        if (target == null) {
            target = getRecentThrallTarget(player, thrall);
        }
        return target;
    }

    private NPC getRecentThrallTarget(Player player, NPC thrall) {
        NPC bestTarget = null;
        long bestAttackTime = 0;
        long now = System.currentTimeMillis();

        for (NPC target : NPCHandler.npcs) {
            if (getThrallTarget(target, thrall) == null) {
                continue;
            }
            if (target.underAttackBy != player.getIndex()) {
                continue;
            }
            if (now - target.lastDamageTaken > TimeUnit.SECONDS.toMillis(10)) {
                continue;
            }
            if (target.lastDamageTaken > bestAttackTime) {
                bestAttackTime = target.lastDamageTaken;
                bestTarget = target;
            }
        }

        return bestTarget;
    }

    private NPC getThrallTarget(int index, NPC thrall) {
        if (index <= 0 || index >= NPCHandler.npcs.length) {
            return null;
        }

        return getThrallTarget(NPCHandler.npcs[index], thrall);
    }

    private NPC getThrallTarget(Entity entity, NPC thrall) {
        if (entity == null || !entity.isNPC()) {
            return null;
        }

        return getThrallTarget(entity.asNPC(), thrall);
    }

    private NPC getThrallTarget(NPC target, NPC thrall) {
        if (target == null || target == thrall || target.isDeadOrDying()) {
            return null;
        }

        if (target.getHealth().getCurrentHealth() <= 0 || target.getHeight() != thrall.getHeight()) {
            return null;
        }

        if (target.getInstance() != thrall.getInstance()) {
            return null;
        }

        return target;
    }

    public void setNpc(int i) {
        this.i = i;
        if (NPCHandler.npcs[i] == null) {
            logger.debug("Trying to process null npc index: " + i);
            return;
        }
        npc = NPCHandler.npcs[i];
        type = NPCHandler.npcs[i].getNpcId();
    }


    public void process(int i) {
        this.i = i;
        if (NPCHandler.npcs[i] == null) {
            logger.debug("Trying to process null npc index: " + i);
            return;
        }
        npc = NPCHandler.npcs[i];
        type = NPCHandler.npcs[i].getNpcId();
        if (!playersOnline && canSkipHeavyProcessing()) {
            tickIdleNpc();
            return;
        }

        processing();
    }

    void setPlayersOnline(boolean playersOnline) {
        this.playersOnline = playersOnline;
    }

    private void processing() {
        long now = System.currentTimeMillis();
        boolean hasPlayersInRegion =
                !npc.getRegionProvider().get(npc.getX(), npc.getY()).playersInRegion.isEmpty();

        if (!hasPlayersInRegion && canSkipHeavyProcessing()) {
            tickIdleNpc();
            return;
        }

        if (npc.getInstance() != null) {
            npc.getInstance().tick(npc);
            if (npc.getInstance().isDisposed()) {
                logger.debug("NPC instance was disposed, unregistering {}", npc);
                npc.unregister();
                return;
            }
        }

        Player slaveOwner = (PlayerHandler.players[npc.summonedBy]);
        if (slaveOwner == null && npc.summoner) {
            npc.absX = 0;
            npc.absY = 0;
        }
        if (slaveOwner != null && npc.summoner) {
            boolean allowSnapToOwner = slaveOwner.hasFollower || npc.getNpcId() == 326;
            if (allowSnapToOwner && (!slaveOwner.goodDistance(npc.getX(), npc.getY(), slaveOwner.absX, slaveOwner.absY,
                    15) || slaveOwner.heightLevel != npc.heightLevel)) {
                npc.absX = slaveOwner.absX;
                npc.absY = slaveOwner.absY;
                npc.heightLevel = slaveOwner.heightLevel;
            }
        }
        if (slaveOwner == null && npc.ThrallSummoner) {
            npc.absX = 0;
            npc.absY = 0;
        }
        if (slaveOwner != null && slaveOwner.hasThrall && (!slaveOwner.goodDistance(npc.getX(), npc.getY(), slaveOwner.absX, slaveOwner.absY,
                15) || slaveOwner.heightLevel != npc.heightLevel) && npc.ThrallSummoner) {
            int offsetX = 0;
            int offsetY = 0;
            if (slaveOwner.getRegionProvider().getClipping(slaveOwner.getX() - (slaveOwner.hasPetSpawned ? 2 : 1), slaveOwner.getY(), slaveOwner.heightLevel, -(slaveOwner.hasPetSpawned ? 2 : 1), 0)) {
                offsetX = slaveOwner.hasPetSpawned ? -2 : -1;
            } else if (slaveOwner.getRegionProvider().getClipping(slaveOwner.getX() + (slaveOwner.hasPetSpawned ? 2 : 1), slaveOwner.getY(), slaveOwner.heightLevel, (slaveOwner.hasPetSpawned ? 2 : 1), 0)) {
                offsetX = slaveOwner.hasPetSpawned ? 2 : 1;
            } else if (slaveOwner.getRegionProvider().getClipping(slaveOwner.getX(), slaveOwner.getY() - (slaveOwner.hasPetSpawned ? 2 : 1), slaveOwner.heightLevel, 0, -(slaveOwner.hasPetSpawned ? 2 : 1))) {
                offsetY = slaveOwner.hasPetSpawned ? -2 : -1;
            } else if (slaveOwner.getRegionProvider().getClipping(slaveOwner.getX(), slaveOwner.getY() + (slaveOwner.hasPetSpawned ? 2 : 1), slaveOwner.heightLevel, 0, (slaveOwner.hasPetSpawned ? 2 : 1))) {
                offsetY = slaveOwner.hasPetSpawned ? 2 : 1;
            }

            npc.absX = slaveOwner.absX + offsetX;
            npc.absY = slaveOwner.absY + offsetY;
            npc.heightLevel = slaveOwner.heightLevel;
            // FIX: Check both attacking and being attacked
            if (slaveOwner.npcAttackingIndex > 0) {
                // Player is attacking this NPC
                npc.underAttack = true;
                npc.setNpcAttackingIndex(slaveOwner.npcAttackingIndex);
                npc.setPlayerAttackingIndex(0);
            } else if (slaveOwner.underAttackByNpc > 0) {
                // Player is being attacked by this NPC
                npc.underAttack = true;
                npc.setNpcAttackingIndex(slaveOwner.underAttackByNpc);
                npc.setPlayerAttackingIndex(0);
            } else {
                npc.underAttack = true;
                npc.setNpcAttackingIndex(0);
                npc.setPlayerAttackingIndex(slaveOwner.getIndex());
            }

        }

        if (npc.actionTimer > 0) {
            npc.actionTimer--;
        }

        if (npc.freezeTimer > 0) {
            npc.freezeTimer--;
        }
        if (npc.hitDelayTimer > 0) {
            npc.hitDelayTimer--;
        }
        if (npc.hitDelayTimer == 1) {
            npc.hitDelayTimer = 0;
            NPCHitPlayer.applyDamage(npc, npcHandler);
        }
        if (npc.attackTimer > 0) {
            npc.attackTimer--;
        }

//        if (npc.getNpcId() == 7553) {
//            npc.walkingHome = true;
//        }
//        if (npc.getNpcId() == 7555) {
//            npc.walkingHome = true;
//        }
//        if (npc.getNpcId() == 679) {
//            if (Misc.random(30) == 3) { //how often he says it
//                npc.setUpdateRequired(true); //update to the players view
//                npc.forceChat("Come check out my wares!"); //npc forced text example
//            }
//        }
//        if (npc.getNpcId() == 8583) {
//            npc.getBehaviour().isAggressive();
//            npc.getBehaviour().setRespawn(false);
//        }

//ah so thats how you do it lmfao..






        if (npc.getNpcId() == 6600 && !npc.isDead()) {
            NPC runiteGolem = NPCHandler.getNpc(6600);
            if (runiteGolem != null && !runiteGolem.isDead()) {
                npc.setDead(true);
                npc.needRespawn = false;
                npc.actionTimer = 0;
            }
        }

        if (npc.getInstance() == null) { // Only delete summoned npcs when not inside an instance
            if (npc.spawnedBy > 0) { // delete summons npc
                Player spawnedBy = PlayerHandler.players[npc.spawnedBy];
                if (spawnedBy == null || spawnedBy.heightLevel != npc.heightLevel || spawnedBy.respawnTimer > 0
                        || !spawnedBy.goodDistance(npc.getX(), npc.getY(), spawnedBy.getX(),
                        spawnedBy.getY(),
                        NPCHandler.isFightCaveNpc(npc) ? 60 : NPCHandler.isSkotizoNpc(npc) ? 60 : NPCHandler.isNex(npc) ? 60 : 20)) {
                    npc.unregister();
                }
            }
        }
        if (npc.lastX != npc.getX() || npc.lastY != npc.getY()) {
            npc.lastX = npc.getX();
            npc.lastY = npc.getY();
        }

//        if (hydraInstance != null) {
//            hydraInstance.onTick();
//        }

        // Inferno glyph movement
        if (npc.getNpcId() == InfernoWaveData.ANCESTRAL_GLYPH) {
            if (PlayerHandler.players[npc.spawnedBy] != null) {
                AncestralGlyph.handleMovement(PlayerHandler.players[npc.spawnedBy], npc);
            }
        }


        if (type == 8059 || type == 8027) {
            npc.setFacePlayer(false);
        }
        if (type == 8060) {
            npc.setFacePlayer(true);
        }
        if (type >= 2042 && type <= 2044 && npc.getHealth().getCurrentHealth() > 0) {
            Player player = PlayerHandler.players[npc.spawnedBy];
            if (player != null && player.getZulrahEvent().getNpc() != null
                    && npc.equals(player.getZulrahEvent().getNpc())) {
                int stage = player.getZulrahEvent().getStage();
                if (type == 2042) {
                    if (stage == 0 || stage == 1 || stage == 4 || stage == 9 && npc.totalAttacks >= 20
                            || stage == 11 && npc.totalAttacks >= 5) {
                        return;
                    }
                }
                if (type == 2044) {
                    if ((stage == 5 || stage == 8) && npc.totalAttacks >= 5) {
                        return;
                    }
                }
            }
        }
        handleRockCrabTransform();
        handleSpinolypTransform();

        // Force crab aggression (Rock Crabs + Sand Crabs)
//        if (npc.getNpcId() == 100 || npc.getNpcId() == 101 || npc.getNpcId() == 5935) {
//            npc.getBehaviour().setAggressive(true);
//            if (npc.getCombatDefinition() != null) {
//                npc.getCombatDefinition().setAggressive(true);
//            }
//            npc.randomWalk = false;
//        }
        long aggroStart = System.nanoTime();
        NpcAggression.doAggression(npc, npcHandler);
        long aggroTimeMs = (System.nanoTime() - aggroStart) / 1_000_000L;
        if (aggroTimeMs > 1) {
            logger.warn("Aggro {}ms npc={} at {},{},{}", aggroTimeMs, npc.getNpcId(), npc.getX(), npc.getY(), npc.getHeight());
        }


        if (Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS)) {
            if (!npc.underAttack && NpcAggression.getCloseRandomPlayer(npc) <= 0) {
                npc.getHealth().reset();
            }
        }
        ///if (npcs[i].killerId <= 0) {
        if (now - npc.lastDamageTaken > 5000 && !npc.underAttack) {
            npc.underAttackBy = 0;
            npc.randomWalk = true;
        }
        if (now - npc.lastDamageTaken > 10000) {
            npc.underAttackBy = 0;
            npc.underAttack = false;
            npc.randomWalk = true;
        }

        if (npc.isGodmode && npc.getNpcId() == 1101) {
            return;
        }

        if (NpcAggression.isWaitingForTombsFightStart(npc)) {//do we need this? in tombs of amascut lol?
            NpcAggression.clearPlayerTarget(npc);
        } else if ((npc.getPlayerAttackingIndex() > 0 || npc.underAttack)
                && npc.isAutoRetaliate()
                && !npc.walkingHome
                && !PestControl.isRavager(npc)
                && npcHandler.retaliates(npc.getNpcId())) {
            if (!npc.isDead()) {
                int p = npc.getPlayerAttackingIndex();
                if (PlayerHandler.players[p] != null) {
                    Player player = PlayerHandler.players[p];

                    if (isDisqualifiedTombsPlayer(player)) {
                        npc.setPlayerAttackingIndex(0);
                        npc.underAttack = false;
                        npc.facePlayer(0);
                        if (npc.getCurrentAttack() != null) {
                            npc.setCurrentAttack(null);
                        }
                        return;
                    }

                    boolean isMaledictus = npc.getNpcId() == Npcs.REVENANT_MALEDICTUS;
                    if ((player.underAttackByPlayer > 0 || player.underAttackByNpc > 0)
                            && player.underAttackByNpc != npc.getIndex() && !player.getPosition().inMulti() && !isMaledictus) {
                        return;
                    }

                    if (!npc.summoner && !npc.ThrallSummoner) {
                        if (player.getInferno() != null && player.getInferno().kill.contains(npc)) {
                            return;
                        }
                        if (npc.overlapsPlayerFootprint(player)) {
                            npcHandler.stepAway(npc, player);
                            npc.randomWalk = false;
                            if (!(npc instanceof NexNpc)) {
                                npc.facePlayer(player.getIndex());
                            }
                            return;
                        }
                        if (npc.combatMethod instanceof CommonCombatMethod ccm) {
                            ccm.set(npc, player);
                            ccm.doFollowLogic();
                            npc.facePlayer(player.getIndex());
                        } else {
                            npcHandler.followPlayer(npc, player.getIndex());
                        }

                        if (npc.attackTimer == 0) {
                            if (npc.getNpcAutoAttacks().isEmpty()) {//here is what starts it all.
                                npcHandler.attackPlayer(player, npc);
                            } else {
                                npc.selectAutoAttack(player);
                                npc.attack(player, npc.getCurrentAttack());
                            }
                        }
                    } else if (npc.summoner) {
                        Player c = PlayerHandler.players[p];
                        if (c.absX == npc.absX && c.absY == npc.absY) {
                            npcHandler.stepAway(npc);
                            npc.randomWalk = false;
                            if (npc.getNpcId() == InfernoWaveData.JAL_NIB) {
                                return;
                            }
                            npc.facePlayer(c.getIndex());
                        } else {
                            if (c.getInferno() != null && c.getInferno().kill.contains(npc)) {
                                return;
                            }
                            npcHandler.followPlayer(npc, c.getIndex());
                        }
                    }
                } else {
                    npc.setPlayerAttackingIndex(0);
                    npc.underAttack = false;
                    npc.facePlayer(0);
                }
            }
        }

        if (npc.ThrallSummoner) {
            Player c = PlayerHandler.players[npc.summonedBy];
            NPC target = c == null ? null : getThrallTarget(c, npc);
            if (target == null && c != null && c.absX == npc.absX && c.absY == npc.absY) {
                int offsetX = 0;
                int offsetY = 0;
                if (c.getRegionProvider().getClipping(c.getX() - (c.hasPetSpawned ? 2 : 1), c.getY(), c.heightLevel, -(c.hasPetSpawned ? 2 : 1), 0)) {
                    offsetX = c.hasPetSpawned ? -2 : -1;
                } else if (c.getRegionProvider().getClipping(c.getX() + (c.hasPetSpawned ? 2 : 1), c.getY(), c.heightLevel, (c.hasPetSpawned ? 2 : 1), 0)) {
                    offsetX = c.hasPetSpawned ? 2 : 1;
                } else if (c.getRegionProvider().getClipping(c.getX(), c.getY() - (c.hasPetSpawned ? 2 : 1), c.heightLevel, 0, -(c.hasPetSpawned ? 2 : 1))) {
                    offsetY = c.hasPetSpawned ? -2 : -1;
                } else if (c.getRegionProvider().getClipping(c.getX(), c.getY() + (c.hasPetSpawned ? 2 : 1), c.heightLevel, 0, (c.hasPetSpawned ? 2 : 1))) {
                    offsetY = c.hasPetSpawned ? 2 : 1;
                }

                if (offsetX == 0 && offsetY == 0) {
                    npcHandler.stepAway(npc);
                    npc.randomWalk = false;
                    npc.facePlayer(c.getIndex());
                    if (npc.getCurrentAttack() != null) {
                        npc.setCurrentAttack(null);
                    }
                    return;
                }

                npc.absX = c.absX + offsetX;
                npc.absY = c.absY + offsetY;
            }
            if (target != null) {
                npc.underAttack = true;
                npc.randomWalk = false;
                npc.setNpcAttackingIndex(target.getIndex());
                npc.setPlayerAttackingIndex(0);
                npc.faceNPC(target.getIndex());
                if (npc.getNpcAutoAttacks().isEmpty()) {
                    ThrallSystem.handleThrallAutoAttack(npc);
                }
                npc.selectAutoAttack(target);

                var thrallAttack = npc.getCurrentAttack();
                boolean targetInRange = npc.getDistance(target.getX(), target.getY())
                        <= ((double) thrallAttack.getDistanceRequiredForAttack()) + (npc.getSize() > 1 ? 0.5 : 0.0);
                boolean hasProjectilePath = true;

                if (NPCHandler.projectileClipping && !thrallAttack.isIgnoreProjectileClipping()) {
                    CombatType combatType = thrallAttack.getCombatType();
                    if (combatType == CombatType.MAGE || combatType == CombatType.RANGE) {
                        hasProjectilePath = PathChecker.raycast(npc, target, true) || PathChecker.raycast(target, npc, true);
                    }
                }

                if (!targetInRange) {
                    NPCDumbPathFinder.follow(npc, target);
                } else if (!hasProjectilePath && !NPCDumbPathFinder.sidestepForLineOfSight(npc, target)) {
                    NPCDumbPathFinder.walkTowards(npc, target.getX(), target.getY());
                }

                if (npc.attackTimer == 0) {
                    npc.attack(target, thrallAttack);
                }
            }
            if (c != null && target == null) {
                npc.underAttack = false;
                npc.setNpcAttackingIndex(0);
                npc.setPlayerAttackingIndex(0);
                if (c.absX == npc.absX && c.absY == npc.absY) {
                    npcHandler.stepAway(npc);
                    npc.randomWalk = false;
                    npc.facePlayer(c.getIndex());
                    if (npc.getCurrentAttack() != null) {
                        npc.setCurrentAttack(null);
                    }
                } else {
                    npcHandler.followPlayer(npc, c.getIndex());
                    if (npc.getCurrentAttack() != null) {
                        npc.setCurrentAttack(null);
                    }
                }
            }
        }

        // Random walking and walking home
        if ((!npc.underAttack) && !NPCHandler.isFightCaveNpc(npc) && npc.randomWalk && !npc.isDead() && npc.getBehaviour().isWalkHome()) {
            npc.facePlayer(0);
            npc.setPlayerAttackingIndex(0);
            if (npc.spawnedBy == 0) {
                if ((npc.absX > npc.makeX + Configuration.NPC_RANDOM_WALK_DISTANCE)
                        || (npc.absX < npc.makeX - Configuration.NPC_RANDOM_WALK_DISTANCE)
                        || (npc.absY > npc.makeY + Configuration.NPC_RANDOM_WALK_DISTANCE)
                        || (npc.absY < npc.makeY - Configuration.NPC_RANDOM_WALK_DISTANCE)
                        && npc.getNpcId() != 1635 && npc.getNpcId() != 1636 && npc.getNpcId() != 1637
                        && npc.getNpcId() != 1638 && npc.getNpcId() != 1639 && npc.getNpcId() != 1640
                        && npc.getNpcId() != 1641 && npc.getNpcId() != 1642 && npc.getNpcId() != 1643
                        && npc.getNpcId() != 1654 && npc.getNpcId() != 7302) {
                    npc.walkingHome = true;
                }
            }

            if (npc.walkingType >= 0) {
                switch (npc.walkingType) {
                    case 5:
                        npc.facePosition(npc.absX - 1, npc.absY);
                        break;
                    case 4:
                        npc.facePosition(npc.absX + 1, npc.absY);
                        break;
                    case 3:
                        npc.facePosition(npc.absX, npc.absY - 1);
                        break;
                    case 2:
                        npc.facePosition(npc.absX, npc.absY + 1);
                        break;
                }
            }

            if (npc.walkingType == 1 && (!npc.underAttack) && !npc.walkingHome) {//where the npc randomly walks around walkingtype == 1 = "walk"
                Position destination = npc.getRandomWalkDestination();
                if (destination != null && npc.getX() == destination.getX() && npc.getY() == destination.getY()) {
                    npc.setRandomWalkDestination(null);
                }

                if (now  - npc.getLastRandomWalk() > npc.getRandomWalkDelay()) {
                    if (npc.getNpcId() >= 1635 && npc.getNpcId() <= 1643 || npc.getNpcId() == 1654
                            || npc.getNpcId() == 7302) {//baby implimgs
                        npc.setRandomWalkDestination(new Position(npc.getX() - 1 + Misc.random(8),
                                npc.getY() - 1 + Misc.random(8), npc.getHeight()));
                    } else {
                        int movingToX = npc.makeX - 1 + Misc.random(2);
                        int movingToY = npc.makeY - 1 + Misc.random(2);
                        npc.setRandomWalkDestination(new Position(movingToX, movingToY, npc.getHeight()));
                    }
                    npc.setRandomWalkDelay(TimeUnit.SECONDS.toMillis(1 + Misc.random(2)));
                    npc.setLastRandomWalk(now);
                }

                destination = npc.getRandomWalkDestination();
                if (destination != null && (npc.getX() != destination.getX() || npc.getY() != destination.getY())) {
                    NPCDumbPathFinder.walkTowards(npc, destination.getX(), destination.getY());
                } else {
                    npc.setRandomWalkDestination(null);
                }
            }
        }
        if (npc.walkingHome) {
            npc.setRandomWalkDestination(null);
            if (!npc.isDead()) {
                NPCDumbPathFinder.walkTowards(npc, npc.makeX, npc.makeY);
                if (npc.walkDirection == Direction.NONE) {
                    npc.teleport(npc.makeX, npc.makeY, npc.heightLevel);
                    if (npc.absX == npc.makeX && npc.absY == npc.makeY) {
                        npc.walkingHome = false;
                    }
                    return;
                }
                if (npc.absX == npc.makeX && npc.absY == npc.makeY) {
                    npc.walkingHome = false;
                }
            } else {
                npc.walkingHome = false;
            }
        }

        /**
         * Npc death
         */
        if (npc.isDead()) {//ahh processDeath() DOES tick every second..as long as npc.isDead = true
            processDeath();
        } else {
            npc.processMovement();
        }
    }

    public void processDeath() {
        if (npc == null || !npc.isDead()) {
            return; // Failsafe
        }
        final int npcId = npc.getNpcId();

      //  if (npc.isDead()) {
            //Player playerOwner = PlayerHandler.players[npc.spawnedBy];//this is ONLY if you SPAWN it like vorkath or something else NOT for "world" bosses like kalphite queen!!

        Player playerOwner = PlayerHandler.getPlayerByIndex(npc.spawnedBy);
        npc.getRegionProvider().removeNpcClipping(npc);
//actionTimer == 0 → nothing currently “timed” is running (no death anim timer already set)
//!applyDead → we have not started the death sequence yet (death anim hasn’t been kicked off)
//!needRespawn → we’re not already queued to respawn
//So this block is where you typically do:
//
//compute killer
//
//set applyDead = true
//
//set actionTimer = deathAnimLength
//
//call startAnimation(deathAnim)
//
//remove clipping, stop movement, etc.

            if (npc.actionTimer == 0 && !npc.applyDead && !npc.needRespawn) {
                PestControl.onPortalKilled(npc);
                PestControl.onPestKilled(npc);
                // Kalphite Queen phase 1 must never use the generic death pipeline.
                // Lethal hits are normally intercepted in KalphiteQueenNPC.appendDamage, but if
                // something else sets isDead (poison, edge cases), redirect into the scripted
                // 6242 → gfx 1055 → 965/6270 sequence instead of vanishing / block-anim racing.
//                if (npc instanceof KalphiteQueenNPC kq && npc.getNpcId() == KalphiteQueenNPC.PHASE_1) {
//                    npc.getRegionProvider().addNpcClipping(npc);
//                    npc.setDead(false);
//                    npc.applyDead = false;
//                    npc.needRespawn = false;
//                    npc.actionTimer = 0;
//                    if (npc.getHealth().getCurrentHealth() <= 0) {
//                        npc.getHealth().setCurrentHealth(1);
//                    }
//                    if (!kq.isPhaseOneTransitioning()) {
//                        kq.beginPhaseOneDeathTransition();
//                    }
//                    return;
//                }
                if (npc instanceof KalphiteQueenNPC kq && kq.isPhaseOneTransitioning()) {
                    // Don't process death during transition - KQ handles it
                    return;
                }
                //System.out.println("dying starting");



                if (npcId == Npcs.DAMIS) {
                    // Desert Treasure — Damis phase 1 transforms into phase 2.
                    npc.requestTransform(Npcs.DAMIS_2);
                    npc.maxHit = 28;
                    npc.getHealth().reset();
                    npc.setDead(false);
                    npc.applyDead = false;
                    npc.actionTimer = 0;
                    npc.startAnimation(Animation.RESET_ANIMATION);
                    npc.getRegionProvider().addNpcClipping(npc);
                    npc.forceChat("You will regret this!");
                    return; // Don't process standard death
                    //    } else {
                }




                    //   System.out.println("dying npc: "+npc.getNpcId());//yep.
                    // cfg = client cycles; getFrameLength → server ticks.
                    // Do NOT clamp long deaths to 5 — that despawns mid-anim.
                    // Inflated cfg values are filtered in AnimationLength.startup() via the original backup.
                npc.actionTimer = Math.min(8, Math.max(1, AnimationLength.getFrameLength(npc.getDeathAnimation())));//ehh 8 is ok
   // System.out.println("death length of npc: "+npc.getNpcId()+" is: "+AnimationLength.getFrameLength(npc.getDeathAnimation())+" and its deathanim: "+npc.getDeathAnimation());
                    npc.setUpdateRequired(true);
                    npc.facePlayer(0);
                    Entity killer = npc.calculateKiller();

                    if (killer != null) {
                        npc.killedBy = killer.getIndex();
                    }

                    npc.freezeTimer = 0;
                    npc.applyDead = true;


                    CycleEventHandler.getSingleton().stopEvents(npc);
                if (npcId == InfernoWaveData.JAL_AK && playerOwner != null && playerOwner.getInferno() != null) {
                    NPCSpawning.spawnNpc(playerOwner, InfernoWaveData.JAL_AKREK_KET, npc.absX, npc.absY, playerOwner.heightLevel, 1, InfernoWaveData.getMax(InfernoWaveData.JAL_AKREK_KET), true, false);
                    NPCSpawning.spawnNpc(playerOwner, InfernoWaveData.JAL_AKREK_XIL, npc.absX, npc.absY + 1, playerOwner.heightLevel, 1, InfernoWaveData.getMax(InfernoWaveData.JAL_AKREK_XIL), true, false);
                    NPCSpawning.spawnNpc(playerOwner, InfernoWaveData.JAL_AKREK_MEJ, npc.absX + 1, npc.absY + 1, playerOwner.heightLevel, 1, InfernoWaveData.getMax(InfernoWaveData.JAL_AKREK_MEJ), true, false);
                    playerOwner.getInferno().setKillsRemaining(playerOwner.getInferno().getKillsRemaining() + 3);
                }

                    if (playerOwner != null) {
                        npcHandler.tzhaarDeathHandler(playerOwner, npc);
                        npcHandler.infernoDeathHandler(playerOwner, npc);
                        if (npc.getNpcId() == Npcs.ZAMORAK_WIZARD || npc.getNpcId() == Npcs.SARADOMIN_WIZARD) {
                            playerOwner.getTrails().markCoordinateGuardDefeated(npc);
                        }
                     //   npcHandler.bloodyDeathHandler(playerOwner, npc);
                    }


                 //   if (hydraInstance == null) {//You are reading it exactly right: if (hydraInstance == null) means "If this NPC is NOT the Alchemical Hydra..."//
               //Why block the animation for Hydra?
                        //If you look at your AlchemicalHydra.java file, it has a checkTransform() method that handles its own death and transformation logic:
                        //
                        //java
                        //if (currentStage == HydraStage.ENRAGED) {
                        //    npc.startAnimation(currentStage.getDeathAnimation());
                        //    // ... transforms into a dead hydra
                        //}
                        int deathAnim = npc.getDeathAnimation();
                        npc.startAnimation(new Animation(deathAnim, 0, AnimationPriority.HIGH));
                        java.util.List<Player> soundListeners = npc.getCombatSoundListeners();
                        if (soundListeners.isEmpty()) {
                            if (killer instanceof Player) {
                                soundListeners.add((Player) killer);
                            } else if (playerOwner != null) {
                                soundListeners.add(playerOwner);
                            }
                        }
                        NpcCombatSounds.death(npc, soundListeners, deathAnim);
                //    }
                    npcHandler.killedBarrow(i);// i = npc
                    npcHandler.resetPlayersInCombat(i);


             //   }
                //this below is what happens when death animation FINISHES
//actionTimer == 0 → death animation timer finished
//
//applyDead == true → we already started death (so we’re in “finish death” stage)
//
//!needRespawn → we haven’t marked respawn yet (so we’re still doing the “post-death actions”)

            } else if (npc.actionTimer == 0 && npc.applyDead && !npc.needRespawn) {      // --- POST-DEATH ACTIONS (DROPS, REWARDS, ON-DEATH HOOK) ---
                //System.out.println("get here");
                int killerIndex = npc.killedBy;
//basically....add npcs that can be attacked by anyone here like a "world boss"
//                if (npcId == 5126) {
//                    vboss.handleRewards();
//                } else
//                    if (npcId == 8096) {
//                    dboss.handleRewards();
//                } else
//                    if (npcId == Npcs.CORPOREAL_BEAST) {
//                    CorporealBeast.handleRewards(npc);
//                } else
                    if (npcId == Npcs.ECHO_KING_BLACK_DRAGON) {
                    DonatorBossKBD.handleDeath(npc);
                } else if (npcId == 8713) {
                    Sarachnis.handleDeath(npc);
                } else {
                    NPCDeath.dropItems(npc);
                }

// This is where your custom NPC classes do their logic!
                npc.onDeath();//so if you override it in a extends NPC { file... AH so it just makes you do stuff THERE instead of putting lots of if statements here!

                if (killerIndex <= PlayerHandler.players.length - 1) {
                    Player target = PlayerHandler.players[npc.killedBy];

                    if (target != null) {
                        target.getPA().resetHealthHud();
                        if (target.slayerParty && !target.slayerPartner.isEmpty()) {
                            for (Player p : PlayerHandler.getPlayers()) {
                                if (p.getDisplayName().equalsIgnoreCase(target.slayerPartner)) {
                                    p.getSlayer().killTaskMonster(npc);
                                }
                            }
                        }
                        if (npc != null && npc.getDefinition() != null) {
                            if (npc.getDefinition().getCombatLevel() > 120) {
                                PrestigePerks.addRelicXp(target,2);
                            }
                        }


                        target.getSlayer().killTaskMonster(npc);
                        if (!GreatOlm.isOlmNpcId(npc.getNpcId())
                                && npc.getNpcId() != 8713 && npc.getNpcId() != 11278) {
                            target.getBossTimers().death(npc);
                        }
                        target.getQuesting().handleNpcKilled(npc);



//                        if (npc.getNpcId() == 8368 && !target.isIdle) {
//                            if (Misc.random(0, 10) == 1) {
//                                NPCSpawning.spawnNpc(target, 7633, npc.getX(), npc.getY(), npc.getHeight(), 1, 35, true, true);
//                            }
//                        }
                    }

                    if (target != null) {
                        // In your NPC kill handler - just call progressCombatKill with the NPC name
                        target.getTaskMaster().progressCombatKill(target, null, 1, npc.getName());
                    }
                }


//                if (npc.inXeric()) {
//                    Player killer = PlayerHandler.players[npc.killedBy];
//                    npcHandler.xericDeathHandler(killer, npc);
//                }

                npcHandler.appendBossKC(npc);
                npcHandler.handleGodwarsDeath(npc);//what handles godwars killcount increase
                npcHandler.handleDiaryKills(npc);
                npc.getRegionProvider().removeNpcClipping(npc);
                npc.absX = npc.makeX;
                npc.absY = npc.makeY;
                npc.getHealth().reset();
                npc.startAnimation(0x328);

                /**
                 * Actions on certain npc deaths
                 */
                Skotizo skotizo = playerOwner != null ? playerOwner.getSkotizo() : null;
                switch (npc.getNpcId()) {

                    case 8611:
                        npc.setNpcId(8610);
                        break;


                    case Skotizo.SKOTIZO_ID:
                        if (Boundary.isIn(npc, Boundary.ONYX_ZONE_NEW))
                            break;
                        if (skotizo != null) {
                            skotizo.end();
                        }
                        break;

                    case InfernoWaveData.TZKAL_ZUK:
                        if (playerOwner.getInferno() != null) {
                            playerOwner.getInferno().end(true);
                        }
                        break;

                    case Skotizo.AWAKENED_ALTAR_NORTH:
                    case Skotizo.AWAKENED_ALTAR_SOUTH:
                    case Skotizo.AWAKENED_ALTAR_WEST:
                    case Skotizo.AWAKENED_ALTAR_EAST:
                        if (skotizo != null) {
                            skotizo.onAltarDeath(npc.getNpcId());
                        }
                        break;
                    case Skotizo.DARK_ANKOU:
                        if (skotizo != null) {
                            skotizo.ankouSpawned = false;
                        }
                        break;

                    case 6600:
                        NPCSpawning.spawnNpc(6601, npc.absX, npc.absY, 0, 0, 0);
                        break;

                    case 6601:
                        NPCSpawning.spawnNpc(6600, npc.absX, npc.absY, 0, 0, 0);
                        npc.unregister();
                        NPC golem = NPCHandler.getNpc(6600);
                        if (golem != null) {
                            golem.actionTimer = 150;
                        }
                        break;

                    case 6768:
                        npc.unregister();
                        break;
                }



                    if (npc.getBehaviour().isRespawn() && (npc.getInstance() == null || npc.getInstance().getConfiguration().isRespawnNpcs())) {//what handles respawning AND respawning in instances
                        npc.needRespawn = true;//TODO ALTER ME BACK TO NORMAL WHEN A PLAYER FINDS OUT
                        npc.actionTimer = RespawnTime.get(npc);
                    } else {
                        npc.unregister();
                    }

            } else if (npc.actionTimer == 0) {     // --- RESPAWN STAGE ---
           //     if (npc.getNpcId() == 3129) {
//                    System.out.println("RESPAWN STAGE npc=" + npc.getNpcId()
//                            + " index=" + npc.getIndex()
//                            + " parentNpc=" + npc.parentNpc
//                            + " childrenEmpty=" + npc.getChildren().isEmpty()
//                            + " childrenSize=" + npc.getChildren().size());
              //  }


                if (npcId == 1739 || npcId == 1740 || npcId == 1741 || npcId == 1742 || npcId == 8583) {
                    return;
                }

//So for example like in BryrophytaNPC.java and Bryophytainstance.java: Bryophyta becomes a player-owned NPC (spawnedBy > 0), and in your respawn stage you have this hard stop:
                //Bryophyta is “player-owned”, and player-owned NPCs don’t respawn unless explicitly allowed.
                if (playerOwner != null && !npc.getBehaviour().isRespawnWhenPlayerOwned()) {
                    npc.unregister();
                } else {
                    if (playerOwner != null && (playerOwner.properLogout || playerOwner.isDisconnected()))
                        return;
                    if (npc.getInstance() != null && npc.getInstance().isDisposed()) {
                        logger.debug("NPC was going to respawn but instance was disposed {}", npc);
                        return;
                    }
//You asked: "what about the hydra?"
//
//Just like the Inferno, the Hydra logic is already perfectly handled. processDeath just checks: "Is this an Alchemical Hydra instance? If so, tell the instance to respawn the Hydra."
//
//java
//if (hydraInstance != null) {
//    hydraInstance.respawn();
//    npc.unregister();
//    return;
//}
//This is exactly where it should be, because it happens during the Respawn Stage (when the death animation finishes). If you tried to put this into HydraNPC.onDeath(), it might conflict with the death animation or the loot drops.


//                    if (hydraInstance != null) {
//                        hydraInstance.respawn();
//                        npc.unregister();
//                        return;
//                    }

                    // Child respawns with parent - interesting...so like you can have...lets say one npc as the "parent" and
                    //until the parent is killed the children dont respawn!
                    if (npc.getParent() != null) {
                        return;
                    }

                    // Parent won't respawn until children are dead - needRespawn = true on a child means "this child is dead and its respawn timer has expired." The parent won't come back until every child is in that state, then everyone respawns on the same tick
//Where this is used in your codebase: any NPC that calls parent.addChild(child) when spawning. Typically:
//
//God Wars bosses with their guards
//
//Boss encounters where minions die with the boss and respawn together
                    //The KalphiteQueenNPC(int npcId, Position) constructor ignores the npcIndex and definition that createSpawnInstance was called with. It also ignores the x, y, heightLevel that newNPC overwrites right after. That works for one KQ at a fixed position, but it's a bad pattern for a dragon that can have 4 JSON spawn points.
                    //
                    //For a dragon (multiple spawns at different coordinates), you MUST use the (npcIndex, npcType, definition) constructor. That's the one that lets NPCHandler.newNPC set absX, absY, makeX, makeY, heightLevel after construction:



                    if (npc.getChildren().stream().allMatch(child -> child.needRespawn)) {
                        npc.getChildren().forEach(child -> npcHandler.respawn(child.getIndex(), playerOwner));
                        npcHandler.respawn(i, playerOwner);
                    }
                }
            }
    //    }
    }

    boolean canSkipProcessCallWhenNoPlayers(NPC npc) {
        return npc.getNpcId() != Npcs.GEMSTONE_CRAB
                && canSkipHeavyProcessing(npc)
                && npc.actionTimer <= 0
                && npc.freezeTimer <= 0
                && npc.hitDelayTimer <= 0
                && npc.attackTimer <= 0
                && npc.getCurrentAttack() == null;
    }

    private boolean canSkipHeavyProcessing() {
        return canSkipHeavyProcessing(npc);
    }

    private boolean canSkipHeavyProcessing(NPC npc) {
        return npc.getInstance() == null
                && !npc.summoner
                && !npc.ThrallSummoner
                && npc.spawnedBy == 0
                && !npc.underAttack
                && npc.getPlayerAttackingIndex() <= 0
                && !npc.isDeadOrDying();
    }

    private void handleRockCrabTransform() {
        if (npc.getNpcId() != 100 && npc.getNpcId() != 101) {
            return;
        }

        boolean playerWithinTwoTiles = npc.getRegionProvider().get(npc.getX(), npc.getY()).playersInRegion.stream()
                .filter(player -> player != null && !player.isDead && !player.isInvisible())
                .filter(player -> player.heightLevel == npc.heightLevel)
                .filter(player -> player.getInstance() == npc.getInstance())
                .anyMatch(player -> player.goodDistance(npc.getX(), npc.getY(), player.getX(), player.getY(), 2));

        if (npc.getNpcId() == 101 && playerWithinTwoTiles) {
            npc.requestTransform(100);
        } else if (npc.getNpcId() == 100 && !playerWithinTwoTiles && !npc.underAttack
                && npc.getPlayerAttackingIndex() <= 0) {
            npc.requestTransform(101);
        }
    }
    private void handleSpinolypTransform() {
        if (npc.getNpcId() != Npcs.SPINOLYP && npc.getNpcId() != Npcs.SUSPICIOUS_WATER) {
            return;
        }

        boolean playerWithinTwoTiles = npc.getRegionProvider().get(npc.getX(), npc.getY()).playersInRegion.stream()
                .filter(player -> player != null && !player.isDead && !player.isInvisible())
                .filter(player -> player.heightLevel == npc.heightLevel)
                .filter(player -> player.getInstance() == npc.getInstance())
                .anyMatch(player -> player.goodDistance(npc.getX(), npc.getY(), player.getX(), player.getY(), 2));

        if (npc.getNpcId() == Npcs.SUSPICIOUS_WATER && playerWithinTwoTiles) {
            npc.requestTransform(Npcs.SPINOLYP);
        } else if (npc.getNpcId() == Npcs.SPINOLYP && !playerWithinTwoTiles && !npc.underAttack
                && npc.getPlayerAttackingIndex() <= 0) {
            npc.requestTransform(Npcs.SUSPICIOUS_WATER);
        }
    }
    private void tickIdleNpc() {
        if (npc.actionTimer > 0) {
            npc.actionTimer--;
        }
        if (npc.freezeTimer > 0) {
            npc.freezeTimer--;
        }
        if (npc.hitDelayTimer > 0) {
            npc.hitDelayTimer--;
        }
        if (npc.attackTimer > 0) {
            npc.attackTimer--;
        }
    }

    private boolean isDisqualifiedTombsPlayer(Player player) {
        return player.getInstance() instanceof TombsOfAmascutInstance
                && player.getAttributes().getBoolean(TombsOfAmascutInstance.TOMBS_OF_AMASCUT_DEAD_ATTR_KEY);
    }

}
