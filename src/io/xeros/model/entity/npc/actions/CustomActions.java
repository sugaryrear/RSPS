package io.xeros.model.entity.npc.actions;

import io.xeros.content.questing.runemysteries.RuneMysteriesQuest;

import io.xeros.Configuration;
import io.xeros.content.achievement_diary.impl.ArdougneDiaryEntry;
import io.xeros.content.achievement_diary.impl.WesternDiaryEntry;
import io.xeros.content.minigames.arbograve.CaptainRimorDialogue;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.content.bosspoints.JarsToPoints;
import io.xeros.content.bosses.yama.YamaInstance;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.minigames.Sailing;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.skills.agility.BrimhavenAgilityArena;
import io.xeros.content.skills.fishing.ArielFishing;
import io.xeros.content.skills.slayer.NewInterface;
import io.xeros.content.taskmaster.TaskMaster;
import io.xeros.content.taskmaster.TaskMasterKills;
import io.xeros.content.ytmanager.YTManager;
import io.xeros.content.tournaments.TourneyManager;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCAction;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;
import io.xeros.sql.ingamestore.StoreInterface;

import static io.xeros.Configuration.RUNES_COOLDOWN_MS;
import static io.xeros.Configuration.TRAINING_ARROWS_COOLDOWN_MS;
import static io.xeros.model.Npcs.JORZIK;
import static io.xeros.model.Npcs.MARTIN_THE_MASTER_GARDENER;

import io.xeros.content.skills.Skill;
import io.xeros.content.skills.slayer.Task;

import java.util.Optional;
public class CustomActions {

    private static final int TAXIDERMIST = 3096;


    /** Item you use on the taxidermist -> stuffed product, cost, and intro line(s). */
    private static final class Stuffable {
        final int product;
        final int cost;
        final String[] intro; // 1 or more "first" lines
        Stuffable(int product, int cost, String... intro) {
            this.product = product;
            this.cost = cost;
            this.intro = intro;
        }
    }

    private static final java.util.Map<Integer, Stuffable> TAXIDERMY_ITEMS = new java.util.HashMap<>();
    static {
        // Big fish
        TAXIDERMY_ITEMS.put(7989, new Stuffable(7990, 1_000,
                "That's a mighty fine sea bass you've caught there."));
        TAXIDERMY_ITEMS.put(7991, new Stuffable(7992, 2_500,
                "Don't point that thing at me!"));
        TAXIDERMY_ITEMS.put(7993, new Stuffable(7994, 5_000,
                "That's quite a fearsome shark! You've done everyone a service by removing it from the sea!"));
        // Heads
        TAXIDERMY_ITEMS.put(7975, new Stuffable(7982, 1_000,
                "That's a very fine crawling hand."));
        TAXIDERMY_ITEMS.put(7976, new Stuffable(7983, 2_000,
                "A cockatrice! Beautiful, isn't it? Look at the plumage!"));
        TAXIDERMY_ITEMS.put(7977, new Stuffable(7984, 4_000,
                "My, he's a scary-looking fellow, isn't he? He'll look good on your wall!"));
        TAXIDERMY_ITEMS.put(7978, new Stuffable(7985, 6_000,
                "A kurask? Splendid! Look at those horns!"));
        TAXIDERMY_ITEMS.put(7979, new Stuffable(7986, 12_000,
                "Goodness, an abyssal demon!",
                "See how it's still glowing? I'll have to use some magic to preserve that."));
        TAXIDERMY_ITEMS.put(7980, new Stuffable(7987, 50_000,
                "Three?! This must be a King Black Dragon!",
                "I'll have to get out my heavy duty tools -- this skin's as tough as iron!"));
        TAXIDERMY_ITEMS.put(7981, new Stuffable(7988, 50_000,
                "That must be the biggest kalphite I've ever seen!",
                "Preserving insects is always tricky. I'll have to be careful..."));
    }


//prolly the quickest way to do fast npc actions
    private static final int BROTHER_JERED = 2578;
    private static final int PRAYER_CAPE = 9759;
    private static final int PRAYER_CAPE_T = 9760;
    private static final int PRAYER_HOOD = 9761;
    private static final int PRAYER_CAPE_COST = 99_000;
    private static final int HITPOINTS_CAPE = 9768;
    private static final int HITPOINTS_CAPE_T = 9769;
    private static final int HITPOINTS_HOOD = 9770;
    private static final int HITPOINTS_CAPE_COST = 99_000;
    private static final int KARAMJA_TRAVEL_NPC = 3_645;
    private static final int KARAMJA_TRAVEL_COST = 30;
    private static final int PORT_SARIM_TO_KARAMJA_ROUTE = 5;
    private static final int SHANTAY_NPC = 4_642;
    private static final int SHANTAY_PASS_COST = 5;

    /**
     * Name-based banker hook. Called from NpcOptionOne before the generic
     * "Welcome to the bank of Runescape!" fallback.
     * @return true if this npc was a banker and we handled the click.
     */
    public static boolean openBankerDialogue(Player player, NPC npc) {
        if (npc == null) {
            return false;
        }

        NpcDef def = NpcDef.forId(npc.getNpcId());
        if (def == null || def.getName() == null) {
            return false;
        }

        String name = def.getName().toLowerCase();
        if (!name.contains("banker")) {
            return false;
        }

        new DialogueBuilder(player)
                .npc(npc.getNpcId(), DialogueExpression.CALM, "Good day, how may I help you?")
                .option("Select an option:",
                        new DialogueOption("I'd like to access my bank account, please.", p -> {

                            p.getItems().openUpBank();
                        }),
                        new DialogueOption("I'd like to check my PIN settings.", p -> {

                            p.getBankPin().bankPinSettings();

                        }),
                        new DialogueOption("I'd like to collect items.", p -> {

                            p.getTradePost().openMyOffers();
                        }))
                .send();

        return true;
    }
    /** Option-1 "Talk-to" dialogue for the Taxidermist. */
    public static void openTaxidermistDialogue(Player player, int npcId) {
        new DialogueBuilder(player)
                .npc(npcId, DialogueExpression.CALM,
                        "Oh, hello. Have you got something you want preserving?")
                .option("Select an option:",
                        new DialogueOption("Yes please.", p -> {
                            new DialogueBuilder(p)
                                    .player(DialogueExpression.CALM, "Yes please.")
                                    .npc(npcId, DialogueExpression.CALM, "Give it to me to look at then.")
                                    .send();
                        }),
                        new DialogueOption("Not right now.", p -> {
                            new DialogueBuilder(p)
                                    .player(DialogueExpression.CALM, "Not right now.")
                                    .npc(npcId, DialogueExpression.CALM,
                                            "Well, you go kill things so I can stuff them, eh?")
                                    .send();
                        }),
                        new DialogueOption("What?", p -> {
                            new DialogueBuilder(p)
                                    .player(DialogueExpression.LAUGH_1, "What?")
                                    .npc(npcId, DialogueExpression.CALM,
                                            "If you bring me a monster head or a very big fish, I can preserve it for you so you can mount it in your house.",
                                            "I hear there are all sorts of exotic creatures in the Slayer Tower -- I'd like a chance to stuff one of them!")
                                    .send();
                        }))
                .send();
    }

    /**
     * Called from ItemOnNpc handling. Returns true if the taxidermist consumed this interaction.
     */
    public static boolean handleTaxidermistItemOnNpc(Player player, NPC npc, int itemId, int slot) {
        if (npc.getNpcId() != TAXIDERMIST) {
            return false;
        }

        Stuffable stuffable = TAXIDERMY_ITEMS.get(itemId);
        if (stuffable == null) {
            // Not a valid item for the taxidermist.
            new DialogueBuilder(player)
                    .npc(npc.getNpcId(), DialogueExpression.CALM, "Don't be silly, I can't preserve that!")
                    .send();
            return true;
        }

        // Build the intro: item lines, then the cost line.
        DialogueBuilder b = new DialogueBuilder(player)
                .npc(npc.getNpcId(), DialogueExpression.HAPPY, stuffable.intro)
                .npc(npc.getNpcId(), DialogueExpression.HAPPY,
                        "I can preserve that for you for " + formatGp(stuffable.cost) + " coins.");

        if (player.getItems().getInventoryCount(995) < stuffable.cost) {
            b.player(DialogueExpression.SAD, "Maybe another time.")
                    .send();
            return true;
        }

        b.option("Select an option:",
                        new DialogueOption("Yes please.", p -> {
                            if (!p.getItems().playerHasItem(itemId)) {
                                return;
                            }
                            if (p.getItems().getInventoryCount(995) < stuffable.cost) {
                                p.getPA().closeAllWindows();
                                p.sendMessage("You no longer have enough coins.");
                                return;
                            }
                            p.getItems().deleteItem2(itemId, 1);
                            p.getItems().deleteItem2(995, stuffable.cost);
                            p.getItems().addItemUnderAnyCircumstance(stuffable.product, 1);
                            new DialogueBuilder(p)
                                    .player(DialogueExpression.HAPPY, "Yes please.")
                                    .npc(npc.getNpcId(), DialogueExpression.HAPPY, "There you go!")
                                    .send();
                        }),
                        new DialogueOption("No thanks.", p -> {
                            new DialogueBuilder(p)
                                    .player(DialogueExpression.CALM, "No thanks.")
                                    .npc(npc.getNpcId(), DialogueExpression.CALM,
                                            "All right, come back if you change your mind, eh?")
                                    .send();
                        }))
                .send();

        return true;
    }

    private static void openEliteVoidKnightDialogue(Player player, int npcId) {
        DialogueBuilder dialogue = new DialogueBuilder(player)
                .setNpcId(npcId)
                .npc("Do you wish me to upgrade any Void Knight armour for you?");
        addEliteVoidKnightOptions(dialogue, npcId).send();
    }

    private static DialogueBuilder addEliteVoidKnightOptions(DialogueBuilder dialogue, int npcId) {
        return dialogue.option("Select an option:",
                new DialogueOption("What does that do?", player -> {
                    DialogueBuilder explanation = new DialogueBuilder(player)
                            .setNpcId(npcId)
                            .player("What does that do?")
                            .npc("The top and robes can be upgraded,",
                                    "separately, to give each piece a +3 prayer bonus.",
                                    "It costs 200 Commendation points to",
                                    "upgrade each item.");
                    addEliteVoidKnightOptions(explanation, npcId).send();
                }),
                new DialogueOption("Yes please.", player -> player.start(new DialogueBuilder(player)
                        .setNpcId(npcId)
                        .player("Yes please.")
                        .npc("Very well. Hand me the top or robe you wish me to upgrade.",
                                "It costs 200 Commendation points to upgrade each item."))),
                new DialogueOption("No thanks.", player -> player.start(new DialogueBuilder(player)
                        .setNpcId(npcId)
                        .player("No thanks."))));
    }

    /** Exchanges one Void Knight top or robe for its elite version. */
    public static boolean handleEliteVoidUpgradeItemOnNpc(Player player, NPC npc, int itemId, int slot) {
        if (npc.getNpcId() != Npcs.ELITE_VOID_KNIGHT
                || (itemId != Items.VOID_KNIGHT_TOP && itemId != Items.VOID_KNIGHT_ROBE)) {
            return false;
        }

        if (slot < 0 || slot >= player.playerItems.length || player.playerItems[slot] != itemId + 1) {
            player.sendMessage("That Void Knight armour is no longer in your inventory.");
            return true;
        }

        if (player.pcPoints < 200) {
            player.sendMessage("You need 200 Pest Control commendation points to upgrade this item.");
            return true;
        }

        int upgradedItemId = itemId == Items.VOID_KNIGHT_TOP ? Items.ELITE_VOID_TOP : Items.ELITE_VOID_ROBE;
        player.getItems().deleteItem(itemId, slot, 1);
        player.pcPoints -= 200;
        player.getItems().addItemUnderAnyCircumstance(upgradedItemId, 1);

        player.getDiaryManager().getWesternDiary().progress(WesternDiaryEntry.UPGRADE_VOID);
        player.sendMessage("The Elite Void Knight upgrades your Void Knight "
                + (itemId == Items.VOID_KNIGHT_TOP ? "top" : "robe") + ".");
        return true;
    }

    /** Formats 1000 -> "1,000" etc. */
    private static String formatGp(int amount) {
        return String.format("%,d", amount);
    }
    public static void loadActions() {

//        NPCAction.register(Npcs.MYSTERIOUS_STRANGER_2, 1, (player, npc) -> new MysteriousStrangerDialogue(player));
// Talk-to
        NPCAction.register(Npcs.CAPTAIN_RIMOR, 1, (player, npc) -> {
            player.start(new CaptainRimorDialogue(player, 1));
        });

// Claim-cape
        NPCAction.register(Npcs.CAPTAIN_RIMOR, 2, (player, npc) -> {
            player.start(new CaptainRimorDialogue(player, 2));
        });
        NPCAction.register(Npcs.CAPN_IZZY_NO_BEARD, 1, (player, npc) ->
                BrimhavenAgilityArena.openEntryDialogue(player, npc.getNpcId()));
        NPCAction.register(7650, 1, (player, npc) -> player.start(new DialogueBuilder(player)
                .setNpcId(npc.getNpcId())
                .setExpression(DialogueExpression.CALM)
                .npc("The Brimhaven Agility Arena is a test of your agility.")
                .npc("Cross the obstacles and tag the dispenser marked by the arrow before it moves.")
                .npc("Bring your tickets here to trade them for Agility experience or rewards.")));
        NPCAction.register(7650, 2, (player, npc) -> player.getShops().openShop(233));
        NPCAction.register(7650, 3, (player, npc) -> BrimhavenAgilityArena.openArenaRewards(player));

        NPCAction.register(TAXIDERMIST, 1, (player, npc) -> openTaxidermistDialogue(player, npc.getNpcId()));
        NPCAction.register(Npcs.ELITE_VOID_KNIGHT, 1, (player, npc) -> openEliteVoidKnightDialogue(player, npc.getNpcId()));
        NPCAction.register(SHANTAY_NPC, 3, (player, npc) -> buyShantayPass(player, npc.getNpcId()));
        NPCAction.register(BROTHER_JERED, 1, (player, npc) -> openBrotherJeredDialogue(player, npc.getNpcId()));

        NPCAction.register(MARTIN_THE_MASTER_GARDENER, 1, (player, npc) -> openMartinDialogue(player, npc.getNpcId()));
        NPCAction.register(Npcs.SURGEON_GENERAL_TAFANI, 1, (player, npc) -> openTafaniDialogue(player, npc.getNpcId()));
        registerArdougneDiaryNpcs();
        NPCAction.register(Npcs.SQUIRE_9, 2, (player, npc) -> {
            player.getShops().openShop(2);
        });
        NPCAction.register(Npcs.SQUIRE_11, 2, (player, npc) -> {//travel from port sarim to pest control
            Sailing.startTravel(player, 14);
        });
        NPCAction.register(Npcs.SQUIRE_10, 2, (player, npc) -> {//travel from pest control to port sarim
            Sailing.startTravel(player, 15);
        });
        NPCAction.register(Npcs.SQUIRE_8, 2, (player, npc) -> {
            player.getShops().openShop(161);
        });
        NPCAction.register(Npcs.SQUIRE_6, 2, (player, npc) -> {
            player.getShops().openShop(164);
        });
        NPCAction.register(Npcs.AMELIA, 2, (player, npc) -> {
            player.getShops().openShop(28);
        });
        NPCAction.register(Npcs.CANDLE_MAKER, 2, (player, npc) -> {
            player.getShops().openShop(160);
        });
        // Sawmill operator (3101) - option 3 trade shop
        NPCAction.register(3101, 3, (player, npc) -> {
            player.getShops().openShop(188);
        });
        NPCAction.register(10631, 2, (player, npc) -> {//dusuri star shop
            player.getShops().openShop(191);
        });
        // Stonemason (3098) - option 2 trade shop
        NPCAction.register(3098, 2, (player, npc) -> {
            player.getShops().openShop(213);
        });
        // Garden supplier (3102) - option 2 trade shop
        NPCAction.register(3102, 2, (player, npc) -> {
            player.getShops().openShop(215);
        });
        NPCAction.register(7317, 2, (player, npc) -> TourneyManager.getSingleton().openJoinInterface(player));
        NPCAction.register(3214, 2, (player, npc) -> {
            player.getShops().openShop(126);
        });
        NPCAction.register(996, 2, (player, npc) -> {
            player.getShops().openShop(140);
        });
        NPCAction.register(1656, 2, (player, npc) -> {
            player.getShops().openShop(170);
        });
        NPCAction.register(4687, 2, (player, npc) -> {
            player.getShops().openShop(177);
        });        NPCAction.register(8721, 2, (player, npc) -> {
            player.getShops().openShop(131);
        });
        NPCAction.register(10407, 1, (player, npc) -> player.start(
                new DialogueBuilder(player).option("Select an option:",
                        new DialogueOption("Travel to Relleka", p -> {
                            p.getPA().closeAllWindows();
                            Sailing.startTravel(p, 20);
                        }),
                        new DialogueOption("Cancel", p -> p.getPA().closeAllWindows()))
        ));
        NPCAction.register(KARAMJA_TRAVEL_NPC, 1, (player, npc) -> player.start(
                new DialogueBuilder(player)
                        .setNpcId(npc.getNpcId())
                        .npc("hello, where would you like to travel?")
                        .option("Select an option:",
                                new DialogueOption("Karamja", p -> travelToKaramja(p, npc.getNpcId())),
                                new DialogueOption("Cancel", p -> p.getPA().closeAllWindows()))
        ));
        NPCAction.register(1165, 1, (player, npc) -> player.start(
                new DialogueBuilder(player)
                        .setNpcId(npc.getNpcId())
                        .npc("Would you like to travel to Entrana?")
                        .option("Select an option:",
                                new DialogueOption("Yes", p -> {
                                    p.getPA().closeAllWindows();
                                    Sailing.startTravel(p, 1);
                                }),
                                new DialogueOption("Cancel", p -> p.getPA().closeAllWindows()))
        ));

        // Lokar Searunner - travel to Pirate's Cove
        NPCAction.register(3855, 1, (player, npc) -> player.start(
                new DialogueBuilder(player)
                        .setNpcId(npc.getNpcId())
                        .npc("Would you like to travel to Pirate's cove?")
                        .option("Select an option:",
                                new DialogueOption("Yes", p -> {
                                    p.getPA().closeAllWindows();
                                    AgilityHandler.delayFade(p, "NONE", 2213, 3794, 0,
                                            "You travel to pirate's cove...", "", 2);
                                }),
                                new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows()))
        ));

