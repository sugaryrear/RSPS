package io.xeros.content.bosses.nex;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

public final class NexForge {

    public static final int FORGE_OBJECT_ID = 42966;
    public static final int ANVIL_OBJECT_ID = 28563;
    private static final int COMPONENTS_ID = Items.BANDOSIAN_COMPONENTS;
    private static final int FURNACE_ANIMATION = 899;
    private static final int FURNACE_SOUND = 2725;
    private static final int SMITH_ANIMATION = 898;
    private static final int SMITHING_LEVEL = 90;
    private static final int SMITHING_XP = 2250;
    private static final int SMITH_STEPS = 3;
    private static final int SMITH_STEP_TICKS = 4;
    private static final int[] STRENGTH_LEVELS = {76, 54, 36};
    private static final int[] PRAYER_LEVELS = {58, 29, 10};

    private NexForge() {
    }

    public static boolean handleObject(Player player, int objectId, int option) {
        if (player == null || option != 1) {
            return false;
        }

        if (objectId == ANVIL_OBJECT_ID) {
            if (player.heightLevel != 0 && player.getInstance() == null) {
                return false;
            }
            if (!Boundary.isIn(player, Boundary.NEX)) {
                return false;
            }
            return repairAtAnvil(player);
        }
        if (objectId != FORGE_OBJECT_ID) {
            return false;
        }

        int armourId;
        String armourName;
        int componentCount;
        if (player.getItems().playerHasItem(Items.BANDOS_CHESTPLATE)) {
            armourId = Items.BANDOS_CHESTPLATE;
            armourName = "Bandos chestplate";
            componentCount = 3;
        } else if (player.getItems().playerHasItem(Items.BANDOS_TASSETS)) {
            armourId = Items.BANDOS_TASSETS;
            armourName = "Bandos tassets";
            componentCount = 2;
        } else {
            player.sendMessage("You don't have anything suitable to put in the forge.");
            return true;
        }

        if (!hasInventorySpace(player, componentCount)) {
            player.sendMessage("You require more inventory space to do that.");
            return true;
        }

        final int itemId = armourId;
        final int components = componentCount;
        player.start(new DialogueBuilder(player).confirmOption(
                "Melt down your " + armourName + " into " + componentCount + " Bandosian components?",
                "Yes.",
                accepted -> melt(accepted, itemId, components)
        ));
        return true;
    }

    private static boolean repairAtAnvil(Player player) {
        int damagedId;
        int repairedId;
        String itemName;
        int components;
        if (player.getItems().playerHasItem(Items.TORVA_FULL_HELM_DAMAGED)) {
            damagedId = Items.TORVA_FULL_HELM_DAMAGED;
            repairedId = Items.TORVA_FULL_HELM;
            itemName = "Torva full helm";
            components = 1;
        } else if (player.getItems().playerHasItem(Items.TORVA_PLATEBODY_DAMAGED)) {
            damagedId = Items.TORVA_PLATEBODY_DAMAGED;
            repairedId = Items.TORVA_PLATEBODY;
            itemName = "Torva platebody";
            components = 2;
        } else if (player.getItems().playerHasItem(Items.TORVA_PLATELEGS_DAMAGED)) {
            damagedId = Items.TORVA_PLATELEGS_DAMAGED;
            repairedId = Items.TORVA_PLATELEGS;
            itemName = "Torva platelegs";
            components = 2;
        } else {
            return false;
        }

        if (!canRepair(player, damagedId, itemName, components)) {
            return true;
        }

        int damaged = damagedId;
        int repaired = repairedId;
        String name = itemName;
        int requiredComponents = components;
        player.start(new DialogueBuilder(player).confirmOption(
                "Repair your " + name + " with " + requiredComponents + " Bandosian component"
                        + (requiredComponents == 1 ? "" : "s") + "?",
                "Yes.",
                accepted -> repair(accepted, damaged, repaired, name, requiredComponents)
        ));
        return true;
    }

    private static void repair(Player player, int damagedId, int repairedId, String itemName, int components) {
        player.getPA().closeAllWindows();
        player.resetWalkingQueue();
        Position start = new Position(player.getX(), player.getY(), player.getHeight());
        if (!canRepair(player, damagedId, itemName, components)) {
            return;
        }

        player.sendMessage("You set to work on the " + itemName + "...");
        playSmithingStep(player, start, damagedId, repairedId, itemName, components, 0);
    }

