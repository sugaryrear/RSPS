package io.xeros.content;

import java.util.Arrays;
import java.util.Optional;

import io.xeros.model.definitions.ItemDef;
import io.xeros.model.definitions.WeaponStats;

public class Sounds {
//list of all sounds: https://rune-server.org/threads/osrs-sound-effect-list.689179/
    private static final int DEFAULT_EQUIP_SOUND = 2244;

    private static final SoundId[] EQUIP_ITEM_SOUNDS = {
            // Equipment
/*            new SoundId(2241, "d'hide"),
            new SoundId(2239, "chainbody", "platebody"),
            new SoundId(2440, "helm"), //TODO Find all new equipment sounds
            new SoundId(2442, "platelegs", "plateskirt"),
            new SoundId(2237, "boots"),*/
            new SoundId(2248, "sword", "scimitar", "mace", "flail", "axe", "pickaxe", "battleaxe", "greataxe", "voidwaker"),
            new SoundId(2247, "staff", "spear", "hasta", "lance", "sceptre"),
            new SoundId(2244, "bow", "blowpipe", "arrow"),

            new SoundId(2249, "whip"),
            new SoundId(2235, "bolt"),
    };

    public static int getEquipItemSound(int item) {
        String name = ItemDef.forId(item).getName().toLowerCase();
        Optional<SoundId> itemEquipSound = Arrays.stream(EQUIP_ITEM_SOUNDS).filter(id -> Arrays.stream(id.identifier).anyMatch(name::contains)).findFirst();
        if (itemEquipSound.isPresent()) {
            return itemEquipSound.get().soundId;
        }
        WeaponStats weaponStats = WeaponStats.forId(item);
        Integer equipSoundId = weaponStats == null ? null : weaponStats.getEquipSoundId();
        return equipSoundId != null && equipSoundId > 0 ? equipSoundId : DEFAULT_EQUIP_SOUND;
    }

    private static class SoundId {
        private final String[] identifier;
        private final int soundId;

        public SoundId(int soundId, String...identifier) {
            this.identifier = identifier;
            this.soundId = soundId;
        }
    }
}
