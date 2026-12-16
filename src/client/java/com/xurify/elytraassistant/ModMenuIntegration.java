package com.xurify.elytraassistant;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

@Environment(EnvType.CLIENT)
public class ModMenuIntegration implements ModMenuApi {
  private static boolean isClothConfigLoaded() {
    FabricLoader loader = FabricLoader.getInstance();
    return loader.isModLoaded("cloth-config") || loader.isModLoaded("cloth-config2");
  }

  @Override
  public ConfigScreenFactory<?> getModConfigScreenFactory() {
    if (!isClothConfigLoaded()) {
      return parent -> null;
    }
    return parent -> {
      try {
        return ClothConfigScreenFactory.create(parent);
      } catch (Throwable throwable) {
        ElytraAssistant.LOGGER.error(
            "[ElytraAssistant] Could not open the configuration screen.", throwable);
        return parent;
      }
    };
  }
}
