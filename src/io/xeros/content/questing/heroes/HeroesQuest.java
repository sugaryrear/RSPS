package io.xeros.content.questing.heroes;

import io.xeros.Server;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.questing.Quest;
import io.xeros.content.questing.lostcity.LostCityQuest;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.mining.Pickaxe;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.content.combat.Hitmark;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.world.objects.GlobalObject;

import java.util.ArrayList;
import java.util.List;

import static io.xeros.model.Items.*;
import static io.xeros.model.Npcs.*;

public final class HeroesQuest extends Quest {
    private static final int STARTED = 1;
    private static final int PHOENIX_STRAVEN = 2;
    private static final int PHOENIX_ALFONSE = 3;
    private static final int PHOENIX_CHARLIE = 4;
    private static final int PHOENIX_GRIP = 5;
    private static final int PHOENIX_ARMBAND = 6;
    private static final int BLACK_KATRINE = 7;
    private static final int BLACK_HQ = 8;
    private static final int BLACK_PAPERS = 9;
    private static final int BLACK_MANSION = 10;
    private static final int BLACK_GRIP = 11;
    private static final int BLACK_CANDLESTICK = 12;
    private static final int BLACK_ARMBAND = 13;
    private static final int COMPLETE = 15;
    private static final int QUEST_POINTS = 20;
    private static final int PARTNER_FEE = 1000;
    static final String PARTNER_ASSISTANCE = "heroes-quest-partner-assistance";
    private static final String PARTNER_VOLUNTEER = "heroes-quest-partner-volunteer";
    private static final int PORT_SARIM_GERRANT = 2891;
    private static final int CHARLIE_THE_COOK = 4921;
    private static final int MANSION_DOOR = 2627;
    private static final int KITCHEN_WALL = 2629;
    private static final int BLACK_HQ_DOOR = 2626;
    private static final int ICE_ROCK = 2634;
    private static final int ICE_EXIT = 16683;
    private static final int ICE_EXIT_X = 2864;
    private static final int ICE_EXIT_Y = 9955;
    private static final List<SkillLevel> REQUIREMENTS = List.of(
            new SkillLevel(Skill.COOKING, 53), new SkillLevel(Skill.FISHING, 53),
            new SkillLevel(Skill.MINING, 50), new SkillLevel(Skill.HERBLORE, 25));
    private static final List<SkillLevel> EXPERIENCE = List.of(
            new SkillLevel(Skill.ATTACK, 3075), new SkillLevel(Skill.DEFENCE, 3075),
            new SkillLevel(Skill.STRENGTH, 3075), new SkillLevel(Skill.HITPOINTS, 3075),
            new SkillLevel(Skill.RANGED, 2075), new SkillLevel(Skill.FISHING, 2725),
            new SkillLevel(Skill.COOKING, 2825), new SkillLevel(Skill.WOODCUTTING, 1575),
            new SkillLevel(Skill.FIREMAKING, 1575), new SkillLevel(Skill.SMITHING, 2275),
            new SkillLevel(Skill.MINING, 2575), new SkillLevel(Skill.HERBLORE, 1325));

    public HeroesQuest(Player player) {
        super(player);
    }

    public static void spawnIceCaveExit() {
        Server.getGlobalObjects().add(new GlobalObject(ICE_EXIT, ICE_EXIT_X, ICE_EXIT_Y, 0));
    }

    @Override
    public String getName() {
        return "Heroes' Quest";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return REQUIREMENTS;
    }

