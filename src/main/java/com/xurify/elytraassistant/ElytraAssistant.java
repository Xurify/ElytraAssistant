package com.xurify.elytraassistant;

import java.nio.file.Path;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ElytraAssistant implements ModInitializer {
  public static final String MOD_ID = "elytraassistant";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
  public static ModConfig CONFIG = new ModConfig();

  @Override
  public void onInitialize() {
    LOGGER.info("Initializing ElytraAssistant");
    CONFIG = ConfigManager.load(getConfigPath());
  }

  public static Path getConfigPath() {
    return FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".json");
  }

  public static void saveConfig() {
    CONFIG.normalize();
    ConfigManager.save(CONFIG, getConfigPath());
  }
}
