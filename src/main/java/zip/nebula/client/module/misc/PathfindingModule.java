package zip.nebula.client.module.misc;

import java.awt.Color;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.command.PathfindingCommand;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.feature.routes.engine.TravelWeightsFeature;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.util.pathfinding.aotv.AotvCastTracker;
import zip.nebula.client.util.pathfinding.aotv.AotvChainExecutor;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.flight.FlightSegmentExecutor;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.engine.PathExecutorProfiler;
import zip.nebula.client.util.pathfinding.engine.PathOverlayRenderer;
import zip.nebula.client.util.pathfinding.search.PathPlanExecutor;
import zip.nebula.client.util.pathfinding.search.PathSearchExecutor;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsProfileTracker;
import zip.nebula.client.util.pathfinding.physics.PlayerSimulatorParityChecker;
import zip.nebula.client.util.pathfinding.etherwarp.ZeroPingEtherwarpExecutor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;

public final class PathfindingModule extends FeatureModule {
   public static final PathfindingModule INSTANCE = new PathfindingModule();
   public static final String ROUTE = "route";
   public static final Role role = Role.Premium;
   public static List ITEMS;
   public static List ACTIVE_ITEMS;
   public static List items = new ArrayList();
   public static List activeItems;
   public static List currentItems = new ArrayList();
   public static Map entriesByKey = new LinkedHashMap();
   public static List primaryItems = CollectionsKt.emptyList();
   public static final Color WHITE_COLOR = ColorUtil.withAlpha(Color.white, 160);
   public static final Color VIOLET_COLOR = new Color(185, 90, 255);
   public static final Color HIGHLIGHT_COLOR = new Color(195, 177, 225);

   public final void setEntriesByKey(Map map) {
      entriesByKey = map;
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      Iterable iterable = primaryItems;

      for (Object item : iterable) {
         AABB bounds = (AABB)item;
         WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            render3DEvent,
            bounds,
            ColorUtil.withAlpha(VIOLET_COLOR, 20),
            ColorUtil.withAlpha(VIOLET_COLOR, 150),
            1.0,
            false,
            true,
            16,
            null
         );
      }

      List list = items;
      Iterable iterable2 = list;

      for (Object item2 : iterable2) {
         Vec3 vec = (Vec3)item2;
         AABB bounds2 = new AABB(vec.x + 0.1, vec.y + 0.1, vec.z + 0.1, vec.x - 0.1, vec.y - 0.1, vec.z - 0.1);
         Color color = WHITE_COLOR;
         Color color2 = HIGHLIGHT_COLOR;
         WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, bounds2, color, color2, 1.0, false, false);
      }

      List list2 = currentItems;
      Iterable iterable3 = list2;

      for (Object item3 : iterable3) {
         Vec3 vec2 = (Vec3)item3;
         boolean flag = entriesByKey.get(vec2) != null;
         Color color3 = (Color)entriesByKey.get(vec2);
         if (color3 == null) {
            color3 = HIGHLIGHT_COLOR;
         }

         Color color4 = color3;
         WorldRender3D.INSTANCE
            .handleRenderDEvent(
               render3DEvent, new AABB(vec2.x + 1.0, vec2.y, vec2.z + 1.0, vec2.x, vec2.y + 1.0, vec2.z), color4, WHITE_COLOR, flag ? 0.0 : 2.0, true, true
            );
      }

      List list3 = activeItems;
      if (list3 != null) {
         Iterable iterable4 = list3;

         for (Object item4 : iterable4) {
            Vec3 vec3 = (Vec3)item4;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               new AABB(vec3.x + 1.0, vec3.y, vec3.z + 1.0, vec3.x, vec3.y + 1.0, vec3.z),
               WHITE_COLOR,
               HIGHLIGHT_COLOR,
               2.0,
               false,
               true,
               16,
               null
            );
         }
      }
   }

   public final void setPrimaryItems(List list) {
      primaryItems = list;
   }

   @Override
   public Role getRequiredRole() {
      return role;
   }

   public final void setItems(List list) {
      items = list;
   }

   @Override
   public String getIconName() {
      return ROUTE;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return ITEMS;
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return ACTIVE_ITEMS;
   }

   public final List getCurrentItems() {
      return currentItems;
   }

   public PathfindingModule() {
      super("Misc", "Pathfinding", "A completely new pathfinding system with even more natural, human-like rotations.");
   }


   public final void setActiveItems(List list) {
      activeItems = list;
   }

   public final void setCurrentItems(List list) {
      currentItems = list;
   }

   public final List getPrimaryItems() {
      return primaryItems;
   }

   public final List getItems() {
      return items;
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         ACTIVE_ITEMS = CollectionsKt.listOf(PathfindingCommand.INSTANCE);
         Object[] objs = new Object[]{
            INSTANCE,
            PathfindingMapCache.INSTANCE,
            WorldCachingHudFeature.INSTANCE,
            FlightSegmentExecutor.INSTANCE,
            MovementPathExecutor.INSTANCE,
            PathSearchExecutor.INSTANCE,
            PathOverlayRenderer.INSTANCE,
            PlayerSimulatorParityChecker.INSTANCE,
            EtherwarpExecutorTask.INSTANCE,
            ZeroPingEtherwarpExecutor.INSTANCE,
            PathfindingEngine.INSTANCE,
            PathPlanExecutor.INSTANCE,
            AotvChainExecutor.INSTANCE,
            AotvCastTracker.INSTANCE,
            PathfindingSettingsFeature.INSTANCE,
            PlayerPhysicsProfileTracker.INSTANCE,
            TravelWeightsFeature.INSTANCE,
            PathExecutorProfiler.INSTANCE
         };
         ITEMS = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
