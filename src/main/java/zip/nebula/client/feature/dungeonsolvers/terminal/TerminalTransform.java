package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;

public final class TerminalTransform {
   public final float x;
   public final float y;
   public final float scale;

   public TerminalTransform(float x2, float y2, float scale2) {
      this.x = x2;
      this.y = y2;
      this.scale = scale2;
   }

   public final float getX() {
      return this.x;
   }

   public final float getY() {
      return this.y;
   }

   public final float getScale() {
      return this.scale;
   }

   public final double toLocalX(double doubleVal) {
      return (doubleVal - (double)this.x) / (double)this.scale;
   }

   public final double toLocalY(double doubleVal) {
      return (doubleVal - (double)this.y) / (double)this.scale;
   }

   @Override
   public String toString() {
      float scale2 = this.scale;
      float y2 = this.y;
      float x2 = this.x;
      return "TerminalTransform(x=" + x2 + ", y=" + y2 + ", scale=" + scale2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.x);
      idx = idx * 31 + Float.hashCode(this.y);
      return idx * 31 + Float.hashCode(this.scale);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TerminalTransform)) {
         return false;
      } else {
         TerminalTransform terminalTransform = (TerminalTransform)other;
         if (Float.compare(this.x, terminalTransform.x) != 0) {
            return false;
         } else {
            return !(Float.compare(this.y, terminalTransform.y) != 0) && (Float.compare(this.scale, terminalTransform.scale) == 0);
         }
      }
   }
}
