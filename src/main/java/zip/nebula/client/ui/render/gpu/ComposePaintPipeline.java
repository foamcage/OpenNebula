package zip.nebula.client.ui.render.gpu;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.graphics.BlendMode;
import androidx.compose.ui.graphics.ColorFilter;
import androidx.compose.ui.graphics.Shader;
import androidx.compose.ui.graphics.colorspace.ColorSpaces;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.runtime.ComposePrimitiveBuffer;
import zip.nebula.client.ui.shader.ComposeUiPipelines;
import zip.nebula.client.ui.shader.NebulaPlatformShader;
import zip.nebula.client.ui.shader.ShaderProgramRegistry;
import zip.nebula.client.ui.shader.ShaderUniformEncoder;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.render.canvas.CanvasTransformState;
import zip.nebula.client.ui.render.canvas.ComposeClipMask;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.ui.render.world.BatchRenderAccumulator;
import zip.nebula.client.ui.render.world.ComposeGraphicsConversions;
public final class ComposePaintPipeline {
   public final CanvasTransformState canvasState;
   public final ComposePaintPipeline.DrawCommand nestedState;
   public final ComposeGpuResources nebulaComposeEmptyMask;
   public final float[] factorArray;
   public final float[] primaryFactorArray;
   public final float[] secondaryFactorArray;
   public final float[] alternateFactorArray;

   public final boolean isComposePaint(NebulaPaint nebulaPaint) {
      ComposePaintPipeline.DrawCommand drawCommand;
      long val;
      RenderPipeline renderPipeline;
      label58: {
         drawCommand = this.nestedState;
         val = this.nebulaComposeEmptyMask.getPrimaryTimestamp();
         Shader shader = nebulaPaint.getShader();
         if (shader != null) {
            NebulaPlatformShader nebulaPlatformShader = ComposeGraphicsConversions.asNebulaShader(shader);
            if (nebulaPlatformShader != null) {
               ShaderProgramRegistry shaderProgram = nebulaPlatformShader.getShaderProgram();
               if (shaderProgram != null) {
                  renderPipeline = shaderProgram.resolveRenderPipelineForCount(nebulaPaint.getBlendMode_0nO6VwU());
                  if (renderPipeline != null) {
                     break label58;
                  }
               }
            }
         }

         renderPipeline = ComposeUiPipelines.INSTANCE.getRenderPipeline(nebulaPaint.getBlendMode_0nO6VwU());
      }

      drawCommand.setRenderPipeline(renderPipeline);
      drawCommand.setSecondaryCount(ComposeUiPipelines.INSTANCE.resolveCount(nebulaPaint.getBlendMode_0nO6VwU()));
      drawCommand.setTextureBinding(null);
      drawCommand.setCount(-1);
      Shader shader2 = nebulaPaint.getShader();
      if (shader2 != null) {
         float amount = nebulaPaint.getAlpha() * this.canvasState.getAlpha();
         drawCommand.setFactor(amount);
         drawCommand.setPrimaryFactor(amount);
         drawCommand.setSecondaryFactor(amount);
         drawCommand.setAlternateFactor(amount);
         ShaderUniformEncoder.EncodedShader encodedShader = ShaderUniformEncoder.INSTANCE.encodeShader(ComposeGraphicsConversions.asNebulaShader(shader2), this.nebulaComposeEmptyMask.getTexels(), val);
         drawCommand.setCount(encodedShader.getTexelOffset());
         drawCommand.setTextureBinding(encodedShader.getTextureBinding());
      } else {
         long color_0d7_KjU = nebulaPaint.getColor_0d7_KjU();
         long val2 = Objects.equals(ComposeGraphicsReflectBridge.Color_getColorSpace_impl(color_0d7_KjU), ColorSpaces.INSTANCE.getSrgb())
            ? color_0d7_KjU
            : ComposeGraphicsReflectBridge.Color_convert_vNxB06k(color_0d7_KjU, ColorSpaces.INSTANCE.getSrgb());
         float amount2 = ComposeGraphics.colorAlpha(val2) * this.canvasState.getAlpha();
         drawCommand.setFactor(ComposeGraphics.colorRed(val2) * amount2);
         drawCommand.setPrimaryFactor(ComposeGraphics.colorGreen(val2) * amount2);
         drawCommand.setSecondaryFactor(ComposeGraphics.colorBlue(val2) * amount2);
         drawCommand.setAlternateFactor(amount2);
      }

      ComposePaintPipeline.DrawCommand drawCommand2 = drawCommand;
      ColorFilter colorFilter = nebulaPaint.getColorFilter();
      int idx;
      if (colorFilter != null) {
         ColorFilter colorFilter2 = colorFilter;
         int index = ShaderUniformEncoder.INSTANCE.encodeColorFilter(colorFilter2, this.nebulaComposeEmptyMask.getTexels(), val);
         drawCommand2 = drawCommand;
         idx = index;
      } else {
         idx = -1;
      }

      drawCommand2.setPrimaryCount(idx);
      int blendMode_0nO6VwU = nebulaPaint.getBlendMode_0nO6VwU();
      boolean flag = ComposeGraphicsReflectBridge.BlendMode_equals_impl0(blendMode_0nO6VwU, ComposeGraphics.blendModeSrcOver())
         || ComposeGraphicsReflectBridge.BlendMode_equals_impl0(blendMode_0nO6VwU, ComposeGraphics.blendModePlus())
         || ComposeGraphicsReflectBridge.BlendMode_equals_impl0(blendMode_0nO6VwU, ComposeGraphics.blendModeDstOver())
         || ComposeGraphicsReflectBridge.BlendMode_equals_impl0(blendMode_0nO6VwU, ComposeGraphics.blendModeSrcAtop())
         || ComposeGraphicsReflectBridge.BlendMode_equals_impl0(blendMode_0nO6VwU, ComposeGraphics.blendModeXor())
         || ComposeGraphicsReflectBridge.BlendMode_equals_impl0(blendMode_0nO6VwU, ComposeGraphics.blendModeScreen());
      return !(drawCommand.getAlternateFactor() <= 0.0F) || drawCommand.getPrimaryCount() >= 0 || !flag;
   }

