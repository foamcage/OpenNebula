package zip.nebula.client.ui.shader;

import androidx.compose.ui.graphics.platform.PlatformShader;
import java.util.List;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.image.NebulaComposeImage;

public abstract class NebulaPlatformShader implements PlatformShader {

   public final ShaderProgramRegistry getShaderProgram() {
      return switch ((Object) (this)) {
         case zip.nebula.client.ui.shader.NebulaPlatformShader.RuntimeProgramShader _ -> ((NebulaPlatformShader.RuntimeProgramShader)this).getShaderProgramRegistry();
         case zip.nebula.client.ui.shader.NebulaPlatformShader.TransformedShader _ -> ((NebulaPlatformShader.TransformedShader)this).getNebulaPlatformShader().getShaderProgram();
         case null, default -> null;
      };
   }

   public NebulaPlatformShader(DefaultConstructorMarker defaultMarker) {
      this();
   }

   public NebulaPlatformShader() {
   }

   public static final class ImageBitmapShader extends NebulaPlatformShader {
      public final NebulaComposeImage nebulaComposeImage;
      public final int counter;
      public final int activeCounter;
      public static final int COUNTER = NebulaComposeImage.COMPOSE_STABILITY;

      public final int getCounter() {
         return this.counter;
      }

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public ImageBitmapShader(NebulaComposeImage nebulaComposeImage2, int idx, int index, DefaultConstructorMarker defaultMarker) {
         this(nebulaComposeImage2, idx, index);
      }

      public ImageBitmapShader(NebulaComposeImage nebulaComposeImage2, int counter2, int activeCounter2) {
         super(null);
         this.nebulaComposeImage = nebulaComposeImage2;
         this.counter = counter2;
         this.activeCounter = activeCounter2;
      }

      public final NebulaComposeImage getNebulaComposeImage() {
         return this.nebulaComposeImage;
      }
   }

   public static final class CompositeShader extends NebulaPlatformShader {
      public final NebulaPlatformShader nebulaPlatformShader;
      public final NebulaPlatformShader activeNebulaPlatformShader;
      public final int counter;

      public final NebulaPlatformShader getActiveNebulaPlatformShader() {
         return this.activeNebulaPlatformShader;
      }

      public CompositeShader(NebulaPlatformShader nebulaPlatformShader2, NebulaPlatformShader nebulaPlatformShader3, int idx, DefaultConstructorMarker defaultMarker) {
         this(nebulaPlatformShader2, nebulaPlatformShader3, idx);
      }

      public CompositeShader(NebulaPlatformShader nebulaPlatformShader2, NebulaPlatformShader activeNebulaPlatformShader2, int counter2) {
         super(null);
         this.nebulaPlatformShader = nebulaPlatformShader2;
         this.activeNebulaPlatformShader = activeNebulaPlatformShader2;
         this.counter = counter2;
      }
   }


   public static final class RuntimeProgramShader extends NebulaPlatformShader {
      public final ShaderProgramRegistry shaderProgramRegistry;
      public final long lastTimestamp;
      public final float[] scaleArray;

      public final ShaderProgramRegistry getShaderProgramRegistry() {
         return this.shaderProgramRegistry;
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public final float[] getScaleArray() {
         return this.scaleArray;
      }

      public RuntimeProgramShader(ShaderProgramRegistry shaderProgramRegistry2, long longVal, float[] floatVals, DefaultConstructorMarker defaultMarker) {
         this(shaderProgramRegistry2, longVal, floatVals);
      }

      public RuntimeProgramShader(ShaderProgramRegistry shaderProgramRegistry2, long lastTimestamp2, float[] scaleArray2) {
         super(null);
         this.shaderProgramRegistry = shaderProgramRegistry2;
         this.lastTimestamp = lastTimestamp2;
         this.scaleArray = scaleArray2;
      }
   }

   public static final class GradientShader extends NebulaPlatformShader {
      public final int counter;
      public final long lastTimestamp;
      public final long activeLastTimestamp;
      public final float threshold;
      public final List items;
      public final List activeItems;
      public final int activeCounter;

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public final int getCounter() {
         return this.counter;
      }

      public final float getThreshold() {
         return this.threshold;
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public final long getActiveLastTimestamp() {
         return this.activeLastTimestamp;
      }

      public GradientShader(int idx, long longVal, long longVal2, float floatVal, List list, List list2, int index, DefaultConstructorMarker defaultMarker) {
         this(idx, longVal, longVal2, floatVal, list, list2, index);
      }

      public GradientShader(int counter2, long lastTimestamp2, long activeLastTimestamp2, float threshold2, List items2, List activeItems2, int activeCounter2) {
         super(null);
         this.counter = counter2;
         this.lastTimestamp = lastTimestamp2;
         this.activeLastTimestamp = activeLastTimestamp2;
         this.threshold = threshold2;
         this.items = items2;
         this.activeItems = activeItems2;
         this.activeCounter = activeCounter2;
      }

      public final List getActiveItems() {
         return this.activeItems;
      }

      public final List getItems() {
         return this.items;
      }
   }

   public static final class TransformedShader extends NebulaPlatformShader {
      public final NebulaPlatformShader nebulaPlatformShader;
      public final float[] scaleArray;

      public final NebulaPlatformShader getNebulaPlatformShader() {
         return this.nebulaPlatformShader;
      }

      public TransformedShader(NebulaPlatformShader nebulaPlatformShader2, float[] scaleArray2) {
         super(null);
         this.nebulaPlatformShader = nebulaPlatformShader2;
         this.scaleArray = scaleArray2;
      }

      public TransformedShader(NebulaPlatformShader nebulaPlatformShader2, float[] floatVals, DefaultConstructorMarker defaultMarker) {
         this(nebulaPlatformShader2, floatVals);
      }

      public float[] getScaleArray() {
         return this.scaleArray;
      }
   }
}
