package io.xeros.content.achievement_diary.impl;

import java.util.EnumSet;
import java.util.Set;

import io.xeros.content.achievement_diary.StatefulAchievementDiary;
import io.xeros.model.entity.player.Player;

public final class ArdougneAchievementDiary extends StatefulAchievementDiary<ArdougneDiaryEntry> {
	
	public static final Set<ArdougneDiaryEntry> EASY_TASKS = EnumSet.of(
			ArdougneDiaryEntry.STEAL_CAKE, ArdougneDiaryEntry.WILDERNESS_LEVER,
			ArdougneDiaryEntry.TELEPORT_ESSENCE_ARD, ArdougneDiaryEntry.CROSS_THE_LOG,
			ArdougneDiaryEntry.MONKEY_MINDER);
	
	public static final Set<ArdougneDiaryEntry> MEDIUM_TASKS = EnumSet.of(ArdougneDiaryEntry.TELEPORT_ARDOUGNE, ArdougneDiaryEntry.PICKPOCKET_ARD, ArdougneDiaryEntry.IBANS_STAFF, ArdougneDiaryEntry.DRAGON_SQUARE);
	
	public static final Set<ArdougneDiaryEntry> HARD_TASKS = EnumSet.of(ArdougneDiaryEntry.STEAL_FUR, ArdougneDiaryEntry.PRAY_WITH_CHIVALRY, ArdougneDiaryEntry.CRAFT_DEATH, ArdougneDiaryEntry.ARDOUGNE_ROOFTOP);
	
	public static final Set<ArdougneDiaryEntry> ELITE_TASKS = EnumSet.of(ArdougneDiaryEntry.STEAL_GEM_ARD, ArdougneDiaryEntry.PICKPOCKET_HERO, ArdougneDiaryEntry.SUPER_COMBAT_ARD);
	
	public static final String NAME = "Ardougne area";
	public double easy_total = EASY_TASKS.size();
	public double med_total= MEDIUM_TASKS.size();
	public double hard_total = HARD_TASKS.size();
	public double elite_total = ELITE_TASKS.size();
	//updates the entire ardougne diary: progress bar, name, amount completed
	public void updateDiary() {

		player.ardougne_diary_done = (int) (easy_done() + med_done() + hard_done() + elite_done());
		player.ardougne_diary_total = (int)totalcompleted;
	}
	public double totalcompleted = easy_total + med_total + hard_total + elite_total;

	public double easy_done(){
		return amountOfDiaryDone(EASY_TASKS);
	}
	public double med_done(){
		return amountOfDiaryDone(MEDIUM_TASKS);
	}
	public double hard_done(){
		return amountOfDiaryDone(HARD_TASKS);
	}
	public double elite_done(){
		return amountOfDiaryDone(ELITE_TASKS);
	}
	public ArdougneAchievementDiary(Player player) {
		super(NAME, player);
	}
	
	public boolean hasCompleted(String difficulty) {
		switch (difficulty) {
		case "EASY":
			return achievements.containsAll(EASY_TASKS);
			
		case "MEDIUM":
			return achievements.containsAll(MEDIUM_TASKS);
			
		case "HARD":
			return achievements.containsAll(HARD_TASKS);
			
		case "ELITE":
			return achievements.containsAll(ELITE_TASKS);
		}
		return achievements.containsAll(EASY_TASKS);
	}
	
	/** Easy / medium / hard / elite Ardougne cloaks. */
	public static final int REWARD_EASY = 13121;
	public static final int REWARD_MEDIUM = 13122;
	public static final int REWARD_HARD = 13123;
	public static final int REWARD_ELITE = 13124;

	private static final String NPC_NAME = "Two-pints";

	@Override
	public void uponCompletion(ArdougneDiaryEntry achievement) {
		super.uponCompletion(achievement);
		// Just finished the last easy task — point players to Two-pints for the cloak.
		if (getEasy().contains(achievement) && hasDone(EntryDifficulty.EASY)) {
			sendAchievementDiaryMessages(
					"Congratulations! You have completed all of the easy tasks in the Ardougne Area. "
							+ "Speak to Two-pints at the Flying Horse Inn in Ardougne to claim your reward!");
		}
	}

