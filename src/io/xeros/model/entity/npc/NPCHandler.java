package io.xeros.model.entity.npc;

import com.google.common.base.Preconditions;
import io.xeros.content.SkillcapePerks;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement_diary.AchievementDiaryKills;

import io.xeros.content.bosses.Skotizo;
import io.xeros.content.bosses.nex.NexNpc;
import io.xeros.content.bosses.vorkath.Vorkath;
import io.xeros.content.bosses.godwars.GodwarsNPCs;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.bosses.hydra.AlchemicalHydra;
import io.xeros.content.bosses.scurrius.ScurriusNPC;
import io.xeros.content.bosses.wildypursuit.FragmentOfSeren;
import io.xeros.content.bosses.wildypursuit.TheUnbearable;
import io.xeros.content.bosses.zulrah.Zulrah;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.common.CommonCombatMethod;
import io.xeros.content.combat.core.HitDispatcher;
import io.xeros.content.combat.core.HitExecutor;
import io.xeros.content.combat.formula.rework.MagicCombatFormula;
import io.xeros.content.combat.formula.rework.RangeCombatFormula;
import io.xeros.content.combat.melee.MeleeExtras;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.items.BarrowsEquipment;
import io.xeros.content.minigames.barrows.Barrows;
import io.xeros.content.minigames.barrows.brothers.Brother;
import io.xeros.content.minigames.fight_cave.Wave;
import io.xeros.content.minigames.inferno.InfernoWaveData;
import io.xeros.content.minigames.pest_control.PestControl;

import io.xeros.content.minigames.xeric.XericWave;
import io.xeros.content.questing.hftd.DagannothMother;
import io.xeros.content.skills.hunter.impling.PuroPuro;
import io.xeros.model.*;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.AnimationLength;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.definitions.NpcStats;
import io.xeros.model.entity.npc.actions.LoadSpell;
import io.xeros.model.entity.npc.data.AttackAnimation;
import io.xeros.model.entity.npc.data.NpcCombatSounds;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.thrall.ThrallSystem;
import io.xeros.util.Misc;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static io.xeros.model.Npcs.ECHO_KING_BLACK_DRAGON;
import static io.xeros.model.Npcs.GIANT_MOLE;
import static io.xeros.model.entity.npc.actions.LoadSpell.EXTRA_SEND_DELAY_BY_ANIM;
import static io.xeros.model.entity.npc.actions.LoadSpell.RELEASE_PCT_BY_ANIM;


public class NPCHandler {

    private static final Logger logger = LoggerFactory.getLogger(NPCHandler.class);



    public static int maxNPCs = 65535;
    public static NPC[] npcs = new NPC[maxNPCs];
    private static int highestUsedNpcSlot;
    private static int activeNpcCount;
    public static boolean projectileClipping = true;
    /**
     * Tekton variables
     */
    public static String tektonAttack = "MELEE";
    /**
     * Glod variables
     */
    public static String glodAttack = "MELEE";
    /**
     * Queen variables
     */
    public static String queenAttack = "MAGIC";
    private final NPCProcess npcProcess = new NPCProcess(this);

    public NPCHandler() {

    }

    public void init() {
        Arrays.fill(npcs, null);
        highestUsedNpcSlot = 0;
        activeNpcCount = 0;
        startGame();
    }

    public static int findFreeSlot() {
        for (int i = 1; i < maxNPCs; i++) {
            if (npcs[i] == null) {
                return i;
            }
        }
        return -1;
    }

    public static void setNpcAtSlot(int slot, NPC npc) {
        NPC previous = npcs[slot];
        npcs[slot] = npc;

        if (previous == null && npc != null) {
            activeNpcCount++;
            if (slot > highestUsedNpcSlot) {
                highestUsedNpcSlot = slot;
            }
            return;
        }

        if (previous != null && npc == null) {
            activeNpcCount--;
            if (slot == highestUsedNpcSlot) {
                while (highestUsedNpcSlot > 0 && npcs[highestUsedNpcSlot] == null) {
                    highestUsedNpcSlot--;
                }
            }
            return;
        }

        if (npc != null && slot > highestUsedNpcSlot) {
            highestUsedNpcSlot = slot;
        }
    }

    public static void clearNpcSlot(int slot) {
        setNpcAtSlot(slot, null);
    }

    public void startGame() {
        for (int i = 0; i < PuroPuro.IMPLINGS.length; i++) {
            newNPC(PuroPuro.IMPLINGS[i][0], PuroPuro.IMPLINGS[i][1], PuroPuro.IMPLINGS[i][2], 0, 1, -1);
        }
        int random_spawn = Misc.random(2);
        int x = 0;
        int y = 0;
        switch (random_spawn) {
            case 0:
                x = 2620;
                y = 4347;
                break;
            case 1:
                x = 2607;
                y = 4321;
                break;
            case 2:
                x = 2589;
                y = 4292;
                break;
        }
        newNPC(7302, x, y, 0, 1, -1);
    }

    /**
     * Random spawns
     */
    public boolean ringOfLife(Player c) {
        boolean defenceCape = SkillcapePerks.DEFENCE.isWearing(c);
        boolean maxCape = SkillcapePerks.isWearingMaxCape(c);
        if (c.getItems().isWearingItem(2570) || defenceCape || (maxCape && c.getRingOfLifeEffect())) {
            if (c.isTeleblocked()) {
                c.sendMessage("The ring of life effect does not work as you are teleblocked.");
                return false;
            }
            if (defenceCape || maxCape) {
                c.sendMessage("Your cape activated the ring of life effect and saved you!");
            } else {
                c.getItems().deleteEquipment(Player.playerRing);
                c.sendMessage("Your ring of life saved you!");
            }
            c.getPA().spellTeleport(3087, 3499, 0, false);
            return true;
        }
        return false;
    }
    private static void applyAggressiveDefaults(NPC npc) {
        switch (npc.getNpcId()) {
            case 100:   // Rock Crab
            case 5935:  // Sand Crab
                npc.getBehaviour().setAggressive(true);
                break;
        }
    }

    public int register(NPC npc) {
        applyAggressiveDefaults(npc);

        int slot = findFreeSlot();
        if (slot != -1) {
            setNpcAtSlot(slot, npc);
            return slot;
        }
        throw new IllegalStateException("Cannot register npc: " + npc);
    }