        // Captain Bentley - travel to Lunar Isle
        NPCAction.register(6650, 1, (player, npc) -> player.start(
                new DialogueBuilder(player)
                        .setNpcId(npc.getNpcId())
                        .npc("Would you like to travel to lunar isle?")
                        .option("Select an option:",
                                new DialogueOption("Yes", p -> {
                                    p.getPA().closeAllWindows();
                                    AgilityHandler.delayFade(p, "NONE", 2136, 3900, 2,
                                            "You travel to lunar isle...", "", 2);
                                }),
                                new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows()))
        ));

        NPCAction.register(8403, 1, (player, npc) -> player.start(
                new DialogueBuilder(player)
                        .setNpcId(npc.getNpcId())
                        .player(DialogueExpression.SPEAKING_CALMLY, "How do I get past the door inside?")
                        .npc(DialogueExpression.SPEAKING_CALMLY,
                                "What you need to do is drop something heavy",
                                "on one of the tiles then stand on the other.",
                                "Try this!")
                        .option("Select an option:",
                                new DialogueOption("Take a pet rock", p -> givePetRockIfNeeded(p, npc.getNpcId())),
                                DialogueBuilder.EXIT_DIALOGUE_OPTION)
        ));

        NPCAction.register(8403, 2, (player, npc) -> givePetRockIfNeeded(player, npc.getNpcId()));

        NPCAction.register(2884, 2, (player, npc) -> {
            player.getShops().openShop(117);
        });     NPCAction.register(9535, 2, (player, npc) -> {
            player.getShops().openShop(30);
        });
        NPCAction.register(14838, 2, (player, npc) -> {
            player.getShops().openShop(158);
        });
        NPCAction.register(2882, 2, (player, npc) -> {
            player.getShops().openShop(63);
        });
        NPCAction.register(2883, 2, (player, npc) -> {
            player.getShops().openShop(123);
        });

        NPCAction.register(10619, 2, (player, npc) -> {
            player.getShops().openShop(134);
        });




        NPCAction.register(1053, 2, (player, npc) -> {
            player.getShops().openSkillCape();
        });

        NPCAction.register(7668, 1, (player, npc) -> {
            player.start(new DialogueBuilder(player).option("Start Yama?",
                    new DialogueOption("Yes.", c -> {
                        new YamaInstance().enter(c);
                        c.getPA().closeAllWindows();

                    }),
                    new DialogueOption("No.", plr -> {
                        plr.getPA().closeAllWindows();
                    })));
        });
//league tutor
        NPCAction.register(315, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .setNpcId(npc.getNpcId())
                            .setExpression(DialogueExpression.CALM)
                            .npc("To level up your tier you must complete various",
                                    "League Tasks. You can find a list of Tasks",
                                    "in your quest tab")

            );
        });
        NPCAction.register(7050, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .setNpcId(npc.getNpcId())
                            .setExpression(DialogueExpression.CALM)
                            .npc("To cast spells using the Arceuus spellbook","you either need to have a book of the dead",
                                    "in your inventory or be wearing it")

            );
        });
        NPCAction.register(7050, 2, (player, npc) -> {
            player.getShops().openShop(163);
        });
        NPCAction.register(7050, 3, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .option("Select an option:",
                                    new DialogueOption("Normal spellbook", p -> {
                                        p.getPA().closeAllWindows();
                                        p.setSidebarInterface(6, 938);
                                        p.playerMagicBook = 0;
                                        p.autocasting = false;
                                        p.sendMessage("You feel a drain on your memory.");
                                        p.autocastId = -1;
                                        p.getPA().resetAutocast();

                                    }),
                                    new DialogueOption("Arceuus Spellbook", p -> {
                                        p.getPA().closeAllWindows();
                                        p.sendMessage("You switch to the arceuus spellbook.");
                                        p.setSidebarInterface(6, 80304);
                                         p.playerMagicBook = 3;
                                        p.autocastId = -1;
                                        p.autocasting = false;
                                        p.getPA().resetAutocast();
                                    })
                            )
            );
        });
        NPCAction.register(315, 3, (player, npc) -> {
            PrestigePerks.openInterface(player);
        });
        NPCAction.register(315, 2, (player, npc) -> {
            player.getShops().openShop(162);
        });
        NPCAction.register(4094, 2, (player, npc) -> {
            player.getShops().openShop(178);
        });
        NPCAction.register(776, 2, (player, npc) -> {
            player.getShops().openShop(83);
        });
        NPCAction.register(JORZIK, 2, (player, npc) -> {
            player.getShops().openShop(94);
        });


        NPCAction.register(3208, 2, (player, npc) -> {
            player.getShops().openShop(84);
        });
        NPCAction.register(500, 2, (player, npc) -> {
            player.getShops().openShop(85);
        });

        NPCAction.register(8722, 2, (player, npc) -> {
            player.getShops().openShop(86);
        });
        NPCAction.register(6524, 2, (player, npc) -> {
            player.getShops().openShop(87);
        });
        NPCAction.register(3210, 2, (player, npc) -> {
            player.getShops().openShop(88);
        });

        NPCAction.register(3207, 2, (player, npc) -> {
            player.getShops().openShop(89);
        });
        NPCAction.register(8680, 2, (player, npc) -> {
            player.getShops().openShop(91);
        });
        NPCAction.register(3203, 2, (player, npc) -> {
            player.getShops().openShop(93);
        });
        NPCAction.register(2818, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .setNpcId(npc.getNpcId())
                            .setExpression(DialogueExpression.CALM)
                            .npc("Welcome! This is a general store.",
                                    "Prices here change based on how much stock we have.")
                            .npc("Selling items:",
                                    "If we have ZERO of that item in stock,",
                                    "we buy it for 40% of its in-game value.")
                            .npc("Overstock affects selling:",
                                    "Each overstocked item lowers your sell price",
                                    "by 3% per extra item.")
                            .npc("Buying items:",
                                    "Stock starts at 130%",
                                    "of the item's in-game value.")
                            .npc("As stock increases, buying gets cheaper:",
                                    "Each extra item in stock reduces the buy price",
                                    "by 3%.")
                            .option("What would you like to do?",
                                    new DialogueOption("Open the General Store", p -> {
                                        // replace with your actual shop open id:
                                        // p.getShops().openShop(GENERAL_STORE_SHOP_ID);
                                        if (true) {
                                            p.getShops().openShop(2);
                                        } else {
                                            p.sendMessage("Set GENERAL_STORE_SHOP_ID in CustomActions.");
                                            p.getPA().closeAllWindows();
                                        }
                                    }),
                                    DialogueBuilder.EXIT_DIALOGUE_OPTION
                            )
            );
        });

        NPCAction.register(2821, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .setNpcId(npc.getNpcId())
                            .setExpression(DialogueExpression.CALM)
                            .npc("Welcome! This is a general store.",
                                    "Prices here change based on how much stock we have.")
                            .npc("Selling items:",
                                    "If we have ZERO of that item in stock,",
                                    "we buy it for 40% of its in-game value.")
                            .npc("Overstock affects selling:",
                                    "Each overstocked item lowers your sell price",
                                    "by 3% per extra item.")
                            .npc("Buying items:",
                                    "Stock starts at 130%",
                                    "of the item's in-game value.")
                            .npc("As stock increases, buying gets cheaper:",
                                    "Each extra item in stock reduces the buy price",
                                    "by 3%.")
                            .option("What would you like to do?",
                                    new DialogueOption("Open the General Store", p -> {
                                        // p.getShops().openShop(GENERAL_STORE_SHOP_ID);
                                        if (true) {
                                            p.getShops().openShop(122);
                                        } else {
                                            p.sendMessage("Set GENERAL_STORE_SHOP_ID in CustomActions.");
                                            p.getPA().closeAllWindows();
                                        }
                                    }),
                                    DialogueBuilder.EXIT_DIALOGUE_OPTION
                            )
            );
        });
        NPCAction.register(7386, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .setNpcId(npc.getNpcId())
                            .setExpression(DialogueExpression.CALM)
                            .npc("In automatic mode, when the furnace is low on coke,",
                                    "I will automatically add more.")
            );
        });
        ArielFishing.init();

        NPCAction.register(8623, 3, (player, npc) -> {
            openSlayerShopOptions(player);
        });
        NPCAction.register(8623, 4, (player, npc) -> {
            NewInterface.Open(player);
        });


        NPCAction.register(13618, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(13618, "'Ello, and what are you after then?")
                            .option("Select an option:",
                                    new DialogueOption("I need another assignment.", p -> {
                                        Optional<Task> taskOpt = p.getSlayer().getTask();

                                        if (taskOpt.isEmpty() || p.getSlayer().getTaskAmount() <= 0) {
                                            p.getSlayer().createNewTask(13618, false);

                                            if (p.getSlayer().getTask().isPresent() && p.getSlayer().getTaskAmount() > 0) {
                                                p.start(
                                                        new DialogueBuilder(p)
                                                                .player(DialogueExpression.SPEAKING_CALMLY, "I need an assignment!")
                                                                .npc(13618,
                                                                        "Excellent, you're doing great.",
                                                                        "Your new task is to kill " + p.getSlayer().getTaskAmount() + " " + p.getSlayer().getTask().get().getFormattedName() + "."
                                                                )
                                                );
                                            }
                                            return;
                                        }

                                        Task currentTask = taskOpt.get();
                                        int amountLeft = p.getSlayer().getTaskAmount();

                                        if (currentTask.getLevel() > p.playerLevel[Skill.SLAYER.getId()]) {
                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(13618,
                                                                    "You're still hunting " + currentTask.getFormattedName() + ", with " + amountLeft + " to go.",
                                                                    "I don't think that's a suitable task for you.",
                                                                    "Shall I cancel it? This will not wipe your task streaks."
                                                            )
                                                            .option("Select an option:",
                                                                    new DialogueOption("Yes, please cancel it.", pp -> {
                                                                        pp.start(
                                                                                new DialogueBuilder(pp)
                                                                                        .player(DialogueExpression.SPEAKING_CALMLY, "Yes, please cancel it.")
                                                                                        .npc(13618,
                                                                                                "Alright, consider the task cancelled.",
                                                                                                "You can now get a new assignment when you want one."
                                                                                        )
                                                                        );
                                                                        pp.getSlayer().removeCurrentTask();
                                                                    }),
                                                                    new DialogueOption("No, thanks, I want to try doing it.", pp -> {
                                                                        pp.start(
                                                                                new DialogueBuilder(pp)
                                                                                        .player(DialogueExpression.SPEAKING_CALMLY, "No, thanks, I want to try doing it.")
                                                                                        .npc(13618, "Good luck with that.")
                                                                        );
                                                                    })
                                                            )
                                            );
                                            return;
                                        }

                                        boolean assignedByTurael = p.getSlayer().getMaster() == 13618;

                                        if (assignedByTurael) {
                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(13618,
                                                                    "You're still hunting " + currentTask.getFormattedName() + ", you have " + amountLeft + " to go."
                                                            )
                                            );
                                            return;
                                        }

                                        p.start(
                                                new DialogueBuilder(p)
                                                        .npc(13618,
                                                                "You're still hunting " + currentTask.getFormattedName() + ", you have " + amountLeft + " to go.",
                                                                "Although, it's not an assignment that I'd normally give...",
                                                                "I guess I could give you a new assignment, if you'd like."
                                                        )
                                                        .npc(13618,
                                                                "If you do get a new one, you will reset your standard task streak of " + p.getSlayer().getConsecutiveTasks() + ".",
                                                                "It won't affect your Wilderness task streak.",
                                                                "Is that okay?"
                                                        )
                                                        .option("Select an option:",
                                                                new DialogueOption("Yes, please.", pp -> {
                                                                    pp.getSlayer().createNewTask(13618, false);

                                                                    if (pp.getSlayer().getTask().isPresent() && pp.getSlayer().getTaskAmount() > 0) {
                                                                        pp.start(
                                                                                new DialogueBuilder(pp)
                                                                                        .npc(13618,
                                                                                                "Excellent, you're doing great.",
                                                                                                "Your new task is to kill " + pp.getSlayer().getTaskAmount() + " " + pp.getSlayer().getTask().get().getFormattedName() + "."
                                                                                        )
                                                                        );
                                                                    }
                                                                }),
                                                                new DialogueOption("No, thanks.", pp -> {
                                                                    pp.start(new DialogueBuilder(pp).player(DialogueExpression.SPEAKING_CALMLY, "No, thanks."));
                                                                })
                                                        )
                                        );
                                    }),
                                    new DialogueOption("Have you any rewards for me, or anything to trade?", p -> {
                                        p.start(
                                                new DialogueBuilder(p)
                                                        .player(DialogueExpression.SPEAKING_CALMLY, "Have you any rewards for me, or anything to trade?")
                                                        .npc(13618,
                                                                "I have quite a few rewards you can earn,",
                                                                "and a wide variety of Slayer equipment for sale."
                                                        )
                                                        .option("Select an option:",
                                                                new DialogueOption("Look at rewards.", pp -> {
                                                                    NewInterface.Open(pp);
                                                                }),
                                                                new DialogueOption("Look at shop.", pp -> {
                                                                    openSlayerShopOptions(pp);
                                                                }),
                                                                new DialogueOption("Cancel.", pp -> {
                                                                    pp.getPA().closeAllWindows();
                                                                })
                                                        )
                                        );
                                    })
                            )
            );
        });
        NPCAction.register(13618, 2, (player, npc) -> {
            if (player.getSlayer().getTask().isPresent() && player.getSlayer().getTaskAmount() > 0) {
                player.sendMessage("You already have a Slayer task.");
                return;
            }
            player.getSlayer().createNewTask(13618, false);
        });

        NPCAction.register(13618, 3, (player, npc) -> {
            openSlayerShopOptions(player);
        });

        NPCAction.register(13618, 4, (player, npc) -> {
            NewInterface.Open(player);
        });

        NPCAction.register(13620, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(13620, "'Ello, and what are you after then?")
                            .option("Select an option:",
                                    new DialogueOption("I need another assignment.", p -> {
                                        p.start(new DialogueBuilder(p).player("I need another assignment."));

                                        Optional<Task> taskOpt = p.getSlayer().getTask();

                                        if (taskOpt.isPresent() && p.getSlayer().getTaskAmount() > 0) {
                                            Task currentTask = taskOpt.get();
                                            int amountLeft = p.getSlayer().getTaskAmount();

                                            if (currentTask.getLevel() > p.playerLevel[Skill.SLAYER.getId()]) {
                                                p.start(
                                                        new DialogueBuilder(p)
                                                                .npc(13620,
                                                                        "You're still hunting " + currentTask.getFormattedName() + ", with " + amountLeft + " to go.",
                                                                        "I don't think that's a suitable task for you.",
                                                                        "Shall I cancel it? This will not wipe your task streaks."
                                                                )
                                                                .option("Select an option:",
                                                                        new DialogueOption("Yes, please cancel it.", pp -> {
                                                                            pp.getSlayer().removeCurrentTask();
                                                                            pp.start(
                                                                                    new DialogueBuilder(pp)
                                                                                            .player("Yes, please cancel it.")
                                                                                            .npc(13620,
                                                                                                    "Alright, consider the task cancelled.",
                                                                                                    "You can now get a new assignment when you want one."
                                                                                            )
                                                                            );
                                                                        }),
                                                                        new DialogueOption("No, thanks, I want to try doing it.", pp -> {
                                                                            pp.start(
                                                                                    new DialogueBuilder(pp)
                                                                                            .player("No, thanks, I want to try doing it.")
                                                                                            .npc(13620, "Good luck with that.")
                                                                            );
                                                                        })
                                                                )
                                                );
                                                return;
                                            }

                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(13620,
                                                                    "You're still hunting " + currentTask.getFormattedName() + ", you have " + amountLeft + " to go.",
                                                                    "Come back when you've finished your task."
                                                            )
                                            );
                                            return;
                                        }

                                        p.getSlayer().createNewTask(13620, false);

                                        if (p.getSlayer().getTask().isPresent() && p.getSlayer().getTaskAmount() > 0) {
                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(13620,
                                                                    "Excellent, you're doing great.",
                                                                    "Your new task is to kill " + p.getSlayer().getTaskAmount() + " " + p.getSlayer().getTask().get().getFormattedName() + "."
                                                            )
                                                            .option("Select an option:",
                                                                    new DialogueOption("Got any tips for me?", pp -> {
                                                                        if (!pp.getSlayer().getTask().isPresent()) {
                                                                            pp.getPA().closeAllWindows();
                                                                            return;
                                                                        }

                                                                        String taskName = pp.getSlayer().getTask().get().getPrimaryName();

                                                                        switch (taskName) {
                                                                            case "banshee":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Bring earmuffs for banshees.",
                                                                                        "The Slayer Tower is the usual quick spot."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "bat":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Regular bats are the fastest way through that one.",
                                                                                        "North of the Digsite is usually easy."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "bear cub":
                                                                            case "bear":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Stick to normal bears if you want it done quickly.",
                                                                                        "No need to overcomplicate it with the stronger alternatives."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "catablepon":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Catablepon are in the Stronghold of Security.",
                                                                                        "They're usually best done there and nowhere fancy."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "cave bug":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Cave bugs are simple enough, just head into the cave system.",
                                                                                        "A light source is never a bad idea for swamp-cave style tasks."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "cave crawler":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "The Fremennik Slayer Dungeon is the usual place.",
                                                                                        "They go down quickly."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "cave slime":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Cave slime are usually best done in the lower cave areas.",
                                                                                        "A light source helps if you're using cave routes."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "cockatrice":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Bring the proper protection if your server still requires it.",
                                                                                        "Fremennik Slayer Dungeon is the usual stop."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "crab":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Rock, sand, or ammonite crabs are the fastest choices.",
                                                                                        "Pick whichever is easiest for you to reach."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "crawling hand":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Slayer Tower is the obvious place.",
                                                                                        "They're one of the quicker assignments."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "jackal":
                                                                            case "guard dog":
                                                                            case "wild dog":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Brimhaven Dungeon dogs are common, but remember a hatchet for vines.",
                                                                                        "Otherwise the desert dogs work too."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "flesh crawler":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Try the Stronghold of Security.",
                                                                                        "Flesh crawlers are aggressive, so the task goes by quickly."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "ghost":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Pick the weakest ghosts you can find if you want speed.",
                                                                                        "Kourend catacombs or nearby undead areas are common."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "ghoul":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "The ghouls around Morytania are usually the easy answer.",
                                                                                        "Nothing too special needed there."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "hill giant":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Hill giants in Edgeville Dungeon are usually the simplest.",
                                                                                        "Only fight Obor if you actually want to."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "hobgoblin":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Normal hobgoblins are fine for this task.",
                                                                                        "Use a simple multi-combat spot if you're speeding through it."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "ice warrior":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Ice warriors are a little tougher than most of my tasks.",
                                                                                        "Use protection if needed and don't be afraid to safe-spot."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "kalphite":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Kalphite workers are the fast option.",
                                                                                        "No need to chase the stronger ones unless you want to."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "killerwatt":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Don't forget insulated boots for killerwatts.",
                                                                                        "People always forget the boots."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "small lizard":
                                                                            case "desert lizard":
                                                                            case "lizard":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Bring an ice cooler for lizards.",
                                                                                        "Small or desert lizards are usually the easiest route."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "mogre":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Mogres are at Mudskipper Point.",
                                                                                        "Make sure you've got the right requirements and bait sorted first."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "pyrefiend":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Pyrefiends are usually easiest in a Slayer dungeon.",
                                                                                        "They're a straightforward melee task."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "rockslug":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Bring a bag of salt or whatever your server uses to finish them off.",
                                                                                        "Otherwise you'll waste kills."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "scorpion":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "The quicker scorpion spots are usually the low-level mines.",
                                                                                        "No need to mess with Scorpia unless that's your plan."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "shade":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Go for the weaker shades if you just want the task done.",
                                                                                        "Mort'ton is the usual place."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "skeleton":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Pick ordinary skeletons for speed.",
                                                                                        "Catacombs or Edgeville Dungeon are common choices."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "feral vampyre":
                                                                            case "vampyre juvinate":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Feral vampyres are usually the easiest option.",
                                                                                        "The stronger vampyres are better left alone unless you want them."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "wall beast":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Bring a spiny helmet for wall beasts.",
                                                                                        "Without it, that task is miserable."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "white wolf":
                                                                            case "wolf":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "White wolves are the usual fast option.",
                                                                                        "Nothing fancy needed there."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "zombie":
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Use ordinary zombies for speed.",
                                                                                        "No reason to turn it into a boss task unless you want to."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            default:
                                                                                pp.start(new DialogueBuilder(pp).npc(13620,
                                                                                        "Take the easiest version of the task you can reach quickly.",
                                                                                        "That'll usually be the best way to get through it."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                        }
                                                                    }),
                                                                    new DialogueOption("Okay, great!", pp -> {
                                                                        pp.start(
                                                                                new DialogueBuilder(pp)
                                                                                        .player("Okay, great!")
                                                                                        .npc(13620,
                                                                                                "Good luck! Don't forget to come back when you need a new assignment."
                                                                                        )
                                                                        );
                                                                    })
                                                            )
                                            );
                                        }
                                    }),
                                    new DialogueOption("Have you any rewards for me, or anything to trade?", p -> {
                                        p.start(
                                                new DialogueBuilder(p)
                                                        .player("Have you any rewards for me, or anything to trade?")
                                                        .npc(13620,
                                                                "I have quite a few rewards you can earn,",
                                                                "and a wide variety of Slayer equipment for sale."
                                                        )
                                                        .option("Select an option:",
                                                                new DialogueOption("Look at rewards.", pp -> {
                                                                    NewInterface.Open(pp);
                                                                }),
                                                                new DialogueOption("Look at shop.", pp -> {
                                                                    openSlayerShopOptions(pp);
                                                                }),
                                                                new DialogueOption("Cancel.", pp -> {
                                                                    pp.getPA().closeAllWindows();
                                                                })
                                                        )
                                        );
                                    })
                            )
            );
        });

        NPCAction.register(13620, 2, (player, npc) -> {
            if (player.getSlayer().getTask().isPresent() && player.getSlayer().getTaskAmount() > 0) {
                player.sendMessage("You already have a Slayer task.");
                return;
            }
            player.getSlayer().createNewTask(13620, false);
        });

        NPCAction.register(13620, 3, (player, npc) -> {
            openSlayerShopOptions(player);
        });

        NPCAction.register(13620, 4, (player, npc) -> {
            NewInterface.Open(player);
        });
