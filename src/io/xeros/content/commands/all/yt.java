package io.xeros.content.commands.all;

import io.xeros.content.commands.Command;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.referral.YoutuberReferralManager;
import io.xeros.content.ytmanager.YTManager;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;


public class yt extends Command {
    @Override
    public void execute(Player player, String commandName, String input) {
        if (player.getRights().isOrInherits(Right.ADMINISTRATOR) || player.getRights().isOrInherits(Right.YOUTUBER)) {
            if (player.getRights().isOrInherits(Right.STAFF_MANAGER)) {
                player.start(new DialogueBuilder(player).option("YouTube Management",
                        new DialogueOption("Open youtube voting page", YTManager::open),
                        new DialogueOption("Post youtube video", p -> {
                            p.getPA().closeAllWindows();
                            player.getPA().sendEnterString("Enter YouTube video ID or URL to add", YTManager::postVideo);
                        }),
                        new DialogueOption("Manage referral code", YoutuberReferralManager::open),
                        new DialogueOption("Delete video", p -> {
                            p.getPA().closeAllWindows();
                            player.getPA().sendEnterString("Enter youtube video ID to delete", YTManager::deleteVideo);
                        })));
            } else {
                player.start(new DialogueBuilder(player).option("YouTube Management",
                        new DialogueOption("Post youtube video", p -> {
                            p.getPA().closeAllWindows();
                            player.getPA().sendEnterString("Enter YouTube video ID or URL to add", YTManager::postVideo);
                        }),
                        new DialogueOption("Manage referral code", YoutuberReferralManager::open)));
            }
            return;
        }
        YTManager.open(player);
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return true;
    }
}
