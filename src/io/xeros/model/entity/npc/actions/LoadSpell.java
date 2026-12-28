package io.xeros.model.entity.npc.actions;

import io.xeros.Server;
import io.xeros.content.activityboss.Groot;
import io.xeros.content.bosses.Skotizo;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.bosses.wildypursuit.FragmentOfSeren;
import io.xeros.content.bosses.wildypursuit.TheUnbearable;
import io.xeros.content.commands.admin.dboss;
import io.xeros.content.commands.helper.vboss;
import io.xeros.content.minigames.inferno.InfernoWaveData;
import io.xeros.content.seasons.HalloweenBoss;
import io.xeros.model.AnimationPriority;
import io.xeros.model.CombatType;
import io.xeros.model.Graphic;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.PathChecker;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.HealthStatus;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.util.Location3D;
import io.xeros.util.Misc;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

import static io.xeros.model.entity.npc.NPCHandler.*;

/**
 *
 * this class is ONLY for NPCs that exist in the world as spawned in large amounts so do not put specific bosses here make them
 * extends NPC (AKA in their individual java files)
 */
public class LoadSpell {

    private static NPCHandler handler() {
        return Server.npcHandler;
    }
    // Extra server ticks AFTER the release% timing, before projectile exists.
// All NPCs using this anim (dragonfire 84) share it.
    public static final Map<Integer, Integer> EXTRA_SEND_DELAY_BY_ANIM = Map.ofEntries(
            Map.entry(84, 2)  // try 1, then 2 if still early
    );
//ok look THIS is where FLIGHT TIME of the projectiles are handled.  if you want it fly slowerrrrrrr decrease the value
    public static final Map<Integer, Double> RELEASE_PCT_BY_ANIM = Map.ofEntries(
            Map.entry(711, 0.4),
            Map.entry(426, 0.7),
           Map.entry(84, 0.4),//
            Map.entry(727, 0.4),//wave spell casting
            Map.entry(716, 0.6),//confuse spell casting
            Map.entry(2075, 0.7),//karils bolt firing
            Map.entry(4230, 0.6)//npcs shooting via crossbow/c'bow

            // ...
    );


