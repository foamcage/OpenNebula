package zip.nebula.client.util.text;
import java.util.Objects;
import kotlin.ranges.RangesKt;
import net.minecraft.network.chat.Style;
import zip.nebula.client.feature.visuals.NickProtectFormatter;
import zip.nebula.client.mixins.duck.StyleTextEffectAccess;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.ui.text.DynamicTextEffect;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class DynamicTextStyleHelper {
   public static final DynamicTextEffect getDynamicTextEffect(Style style) {
      return ((StyleTextEffectAccess)(Object)(style)).nebula$getDynamicTextEffect();
   }

   public static final Style withDynamicTextEffect(Style style, DynamicTextEffect dynamicTextEffect) {
      if (Objects.equals(getDynamicTextEffect(style), dynamicTextEffect)) {
         return style;
      } else {
         Style style2 = style.applyFormats();
         if (style.isEmpty() && dynamicTextEffect != null) {
            style2 = style2.withColor(dynamicTextEffect.getFallbackColor());
         }

         ((StyleTextEffectAccess)(Object)(style2)).nebula$setDynamicTextEffect(dynamicTextEffect);
         return style2;
      }
   }

   public static final float accessPositiveModFloat(float floatVal, float floatVal2) {
      return positiveModFloat(floatVal, floatVal2);
   }

   public static final Style resolveDynamicStyle(Style style, DynamicTextContext dynamicTextContext) {
      DynamicTextEffect dynamicTextEffect = getDynamicTextEffect(style);
      if (dynamicTextEffect == null) {
         return style;
      } else {
         DynamicTextEffect dynamicTextEffect2 = dynamicTextEffect;
         Style style2 = null;
         style2 = style.withColor(dynamicTextEffect2.computeColorArgb(dynamicTextContext));
         Integer intVal = dynamicTextEffect2.resolveDynamicColor(dynamicTextContext);
         if (intVal != null) {
            int idx = intVal.intValue();
            style2 = style2.withShadowColor(idx);
         }

         return style2;
      }
   }

   public static final int accessDarkenForShadow(int idx) {
      return darkenForShadow(idx);
   }

   private static final long positiveModLong(long longVal, long longVal2) {
      long val = longVal % longVal2;
      return val < 0L ? val + longVal2 : val;
   }

   public static final Style withNickMark(Style style, NickProtectFormatter.LabelHolder labelHolder) {
      if (getNickMark(style) == labelHolder) {
         return style;
      } else {
         Style style2 = style.applyFormats();
         ((StyleTextEffectAccess)(Object)(style2)).nebula$setNickMark(labelHolder);
         return style2;
      }
   }

   public static final NickProtectFormatter.LabelHolder getNickMark(Style style) {
      return ((StyleTextEffectAccess)(Object)(style)).nebula$getNickMark();
   }

   private static final float positiveModFloat(float floatVal, float floatVal2) {
      float amount = floatVal % floatVal2;
      return amount < 0.0F ? amount + floatVal2 : amount;
   }

   private static final int lerpRgb(int idx, int offset, float floatVal) {
      float amount = RangesKt.coerceIn(floatVal, 0.0F, 1.0F);
      int index = lerpChannel(idx >> 16 & 0xFF, offset >> 16 & 0xFF, amount);
      int index2 = lerpChannel(idx >> 8 & 0xFF, offset >> 8 & 0xFF, amount);
      int index3 = lerpChannel(idx & 0xFF, offset & 0xFF, amount);
      return index << 16 | index2 << 8 | index3;
   }

   private static final int lerpChannel(int idx, int index, float floatVal) {
      return RangesKt.coerceIn((int)((float)idx + floatVal * (float)(index - idx)), 0, 255);
   }

   private static final int darkenForShadow(int idx) {
      int index = (int)((float)(idx >> 16 & 0xFF) * 0.25F);
      int index2 = (int)((float)(idx >> 8 & 0xFF) * 0.25F);
      int index3 = (int)((float)(idx & 0xFF) * 0.25F);
      return index << 16 | index2 << 8 | index3;
   }

   public static final int accessLerpRgb(int idx, int index, float floatVal) {
      return lerpRgb(idx, index, floatVal);
   }

   public static final long accessPositiveModLong(long longVal, long longVal2) {
      return positiveModLong(longVal, longVal2);
   }
}
