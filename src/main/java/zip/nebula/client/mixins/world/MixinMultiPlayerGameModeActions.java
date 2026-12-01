package zip.nebula.client.mixins.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.apache.commons.lang3.mutable.MutableObject;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.event.WorldEvents.BlockBreakEvent;
import zip.nebula.client.event.InventoryEvents.ContainerClickEvent;
import zip.nebula.client.feature.economy.tracker.CollectionTracker;
import zip.nebula.client.feature.qol.action.HyperionNoTpFeature;
import zip.nebula.client.feature.visuals.hud.CrosshairIndicatorFeature;

@Mixin({MultiPlayerGameMode.class})
public abstract class MixinMultiPlayerGameModeActions {
   @Shadow
   @Final
   private Minecraft minecraft;

   @WrapOperation(
      method = {"useItemOn"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;startPrediction(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/multiplayer/prediction/PredictiveAction;)V"
      )}
   )
   private void processMultiPlayerGameMode(
      MultiPlayerGameMode multiPlayerGameMode,
      ClientLevel level,
      PredictiveAction predictiveAction,
      Operation operation,
      LocalPlayer player,
      InteractionHand interactionHand,
      BlockHitResult blockHitResult,
      @Local(name = {"result"}) MutableObject mutableObject
   ) {
      operation.call(multiPlayerGameMode, level, ((PredictiveAction) arg -> MixinMultiPlayerGameModeActions.getNetworkPacket(predictiveAction, mutableObject, player, interactionHand, arg)));
   }

   @Inject(
      method = {"attack"},
      at = {@At("TAIL")}
   )
   private void processPlayer(Player player, Entity entity, CallbackInfo callbackInfo) {
      if (player == this.minecraft.player) {
         CrosshairIndicatorFeature.processEntity(entity);
      }
   }

   @Inject(
      method = {"destroyBlock"},
      at = {@At("HEAD")}
   )
   private void processBlockPos(BlockPos pos, CallbackInfoReturnable callbackInfoReturnable) {
      ClientLevel level = this.minecraft.level;
      if (level != null) {
         BlockState blockState = level.getBlockState(pos);
         if (!blockState.isAir()) {
            new BlockBreakEvent(pos, blockState).postEvent();
         }
      }
   }

   @Inject(
      method = {"handleContainerInput"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopCount(int idx, int index, int offset, ContainerInput containerInput, Player player, CallbackInfo callbackInfo) {
      if (new ContainerClickEvent(idx, index, offset, containerInput).postEvent()) {
         callbackInfo.cancel();
      } else if (containerInput == ContainerInput.THROW && index >= 0 && index < player.containerMenu.slots.size()) {
         CollectionTracker.INSTANCE.rememberContainerDrop(((Slot)player.containerMenu.slots.get(index)).getItem());
      }
   }

   private static Packet getNetworkPacket(PredictiveAction predictiveAction, MutableObject mutableObject, LocalPlayer player, InteractionHand interactionHand, int idx) {
      Packet packet = predictiveAction.predict(idx);
      if (mutableObject.get() == InteractionResult.PASS && HyperionNoTpFeature.INSTANCE.canHandlePlayer(player, interactionHand)) {
         mutableObject.setValue(InteractionResult.CONSUME);
         return new ServerboundUseItemPacket(interactionHand, idx, player.getYRot(), 90.0F);
      } else {
         return packet;
      }
   }
}
