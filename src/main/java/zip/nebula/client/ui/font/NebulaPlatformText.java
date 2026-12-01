package zip.nebula.client.ui.font;

import androidx.compose.ui.text.FontHinting;
import androidx.compose.ui.text.FontRasterizationSettings;
import androidx.compose.ui.text.FontSmoothing;
import androidx.compose.ui.text.ParagraphIntrinsics;
import androidx.compose.ui.text.PlatformParagraph;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.Font;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontFamily.Resolver;
import androidx.compose.ui.text.font.FontFamilyResolver_sikioKt;
import androidx.compose.ui.text.font.FontListFontFamily;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.font.PlatformTypefacesLoader;
import androidx.compose.ui.text.intl.LocaleList;
import androidx.compose.ui.text.platform.PlatformText;
import androidx.compose.ui.text.platform.SystemFont;
import androidx.compose.ui.unit.Density;
import com.ibm.icu.text.BreakIterator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.adapter.PlatformTextAdapter;
import zip.nebula.client.ui.compose.adapter.PlatformTypefacesLoaderAdapter;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NebulaPlatformText extends PlatformTextAdapter {
   public static final NebulaPlatformText INSTANCE = new NebulaPlatformText();
   public static final FontRasterizationSettings fontRasterizationSettings;

   @Override
   public ParagraphIntrinsics createParagraphIntrinsics(String str, TextStyle textStyle, List list, List list2, Density density, Resolver resolver, LocaleList localeList) {
      return new NebulaParagraphIntrinsics(str, textStyle, list2, density, resolver, list);
   }

   public PlatformParagraph createParagraph_4FmOz70(ParagraphIntrinsics paragraphIntrinsics, int idx, int index, long longVal) {
      return new NebulaPlatformParagraph((NebulaParagraphIntrinsics)paragraphIntrinsics, idx, index, longVal, null);
   }

   public PlatformParagraph createParagraph_7BxP_2k(
      String str, TextStyle textStyle, List list, List list2, int idx, int index, long longVal, Density density, Resolver resolver, LocaleList localeList
   ) {
      return new NebulaPlatformParagraph(new NebulaParagraphIntrinsics(str, textStyle, list2, density, resolver, list), idx, index, longVal, null);
   }

   @Override
   public int findFollowingBreak(String str, int idx) {
      BreakIterator characterInstance = BreakIterator.getCharacterInstance();
      characterInstance.setText(str);
      int index = characterInstance.following(RangesKt.coerceIn(idx, 0, str.length()));
      return index == -1 ? str.length() : index;
   }

   @Override
   public int findPrecedingBreak(String str, int idx) {
      BreakIterator characterInstance = BreakIterator.getCharacterInstance();
      characterInstance.setText(str);
      int index = characterInstance.preceding(RangesKt.coerceIn(idx, 0, str.length()));
      return index == -1 ? 0 : index;
   }

   @Override
   public Resolver createFontFamilyResolver() {
      return FontFamilyResolver_sikioKt.createPlatformFontFamilyResolver(NebulaPlatformText.NebulaTypefacesLoader.INSTANCE);
   }

   @Override
   public Resolver createFontFamilyResolver(CoroutineContext context) {
      return FontFamilyResolver_sikioKt.createPlatformFontFamilyResolver(NebulaPlatformText.NebulaTypefacesLoader.INSTANCE, context);
   }

   static {
      FontSmoothing AntiAlias = FontSmoothing.AntiAlias;
      FontHinting None = FontHinting.None;
      fontRasterizationSettings = new FontRasterizationSettings(AntiAlias, None, true, false);
   }

   @Override
   public FontRasterizationSettings getDefaultFontRasterizationSettings() {
      return fontRasterizationSettings;
   }

   public final static class NebulaTypefacesLoader extends PlatformTypefacesLoaderAdapter {
      public static final NebulaPlatformText.NebulaTypefacesLoader INSTANCE = new NebulaPlatformText.NebulaTypefacesLoader();
      public static final Object value = null;
      public static final Object activeValue = Unit.INSTANCE;

      @Override
      public Object loadBlocking(Font font) {
         return FontFamilyLoader.INSTANCE.resolveFontFace(font);
      }

      public Object loadPlatformTypes_RetOiIg(FontFamily fontFamily, FontWeight fontWeight, int idx) {
         return switch ((Object) (fontFamily)) {
         case androidx.compose.ui.text.font.LoadedFontFamily _ -> throw new IllegalStateException(("Typeface families are not supported: " + fontFamily).toString());
         case androidx.compose.ui.text.font.FontListFontFamily _ -> {
               SystemFont systemFont = (SystemFont)CollectionsKt.first(((FontListFontFamily)fontFamily).getFonts());
               yield FontFamilyLoader.INSTANCE.resolveFontFace(KotlinReflectBridge.newSynthetic(SystemFont.class, "(Ljava/lang/String;Landroidx/compose/ui/text/font/FontWeight;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", systemFont.getIdentity(), fontWeight, idx, null));
            }
         case null, default -> FontFamilyLoader.INSTANCE.resolveFontFace(fontFamily, fontWeight, idx);
      };
      }

      @Override
      public Object getFontCollection() {
         return activeValue;
      }

      @Override
      public Object awaitLoad(Font font, Continuation continuation) {
         return FontFamilyLoader.INSTANCE.resolveFontFace(font);
      }

      @Override
      public Object getCacheKey() {
         return value;
      }
   }
}
