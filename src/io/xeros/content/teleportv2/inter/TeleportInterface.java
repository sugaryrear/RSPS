package io.xeros.content.teleportv2.inter;

import io.xeros.Server;
import io.xeros.content.item.lootable.impl.MoonsOfPerilChest;

import io.xeros.content.item.lootable.impl.TheatreOfBloodChest;
import io.xeros.content.item.lootable.impl.TombsOfAmascutChest;
import io.xeros.content.minigames.barrows.BarrowsChestDrops;
import io.xeros.content.minigames.fracturedarchive.FracturedArchiveLobby;
import io.xeros.content.skills.herblore.PotionData;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.items.GameItem;
import org.apache.commons.lang3.ArrayUtils;
import io.xeros.model.collisionmap.Region;
import io.xeros.util.Color;
import java.util.*;


public class TeleportInterface {

//for reference:

    //<icon>
    //322 = attack
    //323 = defence
    //324 = strength
    //325 = range
    //326 = mage
    //327 = firemaking
    //328 = cooking
    //329 =  woodcutting
    //330 = fletching
    //331 = fishing
    //332 = crafting
    //333 = smithing
    //334 = mining
    //335 = herblore
    //336 = agility
//337 = thieving
    //338= slayer
    //339 = farming
    //340 = runecrafting
    //341 = hunter
//rules for adding description: start with \\n and NO MORE THAN 3 "requirements/icon things per line!"
    //(e.g. look at:         TOA("<icon=407> Tombs of Amascut", 7_520, new int[]{3359, 9125, 0}, 13354,"\\n<icon=322> 80+ <icon=324> 80+ <icon=323> 80+\\n\\n<icon=326> 80+\\n\\n<icon=325> 80+"),)
    //you see how it starts with \\n then <icon=322> 80+ <icon=324> 80+ <icon=323> 80+  (thats "3 requirements" then \\n\\n then next 3 etc
    /**
     * if you are going to add more things to a category make sure you increase the teleport number here or else it will just teleport you to previous highest number!!!
     */
    /**
     * if you are going to add more things to a category make sure you increase the teleport number here or else it will just teleport you to previous highest number!!!
     */
    public static final int[] TELEPORT_BUTTONS = {
            31066, 31069, 31072, 31075, 31078, 31081, 31084, 31087,
            31090, 31093, 31096, 31099, 31102, 31105, 31108, 31111,
            31114, 31117, 31120, 31123, 31126, 31129, 31132, 31135,
            31138, 31141, 31144, 31147, 31150, 31153, 31156, 31159,
            31162, 31165, 31168, 31171, 31174, 31177, 31180, 31183,
            31186, 31189, 31192, 31195, 31198
    };

    public static final int[] MARK_FAVOURITE = {
            31068, 31071, 31074, 31077, 31080, 31083, 31086, 31089,
            31092, 31095, 31098, 31101, 31104, 31107, 31110, 31113,
            31116, 31119, 31122, 31125, 31128, 31131, 31134, 31137,
            31140, 31143, 31146, 31149, 31152, 31155, 31158, 31161,
            31164, 31167, 31170, 31173, 31176, 31179, 31182, 31185,
            31188, 31191, 31194, 31197, 31200
    };
    public static void resetOldData(Player player) {
        player.setCurrentTeleportTab(0);
        player.setCurrentTeleportClickIndex(0);
        for (int i = 0; i < 108; i++) {
            player.getPA().itemOnInterface(-1, 1, 31018,i);
        }
    }

    public static void open(Player player) {
        switch (player.getCurrentTeleportTab()) {
            case 0:
                sendMonsterTab(player);
                break;
            case 1:
                sendBossTab(player);
                break;
            case 2:
                sendMinigamesTab(player);
                break;
            case 3:
                sendDungeonsTab(player);
                break;
            case 4:
                sendMiscTab(player);
                break;
            case 5:
                sendPKTab(player);
                break;
            default:
                sendMonsterTab(player);
                break;
        }
    }

