package zip.nebula.client.feature.glacialcave;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.core.PickaxeAbilityManager;
import zip.nebula.client.module.mining.GlacialCaveModule;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class FrozenTreasureMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final FrozenTreasureMacroFeature INSTANCE = new FrozenTreasureMacroFeature();

   public enum MacroState {
      IDLE("Idle"),
      SCANNING("Scanning"),
      PATHFINDING("Pathfinding"),
      AIMING("Aiming"),
      MINING("Mining"),
      COOLDOWN_RECOVERY("Recovering");

      public final String displayName;

      MacroState(String displayName) {
         this.displayName = displayName;
      }
   }

   public static final SettingCategory MAIN_CATEGORY = ConfigManager.getOrCreateCategoryWithDefaults(
      INSTANCE.getParentModule().getConfigManager(),
      INSTANCE.getMacroName(),
      null,
      2,
      null
   );

   public static final KeybindSetting TOGGLE_KEYBIND = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputController.INSTANCE.getKeyFromCode(-1),
      "Toggle Frozen Treasure Macro",
      "Assign a keybind to toggle the Glacial Cave Frozen Treasure Macro.",
      ((kotlin.jvm.functions.Function1) pressed -> FrozenTreasureMacroFeature.handleToggleKey(((java.lang.Boolean) pressed).booleanValue())),
      null,
      null,
      48,
      null
   );

   public static final ToggleSetting SHOW_HUD_SETTING = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Show Stats HUD",
      "Display the Frozen Treasure Stats HUD panel while the macro is active.",
      null,
      null,
      24,
      null
   );

   public static final ToggleSetting AUTO_SELECT_PICKAXE_SETTING = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Auto Select Pickaxe",
      "Automatically equip the best drill, gauntlet, or pickaxe from your hotbar.",
      null,
      null,
      24,
      null
   );

   public static final SliderSetting SEARCH_RADIUS_SETTING = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      48,
      "Search Radius",
      "Maximum distance (in blocks) to scan for Frozen Treasures.",
      12,
      80,
      0,
      null,
      null,
      null,
      448,
      null
   );

   public static final SliderSetting MINE_REACH_SETTING = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      4.4,
      "Mine Reach",
      "Maximum reach distance to mine a Frozen Treasure ice block.",
      3.5,
      4.8,
      1,
      null,
      null,
      null,
      448,
      null
   );

   public static final SliderSetting ROTATION_SPEED_SETTING = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      1.0,
      "Rotation Speed Multiplier",
      "Duration multiplier for smooth humanized aim (lower is faster).",
      0.3,
      2.5,
      1,
      null,
      null,
      null,
      448,
      null
   );

   public static final ToggleSetting BREAK_BLOCKING_ICE_SETTING = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Break Blocking Ice",
      "Automatically tunnel through 1-2 blocking ice layers when treasure is buried inside ice.",
      null,
      null,
      24,
      null
   );

   public static final ToggleSetting PATHFIND_TO_TREASURES_SETTING = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Pathfind To Treasures",
      "Automatically walk to nearby Frozen Treasures when none are within mine reach.",
      null,
      null,
      24,
      null
   );

   public static final ToggleSetting USE_PICKAXE_ABILITY_SETTING = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Use Pickaxe Ability",
      "Right-click when your pickaxe ability is available while mining.",
      null,
      null,
      24,
      null
   );

   public static final ToggleSetting ONLY_IN_GLACIAL_CAVE_SETTING = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Only in Glacial Cave",
      "Only scan and mine while in Jerry's Workshop / Glacial Cave.",
      null,
      null,
      24,
      null
   );

   public static final SliderSetting MINE_TIMEOUT_SETTING = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      4.5,
      "Mine Timeout (s)",
      "Maximum seconds spent mining a single ice block before moving on.",
      2.0,
      10.0,
      1,
      null,
      null,
      null,
      448,
      null
   );

   public static final SliderSetting WALK_TIMEOUT_SETTING = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      10.0,
      "Walk Timeout (s)",
      "Maximum seconds spent pathfinding to a treasure before skipping it.",
      4.0,
      20.0,
      1,
      null,
      null,
      null,
      448,
      null
   );

   public static final MacroTravelSettings TRAVEL_SETTINGS = new MacroTravelSettings(INSTANCE);

   public static final List HUD_ELEMENTS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE,
         "Frozen Treasure Stats",
         null,
         ((kotlin.jvm.functions.Function0) FrozenTreasureMacroFeature::isShowHudEnabledStatic),
         null,
         FrozenTreasureHud.INSTANCE.getComposableLambda(),
         10,
         null
      )
   );

   private static final long COOLDOWN_AFTER_MINE_MS = 1_500L;
   private static final long COOLDOWN_ON_SKIP_MS = 6_000L;
   private static final long COOLDOWN_ON_UNREACHABLE_MS = 8_000L;
   private static final long AIM_TIMEOUT_MS = 1_800L;
   private static final long PICKAXE_ABILITY_THROTTLE_MS = 2_500L;

   private final ConcurrentHashMap<BlockPos, Long> blockCooldowns = new ConcurrentHashMap<>();
   private final ConcurrentHashMap<BlockPos, Long> standSpotCooldowns = new ConcurrentHashMap<>();
   private volatile List<FrozenTreasureScanner.FrozenTreasureTarget> cachedTargets = Collections.emptyList();
   private volatile long lastScanMs = 0L;
   private volatile MacroState state = MacroState.IDLE;
   private volatile FrozenTreasureScanner.FrozenTreasureTarget activeTarget = null;
   private volatile BlockPos activeBlockToMine = null;
   private volatile BlockPos activeStandPos = null;
   private volatile RotationHandle rotationHandle = null;
   private volatile long stateEnteredMs = 0L;
   private volatile int recoveryTicksRemaining = 0;
   private volatile int tickCounter = 0;
   private volatile boolean pathingArrived = false;
   private volatile boolean pathingFailed = false;
   private volatile long lastAbilityClickMs = 0L;

   public FrozenTreasureMacroFeature() {
      super(
         "Frozen Treasure Macro",
         GlacialCaveModule.INSTANCE,
         "Detects and mines Frozen Treasure ice blocks in the Glacial Cave.",
         0L,
         8,
         null
      );
   }

   public static Unit handleToggleKey(boolean pressed) {
      if (pressed) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }
      return Unit.INSTANCE;
   }

   public static boolean isShowHudEnabledStatic() {
      return INSTANCE.isShowHudEnabled();
   }

   public boolean isShowHudEnabled() {
      return Boolean.TRUE.equals(SHOW_HUD_SETTING.getValue());
   }

   public boolean isAutoSelectPickaxe() {
      return Boolean.TRUE.equals(AUTO_SELECT_PICKAXE_SETTING.getValue());
   }

   public double getSearchRadius() {
      return ((Number) SEARCH_RADIUS_SETTING.getValue()).doubleValue();
   }

   public double getMineReach() {
      return ((Number) MINE_REACH_SETTING.getValue()).doubleValue();
   }

   public double getRotationSpeedMultiplier() {
      return ((Number) ROTATION_SPEED_SETTING.getValue()).doubleValue();
   }

   public boolean isBreakBlockingIce() {
      return Boolean.TRUE.equals(BREAK_BLOCKING_ICE_SETTING.getValue());
   }

   public boolean isPathfindToTreasures() {
      return Boolean.TRUE.equals(PATHFIND_TO_TREASURES_SETTING.getValue());
   }

   public boolean isUsePickaxeAbility() {
      return Boolean.TRUE.equals(USE_PICKAXE_ABILITY_SETTING.getValue());
   }

   public boolean isOnlyInGlacialCave() {
      return Boolean.TRUE.equals(ONLY_IN_GLACIAL_CAVE_SETTING.getValue());
   }

   public long getMineTimeoutMs() {
      return (long) (((Number) MINE_TIMEOUT_SETTING.getValue()).doubleValue() * 1000.0);
   }

   public long getWalkTimeoutMs() {
      return (long) (((Number) WALK_TIMEOUT_SETTING.getValue()).doubleValue() * 1000.0);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return MAIN_CATEGORY;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return TOGGLE_KEYBIND;
   }

   @Override
   public List getFeatureSettings() {
      return HUD_ELEMENTS;
   }

   @Override
   public MacroTravelSettings getTravelConfig() {
      return TRAVEL_SETTINGS;
   }

   @Override
   public boolean onEnable() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      ClientLevel level = MinecraftAccessor.getLevel();
      if (player == null || level == null) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Cannot enable: join a world first.");
         return false;
      }
      if (this.isOnlyInGlacialCave() && !FrozenTreasureScanner.isInGlacialCave()) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Not in Glacial Cave (disable 'Only in Glacial Cave' to override).");
         return false;
      }
      this.blockCooldowns.clear();
      this.standSpotCooldowns.clear();
      this.clearActiveTargetAndControls();
      this.tickCounter = 0;
      FrozenTreasureLootTracker.INSTANCE.markSessionActive();
      this.transitionState(MacroState.SCANNING);
      return true;
   }

   @Override
   public void onDisable() {
      this.clearActiveTargetAndControls();
      this.transitionState(MacroState.IDLE);
   }

   @Override
   public void onFullPause() {
      this.clearActiveTargetAndControls();
      super.onFullPause();
   }

   @Override
   public void onSchedulerBreakStart() {
      this.clearActiveTargetAndControls();
   }

   public void onMountJerryCrack() {
      this.blockCooldowns.clear();
      this.standSpotCooldowns.clear();
      this.lastScanMs = 0L;
      if (this.state == MacroState.COOLDOWN_RECOVERY) {
         this.recoveryTicksRemaining = 0;
         this.transitionState(MacroState.SCANNING);
      }
   }

   public MacroState getActiveState() {
      return this.state;
   }

   public String getActiveStateLabel() {
      return this.state.displayName;
   }

   public FrozenTreasureScanner.FrozenTreasureTarget getActiveTarget() {
      return this.activeTarget;
   }

   public BlockPos getActiveBlockToMine() {
      return this.activeBlockToMine;
   }

   public List<FrozenTreasureScanner.FrozenTreasureTarget> getCachedTargets() {
      return this.cachedTargets;
   }

   public long getLastScanMs() {
      return this.lastScanMs;
   }

   public int getDetectedNearbyCount() {
      return this.cachedTargets.size();
   }

   public String getHudStatusText() {
      FrozenTreasureScanner.FrozenTreasureTarget target = this.activeTarget;
      switch (this.state) {
         case MINING:
            if (target != null) {
               return String.format(Locale.ROOT, "Mining %s (%.1fm)", target.itemHint, target.getDistance());
            }
            return "Mining Frozen Treasure";
         case AIMING:
            if (target != null) {
               return String.format(Locale.ROOT, "Aiming at %s (%.1fm)", target.itemHint, target.getDistance());
            }
            return "Aiming at treasure";
         case PATHFINDING:
            if (target != null) {
               return String.format(Locale.ROOT, "Walking to treasure (%.1fm)", target.getDistance());
            }
            return "Pathfinding to treasure";
         case COOLDOWN_RECOVERY:
            return "Acquiring next treasure";
         case SCANNING:
            return this.cachedTargets.isEmpty() ? "Scanning Glacial Cave..." : "Selecting next treasure";
         default:
            return "Idle";
      }
   }

   @Subscribe
   public final void onWorldChange(WorldChangeEvent event) {
      this.blockCooldowns.clear();
      this.standSpotCooldowns.clear();
      this.cachedTargets = Collections.emptyList();
      this.lastScanMs = 0L;
      this.clearActiveTargetAndControls();
      if (this.state != MacroState.IDLE) {
         this.transitionState(MacroState.SCANNING);
      }
   }

   @Subscribe
   public final void onClientTick(ClientTickEvent.Start event) {
      if (this.state == MacroState.IDLE || this.isPausedOrTravelling()) {
         return;
      }

      Minecraft mc = MinecraftAccessor.getInstance();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      ClientLevel level = MinecraftAccessor.getLevel();
      if (mc == null || player == null || level == null) {
         this.clearActiveTargetAndControls();
         return;
      }

      if (mc.gui.screen() != null) {
         this.releaseAttackKey(mc);
         return;
      }

      if (this.isOnlyInGlacialCave() && !FrozenTreasureScanner.isInGlacialCave()) {
         this.clearActiveTargetAndControls();
         this.cachedTargets = Collections.emptyList();
         this.transitionState(MacroState.SCANNING);
         return;
      }

      this.tickCounter++;
      long now = System.currentTimeMillis();
      this.pruneExpiredCooldowns(now);

      if (this.state == MacroState.SCANNING || this.tickCounter % 4 == 0 || now - this.lastScanMs >= 250L) {
         this.cachedTargets = FrozenTreasureScanner.scan(this.getSearchRadius());
         this.lastScanMs = now;
      }

      if (this.isAutoSelectPickaxe() && this.state != MacroState.PATHFINDING) {
         this.ensurePickaxeEquipped(player);
      }

      switch (this.state) {
         case SCANNING -> this.tickScanning(level, player, now);
         case PATHFINDING -> this.tickPathfinding(mc, level, player, now);
         case AIMING -> this.tickAiming(mc, level, player, now);
         case MINING -> this.tickMining(mc, level, player, now);
         case COOLDOWN_RECOVERY -> this.tickRecovery();
         default -> {
         }
      }
   }

   private void tickScanning(ClientLevel level, LocalPlayer player, long now) {
      double mineReach = this.getMineReach();
      boolean breakBlocking = this.isBreakBlockingIce();
      Vec3 eyePos = player.getEyePosition();

      // 1. Prioritize any valid Frozen Treasure already within mine reach (zero unnecessary walking).
      FrozenTreasureScanner.FrozenTreasureTarget inReachTarget = null;
      BlockPos inReachBlock = null;
      double bestInReachScore = Double.MAX_VALUE;

      for (FrozenTreasureScanner.FrozenTreasureTarget candidate : this.cachedTargets) {
         if (this.isOnCooldown(candidate.blockPos, now)) {
            continue;
         }
         if (!FrozenTreasureScanner.isTargetStillValid(level, candidate)) {
            continue;
         }

         BlockPos blockToMine = resolveMineableBlockInReach(level, player, eyePos, candidate, mineReach, breakBlocking);
         if (blockToMine != null) {
            double score = eyePos.distanceToSqr(Vec3.atCenterOf(blockToMine)) + (blockToMine.equals(candidate.blockPos) ? 0.0 : 4.0);
            if (score < bestInReachScore) {
               bestInReachScore = score;
               inReachTarget = candidate;
               inReachBlock = blockToMine;
            }
         }
      }

      if (inReachTarget != null && inReachBlock != null) {
         this.activeTarget = inReachTarget;
         this.activeBlockToMine = inReachBlock;
         this.activeStandPos = null;
         this.startAimingAt(inReachBlock);
         this.transitionState(MacroState.AIMING);
         return;
      }

      // 2. Otherwise pathfind to the best reachable Frozen Treasure (favoring nearby floor-level targets).
      if (!this.isPathfindToTreasures()) {
         return;
      }

      FrozenTreasureScanner.FrozenTreasureTarget bestPathTarget = null;
      BlockPos bestStandPos = null;
      double bestPathScore = Double.MAX_VALUE;
      Vec3 playerPos = player.position();

      for (FrozenTreasureScanner.FrozenTreasureTarget candidate : this.cachedTargets) {
         if (this.isOnCooldown(candidate.blockPos, now)) {
            continue;
         }
         if (!FrozenTreasureScanner.isTargetStillValid(level, candidate)) {
            continue;
         }

         BlockPos standPos = FrozenTreasureScanner.findStandPosition(level, player, candidate.blockPos, mineReach, breakBlocking);
         if (standPos == null || this.isStandSpotOnCooldown(standPos, now)) {
            this.putOnCooldown(candidate.blockPos, COOLDOWN_ON_UNREACHABLE_MS, now);
            continue;
         }

         double dx = standPos.getX() + 0.5 - playerPos.x;
         double dz = standPos.getZ() + 0.5 - playerPos.z;
         double dy = Math.abs(standPos.getY() - playerPos.y);
         double score = Math.hypot(dx, dz) + dy * 2.5 + (candidate.exposed ? 0.0 : 3.0);
         if (score < bestPathScore) {
            bestPathScore = score;
            bestPathTarget = candidate;
            bestStandPos = standPos;
         }
      }

      if (bestPathTarget != null && bestStandPos != null) {
         this.activeTarget = bestPathTarget;
         this.activeBlockToMine = bestPathTarget.blockPos;
         this.activeStandPos = bestStandPos;
         this.pathingArrived = false;
         this.pathingFailed = false;
         this.startPathfindingTo(bestStandPos, bestPathTarget.blockPos);
         this.transitionState(MacroState.PATHFINDING);
      }
   }

   private void tickPathfinding(Minecraft mc, ClientLevel level, LocalPlayer player, long now) {
      FrozenTreasureScanner.FrozenTreasureTarget target = this.activeTarget;
      if (target == null || !FrozenTreasureScanner.isTargetStillValid(level, target)) {
         this.stopPathfinding();
         this.activeTarget = null;
         this.activeBlockToMine = null;
         this.activeStandPos = null;
         this.transitionState(MacroState.SCANNING);
         return;
      }

      double mineReach = this.getMineReach();
      boolean breakBlocking = this.isBreakBlockingIce();
      Vec3 eyePos = player.getEyePosition();

      // If our target (or any valid treasure we walk past) is now within reach, switch straight to aiming.
      BlockPos mineableNow = resolveMineableBlockInReach(level, player, eyePos, target, mineReach - 0.1, breakBlocking);
      if (mineableNow != null) {
         this.stopPathfinding();
         this.activeBlockToMine = mineableNow;
         this.activeStandPos = null;
         this.startAimingAt(mineableNow);
         this.transitionState(MacroState.AIMING);
         return;
      }

      if (this.pathingArrived) {
         this.stopPathfinding();
         BlockPos refreshedBlock = resolveMineableBlockInReach(level, player, eyePos, target, mineReach, breakBlocking);
         if (refreshedBlock != null) {
            this.activeBlockToMine = refreshedBlock;
            this.activeStandPos = null;
            this.startAimingAt(refreshedBlock);
            this.transitionState(MacroState.AIMING);
         } else {
            this.putOnCooldown(target.blockPos, COOLDOWN_ON_UNREACHABLE_MS, now);
            if (this.activeStandPos != null) {
               this.standSpotCooldowns.put(this.activeStandPos.immutable(), now + COOLDOWN_ON_UNREACHABLE_MS);
            }
            this.activeTarget = null;
            this.activeBlockToMine = null;
            this.activeStandPos = null;
            this.transitionState(MacroState.SCANNING);
         }
         return;
      }

      boolean timedOut = now - this.stateEnteredMs > this.getWalkTimeoutMs();
      boolean engineIdle = !PathfindingEngine.INSTANCE.hasPathfindingEngine()
         && !PathfindingEngine.INSTANCE.shouldPathfindingEngineDirect()
         && !PathfindingEngine.INSTANCE.shouldPathfindingEngineFast();
      boolean stoppedEarly = now - this.stateEnteredMs > 1_250L && engineIdle;
      if (this.pathingFailed || timedOut || stoppedEarly) {
         this.stopPathfinding();
         this.putOnCooldown(target.blockPos, COOLDOWN_ON_UNREACHABLE_MS, now);
         if (this.activeStandPos != null) {
            this.standSpotCooldowns.put(this.activeStandPos.immutable(), now + COOLDOWN_ON_UNREACHABLE_MS);
         }
         this.activeTarget = null;
         this.activeBlockToMine = null;
         this.activeStandPos = null;
         this.transitionState(MacroState.SCANNING);
      }
   }

   private void tickAiming(Minecraft mc, ClientLevel level, LocalPlayer player, long now) {
      FrozenTreasureScanner.FrozenTreasureTarget target = this.activeTarget;
      BlockPos mineBlock = this.activeBlockToMine;
      if (target == null || mineBlock == null
         || !FrozenTreasureScanner.isTargetStillValid(level, target)
         || !FrozenTreasureScanner.isTreasureIce(level.getBlockState(mineBlock))) {
         this.cancelRotation();
         this.activeTarget = null;
         this.activeBlockToMine = null;
         this.transitionState(MacroState.SCANNING);
         return;
      }

      double maxReach = this.getMineReach() + 0.25;
      if (player.getEyePosition().distanceToSqr(Vec3.atCenterOf(mineBlock)) > maxReach * maxReach) {
         this.cancelRotation();
         this.transitionState(MacroState.SCANNING);
         return;
      }

      if (this.rotationHandle == null || !this.rotationHandle.isStateSecondary()) {
         this.startAimingAt(mineBlock);
      }

      boolean crosshairOnBlock = isCrosshairOnBlock(mc, mineBlock);
      boolean settled = this.rotationHandle != null && this.rotationHandle.isState();
      if (crosshairOnBlock || (settled && now - this.stateEnteredMs >= 120L)) {
         InputController.INSTANCE.pressKey(mc.options.keyAttack);
         this.transitionState(MacroState.MINING);
         return;
      }

      if (now - this.stateEnteredMs > AIM_TIMEOUT_MS) {
         this.cancelRotation();
         this.putOnCooldown(target.blockPos, COOLDOWN_ON_SKIP_MS, now);
         this.activeTarget = null;
         this.activeBlockToMine = null;
         this.transitionState(MacroState.SCANNING);
      }
   }

   private void tickMining(Minecraft mc, ClientLevel level, LocalPlayer player, long now) {
      FrozenTreasureScanner.FrozenTreasureTarget target = this.activeTarget;
      BlockPos mineBlock = this.activeBlockToMine;
      if (target == null || mineBlock == null) {
         this.releaseAttackKey(mc);
         this.cancelRotation();
         this.transitionState(MacroState.SCANNING);
         return;
      }

      boolean targetStillValid = FrozenTreasureScanner.isTargetStillValid(level, target);
      boolean mineBlockStillIce = FrozenTreasureScanner.isTreasureIce(level.getBlockState(mineBlock));

      if (!targetStillValid) {
         // Treasure collected or broken by someone else!
         this.releaseAttackKey(mc);
         this.cancelRotation();
         this.putOnCooldown(target.blockPos, COOLDOWN_AFTER_MINE_MS, now);
         this.activeTarget = null;
         this.activeBlockToMine = null;
         this.recoveryTicksRemaining = 2;
         this.transitionState(MacroState.COOLDOWN_RECOVERY);
         return;
      }

      if (!mineBlockStillIce) {
         // We broke a blocking ice layer while tunneling; re-evaluate the same treasure immediately!
         this.releaseAttackKey(mc);
         this.cancelRotation();
         BlockPos nextBlock = resolveMineableBlockInReach(
            level,
            player,
            player.getEyePosition(),
            target,
            this.getMineReach(),
            this.isBreakBlockingIce()
         );
         if (nextBlock != null) {
            this.activeBlockToMine = nextBlock;
            this.startAimingAt(nextBlock);
            this.transitionState(MacroState.AIMING);
         } else {
            this.activeTarget = null;
            this.activeBlockToMine = null;
            this.transitionState(MacroState.SCANNING);
         }
         return;
      }

      double maxReach = this.getMineReach() + 0.3;
      if (player.getEyePosition().distanceToSqr(Vec3.atCenterOf(mineBlock)) > maxReach * maxReach) {
         this.releaseAttackKey(mc);
         this.cancelRotation();
         this.transitionState(MacroState.SCANNING);
         return;
      }

      if (now - this.stateEnteredMs > this.getMineTimeoutMs()) {
         this.releaseAttackKey(mc);
         this.cancelRotation();
         this.putOnCooldown(target.blockPos, COOLDOWN_ON_SKIP_MS, now);
         this.activeTarget = null;
         this.activeBlockToMine = null;
         this.recoveryTicksRemaining = 2;
         this.transitionState(MacroState.COOLDOWN_RECOVERY);
         return;
      }

      // Keep holding attack cleanly while aimed at the ice block.
      InputController.INSTANCE.pressKey(mc.options.keyAttack);

      // Optional pickaxe ability right-click when available.
      if (this.isUsePickaxeAbility()
         && now - this.lastAbilityClickMs >= PICKAXE_ABILITY_THROTTLE_MS
         && !PickaxeAbilityManager.INSTANCE.isStateSecondary()) {
         this.lastAbilityClickMs = now;
         InputController.INSTANCE.rightClick();
      }
   }

   private void tickRecovery() {
      if (this.recoveryTicksRemaining > 0) {
         this.recoveryTicksRemaining--;
         return;
      }
      this.transitionState(MacroState.SCANNING);
   }

   private BlockPos resolveMineableBlockInReach(
      ClientLevel level,
      LocalPlayer player,
      Vec3 eyePos,
      FrozenTreasureScanner.FrozenTreasureTarget target,
      double mineReach,
      boolean breakBlockingIce
   ) {
      double reachSq = mineReach * mineReach;
      if (eyePos.distanceToSqr(Vec3.atCenterOf(target.blockPos)) > reachSq) {
         return null;
      }

      FrozenTreasureScanner.OcclusionResult occ = FrozenTreasureScanner.inspectOcclusion(level, player, eyePos, target.blockPos);
      if (occ.exposed) {
         return target.blockPos;
      }
      if (breakBlockingIce
         && occ.firstBlockingIce != null
         && occ.blockingLayers <= 2
         && FrozenTreasureScanner.isTreasureIce(level.getBlockState(occ.firstBlockingIce))
         && eyePos.distanceToSqr(Vec3.atCenterOf(occ.firstBlockingIce)) <= reachSq) {
         return occ.firstBlockingIce;
      }
      return null;
   }

   private void startPathfindingTo(BlockPos standPos, BlockPos treasurePos) {
      this.stopPathfinding();
      try {
         Vec3 targetCenter = WorldUtils.centerOf(treasurePos);
         Runnable onArrive = () -> {
            this.pathingArrived = true;
         };
         kotlin.jvm.functions.Function1 onFail = reason -> {
            this.pathingFailed = true;
            return Unit.INSTANCE;
         };
         PathfindingEngine.Settings baseSettings = new PathfindingEngine.Settings(onArrive, onFail, 1.0, targetCenter);
         PathfindingEngine.Settings settings = PathfindingEngine.Settings.copyWithDefaults(
            baseSettings,
            null,
            null,
            null,
            0.0,
            null,
            null,
            0.0,
            false,
            0L,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            false,
            65535,
            null
         );
         PathfindingEngine.INSTANCE.handlePathOptions(SpatialTargetFactory.fromBlockPos(standPos), this.getTravelConfig(), settings);
      } catch (Throwable t) {
         this.pathingFailed = true;
      }
   }

   private void stopPathfinding() {
      try {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      } catch (Throwable ignored) {
      }
      MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
   }

   private void startAimingAt(BlockPos pos) {
      this.cancelRotation();
      double reach = this.getMineReach();
      double speedMod = Math.max(0.3, Math.min(2.5, this.getRotationSpeedMultiplier()));
      this.rotationHandle = RotationController.invokeWithDefaults(
         RotationController.INSTANCE,
         new BlockAim(pos, null, reach, null, false, false, 58, null),
         new AimSettings(speedMod, true, true, null, null, null, 56, null),
         false,
         4,
         null
      );
   }

   private void cancelRotation() {
      RotationHandle handle = this.rotationHandle;
      this.rotationHandle = null;
      if (handle != null) {
         try {
            handle.processTarget();
         } catch (Throwable ignored) {
         }
      }
   }

   private void clearActiveTargetAndControls() {
      Minecraft mc = MinecraftAccessor.getInstance();
      if (mc != null) {
         this.releaseAttackKey(mc);
      }
      InputController.INSTANCE.releaseAllInputs();
      this.stopPathfinding();
      this.cancelRotation();
      this.activeTarget = null;
      this.activeBlockToMine = null;
      this.activeStandPos = null;
      this.pathingArrived = false;
      this.pathingFailed = false;
   }

   private void releaseAttackKey(Minecraft mc) {
      if (mc != null && mc.options != null) {
         InputController.INSTANCE.releaseKey(mc.options.keyAttack);
      }
   }

   private void transitionState(MacroState nextState) {
      this.state = nextState;
      this.stateEnteredMs = System.currentTimeMillis();
   }

   private boolean isOnCooldown(BlockPos pos, long now) {
      Long expiresAt = this.blockCooldowns.get(pos);
      return expiresAt != null && expiresAt > now;
   }

   private void putOnCooldown(BlockPos pos, long durationMs, long now) {
      if (pos != null) {
         this.blockCooldowns.put(pos.immutable(), now + durationMs);
      }
   }

   private boolean isStandSpotOnCooldown(BlockPos pos, long now) {
      Long expiresAt = this.standSpotCooldowns.get(pos);
      return expiresAt != null && expiresAt > now;
   }

   private void pruneExpiredCooldowns(long now) {
      if (!this.blockCooldowns.isEmpty()) {
         this.blockCooldowns.entrySet().removeIf(entry -> entry.getValue() <= now);
      }
      if (!this.standSpotCooldowns.isEmpty()) {
         this.standSpotCooldowns.entrySet().removeIf(entry -> entry.getValue() <= now);
      }
   }

   private static boolean isCrosshairOnBlock(Minecraft mc, BlockPos targetPos) {
      HitResult hit = mc.hitResult;
      return hit instanceof BlockHitResult bhr && targetPos.equals(bhr.getBlockPos());
   }

   private void ensurePickaxeEquipped(LocalPlayer player) {
      int bestSlot = findBestPickaxeSlot(player);
      if (bestSlot < 0) {
         return;
      }
      if (player.getInventory().getSelectedSlot() != bestSlot) {
         HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, bestSlot, false, null, 6, null);
      }
   }

   public static int findBestPickaxeSlot(LocalPlayer player) {
      if (player == null) {
         return -1;
      }
      int bestSlot = -1;
      int bestPriority = -1;
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = player.getInventory().getItem(slot);
         int priority = scoreMiningTool(stack);
         if (priority > bestPriority) {
            bestPriority = priority;
            bestSlot = slot;
         }
      }
      return bestSlot;
   }

   private static int scoreMiningTool(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return -1;
      }
      String name = FrozenTreasureScanner.stripFormatting(stack.getHoverName().getString()).toLowerCase(Locale.ROOT);
      if (name.contains("divan's drill") || name.contains("divan")) {
         return 100;
      }
      if (name.contains("drill")) {
         return 90;
      }
      if (name.contains("gemstone gauntlet") || name.contains("gauntlet")) {
         return 80;
      }
      if (name.contains("pickonimbus") || name.contains("titanium pickaxe") || name.contains("mithril pickaxe")) {
         return 70;
      }
      if (name.contains("pickaxe") || name.contains("stonk")) {
         return 60;
      }
      if (stack.is(ItemTags.PICKAXES)) {
         return 50;
      }
      return -1;
   }
}
