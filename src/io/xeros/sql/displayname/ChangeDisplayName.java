package io.xeros.sql.displayname;

import java.sql.SQLException;
import java.util.function.Consumer;



import io.xeros.Server;
import io.xeros.content.Censor;
import io.xeros.content.dialogue.DialogueBuilder;
import io.xeros.content.dialogue.DialogueExpression;
import io.xeros.content.dialogue.DialogueOption;
import io.xeros.model.Items;
import io.xeros.model.Npcs;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.lock.CompleteLock;
import io.xeros.model.entity.player.save.PlayerSave;
import io.xeros.net.login.LoginReturnCode;
import io.xeros.net.login.RS2LoginProtocol;
import io.xeros.sql.displayname.CheckDisplayNameNotTakenSqlQuery;
import io.xeros.sql.displayname.SetDisplayNameSqlQuery;
import io.xeros.sql.etc.HiscoresUpdateQuery;
import io.xeros.util.logging.player.ChangeDisplayNameLog;

import java.sql.SQLException;
import java.util.function.Consumer;

    public class ChangeDisplayName {

        public static void clickChangeName(Player player) {
            start(player);
        }

        private static void start(Player player) {
            if (!player.getItems().playerHasItem(Items.NAME_CHANGE_SCROLL)) {
                player.sendMessage("You need a name change scroll to change your name. You can find one in the vote store.");

                return;
            }
            if (!Server.getConfiguration().getServerState().isSqlEnabled()) {
                new DialogueBuilder(player).setNpcId(Npcs.ACCOUNT_GUIDE)
                        .npc("This is not available at the moment.")
                        .send();
                return;
            }

            DialogueBuilder correct = new DialogueBuilder(player).setNpcId(Npcs.ACCOUNT_GUIDE)
                    .npc("What would you like your new display name to be?", "It's case sensitive!")
                    .exit(ChangeDisplayName::enterNewDisplayName);

            DialogueBuilder incorrect = new DialogueBuilder(player).setNpcId(Npcs.ACCOUNT_GUIDE)
                    .npc("Cancelled!")
                    .exit(plr -> plr.getPA().closeAllWindows());

            new DialogueBuilder(player).setNpcId(Npcs.ACCOUNT_GUIDE)
                    .npc( DialogueExpression.HAPPY,"This will allow you to set your display name.", "@bla@You will continue to login with '@dre@" + player.getLoginName() + "@bla@'.")
                    .npc(DialogueExpression.HAPPY,"@red@WARNING@bla@: when logging in, donating, and voting", "use @dre@"+player.getLoginName()+"@bla@")
                    .npc(DialogueExpression.HAPPY,"Your display name is what everyone will see your name as.")
                    .option("Change display name?",
                            new DialogueOption("Change display name", plr -> correct.send()),
                            new DialogueOption("Cancel", plr -> incorrect.send()))
                    .send();
        }

        private static void enterNewDisplayName(Player plr) {
            plr.getPA().sendEnterString("Change Display Name", (ChangeDisplayName::trySetDisplayName));
        }

        private static void trySetDisplayName(Player player, String name) {
            if (isInvalid(player, name))
                return;

            Consumer<Player> change = playr -> {
                new DialogueBuilder(playr).setNpcId(Npcs.ACCOUNT_GUIDE)
                        .npc(DialogueExpression.SPEAKING_CALMLY,"We're attempting to set your new display name!", "Please wait.")
                        .send();

                if (player.hitDatabaseRateLimit(true)) {
                    player.getPA().closeAllWindows();
                    return;
                }

                Server.getDatabaseManager().exec((context, connection) -> {
                    boolean available;

                    try {
                        available = new CheckDisplayNameNotTakenSqlQuery(name).execute(context, connection);
                    } catch (SQLException throwables) {
                        sendErrorDialogue(playr);
                        throwables.printStackTrace();
                        return null;
                    }

                    if (!available) {
                        playr.addQueuedAction(plr -> new DialogueBuilder(plr).setNpcId(Npcs.ACCOUNT_GUIDE)
                                .npc(DialogueExpression.SAD, "That name is already taken, try again.")
                                .exit(ChangeDisplayName::enterNewDisplayName)
                                .send());
                    } else {
                        playr.addQueuedAction(plr -> setDisplayName(plr, name));
                    }
                    return null;
                });
            };

            new DialogueBuilder(player).option("Set display name to '@blu@" + name + "@bla@'?",
                    new DialogueOption("Yes, set display name to '@blu@" + name + "@bla@'.", change),
                    new DialogueOption("No, that's not right!", ChangeDisplayName::start)
            ).send();
        }
        private static boolean isInvalid(Player player, String name) {
            boolean valid = RS2LoginProtocol.checkUsername(name) == LoginReturnCode.SUCCESS && !PlayerSave.playerExists(name);
            if (!valid || !RS2LoginProtocol.isValidNewName(name) || Censor.isCensoredName(name)) {
                new DialogueBuilder(player).setNpcId(Npcs.ACCOUNT_GUIDE)
                        .npc(DialogueExpression.ANGER_1, "That name is invalid, please try again.")
                        .exit(ChangeDisplayName::enterNewDisplayName)
                        .send();
                return true;
            }

            return false;
        }

        private static void setDisplayName(Player player, String name) {
            if (isInvalid(player, name))
                return;

            if (!player.getItems().playerHasItem(Items.NAME_CHANGE_SCROLL)) {
                new DialogueBuilder(player).setNpcId(Npcs.ACCOUNT_GUIDE)
                        .npc(DialogueExpression.ANGER_1, "You need a name change scroll to change your name.")
                        .send();
                return;
            }

            player.lock(new CompleteLock());
            String oldDisplayName = player.getDisplayName();

            Server.getDatabaseManager().exec(((context, connection) -> {
                try {
                    boolean successful = false;

                    try {
                        successful = new SetDisplayNameSqlQuery(player.getLoginName(), name).execute(context, connection);
                    } catch (SQLException throwables) {
                        throwables.printStackTrace();
                    }

                    if (!successful) {
                        sendErrorDialogue(player);
                    } else {
                        player.addQueuedAction(plr -> {
                            player.setDisplayName(name);
                            plr.setUpdateRequired(true);
                            plr.setAppearanceUpdateRequired(true);
                            Server.getLogging().write(new ChangeDisplayNameLog(player, oldDisplayName, player.getDisplayName()));

                            new DialogueBuilder(plr).setNpcId(Npcs.ACCOUNT_GUIDE)
                                    .npc(DialogueExpression.HAPPY, "Your display name was set to '" + name + "'.", "Thanks for supporting the server!")
                                    .send();
                            plr.getItems().deleteItem(Items.NAME_CHANGE_SCROLL, 1);

                            if (plr.clan != null)
                                plr.clan.updateDisplayName(player);

                                  HiscoresUpdateQuery.reinsertForNewDisplayName(player, oldDisplayName);
                            PlayerHandler.nonNullStream().forEach(it -> it.getFriendsList().updateDisplayName(player, oldDisplayName));
                        });
                    }
                } finally {

                    player.addQueuedAction(Player::unlock);

                }
                return null;
            }));
        }
        private static void sendErrorDialogue(Player player) {
            player.addQueuedAction(plr -> {
                new DialogueBuilder(plr).setNpcId(Npcs.ACCOUNT_GUIDE)
                        .npc(DialogueExpression.SAD, "We couldn't process your name change request.", "Please try again.")
                        .exit(ChangeDisplayName::start)
                        .send();
                plr.unlock();
            });
        }
    }

