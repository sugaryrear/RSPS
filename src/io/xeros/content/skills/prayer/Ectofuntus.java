package io.xeros.content.skills.prayer;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Ectofuntus prayer training: slime collection, bone grinding, worship, and ecto-token exchange.
 */
public class Ectofuntus {

	public static final int REGULAR_BONEMEAL = 4255;
	public static final int BAT_BONEMEAL = 4256;
	public static final int BIG_BONEMEAL = 4257;
	public static final int BURNT_BONEMEAL = 4258;
	public static final int BURNT_JOGRE_BONEMEAL = 4259;
	public static final int BABY_DRAGON_BONEMEAL = 4260;
	public static final int DRAGON_BONEMEAL = 4261;
	public static final int WOLF_BONEMEAL = 4262;
	public static final int SMALL_NINJA_BONEMEAL = 4263;
	public static final int MEDIUM_NINJA_BONEMEAL = 4264;
	public static final int GORILLA_BONEMEAL = 4265;
	public static final int BEARDED_GORILLA_BONEMEAL = 4266;
	public static final int MONKEY_BONEMEAL = 4267;
	public static final int SMALL_ZOMBIE_MONKEY_BONEMEAL = 4268;
	public static final int LARGE_ZOMBIE_MONKEY_BONEMEAL = 4269;
	public static final int SKELETON_BONEMEAL = 4270;
	public static final int JOGRE_BONEMEAL = 4271;
	public static final int DAGANNOTHKING_BONEMEAL = 6728;
	public static final int WYVERN_BONEMEAL = 6810;
	public static final int LAVA_DRAGON_BONEMEAL = 11922;
	public static final int SUPERIOR_DRAGON_BONEMEAL = 22116;
	public static final int WYRM_BONEMEAL = 22754;
	public static final int DRAKE_BONEMEAL = 22756;
	public static final int HYDRA_BONEMEAL = 22758;
	public static final int BABY_DRAGON_BONEMEAL_28984 = 28984;
	public static final int STRYKEWYRM_BONEMEAL = 31333;
	public static final int FROST_DRAGON_BONEMEAL = 31335;

	/** Fayrg / Raurg / Ourg / Zogre bonemeals (standard OSRS ids). */
	public static final int ZOGRE_BONEMEAL = 4852;
	public static final int FAYRG_BONEMEAL = 4853;
	public static final int RAURG_BONEMEAL = 4854;
	public static final int OURG_BONEMEAL = 4855;

	public static final int EMPTY_BUCKET = Items.BUCKET;
	public static final int BUCKET_OF_SLIME = Items.BUCKET_OF_SLIME;
	public static final int EMPTY_POT = Items.POT;
	public static final int ECTO_TOKEN = Items.ECTO_TOKEN;

	public static final int SLIME_POOL_OBJECT = 17119;
	public static final int BONE_GRINDER_OBJECT = 16655;
	public static final int ECTOFUNTUS_OBJECT = 16648;
	public static final int GHOST_DISCIPLE_NPC = 2988;

	public static final int FILL_BUCKET_ANIM = 4471;
	public static final int GRIND_BONES_ANIM = 1649;
	public static final int WORSHIP_ANIM = 1651;

	public static final int TOKENS_PER_WORSHIP = 5;

