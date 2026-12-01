package zip.nebula.client.ui.widget.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
public interface MarkdownBlock {
   public static final class Bullet implements MarkdownBlock {
      public final String text;
      public final int level;

      public Bullet(String text2, int level2) {
         this.text = text2;
         this.level = level2;
      }

      public final String getText() {
         return this.text;
      }

      public final int getLevel() {
         return this.level;
      }

      @Override
      public String toString() {
         return "Bullet(text=" + this.text + ", level=" + this.level + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.text.hashCode();
         return idx * 31 + Integer.hashCode(this.level);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MarkdownBlock.Bullet)) {
            return false;
         } else {
            MarkdownBlock.Bullet bullet = (MarkdownBlock.Bullet)other;
            return (Objects.equals(this.text, bullet.text)) && (this.level == bullet.level);
         }
      }
   }

   public static final class Heading implements MarkdownBlock {
      public final int level;
      public final String text;

      public Heading(int level2, String text2) {
         this.level = level2;
         this.text = text2;
      }

      public final int getLevel() {
         return this.level;
      }

      public final String getText() {
         return this.text;
      }

      @Override
      public String toString() {
         return "Heading(level=" + this.level + ", text=" + this.text + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.level);
         return idx * 31 + this.text.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MarkdownBlock.Heading)) {
            return false;
         } else {
            MarkdownBlock.Heading heading = (MarkdownBlock.Heading)other;
            return !(this.level != heading.level) && (Objects.equals(this.text, heading.text));
         }
      }
   }

   public static final class Code implements MarkdownBlock {
      public final String text;

      public Code(String text2) {
         this.text = text2;
      }

      public final String getText() {
         return this.text;
      }

      @Override
      public String toString() {
         return "Code(text=" + this.text + ")";
      }

      @Override
      public int hashCode() {
         return this.text.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MarkdownBlock.Code)) {
            return false;
         } else {
            MarkdownBlock.Code code = (MarkdownBlock.Code)other;
            return Objects.equals(this.text, code.text);
         }
      }
   }

   public static final class Space implements MarkdownBlock {
      public static final MarkdownBlock.Space INSTANCE = new MarkdownBlock.Space();

      @Override
      public String toString() {
         return "Space";
      }

      @Override
      public int hashCode() {
         return 1008522188;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MarkdownBlock.Space);
      }
   }

   public static final class Numbered implements MarkdownBlock {
      public final String number;
      public final String text;
      public final int level;

      public Numbered(String number2, String text2, int level2) {
         this.number = number2;
         this.text = text2;
         this.level = level2;
      }

      public final String getNumber() {
         return this.number;
      }

      public final String getText() {
         return this.text;
      }

      public final int getLevel() {
         return this.level;
      }

      @Override
      public String toString() {
         int level2 = this.level;
         String text2 = this.text;
         String number2 = this.number;
         return "Numbered(number=" + number2 + ", text=" + text2 + ", level=" + level2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.number.hashCode();
         idx = idx * 31 + this.text.hashCode();
         return idx * 31 + Integer.hashCode(this.level);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MarkdownBlock.Numbered)) {
            return false;
         } else {
            MarkdownBlock.Numbered numbered = (MarkdownBlock.Numbered)other;
            if (!Objects.equals(this.number, numbered.number)) {
               return false;
            } else {
               return (Objects.equals(this.text, numbered.text)) && (this.level == numbered.level);
            }
         }
      }
   }

   public static final class Quote implements MarkdownBlock {
      public final String text;

      public Quote(String text2) {
         this.text = text2;
      }

      public final String getText() {
         return this.text;
      }

      @Override
      public String toString() {
         return "Quote(text=" + this.text + ")";
      }

      @Override
      public int hashCode() {
         return this.text.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MarkdownBlock.Quote)) {
            return false;
         } else {
            MarkdownBlock.Quote quote = (MarkdownBlock.Quote)other;
            return Objects.equals(this.text, quote.text);
         }
      }
   }

   public static final class Rule implements MarkdownBlock {
      public static final MarkdownBlock.Rule INSTANCE = new MarkdownBlock.Rule();

      @Override
      public String toString() {
         return "Rule";
      }

      @Override
      public int hashCode() {
         return -1630059658;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MarkdownBlock.Rule);
      }
   }

   public static final class Paragraph implements MarkdownBlock {
      public final String text;

      public Paragraph(String text2) {
         this.text = text2;
      }

      public final String getText() {
         return this.text;
      }

      @Override
      public String toString() {
         return "Paragraph(text=" + this.text + ")";
      }

      @Override
      public int hashCode() {
         return this.text.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MarkdownBlock.Paragraph)) {
            return false;
         } else {
            MarkdownBlock.Paragraph paragraph = (MarkdownBlock.Paragraph)other;
            return Objects.equals(this.text, paragraph.text);
         }
      }
   }
}
