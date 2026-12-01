package zip.nebula.client.ui.font;

import com.ibm.icu.text.Bidi;
import java.util.List;
import kotlin.ranges.RangesKt;

public final class ShapedTextLayout {
   public final String text;
   public final List styleRuns;
   public final List shapedRuns;
   public final float[] charAdvances;
   public final int[] charRunIndices;
   public final List placeholderRuns;
   public final int[] clusterStarts;
   public final Bidi bidi;
   public final boolean defaultRtl;
   public static final int STABLE_MASK = 8;

   public final boolean isParagraphRtl(int idx) {
      if (this.bidi == null) {
         return this.defaultRtl;
      } else {
         Bidi bidi2 = this.bidi;
         return this.text.length() == 0
            ? (bidi2.getParaLevel() & 1) == 1
            : (bidi2.getParagraph(RangesKt.coerceIn(idx, 0, this.text.length() - 1)).getEmbeddingLevel() & 1) == 1;
      }
   }

   public final boolean isCharRtl(int idx) {
      return this.bidi != null && idx < this.text.length() && (this.bidi.getLevelAt(idx) & 1) == 1;
   }

   public final List getStyleRuns() {
      return this.styleRuns;
   }

   public final List getPlaceholderRuns() {
      return this.placeholderRuns;
   }

   public final Bidi getBidi() {
      return this.bidi;
   }

   public final int[] getCharRunIndices() {
      return this.charRunIndices;
   }

   public ShapedTextLayout(String text2, List styleRuns2, List shapedRuns2, float[] charAdvances2, int[] charRunIndices2, List placeholderRuns2, int[] clusterStarts2, Bidi bidi2, boolean defaultRtl2) {
      this.text = text2;
      this.styleRuns = styleRuns2;
      this.shapedRuns = shapedRuns2;
      this.charAdvances = charAdvances2;
      this.charRunIndices = charRunIndices2;
      this.placeholderRuns = placeholderRuns2;
      this.clusterStarts = clusterStarts2;
      this.bidi = bidi2;
      this.defaultRtl = defaultRtl2;
   }

   public final int[] getClusterStarts() {
      return this.clusterStarts;
   }

   public final List getShapedRuns() {
      return this.shapedRuns;
   }

   public final float[] getCharAdvances() {
      return this.charAdvances;
   }
}
