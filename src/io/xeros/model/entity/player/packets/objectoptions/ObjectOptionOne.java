package io.xeros.model.entity.player.packets.objectoptions;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.Obelisks;
import io.xeros.content.SkillcapePerks;
import io.xeros.content.WeaponGames.WGMedPack;
import io.xeros.content.WeaponGames.WGPowerup;
import io.xeros.content.achievement.AchievementTier;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement_diary.impl.*;
import io.xeros.content.bosses.araxxor.AraxxorInstance;
import io.xeros.content.bosses.araxxor.AraxxorRecords;

import io.xeros.content.bosses.vorkath.Vorkath;
import io.xeros.content.bosses.gemstonecrab.GemstoneCrabNPC;
import io.xeros.content.bosses.godwars.God;
import io.xeros.content.bosses.hespori.Hespori;

import io.xeros.content.bosses.kalphitequeen.KalphiteLair;
import io.xeros.content.bosses.kingblackdragon.KingBlackDragonLair;
import io.xeros.content.bosses.mimic.MimicInstance;
import io.xeros.content.bosses.nex.NexLostItems;
import io.xeros.content.bosses.nex.NexForge;
import io.xeros.content.bosses.nex.NexRecords;
import io.xeros.content.bosses.solheredit.SolHereditInstance;
import io.xeros.content.bosses.wintertodt.Wintertodt;
import io.xeros.content.bosses.wintertodt.WintertodtActions;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.magic.data.Fairyrings;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.dialogue.impl.*;
import io.xeros.content.donor.DonoSlayerInstances;
import io.xeros.content.donor.DonorVault;
import io.xeros.content.fusion.FusionTypes;
import io.xeros.content.item.lootable.impl.*;
import io.xeros.content.items.AncientRingCrafting;
import io.xeros.content.items.crystalequipment.SingingBowl;
import io.xeros.content.minigames.barrows.TunnelDoors;
import io.xeros.content.minigames.masteringmixology.MasteringMixology;
import io.xeros.content.minigames.pest_control.PestControl;
import io.xeros.content.minigames.pest_control.PestControlObjectHandler;
import io.xeros.content.minigames.pk_arena.Highpkarena;

import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutRecords;
import io.xeros.content.minigames.arbograve.ChambersOfXericRecords;


import io.xeros.content.minigames.warriors_guild.AnimatedArmour;
import io.xeros.content.skills.FlaxPicking;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.farming.FarmingGuild;
import io.xeros.content.skills.prayer.Ectofuntus;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.skills.agility.BrimhavenAgilityArena;
import io.xeros.content.skills.agility.PyramidPlunder;
import io.xeros.content.skills.agility.impl.ApeAtollAgilityCourse;
import io.xeros.content.skills.agility.impl.rooftop.RooftopArdougne;
import io.xeros.content.skills.agility.impl.rooftop.RooftopSeers;
import io.xeros.content.skills.agility.impl.rooftop.RooftopVarrock;
import io.xeros.content.skills.agility.impl.WildernessAgilityDispenser;
import io.xeros.content.skills.crafting.BraceletMaking;
import io.xeros.content.skills.crafting.JewelryMaking;
import io.xeros.content.skills.hunter.Hunter;
import io.xeros.content.skills.runecrafting.Runecrafting;
import io.xeros.content.skills.runecrafting.abyss.AbyssalHandler;
import io.xeros.content.skills.slayer.LarrensKey;
import io.xeros.content.skills.slayer.karuulmslayerdungeon.KaruulmSlayerDungeon;
import io.xeros.content.skills.smithing.CannonballSmelting;
import io.xeros.content.skills.thieving.Thieving.Stall;
import io.xeros.content.skills.woodcutting.Tree;
import io.xeros.content.skills.woodcutting.Woodcutting;
import io.xeros.content.teleportv2.inter.TeleportInterface;
import io.xeros.content.tournaments.ViewingOrb;
import io.xeros.content.wilderness.SpiderWeb;
import io.xeros.content.wildwarning.WildWarning;
import io.xeros.model.Animation;
import io.xeros.model.Items;
import io.xeros.model.collisionmap.ObjectDef;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.collisionmap.area.SmokeDungeonHandler;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.player.*;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.entity.player.mode.group.GroupIronmanBank;
import io.xeros.model.entity.player.mode.group.GroupIronmanGroup;
import io.xeros.model.entity.player.mode.group.GroupIronmanRepository;
import io.xeros.model.entity.player.packets.objectoptions.impl.DarkAltar;
import io.xeros.model.entity.player.packets.objectoptions.impl.Overseer;

import io.xeros.model.entity.player.packets.objectoptions.impl.TrainCart;
import io.xeros.model.items.*;
import io.xeros.model.multiplayersession.MultiplayerSessionType;
import io.xeros.model.multiplayersession.duel.DuelSession;
import io.xeros.model.multiplayersession.duel.DuelSessionRules.Rule;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.content.donor.DonatorZone;
import io.xeros.objects.Doors;
import io.xeros.objects.IronGates;
import io.xeros.objects.DoubleDoors;
import io.xeros.objects.PairedGates;
import io.xeros.objects.WoodenGates;
import io.xeros.util.Location3D;
import io.xeros.util.Misc;
import io.xeros.util.discord.Discord;
import io.xeros.util.task.TaskManager;

import java.awt.*;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static io.xeros.Configuration.HOME_X;
import static io.xeros.Configuration.HOME_Y;
import static io.xeros.content.skills.agility.AgilityHandler.CRAWL_EMOTE;
import static io.xeros.model.Items.MITH_GRAPPLE;

/*
 * @author Matt
 * Handles all first options for objects.
 */

public class ObjectOptionOne {

    static int[] barType = {2363, 2361, 2359, 2353, 2351, 2349};
    private static final int WEIGHTED_DOOR_WEIGHT_ITEM = Items.PET_ROCK;
    private static final String WEIGHTED_DOOR_MESSAGE = "You need something heavy on the other tile to open the door.";
//this is bad: ur trying 50+ things in ONE CLICK
    //if (tree != null) { ... }
//if (BlastFurnace.handle...) { return; }
//if (KalphiteLair...) { return; }
//if (KingBlackDragonLair...) { return; }
//if (AbyssalHandler...) { return; }

    private static void handleWeightedDoor(Player player, int objectType, int objectX, int objectY, int doorX, int southY, int northY,
                                           boolean useAgilityRightSide, int northernRestoreObjectId) {
        if (player.getX() >= doorX) {
            handleWeightedDoorRightSide(player, objectX, objectY, doorX, southY, useAgilityRightSide);
            return;
        }

        if (player.getY() == southY) {
            if (hasWeightOnTile(player, northY)) {
                openWeightedDoor(player, doorX, southY, northY, 2350, 5, 15, objectType, 1, 10, true);
            } else {
                player.sendMessage(WEIGHTED_DOOR_MESSAGE);
            }
            return;
        }

        if (player.getY() == northY) {
            if (hasWeightOnTile(player, southY)) {
                openWeightedDoor(player, doorX, southY, northY, 2349, 3, 10, northernRestoreObjectId, 1, 0, false);
            } else {
                player.sendMessage(WEIGHTED_DOOR_MESSAGE);
            }
        }
    }

    private static void handleWeightedDoorRightSide(Player player, int objectX, int objectY, int doorX, int southY, boolean useAgilityRightSide) {
        if (useAgilityRightSide) {
            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (player.getAgilityHandler().hotSpot(player, objectX, objectY)) {
                        player.getAgilityHandler().move(player, objectX - 1, objectY, 0x333, -1);
                        container.stop();
                        return;
                    }

                    player.getAgilityHandler().move(player, objectX, objectY, 0x333, -1);
                }

                @Override
                public void onStopped() {
                }
            }, 2);
            return;
        }

        player.getPA().sendPlayerObjectAnimation(doorX, southY, 2349, 10, 1);
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                player.setForceMovement(objectX - 2, objectY, 0, 200, "WEST", 819);
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 2);
    }

    private static boolean hasWeightOnTile(Player player, int tileY) {
        return Server.itemHandler.getGroundItem(player, WEIGHTED_DOOR_WEIGHT_ITEM, 2490, tileY, player.heightLevel) != null
                || PlayerHandler.getOptionalPlayerByCoords(2490, tileY).isPresent();
    }

    private static void openWeightedDoor(Player player, int doorX, int southY, int northY, int animationId, int removeDelay,
                                         int restoreDelay, int restoreObjectId, int restoreType, int restoreFace, boolean delayedClipRemoval) {
        player.getPA().sendPlayerObjectAnimation(doorX, southY, animationId, 10, 1);

        if (!delayedClipRemoval) {
            removeWeightedDoorClip(player, doorX, southY, northY);
        }

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (delayedClipRemoval) {
                    removeWeightedDoorClip(player, doorX, southY, northY);
                    Server.getGlobalObjects().add(new GlobalObject(-1, doorX, southY, 0, 1, 10, 0));
                } else {
                    Server.getGlobalObjects().add(new GlobalObject(-1, doorX, southY, 0, 0, 0, 0));
                }

                scheduleWeightedDoorRestore(player, restoreObjectId, doorX, southY, restoreType, restoreFace, restoreDelay);
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, removeDelay);
    }

    private static void removeWeightedDoorClip(Player player, int doorX, int southY, int northY) {
        for (int y = southY; y <= northY; y++) {
            player.getRegionProvider().removeClip(RegionProvider.NPC_TILE_FLAG, doorX, y, 0);
        }
    }
