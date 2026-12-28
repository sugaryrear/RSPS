package io.xeros.model.collisionmap;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.model.collisionmap.doors.Location;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Color;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.zip.GZIPInputStream;

public class Region {
//https://osrs.world/?cx=3251.88&cy=26&cz=3202.60&p=-252&y=1778&cache=osrs-221_2024-05-15&v=1 amazing map of osrs where ALL npc spawns are
    public List<Player> playersInRegion = new ArrayList<>();

    private static final java.util.logging.Logger log = java.util.logging.Logger.getLogger(Region.class.getName());
    private static final String CUSTOM_MAPS_DIR = io.xeros.MapRelease242.directory().resolve("custom_maps") + "/";
    private final int id;
    private int[][][] clips = new int[4][][];
    private int[][][] shootable = new int[4][][];
    private final boolean members;
    private final ArrayList<WorldObject> worldObjects = new ArrayList<>();
    // Raw cache placements and flags for chunk construction, before the map's
    // original bridge flags shift the objects to their effective world plane.
    private Int2ObjectOpenHashMap<List<WorldObject>> houseTemplateObjects;
    private int[][][] houseTemplateFlags;
    private final RegionProvider provider;
    private static int customMapFiles;
    private static int emptyObjectMapFiles;
    private static final ArrayList<Integer> missingObjectMapFiles = Lists.newArrayList();
    private static final ArrayList<Integer> missingLandscapeMapFiles = Lists.newArrayList();
    public List<WorldObject> getWorldObjectsIn(int minX, int minY, int sizeX, int sizeY, int height) {
        return objectsIn(worldObjects, minX, minY, sizeX, sizeY, height);
    }

    public List<WorldObject> getHouseTemplateObjects(int x, int y, int plane) {
        return houseTemplateObjects == null ? List.of()
                : houseTemplateObjects.getOrDefault(templateChunkKey(x, y, plane), List.of());
    }

    private static int templateChunkKey(int x, int y, int plane) {
        return (plane << 6) | (((x >> 3) & 7) << 3) | ((y >> 3) & 7);
    }

    public int getHouseTemplateFlags(int x, int y, int plane) {
        return houseTemplateFlags == null ? 0 : houseTemplateFlags[plane][x & 63][y & 63];
    }

    private static List<WorldObject> objectsIn(List<WorldObject> objects, int minX, int minY, int sizeX, int sizeY, int height) {
        int z = height % 4;
        List<WorldObject> out = new ArrayList<>();
        for (WorldObject o : objects) {
            if (o.height != z) continue;
            if (o.x < minX || o.x >= minX + sizeX) continue;
            if (o.y < minY || o.y >= minY + sizeY) continue;
            out.add(o);
        }
        return out;
    }
    /**
     * The map with all of our regions.
     */
    public static Int2ObjectOpenHashMap<RegionData> regions = new Int2ObjectOpenHashMap<>();
    public static final Map<Integer, String> REGION_NAMES = createRegionNames();

    private static File getMapDataFile(String relativePath) {
        String mapDataDirectory = Configuration.LOAD_MAPS_FROM_OUTSIDE_FILE
                ? Configuration.OUTSIDE_MAP_DUMP_DIRECTORY
                : io.xeros.MapRelease242.directory().toString();
        return new File(mapDataDirectory, relativePath);
    }

    private static Map<Integer, String> createRegionNames() {
        Map<Integer, String> names = new HashMap<>();
        names.put(10549, "Ranging Guild");
        names.put(11837, "Wilderness Agility Course");
        names.put(10042, "Waterbirth Island");
        names.put(10553, "Rellekka");
        names.put(11925, "Asgarnian Ice Dungeon");
        names.put(13623, "Slayer Tower");
        names.put(10806, "Catherby");
        names.put(11573, "Taverly");
        names.put(11573, "Taverly");
        names.put(11578, "God Wars Dungeon");
        names.put(14135, "Fenkenstrain's Castle");
        names.put(6223, "Lithkren Vault");
        names.put(10057, "Mage Bank");
        names.put(11319, "Warrior's Guild");
        names.put(13363, "Mage Training Arena");
        names.put(9808, "TzHaar City");
        names.put(13972, "Kalphite Lair");
        names.put(5179, "Mount Karuulm");
        names.put(13362, "Duel Arena");
        names.put(8508, "Lunar Isle");
        names.put(6993, "Mole Lair");
        names.put(11828, "Falador");
        names.put(12954, "Varrock Sewers");
        names.put(12853, "Varrock");
        names.put(13106, "Al Kharid");
        names.put(11062, "Camelot");
        names.put(11057, "Brimhaven");
        names.put(11317, "Catherby");
        names.put(10547, "Ardougne");
        names.put(12694, "H.A.M. Hideout");
        names.put(9033, "King Black Dragon Lair");
        names.put(10288, "Yanille");
        names.put(12600, "Ferox Enclave");
        names.put(13099, "Sophanem");
        names.put(13358, "Pollnivneach");
        names.put(12342, "Edgeville");
        names.put(11051, "Ape Atoll");
        names.put(12895, "Priffdinas");
        names.put(12082, "Port Sarim");
        names.put(13613, "Nardah");
        names.put(9797, "Zanaris");
        names.put(12341, "Barbarian Village");
        names.put(14646, "Port Phasmatys");
        names.put(11310, "Shilo Village");
        names.put(13878, "Canifis");
        names.put(14131, "Barrows");
        names.put(9023, "Ungael");
        names.put(9619, "Smoke Devil Dungeon");
        names.put(9116, "Kraken Cove");
        names.put(13727, "Silk Chasm");
        names.put(13473, "Callisto's Den");
        names.put(12441, "Obor's Lair");
        names.put(12955, "Bryophyta's Lair");
        names.put(10537, "Void Knight Outpost");
        names.put(12946, "Smoke Dungeon");
        names.put(14389, "Darkmeyer");
        names.put(13354, "Jaltevas Pyramid");
        names.put(9781, "Tree Gnome Stronghold");
        names.put(9807, "Mor Ui Rek");
        names.put(13622, "Morytania");
        return Collections.unmodifiableMap(names);
    }

    public static String getRegionName(int regionId) {
        return REGION_NAMES.getOrDefault(regionId, "region " + regionId);
    }

    public static boolean discover(Player player, int regionId) {
        if (!REGION_NAMES.containsKey(regionId)) {
            return false;
        }

        if (!player.getDiscoveredRegions().add(regionId)) {
            return false;
        }

        player.sendMessage("You have unlocked " + Color.DARK_GREEN.wrap(getRegionName(regionId)) + "!");
        return true;
    }

    public static boolean discover(Player player, int x, int y) {
        return discover(player, getRegion(x, y));
    }

