package io.xeros.model.collisionmap;

import com.google.common.collect.Maps;
import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.objects.ObjectAction;

import java.io.IOException;
import java.util.Map;
import java.util.function.Consumer;

public final class ObjectDef {

	private int opcode61;
	private boolean boolean3;
	public static Map<Integer, ObjectDef> LOADED = Maps.newConcurrentMap();

	public ObjectAction[] defaultActions;

	public static ObjectDef getObjectDef(int id) {
		if (id > streamIndices.length) {
			//System.out.println("Object id out of range: " + id);
			id = streamIndices.length - 1;
		}

		for (int j = 0; j < 20; j++) {
			if (cache[j].type == id) {
				return cache[j];
			}
		}

		cacheIndex = (cacheIndex + 1) % 20;
		ObjectDef class46 = cache[cacheIndex];

		if (id > streamIndices.length - 1 || id < 0) {
			return null;
		}

		stream.currentOffset = streamIndices[id];

		class46.type = id;
		class46.setDefaults();
		class46.readValues(stream);
		LOADED.put(id, class46);

		return class46;
	}

	public static void forEach(Consumer<ObjectDef> consumer) {
		for (ObjectDef def : LOADED.values()) {
			if (def != null)
				consumer.accept(def);
		}
	}

	public int getOption(String... searchOptions){
		if (actions != null) {
			for (String s : searchOptions) {
				for (int i = 0; i < actions.length; i++) {
					String option = actions[i];
					if (s.equalsIgnoreCase(option)) {
						return i+1;
					}
				}
			}
		}
		return -1;
	}

	public static ObjectDef get(int id) {
		return LOADED.get(id);
	}

	private void setDefaults() {
		opcode61 = 0;      // or -1 if you prefer
		boolean3 = true;   // default randomAnimStart = true
		int1 = 0;          // IMPORTANT for clippedDecoration() sanity
		anIntArray773 = null;
		anIntArray776 = null;
		name = null;
		description = null;
		modifiedModelColors = null;
		originalModelColors = null;
		xLength = 1;
		yLength = 1;
		aBoolean767 = true;
		aBoolean757 = true;
		hasActions = false;
		aBoolean762 = false;
		aBoolean769 = false;
		aBoolean764 = false;
		anInt781 = -1;
		anInt775 = 16;
		aByte737 = 0;
		aByte742 = 0;
		actions = null;
		anInt746 = -1;
		anInt758 = -1;
		aBoolean751 = false;
		aBoolean779 = true;
		anInt748 = 128;
		anInt772 = 128;
		anInt740 = 128;
		anInt768 = 0;
		anInt738 = 0;
		anInt745 = 0;
		anInt783 = 0;
		aBoolean736 = false;
		aBoolean766 = false;
		anInt760 = -1;
		anInt774 = -1;
		anInt749 = -1;
		childrenIDs = null;
	}

	static ByteStreamExt stream;

	private static int[] streamIndices;
	private static boolean[] bundledWalkClipping;
	private static boolean[] bundledProjectileClipping;

	public static void loadConfig() throws IOException {
		stream = new ByteStreamExt(getBuffer("loc.dat"));
		ByteStreamExt stream = new ByteStreamExt(getBuffer("loc.idx"));
		int objects = stream.readUnsignedWord();
		System.out.println("Total objects: " + objects);
		totalObjects = objects;
		streamIndices = new int[objects];
		int i = 2;
		for (int j = 0; j < objects; j++) {
			streamIndices[j] = i;
			i += stream.readUnsignedWord();
		}
		cache = new ObjectDef[20];
		for (int k = 0; k < 20; k++) {
			cache[k] = new ObjectDef();
		}
		loadBundledClippingFlags(objects);
		System.out.println(objects + " Object definitions loaded.");
	}

