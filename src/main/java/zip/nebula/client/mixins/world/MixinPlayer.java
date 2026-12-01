package zip.nebula.client.mixins.world;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({Player.class})
public interface MixinPlayer {
   @Accessor("jumpTriggerTime")
   void nebulaClient$setJumpTriggerTime(int idx);

   @Accessor("jumpTriggerTime")
   int nebulaClient$getJumpTriggerTime();
}
