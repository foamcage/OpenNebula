package zip.nebula.client.ui.font;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.foundation.text.InlineTextContent;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.text.Placeholder;
import androidx.compose.ui.text.PlaceholderVerticalAlign;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.TextRun;

public final class MinecraftTextRenderer {
   public final Function1 function;
   public final Map lookupMap;
   public static final int COUNT = 8;

   public final String resolveLabelForTextRun(TextRun textRun, int idx) {
      String str;
      if (zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer.isPrivateUseCodePoint(idx)) {
         Object obj = this.function.invoke(textRun);
         boolean isBold = textRun.isBold();
         Object item = obj;
         str = "icon:" + idx + ":" + item + ":" + isBold;
      } else {
         str = null;
      }

      return str;
   }

   public final Map getLookupMap() {
      return this.lookupMap;
   }

   public static final void processMinecraftTextRenderer(MinecraftTextRenderer minecraftTextRenderer, TextRun textRun, Map map, boolean flag, long longVal, float floatVal, int idx) {
      String text = minecraftTextRenderer.resolveLabelForTextRun(textRun, idx);
      if (text != null) {
         String text2 = text;
         if (!map.containsKey(text2)) {
            char[] chs = Character.toChars(idx);
            MinecraftLine minecraftLine = new MinecraftLine(
               CollectionsKt.listOf(
                  new TextRun(new String(chs), (Integer)minecraftTextRenderer.function.invoke(textRun), textRun.isBold())
               ),
               flag
            );
            int count = minecraftLine.getCount();
            ComposeTextUnitReflectBridge.TextUnitKt_checkArithmetic__R2X_6o(longVal);
            long val = TextUnitKt.pack(ComposeTextUnitReflectBridge.TextUnit_getRawType_impl(longVal), ComposeTextUnitReflectBridge.TextUnit_getValue_impl(longVal) * (float)count);
            count = minecraftLine.getCountAlt();
            ComposeTextUnitReflectBridge.TextUnitKt_checkArithmetic__R2X_6o(longVal);
            map.put(
               text2,
               new InlineTextContent(
                  KotlinReflectBridge.newSynthetic(Placeholder.class, "(JJILkotlin/jvm/internal/DefaultConstructorMarker;)V", val, TextUnitKt.pack(ComposeTextUnitReflectBridge.TextUnit_getRawType_impl(longVal), ComposeTextUnitReflectBridge.TextUnit_getValue_impl(longVal) * (float)count), ComposeTextUnitReflectBridge.PlaceholderVerticalAlign$Companion_getTextCenter_J6kI3mc(PlaceholderVerticalAlign.Companion), null),
                  (((kotlin.jvm.functions.Function3) ComposableLambdaKt.composableLambdaInstance(1099693129, true, ((kotlin.jvm.functions.Function3) (str, composer, number) -> MinecraftTextRenderer.composeContent(minecraftLine, floatVal, (java.lang.String) str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())))))
               )
            );
         }
      }
   }

   public MinecraftTextRenderer(List list, float floatVal, Density density, boolean flag, Function1 callback, DefaultConstructorMarker defaultMarker) {
      this(list, floatVal, density, flag, callback);
   }

   public MinecraftTextRenderer(List list, float floatVal, Density density, boolean flag, Function1 function2) {
      this.function = function2;
      Map mapBuilder = MapsKt.createMapBuilder();
      Map map = mapBuilder;
      long val = ComposeTextUnitReflectBridge.Density_toSp_0xMU5do(density, floatVal);

      for (TextRun textRun : ((Iterable<TextRun>)(list))) {
         textRun.getText().codePoints().forEach(((java.util.function.IntConsumer) arg -> MinecraftTextRenderer.processMinecraftTextRenderer(this, textRun, map, flag, val, floatVal, arg)));
      }

      this.lookupMap = MapsKt.build(mapBuilder);
   }

   public static final Unit composeContent(MinecraftLine minecraftLine, float floatVal, String str, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer.renderMinecraftLine(minecraftLine, floatVal, null, composer, 0, 4);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }
}
