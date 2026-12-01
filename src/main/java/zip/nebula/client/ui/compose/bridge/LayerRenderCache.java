package zip.nebula.client.ui.compose.bridge;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.ui.ComposePlatformInit;
import zip.nebula.client.ui.image.NebulaComposeImage;
import zip.nebula.client.ui.image.TextureAtlasAllocator;
import zip.nebula.client.ui.render.world.AtlasTileUpload;
import zip.nebula.client.ui.render.world.BatchRenderAccumulator;
import zip.nebula.client.ui.render.canvas.CanvasDisplayList;
import zip.nebula.client.ui.render.canvas.CanvasTransformState;
import zip.nebula.client.ui.render.world.ComposeBlurCommand;
import zip.nebula.client.ui.render.canvas.ComposeClipMask;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.world.GuiGraphicsComposeSink;
import zip.nebula.client.ui.render.world.NebulaGraphicsLayer;
import zip.nebula.client.ui.render.world.QuadBatchSnapshot;
import zip.nebula.client.ui.render.canvas.RoundedRectClipBounds;
import zip.nebula.client.ui.compose.runtime.ComposePrimitiveBuffer;
import zip.nebula.client.ui.compose.runtime.NebulaGraphicsContext;
public final class LayerRenderCache {
   public static final LayerRenderCache INSTANCE = new LayerRenderCache();
   public static boolean cacheEnabled = true;
   public static final ArrayList RECORDING_STACK = new ArrayList();

   private void replayCachedEntry(LayerRenderCache.CachedLayerEntry cachedLayerEntry, CanvasTransformState canvasTransformState, TextureAtlasAllocator textureAtlasAllocator) {
      int idx = ComposeGpuResources.INSTANCE.getTexels().resolveCountForRatioArray(cachedLayerEntry.getTexelSlice());
      BatchRenderAccumulator currentClip = canvasTransformState.getCurrentClip();
      int index = idx - cachedLayerEntry.getOriginalTexelOffset();
      int index2 = 0;
      int index3 = 0;

      for (int i = cachedLayerEntry.getDrawCommands().length; index3 < i; index3++) {
         int index4 = cachedLayerEntry.getCommandQuadOffsets()[index3];
         currentClip.appendVertices(cachedLayerEntry.getQuadSlice(), index, index2, index4);
         index2 = index4;
         this.submitDrawCommand(currentClip, cachedLayerEntry.getDrawCommands()[index3]);
      }

      BatchRenderAccumulator.addDefault(currentClip, cachedLayerEntry.getQuadSlice(), index, index2, 0, 8, null);

      for (TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder : ((Iterable<TextureAtlasAllocator.GpuTextureHolder>)(cachedLayerEntry.getDependencies().getTransientMasks()))) {
         textureAtlasAllocator.applyGpuTextureHolderPrimary(gpuTextureHolder);
      }

      cachedLayerEntry.setReplayed(true);
   }

   public static final float[] accessCaptureLighting(LayerRenderCache layerRenderCache) {
      return layerRenderCache.captureLightingParams();
   }

