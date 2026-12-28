package io.xeros.content.skills;

import io.xeros.model.entity.player.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public enum SkillLevelUpEvents {
    ATTACK(Skill.ATTACK),
    DEFENCE(Skill.DEFENCE),
    STRENGTH(Skill.STRENGTH),
    HITPOINTS(Skill.HITPOINTS),
    RANGED(Skill.RANGED),
    PRAYER(Skill.PRAYER),
    MAGIC(Skill.MAGIC),
    COOKING(Skill.COOKING),
    WOODCUTTING(Skill.WOODCUTTING),
    FLETCHING(Skill.FLETCHING),
    FISHING(Skill.FISHING),
    FIREMAKING(Skill.FIREMAKING),
    CRAFTING(Skill.CRAFTING, event(40, "You may now enter @blu@Crafting Guild@bla@!")),
    SMITHING(Skill.SMITHING),
    MINING(Skill.MINING),
    HERBLORE(Skill.HERBLORE,
            event(3, "You can now make attack potions. You can now clean guam leaf, snake weed and rogues purse."),
            event(4, "You have unlocked: Attack mix."),
            event(5, "You have unlocked: Marrentill and Anti-poison potion."),
            event(6, "You have unlocked: Antipoison mix."),
            event(8, "You have unlocked: Relicym's balm."),
            event(9, "You have unlocked: Relicym's mix."),
            event(11, "You have unlocked: Tarromin."),
            event(12, "You have unlocked: Strength potion."),
            event(14, "You have unlocked: Strength mix."),
            event(15, "You have unlocked: Serum 207."),
            event(19, "You can now make guam tar."),
            event(20, "You can now clean harralander."),
            event(22, "You can now make stat restore potions, compost potions and Guthix balance potion."),
            event(24, "You can now make stat restore mix."),
            event(25, "You can now clean ranarr weed."),
            event(26, "You can now make energy potions."),
            event(29, "You can now make energy mix."),
            event(30, "You can now make defence potions. You can now clean toadflax."),
            event(31, "You can now make marrentill tar and track the herbiboar on Fossil Island (with 80 Hunter)."),
            event(33, "You can now make defence mix."),
            event(34, "You can now make agility potions."),
            event(36, "You can now make combat potions."),
            event(37, "You can now make agility mix."),
            event(38, "You can now make prayer restore potions and moonlight potions."),
            event(39, "You can now make tarromin tar."),
            event(40, "You can now make combat mix. You can also clean irit leaf."),
            event(42, "You can now make prayer restore mix."),
            event(44, "You can now make harralander tar."),
            event(45, "You can now make super attack potions."),
            event(47, "You can now make super attack mix and use Golpar."),
            event(48, "You can now make super antipoison potions. You can now clean avantoe."),
            event(50, "You have unlocked: Fishing potion."),
            event(51, "You have unlocked: Anti-poison supermix."),
            event(52, "You have unlocked: Prayer enhance (-), Xeric's Aid (-), Revitalisation (-) and Super energy potion."),
            event(53, "You have unlocked: Fishing mix and Hunter potion."),
            event(54, "You have unlocked: Kwuarm and Goading potion."),
            event(55, "You have unlocked: Irit tar and Super strength potion."),
            event(56, "You can now make super energy mix."),
            event(57, "You have unlocked: Magic essence potion."),
            event(58, "You have unlocked: Herb Sack, Hunting mix, Huasca and Prayer regeneration potion."),
            event(59, "You have unlocked: Twisted, Kodai, Elder, Super strength mix and Snapdragon."),
            event(60, "You have unlocked: Liplack liquor, Alco-augmentator, Mammoth-might mix, Overload (-), Antipoison (-) and Weapon poison."),
            event(61, "You have unlocked: Magic essence mix."),
            event(62, "You have unlocked: Super fishing potion."),
            event(63, "You can now make super restore potions."),
            event(65, "You have unlocked: Prayer enhance, Xeric's Aid, Revitalisation, Cadatine and Sanfew serum."),
            event(66, "You have unlocked: Marley's moonlight, Extreme energy potion and Super defence potion."),
            event(67, "You have unlocked: Super restore mix, Lantadyme and Super hunter potion."),
            event(68, "You have unlocked: Antidote+."),
            event(69, "You have unlocked: Azure aura mix and Anti-firebreath potion."),
            event(70, "You have unlocked: Twisted (+), Kodai (+), Elder (+), Dwarf weed, Divine super defence potion, Divine super strength potion and Divine super attack potion."),
            event(71, "You have unlocked: Super defence mix."),
            event(72, "You can now make ranging potions."),
            event(73, "You have unlocked: Weapon poison(+)."),
            event(74, "You have unlocked: Antidote+ mix and Divine ranging potion."),
            event(75, "You have unlocked: Megalite liquid, Overload, Antipoison, Antifire mix and Torstol."),
            event(76, "You can now make magic potions."),
            event(77, "You have unlocked: Stamina potion."),
            event(78, "You have unlocked: Anti-leech lotion, Prayer enhance (+), Xeric's Aid (+), Revitalisation (+), Divine magic potion and Zamorak brew."),
            event(79, "You have unlocked: Antidote++."),
            event(80, "You have unlocked: Ranging mix, Battlemage potion and Bastion potion."),
            event(81, "You have unlocked: Secondary Pouch, Mixalot, Surge potion and Saradomin brew."),
            event(82, "You have unlocked: Weapon poison(++)."),
            event(83, "You have unlocked: Magic mix."),
            event(84, "You have unlocked: Extended antifire potion."),
            event(85, "You have unlocked: Zamorak mix, Extended stamina potion and Ancient brew."),
            event(86, "You have unlocked: Stamina mix, Divine battlemage potion and Divine bastion potion."),
            event(87, "You have unlocked: Anti-venom."),
            event(88, "You have unlocked: Menaphite remedy."),
            event(89, "You have unlocked: Armadyl brew."),
            event(90, "You have unlocked: Overload (+), Antipoison (+) and Super combat potion."),
            event(91, "You have unlocked: Extended antifire mix and Forgotten brew."),
            event(92, "You have unlocked: Ancient mix and Super antifire potions."),
            event(94, "You have unlocked: Extended anti-venom+ and Anti-venom+."),
            event(97, "You have unlocked: Divine super combat potion."),
            event(98, "You have unlocked: Super antifire mix and Extended super antifire."),
            event(99, "Congratulations! You are now a master of Herblore. Why not visit Kaqemeex, near Taverley? He has something special that is only available to true masters of the Herblore skill!")
    ),
    AGILITY(Skill.AGILITY),
    THIEVING(Skill.THIEVING),
    SLAYER(Skill.SLAYER),
    FARMING(Skill.FARMING),
    RUNECRAFTING(Skill.RUNECRAFTING),
    CONSTRUCTION(Skill.CONSTRUCTION),
    HUNTER(Skill.HUNTER);

    private final Skill skill;
    private final List<LevelMessage> levelMessages;

    SkillLevelUpEvents(Skill skill, LevelMessage... levelMessages) {
        this.skill = skill;
        this.levelMessages = Collections.unmodifiableList(Arrays.asList(levelMessages));
    }

    public static void fire(Player player, Skill skill, int oldLevel, int newLevel) {
        if (player == null || skill == null || newLevel <= oldLevel) {
            return;
        }

        for (SkillLevelUpEvents eventGroup : values()) {
            if (eventGroup.skill != skill) {
                continue;
            }

            for (LevelMessage levelMessage : eventGroup.levelMessages) {
                if (oldLevel < levelMessage.level && newLevel >= levelMessage.level) {
                    if (!LevelUpMessageManager.hasConfiguredMessages(skill, levelMessage.level - 1, levelMessage.level)) {
                        player.sendMessage(levelMessage.message);
                    }
                }
            }
            return;
        }
    }

    private static LevelMessage event(int level, String message) {
        return new LevelMessage(level, message);
    }

    private static final class LevelMessage {
        private final int level;
        private final String message;

        private LevelMessage(int level, String message) {
            this.level = level;
            this.message = message;
        }
    }
}
