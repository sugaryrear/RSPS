package io.xeros.model.definitions;

import io.xeros.model.collisionmap.ByteStreamExt;
import io.xeros.model.items.EquipmentModelType;

import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;


public class ItemDefinitionLoader {
    private static final int DEFAULT_DUMP_START_ID = 31_169;
    private static String dataDirectory = "./etc";

    // inside ItemDefinitionLoader
    public double getWeightKg() {
        // In OSRS caches, opcode 75 weight is typically stored as signed grams.
        // e.g. 453 -> 0.453 kg, -4535 -> -4.535 kg
        return weight / 1000.0;
    }

    public static void main(String[] args) {
        int startId = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_DUMP_START_ID;
        int endId = args.length > 1 ? Integer.parseInt(args[1]) : -1;
        if (args.length > 3) {
            setDataDirectory(args[3]);
        }

        init();

        if (endId < 0) {
            endId = totalItems - 1;
        }

        String out = args.length > 2
                ? args[2]
                : dataDirectory + "/dump/item_definitions_" + startId + "_to_" + endId + ".yaml";

        dumpItemDefinitions(out, startId, endId);
    }

    public static void setDataDirectory(String dataDirectory) {
        ItemDefinitionLoader.dataDirectory = dataDirectory.replace('\\', '/');
    }

    public static void dumpItemDefinitions(String out) {
        dumpItemDefinitions(out, 0, -1);
    }

    public static void dumpItemDefinitions(String out, int startId) {
        dumpItemDefinitions(out, startId, -1);
    }

