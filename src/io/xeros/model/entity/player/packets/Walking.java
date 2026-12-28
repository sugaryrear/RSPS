package io.xeros.model.entity.player.packets;

import io.xeros.content.bosses.hespori.HesporiInstance;
import java.util.Optional;

import io.xeros.Server;
import io.xeros.content.item.lootable.MysteryBoxLootable;
import io.xeros.content.skills.Fishing;
import io.xeros.content.skills.SkillHandler;
import io.xeros.model.entity.player.Boundary;
import io.xeros.model.entity.player.PacketType;
import io.xeros.model.entity.player.PathFinder;
import io.xeros.model.entity.player.Player;
import io.xeros.model.items.pricechecker.PriceChecker;
import io.xeros.model.Animation;
import io.xeros.model.AnimationPriority;
import io.xeros.model.multiplayersession.MultiplayerSessionType;
import io.xeros.model.multiplayersession.duel.DuelSession;
import io.xeros.model.world.Clan;
import io.xeros.util.Misc;

/**
 * Walking packet
 **/
public class Walking implements PacketType {

	@Override
	public void processPacket(Player c, int packetType, int packetSize) {
		if (c.homeTeleportCommitted) return;
		if (c.getInstance() instanceof HesporiInstance hespori && hespori.escapeInput()) return;
		c.markWalkInput();
		Animation currentAnimation = c.getAnimation();
		if (currentAnimation == null || currentAnimation.getId() != Animation.RESET_ANIMATION.getId()
				&& currentAnimation.getAnimationPriority() == AnimationPriority.LOW) {
			c.stopAnimation();
		}
		if (c.getMovementState().isLocked() || c.getLock().cannotInteract(c))
			return;
		if (c.isFping()) {
			/**
			 * Cannot do action while fping
			 */
			return;
		}
		if (c.isDead || c.getHealth().getCurrentHealth() <= 0) {
			c.sendMessage("You are dead you cannot walk.");
			return;
		}
		if (!c.getMovementState().isAllowClickToMove() || c.isForceMovementActive()) {
			return;
		}
		if (c.respawnTimer > 3 || c.inTrade || c.teleTimer > 0) {
			return;
		}
		if (Server.getMultiplayerSessionListener().inSession(c, MultiplayerSessionType.TRADE)) {
			c.sendMessage("You must decline the trade to start walking.");
			return;
		}
		if (c.freezeTimer > 0) {
			c.sendMessage("A magical force stops you from moving.");
			return;
		}
		if (c.getInferno() != null && c.getInferno().cutsceneWalkBlock) {
			return;
		}
		if (c.morphed) {
			c.sendMessage("You cannot do this now.");
			return;
		}
		if (c.isStuck) {
			c.isStuck = false;
			c.sendMessage("@red@You've disrupted stuck command, you will no longer be moved home.");
			return;
		}
		if (c.getBankPin().requiresUnlock()) {
			c.getBankPin().open(2);
			return;
		}
		if (c.getInterfaceEvent().isActive()) {
			c.sendMessage("Please finish what you're doing.");
			c.getInterfaceEvent().draw();
			return;
		}
		if (MysteryBoxLootable.isSpinLocked(c)) {
			c.getPA().showInterface(47000);
			c.sendMessage("@red@[WARNING] @blu@Please do not interrupt or you @red@WILL@blu@ lose items! @red@NO REFUNDS");
			return;
		}
		DuelSession session = (DuelSession) Server.getMultiplayerSessionListener()
				.getMultiplayerSession(c, MultiplayerSessionType.DUEL);
		if (session != null && session.isWalkDisabled(c)) {
			return;
		}
		if (Server.getEventHandler().isRunning(c, "hometele")) {
			Server.getEventHandler().stop(c, "hometele");
		}
        // Cancel any emote that's still playing.
        if (System.currentTimeMillis() < c.emoteEndTime) {
            c.startAnimation(65535);
            c.gfx0(-1);
            c.emoteEndTime = 0L;
        }
		c.nextChat = 0;
		c.dialogueOptions = 0;
		c.homeTeleport = 50;
		c.interruptActions();
		if (c.xInterfaceId == 43933 || c.isChecking) {
			PriceChecker.clearConfig(c);
		}
		if (c.isIdle) {
			if (c.debugMessage)
				c.sendMessage("You are no longer in idle mode.");
			c.isIdle = false;
			if (c.clan == null) {
				Clan clan = Server.clanManager.getClan("help");
				if (clan != null) {
					clan.addMember(c);
				}
				c.getPA().refreshSkill(21);
				c.getPA().refreshSkill(22);
				c.getPA().refreshSkill(23);
			}
		}
		if (!c.getPosition().inClanWars() && !c.getPosition().inClanWarsSafe() && c.pkDistrict) {
			c.sendMessage("You did not leave the district properly, therefore your items have been deleted.");
			c.getItems().deleteAllItems();
		}
		if (c.rottenPotatoOption != "") {
			c.rottenPotatoOption = "";
		}
		if (c.getCurrentCombination().isPresent()) {
			c.setCurrentCombination(Optional.empty());
		}
		if (c.getPA().viewingOtherBank) {
			c.getPA().resetOtherBank();
		}
		if(c.isInTradingPost()) {
			c.inTradingPost = false;
			c.clickDelay = System.currentTimeMillis();
		}
		if(c.inBank) {
			c.inBank = false;
			c.clickDelay = System.currentTimeMillis();
		}
		if(c.inPresets) {
			c.inPresets = false;
			c.clickDelay = System.currentTimeMillis();
		}
		if(c.inLamp) {
			c.inLamp = false;
			c.clickDelay = System.currentTimeMillis();
		}
		if (c.afk_position != null) {
			c.afk_position = null;
			if (c.debugMessage)
				c.sendErrorMessage("Your afk position is now null");
		}
		if (session == null) {
			if (DuelSession.handleWalkWithoutSession(c)) {
				return;
			}
		} else if (session.handleWalkInput(c)) {
			return;
		}

		if (Boundary.isIn(c, Boundary.ICE_PATH)) {
			c.updateRunningToggled(false);
		}
		if (c.canChangeAppearance) {
			c.canChangeAppearance = false;
		}

		c.getPA().stopSkilling();
        //TODO: it still doesnt fix it
		if (c.playerSkilling[10] || c.fishing) {
			Fishing.stopFishingForMovement(c);
		}
		SkillHandler.isSkilling[12] = false;

		if (c.teleporting) {
			c.startAnimation(65535);
			c.teleporting = false;
			c.gfx0(-1);
			c.startAnimation(-1);
		}

		c.walkingToItem = false;

		c.clickNpcType = 0;
		c.clickObjectType = 0;
		if (c.isBanking)
			c.isBanking = false;
		if (c.tradeStatus >= 0) {
			c.tradeStatus = 0;
		}

		if (packetType == 248 || packetType == 164) {
			c.faceUpdate(0);
			c.attacking.reset();
		}

		c.getPA().removeAllWindows();
		if (c.stopPlayerSkill) {
			SkillHandler.resetPlayerSkillVariables(c);
			c.stopPlayerSkill = false;
		}

/*
		if (c.isListing) { //item bug fix - makes people wield their item after closing the interface randomly
			c.getPA().closeAllWindows();
			Listing.resetEverything(c);
		}*/
		if (packetType == 248) {
			packetSize -= 14;
		}

		int steps = (packetSize - 5) / 2;
		int[][] path = new int[steps][2];

		int firstStepX = c.getInStream().readSignedWordBigEndianA();

		for (int i = 0; i < steps; i++) {
			path[i][0] = c.getInStream().readSignedByte();
			path[i][1] = c.getInStream().readSignedByte();
		}

		int firstStepY = c.getInStream().readSignedWordBigEndian();
		boolean runPath = c.getInStream().readSignedByteC() == 1;

		for (int i = 0; i < steps; i++) {
			path[i][0] += firstStepX;
			path[i][1] += firstStepY;
		}

		int pathX = steps > 0 ? path[(steps - 1)][0] : firstStepX;
		int pathY = steps > 0 ? path[(steps - 1)][1] : firstStepY;
		if (Misc.distance(c.absX, c.absY, pathX, pathY) < 35) {
			PathFinder.getPathFinder().findRoute(c, pathX, pathY, true, 0, 0);
			c.setNewWalkCmdIsRunning(runPath);
		}
	}

}