    @Override
    public int getCompletionStage() {
        return COMPLETE;
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = new ArrayList<>(List.of("", "", ""));
        if (stage == 0) {
            lines.addAll(List.of("Speak to Achietties outside the Heroes' Guild.",
                    "I need " + QUEST_POINTS + " quest points and must complete:",
                    "Shield of Arrav, Lost City and Dragon Slayer I."));
            lines.addAll(getStartRequirementLines());
        } else if (stage == COMPLETE) {
            lines.add("I earned membership in the Heroes' Guild.");
            lines.add("I can use the Fountain of Heroes.");
        } else {
            lines.add("Achietties asked for three proofs.");
            lines.add(proof(FIRE_FEATHER, "An Entrana firebird feather"));
            lines.add(proof(LAVA_EEL, "A cooked lava eel"));
            lines.add(proof(THIEVES_ARMBAND, "A master thief's armband"));
            lines.add("");
            lines.add(switch (stage) {
                case PHOENIX_STRAVEN -> "Ask Alfonse about gherkins at the mansion.";
                case PHOENIX_ALFONSE -> "Ask Charlie about Scarface Pete's candlestick.";
                case PHOENIX_CHARLIE -> needsPartner() ? "Speak to Seth to arrange a lookout."
                        : "Defeat Grip in the Brimhaven mansion.";
                case PHOENIX_GRIP -> has(PETES_CANDLESTICK)
                        ? "Bring the candlestick to Straven." : "Use Grip's keyring on Pete's chest.";
                case BLACK_KATRINE -> "Find Grubor near the Brimhaven mansion.";
                case BLACK_HQ -> "Speak to Trobert about his assignment.";
                case BLACK_PAPERS -> "Show Garv your papers while in black armour.";
                case BLACK_MANSION -> "Take the papers to Grip in the mansion.";
                case BLACK_GRIP -> needsPartner() ? "Speak to Seth to arrange a lookout."
                        : "Defeat Grip and unlock Pete's chest.";
                case BLACK_CANDLESTICK -> has(PETES_CANDLESTICK)
                        ? "Bring the candlestick to Katrine." : "Recover the candlestick from Pete's chest.";
                case PHOENIX_ARMBAND -> "Straven can replace a lost armband.";
                case BLACK_ARMBAND -> "Katrine can replace a lost armband.";
                default -> phoenix() ? "Ask Straven about becoming a master thief."
                        : "Ask Katrine about becoming a master thief.";
            });
        }
        return lines;
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return List.of("1 Quest Point", "Experience in 12 skills", "A master thief's armband",
                "Access to the Heroes' Guild", "Access to the Fountain of Heroes");
    }

