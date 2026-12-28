package io.xeros.content.bosses.nightmare;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.bosses.nightmare.attack.SleepWalkers;
import io.xeros.content.bosses.nightmare.attack.Curse;
import io.xeros.content.bosses.nightmare.attack.FlowerPower;
import io.xeros.content.bosses.nightmare.attack.GraspingClaws;
import io.xeros.content.bosses.nightmare.attack.Husks;
import io.xeros.content.bosses.nightmare.attack.Parasites;
import io.xeros.content.bosses.nightmare.attack.Spores;
import io.xeros.content.bosses.nightmare.attack.Surge;
import io.xeros.content.bosses.nightmare.attack.StandardMage;
import io.xeros.content.bosses.nightmare.attack.StandardMelee;
import io.xeros.content.bosses.nightmare.attack.StandardRanged;
import io.xeros.content.bosses.nightmare.phase.Phase1;
import io.xeros.content.bosses.nightmare.phase.Phase2;
import io.xeros.content.bosses.nightmare.phase.Phase3;
import io.xeros.content.bosses.nightmare.totem.TotemSpawn;
import io.xeros.content.bosses.nightmare.totem.Totems;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.death.NPCDeath;
import io.xeros.content.combat.formula.MeleeMaxHit;
import io.xeros.content.combat.npc.NPCAutoAttack;
import io.xeros.content.event.eventcalendar.EventChallenge;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.leaderboards.LeaderboardType;
import io.xeros.content.leaderboards.LeaderboardUtils;
import io.xeros.content.taskmaster.TaskMasterKills;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static io.xeros.content.bosses.nightmare.NightmareConstants.*;

public class Nightmare extends NPC {

    private NightmareAttack nightmareAttack;
    private int autoAttacks;
    private int attacksUntilSpecial;
    private boolean lastSpecialWasClaws;
    private Class<? extends NightmareAttack> lastPhaseSpecial;
    private long nextAttackAfterSpecial;

    private Totems totems;
    private NightmarePhase phase;
    private int phaseIndex;
    private final List<NightmarePhase> phases = Lists.newArrayList(new Phase1(), new Phase2(), new Phase3());

    private int shields;
    private boolean onHealth;
    private int nightmareHealth;

    private int deathTimer;
    private int respawnTimer;
    private int awakeTimer;
    private boolean useSleepwalkers;

    private List<Player> rareRollPlayers = Lists.newArrayList();

    public Nightmare(InstancedArea instancedArea) {
        super(NIGHTMARE_SLEEPING_ID, instancedArea.resolve(NIGHTMARE_SPAWN_POSITION));
        instancedArea.add(this);
        resetForSpawn();
        getBehaviour().setWalkHome(false);
        getBehaviour().setRespawn(false);
    }

    public void resetForSpawn() {
        rareRollPlayers = Lists.newArrayList();
        autoAttacks = 0;
        nextAttackAfterSpecial = 0;
        nightmareHealth = HEALTH;
        phaseIndex = -1; // set to -1
        phase = null;
        onHealth = false;
        walkingType = 0;
        totems = new Totems(this);
        respawnTimer = 25;
        Preconditions.checkState(nextPhase(), "Cannot phase!");
        setNpcAutoAttacks(Lists.newArrayList(
                new StandardMelee().apply(this),
                new StandardMage().apply(this),
                new StandardRanged().apply(this)
        ));
    }

    @Override
    public boolean susceptibleTo(HealthStatus status) {
        return false;
    }

    @Override
    public void setDead(boolean dead) {
        // Ignored
    }

    @Override
    public boolean hasBlockAnimation() {
        return false;
    }

    @Override
    public boolean canBeDamaged(Entity entity) {
        return isAlive() && !onHealth;
    }

    @Override
    public boolean canBeAttacked(Entity entity) {
        return isAlive();
    }

    @Override
    public boolean isAutoRetaliate() {
        return isAlive();
    }

    @Override
    public void process() {
        try {
            Preconditions.checkState(getInstance() != null);
            if (deathTimer > 0 && processDeath()) {
               return;
            }

            if (respawnTimer > 0) {
                processRespawn();
            } else if (awakeTimer > 0) {
                processAwaken();
            } else {
                processCombat();
            }
        } catch (Exception e) {
            e.printStackTrace();
            unregister();
        }
    }

