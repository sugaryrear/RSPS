package io.xeros.content.minigames.TombsOfAmascut.instance;


import io.xeros.model.Items;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.Player;

public class Supplies {
    public enum SuppliesUseAction {
        OPTION, ONE, TEN, ALL, X
    }

    /**
     * The looting bag id
     */
    public static final int LOOTING_BAG = Items.SUPPLIES;

    public static final int WITHDRAW_INTERFACE_ID = 39951;
    public static final int ITEM_ON_ITEM_DIALOGUE_ID = 1234;
    public static final int OPTIONS_DIALOGUE_ID = 1235;

    private final Player player;
    private final SuppliesContainer suppliesContainer;
    private boolean withdrawInterfaceOpen;
    private boolean depositInterfaceOpen;
    private boolean selectDepositAmountInterfaceOpen;
    private int selectedItem = -1;
    private int selectedSlot = -1;
    private SuppliesUseAction useAction = SuppliesUseAction.OPTION;

    public Supplies(Player player) {
        this.player = player;
        suppliesContainer = new SuppliesContainer(player);
    }
    /**
     * Withdraws all items from the supplies bag
     */
    public void withdrawAll() {
        if (!canUseLootingBag()) {
            player.sendMessage("You cannot do this right now.");
            return;
        }

        getSuppliesContainer().withdrawAll();
        updateItemContainers();
    }
    /**
     * Withdraws one item from the supplies bag
     */
    public void withdrawOne() {
        if (!canUseLootingBag()) {
            player.sendMessage("You cannot do this right now.");
            return;
        }

        getSuppliesContainer().withdrawOne();
        updateItemContainers();
    }
    public static boolean isLootingBag(int itemId) {
        return itemId == Items.SUPPLIES ;
    }

    public void toggleOpen() {
//        if (canUseLootingBag()) {
//            if (player.getItems().playerHasItem(Items.SUPPLIES)) {
//        //        player.getItems().setInventoryItemSlot(player.getItems().getInventoryItemSlot(LOOTING_BAG), LOOTING_BAG_OPEN);
//           //     player.sendMessage("You open your supplies.");
//            } else if (player.getItems().playerHasItem(LOOTING_BAG_OPEN)) {
//                player.getItems().setInventoryItemSlot(player.getItems().getInventoryItemSlot(LOOTING_BAG_OPEN), LOOTING_BAG);
//                player.sendMessage("You close your looting bag.");
//            }
//        }
    }

//    public boolean canOpenLootingBagHere() {
//        return Boundary.isIn(player, Boundary.WILDERNESS_PARAMETERS) || Boundary.isIn(player, Boundary.FEROX_ENCLAVE);
//    }

    public void useItemOnBag(int itemId) {
//        if (useAction == LootingBag.LootingBagUseAction.OPTION) {
//            setSelectedItem(itemId);
//            selectDepositAmountInterfaceOpen = true;
//            player.getDH().sendDialogues(ITEM_ON_ITEM_DIALOGUE_ID, 0);
//        } else if (useAction == LootingBag.LootingBagUseAction.X) {
//            player.getPA().sendEnterAmount(DEPOSIT_INTERFACE_ID);
//            setSelectedItem(itemId);
//        } else {
            getSuppliesContainer().deposit(itemId,  1);
    //    }
    }

    /**
     * Handles deposit and withdrawal of items
     *
     * @param id     The item being configured
     * @param amount The amount of the item being configured
     * @return
     */
    public boolean handleClickItem(int id, int amount) {
        if (!canUseLootingBag()) {
            player.sendMessage("You cannot do this right now.");
            return false;
        } else if (isWithdrawInterfaceOpen() || player.getEnterAmountInterfaceId() == WITHDRAW_INTERFACE_ID) {

                getSuppliesContainer().removeMultipleItemsFromBag(id, amount);
                updateItemContainers();

            return true;
        }  else {
            return false;
        }
    }

    /**
     * Opens withdrawal mode/AKA item option one
     */
    public void openWithdrawalMode() {
        if (!canUseLootingBag()) {
            player.sendMessage("You cannot do this right now.");
            return;
        }
        if (!player.getItems().playerHasItem(Items.SUPPLIES)) {
            return;
        }

        reset();
        updateItemContainers();
        player.getPA().sendTabAreaOverlayInterface(39947);//this is the interface from client side that is
        //    public static void helpfulSpiritSupplies(TextDrawingArea[] tda) {
        //
        //        RSInterface rsi = addTabInterface(39947);
        setWithdrawInterfaceOpen(true);
    }



    private void updateItemContainers() {
        player.getItems().sendItemContainer(WITHDRAW_INTERFACE_ID, getSuppliesContainer().items);
    }

    /**
     * Closing the looting bag and resetting
     */
    public void closeLootbag() {
        player.getPA().sendTabAreaOverlayInterface(0);
        reset();
    }

    public void reset() {
        setWithdrawInterfaceOpen(false);
        setDepositInterfaceOpen(false);
    }
//TODO: deposit ONLY items that are given by helpful spirit NPC
    public void depositAllLootBag() {

        updateItemContainers();
    }

    public boolean handleButton(int buttonId) {
        if (buttonId == 156014) {
            closeLootbag();
            return true;
        }
        return false;
    }

    /**
     * Checks whether or not a player is allowed to configure the looting bag
     */
    //TODO: make it only openable inside tombs of amascut boundaries @Boundary.java
    public boolean canUseLootingBag() {
        return true;
    }



    public SuppliesContainer getSuppliesContainer() {
        return suppliesContainer;
    }

    public boolean isWithdrawInterfaceOpen() {
        return withdrawInterfaceOpen;
    }

    public void setWithdrawInterfaceOpen(boolean withdrawInterfaceOpen) {
        this.withdrawInterfaceOpen = withdrawInterfaceOpen;
    }

    public boolean isDepositInterfaceOpen() {
        return depositInterfaceOpen;
    }

    public void setDepositInterfaceOpen(boolean depositInterfaceOpen) {
        this.depositInterfaceOpen = depositInterfaceOpen;
    }

    public boolean isSelectDepositAmountInterfaceOpen() {
        return selectDepositAmountInterfaceOpen;
    }

    public void setSelectDepositAmountInterfaceOpen(boolean selectDepositAmountInterfaceOpen) {
        this.selectDepositAmountInterfaceOpen = selectDepositAmountInterfaceOpen;
    }

    public int getSelectedItem() {
        return selectedItem;
    }

    public void setSelectedItem(int selectedItem) {
        this.selectedItem = selectedItem;
    }

    public int getSelectedSlot() {
        return selectedSlot;
    }

    public void setSelectedSlot(int selectedSlot) {
        this.selectedSlot = selectedSlot;
    }

    public SuppliesUseAction getUseAction() {
        return useAction;
    }

    public void setUseAction(SuppliesUseAction useAction) {
        this.useAction = useAction;
    }
}