    @Override
    public void giveQuestCompletionRewards() {
        player.totalqp++;
        for (SkillLevel reward : EXPERIENCE) {
            player.getPA().addSkillXPMultiplied(reward.getLevel(), reward.getSkill().getId(), true);
        }
        player.getItems().addItemUnderAnyCircumstance(THIEVES_ARMBAND, 1);
    }

    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        if (option != 1) {
            return false;
        }
        int id = npc.getNpcId();
        switch (id) {
            case ACHIETTIES, ACHIETTIES_2, ACHIETTIES_3, ACHIETTIES_4, ACHIETTIES_5 -> talkToAchietties(id);
            case PORT_SARIM_GERRANT -> {
                if (!isHunting()) return false;
                talkToGerrant(id);
            }
            case STRAVEN, KATRINE -> {
                if (!isHunting() || (id == STRAVEN ? !phoenix() : !blackArm())) return false;
                talkToLeader(id);
            }
            case ALFONSE_THE_WAITER -> talkToAlfonse(id);
            case CHARLIE_THE_COOK -> talkToCharlie(id);
            case GRUBOR -> talkToGrubor(id);
            case TROBERT -> talkToTrobert(id);
            case GARV -> talkToGarv(null);
            case GRIP -> talkToGrip(npc);
            case SETH -> talkToSeth();
            default -> {
                return false;
            }
        }
        return true;
    }

    private void talkToSeth() {
        if (!eligiblePartner()) {
            player.start(dialogue(SETH).npc("I only work with recognised gang members."));
            return;
        }
        List<DialogueOption> options = new ArrayList<>();
        if (needsPartner()) {
            options.add(new DialogueOption("Ask for help with Grip", p -> arrangePartner(false)));
            if (onlineOppositeGang().isEmpty()) {
                options.add(new DialogueOption("Hire Seth for 1,000 coins", p -> arrangePartner(true)));
            }
        }
        if (player.getAttributes().getBoolean(PARTNER_VOLUNTEER)) {
            options.add(new DialogueOption("Stop volunteering", p -> {
                p.getAttributes().setBoolean(PARTNER_VOLUNTEER, false);
                p.sendMessage("You stop volunteering for the mansion lookout.");
            }));
        } else {
            options.add(new DialogueOption("Volunteer to help the other gang", p -> {
                p.getAttributes().setBoolean(PARTNER_VOLUNTEER, true);
                p.sendMessage("Stay near Seth while the other player asks for help.");
            }));
        }
        options.add(DialogueOption.nevermind());
        player.start(dialogue(SETH).npc("You'll need a lookout before taking on Grip.")
                .option(options.toArray(DialogueOption[]::new)));
    }

    private void arrangePartner(boolean hire) {
        if (!needsPartner()) return;
        List<Player> partners = onlineOppositeGang();
        if (hire) {
            if (!partners.isEmpty()) {
                player.sendMessage("A member of the other gang is online. Ask them for help.");
                return;
            }
            if (!hasCoinsForPartner()) return;
            player.getItems().deleteItem(COINS, PARTNER_FEE);
        } else {
            Player helper = partners.stream().filter(p -> p.getAttributes().getBoolean(PARTNER_VOLUNTEER)
                    && p.getInstance() == player.getInstance() && p.getHeight() == player.getHeight()
                    && p.goodDistance(p.getX(), p.getY(), player.getX(), player.getY(), 5)).findFirst().orElse(null);
            if (helper == null) {
                player.sendMessage("Ask someone from the other gang to volunteer here.");
                return;
            }
            helper.getAttributes().setBoolean(PARTNER_VOLUNTEER, false);
            helper.sendMessage("You agree to keep watch while " + player.getDisplayName() + " deals with Grip.");
        }
        player.getAttributes().setBoolean(PARTNER_ASSISTANCE, true);
        player.start(dialogue(SETH).npc("Your lookout is arranged. You can deal with Grip."));
    }

    private boolean hasCoinsForPartner() {
        if (player.getItems().playerHasItem(COINS, PARTNER_FEE)) return true;
        player.sendMessage("You need 1,000 coins to hire Seth.");
        return false;
    }

    private boolean eligiblePartner() {
        return player.getQuesting().getShieldOfArravQuest().isQuestCompleted() && (phoenix() || blackArm());
    }

    private List<Player> onlineOppositeGang() {
        return PlayerHandler.getPlayers().stream().filter(p -> p != null && p != player
                        && !p.isDisconnected() && !p.isBot() && !p.isDead())
                .filter(p -> {
                    HeroesQuest quest = p.getQuesting().getHeroesQuest();
                    return quest.eligiblePartner() && (phoenix() ? quest.blackArm() : quest.phoenix());
                }).toList();
    }

    public boolean needsPartner() {
        return (phoenix() && (getStage() == PHOENIX_CHARLIE || getStage() == PHOENIX_GRIP)
                || blackArm() && getStage() == BLACK_GRIP)
                && !hasPartnerAssistance() && !owns(PETES_CANDLESTICK) && !owns(GRIPS_KEYRING);
    }

    private boolean hasPartnerAssistance() {
        return player.getAttributes().getBoolean(PARTNER_ASSISTANCE);
    }

    private void talkToAchietties(int id) {
        DialogueBuilder dialogue = dialogue(id);
        if (isQuestCompleted()) {
            player.start(dialogue.npc("Welcome back. The guild is open to you."));
        } else if (getStage() == 0) {
            player.start(dialogue.npc("We ask prospective members to prove themselves.")
                    .option(new DialogueOption("How can I join?", p -> offerStart(id)), DialogueOption.nevermind()));
        } else if (hasProofs()) {
            player.start(dialogue.npc("You've brought all three proofs.")
                    .option(new DialogueOption("Hand over the proofs", p -> finish()), DialogueOption.nevermind()));
        } else {
            player.start(dialogue.npc("Bring me a firebird feather, a cooked lava eel,",
                    "and a master thief's armband.")
                    .option(new DialogueOption("How do I handle the feather?", p -> p.start(dialogue(id)
                                    .npc("The firebird lives on Entrana.",
                                            "Ice gloves will let you pick up its feather.",
                                            "The Ice Queen lives beneath White Wolf Mountain."))),
                            new DialogueOption("Where can I get a lava eel?", p -> p.start(dialogue(id)
                                    .npc("Ask Gerrant in Port Sarim about lava eels.",
                                            "There's a fishing spot in Taverley Dungeon."))),
                            new DialogueOption("Where do I get an armband?", p -> p.start(dialogue(id)
                                    .npc("Ask your gang leader about becoming a master thief."))),
                            DialogueOption.nevermind()));
        }
    }

    private void offerStart(int id) {
        if (player.totalqp < QUEST_POINTS || !player.getQuesting().getShieldOfArravQuest().isQuestCompleted()
                || !LostCityQuest.hasCompletedLostCity(player)
                || player.getQuesting().getQuestList().stream().noneMatch(q ->
                        q.getName().equals("Dragon Slayer I") && q.isQuestCompleted())) {
            player.start(dialogue(id).npc("You need " + QUEST_POINTS + " quest points to apply.",
                    "Finish Shield of Arrav, Lost City,",
                    "and Dragon Slayer I first."));
            return;
        }
        if (!phoenix() && !blackArm()) {
            player.start(dialogue(id).npc("Speak to a gang leader in Varrock first."));
            return;
        }
        for (SkillLevel requirement : REQUIREMENTS) {
            int minimumXp = player.getPA().getXPForLevel(requirement.getLevel());
            if (player.playerXP[requirement.getSkill().getId()] < minimumXp) {
                player.start(dialogue(id).npc("You need more experience before you can join.",
                        "Check your quest journal for the skill levels."));
                return;
            }
        }
        player.start(dialogue(id).npc("Bring me a firebird feather, a cooked lava eel,",
                        "and a master thief's armband.")
                .option(new DialogueOption("I'll bring them", p -> advanceStage(STARTED)),
                        DialogueOption.nevermind()));
    }

    private void finish() {
        if (!isHunting() || !hasProofs()) return;
        player.getItems().deleteItem(FIRE_FEATHER, 1);
        player.getItems().deleteItem(LAVA_EEL, 1);
        player.getItems().deleteItem(THIEVES_ARMBAND, 1);
        giveQuestCompletionRewards();
        advanceStage(COMPLETE);
    }

    private void talkToLeader(int id) {
        boolean phoenix = id == STRAVEN;
        int handIn = phoenix ? PHOENIX_GRIP : BLACK_CANDLESTICK;
        int done = phoenix ? PHOENIX_ARMBAND : BLACK_ARMBAND;
        if (getStage() == STARTED) {
            player.start(dialogue(id).npc("To earn the rank, steal a candlestick",
                            "from Scarface Pete's mansion in Brimhaven.")
                    .option(new DialogueOption("How do I become a master thief?", p -> {
                        if (getStage() != STARTED) return;
                        advanceStage(phoenix ? PHOENIX_STRAVEN : BLACK_KATRINE);
                        p.start(dialogue(id).npc(phoenix ? "Ask Alfonse at the mansion about gherkins."
                                : "Tell Grubor the password is four-leaf clover."));
                    }), DialogueOption.nevermind()));
        } else if (getStage() == handIn && has(PETES_CANDLESTICK)) {
            player.start(dialogue(id).itemStatement(PETES_CANDLESTICK, "You offer Pete's candlestick.")
                    .exit(p -> {
                        if (getStage() != handIn || !has(PETES_CANDLESTICK)) return;
                        p.getItems().deleteItem(PETES_CANDLESTICK, 1);
                        if (grant(THIEVES_ARMBAND)) {
                            advanceStage(done);
                            p.start(dialogue(id).itemStatement(THIEVES_ARMBAND, "You receive your armband."));
                        }
                    }));
        } else if (getStage() == done && !owns(THIEVES_ARMBAND)) {
            offerItem(id, THIEVES_ARMBAND, done, done, "Your gang leader offers another armband.");
        } else {
            player.start(dialogue(id).npc("Pete keeps the candlestick in his mansion.",
                    "Speak to our contacts in Brimhaven."));
        }
    }

    private void talkToAlfonse(int id) {
        DialogueOption meals = new DialogueOption("What's on the menu?", p -> p.start(dialogue(id)
                .npc("Ask the cook about today's dishes.")));
        int stage = getStage();
        if (phoenix() && stage == PHOENIX_STRAVEN) {
            player.start(dialogue(id).option(meals,
                    new DialogueOption("Do you serve gherkins?", p -> {
                        if (getStage() != PHOENIX_STRAVEN) return;
                        advanceStage(PHOENIX_ALFONSE);
                        p.start(dialogue(id).npc("Speak to Charlie in the kitchen.",
                                "I can let you in through the service entrance.")
                                .exit(ignored -> admitToKitchen()));
                    }), DialogueOption.nevermind()));
        } else if (phoenix() && stage >= PHOENIX_ALFONSE && stage <= PHOENIX_GRIP) {
            player.start(dialogue(id).option(meals,
                    new DialogueOption("Can you let me into the kitchen?", p -> admitToKitchen()),
                    DialogueOption.nevermind()));
        } else {
            player.start(dialogue(id).option(meals, DialogueOption.nevermind()));
        }
    }

    private void admitToKitchen() {
        if (phoenix() && getStage() >= PHOENIX_ALFONSE && getStage() <= PHOENIX_GRIP
                && player.getHeight() == 0 && player.goodDistance(player.getX(), player.getY(), 2781, 3186, 3)) {
            player.getPA().movePlayer(2791, 3191, 0);
        }
    }

    private void talkToCharlie(int id) {
        if (!phoenix() || getStage() != PHOENIX_ALFONSE) {
            player.start(dialogue(id).npc("I'm busy preparing the next meal."));
            return;
        }
        player.start(dialogue(id).option(
                new DialogueOption("I need Pete's candlestick.", p -> {
                    if (getStage() != PHOENIX_ALFONSE) return;
                    advanceStage(PHOENIX_CHARLIE);
                    p.start(dialogue(id).npc("Grip carries the keyring for Pete's chest.",
                            "Push the loose wall west of the kitchen.",
                            "It leads to the west wing."));
                }), DialogueOption.nevermind()));
    }

    private void talkToGrubor(int id) {
        if (!blackArm() || getStage() != BLACK_KATRINE) {
            player.start(dialogue(id).npc(blackArm() && getStage() >= BLACK_HQ
                    ? "Trobert can give you the details." : "Who sent you?"));
            return;
        }
        player.start(dialogue(id).npc("What's the password?")
                .option(new DialogueOption("Four-leaf clover", p -> {
                    advanceStage(BLACK_HQ);
                    p.start(dialogue(id).npc("Go inside and speak to Trobert."));
                }), new DialogueOption("Lucky horseshoe", p -> p.start(dialogue(id)
                        .npc("You've got the wrong place."))), DialogueOption.nevermind()));
    }

    private void talkToTrobert(int id) {
        int stage = getStage();
        if (!blackArm() || stage < BLACK_HQ || stage > BLACK_MANSION || has(ID_PAPERS)) {
            player.start(dialogue(id).npc("I have no work for you right now."));
            return;
        }
        player.start(dialogue(id).npc("Pose as a guard to enter Pete's mansion.",
                        "Wear a black full helm, platebody and legs.")
                .option(new DialogueOption("I'll take the assignment.", p ->
                                offerItem(id, ID_PAPERS, stage, Math.max(BLACK_PAPERS, stage),
                                        "Trobert offers you the guard's ID papers.")),
                        DialogueOption.nevermind()));
    }

    private void talkToGarv(WorldObject door) {
        if (blackArm() && getStage() == BLACK_PAPERS && has(ID_PAPERS) && wearingDisguise()) {
            player.start(dialogue(GARV).npc("Those papers are in order. You can go in.")
                    .exit(p -> {
                        if (getStage() == BLACK_PAPERS && has(ID_PAPERS) && wearingDisguise()
                                && p.getHeight() == 0 && p.goodDistance(p.getX(), p.getY(), 2774, 3187, 3)) {
                            advanceStage(BLACK_MANSION);
                            if (door != null) p.getPA().movePlayer(2774, 3188, 0);
                        }
                    }));
        } else {
            player.start(dialogue(GARV).npc("The front entrance is for the mansion guards."));
        }
    }

    private void talkToGrip(NPC npc) {
        int id = npc.getNpcId();
        if (!blackArm() || getStage() < BLACK_MANSION || !isHunting()) {
            player.start(dialogue(id).npc("This is private property."));
            return;
        }
        if (getStage() == BLACK_MANSION) {
            player.start(dialogue(id).option(new DialogueOption("Hand over my ID papers", p -> {
                if (getStage() != BLACK_MANSION || !has(ID_PAPERS) || !nearGrip(npc)) {
                    p.sendMessage("Bring your ID papers to Grip.");
                    return;
                }
                p.getItems().deleteItem(ID_PAPERS, 1);
                advanceStage(BLACK_GRIP);
                talkToGrip(npc);
            }), DialogueOption.nevermind()));
            return;
        }
        player.start(dialogue(id).npc("You're here to help guard the mansion.")
                .option(new DialogueOption("Do you have a key for me?", p -> {
                    if (!nearGrip(npc) || !isHunting() || has(MISCELLANEOUS_KEY)) return;
                    if (grant(MISCELLANEOUS_KEY)) {
                        p.start(dialogue(id).itemStatement(MISCELLANEOUS_KEY, "Grip gives you a spare key."));
                    }
                }), DialogueOption.nevermind()));
    }

    private boolean nearGrip(NPC npc) {
        return !player.isDead() && !npc.isDead() && npc.getHealth().getCurrentHealth() > 0
                && player.getInstance() == npc.getInstance() && player.getHeight() == npc.getHeight()
                && player.goodDistance(player.getX(), player.getY(), npc.getX(), npc.getY(), 2);
    }

    private void talkToGerrant(int id) {
        player.start(dialogue(id).option(
                new DialogueOption("Ask about lava eels", p -> {
                    DialogueBuilder talk = dialogue(id).npc("Mix this slime into a harralander potion.",
                            "Use the oil on a fishing rod, then bring bait.");
                    if (!owns(OILY_FISHING_ROD) && !owns(BLAMISH_OIL) && !owns(BLAMISH_SNAIL_SLIME)) {
                        int stage = getStage();
                        talk.exit(ignored -> offerItem(id, BLAMISH_SNAIL_SLIME, stage, stage,
                                "Gerrant offers you some snail slime."));
                    }
                    p.start(talk);
                }), new DialogueOption("Trade", p -> p.getShops().openShop(22)), DialogueOption.nevermind()));
    }

    @Override
    public boolean handleItemOnItem(int first, int second) {
        if (pair(first, second, BLAMISH_SNAIL_SLIME, HARRALANDER_POTION_UNF)) {
            if (player.playerLevel[Skill.HERBLORE.getId()] < 25) {
                player.sendMessage("You need level 25 Herblore to make blamish oil.");
            } else if (replaceItems(first, second, BLAMISH_OIL)) {
                player.getPA().addSkillXPMultiplied(80, Skill.HERBLORE.getId(), true);
                player.sendMessage("You mix the slime into the potion.");
            }
            return true;
        }
        if (pair(first, second, BLAMISH_OIL, FISHING_ROD)) {
            if (replaceItems(first, second, OILY_FISHING_ROD)) {
                player.sendMessage("You coat the fishing rod with blamish oil.");
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {
        int id = object.getId();
        if (id == ICE_ROCK && object.getX() == 2838 && object.getY() == 3517) {
            if (option == 1) {
                player.sendMessage("The rocks conceal a way into the ice caves.");
            } else if (option == 2) {
                if (player.playerLevel[Skill.MINING.getId()] < 50 || Pickaxe.getBestPickaxe(player) == null) {
                    player.sendMessage("You need a pickaxe and level 50 Mining to clear the rocks.");
                } else {
                    player.getPA().movePlayer(2865, 9955, 0);
                }
            } else {
                return false;
            }
            return true;
        }
        if (option != 1) return false;
        if ((id == 2624 || id == 2625) && object.getX() == 2902
                && (object.getY() == 3510 || object.getY() == 3511)) {
            return !canEnterGuild(player);
        }
        if (id == MANSION_DOOR && object.getX() == 2774 && object.getY() == 3187) {
            if (player.getY() > 3187) {
                player.getPA().movePlayer(2774, 3186, 0);
            } else if (blackArm() && getStage() >= BLACK_MANSION) {
                player.getPA().movePlayer(2774, 3188, 0);
            } else {
                talkToGarv(object);
            }
            return true;
        }
        if (id == BLACK_HQ_DOOR && object.getX() == 2811 && object.getY() == 3170) {
            if (player.getX() < 2811 || blackArm() && getStage() >= BLACK_HQ) {
                player.getPA().movePlayer(player.getX() < 2811 ? 2812 : 2810, 3170, 0);
            } else {
                player.sendMessage("Grubor is expecting a password.");
            }
            return true;
        }
        if (id == KITCHEN_WALL && object.getX() == 2787 && object.getY() == 3190) {
            if (phoenix() && getStage() >= PHOENIX_CHARLIE) {
                player.getPA().movePlayer(2775, 3192, 0);
            } else {
                player.sendMessage("The wall won't budge.");
            }
            return true;
        }
        if (id == ICE_EXIT && object.getX() == ICE_EXIT_X && object.getY() == ICE_EXIT_Y) {
            player.getPA().movePlayer(2837, 3517, 0);
            return true;
        }
        return false;
    }

    @Override
    public boolean handleItemonObject(int itemId, WorldObject object) {
        if (itemId != GRIPS_KEYRING || (object.getId() != 2632 && object.getId() != 2633)
                || object.getX() != 2766 || object.getY() != 3199) return false;
        if (!isHunting() || !(phoenix() && getStage() == PHOENIX_GRIP
                || blackArm() && (getStage() == BLACK_GRIP || getStage() == BLACK_CANDLESTICK))) {
            return true;
        }
        if (!owns(PETES_CANDLESTICK) && has(GRIPS_KEYRING) && grant(PETES_CANDLESTICK)) {
            if (blackArm() && getStage() == BLACK_GRIP) advanceStage(BLACK_CANDLESTICK);
            player.start(new DialogueBuilder(player).itemStatement(PETES_CANDLESTICK,
                    "You unlock the chest and take Pete's candlestick."));
        }
        return true;
    }

    @Override
    public void handleNpcKilled(NPC npc) {
        switch (npc.getNpcId()) {
            case ICE_QUEEN -> dropOnce(npc, ICE_GLOVES);
            case ENTRANA_FIREBIRD -> {
                if (!isQuestCompleted()) dropOnce(npc, FIRE_FEATHER);
            }
            case GRIP -> {
                if (!canAttackGrip()) return;
                if (!owns(GRIPS_KEYRING) && !owns(PETES_CANDLESTICK)
                        && !Server.itemHandler.hasOwnedGroundItem(player, GRIPS_KEYRING)
                        && !player.getItems().addItem(GRIPS_KEYRING, 1, false)) {
                    Server.itemHandler.createGroundItem(player, GRIPS_KEYRING,
                            npc.getX(), npc.getY(), npc.getHeight(), 1);
                }
                if (getStage() == PHOENIX_CHARLIE) advanceStage(PHOENIX_GRIP);
            }
        }
    }

    public boolean canAttackGrip() {
        if (needsPartner()) return false;
        return phoenix() && (getStage() == PHOENIX_CHARLIE
                || getStage() == PHOENIX_GRIP && !has(GRIPS_KEYRING) && !owns(PETES_CANDLESTICK))
                || blackArm() && (getStage() == BLACK_GRIP || getStage() == BLACK_CANDLESTICK
                        && !has(GRIPS_KEYRING) && !owns(PETES_CANDLESTICK));
    }

    @Override
    public boolean handleItemClick(int itemId) {
        switch (itemId) {
            case DRAGON_BATTLEAXE:
            case DRAGON_BATTLEAXE_2:
            case DRAGON_MACE:
            case DRAGON_MACE_2:
                if (!isQuestCompleted()) {
                    player.sendMessage("You must have completed @blu@" + getName() + "@bla@ to wear this item.");
                    return true;
                }
                break;
        }
        return false;
    }

    public boolean canTakeFireFeather() {
        if (!isHunting() || owns(FIRE_FEATHER)) {
            player.sendMessage("It looks too hot, and you have no reason to take it.");
            return false;
        }
        int gloves = player.playerEquipment[Player.playerHands];
        if (gloves == ICE_GLOVES || gloves == SMITHS_GLOVES_I) return true;
        int health = player.getHealth().getCurrentHealth();
        int damage = Math.min(Math.max(1, health / 8), health - 1);
        if (damage > 0) player.appendDamage(null, damage, Hitmark.HIT);
        player.forcedChat("Ouch!");
        player.sendMessage("The feather is too hot. You need something cold.");
        return false;
    }

    public static boolean canEnterGuild(Player player) {
        if (player.getX() < 2902 || player.getQuesting().getHeroesQuest().isQuestCompleted()) return true;
        player.sendMessage("You must complete Heroes' Quest to enter the guild.");
        return false;
    }

    private boolean wearingDisguise() {
        return player.playerEquipment[Player.playerHat] == BLACK_FULL_HELM
                && player.playerEquipment[Player.playerChest] == BLACK_PLATEBODY
                && player.playerEquipment[Player.playerLegs] == BLACK_PLATELEGS;
    }

    private void dropOnce(NPC npc, int item) {
        if (!owns(item) && !Server.itemHandler.hasOwnedGroundItem(player, item)) {
            Server.itemHandler.createGroundItem(player, item, npc.getX(), npc.getY(), npc.getHeight(), 1);
        }
    }

    private boolean replaceItems(int first, int second, int result) {
        if (!has(first) || !has(second)) return false;
        player.getItems().deleteItem(first, 1);
        player.getItems().deleteItem(second, 1);
        player.getItems().addItem(result, 1);
        return true;
    }

    private boolean pair(int first, int second, int one, int two) {
        return first == one && second == two || first == two && second == one;
    }

    private boolean hasProofs() {
        return has(FIRE_FEATHER) && has(LAVA_EEL) && has(THIEVES_ARMBAND);
    }

    private void offerItem(int npc, int item, int stage, int next, String text) {
        player.start(dialogue(npc).itemStatement(item, text).exit(p -> {
            if (getStage() == stage && !has(item) && grant(item)) advanceStage(next);
        }));
    }

    private boolean grant(int item) {
        if (player.getItems().addItem(item, 1, false)) return true;
        player.sendMessage("Make room in your inventory and try again.");
        return false;
    }

    private boolean phoenix() {
        return player.getQuesting().getShieldOfArravQuest().isPhoenixGangMember();
    }

    private boolean blackArm() {
        return player.getQuesting().getShieldOfArravQuest().isBlackArmGangMember();
    }

    private boolean isHunting() {
        return getStage() >= STARTED && getStage() < COMPLETE;
    }

    private boolean has(int item) {
        return player.getItems().playerHasItem(item, 1);
    }

    private boolean owns(int item) {
        return has(item) || player.getItems().bankContains(item);
    }

    private String proof(int item, String text) {
        return has(item) ? "<str=1>" + text + "</str>" : text;
    }

    private DialogueBuilder dialogue(int npcId) {
        return new DialogueBuilder(player).setNpcId(npcId);
    }
}