// Assumes createNewTask(...) no longer sends the generic non-Konar/non-boss
// "You have been assigned ..." dialogue for normal masters.

        NPCAction.register(403, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(403, "'Ello, and what are you after then?")
                            .option("Select an option:",
                                    new DialogueOption("I need another assignment.", p -> {
                                        p.start(new DialogueBuilder(p).player("I need another assignment."));

                                        Optional<Task> taskOpt = p.getSlayer().getTask();

                                        if (taskOpt.isPresent() && p.getSlayer().getTaskAmount() > 0) {
                                            Task currentTask = taskOpt.get();
                                            int amountLeft = p.getSlayer().getTaskAmount();

                                            if (currentTask.getLevel() > p.playerLevel[Skill.SLAYER.getId()]) {
                                                p.start(
                                                        new DialogueBuilder(p)
                                                                .npc(403,
                                                                        "You're still hunting " + currentTask.getFormattedName() + ", with " + amountLeft + " to go.",
                                                                        "I don't think that's a suitable task for you.",
                                                                        "Shall I cancel it? This will not wipe your task streaks."
                                                                )
                                                                .option("Select an option:",
                                                                        new DialogueOption("Yes, please cancel it.", pp -> {
                                                                            pp.getSlayer().removeCurrentTask();
                                                                            pp.start(
                                                                                    new DialogueBuilder(pp)
                                                                                            .player("Yes, please cancel it.")
                                                                                            .npc(403,
                                                                                                    "Alright, consider the task cancelled.",
                                                                                                    "You can now get a new assignment when you want one."
                                                                                            )
                                                                            );
                                                                        }),
                                                                        new DialogueOption("No, thanks, I want to try doing it.", pp -> {
                                                                            pp.start(
                                                                                    new DialogueBuilder(pp)
                                                                                            .player("No, thanks, I want to try doing it.")
                                                                                            .npc(403, "Good luck with that.")
                                                                            );
                                                                        })
                                                                )
                                                );
                                                return;
                                            }

                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(403,
                                                                    "You're still hunting " + currentTask.getFormattedName() + "; you have " + amountLeft + " to go.",
                                                                    "Come back when you've finished your task."
                                                            )
                                            );
                                            return;
                                        }

                                        p.combatLevel = p.calculateCombatLevel();
                                        if (p.combatLevel < 40) {
                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(403,
                                                                    "You need a combat level of 40 to receive tasks from me."
                                                            )
                                            );
                                            return;
                                        }

                                        p.getSlayer().createNewTask(403, false);

                                        if (p.getSlayer().getTask().isPresent() && p.getSlayer().getTaskAmount() > 0) {
                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(403,
                                                                    "Excellent, you're doing great.",
                                                                    "Your new task is to kill " + p.getSlayer().getTaskAmount() + " " + p.getSlayer().getTask().get().getFormattedName() + "."
                                                            )
                                                            .option("Select an option:",
                                                                    new DialogueOption("Got any tips for me?", pp -> {
                                                                        if (!pp.getSlayer().getTask().isPresent()) {
                                                                            pp.getPA().closeAllWindows();
                                                                            return;
                                                                        }

                                                                        String taskName = pp.getSlayer().getTask().get().getPrimaryName();

                                                                        switch (taskName) {
                                                                            case "aberrant spectre":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Bring a nose peg for spectres.",
                                                                                        "Slayer Tower or Stronghold Slayer Cave are the usual spots."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "banshee":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Bring earmuffs for banshees.",
                                                                                        "Slayer Tower is the easy answer."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "basilisk":
                                                                            case "cockatrice":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Bring a mirror shield for that one.",
                                                                                        "Fremennik Slayer Dungeon is the usual place."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "blue dragon":
                                                                            case "bronze dragon":
                                                                            case "green dragon":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Use anti-dragon protection for dragon tasks.",
                                                                                        "A shield or antifire setup will make life much easier."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "brine rat":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Don't forget a shovel for brine rats.",
                                                                                        "People always forget the shovel."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "desert lizard":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Bring an ice cooler for lizards.",
                                                                                        "Otherwise the kills won't count properly."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "dust devil":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Bring a facemask for dust devils.",
                                                                                        "Smoke Dungeon is the usual stop."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "fever spider":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "You need slayer gloves for fever spiders.",
                                                                                        "Braindeath Island is where you'll handle that one."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "gargoyle":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Bring a rock hammer for gargoyles.",
                                                                                        "Slayer Tower is the usual place for them."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "harpie bug swarm":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Take a lit bug lantern for harpie bug swarms.",
                                                                                        "Head north of Tai Bwo Wannai."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "killerwatt":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Wear insulated boots for killerwatts.",
                                                                                        "Without them, that task is a nuisance."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "kurask":
                                                                            case "turoth":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Use leaf-bladed weapons, broad ammo, or Magic Dart.",
                                                                                        "Otherwise you won't damage them properly."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "molanisk":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Bring a slayer bell for molanisks.",
                                                                                        "They're down in the Dorgesh-Kaan South Dungeon."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "rockslug":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Bring a bag of salt or your rockslug finisher.",
                                                                                        "Otherwise the kills won't complete."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "spiritual creature":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Bring God items for spiritual creatures.",
                                                                                        "That saves you a lot of trouble in God Wars."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "vampyre":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "A holy symbol is a good idea for vampyres.",
                                                                                        "Feral vampyres are usually the easiest route."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "wall beast":
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Bring a spiny helmet for wall beasts.",
                                                                                        "Without it, you'll regret the trip."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            default:
                                                                                pp.start(new DialogueBuilder(pp).npc(403,
                                                                                        "Take the easiest version of the task you can reach quickly.",
                                                                                        "That is usually the fastest way through one of my assignments."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                        }
                                                                    }),
                                                                    new DialogueOption("Okay, great!", pp -> {
                                                                        pp.start(
                                                                                new DialogueBuilder(pp)
                                                                                        .player("Okay, great!")
                                                                                        .npc(403,
                                                                                                "Good luck! Don't forget to come back when you need a new assignment."
                                                                                        )
                                                                        );
                                                                    })
                                                            )
                                            );
                                        }
                                    }),
                                    new DialogueOption("Have you any rewards for me, or anything to trade?", p -> {
                                        p.start(
                                                new DialogueBuilder(p)
                                                        .player("Have you any rewards for me, or anything to trade?")
                                                        .npc(403,
                                                                "I have quite a few rewards you can earn,",
                                                                "and a wide variety of Slayer equipment for sale."
                                                        )
                                                        .option("Select an option:",
                                                                new DialogueOption("Look at rewards.", pp -> {
                                                                    NewInterface.Open(pp);
                                                                }),
                                                                new DialogueOption("Look at shop.", pp -> {
                                                                    openSlayerShopOptions(pp);
                                                                }),
                                                                new DialogueOption("Cancel.", pp -> {
                                                                    pp.getPA().closeAllWindows();
                                                                })
                                                        )
                                        );
                                    })
                            )
            );
        });

        NPCAction.register(403, 2, (player, npc) -> {
            if (player.getSlayer().getTask().isPresent() && player.getSlayer().getTaskAmount() > 0) {
                player.sendMessage("You already have a Slayer task.");
                return;
            }

            player.combatLevel = player.calculateCombatLevel();
            if (player.combatLevel < 40) {
                player.start(new DialogueBuilder(player).npc(403, "You need a combat level of 40 to receive tasks from me."));
                return;
            }

            player.getSlayer().createNewTask(403, false);
        });

        NPCAction.register(403, 3, (player, npc) -> {
            openSlayerShopOptions(player);
        });

        NPCAction.register(403, 4, (player, npc) -> {
            NewInterface.Open(player);
        });
        NPCAction.register(404, 1, (player, npc) -> {
            if (!canUseChaeldar(player)) {
                return;
            }
            player.combatLevel = player.calculateCombatLevel();
            player.start(
                    new DialogueBuilder(player)
                            .npc(404, "'Ello, and what are you after then?")
                            .option("Select an option:",
                                    new DialogueOption("I need another assignment.", p -> {
                                        p.playerLevel[Skill.HITPOINTS.getId()] = p.playerLevel[Skill.HITPOINTS.getId()]; // no-op keeps lambda style consistent
                                        p.combatLevel = p.calculateCombatLevel();

                                        if (p.combatLevel < 70) {
                                            p.start(new DialogueBuilder(p)
                                                    .player("I need another assignment.")
                                                    .npc(404, "You need a combat level of 70 to get tasks from me."));
                                            return;
                                        }

                                        p.start(new DialogueBuilder(p).player("I need another assignment."));

                                        Optional<Task> taskOpt = p.getSlayer().getTask();

                                        if (taskOpt.isPresent() && p.getSlayer().getTaskAmount() > 0) {
                                            Task currentTask = taskOpt.get();
                                            int amountLeft = p.getSlayer().getTaskAmount();

                                            if (currentTask.getLevel() > p.playerLevel[Skill.SLAYER.getId()]) {
                                                p.start(
                                                        new DialogueBuilder(p)
                                                                .npc(404,
                                                                        "You're still hunting " + currentTask.getFormattedName() + ", with " + amountLeft + " to go.",
                                                                        "I don't think that's a suitable task for you.",
                                                                        "Shall I cancel it? This will not wipe your task streaks."
                                                                )
                                                                .option("Select an option:",
                                                                        new DialogueOption("Yes, please cancel it.", pp -> {
                                                                            pp.getSlayer().removeCurrentTask();
                                                                            pp.start(
                                                                                    new DialogueBuilder(pp)
                                                                                            .player("Yes, please cancel it.")
                                                                                            .npc(404,
                                                                                                    "Alright, consider the task cancelled.",
                                                                                                    "You can now get a new assignment when you want one."
                                                                                            )
                                                                            );
                                                                        }),
                                                                        new DialogueOption("No, thanks, I want to try doing it.", pp -> {
                                                                            pp.start(
                                                                                    new DialogueBuilder(pp)
                                                                                            .player("No, thanks, I want to try doing it.")
                                                                                            .npc(404, "Good luck with that.")
                                                                            );
                                                                        })
                                                                )
                                                );
                                                return;
                                            }

                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(404,
                                                                    "You're still hunting " + currentTask.getFormattedName() + "; you have " + amountLeft + " to go.",
                                                                    "Come back when you've finished your task."
                                                            )
                                            );
                                            return;
                                        }

                                        p.getSlayer().createNewTask(404, false);

                                        if (p.getSlayer().getTask().isPresent() && p.getSlayer().getTaskAmount() > 0) {
                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(404,
                                                                    "Excellent, you're doing great.",
                                                                    "Your new task is to kill " + p.getSlayer().getTaskAmount() + " " + p.getSlayer().getTask().get().getFormattedName() + "."
                                                            )
                                                            .option("Select an option:",
                                                                    new DialogueOption("Got any tips for me?", pp -> {
                                                                        if (!pp.getSlayer().getTask().isPresent()) {
                                                                            pp.getPA().closeAllWindows();
                                                                            return;
                                                                        }

                                                                        String taskName = pp.getSlayer().getTask().get().getPrimaryName();

                                                                        switch (taskName) {
                                                                            case "aberrant spectre":
                                                                            case "deviant spectre":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring a nose peg for spectres.",
                                                                                        "The Slayer Tower and Stronghold Slayer Cave are the usual places."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "banshee":
                                                                            case "twisted banshee":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring earmuffs for banshees.",
                                                                                        "Twisted banshees are the stronger Kourend variant."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "basilisk":
                                                                            case "basilisk knight":
                                                                            case "cockatrice":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring a mirror shield for that task.",
                                                                                        "Without the protection, you'll have a bad time."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "cave crawler":
                                                                            case "cave slime":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring antipoison if you have it.",
                                                                                        "Those cave tasks are simple, just don't ignore the poison."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "cave horror":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "You'll need a witchwood icon for cave horrors.",
                                                                                        "Mos Le'Harmless is where you'll find them."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "cave kraken":
                                                                            case "kraken":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Kraken tasks are done in Kraken Cove.",
                                                                                        "Stick to the small cave krakens unless you're planning the boss."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "brine rat":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Brine rats are in the Brine Rat Cavern.",
                                                                                        "A spade and a little preparation can save you time getting there."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "bronze dragon":
                                                                            case "iron dragon":
                                                                            case "steel dragon":
                                                                            case "baby blue dragon":
                                                                            case "blue dragon":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring anti-dragon protection for dragons.",
                                                                                        "That is the difference between easy and annoying."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "dagannoth":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Normal dagannoth are the fast option.",
                                                                                        "Only fight the kings if you actually want the bossing."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "dust devil":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring a face mask for dust devils.",
                                                                                        "They're excellent in the Smoke Dungeon or Catacombs."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "fever spider":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring slayer gloves for fever spiders.",
                                                                                        "Do not show up without them."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "fossil island wyvern":
                                                                            case "spitting wyvern":
                                                                            case "taloned wyvern":
                                                                            case "long-tailed wyvern":
                                                                            case "ancient wyvern":
                                                                            case "skeletal wyvern":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring the right shield for wyverns.",
                                                                                        "Their special breath will shred you otherwise."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "gargoyle":
                                                                            case "dusk":
                                                                            case "dawn":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring a rock hammer for gargoyles.",
                                                                                        "The Grotesque Guardians also count if you want the boss route."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "harpie bug swarm":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring a lit bug lantern for harpie bug swarms.",
                                                                                        "That's the only thing most people forget."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "jelly":
                                                                            case "warped jelly":
                                                                            case "bloodveld":
                                                                            case "mutated bloodveld":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Those are usually easiest in a Slayer dungeon or the Catacombs.",
                                                                                        "Bring prayer if you want it smoother."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "kurask":
                                                                            case "turoth":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring a leaf-bladed weapon, broad ammo, or Magic Dart.",
                                                                                        "Those creatures ignore most normal weapons."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "lizardman":
                                                                            case "lizardman brute":
                                                                            case "lizardman shaman":
                                                                            case "small lizard":
                                                                            case "desert lizard":
                                                                            case "sulphur lizard":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring an ice cooler for lizards.",
                                                                                        "For lizardmen, kill the easiest ones unless you specifically want shamans."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "molanisk":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring a slayer bell for molanisks.",
                                                                                        "Otherwise you'll be wondering where they all are."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "mogre":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring fishing explosives for mogres.",
                                                                                        "Mudskipper Point is where you'll be headed."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "mutated zygomite":
                                                                            case "ancient zygomite":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring fungicide spray for zygomites.",
                                                                                        "Zanaris keeps that task nice and close."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "shadow warrior":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Shadow warriors are in the Legends' Guild basement.",
                                                                                        "Nice simple task if you can access it."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "spiritual ranger":
                                                                            case "spiritual warrior":
                                                                            case "spiritual mage":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Wear god items in the God Wars Dungeon.",
                                                                                        "That makes spiritual creature tasks much less annoying."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "tzhaar-ket":
                                                                            case "tzhaar-hur":
                                                                            case "tzhaar-xil":
                                                                            case "tzhaar-mej":
                                                                            case "tzhaar":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "TzHaar tasks are in Mor Ul Rek.",
                                                                                        "Take the easy kills unless you're deliberately doing Jad or Zuk."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "wall beast":
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Bring a spiny helmet for wall beasts.",
                                                                                        "That one catches people out all the time."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            default:
                                                                                pp.start(new DialogueBuilder(pp).npc(404,
                                                                                        "Take the easiest version of the task you can reach quickly.",
                                                                                        "Bring any required Slayer gear and you'll be fine."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                        }
                                                                    }),
                                                                    new DialogueOption("Okay, great!", pp -> {
                                                                        pp.start(
                                                                                new DialogueBuilder(pp)
                                                                                        .player("Okay, great!")
                                                                                        .npc(404,
                                                                                                "Good luck! Don't forget to come back when you need a new assignment."
                                                                                        )
                                                                        );
                                                                    })
                                                            )
                                            );
                                        }
                                    }),
                                    new DialogueOption("Have you any rewards for me, or anything to trade?", p -> {
                                        p.start(
                                                new DialogueBuilder(p)
                                                        .player("Have you any rewards for me, or anything to trade?")
                                                        .npc(404,
                                                                "I have quite a few rewards you can earn,",
                                                                "and a wide variety of Slayer equipment for sale."
                                                        )
                                                        .option("Select an option:",
                                                                new DialogueOption("Look at rewards.", pp -> {
                                                                    NewInterface.Open(pp);
                                                                }),
                                                                new DialogueOption("Look at shop.", pp -> {
                                                                    openSlayerShopOptions(pp);
                                                                }),
                                                                new DialogueOption("Cancel.", pp -> {
                                                                    pp.getPA().closeAllWindows();
                                                                })
                                                        )
                                        );
                                    })
                            )
            );
        });

        NPCAction.register(404, 2, (player, npc) -> {
            if (!canUseChaeldar(player)) {
                return;
            }
            player.combatLevel = player.calculateCombatLevel();
            if (player.combatLevel < 70) {
                player.start(new DialogueBuilder(player)
                        .npc(404, "You need a combat level of 70 to get tasks from me."));
                return;
            }
            if (player.getSlayer().getTask().isPresent() && player.getSlayer().getTaskAmount() > 0) {
                player.sendMessage("You already have a Slayer task.");
                return;
            }
            player.getSlayer().createNewTask(404, false);
        });

        NPCAction.register(404, 3, (player, npc) -> {
            if (canUseChaeldar(player)) {
                openSlayerShopOptions(player);
            }
        });

        NPCAction.register(404, 4, (player, npc) -> {
            if (canUseChaeldar(player)) {
                NewInterface.Open(player);
            }
        });

        NPCAction.register(6797, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(6797, "'Ello, and what are you after then?")
                            .option("Select an option:",
                                    new DialogueOption("I need another assignment.", p -> {
                                        p.start(new DialogueBuilder(p).player("I need another assignment."));

                                        Optional<Task> taskOpt = p.getSlayer().getTask();

                                        if (taskOpt.isPresent() && p.getSlayer().getTaskAmount() > 0) {
                                            Task currentTask = taskOpt.get();
                                            int amountLeft = p.getSlayer().getTaskAmount();

                                            if (currentTask.getLevel() > p.playerLevel[Skill.SLAYER.getId()]) {
                                                p.start(
                                                        new DialogueBuilder(p)
                                                                .npc(6797,
                                                                        "You're still hunting " + currentTask.getFormattedName() + ", with " + amountLeft + " to go.",
                                                                        "I don't think that's a suitable task for you.",
                                                                        "Shall I cancel it? This will not wipe your task streaks."
                                                                )
                                                                .option("Select an option:",
                                                                        new DialogueOption("Yes, please cancel it.", pp -> {
                                                                            pp.getSlayer().removeCurrentTask();
                                                                            pp.start(
                                                                                    new DialogueBuilder(pp)
                                                                                            .player("Yes, please cancel it.")
                                                                                            .npc(6797,
                                                                                                    "Alright, consider the task cancelled.",
                                                                                                    "You can now get a new assignment when you want one."
                                                                                            )
                                                                            );
                                                                        }),
                                                                        new DialogueOption("No, thanks, I want to try doing it.", pp -> {
                                                                            pp.start(
                                                                                    new DialogueBuilder(pp)
                                                                                            .player("No, thanks, I want to try doing it.")
                                                                                            .npc(6797, "Good luck with that.")
                                                                            );
                                                                        })
                                                                )
                                                );
                                                return;
                                            }

                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(6797,
                                                                    "You're still hunting " + currentTask.getFormattedName() + "; you have " + amountLeft + " to go.",
                                                                    "Come back when you've finished your task."
                                                            )
                                            );
                                            return;
                                        }

                                        p.getSlayer().createNewTask(6797, false);

                                        if (p.getSlayer().getTask().isPresent() && p.getSlayer().getTaskAmount() > 0) {
                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(6797,
                                                                    "Excellent, you're doing great.",
                                                                    "Your new task is to kill " + p.getSlayer().getTaskAmount() + " " + p.getSlayer().getTask().get().getFormattedName() + "."
                                                            )
                                                            .option("Select an option:",
                                                                    new DialogueOption("Got any tips for me?", pp -> {
                                                                        if (!pp.getSlayer().getTask().isPresent()) {
                                                                            pp.getPA().closeAllWindows();
                                                                            return;
                                                                        }

                                                                        String taskName = pp.getSlayer().getTask().get().getPrimaryName();

                                                                        switch (taskName) {
                                                                            case "aberrant spectre":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Aberrant spectres are easiest in the Slayer Tower or Catacombs.",
                                                                                        "Bring a nose peg if your server still uses it."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "abyssal demon":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Abyssal demons are great in Catacombs or the Slayer Tower.",
                                                                                        "They're one of the better tasks for both XP and profit."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "ankou":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Ankou are usually easiest in the Catacombs or Stronghold.",
                                                                                        "Take the weakest spot if you just want the task done fast."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "araxyte":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Stick to normal araxytes unless you specifically want Araxxor.",
                                                                                        "The boss is optional, not mandatory."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "aviansie":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Aviansies are usually handled in the God Wars Dungeon.",
                                                                                        "If you want a boss option, Kree'arra is on the table too."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "aquanite":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Aquanites are usually a straightforward cave task.",
                                                                                        "Keep it simple and use the nearest safe route."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "basilisk":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Normal basilisks are easy enough, and basilisk knights are the tougher option.",
                                                                                        "Take whichever one suits your gear."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "black demon":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Catacombs are the easy answer for black demons.",
                                                                                        "If you want something better, demonic gorillas are also valid."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "black dragon":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Baby black dragons are the quickest way through the task.",
                                                                                        "Use King Black Dragon only if you actually want the boss."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "bloodveld":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Mutated bloodvelds are the stronger option, regular ones are simpler.",
                                                                                        "Catacombs and Slayer Tower are both solid."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "blue dragon":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Baby blue dragons are the easiest option for speed.",
                                                                                        "Vorkath also counts if you want to make the task interesting."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "brine rat":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Brine rats are only really worth doing in their cavern.",
                                                                                        "Once you're there, the task is easy."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "cave horror":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Bring a witchwood icon for cave horrors.",
                                                                                        "Otherwise you'll have a bad time."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "cave kraken":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Regular cave kraken are easy, but Kraken is a valid boss option.",
                                                                                        "Pick whichever one matches your mood."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "dagannoth":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Cannoning regular dagannoth is usually the quickest route.",
                                                                                        "The Dagannoth Kings are there if you want boss loot instead."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "dark beast":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Dark beasts are rare but easy enough once unlocked.",
                                                                                        "Bring good melee or ranged gear and the task flies by."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "drake":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Drakes are in Karuulm Slayer Dungeon.",
                                                                                        "Protection and patience go a long way there."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "dust devil":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Bursting dust devils is one of the classic good tasks.",
                                                                                        "Smoke Dungeon or Catacombs both work."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "elf":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Elves are easiest in Prifddinas or nearby elf areas.",
                                                                                        "Pick the weakest ones if you only care about finishing quickly."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "fire giant":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Fire giants are a simple cannonable task in many places.",
                                                                                        "Use Catacombs or Waterfall Dungeon for convenience."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "fossil island wyvern":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Wyverns on Fossil Island can hit hard, so gear properly.",
                                                                                        "Take the weakest version if you're just pushing for completion."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "gargoyle":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Regular gargoyles are steady profit.",
                                                                                        "Grotesque Guardians are the boss option if you want them."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "greater demon":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Catacombs are a very easy greater demon task.",
                                                                                        "K'ril or Skotizo are optional if you want bossing."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "hellhound":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Hellhounds are straightforward almost anywhere.",
                                                                                        "Cerberus is the premium option if you've got the Slayer level."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "kurask":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Bring leaf-bladed gear for kurasks if your server requires it.",
                                                                                        "They're usually a nice profit task."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "lizardman":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Regular lizardmen are easy, shamans are the valuable option.",
                                                                                        "Choose based on whether you want speed or loot."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "metal dragon":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Bronze and iron dragons are the easier options.",
                                                                                        "Rune dragons are there if you want to make it much slower."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "nechryael":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Bursting nechryael is one of the better Slayer tasks around.",
                                                                                        "Catacombs are usually the go-to spot."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "skeletal wyvern":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Skeletal wyverns are a slower but decent-profit task.",
                                                                                        "Bring the right antifire setup."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "smoke devil":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Bursting smoke devils is excellent XP.",
                                                                                        "Thermonuclear Smoke Devil is the boss option."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "spiritual creature":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Spiritual creatures are a God Wars Dungeon task.",
                                                                                        "Use the lowest variant you can if you want speed."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "suqah":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Suqah are simple but can drain supplies if you're careless.",
                                                                                        "A cannon helps if your server allows it."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "troll":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Ice trolls or regular mountain trolls are the easy route.",
                                                                                        "Take the simple option unless you want variety."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "turoth":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Bring the correct leaf-bladed weapon for turoth if needed.",
                                                                                        "Once you're geared, the task is easy."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "tzhaar":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Ordinary TzHaar are the easy route.",
                                                                                        "Jad or Zuk only count if you actually want that challenge."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "vampyre":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Feral vampyres are the easy option.",
                                                                                        "The stronger vampyres are only worth it if you want them."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "warped creature":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Warped terrorbirds and warped tortoises are both valid.",
                                                                                        "Take the weaker one if you just want a fast finish."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "wyrm":
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Wyrms are straightforward in Karuulm.",
                                                                                        "Don't bother with the tougher variants unless you want to."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            default:
                                                                                pp.start(new DialogueBuilder(pp).npc(6797,
                                                                                        "Take the easiest valid version of the task you can reach quickly.",
                                                                                        "That is usually the best way to get through it."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                        }
                                                                    }),
                                                                    new DialogueOption("Okay, great!", pp -> {
                                                                        pp.start(
                                                                                new DialogueBuilder(pp)
                                                                                        .player("Okay, great!")
                                                                                        .npc(6797,
                                                                                                "Good luck! Don't forget to come back when you need a new assignment."
                                                                                        )
                                                                        );
                                                                    })
                                                            )
                                            );
                                        }
                                    }),
                                    new DialogueOption("Have you any rewards for me, or anything to trade?", p -> {
                                        p.start(
                                                new DialogueBuilder(p)
                                                        .player("Have you any rewards for me, or anything to trade?")
                                                        .npc(6797,
                                                                "I have quite a few rewards you can earn,",
                                                                "and a wide variety of Slayer equipment for sale."
                                                        )
                                                        .option("Select an option:",
                                                                new DialogueOption("Look at rewards.", pp -> {
                                                                    NewInterface.Open(pp);
                                                                }),
                                                                new DialogueOption("Look at shop.", pp -> {
                                                                    openSlayerShopOptions(pp);
                                                                }),
                                                                new DialogueOption("Cancel.", pp -> {
                                                                    pp.getPA().closeAllWindows();
                                                                })
                                                        )
                                        );
                                    })
                            )
            );
        });

        NPCAction.register(6797, 2, (player, npc) -> {
            player.combatLevel = player.calculateCombatLevel();
            if (player.getSlayer().getTask().isPresent() && player.getSlayer().getTaskAmount() > 0) {
                player.sendMessage("You already have a Slayer task.");
                return;
            }
            player.getSlayer().createNewTask(6797, false);
        });

        NPCAction.register(6797, 3, (player, npc) -> {
            openSlayerShopOptions(player);
        });

        NPCAction.register(6797, 4, (player, npc) -> {
            NewInterface.Open(player);
        });
        NPCAction.register(13622, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(13622, "'Ello, and what are you after then?")
                            .option("Select an option:",
                                    new DialogueOption("I need another assignment.", p -> {
                                        p.start(new DialogueBuilder(p).player("I need another assignment."));

                                        p.combatLevel = p.calculateCombatLevel();
                                        if (p.combatLevel < 100) {
                                            p.start(new DialogueBuilder(p).npc(13622,
                                                    "You need a combat level of 100 to receive tasks from me."
                                            ));
                                            return;
                                        }
                                        if (p.playerLevel[Skill.SLAYER.getId()] < 50) {
                                            p.start(new DialogueBuilder(p).npc(13622,
                                                    "You need a Slayer level of 50 to receive tasks from me."
                                            ));
                                            return;
                                        }

                                        Optional<Task> taskOpt = p.getSlayer().getTask();

                                        if (taskOpt.isPresent() && p.getSlayer().getTaskAmount() > 0) {
                                            Task currentTask = taskOpt.get();
                                            int amountLeft = p.getSlayer().getTaskAmount();

                                            if (currentTask.getLevel() > p.playerLevel[Skill.SLAYER.getId()]) {
                                                p.start(
                                                        new DialogueBuilder(p)
                                                                .npc(13622,
                                                                        "You're still hunting " + currentTask.getFormattedName() + ", with " + amountLeft + " to go.",
                                                                        "I don't think that's a suitable task for you.",
                                                                        "Shall I cancel it? This will not wipe your task streaks."
                                                                )
                                                                .option("Select an option:",
                                                                        new DialogueOption("Yes, please cancel it.", pp -> {
                                                                            pp.getSlayer().removeCurrentTask();
                                                                            pp.start(
                                                                                    new DialogueBuilder(pp)
                                                                                            .player("Yes, please cancel it.")
                                                                                            .npc(13622,
                                                                                                    "Alright, consider the task cancelled.",
                                                                                                    "You can now get a new assignment when you want one."
                                                                                            )
                                                                            );
                                                                        }),
                                                                        new DialogueOption("No, thanks, I want to try doing it.", pp -> {
                                                                            pp.start(
                                                                                    new DialogueBuilder(pp)
                                                                                            .player("No, thanks, I want to try doing it.")
                                                                                            .npc(13622, "Good luck with that.")
                                                                            );
                                                                        })
                                                                )
                                                );
                                                return;
                                            }

                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(13622,
                                                                    "You're still hunting " + currentTask.getFormattedName() + "; you have " + amountLeft + " to go.",
                                                                    "Come back when you've finished your task."
                                                            )
                                            );
                                            return;
                                        }

                                        p.getSlayer().createNewTask(13622, false);

                                        if (p.getSlayer().getTask().isPresent() && p.getSlayer().getTaskAmount() > 0) {
                                            p.start(
                                                    new DialogueBuilder(p)
                                                            .npc(13622,
                                                                    "Excellent, you're doing great.",
                                                                    "Your new task is to kill " + p.getSlayer().getTaskAmount() + " " + p.getSlayer().getTask().get().getFormattedName() + "."
                                                            )
                                                            .option("Select an option:",
                                                                    new DialogueOption("Got any tips for me?", pp -> {
                                                                        if (!pp.getSlayer().getTask().isPresent()) {
                                                                            pp.getPA().closeAllWindows();
                                                                            return;
                                                                        }

                                                                        String taskName = pp.getSlayer().getTask().get().getPrimaryName();

                                                                        switch (taskName) {
                                                                            case "aberrant spectre":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Aberrant spectres are easiest in the Slayer Tower or Catacombs.",
                                                                                        "Bring a nose peg if your server still uses it."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "abyssal demon":
                                                                            case "abyssal sire":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Abyssal demons are great in Catacombs or the Slayer Tower.",
                                                                                        "Abyssal Sire is the boss option if you want it."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "ankou":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Ankou are usually easiest in the Catacombs or Stronghold.",
                                                                                        "Take the weakest spot if you just want the task done fast."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "aquanite":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Aquanites are a straightforward cave task.",
                                                                                        "Use the nearest easy route and keep it simple."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "araxyte":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Stick to normal araxytes unless you specifically want Araxxor.",
                                                                                        "The boss is optional, not mandatory."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "aviansie":
                                                                            case "kree'arra":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Aviansies are usually done in the God Wars Dungeon.",
                                                                                        "Kree'arra is the boss option if you feel like it."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "basilisk":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Normal basilisks are easy enough, and basilisk knights are the tougher option.",
                                                                                        "Pick based on whether you want speed or profit."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "black demon":
                                                                            case "demonic gorilla":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Black demons are a common Catacombs or Chasm task.",
                                                                                        "Demonic gorillas are the valuable alternative if you want them."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "black dragon":
                                                                            case "king black dragon":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Black dragons are usually done with baby or normal variants for speed.",
                                                                                        "King Black Dragon is there if you want the boss route."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "bloodveld":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Bloodvelds are strong XP, especially if you use a cannon where allowed.",
                                                                                        "Mutated bloodvelds are the harder alternative."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "blue dragon":
                                                                            case "vorkath":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Blue dragons are simple enough in Taverley or the Catacombs.",
                                                                                        "Vorkath is the premium option if you want a boss."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "cave horror":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Bring a witchwood icon for cave horrors if your server still uses it.",
                                                                                        "Mos Le'Harmless is the usual spot."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "cave kraken":
                                                                            case "kraken":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Cave kraken are simple and profitable.",
                                                                                        "Kraken is the boss version if you want to do that instead."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "dagannoth":
                                                                            case "dagannoth kings":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Regular dagannoth are fast and easy in the Catacombs or Lighthouse.",
                                                                                        "The Dagannoth Kings are the boss option."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "dark beast":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Dark beasts are a short but high-level task.",
                                                                                        "Mourner Tunnels or the Catacombs are the usual places."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "drake":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Drakes are in Karuulm Slayer Dungeon.",
                                                                                        "Protection and patience go a long way there."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "dust devil":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Bursting dust devils is one of the classic good tasks.",
                                                                                        "Smoke Dungeon or Catacombs both work."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "elf":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Elves are easiest in Prifddinas or nearby elf areas.",
                                                                                        "Pick the weakest ones if you only care about finishing quickly."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "fire giant":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Fire giants are a simple cannonable task in many places.",
                                                                                        "Use Catacombs or Waterfall Dungeon for convenience."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "fossil island wyvern":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Wyverns on Fossil Island can hit hard, so gear properly.",
                                                                                        "Take the weakest version if you're just pushing for completion."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "gargoyle":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Regular gargoyles are steady profit.",
                                                                                        "Grotesque Guardians are the boss option if you want them."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "greater demon":
                                                                            case "k'ril tsutsaroth":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Catacombs are a very easy greater demon task.",
                                                                                        "K'ril or Skotizo are optional if you want bossing."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "gryphon":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Gryphons are rare but worthwhile once you can access them.",
                                                                                        "Shellbane gryphons are the stronger alternative."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "hellhound":
                                                                            case "cerberus":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Hellhounds are straightforward almost anywhere.",
                                                                                        "Cerberus is the premium option if you've got the Slayer level."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "kalphite":
                                                                            case "kalphite queen":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Kalphite workers are the quickest way through the assignment.",
                                                                                        "Kalphite Queen is there if you want the boss route."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "kurask":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Bring leaf-bladed gear for kurasks if your server requires it.",
                                                                                        "They're usually a nice profit task."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "lizardman":
                                                                            case "lizardman shaman":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Regular lizardmen are easy, shamans are the valuable option.",
                                                                                        "Choose based on whether you want speed or loot."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "metal dragon":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Bronze and iron dragons are the easier options.",
                                                                                        "Rune dragons are there if you want to make it much slower."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "mutated zygomite":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Bring fungicide spray for zygomites if your server still uses it.",
                                                                                        "Ancient zygomites are the harder alternative."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "nechryael":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Bursting nechryael is one of the better Slayer tasks around.",
                                                                                        "Catacombs are usually the go-to spot."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "red dragon":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Baby or brutal reds are often the cleanest way through the task.",
                                                                                        "Pick based on whether you want speed or value."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "skeletal wyvern":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Skeletal wyverns are slower but decent profit.",
                                                                                        "Bring the right antifire setup."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "smoke devil":
                                                                            case "thermonuclear smoke devil":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Bursting smoke devils is excellent XP.",
                                                                                        "Thermonuclear Smoke Devil is the boss option."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "spiritual creature":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Spiritual creatures are a God Wars Dungeon task.",
                                                                                        "Use the lowest variant you can if you want speed."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "suqah":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Suqah are a classic cannon task on Lunar Isle.",
                                                                                        "They're much faster with a cannon if your server allows it."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "troll":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Trolls are usually an easy cannon task.",
                                                                                        "Mountain or ice trolls are fine if you want speed."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "tzhaar":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "TzHaar are easy enough in Mor Ul Rek.",
                                                                                        "If you want a challenge, Jad or Zuk may count too on some servers."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "vampyre":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Feral vampyres are the easiest route.",
                                                                                        "The stronger Morytania vampyres are there if you want them."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "warped creature":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Warped terrorbirds and warped tortoises are usually easy enough.",
                                                                                        "Take whichever one your route supports best."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "waterfiend":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Waterfiends are usually done in the Ancient Cavern.",
                                                                                        "Bring solid food and prayer if you want it to feel smoother."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            case "wyrm":
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Wyrms are a staple Karuulm task.",
                                                                                        "If you have the level and nerve, lava strykewyrms are the dangerous option."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                            default:
                                                                                pp.start(new DialogueBuilder(pp).npc(13622,
                                                                                        "Take the easiest version of the task you can reach quickly.",
                                                                                        "That'll usually be the best way to get through it."
                                                                                ).player("Great, thanks!"));
                                                                                break;
                                                                        }
                                                                    }),
                                                                    new DialogueOption("Okay, great!", pp -> {
                                                                        pp.start(
                                                                                new DialogueBuilder(pp)
                                                                                        .player("Okay, great!")
                                                                                        .npc(13622,
                                                                                                "Good luck! Don't forget to come back when you need a new assignment."
                                                                                        )
                                                                        );
                                                                    })
                                                            )
                                            );
                                        }
                                    }),
                                    new DialogueOption("Have you any rewards for me, or anything to trade?", p -> {
                                        p.start(
                                                new DialogueBuilder(p)
                                                        .player("Have you any rewards for me, or anything to trade?")
                                                        .npc(13622,
                                                                "I have quite a few rewards you can earn,",
                                                                "and a wide variety of Slayer equipment for sale."
                                                        )
                                                        .option("Select an option:",
                                                                new DialogueOption("Look at rewards.", pp -> {
                                                                    NewInterface.Open(pp);
                                                                }),
                                                                new DialogueOption("Look at shop.", pp -> {
                                                                    openSlayerShopOptions(pp);
                                                                }),
                                                                new DialogueOption("Cancel.", pp -> {
                                                                    pp.getPA().closeAllWindows();
                                                                })
                                                        )
                                        );
                                    })
                            )
            );
        });

        NPCAction.register(13622, 2, (player, npc) -> {
            player.combatLevel = player.calculateCombatLevel();
            if (player.combatLevel < 100) {
                player.sendMessage("You need a combat level of 100 to receive tasks from Duradel.");
                return;
            }
            if (player.playerLevel[Skill.SLAYER.getId()] < 50) {
                player.sendMessage("You need a Slayer level of 50 to receive tasks from Duradel.");
                return;
            }
            if (player.getSlayer().getTask().isPresent() && player.getSlayer().getTaskAmount() > 0) {
                player.sendMessage("You already have a Slayer task.");
                return;
            }
            player.getSlayer().createNewTask(13622, false);
        });

        NPCAction.register(13622, 3, (player, npc) -> {
            openSlayerShopOptions(player);
        });

        NPCAction.register(13622, 4, (player, npc) -> {
            NewInterface.Open(player);
        });




        NPCAction.register(3193, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(3193, "How may I help you?")
                            .option("Select an option:",
                                    new DialogueOption("Where can I steal?", p -> {
                                        p.start(
                                                new DialogueBuilder(p).npc(3193,
                                                        "Perhaps you can pillage some of the stalls",
                                                        "of the shops around town, or steal from",
                                                        "some of the townsfolk around the game."
                                                )
                                        );
                                    }),
                                    new DialogueOption("Pyramid plunder", p -> {
                                        p.getPA().closeAllWindows();
                                        p.getPA().startTeleport(3288, 2786, 0, "modern", false);
                                    }),
                                    new DialogueOption("Rogues den", p -> {
                                        p.getPA().closeAllWindows();
                                        p.getPA().startTeleport(2912, 5474, 0, "modern", false);
                                    })
                            )
            );
        });
        NPCAction.register(3193, 2, (player, npc) -> {
            player.getShops().openShop(76);
        });
        NPCAction.register(7374, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .setNpcId(npc.getNpcId())
                            .setExpression(DialogueExpression.CALM)
                            .npc("Short guide how to play:",
                                    "In the starting area pick up a knife,",
                                    "tinderbox, axe, herbs, and unfinished pots.")
                            .npc("Occasionally the Wintertodt will break",
                                    "a brazier, so repair it before you",
                                    "try to relight it.")
                            .npc("After getting your items, light the braziers",
                                    "and chop bruma roots until you have",
                                    "a full inventory.")
                            .npc("Then you can either fletch the roots into",
                                    "kindling, or feed the bruma roots into",
                                    "a lit brazier.")
            );
        });
        NPCAction.register(7374, 2, (player, npc) -> {
            player.getShops().openShop(99);
        });

        NPCAction.register(5810, 2, (player, npc) -> {
            player.getShops().openShop(25);
        });


        NPCAction.register(5045, 2, (player, npc) -> {
            player.getShops().openShop(21);
        });

        NPCAction.register(5036, 2, (player, npc) -> {
            player.getShops().openShop(113);
        });



        NPCAction.register(3212, 2, (player, npc) -> {
            player.getShops().openShop(92);
        });
        NPCAction.register(7716, 2, (player, npc) -> {
            player.getShops().openShop(90);
        });
        NPCAction.register(1504, 2, (player, npc) -> {
            player.getShops().openShop(23);
        });
        NPCAction.register(1561, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .setNpcId(npc.getNpcId())
                            .setExpression(DialogueExpression.CALM)
                            .npc("Place coal and/or ore on the conveyor belt.")
                            .npc("Turn the conveyor belt by operating the pedals.")
                            .npc("Repair any broken cogs, pipes, or drive belt using a hammer.")
                            .npc("Collect coke from storage using a spade to obtain a spadeful of coke.")
                            .npc("Refuel the adjacent stove with the scooped-up coke.")
                            .npc("Operate the pump, while keeping the pipes repaired.")
                            .npc("Keep an eye on the temperature gauge to prevent the furnace from overheating.")
                            .npc("Cool down smelted bars with a bucket of water from the sink.",
                                    "This step can be skipped if ice gloves or smiths gloves (i) are equipped.")
                            .npc("Collect the bars from the bar dispenser.")
                            .npc("Bank.")
                            .npc("Repeat.")
            );
        });
        NPCAction.register(1560, 2, (player, npc) -> {
            player.getShops().openShop(95);
        });
        NPCAction.register(Npcs.LLIANN, 2, (player, npc) -> {
            player.getShops().openShop(14);
        });
        NPCAction.register(1503, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(npc.getNpcId(), "How may I help you?")
                            .option("Select an option:",
                                    new DialogueOption("I need more stuff to hunt!", p -> {
                                        p.getPA().closeAllWindows();
                                        p.getPA().startTeleport(2342, 3594, 0, "modern", false);
                                    }),
                                    new DialogueOption("Nevermind.", p -> {
                                        p.getPA().closeAllWindows();
                                    })
                            )
            );
        });
        NPCAction.register(1503, 2, (player, npc) -> {
            player.getShops().openShop(24);
        });

        NPCAction.register(6059, 2, (player, npc) -> {
            player.getShops().openShop(48);
        });

        NPCAction.register(6059, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(npc.getNpcId(), "How may I help you?")
                            .option("Select an option:",
                                    new DialogueOption("Go to Ranging Guild", p -> {
                                        p.getPA().closeAllWindows();
                                        p.getPA().startTeleport(2657, 3439, 0, "modern", false);
                                    }),
                                    new DialogueOption("Nevermind.", p -> {
                                        p.getPA().closeAllWindows();
                                    })
                            )
            );
        });
