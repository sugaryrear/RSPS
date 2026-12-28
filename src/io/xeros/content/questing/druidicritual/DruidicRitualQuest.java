package io.xeros.content.questing.druidicritual;

import java.util.List;
import java.util.function.Consumer;

import com.google.common.collect.Lists;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.model.SkillLevel;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.ItemAssistant;

import static io.xeros.model.Items.*;
import static io.xeros.model.Npcs.*;

public class DruidicRitualQuest extends Quest {

    private static final int CAULDRON_OF_THUNDER = 2142;
    private static final int HERBLORE_CAPE_COST = 99_000;
    private static final int HERBLORE_CAPE_UNTRIMMED = HERBLORE_CAPE; // 9774
    private static final int HERBLORE_CAPE_TRIMMED = HERBLORE_CAPET; // 9775
    private static final int HERBLORE_CAPE_HOOD = HERBLORE_HOOD; // 9776

    public DruidicRitualQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Druidic Ritual";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return Lists.newArrayList();
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = Lists.newArrayList();
        switch (stage) {
            case 0:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I can start this quest by speaking to @dre@Kaqemeex @bla@at the");
                lines.add("@dre@Stone Circle@bla@ north of @dre@Taverley");
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I agreed to help Kaqemeex at the Stone hedge in Taverley </str>");
                lines.add("I need to talk to @dre@Sanfew@bla@ at Taverley");
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("");
                break;
            case 2:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I agreed to help Sanfew purify the Stone circle south of Varrock</str>");
                lines.add("I need to get raw bear meat, raw rat meat, raw beef,");
                lines.add("raw chicken and use it on the Cauldron of Thunder");
                lines.add("in the Taverley dungeon");
                break;
            case 3:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I purified the Cauldron of Thunder</str>");
                lines.add("I need to return to Sanfew");
                break;
            case 4:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I talked to Sanfew</str>");
                lines.add("I need to return to Kaqemeex");
                break;
            case 5:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I helped Kaqemeex purify the stone circle south of Varrock");
                lines.add("and learned the Herblore skill!");
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return 5;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList("4 Quest Points", "Access to the Herblore skill", "250 Herblore XP");
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp += 4;
        player.getPA().addSkillXPMultiplied(250, Skill.HERBLORE.getId(), true);
        player.updatePlayerPanel();
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (npc.getNpcId() == KAQEMEEX) {
            if (option != 1) {
                return false;
            }

            if (getStage() == 0) {
                player.start(getKaqemeexDialogue()
                        .npc(DialogueExpression.HAPPY, "Hello, adventurer.", "Are you looking for a quest?")
                        .option(
                                new DialogueOption("Accept Quest (@blu@Druidic Ritual@bla@)", acceptQuest),
                                new DialogueOption("No thanks.", p -> p.getPA().closeAllWindows())
                        )
                );
                return true;
            }

            if (getStage() == 1) {
                player.start(getKaqemeexDialogue()
                        .npc(DialogueExpression.CALM_TALK, "Did you help out Sanfew?")
                );
                return true;
            }

            if (getStage() == 2 || getStage() == 3) {
                player.start(getKaqemeexDialogue()
                        .npc(DialogueExpression.CALM_TALK, "Sanfew is still waiting for your help.",
                                "Speak with him in Taverley.")
                );
                return true;
            }

            if (getStage() == 4) {
                player.start(getKaqemeexDialogue()
                        .npc(DialogueExpression.HAPPY, "Excellent! You have done what I requested!")
                        .exit(p -> {
                            incrementStage();
                            giveQuestCompletionRewards();
                        })
                );
                return true;
            }

            if (isQuestCompleted()) {
                openPostQuestDialogue();
                return true;
            }
        }

        if (npc.getNpcId() == SANFEW) {
            if (option != 1) {
                return false;
            }

            if (getStage() == 0) {
                player.start(getSanfewDialogue()
                        .npc(DialogueExpression.CALM_TALK, "I am busy right now.",
                                "Speak with Kaqemeex at the stone circle if you seek work.")
                );
                return true;
            }

            if (getStage() == 1) {
                player.start(getSanfewDialogue()
                        .npc(DialogueExpression.CALM_TALK, "I see you agreed to help Sanfew.")
                        .npc(DialogueExpression.CALM_TALK,
                                "I request raw rat meat, raw bear meat, raw beef and raw chicken,",
                                "to be dipped in the Cauldron of Thunder in the Taverley dungeon.")
                        .exit(p -> incrementStage())
                );
                return true;
            }

            if (getStage() == 2) {
                player.start(getSanfewDialogue()
                        .npc(DialogueExpression.CALM_TALK,
                                "Dip the raw rat meat, raw bear meat, raw beef and raw chicken",
                                "in the Cauldron of Thunder in the Taverley dungeon.")
                );
                return true;
            }

            if (getStage() == 3) {
                if (!hasAllEnchantedMeats()) {
                    player.start(getSanfewDialogue()
                            .npc(DialogueExpression.CALM_TALK,
                                    "Bring me the enchanted rat meat, bear meat, beef and chicken",
                                    "from the Cauldron of Thunder.")
                    );
                    return true;
                }
                player.start(getSanfewDialogue()
                        .npc(DialogueExpression.HAPPY, "Great! Return to Kaqemeex to let him know!")
                        .exit(p -> {
                            removeEnchantedMeats();
                            incrementStage();
                        })
                );
                return true;
            }

            if (getStage() == 4) {
                player.start(getSanfewDialogue()
                        .npc(DialogueExpression.HAPPY, "Go and speak with Kaqemeex.",
                                "He will be pleased with your work.")
                );
                return true;
            }

            if (isQuestCompleted()) {
                player.start(getSanfewDialogue()
                        .npc(DialogueExpression.HAPPY, "Thank you for helping purify the stone circle.")
                );
                return true;
            }
        }

        return false;
    }

