package io.xeros.content.questing.waterfall;

import io.xeros.Server;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.agility.AgilityHandler;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.SkillLevel;
import io.xeros.model.StillGraphic;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.ItemStats;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.GameItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static io.xeros.content.questing.waterfall.WaterfallTravel.at;

public final class WaterfallQuest extends Quest {
    private static final int STARTED = 1;
    private static final int SPOKEN_TO_HUDON = 2;
    private static final int READ_BOOK = 3;
    private static final int ENTERED_TOMB = 4;
    private static final int ENTERED_DUNGEON = 5;
    private static final int OPENED_BAXTORIAN_DOOR = 6;
    private static final int RAISED_CHALICE = 8;
    private static final int COMPLETE = 10;
    private static final int REWARD_XP = 13_750;

    private static final int BOOKCASE = 1989;
    private static final int GOLRIE_CRATE = 1990;
    private static final int TOMBSTONE = 1992;
    private static final int TOMB = 1993;
    private static final int TOMB_CHEST = 1994;
    // The crate containing the Baxtorian key uses object ID 1999.
    private static final int BAXTORIAN_CRATE = 1999;
    private static final int DUNGEON_EXIT = 2000;
    private static final int PILLAR = 2005;
    private static final int GLARIAL_STATUE = 2006;
    private static final int WATERFALL_DOOR = 2010;
    private static final int CHALICE = 2014;
    private static final int BARREL = 2022;

    private static final Position TOMB_LANDING = new Position(2555, 9844);
    private static final Position TOMB_SURFACE = new Position(2557, 3444);
    private static final Position DUNGEON_LANDING = new Position(2575, 9862);
    private static final Position RAISED_ROOM = new Position(2603, 9914);
    private static final Position LOWER_PASSAGE = new Position(2566, 9900);
    private static final Position VILLAGE_LADDER_TOP = new Position(2533, 3156);
    private static final Position VILLAGE_LADDER_BOTTOM = new Position(2533, 9556);

    private static final int ALL_RUNES = (1 << 18) - 1;
    private static final int TIED_TREE_ROPE = 1 << 18;
    private static final int MET_GERALD = 1 << 19;
    private static final int MET_HADLEY = 1 << 20;
    private static final int RECEIVED_PEBBLE = 1 << 21;
    private static final Set<Integer> RESTRICTED_SLOTS = Set.of(
            Player.playerHat, Player.playerCape, Player.playerWeapon, Player.playerChest,
            Player.playerShield, Player.playerLegs, Player.playerHands, Player.playerFeet, Player.playerArrows);

    private int progress;