//        NPCAction.register(2460, 2, (player, npc) -> {
//            player.getShops().openShop(71);
//        });

//        NPCAction.register(13617, 2, (player, npc) -> {
//            player.getShops().openShop(72);
//        });

        NPCAction.register(4733, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(npc.getNpcId(), "How may I help you?")
                            .option("Select an option:",
                                    new DialogueOption("Go to Blast Furnace minigame", p -> {
                                        p.getPA().closeAllWindows();
                                        p.getPA().startTeleport(2931, 10196, 0, "modern", false);
                                    }),
                                    new DialogueOption("Nevermind.", p -> {
                                        p.getPA().closeAllWindows();
                                    })
                            )
            );
        });
        NPCAction.register(4733, 2, (player, npc) -> {
            player.getShops().openShop(50);
        });


        NPCAction.register(2913, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(2913, "How may I help you?")
                            .option("Select an option:",
                                    new DialogueOption("Go to Molch Lake (angle fishing)", p -> {
                                        p.getPA().closeAllWindows();
                                        p.getPA().startTeleport(1368, 3631, 0, "modern", false);
                                    }),
                                    new DialogueOption("Nevermind.", p -> {
                                        p.getPA().closeAllWindows();
                                    })
                            )
            );
        });
        NPCAction.register(2583, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(2583, "How may I help you?")
                            .option("Select an option:",
                                    new DialogueOption("Get me out of here!", p -> {
                                        p.getPA().closeAllWindows();
                                        p.getPA().startTeleport(Configuration.HOME_X, Configuration.HOME_Y, 0, "modern", false);
                                    }),
                                    new DialogueOption("Nevermind.", p -> {
                                        p.getPA().closeAllWindows();
                                    })
                            )
            );
        });
        NPCAction.register(118, 2, (player, npc) -> {
            player.getShops().openShop(70);
        });
        NPCAction.register(118, 2, (player, npc) -> {
            player.getShops().openShop(70);
        });
        NPCAction.register(3249, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(3249, "How may I help you?")
                            .option("Select an option:",
                                    new DialogueOption("Ask about better gear", p -> {
                                        p.start(
                                                new DialogueBuilder(p).npc(3249,
                                                        "My wizards are scattered all over",
                                                        "the game world, check it out!"
                                                )
                                        );
                                    }),
                                    new DialogueOption("Magic minigames", p -> {
                                        p.start(
                                                new DialogueBuilder(p).npc(3249,
                                                        "My friend Kolodion could use some help",
                                                        "at the Mage Arena in the Wilderness."
                                                )
                                        );
                                    }),
                                    new DialogueOption("Change spellbooks", p -> {
                                        p.start(
                                                new DialogueBuilder(p).npc(3249,
                                                        "You can use the occult altar next to me."
                                                )
                                        );
                                    })
                            )
            );
        });
        NPCAction.register(3249, 2, (player, npc) -> {
            player.getShops().openShop(6);
        });


        NPCAction.register(2886, 2, (player, npc) -> {
            player.getShops().openShop(64);
        });
        NPCAction.register(Npcs.AUBURY, 3, (player, npc) -> player.getShops().openShop(64));
        NPCAction.register(Npcs.AUBURY_2, 3, (player, npc) -> player.getShops().openShop(64));
        NPCAction.register(Npcs.AUBURY_3, 3, (player, npc) -> player.getShops().openShop(64));
        NPCAction.register(Npcs.AUBURY_3, 4, RuneMysteriesQuest::teleportToMine);
        NPCAction.register(Npcs.SEDRIDOR, 3, RuneMysteriesQuest::teleportToMine);
        NPCAction.register(Npcs.ARCHMAGE_SEDRIDOR_2, 3, RuneMysteriesQuest::teleportToMine);
        NPCAction.register(Npcs.WIZARD_DISTENTOR_2, 3, RuneMysteriesQuest::teleportToMine);
        NPCAction.register(2581, 2, (player, npc) -> {
            player.getShops().openShop(17);
        });
        NPCAction.register(2886, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .setNpcId(npc.getNpcId())
                            .setExpression(DialogueExpression.CALM)
                            .option("Select an option:",
                                    new DialogueOption("How do I get essence pouches", p -> {
                                        p.start(
                                                new DialogueBuilder(p)
                                                        .setNpcId(npc.getNpcId())
                                                        .setExpression(DialogueExpression.CALM)
                                                        .npc("You can get essence pouches from",
                                                                "killing abyssal creatures in the abyss.",
                                                                "The Zamorak wizard in the wilderness",
                                                                "can take you there.")
                                        );
                                    }),
                                    new DialogueOption("How do I get more talismans?", p -> {
                                        p.start(
                                                new DialogueBuilder(p)
                                                        .setNpcId(npc.getNpcId())
                                                        .setExpression(DialogueExpression.CALM)
                                                        .npc("You can get the Nature talisman from",
                                                                "abyssal leeches, the Death talisman",
                                                                "from dark beasts, the Blood talisman",
                                                                "from the vote shop,")
                                                        .npc("and the Wrath talisman from Vorkath",
                                                                "or the vote shop.")
                                        );
                                    })
                            )
            );
        });
        NPCAction auburyTeleport = (player, npc) -> {
            player.start(
                    new DialogueBuilder(player).option(
                            "Teleport to:",
                            new DialogueOption("Essence mine", p -> RuneMysteriesQuest.teleportToMine(p, npc)),
                            new DialogueOption("Ourania altar", p -> {
                                npc.facePlayer(p.getIndex());
                                npc.startAnimation(1818);
                                npc.gfx0(343);
                                npc.forceChat("Seventhior Distine Molenko!");
                                p.getPA().startTeleport(3013, 5625, 0, "teleother", false);
                                p.getPA().closeAllWindows();
                            })
                    )
            );
        };
        NPCAction.register(Npcs.AUBURY, 4, auburyTeleport);
        NPCAction.register(Npcs.AUBURY_2, 4, auburyTeleport);
        NPCAction.register(3226, 2, (player, npc) -> {//2929,4813
            player.getShops().openShop(61);
        });
        NPCAction.register(3226, 3, (player, npc) -> {//2929,4813
            player.getShops().openShop(209);
        });

        NPCAction.register(6074, 1, (player, npc) -> {
            new DialogueBuilder(player).npc(npc.getNpcId(), DialogueExpression.CALM,
                    "If anything is missing from the gambling area or",
                    "shop let the staff know!").send();
        });
        NPCAction.register(6074, 2, (player, npc) -> {
            player.getShops().openShop(59);
        });




        NPCAction.register(5837, 1, (player, npc) -> {
            new DialogueBuilder(player).npc(npc.getNpcId(), DialogueExpression.CALM_TALK,
                    "Got any codes from a YouTuber?",
                    "enter it here!").send();
        });

        NPCAction.register(5837, 2, (player, npc) -> {
            YTManager.open(player);
        });


        NPCAction.register(2913, 2, (player, npc) -> {
            player.getShops().openShop(22);
        });
        NPCAction.register(3221, 2, (player, npc) -> {
            player.getShops().openShop(22);
        });
        NPCAction.register(3220, 2, (player, npc) -> {
            player.getShops().openShop(20);
        });
        NPCAction.register(2658, 2, (player, npc) -> {
            player.getShops().openShop(52);
        });
        NPCAction.register(3219, 2, (player, npc) -> {
            player.getShops().openShop(52);
        });
        NPCAction.register(9011, 1, (player, npc) -> {
            new DialogueBuilder(player).npc(npc.getNpcId(), DialogueExpression.CALM_TALK,
                    "Support the server online and receive rewards",
                    "ingame! Each week extra rewards are awarded for",
                    "reaching specific donation goals").send();


        });
        NPCAction.register(7056, 1, (player, npc) -> {
            new DialogueBuilder(player).npc(npc.getNpcId(), DialogueExpression.LAUGH_1,
                    "Boss points? What is there to explain?",
                    "Kill a boss = get points based on the boss",
                    "then come back to me to exchange for rewards!").send();


        });
        NPCAction.register(7056, 2, (player, npc) -> {
            player.getShops().openShop(121);
        });
        NPCAction.register(7056, 3, (player, npc) -> {
            JarsToPoints.exchangeInfo(player, npc.getNpcId());
        });
        NPCAction.register(9011, 2, (player, npc) -> {
            StoreInterface.openInterface(player);
        });
        NPCAction.register(9011, 3, (player, npc) -> {
            if (player.getRights().isOrInherits(Right.DONATOR)) {
                player.getPA().startTeleport(1967, 5365, 0, "modern", false);
            }
        });
        NPCAction.register(7056, 2, (player, npc) -> {
            player.getShops().openShop(121);
        });
        NPCAction.register(7417, 4, (player, npc) -> {
            player.getShops().openShop(33);
        });
        NPCAction.register(7417, 3, (player, npc) -> {
            if (player.getTaskMaster().hasAnyActiveTask(player)) {
                player.getTaskMaster().showInterface();
            } else {
                player.sendMessage("You do not have an active task.");
            }
        });
