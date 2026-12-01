package zip.nebula.client.ui.render.canvas;

import java.util.Arrays;

public final class PathGeometryKey {
   public final byte[] verbs;
   public final float[] points;
   public final int cachedHash;
   public static final int STABLE_MASK = 8;

   public PathGeometryKey(byte[] verbs2, float[] points2) {
      this.verbs = verbs2;
      this.points = points2;
      this.cachedHash = 31 * Arrays.hashCode(this.verbs) + Arrays.hashCode(this.points);
   }

   @Override
   public boolean equals(Object other) {
      return other instanceof PathGeometryKey
         && ((PathGeometryKey)other).cachedHash == this.cachedHash
         && Arrays.equals(((PathGeometryKey)other).verbs, this.verbs)
         && Arrays.equals(((PathGeometryKey)other).points, this.points);
   }

   @Override
   public int hashCode() {
      return this.cachedHash;
   }
}
