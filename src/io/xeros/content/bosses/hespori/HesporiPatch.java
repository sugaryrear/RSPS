package io.xeros.content.bosses.hespori;

import io.xeros.content.collection_log.CollectionLog;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.collisionmap.WorldObject;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.ImmutableItem;
import io.xeros.util.task.TaskManager;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

/** The Farming Guild crop and its saved rewards belong to a single player. */
public final class HesporiPatch {
    static final Position PATCH = new Position(Hespori.X, Hespori.Y, 0);
    static final Position ENTRY = new Position(1242, 10082, 0);
    static final Position HARVEST = new Position(1246, 10085, 0);
    static final Position EXIT = new Position(1230, 3730, 0);
    private static final Position CAVE_ENTRANCE = new Position(1231, 3728, 0);
    private static final Position CAVE_EXIT = new Position(1242, 10081, 0);
    private static final long MINUTE = 60_000;
    private static final long EPOCH = Instant.parse("2025-06-09T00:00:00Z").toEpochMilli();
    private static final long GROWTH_CYCLE = 640 * MINUTE;
    private static final long WEED_CYCLE = 5 * MINUTE;
    private static final int READY = 7;
    private static final int DEFEATED = 8;
    private static final int VARP = 2077;
    private static final int VARBIT_SHIFT = 8;
    private static final int REQUIRED_LEVEL = 65;
    private static final int RETRIEVAL_FEE = 25_000;

    private final Player player;
    private int stage;
    private long nextAt;
    private int offset = ThreadLocalRandom.current().nextInt(31);
    private int lastStageSent = -1;
    private long action;
    private boolean busy;
    private boolean retrievalPaid;
    private boolean petRolled;
    private int bestTicks;
    private final List<GameItem> rewards = new ArrayList<>();
    private final List<GameItem> retrieval = new ArrayList<>();

    public HesporiPatch(Player player) {
        this.player = player;
    }

    public boolean click(WorldObject object, int option) {
        if (matches(object, 34499, CAVE_ENTRANCE) && option == 1) {
            if (player.getInstance() == null) {
                new HesporiInstance(player).enter(ENTRY);
            }
            return true;
        }
        if (matches(object, 34435, CAVE_EXIT) && option == 1 && inCave()) {
            if (player.getInstance() instanceof HesporiInstance instance) instance.leave(EXIT);
            else player.moveTo(EXIT);
            return true;
        }
        if (object.getId() != Hespori.HESPORI_PLANTER_OBJECT || !matches(object, object.getId(), PATCH)) return false;
        if (!inCave()) return true;
        tick();
        if (option == 2) {
            player.sendMessage(switch (stage) {
                case READY -> "The Hespori is ready to harvest.";
                case DEFEATED -> "The Hespori has been defeated. Clear the patch to collect your rewards.";
                case 4, 5, 6 -> "The Hespori is still growing.";
                case 3 -> "The patch is empty and ready for a seed.";
                default -> "This patch needs weeding first.";
            });
        } else if (option == 1) {
            if (stage < 3) rake();
            else if (stage >= READY) harvest();
        }
        return true;
    }

    public boolean useItem(WorldObject object, int item) {
        if (!matches(object, Hespori.HESPORI_PLANTER_OBJECT, PATCH)) return false;
        if (!inCave()) return true;
        tick();
        if (item == Items.HESPORI_SEED) plant();
        else if (item == Items.RAKE && stage < 3) rake();
        else if (item == Items.SPADE && stage >= READY) harvest();
        else player.sendMessage("You can't use that on the Hespori patch.");
        return true;
    }

    private boolean matches(WorldObject object, int id, Position position) {
        return object.getId() == id && object.getX() == position.getX()
                && object.getY() == position.getY() && object.getHeight() == position.getHeight()
                && player.getHeight() % 4 == position.getHeight();
    }

    private boolean inCave() {
        return player.getHeight() % 4 == 0 && (player.getInstance() == null || player.getInstance() instanceof HesporiInstance)
                && player.getX() >= 1216 && player.getX() <= 1279
                && player.getY() >= 10048 && player.getY() <= 10111;
    }

    private boolean hasLevel() {
        if (player.playerLevel[Skill.FARMING.getId()] >= REQUIRED_LEVEL) return true;
        player.sendMessage("You need level 65 Farming.");
        return false;
    }