    public Region(RegionProvider provider, int id, boolean members) {
        this.id = id;
        this.members = members;
        this.provider = provider;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + id;
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;
        Region other = (Region) obj;
        return id == other.id;
    }

    public Region clone(RegionProvider provider) {
        Region region = new Region(provider, id, false);
        region.clips = clone(clips);
        region.shootable = clone(shootable);
        region.worldObjects.addAll(worldObjects);
        Preconditions.checkState(region.equals(this));
        return region;
    }

    private int[][][] clone(int[][][] array) {
        int[][][] clone = new int[array.length][][];
        for (int z = 0; z < array.length; z++) {
            if (array[z] != null) {
                clone[z] = new int[array[z].length][];
                for (int x = 0; x < array[z].length; x++) {
                    clone[z][x] = new int[array[z][z].length];
                    for (int y = 0; y < array[z][x].length; y++) {
                        clone[z][x][y] = array[z][x][y];
                        if (provider.isOccupiedByFullBlockNpc(x, y, z))
                            clone[z][x][y] -= RegionProvider.FULL_NPC_TILE_FLAG;
                        if (provider.isOccupiedByNpc(x, y, z))
                            clone[z][x][y] -= RegionProvider.NPC_TILE_FLAG;
                    }
                }
            }
        }
        return clone;
    }

    public int[][][] getClips() {
        return clips;
    }

    /**
     * Determines if an object is real or not. If the Collection of regions and real objects contains the properties passed in the parameters then the object will be determined
     * real
     *
     * @param id     the id of the object
     * @param x      the x coordinate of the object
     * @param y      the y coordinate of the object
     * @param height the height of the object
     * @return
     */
    public boolean isWorldObject(int id, int x, int y, int height) {
        int z = height % 4;
        return worldObjects.stream().anyMatch(object -> object.id == id && object.x == x && object.y == y && object.height == z);
    }

    public Optional<WorldObject> getWorldObject(int id, int x, int y, int height) {
        final int z = height % 4;
        return worldObjects.stream().filter(object -> object.id == id && object.x == x && object.y == y && object.height == z).findFirst();
    }

    /**
     * Adds a {@link WorldObject} to the {@link WorldObject} map based on the x, y, height, and identification of the object.
     *
     * @param id     the id of the object
     * @param x      the x position of the object
     * @param y      the y position of the objec
     *               t
     * @param height the height of the object
     */
    public void addWorldObject(int id, int x, int y, int height, int type, int face) {
        int z = height % 4;
        worldObjects.add(new WorldObject(id, x, y, z, type, face));
    }


    /**
     * A convenience method so you know what is occuring at a specific tile
     *
     *
     */
    public void dumpTile(int x, int y, int height) {
        int z = height % 4;
        worldObjects.stream()
                .filter(o -> o.x == x && o.y == y && o.height == z)
                .forEach(o -> System.out.println("TILE " + x + "," + y + "," + z +
                        " -> id=" + o.id + " type=" + o.type + " face=" + o.face));
    }
    public void addWorldObject(GlobalObject object) {
        addWorldObject(object.getObjectId(), object.getX(), object.getY(), object.getHeight(), object.getType(), object.getFace());
    }
    public void addWorldObject(WorldObject object) {
        addWorldObject(object.getId(), object.getX(), object.getY(), object.getHeight(), object.getType(), object.getFace());
    }
    public void removeWorldObject(GlobalObject object) {
        worldObjects.removeIf(object::samePositionAndType);
    }

    public void removeWorldObject(WorldObject object) {
        worldObjects.remove(new WorldObject(object.id, object.x, object.y, object.height % 4, object.type, object.face));
    }

    private void addProjectileClip(int x, int y, int height, int shift) {
        height = height % 4;
        int regionAbsX = (id >> 8) * 64;
        int regionAbsY = (id & 255) * 64;
        if (shootable[height] == null) {
            shootable[height] = new int[64][64];
        }
        shootable[height][x - regionAbsX][y - regionAbsY] |= shift;
    }

    private void removeProjectileClip(int x, int y, int height, int shift) {
        height = height % 4;
        int regionAbsX = (id >> 8) * 64;
        int regionAbsY = (id & 255) * 64;
        if (shootable[height] == null) {
            shootable[height] = new int[64][64];
        }
        shootable[height][x - regionAbsX][y - regionAbsY] += shift;
    }

    public void addClip(int x, int y, int height, int shift) {
        height = height % 4;
        int regionAbsX = (id >> 8) * 64;
        int regionAbsY = (id & 255) * 64;
        if (clips[height] == null) {
            clips[height] = new int[64][64];
        }

        clips[height][x - regionAbsX][y - regionAbsY] |= shift;
    }
    /** Clears entity + projectile clipping in a rectangular boundary at the given plane. */
    public static void clearClip(Boundary boundary, int height) {
        int z = height % 4;
        for (int x = boundary.getMinimumX(); x <= boundary.getMaximumX(); x++) {
            for (int y = boundary.getMinimumY(); y <= boundary.getMaximumY(); y++) {
                Region r = RegionProvider.getGlobal().get(x, y);
                r.setClipToZero(x, y, z);                              // entity clipping
                // if you also want projectiles cleared:
                // r.removeProjectileClip(x, y, z, ...);   // only if you have a clear version
            }
        }
    }
    public void removeClip(int x, int y, int height, int shift) {
        height = height % 4;
        int regionAbsX = (id >> 8) * 64;
        int regionAbsY = (id & 255) * 64;
        if (clips[height] == null) {
            clips[height] = new int[64][64];
        }
        clips[height][x - regionAbsX][y - regionAbsY] += shift;
        if (clips[height][x - regionAbsX][y - regionAbsY] < 0) clips[height][x - regionAbsX][y - regionAbsY] = 0;
    }

    public void setClipToZero(int x, int y, int height) {
        height = height % 4;
        int regionAbsX = (id >> 8) * 64;
        int regionAbsY = (id & 255) * 64;
        if (clips[height] == null) {
            clips[height] = new int[64][64];
        }
        clips[height][x - regionAbsX][y - regionAbsY] = 0;
    }

    public void setTileUnwalkable(int x, int y, int height) {
        addClipping(x, y, height, 2097152);
    }

    public void setTileWalkable(int x, int y, int height) {
        addClipping(x, y, height, -2097152);
    }

    public int getClip(int x, int y, int height) {
        height = height % 4;
        int regionAbsX = (id >> 8) * 64;
        int regionAbsY = (id & 255) * 64;
        try {
            if (clips[height] == null) {
                return 0;
            }
            return clips[height][x - regionAbsX][y - regionAbsY];
        } catch (ArrayIndexOutOfBoundsException e) {
            return 0;
        }
    }

