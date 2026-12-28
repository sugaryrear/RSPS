package io.xeros.content.minigames.fracturedarchive;

import io.xeros.content.combat.Hitmark;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Combat controller for the Archive test encounter. All timers advance once per
 * instance tick, including when several players occupy the instance.
 */
final class ArchiveEncounter {
    private static final int FIGURE_ID = 16671;
    private static final int FIRST_PHASE_ID = 16674;
    private static final int SECOND_PHASE_ID = 16675;
    private static final int BLADE_ID = 16676;
    private static final int THIRD_PHASE_ID = 16677;
    private static final int[] HEALTH = {0, 2500, 2500, 3630, 4680, 5730, 6780, 7830, 8880};
    private static final int[] FINAL_HEALTH = {0, 5250, 5250, 7610, 9820, 12020, 14230, 16430, 18640};
    private final FracturedArchiveInstance instance;
    private final Position centre;
    private final Set<String> fighters = new HashSet<>();
    private final Map<String, Fragment> fragments = new HashMap<>();
    private final List<Tendril> tendrils = new ArrayList<>();
    private final Set<Integer> collapsed = new HashSet<>();
    private NPC figure;
    private NPC blade;
    private NPC boss;
    private int phase;
    private int elapsed;
    private int charge;
    private int maximum;
    private int health;
    private int quadrant;
    private int collapseAt = -1;
    private boolean completed;
    private NPC exit;

    private record Fragment(int amount, Position position) { }
    private record Tendril(int resolvesAt, List<Position> tiles) { }

    ArchiveEncounter(FracturedArchiveInstance instance, Position centre) {
        this.instance = instance;
        this.centre = centre;
    }

    void prepare(Position position) {
        if (figure != null) return;
        figure = new NPC(FIGURE_ID, position);
        instance.add(figure);
        figure.getBehaviour().setRespawn(false);
        figure.getBehaviour().setAggressive(false);
    }

    boolean isFigure(NPC npc) {
        return figure == npc;
    }

    void start() {
        if (phase != 0) return;
        List<Player> players = livingPlayers();
        if (players.isEmpty()) return;
        if (!ArchiveRewards.configured()) {
            players.forEach(player -> player.sendMessage("Archive rewards need item IDs before this fight can start."));
            return;
        }
        players.forEach(player -> fighters.add(player.getLoginName()));
        int size = Math.min(8, players.size());
        maximum = HEALTH[size];
        health = maximum;
        if (figure != null) {
            figure.unregister();
            instance.remove(figure);
            figure = null;
        }
        boss = new NPC(FIRST_PHASE_ID, centre) {
            @Override
            public boolean canBeAttacked(Entity attacker) {
                return (phase == 1 || phase == 3)
                        && (!(attacker instanceof Player player) || !instance.isFallen(player));
            }

            @Override
            public boolean canBeDamaged(Entity attacker) {
                return canBeAttacked(attacker) && super.canBeDamaged(attacker);
            }

            @Override
            public void appendDamage(Entity attacker, int damage, Hitmark mark) {
                if (!canBeDamaged(attacker) || isDeadOrDying()) return;
                int floor = phase == 1 ? 1 : 0;
                super.appendDamage(attacker, Math.min(damage,
                        Math.max(0, getHealth().getCurrentHealth() - floor)), mark);
            }
        };
        instance.add(boss);
        boss.getBehaviour().setRespawn(false);
        boss.getBehaviour().setAggressive(false);
        boss.getHealth().setMaximumHealth(maximum);
        boss.getHealth().setCurrentHealth(maximum);
        phase = 1;
        announce("The Archive sentinel awakens.");
    }

    boolean started() {
        return phase != 0;
    }

    boolean completed() {
        return completed;
    }

    void tick() {
        if (!started() || completed || boss == null) return;
        List<Player> players = livingPlayers();
        if (players.isEmpty()) return;
        elapsed++;
        if (phase == 2) {
            if (elapsed >= 123) transition(3);
        } else {
            health = boss.getHealth().getCurrentHealth();
            if (phase == 1 && health <= 1) {
                transition(2);
            } else if (phase == 3 && health <= 0) {
                completed = true;
                ArchiveRewards.roll(new ArrayList<>(instance.getPlayers()), fighters.size());
                announce("The Archive sentinel falls. Return to the passageway.");
                fragments.clear();
                for (Player player : players) player.getPA().resetHealthHud();
                exit = new NPC(16683, centre);
                instance.add(exit);
                exit.getBehaviour().setRespawn(false);
                exit.getBehaviour().setAggressive(false);
                return;
            }
        }
        for (Player player : players) {
            player.getPA().sendHealthHud(1, "Archive sentinel | Charge " + charge, health, maximum);
        }
        if (phase == 1) {
            tickFirstPhase(players);
        } else if (phase == 2 && elapsed % 5 == 0) {
            for (Player player : players) {
                if (quadrant(player.getPosition()) != quadrant) {
                    player.appendDamage(boss, 20, Hitmark.HIT);
                }
            }
            quadrant = (quadrant + 1) % 4;
        } else if (phase == 3) {
            tickFinalPhase(players);
        }
    }

