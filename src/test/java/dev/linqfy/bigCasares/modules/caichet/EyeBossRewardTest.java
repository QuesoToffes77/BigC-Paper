package dev.linqfy.bigCasares.modules.caichet;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EyeBossRewardTest {

    private static final long WEEK = Duration.ofHours(168).toMillis();

    @Test
    void theRewardIsPaidOncePerCooldown() {
        assertEquals(0, EyeBoss.rewardWaitMillis(null, 1_000, 168));
        assertEquals(WEEK, EyeBoss.rewardWaitMillis(1_000L, 1_000, 168));
        assertEquals(1, EyeBoss.rewardWaitMillis(1_000L, 999 + WEEK, 168));
        assertEquals(0, EyeBoss.rewardWaitMillis(1_000L, 1_000 + WEEK, 168));
    }

    @Test
    void aZeroCooldownPaysEveryTime() {
        assertEquals(0, EyeBoss.rewardWaitMillis(1_000L, 1_001, 0));
    }
}
