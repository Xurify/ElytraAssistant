package com.xurify.elytraassistant;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ElytraFlightHud {
  private static final int MARGIN = 6;
  private static final int PADDING_X = 5;
  private static final int BAR_HEIGHT = 20;
  private static final int ICON_SIZE = 16;
  private static final int ICON_GAP = 5;
  private static final int SEGMENT_GAP = 8;
  private static final int BACKGROUND_COLOR = 0xAA101318;
  private static final int BORDER_COLOR = 0x44FFFFFF;
  private static final int DIVIDER_COLOR = 0x38FFFFFF;
  private static final int DEFAULT_TEXT_COLOR = 0xFFFFFFFF;
  private static final int OPTIMAL_PITCH_COLOR = 0xFF55FF55;

  private ElytraFlightHud() {}

  private record HudSegment(Component text, int color) {}

  public static void init() {
    HudElementRegistry.attachElementAfter(
        VanillaHudElements.HOTBAR,
        Identifier.fromNamespaceAndPath(ElytraAssistant.MOD_ID, "flight_hud"),
        (graphics, deltaTracker) -> render(graphics));
  }

  private static void render(GuiGraphicsExtractor graphics) {
    ModConfig.DisplaySettings displaySettings = ElytraAssistant.CONFIG.displaySettings;
    if (!displaySettings.showFlightHud) {
      return;
    }

    Minecraft client = Minecraft.getInstance();
    LocalPlayer player = client.player;
    if (player == null
        || !player.isFallFlying()
        || (client.debugEntries != null && client.debugEntries.isOverlayVisible())) {
      return;
    }

    ItemStack chestStack = player.getItemBySlot(EquipmentSlot.CHEST);
    if (!ElytraSwap.isElytra(chestStack)) {
      return;
    }

    List<HudSegment> segments = buildHudSegments(player, chestStack, displaySettings);
    if (segments.isEmpty()) {
      return;
    }

    Font font = client.font;
    int contentWidth = ICON_SIZE;
    for (int index = 0; index < segments.size(); index++) {
      contentWidth += (index == 0 ? ICON_GAP : SEGMENT_GAP);
      contentWidth += font.width(segments.get(index).text());
    }

    int boxWidth = contentWidth + PADDING_X * 2;
    int boxHeight = BAR_HEIGHT;
    float scale = displaySettings.flightHudScale / 100.0f;
    int scaledWidth = Math.round(boxWidth * scale);
    int scaledHeight = Math.round(boxHeight * scale);

    int screenWidth = graphics.guiWidth();
    int screenHeight = graphics.guiHeight();
    int anchorX = MARGIN;
    int anchorY = MARGIN;

    switch (displaySettings.flightHudPosition) {
      case TOP_RIGHT -> {
        anchorX = screenWidth - scaledWidth - MARGIN;
        anchorY = MARGIN;
      }
      case BOTTOM_LEFT -> {
        anchorX = MARGIN;
        anchorY = screenHeight - scaledHeight - MARGIN;
      }
      case BOTTOM_RIGHT -> {
        anchorX = screenWidth - scaledWidth - MARGIN;
        anchorY = screenHeight - scaledHeight - MARGIN;
      }
      case ABOVE_HOTBAR -> {
        anchorX = (screenWidth - scaledWidth) / 2;
        anchorY = screenHeight - scaledHeight - 80;
      }
      case TOP_LEFT -> {
        anchorX = MARGIN;
        anchorY = MARGIN;
      }
    }

    anchorX =
        Math.max(
            0, Math.min(screenWidth - scaledWidth, anchorX + displaySettings.flightHudOffsetX));
    anchorY =
        Math.max(
            0, Math.min(screenHeight - scaledHeight, anchorY + displaySettings.flightHudOffsetY));

    graphics.pose().pushMatrix();
    graphics.pose().translate(anchorX, anchorY);
    graphics.pose().scale(scale, scale);

    graphics.fill(0, 0, boxWidth, boxHeight, BACKGROUND_COLOR);
    graphics.outline(0, 0, boxWidth, boxHeight, BORDER_COLOR);

    int iconX = PADDING_X;
    int iconY = (boxHeight - ICON_SIZE) / 2;
    graphics.item(chestStack, iconX, iconY);
    graphics.itemDecorations(font, chestStack, iconX, iconY);

    int cursorX = iconX + ICON_SIZE + ICON_GAP;
    int textY = (boxHeight - font.lineHeight) / 2 + 1;

    for (int index = 0; index < segments.size(); index++) {
      HudSegment segment = segments.get(index);
      if (index > 0) {
        int dividerX = cursorX - (SEGMENT_GAP / 2);
        graphics.fill(dividerX, 4, dividerX + 1, boxHeight - 4, DIVIDER_COLOR);
      }
      graphics.text(font, segment.text(), cursorX, textY, segment.color(), true);
      cursorX += font.width(segment.text()) + SEGMENT_GAP;
    }

    graphics.pose().popMatrix();
  }

  private static List<HudSegment> buildHudSegments(
      LocalPlayer player, ItemStack elytraStack, ModConfig.DisplaySettings displaySettings) {
    List<HudSegment> segments = new ArrayList<>();

    if (displaySettings.hudShowFlightTime) {
      int maxDamage = elytraStack.getMaxDamage();
      int currentDamage = elytraStack.getDamageValue();
      int unbreakingLevel =
          ElytraInfoTooltip.getUnbreakingLevel(elytraStack, player.registryAccess());
      int secondsLeft =
          ElytraFlightMath.estimateRemainingFlightSeconds(
              maxDamage, currentDamage, unbreakingLevel);
      float durabilityPercentage = ElytraFlightMath.durabilityPercentage(maxDamage, currentDamage);
      int timeColor =
          ElytraInfoTooltip.getArgbColorForFlightTime(durabilityPercentage, unbreakingLevel);
      segments.add(
          new HudSegment(Component.literal(ElytraFlightMath.formatTime(secondsLeft)), timeColor));
    }

    if (displaySettings.hudShowSpeed) {
      double blocksPerSecond = player.getDeltaMovement().length() * 20.0;
      MutableComponent speedText =
          Component.literal(String.format("%.1f", blocksPerSecond))
              .withStyle(ChatFormatting.WHITE)
              .append(Component.literal(" b/s").withStyle(ChatFormatting.GRAY));
      segments.add(new HudSegment(speedText, DEFAULT_TEXT_COLOR));
    }

    if (displaySettings.hudShowAltitude) {
      int altitude = (int) Math.floor(player.getY());
      MutableComponent altitudeText =
          Component.literal("Y ")
              .withStyle(ChatFormatting.GRAY)
              .append(
                  Component.literal(Integer.toString(altitude)).withStyle(ChatFormatting.WHITE));
      segments.add(new HudSegment(altitudeText, DEFAULT_TEXT_COLOR));
    }

    if (displaySettings.hudShowPitch) {
      float pitchDegrees = player.getXRot();
      boolean optimal = ElytraFlightMath.isOptimalGlidePitch(pitchDegrees);
      String prefix = pitchDegrees > 0.5f ? "+" : "";
      int pitchColor = optimal ? OPTIMAL_PITCH_COLOR : DEFAULT_TEXT_COLOR;
      segments.add(
          new HudSegment(
              Component.literal(String.format("%s%.0f°", prefix, pitchDegrees)), pitchColor));
    }

    return segments;
  }
}
