package dev.linqfy.bigCasares.modules.mutango;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MutangoHealthTest {

    @Test
    void theWholeFightHasOneHundredFiftyHealthTheFirstTime() {
        double perPhase = 3 * MutangoFights.MAX_HEALTH;
        assertEquals(50.0, perPhase, 1e-9, "Lef, Lihuen y Lican juntos, en cada una de las fases 1 y 2");
        assertEquals(50.0, MutangoPhaseThree.MAX_HEALTH, 1e-9, "Neguechen");
        assertEquals(150.0, 2 * perPhase + MutangoPhaseThree.MAX_HEALTH, 1e-9);
    }
}
