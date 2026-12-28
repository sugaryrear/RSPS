package io.xeros.model.entity.player.packets;

import io.xeros.Configuration;
import io.xeros.Server;
import io.xeros.content.LatestUpdates;
import io.xeros.content.PlayerEmotes;
import io.xeros.content.QuestTab;
import io.xeros.content.UimStorageChest;

import io.xeros.content.achievement.inter.AchieveV2;
import io.xeros.content.bosses.hespori.Hespori;
import io.xeros.content.cheatprevention.CheatEngineBlock;
import io.xeros.content.collection_log.CollectionRewards;
import io.xeros.content.combat.magic.Arceuus;
import io.xeros.content.combat.magic.CombatSpellData;
import io.xeros.content.combat.magic.MagicRequirements;
import io.xeros.content.combat.magic.NonCombatSpellData;
import io.xeros.content.combat.magic.data.CityTeleports;
import io.xeros.content.combat.magic.data.EnchantBolt;
import io.xeros.content.combat.melee.CombatPrayer;
import io.xeros.content.combat.melee.QuickPrayers;
import io.xeros.content.combat.stats.MonsterKillLog;
import io.xeros.content.combat.weapon.WeaponData;
import io.xeros.content.commands.all.Donateclaim;
import io.xeros.content.commands.all.Voted;
import io.xeros.content.commands.owner.equip;
import io.xeros.content.deals.CosmeticDeals;
import io.xeros.content.deals.Deals;
import io.xeros.content.deals.TimeOffers;
import io.xeros.content.dialogue.*;
import io.xeros.content.fireofexchange.FireOfExchange;
import io.xeros.content.help.HelpDatabase;
import io.xeros.content.item.lootable.LootableInterface;
import io.xeros.content.itemskeptondeath.ItemsKeptOnDeathInterface;
import io.xeros.content.leaderboards.LeaderboardInterface;
import io.xeros.content.minigames.barrows.CorrectFirstClickButton;
import io.xeros.content.minigames.coinflip.CoinFlip;
import io.xeros.content.playerinformation.CharacterInformationPanel;
import io.xeros.content.polls.PollTab;
import io.xeros.content.preset.PresetManager;
import io.xeros.content.prestige.PrestigePerks;
import io.xeros.content.questing.QuestInterfaceV2;
import io.xeros.content.skills.Cooking;
import io.xeros.content.skills.agility.BrimhavenAgilityArena;
import io.xeros.content.skills.crafting.BattlestaveMaking;
import io.xeros.content.skills.crafting.BraceletMaking;
import io.xeros.content.skills.crafting.CraftingData.tanningData;
import io.xeros.content.skills.crafting.GlassBlowing;
import io.xeros.content.skills.crafting.LeatherMaking;
import io.xeros.content.skills.crafting.Tanning;
import io.xeros.content.skills.slayer.NewInterface;
import io.xeros.content.skills.construction.sawmill.Sawmill;
import io.xeros.content.skills.smithing.Smelting;
import io.xeros.content.teleportv2.inter.TeleportInterface;
import io.xeros.content.tournaments.TourneyManager;
import io.xeros.content.tutorial.TutorialDialogue;
import io.xeros.content.vote_panel.VotePanelInterface;
import io.xeros.content.ytmanager.YTManager;
import io.xeros.model.Items;
import io.xeros.model.SoundType;
import io.xeros.model.Spell;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.npc.NPCHandler;
import io.xeros.model.entity.npc.pets.PetHandler;
import io.xeros.model.entity.player.*;
import io.xeros.model.entity.player.mode.Mode;
import io.xeros.model.entity.player.mode.ModeType;
import io.xeros.model.entity.player.mode.group.GroupIronmanBank;
import io.xeros.model.entity.player.packets.dialogueoptions.FiveOptions;
import io.xeros.model.entity.player.packets.dialogueoptions.FourOptions;
import io.xeros.model.entity.player.packets.dialogueoptions.OptionHandler;
import io.xeros.model.entity.player.packets.dialogueoptions.ThreeOptions;
import io.xeros.model.entity.player.packets.dialogueoptions.TwoOptions;
import io.xeros.model.items.ContainerUpdate;
import io.xeros.model.items.GameItem;
import io.xeros.model.items.bank.BankItem;
import io.xeros.model.items.bank.BankTab;
import io.xeros.model.items.pricechecker.PriceChecker;
import io.xeros.model.multiplayersession.MultiplayerSession;
import io.xeros.model.multiplayersession.MultiplayerSessionStage;
import io.xeros.model.multiplayersession.MultiplayerSessionType;
import io.xeros.model.multiplayersession.duel.DuelSession;
import io.xeros.model.multiplayersession.duel.DuelSessionRules;
import io.xeros.model.multiplayersession.flowerpoker.FlowerPokerSession;
import io.xeros.model.multiplayersession.trade.TradeSession;
import io.xeros.model.shops.ShopAssistant;
import io.xeros.model.world.Clan;
import io.xeros.sql.displayname.ChangeDisplayName;
import io.xeros.sql.ingamestore.StoreInterface;
import io.xeros.sql.refsystem.RefManager;
import io.xeros.util.Misc;
import io.xeros.util.discord.Discord;
import io.xeros.util.discord.DiscordIntegration;

import io.xeros.util.logging.player.ClickButtonLog;
import io.xeros.util.logging.player.ReceivedPacketLog;
import io.xeros.util.offlinestorage.ItemCollection;
import io.xeros.util.task.TaskManager;

import java.awt.*;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static io.xeros.util.discord.DiscordIntegration.connectedAccounts;

/**
 * Clicking most buttons
 */
public class ClickingButtons implements PacketType {