	public static byte[] getBuffer(String s) {
		try {
			java.io.File f = getMapDataFile(s);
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

	private static java.io.File getMapDataFile(String fileName) {
		String mapDataDirectory = Configuration.LOAD_MAPS_FROM_OUTSIDE_FILE
				? Configuration.OUTSIDE_MAP_DUMP_DIRECTORY
				: io.xeros.MapRelease242.directory().toString();
		return new java.io.File(mapDataDirectory, fileName);
	}

	private static java.io.File getBundledMapDataFile(String fileName) {
		return io.xeros.MapRelease242.directory().resolve(fileName).toFile();
	}

	private static java.io.File getClippingReferenceMapDataFile(String fileName) {
		java.io.File clippingReference = io.xeros.MapRelease242.directory().resolve("clipping").resolve(fileName).toFile();
		if (clippingReference.exists()) {
			return clippingReference;
		}
		return Configuration.LOAD_MAPS_FROM_OUTSIDE_FILE ? getBundledMapDataFile(fileName) : null;
	}

	private static void loadBundledClippingFlags(int loadedObjectCount) {
		java.io.File datFile = getClippingReferenceMapDataFile("loc.dat");
		java.io.File idxFile = getClippingReferenceMapDataFile("loc.idx");
		if (datFile == null || idxFile == null) {
			System.out.println("No object clipping reference loc files loaded.");
			return;
		}

		byte[] dat = getBuffer(datFile);
		byte[] idx = getBuffer(idxFile);
		if (dat == null || idx == null) {
			System.out.println("Unable to read object clipping reference loc files from " + datFile.getParent());
			return;
		}

		ByteStreamExt index = new ByteStreamExt(idx);
		int bundledObjectCount = index.readUnsignedWord();
		int count = Math.min(loadedObjectCount, bundledObjectCount);
		int[] bundledIndices = new int[bundledObjectCount];
		int offset = 2;
		for (int id = 0; id < bundledObjectCount; id++) {
			bundledIndices[id] = offset;
			offset += index.readUnsignedWord();
		}

		bundledWalkClipping = new boolean[count];
		bundledProjectileClipping = new boolean[count];
		ByteStreamExt definitions = new ByteStreamExt(dat);
		for (int id = 0; id < count; id++) {
			int start = bundledIndices[id];
			int end = id + 1 < bundledObjectCount ? bundledIndices[id + 1] : dat.length;
			if (start < 0 || start >= dat.length || end <= start) {
				continue;
			}
			definitions.currentOffset = start;
			readBundledClippingFlags(definitions, id, Math.min(end, dat.length));
		}
		System.out.println("Loaded " + count + " object clipping reference definitions from " + datFile.getParent());
	}

	private static byte[] getBuffer(java.io.File f) {
		try {
			if (!f.exists()) {
				return null;
			}
			byte[] buffer = new byte[(int) f.length()];
			try (java.io.DataInputStream dis = new java.io.DataInputStream(new java.io.FileInputStream(f))) {
				dis.readFully(buffer);
			}
			return buffer;
		} catch (Exception e) {
			return null;
		}
	}

	private static void readBundledClippingFlags(ByteStreamExt buffer, int id, int end) {
		boolean walkClipped = true;
		boolean projectileClipped = true;

		while (buffer.currentOffset < end) {
			int opcode = buffer.readUnsignedByte();
			if (opcode == 0) {
				break;
			}

			if (opcode == 1) {
				int length = readBundledUnsignedByte(buffer, end);
				skipBundledBytes(buffer, end, length * 3);
			} else if (opcode == 2 || opcode == 3 || (opcode >= 30 && opcode < 39)
					|| (opcode >= 150 && opcode < 155) || opcode == 155) {
				skipBundledString(buffer, end, 10);
			} else if (opcode == 5) {
				int length = readBundledUnsignedByte(buffer, end);
				skipBundledBytes(buffer, end, length * 2);
			} else if (opcode == 17) {
				walkClipped = false;
				projectileClipped = false;
			} else if (opcode == 18) {
				projectileClipped = false;
			} else if (opcode == 27) {
				walkClipped = true;
			} else if (opcode == 14 || opcode == 15 || opcode == 19 || opcode == 28
					|| opcode == 29 || opcode == 39 || opcode == 69 || opcode == 75
					|| opcode == 81 || opcode == 91 || opcode == 95 || opcode == 96
					|| opcode == 101 || opcode == 104) {
				skipBundledBytes(buffer, end, 1);
			} else if (opcode == 21 || opcode == 22 || opcode == 23 || opcode == 62
					|| opcode == 64 || opcode == 73 || opcode == 88 || opcode == 89
					|| opcode == 90 || opcode == 94 || opcode == 97 || opcode == 98
					|| opcode == 103 || opcode == 105) {
				// Visual flags; no payload needed for collision compatibility.
			} else if (opcode == 24 || opcode == 61 || opcode == 65 || opcode == 66
					|| opcode == 67 || opcode == 68 || opcode == 70 || opcode == 71
					|| opcode == 72 || opcode == 82 || opcode == 102 || opcode == 107) {
				skipBundledBytes(buffer, end, 2);
			} else if (opcode == 40 || opcode == 41) {
				int length = readBundledUnsignedByte(buffer, end);
				skipBundledBytes(buffer, end, length * 4);
			} else if (opcode == 74) {
				walkClipped = false;
				projectileClipped = false;
			} else if (opcode == 77 || opcode == 92) {
				skipBundledBytes(buffer, end, opcode == 92 ? 6 : 4);
				int length = readBundledUnsignedByte(buffer, end);
				skipBundledBytes(buffer, end, (length + 1) * 2);
			} else if (opcode == 78) {
				skipBundledBytes(buffer, end, 4);
			} else if (opcode == 79) {
				skipBundledBytes(buffer, end, 6);
				int length = readBundledUnsignedByte(buffer, end);
				skipBundledBytes(buffer, end, length * 2);
			} else if (opcode == 93) {
				skipBundledBytes(buffer, end, 6);
			} else if (opcode == 99 || opcode == 100) {
				skipBundledBytes(buffer, end, 3);
			} else if (opcode == 106) {
				int length = readBundledUnsignedByte(buffer, end);
				skipBundledBytes(buffer, end, 2 + length * 3);
			} else if (opcode == 160) {
				int length = readBundledUnsignedByte(buffer, end);
				skipBundledBytes(buffer, end, length * 2);
			} else if (opcode == 249) {
				int length = readBundledUnsignedByte(buffer, end);
				for (int i = 0; i < length; i++) {
					boolean isString = readBundledUnsignedByte(buffer, end) == 1;
					skipBundledBytes(buffer, end, 3);
					if (isString) {
						skipBundledString(buffer, end, 0);
					} else {
						skipBundledBytes(buffer, end, 4);
					}
				}
			} else {
				break;
			}
		}

		bundledWalkClipping[id] = walkClipped;
		bundledProjectileClipping[id] = projectileClipped;
	}

	private static int readBundledUnsignedByte(ByteStreamExt buffer, int end) {
		if (buffer.currentOffset >= end) {
			return 0;
		}
		return buffer.readUnsignedByte();
	}

	private static void skipBundledBytes(ByteStreamExt buffer, int end, int amount) {
		buffer.currentOffset = Math.min(end, buffer.currentOffset + Math.max(amount, 0));
	}

	private static void skipBundledString(ByteStreamExt buffer, int end, int terminator) {
		while (buffer.currentOffset < end && (buffer.buffer[buffer.currentOffset++] & 0xff) != terminator) {
			// Skip until the terminator or this definition boundary.
		}
	}

	int int1 = -1;
	private void readValues(ByteStreamExt buffer) {
		int hasActionsFlag = -1; // mirrors new client: -1 = not set by opcode 19

		while (true) {
			int opcode = buffer.readUnsignedByte();
			if (opcode == 0) break;

			if (opcode == 1) {
				int len = buffer.readUnsignedByte();
				if (len > 0) {
					// NEW correct skip behavior
					if (anIntArray773 != null && !lowMem) {
						buffer.currentOffset += 3 * len;
					} else {
						anIntArray773 = new int[len]; // model ids
						anIntArray776 = new int[len]; // model types
						for (int i = 0; i < len; i++) {
							anIntArray773[i] = buffer.readUnsignedWord();
							anIntArray776[i] = buffer.readUnsignedByte();
						}
					}
				}

			} else if (opcode == 2) {
				name = buffer.readString();

			} else if (opcode == 3) {
				description = buffer.readString();

			} else if (opcode == 5) {
				int len = buffer.readUnsignedByte();
				if (len > 0) {
					if (anIntArray773 != null && !lowMem) {
						buffer.currentOffset += 2 * len;
					} else {
						anIntArray776 = null;
						anIntArray773 = new int[len];
						for (int i = 0; i < len; i++) {
							anIntArray773[i] = buffer.readUnsignedWord();
						}
					}
				}

			} else if (opcode == 14) {
				xLength = buffer.readUnsignedByte();

			} else if (opcode == 15) {
				yLength = buffer.readUnsignedByte();

			} else if (opcode == 17) {
				aBoolean767 = false; // interactType = 0
				aBoolean757 = false;

			} else if (opcode == 18) {
				aBoolean757 = false;

			} else if (opcode == 19) {
				hasActionsFlag = buffer.readUnsignedByte();  // 0/1
				int1 = hasActionsFlag;                       // keep your existing usage
				hasActions = (hasActionsFlag == 1);

			} else if (opcode == 21) {
				aBoolean762 = true;

			} else if (opcode == 22) {
				aBoolean769 = true; // mergeNormals

			} else if (opcode == 23) {
				aBoolean764 = true;

			} else if (opcode == 24) {
				anInt781 = buffer.readUnsignedWord();
				if (anInt781 == 65535) anInt781 = -1;

			} else if (opcode == 27) {
				aBoolean767 = true; // interactType = 1

			} else if (opcode == 28) {
				anInt775 = buffer.readUnsignedByte();

			} else if (opcode == 29) {
				aByte737 = buffer.readSignedByte();

			} else if (opcode == 39) {
				aByte742 = buffer.readSignedByte();

			} else if (opcode >= 30 && opcode < 39) {
				if (actions == null) actions = new String[10]; // keep your size
				actions[opcode - 30] = buffer.readString();
				if ("hidden".equalsIgnoreCase(actions[opcode - 30])) {
					actions[opcode - 30] = null;
				}

			} else if (opcode == 40) {
				int len = buffer.readUnsignedByte();
				originalModelColors = new int[len];
				modifiedModelColors = new int[len];
				for (int i = 0; i < len; i++) {
					modifiedModelColors[i] = buffer.readUnsignedWord();
					originalModelColors[i] = buffer.readUnsignedWord();
				}

			} else if (opcode == 41) {
				int len = buffer.readUnsignedByte();
				// you don't store textures server-side; still must consume:
				for (int i = 0; i < len; i++) {
					buffer.readUnsignedWord();
					buffer.readUnsignedWord();
				}

			} else if (opcode == 61) {
				opcode61 = buffer.readUnsignedWord();

			} else if (opcode == 62) {
				aBoolean751 = true; // inverted

			} else if (opcode == 64) {
				aBoolean779 = false; // clipped = false in your naming

			} else if (opcode == 65) {
				anInt748 = buffer.readUnsignedWord();

			} else if (opcode == 66) {
				anInt772 = buffer.readUnsignedWord();

			} else if (opcode == 67) {
				anInt740 = buffer.readUnsignedWord();

			} else if (opcode == 68) {
				anInt758 = buffer.readUnsignedWord();

			} else if (opcode == 69) {
				anInt768 = buffer.readUnsignedByte();

			} else if (opcode == 70) {
				anInt738 = buffer.readSignedWord();

			} else if (opcode == 71) {
				anInt745 = buffer.readSignedWord();

			} else if (opcode == 72) {
				anInt783 = buffer.readSignedWord();

			} else if (opcode == 73) {
				aBoolean736 = true;

			} else if (opcode == 74) {
				aBoolean766 = true;

			} else if (opcode == 75) {
				anInt760 = buffer.readUnsignedByte(); // supportItems

			} else if (opcode == 77 || opcode == 92) {
				anInt774 = buffer.readUnsignedWord();
				if (anInt774 == 65535) anInt774 = -1;

				anInt749 = buffer.readUnsignedWord();
				if (anInt749 == 65535) anInt749 = -1;

				int extra = -1;
				if (opcode == 92) {
					extra = buffer.readUnsignedWord();
					if (extra == 65535) extra = -1;
				}

				int j1 = buffer.readUnsignedByte();
				childrenIDs = new int[j1 + 2];

				for (int j2 = 0; j2 <= j1; j2++) {
					int child = buffer.readUnsignedWord();
					childrenIDs[j2] = (child == 65535) ? -1 : child;
				}

				childrenIDs[j1 + 1] = extra;

			} else if (opcode == 78) {
				// NEW: 2 + 1 + 1 bytes (your old code consumed only 3)
				buffer.readUnsignedWord();
				buffer.readUnsignedByte();
				buffer.readUnsignedByte(); // field2130 byte

			} else if (opcode == 79) {
				// Ambient sound range/list: 2 + 2 + 1 + 1 + 1 + (len * 2).
				buffer.readUnsignedWord();
				buffer.readUnsignedWord();
				buffer.readUnsignedByte();
				buffer.readUnsignedByte();
				int len = buffer.readUnsignedByte();
				buffer.currentOffset += len * 2;

			} else if (opcode == 81) {
				buffer.readUnsignedByte();

			} else if (opcode == 82) {
				anInt746 = buffer.readUnsignedWord();

			} else if (opcode == 88) {
				// hardshadow=no, visual only

			} else if (opcode == 89) {
				boolean3 = false; // randomAnimStart = false

			} else if (opcode == 90) {
				// no payload

			} else if (opcode == 91) {
				buffer.readUnsignedByte();

			} else if (opcode == 93) {
				buffer.readUnsignedByte();
				buffer.readUnsignedWord();
				buffer.readUnsignedByte();
				buffer.readUnsignedWord();

			} else if (opcode == 94) {
				// no payload

			} else if (opcode == 95 || opcode == 96) {
				buffer.readUnsignedByte();

			} else if (opcode == 97 || opcode == 98) {
				// no payload

			} else if (opcode == 99 || opcode == 100) {
				buffer.currentOffset += 3;

			} else if (opcode == 101) {
				buffer.readUnsignedByte();

			} else if (opcode == 102) {
				buffer.readUnsignedWord();

			} else if (opcode == 103) {
				// occlude=no, visual only

			} else if (opcode == 104) {
				buffer.readUnsignedByte();

			} else if (opcode == 105) {
				// no payload

			} else if (opcode == 106) {
				int len = buffer.readUnsignedByte();
				buffer.currentOffset += 2 + len * 3;

			} else if (opcode == 107) {
				buffer.readUnsignedWord();

			} else if (opcode >= 150 && opcode < 155) {
				if (actions == null) actions = new String[10];
				actions[opcode - 150] = buffer.readString();
				if ("hidden".equalsIgnoreCase(actions[opcode - 150])) {
					actions[opcode - 150] = null;
				}

			} else if (opcode == 155) {
				buffer.readString();

			} else if (opcode == 160) {
				int len = buffer.readUnsignedByte();
				for (int i = 0; i < len; i++) {
					buffer.readUnsignedWord();
				}

			} else if (opcode == 249) {
				// NEW: params block (must consume or you'll desync)
				int length = buffer.readUnsignedByte();
				for (int i = 0; i < length; i++) {
					boolean isString = buffer.readUnsignedByte() == 1;
					buffer.read24BitInt(); // key
					if (isString) {
						buffer.readOSRSString(); // 0-terminated
					} else {
						buffer.readInt(); // int value (4 bytes)
					}
				}
			} else {
				throw new IllegalStateException("Unknown object definition opcode " + opcode
						+ " for object " + type + " at loc.dat offset " + (buffer.currentOffset - 1));
			}
		}

		// postDecode behavior: ONLY compute if opcode 19 wasn't present
		if (hasActionsFlag == -1) {
			boolean computed = false;

			if (anIntArray773 != null && (anIntArray776 == null || anIntArray776[0] == 10)) {
				computed = true;
			}

			if (!computed && actions != null) {
				for (int i = 0; i < actions.length; i++) {
					if (actions[i] != null) {
						computed = true;
						break;
					}
				}
			}

			hasActions = computed;
		}

		if (aBoolean766) {
			aBoolean767 = false;
			aBoolean757 = false;
		}

		applyClippingOverrides();

		if (anInt760 == -1) {
			anInt760 = aBoolean767 ? 1 : 0;
		}
	}

	private void applyClippingOverrides() {
		if (bundledWalkClipping != null && type >= 0 && type < bundledWalkClipping.length
				&& bundledWalkClipping[type] && !aBoolean767) {
			aBoolean767 = true;
			aBoolean757 = bundledProjectileClipping[type];
		}
		if (type == 980 || type == 997 || type == 1007 || type == 1008) {
			aBoolean767 = true;
			aBoolean757 = false;
		}
		if (type == 3007) {
			aBoolean767 = true;
			aBoolean757 = false;
		}
	}

	private void readValues_old(ByteStreamExt buffer) {
		int i = -1;
		label0: do {
			int opcode;

			opcode = buffer.readUnsignedByte();
			if (opcode == 0)
				break label0;
			if (opcode == 1) {
				int modelLength = buffer.readUnsignedByte();
				if (modelLength > 0) {
					anIntArray773 = new int[modelLength];
					anIntArray776 = new int[modelLength];
					for (int i2 = 0; i2 < modelLength; i2++) {
						anIntArray773[i2] = buffer.readUnsignedWord();
						anIntArray776[i2] = buffer.readUnsignedByte();
					}
				} else {
					stream.currentOffset += modelLength * 3;
				}
			} else if (opcode == 2)
				name = buffer.readString();
			/*else if (opcode == 3)
				description = buffer.readString();*/
			else if (opcode == 5) {
				int length = buffer.readUnsignedByte();
				if (length > 0) {
					anIntArray776 = null;
					anIntArray773 = new int[length];
					for (int l1 = 0; l1 < length; l1++)
						anIntArray773[l1] = buffer.readUnsignedWord();
				} else {
					stream.currentOffset += length * 2;
				}
			} else if (opcode == 14)
				xLength = buffer.readUnsignedByte();
			else if (opcode == 15)
				yLength = buffer.readUnsignedByte();
			else if (opcode == 17) {
				aBoolean767 = false;
				aBoolean757 = false;
			}
			else if (opcode == 18)
				aBoolean757 = false;
			else if (opcode == 19) {
				int1 = buffer.readUnsignedByte();
				if (int1 == 1)
					hasActions = true;
			} else if (opcode == 21)
				aBoolean762 = true;
			else if (opcode == 22)
				aBoolean769 = true;
			else if (opcode == 23)
				aBoolean764 = true;
			else if (opcode == 24) {
				anInt781 = buffer.readUnsignedWord();
				if (anInt781 == 65535)
					anInt781 = -1;
			} else if (opcode == 28)
				anInt775 = buffer.readUnsignedByte();
			else if (opcode == 29)
				aByte737 = buffer.readSignedByte();
			else if (opcode == 39)
				aByte742 = buffer.readSignedByte();
			else if (opcode >= 30 && opcode < 39) {
				if (actions == null)
					actions = new String[10];
				actions[opcode - 30] = buffer.readString();
				if (actions[opcode - 30].equalsIgnoreCase("hidden"))
					actions[opcode - 30] = null;
			} else if (opcode == 40) {
				int i1 = buffer.readUnsignedByte();
				originalModelColors = new int[i1];
				modifiedModelColors = new int[i1];
				for (int i2 = 0; i2 < i1; i2++) {
					modifiedModelColors[i2] = buffer.readUnsignedWord();
					originalModelColors[i2] = buffer.readUnsignedWord();
				}
			} else if (opcode == 41) {
				int length = buffer.readUnsignedByte();
				// originalTexture = new short[length];
				// modifiedTexture = new short[length];
				for (int textureId = 0; textureId < length; textureId++) {
					/* originalTexture[textureId] = (short) */buffer.readUnsignedWord();
					/* modifiedTexture[textureId] = (short) */buffer.readUnsignedWord();
				}
			} else if (opcode == 61)
				opcode61 = buffer.readUnsignedWord();
			else if (opcode == 62)
				aBoolean751 = true;
			else if (opcode == 64)
				aBoolean779 = false;
			else if (opcode == 65)
				anInt748 = stream.readUnsignedWord();
			else if (opcode == 66)
				anInt772 = stream.readUnsignedWord();
			else if (opcode == 67)
				anInt740 = stream.readUnsignedWord();
			else if (opcode == 68)
				anInt758 = buffer.readUnsignedWord();
			else if (opcode == 69)
				anInt768 = buffer.readUnsignedByte();
			else if (opcode == 70)
				anInt738 = buffer.readSignedWord();
			else if (opcode == 71)
				anInt745 = buffer.readSignedWord();
			else if (opcode == 72)
				anInt783 = buffer.readSignedWord();
			else if (opcode == 73)
				aBoolean736 = true;
			else if (opcode == 74) {
				aBoolean766 = true;
			} else if (opcode == 75) {
				stream.readUnsignedByte();
			} else if (opcode == 77 || opcode == 92) {
				anInt774 = buffer.readUnsignedWord();
				if (anInt774 == 65535)
					anInt774 = -1;
				anInt749 = buffer.readUnsignedWord();
				if (anInt749 == 65535)
					anInt749 = -1;
				int var3 = -1;
				if(opcode == 92) var3 = buffer.readUnsignedWord();
				int j1 = buffer.readUnsignedByte();
				childrenIDs = new int[j1 + 1];
				for (int j2 = 0; j2 <= j1; j2++) {
					childrenIDs[j2] = buffer.readUnsignedWord();
					if (childrenIDs[j2] == 65535)
						childrenIDs[j2] = -1;
				}
			} else if(opcode == 78) {//ambient sound
				buffer.readUnsignedWord();
				buffer.readUnsignedByte();
			} else if(opcode == 79) {
				buffer.currentOffset += 5;
				int len = stream.readUnsignedByte();
				buffer.currentOffset += len * 2;
			} else if(opcode == 81) {
				buffer.readUnsignedByte();
			} else if(opcode == 82) {
				anInt746 =buffer.readUnsignedWord();
			} else if (opcode == 89) {
				this.boolean3 = false;
			}
		} while (true);
        hasActions = anIntArray773 != null && (anIntArray776 == null || anIntArray776[0] == 10);
        if (actions != null) hasActions = true;
        if (aBoolean766) {
			aBoolean767 = false;
			aBoolean757 = false;
		}
		if (anInt760 == -1)
			anInt760 = aBoolean767 ? 1 : 0;
	}

	public boolean clippedDecoration() {
		return aBoolean736 || int1 != 0 || aBoolean767;
	}

	private ObjectDef() {
		type = -1;
	}

	public boolean hasActions() {
		return hasActions;
	}

	public boolean hasName() {
		return name != null && name.length() > 1;
	}

	public boolean solid() {
		return aBoolean779;
	}

	public int xLength() {
		return xLength;
	}

	public int yLength() {
		return yLength;
	}

	public boolean aBoolean767() {
		return aBoolean767;
	}

	boolean aBoolean766;
	public boolean aBoolean736;
	public String name;
	public int xLength;
	public int anInt746;
	private int[] originalModelColors;
	public int anInt749;
	public static boolean lowMem;
	public int type;
	public boolean aBoolean757;
	public int anInt758;
	public int[] childrenIDs;
	public int yLength;
	public boolean aBoolean762;
	public boolean aBoolean764;
	public boolean aBoolean767;
	public int walkType = 2;
	public int anInt768;
	private static int cacheIndex;
	private int[] anIntArray773;
	public int anInt774;
	public int anInt775;
	public int anInt738;
	public int anInt740; // Width
	public int anInt745;
	public int anInt783;
	private boolean field3621;
	public int anInt772; // Height
	private int[] anIntArray776;
	public int anInt760;
	public String description;
	public boolean hasActions;
	public boolean aBoolean779;
	public byte aByte737;
	public byte aByte742;
	public boolean aBoolean769;
	public int anInt748; // Thickness
	public boolean aBoolean751;
	public int anInt781;
	public static int totalObjects;
	private static ObjectDef[] cache;
	private int[] modifiedModelColors;
	public String[] actions;

}
