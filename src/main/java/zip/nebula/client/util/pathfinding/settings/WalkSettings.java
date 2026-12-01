package zip.nebula.client.util.pathfinding.settings;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteSegmentProvider;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.feature.routes.waypoint.EtherwarpPlanResult;
import zip.nebula.client.feature.routes.waypoint.EtherwarpTarget;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.aotv.AotvChainExecutor;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpPathConfig;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpTeleport;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpWaypoint;
import zip.nebula.client.util.pathfinding.etherwarp.ZeroPingEtherwarpExecutor;
import zip.nebula.client.util.pathfinding.grid.KeyNode;
import zip.nebula.client.util.pathfinding.physics.MovementPathExecutor;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.search.PathPlan;
import zip.nebula.client.util.pathfinding.search.PathPlanExecutor;
import zip.nebula.client.util.pathfinding.search.PathPlanner;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.search.PathSearchDiagnostics;
import zip.nebula.client.util.pathfinding.search.PathSearchExecutor;
import zip.nebula.client.util.pathfinding.search.PathSearchStatus;
import zip.nebula.client.util.pathfinding.search.PlanRequest;
import zip.nebula.client.util.pathfinding.search.SearchBudget;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class WalkSettings {
      public final PathRotationSettings rotationSettings;
      public final boolean waitForPlayerToStop;
      public final PathfindingEngine.SneakPolicy sneakPolicy;
      public final boolean sneakToCancelVelo;
      public final boolean jumpOffEdge;
      public final boolean noRotations;
      public final Function1 positionFilter;
      public final Integer maxY;
      public final boolean continueSneakWhenDone;
      public final double nearEndSneakDistance;
      public final Boolean parkour;
      public static boolean active;

      public final Boolean isParkour() {
         return this.parkour;
      }

      public final boolean isContinueSneakWhenDone() {
         return this.continueSneakWhenDone;
      }

      public final boolean isNoRotations() {
         return this.noRotations;
      }

      public final PathfindingEngine.SneakPolicy getSneakPolicy() {
         return this.sneakPolicy;
      }

      public final PathRotationSettings getRotationSettings() {
         return this.rotationSettings;
      }

      public final boolean isJumpOffEdge() {
         return this.jumpOffEdge;
      }

      public final double getNearEndSneakDistance() {
         return this.nearEndSneakDistance;
      }

      public static boolean shouldWalkSettings() {
         return false;
      }

      public WalkSettings() {
         this(null, false, null, false, false, false, null, null, false, 0.0, null, 2047, null);
      }

      public WalkSettings(
         PathRotationSettings rotationSettings2,
         boolean waitForPlayerToStop2,
         PathfindingEngine.SneakPolicy sneakPolicy2,
         boolean sneakToCancelVelo2,
         boolean jumpOffEdge2,
         boolean noRotations2,
         Function1 positionFilter2,
         Integer maxY2,
         boolean continueSneakWhenDone2,
         double nearEndSneakDistance2,
         Boolean parkour2
      ) {
         this.rotationSettings = rotationSettings2;
         this.waitForPlayerToStop = waitForPlayerToStop2;
         this.sneakPolicy = sneakPolicy2;
         this.sneakToCancelVelo = sneakToCancelVelo2;
         this.jumpOffEdge = jumpOffEdge2;
         this.noRotations = noRotations2;
         this.positionFilter = positionFilter2;
         this.maxY = maxY2;
         this.continueSneakWhenDone = continueSneakWhenDone2;
         this.nearEndSneakDistance = nearEndSneakDistance2;
         this.parkour = parkour2;
      }

      public WalkSettings(
         PathRotationSettings rotationSettings2,
         boolean flag,
         PathfindingEngine.SneakPolicy sneakPolicy2,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         Function1 callback,
         Integer intVal,
         boolean flag5,
         double doubleVal,
         Boolean boolVal,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            rotationSettings2 = new PathRotationSettings(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 127, null);
         }

         if ((idx & 2) != 0) {
            flag = false;
         }

         if ((idx & 4) != 0) {
            sneakPolicy2 = PathfindingEngine.SneakPolicy.DYNAMIC;
         }

         if ((idx & 8) != 0) {
            flag2 = false;
         }

         if ((idx & 16) != 0) {
            flag3 = false;
         }

         if ((idx & 32) != 0) {
            flag4 = false;
         }

         if ((idx & 64) != 0) {
            callback = null;
         }

         if ((idx & 128) != 0) {
            intVal = null;
         }

         if ((idx & 256) != 0) {
            flag5 = false;
         }

         if ((idx & 512) != 0) {
            doubleVal = 0.0;
         }

         if ((idx & 1024) != 0) {
            boolVal = null;
         }

         this(rotationSettings2, flag, sneakPolicy2, flag2, flag3, flag4, callback, intVal, flag5, doubleVal, boolVal);
      }

      static {
         setActive(true);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WalkSettings)) {
            return false;
         } else {
            WalkSettings walkSettings = (WalkSettings)other;
            if (!Objects.equals(this.rotationSettings, walkSettings.rotationSettings)) {
               return false;
            } else if (this.waitForPlayerToStop != walkSettings.waitForPlayerToStop) {
               return false;
            } else if (this.sneakPolicy != walkSettings.sneakPolicy) {
               return false;
            } else if (this.sneakToCancelVelo != walkSettings.sneakToCancelVelo) {
               return false;
            } else if (this.jumpOffEdge != walkSettings.jumpOffEdge) {
               return false;
            } else if (this.noRotations != walkSettings.noRotations) {
               return false;
            } else if (!Objects.equals(this.positionFilter, walkSettings.positionFilter)) {
               return false;
            } else if (!Objects.equals(this.maxY, walkSettings.maxY)) {
               return false;
            } else if (this.continueSneakWhenDone != walkSettings.continueSneakWhenDone) {
               return false;
            } else {
               return !(Double.compare(this.nearEndSneakDistance, walkSettings.nearEndSneakDistance) != 0) && (Objects.equals(this.parkour, walkSettings.parkour));
            }
         }
      }

      @Override
      public String toString() {
         Boolean parkour2 = this.parkour;
         double nearEndSneakDistance2 = this.nearEndSneakDistance;
         boolean continueSneakWhenDone2 = this.continueSneakWhenDone;
         Integer maxY2 = this.maxY;
         Function1 positionFilter2 = this.positionFilter;
         boolean noRotations2 = this.noRotations;
         boolean jumpOffEdge2 = this.jumpOffEdge;
         boolean sneakToCancelVelo2 = this.sneakToCancelVelo;
         PathfindingEngine.SneakPolicy sneakPolicy2 = this.sneakPolicy;
         boolean waitForPlayerToStop2 = this.waitForPlayerToStop;
         PathRotationSettings rotationSettings2 = this.rotationSettings;
         return "WalkSettings(rotationSettings="
            + rotationSettings2
            + ", waitForPlayerToStop="
            + waitForPlayerToStop2
            + ", sneakPolicy="
            + sneakPolicy2
            + ", sneakToCancelVelo="
            + sneakToCancelVelo2
            + ", jumpOffEdge="
            + jumpOffEdge2
            + ", noRotations="
            + noRotations2
            + ", positionFilter="
            + positionFilter2
            + ", maxY="
            + maxY2
            + ", continueSneakWhenDone="
            + continueSneakWhenDone2
            + ", nearEndSneakDistance="
            + nearEndSneakDistance2
            + ", parkour="
            + parkour2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.rotationSettings == null ? 0 : this.rotationSettings.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.waitForPlayerToStop);
         idx = idx * 31 + this.sneakPolicy.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.sneakToCancelVelo);
         idx = idx * 31 + Boolean.hashCode(this.jumpOffEdge);
         idx = idx * 31 + Boolean.hashCode(this.noRotations);
         idx = idx * 31 + (this.positionFilter == null ? 0 : this.positionFilter.hashCode());
         idx = idx * 31 + (this.maxY == null ? 0 : this.maxY.hashCode());
         idx = idx * 31 + Boolean.hashCode(this.continueSneakWhenDone);
         idx = idx * 31 + Double.hashCode(this.nearEndSneakDistance);
         return idx * 31 + (this.parkour == null ? 0 : this.parkour.hashCode());
      }

      public static void setActive(boolean flag) {
         active = flag;
      }

      public static WalkSettings copyWithDefaults(
         WalkSettings walkSettings,
         PathRotationSettings rotationSettings2,
         boolean flag,
         PathfindingEngine.SneakPolicy sneakPolicy2,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         Function1 callback,
         Integer intVal,
         boolean flag5,
         double doubleVal,
         Boolean boolVal,
         int idx,
         Object obj
      ) {
         if ((idx & 1) != 0) {
            rotationSettings2 = walkSettings.rotationSettings;
         }

         if ((idx & 2) != 0) {
            flag = walkSettings.waitForPlayerToStop;
         }

         if ((idx & 4) != 0) {
            sneakPolicy2 = walkSettings.sneakPolicy;
         }

         if ((idx & 8) != 0) {
            flag2 = walkSettings.sneakToCancelVelo;
         }

         if ((idx & 16) != 0) {
            flag3 = walkSettings.jumpOffEdge;
         }

         if ((idx & 32) != 0) {
            flag4 = walkSettings.noRotations;
         }

         if ((idx & 64) != 0) {
            callback = walkSettings.positionFilter;
         }

         if ((idx & 128) != 0) {
            intVal = walkSettings.maxY;
         }

         if ((idx & 256) != 0) {
            flag5 = walkSettings.continueSneakWhenDone;
         }

         if ((idx & 512) != 0) {
            doubleVal = walkSettings.nearEndSneakDistance;
         }

         if ((idx & 1024) != 0) {
            boolVal = walkSettings.parkour;
         }

         return walkSettings.resolveWalkSettings(rotationSettings2, flag, sneakPolicy2, flag2, flag3, flag4, callback, intVal, flag5, doubleVal, boolVal);
      }

      public final boolean isWaitForPlayerToStop() {
         return this.waitForPlayerToStop;
      }

      public static boolean isActive() {
         return active;
      }

      public final WalkSettings resolveWalkSettings(
         PathRotationSettings rotationSettings2,
         boolean flag,
         PathfindingEngine.SneakPolicy sneakPolicy2,
         boolean flag2,
         boolean flag3,
         boolean flag4,
         Function1 callback,
         Integer intVal,
         boolean flag5,
         double doubleVal,
         Boolean boolVal
      ) {
         return new WalkSettings(rotationSettings2, flag, sneakPolicy2, flag2, flag3, flag4, callback, intVal, flag5, doubleVal, boolVal);
      }

      public final Function1 getPositionFilter() {
         return this.positionFilter;
      }

      public final Integer getMaxY() {
         return this.maxY;
      }
   
      public WalkSettings(boolean flag) {
         this((PathRotationSettings) null, false, (PathfindingEngine.SneakPolicy) null, false, false, flag, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, (Boolean) null, 2015, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathRotationSettings rotationSettings2, PathfindingEngine.SneakPolicy sneakPolicy2, boolean flag, kotlin.jvm.functions.Function1 callback) {
         this(rotationSettings2, false, sneakPolicy2, false, false, flag, callback, (Integer) null, false, 0.0, (Boolean) null, 1946, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathRotationSettings rotationSettings2, PathfindingEngine.SneakPolicy sneakPolicy2) {
         this(rotationSettings2, false, sneakPolicy2, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, (Boolean) null, 2042, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathRotationSettings rotationSettings2) {
         this(rotationSettings2, false, (PathfindingEngine.SneakPolicy) null, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, (Boolean) null, 2046, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathRotationSettings rotationSettings2, boolean flag, PathfindingEngine.SneakPolicy sneakPolicy2) {
         this(rotationSettings2, flag, sneakPolicy2, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, (Boolean) null, 2040, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathfindingEngine.SneakPolicy sneakPolicy2) {
         this((PathRotationSettings) null, false, sneakPolicy2, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, (Boolean) null, 2043, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathfindingEngine.SneakPolicy sneakPolicy2, boolean flag) {
         this((PathRotationSettings) null, false, sneakPolicy2, false, false, flag, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, (Boolean) null, 2011, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathRotationSettings rotationSettings2, PathfindingEngine.SneakPolicy sneakPolicy2, boolean flag) {
         this(rotationSettings2, false, sneakPolicy2, false, false, flag, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, (Boolean) null, 2010, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathfindingEngine.SneakPolicy sneakPolicy2, double doubleVal) {
         this((PathRotationSettings) null, false, sneakPolicy2, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, false, doubleVal, (Boolean) null, 1531, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(kotlin.jvm.functions.Function1 callback) {
         this((PathRotationSettings) null, false, (PathfindingEngine.SneakPolicy) null, false, false, false, callback, (Integer) null, false, 0.0, (Boolean) null, 1983, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(Boolean boolVal) {
         this((PathRotationSettings) null, false, (PathfindingEngine.SneakPolicy) null, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, boolVal, 1023, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathfindingEngine.SneakPolicy sneakPolicy2, boolean flag, Boolean boolVal) {
         this((PathRotationSettings) null, false, sneakPolicy2, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, flag, 0.0, boolVal, 763, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(boolean flag, PathfindingEngine.SneakPolicy sneakPolicy2) {
         this((PathRotationSettings) null, flag, sneakPolicy2, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, (Boolean) null, 2041, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(boolean flag, boolean flag2) {
         this((PathRotationSettings) null, flag, (PathfindingEngine.SneakPolicy) null, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, flag2, 0.0, (Boolean) null, 1789, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(Integer intVal) {
         this((PathRotationSettings) null, false, (PathfindingEngine.SneakPolicy) null, false, false, false, (kotlin.jvm.functions.Function1) null, intVal, false, 0.0, (Boolean) null, 1919, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathRotationSettings rotationSettings2, PathfindingEngine.SneakPolicy sneakPolicy2, Boolean boolVal) {
         this(rotationSettings2, false, sneakPolicy2, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, boolVal, 1018, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathRotationSettings rotationSettings2, PathfindingEngine.SneakPolicy sneakPolicy2, boolean flag, double doubleVal, Boolean boolVal) {
         this(rotationSettings2, false, sneakPolicy2, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, flag, doubleVal, boolVal, 250, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathfindingEngine.SneakPolicy sneakPolicy2, Boolean boolVal) {
         this((PathRotationSettings) null, false, sneakPolicy2, false, false, false, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, boolVal, 1019, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathRotationSettings rotationSettings2, boolean flag) {
         this(rotationSettings2, false, (PathfindingEngine.SneakPolicy) null, false, flag, false, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, (Boolean) null, 2030, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkSettings(PathfindingEngine.SneakPolicy sneakPolicy2, boolean flag, boolean flag2) {
         this((PathRotationSettings) null, false, sneakPolicy2, false, flag, flag2, (kotlin.jvm.functions.Function1) null, (Integer) null, false, 0.0, (Boolean) null, 1995, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
