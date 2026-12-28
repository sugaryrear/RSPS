package io.xeros.content.bosses.whisperer;

import io.xeros.Server;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.Items;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.StillGraphic;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.util.Misc;

public final class TheWhisperer {

    public static final int FIGURE_NPC_ID = 12203;
    public static final int NPC_ID = 12204;
    public static final int MELEE_FORM_NPC_ID = 12205;
    public static final int TENTACLE_NPC_ID = 12208;
    public static final int SHADOW_COLUMN_NPC_ID = 12209;
    public static final int COLUMN_NPC_ID = 12210;
    public static final int SOUL_NPC_ID = 12211;
    public static final int SHADOW_SOUL_NPC_ID = 12212;
    public static final int ACTIVE_FRAGMENT_ID = 28356;
    public static final int INACTIVE_FRAGMENT_ID = 28357;
    public static final int LIGHT_SEED_OBJECT_ID = 47573;
    public static final int DARK_SEED_OBJECT_ID = 47574;
    public static final int NORMAL_SEED_OBJECT_ID = 47575;

    private static final ProjectileBase RANGED_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(2444)
            .setSpeed(90)
            .setStartHeight(87)
            .setEndHeight(25)
            .setCurve(0)
            .setPitch(254)
            .setScale(128)
            .setDelay(30)
            .createProjectileBase();
    private static final ProjectileBase MAGIC_PROJECTILE = new ProjectileBaseBuilder()
            .setProjectileId(2445)
            .setSpeed(90)
            .setStartHeight(87)
            .setEndHeight(25)
            .setCurve(0)
            .setPitch(254)
            .setScale(128)
            .setDelay(30)
            .createProjectileBase();
    private TheWhisperer() {
    }

    public static boolean handleNpcOption(Player player, NPC npc) {
        if (npc == null || npc.getNpcId() != FIGURE_NPC_ID) {
            return false;
        }

        if (player.getInstance() != null) {
            player.sendMessage(player.getInstance() instanceof WhispererInstance
                    ? "The Whisperer is already waiting for you."
                    : "You cannot enter the Whisperer's lair from another instance.");
            return true;
        }

        if (!player.getItems().playerHasItem(Items.BLACKSTONE_FRAGMENT)
                && !player.getItems().playerHasItem(Items.BLACKSTONE_FRAGMENT_28357)) {
            player.sendMessage("It would not be wise to proceed without a way to traverse the Shadow Realm.");
            return true;
        }

        new WhispererInstance().enter(player);
        return true;
    }

    public static boolean handleItemOption(Player player, int itemId, int itemSlot) {
        return player.getInstance() instanceof WhispererInstance
                && player.getInstance().handleItemAction(player, itemId, itemSlot);
    }

    public static void handleAttacks(NPC npc, Player target) {
        if (!isValidTarget(npc, target)) {
            return;
        }

        if (isInMeleeRange(npc, target)) {
            handleMelee(npc, target);
        } else {
            handleVolley(npc, target);
        }
    }

    static int bindingFlightTicks(int distance) {
        return (bindingFlightCycles(distance) + 29) / 30;
    }

    static ProjectileBase bindingProjectile(int distance) {
        return new ProjectileBaseBuilder()
                .setProjectileId(2467)
                .setSpeed(bindingFlightCycles(distance))
                .setStartHeight(145)
                .setEndHeight(0)
                .setCurve(16)
                .setScale(150)
                .setDelay(80)
                .createProjectileBase();
    }

    private static int bindingFlightCycles(int distance) {
        if (distance == 3) {
            return 200;
        }
        return distance == 4 ? 180 : 170;
    }

    private static void handleVolley(NPC npc, Player target) {
        WhispererNPC whisperer = npc instanceof WhispererNPC ? (WhispererNPC) npc : null;
        CombatType firstStyle = whisperer != null && whisperer.isEnraged()
                ? whisperer.getEnrageStyle()
                : Misc.random(1) == 0 ? CombatType.MAGE : CombatType.RANGE;
        int hand = whisperer != null && whisperer.isEnraged()
                ? whisperer.getEnrageAttackIndex() & 1
                : 0;
        CycleEventHandler.getSingleton().addEvent(npc, new CycleEvent() {
            private int shot;

            @Override
            public void execute(CycleEventContainer container) {
                if (!isValidTarget(npc, target)) {
                    container.stop();
                    return;
                }

                if (isInMeleeRange(npc, target)) {
                    if (whisperer != null) {
                        whisperer.onVolleyInterruptedByMelee();
                    }
                    handleMelee(npc, target);
                    container.stop();
                    return;
                }

                shot++;
                CombatType style = whisperer == null
                        ? firstStyle
                        : whisperer.getVolleyStyle(shot - 1, firstStyle);
                ProjectileBase projectile = style == CombatType.MAGE ? MAGIC_PROJECTILE : RANGED_PROJECTILE;
                boolean alternateHand = ((hand + shot - 1) & 1) != 0;
                int animation = style == CombatType.MAGE
                        ? alternateHand ? 10244 : 10243
                        : alternateHand ? 10238 : 10237;
                npc.startAnimation(animation);
                projectile.createTargetedProjectile(npc, target).send(npc.getInstance());
                scheduleHit(npc, target, style, style == CombatType.MAGE ? 36 : 40);
                if (whisperer != null && whisperer.isEnraged()) {
                    whisperer.spawnEnrageTentacles();
                }

                if (shot >= (whisperer != null && whisperer.isEnraged() ? 1 : 3)) {
                    container.stop();
                }
            }
        }, 1);
    }