   public final void drawOrReplayLayer(NebulaGraphicsLayer nebulaGraphicsLayer, CanvasDisplayList canvasDisplayList, CanvasTransformState canvasTransformState, Function0 action) {
      LayerRenderCache.RecordingFrame recordingFrame = (LayerRenderCache.RecordingFrame)CollectionsKt.lastOrNull(RECORDING_STACK);
      if (recordingFrame != null) {
         LayerRenderCache.DependencyTracker dependencies = recordingFrame.getDependencies();
         if (dependencies != null) {
            LayerRenderCache.DependencyTracker dependencyTracker = dependencies;
            dependencyTracker.getChildLayers().add(nebulaGraphicsLayer);
            dependencyTracker.getChildLayerVersions().add(nebulaGraphicsLayer.getCounter());
         }
      }

      if (!cacheEnabled) {
         action.invoke();
      } else {
         TextureAtlasAllocator transientItem = ComposeGpuResources.INSTANCE.getTransientItem();
         LayerRenderCache.CachedLayerEntry componentAlt = nebulaGraphicsLayer.getComponentAlt();
         if (componentAlt != null
            && componentAlt.getRecordedContent() == canvasDisplayList
            && componentAlt.getTransientGeneration() == transientItem.getTickCounter()
            && componentAlt.getStateSnapshot().matchesCanvasState(canvasTransformState)
            && componentAlt.getDependencies().areDependenciesValid()) {
            this.replayCachedEntry(componentAlt, canvasTransformState, transientItem);
            if (recordingFrame != null) {
               LayerRenderCache.DependencyTracker dependencies2 = recordingFrame.getDependencies();
               if (dependencies2 != null) {
                  dependencies2.mergeFrom(componentAlt.getDependencies());
               }
            }
         } else {
            nebulaGraphicsLayer.setComponent(null);
            LayerRenderCache.CacheProbeState activeComponent = nebulaGraphicsLayer.getActiveComponent();
            if (activeComponent != null && activeComponent.getRecordedContent() == canvasDisplayList && activeComponent.getStateSnapshot().matchesCanvasState(canvasTransformState)) {
               if (componentAlt != null && !componentAlt.isReplayed()) {
                  int missStreak = activeComponent.getMissStreak();
                  activeComponent.setMissStreak(missStreak + 1);
               } else if (componentAlt != null) {
                  activeComponent.setMissStreak(0);
               }

               if (activeComponent.getMissStreak() >= 3 && ComposeGpuResources.INSTANCE.getTimestamp() % (long)60 != 0L) {
                  action.invoke();
               } else {
                  this.recordLayerEntry(nebulaGraphicsLayer, canvasDisplayList, canvasTransformState, transientItem, action);
               }
            } else {
               nebulaGraphicsLayer.setActiveComponent(new LayerRenderCache.CacheProbeState(canvasDisplayList, new LayerRenderCache.RenderStateSnapshot(canvasTransformState)));
               action.invoke();
            }
         }
      }
   }

   public final void recordLightingDependency() {
      LayerRenderCache.RecordingFrame recordingFrame = (LayerRenderCache.RecordingFrame)CollectionsKt.lastOrNull(RECORDING_STACK);
      if (recordingFrame != null) {
         LayerRenderCache.DependencyTracker dependencies = recordingFrame.getDependencies();
         if (dependencies != null) {
            LayerRenderCache.DependencyTracker dependencyTracker = dependencies;
            if (dependencyTracker.getLightingSnapshot() == null) {
               dependencyTracker.setLightingSnapshot(this.captureLightingParams());
            }

            return;
         }
      }
   }