    public int getProjectileClip(int x, int y, int height) {
        if (height > 3) height = height % 4;
        int regionAbsX = (id >> 8) * 64;
        int regionAbsY = (id & 255) * 64;
        if (shootable[height] == null) {
            return 0;
        }
        return shootable[height][x - regionAbsX][y - regionAbsY];
    }

    public void copyClippingFrom(Region source, int sourceX, int sourceY, int sourceHeight,
                                 int targetX, int targetY, int targetHeight) {
        int clipping = source.getClip(sourceX, sourceY, sourceHeight);
        if (clipping != 0) {
            addClipping(targetX, targetY, targetHeight, clipping);
        }
        int projectileClipping = source.getProjectileClip(sourceX, sourceY, sourceHeight);
        if (projectileClipping != 0) {
            addProjectileClipping(targetX, targetY, targetHeight, projectileClipping);
        }
    }

    public void removeObject(int objectId, int x, int y, int height, int type, int direction) {
        ObjectDef def = ObjectDef.getObjectDef(objectId);
        if (def == null) {
            return;
        }
        int xLength;
        int yLength;
        if (direction != 1 && direction != 3) {
            xLength = def.xLength();
            yLength = def.yLength();
        } else {
            xLength = def.yLength();
            yLength = def.xLength();
        }
        if (type == 22) {
            if (def.aBoolean767() && def.hasActions()) {
                addClipping(x, y, height, -2097152);
                if (def.aBoolean757) {
                    addProjectileClipping(x, y, height, -2097152);
                }
            }
        } else if (type >= 9) {
            if (def.aBoolean767()) {
                removeClippingForSolidObject(x, y, height, xLength, yLength, false);
                if (def.aBoolean757) {
                    removeProjectileClippingForSolidObject(x, y, height, xLength, yLength, true);
                }
            }
        } else if (type >= 0 && type <= 3) {
            if (def.aBoolean767()) {
                setClippingForVariableObject(x, y, height, type, direction, def.solid(), true);
                if (def.aBoolean757) {
                    setProjectileClippingForVariableObject(x, y, height, type, direction, def.solid(), true);
                }
            }
        }
    }


    public void clip(int objectId, int x, int y, int height, int type, int direction) {
        ObjectDef def = ObjectDef.getObjectDef(objectId);
        if (def == null) return;
        int xLength, yLength;
        if (direction == 1 || direction == 3) {
            xLength = def.yLength;
            yLength = def.xLength;
        } else {
            xLength = def.xLength;
            yLength = def.yLength;
        }
        if (type == 22) {
            if (def.hasActions() && def.aBoolean767()) {
                addClipping(x, y, height, 2097152);
                if (def.aBoolean757) {
                    addClipping(x, y, height, 2097152);
                }
            }
        } else if (type >= 9) {
            if (def.aBoolean767) {
                addClipping(x, y, height, xLength, yLength, def.aBoolean757, false);
                if (def.aBoolean757) addClipping(x, y, height, xLength, yLength, true, true);
            }
        } else if (type >= 0 && type <= 3) {
            if (def.aBoolean767) {
                addVariableClipping(x, y, height, type, direction, def.aBoolean757, false);
                if (def.aBoolean757) addVariableClipping(x, y, height, type, direction, true, true);
            }
        }
    }

    public void addObject(int objectId, int x, int y, int height, int type, int direction) {
        ObjectDef def = ObjectDef.getObjectDef(objectId);
        if (def != null) {
            int xLength;
            int yLength;
            if (direction != 1 && direction != 3) {
                xLength = def.xLength();
                yLength = def.yLength();
            } else {
                xLength = def.yLength();
                yLength = def.xLength();
            }
            if (objectId == 29165) {
                return; // Idk why this is popping up in edgeville? Mounted coins.
            }
            if (type == 22) {
                if (def.hasActions() && def.aBoolean767()) {
                    addClipping(x, y, height, 2097152);
                    if (def.aBoolean757) {
                        addProjectileClipping(x, y, height, 2097152);
                    }
                }
            } else if (type >= 9) {
                if (def.aBoolean767()) {
                    addClippingForSolidObject(x, y, height, xLength, yLength, def.solid());
                    if (def.aBoolean757) {
                        addProjectileClippingForSolidObject(x, y, height, xLength, yLength, true);
                    }
                }
            } else if (type >= 0 && type <= 3) {
                if (def.aBoolean767()) {
                    setClippingForVariableObject(x, y, height, type, direction, def.solid(), false);
                    if (def.aBoolean757) {
                        setProjectileClippingForVariableObject(x, y, height, type, direction, def.solid(), false);
                    }
                }
            }
        }
    }

    public int[] getNextStep(int baseX, int baseY, int toX, int toY, int height, int xLength, int yLength) {
        int moveX = 0;
        int moveY = 0;
        if (baseX - toX > 0) {
            moveX--;
        } else if (baseX - toX < 0) {
            moveX++;
        }
        if (baseY - toY > 0) {
            moveY--;
        } else if (baseY - toY < 0) {
            moveY++;
        }
        if (canMove(baseX, baseY, baseX + moveX, baseY + moveY, height, xLength, yLength)) {
            return new int[]{baseX + moveX, baseY + moveY};
        } else if (moveX != 0 && canMove(baseX, baseY, baseX + moveX, baseY, height, xLength, yLength)) {
            return new int[]{baseX + moveX, baseY};
        } else if (moveY != 0 && canMove(baseX, baseY, baseX, baseY + moveY, height, xLength, yLength)) {
            return new int[]{baseX, baseY + moveY};
        }
        return new int[]{baseX, baseY};
    }

