package io.xeros.content.minigames.magetrainingarena;

import java.util.Random;

import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.magic.NonCombatSpellData;
import io.xeros.model.SoundType;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.util.Misc;

public class Graveyard {

    private final Player player;
    private int bonesCollected = 0;
    private int fruitDeposited = 0;
    private boolean graveyardEventRunning = false;

    public Graveyard(Player player) {
        this.player = player;
    }

    // Call this when player enters the graveyard boundary
    public void enterGraveyard() {
        player.getPA().movePlayer(3364, 9639, 1);
        if (graveyardEventRunning) {
            return;
        }
        graveyardEventRunning = true;
        updateInterface();

        // Submit an event that only runs for this player
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                // Check if player is still in graveyard
                if (!Boundary.isIn(player, Boundary.MAGE_TRAINING_ARENA_GRAVEYARD)) {
                    graveyardEventRunning = false;
                    container.stop();
                    return;
                }

                // Apply damage every 12 ticks (can be adjusted)
                if (container.getTotalTicks() % 12 == 0) {
                    applyDamage();
                    updateInterface();
                }
            }
        }, 1);
    }

    // Call this when player exits the graveyard boundary
    public void exitGraveyard() {
        graveyardEventRunning = false;
    }

    private void applyDamage() {
        // ~50% chance each pulse
        if (Misc.random(1) == 0) {
            player.gfx0(520);
            player.appendDamage(null, 2, Hitmark.HIT);
        }
    }

    public void updateInterface() {
        player.getPA().sendFrame126("" + player.graveyardPoints, 15935);
        player.getPA().walkableInterface(15931);
    }

	public void searchBonePile(int objectID) {
		int index = bonesCollected / 4;
		if (index >= items.length) {
			index = items.length - 1;
		}
		if (player.getItems().freeSlots() <= 0) {
			player.sendMessage("You don't have enough space in your inventory.");
			return;
		}
		player.getItems().addItem(items[index], 1);
		bonesCollected = (bonesCollected + 1) % (items.length * 4);
	}

	/**
	 * @param spellID 52 = bones to bananas, 53 = bones to peaches (2006scape-style indices)
	 */
	public void bonesToFood(int spellID) {
		int levelReq = spellID == 52 ? 15 : 60;
		int xp = spellID == 52 ? 25 : 36;
		int[] runes = { 557, 555, 561 };
		int[] amounts = spellID == 52 ? new int[] { 2, 2, 1 } : new int[] { 4, 4, 2 };

		if (player.playerLevel[Player.playerMagic] < levelReq) {
			player.sendMessage("You need a magic level of " + levelReq + " to cast this spell.");
			return;
		}
		if (spellID == 53 && !player.unlockedBonesToPeaches) {
			player.sendMessage("You haven't unlocked this spell yet.");
			return;
		}
		if (!NonCombatSpellData.consumeRunesOnCast(player, runes, amounts)) {
			return;
		}

		player.startAnimation(722);
		player.gfx100(141);
		player.getPA().addSkillXPMultiplied(xp, Player.playerMagic, true);
		player.getPA().refreshSkill(Player.playerMagic);
		player.getPA().sendFrame106(6);
		player.getPA().sendSound(114, SoundType.SOUND);

		int fruitId = spellID == 52 ? 1963 : 6883;
		for (int i = 0; i < items.length; i++) {
			int amount = player.getItems().getItemAmount(items[i]);
			if (amount > 0) {
				player.getItems().deleteItem(items[i], amount);
				player.getItems().addItem(fruitId, amount * values[i]);
			}
		}
	}

	public void depositFood() {
		int amount = player.getItems().getItemAmount(1963);
		amount += player.getItems().getItemAmount(6883);
		if (amount <= 0) {
			player.sendMessage("You have no bananas or peaches to deposit.");
			return;
		}
		player.getItems().deleteItem(1963, player.getItems().getItemAmount(1963));
		player.getItems().deleteItem(6883, player.getItems().getItemAmount(6883));
		fruitDeposited += amount;
		while (fruitDeposited >= 16) {
			int reward = rewards[random.nextInt(rewards.length)];
			if (!player.getItems().addItem(reward, 1)) {
				player.getItems().addItemToBankOrDrop(reward, 1);
			}
			player.graveyardPoints++;
			fruitDeposited -= 16;
		}
        updateInterface();
		player.sendMessage("You deposit the fruit. " + (16 - fruitDeposited) + " more until your next point.");
	}

	public void clearItems() {
		for (int item : items) {
			player.getItems().deleteItem(item, player.getItems().getItemAmount(item));
		}
		player.getItems().deleteItem(1963, player.getItems().getItemAmount(1963));
		player.getItems().deleteItem(6883, player.getItems().getItemAmount(6883));
	}

	public static int[] items = { 6904, 6905, 6906, 6907 };
	public static int[] values = { 1, 2, 3, 4 };
	public static int[] rewards = { 555, 557, 561, 560, 565 };

	public static int ticks = 0;
	private static final Random random = new Random();

	public static void process() {
		for (Player p : PlayerHandler.getPlayers()) {
			updateInterface(p);
		}
		if (++ticks % 12 == 0) {
			for (Player p : PlayerHandler.getPlayers()) {
				if (!Boundary.isIn(p, Boundary.MAGE_TRAINING_ARENA_GRAVEYARD)) {
					continue;
				}
				applyDamage(p);
				updateInterface(p);
			}
		}
	}

	public static void applyDamage(Player player) {
		// ~50% chance each pulse (fixed from source nextInt(1) which was always true)
		if (Misc.random(1) == 0) {
			player.gfx0(520);
			player.appendDamage(null, 2, Hitmark.HIT);
		}
	}

	public static void updateInterface(Player player) {
		player.getPA().sendFrame126("" + player.graveyardPoints, 15935);
		player.getPA().walkableInterface(15931);
	}
}
