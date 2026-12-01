package zip.nebula.client.util.pathfinding.walk;

import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;

import zip.nebula.client.util.pathfinding.engine.PathfinderSessionLogger;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.search.PathResult;
public final class WalkSessionContext {
   public final PlayerPhysicsSimulator simPlayerState;
   public PathfindingEngine.Settings component;
   public final PathResult walkRoute;
   public final WalkProgress walkProgress;
   public boolean active;
   public final String label;
   public Vec3 targetPosition;
   public final List items;
   public final WalkPathExecutor pathWalker;

   public final List getItems() {
      return this.walkRoute.getKeynodes();
   }

   public final void handleSessionContext(long longVal, boolean flag) {
      if (this.walkProgress.getPathTarget() != null && !this.getItems().isEmpty() && !this.active) {
         this.pathWalker.processTimestampAlt(longVal, flag);
      } else {
         this.updateSessionContext();
      }
   }

   public final PathfindingEngine.Settings getComponent() {
      return this.component;
   }

   public final List getItemsAlt() {
      return this.items;
   }

   public final WalkPathExecutor getPathWalker() {
      return this.pathWalker;
   }

   public final void updateSessionContext() {
      this.active = true;
   }

   public final PathResult getWalkRoute() {
      return this.walkRoute;
   }

   public final Vec3 getTargetPosition() {
      return this.targetPosition;
   }

   public final PlayerPhysicsSimulator getSimPlayerState() {
      return this.simPlayerState;
   }

   public final void setTargetPosition(Vec3 targetPosition2) {
      this.targetPosition = targetPosition2;
   }

   public final boolean isActive() {
      return this.active;
   }

   public final SpatialTarget getPathOptions() {
      return this.walkProgress.getPathTarget();
   }

   public final List getItemsNow() {
      return this.walkRoute.getLookPoints();
   }

   public WalkSessionContext(PlayerPhysicsSimulator simPlayerState2, PathfindingEngine.Settings component2, PathResult walkRoute2, WalkProgress walkProgress2, WalkPathExecutor walkPathExecutor) {
      this.simPlayerState = simPlayerState2;
      this.component = component2;
      this.walkRoute = walkRoute2;
      this.walkProgress = walkProgress2;
      this.label = PathfinderSessionLogger.INSTANCE.getTextSecondary();
      this.items = walkPathExecutor != null ? new ArrayList() : null;
      this.pathWalker = new WalkPathExecutor(this, walkPathExecutor);
   }

   public WalkSessionContext(
      PlayerPhysicsSimulator playerPhysicsSimulator, PathfindingEngine.Settings settings, PathResult pathResult, WalkProgress walkProgress2, WalkPathExecutor walkPathExecutor, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 16) != 0) {
         walkPathExecutor = null;
      }

      this(playerPhysicsSimulator, settings, pathResult, walkProgress2, walkPathExecutor);
   }

   public final void updateSessionContextNow() {
      this.walkProgress.setPathIndex(this.getItems().size());
      this.updateSessionContext();
   }

   public final WalkProgress getWalkProgress() {
      return this.walkProgress;
   }

   public final PathResult getWalkRouteComponent() {
      return this.walkRoute;
   }

   public final void recordText(String str) {
      if (this.items != null) {
         this.items.add(str);
      } else {
         PathfinderSessionLogger.INSTANCE.applyText(this.label + ": " + str);
      }
   }

   public final void setComponent(PathfindingEngine.Settings component2) {
      this.component = component2;
   }
}
