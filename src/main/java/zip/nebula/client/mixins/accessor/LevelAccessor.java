package zip.nebula.client.mixins.accessor;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.LevelEntityGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({Level.class})
public interface LevelAccessor {
   @Invoker
   LevelEntityGetter invokeGetEntities();
}
