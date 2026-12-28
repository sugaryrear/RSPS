package io.xeros.content.combat.weapon.imp;

import io.xeros.model.entity.npc.NPC;

import java.util.Locale;
//TODO: move this to like better place (maybe just CombatItems.java java file or something)
public final class KerisPartisanCombat {

    private KerisPartisanCombat() {
    }

    public static boolean isAffectedTarget(NPC npc) {
        if (npc == null) {
            return false;
        }

        String name = npc.getDefinition().getName().toLowerCase(Locale.ROOT);
        return name.contains("kalphite")
                || name.contains("scabarite")   || name.contains("kephri")
                || name.equals("scarabs")
                || name.contains("scarab");
    }
}
