package zip.nebula.client.feature.visuals.hud;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;

public final class ChatUsageHintState {
   public final List items;
   public final int count;
   public final int countPrimary;

   public ChatUsageHintState(List items2, int count2, int countPrimary2) {
      this.items = items2;
      this.count = count2;
      this.countPrimary = countPrimary2;
   }

   public final List getItems() {
      return this.items;
   }

   public final int getCount() {
      return this.count;
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }
}
