package io.xeros.content.questing.restlessghost;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import com.google.common.collect.Lists;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;

/**
 * The Restless Ghost quest.
 *
 * Stages:
 * 0 - not started
 * 1 - speak to Father Urhney
 * 2 - received Ghostspeak amulet; speak to the ghost
 * 3 - retrieve the ghost's skull
 * 4 - skull obtained; place it in the coffin
 * 5 - complete
 */
public class RestlessGhostQuest extends Quest {

    private static final int AUTOCOMPLETE_DONATOR_POINTS = 5;
    private static final int COFFIN_CLOSED = 2145;
    private static final int COFFIN_OPEN = 15061;
    private static final int COFFIN_REMAINS = 15052;
    private static final int COFFIN_COMPLETE = 15053;
    private static final int ALTAR_WITH_SKULL = 15050;
    private static final int ALTAR_WITHOUT_SKULL = 15051;
    private static final int OPEN_ANIM = 536;
    private static final int CLOSE_ANIM = 535;
    private static final int GHOST_DESPAWN_TICKS = 100;
    private static final int SKELETON_MAX_HIT = 3;
    private static final int SKELETON_DESPAWN_DISTANCE = 16;

    private static final int[] GHOSTSPEAK_AMULETS = {
            Items.GHOSTSPEAK_AMULET,
            Items.GHOSTSPEAK_AMULET_2,
            Items.GHOSTSPEAK_AMULET_3,
            Items.GHOSTSPEAK_AMULET_4
    };

    public RestlessGhostQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "The Restless Ghost";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return Lists.newArrayList();
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = Lists.newArrayList();
        lines.add("");
        lines.add("");
        lines.add("");
        switch (stage) {
            case 0:
                lines.add("I can start this quest by speaking to @dre@Father Aereck@bla@ in the");
                lines.add("@dre@church@bla@ next to @dre@Lumbridge Castle@bla@.");
                lines.add("I must be unafraid of a @dre@Level 13 Skeleton@bla@.");
                lines.addAll(getStartRequirementLines());
                break;
            case 1:
                lines.add("<str>Father Aereck asked me to help him deal with the Ghost in</str>");
                lines.add("<str>the graveyard next to the church.</str>");
                lines.add("I should find @dre@Father Urhney@bla@ who is an expert on @dre@ghosts@bla@.");
                lines.add("He lives in a @dre@shack@bla@ in @dre@Lumbridge Swamp@bla@.");
                break;
            case 2:
                lines.add("<str>Father Aereck asked me to help him deal with the Ghost in</str>");
                lines.add("<str>the graveyard next to the church.</str>");
                lines.add("<str>I should find Father Urhney who is an expert on ghosts.</str>");
                lines.add("<str>He lives in a shack in Lumbridge Swamp.</str>");
                lines.add("I should talk to the @dre@Ghost@bla@ to find out why it is haunting the");
                lines.add("@dre@graveyard crypt@bla@.");
                break;
            case 3:
                lines.add("<str>Father Aereck asked me to help him deal with the Ghost in</str>");
                lines.add("<str>the graveyard next to the church.</str>");
                lines.add("<str>I found Father Urhney in the swamp south of Lumbridge. He</str>");
                lines.add("<str>gave me an Amulet of Ghostspeak to talk to the ghost.</str>");
                lines.add("<str>I spoke to the Ghost and he told me he could not rest in</str>");
                lines.add("<str>peace because an evil wizard had stolen his skull.</str>");
                lines.add("I should go and search the @dre@Wizard's Tower South West of@bla@");
                lines.add("@dre@Lumbridge@bla@ for the @dre@Ghost's Skull@bla@.");
                break;
            case 4:
                lines.add("<str>Father Aereck asked me to help him deal with the Ghost in</str>");
                lines.add("<str>the graveyard next to the church.</str>");
                lines.add("<str>I found Father Urhney in the swamp south of Lumbridge. He</str>");
                lines.add("<str>gave me an Amulet of Ghostspeak to talk to the ghost.</str>");
                lines.add("<str>I spoke to the Ghost and he told me he could not rest in</str>");
                lines.add("<str>peace because an evil wizard had stolen his skull.</str>");
                lines.add("<str>I found the Ghost's Skull in the basement of the Wizards'</str>");
                lines.add("<str>Tower. It was guarded by a skeleton, but I took it anyways.</str>");
                lines.add("I should take the @dre@Skull@bla@ back to the @dre@Ghost@bla@ so it can rest.");
                break;
            case 5:
            default:
                if (stage >= getCompletionStage()) {
                    lines.add("<str>Father Aereck asked me to help him deal with the Ghost in</str>");
                    lines.add("<str>the graveyard next to the church.</str>");
                    lines.add("<str>I found Father Urhney in the swamp south of Lumbridge. He</str>");
                    lines.add("<str>gave me an Amulet of Ghostspeak to talk to the ghost.</str>");
                    lines.add("<str>I spoke to the Ghost and he told me he could not rest in</str>");
                    lines.add("<str>peace because an evil wizard had stolen his skull.</str>");
                    lines.add("<str>I found the Ghost's Skull in the basement of the Wizards'</str>");
                    lines.add("<str>Tower. It was guarded by a skeleton, but I took it anyways.</str>");
                    lines.add("<str>I placed the Skull in the Ghost's coffin, and allowed it to</str>");
                    lines.add("<str>rest in peace once more, with gratitude for my help.</str>");
                    lines.add("@red@QUEST COMPLETE!");
                }
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return 5;
    }

