package zip.nebula.client.mixins.compose;

import com.mojang.blaze3d.platform.MacosUtil;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.server.packs.resources.IoSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
@Mixin({MacosUtil.class})
public abstract class MixinMacosUtil {
   @Inject(
      method = {"exitNativeFullscreen"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processWindow(Window window, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinMacosUtil.processWindowPrimary(window)), callbackInfo);
   }

   @Inject(
      method = {"clearResizableBit"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processWindowPrimary(Window window, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinMacosUtil.processWindow(window)), callbackInfo);
   }

   @Inject(
      method = {"setWindowColorSpaceForOpenGLBecauseGLFWDoesnt"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestamp(long longVal, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinMacosUtil.openTimestamp(longVal)), callbackInfo);
   }

   @Inject(
      method = {"loadIcon"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processIoSupplier(IoSupplier ioSupplier, CallbackInfo callbackInfo) {
      if (ClientBootstrap.isReadyNext()) {
         ClientBootstrap.resolvePayloadForCallable(((java.util.concurrent.Callable) () -> MixinMacosUtil.resolveIoSupplier(ioSupplier)));
         callbackInfo.cancel();
      }
   }

   @Unique
   private static void stopCompletionCallback(Runnable task, CallbackInfo callbackInfo) {
      if (ClientBootstrap.isReadyNext()) {
         ClientBootstrap.processTaskPrimary(task);
         callbackInfo.cancel();
      }
   }

   private static Object resolveIoSupplier(IoSupplier ioSupplier) {
      try {
      MacosUtil.loadIcon(ioSupplier);
      return null;
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   private static void openTimestamp(long longVal) {
      MacosUtil.setWindowColorSpaceForOpenGLBecauseGLFWDoesnt(longVal);
   }

   private static void processWindow(Window window) {
      MacosUtil.clearResizableBit(window);
   }

   private static void processWindowPrimary(Window window) {
      MacosUtil.exitNativeFullscreen(window);
   }
}
