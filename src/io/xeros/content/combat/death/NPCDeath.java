package io.xeros.content.combat.death;

import io.xeros.content.bosses.hespori.HesporiInstance;
import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.bosses.scurrius.Scurrius;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement_diary.impl.FremennikDiaryEntry;
import io.xeros.content.achievement_diary.impl.MorytaniaDiaryEntry;
import io.xeros.content.bosses.doomofmokhaiotl.DoomofMokhaiotlInstance;
import io.xeros.content.bosses.doomofmokhaiotl.DoomofMokhaiotlNPC;
import io.xeros.content.bosses.vorkath.VorkathNPC;
import io.xeros.content.bosses.abyssalsire.AbyssalSireNPC;
import io.xeros.content.bosses.vorkath.Vorkath;
import io.xeros.content.bosses.DonorBoss3;
import io.xeros.content.bosses.leviathan.Leviathan;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.bosses.nightmare.NightmareConstants;
import io.xeros.content.bosses.nex.NexNpc;
import io.xeros.content.bosses.wildypursuit.FragmentOfSeren;
import io.xeros.content.bosses.wildypursuit.TheUnbearable;
import io.xeros.content.bosspoints.BossPoints;
import io.xeros.content.event.eventcalendar.EventChallenge;
import io.xeros.content.events.monsterhunt.MonsterHunt;
import io.xeros.content.minigames.warriors_guild.AnimatedArmour;
import io.xeros.content.minigames.gauntlet.GauntletInstance;
import io.xeros.content.minigames.gauntlet.HunllefNPC;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.definitions.NpcStats;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.npc.data.RespawnTime;
import io.xeros.model.entity.npc.drops.DropManager;
import io.xeros.model.entity.player.*;
import io.xeros.model.items.GameItem;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Location3D;
import io.xeros.util.Misc;

import java.util.Optional;
import java.util.stream.IntStream;

import static io.xeros.Configuration.REVS;

public class NPCDeath {

    private static final int INACTIVE_GATE_OBJECT_ID = 8967;

    private static void removeInactiveNpcGate(NPC npc) {
        int objectX;
        int objectY;

        switch (npc.getNpcId()) {
            case 2250:
                objectX = 2545;
                objectY = 10141;
                break;
            case 2253:
                objectX = 2543;
                objectY = 10143;
                break;
            case 2256:
                objectX = 2545;
                objectY = 10145;
                break;
            default:
                return;
        }

        Optional<WorldObject> worldObject = npc.getRegionProvider()
                .get(objectX, objectY)
                .getWorldObject(INACTIVE_GATE_OBJECT_ID, objectX, objectY, npc.heightLevel);

        if (worldObject.isEmpty()) {
            return;
        }

        int respawnTicks = RespawnTime.get(npc);
        int ticksRemaining = respawnTicks > 0 ? respawnTicks : -1;

        WorldObject object = worldObject.get();
        Server.getGlobalObjects().add(new GlobalObject(
                -1,
                object.x,
                object.y,
                object.height,
                object.face,
                object.type,
                ticksRemaining,
                object.id
        ));
    }

    public static void dropItems(NPC npc) {
        if (npc == null || HesporiInstance.handlesPrivateNpc(npc)) return;

        Player c = PlayerHandler.players[npc.killedBy];

        if (c == null) return;

        int dropNpcId = npc instanceof AbyssalSireNPC ? Npcs.ABYSSAL_SIRE
                : npc instanceof NexNpc ? Npcs.NEX : npc.getNpcId();
        dropItemsFor(npc, c, dropNpcId);
    }

    public static void dropItemsFor(NPC npc, Player player, int npcId) {
        dropItemsFor(npc, player, npcId, null);
    }

