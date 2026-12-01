package zip.nebula.client.ui.render.world;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.ui.shader.UiBlurShader;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.render.gpu.ComposeGpuLayer;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.gpu.ComposeOffscreenBuffer;
import zip.nebula.client.ui.render.gpu.GpuTextureResource;
public final class ComposeRenderCoordinator {
   public static final ComposeRenderCoordinator INSTANCE = new ComposeRenderCoordinator();
   public static final ArrayList entries = new ArrayList();
   public static final ArrayList primaryEntries = new ArrayList();
   public static int count;
   public static int primaryCount;
   public static boolean enabled;

   public final void registerCount(int idx, GpuTextureView gpuTextureView, List list) {
      primaryEntries.add(new ComposeRenderCoordinator.DrawCommand(idx, gpuTextureView, list));
   }

   public static final int getCount() {
      return count;
   }

   public static final Unit resolveComposeRenderCoordinator(ComposeRenderCoordinator composeRenderCoordinator) {
      composeRenderCoordinator.renderTarget();
      return Unit.INSTANCE;
   }

   public final void applyCount(int idx) {
      Iterable iterable = entries;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         ComposeRenderCoordinator.StateData stateData = (ComposeRenderCoordinator.StateData)item;
         if (stateData.getCount() == idx && !stateData.isEnabled()) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Iterable iterable2 = primaryEntries;
      Collection list3 = new ArrayList();

      for (Object item2 : iterable2) {
         ComposeRenderCoordinator.DrawCommand drawCommand = (ComposeRenderCoordinator.DrawCommand)item2;
         if (drawCommand.getCount() == idx && !drawCommand.isEnabled()) {
            list3.add(item2);
         }
      }

      List list4 = (List)list3;
      ComposeLayerRenderer dynamicTransforms = ComposeGpuResources.INSTANCE.getDynamicTransforms();
      Iterable iterable3 = list2;
      ComposeLayerRenderer composeLayerRenderer = dynamicTransforms;
      Collection list5 = new ArrayList();

      for (Object item3 : iterable3) {
         ComposeRenderCoordinator.StateData stateData2 = (ComposeRenderCoordinator.StateData)item3;
         Iterable entries2 = stateData2.getEntries();
         CollectionsKt.addAll(list5, entries2);
      }

      Collection collection = (List)list5;
      Iterable iterable4 = list4;
      Collection collection2 = collection;
      Collection list6 = new ArrayList();

      for (Object item4 : iterable4) {
         ComposeRenderCoordinator.DrawCommand drawCommand2 = (ComposeRenderCoordinator.DrawCommand)item4;
         Iterable items = drawCommand2.getItems();
         CollectionsKt.addAll(list6, items);
      }

      List list7 = (List)list6;
      composeLayerRenderer.renderItems(CollectionsKt.plus(collection2, list7));
      Iterable iterable5 = list2;

      for (Object item5 : iterable5) {
         ComposeRenderCoordinator.StateData stateData3 = (ComposeRenderCoordinator.StateData)item5;
         stateData3.setEnabled(true);
      }

      Iterable iterable6 = list4;

      for (Object item6 : iterable6) {
         ComposeRenderCoordinator.DrawCommand drawCommand3 = (ComposeRenderCoordinator.DrawCommand)item6;
         drawCommand3.setEnabled(true);
      }
   }

   public final boolean isState() {
      Iterable iterable = entries;
      boolean matched;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         matched = false;
      } else {
         label72: {
            for (Object item : iterable) {
               ComposeRenderCoordinator.StateData stateData = (ComposeRenderCoordinator.StateData)item;
               if (!stateData.isEnabled()) {
                  matched = true;
                  break label72;
               }
            }

            matched = false;
         }
      }

      if (!matched) {
         iterable = primaryEntries;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            label73: {
               for (Object item2 : iterable) {
                  ComposeRenderCoordinator.DrawCommand drawCommand = (ComposeRenderCoordinator.DrawCommand)item2;
                  if (!drawCommand.isEnabled()) {
                     matched = true;
                     break label73;
                  }
               }

               matched = false;
            }
         }