    public void stepAway(NPC npc) {
        if (npc instanceof ScurriusNPC) {
            return;
        }
        if (npc.getNpcId() == 8340) {
            return;
        }
        if (npc.getNpcId() == Npcs.GEMSTONE_CRAB) {
            return;
        }
        if (npc.getNpcId() == 12191 || npc.getNpcId() == 655) {
            return;
        }

        int[][] points = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] k : points) {
            int dir = NPCClipping.getDirection(k[0], k[1]);
            if (NPCDumbPathFinder.canMoveTo(npc, dir)) {
                NPCDumbPathFinder.walkTowards(npc, npc.getX() + NPCClipping.DIR[dir][0], npc.getY() + NPCClipping.DIR[dir][1]);
                break;
            }
        }
    }

    public void stepAway(NPC npc, Player player) {
        if (npc instanceof NexNpc nex) {
            nex.stepAwayFrom(player);
            return;
        }
        stepAway(npc);
    }

    public void multiAttackGfx(NPC npc) {
        if (npc == null) return;
        if (npc.projectileId < 0) return;

        int r = multiAttackDistance(npc); // or keep 15 if you really want fixed gfx radius
        var localPlayers = npc.getRegionProvider().get(npc.getX(), npc.getY()).playersInRegion;

        for (Player c : localPlayers) {
            if (c == null) continue;
            if (c.isDead) continue;
            if (c.heightLevel != npc.heightLevel) continue;
            if (c.getInstance() != npc.getInstance()) continue; // IMPORTANT
            if (c.isInvisible()) continue;

            if (Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS) && !Boundary.isIn(c, Boundary.GODWARS_BOSSROOMS)) {
                continue;
            }

            // cheap bbox
            int dx = Math.abs(c.getX() - npc.getX());
            if (dx > r) continue;
            int dy = Math.abs(c.getY() - npc.getY());
            if (dy > r) continue;

            if (!c.goodDistance(c.absX, c.absY, npc.absX, npc.absY, r)) continue;

            Position projectileStart = getProjectileStartTile(npc);
            int offX = (projectileStart.getY() - c.getY()) * -1;
            int offY = (projectileStart.getX() - c.getX()) * -1;

            c.getPA().createPlayersProjectile(
                    projectileStart.getX(), projectileStart.getY(),
                    offX, offY,
                    50,
                    getProjectileSpeed(npc),
                    npc.projectileId,
                    getProjectileStartHeight(npc.getNpcId(), npc.projectileId),
                    getProjectileEndHeight(npc.getNpcId(), npc.projectileId),
                    -c.getIndex() - 1,
                    65
            );


        }
    }


    public boolean switchesAttackers(NPC npc) {
        switch (npc.getNpcId()) {
            case Npcs.AGRITH_NAAR:
            case 6618://crazy arch
            case 6619://chaos fanatic
            case 963://kalphite queen
            case 965:
            case 3129:
            case 2208:
            case 6611:
            case 6612:
            case 8164:
            case 8172:
            case 494:
            case Npcs.CORPOREAL_BEAST:
            case 5535:
            case 2551:
            case 6503:
            case 2552:
            case 2553:
            case 2559:
            case 2560:
            case 2561:
            case 2563:
            case 2564:
            case 2565:
            case 2892:
            case 2894:
            case 1046:
            case 6615:
            case 6616:
            case 7604:
            case 7605:
            case 7606:

            case 5129:
            case 1257:
            case 11246:
            case Npcs.NEX:
            case 11283:
            case 11284:
            case 11285:
            case 11286:
            case 239://king black dragon
            case ECHO_KING_BLACK_DRAGON:
            case 11293:
            case FragmentOfSeren.NPC_ID:
            case 8781:
            case 10531:
            case 10532:
                return true;
        }
        return false;
    }

    public static boolean isSpawnedBy(Player player, NPC npc) {
        if (player != null && npc != null)
            return npc.spawnedBy == player.getIndex() || npc.getPlayerAttackingIndex() == player.getIndex();
        return false;
    }

    public static boolean isFightCaveNpc(NPC npc) {
        if (npc == null) return false;
        return switch (npc.getNpcId()) {
            case Wave.TZ_KEK_SPAWN, Wave.TZ_KIH, Wave.TZ_KEK, Wave.TOK_XIL, Wave.YT_MEJKOT, Wave.KET_ZEK,
                 Wave.TZTOK_JAD -> true;
            default -> false;
        };
    }

    public static boolean isInfernoNpc(NPC npc) {
        if (npc == null) return false;
        return switch (npc.getNpcId()) {
            case InfernoWaveData.JAL_NIB, InfernoWaveData.JAL_MEJRAH, InfernoWaveData.JAL_AK,
                 InfernoWaveData.JAL_AKREK_MEJ, InfernoWaveData.JAL_AKREK_XIL, InfernoWaveData.JAL_AKREK_KET,
                 InfernoWaveData.JAL_IMKOT, InfernoWaveData.JAL_XIL, InfernoWaveData.JAL_ZEK,
                 InfernoWaveData.JALTOK_JAD, InfernoWaveData.YT_HURKOT, InfernoWaveData.TZKAL_ZUK,
                 InfernoWaveData.ANCESTRAL_GLYPH, InfernoWaveData.JAL_MEJJAK -> true;
            default -> false;
        };
    }

    public static boolean isXericNpc(NPC npc) {
        if (npc == null) return false;
        switch (npc.getNpcId()) {
            case XericWave.RUNT:
            case XericWave.BEAST:
            case XericWave.RANGER:
            case XericWave.MAGE:
            case XericWave.SHAMAN:
            case XericWave.LIZARD:
            case XericWave.VESPINE:
            case XericWave.AIR_CRAB:
            case XericWave.FIRE_CRAB:
            case XericWave.EARTH_CRAB:
            case XericWave.WATER_CRAB:
            case XericWave.ICE_FIEND:
            case XericWave.VANGUARD:
            case XericWave.VESPULA:
            case XericWave.TEKTON:
            case XericWave.MUTTADILE:
            case XericWave.VASA:
            case XericWave.ICE_DEMON:
            case XericWave.DAGPRIME:
            case XericWave.DAGREX:
            case XericWave.DAGSUP:
            case XericWave.GENERAL:
            case XericWave.KRIL:
            case XericWave.COMZIL:
            case XericWave.KREE:
            case XericWave.KBD:
            case XericWave.CE:
            case XericWave.JAD:
            case XericWave.VENNY:
                return true;
        }
        return false;
    }

    public static boolean isNex(NPC npc) {
        if (npc == null) return false;
        return npc.getNpcId() == Npcs.NEX;
    }

    public static boolean isSkotizoNpc(NPC npc) {
        if (npc == null) return false;
        return switch (npc.getNpcId()) {
            case Skotizo.SKOTIZO_ID, Skotizo.AWAKENED_ALTAR_NORTH, Skotizo.AWAKENED_ALTAR_SOUTH,
                 Skotizo.AWAKENED_ALTAR_WEST, Skotizo.AWAKENED_ALTAR_EAST, Skotizo.REANIMATED_DEMON,
                 Skotizo.DARK_ANKOU -> true;
            default -> false;
        };
    }

    /**
     * Attack animations
     *
     * @return the animation to be performed.
     */
    public static int getAttackEmote(NPC npc) {
        return AttackAnimation.handleEmote(npc);
    }

    /**
     * Attack delay
     *
     * @return the delay were setting
     */
    public int getNpcDelay(NPC npc) {
        return switch (npc.getNpcId()) {
            case Npcs.NEX -> 4;
            case 1257 -> 4;
            case InfernoWaveData.JAL_NIB -> 4;
            case InfernoWaveData.JAL_MEJRAH -> 7;
            case InfernoWaveData.JAL_AK -> 4;
            case InfernoWaveData.JAL_AKREK_KET -> 4;
            case InfernoWaveData.JAL_AKREK_MEJ -> 4;
            case InfernoWaveData.JAL_AKREK_XIL -> 4;
            case InfernoWaveData.JAL_IMKOT -> 6;
            case InfernoWaveData.JAL_XIL -> 6;
            case InfernoWaveData.JAL_ZEK -> 6;
            case InfernoWaveData.YT_HURKOT -> 6;
            case InfernoWaveData.JALTOK_JAD -> 9;
            case InfernoWaveData.JAL_MEJJAK -> 7;
            case 499 -> 4;
            case 498 -> 7;
            case 8164, 8172 -> npc.getAttackType() == CombatType.MAGE ? 1 : 3;

            case 6607 -> 5;
            case 2025, 2028, 963, 965 -> 7;
            case 3127 -> 8;

            case 2205 -> 2;
            case Brother.AHRIM -> 6;
            case Brother.DHAROK -> 7;
            case Brother.GUTHAN -> 5;
            case Brother.KARIL -> 4;
            case Brother.TORAG -> 5;
            case Brother.VERAC -> 5;
            case 3167, 2558, 2559, 2560, 2561, 2215 -> 6;
            // saradomin gw boss
            case 2562, 7597, 7547 -> 2;
            case 3162 -> 7;
            case 3258 -> 4;
            default -> 5;
        };
    }

    /**
     * Projectile start height
     *
     * @param npcType      the npc to perform the projectile
     * @param projectileId the projectile to be performed
     * @return
     */
    private int getProjectileStartHeight(int npcType, int projectileId) {
        return switch (npcType) {
            case 1377 -> 120;
            case 2044, 1443 -> 60;
            case 3162 -> 0;
            case 3127, 3163, InfernoWaveData.JALTOK_JAD, 3164, 3167, 3174 -> 110;
            default -> 43;//43 is safe if projectile was started from a human like npc
        };
    }

    /**
     * Projectile end height of all npcs NOT handled via "extends NPC way"
     *
     * @param npcType      the npc to perform the projectile
     * @param projectileId the projectile to be performed
     * @return
     */
    private int getProjectileEndHeight(int npcType, int projectileId) {
        switch (npcType) {
            //add 3258 (iowerth archer)
            case 3258:
                return 31;
            case 1605:
                return 0;
            case 3162:
                return 15;
            case Npcs.HESPORI:
                return 20;
        }
        return 31;//31 is safe if the projectile was fired from a human looking like npc
    }


    public static NPC newNPC(int npcType, int x, int y, int heightLevel, int WalkingType, int maxHit) {
        int slot = findFreeSlot();
        if (slot == -1) {
            throw new IllegalStateException();
        }
        return NPCSpawning.newNPC(slot, npcType, x, y, heightLevel, WalkingType, maxHit);
    }

    public void resetUpdateFlags() {
        for (int i = 1; i <= highestUsedNpcSlot; i++) {
            NPC npc = npcs[i];
            if (npc == null) {
                continue;
            }
            npc.clearUpdateFlags();
        }
    }

    public long getNpcCount() {
        return activeNpcCount;
    }

    /**
     * Handles processes for NPCHandler every 600ms
     */
    public void process() {
        boolean playersOnline = hasActivePlayers();
        npcProcess.setPlayersOnline(playersOnline);
        for (int i = 1; i <= highestUsedNpcSlot; i++) {
            NPC npc = npcs[i];
            if (npc == null) {
                continue;
            }
            try {
                // Don't need to process an unregistered npc
                if (npc.processDeregistration()) {
                    continue;
                }

                if (!playersOnline && npcProcess.canSkipProcessCallWhenNoPlayers(npc)) {
                    if (!npc.localPlayers.isEmpty()) {
                        npc.localPlayers.clear();
                    }
                    continue;
                }

                long npcStart = System.nanoTime();

                npc.process();

                long npcTimeMs = (System.nanoTime() - npcStart) / 1_000_000L;

                if (npcTimeMs > 25) {
                    logger.warn(
                            "Slow NPC: {}ms id={} index={} class={} position=({}, {}, {}) instance={}",
                            npcTimeMs,
                            npc.getNpcId(),
                            npc.getIndex(),
                            npc.getClass().getSimpleName(),
                            npc.getX(),
                            npc.getY(),
                            npc.getHeight(),
                            npc.getInstance()
                    );
                }

                if (!npc.localPlayers.isEmpty()) {
                    npc.localPlayers.clear();
                }

                // They might have been unregistered during the processing
                npc.processDeregistration();
            } catch (Exception e) {
                logger.error("Error occurred while processing npc {}", npc.toString());
                e.printStackTrace();
                npc.unregister();
            }
        }
        /*for (int i = 0; i < maxNPCs; i++) {
            NPC npc = npcs[i];
            if (npc != null) {
                try {
                    // Don't need to process an unregistered npc
                    if (npc.processDeregistration()) {
                        return;
                    }

                    npc.process();

                    // They might have been unregistered during the processing
                    npc.processDeregistration();
                } catch (Exception e) {
                    logger.error("Error occurred while processing npc {}", npc.toString());
                    e.printStackTrace();
                    npc.unregister();
                }
            }
        }*/
//        System.out.println("Took [" + (System.currentTimeMillis() - start) + "] MS to cycle " + (maxNPCs - 1) + " npcs");
    }

    private boolean hasActivePlayers() {
        for (Player player : PlayerHandler.players) {
            if (player != null && player.isActive && !player.isDisconnected()) {
                return true;
            }
        }
        return false;
    }

    void respawn(int i, Player owner) {
        NPC newNpc = null;
        try {
            Preconditions.checkArgument(npcs[i].needRespawn);
            int newType = getRespawnNpcId(npcs[i].getNpcId());
            int newX = npcs[i].makeX;
            int newY = npcs[i].makeY;
            int newH = npcs[i].heightLevel;
            int newWalkingType = npcs[i].walkingType;
            int newMaxHit = npcs[i].maxHit;
            int parent = npcs[i].parentNpc;
            NpcStats npcStats = npcs[i].getDefaultNpcStats();
            InstancedArea instance = npcs[i].getInstance();
            List<Integer> children = npcs[i].children;
            NPCBehaviour behaviour = npcs[i].getBehaviour();
            //Preconditions.checkState(npcs[i].getClass().equals(NPC.class), "Extended npc trying to respawn as base class: " + npcs[i]);
            //Preconditions.checkState(instance == null || !instance.isDisposed(), "Instance is disposed.");
            //Preconditions.checkState(owner == null || !owner.isDisconnected(), "Owner disconnected.");
            NPC oldInstance = npcs[i];
            npcs[i].unregisterInstant();
            if (owner != null && owner.isDisconnected() || instance != null && instance.isDisposed()) {
                return;
            }
            newNpc = NPCFactory.create(oldInstance, i, newType, newX, newY, newH, newWalkingType, newMaxHit);
            newNpc.parentNpc = parent;
            newNpc.children = children;
            if (instance != null) {
                instance.add(newNpc);
            }
            newNpc.spawnedBy = owner == null ? 0 : owner.getIndex();
            newNpc.getBehaviour().copy(behaviour);
            newNpc.setDefaultNpcStats(npcStats);
        } catch (Exception e) {
            e.printStackTrace();
            if (npcs[i] != null) {
                npcs[i].unregister();
            }
            if (newNpc != null) {
                newNpc.unregister();
            }

            logger.error("Error occurred while respawning npc {}", (npcs[i] != null ? npcs[i] : newNpc != null ? newNpc : "Both npcs were null"), e);
        }
    }

    private int getRespawnNpcId(int npcId) {
        return switch (npcId) {
            case 100 -> 101;
            default -> npcId;
        };
    }

    /**
     * Poison damage
     * If you want some random NPC to be able to have a chance to poison you just add its ID here
     * and how much you want damage to do.
     */
    public int getPoisonDamage(NPC npc) {
        return switch (npc.getNpcId()) {
            case 3129 -> 16;
            case 3021 -> 5;
            case 957 -> 4;
            case 959 -> 6;
            default -> 0;
        };
    }

