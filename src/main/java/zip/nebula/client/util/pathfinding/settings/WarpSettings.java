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

public final class WarpSettings {
      public final zip.nebula.client.util.rotation.core.RotationSettings rotationSettings;
      public final boolean active;
      public final boolean currentActive;
      public final Runnable callback;
      public final Function1 handlerCallback;
      public final Function1 activeHandlerCallback;
      public final boolean primaryActive;
      public final long lastTimestamp;
      public final boolean predict;
      public final Function1 onFallback;

      public final Function1 getHandlerCallback() {
         return this.handlerCallback;
      }

      public static WarpSettings copyWithDefaults(
         WarpSettings warpSettings2,
         zip.nebula.client.util.rotation.core.RotationSettings rotationSettings2,
         boolean flag,
         boolean flag2,
         Runnable task,
         Function1 callback2,
         Function1 callback3,
         boolean flag3,
         long longVal,
         boolean flag4,
         Function1 callback4,
         int idx,
         Object obj
      ) {
         if ((idx & 1) != 0) {
            rotationSettings2 = warpSettings2.rotationSettings;
         }

         if ((idx & 2) != 0) {
            flag = warpSettings2.active;
         }

         if ((idx & 4) != 0) {
            flag2 = warpSettings2.currentActive;
         }

         if ((idx & 8) != 0) {
            task = warpSettings2.callback;
         }

         if ((idx & 16) != 0) {
            callback2 = warpSettings2.handlerCallback;
         }

         if ((idx & 32) != 0) {
            callback3 = warpSettings2.activeHandlerCallback;
         }

         if ((idx & 64) != 0) {
            flag3 = warpSettings2.primaryActive;
         }

         if ((idx & 128) != 0) {
            longVal = warpSettings2.lastTimestamp;
         }

         if ((idx & 256) != 0) {
            flag4 = warpSettings2.predict;
         }

         if ((idx & 512) != 0) {
            callback4 = warpSettings2.onFallback;
         }

         return warpSettings2.resolveWarpSettings(rotationSettings2, flag, flag2, task, callback2, callback3, flag3, longVal, flag4, callback4);
      }

      public final Runnable getCallback() {
         return this.callback;
      }

      public final WarpSettings resolveWarpSettings(
         zip.nebula.client.util.rotation.core.RotationSettings rotationSettings2,
         boolean flag,
         boolean flag2,
         Runnable task,
         Function1 callback2,
         Function1 callback3,
         boolean flag3,
         long longVal,
         boolean flag4,
         Function1 callback4
      ) {
         return new WarpSettings(rotationSettings2, flag, flag2, task, callback2, callback3, flag3, longVal, flag4, callback4, null);
      }

      public final boolean isActive() {
         return this.active;
      }

      public final Function1 getOnFallback() {
         return this.onFallback;
      }

      public final zip.nebula.client.util.rotation.core.RotationSettings getRotationSettings() {
         return this.rotationSettings;
      }

      public final boolean isPrimaryActive() {
         return this.primaryActive;
      }

      public WarpSettings(
         zip.nebula.client.util.rotation.core.RotationSettings rotationSettings2,
         boolean active2,
         boolean currentActive2,
         Runnable callback2,
         Function1 handlerCallback2,
         Function1 activeHandlerCallback2,
         boolean primaryActive2,
         long lastTimestamp2,
         boolean predict2,
         Function1 onFallback2
      ) {
         this.rotationSettings = rotationSettings2;
         this.active = active2;
         this.currentActive = currentActive2;
         this.callback = callback2;
         this.handlerCallback = handlerCallback2;
         this.activeHandlerCallback = activeHandlerCallback2;
         this.primaryActive = primaryActive2;
         this.lastTimestamp = lastTimestamp2;
         this.predict = predict2;
         this.onFallback = onFallback2;
      }

      public WarpSettings() {
         this(null, false, false, null, null, null, false, 0L, false, null, 1023, null);
      }

      public WarpSettings(
         zip.nebula.client.util.rotation.core.RotationSettings rotationSettings2,
         boolean flag,
         boolean flag2,
         Runnable task,
         Function1 callback2,
         Function1 callback3,
         boolean flag3,
         long longVal,
         boolean flag4,
         Function1 callback4,
         DefaultConstructorMarker defaultMarker
      ) {
         this(rotationSettings2, flag, flag2, task, callback2, callback3, flag3, longVal, flag4, callback4);
      }

