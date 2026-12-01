package zip.nebula.client.ui.shader;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.graphics.BlendMode;
import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class ComposeUiPipelines {
   public static final ComposeUiPipelines INSTANCE = new ComposeUiPipelines();
   public static final VertexFormat VERTEX_FORMAT = VertexFormat.builder(0)
      .addAttribute("Position", GpuFormat.RGB32_FLOAT)
      .addAttribute("UV0", GpuFormat.RG32_FLOAT)
      .addAttribute("UV1", GpuFormat.RG16_SINT)
      .build();
   public static final Map lookupMap;
   public static final Map primaryLookupMap;
   public static final RenderPipeline RENDER_PIPELINE;

   public final RenderPipeline getRenderPipeline(int idx) {
      RenderPipeline renderPipeline = (RenderPipeline)primaryLookupMap.get(ComposeGraphics.blendModeBox(idx));
      if (renderPipeline == null) {
         renderPipeline = RENDER_PIPELINE;
      }

      return renderPipeline;
   }

   private RenderPipeline resolveRenderPipeline(String str, String str2, Pair pair) {
      Snippet[] snippets = new Snippet[]{RenderPipelines.GLOBALS_SNIPPET};
      return RenderPipelines.register(
         RenderPipeline.builder(snippets)
            .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/" + str))
            .withVertexShader(Identifier.fromNamespaceAndPath("nebula", "compose/ui"))
            .withFragmentShader(Identifier.fromNamespaceAndPath("nebula", str2))
            .withBindGroupLayout(BindGroupLayouts.MATRICES_PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER1_SAMPLER2)
            .withColorTargetState(
               new ColorTargetState(
                  new BlendFunction((BlendFactor)pair.getFirst(), (BlendFactor)pair.getSecond(), (BlendFactor)pair.getFirst(), (BlendFactor)pair.getSecond())
               )
            )
            .withVertexBinding(0, VERTEX_FORMAT)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withCull(false)
            .build()
      );
   }

   public final VertexFormat getVERTEX_FORMAT() {
      return VERTEX_FORMAT;
   }

   public final boolean matchesCount(int idx) {
      return primaryLookupMap.containsKey(ComposeGraphics.blendModeBox(idx));
   }

   public final int resolveCount(int idx) {
      return ComposeGraphicsReflectBridge.BlendMode_equals_impl0(idx, ComposeGraphics.blendModeDstIn())
         ? 1
         : (
            ComposeGraphicsReflectBridge.BlendMode_equals_impl0(idx, ComposeGraphics.blendModeClear())
               ? 2
               : (ComposeGraphicsReflectBridge.BlendMode_equals_impl0(idx, ComposeGraphics.blendModeModulate()) ? 3 : 0)
         );
   }

   public final RenderPipeline getRenderPipeline(String str, String str2, int idx) {
      return this.resolveRenderPipeline(str, str2, (Pair)MapsKt.getValue(lookupMap, ComposeGraphics.blendModeBox(idx)));
   }

   public final RenderPipeline resolveUi(String str, int idx) {
      String text = "ui_" + str + "_" + ComposeGraphicsReflectBridge.BlendMode_toString_impl(idx).toLowerCase(Locale.ROOT);
      String text2 = "compose/ui_program/" + str;
      Pair pair = (Pair)lookupMap.get(ComposeGraphics.blendModeBox(idx));
      if (pair == null) {
         pair = (Pair)MapsKt.getValue(
            lookupMap, ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcOver())
         );
      }

      return this.resolveRenderPipeline(text, text2, pair);
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcOver()),
            TuplesKt.to(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_ALPHA)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrc()),
            TuplesKt.to(BlendFactor.ONE, BlendFactor.ZERO)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeClear()),
            TuplesKt.to(BlendFactor.ZERO, BlendFactor.ONE_MINUS_SRC_ALPHA)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDst()),
            TuplesKt.to(BlendFactor.ZERO, BlendFactor.ONE)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDstOver()),
            TuplesKt.to(BlendFactor.ONE_MINUS_DST_ALPHA, BlendFactor.ONE)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcIn()),
            TuplesKt.to(BlendFactor.DST_ALPHA, BlendFactor.ZERO)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDstIn()),
            TuplesKt.to(BlendFactor.ZERO, BlendFactor.SRC_ALPHA)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcOut()),
            TuplesKt.to(BlendFactor.ONE_MINUS_DST_ALPHA, BlendFactor.ZERO)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDstOut()),
            TuplesKt.to(BlendFactor.ZERO, BlendFactor.ONE_MINUS_SRC_ALPHA)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcAtop()),
            TuplesKt.to(BlendFactor.DST_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeDstAtop()),
            TuplesKt.to(BlendFactor.ONE_MINUS_DST_ALPHA, BlendFactor.SRC_ALPHA)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeXor()),
            TuplesKt.to(BlendFactor.ONE_MINUS_DST_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModePlus()),
            TuplesKt.to(BlendFactor.ONE, BlendFactor.ONE)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeModulate()),
            TuplesKt.to(BlendFactor.ZERO, BlendFactor.SRC_COLOR)
         ),
         TuplesKt.to(
            ComposeGraphics.blendModeBox(ComposeGraphics.blendModeScreen()),
            TuplesKt.to(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_COLOR)
         )
      };
      lookupMap = MapsKt.mapOf(pairs);
      Map map = lookupMap;
      Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
      Iterable entries = map.entrySet();
      Map map3 = map2;

      for (Object item : entries) {
         Entry entry = (Entry)item;
         Object key = entry.getKey();
         Entry entry2 = (Entry)item;
         Object obj = key;
         int idx = ComposeGraphicsReflectBridge.BlendMode_unbox_impl((BlendMode)entry2.getKey());
         Pair value = (Pair)entry2.getValue();
         RenderPipeline renderPipeline = INSTANCE.resolveRenderPipeline("ui_" + ComposeGraphicsReflectBridge.BlendMode_toString_impl(idx).toLowerCase(Locale.ROOT), "compose/ui", value);
         map3.put(obj, renderPipeline);
      }

      primaryLookupMap = map3;
      RENDER_PIPELINE = (RenderPipeline)MapsKt.getValue(
         primaryLookupMap, ComposeGraphics.blendModeBox(ComposeGraphics.blendModeSrcOver())
      );
   }

   public final RenderPipeline getRENDER_PIPELINE() {
      return RENDER_PIPELINE;
   }
}
