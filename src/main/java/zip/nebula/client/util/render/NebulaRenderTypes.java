package zip.nebula.client.util.render;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Locale;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.renderer.RenderPipelines;
import zip.nebula.client.core.NebulaRuntime;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

public final class NebulaRenderTypes {
   public static final NebulaRenderTypes INSTANCE = new NebulaRenderTypes();
   public static final ConcurrentHashMap concurrentMap = new ConcurrentHashMap();
   public static final ConcurrentHashMap primaryConcurrentMap = new ConcurrentHashMap();
   public static final RenderType RENDER_TYPE = RenderType.create(
      "nebula_triangles",
      RenderSetup.builder(OverlayRenderLayer.TRIANGLES.getRenderPipeline()).setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup()
   );
   public static final RenderType PRIMARY_RENDER_TYPE = RenderType.create(
      "nebula_triangles_xray", RenderSetup.builder(OverlayRenderLayer.TRIANGLES_XRAY.getRenderPipeline()).createRenderSetup()
   );
   public static final RenderType SECONDARY_RENDER_TYPE = RenderType.create(
      "nebula_quads", RenderSetup.builder(OverlayRenderLayer.QUADS.getRenderPipeline()).setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup()
   );
   public static final RenderType ALTERNATE_RENDER_TYPE = RenderType.create(
      "nebula_quads_xray", RenderSetup.builder(OverlayRenderLayer.QUADS_XRAY.getRenderPipeline()).createRenderSetup()
   );
   public static final RenderType FALLBACK_RENDER_TYPE = RenderType.create(
      "nebula_lines", RenderSetup.builder(OverlayRenderLayer.LINES.getRenderPipeline()).setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup()
   );
   public static final RenderType EXTENDED_RENDER_TYPE = RenderType.create(
      "nebula_lines_xray", RenderSetup.builder(OverlayRenderLayer.LINES_XRAY.getRenderPipeline()).createRenderSetup()
   );

   public final RenderType resolveRenderType(boolean flag) {
      return flag ? ALTERNATE_RENDER_TYPE : SECONDARY_RENDER_TYPE;
   }

   public final RenderType resolveRenderTypePrimary(boolean flag) {
      return flag ? EXTENDED_RENDER_TYPE : FALLBACK_RENDER_TYPE;
   }

