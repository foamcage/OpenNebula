package zip.nebula.client.feature.routes.waypoint;

import kotlin.NoWhenBranchMatchedException;

import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
public final class RouteWaypointTemplates {
   public static final String resolveWalk(RouteBuilderCommand.Mode mode) {
      return switch (mode) {
         case Walk -> "Walk";
         case Aotv -> "AOTV";
         case Etherwarp -> "Etherwarp";
         case WaitTime -> "Wait";
         case WaitForPosition -> "Wait Pos";
         case ItemPlace -> "Item";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final RouteBuilderCommand.Mode resolveWaypointNode(RouteWaypoint routeWaypoint) {
      return switch ((Object) (routeWaypoint)) {
         case zip.nebula.client.feature.routes.waypoint.WalkWaypoint _ -> RouteBuilderCommand.Mode.Walk;
         case zip.nebula.client.feature.routes.waypoint.AotvWaypoint _ -> RouteBuilderCommand.Mode.Aotv;
         case zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint _ -> RouteBuilderCommand.Mode.Etherwarp;
         case zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint _ -> RouteBuilderCommand.Mode.WaitTime;
         case zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint _ -> RouteBuilderCommand.Mode.WaitForPosition;
         case zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint _ -> RouteBuilderCommand.Mode.ItemPlace;
         case null, default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final RouteWaypoint resolveWaypointNode(RouteWaypoint routeWaypoint, BlockPos pos) {
      return switch ((Object) (routeWaypoint)) {
         case zip.nebula.client.feature.routes.waypoint.WalkWaypoint _ -> (RouteWaypoint)WalkWaypoint.copyWithDefaults((WalkWaypoint)routeWaypoint, pos, null, null, null, 0.0, 30, null);
         case zip.nebula.client.feature.routes.waypoint.AotvWaypoint _ -> (RouteWaypoint)AotvWaypoint.copyWithDefaults((AotvWaypoint)routeWaypoint, pos, null, null, null, 0.0, 30, null);
         case zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint _ -> (RouteWaypoint)EtherwarpWaypoint.copyWithDefaults((EtherwarpWaypoint)routeWaypoint, pos, null, null, null, 14, null);
         case zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint _ -> (RouteWaypoint)WaitTimeWaypoint.copyWithDefaults((WaitTimeWaypoint)routeWaypoint, pos, 0L, 2, null);
         case zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint _ -> (RouteWaypoint)WaitForPositionWaypoint.copyWithDefaults((WaitForPositionWaypoint)routeWaypoint, pos, 0.0, 0L, null, false, 30, null);
         case zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint _ -> (RouteWaypoint)ItemPlaceWaypoint.copyWithDefaults((ItemPlaceWaypoint)routeWaypoint, pos, null, 0L, false, 14, null);
         case null, default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final RouteWaypoint resolveWaypointNodeAlt(RouteWaypoint routeWaypoint, RouteBuilderCommand.Mode mode) {
      if (mode == resolveWaypointNode(routeWaypoint)) {
         return routeWaypoint;
      } else {
         Boolean boolVal = switch ((Object) (routeWaypoint)) {
         case zip.nebula.client.feature.routes.waypoint.WalkWaypoint _ -> ((WalkWaypoint)routeWaypoint).isJumpAtEnd();
         case zip.nebula.client.feature.routes.waypoint.AotvWaypoint _ -> ((AotvWaypoint)routeWaypoint).isJumpAtEnd();
         case zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint _ -> ((EtherwarpWaypoint)routeWaypoint).isJumpAtEnd();
         case null, default -> null;
      };

         double value = switch ((Object) (routeWaypoint)) {
         case zip.nebula.client.feature.routes.waypoint.WalkWaypoint _ -> ((WalkWaypoint)routeWaypoint).getReachDistance();
         case zip.nebula.client.feature.routes.waypoint.AotvWaypoint _ -> ((AotvWaypoint)routeWaypoint).getReachDistance();
         case null, default -> 0.5;
      };

         return switch (mode) {
            case Walk -> (RouteWaypoint)(new WalkWaypoint(routeWaypoint.getPos(), routeWaypoint.getSneak(), routeWaypoint.getAllowMovement(), boolVal, value));
            case Aotv -> (RouteWaypoint)(new AotvWaypoint(routeWaypoint.getPos(), routeWaypoint.getSneak(), routeWaypoint.getAllowMovement(), boolVal, value));
            case Etherwarp -> (RouteWaypoint)(new EtherwarpWaypoint(routeWaypoint.getPos(), routeWaypoint.getSneak(), routeWaypoint.getAllowMovement(), boolVal));
            default -> RouteEditorFeature.INSTANCE.resolveWaypointNode(mode, routeWaypoint.getPos());
         };
      }
   }

   
}
