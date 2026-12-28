package io.xeros.content.bots;

import io.xeros.content.skills.Skill;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.mode.ExpMode;
import io.xeros.model.entity.player.mode.group.ExpModeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class CombatTrainingBot {

    public static final int EVENT_ID = 19031;
    public static final String BOT_ATTRIBUTE = "melee_combat_training_bot";

    private static final Logger logger = LoggerFactory.getLogger(CombatTrainingBot.class);
    private static final int TRAINING_X = 3240;
    private static final int TRAINING_Y = 3245;
    private static final int TRAINING_RADIUS = 24;
    private static final int MAX_NPC_COMBAT_LEVEL = 5;
    private static final int BRONZE_SCIMITAR = 1321;
    private static final int TROUT = 333;
    private static final int FOOD_AMOUNT = 12;
    private static final long TARGET_STALL_MILLIS = 45_000L;
    private static final long TARGET_RETRY_MILLIS = 60_000L;
    private static final long NO_TARGET_TIMEOUT_MILLIS = 60_000L;
    private static long startReservationExpiresAt;

    private CombatTrainingBot() {
    }

    public static boolean isTrainer(Player player) {
        return player != null && player.getAttributes().getBoolean(BOT_ATTRIBUTE, false);
    }

    public static synchronized boolean reserveStart() {
        long now = System.currentTimeMillis();
        if (now < startReservationExpiresAt) {
            return false;
        }
        startReservationExpiresAt = now + NO_TARGET_TIMEOUT_MILLIS;
        return true;
    }

    public static synchronized void releaseStartReservation() {
        startReservationExpiresAt = 0;
    }

    public static void initialize(Player bot) {
        releaseStartReservation();
        bot.setExpMode(new ExpMode(ExpModeType.OneTimes));
        bot.moveTo(new Position(TRAINING_X, TRAINING_Y, 0));

        if (!bot.getItems().isWearingItem(BRONZE_SCIMITAR)) {
            if (!bot.getItems().playerHasItem(BRONZE_SCIMITAR)
                    && !bot.getItems().addItem(BRONZE_SCIMITAR, 1)) {
                stopInitialization(bot, "could not obtain a bronze scimitar");
                return;
            }
            bot.getItems().equipItem(BRONZE_SCIMITAR, 1, Player.playerWeapon);
        }
        if (!bot.getItems().isWearingItem(BRONZE_SCIMITAR)) {
            stopInitialization(bot, "could not equip a bronze scimitar");
            return;
        }
        if (!bot.getItems().addItem(TROUT, FOOD_AMOUNT)) {
            stopInitialization(bot, "could not provision training food");
            return;
        }

        bot.getCombatConfigs().setAttackStyle(selectMeleeAttackStyle(
                bot.getLevelForXP(bot.playerXP[Skill.ATTACK.getId()]),
                bot.getLevelForXP(bot.playerXP[Skill.STRENGTH.getId()]),
                bot.getLevelForXP(bot.playerXP[Skill.DEFENCE.getId()])));
        bot.getAttributes().setBoolean(BOT_ATTRIBUTE, true);
        CycleEventHandler.getSingleton().addEvent(
                EVENT_ID, bot, new TrainingEvent(bot), 1);
        logger.info("Started melee combat training bot {} at {},{}.",
                bot.getLoginName(), TRAINING_X, TRAINING_Y);
    }

    private static void stopInitialization(Player bot, String reason) {
        logger.error("Could not initialize melee combat training bot {}: {}.", bot.getLoginName(), reason);
        bot.forceLogout();
    }

    static int selectMeleeAttackStyle(int attack, int strength, int defence) {
        if (attack <= strength && attack <= defence) {
            return 0;
        }
        if (strength <= defence) {
            return 1;
        }
        return 3;
    }

    static boolean isSupportedNpc(String name, int combatLevel) {
        return name != null && name.equalsIgnoreCase("Goblin")
                && combatLevel > 0 && combatLevel <= MAX_NPC_COMBAT_LEVEL;
    }

    private static final class TrainingEvent extends CycleEvent {

        private final Player bot;
        private final Map<NPC, Long> targetCooldowns = new HashMap<>();
        private NPC target;
        private int lastBotX;
        private int lastBotY;
        private int lastTargetHealth;
        private long lastProgressAt;
        private long noTargetSince;

        private TrainingEvent(Player bot) {
            this.bot = bot;
        }

        @Override
        public void execute(CycleEventContainer container) {
            if (!bot.isActive || !bot.initialized) {
                container.stop();
                return;
            }

            if (bot.respawnTimer > 0 || bot.getHealth().getCurrentHealth() <= 0) {
                clearTarget();
                return;
            }

            eatIfNeeded();
            long now = System.currentTimeMillis();

            if (target != null && !isAvailable(target, now)) {
                clearTarget();
            }
            if (target != null) {
                int currentHealth = target.getHealth().getCurrentHealth();
                if (currentHealth < lastTargetHealth || bot.getX() != lastBotX || bot.getY() != lastBotY) {
                    lastProgressAt = now;
                    lastTargetHealth = currentHealth;
                    lastBotX = bot.getX();
                    lastBotY = bot.getY();
                } else if (now - lastProgressAt >= TARGET_STALL_MILLIS) {
                    targetCooldowns.put(target, now + TARGET_RETRY_MILLIS);
                    logger.warn("Melee trainer {} stalled on NPC {} at {},{}; skipping it temporarily.",
                            bot.getLoginName(), target.getNpcId(), target.getX(), target.getY());
                    clearTarget();
                } else if (bot.npcAttackingIndex != target.getIndex()) {
                    startAttacking(target);
                }
            }

            if (target == null) {
                Optional<NPC> next = findTarget(now);
                if (!next.isPresent()) {
                    if (noTargetSince == 0) {
                        noTargetSince = now;
                    } else if (now - noTargetSince >= NO_TARGET_TIMEOUT_MILLIS) {
                        logger.warn("Melee trainer {} found no available Lumbridge goblins; logging it out.",
                                bot.getLoginName());
                        bot.forceLogout();
                        container.stop();
                    }
                    return;
                }
                noTargetSince = 0;
                target = next.get();
                lastProgressAt = now;
                lastTargetHealth = target.getHealth().getCurrentHealth();
                lastBotX = bot.getX();
                lastBotY = bot.getY();
                setTrainingStyle();
                startAttacking(target);
            }
        }

        private void eatIfNeeded() {
            int maximumHealth = bot.getHealth().getMaximumHealth();
            if (maximumHealth <= 0 || bot.getHealth().getCurrentHealth() > maximumHealth / 2) {
                return;
            }
            for (int slot = 0; slot < bot.playerItems.length; slot++) {
                if (bot.playerItems[slot] == TROUT + 1 && bot.playerItemsN[slot] > 0) {
                    bot.getFood().eat(TROUT, slot);
                    return;
                }
            }
        }

        private Optional<NPC> findTarget(long now) {
            return Arrays.stream(NPCHandler.npcs)
                    .filter(npc -> isAvailable(npc, now))
                    .min(Comparator.comparingInt(npc ->
                            Math.max(Math.abs(bot.getX() - npc.getX()), Math.abs(bot.getY() - npc.getY()))));
        }

        private boolean isAvailable(NPC npc, long now) {
            if (npc == null || npc.getIndex() <= 0 || npc.getIndex() >= NPCHandler.npcs.length
                    || NPCHandler.npcs[npc.getIndex()] != npc || npc.isDeadOrDying()
                    || npc.getHealth().getMaximumHealth() <= 0 || npc.heightLevel != bot.heightLevel
                    || targetCooldowns.getOrDefault(npc, 0L) > now) {
                return false;
            }
            NpcDef definition = npc.getDefinition();
            if (definition == null || !isSupportedNpc(definition.getName(), definition.getCombatLevel())) {
                return false;
            }
            if (Math.max(Math.abs(npc.getX() - TRAINING_X), Math.abs(npc.getY() - TRAINING_Y))
                    > TRAINING_RADIUS) {
                return false;
            }
            return (npc.underAttackBy <= 0 || npc.underAttackBy == bot.getIndex())
                    && (npc.getPlayerAttackingIndex() <= 0 || npc.getPlayerAttackingIndex() == bot.getIndex());
        }

        private void setTrainingStyle() {
            bot.getCombatConfigs().setAttackStyle(selectMeleeAttackStyle(
                    bot.getLevelForXP(bot.playerXP[Skill.ATTACK.getId()]),
                    bot.getLevelForXP(bot.playerXP[Skill.STRENGTH.getId()]),
                    bot.getLevelForXP(bot.playerXP[Skill.DEFENCE.getId()])));
        }

        private void startAttacking(NPC npc) {
            bot.usingClickCast = false;
            bot.npcAttackingIndex = npc.getIndex();
            bot.faceEntity(npc);
            if (bot.attacking.attackEntityCheck(npc, false)) {
                bot.attackEntity(npc);
            } else {
                targetCooldowns.put(npc, System.currentTimeMillis() + TARGET_RETRY_MILLIS);
                clearTarget();
            }
        }

        private void clearTarget() {
            if (bot.npcAttackingIndex > 0 || target != null) {
                bot.attacking.reset();
            }
            target = null;
        }

        @Override
        public void onStopped() {
            clearTarget();
            bot.getAttributes().setBoolean(BOT_ATTRIBUTE, false);
        }
    }
}
