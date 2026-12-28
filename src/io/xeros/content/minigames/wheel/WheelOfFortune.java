package io.xeros.content.minigames.wheel;

import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.items.GameItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WheelOfFortune {
    private static final Logger logger = LoggerFactory.getLogger(WheelOfFortune.class);

    private final int INTERFACE_ID = 23354;
    private final int WHEEL_INTERFACE_ID = 23354+2;
    private final int MODEL_COMPONENT_ID = 23354+27;
    private int[] rewards = {
            26545,  //hope perk
            4151,    //250k nomad
            693,    //50k nomad
            20238,  //Task system reset
            6828,   //smb
            13346,  //umb
            2901,   //black mask
            6792,   //serens key
            22885,  //kronos seed
            22883,  //iasor seed
            22881,  //attas
            20906,  //golpar
            20903,  //nox seed
            20909,  //buchu
            22869,  //celastrus
            13302,  //bank key
            20372,  //saradomin godsword (or)
            4205,   //concecration
            19720,  //occult neck (or)
            20366,  //torture (or)
            22249,  //anguish (or)
            22550,  //craw's bow
            21012,  //dhcb
            11283,  //dfs
            19493,  //zenyte
            12929,  //Serp helm
            21633,  //ancient wyvern
            12773,  //volcanic whip
            12774,  //frozen whip
            20784,  //dragon claws
            27624,  //ancient sceptre
            21006,  //kodai wand
            20716   //tomb of fire
    };
    private int[] rares = {
            2400,   //silverlight key
            22324,  //ghrazi rapier
            22875,  //hespori seed
            27285,  //eye of the corrupter
            33110,  //clepto maniac
            20788,  //row(i3)
            10559,  //healer icon
            10558,  //defender icon
            25985,  //elidinis ward
            26235,  //zaryte vambraces
            25916,  //dhcb (t)
            25918,  //dhcb (b)
            26714,  //arma helm (or)
            26715,  //arma chest (or)
            26716,  //arma skirt (or)
            22325,  //scythe of vitur
            26710,  //dragon warhammer (or)
            27690,  //voidwaker
            26718,  //bandos (or)
            26719,  //bandos (or)
            26720,  //bandos (or)
            22323,  //sang staff
            21018,  //ancestral
            21021,  //ancestral
            21024   //ancestral
    };
    private final Player player;
    private final int segments = 10;
    private final SecureRandom secureRandom = new SecureRandom();

    private int[] activeItems = null;
    private int winningIndex = -1;

    public WheelOfFortune(Player player) {
        this.player = player;
    }

    public void open() {
        player.getPA().showInterface(INTERFACE_ID);
        player.getPA().sendInterfaceHidden(23374, true);
        player.getPA().sendInterfaceHidden(23366, true);
        player.getPA().sendFrame126("Fortune spins: @whi@"+player.getFortuneSpins(), 76211);

    }

    public void start() {
        if(player.getFortuneSpins() <= 0) {
            player.sendMessage("You don't have any spins left.");
            return;
        }
        if (hasActiveGame()) {
            player.sendMessage("@red@The wheel is already spinning, wait for it to finish before spinning again");
            return;
        }
        try {
            initGame();
        } catch (Throwable t) {
            handleFailure("start", t);
        }
    }

    private void initGame() {
        activeItems = createRewards();
        winningIndex = secureRandom.nextInt(activeItems.length);

        player.getPA()
                .initWheelOfFortune(WHEEL_INTERFACE_ID, winningIndex, activeItems);
        player.FortuneSpins -= 1;
    }

    public void quickSpin(int amount) {
        if (amount <= 0) {
            player.sendMessage("You don't have any spin's available.");
            return;
        }
        if (player.getFortuneSpins() < amount) {
            player.sendMessage("You don't have any spin's available.");
            return;
        }
        for (int z = 0; z < amount; z++) {
            try {
                int[] items = createRewards();
                GameItem reward = new GameItem(items[secureRandom.nextInt(items.length)]);
                player.getItems().addItemUnderAnyCircumstance(reward.getId(), reward.getAmount());
                player.FortuneSpins -= 1;
                if (isRare(reward.getId())) {
                    announceRareReward(reward.getId());
                }
            } catch (Throwable t) {
                handleFailure("quick spin", t);
                break;
            }
        }

        player.sendMessage("[@red@FORTUNE@bla@] @cya@You have " + player.getFortuneSpins() + " remaining!");
    }

    public void onFinish(int index) {
        if (!hasActiveGame() || index != winningIndex) {
            return;
        }

        try {
            GameItem reward = getActiveReward();
            resetGame();

            player.getPA()
                    .sendInterfaceModel(MODEL_COMPONENT_ID, reward.getId(), 200);
            player.getPA().sendInterfaceHidden(23374, false);
            player.getPA().sendInterfaceHidden(23366, true);
            player.getItems().addItemUnderAnyCircumstance(reward.getId(), reward.getAmount());

            if (isRare(reward.getId())) {
                announceRareReward(reward.getId());
            }
        } catch (Throwable t) {
            handleFailure("finish", t);
        }
    }

    private int[] createRewards() {
        if (segments <= 0) {
            throw new IllegalStateException("Wheel of Fortune must have at least one segment.");
        }
        if (rewards.length < segments) {
            throw new IllegalStateException("Wheel of Fortune rewards are misconfigured.");
        }
        if (rares.length == 0) {
            throw new IllegalStateException("Wheel of Fortune rares are misconfigured.");
        }

        List<Integer> left = new ArrayList<>(Arrays.stream(rewards).boxed().toList());
        int[] newRewards = new int[segments];
        for (int i = 0; i < newRewards.length; i++) {
            newRewards[i] = left.remove(secureRandom.nextInt(left.size()));
        }
        newRewards[newRewards.length - 1] = randomRare();
        newRewards[newRewards.length - 6] = randomRare();
        return newRewards;
    }

    private int randomRare() {
        return rares[secureRandom.nextInt(rares.length)];
    }

    private GameItem getActiveReward() {
        if (!hasActiveGame()) {
            throw new IllegalStateException("No active Wheel of Fortune game.");
        }
        return new GameItem(activeItems[winningIndex]);
    }

    private boolean hasActiveGame() {
        return activeItems != null && winningIndex >= 0 && winningIndex < activeItems.length;
    }

    private boolean isRare(int itemId) {
        return Arrays.stream(rares).anyMatch(i -> i == itemId);
    }

    private void announceRareReward(int itemId) {
        PlayerHandler.executeGlobalMessage("@red@[Fortune]@blu@ " + player.getDisplayName() + " has just received a " + ItemDef.forId(itemId).getName() + "!");
    }

    private void resetGame() {
        activeItems = null;
        winningIndex = -1;
    }

    private void handleFailure(String action, Throwable t) {
        resetGame();
        logger.error("Wheel of Fortune {} failed for {}.", action, player.getStateDescription(), t);
        player.sendMessage("The Wheel of Fortune is temporarily unavailable.");
        player.getPA().sendInterfaceHidden(23374, true);
        player.getPA().sendInterfaceHidden(23366, true);
    }
}