    /**
     * Pre-update saves stored completion as stage 4. Stage 4 is now "skull obtained".
     * Completed accounts with no skull are migrated to 5 on login.
     */
    @Override
    public void setStage(int stage) {
        if (stage == 4 && !hasGhostSkull()) {
            super.setStage(getCompletionStage());
            return;
        }
        super.setStage(stage);
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList("1 Quest Point", "1,125 Prayer XP", "A Ghostspeak Amulet");
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp += 1;
        player.getPA().addSkillXPMultiplied(1125, Skill.PRAYER.getId(), true);
        if (!hasGhostspeakAnywhere() && player.getItems().freeSlots() > 0) {
            player.getItems().addItem(Items.GHOSTSPEAK_AMULET, 1);
        }
        player.updatePlayerPanel();
    }

    private boolean isWearingGhostspeak() {
        return player.getItems().isWearingAnyItem(GHOSTSPEAK_AMULETS);
    }

    private boolean hasGhostspeakAnywhere() {
        for (int id : GHOSTSPEAK_AMULETS) {
            if (player.getItems().playerHasItem(id)
                    || player.getItems().isWearingItem(id)
                    || player.getItems().bankContains(id)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasGhostSkull() {
        return player.getItems().playerHasItem(Items.GHOSTS_SKULL, 1)
                || player.getItems().isWearingItem(Items.GHOSTS_SKULL)
                || player.getItems().bankContains(Items.GHOSTS_SKULL);
    }

    private final Consumer<Player> autocompleteQuest = p -> {
        if (p.donatorPoints < AUTOCOMPLETE_DONATOR_POINTS) {
            p.sendMessage("You need @blu@" + AUTOCOMPLETE_DONATOR_POINTS
                    + "@bla@ donator points to complete this quest.");
            p.getPA().closeAllWindows();
            return;
        }
        p.donatorPoints -= AUTOCOMPLETE_DONATOR_POINTS;
        autocomplete();
        giveQuestCompletionRewards();
    };

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1) {
            return false;
        }

        switch (npc.getNpcId()) {
            case Npcs.FATHER_AERECK:
                handleFatherAereck();
                return true;
            case Npcs.FATHER_URHNEY:
                handleFatherUrhney();
                return true;
            case Npcs.RESTLESS_GHOST:
                handleRestlessGhost();
                return true;
            default:
                return false;
        }
    }

    private void handleFatherAereck() {
        int stage = getStage();
        if (stage == 1) {
            player.start(aereck()
                    .npc("Have you got rid of the ghost yet?")
                    .player("I can't find Father Urhney at the moment.")
                    .npc("Well, you can get to the swamp he lives in by going",
                            "south through the cemetery.")
                    .npc("You'll have to go right into the western depths of the",
                            "swamp, near the coastline. That is where his house is."));
            return;
        }
        if (stage == 2) {
            player.start(aereck()
                    .player("I had a talk with Father Urhney. He has given me this",
                            "funny amulet to talk to the ghost with.")
                    .npc("I always wondered what that amulet was... Well, I hope",
                            "it's useful. Tell me when you get rid of the ghost!"));
            return;
        }
        if (stage == 3) {
            player.start(aereck()
                    .player("I've found out that the ghost's corpse has lost its skull.",
                            "If I can find the skull, the ghost should leave.")
                    .npc("That WOULD explain it.")
                    .npc("Hmmmmm. Well, I haven't seen any skulls.")
                    .player("Yes, I think a warlock has stolen it.")
                    .npc("I hate warlocks.")
                    .npc("Ah well, good luck!"));
            return;
        }
        if (stage == 4) {
            player.start(aereck()
                    .player("I've finally found the ghost's skull!")
                    .npc("Great! Put it in the ghost's coffin and see what",
                            "happens!"));
            return;
        }

        player.start(aereck()
                .npc("Welcome to the church of holy Saradomin, my",
                        "friend! What can I do for you today?")
                .option("What would you like to say?", aereckGreetingOptions()));
    }

    private DialogueOption[] aereckGreetingOptions() {
        DialogueOption saradomin = new DialogueOption("Who's Saradomin?", p -> p.start(aereckSaradomin()));
        DialogueOption nicePlace = new DialogueOption("Nice place you've got here.", p -> p.start(aereck()
                .npc("It is, isn't it? It was built over two centuries ago.")));
        if (isQuestCompleted()) {
            return new DialogueOption[]{saradomin, nicePlace};
        }
        return new DialogueOption[]{
                saradomin,
                nicePlace,
                new DialogueOption("I'm looking for a quest.", p -> p.start(aereckQuestOffer()))
        };
    }

    private DialogueBuilder aereckQuestOffer() {
        return aereck()
                .player("I'm looking for a quest.")
                .npc("That's lucky, I need someone to do a quest for me.")
                .option(
                        new DialogueOption("Ok, let me help then.", p -> {
                            incrementStage();
                            p.start(aereck()
                                    .player("Ok, let me help then.")
                                    .npc("Thank you. The problem is, there is a ghost in the",
                                            "church graveyard. I would like you to get rid of it.")
                                    .npc("If you need any help, my friend Father Urhney is an",
                                            "expert on ghosts.")
                                    .npc("I believe he is currently living as a hermit in Lumbridge",
                                            "swamp. He has a little shack in the south-west of the",
                                            "swamps.")
                                    .npc("Exit the graveyard through the south gate to reach the",
                                            "swamp. I'm sure if you told him that I sent you he'd",
                                            "be willing to help.")
                                    .npc("My name is Father Aereck by the way. Pleased to",
                                            "meet you.")
                                    .player("Likewise.")
                                    .npc("Take care travelling through the swamps, I have heard",
                                            "they can be quite dangerous.")
                                    .player("I will, thanks."));
                        }),
                        new DialogueOption("Sorry, I don't have time right now.", p -> p.start(aereck()
                                .player("Sorry, I don't have time right now.")
                                .npc("Oh well. If you do have some spare time on your",
                                        "hands, come back and talk to me."))),
                        new DialogueOption("Autocomplete (5 donator points)", autocompleteQuest)
                );
    }

    private DialogueBuilder aereckSaradomin() {
        return aereck()
                .npc("Surely you have heard of our god, Saradomin?")
                .npc("He who created the forces of goodness and purity in this",
                        "world? I cannot believe your ignorance!")
                .npc("This is the god with more followers than any other ...at",
                        "least in this part of the world.")
                .npc("He who forged the world as we know it, along with his",
                        "brothers Guthix and Zamorak?")
                .option(
                        new DialogueOption("Oh, THAT Saradomin.", p -> p.start(aereck()
                                .npc("There is only one Saradomin.")
                                .player("Yeah. I, uh, thought you said something else."))),
                        new DialogueOption("Oh, sorry, I'm not from this world.", p -> p.start(aereck()
                                .npc("...")
                                .npc("That's...strange.")
                                .npc("I thought things not from this world were all, you know,",
                                        "slime and tentacles.")
                                .option(
                                        new DialogueOption("Not me.", pl -> pl.start(aereck()
                                                .npc("Well, I can see that. Still, there's something special about",
                                                        "you.")
                                                .player("Thanks, I think."))),
                                        new DialogueOption("I am! Do you like my disguise?", pl -> pl.start(aereck()
                                                .npc("Argh! Avaunt, foul creature from another dimension!",
                                                        "Avaunt! Begone in the name of Saradomin!")
                                                .player("Okay, okay, I was only joking!")))
                                )))
                );
    }

    private void handleFatherUrhney() {
        player.start(urhney()
                .npc(DialogueExpression.ANNOYED, "Go away! I'm meditating!")
                .option(urhneyOptions()));
    }

    private DialogueOption[] urhneyOptions() {
        DialogueOption friendly = new DialogueOption("Well, that's friendly.", p -> p.start(urhney()
                .player("Well, that's friendly.")
                .npc("I SAID go AWAY.")
                .player("Ok, ok... sheesh, what a grouch.")));
        DialogueOption repossess = new DialogueOption("I've come to repossess your house.", p -> p.start(urhneyRepossess()));

        if (getStage() == 0) {
            return new DialogueOption[]{friendly, repossess};
        }
        if (getStage() == 1) {
            return new DialogueOption[]{
                    friendly,
                    new DialogueOption("Father Aereck sent me to talk to you.", p -> p.start(urhneyGhostspeak())),
                    repossess
            };
        }
        return new DialogueOption[]{
                friendly,
                new DialogueOption("I've lost the Amulet of Ghostspeak.", p -> p.start(urhneyLostAmulet())),
                repossess
        };
    }

    private DialogueBuilder urhneyGhostspeak() {
        return urhney()
                .player("Father Aereck sent me to talk to you.")
                .npc(DialogueExpression.ANNOYED, "I suppose I'd better talk to you then. What problems",
                        "has he got himself into this time?")
                .player("He's got a ghost haunting his graveyard.")
                .npc(DialogueExpression.ANNOYED, "Oh, the silly fool.")
                .npc(DialogueExpression.ANNOYED, "I leave town for just five months, and ALREADY he",
                        "can't manage.")
                .npc(DialogueExpression.SAD, "(sigh)")
                .npc(DialogueExpression.ANNOYED, "Well, I can't go back and exorcise it. I vowed not to",
                        "leave this place. Until I had done a full two years of",
                        "prayer and meditation.")
                .npc("Tell you what I can do though; take this amulet.")
                .exit(p -> {
                    if (p.getItems().freeSlots() == 0) {
                        p.sendMessage("You don't have enough inventory space to accept this amulet.");
                        p.getPA().closeAllWindows();
                        return;
                    }
                    p.getItems().addItem(Items.GHOSTSPEAK_AMULET, 1);
                    incrementStage();
                    p.start(urhney()
                            .itemStatement(Items.GHOSTSPEAK_AMULET, "Father Urhney hands you an amulet.")
                            .npc("It is an Amulet of Ghostspeak.")
                            .npc("So called, because when you wear it you can speak to",
                                    "ghosts. A lot of ghosts are doomed to be ghosts because",
                                    "they have left some important task uncompleted.")
                            .npc("Maybe if you know what this task is, you can get rid of",
                                    "the ghost. I'm not making any guarantees mind you,",
                                    "but it is the best I can do right now.")
                            .player("Thank you. I'll give it a try!"));
                });
    }

    private DialogueBuilder urhneyLostAmulet() {
        DialogueBuilder start = urhney().player("I've lost the Amulet of Ghostspeak.");
        if (player.getItems().playerHasItem(Items.GHOSTSPEAK_AMULET)
                || player.getItems().isWearingAnyItem(GHOSTSPEAK_AMULETS)
                || hasInventoryGhostspeak()) {
            return start
                    .statement("Father Urhney sighs.")
                    .npc("What are you talking about? I can see you've got it",
                            "with you!");
        }
        if (player.getItems().bankContains(Items.GHOSTSPEAK_AMULET)
                || player.getItems().bankContains(Items.GHOSTSPEAK_AMULET_2)
                || player.getItems().bankContains(Items.GHOSTSPEAK_AMULET_3)
                || player.getItems().bankContains(Items.GHOSTSPEAK_AMULET_4)) {
            return start
                    .statement("Father Urhney sighs.")
                    .npc(DialogueExpression.ANNOYED, "You come here wasting my time... Has it even",
                            "occurred to you to look in your bank? Now GO",
                            "AWAY!");
        }
        return start
                .statement("Father Urhney sighs.")
                .npc(DialogueExpression.ANNOYED, "How careless can you get? Those things aren't easy to",
                        "come by you know! It's a good job I've got a spare.")
                .exit(p -> {
                    if (p.getItems().freeSlots() < 1) {
                        p.sendMessage("You don't have enough inventory space to accept this amulet.");
                        p.getPA().closeAllWindows();
                        return;
                    }
                    p.getItems().addItem(Items.GHOSTSPEAK_AMULET, 1);
                    p.start(urhney()
                            .itemStatement(Items.GHOSTSPEAK_AMULET, "Father Urhney hands you an amulet.")
                            .npc(DialogueExpression.ANNOYED, "Be more careful this time.")
                            .player("Ok, I'll try to be."));
                });
    }

    private boolean hasInventoryGhostspeak() {
        for (int id : GHOSTSPEAK_AMULETS) {
            if (player.getItems().playerHasItem(id)) {
                return true;
            }
        }
        return false;
    }

    private DialogueBuilder urhneyRepossess() {
        return urhney()
                .player("I've come to repossess your house.")
                .npc("Under what grounds???")
                .option(
                        new DialogueOption("Repeated failure on mortgage repayments.", p -> p.start(urhney()
                                .player("Repeated failure on mortgage repayments.")
                                .npc("What?")
                                .npc("I don't have a mortgage! I built this house.")
                                .player("Sorry. I must have got the wrong address. All the",
                                        "houses look the same around here.")
                                .npc("What? What houses? What ARE you talking about???")
                                .player("Never mind."))),
                        new DialogueOption("I don't know, I just wanted this house.", p -> p.start(urhney()
                                .player("I don't know. I just wanted this house...")
                                .npc("Oh... go away and stop wasting my time!")))
                );
    }

    private void handleRestlessGhost() {
        if (!isWearingGhostspeak()) {
            player.start(ghost()
                    .player("Hello ghost, how are you?")
                    .npc("Wooo wooo wooooo!")
                    .option(
                            new DialogueOption("Sorry, I don't speak ghost.", p -> p.start(ghostDontSpeak())),
                            new DialogueOption("Ooh... THAT'S interesting.", p -> p.start(ghostInteresting())),
                            new DialogueOption("Any hints where I can find some treasure?", p -> p.start(ghost()
                                    .player("Any hints where I can find some treasure?")
                                    .npc("Wooooooo woo! Wooooo woo wooooo woowoowoo wooo",
                                            "Woo woooo. Wooooo woo woo? Wooooooooooooooooooo!")
                                    .player("Sorry, I don't speak ghost.")
                                    .npc("Woo woo?")
                                    .player("Nope, still don't understand you.")
                                    .npc("WOOOOOOOOO!")
                                    .player("Never mind.")))
                    ));
            return;
        }

        if (getStage() == 2) {
            player.start(ghost()
                    .player("Hello ghost, how are you?")
                    .npc("Not very good actually.")
                    .player("What's the problem then?")
                    .npc("Did you just understand what I said???")
                    .player("Yep, now tell me what the problem is.")
                    .npc("WOW! This is INCREDIBLE! I didn't expect anyone",
                            "to ever understand me again!")
                    .player("Ok, Ok, I can understand you!")
                    .player("But have you any idea WHY you're doomed to be a",
                            "ghost?")
                    .npc("Well, to be honest... I'm not sure.")
                    .player("I've been told a certain task may need to be completed",
                            "so you can rest in peace.")
                    .npc("I should think it is probably because a warlock has come",
                            "along and stolen my skull. If you look inside my coffin",
                            "there, you'll find my corpse without a head on it.")
                    .player("Do you know where this warlock might be now?")
                    .npc("I think it was one of the warlocks who lives in the big",
                            "tower by the sea south-west from here.")
                    .player("Ok. I will try and get the skull back for you, then you",
                            "can rest in peace.")
                    .npc("Ooh, thank you. That would be such a great relief!")
                    .npc("It is so dull being a ghost...")
                    .exit(p -> incrementStage()));
            return;
        }

        if (getStage() == 3) {
            if (player.getItems().playerHasItem(Items.GHOSTS_SKULL, 1)) {
                player.start(ghost()
                        .player("Hello ghost, how are you?")
                        .npc("How are you doing finding my skull?")
                        .player("I have found it!")
                        .npc("Hurrah! Now I can stop being a ghost! You just need",
                                "to put it on my coffin there, and I will be free!"));
                return;
            }
            player.start(ghost()
                    .player("Hello ghost, how are you?")
                    .npc("How are you doing finding my skull?")
                    .player("Sorry, I can't find it at the moment.")
                    .npc("Ah well. Keep on looking.")
                    .npc("I'm pretty sure it's somewhere in the tower south-west",
                            "from here. There's a lot of levels to the tower, though. I",
                            "suppose it might take a little while to find."));
            return;
        }

        if (getStage() == 4) {
            player.start(ghost()
                    .player("Hello ghost, how are you?")
                    .npc("How are you doing finding my skull?")
                    .player("I have found it!")
                    .npc("Hurrah! Now I can stop being a ghost! You just need",
                            "to put it on my coffin there, and I will be free!"));
            return;
        }

        player.start(ghost()
                .player("Hello ghost, how are you?")
                .npc("Fine, thanks."));
    }

    private DialogueBuilder ghostDontSpeak() {
        return ghost()
                .player("Sorry, I don't speak ghost.")
                .npc("Woo woo?")
                .player("Nope, still don't understand you.")
                .npc("WOOOOOOOOO!")
                .player("Never mind.");
    }

    private DialogueBuilder ghostInteresting() {
        return ghost()
                .player("Ooh... THAT'S interesting.")
                .npc("Woo woooo. Woooooooooooooooooo!")
                .player("Did he really?")
                .npc("Woo.")
                .player("My brother had EXACTLY the same problem.")
                .npc("Woo Wooooo!")
                .npc("Wooooo Woo woo woo!")
                .player("Goodbye. Thanks for the chat.")
                .npc("Wooo wooo?");
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        switch (object.getId()) {
            case COFFIN_CLOSED:
                toggleCoffin(object, true);
                return true;
            case COFFIN_OPEN:
                if (option == 2) {
                    searchCoffin();
                    return true;
                }
                toggleCoffin(object, false);
                return true;
            case COFFIN_REMAINS:
                if (option == 1) {
                    searchCoffin();
                    return true;
                }
                toggleCoffin(object, false);
                return true;
            case COFFIN_COMPLETE:
                player.start(new DialogueBuilder(player).statement("There's a nice and complete skeleton in here!"));
                return true;
            case ALTAR_WITH_SKULL:
                return handleAltarClick(object, false);
            case ALTAR_WITHOUT_SKULL:
                return handleAltarClick(object, true);
            default:
                return false;
        }
    }

    private void searchCoffin() {
        if (isQuestCompleted()) {
            player.start(new DialogueBuilder(player).statement("There's a nice and complete skeleton in here!"));
            return;
        }
        player.sendMessage("You search the coffin and find some human remains.");
    }

    private void toggleCoffin(WorldObject object, boolean open) {
        int x = object.getX();
        int y = object.getY();
        int height = object.getHeight();
        int face = object.getFace();
        int type = object.getType();

        Optional<WorldObject> worldObject = player.getRegionProvider().get(x, y)
                .getWorldObject(object.getId(), x, y, height);
        if (worldObject.isPresent()) {
            face = worldObject.get().getFace();
            type = worldObject.get().getType();
        }

        player.startAnimation(open ? OPEN_ANIM : CLOSE_ANIM);
        int replacement = open ? COFFIN_OPEN : COFFIN_CLOSED;
        player.getPA().object(replacement, x, y, face, type, false, height);
        player.sendMessage("You " + (open ? "open" : "close") + " the coffin.");

        if (open && getStage() >= 1 && !isQuestCompleted()) {
            spawnRestlessGhost(object);
        }
    }

    private void spawnRestlessGhost(WorldObject object) {
        if (hasRestlessGhostSpawned()) {
            return;
        }

        NPC ghost = NPCSpawning.spawnNpc(player, Npcs.RESTLESS_GHOST, object.getX(), object.getY(),
                object.getHeight(), 0, 0, false, false);
        if (ghost == null) {
            return;
        }

        ghost.getBehaviour().setRespawn(false);
        ghost.getBehaviour().setAggressive(false);
        ghost.randomWalk = false;
        ghost.walkingType = 0;
        player.sendMessage("A ghost appears from the coffin!");

        CycleEventHandler.getSingleton().addEvent(ghost, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (ghost != null && !ghost.isDead()) {
                    ghost.unregister();
                }
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, GHOST_DESPAWN_TICKS);
    }

    private boolean handleAltarClick(WorldObject object, boolean emptyAltar) {
        if (getStage() != 3 && getStage() != 4) {
            player.sendMessage("You search the altar and find nothing.");
            return true;
        }

        if (isQuestCompleted()) {
            player.sendMessage("You have no need for the skull anymore.");
            return true;
        }

        if (player.getItems().playerHasItem(Items.GHOSTS_SKULL, 1)) {
            player.sendMessage("You already have the ghost's skull.");
            return true;
        }

        if (player.getItems().freeSlots() < 1) {
            player.sendMessage("You need at least one free inventory slot.");
            return true;
        }

        if (emptyAltar) {
            player.getItems().addItem(Items.GHOSTS_SKULL, 1);
            player.sendMessage("You find another skull.");
            if (getStage() == 3) {
                incrementStage();
            }
            return true;
        }

        int x = object.getX();
        int y = object.getY();
        int height = object.getHeight();
        int face = object.getFace();
        int type = object.getType();

        Optional<WorldObject> worldObject = player.getRegionProvider().get(x, y)
                .getWorldObject(ALTAR_WITH_SKULL, x, y, height);
        if (worldObject.isPresent()) {
            face = worldObject.get().getFace();
            type = worldObject.get().getType();
        }

        player.getItems().addItem(Items.GHOSTS_SKULL, 1);
        player.sendMessage("You take the skull from the altar.");
        player.getPA().object(ALTAR_WITHOUT_SKULL, x, y, face, type, false, height);
        if (getStage() == 3) {
            incrementStage();
        }

        player.sendMessage("The skeleton in the corner suddenly comes to life!");
        spawnQuestSkeleton(x, y, height);
        return true;
    }

    private void spawnQuestSkeleton(int x, int y, int height) {
        if (hasSkeletonSpawned()) {
            return;
        }

        int ownerIndex = player.getIndex();
        NPC skeleton = new NPC(Npcs.SKELETON_16, new Position(x, y, height)) {
            @Override
            public boolean canBeAttacked(Entity entity) {
                if (!(entity instanceof Player attacker) || spawnedBy != attacker.getIndex()) {
                    if (entity instanceof Player p) {
                        p.sendMessage("The skeleton isn't after you.");
                    }
                    return false;
                }
                return !isDead();
            }

            @Override
            public boolean canBeDamaged(Entity entity) {
                return entity instanceof Player attacker && spawnedBy == attacker.getIndex() && !isDead();
            }

            @Override
            public void process() {
                super.process();
                Player owner = PlayerHandler.getPlayerByIndex(spawnedBy);
                if (owner == null || owner.isDisconnected()
                        || getPosition().getDistance(owner.getPosition()) > SKELETON_DESPAWN_DISTANCE) {
                    unregister();
                }
            }
        };
        skeleton.spawnedBy = ownerIndex;
        skeleton.maxHit = SKELETON_MAX_HIT;
        skeleton.getBehaviour().setRespawn(false);
        skeleton.getBehaviour().setAggressive(true);
        skeleton.walkingType = 0;
        skeleton.underAttack = true;
        skeleton.setPlayerAttackingIndex(ownerIndex);
    }

    @Override
    public boolean handleItemonObject(int itemId, int objectId) {
        if (itemId != Items.GHOSTS_SKULL) {
            return false;
        }
        if (objectId != COFFIN_CLOSED && objectId != COFFIN_OPEN && objectId != COFFIN_REMAINS) {
            return false;
        }
        if (objectId == COFFIN_CLOSED) {
            player.start(new DialogueBuilder(player).statement("Maybe I should open it first."));
            return true;
        }
        if (getStage() != 4 && getStage() != 3) {
            player.sendMessage("Nothing interesting happens.");
            return true;
        }
        if (!player.getItems().playerHasItem(Items.GHOSTS_SKULL, 1)) {
            return true;
        }
        player.getItems().deleteItem(Items.GHOSTS_SKULL, 1);
        player.sendMessage("You put the skull in the coffin.");
        if (getStage() == 3) {
            incrementStage();
        }
        incrementStage();
        giveQuestCompletionRewards();
        return true;
    }

    private boolean hasRestlessGhostSpawned() {
        for (int i = 0; i < NPCHandler.npcs.length; i++) {
            NPC npc = NPCHandler.npcs[i];
            if (npc != null && !npc.isDead() && npc.getNpcId() == Npcs.RESTLESS_GHOST
                    && npc.spawnedBy == player.getIndex()) {
                return true;
            }
        }
        return false;
    }

    private boolean hasSkeletonSpawned() {
        for (int i = 0; i < NPCHandler.npcs.length; i++) {
            NPC npc = NPCHandler.npcs[i];
            if (npc != null && !npc.isDead() && npc.getNpcId() == Npcs.SKELETON_16
                    && npc.spawnedBy == player.getIndex()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean handleItemClick(int itemId) {
        return false;
    }

    @Override
    public void handleNpcKilled(NPC npc) {
    }

    private DialogueBuilder urhney() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.FATHER_URHNEY);
        return builder;
    }

    private DialogueBuilder ghost() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.RESTLESS_GHOST);
        return builder;
    }

    private DialogueBuilder aereck() {
        DialogueBuilder builder = new DialogueBuilder(player);
        builder.setNpcId(Npcs.FATHER_AERECK);
        return builder;
    }
}
