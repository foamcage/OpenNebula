package zip.nebula.client.ui.hud.layout;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.geometry.Offset;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class SnapResult {
   public static final SnapResult.Companion COMPANION = new SnapResult.Companion(null);
   public final long timestamp;
   public final List guidesX;
   public final List guidesY;
   public static final SnapResult INSTANCE = new SnapResult(
      ComposeUnits.offsetZero(), CollectionsKt.emptyList(), CollectionsKt.emptyList(), null
   );

   public SnapResult(long timestamp2, List guidesX2, List guidesY2) {
      this.timestamp = timestamp2;
      this.guidesX = guidesX2;
      this.guidesY = guidesY2;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final List getGuidesX() {
      return this.guidesX;
   }

   public final List getGuidesY() {
      return this.guidesY;
   }

   @Override
   public String toString() {
      String str = ComposeTextUnitReflectBridge.Offset_toString_impl(this.timestamp);
      List guidesY2 = this.guidesY;
      List guidesX2 = this.guidesX;
      String text = str;
      return "SnapResult(delta=" + text + ", guidesX=" + guidesX2 + ", guidesY=" + guidesY2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = ComposeTextUnitReflectBridge.Offset_hashCode_impl(this.timestamp);
      idx = idx * 31 + this.guidesX.hashCode();
      return idx * 31 + this.guidesY.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SnapResult)) {
         return false;
      } else {
         SnapResult snapResult = (SnapResult)other;
         if (!ComposeUnits.offsetEquals(this.timestamp, snapResult.timestamp)) {
            return false;
         } else {
            return (Objects.equals(this.guidesX, snapResult.guidesX)) && (Objects.equals(this.guidesY, snapResult.guidesY));
         }
      }
   }

   public SnapResult(long longVal, List list, List list2, DefaultConstructorMarker defaultMarker) {
      this(longVal, list, list2);
   }

   public static final SnapResult getINSTANCE() {
      return INSTANCE;
   }

   public static final class Companion {
      public Companion() {
      }

      public final SnapResult getState() {
         return SnapResult.getINSTANCE();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