    public boolean canMove(int startX, int startY, int endX, int endY, int height, int xLength, int yLength) {
        int diffX = endX - startX;
        int diffY = endY - startY;
        int max = Math.max(Math.abs(diffX), Math.abs(diffY));
        for (int ii = 0; ii < max; ii++) {
            int currentX = endX - diffX;
            int currentY = endY - diffY;
            for (int i = 0; i < xLength; i++) {
                for (int i2 = 0; i2 < yLength; i2++) {
                    if (diffX < 0 && diffY < 0) {
                        if ((provider.getClipping(currentX + i - 1, currentY + i2 - 1, height) & 19398926) != 0 || (provider.getClipping(currentX + i - 1, currentY + i2, height) & 19398920) != 0 || (provider.getClipping(currentX + i, currentY + i2 - 1, height) & 19398914) != 0) {
                            return false;
                        }
                    } else if (diffX > 0 && diffY > 0) {
                        if ((provider.getClipping(currentX + i + 1, currentY + i2 + 1, height) & 19399136) != 0 || (provider.getClipping(currentX + i + 1, currentY + i2, height) & 19399040) != 0 || (provider.getClipping(currentX + i, currentY + i2 + 1, height) & 19398944) != 0) {
                            return false;
                        }
                    } else if (diffX < 0 && diffY > 0) {
                        if ((provider.getClipping(currentX + i - 1, currentY + i2 + 1, height) & 19398968) != 0 || (provider.getClipping(currentX + i - 1, currentY + i2, height) & 19398920) != 0 || (provider.getClipping(currentX + i, currentY + i2 + 1, height) & 19398944) != 0) {
                            return false;
                        }
                    } else if (diffX > 0 && diffY < 0) {
                        if ((provider.getClipping(currentX + i + 1, currentY + i2 - 1, height) & 19399043) != 0 || (provider.getClipping(currentX + i + 1, currentY + i2, height) & 19399040) != 0 || (provider.getClipping(currentX + i, currentY + i2 - 1, height) & 19398914) != 0) {
                            return false;
                        }
                    } else if (diffX > 0 && diffY == 0) {
                        if ((provider.getClipping(currentX + i + 1, currentY + i2, height) & 19399040) != 0) {
                            return false;
                        }
                    } else if (diffX < 0 && diffY == 0) {
                        if ((provider.getClipping(currentX + i - 1, currentY + i2, height) & 19398920) != 0) {
                            return false;
                        }
                    } else if (diffX == 0 && diffY > 0) {
                        if ((provider.getClipping(currentX + i, currentY + i2 + 1, height) & 19398944) != 0) {
                            return false;
                        }
                    } else if (diffX == 0 && diffY < 0) {
                        if ((provider.getClipping(currentX + i, currentY + i2 - 1, height) & 19398914) != 0) {
                            return false;
                        }
                    }
                }
            }
            if (diffX < 0) {
                diffX++;
            } else if (diffX > 0) {
                diffX--;
            }
            if (diffY < 0) {
                diffY++;
            } else if (diffY > 0) {
                diffY--;
            }
        }
        return true;
    }

    public void addClipping(int x, int y, int z, int mask, boolean projectile) {
        Region region = provider.get(x, y);
        if (projectile) region.addProjectileClipping(x, y, z, mask);
        else region.addClipping(x, y, z, mask);
    }

    public void addClipping(int x, int y, int z, int xLength, int yLength, boolean solid, boolean projectile) {
        Region region = provider.get(x, y);
        int mask = 256;
        if (solid) mask |= 0x20000;
        for (int a = x; a < x + xLength; a++) {
            for (int b = y; b < y + yLength; b++) region.addClipping(a, b, z, mask, projectile);
        }
    }

    private void addProjectileClipping(int x, int y, int height, int shift) {
        Region region = provider.get(x, y);
        if (region != null) {
            if (shift > 0) {
                region.addProjectileClip(x, y, height, shift);
            } else {
                region.removeProjectileClip(x, y, height, shift);
            }
        }
    }

    private void addClipping(int x, int y, int height, int shift) {
        Region r = provider.get(x, y);
        if (r != null) {
            if (shift >= 0) {
                r.addClip(x, y, height, shift);
            } else {
                r.removeClip(x, y, height, shift);
            }
        }
    }

    public void removeClippingForSolidObject(int x, int y, int height, int xLength, int yLength, boolean flag) {
        int clipping = 256;
        if (flag) {
            clipping += 131072;
        }
        for (int i = x; i < x + xLength; i++) {
            for (int i2 = y; i2 < y + yLength; i2++) {
                addClipping(i, i2, height, -clipping);
            }
        }
    }

    	public static int getRegion(int x, int y) {
		int regionX = x >> 3;
		int regionY = y >> 3;
		int regionId = (regionX / 8 << 8) + regionY / 8;
		return regionId;
	}

    public static RegionData getRegionData(int x, int y) {
        return regions.get(getRegion(x, y));
    }

    private static final int[][] DIR = {{-1, 1}, {0, 1}, {1, 1}, {-1, 0}, {1, 0}, {-1, -1}, {0, -1}, {1, -1}};

    private void addProjectileClippingForSolidObject(int x, int y, int height, int xLength, int yLength, boolean flag) {
        int clipping = 256;
        if (flag) {
            clipping += 131072;
        }
        for (int i = x; i < x + xLength; i++) {
            for (int i2 = y; i2 < y + yLength; i2++) {
                addProjectileClipping(i, i2, height, clipping);
            }
        }
    }

    private void removeProjectileClippingForSolidObject(int x, int y, int height, int xLength, int yLength, boolean flag) {
        int clipping = 256;
        if (flag) {
            clipping += -131072;
        }
        for (int i = x; i < x + xLength; i++) {
            for (int i2 = y; i2 < y + yLength; i2++) {
                addProjectileClipping(i, i2, height, -clipping);
            }
        }
    }

    private void addClippingForSolidObject(int x, int y, int height, int xLength, int yLength, boolean flag) {
        int clipping = 256;
        if (flag) {
            clipping += 131072;
        }
        for (int i = x; i < x + xLength; i++) {
            for (int i2 = y; i2 < y + yLength; i2++) {
                addClipping(i, i2, height, clipping);
            }
        }
    }