//        for(int x = 3164 ;x<= 3170;x++)
//                for(int y = 4322; y <= 4329; y++)
//                ClipUtils.removeClipping(x,y,heightLevel,10,10, true, false);


    private static void scheduleWeightedDoorRestore(Player player, int objectType, int doorX, int southY, int objectConfig, int face, int delay) {
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                Server.getGlobalObjects().add(new GlobalObject(objectType, doorX, southY, 0, objectConfig, face, 0));
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, delay);
    }

    private static void openDoorAndStep(Player player, int objectId, int objectX, int objectY, int height, int openFace, int closedFace, int stepY) {
        Optional<WorldObject> worldObject = player.getRegionProvider().get(objectX, objectY)
                .getWorldObject(objectId, objectX, objectY, height);
        int type = worldObject.map(WorldObject::getType).orElse(0);

        player.getRegionProvider().get(objectX, objectY).removeObject(objectId, objectX, objectY, height, type, closedFace);
        player.getPA().object(objectId, objectX, objectY, openFace, type);
        player.getRegionProvider().get(objectX, objectY).clip(objectId, objectX, objectY, height, type, openFace);

        player.getPA().walkTo(0, stepY);

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                player.getRegionProvider().get(objectX, objectY).removeObject(objectId, objectX, objectY, height, type, openFace);
                player.getPA().object(objectId, objectX, objectY, closedFace, type);
                player.getRegionProvider().get(objectX, objectY).clip(objectId, objectX, objectY, height, type, closedFace);
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    public static void handleOption(final Player c, int objectType, int obX, int obY) {
//handle-if-possible → return only when handled.
//		System.out.println(objectType + " / " + c.getDisplayName());
        if (Server.getMultiplayerSessionListener().inAnySession(c)) {
            return;
        }

        if (c.teleTimer > 0) {
            return;
        }





        if (c.getRights().isOrInherits(Right.STAFF_MANAGER) && c.debugMessage)
            c.sendMessage("Clicked Object Option 1:  " + objectType + "");

    //    ObjectDef objectDef = ObjectDef.get(objectType);
/*		ObjectAction action = null;
		ObjectAction[] actions = objectDef.defaultActions;*/

/*		if(actions != null)
			action = actions[0];
		if(action != null) {
			action.handle(c, object);
			return;
		}*/

        c.getPA().resetVariables();
        c.clickObjectType = 0;
        c.facePosition(obX, obY);
        c.boneOnAltar = false;
		if (PestControlObjectHandler.handle(c, objectType, obX, obY, 1)) {
			return;
		}
        //i mean why does option matter? everything in this file is obviously option 1 lol
        if (MasteringMixology.handle(c, objectType, obX, obY, 1)) {
            return;
        }

        if (io.xeros.content.skills.construction.HousePortal.handleObjectClick(c, objectType, 1)) {
            return;
        }

        Tree tree = Tree.forObject(objectType);


        if (tree != null) {
            Woodcutting.getInstance().chop(c, objectType, obX, obY);
            return;
        }
        GlobalObject object = new GlobalObject(objectType, obX, obY, c.heightLevel);
        object.setInstance(c.getInstance());
        if (WildernessAgilityDispenser.handleObject(c, objectType, 1)) {
            return;
        }
        if (ObjectOptionHandlerRegistry.handle(c, 1, object)) {
            return;
        }
        if (BrimhavenAgilityArena.handleObject(c, objectType, obX, obY)) {
            return;
        }
        if (KaruulmSlayerDungeon.objectOptionOne(c, objectType, obX, obY)) {
            return;
        }
//        if (Boundary.isIn(c, Boundary.AFK_ZONE) && Afk.handleAFKObjectCheck(c, object)) {
//            Afk.Start(c, new Location3D(obX, obY, c.heightLevel), objectType);
//            return;
//        }

//        if (objectType == 41214) {
//            c.start(new DialogueBuilder(c).option("Would you like to buy seeds? (25k MadPoint per seed)",
//                    new DialogueOption("Yes", p -> {
//                        p.getPA().closeAllWindows();
//                        p.getPA().sendEnterAmount("How many seeds would you like to buy? (25k per seed)", (pl, i) -> {
//                            if (pl.foundryPoints < (25000L * i)) {
//                                pl.getPA().closeAllWindows();
//                                pl.sendErrorMessage("You don't have enough point's for that many seeds!");
//                                return;
//                            }
//                            pl.getPA().closeAllWindows();
//
//                            pl.foundryPoints -= (25000L * i);
//                            pl.getItems().addItemUnderAnyCircumstance(299, i);
//                            pl.sendErrorMessage("You have purchased " + i + " mithril seeds for " + (25000 * i) + "!");
//                        });
//                    }), new DialogueOption("Nope", p -> p.getPA().closeAllWindows())));
//            return;
//        }

        if (c.getBlastFurnace().handleObjects(c, objectType)) {
            return;
        }
        if (c.getBlastFurnace().getBarDispenser().handleObject(c, objectType)) {
            return;
        }
        if (FarmingGuild.objectOptionOne(c, objectType)) {
            return;
        }
if(KalphiteLair.objectOptionOne(c,objectType)){
    return;
}
        if(c.getTomeOfWater().objectOptionOne(objectType)){
            return;
        }
        if(Fairyrings.objectOptionOne(c,objectType)){
            return;
        }

if(KingBlackDragonLair.objectOptionOne(c,objectType)){
    return;
}
        if (AbyssalHandler.handleAbyssalTeleport(c, objectType)) {
            return;
        }

        if (PyramidPlunder.handleObjects(c, objectType)) {
            return;
        }

        if (object.getObjectId() == 11663) {
            c.rangingGuild.shootArrow(object);
            return;
        }


        if (object.getObjectId() == 11726) {           //this is the door north of resource area
            int pX = c.getX();
                int pY = c.getY();
                int yOffset = pY > obY ? -1 : 1;
                if (obX == 3190 && obY == 3957) {
                    c.moveTo(c.getPosition().translate(0, yOffset));
                }
            }
        if (c.getWarriorsGuild().handleObjectOption1(c,objectType, obX, obY)) {
            return;
        }
        if (NexForge.handleObject(c, objectType, 1)) {
            return;
        }
        if (objectType == NexLostItems.RECLAIM_OBJECT_ID) {
            if (c.getNexLostItems().isEmpty()) {
                c.sendMessage("You do not have any Nex items waiting to be reclaimed.");
            } else {
                c.getDH().sendOption2("Purchase items back (" + NexLostItems.PRICE + " gp)?", "What items do I have?");
                c.dialogueAction = NexLostItems.DIALOGUE_ACTION;
            }
            return;
        }
        if (WoodenGates.isGate(objectType) && WoodenGates.handle(c, objectType, obX, obY, c.heightLevel)) {
            return;
        }
        if (PairedGates.getSingleton().handleClick(c, objectType, obX, obY, c.heightLevel, 1)) {
            return;
        }
        if (DonatorZone.getSingleton().handleClick(c, objectType, obX, obY, c.heightLevel, 1)) {
            return;
        }
        if (IronGates.getSingleton().handleClick(c, objectType, obX, obY, c.heightLevel, 1)) {
            return;
        }
        if (Doors.getSingleton().handleDoor(object.getObjectId(), obX, obY, c.getHeight())) {
            return;
        }

        if (DoubleDoors.getSingleton().handleDoor(object.getObjectId(), obX, obY, object.getHeight())) {
            return;
        }

        if (object.getObjectId() == 10721) {


            if (c.absY >=object.getY()) {
                PathFinder.getPathFinder().findRoute(c, 3363, 3298, false, 1, 1, true);
              // c.facePosition(3363, 3299);
            } else {
                PathFinder.getPathFinder().findRoute(c, 3363, 3300, false, 1, 1, true);
               // c.facePosition(3363, 3295);
            }
            return;
        }

        if (object.getObjectId() == 4157) {
			/*if (c.getX() >= 2852) {
				c.moveTo(new Position(2850, c.getY(), c.getHeight()));
			} else {
				c.moveTo(new Position(2851, c.getY(), c.getHeight()));
			}*/
            if (c.getX() >= 2852) {
                c.moveTo(new Position(2850, c.getY(), c.getHeight()));
            } else if (c.getX() >= 2850) {
                c.moveTo(new Position(2851, c.getY(), c.getHeight()));
            } else if (c.getX() >= 2847) {
                c.moveTo(new Position(2846, c.getY(), c.getHeight()));
            }
        }



        if (WGPowerup.Claim(c, object)) {
            return;
        }

        if (WGMedPack.Claim(c, object)) {
            return;
        }

        if (object.getObjectId() == 39549) {
            c.getPA().sendScreenFade("", -1, 4);
            c.moveTo(new Position(3094,3466, 0));
            return;
        }

        if (object.getObjectId() == 38426) {
            c.getPA().sendScreenFade("", -1, 4);
            c.moveTo(new Position(3171, 5726, 0));
            return;
        }
        if (object.getObjectId() == 29322) {
            if (c.getY() < obY) {
                if (c.playerLevel[Skill.FIREMAKING.getId()] < 50) {
                    c.sendMessage("You require 50 firemaking to enter!");
                    return;
                }
                c.getPA().movePlayer(1630, 3971);
            } else {
                Wintertodt.removeGameItems(c);
                c.getPA().movePlayer(1630, 3962);
            }
            return;
        }
        if (WintertodtActions.handleObjects(object, c, 1))
            return;

        if (OutlastLeaderboard.handleInteraction(c, objectType, 1))
            return;

        if (TombsOfAmascutRecords.handleInteraction(c, objectType, 1))
            return;

        if (ChambersOfXericRecords.handleInteraction(c, objectType, 1))
            return;

        if (AraxxorRecords.handleInteraction(c, objectType, 1))
            return;

        if (NexRecords.handleInteraction(c, objectType, 1))
            return;

        if (ApeAtollAgilityCourse.handleObject(c, objectType)) {
            return;
        }
        if (c.getGnomeAgility().gnomeCourse(c, objectType)) {
            return;
        }
        if (c.getWildernessAgility().wildernessCourse(c, objectType, obX, obY)) {
            return;
        }

        if (c.getBarbarianAgility().barbarianCourse(c, objectType)) {
            return;
        }
        if (c.getAgilityShortcuts().agilityShortcuts(c, objectType)) {
            return;
        }

        if (RooftopSeers.execute(c, objectType)) {
            return;
        }
        if (c.getRooftopFalador().execute(c, objectType)) {
            return;
        }
        if (RooftopVarrock.execute(c, objectType)) {
            return;
        }
        if (RooftopArdougne.execute(c, objectType)) {
            return;
        }
        if (c.getRoofTopDraynor().execute(c, objectType)) {
            return;
        }
        if (c.getRooftopAlkharid().execute(c, objectType)) {
            return;
        }


        if (c.getRooftopPollnivneach().execute(c, objectType)) {
            return;
        }
        if (c.getRooftopRellekka().execute(c, objectType)) {
            return;
        }
        if (c.getLighthouse().execute(c, objectType)) {
            return;
        }
        ObjectDef def = ObjectDef.getObjectDef(objectType);

//        if (new OnyxZone().handledClickObject(c, def)) return;
//        if (def != null) {
//            System.out.println("name of object: "+def.name);
//            //  return;
//        }
        if ((def != null ? def.name : null) != null && def.name.toLowerCase().contains("bank booth") && !Boundary.isIn(c, Boundary.OURIANA_ALTAR)) {
            c.getPA().player.itemAssistant.openUpBank();
            c.inBank = true;
            return;
        }        if ((def != null ? def.name : null) != null && def.name.toLowerCase().contains("bank deposit box")) {
            c.getPA().sendFrame248(4465, 197);// 197 just because you can't
            c.getItems().sendInventoryInterface(7423);
            return;
        }
//        if ((def != null ? def.name : null) != null && def.name.toLowerCase().contains("poll")) {
//            new DialogueBuilder(c).npc(13911, DialogueExpression.LAUGH_2,
//                    "Vote each day! once the votes reach 20 a ",
//                    "vote boss will spawn!", "Also a 5 vote streak will give you a vote key", "to use on the chest next to me!").send();
//            return;
//        }

        final int[] HUNTER_OBJECTS = {9373, 9377, 9379, 9375, 9348, 9380, 9385, 9344, 9345, 9383, 721};
        if (IntStream.of(HUNTER_OBJECTS).anyMatch(id -> objectType == id)) {
            if (Hunter.pickup(c, object)) {
                return;
            }
            if (Hunter.claim(c, object)) {
                return;
            }
        }
        //Wrath Runes
        if (objectType == 34759 && c.objectX == 2335 && c.objectY == 4825) {
            c.getPA().startTeleport(3039, 4835, 0, "modern", false);
            return;
        }
        if (objectType == 34759 && c.objectX == 3040 && c.objectY == 4845) {
            c.getPA().startTeleport(2335, 4826, 0, "modern", false);
            return;
        }
        c.getMining().mine(objectType, new Location3D(obX, obY, c.heightLevel));
        Obelisks.get().activate(c, objectType);
        Runecrafting.execute(c, objectType);





        if (TunnelDoors.handleTunnelExit(c, objectType, obX, obY)
                || TunnelDoors.handleObject1(c, objectType, obX, obY)) {
            return;
        }


        Location3D location = new Location3D(obX, obY, c.heightLevel);
        int face = 0;
        Optional<WorldObject> worldObject = c.getRegionProvider().get(c.absX, c.absY).getWorldObject(objectType, c.absX, c.absY, 0);
        if (worldObject.isPresent()) {
            face = worldObject.get().getFace();
        }

        if (LarrensKey.clickObject(c,1)) {
            return;
        }
        if (Ectofuntus.handleObjectOption(c, objectType)) {
            return;
        }
        switch (objectType) {
            case 34402://enter lizardman shaman SW
                c.getPA().movePlayer(1788,4457, 0);
                break;
            case 34405://enter lizardman shaman temple NW
                c.getPA().movePlayer(1313,10085, 0);
                break;
            case 34422://only way to leave lizardman shaman temple
                c.getPA().movePlayer(1313,3685, 0);
                break;
            case 8958:
                handleWeightedDoor(c, objectType, obX, obY, 2491, 10162, 10164, true, 8958);
                break;
            case 8959:
                handleWeightedDoor(c, objectType, obX, obY, 2491, 10146, 10148, false, 8958);
                break;
            case 8960:
                handleWeightedDoor(c, objectType, obX, obY, 2491, 10130, 10132, false, 8960);
                break;
            case 8966:// dagexit
                c.getPA().movePlayer(1788,4457, 0);
                break;
            case 5553:// cave entrance
                c.getPA().movePlayer(3749, 2973, 0);
                break;
            case 3650:// cave entrance
                c.getPA().movePlayer(3748, 9373, 0);
                break;
            case 16646:// ectofuntus
                c.getPA().movePlayer(3666, 3522, 1);
                break;

            case 16647:// ectofuntus
                c.getPA().movePlayer(3666, 3517, 0);
                break;

            case 16113:// trapdoor
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3683,9888,0, 2);

                break;
            case 16108:// ectofuntus
                c.getPA().movePlayer(3652,3519, 0);
                break;
            case 2617://going up the stairs from basement of draynor manor
                c.getPA().movePlayer(3116,3356,0);
                break;

            case 2616://going down stairs to basement in draynor manor
                c.getPA().movePlayer(3077,9771,0);
                break;
            case 6436:
                AgilityHandler.delayEmote(c, "CLIMB_UP", 3085,3272,0, 2);
                break;
            case 10194://ladder to waterbirth island
                if(c.getQuesting().getQuestList().get(1).isQuestCompleted()){
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2512,4656,0, 2);
                } else {
                    c.sendMessage("You must have completed @blu@Horror From the Deep@bla@ to purchase this.");
                }


                break;
            case 10177: // Dagganoth kings ladder

                //dialog opt
                c.getDH().sendOption2("Climb up", "Climb down");
                c.dialogueAction = 10177;
                break;
            case 8929:

                if (!c.getRights().isOrInherits(Right.DONATOR)) {

                    c.getPA().movePlayer(2442, 10147,0);

                } else {
                    c.getDH().sendOption2("Enter", "Dagannoth Kings");
                    c.dialogueAction = 8929;
                    System.out.println("here");                }


                //
                break;
            case 1764:
                c.sendMessage("@red@Doesn't work - just hit the max hit dummy.");
                break;
            //fossil island objects start
            case 31485:


                if (c.absX > 3604)
                    c.getPA().movePlayer(3603, 10291, 0);
                else
                    c.getPA().movePlayer(3607, 10290, 0);

                break;
            case 30849:
                c.getPA().movePlayer(3633, 10264, 0);
                break;
            case 30847:
                c.getPA().movePlayer(3633, 10260, 0);
                break;
                //fossil island objects end

            //leaving morytania spider cave
            case 42595:
                c.getPA().movePlayer(3657, 3407, 0);

                break;
                //mimic casket
            case 34733:
                if (c.getItems().playerHasItem(Items.MIMIC)) {
                    c.start(new DialogueBuilder(c)
                            .statement("You have a Mimic casket. Would you like to fight The Mimic?")
                            .option("Select an option:",
                                    new DialogueOption("Fight The Mimic", player -> {
                                        player.getItems().deleteItem(Items.MIMIC, 1); // Consume the casket
                                        new MimicInstance().enter(player);
                                    }),
                                    new DialogueOption("Come back later.", player -> {
                                        player.getPA().closeAllWindows();
                                    })));
                } else {
                    c.sendMessage("You need a mimic casket to use this.");
                }
                break;
            //entering morytania spider cave
            case 42594:
                c.getPA().movePlayer(3679, 9797, 0);

                break;

            case 32153: // rune and addy dragons
                int targetX = c.absX;

                // Determine target X based on current position
                if (c.absX == 1573) targetX = 1575; // rune -> out
                else if (c.absX == 1575) targetX = 1573; // out -> rune
                else if (c.absX == 1562) targetX = 1560; // into addy
                else if (c.absX == 1560) targetX = 1562; // out of addy

                // If we have a valid target, find route
                if (targetX != c.absX) {
                    PathFinder.getPathFinder().findRouteNoclip(c, targetX, obY, true, 0, 0);
                }

                // Continue with the original logic for the main path if needed
                PathFinder.getPathFinder().findRouteNoclip(c, c.absX < 2862 ? 2861 : 2862, obY, true, 0, 0);
                break;
            case 32148://enchanting machine
                            if (c.getFusionSystem() != null) {
                try {
                    c.getFusionSystem().openInterface(FusionTypes.MISC);
                } catch (Exception e) {
                    e.printStackTrace();
                    c.sendMessage("An error occurred while opening the Enchanting interface: " + e.getMessage());
                }
            } else {
                c.sendMessage("Enchanting system not initialized for you!");
            }
                break;
            case 14880://climbing down into lumbridge basement
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3210,9616, 0, 2);

                break;
            case 5492://H.A.M. hideout trapdoor climb down
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3149, 9652, 0, 2);
                break;
            case 5493://H.A.M. hideout ladder climb up
                AgilityHandler.delayEmote(c, "CLIMB_UP", 3166, 3251, 0, 2);
                break;
            case 47140://callisto's den entrance
                AgilityHandler.delayEmote(c, "CRAWL", 3359,10335, 0, 2);
                break;
            case 47122://callisto's den leave
                AgilityHandler.delayEmote(c, "CRAWL", 3360,10294, 0, 2);
                break;
            case 47148:
                c.getPA().movePlayer(3337,10286, 0);

                break;
            case 47077://venenatis enter
                AgilityHandler.delayEmote(c, "CRAWL", 3423, 10184, 2, 2);

                break;
            case 47000://venenatis leave
                c.getPA().movePlayer(3320, 3795, 0);


                break;
            case 47147://
                c.getPA().movePlayer(3282,3771, 0);

                break;
            case 47175:
                if(obX == 3828 && obY == 3774)
                c.getPA().movePlayer(3358,10246, 0);

                break;
            case 34825:
                c.getPA().startTeleport(new Position(HOME_X, HOME_Y), "modern", true);
                break;
            case 9084://
                c.getPA().movePlayer(1939, 4958, 0);
                break;

            case 22119:
                Doors.handleDoorWalking(c, objectType, obX, obY);
                break;
            case 32132://leave lithriken vault
                c.getPA().movePlayer(3549, 10482, 0);
                break;
            case 32127:
                c.getPA().movePlayer(1568, 5060, 0);
                break;            case 15645:
                c.getPA().movePlayer(3102,3267, 1);
                break;case 15648:
                c.getPA().movePlayer(3098,3267,0);
                break;

            case 2612://opening cupboard
                   Optional<WorldObject> cupboard = c.getRegionProvider().get(obX, obY).getWorldObject(2612, obX, obY, c.heightLevel);
                    if (cupboard.isPresent()) {
                        WorldObject cupboardObject = cupboard.get();
                        c.startAnimation(538);//cupboard opening animation
                        Server.getGlobalObjects().add(new GlobalObject(2613, obX, obY, cupboardObject.getHeight(), cupboardObject.getFace(), cupboardObject.getType(), 20, 2612));
                    }

                break;

            case 2613://searching cupboard
                c.getItems().addItem(Items.GARLIC, 1);
                break;
            case SingingBowl.SINGING_BOWL_OBJECT:
                // requires bow + shards in inventory
                if (!c.getItems().playerHasItem(25865, 1)) {
                    c.sendMessage("You need a Bow of Faerdhinen to sing the crystal.");
                    return;
                }
                if (c.getItems().playerHasItem(25867, 1)) {
                    c.sendMessage("That bow is already corrupted.");
                    return;
                }
                if (c.playerLevel[12] < 82 || c.playerLevel[13] < 82) {
                    c.sendMessage("You need level 82 Crafting and 82 Smithing to do this.");
                    return;
                }

                int discount2 = c.crystalCharge / 100;
                if (discount2 > 200) discount2 = 200;

                int cost2 = 2000 - discount2;
                if (cost2 < 0) cost2 = 0;

                if (!c.getItems().playerHasItem(23866, cost2)) {
                    c.sendMessage("You need " + cost2 + " crystal shards to corrupt the bow.");
                    return;
                }

                c.startAnimation(8459);
                c.getItems().deleteItem2(23866, cost2);
                c.getItems().deleteItem2(25865, 1);
                c.getItems().addItem(25867, 1);

                c.sendMessage("With the help of the crystal bowl, you sing a dark song which corrupts the crystals.");
                break;
            case 26518:
                if (c.playerLevel[3] < 70) {
                    c.sendMessage("You need at least 70 hp to traverse the icy river.");
                    return;
                }


                c.stopMovement();

                // first: take a real step off the ledge
             //   c.getPA().walkTo(0, goingSouth ? -1 : 1);
                c.setForceMovement(obX,c.absY >= 5344 ? 5333  : 5344, 0, 250, c.absY >= 5344 ? "SOUTH" : "NORTH", 6993);//swim

                if(c.absY <= 5335){
                    CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                        @Override
                        public void execute(CycleEventContainer container) {
                            //if (finalDoor_totheright != null) {
                            if (c.getAgilityHandler().hotSpot(c, obX, 5344)) {
                                c.playerLevel[5] = 0;
                                c.sendMessage("The evil of the place drains your prayer...");
                                container.stop();
                            }

                        }

                        @Override
                        public void onStopped() {

                        }
                    }, 1);
                }


                break;
            //first rope to saradomin
            case 26561:
                if(!c.firstropesaradomingwd){
                    if(!c.getItems().playerHasItem(Items.ROPE, 1)) {
                        c.sendMessage("You need a rope to go down there.");
                        return;
                    }
                    c.getItems().deleteItem2(Items.ROPE, 1);
                    c.firstropesaradomingwd = true;
                    c.sendMessage("You attach the rope to the rock.");
                    Server.getGlobalObjects().checkGWD(c);
                }

                break;


            case 42931:
            case 42932:
                c.getPA().movePlayer(2883,5280,2);
                break;
            case 42841:
            case 42840:
                if(!c.hasunlockedfrozendoor){
                    if(!c.getItems().playerHasItem(26356, 1)) {
                        c.sendMessage("You need a @blu@Frozen key@bla@ to unlock this door.");
                        return;
                    }
                    c.getItems().deleteItem2(26356, 1);
                    c.hasunlockedfrozendoor = true;
                    c.sendMessage("@blu@You have unlocked the Zarosian encampment.");
                    return;
                }
                c.getPA().movePlayer(2856,5227,0);
                break;
            case 42933:

                PathFinder.getPathFinder().findRouteNoclip(c,c.absX<2862 ? 2861 : 2862, obY, true, 0, 0);

                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if(container.getTotalTicks() > 30){
                            //System.out.println("stopped.");
                            container.stop();
                            return;
                        }
                        //		System.out.println("here stil? total: "+container.getTotalTicks());
                        if (c.getAgilityHandler().hotSpot(c,  c.absX<2862 ? 2861 : 2862,obY)) {
                            c.getPA().object(42933, obX,obY, 1, 10);
                            PathFinder.getPathFinder().findRouteNoclip(c,c.absX<2862 ? 2862 : 2861, obY, true, 0, 0);
                            c.setNewWalkCmdIsRunning(false);
                            container.stop();
                            CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                                @Override
                                public void execute(CycleEventContainer container) {
                                    if(container.getTotalTicks() > 30){
                                        //	System.out.println("stopped.");
                                        container.stop();
                                        return;
                                    }
                                    //	System.out.println("here stil? total: "+container.getTotalTicks());
                                    c.getPA().object(42933, obX,obY, 0, 10);
                                    container.stop();


                                }

                            }, 3);

                        }

                    }

                }, 1);

                break;
            case 42934:

                PathFinder.getPathFinder().findRouteNoclip(c,c.absX<=2899 ? 2898 : 2900, obY, true, 0, 0);

                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if(container.getTotalTicks() > 30){
                            //System.out.println("stopped.");
                            container.stop();
                            return;
                        }
                        //		System.out.println("here stil? total: "+container.getTotalTicks());
                        if (c.getAgilityHandler().hotSpot(c,  c.absX<=2899 ? 2898 : 2900,obY)) {
                            c.getPA().object(42934, obX,obY, 1, 10);
                            PathFinder.getPathFinder().findRouteNoclip(c,c.absX<=2899 ? 2900 : 2898, obY, true, 0, 0);
                            c.setNewWalkCmdIsRunning(false);
                            container.stop();
                            CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                                @Override
                                public void execute(CycleEventContainer container) {
                                    if(container.getTotalTicks() > 30){
                                        //	System.out.println("stopped.");
                                        container.stop();
                                        return;
                                    }
                                    //	System.out.println("here stil? total: "+container.getTotalTicks());
                                    c.getPA().object(42934, obX,obY, 2, 10);
                                    container.stop();


                                }

                            }, 3);

                        }

                    }

                }, 1);

                break;
            case 26374:
                if (c.playerLevel[16] < 70) {
                    c.sendMessage("You need an Agility level of 70 to climb down.");
                    return;
                }
                c.getPA().movePlayer(obX,obY+2,1);
                Server.getGlobalObjects().checkGWD(c);

                break;
            case 26562:
                if(!c.secondropesaradomingwd){
                    if(!c.getItems().playerHasItem(Items.ROPE, 1)) {
                        c.sendMessage("You need a rope to go down there.");
                        return;
                    }
                    c.getItems().deleteItem2(Items.ROPE, 1);
                    c.secondropesaradomingwd = true;
                    c.sendMessage("You attach the rope to the rock.");
                    Server.getGlobalObjects().checkGWD(c);
                }

                break;
            case 26380://armadyl
                String weaponName = ItemAssistant.getItemName(c.playerEquipment[Player.playerWeapon]).toLowerCase();
                if(!weaponName.contains("bow")){
                    c.sendMessage("You need to be wearing some sort of crossbow.");
                    return;
                }
                if(!c.getItems().playerHasItem(MITH_GRAPPLE)){
                    c.sendMessage("You need a @blu@Mithril grapple@bla@.");
                    return;
                }
                if (c.playerLevel[4] < 70) {
                    c.sendMessage("You need a ranged level of 70 to pass this obstacle.");
                    return;
                }
                c.startAnimation(6068);//grapple anim
                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        //if (finalDoor_totheright != null) {
                        if (c.absY >= obY) {
                            c.getPA().movePlayer(2871,5269,2);
                        } else  {
                            c.getPA().movePlayer(2871,5279,2);

                        }
                        c.startAnimation(-1);//lets reset the anim
                        //}
                        container.stop();
                    }

                }, 5);

                break;
            case 26370:

                c.startAnimation(828);
                if (obX == 2914 && obY == 5300)
                    c.getPA().movePlayer(2912, 5300, 2);
                if (obX == 2881 && obY == 5311)
                    c.getPA().movePlayer(2916, 3746, 0);
                if (obX == 2920 && obY == 5274)
                    c.getPA().movePlayer(2920, 5276, 1);


                break;
            case 26461://gwd room to bandos enclave
                if(c.absX > 2850)
                    if (!(c.getItems().playerHasItem(2347) && c.playerLevel[c.playerStrength] >= 70)) {
                        c.sendMessage("You need a hammer and 70 Strength to get past this door.");
                        return;
                    }
                c.getPA().object(26461, c.objectX, c.objectY, 1, 0);
                if(c.absX > 2850)
                    c.getAgilityHandler().move(c, -1, 0, 819, -1);
                else
                    c.getAgilityHandler().move(c, 1, 0, 819, -1);


                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (c.isDisconnected()) {
                            container.stop();
                            return;
                        }
                        c.getPA().object(26461, c.objectX, c.objectY, 0, 0);

                        container.stop();
                    }

                }, 3);

                break;
            case 42967:
                if (c.absX < 2909) {
                    c.getGodwars().enterBossRoom(God.ZAROS);
                } else {
                    c.sendMessage("You can only leave Nex's chamber by using the altar.");
                }
                break;
            case 42965:
                c.getGodwars().restorePrayerFromAltar();
                break;


            case 26419://godwars hole
                if (!c.getItems().playerHasItem(954, 1)){
                    c.sendMessage("You need a rope to go down.");
                    return;
                }
                //c.getPA().checkObjectSpawn(26418, 2917, 3745, 0, 10);
                c.getItems().deleteItem2(954, 1);
                c.learnedGWDentrance = true;
                c.sendMessage("@blu@You learned the entrance to the godwars dungeon!");
                Server.getGlobalObjects().checkGWD(c);
                break;
            case 26418:
                c.getPA().movePlayer(2881, 5310, 2);
                c.sendMessage("You climb down into the godwars dungeon.");
                break;
            case 10042:
                if (obX == 2833 && obY == 3542)
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 2906, 9970, 0, 2);
                break;
            case 10043://warriors guild dragon defender door
                c.getWarriorsGuildBasement().handleDoor();
                break;
            case 30191://ladder down to slayer tower basement
                if (c.getSlayer().getTask().isPresent()) {
                    c.getPA().movePlayer(3412, 9932, 3);
                } else {
                    c.sendMessage("You must have an existing task to go down to the basement.");
                }
                break;
            case 10554:
                AgilityHandler.delayEmote(c, "CLIMB_UP", 3185,9758, 0, 2);

                break;

            case 10556:
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3181,9758, 0, 2);

                break;
            case 20790:
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 1880,5217, 0, 2);

                break;
            case 10560:
                AgilityHandler.delayEmote(c, "CLIMB_UP", 3097,3487, 0, 2);

                break;
            case 9742://ladder from warriors guild basement
                if (obX == 2906 && obY == 9968)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2834, 3542, 0, 2);
                break;
            case 23955:
                AnimatedArmour.itemOnAnimator(c, AnimatedArmour.clickanimator(c));
                break;
            case 50749://Sol Heredit
                c.start(new DialogueBuilder(c).option("Start Sol Heredit",
                        new DialogueOption("Yes.", player -> {
                            new SolHereditInstance().enter(player);
                            player.getPA().closeAllWindows();

                        }),
                        new DialogueOption("No.", plr -> {
                            plr.getPA().closeAllWindows();
                        })));
                break;


            case 54161://araxxor cave entrance
                c.start(new DialogueBuilder(c).option("Enter Araxxor's Lair?",
                        new DialogueOption("Yes.", player -> {
                            new AraxxorInstance().enter(player);
                            player.getPA().closeAllWindows();

                        }),
                        new DialogueOption("No.", plr -> {
                            plr.getPA().closeAllWindows();
                        })));
                break;
            case 20720:
            case 20721:
            case 20722:
            case 20770:
            case 20771:
            case 20772:
                c.getBarrows().spawnBrother(objectType);
                break;
            case 4470:
                if (c.getY() == 2721) {
                    if ((c.getX() >= 2064 && c.getX() <= 2067) ||
                            (c.getX() >= 2092 && c.getX() <= 2095) ||
                            (c.getX() >= 2122 && c.getX() <= 2125) ||
                            (c.getX() >= 2142 && c.getX() <= 2145) ||
                            (c.getX() >= 2162 && c.getX() <= 2165))
                        c.getPA().movePlayer(c.getX(), c.getY() + 2, c.getHeight());
                }
                if (c.getY() == 2723) {
                    if ((c.getX() >= 2064 && c.getX() <= 2067) ||
                            (c.getX() >= 2092 && c.getX() <= 2095) ||
                            (c.getX() >= 2122 && c.getX() <= 2125) ||
                            (c.getX() >= 2142 && c.getX() <= 2145) ||
                            (c.getX() >= 2162 && c.getX() <= 2165))
                        c.getPA().movePlayer(c.getX(), c.getY() - 2, c.getHeight());
                }
                if (c.getY() == 2718) {
                    if ((c.getX() >= 2064 && c.getX() <= 2067) ||
                            (c.getX() >= 2092 && c.getX() <= 2095) ||
                            (c.getX() >= 2122 && c.getX() <= 2125) ||
                            (c.getX() >= 2142 && c.getX() <= 2145) ||
                            (c.getX() >= 2162 && c.getX() <= 2165))
                        c.getPA().movePlayer(c.getX(), c.getY() - 2, c.getHeight());
                }
                if (c.getY() == 2716) {
                    if ((c.getX() >= 2064 && c.getX() <= 2067) ||
                            (c.getX() >= 2092 && c.getX() <= 2095) ||
                            (c.getX() >= 2122 && c.getX() <= 2125) ||
                            (c.getX() >= 2142 && c.getX() <= 2145) ||
                            (c.getX() >= 2162 && c.getX() <= 2165))
                        c.getPA().movePlayer(c.getX(), c.getY() + 2, c.getHeight());
                }
                break;
