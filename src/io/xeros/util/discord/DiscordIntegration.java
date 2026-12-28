package io.xeros.util.discord;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import io.xeros.Configuration;
import io.xeros.model.Items;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.save.PlayerSave;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.*;
import net.dv8tion.jda.api.exceptions.ErrorHandler;
import net.dv8tion.jda.api.requests.ErrorResponse;

import java.awt.*;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static io.xeros.util.discord.Discord.*;

public class DiscordIntegration {

    public static Map<String, Long> connectedAccounts = new HashMap<>();
    public static ArrayList<Long> disableMessage = new ArrayList<>();

    public static Map<String, Long> idForCode = new HashMap<>();

    public static String generateCode(int length) {
        String lowerCaseLetters = "abcdefghijklmnopqrstuvwxyz";
        String specialCharacters = "!@#$";
        String numbers = "1234567890";
        String combinedChars = lowerCaseLetters + lowerCaseLetters + specialCharacters + numbers;
        Random random = new Random();
        char[] password = new char[length];

        password[0] = lowerCaseLetters.charAt(random.nextInt(lowerCaseLetters.length()));
        password[1] = lowerCaseLetters.charAt(random.nextInt(lowerCaseLetters.length()));
        password[2] = specialCharacters.charAt(random.nextInt(specialCharacters.length()));
        password[3] = numbers.charAt(random.nextInt(numbers.length()));

        for (int i = 4; i < length; i++) {
            password[i] = combinedChars.charAt(random.nextInt(combinedChars.length()));
        }

        return new String(password);
    }


    public static void sendPrivateMessage(User user, TextChannel c, String content) {
        if (Configuration.DISABLE_DISCORD_MESSAGING) {
            return;
        }

        ErrorHandler handler = new ErrorHandler().handle(ErrorResponse.CANNOT_SEND_TO_USER, (error) -> {
            c.sendMessage(user.getAsMention() + " You must enable your private messages first!").queue();
        });

        user.openPrivateChannel().queue((channel) -> {
            channel.sendMessage(content).queue(null, handler);
        });
    }

    public static void sendPMS(String content) {
        if (Configuration.DISABLE_DISCORD_MESSAGING) {
            return;
        }

        Guild guild = Discord.getGuild();
        if (guild == null) {
            return;
        }
        for (Map.Entry<String, Long> entry : DiscordIntegration.connectedAccounts.entrySet()) {
            Player player = getConnectedPlayer(entry.getKey());
            if (player == null)
                continue;
            Member member = guild.getMemberById(entry.getValue());
            if (member == null) {
                continue;
            }
            if (disableMessage.contains(entry.getValue()))
                continue;

            User user = member.getUser();

            ErrorHandler handler = new ErrorHandler().handle(ErrorResponse.CANNOT_SEND_TO_USER, (error) -> {
//                     c.sendMessage(user.getAsMention() + " You must enable your private messages first!").queue();
            });

            user.openPrivateChannel().queue((channel) ->
                    channel.sendMessage("A new update has just released on RSPS!").queue(null, handler));
        }
    }

    public static void enterTag(Player player) {
        if (Discord.getJDA() == null) {
            player.sendErrorMessage("Discord integration is unavailable right now.");
            return;
        }
        player.getPA().sendEnterString("Enter Your Discord Tag", (p, tag) -> DiscordIntegration.getTag(p, new StringBuilder(tag)));
    }

    public static void getTag(Player player, StringBuilder tag) {
        if (!tag.toString().contains("#")) tag.append("#0000");
        try {
            User user = Discord.jda.getUserByTag(tag.toString());
            if (user == null) {
                player.sendErrorMessage("Discord user not found. Enter the full Discord tag.");
                return;
            }
            if (connectedAccounts.containsValue(user.getIdLong())) {
                player.sendErrorMessage("That Discord account is already linked to another player!");
                return;
            }
            final String code = generateCode(5);
            EmbedBuilder eb = new EmbedBuilder();
            eb.setTitle("**Code To Enter: " + code + "**", null);
            eb.setAuthor("RSPS Discord Link Token");
            eb.setColor(Color.MAGENTA);
            eb.setThumbnail(DISCORD_THUMBNAIL);
            user
                    .openPrivateChannel()
                    .queue((channel) ->
                            channel.sendMessage(eb.build()).queue());
            idForCode.put(code, user.getIdLong());
            player.getPA().sendEnterString("Enter The Generated Code", DiscordIntegration::integrateAccount);
        } catch (IllegalArgumentException e) {
            player.sendErrorMessage("You did not enter your discord tag correctly, You may be missing #!");
        }
    }

