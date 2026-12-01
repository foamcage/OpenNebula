package zip.nebula.client.ui.render.canvas;

import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PathEffect;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;

public abstract sealed class NebulaPathEffect
   implements PathEffect
   permits NebulaPathEffect.ChainedPathEffect,
   NebulaPathEffect.CornerPathEffect,
   NebulaPathEffect.DashPathEffect,
   NebulaPathEffect.StampedPathEffect {

   public NebulaPathEffect() {
   }

   public NebulaPathEffect(DefaultConstructorMarker defaultMarker) {
      this();
   }

   public static final class DashPathEffect extends NebulaPathEffect {
      public final float[] scaleArray;
      public final float threshold;

      public DashPathEffect(float[] scaleArray2, float threshold2) {
         super(null);
         this.scaleArray = scaleArray2;
         this.threshold = threshold2;
      }

      public final float[] getScaleArray() {
         return this.scaleArray;
      }

      public final float getThreshold() {
         return this.threshold;
      }
   }

   public static final class StampedPathEffect extends NebulaPathEffect {
      public final Path path;
      public final float threshold;
      public final float activeThreshold;
      public final int counter;

      public StampedPathEffect(Path path2, float threshold2, float activeThreshold2, int counter2) {
         super(null);
         this.path = path2;
         this.threshold = threshold2;
         this.activeThreshold = activeThreshold2;
         this.counter = counter2;
      }

      public final Path getPath() {
         return this.path;
      }

      public final float getThreshold() {
         return this.threshold;
      }

      public final float getActiveThreshold() {
         return this.activeThreshold;
      }

      public final int getCounter() {
         return this.counter;
      }

      public StampedPathEffect(Path path2, float floatVal, float floatVal2, int idx, DefaultConstructorMarker defaultMarker) {
         this(path2, floatVal, floatVal2, idx);
      }
   }

   public static final class CornerPathEffect extends NebulaPathEffect {
      public final float threshold;

      public CornerPathEffect(float threshold2) {
         super(null);
         this.threshold = threshold2;
      }

      public final float getThreshold() {
         return this.threshold;
      }
   }

   public static final class ChainedPathEffect extends NebulaPathEffect {
      public final PathEffect pathEffect;
      public final PathEffect activePathEffect;

      public ChainedPathEffect(PathEffect pathEffect2, PathEffect activePathEffect2) {
         super(null);
         this.pathEffect = pathEffect2;
         this.activePathEffect = activePathEffect2;
      }

      public final PathEffect getPathEffect() {
         return this.pathEffect;
      }

      public final PathEffect getActivePathEffect() {
         return this.activePathEffect;
      }
   }
}
