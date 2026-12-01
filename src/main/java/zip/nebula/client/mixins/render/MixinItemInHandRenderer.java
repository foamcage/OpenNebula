package zip.nebula.client.mixins.render;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.feature.visuals.camera.ItemAnimationsFeature;
import zip.nebula.client.ui.shader.HandChamsRenderer;

@Mixin({ItemInHandRenderer.class})
public class MixinItemInHandRenderer {
   @Shadow
   private float mainHandHeight;
   @Shadow
   private float oMainHandHeight;
   @Shadow
   private float offHandHeight;
   @Shadow
   private float oOffHandHeight;

   @Inject(
      method = {"submitArmWithItem"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V",
         shift = Shift.AFTER
      )}
   )
   private void processAbstractClientPlayer(
      AbstractClientPlayer abstractClientPlayer,
      float floatVal,
      float floatVal2,
      InteractionHand interactionHand,
      float floatVal3,
      ItemStack stack,
      float floatVal4,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int idx,
      CallbackInfo callbackInfo
   ) {
      if (!stack.isEmpty()) {
         ItemAnimationsFeature.processPoseStack(poseStack, interactionHand);
      }
   }

   @ModifyVariable(
      method = {"submitArmWithItem"},
      at = {@At("HEAD")},
      argsOnly = true,
      name = {"attack"}
   )
   private float resolveFactor(float floatVal) {
      return ItemAnimationsFeature.INSTANCE.isReadyPrimary() ? 1.0F : floatVal;
   }

   @Inject(
      method = {"submitArmWithItem"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"
      )}
   )
   private void processAbstractClientPlayerPrimary(
      AbstractClientPlayer abstractClientPlayer,
      float floatVal,
      float floatVal2,
      InteractionHand interactionHand,
      float floatVal3,
      ItemStack stack,
      float floatVal4,
      PoseStack poseStack,
      SubmitNodeCollector submitNodeCollector,
      int idx,
      CallbackInfo callbackInfo
   ) {
      if (!stack.isEmpty()) {
         ItemAnimationsFeature.processPoseStack(poseStack);
      }

      HandChamsRenderer.processMatrix4fc(poseStack.last().pose());
   }

   @Inject(
      method = {"renderPlayerArm"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/vertex/PoseStack;mulPose(Lorg/joml/Quaternionfc;)V",
         ordinal = 0
      )}
   )
   private void processPoseStack(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int idx, float floatVal, float floatVal2, HumanoidArm humanoidArm, CallbackInfo callbackInfo) {
      HandChamsRenderer.processMatrix4fc(poseStack.last().pose());
   }

   @WrapOperation(
      method = {"swingArm"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"
      )}
   )
   private void processPoseStack(PoseStack poseStack, float floatVal, float floatVal2, float floatVal3, Operation operation) {
      operation.call(
         poseStack,
         floatVal * ItemAnimationsFeature.INSTANCE.getRatioPrimary(),
         floatVal2 * ItemAnimationsFeature.INSTANCE.getRatioSecondary(),
         floatVal3 * ItemAnimationsFeature.INSTANCE.getRatio()
      );
   }

   @Inject(
      method = {"shouldInstantlyReplaceVisibleItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processItemStack(ItemStack stack, ItemStack stack2, CallbackInfoReturnable callbackInfoReturnable) {
      if (ItemAnimationsFeature.INSTANCE.isReadyExtra()) {
         callbackInfoReturnable.setReturnValue(true);
      }
   }

   @ModifyExpressionValue(
      method = {"tick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;getItemSwapScale(F)F"
      )}
   )
   private float resolveFactorPrimary(float floatVal) {
      return ItemAnimationsFeature.INSTANCE.isReadyFallback() ? 1.0F : floatVal;
   }

   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void processCallbackInfo(CallbackInfo callbackInfo) {
      if (ItemAnimationsFeature.INSTANCE.isReadyExtra()) {
         this.oMainHandHeight = 1.0F;
         this.mainHandHeight = 1.0F;
         this.oOffHandHeight = 1.0F;
         this.offHandHeight = 1.0F;
      }
   }
}
