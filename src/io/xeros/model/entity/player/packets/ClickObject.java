package io.xeros.model.entity.player.packets;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.WeaponGames.WGManager;
import io.xeros.content.bosses.bryophyta.Bryophyta;
import io.xeros.content.bosses.brutus.Brutus;
import io.xeros.content.bosses.doomofmokhaiotl.DoomofMokhaiotlInstance;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.bosses.hespori.HesporiSpawner;
import io.xeros.content.bosses.kraken.KrakenInstance;
import io.xeros.content.bosses.obor.OborInstance;
import io.xeros.content.bosses.shellbanegryphon.ShellbaneGryphonInstance;
import io.xeros.content.bosses.vardorvis.Vardorvis;
import io.xeros.content.bosses.leviathan.Leviathan;
import io.xeros.content.bosses.wildypursuit.FragmentOfSeren;
import io.xeros.content.bosses.wildypursuit.TheUnbearable;
import io.xeros.content.bosses.wintertodt.Wintertodt;
import io.xeros.content.combat.magic.data.Fairyrings;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.dwarfmulticannon.Cannon;
import io.xeros.content.event.eventcalendar.EventChallenge;
import io.xeros.content.item.lootable.impl.SerenChest;
import io.xeros.content.item.lootable.impl.UnbearableChest;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutConstants;
import io.xeros.content.minigames.fracturedarchive.FracturedArchiveLobby;
import io.xeros.content.minigames.gauntlet.Gauntlet;
import io.xeros.content.minigames.tob.TobConstants;
import io.xeros.content.skills.Cooking;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.skills.agility.impl.rooftop.RooftopPollnivneach;
import io.xeros.content.skills.hunter.impling.PuroPuro;
import io.xeros.content.skills.runecrafting.ouriana.OurianaAltar;
import io.xeros.content.skills.runecrafting.ouriana.OurianaBanker;
import io.xeros.content.skills.thieving.chests.RoguesChest;
import io.xeros.content.tournaments.TourneyManager;
import io.xeros.content.upgrade.UpgradeMaterials;
import io.xeros.model.collisionmap.Region;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.content.questing.waterfall.WaterfallTravel;
import io.xeros.model.entity.player.*;
import io.xeros.model.multiplayersession.MultiplayerSessionFinalizeType;
import io.xeros.model.multiplayersession.MultiplayerSessionStage;
import io.xeros.model.multiplayersession.MultiplayerSessionType;
import io.xeros.model.multiplayersession.duel.DuelSession;
import io.xeros.model.tickable.impl.WalkToTickable;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.content.donor.DonatorZone;
import io.xeros.objects.PairedGates;
import io.xeros.objects.WoodenGates;
import io.xeros.util.logging.player.ClickObjectLog;
import io.xeros.util.task.TaskManager;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * Click Object
 */
public class ClickObject implements PacketType {

    public static final int FIRST_CLICK = 132, SECOND_CLICK = 252, THIRD_CLICK = 70, FOURTH_CLICK = 228,
            FOURTH_CLICK_2 = 234; // Already option 4 but not sure if it's used so just adding another one
//THIS IS VERY BAD!!!!!!!!!!! Repeated object + region lookups (VERY expensive)
    public static WorldObject getObject(Player player, int objectId, int objectX, int objectY) {
        Optional<WorldObject> worldObject = player.getRegionProvider().get(objectX, objectY)
                .getWorldObject(objectId, objectX, objectY, player.getHeight());
        return worldObject.orElse(null);
    }

