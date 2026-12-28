package io.xeros.content.bosses.dukesucellus;

import io.xeros.Server;
import io.xeros.content.instances.InstanceConfiguration;
import io.xeros.content.instances.impl.LegacySoloPlayerInstance;
import io.xeros.content.skills.mining.Pickaxe;
import io.xeros.content.skills.Skill;
import io.xeros.model.Animation;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.ImmutableItem;
import io.xeros.model.items.ItemOnItemHandlerRegistry;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.model.entity.player.packets.objectoptions.ObjectOptionHandlerRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DukeSucellus extends LegacySoloPlayerInstance {
    public static final int ENTRY_OBJECT = 49138;
    public static final int EXIT_OBJECT = 47565;
    public static final int LEAVE_OBJECT = 47566;

    public static final int SLEEPING_NPC = 12167;
    public static final int AWAKE_NPC = 12191;
    public static final int DEAD_NPC = 12192;

    public static final int MUSCA = 28341;
    public static final int MUSCA_POWDER = 28342;
    public static final int ARDER = 28345;
    public static final int ARDER_POWDER = 28346;
    public static final int SALT = 28349;
    public static final int POISON = 28351;
    public static final int PESTLE = 233;
    public static final int PICKAXE = 1267;
    private static final int MAX_RESOURCE_PICKS = 8;
    private static final int RECIPE_AMOUNT = 6;
    private static final int FERMENT_TICKS = 6;
    private static final int POISON_METER = 200;
    private static final int POISON_PER_DOSE = 125;
    private static final int POWDER_PER_DOSE = 5;
    private static final int INACTIVE_MUSCA = 47532;
    private static final int INACTIVE_ARDER = 47534;
    private static final int INACTIVE_SALT = 47523;
    private static final int INACTIVE_VAT = 47537;
    private static final int TAKEN_PESTLE = 47567;
    private static final int TAKEN_PICKAXE = 47568;
    private static final int[] EYE_IDS = {47544, 47545, 47546, 47546, 47544, 47545};
    private static final int[][] EYE_TILES = {
            {3028, 6445}, {3028, 6441}, {3028, 6449},
            {3049, 6445}, {3049, 6441}, {3049, 6449}
    };
    private static final int[] EYE_FACES = {3, 3, 3, 1, 1, 1};
    private static boolean initialized;

    private final Map<Integer, Integer> pickedResources = new HashMap<>();
    private final Map<String, Vat> vats = new HashMap<>();
    private final Map<String, GlobalObject> roomObjects = new HashMap<>();
    private final Player owner;
    private DukeSucellusNPC boss;
    private int tick;
    private int poisonMeter;
    private int lastPowderFeedTick = -1;
    private boolean respawnScheduled;
    private boolean pestleTaken;
    private boolean pickaxeTaken;
    private boolean awake;

    public DukeSucellus(Player player, Boundary boundary) {
        super(InstanceConfiguration.CLOSE_ON_EMPTY_RESPAWN, player, boundary);
        owner = player;
    }

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;
        for (int id : new int[]{ENTRY_OBJECT, EXIT_OBJECT, LEAVE_OBJECT, 47560, 47561, 47522, 47523,
                47524, 47525, 47528, 47529, 47532, 47534, 47536, 47537, 47539, 47567, 47568}) {
            ObjectOptionHandlerRegistry.register(id, DukeSucellus::handleObjectOption);
        }
        ItemOnItemHandlerRegistry.register(DukeSucellus::grindMushroom);
    }

    public static boolean isDukeSucellus(int npcId) {
        return npcId == 12166 || npcId == SLEEPING_NPC || npcId == AWAKE_NPC || npcId == DEAD_NPC
                || npcId == 12193 || npcId == 12194 || npcId == 12195 || npcId == 12196;
    }

    private static boolean handleObjectOption(Player player, int option, GlobalObject object) {
        if (object.getObjectId() == ENTRY_OBJECT) {
            if (option != 1) {
                return false;
            }
            if (player.getInstance() != null) {
                player.sendMessage("You are already inside an instance.");
                return true;
            }
            enter(player);
            return true;
        }
        if (!(player.getInstance() instanceof DukeSucellus instance)) {
            return false;
        }
        if (object.getObjectId() == EXIT_OBJECT || object.getObjectId() == LEAVE_OBJECT) {
            if (option == 1) {
                instance.leave();
                return true;
            }
            return false;
        }
        return instance.interactWithObject(player, option, object);
    }

    private static void enter(Player player) {
        DukeSucellus instance = new DukeSucellus(player, Boundary.DUKE_INSTANCE);
        instance.add(player);
        player.getPA().resetFollow();
        player.getPA().resetVariables();
        player.moveTo(new Position(3039, 6434, instance.getHeight()));
        instance.placeRoomObjects();
        instance.spawnBoss();
        instance.startProcess();
    }

    private static boolean grindMushroom(Player player, int used, int with, int usedSlot, int withSlot) {
        if (!(player.getInstance() instanceof DukeSucellus instance)) {
            return false;
        }
        int raw = used == ARDER || with == ARDER ? ARDER : used == MUSCA || with == MUSCA ? MUSCA : -1;
        int other = raw == used ? with : used;
        if (raw == -1 || other != PESTLE || instance.awake) {
            return false;
        }
        if (!player.getItems().playerHasItem(raw, 1) || !player.getItems().playerHasItem(PESTLE, 1)) {
            return true;
        }
        int powder = raw == ARDER ? ARDER_POWDER : MUSCA_POWDER;
        int herbLevel = player.playerLevel[Skill.HERBLORE.getId()];
        int amount = Math.max(1, Math.min(6, (herbLevel - 20) / 10));
        if (!give(player, powder, amount)) {
            return true;
        }
        player.getItems().deleteItem2(raw, 1);
        player.startAnimation(new Animation(364));
        player.sendMessage("You grind the mushroom into dust.");
        return true;
    }

    private void placeRoomObjects() {
        addRoomObject(47536, 3034, 6438, 3);
        addRoomObject(47536, 3043, 6438, 1);
        addRoomObject(47560, 3034, 6434, 1);
        addRoomObject(47561, 3044, 6434, 1);
        addRoomObject(47524, 3048, 6453, 0);
        addRoomObject(47528, 3030, 6453, 0);
        addRoomObject(47522, 3033, 6448, 2);
        addRoomObject(47522, 3043, 6448, 0);
        for (int index = 0; index < EYE_IDS.length; index++) {
            addRoomObject(EYE_IDS[index], EYE_TILES[index][0], EYE_TILES[index][1], EYE_FACES[index]);
        }
        addRoomObject(LEAVE_OBJECT, 3039, 6433, 3);
        refreshPreparationObjects();
    }

    private GlobalObject object(int id, int x, int y, int face) {
        return new GlobalObject(id, x, y, getHeight(), face, 10, -1).setInstance(this);
    }

    private void addRoomObject(int id, int x, int y, int face) {
        GlobalObject object = object(id, x, y, face);
        roomObjects.put(objectKey(x, y), object);
        Server.getGlobalObjects().add(object);
    }

    private static String objectKey(int x, int y) {
        return x + ":" + y;
    }

    private void replaceRoomObject(int x, int y, int id) {
        GlobalObject current = roomObjects.get(objectKey(x, y));
        if (current == null || current.getObjectId() == id) {
            return;
        }
        GlobalObject replacement = object(id, x, y, current.getFace());
        Server.getGlobalObjects().replace(current, replacement);
        roomObjects.put(objectKey(x, y), replacement);
    }

    private void refreshPreparationObjects() {
        replaceRoomObject(3039, 6433, awake ? EXIT_OBJECT : LEAVE_OBJECT);
        boolean busy = isBusy();
        replaceRoomObject(3030, 6453, busy || pickedResources.getOrDefault(47528, 0) >= MAX_RESOURCE_PICKS
                ? (busy ? INACTIVE_ARDER : 47529) : 47528);
        replaceRoomObject(3048, 6453, busy || pickedResources.getOrDefault(47524, 0) >= MAX_RESOURCE_PICKS
                ? (busy ? INACTIVE_MUSCA : 47525) : 47524);
        replaceRoomObject(3033, 6448, busy ? INACTIVE_SALT : 47522);
        replaceRoomObject(3043, 6448, busy ? INACTIVE_SALT : 47522);
        replaceRoomObject(3034, 6434, busy || pestleTaken ? TAKEN_PESTLE : 47560);
        replaceRoomObject(3044, 6434, busy || pickaxeTaken ? TAKEN_PICKAXE : 47561);
        for (int index = 0; index < EYE_IDS.length; index++) {
            replaceRoomObject(EYE_TILES[index][0], EYE_TILES[index][1], EYE_IDS[index] + (busy ? 3 : 0));
        }
        for (GlobalObject roomObject : new ArrayList<>(roomObjects.values())) {
            int x = roomObject.getX();
            int y = roomObject.getY();
            if (y != 6438 || x != 3034 && x != 3043) {
                continue;
            }
            Vat vat = vats.get(objectKey(x, y));
            int objectId = busy ? INACTIVE_VAT : vat != null && vat.ready ? 47539 : 47536;
            replaceRoomObject(x, y, objectId);
        }
    }

    private void spawnBoss() {
        boolean respawning = respawnScheduled;
        NPC spawned = NPCSpawning.spawnNpc(owner, SLEEPING_NPC, 3036, 6452, getHeight(), 0, 35, false, false);
        if (!(spawned instanceof DukeSucellusNPC duke)) {
            if (spawned != null) {
                NPCSpawning.spawn(spawned);
            }
            throw new IllegalStateException("Duke Sucellus NPC factory did not create its encounter NPC.");
        }
        boss = duke;
        boss.setEncounter(this);
        boss.revokeWalkingPrivilege = true;
        boss.applyDead = false;
        boss.needRespawn = false;
        boss.getBehaviour().setRespawn(false);
        boss.setCombatMethod(duke.createCombatMethod());
        if (respawning) {
            boss.startAnimation(new Animation(10182));
        }
        poisonMeter = 0;
        awake = false;
        respawnScheduled = false;
        lastPowderFeedTick = -1;
        pickedResources.clear();
        refreshPreparationObjects();
    }

    private void startProcess() {
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (getPlayers().isEmpty()) {
                    container.stop();
                    return;
                }
                tick++;
                processVats();
                if (!isBusy()) {
                    DukeSucellusHazards.processPreparation(DukeSucellus.this);
                }
            }
        }, 1);
    }

    private void processVats() {
        for (Vat vat : vats.values()) {
            if (!vat.ready && vat.readyAt > 0 && tick >= vat.readyAt) {
                vat.ready = true;
                if (!isBusy()) {
                    replaceRoomObject(vat.object.getX(), vat.object.getY(), 47539);
                    owner.sendMessage("A fermentation vat is ready to be emptied.");
                }
            }
        }
    }

    private boolean interactWithObject(Player player, int option, GlobalObject object) {
        int id = object.getObjectId();
        if (isBusy()) {
            return true;
        }
        switch (id) {
            case 47560:
            case 47561:
                int tool = id == 47560 ? PESTLE : PICKAXE;
                if (!player.getItems().hasItemOnOrInventory(tool) && give(player, tool, 1)) {
                    if (tool == PESTLE) {
                        pestleTaken = true;
                    } else {
                        pickaxeTaken = true;
                    }
                    refreshPreparationObjects();
                }
                return true;
            case 47524:
            case 47528:
                return pickMushroom(player, id, object);
            case 47522:
                return mineSalt(player);
            case 47523:
                player.sendMessage("This salt deposit is unavailable while Duke is awake.");
                return true;
            case 47536:
            case 47537:
                return interactWithVat(player, option, object);
            case 47539:
                return collectPoison(player, object);
            default:
                return false;
        }
    }

    private boolean pickMushroom(Player player, int objectId, GlobalObject object) {
        boolean arder = objectId == 47528;
        int item = arder ? ARDER : MUSCA;
        int depleted = arder ? 47529 : 47525;
        int count = pickedResources.getOrDefault(objectId, 0);
        if (count >= MAX_RESOURCE_PICKS) {
            player.sendMessage("These mushrooms have been picked clean.");
            return true;
        }
        if (!give(player, item, 1)) {
            return true;
        }
        player.startAnimation(new Animation(2282));
        pickedResources.put(objectId, count + 1);
        if (count + 1 == MAX_RESOURCE_PICKS) {
            replaceRoomObject(object.getX(), object.getY(), depleted);
        }
        player.sendMessage("You pick a mushroom.");
        return true;
    }

    private boolean mineSalt(Player player) {
        Pickaxe pickaxe = Pickaxe.getBestPickaxe(player);
        if (pickaxe == null) {
            player.sendMessage("You need a pickaxe you can use to mine the salt.");
            return true;
        }
        int level = player.playerLevel[Skill.MINING.getId()];
        int amount = level >= 80 ? 6 : level >= 75 ? 5 : level >= 70 ? 4 : 3;
        if (!give(player, SALT, amount)) {
            return true;
        }
        player.getPA().addSkillXP(5, Skill.MINING.getId(), true);
        player.startAnimation(new Animation(pickaxe.getAnimation()));
        player.sendMessage("You manage to mine some salt.");
        return true;
    }

    private boolean interactWithVat(Player player, int option, GlobalObject object) {
        String key = object.getX() + ":" + object.getY();
        Vat vat = vats.computeIfAbsent(key, ignored -> new Vat(object));
        if (option == 3) {
            if (vat.readyAt > 0 && !vat.ready) {
                player.sendMessage("The vat is currently fermenting.");
                return true;
            }
            if (!canGive(player, ARDER_POWDER, vat.arder) || !canGive(player, MUSCA_POWDER, vat.musca)
                    || !canGive(player, SALT, vat.salt)) {
                player.sendMessage("You don't have enough inventory space.");
                return true;
            }
            refundVat(player, vat);
            vats.remove(key);
            replaceRoomObject(object.getX(), object.getY(), 47536);
            return true;
        }
        if (option == 2) {
            player.sendMessage("Mushroom powder: " + vat.arder + " / 6, " + vat.musca + " / 6, Salax salt: " + vat.salt + " / 6.");
            return true;
        }
        if (vat.ready) {
            return collectPoison(player, object);
        }
        if (vat.readyAt > 0) {
            player.sendMessage("The vat is currently fermenting.");
            return true;
        }
        int remainingArder = RECIPE_AMOUNT - vat.arder;
        int remainingMusca = RECIPE_AMOUNT - vat.musca;
        int remainingSalt = RECIPE_AMOUNT - vat.salt;
        int addArder = Math.min(remainingArder, player.getItems().getInventoryCount(ARDER_POWDER));
        int addMusca = Math.min(remainingMusca, player.getItems().getInventoryCount(MUSCA_POWDER));
        int addSalt = Math.min(remainingSalt, player.getItems().getInventoryCount(SALT));
        int rawArder = Math.min(remainingArder - addArder, player.getItems().getInventoryCount(ARDER));
        int rawMusca = Math.min(remainingMusca - addMusca, player.getItems().getInventoryCount(MUSCA));
        if (addArder + addMusca + addSalt + rawArder + rawMusca == 0) {
            player.sendMessage("You need arder powder, musca powder, and salax salt to fill the vat.");
            return true;
        }
        if (addArder > 0) {
            player.getItems().deleteItem2(ARDER_POWDER, addArder);
        }
        if (addMusca > 0) {
            player.getItems().deleteItem2(MUSCA_POWDER, addMusca);
        }
        if (rawArder > 0) {
            player.getItems().deleteItem2(ARDER, rawArder);
        }
        if (rawMusca > 0) {
            player.getItems().deleteItem2(MUSCA, rawMusca);
        }
        if (addSalt > 0) {
            player.getItems().deleteItem2(SALT, addSalt);
        }
        vat.arder += addArder + rawArder;
        vat.musca += addMusca + rawMusca;
        vat.salt += addSalt;
        if (vat.arder == RECIPE_AMOUNT && vat.musca == RECIPE_AMOUNT && vat.salt == RECIPE_AMOUNT) {
            vat.readyAt = tick + FERMENT_TICKS;
            player.sendMessage("The mixture in the vat begins to ferment.");
        }
        return true;
    }

    private void refundVat(Player player, Vat vat) {
        if (vat.arder > 0) {
            give(player, ARDER_POWDER, vat.arder);
        }
        if (vat.musca > 0) {
            give(player, MUSCA_POWDER, vat.musca);
        }
        if (vat.salt > 0) {
            give(player, SALT, vat.salt);
        }
    }

    private boolean collectPoison(Player player, GlobalObject object) {
        String key = object.getX() + ":" + object.getY();
        Vat vat = vats.get(key);
        if (vat == null || !vat.ready) {
            player.sendMessage("The vat is currently fermenting.");
            return true;
        }
        if (!give(player, POISON, 1)) {
            return true;
        }
        vats.remove(key);
        replaceRoomObject(object.getX(), object.getY(), 47536);
        player.sendMessage("You collect some poison from the vat.");
        player.getPA().addSkillXP(10, Skill.HERBLORE.getId(), true);
        return true;
    }

    public boolean feed(Player player, int itemId) {
        if (player != owner || awake || boss == null || itemId != POISON && itemId != ARDER_POWDER && itemId != MUSCA_POWDER) {
            return false;
        }
        if (player.getItems().getInventoryCount(itemId) < 1) {
            return true;
        }
        if (itemId != POISON && tick == lastPowderFeedTick) {
            return true;
        }
        int dose = itemId == POISON ? POISON_PER_DOSE : POWDER_PER_DOSE;
        int nextMeter = Math.min(POISON_METER, poisonMeter + dose);
        if (nextMeter == poisonMeter) {
            return true;
        }
        player.getItems().deleteItem2(itemId, 1);
        poisonMeter = nextMeter;
        boss.getHealth().setCurrentHealth(poisonMeter);
        if (itemId != POISON) {
            lastPowderFeedTick = tick;
        }
        player.startAnimation(new Animation(832));
        if (poisonMeter >= POISON_METER) {
            awake = true;
            player.sendMessage("Duke is waking up.");
            CycleEventHandler.getSingleton().addEvent(boss, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    boss.requestTransform(AWAKE_NPC);
                    boss.getHealth().setMaximumHealth(485);
                    boss.getHealth().setCurrentHealth(485);
                    boss.attackTimer = 5;
                    refreshPreparationObjects();
                    player.sendMessage("Duke Sucellus awakens...");
                    container.stop();
                }
            }, 1);
        }
        return true;
    }

    public void onBossDeath(DukeSucellusNPC deadBoss) {
        if (boss != deadBoss || respawnScheduled) {
            return;
        }
        awake = false;
        respawnScheduled = true;
        refreshPreparationObjects();
        DukeSucellusHazards.clear(deadBoss);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                for (int index = 0; index < EYE_IDS.length; index++) {
                    replaceRoomObject(EYE_TILES[index][0], EYE_TILES[index][1], EYE_IDS[index] + 6);
                }
                container.stop();
            }
        }, 2);
        CycleEventHandler.getSingleton().addEvent(this, new CycleEvent() {
            @Override
            public void execute(CycleEventContainer container) {
                if (getPlayers().isEmpty()) {
                    container.stop();
                    return;
                }
                if (container.getTotalExecutions() >= 23) {
                    spawnBoss();
                    container.stop();
                }
            }
        }, 1);
    }

    public Player getOwner() {
        return owner;
    }

    public boolean isAwake() {
        return awake;
    }

    boolean isBusy() {
        return awake || respawnScheduled;
    }

    public int getTick() {
        return tick;
    }

    private void leave() {
        owner.moveTo(new Position(3039, 6432, 0));
        dispose();
    }

    @Override
    public void onDispose() {
        CycleEventHandler.getSingleton().stopEvents(this);
        clearSupplies(owner);
        if (boss != null && boss.isRegistered()) {
            boss.needRespawn = false;
        }
    }

    private static void clearSupplies(Player player) {
        for (int id : new int[]{ARDER, MUSCA, ARDER_POWDER, MUSCA_POWDER, SALT, POISON}) {
            int amount = player.getItems().getInventoryCount(id);
            if (amount > 0) {
                player.getItems().deleteItem2(id, amount);
            }
        }
    }

    private static boolean give(Player player, int itemId, int amount) {
        if (!canGive(player, itemId, amount)) {
            player.sendMessage("You don't have enough inventory space.");
            return false;
        }
        return player.getInventory().addToInventory(new ImmutableItem(itemId, amount));
    }

    private static boolean canGive(Player player, int itemId, int amount) {
        if (amount <= 0) {
            return true;
        }
        ImmutableItem item = new ImmutableItem(itemId, amount);
        return player.getInventory().hasRoomInInventory(item);
    }

    private static final class Vat {
        private final GlobalObject object;
        private int arder;
        private int musca;
        private int salt;
        private int readyAt;
        private boolean ready;

        private Vat(GlobalObject object) {
            this.object = object;
        }
    }
}
