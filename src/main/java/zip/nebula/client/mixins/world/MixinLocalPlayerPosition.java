package zip.nebula.client.mixins.world;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpController;
import zip.nebula.client.util.player.MovementController;

@Mixin({LocalPlayer.class})
public abstract class MixinLocalPlayerPosition extends AbstractClientPlayer {
   @Shadow
   @Override
   public abstract boolean isShiftKeyDown();

   public MixinLocalPlayerPosition(ClientLevel level2, GameProfile gameProfile2) {
      super(level2, gameProfile2);
   }

   @WrapMethod(
      method = {"sendPosition"}
   )
   private void processOperation(Operation operation) {
      ZeroPingEtherwarpController.INSTANCE.setPosition((LocalPlayer)(Object)this);
      operation.call();
      MovementController.INSTANCE.setMovementLocked(this.isShiftKeyDown());
   }
}
