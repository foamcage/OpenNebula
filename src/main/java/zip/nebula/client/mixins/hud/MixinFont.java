package zip.nebula.client.mixins.hud;

import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import zip.nebula.client.feature.visuals.NickProtectFormatter;
import zip.nebula.client.ui.font.AnimatedTextStyleWrapper;

@Mixin({Font.class})
public class MixinFont {
   @ModifyVariable(
      method = {"prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;"},
      at = {@At("HEAD")},
      argsOnly = true,
      name = {"text"}
   )
   private String resolveText(String str) {
      return NickProtectFormatter.INSTANCE.transformLabel(str);
   }

   @ModifyVariable(
      method = {"prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;"},
      at = {@At("HEAD")},
      argsOnly = true,
      name = {"text"}
   )
   private FormattedCharSequence resolveFormattedCharSequence(FormattedCharSequence formattedCharSequence) {
      return AnimatedTextStyleWrapper.INSTANCE.wrapIfAnimated(NickProtectFormatter.INSTANCE.transformFormattedCharSequence(formattedCharSequence));
   }

   @ModifyVariable(
      method = {"prepare8xTextOutline"},
      at = {@At("HEAD")},
      argsOnly = true,
      name = {"str"}
   )
   private FormattedCharSequence resolveFormattedCharSequencePrimary(FormattedCharSequence formattedCharSequence) {
      return AnimatedTextStyleWrapper.INSTANCE.wrapIfAnimated(NickProtectFormatter.INSTANCE.transformFormattedCharSequence(formattedCharSequence));
   }

   @ModifyVariable(
      method = {"width(Ljava/lang/String;)I"},
      at = {@At("HEAD")},
      argsOnly = true,
      name = {"str"}
   )
   private String resolveTextPrimary(String str) {
      return NickProtectFormatter.INSTANCE.transformLabel(str);
   }

   @ModifyVariable(
      method = {"width(Lnet/minecraft/network/chat/FormattedText;)I"},
      at = {@At("HEAD")},
      argsOnly = true,
      name = {"text"}
   )
   private FormattedText resolveCachedFormattedText(FormattedText formattedText) {
      return NickProtectFormatter.INSTANCE.transformFormattedText(formattedText);
   }

   @ModifyVariable(
      method = {"width(Lnet/minecraft/util/FormattedCharSequence;)I"},
      at = {@At("HEAD")},
      argsOnly = true,
      name = {"text"}
   )
   private FormattedCharSequence resolveFormattedCharSequenceSecondary(FormattedCharSequence formattedCharSequence) {
      return NickProtectFormatter.INSTANCE.transformFormattedCharSequence(formattedCharSequence);
   }
}
