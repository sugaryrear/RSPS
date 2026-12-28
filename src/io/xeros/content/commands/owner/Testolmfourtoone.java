package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.content.minigames.arbograve.bosses.GreatOlm;
import io.xeros.content.minigames.arbograve.instance.ArbograveInstance;
import io.xeros.model.definitions.ItemStats;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.content.combat.weapon.CombatStyle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Testolmfourtoone extends Command {

    private static final int CYCLE_EVENT_ID = 28414;
    private static final int REGION_BASE_X = 50 * 64;
    private static final int REGION_BASE_Y = 89 * 64;
    private static final int[][] ROUTE_REGION_TILES = {
            {37, 38}, // Thumb
            {37, 43}, // Ring finger
            {37, 41}, // Middle-right
            {37, 38}, // Thumb
            {28, 41}  // Cross to the mage side to turn Olm's head
    };
    private static final Map<Player, Object> ACTIVE_RUNS = new HashMap<>();

    @Override
    public void execute(Player player, String commandName, String input) {
        if ("stop".equalsIgnoreCase(input.trim())) {
            stop(player);
            return;
        }

        if (!(player.getInstance() instanceof ArbograveInstance)) {
            player.sendMessage("Start the Chambers of Xeric raid and begin the Great Olm fight first.");
            return;
        }
        ArbograveInstance instance = (ArbograveInstance) player.getInstance();
        if (instance.getPlayers().size() != 1) {
            player.sendMessage("The 4:1 test requires a solo raid.");
            return;
        }
        boolean insideOlmChamber = isInOlmChamber(player, instance);
        boolean atOlmBarrier = instance.isOlmTestBarrierPosition(player);
        if (!insideOlmChamber && !atOlmBarrier) {
            player.sendMessage("Stand at the Olm barrier or inside the Great Olm chamber.");
            return;
        }

        int weapon = player.playerEquipment[Player.playerWeapon];
        if (weapon < 0 || ItemStats.forId(weapon).getEquipment() == null
                || ItemStats.forId(weapon).getEquipment().getAttackSpeed() != 4
                || player.getCombatConfigs().getWeaponMode() == null
                || player.getCombatConfigs().getWeaponMode().getCombatStyle() != CombatStyle.STAB
                && player.getCombatConfigs().getWeaponMode().getCombatStyle() != CombatStyle.CRUSH
                && player.getCombatConfigs().getWeaponMode().getCombatStyle() != CombatStyle.SLASH) {
            player.sendMessage("Equip a 4-tick melee weapon and select a melee combat style first.");
            return;
        }

        List<NPC> olmParts = instance.getNpcs();
        NPC head = olmParts.stream()
                .filter(npc -> npc.getNpcId() == GreatOlm.HEAD_ID && !npc.isDeadOrDying())
                .findFirst().orElse(null);
        if (head == null) {
            if (!atOlmBarrier || !instance.clickOlmStartObjectForTest(player)) {
                player.sendMessage("Could not start the Great Olm fight from the Olm barrier.");
                return;
            }
            runAfterEntry(player, instance);
            player.sendMessage("Starting the Great Olm fight, entering the room, then running the 4:1 test.");
            return;
        }
        List<NPC> claws = new ArrayList<>();
        for (NPC npc : olmParts) {
            if ((npc.getNpcId() == GreatOlm.LEFT_CLAW_ID || npc.getNpcId() == GreatOlm.RIGHT_CLAW_ID)
                    && !npc.isDeadOrDying()) {
                claws.add(npc);
            }
        }
        if (claws.isEmpty()) {
            player.sendMessage("No living Olm hand is available to attack.");
            return;
        }

        boolean eastSide = head.getX() > instance.resolveOlmPosition(3230, 5740).getX();
        List<Position> route = new ArrayList<>();
        for (int[] tile : ROUTE_REGION_TILES) {
            int x = REGION_BASE_X + (eastSide ? tile[0] : 64 - tile[0]);
            int y = REGION_BASE_Y + tile[1];
            route.add(instance.resolveOlmPosition(x, eastSide ? y : 2 * 5740 - y));
        }

        Position firstAttackTile = route.get(0);
        NPC hand = claws.stream()
                .min(Comparator.comparingInt(npc -> manhattan(npc.getPosition(), firstAttackTile)))
                .orElseThrow();

        stop(player);
        Object owner = new Object();
        ACTIVE_RUNS.put(player, owner);
        player.attacking.reset();
        player.sendMessage("Starting the solo 4:1 test. It will walk the region-12889 route and attack Olm's hand.");
        CycleEventHandler.getSingleton().addEvent(CYCLE_EVENT_ID, owner, new CycleEvent() {
            private int routeIndex;
            private int movementTicks;
            private int attackTicks;
            private boolean pathRequested;
            private boolean waitingForAttack;
            private boolean attackStarted;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected() || player.getInstance() != instance || instance.isDisposed()
                        || hand.isDeadOrDying() || hand.isUnregister()) {
                    player.sendMessage("The Olm 4:1 test stopped because the raid or target is no longer active.");
                    container.stop();
                    return;
                }

                Position destination = route.get(routeIndex);
                if (!player.getPosition().equals(destination)) {
                    if (++movementTicks > 20) {
                        player.sendMessage("Could not reach the 4:1 route tile; stopping the test.");
                        container.stop();
                        return;
                    }
                    if (!pathRequested) {
                        player.getPA().walkTo2(destination.getX() - player.getX(), destination.getY() - player.getY());
                        pathRequested = true;
                    }
                    return;
                }

                movementTicks = 0;
                pathRequested = false;
                if (routeIndex == route.size() - 1) {
                    player.attacking.reset();
                    player.sendMessage("4:1 route complete. Check the [OLM HEAD] logs for the turn and skipped special.");
                    container.stop();
                    return;
                }

                if (!waitingForAttack) {
                    if (player.attackTimer > 0) {
                        return;
                    }
                    player.attackEntity(hand);
                    waitingForAttack = true;
                    attackStarted = false;
                    attackTicks = 0;
                    return;
                }

                attackTicks++;
                if (player.attackTimer > 0) {
                    attackStarted = true;
                    player.attacking.reset();
                    if (routeIndex == route.size() - 2) {
                        routeIndex++;
                        waitingForAttack = false;
                    }
                } else if (attackStarted) {
                    routeIndex++;
                    waitingForAttack = false;
                } else if (attackTicks > 10) {
                    player.sendMessage("The hand did not start an attack; check melee range and line of sight.");
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
                ACTIVE_RUNS.remove(player, owner);
                player.attacking.reset();
            }
        }, 1);
    }

    public static void onGateFightStarted(Player player, ArbograveInstance instance) {
        if (player.debugMessage) {
            runAfterEntry(player, instance);
        }
    }

    private static void runAfterEntry(Player player, ArbograveInstance instance) {
        stop(player);
        Object owner = new Object();
        ACTIVE_RUNS.put(player, owner);
        CycleEventHandler.getSingleton().addEvent(CYCLE_EVENT_ID, owner, new CycleEvent() {
            private int ticks;

            @Override
            public void execute(CycleEventContainer container) {
                if (player.isDisconnected() || player.getInstance() != instance || instance.isDisposed()) {
                    container.stop();
                    return;
                }
                if (!player.isForceMovementActive() && isInOlmChamber(player, instance)) {
                    ACTIVE_RUNS.remove(player, owner);
                    container.stop();
                    new Testolmfourtoone().execute(player, "testolmfourtoone", "");
                } else if (++ticks >= 20) {
                    player.sendMessage("The Olm 4:1 test stopped because you did not enter the chamber.");
                    container.stop();
                }
            }

            @Override
            public void onStopped() {
                ACTIVE_RUNS.remove(player, owner);
            }
        }, 1);
    }

    private static boolean isInOlmChamber(Player player, ArbograveInstance instance) {
        Position southWest = instance.resolveOlmPosition(3227, 5730);
        Position northEast = instance.resolveOlmPosition(3237, 5748);
        return player.getX() >= southWest.getX() && player.getX() <= northEast.getX()
                && player.getY() >= southWest.getY() && player.getY() <= northEast.getY()
                && player.getHeight() == southWest.getHeight();
    }

    private static int manhattan(Position first, Position second) {
        return Math.abs(first.getX() - second.getX()) + Math.abs(first.getY() - second.getY());
    }

    private static void stop(Player player) {
        Object owner = ACTIVE_RUNS.remove(player);
        if (owner != null) {
            CycleEventHandler.getSingleton().stopEvents(owner);
            player.attacking.reset();
            player.sendMessage("Stopped the Olm 4:1 test.");
        }
    }

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Runs a solo Great Olm 4:1 tile-and-attack test.");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("[stop]");
    }
}
