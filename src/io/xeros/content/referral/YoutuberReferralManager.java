package io.xeros.content.referral;

import java.io.IOException;
import java.util.Optional;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.entity.player.Player;

public final class YoutuberReferralManager {

    private YoutuberReferralManager() {
    }

    public static void open(Player player) {
        Optional<ReferralCode> existingCode = ReferralCode.findByOwnerLogin(player.getLoginNameLower());
        String currentCode = existingCode.map(ReferralCode::getCode).orElse("None set");

        player.start(new DialogueBuilder(player)
                .statement(
                        "Your referral reward is fixed.",
                        ReferralCode.getDefaultYoutuberRewardDescription() + ".",
                        "Current code: " + currentCode + ".",
                        "Only you can change your personal code."
                )
                .option("Referral Code",
                        new DialogueOption(existingCode.isPresent() ? "Update my code" : "Create my code", YoutuberReferralManager::promptForCode),
                        DialogueBuilder.EXIT_DIALOGUE_OPTION));
    }

    private static void promptForCode(Player player) {
        player.getPA().closeAllWindows();
        player.getPA().sendEnterString("Enter your referral code (3-20 letters/numbers)", (plr, input) -> {
            boolean created = !ReferralCode.findByOwnerLogin(plr.getLoginNameLower()).isPresent();

            try {
                ReferralCode referralCode = ReferralCode.upsertYoutuberCode(plr, input);
                plr.sendMessage((created ? "Created" : "Updated") + " your referral code to '" + referralCode.getCode() + "'.");
                plr.sendMessage("Players who redeem it receive " + ReferralCode.getDefaultYoutuberRewardDescription() + ".");
            } catch (IllegalArgumentException exception) {
                plr.sendErrorMessage(exception.getMessage());
                open(plr);
            } catch (IOException exception) {
                plr.sendErrorMessage("Unable to save your referral code right now.");
            }
        });
    }

    public static boolean redeem(Player player, String code) {
        return EnterReferralDialogue.redeemReferralCode(player, code);
    }
}
