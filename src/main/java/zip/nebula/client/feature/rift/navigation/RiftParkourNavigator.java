package zip.nebula.client.feature.rift.navigation;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.util.pathfinding.grid.BlockPathTarget;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;

import net.minecraft.core.BlockPos;
public final class RiftParkourNavigator {
   public final Set trackedSet;
   public final BlockPos targetPos;
   public final List items;
   public boolean active;
   public boolean currentActive;
   public static final int COUNTER;
   public static int counter;

   public static int getCounter() {
      return counter;
   }

   private boolean shouldParkourNavigator() {
      boolean isMappingPhysicallyDown = InputController.INSTANCE.isMappingPhysicallyDown(MinecraftAccessor.getInstance().options.keyShift);
      boolean flag = isMappingPhysicallyDown && !this.currentActive;
      this.currentActive = isMappingPhysicallyDown;
      return flag;
   }

   public final void updateParkourNavigator() {
      boolean flag = this.shouldParkourNavigator();
      if (this.active && !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         this.active = false;
      }

      if (this.active) {
         if (flag) {
            this.updateParkourNavigatorDirect();
         }
      } else {
         if (flag && this.isParkourNavigator()) {
            this.updateParkourNavigatorNow();
         }
      }
   }

   public static void setCounter(int idx) {
      counter = idx;
   }

   public static final Unit handleRiftParkourNavigator(RiftParkourNavigator riftParkourNavigator, String str) {
      riftParkourNavigator.active = false;
      return Unit.INSTANCE;
   }


   private void updateParkourNavigatorNow() {
      this.active = true;
      SpatialTarget blockPathTarget = new BlockPathTarget(this.targetPos);
      WalkSettings walkSettings = new WalkSettings(true);
      List items2 = this.items;
      Runnable task = () -> RiftParkourNavigator.handleRiftParkourNavigator(this);
      PathfindingEngine.handlePathfindingEngineAlt(
         PathfindingEngine.INSTANCE,
         blockPathTarget,
         null,
         new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> RiftParkourNavigator.handleRiftParkourNavigator(this, (java.lang.String) str)), walkSettings, items2),
         null,
         10,
         null
      );
   }

   public RiftParkourNavigator(Set trackedSet2, BlockPos targetPos2, List items2) {
      this.trackedSet = trackedSet2;
      this.targetPos = targetPos2;
      this.items = items2;
   }

   public RiftParkourNavigator(Set set, BlockPos pos, List list, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         list = CollectionsKt.emptyList();
      }

      this(set, pos, list);
   }

   static {
      if (getCounter() != 0) {
         setCounter(60);
      }

      COUNTER = 8;
   }

   public static final void handleRiftParkourNavigator(RiftParkourNavigator riftParkourNavigator) {
      riftParkourNavigator.active = false;
   }

   private boolean isParkourNavigator() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         if (!player2.onGround()) {
            return false;
         } else {
            AABB bounds = player2.getBoundingBox().deflate(0.05, 0.0, 0.05);
            int idx = Mth.floor(bounds.minY - 0.5);
            Iterable iterable = BlockPos.betweenClosed(
               Mth.floor(bounds.minX), idx, Mth.floor(bounds.minZ), Mth.floor(bounds.maxX), idx, Mth.floor(bounds.maxZ)
            );
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  BlockPos pos = (BlockPos)obj;
                  if (this.trackedSet.contains(pos)) {
                     flag = true;
                     break;
                  }
               }
            }

            return flag;
         }
      }
   }

   public final void updateParkourNavigatorSafe() {
      this.currentActive = false;
      this.updateParkourNavigatorDirect();
   }

   private void updateParkourNavigatorDirect() {
      if (this.active) {
         this.active = false;
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }
   }


   public RiftParkourNavigator(java.util.Set set, BlockPos pos) {
      this(set, pos, (java.util.List) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
