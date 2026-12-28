package io.xeros.content.combat.core;

import io.xeros.content.bosses.BossHealthHud;
import io.xeros.content.bosses.leviathan.LeviathanNPC;
import io.xeros.content.bosses.kalphitequeen.KalphiteQueenNPC;
import io.xeros.content.combat.Damage;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.effects.damageeffect.DamageEffect;
import io.xeros.content.combat.effects.damageeffect.impl.TridentOfTheSwampEffect;
import io.xeros.content.combat.magic.CombatSpellData;
import io.xeros.content.combat.magic.CrystalStaff;
import io.xeros.content.combat.magic.MagicConfig;
import io.xeros.content.combat.magic.SanguinestiStaff;
import io.xeros.content.combat.magic.SoundData;
import io.xeros.content.perky.PerkSystem;
import io.xeros.content.perky.Perks;
import io.xeros.content.combat.range.RangeData;
import io.xeros.content.skills.Skill;
import io.xeros.content.skills.herblore.PoisonedWeapon;
import io.xeros.model.Animation;
import io.xeros.model.AnimationPriority;
import io.xeros.model.Graphic;
import io.xeros.model.SoundType;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.EntityReference;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.ClientGameTimer;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.util.Misc;
import org.apache.commons.lang3.RandomUtils;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * This class processes hits queued by the {@link HitDispatcher}.
 */
public abstract class HitExecutor {

    private static final String FROZEN_KARILS_CROSSBOW_FREEZE_COOLDOWN_KEY = "frozen_karils_crossbow_freeze_cooldown";
    private static final int FROZEN_KARILS_CROSSBOW_FREEZE_TICKS = 24;
    private static final long FROZEN_KARILS_CROSSBOW_FREEZE_COOLDOWN_MS = TimeUnit.SECONDS.toMillis(24);
    private static final Graphic FROZEN_KARILS_CROSSBOW_FREEZE_GRAPHIC = new Graphic(369, Graphic.GraphicHeight.LOW);

    public static HitExecutor getDelayedHit(Player c, Entity defender, Damage damage) {
        if (defender.isNPC()) {
            return new HitExecutorNpc(c, defender, damage);
        } else {
            return new HitExecutorPlayer(c, defender, damage);
        }
    }

    protected final Player attacker;
    protected final Entity defender;
    protected final Damage damage;

    public abstract void onHit();

    public HitExecutor(Player attacker, Entity defender, Damage damage) {
        this.attacker = attacker;
        this.defender = defender;
        this.damage = damage;
    }

    public static void restoreBlessingOfPrayer(Player defender, int damageTaken) {
        if (defender == null || damageTaken <= 0) {
            return;
        }

        if (!defender.getPerkSytem().hasAttunedPerk(Perks.BLESSING_OF_PRAYER.itemID)) {
            return;
        }

        int prayerRestore = damageTaken / 5;
        if (prayerRestore <= 0) {
            return;
        }

        defender.restore(Skill.PRAYER, prayerRestore);
    }

    private void recordPlayerDamageTaken() {
        if (defender.isPlayer()) {
            defender.addDamageTaken(attacker, defender.asPlayer().lastDamageTaken);
        }
    }

    private int applyCombatDamage() {
        return applyCombatDamage(true);
    }

    private int applyCombatDamage(boolean applyPostDamageEffects) {
        defender.lastDamageTaken = 0;
        if (defender instanceof NPC npc) {
            npc.appendCombatDamage(attacker, damage);
        } else {
            defender.appendDamage(attacker, damage.getAmount(), damage.getHitmark());
        }
        recordPlayerDamageTaken();
        if (applyPostDamageEffects) {
            applyPostDamagePerks(defender.lastDamageTaken);
        }
        return defender.lastDamageTaken;
    }

    private void applyQueuedFreeze() {
        if (!damage.freezesTarget() || !defender.isFreezable()) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now < defender.getAttributes().getLong(FROZEN_KARILS_CROSSBOW_FREEZE_COOLDOWN_KEY, 0L)) {
            return;
        }

        int freezeTicks = FROZEN_KARILS_CROSSBOW_FREEZE_TICKS;
        boolean notifyPlayer = defender.isPlayer() && defender.freezeTimer <= 0;
        defender.freezeTimer = freezeTicks;
        defender.resetWalkingQueue();
        defender.frozenBy = EntityReference.getReference(attacker);
        defender.getAttributes().setLong(FROZEN_KARILS_CROSSBOW_FREEZE_COOLDOWN_KEY,
                now + FROZEN_KARILS_CROSSBOW_FREEZE_COOLDOWN_MS);
       defender.startGraphic(FROZEN_KARILS_CROSSBOW_FREEZE_GRAPHIC);


