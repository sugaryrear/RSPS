package io.xeros.content.minigames.fight_cave;

import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement_diary.impl.KaramjaDiaryEntry;
import io.xeros.content.battlepass.Pass;
import io.xeros.content.collection_log.CollectionLog;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.event.eventcalendar.EventChallenge;
import io.xeros.content.events.monsterhunt.MonsterHunt;
import io.xeros.model.Direction;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ItemAssistant;
import io.xeros.util.Misc;
import io.xeros.util.task.TaskManager;

import java.util.List;

public class FightCave {

	private final Player player;
	private int killsRemaining;

	private JadNPC jad;

	public FightCave(Player player) {
		this.player = player;
	}

	public void spawn() {
		final int[][] type = Wave.getWaveForType(player);
		if(player.waveId >= type.length && player.fightCavesWaveType > 0 && Boundary.isIn(player, Boundary.FIGHT_CAVE)) {
			TaskManager.submit(7, () -> stop());
			return;
		}
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer event) {
                if(player == null) {
                    event.stop();
                    return;
                }
                if(type == Wave.LEVEL_1 || (player.waveId+1 == type.length))
                    new DialogueBuilder(player).npc(2180, DialogueExpression.DISTRESSED, "Watch out! Here comes Tztok-Jad!").send();


                event.stop();
            }

