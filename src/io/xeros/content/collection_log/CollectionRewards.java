package io.xeros.content.collection_log;

import io.xeros.content.item.lootable.impl.*;
import io.xeros.content.bosses.scurrius.Scurrius;
import io.xeros.content.minigames.gauntlet.GauntletRewardChest;
import io.xeros.content.minigames.TombsOfAmascut.rooms.RoomSevenLoot;
import io.xeros.content.minigames.barrows.BarrowsChestDrops;
import io.xeros.content.trails.TreasureTrailsRewardItem;
import io.xeros.content.trails.TreasureTrailsRewards;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.items.GameItem;
import io.xeros.util.Color;
import io.xeros.util.discord.Discord;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static io.xeros.model.Items.ULTRA_MYSTERY_BOX;

public enum CollectionRewards {

    BARREL_CHEST(6342, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    DAGGANOTH_SUPREME(2265, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

        DAGANNOTH_PRIME(2266, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    DAGANNOTH_REX(2267, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    KING_BLACK_DRAGON(239, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    TORMENTED_DEMON(13601, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    KALPHITE_QUEEN(965, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    GAUNTLET(9024, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    FIGHT_CAVES(Npcs.TZTOK_JAD, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    BANDOS(2215, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    VARDORVIS(12223, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),    BRUTUS(15626, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    LEVIATHAN(12214, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    KRIL(3129, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    KREE(3162, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

        COMMANDER(2205, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    CORP(319, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    KRAKEN(494, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    CERB(5862, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    SIRE(5890, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    DEMONIC(7145, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    SHAMAN(6766, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    VORKATH(8060, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    ZULRAH(2042, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    LIZARDMAN_SHAMAN(8565, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    HYDRA(8621, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    NIGHTMARE(9425, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    SARACHNIS(8713, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    SCURRIUS(Scurrius.PUBLIC_NPC_ID, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    DUKE_SUCELLUS(12191, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    WHISPERER(io.xeros.content.bosses.whisperer.TheWhisperer.NPC_ID, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    GROTESQUE_GUARDIANS(7888, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    BRYOPHYA(8195, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    OBOR(7416, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    NEX(11278, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    ROYAL_TITANS(12596, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    MALEDICTUS(5126, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    GALVEK(8096, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    SOL_HEREDIT(12821, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    SHELLBANE_GRYHPHON(14860, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    VETRION(6611, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    CALLISTO(6503, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    SCORPIA(6615, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    VENENATIS(6610, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    ELEMENTAL(2054, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    FANATIC(6619, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    GIANT_MOLE(5779, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    ARCHAEOLOGIST(6618, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),



    YAMA(14176, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    QUEEN(8781, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),


    ARAXXOR(Npcs.ARAXXOR, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),


    HESPORI(Npcs.HESPORI, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),
    REVENANTS(7940, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    OLM(7554, new GameItem[]{ new GameItem(Items.ULTRA_MYSTERY_BOX) }),

    TOB(8360, new GameItem[]{ new GameItem(Items.ULTRA_MYSTERY_BOX) }),

    BARROWS(12327, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    BABA(11778, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),



    EASY(1, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    MEDIUM(2, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    HARD(3, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    MASTER(4, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),

    PETS(5, new GameItem[]{ new GameItem(Items.MYSTERY_BOX) }),




    ;

    public int NpcID;
    public GameItem[] Rewards;

    CollectionRewards(int NpcID, GameItem[] Rewards) {
        this.NpcID = NpcID;
        this.Rewards = Rewards;
    }

    public static ArrayList<GameItem> getForNpcID(int npcID) {
        ArrayList<GameItem> collectionRewards = new ArrayList<>();
        for (CollectionRewards value : CollectionRewards.values()) {
            if (value.NpcID == npcID) {
                collectionRewards.addAll(Arrays.asList(value.Rewards));
            }
        }
        return collectionRewards;
    }

    private static String formatCollectionLogName(String name) {
        String[] words = name.toLowerCase().split("_");
        StringBuilder formattedName = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (formattedName.length() > 0) {
                formattedName.append(' ');
            }
            formattedName.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return formattedName.toString();
    }

    public static boolean handleButton(Player player, int ID) {
        if (ID == 23236) {
            if (player.getCollectionLog().getCollections().containsKey(player.getCollectionLogNPC()+ "")) {
                ArrayList<GameItem> itemsObtained = player.getCollectionLog().getCollections().get(player.getCollectionLogNPC()+ "");
                if (itemsObtained != null) {
                    List<GameItem> drops = CollectionLog.getNpcLogItems(player.getCollectionLogNPC());
//                    if (player.getCollectionLogNPC() == 7554) {
//                        drops = RaidsChestRare.getRareDrops();
//                    } else
                        if (player.getCollectionLogNPC() >= 1 && player.getCollectionLogNPC() <= 4) {
                        drops.clear();
                        drops = TreasureTrailsRewardItem.toGameItems(TreasureTrailsRewards.getRewardsForType(player.getCollectionLogNPC()));
                    } else if (player.getCollectionLogNPC() == 5) {
                        drops.clear();
                        drops = PetHandler.getPetIds(true);


                    } else if (player.getCollectionLogNPC() == Npcs.THE_MAIDEN_OF_SUGADINTI) {
                        drops = TheatreOfBloodChest.getRareDrops();
                    } else if (player.getCollectionLogNPC() == Npcs.CRYSTALLINE_HUNLLEF_4) {
                        drops = GauntletRewardChest.getRareDrops();
                        } else if (player.getCollectionLogNPC() == 7554) {//AKA arbograve AKA chambers of xeric reward
                            drops = ArbograveChestItems.getRareDrops();
                    } else if (player.getCollectionLogNPC() == 12327) {
                        drops = BarrowsChestDrops.getCollectionLogDrops();

                    } else if (player.getCollectionLogNPC() == Npcs.BABA) {
                        drops = RoomSevenLoot.getRareDrops();
                    }
                    int obtained = CollectionLog.countObtainedItems(player.getCollectionLogNPC(), itemsObtained);
                    if (drops != null &&
                            drops.size() == obtained
                            && !player.getClaimedLog().contains(player.getCollectionLogNPC())) {
                        player.getClaimedLog().add(player.getCollectionLogNPC());
                        String collectionLogName = "Unknown";
                        for (CollectionRewards value : CollectionRewards.values()) {
                            if (value.NpcID == player.getCollectionLogNPC()) {
                                collectionLogName = formatCollectionLogName(value.name());
                                break;
                            }
                        }

                        for (GameItem gameItem : CollectionRewards.getForNpcID(player.getCollectionLogNPC())) {
                            player.getItems().addItemUnderAnyCircumstance(gameItem.getId(), gameItem.getAmount());
                        }
                        player.sendMessage("@gre@Your rewards have now been claimed!");
                        PlayerHandler.executeGlobalMessage("@blu@"+player.getDisplayName()+" has completed the "+ Color.DARK_GREEN.wrap(collectionLogName)+" collection log!");

                        var textChannel = Discord.getTextChannel(Discord.COLLECTION_LOG_CHANNEL);
                        if (textChannel != null) {
                            textChannel.sendMessage(player.getDisplayName() + " has just completed " + collectionLogName + " collection log!").queue();
                        }

//                        int[] bossIds = {14176,6342,2265,5779,12214,12223,15626,2266,2267,239,965,2215,3129,3162,2205,319,494,5862,5890,12821,7145,6766,8060,2042,8621,9425,8713,Npcs.ARAXXOR,7888,8195,7416,11278, 5126, 8096};
//                        int[] wildyIds = {6611, 6503, 6615, 6610, 2054, 6619, 6618, 8172, 8164};
//                        int[] raidIds = {7554, 8360};
//                        int[] other = {1, 2, 3, 4, 5, 10,12327,9024};
//                        if (Arrays.stream(bossIds).anyMatch(i -> i == player.getCollectionLogNPC())) {
//                            Pass.addExperience(player,3);
//                        } else if (Arrays.stream(wildyIds).anyMatch(i -> i == player.getCollectionLogNPC())) {
//                            Pass.addExperience(player,4);
//                        } else if (Arrays.stream(raidIds).anyMatch(i -> i == player.getCollectionLogNPC())) {
//                            Pass.addExperience(player,5);
//                        } else if (Arrays.stream(other).anyMatch(i -> i == player.getCollectionLogNPC())) {
//                            Pass.addExperience(player,5);
//                        }

                    } else if (drops != null && drops.size() == obtained
                            && player.getClaimedLog().contains(player.getCollectionLogNPC())) {
                        player.sendMessage("@red@You've already claimed the reward from this log!");
                    } else if (drops != null &&
                            drops.size() != obtained) {
                        player.sendMessage("@red@You have not completed the log yet!");
                    }
                }
            }
            return true;
        }


        return false;
    }

}