   public final void processCount(
      int idx,
      int offset,
      float floatVal,
      float floatVal2,
      float floatVal3,
      float floatVal4,
      float floatVal5,
      float floatVal6,
      float floatVal7,
      float floatVal8,
      float floatVal9,
      float floatVal10,
      float floatVal11,
      float floatVal12,
      float floatVal13,
      float floatVal14,
      TextureBindingContent textureBindingContent
   ) {
      ComposeClipMask scissorBounds = this.canvasState.getScissorBounds();
      if (!scissorBounds.isState()) {
         ComposePaintPipeline.DrawCommand nestedState2 = this.nestedState;
         float amount = (offset & 4) != 0 ? floatVal5 : floatVal5 + this.canvasState.getInverseMinScale() * 1.5F;
         float amount2 = floatVal - amount;
         float amount3 = floatVal2 - amount;
         float amount4 = floatVal3 + amount;
         float amount5 = floatVal4 + amount;
         float amount6 = (floatVal + floatVal3) * 0.5F;
         float amount7 = (floatVal2 + floatVal4) * 0.5F;
         this.factorArray[0] = this.canvasState.mapX(amount2, amount3);
         this.primaryFactorArray[0] = this.canvasState.mapY(amount2, amount3);
         this.factorArray[1] = this.canvasState.mapX(amount2, amount5);
         this.primaryFactorArray[1] = this.canvasState.mapY(amount2, amount5);
         this.factorArray[2] = this.canvasState.mapX(amount4, amount5);
         this.primaryFactorArray[2] = this.canvasState.mapY(amount4, amount5);
         this.factorArray[3] = this.canvasState.mapX(amount4, amount3);
         this.primaryFactorArray[3] = this.canvasState.mapY(amount4, amount3);
         float amount8 = Math.max(Math.min(Math.min(this.factorArray[0], this.factorArray[1]), Math.min(this.factorArray[2], this.factorArray[3])), scissorBounds.getFactor());
         float amount9 = Math.min(Math.max(Math.max(this.factorArray[0], this.factorArray[1]), Math.max(this.factorArray[2], this.factorArray[3])), scissorBounds.getSecondaryFactor());
         float amount10 = Math.max(Math.min(Math.min(this.primaryFactorArray[0], this.primaryFactorArray[1]), Math.min(this.primaryFactorArray[2], this.primaryFactorArray[3])), scissorBounds.getPrimaryFactor());
         float amount11 = Math.min(Math.max(Math.max(this.primaryFactorArray[0], this.primaryFactorArray[1]), Math.max(this.primaryFactorArray[2], this.primaryFactorArray[3])), scissorBounds.getAlternateFactor());
         if (!(amount9 <= amount8) && !(amount11 <= amount10)) {
            this.secondaryFactorArray[0] = amount2 - amount6;
            this.alternateFactorArray[0] = amount3 - amount7;
            this.secondaryFactorArray[1] = amount2 - amount6;
            this.alternateFactorArray[1] = amount5 - amount7;
            this.secondaryFactorArray[2] = amount4 - amount6;
            this.alternateFactorArray[2] = amount5 - amount7;
            this.secondaryFactorArray[3] = amount4 - amount6;
            this.alternateFactorArray[3] = amount3 - amount7;
            BatchRenderAccumulator currentClip = this.canvasState.getCurrentClip();
            ComposePrimitiveBuffer texels = this.nebulaComposeEmptyMask.getTexels();
            int index = scissorBounds.resolveCount(texels, this.nebulaComposeEmptyMask.getPrimaryTimestamp());
            int index2 = texels.transformCount(6);
            int index3 = nestedState2.getCount() >= 0 ? nestedState2.getCount() - index2 : 0;
            int index4 = nestedState2.getPrimaryCount() >= 0 ? nestedState2.getPrimaryCount() - index2 : 0;
            texels.applyCount(index2, (float)idx, (float)offset, (float)(index - index2), (float)index3);
            texels.applyCount(index2 + 1, nestedState2.getFactor(), nestedState2.getPrimaryFactor(), nestedState2.getSecondaryFactor(), nestedState2.getAlternateFactor());
            texels.applyCount(index2 + 2, floatVal6, floatVal7, floatVal8, floatVal9);
            texels.applyCount(index2 + 3, floatVal10, floatVal11, floatVal12, floatVal13);
            texels.applyCount(index2 + 4, amount6, amount7, (floatVal3 - floatVal) * 0.5F, (floatVal4 - floatVal2) * 0.5F);
            texels.applyCount(index2 + 5, currentClip.getScaleFactor(), (float)index4, floatVal14, (float)nestedState2.getSecondaryCount());
            RenderPipeline renderPipeline = nestedState2.getRenderPipeline();
            TextureBindingContent textureBindingContent2 = textureBindingContent;
            if (textureBindingContent == null) {
               textureBindingContent2 = nestedState2.getTextureBinding();
            }

            currentClip.drawTexturedQuadBatch(
               renderPipeline, textureBindingContent2, scissorBounds.getGpuTextureView(), this.factorArray, this.primaryFactorArray, this.secondaryFactorArray, this.alternateFactorArray, index2, amount8, amount10, amount9, amount11
            );
         }
      }
   }

