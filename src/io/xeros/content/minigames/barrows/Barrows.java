package io.xeros.content.minigames.barrows;


import io.xeros.Server;
import io.xeros.content.achievement.AchievementType;
import io.xeros.content.achievement.Achievements;
import io.xeros.content.achievement_diary.impl.MorytaniaDiaryEntry;
import io.xeros.content.events.monsterhunt.MonsterHunt;
import io.xeros.content.minigames.barrows.brothers.*;
import io.xeros.content.perky.PerkFragments;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.content.taskmaster.Tasks;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCSpawning;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.items.EquipmentSet;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.Optional;
import java.util.stream.Collectors;
//https://oldschool.runescape.wiki/w/Barrows/Strategies
public class Barrows {

    public static final Boundary GRAVEYARD = new Boundary(3537, 3268, 3583, 3397, 0);
    public static final Boundary TOMBS = new Boundary(3533, 9677, 3580, 9721, 3);
    public static final Boundary TUNNEL = new Boundary(3523, 9666, 3579, 9723, 0);
    public static final Boundary AROUND_CHEST_ROOM = new Boundary(3544, 9686, 3558, 9702, 0);
    private static final Boundary[] AREA = { GRAVEYARD, TOMBS, TUNNEL };

    public static final double SPECIAL_CHANCE = 0.2;

    public void resetGame() {//        chest.reset();
//        npcController.reset();
        puzzle.reset();
    }
    /**
     * Randomizes the puzzle on doors.
     */
    private  BarrowsPuzzleDisplay puzzle;

    private Player player;

    private ArrayList<Brother> brothers;

    private int monstersKilled;

    private int tunnelPoints;
    private int openDoorMask;
    private int puzzleDoorId;
    private int exitRoom;
    private boolean tunnelPuzzleSolved;
    private final List<NPC> tunnelNpcs = new ArrayList<>();

    private boolean completed;
    public void onLogin() {
        if (!completed) return;

        // If they logged in still inside the tunnels, force collapse to continue
        if (Boundary.isIn(player, TUNNEL)) {
            startCollapseEvent();
            return;
        }

        // If they logged in outside, just reset the minigame state
        initialize();
    }
    public Barrows(Player player) {
        this.player = player;
        initialize();
        this.puzzle = new BarrowsPuzzleDisplay();

        resetGame();
    }

    public void initialize() {
        this.puzzle = new BarrowsPuzzleDisplay();
        reset();
        resetGame();
        completed = false;
    }
    public void markCompletedAndStartCollapse() {
        completed = true;
        startCollapseEvent();
    }

    private void startCollapseEvent() {
        if (!Server.getEventHandler().isRunning(player, "barrows_tunnel")) {
            Server.getEventHandler().submit(new TunnelEvent("barrows_tunnel", player, 1));
        }
    }
    public void reset() {
        clearTunnelNpcs();
        brothers =new ArrayList<>();
        brothers.add(new Ahrim(player));
        brothers.add(new Dharok(player));
        brothers.add(new Guthan(player));
        brothers.add(new Karil(player));
        brothers.add(new Torag(player));
        brothers.add(new Verac(player));
        brothers.get(ThreadLocalRandom.current().nextInt(brothers.size())).setFinalBrother(true);
        monstersKilled = 0;
        tunnelPoints = 0;
        randomizeTunnelLayout();
    }


    /**
     * Determines whether the player is within the Barrows area.
     *
     * @return True if the player is in the Barrows area, false otherwise.
     */
    public boolean inBarrows() {
        return Boundary.isIn(player, AREA);
    }

    /**
     * Updates the Barrows walkable interface (27500): struck-through brother names and killcount.
     */
    public void drawInterface() {
        for (Brother brother : brothers) {
            String name = brother.isDefeated()
                    ? "<str=1>" + brother.getName() + "</str>"
                    : brother.getName();
            player.getPA().sendFrame126(name, brother.getFrameId());
        }
        player.getPA().sendFrame126(Integer.toString(getMonsterKillCount()), 27509);
    }

    /**
     * Return an ArrayList of all brothers.
     *
     * @return ArrayList of all brothers.
     */
    public ArrayList<Brother> getBrothers() {
        return brothers;
    }

    /**
     * Get the instance of a Barrows brother by their id.
     *
     * @param npcId The NPC id of the Barrows brother.
     * @return The instance of the brother.
     */
    public Optional<Brother> getBrother(int npcId) {
        return brothers.stream().filter(brother -> brother.getId() == npcId).findFirst();
    }



