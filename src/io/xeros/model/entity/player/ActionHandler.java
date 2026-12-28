package io.xeros.model.entity.player;

import io.xeros.Server;
import io.xeros.content.items.BarrowsEquipment;
import io.xeros.content.skills.runecrafting.ouriana.OurianaBanker;
import io.xeros.model.entity.npc.NPC;
import io.xeros.model.entity.player.packets.npcoptions.*;
import io.xeros.model.entity.player.packets.objectoptions.*;

public class ActionHandler {

	private final Player c;

	public ActionHandler(Player Client) {
		this.c = Client;
	}

	public void firstClickObject(int objectType, int obX, int obY) {
		ObjectOptionOne.handleOption(c, objectType, obX, obY);
	}

	public void secondClickObject(int objectType, int obX, int obY) {
		ObjectOptionTwo.handleOption(c, objectType, obX, obY);
	}

	public void thirdClickObject(int objectType, int obX, int obY) {
		ObjectOptionThree.handleOption(c, objectType, obX, obY);
	}

	public void fourthClickObject(int objectType, int obX, int obY) {
		ObjectOptionFour.handleOption(c, objectType, obX, obY);
	}
	public void fifthClickObject(int objectType, int obX, int obY) {
		ObjectOptionFive.handleOption(c, objectType, obX, obY);
	}
	public void firstClickNpc(NPC npc) {
		if (BarrowsEquipment.handleNpcOption(c, npc, 1)) return;
		if (!Server.getMultiplayerSessionListener().inAnySession(c)
				&& (c.getTrails().talkToPuzzleNpc(npc.getNpcId())
				|| c.getQuesting().getRuneMysteriesQuest().handleNpcClick(npc, 1))) {
			c.clickNpcType = 0;
			c.clickedNpcIndex = c.npcClickIndex;
			c.npcClickIndex = 0;
			return;
		}
		NpcOptionOne.handleOption(c, npc.getNpcId());
		NpcOptions.handle(c, npc, 1);
	}

	public void secondClickNpc(NPC npc) {
		if (BarrowsEquipment.handleNpcOption(c, npc, 2)) return;
		NpcOptionTwo.handleOption(c, npc.getNpcId());
		NpcOptions.handle(c, npc, 2);
	}

	public void thirdClickNpc(NPC npc) {
		if (BarrowsEquipment.handleNpcOption(c, npc, 3)) return;
		NpcOptionThree.handleOption(c, npc.getNpcId());
		NpcOptions.handle(c, npc, 3);
	}

	public void fourthClickNpc(NPC npc) {
		if (BarrowsEquipment.handleNpcOption(c, npc, 4)) return;
		NpcOptionFour.handleOption(c, npc.getNpcId());
		NpcOptions.handle(c, npc, 4);
	}

}