   private void recordLayerEntry(NebulaGraphicsLayer nebulaGraphicsLayer, CanvasDisplayList canvasDisplayList, CanvasTransformState canvasTransformState, TextureAtlasAllocator textureAtlasAllocator, Function0 action) {
      BatchRenderAccumulator currentClip = canvasTransformState.getCurrentClip();
      ComposePrimitiveBuffer texels = ComposeGpuResources.INSTANCE.getTexels();
      LayerRenderCache.RecordingFrame recordingFrame = new LayerRenderCache.RecordingFrame(currentClip, texels.getCount(), currentClip.acquireVertexBuffer().getQuadCount(), textureAtlasAllocator.getTickCounter());
      LayerRenderCache.RecordingFrame recordingFrame2 = (LayerRenderCache.RecordingFrame)CollectionsKt.lastOrNull(RECORDING_STACK);
      LayerRenderCache.RenderStateSnapshot renderStateSnapshot = new LayerRenderCache.RenderStateSnapshot(canvasTransformState);
      RECORDING_STACK.add(recordingFrame);
      ComposeGpuResources.INSTANCE.processTargetSecondary();
      textureAtlasAllocator.setItemSet(recordingFrame.getDependencies().getTransientMasks());

      try {
         action.invoke();
      } finally {
         HashSet set;
         label79: {
            RECORDING_STACK.remove(CollectionsKt.getLastIndex(RECORDING_STACK));
            ComposeGpuResources.INSTANCE.processTargetSecondary();
            if (recordingFrame2 != null) {
               LayerRenderCache.DependencyTracker dependencies = recordingFrame2.getDependencies();
               if (dependencies != null) {
                  set = dependencies.getTransientMasks();
                  break label79;
               }
            }

            set = null;
         }

         textureAtlasAllocator.setItemSet(set);
      }

      LayerRenderCache.DependencyTracker dependencies2 = recordingFrame.getDependencies();
      if (recordingFrame2 != null) {
         LayerRenderCache.DependencyTracker dependencies3 = recordingFrame2.getDependencies();
         if (dependencies3 != null) {
            dependencies3.mergeFrom(dependencies2);
         }
      }

      if (!dependencies2.isInvalidated() && canvasTransformState.getCurrentClip() == currentClip && textureAtlasAllocator.getTickCounter() == recordingFrame.getTransientGeneration()) {
         Iterable transientMasks = dependencies2.getTransientMasks();
         boolean matched;
         if (transientMasks instanceof Collection && ((Collection)transientMasks).isEmpty()) {
            matched = false;
         } else {
            Iterator it = transientMasks.iterator();

            matched = false;
            while (it.hasNext()) {

               Object obj = it.next();
               TextureAtlasAllocator.GpuTextureHolder gpuTextureHolder = (TextureAtlasAllocator.GpuTextureHolder)obj;
               if (gpuTextureHolder.isEnabledPrimary()) {
                  matched = true;
                  break;
               }
            }
         }

         if (!matched) {
            float[] floatVals = texels.resolveRatioArrayForCount(recordingFrame.getStartTexelOffset(), texels.getCount());
            int startTexelOffset = recordingFrame.getStartTexelOffset();
            QuadBatchSnapshot quadBatchSnapshot = currentClip.acquireVertexBuffer().snapshotRange(recordingFrame.getStartQuadIndex(), currentClip.acquireVertexBuffer().getQuadCount());
            int[] idxs = CollectionsKt.toIntArray(recordingFrame.getCommandQuadOffsets());
            Collection drawCommands = recordingFrame.getDrawCommands();
            nebulaGraphicsLayer.setComponent(
               new LayerRenderCache.CachedLayerEntry(
                  canvasDisplayList, renderStateSnapshot, floatVals, startTexelOffset, quadBatchSnapshot, idxs, (ComposeBlurCommand[])drawCommands.toArray(new ComposeBlurCommand[0]), dependencies2, recordingFrame.getTransientGeneration()
               )
            );
            return;
         }
      }
   }

   public final void invalidateCurrentRecording() {
      LayerRenderCache.RecordingFrame recordingFrame = (LayerRenderCache.RecordingFrame)CollectionsKt.lastOrNull(RECORDING_STACK);
      if (recordingFrame != null) {
         LayerRenderCache.DependencyTracker dependencies = recordingFrame.getDependencies();
         if (dependencies != null) {
            dependencies.setInvalidated(true);
         }
      }
   }

   public final void recordImageDependency(NebulaComposeImage nebulaComposeImage) {
      LayerRenderCache.RecordingFrame recordingFrame = (LayerRenderCache.RecordingFrame)CollectionsKt.lastOrNull(RECORDING_STACK);
      if (recordingFrame != null) {
         LayerRenderCache.DependencyTracker dependencies = recordingFrame.getDependencies();
         if (dependencies != null) {
            LayerRenderCache.DependencyTracker dependencyTracker = dependencies;
            dependencyTracker.getReferencedImages().add(nebulaComposeImage);
            dependencyTracker.getImageVersions().add(nebulaComposeImage.getPrimaryCounter());
            return;
         }
      }
   }

   private float[] captureLightingParams() {
      NebulaGraphicsContext layerSurface = ComposePlatformInit.getLayerSurface();
      return new float[]{layerSurface.getLightCenterX(), layerSurface.getLightCenterY(), layerSurface.getLightCenterZ(), layerSurface.getLightRadius(), layerSurface.getAmbientShadowAlpha(), layerSurface.getSpotShadowAlpha()};
   }

   public final void submitDrawCommand(BatchRenderAccumulator batchRenderAccumulator, ComposeBlurCommand composeBlurCommand) {
      for (LayerRenderCache.RecordingFrame recordingFrame : ((Iterable<LayerRenderCache.RecordingFrame>)(RECORDING_STACK))) {
         if (recordingFrame.getDrawTarget() == batchRenderAccumulator) {
            recordingFrame.getCommandQuadOffsets().add(batchRenderAccumulator.acquireVertexBuffer().getQuadCount() - recordingFrame.getStartQuadIndex());
            recordingFrame.getDrawCommands().add(composeBlurCommand);
         }
      }

      batchRenderAccumulator.queueTextRun(composeBlurCommand);
   }

