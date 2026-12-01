package zip.nebula.client.mixins.network;

import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   targets = {"com.mojang.authlib.yggdrasil.YggdrasilServicesKeyInfo"}
)
public class MixinYggdrasilServicesKeyInfo {
   @Redirect(
      method = {"validateProperty"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/slf4j/Logger;error(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V"
      )}
   )
   private void processLogger(Logger logger, String str, Object obj, Object obj2) {
   }
}
