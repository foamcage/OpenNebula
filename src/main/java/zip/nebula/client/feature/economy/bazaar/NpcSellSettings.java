package zip.nebula.client.feature.economy.bazaar;

import java.util.Objects;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import zip.nebula.client.skyblock.item.ItemRarity;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NpcSellSettings {
   public final ItemRarity maxRarity;
   public final Function0 clickDelay;
   public final Runnable callback;
   public final Function1 failCallback;

   public final Function0 getClickDelay() {
      return this.clickDelay;
   }

   public NpcSellSettings(ItemRarity itemRarity, Function0 action, Runnable task, Function1 callback2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         action = ((kotlin.jvm.functions.Function0) NpcSellSettings::defaultClickDelay);
      }

      if ((idx & 4) != 0) {
         task = null;
      }

      if ((idx & 8) != 0) {
         callback2 = null;
      }

      this(itemRarity, action, task, callback2);
   }

   public NpcSellSettings(ItemRarity maxRarity2, Function0 clickDelay2, Runnable callback2, Function1 failCallback2) {
      super();
      this.maxRarity = maxRarity2;
      this.clickDelay = clickDelay2;
      this.callback = callback2;
      this.failCallback = failCallback2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof NpcSellSettings)) {
         return false;
      } else {
         NpcSellSettings npcSellSettings = (NpcSellSettings)other;
         if (this.maxRarity != npcSellSettings.maxRarity) {
            return false;
         } else if (!Objects.equals(this.clickDelay, npcSellSettings.clickDelay)) {
            return false;
         } else {
            return (Objects.equals(this.callback, npcSellSettings.callback)) && (Objects.equals(this.failCallback, npcSellSettings.failCallback));
         }
      }
   }

   @Override
   public String toString() {
      Function1 failCallback2 = this.failCallback;
      Runnable callback2 = this.callback;
      Function0 clickDelay2 = this.clickDelay;
      ItemRarity maxRarity2 = this.maxRarity;
      return "NPCSellSettings(maxRarity=" + maxRarity2 + ", clickDelay=" + clickDelay2 + ", callback=" + callback2 + ", failCallback=" + failCallback2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.maxRarity.hashCode();
      idx = idx * 31 + this.clickDelay.hashCode();
      idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
      return idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
   }

   public final Runnable getCallback() {
      return this.callback;
   }

   public final Function1 getFailCallback() {
      return this.failCallback;
   }

   public static final Duration defaultClickDelay() {
      return KotlinStdlib.durationBox(DurationKt.toDuration(300, DurationUnit.MILLISECONDS));
   }

   public final ItemRarity getMaxRarity() {
      return this.maxRarity;
   }

   public NpcSellSettings(ItemRarity itemRarity) {
      this(itemRarity, (kotlin.jvm.functions.Function0) null, (Runnable) null, (kotlin.jvm.functions.Function1) null, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public NpcSellSettings(ItemRarity itemRarity, Runnable task, kotlin.jvm.functions.Function1 callback2) {
      this(itemRarity, (kotlin.jvm.functions.Function0) null, task, callback2, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
