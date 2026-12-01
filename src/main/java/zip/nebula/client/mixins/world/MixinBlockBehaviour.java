package zip.nebula.client.mixins.world;

import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({BlockBehaviour.class})
public interface MixinBlockBehaviour {
   @Accessor("hasCollision")
   boolean nebulaClient$hasCollision();
}
