package io.xeros.content.bosses.lithrikenvault;

import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.combat.npc.NPCAutoAttackBuilder;
import io.xeros.model.Animation;
import io.xeros.model.CombatType;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.NpcDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.List;

public class AdamantDragonNPC extends NPC {

    // Animations
    private static final int MELEE_ANIM = 80;
    private static final int BREATH_ANIM = 84;
    private static final int POISON_BOMB_ANIM = 84;

    // Max hits
    private static final int MELEE_MAX = 30;
    private static final int RANGE_MAX = 24;
    private static final int MAGE_MAX = 24;
    private static final int DRAGONFIRE_MAX = 65; // matches KBD red breath

    // Timing
    private static final int ATTACK_DELAY = 6;
    private static final int MELEE_HIT_DELAY = 2;
    private static final int BREATH_HIT_DELAY = 4;
    private static final int ATTACK_DISTANCE = 10;

    // Red dragonfire breath (KBD-style)
    private static final int PROJ_RED = 54;//the dragon breath
    private static final int GFX_RED = 430;

    // Range
    private static final int RANGE_PROJECTILE_ID = 258;

    // Magic
    private static final int MAGE_PROJECTILE_ID = 165;
    private static final int MAGE_END_GFX = 166;

    // Poison bomb
    private static final int POISON_PROJECTILE_ID = 1486;
    private static final int POISON_END_GFX = 1487;
    private static final int POISON_DAMAGE_MIN = 14;
    private static final int POISON_DAMAGE_MAX = 25;
    private static final int POISON_IMPACT_DELAY = 3;
    private static final int POISON_ATTACK_INTERVAL = 4;

    private NPCAutoAttack melee;
    private NPCAutoAttack redBreath;
    private NPCAutoAttack ranged;
    private NPCAutoAttack magic;
    private NPCAutoAttack poisonBomb;
    private NPCAutoAttack pause;

    private int attackCounter = 0;

    public AdamantDragonNPC(int npcIndex, int npcType, NpcDef definition) {
        super(npcIndex, npcType, definition);
        configure();
        rebuildAutoAttacks();
    }

    public AdamantDragonNPC(int npcId, Position position) {
        super(npcId, position);
        configure();
        rebuildAutoAttacks();
    }

    @Override
    public NPC provideRespawnInstance() {
        AdamantDragonNPC npc = new AdamantDragonNPC(getNpcId(),
                new Position(makeX, makeY, heightLevel));
        npc.getBehaviour().setAggressive(true);
        return npc;
    }

    private void configure() {
        getBehaviour().setAggressive(true);
        getBehaviour().setRespawn(true);
        getBehaviour().setWalkHome(true);
        getBehaviour().setRunnable(true);
    }

    // --- Projectiles ---