    @Override
    public void processPacket(final Player c, int packetType, int packetSize) {
        int actionButtonId = Misc.hexToInt(c.getInStream().buffer, 0, packetSize);
        int realButtonId = c.getInStream().readUnsignedWord();
        if (c.debugMessage) {
            c.sendMessage("actionbutton: " + actionButtonId + ", DialogueID: " + c.dialogueAction + ", real id: " + realButtonId);
        }

  //      Server.getLogging().write(new ClickButtonLog(c, actionButtonId, realButtonId, false));
    //    Server.getLogging().write(new ReceivedPacketLog(c, 185, "actionbutton: " + actionButtonId + ", DialogueID: " + c.dialogueAction + ", real id: " + realButtonId));

        if (c.isDead || c.getHealth().getCurrentHealth() <= 0) {
            return;
        }

        if (BrimhavenAgilityArena.handleButton(c, actionButtonId)
                || BrimhavenAgilityArena.handleButton(c, realButtonId)) {
            return;
        }

        if (c.getInstance() != null
                && (c.getInstance().handleClickButton(c, actionButtonId)
                || c.getInstance().handleClickButton(c, realButtonId))) {
            return;
        }
//todo optimize this so its only in barrows/while you are in barrows areas?
        CorrectFirstClickButton.handleButton(c, actionButtonId);
        if (c.getQuesting().clickButton(realButtonId)) {
            return;
        }
        if (c.getBlastFurnace().handleButton(c, realButtonId)) {
            return;
        }
        if (io.xeros.content.skills.construction.Construction.handleButtonClick(realButtonId, c)
                || io.xeros.content.skills.construction.Construction.handleButtonClick(actionButtonId, c)) {
            return;
        }

        if (c.isFping()) return;

      //  c.getPA().sendSound(2266, SoundType.SOUND);

        if (CosmeticDeals.checkCosmeticPurchase(c, realButtonId)) {
            return;
        }
        if (c.getTradePost().handleButton(realButtonId)) {
            return;
        }
        if (YTManager.buttonHandler(c, realButtonId)) {
            return;
        }

        if (CoinFlip.handleButton(c, realButtonId)) {
            return;
        }

        if (realButtonId == 60972 || realButtonId == 60985 || realButtonId == 61033) {
            if (c.getBjManager() != null) {
                switch (realButtonId) {
                    case 60972 -> c.getBjManager().showRules();
                    case 60985 -> c.getBjManager().split();
                    case 61033 -> c.getBjManager().surrender();
                }
            }
            return;
        }

        if (realButtonId == 60976) {
            if (c.getBjManager() == null) {
                return;
            }
            c.getBjManager().placeBet(c.bettingAmount);
            return;
        }
        if (realButtonId == 60975) {
            if (c.getBjManager() == null) {
                return;
            }
            c.getBjManager().doubleDown();
            return;
        }
        if (realButtonId == 60952) {
            if (c.getBjManager() == null) {
                return;
            }
            c.getBjManager().close();
            return;
        }
        if (realButtonId == 60974) {
            if (c.getBjManager() == null) {
                return;
            }
            c.getBjManager().stand();
            return;
        }

        if (realButtonId == 60973) {
            if (c.getBjManager() == null) {
                return;
            }
            c.getBjManager().hit();
            return;
        }

        if (TimeOffers.buttonHandler(c, realButtonId)) {
            return;
        }

        if (Deals.buttonHandler(c, realButtonId)) {
            return;
        }

        for (PrestigePerks value : PrestigePerks.values()) {
            if (value.button == realButtonId) {
                PrestigePerks.HandleButtons(c, value);
                return;
            }
        }

        if (PrestigePerks.handleEquipPerkExamine(c, realButtonId)) {
            return;
        }

//        if (QuestInterfaceV2.handleQuestV2Buttons(c, realButtonId)) {
//            return;
//        }

        if (realButtonId == 24476 || realButtonId == 38323  ||  realButtonId == 17466 || realButtonId == 24487 || realButtonId == 24963) {
            c.getPA().closeAllWindows();
            return;
        }
        if (realButtonId == 24479) {
            ItemCollection.depositAllToBank(c);
            return;
        }
        if (realButtonId == 18915) {
            c.getPA().closeAllWindows();
            return;
        }

        if (realButtonId == 23357) {
            c.getWheelOfFortune().start();
            return;
        }
        if (realButtonId == 23379) {
            c.getPA().sendInterfaceHidden(23374, true);
            c.getPA().sendInterfaceHidden(23366, true);
            c.getWheelOfFortune().start();
            return;
        }
        if (realButtonId == 23376) {
            //Hide reward interface
            c.getPA().sendInterfaceHidden(23374, true);
            c.getPA().sendInterfaceHidden(23366, true);
            return;
        }
        if (realButtonId == 23364) {
            c.getPA().closeAllWindows();
            return;
        }


        if (realButtonId == 60407) {
            StoreInterface.Checkout(c);
            return;
        }

        if (StoreInterface.buttonHandler(c, actionButtonId)) {
            return;
        }

//        if (c.getAchievements().claimAll(realButtonId, c)) {
//            return;
//        }

        if (AchieveV2.ButtonHandler(c, realButtonId)) {
            return;
        }

        if (c.getModeSelection().clickButton(actionButtonId))
            return;

        if (RefManager.handleButton(c, realButtonId)) {
            return;
        }

        if (c.getAchievements().clickButton(realButtonId)) {
            return;
        }

        if (NewInterface.handleButton(c, realButtonId) || NewInterface.handleButton(c, actionButtonId)) {//the new slayer interface
            return;
        }

        if (CollectionRewards.handleButton(c, realButtonId)) {
            return;
        }

        if (actionButtonId == 253234 || actionButtonId == 145114 || actionButtonId == 146026 || actionButtonId == 146126 || actionButtonId == 213234 || actionButtonId == 215122 || actionButtonId == 89217) {
            c.getPA().closeAllWindows();
            return;
        }

        if (actionButtonId == 146130) {
            DiscordIntegration.buttonClick(c);
            return;
        }

        if (actionButtonId == 146128) {
            if (!connectedAccounts.containsValue(c.getDiscordUser())) {
                c.sendErrorMessage("You've already disconnected your Discord account.");
                return;
            }
            DiscordIntegration.disconnectUser(c);
            return;
        }

        if (actionButtonId == 146129) {
            if (connectedAccounts.containsValue(c.getDiscordUser())) {
                c.sendErrorMessage("You've already linked your Discord account.");
                return;
            }
            DiscordIntegration.enterTag(c);
            return;
        }


        if (c.isIdle) {
            if (c.debugMessage)
                c.sendMessage("You are no longer in idle mode.");
            c.isIdle = false;
            if (c.clan == null && c.getRights().isOrInherits(Right.HELPER)) {
                Clan clan = Server.clanManager.getClan("help");
                if (clan != null) {
                    clan.addMember(c);
                }
                c.getPA().refreshSkill(21);
                c.getPA().refreshSkill(22);
                c.getPA().refreshSkill(23);
            }
        }

        if (TutorialDialogue.inTutorial(c)) {
            if (actionButtonId == 9154) {
                c.attemptLogout();
                return;
            }/*
			if (c.getModeSelection().clickButton(actionButtonId))
				return;*/
            dialogueOption(c, actionButtonId);
            return;
        }

        if (c.getMovementState().isLocked())
            return;
        if (c.getLootingBag().handleButton(actionButtonId)) {
            return;
        }
        //this is clicking stuff in the tombs of amascut helpful supplies
        if (c.getSupplies().handleButton(actionButtonId)) {
            return;
        }
        if (c.getPrestige().prestigeClicking(actionButtonId)) {
            return;
        }
        if (TourneyManager.getSingleton().handleActionButtons(c, actionButtonId)) {
            return;
        }

//        if (c.getExpLock().ExpLockClicking(actionButtonId)) {
//            return;
//        }
        if (PollTab.handleActionButton(c, actionButtonId)) {
            return;
        }
        if (c.getRunePouch().handleButton(actionButtonId)) {
            return;
        }
//        if (c.getInterfaceEvent().isActive()) {
//            c.getInterfaceEvent().clickButton(actionButtonId);
//            return;
//        }
        if (c.getSlayer().onActionButton(actionButtonId)) {
            return;
        }
        if (PresetManager.getSingleton().handleActionButtons(c, actionButtonId)) {
            return;
        }
        if (VotePanelInterface.handleActionButton(c, actionButtonId)) {
            return;
        }
        if (Voted.handleVoteSiteButton(c, actionButtonId) || Voted.handleVoteSiteButton(c, realButtonId)) {
            return;
        }
        if (c.getCollectionLog().handleActionButtons(c, actionButtonId)) {
            return;
        }
        if (TeleportInterface.handleButton(c, realButtonId)) {
            return;
        }
//        if (c.getUpgradeInterface().handleButton(realButtonId)) {
//            return;
//        }
//        if (FireOfExchange.handleButton(c, realButtonId)) {
//            return;
//        }
//        if (c.getFusionSystem().handleButton(realButtonId)) {
//            return;
//        }
        if (c.getDeathInterface().handleButton(realButtonId)) {
            return;
        }
        if (c.getQuestTab().handleHelpTabActionButton(actionButtonId)) {
            return;
        }
/*		if (SlayerRewardsInterface.clickButton(c, actionButtonId)) {
			return;
		}*/
        if (LootableInterface.button(c, actionButtonId)) {
            return;
        }
        if (c.attacking.clickWeaponTabButton(actionButtonId)) {
            return;
        }
/*		if (c.getModeSelection().clickButton(actionButtonId)) {
			return;
		}*/
/*
		if (c.getNotificationsTab().clickButton(actionButtonId)) {
			return;
		}
*/

        if (LeaderboardInterface.handleButtons(c, realButtonId)) {
            return;
        }

        // (TeleportationInterface.actions(c, actionButtonId)) {
        // return;
        // }
//		Listing.postButtons(c, actionButtonId);

        /** Drop Manager Buttons **/
        if (actionButtonId >= 128240 && actionButtonId <= 129113) {
            Server.getDropManager().select(c, actionButtonId);
            return;
        }

        if (actionButtonId == 166027) {
            c.sendMessage("[@red@Warning@bla@] If using anti-aliasing with fullscreen, you may experience lag.");
            return;
        }
        /*
         * if (actionButtonId >= 175205 && actionButtonId <= 176149) { int id = 175204;
         * if (!StaffControl.isUsingControl) { StaffControl.loadOnPlayerOptions(c);
         * StaffControl.username = p.playerName;
         * c.getPA().sendFrame126("<col=0xFF981F>Player: " + p.playerName, 45254); }
         * c.setSidebarInterface(2, 45000); }
         */
        if (actionButtonId >= 232182 && actionButtonId <= 233022) {
            HelpDatabase.getDatabase().view(c, actionButtonId);
            HelpDatabase.getDatabase().delete(c, actionButtonId);
            return;
        }
        // if (BattlestaveMaking.handleActions(c, actionButtonId)) {
        // return;
        // }
        /*
         * if (actionButtonId >= 166035 && actionButtonId < 166035 +
         * DropManager.AMOUNT_OF_TABLES) { Server.getDropManager().select(c,
         * actionButtonId); return; }
         */
        if (actionButtonId == 15040) {
            c.getDH().sendDialogues(68, -1);
            return;
        }

        if (actionButtonId == 15041) {
            Server.getDropManager().open2(c);
            return;
        }

        if (actionButtonId == 166023) {
            c.getPA().removeAllWindows();
            return;
        }
        c.getPestControlRewards().click(actionButtonId);
        if (c.getTitles().click(actionButtonId)) {
            return;
        }
        if (c.battlestaffDialogue) {
            BattlestaveMaking.craftBattlestave(c, actionButtonId);
        }
        if (c.craftDialogue) {
            LeatherMaking.craftLeather(c, actionButtonId);
        }
        if (c.braceletDialogue) {
            BraceletMaking.craftBracelet(c, actionButtonId);
        }
        for (tanningData t : tanningData.values()) {
            if (actionButtonId == t.getButtonId(actionButtonId)) {
                Tanning.tanHide(c, actionButtonId);
            }
        }

        DuelSession duelSession = null;
        c.getFletching().select(actionButtonId);
        GlassBlowing.glassBlowing(c, actionButtonId);
        PlayerEmotes.performEmote(c, actionButtonId);

        QuickPrayers.clickButton(c, actionButtonId);
        dialogueOption(c, actionButtonId);
        makeOptions(c, actionButtonId);
        if (c.getQuestTab().handleActionButton(realButtonId)) {
            return;
        }
        switch(realButtonId) {
//            case 10406:
//                QuestTab.updateAllQuestTabs();
//                break;
            case 55:
                AchieveV2.Open(c);
                break;
            case 10282:
                c.getCollectionLog().openInterface(c);
                c.getQuesting().handleHelpTabActionButton(realButtonId);
                return;
            case 10283:
                Server.getDropManager().openDefault(c);
                c.getQuesting().handleHelpTabActionButton(realButtonId);
                return ;
            case 10284:
                LootableInterface.openInterface(c);
                c.getQuesting().handleHelpTabActionButton(realButtonId);
                return ;
            case 10285:
                MonsterKillLog.openInterface(c);
                c.getQuesting().handleHelpTabActionButton(realButtonId);
                return;
//            case 10286:
//             //   CharacterInformationPanel.Open(c);
//              //  c.getQuesting().handleHelpTabActionButton(realButtonId);
//                return;

            case 59820:
if(!c.showallquests){
                c.getPA().sendConfig(798, 1);
                c.showallquests = true;
            } else {
    c.getPA().sendConfig(798, 0);
    c.showallquests = false;
            }

                break;
            case 1514://worldhover click
                TeleportInterface.open(c);
                c.getPA().sendConfig(798, 1);
                break;
            case 1515://bond click
                StoreInterface.openInterface(c);
                break;
            case 1517://exp lock button  click
                c.getExpLock().OpenExpLock();
                break;
            case 1513://wiki search
                String header = "search wiki";
                c.getPA().sendEnterString(header, (pl, otherName) -> {
                    pl.sendMessage("@red@Opening wiki ");
                    pl.getPA().sendFrame126("https://oldschool.runescape.wiki/?search="+ otherName.replace(" ", "_"), 12000);

                });
                break;
            case 14670:
                c.getPA().closeAllWindows();

                if (c.getRights().hasStaffPosition()) {
                    HelpDatabase.getDatabase().openDatabase(c);
                } else {
                    c.getPA().showInterface(59525);
                }
                break;
            case 14666:
                c.getPA().sendFrame126(Configuration.WEBSITE, 12000);
                break;
            case 14669:
                c.getPA().sendFrame126(Configuration.HISCORES_LINK, 12000);
                break;
            case 14668:
                c.getPA().sendFrame126(Configuration.DISCORD_INVITE, 12000);
                break;
            case 14667:
           // case 14568:
            case 42509:
                StoreInterface.openInterface(c);

                break;

            case 61975:
                StoreInterface.showRewardInterface(c, false);
                break;
            case 63009:
                StoreInterface.showRewardInterface(c, true);
                break;
            case 65036:
                if (System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }
//                if (!c.inBank) {
//                    CheatEngineBlock.BankAlert(c);
//                    return;
//                }
                c.inPresets = true;
                //if (c.getRights().contains(Right.STAFF_MANAGER)) {
                PresetManager.getSingleton().open(c);
                //c.sendMessage("@red@Presets are being fixed, will be back soon."); // its sending this message even though its slashed out
                break;
            case 42506:
                if(c.acceptAid){
                    c.getPA().setConfig(427, 0);
                    c.acceptAid = false;
                } else {
                    c.getPA().setConfig(427,1);
                    c.acceptAid = true;
                }
                break;

            case 14620:
                LatestUpdates.latestupdates(c);
                break;
            case 14621://archive of news
                LatestUpdates.latestupdatesArchive(c);
                break;
            case 14677://vote
                VotePanelInterface.openInterface(c, true);
                break;
            case 8654:

                c.getSI().attackComplex(1);
                c.getSI().selected = 0;

                break;
            case 8657:

                c.getSI().strengthComplex(1);
                c.getSI().selected = 1;

                break;
            case 8660:

                c.getSI().defenceComplex(1);
                c.getSI().selected = 2;

                break;
            case 8663:

                c.getSI().rangedComplex(1);
                c.getSI().selected = 3;

                break;
            case 8666:

                c.getSI().prayerComplex(1);
                c.getSI().selected = 4;

                break;
            case 8669:

                c.getSI().magicComplex(1);
                c.getSI().selected = 5;

                break;
            case 8655:

                c.getSI().hitpointsComplex(1);
                c.getSI().selected = 7;

                break;
            case 8672: // runecrafting
                c.getSI().runecraftingComplex(1);
                c.getSI().selected = 6;
                break;
            case 8658: // agility
                c.getSI().agilityComplex(1);
                c.getSI().selected = 8;
                break;
            case 8661: // herblore
                c.getSI().herbloreComplex(1);
                c.getSI().selected = 9;
                break;
            case 8664: // thieving
                c.getSI().thievingComplex(1);
                c.getSI().selected = 10;
                break;
            case 8667: // crafting
                c.getSI().craftingComplex(1);
                c.getSI().selected = 11;
                break;
            case 8670: // fletching
                c.getSI().fletchingComplex(1);
                c.getSI().selected = 12;
                break;
            case 12162:// slayer
                c.getSI().slayerComplex(1);
                c.getSI().selected = 13;
                break;
            case 8656:// mining
                c.getSI().miningComplex(1);
                c.getSI().selected = 14;
                break;
            case 8659: // smithing
                c.getSI().smithingComplex(1);
                c.getSI().selected = 15;
                break;
            case 8662: // fishing
                c.getSI().fishingComplex(1);
                c.getSI().selected = 16;
                break;
            case 8665: // cooking
                c.getSI().cookingComplex(1);
                c.getSI().selected = 17;
                break;
            case 8668: // firemaking
                c.getSI().firemakingComplex(1);
                c.getSI().selected = 18;
                break;
            case 8671: // woodcut
                c.getSI().woodcuttingComplex(1);
                c.getSI().selected = 19;
                break;
            case 13928: // farming
                c.getSI().farmingComplex(1);
                c.getSI().selected = 20;
                break;
            case 35192: // hunter
                c.getSI().hunterComplex(1);
                c.getSI().selected = 21;
                break;
            case 35193: // construction
                c.getSI().constructionComplex(1);
                c.getSI().selected = 22;
                break;
            case 8846: // tab 1
                c.getSI().menuCompilation(1);
                break;

            case 8823: // tab 2
                c.getSI().menuCompilation(2);
                break;

            case 8824: // tab 3
                c.getSI().menuCompilation(3);
                break;

            case 8827: // tab 4
                c.getSI().menuCompilation(4);
                break;

            case 8837: // tab 5
                c.getSI().menuCompilation(5);
                break;

            case 8840: // tab 6
                c.getSI().menuCompilation(6);
                break;

            case 8843: // tab 7
                c.getSI().menuCompilation(7);
                break;

            case 8859: // tab 8
                c.getSI().menuCompilation(8);
                break;

            case 8862: // tab 9
                c.getSI().menuCompilation(9);
                break;

            case 8865: // tab 10
                c.getSI().menuCompilation(10);
                break;

            case 15303: // tab 11
                c.getSI().menuCompilation(11);
                break;

            case 15306: // tab 12
                c.getSI().menuCompilation(12);
                break;
            case 15309: // tab 13
                c.getSI().menuCompilation(13);
                break;

            case 59006:
             //   c.setSidebarInterface(8, 50651);
                break;
            case 59007:
             //   c.setSidebarInterface(8, 50650);
                break;
            case 14370://view time played


                long milliseconds = (long) c.playTime * 600;
                long days = TimeUnit.MILLISECONDS.toDays(milliseconds);
                long hours = TimeUnit.MILLISECONDS.toHours(milliseconds - TimeUnit.DAYS.toMillis(days));
                String time = days + " days, " + hours + " hrs";


                if(!c.showingtimeplayed){
                    c.getPA().sendString(32578,"Time played: @gr1@"+ time);
                    c.showingtimeplayed = true;
                } else {
                    c.getPA().sendString(32578, "Time played: Click to reveal.");
                    c.showingtimeplayed = false;
                }
                break;
            case 1164: //varrock
            case 1167: //lumb
            case 1170: //fally
            case 1174: //cammy
            case 1540: //ardy
            case 1541: //watchtower
            case 7455: //trollheim
                case 32649: //kourend
                //ancients
            case 13035:
            case 13045:
            case 13053:
            case 13061:
            case 13069:
            case 13079:
            case 13087:
            case 13095:
                //lunar
            case 30064: //moonclan
            case 30083: //ourania
            case 30106: //waterbirth
            case 30138: //barbarian
            case 30162: //khazard
            case 30226: //fishing guild
            case 30250: //catherby
            case 20266: //ice plateu
            case 202166: //house
            case 14784: // Arceuus Library
            case 19208://house
                CityTeleports.teleport(c, realButtonId);
                break;

            case 62354://switching to curses
                c.getDH().sendDialogues(20377, -1);
                break;

            case 14804://arceeus resurrection/thrall
                Arceuus.handleButton(c, realButtonId);
                break;
            case 62357://switching to curses
                c.getDH().sendDialogues(62357, -1);
                break;

            case 15364://refresh the tab that says donate etc in player panel
                Donateclaim.refreshInbox(c);
                break;
            case 34153://statistics close button
                //case 14564:
                //bring it into focus
                c.getPA().sendFrame70(-1000,0, 82021);
                break;
            case 34152://statistics
                c.getPA().updatepoints();

               c.getPA().sendFrame70(0,0, 82021);

                break;
            case 48472:// ? button in upgrade now interface
                int category = c.getRights().isOrInherits(Right.DONATOR) ? 1 : c.getRights().isOrInherits(Right.SUPER_DONATOR) ? 2 : 0;
                c.getPA().openmembershipbenefits(category);
                break;
// GREAT_DONATOR(9, "6D0000", SUPER_DONATOR), // $100 - Red
//    EXTREME_DONATOR(17, "005C6D", GREAT_DONATOR), // $250 - blue
//    MAJOR_DONATOR(18, "4a4a4a", EXTREME_DONATOR), // $500 - black
//    SUPREME_DONATOR(32, "e38400", MAJOR_DONATOR), // $750 - orange
//    GILDED_DONATOR(8, "e3bd00", SUPREME_DONATOR), // $1000 - Yellow
//    PLATINUM_DONATOR(33, "ffffff", GILDED_DONATOR), // $1500 - White
//    APEX_DONATOR(34, "fb00ff", PLATINUM_DONATOR), // $2000 - Transparent
//    ALMIGHTY_DONATOR(35, "2fff00", APEX_DONATOR), // $3000 - Lime Green
            case 47669://great
                c.getPA().openmembershipbenefits(0);
                break;
            case 47670://EXTREME_DONATOR
                c.getPA().openmembershipbenefits(1);
                break;
            case 47671://MAJOR_DONATOR
                c.getPA().openmembershipbenefits(2);
                break;

            case 47672://SUPREME_DONATOR
                c.getPA().openmembershipbenefits(3);
                break;
            case 47673://GILDED_DONATOR
                c.getPA().openmembershipbenefits(4);
                break;
            case 47665://PLATINUM_DONATOR
                c.getPA().openmembershipbenefits(5);
                break;
            case 47666://APEX_DONATOR
                c.getPA().openmembershipbenefits(6);
                break;
            case 47667://ALMIGHTY_DONATOR
                c.getPA().openmembershipbenefits(7);
                break;
            case 34154:
//				if(c.instatspanel)
//					return;
                c.getPA().openmembershipbenefits(0);
                break;


//            case 14570: //View Inbox button
////				if(c.instatspanel)
////					return;
//                Donateclaim.claimDonations(c);
//                break;

            case 47466:
                c.sendMessage("changetomembershipbenefits##0");
                break;
            case 14661:
                ChangeDisplayName.clickChangeName(c);
                break;

                }
        switch (actionButtonId) {
            case 58025:
            case 58026:
            case 58027:
            case 58028:
            case 58029:
            case 58030:
            case 58031:
            case 58032:
            case 58033:
            case 58034:
                c.getBankPin().bankPinEnter(actionButtonId);
                break;
            case 58074:
                c.getBankPin().closeBankPin();
                break;
            case 58073:
                if (c.hasBankpin && !c.requestPinDelete) {
                    c.requestPinDelete = true;
                    c.getBankPin().dateRequested();
                    c.getBankPin().dateExpired();
                    //   c.getDialogueHandler().sendDialogues(1017, 1);
                    c
                            .sendMessage(
                                    "[Notice] A PIN delete has been requested. Your PIN will be deleted in "
                                            + c.getBankPin().recovery_Delay
                                            + " days.");
                    c.sendMessage(
                            "To cancel this change just type in the correct PIN.");
                } else {
                    c
                            .sendMessage(
                                    "[Notice] Your PIN is already pending deletion. Please wait the entire 2 days.");
                    c.getPA().closeAllWindows();
                }
                break;
            case 58230:
                if (!c.hasBankpin) {
                    c.getBankPin().openPin();
                } else if (c.hasBankpin && c.enterdBankpin) {
                    c.getBankPin().resetBankPin();
                    c.sendMessage(
                            "Your PIN has been deleted as requested.");
                } else {
                    c
                            .sendMessage(
                                    "Please enter your Bank Pin before requesting a delete.");
                    c
                            .sendMessage(
                                    "You can do this by simply opening your bank. This is to verify it's really you.");
                    c.getPA().closeAllWindows();
                }
                break;
            case 108012: // call follower
                if (c.petSummonId > 0) {
                    Arrays.stream(NPCHandler.npcs).filter(npc -> npc != null && npc.spawnedBy == c.getIndex()).forEach(npc -> {
                        if (PetHandler.isPet(npc.getNpcId())) {
                            npc.teleport(new Position(c.getX(), c.getY(), c.getHeight()));
                        }
                    });
                } else {
                    c.sendMessage("You don't have a pet.");
                }
                break;
            case 132111: //abyssal demon
                c.getPA().startTeleport(1671, 10087, (c.getIpAddress().equalsIgnoreCase("81.105.18.0") ? 4 : 0), "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132112: //ankou
                c.getPA().startTeleport(1642, 9996, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132113://black demon
                c.getPA().startTeleport(1721, 10085, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132114://bronze dragon
                c.getPA().startTeleport(1648, 10098, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132115://brutal black dragon
                c.getPA().startTeleport(1615, 10093, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132116://brutal blue dragon
                c.getPA().startTeleport(1635, 10075, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132117://brutal red dragon
                c.getPA().startTeleport(1614, 10074, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132118://cyclops
                c.getPA().startTeleport(1650, 10019, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132119://dagannoth
                c.getPA().startTeleport(1666, 9997, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132120://dust devil
                c.getPA().startTeleport(1715, 10025, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132121://deviant spectre
                c.getPA().startTeleport(1607, 10011, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132122://fire giant
                c.getPA().startTeleport(1632, 10058, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132123://ghost
                c.getPA().startTeleport(1662, 10024, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132124://greater demon
                c.getPA().startTeleport(1685, 10086, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132125://greater nech
                c.getPA().startTeleport(1701, 10080, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132126://hellhound
                c.getPA().startTeleport(1646, 10065, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132127://hill giant
                c.getPA().startTeleport(1653, 10037, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132128://iron dragon
                c.getPA().startTeleport(1665, 10089, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132129://king sand crab
                c.sendMessage("This NPC is currently unavailable in the Catacombs.");//done
                break;
            case 132130://magic axe
                c.getPA().startTeleport(1640, 10035, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132131://moss giant
                c.getPA().startTeleport(1689, 10033, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132132://mutated bloodveld
                c.getPA().startTeleport(1677, 10074, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132133://possessed pickaxe
                c.getPA().startTeleport(1640, 10035, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132134://steel dragon
                c.getPA().startTeleport(1608, 10054, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132135://shade
                c.getPA().startTeleport(1607, 10028, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132136://skeleton
                c.getPA().startTeleport(1639, 10046, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132137://twisted banshee
                c.getPA().startTeleport(1617, 9997, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132138://warped jelly
                c.getPA().startTeleport(1687, 9996, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 132139://dark beast
                c.getPA().startTeleport(1621, 10060, 0, "MODERN", false);//done
                c.getPA().closeAllWindows();
                break;
            case 185152:
                c.getCollectionLog().openInterface(c);
                break;
            case 19236:
                if (c.getOutStream() != null) {
                    c.getOutStream().createFrame(248);
                    c.getOutStream().writeWordA(54000);
                    c.getOutStream().writeUnsignedWord(5065);
                    c.flushOutStream();
                }
                break;
            case 128196:
                if (c.getRights().isOrInherits(Right.DONATOR)) {
                    CosmeticOverride.openInterface(c);
                } else {
                    c.sendMessage("You must be a @red@donator@bla@ to use this feature.");
                }
                break;
            case 108003:
                if (System.currentTimeMillis() - c.logoutDelay > 10000) {
                    PriceChecker.open(c);
                } else {
                    c.sendMessage("I can't open this in combat..");
                }
                break;
            case 111131:
                if (c.xInterfaceId == 43933 || c.isChecking) {
                    PriceChecker.clearConfig(c);
                    c.getPA().closeAllWindows();
                }
                break;
            case 111133:
                PriceChecker.depositall(c);
                break;
            case 57057:
                c.getBH().teleportToTarget();
                break;
            case 183156:
                if (!c.inDonatorBox &&
                        !c.getUltraInterface().isActive() &&
                        !c.getSuperBoxInterface().isActive() &&
                        !c.getNormalBoxInterface().isActive() &&
                        !c.getFoeInterface().isActive() &&
                        !c.getYoutubeMysteryBox().isActive() &&
                        !c.getChristmasBox().isActive() &&
                        !c.getArboBox().isActive() &&
                        !c.getCoxBox().isActive() &&
                        !c.getTobBox().isActive() &&
                        !c.getDonoBox().isActive() &&
                        !c.getCosmeticBox().isActive() &&
                        !c.getMiniArboBox().isActive() &&
                        !c.getMiniCoxBox().isActive() &&
                        !c.getMiniDonoBox().isActive() &&
                        !c.getMiniNormalMysteryBox().isActive() &&
                        !c.getMiniSmb().isActive() &&
                        !c.getMiniTobBox().isActive() &&
                        !c.getMiniUltraBox().isActive()) {
                    CheatEngineBlock.DonatorBoxAlert(c);
                    return;
                }
                if (!(c.getSuperMysteryBox().canMysteryBox) || !(c.getNormalMysteryBox().canMysteryBox) ||
                        !(c.getUltraMysteryBox().canMysteryBox) || !(c.getFoeMysteryBox().canMysteryBox) ||
                        !(c.getYoutubeMysteryBox().canMysteryBox) || !(c.getChristmasBox().canMysteryBox) ||
                        !(c.getArboBox().canMysteryBox) || !(c.getCoxBox().canMysteryBox) ||
                        !(c.getTobBox().canMysteryBox) || !(c.getDonoBox().canMysteryBox) ||
                        !(c.getCosmeticBox().canMysteryBox) || !(c.getMiniArboBox().canMysteryBox) ||
                        !(c.getMiniCoxBox().canMysteryBox) || !(c.getMiniDonoBox().canMysteryBox) ||
                        !(c.getMiniNormalMysteryBox().canMysteryBox) || !(c.getMiniSmb().canMysteryBox) ||
                        !(c.getMiniTobBox().canMysteryBox) || !(c.getMiniUltraBox().canMysteryBox)
                ) {
                    c.getPA().showInterface(47000);
                    c.sendMessage("@red@[WARNING] @blu@Please do not interrupt or you @red@WILL@blu@ lose items! @red@NO REFUNDS");
                    return;
                }//how do i get this button up

                switch (c.boxCurrentlyUsing) {
                    case 12789:
                        c.getYoutubeMysteryBox().spin();
                        break;
                    case 12161:
                        c.getChristmasBox().spin();
                        break;
                    case 13346: //ultra rare
                        c.getUltraMysteryBox().spin();
                        break;
                    case 6831: //f2p box
                        c.getF2pDivisionBox().spin();
                        break;
                    case 6829: //p2p box
                        c.getP2pDivisionBox().spin();
                        break;
                    case 6199:
                        c.getNormalMysteryBox().spin();
                        break;
                    case 6828:
                        c.getSuperMysteryBox().spin();
                        break;
                    case 6855://aka pet box
                        c.getFoeMysteryBox().spin();
                        break;
                    case 12579:
                        c.getArboBox().spin();
                        break;
                    case 12582:
                        c.getCoxBox().spin();
                        break;
                    case 12588:
                        c.getDonoBox().spin();
                        break;
                    case 19891:
                        c.getTobBox().spin();
                        break;
                    case 19897:
                        c.getCosmeticBox().spin();
                        break;
                    case 6680:
                        c.getMiniArboBox().spin();
                        break;
                    case 12585:
                        c.getMiniCoxBox().spin();
                        break;
                    case 19887:
                        c.getMiniDonoBox().spin();
                        break;
                    case 6679:
                        c.getMiniNormalMysteryBox().spin();
                        break;
                    case 6677:
                        c.getMiniSmb().spin();
                        break;
                    case 19895:
                        c.getMiniTobBox().spin();
                        break;
                    case 6678:
                        c.getMiniUltraBox().spin();
                        break;
                }
                break;
//            case 117112:
//            case 117131:
//            case 117154:
//            case 117186:
//            case 117210:
//            case 118018:
//            case 118042:
//            case 118058:
//            case 4140:
//            case 4143:
//            case 4146:
//            case 4150:
//            case 6004:
//            case 6005:
//            case 29031:
//            case 50235:
//            case 50245:
//            case 50253:
//            case 51005:
//            case 53014:
//            case 51023:
//            case 51031:
//            case 51039:
//                TeleportInterface.open(c);
////                cleanList(player);
////                TeleportInterface.sendMonsterTab(player);
//                break;

/*			case 130131:
				c.getPA().removeAllWindows();
				c.sendMessage("@bla@You currently have @red@"+c.exchangePoints +"@bla@ Exchange Points.");
				c.sendMessage("@bla@Examine pets or use @red@::foepets@bla@ to learn more about the FoE pets.");
				c.getShops().openShop(171);
				break;*/
            case 130131:
                c.getPA().removeAllWindows();
                c.getDH().sendDialogues(130135, 7456); //asks if you want to delete your item in foe or not
                break;

            /*
             * case 166056: c.getPA().showInterface(53000); break;
             */
            case 75007:
     EnchantBolt.openInterface(c);
                break;
            case 90077:
                c.getPA().showInterface(37700);
                break;

            case 113234:// Players online
                c.sendMessage("There are currently " + PlayerHandler.getPlayerCount() + " players online.");
                break;

            case 226158:
                if (!c.inBank && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }
                if (!c.inBank) {
                    CheatEngineBlock.BankAlert(c);
                    return;
                }
                c.placeHolders = !c.placeHolders;
                c.getPA().sendChangeSprite(58014, c.placeHolders ? (byte) 1 : (byte) 0);
//			if (!c.placeHolders) {
//				for (BankTab bankTab : c.getBank().getBankTab()) {
//					for (BankItem item : bankTab.getItems()) {
//						if (item.getAmount() <= 0) {
//							c.getBank().getBankTab(bankTab.getTabId()).remove(item, 1, false);
//						}
//					}
//				}
//				c.getPA().closeAllWindows();
//			}
                break;

            // Close interface for drop checker
            case 152109:
            case 128234:
            case 186122://lookback
            case 174194:

            case 59004:

            case 162030:
            case 164018:
            case 160042:
            case 140162:
                c.getPA().removeAllWindows();
                break;

            case 242150:
            case 154078:
            case 116181:
            case 24150:
            case 250002:
            case 140244:
            case 141088:
            case 148122:
                c.getPA().closeAllWindows();
                break;

            case 183155:
                if (!(c.getSuperMysteryBox().canMysteryBox) || !(c.getNormalMysteryBox().canMysteryBox) || !(c.getUltraMysteryBox().canMysteryBox) || !(c.getFoeMysteryBox().canMysteryBox)
                        || !(c.getYoutubeMysteryBox().canMysteryBox) || !(c.getChristmasBox().canMysteryBox) || !(c.getArboBox().canMysteryBox)
                        || !(c.getCoxBox().canMysteryBox) || !(c.getTobBox().canMysteryBox)
                        || !(c.getDonoBox().canMysteryBox) || !(c.getCosmeticBox().canMysteryBox)
                        || !(c.getMiniArboBox().canMysteryBox) || !(c.getMiniCoxBox().canMysteryBox)
                        || !(c.getMiniDonoBox().canMysteryBox) || !(c.getMiniNormalMysteryBox().canMysteryBox)
                        || !(c.getMiniSmb().canMysteryBox) || !(c.getMiniTobBox().canMysteryBox)
                        || !(c.getMiniUltraBox().canMysteryBox)) {
                    c.getPA().showInterface(47000);
                    c.sendMessage("@red@[WARNING] @blu@Please do not interrupt or you @red@WILL@blu@ lose items! @red@NO REFUNDS");
                    break;
                }
                c.getPA().closeAllWindows();
                break;
            case 185150:
                c.getPA().sendFrame126(Configuration.DONATOR_BENEFITS_LINK, 12000);
                break;
            case 185151:
            case 166048:
                c.getTitles().display();
                break;

            case 148137:
                c.getPA().sendInterfaceHidden(1, 38020);
                c.getPA().sendChangeSprite(38006, (byte) 1);
                c.getPA().sendChangeSprite(38007, (byte) 1);
                c.getPA().sendChangeSprite(38008, (byte) 1);
                c.sendMessage("You decided to end your donation to the well of goodwill.");
                break;

            case 23132:
                c.setSidebarInterface(0, 2423);
               // c.setSidebarInterface(1, 13917); // Skilltab > 3917
                c.setSidebarInterface(1, 3917); // Skilltab > 3917
                c.setSidebarInterface(2, 10280);
                c.setSidebarInterface(3, 3213);
                c.setSidebarInterface(4, 1644);
                c.setSidebarInterface(5, 15608);
                switch (c.playerMagicBook) {
                    case 0:
                        c.setSidebarInterface(6, 938); // modern
                        break;

                    case 1:
                        c.setSidebarInterface(6, 838); // ancient
                        break;

                    case 2:
                        c.setSidebarInterface(6, 29999); // ancient
                        break;
                }
                c.setSidebarInterface(7, 18128);
                c.setSidebarInterface(8, 5065);
                c.setSidebarInterface(9, 5715);
                c.setSidebarInterface(10, 2449);
                c.setSidebarInterface(11, 42500); // wrench tab
                c.setSidebarInterface(12, 147); // run tab
                c.playerStandIndex = 808;
                c.morphed = false;
                c.isNpc = false;
                c.setUpdateRequired(true);
                c.appearanceUpdateRequired = true;
                break;

            case 19136:
                QuickPrayers.toggle(c);
                c.getPA().sendFrame36(197, 1);
                break;
            case 19137:
                for (int p = 0; p < CombatPrayer.PRAYER.length; p++) { // reset prayer glows
                    if (c.prayerActive[p]) {
                        c.sendMessage("You need to deactivate your active prayers before doing this.");
                        return;
                    }
                }
                c.isSelectingQuickprayers = true;
                c.setSidebarInterface(5, 17200);
                break;

            case 114093:
                c.setSidebarInterface(2, 29265); // 29265
                break;
            case 114083:
                c.setSidebarInterface(2, 638);
                break;


            /**
             * Dialogue Handling
             */


            case 255255:
                c.sendMessage("You reset your experience counter.");
                c.setExperienceCounter(0L);
                break;

            case 135114:
            case 92122:
            case 118026:
                if (c.getPosition().inClanWars() || c.getPosition().inClanWarsSafe()) {
                    c.sendMessage("@cr10@You can not teleport from here, speak to the doomsayer to leave.");
                    return;
                }
                c.getBH().teleportToTarget();
                break;

            case 4135:
            case 62005:
                NonCombatSpellData.attemptDate(c, actionButtonId);
                break;

            case 55095: // Destroy item yes
                c.getPA().removeAllWindows();
                if (c.destroyItem == null || c.destroyItem.getItemId() == -1 || c.isDead)
                    return;

                if (!c.getItems().isItemInInventorySlot(c.destroyItem.getItemId(), c.destroyItem.getItemSlot()))
                    return;

                int itemId = c.destroyItem.getItemId();
                switch (c.destroyItem.getType()) {
                    case DESTROY:
                        if (ItemDef.forId(itemId).isStackable())
                            return;
                        if(itemId == Items.SUPPLIES)//Tombs of amascut supplies make sure to clear the inside/array!
                            c.getSupplies().getSuppliesContainer().clear();
                        c.getItems().deleteItem(c.destroyItem.getItemId(), c.destroyItem.getItemSlot(), 1);
                        break;
                    case DROP:
                        DropItem.dropItem(c, c.destroyItem.getItemId(), c.destroyItem.getItemSlot());
                        break;
                    case LOW_ALCH:
                    case HIGH_ALCH:
                        c.usingMagic = true;
                        c.getPA().alchemy(itemId, c.destroyItem.getType() == DestroyType.HIGH_ALCH ? "high" : "low");
                        break;
                }

                c.destroyItem = null;
                break;
            case 55096: // Destroy item no
                c.getPA().removeAllWindows();
                c.destroyItem = null;
                break;



            case 226162:
                if (System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                if (!c.inBank) {
                    GroupIronmanBank.bankAll(c, false);
                    return;
                }

                if (!c.inBank) {
                    CheatEngineBlock.BankAlert(c);
                    return;
                }
                if (c.getPA().viewingOtherBank) {
                    c.getPA().resetOtherBank();
                    return;
                }
                if (!c.isBanking)
                    return;

                for (int slot = 0; slot < c.playerItems.length; slot++) {
                    if (c.playerItems[slot] > 0 && c.playerItemsN[slot] > 0) {
                        c.getItems().addToBank(c.playerItems[slot] - 1, c.playerItemsN[slot], false);
                    }
                }
                c.getItems().addContainerUpdate(ContainerUpdate.INVENTORY);
                c.getItems().queueBankContainerUpdate();
                c.getItems().resetTempItems();
                break;

            case 226170:
                if (System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                if (!c.inBank) {
                    GroupIronmanBank.bankAll(c, true);
                    return;
                }

                if (!c.inBank) {
                    CheatEngineBlock.BankAlert(c);
                    return;
                }
                if (c.getPA().viewingOtherBank) {
                    c.getPA().resetOtherBank();
                    return;
                }
                if (!c.isBanking)
                    return;
                if (c.getBankPin().requiresUnlock()) {
                    c.isBanking = false;
                    c.getBankPin().open(2);
                    return;
                }
                if (!c.getMode().isBankingPermitted()) {
                    c.sendMessage("You cannot do that with a storage chest.");
                    return;
                }
                for (int slot = 0; slot < c.playerEquipment.length; slot++) {
                    if (c.playerEquipment[slot] > 0 && c.playerEquipmentN[slot] > 0) {
                        if (c.getItems().addEquipmentToBank(c.playerEquipment[slot], slot, c.playerEquipmentN[slot],
                                false)) {
                            c.getItems().equipItem(-1, 0, slot);
                        } else {
                            c.sendMessage("Your bank is full.");
                            break;
                        }
                    }
                }
                c.getPA().resetAutocast();
                c.getItems().addContainerUpdate(ContainerUpdate.INVENTORY);
                c.getItems().queueBankContainerUpdate();
                c.getItems().resetTempItems();
                break;

            case 226186:
            case 226198:
            case 226209:
            case 226220:
            case 226231:
            case 226242:
            case 226253:
            case 227008:
            case 227019:
                if (!c.inBank && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }
                if (!c.isBanking) {
                    c.getPA().removeAllWindows();
                    return;
                }
                if (c.getBankPin().requiresUnlock()) {
                    c.isBanking = false;
                    c.getBankPin().open(2);
                    return;
                }
                int tabId = actionButtonId == 226186 ? 0
                        : actionButtonId == 226198 ? 1
                        : actionButtonId == 226209 ? 2
                        : actionButtonId == 226220 ? 3
                        : actionButtonId == 226231 ? 4
                        : actionButtonId == 226242 ? 5
                        : actionButtonId == 226253 ? 6
                        : actionButtonId == 227008 ? 7
                        : actionButtonId == 227019 ? 8 : -1;
                if (tabId <= -1 || tabId > 8)
                    return;
                c.previousTab = c.getBank().getCurrentBankTab().getTabId();
                BankTab tab = c.getBank().getBankTab(tabId);
                if (tab.getTabId() == c.getBank().getCurrentBankTab().getTabId())
                    return;
                if (tab.size() <= 0 && tab.getTabId() != 0) {
                    c.sendMessage("Drag an item into the new tab slot to create a tab.");
                    return;
                }
                c.getBank().setCurrentBankTab(tab);
                c.getPA().player.itemAssistant.openUpBank();
                break;

            case 226197:
            case 226208:
            case 226219:
            case 226230:
            case 226241:
            case 226252:
            case 227007:
            case 227018:
                if (c.getPA().viewingOtherBank) {
                    c.getPA().resetOtherBank();
                    return;
                }
                if (!c.isBanking) {
                    c.getPA().removeAllWindows();
                    return;
                }
                if (c.getBankPin().requiresUnlock()) {
                    c.isBanking = false;
                    c.getBankPin().open(2);
                    return;
                }
                tabId = actionButtonId == 226197 ? 1
                        : actionButtonId == 226208 ? 2
                        : actionButtonId == 226219 ? 3
                        : actionButtonId == 226230 ? 4
                        : actionButtonId == 226241 ? 5
                        : actionButtonId == 226252 ? 6
                        : actionButtonId == 227007 ? 7
                        : actionButtonId == 227018 ? 8 : -1;
                tab = c.getBank().getBankTab(tabId);
                if (tab == null || tab.getTabId() == 0 || tab.size() == 0) {
                    c.sendMessage("You cannot collapse this tab.");
                    return;
                }
//			if (tab.size() + c.getBank().getBankTab()[0].size() >= Configuration.BANK_TAB_SIZE) {
//				c.sendMessage("You cannot collapse this tab. The contents of this tab and your");
//				c.sendMessage("main tab are greater than " + Configuration.BANK_TAB_SIZE + " unique items.");
//				return;
//			}
                for (BankItem item : tab.getItems()) {
                    if (!c.getMode().isBankingPermitted()) {
                        if (!UimStorageChest.isStorageItem(c, item.getId())) {
                            c.sendMessage("Your game mode prohibits use of the banking system.");
                            return;
                        }
                    }
                    c.getBank().getBankTab()[0].add(item);
                }
                tab.getItems().clear();
                c.getBank().openTab(0);
                c.getPA().player.itemAssistant.openUpBank();
                break;

            case 226185:
            case 226196:
            case 226207:
            case 226218:
            case 226229:
            case 226240:
            case 226251:
            case 227006:
            case 227017:
                if (c.getPA().viewingOtherBank) {
                    c.getPA().resetOtherBank();
                    return;
                }
                if (!c.isBanking) {
                    c.getPA().removeAllWindows();
                    return;
                }
                if (c.getBankPin().requiresUnlock()) {
                    c.isBanking = false;
                    c.getBankPin().open(2);
                    return;
                }
                tabId = actionButtonId == 226185 ? 0
                        : actionButtonId == 226196 ? 1
                        : actionButtonId == 226207 ? 2
                        : actionButtonId == 226218 ? 3
                        : actionButtonId == 226229 ? 4
                        : actionButtonId == 226240 ? 5
                        : actionButtonId == 226251 ? 6
                        : actionButtonId == 227006 ? 7
                        : actionButtonId == 227017 ? 8 : -1;
                tab = c.getBank().getBankTab(tabId);
                long value = 0;
                if (tab == null || tab.size() == 0)
                    return;
                for (BankItem item : tab.getItems()) {
                    long tempValue = item.getId() - 1 == 995 ? 1 : ShopAssistant.getItemShopValue(item.getId() - 1);
                    value += tempValue * item.getAmount();
                }

                c.sendMessage("<col=255>The total net worth of tab " + tab.getTabId() + " is </col><col=600000>"
                        + Misc.insertCommas(String.valueOf(value)) + " gp</col>.");

                if (tabId == 0) {
                    value = 0;
                    for (BankTab tabIt : c.getBank().getBankTab()) {
                        for (BankItem item : tabIt.getItems()) {
                            long tempValue = item.getId() - 1 == 995 ? 1 : ShopAssistant.getItemShopValue(item.getId() - 1);
                            value += tempValue * item.getAmount();
                        }
                    }

                    c.sendMessage("<col=255>The total net worth of all tabs is </col><col=600000>"
                            + Misc.insertCommas(String.valueOf(value)) + " gp</col>.");
                }
                break;

            case 22024:
            case 86008:
                c.getPA().player.itemAssistant.openUpBank();
                break;
            /** End Achievement Interface - Grant **/
            // case 113248: //Spawntab
            // c.getPA().sendFrame171(0, 36200);
            // c.setSidebarInterface(2, 36200); //638
            // break;
            // case 141112:
            // c.setSidebarInterface(2, 638); //638
            // c.getPA().sendFrame171(1, 36200);
            // c.getPA().sendFrame126("Name", 36202);
            // c.getPA().sendFrame126("Amount", 36205);
            // break;

            case 164034:
            case 164035:
            case 164036:
            case 164037:
                int index = actionButtonId - 164034;
                String[] removed = c.getSlayer().getRemoved();
                if (index < 0 || index > removed.length - 1) {
                    return;
                }
                if (removed[index].isEmpty()) {
                    c.sendMessage("There is no task in this slot that is being blocked.");
                    return;
                }
                removed[index] = "";
                c.getSlayer().setRemoved(removed);
                c.getSlayer().updateCurrentlyRemoved();
                break;

            case 164028:
                c.getSlayer().cancelTask();
                break;
            case 164029:
                c.getSlayer().removeTask();
                break;
            case 251246:
                c.getPA().removeAllWindows();
                for (int i = 0; i < 12; i++) {
                    c.getPA().itemOnInterface(-1, -1, 64503, i);
                }
                break;

            case 114121:
                c.getDiaryManager().getVarrockDiary().display();
                break;
            case 114122:
                c.getDiaryManager().getArdougneDiary().display();
                break;
            case 114123:
                c.getDiaryManager().getDesertDiary().display();
                break;
            case 114124:
                c.getDiaryManager().getFaladorDiary().display();
                break;
            case 114125:
                c.getDiaryManager().getFremennikDiary().display();
                break;
            case 114126:
                c.getDiaryManager().getKandarinDiary().display();
                break;
            case 114127:
                c.getDiaryManager().getKaramjaDiary().display();
                break;
            case 114128:
                c.getDiaryManager().getLumbridgeDraynorDiary().display();
                break;
            case 114129:
                c.getDiaryManager().getMorytaniaDiary().display();
                break;
            case 114130:
                c.getDiaryManager().getWesternDiary().display();
                break;
            case 114134:
                c.getDiaryManager().getWildernessDiary().display();
                break;
            case 40196:
            case 39244:
                break;
            case 39243:
                c.forcedChat("My KDR is [Kills: " + c.killcount + " Deaths " + c.deathcount + "]");
                break;
            case 39241:
			/*long milliseconds = (long) c.playTime * 600;
			long days = TimeUnit.MILLISECONDS.toDays(milliseconds);
			long hours = TimeUnit.MILLISECONDS.toHours(milliseconds - TimeUnit.DAYS.toMillis(days));
			String time = days + " days, " + hours + " hours.";
			c.forcedChat("I've played Sovark for a total of : " + time);*/
                break;

            case 113240:
                //c.forcedChat("I currently have: " + c.pkp + " PK Points.");
                break;
            case 113241:
                //	c.forcedChat("I currently have: " + c.donatorPoints + " Donator Points.");
                break;
            case 113242:
                //c.forcedChat("I currently have: " + c.votePoints + " Vote Points.");
                break;
            case 113243:
                //c.forcedChat("I currently have: " + c.pcPoints + " PC Points.");
                break;
            case 185154: // view the forums
                c.getPA().sendFrame126(Configuration.WEBSITE, 12000);
                break;
            case 185155: // Discord
                c.getPA().sendFrame126(Configuration.DISCORD_INVITE, 12000);
                break;
            case 185156: // Store
            case 166013:
                c.getPA().sendFrame126(Configuration.STORE_LINK, 12000);
                break;
            case 185157: // in-game rules
                c.getPA().sendFrame126(Configuration.RULES_LINK, 12000);
                break;
            case 185158: // forum guides
                c.getPA().sendFrame126(Configuration.GUIDES_LINK, 12000);
                break;
            case 113244:
                c.forcedChat("I currently have: " + c.getArenaPoints() + " Mage Arena Points.");
                break;
            case 113246:
                c.sendMessage("@blu@I currently have: " + c.getSlayer().getConsecutiveTasks() + " consecutive slayer tasks.");
                break;
            case 56129:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 21;
                c.sendMessage("lampbox##21");
                c.sendMessage("You select Construction");
                break;
            case 56131:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 22;
                c.sendMessage("lampbox##22");
                c.sendMessage("You select Hunter");
                break;
            case 10252:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 0;
                c.sendMessage("lampbox##0");
                c.sendMessage("You select Attack");
                break;
            case 10253:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 2;
                c.sendMessage("You select Strength");
                c.sendMessage("lampbox##1");
                break;
            case 10254:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 4;
                c.sendMessage("You select Ranged");
                c.sendMessage("lampbox##2");
                break;
            case 10255:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 6;
                c.sendMessage("You select Magic");
                c.sendMessage("lampbox##3");
                break;
            case 11000:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 1;
                c.sendMessage("You select Defence");
                c.sendMessage("lampbox##4");
                break;

            case 11001:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 3;
                c.sendMessage("You select Hitpoints");
                c.sendMessage("lampbox##5");
                break;
            case 11002:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 5;
                c.sendMessage("You select Prayer");
                c.sendMessage("lampbox##6");
                break;
            case 11003:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 16;
                c.sendMessage("You select Agility");
                c.sendMessage("lampbox##7");
                break;
            case 11004:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 15;
                c.sendMessage("You select Herblore");
                c.sendMessage("lampbox##8");
                break;
            case 11005:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 17;
                c.sendMessage("You select Thieving");
                c.sendMessage("lampbox##9");
                break;
            case 11006:
                if (c.inLamp == false && c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 12;
                c.sendMessage("You select Crafting");
                c.sendMessage("lampbox##10");
                break;
            case 11007:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 20;
                c.sendMessage("You select Runecrafting");
                c.sendMessage("lampbox##11");
                break;
            case 47002:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 18;
                c.sendMessage("You select Slayer");
                c.sendMessage("lampbox##19");
                break;
            case 54090:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 19;
                c.sendMessage("You select Farming");
                c.sendMessage("lampbox##20");
                break;
            case 11008:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 14;
                c.sendMessage("You select Mining");
                c.sendMessage("lampbox##12");
                break;
            case 11009:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 13;
                c.sendMessage("You select Smithing");
                c.sendMessage("lampbox##13");
                break;
            case 11010:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 10;
                c.sendMessage("You select Fishing");
                c.sendMessage("lampbox##14");
                break;
            case 11011:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 7;
                c.sendMessage("You select Cooking");
                c.sendMessage("lampbox##15");
                break;
            case 11012:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 11;
                c.sendMessage("You select Firemaking");
                c.sendMessage("lampbox##16");
                break;
            case 11013:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 8;
                c.sendMessage("You select Woodcutting");
                c.sendMessage("lampbox##17");
                break;
            case 11014:
                if (c.inLamp == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
                    return;
                }

                c.antiqueItemResetSkillId = 9;
                c.sendMessage("You select Fletching");
                c.sendMessage("lampbox##18");
                break;
            case 11015:
//				if (c.inLamp == false && AvatarOfCreation.activeKronosSeed == false && System.currentTimeMillis() - c.clickDelay <= 2200) {
//					return;
//				}
//				if (c.getItems().playerHasItem(13148)) {
//					if (c.getItems().freeEquipmentSlots() != 14) {
//						c.sendMessage("Please take off all equipment before doing this.");
//						return;
//					}
//					if (c.antiqueItemResetSkillId == 3) {
//						c.sendMessage("@red@You cannot reset your hitpoints level.");
//						return;
//					}
//					c.playerLevel[c.antiqueItemResetSkillId] = 1;
//					c.playerXP[c.antiqueItemResetSkillId] = c.getPA().getXPForLevel(1) + 1;
//					c.getPA().refreshSkill(c.antiqueItemResetSkillId);
//					c.getPA().setSkillLevel(c.antiqueItemResetSkillId, c.playerLevel[c.antiqueItemResetSkillId], c.playerXP[c.antiqueItemResetSkillId]);
//					c.getItems().deleteItem(13148, 1);
//					c.sendMessage("@red@You have reset your skill of choice.");
//					c.getPA().closeAllWindows();
//					return;
//				}
//
//				if (!c.getItems().playerHasItem(2528) && (!c.getItems().playerHasItem(Items.DARK_RELIC) && (!c.getItems().playerHasItem(13148)))) {
//					return;
//				}


                if (c.usingLamp) {
                    int lampItemId = c.lampItemId;
                    if (lampItemId <= 0 || !c.getItems().playerHasItem(lampItemId)) {
                        if (c.getItems().playerHasItem(2528)) {
                            lampItemId = 2528;
                        } else if (c.getItems().playerHasItem(4447)) {
                            lampItemId = 4447;
                        } else if (c.getItems().playerHasItem(Items.DARK_RELIC)) {
                            lampItemId = Items.DARK_RELIC;
                        }
                    }

                    if ((lampItemId == 2528 || lampItemId == 4447 || lampItemId == Items.DARK_RELIC) && c.normalLamp && !c.antiqueLamp) {
                        if (lampItemId == 4447 && (c.antiqueItemResetSkillId < 0
                                || c.antiqueItemResetSkillId >= c.playerXP.length
                                || c.getLevelForXP(c.playerXP[c.antiqueItemResetSkillId]) < 20)) {
                            c.sendMessage("You need at least level 20 in that skill to use this lamp.");
                            return;
                        }
                        c.usingLamp = false;
                        c.inLamp = false;
                        c.lampItemId = -1;

                        if (lampItemId == 4447) {
                            c.getPA().addSkillXPMultiplied(1_000, c.antiqueItemResetSkillId, true);
                        } else {
                            int expmultiplier = 30;
                            if (c.getRights().isOrInherits(Right.SUPER_DONATOR)) {
                                expmultiplier = 250;
                            } else if (c.getRights().isOrInherits(Right.DONATOR)) {
                                expmultiplier = 60;
                            }

                            int currentLevel = c.playerLevel[c.antiqueItemResetSkillId];
                            c.getPA().addSkillXPMultiplied(currentLevel * expmultiplier, c.antiqueItemResetSkillId, true);
                        }

                        c.getItems().deleteItem(lampItemId, 1);
                        c.sendMessage("The lamp mysteriously vanishes...");

                        c.getPA().closeAllWindows();
                    }



                }
                break;

            case 185149:
                c.getPA().showInterface(39500);
                break;
            case 15147:// Bronze / Plank / Enchant Sapphire, 1
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "plank", "ONE");
                } else if (c.enchantBoltInterface) {
                    if (c.enchantBoltSpellId == -1) {
                        EnchantBolt.openBoltTypeInterface(c, 1155);
                    } else {
                        EnchantBolt.enchantBolts(c, c.enchantBoltSpellId, 2405);
                    }
                } else {
                    Smelting.startSmelting(c, "bronze", "ONE", "FURNACE");
                }
                break;
            case 15146:// Bronze / Plank / Enchant Emerald, 5
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "plank", "FIVE");
                } else if (c.enchantBoltInterface) {
                    if (c.enchantBoltSpellId == -1) {
                        EnchantBolt.openBoltTypeInterface(c, 1165);
                    } else {
                        EnchantBolt.enchantBolts(c, c.enchantBoltSpellId, 2406);
                    }
                } else {
                    Smelting.startSmelting(c, "bronze", "FIVE", "FURNACE");
                }
                break;
            case 10247:// Bronze / Plank / Enchant Ruby, 10
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "plank", "TEN");
                } else if (c.enchantBoltInterface) {
                    if (c.enchantBoltSpellId == -1) {
                        EnchantBolt.openBoltTypeInterface(c, 1176);
                    }
                } else {
                    Smelting.startSmelting(c, "bronze", "TEN", "FURNACE");
                }
                break;
            case 9110:// Bronze / Plank / Enchant Diamond, 28
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "plank", "ALL");
                } else if (c.enchantBoltInterface) {
                    if (c.enchantBoltSpellId == -1) {
                        EnchantBolt.openBoltTypeInterface(c, 1180);
                    }
                } else {
                    Smelting.startSmelting(c, "bronze", "ALL", "FURNACE");
                }
                break;
            case 15151:// Iron / Oak / Enchant Dragonstone, 1
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "oak", "ONE");
                } else if (c.enchantBoltInterface) {
                    if (c.enchantBoltSpellId == -1) {
                        EnchantBolt.openBoltTypeInterface(c, 1187);
                    }
                } else {
                    Smelting.startSmelting(c, "iron", "ONE", "FURNACE");
                }
                break;
            case 15150:// Iron / Oak / Enchant Onyx, 5
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "oak", "FIVE");
                } else if (c.enchantBoltInterface) {
                    if (c.enchantBoltSpellId == -1) {
                        EnchantBolt.openBoltTypeInterface(c, 6003);
                    }
                } else {
                    Smelting.startSmelting(c, "iron", "FIVE", "FURNACE");
                }
                break;
            case 15149:// Iron / Oak, 10
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "oak", "TEN");
                } else {
                    Smelting.startSmelting(c, "iron", "TEN", "FURNACE");
                }
                break;
            case 15148:// Iron / Oak, 28
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "oak", "ALL");
                } else {
                    Smelting.startSmelting(c, "iron", "ALL", "FURNACE");
                }
                break;
            case 15155:// silver / Teak, 1
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "teak", "ONE");
                } else {
                    Smelting.startSmelting(c, "silver", "ONE", "FURNACE");
                }
                break;
            case 15154:// silver / Teak, 5
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "teak", "FIVE");
                } else {
                    Smelting.startSmelting(c, "silver", "FIVE", "FURNACE");
                }
                break;
            case 15153:// silver / Teak, 10
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "teak", "TEN");
                } else {
                    Smelting.startSmelting(c, "silver", "TEN", "FURNACE");
                }
                break;
            case 15152:// silver / Teak, 28
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "teak", "ALL");
                } else {
                    Smelting.startSmelting(c, "silver", "ALL", "FURNACE");
                }
                break;
            case 15159:// steel / Mahogany, 1
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "mahogany", "ONE");
                } else {
                    Smelting.startSmelting(c, "steel", "ONE", "FURNACE");
                }
                break;
            case 15158:// steel / Mahogany, 5
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "mahogany", "FIVE");
                } else {
                    Smelting.startSmelting(c, "steel", "FIVE", "FURNACE");
                }
                break;
            case 15157:// steel / Mahogany, 10
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "mahogany", "TEN");
                } else {
                    Smelting.startSmelting(c, "steel", "TEN", "FURNACE");
                }
                break;
            case 15156:// steel / Mahogany, 28
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "mahogany", "ALL");
                } else {
                    Smelting.startSmelting(c, "steel", "ALL", "FURNACE");
                }
                break;
            case 15163:// gold / Camphor, 1
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "camphor", "ONE");
                } else {
                    Smelting.startSmelting(c, "gold", "ONE", "FURNACE");
                }
                break;
            case 15162:// gold / Camphor, 5
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "camphor", "FIVE");
                } else {
                    Smelting.startSmelting(c, "gold", "FIVE", "FURNACE");
                }
                break;
            case 15161:// gold / Camphor, 10
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "camphor", "TEN");
                } else {
                    Smelting.startSmelting(c, "gold", "TEN", "FURNACE");
                }
                break;
            case 15160:// gold / Camphor, 28
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "camphor", "ALL");
                } else {
                    Smelting.startSmelting(c, "gold", "ALL", "FURNACE");
                }
                break;
            case 29017:// mithril / Ironwood, 1
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "ironwood", "ONE");
                } else {
                    Smelting.startSmelting(c, "mithril", "ONE", "FURNACE");
                }
                break;
            case 29016:// mithril / Ironwood, 5
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "ironwood", "FIVE");
                } else {
                    Smelting.startSmelting(c, "mithril", "FIVE", "FURNACE");
                }
                break;
            case 24253:// mithril / Ironwood, 10
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "ironwood", "TEN");
                } else {
                    Smelting.startSmelting(c, "mithril", "TEN", "FURNACE");
                }
                break;
            case 16062:// mithril / Ironwood, 28
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "ironwood", "ALL");
                } else {
                    Smelting.startSmelting(c, "mithril", "ALL", "FURNACE");
                }
                break;
            case 29022:// addy / Rosewood, 1
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "rosewood", "ONE");
                } else {
                    Smelting.startSmelting(c, "adamant", "ONE", "FURNACE");
                }
                break;
            case 29021:// addy / Rosewood, 5
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "rosewood", "FIVE");
                } else {
                    Smelting.startSmelting(c, "adamant", "FIVE", "FURNACE");
                }
                break;
            case 29019:// addy / Rosewood, 10
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "rosewood", "TEN");
                } else {
                    Smelting.startSmelting(c, "adamant", "TEN", "FURNACE");
                }
                break;
            case 29018:// addy / Rosewood, 28
                if (c.sawmillInterface) {
                    Sawmill.startSawing(c, "rosewood", "ALL");
                } else {
                    Smelting.startSmelting(c, "adamant", "ALL", "FURNACE");
                }
                break;
            case 29026:// rune, 1 (unused for sawmill — only 7 plank types)
                if (!c.sawmillInterface && !c.enchantBoltInterface) {
                    Smelting.startSmelting(c, "rune", "ONE", "FURNACE");
                }
                break;
            case 29025:// rune, 5
                if (!c.sawmillInterface && !c.enchantBoltInterface) {
                    Smelting.startSmelting(c, "rune", "FIVE", "FURNACE");
                }
                break;
            case 29024:// rune, 10
                if (!c.sawmillInterface && !c.enchantBoltInterface) {
                    Smelting.startSmelting(c, "rune", "TEN", "FURNACE");
                }
                break;
            case 29023:// rune, 28
                if (!c.sawmillInterface && !c.enchantBoltInterface) {
                    Smelting.startSmelting(c, "rune", "ALL", "FURNACE");
                }
                break;


            case 53152:
                Cooking.getAmount(c, 1);
                break;
            case 53151:
                Cooking.getAmount(c, 5);
                break;
            case 53150:
                Cooking.getAmount(c, 10);
                break;
            case 53149:
                Cooking.getAmount(c, 28);
                break;