    private final Consumer<Player> acceptQuest = p -> {
        p.getPA().closeAllWindows();
        incrementStage();
        p.start(getKaqemeexDialogue()
                .npc(DialogueExpression.HAPPY, "Speak with Sanfew in Taverley.",
                        "He will explain what needs to be done.")
        );
    };

    @Override
    public boolean handleItemonObject(int itemId, int objectId) {
        if (objectId != CAULDRON_OF_THUNDER) {
            return false;
        }

        if (getStage() != 2) {
            player.sendMessage("Nothing interesting happens.");
            return true;
        }

        int enchantedId = getEnchantedMeatId(itemId);
        if (enchantedId == -1) {
            player.sendMessage("You should dip raw rat meat, raw bear meat, raw beef or raw chicken in the cauldron.");
            return true;
        }

        if (!player.getItems().playerHasItem(itemId, 1)) {
            return true;
        }

        if (player.getItems().playerHasItem(enchantedId, 1)) {
            player.sendMessage("You have already enchanted that meat.");
            return true;
        }

        player.getItems().deleteItem(itemId, 1);
        player.getItems().addItem(enchantedId, 1);
        player.sendMessage("You dip the " + ItemAssistant.getItemName(itemId).toLowerCase()
                + " into the Cauldron of Thunder and it becomes enchanted.");

        if (hasAllEnchantedMeats()) {
            incrementStage();
            player.sendMessage("You have enchanted all four meats. Return to Sanfew.");
        }
        return true;
    }

    private int getEnchantedMeatId(int itemId) {
        switch (itemId) {
            case RAW_BEAR_MEAT: // 2136
                return ENCHANTED_BEAR; // 524
            case RAW_CHICKEN: // 2138
                return ENCHANTED_CHICKEN; // 525
            case RAW_RAT_MEAT: // 2134
                return ENCHANTED_RAT; // 523
            case RAW_BEEF: // 2132
                return ENCHANTED_BEEF; // 522
            default:
                return -1;
        }
    }

    private boolean hasAllEnchantedMeats() {
        return player.getItems().playerHasItem(ENCHANTED_BEEF, 1)
                && player.getItems().playerHasItem(ENCHANTED_RAT, 1)
                && player.getItems().playerHasItem(ENCHANTED_BEAR, 1)
                && player.getItems().playerHasItem(ENCHANTED_CHICKEN, 1);
    }

    private void removeEnchantedMeats() {
        player.getItems().deleteItem(ENCHANTED_BEEF, 1);
        player.getItems().deleteItem(ENCHANTED_RAT, 1);
        player.getItems().deleteItem(ENCHANTED_BEAR, 1);
        player.getItems().deleteItem(ENCHANTED_CHICKEN, 1);
    }

