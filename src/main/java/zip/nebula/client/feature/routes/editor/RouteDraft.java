package zip.nebula.client.feature.routes.editor;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.feature.routes.engine.ForagingRoute;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.MiningRoute;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
public final class RouteDraft {
   public static final RouteDraft.Companion COMPANION = new RouteDraft.Companion(null);
   public final String name;
   public final RouteBuilderCommand.PrimaryMode type;
   public final List waypoints;
   public final String warpCommand;
   public final SkyBlockProfileTracker.Stage island;
   public final Map anchors;
   public final Map treeCenters;
   public static final int COMPOSE_STABILITY = 0;

   public final RouteDraft copy(String str, RouteBuilderCommand.PrimaryMode primaryMode, List list, String str2, SkyBlockProfileTracker.Stage stage, Map map, Map map2) {
      return new RouteDraft(str, primaryMode, list, str2, stage, map, map2);
   }

   public final RouteDraft insertWaypoint(int idx, RouteWaypoint routeWaypoint) {
      List list = CollectionsKt.toMutableList(this.waypoints);
      Object obj = null;
      Object item = null;
      list.add(idx, routeWaypoint);
      return copyWithDefaults(
         this,
         (String)item,
         (RouteBuilderCommand.PrimaryMode)obj,
         list,
         null,
         null,
         RouteDraft.IndexedMapOps.shiftKeysFromBridge(this.anchors, idx, 1),
         RouteDraft.IndexedMapOps.shiftKeysFromBridge(this.treeCenters, idx, 1),
         27,
         null
      );
   }

   public final Map getAnchors() {
      return this.anchors;
   }

   public final String validate() {
      if (StringsKt.isBlank(this.name)) {
         return "The route needs a name.";
      } else if (this.waypoints.isEmpty()) {
         return "Add at least one waypoint.";
      } else if (this.type == RouteBuilderCommand.PrimaryMode.Warp && StringsKt.isBlank(this.warpCommand)) {
         return "Set the warp command.";
      } else if (this.type == RouteBuilderCommand.PrimaryMode.Island && this.island == null) {
         return "Set the island.";
      } else {
         List waypoints2 = this.waypoints;
         int idx = 0;
         Iterator it = waypoints2.iterator();

         int index;
         index = -1;
         while (it.hasNext()) {

            Object obj = it.next();
            RouteWaypoint routeWaypoint = (RouteWaypoint)obj;
            if (routeWaypoint instanceof ItemPlaceWaypoint && StringsKt.isBlank(((ItemPlaceWaypoint)routeWaypoint).getItemId())) {
               index = idx;
               break;
            }

            idx++;
         }

         int index2 = index;
         return index2 >= 0 ? "Waypoint #" + (index2 + 1) + " has no item." : null;
      }
   }

   public final SkyBlockProfileTracker.Stage getIsland() {
      return this.island;
   }

   public final RouteDraft removeWaypoint(int idx) {
      List list = CollectionsKt.toMutableList(this.waypoints);
      Object obj = null;
      Object item = null;
      list.remove(idx);
      return copyWithDefaults(
         this,
         (String)item,
         (RouteBuilderCommand.PrimaryMode)obj,
         list,
         null,
         null,
         RouteDraft.IndexedMapOps.shiftKeysFromBridge(MapsKt.minus(this.anchors, Integer.valueOf(idx)), idx + 1, -1),
         RouteDraft.IndexedMapOps.shiftKeysFromBridge(MapsKt.minus(this.treeCenters, Integer.valueOf(idx)), idx + 1, -1),
         27,
         null
      );
   }

