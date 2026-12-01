package zip.nebula.client.ui.render.world;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MeshView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo;
import net.minecraft.core.Direction;
import zip.nebula.client.feature.visuals.overlay.EntityOutlineCollector;
import zip.nebula.client.ui.shader.EntityOutlineMaskTypes;
import zip.nebula.client.util.render.WorldGeometryBatch;
import zip.nebula.client.util.render.WorldRender3D;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.level.block.state.BlockState;
public final class EntityOutlineRenderer implements AutoCloseable {
   public final EntityOutlineRenderer.OutlineMaskBatch outlineMasks = new EntityOutlineRenderer.OutlineMaskBatch();
   public final QuadInstance quadInstance = new QuadInstance();
   public final List allFacesWithNull = CollectionsKt.plus(EntityOutlineRenderer.DirectionEntries.ENTRIES, CollectionsKt.listOf(null));

   public final EntityOutlineCollector createCollector(int idx) {
      return new EntityOutlineCollector(this, idx);
   }

   public final void beginFrame() {
      this.outlineMasks.processTarget();
   }

   public final void endFrame() {
      this.outlineMasks.processTargetPrimary();
   }

   @Override
   public void close() {
      this.outlineMasks.close();
   }

   public final void submitModel(int idx, Model model, Object obj, PoseStack poseStack, RenderType renderType, int index, int offset, int step, TextureAtlasSprite textureAtlasSprite) {
      VertexConsumer outlineConsumer = this.getOutlineConsumer(renderType, idx, textureAtlasSprite);
      model.setupAnim(obj);
      model.renderToBuffer(poseStack, outlineConsumer, index, offset, step);
   }

   public final void submitModelPart(int idx, ModelPart modelPart, PoseStack poseStack, RenderType renderType, int index, int offset, TextureAtlasSprite textureAtlasSprite, int step) {
      modelPart.render(poseStack, this.getOutlineConsumer(renderType, idx, textureAtlasSprite), index, offset, step);
   }

   public final void submitMovingBlock(int idx, PoseStack poseStack, MovingBlockRenderState movingBlockRenderState) {
      Minecraft instance = Minecraft.getInstance();
      OptionsRenderState optionsRenderState = instance.gameRenderer.gameRenderState().optionsRenderState;
      BlockState blockState = movingBlockRenderState.blockState;
      BlockStateModel blockStateModel = instance.getModelManager().getBlockStateModelSet().get(blockState);
      ModelBlockRenderer modelBlockRenderer = new ModelBlockRenderer(optionsRenderState.ambientOcclusion, false, instance.getBlockColors());
      BlockQuadOutput blockQuadOutput = (arg, floatVal, floatVal2, bakedQuad, quadInstance2) -> EntityOutlineRenderer.emitLayeredMovingQuad(this, idx, poseStack, arg, floatVal, floatVal2, bakedQuad, quadInstance2);
      BlockQuadOutput blockQuadOutput2 = (arg, floatVal3, floatVal4, bakedQuad2, quadInstance3) -> EntityOutlineRenderer.emitOpaqueMovingQuad(this, idx, poseStack, arg, floatVal3, floatVal4, bakedQuad2, quadInstance3);
      BlockQuadOutput blockQuadOutput3 = ModelBlockRenderer.forceOpaque(optionsRenderState.cutoutLeaves, blockState) ? blockQuadOutput2 : blockQuadOutput;
      modelBlockRenderer.tesselateBlock(blockQuadOutput3, 0.0F, 0.0F, 0.0F, movingBlockRenderState, movingBlockRenderState.blockPos, blockState, blockStateModel, blockState.getSeed(movingBlockRenderState.randomSeedPos));
   }

   public final void submitBlockModelParts(int idx, PoseStack poseStack, RenderType renderType, List list, int[] idxs, int index, int offset) {
      VertexConsumer outlineConsumerWithDefault = getOutlineConsumerWithDefault(this, renderType, idx, null, 4, null);
      this.quadInstance.setLightCoords(index);
      this.quadInstance.setOverlayCoords(offset);

      for (BlockStateModelPart blockStateModelPart : ((Iterable<BlockStateModelPart>)(list))) {
         for (Direction direction : ((Iterable<Direction>)(EntityOutlineRenderer.DirectionEntries.ENTRIES))) {
            for (BakedQuad getQuad : blockStateModelPart.getQuads(direction)) {
               this.putTintedQuad(poseStack.last(), getQuad, idxs, outlineConsumerWithDefault);
            }
         }

         for (BakedQuad getQuad2 : blockStateModelPart.getQuads(null)) {
            this.putTintedQuad(poseStack.last(), getQuad2, idxs, outlineConsumerWithDefault);
         }
      }
   }