//            case 47336:
//                if (object.getObjectId() == 47336) {
//                    if (AfkBoss.hasVoted(c)) {
//                        if (c.getY() < 5516) {
//                            c.getPA().walkTo3(object.getX() - c.getX(), 2);
//                        } else {
//                            c.getPA().walkTo3(object.getX() - c.getX(), -2);
//                        }
//                    } else {
//                        c.sendMessage("@red@You need to vote in order to access the AFK Boss!");
//                    }
//                }
//                break;
            case 48234:
                if (Boundary.isIn(object, DonorVault.area) && Boundary.isIn(c, DonorVault.area)) {
                    if (c.DonorVaultObjects.size() >= 20) {
                        c.moveTo(new Position(Configuration.START_LOCATION_X, Configuration.START_LOCATION_Y, 0));
                        c.sendMessage("@red@You have completed your personal vault! Thank you for supporting the server!");
                        c.DonorVaultObjects.clear();
                        return;
                    }

                    if (c.DonorVaultObjects.contains(object.getPosition())) {//ahhh so thats how it keeps track of what object you clicked already at that x,y coordinates - smart!
                        c.sendMessage("This object has already been looted.");
                        return;
                    }

                    c.donatorVaultLootCount++;
                    c.DonorVaultObjects.add(object.getPosition());
                    c.sendMessage("[@red@LOOOT@bla@] @pur@You gather some loot from one of your vault chests!");
                    int rng = Misc.random(0, 100);
                    GameItem reward;
                    if (rng > 75) {
                        reward = DonorVault.randomRareChestRewards();
                    } else {
                        reward = DonorVault.randomChestRewards();
                    }

                    if (c.donatorVaultLootCount >= 20) {

                        final String message =
                                "Offered Name:  **__" + c.getLoginName().toUpperCase() + "__** \n" +
                                        "Loot Count: **__" + c.donatorVaultLootCount + "__** \n" +
                                        "TimeStamp: " + "**__<t:" + TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis()) + ":f>__**";

                        Discord.sendEmbeddedServerLog(
                                Discord.DONATOR_VAULT_CHANNEL,
                                Color.RED,
                                "Donator Vault Logs",
                                message,
                                c.getLoginName(),
                                "IP Address: " + c.getIpAddress());

                        c.donatorVaultLootCount = 0;
                        c.getPA().startTeleport(new Position(3089, 3503), "modern", true);
                    }

                    c.getItems().addItemUnderAnyCircumstance(reward.getId(), reward.getAmount());
                    c.sendMessage("@red@You found " + reward.getDef().getName() + " x" + reward.getAmount() + "!");
                }
                break;

            case 60555:
                c.queue(c::openBlackjack);
                break;
            case 8689:
                if (c.getItems().hasItemOnOrInventory(Items.BUCKET)) {
                    c.getItems().deleteItem2(Items.BUCKET, 1);
                    c.getItems().addItemUnderAnyCircumstance(Items.BUCKET_OF_MILK, 1);
                } else {
                    c.sendMessage("You don't have a bucket!");
                }
                break;
            case GroupIronmanBank.OBJECT_ID:
            case 42834:
                Optional<GroupIronmanGroup> group = GroupIronmanRepository.getGroupForOnline(c);
                group.ifPresentOrElse(it -> it.getBank().open(c),
                        () -> c.sendMessage("This chest is only for group ironmen!"));
                break;
            case 42819:
                if (obX == 3093 && obY == 3038) {
                    c.getPA().movePlayer(3098, 3485, 0);
                }
                break;
//            case 20134://event calender
//                c.getEventCalendar().openCalendar();
//                break;
            case 16664:
                if (object.getX() == 3058 && object.getY() == 3376) {
                    c.getPA().movePlayer(3058, 9777, 0);
                } else if (object.getX() == 3044 && object.getY() == 10324) {
                    c.getPA().movePlayer(3045, 10323, 0);
                }
                break;
            case 23969:
                c.getPA().movePlayer(3061, 3376, 0);
                break;
            case 16665:
                c.getPA().movePlayer(3044, 3927, 0);
                break;

            case 28686:
                c.objectDistance = 3;
                AgilityHandler.delayEmote(c, "CRAWL", 3808, 9744, 1, 2);
                break;
            case 19043:
                if (obX == 3046 && obY == 10327) {
                    c.objectDistance = 3;
                    AgilityHandler.delayEmote(c, "CRAWL", 3048, 10336, 0, 2);
                } else {
                    c.objectDistance = 3;
                    AgilityHandler.delayEmote(c, "CRAWL", 3046, 10326, 0, 2);
                }
                break;

//            case 12047:
//            case 12045:
//                if (obX == 1943 && obY == 5358 && c.getX() >= 1943 || obX == 1943 && obY == 5359 && c.getX() >= 1943) {
//                    if (c.getDonorBossKC() < DonorBoss.getDonorKC(c)) {
//                        c.getPA().movePlayer(1942, 5359);
//                    } else {
//                        c.sendMessage("You've already killed the Donor Boss Enough times today!");
//                    }
//                } else if (c.objectX == 1943) {
//                    c.getPA().movePlayer(1944, 5359);
//                } else if (c.getX() < obX && obY == 5328 || c.getX() < obX && obY == 5329) {
//                    if (c.getItems().hasItemOnOrInventory(20608)) {
//                        c.getItems().deleteItem2(20608, 1);
//                        c.getBloody_battle().create();
//                    } else {
//                        c.sendMessage("You need a Bloodier Key to enter the minigame!");
//                    }
//                } else if (c.getX() > obX) {
//                    c.getBloody_battle().leaveGame();
//                }
//                break;
            case 4874:
            case 11730:
                c.getThieving().steal(Stall.BAKER, location,face);
                c.objectDistance = 1;
                break;
            case 20331:
                c.getThieving().steal(Stall.WEAPON_STALL, location,face);
                c.objectDistance = 1;
                break;
            case 4150:
                if (c.getSlayer().getTask().isEmpty()) {
                    c.sendMessage("You need a slayer task before you can use this area!");
                    return;
                }
                DonoSlayerInstances instanced = new DonoSlayerInstances(c, DonoSlayerInstances.boundary);
                DonoSlayerInstances.enter(c, instanced);
                //c.getDH().sendDialogues(792, 1158);
                break;
            case 21306:
                c.getPA().movePlayer(2317, 3824, 0);
                break;
            case 21307:
                c.getPA().movePlayer(2317, 3831, 0);
                break;
            case 21308:
                c.getPA().movePlayer(2343, 3828, 0);
                break;
            case 3831:
                c.getPA().movePlayer(2899, 4449, 4);
                break;

            case 8880:
                if (c.getItems().freeSlots() < 3) {
                    c.sendMessage("You need at least three free slots for these tools.");
                } else {
                    c.getItems().addItem(1755, 1);
                    c.getItems().addItem(1265, 1);
                    c.getItems().addItem(1351, 1);
                }
                break;

            case 7674:
                if (c.getItems().freeSlots() < 1) {
                    c.sendMessage("You need at least one free slot to pick these berries.");
                } else {
                    c.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.PICK_POSION_BERRY);
                    c.getItems().addItem(6018, 1);
                }
                break;
            case 21309:
                c.getPA().movePlayer(2343, 3821, 0);
                break;
            case 14843:
                c.getRooftopCanafis().execute(c, objectType);
                break;
            case 14845:
            case 14848:
            case 14846:
            case 14894:
            case 14847:
            case 14897:
            case 14844:
                c.getRooftopCanafis().execute(c, objectType);
                break;
            case 23555:
            case 23554:
                c.getWildernessAgility().wildernessCourse(c, objectType, obX, obY);
                break;
            case 10061:
                if (c.getMode().isIronmanType()) {
                    c.sendMessage("@red@You are not permitted to make use of this.");
                    return;
                }
                c.getTradePost().openMyOffers();
                break;
            case 10060:
                c.getPA().player.itemAssistant.openUpBank();
                break;
            case 29333:
                if (c.getMode().isIronmanType()) {
                    c.sendMessage("@red@You are not permitted to make use of this.");
                    return;
                }
                c.getTradePost().openMyOffers();
                break;
            case 20391:
                c.getPA().movePlayer(3284, 2808, 0);
                break;

            case 33320:
                c.getPA().startTeleport(2078, 4898, 0, "foundry", false);
                break;
            case 29778:

                break;
            case 31623: //making forocious gloves
                if (c.getItems().playerHasItem(995, 15_000_000) && c.getItems().playerHasItem(22983) && c.getItems().playerHasItem(2347)) {
                    c.startAnimation(898);
                    c.getItems().deleteItem(22983, 1); //leather
                    c.getItems().deleteItem(995, 15_000_000); //coins
                    c.getItems().addItem(22981, 1); //ads forocious gloves
                    c.sendMessage("@red@You have succesfully created forocious gloves.");
                    return;
                }
                c.sendMessage("@red@You need a hammer, Hydra Leather, 15 million coins to do this.");
                break;

            case 32508:
                c.objectDistance = 13;
/*				if (!(System.currentTimeMillis() - c.chestDelay > 2000)) {
					c.getDH().sendStatement("Please wait before doing this again.");
					return;
				}*/

                if (c.getItems().freeSlots() < 3) {
                    c.getDH().sendStatement("@red@You need at least 3 free slots for safety");
                    return;
                }
                if (c.getItems().playerHasItem(23776, 1)) {
                    new HunllefChest().roll(c);
                    c.chestDelay = System.currentTimeMillis();
                    return;
                }
                c.getDH().sendStatement("@red@You need Hunllef's key to unlock this chest.");
                break;
            case 12202:
                if (!c.getItems().playerHasItem(952)) {
                    c.sendMessage("You need a spade to dig the wole.");
                    return;
                }
                c.getPA().movePlayer(1761, 5186, 0);
                c.sendMessage("You digged a hole and landed underground.");
                break;

            case 3840:
                if (Boundary.isIn(c, Boundary.FALADOR_BOUNDARY)) {
                    if (c.getItems().playerHasItem(1925)) {
                        int amount = c.getItems().getItemAmount(1925);
                        c.getItems().deleteItem2(1925, amount);
                        c.getItems().addItem(6032, amount);
                        c.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.COMPOST_BUCKET, true, amount);
                    }

                }
                break;
            case 34499:
                AgilityHandler.delayEmote(c, "CRAWL", 1242,10082, 1,  2);

                break;
//            case 34499:
//                c.canEnterHespori = true;
//                c.objectDistance = 3;
//                PlayerHandler.nonNullStream().filter(p -> Boundary.isIn(p, Boundary.HESPORI))
//                        .forEach(players -> {
//                            Player p = PlayerHandler.getPlayerByLoginName(players.getLoginName());
//                            if (p != null && !players.getLoginName().equalsIgnoreCase(c.getLoginName())) {
//                                if (p.getMacAddress().equalsIgnoreCase(c.getMacAddress())) {
//                                    c.canEnterHespori = false;
//                                }
//                            }
//                        });
//                if (!c.canEnterHespori) {
//                    c.sendMessage("You already have an active account inside Hespori.");
//                    c.canEnterHespori = true;
//                    return;
//                }
//                if (Boundary.isIn(c, Boundary.HESPORI_ENTRANCE)) {
///*					if  (c.playerLevel[19] < 50 || c.playerLevel[8] < 50 || c.playerLevel[14] < 50
//							|| c.playerLevel[20] < 50 || c.playerLevel[12] < 50 ) {
//						c.sendMessage("You need a level of 50 in Farming, Crafting, Firemaking, Runecrafting, Mining,");
//						c.sendMessage("& Woodcutting to participate in this event. Use @red@::hespori @bla@to open the guide.");
//						return;
//					}*/
//                    if (HesporiSpawner.isSpawned()) {
//                        c.canLeaveHespori = false;
//                      //  c.sendMessage("@red@Gather tools from the crate box if you are ever missing any!");
//                        boolean axe = c.getItems().hasItemOnOrInventory(WeaponDataConstants.AXES);
//                        boolean pickaxe = c.getItems().hasItemOnOrInventory(WeaponDataConstants.PICKAXES);
//                        boolean chisel = c.getItems().playerHasItem(Items.CHISEL);
//
//                        if (!axe) {
//                            c.getItems().addItem(Items.BRONZE_AXE, 1);
//                        }
//                        if (!pickaxe) {
//                            c.getItems().addItem(Items.BRONZE_PICKAXE, 1);
//                        }
//                        if (!chisel) {
//                            c.getItems().addItem(Items.CHISEL, 1);
//                        }
//
//                        c.getPA().movePlayer(1243,10082);
//                        return;
//                    } else {
//                        c.sendMessage("The Hespori World Event is currently not active.");
//                        return;
//                    }
//                } else if (Boundary.isIn(c, Boundary.HESPORI_EXIT)) {
//                    if (c.getItems().getInventoryCount(9698) > 0) {
//                        c.getItems().deleteItem2(9698, c.getItems().getInventoryCount(9698));
//                    }
//                    if (c.getItems().getInventoryCount(9699) > 0) {
//                        c.getItems().deleteItem2(9699, c.getItems().getInventoryCount(9699));
//                    }
//                    if (c.getItems().getInventoryCount(23778) > 0) {
//                        c.getItems().deleteItem2(23778, c.getItems().getInventoryCount(23778));
//                    }
//                    if (c.getItems().getInventoryCount(23783) > 0) {
//                        c.getItems().deleteItem2(23783, c.getItems().getInventoryCount(23783));
//                    }
//                    if (c.getItems().getInventoryCount(9017) > 0) {
//                        c.getItems().deleteItem2(9017, c.getItems().getInventoryCount(9017));
//                    }
//                    c.getPA().movePlayer(1242,10082);
//                    return;
//                }
//                break;
            case 34435://hespori leave
                if (c.getItems().getInventoryCount(9698) > 0) {
                    c.getItems().deleteItem2(9698, c.getItems().getInventoryCount(9698));
                }
                if (c.getItems().getInventoryCount(9699) > 0) {
                    c.getItems().deleteItem2(9699, c.getItems().getInventoryCount(9699));
                }
                if (c.getItems().getInventoryCount(23778) > 0) {
                    c.getItems().deleteItem2(23778, c.getItems().getInventoryCount(23778));
                }
                if (c.getItems().getInventoryCount(23783) > 0) {
                    c.getItems().deleteItem2(23783, c.getItems().getInventoryCount(23783));
                }
                if (c.getItems().getInventoryCount(9017) > 0) {
                    c.getItems().deleteItem2(9017, c.getItems().getInventoryCount(9017));
                }
                c.getPA().movePlayer(1229,3730);
                break;
            case 1967:
            case 1968:
                if (c.absY == 3493) {
                    c.getPA().movePlayer(2466, 3491, 0);
                } else if (c.absY == 3491) {
                    c.getPA().movePlayer(2466, 3493, 0);
                }
                break;
            case 2884:
            case 16684:
                    AgilityHandler.delayEmote(c, "CLIMB_UP", c.getX(), c.getY(), c.getHeight() + 1, 2);

                break;
            case 2641:
                if (c.getPA().getLevelForXP(c.playerXP[5]) < 31) {
                    c.sendMessage("You need a prayer level of 31 to access the Prayer Guild");
                    return;
                }
                c.startAnimation(645);
                AgilityHandler.delayEmote(c, "CLIMB_UP", c.getX(), c.getY(), c.getHeight() + 1, 2);
                break;
            case 16679:
                if(obX == 2928 && obY == 3256)
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 2928,3255, 0, 2);

                else                 if(obX == 3083 && obY == 3513)
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 2928,3255, 0, 2);

else
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 2570,3441, 0, 2);
                break;
            case 2408:
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 2825, 9772, 0, 2);
                break;
            case 2406:
                // Zanaris shed door — progression handled in LostCityQuest.handleObjectClick
                // (requires Lost City stage 5+). Fallback if quest handler did not consume the click:
                if (io.xeros.content.questing.lostcity.LostCityQuest.hasCompletedLostCity(c)
                        && c.playerEquipment[Player.playerWeapon] == Items.DRAMEN_STAFF) {
                    c.getPA().movePlayer(2452, 4474, 0);
                } else if (io.xeros.content.questing.lostcity.LostCityQuest.hasCompletedLostCity(c)) {
                    c.sendMessage("You must wield a Dramen staff to open the shed.");
                } else {
                    c.sendMessage("Nothing interesting happens.");
                }
                break;
            case 2407:
                c.getPA().movePlayer(3250, 3772, 0);
                break;
            case 2402:
                c.getPA().movePlayer(3250, 3772, 0);
                break;
            case 33311:
                Hespori.burnEssence(c);
                break;
            case 11727:
                if (c.getX() == 3045 && c.getY() == 3956) {
                    c.getPA().movePlayer(3044, 3956, 0);
                } else if (c.getX() == 3044 && c.getY() == 3956) {
                    c.getPA().movePlayer(3045, 3956, 0);
                }
                if (c.getX() == 3037 && c.getY() == 3956) {
                    c.getPA().movePlayer(3038, 3956, 0);
                } else if (c.getX() == 3038 && c.getY() == 3956) {
                    c.getPA().movePlayer(3037, 3956, 0);
                }
                if (c.getX() == 3041 && c.getY() == 3960) {
                    c.getPA().movePlayer(3041, 3959, 0);
                } else if (c.getX() == 3041 && c.getY() == 3959) {
                    c.getPA().movePlayer(3041, 3960, 0);
                }
                break;
