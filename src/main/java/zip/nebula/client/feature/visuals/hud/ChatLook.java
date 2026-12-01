package zip.nebula.client.feature.visuals.hud;

import zip.nebula.client.ui.font.FontRenderStyle;

public final class ChatLook {
   public final FontRenderStyle font;
   public final boolean blur;
   public final float background;
   public final float textOpacity;
   public final int lineHeight;
   public final int textTop;
   public final float scale;
   public static final int COUNT = 0;

   public final float getScale() {
      return this.scale;
   }

   public final boolean isBlur() {
      return this.blur;
   }

   public final int getTextTop() {
      return this.textTop;
   }

   public final float getTextOpacity() {
      return this.textOpacity;
   }

   public final int getLineHeight() {
      return this.lineHeight;
   }

   public final float getBackground() {
      return this.background;
   }

   public ChatLook(FontRenderStyle font2, boolean blur2, float background2, float textOpacity2, int lineHeight2, int textTop2, float scale2) {
      this.font = font2;
      this.blur = blur2;
      this.background = background2;
      this.textOpacity = textOpacity2;
      this.lineHeight = lineHeight2;
      this.textTop = textTop2;
      this.scale = scale2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ChatLook)) {
         return false;
      } else {
         ChatLook chatLook = (ChatLook)other;
         if (this.font != chatLook.font) {
            return false;
         } else if (this.blur != chatLook.blur) {
            return false;
         } else if (Float.compare(this.background, chatLook.background) != 0) {
            return false;
         } else if (Float.compare(this.textOpacity, chatLook.textOpacity) != 0) {
            return false;
         } else if (this.lineHeight != chatLook.lineHeight) {
            return false;
         } else {
            return !(this.textTop != chatLook.textTop) && (Float.compare(this.scale, chatLook.scale) == 0);
         }
      }
   }

   @Override
   public String toString() {
      float scale2 = this.scale;
      int textTop2 = this.textTop;
      int lineHeight2 = this.lineHeight;
      float textOpacity2 = this.textOpacity;
      float background2 = this.background;
      boolean blur2 = this.blur;
      FontRenderStyle font2 = this.font;
      return "ChatLook(font="
         + font2
         + ", blur="
         + blur2
         + ", background="
         + background2
         + ", textOpacity="
         + textOpacity2
         + ", lineHeight="
         + lineHeight2
         + ", textTop="
         + textTop2
         + ", scale="
         + scale2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.font.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.blur);
      idx = idx * 31 + Float.hashCode(this.background);
      idx = idx * 31 + Float.hashCode(this.textOpacity);
      idx = idx * 31 + Integer.hashCode(this.lineHeight);
      idx = idx * 31 + Integer.hashCode(this.textTop);
      return idx * 31 + Float.hashCode(this.scale);
   }

   public final FontRenderStyle getFont() {
      return this.font;
   }
}