    public static boolean handleButton(Player player, int buttonID) {
        switch (buttonID) {
            case 31002:
                player.getPA().removeAllWindows();
                player.getPA().closeAllWindows();
                return true;
            case 31036:
                cleanList(player);
                player.getPA().sendString(31006, "Locations");
                TeleportInterface.sendMonsterTab(player);
                return true;
            case 31037:
                cleanList(player);
                player.getPA().sendString(31006, "Locations");
                TeleportInterface.sendBossTab(player);
                return true;
            case 31038:
                cleanList(player);
                player.getPA().sendString(31006, "Locations");
                TeleportInterface.sendMinigamesTab(player);
                return true;
            case 31039:
                cleanList(player);
                player.getPA().sendString(31006, "Locations");
                TeleportInterface.sendDungeonsTab(player);
                return true;
            case 31040:
                cleanList(player);
                player.getPA().sendString(31006, "Locations");
                TeleportInterface.sendPKTab(player);
                return true;
            case 31041:
                cleanList(player);
                player.getPA().sendString(31006, "Locations");
                TeleportInterface.sendMiscTab(player);
                return true;
            case 31016:
                if (player.getCurrentTeleportClickIndex() >= 0) {
                if (player.getCurrentTeleportTab() == 0 && player.getCurrentTeleportClickIndex() < MONSTERS.values().length) {
                    MONSTERS monsterData = MONSTERS.values()[player.getCurrentTeleportClickIndex()];
                    handleMonsterTeleport(player, monsterData);
                    showTeleportSelection(player, monsterData);
                } else if (player.getCurrentTeleportTab() == 1 && player.getCurrentTeleportClickIndex() < BOSSES.values().length) {
                    BOSSES bossData = BOSSES.values()[player.getCurrentTeleportClickIndex()];
                    handleBossTeleport(player, bossData);
                    showTeleportSelection(player, bossData);
                } else if (player.getCurrentTeleportTab() == 2 && player.getCurrentTeleportClickIndex() < MINIGAMES.values().length) {
                    MINIGAMES minigameData = MINIGAMES.values()[player.getCurrentTeleportClickIndex()];
                    handleMinigameTeleport(player, minigameData);
                    showTeleportSelection(player, minigameData);
                } else if (player.getCurrentTeleportTab() == 3 && player.getCurrentTeleportClickIndex() < DUNGEONS.values().length) {
                    DUNGEONS wildyData = DUNGEONS.values()[player.getCurrentTeleportClickIndex()];
                    handleDungeonsTeleport(player, wildyData);
                    showTeleportSelection(player, wildyData);
                } else if (player.getCurrentTeleportTab() == 4 && player.getCurrentTeleportClickIndex() < SKILLING.values().length) {
                    SKILLING miscData = SKILLING.values()[player.getCurrentTeleportClickIndex()];
                    handleMiscTeleport(player, miscData);
                    showTeleportSelection(player, miscData);
                } else if (player.getCurrentTeleportTab() == 5 && player.getCurrentTeleportClickIndex() < PK.values().length) {
                    PK pkData = PK.values()[player.getCurrentTeleportClickIndex()];
                    handlePKTeleport(player, pkData);
                    showTeleportSelection(player, pkData);
                }
                } else {
                    player.sendMessage("@red@You've not selected a teleport yet.");
                }
                return true;
            case 31005:
                if (player.getPreviousTeleport().size() == 0) {
                    player.sendMessage("You need to have teleported somewhere first.");
                    return true;
                }
                Teleport data = player.getPreviousTeleport().get(0);
                if (data != null) {
                    if (data instanceof MONSTERS) {
                        handleMonsterTeleport(player, (MONSTERS) data);
                    } else if (data instanceof BOSSES) {
                        handleBossTeleport(player, (BOSSES) data);
                    } else if (data instanceof MINIGAMES) {
                        handleMinigameTeleport(player, (MINIGAMES) data);
                    } else if (data instanceof DUNGEONS) {
                        handleDungeonsTeleport(player, (DUNGEONS) data);
                    } else if (data instanceof SKILLING) {
                        handleMiscTeleport(player, (SKILLING) data);
                    } else if (data instanceof PK) {
                        handlePKTeleport(player, (PK) data);
                    }
                }
                return true;
        }
        for (int i : MARK_FAVOURITE) {
            if (buttonID == i) {
                int index = ArrayUtils.indexOf(MARK_FAVOURITE, i);
                Teleport data = null;
                if (player.getCurrentTeleportTab() == 0 && index < MONSTERS.values().length) {
                    data = MONSTERS.values()[index];
                } else if (player.getCurrentTeleportTab() == 1 && index < BOSSES.values().length) {
                    data = BOSSES.values()[index];
                } else if (player.getCurrentTeleportTab() == 2 && index < MINIGAMES.values().length) {
                    data = MINIGAMES.values()[index];
                } else if (player.getCurrentTeleportTab() == 3 && index < DUNGEONS.values().length) {
                    data = DUNGEONS.values()[index];
                } else if (player.getCurrentTeleportTab() == 4 && index < SKILLING.values().length) {
                    data = SKILLING.values()[index];
                } else if (player.getCurrentTeleportTab() == 5 && index < PK.values().length) {
                    data = PK.values()[index];
                }

                if (data != null) {
                    if (!player.getFavoriteTeleports().contains(data)) {
                        if (player.getFavoriteTeleports().size() >= 9) {
                            player.sendMessage("@red@Your favorites section is full.");
                            updateTab(player);
                            return true;
                        }
                        player.getFavoriteTeleports().add(data);
//                            player.sendMessage("Added favorite");
                    } else {
                        player.getFavoriteTeleports().remove(data);
//                            player.sendMessage("Removed favorite");
                    }
                    showFavorites(player);
                }
                updateTab(player);
                return true;
            }
        }


        if (buttonID >= 31007 && buttonID <= 31015) {
            int index = (buttonID - 31007);
            if (index < player.getFavoriteTeleports().size()) {
                Teleport data = player.getFavoriteTeleports().get(index);
                if (data != null) {
                    if (data instanceof MONSTERS) {
                        handleMonsterTeleport(player, (MONSTERS) data);
                    } else if (data instanceof BOSSES) {
                        handleBossTeleport(player, (BOSSES) data);
                    } else if (data instanceof MINIGAMES) {
                        handleMinigameTeleport(player, (MINIGAMES) data);
                    } else if (data instanceof DUNGEONS) {
                        handleDungeonsTeleport(player, (DUNGEONS) data);
                    } else if (data instanceof SKILLING) {
                        handleMiscTeleport(player, (SKILLING) data);
                    } else if (data instanceof PK) {
                        handlePKTeleport(player, (PK) data);
                    }
                    showTeleportSelection(player, data);
                    player.getPreviousTeleport().clear();
                }
            }
            return true;
        }
        for (int teleportButton : TELEPORT_BUTTONS) {
            if (buttonID == teleportButton) {
                int index = ArrayUtils.indexOf(TELEPORT_BUTTONS, buttonID);
                player.setCurrentTeleportClickIndex(index);
                if (player.getCurrentTeleportTab() == 0 && player.getCurrentTeleportClickIndex() < MONSTERS.values().length) {
                    MONSTERS monsterData = MONSTERS.values()[player.getCurrentTeleportClickIndex()];
                    sendDrops(player, monsterData.npcID);
                    player.getPA().sendString(31006, "Locations -> "+monsterData.name);
                    showTeleportSelection(player, monsterData);
                } else if (player.getCurrentTeleportTab() == 1 && player.getCurrentTeleportClickIndex() < BOSSES.values().length) {
                    BOSSES bossData = BOSSES.values()[player.getCurrentTeleportClickIndex()];
                    sendDrops(player, bossData.npcID);
                    player.getPA().sendString(31006, "Locations -> "+bossData.name);
                    showTeleportSelection(player, bossData);
                } else if (player.getCurrentTeleportTab() == 2 && player.getCurrentTeleportClickIndex() < MINIGAMES.values().length) {
                    MINIGAMES minigameData = MINIGAMES.values()[player.getCurrentTeleportClickIndex()];
                    sendDrops(player, minigameData.npcID);
                    player.getPA().sendString(31006, "Locations -> "+minigameData.name);
                    showTeleportSelection(player, minigameData);
//                    if (minigameData.name.equalsIgnoreCase("blast furnace")) {
//                        player.sendMessage("@red@Disconnecting with ores or bars in the system, will delete them!");
//                    }
                } else if (player.getCurrentTeleportTab() == 3 && player.getCurrentTeleportClickIndex() < DUNGEONS.values().length) {
                    DUNGEONS wildyData = DUNGEONS.values()[player.getCurrentTeleportClickIndex()];
                    sendDrops(player, wildyData.npcID);
                    player.getPA().sendString(31006, "Locations -> "+wildyData.name);
                    showTeleportSelection(player, wildyData);
                } else if (player.getCurrentTeleportTab() == 4 && player.getCurrentTeleportClickIndex() < SKILLING.values().length) {
                    SKILLING miscData = SKILLING.values()[player.getCurrentTeleportClickIndex()];
                    sendDrops(player, miscData.npcID);
                    player.getPA().sendString(31006, "Locations -> "+miscData.name);
                    showTeleportSelection(player, miscData);
                } else if (player.getCurrentTeleportTab() == 5 && player.getCurrentTeleportClickIndex() < PK.values().length) {
                    PK pkData = PK.values()[player.getCurrentTeleportClickIndex()];
                    sendDrops(player, pkData.npcID);
                    player.getPA().sendString(31006, "Locations -> "+pkData.name);
                    showTeleportSelection(player, pkData);
                }
                player.getPreviousTeleport().clear();
                return true;
            }
        }

        return false;
    }

