package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.text.TextMeasurer;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.identity.UserProfile;
import zip.nebula.client.network.dto.feature.ProfileChangelog;
import zip.nebula.client.network.dto.telemetry.ProfileDashboardData;
import zip.nebula.client.network.dto.telemetry.ProfileLeaderboardSummary;
import zip.nebula.client.network.dto.telemetry.Statistics;
import zip.nebula.client.ui.compose.adapter.MeasurePolicyAdapter;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;

public final class DashboardCalendarPanel {
    public static final RoundedCornerShape roundedCornerShape;
    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);
    public static final DateTimeFormatter ALT_DATE_FORMATTER = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH);
    public static final List items;

    static {
        roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(12.0F));
        items = CollectionsKt.listOf(new Color[] {
            ComposeGraphics.colorBox(ColorKt.Color(4286865090L)),
            ComposeGraphics.colorBox(ColorKt.Color(4292238769L)),
            ComposeGraphics.colorBox(ColorKt.Color(4294930321L)),
            ComposeGraphics.colorBox(ColorKt.Color(4294940273L)),
            ComposeGraphics.colorBox(ColorKt.Color(4294952799L)),
            ComposeGraphics.colorBox(ColorKt.Color(4294572145L)),
            ComposeGraphics.colorBox(ColorKt.Color(4284773515L))
        });
    }

    public static final Unit renderContent(List list, int idx, Function1 callback, Composer composer, int changed) {
        return DashboardCalendarLazySlotsUi.renderDayTooltipItem(list, idx, callback, composer, changed);
    }

    public static final Unit renderPanel(Function0 action, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarPanelComponents.renderPanel(action, boxScope, composer, idx);
    }

    static final void renderPanel(ProfileLeaderboardSummary profileLeaderboardSummary, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarPanelSections.renderPanel(profileLeaderboardSummary, modifier, composer2, idx, defaultFlags);
    }

    static final void renderPanelAlt(DailyActivity dailyActivity, Function1 callback, Composer composer2, int idx) {
        DashboardCalendarPanelSections.renderPanelAlt(dailyActivity, callback, composer2, idx);
    }

    public static final Unit renderContent(ProfileChangelog profileChangelog, List list, MutableState state, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarPanelSections.renderContent(profileChangelog, list, state, boxScope, composer, idx);
    }

    public static final Unit renderPanel(Painter painter, String str, int idx, Shape shape, int index, int offset, Composer composer, int changed) {
        renderPanel(painter, str, idx, shape, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(String str, int idx, Composer composer, int changed) {
        renderPanelFallback(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final void updateUiState(MutableState state, boolean flag) {
        state.setValue(Boolean.valueOf(flag));
    }

    public static final boolean canHandleSnakeMessage(State state) {
        return canHandleSnakeMessageSecondary(state);
    }

    static final ProfileDashboardData resolveEntry(MutableState state) {
        return (ProfileDashboardData) state.getValue();
    }

    public static final int resolveCount(MutableIntState intState) {
        return intState.getIntValue();
    }

    public static final Unit renderContent(Painter painter, UserProfile userProfile, String str, Painter painter2, long longVal, boolean flag, Function0 action, BoxScope boxScope, Composer composer2, int idx) {
        return DashboardCalendarPanelComponents.renderContent(painter, userProfile, str, painter2, longVal, flag, action, boxScope, composer2, idx);
    }

    public static final Unit resolveEntry(MacroSlice macroSlice, MutableState state, boolean flag) {
        if (flag) {
            state.setValue(macroSlice.getText());
        } else if (Objects.equals(resolveTextAlt(state), macroSlice.getText())) {
            state.setValue(null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(String str, int idx, Composer composer, int changed) {
        renderPanelSecondaryAlt(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final void updateUiStateAlt(MutableState state, Painter painter) {
        state.setValue(painter);
    }

    static final String resolveText(long longVal) {
        return DashboardCalendarPanelComponents.resolveText(longVal);
    }

    static final void renderPanel(List list, Composer composer2, int idx) {
        DashboardCalendarPrimitivesUi.renderErrorBannerAnimated(list, composer2, idx);
    }

    static final List resolveItems(Statistics statistics) {
        return DashboardCalendarPanelComponents.resolveItems(statistics);
    }

    public static final Unit renderPanelAlt(DailyActivity dailyActivity, Function1 callback, int idx, Composer composer, int changed) {
        renderPanelAlt(dailyActivity, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final Map resolveEntries(Statistics statistics) {
        return DashboardCalendarPanelComponents.resolveEntries(statistics);
    }

    static final void renderPanelExtra(MacroSlice macroSlice, double doubleVal, Function1 callback, Composer composer2, int idx) {
        DashboardCalendarPanelSections.renderPanelExtra(macroSlice, doubleVal, callback, composer2, idx);
    }

    public static final Unit renderFactor(float floatVal, float floatVal2, List list, List list2, Animatable animatable, Map map, Animatable animatable2, float floatVal3, DrawScope drawScope) {
        return DashboardCalendarPanelComponents.renderFactor(floatVal, floatVal2, list, list2, animatable, map, animatable2, floatVal3, drawScope);
    }

    public static final void renderContent(Composer composer2, int idx) {
        DashboardCalendarPanelSections.renderContent(composer2, idx);
    }

    public static final Unit renderPanel(String str, String str2, long longVal, int idx, Composer composer, int changed) {
        renderPanelData(str, str2, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(boolean flag, Function0 action, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        return DashboardCalendarPanelComponents.renderContentAlt(flag, action, animatedVisibilityScope, composer, idx);
    }

    public static final Unit renderContent(MutableState state, LazyItemScope lazyItemScope, Composer composer, int idx) {
        return DashboardCalendarLazySlotsUi.renderBottomSplitItem(state, lazyItemScope, composer, idx);
    }

    public static final void updateUiStateExtra(MutableState state, Float floatVal) {
        state.setValue(floatVal);
    }

    static final Path resolveFilePath(List list) {
        return DashboardCalendarPanelComponents.resolveFilePath(list);
    }

    public static final Unit renderPanelEntry(Statistics statistics, int idx, Composer composer, int changed) {
        renderPanelSecondary(statistics, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final String resolveTextAlt(MutableState state) {
        return (String) state.getValue();
    }

    public static final Unit renderPanelAltAlt(String str, int idx, Composer composer, int changed) {
        renderPanelAltAlt(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final void renderPanelAlt(List list, long longVal, String str, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarPanelSections.renderPanelAlt(list, longVal, str, callback, modifier, composer2, idx, defaultFlags);
    }

    public static final Unit renderPanelAlt(List list, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelSecondaryAlt(list, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(String str, Painter painter, int idx, Composer composer, int changed) {
        renderPanelState(str, painter, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final void renderPanelItem(String str, String str2, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelItem(str, str2, composer2, idx);
    }

    static final void renderPanelEntry(Modifier modifier, Function3 content, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarPanelComponents.renderPanelEntry(modifier, content, composer2, idx, defaultFlags);
    }

    static final void renderPanelData(Statistics statistics, List list, Composer composer2, int idx) {
        DashboardCalendarPanelSections.renderPanelData(statistics, list, composer2, idx);
    }

    public static final Unit renderPanelExtra(BoxScope boxScope, long longVal, Function2 block, int idx, Composer composer, int changed) {
        renderPanelHelper(boxScope, longVal, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final void renderPanelSecondary(List list, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarPanelSections.renderPanelSecondary(list, callback, modifier, composer2, idx, defaultFlags);
    }

    public static final Unit renderPanelEntry(Color color, String str, String str2, int idx, Composer composer, int changed) {
        renderPanelRef(color, str, str2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final Painter renderPanelAlt(String str, Composer composer, int idx) {
        return DashboardCalendarPanelComponents.renderPanelAlt(str, composer, idx);
    }

    public static final Unit renderPanelItem(List list, ProfileLeaderboardSummary profileLeaderboardSummary, int idx, Composer composer, int changed) {
        renderPanelImpl(list, profileLeaderboardSummary, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final void renderPanelState(String str, Painter painter, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelState(str, painter, composer2, idx);
    }

    public static final void updateUiStateEntry(MutableState state, ProfileDashboardData profileDashboardData) {
        state.setValue(profileDashboardData);
    }

    static final void renderPanelExtra(Function0 action, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelExtra(action, composer2, idx);
    }

    public static final Unit renderContentAlt(Statistics statistics, MutableState state, MutableIntState intState, LazyItemScope lazyItemScope, Composer composer, int idx) {
        return DashboardCalendarPanelComponents.renderContentAlt(statistics, state, intState, lazyItemScope, composer, idx);
    }

    public static final Unit renderRoundedCorner(List list, long longVal, TextMeasurer textMeasurer, double doubleVal, TextStyle textStyle, Animatable animatable, Integer intVal, long longVal2, long longVal3, DrawScope drawScope) {
        return DashboardCalendarPanelSections.renderRoundedCorner(list, longVal, textMeasurer, doubleVal, textStyle, animatable, intVal, longVal2, longVal3, drawScope);
    }

    static final void renderPanelData(String str, String str2, long longVal, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelData(str, str2, longVal, composer2, idx);
    }

    public static final Unit findItems(List list, MutableState state, String str) {
        return DashboardCalendarPanelComponents.findItems(list, state, str);
    }

    static final void renderPanelState(Statistics statistics, boolean flag, Function0 action, Composer composer2, int idx) {
        DashboardCalendarPanelSections.renderPanelState(statistics, flag, action, composer2, idx);
    }

    static final double resolveAmount(double doubleVal) {
        return DashboardCalendarLazySlotsUi.snapAxisCeiling(doubleVal);
    }

    static final void renderPanelSecondary(Statistics statistics, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelSecondary(statistics, composer2, idx);
    }

    public static final Unit renderContentExtra(Statistics statistics, List list, LazyItemScope lazyItemScope, Composer composer, int idx) {
        return DashboardCalendarLazySlotsUi.renderChartsRowItem(statistics, list, lazyItemScope, composer, idx);
    }

    static final void renderPanel(Painter painter, String str, int idx, Shape shape, Composer composer2, int changed, int defaultFlags) {
        DashboardCalendarPanelComponents.renderPanel(painter, str, idx, shape, composer2, changed, defaultFlags);
    }

    public static final Unit renderPanelItem(ProfileLeaderboardSummary profileLeaderboardSummary, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanel(profileLeaderboardSummary, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    static final void renderPanelHelper(BoxScope boxScope, long longVal, Function2 block, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelHelper(boxScope, longVal, block, composer2, idx);
    }

    public static final Unit renderContentExtra(List list, long longVal, MutableState state, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarPanelSections.renderContentExtra(list, longVal, state, boxScope, composer, idx);
    }

    static final void renderPanelSecondaryAlt(List list, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarPanelComponents.renderPanelSecondaryAlt(list, callback, modifier, composer2, idx, defaultFlags);
    }

    static final boolean canHandleSnakeMessageSecondary(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final Unit renderPanelEntry(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveMutableIntSecondary(MutableIntState intState) {
        intState.setIntValue(intState.getIntValue() + 1);
        return Unit.INSTANCE;
    }

    static final String extractText(String str) {
        return DashboardCalendarLazySlotsUi.humanizeMacroKey(str);
    }

    static final void renderPanelSecondaryAlt(String str, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelSecondaryAlt(str, composer2, idx);
    }

    public static final Unit renderContentAlt(MutableIntState intState, LazyItemScope lazyItemScope, Composer composer, int idx) {
        return DashboardCalendarLazySlotsUi.renderUnavailableRetryItem(intState, lazyItemScope, composer, idx);
    }

    static final long resolveTimestamp(MutableState state) {
        return ComposeUnits.intSizeUnbox((IntSize) state.getValue());
    }

    public static final Unit renderContentSecondary(List list, Function1 callback, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarPanelComponents.renderContentSecondary(list, callback, boxScope, composer, idx);
    }

    public static final Unit renderPanelSecondaryExtra(List list, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelImpl(list, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelData(long longVal, String str, int idx, int index, Composer composer, int changed) {
        renderPanelVariant(longVal, str, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelState(MacroSlice macroSlice, double doubleVal, Function1 callback, int idx, Composer composer, int changed) {
        renderPanelExtra(macroSlice, doubleVal, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Function1 resolveHandlerAlt(State state) {
        return (Function1) state.getValue();
    }

    static final Painter resolvePainter(MutableState state) {
        return (Painter) state.getValue();
    }

    static final void renderPanelAltAlt(String str, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelAltAlt(str, composer2, idx);
    }

    static final void renderPanelImpl(List list, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarPanelComponents.renderPanelImpl(list, modifier, composer2, idx, defaultFlags);
    }

    static final void updateUiStateItem(MutableState state, String str) {
        state.setValue(str);
    }

    static final String resolveTextSecondary(double doubleVal) {
        return DashboardCalendarLazySlotsUi.formatHoursLabel(doubleVal);
    }

    public static final Unit renderPanelAlt(List list, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelSecondary(list, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelHelper(Modifier modifier, Function3 content, int idx, int index, Composer composer, int changed) {
        renderPanelEntry(modifier, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(ProfileLeaderboardSummary profileLeaderboardSummary, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarPanelSections.renderContentExtra(profileLeaderboardSummary, boxScope, composer, idx);
    }

    public static final Unit renderContentSecondary(List list, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        return DashboardCalendarPanelComponents.renderContentSecondary(list, animatedVisibilityScope, composer, idx);
    }

    static final void renderPanelVariant(long longVal, String str, int idx, Composer composer2, int changed) {
        DashboardCalendarPanelSections.renderPanelVariant(longVal, str, idx, composer2, changed);
    }

    static final List collectItems(Map map) {
        return DashboardCalendarPanelComponents.collectItems(map);
    }

    public static final Unit renderPanelHelper(Function0 action, int idx, Composer composer, int changed) {
        renderPanelExtra(action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentEntry(List list, LazyItemScope lazyItemScope, Composer composer, int idx) {
        return DashboardCalendarLazySlotsUi.renderErrorsBannerItem(list, lazyItemScope, composer, idx);
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        state.setValue(str);
        return Unit.INSTANCE;
    }

    static final long resolveTimestampAlt(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final String resolveTextEntry(Number number) {
        return NumberFormat.getIntegerInstance().format(number);
    }

    static final void renderPanelImpl(List list, ProfileLeaderboardSummary profileLeaderboardSummary, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelImpl(list, profileLeaderboardSummary, composer2, idx);
    }

    public static final Unit renderPanelValue(Statistics statistics, List list, int idx, Composer composer, int changed) {
        renderPanelData(statistics, list, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveStatistics(Statistics statistics, MutableState state, MutableIntState intState, MutableState state2, List list, LazyListScope lazyListScope) {
        return DashboardCalendarPanelComponents.resolveStatistics(statistics, state, intState, state2, list, lazyListScope);
    }

    public static final Function1 resolveHandlerFallback(State state) {
        return (Function1) state.getValue();
    }

    static final void renderPanelRef(Color color, String str, String str2, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelRef(color, str, str2, composer2, idx);
    }

    static final boolean canHandleUiState(MutableState state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    public static final Unit renderPanelVariant(List list, int idx, Composer composer, int changed) {
        renderPanel(list, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(List list, long longVal, String str, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(list, longVal, str, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelImpl(Statistics statistics, boolean flag, Function0 action, int idx, Composer composer, int changed) {
        renderPanelState(statistics, flag, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentItem(Statistics statistics, LazyItemScope lazyItemScope, Composer composer, int idx) {
        return DashboardCalendarLazySlotsUi.renderMetricsRowItem(statistics, lazyItemScope, composer, idx);
    }

    static final Float resolveFactor(MutableState state) {
        return (Float) state.getValue();
    }

    public static final Unit renderContentData(DashboardMetric dashboardMetric, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarPanelComponents.renderContentData(dashboardMetric, boxScope, composer, idx);
    }

    static final int resolveCountSecondary(MutableIntState intState) {
        return intState.getIntValue();
    }

    static final void renderPanelSecondaryAlt(List list, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarPanelComponents.renderPanelSecondaryAlt(list, modifier, composer2, idx, defaultFlags);
    }

    public static final Unit renderPanelExtraA(String str, String str2, int idx, Composer composer, int changed) {
        renderPanelItem(str, str2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final String resolveTextSecondaryAlt(MutableState state) {
        return (String) state.getValue();
    }

    static final String resolveTextAltAlt(double doubleVal) {
        return DashboardCalendarLazySlotsUi.formatCompactCount(doubleVal);
    }

    static final void renderPanelFallback(String str, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelFallback(str, composer2, idx);
    }

    public static final Unit renderPanelSecondary(List list, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelSecondaryAlt(list, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateAlt(MutableState state, IntSize intSize) {
        state.setValue(ComposeUnits.intSizeBox(ComposeUnits.intSizeUnbox(intSize)));
        return Unit.INSTANCE;
    }

    public static final class ActionCallback implements Function1 {
        public final List items;
        public final long timestamp;

        public ActionCallback(List items2, long timestamp2) {
            this.items = items2;
            this.timestamp = timestamp2;
        }

        public final long resolveItems(String str) {
            for (Object item : this.items) {
                MacroSlice macroSlice = (MacroSlice) item;
                if (Objects.equals(macroSlice.getText(), str)) {
                    return macroSlice.getColor();
                }
            }
            return this.timestamp;
        }

        @Override
        public Object invoke(Object obj) {
            return ComposeGraphics.colorBox(this.resolveItems((String) obj));
        }
    }

    public static final class LayoutMeasurePolicy extends MeasurePolicyAdapter {
        public final long timestamp;

        public LayoutMeasurePolicy(long timestamp2) {
            this.timestamp = timestamp2;
        }

        @Override
        public final MeasureResult measure_3p2s80s(MeasureScope measureScope, List list, long longVal) {
            return DashboardCalendarLazySlotsUi.measureTooltipLayout(measureScope, list, longVal, this.timestamp);
        }

        public static final Unit resolveTimestamp(long longVal, Placeable placeable, long longVal2, PlacementScope placementScope) {
            return DashboardCalendarLazySlotsUi.placeTooltip(longVal, placeable, longVal2, placementScope);
        }
    }

    public static final class EmptyDashboardSlot {
        public static final EmptyDashboardSlot INSTANCE = new EmptyDashboardSlot();
        public static Function3 placeholderItemSlot = ComposableLambdaKt.composableLambdaInstance(
            -1660031075,
            false,
            (Function3) (lazyItemScope, composer, number) -> DashboardCalendarLazySlotsUi.renderEmptyLoadingPlaceholder(
                (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
            )
        );

        public static final Unit renderEmptyItem(LazyItemScope lazyItemScope, Composer composer, int idx) {
            return DashboardCalendarLazySlotsUi.renderEmptyLoadingPlaceholder(lazyItemScope, composer, idx);
        }

        public final Function3 getPlaceholderItemSlot() {
            return placeholderItemSlot;
        }
    }

    public static final class DailyActivity {
        public final LocalDate date;
        public final long time;
        public final Map byMacro;

        public DailyActivity(LocalDate date2, long time2, Map byMacro2) {
            this.date = date2;
            this.time = time2;
            this.byMacro = byMacro2;
        }

        public final LocalDate getDate() { return this.date; }
        public final long getTime() { return this.time; }
        public final Map getByMacro() { return this.byMacro; }

        @Override
        public String toString() {
            return "DailyActivity(date=" + this.date + ", time=" + this.time + ", byMacro=" + this.byMacro + ")";
        }

        @Override
        public int hashCode() {
            return (this.date.hashCode() * 31 + Long.hashCode(this.time)) * 31 + this.byMacro.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof DailyActivity d)) {
                return false;
            }
            return Objects.equals(this.date, d.date) && this.time == d.time && Objects.equals(this.byMacro, d.byMacro);
        }
    }

    public static final class DashboardMetric {
        public final String label;
        public final String value;
        public final String icon;
        public final long color;

        public DashboardMetric(String label2, String value2, String icon2, long color2) {
            this.label = label2;
            this.value = value2;
            this.icon = icon2;
            this.color = color2;
        }

        public DashboardMetric(String str, String str2, String str3, long longVal, DefaultConstructorMarker defaultMarker) {
            this(str, str2, str3, longVal);
        }

        public final String getLabel() { return this.label; }
        public final String getValue() { return this.value; }
        public final String getIcon() { return this.icon; }
        public final long getColor() { return this.color; }

        @Override
        public String toString() {
            return "Metric(label=" + this.label + ", value=" + this.value + ", icon=" + this.icon + ", color=" + ComposeGraphics.colorToString(this.color) + ")";
        }

        @Override
        public int hashCode() {
            int h = (this.label.hashCode() * 31 + this.value.hashCode()) * 31 + this.icon.hashCode();
            return h * 31 + ComposeGraphics.colorHashCode(this.color);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof DashboardMetric m)) {
                return false;
            }
            return Objects.equals(this.label, m.label)
                && Objects.equals(this.value, m.value)
                && Objects.equals(this.icon, m.icon)
                && ComposeGraphics.colorEquals(this.color, m.color);
        }
    }

    public static final class MacroSlice {
        public final String text;
        public final long timestamp;
        public final long color;

        public MacroSlice(String text2, long timestamp2, long color2) {
            this.text = text2;
            this.timestamp = timestamp2;
            this.color = color2;
        }

        public MacroSlice(String str, long longVal, long longVal2, DefaultConstructorMarker defaultMarker) {
            this(str, longVal, longVal2);
        }

        public final String getText() { return this.text; }
        public final long getTimestamp() { return this.timestamp; }
        public final long getColor() { return this.color; }

        @Override
        public String toString() {
            return "MacroSlice(name=" + this.text + ", value=" + this.timestamp + ", color=" + ComposeGraphics.colorToString(this.color) + ")";
        }

        @Override
        public int hashCode() {
            return (this.text.hashCode() * 31 + Long.hashCode(this.timestamp)) * 31 + ComposeGraphics.colorHashCode(this.color);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MacroSlice s)) {
                return false;
            }
            return Objects.equals(this.text, s.text) && this.timestamp == s.timestamp && ComposeGraphics.colorEquals(this.color, s.color);
        }
    }

    public static final class ChartPlotBounds {
        public static final Companion COMPANION = new Companion(null);
        public final Rect boundsRect;
        public final int count;

        public ChartPlotBounds(Rect boundsRect2, int count2) {
            this.boundsRect = boundsRect2;
            this.count = count2;
        }

        public final Rect getBoundsRect() {
            return this.boundsRect;
        }

        public final float resolveFactor(int idx) {
            return DashboardCalendarLazySlotsUi.resolveChartX(this.boundsRect, this.count, idx);
        }

        public final float resolveFactorAlt(float floatVal) {
            return this.boundsRect.getBottom() - (this.boundsRect.getBottom() - this.boundsRect.getTop()) * floatVal;
        }

        public final int resolveCount(float floatVal) {
            return DashboardCalendarLazySlotsUi.resolveChartIndex(this.boundsRect, this.count, floatVal);
        }

        public static final class Companion {
            public Companion() {
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }

            public final ChartPlotBounds resolveTimestamp(long longVal, Density density, int idx) {
                return DashboardCalendarLazySlotsUi.createChartPlotBounds(longVal, density, idx);
            }
        }
    }
}
