package zip.nebula.client.mixins.world;

import java.util.Optional;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({Entity.class})
public interface MixinEntity {
   @Accessor("stuckSpeedMultiplier")
   Vec3 nebulaClient$getStuckSpeedMultiplier();

   @Accessor("mainSupportingBlockPos")
   Optional nebulaClient$getMainSupportingBlockPos();

   @Accessor("onGroundNoBlocks")
   boolean nebulaClient$getOnGroundNoBlocks();

   @Accessor("dimensions")
   EntityDimensions nebulaClient$getDimensions();

   @Invoker("getInputVector")
   static Vec3 nebulaClient$getInputVector(Vec3 vec, float floatVal, float floatVal2) {
      throw new AssertionError();
   }

   @Accessor("DATA_SHARED_FLAGS_ID")
   static EntityDataAccessor nebulaClient$getSharedFlagsDataAccessor() {
      throw new AssertionError();
   }

   @Accessor("DATA_POSE")
   static EntityDataAccessor nebulaClient$getPoseDataAccessor() {
      throw new AssertionError();
   }
}
