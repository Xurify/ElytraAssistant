package com.xurify.elytraassistant;

public class ModConfig {

  public ElytraActivationSettings elytraActivationSettings = new ElytraActivationSettings();
  public DurabilitySettings durabilitySettings = new DurabilitySettings();
  public FireworkRockets fireworkRockets = new FireworkRockets();
  public DisplaySettings displaySettings = new DisplaySettings();
  public SensitivityTweaks sensitivityTweaks = new SensitivityTweaks();
  public DebugSettings debugSettings = new DebugSettings();

  public boolean normalize() {
    boolean modified = false;

    if (elytraActivationSettings == null) {
      elytraActivationSettings = new ElytraActivationSettings();
      modified = true;
    }
    if (durabilitySettings == null) {
      durabilitySettings = new DurabilitySettings();
      modified = true;
    }
    if (fireworkRockets == null) {
      fireworkRockets = new FireworkRockets();
      modified = true;
    }
    if (displaySettings == null) {
      displaySettings = new DisplaySettings();
      modified = true;
    }
    if (sensitivityTweaks == null) {
      sensitivityTweaks = new SensitivityTweaks();
      modified = true;
    }
    if (debugSettings == null) {
      debugSettings = new DebugSettings();
      modified = true;
    }

    if (fireworkRockets.restriction == null) {
      fireworkRockets.restriction = RocketRestriction.OFF;
      modified = true;
    }
    if (displaySettings.flightHudPosition == null) {
      displaySettings.flightHudPosition = HudPosition.TOP_LEFT;
      modified = true;
    }

    int clampedHudScale = clamp(displaySettings.flightHudScale, 50, 150);
    if (clampedHudScale != displaySettings.flightHudScale) {
      displaySettings.flightHudScale = clampedHudScale;
      modified = true;
    }

    int clampedOffsetX = clamp(displaySettings.flightHudOffsetX, -300, 300);
    if (clampedOffsetX != displaySettings.flightHudOffsetX) {
      displaySettings.flightHudOffsetX = clampedOffsetX;
      modified = true;
    }

    int clampedOffsetY = clamp(displaySettings.flightHudOffsetY, -300, 300);
    if (clampedOffsetY != displaySettings.flightHudOffsetY) {
      displaySettings.flightHudOffsetY = clampedOffsetY;
      modified = true;
    }

    double clampedSafeLandingDistance =
        clamp(elytraActivationSettings.safeLandingDistance, 1.0, 8.0);
    if (clampedSafeLandingDistance != elytraActivationSettings.safeLandingDistance) {
      elytraActivationSettings.safeLandingDistance = clampedSafeLandingDistance;
      modified = true;
    }

    int clampedWarningPercent = clamp(durabilitySettings.lowDurabilityWarningPercent, 1, 50);
    if (clampedWarningPercent != durabilitySettings.lowDurabilityWarningPercent) {
      durabilitySettings.lowDurabilityWarningPercent = clampedWarningPercent;
      modified = true;
    }

    int clampedSpareThreshold = clamp(durabilitySettings.spareElytraSwapThreshold, 2, 50);
    if (clampedSpareThreshold != durabilitySettings.spareElytraSwapThreshold) {
      durabilitySettings.spareElytraSwapThreshold = clampedSpareThreshold;
      modified = true;
    }

    int clampedVelocity = clamp(sensitivityTweaks.verticalVelocityThreshold, 0, 1000);
    if (clampedVelocity != sensitivityTweaks.verticalVelocityThreshold) {
      sensitivityTweaks.verticalVelocityThreshold = clampedVelocity;
      modified = true;
    }

    int clampedAirTicks = clamp(sensitivityTweaks.airTicksThreshold, 1, 100);
    if (clampedAirTicks != sensitivityTweaks.airTicksThreshold) {
      sensitivityTweaks.airTicksThreshold = clampedAirTicks;
      modified = true;
    }

    int clampedFallDistance = clamp(sensitivityTweaks.minFallDistance, 0, 10000);
    if (clampedFallDistance != sensitivityTweaks.minFallDistance) {
      sensitivityTweaks.minFallDistance = clampedFallDistance;
      modified = true;
    }

    int clampedMidAirThreshold = clamp(sensitivityTweaks.midAirActivationThreshold, 1, 100);
    if (clampedMidAirThreshold != sensitivityTweaks.midAirActivationThreshold) {
      sensitivityTweaks.midAirActivationThreshold = clampedMidAirThreshold;
      modified = true;
    }

    if (fireworkRockets.migrateLegacyRestriction()) {
      modified = true;
    }

    return modified;
  }