//        NPCAction.register(7417, 3, (player, npc) -> {
//            if (player.getTaskMaster().hasAnyActiveTask(player)) {
//                player.getTaskMaster().showInterface();
//            } else {
//                player.sendMessage("You do not have an active task.");
//            }
//        });

        NPCAction.register(7417, 1, (player, npc) -> {
            TaskMaster taskMaster = player.getTaskMaster();

            // Check if player has a completed task
            if (!taskMaster.taskMasterKillsList.isEmpty()) {
                TaskMasterKills activeTask = taskMaster.taskMasterKillsList.get(0);
                if (activeTask.getAmountKilled() >= activeTask.getAmountToKill() && !activeTask.getClaimedReward()) {
                    // Show completion dialogue
                    player.start(
                            new DialogueBuilder(player)
                                    .player("I have completed my contract.")
                                    .npc(7417, "Excellent!")
                                    .option("Claim your reward:",
                                            new DialogueOption("Claim Reward", p -> {
                                                taskMaster.finishTask(p, activeTask);
                                                p.getPA().closeAllWindows();
                                            }),
                                            new DialogueOption("Not right now", p -> {
                                                p.getPA().closeAllWindows();
                                            })
                                    )
                    );
                    return;
                }
            }

            // Normal dialogue for getting new tasks
            player.start(
                    new DialogueBuilder(player)
                            .npc(7417, "Hey I'm Amy, how may I help you?")
                            .player("What do you do here?")
                            .npc(7417, "I'm the founder of Mahogany Homes,",
                                    "Gielinor's first Construction company!")
                            .npc(7417, "We've currently got branches in Falador,",
                                    "Varrock, Hosidius and Ardougne.")
                            .player("So people contact you for help with their homes?")
                            .npc(7417, "Yep! They'll get in contact if they want",
                                    "assistance, whether it's fixing parts of their",
                                    "house or requesting nicer furniture, and",
                                    "then we will go and help them out.")
                            .player("That sounds quite enjoyable and satisfying to do,",
                                    "are you hiring at all?")
                            .npc(7417, "If you have the supplies, I can tell you where",
                                    "one of our clients is that needs some work doing.")
                            .npc(7417, "I'll keep track of the work you do as well",
                                    "and give you some points for our company",
                                    "reward shop.")
                            .npc(7417, "Also there are assistants in Varrock, Ardougne,",
                                    "and Hosidius that can give you work, if Falador",
                                    "is inconvienent for you.")
                            .npc(7417, "The clients that I would offer you to go help",
                                    "could be in any of those cities, it might be a",
                                    "bit of a journey to get there!")
                            .option("Select an option:",
                                    new DialogueOption("I'd like a construction contract.", p -> {
                                        if (p.getTaskMaster().hasAnyActiveTask(p)) {
                                            p.sendMessage("You still have a task to do!");
                                            p.getPA().closeAllWindows();
                                        } else if (p.getTaskMaster().hasChosenTaskToday(p)) {
                                            p.sendMessage("You've already chosen a task within the last hour!");
                                            p.getPA().closeAllWindows();
                                        } else {
                                            p.getTaskMaster().generateConstructionTask(p);
                                            p.getTaskMaster().showInterface();
                                        }
                                    }),
                                    new DialogueOption("Nevermind.", p -> {
                                        p.getPA().closeAllWindows();
                                    })
                            )
            );
        });

