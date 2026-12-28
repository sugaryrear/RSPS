package io.xeros.content.minigames.blastfurnance;

import com.google.gson.annotations.Expose;
import io.xeros.content.combat.Hitmark;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.minigames.blastfurnance.conveyor.BlastFurnaceState;
import io.xeros.content.minigames.blastfurnance.conveyor.ConveyorBelt;
import io.xeros.content.minigames.blastfurnance.dispenser.BarDispenser;
import io.xeros.content.minigames.blastfurnance.npcs.BlastFurnaceOreNpc;
import io.xeros.content.minigames.blastfurnance.npcs.Dumpy;
import io.xeros.content.skills.Skill;
import io.xeros.model.Items;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Position;
import io.xeros.model.world.objects.GlobalObject;
import io.xeros.util.Misc;
import io.xeros.util.task.TaskManager;
import lombok.Getter;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static io.xeros.content.minigames.blastfurnance.conveyor.BlastFurnaceState.BROKEN;
import static io.xeros.content.minigames.blastfurnance.conveyor.BlastFurnaceState.RUNNING;

@Getter
@SuppressWarnings("unused")
public class BlastFurnace {
//so adding spade of coke to stove 9085 increases the temperature which continuously goes DOWN
    private static final Map<Player, Set<BlastFurnaceOreNpc>> NPCS = new HashMap<>();
    private static final BlastFurnaceStove STOVE = new BlastFurnaceStove();
    private static BlastFurnaceState state = RUNNING;

    private static final boolean AUTOMATIC = false;
    private static final int MANUAL_LEVEL_REQ = 30;
    private static final int CRAFTING_XP_REPAIR = 50;
    private static final long COGS_BREAK_MS = TimeUnit.MINUTES.toMillis(100);
    private static final long PUMP_MAX_MS = TimeUnit.MINUTES.toMillis(100);
    private static final int OVERHEAT_TEMP = 120;
    private static final long OVERHEAT_DURATION_MS = TimeUnit.SECONDS.toMillis(30);
    private static final long OVERHEAT_COOLDOWN_MS = TimeUnit.SECONDS.toMillis(30);
    private static final long MESSAGE_COOLDOWN_MS = TimeUnit.SECONDS.toMillis(30);
    private static final Position PUMP_POSITION = new Position(1950, 4961);
    private static boolean cogsBroken;
    private static long cogsActiveMs;
    private static long lastCogsActiveCheckMs;
    private static long overheatStartMs;
    private static long overheatedUntilMs;
    private static long lastCogsMessageMs;
    private static long lastNoCokeMessageMs;
    private static long lastOverheatMessageMs;

    private Player player;

    @Expose
    private final Map<BlastFurnaceOre, Integer> inMachine;
    @Expose
    private long lastUsed;
    @Getter
    @Expose
    private final ConveyorBelt conveyorBelt;
    @Getter
    @Expose
    private final BarDispenser barDispenser;

    @Getter
    @Expose
    private final BlastFurnaceCoffer coffer ;

    private long pumpActiveUntilMs;
    private Position pedalsPosition;

    public BlastFurnace() {
        this.inMachine = new HashMap<>();
        this.coffer = new BlastFurnaceCoffer();
        this.conveyorBelt = new ConveyorBelt();
        this.barDispenser = new BarDispenser();
    }

    static {
        startTask();
    }

    public static boolean isAutomatic() {
        return AUTOMATIC;
    }

    public static int getManualLevelRequirement() {
        return MANUAL_LEVEL_REQ;
    }

    public static boolean isStateRunning() {
        return state == RUNNING;
    }

    public boolean isPumpActive() {
        return pumpActiveUntilMs > System.currentTimeMillis();
    }

    public void startPump() {
        pumpActiveUntilMs = System.currentTimeMillis() + PUMP_MAX_MS;
    }

    public void stopPump() {
        pumpActiveUntilMs = 0;
    }

    public boolean isPedalsActive() {
        return pedalsPosition != null;
    }

