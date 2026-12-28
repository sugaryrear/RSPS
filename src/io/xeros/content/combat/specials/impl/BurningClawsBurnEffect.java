package io.xeros.content.combat.specials.impl;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import io.xeros.content.combat.Hitmark;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;

/**
 * Burning claws burn stacks: each stack deals 1 damage every 4 ticks for 10 hits
 * (10 damage over 40 ticks). Up to {@link #MAX_STACKS} stacks may be active at once.
 */
public final class BurningClawsBurnEffect {

	public static final int MAX_STACKS = 5;
	public static final int DAMAGE_HITS = 10;
	public static final int TICK_INTERVAL = 4;

	private static final ConcurrentHashMap<Entity, AtomicInteger> ACTIVE_STACKS = new ConcurrentHashMap<>();

	private BurningClawsBurnEffect() {
	}

	/**
	 * Attempts to apply one burn stack to {@code target}. No-ops if already at cap
	 * or the target is dead.
	 */
	public static void tryApply(Entity attacker, Entity target) {
		if (target == null || target.isDead || target.getHealth().getCurrentHealth() <= 0) {
			return;
		}

		AtomicInteger stacks = ACTIVE_STACKS.computeIfAbsent(target, t -> new AtomicInteger(0));
		if (stacks.get() >= MAX_STACKS) {
			return;
		}
		stacks.incrementAndGet();

		CycleEventHandler.getSingleton().addEvent(target, new CycleEvent() {
			private int remaining = DAMAGE_HITS;
			private boolean cleaned;

			@Override
			public void execute(CycleEventContainer container) {
				if (target.isDead || target.getHealth().getCurrentHealth() <= 0) {
					finish(container);
					return;
				}

				target.appendDamage(attacker, 1, Hitmark.HIT);
				remaining--;
				if (remaining <= 0) {
					finish(container);
				}
			}

			@Override
			public void onStopped() {
				cleanup();
			}

			private void finish(CycleEventContainer container) {
				container.stop();
			}

			private void cleanup() {
				if (cleaned) {
					return;
				}
				cleaned = true;
				AtomicInteger current = ACTIVE_STACKS.get(target);
				if (current == null) {
					return;
				}
				if (current.decrementAndGet() <= 0) {
					ACTIVE_STACKS.remove(target, current);
				}
			}
		}, TICK_INTERVAL);
	}
}
