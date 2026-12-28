package io.xeros.content.bosses.wintertodt;

import io.xeros.Server;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.skills.firemake.LogData;
import io.xeros.model.Animation;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ImmutableItem;
import io.xeros.model.world.objects.GlobalObject;

public class WintertodtActions {

    public static boolean handleObjects(GlobalObject obj, Player player, int option) {
        if (!Wintertodt.started) {
            return false;
        }

        if (obj.getObjectId() == Wintertodt.BURNING_BRAZIER) {
            if (!activeCheck(player)) {
                return true;
            }

            if (player.getItems().playerHasItem(Wintertodt.BRUMA_KINDLING)) {
                feedBrazier(player, obj, Wintertodt.BRUMA_KINDLING, Wintertodt.FEED_KINDLING_POINTS);
            } else if (player.getItems().playerHasItem(Wintertodt.BRUMA_ROOT)) {
                feedBrazier(player, obj, Wintertodt.BRUMA_ROOT, Wintertodt.FEED_ROOT_POINTS);
            } else {
                player.sendMessage("You don't have any Bruma roots or kindling in your inventory.");
            }
            return true;
        } else if (obj.getObjectId() == Wintertodt.EMPTY_BRAZIER) {
            if (!activeCheck(player)) {
                return true;
            }

            NPC pyromancer = Wintertodt.getPyromancerForObject(obj.getPosition());
            if (pyromancer != null && pyromancer.getNpcId() == Wintertodt.INCAPACITATED_PYROMANCER) {
                player.sendMessage("You must heal the pyromancer before relighting this brazier.");
                return true;
            }

            if (player.getItems().hasItemOnOrInventory(20720) || player.getItems().hasItemOnOrInventory(590)) {
                Server.getGlobalObjects().remove(Wintertodt.EMPTY_BRAZIER, obj.getX(), obj.getY(), obj.getHeight());
                Server.getGlobalObjects().add(new GlobalObject(Wintertodt.BURNING_BRAZIER, obj.getX(), obj.getY(), obj.getHeight(), 0, 10, -1));
                player.startAnimation(733);
                player.getPA().addSkillXPMultiplied(25, Skill.FIREMAKING.getId(), true);
                Wintertodt.addPoints(player, Wintertodt.LIGHT_BRAZIER_POINTS);
                player.sendMessage("You light the brazier.");
            } else {
                player.sendMessage("You need a tinderbox or bruma torch to light that brazier.");
            }
            return true;
        } else if (obj.getObjectId() == Wintertodt.BROKEN_BRAZIER) {
            if (!activeCheck(player)) {
                return true;
            }

            if (!player.getItems().playerHasItem(2347)) {
                player.sendMessage("You need a hammer to repair that brazier.");
                return true;
            }

            Server.getGlobalObjects().remove(Wintertodt.BROKEN_BRAZIER, obj.getX(), obj.getY(), obj.getHeight());
            Server.getGlobalObjects().add(new GlobalObject(Wintertodt.EMPTY_BRAZIER, obj.getX(), obj.getY(), obj.getHeight(), 0, 10, -1));
            player.startAnimation(3676);
            player.getPA().addSkillXPMultiplied(10, Skill.CONSTRUCTION.getId(), true);
            Wintertodt.addPoints(player, Wintertodt.REPAIR_BRAZIER_POINTS);
            player.sendMessage("You repair the brazier.");
            return true;
        }

        switch (obj.getObjectId()) {
            case 29315:
                if (!activeCheck(player)) {
                    return true;
                }
                pickHerbs(player);
                return true;
            case 29326:
                if (!activeCheck(player)) {
                    return true;
                }
                jumpGap(player, obj);
                return true;
            case 29316:
                if (!activeCheck(player)) {
                    return true;
                }
                singleItemCrate(player, 2347);
                return true;
            case 29317:
                if (!activeCheck(player)) {
                    return true;
                }
                singleItemCrate(player, 946);
                return true;
            case 29318:
                if (!activeCheck(player)) {
                    return true;
                }
                singleItemCrate(player, 1351);
                return true;
            case 29319:
                if (!activeCheck(player)) {
                    return true;
                }
                singleItemCrate(player, 590);
                return true;
            case 29320:
                if (!activeCheck(player)) {
                    return true;
                }
                switch (option) {
                    case 1:
                        potionCrate(player, 1);
                        return true;
                    case 2:
                        potionCrate(player, 5);
                        return true;
                    case 3:
                        potionCrate(player, 10);
                        return true;
                    default:
                        return true;
                }
            default:
                return false;
        }
    }

    public static boolean handleNpcOption(Player player, NPC npc, int option) {
        if (option != 1) {
            return false;
        }

        if (npc.getNpcId() != Wintertodt.PYROMANCER && npc.getNpcId() != Wintertodt.INCAPACITATED_PYROMANCER) {
            return false;
        }

        return Wintertodt.helpPyromancer(player, npc);
    }

    public static boolean useItemOnPyro(Player player, GameItem item, NPC npc) {
        return false;
    }