    public static void load() {
        try {
            System.out.println("Loading mapdata..");
            customMapFiles = 0;
            emptyObjectMapFiles = 0;
            missingObjectMapFiles.clear();
            missingLandscapeMapFiles.clear();
            File f = getMapDataFile("map_index");
            byte[] buffer = new byte[(int) f.length()];
            DataInputStream dis = new DataInputStream(new FileInputStream(f));
            dis.readFully(buffer);
            dis.close();
            ByteStream in = new ByteStream(buffer);
            int size = in.readUnsignedWord();
            int[] regionIds = new int[size];
            int[] mapGroundFileIds = new int[size];
            int[] mapObjectsFileIds = new int[size];
            RegionData[] data = new RegionData[size];
            for (int i = 0; i < size; i++) {
                regionIds[i] = in.readUnsignedWord();
                mapGroundFileIds[i] = in.readUnsignedWord();
                mapObjectsFileIds[i] = in.readUnsignedWord();
                data[i] = new RegionData(regionIds[i], mapGroundFileIds[i], mapObjectsFileIds[i]);
                regions.put(regionIds[i], data[i]);
            }
            for (int i = 0; i < size; i++) {
                RegionProvider.getGlobal().add(new Region(RegionProvider.getGlobal(), regionIds[i], false));
            }
            Arrays.stream(data).forEach(Region::loadMap);
            Arrays.asList(EXISTANT_OBJECTS).forEach(object -> RegionProvider.getGlobal().get(object.getX(), object.getY()).addWorldObject(object));
            log.info("Loaded " + customMapFiles + " custom maps.");
            if (emptyObjectMapFiles > 0) {
                log.info("Skipped " + emptyObjectMapFiles + " empty object map placeholder files.");
            }
            if (!missingLandscapeMapFiles.isEmpty()) {
                log.info("Missing landscape map files: " + missingLandscapeMapFiles);
            }
            if (!missingObjectMapFiles.isEmpty()) {
                log.info("Missing object map files: " + missingObjectMapFiles);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        for (int x = Boundary.INFERNO.getMinimumX(); x < Boundary.INFERNO.getMaximumX(); x++) {
            for (int y = Boundary.INFERNO.getMinimumY(); y < Boundary.INFERNO.getMaximumY(); y++) {
                RegionProvider.getGlobal().get(x, y).setClipToZero(x, y, 0);
            }
        }

//        // Galvek arena — fully walkable on plane 2 (instances use height % 4)
//        for (int x = Boundary.GALVEK_ARENA.getMinimumX(); x <= Boundary.GALVEK_ARENA.getMaximumX(); x++) {
//            for (int y = Boundary.GALVEK_ARENA.getMinimumY(); y <= Boundary.GALVEK_ARENA.getMaximumY(); y++) {
//                RegionProvider.getGlobal().get(x, y).setClipToZero(x, y, 2);
//            }
//        }

//        //agility
//        RegionProvider.getGlobal().get(3204, 3395).setClipToZero(3204, 3395, 3);
//        RegionProvider.getGlobal().get(3502, 3476).setClipToZero(3502, 3476, 3);
//        RegionProvider.getGlobal().get(3510, 3482).setClipToZero(3510, 3482, 2);
//        RegionProvider.getGlobal().get(2710, 3490).setClipToZero(2710, 3490, 2);
//        RegionProvider.getGlobal().get(2710, 3477).setClipToZero(2710, 3477, 2);
//        RegionProvider.getGlobal().get(3201, 3415).setClipToZero(3201, 3415, 3);
//        RegionProvider.getGlobal().get(3099, 3277).setClipToZero(3099, 3277, 3);
//        RegionProvider.getGlobal().get(3091, 3276).setClipToZero(3091, 3276, 3);
//        RegionProvider.getGlobal().get(3089, 3265).setClipToZero(3089, 3265, 3);
//        RegionProvider.getGlobal().get(3101, 3261).setClipToZero(3101, 3261, 3);
//        RegionProvider.getGlobal().get(3301, 3163).setClipToZero(3301, 3163, 3);
//        RegionProvider.getGlobal().get(3318, 3165).setClipToZero(3318, 3165, 1);
//        RegionProvider.getGlobal().get(3267, 3166).setClipToZero(3267, 3166, 3);
//        //Blast Furnace
//        RegionProvider.getGlobal().get(1950, 4961).setClipToZero(1950, 4961, 0);
//
//        //SKILL ISLAND
//        RegionProvider.getGlobal().get(3799, 3526).setClipToZero(3799, 3526, 0);
//        //Pest Control Doors
//        RegionProvider.getGlobal().get(2656, 2585).setClipToZero(2656, 2585, 0);
//        RegionProvider.getGlobal().get(2657, 2585).setClipToZero(2657, 2585, 0);
//        RegionProvider.getGlobal().get(2656, 2584).setClipToZero(2656, 2584, 0);
//        RegionProvider.getGlobal().get(2657, 2584).setClipToZero(2657, 2584, 0);
//
//        RegionProvider.getGlobal().get(2643, 2593).setClipToZero(2643, 2593, 0);
//        RegionProvider.getGlobal().get(2643, 2592).setClipToZero(2643, 2592, 0);
//        RegionProvider.getGlobal().get(2642, 2593).setClipToZero(2642, 2593, 0);
//        RegionProvider.getGlobal().get(2642, 2592).setClipToZero(2642, 2592, 0);
//
//        RegionProvider.getGlobal().get(2670, 2593).setClipToZero(2670, 2593, 0);
//        RegionProvider.getGlobal().get(2670, 2592).setClipToZero(2670, 2592, 0);
//        RegionProvider.getGlobal().get(2671, 2593).setClipToZero(2671, 2593, 0);
//        RegionProvider.getGlobal().get(2671, 2592).setClipToZero(2671, 2592, 0);
//
//        //wildy
//        RegionProvider.getGlobal().get(3095, 3957).setClipToZero(3095, 3957, 0);
//        RegionProvider.getGlobal().get(3092, 3957).setClipToZero(3092, 3957, 0);
//
//        //Home bank
//        RegionProvider.getGlobal().get(3100, 3512).setClipToZero(3100, 3512, 0);
//        RegionProvider.getGlobal().get(3101, 3512).setClipToZero(3101, 3512, 0);
//        RegionProvider.getGlobal().get(3102, 3512).setClipToZero(3102, 3512, 0);
//        RegionProvider.getGlobal().get(3103, 3512).setClipToZero(3103, 3512, 0);

        //Hunllef fix
        RegionProvider.getGlobal().get(3274, 6059).setClipToZero(3274, 6059, 0);
        RegionProvider.getGlobal().get(3275, 6059).setClipToZero(3275, 6059, 0);
//        RegionProvider.getGlobal().get(2852, 3551).dumpTile(2852, 3551, 1);
//        RegionProvider.getGlobal().get(2852, 3552).dumpTile(2852, 3552, 1);
    }

    /**
     * Check for duplicates in custom maps
     */
    private static void verifyCustomMaps() throws IOException {
        List<File> files = Files.walk(Paths.get(CUSTOM_MAPS_DIR)).filter(Files::isRegularFile).map(it -> it.toFile()).collect(Collectors.toList());
        List<String> fileNames = files.stream().map(it -> it.getName()).collect(Collectors.toList());
        for (int i = 0; i < fileNames.size(); i++) {
            for (int k = 0; k < fileNames.size(); k++) {
                if (i == k) continue;
                String file1 = fileNames.get(i);
                String file2 = fileNames.get(k);
                if (file1.equalsIgnoreCase(file2)) {
                    throw new IllegalStateException("Two custom maps with the same id: " + file1);
                }
            }
        }
    }

    private static byte[] getCustomFile(String directoryPath, int fileId) throws Exception {
        File directory = new File(directoryPath);
        for (File file : Objects.requireNonNull(directory.listFiles())) {
            if (file.isDirectory()) {
                byte[] fileData = getCustomFile(file.getPath(), fileId);
                if (fileData != null) {
                    return fileData;
                }
            } else if (file.getName().equals(fileId + ".gz")) {
                return getBuffer(file);
            }
        }
        return null;
    }

    private static void loadMap(RegionData regionData) {
        try {
            File objectFile = getMapDataFile("index4/" + regionData.getObjects() + ".gz");
            File landscapeFile = getMapDataFile("index4/" + regionData.getLandscape() + ".gz");
            byte[] file1 = getBuffer(objectFile);
            byte[] file2 = getBuffer(landscapeFile);
            if (file2 == null) {
                missingLandscapeMapFiles.add(regionData.getLandscape());
                return;
            }
            if (file1 == null) {
                if (objectFile.exists()) {
                    emptyObjectMapFiles++;
                } else {
                    missingObjectMapFiles.add(regionData.getObjects());
                }
            }
            loadMaps(regionData.getRegionHash(), file1 == null ? null : new ByteStream(file1), new ByteStream(file2));
        } catch (Exception e) {
            missingLandscapeMapFiles.add(regionData.getLandscape());
            missingObjectMapFiles.add(regionData.getObjects());
            e.printStackTrace();
        }
        //System.out.println("Error loading map region: " + regionData.getRegionHash() + ", objectFile: " + regionData.getObjects() + ", floorFile: " + regionData.getLandscape());
        //e.printStackTrace();
    }

    private static final int[][] fixClips = {{2207, 3057},
            {3233, 5749},
            {3232, 5749},
            {3232, 5750},
            {3232, 5750},
            {3234, 5749},
            {3235, 5749}};

    private static void loadMaps(int regionId, ByteStream str1, ByteStream str2) {
        int absX = (regionId >> 8) * 64;
        int absY = (regionId & 255) * 64;
        int[][][] someArray = new int[4][64][64];
        for (int i = 0; i < 4; i++) {
            for (int i2 = 0; i2 < 64; i2++) {
                for (int i3 = 0; i3 < 64; i3++) {
                    while (true) {
                        int v = str2.getUShort();
                        if (v == 0) {
                            break;
                        } else if (v == 1) {
                            str2.skip(1);
                            break;
                        } else if (v <= 49) {
                            str2.skip(2);
                        } else if (v <= 81) {
                            someArray[i][i2][i3] = v - 49;
//                            System.out.println("loaded region " +regionId);
                        }
                    }
                }
            }
        }
        for (int i = 0; i < 4; i++) {
            for (int i2 = 0; i2 < 64; i2++) {
                for (int i3 = 0; i3 < 64; i3++) {
                    if ((someArray[i][i2][i3] & 1) == 1) {
                        int height = i;
                        if ((someArray[1][i2][i3] & 2) == 2) {
                            height--;
                        }
                        if (height >= 0 && height <= 3) {
                            int x = absX + i2;
                            int y = absY + i3;
                            if (!Arrays.stream(fixClips).anyMatch(c -> c[0] == x && c[1] == y)) {
                                RegionProvider.getGlobal().get(x, y).addClipping(x, y, height, 2097152);
                            }
                        }
                    }
                }
            }
        }
        // The POH source strip straddles these three cache regions.
        Region houseTemplate = switch (regionId) {
            case 7513, 7514, 7769 -> RegionProvider.getGlobal().get(absX, absY);
            default -> null;
        };
        if (houseTemplate != null) {
            houseTemplate.houseTemplateFlags = someArray;
            houseTemplate.houseTemplateObjects = new Int2ObjectOpenHashMap<>();
        }
        if (str1 != null) {
            int objectId = -1;
            int incr;
            while ((incr = str1.readUnsignedIntSmartShortCompat()) != 0) {
                objectId += incr;
                int location = 0;
                int incr2;
                while ((incr2 = str1.get_unsignedsmart_byteorshort()) != 0) {
                    location += incr2 - 1;
                    int localX = (location >> 6 & 63);
                    int localY = (location & 63);
                    int height = location >> 12;
                    int objectData = str1.getUByte();
                    int type = objectData >> 2;
                    int direction = objectData & 3;
                    if (localX < 0 || localX >= 64 || localY < 0 || localY >= 64) {
                        continue;
                    }
                    if (houseTemplate != null && height < 4) {
                        houseTemplate.houseTemplateObjects.computeIfAbsent(templateChunkKey(localX, localY, height),
                                ignored -> new ArrayList<>()).add(new WorldObject(objectId,
                                absX + localX, absY + localY, height, type, direction));
                    }
                    if ((someArray[1][localX][localY] & 2) == 2) {
                        height--;
                    }
                    if (height >= 0 && height <= 3) {
                        int x = absX + localX;
                        int y = absY + localY;
                        Region region = RegionProvider.getGlobal().get(x, y);
                        region.clip(objectId, x, y, height, type, direction);
                        if ((Configuration.loginProtocolVersion() == 39 || Configuration.usesRelease242()) && y == 3294 && height == 0
                                && type == 0 && direction == 1
                                && ((objectId == 60760 && x == 3263) || (objectId == 60763 && x == 3262))) {
                            region.addVariableClipping(x, y, height, type, direction, false, false);
                        }
                        region.addWorldObject(objectId, absX + localX, absY + localY, height, type, direction);
                    }
                }
            }
        }

        customMapFiles++;
    }

    public static byte[] getBuffer(File f) throws Exception {
        if (!f.exists()) {
            return null;
        }
        byte[] buffer = new byte[(int) f.length()];
        try (DataInputStream dis = new DataInputStream(new FileInputStream(f))) {
            dis.readFully(buffer);
        } catch (Exception e) {
            e.printStackTrace();
        }
        byte[] gzipInputBuffer = new byte[999999];
        int bufferlength = 0;
        try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(buffer))) {
            do {
                if (bufferlength == gzipInputBuffer.length) {
                    System.out.println("Error inflating data.\nGZIP buffer overflow.");
                    break;
                }
                int readByte = gzip.read(gzipInputBuffer, bufferlength, gzipInputBuffer.length - bufferlength);
                if (readByte == -1) break;
                bufferlength += readByte;
            } while (true);
            byte[] inflated = new byte[bufferlength];
            System.arraycopy(gzipInputBuffer, 0, inflated, 0, bufferlength);
            buffer = inflated;
            if (buffer.length < 10) {
                return null;
            }
        }
        return buffer;
    }