/*			case 1521:
			case 1522:
			case 1524:
			case 1525:
			case 1535:
			case 1536:
			case 14751:
			case 14752:
			case 14753:
			case 14754:
			case 14749:
			case 14750:
				io.xeros.objects.DoorHandler.handleDoor(c, object);
				break;*/
            case 14735:
                c.getPA().movePlayer(c.getX(), c.getY(), 1);
                break;
            case 14737:
                c.getPA().movePlayer(c.getX(), c.getY(), c.getHeight() - 1);
                break;
            case 36197:
                if (c.getMode().equals(Mode.forType(ModeType.WILDYMAN)) || c.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))) {
                    c.getPA().spellTeleport(3135, 3628, 0, true);
                } else {
                    c.getPA().spellTeleport(Configuration.START_LOCATION_X, Configuration.START_LOCATION_Y, 0, true);
                }
                break;
            case 34727:
                if (c.getMode().equals(Mode.forType(ModeType.WILDYMAN)) || c.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))) {
                    c.getPA().spellTeleport(3135, 3628, 0, true);
                } else {
                    c.getPA().spellTeleport(Configuration.START_LOCATION_X, Configuration.START_LOCATION_Y, 0, true);
                }
                break;
            case 21600:
                if (c.absY == 3802) {
                    c.getPA().movePlayer(2326, 3801, 0);
                } else if (c.absY == 3801) {
                    c.getPA().movePlayer(2326, 3802, 0);
                }
                break;
            case 31990:
                if (c.absY == 4054) {
                    Vorkath.exit(c);
                } else if (c.absY == 4052) {
                    Vorkath.enterInstance(c, 10);
                }
                break;
            case 14917:
                if (c.getY() == 3879) {
                    c.facePosition(3092, 3880);
                    AgilityHandler.delayEmote(c, "JUMP", 3091, 3883, 0, 1);
                    c.startAnimation(3067);
                } else {
                    c.facePosition(3092, 3880);
                    AgilityHandler.delayEmote(c, "JUMP", 3093, 3879, 0, 1);
                    c.startAnimation(3067);
                }
                break;

            /*
             * End Tutus
             */
            case 31561:
                if (c.absY <= obY - 2) {
                    if (c.playerLevel[Skill.AGILITY.getId()] < 89) {
                        c.sendMessage("You need 89 Agility to do this.");
                        return;
                    }
                    c.getPA().walkTo2(obX, obY - 2);
                    c.facePosition(obX, obY);
                    AgilityHandler.delayEmote(c, "JUMP", obX, obY, 0, 2);
                    c.startAnimation(3067);
                    AgilityHandler.delayEmote(c, "JUMP", obX, obY + 2, 0, 4);
                } else if (c.absY >= obY + 2) {
                    c.getPA().walkTo2(obX, obY + 2);
                    c.facePosition(obX, obY);
                    AgilityHandler.delayEmote(c, "JUMP", obX, obY, 0, 2);
                    c.startAnimation(3067);
                    AgilityHandler.delayEmote(c, "JUMP", obX, obY - 2, 0, 4);
                    //east jump west
                } else if (c.absX >= obX + 2) {
                    if (c.playerLevel[Skill.AGILITY.getId()] < 65) {
                        c.sendMessage("You need 65 Agility to do this.");
                        return;
                    }
                    c.getPA().walkTo2(obX, obX + 2);
                    c.facePosition(obX, obY);
                    AgilityHandler.delayEmote(c, "JUMP", obX, obY, 0, 2);
                    c.startAnimation(3067);
                    AgilityHandler.delayEmote(c, "JUMP", obX - 2, obY, 0, 4);
                    //west jump east
                } else if (c.absX <= obX - 2) {
                    c.getPA().walkTo2(obX, obX - 2);
                    c.facePosition(obX, obY);
                    AgilityHandler.delayEmote(c, "JUMP", obX, obY, 0, 2);
                    c.startAnimation(3067);
                    AgilityHandler.delayEmote(c, "JUMP", obX + 2, obY, 0, 4);
                }
                break;

            case 23271:
                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        c.getPA().closeAllWindows();
                        if (c.absY == 3520) {
                            WildernessDitch.wildernessDitchEnter(c);
                            container.stop();
                        } else if (c.absY == 3523) {
                            WildernessDitch.wildernessDitchLeave(c);
                            container.stop();
                        }
                    }

                    @Override
                    public void onStopped() {
                    }
                }, 1);
                break;

            case 6282:
                c.sendMessage("@red@This Portal isn't Available for now!");
                break;
            case 6279: // Smokey well entrance to Smoke Dungeon
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3205, 9378, 0, 2);
//
                TaskManager.submit(4, () ->    SmokeDungeonHandler.onRegionChange(c));
                break;
            case 57591://into dragons nest
                AgilityHandler.delayFade(c, "CRAWL", 1245,9526, 0, "",
                        "", 1);
                break;
            case 57592://leave dragons nest

                AgilityHandler.delayFade(c, "CRAWL", 1289,3135, 0, "",
                        "", 1);
                break;
            case 57631: // Gemstone crab cave crawl
            {
                if (GemstoneCrabNPC.isActiveCrabBurrowing()) {
                    c.sendMessage("The gemstone crab is burrowing. Wait for it to surface.");
                    return;
                }

                final Position destination = GemstoneCrabNPC.getActiveCrabTile();
                if (destination == null) {
                    c.sendMessage("The gemstone crab is nowhere to be found.");
                    return;
                }

                c.getPA().sendScreenFade("", 1, 2);
                c.startAnimation(CRAWL_EMOTE);

                TaskManager.submit(2, () -> {
                    if (c == null || c.isDisconnected()) {
                        return;
                    }
                    // The crab tile is size-5, so land on a walkable tile next to it.

                    c.moveTo(destination);
                });
                return;
            }

            case 29150:

                c.sendMessage("You switch spellbook to normal magic.");
                c.setSidebarInterface(6, 938);
                c.playerMagicBook = 0;
                c.autocasting = false;
                c.autocastId = -1;
                c.getPA().resetAutocast();
                break;
            case 29241:
                if (c.specRestore > 0) {
                    int seconds = ((int) Math.floor(c.specRestore * 0.6));
                    c.sendMessage("You have to wait another " + seconds + " seconds to use this altar.");
                    return;
                }
                c.startAnimation(645);
                c.specRestore = 120;
                if (c.getHealth().getStatus() == HealthStatus.POISON || c.getHealth().getStatus() == HealthStatus.VENOM) {
                    System.out.println("All health status has been restored.");
                }
                c.healEverything();
                c.getPA().sendSound(169);
                c.sendMessage("You feel rejuvenated.");
                break;

            case 6150:
                if (c.getItems().playerHasItem(barType[0])) {
                    c.getSmithingInt().showSmithInterface(barType[0]);
                } else if (c.getItems().playerHasItem(barType[1])) {
                    c.getSmithingInt().showSmithInterface(barType[1]);
                } else if (c.getItems().playerHasItem(barType[2])) {
                    c.getSmithingInt().showSmithInterface(barType[2]);
                } else if (c.getItems().playerHasItem(barType[3])) {
                    c.getSmithingInt().showSmithInterface(barType[3]);
                } else if (c.getItems().playerHasItem(barType[4])) {
                    c.getSmithingInt().showSmithInterface(barType[4]);
                } else if (c.getItems().playerHasItem(barType[5])) {
                    c.getSmithingInt().showSmithInterface(barType[5]);
                } else {
                    c.sendMessage("You don't have any bars.");
                }
                break;
            case 11846:
                    if (c.getY() > 5175) {
                        Highpkarena.addPlayer(c);
                    } else {
                        Highpkarena.removePlayer(c, false);
                    }

                break;
            case 2996:
                new VoteChest().roll(c);
                break;
            case 34660:
            case 34662:
                if (c.getItems().playerHasItem(23083, 1)) {
                    new KonarChest().roll(c);
                    return;
                } else {
                    c.getDH().sendStatement("@red@You need a Konar slayer key to open this.");
                    c.nextChat = -1;
                }
                break;
//            case 12768:
//                c.objectDistance = 3;
//                c.sendMessage("@blu@Use @red@::mbox @blu@to see possible rewards!");
//                if (c.getItems().freeSlots() < 3) {
//                    c.getDH().sendStatement("@red@You need at least 3 free slot to open this.");
//                    return;
//                }
//                if (c.getItems().playerHasItem(Hespori.KEY, 1)) {
//                    new HesporiChest().roll(c);
//                    c.getEventCalendar().progress(EventChallenge.OPEN_X_HESPORI_CHESTS);
//                    return;
//                }
//                c.getDH().sendStatement("@red@You need a Hespori key to open this.");
//                break;
            case 11845:

                    if (c.getY() < 5169) {
                        Highpkarena.removePlayer(c, false);
                    }


                break;

            case 10068:
                if (c.getZulrahEvent().isStarting()) {
                    c.sendMessage("Your Zulrah instance is about to start.");
                } else if (c.getZulrahEvent().isActive()) {
                    c.getDH().sendStatement("It seems that a zulrah instance for you is already created.", "If you think this is wrong then please re-log.");
                    c.nextChat = -1;
                } else {
                    c.getZulrahEvent().initialize();
                }
                break;
            case 12941:
                PlayerAssistant.refreshSpecialAndHealth(c);
                break;
            case 40387:
                c.getPA().movePlayer(3126, 3833);
                break;
            case 31556:
                c.getPA().movePlayer(3246, 10215);
                break;
            case 43868:
                c.getPA().movePlayer(3126, 3833);
                break;
            case 31555:
                c.getPA().movePlayer(3217, 10058, 0);
                break;
            case 31558://lower stairs
                c.getPA().movePlayer(3075, 3653, 0);
                break;
            case 31624:

                for (int skill = 0; skill < c.playerLevel.length; skill++) {
                    if (skill == 3)
                        continue;
                    if (c.playerLevel[skill] < c.getLevelForXP(c.playerXP[skill])) {
                        c.playerLevel[skill] += 8 + (c.getLevelForXP(c.playerXP[skill]));
                        if (SkillcapePerks.PRAYER.isWearing(c) || SkillcapePerks.isWearingMaxCape(c))
                            c.playerLevel[skill] += 5;
                        if (c.playerLevel[skill] > c.getLevelForXP(c.playerXP[skill])) {
                            c.playerLevel[skill] = c.getLevelForXP(c.playerXP[skill]);
                        }
                        if (Boundary.isIn(c, Boundary.DEMONIC_RUINS_BOUNDARY)) {
                            c.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.DEMONIC_RUINS);
                        }
                        c.getPA().refreshSkill(skill);
                        c.getPA().setSkillLevel(skill, c.playerLevel[skill], c.playerXP[skill]);
                    }
                }
                c.lastHealChest = System.currentTimeMillis();
                c.getPotions().doAllDivine();
                c.healEverything();
                c.getDH().sendItemStatement("Restored your HP, Prayer, Run Energy, Spec, and Divine Boosts!", 23685);
                c.nextChat = -1;

                break;
            case 40388:
                c.moveTo(new Position(3385, 10052, 0));
                break;
            case 40389:
                c.moveTo(new Position(3259, 3663, 0));
                break;
            case 40390:
                c.moveTo(new Position(3405, 10145, 0));
                break;
            case 40391:
                c.moveTo(new Position(3294, 3749, 0));
                break;
            case 39651:
            case 23709:
                long time;
                time = 20_000L;
                if (System.currentTimeMillis() - c.lastHealChest < time) {
                    c.sendMessage("You may only use this chest every 20 seconds including after login.");
                    return;
                }
                for (int skill = 0; skill < c.playerLevel.length; skill++) {
                    if (skill == 3)
                        continue;
                    if (c.playerLevel[skill] < c.getLevelForXP(c.playerXP[skill])) {
                        c.playerLevel[skill] += 8 + (c.getLevelForXP(c.playerXP[skill]));
                        if (SkillcapePerks.PRAYER.isWearing(c) || SkillcapePerks.isWearingMaxCape(c))
                            c.playerLevel[skill] += 5;
                        if (c.playerLevel[skill] > c.getLevelForXP(c.playerXP[skill])) {
                            c.playerLevel[skill] = c.getLevelForXP(c.playerXP[skill]);
                        }
                        if (Boundary.isIn(c, Boundary.DEMONIC_RUINS_BOUNDARY)) {
                            c.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.DEMONIC_RUINS);
                        }
                        c.getPA().refreshSkill(skill);
                        c.getPA().setSkillLevel(skill, c.playerLevel[skill], c.playerXP[skill]);
                    }
                }
                c.startAnimation(Animation.PRAY);
                c.lastHealChest = System.currentTimeMillis();
                c.getPA().sendSound(169);
                c.healEverything();
                c.getDH().sendItemStatement("Restored your HP, Prayer, Run Energy, and Spec", 4049);
                c.nextChat = -1;
                break;
            case 7811:
                if (!c.getPosition().inClanWarsSafe()) {
                    return;
                }
                c.getShops().openShop(116);
                break;
            case 1206:
                if (Hespori.ENOUGH_BURNED) {
                    c.sendMessage("Enough essence has already been burned!");
                    return;
                }
                c.facePosition(obX, obY);
/*				if (c.getLevelForXP(c.playerXP[19]) < 50) {
					c.sendMessage("You need a Farming level of 50 to pick these.");
					return;
				}*/
                if (c.getItems().freeSlots() < 1) {
                    c.sendMessage("You have ran out of inventory space.");
                    return;
                }
                c.startAnimation(827);
                c.getItems().addItem(9017, 1);


                c.getPA().addSkillXPMultiplied(10, 19, true);
                break;

            case 23609:
                c.getPA().movePlayer(3507, 9494, 0);
                break;


            case 23115:// from bobs
                c.getPA().spellTeleport(1644, 3673, 0, false);
                break;
            case 10251:
                c.getPA().spellTeleport(2525, 4776, 0, false);
                break;
            case 26756:
                break;

            case 27057:
                Overseer.handleBludgeon(c);
                break;

            case 14918:
                if (c.absY > 3808) {
                    AgilityHandler.delayEmote(c, "JUMP", 3201, 3807, 0, 2);
                } else {
                    AgilityHandler.delayEmote(c, "JUMP", 3201, 3810, 0, 2);
                }
                break;

            case 29728:
                if (c.absY > 3508) {
                    AgilityHandler.delayEmote(c, "JUMP", 1722, 3507, 0, 2);
                } else {
                    AgilityHandler.delayEmote(c, "JUMP", 1722, 3512, 0, 2);
                }
                break;

            case 28893:
                if (c.playerLevel[16] < 54) {
                    c.sendMessage("You need an Agility level of 54 to pass this.");
                    return;
                }
                if (c.absY > 10064) {
                    AgilityHandler.delayEmote(c, "JUMP", 1610, 10062, 0, 2);
                } else {
                    AgilityHandler.delayEmote(c, "JUMP", 1613, 10069, 0, 2);
                }
                break;

            case 27987: // scorpia
                if (c.absX == 1774) {
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 1769, 3849, 0, 2);
                } else {
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 1774, 3849, 0, 2);
                }
                break;

            case 27988: // scorpia
                if (c.absX == 1774) {
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 1769, 3849, 0, 2);
                } else {
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 1774, 3849, 0, 2);
                }
                break;

            case 27985:
                if (c.absY > 3872) {
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 1761, 3871, 0, 2);
                } else {
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 1761, 3874, 0, 2);
                }
                break;

            case 27984:
                if (c.absY > 3872) {
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 1761, 3871, 0, 2);
                } else {
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 1761, 3874, 0, 2);
                }
                break;

            case 29730:
                if (c.absX > 1604) {
                    AgilityHandler.delayEmote(c, "JUMP", 1603, 3571, 0, 2);
                } else {
                    AgilityHandler.delayEmote(c, "JUMP", 1607, 3571, 0, 2);
                }
                break;

            case 25014:
                if (Boundary.isIn(c, Boundary.PURO_PURO)) {
                    c.getPA().startTeleport(2525, 2916, 0, "puropuro", false);
                } else {
                    c.getPA().startTeleport(2592, 4321, 0, "puropuro", false);
                }
                break;

            case 4154:// lizexit
                c.getPA().movePlayer(1465, 3687, 0);
                break;
            case 4311:// Mining Guild Entrance
                if (c.absY == 3697) {
                    c.getPA().movePlayer(2681, 3698, 0);
                } else if (c.absY == 3698) {
                    c.getPA().movePlayer(2682, 3697, 0);
                }
                break;
            case 30366:// Mining Guild Entrance
                if (c.absX == 3043 && c.absY == 9730) {
                    if (c.playerLevel[Player.playerMining] >= 60) {
                        c.getPA().movePlayer(3043, 9729, 0);
                    } else {
                        c.sendMessage("You must have a mining level of 60 to enter.");
                    }
                } else if (c.absX == 3043 && c.absY == 9729) {
                    c.getPA().movePlayer(3043, 9730, 0);
                }
                break;

            case 30365:// Mining Guild Entrance
                if (c.absX == 3019 && c.absY == 9733) {
                    if (c.playerLevel[Player.playerMining] >= 60) {
                        c.getPA().movePlayer(3019, 9732, 0);
                    } else {
                        c.sendMessage("You must have a mining level of 60 to enter.");
                    }
                } else if (c.absX == 3019 && c.absY == 9732) {
                    c.getPA().movePlayer(3019, 9733, 0);
                }
                break;

            case 8356:
                c.getDH().sendDialogues(55874, 2200);
                break;

            case 21597:
            case 21598:
            case 21599:
                c.getPA().movePlayer(2415, 3827, 0);
                break;

            case 11470:
                if (c.absY == 3357) {
                    c.getPA().movePlayer(3109, 3358, 0);
                } else if (c.absY == 3368) {
                    c.getPA().movePlayer(3106, 3369, 0);
                } else if (c.absY == 3364) {
                    c.getPA().movePlayer(3103, 3363, 0);
                }
                break;
            case 21505:
            case 21507:
                if (c.absX == 2328) {
                    c.getPA().movePlayer(2329, 3804, 0);
                } else if (c.absX == 2329) {
                    c.getPA().movePlayer(2328, 3804, 0);
                }
                break;
//            case 36556:
//                if (Boundary.isIn(c, Boundary.ONYX_ZONE)) {
//                    if ((!c.getSlayer().getTask().isPresent() || !c.getSlayer().getTask().get().getPrimaryName().contains("crystalline")) && !c.getItems().playerHasItem(23951)) {
//                        c.sendMessage("@red@You must have a crystalline task to go in this cave.");
//                        c.getPA().closeAllWindows();
//                        return;
//                    }
//                    c.getPA().movePlayer(3225, 12445, 12);
//                } else {
//                    c.start(new CrystalCaveEntryDialogue(c));
//                }
//                break;
            case 36691:
                c.objectDistance = 3;
                c.getPA().movePlayer(3271, 6051, 0);
                break;
            case 36692:
                c.objectDistance = 3;
                c.getPA().movePlayer(3216, 12441, c.getPosition().getHeight());
                break;
            case 36693:
                c.objectDistance = 3;
                c.getPA().movePlayer(3222, 12441, c.getPosition().getHeight());
                break;
            case 36694:
                c.objectDistance = 3;
                c.getPA().movePlayer(3232, 12420, c.getPosition().getHeight());
                break;
            case 36695:
                c.objectDistance = 3;
                c.getPA().movePlayer(3242, 12420, c.getPosition().getHeight());
                break;
            case 1568:
            case 1569:// edge dung
                if (c.absX == 3075 || c.absX == 3076) {
                    if (c.absY == 3868) {
                        c.getPA().walkTo(0, -1);
                    } else if (c.absY == 3867) {
                        c.getPA().walkTo(0, +1);
                    }
                }
                if (c.absX == 3145) {//edge dung
                    c.getPA().walkTo(+1, 0);
                } else if (c.absX == 3146) {//edge dung
                    c.getPA().walkTo(-1, 0);
                }
                if (c.absX == 3103) {//edge dung
                    c.getPA().walkTo(+1, 0);
                } else if (c.absX == 3104) {//edge dung
                    c.getPA().walkTo(-1, 0);
                }
                if (c.absX == 3022) {//wildy dung
                    c.getPA().walkTo(+1, 0);
                } else if (c.absX == 3023) {//wildy dung
                    c.getPA().walkTo(-1, 0);
                }
                if (c.absX == 3040) {//wildy dung
                    c.getPA().walkTo(+1, 0);
                } else if (c.absX == 3041) {//wildy dung
                    c.getPA().walkTo(-1, 0);
                }
                if (c.absX == 3044) {//wildy dung
                    c.getPA().walkTo(+1, 0);
                } else if (c.absX == 3045) {//wildy dung
                    c.getPA().walkTo(-1, 0);
                }
                if (c.absX == 3103) {//edge dung
                    c.getPA().walkTo(+1, 0);
                } else if (c.absX == 3104) {//edge dung
                    c.getPA().walkTo(-1, 0);
                }
                if (c.absY == 9944 || c.absY == 9943) {//edge dung
                    c.getPA().movePlayer(3106, 9945, 0);
                } else if (c.absY == 9945 || c.absY == 9946) {//edge dung
                    c.getPA().movePlayer(3106, 9944, 0);
                }
                break;

            case 14910:
                if (c.absY >= 3289) {
                    if (c.playerLevel[Skill.CRAFTING.getId()] < 40) {
                        c.sendMessage("You need 40 crafting to enter the crafting guild.");
                        return;
                    }
                    openDoorAndStep(c, objectType, obX, obY, c.heightLevel, 0, 3, -1);
                } else if (c.absY == 3288) {
                    openDoorAndStep(c, objectType, obX, obY, c.heightLevel, 0, 3, 1);
                }
                break;