   public static final class DependencyTracker {
      public final ArrayList childLayers = new ArrayList();
      public final ArrayList childLayerVersions = new ArrayList();
      public final ArrayList referencedImages = new ArrayList();
      public final ArrayList imageVersions = new ArrayList();
      public final HashSet transientMasks = new HashSet();
      public float[] lightingSnapshot;
      public boolean invalidated;

      public final ArrayList getChildLayerVersions() {
         return this.childLayerVersions;
      }

      public final void setLightingSnapshot(float[] lightingSnapshot2) {
         this.lightingSnapshot = lightingSnapshot2;
      }

      public final ArrayList getChildLayers() {
         return this.childLayers;
      }

      public final ArrayList getReferencedImages() {
         return this.referencedImages;
      }

      public final float[] getLightingSnapshot() {
         return this.lightingSnapshot;
      }

      public final void mergeFrom(LayerRenderCache.DependencyTracker dependencyTracker) {
         CollectionsKt.addAll(this.childLayers, dependencyTracker.childLayers);
         CollectionsKt.addAll(this.childLayerVersions, dependencyTracker.childLayerVersions);
         CollectionsKt.addAll(this.referencedImages, dependencyTracker.referencedImages);
         CollectionsKt.addAll(this.imageVersions, dependencyTracker.imageVersions);
         CollectionsKt.addAll(this.transientMasks, dependencyTracker.transientMasks);
         if (this.lightingSnapshot == null) {
            this.lightingSnapshot = dependencyTracker.lightingSnapshot;
         }

         if (dependencyTracker.invalidated) {
            this.invalidated = true;
         }
      }

      public final HashSet getTransientMasks() {
         return this.transientMasks;
      }

      public final ArrayList getImageVersions() {
         return this.imageVersions;
      }

      public final boolean isInvalidated() {
         return this.invalidated;
      }

      public final void setInvalidated(boolean invalidated2) {
         this.invalidated = invalidated2;
      }

      public final boolean areDependenciesValid() {
         int idx = 0;
         int count = this.childLayers.size();

         for (; ; idx++) {
            if (idx >= count) {
               idx = 0;
               count = this.referencedImages.size();

               for (; ; idx++) {
                  if (idx >= count) {
                     if (this.lightingSnapshot == null) {
                        return true;
                     }

                     float[] lightingSnapshot2 = this.lightingSnapshot;
                     return Arrays.equals(lightingSnapshot2, LayerRenderCache.accessCaptureLighting(LayerRenderCache.INSTANCE));
                  }

                  int primaryCounter = ((NebulaComposeImage)this.referencedImages.get(idx)).getPrimaryCounter();
                  Integer intVal = (Integer)this.imageVersions.get(idx);
                  if (intVal == null) {
                     break;
                  }

                  if (primaryCounter != intVal) {
                     break;
                  }

                  }

               return false;
            }

            int counter = ((NebulaGraphicsLayer)this.childLayers.get(idx)).getCounter();
            Integer intVal2 = (Integer)this.childLayerVersions.get(idx);
            if (intVal2 == null) {
               break;
            }

            if (counter != intVal2) {
               break;
            }

            }

         return false;
      }
   }

   public static final class CacheProbeState {
      public final CanvasDisplayList recordedContent;
      public final LayerRenderCache.RenderStateSnapshot stateSnapshot;
      public int missStreak;

      public final LayerRenderCache.RenderStateSnapshot getStateSnapshot() {
         return this.stateSnapshot;
      }

      public final void setMissStreak(int missStreak2) {
         this.missStreak = missStreak2;
      }

      public final CanvasDisplayList getRecordedContent() {
         return this.recordedContent;
      }

      public CacheProbeState(CanvasDisplayList recordedContent2, LayerRenderCache.RenderStateSnapshot stateSnapshot2) {
         this.recordedContent = recordedContent2;
         this.stateSnapshot = stateSnapshot2;
      }

      public final int getMissStreak() {
         return this.missStreak;
      }
   }