    public Location getNextStepLocation(int baseX, int baseY, int toX, int toY, int height, int xLength, int yLength) {
        int[] nextStep = getNextStep(baseX, baseY, toX, toY, height, xLength, yLength);
        return new Location(nextStep[0], nextStep[1], height);
    }

    /**
     * An array of {@link WorldObject} objects that will be added after the maps have been loaded. int id, int x, int y, int height, int face
     */
    private static final WorldObject[] EXISTANT_OBJECTS = {
            //new WorldObject(33320, 3073, 3504, 0, 0),
            //new WorldObject(172, 3099, 3512, 0, 0),
            //Wrath Altar Teleport
            new WorldObject(34759, 3040, 4845, 0, 0),
            // Home
            new WorldObject(-1, 2852,3551, 0, 0)};


    public void addVariableClipping(int x, int y, int z, int type, int direction, boolean solid, boolean projectile) {
        if (type == 0) {
            if (direction == 0) {
                addClipping(x, y, z, 128, projectile);
                addClipping(x - 1, y, z, 8, projectile);
            }
            if (direction == 1) {
                addClipping(x, y, z, 2, projectile);
                addClipping(x, y + 1, z, 32, projectile);
            }
            if (direction == 2) {
                addClipping(x, y, z, 8, projectile);
                addClipping(x + 1, y, z, 128, projectile);
            }
            if (direction == 3) {
                addClipping(x, y, z, 32, projectile);
                addClipping(x, y - 1, z, 2, projectile);
            }
        }
        if (type == 1 || type == 3) {
            if (direction == 0) {
                addClipping(x, y, z, 1, projectile);
                addClipping(x - 1, y + 1, z, 16, projectile);
            }
            if (direction == 1) {
                addClipping(x, y, z, 4, projectile);
                addClipping(x + 1, y + 1, z, 64, projectile);
            }
            if (direction == 2) {
                addClipping(x, y, z, 16, projectile);
                addClipping(x + 1, y - 1, z, 1, projectile);
            }
            if (direction == 3) {
                addClipping(x, y, z, 64, projectile);
                addClipping(x - 1, y - 1, z, 4, projectile);
            }
        }
        if (type == 2) {
            if (direction == 0) {
                addClipping(x, y, z, 130, projectile);
                addClipping(x - 1, y, z, 8, projectile);
                addClipping(x, y + 1, z, 32, projectile);
            }
            if (direction == 1) {
                addClipping(x, y, z, 10, projectile);
                addClipping(x, y + 1, z, 32, projectile);
                addClipping(x + 1, y, z, 128, projectile);
            }
            if (direction == 2) {
                addClipping(x, y, z, 40, projectile);
                addClipping(x + 1, y, z, 128, projectile);
                addClipping(x, y - 1, z, 2, projectile);
            }
            if (direction == 3) {
                addClipping(x, y, z, 160, projectile);
                addClipping(x, y - 1, z, 2, projectile);
                addClipping(x - 1, y, z, 8, projectile);
            }
        }
        if (solid) {
            if (type == 0) {
                if (direction == 0) {
                    addClipping(x, y, z, 65536, projectile);
                    addClipping(x - 1, y, z, 4096, projectile);
                }
                if (direction == 1) {
                    addClipping(x, y, z, 1024, projectile);
                    addClipping(x, y + 1, z, 16384, projectile);
                }
                if (direction == 2) {
                    addClipping(x, y, z, 4096, projectile);
                    addClipping(x + 1, y, z, 65536, projectile);
                }
                if (direction == 3) {
                    addClipping(x, y, z, 16384, projectile);
                    addClipping(x, y - 1, z, 1024, projectile);
                }
            }
            if (type == 1 || type == 3) {
                if (direction == 0) {
                    addClipping(x, y, z, 512, projectile);
                    addClipping(x - 1, y + 1, z, 8192, projectile);
                }
                if (direction == 1) {
                    addClipping(x, y, z, 2048, projectile);
                    addClipping(x + 1, y + 1, z, 32768, projectile);
                }
                if (direction == 2) {
                    addClipping(x, y, z, 8192, projectile);
                    addClipping(x + 1, y - 1, z, 512, projectile);
                }
                if (direction == 3) {
                    addClipping(x, y, z, 32768, projectile);
                    addClipping(x - 1, y - 1, z, 2048, projectile);
                }
            }
            if (type == 2) {
                if (direction == 0) {
                    addClipping(x, y, z, 66560, projectile);
                    addClipping(x - 1, y, z, 4096, projectile);
                    addClipping(x, y + 1, z, 16384, projectile);
                }
                if (direction == 1) {
                    addClipping(x, y, z, 5120, projectile);
                    addClipping(x, y + 1, z, 16384, projectile);
                    addClipping(x + 1, y, z, 65536, projectile);
                }
                if (direction == 2) {
                    addClipping(x, y, z, 20480, projectile);
                    addClipping(x + 1, y, z, 65536, projectile);
                    addClipping(x, y - 1, z, 1024, projectile);
                }
                if (direction == 3) {
                    addClipping(x, y, z, 81920, projectile);
                    addClipping(x, y - 1, z, 1024, projectile);
                    addClipping(x - 1, y, z, 4096, projectile);
                }
            }
        }
    }

