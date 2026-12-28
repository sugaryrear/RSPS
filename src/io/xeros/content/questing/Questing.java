package io.xeros.content.questing;

import java.util.Collections;
import java.util.List;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import io.xeros.content.questing.MonkeyMadness.MonkeyMadnessQuest;
import io.xeros.content.questing.animalmagnetism.AnimalMagnetismQuest;
import io.xeros.content.questing.cooksassistant.CooksAssistantQuest;
import io.xeros.content.questing.curseoftheemptylord.CurseoftheEmptyLordMiniquest;
import io.xeros.content.questing.desertreasure.DesertTreasureQuest;
import io.xeros.content.questing.dragonslayeri.DragonSlayerIQuest;
import io.xeros.content.questing.dragonslayerii.DragonSlayerIIQuest;
import io.xeros.content.questing.druidicritual.DruidicRitualQuest;
import io.xeros.content.questing.dwarfcannon.DwarfCannonQuest;
import io.xeros.content.questing.hftd.HftdQuest;
import io.xeros.content.questing.heroes.HeroesQuest;
import io.xeros.content.questing.legendsquest.LegendsQuest;
import io.xeros.content.questing.lostcity.LostCityQuest;
import io.xeros.content.questing.magearena1.MageArenaIMiniquest;
import io.xeros.content.questing.magearena2.MageArenaIIMiniquest;
import io.xeros.content.questing.recipefordisaster.RecipeForDisasterQuest;
import io.xeros.content.questing.restlessghost.RestlessGhostQuest;
import io.xeros.content.questing.runemysteries.RuneMysteriesQuest;
import io.xeros.content.questing.shieldofarrav.ShieldOfArravQuest;
import io.xeros.content.questing.vampireslayer.VampireSlayerQuest;
import io.xeros.content.questing.waterfall.WaterfallQuest;
import io.xeros.model.SoundType;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

import static io.xeros.model.Items.*;

public class Questing {

    private static final List<Integer> QUEST_LIST_INTERFACE_IDS = Collections.unmodifiableList(Lists.newArrayList(
             10135, 7355, 7367,11132,18306,12852,7337,63004,63005,63006,63007,7356,7383,63008,7347,7350,7333,7335,7345,7363,7366));

    private final Player player;
    private final List<Quest> questList;
    private final WaterfallQuest waterfallQuest;
    private final MonkeyMadnessQuest monkeyMadnessQuest;
    private final CooksAssistantQuest cooksAssistantQuest;
    private final RuneMysteriesQuest runeMysteriesQuest;
    private final ShieldOfArravQuest shieldOfArravQuest;
    private final HeroesQuest heroesQuest;
    private final LegendsQuest legendsQuest;

    public Questing(Player player) {
        this.player = player;
        waterfallQuest = new WaterfallQuest(player);
        monkeyMadnessQuest = new MonkeyMadnessQuest(player);
        RecipeForDisasterQuest recipeForDisaster = new RecipeForDisasterQuest(player);
        cooksAssistantQuest = new CooksAssistantQuest(player, recipeForDisaster);
        runeMysteriesQuest = new RuneMysteriesQuest(player);
        shieldOfArravQuest = new ShieldOfArravQuest(player);
        heroesQuest = new HeroesQuest(player);
        legendsQuest = new LegendsQuest(player);
        questList = Collections.unmodifiableList(Lists.newArrayList(
                new HftdQuest(player),
                new DruidicRitualQuest(player),
                new LostCityQuest(player),
                monkeyMadnessQuest,
                recipeForDisaster,
                new DesertTreasureQuest(player),
                new RestlessGhostQuest(player),
                new CurseoftheEmptyLordMiniquest(player),
                new MageArenaIMiniquest(player),
                new MageArenaIIMiniquest(player),
                new AnimalMagnetismQuest(player),
                new DwarfCannonQuest(player),
                new DragonSlayerIQuest(player),
                new DragonSlayerIIQuest(player),
                new VampireSlayerQuest(player),
                waterfallQuest,
                cooksAssistantQuest,
                runeMysteriesQuest,
                shieldOfArravQuest,
                heroesQuest,
                legendsQuest
        ));
    }

    public MonkeyMadnessQuest getMonkeyMadnessQuest() {
        return monkeyMadnessQuest;
    }

    public void updateQuestList() {
        int limit = Math.min(questList.size(), QUEST_LIST_INTERFACE_IDS.size());
        for (int index = 0; index < limit; index++) {
            Quest quest = questList.get(index);

            String line = (quest.getStage() == 0)
                    ? quest.getName() // no prefix at all
                    : getQuestLineColor(quest) + quest.getName();

            player.getPA().sendString(line, QUEST_LIST_INTERFACE_IDS.get(index));
        }

        player.getPA().sendString("Quest Points: " + player.totalqp, 640);
    }

    private String getQuestLineColor(Quest quest) {
        int stage = quest.getStage();
        if (stage >= quest.getCompletionStage()) return "@gre@";
        return "@yel@";
    }

    private void openQuestJournal(Quest quest) {
        player.getPA().openQuestInterface(quest.getName(), quest.getJournalText(quest.getStage()));
    }