    private static void walkTo(Player player, int option) {
        WorldObject object = getObject(player, player.objectId, player.objectX, player.objectY);
//  ^ tries to find the ACTUAL object in region data
        if (object != null) {
            // FOUND THE OBJECT → handle it
            // This is 99% of clicks.
            // Inside this block:
            //   - Special cases (warriors guild, rev shortcut, ToB, ToA, Wintertodt, etc.)
            //   - Default case: WalkToTickable
            Position size = object.getObjectSize();
            Server.getLogging().write(new ClickObjectLog(player, object, option));
            if (option == 1 && WaterfallTravel.routeToInteraction(player, object, -1,
                    p -> finishObjectClick(p, option, object))) {
                return;
            }

            if (object.getId() == 24318) { // Warriors guild door
                //. The Warriors Guild door is a "gate check" pattern:
                //
                //Player clicks the door
                //
                //Server forces path to one of two specific hotspot tiles (2876/2877, 3546)
                //
                //WalkToTickable with 0, 0 size waits for exact tile arrival
                //
                //finishObjectClick runs — which then checks the player's stats/animations/etc. to actually open the door
                //
                //The 0, 0 size in the WalkToTickable constructor is the key detail — it means "don't accept adjacent tiles, I need you ON this specific tile." That's why it's different from the default case which uses size.getX(), size.getY() to allow any adjacent tile.



                int hx1 = 2876, hy = 3546;
                int hx2 = 2877;

                // choose the closer hotspot tile
                int dx1 = Math.abs(player.absX - hx1) + Math.abs(player.absY - hy);
                int dx2 = Math.abs(player.absX - hx2) + Math.abs(player.absY - hy);
                int targetX = dx1 <= dx2 ? hx1 : hx2;

                // force-route to the exact hotspot tile (don’t rely on "adjacent" arrival)
                //THIS IS BAD  Pathfinding is one of the most expensive operations in RSPS
                PathFinder.getPathFinder().findRoute(player, targetX, hy, true, 1, 1);

                // Now wait until EXACT tile reached, then finish the click
                player.setTickable(new WalkToTickable(
                        player,
                        new Position(targetX, hy, player.getHeight()),
                        0, 0, // EXACT
                        p -> finishObjectClick(p, option, object)
                ));
                return;
            }
            if (object.getId() == 31561) { // Rev agility shortcut
                PathFinder.getPathFinder().findRoute(player, object.getX(), object.getY(), true, 1, 1);
                player.setTickable((container, plr) -> {
                    if (plr.distance(object.getPosition()) < 2.5) {
                        finishObjectClick(plr, option, object);
                        container.stop();
                    }
                });
            } else if (object.getId() == 17068) {
                PathFinder.getPathFinder().findRoute(player, object.getX(), object.getY(), true, 1, 1);
                player.setTickable((container, plr) -> {
                    if (plr.distance(object.getPosition()) < 8.5) {
                        finishObjectClick(plr, option, object);
                        container.stop();
                    }
                });
//            } else if (object.getId() == 4550) {//lighthouse beach thing
//                PathFinder.getPathFinder().findRoute(player, object.getX(), object.getY(), true, 1, 1);
//                //    System.out.println("d: "+player.distance(object.getPosition()));
//                player.setTickable((container, plr) -> {
//
//                    if (plr.distance(object.getPosition()) < 2) {
//                        finishObjectClick(plr, option, object);
//                        container.stop();
//                    }
//                });
            } else if (object.getId() == 4558 || object.getId() == 4559  || object.getId() == 4551) {//
                PathFinder.getPathFinder().findRoute(player, object.getX(), object.getY(), true, 1, 1);
                //    System.out.println("d: "+player.distance(object.getPosition()));
                player.setTickable((container, plr) -> {

                    if (plr.distance(object.getPosition()) <= 2) {
                        finishObjectClick(plr, option, object);
                        container.stop();
                    }
                });
            } else if (object.getId() == 11663) {
//                PathFinder.getPathFinder().findRoute(player, object.getX(), object.getY(), true, 1, 1);
                player.setTickable((container, plr) -> {
                    if (plr.distance(object.getPosition()) < 15) {
                        finishObjectClick(plr, option, object);
                        container.stop();
                    }
                });
            } else if (object.getId() == TobConstants.TREASURE_ROOM_ENTRANCE_OBJECT_ID) {
                PathFinder.getPathFinder().findRoute(player, object.getX(), object.getY(), true, 1, 1);
                player.setTickable((container, plr) -> {
                    if (plr.distance(object.getPosition()) < 2.5) {
                        finishObjectClick(plr, option, object);
                        container.stop();
                    }
                });
            } else if (object.getId() == TombsOfAmascutConstants.WARDEN_FINAL_PHASE_GUIDE_OBJECT_ID) {
                // The crystal is over the void. Approach it from the south edge of the playable floor.
                int x = Math.max(3932, Math.min(3940, player.getX()));
                Position edge = new Position(x, 5157, player.getHeight());
                PathFinder.getPathFinder().findRoute(player, edge.getX(), edge.getY(), true, 1, 1);
                player.setTickable(new WalkToTickable(player, edge, 0, 0,
                        plr -> finishObjectClick(plr, option, object)));
            } else if (object.getId() == Wintertodt.BROKEN_BRAZIER || object.getId() == Wintertodt.BURNING_BRAZIER || object.getId() == Wintertodt.EMPTY_BRAZIER) {
                player.objectDistance = 3;
                PathFinder.getPathFinder().findRoute(player, object.getX(), object.getY(), true, 1, 1);
                player.setTickable((container, plr) -> {
                    if (plr.distance(object.getPosition()) < 4) {
                        finishObjectClick(plr, option, object);
                        container.stop();
                    }
                });
            } else if (Arrays.stream(RooftopPollnivneach.POLLNIVNEACH_OBJECTS).anyMatch(i -> i == player.objectId)) {
                PathFinder.getPathFinder().findRoute(player, object.getX(), object.getY(), true, 1, 1);
                player.setTickable(((container, player1) -> {
                    if (player1.distance(object.getPosition()) < 2.5) {
                        finishObjectClick(player1, option,object);
                        container.stop();
                    }
                }));
            } else {
                PathFinder.getPathFinder().findRoute(player, object.getX(), object.getY(), true, size.getX(), size.getY());
                player.setTickable(new WalkToTickable(player, object.getPosition(), size.getX(), size.getY(), player1 -> finishObjectClick(player1, option, object)));
            }
        } else if (player.getRooftopPollnivneach().execute(player, player.objectId)) {
            // REGION LOOKUP FAILED, but it's a rooftop agility object
//            System.out.println("Movement processed");
        } else if (player.objectId > 0 && player.objectX > 0 && player.objectY > 0) {
            // REGION LOOKUP FAILED, but we have click coordinates
            // Synthesize a WorldObject and walk to it
            // (used for objects not in region data)
            WorldObject obj = new WorldObject(player.objectId, player.objectX, player.objectY, player.getHeight(), player.clickObjectType, 0);
            Position size = obj.getObjectSize();
            PathFinder.getPathFinder().findRoute(player, obj.getX(), obj.getY(), true, size.getX(), size.getY());
            //guide:ah so thats how you do tickable wlaking to and doing something?
            player.setTickable(new WalkToTickable(player, obj.getPosition(), size.getX(), size.getY(), player1 -> finishObjectClick(player1, option, obj)));
        } else {
            // REGION LOOKUP FAILED, no useful data, stop the player
            player.stopMovement();
        }
    }

    @Override
    public void processPacket(final Player c, int packetType, int packetSize) {
        if (c.getMovementState().isLocked() || c.getLock().cannotInteract(c)) {
            System.out.println("player is locked.");
            return;
        }
        c.interruptActions();
        c.clickObjectType = c.objectX = c.objectId = c.objectY = 0;
        c.objectYOffset = c.objectXOffset = 0;
        c.getPA().resetFollow();
        c.attacking.reset();
        c.getPA().stopSkilling();

        if (c.isForceMovementActive()) {
            System.out.println("forcemovement is active");
            return;
        }
        if (c.getLootingBag().isWithdrawInterfaceOpen() || c.getLootingBag().isDepositInterfaceOpen() || c.viewingRunePouch) {
            System.out.println("has interface open");
            return;
        }
        if (c.isFping()) {
            /**
             * Cannot do action while fping
             */
            System.out.println("inside of flower poker");
            return;
        }
        if (c.getBankPin().requiresUnlock()) {
            c.getBankPin().open(2);
            return;
        }
        if (c.getInterfaceEvent().isActive()) {
            c.sendMessage("Please finish what you're doing.");
            return;
        }
        if (c.teleTimer > 0) {
            System.out.println("TeleTimer is greater than 0");
            return;
        }
        c.xInterfaceId = -1;


        switch (packetType) {
            case FIRST_CLICK:
                c.objectX = c.getInStream().readSignedWordBigEndianA();
                c.objectId = c.getInStream().readInteger();
                c.objectY = c.getInStream().readUnsignedWordA();
                c.objectDistance = 1;
                walkTo(c, 1);
                break;
            case SECOND_CLICK:
                c.objectId = c.getInStream().readInteger();
                c.objectY = c.getInStream().readSignedWordBigEndian();
                c.objectX = c.getInStream().readUnsignedWordA();
                c.objectDistance = 1;
           //     System.out.println("obj id: "+c.objectId+" obj x: "+c.objectX+" obj y: "+c.objectY);
                walkTo(c, 2);
                break;
            case THIRD_CLICK:
                c.objectX = c.getInStream().readSignedWordBigEndian();
                c.objectY = c.getInStream().readUnsignedWord();
                c.objectId = c.getInStream().readInteger();
                c.objectDistance = 1; // ADD
                walkTo(c, 3);
                break;
            case FOURTH_CLICK_2:
//                c.objectX = c.getInStream().readSignedWordBigEndian();
//                c.objectY = c.getInStream().readUnsignedWord();
//                c.objectId = c.getInStream().readInteger();

                c.objectX = c.getInStream().readSignedWordBigEndianA();
                c.objectId = c.getInStream().readInteger();
                c.objectY = c.getInStream().readUnsignedWordA();
                c.objectDistance = 1; // ADD
                //			c.objectX = c.getInStream().readSignedWordBigEndianA();
                //			c.objectId = c.getInStream().readUnsignedWord();
                //			c.objectY = c.getInStream().readUnsignedWordA();
                walkTo(c, 5);
                break;
            case FOURTH_CLICK:
//                c.objectX = c.getInStream().readSignedWordBigEndianA();
//                c.objectY = c.getInStream().readSignedWordBigEndianA();
//                c.objectId = c.getInStream().readInteger();

                c.objectX = c.getInStream().readSignedWordBigEndianA();
                c.objectId = c.getInStream().readInteger();
                c.objectY = c.getInStream().readUnsignedWordA();
                //            c.objectX = c.getInStream().readSignedWordBigEndianA();
                //                c.objectId = c.getInStream().readInteger();
                //                c.objectY = c.getInStream().readUnsignedWordA();
                walkTo(c, 4);
                break;
        }
    }

