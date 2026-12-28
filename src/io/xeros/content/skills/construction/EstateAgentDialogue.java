package io.xeros.content.skills.construction;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.skills.Skill;
import io.xeros.model.entity.player.Player;

/**
 * Estate agent (npc 3097) — buy starter house, lore, Construction skillcape.
 */
public final class EstateAgentDialogue {

    private static final int NPC = ConstructionConstants.ESTATE_AGENT_NPC;

    private EstateAgentDialogue() { }

    public static void open(Player player) {
        DialogueBuilder root = new DialogueBuilder(player).setNpcId(NPC)
                .npc("Hello. Welcome to the Gielinor Housing Agency!", "What can I do for you?");

        if (Construction.hasHouse(player)) {
            root.option("Select an Option", buildOwnedOptions(player));
        } else {
            root.option("Select an Option",
                    new DialogueOption("How can I get a house?", EstateAgentDialogue::howCanIGetAHouse),
                    new DialogueOption("Tell me about houses!", EstateAgentDialogue::tellMeAboutHouses));
        }
        player.start(root);
    }

    private static DialogueOption[] buildOwnedOptions(Player player) {
        if (has99Construction(player)) {
            return new DialogueOption[]{
                    new DialogueOption("Can you sell me a Skillcape of Construction?", EstateAgentDialogue::askSkillcape),
                    new DialogueOption("Tell me about houses!", EstateAgentDialogue::tellMeAboutHouses)
            };
        }
        return new DialogueOption[]{
                new DialogueOption("Tell me about that skillcape you're wearing.", EstateAgentDialogue::tellAboutSkillcape),
                new DialogueOption("Tell me about houses!", EstateAgentDialogue::tellMeAboutHouses)
        };
    }

    private static void howCanIGetAHouse(Player player) {
        // NpcDialogue only supports 1–4 lines per step (NPC_DIALOGUE_ID length).
        player.start(new DialogueBuilder(player).setNpcId(NPC)
                .player("How can I get a house?")
                .npc("I can sell you a starting house in Rimmington for",
                        ConstructionConstants.HOUSE_PRICE + " coins. As you increase your",
                        "construction skill you will be able to have",
                        "your house moved to other areas and redecorated.")
                .npc("Do you want to buy a starter house?")
                .option("Select an Option",
                        new DialogueOption("Yes please!", EstateAgentDialogue::confirmBuyHouse),
                        new DialogueOption("No thanks", EstateAgentDialogue::declineBuyHouse)));
    }

    public static void confirmBuyHouse(Player player) {
        if (Construction.hasHouse(player)) {
            player.getPA().closeAllWindows();
            return;
        }
        if (!player.getItems().playerHasItem(995, ConstructionConstants.HOUSE_PRICE)) {
            player.start(new DialogueBuilder(player).setNpcId(NPC)
                    .player("I haven't got " + formatCoins(ConstructionConstants.HOUSE_PRICE) + " coins on me.")
                    .npc("Well come back when you have it then."));
            return;
        }
        Construction.buyHouse(player);
        player.start(new DialogueBuilder(player).setNpcId(NPC)
                .player("Yes please!")
                .npc("Thank you. Go through the Rimmington house portal",
                        "and you will find your house ready for you to start",
                        "building in it.")
                .npc("This book will help you to start building your house."));
    }

    private static void declineBuyHouse(Player player) {
        player.start(new DialogueBuilder(player).setNpcId(NPC)
                .player("No thanks.")
                .npc("Well enjoy your player-owned cardboard box or",
                        "wherever you're going to sleep tonight!"));
    }

    private static void tellMeAboutHouses(Player player) {
        player.start(new DialogueBuilder(player).setNpcId(NPC)
                .player("Tell me about houses!")
                .npc("It all came out of the wizards' experiments. They",
                        "found a way to fold space, so that they could pack",
                        "many acres of land into an area only a foot across.")
                .npc("They created several folded-space regions across",
                        "Gielinor. Each one contains hundreds of small plots",
                        "where people can build houses.")
                .player("Ah, so that's how everyone can have a house without",
                        "them cluttering up the world!")
                .npc("Quite. The wizards didn't want to get bogged down",
                        "in the business side of things so they hired me to",
                        "sell the houses.")
                .npc("There are various other people across Gielinor who",
                        "can help you furnish your house.")
                .npc("You should start by buying planks from a sawmill",
                        "operator. Sawmills are located in north-east Varrock,",
                        "the Woodcutting Guild located in south-west",
                        "Hosidius and north-east Prifddinas."));
    }