//            case 1727:
//            case 1728:
//                if (c.absY == 3856 || c.absY == 3857) {
//                    if (c.absX == 3071) {
//                        c.getPA().walkTo(+1, 0);
//                    } else if (c.absX == 3072) {
//                        c.getPA().walkTo(-1, 0);
//                    }
//                }
//                if (c.absX == 3202 || c.absX == 3201) {
//                    if (c.absY == 3856) {
//                        c.getPA().walkTo(0, -1);
//                    } else {
//                        c.getPA().walkTo(0, +1);
//                    }
//                }
//                if (c.absY == 3903) {
//                    c.getPA().walkTo(0, +1);
//                } else if (c.absY == 3904) {
//                    c.getPA().walkTo(0, -1);
//                }
//                if (c.absY == 3895) {
//                    c.getPA().walkTo(0, +1);
//                } else if (c.absY == 3896) {
//                    c.getPA().walkTo(0, -1);
//                }
//                if (c.absY == 9917) {
//                    c.getPA().walkTo(0, +1);
//                } else if (c.absY == 9918) {
//                    c.getPA().walkTo(0, -1);
//                }
///*				if (c.absY == 3856) {
//					c.getPA().walkTo(0, -1);
//				} else if (c.absY == 3855) {
//					c.getPA().walkTo(0, +1);
//				}*/
//                if (c.absY == 3182) {
//                    c.getPA().walkTo(+1, 0);
//                } else if (c.absY == 3183) {
//                    c.getPA().walkTo(-1, 0);
//                }
//                if (c.absX == 3008) {
//                    c.getPA().walkTo(-1, 0);
//                } else if (c.absX == 3007) {
//                    c.getPA().walkTo(+1, 0);
//                }
//                break;

            case 10439:
            case 7814:
                PlayerAssistant.refreshHealthWithoutPenalty(c);
                break;
            case 2670:
                if (!c.getItems().playerHasItem(1925) || !c.getItems().playerHasItem(946)) {
                    c.sendMessage("You must have an empty bucket and a knife to do this.");
                    return;
                }
                c.getItems().deleteItem(1925, 1);
                c.getItems().addItem(1929, 1);
                c.sendMessage("You cut the cactus and pour some water into the bucket.");
                c.getDiaryManager().getDesertDiary().progress(DesertDiaryEntry.CUT_CACTUS);
                break;
            // Carts Start
            case 7029:
                TrainCart.handleInteraction(c);
                break;
            case 28837:
                c.getDH().sendDialogues(193193, -1);
                break;
            // Carts End
            case 10321:
                c.getPA().spellTeleport(1752, 5232, 0, false);
                c.sendMessage("Welcome to the Giant Mole cave, try your luck for a granite maul.");
                break;
            case 1294:
                c.getDH().tree = "stronghold";
                c.getDH().sendDialogues(65, -1);
                break;

            case 1293:
                c.getDH().tree = "village";
                c.getDH().sendDialogues(65, -1);
                break;

            case 1295:
                c.getDH().tree = "grand_exchange";
                c.getDH().sendDialogues(65, -1);
                break;
            case 534:
             c.getPA().movePlayer(2412,3060, 0);
                break;
            case 30176:
                AgilityHandler.delayFade(c, "CRAWL", 2404, 9415, 0, "You crawl into the smoke dungeon...",
                        "", 3);

                break;
                //2404, 9415
            case 2073:
                c.getItems().addItem(1963, 1);
                c.getDiaryManager().getKaramjaDiary().progress(KaramjaDiaryEntry.PICK_BANANAS);
                break;

            case 20877:
                AgilityHandler.delayFade(c, "CRAWL", 2712, 9564, 0, "You crawl into the entrance.",
                        "and you end up in a dungeon.", 3);
                break;
            case 20878:
                AgilityHandler.delayFade(c, "CRAWL", 1571, 3659, 0, "You crawl into the entrance.",
                        "and you end up in a dungeon.", 3);
                break;
            case 16675:
                AgilityHandler.delayEmote(c, "CLIMB_UP", 2445, 3416, 1, 2);
                break;
            case 16677:
                AgilityHandler.delayEmote(c, "CLIMB_UP", 2445, 3416, 0, 2);
                break;

            // Pirate's Cove / Lunar Isle ship ladders & gangplanks
            case 1690: // Pirate's Cove gangplank
                AgilityHandler.delayEmote(c, "CLIMB_UP", 2213, 3796, 0, 2);
                break;
            case 16959:
                if (obX == 2127 && obY == 3893) {
                    // Lunar Isle ladder
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2128, 3893, 2, 2);
                } else {
                    // Pirate's Cove ladder
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2214, 3800, 2, 2);
                }
                break;
            case 16960:
                if (obX == 2118 && obY == 3894) {
                    // Lunar Isle ladder
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2118, 3893, 1, 2);
                }
                break;
            case 16961:
                if (obX == 2127 && obY == 3893) {
                    // Lunar Isle
                    c.getPA().movePlayer(2126, 3893, 1);
                } else {
                    // Pirate's Cove
                    c.getPA().movePlayer(2214, 3802, 1);
                }
                break;
            case 16962:
                if (obX == 2118 && obY == 3894) {
                    // Lunar Isle
                    c.getPA().movePlayer(2118, 3895, 0);
                } else {
                    // Pirate's Cove
                    c.getPA().movePlayer(2213, 3794, 0);
                }
                break;

            case 6434:
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3085,9672, 0, 2);
                break;
            case 6439: // Rope exit from Smoke Dungeon
                c.smokeDungeonTimer = 0;
                AgilityHandler.delayEmote(c, "CLIMB_UP", 3309, 2960, 0, 2);
                break;

            case 11441:
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 2856, 9570, 0, 2);
                break;

            case 18969:
                AgilityHandler.delayEmote(c, "CLIMB_UP", 2857, 3167, 0, 2);
                break;

            case 11835:
                AgilityHandler.delayFade(c, "CRAWL", 2480, 5175, 0, "You crawl into the entrance.",
                        "and you end up in Tzhaar City.", 3);
                break;
            case 11836:
                AgilityHandler.delayFade(c, "CRAWL", 1212, 3540, 0, "You crawl into the entrance.",
                        "and you end up back on Mt. Quidamortem.", 3);
                break;

            case 155:
            case 156:
                AgilityHandler.delayEmote(c, "BALANCE", 3096, 3359, 0, 2);
                break;
            case 160:
                AgilityHandler.delayEmote(c, 2140, 3098, 3357, 0, 2);
                break;

            case 23568:
                c.getPA().movePlayer(2704, 3205, 0);
                break;

            case 23569:
                c.getPA().movePlayer(2709, 3209, 0);
                break;

            case 17068:
                if (c.playerLevel[Player.playerAgility] < 8 || c.playerLevel[Player.playerStrength] < 19
                        || c.playerLevel[Player.playerRanged] < 37) {
                    c.sendMessage(
                            "You need an agility level of 8, strength level of 19 and ranged level of 37 to do this.");
                    return;
                }
                AgilityHandler.delayEmote(c, "JUMP", 3253, 3180, 0, 2);
                c.getDiaryManager().getLumbridgeDraynorDiary().progress(LumbridgeDraynorDiaryEntry.RIVER_LUM_SHORTCUT);
                break;

            case 16465:
                if (!c.getDiaryManager().getDesertDiary().hasCompletedSome("ELITE")) {
                    c.sendMessage("You must have completed all tasks in the desert diary to do this.");
                    return;
                }
                if (c.playerLevel[Player.playerAgility] < 82) {
                    c.sendMessage("You need an agility level of at least 82 to squeeze through here.");
                    return;
                }
                c.sendMessage("You squeeze through the crevice.");
                if (c.absX == 3506 && c.absY == 9505)
                    c.getPA().movePlayer(3500, 9510, 2);
                else if (c.absX == 3500 && c.absY == 9510)
                    c.getPA().movePlayer(3506, 9505, 2);
                break;
            case 56230:
                if (obX == 3204 && obY == 3207)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", c.absX, c.absY, 1, 2);
                else if (obX == 3019 && obY == 9738)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3019, 3337, 0, 2);
                break;
            case 56231:
                if (obX == 3205 && obY == 3208)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", c.absX, c.absY, 1, 2);
                else if (obX == 3019 && obY == 9738)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3019, 3337, 0, 2);
                break;
            case 4458: // climb up 1 floor
                AgilityHandler.delayEmote(c, "CLIMB_UP", c.getX(), c.getY(), c.getHeight() + 1, 2);
                break;
            case 56233: // climb up or down choice
            case 56232:
                c.start(new DialogueBuilder(c).option(
                        new DialogueOption("Climb up", p ->
                                AgilityHandler.delayEmote(p, "CLIMB_UP", p.getX(), p.getY(), p.getHeight() + 1, 2)),
                        new DialogueOption("Climb down", p ->
                                AgilityHandler.delayEmote(p, "CLIMB_DOWN", p.getX(), p.getY(), p.getHeight() - 1, 2))
                ));
                break;
            case 56299: // climb down 1 floor
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", c.getX(), c.getY(), c.getHeight() - 1, 2);
                break;
            case 17385:
                if (obX == 3019 && obY == 9740)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3019, 3341, 0, 2);
                else if (obX == 3019 && obY == 9738)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3019, 3337, 0, 2);
                else if (obX == 3020 && obY == 9739)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3021, 3339, 0, 2);
                else if (obX == 3018 && obY == 9739)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3017, 3339, 0, 2);
                else if (obX == 2884 && obY == 9797)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2884, 3396, 0, 2);
                else if (obX == 3209 && obY == 9616)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3210, 3216, 0, 2);
                else if (obX == 3008 && obY == 9550)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3009, 3150, 0, 2);
                else if (obX == 2842 && obY == 9824)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2842, 3425, 0, 2);
                else if (obX == 3096 && obY == 9876)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3096, 3468, 0, 2);
                else if (obX == 3005 && obY == 10363)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", obX, obY - 6400, 0, 2);
                else if (obX == 2547 && obY == 9951)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2548, 3551, 0, 2);
                else if (obX == 3088 && obY == 9971)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", obX, obY - 6400, 0, 2);
                else if (obX == 2562 && obY == 9756)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2563, 3356, 0, 2);
                else if (obX == 2632 && obY == 9694)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2631, 3294, 0, 2);
                else if (obX == 3097 && obY == 9867)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3096, 3468, 0, 2);
                else if (obX == 3084 && obY == 9672)
             AgilityHandler.delayEmote(c, "CLIMB_UP", 3085,3272,0, 2);
                else if (obX == 3405 && obY == 9907)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3405,5606,0, 2);
                else if (obX == 2939 && obY == 9657)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 2925, 3259, 0, 2);
                else
                    c.sendMessage("This ladder does not seem to lead anywhere... Odd!");
                break;
            case 2147:
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3104, 9576, 0, 2);
                break;
            case 2148:
                AgilityHandler.delayEmote(c, "CLIMB_UP", 3105, 3162, 0, 2);
                break;
            case 11668:
            case 1579:
                if (obX == 3097 && obY == 3468)
               AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3097, 9868, 0, 2);
                else
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3405,9906, 0, 2);
                break;

            case 33318:
                c.start(new FireOfDestructionDialogue(c, -1));
                break;
            case 25938:
            case 11794:
                if (Boundary.isIn(c, Boundary.EDGEVILLE_EXTENDED)) {
                    AgilityHandler.delayEmote(c, "CLIMB_UP", c.absX, c.absY, 1, 2);
                }
                break;
            case 25939:
            case 11795:
                if (Boundary.isIn(c, Boundary.EDGEVILLE_EXTENDED)) {
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", c.absX, c.absY, 0, 2);
                }
                break;

            case 27785:
                c.getDH().sendDialogues(70300, -1);
                break;

            case 30266:
                if (c.usedFc == true) {
                    c.getPA().movePlayer(2495, 5174, 0);
                } else if (c.getItems().playerHasItem(6570, 1)) {

                    c.usedFc = true;
                    c.getPA().movePlayer(2495, 5174, 0);
                } else {
                    c.sendMessage("@red@You must be wearing your Fire cape at least once to pass here.");
                    return;
                }
                break;
            case 3443:
                c.getPA().movePlayer(3421,3485, 0);
                break;
            case 3432:
                c.getPA().movePlayer(3440,9887, 0);
                break;
            case 28894:
            case 28895:
            case 28898:
            case 28897:
            case 28896: // catacomb exits
                c.getPA().movePlayer(Configuration.START_LOCATION_X, Configuration.START_LOCATION_Y, 0);
                c.sendMessage("You return to the statue.");
                break;
            case 882:
                c.getPA().movePlayer(2885, 5292, 2);
                c.sendMessage("Welcome to the Godwars Dungeon!.");
                break;
            case 27777:
                c.getPA().movePlayer(1781, 3412, 0);
                c.sendMessage("Welcome to the CrabClaw Isle, try your luck for a tentacle or Trident of the Seas!.");
                break;

            case 3832:
                c.getPA().movePlayer(3510, 9496, 2);
                break;

            case 4031:
                // Entering the desert (south) requires and consumes a Shantay pass.
                // Leaving north is free.
                if (c.absY == 3117) {
                    if (!c.getItems().playerHasItem(Items.SHANTAY_PASS)) {
                        c.sendMessage("You need a Shantay pass to go through the gate.");
                        break;
                    }
                    c.getItems().deleteItem(Items.SHANTAY_PASS, 1);
                    if (EquipmentSet.DESERT_ROBES.isWearing(c)) {
                        c.getDiaryManager().getDesertDiary().progress(DesertDiaryEntry.PASS_GATE_ROBES);
                    } else {
                        c.getDiaryManager().getDesertDiary().progress(DesertDiaryEntry.PASS_GATE);
                    }
                    c.getAgilityHandler().move(c, c.absX, c.absY-2 , AgilityHandler.WALK_THROUGH, -1);

                  //  c.getPA().movePlayer(c.absX, 3115);
                } else {
                    c.getAgilityHandler().move(c, c.absX, c.absY+2 , AgilityHandler.WALK_THROUGH, -1);
                 //   c.getPA().movePlayer(c.absX, 3117);
                }
                break;

            case 7122:
                if (c.absX == 2564 && c.absY == 3310)
                    c.getPA().movePlayer(2563, 3310);
                else if (c.absX == 2563 && c.absY == 3310)
                    c.getPA().movePlayer(2564, 3310);
                break;

            case 24958:
                if (c.playerLevel[Skill.COOKING.getId()] < 32) {
                    if (c.absX == 3143 && c.absY == 3443)
                        c.getPA().movePlayer(3143, 3444);
                    else if (c.absX == 3143 && c.absY == 3444)
                        c.getPA().movePlayer(3143, 3443);
                } else {
                    c.sendMessage("You must have completed all easy tasks in the varrock diary to enter.");
                    return;
                }
                break;

            case 10045:
                if (c.getDiaryManager().getVarrockDiary().hasCompleted("EASY")) {
                    if (c.absX == 3143 && c.absY == 3452)
                        c.getPA().movePlayer(3144, 3452);
                    else if (c.absX == 3144 && c.absY == 3452)
                        c.getPA().movePlayer(3143, 3452);
                } else {
                    c.sendMessage("You must have completed all easy tasks in the varrock diary to enter.");
                    return;
                }
                break;

            case 11780:
                if (c.getDiaryManager().getVarrockDiary().hasCompleted("HARD")) {
                    if (c.absX == 3255)
                        c.getPA().movePlayer(3256, c.absY);
                    else
                        c.getPA().movePlayer(3255, c.absY);
                } else {
                    c.sendMessage("You must have completed all hard tasks in the varrock diary to enter.");
                    return;
                }
                break;
            case 17384:
                if(obX == 2892 && obY == 3507)
                AgilityHandler.delayEmote(c, "CLIMB_DOWN", 2892, 9907, 0, 2);
                break;

            case 17387:

                if(obX == 3574 && obY == 3526)
                AgilityHandler.delayEmote(c, "CLIMB_UP", 3574, 3525, 0, 2);
                else  if(obX == 3019 && obY == 9850)
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3017, 3450, 0, 2);
                else
                AgilityHandler.delayEmote(c, "CLIMB_UP", 2893,3507, 0, 2);
                break;


            case 1805://champions guild door

                    c.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.CHAMPIONS_GUILD);
                c.getPA().object(1805, obX, obY-1, 0, 0);
                c.getPA().object(-1, obX, obY, 0, 0);
                if(c.absY <=obY)
                    c.getAgilityHandler().move(c, 0, 1, 819, -1);
                else
                    c.getAgilityHandler().move(c, 0, -1, 819, -1);

                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (c.isDisconnected()) {
                            container.stop();
                            return;
                        }
                        c.getPA().object(1805, obX, obY, 3, 0);
                        c.getPA().object(-1, obX, obY-1, 0, 0);
                        container.stop();
                    }

                    @Override
                    public void onStopped() {

                    }
                }, 3);

                break;

                //note doors that player walks in left/right are ALWAYS ORIGINALLY face 0 and their REPLACEMENT is always
            //at obX-1,obY with face 1 and SAME object ID
            case 2595://melzar maze door
                if (!c.getItems().playerHasItem(Items.MAZE_KEY, 1)) {
                    c.sendMessage("You need a maze key to get through here.");
                    return;
                }

                c.getPA().object(2595, obX-1, obY, 1, 0);
                c.getPA().object(-1, obX, obY, 0, 0);
                if(c.absX <obX)
                    c.getAgilityHandler().move(c, 1, 0, 819, -1);
                else
                    c.getAgilityHandler().move(c, -1, 0, 819, -1);

                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (c.isDisconnected()) {
                            container.stop();
                            return;
                        }
                        c.getPA().object(2595, obX, obY, 0, 0);
                        c.getPA().object(-1, obX-1, obY, 0, 0);
                        container.stop();
                    }

                    @Override
                    public void onStopped() {

                    }
                }, 3);

                break;
            case 2625://heroes guild door
            case 2624:
                if (!io.xeros.content.questing.heroes.HeroesQuest.canEnterGuild(c)) {
                    break;
                }

                c.getPA().object(2625, obX, obY-1, 1, 0);
                c.getPA().object(-1, obX, obY, 0, 0);
                c.getPA().object(-1, obX, obY, 0, 0);
                if(c.absX >= obX)
                    c.getAgilityHandler().move(c, -1,0, 819, -1);
                else
                    c.getAgilityHandler().move(c, 1,0, 819, -1);

                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (c.isDisconnected()) {
                            container.stop();
                            return;
                        }
                        c.getPA().object(2625, obX, obY, 0, 0);
                        c.getPA().object(2624, obX, obY, 0, 0);
                        c.getPA().object(-1, obX, obY-1, 0, 0);
                        container.stop();
                    }

                    @Override
                    public void onStopped() {

                    }
                }, 3);

                break;
            case 3786:
            case 3785:
                c.getPA().object(3786, 2917, 3629, 2, 0);
                c.getPA().object(3785, 2916, 3629, 0, 0);

                if(c.absY < obY)
                    c.getAgilityHandler().move(c, 0, 1, 819, -1);
                else
                    c.getAgilityHandler().move(c, 0, -1, 819, -1);

                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (c.isDisconnected()) {
                            container.stop();
                            return;
                        }
                        c.getPA().object(34463, 1248, 3723, 3, 0);
                        c.getPA().object(34464, 1249, 3723, 3, 0);
                        container.stop();
                    }

                    @Override
                    public void onStopped() {

                    }
                }, 3);
                break;
                //interesting..so all gates that are originally face 0 (as in closed)  AND the kind where you
            // move left to right or left to right the NORTH gate is face 3 and south gate is face 3 and you need to
            //                if(c.absX >= obX)
            //                    c.getAgilityHandler().move(c, 0, -1, 819, -1);
            //                else
            //                    c.getAgilityHandler().move(c, 0, 1, 819, -1);
            case 3783:
            case 3782:
                c.getPA().object(3783, 2897,3619, 1, 0);
                c.getPA().object(3782, 2897,3618, 3, 0);


                c.getPA().object(-1, obX ,obY, 1, 0);
                c.getPA().object(-1, obX ,obY, 3, 0);


                if(c.absX >= obX)
                    c.getAgilityHandler().move(c, -1, 0, 819, -1);
                else
                    c.getAgilityHandler().move(c, 1, 0, 819, -1);

                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        if (c.isDisconnected()) {
                            container.stop();
                            return;
                        }
                        c.getPA().object(3783, 2897, 3619, 3, 10);
                        c.getPA().object(3782, 2896, 3618, 2, 10);
                        c.getPA().object(-1, obX ,obY, 1, 0);
                        c.getPA().object(-1, obX ,obY, 3, 0);
                        container.stop();
                    }

                    @Override
                    public void onStopped() {

                    }
                }, 3);
                break;
            case 11797:
                c.getPA().movePlayer(3189, 3354, 1);
                break;
            case 11799:
                c.getPA().movePlayer(3189,3358, 0);
                break;
            case 538:
                c.getPA().movePlayer(2280, 10016, 0);
                break;


            case 6462: // Ice gate
            case 6461:
                c.getAgilityHandler().move(c, c.absX >= obX ? 2 : -2, 0 , AgilityHandler.SQUEEZE_THROUGH, -1);
                break;

            case 6456: // Ice ledge
                c.getPA().movePlayer(2855, c.absY, 1);
                break;

            case 6455: // Ice ledge (Bottom)
                if (c.absY >= 3804)
                    c.getPA().movePlayer(2837, 3803, 1);
                else
                    c.getPA().movePlayer(2837, 3805, 0);
                break;

            case 677:
                int z = 2;
                if (c.absX == 2974)
                    c.getPA().movePlayer(2970, 4384, z);
                else
                    c.getPA().movePlayer(2974, 4384, z);
                break;

            case 13641: // Teleportation Device
                c.getDH().sendDialogues(63, -1);
                break;
            case 26741:
            case 26742:
            case 26743:
            case 26744:
            case 26745:
            case 26746:
            case 26747:
            case 26748:
            case 26749:
                c.objectDistance = 13;
                c.objectXOffset = 13;
                c.objectYOffset = 13;
                ViewingOrb.clickObject(c);
                break;

            case 28900:
                DarkAltar.handleDarkTeleportInteraction(c);
                break;
            case 28925:
                DarkAltar.handlePortalInteraction(c);
                break;



            case 31925:
                c.getPA().startLeverTeleport(3828, 3893, 0);
                break;

            case 4577: // Lighthouse door
                if (c.getY() >= 3636)
                    c.getPA().movePlayer(2509, 3635, 0);
                else
                    c.getPA().movePlayer(2509, 3636, 0);
                break;

            case 13642: // Lectern
                c.getDH().sendDialogues(10, -1);
                break;

            case 8930:
                c.getPA().movePlayer(1975, 4409, 3);
                break;


            case 10193:
                c.getPA().movePlayer(2545, 10143, 0);
                break;

            case 10195:
                c.getPA().movePlayer(1809, 4405, 2);
                break;

            case 10196:
                c.getPA().movePlayer(1807, 4405, 3);
                break;

            case 10197:
                c.getPA().movePlayer(1823, 4404, 2);
                break;

            case 10198:
                c.getPA().movePlayer(1825, 4404, 3);
                break;

            case 10199:
                c.getPA().movePlayer(1834, 4388, 2);
                break;

            case 10200:
                c.getPA().movePlayer(1834, 4390, 3);
                break;

            case 10201:
                c.getPA().movePlayer(1811, 4394, 1);
                break;

            case 10202:
                c.getPA().movePlayer(1812, 4394, 2);
                break;

            case 10203:
                c.getPA().movePlayer(1799, 4386, 2);
                break;

            case 10204:
                c.getPA().movePlayer(1799, 4388, 1);
                break;

            case 10205:
                c.getPA().movePlayer(1796, 4382, 1);
                break;

            case 10206:
                c.getPA().movePlayer(1796, 4382, 2);
                break;

            case 10207:
                c.getPA().movePlayer(1800, 4369, 2);
                break;

            case 10208:
                c.getPA().movePlayer(1802, 4370, 1);
                break;

            case 10209:
                c.getPA().movePlayer(1827, 4362, 1);
                break;

            case 10210:
                c.getPA().movePlayer(1825, 4362, 2);
                break;

            case 10211:
                c.getPA().movePlayer(1863, 4373, 2);
                break;

            case 10212:
                c.getPA().movePlayer(1863, 4371, 1);
                break;

            case 10213:
                c.getPA().movePlayer(1864, 4389, 1);
                break;

            case 10214:
                c.getPA().movePlayer(1864, 4387, 2);
                break;

            case 10215:
                c.getPA().movePlayer(1890, 4407, 0);
                break;

            case 10216:
                c.getPA().movePlayer(1890, 4406, 1);
                break;

            case 10217:
                c.getPA().movePlayer(1957, 4373, 1);
                break;

            case 10218:
                c.getPA().movePlayer(1957, 4371, 0);
                break;

            case 10219:
                c.getPA().movePlayer(1824, 4379, 3);
                break;

            case 10220:
                c.getPA().movePlayer(1824, 4381, 2);
                break;

            case 10221:
                c.getPA().movePlayer(1838, 4375, 2);
                break;

            case 10222:
                c.getPA().movePlayer(1838, 4377, 3);
                break;

            case 10223:
                c.getPA().movePlayer(1850, 4386, 1);
                break;

            case 10224:
                c.getPA().movePlayer(1850, 4387, 2);
                break;

            case 10225:
                c.getPA().movePlayer(1932, 4378, 1);
                break;

            case 10226:
                c.getPA().movePlayer(1932, 4380, 2);
                break;

            case 10227:
                if (c.getX() == 1961 && c.getY() == 4392)
                    c.getPA().movePlayer(1961, 4392, 2);
                else
                    c.getPA().movePlayer(1932, 4377, 1);
                break;

            case 10228:
                c.getPA().movePlayer(1961, 4393, 3);
                break;

            case 10229:
                c.getPA().movePlayer(1912, 4367, 0);
                break;

            /**
             * Dagannoth king entrance
             */
            case 10230:
                if (c.getMode().isIronmanType()) {
                    c.getPA().movePlayer(2899, 4449, 4);
                } else {
                    c.getPA().movePlayer(2899, 4449, 0);
                }
                break;


            //
            case 26724:
                if (c.playerLevel[Skill.AGILITY.getId()] < 72) {
                    c.sendMessage("You need an agility level of 72 to cross over this mud slide.");
                    return;
                }
                if (c.getX() == 2427 && c.getY() == 9767) {
                    c.getPA().movePlayer(2427, 9762);
                } else if (c.getX() == 2427 && c.getY() == 9762) {
                    c.getPA().movePlayer(2427, 9767);
                }
                break;
            case 535:
                if (obX == 3722 && obY == 5798) {
                    if (c.getMode().isIronmanType()) {
                        c.getPA().movePlayer(3677, 5775, 4);
                    } else {
                        c.getPA().movePlayer(3677, 5775, 0);
                    }
                }
                break;

            case 536:
                if (obX == 3678 && obY == 5775) {
                    c.getPA().movePlayer(3723, 5798);
                }
                break;

            case 26720:
                if (obX == 2427 && obY == 9747) {
                    if (c.getX() == 2427 && c.getY() == 9748) {
                        c.getPA().movePlayer(2427, 9746);
                    } else if (c.getX() == 2427 && c.getY() == 9746) {
                        c.getPA().movePlayer(2427, 9748);
                    }
                } else if (obX == 2420 && obY == 9750) {
                    if (c.getX() == 2420 && c.getY() == 9751) {
                        c.getPA().movePlayer(2420, 9749);
                    } else if (c.getX() == 2420 && c.getY() == 9749) {
                        c.getPA().movePlayer(2420, 9751);
                    }
                } else if (obX == 2418 && obY == 9742) {
                    if (c.getX() == 2418 && c.getY() == 9741) {
                        c.getPA().movePlayer(2418, 9743);
                    } else if (c.getX() == 2418 && c.getY() == 9743) {
                        c.getPA().movePlayer(2418, 9741);
                    }
                } else if (obX == 2357 && obY == 9778) {
                    if (c.getX() == 2358 && c.getY() == 9778) {
                        c.getPA().movePlayer(2356, 9778);
                    } else if (c.getX() == 2356 && c.getY() == 9778) {
                        c.getPA().movePlayer(2358, 9778);
                    }
                } else if (obX == 2388 && obY == 9740) {
                    if (c.getX() == 2389 && c.getY() == 9740) {
                        c.getPA().movePlayer(2387, 9740);
                    } else if (c.getX() == 2387 && c.getY() == 9740) {
                        c.getPA().movePlayer(2389, 9740);
                    }
                } else if (obX == 2379 && obY == 9738) {
                    if (c.getX() == 2380 && c.getY() == 9738) {
                        c.getPA().movePlayer(2378, 9738);
                    } else if (c.getX() == 2378 && c.getY() == 9738) {
                        c.getPA().movePlayer(2380, 9738);
                    }
                }
                break;

            case 26721:
                if (obX == 2358 && obY == 9759) {
                    if (c.getX() == 2358 && c.getY() == 9758) {
                        c.getPA().movePlayer(2358, 9760);
                    } else if (c.getX() == 2358 && c.getY() == 9760) {
                        c.getPA().movePlayer(2358, 9758);
                    }
                }
                if (obX == 2380 && obY == 9750) {
                    if (c.getX() == 2381 && c.getY() == 9750) {
                        c.getPA().movePlayer(2379, 9750);
                    } else if (c.getX() == 2379 && c.getY() == 9750) {
                        c.getPA().movePlayer(2381, 9750);
                    }
                }
                break;

            case 154:
                if (obX == 2356 && obY == 9783) {
                    if (c.playerLevel[Skill.SLAYER.getId()] < 93) {
                        c.sendMessage("You need a slayer level of 93 to enter into this crevice.");
                        return;
                    }
                    c.getPA().movePlayer(3748, 5761, 0);
                }
                break;


            case 9706:
                if (obX == 3104 && obY == 3956) {
                    c.getPA().startLeverTeleport(3105, 3951, 0);
                }
                break;

            case 9707:
                if (obX == 3105 && obY == 3952) {
                    c.getPA().startLeverTeleport(3105, 3956, 0);
                }
                break;
            case 3610:
                if (obX == 3550 && obY == 9695) {
                    c.getPA().startTeleport(3565, 3308, 0, "modern", false);
                }
                break;

