package io.xeros.content.combat.formula;

import io.xeros.Configuration;
import io.xeros.content.combat.magic.CombatSpellData;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.slayer.NewInterface;
import io.xeros.model.Bonus;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;
import io.xeros.util.discord.Discord;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;

public class MagicMaxHit {


	public static int mageDefence(Player c) {
		double prayerDefence = CombatFormula.getPrayerDefenceBonus(c);
		double defence = Math.floor(c.playerLevel[1] * .3);
		double magicDefence = Math.floor(c.playerLevel[6] * .7);
		//defence += magicDefence + c.getItems().getBonus(Bonus.DEFENCE_MAGIC);
		//return (int) defence;
		return CombatFormula.getEffectLevel((int) ((magicDefence + defence) * prayerDefence), c.getItems().getBonus(Bonus.DEFENCE_MAGIC));
	}


	public static int getVolatileNightmareSpecialMaxHit(Player p) {
		int magic = p.playerLevel[Skill.MAGIC.getId()];

		int spellMax =
				Math.min(
						(int)Math.floor((58.0 * magic / 99.0) + 1),
						58
				);

		return (int)Math.floor(spellMax * 1.15);
	}
	public static int getEldritchNightmareSpecialMaxHit(Player player) {
		int magicLevel = player.playerLevel[Skill.MAGIC.getId()];

		int spellMax = (int) Math.floor((58.0 * magicLevel) / 100.0);

		return Math.min(spellMax, 58);
	}
	public static int getHarmonisedNightmareSpecialMaxHit(Player player) {
		int magicLevel = player.playerLevel[Skill.MAGIC.getId()];

		int spellMax = (int) Math.floor((58.0 * magicLevel) / 100.0);

		return Math.min(spellMax, 58);
	}

	/**
	 * this method is used ONLY by saradomin and blessed saradomin staff special attacks lol
	 * @param c
	 * @return
	 */
	public static int magiMaxHit(Player c) {
		if (c.oldSpellId <= -1) {
			return 0;
		}
		double damage = CombatSpellData.MAGIC_SPELLS[c.oldSpellId][6];
		double damageMultiplier = 1.0 + ((double) c.getItems().getBonus(Bonus.MAGIC_DMG) / 100d);

		if (c.playerEquipment[Player.playerFeet] == 10556 ) { //attacker icon
			damageMultiplier += .10;
		} else if (c.playerEquipment[Player.playerFeet] == 22954 ) { //Devout Boots
			damageMultiplier += .10;
		}

		if (c.npcAttackingIndex > 0) {
			NPC npc = NPCHandler.npcs[c.npcAttackingIndex];
			//TODO: this is how you can do gargoyle smasher! check if you have the unlock!
	 if (c.getSlayer().hasSlayerHelmBoost(npc, CombatType.MAGE)) {
				damageMultiplier += .15;
			}

			if (c.hasFollower && c.petSummonId == 25348) {
				damageMultiplier += .20;
			}


		}
		NPC npc = NPCHandler.npcs[c.npcAttackingIndex];
		if (c.getItems().isWearingItem(12018, Player.playerAmulet) && Misc.linearSearch(Configuration.UNDEAD_NPCS, npc.getNpcId()) != -1) {
			damageMultiplier += .20;
		}
		boolean hasDarkVersion = (c.petSummonId == 30117 || c.petSummonId == 30120 || c.petSummonId == 30122);

		if (c.hasFollower
				&& ((c.petSummonId == 30017 || c.petSummonId == 30020 || c.petSummonId == 30022  || c.petSummonId == 25350))
				|| (hasDarkVersion)){
			if (hasDarkVersion) {
				damageMultiplier += .10;
			} else if (Misc.random(1) == 1) {
				damageMultiplier += .10;
			}
		}

		if (c.usingRage && !c.getPosition().inWild()) {
			damageMultiplier += 0.50;
		}

		if (PrestigePerks.hasRelic(c, PrestigePerks.DAMAGE_BONUS1) && !c.getPosition().inWild()
				&& !Boundary.isIn(c, Boundary.WG_Boundary)) {
			damageMultiplier += 0.30;
		}

		if (PrestigePerks.hasRelic(c, PrestigePerks.DAMAGE_BONUS2) && !c.getPosition().inWild()
				&& !Boundary.isIn(c, Boundary.WG_Boundary)) {
			damageMultiplier += 0.30;
		}

		if (PrestigePerks.hasRelic(c, PrestigePerks.DAMAGE_BONUS3) && !c.getPosition().inWild()
				&& !Boundary.isIn(c, Boundary.WG_Boundary)) {
			damageMultiplier += 0.30;
		}

		if (PrestigePerks.hasRelic(c, PrestigePerks.EXPERIENCE_DAMAGE_BONUS1) && !c.getPosition().inWild()
				&& !Boundary.isIn(c, Boundary.WG_Boundary)) {
			if (c.getMode().isOsrs() || c.getMode().is5x()) {
				damageMultiplier += 1.20;
			} else {
				damageMultiplier += 0.60;
			}
		}
		if (c.oldSpellId > -1) {
			switch (CombatSpellData.MAGIC_SPELLS[c.oldSpellId][0]) {
				case 12037:
					if (c.getItems().isWearingAnyItem(Items.SLAYERS_STAFF_E) && c.getSlayer().getTask().isPresent()) {


						if (npc != null && c.getSlayer().getTask().get().matches(npc.getDefinition().getName())) {
							damage += (c.playerLevel[6] / 10) + 1;
						}
					} else {
						damage += c.playerLevel[6] / 14;
					}
					break;
			}

			damage *= damageMultiplier;
			return (int) damage;
		}

		return 0;
	}
}
