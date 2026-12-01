package zip.nebula.client.ui.render.gpu;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.ArrayList;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.StagedVertexBuffer.Draw;
import zip.nebula.client.ui.compose.runtime.OffscreenGuiRendererPool;
import zip.nebula.client.ui.compose.runtime.QuadBatchBuffer;

import net.minecraft.client.renderer.StagedVertexBuffer;
import zip.nebula.client.ui.render.world.ScissorMatrixScope;
public final class ComposeOffscreenBuffer {
   public final GpuTextureResource clientInterface;
   public final int count;
   public final int primaryCount;
   public final QuadBatchBuffer vertexBatch;
   public final ArrayList entries;
   public Function0 actionCallback;
   public boolean enabled;

   public final Function0 getActionCallback() {
      return this.actionCallback;
   }

   public final void processFloat(float[] floatVals, float floatVal, float floatVal2, float floatVal3, float floatVal4, Function1 callback) {
      OffscreenGuiRendererPool.PooledGuiRenderer pooledGuiRenderer;
      label15: {
         Object obj = CollectionsKt.lastOrNull(this.entries);
         if (obj instanceof ComposeOffscreenBuffer.StateData) {
            pooledGuiRenderer = (obj instanceof ComposeOffscreenBuffer.StateData ? (ComposeOffscreenBuffer.StateData)obj : null).getNestedState();
            if (pooledGuiRenderer != null) {
               break label15;
            }
         }

         OffscreenGuiRendererPool.PooledGuiRenderer pooledGuiRenderer2 = OffscreenGuiRendererPool.INSTANCE.acquireRenderer();
         this.entries.add(new ComposeOffscreenBuffer.StateData(pooledGuiRenderer2));
         pooledGuiRenderer = pooledGuiRenderer2;
      }

      OffscreenGuiRendererPool.PooledGuiRenderer pooledGuiRenderer3 = pooledGuiRenderer;
      GuiGraphicsExtractor graphics = new GuiGraphicsExtractor(Minecraft.getInstance(), pooledGuiRenderer3.getRenderState(), -1, -1);
      ScissorMatrixScope.drawClippedWithMatrix(graphics, (float)OffscreenGuiRendererPool.INSTANCE.getGuiScale(), floatVals, floatVal, floatVal2, floatVal3, floatVal4, callback);
   }

   public final int getPrimaryCount() {
      return this.primaryCount;
   }

   public final void setEnabled(boolean enabled2) {
      this.enabled = enabled2;
   }

   public final GpuTextureResource getClientInterface() {
      return this.clientInterface;
   }

   public final ArrayList getEntries() {
      return this.entries;
   }

   public final int getCount() {
      return this.count;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public ComposeOffscreenBuffer(GpuTextureResource clientInterface2, int count2, int primaryCount2, QuadBatchBuffer vertexBatch2) {
      this.clientInterface = clientInterface2;
      this.count = count2;
      this.primaryCount = primaryCount2;
      this.vertexBatch = vertexBatch2;
      this.entries = new ArrayList();
      this.enabled = true;
   }

   public final QuadBatchBuffer getVertexBatch() {
      return this.vertexBatch;
   }

   public static final class DrawCommand implements ComposeOffscreenBuffer.Contract {
      public final RenderPipeline renderPipeline;
      public final TextureBindingContent textureBinding;
      public final GpuTextureView gpuTextureView;
      public final int count;
      public final int primaryCount;
      public Draw draw;

      public final void setDraw(Draw draw2) {
         this.draw = draw2;
      }

      public final GpuTextureView getGpuTextureView() {
         return this.gpuTextureView;
      }

      public final TextureBindingContent getTextureBinding() {
         return this.textureBinding;
      }

      public final int getCount() {
         return this.count;
      }

      public DrawCommand(RenderPipeline renderPipeline2, TextureBindingContent textureBinding2, GpuTextureView gpuTextureView2, int count2, int primaryCount2) {
         this.renderPipeline = renderPipeline2;
         this.textureBinding = textureBinding2;
         this.gpuTextureView = gpuTextureView2;
         this.count = count2;
         this.primaryCount = primaryCount2;
      }

      public final Draw getDraw() {
         return this.draw;
      }

      public final RenderPipeline getRenderPipeline() {
         return this.renderPipeline;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }
   }

   public static final class StateData implements ComposeOffscreenBuffer.Contract {
      public final OffscreenGuiRendererPool.PooledGuiRenderer nestedState;

      public final OffscreenGuiRendererPool.PooledGuiRenderer getNestedState() {
         return this.nestedState;
      }

      public StateData(OffscreenGuiRendererPool.PooledGuiRenderer nestedState2) {
         this.nestedState = nestedState2;
      }
   }

   public interface Contract {
   }
}
