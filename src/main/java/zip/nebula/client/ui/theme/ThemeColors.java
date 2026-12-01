package zip.nebula.client.ui.theme;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.material3.MaterialTheme;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;

public final class ThemeColors {
   public static final ThemeColors INSTANCE = new ThemeColors();

   public final long divider(Composer composer, int idx) {
      CompositionLocal local_extended_colors = NebulaTheme.getLOCAL_EXTENDED_COLORS();
      Object obj = composer.consume(local_extended_colors);
      return ((NebulaExtendedColors)obj).getDivider();
   }

   public final long outline(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getOutline_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long primary(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getPrimary_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long hudTextPrimary(Composer composer, int idx) {
      CompositionLocal local_extended_colors = NebulaTheme.getLOCAL_EXTENDED_COLORS();
      Object obj = composer.consume(local_extended_colors);
      return ((NebulaExtendedColors)obj).getHudTextPrimary();
   }

   public final long onPrimary(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getOnPrimary_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long surfaceVariant(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getSurfaceVariant_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long hudBorder(Composer composer, int idx) {
      CompositionLocal local_extended_colors = NebulaTheme.getLOCAL_EXTENDED_COLORS();
      Object obj = composer.consume(local_extended_colors);
      return ((NebulaExtendedColors)obj).getHudBorder();
   }

   public final long error(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getError_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long background(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getBackground_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long secondary(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getSecondary_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long scrim(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getScrim_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long onSurface(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getOnSurface_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long onError(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getOnError_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long hudBackground(Composer composer, int idx) {
      CompositionLocal local_extended_colors = NebulaTheme.getLOCAL_EXTENDED_COLORS();
      Object obj = composer.consume(local_extended_colors);
      return ((NebulaExtendedColors)obj).getHudBackground();
   }

   public final long onBackground(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getOnBackground_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long progressTrack(Composer composer, int idx) {
      CompositionLocal local_extended_colors = NebulaTheme.getLOCAL_EXTENDED_COLORS();
      Object obj = composer.consume(local_extended_colors);
      return ((NebulaExtendedColors)obj).getProgressTrack();
   }

   public final long hudTextMuted(Composer composer, int idx) {
      CompositionLocal local_extended_colors = NebulaTheme.getLOCAL_EXTENDED_COLORS();
      Object obj = composer.consume(local_extended_colors);
      return ((NebulaExtendedColors)obj).getHudTextMuted();
   }

   public final long hudTextSecondary(Composer composer, int idx) {
      CompositionLocal local_extended_colors = NebulaTheme.getLOCAL_EXTENDED_COLORS();
      Object obj = composer.consume(local_extended_colors);
      return ((NebulaExtendedColors)obj).getHudTextSecondary();
   }

   public final long surface(Composer composer, int idx) {
      return ComposeUiReflectBridge.ColorScheme_getSurface_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6));
   }

   public final long overlay(Composer composer, int idx) {
      CompositionLocal local_extended_colors = NebulaTheme.getLOCAL_EXTENDED_COLORS();
      Object obj = composer.consume(local_extended_colors);
      return ((NebulaExtendedColors)obj).getOverlay();
   }
}
