package io.xeros.content.commands.owner;

import io.xeros.content.commands.Command;
import io.xeros.model.ProjectileBase;
import io.xeros.model.ProjectileBaseBuilder;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.Right;

import java.util.Optional;
/*
            int npcId = Integer.parseInt(args[0]);
            int animationId = Integer.parseInt(args[1]);
            int projectileId = Integer.parseInt(args[2]);
            int speed = getInt(args, 3, DEFAULT_SPEED);
            int startHeight = getInt(args, 4, DEFAULT_START_HEIGHT);
            int endHeight = getInt(args, 5, DEFAULT_END_HEIGHT);
            int curve = getInt(args, 6, DEFAULT_CURVE);
            int sendDelay = getInt(args, 7, DEFAULT_SEND_DELAY);
            int scale = getInt(args, 8, DEFAULT_SCALE);
            int pitch = getInt(args, 9, DEFAULT_PITCH);
::npcproj 13668 11484 1686 30 40 0 0 3 64 16
::npcproj 14707 12406 3385 140 50 10 8 3 64 36
::npcproj 14707 12406 3385 140 30 140 8 3 64 46
::npcproj 14707 12406 3385 140 50 10 9 3 64 10
::npcproj 14707 12406 3379 140 90 0 8 3 64 30 // this is a PERFECT parabola!!! change the 30 to make it more parabolic!
::npcproj 14707 12406 3385 140 30 5 8 3 64 16


::npcproj 14707 12406 3379 120 20 20 8 3 64 16


// Boulder projectile - SLOW and parabolic
private static final ProjectileBase BOULDER_PROJECTILE_BASE = new ProjectileBaseBuilder()
        .setProjectileId(SPECIAL_BOULDER_PROJECTILE)
        .setSpeed(145)                              // MUCH SLOWER (higher = slower)
        .setStartHeight(70)                         // Standard start height
        .setEndHeight(10)                           // Standard end height
        .setCurve(8)                                // Standard curve (like Crondis)
        .setSendDelay(1)                            // 1 tick delay
        .createProjectileBase();
Your field	What the client actually receives
setDelay()	Projectile start delay (startDelay)
setSpeed()	Projectile end cycle (speed)
setSendDelay()	Server-side wait before sending the projectile packet; not in the packet itself
setPitch()	initialSlope
setScale()	frontOffset
setCurve()	The first byte the client reads as a packed source-tile offset, not the projectile's arc angle
setStartHeight()	Start height, multiplied by 4 client-side
setEndHeight()	End height, multiplied by 4 client-side

This is the important part of your client:
int offset = stream.readUnsignedByte();

int x1 = anInt1268 + (offset >> 4 & 7);
int y1 = anInt1269 + (offset & 7);

int x2 = x1 + stream.readSignedByte();
int y2 = y1 + stream.readSignedByte();


The first byte is used to calculate the projectile's starting tile, not its trajectory angle. The next two bytes are the X and Y destination offsets.

That means my previous statement that getCurve() maps to initialSlope was wrong. It is getPitch() that maps to initialSlope.

corrections to above:
Correcting your notes
Existing note	Correction
Higher speed = slower	Correct. Increasing speed extends the projectile's scheduled completion time.
Decrease pitch to make it reach end height slower	Pitch is the initial slope. Its exact visual effect depends on the client's trajectory calculation.
Pitch makes it start behind/in front	Incorrect. That's the frontOffset field (scale in your builder).
Increase sendDelay to synchronize the animation	Generally correct if you need to delay the entire projectile launch. It delays packet delivery, not flight speed.
Start height below end height makes it more parabolic	Not necessarily. Those values define vertical endpoints; the initial slope and flight duration also shape the trajectory.
Increase curve to make it more parabolic	Incorrect for the client parser you supplied. That byte is used in calculating the source tile.

1. Server sends frame 85

Your server code sends:
writeByteC(startY - mapRegionY * 8);
writeByteC(startX - mapRegionX * 8);


2. Client receives frame 85
anInt1269 = inStream.method427(); // Y
anInt1268 = inStream.method427(); // X


And method427():
return -payload[currentPosition++] & 0xff;


This reverses the server's writeByteC encoding, recovering the original unsigned coordinate offsets. So the client now has the projectile's starting tile relative to the map region.

3. Client receives frame 117
int offset = stream.readUnsignedByte();
int x1 = anInt1268 + (offset >> 4 & 7);
int y1 = anInt1269 + (offset & 7);


This is the important part: the value you call curve is being interpreted as a packed X/Y starting-position offset.

For example:
.setCurve(value)	X offset	Y offset
0	0	0
8	0	0
16	+1	0
24	+1	0
30	+1	+6
32	+2	0
255	+7	+7

Recommended baseline
 Use .setCurve(0) to keep the projectile's starting tile exactly where the server specified it in frame 85.

This explains your testing notes: .setCurve(30) is not making a more parabolic projectile. It's shifting the projectile's calculated starting position one tile east and six tiles north.

Your current default of curve=16 also shifts the calculated starting position one tile east.
It confirms three things:
1. Pitch, curve, scale, and heights are passed through unchanged. The constructor forwards them to ProjectileBase:
   super(
       projectileBase.getProjectileId(),
       projectileBase.getDelay(),
       projectileBase.getSpeed(),
       projectileBase.getStartHeight(),
       projectileBase.getEndHeight(),
       projectileBase.getCurve(),
       projectileBase.getScale(),
       projectileBase.getPitch(),
       projectileBase.getSendDelay()
   );
2. The projectile's start and destination are based on entity center positions. For a targeted projectile, createTargeted() uses:
   source.getCenterPosition()
   victim.getCenterPosition()
3. The offset is destination minus starting position. It is calculated as X and Y, in that order:
   int offsetX = end.getX() - start.getX();
   int offsetY = end.getY() - start.getY();


   That matches the order your server packet sends and the client reads.
The important distinction is that this class does not calculate the projectile's arc. It simply carries the settings to the packet sender.

What I need next: the actual client-side Projectile class—the one instantiated in your method137() packet handler:
new Projectile(
    initialSlope,
    endHeight,
    startDelay + loopCycle,
    speed + loopCycle,
    frontOffset,
    plane,
    ...
);


2. Projectile issues: we can now establish the actual settings
Your client-side calculations settle the important mappings.

Pitch (initialSlope)
heightIncrement = -diagonalIncrement
        * Math.tan((double) initialSlope * 0.02454369D);


Pitch controls the projectile's initial vertical slope. It does not move the projectile's starting position forward or backward.


*/
public class Npcproj extends Command {