// Option 2 - Quick task assignment
        NPCAction.register(7417, 2, (player, npc) -> {
            if (player.getTaskMaster().hasAnyActiveTask(player)) {
                player.sendMessage("You still have a task to do!");
            } else {
                player.getTaskMaster().generateConstructionTask(player);
                player.getTaskMaster().showInterface();
            }
        });


        //TODO: if person has 99 woodcutting the first option is "ask about skill cape" if not just do the dialogue below
        NPCAction.register(3226, 1, (player, npc) -> {
            player.start(
                    new DialogueBuilder(player)
                            .npc(3226, "How may I help you?")
                            .option("Select an option:",
                                    new DialogueOption("Where are higher level trees?", p -> {
                                        p.start(
                                                new DialogueBuilder(p)
                                                        .npc(3226, "You can find more in the locations tab of the teleporter!")
                                        );
                                        // This ends like your NPCAction.register(155...) example:
                                        // player clicks continue and it closes/exits automatically.
                                    }),
                                    new DialogueOption("Woodcutting guild", p -> {
                                        p.start(
                                                new DialogueBuilder(p)
                                                        .npc(3226, "Go to the woodcutting guild?")
                                                        .option("Go to the woodcutting guild?",
                                                                new DialogueOption("Yes", x -> {
                                                                    x.getPA().closeAllWindows();
                                                                    x.getPA().startTeleport(1658, 3505, 0, "modern", false);
                                                                }),
                                                                new DialogueOption("Nevermind.", x -> x.getPA().closeAllWindows())
                                                        )
                                        );
                                    })
                            )
            );
        });
        NPCAction.register(3222, 2, (player, npc) -> {
            player.getShops().openShop(90);
        });

        NPCAction.register(3224, 2, (player, npc) -> {
            player.getShops().openShop(50);
        });
        NPCAction.register(155, 1, (player, npc) -> {
            player.start(new DialogueBuilder(player).npc(npc.getNpcId(),
                    "Got any fortune waivers? spend them at the",
                    "Wheel of Fortune for a chance to get the best items!"));
        });
        NPCAction.register(155, 2, (player, npc) -> {
            player.getWheelOfFortune().open();
        });


        NPCAction.register(3216, 2, (player, npc) -> {
            player.getShops().openShop(8);
        });

