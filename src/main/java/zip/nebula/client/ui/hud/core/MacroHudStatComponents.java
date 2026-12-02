package zip.nebula.client.ui.hud.core;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Locale;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

final class MacroHudStatComponents {

    private MacroHudStatComponents() {
    }

    private static int dirtyFlag(Composer composer, int flags, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean changed = (flags & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    static void renderProfitPerHour(MacroStatsTracker tracker, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(210675509);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, tracker, 4, 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            boolean editMode = (Boolean) composer2.consume(HudComposeLocals.getLOCAL_HUD_EDIT_MODE());
            String displayValue;
            if (editMode) {
                displayValue = "2,500,000";
            } else {
                MacroStatsTracker.NamedEntry profit = MacroHudComponents.getProfitEntry(tracker);
                double rate = profit != null ? profit.getDistancePrimary() : 0.0;
                displayValue = String.format("%,.0f", rate);
            }
            renderHeroMetric("Profit / HR", displayValue, 0L, composer2, 6, 4);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContentAlt(
                tracker, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderPowderPerHour(MacroStatsTracker tracker, HotmPowderType powderType, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(134299727);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, tracker, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(powderType.ordinal()) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            String label = powderType.getLabel() + " Powder / HR";
            boolean editMode = (Boolean) composer2.consume(HudComposeLocals.getLOCAL_HUD_EDIT_MODE());
            String displayValue;
            if (editMode) {
                displayValue = "412,345";
            } else {
                MacroStatsTracker.NamedEntry entry = MacroHudComponents.getPowderEntry(tracker, powderType);
                double rate = entry != null ? entry.getDistancePrimary() : 0.0;
                displayValue = String.format("%,.0f", rate);
            }
            renderHeroMetric(label, displayValue, 0L, composer2, 0, 4);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContentAlt(
                tracker, powderType, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderHeroMetric(String label, String value, long valueColor, Composer composer, int idx, int defaultFlags) {
        Composer composer2 = composer.startRestartGroup(-325164860);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(label) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(value) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= (defaultFlags & 4) == 0 && composer2.changed(valueColor) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    index &= -897;
                }
            } else if ((defaultFlags & 4) != 0) {
                valueColor = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
                index &= -897;
            }
            composer2.endDefaults();
            Vertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(2.0F));
            byte mask = 48;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                spaced, Alignment.Companion.getStart(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, Modifier.Companion);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label.toUpperCase(Locale.ROOT), null, ThemeColors.INSTANCE.hudTextMuted(composer2, 6),
                null, TextUnitKt.getSp(10), null, FontWeight.Companion.getBold(), null, TextUnitKt.getSp(1),
                null, null, 0L, 0, false, 1, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2, 102260736, 24576, 114346
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                value, null, valueColor, null, TextUnitKt.getSp(32), null, FontWeight.Companion.getSemiBold(),
                null, 0L, null, null, 0L, 0, false, 1, 0, null, NebulaTypography.INSTANCE.getTITLE_STYLE(),
                composer2, 1597440 | 14 & index >> 3 | 896 & index, 24576, 114602
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final long capColor = valueColor;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContentPrimary(
                label, value, capColor, idx, defaultFlags, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderProgressRow(float progress, String label, Composer composer, int idx, int defaultFlags) {
        Composer composer2 = composer.startRestartGroup(-2092151618);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(progress) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(label) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                label = null;
            }
            short mask = 432;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, Modifier.Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Function0 clampedProgress = (Function0) ComposeStateUtils.remember(
                composer2, (index & 14) == 4, () -> (Function0) (() -> MacroHudComponents.resolveFactor(progress))
            );
            Modifier barMod = ClipKt.clip(
                ComposeLayout.height(
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    ComposeUnits.dp(4.0F)
                ),
                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(2.0F))
            );
            long accentColor = ComposeGraphics.colorUnbox((Color) composer2.consume(MacroHudComponents.COMPOSITION_LOCAL));
            ComposeUiReflectBridge.ProgressIndicatorKt_LinearProgressIndicator_GJbTh5U(
                clampedProgress, barMod, accentColor, ThemeColors.INSTANCE.progressTrack(composer2, 6),
                ComposeGraphics.strokeCapRound(), 0.0F, null, composer2, 0, 96
            );
            if (label != null) {
                composer2.startReplaceGroup(1356769896);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    label, null, ThemeColors.INSTANCE.hudTextSecondary(composer2, 6), null,
                    TextUnitKt.getSp(10), null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576 | 14 & index >> 3, 0, 131050
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1356956640);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final String capLabel = label;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContentAlt(
                progress, capLabel, idx, defaultFlags, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderStatKeyValueRow(
        String keyLabel, String valueText, long valueColor, Composer composer, int idx, int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(912971806);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(keyLabel) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(valueText) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= (defaultFlags & 4) == 0 && composer2.changed(valueColor) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    index &= -897;
                }
            } else {
                if ((defaultFlags & 2) != 0) {
                    valueText = null;
                }
                if ((defaultFlags & 4) != 0) {
                    valueColor = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
                    index &= -897;
                }
            }
            composer2.endDefaults();
            Modifier rowMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            HorizontalOrVertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            short mask = 438;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                spaced, Alignment.Companion.getCenterVertically(), composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                keyLabel,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                ThemeColors.INSTANCE.hudTextSecondary(composer2, 6), null, TextUnitKt.getSp(11),
                null, null, null, 0L, null, null, 0L, ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2, 24576 | 14 & index, 24960, 110568
            );
            if (valueText != null) {
                composer2.startReplaceGroup(-1958996284);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    valueText, null, valueColor, null, TextUnitKt.getSp(11), null, null, null, 0L,
                    null, null, 0L, 0, false, 1, 0, null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer2, 24576 | 14 & index >> 3 | 896 & index, 24576, 114666
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1958798008);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final String capVal = valueText;
            final long capColor = valueColor;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContent(
                keyLabel, capVal, capColor, idx, defaultFlags, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderBadgeChip(String badgeText, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(-2082122197);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(badgeText) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            long accentColor = ComposeGraphics.colorUnbox((Color) composer2.consume(MacroHudComponents.COMPOSITION_LOCAL));
            Modifier chipMod = ComposeLayout.paddingHV(
                ComposeGraphics.background(
                    Modifier.Companion,
                    ComposeGraphics.colorWithAlpha(accentColor, 0.16F),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F))
                ),
                ComposeUnits.dp(5.0F),
                ComposeUnits.dp(1.0F)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                badgeText.toUpperCase(Locale.ROOT), chipMod, accentColor, null, TextUnitKt.getSp(8),
                null, FontWeight.Companion.getBold(), null, TextUnitKt.getSp(0.5), null, null,
                TextUnitKt.getSp(10), 0, false, 1, 0, null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2, 102260736, 24624, 112296
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContentExtra(
                badgeText, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderSectionLabel(String label, Modifier modifier, Composer composer, int idx, int defaultFlags) {
        Composer composer2 = composer.startRestartGroup(619247429);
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
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                label.toUpperCase(Locale.ROOT), modifier, ThemeColors.INSTANCE.hudTextMuted(composer2, 6),
                null, TextUnitKt.getSp(9), null, FontWeight.Companion.getBold(), null, TextUnitKt.getSp(0.5),
                null, null, 0L, 0, false, 1, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2, 102260736 | 112 & index, 24576, 114344
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContent(
                label, capMod, idx, defaultFlags, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderLabeledSection(String title, Function3 content, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(702402349);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(title) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            byte mask = 48;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(3.0F)),
                Alignment.Companion.getStart(),
                composer2,
                14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, Modifier.Companion);
            int scopeFlags = 6 | 112 & mask >> 6;
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            renderSectionLabel(title, null, composer2, 14 & index, 2);
            content.invoke(columnScope, composer2, 14 & scopeFlags | 112 & index);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContent(
                title, content, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderStatCell(HudStat hudStat, Horizontal alignment, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(-1454501924);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(hudStat) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(alignment) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            int colFlags = 896 & index << 3;
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), alignment, composer2, 14 & colFlags >> 3 | 112 & colFlags >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, Modifier.Companion);
            renderSectionLabel(hudStat.getLabel(), null, composer2, 0, 2);
            short mask = 432;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(5.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, Modifier.Companion);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            long valueColor;
            if (hudStat.isWarning()) {
                composer2.startReplaceGroup(-1545146040);
                valueColor = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-654851208);
                Color customColor = hudStat.getColor();
                if (customColor == null) {
                    composer2.startReplaceGroup(-1545144080);
                    valueColor = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-1545144886);
                    composer2.endReplaceGroup();
                    valueColor = ComposeGraphics.colorUnbox(customColor);
                }
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                hudStat.getValue(),
                rowScope.weight(Modifier.Companion, 1.0F, false),
                valueColor, null, TextUnitKt.getSp(13), null, null, null, 0L, null, null, 0L,
                ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576, 24960, 110568
            );
            if (hudStat.getBadge() != null) {
                composer2.startReplaceGroup(-1545136869);
                renderBadgeChip(hudStat.getBadge(), composer2, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-654578656);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContentExtra(
                hudStat, alignment, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static void renderTwoColumnStatGrid(List leftStats, List rightStats, Composer composer, int idx) {
        Composer composer2 = composer.startRestartGroup(1365464208);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyFlag(composer2, idx, 8, leftStats, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyFlag(composer2, idx, 64, rightStats, 32, 16);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier rowMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte rowMask = 54;
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                Alignment.Companion.getTop(),
                composer2,
                14 & rowMask >> 3 | 112 & rowMask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier leftColMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte leftMask = 48;
            MeasurePolicy leftPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getStart(),
                composer2,
                14 & leftMask >> 3 | 112 & leftMask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, leftPolicy, leftColMod);
            composer2.startReplaceGroup(1217744391);
            for (Object item : leftStats) {
                renderStatCell((HudStat) item, Alignment.Companion.getStart(), composer2, 48);
            }
            composer2.endReplaceGroup();
            composer2.endNode();
            short rightMask = 432;
            MeasurePolicy rightPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getEnd(),
                composer2,
                14 & rightMask >> 3 | 112 & rightMask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rightPolicy, Modifier.Companion);
            composer2.startReplaceGroup(2033294);
            for (Object item2 : rightStats) {
                renderStatCell((HudStat) item2, Alignment.Companion.getEnd(), composer2, 48);
            }
            composer2.endReplaceGroup();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> MacroHudComponents.renderContentSecondary(
                leftStats, rightStats, idx, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }
}
