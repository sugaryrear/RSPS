package io.xeros.content.questing.shieldofarrav;

import io.xeros.Server;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/** Core progression for Shield of Arrav's Phoenix and Black Arm routes. */
public final class ShieldOfArravQuest extends Quest {
    private static final int STARTED = 1;
    private static final int READ_BOOK = 2;
    private static final int LEARNED_GANGS = 3;
    private static final int GANG_TASK = 4;
    private static final int JOINED_GANG = 5;
    private static final int CERTIFICATES = 6;
    private static final int COMPLETE = 7;

    private static final int PHOENIX_GANG = 1;
    private static final int BLACK_ARM_GANG = 2;
    private static final int GANG_MASK = 0b11;
    private static final int PHOENIX_TASK = 1 << 2;
    private static final int BLACK_ARM_TASK = 1 << 3;
    private static final int WEAPONSMASTER_KILLED = 1 << 4;
    private static final int REWARDED = 1 << 5;
    private static final int PHOENIX_LOCATION_KNOWN = 1 << 6;
    private static final int HISTORIAN_LAMP_CLAIMED = 1 << 7;

    private static final int BOOKCASE = 2402;
    private static final int PHOENIX_CHEST = 2403;
    private static final int BLACK_ARM_CUPBOARD = 2400;
    private static final int OPEN_PHOENIX_CHEST = 2404;
    private static final int OPEN_BLACK_ARM_CUPBOARD = 2401;
    private static final int PHOENIX_HALF = Items.BROKEN_SHIELD;
    private static final int BLACK_ARM_HALF = Items.BROKEN_SHIELD_2;
    private static final int PHOENIX_CERTIFICATE_HALF = Items.HALF_CERTIFICATE;
    private static final int BLACK_ARM_CERTIFICATE_HALF = Items.HALF_CERTIFICATE_2;
    private static final int MODERN_RELDO = 6_203;
    private static final int MODERN_WEAPONSMASTER = 14_137;
    private static final int MODERN_JONNY = 14_138;
    private static final int MODERN_JONNY_2 = 14_139;
    private static final int MODERN_CURATOR = 13_816;

    private int progress;