   public static final class RenderStateSnapshot {
      public final float[] transformMatrix;
      public final ComposeClipMask clipState;
      public final float alpha;
      public final float targetScale;
      public final boolean offscreenTarget;
      public final int originX;
      public final int originY;
      public final float[] screenMatrix;

      private boolean roundedClipsEqual(RoundedRectClipBounds roundedRectClipBounds, RoundedRectClipBounds roundedRectClipBounds2) {
         if (roundedRectClipBounds == roundedRectClipBounds2) {
            return true;
         } else {
            return (roundedRectClipBounds != null && roundedRectClipBounds2 != null) && (roundedRectClipBounds.getLeft() == roundedRectClipBounds2.getLeft()
                  && roundedRectClipBounds.getTop() == roundedRectClipBounds2.getTop()
                  && roundedRectClipBounds.getRight() == roundedRectClipBounds2.getRight()
                  && roundedRectClipBounds.getBottom() == roundedRectClipBounds2.getBottom()
                  && Arrays.equals(roundedRectClipBounds.getCornerRadiiX(), roundedRectClipBounds2.getCornerRadiiX())
                  && Arrays.equals(roundedRectClipBounds.getCornerRadiiY(), roundedRectClipBounds2.getCornerRadiiY()));
         }
      }

      public final boolean matchesCanvasState(CanvasTransformState canvasTransformState) {
         return this.alpha == canvasTransformState.getAlpha()
            && this.targetScale == canvasTransformState.getCurrentClip().getScaleFactor()
            && this.offscreenTarget == (canvasTransformState.getCurrentClip() instanceof GuiGraphicsComposeSink)
            && this.originX == canvasTransformState.getSavedClipDepth()
            && this.originY == canvasTransformState.getSavedLayerDepth()
            && Arrays.equals(this.transformMatrix, canvasTransformState.getMatrix())
            && Arrays.equals(this.screenMatrix, canvasTransformState.getInitialMatrix())
            && this.clipStatesEqual(this.clipState, canvasTransformState.getScissorBounds());
      }

      public RenderStateSnapshot(CanvasTransformState canvasTransformState) {
         float[] matrix = canvasTransformState.getMatrix();
         this.transformMatrix = Arrays.copyOf(matrix, matrix.length);
         this.clipState = canvasTransformState.getScissorBounds();
         this.alpha = canvasTransformState.getAlpha();
         this.targetScale = canvasTransformState.getCurrentClip().getScaleFactor();
         this.offscreenTarget = canvasTransformState.getCurrentClip() instanceof GuiGraphicsComposeSink;
         this.originX = canvasTransformState.getSavedClipDepth();
         this.originY = canvasTransformState.getSavedLayerDepth();
         matrix = canvasTransformState.getInitialMatrix();
         this.screenMatrix = Arrays.copyOf(matrix, matrix.length);
      }

      private boolean pathClipsEqual(AtlasTileUpload atlasTileUpload, AtlasTileUpload atlasTileUpload2) {
         if (atlasTileUpload == atlasTileUpload2) {
            return true;
         } else {
            return (atlasTileUpload != null && atlasTileUpload2 != null) && (Objects.equals(atlasTileUpload.getPayload(), atlasTileUpload2.getPayload())
                  && atlasTileUpload.getCountAlt() == atlasTileUpload2.getCountAlt()
                  && atlasTileUpload.getPrimaryCount() == atlasTileUpload2.getPrimaryCount()
                  && atlasTileUpload.isEnabled() == atlasTileUpload2.isEnabled()
                  && atlasTileUpload.isPrimaryEnabled() == atlasTileUpload2.isPrimaryEnabled());
         }
      }

      private boolean clipStatesEqual(ComposeClipMask composeClipMask, ComposeClipMask composeClipMask2) {
         return (composeClipMask == composeClipMask2) || (composeClipMask.getFactor() == composeClipMask2.getFactor()
               && composeClipMask.getPrimaryFactor() == composeClipMask2.getPrimaryFactor()
               && composeClipMask.getSecondaryFactor() == composeClipMask2.getSecondaryFactor()
               && composeClipMask.getAlternateFactor() == composeClipMask2.getAlternateFactor()
               && this.roundedClipsEqual(composeClipMask.getClipLayer(), composeClipMask2.getClipLayer())
               && this.roundedClipsEqual(composeClipMask.getPrimaryClipLayer(), composeClipMask2.getPrimaryClipLayer())
               && this.pathClipsEqual(composeClipMask.getAtlasUpload(), composeClipMask2.getAtlasUpload()));
      }
   }

