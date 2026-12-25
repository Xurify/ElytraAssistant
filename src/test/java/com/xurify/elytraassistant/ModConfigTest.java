package com.xurify.elytraassistant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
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
  void migratesAllLegacyBooleanCombinationsAndPersistsMigrationFlag() throws IOException {
    record LegacyMigrationCase(
        String fileName,
        boolean disableWhileWearingElytra,
        boolean disableCompletely,
        ModConfig.RocketRestriction expectedRestriction) {}

    List<LegacyMigrationCase> migrationCases =
        List.of(
            new LegacyMigrationCase(
                "legacy-both-off.json", false, false, ModConfig.RocketRestriction.OFF),
            new LegacyMigrationCase(
                "legacy-wearing-only.json",
                true,
                false,
                ModConfig.RocketRestriction.WHILE_WEARING_ELYTRA),
            new LegacyMigrationCase(
                "legacy-global-only.json", false, true, ModConfig.RocketRestriction.FLIGHT_ONLY),
            new LegacyMigrationCase(
                "legacy-both-on.json", true, true, ModConfig.RocketRestriction.FLIGHT_ONLY));

    for (LegacyMigrationCase migrationCase : migrationCases) {
      Path configPath = temporaryDirectory.resolve(migrationCase.fileName());
      String legacyJson =
          """
          {
            "fireworkRockets": {
              "disableDecorativeExplosionsWhileWearingElytra": %s,
              "disableDecorativeExplosionsCompletely": %s
            }
          }
          """
              .formatted(
                  migrationCase.disableWhileWearingElytra(), migrationCase.disableCompletely());
      Files.writeString(configPath, legacyJson, StandardCharsets.UTF_8);

      ModConfig migrated = ConfigManager.load(configPath);

      assertEquals(
          migrationCase.expectedRestriction(),
          migrated.fireworkRockets.restriction,
          migrationCase.fileName());
      assertTrue(migrated.fireworkRockets.rocketRestrictionMigrated, migrationCase.fileName());
      assertEquals(
          migrationCase.disableWhileWearingElytra(),
          migrated.fireworkRockets.disableDecorativeExplosionsWhileWearingElytra,
          migrationCase.fileName());
      assertEquals(
          migrationCase.disableCompletely(),
          migrated.fireworkRockets.disableDecorativeExplosionsCompletely,
          migrationCase.fileName());

      JsonObject savedFireworkRockets =
          JsonParser.parseString(Files.readString(configPath, StandardCharsets.UTF_8))
              .getAsJsonObject()
              .getAsJsonObject("fireworkRockets");
      assertEquals(
          migrationCase.expectedRestriction().name(),
          savedFireworkRockets.get("restriction").getAsString(),
          migrationCase.fileName());
      assertTrue(
          savedFireworkRockets.get("rocketRestrictionMigrated").getAsBoolean(),
          migrationCase.fileName());
      assertEquals(
          migrationCase.disableWhileWearingElytra(),
          savedFireworkRockets.get("disableDecorativeExplosionsWhileWearingElytra").getAsBoolean(),
          migrationCase.fileName());
      assertEquals(
          migrationCase.disableCompletely(),
          savedFireworkRockets.get("disableDecorativeExplosionsCompletely").getAsBoolean(),
          migrationCase.fileName());
    }
  }

  @Test
  void doesNotOverwriteRestrictionAfterMigrationIsComplete() throws IOException {
    Path configPath = temporaryDirectory.resolve("already-migrated.json");
    String migratedJson =
        """
        {
          "fireworkRockets": {
            "restriction": "OFF",
            "rocketRestrictionMigrated": true,
            "disableDecorativeExplosionsWhileWearingElytra": true,
            "disableDecorativeExplosionsCompletely": true
          }
        }
        """;
    Files.writeString(configPath, migratedJson, StandardCharsets.UTF_8);

    ModConfig loaded = ConfigManager.load(configPath);

    assertEquals(ModConfig.RocketRestriction.OFF, loaded.fireworkRockets.restriction);
    assertTrue(loaded.fireworkRockets.rocketRestrictionMigrated);
    assertFalse(loaded.normalize());
  }

  @Test
  void migratesLegacyConfigWithNullRestrictionField() throws IOException {
    Path configPath = temporaryDirectory.resolve("legacy-null-restriction.json");
    String legacyJson =
        """
        {
          "fireworkRockets": {
            "restriction": null,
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
  }

  @Test
  void evaluatesAllRocketRestrictionModeCombinations() {
    assertFalse(ModConfig.RocketRestriction.OFF.shouldRestrictFireworkUse(false, false));
    assertFalse(ModConfig.RocketRestriction.OFF.shouldRestrictFireworkUse(false, true));
    assertFalse(ModConfig.RocketRestriction.OFF.shouldRestrictFireworkUse(true, false));
    assertFalse(ModConfig.RocketRestriction.OFF.shouldRestrictFireworkUse(true, true));

    assertFalse(
        ModConfig.RocketRestriction.WHILE_WEARING_ELYTRA.shouldRestrictFireworkUse(false, false));
    assertTrue(
        ModConfig.RocketRestriction.WHILE_WEARING_ELYTRA.shouldRestrictFireworkUse(false, true));
    assertFalse(
        ModConfig.RocketRestriction.WHILE_WEARING_ELYTRA.shouldRestrictFireworkUse(true, false));
    assertFalse(
        ModConfig.RocketRestriction.WHILE_WEARING_ELYTRA.shouldRestrictFireworkUse(true, true));

    assertTrue(ModConfig.RocketRestriction.FLIGHT_ONLY.shouldRestrictFireworkUse(false, false));
    assertTrue(ModConfig.RocketRestriction.FLIGHT_ONLY.shouldRestrictFireworkUse(false, true));
    assertFalse(ModConfig.RocketRestriction.FLIGHT_ONLY.shouldRestrictFireworkUse(true, false));
    assertFalse(ModConfig.RocketRestriction.FLIGHT_ONLY.shouldRestrictFireworkUse(true, true));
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
