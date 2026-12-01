package zip.nebula.client.ui.compose.runtime;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.text.InlineTextContentKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.text.AnnotatedString.Builder;
import androidx.compose.ui.text.SpanStyle;
import androidx.compose.ui.text.font.FontStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextDecoration;
import androidx.compose.ui.text.style.TextDecoration.Companion;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.text.StringsKt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.ui.font.MinecraftLine;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.DynamicTextStyleHelper;
import zip.nebula.client.util.text.LegacyColorTextParser;
import zip.nebula.client.util.text.TextRun;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSink;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
public final class MinecraftTextRenderer {
   public static final CharSequence extractRunText(TextRun textRun) {
      return textRun.getText();
   }

   public static final void appendCodePointOrInline(Function2 block, TextRun textRun, Builder builder, int idx) {
      String str = (String)block.invoke(textRun, idx);
      char[] chs = Character.toChars(idx);
      String text = new String(chs);
      if (str == null) {
         builder.append(text);
      } else {
         InlineTextContentKt.appendInlineContent(builder, str, text);
      }
   }

   private static final void parseLegacyFormattedString(List list, String str, TextRun textRun) {
      ObjectRef objectRef = new ObjectRef();
      objectRef.element = textRun;
      StringBuilder sb = new StringBuilder();
      int idx = 0;

      while (idx < str.length()) {
         if (str.charAt(idx) != 167) {
            sb.append(str.charAt(idx++));
         } else {
            Character orNull = StringsKt.getOrNull(str, idx + 1);
            ChatFormatting chatFormatting;
            if (orNull != null) {
               char ch = orNull;
               chatFormatting = ChatFormatting.getByCode(Character.toLowerCase(ch));
            } else {
               chatFormatting = null;
            }

            ChatFormatting chatFormatting2 = chatFormatting;
            idx += 2;
            if (chatFormatting2 != null) {
               flushRunBuffer(list, objectRef, sb);

               objectRef.element = switch (chatFormatting2) {
                  case RESET -> textRun;
                  case BOLD -> TextRun.copyWithDefaults((TextRun)objectRef.element, null, null, true, false, false, false, null, 123, null);
                  case ITALIC -> TextRun.copyWithDefaults((TextRun)objectRef.element, null, null, false, true, false, false, null, 119, null);
                  case UNDERLINE -> TextRun.copyWithDefaults((TextRun)objectRef.element, null, null, false, false, true, false, null, 111, null);
                  case STRIKETHROUGH -> TextRun.copyWithDefaults((TextRun)objectRef.element, null, null, false, false, false, true, null, 95, null);
                  case OBFUSCATED -> (TextRun)objectRef.element;
                  default -> {
                     TextColor textColor = TextColor.fromLegacyFormat(chatFormatting2);
                     yield new TextRun("", textColor != null ? textColor.getValue() : null);
                  }
               };
            }
         }
      }

      flushRunBuffer(list, objectRef, sb);
   }

   public static final List parseFormattedString(String str) {
      return parseFormattedCharSequence(LegacyColorTextParser.invokeWithDefaults(LegacyColorTextParser.INSTANCE, str, null, 2, null));
   }

