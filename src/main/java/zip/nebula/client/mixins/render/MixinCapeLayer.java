package zip.nebula.client.mixins.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.core.ClientAsset.DownloadedTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.ui.render.world.CapeRuntimeManager;

import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.ClientAsset;
@Mixin({CapeLayer.class})
public abstract class MixinCapeLayer {
   @Shadow
   private boolean hasLayer(ItemStack stack, LayerType layerType) {
      throw new AssertionError();
   }

   @Inject(
      method = {"submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V"},
      at = {@At("HEAD")}
   )
   private void processPoseStack(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int idx, AvatarRenderState avatarRenderState, float floatVal, float floatVal2, CallbackInfo callbackInfo) {
      if (!avatarRenderState.isInvisible && avatarRenderState.showCape && !this.hasLayer(avatarRenderState.chestEquipment, LayerType.WINGS)) {
         ClientLevel level = Minecraft.getInstance().level;
         if (level != null) {
            Entity entity = level.getEntity(avatarRenderState.id);
            if (entity instanceof AbstractClientPlayer) {
               AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)entity;
               Identifier identifier = CapeRuntimeManager.INSTANCE.resolveIdentifier(abstractClientPlayer.getUUID());
               if (identifier == null) {
                  return;
               }

               PlayerSkin skin = avatarRenderState.skin;
               avatarRenderState.skin = PlayerSkin.insecure(skin.body(), new DownloadedTexture(identifier, null), skin.elytra(), skin.model());
               return;
            }
         }
      }
   }
}
