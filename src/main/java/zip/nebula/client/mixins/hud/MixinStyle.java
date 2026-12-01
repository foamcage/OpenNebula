package zip.nebula.client.mixins.hud;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import zip.nebula.client.feature.visuals.NickProtectFormatter;
import zip.nebula.client.ui.text.DynamicTextEffect;

import zip.nebula.client.mixins.duck.StyleTextEffectAccess;
@Mixin({Style.class})
public abstract class MixinStyle implements StyleTextEffectAccess {
   @Unique
   private DynamicTextEffect clientInterface;
   @Unique
   private NickProtectFormatter.LabelHolder nestedState;

   @Shadow
   @Nullable
   public abstract TextColor getColor();

   @Shadow
   @Nullable
   public abstract Integer getShadowColor();

   @Nullable
   @Override
   public DynamicTextEffect nebula$getDynamicTextEffect() {
      return this.clientInterface;
   }

   @Override
   public void nebula$setDynamicTextEffect(@Nullable DynamicTextEffect clientInterface2) {
      this.clientInterface = clientInterface2;
   }

   @Override
   public NickProtectFormatter.LabelHolder nebula$getNickMark() {
      return this.nestedState;
   }

   @Override
   public void nebula$setNickMark(NickProtectFormatter.LabelHolder nestedState2) {
      this.nestedState = nestedState2;
   }

   @Unique
   private Style resolveTextStyle(Style style) {
      if (style != (Object)this && style != Style.EMPTY) {
         if (this.clientInterface != null) {
            ((StyleTextEffectAccess)(Object)(style)).nebula$setDynamicTextEffect(this.clientInterface);
         }

         if (this.nestedState != null) {
            ((StyleTextEffectAccess)(Object)(style)).nebula$setNickMark(this.nestedState);
         }
      }

      return style;
   }

   @ModifyReturnValue(
      method = {"withColor(Lnet/minecraft/network/chat/TextColor;)Lnet/minecraft/network/chat/Style;"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyle(Style style, @Nullable TextColor textColor) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"withShadowColor"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleAlt(Style style, int idx) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"withBold"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleExtra(Style style, @Nullable Boolean boolVal) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"withItalic"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStylePrimary(Style style, @Nullable Boolean boolVal) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"withUnderlined"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleSecondary(Style style, @Nullable Boolean boolVal) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"withStrikethrough"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleAlternate(Style style, @Nullable Boolean boolVal) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"withObfuscated"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleFallback(Style style, @Nullable Boolean boolVal) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"withClickEvent"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleEntry(Style style, @Nullable ClickEvent clickEvent) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"withHoverEvent"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleItem(Style style, @Nullable HoverEvent hoverEvent) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"withInsertion"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleData(Style style, @Nullable String str) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"withFont"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleState(Style style, @Nullable FontDescription fontDescription) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"applyFormat"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleHelper(Style style, ChatFormatting chatFormatting) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"applyLegacyFormat"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStylePrimaryAlt(Style style, ChatFormatting chatFormatting) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"applyFormats"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleImpl(Style style, ChatFormatting[] chatFormattings) {
      return this.resolveTextStyle(style);
   }

   @ModifyReturnValue(
      method = {"applyTo"},
      at = {@At("RETURN")}
   )
   private Style resolveTextStyleVariant(Style style, Style style2) {
      if (style == Style.EMPTY) {
         return style;
      } else {
         DynamicTextEffect clientInterface2 = this.clientInterface;
         if (clientInterface2 == null && this.getColor() == null && this.getShadowColor() == null) {
            clientInterface2 = ((StyleTextEffectAccess)(Object)(style2)).nebula$getDynamicTextEffect();
         }

         if (clientInterface2 != null) {
            ((StyleTextEffectAccess)(Object)(style)).nebula$setDynamicTextEffect(clientInterface2);
         }

         if (this.nestedState != null && style != (Object)this) {
            ((StyleTextEffectAccess)(Object)(style)).nebula$setNickMark(this.nestedState);
         }

         return style;
      }
   }
}