    /**
     * Get the Barrows brother which will appear in the hidden tunnel.
     *
     * @return The instance of the Barrows brother.
     */
    public Optional<Brother> getLastBrother() {
        return brothers.stream().filter(Brother::isFinal).findFirst();
    }

    /**
     * Set a given brother to final, and all others to non-final.
     *
     * @param name The name of the brother which is to be set to final.
     */
    public void setLastBrother(String name) {
        brothers.forEach(brother -> {
            if (brother.getName().toLowerCase().equals(name.toLowerCase())) {
                brother.setFinalBrother(true);
            } else if (brother.isFinal()) {
                brother.setFinalBrother(false);
            }
        });
    }

    public void setBrotherDefeated(String name, boolean defeated) {
        brothers.stream()
                .filter(brother -> brother.getName().equalsIgnoreCase(name))
                .findFirst()
                .ifPresent(brother -> brother.setDefeated(defeated));
    }

    public void randomizeTunnelLayout() {
        boolean[] connectedRooms = new boolean[9];
        ArrayList<Integer> availableDoors = new ArrayList<>();
        connectedRooms[0] = true;
        int connectedCount = 1;
        openDoorMask = 0;
        for (int doorId = 20681; doorId <= 20696; doorId++) {
            if (!TunnelDoors.isInnerDoor(doorId)) {
                availableDoors.add(doorId);
            }
        }

        while (connectedCount < 8) {
            ArrayList<Integer> candidates = new ArrayList<>();
            for (int doorId : availableDoors) {
                int roomA = TunnelDoors.getRoomA(doorId);
                int roomB = TunnelDoors.getRoomB(doorId);
                if (connectedRooms[roomA] != connectedRooms[roomB]) {
                    candidates.add(doorId);
                }
            }
            if (candidates.isEmpty()) {
                throw new IllegalStateException("Barrows outer-room door graph is disconnected.");
            }
            int doorId = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
            openDoorMask |= 1 << (doorId - 20681);
            int roomA = TunnelDoors.getRoomA(doorId);
            int roomB = TunnelDoors.getRoomB(doorId);
            if (!connectedRooms[roomA]) {
                connectedRooms[roomA] = true;
                connectedCount++;
            }
            if (!connectedRooms[roomB]) {
                connectedRooms[roomB] = true;
                connectedCount++;
            }
        }

        puzzleDoorId = TunnelDoors.getRandomPuzzleDoorId();
        openDoorMask |= 1 << (puzzleDoorId - 20681);
        exitRoom = TunnelDoors.getRandomExitRoom();
        tunnelPuzzleSolved = false;
        if (puzzle != null) {
            puzzle.reset();
        }
    }

    public boolean isPuzzleDoor(int baseDoorId) {
        return baseDoorId == puzzleDoorId;
    }

    public boolean isDoorInLayout(int baseDoorId) {
        return TunnelDoors.isValidDoorId(baseDoorId)
                && (openDoorMask & (1 << (baseDoorId - 20681))) != 0;
    }

    public boolean isPuzzleSolved() {
        return tunnelPuzzleSolved;
    }

    public boolean isDoorAccessible(int baseDoorId, int fromRoom) {
        if (!TunnelDoors.isValidDoorId(baseDoorId)) {
            return false;
        }
        int roomA = TunnelDoors.getRoomA(baseDoorId);
        int roomB = TunnelDoors.getRoomB(baseDoorId);
        if (fromRoom != roomA && fromRoom != roomB) {
            return false;
        }
        if (!isDoorInLayout(baseDoorId)) {
            return false;
        }
        return !isPuzzleDoor(baseDoorId) || tunnelPuzzleSolved;
    }

    public int getOtherRoom(int baseDoorId, int fromRoom) {
        return TunnelDoors.getOtherRoom(baseDoorId, fromRoom);
    }

    public int getExitRoom() {
        return exitRoom;
    }

    public void leaveTunnel() {
        clearTunnelNpcs();
    }

    public void solveTunnelPuzzle() {
        tunnelPuzzleSolved = true;
        if (puzzle != null) {
            puzzle.setSolved(true);
        }
    }

    public void failTunnelPuzzle() {
        randomizeTunnelLayout();
    }

    public void onDoorCrossed(int destinationRoom) {
        if (destinationRoom >= 0) {
            spawnTunnelEncounter(destinationRoom);
        }
    }

