package com.xurify.elytraassistant;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public class ElytraSwap {
  private static final int RECENTLY_AIRBORNE_THRESHOLD = 10;
  private static final double RUNNING_VELOCITY_THRESHOLD = 0.1;
  private static final long DOUBLE_JUMP_WINDOW = 20L;
  private static final long LOW_DURABILITY_WARNING_COOLDOWN_TICKS = 200L;
  private static final int CHESTPLATE_ARMOR_SLOT = 6;
  private static final int HOTBAR_SIZE = 9;
  private static final int MAIN_INVENTORY_LIMIT = 36;
  private static final int HOTBAR_CONTAINER_OFFSET = 36;

  private static ItemStack originalChestItem = ItemStack.EMPTY;
  private static ItemStack lastWornChestplate = ItemStack.EMPTY;
  private static ItemStack lastWornElytra = ItemStack.EMPTY;

  private static boolean isToggling = false;
  private static boolean hadArmorBeforeFlight = false;
  private static boolean prevTickOnGround = true;
  private static boolean prevTickJumpKeyPressed = false;
  private static boolean prevTickInFluid = false;
  private static boolean safeLandingTriggeredThisFlight = false;
  private static long lastJumpTick = 0L;
  private static long lastLowDurabilityWarningTick = -LOW_DURABILITY_WARNING_COOLDOWN_TICKS;
  private static int pendingSpareGlideReengageTicks = 0;

  private static final AirState airState = new AirState();
  private static final CachedPlayerState cachedPlayerState = new CachedPlayerState();

  public static void init() {
    ClientTickEvents.END_CLIENT_TICK.register(ElytraSwap::onClientTick);
  }

  private static void onClientTick(MinecraftClient client) {
    handleElytraToggleKeyPress(client);

    if (client.player == null || client.world == null) {
      return;
    }

    PlayerState playerState = cachedPlayerState.get(client);
    if (playerState == null) {
      return;
    }

    handlePendingSpareReengage(playerState, client);
    handleDurabilityMonitoring(playerState, client);

    if (!ElytraAssistant.CONFIG.elytraActivationSettings.autoElytraEnabled) {
      updatePreviousTickState(playerState);
      return;
    }

    boolean hasUsableElytraInInventory = hasUsableElytraInInventory(client);
    boolean wearingElytra = isElytraEquipped(client);

    airState.update(playerState, hasUsableElytraInInventory || wearingElytra);

    handleJumpKeyPress(playerState, client, hasUsableElytraInInventory);

    if (hasUsableElytraInInventory) {
      handleMidAirActivation(playerState, client);
      handleFallingDetection(playerState, client);
    }

    if (wearingElytra || hadArmorBeforeFlight) {
      handleSafeLandingDetection(playerState, client);
      handleWaterLandingDetection(playerState, client);
      handleLandingDetection(playerState, client);
    }

    updatePreviousTickState(playerState);
  }

  private static void handleElytraToggleKeyPress(MinecraftClient client) {
    if (ModKeybindings.elytraToggleKeyBinding.wasPressed() && !isToggling) {
      isToggling = true;
      toggleElytraChestplate(client, true);
      isToggling = false;
    }
  }

  private static void updatePreviousTickState(PlayerState state) {
    prevTickOnGround = state.isOnGround;
    prevTickJumpKeyPressed = state.wasJumpKeyPressed;
    prevTickInFluid = state.isInFluid;
  }

  private static void handlePendingSpareReengage(PlayerState state, MinecraftClient client) {
    if (pendingSpareGlideReengageTicks <= 0) {
      return;
    }

    if (state.isOnGround || state.isInFluid || !isElytraEquipped(client)) {
      pendingSpareGlideReengageTicks = 0;
      return;
    }

    pendingSpareGlideReengageTicks--;
    if (!state.isGliding) {
      activateElytra(client);
    }
  }

  private static void handleDurabilityMonitoring(PlayerState state, MinecraftClient client) {
    if (!state.isGliding) {
      return;
    }

    ClientPlayerEntity player = state.player;
    ItemStack chestStack = player.getEquippedStack(EquipmentSlot.CHEST);
    if (!isElytra(chestStack)) {
      return;
    }

    int maxDamage = chestStack.getMaxDamage();
    int currentDamage = chestStack.getDamage();
    ModConfig.DurabilitySettings durabilitySettings = ElytraAssistant.CONFIG.durabilitySettings;

    if (durabilitySettings.autoSwapSpareElytraEnabled
        && ElytraFlightMath.shouldAutoSwapToSpare(
            maxDamage, currentDamage, durabilitySettings.spareElytraSwapThreshold)) {
      int spareSlot = findBestElytraSlot(client, durabilitySettings.spareElytraSwapThreshold);
      if (spareSlot != -1) {
        logInfo("Auto-swapping to spare Elytra from slot " + spareSlot);
        swapItems(client, spareSlot);
        activateElytra(client);
        pendingSpareGlideReengageTicks = 5;
        lastLowDurabilityWarningTick = -LOW_DURABILITY_WARNING_COOLDOWN_TICKS;
        player.sendMessage(
            Text.translatable("elytraassistant.message.swappedSpareElytra")
                .formatted(Formatting.GREEN),
            true);
        return;
      }
    }

    if (durabilitySettings.lowDurabilityWarningEnabled
        && ElytraFlightMath.isLowDurability(
            maxDamage, currentDamage, durabilitySettings.lowDurabilityWarningPercent)
        && state.currentTick - lastLowDurabilityWarningTick
            >= LOW_DURABILITY_WARNING_COOLDOWN_TICKS) {
      lastLowDurabilityWarningTick = state.currentTick;
      int percentLeft =
          Math.max(
              0,
              Math.round(ElytraFlightMath.durabilityPercentage(maxDamage, currentDamage) * 100.0f));
      int unbreakingLevel =
          ElytraInfoTooltip.getUnbreakingLevel(chestStack, player.getRegistryManager());
      int secondsLeft =
          ElytraFlightMath.estimateRemainingFlightSeconds(
              maxDamage, currentDamage, unbreakingLevel);
      String formattedTime = ElytraFlightMath.formatTime(secondsLeft);

      player.sendMessage(
          Text.translatable("elytraassistant.message.lowDurability", percentLeft, formattedTime)
              .formatted(Formatting.RED),
          true);
      if (durabilitySettings.lowDurabilityWarningSound) {
        player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 0.7f, 0.8f);
      }
    }
  }

  private static void handleJumpKeyPress(
      PlayerState state, MinecraftClient client, boolean hasElytraInInventory) {
    if (state.wasJumpKeyPressed && !prevTickJumpKeyPressed) {
      logJumpDebugInfo(state);
    }

    if (hasElytraInInventory
        && !state.isOnGround
        && !state.isInFluid
        && state.wasJumpKeyPressed
        && !prevTickJumpKeyPressed) {
      if (state.currentTick - lastJumpTick <= DOUBLE_JUMP_WINDOW) {
        logInfo("Attempting to equip Elytra - Double Jump");
        tryEquipElytra(client, true);
      }
      lastJumpTick = state.currentTick;
    }
  }

  private static void handleMidAirActivation(PlayerState state, MinecraftClient client) {
    if (state.currentTick - lastJumpTick <= DOUBLE_JUMP_WINDOW) {
      return;
    }

    if (!state.isOnGround
        && !state.isInFluid
        && !state.wasRecentlyAirborne
        && !state.isClimbing
        && airState.getAirTicks()
            >= ElytraAssistant.CONFIG.sensitivityTweaks.midAirActivationThreshold
        && state.wasJumpKeyPressed
        && !state.player.getAbilities().flying) {

      logMidAirActivationAttempt(state);
      if (state.isInMidAirBalance || state.isMovingDown || state.isMovingUp) {
        tryEquipElytra(client, true);
      }
    }
  }

  private static void handleFallingDetection(PlayerState state, MinecraftClient client) {
    if (state.currentTick - lastJumpTick <= DOUBLE_JUMP_WINDOW) {
      return;
    }

    boolean isGliding = state.isGliding;
    if (!state.isOnGround
        && state.hasBeenInAir
        && state.hasFallenEnough
        && !isGliding
        && state.wasJumpKeyPressed) {
      logInfo("Attempting to equip Elytra - Significant Fall");
      tryEquipElytra(client, true);
    } else if (!state.isOnGround && state.isMovingUpFast && !isGliding && state.wasJumpKeyPressed) {
      logInfo("Attempting to equip Elytra - Upward Boost");
      tryEquipElytra(client, true);
    }
  }

  private static void handleSafeLandingDetection(PlayerState state, MinecraftClient client) {
    ModConfig.ElytraActivationSettings activationSettings =
        ElytraAssistant.CONFIG.elytraActivationSettings;
    if (!activationSettings.safeLandingSwapEnabled
        || !hadArmorBeforeFlight
        || safeLandingTriggeredThisFlight
        || state.isOnGround
        || state.isInFluid
        || !isElytraEquipped(client)) {
      return;
    }

    double lookahead = activationSettings.safeLandingDistance;
    double distanceToGround = measureDistanceToGround(state.player, lookahead + 0.5);
    if (ElytraFlightMath.shouldTriggerSafeLandingSwap(
        state.isGliding,
        state.verticalVelocity,
        state.player.fallDistance,
        distanceToGround,
        lookahead)) {
      logInfo("Pre-impact safe landing triggered at ground distance " + distanceToGround);
      tryRestoreOriginalChestplate(client);
      safeLandingTriggeredThisFlight = true;
    }
  }

  private static double measureDistanceToGround(
      ClientPlayerEntity player, double maxCheckDistance) {
    if (player.getEntityWorld() == null) {
      return -1.0;
    }
    Vec3d startPosition = player.getEntityPos();
    Vec3d endPosition = startPosition.subtract(0.0, maxCheckDistance, 0.0);
    BlockHitResult hitResult =
        player
            .getEntityWorld()
            .raycast(
                new RaycastContext(
                    startPosition,
                    endPosition,
                    RaycastContext.ShapeType.COLLIDER,
                    RaycastContext.FluidHandling.NONE,
                    player));
    if (hitResult.getType() != HitResult.Type.BLOCK) {
      return -1.0;
    }
    return startPosition.y - hitResult.getPos().y;
  }

  private static void handleWaterLandingDetection(PlayerState state, MinecraftClient client) {
    if (!ElytraAssistant.CONFIG.elytraActivationSettings.restoreChestplateInWater) {
      return;
    }

    if (!prevTickInFluid && state.isInFluid && hadArmorBeforeFlight && isElytraEquipped(client)) {
      logInfo("Water landing detected. Restoring original chestplate");
      tryRestoreOriginalChestplate(client);
      resetFlightArmorState();
    }
  }

  private static void handleLandingDetection(PlayerState state, MinecraftClient client) {
    if (!prevTickOnGround && state.isOnGround && state.hasBeenInAir) {
      if (hadArmorBeforeFlight) {
        logInfo("Attempting to restore original armor - Land");
        tryRestoreOriginalChestplate(client);
      }
      resetFlightArmorState();
    }

    if (state.isOnGround && !prevTickOnGround) {
      lastJumpTick = 0L;
      safeLandingTriggeredThisFlight = false;
    }
  }

  private static void resetFlightArmorState() {
    originalChestItem = ItemStack.EMPTY;
    hadArmorBeforeFlight = false;
    safeLandingTriggeredThisFlight = false;
  }

  private static boolean hasUsableElytraInInventory(MinecraftClient client) {
    return findBestElytraSlot(client, ElytraFlightMath.BROKEN_ELYTRA_DURABILITY) != -1;
  }

  private static boolean isElytraEquipped(MinecraftClient client) {
    return Optional.ofNullable(client.player)
        .map(player -> isElytra(player.getEquippedStack(EquipmentSlot.CHEST)))
        .orElse(false);
  }

  public static void toggleElytraChestplate(
      MinecraftClient client, boolean shouldAutoActivateElytra) {
    Optional.ofNullable(client.player)
        .ifPresent(
            player -> {
              ItemStack chestItem = player.getEquippedStack(EquipmentSlot.CHEST);
              if (isChestplate(chestItem) || chestItem.isEmpty()) {
                tryEquipElytra(client, shouldAutoActivateElytra);
              } else if (isElytra(chestItem)) {
                tryEquipChestplate(client);
              }
            });
  }

  private static void tryRestoreOriginalChestplate(MinecraftClient client) {
    Optional.ofNullable(client.player)
        .ifPresent(
            player -> {
              ItemStack currentChest = player.getEquippedStack(EquipmentSlot.CHEST);
              if (isChestplate(currentChest)) {
                logInfo("Already wearing a chestplate");
                return;
              }

              if (!originalChestItem.isEmpty()) {
                int originalChestSlot = findExactItemSlot(client, originalChestItem.getItem());
                if (originalChestSlot != -1) {
                  swapItems(client, originalChestSlot);
                  logInfo("Restored original chestplate");
                  return;
                }
              }

              int chestplateSlot = findBestChestplateSlot(client, lastWornChestplate);
              if (chestplateSlot != -1) {
                swapItems(client, chestplateSlot);
                logInfo("Chestplate equipped (fallback)");
              }
            });
  }

  public static boolean isElytra(ItemStack stack) {
    if (stack == null || stack.isEmpty()) {
      return false;
    }
    return stack.getItem() == Items.ELYTRA || stack.contains(DataComponentTypes.GLIDER);
  }

  public static boolean isChestplate(ItemStack stack) {
    if (stack == null || stack.isEmpty() || isElytra(stack)) {
      return false;
    }
    EquippableComponent equippable = stack.get(DataComponentTypes.EQUIPPABLE);
    return equippable != null && equippable.slot() == EquipmentSlot.CHEST;
  }

  public static void tryEquipElytra(MinecraftClient client, boolean shouldActivate) {
    Optional.ofNullable(client.player)
        .ifPresent(
            player -> {
              ItemStack currentChest = player.getEquippedStack(EquipmentSlot.CHEST);
              if (isElytra(currentChest)) {
                return;
              }

              int elytraSlot =
                  findBestElytraSlot(client, ElytraFlightMath.BROKEN_ELYTRA_DURABILITY);
              if (elytraSlot == -1) {
                return;
              }

              if (!currentChest.isEmpty()) {
                originalChestItem = currentChest.copy();
                hadArmorBeforeFlight = isChestplate(currentChest);
              } else {
                originalChestItem = ItemStack.EMPTY;
                hadArmorBeforeFlight = false;
              }
              safeLandingTriggeredThisFlight = false;

              swapItems(client, elytraSlot);
              if (shouldActivate) {
                activateElytra(client);
              }
              logInfo("Elytra equipped and activated");
            });
  }

  public static void tryEquipChestplate(MinecraftClient client) {
    Optional.ofNullable(client.player)
        .ifPresent(
            player -> {
              ItemStack currentChest = player.getEquippedStack(EquipmentSlot.CHEST);
              if (isChestplate(currentChest)) {
                logInfo("Already wearing a chestplate");
                return;
              }

              int chestplateSlot = findBestChestplateSlot(client, lastWornChestplate);
              if (chestplateSlot != -1) {
                swapItems(client, chestplateSlot);
                logInfo("Chestplate equipped");
              }
            });
  }

  private static int findBestElytraSlot(MinecraftClient client, int minimumRemainingDurability) {
    ClientPlayerEntity player = client.player;
    if (player == null) {
      return -1;
    }

    List<ElytraFlightMath.ElytraCandidate> candidates = new ArrayList<>();
    for (int slotIndex = 0; slotIndex < MAIN_INVENTORY_LIMIT; slotIndex++) {
      ItemStack stack = player.getInventory().getStack(slotIndex);
      if (!isElytra(stack)) {
        continue;
      }
      int remainingDurability =
          ElytraFlightMath.remainingDurability(stack.getMaxDamage(), stack.getDamage());
      int unbreakingLevel =
          ElytraInfoTooltip.getUnbreakingLevel(stack, player.getRegistryManager());
      candidates.add(
          new ElytraFlightMath.ElytraCandidate(slotIndex, remainingDurability, unbreakingLevel));
    }

    return ElytraFlightMath.selectBestElytraSlot(candidates, minimumRemainingDurability);
  }

  private static int findBestChestplateSlot(MinecraftClient client, ItemStack preferredChestplate) {
    ClientPlayerEntity player = client.player;
    if (player == null) {
      return -1;
    }

    if (!preferredChestplate.isEmpty()) {
      int preferredSlot = findExactItemSlot(client, preferredChestplate.getItem());
      if (preferredSlot != -1) {
        return preferredSlot;
      }
    }

    for (int slotIndex = 0; slotIndex < MAIN_INVENTORY_LIMIT; slotIndex++) {
      ItemStack stack = player.getInventory().getStack(slotIndex);
      if (isChestplate(stack)) {
        return slotIndex;
      }
    }
    return -1;
  }

  private static int findExactItemSlot(MinecraftClient client, Item item) {
    ClientPlayerEntity player = client.player;
    if (player == null) {
      return -1;
    }

    for (int slotIndex = 0; slotIndex < MAIN_INVENTORY_LIMIT; slotIndex++) {
      if (player.getInventory().getStack(slotIndex).getItem() == item) {
        return slotIndex;
      }
    }
    return -1;
  }

  private static void swapItems(MinecraftClient client, int inventorySlot) {
    if (client.player == null || client.interactionManager == null) {
      logError("Cannot swap items: client state invalid", null);
      return;
    }

    if (inventorySlot < 0 || inventorySlot >= MAIN_INVENTORY_LIMIT) {
      return;
    }

    ClientPlayerEntity player = client.player;
    ClientPlayerInteractionManager manager = client.interactionManager;

    ItemStack slotStack = player.getInventory().getStack(inventorySlot);

    logInfoFormat("Current swap slot: %d Item: %s", inventorySlot, slotStack.getName().getString());

    if (isElytra(slotStack)) {
      lastWornElytra = slotStack.copy();
    } else if (isChestplate(slotStack)) {
      lastWornChestplate = slotStack.copy();
    }

    try {
      int containerSlot = inventoryToContainerSlot(inventorySlot);
      int syncId = player.playerScreenHandler.syncId;

      logInfoFormat(
          "Converting inventory slot %d to container slot %d", inventorySlot, containerSlot);

      manager.clickSlot(syncId, containerSlot, 0, SlotActionType.PICKUP, player);
      manager.clickSlot(syncId, CHESTPLATE_ARMOR_SLOT, 0, SlotActionType.PICKUP, player);
      manager.clickSlot(syncId, containerSlot, 0, SlotActionType.PICKUP, player);

      logInfo("Swapped items in inventory");
    } catch (NullPointerException exception) {
      logError("Error swapping items", exception);
    }
  }

  private static int inventoryToContainerSlot(int inventorySlot) {
    if (inventorySlot >= 0 && inventorySlot < HOTBAR_SIZE) {
      return inventorySlot + HOTBAR_CONTAINER_OFFSET;
    }
    return inventorySlot;
  }

  private static void activateElytra(MinecraftClient client) {
    Optional.ofNullable(client.player)
        .ifPresent(
            player -> {
              try {
                if (client.getNetworkHandler() != null) {
                  client
                      .getNetworkHandler()
                      .sendPacket(
                          new ClientCommandC2SPacket(
                              player, ClientCommandC2SPacket.Mode.START_FALL_FLYING));
                }
              } catch (NullPointerException exception) {
                logError("Error activating Elytra", exception);
              }
            });
  }

  private static void logInfo(String message) {
    if (ElytraAssistant.CONFIG.debugSettings.enableLogs) {
      ElytraAssistant.LOGGER.info(message);
    }
  }

  private static void logInfoFormat(String format, Object... args) {
    if (ElytraAssistant.CONFIG.debugSettings.enableLogs) {
      ElytraAssistant.LOGGER.info(String.format(format, args));
    }
  }

  private static void logError(String message, Exception exception) {
    if (ElytraAssistant.CONFIG.debugSettings.enableLogs) {
      ElytraAssistant.LOGGER.error(message, exception);
    }
  }

  private static void logJumpDebugInfo(PlayerState state) {
    logInfo("===========================");
    logInfo("Jump key pressed. Debug info:");
    logInfo("On ground: " + state.isOnGround);
    logInfo("Previous tick on ground: " + prevTickOnGround);
    logInfo("Air ticks: " + airState.getAirTicks());
    logInfo("Last jump tick: " + lastJumpTick);
    logInfo("Current tick: " + state.currentTick);
    logInfo("Vertical velocity: " + state.verticalVelocity);
    logInfo("Fall distance: " + state.player.fallDistance);
    logInfo("Has been in air: " + state.hasBeenInAir);
    logInfo("Is moving down: " + state.isMovingDown);
    logInfo("Is moving up fast: " + state.isMovingUpFast);
    logInfo("Has fallen enough: " + state.hasFallenEnough);
    logInfo("Is climbing: " + state.isClimbing);
    logInfo("Is in fluid: " + state.isInFluid);
    logInfo("Was recently airborne: " + state.wasRecentlyAirborne);
    logInfo("Is gliding: " + state.isGliding);
    logInfo("Is running: " + state.isRunning);
    logInfo(
        "Current chest item: "
            + state.player.getEquippedStack(EquipmentSlot.CHEST).getItem().toString());
  }

  private static void logMidAirActivationAttempt(PlayerState state) {
    if (state.isInMidAirBalance) {
      logInfo("Attempting to equip Elytra - Mid-air Balance");
    } else if (state.isMovingDown) {
      logInfo("Attempting to equip Elytra - Mid-air Falling");
    } else {
      logInfo("Attempting to equip Elytra - Mid-air Rising");
    }
  }

  private static class PlayerState {
    final ClientPlayerEntity player;
    final MinecraftClient client;
    final long currentTick;
    final double verticalVelocity;
    final boolean wasJumpKeyPressed;
    final boolean wasRecentlyAirborne;
    final boolean isOnGround;
    final boolean isInFluid;
    final boolean isClimbing;
    final boolean isRunning;
    final boolean isGliding;
    final boolean hasBeenInAir;
    final boolean hasFallenEnough;
    final boolean isInMidAirBalance;
    final boolean isMovingDown;
    final boolean isMovingUp;
    final boolean isMovingUpFast;

    PlayerState(MinecraftClient client) {
      this.client = client;
      this.player = client.player;

      if (player == null) {
        throw new IllegalStateException("Player is null");
      }

      if (client.world == null) {
        throw new IllegalStateException("World is null");
      }

      final double verticalVelocityThreshold =
          ElytraAssistant.CONFIG.sensitivityTweaks.verticalVelocityThreshold / 1000.0;
      final double minFallDistance =
          ElytraAssistant.CONFIG.sensitivityTweaks.minFallDistance / 1000.0;

      final Vec3d velocity = player.getVelocity();
      final double verticalVel = velocity.y;
      final double horizontalLength = velocity.horizontalLength();

      this.currentTick = client.world.getTime();
      this.verticalVelocity = verticalVel;
      this.wasJumpKeyPressed = client.options.jumpKey.isPressed();
      this.wasRecentlyAirborne = airState.wasRecentlyAirborne();
      this.isOnGround = player.isOnGround();
      this.isInFluid =
          player.isInFluid() || player.isTouchingWater() || player.isSubmergedInWater();
      this.isClimbing = player.isClimbing();
      this.isRunning = player.isSprinting() && horizontalLength > RUNNING_VELOCITY_THRESHOLD;
      this.hasBeenInAir = airState.hasBeenInAir();
      this.isInMidAirBalance = Math.abs(verticalVel) <= verticalVelocityThreshold;
      this.isMovingDown = verticalVel < -verticalVelocityThreshold;
      this.isMovingUp = verticalVel > verticalVelocityThreshold;
      this.isMovingUpFast = verticalVel > Math.min(verticalVelocityThreshold * 5, 1.0);
      this.hasFallenEnough = player.fallDistance > minFallDistance;
      this.isGliding = player.isGliding();
    }
  }

  private static class AirState {
    private int airTicks = 0;
    private int airTime = 0;
    private boolean wasInAir = false;

    public void update(PlayerState state, boolean hasElytraAvailable) {
      if (!state.isOnGround) {
        airTicks++;
        airTime++;
        wasInAir = true;
      } else {
        airTicks = 0;
        if (hasElytraAvailable
            && wasInAir
            && airTime > ElytraAssistant.CONFIG.sensitivityTweaks.airTicksThreshold) {
          if (hadArmorBeforeFlight && isElytraEquipped(state.client)) {
            logInfo("Landing detected. Attempting to equip Chestplate");
            tryRestoreOriginalChestplate(state.client);
          }
          wasInAir = false;
          airTime = 0;
          resetFlightArmorState();
        }
      }

      if (state.isInFluid) {
        airTicks = 0;
      }
    }

    public int getAirTicks() {
      return airTicks;
    }

    public boolean hasBeenInAir() {
      return airTicks > ElytraAssistant.CONFIG.sensitivityTweaks.airTicksThreshold;
    }

    public boolean wasRecentlyAirborne() {
      return airTicks < RECENTLY_AIRBORNE_THRESHOLD;
    }
  }

  private static class CachedPlayerState {
    private long lastUpdateTick = -1L;
    private PlayerState cachedState;

    public PlayerState get(MinecraftClient client) {
      if (client.world == null || client.player == null) {
        return null;
      }

      long currentTick = client.world.getTime();
      if (lastUpdateTick != currentTick || cachedState == null) {
        try {
          cachedState = new PlayerState(client);
          lastUpdateTick = currentTick;
        } catch (IllegalStateException exception) {
          return null;
        }
      }
      return cachedState;
    }
  }
}
