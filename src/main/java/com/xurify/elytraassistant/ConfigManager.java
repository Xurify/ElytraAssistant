package com.xurify.elytraassistant;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  private ConfigManager() {}

  public static ModConfig load(Path configPath) {
    ModConfig config = null;
    boolean shouldSave = false;

    if (Files.exists(configPath)) {
      try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
        config = GSON.fromJson(reader, ModConfig.class);
      } catch (IOException | JsonParseException exception) {
        ElytraAssistant.LOGGER.warn(
            "Failed to read Elytra Assistant config at {}, falling back to defaults.",
            configPath,
            exception);
        shouldSave = true;
      }
    } else {
      shouldSave = true;
    }

    if (config == null) {
      config = new ModConfig();
      shouldSave = true;
    }

    if (config.normalize() || shouldSave) {
      save(config, configPath);
    }

    return config;
  }

  public static void save(ModConfig config, Path configPath) {
    try {
      Path parentDirectory = configPath.getParent();
      if (parentDirectory != null) {
        Files.createDirectories(parentDirectory);
      }
      try (Writer writer = Files.newBufferedWriter(configPath, StandardCharsets.UTF_8)) {
        GSON.toJson(config, writer);
      }
    } catch (IOException exception) {
      ElytraAssistant.LOGGER.error(
          "Failed to save Elytra Assistant config to {}.", configPath, exception);
    }
  }
}
