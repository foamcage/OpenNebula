package zip.nebula.client.mixins.hud;

import java.util.List;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ChatComponent.class})
public interface MixinChatComponent {
   @Accessor("trimmedMessages")
   List nebulaClient$getTrimmedMessages();

   @Accessor("QUEUE_EXPAND_TEXT_STYLE")
   static Style nebulaClient$getQueueExpandTextStyle() {
      throw new AssertionError();
   }

   @Accessor("RESTRICTED_CHAT_MESSAGE")
   static Component nebulaClient$getRestrictedChatMessage() {
      throw new AssertionError();
   }
}