    public static boolean useItemOnItem(Player player, int itemUsed, int usedWith) {
        if (itemUsed == Wintertodt.BRUMA_ROOT && usedWith == 946 || itemUsed == 946 && usedWith == Wintertodt.BRUMA_ROOT) {
            if (!activeCheck(player)) {
                return true;
            }

            if (!CycleEventHandler.getSingleton().getEvents().isEmpty()) {
                CycleEventHandler.getSingleton().stopEvents(player);
            }

            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (player.isDisconnected()) {
                        container.stop();
                        return;
                    }

                    if (!player.getItems().playerHasItem(Wintertodt.BRUMA_ROOT)) {
                        player.sendMessage("You run out of bruma roots.");
                        container.stop();
                        return;
                    }

                    player.startAnimation(1248);
                    player.getItems().deleteItem2(Wintertodt.BRUMA_ROOT, 1);
                    player.getPA().addSkillXPMultiplied(10, Skill.FLETCHING.getId(), true);
                    player.getItems().addItem(Wintertodt.BRUMA_KINDLING, 1);
                }
            }, 2);
            return true;
        }

        return false;
    }

    private static void potionCrate(Player player, int amount) {
        if (player.getInventory().freeInventorySlots() < amount) {
            player.sendMessage("Not enough space in your inventory.");
            return;
        }

        amount = Math.min(player.getInventory().freeInventorySlots(), amount);
        player.getItems().addItem(Wintertodt.REJUV_POT, amount);
        player.sendMessage("You take the unfinished potion" + (amount > 1 ? "s" : "") + " from the chest.");
    }

    private static void singleItemCrate(Player player, int item) {
        if (player.getInventory().containsAll(new ImmutableItem(item, 1))) {
            player.sendMessage("You already have " + ItemDef.forId(item).getName() + ".");
        } else if (player.getInventory().freeInventorySlots() < 1) {
            player.sendMessage("Not enough space in your inventory.");
        } else {
            player.getItems().addItem(item, 1);
            player.sendMessage("You take " + ItemDef.forId(item).getName() + " from the chest.");
        }
    }

    private static boolean activeCheck(Player player) {
        if (!Wintertodt.started) {
            player.sendMessage("There's no need to do that at this time.");
            return false;
        }

        return Wintertodt.canParticipate(player, true);
    }

    private static void feedBrazier(Player player, GlobalObject brazier, int itemId, int points) {
        if (!CycleEventHandler.getSingleton().getEvents().isEmpty()) {
            CycleEventHandler.getSingleton().stopEvents(player);
        }

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }

                if (!activeCheck(player)) {
                    container.stop();
                    return;
                }

                if (!player.getPosition().withinDistance(brazier.getPosition(), 1) || player.isRunning() || player.isMoving) {
                    container.stop();
                    return;
                }

                if (!Wintertodt.isBrazierBurning(brazier.getPosition())) {
                    player.sendMessage("That brazier is no longer lit.");
                    container.stop();
                    return;
                }

                if (!player.getItems().playerHasItem(itemId)) {
                    container.stop();
                    return;
                }

                LogData log = LogData.getLogData(player, itemId);
                if (log == null) {
                    container.stop();
                    return;
                }

                player.getItems().deleteItem(itemId, 1);
                double firemakingExperience = log.getExperience() + log.getExperience() / 10;
                player.getPA().addSkillXPMultiplied((int) firemakingExperience * 2, Skill.FIREMAKING.getId(), true);
                Wintertodt.addPoints(player, points);
            }
        }, 3);
    }

    private static void jumpGap(Player player, GlobalObject obj) {
        if (player.playerLevel[Skill.AGILITY.getId()] < 60) {
            player.sendMessage("You need an agility level of 60 to jump across this pillar.");
            return;
        }

        boolean west = obj.getX() == 1628;
        if (west) {
            if (!CycleEventHandler.getSingleton().getEvents().isEmpty()) {
                CycleEventHandler.getSingleton().stopEvents(player);
            }
            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                int ticks;

                @Override
                public void execute(CycleEventContainer container) {
                    if (player.isDisconnected()) {
                        container.stop();
                        return;
                    }

                    switch (ticks++) {
                        case 0:
                            AgilityHandler.delayEmote(player, "JUMP", 1629, 4023, 0, 2);
                            break;
                        case 2:
                            AgilityHandler.delayEmote(player, "JUMP", 1631, 4023, 0, 2);
                            break;
                        case 4:
                            AgilityHandler.delayEmote(player, "JUMP", 1633, 4023, 0, 2);
                            container.stop();
                            break;
                    }
                }
            }, 1);
        } else {
            if (!CycleEventHandler.getSingleton().getEvents().isEmpty()) {
                CycleEventHandler.getSingleton().stopEvents(player);
            }
            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                int ticks;

                @Override
                public void execute(CycleEventContainer container) {
                    if (player.isDisconnected()) {
                        container.stop();
                        return;
                    }

                    switch (ticks++) {
                        case 0:
                            AgilityHandler.delayEmote(player, "JUMP", 1631, 4023, 0, 2);
                            break;
                        case 2:
                            AgilityHandler.delayEmote(player, "JUMP", 1629, 4023, 0, 2);
                            break;
                        case 4:
                            AgilityHandler.delayEmote(player, "JUMP", 1627, 4023, 0, 2);
                            container.stop();
                            break;
                    }
                }
            }, 1);
        }
    }

    private static void pickHerbs(Player player) {
        if (player.getInventory().freeInventorySlots() < 1) {
            player.sendMessage("Not enough space in your inventory.");
            return;
        }

        if (!CycleEventHandler.getSingleton().getEvents().isEmpty()) {
            CycleEventHandler.getSingleton().stopEvents(player);
        }

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected()) {
                    container.stop();
                    return;
                }

                if (player.isRunning() || player.isMoving) {
                    container.stop();
                    return;
                }

                if (player.getInventory().freeInventorySlots() < 1) {
                    player.sendMessage("Not enough space in your inventory.");
                    container.stop();
                    return;
                }

                player.startAnimation(new Animation(2282));
                player.getPA().addSkillXPMultiplied(5, Skill.FARMING.getId(), true);
                player.getItems().addItem(Wintertodt.BRUMA_HERB, 1);
            }
        }, 3);
    }
}