    private boolean hasTool(int id, String name) {
        if (player.getItems().hasItemOnOrInventory(id)) return true;
        player.sendMessage("You need a " + name + " to do that.");
        return false;
    }

    private void plant() {
        if (busy) return;
        if (stage != 3) {
            player.sendMessage(stage < 3 ? "This patch needs weeding first." : "There is already something growing here.");
            return;
        }
        if (!hasLevel() || !hasTool(Items.SEED_DIBBER, "seed dibber")) return;
        player.startAnimation(2291);
        player.getPA().sendSound(2432);
        beginWork(3, () -> stage == 3 && hasTool(Items.SEED_DIBBER, "seed dibber")
                && player.playerLevel[Skill.FARMING.getId()] >= REQUIRED_LEVEL
                && player.getItems().playerHasItem(Items.HESPORI_SEED), () -> {
            player.getItems().deleteItem2(Items.HESPORI_SEED, 1);
            stage = 4;
            nextAt = nextCycle(System.currentTimeMillis(), GROWTH_CYCLE);
            player.sendMessage("You plant a Hespori seed.");
            updateAndSave();
        });
    }

    private void rake() {
        if (busy || !hasTool(Items.RAKE, "rake")) return;
        player.startAnimation(2273);
        player.getPA().sendSound(2442);
        beginWork(4, () -> stage < 3 && hasTool(Items.RAKE, "rake"), () -> {
            if (!player.getInventory().addToInventory(new ImmutableItem(Items.WEEDS, 1))) {
                player.sendMessage("You need room for the weeds.");
                return;
            }
            stage++;
            nextAt = nextCycle(System.currentTimeMillis(), WEED_CYCLE);
            awardXp(4);
            updateAndSave();
            if (stage < 3) rake();
        });
    }

    private void harvest() {
        if (busy) return;
        if (stage == DEFEATED) {
            if (!hasTool(Items.SPADE, "spade")) return;
            if (player.getInventory().freeInventorySlots() < 2) {
                player.sendMessage("You need at least two free spaces in your inventory to clear this patch.");
                return;
            }
            player.sendMessage("You start digging the farming patch...");
            dig();
            beginWork(5, () -> stage == DEFEATED && hasTool(Items.SPADE, "spade"), this::claim);
            long clear = action;
            TaskManager.submit(3, () -> {
                if (busy && clear == action && player.isOnline() && inCave()) dig();
            });
            return;
        }
        if (stage != READY || activeFight()) return;
        if (!retrieval.isEmpty()) {
            Position position = player.getPosition();
            player.start(new DialogueBuilder(player).statement("If you die again, Arno will lose the items he is holding.")
                    .option("Challenge Hespori?", new DialogueOption("Challenge Hespori", p -> {
                        p.getPA().closeAllWindows();
                        if (p.getPosition().equals(position)) queueFight();
                    }), new DialogueOption("Cancel", p -> p.getPA().closeAllWindows())));
            return;
        }
        queueFight();
    }

    private void dig() {
        player.startAnimation(830);
        player.getPA().sendSound(1470);
    }

    private void queueFight() {
        if (stage != READY || activeFight() || busy || !inCave()
                || !player.getPosition().withinDistance(PATCH.withHeight(player.getHeight()), 4)) return;
        beginWork(1, () -> stage == READY && !activeFight(), () -> {
            HesporiInstance instance;
            if (player.getInstance() instanceof HesporiInstance current) instance = current;
            else {
                instance = new HesporiInstance(player);
                instance.enter(HARVEST);
            }
            instance.startFight();
        });
    }

    private void beginWork(int delay, BooleanSupplier valid, Runnable finish) {
        busy = true;
        long work = ++action;
        Position position = player.getPosition();
        TaskManager.submit(delay, () -> {
            if (work != action) return;
            busy = false;
            if (player.isOnline() && !player.isDisconnected() && !player.isDead() && inCave()
                    && player.getPosition().equals(position) && valid.getAsBoolean()) {
                synchronized (this) {
                    finish.run();
                }
            }
        });
    }

    private boolean activeFight() {
        return player.getInstance() instanceof HesporiInstance instance && instance.fighting();
    }

    public synchronized void prepareForTest() {
        if (activeFight()) {
            player.sendMessage("Finish the current Hespori fight first.");
            return;
        }
        if (stage == DEFEATED) {
            player.sendMessage("Clear the defeated Hespori patch first.");
            return;
        }

        cancelWork();
        stage = READY;
        nextAt = 0;
        updateAndSave();
        player.sendMessage("Your Hespori is ready. Click the patch to start the fight.");
    }

