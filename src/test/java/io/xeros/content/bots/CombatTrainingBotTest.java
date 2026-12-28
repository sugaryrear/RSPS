package io.xeros.content.bots;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CombatTrainingBotTest {

    @Test
    public void selectsTheLowestMeleeSkillAndUsesStableTieOrder() {
        assertEquals(0, CombatTrainingBot.selectMeleeAttackStyle(1, 1, 1));
        assertEquals(1, CombatTrainingBot.selectMeleeAttackStyle(5, 2, 4));
        assertEquals(3, CombatTrainingBot.selectMeleeAttackStyle(5, 4, 2));
        assertEquals(1, CombatTrainingBot.selectMeleeAttackStyle(5, 2, 2));
    }

    @Test
    public void onlyAcceptsLowLevelGoblinsForTheMvpTrainingArea() {
        assertTrue(CombatTrainingBot.isSupportedNpc("Goblin", 2));
        assertTrue(CombatTrainingBot.isSupportedNpc("gObLiN", 5));
        assertFalse(CombatTrainingBot.isSupportedNpc("Goblin", 0));
        assertFalse(CombatTrainingBot.isSupportedNpc("Goblin", 6));
        assertFalse(CombatTrainingBot.isSupportedNpc("Guard", 5));
        assertFalse(CombatTrainingBot.isSupportedNpc(null, 2));
    }

    @Test
    public void allowsOnlyOnePendingCreationReservation() {
        try {
            assertTrue(CombatTrainingBot.reserveStart());
            assertFalse(CombatTrainingBot.reserveStart());
        } finally {
            CombatTrainingBot.releaseStartReservation();
        }
        assertTrue(CombatTrainingBot.reserveStart());
        CombatTrainingBot.releaseStartReservation();
    }
}
