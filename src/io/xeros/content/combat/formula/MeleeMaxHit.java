package io.xeros.content.combat.formula;

import io.xeros.Configuration;
import io.xeros.content.combat.weapon.CombatStyle;
import io.xeros.content.seasons.Christmas;
import io.xeros.content.seasons.ChristmasBoss;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.slayer.NewInterface;
import io.xeros.model.Bonus;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.EquipmentSet;
import io.xeros.util.Misc;
import io.xeros.util.discord.Discord;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;

public class MeleeMaxHit {


	public static final int[] obsidianWeapons = { 746, 747, 6523, 6525, 6526, 6527, 6528 };

	public static boolean hasObsidianEffect(Player c) {
		if (c.playerEquipment[2] != 11128 && c.playerEquipment[2] != 23240)
			return false;

		for (int weapon : obsidianWeapons) {
			if (c.playerEquipment[3] == weapon)
				return true;
		}
		return false;
	}

	public static int bestMeleeDef(Player c) {
		if (c.playerBonus[5] > c.playerBonus[6] && c.playerBonus[5] > c.playerBonus[7]) {
			return 5;
		}
		if (c.playerBonus[6] > c.playerBonus[5] && c.playerBonus[6] > c.playerBonus[7]) {
			return 6;
		}
		return c.playerBonus[7] <= c.playerBonus[5] || c.playerBonus[7] <= c.playerBonus[6] ? 5 : 7;
	}

	public static int getMeleeDefenceBonus(Player c, CombatStyle style) {
		if (style == null) {
			System.err.println("Style is null!");
			return c.playerBonus[bestMeleeDef(c)];
		}

		switch (style) {
			case STAB:
				return c.getItems().getBonus(Bonus.DEFENCE_STAB);
			case SLASH:
				return c.getItems().getBonus(Bonus.DEFENCE_SLASH);
			case CRUSH:
				return c.getItems().getBonus(Bonus.DEFENCE_CRUSH);
			default:
				throw new IllegalStateException(style + "");
		}
	}

	/**
	 * this is only used in npchitplayer
	 * @param c
	 * @param attacker
	 * @return
	 */
	public static int calculateMeleeDefence(Player c, Entity attacker) {
		int i;
		if (attacker.isPlayer()) {
			i = getMeleeDefenceBonus(c, attacker.asPlayer().getCombatConfigs().getWeaponMode().getCombatStyle());
		} else {
			i = c.playerBonus[bestMeleeDef(c)];
		}

		int defenceLevel = CombatFormula.getPrayerBoostedDefenceLevel(c);
		return CombatFormula.getEffectLevel(defenceLevel, i);
	}

}