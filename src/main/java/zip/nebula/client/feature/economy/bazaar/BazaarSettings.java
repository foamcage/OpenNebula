package zip.nebula.client.feature.economy.bazaar;

import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
public final class BazaarSettings {
   public final Double pricePerItem;
   public final Runnable callback;
   public final Function1 failCallback;
   public final BazaarCompactorMode compactorMode;

   public final BazaarCompactorMode getCompactorMode() {
      return this.compactorMode;
   }

   public final Runnable getCallback() {
      return this.callback;
   }

   public final Function1 getFailCallback() {
      return this.failCallback;
   }

   public BazaarSettings() {
      this(null, null, null, null, 15, null);
   }

   public BazaarSettings(Double pricePerItem2, Runnable callback2, Function1 failCallback2, BazaarCompactorMode compactorMode2) {
      this.pricePerItem = pricePerItem2;
      this.callback = callback2;
      this.failCallback = failCallback2;
      this.compactorMode = compactorMode2;
   }

   public BazaarSettings(Double doubleVal, Runnable task, Function1 callback2, BazaarCompactorMode bazaarCompactorMode, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         doubleVal = null;
      }

      if ((idx & 2) != 0) {
         task = null;
      }

      if ((idx & 4) != 0) {
         callback2 = null;
      }

      if ((idx & 8) != 0) {
         bazaarCompactorMode = null;
      }

      this(doubleVal, task, callback2, bazaarCompactorMode);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BazaarSettings)) {
         return false;
      } else {
         BazaarSettings bazaarSettings = (BazaarSettings)other;
         if (!Intrinsics.areEqual(this.pricePerItem, bazaarSettings.pricePerItem)) {
            return false;
         } else if (!Objects.equals(this.callback, bazaarSettings.callback)) {
            return false;
         } else {
            return (Objects.equals(this.failCallback, bazaarSettings.failCallback)) && (Objects.equals(this.compactorMode, bazaarSettings.compactorMode));
         }
      }
   }

   @Override
   public String toString() {
      BazaarCompactorMode compactorMode2 = this.compactorMode;
      Function1 failCallback2 = this.failCallback;
      Runnable callback2 = this.callback;
      Double pricePerItem2 = this.pricePerItem;
      return "BazaarSettings(pricePerItem=" + pricePerItem2 + ", callback=" + callback2 + ", failCallback=" + failCallback2 + ", compactorMode=" + compactorMode2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.pricePerItem == null ? 0 : this.pricePerItem.hashCode();
      idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
      idx = idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
      return idx * 31 + (this.compactorMode == null ? 0 : this.compactorMode.hashCode());
   }

   public BazaarSettings(Runnable task, kotlin.jvm.functions.Function1 callback2) {
      this((Double) null, task, callback2, (BazaarCompactorMode) null, 9, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public BazaarSettings(kotlin.jvm.functions.Function1 callback2) {
      this((Double) null, (Runnable) null, callback2, (BazaarCompactorMode) null, 11, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public BazaarSettings(Double doubleVal, Runnable task, kotlin.jvm.functions.Function1 callback2) {
      this(doubleVal, task, callback2, (BazaarCompactorMode) null, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