   public final void submitLayeredBlockParts(int idx, PoseStack poseStack, Function function, List list, MeshView meshView, int[] idxs, int index, int offset) {
      this.quadInstance.setLightCoords(index);
      this.quadInstance.setOverlayCoords(offset);

      for (BlockStateModelPart blockStateModelPart : ((Iterable<BlockStateModelPart>)(list))) {
         for (Direction direction : ((Iterable<Direction>)(this.allFacesWithNull))) {
            for (BakedQuad getQuad : blockStateModelPart.getQuads(direction)) {
               VertexConsumer outlineConsumerWithDefault = getOutlineConsumerWithDefault(this, (RenderType)function.apply(getQuad.materialInfo().layer()), idx, null, 4, null);
               this.putTintedQuad(poseStack.last(), getQuad, idxs, outlineConsumerWithDefault);
            }
         }
      }

      if (meshView != null) {
         final kotlin.jvm.functions.Function1 captured1 = quadView -> EntityOutlineRenderer.bufferBlockMeshQuad(offset, poseStack, this, function, idx, (net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView) quadView);
         meshView.forEach(((java.util.function.Consumer) arg -> EntityOutlineRenderer.acceptBlockMeshQuad(captured1, arg)));
      }
   }

   public final void submitItemQuads(int idx, PoseStack poseStack, int offset, int step, int[] idxs, List list, MeshView meshView) {
      this.quadInstance.setLightCoords(offset);
      this.quadInstance.setOverlayCoords(step);

      for (BakedQuad bakedQuad : ((Iterable<BakedQuad>)(list))) {
         MaterialInfo materialInfo;
         QuadInstance quadInstance2;
         int index;
         label36: {
            materialInfo = bakedQuad.materialInfo();
            quadInstance2 = this.quadInstance;
            if (materialInfo.isTinted()) {
               int length = idxs.length;
               int index2 = materialInfo.tintIndex();
               if ((0 <= index2) && (index2 < length)) {
                  index = idxs[materialInfo.tintIndex()];
                  break label36;
               }
            }

            index = -1;
         }

         quadInstance2.setColor(index);
         getOutlineConsumerWithDefault(this, materialInfo.itemRenderType(), idx, null, 4, null).putBakedQuad(poseStack.last(), bakedQuad, this.quadInstance);
      }

      if (meshView != null) {
         final kotlin.jvm.functions.Function1 captured2 = quadView -> EntityOutlineRenderer.bufferItemMeshQuad(step, poseStack, this, idx, (net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView) quadView);
         meshView.forEach(((java.util.function.Consumer) arg -> EntityOutlineRenderer.acceptItemMeshQuad(captured2, arg)));
      }
   }

   public final void submitCustomGeometry(int idx, PoseStack poseStack, RenderType renderType, CustomGeometryRenderer customGeometryRenderer) {
      customGeometryRenderer.render(poseStack.last(), getOutlineConsumerWithDefault(this, renderType, idx, null, 4, null));
   }

   private void emitMovingBlockQuad(int idx, PoseStack poseStack, float floatVal, float floatVal2, float floatVal3, BakedQuad bakedQuad, QuadInstance quadInstance2, ChunkSectionLayer chunkSectionLayer) {
      RenderType renderType = switch (chunkSectionLayer) {
         case SOLID -> RenderTypes.solidMovingBlock();
         case CUTOUT -> RenderTypes.cutoutMovingBlock();
         case TRANSLUCENT -> RenderTypes.translucentMovingBlock();
         default -> throw new NoWhenBranchMatchedException();
      };
      poseStack.pushPose();
      poseStack.translate(floatVal, floatVal2, floatVal3);
      getOutlineConsumerWithDefault(this, renderType, idx, null, 4, null).putBakedQuad(poseStack.last(), bakedQuad, quadInstance2);
      poseStack.popPose();
   }

   private void putTintedQuad(Pose pose, BakedQuad bakedQuad, int[] idxs, VertexConsumer vertexConsumer) {
      int idx = bakedQuad.materialInfo().tintIndex();
      this.quadInstance.setColor(((0 <= idx) && (idx < idxs.length)) ? idxs[idx] : -1);
      vertexConsumer.putBakedQuad(pose, bakedQuad, this.quadInstance);
   }

   private VertexConsumer getOutlineConsumer(RenderType renderType, int idx, TextureAtlasSprite textureAtlasSprite) {
      EntityOutlineRenderer.RedChannelVertexConsumer redChannelVertexConsumer = new EntityOutlineRenderer.RedChannelVertexConsumer(this.outlineMasks.resolveVertexConsumer(renderType, idx), idx);
      if (textureAtlasSprite != null) {
         VertexConsumer vertexConsumer = textureAtlasSprite.wrap(redChannelVertexConsumer);
         if (vertexConsumer != null) {
            return vertexConsumer;
         }
      }

      return redChannelVertexConsumer;
   }

   public static VertexConsumer getOutlineConsumerWithDefault(EntityOutlineRenderer entityOutlineRenderer, RenderType renderType, int idx, TextureAtlasSprite textureAtlasSprite, int index, Object obj) {
      if ((index & 4) != 0) {
         textureAtlasSprite = null;
      }

      return entityOutlineRenderer.getOutlineConsumer(renderType, idx, textureAtlasSprite);
   }