	public void claimReward() {
		//EASY -> 13121
		if (!hasDone(EntryDifficulty.EASY)) {
			npcDialogue("Come back when you've completed the easy tasks of this area.");
			return;
		} else {
			if (!hasClaimed(EntryDifficulty.EASY)) {
				npcDialogue("Nice job, here have the tier 1 reward.");
				addReward(REWARD_EASY);
				claim(EntryDifficulty.EASY);
				return;
			} else {
				if (getCount(REWARD_EASY) == 0 && !hasClaimed(EntryDifficulty.MEDIUM)) {
					npcDialogue("Oh, you lost your reward? Don't worry, here you go.");
					addReward(REWARD_EASY);
					return;
				}
			}
		}
		
		//MEDIUM -> 13122
		if (hasDone(EntryDifficulty.EASY) && hasDone(EntryDifficulty.MEDIUM) && hasClaimed(EntryDifficulty.EASY)) {
			if (hasClaimed(EntryDifficulty.MEDIUM)) {
				if (getCount(REWARD_MEDIUM) == 0) {
					if (!hasClaimed(EntryDifficulty.HARD)) {
						npcDialogue("Oh, you lost your reward? Don't worry, here you go.");
						addReward(REWARD_MEDIUM);
						return;
					}
				}
			} else {
				if (player.getItems().playerHasItem(REWARD_EASY)) {
					npcDialogue("Nice one, I will upgrade that for you..");
					upgradeReward(REWARD_EASY, REWARD_MEDIUM);
					claim(EntryDifficulty.MEDIUM);
					return;
				} else {
					npcDialogue("Bring me the previous tier reward and I will upgrade it for you!");
					return;
				}
			}
		}
		
		//HARD -> 13123
		if (hasDone(EntryDifficulty.EASY) && hasDone(EntryDifficulty.MEDIUM) && hasDone(EntryDifficulty.HARD) && hasClaimed(EntryDifficulty.MEDIUM)) {
			if (hasClaimed(EntryDifficulty.HARD)) {
				if (getCount(REWARD_HARD) == 0) {
					if (!hasClaimed(EntryDifficulty.ELITE)) {
						npcDialogue("Oh, you lost your reward? Don't worry, here you go.");
						addReward(REWARD_HARD);
						return;
					}
				}
			} else {
				if (player.getItems().playerHasItem(REWARD_MEDIUM)) {
					npcDialogue("Nice one, I will upgrade that for you..");
					upgradeReward(REWARD_MEDIUM, REWARD_HARD);
					claim(EntryDifficulty.HARD);
					return;
				} else {
					npcDialogue("Bring me the previous tier reward and I will upgrade it for you!");
					return;
				}
			}
		}
		
		//ELITE -> 13124
		if (hasDone(EntryDifficulty.EASY) && hasDone(EntryDifficulty.MEDIUM) && hasDone(EntryDifficulty.HARD) && hasDone(EntryDifficulty.ELITE) && hasClaimed(EntryDifficulty.HARD)) {
			if (hasClaimed(EntryDifficulty.ELITE)) {
				if (getCount(REWARD_ELITE) == 0) {
					npcDialogue("Oh, you lost your reward? Don't worry, here you go.");
					addReward(REWARD_ELITE);
					return;
				}
			} else {
				if (player.getItems().playerHasItem(REWARD_HARD)) {
					npcDialogue("Nice one, I will upgrade that for you..");
					upgradeReward(REWARD_HARD, REWARD_ELITE);
					claim(EntryDifficulty.ELITE);
					return;
				} else {
					npcDialogue("Bring me the previous tier reward and I will upgrade it for you!");
					return;
				}
			}
		}
		
	}
	
	public void npcDialogue(String dialogue) {
		player.getDH().sendNpcChat1(dialogue, player.npcType, NPC_NAME);
		player.nextChat = -1;
	}
	public void addReward(int reward) {
		player.getItems().addItem(reward, 1);
		player.getDH().sendNpcChat1("Here you go, upgraded and ready to be used.", player.npcType, NPC_NAME);
	}
	public void upgradeReward(int reward, int upgrade) {
		player.getItems().replaceItem(player, reward, upgrade);
		player.getDH().sendNpcChat1("Here you go, upgraded and ready.", player.npcType, NPC_NAME);
	}
	public int getCount(int id) {
		return player.getItems().getItemCount(id, false);
	}

	@Override
	public Set<ArdougneDiaryEntry> getEasy() {
		return EASY_TASKS;
	}

	@Override
	public Set<ArdougneDiaryEntry> getMedium() {
		return MEDIUM_TASKS;
	}

	@Override
	public Set<ArdougneDiaryEntry> getHard() {
		return HARD_TASKS;
	}

	@Override
	public Set<ArdougneDiaryEntry> getElite() {
		return ELITE_TASKS;
	}
	
	int frameIndex;
	int amount = frameIndex == 3 || frameIndex == 6 || frameIndex == 9 ? 2 : 1;
	public final void display() {
		Set<ArdougneDiaryEntry> all = getAll();
		int[] frames = { 8148, 8149, 8150, 8151, 8153, 8154, 8155, 8156, 8158, 8159, 8160, 8161, 8163, 8164,
				8165, 8166, 8167, 8168, 8169, 8170, 8171, 8172, 8173, 8174, 8175, 8176, 8178, 8179, 8180, 8181,
				8182, 8183, 8184, 8185, 8186, 8187, 8188, 8189, 8190, 8191, 8192, 8193, 8194 };


		player.getPA().resetQuestInterface();
		frameIndex = 0;
		
		player.getPA().sendFrame126("@red@Ardougne Diary", 8144);
		player.getPA().sendFrame126("", 8145);
		player.getPA().sendFrame126(hasCompleted("EASY") ? "@blu@<str=1>Easy</str>" : "@blu@Easy", 8147);
		player.getPA().sendFrame126(hasCompleted("MEDIUM") ? "@blu@<str=1>Medium</str>" : "@blu@Medium", 8152);
		player.getPA().sendFrame126(hasCompleted("HARD") ? "@blu@<str=1>Hard</str>" : "@blu@Hard", 8157);
		player.getPA().sendFrame126(hasCompleted("ELITE") ? "@blu@<str=1>Elite</str>" : "@blu@Elite", 8162);
		
		all.forEach(entry -> {
			String description = entry.getDescription();
			
			/* %stage gets the current stage (e.g. 1)
			 * %maximumstage gets the maximum stage (e.g. 5)
			 * %totalstage gets both of these (e.g. 1/5)
			 */
			description = description.replace("%stagej", Integer.toString(getAbsoluteAchievementStage(entry)));
			description = description.replace("%maximumstage", Integer.toString(getMaximum(entry)));
			description = description.replace("%totalstage", (getAbsoluteAchievementStage(entry)) + "/" + getMaximum(entry));
			
			player.getPA().sendFrame126(hasDone(entry) ? "<str=0>" +description+ "</str>" : description, frames[frameIndex]);
			frameIndex += amount;
		});

		player.getPA().openQuestInterface();
	}

	@Override
	public int getMaximum(ArdougneDiaryEntry achievement) {
		return achievement.getMaximumStages();
	}

}