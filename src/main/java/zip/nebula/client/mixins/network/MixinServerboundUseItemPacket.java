package zip.nebula.client.mixins.network;

import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ServerboundUseItemPacket.class})
public interface MixinServerboundUseItemPacket {
   @Mutable
   @Accessor("yRot")
   void setYRot(float floatVal);

   @Mutable
   @Accessor("xRot")
   void setXRot(float floatVal);
}
