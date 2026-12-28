package io.xeros.content.perky;

import io.xeros.content.skills.Skill;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.ShopDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Right;
import io.xeros.model.items.GameItem;
import io.xeros.model.shops.ShopItem;
import io.xeros.util.Misc;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class PerkSystem {

    public static final String SKIP_NPC_DAMAGE_PERKS_ATTRIBUTE = "skip_npc_damage_perks";
    private static final int PERKS_THAT_ACTUALLY_WORK_SHOP_ID = 19;
    private static final long LAST_STAND_COOLDOWN_MS = TimeUnit.MINUTES.toMillis(10);
    private static final int DUPLICATION_PROC_CHANCE = 10;
    private static final int ARMOR_LEECH_PROC_CHANCE = 10;
    private static final int UNDERDOG_LEVELS_PER_STEP = 50;
    private static final int UNDERDOG_DAMAGE_PERCENT_PER_STEP = 5;
    private static final int UNDERDOG_MAX_DAMAGE_PERCENT = 20;
    private static final int MAX_ATTUNED_PERKS_DEFAULT = 2;
    private static final int MAX_ATTUNED_PERKS_SUPER_DONATOR = 3;
    private static final EnumSet<Perks> EXCLUDED_26547_PERKS = EnumSet.of(
            Perks.BLESSING_OF_PRAYER,
            Perks.LAST_STAND,
            Perks.DUPLICATION,
            Perks.ARMOR_LEECH,
            Perks.UNDERDOG
    );

    private final Player player;
    public List<GameItem> gameItems = new ArrayList<>();
    public List<Perks> perks = new ArrayList<>();
    private long lastStandCooldownEnd;

    public PerkSystem(Player player) {
        this.player = player;
    }

    public boolean hasAttunedPerk(int itemId) {
        return gameItems.stream().anyMatch(item -> item.getId() == itemId);
    }

    public int getAttunedMagicDamageBonus() {
        int bonus = 0;

        if (hasAttunedPerk(Perks.NOVICE_MAGICIAN.itemID)) {
            bonus += 5;
        }

        if (hasAttunedPerk(Perks.PRO_MAGICIAN.itemID)) {
            bonus += 15;
        }

        return bonus;
    }

    public int getAttunedRangedDamageBonus() {
        int bonus = 0;

        if (hasAttunedPerk(Perks.NOVICE_RANGER.itemID)) {
            bonus += 5;
        }

        if (hasAttunedPerk(Perks.PRO_RANGER.itemID)) {
            bonus += 10;
        }

        return bonus;
    }

    public int applyLastStand(int currentHealth, int damage) {
        if (damage <= 0 || currentHealth <= 0) {
            return damage;
        }

        if (!hasAttunedPerk(Perks.LAST_STAND.itemID)) {
            return damage;
        }

        if (currentHealth - damage > 0) {
            return damage;
        }

        long now = System.currentTimeMillis();
        if (lastStandCooldownEnd > now) {
            return damage;
        }

        lastStandCooldownEnd = now + LAST_STAND_COOLDOWN_MS;
        player.sendMessage("Your perk saved your life!");
        return Math.max(0, currentHealth - 1);
    }

    public long getLastStandCooldownEnd() {
        return lastStandCooldownEnd;
    }

    public void setLastStandCooldownEnd(long lastStandCooldownEnd) {
        this.lastStandCooldownEnd = lastStandCooldownEnd;
    }

    public boolean shouldDuplicateHit(int damage) {
        return damage > 0
                && hasAttunedPerk(Perks.DUPLICATION.itemID)
                && Misc.isLucky(DUPLICATION_PROC_CHANCE);
    }

    public int applyNpcDamagePerks(NPC target, int damage) {
        if (target == null || damage <= 0) {
            return damage;
        }

        if (player.getAttributes().getBoolean(SKIP_NPC_DAMAGE_PERKS_ATTRIBUTE)) {
            return damage;
        }

        int underdogDamageBonus = getUnderdogDamageBonusPercent(target);
        if (underdogDamageBonus <= 0) {
            return damage;
        }

        return damage + (damage * underdogDamageBonus / 100);
    }

    public int getUnderdogDamageBonusPercent(NPC target) {
        if (target == null || !hasAttunedPerk(Perks.UNDERDOG.itemID)) {
            return 0;
        }

        int npcCombatLevel = Math.max(
                target.getDefinition() != null ? target.getDefinition().getCombatLevel() : 0,
                target.getNpcStats() != null ? target.getNpcStats().getCombatLevel() : 0
        );
        int playerCombatLevel = player.combatLevel > 0 ? player.combatLevel : player.calculateCombatLevel();
        int levelDifference = npcCombatLevel - playerCombatLevel;

        if (levelDifference < UNDERDOG_LEVELS_PER_STEP) {
            return 0;
        }

        int damageBonus = (levelDifference / UNDERDOG_LEVELS_PER_STEP) * UNDERDOG_DAMAGE_PERCENT_PER_STEP;
        return Math.min(UNDERDOG_MAX_DAMAGE_PERCENT, damageBonus);
    }

    public void applyArmorLeech(Entity target, int damage) {
        if (target == null || damage <= 0) {
            return;
        }

        if (!hasAttunedPerk(Perks.ARMOR_LEECH.itemID) || !Misc.isLucky(ARMOR_LEECH_PROC_CHANCE)) {
            return;
        }

        if (target.isPlayer()) {
            Player playerTarget = target.asPlayer();
            int defenceSkill = Skill.DEFENCE.getId();
            playerTarget.playerLevel[defenceSkill] = Math.max(0, playerTarget.playerLevel[defenceSkill] - damage);
            playerTarget.getPA().refreshSkill(defenceSkill);
            return;
        }

        if (target.isNPC()) {
            NPC npcTarget = target.asNPC();
            npcTarget.drainDefence(damage);
        }
    }

    public void attunePerk(int itemid) {

        SortedMap<String, Perks> map = new TreeMap<String, Perks>();
        for (Perks value : Perks.values()) {
            map.put(value.name(), value);
        }

/*        for (Perks value : map.values()) {
            System.out.println(value);
        }*/

        if (!canAttune(itemid)) {
            return;
        }

        if (!player.getItems().hasItemOnOrInventory(itemid)) {
            player.sendMessage("How the fuck? did you manage to get here?");
            return;
        }

        for (Perks value : Perks.values()) {
            if (value.itemID == itemid && player.getItems().hasItemOnOrInventory(itemid)) {
                player.getPerkSytem().gameItems.add(new GameItem(itemid, 1));
                player.getItems().deleteItem2(itemid, 1);
                player.sendMessage("You attune " + ItemDef.forId(itemid).getName() + ".");
                perks.add(value);
                break;
            }
        }
        updateInterface(false);
        player.getItems().calculateBonuses();
        player.getItems().processContainerUpdates();
    }

    public void removePerk(int itemid) {
            for (GameItem gameItem : player.getPerkSytem().gameItems) {
                if (gameItem.getId() == itemid) {
                    player.getPerkSytem().gameItems.remove(new GameItem(itemid, 1));
                    player.sendMessage("You unattune " + ItemDef.forId(itemid).getName() + ".");
                    player.getItems().addItemUnderAnyCircumstance(itemid, 1);
                    Arrays.stream(Perks.values()).forEach(p -> {
                        if (p.itemID == itemid) {
                            perks.remove(p);
                        }
                    });
                    break;
                }
            }
        updateInterface(true);
        player.getItems().calculateBonuses();
        player.getItems().processContainerUpdates();
    }

    public List<GameItem> gameItems() {
        return gameItems;
    }

    public int getMaxAttunedPerks() {
        if (Right.SUPER_DONATOR.isOrInherits(player)) {
            return MAX_ATTUNED_PERKS_SUPER_DONATOR;
        }
        return MAX_ATTUNED_PERKS_DEFAULT;
    }

    public boolean canAttune(int itemid) {
        int maxAttuned = getMaxAttunedPerks();
        if (player.getPerkSytem().gameItems.size() >= maxAttuned) {
            player.sendMessage("You can only equip " + maxAttuned + " perk" + (maxAttuned == 1 ? "" : "s") + " at a time.");
            return false;
        }
        int count = 0;
        for (GameItem gameItem : player.getPerkSytem().gameItems) {
            if (gameItem.getId() == 33112 && itemid == 33112) {
                count++;
            }
            if (count >= 2) {
                player.sendMessage("You can only equip two of these perks!");
                return false;
            }
        }


        if (player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == itemid && itemid != 38112)) {
            player.sendMessage("You cannot attune anymore of this perk, as you already have one attuned.");
            return false;
        }

/*        int amt = 0;
        for (Perks value : Perks.values()) {
            if (player.getPerkSytem().gameItems.stream().anyMatch(i -> i.getId() == value.itemID) && value.perkType == PerkType.COMBAT && value.itemID == itemid) {
                amt++;
            }
        }

        if (amt >= 2) {
            player.sendMessage("You can only equip 2 combat perk's at one time.");
            return false;
        }*/

        if (player.wildLevel > 0) {
            player.sendMessage("You cannot attune perk's while in the wilderness.");
            return false;
        }

        return true;
    }

    public void updateInterface(boolean remove) {
//        if (remove) {
//            for (int i = 0; i < 9; i++) {
//                player.getPA().itemOnInterface(-1,0, 65022, i);
//            }
//        }

        if (player.getPerkSytem().gameItems.isEmpty()) {
            return;
        }

//        for (int i = 0; i < player.getPerkSytem().gameItems.size(); i++) {
//            player.getPA().itemOnInterface(player.getPerkSytem().gameItems.get(i).getId(),player.getPerkSytem().gameItems.get(i).getAmount(), 65022, i);
//        }
    }

    public boolean obtainPerk(int itemID) {
        ArrayList<Perks> perks = new ArrayList<>();

        if (!perks.isEmpty()) {
            perks.clear();
        }

        if (itemID == 26547) { // Combat
            if (System.currentTimeMillis() - player.clickDelay <= 2200) {
                return true;
            }
            player.clickDelay = System.currentTimeMillis();
            for (Perks value : Perks.values()) {
                if (value.perkType == PerkType.COMBAT && !EXCLUDED_26547_PERKS.contains(value)) {
                    perks.add(value);
                }
            }
            player.getItems().deleteItem2(itemID, 1);
            player.getItems().addItemUnderAnyCircumstance(perks.get(Misc.random((perks.size()-1))).itemID, 1);
            return true;
        } else if (itemID == 26546) { // Skilling
            if (System.currentTimeMillis() - player.clickDelay <= 2200) {
                return true;
            }
            player.clickDelay = System.currentTimeMillis();
            for (Perks value : Perks.values()) {
                if (value.perkType == PerkType.SKILLING) {
                    perks.add(value);
                }
            }
            player.getItems().deleteItem2(itemID, 1);
            player.getItems().addItemUnderAnyCircumstance(perks.get(Misc.random((perks.size()-1))).itemID, 1);
            return true;
        } else if (itemID == 26548) { // Misc
            if (System.currentTimeMillis() - player.clickDelay <= 2200) {
                return true;
            }
            player.clickDelay = System.currentTimeMillis();
            perks.addAll(getPerksThatActuallyWorkPerks());
            if (perks.isEmpty()) {
                player.sendMessage("There are no perk rewards configured right now.");
                return true;
            }
            player.getItems().deleteItem2(itemID, 1);
            player.getItems().addItemUnderAnyCircumstance(perks.get(Misc.random((perks.size()-1))).itemID, 1);
            return true;
        }
        return false;
    }

    private List<Perks> getPerksThatActuallyWorkPerks() {
        ShopDef shopDef = ShopDef.get(PERKS_THAT_ACTUALLY_WORK_SHOP_ID);
        if (shopDef == null || shopDef.getItems() == null) {
            return Collections.emptyList();
        }

        Set<Integer> validPerkItemIds = new HashSet<>();
        for (ShopItem shopItem : shopDef.getItems()) {
            validPerkItemIds.add(shopItem.getId() - 1);
        }

        List<Perks> availablePerks = new ArrayList<>();
        for (Perks value : Perks.values()) {
            if (validPerkItemIds.contains(value.itemID)) {
                availablePerks.add(value);
            }
        }

        return availablePerks;
    }
}
