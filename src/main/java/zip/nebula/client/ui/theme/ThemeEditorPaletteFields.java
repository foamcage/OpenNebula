package zip.nebula.client.ui.theme;

import java.awt.Color;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.CharsKt;
import kotlin.text.StringsKt;
import zip.nebula.client.ui.theme.ThemeEditorView.PaletteField;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class ThemeEditorPaletteFields {
    private ThemeEditorPaletteFields() {
    }

    static String formatColorHex(long argb) {
        long alpha = argb >>> 24 & 0xFFL;
        if (alpha == 0xFFL) {
            return String.format("#%06X", argb & 0xFFFFFFL);
        }
        return String.format("#%08X", argb & 0xFFFFFFFFL);
    }

    static Long parseColorHex(String rawInput) {
        String trimmed = StringsKt.removePrefix(rawInput, "#");
        int length = trimmed.length();
        if (length != 6 && length != 8) {
            return null;
        }
        for (int i = 0; i < length; i++) {
            if (CharsKt.digitToIntOrNull(trimmed.charAt(i), 16) == null) {
                return null;
            }
        }
        Long parsed = StringsKt.toLongOrNull(trimmed, 16);
        if (parsed == null) {
            return null;
        }
        long value = parsed;
        return length == 6 ? value | 0xFF000000L : value;
    }

    static Color toAwtColor(long argb) {
        int red = (int) (argb >>> 16 & 0xFFL);
        int green = (int) (argb >>> 8 & 0xFFL);
        int blue = (int) (argb & 0xFFL);
        int alpha = (int) (argb >>> 24 & 0xFFL);
        return new Color(red, green, blue, alpha);
    }

    static long fromAwtColor(Color color) {
        return (long) color.getAlpha() << 24
                | (long) color.getRed() << 16
                | (long) color.getGreen() << 8
                | (long) color.getBlue();
    }

    private static PaletteField field(
            String group,
            String name,
            Function1<ThemePalette, Long> reader,
            Function2<ThemePalette, Long, ThemePalette> writer
    ) {
        Function1 rawRead = palette -> reader.invoke((ThemePalette) palette);
        Function2 rawWrite = (palette, number) -> writer.invoke(
                (ThemePalette) palette,
                KotlinReflectBridge.unboxLong(number)
        );
        return new PaletteField(group, name, rawRead, rawWrite);
    }

    static List<PaletteField> buildPaletteFields() {
        PaletteField[] fields = new PaletteField[]{
                field(
                        "Surfaces",
                        "Background",
                        ThemePalette::getBackground,
                        (p, v) -> ThemePalette.copyWithDefaults(p, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777214, null)
                ),
                field(
                        "Surfaces",
                        "Surface",
                        ThemePalette::getSurface,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777213, null)
                ),
                field(
                        "Surfaces",
                        "Raised Surface",
                        ThemePalette::getSurfaceVariant,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777211, null)
                ),
                field(
                        "Text",
                        "Primary Text",
                        ThemePalette::getOnBackground,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777207, null)
                ),
                field(
                        "Text",
                        "Secondary Text",
                        ThemePalette::getOnSurface,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777199, null)
                ),
                field(
                        "Text",
                        "Variant Text",
                        ThemePalette::getOnSurfaceVariant,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777183, null)
                ),
                field(
                        "Accents",
                        "Primary Accent",
                        ThemePalette::getPrimary,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777151, null)
                ),
                field(
                        "Accents",
                        "Text on Primary",
                        ThemePalette::getOnPrimary,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777087, null)
                ),
                field(
                        "Accents",
                        "Secondary Accent",
                        ThemePalette::getSecondary,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16776959, null)
                ),
                field(
                        "Accents",
                        "Text on Secondary",
                        ThemePalette::getOnSecondary,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16776703, null)
                ),
                field(
                        "Accents",
                        "Tertiary Accent",
                        ThemePalette::getTertiary,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16776191, null)
                ),
                field(
                        "Borders",
                        "Outline",
                        ThemePalette::getOutline,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16775167, null)
                ),
                field(
                        "Borders",
                        "Subtle Outline",
                        ThemePalette::getOutlineVariant,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16773119, null)
                ),
                field(
                        "Borders",
                        "Divider",
                        ThemePalette::getDivider,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 16646143, null)
                ),
                field(
                        "Feedback",
                        "Error",
                        ThemePalette::getError,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16769023, null)
                ),
                field(
                        "Feedback",
                        "Text on Error",
                        ThemePalette::getOnError,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16760831, null)
                ),
                field(
                        "Feedback",
                        "Progress Track",
                        ThemePalette::getProgressTrack,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 16515071, null)
                ),
                field(
                        "Effects",
                        "Overlay",
                        ThemePalette::getOverlay,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16711679, null)
                ),
                field(
                        "Effects",
                        "Scrim",
                        ThemePalette::getScrim,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16744447, null)
                ),
                field(
                        "HUD",
                        "HUD Background",
                        ThemePalette::getHudBackground,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 0L, 16252927, null)
                ),
                field(
                        "HUD",
                        "HUD Border",
                        ThemePalette::getHudBorder,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 0L, 15728639, null)
                ),
                field(
                        "HUD",
                        "HUD Primary Text",
                        ThemePalette::getHudTextPrimary,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 0L, 14680063, null)
                ),
                field(
                        "HUD",
                        "HUD Secondary Text",
                        ThemePalette::getHudTextSecondary,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 0L, 12582911, null)
                ),
                field(
                        "HUD",
                        "HUD Muted Text",
                        ThemePalette::getHudTextMuted,
                        (p, v) -> ThemePalette.copyWithDefaults(p, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, v, 8388607, null)
                )
        };
        return CollectionsKt.listOf(fields);
    }
}
