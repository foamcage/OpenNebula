package zip.nebula.client.mixins.compose;

import com.mojang.blaze3d.platform.IconSet;
import com.mojang.blaze3d.platform.Window;
import java.util.List;
import net.minecraft.server.packs.PackResources;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.nativebridge.BorderlessFullscreenManager;
import zip.nebula.client.nativebridge.Win32WindowController;
import zip.nebula.client.ui.screen.PictureInPictureManager;

@Mixin(
   value = {Window.class},
   priority = Integer.MIN_VALUE
)
public class MixinWindow {
   @Shadow
   @Final
   private static Logger LOGGER;
   @Shadow
   private String errorSection;
   @Shadow
   private boolean fullscreen;
   @Shadow
   @Final
   private boolean exclusiveFullscreen;
   @Shadow
   private int x;
   @Shadow
   private int y;
   @Shadow
   private int width;
   @Shadow
   private int height;

   @Inject(
      method = {"defaultErrorCallback"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processCount(int idx, long longVal, CallbackInfo callbackInfo) {
      if (ClientBootstrap.isReadyAlt()) {
         String str = MemoryUtil.memUTF8(longVal);
         String errorSection2 = this.errorSection;
         ClientBootstrap.processTask(((Runnable) () -> MixinWindow.processCountAlt(idx, str, errorSection2)));
         callbackInfo.cancel();
      }
   }

   @Unique
   private static void logGL(int idx, String str, String str2) {
      LOGGER.error("########## GL ERROR ##########");
      LOGGER.error("@ {}", str2);
      LOGGER.error("{}: {}", idx, str);
   }

   @Inject(
      method = {"onFramebufferResize"},
      at = {@At("HEAD")}
   )
   private void processTimestamp(long longVal, int idx, int index, CallbackInfo callbackInfo) {
      PictureInPictureManager.INSTANCE.setFallbackSize(idx, index);
   }

   @Redirect(
      method = {"setIcon"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/platform/IconSet;getStandardIcons(Lnet/minecraft/server/packs/PackResources;)Ljava/util/List;"
      )}
   )
   private List resolveItems(IconSet iconSet, PackResources packResources) {
      return NebulaClient.INSTANCE.getWindowIconSuppliers();
   }

   @ModifyArg(
      method = {"<init>"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/platform/Window;createWindow(Lcom/mojang/blaze3d/systems/GpuBackend;IILjava/lang/String;J)J"
      )},
      index = 4
   )
   private long resolveTimestamp(long longVal) {
      return BorderlessFullscreenManager.isSupported(this.exclusiveFullscreen) ? 0L : longVal;
   }

   @Inject(
      method = {"setMode"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processCallbackInfo(CallbackInfo callbackInfo) {
      boolean isBorderlessActive = BorderlessFullscreenManager.INSTANCE.isBorderlessActive();
      if (BorderlessFullscreenManager.isSupported(this.exclusiveFullscreen) && (this.fullscreen || isBorderlessActive)) {
         if (this.fullscreen != isBorderlessActive) {
            Win32WindowController.Rect rect = BorderlessFullscreenManager.setBorderlessFullscreen(
               ((Window)(Object)this).handle(), this.fullscreen, this.x, this.y, this.width, this.height
            );
            this.x = rect.getLeft();
            this.y = rect.getTop();
            this.width = rect.getWidth();
            this.height = rect.getHeight();
         }

         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"isSoftScreen"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processCallbackInfoReturnable(CallbackInfoReturnable callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue(false);
   }

   private static void processCountAlt(int idx, String str, String str2) {
      logGL(idx, str, str2);
   }
}