   public static final void emitLayeredMovingQuad(
      EntityOutlineRenderer entityOutlineRenderer, int idx, PoseStack poseStack, float floatVal, float floatVal2, float floatVal3, BakedQuad bakedQuad, QuadInstance quadInstance2
   ) {
      entityOutlineRenderer.emitMovingBlockQuad(idx, poseStack, floatVal, floatVal2, floatVal3, bakedQuad, quadInstance2, bakedQuad.materialInfo().layer());
   }

   public static final void emitOpaqueMovingQuad(
      EntityOutlineRenderer entityOutlineRenderer, int idx, PoseStack poseStack, float floatVal, float floatVal2, float floatVal3, BakedQuad bakedQuad, QuadInstance quadInstance2
   ) {
      entityOutlineRenderer.emitMovingBlockQuad(idx, poseStack, floatVal, floatVal2, floatVal3, bakedQuad, quadInstance2, ChunkSectionLayer.SOLID);
   }

   public static final Unit bufferBlockMeshQuad(int idx, PoseStack poseStack, EntityOutlineRenderer entityOutlineRenderer, Function function, int index, QuadView quadView) {
      quadView.buffer(idx, poseStack.last(), getOutlineConsumerWithDefault(entityOutlineRenderer, (RenderType)function.apply(quadView.chunkLayer()), index, null, 4, null));
      return Unit.INSTANCE;
   }

   public static final void acceptBlockMeshQuad(Function1 callback, Object obj) {
      callback.invoke(obj);
   }

   public static final Unit bufferItemMeshQuad(int idx, PoseStack poseStack, EntityOutlineRenderer entityOutlineRenderer, int index, QuadView quadView) {
      quadView.buffer(idx, poseStack.last(), getOutlineConsumerWithDefault(entityOutlineRenderer, quadView.itemRenderType(), index, null, 4, null));
      return Unit.INSTANCE;
   }

   public static final void acceptItemMeshQuad(Function1 callback, Object obj) {
      callback.invoke(obj);
   }

   

   public static final class DirectionEntries {
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(Direction.values());
   }

   public final static class RedChannelVertexConsumer implements VertexConsumer {
      public final VertexConsumer delegate;
      public final int redChannel;

      public RedChannelVertexConsumer(VertexConsumer delegate2, int redChannel2) {
         this.delegate = delegate2;
         this.redChannel = redChannel2;
      }

      @Override
      public VertexConsumer addVertex(float floatVal, float floatVal2, float floatVal3) {
         this.delegate.addVertex(floatVal, floatVal2, floatVal3);
         this.delegate.setColor(this.redChannel, 0, 0, 255);
         return this;
      }

      @Override
      public VertexConsumer setColor(int idx, int index, int offset, int step) {
         this.delegate.setColor(this.redChannel, 0, 0, 255);
         return this;
      }

      @Override
      public VertexConsumer setColor(int idx) {
         this.delegate.setColor(this.redChannel, 0, 0, 255);
         return this;
      }

      @Override
      public VertexConsumer setUv(float floatVal, float floatVal2) {
         this.delegate.setUv(floatVal, floatVal2);
         return this;
      }

      @Override
      public VertexConsumer setUv1(int idx, int index) {
         this.delegate.setUv1(idx, index);
         return this;
      }

      @Override
      public VertexConsumer setUv2(int idx, int index) {
         this.delegate.setUv2(idx, index);
         return this;
      }

      @Override
      public VertexConsumer setNormal(float floatVal, float floatVal2, float floatVal3) {
         this.delegate.setNormal(floatVal, floatVal2, floatVal3);
         return this;
      }

      @Override
      public VertexConsumer setLineWidth(float floatVal) {
         this.delegate.setLineWidth(floatVal);
         return this;
      }
   }

   public final static class OutlineMaskBatch implements AutoCloseable {
      public final WorldGeometryBatch clientClass = new WorldGeometryBatch("Nebula entity outline masks");
      public final Map lookupMap = new LinkedHashMap();

      public final VertexConsumer resolveVertexConsumer(RenderType renderType, int idx) {
         EntityOutlineMaskRenderTypeKey entityOutlineMaskRenderTypeKey = EntityOutlineMaskTypes.INSTANCE.formatRenderType(renderType, idx);
         Map lookupMap2 = this.lookupMap;
         Object obj = lookupMap2.get(entityOutlineMaskRenderTypeKey);
         Object item;
         if (obj == null) {
            RenderType renderType2 = EntityOutlineMaskTypes.INSTANCE.resolveRenderType(renderType, entityOutlineMaskRenderTypeKey);
            lookupMap2.put(entityOutlineMaskRenderTypeKey, renderType2);
            item = renderType2;
         } else {
            item = obj;
         }

         RenderType renderType3 = (RenderType)item;
         return this.clientClass.resolveCannotAppend(renderType3);
      }

      public final void processTarget() {
         WorldGeometryBatch.invokeWithDefaults(this.clientClass, null, 1, null);
      }

      public final void processTargetPrimary() {
         this.clientClass.resetState();
      }

      @Override
      public void close() {
         this.clientClass.close();
         this.lookupMap.clear();
      }
   }
}