//    public static Optional<AlchemicalHydra> getHydraInstance(NPC npc) {
//        if (npc.getInstance() != null && npc.getInstance() instanceof AlchemicalHydra)
//            return Optional.ofNullable((AlchemicalHydra) npc.getInstance());
//        return Optional.empty();
//    }

    /**
     * Multi attacks from a distance
     *
     * @param npc the npc whom can pefrom multiattacks from a distance
     * @return the distance that the npc can reach from
     */
    private int multiAttackDistance(NPC npc) {
        if (npc == null) {
            return 0;
        }
        if (npc.inXeric()) {
            return 50;
        }
        switch (npc.getNpcId()) {
            case 1257:
            case 11246:
                return 20;

            case 8781:
                return 10;

            case TheUnbearable.NPC_ID:
            case FragmentOfSeren.NPC_ID:
            case Hespori.NPC_ID:
                return 20;
            case Npcs.THE_ABOMINATION:
                return 20;
        }
        return 15;
    }


    private static void applyBlessingOfPrayerPerk(Player player) {
        HitExecutor.restoreBlessingOfPrayer(player, player.lastDamageTaken);
    }

    public void multiAttackDamage(NPC npc) {
        int r = multiAttackDistance(npc);

        var localPlayers = npc.getRegionProvider().get(npc.getX(), npc.getY()).playersInRegion;

        // Dedup: same player can appear twice in region list
        boolean[] hit = new boolean[PlayerHandler.players.length];

        for (Player c : localPlayers) {
            if (c == null) continue;

            int idx = c.getIndex();
            if (idx <= 0 || idx >= hit.length) continue;
            if (hit[idx]) continue;        // ✅ already processed this player
            hit[idx] = true;

            if (c.isDead) continue;
            if (c.heightLevel != npc.heightLevel) continue;
            if (c.getInstance() != npc.getInstance()) continue;
            if (c.isInvisible()) continue;

            int dx = Math.abs(c.getX() - npc.getX());
            int dy = Math.abs(c.getY() - npc.getY());
            if (dx > r || dy > r) continue;
            if (!c.goodDistance(c.absX, c.absY, npc.absX, npc.absY, r)) continue;

            int damage = Misc.random(getMaxHit(c, npc));
            Hitmark hitmark = damage > 0 ? Hitmark.HIT : Hitmark.MISS;
             //   if (PlayerHandler.players[j].goodDistance(c.absX, c.absY, npc.absX, npc.absY, multiAttackDistance(npc))) {
                    if (Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS) && !Boundary.isIn(c, Boundary.GODWARS_BOSSROOMS)) {
                        continue;
                    }
                    if (npc.getAttackType() == CombatType.SPECIAL) {
                        if (npc.getNpcId() == 5862) {
                            if (cerberusGroundCoordinates.stream().noneMatch(p -> p[0] == c.absX && p[1] == c.absY)) {
                                continue;
                            }
                        }


                        if (Boundary.isIn(npc, Boundary.CORPOREAL_BEAST_LAIR)) {
                            if (!Boundary.isIn(c, Boundary.CORPOREAL_BEAST_LAIR)) {
                                return;
                            }
                        }


//ahh that why hespori does hitmark (because its not like crazy archaeologist that does a continue; to skip the array!
                        c.lastDamageTaken = 0;
                        c.appendDamage(npc, damage, hitmark);
                        applyBlessingOfPrayerPerk(c);
                    } else if (npc.getAttackType() == CombatType.DRAGON_FIRE) {//if the npc is doing multi attack damage of dragon_fire type
                        int resistance = c.getItems().isWearingItem(1540) || c.getItems().isWearingItem(11283) || c.getItems().isWearingItem(11284) || (npc.getNpcId() == 465 && c.getItems().isWearingItem(2890)) ? 1 : 0;
                        if ((System.currentTimeMillis() - c.lastAntifirePotion) < c.antifireDelay) {
                            resistance = resistance + 1;
                        }
                        if (c.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38118)) {
                            resistance = resistance + 1;
                        }
                        if (resistance == 0) {
                            damage = Misc.random(getMaxHit(c, npc));
                            c.sendMessage("You are badly burnt by the dragon fire!");
                        } else if (resistance == 1)
                            damage = Misc.random(15);
                        else if (resistance == 2 || (resistance == 1 && c.prayerActive[16]))//
                            damage = 0;
                        if (c.getHealth().getCurrentHealth() - damage < 0)
                            damage = c.getHealth().getCurrentHealth();
                        c.gfx100(npc.endGfx);

                        c.lastDamageTaken = 0;
                        c.appendDamage(npc, damage, hitmark);
                        applyBlessingOfPrayerPerk(c);
                    } else if (npc.getAttackType() == CombatType.MAGE) {


                        if (!c.protectingMagic()) {
                            double accuracy = MagicCombatFormula.STANDARD.getAccuracy(npc, c);
                            boolean isAccurate = accuracy >= HitDispatcher.rand.nextDouble();

                            if (isAccurate) {
                                c.lastDamageTaken = 0;
                                c.appendDamage(npc, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                                applyBlessingOfPrayerPerk(c);
                            } else {
                                c.lastDamageTaken = 0;
                                c.appendDamage(npc, 0, Hitmark.MISS);
                                applyBlessingOfPrayerPerk(c);
                            }
                        } else {
                            switch (npc.getNpcId()) {
                                case 1046:
                                case 3162:


                                case 8164:
                                case 8172:
                                case TheUnbearable.NPC_ID:
                                    //Magic 60%,
                                case FragmentOfSeren.NPC_ID:
                                case Hespori.NPC_ID:
                                    damage *= 0.6;
                                    break;

                                default:
                                    damage = 0;
                                    break;
                            }
                            c.lastDamageTaken = 0;
                            c.appendDamage(npc, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                            applyBlessingOfPrayerPerk(c);
                        }
                    } else if (npc.getAttackType() == CombatType.RANGE) {
                        if (!c.protectingRange()) {
                            double accuracy = RangeCombatFormula.STANDARD.getAccuracy(npc, c);
                            boolean isAccurate = accuracy >= HitDispatcher.rand.nextDouble();

                            if (isAccurate) {
                                c.lastDamageTaken = 0;
                                c.appendDamage(npc, damage, damage > 0 ? Hitmark.HIT : Hitmark.MISS);
                                applyBlessingOfPrayerPerk(c);
                            } else {
                                c.lastDamageTaken = 0;
                                c.appendDamage(npc, 0, Hitmark.MISS);
                                applyBlessingOfPrayerPerk(c);
                            }
                            if (npc.getNpcId() == 2215) {
                                damage /= 1;
                            }
                        } else {
                            switch (npc.getNpcId()) {
                                default:
                                    damage = 0;
                                    break;
                            }
                            c.lastDamageTaken = 0;
                            c.appendDamage(npc, damage, Hitmark.MISS);
                            applyBlessingOfPrayerPerk(c);
                        }
                    }
                    if (npc.endGfx > 0) {
                        c.gfx0(npc.endGfx);
                    }
                    MeleeExtras.appendVengeanceNPC(c, damage, npc);
             //   }
           // }
        }
    }

//if an npc attacks multiple targets
    public boolean multiAttacks(NPC npc) {

        switch (npc.getNpcId()) {


            case FragmentOfSeren.NPC_ID:
                return true;

            case 1257:
            case 11246:



            case 8164:
            case 8172:

            case 7617:
                return npc.getAttackType() == CombatType.SPECIAL;

            case TheUnbearable.NPC_ID:
                return npc.getAttackType() == CombatType.MAGE;
            case Hespori.NPC_ID:
                return true;
            case 7604:
            case 7605:
            case 7606:
            case 8781:
                return npc.getAttackType() == CombatType.SPECIAL;
            case 1046:
                return npc.getAttackType() == CombatType.MAGE || npc.getAttackType() == CombatType.SPECIAL && Misc.random(3) == 0;
            case 2558:
                return true;
            case 2562:
                if (npc.getAttackType() == CombatType.MAGE) return true;
            case 2215:
                return npc.getAttackType() == CombatType.RANGE;
            case 3162:
                return npc.getAttackType() == CombatType.MAGE;
            case Npcs.THE_ABOMINATION:
                return npc.getAttackType() == CombatType.MAGE || npc.getAttackType() == CombatType.SPECIAL;

            default:
                return false;
        }
    }

    /**
     * Godwars kill
     *
     * @param npc the godwars npc whom been killed
     */
    void handleGodwarsDeath(NPC npc) {
        Player player = PlayerHandler.players[npc.killedBy];
        if (!GodwarsNPCs.NPCS.containsKey(npc.getNpcId())) {
            return;
        }
        if (player != null && player.getGodwars() != null) {
            player.getGodwars().increaseKillcount(GodwarsNPCs.NPCS.get(npc.getNpcId()));
        }
        /*
         * if (Misc.random(60 + 10 * player.getItems().getItemCount(Godwars.KEY_ID,
         * true)) == 1) { /** Key will not drop if player owns more than 3 keys already
         *
         * int key_amount =
         * player.getDiaryManager().getWildernessDiary().hasCompleted("ELITE") ? 6 : 3;
         * if (player.getItems().getItemCount(Godwars.KEY_ID, true) > key_amount) {
         * return; } Server.itemHandler.createGroundItem(player, Godwars.KEY_ID,
         * npc.getX(), npc.getY(), player.heightLevel, 1, player.getIndex()); }
         */
    }

    /**
     * Handles kills towards the achievement diaries
     *
     * @param npc The npc killed.
     */
    void handleDiaryKills(NPC npc) {
        Player player = PlayerHandler.players[npc.killedBy];
        if (player != null) {
            AchievementDiaryKills.kills(player, npc.getNpcId());
        }
    }

    /**
     * Tzhaar kill
     *
     * @param player the player who killed a tzhaar
     */
    void tzhaarDeathHandler(Player player, NPC npc) {
        if (player != null && isFightCaveNpc(npc)
                && player.fightCavesWaveType > 0 && player.getHeight() == npc.getHeight()
                && Boundary.isIn(player, Boundary.FIGHT_CAVE)) {
            player.getFightCave().onWaveNpcDeath(npc);
        }
    }

    void bloodyDeathHandler(Player player, NPC npc) {
        if (npc != null) {
            if (player != null) {
                if (player.getBloody_battle() != null &&
                        Boundary.isIn(player, new Boundary(1956, 5319, 1974, 5338))
                        && player.getHeight() == npc.getHeight()) {
                    killedBloodybattle(player, npc);
                }
            }
        }
    }


    void infernoDeathHandler(Player player, NPC npc) {
        // hold a vit plz
        if (npc != null) {
            if (player != null) {
                if (player.getInferno() != null) {
                    if (isInfernoNpc(npc)) killedInferno(player);
                }
            }
        }
    }