    public String serializeTunnelState() {
        return openDoorMask + "," + puzzleDoorId + "," + tunnelPuzzleSolved + "," + exitRoom + "," + tunnelPoints;
    }

    public void loadTunnelState(String state) {
        String[] values = state.split(",", -1);
        if (values.length != 5) {
            throw new IllegalArgumentException("Invalid saved Barrows tunnel state.");
        }
        int loadedMask = Integer.parseInt(values[0]);
        int loadedPuzzleDoor = Integer.parseInt(values[1]);
        int loadedExitRoom = Integer.parseInt(values[3]);
        int loadedPoints = Integer.parseInt(values[4]);
        if (!TunnelDoors.isValidLayout(loadedMask, loadedPuzzleDoor)
                || loadedExitRoom != 0 && loadedExitRoom != 2 && loadedExitRoom != 6 && loadedExitRoom != 8
                || loadedPoints < 0 || loadedPoints > 1000
                || !values[2].equalsIgnoreCase("true") && !values[2].equalsIgnoreCase("false")) {
            throw new IllegalArgumentException("Invalid saved Barrows tunnel state.");
        }
        openDoorMask = loadedMask;
        puzzleDoorId = loadedPuzzleDoor;
        tunnelPuzzleSolved = Boolean.parseBoolean(values[2]);
        exitRoom = loadedExitRoom;
        tunnelPoints = loadedPoints;
        if (puzzle != null) {
            puzzle.setSolved(tunnelPuzzleSolved);
        }
    }

    private void spawnTunnelEncounter(int room) {
        if (completed) {
            return;
        }
        long npcsInRoom = tunnelNpcs.stream()
                .filter(npc -> !npc.isUnregister() && TunnelDoors.roomAt(npc.absX, npc.absY) == room)
                .count();
        if (npcsInRoom >= 11) {
            return;
        }
        int roll = ThreadLocalRandom.current().nextInt(128);
        List<Brother> remainingBrothers = brothers.stream()
                .filter(brother -> !brother.isDefeated() && !brother.isActive())
                .collect(Collectors.toList());
        int npcId;
        if (roll < 12 && !remainingBrothers.isEmpty()) {
            int x = 3534 + room % 3 * 17;
            int y = 9712 - room / 3 * 17;
            Brother brother = remainingBrothers.get(ThreadLocalRandom.current().nextInt(remainingBrothers.size()));
            NPC npc = brother.spawnInTunnel(x, y);
            if (npc != null) {
                tunnelNpcs.add(npc);
            }
            return;
        }

        if (roll < 64) {
            npcId = ThreadLocalRandom.current().nextBoolean() ? Npcs.SKELETON_17 : Npcs.SKELETON_19;
        } else if (roll < 96) {
            npcId = Npcs.BLOODWORM;
        } else {
            npcId = Npcs.CRYPT_RAT;
        }

        int x = 3534 + room % 3 * 17;
        int y = 9712 - room / 3 * 17;
        NPC npc = NPCSpawning.spawnNpc(player, npcId, x, y, 0, 0, 0, false, false);
        if (npc != null) {
            tunnelNpcs.add(npc);
        }
    }

    private void clearTunnelNpcs() {
        tunnelNpcs.forEach(NPC::unregister);
        tunnelNpcs.clear();
        if (brothers != null) {
            brothers.forEach(Brother::clearActiveEncounter);
        }
    }

    /**
     * Handle the spawning of a brother by their coffin id.
     *
     * @param coffinId The id of the coffin.
     */
    public void spawnBrother(int coffinId) {
        Optional<Brother> brother = brothers.stream().filter(b -> b.getCoffinId() == coffinId).findFirst();
        brother.ifPresent(Brother::handleSpawn);
    }

    /**
     * Try to dig down the mound.
     */
    public void digDown() {
        brothers.stream().anyMatch(Brother::digDown);
    }

    /**
     * Move up the stairs of a sarcophagus.
     *
     *
     */
    public void moveUpStairs(Position pos) {
        Optional<Brother> brother = brothers.stream().filter(b -> b.getStairsId().getX() == pos.getX() && b.getStairsId().getY() == pos.getY()).findFirst();
//if(brother.isPresent())//;
//        System.out.println("here. "+pos);
        brother.ifPresent(Brother::moveUpStairs);
    }

