package zip.nebula.client.ui.render.world;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MeshView;
import net.minecraft.client.gui.Font.DisplayMode;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector.CustomGeometryRenderer;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState.LeashState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives.Group;
import net.minecraft.client.renderer.item.ItemStackRenderState.FoilType;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;
import zip.nebula.client.feature.visuals.overlay.EntityOutlineCollector;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
public final class InterceptingNodeCollector implements OrderedSubmitNodeCollector {
   public final OrderedSubmitNodeCollector delegate;
   public final EntityOutlineCollector renderOverride;

   public InterceptingNodeCollector(OrderedSubmitNodeCollector delegate2, EntityOutlineCollector renderOverride2) {
      this.delegate = delegate2;
      this.renderOverride = renderOverride2;
   }

   @Override
   public void submitModel(Model model, Object obj, PoseStack poseStack, RenderType renderType, int idx, int index, int offset, CrumblingOverlay crumblingOverlay) {
      this.submitModel(model, obj, poseStack, renderType, idx, index, -1, null, offset, crumblingOverlay);
   }

   @Override
   public void submitModel(Model model, Object obj, PoseStack poseStack, Identifier identifier, int idx, int index, int offset, CrumblingOverlay crumblingOverlay) {
      this.submitModel(model, obj, poseStack, model.renderType(identifier), idx, index, -1, null, offset, crumblingOverlay);
   }

   @Override
   public void submitModel(
      Model model, Object obj, PoseStack poseStack, int idx, int index, int offset, SpriteId spriteId, SpriteGetter spriteGetter, int step, CrumblingOverlay crumblingOverlay
   ) {
      this.submitModel(model, obj, poseStack, spriteId.renderType(model.renderType()), idx, index, offset, spriteGetter.get(spriteId), step, crumblingOverlay);
   }

   @Override
   public void submitModelPart(ModelPart modelPart, PoseStack poseStack, RenderType renderType, int idx, int index, TextureAtlasSprite textureAtlasSprite) {
      this.submitModelPart(modelPart, poseStack, renderType, idx, index, textureAtlasSprite, -1, null, 0);
   }

   @Override
   public void submitModelPart(ModelPart modelPart, PoseStack poseStack, RenderType renderType, int idx, int index, TextureAtlasSprite textureAtlasSprite, int offset, CrumblingOverlay crumblingOverlay) {
      this.submitModelPart(modelPart, poseStack, renderType, idx, index, textureAtlasSprite, offset, crumblingOverlay, 0);
   }

   @Override
   public void submitModel(
      Model model, Object obj, PoseStack poseStack, RenderType renderType, int idx, int index, int offset, TextureAtlasSprite textureAtlasSprite, int step, CrumblingOverlay crumblingOverlay
   ) {
      this.delegate.submitModel(model, obj, poseStack, renderType, idx, index, offset, textureAtlasSprite, step, crumblingOverlay);
      this.renderOverride.submitModel(model, obj, poseStack, renderType, idx, index, offset, textureAtlasSprite);
   }

   @Override
   public void submitModelPart(
      ModelPart modelPart, PoseStack poseStack, RenderType renderType, int idx, int index, TextureAtlasSprite textureAtlasSprite, int offset, CrumblingOverlay crumblingOverlay, int step
   ) {
      this.delegate.submitModelPart(modelPart, poseStack, renderType, idx, index, textureAtlasSprite, offset, crumblingOverlay, step);
      this.renderOverride.submitModelPart(modelPart, poseStack, renderType, idx, index, textureAtlasSprite, offset);
   }

   @Override
   public void submitMovingBlock(PoseStack poseStack, MovingBlockRenderState movingBlockRenderState, int idx) {
      this.delegate.submitMovingBlock(poseStack, movingBlockRenderState, idx);
      this.renderOverride.submitMovingBlock(poseStack, movingBlockRenderState);
   }

