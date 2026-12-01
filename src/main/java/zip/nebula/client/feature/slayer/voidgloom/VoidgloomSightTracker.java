package zip.nebula.client.feature.slayer.voidgloom;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import kotlin.Unit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.monster.EnderMan;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.util.pathfinding.search.EntityFollowGoal;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.util.world.WorldUtils;

import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.feature.slayer.VoidgloomSummonController;
public final class VoidgloomSightTracker {
   public static final VoidgloomSightTracker INSTANCE = new VoidgloomSightTracker();
   public static boolean active;
   public static int count;
   public static Long timestamp;
   public static WalkPathExecutor.Controls entry;
   public static long TIMESTAMP = -1L;
   public static boolean secondaryActive;
   public static boolean altActive;

   public final void updateActive() {
      if (active) {
         this.updateVoidgloomSightSecondary();
      } else {
         WalkPathExecutor.Controls controls = SlayerVoidgloomLaserTracker.INSTANCE.isActive() ? SlayerVoidgloomLaserTracker.INSTANCE.getEntry() : VoidgloomEscapePlanner.INSTANCE.computeEntry();
         entry = VoidgloomSummonController.INSTANCE.isSlayerVoidgloom() ? WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, false, false, false, false, 55, null) : controls;
         TIMESTAMP = ServerTickClock.INSTANCE.getTimestampAlt();
      }
   }

   public final void updateVoidgloomSight() {
      boolean isLasers = VoidgloomSoulcryPlanner.INSTANCE.isLasers();
      if (isLasers && !SlayerVoidgloomLaserTracker.INSTANCE.isActive()) {
         VoidgloomEscapePlanner.INSTANCE.clearState();
      }

      SlayerVoidgloomLaserTracker.INSTANCE.setActive(isLasers);
      EnderMan enderMan = VoidgloomBossTracker.INSTANCE.getEnderMan();
      count = VoidgloomLandingPlanner.INSTANCE.canHandlePosition(MinecraftAccessor.getPlayer().getEyePosition(), enderMan.position()) ? 0 : count + 1;
      double horizDist = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), enderMan.position());
      double value = MinecraftAccessor.getPlayer().getY() - enderMan.getY();
      boolean flag = VoidgloomSoulcryPlanner.INSTANCE.getSwitchMappingsAlt().isSecondaryEnabled() && value > 3.05;
      boolean matched = horizDist > (active ? VoidgloomSoulcryPlanner.INSTANCE.getSwitchMappingsAlt().getSecondaryAmount() : 16.0);
      boolean matched2 = VoidgloomSoulcryPlanner.INSTANCE.isReadyPrimary() && horizDist > 1.5 && count >= (active ? 1 : 20);
      Long val = timestamp;
      boolean matched3 = val == null || ServerTickClock.INSTANCE.getTimestampAlt() >= val;
      boolean matched4 = !isLasers && matched3 && VoidgloomSoulcryPlanner.INSTANCE.getVec() == null && (flag || matched || matched2);
      if (matched4 != active) {
         if (active) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         }

         active = matched4;
         double value2 = NebulaRuntime.computeDistance(horizDist, 1);
         double value3 = NebulaRuntime.computeDistance(value, 1);
         String str = matched2 ? ", out of sight for " + count + "t" : "";
         double value4 = value3;
         double value5 = value2;
         String text = "d=" + value5 + ", " + value4 + " below" + str;
         NebulaChatLogger.logText(
            VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(),
            matched4 ? "Footwork trip toward the boss (" + text + ")" : "Footwork trip ended (" + text + ")"
         );
      }
   }

   private void updateVoidgloomSightSecondary() {
      SpatialTarget entityFollowGoal = new EntityFollowGoal(VoidgloomBossTracker.INSTANCE.getEnderMan());
      WalkSettings walkSettings = new WalkSettings(null, false, null, false, true, false, null, null, false, 0.0, null, 2031, null);
      PathfindingEngine.handlePathfindingEngineAlt(
         PathfindingEngine.INSTANCE,
         entityFollowGoal,
         null,
         new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> VoidgloomSightTracker.resolveTimestamp((java.lang.String) str)), 1.5, walkSettings),
         null,
         10,
         null
      );
   }

   @Subscribe(
      priority = -40
   )
   public final void onPost(HandleKeybindsEvent.Post post) {
      if (secondaryActive) {
         if (entry != null) {
            entry.processTarget();
         }
      }
   }

   @Subscribe(
      priority = 4096
   )
   public final void onStart(ClientTickEvent.Start start) {
      altActive = secondaryActive;
      if (secondaryActive) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         secondaryActive = false;
      }
   }

   public final void updateActiveSecondary() {
      if (active) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      if (secondaryActive) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Footwork released the movement keys (reset)");
      }

      secondaryActive = false;
      entry = null;
      TIMESTAMP = -1L;
      active = false;
      count = 0;
      timestamp = null;
      VoidgloomEscapePlanner.INSTANCE.clearState();
      SlayerVoidgloomLaserTracker.INSTANCE.setActive(false);
   }

   public final boolean isEntry() {
      WalkPathExecutor.Controls controls = entry;
      return controls != null && (controls.getForward() != 0 || controls.getStrafe() != 0);
   }

   public static final Unit resolveTimestamp(String str) {
      timestamp = ServerTickClock.INSTANCE.getTimestampAlt() + 40L;
      NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Footwork trip failed: " + str);
      return Unit.INSTANCE;
   }

   @Subscribe(
      priority = -40
   )
   public final void onStartAlt(ClientTickEvent.Start start) {
      if (TIMESTAMP != ServerTickClock.INSTANCE.getTimestampAlt()) {
         if (altActive) {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Footwork released the movement keys, nothing planned");
         }
      } else {
         if (entry != null) {
            entry.processTarget();
         }

         secondaryActive = true;
         if (!altActive) {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Footwork took the movement keys");
         }
      }
   }

   public final boolean isActive() {
      return active;
   }
}
