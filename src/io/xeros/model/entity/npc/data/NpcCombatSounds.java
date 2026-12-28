package io.xeros.model.entity.npc.data;

import com.google.gson.Gson;
import io.xeros.model.SoundType;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.concurrent.ThreadLocalRandom;

public final class NpcCombatSounds {

    private static final String RESOURCE = "/data/definitions/npc-combat-sounds.json";
    private static final Map<String, NpcSounds> SOUNDS = load();

    private NpcCombatSounds() {
    }

    public static void hit(NPC npc, Player attacker) {
        play(attacker, pick(npc, SoundKind.HIT, -1));
    }

    public static void attack(NPC npc, Player target, int animationId) {
        attack(npc, Collections.singleton(target), animationId);
    }

    public static void attack(NPC npc, Iterable<Player> targets, int animationId) {
        SoundEntry entry = pick(npc, SoundKind.ATTACK, animationId);
        if (entry == null || targets == null) {
            return;
        }
        for (Player target : targets) {
            play(target, entry);
        }
    }

    public static void death(NPC npc, Iterable<Player> listeners, int animationId) {
        SoundEntry entry = pick(npc, SoundKind.DEATH, animationId);
        if (entry == null || listeners == null) {
            return;
        }
        for (Player listener : listeners) {
            play(listener, entry);
        }
    }

    private static SoundEntry pick(NPC npc, SoundKind kind, int animationId) {
        if (npc == null) {
            return null;
        }
        NpcSounds npcSounds = SOUNDS.get(Integer.toString(npc.getNpcId()));
        int[][] entries = npcSounds == null ? null : npcSounds.forKind(kind);
        if (entries != null && entries.length > 0) {
            int[] selected = entries[ThreadLocalRandom.current().nextInt(entries.length)];
            return new SoundEntry(selected[0], selected[1]);
        }

        if (kind == SoundKind.ATTACK) {
            OptionalInt sound = NpcAttackAnimationSound.forAnimation(animationId);
            return sound.isPresent() ? new SoundEntry(sound.getAsInt(), 0) : null;
        }
        if (kind == SoundKind.DEATH) {
            OptionalInt sound = NpcDeathAnimationSound.forAnimation(animationId);
            return sound.isPresent() ? new SoundEntry(sound.getAsInt(), 0) : null;
        }
        return null;
    }

    private static void play(Player player, SoundEntry entry) {
        if (player == null || entry == null || player.isDisconnected()) {
            return;
        }
        int delayTicks = Math.round(entry.delay / 30.0f);
        if (delayTicks == 0) {
            player.getPA().sendSound(entry.soundId, SoundType.SOUND);
            return;
        }

        // The reference delay is in 20 ms client ticks; this server schedules on 600 ms world ticks.
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!player.isDisconnected()) {
                    player.getPA().sendSound(entry.soundId, SoundType.SOUND);
                }
                container.stop();
            }
        }, delayTicks);
    }

    private static Map<String, NpcSounds> load() {
        InputStream input = NpcCombatSounds.class.getResourceAsStream(RESOURCE);
        if (input == null) {
            throw new IllegalStateException("Missing NPC combat sound data: " + RESOURCE);
        }
        try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            SoundData data = new Gson().fromJson(reader, SoundData.class);
            if (data == null || data.npcs == null) {
                throw new IllegalStateException("Invalid NPC combat sound data: " + RESOURCE);
            }
            validate(data.npcs);
            return data.npcs;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load NPC combat sound data: " + RESOURCE, e);
        }
    }

    private static void validate(Map<String, NpcSounds> npcs) {
        for (Map.Entry<String, NpcSounds> entry : npcs.entrySet()) {
            try {
                if (Integer.parseInt(entry.getKey()) <= 0) {
                    throw new IllegalStateException("Invalid NPC id in combat sound data: " + entry.getKey());
                }
            } catch (NumberFormatException e) {
                throw new IllegalStateException("Invalid NPC id in combat sound data: " + entry.getKey(), e);
            }
            if (entry.getValue() == null) {
                throw new IllegalStateException("Missing sound entries for NPC " + entry.getKey());
            }
            validateEntries(entry.getKey(), "hit", entry.getValue().hit);
            validateEntries(entry.getKey(), "attack", entry.getValue().attack);
            validateEntries(entry.getKey(), "death", entry.getValue().death);
        }
    }

    private static void validateEntries(String npcId, String kind, int[][] entries) {
        if (entries == null) {
            return;
        }
        for (int[] entry : entries) {
            if (entry == null || entry.length != 2 || entry[0] <= 0 || entry[1] < 0) {
                throw new IllegalStateException("Invalid " + kind + " sound entry for NPC " + npcId);
            }
        }
    }

    private enum SoundKind {
        HIT,
        ATTACK,
        DEATH
    }

    private static final class SoundData {
        private Map<String, NpcSounds> npcs;
    }

    private static final class NpcSounds {
        private int[][] hit;
        private int[][] attack;
        private int[][] death;

        private int[][] forKind(SoundKind kind) {
            switch (kind) {
                case HIT:
                    return hit;
                case ATTACK:
                    return attack;
                case DEATH:
                    return death;
                default:
                    throw new IllegalStateException("Unhandled NPC sound kind: " + kind);
            }
        }
    }

    private static final class SoundEntry {
        private final int soundId;
        private final int delay;

        private SoundEntry(int soundId, int delay) {
            this.soundId = soundId;
            this.delay = delay;
        }
    }
}
