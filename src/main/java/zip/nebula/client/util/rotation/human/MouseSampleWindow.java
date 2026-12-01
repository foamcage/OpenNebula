package zip.nebula.client.util.rotation.human;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;

import zip.nebula.client.util.rotation.core.Movement;
import zip.nebula.client.util.rotation.core.RotationMetricsFormatter;
public final class MouseSampleWindow {
   public final ArrayDeque queue = new ArrayDeque();
   public final ArrayDeque activeQueue = new ArrayDeque();
   public double threshold;
   public final ArrayList entries = new ArrayList();
   public int selectedIndex = -1;
   public double activeThreshold;

   public final double getActiveThreshold() {
      return this.activeThreshold;
   }

   public final void resetSampleWindow() {
      this.queue.clear();
      this.activeQueue.clear();
      this.threshold = 0.0;
      this.entries.clear();
      this.activeThreshold = 0.0;
   }

   public final Movement resolveMouseSample(RotationSample rotationSample) {
      RotationSample rotationSample2 = (RotationSample)this.queue.lastOrNull();
      this.queue.addLast(rotationSample);
      if (rotationSample2 == null) {
         return null;
      } else {
         double value = rotationSample.getTimestamp() - rotationSample2.getTimestamp();
         if (value <= 0.0) {
            return null;
         } else {
            RotationMetricsFormatter.StateData stateData = new RotationMetricsFormatter.StateData(
               rotationSample.getTimestamp(), Math.hypot(rotationSample.getYaw() - rotationSample2.getYaw(), rotationSample.getPitch() - rotationSample2.getPitch()) / value
            );
            this.activeQueue.addLast(stateData);
            this.threshold = this.threshold + stateData.getPrimaryDistance();

            while (rotationSample.getTimestamp() - ((RotationMetricsFormatter.StateData)this.activeQueue.first()).getDistance() > 0.03) {
               this.threshold = this.threshold - ((RotationMetricsFormatter.StateData)this.activeQueue.removeFirst()).getPrimaryDistance();
            }

            RotationMetricsFormatter.StateData stateData2 = new RotationMetricsFormatter.StateData(rotationSample.getTimestamp(), this.threshold / (double)this.activeQueue.size());
            this.activeThreshold = stateData2.getPrimaryDistance();
            if (!this.entries.isEmpty()) {
               this.entries.add(stateData2);
               if (stateData2.getPrimaryDistance() > 4.0) {
                  this.selectedIndex = CollectionsKt.getLastIndex(this.entries);
               }

               if (stateData2.getDistance() - ((RotationMetricsFormatter.StateData)this.entries.get(this.selectedIndex)).getDistance() <= 0.12) {
                  return null;
               } else {
                  Movement movement = RotationMetricsFormatter.INSTANCE.resolveCollection(this.queue, this.entries.subList(0, this.selectedIndex + 1));
                  this.entries.clear();
                  return movement;
               }
            } else {
               if (stateData2.getPrimaryDistance() > 10.0) {
                  this.entries.add(stateData2);
                  this.selectedIndex = 0;
               } else {
                  while (this.queue.size() > 2 && rotationSample.getTimestamp() - ((RotationSample)this.queue.first()).getTimestamp() > 0.04) {
                     this.queue.removeFirst();
                  }
               }

               return null;
            }
         }
      }
   }
}
