package zip.nebula.client.feature.rift;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.InventoryEvents.AutoItemUseEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafter;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.vein.solver.VeinContestTracker;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.CraftingIngredient;
import zip.nebula.client.skyblock.item.CraftingRecipe;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.Direction;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftStorageDepositTask;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.feature.rift.snake.TimiteHudOverlay;
public final class TimiteMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final TimiteMacroFeature INSTANCE = new TimiteMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleTimiteMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Timite Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> TimiteMacroFeature.handleTimiteMacro(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final AreaRequirement theMountaintop = new AreaRequirement("The Mountaintop", ((kotlin.jvm.functions.Function0) () -> TimiteMacroFeature.canTimiteMacroFeature((TimiteMacroFeature)(INSTANCE))));
   public static final DropdownSetting modeDelegate;
   public static final DropdownSetting agingTypeDelegate;
   public static final SliderSetting maxChainSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      6,
      "Max Aging Chain Size",
      "Maximum amount of connected blocks to age before mining them.",
      1,
      12,
      0,
      null,
      ((kotlin.jvm.functions.Function0) TimiteMacroFeature::shouldTimiteMacroNow),
      null,
      320,
      null
   );
   public static final ToggleSetting renderAgingChainSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Render Aging Chain", null, ((kotlin.jvm.functions.Function0) TimiteMacroFeature::shouldTimiteMacro), null, 20, null
   );
   public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.7, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null, null, null, 452, null
   );
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Timite Stats", null, ((kotlin.jvm.functions.Function0) TimiteMacroFeature::shouldTimiteMacroFast), null, TimiteMacroFeature.TimiteHudSingletons.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final MacroStatsTracker.NamedEntry youngiteStat = INSTANCE.getSessionStats().getText("Youngite");
   public static final MacroStatsTracker.NamedEntry timiteStat = INSTANCE.getSessionStats().getText("Timite");
   public static final MacroStatsTracker.NamedEntry obsoliteStat = INSTANCE.getSessionStats().getText("Obsolite");
   public static final MacroStatsTracker.NamedEntry highliteStat = INSTANCE.getSessionStats().getText("Highlite");
   public static final MacroStatsTracker.NamedEntry discriteStat = INSTANCE.getSessionStats().getText("Discrite");
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) TimiteMacroFeature::collectItems));
   public static TimiteMacroFeature.MacroState macroState = TimiteMacroFeature.MacroState.Start;
   public static TimiteMacroFeature.Vein vein;
   public static BlockPos targetPos;
   public static BlockPos activeTargetPos;
   public static RotationHandle rotationHandle;
   public static final List ACTIVE_ITEMS = new ArrayList();
   public static int counter;
   public static int selectedIndex = -1;
   public static int activeSelectedIndex = -1;
   public static int activeCounter;
   public static boolean active;
   public static boolean currentActive;
   public static final Map ENTRIES_BY_KEY = new LinkedHashMap();
   public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
   public static final Cache activeLookupCache = Caffeine.newBuilder().expireAfterWrite(6L, TimeUnit.SECONDS).build();
   public static final Cache currentLookupCache = Caffeine.newBuilder().expireAfterWrite(8L, TimeUnit.SECONDS).build();
   public static final Cache primaryLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
   public static final List CURRENT_ITEMS;
   public static final Set TRACKED_SET;
   public static final Set ACTIVE_TRACKED_SET;
   public static final Color CYAN_COLOR = new Color(85, 199, 255);
   public static final Color HIGHLIGHT_COLOR = new Color(85, 255, 170);
   public static final Color AMBER_COLOR = new Color(255, 215, 85);
   public static final Color ACTIVE_HIGHLIGHT_COLOR = new Color(255, 110, 85);
   public static final CraftingRecipe highlite;
   public static final CraftingRecipe discrite;
   public static final List PRIMARY_ITEMS;

   private RemotePlayer resolveRemotePlayer() {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
         RaycastUtil.INSTANCE, eyePosition, Rotation.COMPANION.getRotationSecondary(), 4.5, false, false, false, false, null, 248, null
      );
      EntityHitResult entityHitResult = RaycastUtil.raycastEntityDefault(RaycastUtil.INSTANCE, eyePosition, blockHitResult.getLocation(), null, 4, null);
      Entity entity = entityHitResult != null ? entityHitResult.getEntity() : null;
      RemotePlayer remotePlayer = entity instanceof RemotePlayer ? (RemotePlayer)entity : null;
      RemotePlayer remotePlayer2;
      if (entity instanceof RemotePlayer) {
         RemotePlayer remotePlayer3 = remotePlayer;
         remotePlayer2 = MobHeadTextureUtil.matchesPlayerPrimary(remotePlayer3) ? remotePlayer3 : null;
      } else {
         remotePlayer2 = null;
      }

      return remotePlayer2;
   }

   public static final boolean shouldTimiteMacro() {
      return INSTANCE.getAgingType() != 1;
   }

   public static final List collectItems() {
      Iterable iterable = CURRENT_ITEMS;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         list.add(new TimiteMacroFeature.Vein(pos));
      }

      return (List)list;
   }

   private void updateTimiteMacro() {
      if (vein == null) {
         this.handleMacroState(TimiteMacroFeature.MacroState.SelectVein);
      } else {
         TimiteMacroFeature.Vein vein2 = vein;
         if (targetPos == null) {
            this.updateTimiteMacroFallback();
         } else {
            BlockPos pos = targetPos;
            SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos);
            Vec3 vec = WorldUtils.centerOf(vein2.getSeed());
            WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEVER);
            Runnable task = TimiteMacroFeature::updateTimiteMacroFast;
            PathfindingEngine.handlePathfindingEngineAlt(
               PathfindingEngine.INSTANCE,
               spatialTarget,
               null,
               new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> TimiteMacroFeature.collectBlockPos(pos, (java.lang.String) str)), 0.5, vec, walkSettings),
               null,
               10,
               null
            );
         }
      }
   }

   @Override
   public void onFullPause() {
      this.clearRuntimeState();
   }

   private void handleMacroState(TimiteMacroFeature.MacroState macroState2) {
      if (macroState != macroState2) {
         NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
      }

      macroState = macroState2;
   }

   public static final void handleBlockPos(BlockPos pos) {
      if (macroState == TimiteMacroFeature.MacroState.RecolorTarget && Objects.equals(activeTargetPos, pos)) {
         INSTANCE.recordBlockPosNow(pos);
      }
   }

   @Override
   public boolean onFailsafeResume() {
      this.resetTransientState();
      return true;
   }

   @Override
   public void resetTransientState() {
      this.clearRuntimeState();
      RiftStorageDepositTask.INSTANCE.stopIfRunning();
      this.handleMacroState(TimiteMacroFeature.MacroState.Start);
      lookupCache.invalidateAll();
      activeLookupCache.invalidateAll();
      currentLookupCache.invalidateAll();
      primaryLookupCache.invalidateAll();
      vein = null;
      selectedIndex = -1;
      activeSelectedIndex = -1;
      currentActive = false;
   }

   @Override
   public MacroTravelTask createReturnRoute() {
      return this.getTheMountaintop();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return theMountaintop;
   }

   public static final boolean shouldTimiteMacroNow() {
      return INSTANCE.getAgingType() != 1;
   }

   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      if (Objects.equals(changed.getPos(), activeTargetPos) && macroState == TimiteMacroFeature.MacroState.RecolorTarget) {
         InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
         Block block = changed.getNewState().getBlock();
         DyeColor dyeColor = block instanceof StainedGlassPaneBlock
            ? (block instanceof StainedGlassPaneBlock ? (StainedGlassPaneBlock)block : null).getColor()
            : null;
         if (dyeColor == null) {
            BlockMiningController.INSTANCE.updateState();
            this.recordBlockPosNow(changed.getPos().immutable());
         } else {
            DyeColor dyeColor2 = this.resolveDyeColor();
            if (dyeColor == dyeColor2) {
               activeCounter = 0;
               active = false;
               if (this.getAgingType() == 1) {
                  int idx = counter++;
                  activeTargetPos = null;
                  this.updateTimiteMacroNext();
               } else {
                  this.handleMacroState(TimiteMacroFeature.MacroState.MineTarget);
               }
            } else if (!this.canDyeColor(dyeColor, dyeColor2)) {
               BlockMiningController.INSTANCE.updateState();
               this.recordBlockPosNow(changed.getPos().immutable());
            } else {
               activeCounter = 0;
               active = false;
            }
         }
      }
   }

   private void updateTimiteMacroNow() {
      if (rotationHandle != null) {
         rotationHandle.processTarget();
      }

      rotationHandle = null;
   }


   private boolean shouldTimiteMacroSafe() {
      if (!this.isTimiteMacro()) {
         return false;
      } else {
         SkyBlockMenuHelper skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
         String[] strs = new String[]{"CHRONO_PICKAXE"};
         Integer intVal = skyBlockMenuHelper.resolveCount(strs);
         selectedIndex = intVal != null ? intVal : -1;
         if (selectedIndex == -1) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need a Rift pickaxe in your hotbar.");
            return false;
         } else {
            skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
            strs = new String[]{"TIME_GUN"};
            Integer intVal2 = skyBlockMenuHelper.resolveCount(strs);
            activeSelectedIndex = intVal2 != null ? intVal2 : -1;
            if (activeSelectedIndex == -1) {
               NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need a Time Gun in your hotbar.");
               return false;
            } else {
               this.handleMacroState(TimiteMacroFeature.MacroState.SelectVein);
               return true;
            }
         }
      }
   }

   private int getAgingType() {
      return ((Number)agingTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   private void updateTimiteMacroSafe() {
      if (activeTargetPos == null) {
         this.updateTimiteMacroNext();
      } else {
         BlockPos pos = activeTargetPos;
         Block block = WorldUtils.getBlockStateOrCached(pos).getBlock();
         DyeColor dyeColor = block instanceof StainedGlassPaneBlock
            ? (block instanceof StainedGlassPaneBlock ? (StainedGlassPaneBlock)block : null).getColor()
            : null;
         DyeColor dyeColor2 = this.resolveDyeColor();
         if (dyeColor == null || !this.canDyeColor(dyeColor, dyeColor2)) {
            this.recordBlockPosNow(pos);
         } else if (dyeColor == dyeColor2) {
            InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
            this.updateTimiteMacroNow();
            active = false;
            if (this.getAgingType() == 1) {
               int idx = counter++;
               activeTargetPos = null;
               this.updateTimiteMacroNext();
            } else {
               this.handleMacroState(TimiteMacroFeature.MacroState.MineTarget);
            }
         } else if (!this.isBlockPos(pos)) {
            if (this.canTimiteMacro(activeSelectedIndex)) {
               HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
               if (hitResult instanceof BlockHitResult && Objects.equals(((BlockHitResult)hitResult).getBlockPos(), pos)) {
                  if (!active) {
                     if (ActionBarStatsParser.INSTANCE.getFallbackCount() < 2) {
                        InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
                        return;
                     }

                     active = true;
                  }

                  InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyUse);
               } else {
                  InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
                  if (!RotationController.INSTANCE.isRunning()) {
                     if (Rotation.Companion.applyWithDefaults(
                           Rotation.COMPANION, pos, 4.5, null, false, false, false, false, false, false, false, null, 2044, null
                        )
                        == null) {
                        this.recordBlockPosNow(pos);
                        return;
                     }

                     rotationHandle = RotationController.invokeWithDefaults(
                        RotationController.INSTANCE,
                        new BlockAim(pos, true),
                        new AimSettings(this.getRotationDurationMultiplier().doubleValue(), ((Runnable) () -> TimiteMacroFeature.handleBlockPos(pos))),
                        false,
                        4,
                        null
                     );
                  }
               }

               if (active) {
                  activeCounter++;
                  if (activeCounter > 80) {
                     InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
                     this.recordBlockPosNow(pos);
                  }
               }
            }
         }
      }
   }

   private void updateTimiteMacroDirect() {
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
      if (activeTargetPos == null) {
         this.updateTimiteMacroNext();
      } else {
         BlockPos pos = activeTargetPos;
         Block block = WorldUtils.getBlockStateOrCached(pos).getBlock();
         StainedGlassPaneBlock stainedGlassPaneBlock = block instanceof StainedGlassPaneBlock ? (StainedGlassPaneBlock)block : null;
         if ((stainedGlassPaneBlock != null ? stainedGlassPaneBlock.getColor() : null) != this.resolveDyeColor()) {
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.INSTANCE.stopTask();
            lookupCache.put(pos, Unit.INSTANCE);
            if (this.getAgingType() == 1 && Objects.equals(CollectionsKt.lastOrNull(ACTIVE_ITEMS), pos)) {
               ACTIVE_ITEMS.removeLast();
               counter = RangesKt.coerceAtLeast(counter - 1, 0);
            }

            activeTargetPos = null;
            this.updateTimiteMacroNext();
         } else if (!this.isBlockPos(pos)) {
            if (this.canTimiteMacro(selectedIndex)) {
               BlockMiningController.INSTANCE
                  .applyBlockPos(
                     pos,
                     new BlockMiningController.MiningSettings(true, this.getRotationDurationMultiplier().doubleValue(), ((Runnable) () -> TimiteMacroFeature.handleBlockPosNow(pos)), ((Runnable) () -> TimiteMacroFeature.recordBlockPos(pos)))
                  );
            }
         }
      }
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9e180} ({@code Java_zip_nebula_client_IlIllIllIllIlIlIIlIllllIIlllIIIIlllllIIIlIlllIIlIlIlIIIllIlllIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIllIllIllIlIlIIlIllllIIlllIIIIlllllIIIlIlllIIlIlIlIIIllIlllIlI}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();

   private boolean canVein(TimiteMacroFeature.Vein vein2) {
      VeinContestTracker.VeinClaim veinClaim = VeinContestTracker.findEarliestClaimOnBlocksDefault(VeinContestTracker.INSTANCE, vein2.getBlocks(), null, 2, null);
      if (veinClaim != null) {
         VeinContestTracker.VeinClaim veinClaim2 = veinClaim;
         veinClaim = veinClaim2.isConfirmed() ? veinClaim2 : null;
         if (veinClaim != null) {
            VeinContestTracker.VeinClaim veinClaim3 = veinClaim;
            if (counter > 0) {
               ACTIVE_ITEMS.subList(counter, ACTIVE_ITEMS.size()).clear();
               return false;
            }

            NebulaChatLogger.processTextPrimary(this.getMacroName(), veinClaim3.getPlayerName() + " is mining this vein, finding a new one");
            primaryLookupCache.put(vein2.getSeed(), Unit.INSTANCE);
            this.clearRuntimeState();
            vein = null;
            this.handleMacroState(TimiteMacroFeature.MacroState.SelectVein);
            return true;
         }
      }

      return false;
   }



   @Override
   public void clearRuntimeState() {
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyUse);
      BlockMiningController.INSTANCE.updateState();
      BlockMiningController.INSTANCE.stopIfRunning();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.updateTimiteMacroNow();
      RotationController.INSTANCE.stopTask();
      InputController.INSTANCE.releaseAllInputs();
      HotbarSlotStack.INSTANCE.applyText("timitemacro-tool");
      targetPos = null;
      activeTargetPos = null;
      ACTIVE_ITEMS.clear();
      counter = 0;
      activeCounter = 0;
      active = false;
   }

   private boolean canDyeColor(DyeColor dyeColor, DyeColor dyeColor2) {
      Pair[] pairs = new Pair[]{TuplesKt.to(DyeColor.LIGHT_BLUE, 0), TuplesKt.to(DyeColor.BLUE, 1), TuplesKt.to(DyeColor.PURPLE, 2)};
      Map map = MapsKt.mapOf(pairs);
      Integer intVal = (Integer)map.get(dyeColor);
      int idx = intVal != null ? intVal : Integer.MAX_VALUE;
      Integer intVal2 = (Integer)map.get(dyeColor2);
      return idx <= (intVal2 != null ? intVal2 : -1);
   }

   public static final void recordBlockPos(BlockPos pos) {
      BlockMiningController.INSTANCE.updateState();
      lookupCache.put(pos, Unit.INSTANCE);
      if (INSTANCE.getAgingType() == 1 && Objects.equals(CollectionsKt.lastOrNull(ACTIVE_ITEMS), pos)) {
         ACTIVE_ITEMS.removeLast();
         counter = RangesKt.coerceAtLeast(counter - 1, 0);
      }

      if (targetPos != null) {
         BlockPos pos2 = targetPos;
         currentLookupCache.put(pos2, Unit.INSTANCE);
      }

      targetPos = null;
      activeTargetPos = null;
      INSTANCE.updateTimiteMacroFallback();
   }

   private boolean getRenderAgingChain() {
      return (Boolean)renderAgingChainSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final Unit handleTimiteMacro(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   @Subscribe
   private void onAutoItemUseEvent(AutoItemUseEvent autoItemUseEvent) {
      if (autoItemUseEvent.getSource() == AutoItemUseEvent.Source.AUTO_TUBA) {
         if (macroState == TimiteMacroFeature.MacroState.RecolorTarget
            || macroState == TimiteMacroFeature.MacroState.MineTarget
            || !ACTIVE_ITEMS.isEmpty()) {
            autoItemUseEvent.cancel();
         }
      }
   }

   public static final void updateTimiteMacroFast() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      INSTANCE.updateTimiteMacroNext();
   }

   public static final boolean canPairValue(Pair pair) {
      TimiteMacroFeature.Vein vein2 = (TimiteMacroFeature.Vein)pair.component1();
      return VeinContestTracker.findEarliestClaimOnBlocksDefault(VeinContestTracker.INSTANCE, vein2.getBlocks(), null, 2, null) == null;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      Iterable iterable = PRIMARY_ITEMS;

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         String str = (String)pair.component1();
         MacroStatsTracker.NamedEntry namedEntry = (MacroStatsTracker.NamedEntry)pair.component2();
         int idx = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, str, false, 2, null);
         Integer intVal = (Integer)ENTRIES_BY_KEY.get(str);
         int index = intVal != null ? intVal : idx;
         if (idx > index) {
            namedEntry.applyDistance((double)(idx - index));
         }

         ENTRIES_BY_KEY.put(str, idx);
      }

      TimiteMacroFeature.Vein vein2 = vein;
      if (vein2 != null && macroState == TimiteMacroFeature.MacroState.WalkToStand && counter == 0) {
         VeinContestTracker.VeinClaim veinClaim = VeinContestTracker.findEarliestClaimOnBlocksDefault(VeinContestTracker.INSTANCE, vein2.getBlocks(), null, 2, null);
         if ((veinClaim != null) && (veinClaim.isConfirmed())) {
            primaryLookupCache.put(vein2.getSeed(), Unit.INSTANCE);
            this.clearRuntimeState();
            vein = null;
            this.handleMacroState(TimiteMacroFeature.MacroState.SelectVein);
            return;
         }
      }

      switch (macroState) {
         case Start:
            if (!this.isTimiteMacro()) {
               this.returnOrStop("Not at the Mountaintop.");
               return;
            }

            if (!this.shouldTimiteMacroSafe()) {
               MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            }
            break;
         case SelectVein:
            this.resetTimiteMacro();
            break;
         case WalkToStand:
            this.updateTimiteMacro();
            break;
         case RecolorTarget:
            this.updateTimiteMacroSafe();
            break;
         case MineTarget:
            this.updateTimiteMacroDirect();
            break;
         case InventoryMaintenance:
            this.updateTimiteMacroInternal();
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   private boolean hasTimiteMacro() {
      CraftingRecipe craftingRecipe = this.resolveCraftingRecipe();
      boolean flag;
      if (craftingRecipe != null) {
         CraftingRecipe craftingRecipe2 = craftingRecipe;
         flag = AutoCrafter.INSTANCE.getMaxCraftableCount(craftingRecipe2) > 0;
      } else {
         flag = false;
      }

      boolean matched = flag;
      boolean matched2 = SkyBlockMenuHelper.INSTANCE.getCountSecondary() <= 2;
      if (!matched && !matched2) {
         return false;
      } else {
         this.clearRuntimeState();
         currentActive = false;
         this.handleMacroState(TimiteMacroFeature.MacroState.InventoryMaintenance);
         return true;
      }
   }

   public final MacroStatsTracker.NamedEntry getYoungiteStat() {
      return youngiteStat;
   }

   public final MacroStatsTracker.NamedEntry getObsoliteStat() {
      return obsoliteStat;
   }

   public final MacroStatsTracker.NamedEntry getMacroState() {
      return switch (this.getMode()) {
         case 0 -> youngiteStat;
         case 1 -> timiteStat;
         case 2 -> obsoliteStat;
         case 3 -> highliteStat;
         default -> discriteStat;
      };
   }

   public static final boolean canTimiteMacroFeature(TimiteMacroFeature timiteMacroFeature) {
      return timiteMacroFeature.isTimiteMacro();
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleTimiteMacroSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9e180} ({@code Java_zip_nebula_client_IlIllIllIllIlIlIIlIllllIIlllIIIIlllllIIIlIlllIIlIlIlIIIllIlllIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIllIllIllIlIlIIlIllllIIlllIIIIlllllIIIlIlllIIlIlIlIIIllIlllIlI}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   private void recordBlockPosNow(BlockPos pos) {
      this.updateTimiteMacroNow();
      lookupCache.put(pos, Unit.INSTANCE);
      activeTargetPos = null;
      activeCounter = 0;
      active = false;
      if (this.getAgingType() == 1 && counter > 0) {
         ACTIVE_ITEMS.subList(counter, ACTIVE_ITEMS.size()).clear();
         activeTargetPos = (BlockPos)CollectionsKt.last(ACTIVE_ITEMS);
         this.handleMacroState(TimiteMacroFeature.MacroState.MineTarget);
      } else {
         ACTIVE_ITEMS.clear();
         counter = 0;
         this.updateTimiteMacroNext();
      }
   }

   public static final boolean canPairValueNow(Pair pair) {
      List list = (List)pair.component2();
      return !list.isEmpty();
   }

   public static final Unit updateTimiteMacroCached() {
      currentActive = false;
      INSTANCE.handleMacroState(TimiteMacroFeature.MacroState.SelectVein);
      return Unit.INSTANCE;
   }

   public static final Pair resolvePairValue(TimiteMacroFeature.Vein vein2) {
      return TuplesKt.to(vein2, INSTANCE.collectItems(vein2));
   }

   public static final Unit updateTimiteMacroActive() {
      NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Rift Storage is full. Warping home and stopping macro.");
      NebulaChatLogger.valueWithDefaults("/is", false, 2, null);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }


   private void updateTimiteMacroNext() {
      if (!this.hasTimiteMacro()) {
         active = false;
         if (vein == null) {
            this.handleMacroState(TimiteMacroFeature.MacroState.SelectVein);
         } else {
            TimiteMacroFeature.Vein vein2 = vein;
            if (!this.canVein(vein2)) {
               this.handleVein(vein2);
               DyeColor dyeColor = this.resolveDyeColor();
               if (this.getAgingType() == 1) {
                  if (ACTIVE_ITEMS.isEmpty()) {
                     int idx = this.getMaxChainSize().intValue();
                     if (this.getMode() >= 3) {
                        Map map = this.getMode() == 3 ? highlite.getLookupMap() : discrite.getLookupMap();
                        Pair[] pairs = new Pair[]{
                           TuplesKt.to("Youngite", SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "YOUNGITE", false, 2, null)),
                           TuplesKt.to("Timite", SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "TIMITE", false, 2, null)),
                           TuplesKt.to("Obsolite", SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "OBSOLITE", false, 2, null))
                        };
                        Map map2 = MapsKt.mapOf(pairs);
                        Iterator it = map.entrySet().iterator();
                        if (!it.hasNext()) {
                           throw new NoSuchElementException();
                        }

                        Entry entry = (Entry)it.next();
                        int index = 0;
                        String key = (String)entry.getKey();
                        int index2 = ((Number)entry.getValue()).intValue();
                        int index3 = ((Number)MapsKt.getValue(map2, key)).intValue() / index2;

                        while (it.hasNext()) {
                           Entry entry2 = (Entry)it.next();
                           String key2 = (String)entry2.getKey();
                           int index4 = ((Number)entry2.getValue()).intValue();
                           index = ((Number)MapsKt.getValue(map2, key2)).intValue() / index4;
                           if (index3 > index) {
                              index3 = index;
                           }
                        }

                        int index5 = index3 + 1;

                        String str = switch (dyeColor) {
                           case PURPLE -> "Obsolite";
                           case BLUE -> "Timite";
                           default -> "Youngite";
                        };
                        idx = RangesKt.coerceAtLeast(
                           Math.min(idx, ((Number)MapsKt.getValue(map, str)).intValue() * index5 - ((Number)MapsKt.getValue(map2, str)).intValue()), 1
                        );
                     }

                     activeTargetPos = null;
                     List list = ACTIVE_ITEMS;
                     Iterable iterable = this.collectItems(vein2);
                     List list2 = list;
                     Collection list3 = new ArrayList();

                     for (Object item : iterable) {
                        BlockPos pos = (BlockPos)item;
                        if (Rotation.Companion.applyWithDefaults(
                              Rotation.COMPANION, pos, 4.5, null, true, false, false, false, false, false, false, null, 2020, null
                           )
                           != null) {
                           list3.add(item);
                        }
                     }

                     List list4 = (List)list3;
                     list2.addAll(new TimiteVeinPlanner(list4, idx).getItems());
                     counter = 0;
                  }

                  while (counter < ACTIVE_ITEMS.size()) {
                     BlockPos pos2 = (BlockPos)ACTIVE_ITEMS.get(counter);
                     Block block = WorldUtils.getBlockStateOrCached(pos2).getBlock();
                     DyeColor dyeColor2 = block instanceof StainedGlassPaneBlock
                        ? (block instanceof StainedGlassPaneBlock ? (StainedGlassPaneBlock)block : null).getColor()
                        : null;
                     if (lookupCache.getIfPresent(pos2) != null || dyeColor2 == null || !this.canDyeColor(dyeColor2, dyeColor)) {
                        if (counter <= 0) {
                           ACTIVE_ITEMS.clear();
                           activeTargetPos = null;
                           this.updateTimiteMacroNext();
                           return;
                        }

                        ACTIVE_ITEMS.subList(counter, ACTIVE_ITEMS.size()).clear();
                        break;
                     }

                     activeTargetPos = pos2;
                     activeCounter = 0;
                     if (dyeColor2 != dyeColor) {
                        this.handleMacroState(TimiteMacroFeature.MacroState.RecolorTarget);
                        return;
                     }

                     int index6 = counter++;
                     activeTargetPos = null;
                  }

                  activeTargetPos = (BlockPos)CollectionsKt.lastOrNull(ACTIVE_ITEMS);
                  if (activeTargetPos != null) {
                     this.handleMacroState(TimiteMacroFeature.MacroState.MineTarget);
                     return;
                  }
               } else {
                  Iterable iterable2 = this.collectItems(vein2);
                  Collection list5 = new ArrayList();

                  for (Object item2 : iterable2) {
                     BlockPos pos3 = (BlockPos)item2;
                     if (Rotation.Companion.applyWithDefaults(
                           Rotation.COMPANION, pos3, 4.5, null, true, false, false, false, false, false, false, null, 2020, null
                        )
                        != null) {
                        list5.add(item2);
                     }
                  }

                  iterable2 = (List)list5;
                  Iterator it2 = iterable2.iterator();
                  Object obj;
                  if (!it2.hasNext()) {
                     obj = null;
                  } else {
                     Object item3 = it2.next();
                     if (!it2.hasNext()) {
                        obj = item3;
                     } else {
                        BlockPos pos4 = (BlockPos)item3;
                        float amount = Rotation.Companion.invokeWithDefaultsSecondary(
                              Rotation.COMPANION, WorldUtils.centerOf(pos4), null, 2, null
                           )
                           .computeDistance(Rotation.COMPANION.getRotationSecondary());

                        do {
                           Object item4 = it2.next();
                           BlockPos pos5 = (BlockPos)item4;
                           float amount2 = Rotation.Companion.invokeWithDefaultsSecondary(
                                 Rotation.COMPANION, WorldUtils.centerOf(pos5), null, 2, null
                              )
                              .computeDistance(Rotation.COMPANION.getRotationSecondary());
                           if (Float.compare(amount, amount2) > 0) {
                              item3 = item4;
                              amount = amount2;
                           }
                        } while (it2.hasNext());

                        obj = item3;
                     }
                  }

                  activeTargetPos = (BlockPos)obj;
               }

               BlockPos pos6 = activeTargetPos;
               if (pos6 == null) {
                  if (targetPos != null) {
                     BlockPos pos7 = targetPos;
                     currentLookupCache.put(pos7, Unit.INSTANCE);
                  }

                  targetPos = null;
                  this.updateTimiteMacroFallback();
               } else {
                  activeCounter = 0;
                  this.handleMacroState(
                     ((StainedGlassPaneBlock)WorldUtils.getBlockStateOrCached(pos6).getBlock()).getColor() == dyeColor
                        ? TimiteMacroFeature.MacroState.MineTarget
                        : TimiteMacroFeature.MacroState.RecolorTarget
                  );
               }
            }
         }
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf9e180} ({@code Java_zip_nebula_client_IlIllIllIllIlIlIIlIllllIIlllIIIIlllllIIIlIlllIIlIlIlIIIllIlllIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlIllIllIllIlIlIIlIllllIIlllIIIIlllllIIIlIlllIIlIlIlIIIllIlllIlI}
    * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
   @Override
   public native void onSchedulerBreakStart();

   private DyeColor resolveDyeColor() {
      if (this.getMode() < 3) {
         DyeColor[] dyeColors = new DyeColor[]{DyeColor.LIGHT_BLUE, DyeColor.BLUE, DyeColor.PURPLE};
         return (DyeColor)CollectionsKt.listOf(dyeColors).get(this.getMode());
      } else {
         Map map = this.getMode() == 3 ? highlite.getLookupMap() : discrite.getLookupMap();
         Pair[] pairs = new Pair[]{
            TuplesKt.to("Youngite", SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "YOUNGITE", false, 2, null)),
            TuplesKt.to("Timite", SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "TIMITE", false, 2, null)),
            TuplesKt.to("Obsolite", SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "OBSOLITE", false, 2, null))
         };
         Map map2 = MapsKt.mapOf(pairs);
         Iterator it = map.entrySet().iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            Entry entry = (Entry)it.next();
            int idx = 0;
            String key = (String)entry.getKey();
            int index = ((Number)entry.getValue()).intValue();
            int index2 = ((Number)MapsKt.getValue(map2, key)).intValue() / index;

            while (it.hasNext()) {
               Entry entry2 = (Entry)it.next();
               String key2 = (String)entry2.getKey();
               int index3 = ((Number)entry2.getValue()).intValue();
               idx = ((Number)MapsKt.getValue(map2, key2)).intValue() / index3;
               if (index2 > idx) {
                  index2 = idx;
               }
            }

            int index4 = index2 + 1;
            return ((Number)MapsKt.getValue(map2, "Obsolite")).intValue() < ((Number)MapsKt.getValue(map, "Obsolite")).intValue() * index4
               ? DyeColor.PURPLE
               : (
                  ((Number)MapsKt.getValue(map2, "Timite")).intValue() < ((Number)MapsKt.getValue(map, "Timite")).intValue() * index4
                     ? DyeColor.BLUE
                     : DyeColor.LIGHT_BLUE
               );
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }


   private boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }










   private Number getMaxChainSize() {
      return (Number)maxChainSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public final boolean shouldTimiteMacroDirect() {
      return this.getMode() >= 3;
   }

   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public RiftReturnAction getTheMountaintop() {
      return new RiftReturnAction(RiftWarpDestination.THE_SEVENTH_SIN, "The Mountaintop", ((kotlin.jvm.functions.Function0) () -> TimiteMacroFeature.canTimiteMacroFeature((TimiteMacroFeature)(this))));
   }

   private boolean isTimiteMacro() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
         && (RiftModule.INSTANCE.getRiftZone() == RiftZone.Mountaintop || Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "The Mountaintop"));
   }

   private void resetTimiteMacro() {
      if (!this.hasTimiteMacro()) {
         ACTIVE_ITEMS.clear();
         counter = 0;
         Iterable iterable = this.collectItemsNow();

         for (Object item : iterable) {
            TimiteMacroFeature.Vein vein2 = (TimiteMacroFeature.Vein)item;
            this.handleVein(vein2);
         }

         Vec3 vec = MinecraftAccessor.getPlayer().position();
         Sequence sequence = SequencesKt.filter(
            SequencesKt.filter(
               SequencesKt.map(
                  SequencesKt.filter(CollectionsKt.asSequence(this.collectItemsNow()), ((kotlin.jvm.functions.Function1) vein -> TimiteMacroFeature.isVein((TimiteMacroFeature.Vein) vein))), ((kotlin.jvm.functions.Function1) vein -> TimiteMacroFeature.resolvePairValue((TimiteMacroFeature.Vein) vein))
               ),
               ((kotlin.jvm.functions.Function1) pair -> TimiteMacroFeature.canPairValueNow((kotlin.Pair) pair))
            ),
            ((kotlin.jvm.functions.Function1) pair -> TimiteMacroFeature.canPairValue((kotlin.Pair) pair))
         );
         Iterator it = sequence.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
               obj = item2;
            } else {
               Pair pair2 = (Pair)item2;
               List list = (List)pair2.component2();
               Iterator it2 = list.iterator();
               if (!it2.hasNext()) {
                  throw new NoSuchElementException();
               }

               BlockPos pos = (BlockPos)it2.next();
               double distance = WorldUtils.centerOf(pos).distanceTo(vec);

               while (it2.hasNext()) {
                  BlockPos pos2 = (BlockPos)it2.next();
                  double distance2 = WorldUtils.centerOf(pos2).distanceTo(vec);
                  distance = Math.min(distance, distance2);
               }

               double value = distance - (double)list.size();

               do {
                  Object item3 = it.next();
                  Pair pair3 = (Pair)item3;
                  List list2 = (List)pair3.component2();
                  Iterator it3 = list2.iterator();
                  if (!it3.hasNext()) {
                     throw new NoSuchElementException();
                  }

                  BlockPos pos3 = (BlockPos)it3.next();
                  double distance3 = WorldUtils.centerOf(pos3).distanceTo(vec);

                  while (it3.hasNext()) {
                     BlockPos pos4 = (BlockPos)it3.next();
                     double distance4 = WorldUtils.centerOf(pos4).distanceTo(vec);
                     distance3 = Math.min(distance3, distance4);
                  }

                  double value2 = distance3 - (double)list2.size();
                  if (Double.compare(value, value2) > 0) {
                     item2 = item3;
                     value = value2;
                  }
               } while (it.hasNext());

               obj = item2;
            }
         }

         Pair pair4 = (Pair)obj;
         vein = pair4 != null ? (TimiteMacroFeature.Vein)pair4.getFirst() : null;
         if (vein != null) {
            targetPos = null;
            activeTargetPos = null;
            this.updateTimiteMacroFallback();
         }
      }
   }

   public static final boolean shouldTimiteMacroFast() {
      return INSTANCE.getShowHud();
   }

   private int getMode() {
      return ((Number)modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   public TimiteMacroFeature() {
      super("Timite Macro", RiftModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(TimiteMacroFeature.class, "mode", "getMode()I", 0),
         new PropertyReference1Impl(TimiteMacroFeature.class, "agingType", "getAgingType()I", 0),
         new PropertyReference1Impl(TimiteMacroFeature.class, "maxChainSize", "getMaxChainSize()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TimiteMacroFeature.class, "renderAgingChain", "getRenderAgingChain()Z", 0),
         new PropertyReference1Impl(TimiteMacroFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TimiteMacroFeature.class, "showHud", "getShowHud()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Youngite", "Timite", "Obsolite", "Highlite (Auto Craft)", "Discrite (Auto Craft)"};
      modeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Ore Type", null, strs, null, null, 52, null);
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"One-by-One", "Full Vein"};
      agingTypeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Aging Type", null, strs2, null, null, 52, null);
      BlockPos[] posArr = new BlockPos[]{
         new BlockPos(17, 123, 40),
         new BlockPos(4, 117, 17),
         new BlockPos(-2, 117, 24),
         new BlockPos(10, 116, 35),
         new BlockPos(-2, 114, 50),
         new BlockPos(4, 114, 56),
         new BlockPos(15, 112, 44),
         new BlockPos(15, 109, 59),
         new BlockPos(15, 107, 47),
         new BlockPos(31, 104, 37),
         new BlockPos(19, 106, 38),
         new BlockPos(17, 104, 32),
         new BlockPos(28, 103, 28),
         new BlockPos(13, 101, 21),
         new BlockPos(23, 95, 7),
         new BlockPos(25, 95, 14)
      };
      CURRENT_ITEMS = CollectionsKt.listOf(posArr);
      BlockPos[] posArr2 = new BlockPos[]{
         new BlockPos(24, 98, 14), new BlockPos(24, 99, 14), new BlockPos(16, 105, 30), new BlockPos(11, 118, 37), new BlockPos(20, 103, 37)
      };
      TRACKED_SET = SetsKt.setOf(posArr2);
      KClass[] kClassArr = new KClass[]{
         Reflection.getOrCreateKotlinClass(FenceBlock.class),
         Reflection.getOrCreateKotlinClass(WallBlock.class),
         Reflection.getOrCreateKotlinClass(StainedGlassPaneBlock.class)
      };
      ACTIVE_TRACKED_SET = SetsKt.setOf(kClassArr);
      CraftingIngredient[] craftingIngredients = new CraftingIngredient[]{
         null,
         new CraftingIngredient("Youngite", 16),
         null,
         new CraftingIngredient("Timite", 16),
         new CraftingIngredient("Obsolite", 16),
         new CraftingIngredient("Timite", 16),
         null,
         new CraftingIngredient("Youngite", 16),
         null
      };
      highlite = new CraftingRecipe("Highlite", CollectionsKt.listOf(craftingIngredients));
      CraftingIngredient[] craftingIngredients2 = new CraftingIngredient[]{
         new CraftingIngredient("Obsolite", 64),
         new CraftingIngredient("Timite", 64),
         new CraftingIngredient("Obsolite", 64),
         new CraftingIngredient("Timite", 64),
         new CraftingIngredient("Youngite", 64),
         new CraftingIngredient("Timite", 64),
         new CraftingIngredient("Obsolite", 64),
         new CraftingIngredient("Timite", 64),
         new CraftingIngredient("Obsolite", 64)
      };
      discrite = new CraftingRecipe("Discrite", CollectionsKt.listOf(craftingIngredients2));
      Pair[] pairs = new Pair[]{
         TuplesKt.to("YOUNGITE", youngiteStat),
         TuplesKt.to("TIMITE", timiteStat),
         TuplesKt.to("OBSOLITE", obsoliteStat),
         TuplesKt.to("HIGHLITE", highliteStat),
         TuplesKt.to("DISCRITE", discriteStat)
      };
      PRIMARY_ITEMS = CollectionsKt.listOf(pairs);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf9e180}
    * JNI Export: {@code Java_zip_nebula_client_IlIllIllIllIlIlIIlIllllIIlllIIIIlllllIIIlIlllIIlIlIlIIIllIlllIlI__00024obliqa}
    * Original Class: {@code zip/nebula/client/IlIllIllIllIlIlIIlIllllIIlllIIIIlllllIIIlIlllIIlIlIlIIIllIlllIlI}
    */
   private static native void $obliqa();

   public static final Unit handleText(String str) {
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), str);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }

   private CraftingRecipe resolveCraftingRecipe() {
      return switch (this.getMode()) {
         case 3 -> highlite;
         case 4 -> discrite;
         default -> null;
      };
   }

   private boolean canTimiteMacro(int idx) {
      if (!HotbarSlotStack.INSTANCE.isCount(idx, "timitemacro-tool")) {
         HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "timitemacro-tool", null, 4, null);
      }

      return !HotbarSwapManager.INSTANCE.isState() && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == idx;
   }

   public final String getText() {
      return switch (macroState) {
         case Start -> "Starting";
         case SelectVein -> "Selecting vein";
         case WalkToStand -> "Walking";
         case RecolorTarget -> "Changing ore";
         case MineTarget -> "Mining";
         case InventoryMaintenance -> "Crafting / storing";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private List collectItems(TimiteMacroFeature.Vein vein2) {
      DyeColor dyeColor = this.resolveDyeColor();
      Iterable blocks = vein2.getBlocks();
      Collection list = new ArrayList();

      for (Object item : blocks) {
         boolean flag;
         label40: {
            BlockPos pos = (BlockPos)item;
            if (lookupCache.getIfPresent(pos) == null) {
               label36: {
                  Block block = WorldUtils.getBlockStateOrCached(pos).getBlock();
                  if (block instanceof StainedGlassPaneBlock) {
                     DyeColor color = (block instanceof StainedGlassPaneBlock ? (StainedGlassPaneBlock)block : null).getColor();
                     if (color != null) {
                        DyeColor dyeColor2 = color;
                        flag = INSTANCE.canDyeColor(dyeColor2, dyeColor);
                        break label36;
                     }
                  }

                  flag = false;
               }

               if (flag) {
                  flag = true;
                  break label40;
               }
            }

            flag = false;
         }

         if (flag) {
            list.add(item);
         }
      }

      return (List)list;
   }

   private void handleVein(TimiteMacroFeature.Vein vein2) {
      ArrayDeque arrayDeque = new ArrayDeque();
      Iterable blocks = vein2.getBlocks();
      Collection collection = arrayDeque;
      int idx = 0;

      for (Object item : blocks) {
         BlockPos pos = (BlockPos)item;
         if (!TRACKED_SET.contains(pos) && WorldUtils.getBlockStateOrCached(pos).getBlock() instanceof StainedGlassPaneBlock) {
            collection.add(item);
         }
      }

      if (WorldUtils.getBlockStateOrCached(vein2.getSeed()).getBlock() instanceof StainedGlassPaneBlock) {
         arrayDeque.add(vein2.getSeed());
      }

      if (arrayDeque.isEmpty()) {
         int index = vein2.getSeed().getX() - 3;
         idx = vein2.getSeed().getX() + 3;
         int index2 = vein2.getSeed().getY() - 3;
         int index3 = vein2.getSeed().getY() + 3;
         int index4 = vein2.getSeed().getZ() - 3;
         int index5 = vein2.getSeed().getZ() + 3;
         BlockPos pos2 = null;
         double value = 0.0;
         value = Double.MAX_VALUE;
         int index6 = index;
         int index7 = index2;
         int index8 = index4;
         int index9 = idx;
         int index10 = index3;
         int index11 = index5;
         CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
         final double[] doubleValBox = new double[]{ value };
         final BlockPos[] pos2Box = new BlockPos[]{ pos2 };
         BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index6, index7, index8, index9, index10, index11, mutableBlockEntry -> {
             BlockState blockState = mutableBlockEntry.state;
             BlockPos pos3 = mutableBlockEntry.pos;
             if (!TRACKED_SET.contains(pos3) && blockState.getBlock() instanceof StainedGlassPaneBlock) {
                pos3 = mutableBlockEntry.pos;
                double value2 = WorldUtils.blockDistance(pos3, vein2.getSeed());
                if (value2 < doubleValBox[0]) {
                   doubleValBox[0] = value2;
                   pos2Box[0] = mutableBlockEntry.toImmutablePos();
                }
             }
         });
         value = doubleValBox[0];
         pos2 = pos2Box[0];

         if (pos2 != null) {
            arrayDeque.add(pos2);
         }
      }

      Set set = new LinkedHashSet();

      while (!arrayDeque.isEmpty() && set.size() < 32) {
         BlockPos pos4 = (BlockPos)arrayDeque.removeFirst();
         if (set.add(pos4)
            && !(WorldUtils.blockDistance(pos4, vein2.getSeed()) > 16.0)
            && WorldUtils.getBlockStateOrCached(pos4).getBlock() instanceof StainedGlassPaneBlock) {
            for (int i = -1; i < 2; i++) {
               for (int j = -1; j < 2; j++) {
                  for (int k = -1; k < 2; k++) {
                     if (i != 0 || j != 0 || k != 0) {
                        BlockPos pos5 = pos4.offset(i, j, k);
                        if (!set.contains(pos5) && WorldUtils.getBlockStateOrCached(pos5).getBlock() instanceof StainedGlassPaneBlock) {
                           arrayDeque.add(pos5);
                        }
                     }
                  }
               }
            }
         }
      }

      Set blocks2 = vein2.getBlocks();
      Iterable iterable = set;
      Set set2 = blocks2;
      Collection list = new ArrayList();

      for (Object item2 : iterable) {
         BlockPos pos6 = (BlockPos)item2;
         if (!TRACKED_SET.contains(pos6)) {
            list.add(item2);
         }
      }

      set2.addAll((List)list);
   }

   private Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public final MacroStatsTracker.NamedEntry getTimiteStat() {
      return timiteStat;
   }

   private boolean isBlockPos(BlockPos pos) {
      RemotePlayer remotePlayer = this.resolveRemotePlayer();
      if (remotePlayer == null) {
         return false;
      } else {
         RemotePlayer remotePlayer2 = remotePlayer;
         if (Rotation.Companion.applyWithDefaults(
               Rotation.COMPANION, pos, 4.5, null, true, false, false, false, false, false, false, null, 1972, null
            )
            != null) {
            return false;
         } else {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Player \"" + remotePlayer2.getPlainTextName() + "\" is blocking the view. Changing vein...");
            lookupCache.put(pos, Unit.INSTANCE);
            primaryLookupCache.put(vein.getSeed(), Unit.INSTANCE);
            this.clearRuntimeState();
            vein = null;
            this.handleMacroState(TimiteMacroFeature.MacroState.SelectVein);
            return true;
         }
      }
   }

   private List collectItemsNow() {
      Lazy lazy = lazyValue;
      return (List)lazy.getValue();
   }

   public final float getTimiteMacro() {
      if (this.getMode() < 3) {
         return 1.0F;
      } else {
         Map map = this.getMode() == 3 ? highlite.getLookupMap() : discrite.getLookupMap();
         Iterable entries = map.entrySet();
         int idx = 0;

         for (Object item : entries) {
            Entry entry = (Entry)item;
            String key = (String)entry.getKey();
            int index = ((Number)entry.getValue()).intValue();
            int index2 = RangesKt.coerceAtMost(SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, key.toUpperCase(Locale.ROOT), false, 2, null), index);
            idx += index2;
         }

         return (float)idx / (float)CollectionsKt.sumOfInt(map.values()) % 1.0F;
      }
   }

   private void updateTimiteMacroFallback() {
      if (vein == null) {
         this.handleMacroState(TimiteMacroFeature.MacroState.SelectVein);
      } else {
         TimiteMacroFeature.Vein vein2 = vein;
         if (!this.canVein(vein2)) {
            this.handleVein(vein2);
            List list = this.collectItems(vein2);
            if (list.isEmpty()) {
               primaryLookupCache.put(vein2.getSeed(), Unit.INSTANCE);
               vein = null;
               this.handleMacroState(TimiteMacroFeature.MacroState.SelectVein);
            } else {
               Iterator it = list.iterator();
               if (!it.hasNext()) {
                  throw new NoSuchElementException();
               } else {
                  BlockPos pos = (BlockPos)it.next();
                  int idx = 0;
                  int x = pos.getX();

                  while (it.hasNext()) {
                     BlockPos pos2 = (BlockPos)it.next();
                     idx = pos2.getX();
                     if (x > idx) {
                        x = idx;
                     }
                  }

                  int index = x - 5;
                  Iterable iterable = list;
                  int index2 = index;
                  it = iterable.iterator();
                  if (!it.hasNext()) {
                     throw new NoSuchElementException();
                  } else {
                     pos = (BlockPos)it.next();
                     int index3 = 0;
                     int y = pos.getY();

                     while (it.hasNext()) {
                        BlockPos pos3 = (BlockPos)it.next();
                        index3 = pos3.getY();
                        if (y > index3) {
                           y = index3;
                        }
                     }

                     int index4 = y - 5;
                     iterable = list;
                     int index5 = index4;
                     it = iterable.iterator();
                     if (!it.hasNext()) {
                        throw new NoSuchElementException();
                     } else {
                        pos = (BlockPos)it.next();
                        int index6 = 0;
                        int z = pos.getZ();

                        while (it.hasNext()) {
                           BlockPos pos4 = (BlockPos)it.next();
                           index6 = pos4.getZ();
                           if (z > index6) {
                              z = index6;
                           }
                        }

                        int index7 = z - 5;
                        BlockPos pos5 = new BlockPos(index2, index5, index7);
                        Iterator it2 = list.iterator();
                        if (!it2.hasNext()) {
                           throw new NoSuchElementException();
                        } else {
                           BlockPos pos6 = (BlockPos)it2.next();
                           int index8 = 0;
                           index6 = pos6.getX();

                           while (it2.hasNext()) {
                              BlockPos pos7 = (BlockPos)it2.next();
                              index8 = pos7.getX();
                              if (index6 < index8) {
                                 index6 = index8;
                              }
                           }

                           index = index6 + 5;
                           Iterable iterable2 = list;
                           index2 = index;
                           Iterator it3 = iterable2.iterator();
                           if (!it3.hasNext()) {
                              throw new NoSuchElementException();
                           } else {
                              BlockPos pos8 = (BlockPos)it3.next();
                              int index9 = 0;
                              index6 = pos8.getY();

                              while (it3.hasNext()) {
                                 BlockPos pos9 = (BlockPos)it3.next();
                                 index9 = pos9.getY();
                                 if (index6 < index9) {
                                    index6 = index9;
                                 }
                              }

                              index4 = index6 + 1;
                              Iterable iterable3 = list;
                              index5 = index4;
                              Iterator it4 = iterable3.iterator();
                              if (!it4.hasNext()) {
                                 throw new NoSuchElementException();
                              } else {
                                 BlockPos pos10 = (BlockPos)it4.next();
                                 int index10 = 0;
                                 index6 = pos10.getZ();

                                 while (it4.hasNext()) {
                                    BlockPos pos11 = (BlockPos)it4.next();
                                    index10 = pos11.getZ();
                                    if (index6 < index10) {
                                       index6 = index10;
                                    }
                                 }

                                 int index11 = index6 + 5;
                                 BlockPos pos12 = new BlockPos(index2, index5, index11);
                                 int x2 = pos5.getX();
                                 index6 = pos12.getX();
                                 index10 = pos5.getY();
                                 int y2 = pos12.getY();
                                 int z2 = pos5.getZ();
                                 int z3 = pos12.getZ();
                                 BlockPos pos13 = null;
                                 double value = 0.0;
                                 value = Double.MAX_VALUE;
                                 int index12 = x2;
                                 int index13 = index10;
                                 int index14 = z2;
                                 int index15 = index6;
                                 int index16 = y2;
                                 int index17 = z3;
                                 CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                                 final int[] idx2Box = new int[]{ index };
                                 final double[] doubleValBox = new double[]{ value };
                                 final BlockPos[] pos13Box = new BlockPos[]{ pos13 };
                                 BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index12, index13, index14, index15, index16, index17, mutableBlockEntry -> {
                                     BlockState blockState = mutableBlockEntry.state;
                                     BlockPos pos14 = mutableBlockEntry.pos;
                                     if (currentLookupCache.getIfPresent(pos14) == null
                                        && !ACTIVE_TRACKED_SET.contains(
                                           Reflection.getOrCreateKotlinClass(blockState.getBlock().getClass())
                                        )
                                        && PlayerSpatialUtil.isStandableBlockState(pos14, blockState)) {
                                        BlockState state = mutableBlockEntry.state;
                                        pos14 = mutableBlockEntry.pos;
                                        double value2 = (double)pos14.getY()
                                           + state.getCollisionShape(MinecraftAccessor.getLevel(), pos14).max(Axis.Y);
                                        Vec3 vec = new Vec3((double)pos14.getX() + 0.5, value2, (double)pos14.getZ() + 0.5);
                                        Vec3 vec2 = vec.add(
                                           0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight(), 0.0
                                        );
                                        Iterable iterable4 = list;
                                        if (iterable4 instanceof Collection && ((Collection)iterable4).isEmpty()) {
                                           idx2Box[0] = 0;
                                        } else {
                                           int index18 = 0;

                                           for (Object item : iterable4) {
                                              BlockPos pos15 = (BlockPos)item;
                                              if (Rotation.Companion.applyWithDefaults(
                                                    Rotation.COMPANION,
                                                    pos15,
                                                    4.5,
                                                    vec2,
                                                    true,
                                                    false,
                                                    false,
                                                    false,
                                                    false,
                                                    false,
                                                    false,
                                                    null,
                                                    1968,
                                                    null
                                                 )
                                                 != null) {
                                                 if (++index18 < 0) {
                                                    CollectionsKt.throwCountOverflow();
                                                 }
                                              }
                                           }

                                           idx2Box[0] = index18;
                                        }

                                        int index19 = idx2Box[0];
                                        double value3;
                                        if (index19 == 0) {
                                           value3 = Double.MAX_VALUE;
                                        } else {
                                           Iterator it5 = list.iterator();
                                           if (!it5.hasNext()) {
                                              throw new NoSuchElementException();
                                           }

                                           BlockPos pos16 = (BlockPos)it5.next();
                                           double distance = vec2.distanceTo(WorldUtils.centerOf(pos16));

                                           while (it5.hasNext()) {
                                              BlockPos pos17 = (BlockPos)it5.next();
                                              double distance2 = vec2.distanceTo(WorldUtils.centerOf(pos17));
                                              distance = Math.min(distance, distance2);
                                           }

                                           Iterable iterable5 = list;
                                           double value4 = 0.0;

                                           for (Object item2 : iterable5) {
                                              BlockPos pos18 = (BlockPos)item2;
                                              double value5 = Math.abs(
                                                 vec2.distanceTo(WorldUtils.centerOf(pos18)) - 2.0
                                              );
                                              value4 += value5;
                                           }

                                           double value6 = value4 / (double)list.size();
                                           value3 = vec.distanceTo(MinecraftAccessor.getPlayer().position())
                                              - (double)index19 * 4.0
                                              + value6 * 2.0
                                              + RangesKt.coerceAtLeast(2.0 - distance, 0.0);
                                        }

                                        double value7 = value3;
                                        if (value7 < doubleValBox[0]) {
                                           doubleValBox[0] = value7;
                                           pos13Box[0] = mutableBlockEntry.toImmutablePos();
                                        }
                                     }
                                 });
                                 index = idx2Box[0];
                                 value = doubleValBox[0];
                                 pos13 = pos13Box[0];

                                 targetPos = pos13;
                                 if (pos13 == null) {
                                    primaryLookupCache.put(vein2.getSeed(), Unit.INSTANCE);
                                    vein = null;
                                    this.handleMacroState(TimiteMacroFeature.MacroState.SelectVein);
                                 } else {
                                    this.handleMacroState(TimiteMacroFeature.MacroState.WalkToStand);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void updateTimiteMacroInternal() {
      if (!currentActive) {
         currentActive = true;
         CraftingRecipe craftingRecipe = this.resolveCraftingRecipe();
         String[] strs = new String[]{"Youngite", "Timite", "Obsolite", "Highlite", "Discrite"};
         RiftStorageDepositTask.INSTANCE.handleTarget(
            new RiftStorageDepositTask.Target(CollectionsKt.listOf(strs), craftingRecipe != null ? craftingRecipe.getResultName() : null, craftingRecipe, 0),
            new RiftStorageDepositTask.Settings(((kotlin.jvm.functions.Function0) TimiteMacroFeature::updateTimiteMacroCached), ((kotlin.jvm.functions.Function1) str -> TimiteMacroFeature.handleText((java.lang.String) str)), ((kotlin.jvm.functions.Function0) TimiteMacroFeature::updateTimiteMacroActive))
         );
      } else if (!RiftStorageDepositTask.INSTANCE.isRunning()) {
         currentActive = false;
         this.handleMacroState(TimiteMacroFeature.MacroState.SelectVein);
      }
   }

   public static final Unit collectBlockPos(BlockPos pos, String str) {
      currentLookupCache.put(pos, Unit.INSTANCE);
      targetPos = null;
      INSTANCE.updateTimiteMacroFallback();
      return Unit.INSTANCE;
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getRenderAgingChain() && !ACTIVE_ITEMS.isEmpty()) {
         Iterable iterable = CollectionsKt.zipWithNext(ACTIVE_ITEMS);
         int idx = 0;

         for (Object item : iterable) {
            int index = idx++;
            if (index < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            Pair pair = (Pair)item;
            BlockPos pos = (BlockPos)pair.component1();
            BlockPos pos2 = (BlockPos)pair.component2();
            Color color = index < counter - 1 ? HIGHLIGHT_COLOR : CYAN_COLOR;
            WorldRender3D.INSTANCE
               .handleRenderDEventExtra(
                  render3DEvent,
                  WorldUtils.centerOf(pos),
                  WorldUtils.centerOf(pos2),
                  new Color(color.getRed(), color.getGreen(), color.getBlue(), 220),
                  3.0,
                  false
               );
         }

         iterable = ACTIVE_ITEMS;
         idx = 0;

         for (Object item2 : iterable) {
            int index2 = idx++;
            if (index2 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            BlockPos pos3 = (BlockPos)item2;
            Color color2 = Objects.equals(pos3, activeTargetPos) && macroState == TimiteMacroFeature.MacroState.MineTarget
               ? ACTIVE_HIGHLIGHT_COLOR
               : (Objects.equals(pos3, activeTargetPos) ? AMBER_COLOR : (index2 < counter ? HIGHLIGHT_COLOR : CYAN_COLOR));
            WorldRender3D.INSTANCE
               .handleRenderDEvent(
                  render3DEvent,
                  new AABB(pos3),
                  new Color(color2.getRed(), color2.getGreen(), color2.getBlue(), 28),
                  new Color(color2.getRed(), color2.getGreen(), color2.getBlue(), 145),
                  1.25,
                  false,
                  false
               );
         }
      }
   }


   public static final void handleBlockPosNow(BlockPos pos) {
      BlockMiningController.INSTANCE.updateState();
      if (INSTANCE.getAgingType() == 1 && Objects.equals(CollectionsKt.lastOrNull(ACTIVE_ITEMS), pos)) {
         ACTIVE_ITEMS.removeLast();
         counter = RangesKt.coerceAtLeast(counter - 1, 0);
      }

      Integer ifPresent = (Integer)activeLookupCache.getIfPresent(pos);
      int idx = (ifPresent != null ? ifPresent : 0) + 1;
      if (idx < 3) {
         activeLookupCache.put(pos, idx);
      } else {
         activeLookupCache.invalidate(pos);
         lookupCache.put(pos, Unit.INSTANCE);
      }

      activeTargetPos = null;
      INSTANCE.updateTimiteMacroNext();
   }

   public static final boolean isVein(TimiteMacroFeature.Vein vein2) {
      return primaryLookupCache.getIfPresent(vein2.getSeed()) == null;
   }

   public static enum MacroState {
      Start,
      SelectVein,
      WalkToStand,
      RecolorTarget,
      MineTarget,
      InventoryMaintenance;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }



   public static final class Vein {
      public final BlockPos seed;
      public final Set blocks;

      public Vein(BlockPos seed2, Set blocks2) {
         this.seed = seed2;
         this.blocks = blocks2;
      }

      public Vein(BlockPos pos, Set set, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            set = new LinkedHashSet();
         }

         this(pos, set);
      }

      public final BlockPos getSeed() {
         return this.seed;
      }

      public final Set getBlocks() {
         return this.blocks;
      }

      @Override
      public String toString() {
         return "Vein(seed=" + this.seed + ", blocks=" + this.blocks + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.seed.hashCode();
         return idx * 31 + this.blocks.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TimiteMacroFeature.Vein)) {
            return false;
         } else {
            TimiteMacroFeature.Vein vein2 = (TimiteMacroFeature.Vein)other;
            return (Objects.equals(this.seed, vein2.seed)) && (Objects.equals(this.blocks, vein2.blocks));
         }
      }
   
      public Vein(BlockPos pos) {
         this(pos, (java.util.Set) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}




   public final static class TimiteHudSingletons {
      public static final TimiteMacroFeature.TimiteHudSingletons INSTANCE = new TimiteMacroFeature.TimiteHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-323888613, false, ((kotlin.jvm.functions.Function2) (composer, number) -> TimiteMacroFeature.TimiteHudSingletons.renderTimiteHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderTimiteHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            TimiteHudOverlay.renderTimite(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
