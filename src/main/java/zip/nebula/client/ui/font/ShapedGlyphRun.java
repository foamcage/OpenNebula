package zip.nebula.client.ui.font;

public final class ShapedGlyphRun {
   public final StyledTextRun styleSpan;
   public final int[] glyphCodes;
   public final int[] charIndices;
   public final float[] xOffsets;
   public final float[] yOffsets;

   public final int[] getCharIndices() {
      return this.charIndices;
   }

   public final StyledTextRun getStyleSpan() {
      return this.styleSpan;
   }

   public final float[] getXOffsets() {
      return this.xOffsets;
   }

   public final int[] getGlyphCodes() {
      return this.glyphCodes;
   }

   public ShapedGlyphRun(StyledTextRun styleSpan2, int[] glyphCodes2, int[] charIndices2, float[] xOffsets2, float[] yOffsets2) {
      this.styleSpan = styleSpan2;
      this.glyphCodes = glyphCodes2;
      this.charIndices = charIndices2;
      this.xOffsets = xOffsets2;
      this.yOffsets = yOffsets2;
   }

   public final float[] getYOffsets() {
      return this.yOffsets;
   }
}
