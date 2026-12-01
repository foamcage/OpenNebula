package zip.nebula.client.util.pathfinding.engine;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;

import net.minecraft.core.BlockPos;
import zip.nebula.client.util.pathfinding.aotv.AotvChainExecutor;
import zip.nebula.client.util.pathfinding.aotv.AotvTeleport;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.flight.FlightSegmentExecutor;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.search.PathPlanExecutor;
import zip.nebula.client.util.pathfinding.search.PathResult;
public final class PathOverlayRenderer {
   public static final PathOverlayRenderer INSTANCE = new PathOverlayRenderer();
   public static final Color VIOLET_COLOR = new Color(185, 90, 255);
   public static final Color CYAN_COLOR = new Color(80, 200, 255);
   public static final Color MINT_COLOR = new Color(90, 255, 140);
   public static final Color AMBER_COLOR = new Color(255, 170, 60);
   public static final Color WHITE_COLOR = ColorUtil.withAlpha(Color.white, 160);
   public static PathfindingEngine.Preview component;

   private AABB resolveBounds(Vec3 vec) {
      return new AABB(vec.x - 0.3, vec.y, vec.z - 0.3, vec.x + 0.3, vec.y + 0.2, vec.z + 0.3);
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (component != null) {
         PathfindingEngine.Preview preview = component;
         INSTANCE.handleRenderDEvent(render3DEvent, preview.getSegments(), preview.getStart(), -1);
      }

      PathPlan plan = PathPlanExecutor.INSTANCE.getPlan();
      if (plan != null) {
         PathPlan pathPlan = plan;
         plan = PathPlanExecutor.INSTANCE.isRunning() ? pathPlan : null;
         if (plan != null) {
            PathPlan pathPlan2 = plan;
            INSTANCE.handleRenderDEvent(render3DEvent, pathPlan2.getSegments(), null, PathPlanExecutor.INSTANCE.getCounter());
         }
      }

      if (MovementPathExecutor.INSTANCE.isRunning()) {
         PathExecutorProfiler.ExecutionStage RENDER = PathExecutorProfiler.ExecutionStage.RENDER;
         long executorProfiler = PathExecutorProfiler.INSTANCE.getExecutorProfiler();
         if (executorProfiler == Long.MIN_VALUE) {
            INSTANCE.handleRenderDEvent(render3DEvent);
         } else {
            try {
               INSTANCE.handleRenderDEvent(render3DEvent);
            } finally {
               PathExecutorProfiler.INSTANCE.handleExecutionStage(RENDER, executorProfiler);
            }
         }
      }

      if (FlightSegmentExecutor.INSTANCE.isRunning()) {
         WorldRender3D.INSTANCE
            .handleRenderDEventAlt(render3DEvent, FlightSegmentExecutor.INSTANCE.getItems(), ColorUtil.withAlpha(CYAN_COLOR, 200), 3.0, true);
      }

      if (AotvChainExecutor.INSTANCE.isRunning()) {
         List items = AotvChainExecutor.INSTANCE.getItems();
         LocalPlayer player = MinecraftAccessor.getPlayer();
         this.handleRenderDEvent(render3DEvent, items, player != null ? MobHeadTextureUtil.resolveVecForEntity(player, render3DEvent.getTickDelta()) : null, 220, 3.0);
      }
   }

