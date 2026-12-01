package zip.nebula.client.feature.economy.bazaar;

import java.util.Objects;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.random.Random;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BazaarInstantSellSettings {
   public final Function0 clickDelay;
   public final Runnable callback;
   public final Function1 failCallback;

   public final Function1 getFailCallback() {
      return this.failCallback;
   }

   public final Function0 getClickDelay() {
      return this.clickDelay;
   }

   public BazaarInstantSellSettings() {
      this(null, null, null, 7, null);
   }

   public BazaarInstantSellSettings(Function0 action, Runnable task, Function1 callback2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         action = ((kotlin.jvm.functions.Function0) BazaarInstantSellSettings::defaultClickDelay);
      }

      if ((idx & 2) != 0) {
         task = null;
      }

      if ((idx & 4) != 0) {
         callback2 = null;
      }

      this(action, task, callback2);
   }

   public BazaarInstantSellSettings(Function0 clickDelay2, Runnable callback2, Function1 failCallback2) {
      super();
      this.clickDelay = clickDelay2;
      this.callback = callback2;
      this.failCallback = failCallback2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BazaarInstantSellSettings)) {
         return false;
      } else {
         BazaarInstantSellSettings bazaarInstantSellSettings = (BazaarInstantSellSettings)other;
         if (!Objects.equals(this.clickDelay, bazaarInstantSellSettings.clickDelay)) {
            return false;
         } else {
            return (Objects.equals(this.callback, bazaarInstantSellSettings.callback)) && (Objects.equals(this.failCallback, bazaarInstantSellSettings.failCallback));
         }
      }
   }

   @Override
   public String toString() {
      Function1 failCallback2 = this.failCallback;
      Runnable callback2 = this.callback;
      Function0 clickDelay2 = this.clickDelay;
      return "BazaarInstantSellSettings(clickDelay=" + clickDelay2 + ", callback=" + callback2 + ", failCallback=" + failCallback2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.clickDelay.hashCode();
      idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
      return idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
   }

   public final Runnable getCallback() {
      return this.callback;
   }

   public static final Duration defaultClickDelay() {
      return KotlinStdlib.durationBox(DurationKt.toDuration(Random.Default.nextLong(150L, 301L), DurationUnit.MILLISECONDS));
   }

   public BazaarInstantSellSettings(Runnable task, kotlin.jvm.functions.Function1 callback2) {
      this((kotlin.jvm.functions.Function0) null, task, callback2, 1, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
