package zip.nebula.client.mixins.network;

import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ClientboundSetPlayerTeamPacket.class})
public interface MixinClientboundSetPlayerTeamPacket {
   @Accessor("method")
   int nebulaClient$getMethod();
}
