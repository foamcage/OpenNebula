package zip.nebula.client.feature.dungeonutils.map;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonTabTracker;
import zip.nebula.client.feature.dungeonutils.room.ScoreCalculationFeature;
public final class DungeonScoreHud {

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1549636391);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            if (ScoreCalculationFeature.INSTANCE.isUiState()) {
                composer2.startReplaceGroup(-1385681831);
                renderContentAlt(composer2, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1385642213);
                renderContentSecondary(composer2, 0);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonScoreHud.renderPanelAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderContentSecondary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-335370347);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            int mutableInt = ScoreCalculationFeature.INSTANCE.getMutableInt();
            long val = renderPanel(mutableInt, composer2, 0);
            Pair pair = renderPanelSecondary(mutableInt, composer2, 0);
            String str = (String) pair.component1();
            long val2 = ComposeGraphics.colorUnbox((Color) pair.component2());
            HudResizeLayout.hudResizeContainer(null, null, ComposableLambdaKt.rememberComposableLambda(-1220444931, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DungeonScoreHud.renderContentSecondary(val2, mutableInt, val, str, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonScoreHud.renderPanelFallback(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderContentAlt(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1498081627);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            int mutableInt = ScoreCalculationFeature.INSTANCE.getMutableInt();
            float amount = RangesKt.coerceIn((float) mutableInt / 300.0F, 0.0F, 1.0F);
            long val = renderPanel(mutableInt, composer2, 0);
            Pair pair = renderPanelSecondary(mutableInt, composer2, 0);
            String str = (String) pair.component1();
            long val2 = ComposeGraphics.colorUnbox((Color) pair.component2());
            String text = DungeonBossPhaseTracker.INSTANCE.getText();
            if (text == null) {
                text = "?";
            }
            String text2 = text;
            HudResizeLayout.hudResizeContainer(null, null, ComposableLambdaKt.rememberComposableLambda(-1651232243, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DungeonScoreHud.renderContentSecondary(amount, val, val2, mutableInt, str, text2, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonScoreHud.renderPanelExtra(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    private static final void renderPanel(boolean flag, Modifier modifier, Function3 content, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(350757339);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(content) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            if (flag) {
                composer2.startReplaceGroup(-243386824);
                byte sizeDp = 1;
                float dpSize = ComposeUnits.dp((float) sizeDp);
                long color = ThemeColors.INSTANCE.hudBorder(composer2, 6);
                sizeDp = 8;
                Modifier modifier2 = ComposeGraphics.border(modifier, dpSize, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
                sizeDp = 8;
                BlurContainers.frostedPanel(modifier2, ComposeUnits.dp((float) sizeDp), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudBackground(composer2, 6), 0.55F), 20.0F, null, content, composer2, 3120 | 458752 & index << 9, 16);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-243087860);
                int index2 = 14 & index >> 3 | 7168 & index << 3;
                Alignment topStart = Alignment.Companion.getTopStart();
                boolean matched = false;
                MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
                content.invoke(BoxScopeInstance.INSTANCE, composer2, 6 | 112 & index2 >> 6);
                composer2.endNode();
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonScoreHud.renderPanelAlt(flag, captured1, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    private static final long renderPanel(int idx, Composer composer, int changed) {
        long val;
        if (idx >= 300) {
            composer.startReplaceGroup(-15223408);
            composer.endReplaceGroup();
            val = ColorKt.Color(4283826005L);
        } else if (idx >= 270) {
            composer.startReplaceGroup(-15222192);
            composer.endReplaceGroup();
            val = ColorKt.Color(4283826175L);
        } else if (idx >= 200) {
            composer.startReplaceGroup(-15220976);
            composer.endReplaceGroup();
            val = ColorKt.Color(4294967125L);
        } else {
            composer.startReplaceGroup(-15219635);
            long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
            composer.endReplaceGroup();
            val = color;
        }
        return val;
    }

    @Composable
    private static final Pair renderPanelSecondary(int idx, Composer composer, int changed) {
        return idx >= 300 ? TuplesKt.to("S+", ComposeGraphics.colorBox(ColorKt.Color(4294945280L))) : (idx >= 270 ? TuplesKt.to("S", ComposeGraphics.colorBox(ColorKt.Color(4294945280L))) : (idx >= 230 ? TuplesKt.to("A", ComposeGraphics.colorBox(ColorKt.Color(4283826005L))) : (idx >= 160 ? TuplesKt.to("B", ComposeGraphics.colorBox(ColorKt.Color(4283826005L))) : (idx >= 100 ? TuplesKt.to("C", ComposeGraphics.colorBox(ColorKt.Color(4283826175L))) : TuplesKt.to("D", ComposeGraphics.colorBox(ColorKt.Color(4294923605L)))))));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanel(String str, int idx, int offset, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-713203173);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(str) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(offset) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Horizontal spaceBetween = Arrangement.INSTANCE.getSpaceBetween();
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(spaceBetween, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(10);
            long sp2 = TextUnitKt.getSp(12);
            long color = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index, 48, 129002);
            String text = idx + "/" + offset;
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp3 = TextUnitKt.getSp(10);
            long sp4 = TextUnitKt.getSp(12);
            long color2 = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color2, null, sp3, null, null, null, 0L, null, null, sp4, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 48, 129002);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonScoreHud.renderPanelAlt(str, idx, offset, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanel(String str, String str2, long longVal, androidx.compose.ui.Alignment.Horizontal horizontal, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-462422446);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= (defaultFlags & 4) == 0 && composer2.changed(longVal) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(horizontal) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    index &= -897;
                }
            } else {
                if ((defaultFlags & 4) != 0) {
                    longVal = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
                    index &= -897;
                }
                if ((defaultFlags & 8) != 0) {
                    horizontal = Alignment.Companion.getStart();
                }
            }
            composer2.endDefaults();
            int index2 = 896 & index >> 3;
            Modifier Companion = Modifier.Companion;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, horizontal, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(7);
            long sp2 = TextUnitKt.getSp(8);
            FontWeight bold = FontWeight.Companion.getBold();
            long color = ThemeColors.INSTANCE.hudTextMuted(composer2, 6);
            long sp3 = TextUnitKt.getSp(0.3);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, bold, null, sp3, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 102260736 | 14 & index, 48, 128682);
            body_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            sp = TextUnitKt.getSp(11);
            sp2 = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, longVal, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index >> 3 | 896 & index, 48, 129002);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final long captured2 = longVal;
            final androidx.compose.ui.Alignment.Horizontal captured3 = horizontal;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DungeonScoreHud.renderPanel(str, str2, captured2, captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderPanelAlt(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(long longVal, int idx, long longVal2, String str, BoxScope boxScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 8;
            byte sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 4;
            sizeDp2 = 0;
            Modifier modifier = ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 8;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            Alignment center = Alignment.Companion.getCenter();
            Companion = Modifier.Companion;
            byte sizeDp3 = 24;
            Companion = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp3));
            sizeDp3 = 5;
            Modifier modifier3 = ComposeGraphics.backgroundDefault(ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3))), ComposeGraphics.colorWithAlpha(longVal, 0.15F), null, 2);
            byte sizeDp4 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier3);
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long sp = TextUnitKt.getSp(14);
            long sp2 = TextUnitKt.getSp(16);
            FontWeight bold = FontWeight.Companion.getBold();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, longVal, null, sp, null, bold, null, 0L, null, null, sp2, 0, false, 0, 0, null, title_style, composer, 1597440, 48, 128938);
            composer.endNode();
            String text = String.valueOf(idx);
            TextStyle title_style2 = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long sp3 = TextUnitKt.getSp(22);
            long sp4 = TextUnitKt.getSp(24);
            FontWeight semiBold = FontWeight.Companion.getSemiBold();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, longVal2, null, sp3, null, semiBold, null, 0L, null, null, sp4, 0, false, 0, 0, null, title_style2, composer, 1597440, 48, 128938);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentSecondary(long longVal, int idx, long longVal2, String str, BoxScope boxScope2, Composer composer2, int changed) {
        if (composer2.shouldExecute((changed & 17) != 16, changed & 1)) {
            renderPanel(ScoreCalculationFeature.INSTANCE.isSecondaryUi(), null, ComposableLambdaKt.rememberComposableLambda(769341305, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DungeonScoreHud.renderContent(longVal, idx, longVal2, str, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 2);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelFallback(int idx, Composer composer, int changed) {
        renderContentSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final float resolveFactor(float floatVal) {
        return floatVal;
    }

    public static final Unit resolveDrawScope(DrawScope drawScope) {
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(float floatVal, long longVal, long longVal2, int idx, String str, String str2, BoxScope boxScope, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 17) != 16, primaryChanged & 1)) {
            Object Companion = Modifier.Companion;
            byte sizeDp = 9;
            byte sizeDp2 = 0;
            Modifier modifier = ComposeLayout.paddingAll(((Modifier) Companion), ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 4;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 54;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp4 = 7;
            short mask = 0;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            Horizontal horizontal = horizontalOrVertical;
            short mask2 = 438;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier3);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Alignment center = Alignment.Companion.getCenter();
            Companion = Modifier.Companion;
            byte sizeDp5 = 28;
            Companion = ComposeLayout.size(((Modifier) Companion), ComposeUnits.dp((float) sizeDp5));
            sizeDp5 = 5;
            Modifier modifier5 = ComposeGraphics.backgroundDefault(ClipKt.clip(((Modifier) Companion), ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp5))), ComposeGraphics.colorWithAlpha(longVal2, 0.15F), null, 2);
            byte sizeDp6 = 48;
            byte sizeDp7 = 0;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(center, ((sizeDp7) != 0));
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier5);
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long sp = TextUnitKt.getSp(14);
            FontWeight bold = FontWeight.Companion.getBold();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, longVal2, null, sp, null, bold, null, 0L, null, null, 0L, 0, false, 0, 0, null, title_style, composer, 1597440, 0, 130986);
            composer.endNode();
            Modifier modifier7 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            sizeDp7 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(top, start2, composer, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy4, modifier7);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp2 = TextUnitKt.getSp(11);
            sp = TextUnitKt.getSp(12);
            int index = ComposeGraphics.textOverflowEllipsis();
            long color = ThemeColors.INSTANCE.primary(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Dungeon Score", null, color, null, sp2, null, null, null, 0L, null, null, sp, index, false, 1, 0, null, body_medium_style, composer, 24582, 25008, 108522);
            String text = "Floor " + str2;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp3 = TextUnitKt.getSp(8);
            long sp4 = TextUnitKt.getSp(10);
            color = ThemeColors.INSTANCE.hudTextSecondary(composer, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp3, null, null, null, 0L, null, null, sp4, 0, false, 0, 0, null, body_style, composer, 24576, 48, 129002);
            composer.endNode();
            String text2 = String.valueOf(idx);
            TextStyle title_style2 = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long sp5 = TextUnitKt.getSp(24);
            long sp6 = TextUnitKt.getSp(26);
            FontWeight semiBold = FontWeight.Companion.getSemiBold();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, null, longVal, null, sp5, null, semiBold, null, 0L, null, null, sp6, 0, false, 1, 0, null, title_style2, composer, 1597440, 27696, 104362);
            composer.endNode();
            boolean changed = composer.changed(floatVal);
            Object obj = composer.rememberedValue();
            mask = 0;
            if (!changed && obj != Composer.Companion.getEmpty()) {
                Companion = obj;
            } else {
                Object action = (kotlin.jvm.functions.Function0) (() -> DungeonScoreHud.resolveFactor(floatVal));
                composer.updateRememberedValue(action);
                Companion = ((action));
            }
            Function0 action2 = (Function0) Companion;
            Modifier modifier9 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp8 = 3;
            modifier9 = ComposeLayout.height(modifier9, ComposeUnits.dp((float) sizeDp8));
            long val = longVal;
            long color2 = ThemeColors.INSTANCE.progressTrack(composer, 6);
            int index2 = ComposeGraphics.strokeCapRound();
            float amount = 0.0F;
            Object cachedValue = composer.rememberedValue();
            mask = 0;
            Object item;
            if (cachedValue == Composer.Companion.getEmpty()) {
                float amount2 = 0.0F;
                int index3 = index2;
                long val2 = color2;
                Modifier modifier10 = modifier9;
                Function0 action3 = action2;
                Function1 callback = drawScope -> DungeonScoreHud.resolveDrawScope((androidx.compose.ui.graphics.drawscope.DrawScope) drawScope);
                action2 = action3;
                modifier9 = modifier10;
                val = longVal;
                color2 = val2;
                index2 = index3;
                amount = amount2;
                composer.updateRememberedValue(callback);
                item = callback;
            } else {
                item = cachedValue;
            }
            ComposeUiReflectBridge.ProgressIndicatorKt_LinearProgressIndicator_GJbTh5U(action2, modifier9, val, color2, index2, amount, (Function1) item, composer, 1572912, 32);
            byte sizeDp9 = 1;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp9));
            mask = (byte) 48;
            modifier3 = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start3 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy5 = ColumnKt.columnMeasurePolicy(vertical2, start3, composer, 14 & mask >> 3 | 112 & mask >> 3);
            int index4 = 112 & mask << 3;
            int index5 = 896 & index4 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy5, modifier3);
            TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp7 = TextUnitKt.getSp(8);
            long sp8 = TextUnitKt.getSp(9);
            FontWeight bold2 = FontWeight.Companion.getBold();
            long color3 = ThemeColors.INSTANCE.hudTextMuted(composer, 6);
            long sp9 = TextUnitKt.getSp(0.4);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("BREAKDOWN", null, color3, null, sp7, null, bold2, null, sp9, null, null, sp8, 0, false, 0, 0, null, body_style2, composer, 102260742, 48, 128682);
            renderPanel("Skill", ScoreCalculationFeature.INSTANCE.getSecondaryMutable(), 100, composer, 390);
            renderPanel("Exploration", ScoreCalculationFeature.INSTANCE.getAltMutable(), 100, composer, 390);
            renderPanel("Speed", ScoreCalculationFeature.INSTANCE.getFallbackMutable(), 100, composer, 390);
            renderPanel("Bonus", ScoreCalculationFeature.INSTANCE.getExtraMutable(), ScoreCalculationFeature.INSTANCE.getCountAlt(), composer, 6);
            composer.endNode();
            modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Horizontal spaceBetween = Arrangement.INSTANCE.getSpaceBetween();
            Vertical top2 = Alignment.Companion.getTop();
            mask = 438;
            measurePolicy5 = RowKt.rowMeasurePolicy(spaceBetween, top2, composer, 14 & mask >> 3 | 112 & mask >> 3);
            index4 = 112 & mask << 3;
            int index6 = 896 & index4 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy5, modifier3);
            renderPanel("SECRETS", DungeonTabTracker.INSTANCE.getFallbackMutable() + "/" + DungeonTabTracker.INSTANCE.getCountSecondary(), 0L, null, composer, 6, 12);
            renderPanel("DEATHS", String.valueOf(DungeonTabTracker.INSTANCE.getMutableInt()), 0L, Alignment.Companion.getCenterHorizontally(), composer, 3078, 4);
            renderPanel("CRYPTS", DungeonTabTracker.INSTANCE.getAltMutable() + "/5", 0L, Alignment.Companion.getCenterHorizontally(), composer, 3078, 4);
            composer.endNode();
            modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Horizontal spaceBetween2 = Arrangement.INSTANCE.getSpaceBetween();
            Vertical top3 = Alignment.Companion.getTop();
            mask = 438;
            measurePolicy5 = RowKt.rowMeasurePolicy(spaceBetween2, top3, composer, 14 & mask >> 3 | 112 & mask >> 3);
            index4 = 112 & mask << 3;
            int index7 = 896 & index4 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy5, modifier3);
            renderPanel("MIMIC", DungeonTabTracker.INSTANCE.isSecondaryUi() ? "\u2714" : "\u2718", DungeonTabTracker.INSTANCE.isSecondaryUi() ? ColorKt.Color(4283826005L) : ColorKt.Color(4294923605L), null, composer, 6, 8);
            renderPanel("PRINCE", DungeonTabTracker.INSTANCE.isAltUi() ? "\u2714" : "\u2718", DungeonTabTracker.INSTANCE.isAltUi() ? ColorKt.Color(4283826005L) : ColorKt.Color(4294923605L), Alignment.Companion.getCenterHorizontally(), composer, 3078, 0);
            renderPanel("BAT", DungeonTabTracker.INSTANCE.getFallbackUi().size() + "/5", !DungeonTabTracker.INSTANCE.getFallbackUi().isEmpty() ? ColorKt.Color(4283826005L) : ColorKt.Color(4294923605L), Alignment.Companion.getEnd(), composer, 3078, 0);
            composer.endNode();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentSecondary(float floatVal, long longVal, long longVal2, int idx, String str, String str2, BoxScope boxScope2, Composer composer2, int changed) {
        if (composer2.shouldExecute((changed & 17) != 16, changed & 1)) {
            boolean isSecondaryUi = ScoreCalculationFeature.INSTANCE.isSecondaryUi();
            Modifier Companion = Modifier.Companion;
            short mask = 188;
            renderPanel(isSecondaryUi, ComposeLayout.width(Companion, ComposeUnits.dp((float) mask)), ComposableLambdaKt.rememberComposableLambda(-727106167, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DungeonScoreHud.renderContent(floatVal, longVal, longVal2, idx, str, str2, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 432, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(int idx, Composer composer, int changed) {
        renderContentAlt(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(boolean flag, Modifier modifier, Function3 content, int idx, int index, Composer composer, int changed) {
        renderPanel(flag, modifier, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(String str, int idx, int index, int offset, Composer composer, int changed) {
        renderPanel(str, idx, index, composer, RecomposeScopeImplKt.updateChangedFlags(offset | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(String str, String str2, long longVal, androidx.compose.ui.Alignment.Horizontal horizontal, int idx, int index, Composer composer, int changed) {
        renderPanel(str, str2, longVal, horizontal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }
}