	/**
	 * Bone id -> bonemeal id and worship XP.
	 */
	public enum EctoBone {
		REGULAR(Items.BONES, REGULAR_BONEMEAL, 18),
		BURNT(Items.BURNT_BONES, BURNT_BONEMEAL, 18),
		BAT(Items.BAT_BONES, BAT_BONEMEAL, 21.2),
		BIG(Items.BIG_BONES, BIG_BONEMEAL, 60),
		BABY_DRAGON(Items.BABYDRAGON_BONES, BABY_DRAGON_BONEMEAL, 120),
		DRAGON(Items.DRAGON_BONES, DRAGON_BONEMEAL, 288),
		WOLF(Items.WOLF_BONES, WOLF_BONEMEAL, 18),
		JOGRE(Items.JOGRE_BONES, JOGRE_BONEMEAL, 60),
		BURNT_JOGRE(Items.BURNT_JOGRE_BONES, BURNT_JOGRE_BONEMEAL, 60),
		MONKEY(Items.MONKEY_BONES, MONKEY_BONEMEAL, 20),
		SMALL_NINJA(Items.MONKEY_BONES_2, SMALL_NINJA_BONEMEAL, 20),
		MEDIUM_NINJA(Items.MONKEY_BONES_3, MEDIUM_NINJA_BONEMEAL, 20),
		GORILLA(Items.MONKEY_BONES_4, GORILLA_BONEMEAL, 20),
		BEARDED_GORILLA(Items.MONKEY_BONES_5, BEARDED_GORILLA_BONEMEAL, 20),
		SMALL_ZOMBIE_MONKEY(Items.MONKEY_BONES_6, SMALL_ZOMBIE_MONKEY_BONEMEAL, 20),
		LARGE_ZOMBIE_MONKEY(Items.MONKEY_BONES_7, LARGE_ZOMBIE_MONKEY_BONEMEAL, 20),
		ZOGRE(Items.ZOGRE_BONES, ZOGRE_BONEMEAL, 90),
		FAYRG(Items.FAYRG_BONES, FAYRG_BONEMEAL, 336),
		RAURG(Items.RAURG_BONES, RAURG_BONEMEAL, 384),
		OURG(Items.OURG_BONES, OURG_BONEMEAL, 560),
		DAGANNOTH(Items.DAGANNOTH_BONES, DAGANNOTHKING_BONEMEAL, 500),
		WYVERN(Items.WYVERN_BONES, WYVERN_BONEMEAL, 288),
		LAVA_DRAGON(Items.LAVA_DRAGON_BONES, LAVA_DRAGON_BONEMEAL, 340),
		SUPERIOR_DRAGON(Items.SUPERIOR_DRAGON_BONES, SUPERIOR_DRAGON_BONEMEAL, 600),
		WYRM(Items.WYRM_BONES, WYRM_BONEMEAL, 200),
		DRAKE(Items.DRAKE_BONES, DRAKE_BONEMEAL, 320),
		HYDRA(Items.HYDRA_BONES, HYDRA_BONEMEAL, 440),
		WYRMLING(Items.WYRMLING_BONES, BABY_DRAGON_BONEMEAL_28984, 120),
		STRYKEWYRM(Items.STRYKEWYRM_BONES, STRYKEWYRM_BONEMEAL, 200),
		FROST_DRAGON(Items.FROST_DRAGON_BONES, FROST_DRAGON_BONEMEAL, 400),
		;

		private final int boneId;
		private final int bonemealId;
		private final double worshipXp;

		EctoBone(int boneId, int bonemealId, double worshipXp) {
			this.boneId = boneId;
			this.bonemealId = bonemealId;
			this.worshipXp = worshipXp;
		}

		public int getBoneId() {
			return boneId;
		}

		public int getBonemealId() {
			return bonemealId;
		}

		public double getWorshipXp() {
			return worshipXp;
		}
	}

	private static final Map<Integer, EctoBone> BY_BONE_ID = new HashMap<>();
	private static final Map<Integer, EctoBone> BY_BONEMEAL_ID = new HashMap<>();

	static {
		for (EctoBone bone : EctoBone.values()) {
			BY_BONE_ID.put(bone.getBoneId(), bone);
			BY_BONEMEAL_ID.put(bone.getBonemealId(), bone);
		}
	}

	public static Optional<EctoBone> forBoneId(int boneId) {
		return Optional.ofNullable(BY_BONE_ID.get(boneId));
	}

	public static Optional<EctoBone> forBonemealId(int bonemealId) {
		return Optional.ofNullable(BY_BONEMEAL_ID.get(bonemealId));
	}

	public static boolean isBonemeal(int itemId) {
		return BY_BONEMEAL_ID.containsKey(itemId);
	}

	/**
	 * Handles item-on-object for the slime pool and bone grinder.
	 *
	 * @return true if this object/item combination was handled
	 */
	public static boolean handleItemOnObject(Player player, int objectId, int itemId) {
		if (objectId == SLIME_POOL_OBJECT) {
			return fillBucketWithSlime(player, itemId);
		}
		if (objectId == BONE_GRINDER_OBJECT) {
			return grindBones(player, itemId);
		}
		return false;
	}

	/**
	 * Object option 1 on the Ectofuntus (worship).
	 *
	 * @return true if the object was handled
	 */
	public static boolean handleObjectOption(Player player, int objectId) {
		if (objectId != ECTOFUNTUS_OBJECT) {
			return false;
		}
		worship(player);
		return true;
	}

	/**
	 * Talk to the ghost disciple to exchange worships for ecto-tokens.
	 *
	 * @return true if the NPC was handled
	 */
	public static boolean handleNpcOption(Player player, int npcId) {
		if (npcId != GHOST_DISCIPLE_NPC) {
			return false;
		}
		openTokenExchange(player);
		return true;
	}