    /**
     * Returns the instance of a currently spawned brother.
     *
     * @return The instance of the brother.
     */
    public Optional<Brother> getActive() {
        return brothers.stream().filter(brother -> !brother.isDefeated() && brother.isActive()).findFirst();
    }

    /**
     * Count how many brothers have been killed since starting the current Barrows instance.
     *
     * @return The total kill count.
     */
    private int countDeadBrothers() {
        return brothers.stream().filter(Brother::isDefeated).collect(Collectors.toList()).size();
    }

    /**
     * Increase the amount of tunnel monsters killed by 1.
     */
    public void increaseMonsterKilled() {
        monstersKilled++;
    }

    /**
     * Set how many monsters have been killed in the tunnel.
     *
     * @param amount The amount of monsters that have been killed in the tunnel.
     */
    public void setMonstersKilled(int amount) {
        monstersKilled = amount;
    }

    public void addKillPoints(int combatLevel) {
        tunnelPoints = Math.min(1000, tunnelPoints + Math.max(0, combatLevel));
    }

    public void recordTunnelKill(int combatLevel) {
        increaseMonsterKilled();
        addKillPoints(combatLevel);
    }

    /**
     * Returns the amount of monsters killed in the hidden tunnel.
     *
     * @return The amount of monsters killed in the hidden tunnel.
     */
    public int getMonsterKillCount() {
        return monstersKilled;
    }

    /**
     * Return the total killcount of the current Barrows instance.
     *
     * @return The total killcount.
     */
    public int getKillCount() {
        return monstersKilled;
    }

    /**
     * Return whether the Barrows minigame is completed or not.
     *
     * @return True in case the event is completed, false otherwise.
     */
    public boolean isCompleted() {
        return completed;
    }

    /**
     * Set whether the minigame has been completed or not.
     *
     * @param completed True in case the minigame is completed, false otherwise.
     */
    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    /**
     * Drains prayer from the Player, depending on how many brothers are killed.
     */
    void drainPrayer() {
        int newPrayer = player.playerLevel[5] - (8 + countDeadBrothers());
        player.playerLevel[5] = Integer.max(0, newPrayer);
        player.getPA().refreshSkill(5);
    }

    /**
     * Handle clicking the chest in the hidden tunnel.
     */
    public void useChest() {
        getLastBrother().ifPresent(brother -> {
            if (!completed) {
                if (!brother.isDefeated()) {
                    brother.spawnBrother();
                } else {
                    markCompletedAndStartCollapse();

                    player.setBarrowsChestCounter(player.getBarrowsChestCounter() + 1);

                    giveRewards();
                    PerkFragments.rollBarrowsChestCombatFragment(player);

                    player.sendMessage("The tunnel starts to collapse as you search the chest.");
                    if (EquipmentSet.AHRIM.isWearingBarrows(player) || EquipmentSet.KARIL.isWearingBarrows(player)
                            || EquipmentSet.DHAROK.isWearingBarrows(player)
                            || EquipmentSet.VERAC.isWearingBarrows(player)
                            || EquipmentSet.GUTHAN.isWearingBarrows(player)
                            || EquipmentSet.TORAG.isWearingBarrows(player)) {
                        player.getDiaryManager().getMorytaniaDiary().progress(MorytaniaDiaryEntry.BARROWS_CHEST);
                    }
                }
            } else {
                player.sendMessage("The chest has already been emptied.");
            }
        });
    }