//    void xericDeathHandler(Player player, NPC npc) {
//        // hold a vit plz
//        if (player != null) {
//            if (player.getXeric() != null) {
//                if (isXericNpc(npc)) killedXeric(player, npc);
//            }
//        }
//    }

//    private void killedXeric(Player player, NPC npc) {
//        if (Boundary.isIn(player, Boundary.XERIC)) {
//            if (player.getXeric() != null) {
//                player.getXeric().setKillsRemaining(player.getXeric().getKillsRemaining() - 1);
//                player.getXeric().getSpawns().remove(npc);
//                if (player.getXeric().getKillsRemaining() == 0) {
//                    player.getXeric().incWaveID();
//                    player.getXeric().spawn();
//                }
//            }
//        }
//    }
    /**
     * Barrows kills
     *
     * @param i
     *            the barrow brother whom been killed
     */
    public void killedBarrow(int i) {
        NPC npc = npcs[i];
        Player player = PlayerHandler.players[npc.killedBy];
        if (player != null && player.getBarrows() != null) {
            if (npc.spawnedBy != player.getIndex() || !Boundary.isIn(player, Barrows.TUNNEL)
                    && !Boundary.isIn(player, Barrows.TOMBS)) {
                return;
            }
            Optional<Brother> brother = player.getBarrows().getBrother(npc.getNpcId());
            if (brother.isPresent()) {
                brother.get().handleDeath();
                player.getBarrows().addKillPoints(npc.getDefinition().getCombatLevel());
            } else if (Boundary.isIn(npc, Barrows.TUNNEL) && Boundary.isIn(player, Barrows.TUNNEL)) {
                player.getBarrows().recordTunnelKill(npc.getDefinition().getCombatLevel());
            }
        }
    }
    private void killedBloodybattle(Player player, NPC npc) {
        if (player.getBloody_battle() != null && player.getHeight() == npc.getHeight()) {
            player.getBloody_battle().setKillsRemaining(player.getBloody_battle().getKillsRemaining() - 1);
            player.getPA().sendString(35428, "Bloody Wave: " + (player.getBloody_wave() + 1)
                    + ", Kills Remaining : " + player.getBloody_wave_kills());
            if (player.getBloody_battle().getKillsRemaining() == 0) {
                player.setBloody_wave(player.getBloody_wave() + 1);
                player.getBloody_battle().spawn(npc);
            }
        }
    }

    private void killedInferno(Player player) {
        if (player.getInferno() != null) {
            player.getInferno().setKillsRemaining(player.getInferno().getKillsRemaining() - 1);
            if (player.getInferno().getKillsRemaining() == 0) {
                player.getInferno().setInfernoWaveId(player.getInferno().getInfernoWaveId() + 1);
                player.getInferno().spawn();
            }
        }
    }

    public void appendBossKC(NPC npc) {
        if (npc == null || npc.killedBy < 0) return;
        Player player = PlayerHandler.players[npc.killedBy];
        if (player == null) {
            return;
        }
        if (NpcDef.forId(npc.getNpcId()).getCombatLevel() >= 170) {
            Achievements.increase(player, AchievementType.SLAY_BOSSES, 1);
        }
    }

    /**
     * Resets players in combat
     */
    public static NPC getNpc(int npcType) {
        for (NPC npc : npcs) if (npc != null && npc.getNpcId() == npcType) return npc;
        return null;
    }

    public static Optional<NPC> getNpcAtIndex(int index) {
        if (index < 0 || index >= npcs.length || npcs[index] == null) {
            return Optional.empty();
        } else {
            return Optional.of(npcs[index]);
        }
    }

    public void resetPlayersInCombat(int i) {
        for (int j = 0; j < PlayerHandler.players.length; j++) {
            if (PlayerHandler.players[j] != null)
                if (PlayerHandler.players[j].underAttackByNpc == i) PlayerHandler.players[j].underAttackByNpc = 0;
        }
    }
    private static int getReleaseCyclesForAnim(int animId) {
        return switch (animId) {
            case 462 -> 53;   // bow
            // add others as you discover them:
            // case 711 -> 40; // whip-ish example
            default -> 32;    // safe fallback
        };
    }
    public static NPC getNpc(int npcType, int x, int y) {
        for (NPC npc : npcs) if (npc != null && npc.getNpcId() == npcType && npc.absX == x && npc.absY == y) return npc;
        return null;
    }

    public static NPC getNpc(int npcType, int x, int y, int height) {
        for (NPC npc : npcs) {
            if (npc != null && npc.getNpcId() == npcType && npc.absX == x && npc.absY == y && npc.heightLevel == height) {
                return npc;
            }
        }
        return null;
    }

    public static NPC getNpc(int npcType, int height) {
        for (NPC npc : npcs) {
            if (npc != null && npc.getNpcId() == npcType && npc.heightLevel == height) {
                return npc;
            }
        }
        return null;
    }

    public static NPC getNpcDist(int npcType, Position pos, int dist) {
        for (NPC npc : npcs) {
            if (npc != null && npc.getPosition().withinDistance(pos, dist)) {
                return npc;
            }
        }
        return null;
    }

    /**
     * Npc Follow Player
     */
    public int GetMove(int Place1, int Place2) {
        if ((Place1 - Place2) == 0) {
            return 0;
        } else if ((Place1 - Place2) < 0) {
            return 1;
        } else if ((Place1 - Place2) > 0) {
            return -1;
        }
        return 0;
    }

    public void followPlayer(NPC npc, int playerId) {
        if (PlayerHandler.players[playerId] == null) {
            return;
        }
        Player player = PlayerHandler.players[playerId];
        if (PlayerHandler.players[playerId].respawnTimer > 0 || npc.heightLevel != player.heightLevel) {
            npc.facePlayer(0);
            npc.randomWalk = true;
            npc.underAttack = false;
            return;
        }
        if (!npc.shouldPathfindToTarget()) {
            npc.facePlayer(playerId);
            return;
        }

        // Zebak
        if (npc.getNpcId() == Npcs.ZEBAK) return;
        // Vorkath doesn't follow player
        if (Arrays.stream(Vorkath.NPC_IDS).anyMatch(id -> npc.getNpcId() == id)) {
            return;
        }
        if (Boundary.isIn(npc, Boundary.CORPOREAL_BEAST_LAIR)) {
            if (!Boundary.isIn(player, Boundary.CORPOREAL_BEAST_LAIR)) {
                npc.setPlayerAttackingIndex(0);
                return;
            }
        }
        if (Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS)) {
            if (!Boundary.isIn(player, Boundary.GODWARS_BOSSROOMS)) {
                npc.setPlayerAttackingIndex(0);
                return;
            }
        }
        if (Boundary.isIn(npc, Boundary.ZULRAH) && (npc.getNpcId() >= 2042 && npc.getNpcId() <= 2044 || npc.getNpcId() == 6720)) {
            return;
        }
        if (npc.getNpcId() == InfernoWaveData.JAL_NIB) {
            npc.facePlayer(playerId);
            return;
        }
        if (npc.getNpcId() == FragmentOfSeren.CRYSTAL_WHIRLWIND) {
            return;
        }
        npc.facePlayer(playerId);

        if (npc.getNpcId() == 8340) {
            return;
        }
        if (npc.getNpcId() == 12191 || npc.getNpcId() == 655) {
            return;
        }
        if (npc.getNpcId() >= 1739 && npc.getNpcId() <= 1742 || npc.getNpcId() == 7413 || npc.getNpcId() >= 7288 && npc.getNpcId() <= 7294) {
            return;
        }
        int playerX = PlayerHandler.players[playerId].absX;
        int playerY = PlayerHandler.players[playerId].absY;
        npc.randomWalk = false;
        int followDistance = followDistance(npc);
        double distance = ((double) distanceRequired(npc)) + (npc.getSize() > 1 ? 0.5 : 0.0);
        followTick(npc, player, distance, followDistance, false);
        if (npc.getBehaviour().isRunnable()) {
            followTick(npc, player, distance, followDistance, true);
        }
    }

    public boolean fixUnder(NPC npc, Player player) {
        if (npc.insideOf(player.absX, player.absY)) {
            npc.randomWalk = false;
            npc.facePlayer(player.getIndex());
            NPCDumbPathFinder.generateMovement(npc);
            return true;
        }
        return false;
    }

    public void followTick(NPC npc, Player player, double distance, int followDistance, boolean run) {
        if (fixUnder(npc, player))
            return;
        Position source = run ? npc.getPosition().translate(npc.walkDirection) : npc.getPosition();
        if (npc.getDistance(source, player.absX, player.absY) <= distance) return;
        if (npc.spawnedBy > 0 || !npc.getBehaviour().isWalkHome() || (npc.absX < npc.makeX + followDistance) && (npc.absX > npc.makeX - followDistance) && (npc.absY < npc.makeY + followDistance) && (npc.absY > npc.makeY - followDistance)) {
            if (!run || npc.walkDirection != Direction.NONE) {
                NPCDumbPathFinder.follow(npc, player, run);
            }
        } else {
            npc.facePlayer(0);
            npc.randomWalk = true;
            npc.underAttack = false;
            npc.walkingHome = true;
            npc.setPlayerAttackingIndex(0);
        }
    }


    /**
     * Distanced required to attack (this is where you should add mage/ranged npcs attacking) so for example  3270 npc that shoots you will keep attacking you UNTIL you move further than 5 tiles/distance away THEN it will stop attacking and follow you UNTIL it gets within the 5 tiles THEN starts attacking you!!
     */
    public int distanceRequired(NPC npc) {
        for (ThrallSystem value : ThrallSystem.values()) {
            if (value.npcId == npc.getNpcId()) {
                return 1;
            }
        }

        if (npc.getCurrentAttack() != null) {//this is the distance required from extends NPC type shit
            return npc.getCurrentAttack().getDistanceRequiredForAttack();
        }
        if (npc.inXeric()) {
            return 5;
        }
//TODO: if npc is attacking with ranged or magic...just fucking give them a baseline return
        switch (npc.getNpcId()) {
            case 1731:
            case 1732:
            case 1718:
            case 1720:
            case 1723:
                return 25;
            case 3270://guard that shoots crossbow
            case 12760:
            case 6607:
            case 11292:
            case 11291:
            case 11290:
            case 1605:
            case 1606:
            case 1607:
            case 1608:
            case 1609:
            case 3257:
                return 5;
            case 655:
                return 20;
            case 12191:
                return 20;
            case 11276:
                return 1;
            case 11293:
                return 1;
            case 11283:
            case 11284:
            case 11285:
            case 11286:
                return 100;
            case 11246:
                return 20;

            case 1443:
                return npc.getAttackType() == CombatType.MELEE ? 3 : 14;
            case InfernoWaveData.TZKAL_ZUK:
                return 30;
            case InfernoWaveData.JALTOK_JAD:
            case InfernoWaveData.JAL_XIL:
            case InfernoWaveData.JAL_ZEK:
                return 8;
            case InfernoWaveData.JAL_IMKOT:
                return 1;
            case InfernoWaveData.JAL_AK:
                return 8;
            case InfernoWaveData.JAL_AKREK_XIL:
            case InfernoWaveData.JAL_AKREK_MEJ:
            case InfernoWaveData.JAL_MEJRAH:
                return 4;
            case TheUnbearable.NPC_ID:
                return 10;

            case Hespori.NPC_ID:
                return 18;
            case Skotizo.SKOTIZO_ID:
                return npc.getAttackType() == CombatType.MAGE ? 25 : 3;
            case 8060:
                return 30;

            /*xeric monsters*/
            case 7576:
                //crabs
            case 7577:
            case 7578:
            case 7579:
                return npc.getAttackType() == CombatType.MELEE ? 1 : 2;
            case 7586:
                //ice fiend
                return npc.getAttackType() == CombatType.MELEE ? 1 : 2;
            case 7585:
                //ice demon
                return npc.getAttackType() == CombatType.MELEE ? 1 : 2;
            case 5862:
            case 6766:
            case 6768:
            case 7144:
            case 7145:
            case 7146:
            case 9293:
                return npc.getAttackType() == CombatType.MELEE ? 1 : 7;


            case 5867:
            case 5868:
            case 5869:
            case 7617:
                return 30;
            case 7559:
            case 7560:
                return 10;
            case 7604:
                // Skeletal mystic
            case 7605:
                // Skeletal mystic
            case 7606:
                // Skeletal mystic
            case FragmentOfSeren.NPC_ID:
                return 8;


            case 5129:
                return npc.getAttackType() == CombatType.MELEE ? 3 : 7;
            case 6914:
                // Lizardman, Lizardman brute
            case 6915:
            case 6916:
            case 6917:
            case 6918:
            case 6919:
                return npc.getAttackType() == CombatType.MAGE ? 8 : 1;

            case 465:
                return npc.getAttackType() == CombatType.RANGE || npc.getAttackType() == CombatType.SPECIAL ? 6 : 2;
            case 6615:
                return 1;
                // Scorpia
            case 6619:
                // Chaos fanatic
                return 8;
            // Recipe for Disaster bosses (quest IDs 4880-4883 + hard-mode 636x/637x)
            case 4880:
            case 4881:
            case 4882:
            case 4883:
            case 6367:
            case 6368:
            case 6369:
            case 6371:
            case 6372:
            case 6373:
            case 6374:
            case 6375:
            case 6376:
            case 6377:
            case 6378:
            case 6370:
                if (npc.getAttackType() == CombatType.MAGE || npc.getAttackType() == CombatType.RANGE) return 20;
                else return 4;
            case 498:
            case 499:
                return 6;
            case 1672:
                // Ahrim
            case 1675:
                // Karil
                return 7;
            case 983:
            case 984:
            case 985:
            case 986:
            case 987:
            case 988:
                // melee = 1 tile, range = 7 tiles (adjust 7 if you want farther/shorter)
                return (npc.getAttackType() == CombatType.RANGE) ? 7 : 1;
            case 2209:
            case 2211:
            case 2212:
            case 2242:
            case 2244:
            case 3160:
            case 3161:
            case 3174:
                return 4;
            case 3162:
            case 3167:
            case 3168:
                return 9;
            case 1610:
            case 1611:
            case 1612:
                return 4;
            case 2205:
                return npc.getAttackType() == CombatType.MAGE ? 1 : 1;
            case Zulrah.SNAKELING:
                return 2;
            case 2208:
                return 8;
            case 2215:
                return npc.getAttackType() == CombatType.MELEE ? 3 : 12;
            case 7936:

            case 2217:
                return 9;
            case 2218:
                return 6;
            case 2042:
            case 2043:
            case 2044:
            case 7554:
                return 25;
            case 3163:
                return 8;
            case 3164:
            case 1049:
                return 5;
            case 6611:
            case 6612:
            case 8164:
            case 8172:
                return 25;
            case 1046:
            case 494:
            case 492:
            case 6503:
            case 5535:
                return 10;
            case 2025:
            case 2028:
                return 6;
            case 2562:
                return 2;
            case 3131:
            case 3132:
                return 10;
            case 3130:
            case 2206:
            case 2207:
            case 2267:
                return 2;

                // chaos ele
            case 3125:
            case 3121:
            case 2167:
            case 3127:
                return npc.getAttackType() == CombatType.MELEE ? 2 : 8;
            case 3129:
                return 1;
            case 2265:
                // dag kings
            case 2266:
                return 4;
            case 8781:
                return 6;


            case 264:
                return npc.getAttackType() == CombatType.DRAGON_FIRE ? 20 : 1;
            case 2552:
            case 2553:
            case 2556:
            case 2557:
            case 2558:
            case 2559:
            case 2560:
            case 2564:
            case 2565:
                return 9;
            // things around dags
            case 2892:
            case 2894:
                return 10;
            case Npcs.FAREED:
                // Melee-range only (magic still requires being in melee distance; safespottable)
                return 1;
            case Npcs.DESSOUS:
            case Npcs.DESSOUS_2:
                // Melee reach 1; protect-melee special can hit from 2 before he leaps
                return npc.getAttackType() == CombatType.RANGE ? 2 : 1;
            case Npcs.KAMIL:
                return npc.getAttackType() == CombatType.MAGE ? 8 : 1;
            default:
                return 1;
        }
    }