   public final ComposePaintPipeline.DrawCommand getNestedState() {
      return this.nestedState;
   }

   public final void processTextureBinding(
      TextureBindingContent textureBindingContent,
      float floatVal,
      float floatVal2,
      float floatVal3,
      float floatVal4,
      float floatVal5,
      float floatVal6,
      float floatVal7,
      float floatVal8,
      NebulaPaint nebulaPaint,
      int idx,
      float floatVal9
   ) {
      if (this.isComposePaint(nebulaPaint)) {
         float alternateFactor = this.nestedState.getAlternateFactor();
         this.nestedState.setFactor(alternateFactor);
         this.nestedState.setPrimaryFactor(alternateFactor);
         this.nestedState.setSecondaryFactor(alternateFactor);
         this.nestedState.setCount(-1);
         this.processCount(3, 0, floatVal5, floatVal6, floatVal7, floatVal8, 0.0F, floatVal, floatVal2, floatVal3, floatVal4, (float)idx, floatVal9, 0.0F, 0.0F, 0.0F, textureBindingContent);
      }
   }

   public ComposePaintPipeline(CanvasTransformState canvasState2) {
      this.canvasState = canvasState2;
      this.nestedState = new ComposePaintPipeline.DrawCommand();
      this.nebulaComposeEmptyMask = ComposeGpuResources.INSTANCE;
      this.factorArray = new float[4];
      this.primaryFactorArray = new float[4];
      this.secondaryFactorArray = new float[4];
      this.alternateFactorArray = new float[4];
   }


   public static final class DrawCommand {
      public RenderPipeline renderPipeline = ComposeUiPipelines.INSTANCE.getRENDER_PIPELINE();
      public float factor;
      public float primaryFactor;
      public float secondaryFactor;
      public float alternateFactor;
      public int count = -1;
      public int primaryCount = -1;
      public TextureBindingContent textureBinding;
      public int secondaryCount;

      public final float getPrimaryFactor() {
         return this.primaryFactor;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      public final TextureBindingContent getTextureBinding() {
         return this.textureBinding;
      }

      public final void setPrimaryCount(int primaryCount2) {
         this.primaryCount = primaryCount2;
      }

      public final void setSecondaryFactor(float secondaryFactor2) {
         this.secondaryFactor = secondaryFactor2;
      }

      public final RenderPipeline getRenderPipeline() {
         return this.renderPipeline;
      }

      public final float getSecondaryFactor() {
         return this.secondaryFactor;
      }

      public final void setCount(int count2) {
         this.count = count2;
      }

      public final float getAlternateFactor() {
         return this.alternateFactor;
      }

      public final void setFactor(float factor2) {
         this.factor = factor2;
      }

      public final float getFactor() {
         return this.factor;
      }

      public final void setRenderPipeline(RenderPipeline renderPipeline2) {
         this.renderPipeline = renderPipeline2;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final void setSecondaryCount(int secondaryCount2) {
         this.secondaryCount = secondaryCount2;
      }

      public final void setAlternateFactor(float alternateFactor2) {
         this.alternateFactor = alternateFactor2;
      }

      public final void setPrimaryFactor(float primaryFactor2) {
         this.primaryFactor = primaryFactor2;
      }

      public final int getCount() {
         return this.count;
      }

      public final void setTextureBinding(TextureBindingContent textureBinding2) {
         this.textureBinding = textureBinding2;
      }
   }
}
