package io.xeros.content.minigames.TombsOfAmascut.bosses;

import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.minigames.TombsOfAmascut.TombsOfAmascutBoss;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Owns core-exposure state for an active phase-two warden (knockdown → core → recover / final).
 *
 * Sequence:
 * <ol>
 *   <li>Knockdown: transform to {@code downNpcId}, play anim 9670, wait 4s, then spawn core.</li>
 *   <li>Exposure: core is attackable for a health-scaled duration.</li>
 *   <li>Recover: despawn core, play anim 9672 on the downed shell, wait 3s, transform back to active.</li>
 * </ol>
 */
public final class WardenCorePhaseController {

    private enum Phase {
        NONE,
        /** Downed, anim 9670 playing; core not yet spawned. */
        KNOCKDOWN_DELAY,
        /** Core is live and attackable. */
        EXPOSED,
        /** Core despawned, anim 9672 playing; waiting to stand back up. */
        RECOVERING
    }

    private final TombsOfAmascutBoss owner;
    private final ActiveWardenCoreHost host;
    private final int activeNpcId;
    private final int downNpcId;
    private final int coreNpcId;
    private final Supplier<List<NPCAutoAttack>> activeAttacksSupplier;
    private final NPCAutoAttack pauseAttack;

    private int persistedCoreHealth = WardenCorePhase.CORE_MAX_HEALTH;
    private WardenCore core;
    private Phase phase = Phase.NONE;
    private int phaseTicksRemaining;
    private boolean coreDestroyed;

    public WardenCorePhaseController(
            TombsOfAmascutBoss owner,
            ActiveWardenCoreHost host,
            int activeNpcId,
            int downNpcId,
            int coreNpcId,
            Supplier<List<NPCAutoAttack>> activeAttacksSupplier,
            NPCAutoAttack pauseAttack
    ) {
        this.owner = owner;
        this.host = host;
        this.activeNpcId = activeNpcId;
        this.downNpcId = downNpcId;
        this.coreNpcId = coreNpcId;
        this.activeAttacksSupplier = activeAttacksSupplier;
        this.pauseAttack = pauseAttack;
    }

    /**
     * True while the shell is downed / recovering (not in normal combat).
     */
    public boolean isExposed() {
        return phase != Phase.NONE;
    }

    public boolean isCoreDestroyed() {
        return coreDestroyed;
    }

    public void process() {
        if (coreDestroyed || phase == Phase.NONE) {
            return;
        }

        if (phase == Phase.KNOCKDOWN_DELAY) {
            if (phaseTicksRemaining > 0) {
                phaseTicksRemaining--;
            }
            if (phaseTicksRemaining <= 0) {
                spawnCore();
            }
            return;
        }

        if (phase == Phase.EXPOSED) {
            if (core == null || !core.isRegistered() || core.isDeadOrDying()) {
                return;
            }

            if (phaseTicksRemaining > 0) {
                phaseTicksRemaining--;
            }

            if (phaseTicksRemaining <= 0) {
                beginRecover();
            }
            return;
        }

        if (phase == Phase.RECOVERING) {
            if (phaseTicksRemaining > 0) {
                phaseTicksRemaining--;
            }
            if (phaseTicksRemaining <= 0) {
                finishRecover();
            }
        }
    }

    /**
     * @return true if the hit was fully handled (including knockdown), false to use normal damage.
     */
    public boolean handleAppendDamage(Entity entity, int damage, Hitmark hitmark) {
        if (coreDestroyed) {
            return false;
        }

        if (isExposed()) {
            // Shell is not the damage target while downed / recovering.
            return true;
        }

        Player player = entity != null && entity.isPlayer() ? entity.asPlayer() : null;
        int modified = damage;
        if (player != null) {
            modified = owner.modifyDamage(player, damage);
            if (!owner.canBeDamaged(player)) {
                modified = 0;
            }
        }

        Hitmark appliedMark = hitmark;
        if (modified > 0 && appliedMark == Hitmark.MISS) {
            appliedMark = Hitmark.HIT;
        }
        if (modified <= 0) {
            appliedMark = Hitmark.MISS;
            modified = 0;
        }

        int currentHealth = owner.getHealth().getCurrentHealth();
        boolean lethal = modified > 0 && currentHealth - modified <= 0;

        if (!lethal) {
            return false;
        }

        if (player != null) {
            owner.addDamageTaken(player, modified);
        }

        int displayedDamage = Math.min(modified, currentHealth);
        int appliedDamage = Math.max(0, currentHealth - 1);
        if (appliedDamage > 0) {
            owner.getHealth().reduce(appliedDamage);
        } else {
            owner.getHealth().setCurrentHealth(1);
        }

        owner.applyDisplayedHit(player, displayedDamage, appliedMark);

        beginKnockdown();
        return true;
    }

    public void syncCoreHealthFromCore(WardenCore coreNpc) {
        if (coreNpc == null || core != coreNpc) {
            return;
        }
        persistedCoreHealth = Math.max(0, coreNpc.getHealth().getCurrentHealth());
    }

