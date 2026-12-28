package io.xeros.content.fusion;

import io.xeros.content.fireofexchange.FireOfExchange;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.items.GameItem;
import io.xeros.util.Misc;

import java.util.ArrayList;

public class FusionSystem {
    public static final int SKILLING_EASY = 33125, SKILLING_MEDIUM = 33126, SKILLING_HARD = 33127, SKILLING_ELITE = 33128;
    public static final int PVM_EASY = 33129, PVM_MEDIUM = 33130, PVM_HARD = 33131, PVM_ELITE = 33132;
    public static final int MISC_EASY = 33133, MISC_MEDIUM = 33134, MISC_HARD = 33135, MISC_ELITE = 33136;
    public static final int FOUNDRY_EASY = 33137, FOUNDRY_MEDIUM = 33138, FOUNDRY_HARD = 33139, FOUNDRY_ELITE = 33140;
    private static final int[] REQUIREMENT_INTERFACE_SLOTS = {37222, 37220, 37221, 37218, 37219};
    private static final int ENCHANT_ANIMATION = 8973;
    private static final int ENCHANT_GRAPHIC = 1913;

    private Player player;
    private FusionMaterials fusionMaterials;
    private ArrayList<FusionMaterials> fusionMaterialsArrayList;

    public FusionSystem(Player player) {this.player = player;}

    public boolean handleButton(int buttonId) {
        switch (buttonId) {
            case 37202:
                handleFusion();
                return true;
//            case 37226:
//                openInterface(FusionTypes.WEAPON);
//                return true;
//            case 37227:
//                openInterface(FusionTypes.ARMOUR);
//                return true;
//            case 37228:
//                openInterface(FusionTypes.ACCESSORY);
//                return true;
            case 37229:
                openInterface(FusionTypes.MISC);
                return true;
            case 93910:
                FireOfExchange.openDisenchantableItemsInterface(player);
                return true;
        }
        return false;
    }

    public void handleItemAction(int slot) {
        if (fusionMaterialsArrayList != null && slot >= 0 && slot < fusionMaterialsArrayList.size() && fusionMaterialsArrayList.get(slot) != null) {
            showFusion(fusionMaterialsArrayList.get(slot));
        }
    }

    public void showFusion(FusionMaterials fuse) {
        fusionMaterials = fuse;

        player.getPA().itemOnInterface(new GameItem(fuse.getReward().getId(), fuse.getReward().getAmount()), 37217,0);
        clearCrystalPreview();
        clearRequirementPreview();

        for (GameItem gameItem : fuse.getRequired()) {
            if (isSkillingCrystal(gameItem.getId())) {
                player.getPA().itemOnInterface(gameItem.getId(),player.getItems().getInventoryCount(gameItem.getId()),37215, 0);
            }
            if (isPvmCrystal(gameItem.getId())) {
                player.getPA().itemOnInterface(gameItem.getId(),player.getItems().getInventoryCount(gameItem.getId()),37216, 0);
            }
        }

        for (int i = 0; i < fuse.getRequired().length && i < REQUIREMENT_INTERFACE_SLOTS.length; i++) {
            GameItem requirement = fuse.getRequired()[i];
            player.getPA().itemOnInterface(requirement.getId(), requirement.getAmount(), REQUIREMENT_INTERFACE_SLOTS[i], 0);
        }

        player.getPA().sendString(37204, "");
        player.getPA().sendString(37203, "");

    }

    public void openInterface(FusionTypes type) {
        fusionMaterials = null;
        player.getPA().itemOnInterface(new GameItem(-1, 1), 37217,0);
        clearCrystalPreview();
        clearRequirementPreview();

        player.getPA().sendString(37204, "");
        player.getPA().sendString(37203, "");
        fusionMaterialsArrayList = FusionMaterials.getForType(type);
        for (int i = 0; i < 72; i++) {
            if (fusionMaterialsArrayList.size() > i) {
                player.getPA().itemOnInterface(fusionMaterialsArrayList.get(i).getReward().getId(), fusionMaterialsArrayList.get(i).getReward().getAmount(), 37237,i);
            } else {
                player.getPA().itemOnInterface(-1, 1, 37237, i);
            }
        }

        player.getPA().showInterface(37200);
    }

    public void handleFusion() {
        if (System.currentTimeMillis() - player.clickDelay <= 2200) {
            player.sendMessage("You must wait before trying to upgrade again!");
            return;
        }
        player.clickDelay = System.currentTimeMillis();

        if (fusionMaterials == null) {
            player.sendMessage("You need to select an item to enchant.");
            return;
        }

        FusionMaterials selectedFusion = fusionMaterials;
        if (!getRequirements(selectedFusion)) {
            return;
        }

        boolean savedMaterials = player.getPerkSytem().gameItems.stream().anyMatch(item -> item.getId() == 38072)
                && Misc.random(0, 100) <= 10;

        if (savedMaterials) {
            player.sendMessage("Your Fusionist perk saved your enchanting materials.");
        } else {
            for (GameItem gameItem : selectedFusion.getRequired()) {
                player.getItems().deleteItem2(gameItem.getId(), gameItem.getAmount());
            }
        }

        player.getItems().addItemUnderAnyCircumstance(selectedFusion.getReward().getId(), selectedFusion.getReward().getAmount());
        player.startAnimation(ENCHANT_ANIMATION);
        player.gfx0(ENCHANT_GRAPHIC);
        player.getPA().closeAllWindows();
        player.sendMessage("You successfully enchant your items!");

        if (selectedFusion.isRare()) {
            String msg = "@blu@<img=18>[ENCHANTING]<img=18>@red@ " + player.getDisplayName()
                    + " has successfully enchanted "
                    + selectedFusion.getReward().getDef().getName();

            PlayerHandler.executeGlobalMessage(msg);
        }

        fusionMaterials = null;

    }

    private boolean getRequirements(FusionMaterials data) {
        for (GameItem gameItem : data.getRequired()) {
            if (player.getItems().getInventoryCount(gameItem.getId()) < gameItem.getAmount()) {
                player.sendMessage("You don't have the required materials to enchant this item.");
                return false;
            }
        }
        return true;
    }

    private void clearCrystalPreview() {
        player.getPA().itemOnInterface(new GameItem(-1, 1), 37215, 0);
        player.getPA().itemOnInterface(new GameItem(-1, 1), 37216, 0);
        player.getPA().itemOnInterface(new GameItem(-1, 1), 37213, 0);
        player.getPA().itemOnInterface(new GameItem(-1, 1), 37214, 0);
    }

    private void clearRequirementPreview() {
        for (int interfaceSlot : REQUIREMENT_INTERFACE_SLOTS) {
            player.getPA().itemOnInterface(new GameItem(-1, 1), interfaceSlot, 0);
        }
    }

    private boolean isSkillingCrystal(int itemId) {
        return itemId == SKILLING_EASY || itemId == SKILLING_MEDIUM
                || itemId == SKILLING_HARD || itemId == SKILLING_ELITE;
    }

    private boolean isPvmCrystal(int itemId) {
        return itemId == PVM_EASY || itemId == PVM_MEDIUM
                || itemId == PVM_HARD || itemId == PVM_ELITE;
    }

}
