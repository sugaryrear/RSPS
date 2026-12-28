package io.xeros.content.questing.magearena1;

import com.google.common.collect.Lists;
import io.xeros.content.questing.Quest;
import io.xeros.content.skills.Skill;
import io.xeros.model.SkillLevel;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

import java.util.List;

public class MageArenaIMiniquest  extends Quest {



    public MageArenaIMiniquest(Player player) {
        super(player);
    }

    @Override
    public String getName() {
        return "Mage Arena I";
    }

    @Override
    public List<SkillLevel> getStartRequirements() {
        return Lists.newArrayList(
                new SkillLevel(Skill.MAGIC, 60)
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
                lines.add("I can start this quest by speaking to @dre@Kolodionbla@");
                lines.add("at the @dre@Mage Arena@bla@.");
                lines.addAll(getStartRequirementLines());
                break;
            case 1:
                lines.add("");
                lines.add("");
                lines.add("");
                lines.add("I defeated Kolodion and gained access to the");
                lines.add("God spells and capes.");
                break;
        }
        return lines;
    }

    @Override
    public int getCompletionStage() {
        return 1;
    }

    @Override
    public boolean isQuestCompleted() {

        return getStage() >= getCompletionStage();
    }

    @Override
    public List<String> getCompletedRewardsList() {
        return Lists.newArrayList("Access to the God spells and capes");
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
        if(npc.getNpcId() == 1609) {
            incrementStage();
            giveQuestCompletionRewards();
        }
    }


}

