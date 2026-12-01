package zip.nebula.client.mixins.render;

import com.mojang.blaze3d.shaders.ShaderType;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.ui.shader.ShaderProgramRegistry;

@Mixin(
   targets = {"net.minecraft.client.renderer.ShaderManager$CompilationCache"}
)
public abstract class MixinShaderManager_CompilationCache {
   @Shadow
   public abstract String getShaderSource(Identifier identifier, ShaderType shaderType);

   @Inject(
      method = {"getShaderSource"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void processNebula(Identifier identifier, ShaderType shaderType, CallbackInfoReturnable callbackInfoReturnable) {
      if (callbackInfoReturnable.getReturnValue() == null && identifier.getNamespace().equals("nebula")) {
         String str = ShaderProgramRegistry.transformLabel(identifier.getPath(), ((kotlin.jvm.functions.Function0) () -> (this).resolveComposeUiShaderSource(shaderType)));
         callbackInfoReturnable.setReturnValue(str != null ? str : resolveAssets(identifier, shaderType));
      }
   }

   @Unique
   private static String resolveAssets(Identifier identifier, ShaderType shaderType) {
      Identifier identifier2 = shaderType.idConverter().idToFile(identifier);
      String str = "/assets/" + identifier2.getNamespace() + "/" + identifier2.getPath();

      try {
         String text;
         try (InputStream resourceAsStream = MixinShaderManager_CompilationCache.class.getResourceAsStream(str)) {
            text = resourceAsStream != null ? new String(resourceAsStream.readAllBytes(), StandardCharsets.UTF_8) : null;
         }

         return text;
      } catch (IOException ioEx) {
         return null;
      }
   }

   @Unique
   private String resolveComposeUiShaderSource(ShaderType shaderType) {
      return this.getShaderSource(Identifier.fromNamespaceAndPath("nebula", "compose/ui"), shaderType);
   }
}
