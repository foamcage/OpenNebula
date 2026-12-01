package zip.nebula.client.ui.render.gpu;

import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import net.minecraft.client.gui.render.TextureSetup;
import org.joml.Vector4f;
import zip.nebula.client.ui.compose.runtime.ComposePrimitiveBuffer;
import zip.nebula.client.ui.compose.bridge.ComposeSceneManager;
import zip.nebula.client.ui.compose.runtime.OffscreenGuiRendererPool;
import zip.nebula.client.ui.compose.runtime.QuadBatchBuffer;
import zip.nebula.client.ui.image.TextureAtlasAllocator;

import zip.nebula.client.ui.render.world.ComposeLayerRenderer;
import zip.nebula.client.ui.render.world.ComposeRenderCoordinator;
public final class ComposeGpuResources {
   public static final ComposeGpuResources INSTANCE = new ComposeGpuResources();
   public static final ComposePrimitiveBuffer texels = new ComposePrimitiveBuffer();
   public static final QuadBatchBuffer vertexBatch = new QuadBatchBuffer();
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) ComposeGpuResources::createNebulaUI));
   public static final Lazy primaryLazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) ComposeGpuResources::createDynamicTransforms));
   public static long timestamp;
   public static long primaryTimestamp;
   public static final ArrayList entries = new ArrayList();
   public static final ArrayList primaryEntries = new ArrayList();
   public static int count;
   public static final ArrayList secondaryEntries = new ArrayList();
   public static boolean enabled;
   public static final Lazy secondaryLazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) ComposeGpuResources::resolveNebulaCompose));
   public static final HashMap entryMap = new HashMap();

   public final int getCount() {
      return entries.size();
   }

   public final QuadBatchBuffer getVertexBatch() {
      if (count == primaryEntries.size()) {
         primaryEntries.add(new QuadBatchBuffer());
      }

      ArrayList list = primaryEntries;
      int idx = count++;
      Object obj = list.get(idx);
      QuadBatchBuffer quadBatchBuffer = (QuadBatchBuffer)obj;
      quadBatchBuffer.reset();
      return (QuadBatchBuffer)obj;
   }

   public final TextureAtlasAllocator getTransientItem() {
      Lazy lazy = lazyValue;
      return (TextureAtlasAllocator)lazy.getValue();
   }

   public static final GpuTextureView resolveNebulaCompose() {
      GpuDevice device = RenderSystem.getDevice();
      GpuTexture gpuTexture = device.createTexture("Nebula compose empty mask", 13, GpuFormat.RGBA8_UNORM, 1, 1, 1, 1);
      device.createCommandEncoder().clearColorTexture(gpuTexture, new Vector4f(1.0F));
      return device.createTextureView(gpuTexture);
   }

   public final ComposeOffscreenBuffer createOffscreenBuffer(int idx, int index) {
      return new ComposeOffscreenBuffer(this.getDynamicTransforms().resolveNebulaComposeLayer(idx, index), idx, index, this.getVertexBatch());
   }

   public final long getPrimaryTimestamp() {
      return primaryTimestamp;
   }

   public final void closeTarget() {
      ComposeSceneManager.disposeAllScenes();
      OffscreenGuiRendererPool.INSTANCE.disposeAll();
      texels.close();
      this.getTransientItem().close();
      this.getDynamicTransforms().close();
   }

   public final void processTarget() {
      if (!enabled) {
         enabled = true;
         List list = CollectionsKt.toList(secondaryEntries);
         secondaryEntries.clear();
         Iterable iterable = list;

         for (Object item : iterable) {
            Function0 action = (Function0)item;
            action.invoke();
         }

         texels.updateStatePrimary();
         this.getTransientItem().updateState();
         this.getDynamicTransforms().processItems(entries, ComposeRenderCoordinator.INSTANCE.getItems());
      }
   }

   public final void processTargetPrimary() {
      ComposeRenderCoordinator.INSTANCE.resetState();
      this.getDynamicTransforms().resetState();
   }

   public final GpuSampler getGpuSampler() {
      return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
   }

   public final QuadBatchBuffer getVertexBatchAlt() {
      return vertexBatch;
   }

   public final TextureSetup resolveTextureSetup(TextureBindingContent textureBindingContent, GpuTextureView gpuTextureView) {
      Map map = entryMap;
      Pair pair = TuplesKt.to(textureBindingContent, gpuTextureView);
      Object obj = map.get(pair);
      Object item;
      if (obj == null) {
         item = textureBindingContent;
         if (textureBindingContent == null) {
            item = new TextureBindingContent(INSTANCE.getTransientItem().getGpuTextureHolder().getTextureView(), INSTANCE.getGpuSamplerPrimary());
         }

         TextureBindingContent textureBindingContent2 = (TextureBindingContent)item;
         GpuTextureView view = textureBindingContent2.getView();
         GpuTextureView textureView = texels.getTextureView();
         GpuTextureView gpuTextureView2 = gpuTextureView;
         if (gpuTextureView == null) {
            gpuTextureView2 = INSTANCE.getGpuTextureView();
         }

         item = new TextureSetup(view, textureView, gpuTextureView2, textureBindingContent2.getSampler(), INSTANCE.getGpuSampler(), INSTANCE.getGpuSampler());
         TextureSetup textureSetup = ((TextureSetup)(item));
         map.put(pair, textureSetup);
         item = textureSetup;
      } else {
         item = (TextureSetup)obj;
      }

      return ((TextureSetup)(item));
   }

   public final long getTimestamp() {
      return timestamp;
   }

   public final GpuSampler getGpuSamplerPrimary() {
      return RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
   }

   public final ComposePrimitiveBuffer getTexels() {
      return texels;
   }

   public final ComposeLayerRenderer getDynamicTransforms() {
      Lazy lazy = primaryLazyValue;
      return (ComposeLayerRenderer)lazy.getValue();
   }

   private GpuTextureView getGpuTextureView() {
      Lazy lazy = secondaryLazyValue;
      return (GpuTextureView)lazy.getValue();
   }

   public static final TextureAtlasAllocator createNebulaUI() {
      return new TextureAtlasAllocator("Nebula UI atlas");
   }

   public final void registerActionCallback(Function0 action) {
      secondaryEntries.add(action);
   }

   public final List resolveItems(int idx) {
      List list = entries.subList(idx, entries.size());
      ArrayList list2 = new ArrayList(list);
      list.clear();
      return list2;
   }

   public static final ComposeLayerRenderer createDynamicTransforms() {
      return new ComposeLayerRenderer();
   }

   public final void processTargetSecondary() {
      int idx = ((int)(primaryTimestamp++));
   }

   public final void registerOffscreenBuffer(ComposeOffscreenBuffer composeOffscreenBuffer) {
      entries.add(composeOffscreenBuffer);
   }

   public final void processTargetAlternate() {
      int idx = ((int)(timestamp++));
      idx = ((int)(primaryTimestamp++));
      texels.updateState();
      vertexBatch.reset();
      entries.clear();
      count = 0;
      entryMap.clear();
      enabled = false;
      this.getTransientItem().applyTimestamp(timestamp);
   }
}