    private void giveRewards() {
        for (int i = 0; i < 12; i++) {
            player.getPA().itemOnInterface(-1, -1, 64503, i);
        }

        player.getPA().showInterface(85400);

        final boolean morytaniaLegs = player.getRechargeItems().hasAnyItem(13114, 13115);

        final int brothersKilled = (int) brothers.stream().filter(Brother::isDefeated).count();
        final int rolls = brothersKilled + 1;
        final boolean wantedBarrowsChest = MonsterHunt.isWantedNpc(MonsterHunt.Npcs.BARROWS.getNpcId());
        final int totalRolls = rolls + (wantedBarrowsChest ? MonsterHunt.WANTED_EXTRA_ROLLS : 0);

        int uniqueDenom = 450 - (58 * brothersKilled);
        uniqueDenom = Math.max(1, uniqueDenom);

        ArrayList<Integer> equipmentPool = new ArrayList<>();
        for (Brother b : brothers) {
            if (b.isDefeated()) {
                equipmentPool.addAll(BarrowsChestDrops.uniquesForBrother(b.getId()));
            }
        }
        if (wantedBarrowsChest && brothersKilled > 0 && !equipmentPool.isEmpty()) {
            uniqueDenom = applyChanceModifier(uniqueDenom, MonsterHunt.WANTED_DROP_MOD_BONUS);
            player.sendMessage("<col=dc0047>Wanted! Barrows Chest bonus active: improved odds for Barrows uniques.</col>");
        }

        LinkedHashMap<Integer, Integer> loot = new LinkedHashMap<>();
        int totalValue = 0;
        int spot = 0;
        int potential = Math.min(1000, tunnelPoints) + brothersKilled * 2;

        for (int r = 0; potential > 0 && r < totalRolls; r++) {
            boolean gaveUnique = false;
            if (brothersKilled > 0 && !equipmentPool.isEmpty()
                    && ThreadLocalRandom.current().nextInt(uniqueDenom) == 0) {
                int idx = ThreadLocalRandom.current().nextInt(equipmentPool.size());
                int uniqueId = equipmentPool.remove(idx);
                loot.merge(uniqueId, 1, Integer::sum);
                player.getCollectionLog().handleDrop(player, 12327, uniqueId, 1);
                gaveUnique = true;
            }

            if (!gaveUnique) {
                int roll = ThreadLocalRandom.current().nextInt(potential);
                int itemId;
                int amount;
                if (roll < 380) {
                    itemId = Items.COINS;
                    amount = Math.max(2, roll * 2 + ThreadLocalRandom.current().nextInt(17));
                } else if (roll < 505) {
                    itemId = Items.MIND_RUNE;
                    amount = roll * 2 / 3;
                } else if (roll < 630) {
                    itemId = Items.CHAOS_RUNE;
                    amount = roll * 2 / 9;
                } else if (roll < 755) {
                    itemId = Items.DEATH_RUNE;
                    amount = roll / 9;
                } else if (roll < 880) {
                    itemId = Items.BLOOD_RUNE;
                    amount = roll / 20;
                } else if (roll < 1005) {
                    itemId = Items.BOLT_RACK;
                    amount = roll / 25;
                } else if (roll < 1008) {
                    itemId = Items.LOOP_HALF_OF_KEY;
                    amount = 1;
                } else if (roll < 1011) {
                    itemId = Items.TOOTH_HALF_OF_KEY;
                    amount = 1;
                } else {
                    itemId = Items.DRAGON_MED_HELM;
                    amount = 1;
                }

                if (morytaniaLegs && isBarrowsRune(itemId)) {
                    amount = amount * 3 / 2;
                }
                loot.merge(itemId, amount, Integer::sum);
            }

            if (!loot.containsKey(Items.CLUE_SCROLL_ELITE)
                    && ThreadLocalRandom.current().nextInt(200) == 0) {
                loot.put(Items.CLUE_SCROLL_ELITE, 1);
            }
        }

        // Payout + interface fill
        for (var entry : loot.entrySet()) {
            int itemId = entry.getKey();
            int amount = entry.getValue();

            totalValue += player.getShops().getItemShopValue(itemId) * amount;

            if (!player.getItems().addItem(itemId, amount)) {
                Server.itemHandler.createGroundItem(player, itemId, player.getX(), player.getY(), player.heightLevel, amount);
            }

            if (spot < 12) {
                player.getPA().itemOnInterface(itemId, amount, 64503, spot++);
            }
        }
        player.getPA().sendQuickSong(250, 0);
        PrestigePerks.addRelicXp(player,1);
        player.getTaskMaster().progressTaskByEnum(player, Tasks.BARROWS_BROTHERS, 1);
        player.sendMessage("@blu@Your chest is worth around " + Misc.insertCommasToNumber(Integer.toString(totalValue)) + " coins.");
    }

    private boolean isBarrowsRune(int itemId) {
        return itemId == Items.MIND_RUNE || itemId == Items.CHAOS_RUNE
                || itemId == Items.DEATH_RUNE || itemId == Items.BLOOD_RUNE;
    }

    private int applyChanceModifier(int chance, double modifier) {
        if (modifier <= 0.0D) {
            return chance;
        }

        int boost = (int) Math.ceil(chance * modifier);
        return Math.max(1, chance - boost);
    }

    public BarrowsPuzzleDisplay getPuzzle() {
        return puzzle;
    }
}
