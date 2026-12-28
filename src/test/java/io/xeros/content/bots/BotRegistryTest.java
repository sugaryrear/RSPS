package io.xeros.content.bots;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class BotRegistryTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    @Test
    public void registryPersistsBotNamesAndRoles() throws IOException {
        Path registryFile = temporaryFolder.getRoot().toPath().resolve("bot-registry.json");
        Map<String, BotRegistry.Role> expected = new TreeMap<>();
        expected.put("swiftotter7", BotRegistry.Role.WOODCUTTING);
        expected.put("amberfox", BotRegistry.Role.IDLE);

        BotRegistry.writeRegistry(registryFile, expected);

        assertEquals(expected, BotRegistry.readRegistry(registryFile));
        assertFalse(Files.exists(registryFile.resolveSibling("bot-registry.json.tmp")));
    }

    @Test(expected = IOException.class)
    public void registryRejectsInvalidAccountNames() throws IOException {
        Path registryFile = temporaryFolder.getRoot().toPath().resolve("bot-registry.json");
        Files.write(registryFile, Collections.singletonList("{\"not a valid name\":\"IDLE\"}"),
                StandardCharsets.UTF_8);

        BotRegistry.readRegistry(registryFile);
    }
}
