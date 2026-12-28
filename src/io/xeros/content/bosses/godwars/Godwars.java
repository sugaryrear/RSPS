package io.xeros.content.bosses.godwars;

import io.xeros.Server;
import io.xeros.content.bosses.nex.NexEncounter;
import io.xeros.content.skills.Skill;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerAssistant;
import io.xeros.util.Misc;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static io.xeros.model.Items.ECUMENICAL_KEY;

public class Godwars {

    private static final int PRAYER_ALTAR_COOLDOWN_TICKS = Misc.toCycles(10, TimeUnit.MINUTES);
	private static final int NEX_EXIT_X = 2905;
	private static final int NEX_EXIT_Y = 5203;
	private static final int NEX_EXIT_HEIGHT = 0;

	public static final Boundary GODWARS_AREA = new Boundary(2819, 5255, 2942, 5375);

	private final Player player;
	private Map<God, Integer> killcount;
	private boolean nexEntryPending;

	public Godwars(Player player) {
		this.player = player;
		//initialize();
	}

	/**
	 * Sets all killcount values to 0.
	 */
	public void initialize() {
//		killcount = new HashMap<>();
//		for (God god : God.values()) {
//			killcount.put(god, 0);
//		}
	}

	/**
	 * Handles entering a boss room.
	 *
	 * @param god The god to which the room belongs to.
	 */
	public void enterBossRoom(God god) {
		if (god == God.ZAROS) {
			if (nexEntryPending) {
				return;
			}
			nexEntryPending = true;
		}
		if (!consumeBossRoomEntryCost(god)) {
			if (god == God.ZAROS) {
				nexEntryPending = false;
			}
			return;
		}

		int previousHeight = player.heightLevel;

		switch (god) {
			case SARADOMIN:
				player.getPA().movePlayer(2907, 5265, getInstanceHeight());
				break;
			case ZAMORAK:
				player.getPA().movePlayer(2925, 5331, getInstanceHeight() + 2);
				break;
			case BANDOS:
				player.getPA().movePlayer(2864, 5354, getInstanceHeight() + 2);
				break;
			case ARMADYL:
				player.getPA().movePlayer(2839, 5296, getInstanceHeight() + 2);
				break;
			case ZAROS:
				enterNexRoom();
				break;
		}
		if (player.heightLevel != previousHeight) {
			Server.itemHandler.reloadItems(player);
		}
	}

