package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Path_nonAndroidKt;
import androidx.compose.ui.graphics.drawscope.DrawContext;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.DrawTransform;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextLayoutResult;
import androidx.compose.ui.text.TextMeasurer;
import androidx.compose.ui.text.TextMeasurerHelperKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

final class DashboardCalendarChartsUi {
    private DashboardCalendarChartsUi() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    private static long packFloats(float x, float y) {
        long high = (long) Float.floatToRawIntBits(x);
        long low = (long) Float.floatToRawIntBits(y);
        return (high << 32) | (low & 0xFFFFFFFFL);
    }

    private static DashboardCalendarPanel.MacroSlice findSliceByName(List slices, String targetName) {
        for (Object item : slices) {
            DashboardCalendarPanel.MacroSlice slice = (DashboardCalendarPanel.MacroSlice) item;
            if (Objects.equals(slice.getText(), targetName)) {
                return slice;
            }
        }
        return null;
    }

    static void renderDonutChart(List list, long totalTime, String hoveredSliceName, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(517619067);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, list, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(totalTime) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(hoveredSliceName) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(modifier) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            State callbackState = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & (index >> 9));
            Density density = (Density) composer2.consume(CompositionLocalsKt.getLocalDensity());
            float strokePx = ComposeUnits.densityToPx(density, ComposeUnits.dp(22.0F));
            float expandPx = ComposeUnits.densityToPx(density, ComposeUnits.dp(6.0F));
            float gapDegrees = list.size() > 1 ? 2.0F : 0.0F;

            boolean listChanged = (index & 14) == 4 || ((index & 8) != 0 && composer2.changed(list));
            boolean sweepMatched = listChanged | ((index & 112) == 32);
            Object cachedSweeps = composer2.rememberedValue();
            List sweepAngles;
            if (!sweepMatched && cachedSweeps != Composer.Companion.getEmpty()) {
                sweepAngles = (List) cachedSweeps;
            } else {
                List angles = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
                for (Object item : list) {
                    DashboardCalendarPanel.MacroSlice slice = (DashboardCalendarPanel.MacroSlice) item;
                    angles.add(Float.valueOf((float) slice.getTimestamp() / (float) totalTime * 360.0F));
                }
                composer2.updateRememberedValue(angles);
                sweepAngles = angles;
            }

            Object cachedRevealAnim = composer2.rememberedValue();
            Animatable revealAnim;
            if (cachedRevealAnim == Composer.Companion.getEmpty()) {
                revealAnim = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(revealAnim);
            } else {
                revealAnim = (Animatable) cachedRevealAnim;
            }
            boolean revealChanged = composer2.changedInstance(revealAnim);
            Object cachedRevealTask = composer2.rememberedValue();
            Function2 revealTask;
            if (!revealChanged && cachedRevealTask != Composer.Companion.getEmpty()) {
                revealTask = (Function2) cachedRevealTask;
            } else {
                revealTask = new DashboardCalendarTasks.DonutRevealTask(revealAnim, null);
                composer2.updateRememberedValue(revealTask);
            }
            EffectsKt.LaunchedEffect(Unit.INSTANCE, revealTask, composer2, 6);

