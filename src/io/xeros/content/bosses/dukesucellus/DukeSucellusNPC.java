package io.xeros.content.bosses.dukesucellus;

import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.common.CommonCombatMethod;
import io.xeros.content.combat.range.RangeData;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.leaderboards.LeaderboardType;
import io.xeros.content.leaderboards.LeaderboardUtils;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

public final class DukeSucellusNPC extends NPC {
    private static final int MELEE_ANIMATION = 10176;
    private static final int MAGIC_ANIMATION = 10177;
    private static final int GAZE_ANIMATION = 10180;
    private static final int GAS_ANIMATION = 10178;
    private static final int MELEE_GRAPHIC = 2439;

    private DukeSucellus encounter;
    private int automaticAttacks;
    private int gasAttacks;
    private int gasInterval = 3;
    private boolean hasGazed;
    private boolean justGazed;
    private int nextAttackSpeed;

    public DukeSucellusNPC(int npcIndex, int npcId, NpcDef definition) {
        super(npcIndex, npcId, definition);
    }

    @Override
    public boolean canIgnoreProjectileClipping() {
        return true;
    }

    @Override
    public boolean shouldPathfindToTarget() {
        return false;
    }

    @Override
    public int getDeathAnimation() {
        return 10181;
    }

    @Override
    public boolean handleItemOnNpc(Player player, int itemId, int slot) {
        return encounter != null && encounter.feed(player, itemId);
    }

    @Override
    public void onDeath() {
        Player owner = encounter == null ? null : encounter.getOwner();
        if (owner != null) {
            Achievements.increase(owner, AchievementType.DUKE_SUCELLUS, 1);
            LeaderboardUtils.addCount(LeaderboardType.DUKE_SUCELLUS, owner, 1);
        }
        if (encounter != null) {
            encounter.onBossDeath(this);
        }
    }

    public void setEncounter(DukeSucellus encounter) {
        this.encounter = encounter;
    }

    DukeSucellus getEncounter() {
        return encounter;
    }

    public CommonCombatMethod createCombatMethod() {
        return new CommonCombatMethod() {
            @Override
            public boolean prepareAttack(Entity entity, Player target) {
                if (encounter == null || target != encounter.getOwner() || !encounter.isAwake()) {
                    return false;
                }
                performNextAttack(target);
                return true;
            }

            @Override
            public int getAttackSpeed(Entity entity) {
                int speed = nextAttackSpeed > 0 ? nextAttackSpeed : currentAttackSpeed();
                nextAttackSpeed = 0;
                return speed;
            }

            @Override
            public int moveCloseToTargetTileRange(Entity entity) {
                return 2;
            }
        };
    }

    private void performNextAttack(Player target) {
        if (automaticAttacks >= 5) {
            automaticAttacks = 0;
            hasGazed = true;
            justGazed = true;
            nextAttackSpeed = 6;
            gaze(target);
            return;
        }
        if (hasGazed && gasAttacks >= gasInterval && !justGazed) {
            gasAttacks = 0;
            gasInterval = getHealth().getCurrentHealth() > 364 ? 5
                    : getHealth().getCurrentHealth() > 121 ? 4 : 3;
            int gasCount = getHealth().getCurrentHealth() <= 242 ? 2 : 1;
            nextAttackSpeed = (gasCount - 1) * 3 + currentAttackSpeed() - 1;
            gas(target);
            return;
        }
        automaticAttacks++;
        if (hasGazed) {
            gasAttacks++;
        }
        justGazed = false;
        nextAttackSpeed = currentAttackSpeed();
        if (inMeleeRange(target)) {
            melee(target);
        } else {
            magic(target);
        }
    }

    private int currentAttackSpeed() {
        return getHealth().getCurrentHealth() <= 121 ? 4 : 5;
    }

    private boolean inMeleeRange(Player target) {
        int x = getX();
        int y = getY();
        int size = getSize();
        int playerX = target.getX();
        int playerY = target.getY();
        boolean alongX = playerX >= x && playerX < x + size;
        boolean alongY = playerY >= y && playerY < y + size;
        return alongX && (playerY == y - 1 || playerY == y + size)
                || alongY && (playerX == x - 1 || playerX == x + size);
    }

    private void melee(Player target) {
        setAttackType(CombatType.MELEE);
        startAnimation(MELEE_ANIMATION);
        startGraphic(new Graphic(MELEE_GRAPHIC));
        int chip = target.protectingMelee() ? 5 : 11;
        int slam = target.protectingMelee() ? 42 : 56;
        if (target.getPosition().withinDistance(getPosition(), 2)) {
            target.appendDamage(this, Misc.random(chip), Hitmark.HIT);
        }
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (encounter != null && encounter.isAwake()
                        && target.getPosition().withinDistance(getPosition(), 1)) {
                    target.appendDamage(DukeSucellusNPC.this, Misc.random(slam), Hitmark.HIT);
                }
                container.stop();
            }
        }, 2);
    }

    private void magic(Player target) {
        setAttackType(CombatType.MAGE);
        startAnimation(MAGIC_ANIMATION);
        RangeData.fireProjectileNPCtoPLAYER(this, target, 50, 70, 2434, 35, 0, 37, 10);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (encounter != null && encounter.isAwake() && target.playerLevel[3] > 0) {
                    int max = target.protectingMagic() ? 24 : 48;
                    target.appendDamage(DukeSucellusNPC.this, Misc.random(max), Hitmark.HIT);
                    target.startGraphic(new Graphic(2435));
                }
                container.stop();
            }
        }, 4);
    }

    private void gaze(Player target) {
        startAnimation(GAZE_ANIMATION);
        target.sendMessage("Duke Sucellus turns his gaze upon you...");
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (encounter != null && encounter.isAwake() && target.playerLevel[3] > 0
                        && !DukeSucellusHazards.hiddenFromDuke(DukeSucellusNPC.this, target)) {
                    target.sendMessage("You failed to avoid Duke Sucellus' gaze.");
                    target.freezeTimer = Math.max(target.freezeTimer, 5);
                    target.startGraphic(new Graphic(369));
                    target.appendDamage(DukeSucellusNPC.this, Misc.random(101), Hitmark.HIT);
                } else {
                    target.sendMessage("You manage to avoid Duke Sucellus' gaze.");
                }
                container.stop();
            }
        }, 4);
    }

    private void gas(Player target) {
        setAttackType(CombatType.MAGE);
        startAnimation(GAS_ANIMATION);
        DukeSucellusHazards.gas(this, target);
        if (getHealth().getCurrentHealth() <= 242) {
            CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (encounter != null && encounter.isAwake() && target.playerLevel[3] > 0) {
                        DukeSucellusHazards.gas(DukeSucellusNPC.this, target);
                    }
                    container.stop();
                }
            }, 3);
        }
    }
}
