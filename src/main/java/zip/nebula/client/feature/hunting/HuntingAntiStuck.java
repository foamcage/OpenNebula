package zip.nebula.client.feature.hunting;

import java.util.Objects;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.player.LocalPlayer;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class HuntingAntiStuck {
   public static final HuntingAntiStuck INSTANCE;
   public static final ArrayDeque queue;
   public static final CooldownTimer context;


   public static final boolean matchesStartedAt(Instant instant, Instant instant2) {
      return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant, instant2), DurationKt.toDuration(1, DurationUnit.SECONDS))
         > 0;
   }

   public final boolean isReady() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         if (CollectionsKt.none(player2.level().getBlockCollisions(player2, player2.getBoundingBox().deflate(1.0E-7)))) {
            return false;
         } else {
            this.applyLabel("stuck in a block at " + player2.position() + ", pose " + player2.getPose());
            return true;
         }
      }
   }


   public final void applyLabel(String str) {
      String text;
      label58: {
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         NamedSettingOption namedSettingOption = activeMacro != null ? activeMacro.getTargetLocation() : null;
         WarpRoute warpRoute = namedSettingOption instanceof WarpRoute ? (WarpRoute)namedSettingOption : null;
         if (warpRoute != null) {
            WarpRoute warpRoute2 = warpRoute.getIsland() == SkyBlockProfileTracker.INSTANCE.getEntry() ? warpRoute : null;
            if (warpRoute2 != null) {
               text = warpRoute2.getWarpCommand();
               if (text != null) {
                  break label58;
               }
            }
         }

         text = SkyBlockProfileTracker.INSTANCE.getEntry().getAltText();
      }

      String text2 = text;
      if (text2.length() != 0 && context.hasElapsed(true)) {
         NebulaChatLogger.logText("HuntingAntiStuck", "Warping: " + str);
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         PathfindingEngine.INSTANCE.updatePathfindingEngineSafe();
         NebulaChatLogger.valueWithDefaults(
            KotlinReflectBridge.StringsKt_startsWith$default_2(text2, '/', false, 2, null) ? text2 : "/warp " + text2, false, 2, null
         );
      }
   }

   public final PathfindingEngine.FallbackAction resolveContextForEnabled(boolean flag) {
      return flag ? PathfindingEngine.FallbackAction.FAIL : PathfindingEngine.FallbackAction.WALK;
   }

   static {

      INSTANCE = new HuntingAntiStuck();
      queue = new ArrayDeque();
      CooldownTimer cooldownTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
      cooldownTimer.rewindByDuration(DurationKt.toDuration(0, DurationUnit.SECONDS));
      context = cooldownTimer;
   }

   public final boolean canHandleLabel(String str, SkyblockMacroBase skyblockMacroBase) {
      if (str.startsWith("You haven't unlocked this fast travel destination!")) {
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(skyblockMacroBase, MacroLifecycleManager.Mode.ERROR);
         return true;
      } else if (!str.startsWith("The water prevents you from teleporting!")) {
         return false;
      } else {
         this.applyLabel("the water prevented a teleport");
         return true;
      }
   }

   public final boolean isNotEnough(String str, SkyblockMacroBase skyblockMacroBase) {
      if (!Objects.equals(str, "Not enough mana")) {
         return false;
      } else {
         if (skyblockMacroBase.getPauseReason() != MacroInterruptType.LOBBY_SWAP) {
            SkyblockMacroBase.swapLobbyWithDefaults(skyblockMacroBase, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
         }

         return true;
      }
   }

   public final void updateState() {
      Instant instant2 = System.INSTANCE.now();
      CollectionsKt.removeAll(queue, ((kotlin.jvm.functions.Function1) instant -> HuntingAntiStuck.matchesStartedAt(instant2, (kotlin.time.Instant) instant)));
      queue.addLast(instant2);
      if (queue.size() >= 10) {
         queue.clear();
         this.applyLabel("10 failed paths in a second");
      }
   }

   public final void resetState() {
      queue.clear();
      context.rewindByDuration(DurationKt.toDuration(0, DurationUnit.SECONDS));
   }
}
