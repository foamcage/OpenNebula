package zip.nebula.client.feature.farming.macro;

import java.util.Objects;
import kotlin.collections.ArrayDeque;
import kotlin.math.MathKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.WorldEvents.BlockBreakEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
public final class BlocksPerSecondTracker {
   public static final BlocksPerSecondTracker INSTANCE = new BlocksPerSecondTracker();
   public static final long TIMESTAMP = DurationKt.toDuration(10, DurationUnit.SECONDS);
   public static long timestamp = KotlinStdlib.durationZero();
   public static Instant startedAt;
   public static final ArrayDeque queue = new ArrayDeque();

   public final boolean isReady() {
      return KotlinStdlib.durationCompare(timestamp, TIMESTAMP) >= 0;
   }

   public final void updateState() {
      FarmingMacroFeature.INSTANCE.getBPS().applyDistancePrimary(0.0);
      timestamp = KotlinStdlib.durationZero();
      startedAt = null;
      queue.clear();
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FarmingMacroFeature.INSTANCE)) {
         this.updateState();
      } else {
         Instant instant = System.INSTANCE.now();
         Instant instant2 = startedAt;
         startedAt = instant;
         if (instant2 != null && FarmingMacroFeature.INSTANCE.isReadyPending()) {
            timestamp = KotlinStdlib.durationPlus(timestamp, KotlinStdlib.instantMinus(instant, instant2));

            while (
               !queue.isEmpty()
                  && KotlinStdlib.durationCompare(KotlinStdlib.durationMinus(timestamp, KotlinStdlib.durationUnbox((Duration)queue.first())), TIMESTAMP)
                     >= 0
            ) {
               queue.removeFirst();
            }

            if (queue.size() > 2) {
               double value = (double)KotlinStdlib.durationInWholeMillis(KotlinStdlib.durationMinus(timestamp, KotlinStdlib.durationUnbox((Duration)queue.first())))
                  / 1000.0;
               if (!(value <= 0.0)) {
                  FarmingMacroFeature.INSTANCE
                     .getBPS()
                     .applyDistancePrimary((double)MathKt.roundToInt((double)(queue.size() - 1) / value * 100.0) / 100.0);
               }
            }
         }
      }
   }

   @Subscribe
   public final void onResumed(MacroLifecycleEvent.Resumed resumed) {
      if (Objects.equals(resumed.getMacro(), FarmingMacroFeature.INSTANCE)) {
         this.updateState();
      }
   }

   @Subscribe
   public final void onBlockBreakEvent(BlockBreakEvent blockBreakEvent) {
      if (FarmingMacroFeature.INSTANCE.isReadyPending()) {
         queue.addLast(KotlinStdlib.durationBox(timestamp));
      }
   }
}
