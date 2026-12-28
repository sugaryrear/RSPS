package io.xeros.content.bosses.bryophyta;

import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.Locale;

public class Growthling extends NPC {

    private final BryophytaNPC boss;
    private boolean notifiedBoss;

    public Growthling(int npcId, Position position, Player spawnedBy, BryophytaNPC boss) {
        super(npcId, position);
        this.spawnedBy = spawnedBy.getIndex();
        this.boss = boss;
        this.notifiedBoss = false;
        getBehaviour().setRespawn(false);
        getBehaviour().setRespawnWhenPlayerOwned(false);
    }

    @Override
    public void process() {
        super.process();
    }

    @Override
    public void onDeath() {
        if (!notifiedBoss) {
            notifiedBoss = true;
            if (boss != null && !boss.isDead()) {
                boss.onGrowthlingDeath();
            }
        }
        super.onDeath();
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        if (this.spawnedBy != entity.getIndex()) {
            if (entity instanceof Player p) {
                p.sendMessage(this.getName() + " isn't after you.");
            }
            return false;
        }
        return true;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        if (!(entity instanceof Player player)) {
            return false;
        }

        return hasAxe(player) || hasMagicSecateurs(player);
    }

    @Override
    public int modifyDamage(Player player, int damage) {
        int modifiedDamage = super.modifyDamage(player, damage);
        int health = getHealth().getCurrentHealth();
        if (health <= 0) {
            return 0;
        }

        if (hasAxe(player)) {
            return health;
        }

        if (modifiedDamage >= health) {
            return Math.max(0, health - 1);
        }

        return modifiedDamage;
    }

    private boolean hasAxe(Player player) {
        int weaponId = player.playerEquipment[Player.playerWeapon];
        if (isAxe(weaponId)) {
            return true;
        }

        for (int inventoryItem : player.playerItems) {
            int itemId = inventoryItem - 1;
            if (isAxe(itemId)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasMagicSecateurs(Player player) {
        if (player.playerEquipment[Player.playerWeapon] == BryophytaNPC.MAGIC_SECATEURS) {
            return true;
        }

        for (int inventoryItem : player.playerItems) {
            if (inventoryItem - 1 == BryophytaNPC.MAGIC_SECATEURS) {
                return true;
            }
        }
        return false;
    }

    private boolean isAxe(int itemId) {
        if (itemId < 0) {
            return false;
        }
        ItemDef itemDef = ItemDef.forId(itemId);
        return itemDef != null
                && itemDef.getName() != null
                && itemDef.getName().toLowerCase(Locale.ROOT).contains("axe");
    }
}