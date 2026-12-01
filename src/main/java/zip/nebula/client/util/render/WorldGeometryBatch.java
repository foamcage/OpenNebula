package zip.nebula.client.util.render;

import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.StagedVertexBuffer.Draw;
import net.minecraft.client.renderer.StagedVertexBuffer.ExecuteInfo;
import net.minecraft.client.renderer.rendertype.RenderType;
public final class WorldGeometryBatch implements AutoCloseable {
   public final StagedVertexBuffer vertexBuffer;
   public final List items;
   public final Map lookupMap;
   public boolean enabled;

   private Draw formatDraw(RenderType renderType) {
      Draw draw = this.vertexBuffer.appendDraw(renderType.format(), renderType.primitiveTopology());
      DepthStencilState depthStencilState = renderType.pipeline().getDepthStencilState();
      WorldGeometryBatch.Mode mode = depthStencilState != null && depthStencilState.depthTest() != CompareOp.ALWAYS_PASS
         ? WorldGeometryBatch.Mode.DEPTH_TESTED
         : WorldGeometryBatch.Mode.THROUGH_WALLS;
      this.items.add(new WorldGeometryBatch.DrawAlt(renderType, draw, mode));
      return draw;
   }

   public final VertexConsumer resolveCannotAppend(RenderType renderType) {
      if (this.enabled) {
         String str = "Cannot append geometry after upload";
         throw new IllegalStateException(str.toString());
      } else {
         Draw draw;
         if (renderType.primitiveTopology().connectedPrimitives) {
            draw = this.formatDraw(renderType);
         } else {
            Map lookupMap2 = this.lookupMap;
            Object obj = lookupMap2.get(renderType);
            if (obj == null) {
               Draw draw2 = this.formatDraw(renderType);
               lookupMap2.put(renderType, draw2);
               draw = draw2;
            } else {
               draw = (Draw)obj;
            }

         }

         Draw draw3 = draw;
         return this.vertexBuffer.getVertexBuilder(draw3);
      }
   }

   public final void resetState() {
      this.vertexBuffer.endFrame();
      this.items.clear();
      this.lookupMap.clear();
      this.enabled = false;
   }

   public final void applyTarget(WorldGeometryBatch.Mode mode) {
      if (!this.enabled) {
         this.vertexBuffer.upload();
         this.enabled = true;
      }

      for (WorldGeometryBatch.DrawAlt drawAlt : ((Iterable<WorldGeometryBatch.DrawAlt>)(this.items))) {
         RenderType type = drawAlt.getType();
         Draw buffer = drawAlt.getBuffer();
         WorldGeometryBatch.Mode pass = drawAlt.getPass();
         if (mode == null || mode == pass) {
            ExecuteInfo executeInfo = this.vertexBuffer.getExecuteInfo(buffer);
            if (executeInfo != null) {
               ExecuteInfo executeInfo2 = executeInfo;
               type.prepare().drawFromBuffer(executeInfo2);
            }
         }
      }
   }

   public static final String resolveText(String str) {
      return str;
   }

   public WorldGeometryBatch(String str) {
      this.vertexBuffer = new StagedVertexBuffer(((java.util.function.Supplier) () -> WorldGeometryBatch.resolveText(str)), 786432);
      this.items = new ArrayList();
      this.lookupMap = new LinkedHashMap();
   }

   @Override
   public void close() {
      this.vertexBuffer.close();
      this.items.clear();
      this.lookupMap.clear();
      this.enabled = false;
   }

   public static void invokeWithDefaults(WorldGeometryBatch worldGeometryBatch, WorldGeometryBatch.Mode mode, int idx, Object obj) {
      if ((idx & 1) != 0) {
         mode = null;
      }

      worldGeometryBatch.applyTarget(mode);
   }

   public static enum Mode {
      DEPTH_TESTED,
      THROUGH_WALLS;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class DrawAlt {
      public final RenderType type;
      public final Draw buffer;
      public final WorldGeometryBatch.Mode pass;

      public DrawAlt(RenderType type2, Draw buffer2, WorldGeometryBatch.Mode pass2) {
         this.type = type2;
         this.buffer = buffer2;
         this.pass = pass2;
      }

      public final RenderType getType() {
         return this.type;
      }

      public final Draw getBuffer() {
         return this.buffer;
      }

      public final WorldGeometryBatch.Mode getPass() {
         return this.pass;
      }

      @Override
      public String toString() {
         WorldGeometryBatch.Mode pass2 = this.pass;
         Draw buffer2 = this.buffer;
         RenderType type2 = this.type;
         return "Draw(type=" + type2 + ", buffer=" + buffer2 + ", pass=" + pass2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.type.hashCode();
         idx = idx * 31 + this.buffer.hashCode();
         return idx * 31 + this.pass.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WorldGeometryBatch.DrawAlt)) {
            return false;
         } else {
            WorldGeometryBatch.DrawAlt drawAlt = (WorldGeometryBatch.DrawAlt)other;
            if (!Objects.equals(this.type, drawAlt.type)) {
               return false;
            } else {
               return (Objects.equals(this.buffer, drawAlt.buffer)) && (this.pass == drawAlt.pass);
            }
         }
      }
   }
}
