package io.xeros.content.combat.death;

import com.google.common.collect.Lists;
import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.WeaponGames.WGManager;
import io.xeros.content.bosses.araxxor.AraxxorInstance;
import io.xeros.content.bosses.nightmare.NightmareConstants;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.combat.melee.MeleeData;
import io.xeros.content.combat.pvp.PkpRewards;
import io.xeros.content.bosses.vetion.VetionLair;
import io.xeros.content.deathstorage.DeathInterface;
import io.xeros.content.instances.InstancedArea;
import io.xeros.content.itemskeptondeath.ItemsLostOnDeath;
import io.xeros.content.itemskeptondeath.ItemsLostOnDeathList;
import io.xeros.content.items.BarrowsEquipment;
import io.xeros.content.minigames.bounty_hunter.BountyHunter;
import io.xeros.content.minigames.fracturedarchive.FracturedArchiveInstance;
import io.xeros.content.minigames.pest_control.PestControl;
import io.xeros.content.minigames.pk_arena.Highpkarena;

import io.xeros.content.tournaments.TourneyManager;
import io.xeros.model.Items;
import io.xeros.model.SoundType;
import io.xeros.model.collisionmap.doors.Location;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.Entity;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.*;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.model.entity.thrall.ThrallSystem;
import io.xeros.model.items.GameItem;
import io.xeros.model.multiplayersession.MultiplayerSession;
import io.xeros.model.multiplayersession.MultiplayerSessionFinalizeType;
import io.xeros.model.multiplayersession.MultiplayerSessionStage;
import io.xeros.model.multiplayersession.MultiplayerSessionType;
import io.xeros.model.multiplayersession.duel.DuelSession;
import io.xeros.util.Misc;
import io.xeros.util.logging.player.DeathLog;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
//https://oldschool.runescape.wiki/w/Items_Kept_on_Death
public class PlayerDeath {

    private static final int ARAXXOR_LOSSLESS_DEATH_LIMIT = 10;
    private static final Position ARAXXOR_SAFE_RESPAWN = new Position(3658, 9816, 0);
    private static final int NEX_LOSSLESS_DEATH_LIMIT = 10;
    private static final Position NEX_SAFE_RESPAWN = new Position(2904, 5203, 0);

    private static void beforeDeath(Player c) {
        TourneyManager.setFog(c, false, 0);
        c.sendMessage(":prayerfalse:");
        c.getItems().setEquipmentUpdateTypes();
        c.getPA().requestUpdates();
        c.respawnTimer = 15;
        c.isDead = false;
        c.graceSum = 0;
        c.freezeTimer = 1;
        c.recoilHits = 0;
        c.totalHunllefDamage = 0;
        c.tradeResetNeeded = true;
        c.setSpellId(-1);
        c.attacking.reset();
        c.getPA().resetAutocast();
        c.getPotions().resetInfPrayer();
        c.usingMagic = false;
    }

    private static void afterDeath(Player c) {
        c.playerStandIndex = 808;
        c.playerWalkIndex = 819;
        c.playerRunIndex = 824;
        PlayerSave.saveGame(c);
        c.getPA().requestUpdates();
        c.getPA().removeAllWindows();
        c.getPA().closeAllWindows();
        c.getPA().resetFollowers();
        c.getPotions().resetInfPrayer();
        c.getItems().addSpecialBar(c.playerEquipment[Player.playerWeapon]);
        c.specAmount = 10;
        c.attackTimer = 10;
        c.respawnTimer = 15;
        c.lastVeng = 0;
        c.recoilHits = 0;
        c.graceSum = 0;
        c.freezeTimer = 1;
        c.vengOn = false;
        c.isDead = false;
        c.tradeResetNeeded = true;
    }

    public static void applyDead(Player c) {
        beforeDeath(c);
        c.getPA().sendSound(513, SoundType.SOUND);
        MultiplayerSession session = Server.getMultiplayerSessionListener().getMultiplayerSession(c, MultiplayerSessionType.TRADE);
        if (session != null && Server.getMultiplayerSessionListener().inSession(c, MultiplayerSessionType.TRADE)) {
            c.sendMessage("You have declined the trade.");
            session.getOther(c).sendMessage(c.getDisplayName() + " has declined the trade.");
            session.finish(MultiplayerSessionFinalizeType.WITHDRAW_ITEMS);
            return;
        }

        DuelSession duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c, MultiplayerSessionType.DUEL);
        if (Objects.nonNull(duelSession) && duelSession.getStage().getStage() < MultiplayerSessionStage.FURTHER_INTERATION) {
            duelSession = null;
        }

