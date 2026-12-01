package zip.nebula.client.mixins.render;

import com.mojang.math.Transformation;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({Display.class})
public interface MixinDisplay {
   @Invoker("createTransformation")
   static Transformation nebulaClient$createTransformation(SynchedEntityData synchedEntityData) {
      throw new AssertionError();
   }
}