//add the distance it will FOLLOW you if you run away from its kinda confusing compared to gtdistancerequired but its correct
    public int followDistance(NPC npc) {

        for (ThrallSystem value : ThrallSystem.values()) {
            if (npc.getNpcId() == value.npcId) {
                return 2;
            }
        }

        if (Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS) || Boundary.isIn(npc, Boundary.CORPOREAL_BEAST_LAIR) || Boundary.isIn(npc, Boundary.CERBERUS_BOSSROOMS)) {
            return 20;
        }
        if (Boundary.isIn(npc, Boundary.XERIC) || (Boundary.isIn(npc, Boundary.DAGANNOTH_MOTHER_HFTD))) {
            return 128;
        }
        switch (npc.getNpcId()) {
            // Recipe for Disaster bosses — aggression / follow range 20
            case 4880:
            case 4881:
            case 4882:
            case 4883:
            case 6368:
            case 6373:
            case 6374:
            case 6375:
            case 6376:
            case 6377:
            case 6378:
                return 20;
            case GIANT_MOLE:
                return 90;
            case 3233:

            case 2948:
                return 50;
            case 11276:
                return 1;
            case 1257:
                return 5;
            case 11283:
            case 11284:
            case 11285:
            case 11286:
                return -1;
            case 11246:
                return 20;
            case Npcs.NEX:
                return 20;

            case 8621:
            case 8620:
            case 8619:
            case 8615:
                return 40;
            case 2045:
                return 20;
            case 6615:
                return 30;

            case 1739:
            case 1740:
            case 1741:
            case 1742:
            case 7413:
            case 7288:
            case 7290:
            case 7292:
            case 7294:
            case Npcs.HESPORI:
                return -1;//ah if you want the npc to stay STILL and not move set it to -1 here!
            case 1678:
                // Barrows tunnel NPCs
            case 1679:
            case 1680:
            case 1683:
            case 1684:
            case 1685:
            case 484:
            case 7276:
            case 135:
            case 6914:
                // Lizardman, Lizardman brute
            case 6915:
            case 6916:
            case 6917:
            case 6918:
            case 6919:
                return 4;
            case 2209:
            case 2211:
            case 2212:
            case 2233:
            case 2234:
            case 2235:
            case 2237:
            case 2241:
            case 2242:
            case 2243:
            case 2244:
            case 2245:
            case 3133:
            case 3134:
            case 3135:
            case 3137:
            case 3138:
            case 3139:
            case 3140:
            case 3141:
            case 3159:
            case 3160:
            case 3161:
            case 3166:
            case 3167:
            case 3168:
            case 7936:

            case 2205:
            case 2206:
            case 2207:
            case 2208:
            case 2215:
            case 2216:
            case 2217:
            case 2218:
            case 3129:
            case 3130:
            case 3131:
            case 3132:
            case 3162:
            case 3163:
            case 3164:
            case 3165:
                return 22;
            case 239:
            case ECHO_KING_BLACK_DRAGON:
            case 8031:
            case 8030:
                return 20;
            case 6611:
            case 6612:
            case 8164:
            case 8172:
            case 963:
            case 965:

            case 5129:
                return 20;
            case TheUnbearable.NPC_ID:
            case FragmentOfSeren.NPC_ID:
                return 10;
            case 2551:
            case 2562:
            case 2563:
                return 8;
            case 2054:

            case 5916:
                return 10;
            case 2265:
            case 2266:
            case 2267:
                return 8;
            case 8781:
            case 10531:
            case 10532:
                return 20;
            default:
                return 10;
        }
    }
