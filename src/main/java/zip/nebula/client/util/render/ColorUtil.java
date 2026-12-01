package zip.nebula.client.util.render;

import java.awt.Color;
import java.util.Arrays;
import kotlin.ResultKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
public final class ColorUtil {
   public static final Color withAlpha(Color color, int idx) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), RangesKt.coerceIn(idx, 0, 255));
   }

   public static final Color colorFromHash(String str) {
      if (str.length() != 0 && !StringsKt.isBlank(str)) {
         int idx = 0;
         int index = 0;

         for (int i = str.length(); index < i; index++) {
            char ch = str.charAt(index);
            idx = ch + (idx << 5) - idx;
            idx &= idx;
         }

         int[] idxs = new int[]{0, 0, 0};
         int[] idxs2 = idxs;

         for (int j = 0; j < 3; j++) {
            idxs2[j] = idx >> j * 8 & 0xFF;
         }

         return new Color(idxs2[0], idxs2[1], idxs2[2]);
      } else {
         return Color.WHITE;
      }
   }

   public static final Color parseHexColor(String str) {
      String text = str;

      Object obj;
      try {
         obj = KotlinResultUtils.of(new Color(Integer.parseUnsignedInt(StringsKt.removePrefix(text, "#"), 16), StringsKt.removePrefix(text, "#").length() > 6));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      return (Color)(KotlinResultUtils.isFailure(obj) ? null : obj);
   }

   public static final String toHexArgb(Color color) {
      String str = "%02X";
      Object[] objs = new Object[]{color.getRed()};
      String formatted = String.format(str, objs);
      String text = "%02X";
      Object[] objs2 = new Object[]{color.getGreen()};
      String formatted2 = String.format(text, objs2);
      String text2 = "%02X";
      Object[] objs3 = new Object[]{color.getBlue()};
      str = String.format(text2, objs3);
      String text3 = "%02X";
      Object[] objs4 = new Object[]{color.getAlpha()};
      String formatted3 = String.format(text3, objs4);
      return "#" + formatted3 + formatted + formatted2 + str;
   }
}