            @Override
            public void onStopped() {


            }
        }, 3);

		CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
			@Override
			public void execute(CycleEventContainer event) {
				if(player == null) {
					event.stop();
					return;
				}
				if(!Boundary.isIn(player, Boundary.FIGHT_CAVE)) {
					player.waveId = 0;
					player.fightCavesWaveType = 0;
					event.stop();
					return;
				}
				if(player.waveId >= type.length && player.fightCavesWaveType > 0) {
					onStopped();
					event.stop();
					return;
				}
				if(player.waveId != 0 && player.waveId < type.length) {
					if(type == Wave.LEVEL_1)
						player.sendMessage("Tztok-Jad will spawn soon.", 255);
					else
						player.sendMessage("You are now on wave "+(player.waveId + 1)+" of "+type.length+".", 255);


				}
				setKillsRemaining(type[player.waveId].length);
				for(int i = 0; i < getKillsRemaining(); i++) {
					int npcType = type[player.waveId][i];
					int index = Misc.random(Wave.SPAWN_DATA.length - 1);
					int x = (type == Wave.LEVEL_1 ? 2406 : Wave.SPAWN_DATA[index][0]);
					int y = (type == Wave.LEVEL_1 ? 5100 : Wave.SPAWN_DATA[index][1]);
					if (npcType == Wave.TZTOK_JAD) {
						jad = new JadNPC(npcType, new Position(x, y, player.heightLevel), player);
						if (type != Wave.LEVEL_1) {
							jad.setDefaultNpcStats(NPCSpawning.getStats(Wave.getHp(npcType), Wave.getAtk(npcType), Wave.getDef(npcType)));
							jad.maxHit = Wave.getMax(npcType);
							jad.walkingType = 1;
						}
						jad.attackEntity(player);
					} else {
						spawnWaveNpc(npcType, x, y, player.heightLevel);
					}
				}

				event.stop();
			}

			@Override
			public void onStopped() {


			}
		}, 10);
	}

	private NPC spawnWaveNpc(int npcId, int x, int y, int height) {
		return NPCSpawning.spawnNpcOld(player, npcId, x, y, height,
				1, Wave.getHp(npcId), Wave.getMax(npcId), Wave.getAtk(npcId), Wave.getDef(npcId), true, false);
	}

	public void onWaveNpcDeath(NPC npc) {
		if (npc.getNpcId() == Wave.TZ_KEK) {
			Position firstSpawn = findTzKekSpawnTile(npc, null);
			Position secondSpawn = findTzKekSpawnTile(npc, firstSpawn);
			if (spawnWaveNpc(Wave.TZ_KEK_SPAWN, firstSpawn.getX(), firstSpawn.getY(), firstSpawn.getHeight()) != null) {
				killsRemaining++;
			}
			if (spawnWaveNpc(Wave.TZ_KEK_SPAWN, secondSpawn.getX(), secondSpawn.getY(), secondSpawn.getHeight()) != null) {
				killsRemaining++;
			}
		}
		if (--killsRemaining == 0) {
			player.waveId++;
			spawn();
		}
	}

	private Position findTzKekSpawnTile(NPC npc, Position otherSpawn) {
		int height = npc.getHeight();
		var region = npc.getRegionProvider();
		for (Direction direction : Direction.values()) {
			if (direction == Direction.NONE) {
				continue;
			}
			int[] offset = direction.getDelta();
			int x = npc.getX() + (offset[0] > 0 ? npc.getSize() : offset[0]);
			int y = npc.getY() + (offset[1] > 0 ? npc.getSize() : offset[1]);
			Position tile = new Position(x, y, height);
			if (!tile.equals(otherSpawn) && !region.isBlocked(x, y, height) && !region.isOccupiedByNpc(x, y, height)) {
				return tile;
			}
		}
		return npc.getPosition();
	}

	public void leaveGame() {
		if (System.currentTimeMillis() - player.fightCaveLeaveTimer < 15000) {
			player.sendMessage("You cannot leave yet, wait a couple of seconds and try again.");
			return;
		}
		killAllSpawns();
		player.sendMessage("You have left the Fight Cave minigame.");
		player.getPA().movePlayer(2438, 5168, 0);
		player.fightCavesWaveType = 0;
		player.waveId = 0;
	}

	public void create(int type) {
		player.getPA().removeAllWindows();
		player.getPA().movePlayer(2413, 5117, player.getIndex() * 4);
		player.fightCavesWaveType = type;
		if(type == 1)
			player.sendMessage("Welcome to the Fight Cave minigame. TzTok-Jad will spawn soon.", 255);

		else
		player.sendMessage("Welcome to the Fight Cave minigame. Your first wave will start soon.", 255);
		player.waveId = 0;
		player.fightCaveLeaveTimer = System.currentTimeMillis();
		spawn();
	}
	public void stop() {
		if (player.fightCavesWaveType == 0 || !Boundary.isIn(player, Boundary.FIGHT_CAVE)
				|| player.waveId < Wave.getWaveForType(player).length) {
			return;
		}
		reward();
		killAllSpawns();
		player.getPA().movePlayer(2438, 5168, 0);
		player.getDH().sendItemStatement("Congratulations for finishing the Fight Caves!", FIRE_CAPE);
		player.waveInfo[player.fightCavesWaveType - 1] += 1;
		player.fightCavesWaveType = 0;
		player.waveId = 0;
		player.nextChat = 0;
		player.setRunEnergy(10000, true);
	}

	public void handleDeath() {

		player.getPA().movePlayer(2438, 5168, 0);
		player.getDH().sendStatement("Unfortunately you died on wave " + player.waveId + ". Better luck next time.");
		player.nextChat = 0;
		player.fightCavesWaveType = 0;
		player.waveId = 0;
		killAllSpawns();
	}

	public void killAllSpawns() {
		if (jad != null) {
			jad.despawnHealers();
			jad = null;
		}
		for (int i = 0; i < NPCHandler.npcs.length; i++) {
			NPC npc = NPCHandler.npcs[i];
			if (npc != null) {
				if (NPCHandler.isFightCaveNpc(npc)) {
					if (NPCHandler.isSpawnedBy(player, npc)) {
						npc.unregister();
					}
				}
			}
		}
	}

	public void gamble() {
		if (!player.getItems().playerHasItem(FIRE_CAPE)) {
			player.sendMessage("You do not have a firecape.");
			return;
		}
		player.getItems().deleteItem(FIRE_CAPE, 1);

		if (Misc.random(100) == 67 && PetHandler.awardPet(player, Items.TZREK_JAD)) {
			player.getCollectionLog().handleDrop(player, Npcs.TZTOK_JAD, Items.TZREK_JAD, 1);
			player.getCollectionLog().handleDrop(player, CollectionLog.PETS_ID, Items.TZREK_JAD, 1);
			PlayerHandler.executeGlobalMessage("[@red@PET@bla@] @cr20@<col=255> " + player.getDisplayName() + "</col> received a pet from <col=255>TzTok-Jad</col>.");
			player.getDH().sendDialogues(74, 2180);
		} else {
			player.getDH().sendDialogues(73, 2180);
		}
	}

	private static final int[] REWARD_ITEMS = { 6571, 6528, 11128, 6523, 6524, 6525, 6526, 6527, 6568, 6523, 6524, 6525, 6526, 6527, 6568 };

	public static final int FIRE_CAPE = Items.FIRE_CAPE;

	private static final List<Integer> COLLECTION_LOG_ITEMS = List.of(FIRE_CAPE, Items.TZREK_JAD);

	public static List<GameItem> getCollectionLogItems() {
		return COLLECTION_LOG_ITEMS.stream().map(GameItem::new).toList();
	}

	public static boolean isCollectionLogItem(int itemId) {
		return COLLECTION_LOG_ITEMS.contains(itemId);
	}

	public void restoreRecordedProgress() {
		if (player.getAchievements().getAmountRemaining(Achievements.Achievement.Jad_Task_EXPERT) > 0) {
			Achievements.increase(player, Achievements.Achievement.FIGHT_CAVES_VETERAN, 1);
			restoreLogItem(Npcs.TZTOK_JAD, FIRE_CAPE);
		}
		if (PetHandler.ownsPetItem(player, Items.TZREK_JAD)) {
			restoreLogItem(Npcs.TZTOK_JAD, Items.TZREK_JAD);
			restoreLogItem(CollectionLog.PETS_ID, Items.TZREK_JAD);
		}
	}

	private void restoreLogItem(int logId, int itemId) {
		CollectionLog log = player.getCollectionLog();
		List<GameItem> items = log.getCollections().get(String.valueOf(logId));
		if (items == null || items.stream().noneMatch(item -> item.getId() == itemId)) {
			log.handleDrop(player, logId, itemId, 1);
		}
	}

	public static final int TOKKUL = 6529;

	private void reward() {
		Achievements.increase(player, AchievementType.FIGHT_CAVES_ROUNDS, 1);
		player.getItems().addItemUnderAnyCircumstance(FIRE_CAPE, 1);
		player.getCollectionLog().handleDrop(player, Npcs.TZTOK_JAD, FIRE_CAPE, 1);
		switch (player.fightCavesWaveType) {
			case 1:
				player.getItems().addItemUnderAnyCircumstance(TOKKUL, 8032);
				player.getDiaryManager().getKaramjaDiary().progress(KaramjaDiaryEntry.COMPLETE_FIGHT_CAVES);
				if (MonsterHunt.isWantedNpc(Npcs.TZTOK_JAD)) {

					player.getItems().addItemUnderAnyCircumstance(TOKKUL, 5000);
				}
				break;
			case 2:
				player.getItems().addItemUnderAnyCircumstance(TOKKUL, 8032);
				player.getDiaryManager().getKaramjaDiary().progress(KaramjaDiaryEntry.COMPLETE_FIGHT_CAVES);

				break;
			case 3:
				player.getDiaryManager().getKaramjaDiary().progress(KaramjaDiaryEntry.COMPLETE_FIGHT_CAVES);
				player.getEventCalendar().progress(EventChallenge.COMPLETE_A_63_WAVE_FIGHT_CAVES);
				//TODO: give person "lava" skin color if they completed this (in changeappearance you can check if they completed the eventchallenge)
				//	int item = REWARD_ITEMS[Misc.random(REWARD_ITEMS.length - 1)];
				player.getItems().addItemUnderAnyCircumstance(TOKKUL, 8032);
				//	player.getItems().addItemUnderAnyCircumstance(item, 1);
				//PlayerHandler.executeGlobalMessage(player.getDisplayName() + " has completed 63 waves of jad and received " + ItemAssistant.getItemName(item) + ".");
				break;
		}
		player.getItems().addItemUnderAnyCircumstance(TOKKUL, (10000 * player.fightCavesWaveType) + Misc.random(5000));
	}

	public int getKillsRemaining() {
		return killsRemaining;
	}

	public void setKillsRemaining(int remaining) {
		this.killsRemaining = remaining;
	}

}
