package zip.nebula.client.mixins.world;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.GpuSurface;
import java.io.File;
import java.util.function.Consumer;
import net.minecraft.CrashReport;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientCameraTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.PacketEvents.PostPacketProcessEvent;
import zip.nebula.client.event.RenderEvents.RenderTickStartEvent;
import zip.nebula.client.event.ClientLifecycleEvents.WindowFullscreenEvent;
import zip.nebula.client.event.ClientLifecycleEvents.WindowResizeEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.failsafes.RecordingFeature;
import zip.nebula.client.feature.visuals.camera.CameraPerspectiveFeature;
import zip.nebula.client.ui.screen.core.NebulaLoadingOverlay;
import zip.nebula.client.ui.screen.PictureInPictureManager;
import zip.nebula.client.ui.screen.core.SplashScreenToggle;
import zip.nebula.client.util.player.MouseUngrabController;

import zip.nebula.client.mixins.compose.MixinGpuSurface;
@Mixin({Minecraft.class})
public abstract class MixinMinecraft {
   @Shadow
   @Final
   private static Logger LOGGER;
   @Shadow
   @Final
   private Window window;
   @Unique
   private boolean enabled = false;
   @Shadow
   private boolean surfaceIsInvalid;
   @Shadow
   @Final
   public Gui gui;
   @Shadow
   @Nullable
   public HitResult hitResult;
   @Shadow
   public int missTime;
   @Shadow
   @Nullable
   public MultiPlayerGameMode gameMode;
   @Shadow
   @Nullable
   public LocalPlayer player;
   @Shadow
   @Final
   public Options options;
   @Shadow
   @Final
   public MouseHandler mouseHandler;

   @Shadow
   private void handleKeybinds() {
   }