        if (defender.isPlayer()) {
            Player defenderPlayer = defender.asPlayer();
            if (notifyPlayer) {
                defenderPlayer.sendMessage("You have been frozen.");
            }
            defenderPlayer.getPA().sendGameTimer(ClientGameTimer.FREEZE, TimeUnit.MILLISECONDS, 600 * freezeTicks);
        }
    }

    private void applyPostDamagePerks(int damageTaken) {
        if (damageTaken <= 0) {
            return;
        }

        if (defender.isPlayer()) {
            restoreBlessingOfPrayer(defender.asPlayer(), damageTaken);
        }

        attacker.getPerkSytem().applyArmorLeech(defender, damageTaken);
    }

    private void scheduleDuplicatedHit(int duplicatedDamage) {
        if (!attacker.getPerkSytem().shouldDuplicateHit(duplicatedDamage)) {
            return;
        }

        CycleEventHandler.getSingleton().addEvent(attacker, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                container.stop();

                if (defender.isDead || defender.getHealth().getCurrentHealth() <= 0) {
                    return;
                }

                defender.lastDamageTaken = 0;
                if (defender.isNPC()) {
                    attacker.getAttributes().setBoolean(PerkSystem.SKIP_NPC_DAMAGE_PERKS_ATTRIBUTE, true);
                }

                try {
                    defender.appendDamage(attacker, duplicatedDamage, Hitmark.HIT);
                } finally {
                    if (defender.isNPC()) {
                        attacker.getAttributes().removeBoolean(PerkSystem.SKIP_NPC_DAMAGE_PERKS_ATTRIBUTE);
                    }
                }

                recordPlayerDamageTaken();
                applyPostDamagePerks(defender.lastDamageTaken);
                if (defender.isNPC()) {
                    BossHealthHud.handleBossHud(attacker, defender.asNPC());
                }
            }
        }, 2);
    }

    private void tryActivateSoulStealerPetHeal() {
        if (!damage.isSuccess() || damage.getAmount() <= 0 || !PetHandler.hasSoulStealerPet(attacker)) {
            return;
        }

        if (!Misc.isLucky(20)) {
            return;
        }

        attacker.getHealth().increase(30);
        attacker.getPA().refreshSkill(3);
        attacker.sendMessage("Pet doing ability! Woo!");
    }

    private void tryActivateBerserkerPetAttackSpeedBoost() {
        if (!damage.isSuccess() || !PetHandler.hasBerserkerPet(attacker)) {
            return;
        }

        if (AttackEntity.hasBerserkerPetAttackSpeedBoost(attacker)) {
            return;
        }

        if (!Misc.isLucky(15)) {
            return;
        }

        AttackEntity.activateBerserkerPetAttackSpeedBoost(attacker);
        attacker.sendMessage("Pet doing ability! Woo!");
    }