   @Override
   public void submitBlockModel(PoseStack poseStack, RenderType renderType, List list, int[] idxs, int idx, int index, int offset) {
      this.delegate.submitBlockModel(poseStack, renderType, list, idxs, idx, index, offset);
      this.renderOverride.submitBakedQuads(poseStack, renderType, list, idxs, idx, index);
   }

   @Override
   public void submitItem(PoseStack poseStack, ItemDisplayContext itemDisplayContext, int idx, int index, int offset, int[] idxs, List list, FoilType foilType) {
      this.delegate.submitItem(poseStack, itemDisplayContext, idx, index, offset, idxs, list, foilType);
      EntityOutlineCollector.submitItemDefault(this.renderOverride, poseStack, itemDisplayContext, idx, index, idxs, list, foilType, null, 128, null);
   }

   @Override
   public void submitBlockModel(PoseStack poseStack, Function function, boolean flag, List list, Mesh mesh, int[] idxs, int idx, int index, int offset) {
      this.delegate.submitBlockModel(poseStack, function, flag, list, mesh, idxs, idx, index, offset);
      this.renderOverride.submitMesh(poseStack, function, list, mesh, idxs, idx, index);
   }

   @Override
   public void submitItem(PoseStack poseStack, ItemDisplayContext itemDisplayContext, int idx, int index, int offset, int[] idxs, List list, MeshView meshView, FoilType foilType) {
      this.delegate.submitItem(poseStack, itemDisplayContext, idx, index, offset, idxs, list, meshView, foilType);
      this.renderOverride.submitItem(poseStack, itemDisplayContext, idx, index, idxs, list, foilType, meshView);
   }

   @Override
   public void submitCustomGeometry(PoseStack poseStack, RenderType renderType, CustomGeometryRenderer customGeometryRenderer) {
      this.delegate.submitCustomGeometry(poseStack, renderType, customGeometryRenderer);
      this.renderOverride.submitCustomGeometry(poseStack, renderType, customGeometryRenderer);
   }

   @Override
   public void submitShadow(PoseStack poseStack, float floatVal, List list) {
      this.delegate.submitShadow(poseStack, floatVal, list);
   }

   @Override
   public void submitNameTag(PoseStack poseStack, Vec3 vec, int idx, Component component, boolean flag, int index, CameraRenderState cameraRenderState) {
      this.delegate.submitNameTag(poseStack, vec, idx, component, flag, index, cameraRenderState);
   }

   @Override
   public void submitText(
      PoseStack poseStack, float floatVal, float floatVal2, FormattedCharSequence formattedCharSequence, boolean flag, DisplayMode displayMode, int idx, int index, int offset, int step
   ) {
      this.delegate.submitText(poseStack, floatVal, floatVal2, formattedCharSequence, flag, displayMode, idx, index, offset, step);
   }

   @Override
   public void submitFlame(PoseStack poseStack, EntityRenderState entityRenderState, Quaternionf quaternionf) {
      this.delegate.submitFlame(poseStack, entityRenderState, quaternionf);
   }

   @Override
   public void submitLeash(PoseStack poseStack, LeashState leashState) {
      this.delegate.submitLeash(poseStack, leashState);
   }

   @Override
   public void submitBreakingBlockModel(PoseStack poseStack, List list, int idx) {
      this.delegate.submitBreakingBlockModel(poseStack, list, idx);
   }

   @Override
   public void submitShapeOutline(PoseStack poseStack, VoxelShape voxelShape, RenderType renderType, int idx, float floatVal, boolean flag) {
      this.delegate.submitShapeOutline(poseStack, voxelShape, renderType, idx, floatVal, flag);
   }

   @Override
   public void submitQuadParticleGroup(QuadParticleRenderState quadParticleRenderState) {
      this.delegate.submitQuadParticleGroup(quadParticleRenderState);
   }

   @Override
   public void submitGizmoPrimitives(Group group, CameraRenderState cameraRenderState, boolean flag) {
      this.delegate.submitGizmoPrimitives(group, cameraRenderState, flag);
   }
}
