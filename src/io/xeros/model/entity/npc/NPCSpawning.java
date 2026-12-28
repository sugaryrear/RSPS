package io.xeros.model.entity.npc;

import io.xeros.content.bosses.corporealbeast.DarkCoreNPC;
import io.xeros.content.instances.InstancedArea;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.definitions.NpcStats;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.ClientGameTimer;
import io.xeros.model.entity.thrall.ThrallSystem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

public class NPCSpawning {

    private static final Logger logger = LoggerFactory.getLogger(NPCSpawning.class);

    private static void log(NPC npc) {
        logger.debug("Spawned {}.", npc);
    }

    private static void applySpawnFacingOverrides(NPC npc) {
        if (npc != null && npc.getNpcId() == 12225) {
            npc.walkingType = NpcWalkingType.FACE_EAST.ordinal();
        }
    }

    public static NpcStats getStats(int hp, int attack, int defence) {
        return NpcStats.builder().setHitpoints(hp).setAttackLevel(attack).setRangeLevel(attack).setMagicLevel(attack).setDefenceLevel(defence).createNpcStats();
    }

    public static NPC spawnNpcOld(final Player c, int npcType, int x, int y, int heightLevel, int WalkingType, int HP, int maxHit, int attack, int defence, boolean attackPlayer, boolean headIcon) {
        return spawnNpc(c, npcType, x, y, heightLevel, WalkingType, maxHit, attackPlayer, headIcon, getStats(HP, attack, defence));
    }

    public static NPC spawnNpcOld(int npcType, int x, int y, int heightLevel, int WalkingType, int HP, int maxHit, int attack, int defence) {
        return spawnNpc(npcType, x, y, heightLevel, WalkingType, maxHit, getStats(HP, attack, defence));
    }

