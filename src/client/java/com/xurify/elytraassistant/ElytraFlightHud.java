package com.xurify.elytraassistant;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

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

  private record HudSegment(Text text, int color) {}

  public static void init() {
    HudElementRegistry.attachElementAfter(
        VanillaHudElements.HOTBAR,
        Identifier.of(ElytraAssistant.MOD_ID, "flight_hud"),
        (drawContext, tickCounter) -> render(drawContext));
  }

  private static void render(DrawContext drawContext) {
    ModConfig.DisplaySettings displaySettings = ElytraAssistant.CONFIG.displaySettings;
    if (!displaySettings.showFlightHud) {
      return;
    }

    MinecraftClient client = MinecraftClient.getInstance();
    ClientPlayerEntity player = client.player;
    if (player == null
        || !player.isGliding()
        || client.options.hudHidden
        || (client.getDebugHud() != null && client.getDebugHud().shouldShowDebugHud())) {
      return;
    }

    ItemStack chestStack = player.getEquippedStack(EquipmentSlot.CHEST);
    if (!ElytraSwap.isElytra(chestStack)) {
      return;
    }

    List<HudSegment> segments = buildHudSegments(player, chestStack, displaySettings);
    if (segments.isEmpty()) {
      return;
    }

    TextRenderer textRenderer = client.textRenderer;
    int contentWidth = ICON_SIZE;
    for (int index = 0; index < segments.size(); index++) {
      contentWidth += (index == 0 ? ICON_GAP : SEGMENT_GAP);
      contentWidth += textRenderer.getWidth(segments.get(index).text());
    }

    int boxWidth = contentWidth + PADDING_X * 2;
    int boxHeight = BAR_HEIGHT;
    float scale = displaySettings.flightHudScale / 100.0f;
    int scaledWidth = Math.round(boxWidth * scale);
    int scaledHeight = Math.round(boxHeight * scale);

    int screenWidth = drawContext.getScaledWindowWidth();
    int screenHeight = drawContext.getScaledWindowHeight();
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

    drawContext.getMatrices().pushMatrix();
    drawContext.getMatrices().translate(anchorX, anchorY);
    drawContext.getMatrices().scale(scale, scale);

    drawContext.fill(0, 0, boxWidth, boxHeight, BACKGROUND_COLOR);
    drawOutline(drawContext, 0, 0, boxWidth, boxHeight, BORDER_COLOR);

    int iconX = PADDING_X;
    int iconY = (boxHeight - ICON_SIZE) / 2;
    drawContext.drawItem(chestStack, iconX, iconY);
    drawContext.drawStackOverlay(textRenderer, chestStack, iconX, iconY);

    int cursorX = iconX + ICON_SIZE + ICON_GAP;
    int textY = (boxHeight - textRenderer.fontHeight) / 2 + 1;

    for (int index = 0; index < segments.size(); index++) {
      HudSegment segment = segments.get(index);
      if (index > 0) {
        int dividerX = cursorX - (SEGMENT_GAP / 2);
        drawContext.fill(dividerX, 4, dividerX + 1, boxHeight - 4, DIVIDER_COLOR);
      }
      drawContext.drawText(textRenderer, segment.text(), cursorX, textY, segment.color(), true);
      cursorX += textRenderer.getWidth(segment.text()) + SEGMENT_GAP;
    }

    drawContext.getMatrices().popMatrix();
  }

  private static void drawOutline(
      DrawContext drawContext, int x, int y, int width, int height, int color) {
    drawContext.fill(x, y, x + width, y + 1, color);
    drawContext.fill(x, y + height - 1, x + width, y + height, color);
    drawContext.fill(x, y + 1, x + 1, y + height - 1, color);
    drawContext.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
  }

  private static List<HudSegment> buildHudSegments(
      ClientPlayerEntity player, ItemStack elytraStack, ModConfig.DisplaySettings displaySettings) {
    List<HudSegment> segments = new ArrayList<>();

    if (displaySettings.hudShowFlightTime) {
      int maxDamage = elytraStack.getMaxDamage();
      int currentDamage = elytraStack.getDamage();
      int unbreakingLevel =
          ElytraInfoTooltip.getUnbreakingLevel(elytraStack, player.getRegistryManager());
      int secondsLeft =
          ElytraFlightMath.estimateRemainingFlightSeconds(
              maxDamage, currentDamage, unbreakingLevel);
      float durabilityPercentage = ElytraFlightMath.durabilityPercentage(maxDamage, currentDamage);
      int timeColor =
          ElytraInfoTooltip.getArgbColorForFlightTime(durabilityPercentage, unbreakingLevel);
      segments.add(
          new HudSegment(Text.literal(ElytraFlightMath.formatTime(secondsLeft)), timeColor));
    }

    if (displaySettings.hudShowSpeed) {
      double blocksPerSecond = player.getVelocity().length() * 20.0;
      MutableText speedText =
          Text.literal(String.format("%.1f", blocksPerSecond))
              .formatted(Formatting.WHITE)
              .append(Text.literal(" b/s").formatted(Formatting.GRAY));
      segments.add(new HudSegment(speedText, DEFAULT_TEXT_COLOR));
    }

    if (displaySettings.hudShowAltitude) {
      int altitude = (int) Math.floor(player.getY());
      MutableText altitudeText =
          Text.literal("Y ")
              .formatted(Formatting.GRAY)
              .append(Text.literal(Integer.toString(altitude)).formatted(Formatting.WHITE));
      segments.add(new HudSegment(altitudeText, DEFAULT_TEXT_COLOR));
    }

    if (displaySettings.hudShowPitch) {
      float pitchDegrees = player.getPitch();
      boolean optimal = ElytraFlightMath.isOptimalGlidePitch(pitchDegrees);
      String prefix = pitchDegrees > 0.5f ? "+" : "";
      int pitchColor = optimal ? OPTIMAL_PITCH_COLOR : DEFAULT_TEXT_COLOR;
      segments.add(
          new HudSegment(Text.literal(String.format("%s%.0f°", prefix, pitchDegrees)), pitchColor));
    }

    return segments;
  }
}
