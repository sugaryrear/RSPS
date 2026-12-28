package io.xeros.content.combat.melee;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ObligatorTest {

    @Test
    public void chargingRequiresACompleteIngredientBatchAndRespectsCapacity() {
        assertEquals(1, Obligator.affordableBatches(0, 1, 60, 60));
        assertEquals(0, Obligator.affordableBatches(0, 1, 59, 60));
        assertEquals(0, Obligator.affordableBatches(0, 1, 60, 59));
        assertEquals(1, Obligator.affordableBatches(19_950, 10, 600, 600));
        assertEquals(0, Obligator.affordableBatches(19_980, 10, 600, 600));
    }

    @Test
    public void chargedThrustScalesOnlyForLargeMonstersByCoveredTiles() {
        assertEquals(1.0, Obligator.damageMultiplierForCoveredTiles(2, 3), 0.0);
        assertEquals(1.0, Obligator.damageMultiplierForCoveredTiles(3, 1), 0.0);
        assertEquals(1.2, Obligator.damageMultiplierForCoveredTiles(3, 2), 0.0);
        assertEquals(1.4, Obligator.damageMultiplierForCoveredTiles(3, 3), 0.0);
        assertEquals(1.4, Obligator.damageMultiplierForCoveredTiles(4, 4), 0.0);
    }
}
