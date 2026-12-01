package zip.nebula.client.ui.hud.core;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import kotlin.jvm.internal.DefaultConstructorMarker;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class TextInsets {
   public final float ratio;
   public final float ratioPrimary;

   public final float getRatio() {
      return this.ratio;
   }

   public TextInsets(float floatVal, float floatVal2, DefaultConstructorMarker defaultMarker) {
      this(floatVal, floatVal2);
   }

   public TextInsets(float ratio2, float ratioPrimary2) {
      this.ratio = ratio2;
      this.ratioPrimary = ratioPrimary2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TextInsets)) {
         return false;
      } else {
         TextInsets textInsets = (TextInsets)other;
         return (ComposeUnits.dpEquals(this.ratio, textInsets.ratio)) && (ComposeUnits.dpEquals(this.ratioPrimary, textInsets.ratioPrimary));
      }
   }

   @Override
   public String toString() {
      return "TextInsets(top=" + ComposeUnits.dpToString(this.ratio) + ", bottom=" + ComposeUnits.dpToString(this.ratioPrimary) + ")";
   }

   @Override
   public int hashCode() {
      int idx = ComposeTextUnitReflectBridge.Dp_hashCode_impl(this.ratio);
      return idx * 31 + ComposeTextUnitReflectBridge.Dp_hashCode_impl(this.ratioPrimary);
   }

   public final float getRatioPrimary() {
      return this.ratioPrimary;
   }
}