    private static void finishObjectClick(Player c, int option, WorldObject worldObject) {
        c.facePosition(c.objectX, c.objectY);

        if (Math.abs(c.getX() - c.objectX) > 25 || Math.abs(c.getY() - c.objectY) > 25) {
            c.resetWalkingQueue();
            return;
        }

        DuelSession duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                MultiplayerSessionType.DUEL);
        if (Objects.nonNull(duelSession) && duelSession.getStage().getStage() > MultiplayerSessionStage.REQUEST
                && duelSession.getStage().getStage() < MultiplayerSessionStage.FURTHER_INTERATION) {
            c.sendMessage("Your actions have declined the duel.");
            duelSession.getOther(c).sendMessage("The challenger has declined the duel.");
            duelSession.finish(MultiplayerSessionFinalizeType.WITHDRAW_ITEMS);
            return;
        }

        if (c.getFarming().getHesporiPatch().click(worldObject, option)) {
            return;
        }
        if (Gauntlet.handleRewardChest(c, worldObject, option)) {
            return;
        }
        if (c.getInstance() != null && c.getInstance().handleClickObject(c, worldObject, option)) {
            return;
        }
        if (FracturedArchiveLobby.handleDoor(c, worldObject, option)) {
            return;
        }
        if (Gauntlet.handleEntrance(c, worldObject, option)) {
            return;
        }
        if (c.getTombsOfAmascutContainer().handleClickObject(worldObject, option)) {
            return;
        }
        if (c.getTobContainer().handleClickObject(worldObject, option)) {
            return;
        }


        if (c.getArboContainer().handleClickObject(worldObject)) {
            return;
        }

        if (Fairyrings.handleObjects(c, worldObject, option)) {
            return;
        }
        if (TourneyManager.handleObjects(c, worldObject, option)) {
            return;
        }

        if (c.getTrails().handleMapObject(worldObject.getId(), worldObject.getX(), worldObject.getY(),
                worldObject.getHeight(), option)) {
            return;
        }
        if (c.getQuesting().handleObjectClick(worldObject, option)) {
            return;
        }

        if (OurianaAltar.clickObject(c, worldObject)) {
            return;
        }