//your block logic is happening before appendDamage, which means it can still fire on the “killing hit” and overwrite the death anim.



    public void hit() {
        if (defender.isDead || defender.getHealth().getCurrentHealth() <= 0) {
            return;
        }

        if (defender.isAutoRetaliate()) {
            defender.attackEntity(attacker);
        }

        onHit();

        if (damage.getSpecial() != null) {
            damage.getSpecial().hit(attacker, defender, damage);
        }

        attacker.lastAttackedEntity = EntityReference.getReference(defender);

        if (defender instanceof Player) {
            Player d = (Player) defender;
            d.lastDefend = EntityReference.getReference(attacker);
            d.lastDefendTime = System.currentTimeMillis();
        }
        if (damage.isSuccess()) {
            if (!defender.getHealth().isNotSusceptibleTo(HealthStatus.POISON)) {
                damage.getEquipment().ifPresent(equipment -> {
                    Optional<PoisonedWeapon.PoisonLevel> poison = Optional.empty();
                    for (int equipmentItem : equipment) {
                        if (equipmentItem == attacker.playerEquipment[Player.playerWeapon] || equipmentItem == attacker.playerEquipment[Player.playerArrows]) {
                            poison = PoisonedWeapon.getPoisonLevel(equipmentItem);
                            if (poison.isPresent()) {
                                break;
                            }
                        }
                    }
                    poison.ifPresent(pl -> {
                        if (RandomUtils.nextInt(0, pl.getPoisonProbability()) == 1) {
                            defender.getHealth().proposeStatus(HealthStatus.POISON, pl.getPoisonDamage(), Optional.of(attacker));
                        }
                    });
                });
            }
        }

        if (damage.getCombatType() != null) {

            boolean appliedDamage = false;
            switch (damage.getCombatType()) {
                case MELEE:
                    scheduleDuplicatedHit(applyCombatDamage());
                    tryActivateBerserkerPetAttackSpeedBoost();
                    appliedDamage = true;
                    break;
//what happens when it DOES hit
                case RANGE:
                    if (attacker.dbowSpec) {
                        attacker.dbowSpec = false;
                        appliedDamage = true;
                    }

                    attacker.rangeEndGFX = RangeData.getRangeEndGFX(attacker, damage.getRangedWeaponType().noArrows());
                    attacker.ignoreDefence = false;
                    attacker.multiAttacking = false;

                    if (attacker.rangeEndGFX > 0) {
                        defender.startGraphic(new Graphic(attacker.rangeEndGFX, attacker.rangeEndGFXHeight ? Graphic.GraphicHeight.LOW : Graphic.GraphicHeight.MIDDLE));
                    }
                    scheduleDuplicatedHit(applyCombatDamage());
                    applyQueuedFreeze();
                    tryActivateBerserkerPetAttackSpeedBoost();

                    if (attacker.playerEquipment[Player.playerWeapon] == 28922) {
                        if (defender.isPlayer()) {
                            RangeData.fireProjectilePlayer(defender.asPlayer(), attacker, 50, 70, 2729, 30, 12, 55, 10);
                        } else if (defender.isNPC()) {
                            RangeData.fireProjectileNPCtoPLAYER(defender.asNPC(), attacker, 50, 70, 2729, 30, 12, 55, 10);
                        }
                    } else if (attacker.playerEquipment[Player.playerWeapon] == 28919) {
                        if (defender.isPlayer()) {
                            RangeData.fireProjectilePlayer(defender.asPlayer(), attacker, 50, 70, 2728, 30, 12, 55, 10);
                        } else if (defender.isNPC()) {
                            RangeData.fireProjectileNPCtoPLAYER(defender.asNPC(), attacker, 50, 70, 2728, 30, 12, 55, 10);
                        }
                    }
                    break;

                case MAGE:
                    if (attacker.spellSwap) {
                        attacker.spellSwap = false;
                        attacker.setSidebarInterface(6, 16640);
                        attacker.playerMagicBook = 2;
                        attacker.gfx0(-1);
                    }

                    if (defender instanceof LeviathanNPC leviathan && CombatSpellData.shadowSpells(attacker)) {
                        leviathan.applyShadowStun(attacker);
                    }

                    if (damage.isTwinflameSecondary()) {
                        if (damage.isSuccess()) {
                            appliedDamage = true;
                            int spellIndex = damage.getSpellIndex() >= 0 ? damage.getSpellIndex() : attacker.oldSpellId;
                            SoundData soundData = SoundData.forId(spellIndex);
                            if (soundData != null) {
                                attacker.getPA().sendSound(soundData.forIdhit(), SoundType.SOUND);
                            }
                            applyCombatDamage(false);
                            if (spellIndex > -1 && spellIndex < CombatSpellData.MAGIC_SPELLS.length) {
                                defender.startGraphic(new Graphic(CombatSpellData.MAGIC_SPELLS[spellIndex][5],
                                        Graphic.GraphicHeight.MIDDLE));
                            }
                        }
                        break;
                    }

                    if (damage.isSuccess()) {
                        appliedDamage = true;
                        SoundData soundData = SoundData.forId(attacker.oldSpellId);
                        if (soundData != null) {
                            attacker.getPA().sendSound(soundData.forIdhit(), SoundType.SOUND);
                        }
                        scheduleDuplicatedHit(applyCombatDamage());
                        if (attacker.oldSpellId > -1) {
                            defender.startGraphic(new Graphic(CombatSpellData.MAGIC_SPELLS[attacker.oldSpellId][5],
                                    CombatSpellData.getEndGfxHeight(attacker) == 100 ? Graphic.GraphicHeight.MIDDLE : Graphic.GraphicHeight.LOW));
                            switch (CombatSpellData.MAGIC_SPELLS[attacker.oldSpellId][0]) {
                                case 12939://smoke spells
                                case 12963:
                                    if (attacker.getItems().isWearingItem(27624)) {
                                        defender.getHealth().proposeStatus(HealthStatus.POISON, 11, Optional.of(attacker));
                                    } else {
                                        defender.getHealth().proposeStatus(HealthStatus.POISON, 10, Optional.of(attacker));
                                    }
                                    break;
                                case 12951:
                                case 12975:
                                    if (attacker.getItems().isWearingItem(27624)) {
                                        defender.getHealth().proposeStatus(HealthStatus.POISON, 22, Optional.of(attacker));
                                    } else {
                                        defender.getHealth().proposeStatus(HealthStatus.POISON, 20, Optional.of(attacker));
                                    }
                                    break;
                                case 12901:
                                case 12919: // blood spells
                                case 12911:
                                case 12929:
                                    if (attacker.getItems().isWearingItem(27624)) {
                                        int heal = Misc.random((int) (damage.getAmount() / 2.75));
                                        attacker.getHealth().increase(heal);
                                        attacker.getPA().refreshSkill(3);
                                    } else {
                                        int heal = Misc.random(damage.getAmount() / 3);
                                        attacker.getHealth().increase(heal);
                                        attacker.getPA().refreshSkill(3);
                                    }
                                    break;
                            }
//add stuff like sanguinesti spell "life leech" effect here!
                            if (attacker.getSpellId() == SanguinestiStaff.COMBAT_SPELL_INDEX && Misc.isLucky(17)) {
                                attacker.getHealth().increase(damage.getAmount() / 2);
                                attacker.startGraphic(new Graphic(1542));
                            }



                            if (attacker.getSpellId() == 101) {            //Demon X Staff
                                if (Misc.random(0, 5) == 1 && !defender.isPlayer() && !defender.isDead) {
                                    attacker.getHealth().increase(damage.getAmount() / 3);
                                }
                                if (Misc.isLucky(24) && !defender.isPlayer() && !defender.isDead) {
                                    defender.appendDamage(attacker, Misc.random(35,75), Hitmark.HIT);
                                    defender.startGraphic(new Graphic(2200));
                                }
                            }
                        }

                        DamageEffect tridentOfTheSwampEffect = new TridentOfTheSwampEffect();
                        if (tridentOfTheSwampEffect.isExecutable(attacker)) {
                            tridentOfTheSwampEffect.execute(attacker, defender, new Damage(6));
                        }
                    } else if (attacker.oldSpellId != CrystalStaff.COMBAT_SPELL_INDEX) {
                        attacker.getPA().addSkillXPMultiplied(CombatSpellData.MAGIC_SPELLS[attacker.oldSpellId][7], Skill.MAGIC.getId(), true);
                        defender.startGraphic(new Graphic(85, Graphic.GraphicHeight.MIDDLE));//splash!
                    } else {
                        defender.startGraphic(new Graphic(85, Graphic.GraphicHeight.MIDDLE));
                    }
                    break;

                default:
                    break;
            }
            if (!damage.isTwinflameSecondary()) {
                tryActivateSoulStealerPetHeal();
            }

            if (appliedDamage) {
                if (!defender.isDead && defender.getHealth().getCurrentHealth() > 0) {
                    boolean skipBlock = false;
                    if (defender.isNPC()) {
                        NPC n = defender.asNPC();
                        if (n.applyDead || n.needRespawn) {
                            skipBlock = true;
                        }
                        // Don't play block animation during KQ death
                        if (n instanceof KalphiteQueenNPC kq && kq.isPhaseOneTransitioning()) {
                            skipBlock = true;
                        }
                    }
                    if (!skipBlock && defender.hasBlockAnimation()) {
                        defender.startAnimation(defender.getBlockAnimation());
                    }
                }
            }
            /**
             * Damage applied and maybe changed
             */
            if(defender.isNPC())
                BossHealthHud.handleBossHud(attacker, defender.asNPC());
        }
      ////  System.out.println("here ? ");
        attacker.multiAttacking = false;
        defender.setUpdateRequired(true);
        attacker.usingMagic = false;
        attacker.oldSpellId = 0;
        if (attacker.bowSpecShot <= 0) {
            attacker.oldNpcIndex = 0;
            attacker.weaponUsedOnAttack = 0;
            attacker.bowSpecShot = 0;
        }
        if (attacker.bowSpecShot >= 2) {
            attacker.bowSpecShot = 0;
        }
        if (attacker.bowSpecShot == 1) {
            attacker.hitDelay = 2;
            attacker.bowSpecShot = 0;
        }
    }

}