//        NPCAction.register(3218, 2, (player, npc) -> {
//            player.getShops().openShop(6);
//        });


        NPCAction.register(3218, 3, (player, npc) -> {


            long now = System.currentTimeMillis();
            if (now - player.lastRunesClaim < RUNES_COOLDOWN_MS) {
                long remainingMs = Configuration.RUNES_COOLDOWN_MS - (now - player.lastRunesClaim);
                long remainingMinutes = Math.max(1, (remainingMs + 59_999) / 60_000); // round up
                player.start(new DialogueBuilder(player).npc(3217, "You can only receive more runes once per hour.","Please wait "
                        + remainingMinutes + " minute" + (remainingMinutes == 1 ? "" : "s") + "."));

                return;
            }

            player.lastRunesClaim = now;
            player.getItems().addItemUnderAnyCircumstance(Items.AIR_RUNE, 25);
            player.getItems().addItemUnderAnyCircumstance(Items.MIND_RUNE, 25);
            player.getDH().sendItemStatement("You are given 25 air and mind runes.", Items.AIR_RUNE);
        });








// NPC 3217 - Option 2: Give 25 training arrows (9706) once per hour (only if not already in inventory)
        NPCAction.register(3217, 3, (player, npc) -> {
            if (!player.getItems().playerHasItem(Items.TRAINING_BOW)) {
                player.getItems().addItemUnderAnyCircumstance(Items.TRAINING_BOW, 1);
                player.sendMessage("You receive a training bow");
            }
            // Only give if they don't already have them in their inventory
            if (player.getItems().playerHasItem(Items.TRAINING_ARROWS)) {
                player.sendMessage("You already have training arrows in your inventory.");
                return;
            }

            long now = System.currentTimeMillis();
            if (now - player.lastTrainingArrowClaim < TRAINING_ARROWS_COOLDOWN_MS) {
                long remainingMs = Configuration.TRAINING_ARROWS_COOLDOWN_MS - (now - player.lastTrainingArrowClaim);
                long remainingMinutes = Math.max(1, (remainingMs + 59_999) / 60_000); // round up
                player.start(new DialogueBuilder(player).npc(3217, "You can only receive more training arrows once per hour.","Please wait "
                        + remainingMinutes + " minute" + (remainingMinutes == 1 ? "" : "s") + "."));

                return;
            }

            player.lastTrainingArrowClaim = now;
            player.getItems().addItemUnderAnyCircumstance(Items.TRAINING_ARROWS, 25);
            player.getDH().sendItemStatement("You are given 25 training arrows.", Items.TRAINING_ARROWS);
        });
//        NPCAction.register(3217, 2, (player, npc) -> {
//            player.getShops().openShop(48);
//        });
        NPCAction.register(3217, 1, (player, npc) -> {
            new DialogueBuilder(player).npc(npc.getNpcId(), DialogueExpression.SPEAKING_CALMLY, "Once an hour I can give you free arrows!").send();

        });
        NPCAction.register(827, 2, (player, npc) -> {
            player.start(new DialogueBuilder(player).statement("WoooHooo registered handling for npcs!#2"));
            npc.forceChat("#2 Force chat");
            npc.startAnimation(8532);
        });



