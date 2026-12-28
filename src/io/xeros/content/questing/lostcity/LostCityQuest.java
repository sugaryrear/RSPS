package io.xeros.content.questing.lostcity;

import java.util.List;
import java.util.function.Consumer;

import com.google.common.collect.Lists;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.woodcutting.Hatchet;
import io.xeros.model.Items;
import io.xeros.model.ObjectId;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Player;

import static io.xeros.model.Npcs.JUKAT;
import static io.xeros.model.Npcs.ARCHER;
import static io.xeros.model.Npcs.CAVE_MONK;
import static io.xeros.model.Npcs.MONK_8;
import static io.xeros.model.Npcs.SHAMUS;
import static io.xeros.model.Npcs.TREE_SPIRIT;
import static io.xeros.model.Npcs.WARRIOR;
import static io.xeros.model.Npcs.WIZARD;

public class LostCityQuest extends Quest {

    private static final int DRAMEN_TREE = ObjectId.DRAMEN_TREE; // 1292
    private static final int ZANARIS_DOOR = ObjectId.DOOR_2406; // 2406
    private static final int SHAMUS_TREE = ObjectId.TREE_2409; // 2409
    private static final int AUTOCOMPLETE_COST = 100_000;
    private static final int TREE_SPIRIT_MAX_HIT = 20;
    private static final int WOODCUTTING_REQUIRED = 36;
    private static final int CRAFTING_REQUIRED = 31;
    private static final int COMPLETION_XP = 1500;
    /** 100 cycles ~= 1 minute */
    private static final int SHAMUS_DESPAWN_TICKS = 100;
    private boolean paidCompletion;

