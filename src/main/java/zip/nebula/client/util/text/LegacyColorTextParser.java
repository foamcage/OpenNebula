package zip.nebula.client.util.text;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import zip.nebula.client.ui.font.AnimatedGradientEffect;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.ui.text.DynamicTextEffect;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class LegacyColorTextParser {
   public static final LegacyColorTextParser INSTANCE = new LegacyColorTextParser();

   private Pair resolvePair(String str, int idx) {
      if (idx + 1 < str.length() && str.charAt(idx) == 167 && str.charAt(idx + 1) == '#') {
         int index = idx + 2;
         if (index >= str.length()) {
            return null;
         } else if (str.charAt(index) == 167) {
            return this.resolvePairPrimary(str, index);
         } else {
            for (int i = index; i < str.length(); i++) {
               char ch = str.charAt(i);
               if (ch == '#') {
                  String text = str.substring(index, i);
                  Integer parsedInt = StringsKt.toIntOrNull(text, 16);
                  if (parsedInt != null) {
                     int index2 = parsedInt;
                     return new Pair(index2 & 16777215, i + 1);
                  }

                  return null;
               }

               if (ch == 167 && i + 1 < str.length() && str.charAt(i + 1) == '/') {
                  String text2 = str.substring(index, i);
                  Integer parsedInt2 = StringsKt.toIntOrNull(text2, 16);
                  if (parsedInt2 != null) {
                     int index3 = parsedInt2;
                     return new Pair(index3 & 16777215, i + 2);
                  }

                  return null;
               }

               if (!('0' <= ch) || (ch >= ':')) {
                  char ch2 = Character.toLowerCase(ch);
                  if (!('a' <= ch2) || (ch2 >= 'g')) {
                     break;
                  }
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   public final RichFormattedCharSequence resolveText(String str, Style style) {
      RichFormattedCharSequence.PreparedText preparedText = new RichFormattedCharSequence.PreparedText();
      Style style2 = style;
      boolean flag = false;
      boolean matched = false;
      int idx = 0;
      int index = 0;
      int index2 = 0;
      int index3 = 0;
      int index4 = 0;

      while (index4 < str.length()) {
         if (str.charAt(index4) == 167 && index4 + 1 < str.length()) {
            char ch = Character.toLowerCase(str.charAt(index4 + 1));
            if (ch == '#') {
               Pair pair = this.resolvePair(str, index4);
               if (pair != null) {
                  style2 = Style.EMPTY.withColor(((Number)pair.getFirst()).intValue());
                  flag = false;
                  matched = false;
                  index4 = ((Number)pair.getSecond()).intValue();
               } else {
                  index4 += 2;
               }
            } else if (ch == '/') {
               index4 += 2;
            } else if (ch == 'p') {
               flag = true;
               matched = false;
               style2 = style;
               index4 += 2;
            } else if (ch == 'g') {
               Pair pair2 = this.resolvePair(str, index4 + 2);
               if (pair2 == null) {
                  pair2 = this.resolvePairPrimary(str, index4 + 2);
               }

               Pair pair3 = pair2;
               if (pair3 != null) {
                  pair2 = this.resolvePair(str, ((Number)pair3.getSecond()).intValue());
                  if (pair2 == null) {
                     pair2 = this.resolvePairPrimary(str, ((Number)pair3.getSecond()).intValue());
                  }

                  Pair pair4 = pair2;
                  if (pair4 != null) {
                     idx = ((Number)pair3.getFirst()).intValue();
                     index = ((Number)pair4.getFirst()).intValue();
                     index3 = this.resolveCount(str, ((Number)pair4.getSecond()).intValue());
                     index2 = 0;
                     matched = true;
                     flag = false;
                     index4 = ((Number)pair4.getSecond()).intValue();
                     continue;
                  }
               }

               index4 += 2;
            } else if ((('0' <= ch) && (ch < ':')) || (('a' <= ch) && (ch < 'g'))) {
               ChatFormatting byCode = ChatFormatting.getByCode(ch);
               if (byCode != null) {
                  style2 = Style.EMPTY.withColor(TextColor.fromLegacyFormat(byCode));
               }

               flag = false;
               matched = false;
               index4 += 2;
            } else if (ch == 'l') {
               style2 = style2.withBold(true);
               index4 += 2;
            } else if (ch == 'o') {
               style2 = style2.withItalic(true);
               index4 += 2;
            } else if (ch == 'n') {
               style2 = style2.withUnderlined(true);
               index4 += 2;
            } else if (ch == 'm') {
               style2 = style2.withStrikethrough(true);
               index4 += 2;
            } else if (ch == 'k') {
               style2 = style2.withObfuscated(true);
               index4 += 2;
            } else if (ch == 'r') {
               style2 = style;
               flag = false;
               matched = false;
               index4 += 2;
            } else {
               index4 += 2;
            }
         } else {
            Style style3;
            if (flag) {
               style3 = DynamicTextStyleHelper.withDynamicTextEffect(style2, new LegacyColorTextParser.ChromaTextEffect(preparedText.getCount()));
            } else if (matched && index3 > 0) {
               Integer[] intVals = new Integer[]{idx, index};
               style3 = DynamicTextStyleHelper.withDynamicTextEffect(style2, new AnimatedGradientEffect(CollectionsKt.listOf(intVals), index2++, index3));
            } else {
               style3 = style2;
            }

            Style style4 = style3;
            preparedText.processTextStyle(style4, str.charAt(index4));
            index4++;
         }
      }

      return preparedText.getState();
   }

   public static RichFormattedCharSequence invokeWithDefaults(LegacyColorTextParser legacyColorTextParser, String str, Style style, int idx, Object obj) {
      if ((idx & 2) != 0) {
         style = Style.EMPTY;
      }

      return legacyColorTextParser.resolveText(str, style);
   }

   private Pair resolvePairPrimary(String str, int idx) {
      int index = idx;
      int index2 = 0;

      for (int i = 0; index + 1 < str.length(); index += 2) {
         if (str.charAt(index) != 167) {
            return null;
         }

         char ch = Character.toLowerCase(str.charAt(index + 1));
         if (ch == '/') {
            if (i != 6 && i != 8) {
               return null;
            }

            return new Pair(index2 & 16777215, index + 2);
         }

         int index3 = KotlinReflectBridge.StringsKt_indexOf$default("0123456789abcdef", ch, 0, false, 6, null);
         if (index3 < 0) {
            return null;
         }

         if (++i > 8) {
            return null;
         }

         index2 = index2 << 4 | index3;
      }

      return null;
   }

   private int resolveCount(String str, int idx) {
      int index = 0;
      int index2 = idx;

      while (index2 < str.length()) {
         if (str.charAt(index2) == 167 && index2 + 1 < str.length()) {
            char ch = Character.toLowerCase(str.charAt(index2 + 1));
            if (!KotlinStdlib.containsChar("lonmk", ch, false, 2)) {
               break;
            }

            index2 += 2;
         } else {
            index++;
            index2++;
         }
      }

      return index;
   }

   public final static class ChromaTextEffect implements DynamicTextEffect {
      public final int charIndex;
      public final long periodMs;
      public final long charDelayMs;
      public final boolean animateShadow;
      public final int baseRgb;

      public ChromaTextEffect(int charIndex2, long periodMs2, long charDelayMs2, boolean animateShadow2) {
         this.charIndex = charIndex2;
         this.periodMs = periodMs2;
         this.charDelayMs = charDelayMs2;
         this.animateShadow = animateShadow2;
         this.baseRgb = Color.HSBtoRGB(0.0F, 1.0F, 1.0F) & 16777215;
      }

      public ChromaTextEffect(int idx, long longVal, long longVal2, boolean flag, int index, DefaultConstructorMarker defaultMarker) {
         if ((index & 2) != 0) {
            longVal = 3000L;
         }

         if ((index & 4) != 0) {
            longVal2 = 80L;
         }

         if ((index & 8) != 0) {
            flag = false;
         }

         this(idx, longVal, longVal2, flag);
      }

      @Override
      public int getFallbackColor() {
         return this.baseRgb;
      }

      @Override
      public int computeColorArgb(DynamicTextContext dynamicTextContext) {
         long val = RangesKt.coerceAtLeast(this.periodMs, 1L);
         long val2 = dynamicTextContext.getTimeMillis() - (long)this.charIndex * this.charDelayMs;
         float amount = (float)DynamicTextStyleHelper.accessPositiveModLong(val2, val) / (float)val;
         return Color.HSBtoRGB(amount, 1.0F, 1.0F) & 16777215;
      }

      @Override
      public Integer resolveDynamicColor(DynamicTextContext dynamicTextContext) {
         return this.animateShadow ? DynamicTextStyleHelper.accessDarkenForShadow(this.computeColorArgb(dynamicTextContext)) : null;
      }

      @Override
      public String toString() {
         boolean animateShadow2 = this.animateShadow;
         long charDelayMs2 = this.charDelayMs;
         long periodMs2 = this.periodMs;
         int charIndex2 = this.charIndex;
         return "ChromaTextEffect(charIndex=" + charIndex2 + ", periodMs=" + periodMs2 + ", charDelayMs=" + charDelayMs2 + ", animateShadow=" + animateShadow2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.charIndex);
         idx = idx * 31 + Long.hashCode(this.periodMs);
         idx = idx * 31 + Long.hashCode(this.charDelayMs);
         return idx * 31 + Boolean.hashCode(this.animateShadow);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof LegacyColorTextParser.ChromaTextEffect)) {
            return false;
         } else {
            LegacyColorTextParser.ChromaTextEffect chromaTextEffect = (LegacyColorTextParser.ChromaTextEffect)other;
            if (this.charIndex != chromaTextEffect.charIndex) {
               return false;
            } else if (this.periodMs != chromaTextEffect.periodMs) {
               return false;
            } else {
               return !(this.charDelayMs != chromaTextEffect.charDelayMs) && (this.animateShadow == chromaTextEffect.animateShadow);
            }
         }
      }
   
      public ChromaTextEffect(int idx) {
         this(idx, 0L, 0L, false, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