	private void enterNexRoom() {
		player.resetWalkingQueue();
		player.getPA().sendScreenFade("", 1, 1);
		CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
			@Override
			public void execute(CycleEventContainer container) {
				container.stop();
				if (!player.isRegistered()) {
					return;
				}

				player.getPA().movePlayer(2910, 5203, getInstanceHeight());
				player.getPA().sendScreenFade("", -1, 1);
				player.nexEncounterStartTick = Server.getTickCount();
				nexEntryPending = false;
				NexEncounter.onPlayerEnteredRoom(player);
			}
		}, 2);
	}

	public boolean consumeBossRoomEntryCost(God god) {
		// IMPORTANT: KC_REQUIRED is static; don't mutate it per-player (that leaks to other players).

        int kcRequired = getKcRequired();

        int kcforwhichgod = god == God.ARMADYL ? player.gwdkc[0]
				: god == God.SARADOMIN ? player.gwdkc[1]
				: god == God.BANDOS ? player.gwdkc[2]
				: god == God.ZAMORAK ? player.gwdkc[3]
				: player.gwdkc[4];

		// If they have a key, consume the key and DO NOT deduct KC.
		if (player.getItems().playerHasItem(ECUMENICAL_KEY)) {
			player.getItems().deleteItem(ECUMENICAL_KEY, 1);
		} else if (kcforwhichgod >= kcRequired) {
			if (kcRequired > 0) {
				switch (god) {
					case ARMADYL -> player.gwdkc[0] -= kcRequired;
					case SARADOMIN -> player.gwdkc[1] -= kcRequired;
					case BANDOS -> player.gwdkc[2] -= kcRequired;
					case ZAMORAK -> player.gwdkc[3] -= kcRequired;
					case ZAROS -> player.gwdkc[4] -= kcRequired;
				}
			}
		} else {
			player.sendMessage("You need to kill " + (kcRequired - kcforwhichgod
					+ " more " + Misc.capitalizeJustFirst(god.name())
					+ " creatures before you can enter."));
			return false;
		}

		return true;
	}

    private int getKcRequired() {
        int kcRequired;
        if (player.amDonated >= 0 && player.amDonated < 20) {
            kcRequired = 20;
        } else if (player.amDonated >= 20 && player.amDonated < 50) {
            kcRequired = 15;
        } else if (player.amDonated >= 50 && player.amDonated < 100) {
            kcRequired = 10;
        } else if (player.amDonated >= 100 && player.amDonated < 250) {
            kcRequired = 7;
        } else if (player.amDonated >= 250 && player.amDonated < 500) {
            kcRequired = 5;
        } else if (player.amDonated >= 500 && player.amDonated < 750) {
            kcRequired = 1;
        } else {
            kcRequired = 0;
        }
        return kcRequired;
    }

    /**
	 * Returns the height level of the instance which the player should be teleported to.
	 *
	 * @return The height level of the instance.
	 */
	private int getInstanceHeight() {
//		if (player.getMode().isGroupIronman()) {
//			return 8;
//		} else if (player.getMode().isIronmanType()) {
//			return 4;
//		} else {
			return 0;
	//	}
	}

	/**
	 * Increases the amount of minions slain of a certain god.
	 *
	 * @param god The god of which the killcount should be increased.
	 */
	public void increaseKillcount(God god) {
		//System.out.println("god: "+god.name());
		//	killcount.put(god, killcount.get(god) + 1);
		if(god == God.ARMADYL)
			player.gwdkc[0] +=1;
		else if(god == God.SARADOMIN){
			player.gwdkc[1] +=1;
		}
		else if(god == God.BANDOS){
			player.gwdkc[2] +=1;
		}
		else if(god == God.ZAMORAK){
			player.gwdkc[3] +=1;
		}
		else if(god == God.ZAROS){
			player.gwdkc[4] +=1;
		}
	}
	public void increaseKillcountByTeleportationDevice(God god, int amount) {
	//	killcount.put(god, killcount.get(god) + amount);
	}

	/**
	 * Updates the killcount values on the interface.
	 */
	public void drawInterface() {
		PlayerAssistant assistant = player.getPA();
		assistant.sendFrame126(Integer.toString(player.gwdkc[0]), 70217);//armadyl
		assistant.sendFrame126(Integer.toString(player.gwdkc[1]), 70218);//saradomin
		assistant.sendFrame126(Integer.toString(player.gwdkc[2]), 70219);//bandos
		assistant.sendFrame126(Integer.toString(player.gwdkc[3]), 70220);//zamorak
		assistant.sendFrame126(Integer.toString(player.gwdkc[4]), 70221);//zaros
	}

	public void restorePrayerFromAltar() {
		if (player.gwdAltarTimer > 0) {
			int secondsRemaining = (player.gwdAltarTimer * 600 + 999) / 1000;
			player.sendMessage("You can operate this altar again in " + Misc.getTimeLeft(secondsRemaining) + ".");
			return;
		}

		int prayerSkill = Skill.PRAYER.getId();
		int maxPrayer = player.getPA().getLevelForXP(player.playerXP[prayerSkill]);
		if (player.playerLevel[prayerSkill] >= maxPrayer) {
			player.sendMessage("You already have full prayer points.");
			return;
		}

		player.startAnimation(645);
		player.playerLevel[prayerSkill] = maxPrayer;
		player.getPA().sendSound(169);
		player.getPA().refreshSkill(prayerSkill);
		player.gwdAltarTimer = PRAYER_ALTAR_COOLDOWN_TICKS;
		player.sendMessage("You recharge your prayer points.");
	}

	public void teleportFromAltar() {
		player.getPA().movePlayer(NEX_EXIT_X, NEX_EXIT_Y, NEX_EXIT_HEIGHT);
	}
}