//TODO: do this client side

            case 94051:
            case 93202:
            case 89061:
            case 24010:
            case 93225:
            case 93233:
            case 93209:
            case 93240:
                if (c.autoRet == 0) {
                    c.autoRet = 1;
                } else {
                    c.autoRet = 0;
                }
                c.getPA().sendFrame36(172, c.autoRet);
                break;
            case 108005:
                /*
                 * if (Server.getMultiplayerSessionListener().inAnySession(c)) { return; }
                 * c.getPA().showInterface(15106); // c.getItems().writeBonus();
                 */
//			c.getPA().showInterface(15106);
                equip.getStats(c);
                equip.getGear(c);
                PrestigePerks.updateEquipmentPerks(c);
                c.getPA().showInterface(65000);
                break;
            case 108006: // items kept on death
                ItemsKeptOnDeathInterface.open(c);
                break;

            case 26010:
                c.getPA().resetAutocast();
                break;
//            case 166012:
//                //TODO Change for Item Drop Manager instead.
//                c.setSidebarInterface(11, 42_658); // wrench tab
////			c.getPA().startTeleport(Configuration.RESPAWN_X, Configuration.RESPAWN_Y, Configuration.RESPAWN_Z, "modern", false);
//                break;
            case 7212://cancel in autocast
            case 47069://cancel in autocast for slayer staff

                //c.setSidebarInterface(0,29767);
                c.getPA().resetAutocast();
                // c.sendFrame246(329, 200, c.playerEquipment[c.playerWeapon]);
                //	c.getItems().sendWeapon(c.playerEquipment[Player.playerWeapon]);
                c.getPA().sendChangeSprite(18583, (byte) 0);
                c.getPA().sendFrame126("None",18584);
