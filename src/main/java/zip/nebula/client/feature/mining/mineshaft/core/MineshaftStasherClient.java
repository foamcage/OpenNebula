package zip.nebula.client.feature.mining.mineshaft.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;

public final class MineshaftStasherClient {
   public final List items;
   public final List secondaryItems;
   public boolean enabled;
   public String text;
   public int count;

   public MineshaftStasherClient(List items2, List secondaryItems2) {
      this.items = items2;
      this.secondaryItems = secondaryItems2;
   }

   public MineshaftStasherClient(List list, List list2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         list2 = CollectionsKt.emptyList();
      }

      this(list, list2);
   }

   public final boolean isEnabled() {
      return this.enabled && this.text == null;
   }

   public final String getTook() {
      if (this.text == null) {
         this.count++;
         if (this.count > 200) {
            this.setText("it took over 10 s");
         }
      }

      if (this.text != null) {
         return this.text;
      } else {
         if (!this.enabled) {
            this.enabled = true;
            BackpackStorageTask.INSTANCE
               .processItems(
                  this.secondaryItems, this.items, new BackpackStorageTask.PrimaryActionEntry(((kotlin.jvm.functions.Function0) () -> MineshaftStasherClient.resolveText(this)), ((kotlin.jvm.functions.Function1) str -> MineshaftStasherClient.resolveText(this, (java.lang.String) str)))
               );
         } else if (!BackpackStorageTask.INSTANCE.isRunning()) {
            this.text = "the stasher stopped without an answer";
         }

         return this.text;
      }
   }

   public final void setText(String str) {
      if (this.isEnabled()) {
         BackpackStorageTask.INSTANCE.stopIfRunning();
      }

      if (this.text == null) {
         this.text = str;
      }
   }

   public static final Unit resolveText(MineshaftStasherClient mineshaftStasherClient) {
      mineshaftStasherClient.text = "";
      return Unit.INSTANCE;
   }

   public static final Unit resolveText(MineshaftStasherClient mineshaftStasherClient, String str) {
      mineshaftStasherClient.text = str;
      return Unit.INSTANCE;
   }


   public MineshaftStasherClient(java.util.List list) {
      this(list, (java.util.List) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
