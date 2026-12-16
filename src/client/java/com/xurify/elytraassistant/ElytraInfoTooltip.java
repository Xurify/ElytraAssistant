package com.xurify.elytraassistant;

import java.util.List;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public class ElytraInfoTooltip {

  public static void init() {
    ItemTooltipCallback.EVENT.register(
        (stack, context, tooltipType, tooltipLines) -> {
          if (ElytraSwap.isElytra(stack) && ElytraAssistant.CONFIG.displaySettings.showFlightTime) {
            addElytraTooltip(stack, tooltipLines, context);
          }
        });
  }

  private static void addElytraTooltip(
      ItemStack itemStack, List<Component> tooltipList, Item.TooltipContext context) {
    int maxDurability = itemStack.getMaxDamage();
    int currentDamage = itemStack.getDamageValue();
    float durabilityPercentage =
        ElytraFlightMath.durabilityPercentage(maxDurability, currentDamage);
    int unbreakingLevel = getUnbreakingLevel(itemStack, context.registries());

    int estimatedSeconds =
        ElytraFlightMath.estimateRemainingFlightSeconds(
            maxDurability, currentDamage, unbreakingLevel);
    String timeString = ElytraFlightMath.formatTime(estimatedSeconds);

    ChatFormatting timeColor = getColorForFlightTime(durabilityPercentage, unbreakingLevel);
    MutableComponent flightTimeText = Component.literal(timeString).withStyle(timeColor);
    tooltipList.add(
        Component.translatable("elytraassistant.tooltip.flightTime", flightTimeText)
            .withStyle(ChatFormatting.GRAY));
  }

  public static int getUnbreakingLevel(
      ItemStack itemStack, HolderLookup.Provider registryProvider) {
    if (registryProvider == null) {
      return 0;
    }
    return registryProvider
        .lookup(Registries.ENCHANTMENT)
        .flatMap(lookup -> lookup.get(Enchantments.UNBREAKING))
        .map(enchantment -> EnchantmentHelper.getItemEnchantmentLevel(enchantment, itemStack))
        .orElse(0);
  }

  public static ChatFormatting getColorForFlightTime(
      float durabilityPercentage, int unbreakingLevel) {
    float effectiveDurability = durabilityPercentage * (1.0f + unbreakingLevel * 0.5f);

    if (effectiveDurability > 0.75f) return ChatFormatting.GREEN;
    if (effectiveDurability > 0.6f) return ChatFormatting.YELLOW;
    if (effectiveDurability > 0.4f) return ChatFormatting.GOLD;
    if (effectiveDurability > 0.25f) return ChatFormatting.RED;
    return ChatFormatting.DARK_RED;
  }

  public static int getArgbColorForFlightTime(float durabilityPercentage, int unbreakingLevel) {
    ChatFormatting formatting = getColorForFlightTime(durabilityPercentage, unbreakingLevel);
    return switch (formatting) {
      case GREEN -> 0xFF55FF55;
      case YELLOW -> 0xFFFFFF55;
      case GOLD -> 0xFFFFAA00;
      case RED -> 0xFFFF5555;
      case DARK_RED -> 0xFFAA0000;
      default -> 0xFFFFFFFF;
    };
  }
}
