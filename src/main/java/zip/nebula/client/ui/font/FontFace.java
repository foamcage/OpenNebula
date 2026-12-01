package zip.nebula.client.ui.font;

import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.awt.font.LineMetrics;
import java.awt.font.TextAttribute;
import java.awt.geom.AffineTransform;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;

public final class FontFace {
   public static final FontFace.Companion COMPANION = new FontFace.Companion(null);
   public final String text;
   public final int count;
   public final boolean enabled;
   public final byte[] flagByteArray;
   public final boolean primaryEnabled;
   public final Font awtFont;
   public final LineMetrics lineMetrics;
   public final float factor;
   public final float primaryFactor;
   public final float secondaryFactor;
   public final float alternateFactor;
   public final float fallbackFactor;
   public final float extendedFactor;
   public final float internalFactor;
   public static final int STABILITY_FLAGS = 8;
   public static final FontRenderContext fontRenderContext = new FontRenderContext(new AffineTransform(), true, true);

   public final float getSecondaryFactor() {
      return this.secondaryFactor;
   }

   public final float getExtendedFactor() {
      return this.extendedFactor;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final float getAlternateFactor() {
      return this.alternateFactor;
   }

   public static final FontRenderContext getFontRenderContext() {
      return fontRenderContext;
   }

   public final float getInternalFactor() {
      return this.internalFactor;
   }

   public final boolean canCount(int idx) {
      return this.awtFont.canDisplay(idx);
   }

   public final float getFallbackFactor() {
      return this.fallbackFactor;
   }

   public final String getText() {
      return this.text;
   }

   public FontFace(String str, Font font, int idx, boolean flag, byte[] byteVals, boolean flag2, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 16) != 0) {
         byteVals = null;
      }

      if ((index & 32) != 0) {
         flag2 = false;
      }

      this(str, font, idx, flag, byteVals, flag2);
   }

   public FontFace(String text2, Font font, int count2, boolean enabled2, byte[] flagByteArray2, boolean primaryEnabled2) {
      super();
      this.text = text2;
      this.count = count2;
      this.enabled = enabled2;
      this.flagByteArray = flagByteArray2;
      this.primaryEnabled = primaryEnabled2;
      Pair[] pairs = new Pair[]{
         TuplesKt.to(TextAttribute.SIZE, 64.0F),
         TuplesKt.to(TextAttribute.KERNING, TextAttribute.KERNING_ON),
         TuplesKt.to(TextAttribute.LIGATURES, TextAttribute.LIGATURES_ON)
      };
      this.awtFont = font.deriveFont(MapsKt.mapOf(pairs));
      this.lineMetrics = this.awtFont.getLineMetrics("Hg", fontRenderContext);
      this.factor = this.lineMetrics.getAscent() / 64.0F;
      this.primaryFactor = this.lineMetrics.getDescent() / 64.0F;
      this.secondaryFactor = this.lineMetrics.getLeading() / 64.0F;
      this.alternateFactor = this.lineMetrics.getUnderlineOffset() / 64.0F;
      this.fallbackFactor = RangesKt.coerceAtLeast(this.lineMetrics.getUnderlineThickness(), 3.2F) / 64.0F;
      this.extendedFactor = this.lineMetrics.getStrikethroughOffset() / 64.0F;
      this.internalFactor = RangesKt.coerceAtLeast(this.lineMetrics.getStrikethroughThickness(), 3.2F) / 64.0F;
   }

   @Override
   public String toString() {
      return "FontFace(" + this.text + ")";
   }

   public final float getPrimaryFactor() {
      return this.primaryFactor;
   }

   public final boolean isPrimaryEnabled() {
      return this.primaryEnabled;
   }

   public final float getFactor() {
      return this.factor;
   }

   public final Font getAwtFont() {
      return this.awtFont;
   }

   public final byte[] getFlagByteArray() {
      return this.flagByteArray;
   }

   public final int getCount() {
      return this.count;
   }

   public static final class Companion {
      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final FontRenderContext getFontRenderContext() {
         return FontFace.getFontRenderContext();
      }
   }

   public FontFace(String str, java.awt.Font font, int idx, boolean flag) {
      this(str, font, idx, flag, (byte[]) null, false, 48, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public FontFace(String str, java.awt.Font font, int idx, boolean flag, byte[] byteVals) {
      this(str, font, idx, flag, byteVals, false, 32, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