//add projectile speed of like any projectiles an npc in the open world uses thats not extends NPC { type deal handled here
    public int getProjectileSpeed(NPC npc) {
        switch (npc.getNpcId()) {
            case 498:
                return 120;
            case 499:
                return 105;
            case 2265:
            case 2266:

            case 8781:
                return 75;
            case 1672:
         //   case 239:
                System.out.println("is it even used?");


            case 2025:
                return 85;
            case 6607:
                return 70;
            case 3258:
                return 60;
            case 2028:
                return 80;
            case 3162:
                return 100;
            case InfernoWaveData.JAL_AK:
                return 110;
            default:
                return 85;
        }
    }

    /**
     * You must add npcs here that are for example like zulrah who are in water and CANT reach you it will cause it to not attack
     * unless you add it here (thats why 2042, 2043, 2044 is added here!)
     *
     * @return true is the npc is using range, mage or special
     */
    public static boolean ignoresProjectile(NPC npc) {
        if (npc == null) return false;
        switch (npc.getNpcId()) {
            case 6611:
            case 8164:
            case 8172:
            case 6612:
            case 6618:
            case 6766:
            case 6768:
            case 5862:
            case 963:
            case 965:
            case 7706:
            case 7144:
            case 8060:
            case 7145:
            case 7146:



            case 7566:
            case 7563:
            case 7585:

            case 7554:
            case 8781:
            case 10531:
            case 10532:
            case Hespori.NPC_ID:
            case TheUnbearable.NPC_ID:
            case FragmentOfSeren.NPC_ID:
            case 2042:
            case 2043:
            case 2044://zulrah
            case 12214:
//            case 1731: // Pest Control defilers and torchers can fire through arena obstacles.
//            case 1732:
//            case 1718:
//            case 1720:
//            case 1723:
            //case 3127://obv jad ignores projectiles  so you can do it . - maybe?

            case Brother.AHRIM:
                return true;
        }
        return false;
    }
/* add npcs here that will not attack you like olm's left hand for example (7555) */
    public static final int[] ignoreAttack = new int[]{7706, 7413, 7553, 7555, 8921, 7700, 7691, 8059};


    /**
     * What’s happening tick-by-tick
     *
     * attackPlayer() runs, picks the player, calls LoadSpell.loadSpell() and decides it’s a multi attack.
     *
     * You animate + spawn gfx.
     *
     * Then you clear the target (setPlayerAttackingIndex(0)), and also clear the damage target index (oldIndex = -1).
     *
     * Next process cycle, the NPC has no target → AI/aggro code says “ok wander / reacquire target” → looks like “reset”.
     * @param player
     * @param npc
     */
    public void attackPlayer(Player player, NPC npc) {
        if (Objects.isNull(npc)) return;

        if (npc.getInstance() != player.getInstance()) {
            npc.resetAttack();
            return;
        }

        if (npc.getCombatMethod() != null && npc.getNpcStats().scripts.combat_ != null) {
            npc.setCombatMethod(npc.getCombatMethod());
        }

//you need this so flinching works like OSRS!!!!!!!!!!!!!!!!!!!!!!!!!
        if (npc.lastX != npc.getX() || npc.lastY != npc.getY()) {
            return;
        }
//        if(npc.getAttackType() != null)
//        System.out.println("attack: "+npc.getAttackType().name());

//        if(npc.getCombatDefinition() != null)
//            System.out.println("combat def: "+npc.getCombatDefinition().getAttackStyle());


        if (ArrayUtils.contains(ignoreAttack, npc.getNpcId())) return;

        if (npc.getNpcId() == 7555 || npc.getNpcId() == 7553 || npc.getNpcId() == InfernoWaveData.TZKAL_ZUK || npc.getNpcId() == Npcs.MAX_DUMMY) {
            return;
        }
        if (npc.getNpcId() == FragmentOfSeren.CRYSTAL_WHIRLWIND) {
            return;
        }
        if (player.getInferno() != null && player.getInferno().kill.contains(npc)) {
            return;
        }
        if (npc.getNpcId() == InfernoWaveData.JALTOK_JAD) {
            return;
        }
        if (npc.getNpcId() == InfernoWaveData.JAL_NIB) {
            return;
        }
        if (player.isInvisible()) {
            return;
        }
        if (player.getBankPin().requiresUnlock()) {
            player.getBankPin().open(2);
            return;
        }

        // Unpoked vorkath can't attack
        if (npc.getNpcId() == Vorkath.NPC_IDS[0]) {
            return;
        }
        if (npc.isDead()) return;
        if (Arrays.stream(PestControl.PORTAL_DATA).anyMatch(data -> data[0] == npc.getNpcId())) {
            return;
        }

// Replace with:
        boolean isMaledictus = npc.getNpcId() == Npcs.REVENANT_MALEDICTUS;

        if (!npc.getPosition().inMulti() && !isMaledictus && npc.underAttackBy > 0 && npc.underAttackBy != player.getIndex()) {
            npc.setPlayerAttackingIndex(0);
            npc.facePlayer(0);
            npc.underAttack = false;
            npc.randomWalk = true;
            return;
        }
        if (!npc.getPosition().inMulti() && !isMaledictus && ((player.underAttackByPlayer > 0 && player.underAttackByNpc != npc.getIndex()) || (player.underAttackByNpc > 0 && player.underAttackByNpc != npc.getIndex()))) {
            npc.setPlayerAttackingIndex(0);
            npc.facePlayer(0);
            npc.underAttack = false;
            npc.randomWalk = true;
            return;
        }
        if (npc.heightLevel != player.heightLevel) {
            npc.setPlayerAttackingIndex(0);
            npc.facePlayer(0);
            npc.underAttack = false;
            npc.randomWalk = true;
            return;
        }
        switch (npc.getNpcId()) {
            case 8062:
                return;
            case 1739:
            case 7413:
            case 1740:
            case 1741:
            case 1742:
            case 6600:
            case 7288:
            case 7290:
            case 7292:
            case 7294:
            case 6602:
                npc.setPlayerAttackingIndex(0);
                npc.facePlayer(0);
                npc.underAttack = false;
                npc.randomWalk = true;
                break;
            case Npcs.ABYSSAL_SIRE:
                boolean hasDistance = npc.getDistance(player.getX(), player.getY()) <= ((double) distanceRequired(npc)) + (npc.getSize() > 1 ? 0.5 : 0.0);
                if (!hasDistance) {
                    npc.setAttackType(CombatType.RANGE);
                }
                break;
        }
        if (Boundary.isIn(npc, Boundary.GODWARS_BOSSROOMS) ^ Boundary.isIn(player, Boundary.GODWARS_BOSSROOMS)) {
            npc.setPlayerAttackingIndex(0);
            npc.facePlayer(0);
            npc.underAttack = false;
            npc.randomWalk = true;
            return;
        }
        if (Boundary.isIn(npc, Boundary.CORPOREAL_BEAST_LAIR) ^ Boundary.isIn(player, Boundary.CORPOREAL_BEAST_LAIR)) {
            npc.setPlayerAttackingIndex(0);
            npc.facePlayer(0);
            npc.underAttack = false;
            npc.randomWalk = true;
            return;
        }
        npc.facePlayer(player.getIndex());

        LoadSpell.loadSpell(player, npc);
        boolean hasDistance = npc.getDistance(player.getX(), player.getY()) <= ((double) distanceRequired(npc)) + (npc.getSize() > 1 ? 0.5 : 0.0);

        if (npc.attackTimer == 0 && player.withinDistance(npc)) {
            if (npc.combatMethod instanceof CommonCombatMethod ccm) {
                ccm.set(npc, player);
                if (ccm.prepareAttack(npc, player)) {
                    npc.attackTimer = ccm.getAttackSpeed(npc);
                }
                return;
            }
        }


        if (hasDistance) {

            boolean ismeleeing =
                    (npc.getAttackType() != null && npc.getAttackType() == CombatType.MELEE) || (
                    npc.getCombatDefinition().getAttackStyle().equals("Crush") || npc.getCombatDefinition().getAttackStyle().equals("Slash") || npc.getCombatDefinition().getAttackStyle().equals("Stab"));


            /**
             * ok look at this logic: ALL NPCs are loaded with an attack style (e.g. crush, slash, magic, range)
             * it first checks here if it is meleeing ok like a man in lumbridge
             * then it checks if it DOESNT ignore projectile (there are some NPCs such as zulrah that do melee FROM their little island so they DO ignore projectile)
             *
             * then it checks if there is no clear "raycast" AKA there is an object such as wall or fence blocking it! and
             * so if a man in lumbridge is meleeing you then you move behind a fence it will give return; because it is:
             * meleeing = true, the man does NOT ignore projectile and then the raycast between you and the man is false therefore return!
             */
            if (ismeleeing) {// this fixes attacking through walls/fences as a melee.
                if(!ignoresProjectile(npc))//if its true the npc can hit you from anywhere through anything (like zulrah or barrows brothers range/mage guys)
                    if(!PathChecker.hasClearMovementPath(player, npc)){//
                        //   System.out.println("check here? an npc attacking with melee, and doesnt ignore fences (this is normal), and it cant find clear path between it and u - which it should.");
                        return;
                    }
            } else {
                /**
                 * otherwise an NPC is attacking with magic or range or special or w/e like a dragon
                 * a dragon does NOT ignore projectile  so if you move behind a fence the dragon should not be able to attack you thus it returns;
                 */
                if(!ignoresProjectile(npc))
                    if (!PathChecker.raycast(npc, player, true)
                            && !PathChecker.raycast(player, npc, true))
                        //here is npcs that really do use projectiles.
                        return;
            }

            /**
             * do i need this? this is dangerous because not ALL NPCs have an "attacktype" which is like..strange because later you do give a melee attack type if they do null?
             */



            if (player.respawnTimer <= 0) {


//                Optional<AlchemicalHydra> hydraInstance = getHydraInstance(npc);
//                if (hydraInstance.isPresent()) {
//                    hydraInstance.get().doAttack();
//                    return;
//                }

                npc.attackTimer = getNpcDelay(npc);//just how OFTEN it attacks




                if (!npc.forceHitDelay) {
                    npc.hitDelayTimer = getDelay(npc, ismeleeing, player);
                } else {
                    npc.forceHitDelay = false; // consume it
                }
                if (npc.getAttackType() == null) {
                    npc.setAttackType(CombatType.MELEE);
                }

                npc.oldIndex = player.getIndex();
                player.underAttackByNpc = npc.getIndex();
                player.singleCombatDelay2 = System.currentTimeMillis();
                BarrowsEquipment.registerCombatActivity(player);
                if (multiAttacks(npc)) {//
                    npc.oldIndex = player.getIndex();
                    npc.setPlayerAttackingIndex(player.getIndex());
                    npc.underAttack = true;
                    npc.randomWalk = false;

                    int anim = getAttackEmote(npc);
                    startAnimationHighPriority(anim, npc);
                    NpcCombatSounds.attack(npc, player, anim);
                    multiAttackGfx(npc);
                    return;
                }
                int anim = getAttackEmote(npc);
                startAnimationHighPriority(anim, npc);

                NpcCombatSounds.attack(npc, player, anim);

                if (npc.getAttackType() == CombatType.DRAGON_FIRE) {//all "regular npcs" that do dragon_fire combattype such as random world dragons etc remember how you did iorwerth archer?
                 //   System.out.println("aint no way kbd is here right? doing dragon_fire as REGULAR npc??");
                    player.getCombatItems().absorbDragonfireDamageforDFS();
                }

                PlayerHandler.processQueuedActions();
                if (npc.projectileId > 0) {

                    if (npc.getNpcId() == 7706) {
                        NPC glyph = getNpc(7707, player.getHeight());
                        if (glyph == null) {
                            return;
                        }
                    }
                    Position projectileStart = getProjectileStartTile(npc);
                    int offX = (projectileStart.getY() - player.getY()) * -1;
                    int offY = (projectileStart.getX() - player.getX()) * -1;
                    int cyclesToHitTotal = npc.hitDelayTimer * 30;   // impact moment from attack start

                    // attack anim already started above — reuse for projectile release timing
                    int animCycles = AnimationLength.getCycleLength(anim);
               //     System.out.println("attacktype: "+npc.getAttackType().name());
                    double pctDefault = switch (npc.getAttackType()) {
                        case RANGE -> 0.70;
                        case DRAGON_FIRE   -> 0.60;

                        default    -> 0.60;
                    };
                   double pct = RELEASE_PCT_BY_ANIM.getOrDefault(anim, pctDefault);
                 //   double pct = pctDefault;
                 //   System.out.println("pct: "+pct);
                    int releaseCycles = (int) Math.round(animCycles * pct);

// never allow release at/after impact
                    releaseCycles = Math.min(releaseCycles, cyclesToHitTotal - 1);

                    int delayTicks = releaseCycles / 30;
                    int time       = releaseCycles % 30;

// cycles remaining until damage lands (after delayTicks)
                    int remaining = cyclesToHitTotal - delayTicks * 30;
                 //   System.out.println("remaining: "+remaining);

// IMPORTANT: make the projectile arrive exactly when damage lands
 // (client arrival is effectively time + speed)
                    int speed = Math.max(1, remaining - time);

//
//// defaults by “style”
//                    double pctDefault = switch (npc.getAttackType()) {
//                        case RANGE -> 0.70;  // bows
//                        case MAGE  -> 0.60;  // many casts (you may tune)
//                        default    -> 0.40;
//                    };
//                    // anim is whatever current animation id is for the npc
//                    double pct = RELEASE_PCT_BY_ANIM.getOrDefault(anim, pctDefault);
//
//                //    System.out.println("pct: "+pct);
//// optional per-animation overrides
//                   // pct = RELEASE_PCT_BY_ANIM.getOrDefault(anim, pct);
//
//                    int releaseCycles =0;// (int)Math.round(animCycles * pct);
////guide: how to have perfect hit and damage and animation:
//// so what you do is you go to loadspell and set the projectileId and attacktype. then you go to attackanimation and
////set the animation you want to use THEN you go to animation_length.cfg and find the length of the frame
//
//
////What “53” actually means (in your client)
////
////In your client, the projectile packet fields do this:
////
////time (your “startDelay”) → how many client cycles to wait before the projectile starts
////
////speed → the cycle when the projectile stops/arrives (client uses it as stopCycle = speed + loopCycle)
////
////So flight duration = speed - time cycles.
//
//
////if you increase releaseCycles the projectile appears FURTHER
//
//                    //ok look: you look at the cast animation and find it in animation_lengths.cfg
//                    //here its 426 and its length is 83. Ah so releaseCycles tell you at which point of the animation cycle time
//                    //to do the graphic! so like 53 for arrow for 83 is like when its ~63% done with the animation!
////ah so you see for example if its 426 and you increase it past 53 it will show the arrow way after the archer releases the arrow
//                //    releaseCycles = Math.min(releaseCycles, cyclesToHitTotal - 1);
//                    releaseCycles = Math.min(releaseCycles, cyclesToHitTotal - 1);
//
//                    int delayTicks = releaseCycles / 30;            // server delay before sending projectile packet
//                    int time       = releaseCycles % 30;            // client startDelay after receiving packet
//
//// projectile must STOP at impact time
//                    //int speed = Math.max(time + 1, cyclesToHitTotal - delayTicks * 30);
//                    int remaining = cyclesToHitTotal - delayTicks * 30;   // cycles left until damage lands
//                    int speed     = Math.max(1, remaining - time);
                    int extra = EXTRA_SEND_DELAY_BY_ANIM.getOrDefault(anim, 0);
                    if (extra > 0) {
                        delayTicks += extra;
                        npc.hitDelayTimer += extra;  // keep impact with the projectile
                    }
                    player.getPA().createPlayersProjectile(
                            projectileStart.getX(), projectileStart.getY(), offX, offY,
                            50,
                            speed,
                            npc.projectileId,
                            getProjectileStartHeight(npc.getNpcId(), npc.projectileId),
                            getProjectileEndHeight(npc.getNpcId(), npc.projectileId),
                           -player.getIndex() - 1,
                            time,
                            delayTicks
                    );




// player.getPA().createPlayersProjectile(centerX, centerY, offX, offY, 50, 60,
//         npc.projectileId, 43, 31,
//         -player.getIndex() - 1, 53);
//player.getPA().createPlayersProjectile(centerX, centerY, offX, offY, 15, getProjectileSpeed(npc), npc.projectileId, getProjectileStartHeight(npc.getNpcId(), npc.projectileId), getProjectileEndHeight(npc.getNpcId(), npc.projectileId), -player.getIndex() - 1, 15, npc.getProjectileDelay());
                    if (player.teleporting) {
                        player.startAnimation(65535);
                        player.teleporting = false;
                        player.gfx0(-1);
                        player.startAnimation(-1);
                    }
                }
            } else {
                if (npc.getNpcId() == InfernoWaveData.JAL_IMKOT && npc.getDistance(player.getX(), player.getY()) > 2 && Misc.random(0, 3) == 0) {
                    CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                        int ticks;

                        @Override
                        public void execute(CycleEventContainer container) {
                            if (ticks == 0) {
                                npc.startAnimation(7600);
                            }
                            if (ticks == 2) {
                                npc.teleport(player.getX(), player.getY(), player.heightLevel);
                            }
                            if (ticks == 4) {
                                npc.startAnimation(7601);
                            }
                            ticks++;
                        }
                    }, 1);
                }
            }
        }
    }

    public int offset(NPC npc) {
        return switch (npc.getNpcId()) {
            case 2044 -> 0;

            case 6610 -> 2;
            case 2265, 2266 -> 1;
            default -> 0;
        };
    }

    private Position getProjectileStartTile(NPC npc) {
        int nX = npc.getX() + offset(npc);
        int nY = npc.getY() + offset(npc);
        return new Position(nX + npc.getSize() / 2, nY + npc.getSize() / 2, npc.getHeight());
    }

    public boolean retaliates(int npcType) {
        return npcType < 3777 || npcType > 3780;
    }

    public boolean prayerProtectionIgnored(NPC npc) {
        return switch (npc.getNpcId()) {
            case 1610, 1611, 1612, 8060, 3129 -> true;
            case 1672 -> false;
            case  6503, 8164, 8172 ->
                    npc.getAttackType() == CombatType.MAGE || npc.getAttackType() == CombatType.SPECIAL;
            case 465 -> npc.getAttackType() == CombatType.DRAGON_FIRE;
            default -> false;
        };
    }

    public void handleSpecialEffects(Player c, NPC npc, int damage) {
        if (npc.getNpcId() == 2892 || npc.getNpcId() == 2894) {
            if (damage > 0) {
                if (c != null) {
                    if (c.playerLevel[5] > 0) {
                        c.playerLevel[5]--;
                        c.getPA().refreshSkill(5);
                    }
                }
            }
        }
    }

    public static void startAnimation(int animId, NPC npc) {
        npc.startAnimation(animId);
    }

    public static void startAnimationHighPriority(int animId, NPC npc) {
        npc.startAnimation(new Animation(animId, 0, AnimationPriority.HIGH));
    }

    public boolean goodDistance(int objectX, int objectY, int playerX, int playerY, int distance) {
        return ((objectX - playerX <= distance && objectX - playerX >= -distance) && (objectY - playerY <= distance && objectY - playerY >= -distance));
    }
