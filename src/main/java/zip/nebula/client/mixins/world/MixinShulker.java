package zip.nebula.client.mixins.world;

import net.minecraft.world.entity.monster.Shulker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({Shulker.class})
public interface MixinShulker {
   @Invoker("isClosed")
   boolean nebulaClient$isClosed();
}