    public ShieldOfArravQuest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Shield of Arrav";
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
        List<String> lines = new ArrayList<>(List.of("", "", ""));
        switch (stage) {
            case STARTED -> lines.addAll(List.of("Reldo told me to look for a book about the",
                    "Shield of Arrav in the Varrock Palace library."));
            case READ_BOOK -> lines.addAll(List.of("The book explains that two gangs possess",
                    "different halves of the Shield of Arrav.",
                    "I should ask Reldo where to find them."));
            case LEARNED_GANGS -> lines.addAll(List.of("I should learn more about the Phoenix Gang",
                    "from Baraek, or ask Charlie about the Black Arm Gang."));
            case GANG_TASK -> {
                if (gang() == PHOENIX_GANG) {
                    lines.addAll(List.of("Straven wants proof that I can be trusted.",
                            "I should defeat Jonny the Beard and take his report."));
                } else {
                    lines.addAll(List.of("Katrine wants two Phoenix crossbows.",
                            "I must bring them to her to join the Black Arm Gang."));
                }
            }
            case JOINED_GANG -> lines.addAll(List.of("I joined the gang and should search its",
                    "hideout for its half of the Shield of Arrav.",
                    "Then I can take it to Curator Haig Halen."));
            case CERTIFICATES -> lines.addAll(List.of("The curator gave me two half-certificates.",
                    "I need the other gang's half to make a full certificate.",
                    "Then I can claim my reward from King Roald."));
            case COMPLETE -> lines.add("I claimed my reward from King Roald.");
            default -> lines.addAll(List.of("I can start this quest by speaking to Reldo",
                    "in Varrock Palace."));
        }
        return lines;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return List.of("1 Quest Point", "600 coins");
    }

    @Override
    public void giveQuestCompletionRewards() {
        if ((progress & REWARDED) != 0) {
            return;
        }
        progress |= REWARDED;
        player.totalqp++;
        if (!player.getItems().addItem(Items.COINS, 600, false)) {
            Server.itemHandler.createGroundItem(player, Items.COINS, player.getX(), player.getY(),
                    player.getHeight(), 600);
            player.sendMessage("Your 600 coins have been dropped nearby.");
        }
        player.updatePlayerPanel();
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1) {
            return false;
        }
        switch (npc.getNpcId()) {
            case Npcs.RELDO, Npcs.RELDO_2, MODERN_RELDO -> talkToReldo(npc.getNpcId());
            case Npcs.BARAEK, Npcs.BARAEK_2 -> talkToBaraek(npc.getNpcId());
            case Npcs.CHARLIE_THE_TRAMP -> talkToCharlie(npc.getNpcId());
            case Npcs.STRAVEN -> talkToStraven(npc.getNpcId());
            case Npcs.KATRINE -> talkToKatrine(npc.getNpcId());
            case Npcs.CURATOR_HAIG_HALEN, MODERN_CURATOR -> talkToCurator(npc.getNpcId());
            case Npcs.HISTORIAN_MINAS -> talkToHistorianMinas(npc.getNpcId());
            case Npcs.KING_ROALD, Npcs.KING_ROALD_2, Npcs.KING_ROALD_3,
                    Npcs.KING_ROALD_4, Npcs.KING_ROALD_5, Npcs.KING_ROALD_6 -> talkToKing(npc.getNpcId());
            default -> {
                return false;
            }
        }
        return true;
    }

    private void talkToHistorianMinas(int npcId) {
        DialogueBuilder dialogue = npc(npcId);
        if (!isQuestCompleted()) {
            player.start(dialogue.npc("I record the history of Varrock and its people."));
            return;
        }
        if ((progress & HISTORIAN_LAMP_CLAIMED) != 0) {
            player.start(dialogue.npc("I have already given you the lamp for your report."));
            return;
        }
        if (player.getItems().freeSlots() == 0) {
            player.start(dialogue.npc("You need a free inventory slot for the lamp."));
            return;
        }
        player.start(dialogue.npc("Your work on the Shield of Arrav is worthy of record.")
                .npc("Please accept this old lamp as a reward.")
                .exit(p -> {
                    if (!isQuestCompleted() || (progress & HISTORIAN_LAMP_CLAIMED) != 0) {
                        return;
                    }
                    if (!p.getItems().addItem(Items.ANTIQUE_LAMP, 1, false)) {
                        p.sendMessage("You need a free inventory slot for the lamp.");
                        return;
                    }
                    progress |= HISTORIAN_LAMP_CLAIMED;
                    p.sendMessage("You receive an old lamp.");
                }));
    }

    private void talkToReldo(int npcId) {
        DialogueBuilder dialogue = npc(npcId);
        if (isQuestCompleted()) {
            player.start(dialogue.npc("The Shield of Arrav is safely in the museum."));
        } else if (getStage() == 0) {
            player.start(dialogue.npc("Have you heard of the Shield of Arrav?")
                    .option(new DialogueOption("Tell me about it.", p -> {
                        p.start(npc(npcId).npc("It is a famous shield stolen by a gang in Varrock.",
                                        "You may find a book about it in the palace library.")
                                .exit(ignored -> {
                                    if (getStage() == 0) {
                                        advanceStage(STARTED);
                                        player.sendMessage("You have started Shield of Arrav.");
                                    }
                                }));
                    }), DialogueOption.nevermind()));
        } else if (getStage() == STARTED) {
            player.start(dialogue.npc("Look for the book about the Shield of Arrav",
                    "in the palace library."));
        } else if (getStage() == READ_BOOK) {
            player.start(dialogue.npc("The book mentions two rival gangs.",
                            "Baraek knows about the Phoenix Gang.")
                    .option(new DialogueOption("What about the other gang?", p -> {
                        advanceStage(LEARNED_GANGS);
                        p.start(npc(npcId).npc("The Black Arm Gang is another group in Varrock.",
                                "Charlie the Tramp may know where to find them."));
                    }), DialogueOption.nevermind()));
        } else if (getStage() < JOINED_GANG) {
            player.start(dialogue.npc("Have you found one of the gangs yet?",
                    "Baraek and Charlie may be able to point you in the right direction."));
        } else {
            player.start(dialogue.npc("I hope the museum gives the shield a place of honour."));
        }
    }

    private void talkToBaraek(int npcId) {
        if (getStage() < LEARNED_GANGS || isQuestCompleted()) {
            player.start(npc(npcId).npc("I'm busy selling furs."));
            return;
        }
        DialogueBuilder dialogue = npc(npcId);
        if ((progress & PHOENIX_LOCATION_KNOWN) != 0 || gang() == PHOENIX_GANG) {
            player.start(dialogue.npc("The Phoenix Gang hideout is nearby."));
        } else {
            player.start(dialogue.npc("I can tell you where to find the Phoenix Gang.")
                    .option(new DialogueOption("I'll pay 20 coins.", p -> {
                        if (!p.getItems().playerHasItem(Items.COINS, 20)) {
                            p.start(npc(npcId).npc("You don't have 20 coins."));
                            return;
                        }
                        p.getItems().deleteItem(Items.COINS, 20);
                        setShieldArravFlag(PHOENIX_LOCATION_KNOWN);
                        p.start(npc(npcId).npc("Look for their hideout in Varrock."));
                    }), DialogueOption.nevermind()));
        }
    }

    private void talkToCharlie(int npcId) {
        if (getStage() < LEARNED_GANGS || isQuestCompleted()) {
            player.start(npc(npcId).npc("Spare a coin for a poor tramp?"));
            return;
        }
        player.start(npc(npcId).npc("The Black Arm Gang has a hideout in Varrock."));
    }

    private void talkToStraven(int npcId) {
        if (isQuestCompleted()) {
            player.start(npc(npcId).npc("The Phoenix Gang will remember your help."));
            return;
        }
        if (gang() == PHOENIX_GANG && (progress & PHOENIX_TASK) != 0
                && getStage() == GANG_TASK) {
            if (player.getItems().playerHasItem(Items.INTEL_REPORT)) {
                player.getItems().deleteItem(Items.INTEL_REPORT, 1);
                player.getItems().addItem(Items.WEAPON_STORE_KEY, 1);
                advanceStage(JOINED_GANG);
                player.start(npc(npcId).itemStatement(Items.WEAPON_STORE_KEY,
                        "Straven gives you the weapon store key."));
            } else {
                player.start(npc(npcId).npc("Bring me the intel report from Jonny the Beard."));
            }
            return;
        }
        if (getStage() >= LEARNED_GANGS && gang() == 0) {
            player.start(npc(npcId).npc("What do you want with the Phoenix Gang?")
                    .option(new DialogueOption("I want to join the gang.", p -> {
                        setShieldArravFlag(PHOENIX_GANG | PHOENIX_TASK);
                        advanceStage(GANG_TASK);
                        p.start(npc(npcId).npc("Prove yourself. Bring me the intel report",
                                "from Jonny the Beard."));
                    }), DialogueOption.nevermind()));
            return;
        }
        player.start(npc(npcId).npc("I have nothing more to ask of you."));
    }

    private void talkToKatrine(int npcId) {
        if (isQuestCompleted()) {
            player.start(npc(npcId).npc("You did well to help the Black Arm Gang."));
            return;
        }
        if (gang() == BLACK_ARM_GANG && getStage() == GANG_TASK) {
            if (player.getItems().playerHasItem(Items.PHOENIX_CROSSBOW, 2)
                    && (progress & WEAPONSMASTER_KILLED) != 0) {
                player.getItems().deleteItem(Items.PHOENIX_CROSSBOW, 2);
                advanceStage(JOINED_GANG);
                player.start(npc(npcId).npc("Those crossbows will do. You're one of us now."));
            } else {
                player.start(npc(npcId).npc("Bring me two Phoenix crossbows.",
                        "The Weaponsmaster guards their store."));
            }
            return;
        }
        if (getStage() >= LEARNED_GANGS && gang() == 0) {
            player.start(npc(npcId).npc("Why are you here?")
                    .option(new DialogueOption("I want to join the Black Arm Gang.", p -> {
                        setShieldArravFlag(BLACK_ARM_GANG | BLACK_ARM_TASK);
                        advanceStage(GANG_TASK);
                        p.start(npc(npcId).npc("Bring me two Phoenix crossbows.",
                                "The Weaponsmaster guards their store."));
                    }), DialogueOption.nevermind()));
            return;
        }
        player.start(npc(npcId).npc("I don't have anything for you."));
    }

    private void talkToCurator(int npcId) {
        int shieldHalf = ownShieldHalf();
        int certificateHalf = ownCertificateHalf();
        if ((getStage() == JOINED_GANG || getStage() == CERTIFICATES)
                && player.getItems().playerHasItem(shieldHalf)) {
            player.start(npc(npcId).itemStatement(shieldHalf,
                            "You give Curator Haig Halen your half of the shield.")
                    .exit(p -> {
                        if ((getStage() != JOINED_GANG && getStage() != CERTIFICATES)
                                || !p.getItems().playerHasItem(shieldHalf, 1)) {
                            return;
                        }
                        p.getItems().deleteItem(shieldHalf, 1);
                        p.getItems().addItem(certificateHalf, 2);
                        if (getStage() == JOINED_GANG) {
                            advanceStage(CERTIFICATES);
                        }
                    }));
        } else if (getStage() == CERTIFICATES) {
            player.start(npc(npcId).npc("The other gang has the remaining half.",
                    "Bring your shield half if you need more certificates."));
        } else {
            player.start(npc(npcId).npc("Welcome to the Varrock Museum."));
        }
    }

    private void talkToKing(int npcId) {
        if (getStage() == CERTIFICATES && player.getItems().playerHasItem(Items.CERTIFICATE)) {
            player.start(npc(npcId).itemStatement(Items.CERTIFICATE,
                            "You present the completed certificate to King Roald.")
                    .exit(p -> {
                        if (getStage() != CERTIFICATES
                                || !p.getItems().playerHasItem(Items.CERTIFICATE, 1)) {
                            return;
                        }
                        p.getItems().deleteItem(Items.CERTIFICATE, 1);
                        giveQuestCompletionRewards();
                        advanceStage(COMPLETE);
                    }));
        } else if (getStage() >= CERTIFICATES) {
            player.start(npc(npcId).npc("Bring me the completed certificate to claim your reward."));
        } else {
            player.start(npc(npcId).npc("The museum is responsible for the Shield of Arrav."));
        }
    }

    private DialogueBuilder npc(int npcId) {
        return new DialogueBuilder(player).setNpcId(npcId);
    }

    @Override
    public boolean handleItemClick(int itemId) {
        if (itemId != Items.BOOK) {
            return false;
        }
        if (getStage() < STARTED) {
            player.sendMessage("You put the book back on the shelf.");
            return true;
        }
        if (getStage() == STARTED) {
            advanceStage(READ_BOOK);
        }
        player.getPA().openQuestInterface("The Shield of Arrav", List.of("", "", "",
                "The Shield of Arrav was stolen from the museum by a",
                "gang in Varrock. The shield was broken into two halves.",
                "The Phoenix Gang and the Black Arm Gang each hold",
                "one half. The gangs are bitter rivals."));
        return true;
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        if (option != 1 && option != 2) {
            return false;
        }
        if (object.id == BOOKCASE) {
            if (getStage() < STARTED || player.getItems().playerHasItem(Items.BOOK)) {
                player.sendMessage("You find nothing of interest in the bookcase.");
            } else if (player.getItems().addItem(Items.BOOK, 1, false)) {
                player.sendMessage("You find a book about the Shield of Arrav.");
            } else {
                player.sendMessage("You need a free inventory slot.");
            }
            return true;
        }
        if (object.id == PHOENIX_CHEST || object.id == OPEN_PHOENIX_CHEST) {
            return searchShieldCache(PHOENIX_GANG, PHOENIX_HALF, "chest");
        }
        if (object.id == BLACK_ARM_CUPBOARD || object.id == OPEN_BLACK_ARM_CUPBOARD) {
            return searchShieldCache(BLACK_ARM_GANG, BLACK_ARM_HALF, "cupboard");
        }
        if (isGangDoor(object.id) && blocksGangDoor(object)) {
            player.sendMessage("The door is securely locked.");
            return true;
        }
        return false;
    }

    private boolean searchShieldCache(int requiredGang, int itemId, String container) {
        if (getStage() != JOINED_GANG || gang() != requiredGang) {
            player.sendMessage("You find nothing of interest in the " + container + ".");
            return true;
        }
        if (player.getItems().playerHasItem(itemId)) {
            player.sendMessage("You already have that half of the shield.");
            return true;
        }
        if (player.getItems().bankContains(itemId)) {
            player.sendMessage("You already have that half of the shield in your bank.");
            return true;
        }
        if (!player.getItems().addItem(itemId, 1, false)) {
            player.sendMessage("You need a free inventory slot.");
            return true;
        }
        player.start(new DialogueBuilder(player).itemStatement(itemId,
                "You find half of the Shield of Arrav."));
        return true;
    }

    private static boolean isGangDoor(int objectId) {
        return objectId == 2397 || objectId == 2398 || objectId == 2399;
    }

    private boolean blocksGangDoor(WorldObject object) {
        int y = player.getY();
        boolean outside = object.id == 2398 ? y >= object.y
                : object.id == 2399 ? y < object.y : y > object.y;
        if (!outside) {
            return false;
        }
        if (object.id == 2398) {
            return !player.getItems().playerHasItem(Items.WEAPON_STORE_KEY);
        }
        if (object.id == 2399) {
            return getStage() < JOINED_GANG || gang() != BLACK_ARM_GANG;
        }
        return getStage() < JOINED_GANG || gang() != PHOENIX_GANG;
    }

    @Override
    public boolean handleItemOnItem(int itemUsed, int useWith) {
        boolean validPair = itemUsed == PHOENIX_CERTIFICATE_HALF && useWith == BLACK_ARM_CERTIFICATE_HALF
                || itemUsed == BLACK_ARM_CERTIFICATE_HALF && useWith == PHOENIX_CERTIFICATE_HALF;
        if (!validPair || !player.getItems().playerHasItem(PHOENIX_CERTIFICATE_HALF)
                || !player.getItems().playerHasItem(BLACK_ARM_CERTIFICATE_HALF)) {
            return false;
        }
        if (player.getItems().playerHasItem(Items.CERTIFICATE)) {
            player.sendMessage("You already have a complete certificate.");
            return true;
        }
        if (player.getItems().freeSlots() == 0
                && player.getItems().playerHasItem(PHOENIX_CERTIFICATE_HALF, 2)
                && player.getItems().playerHasItem(BLACK_ARM_CERTIFICATE_HALF, 2)) {
            player.sendMessage("You need a free inventory slot.");
            return true;
        }
        player.getItems().deleteItem(PHOENIX_CERTIFICATE_HALF, 1);
        player.getItems().deleteItem(BLACK_ARM_CERTIFICATE_HALF, 1);
        player.getItems().addItem(Items.CERTIFICATE, 1);
        player.sendMessage("You combine the two halves into a complete certificate.");
        return true;
    }

    @Override
    public void handleNpcKilled(NPC npc) {
        int npcId = npc.getNpcId();
        if ((npcId == Npcs.JONNY_THE_BEARD || npcId == MODERN_JONNY || npcId == MODERN_JONNY_2)
                && getStage() == GANG_TASK
                && gang() == PHOENIX_GANG && (progress & PHOENIX_TASK) != 0
                && !player.getItems().playerHasItem(Items.INTEL_REPORT)) {
            if (player.getItems().addItem(Items.INTEL_REPORT, 1, false)) {
                player.sendMessage("You find an intel report on Jonny the Beard.");
            } else {
                player.sendMessage("You need an inventory slot for the intel report.");
            }
        } else if ((npcId == Npcs.WEAPONSMASTER || npcId == MODERN_WEAPONSMASTER)
                && getStage() == GANG_TASK
                && gang() == BLACK_ARM_GANG && (progress & BLACK_ARM_TASK) != 0) {
            progress |= WEAPONSMASTER_KILLED;
            player.sendMessage("You have defeated the Weaponsmaster.");
        }
    }

    public boolean isPhoenixGangMember() {
        return gang() == PHOENIX_GANG;
    }

    public boolean isBlackArmGangMember() {
        return gang() == BLACK_ARM_GANG;
    }

    private int gang() {
        return progress & GANG_MASK;
    }

    private int ownShieldHalf() {
        return gang() == PHOENIX_GANG ? PHOENIX_HALF : BLACK_ARM_HALF;
    }

    private int ownCertificateHalf() {
        return gang() == PHOENIX_GANG ? PHOENIX_CERTIFICATE_HALF : BLACK_ARM_CERTIFICATE_HALF;
    }

    public int getProgress() {
        return progress;
    }

    public void loadProgress(int savedProgress) {
        progress = savedProgress;
    }

    private void setShieldArravFlag(int flags) {
        if ((flags & GANG_MASK) != 0) {
            progress = (progress & ~GANG_MASK) | (flags & GANG_MASK);
        }
        progress |= flags & ~GANG_MASK;
    }
}
