package zip.nebula.client.feature.dungeonutils.m7;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class M7HudLine {
   public final String text;
   public final int color;

   public final String getText() {
      return this.text;
   }

   public final int getColor() {
      return this.color;
   }

   public M7HudLine(String text2, int color2) {
      this.text = text2;
      this.color = color2;
   }

   public M7HudLine(String str, int idx, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 2) != 0) {
         idx = 16777215;
      }

      this(str, idx);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof M7HudLine)) {
         return false;
      } else {
         M7HudLine m7HudLine = (M7HudLine)other;
         return (Objects.equals(this.text, m7HudLine.text)) && (this.color == m7HudLine.color);
      }
   }

   @Override
   public String toString() {
      return "M7HudLine(text=" + this.text + ", color=" + this.color + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.text.hashCode();
      return idx * 31 + Integer.hashCode(this.color);
   }

   public M7HudLine(String str) {
      this(str, 0, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