    protected void openQuestCompletedJournal(Quest quest) {
        player.questsCompleted++;
        List<String> awarded = quest.getCompletedRewardsList();
        Preconditions.checkState(awarded.size() > 0 && awarded.size() < 7, "Need 1-5 lines for awarded information.");
        // Use the same completion wording in the journal interface and chat for every quest.
        String completionText = "Congratulations, you have completed a quest: @blu@" + quest.getName();
        player.getPA().sendString(completionText, 12144);
        for (int index = 0; index < awarded.size(); index++)
            player.getPA().sendString(awarded.get(index), 12150 + index);
        for (int index = awarded.size(); index < 6; index++)
            player.getPA().sendString("", 12150 + index);
        player.getPA().sendString("", 12146);
        player.getPA().sendString("", 12147);
        player.getPA().showInterface(12140);
        player.getPA().sendQuickSong(quest == waterfallQuest || quest == runeMysteriesQuest
                ? 154 : quest == cooksAssistantQuest ? 152 : 29, 0);
        int itemoninterface = quest.getName().equalsIgnoreCase("horror from the deep") ? RUSTY_CASKET
                : quest.getName().equalsIgnoreCase("druidic ritual") ? RANARR_WEED
                : quest.getName().equalsIgnoreCase("lost city") ? DRAMEN_STAFF
                : quest.getName().equalsIgnoreCase("monkey madness") ? MONKEY
                : quest.getName().equalsIgnoreCase("recipe for disaster") ? ANTIQUE_LAMP
                : quest.getName().equalsIgnoreCase("desert treasure") ? ANCIENT_STAFF
                : quest.getName().equalsIgnoreCase("the restless ghost") ? GHOSTS_SKULL
                : quest.getName().equalsIgnoreCase("mage arena I") ? ZAMORAK_STAFF
                : quest.getName().equalsIgnoreCase("mage arena II") ? IMBUED_ZAMORAK_CAPE
                : quest.getName().equalsIgnoreCase("animal magnetism") ? AVAS_ATTRACTOR
                : quest.getName().equalsIgnoreCase("dwarf cannon") ? TOOLKIT
                : quest.getName().equalsIgnoreCase("curse of the empty lord") ? GHOSTLY_ROBE
                : quest.getName().equalsIgnoreCase("dragon slayer i") ? ELVARGS_HEAD
                : quest.getName().equalsIgnoreCase("dragon slayer ii") ? ELVARGS_HEAD
                : quest.getName().equalsIgnoreCase("vampyre slayer") ? STAKE
                : quest == waterfallQuest ? GLARIALS_URN
                : quest == cooksAssistantQuest ? CAKE
                : quest == runeMysteriesQuest ? AIR_TALISMAN
                : quest == heroesQuest ? THIEVES_ARMBAND
                : quest == legendsQuest ? CAPE_OF_LEGENDS
                : LAMP;
        player.getPA().itemOnInterface(12145, 240, itemoninterface);
        player.sendMessage(completionText);
        player.updatePlayerPanel();


    }

    public boolean clickButton(int buttonId) {
        for (int index = 0; index < QUEST_LIST_INTERFACE_IDS.size(); index++) {
            if (buttonId == QUEST_LIST_INTERFACE_IDS.get(index)) {
                if (questList.size() > index) {
                    openQuestJournal(questList.get(index));
                }

                return true;
            }
        }
        return false;
    }

    public boolean handleObjectClick(WorldObject object, int option) {
        for (Quest quest : questList) {
            if (quest.handleObjectClick(object, option)) {
                return true;
            }
        }
        return false;
    }

    public boolean handleItemonObject(int itemId, WorldObject object) {
        for (Quest quest : questList) {
            if (quest.handleItemonObject(itemId, object)) {
                return true;
            }
        }
        return false;
    }

    public boolean handleItemOnItem(int itemUsed, int useWith) {
        for (Quest quest : questList) {
            if (quest.handleItemOnItem(itemUsed, useWith)) {
                return true;
            }
        }
        return false;
    }

    public boolean handleItemClick(int itemId) {
        for (Quest quest : questList) {
            if (quest.handleItemClick(itemId)) {
                return true;
            }
        }
        return false;
    }
    public boolean handleNpcClick(NPC npc, int option) {
        if (cooksAssistantQuest.handleNpcClick(npc, option) || heroesQuest.handleNpcClick(npc, option)
                || legendsQuest.handleNpcClick(npc, option)) {
            return true;
        }
        for (Quest quest : questList) {
            if (quest == cooksAssistantQuest || quest == heroesQuest || quest == legendsQuest) {
                continue;
            }
            if (quest.handleNpcClick(npc, option)) {
                return true;
            }
        }
        return false;
    }

    public boolean handleItemOnNpc(NPC npc, int itemId) {
        return legendsQuest.handleItemOnNpc(npc, itemId);
    }

    public void handleNpcKilled(NPC npc) {
        questList.forEach(quest -> quest.handleNpcKilled(npc));
    }
    public void handleHelpTabActionButton(int button){
        questList.forEach(quest -> quest.handleHelpTabActionButton(button));
    }
    public void exchangeItemForPoints(Player player){
        questList.forEach(quest -> quest.exchangeItemForPoints(player));
    }
    public void updateQuestProgressOnLoad(String key, int value) {
        for (Quest quest : questList) {
            if (quest.getName().equalsIgnoreCase(key)) {
                quest.setStage(value);
                return;
            }
        }
    }

    public List<Quest> getQuestList() {
        return questList;
    }

    public WaterfallQuest getWaterfallQuest() {
        return waterfallQuest;
    }

    public CooksAssistantQuest getCooksAssistantQuest() {
        return cooksAssistantQuest;
    }

    public RuneMysteriesQuest getRuneMysteriesQuest() {
        return runeMysteriesQuest;
    }

    public ShieldOfArravQuest getShieldOfArravQuest() {
        return shieldOfArravQuest;
    }

    public HeroesQuest getHeroesQuest() {
        return heroesQuest;
    }

    public LegendsQuest getLegendsQuest() {
        return legendsQuest;
    }
}