  private static int clamp(int value, int minimum, int maximum) {
    return Math.max(minimum, Math.min(maximum, value));
  }

  private static double clamp(double value, double minimum, double maximum) {
    if (Double.isNaN(value) || Double.isInfinite(value)) {
      return minimum;
    }
    return Math.max(minimum, Math.min(maximum, value));
  }

  public static class ElytraActivationSettings {
    public boolean autoElytraEnabled = true;
    public boolean restoreChestplateInWater = true;
    public boolean safeLandingSwapEnabled = true;
    public double safeLandingDistance = 2.5;
  }

  public static class DurabilitySettings {
    public boolean lowDurabilityWarningEnabled = true;
    public int lowDurabilityWarningPercent = 10;
    public boolean lowDurabilityWarningSound = true;
    public boolean autoSwapSpareElytraEnabled = true;
    public int spareElytraSwapThreshold = 5;
  }

  public static class FireworkRockets {
    public RocketRestriction restriction = RocketRestriction.OFF;
    public boolean rocketRestrictionMigrated = false;
    public boolean disableDecorativeExplosionsWhileWearingElytra = false;
    public boolean disableDecorativeExplosionsCompletely = false;

    public boolean migrateLegacyRestriction() {
      if (rocketRestrictionMigrated) {
        return false;
      }

      if (disableDecorativeExplosionsCompletely) {
        restriction = RocketRestriction.FLIGHT_ONLY;
      } else if (disableDecorativeExplosionsWhileWearingElytra) {
        restriction = RocketRestriction.WHILE_WEARING_ELYTRA;
      }

      rocketRestrictionMigrated = true;
      return true;
    }
  }

  public enum RocketRestriction {
    OFF("text.autoconfig.elytraassistant.option.fireworkRockets.restriction.OFF"),
    WHILE_WEARING_ELYTRA(
        "text.autoconfig.elytraassistant.option.fireworkRockets.restriction.WHILE_WEARING_ELYTRA"),
    FLIGHT_ONLY("text.autoconfig.elytraassistant.option.fireworkRockets.restriction.FLIGHT_ONLY");

    private final String translationKey;

    RocketRestriction(String translationKey) {
      this.translationKey = translationKey;
    }

    public String translationKey() {
      return translationKey;
    }

    public boolean shouldRestrictFireworkUse(boolean isFallFlying, boolean isWearingElytra) {
      if (isFallFlying) {
        return false;
      }

      return switch (this) {
        case OFF -> false;
        case WHILE_WEARING_ELYTRA -> isWearingElytra;
        case FLIGHT_ONLY -> true;
      };
    }

    @Override
    public String toString() {
      return translationKey;
    }
  }

  public enum HudPosition {
    TOP_LEFT("text.autoconfig.elytraassistant.option.displaySettings.flightHudPosition.TOP_LEFT"),
    TOP_RIGHT("text.autoconfig.elytraassistant.option.displaySettings.flightHudPosition.TOP_RIGHT"),
    BOTTOM_LEFT(
        "text.autoconfig.elytraassistant.option.displaySettings.flightHudPosition.BOTTOM_LEFT"),
    BOTTOM_RIGHT(
        "text.autoconfig.elytraassistant.option.displaySettings.flightHudPosition.BOTTOM_RIGHT"),
    ABOVE_HOTBAR(
        "text.autoconfig.elytraassistant.option.displaySettings.flightHudPosition.ABOVE_HOTBAR");

    private final String translationKey;

    HudPosition(String translationKey) {
      this.translationKey = translationKey;
    }

    public String translationKey() {
      return translationKey;
    }

    @Override
    public String toString() {
      return translationKey;
    }
  }

  public static class DisplaySettings {
    public boolean showFlightTime = true;
    public boolean showFlightHud = false;
    public HudPosition flightHudPosition = HudPosition.TOP_LEFT;
    public int flightHudScale = 75;
    public int flightHudOffsetX = 0;
    public int flightHudOffsetY = 0;
    public boolean hudShowSpeed = true;
    public boolean hudShowAltitude = true;
    public boolean hudShowPitch = true;
    public boolean hudShowFlightTime = true;
  }

  public static class SensitivityTweaks {
    public int verticalVelocityThreshold = 100;
    public int airTicksThreshold = 5;
    public int minFallDistance = 3000;
    public int midAirActivationThreshold = 10;
  }

  public static class DebugSettings {
    public boolean enableLogs = false;
  }
}
