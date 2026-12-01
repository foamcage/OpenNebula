package zip.nebula.client.mixins.hud;

import net.minecraft.world.scores.Scoreboard;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({Scoreboard.class})
public class MixinScoreboard {
   @Redirect(
      method = {"addPlayerTeam(Ljava/lang/String;)Lnet/minecraft/world/scores/PlayerTeam;"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/slf4j/Logger;warn(Ljava/lang/String;Ljava/lang/Object;)V"
      )}
   )
   private void processLogger(Logger logger, String str, Object obj) {
   }
}
