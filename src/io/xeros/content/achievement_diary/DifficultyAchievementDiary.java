package io.xeros.content.achievement_diary;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import io.xeros.model.entity.player.Player;

public abstract class DifficultyAchievementDiary<T extends Enum<T>> extends AchievementDiary<T> {
	   
    private final Set<EntryDifficulty> claimed = new HashSet<>();
   
    public enum EntryDifficulty {
        EASY,
        MEDIUM,
        HARD,
        ELITE;
    	
    	public static final ImmutableSet<EntryDifficulty> VALUES = Sets.immutableEnumSet(EnumSet.allOf(EntryDifficulty.class));
       
        public static Optional<EntryDifficulty> forString(String claim) {
            return VALUES.stream().filter(diff -> diff.name().equalsIgnoreCase(claim)).findAny();
        }

        public String displayName() {
            return name().toLowerCase();
        }

        /** Grammar article for chat: "an easy", "a medium", "a hard", "an elite". */
        public String article() {
            return this == EASY || this == ELITE ? "an" : "a";
        }
    }
 
    public DifficultyAchievementDiary(String name, Player player) {
        super(name, player);
    }
   
    public abstract Set<T> getEasy();
    public abstract Set<T> getMedium();
    public abstract Set<T> getHard();
    public abstract Set<T> getElite();

    @Override
    public void uponCompletion(T achievement) {
        player.getPA().sendString(29469, "Diaries Completed: " + player.getDiariesCompleted() + "/" + player.getDiariesTotal());

        EntryDifficulty difficulty = difficultyOf(achievement).orElse(EntryDifficulty.EASY);
        String message = "Well done! You have completed " + difficulty.article() + " " + difficulty.displayName()
                + " task in the " + getName() + ". Your Achievement Diary has been updated.";
        sendAchievementDiaryMessages(message);
    }

    public Optional<EntryDifficulty> difficultyOf(T achievement) {
        if (getEasy().contains(achievement)) {
            return Optional.of(EntryDifficulty.EASY);
        }
        if (getMedium().contains(achievement)) {
            return Optional.of(EntryDifficulty.MEDIUM);
        }
        if (getHard().contains(achievement)) {
            return Optional.of(EntryDifficulty.HARD);
        }
        if (getElite().contains(achievement)) {
            return Optional.of(EntryDifficulty.ELITE);
        }
        return Optional.empty();
    }
   
    public final boolean hasDone(EntryDifficulty difficulty) {
        if (difficulty == EntryDifficulty.EASY) {
            return hasDone(getEasy());
        }
        if (difficulty == EntryDifficulty.MEDIUM) {
            return hasDone(getMedium());
        }
        if (difficulty == EntryDifficulty.HARD) {
            return hasDone(getHard());
        }
        return hasDone(getElite());
    }
   
    public final boolean claim(EntryDifficulty difficulty) {
        return claimed.add(difficulty);
    }
    public final boolean hasClaimed(EntryDifficulty difficulty) {
        return claimed.contains(difficulty);
    }
   
    public final Set<T> getAll() {
        Set<T> set = new LinkedHashSet<>();
        set.addAll(getEasy());
        set.addAll(getMedium());
        set.addAll(getHard());
        set.addAll(getElite());
        return set;
    }
    
	public Set<EntryDifficulty> getClaimed() {
		return claimed;
	}
   
    public final boolean hasDoneEasy() {
        return hasDone(EntryDifficulty.EASY);
    }
   
    public final boolean hasDoneMedium() {
        return hasDone(EntryDifficulty.MEDIUM);
    }
   
    public final boolean hasDoneHard() {
        return hasDone(EntryDifficulty.HARD);
    }
   
    public final boolean hasDoneElite() {
        return hasDone(EntryDifficulty.ELITE);
    }
   
    public final boolean hasDoneAll() {
        boolean hasDone = hasDoneEasy() && hasDoneMedium() && hasDoneHard() && hasDoneElite();
        return hasDone;
    }
 
}