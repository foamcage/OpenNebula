package zip.nebula.client.feature.dojo;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class SwiftnessChallengeFeature implements FeatureBase {
   public static final SwiftnessChallengeFeature INSTANCE = new SwiftnessChallengeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final Color TINT_COLOR = new Color(255, 255, 0, 48);
   public static final Color TINT_COLOR_PRIMARY = Color.YELLOW;
   public static final SettingCategory swiftnessChallengeCategory = ConfigManager.getOrCreateCategoryWithDefaults(DojoModule.INSTANCE.getConfigManager(), "Swiftness Challenge", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Parkour", "Automatically completes the Swiftness challenge.", null, null, 24, null
   );
   public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      0.2,
      "Rotation Duration Multiplier",
      "0 is instant, higher = more likely to fall.",
      0.0,
      0.5,
      1,
      null,
      ((kotlin.jvm.functions.Function0) SwiftnessChallengeFeature::isInactive),
      null,
      320,
      null
   );
   public static boolean enabled;
   public static boolean enabledPrimary;
   public static BlockPos blockPos;
   public static long timestamp;
   public static BlockPos blockPosPrimary;
   public static int count;
   public static boolean enabledSecondary;
   public static boolean enabledFallback;
   public static boolean enabledExtra;
   public static SwiftnessArenaGraph.Route entryComparatorPrimary;
   public static long timestampPrimary = -1L;
   public static int tickCounter;
   public static final SwiftnessPathExecutor swiftnessPathExecutor = new SwiftnessPathExecutor();
   public static int countPrimary;
   public static boolean enabledAux;
   public static int countSecondary;
   public static final HashMap cacheMap = new HashMap();
   public static long timestampSecondary;
   public static final HashMap cacheMapPrimary = new HashMap();
   public static final HashSet seenSet = new HashSet();

   private void applyEnabled(boolean flag) {
      SwiftnessArenaGraph.Node context = this.getContext();
      Iterable itemSetSecondary = this.getItemSetSecondary();
      Collection list = new ArrayList();

      for (Object item : itemSetSecondary) {
         BlockPos pos2 = (BlockPos)item;
         if (this.canHandleBlockPosPrimary(pos2)) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      List list3 = INSTANCE.resolveItemsForCollection(list2, ((kotlin.jvm.functions.Function1) pos -> SwiftnessChallengeFeature.resolveTimestampForBlockPosPrimary((BlockPos) pos)), ((kotlin.jvm.functions.Function1) (_a0) -> SwiftnessChallengeFeature.computeDistance((SwiftnessChallengeFeature)(INSTANCE), ((BlockPos) _a0))));
      BlockPos pos3 = null;
      SwiftnessArenaGraph.Route route = null;
      SwiftnessPhysicsPlanner.DataHolder dataHolder = null;

      for (BlockPos pos4 : ((Iterable<BlockPos>)(list3))) {
         SwiftnessArenaGraph.Node node = SwiftnessArenaGraph.INSTANCE.transformNode(this.resolveContextForBlockPosPrimary(pos4));
         Pair pair = resolvePairForContext(
            context, SwiftnessArenaGraph.INSTANCE.resolveRouteForNode(context, node, ((kotlin.jvm.functions.Function1) (_a0) -> SwiftnessChallengeFeature.matchesSwiftnessChallengeFeaturePrimary((SwiftnessChallengeFeature)(this), ((zip.nebula.client.feature.dojo.SwiftnessArenaGraph.Node) _a0))), ((kotlin.jvm.functions.Function1) (_a0) -> SwiftnessChallengeFeature.matchesSwiftnessChallengeFeature((SwiftnessChallengeFeature)(this), ((zip.nebula.client.feature.dojo.SwiftnessArenaGraph.Node) _a0)))), node
         );
         if (pair == null) {
            pair = resolvePairForContext(
               context,
               SwiftnessArenaGraph.INSTANCE
                  .resolveRouteForNode(context, node, this.getItemSetFallback(), ((kotlin.jvm.functions.Function1) (_a0) -> SwiftnessChallengeFeature.matchesSwiftnessChallengeFeaturePrimary((SwiftnessChallengeFeature)(this), ((zip.nebula.client.feature.dojo.SwiftnessArenaGraph.Node) _a0))), ((kotlin.jvm.functions.Function1) (_a0) -> SwiftnessChallengeFeature.matchesSwiftnessChallengeFeature((SwiftnessChallengeFeature)(this), ((zip.nebula.client.feature.dojo.SwiftnessArenaGraph.Node) _a0)))),
               node
            );
         }

         Pair pair2 = pair;
         if (pair2 != null) {
            pos3 = pos4;
            route = (SwiftnessArenaGraph.Route)pair2.getFirst();
            dataHolder = (SwiftnessPhysicsPlanner.DataHolder)pair2.getSecond();
            break;
         }
      }

      if (pos3 != null && route != null && dataHolder != null) {
         if (!Objects.equals(blockPos, pos3)) {
            blockPos = pos3;
            int idx = ((int)(timestamp++));
         }

         this.applyBlockPos(pos3);
         entryComparatorPrimary = route;
         timestampPrimary = timestamp;
         tickCounter = 0;
         swiftnessPathExecutor.setContext(dataHolder);
      } else {
         if (!flag) {
            this.applyCount(4);
         }
      }
   }

   public static final long resolveTimestampForBlockPos(BlockPos pos) {
      Long val = (Long)cacheMapPrimary.get(pos);
      return val != null ? val : Long.MIN_VALUE;
   }

   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }

   private static final Pair resolvePairForContext(SwiftnessArenaGraph.Node node, SwiftnessArenaGraph.Route route, SwiftnessArenaGraph.Node node2) {
      boolean flag;
      label63: {
         if (route != null) {
            List steps = route.getSteps();
            if (steps != null) {
               flag = steps.isEmpty();
               break label63;
            }
         }

         flag = false;
      }

      SwiftnessArenaGraph.Route route2;
      if (flag && Objects.equals(node, node2)) {
         route2 = new SwiftnessArenaGraph.Route(
            CollectionsKt.listOf(new SwiftnessArenaGraph.Step(node, node2, SwiftnessArenaGraph.WalkOption.WALK))
         );
      } else {
         route2 = route;
         if (route == null) {
            return null;
         }
      }

      SwiftnessArenaGraph.Route route3 = route2;
      double value = INSTANCE.getRotationDurationMultiplier().doubleValue();
      SwiftnessArenaGraph.Route route4;
      if (value == 0.0) {
         route4 = route3;
      } else {
         Iterable steps2 = route3.getSteps();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(steps2, 10));

         for (Object item : steps2) {
            SwiftnessArenaGraph.Step step = (SwiftnessArenaGraph.Step)item;
            list.add(SwiftnessArenaGraph.Step.copyWithDefaults(step, null, null, null, 0, null, null, false, false, value, 255, null));
         }

         List list2 = (List)list;
         route4 = new SwiftnessArenaGraph.Route(list2);
      }

      SwiftnessArenaGraph.Route route5 = route4;
      SwiftnessArenaGraph.Step step2 = (SwiftnessArenaGraph.Step)CollectionsKt.firstOrNull(route5.getSteps());
      if (step2 == null) {
         return null;
      } else {
         SwiftnessArenaGraph.Step step3 = step2;
         SwiftnessPhysicsPlanner.DataHolder dataHolder = SwiftnessPhysicsPlanner.INSTANCE.computeDataHolder(step3);
         Pair pair;
         if (dataHolder != null) {
            SwiftnessPhysicsPlanner.DataHolder dataHolder2 = dataHolder;
            pair = TuplesKt.to(route5, dataHolder2);
         } else {
            pair = null;
         }

         return pair;
      }
   }

   private void updateState() {
      swiftnessPathExecutor.resetState();
      int idx = tickCounter++;
      SwiftnessArenaGraph.Route route = entryComparatorPrimary;
      if (route == null || tickCounter >= route.getSteps().size()) {
         this.updateStateActive();
         if (route != null) {
            entryComparatorPrimary = new SwiftnessArenaGraph.Route(CollectionsKt.emptyList());
            tickCounter = 0;
         }
      }
   }

   public static final boolean matchesContext(SwiftnessArenaGraph.Node node, SwiftnessArenaGraph.Node node2) {
      return !Objects.equals(node2, node);
   }

   private void applyBlockPos(BlockPos pos) {
      Long val = (Long)cacheMapPrimary.get(pos);
      if (val != null) {
         long val2 = val;
         Map map = cacheMapPrimary;

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            BlockPos key = (BlockPos)entry.getKey();
            long val3 = ((Number)entry.getValue()).longValue();
            if (val3 < val2) {
               seenSet.add(key);
            }
         }
      }
   }

   public static final void processBlockPos(BlockPos pos, BlockState blockState) {
      INSTANCE.applyBlockPos(pos.immutable(), blockState);
   }

   private boolean canHandleContext(SwiftnessArenaGraph.Node node) {
      BlockPos pos = new BlockPos(node.getXValue(), node.getYValue(), node.getZValue());
      return MinecraftAccessor.getLevel()
         .getBlockState(pos)
         .getCollisionShape(MinecraftAccessor.getLevel(), pos, CollisionContext.empty())
         .isEmpty();
   }

   private Set getItemSet() {
      return SequencesKt.toSet(SequencesKt.map(CollectionsKt.asSequence(this.getItemSetPrimary()), ((kotlin.jvm.functions.Function1) pos -> SwiftnessChallengeFeature.resolveContextForBlockPos((BlockPos) pos))));
   }

   private Set getItemSetPrimary() {
      return SequencesKt.toSet(
         SequencesKt.map(SequencesKt.filter(MapsKt.asSequence(cacheMap), ((kotlin.jvm.functions.Function1) entry -> SwiftnessChallengeFeature.matchesEntry((java.util.Map.Entry) entry))), ((kotlin.jvm.functions.Function1) entry -> SwiftnessChallengeFeature.resolveBlockPosForEntry((java.util.Map.Entry) entry)))
      );
   }

   private BlockPos getBlockPos() {
      SwiftnessArenaGraph.Node context = this.getContext();
      BlockPos pos = new BlockPos(context.getXValue(), context.getYValue() - 1, context.getZValue());
      Block block = MinecraftAccessor.getLevel().getBlockState(pos).getBlock();
      return !Objects.equals(block, Blocks.CHISELED_STONE_BRICKS) && !Objects.equals(block, Blocks.WOOL.lime()) ? null : pos.immutable();
   }

   private boolean canHandleBlockPos(BlockPos pos) {
      if (blockPosPrimary == null) {
         return false;
      } else {
         BlockPos pos2 = blockPosPrimary;
         if (MinecraftAccessor.getPlayer().tickCount > count) {
            blockPosPrimary = null;
            return false;
         } else if (!Objects.equals(pos, pos2)) {
            return false;
         } else {
            SwiftnessArenaGraph.Node node = SwiftnessArenaGraph.INSTANCE.transformNode(this.resolveContextForBlockPosPrimary(pos));
            return Math.hypot(
                  (double)node.getXValue() + 0.5 - MinecraftAccessor.getPlayer().getX(),
                  (double)node.getZValue() + 0.5 - MinecraftAccessor.getPlayer().getZ()
               )
               <= 0.85;
         }
      }
   }

   private void updateStatePrimary() {
      BlockPos blockPosPrimary2 = this.getBlockPosPrimary();
      if (blockPosPrimary2 != null) {
         BlockPos pos = blockPosPrimary2;
         blockPos = pos;
         int idx = ((int)(timestamp++));
         this.updateStateNext();
      }
   }

   private double resolveDistanceForContext(SwiftnessArenaGraph.Node node) {
      return Math.hypot(
            (double)node.getXValue() + 0.5 - MinecraftAccessor.getPlayer().getX(),
            (double)node.getZValue() + 0.5 - MinecraftAccessor.getPlayer().getZ()
         )
         + Math.abs((double)node.getYValue() - MinecraftAccessor.getPlayer().getY()) * 0.35;
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (enabled) {
         this.updateStateCached();
      }
   }

   private void applyEntryComparatorFallback(SwiftnessArenaGraph.Step step) {
      switch (swiftnessPathExecutor.resolvePhaseForContext(step)) {
         case RUNNING:
            break;
         case COMPLETE:
            this.updateState();
            this.updateStateAlt();
            break;
         case GROUNDED_FAILURE:
            if (MinecraftAccessor.getPlayer().onGround()) {
               this.applyCount(3);
            } else {
               this.updateStateExtra();
            }
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   private Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (enabled) {
         if (blockPos != null) {
            BlockPos pos = blockPos;
            WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, new AABB(pos).inflate(0.01), TINT_COLOR, TINT_COLOR_PRIMARY, 2.0, false, false);
         }
      }
   }

   private boolean isReady() {
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      if (screen == null) {
         return false;
      } else {
         Screen screen2 = screen;
         return !this.isReadySecondary() || MinecraftAccessor.getInstance().isWindowActive() || !(screen2 instanceof PauseScreen);
      }
   }

   private void updateStateSecondary() {
      SwiftnessArenaGraph.Node context = this.getContext();
      BlockPos pos = new BlockPos(context.getXValue(), context.getYValue() - 1, context.getZValue()).immutable();
      if (cacheMap.containsKey(pos)) {
         seenSet.add(pos);
      }
   }

   private Set getItemSetSecondary() {
      return SequencesKt.toSet(
         SequencesKt.map(SequencesKt.filter(MapsKt.asSequence(cacheMap), ((kotlin.jvm.functions.Function1) entry -> SwiftnessChallengeFeature.matchesEntryPrimary((java.util.Map.Entry) entry))), ((kotlin.jvm.functions.Function1) entry -> SwiftnessChallengeFeature.resolveBlockPosForEntryPrimary((java.util.Map.Entry) entry)))
      );
   }

   @Subscribe(
      priority = -25
   )
   private void onStart(ClientTickEvent.Start start) {
      boolean isReadySecondary = this.isReadySecondary();
      boolean flag = enabled && this.isReadyFallback();
      if (!isReadySecondary && !flag) {
         if (enabled) {
            this.updateStateCached();
         }
      } else if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null && !this.isReady()) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         enabledPrimary = true;
         if (!enabled) {
            enabled = true;
            this.updateStateNext();
            countPrimary = 0;
            enabledAux = false;
            enabledSecondary = false;
            enabledExtra = false;
            blockPosPrimary = this.getBlockPos();
            count = MinecraftAccessor.getPlayer().tickCount + 100;
            if (Objects.equals(blockPos, blockPosPrimary)) {
               blockPos = null;
               int idx = ((int)(timestamp++));
            }

            if (blockPos == null) {
               this.updateStatePrimary();
            }
         }

         if (DojoArenaState.INSTANCE.isReady()) {
            if (!enabledFallback) {
               enabledFallback = true;
               NebulaChatLogger.logText(
                  "Dojo Swiftness",
                  DojoArenaState.INSTANCE.getCount() + " points reach " + DojoArenaState.INSTANCE.getIndex() + ", standing still to end the test"
               );
            }

            this.updateStateAux();
         } else if (countPrimary > 0) {
            int index = countPrimary;
            countPrimary = index + -1;
            this.updateStateActive();
            this.applyEnabledPrimary(true);
            if (countPrimary == 0 && !enabledAux) {
               this.applyEnabledPrimary(false);
            }
         } else if (enabledAux) {
            this.updateStateActive();
            this.applyEnabledPrimary(true);
            if (MinecraftAccessor.getPlayer().onGround()) {
               enabledAux = false;
               this.applyEnabledPrimary(false);
               this.updateStateNext();
            }
         } else {
            boolean isReadyPrimary = this.isReadyPrimary();
            if (isReadyPrimary) {
               enabledSecondary = !enabledSecondary;
            }

            if (enabledSecondary) {
               this.updateStateAux();
            } else {
               if (!this.isReadyFallback()) {
                  this.updateStateFallback();
                  if (MinecraftAccessor.getPlayer().onGround()) {
                     this.updateStateSecondary();
                     this.updateStatePending();
                  }
               }

               BlockPos pos = blockPos;
               if (pos == null) {
                  if (entryComparatorPrimary != null) {
                     SwiftnessArenaGraph.Step context = swiftnessPathExecutor.getContext();
                     if ((context != null ? context.getMoveType() : null) == SwiftnessArenaGraph.WalkOption.JUMP && swiftnessPathExecutor.isReadyPrimary()) {
                        this.updateStateAlt();
                        return;
                     }
                  }

                  this.updateStateActive();
                  this.updateStateNext();
               } else if (!this.isReadyFallback() && !this.canHandleBlockPosPrimary(pos)) {
                  blockPos = null;
                  this.updateStateActive();
                  this.updateStateNext();
               } else {
                  SwiftnessArenaGraph.Node node = SwiftnessArenaGraph.INSTANCE.transformNode(this.resolveContextForBlockPosPrimary(pos));
                  if (!this.isReadyFallback() && this.canHandleContextPrimary(node)) {
                     entryComparatorPrimary = new SwiftnessArenaGraph.Route(CollectionsKt.emptyList());
                     timestampPrimary = timestamp;
                     tickCounter = 0;
                     swiftnessPathExecutor.resetState();
                     this.updateStateActive();
                  } else if (MinecraftAccessor.getPlayer().tickCount < countSecondary) {
                     this.updateStateActive();
                  } else {
                     if (timestampPrimary != timestamp && MinecraftAccessor.getPlayer().onGround() && !this.isReadyFallback()) {
                        this.applyEnabled(entryComparatorPrimary != null);
                     } else if (entryComparatorPrimary == null) {
                        processSwiftnessChallengeFeature(this, false, 1, null);
                     }

                     this.updateStateAlt();
                  }
               }
            }
         }
      } else {
         this.updateStateActive();
      }
   }


   private Set getItemSetFallback() {
      return SequencesKt.toSet(SequencesKt.map(CollectionsKt.asSequence(this.getItemSetSecondary()), ((kotlin.jvm.functions.Function1) pos -> SwiftnessChallengeFeature.resolveContextForBlockPosSecondary((BlockPos) pos))));
   }

   private boolean canHandleCount(int idx, int index, int offset) {
      BlockPos pos = new BlockPos(idx, index, offset);
      return !MinecraftAccessor.getLevel()
         .getBlockState(pos)
         .getCollisionShape(MinecraftAccessor.getLevel(), pos, CollisionContext.empty())
         .isEmpty();
   }

   private void applyBlockPos(BlockPos pos, BlockState blockState) {
      boolean flag = this.canHandleBlockPos(pos, blockState);
      if (Objects.equals(blockState.getBlock(), Blocks.WOOL.lime())) {
         BlockPos pos2 = pos.immutable();
         if (enabled && MinecraftAccessor.getPlayer() != null && this.canHandleBlockPos(pos2)) {
            if (Objects.equals(blockPos, pos2)) {
               blockPos = null;
               int idx = ((int)(timestamp++));
               this.updateStateNext();
            }

            BlockPos pos3 = blockPos;
            if (MinecraftAccessor.getLevel() != null && (pos3 == null || Objects.equals(pos3, pos2) || !this.canHandleBlockPosPrimary(pos3))) {
               this.updateStatePrimary();
            }
         } else if (!Objects.equals(blockPos, pos2) || flag) {
            if (!enabled || MinecraftAccessor.getPlayer() == null || this.canHandleBlockPosPrimary(pos2)) {
               blockPos = pos2;
               int index = ((int)(timestamp++));
            }
         }
      }
   }

   public static final boolean matchesSwiftnessChallengeFeature(SwiftnessChallengeFeature swiftnessChallengeFeature, SwiftnessArenaGraph.Node node) {
      return swiftnessChallengeFeature.canHandleContext(node);
   }


   private Set resolveItemSetForBlockPos(BlockPos pos) {
      Set itemSet = this.getItemSet();
      HashSet set = new HashSet();
      BlockPos pos2 = MinecraftAccessor.getPlayer().blockPosition();
      int idx = pos2.getX() - 8;
      int index = pos2.getX() + 8;
      for (; idx <= index; idx++) {
            int index2 = pos2.getZ() - 8;
            int index3 = pos2.getZ() + 8;
            for (; index2 <= index3; index2++) {
                  int index4 = pos.getY() - 4;
                  int index5 = pos.getY() + 4;
                  for (; index4 <= index5; index4++) {
                        BlockPos pos3 = new BlockPos(idx, index4, index2);
                        if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos3).getBlock(), Blocks.WOOL.lime())) {
                           set.add(this.resolveContextForBlockPosPrimary(pos3));
                        }

                  }

            }

      }

      return SetsKt.plus(itemSet, set);
   }



   private void updateStateFallback() {
      if (blockPosPrimary != null) {
         BlockPos pos = blockPosPrimary;
         if (MinecraftAccessor.getPlayer().tickCount > count) {
            blockPosPrimary = null;
         } else if (Objects.equals(blockPos, pos)) {
            blockPos = null;
            int idx = ((int)(timestamp++));
            this.updateStateNext();
            this.updateStatePrimary();
         } else {
            if (blockPos == null) {
               this.updateStatePrimary();
            }
         }
      }
   }

   public static final SwiftnessArenaGraph.Node resolveContextForBlockPos(BlockPos pos) {
      return INSTANCE.resolveContextForBlockPosPrimary(pos);
   }

   private void updateStateExtra() {
      this.updateStateActive();
      this.updateStateNext();
      this.applyEnabledPrimary(true);
      countPrimary = 5;
      enabledAux = true;
   }

   private SwiftnessArenaGraph.Node resolveContextForBlockPosPrimary(BlockPos pos) {
      return new SwiftnessArenaGraph.Node(pos.getX(), pos.getY(), pos.getZ());
   }

   public static final boolean matchesSwiftnessChallengeFeaturePrimary(SwiftnessChallengeFeature swiftnessChallengeFeature, SwiftnessArenaGraph.Node node) {
      return swiftnessChallengeFeature.canHandleContextSecondary(node);
   }

   private boolean isReadyPrimary() {
      boolean isMappingPhysicallyDown = InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyShift);
      boolean flag = isMappingPhysicallyDown && !enabledExtra;
      enabledExtra = isMappingPhysicallyDown;
      return flag;
   }

   private void updateStateAux() {
      this.updateStateActive();
      this.updateStateNext();
   }

   private boolean canHandleBlockPos(BlockPos pos, BlockState blockState) {
      BlockPos pos2 = pos.immutable();
      Block block = (Block)cacheMap.get(pos2);
      boolean flag = Objects.equals(blockState.getBlock(), Blocks.WOOL.lime()) && !Objects.equals(block, Blocks.WOOL.lime());
      Block block2 = blockState.getBlock();
      if (Objects.equals(block2, Blocks.WOOL.lime())) {
         cacheMap.put(pos2, blockState.getBlock());
         if (flag) {
            Map map = cacheMapPrimary;
            timestampSecondary++;
            map.put(pos2, timestampSecondary);
            seenSet.remove(pos2);
         }
      } else if (!Objects.equals(block2, Blocks.WOOL.orange()) && !Objects.equals(block2, Blocks.WOOL.red())) {
         cacheMap.remove(pos2);
         cacheMapPrimary.remove(pos2);
      } else {
         cacheMap.put(pos2, blockState.getBlock());
      }

      return flag;
   }

   public static final BlockPos resolveBlockPosForEntry(Entry entry) {
      return (BlockPos)entry.getKey();
   }


   private void updateStateNext() {
      entryComparatorPrimary = null;
      timestampPrimary = -1L;
      tickCounter = 0;
      swiftnessPathExecutor.resetState();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return swiftnessChallengeCategory;
   }









   private boolean canHandleContextPrimary(SwiftnessArenaGraph.Node node) {
      return (MinecraftAccessor.getPlayer().onGround() && !(Math.abs(MinecraftAccessor.getPlayer().getY() - (double)node.getYValue()) > 0.45)) && (MinecraftAccessor.getPlayer().blockPosition().getX() == node.getXValue()
            && MinecraftAccessor.getPlayer().blockPosition().getZ() == node.getZValue()
            && SwiftnessPhysicsPlanner.INSTANCE.resolveDistanceForBounds(MinecraftAccessor.getPlayer().getBoundingBox(), node) >= 0.035
            && Math.hypot(MinecraftAccessor.getPlayer().getDeltaMovement().x, MinecraftAccessor.getPlayer().getDeltaMovement().z) <= 0.02);
   }



   private boolean canHandleBlockPosPrimary(BlockPos pos) {
      double value = Math.abs(MinecraftAccessor.getPlayer().getY() - ((double)pos.getY() + 1.0));
      return !(value > 4.0) && (this.resolveDistanceForBlockPos(pos) <= 8.0);
   }

   private void updateStateAlt() {
      if (entryComparatorPrimary == null) {
         this.updateStateActive();
      } else {
         SwiftnessArenaGraph.Route route = entryComparatorPrimary;
         if (route.getSteps().isEmpty()) {
            this.updateStateActive();
         } else {
            int count2 = route.getSteps().size();
            int idx = tickCounter;
            if (!(0 <= idx) || (idx >= count2)) {
               this.updateStateActive();
               this.updateStateNext();
            } else {
               SwiftnessArenaGraph.Step step = (SwiftnessArenaGraph.Step)route.getSteps().get(tickCounter);
               if (!this.canHandleContextSecondary(step.getTo())) {
                  this.applyCount(3);
               } else {
                  this.applyEntryComparatorFallback(step);
               }
            }
         }
      }
   }

   private SwiftnessArenaGraph.Node resolveContextForPlayer(LocalPlayer player) {
      return new SwiftnessArenaGraph.Node(Mth.floor(player.getX()), Mth.floor(player.getY()), Mth.floor(player.getZ()));
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(SwiftnessChallengeFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(SwiftnessChallengeFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private void updateStateActive() {
      MinecraftAccessor.getInstance().options.keyUp.setDown(false);
      MinecraftAccessor.getInstance().options.keyDown.setDown(false);
      MinecraftAccessor.getInstance().options.keyLeft.setDown(false);
      MinecraftAccessor.getInstance().options.keyRight.setDown(false);
      MinecraftAccessor.getInstance().options.keyJump.setDown(false);
      MinecraftAccessor.getInstance().options.keySprint.setDown(false);
      MinecraftAccessor.getInstance().options.keyShift.setDown(false);
   }

   private boolean isReadySecondary() {
      return this.getEnabled() && DojoArenaState.INSTANCE.isEnabled() && DojoArenaState.INSTANCE.getDojoChallengeType() == DojoChallengeType.Swiftness;
   }

   private BlockPos getBlockPosPrimary() {
      if (blockPosPrimary == null) {
         return null;
      } else {
         BlockPos pos = blockPosPrimary;
         SwiftnessArenaGraph.Node node2 = this.resolveContextForBlockPosPrimary(pos);
         Sequence sequence = SequencesKt.filter(CollectionsKt.asSequence(this.resolveItemSetForBlockPos(pos)), ((kotlin.jvm.functions.Function1) node -> SwiftnessChallengeFeature.matchesContext(node2, (SwiftnessArenaGraph.Node) node)));
         Comparator entryComparatorSecondary = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         SwiftnessArenaGraph.Node cmpNode = (SwiftnessArenaGraph.Node)_cmpA1;
         Comparable cmpComparable = Math.abs(cmpNode.getXValue() - (node2).getXValue()) + Math.abs(cmpNode.getZValue() - (node2).getZValue());
         cmpNode = (SwiftnessArenaGraph.Node)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(
            cmpComparable2, Math.abs(cmpNode.getXValue() - (node2).getXValue()) + Math.abs(cmpNode.getZValue() - (node2).getZValue())
         );
      });
         SwiftnessArenaGraph.Node node3 = (SwiftnessArenaGraph.Node)SequencesKt.minWithOrNull(sequence, new SwiftnessChallengeFeature.EntryComparator(entryComparatorSecondary, node2));
         if (node3 == null) {
            return null;
         } else {
            SwiftnessArenaGraph.Node node4 = node3;
            BlockPos pos2 = new BlockPos(node4.getXValue(), node4.getYValue(), node4.getZValue()).immutable();
            return this.canHandleBlockPosPrimary(pos2) ? pos2 : null;
         }
      }
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onPost(PacketProcessEvent.Post post) {
      if (enabled) {
         Packet packet = post.getPacket();
         switch ((Object) (packet)) {
            case ClientboundBlockUpdatePacket _ -> {
      this.applyBlockPos(((ClientboundBlockUpdatePacket)packet).getPos().immutable(), ((ClientboundBlockUpdatePacket)packet).getBlockState());
            }
            case ClientboundSectionBlocksUpdatePacket _ -> {
      ((ClientboundSectionBlocksUpdatePacket)packet).runUpdates(((java.util.function.BiConsumer) (pos, blockState) -> SwiftnessChallengeFeature.processBlockPos((BlockPos) pos, (BlockState) blockState)));
            }
            case null, default -> {}
         }
      }
   }

   private boolean isReadyFallback() {
      return swiftnessPathExecutor.isReady();
   }

   public static final boolean matchesEntry(Entry entry) {
      BlockPos key = (BlockPos)entry.getKey();
      Block value = (Block)entry.getValue();
      return !seenSet.contains(key)
         && Objects.equals(value, Blocks.WOOL.lime())
         && Objects.equals(MinecraftAccessor.getLevel().getBlockState(key).getBlock(), Blocks.WOOL.lime());
   }

   private SwiftnessArenaGraph.Node getContext() {
      SwiftnessArenaGraph.Node node = this.resolveContextForPlayer(MinecraftAccessor.getPlayer());
      SwiftnessArenaGraph.Node node2 = this.canHandleContextSecondary(node) ? node : null;
      double value;
      if (node2 != null) {
         value = this.resolveDistanceForContext(node2);
      } else {
         value = Double.POSITIVE_INFINITY;
      }

      double value2 = value;

      for (int i = -1; i < 2; i++) {
         for (int j = -1; j < 2; j++) {
            for (int k = -1; k < 2; k++) {
               SwiftnessArenaGraph.Node node3 = node.resolveNodeForCount(j, i, k);
               double value3 = this.resolveDistanceForContext(node3);
               if (this.canHandleContextSecondary(node3) && value3 < value2) {
                  node2 = node3;
                  value2 = value3;
               }
            }
         }
      }

      SwiftnessArenaGraph.Node node4 = node2;
      if (node2 == null) {
         node4 = node;
      }

      return node4;
   }

   private List resolveItemsForCollection(Collection collection, Function1 callback, Function1 callback2) {
      Iterable iterable = collection;
      Comparator entryComparatorAux = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         BlockPos cmpPos = (BlockPos)_cmpB2;
         Comparable cmpComparable = (Comparable)(callback).invoke(cmpPos);
         cmpPos = (BlockPos)_cmpA2;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, (Comparable)(callback).invoke(cmpPos));
      });
      entryComparatorAux = new SwiftnessChallengeFeature.EntryComparatorFallback(entryComparatorAux, callback2);
      entryComparatorAux = new SwiftnessChallengeFeature.EntryComparatorExtra(entryComparatorAux);
      entryComparatorAux = new SwiftnessChallengeFeature.HeightComparator(entryComparatorAux);
      return CollectionsKt.sortedWith(iterable, new SwiftnessChallengeFeature.EntryComparatorPrimary(entryComparatorAux));
   }

   public static final long resolveTimestampForBlockPosPrimary(BlockPos pos) {
      Long val = (Long)cacheMapPrimary.get(pos);
      return val != null ? val : Long.MIN_VALUE;
   }

   private void updateStateCached() {
      enabled = false;
      blockPos = null;
      int idx = ((int)(timestamp++));
      blockPosPrimary = null;
      count = 0;
      enabledSecondary = false;
      enabledFallback = false;
      enabledExtra = false;
      cacheMap.clear();
      timestampSecondary = 0L;
      cacheMapPrimary.clear();
      seenSet.clear();
      this.updateStateNext();
      countPrimary = 0;
      enabledAux = false;
      countSecondary = 0;
      this.updateStateActive();
      if (enabledPrimary) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      }

      enabledPrimary = false;
   }

   public static final SwiftnessArenaGraph.Node resolveContextForBlockPosSecondary(BlockPos pos) {
      return SwiftnessArenaGraph.INSTANCE.transformNode(INSTANCE.resolveContextForBlockPosPrimary(pos));
   }

   public static final boolean matchesEntryPrimary(Entry entry) {
      BlockPos key = (BlockPos)entry.getKey();
      return cacheMapPrimary.containsKey(key)
         && !seenSet.contains(key)
         && INSTANCE.canHandleBlock(MinecraftAccessor.getLevel().getBlockState(key).getBlock());
   }

   private double resolveDistanceForBlockPos(BlockPos pos) {
      return Math.hypot(
         (double)pos.getX() + 0.5 - MinecraftAccessor.getPlayer().getX(), (double)pos.getZ() + 0.5 - MinecraftAccessor.getPlayer().getZ()
      );
   }

   public static final double computeDistance(SwiftnessChallengeFeature swiftnessChallengeFeature, BlockPos pos) {
      return swiftnessChallengeFeature.resolveDistanceForBlockPos(pos);
   }

   private void applyEnabledPrimary(boolean flag) {
      MinecraftAccessor.getInstance().options.keyShift.setDown(flag);
   }

   public static final BlockPos resolveBlockPosForEntryPrimary(Entry entry) {
      return (BlockPos)entry.getKey();
   }

   private void updateStatePending() {
      Iterable itemSetSecondary = this.getItemSetSecondary();
      Collection list = new ArrayList();

      for (Object item : itemSetSecondary) {
         BlockPos pos2 = (BlockPos)item;
         if (this.canHandleBlockPosPrimary(pos2)) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      BlockPos pos3 = blockPos;
      if (pos3 == null || !list2.contains(pos3)) {
         BlockPos pos4 = (BlockPos)CollectionsKt.firstOrNull(
            this.resolveItemsForCollection(list2, ((kotlin.jvm.functions.Function1) pos -> SwiftnessChallengeFeature.resolveTimestampForBlockPos((BlockPos) pos)), ((kotlin.jvm.functions.Function1) (_a0) -> SwiftnessChallengeFeature.computeDistance((SwiftnessChallengeFeature)(this), ((BlockPos) _a0))))
         );
         if (!Objects.equals(pos4, pos3)) {
            blockPos = pos4;
            int idx = ((int)(timestamp++));
         }
      }
   }

   public static void processSwiftnessChallengeFeature(SwiftnessChallengeFeature swiftnessChallengeFeature, boolean flag, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      swiftnessChallengeFeature.applyEnabled(flag);
   }

   private boolean canHandleContextSecondary(SwiftnessArenaGraph.Node node) {
      return this.canHandleContext(node) && this.canHandleContext(node.getNode()) && this.canHandleCount(node.getXValue(), node.getYValue() - 1, node.getZValue());
   }


   private boolean canHandleBlock(Block block) {
      return Objects.equals(block, Blocks.WOOL.lime()) || Objects.equals(block, Blocks.WOOL.orange()) || Objects.equals(block, Blocks.WOOL.red());
   }

   private void applyCount(int idx) {
      this.updateStateActive();
      this.updateStateNext();
      countPrimary = 0;
      enabledAux = false;
      countSecondary = MinecraftAccessor.getPlayer().tickCount + idx;
   }

   public static final class EntryComparator implements Comparator {
      public final Comparator comparator;
      public final SwiftnessArenaGraph.Node context;


      public static int getCount() {
         return 69;
      }


      public EntryComparator(Comparator comparator2, SwiftnessArenaGraph.Node context2) {
         this.comparator = comparator2;
         this.context = context2;
      }

      static {
         if (getCount() == 0) {
         }
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            SwiftnessArenaGraph.Node node = (SwiftnessArenaGraph.Node)obj;
            Comparable comparable = Math.abs(node.getYValue() - this.context.getYValue());
            node = (SwiftnessArenaGraph.Node)obj2;
            Comparable comparable2 = comparable;
            index = ComparisonsKt.compareValues(comparable2, Math.abs(node.getYValue() - this.context.getYValue()));
         }

         return index;
      }
   }

   public static final class EntryComparatorPrimary implements Comparator {
      public final Comparator comparator;

      public EntryComparatorPrimary(Comparator comparator2) {
         this.comparator = comparator2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            BlockPos pos = (BlockPos)obj;
            Comparable z = pos.getZ();
            pos = (BlockPos)obj2;
            Comparable comparable = z;
            index = ComparisonsKt.compareValues(comparable, pos.getZ());
         }

         return index;
      }
   }






   public static final class HeightComparator implements Comparator {
      public final Comparator comparator;

      public HeightComparator(Comparator comparator2) {
         this.comparator = comparator2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            BlockPos pos = (BlockPos)obj;
            Comparable y = pos.getY();
            pos = (BlockPos)obj2;
            Comparable comparable = y;
            index = ComparisonsKt.compareValues(comparable, pos.getY());
         }

         return index;
      }
   }

   



   public static final class EntryComparatorFallback implements Comparator {
      public final Comparator comparator;
      public final Function1 function;

      public EntryComparatorFallback(Comparator comparator2, Function1 function2) {
         this.comparator = comparator2;
         this.function = function2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            BlockPos pos = (BlockPos)obj;
            Comparable comparable = (Comparable)this.function.invoke(pos);
            pos = (BlockPos)obj2;
            Comparable comparable2 = comparable;
            index = ComparisonsKt.compareValues(comparable2, (Comparable)this.function.invoke(pos));
         }

         return index;
      }
   }

   public static final class EntryComparatorExtra implements Comparator {
      public final Comparator comparator;

      public EntryComparatorExtra(Comparator comparator2) {
         this.comparator = comparator2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            BlockPos pos = (BlockPos)obj;
            Comparable x = pos.getX();
            pos = (BlockPos)obj2;
            Comparable comparable = x;
            index = ComparisonsKt.compareValues(comparable, pos.getX());
         }

         return index;
      }
   }

}
