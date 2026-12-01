package zip.nebula.client.feature.misc.general;

import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.runtime.ComposeFrameClock;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.rotation.core.FittsLawModel;
import zip.nebula.client.util.rotation.human.HandMetrics;
import zip.nebula.client.util.rotation.human.MouseHandCalibrator;
import zip.nebula.client.util.rotation.human.MouseMovementSimulator;
import zip.nebula.client.util.rotation.human.MouseTrajectoryProfile;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class MouseHandHudOverlay {

    // $VF: Could not properly define all variable types!
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderMouseHand(Composer composer2, int idx) {
        HandMetrics handMetrics = null;
        composer2 = composer2.startRestartGroup(1728992135);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            HudLayoutRegistry.INSTANCE.getTimestamp();
            MouseMovementSimulator handRecorder = MouseHandFeature.INSTANCE.getHandRecorder();
            MouseMovementSimulator mouseMovementSimulator;
            if (handRecorder == null) {
                composer2.startReplaceGroup(-1137912364);
                composer2.endReplaceGroup();
                mouseMovementSimulator = null;
            } else {
                composer2.startReplaceGroup(-1137912363);
                CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
                Object obj = composer2.consume(local_hud_edit_mode);
                MouseMovementSimulator mouseMovementSimulator2 = !(Boolean) obj ? handRecorder : null;
                composer2.endReplaceGroup();
                mouseMovementSimulator = mouseMovementSimulator2;
            }
            MouseMovementSimulator mouseMovementSimulator3;
            label63: {
                mouseMovementSimulator3 = mouseMovementSimulator;
                if (mouseMovementSimulator3 != null) {
                    MouseTrajectoryProfile splineGenerator = mouseMovementSimulator3.getSplineGenerator();
                    if (splineGenerator != null) {
                        handMetrics = splineGenerator.getEntry();
                        break label63;
                    }
                }
                handMetrics = null;
            }
            HandMetrics handMetrics2 = handMetrics;
            int index = handMetrics2 != null ? handMetrics2.getMovements() : 142;
            Double value;
            if (handMetrics2 == null) {
                value = 0.27;
            } else {
                FittsLawModel fitts = handMetrics2.getFitts();
                value = fitts != null ? fitts.resolveLawModel(30.0) : null;
            }
            Double value2 = value;
            MouseMovementSimulator.SimulationMode simulationMode = mouseMovementSimulator3 != null ? mouseMovementSimulator3.getSimulationMode() : null;
            String str = switch(simulationMode) {
                case null ->
                    "Act natural, play as you always do";
                default ->
                    throw new NoWhenBranchMatchedException();
                case MENU ->
                    "Paused in a menu";
                case MACRO ->
                    "Paused while a macro turns";
            };
            short mask = 230;
            final MouseMovementSimulator captured1 = mouseMovementSimulator3;
            MacroHudComponents.renderSection("Recording Mouse", null, null, str, 0L, null, "Rec", ComposeUnits.dp((float) mask), false, false, ComposableLambdaKt.rememberComposableLambda(-892122458, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> MouseHandHudOverlay.renderMouseHand(index, value2, handMetrics2, captured1, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 819462198, 6, 308);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MouseHandHudOverlay.renderMouseHandAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final String formatText(double doubleVal, int idx) {
        String str;
        if (idx == 0) {
            str = "-";
        } else {
            String text = "%.0f%%";
            Object[] objs = new Object[] { doubleVal * 100.0 };
            str = String.format(text, objs);
        }
        return str;
    }

    private static final String formatText(double doubleVal) {
        int idx = (int) doubleVal;
        String str = "%d:%02d";
        Object[] objs = new Object[] { idx / 60, idx % 60 };
        return String.format(str, objs);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderMouseHand(MouseMovementSimulator mouseMovementSimulator, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-487510479);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(mouseMovementSimulator) : composer2.changedInstance(mouseMovementSimulator)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            androidx.compose.runtime.State state = ComposeFrameClock.rememberFrameTimeNanos(composer2, 0);
            CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
            Object obj = composer2.consume(composition_local);
            long val = ComposeGraphics.colorUnbox((Color) obj);
            long color = ThemeColors.INSTANCE.hudTextMuted(composer2, 6);
            long color2 = ThemeColors.INSTANCE.hudBorder(composer2, 6);
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 48;
            boolean flag = false;
            modifier = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp));
            flag = composer2.changed(state) | composer2.changed(color2) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(mouseMovementSimulator)) | composer2.changed(color) | composer2.changed(val);
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> ((kotlin.jvm.functions.Function1) drawScope -> MouseHandHudOverlay.handleUiState(state, color2, mouseMovementSimulator, color, val, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)));
            CanvasKt.Canvas(modifier, (Function1) remembered, composer2, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MouseHandHudOverlay.renderMouseHand(mouseMovementSimulator, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final float drawScope(double doubleVal, DrawScope drawScope, double doubleVal2) {
        double value = (doubleVal2 - doubleVal) / 3.0;
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val >> 32);
        return (float) (value * (double) Float.intBitsToFloat(idx));
    }

    private static final float drawScopeAlt(DrawScope drawScope, double doubleVal, double doubleVal2) {
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = (int) (val & 4294967295L);
        return (float) ((double) Float.intBitsToFloat(idx) * (1.0 - doubleVal2 / doubleVal));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderMouseHand(int idx, Double doubleVal, HandMetrics handMetrics, MouseMovementSimulator mouseMovementSimulator, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            HudStat[] hudStats;
            HudStat[] hudStats2;
            byte sizeDp;
            String str;
            String text;
            label38: {
                MacroHudComponents.renderSection((float) MouseHandCalibrator.INSTANCE.resolveHandCalibrator(idx), idx + " / 300 turns", composer, 0, 0);
                hudStats = new HudStat[3];
                hudStats2 = hudStats;
                sizeDp = 0;
                str = "30\u00b0 Turn";
                if (doubleVal != null) {
                    double value = doubleVal.doubleValue();
                    String text2 = "30\u00b0 Turn";
                    byte sizeDp2 = 0;
                    String text3 = "%.0f ms";
                    Object[] objs = new Object[] { value * 1000.0 };
                    String formatted = String.format(text3, objs);
                    hudStats2 = hudStats;
                    sizeDp = sizeDp2;
                    str = text2;
                    text = formatted;
                    if (formatted != null) {
                        break label38;
                    }
                }
                text = "-";
            }
            Object obj = null;
            byte sizeDp3 = 28;
            Object item = null;
            boolean flag = false;
            Object item2 = null;
            String text4 = text;
            String text5 = str;
            hudStats2[sizeDp] = new HudStat(text5, text4, (Color) item2, flag, (String) item, sizeDp3, (DefaultConstructorMarker) obj);
            hudStats[1] = new HudStat("Overshoots", formatText(handMetrics != null ? handMetrics.getOvershoots() : 0.06, idx));
            hudStats[2] = new HudStat("Single Strokes", formatText(handMetrics != null ? handMetrics.getSingle() : 0.71, idx));
            List list = CollectionsKt.listOf(hudStats);
            hudStats = new HudStat[] { new HudStat("Recorded", formatText(mouseMovementSimulator != null ? mouseMovementSimulator.getLastUpdateTimeSec() : 263.0)), new HudStat("Skipped", String.valueOf(mouseMovementSimulator != null ? mouseMovementSimulator.getIdleTicks() : 61)) };
            MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
            renderMouseHand(mouseMovementSimulator, composer, MouseMovementSimulator.STABILITY_FLAGS);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderMouseHandAlt(int idx, Composer composer, int changed) {
        renderMouseHand(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit handleUiState(androidx.compose.runtime.State state, long longVal, MouseMovementSimulator mouseMovementSimulator, long longVal2, long longVal3, DrawScope drawScope) {
        state.getValue();
        for (int i = 1; i < 4; i++) {
            float amount = 0.0F;
            long val = ComposeGraphics.drawScopeSize(drawScope);
            int idx = 0;
            int index = (int) (val & 4294967295L);
            float amount2 = Float.intBitsToFloat(index) * (float) i / 4.0F;
            long val2 = (long) Float.floatToRawIntBits(amount);
            long val3 = (long) Float.floatToRawIntBits(amount2);
            long val4 = ComposeUnits.offset(val2 << 32 | val3 & 4294967295L);
            long val5 = ComposeGraphics.drawScopeSize(drawScope);
            idx = (int) (val5 >> 32);
            int index2 = 0;
            amount = Float.intBitsToFloat(idx);
            val = ComposeGraphics.drawScopeSize(drawScope);
            index2 = (int) (val & 4294967295L);
            float amount3 = Float.intBitsToFloat(index2) * (float) i / 4.0F;
            long val6 = (long) Float.floatToRawIntBits(amount);
            long val7 = (long) Float.floatToRawIntBits(amount3);
            ComposeGraphics.drawLine(drawScope, longVal, val4, ComposeUnits.offset(val6 << 32 | val7 & 4294967295L), 0.0F, 0, null, 0.0F, null, 0, 504);
        }
        if (mouseMovementSimulator != null) {
            ArrayDeque recentSamples = mouseMovementSimulator.getRecentSamples();
            if (recentSamples != null) {
                ArrayDeque arrayDeque = recentSamples;
                if (arrayDeque.size() < 2) {
                    return Unit.INSTANCE;
                }
                double deltaX = ((MouseMovementSimulator.CursorSample) arrayDeque.last()).getDeltaX();
                double value = deltaX - 3.0;
                Iterator it = arrayDeque.iterator();
                if (!it.hasNext()) {
                    throw new NoSuchElementException();
                }
                MouseMovementSimulator.CursorSample cursorSample = (MouseMovementSimulator.CursorSample) it.next();
                double deltaY = cursorSample.getDeltaY();
                while (it.hasNext()) {
                    MouseMovementSimulator.CursorSample cursorSample2 = (MouseMovementSimulator.CursorSample) it.next();
                    double deltaY2 = cursorSample2.getDeltaY();
                    deltaY = Math.max(deltaY, deltaY2);
                }
                double value2 = 60.0;
                double value3 = Math.max(deltaY, value2);
                int index3 = 1;
                for (int j = arrayDeque.size(); index3 < j; index3++) {
                    cursorSample = (MouseMovementSimulator.CursorSample) arrayDeque.get(index3 - 1);
                    MouseMovementSimulator.CursorSample cursorSample3 = (MouseMovementSimulator.CursorSample) arrayDeque.get(index3);
                    if (!cursorSample3.isReleased()) {
                        long val8 = cursorSample3.isClicked() ? longVal2 : longVal3;
                        float amount4 = drawScope(value, drawScope, cursorSample.getDeltaX());
                        float amount5 = drawScopeAlt(drawScope, value3, cursorSample.getDeltaY());
                        long val9 = (long) Float.floatToRawIntBits(amount4);
                        long val10 = (long) Float.floatToRawIntBits(amount5);
                        long val11 = ComposeUnits.offset(val9 << 32 | val10 & 4294967295L);
                        float amount6 = drawScope(value, drawScope, cursorSample3.getDeltaX());
                        amount5 = drawScopeAlt(drawScope, value3, cursorSample3.getDeltaY());
                        val9 = (long) Float.floatToRawIntBits(amount6);
                        val10 = (long) Float.floatToRawIntBits(amount5);
                        ComposeGraphics.drawLine(drawScope, val8, val11, ComposeUnits.offset(val9 << 32 | val10 & 4294967295L), 1.5F, 0, null, 0.0F, null, 0, 496);
                    }
                }
                return Unit.INSTANCE;
            }
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderMouseHand(MouseMovementSimulator mouseMovementSimulator, int idx, Composer composer, int changed) {
        renderMouseHand(mouseMovementSimulator, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    
}
