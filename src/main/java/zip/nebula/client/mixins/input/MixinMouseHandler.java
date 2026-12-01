package zip.nebula.client.mixins.input;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.core.InputInterceptor;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteExecutor;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteRecorder;
import zip.nebula.client.feature.qol.misc.NoCursorResetFeature;
import zip.nebula.client.feature.visuals.camera.CameraPerspectiveFeature;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;
import zip.nebula.client.feature.visuals.camera.FreeLookFeature;
import zip.nebula.client.nativebridge.OverlayMouseButtonTracker;
import zip.nebula.client.ui.hud.core.HudOverlayInputHandler;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.util.player.MouseUngrabController;

@Mixin({MouseHandler.class})
public class MixinMouseHandler {
   @Shadow
   private double xpos;
   @Shadow
   private double ypos;
   @Shadow
   private boolean isLeftPressed;
   @Shadow
   private boolean isMiddlePressed;
   @Shadow
   private boolean isRightPressed;
   @Shadow
   private MouseButtonInfo activeButton;
   @Shadow
   private double accumulatedDX;
   @Shadow
   private double accumulatedDY;
   @Shadow
   @Final
   private Minecraft minecraft;
   @Unique
   private double distance;
   @Unique
   private double primaryDistance;

   @Inject(
      method = {"onButton"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopTimestamp(long longVal, MouseButtonInfo mouseButtonInfo, int idx, CallbackInfo callbackInfo) {
      if (OverlayMouseButtonTracker.onMouseButtonEvent(longVal, mouseButtonInfo.button(), idx)) {
         callbackInfo.cancel();
      } else if (InputInterceptor.onMouseButton(longVal, mouseButtonInfo, idx)) {
         callbackInfo.cancel();
      } else {
         Key orCreate = Type.MOUSE.getOrCreate(mouseButtonInfo.button());
         new RawKeyEvent(orCreate, idx).postEvent();
      }
   }

   @Inject(
      method = {"grabMouse"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopCallbackInfo(CallbackInfo callbackInfo) {
      if (MouseUngrabController.INSTANCE.isMouseUngrabbed() || InputInterceptor.INSTANCE.isIntercepting()) {
         callbackInfo.cancel();
      }
   }

   @WrapWithCondition(
      method = {"grabMouse"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/Minecraft;missTime:I",
         opcode = 181
      )}
   )
   private boolean isMinecraft(Minecraft mc, int idx) {
      return !MacroLifecycleManager.INSTANCE.hasState();
   }

   @Inject(
      method = {"grabMouse"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/MouseHandler;xpos:D",
         ordinal = 0,
         opcode = 181
      )}
   )
   private void processCallbackInfo(CallbackInfo callbackInfo) {
      this.distance = this.xpos;
      this.primaryDistance = this.ypos;
   }

   @Inject(
      method = {"releaseMouse"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/platform/InputConstants;grabOrReleaseMouse(Lcom/mojang/blaze3d/platform/Window;IDD)V"
      )}
   )
   private void processCallbackInfoPrimary(CallbackInfo callbackInfo) {
      if (Minecraft.getInstance().gui.screen() instanceof ContainerScreen && NoCursorResetFeature.INSTANCE.isTimeoutDuration()) {
         InputConstants.grabOrReleaseMouse(Minecraft.getInstance().getWindow(), 212993, this.distance, this.primaryDistance);
         this.xpos = this.distance;
         this.ypos = this.primaryDistance;
      }
   }

   @Redirect(
      method = {"onMove"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;isWindowActive()Z"
      )}
   )
   private boolean isMinecraft(Minecraft mc) {
      return mc.isWindowActive() && !MouseUngrabController.INSTANCE.isMouseUngrabbed();
   }

   @Inject(
      method = {"onMove"},
      at = {@At("TAIL")}
   )
   private void processTimestamp(long longVal, double doubleVal, double doubleVal2, CallbackInfo callbackInfo) {
      Minecraft instance = Minecraft.getInstance();
      if (instance.gui.screen() instanceof ComposeScreen) {
         instance.gui.screen().mouseMoved(MouseHandler.getScaledXPos(instance.getWindow(), this.xpos), MouseHandler.getScaledYPos(instance.getWindow(), this.ypos));
      }
   }

   @Inject(
      method = {"onMove"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processTimestampPrimary(long longVal, double doubleVal, double doubleVal2, CallbackInfo callbackInfo) {
      if (InputInterceptor.INSTANCE.isIntercepting() && longVal == this.minecraft.getWindow().handle()) {
         this.xpos = doubleVal;
         this.ypos = doubleVal2;
         if (InputInterceptor.onCursorMove(longVal)) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(
      method = {"releaseMouse"},
      at = {@At("HEAD")}
   )
   private void processCallbackInfoSecondary(CallbackInfo callbackInfo) {
      if (InputInterceptor.INSTANCE.isIntercepting()) {
         this.isLeftPressed = this.isMiddlePressed = this.isRightPressed = false;
         this.activeButton = null;
         this.accumulatedDX = this.accumulatedDY = 0.0;
      }
   }

   @Inject(
      method = {"releaseMouse"},
      at = {@At("TAIL")}
   )
   private void processCallbackInfoAlternate(CallbackInfo callbackInfo) {
      GLFW.glfwSetCursorPos(Minecraft.getInstance().getWindow().handle(), this.xpos, this.ypos);
   }

   @Redirect(
      method = {"turnPlayer"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"
      )}
   )
   private void processPlayer(LocalPlayer player, double doubleVal, double doubleVal2) {
      if (!DungeonRouteRecorder.INSTANCE.isActive() && !DungeonRouteExecutor.INSTANCE.isDungeonNode()) {
         if (!InputInterceptor.INSTANCE.isIntercepting()) {
            if (FreeCamFeature.INSTANCE.isENABLED()) {
               FreeCamFeature.INSTANCE.applyDistance(doubleVal, doubleVal2);
            } else if (FreeLookFeature.INSTANCE.isENABLED()) {
               FreeLookFeature.INSTANCE.applyDistance(doubleVal, doubleVal2);
            } else {
               player.turn(doubleVal, doubleVal2);
            }
         }
      }
   }

   @Inject(
      method = {"onScroll"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopTimestampAlt(long longVal, double doubleVal, double doubleVal2, CallbackInfo callbackInfo) {
      if (InputInterceptor.onMouseScroll(longVal, doubleVal, doubleVal2)) {
         callbackInfo.cancel();
      } else if (HudOverlayInputHandler.tryHandleDebugLogsScroll(longVal, doubleVal, doubleVal2)) {
         callbackInfo.cancel();
      } else if (FreeLookFeature.INSTANCE.isENABLED() && this.minecraft.gui.screen() == null) {
         FreeLookFeature.INSTANCE.applyDistance(doubleVal2 + doubleVal);
         callbackInfo.cancel();
      } else {
         if (CameraPerspectiveFeature.INSTANCE.canHandleDistance(doubleVal2 + doubleVal)) {
            callbackInfo.cancel();
         }
      }
   }
}