	private static boolean fillBucketWithSlime(Player player, int itemId) {
		if (itemId != EMPTY_BUCKET) {
			return false;
		}
		if (!player.getItems().playerHasItem(EMPTY_BUCKET, 1)) {
			return true;
		}
		player.getItems().deleteItem2(EMPTY_BUCKET, 1);
		player.getItems().addItem(BUCKET_OF_SLIME, 1);
		player.startAnimation(FILL_BUCKET_ANIM);
		player.sendMessage("You fill the bucket with ectoplasm.");
		return true;
	}

	private static boolean grindBones(Player player, int itemId) {
		Optional<EctoBone> boneOpt = forBoneId(itemId);
		if (boneOpt.isEmpty()) {
			// Still consume the click for non-bones on this object only if it's a known bone from prayer bury list without mapping
			if (Prayer.isOperableBone(itemId).isPresent()) {
				player.sendMessage("You can't grind these bones here.");
				return true;
			}
			return false;
		}
		if (!player.getItems().playerHasItem(itemId, 1)) {
			return true;
		}
		if (!player.getItems().playerHasItem(EMPTY_POT, 1)) {
			player.sendMessage("You need a pot to collect the bonemeal.");
			return true;
		}

		EctoBone bone = boneOpt.get();
		String boneName = getItemName(itemId).toLowerCase();

		player.getItems().deleteItem2(itemId, 1);
		player.getItems().deleteItem2(EMPTY_POT, 1);
		player.getItems().addItem(bone.getBonemealId(), 1);
		player.startAnimation(GRIND_BONES_ANIM);
		player.sendMessage("You wind the grinder handle.");
		player.sendMessage("Some crushed " + boneName + " pour into the bin.");
		player.sendMessage("You fill a pot with crushed " + boneName + ".");
		return true;
	}

	private static void worship(Player player) {
		Optional<EctoBone> bonemeal = findBonemealInInventory(player);
		if (bonemeal.isEmpty()) {
			player.sendMessage("You need a pot of bonemeal and a bucket of slime to worship the Ectofuntus.");
			return;
		}
		if (!player.getItems().playerHasItem(BUCKET_OF_SLIME, 1)) {
			player.sendMessage("You need a bucket of slime to worship the Ectofuntus.");
			return;
		}

		EctoBone bone = bonemeal.get();
		player.getItems().deleteItem2(bone.getBonemealId(), 1);
		player.getItems().deleteItem2(BUCKET_OF_SLIME, 1);
		player.startAnimation(WORSHIP_ANIM);
		player.getPA().addSkillXPMultiplied(bone.getWorshipXp(), Skill.PRAYER.getId(), true);
		player.ectofuntusWorships++;
		player.sendMessage("You worship the Ectofuntus and gain some prayer experience.");
		player.sendMessage("You now have " + player.ectofuntusWorships + " worship"
				+ (player.ectofuntusWorships == 1 ? "" : "s") + ".");
	}

	private static Optional<EctoBone> findBonemealInInventory(Player player) {
		for (EctoBone bone : EctoBone.values()) {
			if (player.getItems().playerHasItem(bone.getBonemealId(), 1)) {
				return Optional.of(bone);
			}
		}
		return Optional.empty();
	}

	private static void openTokenExchange(Player player) {
		player.start(new DialogueBuilder(player)
				.setNpcId(GHOST_DISCIPLE_NPC)
				.setExpression(DialogueExpression.CALM)
				.player("Can I exchange my worships for ecto tokens?")
				.npc("For sure here you go!")
				.exit(Ectofuntus::exchangeWorships));
	}

	private static void exchangeWorships(Player player) {
		int worships = player.ectofuntusWorships;
		if (worships <= 0) {
			player.sendMessage("You don't have any worships to exchange.");
			player.getPA().closeAllWindows();
			return;
		}
		int tokens = worships * TOKENS_PER_WORSHIP;
		player.ectofuntusWorships = 0;
		player.getItems().addItem(ECTO_TOKEN, tokens);
		player.sendMessage("You exchange " + worships + " worship" + (worships == 1 ? "" : "s")
				+ " for " + tokens + " ecto-tokens.");
		player.getPA().closeAllWindows();
	}

	private static String getItemName(int itemId) {
		ItemDef def = ItemDef.forId(itemId);
		return def == null ? "bones" : def.getName();
	}
}