    public static void integrateAccount(Player player, String code) {

        if (connectedAccounts == null) {
            loadConnectedAccounts();
        }

        if (player.getDiscordUser() > 0) {
            player.sendMessage("You already have a connected discord account!");
            return;
        }

        if (!idForCode.containsKey(code)) {
            player.sendMessage("You have entered an invalid code! Try again.");
            return;
        }

        long user = idForCode.get(code);

        idForCode.remove(code);

        User discordUser = Objects.requireNonNull(Discord.jda.getUserById(user));
        String name = discordUser.getAsTag();

        removeConnectedAccountKeys(player);
        if (connectedAccounts.containsValue(discordUser.getIdLong())) {
            player.sendErrorMessage("That Discord account is already linked to another player!");
            return;
        }

        player.sendMessage("You have connected the discord account '" + name + "'.");
        player.setDiscordUser(user);
        player.setDiscordTag(name);
        connectedAccounts.put(player.getLoginName(), user);
        updateDiscordInterface(player);
        saveConnectedAccounts();


        Discord.writeServerSyncMessage(player.getDisplayName() + " : " + name + " : " + player.getIpAddress() + " : " + player.getMacAddress() + " : " + player.getUUID());

        if (!player.getDiscordlinked() && player.getDiscordPoints() <= 10) {
           // player.amDonated += 10;
            player.updateRank();
            player.addInfiniteRunEnergy((int) Configuration.DISCORD_SYNC_INF_RUN_ENERGY_LENGTH);
            player.getItems().addItemUnderAnyCircumstance(Items.BONUS_XP_SCROLL, 2);
            player.sendMessage("@mag@You received 24 hours of infinite run energy and x2 double XP scrolls!");
            player.setDiscordlinked(true);
            player.increaseDiscordPoints(10);
//            final String description =
//                    "They received the following **rewards**: \n" +
//                            "**24 hours of infinite run energy** \n" +
//                            "**x2 double XP scrolls** \n" +
//                            " \n" +
//                            "** Speak To Discord In-Game To Claim Your Discord Sync Rewards TODAY!**";
//
           // Discord.sendEmbeddedDiscordSyncMessage(DISCORD_SYNC_CHANNEL, Color.MAGENTA, StringUtil.capitalizeJustFirst(player.getLoginName()) + " Has just synced their Discord account!", description);
        }

        PlayerSave.saveGame(player);
    }

    public static void loadConnectedAccounts() {
        File file = getAccountsFile();
        connectedAccounts = new HashMap<>();
        disableMessage = new ArrayList<>();

        ensureDiscordSaveDirectory();
        if (!file.exists()) {
            saveConnectedAccounts();
            System.out.println("Created Discord Connected Accounts file.");
            return;
        }

        try (FileReader fileReader = new FileReader(file)) {
            JsonParser fileParser = new JsonParser();
            Gson builder = new GsonBuilder().create();
            JsonObject reader = (JsonObject) fileParser.parse(fileReader);
            if (reader.has("connectedAccounts")) {

                connectedAccounts = builder.fromJson(reader.get("connectedAccounts"),
                        new TypeToken<Map<String, Long>>() {
                        }.getType());
            }

            if (reader.has("disableMessage")) {
                Long[] pricesData = builder.fromJson(reader.get("disableMessage"), Long[].class);
                disableMessage.addAll(Arrays.asList(pricesData));
            }

            System.out.println("Loaded Discord Connected Accounts!");
        } catch (Exception e) {
            System.out.println("Error Loading Discord Connected Accounts!");
        }
    }

