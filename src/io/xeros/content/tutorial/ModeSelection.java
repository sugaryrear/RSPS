package io.xeros.content.tutorial;

import io.xeros.content.itemskeptondeath.ItemsKeptOnDeathInterface;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.items.GameItem;

import java.util.Arrays;
import java.util.Optional;

public class ModeSelection {

    private static final int CONFIRM_BUTTON = 165179;
    public static final int INTERFACE_ID = 42400;
    private static final int GAME_MODE_SETUP_SELECTION_CONFIG = 1372;

    private final Player player;

    private ModeType modeType = ModeType.STANDARD;
    private Right selectedRight = Right.PLAYER; // <-- ADD THIS

    public ModeSelection(Player player) {
        this.player = player;
    }

    public void openInterface() {
        modeType = ModeType.STANDARD;
        selectedRight = Right.PLAYER; // <-- RESET
        player.getPA().sendConfig(GAME_MODE_SETUP_SELECTION_CONFIG, 0);
        player.getPA().sendFrame248(INTERFACE_ID, 3213);
    }

    public boolean clickButton(int buttonId) {
        if (buttonId == CONFIRM_BUTTON) {
            TutorialDialogue.selectedMode(player, modeType);
            return true;
        }

        Optional<Button> button = Arrays.stream(Button.values())
                .filter(b -> b.buttonId == buttonId)
                .findFirst();

        button.ifPresent(this::select);
        return button.isPresent();
    }

    private void select(Button button) {
        player.getPA().sendConfig(GAME_MODE_SETUP_SELECTION_CONFIG, button.ordinal());
        modeType = button.type;
        selectedRight = button.right; // <-- LINK MODE -> RIGHT
    }

    // <-- ADD GETTERS so TutorialDialogue.finish() can read the choice
    public ModeType getSelectedModeType() {
        return modeType;
    }

    public Right getSelectedRight() {
        return selectedRight;
    }

    private enum Button {
        STANDARD(ModeType.STANDARD, Right.PLAYER, 165183),
        ROGUE(ModeType.ROGUE, Right.ROGUE, 94_248),

        IRONMAN(ModeType.IRON_MAN, Right.IRONMAN, 165162),
        HARDCORE_IRONMAN(ModeType.HC_IRON_MAN, Right.HC_IRONMAN, 165163),
        ULTIMATE_IRONMAN(ModeType.ULTIMATE_IRON_MAN, Right.ULTIMATE_IRONMAN, 165165),

        ROGUE_HARDCORE_IRONMAN(ModeType.ROGUE_HARDCORE_IRONMAN, Right.ROGUE_HARDCORE_IRONMAN, 95_004),
        GROUP_IRONMAN(ModeType.GROUP_IRONMAN, Right.GROUP_IRONMAN, 167137);

        private final ModeType type;
        private final Right right;
        private final int buttonId;

        Button(ModeType type, Right right, int buttonId) {
            this.type = type;
            this.right = right;
            this.buttonId = buttonId;
        }
    }
}