      public WarpSettings(
         zip.nebula.client.util.rotation.core.RotationSettings rotationSettings2,
         boolean flag,
         boolean flag2,
         Runnable task,
         Function1 callback2,
         Function1 callback3,
         boolean flag3,
         long longVal,
         boolean flag4,
         Function1 callback4,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 1) != 0) {
            rotationSettings2 = new zip.nebula.client.util.rotation.core.RotationSettings(0.0, false, false, null, null, null, null, 127, null);
         }

         if ((idx & 2) != 0) {
            flag = true;
         }

         if ((idx & 4) != 0) {
            flag2 = false;
         }

         if ((idx & 8) != 0) {
            task = null;
         }

         if ((idx & 16) != 0) {
            callback2 = null;
         }

         if ((idx & 32) != 0) {
            callback3 = null;
         }

         if ((idx & 64) != 0) {
            flag3 = false;
         }

         if ((idx & 128) != 0) {
            longVal = DurationKt.toDuration(1, DurationUnit.SECONDS);
         }

         if ((idx & 256) != 0) {
            flag4 = false;
         }

         if ((idx & 512) != 0) {
            callback4 = null;
         }

         this(rotationSettings2, flag, flag2, task, callback2, callback3, flag3, longVal, flag4, callback4, null);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WarpSettings)) {
            return false;
         } else {
            WarpSettings warpSettings2 = (WarpSettings)other;
            if (!Objects.equals(this.rotationSettings, warpSettings2.rotationSettings)) {
               return false;
            } else if (this.active != warpSettings2.active) {
               return false;
            } else if (this.currentActive != warpSettings2.currentActive) {
               return false;
            } else if (!Objects.equals(this.callback, warpSettings2.callback)) {
               return false;
            } else if (!Objects.equals(this.handlerCallback, warpSettings2.handlerCallback)) {
               return false;
            } else if (!Objects.equals(this.activeHandlerCallback, warpSettings2.activeHandlerCallback)) {
               return false;
            } else if (this.primaryActive != warpSettings2.primaryActive) {
               return false;
            } else if (!KotlinStdlib.durationEquals(this.lastTimestamp, warpSettings2.lastTimestamp)) {
               return false;
            } else {
               return !(this.predict != warpSettings2.predict) && (Objects.equals(this.onFallback, warpSettings2.onFallback));
            }
         }
      }

      @Override
      public String toString() {
         zip.nebula.client.util.rotation.core.RotationSettings rotationSettings2 = this.rotationSettings;
         boolean active2 = this.active;
         boolean currentActive2 = this.currentActive;
         Runnable callback2 = this.callback;
         Function1 handlerCallback2 = this.handlerCallback;
         Function1 activeHandlerCallback2 = this.activeHandlerCallback;
         boolean primaryActive2 = this.primaryActive;
         String str = KotlinStdlib.durationToString(this.lastTimestamp);
         Function1 onFallback2 = this.onFallback;
         boolean predict2 = this.predict;
         String text = str;
         boolean flag = primaryActive2;
         Function1 callback3 = activeHandlerCallback2;
         Function1 callback4 = handlerCallback2;
         Runnable task = callback2;
         boolean matched = currentActive2;
         boolean matched2 = active2;
         zip.nebula.client.util.rotation.core.RotationSettings rotationSettings3 = rotationSettings2;
         return "WarpSettings(rotationSettings="
            + rotationSettings3
            + ", swapBack="
            + matched2
            + ", alwaysHoldSneak="
            + matched
            + ", onComplete="
            + task
            + ", onFail="
            + callback4
            + ", onPathFound="
            + callback3
            + ", zpew="
            + flag
            + ", zpewTimeout="
            + text
            + ", predict="
            + predict2
            + ", onFallback="
            + onFallback2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.rotationSettings.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.active);
         idx = idx * 31 + Boolean.hashCode(this.currentActive);
         idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
         idx = idx * 31 + (this.handlerCallback == null ? 0 : this.handlerCallback.hashCode());
         idx = idx * 31 + (this.activeHandlerCallback == null ? 0 : this.activeHandlerCallback.hashCode());
         idx = idx * 31 + Boolean.hashCode(this.primaryActive);
         idx = idx * 31 + KotlinReflectBridge.Duration_hashCode_impl(this.lastTimestamp);
         idx = idx * 31 + Boolean.hashCode(this.predict);
         return idx * 31 + (this.onFallback == null ? 0 : this.onFallback.hashCode());
      }

      public final boolean isCurrentActive() {
         return this.currentActive;
      }

      public final Function1 getActiveHandlerCallback() {
         return this.activeHandlerCallback;
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public final boolean isPredict() {
         return this.predict;
      }
   
      public WarpSettings(zip.nebula.client.util.rotation.core.RotationSettings rotationSettings2, Runnable task, kotlin.jvm.functions.Function1 callback2, kotlin.jvm.functions.Function1 callback3, boolean flag, kotlin.jvm.functions.Function1 callback4) {
         this(rotationSettings2, false, false, task, callback2, callback3, flag, 0L, false, callback4, 390, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WarpSettings(boolean flag, Runnable task, kotlin.jvm.functions.Function1 callback2) {
         this((zip.nebula.client.util.rotation.core.RotationSettings) null, flag, false, task, callback2, (kotlin.jvm.functions.Function1) null, false, 0L, false, (kotlin.jvm.functions.Function1) null, 997, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