    public void onCoreDestroyed() {
        if (coreDestroyed) {
            return;
        }
        coreDestroyed = true;
        phase = Phase.NONE;
        phaseTicksRemaining = 0;
        persistedCoreHealth = 0;
        core = null;

        // Core at 0: keep down_id shell visible, play 9662 during screen-shake → final-phase teleport.
        if (owner.isRegistered() && !owner.isUnregister() && !owner.isDeadOrDying()) {
            owner.requestTransform(downNpcId);
            owner.startAnimation(WardenCorePhase.CORE_DEATH_TRANSITION_ANIM);
            applyDownedBehaviour();
        }
    }

    /**
     * Called when players are teleported into the final phase arena — remove the shell.
     */
    public void despawnShellForFinalPhase() {
        if (owner.isRegistered() && !owner.isUnregister()) {
            owner.setDead(true);
            owner.unregister();
        }
    }

    private void beginKnockdown() {
        // Lethal shell hit: down_id + anim 9670, then CORE_SPAWN_DELAY_TICKS (~4s) before core appears.
        phase = Phase.KNOCKDOWN_DELAY;
        phaseTicksRemaining = WardenCorePhase.CORE_SPAWN_DELAY_TICKS;
        owner.getHealth().setCurrentHealth(1);
        owner.requestTransform(downNpcId);
        owner.startAnimation(WardenCorePhase.KNOCKDOWN_ANIM);
        applyDownedBehaviour();
    }

    private void spawnCore() {
        if (coreDestroyed || phase != Phase.KNOCKDOWN_DELAY) {
            return;
        }

        InstancedArea instance = owner.getInstance();
        if (instance == null) {
            beginRecover();
            return;
        }

        Position corePos = owner.getPosition().translate(WardenCorePhase.CORE_SPAWN_X_OFFSET, 0)
                .withHeight(owner.getHeight());
        int spawnHealth = Math.max(1, persistedCoreHealth);
        core = new WardenCore(coreNpcId, corePos, instance, host, spawnHealth);

        phase = Phase.EXPOSED;
        phaseTicksRemaining = WardenCorePhase.getExposureTicks(spawnHealth, WardenCorePhase.CORE_MAX_HEALTH);

        retargetPlayers(owner.getIndex(), core.getIndex());
    }

    private void beginRecover() {
        if (coreDestroyed) {
            return;
        }

        int coreIndex = -1;
        if (core != null) {
            coreIndex = core.getIndex();
            if (core.isRegistered() && !core.isDeadOrDying()) {
                persistedCoreHealth = Math.max(1, core.getHealth().getCurrentHealth());
            }
            core.despawnQuietly();
            core = null;
        }

        if (!owner.isRegistered() || owner.isUnregister() || owner.isDeadOrDying()) {
            phase = Phase.NONE;
            phaseTicksRemaining = 0;
            return;
        }

        if (coreIndex > 0) {
            retargetPlayers(coreIndex, owner.getIndex());
        }

        // Exposure over: down_id plays 9672 and the 3s recover timer starts together; then active_id returns.
        phase = Phase.RECOVERING;
        phaseTicksRemaining = WardenCorePhase.RECOVER_DELAY_TICKS;
        owner.requestTransform(downNpcId);
        owner.startAnimation(WardenCorePhase.RECOVER_ANIM);
        applyDownedBehaviour();
    }

    private void finishRecover() {
        if (coreDestroyed) {
            return;
        }

        phase = Phase.NONE;
        phaseTicksRemaining = 0;

        if (!owner.isRegistered() || owner.isUnregister() || owner.isDeadOrDying()) {
            return;
        }

        owner.requestTransform(activeNpcId);
        owner.getHealth().setMaximumHealth(Math.max(owner.getHealth().getMaximumHealth(), 1));
        owner.getHealth().setCurrentHealth(owner.getHealth().getMaximumHealth());
        owner.getBehaviour().setAggressive(true);
        owner.setAutoRetaliate(true);
        owner.revokeWalkingPrivilege = false;
        owner.setNpcAutoAttacks(new ArrayList<>(activeAttacksSupplier.get()));
        owner.setCurrentAttack(null);
        owner.resetAttack();
        owner.setDead(false);
        owner.applyDead = false;
    }

    private void retargetPlayers(int fromNpcIndex, int toNpcIndex) {
        if (fromNpcIndex <= 0 || toNpcIndex <= 0 || owner.getInstance() == null) {
            return;
        }
        if (owner.getInstance().getPlayers() == null) {
            return;
        }
        owner.getInstance().getPlayers().forEach(player -> {
            if (player.oldNpcIndex == fromNpcIndex) {
                player.oldNpcIndex = toNpcIndex;
            }
            if (player.npcClickIndex == fromNpcIndex) {
                player.npcClickIndex = toNpcIndex;
            }
        });
    }

    private void applyDownedBehaviour() {
        owner.underAttack = false;
        owner.underAttackBy = 0;
        owner.setPlayerAttackingIndex(0);
        owner.facePlayer(0);
        owner.setCurrentAttack(null);
        owner.resetAttack();
        owner.getBehaviour().setAggressive(false);
        owner.setAutoRetaliate(false);
        owner.randomWalk = false;
        owner.walkingHome = false;
        owner.revokeWalkingPrivilege = true;
        owner.setNpcAutoAttacks(new ArrayList<>(List.of(pauseAttack)));
    }
}