            boolean mapMatched = (index & 14) == 4 || ((index & 8) != 0 && composer2.changed(list));
            Object cachedHoverMap = composer2.rememberedValue();
            Map hoverAnims;
            if (!mapMatched && cachedHoverMap != Composer.Companion.getEmpty()) {
                hoverAnims = (Map) cachedHoverMap;
            } else {
                int cap = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(list, 10)), 16);
                Map built = new LinkedHashMap(cap);
                for (Object item : list) {
                    DashboardCalendarPanel.MacroSlice slice = (DashboardCalendarPanel.MacroSlice) item;
                    built.put(slice.getText(), ComposeInteraction.animatable(0.0F, 0.0F, 2));
                }
                composer2.updateRememberedValue(built);
                hoverAnims = built;
            }

            boolean hoverBatchMatched = composer2.changedInstance(hoverAnims) | ((index & 896) == 256);
            Object cachedHoverBatch = composer2.rememberedValue();
            Function2 hoverBatchTask;
            if (!hoverBatchMatched && cachedHoverBatch != Composer.Companion.getEmpty()) {
                hoverBatchTask = (Function2) cachedHoverBatch;
            } else {
                hoverBatchTask = new DashboardCalendarTasks.SliceHoverBatchTask(hoverAnims, hoveredSliceName, null);
                composer2.updateRememberedValue(hoverBatchTask);
            }
            EffectsKt.LaunchedEffect(hoveredSliceName, hoverAnims, hoverBatchTask, composer2, 14 & (index >> 6));

            Object cachedDimAnim = composer2.rememberedValue();
            Animatable dimAnim;
            if (cachedDimAnim == Composer.Companion.getEmpty()) {
                dimAnim = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(dimAnim);
            } else {
                dimAnim = (Animatable) cachedDimAnim;
            }
            boolean dimMatched = composer2.changedInstance(dimAnim) | ((index & 896) == 256);
            Object cachedDimTask = composer2.rememberedValue();
            Function2 dimTask;
            if (!dimMatched && cachedDimTask != Composer.Companion.getEmpty()) {
                dimTask = (Function2) cachedDimTask;
            } else {
                dimTask = new DashboardCalendarTasks.DonutDimTask(dimAnim, hoveredSliceName, null);
                composer2.updateRememberedValue(dimTask);
            }
            EffectsKt.LaunchedEffect(hoveredSliceName, dimTask, composer2, 14 & (index >> 6));

            boolean listInstChanged = (index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(list));
            boolean pointerMatched = composer2.changed(callbackState)
                | composer2.changed(strokePx)
                | composer2.changed(expandPx)
                | composer2.changedInstance(sweepAngles)
                | listInstChanged;
            Object cachedPointer = composer2.rememberedValue();
            PointerInputEventHandler pointerHandler;
            if (!pointerMatched && cachedPointer != Composer.Companion.getEmpty()) {
                pointerHandler = (PointerInputEventHandler) cachedPointer;
            } else {
                pointerHandler = new StateSnapshot(strokePx, expandPx, sweepAngles, list, callbackState);
                composer2.updateRememberedValue(pointerHandler);
            }
            Modifier pointerMod = SuspendingPointerInputFilterKt.pointerInput(modifier, list, sweepAngles, pointerHandler);
            ComposeLayoutHelpers.beginLayoutNode(composer2, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false), pointerMod);

            boolean canvasMatched = composer2.changed(strokePx)
                | composer2.changed(expandPx)
                | ((index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(list)))
                | composer2.changedInstance(sweepAngles)
                | composer2.changedInstance(revealAnim)
                | composer2.changedInstance(hoverAnims)
                | composer2.changedInstance(dimAnim)
                | composer2.changed(gapDegrees);
            Object cachedCanvas = composer2.rememberedValue();
            Function1 drawBlock;
            if (!canvasMatched && cachedCanvas != Composer.Companion.getEmpty()) {
                drawBlock = (Function1) cachedCanvas;
            } else {
                final Animatable capturedReveal = revealAnim;
                drawBlock = drawScope -> DashboardCalendarPanel.renderFactor(
                    strokePx, expandPx, list, sweepAngles, capturedReveal, hoverAnims, dimAnim, gapDegrees, (DrawScope) drawScope
                );
                composer2.updateRememberedValue(drawBlock);
            }
            CanvasKt.Canvas(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), drawBlock, composer2, 6);

            DashboardCalendarPanel.MacroSlice activeSlice = findSliceByName(list, hoveredSliceName);
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(1.0F)), Alignment.Companion.getCenterHorizontally(), composer2, 54),
                ComposeLayout.widthIn(Modifier.Companion, 0.0F, ComposeUnits.dp(84.0F), 1)
            );
            if (activeSlice != null) {
                composer2.startReplaceGroup(-331691946);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    DashboardCalendarPanel.extractText(activeSlice.getText()),
                    null,
                    ThemeColors.INSTANCE.onBackground(composer2, 6),
                    null,
                    TextUnitKt.getSp(11),
                    null, null, null, 0L, null,
                    ComposeGraphics.textAlignBox(ComposeGraphics.textAlignCenter()),
                    TextUnitKt.getSp(13),
                    ComposeGraphics.textOverflowEllipsis(),
                    false, 2, 0, null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer2, 24576, 25008, 107498
                );
                String sliceValueLabel = MathKt.roundToInt((double) activeSlice.getTimestamp() * 100.0 / (double) totalTime)
                    + "% \u00b7 " + DashboardCalendarPanel.resolveText(activeSlice.getTimestamp());
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    sliceValueLabel,
                    null,
                    activeSlice.getColor(),
                    null,
                    TextUnitKt.getSp(11),
                    null, null, null, 0L, null,
                    ComposeGraphics.textAlignBox(ComposeGraphics.textAlignCenter()),
                    TextUnitKt.getSp(14),
                    0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer2, 24576, 48, 127978
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-330916419);
                DashboardCalendarPanel.renderPanelSecondaryAlt("Total", composer2, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    DashboardCalendarPanel.resolveText(totalTime),
                    null,
                    ThemeColors.INSTANCE.onBackground(composer2, 6),
                    null,
                    TextUnitKt.getSp(14),
                    null, null, null, 0L, null,
                    ComposeGraphics.textAlignBox(ComposeGraphics.textAlignCenter()),
                    TextUnitKt.getSp(18),
                    0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    composer2, 24576, 48, 127978
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanel(
                    list, totalTime, hoveredSliceName, callback, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    private static double computeMaxHoursCeiling(List list) {
        Iterator it = list.iterator();
        if (!it.hasNext()) {
            throw new NoSuchElementException();
        }
        long maxTime = ((DashboardCalendarPanel.DailyActivity) it.next()).getTime();
        while (it.hasNext()) {
            long candidate = ((DashboardCalendarPanel.DailyActivity) it.next()).getTime();
            if (maxTime < candidate) {
                maxTime = candidate;
            }
        }
        return DashboardCalendarPanel.resolveAmount((double) maxTime / 3600000.0);
    }

    private static List buildPlotPoints(List list, DashboardCalendarPanel.ChartPlotBounds bounds, double maxHours) {
        List points = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
        int idx = 0;
        for (Object item : list) {
            int pos = idx++;
            if (pos < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            DashboardCalendarPanel.DailyActivity activity = (DashboardCalendarPanel.DailyActivity) item;
            float x = bounds.resolveFactor(pos);
            float y = bounds.resolveFactorAlt((float) ((double) activity.getTime() / 3600000.0 / maxHours));
            points.add(ComposeUnits.offsetBox(ComposeUnits.offset(packFloats(x, y))));
        }
        return points;
    }

    private static Integer resolveHoveredDayIndex(MutableState hoverXState, MutableState sizeState, DashboardCalendarPanel.ChartPlotBounds bounds) {
        Float hoverX = DashboardCalendarPanel.resolveFactor(hoverXState);
        if (hoverX == null) {
            return null;
        }
        if (ComposeTextUnitReflectBridge.IntSize_equals_impl0(DashboardCalendarPanel.resolveTimestamp(sizeState), ComposeUnits.intSizeZero())) {
            return null;
        }
        return Integer.valueOf(bounds.resolveCount(hoverX.floatValue()));
    }

    static void renderActivityLineChart(List list, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1021925108);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, list, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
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
            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            long dividerColor = ThemeColors.INSTANCE.divider(composer2, 6);
            long bgColor = ThemeColors.INSTANCE.background(composer2, 6);
            TextStyle axisLabelStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F),
                TextUnitKt.getSp(10),
                null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0,
                TextUnitKt.getSp(12),
                null, null, null, 0, 0, null, 16646140, null
            );
            TextMeasurer textMeasurer = TextMeasurerHelperKt.rememberTextMeasurer(0, composer2, 0, 1);
            Density density = (Density) composer2.consume(CompositionLocalsKt.getLocalDensity());

            boolean listChanged = (index & 14) == 4 || ((index & 8) != 0 && composer2.changed(list));
            Object cachedMaxHours = composer2.rememberedValue();
            double maxHours;
            if (!listChanged && cachedMaxHours != Composer.Companion.getEmpty()) {
                maxHours = ((Number) cachedMaxHours).doubleValue();
            } else {
                Double computed = Double.valueOf(computeMaxHoursCeiling(list));
                composer2.updateRememberedValue(computed);
                maxHours = computed.doubleValue();
            }

            Object cachedSizeState = composer2.rememberedValue();
            MutableState sizeState;
            if (cachedSizeState == Composer.Companion.getEmpty()) {
                sizeState = ComposeStateUtils.mutableStateOf(ComposeUnits.intSizeBox(ComposeUnits.intSizeZero()));
                composer2.updateRememberedValue(sizeState);
            } else {
                sizeState = (MutableState) cachedSizeState;
            }

            long currentSize = DashboardCalendarPanel.resolveTimestamp(sizeState);
            boolean boundsMatched = composer2.changed(currentSize) | composer2.changed(density) | composer2.changed(list.size());
            Object cachedBounds = composer2.rememberedValue();
            DashboardCalendarPanel.ChartPlotBounds plotBounds;
            if (!boundsMatched && cachedBounds != Composer.Companion.getEmpty()) {
                plotBounds = (DashboardCalendarPanel.ChartPlotBounds) cachedBounds;
            } else {
                plotBounds = DashboardCalendarPanel.ChartPlotBounds.COMPANION.resolveTimestamp(currentSize, density, list.size());
                composer2.updateRememberedValue(plotBounds);
            }

            boolean pointsMatched = composer2.changed(plotBounds)
                | ((index & 14) == 4 || ((index & 8) != 0 && composer2.changed(list)))
                | composer2.changed(maxHours);
            Object cachedPoints = composer2.rememberedValue();
            List plotPoints;
            if (!pointsMatched && cachedPoints != Composer.Companion.getEmpty()) {
                plotPoints = (List) cachedPoints;
            } else {
                plotPoints = buildPlotPoints(list, plotBounds, maxHours);
                composer2.updateRememberedValue(plotPoints);
            }

            Animatable revealAnim = (Animatable) ComposeStateUtils.remember(composer2, () -> ComposeInteraction.animatable(0.0F, 0.0F, 2));
            boolean animChanged = composer2.changedInstance(revealAnim);
            Object cachedRevealTask = composer2.rememberedValue();
            Function2 revealTask;
            if (!animChanged && cachedRevealTask != Composer.Companion.getEmpty()) {
                revealTask = (Function2) cachedRevealTask;
            } else {
                revealTask = new DashboardCalendarTasks.ChartRevealTask(revealAnim, null);
                composer2.updateRememberedValue(revealTask);
            }
            EffectsKt.LaunchedEffect(Unit.INSTANCE, revealTask, composer2, 6);

            Object cachedHoverX = composer2.rememberedValue();
            MutableState hoverXState;
            if (cachedHoverX == Composer.Companion.getEmpty()) {
                hoverXState = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(hoverXState);
            } else {
                hoverXState = (MutableState) cachedHoverX;
            }
            Integer hoveredDayIdx = resolveHoveredDayIndex(hoverXState, sizeState, plotBounds);

            Object cachedOnSize = composer2.rememberedValue();
            Function1 onSizeChanged;
            if (cachedOnSize == Composer.Companion.getEmpty()) {
                onSizeChanged = intSize -> DashboardCalendarPanel.resolveUiStateAlt(sizeState, (IntSize) intSize);
                composer2.updateRememberedValue(onSizeChanged);
            } else {
                onSizeChanged = (Function1) cachedOnSize;
            }
            Modifier sizedMod = OnRemeasuredModifierKt.onSizeChanged(modifier, onSizeChanged);

            Object cachedPointer = composer2.rememberedValue();
            PointerInputEventHandler pointerHandler;
            if (cachedPointer == Composer.Companion.getEmpty()) {
                pointerHandler = new DashboardCalendarTasks.ChartHoverPointerHandler(hoverXState);
                composer2.updateRememberedValue(pointerHandler);
            } else {
                pointerHandler = (PointerInputEventHandler) cachedPointer;
            }
            Modifier interactiveMod = SuspendingPointerInputFilterKt.pointerInput(sizedMod, Unit.INSTANCE, pointerHandler);

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                interactiveMod
            );
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            boolean drawMatched = ((index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(list)))
                | composer2.changed(maxHours)
                | composer2.changed(dividerColor)
                | composer2.changed(textMeasurer)
                | composer2.changed(axisLabelStyle)
                | composer2.changedInstance(revealAnim)
                | composer2.changed(primaryColor)
                | composer2.changed(hoveredDayIdx)
                | composer2.changed(bgColor);
            Object cachedDraw = composer2.rememberedValue();
            Function1 drawBlock;
            if (!drawMatched && cachedDraw != Composer.Companion.getEmpty()) {
                drawBlock = (Function1) cachedDraw;
            } else {
                final double capturedMaxHours = maxHours;
                drawBlock = drawScope -> DashboardCalendarPanel.renderRoundedCorner(
                    list, dividerColor, textMeasurer, capturedMaxHours, axisLabelStyle,
                    revealAnim, hoveredDayIdx, primaryColor, bgColor, (DrawScope) drawScope
                );
                composer2.updateRememberedValue(drawBlock);
            }
            CanvasKt.Canvas(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), drawBlock, composer2, 6);

            if (hoveredDayIdx == null) {
                composer2.startReplaceGroup(1885683187);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1885683188);
                final int dayIdx = hoveredDayIdx.intValue();
                DashboardCalendarPanel.renderPanelHelper(
                    boxScope,
                    ComposeUnits.offsetUnbox((Offset) plotPoints.get(dayIdx)),
                    ComposableLambdaKt.rememberComposableLambda(
                        -1133205703,
                        true,
                        (Function2) (composer, number) -> DashboardCalendarPanel.renderContent(
                            list, dayIdx, callback, (Composer) composer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    390
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelAlt(
                    list, callback, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    private static void drawYAxisGridAndLabels(
        DrawScope drawScope,
        DashboardCalendarPanel.ChartPlotBounds chartBounds,
        Rect boundsRect,
        long gridColor,
        TextMeasurer textMeasurer,
        double maxHours,
        TextStyle textStyle
    ) {
        float strokeWidth = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(1.0F));
        float labelGapPx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(8.0F));
        for (int i = 0; i < 3; i++) {
            float y = chartBounds.resolveFactorAlt((float) i / 2.0F);
            long lineStart = ComposeUnits.offset(packFloats(boundsRect.getLeft(), y));
            long lineEnd = ComposeUnits.offset(packFloats(boundsRect.getRight(), y));
            ComposeGraphics.drawLine(drawScope, gridColor, lineStart, lineEnd, strokeWidth, 0, null, 0.0F, null, 0, 496);

            String label = DashboardCalendarPanel.resolveTextSecondary(maxHours * (double) i / 2.0);
            TextLayoutResult layout = ComposeTextUnitReflectBridge.TextMeasurer_measure_7kVAXEo$default(
                textMeasurer, label, textStyle, 0, false, 0, 0L, null, null, null, false, null, 2044, null
            );
            long textSize = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(layout);
            float labelX = boundsRect.getLeft() - labelGapPx - (float) ((int) (textSize >> 32));
            float labelY = y - (float) ((int) (textSize & 0xFFFFFFFFL)) / 2.0F;
            ComposeTextUnitReflectBridge.TextPainterKt_drawText_d8_rzKo$default(
                drawScope, layout, 0L, ComposeUnits.offset(packFloats(labelX, labelY)), 0.0F, null, null, null, 0, 250, null
            );
        }
    }

    private static void drawXAxisDateLabels(
        DrawScope drawScope,
        List list,
        DashboardCalendarPanel.ChartPlotBounds chartBounds,
        Rect boundsRect,
        TextMeasurer textMeasurer,
        TextStyle textStyle
    ) {
        int lastIdx = CollectionsKt.getLastIndex(list);
        Iterable tickIndices = CollectionsKt.distinct(
            CollectionsKt.listOf(new Integer[] { Integer.valueOf(0), Integer.valueOf(lastIdx / 2), Integer.valueOf(lastIdx) })
        );
        float topGapPx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(6.0F));
        for (Object item : tickIndices) {
            int dayIdx = ((Number) item).intValue();
            String formattedDate = ((DashboardCalendarPanel.DailyActivity) list.get(dayIdx))
                .getDate()
                .format(DashboardCalendarPanel.DATE_FORMATTER);
            TextLayoutResult layout = ComposeTextUnitReflectBridge.TextMeasurer_measure_7kVAXEo$default(
                textMeasurer, formattedDate, textStyle, 0, false, 0, 0L, null, null, null, false, null, 2044, null
            );
            long textSize = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(layout);
            float textWidth = (float) ((int) (textSize >> 32));
            float rawX = chartBounds.resolveFactor(dayIdx) - textWidth / 2.0F;
            float clampedX = RangesKt.coerceAtLeast(RangesKt.coerceAtMost(rawX, boundsRect.getRight() - textWidth), boundsRect.getLeft());
            float labelY = boundsRect.getBottom() + topGapPx;
            ComposeTextUnitReflectBridge.TextPainterKt_drawText_d8_rzKo$default(
                drawScope, layout, 0L, ComposeUnits.offset(packFloats(clampedX, labelY)), 0.0F, null, null, null, 0, 250, null
            );
        }
    }

    private static void drawClippedLineAndFill(
        DrawScope drawScope,
        List points,
        Rect boundsRect,
        Animatable revealAnim,
        long primaryColor
    ) {
        Path linePath = DashboardCalendarPanel.resolveFilePath(points);
        Path areaPath = Path_nonAndroidKt.Path();
        ComposeGraphicsReflectBridge.Path_addPath_Uv8p0NA$default(areaPath, linePath, 0L, 2, null);
        long lastRaw = ComposeUnits.offsetUnbox((Offset) CollectionsKt.last(points));
        areaPath.lineTo(Float.intBitsToFloat((int) (lastRaw >> 32)), boundsRect.getBottom());
        long firstRaw = ComposeUnits.offsetUnbox((Offset) CollectionsKt.first(points));
        areaPath.lineTo(Float.intBitsToFloat((int) (firstRaw >> 32)), boundsRect.getBottom());
        areaPath.close();

        float padRight = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(4.0F));
        float clipRight = boundsRect.getLeft()
            + (boundsRect.getRight() - boundsRect.getLeft() + padRight) * KotlinReflectBridge.unboxFloat(revealAnim.getValue());
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        float clipBottom = Float.intBitsToFloat((int) (scopeSize & 0xFFFFFFFFL));
        int intersectOp = ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion);

        DrawContext drawContext = drawScope.getDrawContext();
        long savedSize = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(drawContext);
        drawContext.getCanvas().save();
        try {
            DrawTransform transform = drawContext.getTransform();
            ComposeGraphicsReflectBridge.DrawTransform_clipRect_N_I0leg(transform, 0.0F, 0.0F, clipRight, clipBottom, intersectOp);
            ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(
                drawScope, areaPath, ComposeGraphics.colorWithAlpha(primaryColor, 0.12F), 0.0F, null, null, 0, 60, null
            );
            Stroke lineStroke = KotlinReflectBridge.newSynthetic(
                Stroke.class,
                "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(2.0F)),
                0.0F,
                ComposeGraphics.strokeCapRound(),
                ComposeGraphics.strokeJoinRound(),
                null, 18, null
            );
            ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(
                drawScope, linePath, primaryColor, 0.0F, lineStroke, null, 0, 52, null
            );
        } finally {
            drawContext.getCanvas().restore();
            ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext, savedSize);
        }
    }

    private static void drawHoverMarker(DrawScope drawScope, long pointOffset, Rect boundsRect, long primaryColor, long bgColor) {
        float pointX = Float.intBitsToFloat((int) (pointOffset >> 32));
        long topOffset = ComposeUnits.offset(packFloats(pointX, boundsRect.getTop()));
        long bottomOffset = ComposeUnits.offset(packFloats(pointX, boundsRect.getBottom()));
        ComposeGraphics.drawLine(
            drawScope,
            ComposeGraphics.colorWithAlpha(primaryColor, 0.35F),
            topOffset,
            bottomOffset,
            ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(1.0F)),
            0, null, 0.0F, null, 0, 496
        );
        float radiusPx = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(4.5F));
        ComposeGraphics.drawCircle(drawScope, bgColor, radiusPx, pointOffset, 0.0F, null, null, 0, 120);
        Stroke ringStroke = KotlinReflectBridge.newSynthetic(
            Stroke.class,
            "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
            ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp(2.0F)),
            0.0F, 0, 0, null, 30, null
        );
        ComposeGraphics.drawCircle(drawScope, primaryColor, radiusPx, pointOffset, 0.0F, ringStroke, null, 0, 104);
    }

    static Unit drawActivityLineCanvas(
        List list,
        long gridColor,
        TextMeasurer textMeasurer,
        double maxHours,
        TextStyle textStyle,
        Animatable animatable,
        Integer hoveredDayIdx,
        long primaryColor,
        long bgColor,
        DrawScope drawScope
    ) {
        long rawSize = ComposeGraphics.drawScopeSize(drawScope);
        int widthPx = MathKt.roundToInt(Float.intBitsToFloat((int) (rawSize >> 32)));
        int heightPx = MathKt.roundToInt(Float.intBitsToFloat((int) (rawSize & 0xFFFFFFFFL)));
        long intSize = ComposeUnits.intSize(((long) widthPx << 32) | ((long) heightPx & 0xFFFFFFFFL));
        DashboardCalendarPanel.ChartPlotBounds chartBounds = DashboardCalendarPanel.ChartPlotBounds.COMPANION.resolveTimestamp(
            intSize, drawScope, list.size()
        );
        Rect boundsRect = chartBounds.getBoundsRect();
        if (list.isEmpty() || boundsRect.getRight() - boundsRect.getLeft() <= 0.0F || boundsRect.getBottom() - boundsRect.getTop() <= 0.0F) {
            return Unit.INSTANCE;
        }
        List points = buildPlotPoints(list, chartBounds, maxHours);
        drawYAxisGridAndLabels(drawScope, chartBounds, boundsRect, gridColor, textMeasurer, maxHours, textStyle);
        drawXAxisDateLabels(drawScope, list, chartBounds, boundsRect, textMeasurer, textStyle);
        drawClippedLineAndFill(drawScope, points, boundsRect, animatable, primaryColor);
        if (hoveredDayIdx != null) {
            long pointOffset = ComposeUnits.offsetUnbox((Offset) points.get(hoveredDayIdx.intValue()));
            drawHoverMarker(drawScope, pointOffset, boundsRect, primaryColor, bgColor);
        }
        return Unit.INSTANCE;
    }
}
