package zip.nebula.client.mixins.world;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.identity.IdentityService;

@Mixin({Main.class})
public class MixinMain {
   @Inject(
      method = {"main"},
      at = {@At("HEAD")}
   )
   private static void processString(String[] strs, CallbackInfo callbackInfo) {
      IdentityService.INSTANCE.startPreloadTasks();
   }

   @WrapWithCondition(
      method = {"main"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderSystem;initRenderThread()V",
         remap = false
      )}
   )
   private static boolean isState() {
      return ClientBootstrap.isReadyCached();
   }

   @Redirect(
      method = {"main"},
      at = {@At(
         value = "NEW",
         target = "net/minecraft/client/Minecraft"
      )}
   )
   private static Minecraft resolveMinecraft(GameConfig gameConfig) {
      return ClientBootstrap.resolveMinecraftForGameConfig(gameConfig);
   }

   @WrapOperation(
      method = {"main"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;run()V"
      )}
   )
   private static void processMinecraft(Minecraft mc, Operation operation) {
      ClientBootstrap.processMinecraftPrimary(mc, ((Runnable) () -> MixinMain.processOperationPrimary(operation, mc)));
   }

   @WrapOperation(
      method = {"main"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;exitWorldAndClose()V"
      )}
   )
   private static void processMinecraftPrimary(Minecraft mc, Operation operation) {
      ClientBootstrap.processMinecraft(mc, ((Runnable) () -> MixinMain.processOperation(operation, mc)));
   }

   private static void processOperation(Operation operation, Minecraft mc) {
      operation.call(mc);
   }

   private static void processOperationPrimary(Operation operation, Minecraft mc) {
      operation.call(mc);
   }
}