   private void handleRenderDEvent(Render3DEvent render3DEvent) {
      PathResult walkRoute = MovementPathExecutor.INSTANCE.getWalkRoute();
      if (walkRoute != null) {
         List keynodes = walkRoute.getKeynodes();
         if (keynodes != null) {
            List list = keynodes;
            if (list.isEmpty()) {
               return;
            }

            int pathExecutorNow = MovementPathExecutor.INSTANCE.getPathExecutorNow();
            Vec3 targetPosition = MovementPathExecutor.INSTANCE.getTargetPosition();
            PathfindingEngine.Settings component2 = MovementPathExecutor.INSTANCE.getComponent();
            Vec3 vec = component2 != null ? component2.getTargetPosition() : null;
            double value = Math.sin((double)System.currentTimeMillis() / 1500.0);
            double value2 = value * value;
            double value3 = ((double)20 + (double)180 * value2) / (double)220 * (double)2 + (double)1;
            Iterable iterable = list;
            int idx = 0;

            for (Object item : iterable) {
               int index = idx++;
               if (index < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               KeyNode keyNode = (KeyNode)item;
               float amount = (float)index / (float)RangesKt.coerceAtLeast(CollectionsKt.getLastIndex(list), 1);
               Color color = ColorUtil.withAlpha(Color.getHSBColor(0.78F - 0.08F * amount, 0.85F, 1.0F), 150);
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  INSTANCE.resolveBoundsNow(keyNode.createPosition()),
                  index == pathExecutorNow ? ColorUtil.withAlpha(VIOLET_COLOR, 160) : WHITE_COLOR,
                  color,
                  value3,
                  false,
                  true,
                  16,
                  null
               );
            }

            if (vec != null) {
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE, render3DEvent, new AABB(vec, vec).inflate(0.3), WHITE_COLOR, VIOLET_COLOR, 0.0, false, false, 24, null
               );
            }

            if (targetPosition != null) {
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  new AABB(targetPosition, targetPosition).inflate(0.1),
                  new Color(167, 87, 162),
                  ColorUtil.withAlpha(VIOLET_COLOR, 255),
                  0.0,
                  false,
                  false,
                  24,
                  null
               );
            }

            return;
         }
      }
   }

   private void handleRenderDEvent(Render3DEvent render3DEvent, List list, Vec3 vec, int idx) {
      Object obj = null;
      obj = vec;
      Iterable iterable = list;
      int index = 0;

      for (Object item : iterable) {
         int index2 = index++;
         if (index2 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         PathSegment pathSegment = (PathSegment)item;
         boolean flag = idx < 0 || index2 == idx;
         int index3 = flag ? 220 : 90;
         double value = index2 == idx ? 3.0 : 1.5;
         switch ((Object) (pathSegment)) {
            case zip.nebula.client.util.pathfinding.engine.PathSegment.Walk _ -> {
      if (index2 != idx || !MovementPathExecutor.INSTANCE.isRunning()) {
                  Iterable points = ((PathSegment.Walk)pathSegment).getPoints();
                  Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(points, 10));

                  for (Object item2 : points) {
                     PathPoint pathPoint = (PathPoint)item2;
                     list2.add(pathPoint.getFeet());
                  }

                  List list3 = (List)list2;
                  points = list3;

                  for (Object item3 : points) {
                     Vec3 vec2 = (Vec3)item3;
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        INSTANCE.resolveBoundsNow(vec2),
                        ColorUtil.withAlpha(WHITE_COLOR, index3 / 3),
                        ColorUtil.withAlpha(VIOLET_COLOR, index3),
                        value / (double)2,
                        false,
                        true,
                        16,
                        null
                     );
                  }

                  WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, list3, ColorUtil.withAlpha(VIOLET_COLOR, index3), value, true);
               }
            }
            case zip.nebula.client.util.pathfinding.engine.PathSegment.Fly _ -> {
      if (index2 != idx || !FlightSegmentExecutor.INSTANCE.isRunning()) {
                  WorldRender3D.INSTANCE
                     .handleRenderDEventAlt(
                        render3DEvent, ((PathSegment.Fly)pathSegment).getPoints(), ColorUtil.withAlpha(CYAN_COLOR, index3), value, true
                     );
               }
            }
            case zip.nebula.client.util.pathfinding.engine.PathSegment.Etherwarp _ -> {
      Iterable teleports = ((PathSegment.Etherwarp)pathSegment).getTeleports();
      boolean matched = false;
      for (Object item4 : teleports) {
                  EtherwarpTeleport etherwarpTeleport = (EtherwarpTeleport)item4;
                  INSTANCE.handleRenderDEventAlt(render3DEvent, etherwarpTeleport.getTarget(), index3, value);
               }
            }
            case zip.nebula.client.util.pathfinding.engine.PathSegment.Aotv _ -> {
      if (index2 != idx || !AotvChainExecutor.INSTANCE.isRunning()) {
                  INSTANCE.handleRenderDEvent(render3DEvent, ((PathSegment.Aotv)pathSegment).getTeleports(), (Vec3)obj, index3, value);
               }
            }
            case null, default -> {
      throw new NoWhenBranchMatchedException();
            }
         }

         Vec3 vec3 = INSTANCE.resolvePosition(pathSegment);
         if (vec3 == null) {
            vec3 = (Vec3)obj;
         }

         obj = vec3;
      }
   }

   public final void setComponent(PathfindingEngine.Preview preview) {
      component = preview;
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      component = null;
   }

   private Vec3 resolvePosition(PathSegment pathSegment) {
      return switch ((Object) (pathSegment)) {
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Walk _ -> {
            PathPoint pathPoint = (PathPoint)CollectionsKt.lastOrNull(((PathSegment.Walk)pathSegment).getPoints());
            yield pathPoint != null ? pathPoint.getFeet() : null;
         }
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Fly _ -> (Vec3)CollectionsKt.lastOrNull(((PathSegment.Fly)pathSegment).getPoints());
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Etherwarp _ -> {
            EtherwarpTeleport etherwarpTeleport = (EtherwarpTeleport)CollectionsKt.lastOrNull(((PathSegment.Etherwarp)pathSegment).getTeleports());
            yield etherwarpTeleport != null ? etherwarpTeleport.getFeet() : null;
         }
         case zip.nebula.client.util.pathfinding.engine.PathSegment.Aotv _ -> {
            AotvTeleport aotvTeleport = (AotvTeleport)CollectionsKt.lastOrNull(((PathSegment.Aotv)pathSegment).getTeleports());
            yield aotvTeleport != null ? aotvTeleport.getFeet() : null;
         }
         case null, default -> throw new NoWhenBranchMatchedException();
      };
   }

   private AABB resolveBoundsNow(Vec3 vec) {
      return new AABB(vec.x - 0.5, vec.y - 1.0, vec.z - 0.5, vec.x + 0.5, vec.y, vec.z + 0.5);
   }

   private void handleRenderDEventAlt(Render3DEvent render3DEvent, BlockPos pos, int idx, double doubleVal) {
      WorldRender3D.handleWorldRender(
         WorldRender3D.INSTANCE,
         render3DEvent,
         new AABB(pos),
         ColorUtil.withAlpha(MINT_COLOR, idx / 4),
         ColorUtil.withAlpha(MINT_COLOR, idx),
         doubleVal,
         false,
         false,
         16,
         null
      );
   }

   private void handleRenderDEvent(Render3DEvent render3DEvent, List list, Vec3 vec, int idx, double doubleVal) {
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         AotvTeleport aotvTeleport = (AotvTeleport)item;
         list2.add(aotvTeleport.getFeet());
      }

      List list3 = (List)list2;
      iterable = list3;

      for (Object item2 : iterable) {
         Vec3 vec2 = (Vec3)item2;
         WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            render3DEvent,
            INSTANCE.resolveBounds(vec2),
            ColorUtil.withAlpha(AMBER_COLOR, idx / 3),
            ColorUtil.withAlpha(AMBER_COLOR, idx),
            doubleVal,
            false,
            false,
            16,
            null
         );
      }

      WorldRender3D.INSTANCE
         .handleRenderDEventAlt(
            render3DEvent, CollectionsKt.plus(CollectionsKt.listOfNotNull(vec), list3), ColorUtil.withAlpha(AMBER_COLOR, idx), doubleVal, false
         );
   }
}
