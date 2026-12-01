package zip.nebula.client.mixins.hud;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.ChatComponent.DisplayMode;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;

import zip.nebula.client.mixins.duck.ChatComponentAccess;
@Mixin({ChatComponent.class})
public abstract class MixinChatComponentScroll implements ChatComponentAccess {
   @Final
   @Shadow
   private List allMessages;
   @Shadow
   private int chatScrollbarPos;
   @Shadow
   private boolean newMessageSinceScroll;

   @Shadow
   protected abstract void refreshTrimmedMessages();

   @Shadow
   public abstract void scrollChat(int idx);

   @Inject(
      method = {"extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;IIILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopGuiGraphics(GuiGraphicsExtractor graphics, Font font, int idx, int index, int offset, DisplayMode displayMode, boolean flag, CallbackInfo callbackInfo) {
      if (CustomChatFeature.matchesChatComponent((ChatComponent)(Object)this, graphics, idx, displayMode)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"scrollChat"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void stopCount(int idx, CallbackInfo callbackInfo) {
      if (CustomChatFeature.matchesCount(idx)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"resetChatScroll"},
      at = {@At("HEAD")}
   )
   private void processCallbackInfo(CallbackInfo callbackInfo) {
      CustomChatFeature.updateState();
   }

   @Override
   public void nebula$refreshTrimmedMessages() {
      int chatScrollbarPos2 = this.chatScrollbarPos;
      boolean newMessageSinceScroll2 = this.newMessageSinceScroll;
      this.refreshTrimmedMessages();
      this.chatScrollbarPos = chatScrollbarPos2;
      this.newMessageSinceScroll = newMessageSinceScroll2;
      this.scrollChat(0);
   }

   @Override
   public void nebula$deleteContains(String str) {
      int idx = Math.min(15, this.allMessages.size());
      List list = this.allMessages.subList(0, idx);
      boolean flag = list.removeIf(((java.util.function.Predicate) guiMessage -> MixinChatComponentScroll.matchesText(str, (GuiMessage) guiMessage)));
      if (flag) {
         this.refreshTrimmedMessages();
      }
   }

   public static boolean matchesText(String str, GuiMessage guiMessage) {
      return guiMessage.content().getString().contains(str);
   }
}