    public WaterfallQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Waterfall Quest";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return List.of();
    }

    @Override
    public int getCompletionStage() {
        return COMPLETE;
    }

    @Override
    public List<String> getJournalText(int stage) {
        // Keep every journal line at 57 characters or fewer; longer text is cut off in the quest interface.
        List<String> entry = switch (stage) {
            case STARTED -> List.of("Almera asked me to check on Hudon.",
                    "I can board the log raft behind her house to reach him.");
            case SPOKEN_TO_HUDON -> List.of("Hudon wants to keep looking for treasure.",
                    "I can swim downstream to the tourist centre.",
                    "I should search the bookcase upstairs for a clue.");
            case READ_BOOK -> List.of("Glarial's pebble opens her tomb near the Fishing Guild.",
                    "I should look for Golrie beneath Tree Gnome Village.",
                    "His cell key is in a crate in the eastern room.");
            case ENTERED_TOMB -> List.of("I entered Glarial's tomb.",
                    "The west chest has an amulet; the south tomb has an urn.",
                    "A rope reaches the waterfall; her amulet opens it.");
            case ENTERED_DUNGEON -> List.of("I entered the waterfall dungeon wearing Glarial's amulet.",
                    "The eastern crate holds a key to the locked doors.");
            case OPENED_BAXTORIAN_DOOR -> List.of("I found the Chalice of Eternity above the pillar room.",
                    "Six pillars need air, water and earth runes.",
                    "Then I should place Glarial's amulet on her statue.");
            case RAISED_CHALICE -> List.of("Glarial's statue raised the floor to the chalice.",
                    "I should use Glarial's urn on it to offer her ashes.");
            case COMPLETE -> List.of("I offered Glarial's ashes and found Baxtorian's treasure.");
            default -> List.of("I can start by speaking to Almera in her house",
                    "north-east of Baxtorian Falls.");
        };
        List<String> lines = new ArrayList<>(List.of("", "", ""));
        lines.addAll(entry);
        return lines;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return List.of("1 Quest Point", "13,750 Attack XP", "13,750 Strength XP",
                "2 diamonds and 2 gold bars", "40 mithril seeds", "Access to the Waterfall Dungeon");
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp++;
        player.getPA().addSkillXPMultiplied(REWARD_XP, Skill.ATTACK.getId(), true);
        player.getPA().addSkillXPMultiplied(REWARD_XP, Skill.STRENGTH.getId(), true);
        giveReward(Items.DIAMOND, 2);
        giveReward(Items.GOLD_BAR, 2);
        giveReward(Items.MITHRIL_SEEDS, 40);
    }

    private void giveReward(int itemId, int amount) {
        player.getItems().addItemUntilFull(new GameItem(itemId, amount), false).ifPresent(remaining -> {
            Server.itemHandler.createGroundItem(player, itemId, player.getX(), player.getY(), player.getHeight(),
                    remaining.getAmount());
            player.sendMessage(ItemDef.forId(itemId).getName() + " fell to the ground.");
        });
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1) {
            return false;
        }
        switch (npc.getNpcId()) {
            case Npcs.ALMERA -> talkToAlmera();
            case Npcs.HUDON -> player.start(hudonDialogue());
            case Npcs.HADLEY -> talkToHadley();
            case Npcs.GERALD -> talkToGerald();
            case Npcs.GOLRIE, Npcs.GOLRIE_2 -> talkToGolrie(npc.getNpcId());
            default -> {
                return false;
            }
        }
        return true;
    }

    private void talkToAlmera() {
        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(Npcs.ALMERA);
        if (getStage() == 0) {
            dialogue.npc("Hudon took off to look for treasure by the falls.",
                            "Would you check on him for me?")
                    .option(new DialogueOption("I'll look for Hudon.", p -> {
                        advanceStage(STARTED);
                        p.sendMessage("You have started Waterfall Quest.");
                        p.start(new DialogueBuilder(p).npc(Npcs.ALMERA,
                                "Take the raft outside. It will get you down the river."));
                    }), DialogueOption.nevermind());
        } else if (isQuestCompleted()) {
            dialogue.npc("Hudon will be talking about your discovery for weeks.");
        } else if (getStage() >= ENTERED_TOMB) {
            dialogue.npc("Perhaps something from Glarial's tomb can help you get behind the falls.");
        } else if (getStage() >= READ_BOOK) {
            dialogue.npc("If the book mentions the gnomes, start looking in their village.");
        } else if (getStage() >= SPOKEN_TO_HUDON) {
            dialogue.npc("At least I know he's safe. The tourist centre downstream",
                    "might have some information about that treasure.");
        } else {
            dialogue.npc("The raft is still behind the house. Please check on Hudon.");
        }
        player.start(dialogue);
    }

    private DialogueBuilder hudonDialogue() {
        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(Npcs.HUDON);
        return switch (getStage()) {
            case STARTED -> dialogue.npc("I'm looking for something under the falls.")
                    .player("Your mother asked me to bring you home.", "Would you like some help?")
                    .npc("I can manage. If you help, I'll have to share what I find.")
                    .exit(p -> advanceStage(SPOKEN_TO_HUDON));
            case SPOKEN_TO_HUDON -> dialogue.npc("I'm staying here until I find something.",
                    "If you're heading back, the river will carry you downstream.");
            case READ_BOOK -> dialogue.npc("Glarial had a tomb around here? Let me know what you find.");
            case ENTERED_TOMB -> dialogue.npc("Is there anything in the tomb that can get you under the falls?");
            case COMPLETE -> dialogue.npc("You really found it? I'll have to find a new place to look.");
            case 0 -> dialogue.npc("I'm busy looking for treasure.");
            default -> dialogue.npc("A chalice under the waterfall? There must be a way to reach it.");
        };
    }

    public boolean canTalkToHudonFromRaft(NPC npc) {
        return npc.getNpcId() == Npcs.HUDON && getStage() == STARTED
                && player.getPosition().equals(WaterfallTravel.RAFT_LANDING)
                && npc.getHeight() == player.getHeight() && npc.distance(player.getPosition()) <= 4;
    }

    private void talkToHadley() {
        boolean firstVisit = (progress & MET_HADLEY) == 0;
        progress |= MET_HADLEY;
        player.start(new DialogueBuilder(player).npc(Npcs.HADLEY,
                firstVisit ? "Welcome to the tourist centre." : "Back to read about the falls?",
                "There's a book about the valley in the bookcase upstairs."));
    }

    private void talkToGerald() {
        if (getStage() < SPOKEN_TO_HUDON) {
            player.start(new DialogueBuilder(player).npc(Npcs.GERALD, "Careful by the river. The current's strong."));
            return;
        }
        boolean firstVisit = (progress & MET_GERALD) == 0;
        progress |= MET_GERALD;
        player.start(new DialogueBuilder(player).npc(Npcs.GERALD,
                firstVisit ? "Did the river carry you down here?" : "Still looking into the old stories?",
                "Hadley knows more about the falls than I do."));
    }

    private void talkToGolrie(int npcId) {
        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(npcId);
        if (getStage() < READ_BOOK) {
            player.start(dialogue.npc("I'm still sorting through this lot."));
            return;
        }
        if (has(Items.GLARIALS_PEBBLE)) {
            player.start(dialogue.npc("That pebble should fit the recess in Glarial's gravestone."));
            return;
        }
        boolean replacingPebble = (progress & RECEIVED_PEBBLE) != 0;
        dialogue.npc(replacingPebble ? "Lost the pebble? I'll look for another."
                        : "You opened the gate! Some of this junk came from the old elves.")
                .option(new DialogueOption("Could I have Glarial's pebble?", p -> {
                    if (has(Items.KEY_2)) {
                        p.getItems().deleteItem(Items.KEY_2, 1);
                    }
                    if (findItem(Items.GLARIALS_PEBBLE, "Golrie gives you a small engraved pebble.")) {
                        progress |= RECEIVED_PEBBLE;
                    }
                }), DialogueOption.nevermind());
        player.start(dialogue);
    }

    @Override
    public boolean handleItemClick(int itemId) {
        if (itemId != Items.BOOK_ON_BAXTORIAN) {
            return false;
        }
        if (getStage() < SPOKEN_TO_HUDON) {
            player.sendMessage("You put the book aside for now.");
            return true;
        }
        advanceStage(READ_BOOK);
        player.getPA().openQuestInterface("Book on Baxtorian", List.of("", "", "",
                "Baxtorian and Glarial once ruled the lands around these falls.",
                "Legend says Baxtorian sealed his treasure behind the waterfall",
                "after Glarial died. Her tomb can be opened with a carved pebble",
                "that a gnome family took to Tree Gnome Village."));
        return true;
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        if (option != 1) {
            return false;
        }
        Position climbDestination = stairsOrLadder(object);
        if (climbDestination != null) {
            if (object.id == 5250) {
                // The village ladder leads down; delay relocation so the climb-down animation can play.
                AgilityHandler.delayEmote(player, "CLIMB_DOWN", climbDestination.getX(),
                        climbDestination.getY(), climbDestination.getHeight(), 2);
            } else if (object.id == 17387) {
                // The tomb and village ladders lead up; use the matching climb animation before moving.
                AgilityHandler.delayEmote(player, "CLIMB_UP", climbDestination.getX(),
                        climbDestination.getY(), climbDestination.getHeight(), 2);
            } else {
                player.moveTo(climbDestination);
            }
            return true;
        }
        if (WaterfallTravel.isGolrieGate(object) || WaterfallTravel.isLockedBaxtorianDoor(object)) {
            openLockedDoor(object);
            return true;
        }
        if (!isQuestObject(object)) {
            return false;
        }
        switch (object.id) {
            case WaterfallTravel.RAFT -> boardRaft();
            case BOOKCASE -> {
                if (getStage() >= SPOKEN_TO_HUDON && !has(Items.BOOK_ON_BAXTORIAN)) {
                    findItem(Items.BOOK_ON_BAXTORIAN, "You find a book about Baxtorian.");
                } else {
                    player.sendMessage("You find nothing of interest in the bookcase.");
                }
            }
            case GOLRIE_CRATE -> searchKeyCrate(Items.KEY_2, getStage() >= READ_BOOK);
            case TOMBSTONE -> enterTomb(false);
            case TOMB_CHEST -> searchRelic(Items.GLARIALS_AMULET, "You find Glarial's amulet inside the chest.");
            case TOMB -> searchRelic(Items.GLARIALS_URN, "You lift an urn of ashes from Glarial's tomb.");
            case WaterfallTravel.ROCK, WaterfallTravel.ROPED_ROCK, WaterfallTravel.RIVER ->
                    flood("You try to swim, but the current carries you downstream.", 772);
            case WaterfallTravel.DEAD_TREE -> climbTree();
            case BARREL -> flood("You climb into the barrel and ride the river downstream.", 4188);
            case WATERFALL_DOOR -> enterDungeon();
            case DUNGEON_EXIT -> {
                player.moveTo(WaterfallTravel.LEDGE);
            }
            case BAXTORIAN_CRATE -> searchKeyCrate(Items.KEY_3, true);
            case WaterfallTravel.BAXTORIAN_DOOR -> {
                player.moveTo(LOWER_PASSAGE);
            }
            case CHALICE -> {
                if (isQuestCompleted()) {
                    player.sendMessage("Only ashes remain in the chalice.");
                } else {
                    flood("Water fills the room as you reach for the treasure and sweeps you outside.", -1);
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private static boolean isQuestObject(WorldObject object) {
        return switch (object.id) {
            case WaterfallTravel.RAFT -> at(object, 2509, 3493);
            case BOOKCASE -> object.x == 2520 && object.y == 3426 && object.height == 1;
            case GOLRIE_CRATE -> at(object, 2548, 9565);
            case TOMBSTONE -> at(object, 2558, 3444);
            case TOMB -> at(object, 2542, 9811);
            case TOMB_CHEST -> at(object, 2530, 9844);
            case WaterfallTravel.ROCK, WaterfallTravel.ROPED_ROCK -> at(object, 2512, 3468);
            case WaterfallTravel.RIVER -> object.height == 0 && object.x >= 2511 && object.x <= 2513
                    && object.y >= 3475 && object.y <= 3476;
            case WaterfallTravel.DEAD_TREE -> at(object, 2512, 3465);
            case BARREL -> at(object, 2512, 3463) || (object.x == 2512 && object.y == 3463 && object.height == 1);
            case WATERFALL_DOOR -> at(object, 2511, 3464);
            case DUNGEON_EXIT -> at(object, 2575, 9861);
            case BAXTORIAN_CRATE -> at(object, 2589, 9888);
            case WaterfallTravel.BAXTORIAN_DOOR -> at(object, 2606, 9892) || at(object, 2604, 9900);
            case GLARIAL_STATUE -> at(object, 2565, 9916) || at(object, 2603, 9915);
            case CHALICE -> at(object, 2603, 9910) || (object.x == 2565 && object.y == 9911 && object.height == 1);
            default -> false;
        };
    }

    private static Position stairsOrLadder(WorldObject object) {
        return switch (object.id) {
            case 16668 -> at(object, 2516, 3424) ? new Position(2518, 3425, 1) : null;
            case 16671 -> at(object, 2517, 3429) ? new Position(2519, 3430, 1) : null;
            case 16667 -> object.getPosition().equals(new Position(2516, 3425, 1))
                    ? new Position(2518, 3424) : null;
            case 16673 -> object.getPosition().equals(new Position(2518, 3430, 1))
                    ? new Position(2516, 3430) : null;
            case 5250 -> at(object, 2533, 3155) ? VILLAGE_LADDER_BOTTOM : null;
            case 17387 -> at(object, 2533, 9555) ? VILLAGE_LADDER_TOP
                    : at(object, 2556, 9844) ? TOMB_SURFACE : null;
            default -> null;
        };
    }

    @Override
    public boolean handleItemonObject(int itemId, WorldObject object) {
        if (!has(itemId) || ItemDef.forId(itemId).isNoted()) {
            return false;
        }
        int bit = object.id == PILLAR ? runeBit(object, itemId) : 0;
        if (bit != 0) {
            placeRune(bit, itemId, object);
            return true;
        }
        if ((WaterfallTravel.isGolrieGate(object) && itemId == Items.KEY_2)
                || (WaterfallTravel.isLockedBaxtorianDoor(object) && itemId == Items.KEY_3)) {
            openLockedDoor(object);
            return true;
        }
        if (!isQuestObject(object)) {
            return false;
        }
        switch (object.id) {
            case TOMBSTONE -> {
                if (itemId != Items.GLARIALS_PEBBLE) return false;
                enterTomb(true);
            }
            case WaterfallTravel.ROCK, WaterfallTravel.ROPED_ROCK -> {
                if (itemId != Items.ROPE) return false;
                WaterfallTravel.throwRope(player);
            }
            case WaterfallTravel.DEAD_TREE -> {
                if (itemId != Items.ROPE) return false;
                progress |= TIED_TREE_ROPE;
                climbTree();
            }
            case GLARIAL_STATUE -> {
                if (itemId != Items.GLARIALS_AMULET) return false;
                raiseChalice(object);
            }
            case CHALICE -> {
                if (itemId != Items.GLARIALS_URN) return false;
                offerAshes(object);
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private void boardRaft() {
        if (getStage() < STARTED) {
            player.sendMessage("You decide to ask Almera before taking her raft.");
            return;
        }
        player.moveTo(WaterfallTravel.RAFT_LANDING);
        DialogueBuilder arrival = new DialogueBuilder(player).statement(
                "You push the raft into the current.",
                "It breaks apart as you crash into a small island.");
        if (getStage() == STARTED) {
            arrival.next(hudonDialogue());
        }
        player.start(arrival);
    }

    private void openLockedDoor(WorldObject object) {
        if (WaterfallTravel.isGolrieGate(object)) {
            boolean inside = player.getY() > object.y;
            if (!inside && !has(Items.KEY_2)) {
                player.start(new DialogueBuilder(player).npc(Npcs.GOLRIE_2,
                        "It's locked. Try the crates in the room to the east."));
                return;
            }
            player.sendMessage(inside ? "You open the gate from inside." : "You unlock the gate with the key.");
        } else {
            if (!has(Items.KEY_3)) {
                player.sendMessage("The door is locked.");
                return;
            }
            if (getStage() == ENTERED_DUNGEON) {
                advanceStage(OPENED_BAXTORIAN_DOOR);
            }
            player.sendMessage("You unlock the door with the key.");
        }
        WaterfallTravel.traverseDoor(player, object);
    }

    private void searchKeyCrate(int key, boolean available) {
        if (!available || has(key)) {
            player.sendMessage("You find nothing of interest in the crate.");
            return;
        }
        findItem(key, "You find a key in the crate.");
    }

    private void searchRelic(int item, String message) {
        if (has(item) || (item == Items.GLARIALS_AMULET && wearingAmulet())) {
            player.sendMessage("You find nothing else here.");
            return;
        }
        findItem(item, message);
    }

    private boolean findItem(int itemId, String description) {
        if (!player.getItems().addItem(itemId, 1, false)) {
            player.start(new DialogueBuilder(player).statement("You need one free inventory slot."));
            return false;
        }
        player.start(new DialogueBuilder(player).itemStatement(itemId, description));
        return true;
    }

    private void enterTomb(boolean usingPebble) {
        if (!usingPebble && getStage() < ENTERED_TOMB) {
            player.sendMessage("A small recess is carved into Glarial's tombstone.");
            return;
        }
        if (hasRestrictedItems()) {
            player.sendMessage("The tomb remains sealed while you carry weapons, armour, runes or logs.");
            return;
        }
        if (usingPebble) {
            player.getItems().deleteItem(Items.GLARIALS_PEBBLE, 1);
            progress |= RECEIVED_PEBBLE;
            advanceStage(ENTERED_TOMB);
        }
        player.moveTo(TOMB_LANDING);
        player.start(new DialogueBuilder(player).statement("The stone moves aside. You climb down into Glarial's tomb."));
    }

    private boolean hasRestrictedItems() {
        return player.getItems().getInventoryItems().stream().anyMatch(item -> restricted(item.getId()))
                || player.getItems().getEquipmentItems().stream().anyMatch(item ->
                RESTRICTED_SLOTS.contains(item.getSlot()) || restricted(item.getId()));
    }

    private static boolean restricted(int itemId) {
        int baseItem = ItemDef.forId(itemId).getUnNotedIdIfNoted();
        String name = ItemDef.forId(baseItem).getName().toLowerCase(Locale.ROOT);
        return RESTRICTED_SLOTS.contains(ItemStats.forId(baseItem).getEquipment().getSlot())
                || name.endsWith(" rune") || name.endsWith(" runes") || name.endsWith("logs");
    }

    private void climbTree() {
        if ((progress & TIED_TREE_ROPE) == 0 && !has(Items.ROPE)) {
            flood("You slip from the tree and the current sweeps you downstream.", -1);
            return;
        }
        if (!player.isForceMovementActive()) {
            // Animation 1130 is the rope descent emote; force movement carries it onto the ledge.
            player.setForceMovement(WaterfallTravel.LEDGE.getX(), WaterfallTravel.LEDGE.getY(),
                    30, 90, "SOUTH", 1130, true);
            player.sendMessage("You climb down the rope to the ledge.");
        }
    }

    private void enterDungeon() {
        if (isQuestCompleted() || wearingAmulet()) {
            advanceStage(ENTERED_DUNGEON);
            player.moveTo(DUNGEON_LANDING);
            player.start(new DialogueBuilder(player).statement("You step through the door behind the falls."));
        } else {
            flood("The ledge floods as you reach for the door and pushes you into the river.", -1);
        }
    }

    private boolean wearingAmulet() {
        return player.getItems().isWearingItem(Items.GLARIALS_AMULET, Player.playerAmulet);
    }

    private void flood(String message, int animation) {
        if (animation != -1) {
            player.startAnimation(animation);
        }
        player.moveTo(WaterfallTravel.DOWNSTREAM);
        player.start(new DialogueBuilder(player).statement(message));
    }

    private static int runeBit(WorldObject object, int itemId) {
        int rune = switch (itemId) {
            case Items.AIR_RUNE -> 0;
            case Items.WATER_RUNE -> 1;
            case Items.EARTH_RUNE -> 2;
            default -> -1;
        };
        if (rune == -1 || object.height != 0 || (object.x != 2562 && object.x != 2569)
                || (object.y != 9910 && object.y != 9912 && object.y != 9914)) {
            return 0;
        }
        int pillar = (object.x == 2569 ? 3 : 0) + (object.y - 9910) / 2;
        return 1 << (pillar * 3 + rune);
    }

    private void placeRune(int bit, int itemId, WorldObject object) {
        if (getStage() < ENTERED_DUNGEON || getStage() >= RAISED_CHALICE) {
            player.sendMessage("The pillar does not react.");
            return;
        }
        if ((progress & bit) != 0) {
            player.sendMessage("This pillar already has a rune of that type.");
            return;
        }
        player.getItems().deleteItem(itemId, 1);
        progress |= bit;
        Position position = object.getPosition();
        // Show the consumed rune and pillar impact together so the interaction has visible quest feedback.
        player.start(new DialogueBuilder(player).itemStatement(itemId,
                "You place the rune on the pillar. It disappears in a puff",
                "of smoke."));
        Server.playerHandler.sendStillGfx(new StillGraphic(86, position), position);
    }

    private void raiseChalice(WorldObject object) {
        if (isQuestCompleted() || !at(object, 2565, 9916)) {
            player.sendMessage("The statue is still.");
            return;
        }
        if (getStage() < ENTERED_DUNGEON) {
            return;
        }
        if ((progress & ALL_RUNES) != ALL_RUNES) {
            flood("Water pours into the chamber before you can place the amulet and sweeps you outside.", -1);
            return;
        }
        player.getItems().deleteItem(Items.GLARIALS_AMULET, 1);
        advanceStage(RAISED_CHALICE);
        player.moveTo(RAISED_ROOM);
        player.start(new DialogueBuilder(player).statement(
                "You fasten the amulet around Glarial's neck.",
                "The floor rises until you can reach the chalice."));
    }

    private void offerAshes(WorldObject object) {
        if (isQuestCompleted()) {
            player.sendMessage("Only ashes remain in the chalice.");
            return;
        }
        if (getStage() != RAISED_CHALICE || !at(object, 2603, 9910)) {
            player.sendMessage("You cannot reach the chalice.");
            return;
        }
        Position position = player.getPosition();
        player.start(new DialogueBuilder(player).statement(
                "You offer Glarial's ashes in exchange for Baxtorian's treasure.")
                .exit(p -> {
                    if (getStage() != RAISED_CHALICE || !position.equals(p.getPosition()) || !has(Items.GLARIALS_URN)) {
                        return;
                    }
                    p.getItems().deleteItem(Items.GLARIALS_URN, 1);
                    p.getItems().addItem(Items.GLARIALS_URN_EMPTY, 1);
                    giveQuestCompletionRewards();
                    advanceStage(COMPLETE);
                }));
    }

    private boolean has(int itemId) {
        return player.getItems().playerHasItem(itemId);
    }

    int getProgress() {
        return progress;
    }

    void loadProgress(int savedProgress) {
        progress = savedProgress;
    }
}