    /**
     * Shilo
     */
    private void setProjectileClippingForVariableObject(int x, int y, int height, int type, int direction, boolean flag, boolean negative) {
        if (type == 0) {
            if (direction == 0) {
                addProjectileClipping(x, y, height, negative ? -128 : 128);
                addProjectileClipping(x - 1, y, height, negative ? -8 : 8);
            } else if (direction == 1) {
                addProjectileClipping(x, y, height, negative ? -2 : 2);
                addProjectileClipping(x, y + 1, height, negative ? -32 : 32);
            } else if (direction == 2) {
                addProjectileClipping(x, y, height, negative ? -8 : 8);
                addProjectileClipping(x + 1, y, height, negative ? -128 : 128);
            } else if (direction == 3) {
                addProjectileClipping(x, y, height, negative ? -32 : 32);
                addProjectileClipping(x, y - 1, height, negative ? -2 : 2);
            }
        } else if (type == 1 || type == 3) {
            if (direction == 0) {
                addProjectileClipping(x, y, height, negative ? -1 : 1);
                addProjectileClipping(x - 1, y + 1, height, negative ? -16 : 16);//wrong method217(16, x - 1, y + 1);
            } else if (direction == 1) {
                addProjectileClipping(x, y, height, negative ? -4 : 4);
                addProjectileClipping(x + 1, y + 1, height, negative ? -64 : 64);
            } else if (direction == 2) {
                addProjectileClipping(x, y, height, negative ? -16 : 16);
                addProjectileClipping(x + 1, y - 1, height, negative ? -1 : 1);
            } else if (direction == 3) {
                addProjectileClipping(x, y, height, negative ? -64 : 64);
                addProjectileClipping(x - 1, y - 1, height, negative ? -4 : 4);
            }
        } else if (type == 2) {
            if (direction == 0) {
                addProjectileClipping(x, y, height, 130);
                addProjectileClipping(x - 1, y, height, negative ? -8 : 8);
                addProjectileClipping(x, y + 1, height, negative ? -32 : 32);
            } else if (direction == 1) {
                addProjectileClipping(x, y, height, negative ? -10 : 10);
                addProjectileClipping(x, y + 1, height, negative ? -32 : 32);
                addProjectileClipping(x + 1, y, height, negative ? -128 : 128);
            } else if (direction == 2) {
                addProjectileClipping(x, y, height, negative ? -40 : 40);
                addProjectileClipping(x + 1, y, height, negative ? -128 : 128);
                addProjectileClipping(x, y - 1, height, negative ? -2 : 2);
            } else if (direction == 3) {
                addProjectileClipping(x, y, height, negative ? -160 : 160);
                addProjectileClipping(x, y - 1, height, negative ? -2 : 2);
                addProjectileClipping(x - 1, y, height, negative ? -8 : 8);
            }
        }
        if (flag) {
            if (type == 0) {
                if (direction == 0) {
                    addProjectileClipping(x, y, height, negative ? -65536 : 65536);
                    addProjectileClipping(x - 1, y, height, negative ? -4096 : 4096);
                } else if (direction == 1) {
                    addProjectileClipping(x, y, height, negative ? -1024 : 1024);
                    addProjectileClipping(x, y + 1, height, negative ? -16384 : 16384);
                } else if (direction == 2) {
                    addProjectileClipping(x, y, height, negative ? -4096 : 4096);
                    addProjectileClipping(x + 1, y, height, negative ? -65536 : 65536);
                } else if (direction == 3) {
                    addProjectileClipping(x, y, height, negative ? -16384 : 16384);
                    addProjectileClipping(x, y - 1, height, negative ? -1024 : 1024);
                }
            }
            if (type == 1 || type == 3) {
                if (direction == 0) {
                    addProjectileClipping(x, y, height, negative ? -512 : 512);
                    addProjectileClipping(x - 1, y + 1, height, negative ? -8192 : 8192);
                } else if (direction == 1) {
                    addProjectileClipping(x, y, height, negative ? -2048 : 2048);
                    addProjectileClipping(x + 1, y + 1, height, negative ? -32768 : 32768);
                } else if (direction == 2) {
                    addProjectileClipping(x, y, height, negative ? -8192 : 8192);
                    addProjectileClipping(x + 1, y + 1, height, negative ? -512 : 512);
                } else if (direction == 3) {
                    addProjectileClipping(x, y, height, negative ? -32768 : 32768);
                    addProjectileClipping(x - 1, y - 1, height, negative ? -2048 : 2048);
                }
            } else if (type == 2) {
                if (direction == 0) {
                    addProjectileClipping(x, y, height, negative ? -66560 : 66560);
                    addProjectileClipping(x - 1, y, height, negative ? -4096 : 4096);
                    addProjectileClipping(x, y + 1, height, negative ? -16384 : 16384);
                } else if (direction == 1) {
                    addProjectileClipping(x, y, height, negative ? -5120 : 5120);
                    addProjectileClipping(x, y + 1, height, negative ? -16384 : 16384);
                    addProjectileClipping(x + 1, y, height, negative ? -65536 : 65536);
                } else if (direction == 2) {
                    addProjectileClipping(x, y, height, negative ? -20480 : 20480);
                    addProjectileClipping(x + 1, y, height, negative ? -65536 : 65536);
                    addProjectileClipping(x, y - 1, height, negative ? -1024 : 1024);
                } else if (direction == 3) {
                    addProjectileClipping(x, y, height, negative ? -81920 : 81920);
                    addProjectileClipping(x, y - 1, height, negative ? -1024 : 1024);
                    addProjectileClipping(x - 1, y, height, negative ? -4096 : 4096);
                }
            }
        }
    }

