package io.xeros.content.questing.vampireslayer;

import com.google.common.collect.Lists;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.List;

/** Vampire Slayer quest progression and Draynor Manor encounter. */
public class VampireSlayerQuest extends Quest {

    private static final int MORGAN = Npcs.MORGAN;
    private static final int DR_HARLOW = Npcs.DR_HARLOW;
    private static final int BARTENDER = Npcs.BARTENDER_4;
    private static final int COUNT_DRAYNOR = Npcs.COUNT_DRAYNOR;
    private static final int COFFIN = 46_327;

    private static final int STAGE_STARTED = 1;
    private static final int STAGE_HARLOW_CONTACTED = 2;
    private static final int STAGE_READY_TO_FIGHT = 3;
    private static final int STAGE_COMPLETE = 4;

    private VampireSlayerCountNPC countDraynor;

    public VampireSlayerQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Vampyre Slayer";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return Lists.newArrayList();
    }

    @Override
    public List<String> getJournalText(int stage) {
        return switch (stage) {
            case STAGE_STARTED -> Lists.newArrayList(
                    "",
                    "",
                    "",
                    "Morgan told me that Draynor Village is being terrorised by a vampire.",
                    "I should speak to Dr Harlow at the Blue Moon Inn in Varrock.");
            case STAGE_HARLOW_CONTACTED -> Lists.newArrayList(
                    "",
                    "",
                    "",
                    "Dr Harlow will help me, but first he wants a beer.",
                    "I should bring him one at the Blue Moon Inn.");
            case STAGE_READY_TO_FIGHT -> Lists.newArrayList(
                    "",
                    "",
                    "",
                    "Dr Harlow gave me a stake and explained how to use it.",
                    "I need a hammer and stake to kill Count Draynor.",
                    "Garlic should weaken the vampire.",
                    "I should search Morgan's cupboard if I need garlic.",
                    "Count Draynor is in the basement of Draynor Manor.");
            case STAGE_COMPLETE -> Lists.newArrayList(
                    "",
                    "",
                    "",
                    "I defeated Count Draynor and saved Draynor Village!");
            default -> Lists.newArrayList(
                    "",
                    "",
                    "",
                    "I can start this quest by speaking to Morgan",
                    "in Draynor Village.");
        };
    }

    @Override
    public int getCompletionStage() {
        return STAGE_COMPLETE;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList("3 Quest Points", "4,825 Attack XP");
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp += 3;
        player.getPA().addSkillXPMultiplied(4_825, Skill.ATTACK.getId(), true);
        player.updatePlayerPanel();
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1) {
            return false;
        }

        if (npc.getNpcId() == MORGAN) {
            handleMorgan();
            return true;
        }
        if (npc.getNpcId() == DR_HARLOW) {
            handleDrHarlow();
            return true;
        }
        if (npc.getNpcId() == BARTENDER && getStage() == STAGE_HARLOW_CONTACTED) {
            handleBartender();
            return true;
        }
        return false;
    }

    private void handleBartender() {
        if (player.getItems().playerHasItem(Items.BEER, 1)) {
            player.start(new DialogueBuilder(player).setNpcId(BARTENDER)
                    .npc("You already have a beer for Dr Harlow."));
            return;
        }

        player.start(new DialogueBuilder(player).setNpcId(BARTENDER)
                .npc("What can I get you?")
                .option("Select an option:",
                        new DialogueOption("Buy a beer for 2 coins.", p -> buyBeer(p)),
                        new DialogueOption("Nothing, thanks.", p -> p.getPA().closeAllWindows())));
    }

    private void buyBeer(Player p) {
        if (!p.getItems().playerHasItem(Items.COINS, 2)) {
            p.sendMessage("You need 2 coins to buy a beer.");
            p.getPA().closeAllWindows();
            return;
        }
        if (p.getItems().freeSlots() == 0) {
            p.sendMessage("You need an empty inventory slot to buy a beer.");
            p.getPA().closeAllWindows();
            return;
        }

        p.getItems().deleteItem(Items.COINS, 2);
        p.getItems().addItem(Items.BEER, 1);
        p.sendMessage("You buy a beer for 2 coins.");
        p.getPA().closeAllWindows();
    }

    private void handleMorgan() {
        if (getStage() == 0) {
            player.start(morganDialogue()
                    .npc("Please, please help us, bold adventurer!")
                    .player("What's the problem?")
                    .npc("Our little village has been dreadfully ravaged by an evil",
                            "vampire! He lives in the basement of the manor to the",
                            "north. We need someone to get rid of him once and for all!")
                    .option("Select an option:",
                            new DialogueOption("No, vampires are scary!", p -> p.start(morganDialogue()
                                    .player("No, vampires are scary!"))),
                            new DialogueOption("Ok, I'm up for an adventure.", p -> startMorganReferral(p, false)),
                            new DialogueOption("Have you got any tips on killing the vampire?", p -> startMorganReferral(p, true))));
            return;
        }

        if (isQuestCompleted()) {
            player.start(morganDialogue()
                    .player("I have slain the foul creature!")
                    .npc("Thank you, thank you! You will always be a hero in our village!"));
            return;
        }

        player.start(morganDialogue()
                .npc("How are you doing with the quest?")
                .player("I'm still working on it.")
                .npc("Please hurry! Every day we live in fear that we could be the vampire's next victim!"));
    }

    private void startMorganReferral(Player p, boolean askedForTips) {
        DialogueBuilder dialogue = new DialogueBuilder(p)
                .setNpcId(MORGAN)
                .player(askedForTips
                        ? "Have you got any tips on killing the vampire?"
                        : "Ok, I'm up for an adventure.")
                .npc("I think first you should seek help. I have a friend who",
                        "is a retired vampire hunter, his name is Dr Harlow. He",
                        "may be able to give you some tips. He can normally be",
                        "found in the Blue Moon Inn in Varrock.")
                .npc("He's a bit of an old soak these days. Mention his old",
                        "friend Morgan; I'm sure he wouldn't want me killed by a vampire.")
                .player("I'll look him up then.")
                .exit(plr -> {
                    if (getStage() == 0) {
                        incrementStage();
                    }
                });
        p.start(dialogue);
    }

    private void handleDrHarlow() {
        if (getStage() == 0) {
            player.start(harlowDialogue()
                    .npc("Buy me a drrink pleassh.")
                    .player("I should speak to Morgan first."));
            return;
        }

        if (getStage() == STAGE_STARTED) {
            player.start(harlowDialogue()
                    .npc("Buy me a drrink pleassh.")
                    .option("Select an option:",
                            new DialogueOption("No, you've had enough.", p -> p.start(harlowDialogue()
                                    .player("No, you've had enough."))),
                            new DialogueOption("Morgan needs your help!", p -> startHarlowRequest(p))));
            return;
        }

        if (getStage() == STAGE_HARLOW_CONTACTED) {
            if (!player.getItems().playerHasItem(Items.BEER, 1)) {
                player.start(harlowDialogue()
                        .npc("Buy me a beer... then I'll teach you what you need to know...")
                        .player("I'll just go and buy one."));
                return;
            }
            player.start(harlowDialogue()
                    .player("Here you go.")
                    .npc("Cheersh matey...")
                    .player("So tell me how to kill vampires then.")
                    .npc("Yesh, yesh. Vampires, I was very good at killing them once...")
                    .npc("Dr Harlow appears to sober up slightly.")
                    .npc("You're going to need a stake, otherwise he'll just regenerate.",
                            "I just happen to have one with me.")
                    .npc("You'll need a hammer as well to drive it in properly.",
                            "Your everyday general store hammer will do. One last thing:",
                            "vampires are somewhat weakened if they can smell garlic.")
                    .npc("Morgan always liked garlic. You should try his house.",
                            "Remember, a vampire is still a dangerous foe!")
                    .exit(p -> exchangeBeerForStake(p)));
            return;
        }

        if (getStage() == STAGE_READY_TO_FIGHT) {
            if (!player.getItems().playerHasItem(Items.STAKE, 1)) {
                if (!player.getItems().addItem(Items.STAKE, 1)) {
                    player.sendMessage("Make room in your inventory so Dr Harlow can give you a stake.");
                    return;
                }
                player.start(harlowDialogue()
                        .npc("You seem to have misplaced your stake. Here, take another one.")
                        .npc("You'll need a hammer to drive it in properly, and garlic can weaken vampires."));
            } else {
                player.start(harlowDialogue()
                        .npc("Remember, take a hammer and stake with you.",
                                "Garlic should weaken the vampire."));
            }
            return;
        }

        player.start(harlowDialogue().npc("Cheersh matey..."));
    }

    private void startHarlowRequest(Player p) {
        p.start(new DialogueBuilder(p)
                .setNpcId(DR_HARLOW)
                .player("Morgan needs your help!")
                .npc("Morgan you shhay...? What does he want?")
                .player("His village is being terrorised by a vampire! He told me",
                        "to ask you how I can stop it.")
                .npc("Buy me a beer... then I'll teach you what you need to know...")
                .player("But this is your friend Morgan we're talking about!")
                .npc("Buy ush a drink anyway...")
                .exit(plr -> {
                    if (getStage() == STAGE_STARTED) {
                        incrementStage();
                    }
                }));
    }

    private void exchangeBeerForStake(Player p) {
        if (getStage() != STAGE_HARLOW_CONTACTED || !p.getItems().playerHasItem(Items.BEER, 1)) {
            p.sendMessage("You need to have a beer to give to Dr Harlow.");
            return;
        }

        p.getItems().deleteItem2(Items.BEER, 1);
        incrementStage();
        if (!p.getItems().addItem(Items.STAKE, 1)) {
            p.getItems().addItemUnderAnyCircumstance(Items.STAKE, 1);
        }
        p.sendMessage("Dr Harlow hands you a stake.");
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        if (object.getId() != COFFIN) {
            return false;
        }

        if (isQuestCompleted()) {
            player.sendMessage("There's only a pillow in here.");
            return true;
        }
        if (getStage() != STAGE_READY_TO_FIGHT) {
            player.sendMessage("Nothing interesting happens.");
            return true;
        }
        if (!hasRequiredItems(player)) {
            player.sendMessage("You need a hammer and a stake with you to kill the vampire.");
            return true;
        }
        if (countDraynor != null && countDraynor.isRegistered() && !countDraynor.isDead()) {
            player.sendMessage("Count Draynor is already attacking you!");
            return true;
        }

        spawnCountDraynor(object);
        return true;
    }

    private void spawnCountDraynor(WorldObject coffin) {
        int slot = NPCHandler.findFreeSlot();
        if (slot < 0) {
            player.sendMessage("Count Draynor could not be summoned. Please try again.");
            return;
        }

        Position spawnPosition = new Position(player.getX(), player.getY(), player.heightLevel);
        countDraynor = new VampireSlayerCountNPC(slot, spawnPosition, player);
        countDraynor.absX = spawnPosition.getX();
        countDraynor.absY = spawnPosition.getY();
        countDraynor.makeX = spawnPosition.getX();
        countDraynor.makeY = spawnPosition.getY();
        countDraynor.heightLevel = coffin.getHeight();
        countDraynor.walkingType = 0;
        countDraynor.maxHit = 5;
        countDraynor.randomWalk = false;
        countDraynor.spawnedBy = player.getIndex();
        countDraynor.getBehaviour().setAggressive(true);
        countDraynor.getBehaviour().setRespawn(false);
        countDraynor.getBehaviour().setRespawnWhenPlayerOwned(false);
        countDraynor.getBehaviour().setWalkHome(false);
        countDraynor.getRegionProvider().addNpcClipping(countDraynor);
        NPCHandler.setNpcAtSlot(slot, countDraynor);
        countDraynor.facePlayer(player.getIndex());
        countDraynor.setPlayerAttackingIndex(player.getIndex());
        countDraynor.underAttack = true;
        player.underAttackByNpc = slot;
        player.underAttackByPlayer = slot;
        player.sendMessage("Count Draynor leaps out of the coffin and attacks!");
    }

    @Override
    public void handleNpcKilled(NPC npc) {
        if (getStage() != STAGE_READY_TO_FIGHT || npc != countDraynor) {
            return;
        }

        countDraynor = null;
        if (!hasRequiredItems(player)) {
            player.sendMessage("You need a hammer and stake to finish Count Draynor.");
            return;
        }

        player.getItems().deleteItem2(Items.STAKE, 1);
        incrementStage();
        giveQuestCompletionRewards();
        player.sendMessage("You hammer the stake into Count Draynor's chest!");
    }

    private static boolean hasRequiredItems(Player player) {
        return player.getItems().playerHasItem(Items.HAMMER, 1)
                && player.getItems().playerHasItem(Items.STAKE, 1);
    }

    private DialogueBuilder morganDialogue() {
        return new DialogueBuilder(player).setNpcId(MORGAN);
    }

    private DialogueBuilder harlowDialogue() {
        return new DialogueBuilder(player).setNpcId(DR_HARLOW);
    }
}
