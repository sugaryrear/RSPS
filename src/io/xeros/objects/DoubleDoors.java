package io.xeros.objects;


import io.xeros.Server;
import io.xeros.model.collisionmap.RegionProvider;
import io.xeros.model.world.objects.GlobalObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class DoubleDoors {

    private static DoubleDoors singleton = null;

    private List<DoubleDoors> doors = new ArrayList<DoubleDoors>();

    private File doorFile;

    public static DoubleDoors getSingleton() {
        if (singleton == null) {
            singleton = new DoubleDoors("./etc/cfg/obj/doubledoors.txt");
        }
        return singleton;
    }

    private DoubleDoors(String file){
        doorFile = new File(file);
    }

    private DoubleDoors getDoor(int id, int x, int y, int z) {
        for (DoubleDoors d : doors) {
            if (d.doorId == id) {
                if (d.x == x && d.y == y && d.z == z) {
                    return d;
                }
            }
        }
        return null;
    }

    public boolean handleDoor(int id, int x, int y, int z) {
        DoubleDoors doorClicked = getDoor(id, x, y, z);

        if (doorClicked == null) {
            return false;
        }
        //  if (doorClicked.doorId > 12000) {
        //  return true; //nearly all of these are not opened
        //  }
        if (doorClicked.open == 0) {
            if (doorClicked.originalFace == 0) {
                DoubleDoors lowerDoor = getDoor(id - 3, x, y -1, z);
                DoubleDoors upperDoor = getDoor(id + 3, x, y +1, z);
                if (lowerDoor != null) {
                    changeLeftDoor(lowerDoor);
                    changeRightDoor(doorClicked);
                } else if (upperDoor != null) {
                    changeLeftDoor(doorClicked);
                    changeRightDoor(upperDoor);
                }
            } else if (doorClicked.originalFace == 1) {
                DoubleDoors westDoor = getDoor(id - 3, x -1, y, z);
                DoubleDoors eastDoor = getDoor(id + 3, x +1, y, z);
                if (westDoor != null) {
                    changeLeftDoor(westDoor);
                    changeRightDoor(doorClicked);
                } else if (eastDoor != null) {
                    changeLeftDoor(doorClicked);
                    changeRightDoor(eastDoor);
                }

            } else if (doorClicked.originalFace == 2) {
                DoubleDoors lowerDoor = getDoor(id - 3, x, y +1, z);
                DoubleDoors upperDoor = getDoor(id + 3, x, y -1, z);
                if (lowerDoor != null) {
                    changeLeftDoor(lowerDoor);
                    changeRightDoor(doorClicked);
                } else if (upperDoor != null) {
                    changeLeftDoor(doorClicked);
                    changeRightDoor(upperDoor);
                }
            } else if (doorClicked.originalFace == 3) {
                DoubleDoors westDoor = getDoor(id + 3, x -1, y, z);
                DoubleDoors eastDoor = getDoor(id - 3, x +1, y, z);
                if (westDoor != null) {
                    changeLeftDoor(westDoor);
                    changeRightDoor(doorClicked);
                } else if (eastDoor != null) {
                    changeLeftDoor(doorClicked);
                    changeRightDoor(eastDoor);
                }
            }
        } else if (doorClicked.open == 1) {
            if (doorClicked.originalFace == 0) {
                DoubleDoors westDoor = getDoor(id - 3, x -1, y, z);
                DoubleDoors upperDoor = getDoor(id + 3, x +1, y, z);
                if (westDoor != null) {
                    changeLeftDoor(westDoor);
                    changeRightDoor(doorClicked);
                } else if (upperDoor != null) {
                    changeLeftDoor(doorClicked);
                    changeRightDoor(upperDoor);
                }
            } else if (doorClicked.originalFace == 1) {
                DoubleDoors northDoor = getDoor(id - 3, x, y + 1, z);
                DoubleDoors southDoor = getDoor(id + 3, x, y -1, z);
                if (northDoor != null) {
                    changeLeftDoor(northDoor);
                    changeRightDoor(doorClicked);
                } else if (southDoor != null) {
                    changeLeftDoor(doorClicked);
                    changeRightDoor(southDoor);
                }
            } else if (doorClicked.originalFace == 2) {
                DoubleDoors westDoor = getDoor(id - 3, x -1, y, z);
                DoubleDoors eastDoor = getDoor(id + 3, x, y -1, z);
                if (westDoor != null) {
                    changeLeftDoor(westDoor);
                    changeRightDoor(doorClicked);
                } else if (eastDoor != null) {
                    changeLeftDoor(doorClicked);
                    changeRightDoor(eastDoor);
                }
            } else if (doorClicked.originalFace == 3) {
                DoubleDoors northDoor = getDoor(id - 3, x, y + 1, z);
                DoubleDoors southDoor = getDoor(id + 3, x, y -1, z);
                if (northDoor != null) {
                    changeLeftDoor(northDoor);
                    changeRightDoor(doorClicked);
                } else if (southDoor != null) {
                    changeLeftDoor(doorClicked);
                    changeRightDoor(southDoor);
                }
            }
        }
        return true;
    }

    public void changeLeftDoor(DoubleDoors d) {

        // ---- sync to real object in region (CRITICAL) ----
        var region = RegionProvider.getGlobal().get(d.x, d.y);
        var woOpt = region.getWorldObject(d.doorId, d.x, d.y, d.z);
        int type = 0;
        if (woOpt.isPresent()) {
            type = woOpt.get().getType();
            d.currentFace = woOpt.get().getFace();
        }

        int xAdjustment = 0, yAdjustment = 0;

        if (d.open == 0) {
            if (d.originalFace == 0 && d.currentFace == 0) xAdjustment = -1;
            else if (d.originalFace == 1 && d.currentFace == 1) yAdjustment = 1;
            else if (d.originalFace == 2 && d.currentFace == 2) xAdjustment = 1;
            else if (d.originalFace == 3 && d.currentFace == 3) yAdjustment = -1;
        } else {
            if (d.originalFace == 0 && d.currentFace == 0) yAdjustment = -1;
            else if (d.originalFace == 1 && d.currentFace == 1) xAdjustment = -1;
            else if (d.originalFace == 2 && d.currentFace == 2) xAdjustment = -1;
            else if (d.originalFace == 3 && d.currentFace == 3) xAdjustment = -1;
        }

        boolean atOriginal = (d.x == d.originalX && d.y == d.originalY);

// If we couldn't compute an "open" move, but we're NOT at original,
// that means we're currently in the rotated/open state -> CLOSE it.
        if (xAdjustment == 0 && yAdjustment == 0) {
            if (!atOriginal) {
                int oldId = d.doorId;
                int oldX = d.x, oldY = d.y, oldZ = d.z;
                int oldFace = d.currentFace;

                removeDoorProper(oldId, oldX, oldY, oldZ,  oldFace);

                // revert to original state
                d.x = d.originalX;
                d.y = d.originalY;
                d.doorId = d.originalId;
                d.currentFace = d.originalFace;

                spawnDoorProper(d.doorId, d.x, d.y, d.z, d.originalFace);
            }
            return;
        }

        // ---------- SNAPSHOT OLD STATE (PUTS HERE) ----------
        int oldId = d.doorId;
        int oldX = d.x, oldY = d.y, oldZ = d.z;
        int oldFace = d.currentFace;

        // remove old door ONCE (walk + projectile + click cache + persistent -1)
        removeDoorProper(oldId, oldX, oldY, oldZ,oldFace);

        // ---------- MUTATE ----------
        if (d.x == d.originalX && d.y == d.originalY) {
            d.x += xAdjustment;
            d.y += yAdjustment;
        } else {
            d.x = d.originalX;
            d.y = d.originalY;
        }

        if (d.doorId == d.originalId) {
            d.doorId += (d.open == 0 ? 1 : -1);
        } else {
            d.doorId = d.originalId;
        }

        // new face (also updates d.currentFace)
        int newFace = getNextLeftFace(d);

        // spawn new door properly (persistent + correct clipping)
        spawnDoorProper(d.doorId, d.x, d.y, d.z, newFace);
    }

    private int getNextLeftFace(DoubleDoors d) {
        int f = d.originalFace;

        if (d.open == 0) {
            if (d.originalFace == 0 && d.currentFace == 0) {
                f = 3;
            } else if (d.originalFace == 1 && d.currentFace == 1) {
                f = 0;
            } else if (d.originalFace == 2 && d.currentFace == 2) {
                f = 1;
            } else if (d.originalFace == 3 && d.currentFace == 3) {
                f = 0;
            } else if (d.originalFace != d.currentFace){
                f = d.originalFace;
            }
        } else if (d.open == 1) {
            if (d.originalFace == 0 && d.currentFace == 0) {
                f = 1;
            } else if (d.originalFace == 1 && d.currentFace == 1) {
                f = 2;
            } else if (d.originalFace == 2 && d.currentFace == 2) {
                f = 1;
            } else if (d.originalFace == 3 && d.currentFace == 3) {
                f = 2;
            } else if (d.originalFace != d.currentFace){
                f = d.originalFace;
            }
        }
        d.currentFace = f;
        return f;
    }
    public void changeRightDoor(DoubleDoors d) {

        // sync to real object
        var region = RegionProvider.getGlobal().get(d.x, d.y);
        var woOpt = region.getWorldObject(d.doorId, d.x, d.y, d.z);
        int type = 0;
        if (woOpt.isPresent()) {
            type = woOpt.get().getType();
            d.currentFace = woOpt.get().getFace();
        }

        int xAdjustment = 0, yAdjustment = 0;

        if (d.open == 0) {
            if (d.originalFace == 0 && d.currentFace == 0) xAdjustment = -1;
            else if (d.originalFace == 1 && d.currentFace == 1) yAdjustment = 1;
            else if (d.originalFace == 2 && d.currentFace == 2) xAdjustment = 1;
            else if (d.originalFace == 3 && d.currentFace == 3) yAdjustment = -1;
        } else {
            if (d.originalFace == 0 && d.currentFace == 0) xAdjustment = 1;
            else if (d.originalFace == 1 && d.currentFace == 1) xAdjustment = -1;
            else if (d.originalFace == 2 && d.currentFace == 2) yAdjustment = -1;
            else if (d.originalFace == 3 && d.currentFace == 3) xAdjustment = -1;
        }

        boolean atOriginal = (d.x == d.originalX && d.y == d.originalY);

        if (xAdjustment == 0 && yAdjustment == 0) {
            if (!atOriginal) {
                int oldId = d.doorId;
                int oldX = d.x, oldY = d.y, oldZ = d.z;
                int oldFace = d.currentFace;

                removeDoorProper(oldId, oldX, oldY, oldZ, oldFace);

                d.x = d.originalX;
                d.y = d.originalY;
                d.doorId = d.originalId;
                d.currentFace = d.originalFace;

                spawnDoorProper(d.doorId, d.x, d.y, d.z, d.originalFace);
            }
            return;
        }

        // snapshot BEFORE getNextRightFace()
        int oldId = d.doorId;
        int oldX = d.x, oldY = d.y, oldZ = d.z;
        int oldFace = d.currentFace;

        removeDoorProper(oldId, oldX, oldY, oldZ, oldFace);

        // mutate
        if (d.x == d.originalX && d.y == d.originalY) {
            d.x += xAdjustment;
            d.y += yAdjustment;
        } else {
            d.x = d.originalX;
            d.y = d.originalY;
        }

        if (d.doorId == d.originalId) {
            d.doorId += (d.open == 0 ? 1 : -1);
        } else {
            d.doorId = d.originalId;
        }

        int newFace = getNextRightFace(d);
        spawnDoorProper(d.doorId, d.x, d.y, d.z,newFace);
    }
    private static final int DOOR_TYPE = 0;

    private void removeDoorProper(int id, int x, int y, int z, int face) {
        var region = RegionProvider.getGlobal().get(x, y);

        // Global removal already subtracts clipping for a previously swung leaf.
        var globalObjects = Server.getGlobalObjects();
        if (globalObjects.exists(id, x, y, z, null)) {
            globalObjects.remove(id, x, y, z);
        } else {
            region.removeObject(id, x, y, z, DOOR_TYPE, face);
        }
        clearResidualDoorClip(x, y, z, face);

        // remove click-cache entry if it exists
        region.removeWorldObject(new GlobalObject(id, x, y, z, face, DOOR_TYPE));

        // IMPORTANT: remove stale globals at this tile (prevents stacking/duplicates)
        globalObjects.remove(-1, x, y, z);

        // IMPORTANT: persist "empty override" across region reloads
        globalObjects.add(new GlobalObject(-1, x, y, z, face, DOOR_TYPE, -1));
    }

    // Dynamic double doors can leave a type-0 wall bit behind after repeated toggles.
    // Clear any remaining walk clip for the face we just removed before the new state spawns.
    private void clearResidualDoorClip(int x, int y, int z, int face) {
        switch (face & 3) {
            case 0 -> {
                clearClipBit(x, y, z, 128);
                clearClipBit(x, y, z, 65536);
                clearClipBit(x - 1, y, z, 8);
                clearClipBit(x - 1, y, z, 4096);
            }
            case 1 -> {
                clearClipBit(x, y, z, 2);
                clearClipBit(x, y, z, 1024);
                clearClipBit(x, y + 1, z, 32);
                clearClipBit(x, y + 1, z, 16384);
            }
            case 2 -> {
                clearClipBit(x, y, z, 8);
                clearClipBit(x, y, z, 4096);
                clearClipBit(x + 1, y, z, 128);
                clearClipBit(x + 1, y, z, 65536);
            }
            case 3 -> {
                clearClipBit(x, y, z, 32);
                clearClipBit(x, y, z, 16384);
                clearClipBit(x, y - 1, z, 2);
                clearClipBit(x, y - 1, z, 1024);
            }
        }
    }

    private void clearClipBit(int x, int y, int z, int mask) {
        var region = RegionProvider.getGlobal().get(x, y);
        if ((region.getClip(x, y, z) & mask) != 0) {
            region.removeClip(x, y, z, -mask);
        }
    }

    private void spawnDoorProper(int id, int x, int y, int z, int face) {
        // clear any stale override at destination
        Server.getGlobalObjects().remove(-1, x, y, z);

        // clear any stale door state at destination
        Server.getGlobalObjects().remove(id, x, y, z);

        // persist door across region reloads
        Server.getGlobalObjects().add(new GlobalObject(id, x, y, z, face, DOOR_TYPE, -1));
    }
    private int getNextRightFace(DoubleDoors d) {
        int f = d.originalFace;

        if (d.open == 0) {
            if (d.originalFace == 0 && d.currentFace == 0) {
                f = 1;
            } else if (d.originalFace == 1 && d.currentFace == 1) {
                f = 2;
            } else if (d.originalFace == 2 && d.currentFace == 2) {
                f = 3;
            } else if (d.originalFace == 3 && d.currentFace == 3) {
                f = 2;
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
        d.currentFace = f;
        return f;
    }

    private int doorId;
    private int originalId;
    private int open;
    private int x;
    private int y;
    private int z;
    private int originalX;
    private int originalY;
    private int currentFace;
    private int originalFace;

    public DoubleDoors(int id, int x, int y, int z, int f, int open) {
        this.doorId = id;
        this.originalId = id;
        this.open = open;
        this.x = x;
        this.originalX = x;
        this.y = y;
        this.z = z;
        this.originalY = y;
        this.currentFace = f;
        this.originalFace = f;
    }

    public boolean isOpenDoor(int id){
        for (int i = 0; i < openDoors.length; i++) {
            if (id == openDoors[i] || id + 3 == openDoors[i]) {
                return true;
            }
        }
        return false;
    }

    //Have not found any others yet. Maybe only 1 type of double
    //doors exist to operate.
    private static int[] openDoors = {
            1520, 1517,
    };

    public void load() {
        long start = System.currentTimeMillis();
        try {
            singleton.processLineByLine();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        System.out.println("Loaded "+ doors.size() +" Double doors in "+ (System.currentTimeMillis() - start) +"ms.");
    }

    private final void processLineByLine() throws FileNotFoundException {
        Scanner scanner = new Scanner(new FileReader(doorFile));
        try {
            while(scanner.hasNextLine()) {
                processLine(scanner.nextLine());
            }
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
                doors.add(new DoubleDoors(id, x, y, z, f, isOpenDoor(id) ? 1 : 0));
            }
        } finally {
            scanner.close();
        }
    }
}