    public static void saveConnectedAccounts() {
        File file = getAccountsFile();
        ensureDiscordSaveDirectory();
        try (FileWriter writer = new FileWriter(file)) {
            Gson builder = new GsonBuilder().setPrettyPrinting().create();
            JsonObject object = new JsonObject();

            object.add("connectedAccounts", builder.toJsonTree(connectedAccounts));

            object.add("disableMessage", builder.toJsonTree(disableMessage));


            writer.write(builder.toJson(object));
            System.out.println("Saved Discord Connected Accounts!");
        } catch (Exception e) {
            System.out.println("Error Saving Discord Connected Accounts!");
        }
    }


    public static void updateDiscordPoints(Player player) {
        player.getPA().sendString(37511, "@whi@" + player.getDiscordPoints());
    }

    public static void updateDiscordInterface(Player player) {
        if (player.getDiscordUser() <= 0) {
            player.getPA().sendString(37507, "@red@Inactive");
        } else {
            player.getPA().sendString(37507, "@whi@" + player.getDiscordTag());
        }

        if (disableMessage.contains(player.getDiscordUser())) {
            player.getPA().sendString(37508, "@whi@Active");
        } else {
            player.getPA().sendString(37508, "@red@Inactive");
        }

        player.getPA().sendString(37509, "@red@Inactive");
        player.getPA().sendString(37510, "@red@Inactive");
        if (Discord.jda != null) {
            Guild guild = Discord.getGuild();

            if (guild != null) {
                for (Member booster : guild.getBoosters()) {
                    if (player.getDiscordUser() == booster.getIdLong()) {
                        player.getPA().sendString(37509, "@whi@Boosting!");
                        player.getPA().sendString(37510, "@whi@Receiving 5% drop rate boost" +
                                "\\n@whi@" +
                                "\\n@whi@");
                        break;
                    }
                }
            }
        }

        player.getPA().sendString(37511, "@whi@" + player.getDiscordPoints());
    }

    public static void buttonClick(Player player) {
        if (player.getDiscordTag() != null && player.getDiscordUser() > 0) {
            if (disableMessage.contains(player.getDiscordUser())) {
                disableMessage.remove(player.getDiscordUser());
            } else {
                disableMessage.add(player.getDiscordUser());
            }
        } else {
            player.sendMessage("You need to link your account first.");
        }
        saveConnectedAccounts();
        updateDiscordInterface(player);
    }

    public static void disconnectUser(Player player) {
        if (connectedAccounts == null) {
            loadConnectedAccounts();
        }

        long discordUser = player.getDiscordUser();
        boolean hadLinkedAccount = discordUser > 0;
        hadLinkedAccount |= removeConnectedAccountKeys(player);
        hadLinkedAccount |= removeConnectedAccountEntries(discordUser);
        if (discordUser > 0) {
            disableMessage.remove(discordUser);
        }

        player.setDiscordlinked(false);
        player.setDiscordTag("");
        player.setDiscordUser(0);
        saveConnectedAccounts();
        PlayerSave.saveGame(player);
        if (hadLinkedAccount) {
            player.sendMessage("Your discord account has been removed from your account.");
        } else {
            player.sendErrorMessage("You've already disconnected your Discord account.");
        }
        Discord.writeServerSyncMessage("[DISCORD] " + player.getDisplayName() + " has disconnected there account.");
        updateDiscordInterface(player);
    }

    public static void sendMessage(String message, long channel) {
        if (Configuration.DISABLE_DISCORD_MESSAGING || Discord.jda == null) {
            return;
        }
        TextChannel textChannel = Discord.getTextChannel(channel);
        if (textChannel != null) {
            textChannel.sendMessage(message).queue();
        }
    }

    public static void sendHookMessage(String message, long channel) {
        if (Configuration.DISABLE_DISCORD_MESSAGING || Discord.jda == null) {
            return;
        }
        TextChannel textChannel = Discord.getTextChannel(channel);
        if (textChannel != null) {
            textChannel.sendMessage(message).queue();
        }
    }

