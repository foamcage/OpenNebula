package zip.nebula.client.ui.font;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.platform.FileFont;
import androidx.compose.ui.text.platform.LoadedFont;
import androidx.compose.ui.text.platform.PlatformFont;
import androidx.compose.ui.text.platform.ResourceFont;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class FontFamilyLoader {
   public static final FontFamilyLoader INSTANCE = new FontFamilyLoader();
   public static final ConcurrentHashMap concurrentMap = new ConcurrentHashMap();
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) FontFamilyLoader::resolveItemSet));
   public static final List items;
   public static final Lazy primaryLazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) FontFamilyLoader::resolveFontFace));

   public final FontFace resolveFallback(FontFace fontFace) {
      String str = "fallback|" + fontFace.getCount() + "|" + fontFace.isEnabled();
      ConcurrentMap concurrentMap2 = concurrentMap;
      Object obj = concurrentMap2.get(str);
      if (obj == null) {
         FontFace fontFace2 = new FontFace(str, INSTANCE.createAwtFont("SansSerif", new FontWeight(fontFace.getCount()), fontFace.isEnabled()), fontFace.getCount(), fontFace.isEnabled());
         obj = concurrentMap2.putIfAbsent(str, fontFace2);
         if (obj == null) {
            obj = fontFace2;
         }
      }

      return (FontFace)obj;
   }

   private byte[] resolveFlagByte(String str) {
      InputStream resourceAsStream = FontFamilyLoader.class.getClassLoader().getResourceAsStream(str);
      if (resourceAsStream == null) {
         resourceAsStream = Thread.currentThread().getContextClassLoader().getResourceAsStream(str);
         if (resourceAsStream == null) {
            throw new IllegalStateException(("Font resource " + str + " not found").toString());
         }
      }

      InputStream inputStream = resourceAsStream;
      Closeable closeable = inputStream;
      Throwable ex = null;

      byte[] byteVals;
      try {
         InputStream inputStream2 = (InputStream)closeable;
         byteVals = ByteStreamsKt.readBytes(inputStream2);
      } catch (Throwable throwable) {
         ex = throwable;
         throw throwable;
      } finally {
         CloseableKt.closeFinally(closeable, ex);
      }

      return byteVals;
   }

   private List resolveOsName(FontFamily fontFamily) {
      String str = System.getProperty("os.name").toLowerCase(Locale.ROOT);
      List list;
      if (str.contains("win")) {
         if (Objects.equals(fontFamily, FontFamily.Companion.getSerif())) {
            list = CollectionsKt.listOf("Times New Roman");
         } else if (Objects.equals(fontFamily, FontFamily.Companion.getMonospace())) {
            list = CollectionsKt.listOf("Consolas");
         } else if (Objects.equals(fontFamily, FontFamily.Companion.getCursive())) {
            list = CollectionsKt.listOf("Comic Sans MS");
         } else {
            String[] strs = new String[]{"Segoe UI", "Arial"};
            list = CollectionsKt.listOf(strs);
         }
      } else if (str.contains("mac")) {
         if (Objects.equals(fontFamily, FontFamily.Companion.getSerif())) {
            String[] strs2 = new String[]{"Times", "Times New Roman"};
            list = CollectionsKt.listOf(strs2);
         } else if (Objects.equals(fontFamily, FontFamily.Companion.getMonospace())) {
            String[] strs3 = new String[]{"Menlo", "Courier"};
            list = CollectionsKt.listOf(strs3);
         } else if (Objects.equals(fontFamily, FontFamily.Companion.getCursive())) {
            String[] strs4 = new String[]{"Apple Chancery", "Snell Roundhand"};
            list = CollectionsKt.listOf(strs4);
         } else {
            String[] strs5 = new String[]{".AppleSystemUIFont", "Helvetica Neue", "Helvetica"};
            list = CollectionsKt.listOf(strs5);
         }
      } else if (Objects.equals(fontFamily, FontFamily.Companion.getSerif())) {
         String[] strs6 = new String[]{"Noto Serif", "DejaVu Serif", "Times New Roman"};
         list = CollectionsKt.listOf(strs6);
      } else if (Objects.equals(fontFamily, FontFamily.Companion.getMonospace())) {
         String[] strs7 = new String[]{"Noto Sans Mono", "DejaVu Sans Mono", "Consolas"};
         list = CollectionsKt.listOf(strs7);
      } else if (Objects.equals(fontFamily, FontFamily.Companion.getCursive())) {
         list = CollectionsKt.listOf("Comic Sans MS");
      } else {
         String[] strs8 = new String[]{"Noto Sans", "DejaVu Sans", "Arial"};
         list = CollectionsKt.listOf(strs8);
      }

      return list;
   }

   private Set getItemSet() {
      Lazy lazy = lazyValue;
      return (Set)lazy.getValue();
   }

   public static final FontFace resolveFontFace() {
      Object iterable = items;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(((Iterable) iterable), 10));

      for (Object item : ((Iterable) iterable)) {
         String str = (String)item;
         list.add(new File(str));
      }

      iterable = (List)list;
      Iterator it = ((Iterable) iterable).iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item2 = it.next();
            File file = (File)item2;
            if (!file.isFile()) {
               continue;
            }

            obj = item2;
            break;
         }

      obj = (File)obj;
      if ((File)obj == null) {
         return null;
      } else {
         File file2 = (File)obj;

         try {
            byte[] byteVals = FilesKt.readBytes(file2);
            iterable = KotlinResultUtils.of(new FontFace("emoji|" + file2.getName(), Font.createFont(0, new ByteArrayInputStream(byteVals)), 400, false, byteVals, true));
         } catch (Throwable throwable) {
            iterable = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         return (FontFace)((KotlinResultUtils.isFailure(iterable) ? null : iterable));
      }
   }

   public final FontFace resolveFontFace(androidx.compose.ui.text.font.Font font) {
      try {
      boolean flag = ComposeTextUnitReflectBridge.FontStyle_equals_impl0(
         ComposeTextUnitReflectBridge.Font_getStyle___LCdwA(font), ComposeTextUnitReflectBridge.FontStyle$Companion_getItalic___LCdwA(FontStyle.Companion)
      );
      if (font instanceof BundledFont) {
         ConcurrentMap concurrentMap2 = concurrentMap;
         String str = "bundled:" + ((BundledFont)font).getLabel();
         Object obj = concurrentMap2.get(str);
         if (obj == null) {
            byte[] byteVals = INSTANCE.resolveFlagByte(((BundledFont)font).getLabel());
            FontFace fontFace = new FontFace("bundled:" + ((BundledFont)font).getLabel(), Font.createFont(0, new ByteArrayInputStream(byteVals)), ((BundledFont)font).getWeight().getWeight(), flag, byteVals);
            obj = concurrentMap2.putIfAbsent(str, fontFace);
            if (obj == null) {
               obj = fontFace;
            }
         }

         return (FontFace)obj;
      } else {
         Object platformFont = font instanceof PlatformFont ? font : null;
         if (!(font instanceof PlatformFont)) {
            throw new IllegalStateException(("Unsupported font type: " + font).toString());
         } else {
            PlatformFont platformFont2 = ((PlatformFont) platformFont);
            ConcurrentMap concurrentMap3 = concurrentMap;
            String cacheKey = platformFont2.getCacheKey();
            platformFont = concurrentMap3.get(cacheKey);
            if (platformFont == null) {

               byte[] byteVals2 = switch ((Object) (platformFont2)) {
         case androidx.compose.ui.text.platform.ResourceFont _ -> INSTANCE.resolveFlagByte(((ResourceFont)platformFont2).getName());
         case androidx.compose.ui.text.platform.FileFont _ -> FilesKt.readBytes(((FileFont)platformFont2).getFile());
         case androidx.compose.ui.text.platform.LoadedFont _ -> ((LoadedFont)platformFont2).getData();
         case androidx.compose.ui.text.platform.SystemFont _ -> null;
         case null, default -> throw new NoWhenBranchMatchedException();
      };
               Font font2 = byteVals2 != null
                  ? Font.createFont(0, new ByteArrayInputStream(byteVals2))
                  : INSTANCE.createAwtFont(platformFont2.getIdentity(), font.getWeight(), flag);
               Object fontFace2 = new FontFace(platformFont2.getCacheKey(), font2, font.getWeight().getWeight(), flag, byteVals2);
               platformFont = concurrentMap3.putIfAbsent(cacheKey, ((FontFace) fontFace2));
               if (platformFont == null) {
                  platformFont = ((fontFace2));
               }
            }

            return (FontFace)(platformFont);
         }
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public final FontFace getFontFace() {
      Lazy lazy = primaryLazyValue;
      return (FontFace)lazy.getValue();
   }

   public final FontFace resolveFontFace(FontFamily fontFamily, FontWeight fontWeight, int idx) {
      boolean flag = ComposeTextUnitReflectBridge.FontStyle_equals_impl0(idx, ComposeTextUnitReflectBridge.FontStyle$Companion_getItalic___LCdwA(FontStyle.Companion));
      Iterable iterable = this.resolveOsName(fontFamily);
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            String str = (String)item;
            if (!INSTANCE.getItemSet().contains(str.toLowerCase(Locale.ROOT))) {
               continue;
            }

            obj = item;
            break;
         }

      obj = (String)obj;
      if ((String)obj == null) {
         obj = Objects.equals(fontFamily, FontFamily.Companion.getMonospace())
            ? "Monospaced"
            : (Objects.equals(fontFamily, FontFamily.Companion.getSerif()) ? "Serif" : "SansSerif");
      }

      String text = (String)obj;
      String text2 = this.resolveLight(text, fontWeight);
      int weight = fontWeight.getWeight();
      String text3 = "generic|" + text2 + "|" + weight + "|" + flag;
      ConcurrentMap concurrentMap2 = concurrentMap;
      obj = concurrentMap2.get(text3);
      if (obj == null) {
         FontWeight fontWeight2 = !Objects.equals(text2, text) ? FontWeight.Companion.getNormal() : fontWeight;
         FontFace fontFace = new FontFace(text3, INSTANCE.createAwtFont(text2, fontWeight2, flag), fontWeight.getWeight(), flag);
         obj = concurrentMap2.putIfAbsent(text3, fontFace);
         if (obj == null) {
            obj = fontFace;
         }
      }

      return (FontFace)obj;
   }

   static {
      String[] strs = new String[]{
         "C:/Windows/Fonts/seguiemj.ttf",
         "/System/Library/Fonts/Apple Color Emoji.ttc",
         "/usr/share/fonts/truetype/noto/NotoColorEmoji.ttf",
         "/usr/share/fonts/noto/NotoColorEmoji.ttf",
         "/usr/share/fonts/google-noto-emoji/NotoColorEmoji.ttf"
      };
      items = CollectionsKt.listOf(strs);
   }

   public static final Set resolveItemSet() {
      Object[] availableFontFamilyNames = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
      Object[] objs = availableFontFamilyNames;
      Collection list = new ArrayList(availableFontFamilyNames.length);
      int idx = 0;

      for (int i = availableFontFamilyNames.length; idx < i; idx++) {
         Object obj = objs[idx];
         String str = (String)obj;
         list.add(str.toLowerCase(Locale.ROOT));
      }

      return CollectionsKt.toSet((List)list);
   }

   private String resolveLight(String str, FontWeight fontWeight) {
      Object list;
      if (fontWeight.getWeight() <= 350) {
         String[] strs = new String[]{" Light", " Semilight"};
         list = CollectionsKt.listOf(strs);
      } else {
         int weight = fontWeight.getWeight();
         if ((551 <= weight) && (weight < 651)) {
            String[] strs2 = new String[]{" Semibold", " SemiBold"};
            list = CollectionsKt.listOf(strs2);
         } else if (fontWeight.getWeight() >= 850) {
            String[] strs3 = new String[]{" Black", " Heavy"};
            list = CollectionsKt.listOf(strs3);
         } else {
            list = CollectionsKt.emptyList();
         }
      }

      List list2 = ((List) list);
      Iterable iterable = list2;
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         String text = (String)item;
         list3.add(str + text);
      }

      iterable = (List)list3;
      Iterator it = iterable.iterator();

      list = null;
      while (it.hasNext()) {
            Object obj = it.next();
            String text2 = (String)obj;
            if (!INSTANCE.getItemSet().contains(text2.toLowerCase(Locale.ROOT))) {
               continue;
            }

            list = obj;
            break;
         }

      Object text3 = (list);
      if ((java.lang.String)(list) == null) {
         text3 = str;
      }

      return ((String) text3);
   }

   public final Font createAwtFont(String str, FontWeight fontWeight, boolean flag) {
      byte sizeDp = 0;
      if (fontWeight.getWeight() >= 600) {
         sizeDp |= 1;
      }

      if (flag) {
         sizeDp |= 2;
      }

      return new Font(str, sizeDp, 1);
   }
}
