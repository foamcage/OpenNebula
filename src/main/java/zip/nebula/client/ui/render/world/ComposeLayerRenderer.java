package zip.nebula.client.ui.render.world;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.functions.Function0;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.StagedVertexBuffer.Draw;
import net.minecraft.client.renderer.StagedVertexBuffer.ExecuteInfo;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import zip.nebula.client.ui.compose.runtime.OffscreenGuiRendererPool;
import zip.nebula.client.ui.shader.ComposeUiPipelines;

import net.minecraft.client.gui.render.TextureSetup;
import zip.nebula.client.ui.render.gpu.ComposeGpuLayer;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.gpu.ComposeOffscreenBuffer;
public final class ComposeLayerRenderer implements AutoCloseable {
   public final StagedVertexBuffer vertexBuffer = new StagedVertexBuffer(((java.util.function.Supplier) ComposeLayerRenderer::resolveNebulaCompose), 65536);
   public final ArrayList entries = new ArrayList();
   public final ArrayList primaryEntries = new ArrayList();
   public final HashMap entryMap = new HashMap();

   public static final void closeComposeGpuLayer(ComposeGpuLayer composeGpuLayer) {
      composeGpuLayer.close();
   }

   public final void processItems(List list, List list2) {
      if (!list.isEmpty() || !list2.isEmpty()) {
         for (ComposeOffscreenBuffer composeOffscreenBuffer : ((Iterable<ComposeOffscreenBuffer>)(CollectionsKt.plus(list, list2)))) {
            for (ComposeOffscreenBuffer.Contract contract : ((Iterable<ComposeOffscreenBuffer.Contract>)(composeOffscreenBuffer.getEntries()))) {
               if (contract instanceof ComposeOffscreenBuffer.DrawCommand) {
                  Draw draw = this.vertexBuffer.appendDraw(ComposeUiPipelines.INSTANCE.getVERTEX_FORMAT(), PrimitiveTopology.QUADS);
                  composeOffscreenBuffer.getVertexBatch()
                     .emitQuadsToConsumer(
                        this.vertexBuffer.getVertexBuilder(draw),
                        ((ComposeOffscreenBuffer.DrawCommand)contract).getCount(),
                        ((ComposeOffscreenBuffer.DrawCommand)contract).getPrimaryCount(),
                        1.0F
                     );
                  ((ComposeOffscreenBuffer.DrawCommand)contract).setDraw(draw);
                  ComposeGpuResources.INSTANCE.resolveTextureSetup(((ComposeOffscreenBuffer.DrawCommand)contract).getTextureBinding(), ((ComposeOffscreenBuffer.DrawCommand)contract).getGpuTextureView());
               }
            }
         }

         this.vertexBuffer.upload();
         this.renderItems(list);
      }
   }

