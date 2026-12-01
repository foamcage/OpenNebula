package zip.nebula.client.ui.font;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.Font;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontFamilyKt;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class NebulaTypography {
   public static final NebulaTypography INSTANCE = new NebulaTypography();
   public static final FontFamily POPPINS_FONT_FAMILY;
   public static final FontFamily JETBRAINS_MONO_FONT_FAMILY;
   public static final TextStyle TITLE_STYLE;
   public static final TextStyle SUBTITLE_STYLE;
   public static final TextStyle BODY_STYLE;
   public static final TextStyle BODY_MEDIUM_STYLE;
   public static final TextStyle MONO_STYLE;

   public final FontFamily getJETBRAINS_MONO_FONT_FAMILY() {
      return JETBRAINS_MONO_FONT_FAMILY;
   }

   public final TextStyle getTITLE_STYLE() {
      return TITLE_STYLE;
   }

   public final TextStyle getBODY_MEDIUM_STYLE() {
      return BODY_MEDIUM_STYLE;
   }

   public final FontFamily getPOPPINS_FONT_FAMILY() {
      return POPPINS_FONT_FAMILY;
   }

   public final TextStyle getBODY_STYLE() {
      return BODY_STYLE;
   }

   public final TextStyle getSUBTITLE_STYLE() {
      return SUBTITLE_STYLE;
   }

   static {
      Font[] fonts = new Font[]{
         new BundledFont("assets/nebula/fonts/Poppins/Poppins-Black.ttf", FontWeight.Companion.getBlack(), 0, 4, null),
         new BundledFont("assets/nebula/fonts/Poppins/Poppins-ExtraBold.ttf", FontWeight.Companion.getExtraBold(), 0, 4, null),
         new BundledFont("assets/nebula/fonts/Poppins/Poppins-ExtraLight.ttf", FontWeight.Companion.getExtraLight(), 0, 4, null),
         new BundledFont("assets/nebula/fonts/Poppins/Poppins-Regular.ttf", FontWeight.Companion.getNormal(), 0, 4, null),
         new BundledFont("assets/nebula/fonts/Poppins/Poppins-Light.ttf", FontWeight.Companion.getLight(), 0, 4, null),
         new BundledFont("assets/nebula/fonts/Poppins/Poppins-Medium.ttf", FontWeight.Companion.getMedium(), 0, 4, null),
         new BundledFont("assets/nebula/fonts/Poppins/Poppins-SemiBold.ttf", FontWeight.Companion.getSemiBold(), 0, 4, null),
         new BundledFont("assets/nebula/fonts/Poppins/Poppins-Thin.ttf", FontWeight.Companion.getThin(), 0, 4, null)
      };
      POPPINS_FONT_FAMILY = FontFamilyKt.FontFamily(fonts);
      fonts = new Font[]{new BundledFont("assets/nebula/fonts/Jetbrains/JetBrainsMono-Regular.ttf", FontWeight.Companion.getNormal(), 0, 4, null)};
      JETBRAINS_MONO_FONT_FAMILY = FontFamilyKt.FontFamily(fonts);
      long sp = TextUnitKt.getSp(22);
      long sp2 = TextUnitKt.getSp(20);
      long longVal = ComposeGraphics.colorUnspecified();
      FontWeight medium = FontWeight.Companion.getMedium();
      FontFamily fontFamily = POPPINS_FONT_FAMILY;
      TITLE_STYLE = KotlinReflectBridge.newSynthetic(TextStyle.class, "(JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/text/style/TextAlign;Landroidx/compose/ui/text/style/TextDirection;JLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;Landroidx/compose/ui/text/style/LineBreak;Landroidx/compose/ui/text/style/Hyphens;Landroidx/compose/ui/text/style/TextMotion;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", longVal, sp, medium, null, null, fontFamily, null, 0L, null, null, null, 0L, null, null, null, 0, 0, sp2, null, null, null, 0, 0, null, 16646104, null);
      long sp3 = TextUnitKt.getSp(16);
      sp2 = TextUnitKt.getSp(26);
      longVal = ComposeGraphics.colorUnspecified();
      medium = FontWeight.Companion.getNormal();
      fontFamily = POPPINS_FONT_FAMILY;
      SUBTITLE_STYLE = KotlinReflectBridge.newSynthetic(TextStyle.class, "(JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/text/style/TextAlign;Landroidx/compose/ui/text/style/TextDirection;JLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;Landroidx/compose/ui/text/style/LineBreak;Landroidx/compose/ui/text/style/Hyphens;Landroidx/compose/ui/text/style/TextMotion;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", longVal, sp3, medium, null, null, fontFamily, null, 0L, null, null, null, 0L, null, null, null, 0, 0, sp2, null, null, null, 0, 0, null, 16646104, null);
      long sp4 = TextUnitKt.getSp(14);
      sp2 = TextUnitKt.getSp(20);
      longVal = ComposeGraphics.colorUnspecified();
      medium = FontWeight.Companion.getNormal();
      fontFamily = POPPINS_FONT_FAMILY;
      BODY_STYLE = KotlinReflectBridge.newSynthetic(TextStyle.class, "(JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/text/style/TextAlign;Landroidx/compose/ui/text/style/TextDirection;JLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;Landroidx/compose/ui/text/style/LineBreak;Landroidx/compose/ui/text/style/Hyphens;Landroidx/compose/ui/text/style/TextMotion;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", longVal, sp4, medium, null, null, fontFamily, null, 0L, null, null, null, 0L, null, null, null, 0, 0, sp2, null, null, null, 0, 0, null, 16646104, null);
      long sp5 = TextUnitKt.getSp(14);
      sp2 = TextUnitKt.getSp(20);
      longVal = ComposeGraphics.colorUnspecified();
      medium = FontWeight.Companion.getMedium();
      fontFamily = POPPINS_FONT_FAMILY;
      BODY_MEDIUM_STYLE = KotlinReflectBridge.newSynthetic(TextStyle.class, "(JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/text/style/TextAlign;Landroidx/compose/ui/text/style/TextDirection;JLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;Landroidx/compose/ui/text/style/LineBreak;Landroidx/compose/ui/text/style/Hyphens;Landroidx/compose/ui/text/style/TextMotion;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", longVal, sp5, medium, null, null, fontFamily, null, 0L, null, null, null, 0L, null, null, null, 0, 0, sp2, null, null, null, 0, 0, null, 16646104, null);
      long sp6 = TextUnitKt.getSp(14);
      sp2 = TextUnitKt.getSp(20);
      longVal = ComposeGraphics.colorUnspecified();
      medium = FontWeight.Companion.getNormal();
      fontFamily = JETBRAINS_MONO_FONT_FAMILY;
      MONO_STYLE = KotlinReflectBridge.newSynthetic(TextStyle.class, "(JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/text/style/TextAlign;Landroidx/compose/ui/text/style/TextDirection;JLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;Landroidx/compose/ui/text/style/LineBreak;Landroidx/compose/ui/text/style/Hyphens;Landroidx/compose/ui/text/style/TextMotion;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", longVal, sp6, medium, null, null, fontFamily, null, 0L, null, null, null, 0L, null, null, null, 0, 0, sp2, null, null, null, 0, 0, null, 16646104, null);
   }

   public final TextStyle getMONO_STYLE() {
      return MONO_STYLE;
   }
}
