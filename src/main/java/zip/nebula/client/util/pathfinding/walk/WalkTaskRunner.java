package zip.nebula.client.util.pathfinding.walk;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.rift.snake.LivingCaveZoneCache;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
public final class WalkTaskRunner {
   public final String label;
   public BlockPos blockPos;
   public boolean enabled;
   public BlockPos blockPosPrimary;
   public int tickCounter;
   public boolean enabledPrimary;
   public final Set itemSet;

   public WalkTaskRunner(String label2) {
      this.label = label2;
      this.itemSet = new LinkedHashSet();
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final boolean canHandleBlockPos(BlockPos pos2, Vec3 vec, boolean flag, Function1 callback) {
      int idx = this.tickCounter++;
      if (this.enabledPrimary || this.enabled) {
         if (this.blockPos != null) {
            BlockPos blockPos2 = this.blockPos;
            Set itemSet2 = this.itemSet;
            itemSet2.add(blockPos2);
         }

         this.blockPos = null;
      }

      if (this.blockPos == null || !Objects.equals(this.blockPosPrimary, pos2) && this.tickCounter >= 10) {
         this.blockPos = (BlockPos)callback.invoke(((kotlin.jvm.functions.Function1) pos -> WalkTaskRunner.matchesWalkTaskRunner(this, (BlockPos) pos)));
         this.blockPosPrimary = pos2;
         this.tickCounter = 0;
         this.enabledPrimary = false;
         this.enabled = false;
      }

      if (this.blockPos == null) {
         return false;
      } else {
         BlockPos blockPos3 = this.blockPos;
         PathfindingEngine pathfindingEngine = PathfindingEngine.INSTANCE;
         SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(blockPos3);
         Object obj = null;
         Vec3 vec2;
         if (vec != null) {
            Object item = null;
            SpatialTarget spatialTarget2 = spatialTarget;
            PathfindingEngine pathfindingEngine2 = pathfindingEngine;
            pathfindingEngine = pathfindingEngine2;
            spatialTarget = spatialTarget2;
            obj = item;
            vec2 = flag ? vec : null;
         } else {
            vec2 = null;
         }

         Vec3 vec3 = vec2;
         PathRotationSettings rotationSettings = new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.35, 0.0, false, 111, null);
         Object item2 = obj;
         SpatialTarget spatialTarget3 = spatialTarget;
         PathfindingEngine pathfindingEngine3 = pathfindingEngine;
         PathRotationSettings rotationSettings2 = flag ? rotationSettings : null;
         boolean matched = !flag;
         Object item3 = null;
         short mask = 2010;
         Object item4 = null;
         double value = 0.0;
         boolean matched2 = false;
         Object item5 = null;
         Object item6 = null;
         boolean matched3 = matched;
         boolean matched4 = false;
         boolean matched5 = false;
         PathfindingEngine.SneakPolicy NEVER = PathfindingEngine.SneakPolicy.NEVER;
         boolean matched6 = false;
         PathRotationSettings rotationSettings3 = rotationSettings2;
         WalkSettings walkSettings = new WalkSettings(
            rotationSettings3, matched6, NEVER, matched5, matched4, matched3, (Function1)item6, (Integer)item5, matched2, value, (Boolean)item4, mask, (DefaultConstructorMarker)item3
         );
         Runnable task = () -> WalkTaskRunner.processWalkTaskRunner(this, blockPos3);
         List zoneBoundaryWalls = LivingCaveZoneCache.INSTANCE.getZoneBoundaryWalls(LivingCaveZoneCache.INSTANCE.getCurrentZoneByY());
         PathfindingEngine.handlePathfindingEngineAlt(
            pathfindingEngine3,
            spatialTarget3,
            (PathTravelModes)item2,
            new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> WalkTaskRunner.resolveWalkTo(this, blockPos3, (java.lang.String) str)), 0.5, vec3, flag, walkSettings, zoneBoundaryWalls, false),
            null,
            10,
            null
         );
         return true;
      }
   }

   public static boolean matchesWalkTaskRunner(WalkTaskRunner walkTaskRunner, BlockPos pos, Vec3 vec, boolean flag, Function1 callback, int idx, Object obj) {
      if ((idx & 2) != 0) {
         vec = null;
      }

      if ((idx & 4) != 0) {
         flag = true;
      }

      return walkTaskRunner.canHandleBlockPos(pos, vec, flag, callback);
   }

   public final void resetState() {
      if (this.blockPos != null) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      this.blockPos = null;
      this.blockPosPrimary = null;
      this.enabledPrimary = false;
      this.enabled = false;
      this.itemSet.clear();
   }

   public static final boolean matchesWalkTaskRunner(WalkTaskRunner walkTaskRunner, BlockPos pos) {
      return walkTaskRunner.itemSet.contains(pos);
   }

   public static final void processWalkTaskRunner(WalkTaskRunner walkTaskRunner, BlockPos pos) {
      if (Objects.equals(walkTaskRunner.blockPos, pos)) {
         walkTaskRunner.enabled = true;
      }
   }

   public static final Unit resolveWalkTo(WalkTaskRunner walkTaskRunner, BlockPos pos, String str) {
      NebulaChatLogger.logText(walkTaskRunner.label, "Walk to " + pos.toShortString() + " failed: " + str);
      if (Objects.equals(walkTaskRunner.blockPos, pos)) {
         walkTaskRunner.enabledPrimary = true;
      }

      return Unit.INSTANCE;
   }

}