    public static void updateTab(Player player) {
        switch (player.getCurrentTeleportTab()) {
            case 0:
                sendMonsterTab(player);
                break;
            case 1:
                sendBossTab(player);
                break;
            case 2:
                sendMinigamesTab(player);
                break;
            case 3:
                sendDungeonsTab(player);
                break;
            case 4:
                sendMiscTab(player);
                break;
            case 5:
                sendPKTab(player);
                break;
        }
    }





    public static void showFavorites(Player player) {
        int id = 31007;
        for (int i = 0; i < 9; i++) {
            if (player.getFavoriteTeleports().size() > i) {
                player.getPA().sendString(id, player.getFavoriteTeleports().get(i).getName());
            } else {
                player.getPA().sendString(id, "");
            }
            id++;
        }
    }


    public static void setUp(Player player, int index) {
        resetOldData(player);
        player.setCurrentTeleportTab(index);
        player.getPA().sendString(62905, Teleport.DEFAULT_DESCRIPTION);
        showFavorites(player);
    }

    public static void cleanList(Player player) {
        int id = 31067;
        int config = 31068;

        for (int i = 0; i < 30; i++) {
            player.getPA().sendString(id, "");
            player.getPA().sendChangeSprite(config, (byte) 0);
            config += 3;
            id += 3;
        }

    }

    public static void showList(Player player, Teleport[] list) {
        int id = 31067;
        int config = 31068;
        for (Teleport data : list) {
            player.getPA().sendString(id, data.getName());
            if (player.getFavoriteTeleports().contains(data))
                player.getPA().sendChangeSprite(config, (byte) 1);
            else
                player.getPA().sendChangeSprite(config, (byte) 0);
            config += 3;
            id += 3;
        }
        //  System.out.println("size: "+list.length);
        player.getPA().setScrollableMaxHeight(31065, 21 * list.length);
        player.getPA().showInterface(31000);

        SortedMap<String, BOSSES> map = new TreeMap<String, BOSSES>();
        for (BOSSES value : BOSSES.values()) {
            map.put(value.name, value);
        }

    }