    private static void playSmithingStep(Player player, Position start, int damagedId, int repairedId,
                                         String itemName, int components, int step) {
        if (!player.isRegistered() || !player.getPosition().equals(start)
                || !canRepair(player, damagedId, itemName, components)) {
            return;
        }

        player.startAnimation(SMITH_ANIMATION);
        if (step > 0) {
            drainSkillToPercent(player, Skill.STRENGTH, STRENGTH_LEVELS[step - 1]);
            drainSkillToPercent(player, Skill.PRAYER, PRAYER_LEVELS[step - 1]);
        }
        if (step + 1 < SMITH_STEPS) {
            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    container.stop();
                    playSmithingStep(player, start, damagedId, repairedId, itemName, components, step + 1);
                }
            }, SMITH_STEP_TICKS);
            return;
        }

        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                if (!player.isRegistered() || !player.getPosition().equals(start)
                        || !canRepair(player, damagedId, itemName, components)) {
                    return;
                }

                player.getItems().deleteItem2(damagedId, 1);
                player.getItems().deleteItem2(COMPONENTS_ID, components);
                if (!player.getItems().addItem(repairedId, 1)) {
                    player.getItems().addItem(damagedId, 1);
                    player.getItems().addItem(COMPONENTS_ID, components);
                    player.sendMessage("The anvil could not return your repaired Torva. Your materials have been returned.");
                    return;
                }

                drainSkillToPercent(player, Skill.STRENGTH, STRENGTH_LEVELS[2]);
                drainSkillToPercent(player, Skill.PRAYER, PRAYER_LEVELS[2]);
                player.getPA().addSkillXP(SMITHING_XP, Skill.SMITHING.getId(), true);
                player.start(new DialogueBuilder(player).itemStatement(repairedId,
                        "You use " + components + " Bandosian component"
                                + (components == 1 ? "" : "s") + " to repair your " + itemName
                                + ". You feel mentally and physically exhausted."));
            }
        }, SMITH_STEP_TICKS);
    }

    private static boolean canRepair(Player player, int damagedId, String itemName, int components) {
        if (!player.getItems().playerHasItem(damagedId)) {
            player.sendMessage("You no longer have the damaged Torva to repair.");
            return false;
        }
        int heldComponents = player.getItems().getItemAmount(COMPONENTS_ID);
        if (heldComponents < components) {
            if (heldComponents == 0) {
                player.getDH().sendStatement("You don't have anything suitable to repair your " + itemName + " with.");
            } else {
                player.getDH().sendStatement("You need " + components + " Bandosian component"
                        + (components == 1 ? "" : "s") + " to repair your " + itemName + ".");
            }
            return false;
        }
        if (player.playerLevel[Skill.SMITHING.getId()] < SMITHING_LEVEL) {
            player.getDH().sendStatement("You need a Smithing level of " + SMITHING_LEVEL + " to repair your " + itemName + ".");
            return false;
        }
        if (!player.getItems().playerHasItem(Items.HAMMER)) {
            player.getDH().sendStatement("You need a hammer to repair your " + itemName + ".");
            return false;
        }
        return true;
    }

    private static void drainSkillToPercent(Player player, Skill skill, int percent) {
        int skillId = skill.getId();
        int cap = (int) Math.floor(player.getPA().getLevelForXP(player.playerXP[skillId]) * percent / 100.0);
        if (skill == Skill.PRAYER) {
            if (player.prayerPoint > cap) {
                player.prayerPoint = cap;
                player.getPA().refreshSkill(skillId);
            }
            return;
        }
        if (player.playerLevel[skillId] > cap) {
            player.playerLevel[skillId] = cap;
            player.getPA().refreshSkill(skillId);
        }
    }

    private static void melt(Player player, int armourId, int componentCount) {
        player.getPA().closeAllWindows();
        if (!player.getItems().playerHasItem(armourId)) {
            return;
        }
        if (!hasInventorySpace(player, componentCount)) {
            player.sendMessage("You require more inventory space to do that.");
            return;
        }

        player.startAnimation(FURNACE_ANIMATION);
        player.getPA().sendSound(FURNACE_SOUND);
        player.sendMessage("You use the forge to melt the armour down into some components.");
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();
                if (!player.isRegistered() || !player.getItems().playerHasItem(armourId)) {
                    return;
                }
                if (!hasInventorySpace(player, componentCount)) {
                    player.sendMessage("You require more inventory space to do that.");
                    return;
                }

                player.getItems().deleteItem2(armourId, 1);
                if (!player.getItems().addItem(COMPONENTS_ID, componentCount)) {
                    if (player.getItems().addItem(armourId, 1)) {
                        player.sendMessage("The forge could not return the Bandosian components; your armour has been returned.");
                    } else {
                        player.sendMessage("The forge could not complete the exchange or return your armour. Please contact staff.");
                    }
                }
            }
        }, 3);
    }

    private static boolean hasInventorySpace(Player player, int componentCount) {
        if (player.getItems().playerHasItem(COMPONENTS_ID)) {
            return true;
        }
        return player.getItems().freeSlots() >= componentCount - 1;
    }
}
