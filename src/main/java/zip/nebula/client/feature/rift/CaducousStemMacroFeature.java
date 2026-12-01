package zip.nebula.client.feature.rift;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.DropsPickerTask;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.KeyMovementController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.rift.farming.CaducousStemHudOverlay;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
public final class CaducousStemMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final CaducousStemMacroFeature INSTANCE = new CaducousStemMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleCaducousStemSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Caducous Stem", null, ((kotlin.jvm.functions.Function1) boolVal -> CaducousStemMacroFeature.handleStemMacro(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final DropdownSetting modeDelegate;
   public static final MacroStatsTracker.NamedEntry collectedStat = INSTANCE.getSessionStats().getText("Collected");
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Caducous Stem Stats", null, ((kotlin.jvm.functions.Function0) CaducousStemMacroFeature::shouldStemMacro), null, CaducousStemMacroFeature.CaducousHudSingletons.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final AreaRequirement dreadfarm = new AreaRequirement("Dreadfarm", ((kotlin.jvm.functions.Function0) () -> CaducousStemMacroFeature.canCaducousStemMacroFeature((CaducousStemMacroFeature)(INSTANCE))));
   public static CaducousStemMacroFeature.MacroState macroState = CaducousStemMacroFeature.MacroState.Start;
   public static CaducousStemMacroFeature.StemTarget stemTarget;
   public static BlockPos targetPos;
   public static int counter;
   public static boolean active;
   public static RotationHandle rotationHandle;
   public static final KeyMovementController strafeTimer = new KeyMovementController();
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
   public static final List ACTIVE_ITEMS = new ArrayList();
   public static final Set TRACKED_SET = new LinkedHashSet();
   public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();

   public static final void resetStemMacro() {
      collectedStat.applyDistance(1.0);
      ACTIVE_ITEMS.clear();
      INSTANCE.updateStemMacroSafe();
      INSTANCE.handleMacroState(CaducousStemMacroFeature.MacroState.FindStem);
   }

   private void handleStemTarget(CaducousStemMacroFeature.StemTarget stemTarget2) {
      if (this.resolveRotation(this.resolveBlockPos(), MinecraftAccessor.getPlayer().getEyePosition()) != null) {
         NebulaChatLogger.logText(this.getMacroName(), "Cancelling walking and attacking");
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         this.handleMacroState(CaducousStemMacroFeature.MacroState.AttackLevel);
      } else {
         BlockPos pos = targetPos;
         if (targetPos == null) {
            pos = this.matchesBlockPos(stemTarget2, this.resolveBlockPos());
         }

         BlockPos pos2 = pos;
         if (pos2 == null) {
            lookupCache.put(stemTarget2.getBase(), Unit.INSTANCE);
            this.updateStemMacroSafe();
            this.handleMacroState(CaducousStemMacroFeature.MacroState.FindStem);
         } else {
            targetPos = pos2;
            SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos2);
            Vec3 vec = WorldUtils.centerOf(this.resolveBlockPos());
            WalkSettings walkSettings = new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.75, 0.0, false, 111, null), PathfindingEngine.SneakPolicy.NEVER);
            Runnable task = () -> CaducousStemMacroFeature.handleBlockPosNow(pos2);
            PathfindingEngine.handlePathfindingEngineAlt(
               PathfindingEngine.INSTANCE,
               spatialTarget,
               null,
               new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> CaducousStemMacroFeature.collectBlockPosAlt(pos2, (java.lang.String) str)), 0.4, vec, walkSettings),
               null,
               10,
               null
            );
         }
      }
   }

   private boolean canBlockStateSerializer(BlockState blockState) {
      Block block = blockState.getBlock();
      return Objects.equals(block, Blocks.ROSE_BUSH) || Objects.equals(block, Blocks.SUNFLOWER);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (stemTarget != null) {
         CaducousStemMacroFeature.StemTarget stemTarget2 = stemTarget;
         Iterator it = stemTarget2.getLevelsTopDown().iterator();
         int idx = 0;

         while (it.hasNext()) {
            int index = idx++;
            BlockPos pos = (BlockPos)it.next();
            Color color = index == counter ? Color.YELLOW : Color.CYAN;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               new AABB(pos),
               ColorUtil.withAlpha(color, 45),
               ColorUtil.withAlpha(color, 140),
               0.0,
               false,
               false,
               8,
               null
            );
         }
      }
   }

   public static final boolean shouldStemMacro() {
      return INSTANCE.getShowHud();
   }

   private boolean shouldStemMacroNow() {
      String[] strs = new String[]{"Wand of Farming"};
      Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
      if (intVal == null) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "You must have a Wand of Farming in your hotbar to use this macro.");
         return false;
      } else {
         HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, null, 6, null);
         this.handleMacroState(CaducousStemMacroFeature.MacroState.FindStem);
         return true;
      }
   }

   private void handleStemTargetNow(CaducousStemMacroFeature.StemTarget stemTarget2) {
      BlockPos pos = stemTarget2.getBase().below();
      SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos);
      Vec3 vec = WorldUtils.topCenterOf(pos);
      WalkSettings walkSettings = new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.75, 0.0, false, 111, null), PathfindingEngine.SneakPolicy.NEVER);
      Runnable task = CaducousStemMacroFeature::updateStemMacroStep;
      PathfindingEngine.handlePathfindingEngineAlt(
         PathfindingEngine.INSTANCE,
         spatialTarget,
         null,
         new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> CaducousStemMacroFeature.collectStemTarget(stemTarget2, (java.lang.String) str)), 0.5, vec, walkSettings),
         null,
         10,
         null
      );
      this.handleBlockPos(pos);
   }

   private CaducousStemMacroFeature.StemTarget resolveStemTarget() {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      double value = 60.0;
      Object blocks = new Block[]{Blocks.ROSE_BUSH};
      Function2 isAnyBlock = BlockQueryUtil.isAnyBlock(((Block[]) blocks));
      List list = new ArrayList();
      Vec3 vec2 = vec;
      int idx = (int)value + 1;
      int x = (int)vec.x;
      int y = (int)vec.y;
      int z = (int)vec.z;
      double value2 = value * value;
      int index = x - idx;
      int index2 = y - idx;
      int index3 = z - idx;
      int index4 = x + idx;
      int index5 = y + idx;
      int index6 = z + idx;
      CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
      BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
          BlockState blockState = mutableBlockEntry.state;
          BlockPos pos2 = mutableBlockEntry.pos;
          double value3 = (double)pos2.getX() + 0.5 - vec2.x;
          double value4 = (double)pos2.getY() + 0.5 - vec2.y;
          double value5 = (double)pos2.getZ() + 0.5 - vec2.z;
          if (value3 * value3 + value4 * value4 + value5 * value5 <= value2 && (Boolean)isAnyBlock.invoke(pos2, blockState)) {
             list.add(mutableBlockEntry.toImmutablePos());
          }
      });

      Sequence sequence = SequencesKt.mapNotNull(
         SequencesKt.filter(
            SequencesKt.distinct(SequencesKt.mapNotNull(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) (_a0) -> CaducousStemMacroFeature.resolveBlockPos((CaducousStemMacroFeature)(this), ((BlockPos) _a0))))),
            ((kotlin.jvm.functions.Function1) pos -> CaducousStemMacroFeature.isBlockPos((BlockPos) pos))
         ),
         ((kotlin.jvm.functions.Function1) (_a0) -> CaducousStemMacroFeature.resolveStemTarget((CaducousStemMacroFeature)(this), ((BlockPos) _a0)))
      );
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         blocks = it.next();
         if (!it.hasNext()) {
            obj = blocks;
         } else {
            Object stemTarget2 = (blocks);
            double value6 = WorldUtils.distanceFromCorner(((CaducousStemMacroFeature.StemTarget) stemTarget2).getBase(), vec);

            do {
               Object item = it.next();
               CaducousStemMacroFeature.StemTarget stemTarget3 = (CaducousStemMacroFeature.StemTarget)item;
               double value7 = WorldUtils.distanceFromCorner(stemTarget3.getBase(), vec);
               if (Double.compare(value6, value7) > 0) {
                  blocks = item;
                  value6 = value7;
               }
            } while (it.hasNext());

            obj = blocks;
         }
      }

      return (CaducousStemMacroFeature.StemTarget)obj;
   }

   private void updateStemMacro() {
      if (rotationHandle != null) {
         rotationHandle.processTarget();
      }

      rotationHandle = null;
   }

   @Override
   public void onFullPause() {
      this.clearRuntimeState();
   }

   public static final BlockPos resolveBlockPos(CaducousStemMacroFeature caducousStemMacroFeature, BlockPos pos) {
      return caducousStemMacroFeature.resolveBlockPos(pos);
   }

   @Override
   public boolean onFailsafeResume() {
      this.resetTransientState();
      return true;
   }

   @Override
   public void resetTransientState() {
      this.clearRuntimeState();
      lookupCache.invalidateAll();
      this.handleMacroState(CaducousStemMacroFeature.MacroState.Start);
   }

   @Override
   public MacroTravelTask createReturnRoute() {
      return this.getDreadfarm();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return dreadfarm;
   }

   public static final void updateStemMacroNow() {
      INSTANCE.updateStemMacroFast();
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      switch (macroState) {
         case Start:
            this.updateStemMacroNext();
            break;
         case FindStem:
            this.updateStemMacroLocal();
            break;
         case MoveToStem:
            this.updateStemMacroHelper();
            break;
         case AttackLevel:
            this.updateStemMacroFallback();
            break;
         case WaitForDrops:
            this.updateStemMacroCached();
            break;
         case CollectDrops:
            this.updateStemMacroInternal();
            strafeTimer.releaseMovementKeys(true);
            if (!DropsPickerTask.INSTANCE.isRunning()) {
               this.updateStemMacroSafe();
               this.handleMacroState(CaducousStemMacroFeature.MacroState.FindStem);
            }
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   public static final CaducousStemMacroFeature.StemTarget resolveStemTarget(CaducousStemMacroFeature caducousStemMacroFeature, BlockPos pos) {
      return caducousStemMacroFeature.resolveStemTarget(pos);
   }

   public final boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean matchesStemTarget(CaducousStemMacroFeature.StemTarget stemTarget2, BlockPos pos, BlockPos pos2) {
      return !TRACKED_SET.contains(pos2)
         && WorldUtils.horizontalBlockDistance(pos2, stemTarget2.getBase()) > 1.5
         && PlayerSpatialUtil.isStandableBlock(pos2)
         && INSTANCE.collectBlockPos(pos2, pos);
   }


   private boolean collectBlockPos(BlockPos pos, BlockPos pos2) {
      return this.resolveRotation(pos2, WorldUtils.topCenterOf(pos).add(0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight(), 0.0))
         != null;
   }

   private void updateStemMacroSafe() {
      this.updateStemMacroInternal();
      stemTarget = null;
      targetPos = null;
      counter = 0;
      ACTIVE_ITEMS.clear();
      strafeTimer.releaseMovementKeys(true);
   }

   public static final boolean hasItemEntity(ItemEntity itemEntity) {
      return MinecraftAccessor.getLevel().getEntity(itemEntity.getId()) != null
         && Objects.equals(SkyBlockItemUtils.resolveText(itemEntity.getItem()), "CADUCOUS_STEM");
   }

   private List collectItems(BlockPos pos) {
      List list = new ArrayList();

      for (BlockPos pos2 = pos; this.canBlockPos(pos2); pos2 = pos2.above()) {
         list.add(pos2);
      }

      return list;
   }

   private void handleBlockPos(BlockPos pos) {
      if (Objects.equals(MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()), pos)) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         this.handleMacroState(CaducousStemMacroFeature.MacroState.AttackLevel);
         rotationHandle = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(pos),
            new AimSettings(0.75),
            false,
            4,
            null
         );
      }
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfb9f20} ({@code Java_zip_nebula_client_lIIllIllIIlIllIIlIIlIlIIlIllIIIlIIIlIllllIIlIlllIIIIIIlIIllIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIIllIllIIlIllIIlIIlIlIIlIllIIIlIIIlIllllIIlIlllIIIIIIlIIllIIlIl}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();

   private CaducousStemMacroFeature.StemTarget resolveStemTarget(BlockPos pos) {
      if (!Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.ROSE_BUSH)) {
         return null;
      } else {
         List list = CollectionsKt.toMutableList(CollectionsKt.asReversed(this.collectItems(pos.above())));
         list.add(pos);
         return new CaducousStemMacroFeature.StemTarget(pos, list, WorldUtils.centerOf(pos).add(0.0, 1.0, 0.0));
      }
   }



   public RiftReturnAction getDreadfarm() {
      return new RiftReturnAction(RiftWarpDestination.THE_BABA_YAGA, "Dreadfarm", ((kotlin.jvm.functions.Function0) () -> CaducousStemMacroFeature.canCaducousStemMacroFeature((CaducousStemMacroFeature)(this))));
   }

   @Override
   public void clearRuntimeState() {
      this.updateStemMacroInternal();
      stemTarget = null;
      targetPos = null;
      TRACKED_SET.clear();
      counter = 0;
      ACTIVE_ITEMS.clear();
      DropsPickerTask.INSTANCE.stopIfRunning();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.updateStemMacro();
      RotationController.INSTANCE.stopTask();
      strafeTimer.releaseMovementKeys(true);
      InputController.INSTANCE.releaseAllInputs();
   }

   public static final Unit collectBlockPosAlt(BlockPos pos, String str) {
      TRACKED_SET.add(pos);
      targetPos = null;
      INSTANCE.handleMacroState(CaducousStemMacroFeature.MacroState.MoveToStem);
      return Unit.INSTANCE;
   }

   public static final Unit handleStemMacro(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   private Integer resolveStemTargetAlt(CaducousStemMacroFeature.StemTarget stemTarget2) {
      Iterable indices = CollectionsKt.getIndices(stemTarget2.getLevelsTopDown());
      Iterator it = indices.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            int idx = ((Number)item).intValue();
            idx = ((BlockPos)stemTarget2.getLevelsTopDown().get(idx)).getY();

            do {
               Object item2 = it.next();
               int index = ((Number)item2).intValue();
               index = ((BlockPos)stemTarget2.getLevelsTopDown().get(index)).getY();
               if (idx < index) {
                  item = item2;
                  idx = index;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (Integer)obj;
   }

   private Rotation resolveRotation(BlockPos pos, Vec3 vec) {
      return Rotation.Companion.applyWithDefaults(
         Rotation.COMPANION, pos, 3.75, vec, false, false, false, false, false, false, false, null, 2040, null
      );
   }

   public final MacroStatsTracker.NamedEntry getCollectedStat() {
      return collectedStat;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleCaducousStemSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfb9f20} ({@code Java_zip_nebula_client_lIIllIllIIlIllIIlIIlIlIIlIllIIIlIIIlIllllIIlIlllIIIIIIlIIllIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIIllIllIIlIllIIlIIlIlIIlIllIIIlIIIlIllllIIlIlllIIIIIIlIIllIIlIl}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   private int getMode() {
      return ((Number)modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   private BlockPos matchesBlockPos(CaducousStemMacroFeature.StemTarget stemTarget2, BlockPos pos2) {
      Sequence sequence = SequencesKt.filter(
         SequencesKt.map(
            CollectionsKt.asSequence(BlockPos.betweenClosed(stemTarget2.getBase().offset(-3, -2, -3), stemTarget2.getBase().offset(3, -1, 3))),
            ((kotlin.jvm.functions.Function1) pos -> CaducousStemMacroFeature.resolveBlockPosNow((BlockPos) pos))
         ),
         ((kotlin.jvm.functions.Function1) pos -> CaducousStemMacroFeature.matchesStemTarget(stemTarget2, pos2, (BlockPos) pos))
      );
      Comparator entryComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BlockPos cmpPos = (BlockPos)_cmpA1;
         Comparable cmpComparable = WorldUtils.horizontalBlockDistance(cmpPos, (pos2));
         cmpPos = (BlockPos)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, WorldUtils.horizontalBlockDistance(cmpPos, (pos2)));
      });
      return (BlockPos)SequencesKt.minWithOrNull(sequence, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         int cmpIdx = (entryComparator).compare(_cmpA2, _cmpB2);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            BlockPos cmpPos2 = (BlockPos)_cmpA2;
            Comparable cmpComparable3 = WorldUtils.distanceFromCorner(cmpPos2, MinecraftAccessor.getPlayer().position());
            cmpPos2 = (BlockPos)_cmpB2;
            Comparable cmpComparable22 = cmpComparable3;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, WorldUtils.distanceFromCorner(cmpPos2, MinecraftAccessor.getPlayer().position()));
         }

         return cmpIdx2;
      }));
   }

   public static final Unit collectStemTarget(CaducousStemMacroFeature.StemTarget stemTarget2, String str) {
      lookupCache.put(stemTarget2.getBase(), Unit.INSTANCE);
      INSTANCE.updateStemMacroSafe();
      INSTANCE.handleMacroState(CaducousStemMacroFeature.MacroState.FindStem);
      return Unit.INSTANCE;
   }

   private void handleMacroState(CaducousStemMacroFeature.MacroState macroState2) {
      NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
      macroState = macroState2;
   }

   private void updateStemMacroDirect() {
      if (targetPos != null) {
         BlockPos pos = targetPos;
         Set set = TRACKED_SET;
         set.add(pos);
      }

      targetPos = null;
      this.handleMacroState(CaducousStemMacroFeature.MacroState.MoveToStem);
   }

   private void updateStemMacroFast() {
      if (macroState == CaducousStemMacroFeature.MacroState.AttackLevel) {
         this.updateStemMacroInternal();
         this.updateStemMacroDirect();
      }
   }


   public static final void handleBlockPosNow(BlockPos pos) {
      if (INSTANCE.resolveRotation(INSTANCE.resolveBlockPos(), MinecraftAccessor.getPlayer().getEyePosition()) != null) {
         INSTANCE.handleMacroState(CaducousStemMacroFeature.MacroState.AttackLevel);
      } else {
         TRACKED_SET.add(pos);
         targetPos = null;
         INSTANCE.handleMacroState(CaducousStemMacroFeature.MacroState.MoveToStem);
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfb9f20} ({@code Java_zip_nebula_client_lIIllIllIIlIllIIlIIlIlIIlIllIIIlIIIlIllllIIlIlllIIIIIIlIIllIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIIllIllIIlIllIIlIIlIlIIlIllIIIlIIIlIllllIIlIlllIIIIIIlIIllIIlIl}
    * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
   @Override
   public native void onSchedulerBreakStart();

   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      Packet packet = receive.getPacket();
      if (packet instanceof ClientboundBlockUpdatePacket) {
         ClientboundBlockUpdatePacket clientboundBlockUpdatePacket = (packet instanceof ClientboundBlockUpdatePacket ? (ClientboundBlockUpdatePacket)packet : null);
         NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> CaducousStemMacroFeature.handleClientboundBlockUpdatePacket(clientboundBlockUpdatePacket)));
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }









   private boolean isStemMacro() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
         String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
         String[] strs = new String[]{"Dreadfarm", "West Village"};
         if (NebulaRuntime.isPayloadAlt(deferred_text, strs)) {
            return true;
         }
      }

      return false;
   }



   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   @Subscribe
   private void onEntityTrackEvent(EntityTrackEvent entityTrackEvent) {
      Entity entity = entityTrackEvent.getEntity();
      if (entity instanceof ItemEntity) {
         ItemEntity itemEntity = (entity instanceof ItemEntity ? (ItemEntity)entity : null);
         if (stemTarget != null) {
            CaducousStemMacroFeature.StemTarget stemTarget2 = stemTarget;
            if (!(itemEntity.position().distanceTo(stemTarget2.getCenter()) > 4.0)) {
               this.handleItemEntity(itemEntity);
            }
         }
      }
   }

   private void updateStemMacroCached() {
      this.updateStemMacroInternal();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopTask();
      strafeTimer.releaseMovementKeys(true);
      if (stemTarget == null) {
         this.handleMacroState(CaducousStemMacroFeature.MacroState.FindStem);
      } else {
         CaducousStemMacroFeature.StemTarget stemTarget2 = stemTarget;
         Vec3 center = stemTarget2.getCenter();
         double value = 4.0;
         AABB bounds = new AABB(
            center.x - value - (double)1,
            center.y - value - (double)1,
            center.z - value - (double)1,
            center.x + value + (double)1,
            center.y + value + (double)1,
            center.z + value + (double)1
         );
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Sequence sequence2 = SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filter(sequence, CaducousStemMacroFeature.ItemEntityFilter.INSTANCE), new CaducousStemMacroFeature.ConditionPredicate(center, value)),
            ((kotlin.jvm.functions.Function1) itemEntity -> CaducousStemMacroFeature.hasItemEntity((ItemEntity) itemEntity))
         );

         for (Object item : KotlinResultUtils.iterable(sequence2)) {
            ItemEntity itemEntity2 = (ItemEntity)item;
            this.handleItemEntity(itemEntity2);
         }

         if (!ACTIVE_ITEMS.isEmpty()) {
            this.handleMacroState(CaducousStemMacroFeature.MacroState.CollectDrops);
            List list = CollectionsKt.toMutableList(ACTIVE_ITEMS);
            DropsPickerTask.INSTANCE.processTargetPrimary(new DropsPickerTask.DropsPickerTarget(list), new DropsPickerTask.DropsPickerSettings(true, ((Runnable) CaducousStemMacroFeature::resetStemMacro)));
         } else {
            if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
               this.updateStemMacroSafe();
               this.handleMacroState(CaducousStemMacroFeature.MacroState.FindStem);
            }
         }
      }
   }

   private void updateStemMacroActive() {
      this.updateStemMacroInternal();
      timeoutTimer.reset();
      this.handleMacroState(CaducousStemMacroFeature.MacroState.WaitForDrops);
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      this.updateStemMacro();
      RotationController.INSTANCE.stopTask();
      strafeTimer.releaseMovementKeys(true);
   }

   public CaducousStemMacroFeature() {
      super("Caducous Stem Macro", RiftModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CaducousStemMacroFeature.class, "mode", "getMode()I", 0),
         new PropertyReference1Impl(CaducousStemMacroFeature.class, "showHud", "getShowHud()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Side Walk", "Top Down"};
      modeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Mode", "Side Walk attacks from adjacent blocks. Top Down stands in the stem column and jump-attacks.", strs, null, null, 48, null
      );
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfb9f20}
    * JNI Export: {@code Java_zip_nebula_client_lIIllIllIIlIllIIlIIlIlIIlIllIIIlIIIlIllllIIlIlllIIIIIIlIIllIIlIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIIllIllIIlIllIIlIIlIlIIlIllIIIlIIIlIllllIIlIlllIIIIIIlIIllIIlIl}
    */
   private static native void $obliqa();

   public static final boolean isBlockPos(BlockPos pos) {
      return lookupCache.getIfPresent(pos) == null;
   }

   private BlockPos resolveBlockPos(BlockPos pos) {
      if (!Objects.equals(WorldUtils.getBlockStateOrCached(pos).getBlock(), Blocks.ROSE_BUSH)) {
         return null;
      } else {
         return Objects.equals(WorldUtils.getBlockStateOrCached(pos.below()).getBlock(), Blocks.ROSE_BUSH) ? pos.below() : pos;
      }
   }

   public final String getText() {
      return switch (macroState) {
         case Start -> "Starting";
         case FindStem -> "Finding stem";
         case MoveToStem -> "Moving to stem";
         case AttackLevel -> "Breaking stem";
         case WaitForDrops -> "Waiting for drops";
         case CollectDrops -> "Collecting stems";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final boolean canCaducousStemMacroFeature(CaducousStemMacroFeature caducousStemMacroFeature) {
      return caducousStemMacroFeature.isStemMacro();
   }

   private void updateStemMacroNext() {
      if (!this.isStemMacro()) {
         this.returnOrStop("Not in Dreadfarm.");
      } else {
         if (!this.shouldStemMacroNow()) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
         }
      }
   }

   private void handleStemTargetSafe(CaducousStemMacroFeature.StemTarget stemTarget2) {
      if (MinecraftAccessor.getPlayer().onGround()
         && !Objects.equals(MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()), stemTarget2.getBase().below())) {
         this.handleMacroState(CaducousStemMacroFeature.MacroState.MoveToStem);
      } else {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         KeyMovementController.applyKeyStatesDefault(strafeTimer, null, null, null, null, true, null, null, 111, null);
         Integer intVal = this.resolveStemTargetAlt(stemTarget2);
         if (intVal != null) {
            int idx = intVal.intValue();
            counter = idx;
            BlockPos pos = stemTarget2.getBase().below();
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
            HitResult hitResult2 = MinecraftAccessor.getInstance().hitResult;
            if ((hitResult2 != null ? hitResult2.getType() : null) != Type.BLOCK || !Objects.equals(blockHitResult != null ? blockHitResult.getBlockPos() : null, pos)) {
               rotationHandle = RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new BlockAim(pos),
                  new AimSettings(0.75, true, false, null, null, null, 60, null),
                  false,
                  4,
                  null
               );
            }

            InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
            active = true;
         } else {
            this.updateStemMacroInternal();
            this.updateStemMacroActive();
         }
      }
   }

   private BlockPos resolveBlockPos() {
      return (BlockPos)stemTarget.getLevelsTopDown().get(counter);
   }

   public static final BlockPos resolveBlockPosNow(BlockPos pos) {
      return pos.immutable();
   }

   private void updateStemMacroFallback() {
      if (stemTarget == null) {
         this.updateStemMacroInternal();
         this.handleMacroState(CaducousStemMacroFeature.MacroState.FindStem);
      } else {
         CaducousStemMacroFeature.StemTarget stemTarget2 = stemTarget;
         if (counter >= stemTarget2.getLevelsTopDown().size()) {
            this.updateStemMacroInternal();
            this.updateStemMacroActive();
         } else if (this.getMode() == 1) {
            this.handleStemTargetSafe(stemTarget2);
         } else {
            Integer intVal = this.resolveStemTargetAlt(stemTarget2);
            if (intVal == null) {
               this.updateStemMacroInternal();
               this.updateStemMacroActive();
            } else {
               int idx = counter;
               if (intVal != idx) {
                  this.updateStemMacroInternal();
                  counter = intVal;
                  targetPos = null;
                  this.handleMacroState(CaducousStemMacroFeature.MacroState.MoveToStem);
               } else {
                  BlockPos pos = this.resolveBlockPos();
                  if (!this.canBlockPos(pos)) {
                     this.updateStemMacroInternal();
                  } else {
                     PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                     Rotation rotation = this.resolveRotation(pos, MinecraftAccessor.getPlayer().getEyePosition());
                     HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                     BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
                     if (rotation != null) {
                        HitResult hitResult2 = MinecraftAccessor.getInstance().hitResult;
                        if ((hitResult2 != null ? hitResult2.getType() : null) == Type.BLOCK
                           && Objects.equals(blockHitResult != null ? blockHitResult.getBlockPos() : null, pos)) {
                           if (Objects.equals(blockHitResult.getBlockPos(), pos)) {
                              InputController.INSTANCE.pressKey(MinecraftAccessor.getInstance().options.keyAttack);
                              active = true;
                           } else {
                              this.updateStemMacroInternal();
                           }

                           return;
                        }
                     }

                     this.updateStemMacroInternal();
                     if (rotation != null) {
                        rotationHandle = RotationController.invokeWithDefaults(
                           RotationController.INSTANCE,
                           new BlockAim(pos, 3.75),
                           new AimSettings(0.75, true, false, null, ((Runnable) CaducousStemMacroFeature::updateStemMacroNow), null, 44, null),
                           false,
                           4,
                           null
                        );
                     } else {
                        this.updateStemMacroDirect();
                     }
                  }
               }
            }
         }
      }
   }

   private void handleItemEntity(ItemEntity itemEntity) {
      Iterable iterable = ACTIVE_ITEMS;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         label43: {
            for (Object item : iterable) {
               ItemEntity itemEntity2 = (ItemEntity)item;
               if (itemEntity2.getId() == itemEntity.getId()) {
                  flag = true;
                  break label43;
               }
            }

            flag = false;
         }
      }

      if (!flag) {
         ACTIVE_ITEMS.add(itemEntity);
      }
   }

   private void updateStemMacroInternal() {
      if (active) {
         InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
         active = false;
      }
   }

   private void updateStemMacroLocal() {
      CaducousStemMacroFeature.StemTarget stemTarget2 = this.resolveStemTarget();
      if (stemTarget2 == null) {
         InputController.INSTANCE.releaseMovementKeys();
      } else {
         stemTarget = stemTarget2;
         targetPos = null;
         TRACKED_SET.clear();
         counter = 0;
         ACTIVE_ITEMS.clear();
         this.handleMacroState(CaducousStemMacroFeature.MacroState.MoveToStem);
      }
   }

   public static final void handleClientboundBlockUpdatePacket(ClientboundBlockUpdatePacket clientboundBlockUpdatePacket) {
      if (stemTarget != null) {
         CaducousStemMacroFeature.StemTarget stemTarget2 = stemTarget;
         if (INSTANCE.getMode() == 1) {
            if (stemTarget2.getLevelsTopDown().contains(clientboundBlockUpdatePacket.getPos())) {
               if (!INSTANCE.canBlockStateSerializer(clientboundBlockUpdatePacket.getBlockState())) {
                  NebulaChatLogger.logText(
                     INSTANCE.getMacroName(), "Stem " + stemTarget2.getBase() + ", top-down level " + clientboundBlockUpdatePacket.getPos() + " got block update"
                  );
                  stemTarget2.getLevelsTopDown().remove(clientboundBlockUpdatePacket.getPos());
                  if (Objects.equals(clientboundBlockUpdatePacket.getPos(), stemTarget2.getBase())) {
                     INSTANCE.updateStemMacroActive();
                  } else {
                     Integer intVal = INSTANCE.resolveStemTargetAlt(stemTarget2);
                     if (intVal != null) {
                        int idx = intVal.intValue();
                        counter = idx;
                     } else {
                        INSTANCE.updateStemMacroActive();
                     }
                  }
               }
            }
         } else if (Objects.equals(clientboundBlockUpdatePacket.getPos(), CollectionsKt.getOrNull(stemTarget2.getLevelsTopDown(), counter))) {
            if (!INSTANCE.canBlockStateSerializer(clientboundBlockUpdatePacket.getBlockState())) {
               NebulaChatLogger.logText(INSTANCE.getMacroName(), "Stem " + stemTarget2.getBase() + ", level " + counter + " got block update");
               INSTANCE.updateStemMacroInternal();
               stemTarget2.getLevelsTopDown().remove(clientboundBlockUpdatePacket.getPos());
               Integer intVal2 = INSTANCE.resolveStemTargetAlt(stemTarget2);
               if (intVal2 != null) {
                  int index = intVal2.intValue();
                  counter = index;
                  INSTANCE.handleMacroState(CaducousStemMacroFeature.MacroState.MoveToStem);
               } else {
                  INSTANCE.updateStemMacroActive();
               }
            }
         }
      }
   }

   private void updateStemMacroHelper() {
      this.updateStemMacro();
      if (stemTarget == null) {
         this.handleMacroState(CaducousStemMacroFeature.MacroState.FindStem);
      } else {
         CaducousStemMacroFeature.StemTarget stemTarget2 = stemTarget;
         if (counter >= stemTarget2.getLevelsTopDown().size()) {
            this.updateStemMacroActive();
         } else {
            switch (this.getMode()) {
               case 0:
                  this.handleStemTarget(stemTarget2);
                  break;
               case 1:
                  this.handleStemTargetNow(stemTarget2);
                  break;
               default:
                  this.handleStemTarget(stemTarget2);
            }
         }
      }
   }

   public static final void updateStemMacroStep() {
      INSTANCE.handleMacroState(CaducousStemMacroFeature.MacroState.AttackLevel);
   }


   private boolean canBlockPos(BlockPos pos) {
      Block block = WorldUtils.getBlockStateOrCached(pos).getBlock();
      return Objects.equals(block, Blocks.ROSE_BUSH) || Objects.equals(block, Blocks.SUNFLOWER);
   }

   public static enum MacroState {
      Start,
      FindStem,
      MoveToStem,
      AttackLevel,
      WaitForDrops,
      CollectDrops;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


   


   public static final class ConditionPredicate implements Function1 {
      public final Vec3 targetPosition;
      public final double threshold;

      public ConditionPredicate(Vec3 targetPosition2, double threshold2) {
         this.targetPosition = targetPosition2;
         this.threshold = threshold2;
      }

      public final Boolean computeEntity(Entity entity) {
         return entity.position().distanceTo(this.targetPosition) < this.threshold;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeEntity((Entity)obj);
      }
   }




   public static final class StemTarget {
      public final BlockPos base;
      public final List levelsTopDown;
      public final Vec3 center;

      public StemTarget(BlockPos base2, List levelsTopDown2, Vec3 center2) {
         this.base = base2;
         this.levelsTopDown = levelsTopDown2;
         this.center = center2;
      }

      public final BlockPos getBase() {
         return this.base;
      }

      public final List getLevelsTopDown() {
         return this.levelsTopDown;
      }

      public final Vec3 getCenter() {
         return this.center;
      }

      @Override
      public String toString() {
         Vec3 center2 = this.center;
         List levelsTopDown2 = this.levelsTopDown;
         BlockPos base2 = this.base;
         return "StemTarget(base=" + base2 + ", levelsTopDown=" + levelsTopDown2 + ", center=" + center2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.base.hashCode();
         idx = idx * 31 + this.levelsTopDown.hashCode();
         return idx * 31 + this.center.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CaducousStemMacroFeature.StemTarget)) {
            return false;
         } else {
            CaducousStemMacroFeature.StemTarget stemTarget2 = (CaducousStemMacroFeature.StemTarget)other;
            if (!Objects.equals(this.base, stemTarget2.base)) {
               return false;
            } else {
               return (Objects.equals(this.levelsTopDown, stemTarget2.levelsTopDown)) && (Objects.equals(this.center, stemTarget2.center));
            }
         }
      }
   }


   public static final class ItemEntityFilter implements Function1 {
      public static final CaducousStemMacroFeature.ItemEntityFilter INSTANCE = new CaducousStemMacroFeature.ItemEntityFilter();

      public final Boolean canEntityFilter(Object obj) {
         return obj instanceof ItemEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canEntityFilter(obj);
      }
   }

   public final static class CaducousHudSingletons {
      public static final CaducousStemMacroFeature.CaducousHudSingletons INSTANCE = new CaducousStemMacroFeature.CaducousHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-1031128869, false, ((kotlin.jvm.functions.Function2) (composer, number) -> CaducousStemMacroFeature.CaducousHudSingletons.renderCaducousHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderCaducousHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            CaducousStemHudOverlay.renderCaducousStem(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