    public static NPC spawnNpc(final Player c, int npcType, int x, int y, int heightLevel, int WalkingType, int maxHit, boolean attackPlayer, boolean headIcon) {
        return spawnNpc(c, npcType, x, y, heightLevel, WalkingType, maxHit, attackPlayer, headIcon, null);
    }
    public static NPC spawnNpcRandomEvent(Player c, int npcType, int x, int y, int heightLevel, int WalkingType, int HP, int maxHit,
                                          int attack, int defence) {
        int slot = NPCHandler.findFreeSlot();
        if (slot == -1) {
            System.out.println("Cannot find any available slots to spawn npc into + npchandler @spawnNpc3");
            return null;
        }
        NpcDef definition = NpcDef.forId(npcType);
        NPC newNPC = new NPC(slot, npcType, definition);
        newNPC.absX = x;
        newNPC.absY = y;
        newNPC.makeX = x;
        newNPC.makeY = y;
        newNPC.heightLevel = heightLevel;
        newNPC.walkingType = 0;
        // newNPC.getHealth().setMaximum(HP);
        newNPC.getHealth().reset();
        newNPC.maxHit = maxHit;
        // newNPC.attack = attack;
        // newNPC.defence = defence;
        newNPC.spawnedBy = c.getIndex();
        newNPC.underAttack = true;
        newNPC.facePlayer(c.getIndex());
        newNPC.gfx0(86);
        //   newNPC.set
        CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (c.isDisconnected()) {
                    container.stop();
                    return;
                }
                newNPC.forceChat("Hello "+c.getDisplayName()+"!");
                container.stop();
            }
            @Override
            public void onStopped() {

            }
        }, 2);

        //  if (summonFollow) {
        newNPC.summoner = true;
        newNPC.summonedBy = c.getIndex();
        // }
        //   if (attackPlayer) {
        newNPC.underAttack = true;
        newNPC.setPlayerAttackingIndex(c.getIndex());
        // }
        applySpawnFacingOverrides(newNPC);
        NPCHandler.setNpcAtSlot(slot, newNPC);
        return newNPC;
    }
    /**
     * Summon npc, barrows, etc
     */
    public static NPC spawnNpc(final Player c, int npcType, int x, int y, int heightLevel, int WalkingType, int maxHit, boolean attackPlayer, boolean headIcon, NpcStats npcStats) {
        int slot = NPCHandler.findFreeSlot();
        if (slot == -1) {
            System.err.println("Cannot find any available slots to spawn npc into + npchandler @spawnNpc");
            return null;
        }
        NpcDef definition = NpcDef.forId(npcType);
        NPC newNPC;
        if (npcStats == null) {
            newNPC = NPCFactory.createSpawnInstance(slot, npcType, definition);
        } else {
            newNPC = new NPC(slot, npcType, definition, npcStats);
        }
        newNPC.absX = x;
        newNPC.absY = y;
        newNPC.makeX = x;
        newNPC.makeY = y;
        newNPC.getSize();
        newNPC.heightLevel = heightLevel;

        newNPC.walkingType = WalkingType;
        newNPC.maxHit = maxHit;
        newNPC.spawnedBy = c.getIndex();
        if (c.getInstance() != null) {
            c.getInstance().add(newNPC);
        }
        newNPC.getRegionProvider().addNpcClipping(newNPC);
        if (headIcon)
            c.getPA().drawHeadicon(1, slot);
        if (attackPlayer) {
            newNPC.underAttack = true;
            newNPC.setPlayerAttackingIndex(c.getIndex());
            c.underAttackByPlayer = slot;
            c.underAttackByNpc = slot;
        }
        NPCHandler.setNpcAtSlot(slot, newNPC);
        if (newNPC.getNpcId() == 1605) {
            newNPC.forceChat("You must prove yourself... now!");
            newNPC.gfx100(86);
        }
        if (newNPC.getNpcId() == 1606) {
            newNPC.forceChat("This is only the beginning, you can\'t beat me!");
            newNPC.gfx100(86);
        }
        if (newNPC.getNpcId() == 1607) {
            newNPC.forceChat("Foolish mortal, I am unstoppable.");
        }
        if (newNPC.getNpcId() == 1608) {
            newNPC.forceChat("Now you feel it... The dark energy.");
        }
        if (newNPC.getNpcId() == 1609) {
            newNPC.forceChat("Aaaaaaaarrgghhhh! The power!");
        }
        if (NpcStats.forId(newNPC.getNpcId()).scripts != null && NpcStats.forId(newNPC.getNpcId()).scripts.combat_ != null) {
            newNPC.setCombatMethod(newNPC.getNpcStats().scripts.combat_);
        }
        applySpawnFacingOverrides(newNPC);
        log(newNPC);
        return newNPC;
    }

    public static NPC spawnNpc(int npcType, int x, int y, int heightLevel, int WalkingType, int maxHit) {
        return spawnNpc(npcType, x, y, heightLevel, WalkingType, maxHit, null);
    }

    public static NPC spawnNpc(int npcType, int x, int y, int heightLevel, int WalkingType, int maxHit, NpcStats npcStats) {
        int slot = NPCHandler.findFreeSlot();
        if (slot == -1) {
            System.out.println("Cannot find any available slots to spawn npc into + npchandler @spawnNpc - line 2287");
            return null;
        }
        NpcDef definition = NpcDef.forId(npcType);
        NPC newNPC;
        if (npcStats == null) {
            newNPC = npcType == DarkCoreNPC.NPC_ID
                    ? new DarkCoreNPC(slot, npcType, definition)
                    : new NPC(slot, npcType, definition);
        } else {
            newNPC = new NPC(slot, npcType, definition, npcStats);
        }
        newNPC.absX = x;
        newNPC.absY = y;
        newNPC.makeX = x;
        newNPC.makeY = y;
        newNPC.heightLevel = heightLevel;
        newNPC.getRegionProvider().addNpcClipping(newNPC);
        newNPC.walkingType = WalkingType;
        newNPC.maxHit = maxHit;
        applySpawnFacingOverrides(newNPC);
        NPCHandler.setNpcAtSlot(slot, newNPC);
        if (NpcStats.forId(newNPC.getNpcId()).scripts != null && NpcStats.forId(newNPC.getNpcId()).scripts.combat_ != null) {
            newNPC.setCombatMethod(newNPC.getNpcStats().scripts.combat_);
        }
        log(newNPC);
        return newNPC;
    }

    public static NPC spawn(int npcType, int x, int y, int heightLevel, int WalkingType, int maxHit, boolean attackPlayer) {
        return spawn(npcType, x, y, heightLevel, WalkingType, maxHit, attackPlayer, null);
    }

    public static void spawn(NPC npc) {
        int slot = NPCHandler.findFreeSlot();
        if (slot == -1) {
            System.out.println("Cannot find any available slots to spawn npc into + npchandler @spawnNpc - line 2287");
            return;
        }

        NpcDef definition = NpcDef.forId(npc.getNpcId());
        NPCHandler.setNpcAtSlot(slot, npc);
        if (NpcStats.forId(npc.getNpcId()).scripts != null && NpcStats.forId(npc.getNpcId()).scripts.combat_ != null) {
            npc.setCombatMethod(npc.getNpcStats().scripts.combat_);
        }
        applySpawnFacingOverrides(npc);
        log(npc);
    }

    public static NPC spawn(int npcType, int x, int y, int heightLevel, int WalkingType, int maxHit, boolean attackPlayer, NpcStats npcStats) {
        int slot = NPCHandler.findFreeSlot();
        if (slot == -1) {
            System.out.println("Cannot find any available slots to spawn npc into + npchandler @spawnNpc - line 2287");
            return null;
        }
        NpcDef definition = NpcDef.forId(npcType);
        NPC newNPC;
        if (npcStats != null) {
            newNPC = new NPC(slot, npcType, definition, npcStats);
        } else {
            newNPC = new NPC(slot, npcType, definition);
        }
        newNPC.absX = x;
        newNPC.absY = y;
        newNPC.makeX = x;
        newNPC.makeY = y;
        newNPC.heightLevel = heightLevel;
        newNPC.getRegionProvider().addNpcClipping(newNPC);
        newNPC.walkingType = WalkingType;
        newNPC.maxHit = maxHit;
        applySpawnFacingOverrides(newNPC);
        NPCHandler.setNpcAtSlot(slot, newNPC);
        if (NpcStats.forId(newNPC.getNpcId()).scripts != null && NpcStats.forId(newNPC.getNpcId()).scripts.combat_ != null) {
            newNPC.setCombatMethod(newNPC.getNpcStats().scripts.combat_);
        }
        log(newNPC);
        return newNPC;
    }

    public static void spawnPet(Player player, int npcId, int x, int y, int z, int maxHit, boolean attackPlayer, boolean headIcon, boolean summonFollow) {
        int slot = NPCHandler.findFreeSlot();
        if (slot == -1) {
            System.out.println("Cannot find any available slots to spawn npc into + npchandler @spawnNpc3");
            return;
        }
        NpcDef definition = NpcDef.forId(npcId);
        NPC newNPC = new NPC(slot, npcId, definition);
        newNPC.absX = x;
        newNPC.absY = y;
        newNPC.makeX = x;
        newNPC.makeY = y;
        newNPC.revokeWalkingPrivilege = false;
        newNPC.heightLevel = z;
        newNPC.walkingType = 0;
        newNPC.maxHit = maxHit;
        newNPC.spawnedBy = player.getIndex();
        newNPC.underAttack = true;
        newNPC.isPet = true;
        newNPC.facePlayer(player.getIndex());
        if (headIcon)
            player.getPA().drawHeadicon(1, slot);
        if (summonFollow) {
            newNPC.summoner = true;
            newNPC.summonedBy = player.getIndex();
            player.hasFollower = true;
        }
        if (attackPlayer) {
            newNPC.underAttack = true;
            newNPC.setPlayerAttackingIndex(player.getIndex());
        }
        NPCHandler.setNpcAtSlot(slot, newNPC);
        log(newNPC);
    }

    public static NPC spawnThrall(Player player, int npcId, int x, int y, int z, int maxHit, boolean attackPlayer, boolean headIcon, boolean summonFollow) {
        int slot = NPCHandler.findFreeSlot();
        if (slot == -1) {
            System.out.println("Cannot find any available slots to spawn npc into + npchandler @spawnNpc4");
            return null;
        }
        NpcDef definition = NpcDef.forId(npcId);
        NPC newNPC = new NPC(slot, npcId, definition);
        newNPC.absX = x;
        newNPC.absY = y;
        newNPC.makeX = x;
        newNPC.makeY = y;
        newNPC.revokeWalkingPrivilege = false;
        newNPC.heightLevel = z;
        newNPC.walkingType = 0;
        newNPC.walkingHome = false;
        newNPC.maxHit = maxHit;
        newNPC.spawnedBy = player.getIndex();
        if (player.getInstance() != null) {
            player.getInstance().add(newNPC);
        }
        newNPC.underAttack = false;
        newNPC.isThrall = true;
        newNPC.facePlayer(player.getIndex());
        if (headIcon)
            player.getPA().drawHeadicon(1, slot);
        if (summonFollow) {
            newNPC.ThrallSummoner = true;
            newNPC.summonedBy = player.getIndex();
            player.hasThrall = true;
        }
        if (attackPlayer) {
            newNPC.underAttack = true;
            newNPC.setPlayerAttackingIndex(player.getIndex());
        }

        // FIX: If player is already in combat, make thrall target the same NPC
        if (player.npcAttackingIndex > 0 && player.npcAttackingIndex < NPCHandler.npcs.length) {
            NPC playerTarget = NPCHandler.npcs[player.npcAttackingIndex];
            if (playerTarget != null && !playerTarget.isDead()) {
                newNPC.underAttack = true;
                newNPC.setNpcAttackingIndex(playerTarget.getIndex());
                newNPC.setPlayerAttackingIndex(0);
                newNPC.randomWalk = false;
            }
        } else if (player.underAttackByNpc > 0 && player.underAttackByNpc < NPCHandler.npcs.length) {
            NPC playerTarget = NPCHandler.npcs[player.underAttackByNpc];
            if (playerTarget != null && !playerTarget.isDead()) {
                newNPC.underAttack = true;
                newNPC.setNpcAttackingIndex(playerTarget.getIndex());
                newNPC.setPlayerAttackingIndex(0);
                newNPC.randomWalk = false;
            }
        }

        NPCHandler.setNpcAtSlot(slot, newNPC);
        log(newNPC);
        ThrallSystem.handleThrallAutoAttack(newNPC);
        int durationTicks = Math.max(1, player.playerLevel[Player.playerMagic]);
        player.getPA().sendGameTimer(ClientGameTimer.RESURRECT_THRALL, TimeUnit.MILLISECONDS, durationTicks * 600);
        CycleEventHandler.getSingleton().addEvent(newNPC, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                Player owner = PlayerHandler.players[newNPC.summonedBy];
                if (owner != null && owner.hasThrall && owner.ThrallSummonId == newNPC.getNpcId()) {
                    owner.hasThrall = false;
                    owner.hasThrallSpawned = false;
                    owner.ThrallSummonId = 0;
                }
                newNPC.unregister();
                container.stop();
            }
        }, durationTicks);

        return newNPC;
    }

    /**
     * Spawn a new npc on the world
     *  @param npcType
     *            the npcType were spawning
     * @param x
     *            the x coordinate were spawning on
     * @param y
     *            the y coordinate were spawning on
     * @param heightLevel
     *            the heightLevel were spawning on
     * @param WalkingType
     *            the WalkingType were setting
     * @param maxHit
     *            the maxHit were setting
     */
    public static NPC newNPC(int npcIndex, int npcType, int x, int y, int heightLevel, int WalkingType, int maxHit) {
        NpcDef definition = NpcDef.forId(npcType);
        NPC newNPC = NPCFactory.createSpawnInstance(npcIndex, npcType, definition);
        newNPC.absX = x;
        newNPC.absY = y;
        newNPC.makeX = x;
        newNPC.makeY = y;
        newNPC.heightLevel = heightLevel;
        newNPC.getRegionProvider().addNpcClipping(newNPC);
        newNPC.walkingType = WalkingType;
        newNPC.maxHit = maxHit;
        newNPC.resetDamageTaken();
        applySpawnFacingOverrides(newNPC);
        NPCHandler.setNpcAtSlot(npcIndex, newNPC);
        log(newNPC);
        return newNPC;
    }

    public static void finishNpcConstruction(NPC npc, int WalkingType, int maxHit) {
        npc.walkingType = WalkingType;
        npc.maxHit = maxHit;
        npc.resetDamageTaken();
        applySpawnFacingOverrides(npc);
    }

    public static NPC spawnNpc(InstancedArea instance, int npcType, int x, int y, int heightLevel, int WalkingType, int maxHit) {
        return spawnNpc(instance, npcType, x, y, heightLevel, WalkingType, maxHit, null);
    }

    public static NPC spawnNpc(InstancedArea instance, int npcType, int x, int y, int heightLevel,
                               int WalkingType, int maxHit, NpcStats npcStats) {
        int slot = NPCHandler.findFreeSlot();
        if (slot == -1) {
            System.out.println("Cannot find any available slots to spawn npc into + npchandler @spawnNpc - line 2287");
            return null;
        }
        NpcDef definition = NpcDef.forId(npcType);
        NPC newNPC = npcStats == null ? new NPC(slot, npcType, definition)
                : new NPC(slot, npcType, definition, npcStats);
        newNPC.absX = x;
        newNPC.absY = y;
        newNPC.makeX = x;
        newNPC.makeY = y;
        newNPC.heightLevel = heightLevel;
        newNPC.walkingType = WalkingType;
        newNPC.maxHit = maxHit;
        applySpawnFacingOverrides(newNPC);
        if (instance != null) {
            instance.add(newNPC);
        }
        newNPC.getRegionProvider().addNpcClipping(newNPC);
        NPCHandler.setNpcAtSlot(slot, newNPC);
        if (NpcStats.forId(newNPC.getNpcId()).scripts != null && NpcStats.forId(newNPC.getNpcId()).scripts.combat_ != null) {
            newNPC.setCombatMethod(newNPC.getNpcStats().scripts.combat_);
        }
        log(newNPC);
        return newNPC;
    }
}