        if (c.getSlayer().superiorSpawned) {
            c.getSlayer().superiorSpawned = false;
        }
        if (c.getRights().isOrInherits(Right.EVENT_MAN)) {
            if (Boundary.isIn(c, Boundary.DUEL_ARENA) || Boundary.isIn(c, Boundary.FIGHT_CAVE)
                    || c.getPosition().inClanWarsSafe() || Boundary.isIn(c, Boundary.INFERNO)
                    || c.getInstance() != null
                    || Boundary.isIn(c, NightmareConstants.BOUNDARY)
                    || Boundary.isIn(c, Boundary.OUTLAST_AREA)
                    || Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST_AREA)
                    || Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST_LOBBY)
                    || Boundary.isIn(c, Boundary.FOREST_OUTLAST)
                    || Boundary.isIn(c, Boundary.SNOW_OUTLAST)
                    || Boundary.isIn(c, Boundary.ROCK_OUTLAST)
                    || Boundary.isIn(c, Boundary.BOUNTY_HUNTER_OUTLAST)
                    || Boundary.isIn(c, Boundary.FALLY_OUTLAST)
                    || Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST)
                    || Boundary.isIn(c, Boundary.HESPORI)
                    || Boundary.isIn(c, Boundary.HESPORI_ENTRANCE)
                    || Boundary.isIn(c, Boundary.HESPORI_EXIT)
                    || Boundary.isIn(c, Boundary.SWAMP_OUTLAST)
                    || Boundary.isIn(c, Boundary.PEST_CONTROL_AREA)
                    || Boundary.isIn(c, Boundary.WG_Boundary)


                    || Boundary.isIn(c, Boundary.XERIC)
                    || Boundary.isIn(c, Boundary.VOTE_BOSS)
                    || Boundary.isIn(c, Boundary.NEX)
                    ||Boundary.isIn(c, Boundary.DONATOR_ZONE_BLOODY)
                    ||Boundary.isIn(c, Boundary.DONATOR_ZONE_BOSS)) { // TODO: Other areas.

                return;
            }
            PlayerHandler.executeGlobalMessage("@red@News: @blu@" + c.getDisplayNameFormatted()
                    + " @pur@has just died, with a skill total of " + c.totalLevel
                    + "!");
        }
        if (c.getMode().isHardcoreIronman()) {
            if (Boundary.isIn(c, Boundary.DUEL_ARENA) || Boundary.isIn(c, Boundary.FIGHT_CAVE)
                    || c.getPosition().inClanWarsSafe() || Boundary.isIn(c, Boundary.INFERNO)
                    || (c.getInstance() != null && !(c.getInstance() instanceof FracturedArchiveInstance))
                    || Boundary.isIn(c, NightmareConstants.BOUNDARY)
                    || Boundary.isIn(c, Boundary.OUTLAST_AREA)
                    || Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST_AREA)
                    || Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST_LOBBY)
                    || Boundary.isIn(c, Boundary.FOREST_OUTLAST)
                    || Boundary.isIn(c, Boundary.SNOW_OUTLAST)
                    || Boundary.isIn(c, Boundary.ROCK_OUTLAST)
                    || Boundary.isIn(c, Boundary.BOUNTY_HUNTER_OUTLAST)
                    || Boundary.isIn(c, Boundary.FALLY_OUTLAST)
                    || Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST)
                    || Boundary.isIn(c, Boundary.SWAMP_OUTLAST)
                    || Boundary.isIn(c, Boundary.PEST_CONTROL_AREA)
                    || Boundary.isIn(c, Boundary.HESPORI)
                    || Boundary.isIn(c, Boundary.HESPORI_ENTRANCE)
                    || Boundary.isIn(c, Boundary.HESPORI_EXIT)
                    || Boundary.isIn(c, Boundary.WG_Boundary)

                    || Boundary.isIn(c, Boundary.XERIC)
                    || Boundary.isIn(c, Boundary.OUTLAST)
                    || Boundary.isIn(c, Boundary.VOTE_BOSS)
                    || Boundary.isIn(c, Boundary.NEX)
                    ||Boundary.isIn(c, Boundary.DONATOR_ZONE_BLOODY)
                    ||Boundary.isIn(c, Boundary.DONATOR_ZONE_BOSS)) { // TODO: Other areas.
                return;
            }

            if (!Configuration.DISABLE_HC_LOSS_ON_DEATH) {//this is always false

                if (c.totalLevel > 500) {
                    PlayerHandler.executeGlobalMessage("@red@News: @blu@" + c.getDisplayNameFormatted()
                            + " @pur@has just died in hardcore ironman mode, with a skill total of " + c.totalLevel
                            + "!");
                }

                if (c.getMode().getType() == ModeType.HC_IRON_MAN) {
                    c.getRights().remove(Right.HC_IRONMAN);
                    c.setMode(Mode.forType(ModeType.IRON_MAN));
                    c.getRights().setPrimary(Right.IRONMAN);
                    c.sendMessage("You are now a normal Ironman.");
                } else if (c.getMode().getType() == ModeType.ROGUE_HARDCORE_IRONMAN) {
                    c.getRights().remove(Right.ROGUE_HARDCORE_IRONMAN);
                    c.setMode(Mode.forType(ModeType.ROGUE_IRONMAN));
                    c.getRights().setPrimary(Right.ROGUE_IRONMAN);
                    c.sendMessage("You are now a rogue Ironman.");
                } else if (c.getMode().getType() == ModeType.HARDCORE_WILDYMAN) {
                    c.getRights().remove(Right.HARDCORE_WILDYMAN);
                    c.setMode(Mode.forType(ModeType.WILDYMAN));
                    c.getRights().setPrimary(Right.WILDYMAN);
                    c.sendMessage("You are now a wildyman.");
                } else {
                    throw new IllegalStateException("Not a hardcore: " + c.getMode());
                }

                PlayerSave.saveGame(c);
            }
        }

        // PvP Death
        if (Objects.isNull(duelSession)) {
            Entity killer = c.calculateKiller();
            if (killer != null) {
                if (c.wildLevel > 0 && c.underAttackByPlayer > 0) {
                    killer = PlayerHandler.players[c.underAttackByPlayer];
                    c.setKiller(killer);
                    c.killerId = killer.getIndex();
                    c.sendMessage("Oh dear you are dead!");
                    killer.asPlayer().sendMessage("you killed "+ c.getDisplayName());
                } else {
                    c.setKiller(killer);
                    if (killer instanceof Player) {
                        c.killerId = killer.getIndex();
                    }
                    c.sendMessage("Oh dear you are dead!");
                }
            }
        }

        /*
         * Reset bounty hunter statistics
         */
        if (BountyHunter.isActive()) {
            c.getBH().setCurrentHunterKills(0);
            c.getBH().setCurrentRogueKills(0);
            c.getBH().updateStatisticsUI();
            c.getBH().updateTargetUI();
        }

        c.startAnimation(2304);
        c.faceUpdate(0);
        c.stopMovement();

        /*
         * Death within the duel arena
         */
        if (duelSession != null && duelSession.getStage().getStage() == MultiplayerSessionStage.FURTHER_INTERATION) {
            if (duelSession.getWinner().isEmpty()) {
                Player opponent = duelSession.getOther(c);
                if (opponent.getHealth().getCurrentHealth() != 0) {
                    c.sendMessage("You have lost the duel!");
                    c.setDuelLossCounter(c.getDuelLossCounter() + 1);
                    c.sendMessage("You have now lost a total of @blu@" + c.getDuelLossCounter() + " @bla@ duels.");

                    opponent.logoutDelay = System.currentTimeMillis();
                    if (!duelSession.getWinner().isPresent()) {
                        duelSession.setWinner(opponent);
                    }
                    PlayerSave.saveGame(opponent);
                }
            } else {
                c.sendMessage("Congratulations, you have won the duel.");
            }
            c.logoutDelay = System.currentTimeMillis();
        }

        if ((c.prayerActive[CombatPrayer.RETRIBUTION] || c.prayerActive[CombatPrayer.WRATH]) && !Boundary.isIn(c, Boundary.OUTLAST_AREA)) {
            c.gfx0(437);

            List<Entity> possibleTargets = Lists.newArrayList();

            if (c.getPosition().inMulti()) {
                Arrays.stream(PlayerHandler.players).filter(Objects::nonNull).forEach(p -> {
                    if (p != c && p.getPosition().withinDistance(c.getPosition(), 1))
                        possibleTargets.add(p);
                });
                Arrays.stream(NPCHandler.npcs).filter(Objects::nonNull).forEach(n -> {
                    //Size check for npcs like corp ect
                    if (n.getPosition().withinDistance(c.getPosition(), n.getSize()))
                        possibleTargets.add(n);
                });
            }

            Entity killer = c.getKiller();

            if (killer != null) {
                if (!possibleTargets.contains(killer))
                    possibleTargets.add(killer);
            }

            possibleTargets.forEach(e -> {
                if (possibleTargets.isEmpty())
                    return;
                e.appendDamage(Misc.random(1, Misc.random(1, (c.playerLevel[5] / 4))), Hitmark.HIT);
            });
        }

        afterDeath(c);
    }

    /**
     * Handles what happens after a player death
     */
    public static void giveLife(Player c) {
        // Set the visual masks of a player

        c.isDead = false;
        c.totalHunllefDamage = 0;
        c.faceUpdate(-1);
        c.freezeTimer = 1;
        c.isAnimatedArmourSpawned = false;
        c.setTektonDamageCounter(0);
        if (c.getGlodDamageCounter() >= 80 || c.getIceQueenDamageCounter() >= 80) {
            c.setGlodDamageCounter(79);
            c.setIceQueenDamageCounter(79);
        }
        if (c.hasFollower) {
            if (c.petSummonId > 0) {
                PetHandler.Pets pet = PetHandler.forItem(c.petSummonId);
                if (pet != null) {
                    PetHandler.spawn(c, pet, true, false);
                }
            }
        }
        if (c.hasThrall) {
            if (c.ThrallSummonId > 0) {
                ThrallSystem thrall = ThrallSystem.forThrall(c.ThrallSummonId);
                if (thrall != null) {
                    ThrallSystem.spawnThrall(c, thrall);
                }
            }
        }

        c.getPA().stopSkilling();
        Arrays.fill(c.activeMageArena2BossId, 0);

        handleAreaBasedDeath(c);

        MeleeData.setWeaponAnimations(c);
        c.getItems().setEquipmentUpdateTypes();
        CombatPrayer.resetPrayers(c);
        for (int i = 0; i < 20; i++) {
            c.playerLevel[i] = c.getPA().getLevelForXP(c.playerXP[i]);
            c.getPA().refreshSkill(i);
        }
        c.startAnimation(65535);
        PlayerSave.saveGame(c);
        c.resetOnDeath();
    }

    /**
     *
     * add boundaries where if you die it wont revert ironman status!!!
     * @param c
     * @return
     */
    private static boolean checkArea(Player c) {
        if (Boundary.isIn(c, Boundary.DUEL_ARENA) || Boundary.isIn(c, Boundary.FIGHT_CAVE)
                || c.getPosition().inClanWarsSafe() || Boundary.isIn(c, Boundary.INFERNO)
                || c.getInstance() != null
                || Boundary.isIn(c, NightmareConstants.BOUNDARY)
                || Boundary.isIn(c, Boundary.OUTLAST_AREA)
                || Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST_AREA)
                || Boundary.isIn(c, Boundary.FOREST_OUTLAST)
                || Boundary.isIn(c, Boundary.SNOW_OUTLAST)
                || Boundary.isIn(c, Boundary.ROCK_OUTLAST)
                || Boundary.isIn(c, Boundary.BOUNTY_HUNTER_OUTLAST)
                || Boundary.isIn(c, Boundary.FALLY_OUTLAST)
                || Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST)
                || Boundary.isIn(c, Boundary.SWAMP_OUTLAST)
                || Boundary.isIn(c, Boundary.LUMBRIDGE_OUTLAST_LOBBY)
                || Boundary.isIn(c, Boundary.PEST_CONTROL_AREA)
                || Boundary.isIn(c, Boundary.WG_Boundary)



                || Boundary.isIn(c, Boundary.XERIC)
                || Boundary.isIn(c, Boundary.OUTLAST)
                || Boundary.isIn(c, Boundary.TOB_VERZIK)
                || Boundary.isIn(c, Boundary.VOTE_BOSS)
                || Boundary.isIn(c, Boundary.NEX)
                ||Boundary.isIn(c, Boundary.DONATOR_ZONE_BLOODY)
                ||Boundary.isIn(c, Boundary.DONATOR_ZONE_BOSS)) { // TODO: Other areas.
            return true;
        }
        return false;
    }
    public static void finishSpecialDeath(Player c) {
        onRespawn(c);
    }

    private static void handleNoItemLossDeath(Player player) {
        player.removeFromInstance();
        player.getPA().movePlayer(Configuration.RESPAWN_X, Configuration.RESPAWN_Y, Configuration.RESPAWN_Z);
        onRespawn(player);
        PlayerSave.saveGame(player);
        player.sendMessage("@blu@You kept all of your items on death.");
    }

    private static void handleDeathOfficeInstanceDeath(Player c) {
        if (!Configuration.LOSE_ITEMS_ON_DEATH) {
            handleNoItemLossDeath(c);
            return;
        }

        c.getFarming().getHesporiPatch().forfeitRetrieval();
        c.getDeathInterface().storeAllCarriedItems();

        c.getPA().movePlayer(Configuration.RESPAWN_X, Configuration.RESPAWN_Y, 0);
        onRespawn(c);
        PlayerSave.saveGame(c);

        c.sendMessage("@red@You have died in an instance.");
        if (c.getMode().isUltimateIronman()) {
            c.sendMessage("@blu@Your carried items were sent to Death's Office.");
            c.sendMessage("@blu@Ultimate ironman reclaim is free.");
        } else if (c.getDeathStorage().isEmpty()) {
            c.sendMessage("@blu@All of your carried items were sent to your bank.");
        } else {
            c.sendMessage("@blu@Items worth under 100,000 shop value were sent to your bank.");
            c.sendMessage("@blu@Items worth 100,000 shop value or more were sent to Death's Office.");

        }
    }

    private static boolean shouldUseAraxxorLosslessDeath(InstancedArea deathInstance, Player player) {
        return deathInstance instanceof AraxxorInstance
                && player.araxxorLosslessDeathsUsed < ARAXXOR_LOSSLESS_DEATH_LIMIT;
    }

    private static void handleAraxxorLosslessDeath(Player player) {
        player.araxxorLosslessDeathsUsed++;
        int remainingDeaths = ARAXXOR_LOSSLESS_DEATH_LIMIT - player.araxxorLosslessDeathsUsed;

        player.getPA().movePlayer(ARAXXOR_SAFE_RESPAWN.getX(), ARAXXOR_SAFE_RESPAWN.getY(), ARAXXOR_SAFE_RESPAWN.getHeight());
        onRespawn(player);
        PlayerSave.saveGame(player);

        player.sendMessage("you have " + remainingDeaths + " lossless item deaths remaining at Araxxor");
    }

    private static boolean shouldUseNexLosslessDeath(Player player) {
        return Boundary.isIn(player, Boundary.NEX)
                && player.nexLosslessDeathsUsed < NEX_LOSSLESS_DEATH_LIMIT;
    }

    private static void handleNexLosslessDeath(Player player) {
        player.nexLosslessDeathsUsed++;
        int remainingDeaths = NEX_LOSSLESS_DEATH_LIMIT - player.nexLosslessDeathsUsed;

        player.getPA().movePlayer(NEX_SAFE_RESPAWN.getX(), NEX_SAFE_RESPAWN.getY(), NEX_SAFE_RESPAWN.getHeight());
        onRespawn(player);
        PlayerSave.saveGame(player);

        player.sendMessage("You have " + remainingDeaths + " free item deaths remaining at Nex.");
    }

    private static void handleNexReclaimDeath(Player player) {
        if (!Configuration.LOSE_ITEMS_ON_DEATH) {
            handleNoItemLossDeath(player);
            return;
        }

        player.getNexLostItems().storeAllCarriedItems();
        player.getPA().movePlayer(NEX_SAFE_RESPAWN.getX(), NEX_SAFE_RESPAWN.getY(), NEX_SAFE_RESPAWN.getHeight());
        onRespawn(player);
        PlayerSave.saveGame(player);

        player.sendMessage("Your lost Nex items are now waiting in the reclaim chest.");
    }

    private static boolean shouldUseDeathOfficeOutsideWilderness(Player c, Player playerKiller) {
        return playerKiller == null && !c.getPosition().inWild();
    }

    private static void sendDeathOfficeMessages(Player c, List<GameItem> lostItems, List<GameItem> untradeables) {
        boolean ultimateIronman = c.getMode().isUltimateIronman();
        boolean bankedItems = !ultimateIronman && lostItems.stream().anyMatch(item -> item.getDef().getShopValue() < DeathInterface.BANK_ON_DEATH_THRESHOLD);
        boolean storedItems = ultimateIronman
                ? !lostItems.isEmpty()
                : lostItems.stream().anyMatch(item -> item.getDef().getShopValue() >= DeathInterface.BANK_ON_DEATH_THRESHOLD);

        if (!bankedItems && !storedItems && untradeables.isEmpty()) {
            return;
        }



        if (bankedItems) {
            c.sendMessage("@blu@Items worth under " + Misc.formatNumber(DeathInterface.BANK_ON_DEATH_THRESHOLD) + " shop value were sent to your bank.");
        }

        if (storedItems && ultimateIronman) {
            c.sendMessage("@blu@Your lost items were sent to Death's Office.");
            c.sendMessage("@blu@Ultimate ironman reclaim is free.");
        } else if (storedItems) {
            c.sendMessage("@blu@Items worth " + Misc.formatNumber(DeathInterface.BANK_ON_DEATH_THRESHOLD) + " shop value or more were sent to Death's Office.");

        }

        if (!untradeables.isEmpty()) {
            c.sendMessage("@blu@Lost untradeable items were sent to Perdu where applicable.");
        }
    }

    private static void handleAreaBasedDeath(Player c) {
        InstancedArea deathInstance = c.getInstance();

        // Custom instance deaths (RFD keeps items; Zulrah/Nightmare reclaim chests, etc.)
        if (deathInstance != null && deathInstance.handleDeath(c)) {
            return;
        }

        boolean useAraxxorLosslessDeath = shouldUseAraxxorLosslessDeath(deathInstance, c);
        boolean diedInInstance = deathInstance != null;

        c.removeFromInstance();

        CycleEventHandler.getSingleton().stopEvents(c, CycleEventHandler.Event.AFKZone);

        Server.getLogging().write(new DeathLog(c));

        if (!Configuration.DISABLE_HC_LOSS_ON_DEATH) {
            if (c.getMode().isHardcoreIronman() && !diedInInstance && !checkArea(c)) {

                if (c.totalLevel > 500) {
                    PlayerHandler.executeGlobalMessage("@red@News: @blu@" + c.getDisplayNameFormatted()
                            + " @pur@has just died in hardcore ironman mode, with a skill total of " + c.totalLevel
                            + "!");
                }

                if (c.getMode().getType() == ModeType.HC_IRON_MAN) {
                    c.getRights().remove(Right.HC_IRONMAN);
                    c.setMode(Mode.forType(ModeType.IRON_MAN));
                    c.getRights().setPrimary(Right.IRONMAN);
                    c.sendMessage("You are now a normal Ironman.");
                } else if (c.getMode().getType() == ModeType.ROGUE_HARDCORE_IRONMAN) {
                    c.getRights().remove(Right.ROGUE_HARDCORE_IRONMAN);
                    c.setMode(Mode.forType(ModeType.ROGUE_IRONMAN));
                    c.getRights().setPrimary(Right.ROGUE_IRONMAN);
                    c.sendMessage("You are now a rogue Ironman.");
                } else if (c.getMode().getType() == ModeType.HARDCORE_WILDYMAN) {
                    c.getRights().remove(Right.HARDCORE_WILDYMAN);
                    c.setMode(Mode.forType(ModeType.WILDYMAN));
                    c.getRights().setPrimary(Right.WILDYMAN);
                    c.sendMessage("You are now a wildyman.");
                } else {
                    throw new IllegalStateException("Not a hardcore: " + c.getMode());
                }

                PlayerSave.saveGame(c);
            }
        }

        if (TourneyManager.getSingleton().isInArena(c)) {
            Entity tourneyKiller = c.calculateTourneyKiller();

            c.outlastDeaths++;

            TourneyManager.getSingleton().handleDeath(c.getLoginName(), false);
            TourneyManager.getSingleton().handleKill(tourneyKiller);

            onRespawn(c);
            return;
        } else if (TourneyManager.getSingleton().isInLobbyBounds(c)) {
            TourneyManager.getSingleton().leaveLobby(c, false);

            onRespawn(c);
            return;
        }

        if (WGManager.getSingleton().isInArena(c)) {
            Entity wgKiller = c.calculateWGKiller();

            c.WGDeaths++;
            WGManager.getSingleton().handleDeath(c.getLoginName(), false);
            WGManager.getSingleton().handleKill(wgKiller.asPlayer(), c);

            onRespawn(c);
            return;
        } else if (WGManager.getSingleton().isInLobbyBounds(c)) {
            WGManager.getSingleton().leaveLobby(c, false);

            onRespawn(c);
            return;
        }

        if (!Configuration.LOSE_ITEMS_ON_DEATH && (diedInInstance || Boundary.isIn(c, Boundary.NEX))) {
            handleNoItemLossDeath(c);
            return;
        }

        if (useAraxxorLosslessDeath) {
            handleAraxxorLosslessDeath(c);
            return;
        }
        if (Boundary.isIn(c, Boundary.NEX)) {
            if (shouldUseNexLosslessDeath(c)) {
                handleNexLosslessDeath(c);
            } else {
                handleNexReclaimDeath(c);
            }
            return;
        }
        if (diedInInstance) {
            handleDeathOfficeInstanceDeath(c);
            return;
        }

        if (Boundary.isIn(c, Boundary.PEST_CONTROL_AREA)) {
            c.getPA().movePlayer(2657, 2639, 0);
        } else if (Boundary.isIn(c, Boundary.HUNLLEF_BOSS_ROOM)) {
            c.getPA().movePlayer(3031, 6124, 1);
            return;
        } else if (Boundary.isIn(c, Boundary.VORKATH)) {
            c.getPA().movePlayer(2273, 4039, 0);
            return;
        } else if (Boundary.isIn(c, Boundary.GROTESQUE_LAIR)) {
            c.getPA().movePlayer(3426, 3540, 2);
            return;
        } else if (Boundary.isIn(c, PestControl.GAME_BOUNDARY)) {
            c.getPA().movePlayer(2656 + Misc.random(2), 2614 - Misc.random(3), 0);


        } else if (Boundary.isIn(c, Boundary.KRAKEN_CAVE)) {
            c.getPA().movePlayer(2280, 10016, 0);
        }
        if (Boundary.isIn(c, Boundary.CERBERUS_BOSSROOMS)) {
            c.getPA().movePlayer(1309, 1250, 0);
        } else if (Boundary.isIn(c, Boundary.SKOTIZO_BOSSROOM)) {
            c.getPA().movePlayer(1665, 10045, 0);
        } else if (Boundary.isIn(c, Boundary.DUEL_ARENA)) {
            DuelSession duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c, MultiplayerSessionType.DUEL);
            if (Objects.nonNull(duelSession) && duelSession.getStage().getStage() == MultiplayerSessionStage.FURTHER_INTERATION) {
                duelSession.finish(MultiplayerSessionFinalizeType.GIVE_ITEMS);
            }

        } else if (Boundary.isIn(c, Boundary.FIGHT_CAVE)) {
            c.getFightCave().handleDeath();
//        } else if (Boundary.isIn(c, Boundary.TOKKUL_PIT1)) {
//            c.getTokkulPit1().handleDeath();
        } else if (Boundary.isIn(c, Boundary.INFERNO)) {
            //  c.getInferno().handleDeath();
//        } else if (Boundary.isIn(c, Boundary.XERIC)) {
//            c.getXeric().leaveGame(c, true);



        } else if (Highpkarena.getState(c) != null) {
            Highpkarena.handleDeath(c);

        } else if (c.getPosition().inClanWars() || c.getPosition().inClanWarsSafe()) {
            c.getPA().movePlayer(c.absX, 4759, 0);
//        } else if (Boundary.isIn(c, Boundary.SAFEPKSAFE)) {
//            c.getPA().movePlayer(Configuration.RESPAWN_X, Configuration.RESPAWN_Y, 0);
//            onRespawn(c);
        } else {
            if (!Configuration.LOSE_ITEMS_ON_DEATH) {
                handleNoItemLossDeath(c);
                return;
            }

            Entity killer = c.getKiller();
            Player playerKiller = killer != null && killer.isPlayer() ? killer.asPlayer() : null;
            // Check if this is a PvP death (killed by another player in wilderness or PvP area)
            boolean isPvpDeath = playerKiller != null && (c.getPosition().inWild() || c.wildLevel > 0);

            c.getFarming().getHesporiPatch().forfeitRetrieval();
            ItemsLostOnDeathList itemsLostOnDeathList = ItemsLostOnDeath.generateModified(c, isPvpDeath);
            List<GameItem> lostItems = itemsLostOnDeathList.getLost();
            List<GameItem> keptItems = itemsLostOnDeathList.getKept();

            // Handle untradeables
            List<GameItem> untradeables = lostItems.stream()
                    .filter(it -> !it.getDef().isTradable())
                    .collect(Collectors.toList());

            // Store death position BEFORE moving player
            Position deathPosition = c.getPosition();
            if (isPvpDeath) {
                int lostLairFee = VetionLair.losePaidFeeOnPvpDeath(c, deathPosition);
                if (lostLairFee > 0) {
                    lostItems.add(new GameItem(Items.COINS, lostLairFee));
                }
            }

            // Move player to respawn FIRST for ALL death types in this block
            c.getPA().movePlayer(Configuration.RESPAWN_X, Configuration.RESPAWN_Y, 0);
            c.getItems().deleteAllItems();
            c.graceSum();
            if (isPvpDeath) {
                // PvP death - items drop for killer
                int coins = untradeables.stream().mapToInt(it -> it.getDef().getShopValue()).sum();
                if (coins > 0) {
                    lostItems.add(new GameItem(Items.COINS, coins));
                }

                lostItems.removeAll(untradeables);
                untradeables.forEach(item -> c.getPerduLostPropertyShop().add(c, item));

                dropItemsForKiller(c, playerKiller, new GameItem(Items.BONES));
                PkpRewards.award(c, playerKiller);
                lostItems.forEach(item -> {
                    if (BarrowsEquipment.isBarrowsItem(item.getId())) {
                        item.setId(BarrowsEquipment.itemIdFor(BarrowsEquipment.baseItemId(item.getId()), 4));
                    }
                    dropItemsForKiller(c, playerKiller, item);
                });

            } else if (Configuration.GO_TO_DEATH_OFFICE_AFTER_GROUND_TIME) {
                // Normal death - items drop on ground for 15 minutes, then go to Death's Office
                int coins = untradeables.stream().mapToInt(it -> it.getDef().getShopValue()).sum();
                if (coins > 0) {
                    lostItems.add(new GameItem(Items.COINS, coins));
                }

                lostItems.removeAll(untradeables);
                untradeables.forEach(item -> c.getPerduLostPropertyShop().add(c, item));

                // Debug: Show what player died with
                if (c.debugMessage) {
                    System.out.println("=== DEATH DEBUG START ===");
                    System.out.println("Player: " + c.getDisplayName());
                    System.out.println("Death Position: " + deathPosition.toString());
                    System.out.println("--- Kept Items (3-4 most valuable) ---");
                    for (GameItem item : keptItems) {
                        System.out.println("  KEPT: " + item.getId() + " (" + ItemDef.forId(item.getId()).getName() + ") x" + item.getAmount()
                                + " - Shop Value: " + item.getDef().getShopValue());
                    }
                    System.out.println("--- Lost Items (dropped on ground) ---");
                    for (GameItem item : lostItems) {
                        System.out.println("  LOST: " + item.getId() + " (" + ItemDef.forId(item.getId()).getName() + ") x" + item.getAmount()
                                + " - Shop Value: " + item.getDef().getShopValue());
                    }
                    System.out.println("--- Untradeables (sent to Perdu) ---");
                    for (GameItem item : untradeables) {
                        System.out.println("  PERDU: " + item.getId() + " (" + ItemDef.forId(item.getId()).getName() + ") x" + item.getAmount()
                                + " - Shop Value: " + item.getDef().getShopValue());
                    }
                }

                // *** THIS IS THE CODE YOU'RE MISSING - DROP ITEMS ON GROUND ***
                for (GameItem item : lostItems) {
                    Server.itemHandler.createGroundItemForDeath(c, item.getId(),
                            deathPosition.getX(), deathPosition.getY(), deathPosition.getHeight(),
                            item.getAmount(), Misc.toCycles(15, TimeUnit.MINUTES));

                    if (c.debugMessage) {
                        System.out.println("  DROPPED ON GROUND: " + item.getId() + " (" + ItemDef.forId(item.getId()).getName() + ") x" + item.getAmount());
                    }
                }

                if (c.debugMessage) {
                    System.out.println("=== DEATH DEBUG END ===");
                }

            } else {
                // Items go directly to Death's Office
                int coins = untradeables.stream().mapToInt(it -> it.getDef().getShopValue()).sum();
                if (coins > 0) {
                    lostItems.add(new GameItem(Items.COINS, coins));
                }

                lostItems.removeAll(untradeables);
                untradeables.forEach(item -> c.getPerduLostPropertyShop().add(c, item));

                if (c.debugMessage) {
                    System.out.println("=== DIRECT TO DEATH'S OFFICE DEBUG ===");
                    System.out.println("Player: " + c.getDisplayName());
                    System.out.println("--- Lost Items (going to Death's Office) ---");
                    for (GameItem item : lostItems) {
                        System.out.println("  LOST: " + ItemDef.forId(item.getId()).getName() + " x" + item.getAmount()
                                + " - Value: " + item.getDef().getShopValue());
                    }
                }

                c.getDeathInterface().storeLostItems(lostItems);
                sendDeathOfficeMessages(c, lostItems, untradeables);

                if (c.debugMessage) {
                    System.out.println("--- Death's Office Contents After Store ---");
                    for (GameItem stored : c.getDeathStorage()) {
                        System.out.println("  STORED: " + ItemDef.forId(stored.getId()).getName() + " x" + stored.getAmount());
                    }
                    System.out.println("=== DIRECT TO DEATH'S OFFICE DEBUG END ===");
                }
            }

// Return kept items to player
            for (GameItem item : keptItems) {
                if (c.getItems().hasRoomInInventory(item.getId(), item.getAmount())) {
                    c.getItems().addItem(item.getId(), item.getAmount());
                } else {
                    c.getItems().sendItemToAnyTab(item.getId(), item.getAmount());
                }
            }

            onRespawn(c);
        }
    }
    private static List<GameItem> getRemainingGroundItems(Player player, Position deathPosition) {
        List<GameItem> remainingItems = new ArrayList<>();
        // Check if items are still on the ground
        // This would need to be implemented based on your GroundItem system
        return remainingItems;
    }
    private static void dropItemsForKiller(Player killed, Player killer, GameItem item) {
        if (killer != null) {
            // Removes the PvP HP overlay from the killers screen when the target dies
            if (killed.equals(killer.getTargeted())) {
                killer.setTargeted(null);
                killer.getPA().sendEntityTarget(0, killed);
            }
            boolean takeItems = killer.getMode().isItemScavengingPermitted();

            if (!takeItems) {
                Server.itemHandler.createUnownedGroundItem(item, killed.getPosition());
            } else {
                Server.itemHandler.createGroundItem(killer, item, killed.getPosition());
            }
        } else {
            Server.itemHandler.createGroundItem(killed, item, killed.getPosition(), Misc.toCycles(3, TimeUnit.MINUTES));
        }

    }

    private static void onRespawn(Player c) {
        c.isSkulled = false;
        c.skullTimer = 0;
        c.attackedPlayers.clear();
        c.getPA().removeAllWindows();
        c.getPA().closeAllWindows();
        c.resetDamageTaken();
        c.setKiller(null);
        c.killerId = 0;
    }

}