    public static void sendDrops(Player player, int npcId) {
        for (int i = 0; i < 108; i++) {
            player.getPA().itemOnInterface(-1,1,31018,i);
        }
        if (npcId == -1) {
            return;
        }
        try {
            if (npcId == 8374) {
                for (int i = 0; i < TheatreOfBloodChest.getAllDrops().size(); i++) {
                    player.getPA().itemOnInterface(TheatreOfBloodChest.getAllDrops().get(i).getId(), TheatreOfBloodChest.getAllDrops().get(i).getAmount(), 31018, i);
                }
                return;

//            } else if (npcId == 7_519) {
//                for (int i = 0; i < RaidsChestRare.getAllRaidsDrops().size(); i++) {
//                    player.getPA().itemOnInterface(RaidsChestRare.getAllRaidsDrops().get(i).getId(), RaidsChestRare.getAllRaidsDrops().get(i).getAmount(), 31018, i);
//                }
//                return;

            } else if (npcId == 7_520) {
                for (int i = 0; i < TombsOfAmascutChest.getRareDrops().size(); i++) {
                    player.getPA().itemOnInterface(TombsOfAmascutChest.getRareDrops().get(i).getId(), TombsOfAmascutChest.getRareDrops().get(i).getAmount(), 31018, i);
                }
                return;
            } else if (npcId == -12) {//tfa
//                for (int i = 0; i < TombsOfAmascutChest.getRareDrops().size(); i++) {
//                    player.getPA().itemOnInterface(TombsOfAmascutChest.getRareDrops().get(i).getId(), TombsOfAmascutChest.getRareDrops().get(i).getAmount(), 31018, i);
//                }
                player.getPA().itemOnInterface(Items.OBLIGATOR,1, 31018, 0);
                return;
            } if (npcId == 3127) {//fight cave

                player.getPA().itemOnInterface(Items.FIRE_CAPE,1, 31018, 0);

                return;
            } if (npcId == -3) {//inferno

                player.getPA().itemOnInterface(Items.INFERNAL_CAPE,1, 31018, 0);

                return;
            } if (npcId == -3) {//fight pit

                player.getPA().itemOnInterface(Items.TOKKUL,100, 31018, 0);

                return;
            } if (npcId == 2979) {//neitiznot

                player.getPA().itemOnInterface(Items.HELM_OF_NEITIZNOT,1, 31018, 0);

                return;
            } if (npcId == -10) {//brimhaven agility arena

                player.getPA().itemOnInterface(Items.AGILITY_ARENA_TICKET,1, 31018, 0);

                return;
            } if (npcId == -11) {//wilderness agility arena

                player.getPA().itemOnInterface(Items.WILDERNESS_AGILITY_TICKET,1, 31018, 0);

                return;
                //guide: THIS is how you properly "customly" add drops to things in teleport interface use this for stuff
                //that isnt a literal NPC but you want to display some sort of "rewards" or "what you get"
                //from doing the activity or being there or whatever
            } if (npcId == -2) {//pest  control

                player.getPA().itemOnInterface(Items.VOID_KNIGHT_GLOVES,1, 31018, 0);
                player.getPA().itemOnInterface(Items.VOID_KNIGHT_ROBE,1, 31018, 1);
                player.getPA().itemOnInterface(Items.VOID_KNIGHT_TOP,1, 31018, 2);
                player.getPA().itemOnInterface(Items.VOID_KNIGHT_GLOVES,1, 31018, 3);
                player.getPA().itemOnInterface(Items.VOID_MAGE_HELM,1, 31018, 4);
                player.getPA().itemOnInterface(Items.VOID_RANGER_HELM,1, 31018, 5);
                player.getPA().itemOnInterface(Items.VOID_MELEE_HELM,1, 31018, 6);
                player.getPA().itemOnInterface(Items.VOID_KNIGHT_MACE,1, 31018, 7);
                player.getPA().itemOnInterface(Items.VOID_SEAL8,1, 31018, 8);
                return;

            } if (npcId == 14009) {//perilous moons

                for (int i = 0; i < MoonsOfPerilChest.getRareDrops().size(); i++) {
                    player.getPA().itemOnInterface(MoonsOfPerilChest.getRareDrops().get(i).getId(), MoonsOfPerilChest.getRareDrops().get(i).getAmount(), 31018, i);
                }

                return;

            } else if (Server.getDropManager().getAllNPCdrops(npcId) == null) {
                return;
            }

            else if (npcId  ==  1672) {

                List<GameItem> newList  = BarrowsChestDrops.getCollectionLogDrops();

                if(!newList.isEmpty()) {
                    for (int i = 0; i < newList.size(); i++) {
                        player.getPA().itemOnInterface(newList.get(i).getId(), newList.get(i).getAmount(),31018,i);
                    }
                }
            }

            for (int i = 0; i < Server.getDropManager().getAllNPCdrops(npcId).size(); i++) {
                player.getPA().itemOnInterface(Server.getDropManager().getAllNPCdrops(npcId).get(i).getId(),Server.getDropManager().getAllNPCdrops(npcId).get(i).getAmount(),31018,i);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    public static void sendMonsterTab(Player player) {
        if (player.getMode().equals(Mode.forType(ModeType.WILDYMAN)) || player.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))){
            sendPKTab(player);
            return;
        }
        setUp(player, 0);
        player.getPA().sendChangeSprite(31036, (byte) 1);
        showList(player, MONSTERS.values());
    }

    public static void sendBossTab(Player player) {
        if (player.getMode().equals(Mode.forType(ModeType.WILDYMAN)) || player.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))){
            sendPKTab(player);
            return;
        }
        setUp(player, 1);
        showList(player, BOSSES.values());
    }

    public static void sendMinigamesTab(Player player) {
        if (player.getMode().equals(Mode.forType(ModeType.WILDYMAN)) || player.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))){
            sendPKTab(player);
            return;
        }
        setUp(player, 2);
        showList(player, MINIGAMES.values());
    }

    public static void sendDungeonsTab(Player player) {
        if (player.getMode().equals(Mode.forType(ModeType.WILDYMAN)) || player.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))){
            sendPKTab(player);
            return;
        }
        setUp(player, 3);
        showList(player, DUNGEONS.values());
    }

    public static void sendMiscTab(Player player) {
        if (player.getMode().equals(Mode.forType(ModeType.WILDYMAN)) || player.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))){
            sendPKTab(player);
            return;
        }
        setUp(player, 4);
        showList(player, SKILLING.values());
    }

    public static void sendPKTab(Player player) {
        setUp(player, 5);
        showList(player, PK.values());
    }
    private static final int NO_REGION_UNLOCK = -1;

    private static boolean canUseTeleport(Player player, Teleport teleport) {
//return true;
        if (player.debugMessage) {
            return true;
        }

        int regionUnlock = teleport.getRegionUnlock();
        if (regionUnlock == NO_REGION_UNLOCK) {
            return true;
        }

        if (player.getDiscoveredRegions().contains(regionUnlock)) {
            return true;
        }

        player.sendMessage("You must discover "
                + Color.DARK_GREEN.wrap(Region.getRegionName(regionUnlock))
                + " to use this teleport.");
        return false;
    }
    public static void handleBossTeleport(Player player, BOSSES bossData) {
        if (bossData == BOSSES.NEX && !player.hasunlockedfrozendoor) {
            player.sendMessage("You must have unlocked the frozen door to teleport here");
            return;
        }
        if ((bossData == BOSSES.VORKATH)
                && !io.xeros.content.questing.dragonslayerii.DragonSlayerIIQuest.hasCompleted(player)) {
            player.sendMessage("You must complete Dragon Slayer II before teleporting to Vorkath.");
            return;
        }
        handleTeleport(player, bossData);
    }

    public static void handleMonsterTeleport(Player player, MONSTERS monsterData) {
        if ((monsterData == MONSTERS.RUNE_DRAGONS)
                && !io.xeros.content.questing.dragonslayerii.DragonSlayerIIQuest.hasCompleted(player)) {
            player.sendMessage("You must complete Dragon Slayer II before teleporting to Lithriken Vault.");
            return;
        }

        handleTeleport(player, monsterData);
    }

    public static void handleDungeonsTeleport(Player player, DUNGEONS wildyData) {
        handleTeleport(player, wildyData);
    }

    public static void handleMiscTeleport(Player player, SKILLING miscData) {
        if (miscData == SKILLING.HERBLORE_HARDAH && !PotionData.hasCompletedDruidicRitual(player)) {
            player.sendMessage("You must complete the Druidic Ritual quest before teleporting here.");
            return;
        }
        handleTeleport(player, miscData);
    }

    public static void handleMinigameTeleport(Player player, MINIGAMES minigameData) {
        if (minigameData == MINIGAMES.TFA && !FracturedArchiveLobby.hasArchiveDoor()) {
            player.sendMessage("The Fractured Archive lobby map is unavailable.");
            return;
        }
        handleTeleport(player, minigameData);
    }

    public static void handlePKTeleport(Player player, PK pkData) {
        handleTeleport(player, pkData);
    }
    private static void handleTeleport(Player player, Teleport teleport) {
        if (!canUseTeleport(player, teleport)) {
            return;
        }

//         Chronicle teleports require and consume one charge per successful selection
//        disable this...for now
        if (player.usingChronicleTeleport) {
            if (player.chronicleCharges <= 0) {
                player.sendMessage("Your Chronicle has no charges remaining.");
                return;
            }
            if (!player.getItems().playerHasItem(13660) && !player.getItems().isWearingItem(13660)) {
                player.sendMessage("You need a Chronicle to use this teleport.");
                return;
            }
            player.chronicleCharges--;
            player.sendMessage("Your Chronicle has @red@" + player.chronicleCharges + "@bla@ teleport charges remaining.");
        }

        player.getPreviousTeleport().add(teleport);
        int[] coords = teleport.getTeleportCords();
        player.getPA().startTeleport(new Position(coords[0], coords[1], coords[2]), "modern", false);
    }

    private static void showTeleportSelection(Player player, Teleport teleport) {
        player.getPA().sendString(62905, formatTeleportDescription(teleport.getDescription()));
    }

    private static String formatTeleportDescription(String description) {
        if (description == null) {
            return "";
        }
        return description.replace("\n", "\\n");
    }

    public enum MONSTERS implements Teleport {

        CHICKEN("Chickens", 2805, new int[]{3234,3294,0}),
        COWS("Cows", 5842, new int[]{3260, 3289, 0}),
        AL_KHARID_WARRIORS("Al-kharid warriors", 3292, new int[]{3292, 3171, 0},13106),
        ROCKCRAB("Rock Crabs", 100, new int[]{2673, 3710, 0}, 10553),
        SANDCRAB("Sand Crabs", 5935, new int[]{1748, 3471, 0}),
        YAKS("Yaks", 5816, new int[]{2325,3803, 0}),
        OGRES("Ogres", 136, new int[]{2515,3113,0}),
        MOSS_GIANTS("Moss Giants", 2090, new int[]{3156, 9906,0}),
        EXPERIMENTS("Experiments", 1273, new int[]{3577,9927,0},14135),
        LUMBRIDGE_SWAMP("Lumbridge Swamp Caves", 480, new int[]{3242,9573,0}),
        DRAGONS_NEST( "Dragon Nest",247,  new int[]{1289,3135, 0}),//todo make it unlockable
        SMOKEDEVILS("Smoke Devils", 498, new int[]{2404, 9415, 0}),
        SLAYERTOWER("Slayer Tower", 414, new int[]{3428, 3538, 0},13878),
        SMOKE_DUNGEON("Smoke Dungeon", 492, new int[]{3309, 2960, 0},12946),
        FREMDUNG("Frem. Slayer Dungeon", 1047, new int[]{2807, 10002, 0}),
        TAVERLYDUNGEON("Taverly Dungeon", 268, new int[]{2883, 9800, 0},11573),
        BRIMHAVENDUNGEON("Brimhaven Dungeon", 1432, new int[]{2709, 9476, 0}),
        STRONGHOLDCAVE("Stronghold of Security", 484, new int[]{1893,5238, 0}),
        ASGARNIANICE_DUNGEON("Asgarnian Ice Dungeon", 2085, new int[]{3053, 9578, 0}),
        FORTHOSDUNGEON("Forthos Dungeon", 2145, new int[]{2188,3149, 0}),
        IORWERTH_CAMP("Iorwerth Camp", 3429,new int[]{3226,6004, 0}),
        BRINERATCAVERN("Brine Rat Cavern", 4501, new int[]{2722, 10133, 0}),
        MOS_LEHARMLESS_CAVE("Mos Le'harmless Cave", 1047, new int[]{3749, 2973, 0}),
        FOSSIL_ISLAND_WYVERNS("Fossil Island Wyverns", 2215, new int[]{3596, 10291,0}),
        MANIACAL_MONKEYS("Maniacal Monkeys", 1273, new int[]{2388,9171,1}),
        LIZARDMAN_SHAMAN("Lizardman Shamans", 8565, new int[]{1313,3685, 0}),
        BASILISK_KNIGHTS("Basilisk Knight", 9293, new int[]{2461, 10417, 0}),
        MITHRILDRAGONS("Ancient Cavern", 2919,new int[]{1740, 5342, 0}),
        DEMONIC_GORILLA("Demonic Gorillas", 7144, new int[]{2124, 5660, 0}),
        KOUREND_CATACOMBS("Kourend Catacombs", 7277,new int[]{1665,10049,0}),
        RUNE_DRAGONS("Lithriken Vault", 8031,new int[]{1568,5062, 0}),
        TORMENTED_DEMONS("Tormented Demons", 13601,new int[]{4061,4465, 0}),
        KARUULM_SLAYER_DUNGEON("Karuulm Slayer Dungeon", 5179,new int[]{1311,3804, 0}),
        ARMOREDZOMBIE("Zemouregal's Base", 12762, new int[]{3560,4552, 0})


        ;

        private final String name;

        private final int npcID;
        private final int[] teleportCords;
        private final int regionUnlock;
        private final String description;

        MONSTERS(String name, int npcID, int[] teleportCords) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, Teleport.DEFAULT_DESCRIPTION);
        }

        MONSTERS(String name, int npcID, int[] teleportCords, int regionUnlock) {
            this(name, npcID, teleportCords, regionUnlock, Teleport.DEFAULT_DESCRIPTION);
        }

        MONSTERS(String name, int npcID, int[] teleportCords, String description) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, description);
        }

        MONSTERS(String name, int npcID, int[] teleportCords, int regionUnlock, String description) {
            this.name = name;
            this.npcID = npcID;
            this.teleportCords = teleportCords;
            this.regionUnlock = regionUnlock;
            this.description = description;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int[] getTeleportCords() {
            return teleportCords;
        }

        @Override
        public int getRegionUnlock() {
            return regionUnlock;
        }

        @Override
        public String getDescription() {
            return description;
        }

    }


    public enum BOSSES implements Teleport {
        BRUTUS("<icon=401>Brutus", 15626, new int[]{3259,3291, 0}, "<icon=322> 10+\\n\\n<icon=324> 10+\\n\\n<icon=323> 10+"),//DONE
       SCURRIUS("<icon=406> Scurrius", 7221, new int[]{3280,9869, 0},12954),
        GEMSTONE_CRAB("<icon=427> Gemstone Crab", 14780, new int[]{1275,3160, 0}),
        VARDORVIS("<icon=405> Vardorvis", 12223, new int[]{1116,3430, 0}, "<icon=322> 90+\\n\\n<icon=324> 90+\\n\\n<icon=323> 90+"),//DONE
        THE_WHISPERER("<icon=403> The Whisperer", 12205, new int[]{2656, 6411, 0}, "\\n<icon=322> 75+ <icon=324> 75+ <icon=323> 75+\\n\\n<icon=326> 80+ <icon=325> 78+ <icon=327> 75+\\n\\n<icon=328> 77+"),//DONE
        THE_LEVIATHAN("<icon=402> The Leviathan", 12214, new int[]{2067, 6368, 0}),//DONE
        DUKE_SUCELLUS("<icon=404> Duke Sucellus", 12191, new int[]{3039, 6431, 0}),//DONE
        GWD("<icon=311> Godwars", 2215, new int[]{2898,3709,0},11578),
        BARREL_CHEST("<icon=415> Barrelchest", 6342, new int[]{3803,2844, 0}),
        BRYOPHYTA("<icon=388> Bryophyta", 8195, new int[]{3174, 9898, 0},12955),
        OBOR("<icon=304> Obor", 7416, new int[]{3097, 9833, 0}),
        SHELLBANE_GRYPHON("<icon=417> Shellbane Gryphon", 14860, new int[]{3173,2478, 0}),
        DAGANNOTH_KINGS("<icon=393> Dagannoth Kings", 2265, new int[]{2550,3755, 0},10042),
        GIANT_MOLE("<icon=301> Giant Mole", 5779, new int[]{2993, 3376, 0}),
        KALPHITE_QUEEN("<icon=386> Kalphite Queen", 965, new int[]{3230,3108, 0},13972),
        SARACHNIS("<icon=308> Sarachnis", 8713, new int[]{1842, 9926, 0}),
        ARAXXOR("<icon=414> Araxxor", Npcs.ARAXXOR, new int[]{3658,3407, 0}),
        GROTESQUE_GUARDIANS("<icon=412> Grotesque Guardians", 7851, new int[]{3428, 3541, 2},13623),
        NEX("<icon=307> Nex", 11278, new int[]{2906, 5203, 0}),
        THERMO("<icon=391> Thermonuclear Smoke Devils", 499, new int[]{2412,3060, 0},9619),
        KRAKEN("<icon=318> Kraken", 494, new int[]{2280, 10016, 0}),
       CORPOREAL_BEAST("<icon=316> Corporeal Beast", 319, new int[]{2964, 4382, 2}),
        ZULRAH("<icon=306> Zulrah", 2043, new int[]{2203, 3056, 0}),
        CERBERUS("<icon=321> Cerberus", 5862, new int[]{1310, 1248, 0}),
        ABYSSAL_SIRE("<icon=390> Abyssal Sire", 5890, new int[]{3038, 4767, 0}),
        KBD("<icon=302> King Black Dragon", 239, new int[]{3005, 3849, 0}),
        VET_ION("<icon=398> Vet'ion",6611,new int[]{3200, 3794, 0}),
        CALLISTO("<icon=400> Callisto",6503,new int[]{3293,3847, 0}),
        SCORPIA("<icon=396> Scorpia",6615,new int[]{3233, 3945, 0}),
        VENENATIS("<icon=399> Venenatis",6610,new int[]{3315,3754, 0}),
        MIMIC("<icon=389> The Mimic",8633,new int[]{2720, 4314, 0}),
        CHAOS_ELEMENTAL("<icon=397> Chaos Elemental",2054,new int[]{3285, 3925, 0}),
        CHAOS_FANATIC("<icon=395> Chaos Fanatic",6619,new int[]{2978, 3833, 0}),
        CRAZY_ARCHAEOLOGIST("<icon=418> Crazy Archaeologist",6618,new int[]{2984, 3713, 0}),
        DERANGED_ARCHAEOLOGIST("<icon=422> Deranged Archaeologist",7806,new int[]{3683,3706, 0}),
        VORKATH("<icon=310> Vorkath", 8060, new int[]{2272, 4050, 0},9023),
        ALCHEMICAL_HYDRA("<icon=411> Alchemical hydra", 5179, new int[]{1354, 10259, 0}),
        ROYAL_TITANS("<icon=425> Royal Titans", 14147, new int[]{2953, 9574, 0},11925),
        MOONS_OF_PERIL("<icon=423> Moons of Peril", 14009, new int[]{1440,9580, 1}),
        HUEYCOATL("<icon=424> The Hueycoatl", 13013, new int[]{1529,3291, 0}),
        THE_NIGHTMARE("<icon=305> The Nightmare", 9425, new int[]{3807,9746, 1}),
          YAMA("<icon=317> Yama", 14176, new int[]{1439,10074, 0}),
        DOOM_OF_MOKHAIOTL("<icon=426> Doom of Mokhaiotl", 14707, new int[]{1310,9547, 0}),

        SKOTIZO("<icon=320> Skotizo", 7286, new int[]{1664,10049, 0}),



        ;

        private final int[] teleportCords;
        private final int regionUnlock;
        private final int npcID;
        private final String name;
        private final String description;

        BOSSES(String name, int npcID, int[] teleportCords) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, Teleport.DEFAULT_DESCRIPTION);
        }

        BOSSES(String name, int npcID, int[] teleportCords, int regionUnlock) {
            this(name, npcID, teleportCords, regionUnlock, Teleport.DEFAULT_DESCRIPTION);
        }

        BOSSES(String name, int npcID, int[] teleportCords, String description) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, description);
        }

        BOSSES(String name, int npcID, int[] teleportCords, int regionUnlock, String description) {
            this.name = name;
            this.npcID = npcID;
            this.teleportCords = teleportCords;
            this.regionUnlock = regionUnlock;
            this.description = description;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int[] getTeleportCords() {
            return teleportCords;
        }

        @Override
        public int getRegionUnlock() {
            return regionUnlock;
        }

        @Override
        public String getDescription() {
            return description;
        }
    }


    public enum MINIGAMES implements Teleport {

        TOB("<icon=315> Theatre of Blood", 8374, new int[]{3671, 3219, 0}),
        COX("<icon=319> Chambers of Xeric", 7_519, new int[]{1234, 3567, 0}),
        TOA("<icon=407> Tombs of Amascut", 7_520, new int[]{3359, 9125, 0}, 13354,"\\n<icon=322> 80+ <icon=324> 80+ <icon=323> 80+\\n\\n<icon=326> 80+\\n\\n<icon=325> 80+"),
        TFA("<icon=437> The Fractured Archive", -12, FracturedArchiveLobby.teleportCoordinates()),
        FIGHT_CAVES("<icon=409> Fight Caves", 3127, new int[]{2444, 5179, 0},9808),
        INFERNO("<icon=408> The Inferno", -3, new int[]{2494, 5113, 0},9807),
        MAGETRAININGARENA("<icon=139> Mage Training Arena", 0, new int[]{3363,3295, 0},13363),
        BARROWS("<icon=309> Barrows", 1672, new int[]{3565, 3311, 0},14131),
        GAUNTLET("<icon=413> Gauntlet", 9024, new int[]{3228,6116, 0}, "\\n<icon=322> 80+ <icon=324> 85+ <icon=323> 80+\\n\\n<icon=326> 85+ <icon=325> 80+ <icon=327> 85+\\n\\n<icon=328> 77+"),

     //  BARBARIAN_ASSAULT("Barbarian Assault", 0, new int[]{3366, 3266, 0}),
        DUEL_ARENA("<icon=432> Duel Arena", 2659, new int[]{3366, 3266, 0},13362),
        FIGHT_PITS("<icon=433> Fight Pits", -4, new int[]{23399, 5178, 0},9808),
        WARRIORS_GUILD("<icon=135> Warriors Guild", 13613, new int[]{2520, 3571, 0}),
        PEST_CONTROL("<icon=430> Pest Control", -2, new int[]{2658, 2674, 0},10537,"\\n<icon=322> 60+ <icon=324> 60+ <icon=323> 60+\\n\\n<icon=326> 75+ <icon=325> 60+ <icon=327> 60+"),
        //        CLAN_WARS("Clan Wars", 2661, new int[]{3387, 3158, 0}),
        WINTERTODT("<icon=312> Wintertodt", 7371, new int[]{1633,3945,0}),
        COLOSSEUM("<icon=410> Colosseum", 12821, new int[]{1794,3107, 0}),


        BLASTFURNACE("<icon=148> Blast Furnace", 6602, new int[]{2931,10196,0}),
        HUNTER_PURO_PURO("<icon=156> Impetuous Impulses", 1644, new int[]{2495, 3347, 0})

        ;

        private final String name;

        private final int npcID;
        private final int[] teleportCords;
        private final int regionUnlock;
        private final String description;

        MINIGAMES(String name, int npcID, int[] teleportCords) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, Teleport.DEFAULT_DESCRIPTION);
        }

        MINIGAMES(String name, int npcID, int[] teleportCords, int regionUnlock) {
            this(name, npcID, teleportCords, regionUnlock, Teleport.DEFAULT_DESCRIPTION);
        }

        MINIGAMES(String name, int npcID, int[] teleportCords, String description) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, description);
        }

        MINIGAMES(String name, int npcID, int[] teleportCords, int regionUnlock, String description) {
            this.name = name;
            this.npcID = npcID;
            this.teleportCords = teleportCords;
            this.regionUnlock = regionUnlock;
            this.description = description;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int[] getTeleportCords() {
            return teleportCords;
        }

        @Override
        public int getRegionUnlock() {
            return regionUnlock;
        }

        @Override
        public String getDescription() {
            return description;
        }
    }

