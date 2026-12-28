package io.xeros.content.questing.magearena2;

import com.google.common.collect.Lists;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

import java.util.List;

public class MageArenaIIMiniquest extends Quest {



    public MageArenaIIMiniquest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Mage Arena II";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return Lists.newArrayList(
                new SkillLevel(Skill.MAGIC, 75)
        );
    }

    @Override
    public List<String> getJournalText(int stage) {
        List<String> lines = Lists.newArrayList();
        switch (stage) {
            case 0:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I can start this quest by speaking to @dre@Kolodion@bla@");
                lines.add("at the @dre@Mage Arena@bla@.");
                lines.addAll(getStartRequirementLines());
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("Kolodion tasked me with locating the artifacts");
                lines.add("from Derwen, Justiciar Zachariah, and Porazdir");
                lines.add("they can only be damaged by their respective gods'");
                lines.add("spells.'");
                break;
            case 2:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I helped Kolodion collect the three artifacts");
                lines.add("of the Gods and earned the ability to use them");
                lines.add("to imbue God capes");
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return 2;
    }

    @Override
    public boolean isQuestCompleted() {

        return getStage() >= getCompletionStage();
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList("Access to imbued God capes");
    }

    @Override
    public void giveQuestCompletionRewards() {

    }


    @Override
    public boolean handleNpcClick(NPC npc, int option) {
        return false;
    }

    @Override
    public boolean handleObjectClick(WorldObject object, int option) {


        return false;
    }

    @Override
    public boolean handleItemClick(int itemId) {



        return false;
    }

    @Override
    public void handleNpcKilled(NPC npc) {
    }


}

