package zip.nebula.client.ui.shader;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderSetup.RenderSetupBuilder;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import zip.nebula.client.mixins.render.MixinRenderSetup;
import zip.nebula.client.mixins.render.MixinRenderSetup_TextureBinding;
import zip.nebula.client.mixins.render.MixinRenderType;
import zip.nebula.client.ui.render.world.EntityOutlineMaskRenderTypeKey;
import zip.nebula.client.util.render.WorldRender3D;
public final class EntityOutlineMaskTypes {
   public static final EntityOutlineMaskTypes INSTANCE = new EntityOutlineMaskTypes();
   public static final Identifier IDENTIFIER = Identifier.fromNamespaceAndPath("nebula", "entity_outline/mask_solid");
   public static final Identifier PRIMARY_IDENTIFIER = Identifier.fromNamespaceAndPath("nebula", "entity_outline/mask_alpha");
   public static final Map lookupMap = new LinkedHashMap();
   public static int count;
   public static int primaryCount;

   public final EntityOutlineMaskRenderTypeKey formatRenderType(RenderType renderType, int idx) {
      VertexFormat vertexFormat;
      Identifier identifier;
      boolean flag;
      label39: {
         label38: {
            vertexFormat = renderType.format();
            identifier = this.resolveIdentifier(renderType);
            ShaderDefines shaderDefines = renderType.pipeline().getShaderDefines();
            if (identifier != null && vertexFormat.contains("UV0")) {
               if (renderType.hasBlending()) {
                  break label38;
               }

               Map values = shaderDefines.values();
               if (values.containsKey("ALPHA_CUTOUT") || shaderDefines.flags().contains("ALPHA_CUTOUT")) {
                  break label38;
               }
            }

            flag = false;
            break label39;
         }

         flag = true;
      }

      boolean matched = flag;
      boolean isCull = renderType.pipeline().isCull();
      PrimitiveTopology primitiveTopology = renderType.primitiveTopology();
      Identifier identifier2 = matched ? identifier : null;
      Integer intVal = idx;
      int index = intVal.intValue();
      Identifier identifier3 = identifier2;
      boolean matched2 = INSTANCE.matchesColor(renderType);
      Integer intVal2 = !matched2 ? intVal : null;
      return new EntityOutlineMaskRenderTypeKey(vertexFormat, primitiveTopology, isCull, identifier3, intVal2);
   }

   public final RenderType resolveRenderType(RenderType renderType, EntityOutlineMaskRenderTypeKey entityOutlineMaskRenderTypeKey) {
      EntityOutlineMaskTypes.MaskPipelineKey maskPipelineKey = new EntityOutlineMaskTypes.MaskPipelineKey(entityOutlineMaskRenderTypeKey.getFormat(), entityOutlineMaskRenderTypeKey.getMode(), entityOutlineMaskRenderTypeKey.isCull(), entityOutlineMaskRenderTypeKey.getAlphaTexture() != null, entityOutlineMaskRenderTypeKey.getFixedStyleId());
      Map map = lookupMap;
      int idx = 0;
      Object obj = map.get(maskPipelineKey);
      Object item;
      if (obj == null) {
         RenderPipeline renderPipeline = INSTANCE.resolveRenderPipeline(maskPipelineKey);
         map.put(maskPipelineKey, renderPipeline);
         item = renderPipeline;
      } else {
         item = obj;
      }

      RenderPipeline renderPipeline2 = (RenderPipeline)item;
      RenderSetupBuilder renderSetupBuilder = RenderSetup.builder(renderPipeline2);
      item = entityOutlineMaskRenderTypeKey.getAlphaTexture();
      if (item != null) {
         Identifier identifier = (Identifier)item;
         renderSetupBuilder.withTexture("Sampler0", identifier);
      }

      RenderSetup renderSetup = renderSetupBuilder.createRenderSetup();
      idx = primaryCount++;
      return RenderType.create("nebula_entity_outline_mask_" + idx, renderSetup);
   }

   public final boolean matchesColor(RenderType renderType) {
      VertexFormat vertexFormat = renderType.format();
      return vertexFormat.contains("Color");
   }