    private void openPostQuestDialogue() {
        player.start(getKaqemeexDialogue()
                .player("Hello there.")
                .npc(DialogueExpression.HAPPY, "Hello again. How is the Herblore going?")
                .option(buildPostQuestOptions())
        );
    }

    private DialogueOption[] buildPostQuestOptions() {
        boolean has99Herblore = has99Herblore();
        if (has99Herblore) {
            return new DialogueOption[]{
                    new DialogueOption("Very well, thank you.", this::replyVeryWell),
                    new DialogueOption("Can you explain the fundamentals again?", this::replyFundamentals),
                    new DialogueOption("May I buy a Herblore skillcape, please?", this::replyBuySkillcape)
            };
        }
        return new DialogueOption[]{
                new DialogueOption("Very well, thank you.", this::replyVeryWell),
                new DialogueOption("I need more practice at it...", this::replyNeedPractice),
                new DialogueOption("Can you explain the fundamentals again?", this::replyFundamentals),
                new DialogueOption("What must I do to wear a Herblore skillcape?", this::replySkillcapeRequirements)
        };
    }

    private void replyVeryWell(Player p) {
        p.start(getKaqemeexDialogue()
                .player("Very well, thank you.")
                .npc(DialogueExpression.HAPPY, "That is good to hear.")
        );
    }

    private void replyNeedPractice(Player p) {
        p.start(getKaqemeexDialogue()
                .player("I need more practice at it...")
                .npc(DialogueExpression.CALM_TALK, "Persistence is key to success.")
        );
    }

    private void replyFundamentals(Player p) {
        p.start(getKaqemeexDialogue()
                .player("Can you explain the fundamentals again?")
                .npc(DialogueExpression.CALM_TALK, "Indeed I will...")
                .npc(DialogueExpression.CALM_TALK,
                        "Herblore is the skill of working with herbs and other",
                        "ingredients, to make useful potions and poison.")
                .npc(DialogueExpression.CALM_TALK,
                        "First you will need a vial, which can be found or",
                        "made with the crafting skill.")
                .npc(DialogueExpression.CALM_TALK,
                        "Then you must gather the herbs needed to make the",
                        "potion you want.")
                .npc(DialogueExpression.CALM_TALK,
                        "You must fill your vial with water and add the",
                        "ingredients you need. There are normally 2",
                        "ingredients to each type of potion.")
                .npc(DialogueExpression.CALM_TALK,
                        "Bear in mind, you must first clean each herb before",
                        "you can use it.")
                .npc(DialogueExpression.CALM_TALK,
                        "You may also have to grind some ingredients before",
                        "you can use them. You will need a pestle and mortar",
                        "in order to do this.")
                .npc(DialogueExpression.CALM_TALK,
                        "Herbs can be found on the ground, and are also",
                        "dropped by some monsters when you kill them.")
                .npc(DialogueExpression.CALM_TALK,
                        "Let's try an example Attack potion: The first",
                        "ingredient is Guam leaf; the next is Eye of Newt.")
                .npc(DialogueExpression.CALM_TALK,
                        "Mix these in your water-filled vial, and you will",
                        "produce an Attack potion. Drink this potion to",
                        "increase your Attack level.")
                .npc(DialogueExpression.CALM_TALK,
                        "Different potions also require different Herblore",
                        "levels before you can make them.")
                .npc(DialogueExpression.HAPPY,
                        "Good luck with your Herblore practices, and a good",
                        "day to you.")
                .player("Thanks for your help.")
        );
    }

    private void replySkillcapeRequirements(Player p) {
        p.start(getKaqemeexDialogue()
                .player("What must I do to wear a Herblore skillcape?")
                .npc(DialogueExpression.CALM_TALK,
                        "To earn the right to wear any skillcape you need to",
                        "have mastered that skill to the highest level possible",
                        "and it is no different for Herblore.")
                .npc(DialogueExpression.CALM_TALK,
                        "With the cape equipped the Nardah Herbalist will",
                        "create unfinished potions for you and you may search",
                        "the cape for a pestle and mortar. When you have",
                        "achieved a level of 99, come back and talk to me again.")
        );
    }

