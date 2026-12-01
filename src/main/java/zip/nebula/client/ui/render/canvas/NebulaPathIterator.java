package zip.nebula.client.ui.render.canvas;

import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PathIterator;
import androidx.compose.ui.graphics.PathIterator.ConicEvaluation;
import androidx.compose.ui.graphics.PathSegment;
import java.util.Arrays;

public final class NebulaPathIterator implements PathIterator {
   public final Path path;
   public final ConicEvaluation conicEvaluation;
   public final float threshold;
   public final NebulaPath nebulaPath;
   public int counter;
   public int activeCounter;
   public float activeThreshold;
   public float currentThreshold;

   @Override
   public float getTolerance() {
      return this.threshold;
   }

   @Override
   public ConicEvaluation getConicEvaluation() {
      return this.conicEvaluation;
   }

   public NebulaPathIterator(Path path2, ConicEvaluation conicEvaluation2, float threshold2) {
      this.path = path2;
      this.conicEvaluation = conicEvaluation2;
      this.threshold = threshold2;
      this.nebulaPath = (NebulaPath)this.getPath();
   }

   @Override
   public void remove() {
      throw new UnsupportedOperationException("Operation is not supported for read-only collection");
   }

   @Override
   public boolean hasNext() {
      return this.counter < this.nebulaPath.getCounter();
   }

   @Override
   public androidx.compose.ui.graphics.PathSegment.Type next(float[] floatVals, int idx) {
      if (floatVals.length - idx < 8) {
         String str = "The points array must contain at least 8 floats";
         throw new IllegalStateException(str.toString());
      } else if (!this.hasNext()) {
         return androidx.compose.ui.graphics.PathSegment.Type.Done;
      } else {
         float[] scaleArray = this.nebulaPath.getScaleArray();
         byte[] rect = this.nebulaPath.getRect();
         int index = this.counter++;
         byte sizeDp = rect[index];
         androidx.compose.ui.graphics.PathSegment.Type type;
         if (sizeDp == 0) {
            this.activeThreshold = scaleArray[this.activeCounter * 2];
            this.currentThreshold = scaleArray[this.activeCounter * 2 + 1];
            index = this.activeCounter++;
            floatVals[idx] = this.activeThreshold;
            floatVals[idx + 1] = this.currentThreshold;
            type = androidx.compose.ui.graphics.PathSegment.Type.Move;
         } else if (sizeDp == 1) {
            this.handleScaleArray(floatVals, idx, 1);
            type = androidx.compose.ui.graphics.PathSegment.Type.Line;
         } else if (sizeDp == 2) {
            this.handleScaleArray(floatVals, idx, 2);
            type = androidx.compose.ui.graphics.PathSegment.Type.Quadratic;
         } else if (sizeDp == 3) {
            this.handleScaleArray(floatVals, idx, 3);
            type = androidx.compose.ui.graphics.PathSegment.Type.Cubic;
         } else {
            type = androidx.compose.ui.graphics.PathSegment.Type.Close;
         }

         return type;
      }
   }

   @Override
   public PathSegment next() {
      float[] floatVals = new float[8];
      androidx.compose.ui.graphics.PathSegment.Type type = this.next(floatVals, 0);

      byte sizeDp = switch (type) {
         case Move -> 1;
         case Line -> 2;
         case Quadratic -> 3;
         case Cubic -> 4;
         default -> 0;
      };
      return new PathSegment(type, Arrays.copyOf(floatVals, sizeDp * 2), 0.0F);
   }

   @Override
   public Path getPath() {
      return this.path;
   }

   private void handleScaleArray(float[] floatVals, int idx, int index) {
      float[] scaleArray = this.nebulaPath.getScaleArray();
      floatVals[idx] = this.activeThreshold;
      floatVals[idx + 1] = this.currentThreshold;

      for (int i = 0; i < index; i++) {
         floatVals[idx + 2 + i * 2] = scaleArray[(this.activeCounter + i) * 2];
         floatVals[idx + 3 + i * 2] = scaleArray[(this.activeCounter + i) * 2 + 1];
      }

      this.activeCounter += index;
      this.activeThreshold = scaleArray[(this.activeCounter - 1) * 2];
      this.currentThreshold = scaleArray[(this.activeCounter - 1) * 2 + 1];
   }

   @Override
   public int calculateSize(boolean flag) {
      return this.nebulaPath.getCounter();
   }

   
}