//				if (c.playerEquipment[c.playerWeapon] == 24424) {
//					c.getPA().sendFrame171(0, 7800);
//					c.getItems().specialAmount(c.playerEquipment[c.playerWeapon] , c.specAmount, 7812);
//				}
                break;
            case 1093://these butons are what you click to select id lol
            case 1094:
            case 1097:
            case 94047:
                if (c.autocastId > 0) {
                    c.getPA().resetAutocast();
                } else {
                    if (c.playerMagicBook == 1) {
                        if (c.playerEquipment[c.playerWeapon] == 4675 || c.playerEquipment[c.playerWeapon] == 6914
                                || c.playerEquipment[c.playerWeapon] == 21006
                                || c.playerEquipment[c.playerWeapon] == 12904|| c.playerEquipment[c.playerWeapon] == 22296) {
                            c.setSidebarInterface(0, 1689);
                        } else {
                            c.sendMessage("You can't autocast ancients without a proper staff.");
                        }
                    } else if (c.playerMagicBook == 0) {
                        if (c.playerEquipment[c.playerWeapon] == 4170 || c.playerEquipment[c.playerWeapon] == 21255) {
                            c.setSidebarInterface(0, 12050);//12050
                        } else {
                            c.setSidebarInterface(0, 1829);
                        }
                    }
                }
                c.defensiveauto= actionButtonId == 94047;
                break;
            /* VENG */
            case 118098:
                c.getPA().castVengeance();
                break;

            // Dueling
            case 26065:
            case 26040:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.FORFEIT);
                break;

            case 26066: // no movement
            case 26048:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                if (!duelSession.getRules().contains(DuelSessionRules.Rule.FORFEIT)) {
                    duelSession.toggleRule(c, DuelSessionRules.Rule.FORFEIT);
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_MOVEMENT);
                break;

            case 26069: // no range
            case 26042:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_RANGE);
                break;

            case 26070: // no melee
            case 26043:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_MELEE);
                break;

            case 26071: // no mage
            case 26041:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_MAGE);
                break;

            case 26072: // no drinks
            case 26045:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_DRINKS);
                break;

            case 26073: // no food
            case 26046:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_FOOD);
                break;

            case 26074: // no prayer
            case 26047:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_PRAYER);
                break;

            case 26076: // obsticals
            case 26075:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.OBSTACLES);
                break;

            case 2158: // fun weapons
            case 2157:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                if (duelSession.getRules().contains(DuelSessionRules.Rule.WHIP_AND_DDS)) {
                    duelSession.toggleRule(c, DuelSessionRules.Rule.WHIP_AND_DDS);
                    return;
                }
                if (DuelSessionRules.Rule.WHIP_AND_DDS.getReq().isPresent() && !DuelSessionRules.Rule.WHIP_AND_DDS.getReq().get().meets(c)
                        && !duelSession.getRules().contains(DuelSessionRules.Rule.NO_SPECIAL_ATTACK)) {
                    c.getPA().sendString("You must have a whip and dragon dagger to select this.", 6684);
                    return;
                }
                if (!DuelSessionRules.Rule.WHIP_AND_DDS.getReq().get().meets(duelSession.getOther(c))) {
                    c.getPA().sendString("Your opponent does not have a whip and dragon dagger.", 6684);
                    return;
                }
                if (duelSession.getStage().getStage() != MultiplayerSessionStage.OFFER_ITEMS) {
                    c.sendMessage("You cannot change rules whilst on the second interface.");
                    return;
                }
                duelSession.getRules().reset();
                for (DuelSessionRules.Rule rule : DuelSessionRules.Rule.values()) {
                    index = rule.ordinal();
                    if (index == 3 || index == 8 || index == 10 || index == 14) {
                        continue;
                    }
                    duelSession.toggleRule(c, rule);
                }
                break;

            case 30136: // sp attack
            case 30137:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_SPECIAL_ATTACK);
                break;

            case 53245: // no helm
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_HELM);
                break;

            case 53246: // no cape
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_CAPE);
                break;

            case 53247: // no ammy
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_AMULET);
                break;

            case 53249: // no weapon
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_WEAPON);
                break;

            case 53250: // no body
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_BODY);
                break;

            case 53251: // no shield
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_SHIELD);
                break;

            case 53252: // no legs
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_LEGS);
                break;

            case 53255: // no gloves
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_GLOVES);
                break;

            case 53254: // no boots
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_BOOTS);
                break;

            case 53253: // no rings
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_RINGS);
                break;

            case 53248: // no arrows
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (Objects.isNull(duelSession)) {
                    return;
                }
                duelSession.toggleRule(c, DuelSessionRules.Rule.NO_ARROWS);
                break;

            case 26018:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c,
                        MultiplayerSessionType.DUEL);
                if (System.currentTimeMillis() - c.getDuel().getLastAccept() < 1000) {
                    return;
                }
                c.getTrade().setLastAccept(System.currentTimeMillis());
                if (Objects.nonNull(duelSession) && duelSession instanceof DuelSession) {
                    duelSession.accept(c, MultiplayerSessionStage.OFFER_ITEMS);
                }
                break;

            case 25120:
                duelSession = (DuelSession) Server.getMultiplayerSessionListener().getMultiplayerSession(c, MultiplayerSessionType.DUEL);
                if (System.currentTimeMillis() - c.getDuel().getLastAccept() < 1000) {
                    return;
                }
                c.getTrade().setLastAccept(System.currentTimeMillis());
                if (Objects.nonNull(duelSession) && duelSession instanceof DuelSession) {
                    duelSession.accept(c, MultiplayerSessionStage.CONFIRM_DECISION);
                }
                break;

            case 4169: // Charge (god spell charge)
                // 60s recast cooldown (100 ticks)
                if (c.chargeCooldownTicks > 0) {
                    c.sendMessage("You still feel the charge in your body!");
                    return;
                }

                c.usingMagic = true;

                // Your spell index 48 appears to be Charge in your CombatSpellData
                if (!MagicRequirements.checkMagicReqs(c, 48, true)) {
                    c.usingMagic = false;
                    return;
                }

                // Apply/refresh the effect
                c.chargeCooldownTicks = 100; // 60 seconds
                c.chargeTicks = 600;         // 6 minutes

                c.sendMessage("You feel charged with a magical power!");
                c.gfx100(CombatSpellData.MAGIC_SPELLS[48][3]);
                c.startAnimation(CombatSpellData.MAGIC_SPELLS[48][2]);

                // Keep whatever your client expects for the charge icon.
                // (You previously pulsed it for 500ms; OSRS-style should keep it on while active.)
                c.getPA().sendConfig(272, 250);

                c.usingMagic = false;
                break;

            case 154:
                System.out.println("Setting cape: " + c.playerEquipment[Player.playerCape]);
                if (c.playerEquipment[Player.playerCape] == -1) {
                    c.sendMessage("You must be wearing a skillcape in order to do this emote.");
                    return;
                }
                PlayerEmotes.performSkillcapeAnimation(c, new GameItem(c.playerEquipment[Player.playerCape]));
                break;
            case 166011:
            case 152://run button
                if (Boundary.isIn(c, Boundary.ICE_PATH) || c.getRunEnergy() < 1) {
                    c.updateRunningToggled(false);
                    return;
                }
                c.updateRunningToggled(!c.isRunningToggled());
                break;


            case 9154:
                if (c.isBusy()) {
                    c.getPA().removeAllWindows();
                } else {
                    c.attemptLogout();
                }
                break;

            case 226146:
                c.swaping = !c.swaping;
                c.getPA().sendChangeSprite(58002, c.swaping ? (byte) 1 : (byte) 0);
                break;

            case 226154:
                c.takeAsNote = !c.takeAsNote;
                c.getPA().sendChangeSprite(58010, c.takeAsNote ? (byte) 1 : (byte) 0);
                break;

            case 4171:
            case 117048:
            case 84237:
            case 75010:
            case 72133:
            case 57178:
                if (c.debugMessage) {
                    c.sendMessage("DEBUG: home button pressed (action=" + actionButtonId + ", real=" + realButtonId + ")");
                }
                c.getPA().hometele();


                break;


            case 50056:
                if (c.homeTeleport >= 1 && c.homeTeleport <= 10) {
                    return;
                }
                if (c.getMode().equals(Mode.forType(ModeType.WILDYMAN)) || c.getMode().equals(Mode.forType(ModeType.HARDCORE_WILDYMAN))) {
                    c.getPA().spellTeleport(3135, 3628, 0, true);
                } else {
                    c.getPA().spellTeleport(Configuration.START_LOCATION_X, Configuration.START_LOCATION_Y, 0, true);
                }
                break;


            case 166056:
                c.getPA().showInterface(53000);
                break;

            case 166028:
                c.getPA().showInterface(39000);
                break;
            /**
             * Prayers *
             */
            case 21233: // thick skin
                CombatPrayer.activatePrayer(c, 0);
                c.getPA().sendSound(2690, SoundType.SOUND);
                break;
            case 21234: // burst of str
                CombatPrayer.activatePrayer(c, 1);
                c.getPA().sendSound(2688, SoundType.SOUND);
                break;
            case 21235: // charity of thought
                CombatPrayer.activatePrayer(c, 2);
                c.getPA().sendSound(2664, SoundType.SOUND);
                break;
            case 77100: // range
                CombatPrayer.activatePrayer(c, 3);
                c.getPA().sendSound(2685, SoundType.SOUND);
                break;
            case 77102: // mage
                CombatPrayer.activatePrayer(c, 4);
                c.getPA().sendSound(2670, SoundType.SOUND);
                break;
            case 21236: // rockskin
                CombatPrayer.activatePrayer(c, 5);
                c.getPA().sendSound(2684, SoundType.SOUND);
                break;
            case 21237: // super human
                CombatPrayer.activatePrayer(c, 6);
                c.getPA().sendSound(2689, SoundType.SOUND);
                break;
            case 21238: // improved reflexes
                CombatPrayer.activatePrayer(c, 7);
                c.getPA().sendSound(2662, SoundType.SOUND);
                break;
            case 21239: // hawk eye
                CombatPrayer.activatePrayer(c, 8);
                c.getPA().sendSound(2666, SoundType.SOUND);
                break;
            case 21240:
                CombatPrayer.activatePrayer(c, 9);
                c.getPA().sendSound(2668, SoundType.SOUND);
                break;
            case 21241: // protect Item
                CombatPrayer.activatePrayer(c, 10);
                c.getPA().sendSound(1982, SoundType.SOUND);
                break;
            case 77104: // 26 range
                CombatPrayer.activatePrayer(c, 11);
                c.getPA().sendSound(2666, SoundType.SOUND);
                break;
            case 77106: // 27 mage
                CombatPrayer.activatePrayer(c, 12);
                c.getPA().sendSound(2668, SoundType.SOUND);
                break;
            case 21242: // steel skin
                CombatPrayer.activatePrayer(c, 13);
                c.getPA().sendSound(2687, SoundType.SOUND);
                break;
            case 21243: // ultimate str
                CombatPrayer.activatePrayer(c, 14);
                c.getPA().sendSound(2691, SoundType.SOUND);
                break;
            case 21244: // incredible reflex
                CombatPrayer.activatePrayer(c, 15);
                c.getPA().sendSound(2667, SoundType.SOUND);
                break;
            case 21245: // protect from magic
                CombatPrayer.activatePrayer(c, 16);
                c.getPA().sendSound(2675, SoundType.SOUND);
                break;
            case 21246: // protect from range
                CombatPrayer.activatePrayer(c, 17);
                c.getPA().sendSound(2677, SoundType.SOUND);
                break;
            case 21247: // protect from melee
                CombatPrayer.activatePrayer(c, 18);
                c.getPA().sendSound(2676, SoundType.SOUND);
                break;
            case 77109: // 44 range
                CombatPrayer.activatePrayer(c, 19);
                c.getPA().sendSound(2665, SoundType.SOUND);
                break;
            case 77111: // 45 mystic
                CombatPrayer.activatePrayer(c, 20);
                c.getPA().sendSound(2669, SoundType.SOUND);
                break;
            case 2171: // retrui
                CombatPrayer.activatePrayer(c, 21);
                c.getPA().sendSound(2682, SoundType.SOUND);
                break;
            case 2172: // redem
                CombatPrayer.activatePrayer(c, 22);
                c.getPA().sendSound(2680, SoundType.SOUND);
                break;
            case 2173: // smite
                CombatPrayer.activatePrayer(c, 23);
                c.getPA().sendSound(2686, SoundType.SOUND);
                break;
            case 153233: // preserve
                CombatPrayer.activatePrayer(c, 24);
                c.getPA().sendSound(2679, SoundType.SOUND);
                break;
            case 77113: // chiv
                CombatPrayer.activatePrayer(c, 25);
                c.getPA().sendSound(3826, SoundType.SOUND);
                break;
            case 77115: // piety
                CombatPrayer.activatePrayer(c, 26);
                c.getPA().sendSound(3825, SoundType.SOUND);
                break;
            case 153236: // rigour
                CombatPrayer.activatePrayer(c, 27);
                c.getPA().sendSound(2665, SoundType.SOUND);
                break;

            case 153239: // augury
                CombatPrayer.activatePrayer(c, 28);
                c.getPA().sendSound(2669, SoundType.SOUND);
                break;
            case 132175: // curses - protect item
                CombatPrayer.activatePrayer(c, 29);
                break;

            case 132177: // curses - sap warrior
                CombatPrayer.activatePrayer(c, 30);
                break;
            case 132179: // curses - sap range
                CombatPrayer.activatePrayer(c, 31);
                break;
            case 132181: // curses - sap mage
                CombatPrayer.activatePrayer(c, 32);
                break;
            case 132183: // curses - sap spirit
                CombatPrayer.activatePrayer(c, 33);
                break;
            case 132185: // berserker
                CombatPrayer.activatePrayer(c, 34);
                break;
            case 132187: //curses - Deflect Summoning
                CombatPrayer.activatePrayer(c, 35);
                break;
            case 132189: //  curses - Deflect magic
                CombatPrayer.activatePrayer(c, 36);
                break;
            case 132191: // curses - Deflect missiles
                CombatPrayer.activatePrayer(c, 37);
                break;
            case 132193: // curses - Deflect melee
                CombatPrayer.activatePrayer(c, 38);
                break;
            case 132195: // curses - leech attack
                CombatPrayer.activatePrayer(c, 39);
                break;
            case 132197: // curses -leech ranged
                CombatPrayer.activatePrayer(c, 40);
                break;
            case 132199: // curses - leech m
                CombatPrayer.activatePrayer(c, 41);
                break;
            case 132201: // curses - leech d
                CombatPrayer.activatePrayer(c, 42);
                break;
            case 132203: // curses - leech e
                CombatPrayer.activatePrayer(c, 43);
                break;
            case 132205: // curses -  leech energy
                CombatPrayer.activatePrayer(c, 44);
                break;
            case 132207: // curses - leech spec
                CombatPrayer.activatePrayer(c, 45);
                break;
            case 132209: // curses - wrath
                CombatPrayer.activatePrayer(c, 46);
                break;
            case 132211: // curses - SS
                CombatPrayer.activatePrayer(c, 47);
                break;
            case 132213: // curses - turmoil

                CombatPrayer.activatePrayer(c, 48);
                break;

            case 13092://accept trade
                //if (!Server.getMultiplayerSessionListener().inSession(c, MultiplayerSessionType.TRADE)) {
                //	c.sendMessage("You are not trading!");
                //	return;
                //}

                MultiplayerSession multiSession = Server.getMultiplayerSessionListener().getMultiplayerSession(c);

                if (Objects.isNull(multiSession)) {
                    return;
                }

                if (Boundary.isIn(c, Boundary.TOURNAMENT_LOBBIES_AND_AREAS)) {
                    c.sendMessage("You cannot do this right now.");
                    return;
                }
                if (System.currentTimeMillis() - c.getTrade().getLastAccept() < 1000) {
                    return;
                }

                if (multiSession instanceof TradeSession || multiSession instanceof FlowerPokerSession) {
                    c.getTrade().setLastAccept(System.currentTimeMillis());
                    multiSession.accept(c, MultiplayerSessionStage.OFFER_ITEMS);
                }

			/*if (Boundary.isIn(c, Boundary.TOURNAMENT_LOBBIES_AND_AREAS)) {
				c.sendMessage("You cannot do this right now.");
				return;
			}
			if (System.currentTimeMillis() - c.getTrade().getLastAccept() < 1000) {
				return;
			}

			c.getTrade().setLastAccept(System.currentTimeMillis());
			Server.getMultiplayerSessionListener().getMultiplayerSession(c, MultiplayerSessionType.TRADE).accept(c, MultiplayerSessionStage.OFFER_ITEMS);*/
                break;

            case 13218://accept trade 2
                multiSession = Server.getMultiplayerSessionListener().getMultiplayerSession(c);

                if (Objects.isNull(multiSession)) {
                    return;
                }

                if (Boundary.isIn(c, Boundary.TOURNAMENT_LOBBIES_AND_AREAS)) {
                    c.sendMessage("You cannot do this right now.");
                    return;
                }
                if (System.currentTimeMillis() - c.getTrade().getLastAccept() < 1000) {
                    return;
                }

                if (multiSession instanceof TradeSession || multiSession instanceof FlowerPokerSession) {
                    c.getTrade().setLastAccept(System.currentTimeMillis());
                    multiSession.accept(c, MultiplayerSessionStage.CONFIRM_DECISION);
                }

			/*if (!Server.getMultiplayerSessionListener().inSession(c, MultiplayerSessionType.TRADE)) {
				c.sendMessage("You are not trading!");
				return;
			}
			if (Boundary.isIn(c, Boundary.TOURNAMENT_LOBBIES_AND_AREAS)) {
				c.sendMessage("You cannot do this right now.");
				return;
			}
			if (System.currentTimeMillis() - c.getTrade().getLastAccept() < 1000) {
				return;
			}
			c.getTrade().setLastAccept(System.currentTimeMillis());
			Server.getMultiplayerSessionListener().getMultiplayerSession(c, MultiplayerSessionType.TRADE).accept(c,
					MultiplayerSessionStage.CONFIRM_DECISION);*/
                break;

            case 125011: // Click agree
                if (!c.ruleAgreeButton) {
                    c.ruleAgreeButton = true;
                    c.getPA().sendFrame36(701, 1);
                } else {
                    c.ruleAgreeButton = false;
                    c.getPA().sendFrame36(701, 0);
                }
                break;
            case 125003:// Accept
                if (c.ruleAgreeButton) {
                    c.getPA().showInterface(3559);
                } else if (!c.ruleAgreeButton) {
                    c.sendMessage("You need to agree before you can carry on.");
                }
                break;
            case 125006:// Decline
                c.sendMessage("You have chosen to decline, Client will be disconnected from the server.");
                break;
            /* End Rules Interface Buttons */
            /* Player Options */
            case 74176:
            case 166055:
                if (!c.mouseButton) {
                    c.mouseButton = true;
                    c.getPA().sendFrame36(500, 1);
                    c.getPA().sendFrame36(170, 1);
                } else if (c.mouseButton) {
                    c.mouseButton = false;
                    c.getPA().sendFrame36(500, 0);
                    c.getPA().sendFrame36(170, 0);
                }
                break;
            case 74184:
            case 166046:
            case 3189:
                if (!c.splitChat) {
                    c.splitChat = true;
                    c.getPA().sendFrame36(502, 1);
                    c.getPA().sendFrame36(287, 1);
                } else {
                    c.splitChat = false;
                    c.getPA().sendFrame36(502, 0);
                    c.getPA().sendFrame36(287, 0);
                }
                break;
            case 74180:
            case 166045:
                if (!c.chatEffects) {
                    c.chatEffects = true;
                    c.getPA().sendFrame36(501, 1);
                    c.getPA().sendFrame36(171, 0);
                } else {
                    c.chatEffects = false;
                    c.getPA().sendFrame36(501, 0);
                    c.getPA().sendFrame36(171, 1);
                }
                break;