   public static final class RecordingFrame {
      public final BatchRenderAccumulator drawTarget;
      public final int startTexelOffset;
      public final int startQuadIndex;
      public final int transientGeneration;
      public final LayerRenderCache.DependencyTracker dependencies;
      public final ArrayList commandQuadOffsets;
      public final ArrayList drawCommands;

      public final ArrayList getDrawCommands() {
         return this.drawCommands;
      }

      public final int getTransientGeneration() {
         return this.transientGeneration;
      }

      public final LayerRenderCache.DependencyTracker getDependencies() {
         return this.dependencies;
      }

      public final int getStartTexelOffset() {
         return this.startTexelOffset;
      }

      public RecordingFrame(BatchRenderAccumulator drawTarget2, int startTexelOffset2, int startQuadIndex2, int transientGeneration2) {
         this.drawTarget = drawTarget2;
         this.startTexelOffset = startTexelOffset2;
         this.startQuadIndex = startQuadIndex2;
         this.transientGeneration = transientGeneration2;
         this.dependencies = new LayerRenderCache.DependencyTracker();
         this.commandQuadOffsets = new ArrayList();
         this.drawCommands = new ArrayList();
      }

      public final ArrayList getCommandQuadOffsets() {
         return this.commandQuadOffsets;
      }

      public final BatchRenderAccumulator getDrawTarget() {
         return this.drawTarget;
      }

      public final int getStartQuadIndex() {
         return this.startQuadIndex;
      }
   }

   public static final class CachedLayerEntry {
      public final CanvasDisplayList recordedContent;
      public final LayerRenderCache.RenderStateSnapshot stateSnapshot;
      public final float[] texelSlice;
      public final int originalTexelOffset;
      public final QuadBatchSnapshot quadSlice;
      public final int[] commandQuadOffsets;
      public final ComposeBlurCommand[] drawCommands;
      public final LayerRenderCache.DependencyTracker dependencies;
      public final int transientGeneration;
      public boolean replayed;

      public final CanvasDisplayList getRecordedContent() {
         return this.recordedContent;
      }

      public final LayerRenderCache.DependencyTracker getDependencies() {
         return this.dependencies;
      }

      public final int getOriginalTexelOffset() {
         return this.originalTexelOffset;
      }

      public final LayerRenderCache.RenderStateSnapshot getStateSnapshot() {
         return this.stateSnapshot;
      }

      public final QuadBatchSnapshot getQuadSlice() {
         return this.quadSlice;
      }

      public final float[] getTexelSlice() {
         return this.texelSlice;
      }

      public final ComposeBlurCommand[] getDrawCommands() {
         return this.drawCommands;
      }

      public CachedLayerEntry(
         CanvasDisplayList recordedContent2,
         LayerRenderCache.RenderStateSnapshot stateSnapshot2,
         float[] texelSlice2,
         int originalTexelOffset2,
         QuadBatchSnapshot quadSlice2,
         int[] commandQuadOffsets2,
         ComposeBlurCommand[] drawCommands2,
         LayerRenderCache.DependencyTracker dependencies2,
         int transientGeneration2
      ) {
         this.recordedContent = recordedContent2;
         this.stateSnapshot = stateSnapshot2;
         this.texelSlice = texelSlice2;
         this.originalTexelOffset = originalTexelOffset2;
         this.quadSlice = quadSlice2;
         this.commandQuadOffsets = commandQuadOffsets2;
         this.drawCommands = drawCommands2;
         this.dependencies = dependencies2;
         this.transientGeneration = transientGeneration2;
      }

      public final void setReplayed(boolean replayed2) {
         this.replayed = replayed2;
      }

      public final boolean isReplayed() {
         return this.replayed;
      }

      public final int[] getCommandQuadOffsets() {
         return this.commandQuadOffsets;
      }

      public final int getTransientGeneration() {
         return this.transientGeneration;
      }
   }
}
