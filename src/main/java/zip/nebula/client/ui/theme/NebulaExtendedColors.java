package zip.nebula.client.ui.theme;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class NebulaExtendedColors {
   public final long overlay;
   public final long divider;
   public final long progressTrack;
   public final NebulaShaderColors shader;
   public final long hudBackground;
   public final long hudBorder;
   public final long hudTextPrimary;
   public final long hudTextSecondary;
   public final long hudTextMuted;

   public final NebulaShaderColors getShader() {
      return this.shader;
   }

   public final long getOverlay() {
      return this.overlay;
   }

   public final long getHudTextPrimary() {
      return this.hudTextPrimary;
   }

   public final long getHudBorder() {
      return this.hudBorder;
   }

   public final long getHudTextMuted() {
      return this.hudTextMuted;
   }

   public NebulaExtendedColors(long overlay2, long divider2, long progressTrack2, NebulaShaderColors shader2, long hudBackground2, long hudBorder2, long hudTextPrimary2, long hudTextSecondary2, long hudTextMuted2) {
      this.overlay = overlay2;
      this.divider = divider2;
      this.progressTrack = progressTrack2;
      this.shader = shader2;
      this.hudBackground = hudBackground2;
      this.hudBorder = hudBorder2;
      this.hudTextPrimary = hudTextPrimary2;
      this.hudTextSecondary = hudTextSecondary2;
      this.hudTextMuted = hudTextMuted2;
   }

   public NebulaExtendedColors(
      long longVal, long longVal2, long longVal3, NebulaShaderColors nebulaShaderColors, long longVal4, long longVal5, long longVal6, long longVal7, long longVal8, DefaultConstructorMarker defaultMarker
   ) {
      this(longVal, longVal2, longVal3, nebulaShaderColors, longVal4, longVal5, longVal6, longVal7, longVal8);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof NebulaExtendedColors)) {
         return false;
      } else {
         NebulaExtendedColors nebulaExtendedColors = (NebulaExtendedColors)other;
         if (!ComposeGraphics.colorEquals(this.overlay, nebulaExtendedColors.overlay)) {
            return false;
         } else if (!ComposeGraphics.colorEquals(this.divider, nebulaExtendedColors.divider)) {
            return false;
         } else if (!ComposeGraphics.colorEquals(this.progressTrack, nebulaExtendedColors.progressTrack)) {
            return false;
         } else if (!Objects.equals(this.shader, nebulaExtendedColors.shader)) {
            return false;
         } else if (!ComposeGraphics.colorEquals(this.hudBackground, nebulaExtendedColors.hudBackground)) {
            return false;
         } else if (!ComposeGraphics.colorEquals(this.hudBorder, nebulaExtendedColors.hudBorder)) {
            return false;
         } else if (!ComposeGraphics.colorEquals(this.hudTextPrimary, nebulaExtendedColors.hudTextPrimary)) {
            return false;
         } else {
            return (ComposeGraphics.colorEquals(this.hudTextSecondary, nebulaExtendedColors.hudTextSecondary)) && (ComposeGraphics.colorEquals(this.hudTextMuted, nebulaExtendedColors.hudTextMuted));
         }
      }
   }

   @Override
   public String toString() {
      String str = ComposeGraphics.colorToString(this.overlay);
      String text = ComposeGraphics.colorToString(this.divider);
      String text2 = ComposeGraphics.colorToString(this.progressTrack);
      NebulaShaderColors shader2 = this.shader;
      String text3 = ComposeGraphics.colorToString(this.hudBackground);
      String text4 = ComposeGraphics.colorToString(this.hudBorder);
      String text5 = ComposeGraphics.colorToString(this.hudTextPrimary);
      String text6 = ComposeGraphics.colorToString(this.hudTextSecondary);
      String text7 = ComposeGraphics.colorToString(this.hudTextMuted);
      String text8 = text6;
      String text9 = text5;
      String text10 = text4;
      String text11 = text3;
      NebulaShaderColors nebulaShaderColors = shader2;
      String text12 = text2;
      String text13 = text;
      String text14 = str;
      return "NebulaExtendedColors(overlay="
         + text14
         + ", divider="
         + text13
         + ", progressTrack="
         + text12
         + ", shader="
         + nebulaShaderColors
         + ", hudBackground="
         + text11
         + ", hudBorder="
         + text10
         + ", hudTextPrimary="
         + text9
         + ", hudTextSecondary="
         + text8
         + ", hudTextMuted="
         + text7
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = ComposeGraphics.colorHashCode(this.overlay);
      idx = idx * 31 + ComposeGraphics.colorHashCode(this.divider);
      idx = idx * 31 + ComposeGraphics.colorHashCode(this.progressTrack);
      idx = idx * 31 + this.shader.hashCode();
      idx = idx * 31 + ComposeGraphics.colorHashCode(this.hudBackground);
      idx = idx * 31 + ComposeGraphics.colorHashCode(this.hudBorder);
      idx = idx * 31 + ComposeGraphics.colorHashCode(this.hudTextPrimary);
      idx = idx * 31 + ComposeGraphics.colorHashCode(this.hudTextSecondary);
      return idx * 31 + ComposeGraphics.colorHashCode(this.hudTextMuted);
   }

   public final long getDivider() {
      return this.divider;
   }

   public final long getHudBackground() {
      return this.hudBackground;
   }

   public final long getHudTextSecondary() {
      return this.hudTextSecondary;
   }

   public final long getProgressTrack() {
      return this.progressTrack;
   }
}
