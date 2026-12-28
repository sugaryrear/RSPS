package io.xeros.content.questing.vampireslayer;

import io.xeros.content.combat.Hitmark;
import io.xeros.model.CombatType;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.definitions.NpcStats;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.stats.NpcCombatSkill;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;

/** Player-owned Count Draynor used by Vampire Slayer. */
final class VampireSlayerCountNPC extends NPC {

    private static final int MAX_HEALTH = 40;
    private static final int GARLIC_DEBUFF_TICKS = 60;

    private final int ownerIndex;
    private boolean garlicApplied;
    private boolean missingItemsMessageSent;

    VampireSlayerCountNPC(int index, Position position, Player owner) {
        super(index, Npcs.COUNT_DRAYNOR, NpcDef.forId(Npcs.COUNT_DRAYNOR), NpcStats.forId(Npcs.COUNT_DRAYNOR));
        ownerIndex = owner.getIndex();
        setPosition(position);
        getBehaviour().setRespawn(false);
        getBehaviour().setRespawnWhenPlayerOwned(false);
        getBehaviour().setAggressive(true);
        getBehaviour().setWalkHome(false);
        getHealth().setMaximumHealth(MAX_HEALTH);
        getHealth().setCurrentHealth(MAX_HEALTH);
    }

    private void setPosition(Position position) {
        absX = makeX = position.getX();
        absY = makeY = position.getY();
        heightLevel = position.getHeight();
    }

    @Override
    public boolean canBeAttacked(Entity attacker) {
        return !isDead() && attacker instanceof Player && attacker.getIndex() == ownerIndex;
    }

    @Override
    public boolean canBeDamaged(Entity attacker) {
        return !isDead() && attacker instanceof Player && attacker.getIndex() == ownerIndex;
    }

    @Override
    public void process() {
        if (!isDeadOrDying()) {
            Player owner = PlayerHandler.getPlayerByIndex(ownerIndex);
            if (owner == null || owner.isDisconnected() || owner.isDead
                    || getHeight() != owner.getHeight()
                    || getPosition().getDistance(owner.getPosition()) >= 16) {
                unregister();
                return;
            }
        }
        super.process();
    }

    @Override
    public int modifyDamage(Player attacker, int damage) {
        if (attacker.getIndex() != ownerIndex) {
            return 0;
        }
        if (!hasHammerAndStake(attacker)) {
            if (!missingItemsMessageSent) {
                attacker.sendMessage("You need a hammer and a stake to harm Count Draynor.");
                missingItemsMessageSent = true;
            }
            return 0;
        }

        applyGarlicEffect(attacker);
        return super.modifyDamage(attacker, damage);
    }

    private void applyGarlicEffect(Player player) {
        if (garlicApplied || player.attacking == null
                || player.attacking.getCombatType() != CombatType.MELEE
                || !player.getItems().playerHasItem(Items.GARLIC, 1)) {
            return;
        }

        garlicApplied = true;
        int attack = getCombatDefinition().getLevel(NpcCombatSkill.ATTACK);
        int strength = getCombatDefinition().getLevel(NpcCombatSkill.STRENGTH);
        int defence = getCombatDefinition().getLevel(NpcCombatSkill.DEFENCE);
        getCombatDefinition().setLevel(NpcCombatSkill.ATTACK, Math.max(0, attack - 10));
        getCombatDefinition().setLevel(NpcCombatSkill.STRENGTH, Math.max(0, strength - 10));
        getCombatDefinition().setLevel(NpcCombatSkill.DEFENCE, Math.max(0, defence - 40));
        player.sendMessage("Count Draynor recoils from the garlic and is weakened!");
        appendDamage(player, 10, Hitmark.HIT);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDead() || !isRegistered()) {
                    container.stop();
                    return;
                }
                if (++ticks >= GARLIC_DEBUFF_TICKS) {
                    getCombatDefinition().setLevel(NpcCombatSkill.ATTACK, attack);
                    getCombatDefinition().setLevel(NpcCombatSkill.STRENGTH, strength);
                    getCombatDefinition().setLevel(NpcCombatSkill.DEFENCE, defence);
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
            }
        }, 1);
    }

    private static boolean hasHammerAndStake(Player player) {
        return player.getItems().playerHasItem(Items.HAMMER, 1)
                && player.getItems().playerHasItem(Items.STAKE, 1);
    }
}
