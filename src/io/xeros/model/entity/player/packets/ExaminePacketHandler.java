package io.xeros.model.entity.player.packets;

import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.player.PacketType;
import io.xeros.model.entity.player.Player;

public class ExaminePacketHandler implements PacketType {

    public static final int EXAMINE_ITEM = 134;
    public static final int EXAMINE_NPC = 137;

    @Override
    public void processPacket(Player c, int packetType, int packetSize) {
        switch (packetType) {
            case EXAMINE_ITEM:
                int item = c.getInStream().readInteger();
                int count = c.getInStream().readInteger();

                break;
            case EXAMINE_NPC:
                int npcIndex = c.getInStream().readUnsignedWord();

                break;
        }
    }
}
