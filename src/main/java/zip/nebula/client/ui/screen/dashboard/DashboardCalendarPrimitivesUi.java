package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Path_nonAndroidKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.RouteDropdownMenu;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

final class DashboardCalendarPrimitivesUi {

    private DashboardCalendarPrimitivesUi() {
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

    static Unit renderDonutArcs(
        float strokePx,
        float expandPx,
        List list,
        List sweepAngles,
        Animatable revealAnim,
        Map hoverAnims,
        Animatable dimAnim,
        float gapDegrees,
        DrawScope drawScope
    ) {
        long scopeSize = ComposeGraphics.drawScopeSize(drawScope);
        float scopeWidth = Float.intBitsToFloat((int) (scopeSize >> 32));
        float scopeHeight = Float.intBitsToFloat((int) (scopeSize & 0xFFFFFFFFL));
        float diameter = Math.min(scopeWidth, scopeHeight) - strokePx - expandPx;
        float topLeftX = (scopeWidth - diameter) / 2.0F;
        float topLeftY = (scopeHeight - diameter) / 2.0F;
        long topLeftOffset = ComposeUnits.offset(packFloats(topLeftX, topLeftY));
        long arcSize = ComposeUnits.sizeRaw(packFloats(diameter, diameter));

        float currentAngle = -90.0F;
        float revealProgress = KotlinReflectBridge.unboxFloat(revealAnim.getValue());
        float dimProgress = KotlinReflectBridge.unboxFloat(dimAnim.getValue());
        int idx = 0;
        for (Object item : list) {
            int pos = idx++;
            if (pos < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            DashboardCalendarPanel.MacroSlice macroSlice = (DashboardCalendarPanel.MacroSlice) item;
            float sweep = KotlinReflectBridge.unboxFloat(sweepAngles.get(pos)) * revealProgress;
            Animatable sliceHoverAnim = (Animatable) hoverAnims.get(macroSlice.getText());
            float hoverAmount = sliceHoverAnim != null ? KotlinReflectBridge.unboxFloat(sliceHoverAnim.getValue()) : 0.0F;
            float alpha = 1.0F - 0.55F * dimProgress * (1.0F - hoverAmount);
            if (sweep > gapDegrees) {
                Stroke arcStroke = KotlinReflectBridge.newSynthetic(
                    Stroke.class,
                    "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                    strokePx + expandPx * hoverAmount,
                    0.0F, 0, 0, null, 30, null
                );
                ComposeGraphicsReflectBridge.DrawScope_drawArc_yD3GUKo$default(
                    drawScope,
                    ComposeGraphics.colorWithAlpha(macroSlice.getColor(), alpha),
                    currentAngle + gapDegrees / 2.0F,
                    sweep - gapDegrees,
                    false,
                    topLeftOffset,
                    arcSize,
                    0.0F,
                    arcStroke,
                    null,
                    0,
                    832,
                    null
                );
            }
            currentAngle += sweep;
        }
        return Unit.INSTANCE;
    }

    private static boolean hasNoPositiveActivity(List list) {
        if (list.isEmpty()) {
            return true;
        }
        for (Object item : list) {
            DashboardCalendarPanel.DailyActivity dailyActivity = (DashboardCalendarPanel.DailyActivity) item;
            if (dailyActivity.getTime() > 0L) {
                return false;
            }
        }
        return true;
    }

    static Unit renderActivityCardBody(List list, Function1 callback, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0),
                ComposeLayout.paddingAll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(16.0F))
            );
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            DashboardCalendarPanel.renderPanelItem("Activity", "Daily macro time over the last 30 days. Hover a day for details.", composer, 54);
            SpacerKt.Spacer(ComposeLayout.height(Modifier.Companion, ComposeUnits.dp(12.0F)), composer, 6);
            if (hasNoPositiveActivity(list)) {
                composer.startReplaceGroup(2105019528);
                DashboardCalendarPanel.renderPanelAltAlt("No recent macro activity", composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(2105101337);
                DashboardCalendarPanel.renderPanelSecondary(
                    list,
                    callback,
                    ComposeLayout.columnWeight(columnScope, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 1.0F, false, 2),
                    composer,
                    0,
                    0
                );
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static long sumMacroTimestamps(List list) {
        long sum = 0L;
        for (Object item : list) {
            sum += ((DashboardCalendarPanel.MacroSlice) item).getTimestamp();
        }
        return RangesKt.coerceAtLeast(sum, 1L);
    }

    static void renderMacroMixCard(List list, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1105224288);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, list, 4, 2);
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
            MutableState hoveredState = (MutableState) ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            boolean listChanged = (index & 14) == 4 || ((index & 8) != 0 && composer2.changed(list));
            Object cachedTotal = composer2.rememberedValue();
            if (listChanged || cachedTotal == Composer.Companion.getEmpty()) {
                cachedTotal = Long.valueOf(sumMacroTimestamps(list));
                composer2.updateRememberedValue(cachedTotal);
            }
            long totalTime = KotlinReflectBridge.unboxLong(cachedTotal);
            DashboardCalendarPanel.renderPanelEntry(
                modifier,
                ComposableLambdaKt.rememberComposableLambda(
                    1804617407,
                    true,
                    (Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContentExtra(
                        list, totalTime, hoveredState, (BoxScope) boxScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                48 | (14 & (index >> 3)),
                0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelSecondaryExtra(
                    list, capturedMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderErrorBannerAnimated(List list, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1832060875);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, list, 4, 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            AnimatedVisibilityKt.AnimatedVisibility(
                true,
                null,
                ComposeInteraction.fadeIn(null, 0.0F, 3),
                null,
                null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    1297070685,
                    true,
                    (Function3) (animatedVisibilityScope, composer, number) -> DashboardCalendarPanel.renderContentSecondary(
                        list, (AnimatedVisibilityScope) animatedVisibilityScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                196998,
                26
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelVariant(list, idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    static void renderCardSectionHeader(String str, String str2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1012290219);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer2, 6),
                Modifier.Companion
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str.toUpperCase(Locale.ROOT),
                null,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F),
                null,
                TextUnitKt.getSp(11),
                null,
                FontWeight.Companion.getBold(),
                null,
                TextUnitKt.getSp(1),
                null, null,
                TextUnitKt.getSp(14),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2, 102260736, 48, 128682
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str2,
                null,
                ThemeColors.INSTANCE.onSurface(composer2, 6),
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null,
                TextUnitKt.getSp(16),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2,
                24576 | (14 & (index >> 3)),
                48,
                129002
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelExtraA(
                    str, str2, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static Unit renderRefreshButton(boolean flag, Function0 action, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier buttonMod = ComposeUiReflectBridge.ClickableKt_clickable_oSLSa3U$default(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(34.0F)), RoundedCornerShapeKt.getCircleShape()),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.12F),
                    null,
                    2
                ),
                !flag,
                null, null, null,
                action,
                14,
                null
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false),
                buttonMod
            );
            if (flag) {
                composer.startReplaceGroup(-889902501);
                ComposeUiReflectBridge.ProgressIndicatorKt_CircularProgressIndicator_4lLiAd8(
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(18.0F)),
                    ThemeColors.INSTANCE.primary(composer, 6),
                    ComposeUnits.dp(2.0F),
                    0L, 0, 0.0F, composer, 390, 56
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-889601274);
                Painter painter = ComposeImageResources.rememberIconPainter("refresh-cw", composer, 6);
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    painter,
                    "Refresh profile",
                    ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(18.0F)),
                    ThemeColors.INSTANCE.onSurface(composer, 6),
                    composer,
                    432 | Painter.$stable,
                    0
                );
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderKeyValueRow(String str, String str2, long longVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-286193815);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(longVal) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getSpaceBetween(), Alignment.Companion.getTop(), composer2, 6),
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2, 24576 | (14 & index), 0, 131050
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str2, null, longVal, null, TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2, 24576 | (14 & (index >> 3)) | (896 & index), 0, 131050
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanel(
                    str, str2, longVal, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static Unit renderErrorBannerBody(List list, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier bannerMod = ComposeLayout.paddingAll(
                ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                        ),
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer, 6), 0.08F),
                        null,
                        2
                    ),
                    ComposeUnits.dp(1.0F),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer, 6), 0.25F),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                ),
                ComposeUnits.dp(10.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer, 54),
                bannerMod
            );
            Painter painter = ComposeImageResources.rememberIconPainter("alert-triangle", composer, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                painter,
                null,
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(16.0F)),
                ThemeColors.INSTANCE.error(composer, 6),
                composer,
                432 | Painter.$stable,
                0
            );
            TextStyle errStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                0L, TextUnitKt.getSp(11), null, null, null, null, null, 0L, null, null, null, 0L,
                null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                KotlinStringUtils.joinToString(list, " \u00b7 "),
                null,
                ThemeColors.INSTANCE.onSurface(composer, 6),
                null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                errStyle, composer, 0, 0, 131066
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Path buildSmoothCurvePath(List list) {
        Path path = Path_nonAndroidKt.Path();
        long firstRaw = ComposeUnits.offsetUnbox((Offset) CollectionsKt.first(list));
        path.moveTo(
            Float.intBitsToFloat((int) (firstRaw >> 32)),
            Float.intBitsToFloat((int) (firstRaw & 0xFFFFFFFFL))
        );
        for (int index = 1, size = list.size(); index < size; index++) {
            long prevRaw = ComposeUnits.offsetUnbox((Offset) list.get(index - 1));
            long currRaw = ComposeUnits.offsetUnbox((Offset) list.get(index));
            float prevX = Float.intBitsToFloat((int) (prevRaw >> 32));
            float prevY = Float.intBitsToFloat((int) (prevRaw & 0xFFFFFFFFL));
            float currX = Float.intBitsToFloat((int) (currRaw >> 32));
            float currY = Float.intBitsToFloat((int) (currRaw & 0xFFFFFFFFL));
            float midX = (prevX + currX) / 2.0F;
            path.cubicTo(midX, prevY, midX, currY, currX, currY);
        }
        return path;
    }

    static Unit renderUnavailableBody(Function0 action, BoxScope boxScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(boxScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)), Alignment.Companion.getCenterHorizontally(), composer, 54),
                boxScope.align(Modifier.Companion, Alignment.Companion.getCenter())
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Profile data is unavailable", null, ThemeColors.INSTANCE.onBackground(composer, 6), null, 0L,
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer, 6, 0, 131066
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Check your connection and try again.", null, ThemeColors.INSTANCE.onSurface(composer, 6), null, 0L,
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 6, 0, 131066
            );
            RouteDropdownMenu.renderPanel("Retry", "refresh-cw", true, action, false, composer, 438, 16);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderMicroLabel(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-199674052);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str.toUpperCase(Locale.ROOT),
                null,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F),
                null,
                TextUnitKt.getSp(9),
                null,
                FontWeight.Companion.getBold(),
                null,
                TextUnitKt.getSp(0.8),
                null, null,
                TextUnitKt.getSp(12),
                0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2, 102260736, 48, 128682
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelSecondary(
                    str, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderCenteredEmptyText(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1399251367);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false),
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            TextStyle emptyStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                0L, TextUnitKt.getSp(13), null, null, null, null, null, 0L, null, null, null, 0L,
                null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, 0L,
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                emptyStyle, composer2, 14 & index, 0, 131066
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> DashboardCalendarPanel.renderPanelAltAlt(
                    str, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }
}