    private static void scheduleHit(NPC npc, Player target, CombatType style, int maxHit) {
        CycleEventHandler.getSingleton().addEvent(npc, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (!isValidTarget(npc, target)) {
                    container.stop();
                    return;
                }

                boolean protectedStyle = style == CombatType.MAGE
                        ? target.protectingMagic()
                        : target.protectingRange();
                int damage = protectedStyle ? 0 : Misc.random(1, maxHit);
                target.getDamageQueue().add(new Damage(target, damage, 0, target.playerEquipment,
                        damage > 0 ? Hitmark.HIT : Hitmark.MISS, style));
                container.stop();
            }
        }, 3);
    }

    private static void handleMelee(NPC npc, Player target) {
        npc.startAnimation(10234);
        int rolledDamage = Misc.random(28, 42);
        int damage = target.protectingMelee() ? rolledDamage * 2 / 3 : rolledDamage;
        scheduleMeleeHit(npc, target, damage, 1);
        scheduleMeleeHit(npc, target, damage, 2);
    }

    private static void scheduleMeleeHit(NPC npc, Player target, int damage, int delay) {
        CycleEventHandler.getSingleton().addEvent(npc, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isValidTarget(npc, target)) {
                    target.getDamageQueue().add(new Damage(target, damage, 0, target.playerEquipment,
                            damage > 0 ? Hitmark.HIT : Hitmark.MISS, CombatType.MELEE));
                }
                container.stop();
            }
        }, delay);
    }

    private static boolean isInMeleeRange(NPC npc, Player player) {
        int size = npc.getSize();
        int dx = Math.max(Math.max(npc.getX() - player.getX(), player.getX() - (npc.getX() + size - 1)), 0);
        int dy = Math.max(Math.max(npc.getY() - player.getY(), player.getY() - (npc.getY() + size - 1)), 0);
        return dx + dy <= 1;
    }

    private static boolean isValidTarget(NPC npc, Player player) {
        return npc != null && player != null && !npc.isDeadOrDying() && !player.isDead()
                && player.getHealth().getCurrentHealth() > 0
                && npc.getInstance() != null && npc.getInstance() == player.getInstance()
                && npc.getHeight() == player.getHeight()
                && npc.getDistance(player.getX(), player.getY()) <= 15;
    }

    public static void handleSplashAttack(NPC npc, Player target) {
        if (!isValidTarget(npc, target)) {
            return;
        }

        int playerX = target.getX();
        int playerY = target.getY();
        int height = target.getHeight();
        int[][] offsets = {{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
        for (int[] offset : offsets) {
            int spawnX = playerX + offset[0];
            int spawnY = playerY + offset[1];
            int deltaX = playerX - spawnX;
            int deltaY = playerY - spawnY;
            int steps = Math.max(Math.abs(deltaX), Math.abs(deltaY)) + 1;

            for (int step = 0; step <= steps; step++) {
                int x = spawnX + deltaX * step / steps;
                int y = spawnY + deltaY * step / steps;
                int gfx = 2447 + step;
                sendGfxWithDelay(npc, target, x, y, height, gfx, step);
            }
        }
    }

    private static void sendGfxWithDelay(NPC npc, Player player, int x, int y, int height, int gfx, int delay) {
        CycleEventHandler.getSingleton().addEvent(npc, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (isValidTarget(npc, player)) {
                    Server.playerHandler.sendStillGfx(new StillGraphic(gfx, new Position(x, y, height)), player.getPosition());
                    if (x == player.getX() && y == player.getY()) {
                        player.appendDamage(npc, 1, Hitmark.HIT);
                        player.startGraphic(new Graphic(2450));
                    }
                }
                container.stop();
            }
        }, delay);
    }
}
