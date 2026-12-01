package zip.nebula.client.mixins.hud;

import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import zip.nebula.client.feature.visuals.NickProtectFormatter;

@Mixin({StringSplitter.class})
public class MixinStringSplitter {
   @ModifyVariable(
      method = {"splitLines(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/network/chat/Style;Ljava/util/function/BiConsumer;)V"},
      at = {@At("HEAD")},
      argsOnly = true,
      name = {"input"}
   )
   private FormattedText resolveCachedFormattedText(FormattedText formattedText) {
      return NickProtectFormatter.INSTANCE.transformFormattedTextPrimary(formattedText);
   }

   @ModifyVariable(
      method = {"headByWidth"},
      at = {@At("HEAD")},
      argsOnly = true,
      name = {"text"}
   )
   private FormattedText resolveCachedFormattedTextPrimary(FormattedText formattedText) {
      return NickProtectFormatter.INSTANCE.transformFormattedTextPrimary(formattedText);
   }
}
