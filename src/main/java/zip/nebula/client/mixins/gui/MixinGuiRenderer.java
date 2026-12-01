package zip.nebula.client.mixins.gui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.TextureSetup;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import zip.nebula.client.ui.compose.runtime.OffscreenGuiRendererPool;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.world.ComposeRenderCoordinator;
import zip.nebula.client.ui.render.gpu.GpuTextureResource;
import zip.nebula.client.util.crypto.ReflectiveDigestHelper;

@Mixin({GuiRenderer.class})
public class MixinGuiRenderer {
   @Shadow
   @Final
   private List draws;
   @Unique
   private static Method method;
   @Unique
   private boolean enabled;

   @Shadow
   private void executeDrawRange(Supplier supplier, RenderTarget renderTarget, GpuBufferSlice gpuBufferSlice, int idx, int index) {
   }

   @Redirect(
      method = {"draw"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/render/GuiRenderer;executeDrawRange(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/pipeline/RenderTarget;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;II)V"
      )}
   )
   private void processGuiRenderer(GuiRenderer guiRenderer, Supplier supplier, RenderTarget renderTarget, GpuBufferSlice gpuBufferSlice, int idx, int offset) {
      if (OffscreenGuiRendererPool.getActiveTarget() == null && ComposeRenderCoordinator.INSTANCE.isState()) {
         int index = idx;

         for (int i = idx; i < offset; i++) {
            Integer intVal = ComposeRenderCoordinator.INSTANCE.resolveIndex(resolveTextureSetup(this.draws.get(i)).texure0());
            if (intVal != null) {
               if (i > index) {
                  this.executeDrawRange(supplier, renderTarget, gpuBufferSlice, index, i);
               }

               ComposeRenderCoordinator.INSTANCE.applyCount(intVal);
               index = i;
            }
         }

         this.executeDrawRange(supplier, renderTarget, gpuBufferSlice, index, offset);
      } else {
         this.executeDrawRange(supplier, renderTarget, gpuBufferSlice, idx, offset);
      }
   }

   @Unique
   private static TextureSetup resolveTextureSetup(Object obj) {
      try {
         if (method == null) {
            Class classVal = obj.getClass();
            Class[] classVals = new Class[0];
            method = classVal.getDeclaredMethod(ReflectiveDigestHelper.b("textureSetup", classVal, classVals), classVals);
            method.setAccessible(true);
         }

         return (TextureSetup)method.invoke(obj);
      } catch (ReflectiveOperationException ex) {
         throw new IllegalStateException("GuiRenderer.Draw changed", ex);
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")}
   )
   private void processCallbackInfo(CallbackInfo callbackInfo) {
      if (OffscreenGuiRendererPool.getActiveTarget() == null) {
         ComposeGpuResources.INSTANCE.processTarget();
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   private void processCallbackInfoPrimary(CallbackInfo callbackInfo) {
      if (OffscreenGuiRendererPool.getActiveTarget() == null) {
         ComposeGpuResources.INSTANCE.processTargetPrimary();
      }
   }

   @ModifyArgs(
      method = {"draw"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/Projection;setupOrtho(FFFFZ)V"
      )}
   )
   private void processArgs(Args args) {
      GpuTextureResource activeTarget = OffscreenGuiRendererPool.getActiveTarget();
      if (activeTarget != null) {
         float guiScale = (float)Minecraft.getInstance().getWindow().getGuiScale();
         args.set(2, (float)activeTarget.getWidth() / guiScale);
         args.set(3, (float)activeTarget.getHeight() / guiScale);
      }
   }

   @ModifyArgs(
      method = {"executeDrawRange"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/Optional;Lcom/mojang/blaze3d/textures/GpuTextureView;Ljava/util/OptionalDouble;)Lcom/mojang/blaze3d/systems/RenderPass;"
      )}
   )
   private void processArgsPrimary(Args args) {
      GpuTextureResource activeTarget = OffscreenGuiRendererPool.getActiveTarget();
      if (activeTarget != null) {
         args.set(1, activeTarget.getTextureView());
         args.set(3, null);
      }
   }

   @Inject(
      method = {"enableScissor"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processScreenRectangle(ScreenRectangle screenRectangle, RenderPass renderPass, CallbackInfo callbackInfo) {
      GpuTextureResource activeTarget = OffscreenGuiRendererPool.getActiveTarget();
      if (activeTarget != null) {
         int guiScale = Minecraft.getInstance().getWindow().getGuiScale();
         int idx = screenRectangle.left() * guiScale;
         int index = screenRectangle.top() * guiScale;
         int index2 = Math.min(screenRectangle.right() * guiScale, activeTarget.getWidth());
         int index3 = Math.min(screenRectangle.bottom() * guiScale, activeTarget.getHeight());
         callbackInfo.cancel();
         if (index2 > idx && index3 > index) {
            renderPass.enableScissor(idx, activeTarget.getHeight() - index3, index2 - idx, index3 - index);
         } else {
            this.enabled = true;
         }
      }
   }

   @WrapOperation(
      method = {"executeDraw"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderPass;drawIndexed(IIIII)V"
      )}
   )
   private void processRenderPass(RenderPass renderPass, int idx, int index, int offset, int step, int cursor, Operation operation) {
      if (this.enabled) {
         this.enabled = false;
      } else {
         operation.call(renderPass, idx, index, offset, step, cursor);
      }
   }
}
