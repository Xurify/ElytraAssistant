package com.xurify.elytraassistant;

import java.util.List;

public final class ElytraFlightMath {
  public static final int BROKEN_ELYTRA_DURABILITY = 1;
  public static final float OPTIMAL_GLIDE_PITCH_MIN = -4.0f;
  public static final float OPTIMAL_GLIDE_PITCH_MAX = 4.0f;
  public static final double SAFE_LANDING_MIN_UNGLIDING_FALL = 3.0;
  public static final double SAFE_LANDING_MIN_UNGLIDING_DESCENT_SPEED = -0.35;
  public static final double SAFE_LANDING_STEEP_GLIDE_DESCENT_SPEED = -0.65;

  private ElytraFlightMath() {}

  public record ElytraCandidate(int slotIndex, int remainingDurability, int unbreakingLevel) {}

  public static int remainingDurability(int maxDamage, int currentDamage) {
    return Math.max(0, maxDamage - currentDamage);
  }

  public static boolean isUsableElytra(int maxDamage, int currentDamage) {
    return remainingDurability(maxDamage, currentDamage) > BROKEN_ELYTRA_DURABILITY;
  }

  public static float calculateUnbreakingMultiplier(int unbreakingLevel) {
    if (unbreakingLevel <= 0) {
      return 1.0f;
    }
    return (float) (unbreakingLevel + 1) / (float) (unbreakingLevel * 0.25 + 0.75);
  }

  public static int estimateRemainingFlightSeconds(
      int maxDamage, int currentDamage, int unbreakingLevel) {
    int usableDurability = Math.max(0, remainingDurability(maxDamage, currentDamage) - 1);
    float multiplier = calculateUnbreakingMultiplier(unbreakingLevel);
    return Math.round(usableDurability * multiplier);
  }

  public static String formatTime(int totalSeconds) {
    int safeSeconds = Math.max(0, totalSeconds);
    int hours = safeSeconds / 3600;
    int minutes = (safeSeconds % 3600) / 60;
    int seconds = safeSeconds % 60;

    if (hours > 0) {
      return String.format("%d:%02d:%02d", hours, minutes, seconds);
    }
    return String.format("%d:%02d", minutes, seconds);
  }

  public static float durabilityPercentage(int maxDamage, int currentDamage) {
    if (maxDamage <= 0) {
      return 0.0f;
    }
    return (float) remainingDurability(maxDamage, currentDamage) / (float) maxDamage;
  }

  public static boolean isLowDurability(int maxDamage, int currentDamage, int warningPercent) {
    int remaining = remainingDurability(maxDamage, currentDamage);
    if (remaining <= BROKEN_ELYTRA_DURABILITY) {
      return true;
    }
    return durabilityPercentage(maxDamage, currentDamage) * 100.0f <= warningPercent;
  }

  public static boolean shouldAutoSwapToSpare(int maxDamage, int currentDamage, int swapThreshold) {
    int remaining = remainingDurability(maxDamage, currentDamage);
    return remaining > 0 && remaining <= swapThreshold;
  }

  public static int selectBestElytraSlot(
      List<ElytraCandidate> candidates, int minimumRemainingDurability) {
    int bestSlot = -1;
    int bestDurability = -1;
    int bestUnbreaking = -1;

    for (ElytraCandidate candidate : candidates) {
      if (candidate.remainingDurability() <= minimumRemainingDurability) {
        continue;
      }
      boolean betterDurability = candidate.remainingDurability() > bestDurability;
      boolean sameDurabilityBetterEnchant =
          candidate.remainingDurability() == bestDurability
              && candidate.unbreakingLevel() > bestUnbreaking;
      if (betterDurability || sameDurabilityBetterEnchant) {
        bestSlot = candidate.slotIndex();
        bestDurability = candidate.remainingDurability();
        bestUnbreaking = candidate.unbreakingLevel();
      }
    }

    return bestSlot;
  }

  public static boolean shouldTriggerSafeLandingSwap(
      boolean isGliding,
      double verticalVelocity,
      double fallDistance,
      double distanceToGround,
      double configuredSafeLandingDistance) {
    if (distanceToGround < 0.0 || distanceToGround > configuredSafeLandingDistance) {
      return false;
    }

    if (!isGliding) {
      return fallDistance >= SAFE_LANDING_MIN_UNGLIDING_FALL
          && verticalVelocity <= SAFE_LANDING_MIN_UNGLIDING_DESCENT_SPEED;
    }

    return verticalVelocity <= SAFE_LANDING_STEEP_GLIDE_DESCENT_SPEED;
  }

  public static boolean isOptimalGlidePitch(float pitchDegrees) {
    return pitchDegrees >= OPTIMAL_GLIDE_PITCH_MIN && pitchDegrees <= OPTIMAL_GLIDE_PITCH_MAX;
  }
}
