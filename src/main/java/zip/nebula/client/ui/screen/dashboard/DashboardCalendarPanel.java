package zip.nebula.client.ui.screen.dashboard;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.FilterQuality;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.Path_nonAndroidKt;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.StrokeJoin;
import androidx.compose.ui.graphics.drawscope.DrawContext;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.DrawTransform;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.ContentScale;
import androidx.compose.ui.layout.IntrinsicMeasureScope;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextLayoutResult;
import androidx.compose.ui.text.TextMeasurer;
import androidx.compose.ui.text.TextMeasurerHelperKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnitKt;
import io.ktor.client.HttpClient;
import io.ktor.client.call.HttpClientCall;
import io.ktor.client.request.HttpRequestBuilder;
import io.ktor.client.request.HttpRequestKt;
import io.ktor.client.statement.HttpResponse;
import io.ktor.client.statement.HttpStatement;
import io.ktor.http.HttpMethod;
import io.ktor.util.reflect.TypeInfo;
import java.text.NumberFormat;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Reflection;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KType;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import kotlinx.datetime.LocalDate;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.identity.UserProfile;
import zip.nebula.client.network.dto.feature.ProfileChangelog;
import zip.nebula.client.network.dto.telemetry.ProfileDashboardData;
import zip.nebula.client.network.dto.telemetry.ProfileLeaderboardSummary;
import zip.nebula.client.network.dto.telemetry.Statistics;
import zip.nebula.client.network.http.NebulaDashboardApiClient;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.image.NebulaComposeImage;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.MarkdownRenderer;
import zip.nebula.client.ui.widget.input.RouteDropdownMenu;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class DashboardCalendarPanel {

    public static final RoundedCornerShape roundedCornerShape;

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM d", Locale.ENGLISH);

    public static final DateTimeFormatter ALT_DATE_FORMATTER = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH);

    public static final List items;

    public static final Unit renderContent(List list, int idx, Function1 callback, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            renderPanelAlt((DashboardCalendarPanel.DailyActivity) list.get(idx), callback, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(Function0 action, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarPanelComponents.renderPanel(action, boxScope, composer, idx);
    }

    static final void renderPanel(ProfileLeaderboardSummary profileLeaderboardSummary, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarPanelSections.renderPanel(profileLeaderboardSummary, modifier, composer2, idx, defaultFlags);
    }

    static final void renderPanelAlt(DashboardCalendarPanel.DailyActivity dailyActivity, Function1 callback, Composer composer2, int idx) {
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
        updateUiStateSecondarySecondary(state, flag);
    }

    public static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
        return canHandleSnakeMessageSecondary(state);
    }

    static final ProfileDashboardData resolveEntry(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (ProfileDashboardData) state2.getValue();
    }

    public static final int resolveCount(MutableIntState intState) {
        return resolveCountSecondary(intState);
    }

    public static final Unit renderContent(Painter painter, UserProfile userProfile, String str, Painter painter2, long longVal, boolean flag, Function0 action, BoxScope boxScope, Composer composer2, int idx) {
        return DashboardCalendarPanelComponents.renderContent(painter, userProfile, str, painter2, longVal, flag, action, boxScope, composer2, idx);
    }

    public static final Unit resolveEntry(DashboardCalendarPanel.MacroSlice macroSlice, MutableState state, boolean flag) {
        if (flag) {
            updateUiStateSecondaryEntry(state, macroSlice.getText());
        } else if (Objects.equals(resolveTextAlt(state), macroSlice.getText())) {
            updateUiStateSecondaryEntry(state, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(String str, int idx, Composer composer, int changed) {
        renderPanelSecondaryAlt(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveMutableInt(MutableIntState intState) {
        int idx = resolveCountSecondary(intState);
        updateMutableInt(intState, idx + 1);
        return Unit.INSTANCE;
    }

    public static final void updateUiStateAlt(MutableState state, Painter painter) {
        updateUiStateSecondaryAlt(state, painter);
    }

    static final String resolveText(long longVal) {
        return DashboardCalendarPanelComponents.resolveText(longVal);
    }

    static final void renderPanel(List list, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1832060875);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            AnimatedVisibilityKt.AnimatedVisibility(true, null, ComposeInteraction.fadeIn(null, 0.0F, 3), null, null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(1297070685, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> DashboardCalendarPanel.renderContentSecondary(list, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 196998, 26);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelVariant(list, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final List resolveItems(Statistics statistics) {
        return DashboardCalendarPanelComponents.resolveItems(statistics);
    }

    public static final Unit renderPanelAlt(DashboardCalendarPanel.DailyActivity dailyActivity, Function1 callback, int idx, Composer composer, int changed) {
        renderPanelAlt(dailyActivity, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final Map resolveEntries(Statistics statistics) {
        return DashboardCalendarPanelComponents.resolveEntries(statistics);
    }

    static final void renderPanelExtra(DashboardCalendarPanel.MacroSlice macroSlice, double doubleVal, Function1 callback, Composer composer2, int idx) {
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
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ProfileDashboardData profileDashboardData = resolveEntry(state);
            List list = profileDashboardData != null ? profileDashboardData.getChangelogs() : null;
            if (list == null) {
                list = CollectionsKt.emptyList();
            }
            ProfileDashboardData profileDashboardData2 = resolveEntry(state);
            renderPanelImpl(list, profileDashboardData2 != null ? profileDashboardData2.getLeaderboard() : null, composer, ProfileLeaderboardSummary.STABILITY_FLAGS << 3);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final void updateUiStateExtra(MutableState state, Float floatVal) {
        updateUiStateSecondaryItem(state, floatVal);
    }

    static final Path resolveFilePath(List list) {
        return DashboardCalendarPanelComponents.resolveFilePath(list);
    }

    public static final Unit renderPanelEntry(Statistics statistics, int idx, Composer composer, int changed) {
        renderPanelSecondary(statistics, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final String resolveTextAlt(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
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

    static final String resolveTextExtra(double doubleVal) {
        String str;
        if (doubleVal == (double) ((long) doubleVal)) {
            str = String.valueOf((long) doubleVal);
        } else {
            Locale US = Locale.US;
            String text2 = "%.1f";
            Object[] objs = new Object[] { doubleVal };
            str = String.format(US, text2, objs);
        }
        return str;
    }

    static final void renderPanelItem(String str, String str2, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelItem(str, str2, composer2, idx);
    }

    static final void updateUiStateSecondary(MutableState state, long longVal) {
        IntSize intSize = ComposeUnits.intSizeBox(longVal);
        state.setValue(intSize);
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
        updateUiStateSecondaryExtra(state, profileDashboardData);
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
        return doubleVal <= 0.5 ? 0.5 : (doubleVal <= 1.0 ? 1.0 : (doubleVal <= 2.0 ? 2.0 : Math.ceil(doubleVal / (double) 2) * (double) 2));
    }

    static final void updateUiStateSecondaryAlt(MutableState state, Painter painter) {
        state.setValue(painter);
    }

    static final void renderPanelSecondary(Statistics statistics, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelSecondary(statistics, composer2, idx);
    }

    public static final Unit renderContentExtra(Statistics statistics, List list, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderPanelData(statistics, list, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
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

    static final boolean canHandleSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderPanelEntry(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final Function1 resolveHandler(androidx.compose.runtime.State state) {
        return (Function1) state.getValue();
    }

    static final void updateMutableInt(MutableIntState intState, int idx) {
        intState.setIntValue(idx);
    }

    static final void updateUiStateSecondaryExtra(MutableState state, ProfileDashboardData profileDashboardData) {
        state.setValue(profileDashboardData);
    }

    public static final Unit resolveMutableIntSecondary(MutableIntState intState) {
        int idx = resolveCountSecondary(intState);
        updateMutableInt(intState, idx + 1);
        return Unit.INSTANCE;
    }

    static final String extractText(String str) {
        CharSequence text2 = str;
        Regex regex = new Regex("([a-z])([A-Z])");
        String text3 = "$1 $2";
        return StringsKt.trim(KotlinStdlib.replaceChar(regex.replace(text2, text3), '_', ' ', false, 4)).toString();
    }

    static final void renderPanelSecondaryAlt(String str, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelSecondaryAlt(str, composer2, idx);
    }

    public static final Unit renderContentAlt(MutableIntState intState, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Object remembered = ComposeStateUtils.remember(composer, () -> (Function0) (() -> DashboardCalendarPanel.resolveMutableInt(intState)));
            renderPanelExtra((Function0) remembered, composer, 6);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final long resolveTimestamp(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return ComposeUnits.intSizeUnbox((IntSize) state2.getValue());
    }

    static final Function1 resolveHandlerSecondary(androidx.compose.runtime.State state) {
        return (Function1) state.getValue();
    }

    static final void updateUiStateSecondarySecondary(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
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

    static {
        byte byteVal = 12;
        roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        Color[] colors = new Color[] { ComposeGraphics.colorBox(ColorKt.Color(4286865090L)), ComposeGraphics.colorBox(ColorKt.Color(4292238769L)), ComposeGraphics.colorBox(ColorKt.Color(4294930321L)), ComposeGraphics.colorBox(ColorKt.Color(4294940273L)), ComposeGraphics.colorBox(ColorKt.Color(4294952799L)), ComposeGraphics.colorBox(ColorKt.Color(4294572145L)), ComposeGraphics.colorBox(ColorKt.Color(4284773515L)) };
        items = CollectionsKt.listOf(colors);
    }

    public static final Unit renderPanelState(DashboardCalendarPanel.MacroSlice macroSlice, double doubleVal, Function1 callback, int idx, Composer composer, int changed) {
        renderPanelExtra(macroSlice, doubleVal, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Function1 resolveHandlerAlt(androidx.compose.runtime.State state) {
        return resolveHandler(state);
    }

    static final Painter resolvePainter(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Painter) state2.getValue();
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
        return doubleVal == 0.0 ? "0" : (doubleVal < 1.0 ? MathKt.roundToInt(doubleVal * (double) 60) + "m" : resolveTextExtra(doubleVal) + "h");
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

    static final void updateUiStateSecondaryEntry(MutableState state, String str) {
        state.setValue(str);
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
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderPanel(list, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        updateUiStateSecondaryEntry(state, str);
        return Unit.INSTANCE;
    }

    static final long resolveTimestampAlt(androidx.compose.runtime.State state) {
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

    public static final Function1 resolveHandlerFallback(androidx.compose.runtime.State state) {
        return resolveHandlerSecondary(state);
    }

    static final void renderPanelRef(Color color, String str, String str2, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelRef(color, str, str2, composer2, idx);
    }

    static final boolean canHandleUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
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
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderPanelSecondary(statistics, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final Float resolveFactor(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Float) state2.getValue();
    }

    public static final Unit renderContentData(DashboardCalendarPanel.DashboardMetric dashboardMetric, BoxScope boxScope, Composer composer, int idx) {
        return DashboardCalendarPanelComponents.renderContentData(dashboardMetric, boxScope, composer, idx);
    }

    static final int resolveCountSecondary(MutableIntState intState) {
        IntState intState2 = intState;
        return intState2.getIntValue();
    }

    static final void updateUiStateSecondaryItem(MutableState state, Float floatVal) {
        state.setValue(floatVal);
    }

    static final void renderPanelSecondaryAlt(List list, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        DashboardCalendarPanelComponents.renderPanelSecondaryAlt(list, modifier, composer2, idx, defaultFlags);
    }

    public static final Unit renderPanelExtraA(String str, String str2, int idx, Composer composer, int changed) {
        renderPanelItem(str, str2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final String resolveTextSecondaryAlt(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    static final String resolveTextAltAlt(double doubleVal) {
        double value2 = Math.abs(doubleVal);
        return value2 >= 1.0E9 ? resolveTextExtra(doubleVal / (double) 1000000000) + "B" : (value2 >= 1000000.0 ? resolveTextExtra(doubleVal / (double) 1000000) + "M" : (value2 >= 1000.0 ? resolveTextExtra(doubleVal / (double) 1000) + "K" : resolveTextEntry(MathKt.roundToInt(doubleVal))));
    }

    static final void renderPanelFallback(String str, Composer composer2, int idx) {
        DashboardCalendarPanelComponents.renderPanelFallback(str, composer2, idx);
    }

    public static final Unit renderPanelSecondary(List list, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelSecondaryAlt(list, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateAlt(MutableState state, IntSize intSize) {
        updateUiStateSecondary(state, ComposeUnits.intSizeUnbox(intSize));
        return Unit.INSTANCE;
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public Object receiver;

        public final Map entries;

        public final String text;

        public AsyncTask(Map entries2, String text2, Continuation continuation) {
            super(2, continuation);
            this.entries = entries2;
            this.text = text2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            CoroutineScope receiver2 = (CoroutineScope) this.receiver;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Map entries2 = this.entries;
                    String text2 = this.text;
                    boolean flag = false;
                    for (Entry entry : ((Iterable<java.util.Map.Entry>)(entries2.entrySet()))) {
                        String key = (String) entry.getKey();
                        Animatable value = (Animatable) entry.getValue();
                        CoroutineUtils.launch(receiver2, new DashboardCalendarPanel.AsyncTask.SecondaryAsyncTask(value, key, text2, null));
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            DashboardCalendarPanel.AsyncTask asyncTask = new DashboardCalendarPanel.AsyncTask(this.entries, this.text, continuation);
            asyncTask.receiver = obj;
            return asyncTask;
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((DashboardCalendarPanel.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public final Animatable animatable;

            public final String text;

            public final String secondaryText;

            public SecondaryAsyncTask(Animatable animatable2, String text2, String secondaryText2, Continuation continuation) {
                super(2, continuation);
                this.animatable = animatable2;
                this.text = text2;
                this.secondaryText = secondaryText2;
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        Animatable animatable2 = this.animatable;
                        Float amount = Float.valueOf(Objects.equals(this.text, this.secondaryText) ? 1.0F : 0.0F);
                        AnimationSpec animationSpec = ComposeInteraction.tween(180, 0, null, 6);
                        Continuation continuation = this;
                        this.label = 1;
                        if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                return new DashboardCalendarPanel.AsyncTask.SecondaryAsyncTask(this.animatable, this.text, this.secondaryText, continuation);
            }

            public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
                return ((DashboardCalendarPanel.AsyncTask.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Animatable animatable;

        public SecondaryAsyncTask(Animatable animatable2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Animatable animatable2 = this.animatable;
                    Float amount = Float.valueOf(1.0F);
                    AnimationSpec animationSpec = ComposeInteraction.tween(700, 0, EasingKt.getFastOutSlowInEasing(), 2);
                    Continuation continuation = this;
                    this.label = 1;
                    if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DashboardCalendarPanel.SecondaryAsyncTask(this.animatable, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((DashboardCalendarPanel.SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class AltAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public Object state;

        public int label;

        public final MutableState uiState;

        public final MutableIntState mutableIntState;

        public final MutableState secondaryUiState;

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((DashboardCalendarPanel.AltAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            MutableState state2;
            Object item;
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    DashboardCalendarPanel.updateUiState(this.uiState, true);
                    state2 = this.secondaryUiState;
                    item = NebulaDashboardApiClient.INSTANCE;
                    boolean flag = DashboardCalendarPanel.resolveCount(this.mutableIntState) > 0;
                    Continuation continuation = this;
                    this.state = state2;
                    this.label = 1;
                    item = (NebulaDashboardApiClient) ((NebulaDashboardApiClient)(item)).executeAsyncExtra(flag, continuation);
                    if (item == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    state2 = (MutableState) this.state;
                    ResultKt.throwOnFailure(obj);
                    item = (NebulaDashboardApiClient) obj;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            DashboardCalendarPanel.updateUiStateEntry(state2, (ProfileDashboardData) item);
            DashboardCalendarPanel.updateUiState(this.uiState, false);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public AltAsyncTask(MutableState uiState2, MutableIntState mutableIntState2, MutableState secondaryUiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
            this.mutableIntState = mutableIntState2;
            this.secondaryUiState = secondaryUiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DashboardCalendarPanel.AltAsyncTask(this.uiState, this.mutableIntState, this.secondaryUiState, continuation);
        }
    }

    public static final class FallbackAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Animatable animatable;

        public final String text;

        public FallbackAsyncTask(Animatable animatable2, String text2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
            this.text = text2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Animatable animatable2 = this.animatable;
                    Float amount = Float.valueOf(this.text != null ? 1.0F : 0.0F);
                    AnimationSpec animationSpec = ComposeInteraction.tween(180, 0, null, 6);
                    Continuation continuation = this;
                    this.label = 1;
                    if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DashboardCalendarPanel.FallbackAsyncTask(this.animatable, this.text, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((DashboardCalendarPanel.FallbackAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ActionCallback implements Function1 {

        public final List items;

        public final long timestamp;

        public ActionCallback(List items2, long timestamp2) {
            this.items = items2;
            this.timestamp = timestamp2;
        }

        public final long resolveItems(String str) {
            Iterable items2 = this.items;
            Iterator it = items2.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    DashboardCalendarPanel.MacroSlice macroSlice = (DashboardCalendarPanel.MacroSlice) item;
                    if (!Objects.equals(macroSlice.getText(), str)) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            return (DashboardCalendarPanel.MacroSlice) obj != null ? ((DashboardCalendarPanel.MacroSlice) obj).getColor() : this.timestamp;
        }

        @Override
        public Object invoke(Object obj) {
            return ComposeGraphics.colorBox(this.resolveItems((String) obj));
        }
    }

    public static final class EntryAlt implements PointerInputEventHandler {

        public final MutableState uiState;

        public EntryAlt(MutableState uiState2) {
            this.uiState = uiState2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(new DashboardCalendarPanel.EntryAlt.ActionCallback(this.uiState, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final class ActionCallback extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final MutableState uiState;

            public ActionCallback(MutableState uiState2, Continuation continuation) {
                super(2, continuation);
                this.uiState = uiState2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.label = 1;
                        item = ComposeUiReflectBridge.AwaitPointerEventScope_awaitPointerEvent$default(receiver2, null, continuation, 1, null);
                        if (item == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        item = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) item;
                    int idx = ComposeInteraction.pointerEventType(pointerEvent);
                    if (!ComposeInteraction.pointerEventTypeEquals(idx, ComposeUiReflectBridge.PointerEventType$Companion_getEnter_7fucELk(PointerEventType.Companion))) {
                        if (ComposeInteraction.pointerEventTypeEquals(idx, ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion))) {
                            item = this.uiState;
                            PointerInputChange pointerInputChange = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
                            Float amount;
                            if (pointerInputChange != null) {
                                long val = ComposeInteraction.pointerPosition(pointerInputChange);
                                int index = (int) (val >> 32);
                                amount = Float.valueOf(Float.intBitsToFloat(index));
                            } else {
                                amount = null;
                            }
                            DashboardCalendarPanel.updateUiStateExtra((MutableState) item, amount);
                        } else if (ComposeInteraction.pointerEventTypeEquals(idx, ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion))) {
                            DashboardCalendarPanel.updateUiStateExtra(this.uiState, null);
                        }
                    } else {
                        item = this.uiState;
                        PointerInputChange pointerInputChange2 = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
                        Float amount2;
                        if (pointerInputChange2 != null) {
                            long val2 = ComposeInteraction.pointerPosition(pointerInputChange2);
                            int index2 = (int) (val2 >> 32);
                            amount2 = Float.valueOf(Float.intBitsToFloat(index2));
                        } else {
                            amount2 = null;
                        }
                        DashboardCalendarPanel.updateUiStateExtra((MutableState) item, amount2);
                    }
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.label = 1;
                    item = ComposeUiReflectBridge.AwaitPointerEventScope_awaitPointerEvent$default(receiver2, null, continuation2, 1, null);
                } while (item != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                DashboardCalendarPanel.EntryAlt.ActionCallback actionCallback = new DashboardCalendarPanel.EntryAlt.ActionCallback(this.uiState, continuation);
                actionCallback.receiver = obj;
                return actionCallback;
            }

            public final Object invokeCoroutine(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((DashboardCalendarPanel.EntryAlt.ActionCallback) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class ExtraAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final androidx.compose.runtime.State snakeMessage;

        public final androidx.compose.runtime.State secondarySnakeMessage;

        public ExtraAsyncTask(androidx.compose.runtime.State snakeMessage2, androidx.compose.runtime.State secondarySnakeMessage2, Continuation continuation) {
            super(2, continuation);
            this.snakeMessage = snakeMessage2;
            this.secondarySnakeMessage = secondarySnakeMessage2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    DashboardCalendarPanel.resolveHandlerFallback(this.snakeMessage).invoke(Boolean.valueOf(DashboardCalendarPanel.canHandleSnakeMessage(this.secondarySnakeMessage)));
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DashboardCalendarPanel.ExtraAsyncTask(this.snakeMessage, this.secondarySnakeMessage, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((DashboardCalendarPanel.ExtraAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }


    public static final class AuxiliaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Animatable animatable;

        public AuxiliaryAsyncTask(Animatable animatable2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Animatable animatable2 = this.animatable;
                    Float amount = Float.valueOf(1.0F);
                    AnimationSpec animationSpec = ComposeInteraction.tween(800, 0, EasingKt.getFastOutSlowInEasing(), 2);
                    Continuation continuation = this;
                    this.label = 1;
                    if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new DashboardCalendarPanel.AuxiliaryAsyncTask(this.animatable, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((DashboardCalendarPanel.AuxiliaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }


    public static final class LayoutMeasurePolicy extends zip.nebula.client.ui.compose.adapter.MeasurePolicyAdapter {

        public final long timestamp;

        public LayoutMeasurePolicy(long timestamp2) {
            this.timestamp = timestamp2;
        }

        public final MeasureResult measure_3p2s80s(MeasureScope measureScope, List list, long longVal) {
            Placeable placeable = ComposeLayout.measure((Measurable) CollectionsKt.first(list), ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(longVal, 0, 0, 0, 0, 10, null));
            return ComposeLayout.layout(measureScope, ComposeUnits.constraintsMaxWidth(longVal), ComposeUnits.constraintsMaxHeight(longVal), null, ((kotlin.jvm.functions.Function1) placementScope -> DashboardCalendarPanel.LayoutMeasurePolicy.resolveTimestamp(this.timestamp, placeable, longVal, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
        }

        @Override
        public int minIntrinsicWidth(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.minIntrinsicWidth(intrinsicMeasureScope, list, idx);
        }

        @Override
        public int minIntrinsicHeight(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.minIntrinsicHeight(intrinsicMeasureScope, list, idx);
        }

        @Override
        public int maxIntrinsicWidth(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.maxIntrinsicWidth(intrinsicMeasureScope, list, idx);
        }

        @Override
        public int maxIntrinsicHeight(IntrinsicMeasureScope intrinsicMeasureScope, List list, int idx) {
            return super.maxIntrinsicHeight(intrinsicMeasureScope, list, idx);
        }

        public static final Unit resolveTimestamp(long longVal, Placeable placeable, long longVal2, PlacementScope placementScope) {
            int idx = 12;
            int index = 0;
            int index2 = ComposeUiReflectBridge.Placeable$PlacementScope_roundToPx_0680j_4(placementScope, ComposeUnits.dp((float) idx));
            int index3 = (int) (longVal >> 32);
            int index4 = 0;
            idx = MathKt.roundToInt(Float.intBitsToFloat(index3)) + index2;
            int index5;
            if (idx + placeable.getWidth() <= ComposeUnits.constraintsMaxWidth(longVal2)) {
                index5 = idx;
            } else {
                index4 = (int) (longVal >> 32);
                index5 = RangesKt.coerceAtLeast(MathKt.roundToInt(Float.intBitsToFloat(index4)) - index2 - placeable.getWidth(), 0);
            }
            index = index5;
            int index6 = (int) (longVal & 4294967295L);
            int index7 = RangesKt.coerceIn(MathKt.roundToInt(Float.intBitsToFloat(index6)) - placeable.getHeight() / 2, 0, RangesKt.coerceAtLeast(ComposeUnits.constraintsMaxHeight(longVal2) - placeable.getHeight(), 0));
            ComposeLayout.place(placementScope, placeable, index, index7, 0.0F, 4);
            return Unit.INSTANCE;
        }
    }

   public final static class EmptyDashboardSlot {
      public static final DashboardCalendarPanel.EmptyDashboardSlot INSTANCE = new DashboardCalendarPanel.EmptyDashboardSlot();
      public static Function3 placeholderItemSlot = ComposableLambdaKt.composableLambdaInstance(-1660031075, false, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.EmptyDashboardSlot.renderEmptyItem((androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderEmptyItem(LazyItemScope lazyItemScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            short mask = 260;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp((float)mask));
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp = 54;
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            ComposeUiReflectBridge.ProgressIndicatorKt_CircularProgressIndicator_4lLiAd8(
               null, ThemeColors.INSTANCE.primary(composer, 6), 0.0F, 0L, 0, 0.0F, composer, 0, 61
            );
            composer.endNode();
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function3 getPlaceholderItemSlot() {
         return placeholderItemSlot;
      }
   }

   public final static class DailyActivity {
      public final java.time.LocalDate date;
      public final long time;
      public final Map byMacro;

      public DailyActivity(java.time.LocalDate date2, long time2, Map byMacro2) {
         this.date = date2;
         this.time = time2;
         this.byMacro = byMacro2;
      }

      public final java.time.LocalDate getDate() {
         return this.date;
      }

      public final long getTime() {
         return this.time;
      }

      public final Map getByMacro() {
         return this.byMacro;
      }

      @Override
      public String toString() {
         Map byMacro2 = this.byMacro;
         long time2 = this.time;
         java.time.LocalDate date2 = this.date;
         return "DailyActivity(date=" + date2 + ", time=" + time2 + ", byMacro=" + byMacro2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.date.hashCode();
         idx = idx * 31 + Long.hashCode(this.time);
         return idx * 31 + this.byMacro.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DashboardCalendarPanel.DailyActivity)) {
            return false;
         } else {
            DashboardCalendarPanel.DailyActivity dailyActivity = (DashboardCalendarPanel.DailyActivity)other;
            if (!Objects.equals(this.date, dailyActivity.date)) {
               return false;
            } else {
               return !(this.time != dailyActivity.time) && (Objects.equals(this.byMacro, dailyActivity.byMacro));
            }
         }
      }
   }

   public final static class DashboardMetric {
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

      public final String getLabel() {
         return this.label;
      }

      public final String getValue() {
         return this.value;
      }

      public final String getIcon() {
         return this.icon;
      }

      public final long getColor() {
         return this.color;
      }

      @Override
      public String toString() {
         String label2 = this.label;
         String value2 = this.value;
         String icon2 = this.icon;
         String str = ComposeGraphics.colorToString(this.color);
         String text2 = icon2;
         String text3 = value2;
         String text4 = label2;
         return "Metric(label=" + text4 + ", value=" + text3 + ", icon=" + text2 + ", color=" + str + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.label.hashCode();
         idx = idx * 31 + this.value.hashCode();
         idx = idx * 31 + this.icon.hashCode();
         return idx * 31 + ComposeGraphics.colorHashCode(this.color);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DashboardCalendarPanel.DashboardMetric)) {
            return false;
         } else {
            DashboardCalendarPanel.DashboardMetric dashboardMetric = (DashboardCalendarPanel.DashboardMetric)other;
            if (!Objects.equals(this.label, dashboardMetric.label)) {
               return false;
            } else if (!Objects.equals(this.value, dashboardMetric.value)) {
               return false;
            } else {
               return (Objects.equals(this.icon, dashboardMetric.icon)) && (ComposeGraphics.colorEquals(this.color, dashboardMetric.color));
            }
         }
      }

      public DashboardMetric(String str, String str2, String str3, long longVal, DefaultConstructorMarker defaultMarker) {
         this(str, str2, str3, longVal);
      }
   }

   public final static class MacroSlice {
      public final String text;
      public final long timestamp;
      public final long color;

      public MacroSlice(String text2, long timestamp2, long color2) {
         this.text = text2;
         this.timestamp = timestamp2;
         this.color = color2;
      }

      public final String getText() {
         return this.text;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final long getColor() {
         return this.color;
      }

      @Override
      public String toString() {
         String text2 = this.text;
         long timestamp2 = this.timestamp;
         String str = ComposeGraphics.colorToString(this.color);
         long val = timestamp2;
         String text3 = text2;
         return "MacroSlice(name=" + text3 + ", value=" + val + ", color=" + str + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.text.hashCode();
         idx = idx * 31 + Long.hashCode(this.timestamp);
         return idx * 31 + ComposeGraphics.colorHashCode(this.color);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DashboardCalendarPanel.MacroSlice)) {
            return false;
         } else {
            DashboardCalendarPanel.MacroSlice macroSlice = (DashboardCalendarPanel.MacroSlice)other;
            if (!Objects.equals(this.text, macroSlice.text)) {
               return false;
            } else {
               return !(this.timestamp != macroSlice.timestamp) && (ComposeGraphics.colorEquals(this.color, macroSlice.color));
            }
         }
      }

      public MacroSlice(String str, long longVal, long longVal2, DefaultConstructorMarker defaultMarker) {
         this(str, longVal, longVal2);
      }
   }

   public final static class ChartPlotBounds {
      public static final DashboardCalendarPanel.ChartPlotBounds.Companion COMPANION = new DashboardCalendarPanel.ChartPlotBounds.Companion(null);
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
         float amount;
         if (this.count <= 1) {
            long val = ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(this.boundsRect);
            int index = (int)(val >> 32);
            amount = Float.intBitsToFloat(index);
         } else {
            amount = this.boundsRect.getLeft();
            Rect boundsRect2 = this.boundsRect;
            amount += (boundsRect2.getRight() - boundsRect2.getLeft()) * (float)idx / (float)(this.count - 1);
         }

         return amount;
      }

      public final float resolveFactorAlt(float floatVal) {
         float bottom = this.boundsRect.getBottom();
         Rect boundsRect2 = this.boundsRect;
         return bottom - (boundsRect2.getBottom() - boundsRect2.getTop()) * floatVal;
      }

      public final int resolveCount(float floatVal) {
         if (this.count > 1) {
            Rect boundsRect2 = this.boundsRect;
            if (!(boundsRect2.getRight() - boundsRect2.getLeft() <= 0.0F)) {
               float amount = floatVal - this.boundsRect.getLeft();
               boundsRect2 = this.boundsRect;
               return RangesKt.coerceIn(MathKt.roundToInt(amount / (boundsRect2.getRight() - boundsRect2.getLeft()) * (float)(this.count - 1)), 0, this.count - 1);
            }
         }

         return 0;
      }

      public static final class Companion {
         public Companion() {
         }

         public final DashboardCalendarPanel.ChartPlotBounds resolveTimestamp(long longVal, Density density, int idx) {
            byte sizeDp = 40;
            float pxValue = ComposeUnits.densityToPx(density, ComposeUnits.dp((float)sizeDp));
            sizeDp = 8;
            float pxValue2 = ComposeUnits.densityToPx(density, ComposeUnits.dp((float)sizeDp));
            float amount = (float)((int)(longVal >> 32));
            sizeDp = 6;
            amount -= ComposeUnits.densityToPx(density, ComposeUnits.dp((float)sizeDp));
            float amount2 = (float)((int)(longVal & 4294967295L));
            sizeDp = 22;
            return new DashboardCalendarPanel.ChartPlotBounds(
               new Rect(
                  pxValue, pxValue2, amount, amount2 - ComposeUnits.densityToPx(density, ComposeUnits.dp((float)sizeDp))
               ),
               idx
            );
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }


}
