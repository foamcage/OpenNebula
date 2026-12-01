package zip.nebula.client.feature.miningqol.metaldetector;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import zip.nebula.client.util.pathfinding.settings.WarpSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteSegmentProvider;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpPathConfig;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
public final class DivanTreasureNavigator {
   public static final DivanTreasureNavigator INSTANCE = new DivanTreasureNavigator();
   public static DivanTreasureNavigator.NavigationPhase navigationPhase = DivanTreasureNavigator.NavigationPhase.IDLE;
   public static BlockPos ANCHOR_POS;
   public static BlockPos targetPos;
   public static DivanTreasureNavigator.ArrivalStatus arrivalStatus;
   public static int counter;
   public static boolean active;
   public static int activeCounter;
   public static final Set TRACKED_SET = new LinkedHashSet();
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(20, DurationUnit.SECONDS));

   public final Set getTRACKED_SET() {
      return TRACKED_SET;
   }

   public final boolean isTreasureNavigator() {
      return navigationPhase == DivanTreasureNavigator.NavigationPhase.WARPING;
   }

   public final Vec3 resolvePosition(BlockPos pos) {
      return new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + 0.875, (double)pos.getZ() + 0.5);
   }

   public final DivanTreasureNavigator.StepOutcome resolveStepOutcome(BlockPos pos, DivanTreasureNavigator.NavigationOptions navigationOptions) {
      if (!Objects.equals(pos, ANCHOR_POS)) {
         this.handleBlockPos(pos);
      }

      this.updateTreasureNavigatorDirect();
      if (counter >= 6) {
         return DivanTreasureNavigator.StepOutcome.FAILED;
      } else if (this.shouldTreasureNavigator()) {
         return DivanTreasureNavigator.StepOutcome.MOVING;
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return DivanTreasureNavigator.StepOutcome.MOVING;
         } else {
            LocalPlayer player2 = player;
            Iterable iterable = this.collectItems(pos, player2.position(), player2.blockInteractionRange());
            Collection list = new ArrayList();

            for (Object item : iterable) {
               BlockPos pos2 = (BlockPos)item;
               if (!TRACKED_SET.contains(pos2)) {
                  list.add(item);
               }
            }

            List list2 = (List)list;
            iterable = list2;
            boolean matched;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched = false;
            } else {
               Iterator it = iterable.iterator();

               matched = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  BlockPos pos3 = (BlockPos)obj;
                  if (this.isBlockPos(pos3)) {
                     matched = true;
                     break;
                  }
               }
            }

            if (matched) {
               return DivanTreasureNavigator.StepOutcome.ARRIVED;
            } else {
               BlockPos pos4 = (BlockPos)CollectionsKt.firstOrNull(list2);
               if (pos4 == null) {
                  this.handleBlockPos(pos.above(), pos, navigationOptions);
               } else if (this.canBlockPos(pos4, navigationOptions)) {
                  this.handleBlockPosAlt(pos, list2, navigationOptions);
               } else {
                  this.handleBlockPos(pos4, pos, navigationOptions);
               }

               return DivanTreasureNavigator.StepOutcome.MOVING;
            }
         }
      }
   }

   public final void updateTreasureNavigator() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         BlockPos pos = player.blockPosition();
         if (pos != null) {
            BlockPos pos2 = pos;
            Set set = TRACKED_SET;
            set.add(pos2);
         }
      }

      int idx = counter++;
      this.updateTreasureNavigatorNow();
   }

   public final void updateTreasureNavigatorNow() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      PathfindingEngine.INSTANCE.updatePathfindingEngineSafe();
      navigationPhase = DivanTreasureNavigator.NavigationPhase.IDLE;
      targetPos = null;
      arrivalStatus = null;
      activeCounter = 0;
   }

   public final void updateTreasureNavigatorSafe() {
      this.updateTreasureNavigatorNow();
      ANCHOR_POS = null;
      counter = 0;
      active = false;
      TRACKED_SET.clear();
   }

   private void handleBlockPos(BlockPos pos) {
      BlockPos pos2 = ANCHOR_POS;
      ANCHOR_POS = pos;
      if (pos2 == null || Math.max(Math.abs(pos2.getX() - pos.getX()), Math.max(Math.abs(pos2.getY() - pos.getY()), Math.abs(pos2.getZ() - pos.getZ()))) > 2
         )
       {
         this.updateTreasureNavigatorSafe();
         ANCHOR_POS = pos;
      }
   }

   private List collectItems(BlockPos pos2, Vec3 vec, double doubleVal) {
      Vec3 vec2 = this.resolvePosition(pos2);
      List list = new ArrayList();

      for (int i = -3; i < 4; i++) {
         for (int j = -3; j < 4; j++) {
            for (int k = 0; k < 3; k++) {
               if (i != 0 || j != 0) {
                  BlockPos pos3 = pos2.offset(i, k, j);
                  Vec3 vec3 = MetalDetectorSolver.INSTANCE.resolvePosition(pos3);
                  if (vec3 != null) {
                     Vec3 vec4 = vec3;
                     Vec3 vec5 = vec4.add(0.0, 1.62, 0.0);
                     double distance = vec5.distanceTo(vec2);
                     if (!(distance > doubleVal - 0.5)) {
                        BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(
                           RaycastUtil.INSTANCE, vec5, vec2, false, false, false, false, ((kotlin.jvm.functions.Function2) (pos, blockState) -> DivanTreasureNavigator.canBlockPos(pos2, (BlockPos) pos, (BlockState) blockState)), 60, null
                        );
                        if (blockHitResult.getType() == HitResult.Type.MISS || Objects.equals(blockHitResult.getBlockPos(), pos2)) {
                           list.add(TuplesKt.to(pos3, vec.distanceTo(vec4) + Math.abs(distance - 2.6) * 0.5));
                        }
                     }
                  }
               }
            }
         }
      }

      Iterable iterable = list;
      iterable = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Pair cmpPair = (Pair)_cmpA1;
         Comparable cmpSecond = (Double)cmpPair.getSecond();
         cmpPair = (Pair)_cmpB1;
         Comparable cmpComparable = cmpSecond;
         return ComparisonsKt.compareValues(cmpComparable, (Double)cmpPair.getSecond());
      }));
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         list2.add((BlockPos)pair.getFirst());
      }

      return (List)list2;
   }

   private boolean shouldTreasureNavigator() {
      return switch (navigationPhase) {
         case IDLE -> false;
         case WARPING -> {
            if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
               arrivalStatus = DivanTreasureNavigator.ArrivalStatus.WARP_FAILED;
               PathfindingEngine.INSTANCE.updatePathfindingEngineSafe();
               yield false;
            } else {
               yield (PathfindingEngine.INSTANCE.hasPathfindingEngineFast()) || (!this.hasTreasureNavigator());
            }
         }
         case WALKING -> {
            if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
               arrivalStatus = DivanTreasureNavigator.ArrivalStatus.WALK_FAILED;
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               yield false;
            } else {
               yield (PathfindingEngine.INSTANCE.hasPathfindingEngine()) || (!this.hasTreasureNavigator());
            }
         }
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private boolean hasTreasureNavigator() {
      if (arrivalStatus != null) {
         return true;
      } else {
         activeCounter++;
         if (activeCounter < 20) {
            return false;
         } else {
            navigationPhase = DivanTreasureNavigator.NavigationPhase.IDLE;
            int idx = counter++;
            return true;
         }
      }
   }

   private void updateTreasureNavigatorDirect() {
      if (arrivalStatus != null) {
         DivanTreasureNavigator.ArrivalStatus arrivalStatus2 = arrivalStatus;
         BlockPos pos = targetPos;
         arrivalStatus = null;
         activeCounter = 0;
         navigationPhase = DivanTreasureNavigator.NavigationPhase.IDLE;
         switch (arrivalStatus2) {
            case WALKED:
            case WALK_FAILED:
               if (pos != null && (arrivalStatus2 == DivanTreasureNavigator.ArrivalStatus.WALK_FAILED || !this.isBlockPos(pos))) {
                  TRACKED_SET.add(pos);
                  int idx = counter++;
               }
            case WARPED:
               break;
            case WARP_FAILED:
               active = true;
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   private boolean isBlockPos(BlockPos pos) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         Vec3 vec = MetalDetectorSolver.INSTANCE.resolvePosition(pos);
         if (vec == null) {
            return false;
         } else {
            Vec3 vec2 = vec;
            return player2.onGround() && player2.position().distanceTo(vec2) < 0.7;
         }
      }
   }

   private void handleBlockPos(BlockPos pos, BlockPos pos2, DivanTreasureNavigator.NavigationOptions navigationOptions) {
      this.handleNavigationPhase(DivanTreasureNavigator.NavigationPhase.WALKING, pos);
      SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(WorldUtils.bottomCenterOf(pos));
      MacroTravelSettings travelController = navigationOptions.getTravelController();
      WalkSettings walkSettings = new WalkSettings(new PathRotationSettings(0.0, 0.0, 0.0, 0.0, navigationOptions.getThreshold(), 6.0, false, 79, null));
      Vec3 vec = this.resolvePosition(pos2);
      Runnable task = DivanTreasureNavigator::updateTreasureNavigatorFast;
      PathfindingEngine.handlePathfindingEngineExtra(
         PathfindingEngine.INSTANCE,
         spatialTarget,
         travelController,
         new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> DivanTreasureNavigator.handleText((java.lang.String) str)), vec, false, walkSettings),
         null,
         8,
         null
      );
   }

   private boolean canBlockPos(BlockPos pos, DivanTreasureNavigator.NavigationOptions navigationOptions) {
      if (navigationOptions.getTravelController().isState() && !active) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player == null) {
            return false;
         } else {
            LocalPlayer player2 = player;
            return player2.onGround() && player2.position().distanceTo(WorldUtils.bottomCenterOf(pos)) >= 12.0;
         }
      } else {
         return false;
      }
   }

   private void handleBlockPosAlt(BlockPos pos, List list, DivanTreasureNavigator.NavigationOptions navigationOptions) {
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         BlockPos pos2 = (BlockPos)item;
         list2.add(pos2.below());
      }

      iterable = (List)list2;
      Collection list3 = new ArrayList();

      for (Object item2 : iterable) {
         BlockPos pos3 = (BlockPos)item2;
         if (RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos3)) {
            list3.add(item2);
         }
      }

      List list4 = (List)list3;
      if (list4.isEmpty()) {
         active = true;
         this.handleBlockPos((BlockPos)CollectionsKt.first(list), pos, navigationOptions);
      } else {
         List list5 = new ArrayList();

         for (int i = -6; i < 7; i++) {
            for (int j = -6; j < 7; j++) {
               for (int k = -2; k < 4; k++) {
                  BlockPos pos4 = pos.offset(i, k, j);
                  if (!Objects.equals(pos4, pos)
                     && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos4)
                     && MetalDetectorSolver.INSTANCE.resolvePosition(pos4.above()) != null) {
                     list5.add(pos4);
                  }
               }
            }
         }

         this.handleNavigationPhase(DivanTreasureNavigator.NavigationPhase.WARPING, (BlockPos)CollectionsKt.first(list));
         PathfindingEngine.INSTANCE
            .handleComponent(
               new DivanTreasureNavigator.DivanChestPathGoal(list4),
               new EtherwarpPathConfig(MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer())),
               navigationOptions.getTravelController()
                  .resolveTargetAlt(
                     new WarpSettings(true, ((Runnable) DivanTreasureNavigator::updateTreasureNavigatorCached), ((kotlin.jvm.functions.Function1) str -> DivanTreasureNavigator.handleTextNow((java.lang.String) str)))
                  ),
               new DivanTreasureNavigator.DivanChestPathGoal(list5)
            );
      }
   }

   private void handleNavigationPhase(DivanTreasureNavigator.NavigationPhase navigationPhase2, BlockPos pos) {
      double value;
      label29: {
         navigationPhase = navigationPhase2;
         targetPos = pos;
         arrivalStatus = null;
         activeCounter = 0;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Vec3 vec = player.position();
            if (vec != null) {
               value = vec.distanceTo(WorldUtils.bottomCenterOf(pos));
               break label29;
            }
         }

         value = 0.0;
      }

      double value2 = value;
      timeoutTimer.setBaseDuration(
         navigationPhase2 == DivanTreasureNavigator.NavigationPhase.WARPING
            ? DurationKt.toDuration(12, DurationUnit.SECONDS)
            : DurationKt.toDuration((double)10 + value2 / (double)2, DurationUnit.SECONDS)
      );
      timeoutTimer.reset();
      if (navigationPhase2 == DivanTreasureNavigator.NavigationPhase.WARPING) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      } else {
         PathfindingEngine.INSTANCE.updatePathfindingEngineSafe();
      }
   }

   public static final boolean canBlockPos(
      BlockPos pos, BlockPos pos2, BlockState blockState
   ) {
      return !Objects.equals(pos2, pos);
   }

   public static final void updateTreasureNavigatorFast() {
      arrivalStatus = DivanTreasureNavigator.ArrivalStatus.WALKED;
   }

   public static final Unit handleText(String str) {
      arrivalStatus = DivanTreasureNavigator.ArrivalStatus.WALK_FAILED;
      return Unit.INSTANCE;
   }

   public static final void updateTreasureNavigatorCached() {
      arrivalStatus = DivanTreasureNavigator.ArrivalStatus.WARPED;
   }

   public static final Unit handleTextNow(String str) {
      arrivalStatus = DivanTreasureNavigator.ArrivalStatus.WARP_FAILED;
      return Unit.INSTANCE;
   }

   public static enum NavigationPhase {
      IDLE,
      WALKING,
      WARPING;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static enum StepOutcome {
      MOVING,
      ARRIVED,
      FAILED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class NavigationOptions {
      public final MacroTravelSettings travelController;
      public final double threshold;
      public static final int COUNTER = MacroTravelSettings.COUNT;

      public NavigationOptions(MacroTravelSettings travelController2, double threshold2) {
         this.travelController = travelController2;
         this.threshold = threshold2;
      }

      public final MacroTravelSettings getTravelController() {
         return this.travelController;
      }

      public final double getThreshold() {
         return this.threshold;
      }
   }

   public static enum ArrivalStatus {
      WALKED,
      WALK_FAILED,
      WARPED,
      WARP_FAILED;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


   public final static class DivanChestPathGoal implements DungeonRouteSegmentProvider {
      public final List items;

      public DivanChestPathGoal(List items2) {
         this.items = items2;
      }

      @Override
      public List buildPathSegments() {
         return CollectionsKt.listOf(new EtherwarpTarget(this.items));
      }

      @Override
      public boolean isPathAvailable() {
         return !this.items.isEmpty();
      }
   }

}
