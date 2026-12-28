package io.xeros.content.bosses.vorkath;

import io.xeros.model.Animation;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.Arrays;


public class Vorkath {


	// Single source of truth for Vorkath loot placement.
	public static final int[] lootCoordinates = { 2272, 4058 };

	public static final int[] NPC_IDS = {8059, 8060};

	public static final Position SPAWN = new Position(2269, 4062);
	public static final Boundary RANDOM_SPAWN_BOUNDARY = new Boundary(2263, 4056, 2280, 4073);
	public static final Boundary RANDOM_SPAWN_EXCLUDED_BOUNDARY = new Boundary(2267, 4061, 2276, 4069);


	public static boolean isVorkathNpc(int npcId) {
		return Arrays.stream(NPC_IDS).anyMatch(id -> id == npcId);
	}

	public static boolean inVorkath(Player player) {
		return (player.absX > 2255 && player.absX < 2288 && player.absY > 4053 && player.absY < 4083);
	}

	public static void poke(Player player, NPC npc) {
		if(player.heightLevel == 0) {
			player.sendMessage("Vorkath isn't interested in fighting right now... try rejoining the instance.");
			return;
		}
		if (npc instanceof VorkathNPC vorkath) {
			vorkath.wakeUp(player);
			return;
		}
		npc.startAnimation(new Animation(7950));
		CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
			@Override
			public void execute(CycleEventContainer container) {
				npc.requestTransform(8060);
				npc.setFacePlayer(true);
			}

			@Override
			public void onStopped() {
			}
		}, 7);

	}

	public static void spawn(Player player) {
		VorkathNPC.spawnFor(player);
	}


	public static void enterInstance(Player player, int instance) {
		CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
			@Override
			public void execute(CycleEventContainer container) {
				if (player.absY == 4052 && player.absX != 2272) {
					player.setForceMovement(2272, 4054, 0, 10, "NORTH", 1660);
				}
				if (player.absY == 4052 && player.absX == 2272) {
					player.setForceMovement(player.absX, 4054, 0, 10, "NORTH", 839);
					player.getPA().movePlayer(player.absX, player.absY, player.getIndex() * 4);//prolly what lets you reset the npc if you tele out cuz it checks if npc is there or ?
					spawn(player);
					container.stop();
				}
			}

			@Override
			public void onStopped() {
			}
		}, 1);
	}

	public static void exit(Player player) {
		CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
			@Override
			public void execute(CycleEventContainer container) {
				if (player.absY == 4054 && player.absX != 2272) {
					player.setForceMovement(2272, 4052, 0, 10, "SOUTH", 1660);
				}
				if (player.absY == 4054 && player.absX == 2272) {
					player.setForceMovement(player.absX, 4052, 0, 10, "SOUTH", 839);
					player.getPA().movePlayer(player.absX, player.absY, 0);
					container.stop();
				}
			}

			@Override
			public void onStopped() {
			}
		}, 1);

	}

}
