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

public final class EtherwarpSettings {
      public final boolean active;
      public final double threshold;
      public final long lastTimestamp;
      public final boolean predict;
      public final boolean swapBack;
      public final boolean holdSneak;
      public static int counter;

      public final EtherwarpSettings resolveEtherwarpSettings(boolean flag, double doubleVal, long longVal, boolean flag2, boolean flag3, boolean flag4) {
         return new EtherwarpSettings(flag, doubleVal, longVal, flag2, flag3, flag4, null);
      }

      public static EtherwarpSettings copyWithDefaults(
         EtherwarpSettings etherwarpSettings, boolean flag, double doubleVal, long longVal, boolean flag2, boolean flag3, boolean flag4, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            flag = etherwarpSettings.active;
         }

         if ((idx & 2) != 0) {
            doubleVal = etherwarpSettings.threshold;
         }

         if ((idx & 4) != 0) {
            longVal = etherwarpSettings.lastTimestamp;
         }

         if ((idx & 8) != 0) {
            flag2 = etherwarpSettings.predict;
         }

         if ((idx & 16) != 0) {
            flag3 = etherwarpSettings.swapBack;
         }

         if ((idx & 32) != 0) {
            flag4 = etherwarpSettings.holdSneak;
         }

         return etherwarpSettings.resolveEtherwarpSettings(flag, doubleVal, longVal, flag2, flag3, flag4);
      }

      public final boolean isPredict() {
         return this.predict;
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public final double getThreshold() {
         return this.threshold;
      }

      public final boolean isSwapBack() {
         return this.swapBack;
      }

      public static int resolveEtherwarpSettings() {
         return 63;
      }

      public static int getCounter() {
         return counter;
      }

      public EtherwarpSettings(boolean flag, double doubleVal, long longVal, boolean flag2, boolean flag3, boolean flag4, DefaultConstructorMarker defaultMarker) {
         this(flag, doubleVal, longVal, flag2, flag3, flag4);
      }

      public EtherwarpSettings() {
         this(false, 0.0, 0L, false, false, false, 63, null);
      }

      public EtherwarpSettings(boolean active2, double threshold2, long lastTimestamp2, boolean predict2, boolean swapBack2, boolean holdSneak2) {
         this.active = active2;
         this.threshold = threshold2;
         this.lastTimestamp = lastTimestamp2;
         this.predict = predict2;
         this.swapBack = swapBack2;
         this.holdSneak = holdSneak2;
      }

      public EtherwarpSettings(boolean flag, double doubleVal, long longVal, boolean flag2, boolean flag3, boolean flag4, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            flag = false;
         }

         if ((idx & 2) != 0) {
            doubleVal = 0.5;
         }

         if ((idx & 4) != 0) {
            longVal = DurationKt.toDuration(1, DurationUnit.SECONDS);
         }

         if ((idx & 8) != 0) {
            flag2 = false;
         }

         if ((idx & 16) != 0) {
            flag3 = true;
         }

         if ((idx & 32) != 0) {
            flag4 = false;
         }

         this(flag, doubleVal, longVal, flag2, flag3, flag4, null);
      }

      static {
         setCounter(0);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EtherwarpSettings)) {
            return false;
         } else {
            EtherwarpSettings etherwarpSettings = (EtherwarpSettings)other;
            if (this.active != etherwarpSettings.active) {
               return false;
            } else if (Double.compare(this.threshold, etherwarpSettings.threshold) != 0) {
               return false;
            } else if (!KotlinStdlib.durationEquals(this.lastTimestamp, etherwarpSettings.lastTimestamp)) {
               return false;
            } else if (this.predict != etherwarpSettings.predict) {
               return false;
            } else {
               return !(this.swapBack != etherwarpSettings.swapBack) && (this.holdSneak == etherwarpSettings.holdSneak);
            }
         }
      }

      @Override
      public String toString() {
         boolean active2 = this.active;
         double threshold2 = this.threshold;
         String str = KotlinStdlib.durationToString(this.lastTimestamp);
         boolean holdSneak2 = this.holdSneak;
         boolean swapBack2 = this.swapBack;
         boolean predict2 = this.predict;
         String text = str;
         double value = threshold2;
         boolean flag = active2;
         return "EtherwarpSettings(zpew="
            + flag
            + ", rotationDurationModifier="
            + value
            + ", zpewTimeout="
            + text
            + ", predict="
            + predict2
            + ", swapBack="
            + swapBack2
            + ", holdSneak="
            + holdSneak2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.active);
         idx = idx * 31 + Double.hashCode(this.threshold);
         idx = idx * 31 + KotlinReflectBridge.Duration_hashCode_impl(this.lastTimestamp);
         idx = idx * 31 + Boolean.hashCode(this.predict);
         idx = idx * 31 + Boolean.hashCode(this.swapBack);
         return idx * 31 + Boolean.hashCode(this.holdSneak);
      }

      public static void setCounter(int idx) {
         counter = idx;
      }

      public final boolean isHoldSneak() {
         return this.holdSneak;
      }

      public final boolean isActive() {
         return this.active;
      }
   
      public EtherwarpSettings(boolean flag) {
         this(flag, 0.0, 0L, false, false, false, 62, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public EtherwarpSettings(double doubleVal) {
         this(false, doubleVal, 0L, false, false, false, 61, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
