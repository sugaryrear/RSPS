package io.xeros.content.achievement_diary;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import io.xeros.model.entity.player.Player;
import io.xeros.util.Color;

/**
 * Represents an Achievement diary implementation
 * 
 * @author Kaleem
 * @version 1.1
 *
 * @param <T>
 *            Enumeration representing the various achievments a {@link Player}
 *            can get
 */
public abstract class AchievementDiary<T extends Enum<T>> {

	/**
	 * The name of this {@link AchievementDiary}
	 */
	private final String name;

	/**
	 * The {@link Player} object the {@link AchievementDiary} is responsible for
	 */
	protected final Player player;

	/**
	 * A {@link HashSet} representing the various {@link T} achievements the
	 * {@link #player} has
	 */
	protected final Set<T> achievements = new HashSet<>();
	public double amountOfDiaryDone(Set<T> entries) {
		double completed = 0;
		for (T entry : entries) {
			if (achievements.contains(entry)) {
				completed++;
			}
		}
		return completed;
	}
	/**
	 * Creates a new {@link AchievementDiary} implementation (should be effectively immutable)
	 * @param name
	 * 		The name of this {@link AchievementDiary}
	 * @param player
	 * 		
	 */
	public AchievementDiary(String name, Player player) {
		this.name = name;
		this.player = player;
	}

	public boolean complete(T achievement) {
		boolean success = achievements.add(achievement);
		if (success)
			uponCompletion(achievement);
		return success;
	}
	
	public final boolean nonNotifyComplete(T achievement) {
		return achievements.add(achievement);
	}

	public final boolean remove(T achievement) {
		return achievements.remove(achievement);
	}

	/**
	 * Soft max characters for a single chatbox sendMessage (excluding colour tags).
	 * Longer diary messages are word-wrapped across multiple lines.
	 */
	protected static final int SEND_MESSAGE_LINE_LENGTH = 80;

	public void uponCompletion(T achievement) {
		player.getPA().sendString(29469,"Diaries Completed: "+player.getDiariesCompleted()+"/"+player.getDiariesTotal());//diaries completed

		String message = "Well done! You have completed a task in the " + getName()
				+ ". Your Achievement Diary has been updated.";
		sendAchievementDiaryMessages(message);
	}

	/**
	 * Sends an achievement-diary chat message in {@link Color#ACHIEVEMENT_DIARY},
	 * splitting intelligently so each sendMessage stays within the line length rule.
	 */
	protected void sendAchievementDiaryMessages(String message) {
		for (String line : wrapSendMessage(message, SEND_MESSAGE_LINE_LENGTH)) {
			player.sendMessage(Color.ACHIEVEMENT_DIARY.wrap(line));
		}
	}

	/**
	 * Word-wraps plain text for sendMessage. Prefers breaking so a short trailing
	 * phrase like "Diary has been updated." can sit on its own line when the
	 * first line would otherwise run long (area name dependent).
	 */
	protected static List<String> wrapSendMessage(String text, int maxLen) {
		List<String> lines = new ArrayList<>();
		if (text == null || text.isEmpty()) {
			return lines;
		}
		// Prefer the OSRS-style split before "Diary has been updated." when it fits.
		String diaryTail = "Diary has been updated.";
		int diaryIdx = text.lastIndexOf(diaryTail);
		if (diaryIdx > 0) {
			String beforeDiary = text.substring(0, diaryIdx).trim();
			if (beforeDiary.length() <= maxLen) {
				lines.add(beforeDiary);
				lines.add(diaryTail);
				return lines;
			}
		}

		String[] words = text.split(" ");
		StringBuilder current = new StringBuilder();
		for (String word : words) {
			if (current.length() == 0) {
				current.append(word);
			} else if (current.length() + 1 + word.length() <= maxLen) {
				current.append(' ').append(word);
			} else {
				lines.add(current.toString());
				current = new StringBuilder(word);
			}
		}
		if (current.length() > 0) {
			lines.add(current.toString());
		}
		return lines;
	}

	public String getName() {
		return name;
	}

	public boolean hasDone(T entry) {
		return get(entry).isPresent();
	}

	public boolean hasDone(Set<T> entries) {
		boolean containsAll = true;
		for (T entry : entries) {
			if (!achievements.contains(entry)) {
				containsAll = false;
			}
		}
		return containsAll;
	}
	
	public void forEach(Consumer<T> action) {
		achievements.forEach(entry -> action.accept(entry));
	}

	public Optional<T> get(T entry) {
		return achievements.stream().filter(some -> some.equals(entry))
				.findAny();
	}
	
	public Set<T> getAchievements() {
		return achievements;
	}

	public Player getPlayer() {
		return player;
	}
}