    private static final int WEST_NEAR_X_OFFSET = -10;
    private static final int EAST_FAR_X_OFFSET = 5;
    private static final int FIRE_DELAY_TICKS = 2;
    private static final int DESPAWN_DELAY_TICKS = 6;

    private static final int DEFAULT_SPEED = 45;
    private static final int DEFAULT_START_HEIGHT = 40;
    private static final int DEFAULT_END_HEIGHT = 31;
    private static final int DEFAULT_CURVE = 16;
    private static final int DEFAULT_SEND_DELAY = 1;
    private static final int DEFAULT_SCALE = 64;
    private static final int DEFAULT_PITCH = 16;

    @Override
    public void execute(Player player, String commandName, String input) {
        String trimmed = input == null ? "" : input.trim();
        if (trimmed.isEmpty()) {
            sendUsage(player);
            return;
        }

        String[] args = trimmed.split("\\s+");
        if (args.length < 3) {
            sendUsage(player);
            return;
        }

        try {
            int npcId = Integer.parseInt(args[0]);
            int animationId = Integer.parseInt(args[1]);
            int projectileId = Integer.parseInt(args[2]);
            int speed = getInt(args, 3, DEFAULT_SPEED);
            int startHeight = getInt(args, 4, DEFAULT_START_HEIGHT);
            int endHeight = getInt(args, 5, DEFAULT_END_HEIGHT);
            int curve = getInt(args, 6, DEFAULT_CURVE);
            int sendDelay = getInt(args, 7, DEFAULT_SEND_DELAY);
            int scale = getInt(args, 8, DEFAULT_SCALE);
            int pitch = getInt(args, 9, DEFAULT_PITCH);

            Position leftSpawn = player.getPosition().translate(WEST_NEAR_X_OFFSET, 0);
            Position rightSpawn = player.getPosition().translate(EAST_FAR_X_OFFSET, 0);

            NPC westNearNpc = spawnTestNpc(player, npcId, leftSpawn);
            NPC eastFarNpc = spawnTestNpc(player, npcId, rightSpawn);
            if (westNearNpc == null || eastFarNpc == null) {
                unregister(westNearNpc);
                unregister(eastFarNpc);
                player.sendMessage("Unable to spawn both npc " + npcId + " test dummies.");
                return;
            }

            ProjectileBase projectile = new ProjectileBaseBuilder()
                    .setProjectileId(projectileId)
                    .setSpeed(speed)
                    .setStartHeight(startHeight)
                    .setEndHeight(endHeight)
                    .setCurve(curve)
                    .setSendDelay(sendDelay)
                    .setScale(scale)
                    .setPitch(pitch)
                    .createProjectileBase();

            player.sendMessage("Spawned west near npc " + npcId + " and east far npc " + npcId + " using ProjectileBase.");
            player.sendMessage("Projectile " + projectileId + " will fire in about " + ((FIRE_DELAY_TICKS + sendDelay) * 600) + " ms.");
            player.sendMessage("Both shots now target your player entity like a real NPC attack, so the arc lands closer to live behavior.");

            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                private int ticks;
                private boolean fired;

                @Override
                public void execute(CycleEventContainer container) {
                    if (player.isDisconnected()) {
                        unregister(westNearNpc);
                        unregister(eastFarNpc);
                        container.stop();
                        return;
                    }

                    ticks++;

                    if (!fired && ticks >= FIRE_DELAY_TICKS) {
                        if (!westNearNpc.isUnregister()) {
                            westNearNpc.facePlayer(player.getIndex());
                            westNearNpc.startAnimation(animationId);
                            projectile.createTargetedProjectile(westNearNpc, player).send(player.getInstance());
                        }

                        if (!eastFarNpc.isUnregister()) {
                            eastFarNpc.facePlayer(player.getIndex());
                            eastFarNpc.startAnimation(animationId);
                            projectile.createTargetedProjectile(eastFarNpc, player).send(player.getInstance());
                        }

                        fired = true;
                    }

                    if (ticks >= FIRE_DELAY_TICKS + DESPAWN_DELAY_TICKS) {
                        unregister(westNearNpc);
                        unregister(eastFarNpc);
                        container.stop();
                    }
                }
            }, 1);
        } catch (NumberFormatException e) {
            sendUsage(player);
        }
    }

    private static int getInt(String[] args, int index, int defaultValue) {
        return args.length > index ? Integer.parseInt(args[index]) : defaultValue;
    }

    private static NPC spawnTestNpc(Player player, int npcId, Position spawn) {
        NPC npc = NPCSpawning.spawnNpc(player, npcId, spawn.getX(), spawn.getY(), spawn.getHeight(), 0, 0, false, false);
        if (npc == null) {
            return null;
        }

        npc.getBehaviour().setWalkHome(false);
        npc.randomWalk = false;
        npc.walkingHome = false;
        npc.revokeWalkingPrivilege = true;
        npc.facePlayer(player.getIndex());
        return npc;
    }

    private static void unregister(NPC npc) {
        if (npc != null && !npc.isUnregister()) {
            npc.unregister();
        }
    }

    private static void sendUsage(Player player) {
        player.sendMessage("Usage: ::npcproj npcId animation projectileId [speed] [startHeight] [endHeight] [curve] [sendDelay] [scale] [pitch]");
    int npcId = 14707;
        int animation = 12406;
        int projectileid = 3385;
        int speed = 140;
        int startheight =20;
        int endheight = 140;
        int curve = 16;
        int senddelay = 3;
        int scale = 64;
        int pitch = 16;
        //if you decrease the pitch it goes up to the endheight SLOWER (lower slope!)
        player.sendMessage("Example: ::npcproj 2173 7617 52 45 40 31 16 1 64 16");
    }//::npcproj 14707 12406 3385 140 10 85 16 3 64 16
//::npcproj 12214 10281 2488 80 56 5 40 1 64 48 that 40
//PITCH is what makes it start behind/in front of you
//startedelay is used for like if your animation happens BEFORE projectile FINISHES (you would increase senddelay to fix that)
    //if you want the projectile to be more PARABOLIC set the start height (e.g. like to 20) BELOW end height (make it like 120)
    //increasing pitch makes it curve UPWARDS

    @Override
    public boolean hasPrivilege(Player player) {
        return Right.GAME_DEVELOPER.isOrInherits(player);
    }

    @Override
    public Optional<String> getDescription() {
        return Optional.of("Spawns west-near and east-far NPC dummies that both fire the same ProjectileBase shot at your player like a real NPC attack.");
    }

    @Override
    public Optional<String> getParameter() {
        return Optional.of("npcId animation projectileId [speed] [startHeight] [endHeight] [curve] [sendDelay] [scale] [pitch]");
    }
}