   public final RouteBase toRoute() {
      return switch (this.type) {
         case Simple -> (RouteBase)(new SimpleRoute(this.name, this.waypoints));
         case Warp -> (RouteBase)(new WarpRoute(this.name, this.warpCommand, this.island, this.waypoints));
         case Island -> {
            IslandRoute islandRoute = null;
            SkyBlockProfileTracker.Stage island2 = this.island;
            if (this.island == null) {
               island2 = SkyBlockProfileTracker.Stage.UNKNOWN;
            }

            islandRoute = new IslandRoute(this.name, island2, this.waypoints);
            yield islandRoute;
         }
         case Mining -> {
            String name2 = this.name;
            CharSequence warpCommand2 = this.warpCommand;
            CharSequence str;
            if (StringsKt.isBlank(warpCommand2)) {
               String text = name2;
               str = null;
               name2 = text;
            } else {
               str = warpCommand2;
            }

            String text2 = (String)str;
            Map anchors2 = this.anchors;
            List waypoints2 = this.waypoints;
            String text3 = text2;
            String text4 = name2;
            yield new MiningRoute(text4, text3, waypoints2, anchors2);
         }
         case Foraging -> {
            String name3 = this.name;
            CharSequence warpCommand3 = this.warpCommand;
            CharSequence text5;
            if (StringsKt.isBlank(warpCommand3)) {
               String text6 = name3;
               text5 = null;
               name3 = text6;
            } else {
               text5 = warpCommand3;
            }

            String text7 = (String)text5;
            Map treeCenters2 = this.treeCenters;
            List waypoints3 = this.waypoints;
            String text8 = text7;
            String text9 = name3;
            yield new ForagingRoute(text9, text8, waypoints3, treeCenters2);
         }
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public RouteDraft(String name2, RouteBuilderCommand.PrimaryMode type2, List waypoints2, String warpCommand2, SkyBlockProfileTracker.Stage island2, Map anchors2, Map treeCenters2) {
      this.name = name2;
      this.type = type2;
      this.waypoints = waypoints2;
      this.warpCommand = warpCommand2;
      this.island = island2;
      this.anchors = anchors2;
      this.treeCenters = treeCenters2;
   }

   public RouteDraft(
      String str, RouteBuilderCommand.PrimaryMode primaryMode, List list, String str2, SkyBlockProfileTracker.Stage stage, Map map, Map map2, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 4) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((idx & 8) != 0) {
         str2 = "";
      }

      if ((idx & 16) != 0) {
         stage = null;
      }

      if ((idx & 32) != 0) {
         map = MapsKt.emptyMap();
      }

      if ((idx & 64) != 0) {
         map2 = MapsKt.emptyMap();
      }

      this(str, primaryMode, list, str2, stage, map, map2);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RouteDraft)) {
         return false;
      } else {
         RouteDraft routeDraft = (RouteDraft)other;
         if (!Objects.equals(this.name, routeDraft.name)) {
            return false;
         } else if (this.type != routeDraft.type) {
            return false;
         } else if (!Objects.equals(this.waypoints, routeDraft.waypoints)) {
            return false;
         } else if (!Objects.equals(this.warpCommand, routeDraft.warpCommand)) {
            return false;
         } else if (this.island != routeDraft.island) {
            return false;
         } else {
            return (Objects.equals(this.anchors, routeDraft.anchors)) && (Objects.equals(this.treeCenters, routeDraft.treeCenters));
         }
      }
   }

   @Override
   public String toString() {
      Map treeCenters2 = this.treeCenters;
      Map anchors2 = this.anchors;
      SkyBlockProfileTracker.Stage island2 = this.island;
      String warpCommand2 = this.warpCommand;
      List waypoints2 = this.waypoints;
      RouteBuilderCommand.PrimaryMode type2 = this.type;
      String name2 = this.name;
      return "RouteDraft(name="
         + name2
         + ", type="
         + type2
         + ", waypoints="
         + waypoints2
         + ", warpCommand="
         + warpCommand2
         + ", island="
         + island2
         + ", anchors="
         + anchors2
         + ", treeCenters="
         + treeCenters2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.type.hashCode();
      idx = idx * 31 + this.waypoints.hashCode();
      idx = idx * 31 + this.warpCommand.hashCode();
      idx = idx * 31 + (this.island == null ? 0 : this.island.hashCode());
      idx = idx * 31 + this.anchors.hashCode();
      return idx * 31 + this.treeCenters.hashCode();
   }

   public final RouteDraft swapWaypoints(int idx, int index) {
      List list = CollectionsKt.toMutableList(this.waypoints);
      Object obj = null;
      Object item = null;
      Collections.swap(list, idx, index);
      return copyWithDefaults(
         this,
         (String)item,
         (RouteBuilderCommand.PrimaryMode)obj,
         list,
         null,
         null,
         RouteDraft.IndexedMapOps.swapKeysBridge(this.anchors, idx, index),
         RouteDraft.IndexedMapOps.swapKeysBridge(this.treeCenters, idx, index),
         27,
         null
      );
   }

   public final Map getTreeCenters() {
      return this.treeCenters;
   }

   public final String getName() {
      return this.name;
   }

   public final List getWaypoints() {
      return this.waypoints;
   }

   public static RouteDraft copyWithDefaults(
      RouteDraft routeDraft, String str, RouteBuilderCommand.PrimaryMode primaryMode, List list, String str2, SkyBlockProfileTracker.Stage stage, Map map, Map map2, int idx, Object obj
   ) {
      if ((idx & 1) != 0) {
         str = routeDraft.name;
      }

      if ((idx & 2) != 0) {
         primaryMode = routeDraft.type;
      }

      if ((idx & 4) != 0) {
         list = routeDraft.waypoints;
      }

      if ((idx & 8) != 0) {
         str2 = routeDraft.warpCommand;
      }

      if ((idx & 16) != 0) {
         stage = routeDraft.island;
      }

      if ((idx & 32) != 0) {
         map = routeDraft.anchors;
      }

      if ((idx & 64) != 0) {
         map2 = routeDraft.treeCenters;
      }

      return routeDraft.copy(str, primaryMode, list, str2, stage, map, map2);
   }

   public final String getWarpCommand() {
      return this.warpCommand;
   }

   public final RouteBuilderCommand.PrimaryMode getType() {
      return this.type;
   }

   public final RouteDraft replaceWaypoint(int idx, RouteWaypoint routeWaypoint) {
      List list = CollectionsKt.toMutableList(this.waypoints);
      Object obj = null;
      Object item = null;
      list.set(idx, routeWaypoint);
      return copyWithDefaults(this, (String)item, (RouteBuilderCommand.PrimaryMode)obj, list, null, null, null, null, 123, null);
   }

   public static final class Companion {
      public Companion() {
      }

      public final RouteDraft fromRoute(RouteBase routeBase) {
         RouteDraft routeDraft;
         switch ((Object) (routeBase)) {
            case zip.nebula.client.feature.routes.engine.SimpleRoute _ -> {
      routeDraft = new RouteDraft(((SimpleRoute)routeBase).getDisplayName(), RouteBuilderCommand.PrimaryMode.Simple, ((SimpleRoute)routeBase).getWaypoints());
            }
            case zip.nebula.client.feature.routes.engine.WarpRoute _ -> {
      routeDraft = new RouteDraft(((WarpRoute)routeBase).getDisplayName(), RouteBuilderCommand.PrimaryMode.Warp, ((WarpRoute)routeBase).getWaypoints(), ((WarpRoute)routeBase).getWarpCommand(), ((WarpRoute)routeBase).getIsland());
            }
            case zip.nebula.client.feature.routes.engine.IslandRoute _ -> {
      routeDraft = new RouteDraft(((IslandRoute)routeBase).getDisplayName(), RouteBuilderCommand.PrimaryMode.Island, ((IslandRoute)routeBase).getWaypoints(), ((IslandRoute)routeBase).getIsland());
            }
            case zip.nebula.client.feature.routes.engine.MiningRoute _ -> {
      String displayName = ((MiningRoute)routeBase).getDisplayName();
      RouteBuilderCommand.PrimaryMode Mining = RouteBuilderCommand.PrimaryMode.Mining;
      List waypoints2 = ((MiningRoute)routeBase).getWaypoints();
      String warpCommand2 = ((MiningRoute)routeBase).getWarpCommand();
      if (warpCommand2 == null) {
                  warpCommand2 = "";
               }
      routeDraft = new RouteDraft(displayName, Mining, waypoints2, warpCommand2, ((MiningRoute)routeBase).getWaypointAnchors());
            }
            case zip.nebula.client.feature.routes.engine.ForagingRoute _ -> {
      String displayName2 = ((ForagingRoute)routeBase).getDisplayName();
      RouteBuilderCommand.PrimaryMode Foraging = RouteBuilderCommand.PrimaryMode.Foraging;
      List waypoints3 = ((ForagingRoute)routeBase).getWaypoints();
      String warpCommand3 = ((ForagingRoute)routeBase).getWarpCommand();
      if (warpCommand3 == null) {
                  warpCommand3 = "";
               }
      routeDraft = new RouteDraft(
                  displayName2, Foraging, waypoints3, warpCommand3, null, null, ((ForagingRoute)routeBase).getTreeCenters(), 48, null
               );
            }
            case null, default -> {
      throw new NoWhenBranchMatchedException();
            }
         }

         return routeDraft;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   

   public final static class IndexedMapOps {
      private static final Map shiftKeysFrom(Map map, int idx, int offset) {
         Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
         Iterable entries = map.entrySet();
         Map map3 = map2;

         for (Object item : entries) {
            Entry entry = (Entry)item;
            int index = ((Number)entry.getKey()).intValue();
            Integer intVal = index >= idx ? index + offset : index;
            Entry entry2 = (Entry)item;
            Integer intVal2 = intVal;
            Object value = entry2.getValue();
            map3.put(intVal2, value);
         }

         return map3;
      }

      private static final Map swapKeys(Map map, int idx, int offset) {
         Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
         Iterable entries = map.entrySet();
         Map map3 = map2;

         for (Object item : entries) {
            Entry entry = (Entry)item;
            int index = ((Number)entry.getKey()).intValue();
            Integer intVal = index == idx ? offset : (index == offset ? idx : index);
            Entry entry2 = (Entry)item;
            Integer intVal2 = intVal;
            Object value = entry2.getValue();
            map3.put(intVal2, value);
         }

         return map3;
      }

      public static final Map shiftKeysFromBridge(Map map, int idx, int index) {
         return shiftKeysFrom(map, idx, index);
      }

      public static final Map swapKeysBridge(Map map, int idx, int index) {
         return swapKeys(map, idx, index);
      }
   }

   public RouteDraft(String str, RouteBuilderCommand.PrimaryMode primaryMode) {
      this(str, primaryMode, (java.util.List) null, (String) null, (SkyBlockProfileTracker.Stage) null, (java.util.Map) null, (java.util.Map) null, 124, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public RouteDraft(String str, RouteBuilderCommand.PrimaryMode primaryMode, String str2, SkyBlockProfileTracker.Stage stage) {
      this(str, primaryMode, (java.util.List) null, str2, stage, (java.util.Map) null, (java.util.Map) null, 100, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public RouteDraft(String str, RouteBuilderCommand.PrimaryMode primaryMode, java.util.List list) {
      this(str, primaryMode, list, (String) null, (SkyBlockProfileTracker.Stage) null, (java.util.Map) null, (java.util.Map) null, 120, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public RouteDraft(String str, RouteBuilderCommand.PrimaryMode primaryMode, java.util.List list, String str2, SkyBlockProfileTracker.Stage stage) {
      this(str, primaryMode, list, str2, stage, (java.util.Map) null, (java.util.Map) null, 96, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public RouteDraft(String str, RouteBuilderCommand.PrimaryMode primaryMode, java.util.List list, SkyBlockProfileTracker.Stage stage) {
      this(str, primaryMode, list, (String) null, stage, (java.util.Map) null, (java.util.Map) null, 104, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public RouteDraft(String str, RouteBuilderCommand.PrimaryMode primaryMode, java.util.List list, String str2, java.util.Map map) {
      this(str, primaryMode, list, str2, (SkyBlockProfileTracker.Stage) null, map, (java.util.Map) null, 80, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
