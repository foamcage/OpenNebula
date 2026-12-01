package zip.nebula.client.feature.inventoryqol.custom;

import java.util.Objects;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.ClosedRange;
import kotlin.ranges.RangesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AutoCrafterSettings {
   public final int amount;
   public final Function0 callback;
   public final Function1 failCallback;
   public final ClosedRange clickDelay;

   public final int getAmount() {
      return this.amount;
   }

   public final Function0 getCallback() {
      return this.callback;
   }

   public final ClosedRange getClickDelay() {
      return this.clickDelay;
   }

   public AutoCrafterSettings(int idx, Function0 action, Function1 callback2, ClosedRange closedRange, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 2) != 0) {
         action = null;
      }

      if ((index & 4) != 0) {
         callback2 = null;
      }

      if ((index & 8) != 0) {
         closedRange = RangesKt.rangeTo(
            KotlinStdlib.durationBox(DurationKt.toDuration(200, DurationUnit.MILLISECONDS)),
            KotlinStdlib.durationBox(DurationKt.toDuration(200, DurationUnit.MILLISECONDS))
         );
      }

      this(idx, action, callback2, closedRange);
   }

   public AutoCrafterSettings(int amount2, Function0 callback2, Function1 failCallback2, ClosedRange clickDelay2) {
      super();
      this.amount = amount2;
      this.callback = callback2;
      this.failCallback = failCallback2;
      this.clickDelay = clickDelay2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AutoCrafterSettings)) {
         return false;
      } else {
         AutoCrafterSettings autoCrafterSettings = (AutoCrafterSettings)other;
         if (this.amount != autoCrafterSettings.amount) {
            return false;
         } else if (!Objects.equals(this.callback, autoCrafterSettings.callback)) {
            return false;
         } else {
            return (Objects.equals(this.failCallback, autoCrafterSettings.failCallback)) && (Objects.equals(this.clickDelay, autoCrafterSettings.clickDelay));
         }
      }
   }

   @Override
   public String toString() {
      ClosedRange clickDelay2 = this.clickDelay;
      Function1 failCallback2 = this.failCallback;
      Function0 callback2 = this.callback;
      int amount2 = this.amount;
      return "AutoCrafterSettings(amount=" + amount2 + ", callback=" + callback2 + ", failCallback=" + failCallback2 + ", clickDelay=" + clickDelay2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.amount);
      idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
      idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
      return idx * 31 + this.clickDelay.hashCode();
   }

   public final Function1 getFailCallback() {
      return this.failCallback;
   }

   public AutoCrafterSettings(int idx, kotlin.jvm.functions.Function0 action, kotlin.jvm.functions.Function1 callback2) {
      this(idx, action, callback2, (kotlin.ranges.ClosedRange) null, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AutoCrafterSettings(int idx) {
      this(idx, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function1) null, (kotlin.ranges.ClosedRange) null, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
