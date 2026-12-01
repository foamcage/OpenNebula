package zip.nebula.client.feature.visuals.overlay;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MeshView;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.ItemDisplayContext;
import zip.nebula.client.ui.render.world.EntityOutlineRenderer;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
public final class EntityOutlineCollector {
   public final EntityOutlineRenderer renderer;
   public final int outlineColor;
   public static final int STABLE_MASK = 8;

   public final void submitCustomGeometry(PoseStack poseStack, RenderType renderType, CustomGeometryRenderer customGeometryRenderer) {
      this.renderer.submitCustomGeometry(this.outlineColor, poseStack, renderType, customGeometryRenderer);
   }

   public final void submitItem(PoseStack poseStack, ItemDisplayContext itemDisplayContext, int idx, int index, int[] idxs, List list, FoilType foilType, MeshView meshView) {
      this.renderer.submitItemQuads(this.outlineColor, poseStack, idx, index, idxs, list, meshView);
   }

   public final void submitModelPart(ModelPart modelPart, PoseStack poseStack, RenderType renderType, int idx, int index, TextureAtlasSprite textureAtlasSprite, int offset) {
      this.renderer.submitModelPart(this.outlineColor, modelPart, poseStack, renderType, idx, index, textureAtlasSprite, offset);
   }

   public EntityOutlineCollector(EntityOutlineRenderer renderer2, int outlineColor2) {
      this.renderer = renderer2;
      this.outlineColor = outlineColor2;
   }

   public final void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState) {
      this.renderer.submitMovingBlock(this.outlineColor, poseStack, movingBlockRenderState);
   }

   public final void submitBakedQuads(PoseStack poseStack, RenderType renderType, List list, int[] idxs, int idx, int index) {
      this.renderer.submitBlockModelParts(this.outlineColor, poseStack, renderType, list, idxs, idx, index);
   }

   public final void submitMesh(PoseStack poseStack, Function function, List list, MeshView meshView, int[] idxs, int idx, int index) {
      this.renderer.submitLayeredBlockParts(this.outlineColor, poseStack, function, list, meshView, idxs, idx, index);
   }

   public static void submitItemDefault(
      EntityOutlineCollector entityOutlineCollector,
      PoseStack poseStack,
      ItemDisplayContext itemDisplayContext,
      int idx,
      int index,
      int[] idxs,
      List list,
      FoilType foilType,
      MeshView meshView,
      int offset,
      Object obj
   ) {
      if ((offset & 128) != 0) {
         meshView = null;
      }

      entityOutlineCollector.submitItem(poseStack, itemDisplayContext, idx, index, idxs, list, foilType, meshView);
   }

   public final void submitModel(Model model, Object obj, PoseStack poseStack, RenderType renderType, int idx, int index, int offset, TextureAtlasSprite textureAtlasSprite) {
      this.renderer.submitModel(this.outlineColor, model, obj, poseStack, renderType, idx, index, offset, textureAtlasSprite);
   }
}
