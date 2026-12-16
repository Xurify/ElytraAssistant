package com.xurify.elytraassistant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ElytraFlightMathTest {

  @Test
  void skipsBrokenElytraAndPrefersHealthiestThenHighestUnbreaking() {
    List<ElytraFlightMath.ElytraCandidate> candidates =
        List.of(
            new ElytraFlightMath.ElytraCandidate(0, 1, 3),
            new ElytraFlightMath.ElytraCandidate(1, 200, 1),
            new ElytraFlightMath.ElytraCandidate(2, 200, 3),
            new ElytraFlightMath.ElytraCandidate(3, 120, 3));

    assertEquals(
        2,
        ElytraFlightMath.selectBestElytraSlot(
            candidates, ElytraFlightMath.BROKEN_ELYTRA_DURABILITY));
  }

  @Test
  void returnsMinusOneWhenOnlyBrokenElytraExist() {
    List<ElytraFlightMath.ElytraCandidate> candidates =
        List.of(
            new ElytraFlightMath.ElytraCandidate(0, 1, 3),
            new ElytraFlightMath.ElytraCandidate(1, 0, 0));

    assertEquals(
        -1,
        ElytraFlightMath.selectBestElytraSlot(
            candidates, ElytraFlightMath.BROKEN_ELYTRA_DURABILITY));
  }

  @Test
  void detectsLowDurabilityAndSpareSwapThresholds() {
    assertFalse(ElytraFlightMath.isLowDurability(432, 300, 10));
    assertTrue(ElytraFlightMath.isLowDurability(432, 390, 10));
    assertTrue(ElytraFlightMath.isLowDurability(432, 431, 10));

    assertFalse(ElytraFlightMath.shouldAutoSwapToSpare(432, 420, 5));
    assertTrue(ElytraFlightMath.shouldAutoSwapToSpare(432, 427, 5));
    assertTrue(ElytraFlightMath.shouldAutoSwapToSpare(432, 431, 5));
  }

  @Test
  void formatsEstimatedFlightTimeAccurately() {
    assertEquals("0:00", ElytraFlightMath.formatTime(0));
    assertEquals("7:11", ElytraFlightMath.formatTime(431));
    assertEquals("1:01:05", ElytraFlightMath.formatTime(3665));

    int unenchantedSeconds = ElytraFlightMath.estimateRemainingFlightSeconds(432, 0, 0);
    int unbreakingThreeSeconds = ElytraFlightMath.estimateRemainingFlightSeconds(432, 0, 3);
    assertEquals(431, unenchantedSeconds);
    assertTrue(unbreakingThreeSeconds > unenchantedSeconds * 2);
  }

  @Test
  void triggersSafeLandingOnlyOnImminentHardImpact() {
    assertTrue(ElytraFlightMath.shouldTriggerSafeLandingSwap(false, -0.5, 4.0, 2.0, 2.5));
    assertFalse(ElytraFlightMath.shouldTriggerSafeLandingSwap(false, -0.5, 1.5, 2.0, 2.5));
    assertFalse(ElytraFlightMath.shouldTriggerSafeLandingSwap(false, -0.5, 5.0, 4.0, 2.5));

    assertTrue(ElytraFlightMath.shouldTriggerSafeLandingSwap(true, -0.8, 0.0, 2.0, 2.5));
    assertFalse(ElytraFlightMath.shouldTriggerSafeLandingSwap(true, -0.2, 0.0, 2.0, 2.5));
    assertFalse(ElytraFlightMath.shouldTriggerSafeLandingSwap(true, -0.9, 0.0, -1.0, 2.5));
  }

  @Test
  void detectsOptimalGlidePitchRange() {
    assertTrue(ElytraFlightMath.isOptimalGlidePitch(0.0f));
    assertTrue(ElytraFlightMath.isOptimalGlidePitch(-3.5f));
    assertTrue(ElytraFlightMath.isOptimalGlidePitch(4.0f));
    assertFalse(ElytraFlightMath.isOptimalGlidePitch(-15.0f));
    assertFalse(ElytraFlightMath.isOptimalGlidePitch(20.0f));
  }
}
