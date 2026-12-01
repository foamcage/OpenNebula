package zip.nebula.client.feature.rift;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.InventoryEvents.AutoItemUseEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.core.Direction;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftWeaponSelector;
import zip.nebula.client.feature.rift.navigation.RiftZone;
public final class LivingMetalMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final LivingMetalMacroFeature INSTANCE = new LivingMetalMacroFeature();
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleLivingMetalMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Living Metal Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> LivingMetalMacroFeature.handleMetalMacroNow(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final AreaRequirement livingCave = new AreaRequirement("Living Cave", ((kotlin.jvm.functions.Function0) () -> LivingMetalMacroFeature.canLivingMetalMacroFeature((LivingMetalMacroFeature)(INSTANCE))));
   public static LivingMetalMacroFeature.MacroState macroState = LivingMetalMacroFeature.MacroState.FindOre;
   public static BlockPos targetPos;
   public static BlockPos activeTargetPos;
   public static BlockPos currentTargetPos;
   public static BlockPos primaryTargetPos;
   public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
   public static final Cache activeLookupCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
   public static final Cache currentLookupCache = Caffeine.newBuilder().expireAfterWrite(10L, TimeUnit.SECONDS).build();
   public static boolean active;
   public static Integer count;
   public static int counter;
   public static final AABB REGION_BOUNDS = new AABB(3.0, 60.0, -220.0, 50.0, 77.0, -152.0);
   public static final AABB ACTIVE_REGION_BOUNDS = new AABB(-32.0, 44.0, -224.0, 60.0, 55.0, -170.0);
   public static final Regex NUMERIC_REGEX = new Regex("^\\+\\d+ Living Metal$");

   private BlockPos matchesBlockPos(BlockPos pos2) {
      Sequence sequence = SequencesKt.filter(
         SequencesKt.filter(
            SequencesKt.map(CollectionsKt.asSequence(BlockPos.betweenClosed(pos2.offset(-6, -6, -6), pos2.offset(6, 2, 6))), ((kotlin.jvm.functions.Function1) pos -> LivingMetalMacroFeature.resolveBlockPosSafe((BlockPos) pos))),
            ((kotlin.jvm.functions.Function1) pos -> LivingMetalMacroFeature.isBlockPos((BlockPos) pos))
         ),
         ((kotlin.jvm.functions.Function1) pos -> LivingMetalMacroFeature.canBlockPosNow(pos2, (BlockPos) pos))
      );
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            BlockPos pos3 = (BlockPos)item;
            double value = WorldUtils.blockDistance(pos3, MinecraftAccessor.getPlayer().blockPosition()) * 2.0
               + WorldUtils.blockDistance(pos3, pos2);

            do {
               Object item2 = it.next();
               BlockPos pos4 = (BlockPos)item2;
               double value2 = WorldUtils.blockDistance(pos4, MinecraftAccessor.getPlayer().blockPosition()) * 2.0
                  + WorldUtils.blockDistance(pos4, pos2);
               if (Double.compare(value, value2) > 0) {
                  item = item2;
                  value = value2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (BlockPos)obj;
   }

   @Subscribe
   private void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
      if (this.canComponent(subTitle.getText())) {
         active = true;
      } else if (active && this.canComponentNow(subTitle.getText())) {
         BlockMiningController.INSTANCE.updateState();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         this.updateMetalMacroActive();
      }
   }

   @Override
   public void onFullPause() {
      this.clearRuntimeState();
   }

   @Override
   public boolean onFailsafeResume() {
      this.resetTransientState();
      return true;
   }

   @Override
   public void resetTransientState() {
      this.clearRuntimeState();
      this.updateMetalMacro();
      this.handleMacroState(LivingMetalMacroFeature.MacroState.Start);
   }

   @Override
   public MacroTravelTask createReturnRoute() {
      return this.getLivingCave();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return livingCave;
   }

   public static final void handleBlockPos(BlockPos pos) {
      INSTANCE.handleBlockPosNow(pos);
   }

   private void updateMetalMacro() {
      activeLookupCache.invalidateAll();
      currentLookupCache.invalidateAll();
   }


   private boolean isMetalMacro() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
         RiftZone riftZone = RiftModule.INSTANCE.getRiftZone();
         RiftZone[] riftZones = new RiftZone[]{RiftZone.LivingCave, RiftZone.LivingStillness};
         if (NebulaRuntime.isPayloadAlt(riftZone, riftZones)) {
            return true;
         }

         String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
         String[] strs = new String[]{"Living Cave", "Living Stillness"};
         if (NebulaRuntime.isPayloadAlt(deferred_text, strs)) {
            return true;
         }
      }

      return false;
   }

   @Subscribe
   private void onAutoItemUseEvent(AutoItemUseEvent autoItemUseEvent) {
      if (autoItemUseEvent.getSource() == AutoItemUseEvent.Source.AUTO_TUBA) {
         if (macroState == LivingMetalMacroFeature.MacroState.MineOre || macroState == LivingMetalMacroFeature.MacroState.WaitForMove) {
            autoItemUseEvent.cancel();
         }
      }
   }

   private boolean canBlockPos(BlockPos pos, BlockPos pos2) {
      return Math.abs(pos2.getX() - pos.getX()) <= 1 && Math.abs(pos2.getY() - pos.getY()) <= 1 && Math.abs(pos2.getZ() - pos.getZ()) <= 1;
   }

   public static final Unit handleMetalMacro(boolean flag) {
      if (flag) {
         HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, counter, false, null, 6, null);
         INSTANCE.updateMetalMacroNext();
         INSTANCE.handleMacroState(LivingMetalMacroFeature.MacroState.FindOre);
      } else {
         NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "No pickaxe found in inventory.");
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      }

      return Unit.INSTANCE;
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (targetPos != null) {
         BlockPos pos = targetPos;
         WorldRender3D.INSTANCE
            .handleRenderDEvent(
               render3DEvent, new AABB(pos), ColorUtil.withAlpha(Color.CYAN, 35), ColorUtil.withAlpha(Color.CYAN, 180), 2.0, false, false
            );
      }

      if (activeTargetPos != null) {
         BlockPos pos2 = activeTargetPos;
         WorldRender3D.INSTANCE
            .handleRenderDEvent(
               render3DEvent,
               new AABB(pos2),
               ColorUtil.withAlpha(Color.YELLOW, 35),
               ColorUtil.withAlpha(Color.YELLOW, 180),
               2.0,
               false,
               false
            );
      }
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf83b40} ({@code Java_zip_nebula_client_IIIIIIlIIlIlIIIlllIlIlIllIIIllllIIIlIllIIIlIllIlIlIIIlIlIlllllII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIIIlIIlIlIIIlllIlIlIllIIIllllIIIlIllIIIlIllIlIlIIIlIlIlllllII}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   public static final void updateMetalMacroNow() {
      INSTANCE.handleMacroState(LivingMetalMacroFeature.MacroState.MineOre);
   }

   @Override
   public void clearRuntimeState() {
      BlockMiningController.INSTANCE.updateState();
      BlockMiningController.INSTANCE.stopTask();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopTask();
      InputController.INSTANCE.releaseAllInputs();
      this.updateMetalMacroNext();
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!this.isMetalMacro()) {
         this.returnOrStop("Not in Living Cave.");
      } else {
         switch (macroState) {
            case Start:
               if (!this.shouldMetalMacro()) {
                  MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
               }
               break;
            case PreparePickaxe:
               return;
            case FindOre:
               this.matchesMetalMacro();
               break;
            case WalkToOre:
               this.updateMetalMacroDirect();
               break;
            case MineOre:
               this.updateMetalMacroFast();
               break;
            case WaitForMove:
               this.updateMetalMacroSafe();
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   private void handleBlockPosNow(BlockPos pos) {
      BlockMiningController.INSTANCE.updateState();
      currentTargetPos = pos;
      targetPos = null;
      activeTargetPos = null;
      lookupCache.invalidateAll();
      Iterable iterable = this.collectItems(pos);

      for (Object item : iterable) {
         BlockPos pos2 = (BlockPos)item;
         lookupCache.put(pos2, Unit.INSTANCE);
      }

      count = !Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.LAPIS_ORE) ? 0 : null;
      this.handleMacroState(LivingMetalMacroFeature.MacroState.WaitForMove);
   }

   private void matchesMetalMacro() {
      this.updateMetalMacroNext();
      AABB bounds = ACTIVE_REGION_BOUNDS.contains(MinecraftAccessor.getPlayer().position()) ? ACTIVE_REGION_BOUNDS : REGION_BOUNDS;
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      double value = 48.0;
      BlockPos pos = null;
      double value2 = 0.0;
      value2 = Double.MAX_VALUE;
      Vec3 vec = eyePosition;
      int idx = (int)value + 1;
      int x = (int)eyePosition.x;
      int y = (int)eyePosition.y;
      int z = (int)eyePosition.z;
      double value3 = value * value;
      int index = x - idx;
      int index2 = y - idx;
      int index3 = z - idx;
      int index4 = x + idx;
      int index5 = y + idx;
      int index6 = z + idx;
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      final double[] doubleVal2Box = new double[]{ value2 };
      final BlockPos[] posBox = new BlockPos[]{ pos };
      BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
          boolean flag;
          label93: {
             BlockState blockState = mutableBlockEntry.state;

             BlockPos pos2 = mutableBlockEntry.pos;
             double value4 = (double)pos2.getX() + 0.5 - vec.x;
             double value5 = (double)pos2.getY() + 0.5 - vec.y;
             double value6 = (double)pos2.getZ() + 0.5 - vec.z;
             if (value4 * value4 + value5 * value5 + value6 * value6 <= value3) {
                if (Objects.equals(blockState.getBlock(), Blocks.LAPIS_ORE)
                   && activeLookupCache.getIfPresent(pos2) == null
                   && bounds.contains(WorldUtils.centerOf(pos2))) {
                   flag = true;
                   break label93;
                }
             }

             flag = false;
          }
          if (flag) {
             BlockPos pos3 = mutableBlockEntry.pos;
             double value7 = INSTANCE.resolveBlockPos(pos3);
             if (value7 < doubleVal2Box[0]) {
                doubleVal2Box[0] = value7;
                posBox[0] = mutableBlockEntry.toImmutablePos();
             }
          }
      });
      value2 = doubleVal2Box[0];
      pos = posBox[0];

      if (pos == null) {
         BlockMiningController.INSTANCE.updateState();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      } else {
         this.handleBlockPosSafe(pos);
         this.handleMacroState(LivingMetalMacroFeature.MacroState.WalkToOre);
      }
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleLivingMetalMacroSetting;
   }

   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      if (currentTargetPos != null) {
         BlockPos pos = currentTargetPos;
         if (Objects.equals(changed.getNewState().getBlock(), Blocks.LAPIS_ORE) && this.canBlockPos(pos, changed.getPos())) {
            lookupCache.invalidate(changed.getPos());
            primaryTargetPos = changed.getPos().immutable();
         } else if (Objects.equals(changed.getPos(), pos) && Objects.equals(changed.getNewState().getBlock(), Blocks.BEDROCK)) {
            count = 0;
         }
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf83b40} ({@code Java_zip_nebula_client_IIIIIIlIIlIlIIIlllIlIlIllIIIllllIIIlIllIIIlIllIlIlIIIlIlIlllllII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIIIlIIlIlIIIlllIlIlIllIIIllllIIIlIllIIIlIllIlIlIIIlIlIlllllII}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   private boolean canComponent(Component component) {
      return StringsKt.trim(NebulaRuntime.parseTextSecondary(component.getString())).toString().startsWith("1/10 1x");
   }

   public static final boolean isBlockPos(BlockPos pos) {
      return currentLookupCache.getIfPresent(pos) == null;
   }

   private double resolveBlockPos(BlockPos pos) {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      int idx = Math.abs(pos.getY() - MinecraftAccessor.getPlayer().blockPosition().getY());
      double distance = WorldUtils.centerOf(pos).distanceTo(vec);
      distance += (double)idx * 8.0;
      if (!this.canBlockPos(pos)) {
         distance += 100.0;
      }

      return distance;
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf83b40} ({@code Java_zip_nebula_client_IIIIIIlIIlIlIIIlllIlIlIllIIIllllIIIlIllIIIlIllIlIlIIIlIlIlllllII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIIIIlIIlIlIIIlllIlIlIllIIIllllIIIlIllIIIlIllIlIlIIIlIlIlllllII}
    * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
   @Override
   public native void onSchedulerBreakStart();

   private void updateMetalMacroSafe() {
      BlockMiningController.INSTANCE.updateState();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      if (currentTargetPos == null) {
         this.handleMacroState(LivingMetalMacroFeature.MacroState.FindOre);
      } else {
         BlockPos pos = currentTargetPos;
         BlockPos pos2 = primaryTargetPos;
         BlockPos pos3 = pos2 != null
               && Objects.equals(WorldUtils.getBlockStateOrCached(pos2).getBlock(), Blocks.LAPIS_ORE)
               && this.canBlockPos(pos, pos2)
            ? pos2
            : this.resolveBlockPosNow(pos);
         if (pos3 != null) {
            this.handleBlockPosSafe(pos3);
            primaryTargetPos = null;
            count = null;
            this.handleMacroState(LivingMetalMacroFeature.MacroState.WalkToOre);
         } else {
            Integer intVal = count;
            if (intVal != null) {
               int idx = intVal.intValue();
               int index = idx + 1;
               count = index;
               NebulaChatLogger.logText(INSTANCE.getMacroName(), "Waited ticks: " + index);
               if (index >= 50) {
                  INSTANCE.updateMetalMacroActive();
               }
            }
         }
      }
   }

   private void updateMetalMacroDirect() {
      if (targetPos == null) {
         this.handleMacroState(LivingMetalMacroFeature.MacroState.FindOre);
      } else {
         BlockPos pos = targetPos;
         if (!Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.LAPIS_ORE)) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.updateMetalMacroNext();
            this.handleMacroState(LivingMetalMacroFeature.MacroState.FindOre);
         } else if (this.hasBlockPos(pos)) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            this.handleMacroState(LivingMetalMacroFeature.MacroState.MineOre);
         } else {
            BlockPos pos2 = activeTargetPos;
            if (activeTargetPos == null) {
               pos2 = this.matchesBlockPos(pos);
            }

            activeTargetPos = pos2;
            if (activeTargetPos == null) {
               activeLookupCache.put(pos.immutable(), Unit.INSTANCE);
               this.updateMetalMacroNext();
               this.handleMacroState(LivingMetalMacroFeature.MacroState.FindOre);
            } else {
               SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(activeTargetPos);
               Vec3 vec = this.resolvePosition(pos);
               WalkSettings walkSettings = new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.6, 0.0, false, 111, null), PathfindingEngine.SneakPolicy.NEVER);
               Runnable task = LivingMetalMacroFeature::updateMetalMacroNow;
               PathfindingEngine.handlePathfindingEngineAlt(
                  PathfindingEngine.INSTANCE,
                  spatialTarget,
                  null,
                  new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> LivingMetalMacroFeature.collectBlockPos(pos, (java.lang.String) str)), 0.5, vec, walkSettings),
                  null,
                  10,
                  null
               );
            }
         }
      }
   }

   private boolean shouldMetalMacro() {
      BlockMiningController.INSTANCE.updateState();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopTask();
      this.updateMetalMacro();
      Integer intVal;
      if (RiftWeaponSelector.matchesItemStack(MinecraftAccessor.getPlayer().getInventory().getSelectedItem())) {
         intVal = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
      } else {
         Iterable intRange = new IntRange(0, 8);
         Iterator it = intRange.iterator();

         intVal = null;
         while (it.hasNext()) {

            Object obj = it.next();
            int idx = ((Number)obj).intValue();
            if (RiftWeaponSelector.matchesItemStack(MinecraftAccessor.getPlayer().getInventory().getItem(idx))) {
               intVal = (Integer)obj;
               break;
            }
         }

      }

      Integer intVal2 = intVal;
      if (intVal2 != null) {
         counter = intVal2;
         HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, counter, false, null, 6, null);
         this.updateMetalMacroNext();
         this.handleMacroState(LivingMetalMacroFeature.MacroState.FindOre);
         return true;
      } else {
         Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
         boolean flag;
         if (itemsFallback instanceof Collection && ((Collection)itemsFallback).isEmpty()) {
            flag = true;
         } else {
            Iterator it2 = itemsFallback.iterator();

            flag = true;
            while (it2.hasNext()) {

               Object item = it2.next();
               ItemStack stack = (ItemStack)item;
               if (RiftWeaponSelector.matchesItemStack(stack)) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "No pickaxe found in inventory.");
            return false;
         } else {
            Iterable intRange2 = new IntRange(0, 8);
            Iterator it3 = intRange2.iterator();

            intVal = null;
            while (it3.hasNext()) {
                  Object item2 = it3.next();
                  int index = ((Number)item2).intValue();
                  if (!MinecraftAccessor.getPlayer().getInventory().getItem(index).isEmpty()) {
                     continue;
                  }

                  intVal = (Integer)item2;
                  break;
               }

            int index2;
            if (intVal != null) {
               index2 = intVal;
            } else {
               Integer selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
               int index3 = selectedSlot.intValue();
               Integer intVal3 = !SkyBlockMenuHelper.INSTANCE.canHandleCount(index3) ? selectedSlot : null;
               index2 = intVal3 != null ? intVal3 : 7;
            }

            counter = index2;
            this.handleMacroState(LivingMetalMacroFeature.MacroState.PreparePickaxe);
            InventoryTaskManager.invokeWithDefaults(
               InventoryTaskManager.INSTANCE,
               new InventoryTaskManager.Contract.ActionEntry(((kotlin.jvm.functions.Function1) objVal -> RiftWeaponSelector.matchesItemStack(((ItemStack)objVal)))),
               counter,
               0,
               false,
               ((kotlin.jvm.functions.Function1) boolVal -> LivingMetalMacroFeature.handleMetalMacro(((java.lang.Boolean) boolVal).booleanValue())),
               12,
               null
            );
            return true;
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   private void handleMacroState(LivingMetalMacroFeature.MacroState macroState2) {
      NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
      macroState = macroState2;
   }

   public LivingMetalMacroFeature() {
      super("Living Metal Macro", RiftModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf83b40}
    * JNI Export: {@code Java_zip_nebula_client_IIIIIIlIIlIlIIIlllIlIlIllIIIllllIIIlIllIIIlIllIlIlIIIlIlIlllllII__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIIIIIlIIlIlIIIlllIlIlIllIIIllllIIIlIllIIIlIllIlIlIIIlIlIlllllII}
    */
   private static native void $obliqa();

   public static final boolean canLivingMetalMacroFeature(LivingMetalMacroFeature livingMetalMacroFeature) {
      return livingMetalMacroFeature.isMetalMacro();
   }

   private boolean canComponentNow(Component component) {
      return NUMERIC_REGEX.matches(StringsKt.trim(NebulaRuntime.parseTextSecondary(component.getString())).toString());
   }

   public RiftReturnAction getLivingCave() {
      return new RiftReturnAction(RiftWarpDestination.THE_BABA_YAGA, "Living Cave", true, ((kotlin.jvm.functions.Function0) () -> LivingMetalMacroFeature.canLivingMetalMacroFeature((LivingMetalMacroFeature)(this))));
   }

   private void updateMetalMacroFast() {
      if (targetPos == null) {
         this.handleMacroState(LivingMetalMacroFeature.MacroState.FindOre);
      } else {
         BlockPos pos = targetPos;
         if (!Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.LAPIS_ORE)) {
            BlockMiningController.INSTANCE.updateState();
            this.updateMetalMacroNext();
            this.handleMacroState(LivingMetalMacroFeature.MacroState.FindOre);
         } else {
            Rotation rotation = Rotation.Companion.applyWithDefaults(
               Rotation.COMPANION,
               pos,
               MinecraftAccessor.getPlayer().blockInteractionRange(),
               null,
               true,
               false,
               false,
               false,
               false,
               false,
               false,
               null,
               2020,
               null
            );
            if (rotation != null
               && Rotation.COMPANION.getRotationSecondary().computeDistance(rotation) < 3.0F
               && MinecraftAccessor.getInstance().hitResult instanceof EntityHitResult) {
               BlockMiningController.INSTANCE.updateState();
               BlockMiningController.INSTANCE.stopTask();
               if (activeTargetPos != null) {
                  BlockPos pos2 = activeTargetPos;
                  currentLookupCache.put(pos2.immutable(), Unit.INSTANCE);
               }

               activeTargetPos = null;
               this.handleMacroState(LivingMetalMacroFeature.MacroState.WalkToOre);
            } else if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != counter) {
               HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, counter, false, null, 6, null);
            } else {
               BlockMiningController.INSTANCE
                  .applyBlockPos(
                     pos,
                     new BlockMiningController.MiningSettings(MinecraftAccessor.getPlayer().blockInteractionRange(), true, 0.6, ((Runnable) () -> LivingMetalMacroFeature.handleBlockPos(pos)), ((Runnable) LivingMetalMacroFeature::updateMetalMacroCached))
                  );
            }
         }
      }
   }

   public static final void updateMetalMacroCached() {
      NebulaChatLogger.logText(INSTANCE.getMacroName(), "Mining Module failed");
      BlockMiningController.INSTANCE.updateState();
      if (activeTargetPos != null) {
         BlockPos pos = activeTargetPos;
         currentLookupCache.put(pos.immutable(), Unit.INSTANCE);
      }

      activeTargetPos = null;
      INSTANCE.handleMacroState(LivingMetalMacroFeature.MacroState.WalkToOre);
   }

   private boolean hasBlockPos(BlockPos pos) {
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
      boolean flag;
      if (hitResult != null) {
         HitResult hitResult2 = hitResult;
         flag = hitResult2 instanceof BlockHitResult && Objects.equals(((BlockHitResult)hitResult2).getBlockPos(), pos);
      } else {
         flag = false;
      }

      return flag;
   }

   private void updateMetalMacroActive() {
      this.updateMetalMacroNext();
      this.handleMacroState(LivingMetalMacroFeature.MacroState.FindOre);
   }

   public static final Unit collectBlockPos(BlockPos pos, String str) {
      activeLookupCache.put(pos.immutable(), Unit.INSTANCE);
      INSTANCE.updateMetalMacroNext();
      INSTANCE.handleMacroState(LivingMetalMacroFeature.MacroState.FindOre);
      return Unit.INSTANCE;
   }

   public static final boolean canBlockPosNow(BlockPos pos, BlockPos pos2) {
      BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos2);
      if (blockStateOrCached.getBlock() instanceof FenceBlock) {
         return false;
      } else {
         VoxelShape collisionShape = blockStateOrCached.getCollisionShape(MinecraftAccessor.getLevel(), pos2);
         double value = collisionShape.max(Axis.Y);
         if (value <= 0.0) {
            return false;
         } else {
            Vec3 vec = new Vec3((double)pos2.getX() + 0.5, (double)pos2.getY() + value, (double)pos2.getZ() + 0.5);
            return PlayerSpatialUtil.isStandableBlock(pos2)
               && Rotation.Companion.applyWithDefaults(
                     Rotation.COMPANION,
                     pos,
                     MinecraftAccessor.getPlayer().blockInteractionRange() - 0.5,
                     vec.add(0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight(), 0.0),
                     true,
                     false,
                     false,
                     false,
                     false,
                     false,
                     false,
                     null,
                     2016,
                     null
                  )
                  != null;
         }
      }
   }

   private boolean canBlockPos(BlockPos pos) {
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(
         RaycastUtil.INSTANCE,
         MinecraftAccessor.getPlayer().getEyePosition(),
         WorldUtils.centerOf(pos),
         false,
         false,
         false,
         false,
         null,
         124,
         null
      );
      return blockHitResult.getType() == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos);
   }

   private Vec3 resolvePosition(BlockPos pos) {
      Rotation rotation = Rotation.Companion.applyWithDefaults(
         Rotation.COMPANION, pos, 10.0, null, true, false, false, false, false, false, false, null, 2020, null
      );
      if (rotation == null) {
         return WorldUtils.centerOf(pos);
      } else {
         Rotation rotation2 = rotation;
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), rotation2, 10.0, false, false, false, false, null, 240, null
         );
         return blockHitResult.getType() == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos) ? blockHitResult.getLocation() : WorldUtils.centerOf(pos);
      }
   }

   private void updateMetalMacroNext() {
      targetPos = null;
      activeTargetPos = null;
      currentTargetPos = null;
      primaryTargetPos = null;
      lookupCache.invalidateAll();
      count = null;
      active = false;
   }

   public static final Unit handleMetalMacroNow(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   private List collectItems(BlockPos pos) {
      List list = new ArrayList();

      for (int i = -1; i < 2; i++) {
         for (int j = -1; j < 2; j++) {
            for (int k = -1; k < 2; k++) {
               BlockPos pos2 = pos.offset(i, j, k).immutable();
               if (Objects.equals(WorldUtils.getBlockStateOrCached(pos2).getBlock(), Blocks.LAPIS_ORE)) {
                  list.add(pos2);
               }
            }
         }
      }

      return list;
   }

   private void handleBlockPosSafe(BlockPos pos) {
      if (!Objects.equals(targetPos, pos)) {
         currentLookupCache.invalidateAll();
      }

      targetPos = pos;
   }

   private BlockPos resolveBlockPosNow(BlockPos pos) {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      BlockPos pos2 = null;
      double MAX_VALUE = Double.MAX_VALUE;

      for (int i = -1; i < 2; i++) {
         for (int j = -1; j < 2; j++) {
            for (int k = -1; k < 2; k++) {
               BlockPos pos3 = pos.offset(i, j, k);
               if (lookupCache.getIfPresent(pos3) == null && Objects.equals(WorldUtils.getBlockStateOrCached(pos3).getBlock(), Blocks.LAPIS_ORE)) {
                  double value = WorldUtils.distanceFromCorner(pos3, vec);
                  if (value < MAX_VALUE) {
                     pos2 = pos3;
                     MAX_VALUE = value;
                  }
               }
            }
         }
      }

      return pos2;
   }

   public static final BlockPos resolveBlockPosSafe(BlockPos pos) {
      return pos.immutable();
   }


   public static enum MacroState {
      Start,
      PreparePickaxe,
      FindOre,
      WalkToOre,
      MineOre,
      WaitForMove;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }




   
}