    private void replyBuySkillcape(Player p) {
        if (!hasInventorySpaceForSkillcapePurchase(p)) {
            p.start(getKaqemeexDialogue()
                    .player("May I buy a Herblore skillcape, please?")
                    .npc(DialogueExpression.CALM_TALK,
                            "Unfortunately all Skillcapes are only available with a",
                            "free hood; it's part of a skill promotion deal - buy",
                            "one get one free, you know. So you'll need to free",
                            "up some inventory space before I can sell you one.")
            );
            return;
        }

        if (!p.getItems().playerHasItem(995, HERBLORE_CAPE_COST)) {
            p.start(getKaqemeexDialogue()
                    .player("May I buy a Herblore skillcape, please?")
                    .npc(DialogueExpression.CALM_TALK,
                            "Most certainly, but I must ask for a donation of",
                            "99,000 coins to cover the expense of the cape.")
            );
            return;
        }

        p.start(getKaqemeexDialogue()
                .player("May I buy a Herblore skillcape, please?")
                .npc(DialogueExpression.HAPPY,
                        "Most certainly; the Nardah Herbalist will recognize",
                        "this cape and create unfinished potions for you and",
                        "it may be searched for a pestle and mortar.")
                .npc(DialogueExpression.CALM_TALK,
                        "It has been a pleasure to watch you grow as a",
                        "herbalist. I am privileged to have been instrumental",
                        "in your learning, but I must ask for a donation of",
                        "99,000 coins to cover the expense of the cape.")
                .option(
                        new DialogueOption("I'm afraid that's too much money for me.", this::replyCantAffordCape),
                        new DialogueOption("Okay, here's 99,000 coins.", this::completeSkillcapePurchase)
                )
        );
    }

    private void replyCantAffordCape(Player p) {
        p.start(getKaqemeexDialogue()
                .player("I'm afraid that's too much money for me.")
                .npc(DialogueExpression.CALM_TALK,
                        "Not at all; there are many other adventurers who",
                        "would love the opportunity to purchase such a",
                        "prestigious item. You can find me here if you change",
                        "your mind.")
        );
    }

    private void completeSkillcapePurchase(Player p) {
        if (!p.getItems().playerHasItem(995, HERBLORE_CAPE_COST)) {
            p.start(getKaqemeexDialogue()
                    .npc(DialogueExpression.CALM_TALK,
                            "Most certainly, but I must ask for a donation of",
                            "99,000 coins to cover the expense of the cape.")
            );
            return;
        }

        if (!hasInventorySpaceForSkillcapePurchase(p)) {
            p.start(getKaqemeexDialogue()
                    .npc(DialogueExpression.CALM_TALK,
                            "Unfortunately all Skillcapes are only available with a",
                            "free hood; it's part of a skill promotion deal - buy",
                            "one get one free, you know. So you'll need to free",
                            "up some inventory space before I can sell you one.")
            );
            return;
        }

        int capeId = getHerbloreCapeReward(p);
        p.getItems().deleteItem(995, p.getItems().getInventoryItemSlot(995), HERBLORE_CAPE_COST);
        p.getItems().addItem(capeId, 1);
        p.getItems().addItem(HERBLORE_CAPE_HOOD, 1);

        p.start(getKaqemeexDialogue()
                .player("Okay, here's 99,000 coins.")
                .npc(DialogueExpression.HAPPY, "Good luck to you, " + p.getDisplayName() + ".")
        );
    }

    private boolean has99Herblore() {
        return player.getLevelForXP(player.playerXP[Skill.HERBLORE.getId()]) >= 99;
    }

    private int getHerbloreCapeReward(Player p) {
        return countSkillsAt99(p) > 1 ? HERBLORE_CAPE_TRIMMED : HERBLORE_CAPE_UNTRIMMED;
    }

    private int countSkillsAt99(Player p) {
        int count = 0;
        for (int i = 0; i < p.playerXP.length; i++) {
            if (p.getLevelForXP(p.playerXP[i]) >= 99) {
                count++;
            }
        }
        return count;
    }

    private boolean hasInventorySpaceForSkillcapePurchase(Player p) {
        int freeSlots = p.getItems().freeSlots();
        if (p.getItems().getItemAmount(995) == HERBLORE_CAPE_COST) {
            freeSlots++;
        }
        return freeSlots >= 2;
    }

    private DialogueBuilder getKaqemeexDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(KAQEMEEX);
        return builder;
    }

    private DialogueBuilder getSanfewDialogue() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(SANFEW);
        return builder;
    }
}
