package zip.nebula.client.ui.widget.primitive;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Locale;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class NebulaCardPrimitives {

    private NebulaCardPrimitives() {
    }

    public static void renderSectionHeaderLabel(String label, Modifier modifier, Composer composer, int idx, int defaultFlags) {
        Composer composer2 = composer.startRestartGroup(-2122297044);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(label) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            String upperText = label.toUpperCase(Locale.ROOT);
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
            long fontSize = TextUnitKt.getSp(11);
            long lineHeight = TextUnitKt.getSp(14);
            FontWeight bold = FontWeight.Companion.getBold();
            long letterSpacing = TextUnitKt.getSp(1);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                upperText, modifier, color, null, fontSize, null, bold, null, letterSpacing, null, null,
                lineHeight, 0, false, 0, 0, null, bodyStyle, composer2, 102260736 | 112 & index, 48, 128680
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContentSecondary(
                label, capMod, idx, defaultFlags, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static void renderEmptyState(
        String iconName,
        String title,
        String subtitle,
        Modifier modifier,
        Function3 actionRowContent,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(-1360163759);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(iconName) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(title) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(subtitle) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(actionRowContent) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 16) != 0) {
                actionRowContent = null;
            }
            Modifier boxMod = ComposeLayout.paddingAll(
                ComposeLayout.fillMaxSize(modifier, 0.0F, 1),
                ComposeUnits.dp(24.0F)
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, boxMod);
            androidx.compose.ui.Alignment.Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
            androidx.compose.foundation.layout.Arrangement.Vertical colSpaced = ComposeLayout.spacedBy(ComposeUnits.dp(12.0F));
            short mask = 432;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                colSpaced, centerHorizontally, composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, Modifier.Companion);
            Painter painter = ComposeImageResources.rememberIconPainter(iconName, composer2, 14 & index);
            long iconColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
            Modifier iconMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(40.0F));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                painter, null, iconMod, iconColor, composer2, 432 | Painter.$stable, 0
            );
            TextStyle titleStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long titleColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long titleSp = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                title, null, titleColor, null, titleSp, null, null, null, 0L, null, null, 0L,
                0, false, 0, 0, null, titleStyle, composer2, 24576 | 14 & index >> 3, 0, 131050
            );
            TextStyle subtitleStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long subtitleColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long subtitleSp = TextUnitKt.getSp(13);
            int centerTextAlign = ComposeGraphics.textAlignCenter();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                subtitle, null, subtitleColor, null, subtitleSp, null, null, null, 0L, null,
                ComposeGraphics.textAlignBox(centerTextAlign), 0L, 0, false, 0, 0, null, subtitleStyle,
                composer2, 24576 | 14 & index >> 6, 0, 130026
            );
            if (actionRowContent != null) {
                composer2.startReplaceGroup(1381220560);
                Modifier rowMod = ComposeLayout.paddingLTRB(
                    Modifier.Companion, 0.0F, ComposeUnits.dp(4.0F), 0.0F, 0.0F, 13
                );
                Horizontal rowSpaced = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
                Vertical centerVertically = Alignment.Companion.getCenterVertically();
                int rowFlags = 438 | 7168 & index >> 3;
                MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    rowSpaced, centerVertically, composer2, 14 & rowFlags >> 3 | 112 & rowFlags >> 3
                );
                ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
                actionRowContent.invoke(RowScopeInstance.INSTANCE, composer2, 6 | 112 & rowFlags >> 6);
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1381502133);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            final Function3 capContent = actionRowContent;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContentAlt(
                iconName, title, subtitle, capMod, capContent, idx, defaultFlags,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static void renderBadge(String text, long accentColor, Modifier modifier, Composer composer, int idx, int defaultFlags) {
        Composer composer2 = composer.startRestartGroup(-1543005488);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(text) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(accentColor) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier badgeMod = ComposeLayout.paddingHV(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(modifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F))),
                    ComposeGraphics.colorWithAlpha(accentColor, 0.12F),
                    null,
                    2
                ),
                ComposeUnits.dp(6.0F),
                ComposeUnits.dp(2.0F)
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, badgeMod);
            TextStyle style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long fontSize = TextUnitKt.getSp(11);
            long lineHeight = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                text, null, accentColor, null, fontSize, null, null, null, 0L, null, null, lineHeight,
                0, false, 1, 0, null, style, composer2, 24576 | 14 & index | 896 & index << 3, 24624, 112618
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContentExtra(
                text, accentColor, capMod, idx, defaultFlags, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static void renderDivider(Modifier modifier, Composer composer, int idx, int defaultFlags) {
        Composer composer2 = composer.startRestartGroup(-277312248);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier divMod = ComposeGraphics.backgroundDefault(
                ComposeLayout.height(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), ComposeUnits.dp(1.0F)),
                ThemeColors.INSTANCE.divider(composer2, 6),
                null,
                2
            );
            BoxKt.Box(divMod, composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContent(
                capMod, idx, defaultFlags, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static void renderPaddedDivider(float startPad, float endPad, Composer composer, int idx, int defaultFlags) {
        Composer composer2 = composer.startRestartGroup(-1901908344);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(startPad) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(endPad) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                startPad = ComposeUnits.dp(20.0F);
            }
            if ((defaultFlags & 2) != 0) {
                endPad = ComposeUnits.dp(20.0F);
            }
            Modifier padded = ComposeLayout.fillMaxWidth(
                ComposeLayout.paddingLTRB(Modifier.Companion, startPad, 0.0F, endPad, 0.0F, 10),
                0.0F,
                1
            );
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.height(padded, ComposeUnits.dp(1.0F)),
                    ThemeColors.INSTANCE.divider(composer2, 6),
                    null,
                    2
                ),
                composer2,
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final float capStart = startPad;
            final float capEnd = endPad;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContentExtra(
                capStart, capEnd, idx, defaultFlags, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static void renderCountLabel(int count, String singular, String plural, Composer composer, int changed, int defaultFlags) {
        Composer composer2 = composer.startRestartGroup(1512304176);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(count) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(singular) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= (defaultFlags & 4) == 0 && composer2.changed(plural) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            composer2.startDefaults();
            if ((changed & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    index &= -897;
                }
            } else if ((defaultFlags & 4) != 0) {
                plural = singular + "s";
                index &= -897;
            }
            composer2.endDefaults();
            String labelText = count + " " + (count == 1 ? singular : plural);
            TextStyle bodyStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                labelText, null, color, null, sp, null, null, null, 0L, null, null, 0L,
                0, false, 0, 0, null, bodyStyle, composer2, 24576, 0, 131050
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final String capPlural = plural;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContent(
                count, singular, capPlural, changed, defaultFlags,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static void renderHeaderToolbarRow(
        Modifier modifier,
        Function3 leadingContent,
        Function3 trailingContent,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(-921167333);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(leadingContent) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changedInstance(trailingContent) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 4) != 0) {
                trailingContent = NebulaUiPrimitives.EmptyRowContent.INSTANCE.getEmptyRowLambda();
            }
            Modifier colMod = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, colMod);
            Modifier outerRowMod = ComposeLayout.paddingHV(
                ComposeLayout.heightIn(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(56.0F), 0.0F, 2),
                ComposeUnits.dp(24.0F),
                ComposeUnits.dp(12.0F)
            );
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            Horizontal horizontal = spaced;
            short mask = 438;
            MeasurePolicy outerRowPolicy = RowKt.rowMeasurePolicy(
                horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerRowPolicy, outerRowMod);
            int rowScopeFlags = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier weightedMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            HorizontalOrVertical innerSpaced = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            Horizontal innerHorizontal = innerSpaced;
            int innerFlags = 432 | 7168 & index << 6;
            MeasurePolicy innerRowPolicy = RowKt.rowMeasurePolicy(
                innerHorizontal, centerVertically, composer2, 14 & innerFlags >> 3 | 112 & innerFlags >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, innerRowPolicy, weightedMod);
            leadingContent.invoke(RowScopeInstance.INSTANCE, composer2, 6 | 112 & innerFlags >> 6);
            composer2.endNode();
            trailingContent.invoke(rowScope, composer2, 14 & rowScopeFlags | 112 & index >> 3);
            composer2.endNode();
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            final Function3 capTrailing = trailingContent;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContentAlt(
                capMod, leadingContent, capTrailing, idx, defaultFlags,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static void renderCardContainer(Modifier modifier, Function3 content, Composer composer, int idx, int defaultFlags) {
        Composer composer2 = composer.startRestartGroup(63965743);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier cardMod = ComposeGraphics.border(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), NebulaUiPrimitives.PRIMARY_CORNER_SHAPE),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F),
                    null,
                    2
                ),
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.divider(composer2, 6),
                NebulaUiPrimitives.PRIMARY_CORNER_SHAPE
            );
            int colFlags = 7168 & index << 6;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(),
                Alignment.Companion.getStart(),
                composer2,
                14 & colFlags >> 3 | 112 & colFlags >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, cardMod);
            content.invoke(ColumnScopeInstance.INSTANCE, composer2, 6 | 112 & colFlags >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContentAlt(
                capMod, content, idx, defaultFlags, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }
}