    private void tickFirstPhase(List<Player> players) {
        if (elapsed % 5 == 0) {
            boolean ranged = Math.random() < 0.5;
            for (Player player : players) {
                boolean protectedAttack = ranged ? player.protectingRange() : player.protectingMagic();
                int damage = 6 + (int) (Math.random() * 9);
                player.appendDamage(boss, protectedAttack ? damage / 3 : damage, Hitmark.HIT);
            }
        }
        if (elapsed % 24 == 1) {
            announce("The Archive floor begins to crack.");
            for (int index = 0; index < 7; index++) {
                List<Position> tiles = new ArrayList<>();
                int offset = index - 3;
                for (int distance = 2; distance < 10; distance++) {
                    tiles.add(new Position(centre.getX() + offset, centre.getY() + distance,
                            centre.getHeight()));
                }
                tendrils.add(new Tendril(elapsed + 5 + index * 2, tiles));
            }
        }
        tendrils.removeIf(tendril -> {
            if (elapsed < tendril.resolvesAt()) return false;
            boolean intercepted = false;
            for (Player player : players) {
                if (tendril.tiles().stream().anyMatch(tile -> player.getPosition().withinDistance(tile, 0))) {
                    intercepted = true;
                    player.getHealth().increase(2);
                }
            }
            if (!intercepted) charge = Math.min(96, charge + 2);
            return true;
        });
    }

    private void tickFinalPhase(List<Player> players) {
        int cycle = elapsed % 60;
        if (cycle == 0) {
            for (Player player : players) {
                int amount = player.getHealth().getCurrentHealth() / 2;
                player.appendDamage(boss, amount, Hitmark.HIT);
                Position tile = new Position(centre.getX() + (player.getX() < centre.getX() ? -4 : 4),
                        centre.getY() + (player.getY() < centre.getY() ? -4 : 4), centre.getHeight());
                fragments.put(player.getLoginName(), new Fragment(amount, tile));
                player.sendMessage("A fragment of your soul has been drawn away.");
            }
        }
        for (Player player : players) {
            Fragment fragment = fragments.get(player.getLoginName());
            if (fragment != null && player.getPosition().withinDistance(fragment.position(), 0)) {
                player.getHealth().increase(fragment.amount());
                fragments.remove(player.getLoginName());
            }
        }
        if (cycle == 18) {
            for (Player player : players) {
                Fragment fragment = fragments.remove(player.getLoginName());
                if (fragment != null) {
                    health = Math.min(maximum, health + fragment.amount());
                    boss.getHealth().setCurrentHealth(health);
                }
            }
        }
        if (elapsed % 5 == 0) {
            for (Player player : players) {
                if (quadrant(player.getPosition()) != quadrant) {
                    player.appendDamage(boss, 15, Hitmark.HIT);
                }
            }
        }
        int nextCollapse = maximum * (3 - collapsed.size()) / 4;
        if (collapsed.size() < 3 && collapseAt < 0 && health <= nextCollapse) {
            collapseAt = elapsed + 11;
            announce("The floor is collapsing. Move to another quadrant.");
        }
        if (collapseAt >= 0 && elapsed >= collapseAt) {
            collapsed.add(quadrant);
            for (Player player : players) {
                if (collapsed.contains(quadrant(player.getPosition()))) {
                    player.appendDamage(boss, player.getHealth().getCurrentHealth(), Hitmark.HIT);
                }
            }
            do {
                quadrant = (quadrant + 1) % 4;
            } while (collapsed.contains(quadrant));
            collapseAt = -1;
        }
    }

    private void transition(int next) {
        phase = next;
        elapsed = 0;
        tendrils.clear();
        if (next == 3) {
            if (blade != null) {
                blade.unregister();
                instance.remove(blade);
                blade = null;
            }
            boss.requestTransform(THIRD_PHASE_ID);
            maximum = FINAL_HEALTH[Math.min(8, fighters.size())];
            health = Math.max(1, Math.min(health, maximum));
            boss.getHealth().setMaximumHealth(maximum);
            boss.getHealth().setCurrentHealth(health);
        } else if (next == 2) {
            boss.requestTransform(SECOND_PHASE_ID);
            maximum = FINAL_HEALTH[Math.min(8, fighters.size())];
            health = maximum;
            boss.getHealth().setMaximumHealth(maximum);
            boss.getHealth().setCurrentHealth(maximum);
            blade = new NPC(BLADE_ID, centre) {
                @Override
                public void appendDamage(Entity attacker, int damage, Hitmark mark) {
                    if (phase != 2 || !(attacker instanceof Player player)
                            || instance.isFallen(player) || isDeadOrDying()) return;
                    int transferred = Math.max(0, damage) * 43 / 100;
                    ArchiveEncounter.this.health = Math.max(maximum * 3 / 4, ArchiveEncounter.this.health - transferred);
                    boss.getHealth().setCurrentHealth(ArchiveEncounter.this.health);
                    super.appendDamage(attacker, 0, mark);
                }
            };
            instance.add(blade);
            blade.getBehaviour().setRespawn(false);
            blade.getBehaviour().setAggressive(false);
            announce("The sentinel retreats. Cross the marked quadrant.");
        }
    }

    private int quadrant(Position position) {
        boolean east = position.getX() >= centre.getX();
        boolean north = position.getY() >= centre.getY();
        return east ? (north ? 0 : 1) : (north ? 3 : 2);
    }

    private List<Player> livingPlayers() {
        List<Player> players = new ArrayList<>();
        for (Player player : instance.getPlayers()) {
            if (!player.isDead() && !player.isDisconnected() && !instance.isFallen(player)) players.add(player);
        }
        return players;
    }

    private void announce(String message) {
        instance.getPlayers().forEach(player -> player.sendMessage(message));
    }

    void close() {
        fragments.clear();
        tendrils.clear();
        instance.getPlayers().forEach(player -> player.getPA().resetHealthHud());
        if (figure != null) figure.unregister();
        if (blade != null) blade.unregister();
        if (exit != null) exit.unregister();
        if (boss != null && !boss.isDead()) boss.unregister();
    }

    boolean isExit(NPC npc) {
        return exit == npc;
    }
}