    private void processCombat() {
        if (getPlayerAttackingIndex() <= 0 || Server.getTickCount() % 10 == 0)
            setPlayerAttackingIndex(getTank().getIndex()); // Killer id sets attacking?

        if (!isSleepwalkers()) {
            if (nightmareAttack == null || nightmareAttack.isStopped()) {
                if (useSleepwalkers) {
                    nightmareAttack = new SleepWalkers();
                    useSleepwalkers = false;
                } else {
                    if (autoAttacks >= attacksUntilSpecial && attackTimer == 1) {
                        nightmareAttack = selectSpecialAttack();
                        nextAttackAfterSpecial = Server.getTickCount() + getSpecialDuration(nightmareAttack);
                        attacksUntilSpecial = 1 + Misc.trueRand(5);
                        lastSpecialWasClaws = nightmareAttack instanceof GraspingClaws;
                        if (!lastSpecialWasClaws) {
                            lastPhaseSpecial = nightmareAttack.getClass();
                        }
                        autoAttacks = 0;
                    }
                }
            }
        } else if (nightmareAttack.isStopped()) {
            nightmareHealth = getHealth().getCurrentHealth();

            onHealth = false;
            getHealth().setCurrentHealth(shields);
            getHealth().setMaximumHealth(shields);
            Preconditions.checkState(nextPhase(), "Cannot phase!");
        }

        if (nightmareAttack != null && !nightmareAttack.isStopped()) {
            nightmareAttack.tick(this);
            nightmareAttack.ticked();
            facePlayer(0);
        } else {
            if (nightmareAttack != null && nightmareAttack.isStopped() && nextAttackAfterSpecial > 0) {
                int remainingTicks = (int) Math.max(0, nextAttackAfterSpecial - Server.getTickCount());
                attackTimer = remainingTicks + 1;
                nextAttackAfterSpecial = 0;
            }
            super.process();
        }

        if (getHealth().getCurrentHealth() == 0) {
            if (!onHealth && !totems.isActive()) {
                // Shields are down!
                totems.becomeVulnerable();
                onHealth = true;
                getHealth().setCurrentHealth(nightmareHealth);
                getHealth().setMaximumHealth(HEALTH);
            }
        }

        if (totems.isActive()) {
            totems.process();
            if (totems.readyToPhase()) {
                if (onLastPhase()) {
                    kill();
                } else {
                    useSleepwalkers = true;
                }
            }
        }
    }

    public void kill() {
        getInstance().getNpcs().stream().filter(npc -> !npc.equals(this) && !TotemSpawn.isTotem(npc))
                .forEach(npc -> npc.appendDamage(npc, npc.getHealth().getCurrentHealth(), Hitmark.HIT));
        deathTimer = 16;

        startAnimation(NIGHTMARE_DEATH_ANIMATION);
    }

    private boolean processDeath() {
        setPlayerAttackingIndex(0);
        facePlayer(0);
        deathTimer--;

        if (deathTimer == 0) {
            List<Player> players = getInstance().getPlayers().stream().filter(plr ->
                    !plr.isDead && NightmareConstants.BOUNDARY.in(plr)).collect(Collectors.toList());
            rareRollPlayers = Misc.randoms(players, 2);

            players.forEach(plr -> {
                for (TaskMasterKills taskMasterKills : plr.getTaskMaster().taskMasterKillsList) {
                    if (taskMasterKills.getDesc().contains("Nightmare")) {
                        taskMasterKills.incrementAmountKilled(1);
                        plr.getTaskMaster().trackActivity(plr, taskMasterKills);
                    }
                }
                Achievements.increase(plr, AchievementType.NIGHTMARE, 1);
                NPCDeath.dropItemsFor(this, plr, NIGHTMARE_ACTIVE_ID);
                plr.getEventCalendar().progress(EventChallenge.KILL_X_NIGHTMARE);
                LeaderboardUtils.addCount(LeaderboardType.NIGHTMARE, plr, 1);
                plr.getSlayer().killTaskMonster(this);
                plr.getBossTimers().death(this);

            });
            resetForSpawn();
            return false;
        } else if (deathTimer == 8) {
            requestTransform(NIGHTMARE_SLEEPING_ID);
            return true;
        } else {
            return true;
        }
    }

    private void processRespawn() {
        respawnTimer--;
        if (respawnTimer % 16 == 0) {
            int seconds = (respawnTimer / 16) * 10;
            if (seconds > 0) {
                getInstance().getPlayers().forEach(plr -> plr.sendMessage("The Nightmare will awaken in " + seconds + " seconds!"));
                asNPC().increaseDefence(150);
            }
        }

        if (respawnTimer == 0) {
            awakeTimer = AWAKE_TIMER;
        }
    }

