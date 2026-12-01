package zip.nebula.client.mixins.accessor;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({LivingEntity.class})
public interface LivingEntityHealthAccessor {
   @Accessor("noJumpDelay")
   int nebulaClient$getNoJumpDelay();

   @Accessor("DATA_HEALTH_ID")
   static EntityDataAccessor nebulaClient$getHealthDataAccessor() {
      throw new AssertionError();
   }
}
