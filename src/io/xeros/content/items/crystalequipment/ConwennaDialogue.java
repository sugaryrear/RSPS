package io.xeros.content.items.crystalequipment;

import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.content.skills.crafting.CraftingData;
import io.xeros.model.Npcs;
import io.xeros.model.entity.player.Player;

public class ConwennaDialogue {
    private static final int NPC = Npcs.CONWENNA_2;
    private static final int SHARD_UPCHARGE = 500;

    public ConwennaDialogue(Player player) {
        this(player, false);
    }

    public ConwennaDialogue(Player player, boolean directOptions) {
        DialogueBuilder dialogue = new DialogueBuilder(player).setNpcId(NPC);
        if (!directOptions) {
            dialogue.npc("I can craft you any of the enhanced crystal weapons","for an upcharge!");
        }
        dialogue.option(
                new DialogueOption("Bow of Faerdhinen (+50 shards)", p ->
                        SingingBowl.craftWeapon(p, CraftingData.crystalWeaponData.BOW_OF_FAERDHINEN.getProduct(), 50)),
                new DialogueOption("Bow of Faerdhinen (c) (+500 shards)", p ->
                        SingingBowl.craftWeapon(p, CraftingData.crystalWeaponData.BOW_OF_FAERDHINEN_CORRUPTED.getProduct(), SHARD_UPCHARGE)),
                new DialogueOption("Blade of Saeldor (+50 shards)", p ->
                        SingingBowl.craftWeapon(p, CraftingData.crystalWeaponData.BLADE_OF_SAELDOR.getProduct(), 50)),
                new DialogueOption("Blade of Saeldor (c) (+500 shards)", p ->
                        SingingBowl.craftWeapon(p, CraftingData.crystalWeaponData.BLADE_OF_SAELDOR_CORRUPTED.getProduct(), SHARD_UPCHARGE))
        );
        dialogue.send();
    }
}