   @Inject(
      method = {"run"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderSystem;pollEvents()V"
      )}
   )
   private void processCallbackInfo(CallbackInfo callbackInfo) {
      ClientBootstrap.updateStateAux();
   }

   @WrapWithCondition(
      method = {"run"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderSystem;pollEvents()V"
      )}
   )
   private boolean isState() {
      return !ClientBootstrap.isReadyPrimary();
   }

   @Inject(
      method = {"<init>"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/Options;overrideHeight:I",
         opcode = 180
      )}
   )
   private void processGameConfig(GameConfig gameConfig, CallbackInfo callbackInfo) {
      this.options.overrideWidth = 1280;
      this.options.overrideHeight = 720;
   }

   @Inject(
      method = {"<init>"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Gui;registerReloadListeners(Lnet/minecraft/server/packs/resources/ReloadableResourceManager;)V",
         shift = Shift.AFTER
      )}
   )
   private void processCallbackInfoPrimary(CallbackInfo callbackInfo) {
      NebulaClient.INSTANCE.initializeClient();
      this.enabled = this.window.isFullscreen();
   }

   @Inject(
      method = {"resizeGui"},
      at = {@At("HEAD")}
   )
   public void onWindowResize(CallbackInfo callbackInfo) {
      PictureInPictureManager.INSTANCE.syncWindowDimensions();
      new WindowResizeEvent(this.window.getScreenWidth(), this.window.getScreenHeight(), this.window.getWidth(), this.window.getHeight()).postEvent();
      if (this.enabled != this.window.isFullscreen()) {
         new WindowFullscreenEvent(this.window.isFullscreen()).postEvent();
         this.enabled = this.window.isFullscreen();
      }
   }

   @Inject(
      method = {"renderFrame"},
      at = {@At("HEAD")}
   )
   private void processEnabled(boolean flag, CallbackInfo callbackInfo) {
   }

   @Inject(
      method = {"renderFrame"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/CommandEncoder;submit()V"
      )}
   )
   private void processEnabledPrimary(boolean flag, CallbackInfo callbackInfo) {
      RecordingFeature.INSTANCE.renderSecondaryTimestamp();
   }

   @WrapOperation(
      method = {"<init>"},
      at = {@At(
         value = "NEW",
         target = "(Lnet/minecraft/client/Minecraft;Lnet/minecraft/server/packs/resources/ReloadInstance;Ljava/util/function/Consumer;Z)Lnet/minecraft/client/gui/screens/LoadingOverlay;"
      )}
   )
   private LoadingOverlay resolveLoadingOverlay(Minecraft mc, ReloadInstance reloadInstance, Consumer consumer, boolean flag, Operation operation) {
      return (LoadingOverlay)(SplashScreenToggle.INSTANCE.getDisableSplash()
         ? (LoadingOverlay)operation.call(mc, reloadInstance, consumer, flag)
         : new NebulaLoadingOverlay(mc, reloadInstance, consumer, flag));
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void processCallbackInfoSecondary(CallbackInfo callbackInfo) {
      new MinecraftTickEvent.Pre().postEvent();
   }

   @Inject(
      method = {"tick"},
      at = {@At("RETURN")}
   )
   private void processCallbackInfoAlternate(CallbackInfo callbackInfo) {
      new MinecraftTickEvent.Post().postEvent();
   }

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/profiling/Profiler;get()Lnet/minecraft/util/profiling/ProfilerFiller;"
      )}
   )
   private void processEnabledSecondary(boolean flag, CallbackInfo callbackInfo) {
      new RenderTickStartEvent().postEvent();
   }

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/MouseHandler;handleAccumulatedMovement()V"
      )}
   )
   private void processEnabledAlternate(boolean flag, CallbackInfo callbackInfo) {
      new ClientCameraTickEvent().postEvent();
   }

   @Inject(
      method = {"runTick"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/PacketProcessor;processQueuedPackets()V",
         shift = Shift.AFTER
      )}
   )
   private void processEnabledFallback(boolean flag, CallbackInfo callbackInfo) {
      new PostPacketProcessEvent().postEvent();
   }

   @Inject(
      method = {"updateLevelInEngines(Lnet/minecraft/client/multiplayer/ClientLevel;)V"},
      at = {@At("HEAD")}
   )
   private void processClientLevel(ClientLevel level, CallbackInfo callbackInfo) {
      new WorldChangeEvent(level).postEvent();
   }

   @ModifyExpressionValue(
      method = {"handleKeybinds"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/CameraType;cycle()Lnet/minecraft/client/CameraType;"
      )}
   )
   private CameraType resolveCameraType(CameraType cameraType) {
      return CameraPerspectiveFeature.INSTANCE.transformCameraType(cameraType);
   }

   @Inject(
      method = {"createTitle"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processNebulaClient(CallbackInfoReturnable callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue("Nebula Client " + NebulaClient.INSTANCE.getVERSION());
   }

   @Inject(
      method = {"close"},
      at = {@At("HEAD")}
   )
   private void processCallbackInfoFallback(CallbackInfo callbackInfo) {
      ShutdownHookManager.INSTANCE.onClientClose();
   }

   @WrapOperation(
      method = {"close"},
      at = {@At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/GpuSurface;close()V"
      )}
   )
   private void logGpuSurface(GpuSurface gpuSurface, Operation operation) {
      if (gpuSurface.isAcquired()) {
         LOGGER.warn("Closing the window surface with an unpresented frame, the last frame threw before presenting");
         ((MixinGpuSurface)gpuSurface).setHasImageAcquired(false);
      }

      operation.call(gpuSurface);
   }

   @Inject(
      method = {"crash"},
      at = {@At("HEAD")}
   )
   private static void processMinecraft(Minecraft mc, File file, CrashReport crashReport, int idx, CallbackInfo callbackInfo) {
      ShutdownHookManager.INSTANCE.onClientCrash();
   }

   @Inject(
      method = {"handleKeybinds"},
      at = {@At("HEAD")}
   )
   private void processCallbackInfoExtended(CallbackInfo callbackInfo) {
      new HandleKeybindsEvent.Pre().postEvent();
   }

   @Inject(
      method = {"handleKeybinds"},
      at = {@At("RETURN")}
   )
   private void processCallbackInfoInternal(CallbackInfo callbackInfo) {
      new HandleKeybindsEvent.Post().postEvent();
   }

   @Redirect(
      method = {"handleKeybinds"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/MouseHandler;isMouseGrabbed()Z"
      )}
   )
   private boolean isMouseHandler(MouseHandler mouseHandler2) {
      return MouseUngrabController.INSTANCE.isMouseUngrabbed() || mouseHandler2.isMouseGrabbed();
   }

   @Inject(
      method = {"startAttack"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processCallbackInfoReturnable(CallbackInfoReturnable callbackInfoReturnable) {
      if (this.hitResult != null && !this.player.isHandsBusy() && this.missTime <= 0) {
         if (new ClickInteractionEvent.StartAttack(this.hitResult).postEvent()) {
            callbackInfoReturnable.setReturnValue(false);
         }
      }
   }

   @Inject(
      method = {"startUseItem"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processCallbackInfoDirect(CallbackInfo callbackInfo) {
      if (this.hitResult != null && !this.player.isHandsBusy() && !this.gameMode.isDestroying()) {
         if (new ClickInteractionEvent.StartUseItem(this.hitResult).postEvent()) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(
      method = {"pickBlockOrEntity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopCallbackInfo(CallbackInfo callbackInfo) {
      if (this.hitResult != null) {
         if (new ClickInteractionEvent.PickBlock(this.hitResult).postEvent()) {
            callbackInfo.cancel();
         }
      }
   }

   @Inject(
      method = {"continueAttack"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void processEnabledExtended(boolean flag, CallbackInfo callbackInfo) {
      if (this.hitResult != null && flag && this.missTime <= 0 && !this.player.isUsingItem()) {
         if (new ClickInteractionEvent.ContinueAttack(this.hitResult).postEvent()) {
            callbackInfo.cancel();
         }
      }
   }

   @WrapWithCondition(
      method = {"tick"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/Minecraft;missTime:I",
         opcode = 181
      )}
   )
   private boolean isMinecraft(Minecraft mc, int idx) {
      return idx != 10000 || !MacroLifecycleManager.INSTANCE.hasState() || !(this.gui.screen() instanceof ChatScreen);
   }

   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void processCallbackInfoCached(CallbackInfo callbackInfo) {
      if (MacroLifecycleManager.INSTANCE.hasState() && this.gui.screen() instanceof ChatScreen && this.gui.overlay() == null) {
         this.handleKeybinds();
         if (this.missTime > 0) {
            this.missTime--;
         }
      }
   }

   @ModifyArg(
      method = {"handleKeybinds"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;continueAttack(Z)V"
      )},
      index = 0
   )
   private boolean isEnabled(boolean flag, @Local(name = {"instantAttack"}) boolean flag2) {
      return MacroLifecycleManager.INSTANCE.hasState() && this.gui.screen() instanceof ChatScreen ? flag || !flag2 && this.options.keyAttack.isDown() : flag;
   }

   @ModifyExpressionValue(
      method = {"handleKeybinds"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/MouseHandler;isMouseGrabbed()Z"
      )}
   )
   private boolean isEnabled(boolean flag) {
      return !MacroLifecycleManager.INSTANCE.hasState() ? flag : flag || this.gui.screen() == null || this.gui.screen() instanceof ChatScreen;
   }
}