    public static void dropItemsFor(NPC npc, Player player, int npcId, Position fixedDropTile) {
        if (npc == null) return;

        removeInactiveNpcGate(npc);
//
        if (player.getTargeted() != null && npc.equals(player.getTargeted())) {
            player.setTargeted(null);
            player.getPA().sendEntityTarget(0, npc);
        }

//        player.getAchievements().kill(npc);//checks if there is an achievement here


        if (npcId == 2266 || npcId == 2267 || npcId == 2265) {
            player.getDiaryManager().getFremennikDiary().progress(FremennikDiaryEntry.KILL_DAGANNOTH_KINGS);
        }
        if (npcId == 411) {
            player.getDiaryManager().getFremennikDiary().progress(FremennikDiaryEntry.KILL_KURASK);
        }

        if (npcId == 1047) {
            player.getDiaryManager().getMorytaniaDiary().progress(MorytaniaDiaryEntry.KILL_CAVE_HORROR);
        }

        if (npcId == 1673) { //barrows npcs
            Achievements.increase(player, AchievementType.DH_KILLS, 1);
        }
        if (npcId == Scurrius.PUBLIC_NPC_ID || npcId == Scurrius.SOLO_NPC_ID) {
            Achievements.increase(player, AchievementType.SCURRIUS_KILLS, 1);
        }
//        if (npcId == 5744 || npcId == 5762) {
//            player.setShayPoints(player.getShayPoints() + 1);
//            player.sendMessage("@red@You gain 1 point for killing the Penance! You now have " + player.getShayPoints()
//                    + " Assault Points.");
//        }
//TODO: put these into the respective extends NPC { file of each npc
        if (npc.getNpcId() == 3162 || npc.getNpcId() == 3129 || npc.getNpcId() == 2205 || npc.getNpcId() == 2215) {
            player.getEventCalendar().progress(EventChallenge.KILL_X_GODWARS_BOSSES_OF_ANY_TYPE);
        }
        if (npc.getNpcId() == 9293) {
            player.getEventCalendar().progress(EventChallenge.KILL_BASILISK_KNIGHTS_X_TIMES);
        }

        if (npc.getNpcId() == 2042 || npc.getNpcId() == 2043 || npc.getNpcId() == 2044) {
            player.getEventCalendar().progress(EventChallenge.KILL_ZULRAH_X_TIMES);
        }
        if (npc.getNpcId() == Npcs.CRYSTALLINE_HUNLLEF || npc instanceof HunllefNPC) {
            player.getEventCalendar().progress(EventChallenge.KILL_HUNLLEF_X_TIMES);
        }
        if (IntStream.of(DropManager.wildybossesforgiveaway).anyMatch(id -> id == npc.getNpcId()) && player.getPosition().inWild()) {
            player.getEventCalendar().progress(EventChallenge.KILL_X_WILDY_BOSSES);
        }
        if (npcId >= 7931 && npcId <= 7940) {
            player.getEventCalendar().progress(EventChallenge.KILL_X_REVS_IN_WILDY);
        }

        if (npcId == Npcs.DUSK_9) {
            Achievements.increase(player, AchievementType.GROTESQUES, 1);
        }


//        if (npcId == 2266 || npcId == 2267 || npcId == 2265) {
//            if ((player.getSlayer().getTask().isPresent() && player.getSlayer().getTask().get().getPrimaryName().equals("dagannoth"))) {
//                player.getPA().addSkillXPMultiplied(165, Skill.SLAYER.getId(), true);
//            }
//        }

        if (npcId == 1673 || npcId == 1674 || npcId == 1677 || npcId == 1676 || npcId == 1675
                || npcId == 1672) {//barrows
            Achievements.increase(player, AchievementType.BARROWS_KILLS, 1);
            player.getEventCalendar().progress(EventChallenge.KILL_X_BARROWS_BROTHERS);

        }
        if (npcId == 7144 || npcId == 7145 || npcId == 7146) {
            player.getEventCalendar().progress(EventChallenge.KILL_X_DEMONIC_GORILLAS, 1);
        }

        if (npcId == 1739 || npcId == 1740 || npcId == 1741 || npcId == 1742) {
            player.getEventCalendar().progress(EventChallenge.GAIN_X_PEST_CONTROL_POINTS, 7);
            player.pcPoints += 7;
        }

        if (npcId == 8781 && npc.getHealth().getCurrentHealth() <= 0) {
            player.setDonorBossKC(player.getDonorBossKC() + 1);
//            player.getPA().movePlayer(1944,5359,0);
        }
        if (npcId == 10531 && npc.getHealth().getCurrentHealth() <= 0) {
            player.setDonorBossKCx(player.getDonorBossKCx() + 1);
//            player.getPA().movePlayer(1944,5359,0);
        }
        if (npcId == 10532 && npc.getHealth().getCurrentHealth() <= 0) {
            DonorBoss3.recordKill(player);
//            player.getPA().movePlayer(1944,5359,0);
        }

        int dropX = fixedDropTile == null ? npc.absX : fixedDropTile.getX();
        int dropY = fixedDropTile == null ? npc.absY : fixedDropTile.getY();
        int dropHeight = fixedDropTile == null ? npc.heightLevel : fixedDropTile.getHeight();

        if (fixedDropTile == null && !PathFinder.getPathFinder().accessable(player, dropX, dropY)) {
            for (Position border : npc.getBorder()) {
                if (PathFinder.getPathFinder().accessable(player, dropX, dropY)) {
                    dropX = border.getX();
                    dropY = border.getY();
                    break;
                }
            }
        }
//this is where dropping loot outside of the NPCs x,y is handled. like for vorkath you need the
        //loot to be dropped somewhere where player can reach for example.
        if (npcId == 492 || npcId == 494 || npcId == NightmareConstants.NIGHTMARE_ACTIVE_ID) {
            dropX = player.absX;
            dropY = player.absY;
        }
        if (Vorkath.isVorkathNpc(npcId)) {
            dropX = Vorkath.lootCoordinates[0];
            dropY = Vorkath.lootCoordinates[1];
        }
        if (npcId == Leviathan.NPC_ID) {
            dropX = Leviathan.LOOT_COORDINATES[0];
            dropY = Leviathan.LOOT_COORDINATES[1];
        }
        if (npcId == 2042 || npcId == 2043 || npcId == 2044
                || npcId == 6720) {
            dropX = 2268;
            dropY = 3069;
            player.getItems().addItem(12938, 1);
            Achievements.increase(player, AchievementType.SLAY_ZULRAH, 1);
            player.getZulrahEvent().stop();
        }
        if (npcId == Npcs.KRAKEN) {
            dropX = 2280;
            dropY = 10031;
        }

        /**
         * Warriors guild
         */
        player.getWarriorsGuild().dropDefender(npc.absX, npc.absY);
        player.getWarriorsGuildBasement().dropDefender(npc.absX, npc.absY);

        if (AnimatedArmour.isAnimatedArmourNpc(npcId)) {
            if (npc.getX() == 2851 && npc.getY() == 3536) {
                dropX = 2851;
                dropY = 3537;
                AnimatedArmour.dropTokens(player, npcId, npc.absX, npc.absY + 1);
            } else if (npc.getX() == 2857 && npc.getY() == 3536) {
                dropX = 2857;
                dropY = 3537;
                AnimatedArmour.dropTokens(player, npcId, npc.absX, npc.absY + 1);
            } else {
                AnimatedArmour.dropTokens(player, npcId, npc.absX, npc.absY);
            }
        }
//TODO: should put these into the appropriate NPCs ondeath method
if (npc.getNpcId() == 6615) {
            Achievements.increase(player, AchievementType.SLAY_SCORPIA, 1);
        } else if (npc.getNpcId() == 6619) {
            Achievements.increase(player, AchievementType.SLAY_CHAOSFANATIC, 1);
        } else if (npc.getNpcId() == 6618) {
            Achievements.increase(player, AchievementType.SLAY_ARCHAEOLOGIST, 1);
//        } else if (npc.getNpcId() == 8164) {
//            Achievements.increase(player, AchievementType.SLAY_SHADOWARAPHAEL, 1);
//        } else if (npc.getNpcId() == 8172) {
//            Achievements.increase(player, AchievementType.SLAY_ARAPHAEL, 1);
        }

        Location3D location = new Location3D(dropX, dropY, dropHeight);
        if (player.getSlayer().hasActiveTaskNpc(npc) && Misc.trueRand(50) == 0) {
            Server.itemHandler.createGroundItem(player, Items.STOLEN_JEWELRY_BOX, location.getX(), location.getY(), location.getZ(), 1, player.getIndex());
        }

        int amountOfDrops = 1;
        if (isDoubleDrops()) {
            amountOfDrops++;
        }

        int bossPoints = BossPoints.getPointsOnDeath(npc);
        BossPoints.addPoints(player, bossPoints, false);

        if (npcId != VorkathNPC.ZOMBIFIED_SPAWN_ID && NpcDef.forId(npcId).getCombatLevel() >= 1) {
            player.getNpcDeathTracker().add(NpcDef.forId(npcId).getName(), NpcDef.forId(npcId).getCombatLevel(), bossPoints);
        }
        if (IntStream.of(REVS).anyMatch(id -> id == npcId) && Server.canMaledictusSpawn && System.currentTimeMillis() >= Server.maledictusCooldownEnd) {
            if (Misc.random(39) == 0) { // 1/40 chance
                spawnMaledictus();
            }
        }
        if (npc instanceof HunllefNPC hunllef) {
            if (npc.getInstance() instanceof GauntletInstance gauntletInstance) {
                gauntletInstance.handleHunllefDeath(hunllef, player);
            }
            return;
        }

        if (npc instanceof DoomofMokhaiotlNPC
                && npc.getInstance() instanceof DoomofMokhaiotlInstance doomInstance) {
            doomInstance.storeBurrowLoot(
                    player,
                    Server.getDropManager().rollDropsForClaim(player, npc, amountOfDrops, npcId)
            );
            Server.getDropManager().handle(player, npc, location, amountOfDrops, npcId);
        } else {
            Server.getDropManager().create(player, npc, location, amountOfDrops, npcId);
        }
    }
    private static void spawnMaledictus() {
        Server.canMaledictusSpawn = false;
        Server.maledictusSpawnTime = System.currentTimeMillis();

        int rng = Misc.random(11);
        int x = 0, y = 0;
        String locationMsg = "";

        switch (rng) {
            case 0: x = 3176; y = 10193; locationMsg = "near the cyclops/demon's"; break;
            case 1: x = 3170; y = 10156; locationMsg = "near the Pyrefiends to the west"; break;
            case 2: x = 3207; y = 10165; locationMsg = "near the Dark Beasts"; break;
            case 3: x = 3216; y = 10195; locationMsg = "near the imp's to the north"; break;
            case 4: x = 3240; y = 10203; locationMsg = "near the dragons"; break;
            case 5: x = 3243; y = 10174; locationMsg = "near the hellhounds"; break;
            case 6: x = 3225; y = 10133; locationMsg = "near the middle orks"; break;
            case 7: x = 3225; y = 10070; locationMsg = "near the goblins"; break;
            case 8: x = 3214; y = 10095; locationMsg = "near the south orks"; break;
            case 9: x = 3187; y = 10119; locationMsg = "near the demon's & orks"; break;
            case 10: x = 3165; y = 10115; locationMsg = "near the demons"; break;
            case 11: x = 3199; y = 10071; locationMsg = "near the imps to the south"; break;
        }

        Server.maledictusNpc = NPCSpawning.spawn(11246, x, y, 0, 1, 40, false, NpcStats.forId(11246));
        if (Server.maledictusNpc != null) {
            Server.maledictusNpc.getBehaviour().setRespawn(false);
        }

        for (Player player : PlayerHandler.getPlayers()) {
            if (player != null && !player.isDead && player.getHeight() == 0) {
                player.sendMessage("@red@[Revenant Maledictus]@blu@ has appeared " + locationMsg + "!");
            }
        }
    }
    public static void announce(Player player, GameItem item, int npcId) {
        if (player == null || item == null) return;

        if (player.NexUnlocked && item.getId() == 26362 || player.NexUnlocked && item.getId() == 26364 || player.NexUnlocked && item.getId() == 26360 || player.NexUnlocked && item.getId() == 26358) {
            Achievements.increase(player, AchievementType.UNIQUE_DROPS, 1);
            return;
        }

        if (!Boundary.isIn(player, Boundary.STAFF_ZONE) && player.announce) {
            announceKc(player, item, player.getNpcDeathTracker().getKc(NpcDef.forId(npcId).getName()));
        }

        Achievements.increase(player, AchievementType.UNIQUE_DROPS, 1);

        player.kcCounter++;

//        if (player.kcCounter >= 200) {
//            Pass.addExperience(player, 5);
//            player.kcCounter = 0;
//        }
    }

    public static void announceKc(Player player, GameItem item, int kc) {
        if (player == null || item == null) return;
//        if (player.getDisplayName().equalsIgnoreCase("Otto")) {
//            return;
//        }

        if (item.getRarity() == null) return;

        if (item.getRarity().rarity > 100) {
            PlayerHandler.executeGlobalMessage("@pur@" + player.getDisplayNameFormatted() + " received a drop: " + ItemDef.forId(item.getId()).getName() + " x " + item.getAmount() + " at <col=E9362B>" + kc + "</col>@pur@ kills.");
        }
    }

    public static boolean isDoubleDrops() {
        return (Configuration.DOUBLE_DROPS_TIMER > 0 || Configuration.DOUBLE_DROPS);
    }
}