    public static void dumpItemDefinitions(String out, int startId, int endId) {
        ensureInitialized();

        int maxId = totalItems - 1;
        startId = Math.max(0, startId);
        endId = endId < 0 ? maxId : Math.min(endId, maxId);

        if (startId > endId) {
            throw new IllegalArgumentException("Invalid item dump range: " + startId + ".." + endId
                    + ", maxId=" + maxId);
        }

        Path output = Path.of(out);

        try {
            Path parent = output.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to create dump directory for " + output, e);
        }

        int dumped = 0;
        try (BufferedWriter writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {

            for (int id = startId; id <= endId; id++) {
                ItemDefinitionLoader def = lookup(id);
                if (!shouldDump(def)) {
                    continue;
                }

                boolean noted = isNoted(def);
                int linkedNoteId = getLinkedNoteId(def);

                writer.write("- id: " + id);
                writer.newLine();

                writer.write("  name: \"" + escape(def.name) + "\"");
                writer.newLine();

                if (!noted && def.description != null && !def.description.isEmpty()) {
                    writer.write("  description: \"" + escape(def.description) + "\"");
                    writer.newLine();
                }

                writer.write("  shopValue: " + def.cost);
                writer.newLine();

                if (linkedNoteId > 0) {
                    writer.write("  noteId: " + linkedNoteId);
                    writer.newLine();
                }

                if (noted) {
                    writer.write("  noted: true");
                    writer.newLine();
                }

                if (def.stackable || noted) {
                    writer.write("  stackable: true");
                    writer.newLine();
                }

                writer.write("  untradeable: " + !def.tradeable);
                writer.newLine();

                writer.newLine();
                dumped++;
            }

            System.out.println("Dumped " + dumped + " item definitions (" + startId + ".." + endId + ") to " + out);

        } catch (Exception e) {
            throw new RuntimeException("Unable to dump item definitions to " + out, e);
        }
    }

    private static void ensureInitialized() {
        if (item_data == null || streamIndices == null || cache == null) {
            init();
        }
    }

    private static boolean shouldDump(ItemDefinitionLoader def) {
        return def != null && def.name != null && !def.name.trim().isEmpty()
                && !def.name.startsWith("Unknown item (");
    }

    private static boolean isNoted(ItemDefinitionLoader def) {
        return def.noted_item_id != -1 && def.unnoted_item_id != -1;
    }

    private static int getLinkedNoteId(ItemDefinitionLoader def) {
        return def.unnoted_item_id == -1 ? 0 : def.unnoted_item_id;
    }

    public static EquipmentModelType inferEquipmentType(ItemDefinitionLoader def) {
        if (def.wearPos1 == 4) return EquipmentModelType.FULL_BODY;
        if (def.wearPos1 == 0) return EquipmentModelType.FULL_HELMET;
        if (def.wearPos1 == 8) return EquipmentModelType.FULL_MASK;
        return EquipmentModelType.NONE;
    }
    private static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "\\n");
    }
    public static boolean isMembers = true;
    public static int totalItems;
    public static ItemDefinitionLoader[] cache;
    private static int cacheIndex;
    private static ByteStreamExt item_data;
    private static int[] streamIndices;
    public int cost;
    public int[] colorReplace;
    public int id;
    public int[] colorFind;
    public boolean members;
    public int noted_item_id;
    public int femaleModel1;
    public int maleModel0;
    public String[] options;
    public int xOffset2d;
    public String name;
    public int modelId;
    public int maleHeadModel;
    public int weight;
    public int wearPos1;
    public int wearPos2;
    public int wearPos3;
    public boolean stackable;
    public int unnoted_item_id;
    public int zoom2d;
    public int maleModel1;
    public String[] interfaceOptions;
    public int xan2d;
    public int[] countObj;
    public int yOffset2d;//
    public int femaleHeadModel;
    public int yan2d;
    public int femaleModel0;
    public int[] countCo;
    public int team;
    public int zan2d;
    public String[] equipActions;
    public boolean tradeable;
    public HashMap<Integer, Object> params;
    public int glowColor = -1;
    private short[] textureReplace;
    private short[] textureFind;
    private byte femaleOffset;
    private int femaleModel2;
    private int maleHeadModel2;
    private int resizeX;
    private int femaleHeadModel2;
    private int contrast;
    private int maleModel2;
    private int resizeZ;
    private int resizeY;
    private int ambient;
    private byte maleOffset;
    private int shiftClickIndex = -2;
    private int category;
    private int bought_id;
    private int bought_template_id;
    private int placeholder_id;
    private int placeholder_template_id;

    public static void init() {
        item_data = new ByteStreamExt(getBuffer("obj.dat"));
        ByteStreamExt stream = new ByteStreamExt(getBuffer("obj.idx"));

        totalItems = stream.readUnsignedWord();
        streamIndices = new int[totalItems + 20_000];
        int offset = 2;

        for (int _ctr = 0; _ctr < totalItems; _ctr++) {
            streamIndices[_ctr] = offset;
            offset += stream.readUnsignedWord();
        }

        cache = new ItemDefinitionLoader[10];

        for (int _ctr = 0; _ctr < 10; _ctr++) {
            cache[_ctr] = new ItemDefinitionLoader();
        }

        System.out.println("Loaded: " + totalItems + " items");
   //     ItemDefinitionLoader.dumpItemDefinitions(dataDirectory + "/item_definitions.yaml");
    }

    public static byte[] getBuffer(String s) {
        try {
            java.io.File f = new java.io.File(dataDirectory + "/itemdata/" + s);
            if (!f.exists())
                return null;
            byte[] buffer = new byte[(int) f.length()];
            try (java.io.DataInputStream dis = new java.io.DataInputStream(new java.io.FileInputStream(f))) {
                dis.readFully(buffer);
                dis.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            return buffer;
        } catch (Exception e) {
        }
        return null;
    }

    public static ItemDefinitionLoader lookup(int itemId) {
        for (int count = 0; count < 10; count++)
            if (cache[count].id == itemId)
                return cache[count];

        if (itemId < 0)
            itemId = 0;

        cacheIndex = (cacheIndex + 1) % 10;
        ItemDefinitionLoader itemDef = cache[cacheIndex];


        boolean missingFromCache =
                itemId >= totalItems ||
                        itemId >= streamIndices.length ||
                        streamIndices[itemId] <= 0;

        if (missingFromCache) {
            itemDef.setDefaults();
            itemDef.id = itemId;


            itemDef.stackable = false;
            itemDef.tradeable = false;


            if (itemDef.name == null) {
                itemDef.name = "Unknown item (" + itemId + ")";
            }
            itemDef.noted_item_id = -1;

            return itemDef;
        }
        item_data.currentOffset = streamIndices[itemId];
        itemDef.id = itemId;
        itemDef.setDefaults();
        itemDef.decode(item_data);

        if (itemDef.noted_item_id != -1)
            itemDef.toNote();

        return itemDef;
    }

    private void decode(ByteStreamExt buffer) {
        while (true) {
            int opcode = buffer.readUnsignedByte();
            if (opcode == 0) {
                if (stackable) weight = 0; // do once at end
                return;
            }

            switch (opcode) {
                case 1 -> modelId = buffer.readUShortMinusOne();
                case 2 -> name = readDefinitionString(buffer);
                case 3 -> description = readDefinitionString(buffer);
                case 4 -> zoom2d = buffer.readUnsignedWord();
                case 5 -> xan2d = buffer.readUnsignedWord();
                case 6 -> yan2d = buffer.readUnsignedWord();

                case 7 -> {
                    xOffset2d = buffer.readUnsignedWord();
                    if (xOffset2d > 32767) xOffset2d -= 65536;
                }
                case 8 -> {
                    yOffset2d = buffer.readUnsignedWord();
                    if (yOffset2d > 32767) yOffset2d -= 65536;
                }

                case 9 -> readDefinitionString(buffer);

                case 10 -> buffer.readUnsignedWord(); // keep (harmless) if present in your data

                case 11 -> stackable = true;
                case 12 -> cost = buffer.readInt();

                case 13 -> wearPos1 = buffer.readSignedByte(); // signed in 233
                case 14 -> wearPos2 = buffer.readSignedByte(); // signed in 233
                case 16 -> members = true;

                case 23 -> {
                    maleModel0 = buffer.readUShortMinusOne();
                    maleOffset = buffer.readSignedByte();
                }
                case 24 -> maleModel1 = buffer.readUShortMinusOne();

                case 25 -> {
                    femaleModel0 = buffer.readUShortMinusOne();
                    femaleOffset = buffer.readSignedByte();
                }
                case 26 -> femaleModel1 = buffer.readUShortMinusOne();

                case 27 -> wearPos3 = buffer.readSignedByte(); // signed in 233

                default -> {
                    if (opcode >= 30 && opcode < 35) {
                        if (options == null) options = new String[5];
                        options[opcode - 30] = readDefinitionString(buffer);
                        if ("hidden".equalsIgnoreCase(options[opcode - 30])) options[opcode - 30] = null;
                        continue;
                    }

                    if (opcode >= 35 && opcode < 40) {
                        if (interfaceOptions == null) interfaceOptions = new String[5];
                        interfaceOptions[opcode - 35] = readDefinitionString(buffer);
                        continue;
                    }

                    if (opcode == 40) {
                        int length = buffer.readUnsignedByte();
                        colorReplace = new int[length];
                        colorFind = new int[length];
                        for (int i = 0; i < length; i++) {
                            colorReplace[i] = buffer.readUnsignedWord();
                            colorFind[i] = buffer.readUnsignedWord();
                        }
                        continue;
                    }

                    if (opcode == 41) {
                        int length = buffer.readUnsignedByte();
                        textureFind = new short[length];
                        textureReplace = new short[length];
                        for (int i = 0; i < length; i++) {
                            textureFind[i] = (short) buffer.readUnsignedWord();
                            textureReplace[i] = (short) buffer.readUnsignedWord();
                        }
                        continue;
                    }

                    if (opcode == 42) {
                        shiftClickIndex = buffer.readSignedByte(); // signed in 233
                        continue;
                    }

                    if (opcode == 43) {
                        int group = buffer.readUnsignedByte();
                        if (subOps == null) subOps = new String[5][20];

                        boolean ok = group >= 0 && group < 5;

                        while (true) {
                            int slot = buffer.readUnsignedByte() - 1;
                            if (slot == -1) break;
                            String s = readDefinitionString(buffer);
                            if (ok && slot >= 0 && slot < 20) subOps[group][slot] = s;
                        }
                        continue;
                    }

                    if (opcode == 44) { modelId = buffer.readInt(); continue; }
                    if (opcode == 45) { maleModel0 = buffer.readInt(); maleOffset = (byte) buffer.readUnsignedByte(); continue; }
                    if (opcode == 46) { maleModel1 = buffer.readInt(); continue; }
                    if (opcode == 47) { maleModel2 = buffer.readInt(); continue; }
                    if (opcode == 48) { femaleModel0 = buffer.readInt(); femaleOffset = (byte) buffer.readUnsignedByte(); continue; }
                    if (opcode == 49) { femaleModel1 = buffer.readInt(); continue; }
                    if (opcode == 50) { femaleModel2 = buffer.readInt(); continue; }
                    if (opcode == 51) { maleHeadModel = buffer.readInt(); continue; }
                    if (opcode == 52) { maleHeadModel2 = buffer.readInt(); continue; }
                    if (opcode == 53) { femaleHeadModel = buffer.readInt(); continue; }
                    if (opcode == 54) { femaleHeadModel2 = buffer.readInt(); continue; }

                    if (opcode == 65) {
                        // in 233 clients this is commonly "searchable"/"tradable"; keep BOTH to avoid breaking server logic
                        searchable = true;
                        tradeable = true;
                        continue;
                    }

                    if (opcode == 75) {
                        weight = buffer.readSignedWord(); // signed short in 233
                        continue;
                    }

                    if (opcode == 78) { maleModel2 = buffer.readUShortMinusOne(); continue; }
                    if (opcode == 79) { femaleModel2 = buffer.readUShortMinusOne(); continue; }

                    if (opcode == 90) { maleHeadModel = buffer.readUShortMinusOne(); continue; }
                    if (opcode == 91) { femaleHeadModel = buffer.readUShortMinusOne(); continue; }
                    if (opcode == 92) { maleHeadModel2 = buffer.readUShortMinusOne(); continue; }
                    if (opcode == 93) { femaleHeadModel2 = buffer.readUShortMinusOne(); continue; }

                    if (opcode == 94) { category = buffer.readUnsignedWord(); continue; }
                    if (opcode == 95) { zan2d = buffer.readUnsignedWord(); continue; }

                    if (opcode == 97) { unnoted_item_id = buffer.readUnsignedWord(); continue; }
                    if (opcode == 98) { noted_item_id = buffer.readUnsignedWord(); continue; }

                    if (opcode >= 100 && opcode < 110) {
                        if (countObj == null) {
                            countObj = new int[10];
                            countCo  = new int[10];
                        }
                        countObj[opcode - 100] = buffer.readUnsignedWord();
                        countCo[opcode - 100]  = buffer.readUnsignedWord();
                        continue;
                    }

                    if (opcode == 110) { resizeX = buffer.readUnsignedWord(); continue; }
                    if (opcode == 111) { resizeY = buffer.readUnsignedWord(); continue; }
                    if (opcode == 112) { resizeZ = buffer.readUnsignedWord(); continue; }
                    if (opcode == 113) { ambient = buffer.readSignedByte(); continue; }
                    if (opcode == 114) { contrast = buffer.readSignedByte() * 5; continue; }
                    if (opcode == 115) { team = buffer.readUnsignedByte(); continue; }

                    if (opcode == 139) { bought_id = buffer.readUnsignedWord(); continue; }
                    if (opcode == 140) { bought_template_id = buffer.readUnsignedWord(); continue; }

                    if (opcode == 148) { placeholder_id = buffer.readUnsignedWord(); continue; }
                    if (opcode == 149) { placeholder_template_id = buffer.readUnsignedWord(); continue; }

                    if (opcode == 249) {
                        params = readStringIntParameters(buffer);
                        continue;
                    }

                    // if you hit this, your data has a new opcode you must implement or consume
                    throw new RuntimeException("Unknown item opcode=" + opcode + " itemId=" + id);
                }
            }
        }
    }

    private static String readDefinitionString(ByteStreamExt buffer) {
        int start = buffer.currentOffset;

        while (true) {
            int value = buffer.buffer[buffer.currentOffset++] & 0xff;
            if (value == 10 || value == 0) {
                return new String(buffer.buffer, start, buffer.currentOffset - start - 1, StandardCharsets.ISO_8859_1);
            }
        }
    }

    public static HashMap<Integer, Object> readStringIntParameters(ByteStreamExt buffer) {
        int length = buffer.readUnsignedByte();

        HashMap<Integer, Object> params = new HashMap<>(length);

        for (int i = 0; i < length; i++) {
            boolean isString = buffer.readUnsignedByte() == 1;
            int key = buffer.read3Bytes();
            Object value;

            if (isString) {
                value = readDefinitionString(buffer);
            } else {
                value = buffer.readInt();
            }

            params.put(key, value);
        }
        return params;
    }

    private void toNote() {
        ItemDefinitionLoader itemDef = lookup(noted_item_id);
        modelId = itemDef.modelId;
        zoom2d = itemDef.zoom2d;
        xan2d = itemDef.xan2d;
        yan2d = itemDef.yan2d;

        zan2d = itemDef.zan2d;
        xOffset2d = itemDef.xOffset2d;
        yOffset2d = itemDef.yOffset2d;

        ItemDefinitionLoader itemDef_1 = lookup(unnoted_item_id);
        name = itemDef_1.name;
        members = itemDef_1.members;
        cost = itemDef_1.cost;
        tradeable = itemDef_1.tradeable;
        stackable = true;
    }
    public String description;
    public boolean searchable;
    public String[][] subOps; // [5][20]
    private void setDefaults() {
        equipActions = new String[]{"Remove", null, "Operate", null, null};
        modelId = 0;
        name = null;
        colorReplace = null;
        colorFind = null;
        textureReplace = null;
        textureFind = null;
        description = null;
        searchable = false;
        subOps = null;
        params = null;
        tradeable = false; // if you want it only when opcode 65 appears
        zoom2d = 2000;
        xan2d = 0;
        yan2d = 0;
        zan2d = 0;
        xOffset2d = 0;
        yOffset2d = 0;
        stackable = false;
        cost = 1;
        members = false;
        options = null;
        interfaceOptions = null;
        maleModel0 = -1;
        maleModel1 = -1;
        maleOffset = 0;
        femaleModel0 = -1;
        femaleModel1 = -1;
        femaleOffset = 0;
        maleModel2 = -1;
        femaleModel2 = -1;
        maleHeadModel = -1;
        maleHeadModel2 = -1;
        femaleHeadModel = -1;
        femaleHeadModel2 = -1;
        countObj = null;
        countCo = null;
        unnoted_item_id = -1;
        noted_item_id = -1;
        resizeX = 128;
        resizeY = 128;
        resizeZ = 128;
        ambient = 0;
        contrast = 0;
        team = 0;
        glowColor = -1;
        wearPos1 = 0;
        wearPos2 = 0;
        wearPos3 = 0;
        shiftClickIndex = -2;
        category = 0;
        bought_id = 0;
        bought_template_id = 0;
        placeholder_id = 0;
        placeholder_template_id = 0;
    }

}