   private RenderPipeline resolveRenderPipeline(EntityOutlineMaskTypes.MaskPipelineKey maskPipelineKey) {
      int idx = count;
      count = idx + 1;
      Identifier identifier = maskPipelineKey.isAlphaOnly() ? PRIMARY_IDENTIFIER : IDENTIFIER;
      Snippet[] snippets = new Snippet[]{RenderPipelines.GLOBALS_SNIPPET};
      Builder builder = RenderPipeline.builder(snippets)
         .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
         .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/entity_outline_mask_" + idx))
         .withVertexShader(identifier)
         .withFragmentShader(identifier)
         .withColorTargetState(new ColorTargetState(Optional.empty(), GpuFormat.R8_UNORM, 1));
      if (maskPipelineKey.isAlphaOnly()) {
         builder.withBindGroupLayout(BindGroupLayouts.SAMPLER0);
      }

      Integer fixedStyleId = maskPipelineKey.getFixedStyleId();
      if (fixedStyleId != null) {
         int index = fixedStyleId.intValue();
         builder.withShaderDefine("FIXED_STYLE_ID", index);
      }

      return RenderPipelines.register(
         builder.withCull(maskPipelineKey.isCull())
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
            .withVertexBinding(0, maskPipelineKey.getFormat())
            .withPrimitiveTopology(maskPipelineKey.getMode())
            .build()
      );
   }

   private Identifier resolveIdentifier(RenderType renderType) {
      RenderSetup renderSetup = ((MixinRenderType)renderType).nebulaClient$getRenderSetup();
      Object obj = ((MixinRenderSetup)(Object)(renderSetup)).nebulaClient$getTextureBindings().get("Sampler0");
      return obj instanceof MixinRenderSetup_TextureBinding
         ? (obj instanceof MixinRenderSetup_TextureBinding ? (MixinRenderSetup_TextureBinding)obj : null).nebulaClient$getLocation()
         : null;
   }

   public static final class MaskPipelineKey {
      public final VertexFormat format;
      public final PrimitiveTopology mode;
      public final boolean cull;
      public final boolean alphaOnly;
      public final Integer fixedStyleId;

      public MaskPipelineKey(VertexFormat format2, PrimitiveTopology mode2, boolean cull2, boolean alphaOnly2, Integer fixedStyleId2) {
         this.format = format2;
         this.mode = mode2;
         this.cull = cull2;
         this.alphaOnly = alphaOnly2;
         this.fixedStyleId = fixedStyleId2;
      }

      public final VertexFormat getFormat() {
         return this.format;
      }

      public final PrimitiveTopology getMode() {
         return this.mode;
      }

      public final boolean isCull() {
         return this.cull;
      }

      public final boolean isAlphaOnly() {
         return this.alphaOnly;
      }

      public final Integer getFixedStyleId() {
         return this.fixedStyleId;
      }

      @Override
      public String toString() {
         Integer fixedStyleId2 = this.fixedStyleId;
         boolean alphaOnly2 = this.alphaOnly;
         boolean cull2 = this.cull;
         PrimitiveTopology mode2 = this.mode;
         VertexFormat format2 = this.format;
         return "MaskPipelineKey(format=" + format2 + ", mode=" + mode2 + ", cull=" + cull2 + ", alphaOnly=" + alphaOnly2 + ", fixedStyleId=" + fixedStyleId2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.format.hashCode();
         idx = idx * 31 + this.mode.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.cull);
         idx = idx * 31 + Boolean.hashCode(this.alphaOnly);
         return idx * 31 + (this.fixedStyleId == null ? 0 : this.fixedStyleId.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EntityOutlineMaskTypes.MaskPipelineKey)) {
            return false;
         } else {
            EntityOutlineMaskTypes.MaskPipelineKey maskPipelineKey = (EntityOutlineMaskTypes.MaskPipelineKey)other;
            if (!Objects.equals(this.format, maskPipelineKey.format)) {
               return false;
            } else if (this.mode != maskPipelineKey.mode) {
               return false;
            } else if (this.cull != maskPipelineKey.cull) {
               return false;
            } else {
               return !(this.alphaOnly != maskPipelineKey.alphaOnly) && (Objects.equals(this.fixedStyleId, maskPipelineKey.fixedStyleId));
            }
         }
      }
   }
}
