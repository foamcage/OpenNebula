package zip.nebula.client.ui.hud.layout;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import kotlin.jvm.internal.DefaultConstructorMarker;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class HudResizeState {
   public static final HudResizeState.Companion COMPANION = new HudResizeState.Companion(null);
   public final float extraWidth;
   public final float extraHeight;
   public static final HudResizeState INSTANCE;

   public final float getExtraHeight() {
      return this.extraHeight;
   }

   public static final HudResizeState getINSTANCE() {
      return INSTANCE;
   }

   public HudResizeState(float floatVal, float floatVal2, DefaultConstructorMarker defaultMarker) {
      this(floatVal, floatVal2);
   }

   public HudResizeState(float extraWidth2, float extraHeight2) {
      this.extraWidth = extraWidth2;
      this.extraHeight = extraHeight2;
   }

   static {
      byte byteVal = 0;
      float floatVal = ComposeUnits.dp((float)byteVal);
      byteVal = 0;
      INSTANCE = new HudResizeState(floatVal, ComposeUnits.dp((float)byteVal), null);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HudResizeState)) {
         return false;
      } else {
         HudResizeState hudResizeState = (HudResizeState)other;
         return (ComposeUnits.dpEquals(this.extraWidth, hudResizeState.extraWidth)) && (ComposeUnits.dpEquals(this.extraHeight, hudResizeState.extraHeight));
      }
   }

   @Override
   public String toString() {
      return "HudResizeState(extraWidth="
         + ComposeUnits.dpToString(this.extraWidth)
         + ", extraHeight="
         + ComposeUnits.dpToString(this.extraHeight)
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = ComposeTextUnitReflectBridge.Dp_hashCode_impl(this.extraWidth);
      return idx * 31 + ComposeTextUnitReflectBridge.Dp_hashCode_impl(this.extraHeight);
   }

   public final float getExtraWidth() {
      return this.extraWidth;
   }

   public static final class Companion {
      public final HudResizeState getDefault() {
         return HudResizeState.getINSTANCE();
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