//add max hit for all "world spawned npcs and anything not in an extends NPC { type deal here!"

    public int getMaxHit(Player c, NPC npc) {
        if (npc == null) {
            return 0;
        }
        if (Boundary.isIn(npc, Boundary.XERIC)) {
            return XericWave.getMax(npc.getNpcId());
        }
        if (Arrays.stream(DagannothMother.DAGANNOTH_MOTHER_TRANSFORMS).anyMatch(dagId -> dagId == npc.getNpcId())) {
            if (npc.getAttackType() == CombatType.MELEE) {
                return 9;
            } else {
                return 12;
            }
        }
        if (npc.getNpcId() == FragmentOfSeren.NPC_ID || npc.getNpcId() == TheUnbearable.NPC_ID) {
            if (c.hasFollower && (c.petSummonId == 23939)) {
                if (Misc.random(1) == 1) {
                    return 0;
                }
            }
            if (c.hasFollower && (c.petSummonId == 30123)) {
                if (Misc.random(100) < 85) {
                    return 0;
                }
            }
        }
        switch (npc.getNpcId()) {
            case TheUnbearable.NPC_ID:
                return npc.getAttackType() == CombatType.MELEE ? 55 : 25;
            case 690:
                return 12;
            case 22545:
                return 22;
            case 7706:
                return 120;
            case 3021:
                // KBD Spiders
                return 7;
            case Skotizo.SKOTIZO_ID:
                return 38;
            case Skotizo.AWAKENED_ALTAR_NORTH:
            case Skotizo.AWAKENED_ALTAR_SOUTH:
            case Skotizo.AWAKENED_ALTAR_WEST:
            case Skotizo.AWAKENED_ALTAR_EAST:
                return 15;
            case Skotizo.REANIMATED_DEMON:
            case Skotizo.DARK_ANKOU:
                return 8;
            case 8060:
                int resistance = c.getItems().isWearingItem(1540) || c.getItems().isWearingItem(11283) || c.getItems().isWearingItem(11284) || (npc.getNpcId() == 465 && c.getItems().isWearingItem(2890)) ? 1 : 0;
                if ((System.currentTimeMillis() - c.lastAntifirePotion) < c.antifireDelay) {
                    resistance = resistance + 1;
                }
                if (c.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38118)) {
                    resistance = resistance + 1;
                }
                if (resistance == 4) {
                    return 5;
                }
                if (resistance == 3) {
                    return 15;
                }
                if (resistance == 2) {
                    return 30;
                }
                if (resistance == 1) {
                    return 40;
                }
                return 80;
            case 6914:
                // Lizardman, Lizardman brute
            case 6915:
            case 6916:
            case 6917:
                return 7;
            case 7617:
                return 30;
            case 6918:
            case 6919:
                return 11;

            case 10531:
            case 10532:
                return 30;
            case 8781:
                return npc.getAttackType() == CombatType.MAGE ? 25 : 55;
            case 9293:
                return 20;
            case 1443:
                return 32;
            case 2042:
            case 2043:
            case 2044:
                return 41;
            case 5862:
                return 23;
            case 499:
                return 21;
            case 498:
                return 12;
            case 5867:
            case 5868:
            case 5869:
                return 30;
            case 273:
                return npc.getAttackType() == CombatType.MELEE ? 20 : 18;
            case 239:
            case ECHO_KING_BLACK_DRAGON:
                return npc.getAttackType() == CombatType.DRAGON_FIRE ? 65 : 25;

            case 465:
                return npc.getAttackType() == CombatType.DRAGON_FIRE ? 55 : 13;

            case 2208:
            case 2207:
            case 2206:
                return 16;
            /*Hydra*/

            case 3129:
                return npc.getAttackType() == CombatType.MELEE ? 47 : npc.getAttackType() == CombatType.SPECIAL ? 49 : 30;
            case 3257://wizard
                return 4;
                case 6611:
            case 6612:
            case 8164:
            case 8172:
                return npc.getAttackType() == CombatType.MELEE ? 30 : npc.getAttackType() == CombatType.MAGE ? 34 : 46;
            case 1046:
                return npc.getAttackType() == CombatType.MAGE ? 40 : 50;
            case 7144:
            case 7145:
            case 7146:
                return 30;

            case Npcs.REVENANT_MALEDICTUS:
                //fluffie
                return 40;
            case 6503:
                return npc.getAttackType() == CombatType.SPECIAL ? 3 : npc.getAttackType() == CombatType.MAGE ? 60 : 40;

            case 6619:
                return npc.getAttackType() == CombatType.SPECIAL ? 31 : 25;
            case 2558:
                return npc.getAttackType() == CombatType.MAGE ? 38 : 68;
            case 2562:
                return 31;
            case 2215:
                return npc.getAttackType() == CombatType.MELEE ? 55 : 31;
            case 3162:
                return npc.getAttackType() == CombatType.RANGE ? 71 : npc.getAttackType() == CombatType.MAGE ? 21 : 15;
            case 963:
                return 31;
            case 965:
                return npc.getAttackType() == CombatType.MAGE || npc.getAttackType() == CombatType.RANGE ? 30 : 21;
        }
        return npc.maxHit == 0 ? 1 : npc.maxHit;
    }
    public static int getDelay(NPC attacker,boolean melee, Player entity)
    {

        int pX = attacker.getX();
        int pY = attacker.getY();
        int nX = entity.getX();
        int nY = entity.getY();

        int distance = (int) attacker.getDistance(nX, nY);
        int hitDelay = (int) (2 + Math.ceil((double) (1 + distance) / 3));

        if(distance <= 2 && melee){
            hitDelay=2;
        }

//System.out.println("hit delay: "+hitDelay);
        return hitDelay;
    }

    private final ArrayList<int[]> hydraPoisonCoordinates = new ArrayList<>(3);

    private final ArrayList<int[]> olmSpellCoordinates = new ArrayList<>(3);
    private final ArrayList<int[]> explosiveSpawnCoordinates = new ArrayList<>(3);
    private final ArrayList<int[]> cerberusGroundCoordinates = new ArrayList<>(3);
    private final ArrayList<int[]> DragonGroundCoordinates = new ArrayList<>(3);


    // Helper class for projectile configuration
    private static class ProjectileConfig {
        final int angle;      // curve (0 = straight, higher = more curved)
        final int speed;      // higher = slower
        final int startHeight; // 0-255
        final int endHeight;   // 0-255
        final int sendDelay;   // client cycles delay

        ProjectileConfig(int angle, int speed, int startHeight, int endHeight, int sendDelay) {
            this.angle = angle;
            this.speed = speed;
            this.startHeight = startHeight;
            this.endHeight = endHeight;
            this.sendDelay = sendDelay;
        }
    }

    // Per-NPC projectile configuration - takes npcId as parameter
    private ProjectileConfig getProjectileConfig(int npcId) {
        switch (npcId) {
            case 6619: // Chaos Fanatic
                // Original: angle=8, speed=getProjectileSpeed(npc), startHeight=31, endHeight=0, sendDelay=5
                return new ProjectileConfig(8, 50, 31, 0, 5);

            case Npcs.SHELLBANE_GRYPHON: // Shellbane Gryphon
                // Corrosive spit: slow, arcs high
                return new ProjectileConfig(8, 80, 50, 5, 1);

            // Add more NPCs here...

            default:
                // Default values - use 50 as default speed
                return new ProjectileConfig(8, 50, 31, 0, 5);
        }
    }


    public void groundSpell(NPC npc, Player player, int startGfx, int endGfx, String coords, int time) {
        if (player == null) {
            return;
        }
        switch (coords) {

            case "hydra":
                player.coordinates = hydraPoisonCoordinates;
                break;
            case "Dragon":
                player.coordinates = DragonGroundCoordinates;
                break;


            case "olm":
                player.coordinates = olmSpellCoordinates;
                break;
            case "spawns":
                player.coordinates = explosiveSpawnCoordinates;
                List<NPC> exploader = Arrays.asList(npcs);
                if (exploader.stream().filter(Objects::nonNull).anyMatch(n -> n.getNpcId() == 6768 && !n.isDead())) {
                    return;
                }
                break;
            case "cerberus":
                player.coordinates = cerberusGroundCoordinates;
                break;
        }
        int x = player.getX();
        int y = player.getY();
        player.coordinates.add(new int[]{x, y});
        for (int i = 0; i < 2; i++) {
            player.coordinates.add(new int[]{(x - 1) + Misc.random(3), (y - 1) + Misc.random(3)});
        }
        for (int[] point : player.coordinates) {
            int nX = npc.absX + 2;
            int nY = npc.absY + 2;
            int x1 = point[0] + 1;
            int y1 = point[1] + 2;
            int offY = (nX - x1) * -1;
            int offX = (nY - y1) * -1;
            if (startGfx > 0) {
                player.getPA().createPlayersProjectile(nX, nY, offX, offY, 40, getProjectileSpeed(npc), startGfx, 31, 0, -1, 5);
            }
            if (Objects.equals(coords, "spawns")) {
                NPCSpawning.spawnNpc(6768, point[0], point[1], 0, 0, -1);
            }
        }
        if (Objects.equals(coords, "spawns")) {
            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    kill(6768, 0);
                    container.stop();
                }
            }, 7);
        }
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                for (int[] point : player.coordinates) {
                    int x2 = point[0];
                    int y2 = point[1];
                    if (endGfx > 0) {
                        player.getPA().createPlayersStillGfx(endGfx, x2, y2, player.heightLevel, 5);
                    }
                    if (Objects.equals(coords, "cerberus")) {
                        player.getPA().createPlayersStillGfx(1247, x2, y2, player.heightLevel, 5);
                    }
                }
                player.coordinates.clear();
                container.stop();
            }
        }, time);
    }

    public ArrayList<int[]> gorillaBoulder = new ArrayList<>(1);

    public void groundAttack(NPC npc, Player player, int startGfx, int endGfx, int explosionGfx, int time) {
        if (player == null) {
            return;
        }
        player.totalMissedGorillaHits = 3;
        player.coordinates = gorillaBoulder;
        int x = player.getX();
        int y = player.getY();
        player.coordinates.add(new int[]{x, y});
        for (int[] point : player.coordinates) {
            int nX = npc.absX + 2;
            int nY = npc.absY + 2;
            int x1 = point[0] + 1;
            int y1 = point[1] + 2;
            int offY = (nX - x1) * -1;
            int offX = (nY - y1) * -1;
            if (startGfx > 0)
                player.getPA().createPlayersProjectile(nX, nY, offX, offY, 40, getProjectileSpeed(npc), startGfx, 31, 0, -1, 5); // 304
        }
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                for (int[] point : player.coordinates) {
                    int x2 = point[0];
                    int y2 = point[1];
                    if (endGfx > 0)
                        player.getPA().createPlayersStillGfx(endGfx, x2, y2, player.heightLevel, 5); // 303
                }
                container.stop();
            }
        }, 3);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                for (int[] point : player.coordinates) {
                    int x2 = point[0];
                    int y2 = point[1];
                    if (explosionGfx > 0)
                        player.getPA().createPlayersStillGfx(explosionGfx, x2, y2, player.heightLevel, 5); // 305
                }
                npc.setAttackType(CombatType.getRandom(CombatType.MELEE, CombatType.RANGE, CombatType.MAGE));
                player.coordinates.clear();
                container.stop();
            }
        }, time);
    }

    public static void kill(int minHeight, int maxHeight, int... npcType) {
        nonNullStream().filter(n -> IntStream.of(npcType).anyMatch(type -> type == n.getNpcId()) && n.getHeight() >= minHeight && n.getHeight() <= maxHeight).forEach(npc -> npc.setDead(true));
    }

    public static void despawn(int npcType, int height) {
        List<NPC> npcs = Arrays.stream(NPCHandler.npcs).filter(Objects::nonNull).filter(n -> n.getNpcId() == npcType && n.heightLevel == height).collect(Collectors.toList());
        npcs.forEach(npc -> npc.unregister());
    }

    public static void kill(int npcType, int height) {
        Arrays.stream(npcs).filter(Objects::nonNull).filter(n -> n.getNpcId() == npcType && n.heightLevel == height).forEach(npc -> npc.setDead(true));
    }


    public static Stream<NPC> nonNullStream() {
        return Arrays.stream(npcs, 1, highestUsedNpcSlot + 1).filter(Objects::nonNull);
    }

    public static int getHighestUsedNpcSlot() {
        return highestUsedNpcSlot;
    }

    /**
     * Handles transforming npcs when clicked on to attack
     *
     * @param npc
     * @return
     * @author Grant_ | www.rune-server.ee/members/grant_ | 10/18/19
     */
    public static boolean transformOnAttack(NPC npc) {
        if (npc == null) {
            return true;
        }
        switch (npc.getNpcId()) {
            case FragmentOfSeren.FRAGMENT_ID:
                npc.requestTransform(FragmentOfSeren.NPC_ID);
                npc.startAnimation(FragmentOfSeren.TOUCHED_ANIMATED);
                FragmentOfSeren.isAttackable = false;
                CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        FragmentOfSeren.isAttackable = true;
                        npc.forceChat("How dare you awaken me!");
                        npc.startAnimation(65535);
                        container.stop();
                    }
                }, 13);
                //npc.gfx100(1582);
                return true;
            case 8610:
                npc.attackTimer = 3;
                npc.requestTransform(8611);
                npc.startAnimation(8268);
                npc.gfx100(1582);
                return true;
            default:
                return false;
        }
    }


    public NPCProcess getNpcProcess() {
        return npcProcess;
    }
}
