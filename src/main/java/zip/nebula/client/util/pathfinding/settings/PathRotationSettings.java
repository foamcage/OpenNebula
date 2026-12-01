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

public final class PathRotationSettings {
      public final double minLookAhead;
      public final double maxLookAhead;
      public final double lookAheadSpeedScale;
      public final double heightOffset;
      public final double rotationDurationScale;
      public final double distanceToLooking;
      public final boolean requireVisibleLookingAt;

      public static PathRotationSettings copyWithDefaults(
         PathRotationSettings rotationSettings, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, double doubleVal6, boolean flag, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            doubleVal = rotationSettings.minLookAhead;
         }

         if ((idx & 2) != 0) {
            doubleVal2 = rotationSettings.maxLookAhead;
         }

         if ((idx & 4) != 0) {
            doubleVal3 = rotationSettings.lookAheadSpeedScale;
         }

         if ((idx & 8) != 0) {
            doubleVal4 = rotationSettings.heightOffset;
         }

         if ((idx & 16) != 0) {
            doubleVal5 = rotationSettings.rotationDurationScale;
         }

         if ((idx & 32) != 0) {
            doubleVal6 = rotationSettings.distanceToLooking;
         }

         if ((idx & 64) != 0) {
            flag = rotationSettings.requireVisibleLookingAt;
         }

         return rotationSettings.resolveRotationSettings(doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, doubleVal6, flag);
      }

      public final boolean isRequireVisibleLookingAt() {
         return this.requireVisibleLookingAt;
      }

      public final double getLookAheadSpeedScale() {
         return this.lookAheadSpeedScale;
      }

      public final double getMaxLookAhead() {
         return this.maxLookAhead;
      }

      public PathRotationSettings() {
         this(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, false, 127, null);
      }

      public PathRotationSettings(double minLookAhead2, double maxLookAhead2, double lookAheadSpeedScale2, double heightOffset2, double rotationDurationScale2, double distanceToLooking2, boolean requireVisibleLookingAt2) {
         this.minLookAhead = minLookAhead2;
         this.maxLookAhead = maxLookAhead2;
         this.lookAheadSpeedScale = lookAheadSpeedScale2;
         this.heightOffset = heightOffset2;
         this.rotationDurationScale = rotationDurationScale2;
         this.distanceToLooking = distanceToLooking2;
         this.requireVisibleLookingAt = requireVisibleLookingAt2;
      }

      public PathRotationSettings(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, double doubleVal6, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            doubleVal = 3.0;
         }

         if ((idx & 2) != 0) {
            doubleVal2 = 25.0;
         }

         if ((idx & 4) != 0) {
            doubleVal3 = 10.0;
         }

         if ((idx & 8) != 0) {
            doubleVal4 = 1.62;
         }

         if ((idx & 16) != 0) {
            doubleVal5 = 1.0;
         }

         if ((idx & 32) != 0) {
            doubleVal6 = 12.0;
         }

         if ((idx & 64) != 0) {
            flag = false;
         }

         this(doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, doubleVal6, flag);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof PathRotationSettings)) {
            return false;
         } else {
            PathRotationSettings rotationSettings = (PathRotationSettings)other;
            if (Double.compare(this.minLookAhead, rotationSettings.minLookAhead) != 0) {
               return false;
            } else if (Double.compare(this.maxLookAhead, rotationSettings.maxLookAhead) != 0) {
               return false;
            } else if (Double.compare(this.lookAheadSpeedScale, rotationSettings.lookAheadSpeedScale) != 0) {
               return false;
            } else if (Double.compare(this.heightOffset, rotationSettings.heightOffset) != 0) {
               return false;
            } else if (Double.compare(this.rotationDurationScale, rotationSettings.rotationDurationScale) != 0) {
               return false;
            } else {
               return !(Double.compare(this.distanceToLooking, rotationSettings.distanceToLooking) != 0) && (this.requireVisibleLookingAt == rotationSettings.requireVisibleLookingAt);
            }
         }
      }

      @Override
      public String toString() {
         boolean requireVisibleLookingAt2 = this.requireVisibleLookingAt;
         double distanceToLooking2 = this.distanceToLooking;
         double rotationDurationScale2 = this.rotationDurationScale;
         double heightOffset2 = this.heightOffset;
         double lookAheadSpeedScale2 = this.lookAheadSpeedScale;
         double maxLookAhead2 = this.maxLookAhead;
         double minLookAhead2 = this.minLookAhead;
         return "PathRotationSettings(minLookAhead="
            + minLookAhead2
            + ", maxLookAhead="
            + maxLookAhead2
            + ", lookAheadSpeedScale="
            + lookAheadSpeedScale2
            + ", heightOffset="
            + heightOffset2
            + ", rotationDurationScale="
            + rotationDurationScale2
            + ", distanceToLooking="
            + distanceToLooking2
            + ", requireVisibleLookingAt="
            + requireVisibleLookingAt2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.minLookAhead);
         idx = idx * 31 + Double.hashCode(this.maxLookAhead);
         idx = idx * 31 + Double.hashCode(this.lookAheadSpeedScale);
         idx = idx * 31 + Double.hashCode(this.heightOffset);
         idx = idx * 31 + Double.hashCode(this.rotationDurationScale);
         idx = idx * 31 + Double.hashCode(this.distanceToLooking);
         return idx * 31 + Boolean.hashCode(this.requireVisibleLookingAt);
      }

      public final double getRotationDurationScale() {
         return this.rotationDurationScale;
      }

      public final double getMinLookAhead() {
         return this.minLookAhead;
      }

      public final double getHeightOffset() {
         return this.heightOffset;
      }

      public final double getDistanceToLooking() {
         return this.distanceToLooking;
      }

      public final PathRotationSettings resolveRotationSettings(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, double doubleVal6, boolean flag) {
         return new PathRotationSettings(doubleVal, doubleVal2, doubleVal3, doubleVal4, doubleVal5, doubleVal6, flag);
      }
   
      public PathRotationSettings(double doubleVal) {
         this(0.0, 0.0, 0.0, 0.0, 0.0, doubleVal, false, 95, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public PathRotationSettings(double doubleVal, double doubleVal2, boolean flag) {
         this(0.0, 0.0, 0.0, 0.0, doubleVal, doubleVal2, flag, 15, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public PathRotationSettings(double doubleVal, double doubleVal2) {
         this(0.0, 0.0, 0.0, 0.0, doubleVal, doubleVal2, false, 79, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
