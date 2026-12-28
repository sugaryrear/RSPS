package io.xeros.sql.ingamestore;

import io.xeros.Server;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class Configuration {
    private static final Logger logger = LoggerFactory.getLogger(Configuration.class);

    @Getter
    private static ConfigData configData;

    private static final Path DATABASE_CONFIG = Paths.get(Server.getDataDirectory(), "sql", "store.properties");

    public static void loadConfiguration() {
        if (!Files.isRegularFile(DATABASE_CONFIG)) {
            logger.info("In-game store disabled; configure {} to enable it.", DATABASE_CONFIG);
            return;
        }

        List<Item> items = new ArrayList<>();

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT item_id, item_name, price, category FROM products WHERE enabled = 1 ORDER BY sort_order ASC, id ASC");
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                items.add(new Item(
                        resultSet.getInt("item_id"),
                        resultSet.getString("item_name"),
                        resultSet.getDouble("price"),
                        resultSet.getInt("category")
                ));
            }

            DiscountCode discountCode = fetchDiscountCodeFromDatabase();
            configData = new ConfigData(items, discountCode);

            System.out.println("Loaded " + items.size() + " store items.");
            System.out.println("Discount Code: " + discountCode);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static DiscountCode fetchDiscountCodeFromDatabase() {
        String sql = "SELECT code, percentage, expires FROM discount_codes WHERE active = 1 ORDER BY id DESC LIMIT 1";

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                String code = resultSet.getString("code");
                int percentage = resultSet.getInt("percentage");
                int expiryTimestamp = resultSet.getInt("expires");

                LocalDate expiryDate = Instant.ofEpochSecond(expiryTimestamp)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();

                return new DiscountCode(code, percentage, expiryDate.toString());
            }

            return null;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static Connection openConnection() throws SQLException {
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(DATABASE_CONFIG)) {
            properties.load(reader);
        } catch (IOException e) {
            throw new SQLException("Unable to read local in-game store database configuration: " + DATABASE_CONFIG, e);
        }

        String url = properties.getProperty("url");
        String username = properties.getProperty("username");
        String password = properties.getProperty("password");
        if (url == null || url.isBlank() || username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new SQLException("Local in-game store database configuration is missing url, username, or password.");
        }
        return DriverManager.getConnection(url, username, password);
    }

    public static List<Item> getItems() {
        return configData != null ? configData.getItems() : null;
    }

    public static DiscountCode getDiscountCode() {
        return configData != null ? configData.getDiscountCode() : null;
    }
}