package io.xeros.content.skills.fletching;

import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.skills.Skill;
import io.xeros.model.cycleevent.Event;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;



public class MakeDartEvent extends Event<Player> {

    private FletchableDart d = null;

    private boolean fletchingKnifeApplied;

    public MakeDartEvent(Player att, FletchableDart a) {
        super("skilling", att, 1);
        this.d = a;
    }
    @Override
    public void execute() {
        if (attachment == null || attachment.isDisconnected() || attachment.getSession() == null) {
            stop();
            return;
        }
        if (d == null) {
            stop();
            return;
        }
        if (Misc.random(300) == 0 && attachment.getInterfaceEvent().isExecutable()) {
            attachment.getInterfaceEvent().execute();
            super.stop();
            return;
        }
        if (!attachment.getItems().playerHasItem(314, 10)) {
            attachment.sendMessage("You need at least 10 feathers to do this.");
            attachment.getPA().removeAllWindows();
            stop();
            return;
        }
        if (!attachment.getItems().playerHasItem(d.getId(), 10)) {
            attachment.sendMessage("You need at least 10 dart tips to do this.");
            attachment.getPA().removeAllWindows();
            stop();
            return;
        }
        if (attachment.getItems().freeSlots() < 1) {
            attachment.sendMessage("You need at least 1 free slot to do this.");
            attachment.getPA().removeAllWindows();
            stop();
            return;
        }
        int amt = 10;
//        if (attachment.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38081) && Misc.random(0, 100) <= 10) {
//            amt *= 2;
//        }
        Achievements.increase(attachment, AchievementType.FLETCH, 1);
        attachment.getItems().deleteItem2(314, 10);
        attachment.getItems().deleteItem2(d.getId(), 10);
        attachment.getItems().addItem(d.getReward(), amt);
        attachment.getPA().addSkillXPMultiplied( 10 * d.getExperience(), Skill.FLETCHING.getId(), true);
        if (!fletchingKnifeApplied) {
            Fletching.applyFletchingKnifeSpeed(this, attachment);
            fletchingKnifeApplied = true;
        }
    }
}