//this is actually world locations
    public enum DUNGEONS implements Teleport {
        DORGESHKAAN("Dorgesh-kaan", 0, new int[]{3322,9608, 0}),
        ZANARIS("Zanaris", 0, new int[]{2452,4473, 0},9797),
        TZHAAR("Tzhaar City", 0, new int[]{2480,5174, 0},9808),
        LUNAR_ISLE("Lunar isle", 0, new int[]{2118,3891, 0},8508),
        FOSSIL_ISLAND("Fossil Island", 0, new int[]{3733, 3811, 0}),
        CAM_TORUM("Cam Torum", 0, new int[]{1437,9560, 0}),
        NEITIZNOT( "Neitiznot",2979,  new int[]{2311,3782, 0}),
        KELDAGRIM("Keldagrim", 0, new int[]{2887,10210, 0}),

        MOUNTKARUULM("Mount Karuulm", 8610, new int[]{1311, 3795, 0}),
        PRIFDDINAS( "Priffdinas",306,  new int[]{3234,6066, 0}),
        GREAT_CONCH("Great Conch", 0, new int[]{3168,2412, 0}),
       SHAMAN_TEMPLE("Shaman Temple", 8565, new int[]{1292, 10064, 0}),
        TAVERLY( "Taverly",306,  new int[]{2897, 3456, 0},11573),
        HOSIDIUS( "Hosidius",306,  new int[]{1755, 3598, 0}),
        KOUREND_CASTLE( "Kourend Castle",306,  new int[]{1644, 3673, 0}),
        ARCEUUS( "Arceuus",306,  new int[]{1669, 3748, 0}),
        LOVAKENGJ( "Lovakengj",306,  new int[]{1499, 3812, 0}),
        SHAYZIEN( "Shayzien",306,  new int[]{1536, 3563, 0}),
        PISCARILIUS( "Port Piscarilius",306,  new int[]{1803, 3786, 0}),

        ;
        private final String name;

        private final int npcID;
        private final int[] teleportCords;
        private final int regionUnlock;
        private final String description;

        DUNGEONS(String name, int npcID, int[] teleportCords) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, Teleport.DEFAULT_DESCRIPTION);
        }

        DUNGEONS(String name, int npcID, int[] teleportCords, int regionUnlock) {
            this(name, npcID, teleportCords, regionUnlock, Teleport.DEFAULT_DESCRIPTION);
        }

        DUNGEONS(String name, int npcID, int[] teleportCords, String description) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, description);
        }

        DUNGEONS(String name, int npcID, int[] teleportCords, int regionUnlock, String description) {
            this.name = name;
            this.npcID = npcID;
            this.teleportCords = teleportCords;
            this.regionUnlock = regionUnlock;
            this.description = description;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int[] getTeleportCords() {
            return teleportCords;
        }

        @Override
        public int getRegionUnlock() {
            return regionUnlock;
        }

        @Override
        public String getDescription() {
            return description;
        }

    }

    public enum SKILLING implements Teleport {

       // VARLAMORE( "Varlamore",306,  new int[]{1681, 3106, 0}),



        //AGILITY

        //TODO: trim these using ... if its too long
        AGIGNOME( "<icon=142> Gnome agility course",306,  new int[]{2474, 3437, 0}),
        AGIPYRAMID( "<icon=142> Agility Pyramid",306,  new int[]{3355, 2829, 0},13099),
        AGIBARB( "<icon=142> Barbarian agility course",306,  new int[]{2552, 3556, 0}),
        AGIPOLLY( "<icon=142> Pollnivneach rooftop",306,  new int[]{3351, 2961, 0},13358),
        AGIRELL( "<icon=142> Rellekka rooftop",306,  new int[]{2624, 3678, 0},10553),
        DRAYNOR( "<icon=142> Draynor rooftop",306,  new int[]{3080, 3250, 0}),
        CANIFIS("<icon=142> Canifis rooftop",306,  new int[]{3491, 3484, 0},13878),

        CATHERBY( "<icon=142> Seers village rooftop",306,  new int[]{2808, 3435, 0},10806),
        AL_KHARID( "<icon=142> Al-Kharid rooftop",306,  new int[]{3275, 3167, 0},13106),
        WILD_AGILITY_COURSE( "<icon=142> Wilderness Agility Course",-11,  new int[]{2998, 3916, 0},11837),
        BRIMHAVEN_AGILITY_ARENA( "<icon=142> Brimhaven Agility Arena",-10,  new int[]{2808,3189, 0},11057),
        //Herblore
        HERBLORE_HARDAH( "<icon=143> Nardah",306,  new int[]{3425, 2912, 0}, 13613,"Everything you need to train\\n\\n herblore"),
        HERBLORE_MASTERING_MIXOLOGY( "<icon=335> Mastering Mixology",306,  new int[]{1389,2918, 0},"\\n<icon=322> 60+"),

        //construction
MAHOGANY_HOMES("<icon=155> Mahogany Homes", 7417, new int[]{2990,3367, 0}),
        //farming
        FARMING_GUILD( "<icon=154> Farming Guild",306,  new int[]{1248, 3721, 0}),
        //thieving
        HAMHIDEOUT("<icon=144> H.A.M. Hideout",306,  new int[]{3061,4984,1}, 12694),
        DORGESHKAAN("<icon=144> Dorgesh-kaan", 0, new int[]{3322,9608, 0}),
        ROGUESDEN("<icon=144> Rogue's den",306,  new int[]{3061,4984,1}),
        POLLNIVNEACH("<icon=144> Pollnivneach", 0, new int[]{3322,9608, 0}),
        CIVITAILLAFORTIS("<icon=144> Wealthy Citizens", 0, new int[]{1680,3102, 0}),
        PIRATES("<icon=144> Pirates", 0, new int[]{2992,2281, 0}),
        GNOMES("<icon=144> Gnomes", 0, new int[]{2456,3425, 0},9781),
        VYRE("<icon=144> Vyres", 0, new int[]{3595,3189, 0},13878),
        PYRAMID_PLUNDER("<icon=144> Pyramid Plunder", 0, new int[]{3288, 2786, 0},13099),
        MORUIREK("<icon=144> Mor Ul Rek", 0, new int[]{3595,3189, 0},9807),
        ELVES("<icon=144> Elves", 0, new int[]{3247,6077, 0}),
        //FISHING SPOTS
        FISHING_GUILD("<icon=149> Fishing Guild", 0, new int[]{2611, 3393, 0}),

        //coking
        COOKING_GUILD( "<icon=150> Cooking Guild",0,  new int[]{3143,3442, 0}),

//prayer
        ECTOFUNTUS( "<icon=138> Ectofuntus",0,  new int[]{3659,3510, 0},14646),
        PRAYER_GUILD( "<icon=138> Prayer Guild",0,  new int[]{3052,3491, 0}),
//crafting guild
        CRAFTING_GUILD( "<icon=145> Crafting Guild",0,  new int[]{2933,3291, 0}),

        //mining guild
        MINING_GUILD( "<icon=147> Mining Guild",0,  new int[]{3046,9758, 0}),

        //woodcutting guild
        WOODCUTTING_GUILD( "<icon=152> Woodcutting Guild",0,  new int[]{1658,3504, 0}),
        //hunter
        HUNTER_PISCATORIS_HUNTER_AREA( "<icon=156> Piscatoris Hunter area",0,  new int[]{2351, 3597, 0}),
        HUNTER_FELDIP_HUNTER_AREA( "<icon=156> Feldip Hunter area",0,  new int[]{2525,2915, 0}),
        HUNTER_KOUREND_HUNTER_AREA( "<icon=156> Kourend Hunter area",0,  new int[]{1556,3440, 0}),
        HUNTER_RELLEKA_HUNTER_AREA( "<icon=156> Rellekka Hunter area",0,  new int[]{2719,3782, 0},10553),
        HUNTER_GUILD( "<icon=156> Hunter Guild",0,  new int[]{1558,3046, 0},10553),
        HUNTER_AERIAL_FISHING("<icon=156> Aerial Fishing", 8521, new int[]{1368, 3630, 0}),
        //runecrafting

        ZMI_ALTAR( "<icon=140> ZMI Altar",5552,  new int[]{22351,3597, 0}),



        ;

        private final String name;

        private final int npcID;
        private final int[] teleportCords;
        private final int regionUnlock;
        private final String description;

        SKILLING(String name, int npcID, int[] teleportCords) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, Teleport.DEFAULT_DESCRIPTION);
        }

        SKILLING(String name, int npcID, int[] teleportCords, int regionUnlock) {
            this(name, npcID, teleportCords, regionUnlock, Teleport.DEFAULT_DESCRIPTION);
        }

        SKILLING(String name, int npcID, int[] teleportCords, String description) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, description);
        }

        SKILLING(String name, int npcID, int[] teleportCords, int regionUnlock, String description) {
            this.name = name;
            this.npcID = npcID;
            this.teleportCords = teleportCords;
            this.regionUnlock = regionUnlock;
            this.description = description;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int[] getTeleportCords() {
            return teleportCords;
        }

        @Override
        public int getRegionUnlock() {
            return regionUnlock;
        }

        @Override
        public String getDescription() {
            return description;
        }
    }

    public enum PK implements Teleport {

        FEROX_ENCLAVE("Ferox Enclave", 306, new int[]{3134,3629,0}),
      //  TOURNAMENTS("Tournaments", 2662, new int[]{3109, 3481, 0}),
        WILDERNESS_GRAVEYARD("Wilderness Graveyard", 6604, new int[]{2975,3740, 0}),

        REV_CAVE("Revenant Cave", 7940, new int[]{3127,3835,0}),
        MAGE_BANK("Mage Bank", 1612, new int[]{2539, 4716, 0}),
        WEST_DRAGONS("West Dragons", 264, new int[]{2976, 3591, 0}),
        DARK_CASTLE("Dark Castle", 6606, new int[]{3020, 3632, 0}),
        ELDER_CHAOS_DRUID("Elder Chaos Druids", 6607, new int[]{3232, 3642, 0}),
        HILL_GIANTS("Hill Giants (Multi)", 2098, new int[]{3304, 3657, 0}),
        BLACK_CHIN("Black Chinchompa", 2912, new int[]{3137, 3767, 0}),
        LAVA_MAZE("Lava Maze", 6593, new int[]{3025, 3836, 0}),

        WILDY_GOD_WARS("Wildy God Wars Dungeon", 2237, new int[]{3021, 3738, 0}),
        WILDY_AGILITY("Wilderness Agility Course", 107, new int[]{3003, 3934, 0}),

        ;

        private final String name;
        private final int npcID;
        private final int[] teleportCords;
        private final int regionUnlock;
        private final String description;

        PK(String name, int npcID, int[] teleportCords) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, Teleport.DEFAULT_DESCRIPTION);
        }

        PK(String name, int npcID, int[] teleportCords, int regionUnlock) {
            this(name, npcID, teleportCords, regionUnlock, Teleport.DEFAULT_DESCRIPTION);
        }

        PK(String name, int npcID, int[] teleportCords, String description) {
            this(name, npcID, teleportCords, NO_REGION_UNLOCK, description);
        }

        PK(String name, int npcID, int[] teleportCords, int regionUnlock, String description) {
            this.name = name;
            this.npcID = npcID;
            this.teleportCords = teleportCords;
            this.regionUnlock = regionUnlock;
            this.description = description;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int[] getTeleportCords() {
            return teleportCords;
        }

        @Override
        public int getRegionUnlock() {
            return regionUnlock;
        }

        @Override
        public String getDescription() {
            return description;
        }

    }

    public interface Teleport {
        String DEFAULT_DESCRIPTION = " ";
        String getName();
        int[] getTeleportCords();
        String getDescription();

        default int getRegionUnlock() {
            return TeleportInterface.NO_REGION_UNLOCK;
        }
    }

}