    private static void tellAboutSkillcape(Player player) {
        // NpcDialogue only supports 1–4 lines per step (NPC_DIALOGUE_ID length).
        player.start(new DialogueBuilder(player).setNpcId(NPC)
                .player("Tell me about that skillcape you're wearing.")
                .npc("As you may know, skillcapes are only available to",
                        "masters in a skill. I have spent my entire life",
                        "building houses and now I spend my time selling them!")
                .npc("As a sign of my abilities I wear this Skillcape of",
                        "Construction.")
                .npc("If you ever have enough skill to build a demonic",
                        "throne, come and talk to me and I'll sell you a",
                        "skillcape like mine.")
                .npc("The Cape of Construction also provides you with as",
                        "many teleports as you like to any of the house",
                        "portals or even directly inside!"));
    }

    private static void askSkillcape(Player player) {
        player.start(new DialogueBuilder(player).setNpcId(NPC)
                .player("Can you sell me a Skillcape of Construction?")
                .npc("Alright, that'll be " + formatCoins(ConstructionConstants.SKILLCAPE_COST)
                                + " coins, please. A small",
                        "price to pay for such an illustrious cape that can",
                        "teleport you to any of the house portals or even",
                        "directly inside your house!")
                .option("Select an Option",
                        new DialogueOption("I'm not paying that!", EstateAgentDialogue::declineSkillcape),
                        new DialogueOption("Certainly, that sounds fair.", EstateAgentDialogue::purchaseSkillcape)));
    }

    private static void declineSkillcape(Player player) {
        player.start(new DialogueBuilder(player).setNpcId(NPC)
                .player("I'm not paying that!")
                .npc("Suit yourself. There are many other heroes who would",
                        "love the opportunity to purchase one. You can find",
                        "me here if you change your mind."));
    }

    private static void purchaseSkillcape(Player player) {
        if (!has99Construction(player)) {
            player.getPA().closeAllWindows();
            return;
        }
        if (!player.getItems().playerHasItem(995, ConstructionConstants.SKILLCAPE_COST)) {
            player.start(new DialogueBuilder(player).setNpcId(NPC)
                    .player(DialogueExpression.SAD, "But, unfortunately, I don't have enough money with me.")
                    .npc("Well, come back and see me when you do."));
            return;
        }
        if (!hasInventorySpaceForCape(player)) {
            player.start(new DialogueBuilder(player).setNpcId(NPC)
                    .npc("Unfortunately all Skillcapes are only available with a",
                            "free hood, it's part of a skill promotion deal; buy",
                            "one get one free, you know. So you'll need to free",
                            "up some inventory space before I can sell you one."));
            return;
        }

        int capeId = countSkillsAt99(player) > 1
                ? ConstructionConstants.CONSTRUCTION_CAPE_TRIMMED
                : ConstructionConstants.CONSTRUCTION_CAPE;
        player.getItems().deleteItem(995, player.getItems().getInventoryItemSlot(995), ConstructionConstants.SKILLCAPE_COST);
        player.getItems().addItemUnderAnyCircumstance(capeId, 1);
        player.getItems().addItemUnderAnyCircumstance(ConstructionConstants.CONSTRUCTION_HOOD, 1);
        player.start(new DialogueBuilder(player).setNpcId(NPC)
                .player("Certainly, that sounds fair.")
                .npc("Excellent! Wear that cape with pride my friend."));
    }

    private static boolean has99Construction(Player player) {
        return player.getLevelForXP(player.playerXP[Skill.CONSTRUCTION.getId()]) >= 99;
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

    private static boolean hasInventorySpaceForCape(Player player) {
        int freeSlots = player.getItems().freeSlots();
        if (player.getItems().getItemAmount(995) == ConstructionConstants.SKILLCAPE_COST) {
            freeSlots++;
        }
        return freeSlots >= 2;
    }

    private static String formatCoins(int amount) {
        return String.format("%,d", amount);
    }
}
