package zip.nebula.client.ui.hud.overlay;

import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.Map;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.ui.text.DynamicTextEffect;
import zip.nebula.client.util.text.TextRun;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class ScoreboardColorPalette {
   public final long timestamp;
   public final long timestampPrimary;
   public final Map lookupMap;

   public final long resolveTimestampForTextRun(TextRun textRun, boolean flag, DynamicTextContext dynamicTextContext) {
      DynamicTextEffect effect = textRun.getEffect();
      if (effect == null) {
         return this.resolveTimestampForIndex(textRun.getColor(), flag);
      } else {
         DynamicTextEffect dynamicTextEffect = effect;
         return ColorKt.Color(0xFF000000 | (dynamicTextContext != null ? dynamicTextEffect.computeColorArgb(dynamicTextContext) : dynamicTextEffect.getFallbackColor()));
      }
   }

   public final long resolveTimestampForIndex(Integer intVal, boolean flag) {
      long val;
      if (intVal == null) {
         val = flag ? this.timestampPrimary : this.timestamp;
      } else {
         Color color = (Color)this.lookupMap.get(intVal);
         val = color != null ? ComposeGraphics.colorUnbox(color) : ColorKt.Color(0xFF000000 | intVal);
      }

      return val;
   }

   public final int resolveCountForTextRun(TextRun textRun, boolean flag) {
      return ComposeGraphicsReflectBridge.ColorKt_toArgb_8_81llA(computeTimestamp(this, textRun, flag, null, 4, null)) & 16777215;
   }

   public ScoreboardColorPalette(long longVal, long longVal2, Map map, DefaultConstructorMarker defaultMarker) {
      this(longVal, longVal2, map);
   }

   public ScoreboardColorPalette(long timestamp2, long timestampPrimary2, Map lookupMap2) {
      this.timestamp = timestamp2;
      this.timestampPrimary = timestampPrimary2;
      this.lookupMap = lookupMap2;
   }

   public static long computeTimestamp(ScoreboardColorPalette scoreboardColorPalette, TextRun textRun, boolean flag, DynamicTextContext dynamicTextContext, int idx, Object obj) {
      if ((idx & 4) != 0) {
         dynamicTextContext = null;
      }

      return scoreboardColorPalette.resolveTimestampForTextRun(textRun, flag, dynamicTextContext);
   }
}
