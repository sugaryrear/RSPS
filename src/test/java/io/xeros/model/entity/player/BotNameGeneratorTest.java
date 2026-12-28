package io.xeros.model.entity.player;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BotNameGeneratorTest {

    @Test
    public void dictionaryNamesFitUsernameRulesAndHaveOptionalDigitSuffixes() {
        List<String> candidates = BotNameGenerator.candidateNames();
        Set<String> uniqueNames = new HashSet<>(candidates);

        assertFalse(candidates.isEmpty());
        assertEquals(candidates.size(), uniqueNames.size());
        assertTrue(candidates.stream().allMatch(name ->
                name.length() <= 12 && name.matches("[a-z]+[1-9]?")));
        assertTrue(candidates.stream().anyMatch(name -> name.matches("[a-z]+")));
        assertTrue(candidates.stream().anyMatch(name -> name.matches("[a-z]+[1-9]")));
    }
}
