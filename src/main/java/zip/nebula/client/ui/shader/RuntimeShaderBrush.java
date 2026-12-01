package zip.nebula.client.ui.shader;

import androidx.compose.ui.graphics.Shader;
import androidx.compose.ui.graphics.ShaderBrush;
import java.util.Arrays;
import kotlin.collections.ArraysKt;
import zip.nebula.client.ui.compose.adapter.ShaderBrushAdapter;

public final class RuntimeShaderBrush extends ShaderBrushAdapter {
   public final ShaderProgramRegistry shaderProgramRegistry;
   public final float[] scaleArray;

   public Shader createShader_uvyYCjk(long longVal) {
      return new Shader(new NebulaPlatformShader.RuntimeProgramShader(this.shaderProgramRegistry, longVal, this.scaleArray, null));
   }

   public RuntimeShaderBrush(ShaderProgramRegistry shaderProgramRegistry2, float[] floatVals) {
      this.shaderProgramRegistry = shaderProgramRegistry2;
      float[] floatVals2 = new float[16];
      ArraysKt.copyInto(floatVals, floatVals2, 0, 0, Math.min(floatVals.length, 16));
      this.scaleArray = floatVals2;
   }

   @Override
   public boolean equals(Object other) {
      return other instanceof RuntimeShaderBrush
         && ((RuntimeShaderBrush)other).shaderProgramRegistry == this.shaderProgramRegistry
         && Arrays.equals(((RuntimeShaderBrush)other).scaleArray, this.scaleArray);
   }

   @Override
   public int hashCode() {
      return 31 * this.shaderProgramRegistry.hashCode() + Arrays.hashCode(this.scaleArray);
   }
}
