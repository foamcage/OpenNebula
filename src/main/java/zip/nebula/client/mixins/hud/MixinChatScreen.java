package zip.nebula.client.mixins.hud;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.ActiveTextCollector.ClickableStyleFinder;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ChatComponent.DisplayMode;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.visuals.hud.ChatFilterTab;
import zip.nebula.client.feature.visuals.hud.ChatSuggestionsBridge;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.ui.hud.core.HudOverlayInputHandler;
import zip.nebula.client.ui.widget.core.ChatScrollbar;

@Mixin({ChatScreen.class})
public abstract class MixinChatScreen extends Screen {
   @Shadow
   protected EditBox input;
   @Shadow
   private CommandSuggestions commandSuggestions;

   protected MixinChatScreen(Component component) {
      super(component);
   }

   @Inject(
      method = {"handleChatInput(Ljava/lang/String;Z)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopText(String str, boolean flag, CallbackInfo callbackInfo) {
      if (new ChatEvent.ChatSend(str).postEvent()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"init"},
      at = {@At("TAIL")}
   )
   private void renderCallbackInfo(CallbackInfo callbackInfo) {
      this.addRenderableWidget(HudOverlayInputHandler.INSTANCE.getDefaultBridge());
   }

   @Inject(
      method = {"init"},
      at = {@At("TAIL")}
   )
   private void renderCallbackInfoPrimary(CallbackInfo callbackInfo) {
      this.addRenderableWidget(ChatFilterTab.INSTANCE);
      this.addRenderableWidget(ChatScrollbar.INSTANCE);
   }

   @WrapOperation(
      method = {"extractRenderState"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"
      )}
   )
   private void processGuiGraphics(GuiGraphicsExtractor graphics, int idx, int index, int offset, int step, int cursor, Operation operation) {
      if (CustomChatFeature.matchesEditBox(this.input)) {
         ChatSuggestionsBridge.processCommandSuggestions(this.commandSuggestions, graphics);
      } else {
         operation.call(graphics, idx, index, offset, step, cursor);
      }
   }

   @WrapWithCondition(
      method = {"extractRenderState"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/CommandSuggestions;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"
      )}
   )
   private boolean isCommandSuggestions(CommandSuggestions commandSuggestions2, GuiGraphicsExtractor graphics, int idx, int index) {
      return !CustomChatFeature.isReady();
   }

   @WrapWithCondition(
      method = {"mouseClicked"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/components/ChatComponent;captureClickableText(Lnet/minecraft/client/gui/ActiveTextCollector;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V"
      )}
   )
   private boolean isChatComponent(ChatComponent chatComponent, ActiveTextCollector activeTextCollector, int idx, int index, DisplayMode displayMode) {
      return !CustomChatFeature.isReady();
   }

   @WrapOperation(
      method = {"mouseClicked"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/ActiveTextCollector$ClickableStyleFinder;result()Lnet/minecraft/network/chat/Style;"
      )}
   )
   private Style resolveTextStyle(ClickableStyleFinder clickableStyleFinder, Operation operation, @Local(argsOnly = true) MouseButtonEvent mouseButtonEvent) {
      return !CustomChatFeature.isReady() ? (Style)operation.call(clickableStyleFinder) : CustomChatFeature.resolveStyleForDistance(mouseButtonEvent.x(), mouseButtonEvent.y());
   }
}