//todo: ghommal ghommals hilt
        NPCAction.register(17950, 1, (player, npc) -> {
            player.start(new DialogueBuilder(player).option("What would you like to upgrade?",
                    new DialogueOption("Devout Boots", p -> {
                        if (player.getItems().getInventoryCount(10556) < 10) {
                            player.start(new DialogueBuilder(player).npc(7950,"You need to bring me", "10 Attacker Icons!"));
//                            player.getPA().closeAllWindows();
                            return;
                        }
                        if (player.getItems().getInventoryCount(10557) < 10) {
                            player.start(new DialogueBuilder(player).npc(7950,"You need to bring me", "10 Collector Icons!"));
//                            player.getPA().closeAllWindows();
                            return;
                        }

                        if (player.foundryPoints < 100_000_000) {
                            player.start(new DialogueBuilder(player).npc(7950,"You need to bring me", "100M MadPoints!"));
//                            player.getPA().closeAllWindows();
                            return;
                        }

                        int peg_amount = player.getItems().getInventoryCount(13237) + player.getItems().getInventoryCount(13238);
                        int prim_amount = player.getItems().getInventoryCount(13239) + player.getItems().getInventoryCount(13240);
                        int eter_amount = player.getItems().getInventoryCount(13235) + player.getItems().getInventoryCount(13236);

                        if (peg_amount >= 10) {
                            player.getItems().deleteItem2(13237, peg_amount);
                            player.getItems().deleteItem2(13238, peg_amount);
                            player.getItems().deleteItem2(10556, 10);
                            player.getItems().deleteItem2(10557, 10);
                            player.foundryPoints -= 100_000_000;
                            player.getItems().addItemUnderAnyCircumstance(22954, 1);
//                            player.getPA().closeAllWindows();

                            player.start(new DialogueBuilder(player).npc(7950,"Congratulations you have obtained a pair of", "Devout boots!"));
                            PlayerHandler.executeGlobalMessage(player.getDisplayName() + " has just obtained Devout boots!");
                            return;
                        } else if (prim_amount >= 10) {
                            player.getItems().deleteItem2(13239, prim_amount);
                            player.getItems().deleteItem2(13240, prim_amount);
                            player.getItems().deleteItem2(10556, 10);
                            player.getItems().deleteItem2(10557, 10);
                            player.foundryPoints -= 100_000_000;
                            player.getItems().addItemUnderAnyCircumstance(22954, 1);
//                            player.getPA().closeAllWindows();

                            player.start(new DialogueBuilder(player).npc(7950,"Congratulations you have obtained a pair of", "Devout boots!"));
                            PlayerHandler.executeGlobalMessage(player.getDisplayName() + " has just obtained Devout boots!");
                            return;
                        } else if (eter_amount >= 10) {
                            player.getItems().deleteItem2(13235, eter_amount);
                            player.getItems().deleteItem2(13236, eter_amount);
                            player.getItems().deleteItem2(10556, 10);
                            player.getItems().deleteItem2(10557, 10);
                            player.foundryPoints -= 100_000_000;
                            player.getItems().addItemUnderAnyCircumstance(22954, 1);
//                            player.getPA().closeAllWindows();

                            player.start(new DialogueBuilder(player).npc(7950,"Congratulations you have obtained a pair of", "Devout boots!"));
                            PlayerHandler.executeGlobalMessage(player.getDisplayName() + " has just obtained Devout boots!");
                            return;
                        } else {
                            player.start(new DialogueBuilder(player).npc(7950, "You need one of the following:",
                                    "10 Pairs of Pegasian boots", "10 Pairs of Eternal Boots", "10 Pairs of Primordial boots"));
                        }
                    }),
                    new DialogueOption("Juan Gloves", p-> {
                        if (player.getItems().getInventoryCount(27112) < 5) {
                            player.start(new DialogueBuilder(player).npc(7950,"You need to bring me", "5 Barrows gloves (wrapped)!"));
//                            player.getPA().closeAllWindows();
                            return;
                        }
                        if (player.getItems().getInventoryCount(10559) < 10) {
                            player.start(new DialogueBuilder(player).npc(7950,"You need to bring me", "10 Healer Icons!"));
//                            player.getPA().closeAllWindows();
                            return;
                        }
                        if (player.getItems().getInventoryCount(10558) < 10) {
                            player.start(new DialogueBuilder(player).npc(7950,"You need to bring me", "10 Defender Icons!"));
//                            player.getPA().closeAllWindows();
                            return;
                        }
                        if (player.foundryPoints < 100_000_000) {
                            player.start(new DialogueBuilder(player).npc(7950,"You need to bring me", "100M MadPoints!"));
//                            player.getPA().closeAllWindows();
                            return;
                        }

                        player.getItems().deleteItem2(27112, 5);
                        player.getItems().deleteItem2(10559, 10);
                        player.getItems().deleteItem2(10558, 10);
                        player.foundryPoints -= 100_000_000;
                        player.getItems().addItemUnderAnyCircumstance(13372,1);
//                        player.getPA().closeAllWindows();
                        player.start(new DialogueBuilder(player).npc(7950, "Congratulations you have obtained a pair of", "Juan gloves!"));
                        PlayerHandler.executeGlobalMessage(player.getDisplayName() + " has just obtained Juan gloves!");
                    }),
                    new DialogueOption("Ghommal's Hilt 5", p -> {
                        if (player.getItems().getInventoryCount(22322) < 5) {
                            player.start(new DialogueBuilder(player).npc(7950, "You need to bring me", "5 Avernic Defenders"));
                            return;
                        }

                        if (player.foundryPoints < 50_000_000) {
                            player.start(new DialogueBuilder(player).npc(7950,"You need to bring me", "50M MadPoints!"));
//                            player.getPA().closeAllWindows();
                            return;
                        }

                        player.getItems().deleteItem2(22322, 5);
                        player.foundryPoints -= 50_000_000;
                        player.getItems().addItemUnderAnyCircumstance(25934,1);
                        player.start(new DialogueBuilder(player).npc(7950, "Congratulations you have obtained a", " Ghommal's Hilt 5!"));
                    }),
                    new DialogueOption("Ghommal's Hilt 6", p -> {
                        if (player.getItems().getInventoryCount(22322) < 10) {
                            player.start(new DialogueBuilder(player).npc(7950, "You need to bring me", "10 Avernic Defenders"));
                            return;
                        }
                        if (player.getItems().getInventoryCount(27550) < 1) {
                            player.start(new DialogueBuilder(player).npc(7950, "You need to bring me", "1 Ghommal's avernic defender 5"));
                            return;
                        }

                        if (player.foundryPoints < 150_000_000) {
                            player.start(new DialogueBuilder(player).npc(7950,"You need to bring me", "150M MadPoints!"));
//                            player.getPA().closeAllWindows();
                            return;
                        }

                        player.getItems().deleteItem2(22322, 10);
                        player.getItems().deleteItem2(27550, 1);
                        player.foundryPoints -= 150_000_000;
                        player.getItems().addItemUnderAnyCircumstance(25936,1);
                        player.start(new DialogueBuilder(player).npc(7950, "Congratulations you have obtained a", " Ghommal's Hilt 6!"));
                        PlayerHandler.executeGlobalMessage(player.getDisplayName() + " has just obtained Ghommal's Hilt 6!");
                    })));
        });

    }

    /**
     * Two-pints (5519): claim Ardougne diary cloak rewards.
     * Wizard Cromperty (8480/8481): teleport to Rune essence mine (talk options or option 2).
     */
    private static void registerArdougneDiaryNpcs() {
        NPCAction.register(Npcs.TWO_PINTS, 1, (player, npc) ->
                player.getDiaryManager().getArdougneDiary().claimReward());

        registerWizardCromperty(Npcs.WIZARD_CROMPERTY);
        registerWizardCromperty(Npcs.WIZARD_CROMPERTY_2);
    }

    private static boolean canUseChaeldar(Player player) {
        if (io.xeros.content.questing.lostcity.LostCityQuest.hasCompletedLostCity(player)) {
            return true;
        }
        player.sendMessage("You must complete Lost City before speaking to Chaeldar.");
        return false;
    }

    private static void registerWizardCromperty(int npcId) {
        NPCAction.register(npcId, 1, (player, npc) -> player.start(
                new DialogueBuilder(player)
                        .setNpcId(npc.getNpcId())
                        .option(
                                new DialogueOption("Teleport to the Rune essence mine.", p -> RuneMysteriesQuest.teleportToMine(p, npc)),
                                new DialogueOption("Nevermind.", p -> p.getPA().closeAllWindows())
                        )
        ));
        // Option 2: teleport straight to essence mine (no dialogue)
        NPCAction.register(npcId, 2, RuneMysteriesQuest::teleportToMine);
        NPCAction.register(npcId, 3, RuneMysteriesQuest::teleportToMine);
    }

    public static void openSlayerShopOptions(Player player) {
        player.getShops().openShop(73);
    }

    private static void givePetRockIfNeeded(Player player, int npcId) {
        if (player.getItems().playerHasItem(Items.PET_ROCK)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .npc(DialogueExpression.SPEAKING_CALMLY, "You already have a pet rock."));
            return;
        }

        player.getItems().addItemUnderAnyCircumstance(Items.PET_ROCK, 1);
        player.getDH().sendItemStatement("You receive a pet rock.", Items.PET_ROCK);
    }

    private static void travelToKaramja(Player player, int npcId) {
        if (!player.getItems().playerHasItem(Items.COINS, KARAMJA_TRAVEL_COST)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .npc("It costs 30 gold to travel to Karamja."));
            return;
        }

        player.getItems().deleteItem(Items.COINS, KARAMJA_TRAVEL_COST);
        player.getPA().closeAllWindows();
        Sailing.startTravel(player, PORT_SARIM_TO_KARAMJA_ROUTE);
    }

    private static void buyShantayPass(Player player, int npcId) {
        if (!player.getItems().playerHasItem(Items.COINS, SHANTAY_PASS_COST)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .npc("It costs 5 gold to buy a Shantay pass."));
            return;
        }

        if (player.getItems().freeSlots() < 1 && !player.getItems().playerHasItem(Items.SHANTAY_PASS)) {
            player.sendMessage("You need at least one free inventory space.");
            return;
        }

        player.getItems().deleteItem(Items.COINS, SHANTAY_PASS_COST);
        player.getItems().addItem(Items.SHANTAY_PASS, 1);
        player.getDH().sendItemStatement("You buy a Shantay pass for 5 gold.", Items.SHANTAY_PASS);
    }
    private static final int FARMING_CAPE_COST = 99000;

    private static boolean has99Farming(Player player) {
        return player.getLevelForXP(player.playerXP[Skill.FARMING.getId()]) >= 99;
    }

    private static int getFarmingCapeReward(Player player) {
        return countSkillsAt99(player) > 1 ? Items.FARMING_CAPET : Items.FARMING_CAPE;
    }



    private static boolean hasInventorySpaceForFarmingCapePurchase(Player player) {
        int freeSlots = player.getItems().freeSlots();
        if (player.getItems().getItemAmount(995) == FARMING_CAPE_COST) {
            freeSlots++;
        }
        return freeSlots >= 2;
    }

    private static void openMartinCapeOffer(Player player, int npcId) {
        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "Yes, please. I've worked hard to earn a Skillcape of Farming!")
                .npc("Indeed you have! Your dedication to the art of farming",
                        "is truly remarkable. The Master Gardener's guild",
                        "requires a donation of 99000 coins for the privilege.")
                .option("Select an option:",
                        new DialogueOption("I'm afraid I can't afford that.", p -> p.start(new DialogueBuilder(p)
                                .setNpcId(npcId)
                                .player(DialogueExpression.SPEAKING_CALMLY, "No thanks, I can't afford one of those.")
                                .npc("That's quite alright. Come back when you have",
                                        "the necessary funds, and the cape will be waiting."))),
                        new DialogueOption("I'd be honored to support the gardening community!", p -> completeMartinCapePurchase(p, npcId)))
        );
    }

    private static void completeMartinCapePurchase(Player player, int npcId) {
        if (!player.getItems().playerHasItem(995, FARMING_CAPE_COST)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .player(DialogueExpression.SAD, "But, unfortunately, I don't have enough money with me.")
                    .npc("Well, come back and see me when you do."));
            return;
        }

        if (!hasInventorySpaceForFarmingCapePurchase(player)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .npc("Unfortunately all Skillcapes are only available",
                            "with a free hood, it's part of a skill promotion",
                            "deal; buy one get one free, you know. So you'll",
                            "need to free up some inventory space before I can",
                            "sell you one."));
            return;
        }

        int capeId = getFarmingCapeReward(player);
        player.getItems().deleteItem(995, player.getItems().getInventoryItemSlot(995), FARMING_CAPE_COST);
        player.getItems().addItemUnderAnyCircumstance(capeId, 1);
        player.getItems().addItemUnderAnyCircumstance(Items.FARMING_HOOD, 1);

        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .npc("Excellent! Wear that cape with pride, master farmer."));
    }

    private static void openMartinDialogue(Player player, int npcId) {
        if (has99Farming(player)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .npc("Well, seeing as you've achieved the highest level of",
                            "farming expertise, I could sell you a Skillcape of",
                            "Farming, which provides a +1 boost to your farming",
                            "level when equipped, and allows you to note your",
                            "harvested crops.")
                    .option("Select an option:",
                            new DialogueOption("Yes, please. I've worked hard to earn a Skillcape of Farming!", p -> openMartinCapeOffer(p, npcId)),
                            new DialogueOption("No thanks, I can't afford one of those.", p -> p.start(new DialogueBuilder(p)
                                    .setNpcId(npcId)
                                    .player(DialogueExpression.SPEAKING_CALMLY, "No thanks, I can't afford one of those.")
                                    .npc("That's quite alright. Come back when you have",
                                            "the necessary funds, and the cape will be waiting."))),
                            new DialogueOption("What grows in your garden?", p -> p.start(new DialogueBuilder(p)
                                    .setNpcId(npcId)
                                    .player(DialogueExpression.HAPPY, "What grows in your garden?")
                                    .npc("Ah, I tend to a variety of herbs and vegetables.",
                                            "The secret is in the soil preparation and",
                                            "regular watering."))))
            );
            return;
        }

        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "How goes the farming?")
                .npc("Farming goes well, though it requires much patience",
                        "and dedication. Come back when you've achieved",
                        "level 99 farming, and I may have something special",
                        "for you.")
        );
    }
    private static void openBrotherJeredDialogue(Player player, int npcId) {
        if (has99Prayer(player)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .npc("Well, seeing as you are so devout in praising the gods,",
                            "I could sell you a Skillcape of Prayer, which",
                            "increases the amount of Prayer points restored",
                            "when drinking potions.")
                    .option("Select an option:",
                            new DialogueOption("Yes, please. So few people have Skillcapes of Prayer!", p -> openBrotherJeredCapeOffer(p, npcId)),
                            new DialogueOption("No thanks, I can't afford one of those.", p -> p.start(new DialogueBuilder(p)
                                    .setNpcId(npcId)
                                    .player(DialogueExpression.SPEAKING_CALMLY, "No thanks, I can't afford one of those.")
                                    .npc("I am sorry to hear that. If you should find yourself",
                                            "in wealthier times come back and see me."))),
                            new DialogueOption("Praise be to Saradomin!", p -> p.start(new DialogueBuilder(p)
                                    .setNpcId(npcId)
                                    .player(DialogueExpression.HAPPY, "Praise be to Saradomin!")
                                    .npc("Yes! Praise he who brings life to this world."))))
            );
            return;
        }

        if (hasUnblessedSymbol(player)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .npc("Well I can bless that symbol you have,",
                            "or I could tell you about the Skillcape of Prayer!")
                    .option("Select an option:",
                            new DialogueOption("Bless the symbol, please.", p -> blessBrotherJeredSymbol(p, npcId)),
                            new DialogueOption("Tell me about the Skillcape of Prayer.", p -> openBrotherJeredSkillcapeInfo(p, npcId)),
                            new DialogueOption("None of those, thanks.", p -> p.start(new DialogueBuilder(p)
                                    .setNpcId(npcId)
                                    .player(DialogueExpression.SPEAKING_CALMLY, "No thank you."))))
            );
            return;
        }

        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "What can you do to help a bold adventurer like myself?")
                .npc("I can tell you about holy symbols or the Skillcape",
                        "of Prayer.")
                .option("Select an option:",
                        new DialogueOption("Tell me about holy symbols.", p -> p.start(new DialogueBuilder(p)
                                .setNpcId(npcId)
                                .player(DialogueExpression.SPEAKING_CALMLY, "Tell me about holy symbols.")
                                .npc("If you have a silver star, which is the holy symbol",
                                        "of Saradomin, then I can bless it. Then if you are",
                                        "wearing it, it will help you when you are praying."))),
                        new DialogueOption("Tell me about the Skillcape of Prayer.", p -> openBrotherJeredSkillcapeInfo(p, npcId)))
        );
    }

    private static void openBrotherJeredSkillcapeInfo(Player player, int npcId) {
        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "Tell me about the Skillcape of Prayer.")
                .npc("The Skillcape of Prayer is the hardest of all the",
                        "skillcapes to get; it requires much devotion to",
                        "acquire but also imbues the wearer with the",
                        "ability to briefly fly!")
                .npc("The Cape of Prayer also increases the amount of",
                        "Prayer points restored from drinking potions",
                        "when it is equipped. Is there something else I",
                        "can do for you?")
                .option("Select an option:",
                        new DialogueOption("Yes, what else can you do for a bold adventurer like myself?", p -> openBrotherJeredDialogue(p, npcId)),
                        new DialogueOption("No, thank you.", p -> p.start(new DialogueBuilder(p)
                                .setNpcId(npcId)
                                .player(DialogueExpression.SPEAKING_CALMLY, "No thank you."))))
        );
    }

    private static void blessBrotherJeredSymbol(Player player, int npcId) {
        if (!hasUnblessedSymbol(player)) {
            openBrotherJeredDialogue(player, npcId);
            return;
        }

        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "Yes please.")
                .action(p -> {
                    p.getItems().deleteItem2(Items.UNBLESSED_SYMBOL, 1);
                    p.getItems().addItemUnderAnyCircumstance(Items.HOLY_SYMBOL, 1);
                })
                .statement("You give Jered the symbol. Jered closes his eyes",
                        "and places his hand on the symbol. He softly chants.",
                        "Jered passes you the holy symbol.")
        );
    }

    private static void openBrotherJeredCapeOffer(Player player, int npcId) {
        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "Yes, please. So few people have Skillcapes of Prayer!")
                .npc("One as pious as you has certainly earned the right",
                        "to wear one, but the monastery requires a donation",
                        "of 99000 coins for the privilege.")
                .option("Select an option:",
                        new DialogueOption("I'm afraid I can't afford that.", p -> p.start(new DialogueBuilder(p)
                                .setNpcId(npcId)
                                .player(DialogueExpression.SPEAKING_CALMLY, "No thanks, I can't afford one of those.")
                                .npc("I am sorry to hear that. If you should find yourself",
                                        "in wealthier times come back and see me."))),
                        new DialogueOption("I am always happy to contribute towards the monastery's upkeep.", p -> completeBrotherJeredCapePurchase(p, npcId)))
        );
    }

    private static void completeBrotherJeredCapePurchase(Player player, int npcId) {
        if (!player.getItems().playerHasItem(995, PRAYER_CAPE_COST)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .player(DialogueExpression.SAD, "But, unfortunately, I don't have enough money with me.")
                    .npc("Well, come back and see me when you do."));
            return;
        }

        if (!hasInventorySpaceForPrayerCapePurchase(player)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .npc("Unfortunately all Skillcapes are only available",
                            "with a free hood, it's part of a skill promotion",
                            "deal; buy one get one free, you know. So you'll",
                            "need to free up some inventory space before I can",
                            "sell you one."));
            return;
        }

        int capeId = getPrayerCapeReward(player);
        player.getItems().deleteItem(995, player.getItems().getInventoryItemSlot(995), PRAYER_CAPE_COST);
        player.getItems().addItemUnderAnyCircumstance(capeId, 1);
        player.getItems().addItemUnderAnyCircumstance(PRAYER_HOOD, 1);

        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .npc("Excellent! Wear that cape with pride my friend."));
    }

    private static boolean has99Prayer(Player player) {
        return player.getLevelForXP(player.playerXP[Skill.PRAYER.getId()]) >= 99;
    }

    private static boolean hasUnblessedSymbol(Player player) {
        return player.getItems().playerHasItem(Items.UNBLESSED_SYMBOL);
    }

    private static int getPrayerCapeReward(Player player) {
        return countSkillsAt99(player) > 1 ? PRAYER_CAPE_T : PRAYER_CAPE;
    }

    private static int countSkillsAt99(Player player) {
        int count = 0;
        for (int i = 0; i < player.playerXP.length; i++) {
            if (player.getLevelForXP(player.playerXP[i]) >= 99) {
                count++;
            }
        }
        return count;
    }

    private static boolean hasInventorySpaceForPrayerCapePurchase(Player player) {
        int freeSlots = player.getItems().freeSlots();
        if (player.getItems().getItemAmount(995) == PRAYER_CAPE_COST) {
            freeSlots++;
        }
        return freeSlots >= 2;
    }

    private static void openTafaniDialogue(Player player, int npcId) {
        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.HAPPY, "Hi!")
                .npc("Hi. How can I help?")
                .option("Select an option:", buildTafaniOptions(npcId, has99Hitpoints(player)))
        );
    }

    private static DialogueOption[] buildTafaniOptions(int npcId, boolean has99Hitpoints) {
        if (has99Hitpoints) {
            return new DialogueOption[]{
                    new DialogueOption("Can you heal me?", p -> healWithTafani(p, npcId)),
                    new DialogueOption("Do you see a lot of injured fighters?", p -> tafaniInjuredFighters(p, npcId)),
                    new DialogueOption("Do you come here often?", p -> tafaniComeHereOften(p, npcId)),
                    new DialogueOption("Can I buy a Skillcape of Hitpoints from you?", p -> openTafaniCapeOffer(p, npcId)),
                    new DialogueOption("May I have another hood for my cape, please?", p -> giveTafaniHood(p, npcId))
            };
        }

        return new DialogueOption[]{
                new DialogueOption("Can you heal me?", p -> healWithTafani(p, npcId)),
                new DialogueOption("Do you see a lot of injured fighters?", p -> tafaniInjuredFighters(p, npcId)),
                new DialogueOption("Do you come here often?", p -> tafaniComeHereOften(p, npcId)),
                new DialogueOption("Can you tell me about your cape?", p -> openTafaniSkillcapeInfo(p, npcId))
        };
    }

    private static void healWithTafani(Player player, int npcId) {
        if (player.getHealth().isMaximum()) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .player(DialogueExpression.SPEAKING_CALMLY, "Can you heal me?")
                    .npc("You look healthy to me!"));
            return;
        }

        int missing = player.getHealth().getMaximumHealth() - player.getHealth().getCurrentHealth();
        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "Can you heal me?")
                .npc("Of course!")
                .action(p -> p.getHealth().increase(missing))
                .statement("Surgeon General Tafani heals you for " + missing + " Hitpoints."));
    }

    private static void tafaniInjuredFighters(Player player, int npcId) {
        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "Do you see a lot of injured fighters?")
                .npc("Yes I do. Thankfully we can cope with almost anything.",
                        "Jaraah really is a wonderful surgeon, his methods",
                        "are a little unorthodox but he gets the job done.")
                .npc("I shouldn't tell you this but his nickname is 'The Butcher'.")
                .player(DialogueExpression.SPEAKING_CALMLY, "That's reassuring."));
    }

    private static void tafaniComeHereOften(Player player, int npcId) {
        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "Do you come here often?")
                .npc("I work here, so yes!")
                .npc("You're silly!"));
    }

    private static void openTafaniSkillcapeInfo(Player player, int npcId) {
        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "Can you tell me about your cape?")
                .npc("Certainly! Skillcapes are a symbol of achievement. Only",
                        "people who have mastered a skill and reached level 99",
                        "can get their hands on them and gain the benefits",
                        "they carry.")
                .npc("The Cape of Hitpoints doubles the speed of your",
                        "hitpoints replenishing when worn. Is there anything",
                        "else I can help you with?"));
    }

    private static void openTafaniCapeOffer(Player player, int npcId) {
        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "Can I buy a Skillcape of Hitpoints from you?")
                .npc("Why, certainly my friend. However, owning such an",
                        "item makes you part of an elite group and wearing it",
                        "will double the speed of your hitpoints replenishing.")
                .npc("Such a privilege will cost you 99,000 coins.")
                .option("Select an option:",
                        new DialogueOption("Sorry, that's much too pricey.", p -> p.start(new DialogueBuilder(p)
                                .setNpcId(npcId)
                                .player(DialogueExpression.SPEAKING_CALMLY, "Sorry, that's much too pricey.")
                                .npc("I'm sorry you feel that way. Still if you change your mind..."))),
                        new DialogueOption("Sure, that's not too expensive for such a magnificent cape.",
                                p -> completeTafaniCapePurchase(p, npcId)))
        );
    }

    private static void completeTafaniCapePurchase(Player player, int npcId) {
        if (!player.getItems().playerHasItem(995, HITPOINTS_CAPE_COST)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .player(DialogueExpression.HAPPY, "Sure, that's not too expensive for such a magnificent cape.")
                    .player(DialogueExpression.SAD, "But, unfortunately, I don't have enough money with me.")
                    .npc("Well come back and see me when you do."));
            return;
        }

        if (!hasInventorySpaceForHitpointsCapePurchase(player)) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .player(DialogueExpression.HAPPY, "Sure, that's not too expensive for such a magnificent cape.")
                    .npc("Unfortunately all Skillcapes are only available with a",
                            "free hood, it's part of a skill promotion deal; buy",
                            "one get one free, you know. So you'll need to free",
                            "up some inventory space before I can sell you one."));
            return;
        }

        int capeId = getHitpointsCapeReward(player);
        player.getItems().deleteItem(995, player.getItems().getInventoryItemSlot(995), HITPOINTS_CAPE_COST);
        player.getItems().addItemUnderAnyCircumstance(capeId, 1);
        player.getItems().addItemUnderAnyCircumstance(HITPOINTS_HOOD, 1);

        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.HAPPY, "Sure, that's not too expensive for such a magnificent cape.")
                .npc("Wear this cape in good health, my friend."));
    }

    private static void giveTafaniHood(Player player, int npcId) {
        if (player.getItems().freeSlots() < 1) {
            player.start(new DialogueBuilder(player)
                    .setNpcId(npcId)
                    .player(DialogueExpression.SPEAKING_CALMLY, "May I have another hood for my cape, please?")
                    .npc("You'll need a free inventory space before I can give",
                            "you another hood."));
            return;
        }

        player.start(new DialogueBuilder(player)
                .setNpcId(npcId)
                .player(DialogueExpression.SPEAKING_CALMLY, "May I have another hood for my cape, please?")
                .npc("Most certainly, and free of charge!")
                .action(p -> p.getItems().addItem(HITPOINTS_HOOD, 1))
                .statement("Tafani hands you another hood for your skillcape."));
    }

    private static boolean has99Hitpoints(Player player) {
        return player.getLevelForXP(player.playerXP[Skill.HITPOINTS.getId()]) >= 99;
    }

    private static int getHitpointsCapeReward(Player player) {
        return countSkillsAt99(player) > 1 ? HITPOINTS_CAPE_T : HITPOINTS_CAPE;
    }

    private static boolean hasInventorySpaceForHitpointsCapePurchase(Player player) {
        int freeSlots = player.getItems().freeSlots();
        if (player.getItems().getItemAmount(995) == HITPOINTS_CAPE_COST) {
            freeSlots++;
        }
        return freeSlots >= 2;
    }
}
