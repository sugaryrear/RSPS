package io.xeros.content.ytmanager;

import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.client.util.ArrayMap;
import com.google.api.client.util.DateTime;
import com.google.api.services.youtube.YouTube;
import com.google.api.services.youtube.model.*;
import io.xeros.annotate.PostInit;
import io.xeros.model.cycleevent.CycleEvent;
import io.xeros.model.cycleevent.CycleEventContainer;
import io.xeros.model.cycleevent.CycleEventHandler;
import io.xeros.model.definitions.ItemDef;
import io.xeros.model.entity.player.Player;
import io.xeros.model.entity.player.PlayerHandler;
import io.xeros.model.entity.player.Right;
import io.xeros.sql.MainSql.SQLTable;
import io.xeros.sql.MainSql.SqlManager;
import io.xeros.sql.youtube.YouTubeVideo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class YTManager {

    private static final Logger logger = LoggerFactory.getLogger(YTManager.class);
    private static final int YOUTUBE_INTERFACE_ID = 53621;
    private static final int YOUTUBE_VIDEO_LIST_ID = 53721;
    private static final int YOUTUBE_CLOSE_BUTTON_ID = YOUTUBE_INTERFACE_ID + 3;
    private static final int YOUTUBE_MAX_VIDEOS = 20;
    private static final int YOUTUBE_ROW_STRIDE = 7;
    private static final int YOUTUBE_WATCH_BUTTON_START_ID = YOUTUBE_VIDEO_LIST_ID + 5;
    private static final int YOUTUBE_COLLECT_BUTTON_START_ID = YOUTUBE_VIDEO_LIST_ID + 6;

    public static Map<String, ArrayList<String>> USERNAMES_VOTED = new HashMap<>();
    public static Map<String, ArrayList<String>> AUTHORS_VOTED = new HashMap<>();

    public static HashMap<String, YouTubeVideo> videos = new HashMap<>();
    private static final String API_KEY = System.getenv("RSPS_YOUTUBE_API_KEY");

    private static final java.nio.file.Path DATABASE_CONFIG = java.nio.file.Paths.get(io.xeros.Configuration.DATA_FOLDER, "sql", "youtube.properties");

    private static boolean isConfigured() {
        return API_KEY != null && !API_KEY.isBlank() && java.nio.file.Files.isRegularFile(DATABASE_CONFIG);
    }

    private static synchronized Connection getConnection() throws SQLException {
        java.util.Properties properties = new java.util.Properties();
        try (var reader = java.nio.file.Files.newBufferedReader(DATABASE_CONFIG)) {
            properties.load(reader);
        } catch (java.io.IOException e) {
            throw new SQLException("Unable to read local YouTube database configuration: " + DATABASE_CONFIG, e);
        }

        String url = properties.getProperty("url");
        String username = properties.getProperty("username");
        String password = properties.getProperty("password");
        if (url == null || url.isBlank() || username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new SQLException("Local YouTube database configuration is missing url, username, or password.");
        }
        return DriverManager.getConnection(url, username, password);
    }

    public static void open(Player player) {
        if (!isConfigured()) {
            player.sendErrorMessage("YouTube integration is not configured.");
            return;
        }

        check();

        player.videosNotVotedOn = getVideosNotVotedOn(player);

        if (!player.videosNotVotedOn.isEmpty()) {
            for (YouTubeVideo value : player.videosNotVotedOn.values()) {
                player.sendMessage("[YT]"+player.videosNotVotedOn.size()+"-"+value.getVideoId()+"-"+value.getUploader()+"-"+value.getTitle()+"-"+"Comment (ign: "+player.getDisplayName()+") for rewards!");
            }
        }
        player.getPA().setScrollableMaxHeight(YOUTUBE_VIDEO_LIST_ID, 85 * player.videosNotVotedOn.size());
        player.getPA().showInterface(YOUTUBE_INTERFACE_ID);
    }

    public static void addVideo(YouTubeVideo video) {
         new Thread(() -> {
             String query = "INSERT INTO data_youtube_videos (video_id, uploader, title, description, unix_time) VALUES (?, ?, ?, ?, ?)";
             try (Connection connection = getConnection();
                  PreparedStatement statement = connection.prepareStatement(query)) {
                 statement.setString(1, video.getVideoId());
                 statement.setString(2, video.getUploader());
                 statement.setString(3, video.getTitle());
                 statement.setString(4, "");
                 statement.setLong(5, video.getTime());

                 statement.executeUpdate();
             } catch (SQLException e) {
                 e.printStackTrace();
             }

             videos.put(video.getVideoId(), video);
         }).start();//Like this ? ye
    }

    private static final Pattern VIDEO_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{11}$");
    private static final Pattern VIDEO_URL_PATTERN = Pattern.compile(
            "^(?:https?://)?(?:(?:www|m)\\.)?(?:youtube\\.com/watch\\?(?:[^#]*&)?v=|youtube\\.com/(?:embed|shorts)/|youtu\\.be/)([A-Za-z0-9_-]{11})(?:[?&#].*)?$",
            Pattern.CASE_INSENSITIVE);

    static String normalizeVideoId(String videoInput) {
        String input = videoInput == null ? "" : videoInput.trim();
        if (VIDEO_ID_PATTERN.matcher(input).matches()) {
            return input;
        }

        Matcher matcher = VIDEO_URL_PATTERN.matcher(input);
        return matcher.matches() ? matcher.group(1) : null;
    }

    public static void postVideo(Player player, String videoInput) {
        if (!isConfigured()) {
            player.sendErrorMessage("YouTube integration is not configured.");
            return;
        }

        new Thread(() -> {
            try {
                if (!player.getRights().isOrInherits(Right.ADMINISTRATOR) && !player.getRights().isOrInherits(Right.YOUTUBER)) {
                    player.sendErrorMessage("Only youtubers can add videos.");
                    return;
                }
                String videoId = normalizeVideoId(videoInput);
                if (videoId == null) {
                    player.sendErrorMessage("Enter an 11-character YouTube video ID or a valid YouTube video URL.");
                    return;
                }
                if (videos.containsKey(videoId)) {
                    player.sendErrorMessage("This video has already been added.");
                    return;
                }
                if (videos.size() >= 10) {
                    player.sendErrorMessage("There can only be 10 videos added at a time.");
                    return;
                }
                long time = System.currentTimeMillis();
                YouTube youtube = (new YouTube.Builder(new NetHttpTransport(), new JacksonFactory(), request -> {})).setApplicationName("video-test").build();
                YouTube.Videos.List videoRequest = null;
                videoRequest = youtube.videos().list("snippet,statistics,contentDetails");
                videoRequest.setId(videoId);
                videoRequest.setKey(API_KEY);
                VideoListResponse listResponse = videoRequest.execute();
                List<Video> videoList = listResponse.getItems();
                if (videoList == null || videoList.isEmpty()) {
                    player.sendErrorMessage("YouTube returned no video for that ID or URL. Check that the video is public and the link is correct.");
                    return;
                }
                Video targetVideo = videoList.iterator().next();
                String channelTitle = targetVideo.getSnippet().getChannelTitle();
                String videoTitle = targetVideo.getSnippet().getTitle();
                String description = targetVideo.getSnippet().getDescription();
                int totalVideos = 0;
                for (Map.Entry<String, YouTubeVideo> entry : videos.entrySet()) {
                    YouTubeVideo youTubeVideo = entry.getValue();
                    if (youTubeVideo.getUploader().equalsIgnoreCase(channelTitle))
                        totalVideos++;
                }
                if (totalVideos >= 2) {
                    player.sendErrorMessage("You are only allowed to have 2 videos posted at a time.");
                    player.sendErrorMessage("Videos are automatically deleted after 72 hours.");
                    return;
                }
                DateTime publishedTime = targetVideo.getSnippet().getPublishedAt();
                long timeDiff = System.currentTimeMillis() - publishedTime.getValue();
                if (timeDiff >= 259200000L) {
                    player.sendErrorMessage("This video is too old to be added.");
                    return;
                }
                if (videoTitle.length() > 50)
                    videoTitle = videoTitle.substring(0, 50) + "...";
                if (description.length() > 100)
                    description = description.substring(0, 100) + "...";
                YouTubeVideo video = new YouTubeVideo(videoId, channelTitle, videoTitle, description, publishedTime.getValue());
                addVideo(video);
                PlayerHandler.executeGlobalMessage("<shad=ff0000> A new youtube video has been posted by " + channelTitle + ".");
                PlayerHandler.executeGlobalMessage("<shad=ff0000> Type ::yt and comment your name on the video to get a free reward!");
                open(player);
            } catch (IOException e) {
                logger.warn("Unable to retrieve YouTube video {}", videoInput, e);
                player.sendErrorMessage("Unable to check that YouTube video right now. Please try again later.");
            }
        }).start();
    }

    public static void deleteVideo(Player player, String videoId) {
        if (!isConfigured()) {
            player.sendErrorMessage("YouTube integration is not configured.");
            return;
        }

        if (!player.getRights().isOrInherits(Right.STAFF_MANAGER)) {
            player.sendErrorMessage("Only high staff members can delete videos.");
            return;
        }
        new Thread(() -> {
            String query = "DELETE FROM data_youtube_videos WHERE video_id = ?";
            try (Connection connection = getConnection();
                 PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, videoId);
                statement.executeUpdate();
                videos.remove(videoId);
                player.sendMessage("Deleted video " + videoId);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }).start();
    }
    public static void addAuthorVoted(String videoId, String author) {
        if (!AUTHORS_VOTED.containsKey(videoId)) {
            AUTHORS_VOTED.put(videoId, new ArrayList<>());
        }

        AUTHORS_VOTED.get(videoId).add(author);
    }

    public static void addUsernameVoted(String videoId, String username) {
        if (!USERNAMES_VOTED.containsKey(videoId)) {
            USERNAMES_VOTED.put(videoId, new ArrayList<>());
        }

        USERNAMES_VOTED.get(videoId).add(username.toLowerCase());
    }

    public static void check() {
        ArrayList<String> VIDEOS_TO_REMOVE = new ArrayList<>();

        for (Map.Entry entry : videos.entrySet()) {
            YouTubeVideo video = (YouTubeVideo) entry.getValue();
            long timeDiff = System.currentTimeMillis() - video.getTime();

            if (timeDiff >= 1000 * 60 * 60 * 24 * 3) { //2 days
                VIDEOS_TO_REMOVE.add(video.getVideoId());
            }
        }

        for (String videoToRemove : VIDEOS_TO_REMOVE) {
            videos.remove(videoToRemove);
        }
    }

    public static void watch(Player player, int watchIndex) {
        int videoIndex = 0;

        for (Map.Entry entry : videos.entrySet()) {
            YouTubeVideo video = (YouTubeVideo) entry.getValue();
            if (videoIndex == watchIndex) {
                player.getPA().sendURL("http://www.youtube.com/watch?v=" + video.getVideoId());
                player.sendMessage("Opening the video: " + video.getTitle());
                return;
            }
            videoIndex++;
        }

        player.sendErrorMessage("This video is no longer available...");
    }

    public static void giveCommentReward(Player player, String videoId, String author, boolean doubleReward) {
        new Thread(() -> {
            String query = "INSERT INTO logs_youtube_comments (username, video_id, author) VALUES (?, ?, ?)";
            try (Connection connection = getConnection();
                 PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, player.getDisplayName().toLowerCase());
                statement.setString(2, videoId);
                statement.setString(3, author);
                int status = statement.executeUpdate();

                if (status != 0) {
                    player.sendMessage("Found your comment, reward granted.");
                    handleReward(player, doubleReward);
                    if (USERNAMES_VOTED.containsKey(videoId)) {
                        USERNAMES_VOTED.get(videoId).add(player.getDisplayName().toLowerCase());
                    }
                    if (AUTHORS_VOTED.containsKey(videoId)) {
                        AUTHORS_VOTED.get(videoId).add(author);
                    }
                } else {
                    player.sendErrorMessage("YouTube lookup failed, try again later.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        player.sendErrorMessage("YouTube lookup failed, try again later.");
                        container.stop();
                    }
                }, 1);
            }
        }).start();
    }

    private static void handleReward(Player player, boolean doubleReward) {
        player.getItems().addItemUnderAnyCircumstance(6199, (doubleReward ? 2 : 1));
        player.sendMessage("You receive " + ItemDef.forId(6199).getName() + " as a reward for commenting on a video!");
    }

    //Hold on we already store comments wtf?
    public static void checkCommentReward(Player player, String videoId, String author, boolean doubleReward) {
        new Thread(() -> {
            String query = "SELECT * FROM logs_youtube_comments WHERE (username = ? AND video_id = ?) OR (video_id = ? AND author = ?) ORDER BY id";
            try (Connection connection = getConnection();
                 PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, player.getDisplayName());
                statement.setString(2, videoId);
                statement.setString(3, videoId);
                statement.setString(4, author);

                try (ResultSet results = statement.executeQuery()) {
                    boolean hasCommentedAlready = results.next();

                    CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                        @Override
                        public void execute(CycleEventContainer container) {
                            if (!hasCommentedAlready) {
                                giveCommentReward(player, videoId, author, doubleReward);
                            } else {
                                player.sendErrorMessage("You already claimed this video.");
                            }
                            container.stop();
                        }
                    },1);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        player.sendErrorMessage("YouTube lookup failed, try again later.");
                        container.stop();
                    }
                }, 1);
            }
        }).start();
    }


    public static HashMap<String, YouTubeVideo> getVideosNotVotedOn(Player player) {
        HashMap<String, YouTubeVideo> videosNotVotedOn = new HashMap<>();

        for (Map.Entry entry : videos.entrySet()) {
            String videoId = (String) entry.getKey();
            YouTubeVideo video = (YouTubeVideo) entry.getValue();

            if (USERNAMES_VOTED.containsKey(videoId)) {
                if (USERNAMES_VOTED.get(videoId).contains(player.getDisplayName().toLowerCase())) {
                    continue;
                }
            }

            videosNotVotedOn.put(videoId, video);
        }

        return videosNotVotedOn;
    }

    private static final int[] seq_Realbutton = buildButtonSequence(YOUTUBE_COLLECT_BUTTON_START_ID);
    private static final int[] seq_Watchbutton = buildButtonSequence(YOUTUBE_WATCH_BUTTON_START_ID);

    private static int[] buildButtonSequence(int startId) {
        int[] buttonIds = new int[YOUTUBE_MAX_VIDEOS];
        for (int index = 0; index < YOUTUBE_MAX_VIDEOS; index++) {
            buttonIds[index] = startId + (index * YOUTUBE_ROW_STRIDE);
        }
        return buttonIds;
    }

    public static boolean buttonHandler(Player player, int buttonId) {
        for (int i = 0; i < seq_Realbutton.length; i++) {
            if (buttonId == seq_Realbutton[i]) {
                checkVideoForComment(player, i);
                return true;
            }
        }
        for (int i = 0; i < seq_Watchbutton.length; i++) {
            if (buttonId == seq_Watchbutton[i]) {
                watch(player, i);
                return true;
            }
        }
        if (buttonId == YOUTUBE_CLOSE_BUTTON_ID) {
            player.getPA().closeAllWindows();
            return true;
        }
        return false;
    }

    @PostInit
    public static void load() {
        if (!isConfigured()) {
            logger.info("YouTube integration disabled; configure {} and set RSPS_YOUTUBE_API_KEY to enable it.", DATABASE_CONFIG);
            return;
        }

        String videoQuery = "SELECT * FROM data_youtube_videos ORDER BY unix_time";
        String voteCheckQuery = "SELECT * FROM logs_youtube_comments ORDER BY id";

        // Load YouTube videos
        loadVideos(videoQuery);

        // Check votes for loaded videos
        checkVotes(voteCheckQuery);
    }

    private static void loadVideos(String query) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {

            while (results.next()) {
                String videoId = results.getString("video_id");
                String uploader = results.getString("uploader");
                String title = results.getString("title");
                String description = results.getString("description");
                long time = results.getLong("unix_time");

                long timeDiff = System.currentTimeMillis() - time;

                if (timeDiff >= 1000 * 60 * 60 * 24 * 3) { // Ignore videos older than 3 days
                    continue;
                }

                YouTubeVideo video = new YouTubeVideo(videoId, uploader, title, description, time);
                videos.put(video.getVideoId(), video);
            }
        } catch (SQLException ex) {
            // Handle SQL exception
            ex.printStackTrace();
        }
    }

    private static void checkVotes(String query) {
        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {

            while (results.next()) {
                String username = results.getString("username");
                String videoId = results.getString("video_id");
                String author = results.getString("author");

                if (videos.containsKey(videoId)) {
                    addUsernameVoted(videoId, username);
                    addAuthorVoted(videoId, author);
                }
            }
        } catch (SQLException ex) {
            // Handle SQL exception
            ex.printStackTrace();
        }
    }

    public static void checkVideoForComment(Player player, int checkIndex) {
        new Thread(() -> {
            int videoIndex = 0;
            YouTubeVideo videoToCheck = null;

            for (Map.Entry<String, YouTubeVideo> entry : player.videosNotVotedOn.entrySet()) {
                if (videoIndex == checkIndex) {
                    YouTubeVideo video = entry.getValue();
                    CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                        @Override
                        public void execute(CycleEventContainer container) {
                            player.sendMessage("Checking comments on the video: " + video.getTitle());
                            container.stop();
                        }
                    },1);
                    videoToCheck = video;
                    break;
                }
                videoIndex++;
            }

            if (videoToCheck == null) {
                CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        player.sendErrorMessage("This video is no longer available...");
                        container.stop();
                    }
                },1);
                return;
            }

            try {
                List<Comment> comments = getRecentComments(videoToCheck);

                YouTubeVideo finalVideoToCheck = videoToCheck;
                CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        for (Comment comment : comments) {
                            String author = comment.getSnippet().getAuthorDisplayName();
                            String commentText = comment.getSnippet().getTextDisplay();
                            if (commentText == null) {
                                continue;
                            }

                            if (commentText.toLowerCase().contains(player.getDisplayName().toLowerCase())) {
                                checkCommentReward(player, finalVideoToCheck.getVideoId(), author, commentText.length() >= 40);
                                container.stop();
                                return;
                            }
                        }

                        player.sendErrorMessage("Your name was not found on this video.");
                        container.stop();
                    }
                },1);

            } catch (IOException e) {
                e.printStackTrace();
                CycleEventHandler.getSingleton().addEvent(new Object(), new CycleEvent() {
                    @Override
                    public void execute(CycleEventContainer container) {
                        player.sendErrorMessage("YouTube lookup failed, try again later.");
                        container.stop();
                    }
                }, 1);
            }
        }).start();
    }

    private static List<Comment> getRecentComments(YouTubeVideo video) throws IOException {
        String videoId = video.getVideoId();
        List<Comment> comments = new ArrayList<>();

        // Fetch comments from the API
        YouTube youtube = new YouTube.Builder(new NetHttpTransport(), new JacksonFactory(),
                request -> {}).setApplicationName("video-test").build();

        CommentThreadListResponse videoCommentsListResponse = youtube.commentThreads()
                .list("snippet")
                .setKey(API_KEY)
                .setVideoId(videoId)
                .setTextFormat("plainText")
                .setMaxResults(100L) // Limit the number of comments retrieved
                .execute();//This is the reason for the delay.

        List<CommentThread> videoComments = videoCommentsListResponse.getItems();

        if (!videoComments.isEmpty()) {
            for (CommentThread videoComment : videoComments) {
                CommentSnippet snippet = videoComment.getSnippet().getTopLevelComment().getSnippet();
                comments.add(new Comment().setSnippet(snippet));
            }
        }

        return comments;
    }

}
