package zip.nebula.client.mixins.world;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({MultiPlayerGameMode.class})
public interface MixinMultiPlayerGameMode {
   @Invoker("ensureHasSentCarriedItem")
   void invokeEnsureHasSentCarriedItem();
}
