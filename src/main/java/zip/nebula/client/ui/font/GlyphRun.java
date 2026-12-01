package zip.nebula.client.ui.font;

public final class GlyphRun {
   public final FontFace font;
   public final float fontSize;
   public final int[] glyphIds;
   public final float[] xPositions;
   public final float[] yPositions;
   public final int glyphCount;
   public final float emboldenStrength;
   public final float skewX;
   public static final int STABLE_MASK = 8;

   public final int getGlyphCount() {
      return this.glyphCount;
   }

   public final float[] getXPositions() {
      return this.xPositions;
   }

   public final float getSkewX() {
      return this.skewX;
   }

   public final float[] getYPositions() {
      return this.yPositions;
   }

   public final float getEmboldenStrength() {
      return this.emboldenStrength;
   }

   public final FontFace getFont() {
      return this.font;
   }

   public GlyphRun(FontFace font2, float fontSize2, int[] glyphIds2, float[] xPositions2, float[] yPositions2, int glyphCount2, float emboldenStrength2, float skewX2) {
      this.font = font2;
      this.fontSize = fontSize2;
      this.glyphIds = glyphIds2;
      this.xPositions = xPositions2;
      this.yPositions = yPositions2;
      this.glyphCount = glyphCount2;
      this.emboldenStrength = emboldenStrength2;
      this.skewX = skewX2;
   }

   public final float getFontSize() {
      return this.fontSize;
   }

   public final int[] getGlyphIds() {
      return this.glyphIds;
   }
}