    public static long delay;

    public static void givePoints() {
        if (delay > System.currentTimeMillis()) {
            return;
        }
        if (Discord.jda != null) {
            Guild guild = Discord.getGuild();
            if (guild == null) {
                return;
            }

            for (Map.Entry<String, Long> entry : DiscordIntegration.connectedAccounts.entrySet()) {
                Player player = getConnectedPlayer(entry.getKey());
                if (player == null)
                    continue;

                Member member = guild.getMemberById(entry.getValue());

                if (member == null) continue;

                CheckDonor(player, member.getRoles());

                boolean containsStatus = false;
                boolean boosting = false;

                for (Activity a : member.getActivities()) {
                    String status = a.getName().toLowerCase();
                    if (status.equalsIgnoreCase("otto")) {
                        containsStatus = true;
                        break;
                    }
                }

                for (Member booster : guild.getBoosters()) {
                    if (member == booster && player.getDiscordboostlastClaimed() < System.currentTimeMillis()) {
                        player.getItems().addItemUnderAnyCircumstance(13346, 2);
                        player.getItems().addItemUnderAnyCircumstance(995, 100);
                        player.getItems().addItemUnderAnyCircumstance(8167, 1);
                        player.sendMessage("Your discord boost has granted you with 2x UMB, 25m MadPoints & a Nomad Chest!");
                        player.setDiscordboostlastClaimed(System.currentTimeMillis() + TimeUnit.DAYS.toMillis(7));
                    }

                    if (member == booster) {
                        boosting = true;
                    }
                }

                delay = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(15);
                if (containsStatus) {
                    player.increaseDiscordPoints(3000 + (boosting ? 3000 : 0));
                } else {
                    player.increaseDiscordPoints(1000 + (boosting ? 3000 : 0));
                }
            }
        }
    }


    public static void CheckDonor(Player player, List<Role> roles) {
/*        if (player.amDonated >= 20 && player.amDonated < 50) {
            Role rl = (Role) roles.stream().filter(role -> role.getIdLong() == 2L);
        } else if (player.amDonated >= 50 && player.amDonated < 100) {

        } else if (player.amDonated >= 100 && player.amDonated < 250) {

        } else if (player.amDonated >= 250 && player.amDonated < 500) {

        } else if (player.amDonated >= 500 && player.amDonated < 750) {

        } else if (player.amDonated >= 750 && player.amDonated < 1000) {

        } else if (player.amDonated >= 1000 && player.amDonated < 1500) {

        } else if (player.amDonated >= 1500 && player.amDonated < 2000) {

        } else if (player.amDonated >= 2000 && player.amDonated < 3000) {

        } else if (player.amDonated >= 3000) {

        }*/
    }

    private static Player getConnectedPlayer(String key) {
        Player player = PlayerHandler.getPlayerByLoginName(key);
        return player != null ? player : PlayerHandler.getPlayerByDiscordTag(key);
    }

    private static boolean removeConnectedAccountKeys(Player player) {
        boolean removed = connectedAccounts.remove(player.getLoginName()) != null;
        if (player.getDiscordTag() != null && !player.getDiscordTag().isBlank()) {
            removed |= connectedAccounts.remove(player.getDiscordTag()) != null;
        }
        return removed;
    }

    private static boolean removeConnectedAccountEntries(long discordUser) {
        if (discordUser <= 0 || connectedAccounts.isEmpty()) {
            return false;
        }
        return connectedAccounts.entrySet().removeIf(entry -> Objects.equals(entry.getValue(), discordUser));
    }

    private static File getAccountsFile() {
        return new File("./save_files/discord/discordConnectedAccounts.json");
    }

    private static void ensureDiscordSaveDirectory() {
        File directory = new File("./save_files/discord");
        if (!directory.exists()) {
            try {
                java.nio.file.Files.createDirectories(directory.toPath());
            } catch (IOException e) {
                throw new RuntimeException("Unable to create Discord save directory.", e);
            }
        }
    }
}