    void cancelWork() {
        action++;
        busy = false;
        lastStageSent = -1;
    }

    synchronized void defeated(int ticks) {
        if (stage != READY) return;
        rewards.addAll(HesporiRewards.roll());
        stage = DEFEATED;
        petRolled = false;
        boolean best = bestTicks == 0 || ticks < bestTicks;
        if (best) bestTicks = ticks;
        int seconds = Math.max(0, (ticks * 600 - 1) / 1000);
        player.sendMessage(String.format("Fight duration: %d:%02d%s", seconds / 60, seconds % 60,
                best ? " (new personal best)" : "."));
        updateAndSave();
    }

    private void claim() {
        if (!claimRewards()) return;
        if (!petRolled) {
            petRolled = true;
            int level = Math.min(99, player.playerLevel[Skill.FARMING.getId()]);
            int denominator = 7000 - level * 25;
            int rolls = player.playerXP[Skill.FARMING.getId()] >= 200_000_000 ? 15 : 1;
            if (ThreadLocalRandom.current().nextInt(denominator) < rolls) {
                rewards.add(new GameItem(Items.TANGLEROOT, 1));
                if (!claimRewards()) return;
            }
        }
        awardXp(12600);
        awardXp(62);
        stage = 3;
        petRolled = false;
        nextAt = nextCycle(System.currentTimeMillis(), WEED_CYCLE);
        player.sendMessage("You have successfully cleared this patch for new crops.");
        updateAndSave();
    }

    private boolean claimRewards() {
        while (!rewards.isEmpty()) {
            GameItem item = rewards.get(0);
            boolean delivered = item.getId() == Items.TANGLEROOT ? awardTangleroot()
                    : player.getInventory().addToInventory(new ImmutableItem(item.getId(), item.getAmount()));
            if (!delivered) {
                player.sendMessage("Make room in your inventory to claim the remaining rewards.");
                updateAndSave();
                return false;
            }
            rewards.remove(0);
            if (item.getId() != Items.TANGLEROOT && HesporiRewards.isCollectionLogItem(item.getId())) {
                player.getCollectionLog().handleDrop(player, Npcs.HESPORI, item.getId(), item.getAmount());
            }
        }
        return true;
    }

    private boolean awardTangleroot() {
        if (PetHandler.ownsPet(player, Items.TANGLEROOT)) return true;
        if (player.getInventory().freeInventorySlots() == 0) return false;
        if (PetHandler.awardPet(player, Items.TANGLEROOT)) {
            player.getCollectionLog().handleDrop(player, CollectionLog.PETS_ID, Items.TANGLEROOT, 1);
            player.getCollectionLog().handleDrop(player, Npcs.HESPORI, Items.TANGLEROOT, 1);
            PlayerHandler.executeGlobalMessage("@red@" + player.getDisplayNameFormatted()
                    + " has received a pet drop from Hespori.");
        }
        return true;
    }

    void replaceRetrieval(List<GameItem> lost) {
        retrieval.clear();
        retrieval.addAll(lost);
        retrievalPaid = false;
    }

    public synchronized void forfeitRetrieval() {
        if (!retrieval.isEmpty()) replaceRetrieval(List.of());
    }

    public void offerRetrieval(Position arno) {
        if (retrieval.isEmpty()) {
            player.sendMessage("Arno has no items for you.");
            return;
        }
        String label = retrievalPaid ? "Collect your items" : "Retrieve items (25,000 coins)";
        player.start(new DialogueBuilder(player).option("Item retrieval", new DialogueOption(label, p -> {
            p.getPA().closeAllWindows();
            if (p.getPosition().withinDistance(arno, 5)) retrieve();
        }), new DialogueOption("Cancel", p -> p.getPA().closeAllWindows())));
    }

