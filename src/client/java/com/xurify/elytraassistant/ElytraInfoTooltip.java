package com.xurify.elytraassistant;

import java.util.List;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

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
      ItemStack itemStack, List<Text> tooltipList, Item.TooltipContext context) {
    int maxDurability = itemStack.getMaxDamage();
    int currentDamage = itemStack.getDamage();
    float durabilityPercentage =
        ElytraFlightMath.durabilityPercentage(maxDurability, currentDamage);
    int unbreakingLevel = getUnbreakingLevel(itemStack, context.getRegistryLookup());

    int estimatedSeconds =
        ElytraFlightMath.estimateRemainingFlightSeconds(
            maxDurability, currentDamage, unbreakingLevel);
    String timeString = ElytraFlightMath.formatTime(estimatedSeconds);

    Formatting timeColor = getColorForFlightTime(durabilityPercentage, unbreakingLevel);
    MutableText flightTimeText = Text.literal(timeString).formatted(timeColor);
    tooltipList.add(
        Text.translatable("elytraassistant.tooltip.flightTime", flightTimeText)
            .formatted(Formatting.GRAY));
  }

  public static int getUnbreakingLevel(
      ItemStack itemStack, RegistryWrapper.WrapperLookup registryLookup) {
    if (registryLookup == null) {
      return 0;
    }
    return registryLookup
        .getOptionalWrapper(RegistryKeys.ENCHANTMENT)
        .flatMap(lookup -> lookup.getOptional(Enchantments.UNBREAKING))
        .map(enchantment -> EnchantmentHelper.getLevel(enchantment, itemStack))
        .orElse(0);
  }

  public static Formatting getColorForFlightTime(float durabilityPercentage, int unbreakingLevel) {
    float effectiveDurability = durabilityPercentage * (1.0f + unbreakingLevel * 0.5f);

    if (effectiveDurability > 0.75f) return Formatting.GREEN;
    if (effectiveDurability > 0.6f) return Formatting.YELLOW;
    if (effectiveDurability > 0.4f) return Formatting.GOLD;
    if (effectiveDurability > 0.25f) return Formatting.RED;
    return Formatting.DARK_RED;
  }

  public static int getArgbColorForFlightTime(float durabilityPercentage, int unbreakingLevel) {
    Formatting formatting = getColorForFlightTime(durabilityPercentage, unbreakingLevel);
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