   private RenderType resolveRenderType(Identifier identifier, boolean flag) {
      RenderPipeline renderPipeline = flag ? OverlayRenderLayer.TEXTURED_QUADS_XRAY.getRenderPipeline() : OverlayRenderLayer.TEXTURED_QUADS.getRenderPipeline();
      String str = identifier.toDebugFileName();
      String text = flag ? "_xray" : "";
      String text2 = str;
      return RenderType.create(
         "nebula_textured_quads_" + text2 + text,
         RenderSetup.builder(renderPipeline)
            .withTexture("Sampler0", identifier)
            .useLightmap()
            .setLayeringTransform(flag ? LayeringTransform.NO_LAYERING : LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup()
      );
   }

   public final RenderType resolveRenderTypePrimary(Identifier identifier2, boolean flag) {
      ConcurrentHashMap concurrentHashMap = flag ? primaryConcurrentMap : concurrentMap;
      final kotlin.jvm.functions.Function1 captured1 = identifier -> NebulaRenderTypes.resolveRenderType(identifier2, flag, (Identifier) identifier);
      return (RenderType)concurrentHashMap.computeIfAbsent(identifier2, ((java.util.function.Function) arg -> NebulaRenderTypes.resolveRenderTypeAlt(captured1, arg)));
   }

   public static final RenderType resolveRenderType(Identifier identifier, boolean flag, Identifier identifier2) {
      return INSTANCE.resolveRenderType(identifier, flag);
   }

   public static final RenderType resolveRenderTypeAlt(Function1 callback, Object obj) {
      return (RenderType)callback.invoke(obj);
   }

    public static enum OverlayRenderLayer {
       LINES(
          RenderPipelines.LINES_SNIPPET,
          DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH,
          PrimitiveTopology.LINES,
          null,
          null,
          null,
          null,
          false,
          null,
          504,
          null
       ),
       LINES_XRAY(
          RenderPipelines.LINES_SNIPPET,
          DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH,
          PrimitiveTopology.LINES,
          null,
          null,
          null,
          null,
          false,
          CompareOp.ALWAYS_PASS,
          248,
          null
       ),
       TRIANGLES(RenderPipelines.DEBUG_FILLED_SNIPPET, null, PrimitiveTopology.TRIANGLES, null, null, null, null, false, null, 506, null),
       TRIANGLES_XRAY(RenderPipelines.DEBUG_FILLED_SNIPPET, null, PrimitiveTopology.TRIANGLES, null, null, null, null, false, CompareOp.ALWAYS_PASS, 250, null),
       QUADS(RenderPipelines.DEBUG_FILLED_SNIPPET, null, null, null, null, null, null, false, null, 510, null),
       QUADS_XRAY(RenderPipelines.DEBUG_FILLED_SNIPPET, null, null, null, null, null, null, false, CompareOp.ALWAYS_PASS, 254, null),
       TEXTURED_QUADS(RenderPipelines.PARTICLE_SNIPPET, DefaultVertexFormat.PARTICLE, null, BlendFunction.TRANSLUCENT, null, null, null, false, null, 500, null),
       TEXTURED_QUADS_XRAY(
          RenderPipelines.PARTICLE_SNIPPET,
          DefaultVertexFormat.PARTICLE,
          null,
          BlendFunction.TRANSLUCENT,
          null,
          null,
          null,
          false,
          CompareOp.ALWAYS_PASS,
          244,
          null
       );

       public final RenderPipeline renderPipeline;
       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

       private OverlayRenderLayer(
          Snippet snippet, VertexFormat vertexFormat, PrimitiveTopology primitiveTopology, BlendFunction blendFunction, Boolean boolVal, String str, String str2, boolean flag, CompareOp compareOp
       ) {
          Snippet[] snippets = new Snippet[]{snippet};
          Builder builder = RenderPipeline.builder(snippets)
             .withLocation(NebulaRuntime.resolveNebula(this.name().toLowerCase(Locale.ROOT)))
             .withVertexBinding(0, vertexFormat)
             .withPrimitiveTopology(primitiveTopology);
          if (blendFunction != null) {
             builder.withColorTargetState(new ColorTargetState(blendFunction));
          }

          if (boolVal != null) {
             boolean matched = boolVal;
             builder.withCull(matched);
          }

          if (str != null) {
             builder.withVertexShader(NebulaRuntime.resolveNebula(str));
          }

          if (str2 != null) {
             builder.withFragmentShader(NebulaRuntime.resolveNebula(str2));
          }

          builder.withDepthStencilState(new DepthStencilState(compareOp, flag));
          this.renderPipeline = RenderPipelines.register(builder.build());
       }

       OverlayRenderLayer(
          Snippet snippet,
          VertexFormat vertexFormat,
          PrimitiveTopology primitiveTopology,
          BlendFunction blendFunction,
          Boolean boolVal,
          String str,
          String str2,
          boolean flag,
          CompareOp compareOp,
          int idx,
          DefaultConstructorMarker defaultMarker
       ) {
          if ((idx & 2) != 0) {
             vertexFormat = DefaultVertexFormat.POSITION_COLOR;
          }

          if ((idx & 4) != 0) {
             primitiveTopology = PrimitiveTopology.QUADS;
          }

          if ((idx & 8) != 0) {
             blendFunction = null;
          }

          if ((idx & 16) != 0) {
             boolVal = false;
          }

          if ((idx & 32) != 0) {
             str = null;
          }

          if ((idx & 64) != 0) {
             str2 = str;
          }

          if ((idx & 128) != 0) {
             flag = false;
          }

          if ((idx & 256) != 0) {
             compareOp = CompareOp.GREATER_THAN_OR_EQUAL;
          }

          this(snippet, vertexFormat, primitiveTopology, blendFunction, boolVal, str, str2, flag, compareOp);
       }

       public final RenderPipeline getRenderPipeline() {
          return this.renderPipeline;
       }

    }
}