   public static final void renderMinecraftLine(MinecraftLine minecraftLine, float floatVal, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(-811158652);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(minecraftLine) : composer2.changedInstance(minecraftLine)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changed(floatVal) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(modifier) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         if ((defaultFlags & 4) != 0) {
            modifier = Modifier.Companion;
         }

         int count = minecraftLine.getCount();
         float dpSize = ComposeUnits.dp(floatVal * (float)count + 0.0F);
         count = minecraftLine.getCountAlt();
         Modifier modifier2 = ComposeLayout.sizeWH(modifier, dpSize, ComposeUnits.dp(floatVal * (float)count + 0.0F));
         boolean matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(minecraftLine);
         Object obj = composer2.rememberedValue();
         Object item;
         if (!matched && obj != Composer.Companion.getEmpty()) {
            item = obj;
         } else {
            Modifier modifier3 = modifier2;
            Function3 content = (graphics, number, number2) -> MinecraftTextRenderer.drawMinecraftLineCanvas(minecraftLine, (GuiGraphicsExtractor) graphics, ((java.lang.Number) number).floatValue(), ((java.lang.Number) number2).floatValue());
            modifier2 = modifier3;
            Function3 content2 = content;
            composer2.updateRememberedValue(content2);
            item = content2;
         }

         BoxKt.Box(ComposeGuiBridge.resolveModifierAlt(modifier2, (Function3)item), composer2, 0);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MinecraftTextRenderer.recomposeMinecraftLine(minecraftLine, floatVal, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final void appendOrMergeRun(List list, TextRun textRun, CharSequence str) {
      if (str.length() != 0) {
         TextRun textRun2 = (TextRun)CollectionsKt.lastOrNull(list);
         if (textRun2 != null && Objects.equals(TextRun.copyWithDefaults(textRun2, "", null, false, false, false, false, null, 126, null), textRun)) {
            list.set(
               CollectionsKt.getLastIndex(list),
               TextRun.copyWithDefaults(textRun2, textRun2.getText() + str, null, false, false, false, false, null, 126, null)
            );
         } else {
            Boolean.valueOf(list.add(TextRun.copyWithDefaults(textRun, str.toString(), null, false, false, false, false, null, 126, null)));
         }
      }
   }

   private static final TextRun styleToTextRun(Style style) {
      TextColor color = style.getColor();
      return new TextRun(
         "",
         color != null ? color.getValue() : null,
         style.isBold(),
         style.isItalic(),
         style.isUnderlined(),
         style.isStrikethrough(),
         DynamicTextStyleHelper.getDynamicTextEffect(style)
      );
   }

   public static final List parseComponent(Component component) {
      ArrayList list = new ArrayList();
      component.visit(new FormattedText.StyledContentConsumer() {
         @Override
         public java.util.Optional accept(Style style, java.lang.String str) {
            try {
               return MinecraftTextRenderer.visitComponentSegment(list, style, str);
            } catch (Throwable _t) {
               throw KotlinResultUtils.sneakyThrow(_t);
            }
         }
      }, Style.EMPTY);
      return list;
   }

   public static final Optional visitComponentSegment(ArrayList list, Style style, String str) {
      parseLegacyFormattedString(list, str, styleToTextRun(style));
      return Optional.empty();
   }

   public static final Unit drawMinecraftLineCanvas(MinecraftLine minecraftLine, GuiGraphicsExtractor graphics, float floatVal, float floatVal2) {
      Matrix3x2fStack matrix3x2fStack = graphics.pose();
      matrix3x2fStack.pushMatrix();
      matrix3x2fStack.scale(floatVal / (float)minecraftLine.getCount());
      graphics.text(MinecraftAccessor.getInstance().font, minecraftLine.getFormattedCharSequence(), 0, 0, -1, minecraftLine.isShadow());
      matrix3x2fStack.popMatrix();
      return Unit.INSTANCE;
   }

   public static final List parseFormattedCharSequence(FormattedCharSequence formattedCharSequence) {
      ArrayList list = new ArrayList();
      formattedCharSequence.accept(((FormattedCharSink) (arg, style, idx) -> MinecraftTextRenderer.acceptFormattedChar(list, arg, style, idx)));
      return list;
   }

   public static final String joinRunsToPlainText(List list) {
      return KotlinStringUtils.joinToString(list, "", ((kotlin.jvm.functions.Function1) textRun -> MinecraftTextRenderer.extractRunText((TextRun) textRun)));
   }

   private static final void flushRunBuffer(List list, ObjectRef objectRef, StringBuilder stringBuilder) {
      appendOrMergeRun(list, (TextRun)objectRef.element, stringBuilder);
      StringsKt.clear(stringBuilder);
   }

   public static final AnnotatedString toAnnotatedString(List list, FontWeight fontWeight, Function2 block, Function1 callback) {
      Builder builder = KotlinReflectBridge.newSynthetic(Builder.class, "(IILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, 1, null);
      Builder builder2 = builder;

      for (TextRun textRun : ((Iterable<TextRun>)(list))) {
         TextDecoration textDecoration;
         if (textRun.isUnderlined() && textRun.isStrikethrough()) {
            Companion Companion = TextDecoration.Companion;
            TextDecoration[] textDecorations = new TextDecoration[]{TextDecoration.Companion.getUnderline(), TextDecoration.Companion.getLineThrough()};
            textDecoration = Companion.combine(CollectionsKt.listOf(textDecorations));
         } else {
            textDecoration = textRun.isUnderlined() ? TextDecoration.Companion.getUnderline() : (textRun.isStrikethrough() ? TextDecoration.Companion.getLineThrough() : null);
         }

         TextDecoration textDecoration2 = textDecoration;
         SpanStyle spanStyle = KotlinReflectBridge.newSynthetic(SpanStyle.class, "(Landroidx/compose/ui/text/style/TextForegroundStyle;JLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/PlatformSpanStyle;Landroidx/compose/ui/graphics/drawscope/DrawStyle;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeGraphics.colorUnbox((Color)callback.invoke(textRun)), 0L, textRun.isBold() ? fontWeight : null, textRun.isItalic() ? ComposeTextUnitReflectBridge.FontStyle_box_impl(ComposeTextUnitReflectBridge.FontStyle$Companion_getItalic___LCdwA(FontStyle.Companion)) : null, null, null, null, 0L, null, null, null, 0L, textDecoration2, null, null, null, 61426, null);
         Builder builder3 = builder2;
         int idx = builder2.pushStyle(spanStyle);

         try {
            if (block == null) {
               builder3.append(textRun.getText());
            } else {
               textRun.getText().codePoints().forEach(((java.util.function.IntConsumer) arg -> MinecraftTextRenderer.appendCodePointOrInline(block, textRun, builder3, arg)));
            }

         } finally {
            builder2.pop(idx);
         }
      }

      return builder.toAnnotatedString();
   }

   public static final Unit recomposeMinecraftLine(MinecraftLine minecraftLine, float floatVal, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderMinecraftLine(minecraftLine, floatVal, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final boolean acceptFormattedChar(ArrayList list, int idx, Style style, int index) {
      List list2 = list;
      TextRun textRun = styleToTextRun(style);
      char[] chs = Character.toChars(index);
      appendOrMergeRun(list2, textRun, new String(chs));
      return true;
   }

   public static AnnotatedString toAnnotatedStringDefault(List list, FontWeight fontWeight, Function2 block, Function1 callback, int idx, Object obj) {
      if ((idx & 1) != 0) {
         fontWeight = FontWeight.Companion.getBold();
      }

      if ((idx & 2) != 0) {
         block = null;
      }

      return toAnnotatedString(list, fontWeight, block, callback);
   }

   public static final Component toMinecraftComponent(List list) {
      MutableComponent mutableComponent = Component.empty();
      MutableComponent mutableComponent2 = mutableComponent;

      for (TextRun textRun : ((Iterable<TextRun>)(list))) {
         Style EMPTY = Style.EMPTY;
         Integer color = textRun.getColor();
         TextColor textColor;
         if (color != null) {
            int idx = color.intValue();
            Style style = EMPTY;
            textColor = TextColor.fromRgb(idx);
            EMPTY = style;
         } else {
            textColor = null;
         }

         Style style2 = EMPTY.withColor(textColor)
            .withBold(textRun.isBold())
            .withItalic(textRun.isItalic())
            .withUnderlined(textRun.isUnderlined())
            .withStrikethrough(textRun.isStrikethrough());
         Style style3 = DynamicTextStyleHelper.withDynamicTextEffect(style2, textRun.getEffect());
         mutableComponent2.append(Component.literal(textRun.getText()).setStyle(style3));
      }

      return mutableComponent;
   }

   public static final boolean isPrivateUseCodePoint(int idx) {
      return Character.getType(idx) == 18;
   }

   
}
