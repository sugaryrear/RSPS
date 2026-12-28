package io.xeros.objects;

import io.xeros.Server;
import io.xeros.model.collisionmap.ObjectDef;

import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.world.objects.GlobalObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.*;

public class Doors {


    /** Which axis you pass through (X = west/east, Y = south/north). */
    public enum Axis { X, Y, AUTO }

    /** Per-door config (optional). If not present, we do reasonable defaults. */
    private static final class DoorData {
        final int closedId;
        final int openId;
        final int closedFace; // -1 = don't force; use supplied/default
        final int openFace;   // -1 = compute toggle
        final int type;       // 0 is typical for doors in 317
        final Axis axis;

        DoorData(int closedId, int openId, int closedFace, int openFace, int type, Axis axis) {
            this.closedId = closedId;
            this.openId = openId;
            this.closedFace = closedFace;
            this.openFace = openFace;
            this.type = type;
            this.axis = axis;
        }
    }

    /** Register special doors here. */
    private static final Map<Integer, DoorData> DOORS = new HashMap<>();
    static {
        // Your 22119 door (from your other-server example): same id, face 0 closed, face 1 open, pass-through on X.
        DOORS.put(22119, new DoorData(
                22119, 22119,
                0, 1,
                10,
                Axis.X
        ));

        // If you have other doors where open/closed IDs differ, add them like:
        // DOORS.put(XXXX, new DoorData(XXXX, YYYY, closedFace, openFace, type, Axis.AUTO));
    }

    /**
     * Call from ObjectOptionOne:
     * DoorHandler.handleDoorWalking(player, objectId, objectX, objectY);
     *
     */
    public static void handleDoorWalking(Player player, int objectId, int objX, int objY) {
        // If you don't have face available on click, we assume 0 as "closed face" baseline.
        handleDoorWalking(player, objectId, objX, objY, 0);
    }