//            case 74188:
//            case 166010:
//                if (!c.acceptAid) {
//                    c.acceptAid = true;
//                    c.getPA().sendFrame36(503, 1);
//                    c.getPA().sendFrame36(427, 1);
//                } else {
//                    c.acceptAid = false;
//                    c.getPA().sendFrame36(503, 0);
//                    c.getPA().sendFrame36(427, 0);
//                }
//                break;
            case 74192:
                c.updateRunningToggled(!c.isRunningToggled());
                break;
            case 74201:// brightness1
                c.getPA().sendFrame36(505, 1);
                c.getPA().sendFrame36(506, 0);
                c.getPA().sendFrame36(507, 0);
                c.getPA().sendFrame36(508, 0);
                c.getPA().sendFrame36(166, 1);
                break;
            case 74203:// brightness2
                c.getPA().sendFrame36(505, 0);
                c.getPA().sendFrame36(506, 1);
                c.getPA().sendFrame36(507, 0);
                c.getPA().sendFrame36(508, 0);
                c.getPA().sendFrame36(166, 2);
                break;

            case 74204:// brightness3
                c.getPA().sendFrame36(505, 0);
                c.getPA().sendFrame36(506, 0);
                c.getPA().sendFrame36(507, 1);
                c.getPA().sendFrame36(508, 0);
                c.getPA().sendFrame36(166, 3);
                break;

            case 74205:// brightness4
                c.getPA().sendFrame36(505, 0);
                c.getPA().sendFrame36(506, 0);
                c.getPA().sendFrame36(507, 0);
                c.getPA().sendFrame36(508, 1);
                c.getPA().sendFrame36(166, 4);
                break;
            case 74206:// area1
                c.getPA().sendFrame36(509, 1);
                c.getPA().sendFrame36(510, 0);
                c.getPA().sendFrame36(511, 0);
                c.getPA().sendFrame36(512, 0);
                break;
            case 74207:// area2
                c.getPA().sendFrame36(509, 0);
                c.getPA().sendFrame36(510, 1);
                c.getPA().sendFrame36(511, 0);
                c.getPA().sendFrame36(512, 0);
                break;
            case 74208:// area3
                c.getPA().sendFrame36(509, 0);
                c.getPA().sendFrame36(510, 0);
                c.getPA().sendFrame36(511, 1);
                c.getPA().sendFrame36(512, 0);
                break;
            case 74209:// area4
                c.getPA().sendFrame36(509, 0);
                c.getPA().sendFrame36(510, 0);
                c.getPA().sendFrame36(511, 0);
                c.getPA().sendFrame36(512, 1);
                break;
            case 43092:
                c.startAnimation(0x558);
                break;
            /*
             * case 72254: //c.startAnimation(3866); break; /* END OF EMOTES
             */

            case 24017:
                c.getPA().resetAutocast();
                // c.sendFrame246(329, 200, c.playerEquipment[c.playerWeapon]);
                c.getItems().sendWeapon(c.playerEquipment[Player.playerWeapon]
                );
                // c.setSidebarInterface(0, 328);
                // c.setSidebarInterface(6, c.playerMagicBook == 0 ? 938 :
                // c.playerMagicBook == 1 ? 838 : 938);
                break;
        }
        if (c.isAutoButton(actionButtonId)) {
            if (Arrays.stream(CombatSpellData.DISABLE_AUTOCAST_STAFFS).anyMatch(staff -> c.getItems().isWearingItem(staff, Player.playerWeapon))) {
                c.sendMessage("You can't autocast with this staff.");
                return;
            }
            Spell spell = Spell.forActionButtonId(actionButtonId);
            if (spell == null || !spell.isAutocastable()) {
                c.sendMessage("You can't autocast this spell.");
            } else {
                if (c.getCombatConfigs().getWeaponData() == WeaponData.STAFF || c.getCombatConfigs().getWeaponData() == WeaponData.SOTD) {
                    if (c.getSpellBook() != spell.getSpellBook()) {
                        c.sendMessage("You have to be using " + spell.getSpellBook() + " magics to autocast that spell.");
                    } else {
                        for (int spellIndex = 0; spellIndex < CombatSpellData.MAGIC_SPELLS.length; spellIndex++) {
                            if (CombatSpellData.MAGIC_SPELLS[spellIndex][0] == spell.getId()) {
                                if (c.autocasting && c.autocastId == spellIndex && c.autocastingDefensive == c.defensiveauto) {
                                    c.getPA().resetAutocast();
                                    c.debug("Reset autocast");
                                    return;
                                } else if (MagicRequirements.checkMagicReqs(c, spellIndex, false) && AutocastSpell.verifyStaff(c, spell)) {
                                    c.autocasting = true;
                                    c.autocastingDefensive = c.defensiveauto;
                                    c.autocastId = spellIndex;
                                    c.assignAutocast(actionButtonId);
                                    //	updateConfig(c, spell);

                                    if (c.debugMessage) {
                                        c.sendMessage("Set autocast to index: "+c.autocastId+" " + spell.getId()+" def: "+c.autocastingDefensive);
                                    }

                                    return ;
                                }

                            }
                        }

                        //c.sendMessage("You can't autocast this spell.");
                        //return;
                    }
                } else {
                    c.sendMessage("You can't autocast without a staff!");
                    //	return;
                }
            }
            //c.assignAutocast(realButtonId);
        }
    }

    private static void dialogueOption(Player c, int buttonId) {
        switch (buttonId) {
            case 9167:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_1);
                    return;
                }
                OptionHandler.handleOptions(c, 1);
                ThreeOptions.handleOption1(c);
                break;
            case 9168:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_2);
                    return;
                }
                OptionHandler.handleOptions(c, 2);
                ThreeOptions.handleOption2(c);
                break;
            case 9169:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_3);
                    return;
                }
                OptionHandler.handleOptions(c, 3);
                ThreeOptions.handleOption3(c);
                break;
            case 9157:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_1);
                    return;
                }
                OptionHandler.handleOptions(c, 1);
                TwoOptions.handleOption1(c);
                break;

            case 9158:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_2);
                    return;
                }
                OptionHandler.handleOptions(c, 2);
                TwoOptions.handleOption2(c);
                break;

            case 9178:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_1);
                    return;
                }
                OptionHandler.handleOptions(c, 1);
                FourOptions.handleOption1(c);
                break;

            case 9179:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_2);
                    return;
                }
                OptionHandler.handleOptions(c, 2);
                FourOptions.handleOption2(c);
                break;

            case 9180:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_3);
                    return;
                }
                OptionHandler.handleOptions(c, 3);
                FourOptions.handleOption3(c);
                break;

            case 9181:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_4);
                    return;
                }
                OptionHandler.handleOptions(c, 4);
                FourOptions.handleOption4(c);
                break;

            case 9190:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_1);
                    return;
                }
                OptionHandler.handleOptions(c, 1);
                FiveOptions.handleOption1(c);
                break;

            case 9191:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_2);
                    return;
                }
                OptionHandler.handleOptions(c, 2);
                FiveOptions.handleOption2(c);
                break;

            case 9192:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_3);
                    return;
                }
                OptionHandler.handleOptions(c, 3);
                FiveOptions.handleOption3(c);
                break;

            case 9193:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_4);
                    return;
                }
                OptionHandler.handleOptions(c, 4);
                FiveOptions.handleOption4(c);
                break;

            case 9194:
                if (c.getDialogueBuilder() != null) {
                    c.getDialogueBuilder().getCurrent().handleAction(c, DialogueAction.OPTION_5);
                    return;
                }
                OptionHandler.handleOptions(c, 5);
                FiveOptions.handleOption5(c);
                break;
        }
    }


    private static void makeOptions(Player player, int actionButtonId) {
        if (player.getDialogueBuilder() != null) {
            Optional<DialogueActionButton> dialogueActionOptional = DialogueConstants.BUTTONS.stream().filter(button
                    -> Arrays.stream(button.getButtonIds()).anyMatch(buttonId -> actionButtonId == buttonId)).findFirst();
            dialogueActionOptional.ifPresent(action -> player.getDialogueBuilder().dispatchAction(action.getAction()));
        }
    }
}