//            case 26504:
//                if (c.absX == 2909 && c.absY == 5265) {
//                    SaradominInstance instance = new SaradominInstance(c, Boundary.SARADOMIN_GODWARS);
//                    SaradominInstance.enter(c, instance);
////					c.getGodwars().enterBossRoom(God.SARADOMIN);
//                }
//                if (c.absX == 2907 && c.absY == 5265) {
//                    c.getPA().movePlayer(2909, 5265, 0);
//                    c.getInstance().dispose();
//                }
//                break;
            case 26504:
                if (c.absX == 2909 && c.absY == 5265) {
                    c.getGodwars().enterBossRoom(God.SARADOMIN);
                }
                if (c.absX == 2907 && c.absY == 5265) {
                    c.getPA().movePlayer(2909, 5265);
                    if (c.getInstance() != null) {
                        c.getInstance().dispose();
                    }
                }
                break;
            case 26505:
//                if (c.absX == 2925 && c.absY == 5333) {
//                    ZamorakInstance instance = new ZamorakInstance(c, Boundary.ZAMORAK_GODWARS);
//                    ZamorakInstance.enter(c, instance);
//                }
//                if (c.absX == 2925 && c.absY == 5331) {
//                    c.getPA().movePlayer(2925, 5333, 2);
//                    if (c.getInstance() != null) {
//                        c.getInstance().dispose();
//                    }
//                }
                if (c.absX == 2925 &&c.absY == 5333) {
                    c.getGodwars().enterBossRoom(God.ZAMORAK);
                }
                if (c.absX == 2925 &&c.absY == 5331) {
                    c.getPA().movePlayer(2925, 5333);
                    if (c.getInstance() != null) {
                        c.getInstance().dispose();
                    }
                }
                break;
            case 34318:
            if (c.getDeathStorage().isEmpty()) {
                c.getDH().sendNpcChat1(
                        "You have no items waiting for you.", 8208,
                        "Death");
                //player.getDH().sendNpcChat("You have no items waiting for you.");
            } else {
                c.getDeathInterface().drawInterface(false);
            }
            break;
            case 26503:
                if (c.absX == 2862 && c.absY == 5354) {
                    System.out.println("here?");
//                    BandosInstance instance = new BandosInstance(c, Boundary.BANDOS_GODWARS);
//                    BandosInstance.enter(c, instance);
				c.getGodwars().enterBossRoom(God.BANDOS);
                }
                if (c.absX == 2864 && c.absY == 5354) {
                    c.getPA().movePlayer(2862, 5354, 2);
                    if (c.getInstance() != null) {
                        c.getInstance().dispose();
                    }
                }
                break;

            case 21578: // Stairs up
            case 10:
                if (!c.getRights().isOrInherits(Right.EXTREME_DONATOR)) {
                    c.sendMessage("You must be an Cell Donor to enter the top floor.");
                    return;
                }
                if (c.heightLevel == 0) {
                    AgilityHandler.delayEmote(c, "CLIMB_UP", 3372, 9645, 1, 2);
                } else {
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3372, 9645, 0, 2);
                }
                break;
            case 26502:
                if (c.absX == 2839 && c.absY == 5294) {
					c.getGodwars().enterBossRoom(God.ARMADYL);
                }
                if (c.absX == 2839 && c.absY == 5296) {
                    c.getPA().movePlayer(2839, 5294, 2);
                    if (c.getInstance() != null) {
                        c.getInstance().dispose();
                    }
                }
                break;
            case 172:
            case 170:
                new CrystalChest().roll(c);
                break;

            case 4873:
                c.getPA().startLeverTeleport(3153, 3923, 0);
                c.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.WILDERNESS_LEVER);
                break;
            case 26761:
                // Transform lever 26761 -> 2421 for 5 seconds (same face/x/y), then restore
                if (!Server.getGlobalObjects().exists(2421, obX, obY, c.heightLevel)) {
                    Optional<WorldObject> leverObj = c.getRegionProvider().get(obX, obY)
                            .getWorldObject(26761, obX, obY, c.heightLevel);
                    if (leverObj.isPresent()) {
                        WorldObject lever = leverObj.get();
                        // 8 game ticks * 600ms ≈ 5 seconds
                        Server.getGlobalObjects().add(new GlobalObject(2421, obX, obY, lever.getHeight(),
                                lever.getFace(), lever.getType(), 8, 26761));
                    }
                }
                c.getPA().startLeverTeleport(3153, 3923, 0);
                c.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.WILDERNESS_LEVER);
                break;
            case 2492:
            case 15638:
            case 7479:
                c.getPA().startTeleport(3088, 3504, 0, "modern", false);
                break;


                            case 5167:

                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 3577, 9927, 0, 2);

                break;

            case 25824:
                c.facePosition(obX, obY);
                c.getDH().sendDialogues(40, -1);
                break;

            case 5097:
            case 21725:
                c.getPA().movePlayer(2636, 9510, 2);
                break;
            case 5098:
            case 21726:
                c.getPA().movePlayer(2636, 9517, 0);
                break;
            case 5094:
            case 21722:
                c.getPA().movePlayer(2643, 9594, 2);
                break;
            case 5096:
            case 21724:
                c.getPA().movePlayer(2649, 9591, 0);
                break;
            case 2320:
            case 23566:
                if (c.absY == 9964 || c.absY == 9963) {
                    c.getPA().movePlayer(3120, 9970, 0);
                } else if (c.absY == 9969 || c.absY == 9970) {
                    c.getPA().movePlayer(3120, 9963, 0);
                }
                break;
            case 26760:
                if (c.absX == 3184 && c.absY == 3945) {
                    c.getDH().sendDialogues(631, -1);
                } else if (c.absX == 3184 && c.absY == 3944) {
                    c.getPA().movePlayer(3184, 3945, 0);
                }
                break;
            case 19206:
                //	if (c.absX == 1502 && c.absY == 3838) {
                //	c.getDH().sendDialogues(63100, -1);
                //	} else if (c.absX == 1502 && c.absY == 3840) {
                //		c.getPA().movePlayer(1502, 3838, 0);
                //	}
                break;
            case 9326:
                if (c.playerLevel[16] < 62) {
                    c.sendMessage("You need an Agility level of 62 to pass this.");
                    return;
                }
                if (c.absX < 2769) {
                    c.getPA().movePlayer(2775, 10003, 0);
                } else {
                    c.getPA().movePlayer(2768, 10002, 0);
                }
                break;
            case 4496:
            case 4494:
                if (c.heightLevel == 2) {
                    c.getPA().movePlayer(3412, 3540, 1);
                } else if (c.heightLevel == 1) {
                    c.getPA().movePlayer(3418, 3540, 0);
                }
                break;
            case 9319:
                if (c.heightLevel == 0)
                    c.getPA().movePlayer(c.absX, c.absY, 1);
                else if (c.heightLevel == 1)
                    c.getPA().movePlayer(c.absX, c.absY, 2);
                break;

            case 9320:
                if (c.heightLevel == 1)
                    c.getPA().movePlayer(c.absX, c.absY, 0);
                else if (c.heightLevel == 2)
                    c.getPA().movePlayer(c.absX, c.absY, 1);
                break;
            case 4493:
                if (c.heightLevel == 0) {
                    c.getPA().movePlayer(c.absX - 5, c.absY, 1);
                } else if (c.heightLevel == 1) {
                    c.getPA().movePlayer(c.absX + 5, c.absY, 2);
                }
                break;

            case 4495:
                if (c.heightLevel == 1 && c.absY > 3538 && c.absY < 3543) {
                    c.getPA().movePlayer(c.absX + 5, c.absY, 2);
                } else {
                    c.sendMessage("I can't reach that!");
                }
                break;
            case 2623:
                if (c.absX == 2924 && c.absY == 9803) {
                    c.getPA().movePlayer(c.absX - 1, c.absY, 0);
                } else if (c.absX == 2923 && c.absY == 9803) {
                    c.getPA().movePlayer(c.absX + 1, c.absY, 0);
                }
                break;
            case 15653:
                if (c.absY == 3546) {
                    if (c.absX == 2877)
                        c.getPA().movePlayer(c.absX - 1, c.absY, 0);
                    else if (c.absX == 2876)
                        c.getPA().movePlayer(c.absX + 1, c.absY, 0);
                    c.facePosition(obX, obY);
                }
                break;

            case 18987: // Kbd ladder
                c.getPA().movePlayer(3069, 10255, 0);
                break;
            case 1817:
                c.getPA().startLeverTeleport(3067, 10253, 0);
                break;


            case 24303:
                c.getPA().movePlayer(2840, 3539, 1);
                break;
            case 16673:
                if (obX == 2898 && obY == 3428)
                    c.getPA().movePlayer(2898, 3428, 0);
                if (obX == 2896 && obY == 3513)
                    c.getPA().movePlayer(2896, 3512, 0);
                break;

            case 16671:
                if (obX == 3204 && obY == 3207)
                    c.getPA().movePlayer(3205,3209, 1);

                if (obX == 2839 && obY == 3537)
                    c.getPA().movePlayer(2840, 3539, 1);

                if (obX == 2898 && obY == 3428)
                    c.getPA().movePlayer(2898, 3427, 1);

                if (obX == 2895 && obY == 3513)
                    c.getPA().movePlayer(2897, 3513, 1);
                break;

            // Jewelery oven
            case 2643:
            case 14888:

                if (!c.getItems().playerHasItem(Items.RING_MOULD) && !c.getItems().playerHasItem(Items.AMULET_MOULD)
                        && !c.getItems().playerHasItem(Items.NECKLACE_MOULD)) {
                    if (c.getItems().playerHasItem(Items.BRACELET_MOULD)) {
                        BraceletMaking.craftBraceletDialogue(c);
                    }
                } else {
                    JewelryMaking.mouldInterface(c);
                }
                break;
