package io.xeros.model.cycleevent.impl;

import io.xeros.content.SkillcapePerks;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.model.Items;
import io.xeros.model.cycleevent.Event;
import io.xeros.model.entity.player.Player;

import static io.xeros.content.skills.Skill.*;
public class SkillRestorationEvent extends Event<Player> {

	private static final int PROCESS_TICKS = 5;
	private static final int NORMAL_RESTORE_TICKS = 100;
	private static final int BERSERKER_BOOSTED_RESTORE_TICKS = 115;

	private int loweredStatTicks;
	private int boostedStatTicks;
	private int healthTicks;
	private int lastRecordedHealth = -1;

	public SkillRestorationEvent(String signature,Player attachment,int ticks) {
		super(signature,attachment,ticks);
	}
	//@Override
//	public void update() {
//
//
//
//			if(attachment.prayerActive[8]) {
//				stop();
//				Server.getEventHandler().submit(new SkillRestorationEvent(attachment, 50));
//			}
//
//		}

	@Override
	public void execute() {

		//System.out.println("here execute");
		if (attachment.isDead || attachment.getHealth().getCurrentHealth() <= 0) {
			return;
		}

		final int currentHealth = attachment.getHealth().getCurrentHealth();
		final int maximumHealth = attachment.getHealth().getMaximumHealth();
		if (lastRecordedHealth == -1) {
			lastRecordedHealth = currentHealth;
		}

		if (currentHealth == maximumHealth) {
			healthTicks = 0;
		} else {
			final boolean healthIncreased = currentHealth > lastRecordedHealth;
			if (healthIncreased) {
				healthTicks = 0;
			} else {
				healthTicks += PROCESS_TICKS;

				int healthRestoreTicks = NORMAL_RESTORE_TICKS;
				if (attachment.prayerActive[CombatPrayer.RAPID_HEAL]
						|| SkillcapePerks.HITPOINTS.isWearing(attachment)
						|| SkillcapePerks.isWearingMaxCape(attachment)) {
					healthRestoreTicks /= 2;
				}
				if (attachment.getItems().isWearingItem(Items.REGEN_BRACELET)) {
					healthRestoreTicks /= 2;
				}

				if (healthTicks >= healthRestoreTicks) {
					healthTicks = 0;
					attachment.getHealth().tick(1);
				}
			}
		}
		lastRecordedHealth = attachment.getHealth().getCurrentHealth();

		loweredStatTicks += PROCESS_TICKS;
		boostedStatTicks += PROCESS_TICKS;

		final boolean restoreLoweredStats = loweredStatTicks >= NORMAL_RESTORE_TICKS;
		final int boostedRestoreTicks = attachment.prayerActive[CombatPrayer.BERSERKER] ? BERSERKER_BOOSTED_RESTORE_TICKS : NORMAL_RESTORE_TICKS;
		final boolean restoreBoostedStats = boostedStatTicks >= boostedRestoreTicks;

		if (!restoreLoweredStats && !restoreBoostedStats) {
			return;
		}

		if (restoreLoweredStats) {
			loweredStatTicks -= NORMAL_RESTORE_TICKS;
		}
		if (restoreBoostedStats) {
			boostedStatTicks -= boostedRestoreTicks;
		}

		for (int index = 0; index < attachment.playerLevel.length; index++) {
			if (index == 3 || index == 5) {
				continue;
			}
			if ((index == 0 || index == 1 || index == 2) && attachment.hasDivineCombatBoost) {
				continue;
			}
			if ((index == 4) && attachment.hasDivineRangeBoost) {
				continue;
			}
			if ((index == 6) && attachment.hasDivineMagicBoost) {
				continue;
			}
			if ((index == 0 || index == 1 || index == 2
					|| index == 4 || index == 6) && attachment.hasOverloadBoost) {
				continue;
			}
			final int maximum = attachment.getLevelForXP(attachment.playerXP[index]);
			if (attachment.playerLevel[index] < maximum && restoreLoweredStats) {
				attachment.playerLevel[index]++;
			} else if (attachment.playerLevel[index] > maximum && restoreBoostedStats) {
				attachment.playerLevel[index]--;
			} else {
				continue;
			}
			attachment.getPA().refreshSkill(index);
		}
	}

}