    public void startPedals(Position position) {
        pedalsPosition = position.deepCopy();
    }

    public void stopPedals() {
        pedalsPosition = null;
    }

    public boolean isBeltActive() {
        return AUTOMATIC ? isRunning() : isRunning() && isPedalsActive();
    }

    public boolean handleObjects(Player player, int objectID) {
        if (objectID == 29330) {
            BlastFurnaceCoffer.use(player);
            return true;
        }
        if (objectID == 9098) {
            checkPot(player);
            return true;
        }
        if (objectID == 9100) {
            addToMachine(player);
            return true;
        }
        if (objectID == 9143) {
            if (player.getItems().getInventoryCount(Items.BUCKET) <= 0) {
                player.sendMessage("You don't have anything to fill with water.");
                return true;
            }
            player.getItems().deleteItem(Items.BUCKET, 1);
            player.getItems().addItem(Items.BUCKET_OF_WATER, 1);
            player.sendMessage("You fill your bucket with water.");
            player.getPA().sendSound(2609);
            return true;
        }
        if (objectID == 9088) {
            STOVE.collect(player);
            return true;
        }
        if (objectID == 9085) {
            STOVE.refuel(player);
            return true;
        }
        if (objectID == 9089) {
            player.getPA().showInterface(14594);
            player.sendMessage("The gauge shows the temperature is : " + STOVE.getTemperature());
        return true;
        }
        if (objectID == 9106) {
            if (AUTOMATIC) {
                player.sendMessage("The machinery is being operated automatically.");
                return true;
            }
            if (!cogsBroken) {
                player.sendMessage("The cogs are running smoothly.");
                return true;
            }
            if (!player.getItems().hasItemOnOrInventory(Items.HAMMER)) {
                player.sendMessage("You need a hammer to repair the cogs.");
                return true;
            }
            if (player.playerLevel[Skill.CRAFTING.getId()] < MANUAL_LEVEL_REQ) {
                player.sendMessage("You need " + MANUAL_LEVEL_REQ + " Crafting to repair the cogs.");
                return true;
            }
            player.startAnimation(898);
            repairCogs(player);
            return true;
        }
        if (objectID == 9097) {
            if (AUTOMATIC) {
                player.sendMessage("The conveyor belt is being operated automatically.");
                return true;
            }
            if (player.playerLevel[Skill.AGILITY.getId()] < MANUAL_LEVEL_REQ) {
                player.sendMessage("You need " + MANUAL_LEVEL_REQ + " Agility to operate the pedals.");
                return true;
            }
            if (isCogsBroken()) {
                player.sendMessage("The cogs are broken and need to be repaired.");
                return true;
            }
            if (isOverheated()) {
                player.sendMessage("The furnace is overheated and needs time to cool down.");
                return true;
            }
            if (!getStove().canRun()) {
                player.sendMessage("The stove needs more coke before it can run.");
                return true;
            }
            player.stopAnimation();
            player.getBlastFurnace().stopPump();
            CycleEventHandler.getSingleton().stopEvents(player, CycleEventHandler.Event.BlastFurnacePump);
            CycleEventHandler.getSingleton().stopEvents(player, CycleEventHandler.Event.BlastFurnacePedals);
            player.getBlastFurnace().startPedals(player.getPosition());
            startOreNpcs(player);
            CycleEventHandler.getSingleton().addEvent(CycleEventHandler.Event.BlastFurnacePedals, player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (player.isDisconnected() || !Boundary.isIn(player, Boundary.BLAST_FURNACE)) {
                        player.getBlastFurnace().stopPedals();
                        container.stop();
                        return;
                    }
                    if (!player.getPosition().equals(player.getBlastFurnace().pedalsPosition)) {
                        player.getBlastFurnace().stopPedals();
                        container.stop();
                        return;
                    }
                    if (isCogsBroken()) {
                        player.sendMessage("The cogs are broken and need to be repaired.");
                        player.getBlastFurnace().stopPedals();
                        container.stop();
                        return;
                    }
                    if (isOverheated()) {
                        player.sendMessage("The furnace is overheated and needs time to cool down.");
                        player.getBlastFurnace().stopPedals();
                        container.stop();
                        return;
                    }
                    if (!getStove().canRun()) {
                        player.sendMessage("The stove needs more coke before it can run.");
                        player.getBlastFurnace().stopPedals();
                        container.stop();
                        return;
                    }
                    if (Misc.random(300) == 0 && player.getInterfaceEvent().isExecutable()) {
                        player.getInterfaceEvent().execute();
                        player.getBlastFurnace().stopPedals();
                        container.stop();
                        return;
                    }
                    player.facePosition(1943, 4966);
                }
            }, 1);
            return true;
        }
        if (objectID == 9090) {
            if (!AUTOMATIC) {
                if (player.playerLevel[Skill.STRENGTH.getId()] < MANUAL_LEVEL_REQ) {
                    player.sendMessage("You need " + MANUAL_LEVEL_REQ + " Strength to operate the pump.");
                    return true;
                }
            }
            player.getBlastFurnace().stopPedals();
            CycleEventHandler.getSingleton().stopEvents(player, CycleEventHandler.Event.BlastFurnacePedals);
            player.getPA().forceMove(PUMP_POSITION.getX(), PUMP_POSITION.getY(), PUMP_POSITION.getHeight(), false);

            CycleEventHandler.getSingleton().stopEvents(player, CycleEventHandler.Event.BlastFurnacePump);
            if (!AUTOMATIC) {
                player.getBlastFurnace().startPump();
            }
            CycleEventHandler.getSingleton().addEvent(CycleEventHandler.Event.BlastFurnacePump, player, new CycleEvent() {
                @Override
                public void execute(CycleEventContainer container) {
                    if (player.isDisconnected()) {
                        if (!AUTOMATIC) {
                            player.getBlastFurnace().stopPump();
                        }
                        container.stop();
                        return;
                    }
                    if (!player.getPosition().equals(PUMP_POSITION)) {
                        player.stopAnimation();
                        if (!AUTOMATIC) {
                            player.getBlastFurnace().stopPump();
                        }
                        container.stop();
                        return;
                    }
                    if (!AUTOMATIC) {
                        if (player.getBlastFurnace().pumpActiveUntilMs == 0) {
                            player.stopAnimation();
                            container.stop();
                            return;
                        }
                        if (System.currentTimeMillis() > player.getBlastFurnace().pumpActiveUntilMs) {
                            player.stopAnimation();
                            player.sendMessage("The pump has stopped after running for too long.");
                            player.getBlastFurnace().stopPump();
                            container.stop();
                            return;
                        }
                    }
                    if (Misc.random(300) == 0 && player.getInterfaceEvent().isExecutable()) {
                        player.stopAnimation();
                        player.getInterfaceEvent().execute();
                        if (!AUTOMATIC) {
                            player.getBlastFurnace().stopPump();
                        }
                        container.stop();
                        return;
                    }
                    player.facePosition(1949,4961);
                    player.startAnimation(2432);
                    player.getPA().addSkillXPMultiplied(2, Skill.STRENGTH.getId(), true);
                }
            }, AUTOMATIC ? 3 : 1);

            return true;
        }
        if (objectID == 9138) {
            player.getPA().movePlayer(2931, 10196, 0);
            return true;
        }

        return false;
    }

    public void update() {
        lastUsed = System.currentTimeMillis();
    }

    public void sendToBelt(BlastFurnaceOre ore) {
        if (getAmountInMachine(ore) <= 0) {
            return;
        }
        getConveyorBelt().add(ore, 1);
        var remaining = getAmountInMachine(ore) - 1;
        if (remaining <= 0) {
            inMachine.remove(ore);
        } else {
            inMachine.put(ore, remaining);
        }
        sendToDispenser();
    }

    public void sendToDispenser() {
        for (var barIndex = BlastFurnaceBar.values().length - 1; barIndex >= 0; barIndex--) {
            var bar = BlastFurnaceBar.values()[barIndex];
            while (hasRequirements(bar) && !getBarDispenser().isFull()) {
                for (var requirement : bar.getRequirements()) {
                    getConveyorBelt().remove(requirement.getOre(), requirement.getAmountRequired());
                }
                getBarDispenser().add(bar, 1);
            }
        }
    }

    public boolean isWorking() {
        return getLastUsed() <= 60;
    }

    public boolean canUse() {
        if (coffer.getCoinsInCoffer() <= 12) {
            return false;
        }
        if (!isRunning()) {
            return false;
        }
        return AUTOMATIC || isPedalsActive();
    }

    public int getLastUsed() {
        return (int) (TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis() - lastUsed));
    }

    public Map<BlastFurnaceOre, Integer> getOresInMachine() {
        return inMachine;
    }

    public int getAmountInMachine(BlastFurnaceOre ore) {
        return inMachine.getOrDefault(ore, 0);
    }

    public int getAmountInMachine() {
        var amount = 0;
        for (var ore : inMachine.values()) {
            amount += ore;
        }
        return amount;
    }

    public boolean hasRequirements(BlastFurnaceBar bar) {
        for (var requirement : bar.getRequirements()) {
            if (getConveyorBelt().getAmount(requirement.getOre()) < requirement.getAmountRequired()) {
                return false;
            }
        }
        return true;
    }

    public static void process() {
        if (Boundary.getPlayersInBoundary(Boundary.BLAST_FURNACE) <= 0) {
            return;
        }
        STOVE.update();
        if (!AUTOMATIC) {
            updateManualState();
        }
        updateConveyorBelt();
        updateDriveBelt();
        updateGearBox();
    }

    private static void updateManualState() {
        long now = System.currentTimeMillis();
        updateOverheat(now);
        updateCogsActivity(now);

        if (state == BROKEN && getStove().canRun() && !isCogsBroken() && !isOverheated()) {
            BlastFurnace.state = RUNNING;
            startOreNpcs();
        }

        if (getStove().getCoal() <= 0 && now - lastNoCokeMessageMs >= MESSAGE_COOLDOWN_MS) {
            lastNoCokeMessageMs = now;
            broadcastToBoundary("The stove has run out of coke and needs to be refueled.");
        }
    }

    private static void updateOverheat(long now) {
        if (isOverheated()) {
            if (now >= overheatedUntilMs) {
                overheatedUntilMs = 0;
            }
            return;
        }

        if (STOVE.getTemperature() >= OVERHEAT_TEMP && isAnyPlayerPedaling()) {
            if (overheatStartMs == 0) {
                overheatStartMs = now;
            } else if (now - overheatStartMs >= OVERHEAT_DURATION_MS) {
                overheatStartMs = 0;
                overheatedUntilMs = now + OVERHEAT_COOLDOWN_MS;
                stopAllPedals();
                stopAllPumps();
                if (now - lastOverheatMessageMs >= MESSAGE_COOLDOWN_MS) {
                    lastOverheatMessageMs = now;
                    broadcastToBoundary("The furnace overheats and temporarily shuts down.");
                }
            }
        } else {
            overheatStartMs = 0;
        }
    }

    private static void updateCogsActivity(long now) {
        if (cogsBroken) {
            return;
        }

        if (isAnyPlayerPedaling()) {
            if (lastCogsActiveCheckMs == 0) {
                lastCogsActiveCheckMs = now;
            }
            cogsActiveMs += now - lastCogsActiveCheckMs;
            lastCogsActiveCheckMs = now;
            if (cogsActiveMs >= COGS_BREAK_MS) {
                cogsBroken = true;
                lastCogsActiveCheckMs = 0;
                stopAllPedals();
                stopAllPumps();
                if (now - lastCogsMessageMs >= MESSAGE_COOLDOWN_MS) {
                    lastCogsMessageMs = now;
                    broadcastToBoundary("The cogs have broken and need to be repaired.");
                }
            }
        } else {
            lastCogsActiveCheckMs = 0;
        }
    }

    private static void repairCogs(Player player) {
        cogsBroken = false;
        cogsActiveMs = 0;
        lastCogsActiveCheckMs = 0;
        player.getPA().addSkillXPMultiplied(CRAFTING_XP_REPAIR, Skill.CRAFTING.getId(), true);
        player.sendMessage("You repair the cogs.");
        startOreNpcs();
    }

    public static void addToMachine(Player player) {
        if (player.getBlastFurnace().getBarDispenser().isFull()) {
            player.start(new DialogueBuilder(player).statement("You should collect your bars before making any more."));
            return;
        }
        if (player.getBlastFurnace().getCoffer().getCoinsInCoffer() <= 0) {
            player.start(new DialogueBuilder(player).statement("You don't have any coins in your coffer yet."));
            return;
        }
        /*if (player.getBlastFurnace().getAmountInMachine() > 0) {
            //very very very slim chance of this occurring
            player.sendMessage("Please wait for ores to process before adding more...");
            return;
        }*/
        var oresInInventory = getOresInInventory(player);
        if (oresInInventory.isEmpty()) {
            player.start(new DialogueBuilder(player).statement("You don't have anything suitable for putting into the blase furnace."));
            return;
        }

        var noSpace = false;
        for (var ore : oresInInventory.keySet()) {

            for (BlastFurnaceOre blastFurnaceOre : player.getBlastFurnace().getInMachine().keySet()) {
                if (blastFurnaceOre.getOreId() != ore.getOreId() && player.getBlastFurnace().getInMachine().get(blastFurnaceOre) < 0 && ore.getOreId() != 453) {
                    player.sendMessage("You cannot add more than one type of ore other than coal at a time!");
                    return;
                }
            }

            var amount = getAmountInInventory(player, ore);
            var beltSpace = player.getBlastFurnace().getConveyorBelt().getSpace(ore);

            if (beltSpace <= 0) {
                noSpace = true;
                continue;
            }
            if (amount > beltSpace) {
                amount = beltSpace;
            }
            player.getItems().deleteItem2(ore.getOreId(), amount);
            player.getBlastFurnace().getOresInMachine().merge(ore, amount, Integer::sum);
            player.sendMessage("All your ores goes onto the conveyor belt.");
            for (int index = 0; index < amount; index++) {
                addNpc(player, ore);
            }
            player.getBlastFurnace().update();
        }
        if (noSpace) {
            player.sendMessage("Your belt is getting full...");
        }
    }

    public static void startTask() {
        if (!AUTOMATIC) {
            return;
        }
        TaskManager.submit(Misc.random(100, 1000), () -> switchState(BROKEN));
    }

    public static void repair() {
        if (!AUTOMATIC) {
            return;
        }
        TaskManager.submit(10, () -> switchState(RUNNING));
    }
    /**
     * Handle a button click on the Bar Dispenser interface (14458).
     * @return true if the button was handled
     */
    public static boolean handleButton(Player player, int buttonId) {
        // These component ids are also used by the player panel (statistics, etc.).
        // Only claim them while the bar dispenser is the open interface.
        if (!player.isInterfaceOpen(14458)) {
            return false;
        }

        BlastFurnaceBar bar;
        boolean takeAll;

        switch (buttonId) {
            // Take 1
            case 14568: bar = BlastFurnaceBar.BRONZE;     takeAll = false; break;
            case 14569: bar = BlastFurnaceBar.IRON;       takeAll = false; break;
            case 14570: bar = BlastFurnaceBar.STEEL;      takeAll = false; break;
            case 14571: bar = BlastFurnaceBar.MITHRIL;    takeAll = false; break;
            case 14572: bar = BlastFurnaceBar.ADAMANTITE; takeAll = false; break;
            case 14573: bar = BlastFurnaceBar.RUNITE;     takeAll = false; break;
            case 14574: bar = BlastFurnaceBar.SILVER;     takeAll = false; break;
            case 14575: bar = BlastFurnaceBar.GOLD;       takeAll = false; break;

            // Take All
            case 14559: bar = BlastFurnaceBar.BRONZE;     takeAll = true;  break;
            case 14560: bar = BlastFurnaceBar.IRON;       takeAll = true;  break;
            case 14561: bar = BlastFurnaceBar.STEEL;      takeAll = true;  break;
            case 14562: bar = BlastFurnaceBar.MITHRIL;    takeAll = true;  break;
            case 14563: bar = BlastFurnaceBar.ADAMANTITE; takeAll = true;  break;
            case 14564: bar = BlastFurnaceBar.RUNITE;     takeAll = true;  break;
            case 14565: bar = BlastFurnaceBar.SILVER;     takeAll = true;  break;
            case 14566: bar = BlastFurnaceBar.GOLD;       takeAll = true;  break;

            default:
                return false;
        }

        BarDispenser.take(player, bar, takeAll);
        return true;
    }
    public static void onEnter(Player player) {
        if (player.getBlastFurnace().getAmountInMachine() > 0) {
            for (var entry : player.getBlastFurnace().getOresInMachine().entrySet()) {
                for (int index = 0; index < entry.getValue(); index++) {
                    addNpc(player, entry.getKey());
                }
            }
        }
        player.getBlastFurnace().getBarDispenser().onEnter(player);
    }


    public static void checkPot(Player player) {
        var bf = player.getBlastFurnace().getConveyorBelt();
        player.start(new DialogueBuilder(player).statement("Coal: " + bf.getAmount(BlastFurnaceOre.COAL),
                "Tin Ore: " + bf.getAmount(BlastFurnaceOre.TIN),
                "Copper Ore: " + bf.getAmount(BlastFurnaceOre.COPPER),
                "Iron Ore: " + bf.getAmount(BlastFurnaceOre.IRON)).next(new DialogueBuilder(player).statement("Silver Ore: " + bf.getAmount(BlastFurnaceOre.SILVER),
                "Gold Ore: " + bf.getAmount(BlastFurnaceOre.GOLD),
                "Mithril Ore: " + bf.getAmount(BlastFurnaceOre.MITHRIL),
                "Adamantite Ore: " + bf.getAmount(BlastFurnaceOre.ADAMANTITE)).next(new DialogueBuilder(player).statement("Runite Ore: " + bf.getAmount(BlastFurnaceOre.RUNITE)))));
    }

    public static void switchState(BlastFurnaceState state) {
        if (Boundary.getPlayersInBoundary(Boundary.BLAST_FURNACE) <= 0) {
            return;
        }
        if (state == BROKEN) {
            BlastFurnace.state = state;
            repair();
        } else {
            if (getStove().canRun() && !isCogsBroken() && !isOverheated()) {
                BlastFurnace.state = state;
                startTask();
                startOreNpcs();
            }
        }
    }

    public static BlastFurnaceOre getMostAmount(Player player) {
        BlastFurnaceOre result = BlastFurnaceOre.COPPER;
        var amount = 0;
        for (var ore : BlastFurnaceOre.values()) {
            if (player.getItems().getInventoryCount(ore.getOreId()) > amount) {
                result = ore;
            }
        }
        return result;
    }

    public static Map<BlastFurnaceOre, Integer> getOresInInventory(Player player) {
        var map = new HashMap<BlastFurnaceOre, Integer>();
        for (var ore : BlastFurnaceOre.values()) {
            var amount = getAmountInInventory(player, ore);
            if (amount > 0) {
                map.put(ore, amount);
            }
        }
        return map;
    }

    public static int getAmountInInventory(Player player, BlastFurnaceOre ore) {
        return player.getItems().getInventoryCount(ore.getOreId());
    }

    public static boolean isRunning() {
        return state == RUNNING && !isCogsBroken() && !isOverheated();
    }

    public static boolean isBroken() {
        return state == BROKEN || isCogsBroken() || isOverheated();
    }

    public static Dumpy dumpy = null;
    public static Dumpy getDumpy() {
        if (dumpy != null) {
            return dumpy;
        }
        return dumpy = new Dumpy(7386, new Position(1950, 4963,0));
    }

    public static BlastFurnaceStove getStove() {
        return STOVE;
    }

    private static boolean isBeltActiveForAnimation() {
        if (isBroken()) {
            return false;
        }
        if (AUTOMATIC) {
            return true;
        }
        return isAnyPlayerPedaling();
    }

    private static boolean isAnyPlayerPedaling() {
        return PlayerHandler.getPlayers().stream()
                .filter(Objects::nonNull)
                .anyMatch(plr -> Boundary.isIn(plr, Boundary.BLAST_FURNACE) && plr.getBlastFurnace().isPedalsActive());
    }

    private static boolean isAnyPlayerPumping() {
        return PlayerHandler.getPlayers().stream()
                .filter(Objects::nonNull)
                .anyMatch(plr -> Boundary.isIn(plr, Boundary.BLAST_FURNACE) && plr.getBlastFurnace().isPumpActive());
    }

    private static boolean isOverheated() {
        return !AUTOMATIC && System.currentTimeMillis() < overheatedUntilMs;
    }

    private static boolean isCogsBroken() {
        return !AUTOMATIC && cogsBroken;
    }

    private static void broadcastToBoundary(String message) {
        PlayerHandler.getPlayers().forEach(plr -> {
            if (Boundary.isIn(plr, Boundary.BLAST_FURNACE)) {
                plr.sendMessage(message);
            }
        });
    }

    private static void stopAllPumps() {
        PlayerHandler.getPlayers().forEach(plr -> {
            if (Boundary.isIn(plr, Boundary.BLAST_FURNACE)) {
                plr.stopAnimation();
                plr.getBlastFurnace().stopPump();
                CycleEventHandler.getSingleton().stopEvents(plr, CycleEventHandler.Event.BlastFurnacePump);
            }
        });
    }

    private static void stopAllPedals() {
        PlayerHandler.getPlayers().forEach(plr -> {
            if (Boundary.isIn(plr, Boundary.BLAST_FURNACE)) {
                plr.getBlastFurnace().stopPedals();
                CycleEventHandler.getSingleton().stopEvents(plr, CycleEventHandler.Event.BlastFurnacePedals);
            }
        });
    }

    public static void updateGearBox() {
        if (!isBeltActiveForAnimation()) {
            return;
        }
        PlayerHandler.getPlayers().forEach(plr -> {
            if (Boundary.isIn(plr, Boundary.BLAST_FURNACE)) {
                plr.getRegionProvider().get(plr.getX(), plr.getY()).getWorldObject(9106, 1945, 4966, 0).ifPresent(object-> plr.getPA().sendPlayerObjectAnimation(object.toGlobalObject(), 2436));
            }
        });
    }

    public static void updateConveyorBelt() {
        if (!isBeltActiveForAnimation()) {
            return;
        }
        PlayerHandler.getPlayers().forEach(plr -> {
            if (Boundary.isIn(plr, Boundary.BLAST_FURNACE)) {
                plr.getRegionProvider().get(plr.getX(), plr.getY()).getWorldObject(9100, 1943, 4967, 0).ifPresent(object-> plr.getPA().sendPlayerObjectAnimation(object.toGlobalObject(), 2437));
                plr.getRegionProvider().get(plr.getX(), plr.getY()).getWorldObject(9101, 1943, 4966, 0).ifPresent(object-> plr.getPA().sendPlayerObjectAnimation(object.toGlobalObject(), 2437));
                plr.getRegionProvider().get(plr.getX(), plr.getY()).getWorldObject(9101, 1943, 4965, 0).ifPresent(object-> plr.getPA().sendPlayerObjectAnimation(object.toGlobalObject(), 2437));
            }
        });
    }

    private static GlobalObject driveBelt1, driveBelt2, cog1, cog2; //cache the objects!

    public static void updateDriveBelt() {
        if (!isBeltActiveForAnimation()) {
            return;
        }
        PlayerHandler.getPlayers().forEach(plr -> {
            if (Boundary.isIn(plr, Boundary.BLAST_FURNACE)) {
                plr.getRegionProvider().get(plr.getX(), plr.getY()).getWorldObject(9102, 1944, 4967, 0).ifPresent(object -> {
                    var animationId = 2438;
                    if (isBroken()) {
                        animationId = 2451;
                    }
                    plr.getPA().sendPlayerObjectAnimation(object.toGlobalObject(), animationId);
                });

                plr.getRegionProvider().get(plr.getX(), plr.getY()).getWorldObject(9107, 1944, 4965, 0).ifPresent(object -> {
                    var animationId = 2438;
                    if (isBroken()) {
                        animationId = 2451;
                    }
                    plr.getPA().sendPlayerObjectAnimation(object.toGlobalObject(), animationId);
                });

                plr.getRegionProvider().get(plr.getX(), plr.getY()).getWorldObject(9104, 1945, 4967, 0).ifPresent(object -> {
                    var animationId = 2438;
                    if (isBroken()) {
                        animationId = 2451;
                    }
                    plr.getPA().sendPlayerObjectAnimation(object.toGlobalObject(), animationId);
                });

                plr.getRegionProvider().get(plr.getX(), plr.getY()).getWorldObject(9108, 1945, 4965, 0).ifPresent(object -> {
                    var animationId = 2438;
                    if (isBroken()) {
                        animationId = 2451;
                    }
                    plr.getPA().sendPlayerObjectAnimation(object.toGlobalObject(), animationId);
                });
            }

        });
    }

    public static void removeNpc(Player player, BlastFurnaceOreNpc npc) {
        if (npc == null) {
            return;
        }
        npc.appendDamage(npc.getHealth().getMaximumHealth(), Hitmark.HIT);
        npc.unregister();
        var npcs = NPCS.get(player);
        if (npcs != null) {
            npcs.remove(npc);
            if (npcs.isEmpty()) {
                NPCS.remove(player);
            }
        }
    }

    public static void removeAllNpcs(Player player) {
        var npcs = NPCS.remove(player);
        if (npcs == null) {
            return;
        }
        npcs.forEach(npc -> {
            npc.appendDamage(npc.getHealth().getMaximumHealth(), Hitmark.HIT);
            npc.unregister();
        });
    }

    public static void onLeave(Player player) {
        player.getPA().walkableInterface(-1);
        player.stopAnimation();
        player.getBlastFurnace().stopPump();
        player.getBlastFurnace().stopPedals();
        CycleEventHandler.getSingleton().stopEvents(player, CycleEventHandler.Event.BlastFurnacePump);
        CycleEventHandler.getSingleton().stopEvents(player, CycleEventHandler.Event.BlastFurnacePedals);
        CycleEventHandler.getSingleton().stopEvents(player, CycleEventHandler.Event.BlastFurnaceCoffer);
        if (NPCS.containsKey(player)) {
            removeAllNpcs(player);
        }
    }

    public static void addNpc(Player player, BlastFurnaceOre ore) {
        NPCS.putIfAbsent(player, new HashSet<>());
        var npc = BlastFurnaceOreNpc.create(ore, player);
        NPCS.get(player).add(npc);
        if (player.getBlastFurnace().canUse()) {
            npc.start();
        }
    }

    private static void startOreNpcs() {
        PlayerHandler.getPlayers().forEach(plr -> {
            if (Boundary.isIn(plr, Boundary.BLAST_FURNACE)) {
                startOreNpcs(plr);
            }
        });
    }

    public static void startOreNpcs(Player player) {
        if (player.getBlastFurnace().getAmountInMachine() > 0 && player.getBlastFurnace().canUse()) {
            var npcs = NPCS.get(player);
            if (npcs == null) {
                return;
            }
            npcs.forEach(BlastFurnaceOreNpc::start);
        }
    }
}