   public final void renderItems(List list) {
      if (!list.isEmpty()) {
         GpuBufferSlice projectionMatrixBuffer = RenderSystem.getProjectionMatrixBuffer();
         ProjectionType projectionType = RenderSystem.getProjectionType();

         try {
            GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f().setTranslation(0.0F, 0.0F, -11000.0F));
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

            for (ComposeOffscreenBuffer composeOffscreenBuffer : ((Iterable<ComposeOffscreenBuffer>)(list))) {
               Function0 actionCallback = composeOffscreenBuffer.getActionCallback();
               if (actionCallback != null) {
                  actionCallback.invoke();
               }

               if (composeOffscreenBuffer.isEnabled()) {
                  commandEncoder.clearColorTexture(composeOffscreenBuffer.getClientInterface().getTextureView().texture(), new Vector4f(0.0F));
               }

               int idx = 0;
               ArrayList entries2 = composeOffscreenBuffer.getEntries();

               while (idx < entries2.size()) {
                  ComposeOffscreenBuffer.Contract contract = (ComposeOffscreenBuffer.Contract)entries2.get(idx);
                  if (contract instanceof ComposeOffscreenBuffer.StateData) {
                     OffscreenGuiRendererPool.INSTANCE.renderToTarget(((ComposeOffscreenBuffer.StateData)contract).getNestedState(), composeOffscreenBuffer.getClientInterface());
                     idx++;
                  } else {
                     RenderSystem.setProjectionMatrix(
                        this.resolveGpuBufferSlice(composeOffscreenBuffer.getClientInterface().getWidth(), composeOffscreenBuffer.getClientInterface().getHeight()), ProjectionType.ORTHOGRAPHIC
                     );
                     AutoCloseable autoCloseable = commandEncoder.createRenderPass(((java.util.function.Supplier) ComposeLayerRenderer::resolveNebulaComposePrimary), composeOffscreenBuffer.getClientInterface().getTextureView(), Optional.empty());
                     Throwable ex = null;

                     try {
                        RenderPass renderPass = (RenderPass)autoCloseable;
                        RenderSystem.bindDefaultUniforms(renderPass);
                        renderPass.setUniform("DynamicTransforms", gpuBufferSlice);

                        while (idx < entries2.size() && entries2.get(idx) instanceof ComposeOffscreenBuffer.DrawCommand drawCommand2) {
                           idx++;
                           StagedVertexBuffer vertexBuffer2 = this.vertexBuffer;
                           Draw draw = drawCommand2.getDraw();
                           if (draw != null) {
                              ExecuteInfo executeInfo = vertexBuffer2.getExecuteInfo(draw);
                              if (executeInfo != null) {
                                 ExecuteInfo executeInfo2 = executeInfo;
                                 TextureSetup textureSetup = ComposeGpuResources.INSTANCE.resolveTextureSetup(drawCommand2.getTextureBinding(), drawCommand2.getGpuTextureView());
                                 renderPass.setPipeline(drawCommand2.getRenderPipeline());
                                 renderPass.setVertexBuffer(0, executeInfo2.vertexBuffer().slice());
                                 renderPass.bindTexture("Sampler0", textureSetup.texure0(), textureSetup.sampler0());
                                 renderPass.bindTexture("Sampler1", textureSetup.texure1(), textureSetup.sampler1());
                                 renderPass.bindTexture("Sampler2", textureSetup.texure2(), textureSetup.sampler2());
                                 renderPass.setIndexBuffer(executeInfo2.indexBuffer(), executeInfo2.indexType());
                                 renderPass.drawIndexed(executeInfo2.indexCount(), 1, executeInfo2.firstIndex(), executeInfo2.baseVertex(), 0);
                              }
                           }
                        }
                     } catch (Throwable throwable) {
                        ex = throwable;
                        throw throwable;
                     } finally {
                        AutoCloseableKt.closeFinally(autoCloseable, ex);
                     }
                  }
               }
            }
         } finally {
            if (projectionMatrixBuffer != null) {
               RenderSystem.setProjectionMatrix(projectionMatrixBuffer, projectionType);
            }
         }
      }
   }

   private int computeCount(int idx) {
      return (Math.max(idx, 1) + 63) / 64 * 64;
   }

   public static final String resolveNebulaCompose() {
      return "Nebula compose offscreen";
   }

   @Override
   public void close() {
      this.vertexBuffer.close();
      Iterable iterable = CollectionsKt.plus(this.entries, this.primaryEntries);

      for (Object item : iterable) {
         ComposeGpuLayer composeGpuLayer = (ComposeGpuLayer)item;
         composeGpuLayer.close();
      }

      this.entries.clear();
      this.primaryEntries.clear();
      iterable = this.entryMap.values();

      for (Object item2 : iterable) {
         Pair pair = (Pair)item2;
         ((ProjectionMatrixBuffer)pair.getSecond()).close();
      }

      this.entryMap.clear();
   }

   public static final String resolveNebulaComposePrimary() {
      return "Nebula compose layer";
   }

   public final void resetState() {
      this.vertexBuffer.endFrame();
      CollectionsKt.addAll(this.entries, this.primaryEntries);
      this.primaryEntries.clear();
      Iterator it = this.entries.iterator();

      while (it.hasNext()) {
         ComposeGpuLayer composeGpuLayer = (ComposeGpuLayer)it.next();
         composeGpuLayer.setSecondaryCount(composeGpuLayer.getSecondaryCount() + 1);
         if (composeGpuLayer.getSecondaryCount() > 120) {
            it.remove();
            RenderSystem.queueFencedTask(((Runnable) () -> ComposeLayerRenderer.closeComposeGpuLayer(composeGpuLayer)));
         }
      }
   }

   public final ComposeGpuLayer resolveNebulaComposeLayer(int idx, int offset) {
      int index = this.computeCount(idx);
      int index2 = this.computeCount(offset);
      List entries2 = this.entries;
      int index3 = 0;
      Iterator it = entries2.iterator();

      int index4;
      index4 = -1;
      while (it.hasNext()) {

         Object obj = it.next();
         ComposeGpuLayer composeGpuLayer = (ComposeGpuLayer)obj;
         if (composeGpuLayer.getWidth() == index && composeGpuLayer.getHeight() == index2) {
            index4 = index3;
            break;
         }

         index3++;
      }

      int index5 = index4;
      ComposeGpuLayer composeGpuLayer2 = index5 >= 0 ? (ComposeGpuLayer)this.entries.remove(index5) : new ComposeGpuLayer(index, index2);
      composeGpuLayer2.setSecondaryCount(0);
      this.primaryEntries.add(composeGpuLayer2);
      return composeGpuLayer2;
   }

   private GpuBufferSlice resolveGpuBufferSlice(int idx, int index) {
      long val = (long)idx << 32 | (long)index;
      Map entryMap2 = this.entryMap;
      Long val2 = val;
      Object obj = entryMap2.get(val2);
      Object item;
      if (obj == null) {
         Projection projection = new Projection();
         projection.setupOrtho(1000.0F, 11000.0F, (float)idx, (float)index, true);
         Pair pair = TuplesKt.to(projection, new ProjectionMatrixBuffer("Nebula compose layer " + idx + "x" + index));
         entryMap2.put(val2, pair);
         item = pair;
      } else {
         item = obj;
      }

      Pair pair2 = (Pair)item;
      Projection projection2 = (Projection)pair2.component1();
      ProjectionMatrixBuffer projectionMatrixBuffer = (ProjectionMatrixBuffer)pair2.component2();
      return projectionMatrixBuffer.getBuffer(projection2);
   }
}
