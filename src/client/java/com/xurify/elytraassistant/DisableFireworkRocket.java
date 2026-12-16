package com.xurify.elytraassistant;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;

public class DisableFireworkRocket {
  public static void init() {
    UseItemCallback.EVENT.register(
        (player, world, hand) -> {
          ItemStack heldItem = player.getStackInHand(hand);
          return shouldBlockFireworkUse(player, heldItem)
              ? TypedActionResult.fail(heldItem)
              : TypedActionResult.pass(heldItem);
        });

    UseBlockCallback.EVENT.register(
        (player, world, hand, hitResult) -> {
          ItemStack heldItem = player.getStackInHand(hand);

          if (heldItem.getItem() != Items.FIREWORK_ROCKET) {
            return ActionResult.PASS;
          }

          return shouldBlockFireworkUse(player, heldItem) ? ActionResult.FAIL : ActionResult.PASS;
        });

    UseEntityCallback.EVENT.register(
        (player, world, hand, entity, hitResult) ->
            shouldBlockFireworkUse(player, player.getStackInHand(hand))
                ? ActionResult.FAIL
                : ActionResult.PASS);
  }

  private static boolean shouldBlockFireworkUse(PlayerEntity player, ItemStack heldItem) {
    return heldItem.getItem() == Items.FIREWORK_ROCKET && shouldRestrictFireworkUse(player);
  }

  private static boolean shouldRestrictFireworkUse(PlayerEntity player) {
    if (player.isFallFlying()) {
      return false;
    }

    return switch (ElytraAssistant.CONFIG.fireworkRockets.restriction) {
      case OFF -> false;
      case WHILE_WEARING_ELYTRA ->
          ElytraSwap.isElytra(player.getEquippedStack(EquipmentSlot.CHEST));
      case FLIGHT_ONLY -> true;
    };
  }
}
