package com.xurify.elytraassistant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ModConfigTest {

  @TempDir Path temporaryDirectory;

  @Test
  void createsDefaultsAndRoundTripsThroughJson() {
    Path configPath = temporaryDirectory.resolve("elytraassistant.json");
    ModConfig loaded = ConfigManager.load(configPath);

    assertTrue(Files.exists(configPath));
    assertTrue(loaded.elytraActivationSettings.autoElytraEnabled);
    assertTrue(loaded.elytraActivationSettings.safeLandingSwapEnabled);
    assertTrue(loaded.durabilitySettings.lowDurabilityWarningEnabled);
    assertTrue(loaded.durabilitySettings.autoSwapSpareElytraEnabled);
    assertFalse(loaded.displaySettings.showFlightHud);
    assertEquals(ModConfig.HudPosition.TOP_LEFT, loaded.displaySettings.flightHudPosition);
    assertEquals(75, loaded.displaySettings.flightHudScale);

    loaded.durabilitySettings.lowDurabilityWarningPercent = 20;
    loaded.fireworkRockets.restriction = ModConfig.RocketRestriction.FLIGHT_ONLY;
    ConfigManager.save(loaded, configPath);

    ModConfig reloaded = ConfigManager.load(configPath);
    assertEquals(20, reloaded.durabilitySettings.lowDurabilityWarningPercent);
    assertEquals(ModConfig.RocketRestriction.FLIGHT_ONLY, reloaded.fireworkRockets.restriction);
  }

  @Test
  void migratesLegacyConfigAndFillsNewSections() throws IOException {
    Path configPath = temporaryDirectory.resolve("legacy.json");
    String legacyJson =
        """
        {
          "elytraActivationSettings": {
            "autoElytraEnabled": false
          },
          "fireworkRockets": {
            "disableDecorativeExplosionsWhileWearingElytra": true,
            "disableDecorativeExplosionsCompletely": false
          }
        }
        """;
    Files.writeString(configPath, legacyJson, StandardCharsets.UTF_8);

    ModConfig migrated = ConfigManager.load(configPath);

    assertEquals(
        ModConfig.RocketRestriction.WHILE_WEARING_ELYTRA, migrated.fireworkRockets.restriction);
    assertTrue(migrated.fireworkRockets.rocketRestrictionMigrated);
    assertNotNull(migrated.durabilitySettings);
    assertNotNull(migrated.displaySettings);
    assertEquals(ModConfig.HudPosition.TOP_LEFT, migrated.displaySettings.flightHudPosition);
    assertEquals(75, migrated.displaySettings.flightHudScale);
  }

  @Test
  void clampsOutOfBoundsConfigValues() {
    ModConfig config = new ModConfig();
    config.elytraActivationSettings.safeLandingDistance = 999.0;
    config.durabilitySettings.lowDurabilityWarningPercent = -5;
    config.durabilitySettings.spareElytraSwapThreshold = 1;
    config.displaySettings.flightHudScale = 300;

    assertTrue(config.normalize());
    assertEquals(8.0, config.elytraActivationSettings.safeLandingDistance);
    assertEquals(1, config.durabilitySettings.lowDurabilityWarningPercent);
    assertEquals(2, config.durabilitySettings.spareElytraSwapThreshold);
    assertEquals(150, config.displaySettings.flightHudScale);
  }
}
