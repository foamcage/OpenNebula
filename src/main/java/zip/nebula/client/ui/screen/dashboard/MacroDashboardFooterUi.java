package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

final class MacroDashboardFooterUi {

    private MacroDashboardFooterUi() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderKeycap(Modifier modifier, String str, Painter painter, boolean unbound, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-2010505402);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= dirtyBit(composer2, idx, 512, painter, 256, 128);
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(unbound) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 2) != 0) {
                str = null;
            }
            if ((defaultFlags & 4) != 0) {
                painter = null;
            }
            if ((defaultFlags & 8) != 0) {
                unbound = false;
            }
            Modifier capMod = ComposeLayout.paddingHVDefault(
                ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(modifier, MacroDashboardPanel.altRoundedCornerShape),
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F),
                        null,
                        2
                    ),
                    ComposeUnits.dp(1.0F),
                    ThemeColors.INSTANCE.divider(composer2, 6),
                    MacroDashboardPanel.altRoundedCornerShape
                ),
                ComposeUnits.dp(8.0F),
                0.0F,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false),
                capMod
            );
            if (unbound) {
                composer2.startReplaceGroup(-1628931415);
                Painter slashIcon = ComposeImageResources.rememberIconPainter("square-slash", composer2, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    slashIcon,
                    "Unbound key",
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F),
                    composer2,
                    432 | Painter.$stable,
                    0
                );
                composer2.endReplaceGroup();
            } else if (painter != null) {
                composer2.startReplaceGroup(-1628656414);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    painter,
                    null,
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(11.0F)),
                    ThemeColors.INSTANCE.onSurface(composer2, 6),
                    composer2,
                    432 | Painter.$stable | (14 & (index >> 6)),
                    0
                );
                composer2.endReplaceGroup();
            } else if (str != null) {
                composer2.startReplaceGroup(-1628434578);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str,
                    null,
                    ThemeColors.INSTANCE.onBackground(composer2, 6),
                    null,
                    TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null,
                    TextUnitKt.getSp(14),
                    0, false, 1, 0, null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer2,
                    24576 | (14 & (index >> 3)),
                    24624,
                    112618
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1628190174);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            final String capturedText = str;
            final Painter capturedPainter = painter;
            final boolean capturedUnbound = unbound;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> MacroDashboardPanel.renderPanel(
                    capturedMod, capturedText, capturedPainter, capturedUnbound,
                    idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderFooterLegend(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1591157428);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier footerMod = ComposeLayout.paddingHV(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.surface(composer2, 6), 0.6F),
                    null,
                    2
                ),
                ComposeUnits.dp(16.0F),
                ComposeUnits.dp(10.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(16.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                footerMod
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;
            List navIcons = CollectionsKt.listOf(new Painter[] {
                ComposeImageResources.rememberIconPainter("arrow-down", composer2, 6),
                ComposeImageResources.rememberIconPainter("arrow-up", composer2, 6)
            });
            MacroDashboardPanel.renderPanel("Navigate", null, navIcons, composer2, 6 | (Painter.$stable << 6), 2);
            List runIcon = CollectionsKt.listOf(ComposeImageResources.rememberIconPainter("keyboard-return", composer2, 6));
            MacroDashboardPanel.renderPanel("Run", null, runIcon, composer2, 6 | (Painter.$stable << 6), 2);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            MacroDashboardPanel.renderPanel("Close", CollectionsKt.listOf("Esc"), null, composer2, 54, 4);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> MacroDashboardPanel.renderPanelAlt(idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderShortcutHint(String str, List list, List list2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-469174227);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= dirtyBit(composer2, idx, 64, list, 32, 16);
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= dirtyBit(composer2, idx, 512, list2, 256, 128);
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                list = CollectionsKt.emptyList();
            }
            if ((defaultFlags & 4) != 0) {
                list2 = CollectionsKt.emptyList();
            }
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                Modifier.Companion
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(3.0F)), Alignment.Companion.getTop(), composer2, 6),
                Modifier.Companion
            );
            Modifier capMod = ComposeLayout.widthIn(
                ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(22.0F)),
                ComposeUnits.dp(22.0F),
                0.0F,
                2
            );
            composer2.startReplaceGroup(1304551962);
            for (Object item : list2) {
                MacroDashboardPanel.renderPanel(capMod, null, (Painter) item, false, composer2, 6 | (Painter.$stable << 6), 10);
            }
            composer2.endReplaceGroup();
            composer2.startReplaceGroup(1304554234);
            for (Object item2 : list) {
                MacroDashboardPanel.renderPanel(capMod, (String) item2, null, false, composer2, 6, 12);
            }
            composer2.endReplaceGroup();
            composer2.endNode();

            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576 | (14 & index), 0, 131050
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final List capturedTexts = list;
            final List capturedIcons = list2;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> MacroDashboardPanel.renderPanelAlt(
                    str, capturedTexts, capturedIcons, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderDivider(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1280480337);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(1.0F)),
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
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> MacroDashboardPanel.renderPanelSecondary(idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }
}