    public static void loadSpell(Player player, NPC npc) {
        if (LegacyNpcAttackSelector.select(player, npc)) {
            return;
        }

        int chance = 0;


        switch (npc.getNpcId()) {
            case 1731:
            case 1732:
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 656;
                npc.endGfx = 657;
                npc.gfx0(655);
                break;
            case 1718:
            case 1720:
            case 1723:
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 647;
                npc.endGfx = 648;
                npc.gfx0(646);
                break;
            case 12760://armoured zombie (ranged)
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 2652;
                break;
            case Npcs.FAREED: // only attacks in melee range; 1/5 magic, 4/5 melee (safespottable)
                // distanceRequired defaults to 1 so he never attacks from afar
                if (Misc.random(4) == 0) { // 0..4 inclusive => 1/5
                    npc.setAttackType(CombatType.MAGE);
                    npc.gfx100(129); // start gfx
                    npc.projectileId = 130;
                    npc.endGfx = 131;
                } else {
                    npc.setAttackType(CombatType.MELEE);
                    npc.projectileId = -1;
                    npc.endGfx = -1;
                }
                break;
            case Npcs.DESSOUS:
            case Npcs.DESSOUS_2:
                // Leap onto the player when more than 2 tiles away.
                io.xeros.content.questing.desertreasure.DesertTreasureQuest.tryDessousTeleport(player, npc);
                if (player.protectingMelee()) {
                    // Protect from melee → dual-style range attack (5 mage + 5 range), anim 1914, end gfx 350.
                    npc.setAttackType(CombatType.RANGE);
                    npc.projectileId = -1;
                    npc.endGfx = 350;
                } else {
                    npc.setAttackType(CombatType.MELEE);
                    npc.projectileId = -1;
                    npc.endGfx = -1;
                }
                break;
            case Npcs.KAMIL:
                // 1/5 magic freeze (ice barrage anim), 4/5 melee
                if (Misc.random(4) == 0) {
                    npc.setAttackType(CombatType.MAGE);
                    npc.projectileId = -1;
                    npc.endGfx = 369;
                    npc.forceChat("Sallamakar Ro!");
                } else {
                    npc.setAttackType(CombatType.MELEE);
                    npc.projectileId = -1;
                    npc.endGfx = -1;
                }
                break;
            case 3270:
                npc.projectileId = 27;
                npc.setAttackType(CombatType.RANGE);
                npc.endGfx = -1;
                break;
            case 1605://Kolodion
            case 1606:
            case 1607:
            case 1608:
            case 1609:

                npc.setAttackType(CombatType.MAGE);
                int whichspell = Misc.random(2);
                if (whichspell== 0)
                    npc.endGfx = 76;
                else if(whichspell == 1)
                    npc.endGfx = 77;
                else
                    npc.endGfx = 78;


                break;

            case 7706://Tzkalzuk
                npc.setAttackType(CombatType.RANGE);
                npc.hitDelayTimer = 5;
                npc.projectileId = 1375;
                npc.endGfx = -1;
                break;

            case 7144://Demonic Gorilla#1
            case 7145://Demonic Gorilla#2
            case 7146://Demonic Gorilla#3
                if (npc.getAttackType() != null) switch (npc.getAttackType()) {
                    case MAGE:
                        npc.setAttackType(CombatType.MAGE);
                        npc.endGfx = 1304;
                        npc.projectileId = 1305;
                        break;
                    case MELEE:
                        npc.setAttackType(CombatType.MELEE);
                        npc.endGfx = -1;
                        npc.projectileId = -1;
                        break;
                    case RANGE:
                        npc.setAttackType(CombatType.RANGE);
                        npc.endGfx = 1303;
                        npc.projectileId = 1302;
                        break;
                    case SPECIAL:
                        npc.setAttackType(CombatType.SPECIAL);
                        handler().groundAttack(npc, player, 304, 303, 305, 5);
                        npc.attackTimer = 8;
                        npc.hitDelayTimer = 5;
                        npc.endGfx = -1;
                        npc.projectileId = -1;
                        break;
                    default:
                        break;
                }
                break;
            case 9293://Basilisk Knight
                int random122 = Misc.random(6);
                if (random122 <= 2) {
                    npc.setAttackType(CombatType.MAGE);
                    npc.projectileId = 1735;
                    npc.endGfx = 1736;
                    npc.maxHit = 20;
                 //   npc.hitDelayTimer = 4;
                //    npc.attackTimer = 8;
                    break;
                } else if (random122 > 2 && random122 <= 5) {
                    npc.setAttackType(CombatType.MELEE);
                    npc.maxHit = 20;
                    npc.projectileId = -1;
                    npc.endGfx = -1;
                    break;
                } else {
                    npc.setAttackType(CombatType.SPECIAL);
                    handler().groundAttack(npc, player, 1744, 1736, 1743, 5);
                    npc.maxHit = 25;
                  //  npc.attackTimer = 8;
                    npc.hitDelayTimer = 5;
                    npc.endGfx = -1;
                    npc.projectileId = -1;
                    break;
                }
            case 320://Dark Energy Core
                if (npc.getHealth().getStatus() == HealthStatus.POISON) {
                    npc.attackTimer *= 2;
                }
                break;
            case 498://Smoke Devil
            case 499://Thermonuclear Smoke Devil
                npc.projectileId = 642;
                npc.setAttackType(CombatType.RANGE);
                npc.endGfx = -1;
                break;
            // Zilyana
            case 2205://Commander Zilyana
                //she attacks with melee and magic ONLY if shes next to you!
                if (Misc.random(4) == 0) {
                    npc.setAttackType(CombatType.MAGE);
                    npc.endGfx = -1;
                    npc.projectileId = -1;
                } else {
                    npc.setAttackType(CombatType.MELEE);
                    npc.endGfx = -1;
                    npc.projectileId = -1;
                }
                break;
            case 5938://wallasalki
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 162;
                npc.endGfx = 163;//
                break;
            case 6607://Elder Chaos Druid
                npc.setAttackType(CombatType.MAGE);
                npc.startGraphic(new Graphic(158, Graphic.GraphicHeight.MIDDLE));

                npc.projectileId = 159;
                npc.endGfx = 160;
                break;
            // Growler
            case 2207://Growler
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 1196;
                break;
            // Bree
            case 2208://Bree
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 9;
                break;
            // Saradomin priest
            case 2209://Saradomin Priest
                npc.setAttackType(CombatType.MAGE);
                npc.endGfx = 76;
                break;
            // Saradomin ranger
            case 2211://Spiritual Ranger#1
                npc.setAttackType(CombatType.RANGE);
                npc.startGraphic(new Graphic(24, Graphic.GraphicHeight.MIDDLE));
                npc.projectileId = 15;
                npc.endGfx = -1;
                break;
            // Saradomin mage
            case 2212://Spiritual Mage#1
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 162;
                npc.endGfx = 163;
                break;
            // Graardor
            case 2215://General Graardor
                if (Misc.random(4) == 1) {
                    npc.setAttackType(CombatType.RANGE);
                    npc.projectileId = 174;
                    npc.endGfx = -1;
                } else {
                    npc.setAttackType(CombatType.MELEE);
                    npc.projectileId = -1;
                    npc.endGfx = -1;
                }
                break;
            /**
             * how to add correct animations and graphics to match
             * 1. choose npc and setattacktype to range then projectileId must match whatever is happening with the animation!
             * the animation is handled in attackanimation.java
             *
             *
             */
            //Because delayTicks=2 is doing what you actually want: it delays the packet send until the bow is mostly drawn. That’s the cleanest way to tie the “release” to animation, because the projectile won’t exist client-side until you send it.
            case 3428://Iorwerth Archer
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 10;
                npc.gfx100(19);
                break;
            //wizard
            case 3257://Wizard
                npc.gfx100(90);
                npc.projectileId = 91;
                npc.endGfx = 92;
                npc.setAttackType(CombatType.MAGE);
                break;

            // Steelwill
            case 2217://Sergeant Steelwill
                npc.projectileId = 1217;
                npc.endGfx = 1218;
                npc.setAttackType(CombatType.MAGE);
                break;
            // Grimspike
            case 2218://Sergeant Grimspike
                npc.projectileId = 1193;
                npc.endGfx = -1;
                npc.setAttackType(CombatType.RANGE);
                break;
            // Bandos ranger
            case 2242://Spiritual Ranger#2
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 1197;
                npc.endGfx = -1;
                break;
            // Bandos mage
            case 2244://Spiritual Mage#2
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 165;
                npc.endGfx = 166;
                break;
            // Saradomin ranger
            case 3160://Spiritual Ranger#3
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 10;
                npc.endGfx = -1;
                break;
                //zaros ranger - spiritual range
            case 11291:
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 10;
                break;

            //zaros mage
            case 11292:
                npc.setAttackType(CombatType.MAGE);
                //  npc.projectileId = 156;
                npc.endGfx = 367;
                //   npc.setProjectileDelay(2);
                break;
            // Zammorak mage
            case 3161://Spiritual Mage#3
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 156;
                npc.endGfx = 157;
            //    npc.setProjectileDelay(2);
                break;
            // Armadyl boss
            case 3162://Kreearra
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 1200;
                break;
            // Skree
            case 3163://Wingman Skree
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 1198;
                npc.endGfx = -1;
                break;
            // Geerin
            case 3164://Flockleader Geerin
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 1192;
                npc.endGfx = -1;
                break;
            // Armadyl ranger
            case 3167://Spiritual Ranger#4
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 1192;
                npc.endGfx = -1;
                break;
            // Armadyl mage
            case 3168://Spiritual Mage#4
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 159;
                npc.endGfx = 160;
                break;
            // Aviansie
            case 3174://Aviansie
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 1193;
                npc.endGfx = -1;
                break;
            case 1672: // Ahrim the Blighted


                npc.projectileId = npc.getAttackType() == CombatType.SPECIAL ? 106 : 156;

                if (Objects.requireNonNull(npc.getAttackType()) == CombatType.MAGE) {
                    npc.startGraphic(new Graphic(155, Graphic.GraphicHeight.MIDDLE));
                    npc.endGfx = 157;
                }
                break;
            case 1675://Karil the Tainted
                // Karil
                npc.projectileId = 27;
                npc.setAttackType(CombatType.RANGE);
                break;

            case 1610://Battle Mage#1
                npc.setAttackType(CombatType.MAGE);
                npc.endGfx = 78;
                break;
            case 1611://Battle Mage#2
                npc.setAttackType(CombatType.MAGE);
                npc.endGfx = 76;
                break;
            case 1612://Battle Mage#3
                npc.setAttackType(CombatType.MAGE);
                npc.endGfx = 77;
                break;
            case 2042: // Serpentine / green zulrah
                npc.setFacePlayer(true);
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 97;
                npc.endGfx = -1;
                npc.attackTimer = 4;
                break;

            case 2043: // Magma / red zulrah
                npc.setFacePlayer(false);
                npc.facePosition(player.getX(), player.getY());
                npc.targetedLocation = new Location3D(player.getX(), player.getY(), player.heightLevel);
                npc.setAttackType(CombatType.MELEE);
                npc.projectileId = -1;
                npc.endGfx = -1;
                npc.attackTimer = 9;
                break;

            case 2044: // Tanzanite / blue zulrah
                npc.setFacePlayer(true);
                if (Misc.random(3) > 0) { // 3/4 magic, 1/4 range
                    npc.setAttackType(CombatType.MAGE);
                    npc.projectileId = 1046;
                } else {
                    npc.setAttackType(CombatType.RANGE);
                    npc.projectileId = 1044;
                }
                npc.endGfx = -1;
                npc.attackTimer = 4;
                break;
            case 1443://Jungle Demon
                npc.setFacePlayer(true);
                if (Misc.random(2) > 0) {
                    npc.setAttackType(CombatType.MAGE);
                    npc.projectileId = 1046;
                    npc.endGfx = -1;
                 //   npc.hitDelayTimer = 3;
                } else {
                    npc.setAttackType(CombatType.MELEE);
                }
                break;

            case 6373://Gelatinnoth Mother#1
                npc.setAttackType(CombatType.MAGE);

                npc.projectileId = 159;
                npc.endGfx = 160;
                break;

            case 6375://Gelatinnoth Mother#2
                npc.setAttackType(CombatType.MAGE);

                npc.projectileId = 162;
                npc.endGfx = 163;
                break;

            case 6376://Gelatinnoth Mother#3
                npc.setAttackType(CombatType.MAGE);

                npc.projectileId = 156;
                npc.endGfx = 157;
                break;
            case 6378://Gelatinnoth Mother#5
                // Mother Earth
                npc.setAttackType(CombatType.MAGE);

                npc.projectileId = 165;
                npc.endGfx = 166;
                break;

            case 6377://Gelatinnoth Mother#4
                npc.setAttackType(CombatType.RANGE);

                npc.projectileId = 165;
                npc.endGfx = 166;
                break;



            case 6914://Lizardman#1
                // Lizardman, Lizardman brute
                /**
                 * Demonic Gorillas attack
                 */
            case 6915://Lizardman#2
            case 6916://Lizardman#3
            case 6917://Lizardman#4
            case 6918://Lizardman Brute#1
            case 6919://Lizardman Brute#2
                int randomAtt = Misc.random(1);
                if (randomAtt == 1) {
                    npc.setAttackType(CombatType.MAGE);
                    npc.projectileId = 1291;
                    npc.endGfx = -1;
                    if (Misc.random(10) == 5) {
                        player.getHealth().proposeStatus(HealthStatus.POISON, 3, Optional.of(npc));
                    }
                } else {
                    npc.setAttackType(CombatType.MELEE);
                    npc.projectileId = -1;
                    npc.endGfx = -1;
                }
                break;


            case 465://Skeletal Wyvern#2
                boolean distanceToWyvern = player.goodDistance(npc.absX, npc.absY, player.getX(), player.getY(), 3);
                int newRandom = Misc.random(10);
                if (newRandom >= 2) {
                    npc.setAttackType(CombatType.RANGE);
                    npc.projectileId = 258;
                    npc.endGfx = -1;
                } else if (distanceToWyvern && newRandom == 1) {
                    npc.setAttackType(CombatType.MELEE);
                    npc.projectileId = -1;
                    npc.endGfx = -1;
                } else {
                    npc.setAttackType(CombatType.DRAGON_FIRE);
                    npc.projectileId = 162;
                    npc.endGfx = 163;
                }
                break;
            case 8611://Wyrm
                //Wyrm
                if (npc.getAttackType() == CombatType.MAGE) {
                    npc.projectileId = 1634;
                    npc.hitDelayTimer = 6;
                    npc.maxHit = 13;
                } else {
                    npc.projectileId = -1;
                    npc.maxHit = 13;
                }
                if (npc.getDistance(player.getX(), player.getY()) <= 3) {
                    npc.setAttackType(CombatType.getRandom(CombatType.MAGE, CombatType.MELEE));
                    npc.maxHit = 13;
                } else {
                    npc.setAttackType(CombatType.MAGE);
                    npc.maxHit = 13;
                }
                break;
            case 8612://Drake
                //Drake
                if (npc.getAttackType() == CombatType.RANGE) {
                    npc.projectileId = 1636;
                    npc.hitDelayTimer = 6;
                    npc.maxHit = 15;
                } else {
                    npc.projectileId = -1;
                    npc.maxHit = 15;
                }
                if (npc.totalAttacks == 7) {
                    npc.setAttackType(CombatType.SPECIAL);
                    npc.maxHit = 15;
                } else if (npc.getDistance(player.getX(), player.getY()) <= 3 && npc.getAttackType() != CombatType.SPECIAL) {
                    npc.setAttackType(CombatType.getRandom(CombatType.RANGE, CombatType.MELEE));
                    npc.maxHit = 15;
                } else {
                    npc.setAttackType(CombatType.RANGE);
                    npc.maxHit = 15;
                }
                if (npc.getAttackType() == CombatType.SPECIAL) {
                    handler().groundAttack(npc, player, 1637, -1, 1638, 4);
                    npc.totalAttacks = 0;
                    npc.maxHit = 15;
                }
                break;

            case 1046://Jungle Horror
            case 1049://Cave Horror
                if (Misc.random(10) > 0) {
                    npc.setAttackType(CombatType.MAGE);
                    npc.gfx100(194);
                    npc.projectileId = 195;
                    npc.endGfx = 196;
                } else {
                    npc.setAttackType(CombatType.SPECIAL);
                    npc.gfx100(194);
                    npc.projectileId = 195;
                    npc.endGfx = 576;
                }
                break;
            case 3132://Balfrug Kreeyath
                npc.setAttackType(CombatType.MAGE);
                npc.gfx100(164);
                npc.projectileId = 165;
                npc.endGfx = 166;
                break;
            case 3131://Zakln Gritch
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 258;
                npc.endGfx = -1;
                break;

            case 492://Cave Kraken
                npc.setAttackType(CombatType.MAGE);
                if (Misc.random(5) > 0 && npc.getNpcId() == 494 || npc.getNpcId() == 5535) {
                    npc.gfx0(161);
                    npc.projectileId = 162;
                    npc.endGfx = 163;
                } else {
                    npc.gfx0(155);
                    npc.projectileId = 156;
                    npc.endGfx = 157;
                }
                break;
//            case 7623://Abigale
//                HalloweenBoss.dealDamage(npc);
//                break;
//            case 2892://Brian
//                npc.projectileId = 94;
//                npc.setAttackType(CombatType.MAGE);
//                npc.endGfx = 95;
//                break;

            case 2265://Dagannoth Supreme
                // supreme
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 298;
                break;
            case 2266://Dagannoth Prime
                // prime
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 162;
                npc.endGfx = 477;
                break;



            case 7708://Jalmejjak
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 660;
                break;

            case 3129://Kril Tsutsaroth
            int    random = Misc.trueRand(15);
                if (random == 0) {
                    npc.setAttackType(CombatType.SPECIAL);
                    npc.projectileId = -1;
                } else if (random > 0 && random < 7) {
                    npc.setAttackType(CombatType.MELEE);
                    npc.projectileId = -1;
                } else {
                    npc.setAttackType(CombatType.MAGE);
                    npc.projectileId = 1211;
                }
                break;
//            case 3209://Spice Seller
//                // cave horror
//
//                random = Misc.random(3);
//                if (random == 0 || random == 1) {
//                    npc.setAttackType(CombatType.MELEE);
//                } else {
//                    npc.setAttackType(CombatType.MAGE);
//                }
//                break;
                //TODO: create an "extends NPC" for fight cave/tztok-jad
            case 3127: { // TzTok-Jad
                Player t = PlayerHandler.players[npc.spawnedBy];
                if (t == null) break;

                // IMPORTANT: Jad is large. Use size-based distance for "melee possible"
                int meleeReach = Math.max(1, npc.getSize()); // size-based reach (common in RSPS)
                boolean inMelee = handler().goodDistance(npc.absX, npc.absY, t.absX, t.absY, meleeReach);

                // Reset so nothing leaks from the previous attack
                npc.projectileId = -1;
                npc.endGfx = -1;

                // If in melee: 0-2 (mage/range/melee). If not: 0-1 (mage/range)
            int   roll = inMelee ? Misc.random(2) : Misc.random(1);

                if (roll == 0) {                 // MAGE
                    npc.setAttackType(CombatType.MAGE);
                    npc.startAnimation(2656);    // Jad mage emote
                    npc.projectileId = 448;
                    npc.endGfx = 157;
                    // set your desired timers if needed:
                    // npc.hitDelayTimer = 4;
                    // npc.attackTimer = 8;

                } else if (roll == 1) {          // RANGE
                    npc.setAttackType(CombatType.RANGE);
                    npc.startAnimation(2652);    // Jad range emote
                    npc.endGfx = 451;
                    npc.projectileId = -1;       // (your server seems to not use a proj here)
                    npc.hitDelayTimer = 6;
                    npc.forceHitDelay = true;
                  //  npc.attackTimer = 9;

                } else {                         // MELEE (only when inMelee == true)
                    npc.setAttackType(CombatType.MELEE);
                    npc.startAnimation(2655);    // Jad melee emote
                    npc.projectileId = -1;
                    npc.endGfx = -1;
                    // npc.hitDelayTimer = 2;
                    // npc.attackTimer = 7;
                }
                break;
            }
            case InfernoWaveData.JALTOK_JAD:
                int r4 = 0;
                if (handler().goodDistance(npc.absX, npc.absY, PlayerHandler.players[npc.spawnedBy].absX, PlayerHandler.players[npc.spawnedBy].absY, 1)) {
                    r4 = Misc.random(2);
                } else {
                    r4 = Misc.random(1);
                }
                if (r4 == 0) {
                    npc.setAttackType(CombatType.MAGE);
                    npc.projectileId = 448;
                    npc.endGfx = 157;
                } else if (r4 == 1) {
                    npc.setAttackType(CombatType.RANGE);
                    npc.projectileId = -1;
                    npc.endGfx = 451;
                } else if (r4 == 2) {
                    npc.setAttackType(CombatType.MELEE);
                    npc.projectileId = -1;
                    npc.endGfx = -1;
                }
                break;
            case 3125://Ketzek
                if (player.distanceToPoint(npc.getX(), npc.getY()) > 2) {
                    npc.setAttackType(CombatType.MAGE);
                    npc.projectileId = 445;
                    npc.endGfx = 446;
                } else {
                    npc.setAttackType(CombatType.MELEE);
                    npc.projectileId = -1;
                    npc.endGfx = -1;
                }
                break;
            case 446://Infernal Mage
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 100;
                npc.hitDelayTimer = 3;
                npc.endGfx = 101;
                break;
            case 3121://Tokxil
          //  case 2167://Tzhaarxil
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 443;
                break;
            case 1678://Bloodworm
            case 1679://Crypt Rat
            case 1680://Giant Crypt Rat
            case 1683://Crypt Spider
            case 1684://Giant Crypt Spider
            case 1685://Skeleton
                npc.setAttackType(CombatType.MELEE);
                npc.attackTimer = 4;
                break;
            case 983:
            case 984:
            case 985:
            case 986:
            case 987:
            case 988: {
                // true melee reach check (DO NOT use distanceRequired here)
               boolean dagmothercanMeleeNow =
                        npc.getDistance(player.getX(), player.getY()) <= (1.0 + (npc.getSize() > 1 ? 0.5 : 0.0));

                // Optional LoS requirement for melee (same pattern you used)
                if (dagmothercanMeleeNow && !PathChecker.raycast(player, npc, false) && !PathChecker.raycast(npc, player, false)) {
                    dagmothercanMeleeNow = false;
                }

                if (dagmothercanMeleeNow) {
                    npc.setAttackType(CombatType.MELEE);
                    npc.projectileId = -1;
                    npc.endGfx = -1;
                } else {
                    npc.setAttackType(CombatType.RANGE);
                    npc.projectileId = 475; // requested
                    npc.endGfx = -1;
                }
                break;
            }

            case InfernoWaveData.JAL_XIL:
                if (npc.getDistance(player.getX(), player.getY()) <= 1) {
                    int x = Misc.random(0, 1);
                    if (x == 0) {
                        npc.projectileId = -1;
                        npc.setAttackType(CombatType.MELEE);
                    } else {
                        npc.projectileId = 1376;
                        npc.setAttackType(CombatType.RANGE);
                    }
                } else {
                    npc.projectileId = 1376;
                    npc.setAttackType(CombatType.RANGE);
                }
                break;
            case InfernoWaveData.JAL_ZEK:
                if (npc.getDistance(player.getX(), player.getY()) <= 1) {
                    int x = Misc.random(0, 1);
                    if (x == 0) {
                        npc.projectileId = -1;
                        npc.setAttackType(CombatType.MELEE);
                    } else {
                        npc.projectileId = 1378;
                     //   npc.hitDelayTimer = 3;
                        npc.setAttackType(CombatType.MAGE);
                    }
                } else {
                    npc.projectileId = 1378;
                  // npc.hitDelayTimer = 4;
                    npc.setAttackType(CombatType.MAGE);
                }
                break;
            case InfernoWaveData.JAL_IMKOT, InfernoWaveData.JAL_AKREK_KET:
                npc.setAttackType(CombatType.MELEE);
                break;
            case InfernoWaveData.JAL_AKREK_MEJ:
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 1381;
                break;
            case InfernoWaveData.JAL_AKREK_XIL:
                npc.setAttackType(CombatType.RANGE);
                npc.projectileId = 1379;
                break;
            case InfernoWaveData.JAL_AK:
                if (npc.getDistance(player.getX(), player.getY()) <= 1) {
                    int x = Misc.random(0, 1);
                    if (x == 0) {
                        npc.setAttackType(CombatType.MELEE);
                        npc.projectileId = -1;
                    } else if (x == 1) {
                        if (player.protectingMagic()) {
                            npc.setAttackType(CombatType.RANGE);
                       //     npc.hitDelayTimer = 3;
                            npc.projectileId = 1378;
                        } else if (player.protectingRange()) {
                            npc.setAttackType(CombatType.MAGE);
                            npc.hitDelayTimer = 3;
                            npc.projectileId = 1380;
                        } else {
                            int y = Misc.random(0, 1);
                            if (y == 0) {
                                npc.setAttackType(CombatType.RANGE);
                          //      npc.hitDelayTimer = 3;
                                npc.projectileId = 1378;
                            } else if (y == 1) {
                                npc.setAttackType(CombatType.MAGE);
                              //  npc.hitDelayTimer = 3;
                                npc.projectileId = 1380;
                            }
                        }
                    }
                } else {
                    if (player.protectingMagic()) {
                        npc.setAttackType(CombatType.RANGE);
                        npc.hitDelayTimer = 5;
                        npc.projectileId = 1378;
                    } else if (player.protectingRange()) {
                        npc.setAttackType(CombatType.MAGE);
                        npc.hitDelayTimer = 5;
                        npc.projectileId = 1380;
                    } else {
                        int y = Misc.random(0, 1);
                        if (y == 0) {
                            npc.setAttackType(CombatType.RANGE);
                            npc.hitDelayTimer = 5;
                            npc.projectileId = 1378;
                        } else if (y == 1) {
                            npc.setAttackType(CombatType.MAGE);
                            npc.hitDelayTimer = 5;
                            npc.projectileId = 1380;
                        }
                    }
                }
                break;
            case InfernoWaveData.JAL_MEJRAH:
                npc.setAttackType(CombatType.RANGE);
             //   npc.hitDelayTimer = 3;
                npc.projectileId = 1382;
                int[] toDecrease = {0, 2, 4, 6};
                for (int tD : toDecrease) {
                    player.playerLevel[tD] -= 1;
                    if (player.playerLevel[tD] < 0) {
                        player.playerLevel[tD] = 1;
                    }
                    player.getPA().refreshSkill(tD);
                    player.getPA().setSkillLevel(tD, player.playerLevel[tD], player.playerXP[tD]);
                }
                break;







            case Skotizo.AWAKENED_ALTAR_NORTH:
            case Skotizo.AWAKENED_ALTAR_SOUTH:
            case Skotizo.AWAKENED_ALTAR_WEST:
            case Skotizo.AWAKENED_ALTAR_EAST:
                npc.setAttackType(CombatType.MAGE);
                npc.projectileId = 1242;
                npc.endGfx = 1243;
                break;
            case Skotizo.SKOTIZO_ID:
                int randomStyle;
                if (player.getSkotizo() != null && player.getSkotizo().firstHit) {
                    randomStyle = 1;
                    player.getSkotizo().firstHit = false;
                } else {
                    randomStyle = Misc.random(1);
                }
                switch (randomStyle) {
                    case 0:
                        npc.setAttackType(CombatType.MELEE);
                        npc.projectileId = -1;
                        npc.endGfx = -1;
                        break;
                    case 1:
                        npc.setAttackType(CombatType.MAGE);
                        npc.projectileId = 1242;
                        npc.endGfx = 1243;
                        break;
                }
                break;
            case 5867://Summoned Soul#1
                npc.setAttackType(CombatType.RANGE);
                npc.hitDelayTimer = 3;
                npc.projectileId = 1230;
                npc.attackTimer = 15;
                break;
            case 5868://Summoned Soul#2
                npc.setAttackType(CombatType.MAGE);
                npc.hitDelayTimer = 3;
                npc.projectileId = 127;
                npc.attackTimer = 15;
                break;
            case 5869://Summoned Soul#3
                npc.setAttackType(CombatType.MELEE);
                npc.hitDelayTimer = 3;
                npc.projectileId = 1248;
                npc.attackTimer = 15;
                break;
        }
    }

}