    private synchronized void retrieve() {
        if (retrieval.isEmpty()) return;
        if (!retrievalPaid) {
            if (!player.getItems().playerHasItem(Items.COINS, RETRIEVAL_FEE)) {
                player.sendMessage("You need 25,000 coins.");
                return;
            }
            player.getItems().deleteItem2(Items.COINS, RETRIEVAL_FEE);
            retrievalPaid = true;
        }
        retrieval.removeIf(item -> {
            int slots = player.getInventory().freeInventorySlots();
            int held = player.getItems().getItemAmount(item.getId());
            int capacity = ItemDef.forId(item.getId()).isStackable()
                    ? (held > 0 || slots > 0 ? Integer.MAX_VALUE - held : 0) : slots;
            int amount = Math.min(item.getAmount(), capacity);
            if (amount <= 0 || !player.getInventory().addToInventory(new ImmutableItem(item.getId(), amount))) return false;
            if (amount == item.getAmount()) return true;
            item.setAmount(item.getAmount() - amount);
            return false;
        });
        if (!retrieval.isEmpty()) player.sendMessage("Arno is still holding the items you could not carry.");
        PlayerSave.saveGame(player);
    }

    private void awardXp(double xp) {
        player.getPA().addSkillXPMultiplied(xp, Skill.FARMING.getId(), true);
    }

    private long nextCycle(long now, long cycle) {
        return nextCycle(now, cycle, offset);
    }

    static long nextCycle(long now, long cycle, int offset) {
        long origin = EPOCH - offset * MINUTE;
        return origin + (Math.floorDiv(now - origin, cycle) + 1) * cycle;
    }

    void advance(long now) {
        while (nextAt > 0 && now >= nextAt) {
            if (stage >= 4 && stage < READY) {
                stage++;
                nextAt = stage < READY ? nextAt + GROWTH_CYCLE : 0;
            } else if (stage > 0 && stage <= 3) {
                stage--;
                nextAt = stage > 0 ? nextAt + WEED_CYCLE : 0;
            } else {
                nextAt = 0;
            }
        }
    }

    public synchronized void tick() {
        advance(System.currentTimeMillis());
        sync(false);
    }

    public void sync(boolean force) {
        boolean entrance = player.getPosition().withinDistance(EXIT, 24);
        if ((!inCave() && !entrance) || !player.isOnline()) {
            lastStageSent = -1;
            return;
        }
        int value = activeFight() ? 9 : stage;
        if (force || lastStageSent != value) {
            player.getPA().sendConfig(VARP, value << VARBIT_SHIFT);
            lastStageSent = value;
        }
    }

    private void updateAndSave() {
        sync(false);
        PlayerSave.saveGame(player);
    }

    public String encode() {
        return stage + ";" + nextAt + ";" + offset + ";" + bestTicks + ";" + retrievalPaid + ";"
                + encodeItems(rewards) + ";" + encodeItems(retrieval) + ";" + petRolled;
    }

    public void decode(String value) {
        String[] parts = value.split(";", -1);
        if (parts.length != 8) throw new IllegalArgumentException("Invalid Hespori save");
        int savedStage = Integer.parseInt(parts[0]);
        long savedNext = Long.parseLong(parts[1]);
        int savedOffset = Integer.parseInt(parts[2]);
        int savedBest = Integer.parseInt(parts[3]);
        if (savedStage < 0 || savedStage > DEFEATED || savedNext < 0 || savedOffset < 0 || savedOffset > 30 || savedBest < 0) {
            throw new IllegalArgumentException("Invalid Hespori patch state");
        }
        List<GameItem> savedRewards = decodeItems(parts[5]);
        List<GameItem> savedRetrieval = decodeItems(parts[6]);
        stage = savedStage;
        nextAt = savedNext;
        offset = savedOffset;
        bestTicks = savedBest;
        retrievalPaid = Boolean.parseBoolean(parts[4]);
        petRolled = Boolean.parseBoolean(parts[7]);
        rewards.clear();
        rewards.addAll(savedRewards);
        retrieval.clear();
        retrieval.addAll(savedRetrieval);
    }

    private static String encodeItems(List<GameItem> items) {
        return items.stream().map(item -> item.getId() + ":" + item.getAmount()).collect(Collectors.joining(","));
    }

    private static List<GameItem> decodeItems(String value) {
        List<GameItem> items = new ArrayList<>();
        if (!value.isEmpty()) {
            for (String item : value.split(",")) {
                String[] parts = item.split(":");
                int id = Integer.parseInt(parts[0]);
                int amount = Integer.parseInt(parts[1]);
                if (id <= 0 || amount <= 0) throw new IllegalArgumentException("Invalid Hespori item");
                items.add(new GameItem(id, amount));
            }
        }
        return items;
    }
}