//134 3108 3353 1 0
//135 3109 3353 1 0

//good prototype for walkingthrough doors that change the door if  you need to walk south or north
            case 134:
            case 135:
                c.getPA().object(134, 3108, 3354, 0, 0);
                c.getPA().object(135, 3109, 3354, 0, 0);
                c.getPA().object(-1, 3108, 3353, 0, 0);
                c.getPA().object(-1, 3109, 3353, 0, 0);
                if(c.absY <=obY)
                c.getAgilityHandler().move(c, 0, 1, 819, -1);
                else
                    c.getAgilityHandler().move(c, 0, -1, 819, -1);


                //c.getPA().object(-1, 2877, 3546, 3, 0);
                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
								if (c.isDisconnected()) {
									container.stop();
									return;
								}
                        c.getPA().object(134, 3108, 3353, 1, 0);
                        c.getPA().object(135, 3109, 3353, 1, 0);
                        container.stop();
                    }

                    @Override
                    public void onStopped() {

                    }
                }, 3);

                break;
            case 878:
                c.getDH().sendDialogues(613, -1);
                break;
            case 1733:
                if (c.absY > 3920 && c.getPosition().inWild())
                    c.getPA().movePlayer(3045, 10323, 0);
                break;
            case 1734:
                if (c.absY > 9000 && c.getPosition().inWild())
                    c.getPA().movePlayer(3044, 3927, 0);
                break;
            case 2466:
                if (c.absY > 3920 && c.getPosition().inWild())
                    c.getPA().movePlayer(1622, 3673, 0);
                break;
            case 2467:
                c.getPA().spellTeleport(2604, 3154, 0, false);
                c.sendMessage("This is the dicing area. Place a bet on designated hosts.");
                break;
            case 28851:// wcgate
                if (c.playerLevel[8] < 60) {
                    c.sendMessage("You need a Woodcutting level of 60 to enter the Woodcutting Guild.");
                    return;
                } else {
                    c.getPA().movePlayer(1657, 3505, 0);
                }
                break;
            case 28852:// wcgate
                if (c.playerLevel[8] < 60) {
                    c.sendMessage("You need a Woodcutting level of 60 to enter the Woodcutting Guild.");
                    return;
                } else {
                    c.getPA().movePlayer(1657, 3504, 0);
                }
                break;
            case 2309:
                if (c.getX() == 2998 && c.getY() == 3916) {
                    c.getAgility().doWildernessEntrance(c, 2998, 3916, false);
                }
                if (c.absX == 2998 && c.absY == 3917) {
                    c.getPA().movePlayer(2998, 3916, 0);
                }
                break;
            case 1766:
                if (c.getPosition().inWild() && c.absX == 3069 && c.absY == 10255) {
                    c.getPA().movePlayer(3017, 3850, 0);
                }
                break;
            case 18989:
                if (c.getPosition().inWild()) {
                    c.getPA().movePlayer(3017, 10250, 0);
                }
                break;
            case 18990:
                if (c.getPosition().inWild()) {
                    c.getPA().movePlayer(3069, 3855, 0);
                }
                break;
            case 14745:
                if (c.getPosition().inWild()) {
                    c.getPA().movePlayer(c.getX(), c.getY(), 1);
                }
                break;
            case 14746:
                if (c.getPosition().inWild()) {
                    c.getPA().movePlayer(c.getX(), c.getY(), 2);
                }
                break;
            case 1765:
                if (c.getPosition().inWild() && c.absY >= 3847 && c.absY <= 3860) {
                    c.getPA().movePlayer(3069, 10255, 0);
                }
                break;

            case 2118:
                if (Boundary.isIn(c, new Boundary(3433, 3536, 3438, 3539))) {
                    c.getPA().movePlayer(3438, 3537, 0);
                }
                break;

            case 2114:
                if (Boundary.isIn(c, new Boundary(3433, 3536, 3438, 3539))) {
                    c.getPA().movePlayer(3433, 3537, 1);
                }
                break;


            case 7108:
            case 7111:
                if (c.absX == 2907 || c.absX == 2908) {
                    if (c.absY == 9698) {
                        c.getPA().walkTo(0, -1);
                    } else if (c.absY == 9697) {
                        c.getPA().walkTo(0, +1);
                    }
                }
                break;

            case 2119:
                if (c.heightLevel == 1) {
                    if (c.absX == 3412 && (c.absY == 3540 || c.absY == 3541)) {
                        c.getPA().movePlayer(3417, c.absY, 2);
                    }
                }
                break;

            case 2120:
                if (c.heightLevel == 2) {
                    if (c.absX == 3417 && (c.absY == 3540 || c.absY == 3541)) {
                        c.getPA().movePlayer(3412, c.absY, 1);
                    }
                }
                break;

            case 2102:
            case 2104:
                if (c.heightLevel == 1) {
                    if (c.absX == 3426 || c.absX == 3427) {
                        if (c.absY == 3556) {
                            c.getPA().walkTo(0, -1);
                        } else if (c.absY == 3555) {
                            c.getPA().walkTo(0, +1);
                        }
                    }
                }
                break;

            case 1597:
            case 1596:
                // case 7408:
                // case 7407:
                if (c.absY < 9000) {
                    if (c.absY > 3903) {
                        c.getPA().movePlayer(c.absX, c.absY - 1, 0);
                    } else {
                        c.getPA().movePlayer(c.absX, c.absY + 1, 0);
                    }
                } else if (c.absY > 9917) {
                    c.getPA().movePlayer(c.absX, c.absY - 1, 0);
                } else {
                    c.getPA().movePlayer(c.absX, c.absY + 1, 0);
                }
                break;
//tombs of amascut leaving
            case 46087:
                c.getPA().movePlayer(3357,2713, 0);
                break;
//entering tombs of amascut
            case 44596:
                c.getPA().movePlayer(3359,9128, 0);
                break;

            case 24600:
                c.getDH().sendDialogues(500, -1);
                break;
//todo: pest control PROPER
            case 14315:
                PestControl.addToLobby(c);
                break;

            case 14314:
                PestControl.removeFromLobby(c);
                break;

            case 16105:
                if (c.objectX == 3659) {
                    if (c.absY <= 3507) {
                        c.getPA().movePlayer(c.absX, 3509, 0);
                    } else if (c.absY > 3508) {
                        c.getPA().movePlayer(c.absX, 3507, 0);
                    }
                } else if (c.objectX == 3652) {
                    if (c.absX <= 3652) {
                        c.getPA().movePlayer(3653, c.absY, 0);
                    } else if (c.absX >= 3653) {
                        c.getPA().movePlayer(3651, c.absY, 0);
                    }
                } else if (c.objectX == 3669) {
                    if (c.absY <= 3453) {
                        c.getPA().movePlayer(c.absX, 3454, 0);
                    } else if (c.absY > 3453) {
                        c.getPA().movePlayer(c.absX, 3452, 0);
                    }
                }
                break;
            case 12816:
                if (c.objectX == 3485) {
                    if (c.absY <= 3243) {
                        c.getPA().movePlayer(c.absX, 3244, 0);
                    } else if (c.absY >= 3244) {
                        c.getPA().movePlayer(c.absX, 3243, 0);
                    }
                }
                break;


            case 245:
                if (c.wildLevel > 0) {
                    return;
                }
                c.getPA().movePlayer(c.absX + 2, c.absY, 2);
                break;
            case 246:
                if (c.wildLevel > 0) {
                    return;
                }
                c.getPA().movePlayer(c.absX - 2, c.absY, 1);
                break;
            case 272:
                if (c.absY == 3956 || c.absY == 3957) {
                    c.getPA().movePlayer(3018, 3958, 1);
                    break;
                } else {
                    c.getPA().movePlayer(c.absX, c.absY, 1);
                }
                break;
            case 273:
                if (c.absY == 3956 || c.absY == 3957) {
                    c.getPA().movePlayer(3018, 3958, 0);
                } else {
                    c.getPA().movePlayer(c.absX, c.absY, 0);
                }
                break;


            case 5960://lever at magebank
                c.getPA().startLeverTeleport(3090, 3956, 0, 0);


                break;
            case 5959:
                if (c.absX != 3089) {
                    c.getPA().startLeverTeleport(2539, 4712, 0, 0);

                }
                break;
            case 39653:
            case 39652:
                if (c.getY() == 3629 || c.getY() == 3628) {
                    if (c.absX == 3122) {
                        PathFinder.getPathFinder().findRoute(c, c.getX() + 1, c.getY(), true, 1, 1, true);
                        return;
                    }
                }
                if (c.getX() == 3134 || c.getX() == 3135) {
                    if (c.getY() == 3616) {
                        PathFinder.getPathFinder().findRoute(c, c.getX(), c.getY() + 1, true, 1, 1, true);
                        return;
                    } else if (c.getY() == 3640) {
                        PathFinder.getPathFinder().findRoute(c, c.getX(), c.getY() - 1, true, 1, 1, true);
                        return;
                    }
                }
                if (c.getY() == 3634 || c.getY() == 3635) {
                    if (c.getX() == 3155) {
                        PathFinder.getPathFinder().findRoute(c, c.getX() - 1, c.getY(), true, 1, 1, true);
                        return;
                    }
                }
                WildWarning.sendWildWarning(c, plr -> {
                    if (plr.getX() == 3134 || plr.getX() == 3135) {
                        if (plr.getY() == 3639) {
                            PathFinder.getPathFinder().findRoute(plr, plr.getX(), plr.getY() + 1, true, 1, 1, true);
                        } else if (plr.getY() == 3640) {
                            PathFinder.getPathFinder().findRoute(plr, plr.getX(), plr.getY() - 1, true, 1, 1, true);
                        } else if (plr.getY() == 3617) {
                            PathFinder.getPathFinder().findRoute(plr, plr.getX(), plr.getY() - 1, true, 1, 1, true);
                        } else if (plr.getY() == 3616) {
                            PathFinder.getPathFinder().findRoute(plr, plr.getX(), plr.getY() + 1, true, 1, 1, true);
                        }
                    }
                    if (plr.getY() == 3629 || plr.getY() == 3628) {
                        if (plr.getX() == 3123) {
                            PathFinder.getPathFinder().findRoute(plr, plr.getX() - 1, plr.getY(), true, 1, 1, true);
                        } else if (plr.getX() == 3122) {
                            PathFinder.getPathFinder().findRoute(plr, plr.getX() + 1, plr.getY(), true, 1, 1, true);
                        }
                    }
                    if (plr.getY() == 3634 || plr.getY() == 3635) {
                        if (plr.getX() == 3155) {
                            PathFinder.getPathFinder().findRoute(plr, plr.getX() - 1, plr.getY(), true, 1, 1, true);
                        } else if (plr.getX() == 3154) {
                            PathFinder.getPathFinder().findRoute(plr, plr.getX() + 1, plr.getY(), true, 1, 1, true);
                        }
                    }
                });
                break;
            case 1814:
                if (Boundary.isIn(c, Boundary.ARDOUGNE_BOUNDARY)) {
                    c.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.WILDERNESS_LEVER);
                }
                c.getPA().startLeverTeleport(3153, 3923, 0);
                break;
            case 14929:
                c.getPA().movePlayer(2712, 3472, 3);
            case 1815:
                if (c.getMode().equals(Mode.forType(ModeType.WILDYMAN)) || c.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))) {
                    c.sendMessage("You cannot leave the wilderness!");
                    return;
                }
                c.getPA().startLeverTeleport(2564, 3310, 0);
                break;
            case 1816:
                c.getPA().startLeverTeleport(2271, 4680, 0);
                c.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.KBD_LAIR);
                break;

            case 2879:
                c.getAgilityHandler().move(c, 0, -2, 6132, -1);
                CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        c.getPA().movePlayer(2542, 4718, 0);
                        container.stop();
                    }

                    @Override
                    public void onStopped() {

                    }
                }, 3);
                break;
            case 2878://mage bank jumping into cape area
                if (!c.getAchievements().isComplete(AchievementTier.TIER_3.getId(), Achievements.Achievement.MAGE_ARENA_I.getId())) {

                    c.sendMessage("@red@You must defeat Kolodion first.");
                } else {
                    c.getAgilityHandler().move(c, 0, 2, 6132, -1);
                    CycleEventHandler.getSingleton().addEvent(c, new CycleEvent() {
                        @Override
                        public void execute(CycleEventContainer container) {

                            c.getPA().movePlayer(2509, 4689, 0);
                            container.stop();
                        }

                        @Override
                        public void onStopped() {

                        }
                    }, 3);
                }
                break;
            /* Start Brimhavem Dungeon */

            case 5083:
                c.getPA().movePlayer(2713, 9564, 0);
                c.sendMessage("You enter the dungeon.");
                break;

            case 5103:
                if (c.absX == 2691 && c.absY == 9564) {
                    c.getPA().movePlayer(2689, 9564, 0);
                } else if (c.absX == 2689 && c.absY == 9564) {
                    c.getPA().movePlayer(2691, 9564, 0);
                }
                break;

            case 5106:
            case 21734:
                if (c.absX == 2674 && c.absY == 9479) {
                    c.getPA().movePlayer(2676, 9479, 0);
                } else if (c.absX == 2676 && c.absY == 9479) {
                    c.getPA().movePlayer(2674, 9479, 0);
                }
                break;
            case 5105:
            case 21733:
                if (c.absX == 2672 && c.absY == 9499) {
                    c.getPA().movePlayer(2674, 9499, 0);
                } else if (c.absX == 2674 && c.absY == 9499) {
                    c.getPA().movePlayer(2672, 9499, 0);
                }
                break;

            case 5107:
            case 21735:
                if (c.absX == 2693 && c.absY == 9482) {
                    c.getPA().movePlayer(2695, 9482, 0);
                } else if (c.absX == 2695 && c.absY == 9482) {
                    c.getPA().movePlayer(2693, 9482, 0);
                }
                break;

            case 21731:
                if (c.absX == 2691) {
                    c.getPA().movePlayer(2689, 9564, 0);
                } else if (c.absX == 2689) {
                    c.getPA().movePlayer(2691, 9564, 0);
                }
                break;

            case 5104:
            case 21732:
                if (c.absX == 2683 && c.absY == 9568) {
                    c.getPA().movePlayer(2683, 9570, 0);
                } else if (c.absX == 2683 && c.absY == 9570) {
                    c.getPA().movePlayer(2683, 9568, 0);
                }
                break;

            case 5100:
                if (c.absY <= 9567) {
                    c.getPA().movePlayer(2655, 9573, 0);
                } else if (c.absY >= 9572) {
                    c.getPA().movePlayer(2655, 9566, 0);
                }
                break;
            case 21728:
                if (c.playerLevel[16] < 34) {
                    c.sendMessage("You need an Agility level of 34 to pass this.");
                    return;
                }
                if (c.absY == 9566) {
                    AgilityHandler.delayEmote(c, "CRAWL", 2655, 9573, 0, 2);
                } else {
                    AgilityHandler.delayEmote(c, "CRAWL", 2655, 9566, 0, 2);
                }
                break;

            case 5099:
            case 21727:
                if (c.playerLevel[16] < 34) {
                    c.sendMessage("You need an Agility level of 34 to pass this.");
                    return;
                }
                if (c.objectX == 2698 && c.objectY == 9498) {
                    c.getPA().movePlayer(2698, 9492, 0);
                } else if (c.objectX == 2698 && c.objectY == 9493) {
                    c.getPA().movePlayer(2698, 9499, 0);
                }
                break;
            case 5088:
            case 20882:
                if (c.playerLevel[16] < 30) {
                    c.sendMessage("You need an Agility level of 30 to pass this.");
                    return;
                }
                c.getPA().movePlayer(2687, 9506, 0);
                break;

            case 4005:

                c.getWogwContributeInterface().open();
                break;

            case 43749:
                c.objectDistance = 10;
                c.facePosition(obX, obY);
                if (c.getRights().isOrInherits(Right.GREAT_DONATOR)) {
                    if (c.getPosition().getY() < obY)
                        c.getPA().movePlayer(1948, 5364, 0);
                    else
                        c.getPA().movePlayer(1948, 5361, 0);
                } else
                    c.sendMessage("You need to have $100 Donor or higher to access this area.");
                break;
            case 5090:
            case 20884:
                if (c.playerLevel[16] < 30) {
                    c.sendMessage("You need an Agility level of 30 to pass this.");
                    return;
                }
                c.getPA().movePlayer(2682, 9506, 0);
                break;

            case 16511:
                if (c.playerLevel[16] < 51) {
                    c.sendMessage("You need an agility level of at least 51 to squeeze through.");
                    return;
                }
                if (c.absX == 3149 && c.absY == 9906) {
                    c.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.OBSTACLE_PIPE);
                    c.getPA().movePlayer(3155, 9906, 0);
                } else if (c.absX == 3155 && c.absY == 9906) {
                    c.getPA().movePlayer(3149, 9906, 0);
                }
                break;

            case 5110:
            case 21738:
                if (c.playerLevel[16] < 12) {
                    c.sendMessage("You need an Agility level of 12 to pass this.");
                    return;
                }
                c.getPA().movePlayer(2647, 9557, 0);
                break;
            case 5111:
            case 21739:
                if (c.playerLevel[16] < 12) {
                    c.sendMessage("You need an Agility level of 12 to pass this.");
                    return;
                }
                c.getPA().movePlayer(2649, 9562, 0);
                break;
            case 16680:// to tavelry
         AgilityHandler.delayEmote(c, "CLIMB_DOWN", 2885,9797, 0, 2);


                break;
            case 27362:// lizardmen
                if (c.absY > 3688) {
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 1454, 3690, 0, 2);
                    c.sendMessage("You climb down into Shayzien Assault.");
                } else
                    AgilityHandler.delayEmote(c, "CLIMB_DOWN", 1477, 3690, 0, 2);
                c.sendMessage("You climb down into Lizardman Camp.");
                break;

            case 31625:
                TeleportInterface.open(c);
                c.getPA().sendConfig(798, 1);
                break;

            case 5084:
                c.getPA().movePlayer(2744, 3151, 0);
                c.sendMessage("You exit the dungeon.");
                break;
            /* End Brimhavem Dungeon */
            case 6481:
                c.getPA().movePlayer(3233, 9315, 0);
                break;


            case 1551:
                if (c.absX == 3252 && c.absY == 3266) {
                    c.getPA().movePlayer(3253, 3266, 0);
                }
                if (c.absX == 3253 && c.absY == 3266) {
                    c.getPA().movePlayer(3252, 3266, 0);
                }
                break;
            case 1553:
                if (c.absX == 3252 && c.absY == 3267) {
                    c.getPA().movePlayer(3253, 3266, 0);
                }
                if (c.absX == 3253 && c.absY == 3267) {
                    c.getPA().movePlayer(3252, 3266, 0);
                }
                break;

            case 3044:
            case 24009:
            case 26300:
            case 36555:
            case 16469:
            case 14838:
            case 40949:
            case 2030:
            case 2966:
            case 3294:
            case 4304:
            case 6189:
            case 6190:
            case 10082:
            case 11009:
            case 11010:
            case 12100:
            case 12809:
            case 16657:
            case 18525:
            case 18526:
            case 21879:
            case 22721:
            case 28565:
            case 30157:
            case 30158:
            case 33502:
            case 33503:
            case 33504:
            case 34342:
                c.objectDistance = 1;
                if (AncientRingCrafting.openFurnace(c)) {
                    return;
                } else if (CannonballSmelting.isSmeltingCannonballs(c)) {
                    CannonballSmelting.smelt(c);
                } else {
                    c.getSmithing().sendSmelting();
                }
                break;

            /* AL KHARID */
            case 44599:
            case 44598:
                c.getDH().sendDialogues(1023, 925);
                break;


            case 2213:
            case 24101:
            case 3045:
            case 14367:
            case 3193:
            case 10517:
            case 11402:
            case 26972:
            case 4483:
            case 25808:
            case 11744:
            case 12309:
            case 10058:
            case 2693:
            case 21301:
            case 6943:
            case 3194:
            case 10661:
                c.getPA().player.itemAssistant.openUpBank();
                c.inBank = true;
                break;
            case 13287:
                if (!c.getMode().isBankingPermitted()) {
                    c.inUimBank = true;
                    c.inBank = true;
                    c.getPA().player.itemAssistant.openUpBank();
                } else {
                    c.sendMessage("This bank is only for Ultimate Ironman to use.");
                }
                break;
            case 3506:
            case 3507:
                if (c.absY == 3458)
                    c.getPA().movePlayer(c.absX, 3457, 0);
                if (c.absY == 3457)
                    c.getPA().movePlayer(c.absX, 3458, 0);
                break;

            case 11665:
                if (c.absX == 2658)
                    c.getPA().movePlayer(2659, 3437, 0);
                c.getDiaryManager().getKandarinDiary().progress(KandarinDiaryEntry.RANGING_GUILD);
                if (c.absX == 2659)
                    c.getPA().movePlayer(2657, 3439, 0);
                break;

            /**
             * Entering the Fight Caves.
             */
            case 11833:
                if (Boundary.getPlayersInBoundary(Boundary.FIGHT_CAVE) >= 50) {
                    c.sendMessage("There are too many people using the fight caves at the moment. Please try again later");
                    return;
                }
                c.getDH().sendDialogues(633, -1);
                break;

            case 20667:
            case 20668:
            case 20669:
            case 20670:
            case 20671:
            case 20672:
                c.getBarrows().moveUpStairs(new Position(obX, obY, c.heightLevel));
                break;

            case 20973:
                c.getBarrows().useChest();
                break;
            /**
             * Clicking on the Ancient Altar.
             */
            case 6552:
                if (c.getPosition().inWild()) {
                    return;
                }
                c.autocasting = false;
                c.autocastId = -1;
                c.getPA().resetAutocast();
                if (c.absY == 9312) {
                }
                PlayerAssistant.switchSpellBook(c);
                break;


            case 20377:
                if (c.getPosition().inWild()) {
                    return;
                }
                if (c.playerLevel[5] < c.getPA().getLevelForXP(c.playerXP[5])) {

                    if (c.getPA().getLevelForXP(c.playerXP[5]) > 85 && c.playerLevel[5] < 15) {
                        c.getDiaryManager().getDesertDiary().progress(DesertDiaryEntry.PRAY_SOPHANEM);
                    }
                    c.startAnimation(645);
                    c.playerLevel[5] = c.getPA().getLevelForXP(c.playerXP[5]);
                    c.sendMessage("You recharge your prayer points.");
                    c.getPA().refreshSkill(5);
                    c.getPA().sendSound(169);
                } else {
                    c.sendMessage("You already have full prayer points.");
                }
                break;
            case 3761:
                c.getPA().movePlayer(2827, 3646, 0);
                break;
            case 3762:
                c.getPA().movePlayer(2824,10050, 0);
                break;
        case 3789:
            if(obX == 2842 && obY == 10051){
                c.getPA().movePlayer(2852,10109,1);

            } else {
                c.getPA().movePlayer(2841,10108,1);
            }

                break;
            case 3774:
            case 3772:
            case 3773:
                c.getPA().movePlayer(2840,3690,0);
                break;

            case 3771:
                c.getPA().movePlayer(2837,10089,2);
                break;
            case 5044:
            case 5043:
                c.getPA().movePlayer(c.absX <= c.objectX ? c.absX+2 : c.absX-2, c.absY,0);
                break;
            case 6446:
                if (!io.xeros.content.questing.desertreasure.DesertTreasureQuest.canPassIceGate(c)) {
                    break;
                }
                c.getPA().movePlayer(2874,3720,0);
                break;
            case 6447:
                c.getPA().movePlayer(2867,3719,0);
                break;
            case 3788:
                if(obX == 2842 && obY == 10051){

                } else {
                    c.getPA().movePlayer(2824,10050, 0);
                }

                break;

            case 61:
                if (c.getPosition().inWild()) {
                    return;
                }
                if (c.absY >= 3508 && c.absY <= 3513) {
                    if (c.playerLevel[5] < c.getPA().getLevelForXP(c.playerXP[5])) {
                        if (Boundary.isIn(c, Boundary.VARROCK_BOUNDARY)
                                && c.getDiaryManager().getVarrockDiary().hasCompleted("HARD")) {
                            if (c.prayerActive[25]) {
                                c.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.PRAY_WITH_PIETY);
                            }
                        }
                        c.startAnimation(645);
                        c.playerLevel[5] = c.getPA().getLevelForXP(c.playerXP[5]);
                        c.sendMessage("You recharge your prayer points.");
                        c.getPA().refreshSkill(5);
                        c.getPA().sendSound(169);
                    } else {
                        c.sendMessage("You already have full prayer points.");
                    }
                }
                break;
            case 2640:
                break;
            case 29777:

                break;

            case 32541: //Raids Lobbies
                c.sendMessage("Temporarily disabled, new system to arrive soon!");