    private static ProjectileBase redBreathProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(PROJ_RED)
                .setSpeed(55)
                .setStartHeight(35)
                .setEndHeight(31)
                .setSendDelay(3)
                .createProjectileBase();
    }

    private static ProjectileBase rangedProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(RANGE_PROJECTILE_ID)
                .setSpeed(45)
                .setStartHeight(35)
                .setEndHeight(31)

                .setSendDelay(2)
                .createProjectileBase();
    }

    private static ProjectileBase magicProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(MAGE_PROJECTILE_ID)
                .setSpeed(45)
                .setStartHeight(35)
                .setEndHeight(31)

                .setSendDelay(2)
                .createProjectileBase();
    }

    // Same shape as Shellbane's corrosive spit projectile
    private static ProjectileBase poisonBombProjectile() {
        return new ProjectileBaseBuilder()
                .setProjectileId(POISON_PROJECTILE_ID)
                .setSpeed(140)
                .setStartHeight(70)
                .setEndHeight(5)
                .setCurve(8)
                .setPitch(16)
                .setSendDelay(2)
                .createProjectileBase();
    }

    // --- Attacks ---

    private NPCAutoAttack buildMelee() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MELEE)
                .setAnimation(new Animation(MELEE_ANIM))
                .setMaxHit(MELEE_MAX)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(MELEE_HIT_DELAY)
                .setDistanceRequiredForAttack(1)
                .setOnAttack(a -> attackCounter++)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRedBreath() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.DRAGON_FIRE)
                .setAnimation(new Animation(BREATH_ANIM))
                .setMaxHit(DRAGONFIRE_MAX)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(BREATH_HIT_DELAY)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setProjectile(redBreathProjectile())
                .setOnAttack(a -> attackCounter++)

                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildRanged() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.RANGE)
                .setAnimation(new Animation(BREATH_ANIM))
                .setMaxHit(RANGE_MAX)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(BREATH_HIT_DELAY)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setProjectile(rangedProjectile())
                .setOnAttack(a -> attackCounter++)
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildMagic() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.MAGE)
                .setAnimation(new Animation(BREATH_ANIM))
                .setMaxHit(MAGE_MAX)
                .setAttackDelay(ATTACK_DELAY)
                .setHitDelay(BREATH_HIT_DELAY)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setProjectile(magicProjectile())
                .setOnAttack(a -> attackCounter++)
                .setOnHit(h -> {
                    if (h.getVictim().isPlayer()) {
                        h.getVictim().asPlayer().gfx100(MAGE_END_GFX);
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildPoisonBomb() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAnimation(new Animation(POISON_BOMB_ANIM))
                .setAttackDamagesPlayer(false)
                .setMaxHit(0)
                .setHitDelay(1)
                .setAttackDelay(9) // slightly longer than impact delay so next attack waits
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .setOnAttack(a -> {
                    if (a.getVictim() != null && a.getVictim().isPlayer()) {
                        launchPoisonBomb(a.getVictim().asPlayer());
                    }
                })
                .createNPCAutoAttack();
    }

    private NPCAutoAttack buildPause() {
        return new NPCAutoAttackBuilder()
                .setCombatType(CombatType.SPECIAL)
                .setAttackDamagesPlayer(false)
                .setHitDelay(1)
                .setAttackDelay(1)
                .setDistanceRequiredForAttack(ATTACK_DISTANCE)
                .createNPCAutoAttack();
    }

    private void rebuildAutoAttacks() {
        melee = buildMelee();
        redBreath = buildRedBreath();
        ranged = buildRanged();
        magic = buildMagic();
        poisonBomb = buildPoisonBomb();
        pause = buildPause();
        setNpcAutoAttacks(Lists.newArrayList(melee, redBreath, ranged, magic, poisonBomb, pause));
    }

    // --- Attack selection ---

    @Override
    public void selectAutoAttack(Entity entity) {
        if (entity == null || !entity.isPlayer() || isDead()) {
            setCurrentAttack(pause);
            return;
        }

        Player target = entity.asPlayer();
        if (!isValidTarget(target)) {
            setCurrentAttack(pause);
            return;
        }

        // Poison bomb every 4 normal attacks
        if (attackCounter >= POISON_ATTACK_INTERVAL) {
            attackCounter = 0;
            setCurrentAttack(poisonBomb);
            return;
        }

        int distance = target.distanceToPoint(getX(), getY());
        if (distance <= 1) {
            // In melee: 1/4 melee, 3/4 one of the three breath styles (1/3 each)
            if (Misc.random(3) == 0) {
                setCurrentAttack(melee);
            } else {
                setCurrentAttack(randomBreathAttack());
            }
        } else {
            // Out of melee: only breath attacks, 1/3 each
            setCurrentAttack(randomBreathAttack());
        }
    }

    private NPCAutoAttack randomBreathAttack() {
        switch (Misc.random(2)) {
            case 0: return redBreath;
            case 1: return ranged;
            default: return magic;
        }
    }

    // --- Poison bomb mechanic ---

    private void launchPoisonBomb(Player target) {
        if (!isValidTarget(target)) {
            return;
        }

        facePlayer(target.getIndex());

        // Lock the tile and the player slot at fire time
        final Position lockedTile = new Position(target.getX(), target.getY(), getHeight());
        final int targetIndex = target.getIndex();

        ProjectileBase projectile = poisonBombProjectile();
        projectile.createTargetedProjectile(this, lockedTile).send(getInstance());

        int impactDelay = getProjectileHitDelay(projectile, POISON_IMPACT_DELAY);

        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (isDeadOrDying()) {
                    container.stop();
                    return;
                }

                if (++ticks < impactDelay) {
                    return;
                }

                // Broadcast impact gfx to nearby players — same call Abomination uses.
                Server.playerHandler.sendStillGfx(
                        new StillGraphic(POISON_END_GFX, 3, lockedTile),
                        getInstance());

                // 1v1: only the locked target can take damage, and only if
                // they're still standing on the tile when it lands.
                Player victim = PlayerHandler.players[targetIndex];
                if (victim != null
                        && !victim.isDead
                        && victim.getX() == lockedTile.getX()
                        && victim.getY() == lockedTile.getY()
                        && victim.getHeight() == lockedTile.getHeight()) {
                    int dmg = Misc.random(POISON_DAMAGE_MIN, POISON_DAMAGE_MAX);
                    victim.appendDamage(AdamantDragonNPC.this, dmg, Hitmark.HIT);
                    victim.sendMessage("@red@You are splashed by the dragon's poison bomb!");
                }

                container.stop();
            }
        }, 1);
    }

    private int getProjectileHitDelay(ProjectileBase projectile, int minimumTicks) {
        int ticks = (50 + projectile.getSpeed() + 15) / 30;
        return Math.max(minimumTicks, ticks + projectile.getSendDelay());
    }

    /**
     * Snapshot of players near this NPC, deduped by index.
     * Mirrors TheAbominationNPC.getRelevantPlayers() — this is what makes
     * open-world (non-instanced) AoE damage work reliably.
     */
    private List<Player> getRelevantPlayers() {
        List<Player> players = new ArrayList<>();
        boolean[] seen = new boolean[PlayerHandler.players.length];

        var localPlayers = getRegionProvider().get(getX(), getY()).playersInRegion;
        if (localPlayers == null) {
            return players;
        }

        for (Player player : localPlayers) {
            if (player == null) {
                continue;
            }

            int index = player.getIndex();
            if (index <= 0 || index >= seen.length || seen[index]) {
                continue;
            }
            seen[index] = true;

            if (player.isDead) {
                continue;
            }
            if (player.heightLevel != heightLevel) {
                continue;
            }
            if (player.getInstance() != getInstance()) {
                continue;
            }
            if (player.isInvisible()) {
                continue;
            }
            if (!player.goodDistance(player.getX(), player.getY(), getX(), getY(), 20)) {
                continue;
            }

            players.add(player);
        }

        return players;
    }

    private boolean isValidTarget(Player player) {
        return player != null
                && !player.isDead
                && !player.isDisconnected()
                && player.getInstance() == getInstance()
                && player.getHeight() == getHeight();
    }

    // --- NPC overrides ---

    @Override
    public boolean isFreezable() {
        return false;
    }

    @Override
    public boolean hasBlockAnimation() {
        return true;
    }

    @Override
    public boolean isAutoRetaliate() {
        return getBehaviour().isAggressive() && !isDead();
    }

    @Override
    public void onDeath() {
        attackCounter = 0;
        super.onDeath();
    }
}