        if (RoguesChest.handleObjects(c, worldObject,option)) {
            return;
        }
        System.out.println("object id=" + worldObject.getId() + " x=" + worldObject.getPosition() + " y=" + worldObject.getY()
                + " face=" + worldObject.getFace() + " type=" + worldObject.getType() + " region=" + Region.getRegion(worldObject.getX(), worldObject.getY()));
        switch (option) {
            case 1:
                if (WoodenGates.isGate(worldObject.getId())
                        && WoodenGates.handle(c, worldObject.getId(), worldObject.getX(), worldObject.getY(), worldObject.getHeight())) {
                    return;
                }
                if (PairedGates.getSingleton().handleClick(c, worldObject.getId(), worldObject.getX(), worldObject.getY(), worldObject.getHeight(), option)) {
                    return;
                }
                if (DonatorZone.getSingleton().handleClick(c, worldObject.getId(), worldObject.getX(), worldObject.getY(), worldObject.getHeight(), option)) {
                    return;
                }

                if (c.objectId == 11834 && Boundary.isIn(c, Boundary.FIGHT_CAVE)) {
                    c.getFightCave().leaveGame();
                    return;
                }

                if (Cooking.clickRange(c, c.objectId)) {
                    return;
                }

                if (Cannon.clickObject(c, c.objectId, new Position(c.objectX, c.objectY, c.getHeight()), 1)) {
                    return;
                }
                if (io.xeros.content.dwarfleaguecannon.Cannon.clickObject(c, c.objectId, new Position(c.objectX, c.objectY, c.getHeight()), 1)) {
                    return;
                }
                if (OurianaBanker.clickObject(c, c.objectId, option)) {
                    return;
                }
                if (Hespori.clickObject(c, worldObject)) {
                    return;
                }

                if (c.objectId == 9357) {
                    if (Boundary.isIn(c, Boundary.FIGHT_CAVE)) {
                        c.getFightCave().leaveGame();
                    }
                    return;
                }

				if (c.debugMessage) {
					c.sendMessage("Object Option One: " + c.objectId + " objectX: " + c.objectX + " objectY: " + c.objectY);
				}
                c.getFarming().handleObjectClick(c.objectId, c.objectX, c.objectY, 1);
				switch (c.objectId) {

                    case io.xeros.content.bosses.nex.NexEncounter.BUSY_DOOR_OBJECT_ID:
                        io.xeros.content.bosses.nex.NexEncounter.handleBusyDoorClick(c);
                        return;

                    case 30943: {
                        c.getUpgradeInterface().openInterface(UpgradeMaterials.UpgradeType.WEAPON);
                        c.getUpgradeInterface().showUpgrade(c.getUpgradeInterface().upgradeMaterialsArrayList.get(0));
                        return;
                    }

                    case 34648:
                        c.getItems().addItemUnderAnyCircumstance(2162, 1);
                        Server.getGlobalObjects().add(new GlobalObject(-1, c.objectX, c.objectY, 0, 0, 10, 14, 34648));
                        return;




//guide: this is how u make an object get replaced with another object PROPERLY (?) maybe.
                    case 881: {
                        /**
                         * Varrock sewers replacement object
                         */
                        worldObject.replace(882);
                        return;
                    }

                    case 882: {
                        /**
                         * Enter Varrock Sewers
                         */
                        c.getPA().movePlayer(3237, 9858, 0);
                        return;
                    }

                    case 32534: {
                        /**
                         * Bryophyta boss gate
                         */
                        c.start(new DialogueBuilder(c).statement("Warning! You're about to enter an instanced area, anything left on",
                                "the ground when you leave will be lost. Would you like to continue?").

                                option("Are you sure you wish to open it?",
                                        new DialogueOption("Yes, let's go!", player -> {
                                            if (!player.getItems().playerHasItem(Bryophyta.KEY, 1)) {
                                                /**
                                                 * Requires mossy key.
                                                 */
                                                player.sendMessage("It's locked!");
                                                player.getPA().closeAllWindows();
                                                return;
                                            }
                                            new Bryophyta().enter(player);
                                            player.getPA().closeAllWindows();

                                        }),
                                        new DialogueOption("I don't think I'm quite ready yet.", plr -> {
                                            plr.getPA().closeAllWindows();
                                        })));
                        return;
                    }
                    case 57289: {
                        /**
                         * Doom of Mokhaiotl boss gate
                         */
                        c.start(new DialogueBuilder(c).statement("Warning! You're about to enter an instanced area, anything left on",
                                        "the ground when you leave will be lost. Would you like to continue?").

                                option("Are you sure you wish to open it?",
                                        new DialogueOption("Yes, let's go!", player -> {
                                            new DoomofMokhaiotlInstance().enter(player);
                                            player.getPA().closeAllWindows();

                                        }),
                                        new DialogueOption("I don't think I'm quite ready yet.", plr -> {
                                            plr.getPA().closeAllWindows();
                                        })));
                        return;
                    }
                    case 58439: {
                        /**
                         * shellbane gryphon boss gate
                         */
                        c.start(new DialogueBuilder(c).statement("Warning! You're about to enter an instanced area, anything left on",
                                        "the ground when you leave will be lost. Would you like to continue?").

                                option("Are you sure you wish to open it?",
                                        new DialogueOption("Yes, let's go!", player -> {
                                            // Check if on gryphon task OR is donator
                                            if (!player.getSlayer().onTask("gryphon") && !player.getRights().isOrInherits(Right.DONATOR)) {
                                                player.sendMessage("You must be on a gryphon slayer task to enter this cave.");
                                                player.getPA().closeAllWindows();
                                                return;
                                            }

                                   new ShellbaneGryphonInstance().enter(player);

                                            player.getPA().closeAllWindows();
                                        }),
                                        new DialogueOption("I don't think I'm quite ready yet.", plr -> {
                                            plr.getPA().closeAllWindows();
                                        })));
                        return;
                    }
                    case 537: {
                        /**
                         * kraken
                         */
                        c.start(new DialogueBuilder(c).statement("Warning! You're about to enter an instanced area, anything left on",
                                        "the ground when you leave will be lost. Would you like to continue?").

                                option("Are you sure you wish to open it?",
                                        new DialogueOption("Yes, let's go!", player -> {
                                            if (!player.getSlayer().onTask("kraken")) {
                                                player.sendMessage("You must be on a kraken slayer task to enter this cave.");
                                                player.getPA().closeAllWindows();
                                                return;
                                            }
                                            new KrakenInstance().enter(player);
                                            player.getPA().closeAllWindows();
                                        }),
                                        new DialogueOption("I don't think I'm quite ready yet.", plr -> {
                                            plr.getPA().closeAllWindows();
                                        })));
                        return;
                    }
                    case Vardorvis.ENTRY_OBJECT_ID:
                    case Vardorvis.ENTRY_PARENT_ID: {
                        if (worldObject.x != 1118 || worldObject.y != 3428 || c.getHeight() != 0
                                || c.getInstance() != null || c.getX() > 1118) {
                            return;
                        }
                        c.start(new DialogueBuilder(c).statement("Warning! You're about to enter an instanced area, anything left on",
                                        "the ground when you leave will be lost. Would you like to continue?")
                                .option("Enter Vardorvis' lair?",
                                        new DialogueOption("Enter", player -> {
                                            new Vardorvis().enter(player);
                                            player.getPA().closeAllWindows();
                                        }),
                                        new DialogueOption("Nevermind.", player -> player.getPA().closeAllWindows())));
                        return;
                    }

                    case Brutus.ENTRY_OBJECT_ID:
                    case Brutus.ENTRY_OBJECT_ID_ALT: {
                        if (c.getInstance() != null) {
                            c.sendMessage("You can't use that from inside an instance.");
                            return;
                        }

                        c.start(new DialogueBuilder(c).statement("Warning! You're about to enter an instanced area, anything left on",
                                "the ground when you leave will be lost. Would you like to continue?")
                                .option("Enter Brutus' lair?",
                                        new DialogueOption("Yes", player -> {
                                            if (player.getInstance() != null) {
                                                player.sendMessage("You can't use that from inside an instance.");
                                                player.getPA().closeAllWindows();
                                                return;
                                            }
                                            new Brutus().enter(player);
                                            player.getPA().closeAllWindows();
                                        }),
                                        new DialogueOption("Nevermind.", player -> player.getPA().closeAllWindows())));
                        return;
                    }

                    case Leviathan.ENTRY_OBJECT_ID: {
                        c.start(new DialogueBuilder(c).statement("Warning! You're about to enter an instanced area, anything left on",
                                        "the ground when you leave will be lost. Would you like to continue?")
                                .option("Enter The Leviathan?",
                                        new DialogueOption("Enter", player -> {
                                            new Leviathan().enter(player);
                                            player.getPA().closeAllWindows();
                                        }),
                                        new DialogueOption("Nevermind.", player -> player.getPA().closeAllWindows())));
                        return;
                    }

                    case 11806: {
                        /**
                         * Exit varrock sewers
                         */
                        c.getPA().movePlayer(3236, 3458, 0);
                        return;
                    }

                    case 16683: // ladder in edge general store up
                        if (c.objectX == 3083 && c.objectY == 3513) {
                            c.climbLadderTo(new Position(3083, 3512, 1));
                        }
                        break;


                    case 33222:
                        if (!HesporiSpawner.isSpawned()) {
                            c.sendMessage("@red@You cannot do this right now.");
                            return;
                        }
                        if (Hespori.TOXIC_GEM_AMOUNT < 80) {
                            c.sendMessage("@red@You need to lower Hespori's defence first.");
                            return;
                        }
                        break;
                    case 33223:
                        if (!HesporiSpawner.isSpawned()) {
                            c.sendMessage("@red@You cannot do this right now.");
                            return;
                        }
                        if (Hespori.TOTAL_ESSENCE_BURNED < Hespori.ESSENCE_REQUIRED) {
                            c.sendMessage("Hespori requires " + (Hespori.ESSENCE_REQUIRED - Hespori.TOTAL_ESSENCE_BURNED) + " " +
                                    "more essence to be burned.");
                            return;
                        }
                        break;
                    case 1206:
                        if (!HesporiSpawner.isSpawned()) {
                            c.sendMessage("@red@You cannot do this right now.");
                            return;
                        }
                        break;
//                    case 33730:
//                        int randomTele = 1;
//                        if (c.getItems().playerHasItem(Hespori.KEY)) {
//                            c.getPA().spellTeleport(3072 + randomTele, 3499 + randomTele, 0, false);
//                            return;
//                        }
//                        break;

					case 29487:
					case 29486: {
						boolean locked = !c.getItems().playerHasItem(OborInstance.KEY);
						if (locked) {
							c.sendMessage("The gate is locked shut.");
							return;
						}
						/**
						 * Obor boss gate
						 */
						c.start(new DialogueBuilder(c).option("Enter Obor's Lair?",
										new DialogueOption("Yes.", player -> {
											if (locked) {
												/**
												 * Requires giant key
												 */
												c.sendMessage("The gate is locked shut.");
												player.getPA().closeAllWindows();
												return;
											}
											new OborInstance().begin(player);
											player.getPA().closeAllWindows();

										}),
										new DialogueOption("No.", plr -> {
											plr.getPA().closeAllWindows();
										})));
						return;
					}
//					case 190:
//						c.canLeaveHespori = false;
//						c.objectDistance = 3;
//						if (Boundary.isIn(c, Boundary.HESPORI_ENTRANCE)) {
//							if  (c.playerLevel[19] < 50 || c.playerLevel[8] < 50 || c.playerLevel[14] < 50
//									|| c.playerLevel[20] < 50 || c.playerLevel[12] < 50 ) {
//								c.sendMessage("You need a level of 50 in Farming, Crafting, Firemaking, Runecrafting, Mining,");
//								c.sendMessage("& Woodcutting to participate in this event. Use @red@::hespori @bla@to open the guide.");
//								return;
//							}
//							if (HesporiSpawner.isSpawned()) {
//								c.canLeaveHespori = false;
//								if (c.getRights().isOrInherits(Right.HC_IRONMAN)){
//									c.sendMessage("@bla@[@red@HC WARNING@bla] This area is not safe for HCs and teleports are not allowed!");
//									c.sendMessage("@bla@[@red@HC WARNING@bla] You have been warned.");
//								}
//								c.sendMessage("@red@Gather tools from the crate box to fight Hespori if you didn't bring any!");
//								c.getPA().movePlayer(3065, 3505);
//								return;
//							} else {
//								c.sendMessage("The Hespori World Event is currently not active.");
//								return;
//							}
//						} else if (Boundary.isIn(c, Boundary.HESPORI_EXIT)) {
//							if (c.getItems().playerHasItem(9698) || c.getItems().playerHasItem(9699)
//									|| c.getItems().playerHasItem(23778) || c.getItems().playerHasItem(23783)
//									|| c.getItems().playerHasItem(9017)) {
//								c.getItems().deleteItem2(9698, 28);
//								c.getItems().deleteItem2(9699, 28);
//								c.getItems().deleteItem2(23778, 28);
//								c.getItems().deleteItem2(923783, 28);
//								c.getItems().deleteItem2(9017, 28);
//							}
//							c.getPA().movePlayer(3068, 3505);
//							return;
//						}
//						break;
                    case 4550:
                        c.objectDistance = 3;
                        c.sendMessage("@blu@Use @red@::mbox @blu@to see possible rewards!");
                        break;
                    case 30720:
                        c.objectDistance = 3;
                        c.sendMessage("@blu@Use @red@::mbox @blu@to see possible rewards!");
                        if (c.getItems().freeSlots() < 3) {
                            c.objectDistance = 3;
                            c.getDH().sendStatement("@red@You need at least 3 free slot to open this.");
                            return;
                        }
                        if (c.getItems().playerHasItem(FragmentOfSeren.KEY, 1)) {
                            c.objectDistance = 3;
                            c.getEventCalendar().progress(EventChallenge.OPEN_X_WILDY_CHESTS);
                            new SerenChest().roll(c);
                            return;
                        }
                        if (c.getItems().playerHasItem(TheUnbearable.KEY, 1)) {
                            c.objectDistance = 3;
                            c.getEventCalendar().progress(EventChallenge.OPEN_X_WILDY_CHESTS);
                            new UnbearableChest().roll(c);
                            return;
                        }
                        c.getDH().sendStatement("You need a tower key to open this.");
                        break;
                    case 28686:
                        c.objectDistance = 3;
                        break;
                    case 26738:
                    case 26739:
                    case 26740:
                        if (c.objectId == 26739 && c.objectX == 3430 && c.objectY == 4824) {
                            return;
                        }
                        if (Boundary.isIn(c, Boundary.WG_Boundary)) {
                            WGManager.getSingleton().leaveLobby(c, false);
                            return;
                        }
//                        c.getPA().movePlayer(new Coordinate(3080, 3510));
                        TourneyManager.getSingleton().leaveLobby(c, false);
                        break;

                    case 29778, 11756, 4551, 4553, 4555, 4557, 23556, 677, 21578, 6461, 6462, 26645, 26646, 26762,
                         26763, 11374, 26567, 26568, 26569, 11406, 11430, 26766, 1759, 1761, 1753, 14918, 1754, 11819,
                         11826, 1751, 7471, 11377, 11375, 11376, 10817, 10595, 10596, 29082, 7811, 28893, 11727, 14833,
                         14834, 14835, 14836, 14841, 14844, 14845, 14848, 14846, 14894, 14847, 14897, 14899, 14901,
                         14903, 14904, 14905, 14911, 14919, 14920, 14921, 14922, 14923, 14924, 14928, 14932, 14929,
                         14930, 14931:
                        c.objectDistance = 4;
                        break;
                    case 2996:
                        c.objectDistance = 1;
                        break;
                    case 29777:
                    case 29734:
                    case 10777:

                    case 31624:
                        c.objectDistance = 4;
                        break;
                    case 28562:
                    case 33320:
                        c.objectDistance = 4;
                        break;
                    case 8929:
                        c.objectDistance = 4;
                        break;
                    case 36691:
                    case 36556:
                    case 36692:
                    case 36693:
                    case 36694:
                    case 36695:
                    case 30283:
                        if (c.getInferno() != null) {
                            c.getInferno().leaveGame();
                        }
                        break;
                    case 25016:
                    case 25017:
                    case 25018:
                    case 25029:
                        PuroPuro.magicalWheat(c, worldObject);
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
                    case 31556:
                    case 36201:
                        c.objectDistance = 3;
                        break;
                    case 11633:// al kharid
                        if (c.playerLevel[16] < 20) {
                            c.sendMessage("You need an Agility level of 20 to pass this.");
                            return;
                        }
                        c.objectDistance = 4;
                        break;
                    case 14412:// varrock
                        if (c.playerLevel[16] < 30) {
                            c.sendMessage("You need an Agility level of 30 to pass this.");
                            return;
                        }
                        c.objectDistance = 4;
                        break;
                    case 14843:// canafis
                        if (c.playerLevel[16] < 40) {

                            c.sendMessage("You need an Agility level of 40 to pass this.");
                            return;
                        }
                        c.objectDistance = 4;
                        break;
                    case 14898:// falador
                        if (c.playerLevel[16] < 50) {
                            c.sendMessage("You need an Agility level of 50 to pass this.");
                            return;
                        }
                        c.objectDistance = 4;
                        break;
                    case 14927:// seers
                        if (c.playerLevel[16] < 60) {
                            c.sendMessage("You need an Agility level of 60 to pass this.");
                            return;
                        }
                        c.objectDistance = 4;
                        break;
                    case 14935:// pollnivneach
                        if (c.playerLevel[16] < 70) {
                            c.sendMessage("You need an Agility level of 70 to pass this.");
                            return;
                        }
                        c.objectDistance = 4;
                        break;
                    case 14946:// rellekka
                        if (c.playerLevel[16] < 80) {
                            c.sendMessage("You need an Agility level of 80 to pass this.");
                            return;
                        }
                        c.objectDistance = 4;
                        break;
                    case 15608:// ardougne
                        if (c.playerLevel[16] < 90) {
                            c.sendMessage("You need an Agility level of 90 to pass this.");
                            return;
                        }
                        c.objectDistance = 4;
                        break;
                    case 11701:
                        c.getPA().startTeleport(2202, 3056, 0, "modern", false);
                        break;
                    case 9398:// deposit
                        c.getPA().sendFrame126("The Bank of " + Configuration.SERVER_NAME + " - Deposit Box", 7421);
                        c.getPA().sendFrame248(4465, 197);// 197 just because you can't
                        c.getItems().sendInventoryInterface(7423);
                        break;
/*                    case 29735:// Basic training
                        if (c.objectX != 3306 && c.objectY != 5174) {
                            c.getPA().movePlayer(2634, 5069, 0);
                            c.sendMessage("Welcome to the Basic training dungeon, you can find basic monsters here!");
                        }
                        break;*/
                    case 6450:// Basic training ladder
                        c.getPA().movePlayer(1644, 3673, 0);
                        break;
                    case 27785:
                        c.getDH().sendDialogues(70300, -1);
                        break;
                    case 26709:// strongholdslayer cave
                        c.getPA().movePlayer(2429, 9825, 0);
                        c.sendMessage("Welcome to the Stronghold slayer cave, you can find many slayer monsters here!");
                        break;
                    case 26710:// strongholdslayer caveexit
                    case 27258:
                        c.getPA().movePlayer(2430, 3425, 0);
                        break;
                    case 28892:// catacomb agility
                        if (c.playerLevel[16] < 34) {
                            c.sendMessage("You need an Agility level of 34 to pass this.");
                            return;
                        }
                        if (c.absX == 1648) {
                            AgilityHandler.delayEmote(c, "CRAWL", 1646, 10000, 0, 2);
                        } else if (c.absX == 1716) {
                            AgilityHandler.delayEmote(c, "CRAWL", 1706, 10078, 0, 2);
                        } else if (c.absX == 1706) {
                            AgilityHandler.delayEmote(c, "CRAWL", 1716, 10056, 0, 2);
                        } else if (c.absX == 1646) {
                            AgilityHandler.delayEmote(c, "CRAWL", 1648, 10009, 0, 2);
                        }
                        break;
                    case 30175:// Stronghold short
                        if (c.playerLevel[16] < 72) {
                            c.sendMessage("You need an Agility level of 72 to pass this.");
                            return;
                        }
                        if (c.absX == 2429) {
                            AgilityHandler.delayEmote(c, "CRAWL", 2435, 9806, 0, 2);
                        } else if (c.absX == 2435) {
                            AgilityHandler.delayEmote(c, "CRAWL", 2429, 9806, 0, 2);
                        }
                        break;

                    case 23566:// rune and addy dragons
                        if (c.absY == 9963) {// rune
                            c.getPA().movePlayer(3120, 9970, 0);
                        } else if (c.absY == 9970) {// addy
                            c.getPA().movePlayer(3120, 9963, 0);
                        }
                        break;
                    case 535:// Smoke Devil Entrance
                        if (c.absX == 2379) {
                            AgilityHandler.delayEmote(c, "CRAWL", 2376, 9452, 0, 2);
                        }
                        break;
                    case 536:// Smoke Devil Exit
                        if (c.absX == 2376) {
                            AgilityHandler.delayEmote(c, "CRAWL", 2379, 9452, 0, 2);
                        }
                        break;
                    /*
                     * case 17385://taveryly exit AgilityHandler.delayEmote(c, "CLIMB_UP", 1662,
                     * 3529, 0, 2); break;
                     */
                    case 1738:// tav entrance
                        AgilityHandler.delayEmote(c, "CLIMB_DOWN", 2884, 9798, 0, 2);
                        break;
                    case 2123:// relleka entrance
                        AgilityHandler.delayFade(c, "CRAWL", 2808, 10002, 0, "You crawl into the entrance.",
                                "and you end up in a dungeon.", 3);
                        c.sendMessage("Welcome to the Relleka slayer dungeon, find many slayer tasks here.");
                        break;
                    case 2268:// ice dung exit
                        AgilityHandler.delayEmote(c, "CLIMB_UP", 1651, 3619, 0, 2);
                        break;
                    case 2141:// leave fremennik dungeon
                        c.getPA().movePlayer(2796,3615, 0);
                        break;
                    /*
                     * case 29734://dgorillas if (c.objectX == 1349 && c.objectY == 3591) {
                     * c.getPA().movePlayer(2130, 5646, 0); c.
                     * sendMessage("Welcome to the Demonic Gorilla's Dungeon, try your luck for a heavy frame!"
                     * ); } break;
                     */
                    case 28687:// dgexit
                        c.getPA().movePlayer(1348, 3590, 0);
                        break;
                    case 4153:// corpexit
                        c.getPA().movePlayer(1547, 3571, 0);
                        break;
                    case 2544:// daggentrence
                        c.getPA().movePlayer(2446, 10147, 0);
                        break;

                    case 2823:// mdragsentrance
                        AgilityHandler.delayFade(c, "CRAWL", 1746, 5323, 0, "You crawl into the entrance.",
                                "and you end up in a dungeon.", 3);
                        c.sendMessage("Welcome to the Mith Dragons Cave, try your luck for a visage or d full helm!");
                        break;
                    case 25337:// mdragsexit
                        c.getPA().movePlayer(1792, 3709, 0);
                        break;

                    case 31561:
                        c.objectDistance = 2;
                        break;
                    case 1733:
                    case 10779:
                        c.objectYOffset = 2;
                        break;
                    case 14938:
                    case 14403:
                    case 14404:
                    case 11634:
                    case 14409:
                    case 14398:
                    case 14399:
                    case 14413:
                    case 14414:
                    case 14832:
                    case 14402:
                        c.objectDistance = 4;
                        break;
                    case 14936:
                    case 14937:
                    case 14939:
                    case 14940:
                    case 14941:
                    case 14944:
                    case 14945:
                    case 6260:
                    case 14947:
                    case 14987:
                    case 14990:
                    case 14991:
                    case 14992:
                    case 14994:
                    case 15609:
                    case 26635:
                    case 15610:
                    case 15611:
                    case 28912:
                    case 15612:
                        c.objectDistance = 4;
                        break;
                    case 29312:
                    case 29314:
                    case 29313:
                    case 31925:
                        c.objectDistance = 2;
                        break;
                    case 31858:
                        c.objectYOffset = 1;
                        break;
                    case 23131:
                    case 26366: // Godwars altars
                    case 26365:
                    case 26364:
                    case 26363:
                    case 678:
                    case 16466:
                    case 23569:
                    case 23568:
                    case 23132:
                    case 29730:
                    case 29729:
                    case 29728:
                        c.objectDistance = 5;
                        break;
                    case 3044:
                    case 21764:
                    case 17010:
                    case 2561:
                    case 2562:
                    case 2563:
                    case 2564:
                    case 2565:
                    case 17068:
                    case 27057:
                        c.objectDistance = 6;
                        break;
                    case 5094:
                    case 5096:
                    case 5097:
                    case 5098:
                    case 14912:
                    case 16511:
                    case 34773:
                        c.objectDistance = 7;
                        break;

                    case 26503:
                        c.objectDistance = 1;
                        break;
                    case 26518:
                        c.objectDistance = 1;
                        break;
                    case 26380:
                        c.objectDistance = 9;
                        break;
                    case 26502:
                        c.objectDistance = 1;
                        break;
                    case 20720:
                    case 20721:
                    case 20722:
                    case 20770:
                    case 20771:
                    case 20772:
                    case 10778:
                    case 27255:
                    case 31557:
                    case 24303:
                    case 2144:
                    case 1549:

                        c.objectDistance = 3;
                        break;
                    case 7674:
                        c.objectDistance = 2;
                        break;
                    case 11758:
                    case 11764:
                    case 11762:
                    case 11759:
                    case 1756:
                    case 26724:
                        c.objectDistance = 5;
                        break;
                    case 23271:
                        c.objectDistance = 5;
                        break;
                    case 2491:
                        c.objectDistance = 10;
                        break;
                    case 245:
                        c.objectYOffset = -1;
                        c.objectDistance = 0;
                        break;
                    case 272:
                        c.objectYOffset = 1;
                        c.objectDistance = 0;
                        break;
                    case 273:
                        c.objectYOffset = 1;
                        c.objectDistance = 0;
                        break;
                    case 246:
                        c.objectYOffset = 1;
                        c.objectDistance = 0;
                        break;
                    case 4493:
                    case 4494:
                    case 4496:
                    case 4495:
                        c.objectDistance = 5;
                        break;

                    case 10229:
                    case 6522:
                    case 11734:
                    case 11833:
                    case 11834:
                        c.objectDistance = 7;
                        break;
                    case 29681:
                    case 29682:
                        if (c.objectX == 1570 && c.objectY == 3484)
                            c.objectYOffset = 1;
                        break;
                    case 8959:
                        c.objectYOffset = 1;
                        break;
                    case 4417:
                        if (c.objectX == 2425 && c.objectY == 3074)
                            c.objectYOffset = 2;
                        break;
                    case 4420:
                        if (c.getX() >= 2383 && c.getX() <= 2385) {
                            c.objectYOffset = 1;
                        } else {
                            c.objectYOffset = -2;
                        }
                        break;
                    case 6552:
                    case 409:
                    case 34855:
                    case 4008:
                    case 18818:
                    case 40877:
                    case 28900:
                    case 12941:
                        c.objectDistance = 3;
                        break;
                    case 2114:
                    case 2118:
                    case 2119:
                    case 2120:
                    case 16509:
                    case 21725:
                    case 21727:
                    case 23104:
//                    case 1728:
//                    case 1727:
                    case 1569:
                    case 1568:
                        c.objectDistance = 4;
                        break;
                    case 2879:
                    case 2878:
                        c.objectDistance = 3;
                        break;
                    case 29668:
                    case 29670:
                        if (c.objectX == 1572)
                            c.objectXOffset = 1;
                        else if (c.objectY == 3494)
                            c.objectYOffset = 1;
                        break;
                    case 2558:
                        c.objectDistance = 0;
                        if (c.absX > c.objectX && c.objectX == 3044)
                            c.objectXOffset = 1;
                        if (c.absY > c.objectY)
                            c.objectYOffset = 1;
                        if (c.absX < c.objectX && c.objectX == 3038)
                            c.objectXOffset = -1;
                        break;
                    case 9356:
                        c.objectDistance = 2;
                        break;
                    case 5959:
                    case 1815:
                    case 5960:
                    case 1816:
                        c.objectDistance = 0;
                        break;
                    case 9293:
                        c.objectDistance = 2;
                        break;
                    case 4418:
                        if (c.objectX == 2374 && c.objectY == 3131)
                            c.objectYOffset = -2;
                        else if (c.objectX == 2369 && c.objectY == 3126)
                            c.objectXOffset = 2;
                        else if (c.objectX == 2380 && c.objectY == 3127)
                            c.objectYOffset = 2;
                        else if (c.objectX == 2369 && c.objectY == 3126)
                            c.objectXOffset = 2;
                        else if (c.objectX == 2374 && c.objectY == 3131)
                            c.objectYOffset = -2;
                        break;
                    case 36917:
                        c.objectDistance = 2;
                        break;
                    case 9706:
                        c.objectDistance = 0;
                        c.objectXOffset = 1;
                        break;
                    case 9707:
                        c.objectDistance = 1;
                        c.objectYOffset = -1;
                        break;
                    case 4419:
                    case 6707: // verac
                        c.objectYOffset = 3;
                        break;
                    case 6823:
                        c.objectDistance = 2;
                        c.objectYOffset = 1;
                        break;
                    case 6706: // torag
                        c.objectXOffset = 2;
                        break;
                    case 6772:
                        c.objectDistance = 2;
                        c.objectYOffset = 1;
                        break;
                    case 6705: // karils
                        c.objectYOffset = -1;
                        break;
                    case 6822:
                        c.objectDistance = 2;
                        c.objectYOffset = 1;
                        break;
                    case 6704: // guthan stairs
                        c.objectYOffset = -1;
                        break;
                    case 6773:
                        c.objectDistance = 2;
                        c.objectXOffset = 1;
                        c.objectYOffset = 1;
                        break;
                    case 6703: // dharok stairs
                        c.objectXOffset = -1;
                        break;
                    case 6771:
                        c.objectDistance = 2;
                        c.objectXOffset = 1;
                        c.objectYOffset = 1;
                        break;
                    case 6702: // ahrim stairs
                        c.objectXOffset = -1;
                        break;
                    case 6821:
                        c.objectDistance = 2;
                        c.objectXOffset = 1;
                        c.objectYOffset = 1;
                        break;
                    case 3192:
                        c.objectDistance = 7;
                        break;
                    case 1276:
                    case 1278:// trees
                    case 1279:
                    case 1281: // oak
                    case 1758:
                    case 1760:
                    case 1750:
                    case 9036:
                    case 3037:
                    case 29763:
                    case 11761:
                    case 11763:
                    case 11755:
                    case 1308: // willow
                    case 1307: // maple
                    case 1309: // yew
                    case 1306: // yew
                    case 10820:
                    case 10833:
                    case 10834:
                    case 10832:
                    case 10822:
                    case 10829: // willow
                    case 10819: // willow
                    case 10831: // willow
                    case 10828:
                    case 8513:
                    case 8512:
                    case 8511:
                    case 8510:
                    case 8509:
                    case 8508:
                    case 8507:
                    case 8506:
                    case 8504:
                    case 8503:
                    case 5121:
                    case 4536:
                    case 8441:
                    case 8442:
                    case 8443:
                    case 8444:
                    case 8440:
                    case 8439:
                    case 8438:
                    case 8437:
                    case 8436:
                    case 8435:
                    case 5126:
                    case 4674:
                    case 4535:
                    case 14751:
                    case 14752:
                    case 14753:
                    case 14754:
                        c.objectDistance = 3;
                        break;
                    case 11663:
                        c.objectDistance = 15;
                        break;
                    default:
                        c.objectDistance = 1;
                        c.objectXOffset = 0;
                        c.objectYOffset = 0;
                        break;
                }
                c.getActions().firstClickObject(c.objectId, c.objectX, c.objectY);
                break;
            case 2:
                if (c.debugMessage) {
                    c.sendMessage("Object Option Two: " + c.objectId + "  ObjectX: " + c.objectX + "  objectY: " + c.objectY
                            + " Xoff: " + (c.getX() - c.objectX) + " Yoff: " + (c.getY() - c.objectY));
                }
                if (Cannon.clickObject(c, c.objectId, new Position(c.objectX, c.objectY, c.getHeight()), 2)) {
                    return;
                }
                if (io.xeros.content.dwarfleaguecannon.Cannon.clickObject(c, c.objectId, new Position(c.objectX, c.objectY, c.getHeight()), 2)) {
                    return;
                }
                if (OurianaBanker.clickObject(c, c.objectId, option)) {
                    return;
                }

                c.getFarming().handleObjectClick(c.objectId, c.objectX, c.objectY, 2);
                switch (c.objectId) {

                    case 40949:
                    case 2030: // Allows for the furnace to be used from the other side too
                        c.objectDistance = 4;
                        c.objectXOffset = 3;
                        c.objectYOffset = 3;
                        break;

                    case 2561:
                    case 2562:
                    case 2563:
                    case 2564:
                    case 2565:
                    case 2478:
                    case 2483:
                    case 2484:
                    case 11734:
                    case 11731:
                    case 11732:
                    case 23104:
                    case 24009:
                    case 14011:
                    case 7811:
                    case 28900:
                    case 29165:
                    case 10834:
                        c.objectDistance = 3;
                        break;
                    case 4874:// theiving stalls
                    case 4875:
                    case 4876:
                    case 4877:
                    case 4878:
                        c.objectDistance = 1;
                        break;
                    case 6163:
                    case 6165:
                    case 6166:
                    case 6164:
                    case 6162:
                        break;
                    case 29777:
                    case 29734:
                    case 10777:

                        c.objectDistance = 4;
                        break;
                    case 28562:
                    case 33320:
                        c.objectDistance = 4;
                        break;
                    case 3192:
                        c.objectDistance = 7;
                        break;
                    default:
                        c.objectDistance = 1;
                        c.objectXOffset = 0;
                        c.objectYOffset = 0;
                        break;

                }
                c.getActions().secondClickObject(c.objectId, c.objectX, c.objectY);
                break;
            case 3:
                if (c.debugMessage) {
                    c.sendMessage("Object Option Three: " + c.objectId + "  ObjectX: " + c.objectX + "  objectY: "
                            + c.objectY + " Xoff: " + (c.getX() - c.objectX) + " Yoff: " + (c.getY() - c.objectY));
                }
                if (Cannon.clickObject(c, c.objectId, new Position(c.objectX, c.objectY, c.getHeight()), 3)) {
                    return;
                }
                if (io.xeros.content.dwarfleaguecannon.Cannon.clickObject(c, c.objectId, new Position(c.objectX, c.objectY, c.getHeight()), 3)) {
                    return;
                }
                c.getFarming().handleObjectClick(c.objectId, c.objectX, c.objectY, 3);
                switch (c.objectId) {

                    case 7811:
                        c.objectDistance = 3;
                        break;
                    case 29777:
                    case 29734:
                    case 10777:

                        c.objectDistance = 4;

                        break;
                    case 28562:
                    case 33320:
                        c.objectDistance = 4;

                        break;
                    default:
                        c.objectDistance = 1;
                        c.objectXOffset = 0;
                        c.objectYOffset = 0;
                        break;
                }
                c.getActions().thirdClickObject(c.objectId, c.objectX, c.objectY);
                break;
            case 4:
                if (c.debugMessage) {
                    c.sendMessage("Object Option Four: " + c.objectId + "  ObjectX: " + c.objectX + "  objectY: "
                            + c.objectY + " Xoff: " + (c.getX() - c.objectX) + " Yoff: " + (c.getY() - c.objectY));
                }
                switch (c.objectId) {

                    default:
                        c.objectDistance = 1;
                        c.objectXOffset = 0;
                        c.objectYOffset = 0;
                        break;
                }
                c.getActions().fourthClickObject(c.objectId, c.objectX, c.objectY);
                break;
            case 5:
                if (c.debugMessage) {
                    c.sendMessage("Object Option five: " + c.objectId + "  ObjectX: " + c.objectX + "  objectY: "
                            + c.objectY + " Xoff: " + (c.getX() - c.objectX) + " Yoff: " + (c.getY() - c.objectY));
                }
                switch (c.objectId) {

                    default:
                        c.objectDistance = 1;
                        c.objectXOffset = 0;
                        c.objectYOffset = 0;
                        break;
                }
                c.getActions().fifthClickObject(c.objectId, c.objectX, c.objectY);
                break;
        }
    }
}
