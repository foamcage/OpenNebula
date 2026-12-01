package zip.nebula.client.feature.rift.navigation;

import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class RiftReturnSettings {
   public final Function1 callback;
   public final Function1 failCallback;
   public final boolean returnToLivingCave;

   public final Function1 getCallback() {
      return this.callback;
   }

   public RiftReturnSettings() {
      this(null, null, false, 7, null);
   }

   public RiftReturnSettings(Function1 callback2, Function1 failCallback2, boolean returnToLivingCave2) {
      this.callback = callback2;
      this.failCallback = failCallback2;
      this.returnToLivingCave = returnToLivingCave2;
   }

   public RiftReturnSettings(Function1 callback2, Function1 callback3, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         callback2 = null;
      }

      if ((idx & 2) != 0) {
         callback3 = null;
      }

      if ((idx & 4) != 0) {
         flag = false;
      }

      this(callback2, callback3, flag);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RiftReturnSettings)) {
         return false;
      } else {
         RiftReturnSettings riftReturnSettings = (RiftReturnSettings)other;
         if (!Objects.equals(this.callback, riftReturnSettings.callback)) {
            return false;
         } else {
            return (Objects.equals(this.failCallback, riftReturnSettings.failCallback)) && (this.returnToLivingCave == riftReturnSettings.returnToLivingCave);
         }
      }
   }

   @Override
   public String toString() {
      boolean returnToLivingCave2 = this.returnToLivingCave;
      Function1 failCallback2 = this.failCallback;
      Function1 callback2 = this.callback;
      return "RiftReturnSettings(callback=" + callback2 + ", failCallback=" + failCallback2 + ", returnToLivingCave=" + returnToLivingCave2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.callback == null ? 0 : this.callback.hashCode();
      idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
      return idx * 31 + Boolean.hashCode(this.returnToLivingCave);
   }

   public final Function1 getFailCallback() {
      return this.failCallback;
   }

   public final boolean isReturnToLivingCave() {
      return this.returnToLivingCave;
   }
}
