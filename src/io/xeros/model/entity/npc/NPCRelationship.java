package io.xeros.model.entity.npc;

import java.util.Arrays;
import java.util.Optional;


public class NPCRelationship {

    private static final java.util.logging.Logger log = java.util.logging.Logger.getLogger(NPCRelationship.class.getName());

    public static void setup() {
        int count = 0;
        for (NPC parent : NPCHandler.npcs) {//
            if (parent != null) {
                Optional<Relationship> relationshipOptional = forParent(parent.getNpcId());
                if (relationshipOptional.isPresent()) {
                    Relationship relationship = relationshipOptional.get();
                    for (NPC child : NPCHandler.npcs) {
                        if (child != null && child.parentNpc == -1 && Arrays.stream(relationship.childrenIds).anyMatch(id -> id == child.getNpcId()) && child.heightLevel == parent.heightLevel && child.getInstance() == parent.getInstance()) {
                            parent.addChild(child);
                            count++;
                        }
                        if (child != null && child.parentNpc == -1
                                && Arrays.stream(relationship.childrenIds).anyMatch(id -> id == child.getNpcId())
                                && child.heightLevel == parent.heightLevel
                                && child.getInstance() == parent.getInstance()) {

                            parent.addChild(child);
                            count++;
                        }
                    }
                }
            }
        }

        log.info("Initialized " + count + " npc relationships.");

    }

    public static Optional<Relationship> forParent(int parentId) {
        return Arrays.stream(Relationship.values()).filter(rel -> rel.parentId == parentId).findFirst();
    }

//these npcs will NOT respawn unless you kill their "children" AKA lets say u kill graador without killing his children well then you have to kill them or else he wont respawn!
    public enum Relationship {
        GENERAL_GRAADOR(2215, 2216, 2217, 2218), COMMANDER_ZILYANA(2205, 2206, 2207, 2208), KRIL_TSUTANOTH(3129, 3130, 3131, 3132), KREEARRA(3162, 3163, 3164, 3165);
        private final int parentId;
        private final int[] childrenIds;

        Relationship(int parentId, int... childrenIds) {
            this.parentId = parentId;
            this.childrenIds = childrenIds;
        }
    }
}
