package zip.nebula.client.feature.slayer.core;

import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class MaddoxSettings {
   public final Runnable callback;
   public final Function1 failCallback;
   public final boolean forceManual;

   public final boolean isForceManual() {
      return this.forceManual;
   }

   public final Function1 getFailCallback() {
      return this.failCallback;
   }

   public final Runnable getCallback() {
      return this.callback;
   }

   public MaddoxSettings() {
      this(null, null, false, 7, null);
   }

   public MaddoxSettings(Runnable callback2, Function1 failCallback2, boolean forceManual2) {
      this.callback = callback2;
      this.failCallback = failCallback2;
      this.forceManual = forceManual2;
   }

   public MaddoxSettings(Runnable task, Function1 callback2, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         task = null;
      }

      if ((idx & 2) != 0) {
         callback2 = null;
      }

      if ((idx & 4) != 0) {
         flag = false;
      }

      this(task, callback2, flag);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MaddoxSettings)) {
         return false;
      } else {
         MaddoxSettings maddoxSettings = (MaddoxSettings)other;
         if (!Objects.equals(this.callback, maddoxSettings.callback)) {
            return false;
         } else {
            return (Objects.equals(this.failCallback, maddoxSettings.failCallback)) && (this.forceManual == maddoxSettings.forceManual);
         }
      }
   }

   @Override
   public String toString() {
      boolean forceManual2 = this.forceManual;
      Function1 failCallback2 = this.failCallback;
      Runnable callback2 = this.callback;
      return "MaddoxSettings(callback=" + callback2 + ", failCallback=" + failCallback2 + ", forceManual=" + forceManual2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.callback == null ? 0 : this.callback.hashCode();
      idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
      return idx * 31 + Boolean.hashCode(this.forceManual);
   }

   public MaddoxSettings(Runnable task, kotlin.jvm.functions.Function1 callback2) {
      this(task, callback2, false, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