    private void processAwaken() {
        awakeTimer--;
        if (awakeTimer == 10) {
            startAnimation(NIGHTMARE_AWAKE_ANIMATION);
            requestTransform(NIGHTMARE_ACTIVE_ID);
        } else if (awakeTimer == 0) {
            determineShieldHealth();
            totems.scaleHealth();
            attackTimer = 2;
            getInstance().getPlayers().forEach(plr -> plr.sendMessage("@red@The Nightmare has awoken!"));
        }
    }

    private boolean isSleepwalkers() {
        return nightmareAttack != null && nightmareAttack.getClass() == SleepWalkers.class;
    }

    private boolean onLastPhase() {
        return phaseIndex == phases.size() - 1;
    }

    private boolean nextPhase() {
        if (phaseIndex + 1 < phases.size()) {
            asNPC().increaseDefence(150);
            nightmareAttack = null;
            phaseIndex++;
            phase = phases.get(phaseIndex);
            phase.start(this);
            attacksUntilSpecial = 1 + Misc.trueRand(5);
            lastSpecialWasClaws = Misc.trueRand(2) == 0;
            lastPhaseSpecial = null;
            autoAttacks = 0;
            return true;
        } else {
            return false;
        }
    }

    private NightmareAttack selectSpecialAttack() {
        boolean clawsNext = lastSpecialWasClaws
                ? Misc.trueRand(100) < 15
                : Misc.trueRand(100) < 80;
        if (clawsNext) {
            return new GraspingClaws();
        }

        List<NightmareAttack> specials = Lists.newArrayList(phase.getAttacks());
        specials.removeIf(attack -> attack instanceof GraspingClaws
                || attack.getClass() == lastPhaseSpecial);
        if (specials.isEmpty()) {
            specials = Lists.newArrayList(phase.getAttacks());
            specials.removeIf(attack -> attack instanceof GraspingClaws);
        }
        return specials.get(Misc.trueRand(specials.size()));
    }

    private int getSpecialDuration(NightmareAttack attack) {
        if (attack instanceof GraspingClaws) return 9;
        if (attack instanceof FlowerPower) return 15;
        if (attack instanceof Surge) return 12;
        if (attack instanceof Husks || attack instanceof Curse || attack instanceof Parasites || attack instanceof Spores) return 6;
        throw new IllegalStateException("Unknown Nightmare special: " + attack.getClass().getName());
    }

    private Player getTank() {
        Preconditions.checkState(!getInstance().getPlayers().isEmpty(), "No players!");
        List<Player> players = getInstance().getPlayers().stream().sorted(Comparator.comparingInt(MeleeMaxHit::bestMeleeDef)).collect(Collectors.toList());

        return players.get(players.size() - 1);
    }

    private void determineShieldHealth() {
        int count = getInstance().getPlayers().size();
        if (count <= 3) {
            shields = MIN_SHIELD;
        } else {
            shields = MIN_SHIELD + ((count - 3) * SHIELD_SCALE_FACTOR);
            if (shields > MAX_SHIELD) {
                shields = MAX_SHIELD;
            }
        }

        getHealth().setMaximumHealth(shields);
        getHealth().setCurrentHealth(shields);
    }

    public boolean checkPlayerState(Player player) {
        return getInstance() != null && getInstance().getPlayers().contains(player);
    }

    public void transformToStandard() {
        requestTransform(NIGHTMARE_ACTIVE_ID);
    }

    public NightmarePhase getPhase() {
        return phase;
    }

    public boolean isJoinable() {
        return respawnTimer != 0;
    }

    public boolean isAlive() {
        return awakeTimer == 0 && respawnTimer == 0 && deathTimer == 0;
    }

    @Override
    public void attack(Player player, NPCAutoAttack autoAttack) {
        int previousAttackTimer = attackTimer;
        super.attack(player, autoAttack);
        if (isAlive() && previousAttackTimer == 0 && attackTimer > 0) {
            autoAttacks++;
        }
    }

    public Totems getTotems() {
        return totems;
    }

    public boolean isOnHealth() {
        return onHealth;
    }

    public List<Player> getRareRollPlayers() {
        return rareRollPlayers;
    }
}