/*				if (Raids.isMissingRequirements(c)) {
					return;
				}

				for (Player player : PlayerHandler.getPlayers()) {
					if (player.getXeric() != null && Boundary.isIn(player, Boundary.XERIC)) {
						c.sendMessage("A Trial's is already in progress you must wait!");
						return;
					} else if (player.getXeric() != null && !Boundary.isIn(player, Boundary.XERIC)) {
						player.setXeric(null);
					}
				}

				if (Boundary.isIn(c, Boundary.RAIDS_LOBBY_ENTRANCE)) {
					LobbyManager.get(LobbyType.TRIALS_OF_XERIC)
							.ifPresent(lobby -> lobby.attemptJoin(c));
					return;
				}
				if  (Boundary.isIn(c, Boundary.XERIC_LOBBY)) {
					LobbyManager.get(LobbyType.TRIALS_OF_XERIC)
							.ifPresent(lobby -> lobby.attemptLeave(c));
					c.getPA().movePlayer(1234, 3567, 0);
					break;
				}*/
                break;
            case 19145:
                if (c.playerLevel[5] == c.getPA().getLevelForXP(c.playerXP[5])) {
                    c.sendMessage("You already have full prayer points.");
                    return;
                }
                c.startAnimation(645);
                c.playerLevel[5] = c.getPA().getLevelForXP(c.playerXP[5]);
                c.sendMessage("You recharge your prayer points.");
                c.getPA().sendSound(169);
                c.getPA().refreshSkill(5);
                break;

            case 410:
                if (c.getPosition().inWild()) {
                    return;
                }
                if (c.playerLevel[5] == c.getPA().getLevelForXP(c.playerXP[5])) {
                    c.sendMessage("You already have full prayer points.");
                    return;
                }
                if (Boundary.isIn(c, Boundary.TAVERLY_BOUNDARY)) {
                    if (c.getItems().isWearingItem(5574) && c.getItems().isWearingItem(5575)
                            && c.getItems().isWearingItem(5576)) {
                        c.getDiaryManager().getFaladorDiary().progress(FaladorDiaryEntry.ALTAR_OF_GUTHIX);
                    }
                }
                c.startAnimation(645);
                c.playerLevel[5] = c.getPA().getLevelForXP(c.playerXP[5]);
                c.sendMessage("You recharge your prayer points.");
                c.getPA().sendSound(169);
                c.getPA().refreshSkill(5);
                break;
            case 29941:
                if (c.getPosition().inWild()) {
                    return;
                }
                if (c.playerLevel[5] == c.getPA().getLevelForXP(c.playerXP[5])) {
                    c.sendMessage("You already have full prayer points.");
                    return;
                }
                if (Boundary.isIn(c, Boundary.VARROCK_BOUNDARY)) {
                    if (c.prayerActive[23]) {
                        c.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.PRAY_WITH_SMITE);
                    }
                }
                if (Boundary.isIn(c, Boundary.ARDOUGNE_BOUNDARY)) {
                    if (c.prayerActive[25]) {
                        if (!c.getDiaryManager().getArdougneDiary().hasCompleted("MEDIUM")) {
                            c.sendMessage("You must have completed all the medium tasks in the ardougne diary to do this.");
                            return;
                        }
                        c.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.PRAY_WITH_CHIVALRY);
                    }
                }
                c.startAnimation(645);
                c.playerLevel[5] = c.getPA().getLevelForXP(c.playerXP[5]);
                c.sendMessage("You recharge your prayer points.");
                c.getPA().sendSound(169);
                c.getPA().refreshSkill(5);
                c.getDiaryManager().getFremennikDiary().progress(FremennikDiaryEntry.PRAY_AT_ALTAR);
                break;
            case 18818:
            case 40877:
            case 409:
            case 34855:
            case 4008:
            case 13198:
            case 7812:
            case 6817:
            case 14860:
                if (c.getPosition().inWild()) {
                    return;
                }
                if (c.playerLevel[5] == c.getPA().getLevelForXP(c.playerXP[5])) {
                    c.sendMessage("You already have full prayer points.");
                    return;
                }
                if (Boundary.isIn(c, Boundary.VARROCK_BOUNDARY)) {
                    if (c.prayerActive[23]) {
                        c.getDiaryManager().getVarrockDiary().progress(VarrockDiaryEntry.PRAY_WITH_SMITE);
                    }
                }
                if (Boundary.isIn(c, Boundary.ARDOUGNE_BOUNDARY)) {
                    if (c.prayerActive[25]) {
                        if (!c.getDiaryManager().getArdougneDiary().hasCompleted("MEDIUM")) {
                            c.sendMessage("You must have completed all the medium tasks in the ardougne diary to do this.");
                            return;
                        }
                        c.getDiaryManager().getArdougneDiary().progress(ArdougneDiaryEntry.PRAY_WITH_CHIVALRY);
                    }
                }
                c.startAnimation(645);
                c.playerLevel[5] = c.getPA().getLevelForXP(c.playerXP[5]);
                c.sendMessage("You recharge your prayer points.");
                c.getPA().sendSound(169);
                c.getPA().refreshSkill(5);
                break;

            case 411:
                if (c.playerLevel[5] < c.getPA().getLevelForXP(c.playerXP[5])) {
                    if (c.getPosition().inWild()) {
                        c.getDiaryManager().getWildernessDiary().progress(WildernessDiaryEntry.WILDERNESS_ALTAR);
                    }
                    c.startAnimation(645);
                    c.playerLevel[5] = c.getPA().getLevelForXP(c.playerXP[5]);
                    c.sendMessage("You recharge your prayer points.");
                    c.getPA().sendSound(169);
                    c.getPA().refreshSkill(5);
                } else {
                    c.sendMessage("You already have full prayer points.");
                }
                break;

            case 14896:
                c.facePosition(obX, obY);
                FlaxPicking.getInstance().pick(c, new Location3D(obX, obY, c.heightLevel));
                break;

            case 412:
                if (c.getPosition().inWild()) {
                    return;
                }
                if (c.getMode().isIronmanType()) {
                    c.sendMessage("Your game mode prohibits use of this altar.");
                    return;
                }
                // if (c.absY >= 3504 && c.absY <= 3507) {
                if (c.specAmount < 10.0) {
                    if (c.specRestore > 0) {
                        int seconds = ((int) Math.floor(c.specRestore * 0.6));
                        c.sendMessage("You have to wait another " + seconds + " seconds to use this altar.");
                        return;
                    }
                    if (c.getRights().isOrInherits(Right.MAJOR_DONATOR)) {
                        c.specRestore = 120;
                        c.specAmount = 10.0;
                        c.getItems().addSpecialBar(c.playerEquipment[Player.playerWeapon]);
                        c.sendMessage("Your special attack has been restored. You can restore it again in 3 minutes.");
                    } else {
                        c.specRestore = 240;
                        c.specAmount = 10.0;
                        c.getItems().addSpecialBar(c.playerEquipment[Player.playerWeapon]);
                        c.sendMessage("Your special attack has been restored. You can restore it again in 6 minutes.");
                    }
                }
                // }
                break;

            case 26366: // Godwars altars
            case 26365:
            case 26364:
            case 26363:
                if (c.getPosition().inWild()) {
                    return;
                }
                if (c.gwdAltarTimer > 0) {
                    int seconds = ((int) Math.floor(c.gwdAltarTimer * 0.6));
                    c.sendMessage("You have to wait another " + seconds + " seconds to use this altar.");
                    return;
                }
                if (c.playerLevel[5] < c.getPA().getLevelForXP(c.playerXP[5])) {
                    c.startAnimation(645);
                    c.playerLevel[5] = c.getPA().getLevelForXP(c.playerXP[5]);
                    c.sendMessage("You recharge your prayer points.");
                    c.getPA().sendSound(169);
                    c.gwdAltarTimer = 600;
                    c.getPA().refreshSkill(5);
                } else {
                    c.sendMessage("You already have full prayer points.");
                }
                break;

            /**
             * Aquring god capes.
             */
            case 2873:
                if (c.getItems().getItemCount(2412, false) == 0 && !Server.itemHandler.itemExists(c, 2412, c.getX(), c.getY() + 1, c.heightLevel)) {
                    c.startAnimation(645);
                    c.sendMessage("Saradomin blesses you with a cape.");

                    Server.itemHandler.createGroundItem(c, 2412, c.getX(), c.getY() + 1, c.heightLevel, 1);

                } else {
                    c.sendMessage("You already have a cape.");
                }
                break;
            case 2875:
                if (c.getItems().getItemCount(2413, false) == 0 && !Server.itemHandler.itemExists(c, 2413, c.getX(), c.getY() + 1, c.heightLevel)) {
                    c.startAnimation(645);
                    c.sendMessage("Guthix blesses you with a cape.");
                    Server.itemHandler.createGroundItem(c, 2413, c.getX(), c.getY() + 1, c.heightLevel, 1);

                } else {
                    c.sendMessage("You already have a cape");
                }
                break;
            case 2874:
                if (c.getItems().getItemCount(2414, false) == 0 && !Server.itemHandler.itemExists(c, 2414, c.getX(), c.getY() + 1, c.heightLevel)) {
                    c.startAnimation(645);
                    c.sendMessage("Zamorak blesses you with a cape.");

                    Server.itemHandler.createGroundItem(c, 2414, 2516, 4720, c.heightLevel, 1);

                } else {
                    c.sendMessage("You already have a cape.");
                }
                break;



            /**
             * Clicking certain doors.
             */
            case 1516:
            case 1519:
                if (c.objectY == 9698) {
                    if (c.absY >= c.objectY)
                        c.getPA().walkTo(0, -1);
                    else
                        c.getPA().walkTo(0, 1);
                    break;
                }

            case 11737:
                if (!c.getRights().isOrInherits(Right.MAJOR_DONATOR)) {
                    return;
                }
                c.getPA().movePlayer(3365, 9641, 0);
                break;


            case 5126:
            case 2100:
                if (c.absY == 3554)
                    c.getPA().walkTo(0, 1);
                else
                    c.getPA().walkTo(0, -1);
                break;

            case 1759:
                if (c.objectX == 2884 && c.objectY == 3397)
                    c.getPA().movePlayer(c.absX, c.absY + 6400, 0);
                break;
            case 1557:
            case 7169:
                if ((c.objectX == 3106 || c.objectX == 3105) && c.objectY == 9944) {
                    if (c.getY() > c.objectY)
                        c.getPA().walkTo(0, -1);
                    else
                        c.getPA().walkTo(0, 1);
                } else {
                    if (c.getX() > c.objectX)
                        c.getPA().walkTo(-1, 0);
                    else
                        c.getPA().walkTo(1, 0);
                }
                break;

            case 9294:
                if (c.absX < c.objectX) {
                    c.getPA().movePlayer(c.objectX + 1, c.absY, 0);
                } else if (c.absX > c.objectX) {
                    c.getPA().movePlayer(c.objectX - 1, c.absY, 0);
                }
                break;

            case 9293:
                if (c.absX < c.objectX) {
                    c.getPA().movePlayer(2892, 9799, 0);
                } else {
                    c.getPA().movePlayer(2886, 9799, 0);
                }
                break;

            case 34858:
                c.sendMessage("You manage your way through the web.");
                if (c.absY == 9912)
                    c.getPA().walkTo(0, -1);
                else if (c.absY == 9911)
                    c.getPA().walkTo(0, 1);
                break;

            case 34898:
                if (c.absY <= c.objectY)
                    c.getPA().walkTo(0, 1);
                else
                    c.getPA().walkTo(0, -1);
                break;
            case SpiderWeb.OBJECT_ID:
                SpiderWeb.slash(c, object);
                break;



            /**
             * Forfeiting a duel.
             */
            case 3203:
                DuelSession session = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(session)) {
                    return;
                }
                if (!Boundary.isIn(c, Boundary.DUEL_ARENA)) {
                    return;
                }
                if (session.getRules().contains(Rule.FORFEIT)) {
                    c.sendMessage("You are not permitted to forfeit the duel.");
                    return;
                }
                break;

            /* Mage Training Arena */
            case 10725: // Bone piles
            case 10726:
            case 10727:
            case 10728:
                c.getMageTrainingArena().graveyard.searchBonePile(objectType);
                break;
            case 10734: // Coin collector
                c.getMageTrainingArena().alchemy.collectCoins();
                break;
            case 10735: // Food chute
                c.getMageTrainingArena().graveyard.depositFood();
                break;
            case 10771:
                c.getPA().movePlayer(3369, 3307, 1);
                break;
            case 10773:
                c.getPA().movePlayer(3366, 3306, 0);
                break;
            case 10775:
                c.getPA().movePlayer(3357, 3307, 1);
                break;
            case 10776:
                c.getPA().movePlayer(3360, 3306, 0);
                break;
            // Room entry teleports (OSRS object ids — see ObjectId.TELEKINETIC_TELEPORT etc.)
            case 23673: // Telekinetic teleport
            case 10778: // legacy 2006scape telekinetic entrance
                c.getMageTrainingArena().telekinetic.goToMaze();
                break;

            case 23674: // Enchanters teleport
            case 10779: // legacy enchantment training
           //     c.getPA().startTeleport2(3363, 9639, 0);
                c.getMageTrainingArena().enchanting.enterEnchanting();
                break;
            case 23675: // Alchemists teleport
                if (c.getItems().playerHasItem(995)) {
                    c.sendMessage("You cannot bring coins with you.");
                    return;
                }
                c.getMageTrainingArena().alchemy.enterAlchemy();
               // c.getPA().startTeleport2(3365, 9624, 2);


                break;
            case 57908://gryphon cave entrance
                c.getPA().movePlayer(3237,8882);
                break;

            case 57916://gryphon cave leave
                c.getPA().movePlayer(3122,2490);
                break;
            case 23676: // Graveyard teleport
            case 10781: // legacy graveyard training
                c.getMageTrainingArena().graveyard.enterGraveyard();
                break;
            case 23677: // Leave mage training rooms
                c.getPA().startTeleport2(3363, 3318, 0);
                break;
            case 23679:
            case 23681:
            case 23683:
            case 23685:
            case 23687:
            case 23689:
            case 23691:
            case 23693:
                c.getMageTrainingArena().alchemy.searchCupboard(objectType,1);
                break;
            case 10799: // Enchantment shape piles
                c.getItems().addItem(6899, 1);
                break;
            case 10800:
                c.getItems().addItem(6898, 1);
                break;
            case 10801:
                c.getItems().addItem(6900, 1);
                break;
            case 10802:
                c.getItems().addItem(6901, 1);
                break;
            case 10803: // Enchantment deposit hole
                c.getMageTrainingArena().enchanting.deposit();
                break;

        }

    }

}