    public static void handleDoorWalking(Player player, int objectId, int objX, int objY, int currentFace) {
        if (player == null) return;

        // MUST be final for anonymous inner class usage
        final DoorData data = DOORS.containsKey(objectId)
                ? DOORS.get(objectId)
                : new DoorData(objectId, objectId, -1, -1, 0, Axis.AUTO);

        final Axis axis = (data.axis == Axis.AUTO) ? inferAxis(player, objX, objY) : data.axis;

        // Entry tiles are the two tiles on either side of the door.
        final int entryAX = objX + (axis == Axis.X ? -1 : 0);
        final int entryAY = objY + (axis == Axis.Y ? -1 : 0);
        final int entryBX = objX + (axis == Axis.X ?  1 : 0);
        final int entryBY = objY + (axis == Axis.Y ?  1 : 0);

        // If not on an entry tile, route first then continue when arrived.
        if (!onTile(player, entryAX, entryAY) && !onTile(player, entryBX, entryBY)) {
            final int[] nearest = nearestEntry(player, entryAX, entryAY, entryBX, entryBY);

            routeTo(player, nearest[0], nearest[1]);

            CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (!onTile(player, nearest[0], nearest[1])) return;
                    container.stop();
                    doDoorSequence(player, data, objX, objY, currentFace, axis);
                }

                @Override
                public void onStopped() {}
            }, 1);
            return;
        }

        // Already in position.
        doDoorSequence(player, data, objX, objY, currentFace, axis);
    }
    private static void doDoorSequence(Player player, DoorData data, int objX, int objY, int currentFace, Axis axis) {
        // Faces: if door has forced faces in config, use them, otherwise toggle.
        final int closedFace = (data.closedFace != -1) ? data.closedFace : currentFace;
        final int openFace   = (data.openFace   != -1) ? data.openFace   : toggleDoorFace(closedFace);

        // Destination tile (other side of door).
        final int destX;
        final int destY;
        if (axis == Axis.X) {
            destX = (player.absX < objX) ? objX + 1 : objX - 1;
            destY = objY;
        } else {
            destX = objX;
            destY = (player.absY < objY) ? objY + 1 : objY - 1;
        }

        // Compute deltas NOW (before movement changes absX/absY)
        final int dx = destX - player.absX;
        final int dy = destY - player.absY;

        // 1) OPEN immediately (not in CycleEvent)
        player.getPA().object(data.openId, objX, objY, openFace, data.type);

        // (optional but often helps) stop current walking so forced step works
        // Use whichever your base has:
        // player.stopMovement();
        // player.getPA().resetWalkingQueue();
        // player.setNewWalkCmdIsRunning(false);

        // 2) MOVE outside CycleEvent (use queued action like your WarriorsGuild code)
        player.addQueuedAction(p -> {
            // If your move() handles dx=2 fine, keep it:
            p.getAgilityHandler().move(p, dx, dy, 819, -1);

            // If dx/dy > 1 causes issues on your base, swap to noclip route instead:
            // PathFinder.getPathFinder().findRouteNoclip(p, destX, destY, false, 1, 1);
        });

        // 3) CLOSE later (CycleEvent is fine for closing)
        CycleEventHandler.getSingleton().addEvent(player, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                player.getPA().object(data.closedId, objX, objY, closedFace, data.type);
                container.stop();
            }
            @Override public void onStopped() {}
        }, 3);
    }
    // ---------- helpers ----------

    private static boolean onTile(Player p, int x, int y) {
        return p.absX == x && p.absY == y;
    }

    private static int[] nearestEntry(Player p, int ax, int ay, int bx, int by) {
        int dA = manhattan(p.absX, p.absY, ax, ay);
        int dB = manhattan(p.absX, p.absY, bx, by);
        return (dA <= dB) ? new int[]{ax, ay} : new int[]{bx, by};
    }

    private static int manhattan(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    private static Axis inferAxis(Player p, int objX, int objY) {
        // If they're standing west/east of the door, crossing is X; if south/north, crossing is Y.
        // Fallback to X.
        if (p.absY == objY && p.absX != objX) return Axis.X;
        if (p.absX == objX && p.absY != objY) return Axis.Y;
        return Axis.X;
    }

    private static int toggleDoorFace(int face) {
        // Most 317 doors commonly use 0<->1 (and sometimes 2<->3).
        if (face == 0) return 1;
        if (face == 1) return 0;
        if (face == 2) return 3;
        if (face == 3) return 2;
        return 1; // safe fallback
    }

    private static void routeTo(Player player, int x, int y) {
        int dx = x - player.absX;
        int dy = y - player.absY;

        // Normal route first (if your base has better pathing calls, use them here).
        // Typical PI-ish:
        player.getPA().walkTo(dx, dy);

        // If your base sometimes fails due to clipping and you want the “noclip if needed” behavior,
        // you can swap to forced move instead:
        // player.getAgilityHandler().move(player, dx, dy, 0, -1);
    }

    public void sendDoorOverridesFor(Player p) {
        int px = p.getX();
        int py = p.getY();
        int pz = p.heightLevel;

        for (Doors d : doors) {
            if (d.doorZ != pz) continue;

            boolean isOpenState =
                    d.doorId != d.originalId ||
                            d.doorX  != d.originalX ||
                            d.doorY  != d.originalY ||
                            d.currentFace != d.originalFace;

            if (!isOpenState) continue;

            // only send if reasonably close (same logic as your GlobalObjects.updateObject)
            if (p.distanceToPoint(d.originalX, d.originalY) > 60 && p.distanceToPoint(d.doorX, d.doorY) > 60)
                continue;

            // hide the original "base map" door so it doesn't come back as a ghost
            p.getPA().object(-1, d.originalX, d.originalY, d.originalFace, d.type, true);

            // show the current door state (open door)
            p.getPA().object(d.doorId, d.doorX, d.doorY, d.currentFace, d.type, true);
        }
    }
    private static Doors singleton = null;

    private List<Doors> doors = new ArrayList<>();

    private File doorFile;

    public static Doors getSingleton() {//this is such a good way to do this.
        if (singleton == null) {
            singleton = new Doors("./etc/cfg/obj/doors.txt");
        }
        return singleton;
    }

    private Doors(String file){
        doorFile = new File(file);
    }

    private Doors(int door, int x, int y, int z, int face, int type, int open) {
        this.doorId = door;
        this.originalId = door;
        this.doorX = x;
        this.doorY = y;
        this.originalX = x;
        this.originalY = y;
        this.doorZ = z;
        this.originalFace = face;
        this.currentFace = face;
        this.type = type;
        this.open = open;
    }

    private Doors getDoor(int id, int x, int y, int z) {
        for (Doors d : doors) {
            if (d.doorId == id) {
                if (d.doorX == x && d.doorY == y && d.doorZ == z) {
                    return d;
                }
            }
        }
        return null;
    }

    public boolean handleDoor(int id, int x, int y, int z) {
        var region = RegionProvider.getGlobal().get(x, y);
        var woOpt = region.getWorldObject(id, x, y, z);
        if (woOpt.isEmpty()){
           // System.out.println("empty?");
            return false;
        }

        var wo = woOpt.get();

        int type = wo.getType();
        int face = wo.getFace();
        ObjectDef def = ObjectDef.getObjectDef(id);
        if (def == null || def.name == null)
            return false;
       // GlobalObject object2 = Server.getGlobalObjects().get(id,x,y,z);
//        if (object2 != null ) {
//            // System.out.println("we have it!");
//        } else {
//            //   System.out.println("nope?");
//            return false;
//        }
 //       ObjectDef def = ObjectDef.getObjectDef(object2.getObjectId());

        // System.out.println("def.n: "+def.name);
//
            //     System.out.println("solid: "+def.aBoolean767+" impenetrable: "+def.aBoolean757+" shad: "+def.aBoolean779);

            Doors d = getDoor(id, x, y, z);
            if (d == null) {
                if (DoubleDoors.getSingleton().handleDoor( id, x, y, z)) {
                    return true;
                }
              //  System.out.println("door null?");
                return false;
            }
// HARD SYNC record to what was clicked (do this BEFORE adjustments)
        d.doorId = id;
        d.doorX = x;
        d.doorY = y;
        d.doorZ = z;
        d.currentFace = face;

            int xAdjustment = 0, yAdjustment = 0;
            if (d.type == 0) {
                if (d.open == 0) {//originally closed door
                    if (d.originalFace == 0 && d.currentFace == 0) {
                        xAdjustment = -1;
                    } else if (d.originalFace == 1 && d.currentFace == 1) {
                        yAdjustment = 1;
                    } else if (d.originalFace == 2 && d.currentFace == 2) {
                        xAdjustment = 1;
                    } else if (d.originalFace == 3 && d.currentFace == 3) {
                        yAdjustment = -1;
                    }
                } else if (d.open == 1) {
                    if (d.originalFace == 0 && d.currentFace == 0) {
                        yAdjustment = 1;
                    } else if (d.originalFace == 1 && d.currentFace == 1) {
                        xAdjustment = 1;
                    } else if (d.originalFace == 2 && d.currentFace == 2) {
                        yAdjustment = -1;
                    } else if (d.originalFace == 3 && d.currentFace == 3) {
                        xAdjustment = -1;
                    }
                }
            } else if (d.type == 9) {
                if (d.open == 0) {
                    if (d.originalFace == 0 && d.currentFace == 0) {
                        xAdjustment = 1;
                    } else if (d.originalFace == 1 && d.currentFace == 1) {
                        xAdjustment = 1;
                    } else if (d.originalFace == 2 && d.currentFace == 2) {
                        xAdjustment = -1;
                    } else if (d.originalFace == 3 && d.currentFace == 3) {
                        xAdjustment = -1;
                    }
                } else if (d.open == 1) {
                    if (d.originalFace == 0 && d.currentFace == 0) {
                        xAdjustment = 1;
                    } else if (d.originalFace == 1 && d.currentFace == 1) {
                        xAdjustment = 1;
                    } else if (d.originalFace == 2 && d.currentFace == 2) {
                        xAdjustment = -1;
                    } else if (d.originalFace == 3 && d.currentFace == 3) {
                        xAdjustment = -1;
                    }
                }
            }

// keep d synced to real in-region face

        int oldId = id, oldX = x, oldY = y, oldZ = z, oldFace = face;
// only bail if we're at original position and we don't know how to move it
        boolean atOriginal = (d.doorX == d.originalX && d.doorY == d.originalY);
        if (atOriginal && xAdjustment == 0 && yAdjustment == 0) return false;

// REMOVE old door properly (walk + projectile)
        region.removeObject(oldId, oldX, oldY, oldZ, type, oldFace);
        region.removeWorldObject(wo.toGlobalObject()); // safest removal

        Server.getGlobalObjects().updateObject(
                new GlobalObject(oldId, oldX, oldY, oldZ, oldFace, type),
                -1
        );
            // --- now mutate door position + id like you already do ---
            if (d.doorX == d.originalX && d.doorY == d.originalY) {
                d.doorX += xAdjustment;
                d.doorY += yAdjustment;
            } else {
                d.doorX = d.originalX;
                d.doorY = d.originalY;
            }

            if (d.doorId == d.originalId) {
                d.doorId += (d.open == 0 ? 1 : -1);
            } else {
                d.doorId += (d.open == 0 ? -1 : 1);
            }

        int newFace = getNextFace(d);
        int newId = d.doorId;
        int newX = d.doorX;
        int newY = d.doorY;
        int newZ = d.doorZ;

// ADD new door properly (walk + projectile)
        var newRegion = RegionProvider.getGlobal().get(newX, newY);
        newRegion.clip(newId, newX, newY, newZ, type, newFace);
        newRegion.addWorldObject(newId, newX, newY, newZ, type, newFace);

        Server.getGlobalObjects().updateObject(
                new GlobalObject(newId, newX, newY, newZ, newFace, type),
                newId
        );

        return true;
        }
    private void clearDoorWalkClipType0(int x, int y, int z, int face) {
        // Clear the tile the object sits on
        RegionProvider.getGlobal().get(x, y).setClipToZero(x, y, z);

        // Clear the “adjacent” tile that forms the wall/door barrier (type 0 rules)
        int ax = x, ay = y;
        switch (face & 3) {
            case 0 -> ax = x - 1;
            case 1 -> ay = y + 1;
            case 2 -> ax = x + 1;
            case 3 -> ay = y - 1;
        }
        RegionProvider.getGlobal().get(ax, ay).setClipToZero(ax, ay, z);
    }
    private int getNextFace(Doors d) {
        int f = d.originalFace;
        //  System.out.println("d.origin: "+d.originalFace+" and cu: "+d.currentFace);
        if (d.type == 0) {
            if (d.open == 0) {
                if (d.originalFace == 0 && d.currentFace == 0) {
                    f = 1;
                } else if (d.originalFace == 1 && d.currentFace == 1) {
                    f = 2;
                } else if (d.originalFace == 2 && d.currentFace == 2) {
                    f = 3;
                } else if (d.originalFace == 3 && d.currentFace == 3) {
                    f = 0;
                } else if (d.originalFace != d.currentFace){
                    f = d.originalFace;
                }
            } else if (d.open == 1) {
                if (d.originalFace == 0 && d.currentFace == 0) {
                    f = 3;
                } else if (d.originalFace == 1 && d.currentFace == 1) {
                    f = 0;
                } else if (d.originalFace == 2 && d.currentFace == 2) {
                    f = 1;
                } else if (d.originalFace == 3 && d.currentFace == 3) {
                    f = 2;
                } else if (d.originalFace != d.currentFace){
                    f = d.originalFace;
                }
            }
        } else if (d.type == 9) {
            if (d.open == 0) {
                if (d.originalFace == 0 && d.currentFace == 0) {
                    f = 3;
                } else if (d.originalFace == 1 && d.currentFace == 1) {
                    f = 2;
                } else if (d.originalFace == 2 && d.currentFace == 2) {
                    f = 1;
                } else if (d.originalFace == 3 && d.currentFace == 3) {
                    f = 0;
                } else if (d.originalFace != d.currentFace){
                    f = d.originalFace;
                }
            } else if (d.open == 1) {
                if (d.originalFace == 0 && d.currentFace == 0) {
                    f = 3;
                } else if (d.originalFace == 1 && d.currentFace == 1) {
                    f = 0;
                } else if (d.originalFace == 2 && d.currentFace == 2) {
                    f = 1;
                } else if (d.originalFace == 3 && d.currentFace == 3) {
                    f = 2;
                } else if (d.originalFace != d.currentFace){
                    f = d.originalFace;
                }
            }
        }
        d.currentFace = f;
        //  System.out.println("new face: "+f);
        return f;
    }


    public void load() {

        long start = System.currentTimeMillis();
        try {
            singleton.processLineByLine();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        System.out.println("Loaded "+ doors.size() +" doors in "+ (System.currentTimeMillis() - start) +"ms.");
    }

    public final void processLineByLine() throws FileNotFoundException {
        Scanner scanner = new Scanner(new FileReader(doorFile));
        try {
            while(scanner.hasNextLine()) {
                processLine(scanner.nextLine());
            }
        } finally {
            scanner.close();
        }
    }
    public final void processLineByLine_toload() throws FileNotFoundException {
        Scanner scanner = new Scanner(new FileReader(doorFile));
        try {
            while(scanner.hasNextLine()) {
                loadalldoors(scanner.nextLine());
            }
            // System.out.println("loaded doors!");
        } finally {
            scanner.close();
        }
    }

    protected void processLine(String line){
        Scanner scanner = new Scanner(line);
        scanner.useDelimiter(" ");
        try {
            while(scanner.hasNextLine()) {
                int id = Integer.parseInt(scanner.next());
                int x = Integer.parseInt(scanner.next());
                int y = Integer.parseInt(scanner.next());
                int f = Integer.parseInt(scanner.next());
                int z = Integer.parseInt(scanner.next());
                int t = Integer.parseInt(scanner.next());
                doors.add(new Doors(id,x,y,z,f,t,alreadyOpen(id)?1:0));//a door that starts as open is 1
            }
        } finally {
            scanner.close();
        }
    }
    public void loadalldoors(String line){
        Scanner scanner = new Scanner(line);
        scanner.useDelimiter(" ");
        try {
            while(scanner.hasNextLine()) {
                int id = Integer.parseInt(scanner.next());
                int x = Integer.parseInt(scanner.next());
                int y = Integer.parseInt(scanner.next());
                int f = Integer.parseInt(scanner.next());
                int z = Integer.parseInt(scanner.next());
                int t = Integer.parseInt(scanner.next());
                //hmm ok so were adding all the doors as globalobject? ya dont need to lmfao
              //  Server.getGlobalObjects().add(new GlobalObject(id,x,y,z,f,t));//thats why theres a curtain lmao


            }
        } finally {
            scanner.close();
        }
    }

    private boolean alreadyOpen(int id) {
        for (int i = 0; i < openDoors.length; i++) {
            if (openDoors[i] == id) {
                return true;
            }
        }
        return false;
    }

    private int doorId;
    private int originalId;
    private int doorX;
    private int doorY;
    private int originalX;
    private int originalY;
    private int doorZ;
    private int originalFace;
    private int currentFace;
    private int type;
    private int open;

    private static int[] openDoors = {
            1504, 1514, 1517, 1520, 1531,
            1534, 1536, 1541, 2033, 2035, 2037, 2998,
            3271, 4468, 4697, 6101,6103,
            6105, 6107, 6109, 6111, 6113,
            6115, 6976, 6978, 8696, 8819,
            10261, 10263,10265,11708,11710,
            11712,11715,11994,12445, 13002,	11774,
    };

}
