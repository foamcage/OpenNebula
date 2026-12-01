package zip.nebula.client.util.text;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.text.DynamicTextEffect;
public final class TextRun {
   public final String text;
   public final Integer color;
   public final boolean bold;
   public final boolean italic;
   public final boolean underlined;
   public final boolean strikethrough;
   public final DynamicTextEffect effect;

   public final Integer getColor() {
      return this.color;
   }

   public final boolean isItalic() {
      return this.italic;
   }

   public static TextRun copyWithDefaults(
      TextRun textRun,
      String str,
      Integer intVal,
      boolean flag,
      boolean flag2,
      boolean flag3,
      boolean flag4,
      DynamicTextEffect dynamicTextEffect,
      int idx,
      Object obj
   ) {
      if ((idx & 1) != 0) {
         str = textRun.text;
      }

      if ((idx & 2) != 0) {
         intVal = textRun.color;
      }

      if ((idx & 4) != 0) {
         flag = textRun.bold;
      }

      if ((idx & 8) != 0) {
         flag2 = textRun.italic;
      }

      if ((idx & 16) != 0) {
         flag3 = textRun.underlined;
      }

      if ((idx & 32) != 0) {
         flag4 = textRun.strikethrough;
      }

      if ((idx & 64) != 0) {
         dynamicTextEffect = textRun.effect;
      }

      return textRun.copy(str, intVal, flag, flag2, flag3, flag4, dynamicTextEffect);
   }

   public final String getText() {
      return this.text;
   }

   public final boolean isUnderlined() {
      return this.underlined;
   }

   public final DynamicTextEffect getEffect() {
      return this.effect;
   }

   public final boolean isStrikethrough() {
      return this.strikethrough;
   }

   public final TextRun copy(String str, Integer intVal, boolean flag, boolean flag2, boolean flag3, boolean flag4, DynamicTextEffect dynamicTextEffect) {
      return new TextRun(str, intVal, flag, flag2, flag3, flag4, dynamicTextEffect);
   }

   public TextRun(String text2, Integer color2, boolean bold2, boolean italic2, boolean underlined2, boolean strikethrough2, DynamicTextEffect effect2) {
      this.text = text2;
      this.color = color2;
      this.bold = bold2;
      this.italic = italic2;
      this.underlined = underlined2;
      this.strikethrough = strikethrough2;
      this.effect = effect2;
   }

   public TextRun(
      String str, Integer intVal, boolean flag, boolean flag2, boolean flag3, boolean flag4, DynamicTextEffect dynamicTextEffect, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 2) != 0) {
         intVal = null;
      }

      if ((idx & 4) != 0) {
         flag = false;
      }

      if ((idx & 8) != 0) {
         flag2 = false;
      }

      if ((idx & 16) != 0) {
         flag3 = false;
      }

      if ((idx & 32) != 0) {
         flag4 = false;
      }

      if ((idx & 64) != 0) {
         dynamicTextEffect = null;
      }

      this(str, intVal, flag, flag2, flag3, flag4, dynamicTextEffect);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TextRun)) {
         return false;
      } else {
         TextRun textRun = (TextRun)other;
         if (!Objects.equals(this.text, textRun.text)) {
            return false;
         } else if (!Objects.equals(this.color, textRun.color)) {
            return false;
         } else if (this.bold != textRun.bold) {
            return false;
         } else if (this.italic != textRun.italic) {
            return false;
         } else if (this.underlined != textRun.underlined) {
            return false;
         } else {
            return !(this.strikethrough != textRun.strikethrough) && (Objects.equals(this.effect, textRun.effect));
         }
      }
   }

   @Override
   public String toString() {
      DynamicTextEffect effect2 = this.effect;
      boolean strikethrough2 = this.strikethrough;
      boolean underlined2 = this.underlined;
      boolean italic2 = this.italic;
      boolean bold2 = this.bold;
      Integer color2 = this.color;
      String text2 = this.text;
      return "TextRun(text="
         + text2
         + ", color="
         + color2
         + ", bold="
         + bold2
         + ", italic="
         + italic2
         + ", underlined="
         + underlined2
         + ", strikethrough="
         + strikethrough2
         + ", effect="
         + effect2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.text.hashCode();
      idx = idx * 31 + (this.color == null ? 0 : this.color.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.bold);
      idx = idx * 31 + Boolean.hashCode(this.italic);
      idx = idx * 31 + Boolean.hashCode(this.underlined);
      idx = idx * 31 + Boolean.hashCode(this.strikethrough);
      return idx * 31 + (this.effect == null ? 0 : this.effect.hashCode());
   }

   public final boolean isBold() {
      return this.bold;
   }

   public TextRun(String str, Integer intVal) {
      this(str, intVal, false, false, false, false, (DynamicTextEffect) null, 124, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public TextRun(String str, Integer intVal, boolean flag) {
      this(str, intVal, flag, false, false, false, (DynamicTextEffect) null, 120, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