         if (!matched) {
            return false;
         }
      }

      return true;
   }

   public final Integer resolveIndex(GpuTextureView gpuTextureView) {
      if (gpuTextureView == null) {
         return null;
      } else {
         Iterable iterable = entries;
         Iterator it = iterable.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item = it.next();
            ComposeRenderCoordinator.StateData stateData = (ComposeRenderCoordinator.StateData)item;
            if (!stateData.isEnabled() && stateData.getNestedState().getContext().getTextureView() == gpuTextureView) {
               obj = item;
               break;
            }
         }

         ComposeRenderCoordinator.StateData stateData2 = (ComposeRenderCoordinator.StateData)obj;
         if (stateData2 != null) {
            return stateData2.getCount();
         } else {
            iterable = primaryEntries;
            it = iterable.iterator();

            obj = null;
            while (it.hasNext()) {

               Object item2 = it.next();
               ComposeRenderCoordinator.DrawCommand drawCommand = (ComposeRenderCoordinator.DrawCommand)item2;
               if (!drawCommand.isEnabled() && drawCommand.getGpuTextureView() == gpuTextureView) {
                  obj = item2;
                  break;
               }
            }

            return (ComposeRenderCoordinator.DrawCommand)obj != null ? ((ComposeRenderCoordinator.DrawCommand)obj).getCount() : null;
         }
      }
   }

   private void renderTarget() {
      RenderTarget renderTarget = MinecraftAccessor.getInstance().gameRenderer.mainRenderTarget();
      GpuTextureView colorTextureView = renderTarget.getColorTextureView();

      for (ComposeRenderCoordinator.StateData stateData : ((Iterable<ComposeRenderCoordinator.StateData>)(entries))) {
         int[] countArray = stateData.getCountArray();
         if (colorTextureView != null && renderTarget.width == count && renderTarget.height == primaryCount && countArray[2] > countArray[0] && countArray[3] > countArray[1]) {
            ComposeRenderCoordinator.PrimaryDrawCommand primaryDrawCommand = new ComposeRenderCoordinator.PrimaryDrawCommand(colorTextureView);
            UiBlurShader.INSTANCE
               .resolveDataHolderForContext(
                  primaryDrawCommand,
                  count,
                  primaryCount,
                  stateData.getFactor(),
                  stateData.getFactor(),
                  false,
                  countArray,
                  stateData.getNestedState().getContext(),
                  true,
                  ((kotlin.jvm.functions.Function1) composeOffscreenBuffer -> ComposeRenderCoordinator.resolveTarget(stateData, (ComposeOffscreenBuffer) composeOffscreenBuffer))
               );
         } else {
            stateData.setEnabled(true);
         }
      }
   }

   public static final int getPrimaryCount() {
      return primaryCount;
   }

   public final List getItems() {
      Iterable iterable = entries;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         ComposeRenderCoordinator.StateData stateData = (ComposeRenderCoordinator.StateData)item;
         Iterable entries2 = stateData.getEntries();
         CollectionsKt.addAll(list, entries2);
      }

      Collection collection = (List)list;
      iterable = primaryEntries;
      Collection collection2 = collection;
      list = new ArrayList();

      for (Object item2 : iterable) {
         ComposeRenderCoordinator.DrawCommand drawCommand = (ComposeRenderCoordinator.DrawCommand)item2;
         Iterable items = drawCommand.getItems();
         CollectionsKt.addAll(list, items);
      }

      return CollectionsKt.plus(collection2, (List)list);
   }

   public final UiBlurShader.DataHolder resolveCount(int idx, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5) {
      Iterable iterable = entries;
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         ComposeRenderCoordinator.StateData stateData = (ComposeRenderCoordinator.StateData)item;
         if (stateData.getCount() == idx && stateData.getFactor() == floatVal) {
            obj = item;
            break;
         }
      }

      obj = (ComposeRenderCoordinator.StateData)obj;
      if ((ComposeRenderCoordinator.StateData)obj == null) {
         RenderTarget renderTarget = MinecraftAccessor.getInstance().gameRenderer.mainRenderTarget();
         count = renderTarget.width;
         primaryCount = renderTarget.height;
         Pair pair = UiBlurShader.INSTANCE.resolvePairForCount(count, primaryCount, floatVal, false);
         int index = ((Number)pair.component1()).intValue();
         int index2 = ((Number)pair.component2()).intValue();
         ComposeGpuLayer composeGpuLayer = ComposeGpuResources.INSTANCE.getDynamicTransforms().resolveNebulaComposeLayer(index, index2);
         if (!enabled) {
            enabled = true;
            ComposeGpuResources.INSTANCE.registerActionCallback(((kotlin.jvm.functions.Function0) () -> ComposeRenderCoordinator.resolveComposeRenderCoordinator(this)));
         }

         ComposeRenderCoordinator.StateData stateData2 = new ComposeRenderCoordinator.StateData(
            idx, floatVal, new UiBlurShader.DataHolder(composeGpuLayer, index, index2, UiBlurShader.INSTANCE.resolveCountForRatio(floatVal), 0)
         );
         entries.add(stateData2);
         obj = stateData2;
      }

      ComposeRenderCoordinator.StateData stateData3 = (ComposeRenderCoordinator.StateData)obj;
      int[] countArray = stateData3.getCountArray();
      countArray[0] = Math.min(countArray[0], Math.max(0, (int)((float)Math.floor((double)floatVal2))));
      countArray[1] = Math.min(countArray[1], Math.max(0, (int)((float)Math.floor((double)floatVal3))));
      countArray[2] = Math.max(countArray[2], Math.min(count, (int)((float)Math.ceil((double)floatVal4))));
      countArray[3] = Math.max(countArray[3], Math.min(primaryCount, (int)((float)Math.ceil((double)floatVal5))));
      return stateData3.getNestedState();
   }

   public final void resetState() {
      entries.clear();
      primaryEntries.clear();
      enabled = false;
   }

   public static final Unit resolveTarget(ComposeRenderCoordinator.StateData stateData, ComposeOffscreenBuffer composeOffscreenBuffer) {
      stateData.getEntries().add(composeOffscreenBuffer);
      return Unit.INSTANCE;
   }

   public static final class DrawCommand {
      public final int count;
      public final GpuTextureView gpuTextureView;
      public final List items;
      public boolean enabled;

      public DrawCommand(int count2, GpuTextureView gpuTextureView2, List items2) {
         this.count = count2;
         this.gpuTextureView = gpuTextureView2;
         this.items = items2;
      }

      public final int getCount() {
         return this.count;
      }

      public final GpuTextureView getGpuTextureView() {
         return this.gpuTextureView;
      }

      public final List getItems() {
         return this.items;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }
   }

   public static final class StateData {
      public final int count;
      public final float factor;
      public final UiBlurShader.DataHolder nestedState;
      public final int[] countArray;
      public final ArrayList entries;
      public boolean enabled;

      public final int[] getCountArray() {
         return this.countArray;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final float getFactor() {
         return this.factor;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final ArrayList getEntries() {
         return this.entries;
      }

      public final int getCount() {
         return this.count;
      }

      public StateData(int count2, float factor2, UiBlurShader.DataHolder nestedState2) {
         this.count = count2;
         this.factor = factor2;
         this.nestedState = nestedState2;
         int[] idxs = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
         this.countArray = idxs;
         this.entries = new ArrayList();
      }

      public final UiBlurShader.DataHolder getNestedState() {
         return this.nestedState;
      }
   }

   public static final class PrimaryDrawCommand implements GpuTextureResource {
      public final GpuTextureView gpuTextureView;
      public final int count;
      public final int primaryCount;

      @Override
      public int getWidth() {
         return this.count;
      }

      @Override
      public GpuTextureView getTextureView() {
         return this.gpuTextureView;
      }

      @Override
      public int getHeight() {
         return this.primaryCount;
      }

      public PrimaryDrawCommand(GpuTextureView gpuTextureView2) {
         this.gpuTextureView = gpuTextureView2;
         this.count = ComposeRenderCoordinator.getCount();
         this.primaryCount = ComposeRenderCoordinator.getPrimaryCount();
      }
   }
}