    private void setClippingForVariableObject(int x, int y, int height, int type, int direction, boolean flag, boolean negative) {
        if (type == 0) {
            if (direction == 0) {
                addClipping(x, y, height, negative ? -128 : 128);
                addClipping(x - 1, y, height, negative ? -8 : 8);
            } else if (direction == 1) {
                addClipping(x, y, height, negative ? -2 : 2);
                addClipping(x, y + 1, height, negative ? -32 : 32);
            } else if (direction == 2) {
                addClipping(x, y, height, negative ? -8 : 8);
                addClipping(x + 1, y, height, negative ? -128 : 128);
            } else if (direction == 3) {
                addClipping(x, y, height, negative ? -32 : 32);
                addClipping(x, y - 1, height, negative ? -2 : 2);
            }
        } else if (type == 1 || type == 3) {
            if (direction == 0) {
                addClipping(x, y, height, negative ? -1 : 1);
                addClipping(x - 1, y + 1, height, negative ? -16 : 16);//wrong method217(16, x - 1, y + 1);
            } else if (direction == 1) {
                addClipping(x, y, height, negative ? -4 : 4);
                addClipping(x + 1, y + 1, height, negative ? -64 : 64);
            } else if (direction == 2) {
                addClipping(x, y, height, negative ? -16 : 16);
                addClipping(x + 1, y - 1, height, negative ? -1 : 1);
            } else if (direction == 3) {
                addClipping(x, y, height, negative ? -64 : 64);
                addClipping(x - 1, y - 1, height, negative ? -4 : 4);
            }
        } else if (type == 2) {
            if (direction == 0) {
                addClipping(x, y, height, 130);
                addClipping(x - 1, y, height, negative ? -8 : 8);
                addClipping(x, y + 1, height, negative ? -32 : 32);
            } else if (direction == 1) {
                addClipping(x, y, height, negative ? -10 : 10);
                addClipping(x, y + 1, height, negative ? -32 : 32);
                addClipping(x + 1, y, height, negative ? -128 : 128);
            } else if (direction == 2) {
                addClipping(x, y, height, negative ? -40 : 40);
                addClipping(x + 1, y, height, negative ? -128 : 128);
                addClipping(x, y - 1, height, negative ? -2 : 2);
            } else if (direction == 3) {
                addClipping(x, y, height, negative ? -160 : 160);
                addClipping(x, y - 1, height, negative ? -2 : 2);
                addClipping(x - 1, y, height, negative ? -8 : 8);
            }
        }
    }

    private boolean canShootOver(int x, int y, int z, int prevX, int prevY) {
        int dir = -1;
        int dir2 = -1;
        for (int i = 0; i < DIR.length; i++) {
            if (x + DIR[i][0] == prevX && y + DIR[i][1] == prevY) {
                dir = i;
            }
            if (prevX + DIR[i][0] == x && prevY + DIR[i][1] == y) {
                dir2 = i;
            }
        }
        if (dir == -1 || dir2 == -1) {
            return false;
        }
        Region region2 = provider.get(prevX, prevY);
        if (canMove(x, y, prevX, prevY, z, x - prevX, y - prevY)) {
            return true;
        }
        return (region2.getClip(x, y, z) & 131072) == 0;
    }

    public int id() {
        return id;
    }
}