    public LostCityQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Lost City";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return List.of(new SkillLevel(Skill.CRAFTING, CRAFTING_REQUIRED),
                new SkillLevel(Skill.WOODCUTTING, WOODCUTTING_REQUIRED));
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = Lists.newArrayList();
        switch (stage) {
            case 0:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I can start this quest by speaking to the @dre@Warrior@bla@");
                lines.add("camped near the @dre@Lumbridge Swamp@bla@.");
                lines.add("To finish, I need 31 Crafting and 36 Woodcutting.");
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I agreed to help the Warrior find Zanaris</str>");
                lines.add("I need to find the @dre@leprechaun@bla@ nearby and ask him");
                lines.add("about Zanaris. Try searching the trees...");
                break;
            case 2:
            case 3:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>Shamus told me Zanaris is inside a magic shed</str>");
                lines.add("I need a @dre@Dramen staff@bla@ crafted from a branch of the");
                lines.add("@dre@Dramen tree@bla@ in the dungeon on @dre@Entrana@bla@.");
                lines.add("I should chop the tree, but it may be guarded...");
                break;
            case 4:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I defeated the Tree spirit</str>");
                if (player.getItems().playerHasItem(Items.DRAMEN_BRANCH)) {
                    lines.add("Carve the branch into a staff with a knife.");
                } else {
                    lines.add("Cut a branch from the @dre@Dramen tree@bla@ on Entrana.");
                }
                break;
            case 5:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("<str=1>I crafted a Dramen staff</str>");
                lines.add("Wield the staff and open the shed door.");
                break;
            case 6:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I have found the Lost City of Zanaris!");
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return 6;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        if (paidCompletion) {
            return List.of("3 Quest Points", "Access to Zanaris");
        }
        return List.of("3 Quest Points", "1,500 Woodcutting XP",
                "1,500 Crafting XP", "Access to Zanaris");
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp += 3;
        if (!paidCompletion) {
            player.getPA().addSkillXPMultiplied(COMPLETION_XP, Skill.WOODCUTTING.getId(), true);
            player.getPA().addSkillXPMultiplied(COMPLETION_XP, Skill.CRAFTING.getId(), true);
        }
        player.updatePlayerPanel();
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1) {
            return false;
        }

        // Talk option on Jukat requires Lost City complete (trade is gated in NpcOptionTwo).
        if (npc.getNpcId() == JUKAT) {
            if (!isQuestCompleted()) {
                player.sendMessage("You must complete the Lost City quest before Jukat will talk to you.");
                return true;
            }
            return false;
        }

        if (npc.getNpcId() == WARRIOR) {
            return handleWarrior();
        }

        if (npc.getNpcId() == SHAMUS) {
            return npc.spawnedBy != 0 && npc.spawnedBy != player.getIndex()
                    || handleShamus();
        }

        switch (npc.getNpcId()) {
            case ARCHER, MONK_8, WIZARD -> {
                talkToAdventurer(npc.getNpcId());
                return true;
            }
            case CAVE_MONK -> {
                player.start(dialogue(CAVE_MONK)
                        .npc("The dungeon below is dangerous.",
                                "The ladder only goes down. Make sure",
                                "you have a way out before climbing in."));
                return true;
            }
        }

        return false;
    }
    @Override
    public boolean handleItemClick(int itemId) {
        switch (itemId) {
            //THIS is how you make it so you need quest completed or something to wear an item for example
            //here you need lost city to wear dragon dagger/dragon longsword

            case Items.DRAGON_DAGGER, 1231,5680,5698,1305:
                if (!isQuestCompleted()) {
                    player.sendMessage("You must have completed @blu@"+getName()+"@bla@ to wear this item.");
                    return true;
                }
        }

        return false;
    }
    private boolean handleWarrior() {
        if (getStage() == 0) {
            player.start(getWarriorDialogue()
                    .npc("We've set up camp while we look for something.")
                    .option(
                            new DialogueOption("What are you looking for?", p -> p.start(getWarriorDialogue()
                                    .npc("Zanaris. It's a hidden city.")
                                    .option(new DialogueOption("How do you plan to find it?", ignored ->
                                                    offerQuestStart()),
                                            DialogueOption.nevermind()))),
                            new DialogueOption("Auto-complete for 100,000 coins", autocomplete),
                            DialogueOption.nevermind()));
            return true;
        }

        if (getStage() >= 1 && getStage() < getCompletionStage()) {
            player.start(getWarriorDialogue()
                    .npc(getStage() == 1 ? "Try searching the trees around our camp."
                            : "Shamus told you about a shed? Look east of here.")
            );
            return true;
        }

        if (isQuestCompleted()) {
            player.start(getWarriorDialogue()
                    .npc(DialogueExpression.HAPPY, "So you found Zanaris after all!", "Incredible work.")
            );
            return true;
        }

        return false;
    }

    private void offerQuestStart() {
        DialogueBuilder warrior = getWarriorDialogue()
                .npc("We think a leprechaun nearby knows the way.",
                        "We've had no luck getting him to talk.");
        if (player.getLevelForXP(player.playerXP[Skill.CRAFTING.getId()]) < CRAFTING_REQUIRED
                || player.getLevelForXP(player.playerXP[Skill.WOODCUTTING.getId()]) < WOODCUTTING_REQUIRED) {
            warrior.npc("You'll need 31 Crafting and 36 Woodcutting",
                    "before you can finish. You can start now.");
        }
        player.start(warrior.npc("Will you help us look?")
                .option(new DialogueOption("Yes, I'll help.", acceptQuest),
                        DialogueOption.nevermind()));
    }

    private void talkToAdventurer(int npcId) {
        String response = switch (npcId) {
            case ARCHER -> "I'm keeping watch while the others search.";
            case MONK_8 -> "We've heard stories of a hidden city.";
            default -> "The city may be hidden by magic.";
        };
        player.start(dialogue(npcId).npc(response)
                .npc(switch (getStage()) {
                    case 0 -> "Ask the Warrior if you want to know more.";
                    case 1 -> "Try looking for the leprechaun near camp.";
                    default -> "If Shamus told you about a shed, I'd try it.";
                }));
    }

    private boolean handleShamus() {
        if (getStage() == 0) {
            player.start(getShamusDialogue()
                    .npc(DialogueExpression.ANGER_1, "What do you want?")
            );
            return true;
        }

        if (getStage() <= 2) {
            player.start(getShamusDialogue()
                    .player("Umm, are you the leprechaun?")
                    .npc(DialogueExpression.CALM_TALK, "Maybe, what's it to ya?")
                    .option(
                            new DialogueOption("I am looking for Zanaris", lookingForZanaris),
                            new DialogueOption("Nevermind", p -> p.getPA().closeAllWindows())
                    )
            );
            return true;
        }

        if (getStage() >= 2 && !isQuestCompleted()) {
            player.start(getShamusDialogue()
                    .npc("Remember, you'll need a Dramen staff.",
                            "Cut a branch from the tree beneath Entrana,",
                            "then wield the staff at the shed door.")
            );
            return true;
        }

        if (isQuestCompleted()) {
            player.start(getShamusDialogue()
                    .npc(DialogueExpression.HAPPY, "So you found your way into Zanaris!", "Not bad for a human.")
            );
            return true;
        }

        return false;
    }

    private final Consumer<Player> acceptQuest = p -> {
        if (getStage() != 0) {
            return;
        }
        incrementStage();
        p.start(getWarriorDialogue()
                .npc("Search the trees around our camp.",
                        "The leprechaun must be hiding in one.")
        );
    };

    private final Consumer<Player> autocomplete = p -> {
        if (getStage() != 0) {
            return;
        }
        if (!p.getItems().playerHasItem(Items.COINS, AUTOCOMPLETE_COST)) {
            p.sendMessage("You need @blu@100,000@bla@ gold to complete this quest.");
            p.getPA().closeAllWindows();
        } else {
            p.getItems().deleteItem(Items.COINS, AUTOCOMPLETE_COST);
            paidCompletion = true;
            autocomplete();
            giveQuestCompletionRewards();
            paidCompletion = false;
        }
    };

    private final Consumer<Player> lookingForZanaris = p -> {
        p.start(getShamusDialogue()
                .player("I am looking for Zanaris, where can I find it?")
                .npc(DialogueExpression.HAPPY, "Well that's easy, it's inside a shed!")
                .player("Wait, a shed? How?")
                .npc(DialogueExpression.CALM_TALK,
                        "The shed only opens if you wield a Dramen staff.",
                        "Cut a branch from the tree beneath Entrana.",
                        "Then carve the branch with a knife.")
                .player("I will see what I can do..")
                .exit(plr -> {
                    if (getStage() == 1 || getStage() == 2) {
                        advanceStage(3);
                    }
                })
        );
    };

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        if (object.getId() == SHAMUS_TREE) {
            return handleShamusTreeClick(object);
        }

        if (object.getId() == DRAMEN_TREE) {
            return handleDramenTreeClick(object);
        }

        if (object.getId() == ZANARIS_DOOR) {
            return handleZanarisDoor();
        }

        return false;
    }

    private boolean handleShamusTreeClick(WorldObject object) {
        if (getStage() != 1 && getStage() != 2) {
            return false;
        }

        if (hasShamusSpawned()) {
            player.sendMessage("Shamus is already nearby.");
            return true;
        }

        NPC shamus = NPCSpawning.spawnNpc(player, SHAMUS, object.getX(), object.getY(),
                object.getHeight(), 0, 0, false, false);
        if (shamus == null) {
            player.sendMessage("Something went wrong trying to find Shamus.");
            return true;
        }

        player.sendMessage("You find a leprechaun in the tree!");
        shamus.forceChat("Hey! Yer big elephant! Don't go chucking your weight around on me!");

        CycleEventHandler.getSingleton().addEvent(shamus, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (shamus != null && !shamus.isDead()) {
                    shamus.unregister();
                }
                container.stop();
            }

            @Override
            public void onStopped() {
            }
        }, SHAMUS_DESPAWN_TICKS);

        return true;
    }

    private boolean handleDramenTreeClick(WorldObject object) {
        // Stage 3: spawn tree spirit (one per player).
        if (getStage() == 3) {
            if (player.playerLevel[Skill.WOODCUTTING.getId()] < WOODCUTTING_REQUIRED) {
                player.sendMessage("You need level 36 Woodcutting to chop this tree.");
                return true;
            }
            if (Hatchet.getBest(player) == null) {
                player.sendMessage("You need an axe you can use to chop this tree.");
                return true;
            }
            if (hasTreeSpiritSpawned()) {
                player.sendMessage("You are already fighting a Tree spirit!");
                return true;
            }

            NPC spirit = NPCSpawning.spawnNpc(player, TREE_SPIRIT, object.getX(), object.getY(),
                    object.getHeight(), 1, TREE_SPIRIT_MAX_HIT, true, true);
            if (spirit != null) {
                spirit.getBehaviour().setRespawn(false);
                player.sendMessage("A Tree spirit emerges from the Dramen tree!");
            }
            return true;
        }

        // Stage 4, 5, or 6 (completed) — allow normal woodcutting.
        if (getStage() == 4 || getStage() == 5 || getStage() >= getCompletionStage()) {
            return false;
        }

        // Not on the quest, or wrong stage — block chopping entirely.
        player.sendMessage("You can't chop down this tree.");
        return true;
    }

    private boolean handleZanarisDoor() {
        if (getStage() < 5) {
            player.sendMessage("Nothing interesting happens.");
            return true;
        }

        if (player.playerEquipment[Player.playerWeapon] != Items.DRAMEN_STAFF) {
            player.sendMessage("You must wield a Dramen staff to open the shed.");
            return true;
        }

        player.getPA().movePlayer(2452, 4474, 0);

        if (getStage() == 5 && player.getTeleportToX() == 2452 && player.getTeleportToY() == 4474) {
            incrementStage();
            giveQuestCompletionRewards();
        }
        return true;
    }

    private boolean hasShamusSpawned() {
        for (int i = 0; i < NPCHandler.npcs.length; i++) {
            NPC npc = NPCHandler.npcs[i];
            if (npc != null && !npc.isDead() && npc.getNpcId() == SHAMUS
                    && npc.spawnedBy == player.getIndex()) {
                return true;
            }
        }
        return false;
    }

    private boolean hasTreeSpiritSpawned() {
        for (int i = 0; i < NPCHandler.npcs.length; i++) {
            NPC npc = NPCHandler.npcs[i];
            if (npc != null && !npc.isDead() && npc.getNpcId() == TREE_SPIRIT
                    && npc.spawnedBy == player.getIndex()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void handleNpcKilled(NPC npc) {
        if (npc.getNpcId() == TREE_SPIRIT && getStage() == 3
                && npc.spawnedBy != 0 && npc.spawnedBy == player.getIndex()) {
            player.sendMessage("You have defeated the Tree spirit. You can now chop the Dramen tree.");
            incrementStage(); // 3 -> 4
        }
    }

    /**
     * Called after crafting a Dramen staff from a Dramen branch.
     * Advances stage 4 -> 5 when appropriate.
     */
    public void onDramenStaffCrafted() {
        if (getStage() == 4) {
            incrementStage();
            player.sendMessage("You should try the shed door near the Warrior's camp.");
        }
    }

    public static boolean hasCompletedLostCity(Player player) {
        for (Quest quest : player.getQuesting().getQuestList()) {
            if (quest instanceof LostCityQuest) {
                return quest.isQuestCompleted();
            }
        }
        return false;
    }

    private DialogueBuilder getWarriorDialogue() {
        return dialogue(WARRIOR);
    }

    private DialogueBuilder getShamusDialogue() {
        return dialogue(SHAMUS);
    }

    private DialogueBuilder dialogue(int npcId) {
        return new DialogueBuilder(player).setNpcId(npcId);
    }
}
