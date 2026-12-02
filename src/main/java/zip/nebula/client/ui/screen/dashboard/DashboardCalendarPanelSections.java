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

/** Extracted helper routines for {@link DashboardCalendarPanel}. */
final class DashboardCalendarPanelSections {
    private DashboardCalendarPanelSections() {}

    static void renderPanelAlt(List list, long longVal, String str, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(517619067);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str) ? 256 : 128;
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
            androidx.compose.runtime.State state = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 9);
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            byte sizeDp = 0;
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            sizeDp = 22;
            float pxValue = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 6;
            boolean matched = false;
            float pxValue2 = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) sizeDp2));
            float amount = list.size() > 1 ? 2.0F : 0.0F;
            matched = ((index & 14) == 4 || (index & 8) != 0 && composer2.changed(list)) | (index & 112) == 32;
            boolean matched2 = false;
            Object cachedValue = composer2.rememberedValue();
            boolean matched3 = false;
            Object item3;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                Iterable iterable = list;
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    DashboardCalendarPanel.MacroSlice macroSlice = (DashboardCalendarPanel.MacroSlice) item;
                    list2.add((float) macroSlice.getTimestamp() / (float) longVal * 360.0F);
                }
                List list3 = (List) list2;
                composer2.updateRememberedValue(list3);
                item3 = list3;
            }
            List list4 = (List) item3;
            matched2 = false;
            Object cachedValue2 = composer2.rememberedValue();
            boolean matched4 = false;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Animatable animatable = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(animatable);
                item3 = animatable;
            } else {
                item3 = cachedValue2;
            }
            obj = (Animatable) item3;
            item3 = Unit.INSTANCE;
            matched2 = composer2.changedInstance(obj);
            Object cachedValue3 = composer2.rememberedValue();
            matched4 = false;
            Object item4;
            if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
                item4 = cachedValue3;
            } else {
                Unit unit = (Unit) item3;
                item4 = new DashboardCalendarPanel.AuxiliaryAsyncTask((Animatable) obj, null);
                item3 = unit;
                Function2 block = (Function2) item4;
                composer2.updateRememberedValue(block);
                item4 = block;
            }
            EffectsKt.LaunchedEffect(item3, (Function2) item4, composer2, 6);
            boolean matched5 = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(list);
            matched3 = false;
            Object cachedValue4 = composer2.rememberedValue();
            if (!matched5 && cachedValue4 != Composer.Companion.getEmpty()) {
                item3 = cachedValue4;
            } else {
                Iterable iterable2 = list;
                int index2 = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable2, 10)), 16);
                Map map = new LinkedHashMap(index2);
                for (Object item2 : iterable2) {
                    DashboardCalendarPanel.MacroSlice macroSlice2 = (DashboardCalendarPanel.MacroSlice) item2;
                    Pair pair = TuplesKt.to(macroSlice2.getText(), ComposeInteraction.animatable(0.0F, 0.0F, 2));
                    map.put(pair.getFirst(), pair.getSecond());
                }
                composer2.updateRememberedValue(map);
                item3 = map;
            }
            Map map2 = (Map) item3;
            item3 = str;
            item4 = map2;
            boolean matched6 = composer2.changedInstance(map2) | (index & 896) == 256;
            matched3 = false;
            Object cachedValue5 = composer2.rememberedValue();
            Object item5;
            if (!matched6 && cachedValue5 != Composer.Companion.getEmpty()) {
                item5 = cachedValue5;
            } else {
                Function2 asyncTask = new DashboardCalendarPanel.AsyncTask(map2, str, null);
                item3 = str;
                item4 = map2;
                composer2.updateRememberedValue(asyncTask);
                item5 = asyncTask;
            }
            EffectsKt.LaunchedEffect(item3, item4, (Function2) item5, composer2, 14 & index >> 6);
            matched3 = false;
            matched4 = false;
            Object cachedValue6 = composer2.rememberedValue();
            byte sizeDp3 = 0;
            if (cachedValue6 == Composer.Companion.getEmpty()) {
                Animatable animatable2 = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(animatable2);
                item3 = animatable2;
            } else {
                item3 = cachedValue6;
            }
            Animatable animatable3 = (Animatable) item3;
            item3 = str;
            matched3 = composer2.changedInstance(animatable3) | (index & 896) == 256;
            matched4 = false;
            Object cachedValue7 = composer2.rememberedValue();
            sizeDp3 = 0;
            if (!matched3 && cachedValue7 != Composer.Companion.getEmpty()) {
                item4 = cachedValue7;
            } else {
                item4 = new DashboardCalendarPanel.FallbackAsyncTask(animatable3, str, null);
                item3 = str;
                Function2 block2 = (Function2) item4;
                composer2.updateRememberedValue(block2);
                item4 = block2;
            }
            EffectsKt.LaunchedEffect(item3, (Function2) item4, composer2, 14 & index >> 6);
            item3 = modifier;
            item4 = list;
            item5 = list4;
            matched3 = composer2.changed(state) | composer2.changed(pxValue) | composer2.changed(pxValue2) | composer2.changedInstance(list4) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(list));
            matched4 = false;
            Object cachedValue8 = composer2.rememberedValue();
            sizeDp3 = 0;
            Object item6;
            if (!matched3 && cachedValue8 != Composer.Companion.getEmpty()) {
                item6 = cachedValue8;
            } else {
                PointerInputEventHandler stateSnapshot = new StateSnapshot(pxValue, pxValue2, list4, list, state);
                item3 = modifier;
                item4 = list;
                item5 = list4;
                composer2.updateRememberedValue(stateSnapshot);
                item6 = stateSnapshot;
            }
            cachedValue = SuspendingPointerInputFilterKt.pointerInput((Modifier) item3, item4, item5, (PointerInputEventHandler) item6);
            Alignment center = Alignment.Companion.getCenter();
            sizeDp3 = 48;
            matched4 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched4);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) cachedValue);
            item3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean matched7 = composer2.changed(pxValue) | composer2.changed(pxValue2) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(list)) | composer2.changedInstance(list4) | composer2.changedInstance(obj) | composer2.changedInstance(map2) | composer2.changedInstance(animatable3) | composer2.changed(amount);
            byte sizeDp4 = 0;
            Object cachedCanvasCb = composer2.rememberedValue();
            byte sizeDp5 = 0;
            if (!matched7 && cachedCanvasCb != Composer.Companion.getEmpty()) {
                item4 = cachedCanvasCb;
            } else {
                Modifier modifier3 = (Modifier) item3;
                final androidx.compose.animation.core.Animatable captured3 = (Animatable) obj;
                item4 = ((kotlin.jvm.functions.Function1) drawScope -> DashboardCalendarPanel.renderFactor(pxValue, pxValue2, list, list4, captured3, map2, animatable3, amount, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                item3 = modifier3;
                Function1 callback2 = (Function1) item4;
                composer2.updateRememberedValue(callback2);
                item4 = callback2;
            }
            CanvasKt.Canvas((Modifier) item3, (Function1) item4, composer2, 6);
            Iterable iterable3 = list;
            sizeDp4 = 0;
            Iterator it = iterable3.iterator();
            item3 = null;
            while (it.hasNext()) {
                Object item7 = it.next();
                DashboardCalendarPanel.MacroSlice macroSlice3 = (DashboardCalendarPanel.MacroSlice) item7;
                if (Objects.equals(macroSlice3.getText(), str)) {
                    item3 = item7;
                    break;
                }
            }
            DashboardCalendarPanel.MacroSlice macroSlice4 = (DashboardCalendarPanel.MacroSlice) item3;
            item3 = Modifier.Companion;
            sizeDp4 = 84;
            Modifier modifier4 = ComposeLayout.widthIn((Modifier) item3, 0.0F, ComposeUnits.dp((float) sizeDp4), 1);
            Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
            sizeDp5 = 1;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            Vertical vertical = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, centerHorizontally, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            if (macroSlice4 != null) {
                composer2.startReplaceGroup(-331691946);
                String text = DashboardCalendarPanel.extractText(macroSlice4.getText());
                long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long sp = TextUnitKt.getSp(11);
                long sp2 = TextUnitKt.getSp(13);
                int index3 = ComposeGraphics.textOverflowEllipsis();
                int index4 = ComposeGraphics.textAlignCenter();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp, null, null, null, 0L, null, ComposeGraphics.textAlignBox(index4), sp2, index3, false, 2, 0, null, body_medium_style, composer2, 24576, 25008, 107498);
                text = MathKt.roundToInt((double) macroSlice4.getTimestamp() * 100.0 / (double) longVal) + "% \u00b7 " + DashboardCalendarPanel.resolveText(macroSlice4.getTimestamp());
                color = macroSlice4.getColor();
                body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                sp = TextUnitKt.getSp(11);
                sp2 = TextUnitKt.getSp(14);
                index3 = ComposeGraphics.textAlignCenter();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp, null, null, null, 0L, null, ComposeGraphics.textAlignBox(index3), sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 48, 127978);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-330916419);
                DashboardCalendarPanel.renderPanelSecondaryAlt("Total", composer2, 6);
                String text2 = DashboardCalendarPanel.resolveText(longVal);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                TextStyle body_medium_style2 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long sp3 = TextUnitKt.getSp(14);
                long sp4 = TextUnitKt.getSp(18);
                int index5 = ComposeGraphics.textAlignCenter();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, null, color2, null, sp3, null, null, null, 0L, null, ComposeGraphics.textAlignBox(index5), sp4, 0, false, 0, 0, null, body_medium_style2, composer2, 24576, 48, 127978);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured4 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanel(list, longVal, str, callback, captured4, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelSecondary(List list, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        MutableState state = null;
        composer2 = composer2.startRestartGroup(-1021925108);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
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
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            long color2 = ThemeColors.INSTANCE.divider(composer2, 6);
            long color3 = ThemeColors.INSTANCE.background(composer2, 6);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(10);
            long sp2 = TextUnitKt.getSp(12);
            long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(body_style, color4, sp, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, sp2, null, null, null, 0, 0, null, 16646140, null);
            TextMeasurer textMeasurer = TextMeasurerHelperKt.rememberTextMeasurer(0, composer2, 0, 1);
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            boolean flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(list);
            Object cachedValue = composer2.rememberedValue();
            int index2 = 0;
            Object item2;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Iterator it = list.iterator();
                if (!it.hasNext()) {
                    throw new NoSuchElementException();
                }
                DashboardCalendarPanel.DailyActivity dailyActivity = (DashboardCalendarPanel.DailyActivity) it.next();
                long time = dailyActivity.getTime();
                while (it.hasNext()) {
                    DashboardCalendarPanel.DailyActivity dailyActivity2 = (DashboardCalendarPanel.DailyActivity) it.next();
                    long time2 = dailyActivity2.getTime();
                    if (time < time2) {
                        time = time2;
                    }
                }
                Double value = DashboardCalendarPanel.resolveAmount((double) time / 3600000.0);
                composer2.updateRememberedValue(value);
                item2 = value;
            }
            double value2 = ((Number) item2).doubleValue();
            Object cachedValue2 = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf(ComposeUnits.intSizeBox(ComposeUnits.intSizeZero()));
                composer2.updateRememberedValue(state2);
                item2 = state2;
            } else {
                item2 = cachedValue2;
            }
            MutableState state3 = (MutableState) item2;
            long val = DashboardCalendarPanel.resolveTimestamp(state3);
            index2 = list.size();
            boolean matched2 = composer2.changed(val) | composer2.changed(density) | composer2.changed(index2);
            Object cachedValue3 = composer2.rememberedValue();
            if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
                item2 = cachedValue3;
            } else {
                DashboardCalendarPanel.ChartPlotBounds chartPlotBounds = DashboardCalendarPanel.ChartPlotBounds.COMPANION.resolveTimestamp(DashboardCalendarPanel.resolveTimestamp(state3), density, list.size());
                composer2.updateRememberedValue(chartPlotBounds);
                item2 = chartPlotBounds;
            }
            DashboardCalendarPanel.ChartPlotBounds chartPlotBounds2 = (DashboardCalendarPanel.ChartPlotBounds) item2;
            boolean matched3 = composer2.changed(chartPlotBounds2) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changed(list)) | composer2.changed(value2);
            matched = false;
            Object cachedValue4 = composer2.rememberedValue();
            if (!matched3 && cachedValue4 != Composer.Companion.getEmpty()) {
                item2 = cachedValue4;
            } else {
                Iterable iterable = list;
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                int index3 = 0;
                for (Object item : iterable) {
                    int index4 = index3++;
                    if (index4 < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    DashboardCalendarPanel.DailyActivity dailyActivity3 = (DashboardCalendarPanel.DailyActivity) item;
                    float amount = chartPlotBounds2.resolveFactor(index4);
                    float amount2 = chartPlotBounds2.resolveFactorAlt((float) ((double) dailyActivity3.getTime() / 3600000.0 / value2));
                    long val2 = (long) Float.floatToRawIntBits(amount);
                    long val3 = (long) Float.floatToRawIntBits(amount2);
                    list2.add(ComposeUnits.offsetBox(ComposeUnits.offset(val2 << 32 | val3 & 4294967295L)));
                }
                List list3 = (List) list2;
                composer2.updateRememberedValue(list3);
                item2 = list3;
            }
            obj = (List) item2;
            matched = false;
            matched2 = false;
            item2 = ComposeStateUtils.remember(composer2, () -> ComposeInteraction.animatable(0.0F, 0.0F, 2));
            cachedValue = (Animatable) item2;
            item2 = Unit.INSTANCE;
            matched = composer2.changedInstance(cachedValue);
            matched2 = false;
            Object cachedValue5 = composer2.rememberedValue();
            Object item3;
            if (!matched && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                Unit unit = (Unit) item2;
                item3 = new DashboardCalendarPanel.SecondaryAsyncTask((Animatable) cachedValue, null);
                item2 = unit;
                Function2 block = (Function2) item3;
                composer2.updateRememberedValue(block);
                item3 = block;
            }
            EffectsKt.LaunchedEffect(item2, (Function2) item3, composer2, 6);
            matched2 = false;
            cachedValue3 = composer2.rememberedValue();
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                MutableState state4 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state4);
                item2 = state4;
            } else {
                item2 = cachedValue3;
            }
            label170: {
                state = (MutableState) item2;
                item2 = DashboardCalendarPanel.resolveFactor(state);
                if (item2 != null) {
                    cachedValue3 = item2;
                    float amount3 = KotlinReflectBridge.unboxFloat(cachedValue3);
                    item2 = !ComposeTextUnitReflectBridge.IntSize_equals_impl0(DashboardCalendarPanel.resolveTimestamp(state3), ComposeUnits.intSizeZero()) ? cachedValue3 : null;
                    if (item2 != null) {
                        float amount4 = KotlinReflectBridge.unboxFloat(item2);
                        item2 = chartPlotBounds2.resolveCount(amount4);
                        break label170;
                    }
                }
                item2 = null;
            }
            Integer intVal = (Integer) item2;
            item2 = modifier;
            Object cachedValue6 = composer2.rememberedValue();
            byte sizeDp = 0;
            if (cachedValue6 == Composer.Companion.getEmpty()) {
                item3 = ((kotlin.jvm.functions.Function1) intSize -> DashboardCalendarPanel.resolveUiStateAlt(state3, (androidx.compose.ui.unit.IntSize) intSize));
                item2 = modifier;
                Function1 callback2 = (Function1) item3;
                composer2.updateRememberedValue(callback2);
                item3 = callback2;
            } else {
                item3 = cachedValue6;
            }
            item2 = OnRemeasuredModifierKt.onSizeChanged((Modifier) item2, (Function1) item3);
            item3 = Unit.INSTANCE;
            Object cachedValue7 = composer2.rememberedValue();
            sizeDp = 0;
            Object item4;
            if (cachedValue7 == Composer.Companion.getEmpty()) {
                Unit unit2 = (Unit) item3;
                Modifier modifier2 = (Modifier) item2;
                PointerInputEventHandler entryAlt = new DashboardCalendarPanel.EntryAlt(state);
                item2 = modifier2;
                item3 = unit2;
                composer2.updateRememberedValue(entryAlt);
                item4 = entryAlt;
            } else {
                item4 = cachedValue7;
            }
            Modifier modifier3 = SuspendingPointerInputFilterKt.pointerInput((Modifier) item2, item3, (PointerInputEventHandler) item4);
            sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched4 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched4);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            int index5 = 6 | 112 & sizeDp >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            item2 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            int index6 = ((((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(list)) | composer2.changed(value2) | composer2.changed(color2) | composer2.changed(textMeasurer) | composer2.changed(textStyle) | composer2.changedInstance(cachedValue) | composer2.changed(color) | composer2.changed(intVal) | composer2.changed(color3)) ? 1 : 0);
            Object cachedValue8 = composer2.rememberedValue();
            if (((index6) == 0) && cachedValue8 != Composer.Companion.getEmpty()) {
                item3 = cachedValue8;
            } else {
                Modifier modifier5 = (Modifier) item2;
                final androidx.compose.animation.core.Animatable captured6 = (Animatable) cachedValue;
                item3 = ((kotlin.jvm.functions.Function1) drawScope -> DashboardCalendarPanel.renderRoundedCorner(list, color2, textMeasurer, value2, textStyle, captured6, intVal, color, color3, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                item2 = modifier5;
                Function1 callback3 = (Function1) item3;
                composer2.updateRememberedValue(callback3);
                item3 = callback3;
            }
            CanvasKt.Canvas((Modifier) item2, (Function1) item3, composer2, 6);
            if (intVal == null) {
                composer2.startReplaceGroup(1885683187);
                composer2.endReplaceGroup();
                item2 = null;
            } else {
                composer2.startReplaceGroup(1885683188);
                index6 = intVal.intValue();
                final int captured7 = index6;
                DashboardCalendarPanel.renderPanelHelper(boxScope, ComposeUnits.offsetUnbox((Offset) ((List) obj).get(index6)), ComposableLambdaKt.rememberComposableLambda(-1133205703, true, ((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderContent(list, captured7, callback, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384 | 14 & index5);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured8 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelAlt(list, callback, captured8, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderRoundedCorner(List list, long longVal, TextMeasurer textMeasurer, double doubleVal, TextStyle textStyle, Animatable animatable, Integer intVal, long longVal2, long longVal3, DrawScope drawScope) {
        DashboardCalendarPanel.ChartPlotBounds.Companion COMPANION = DashboardCalendarPanel.ChartPlotBounds.COMPANION;
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = 0;
        int index = (int) (val >> 32);
        int index2 = 0;
        int index3 = MathKt.roundToInt(Float.intBitsToFloat(index));
        long val2 = ComposeGraphics.drawScopeSize(drawScope);
        int index4 = 0;
        index2 = (int) (val2 & 4294967295L);
        int index5 = MathKt.roundToInt(Float.intBitsToFloat(index2));
        idx = 0;
        DashboardCalendarPanel.ChartPlotBounds chartPlotBounds = COMPANION.resolveTimestamp(ComposeUnits.intSize((long) index3 << 32 | (long) index5 & 4294967295L), drawScope, list.size());
        Rect boundsRect = chartPlotBounds.getBoundsRect();
        if (!list.isEmpty()) {
            if (!(boundsRect.getRight() - boundsRect.getLeft() <= 0.0F)) {
                if (!(boundsRect.getBottom() - boundsRect.getTop() <= 0.0F)) {
                    Iterable iterable = list;
                    Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                    index4 = 0;
                    index2 = 0;
                    for (Object item : iterable) {
                        int index6 = index2++;
                        if (index6 < 0) {
                            CollectionsKt.throwIndexOverflow();
                        }
                        DashboardCalendarPanel.DailyActivity dailyActivity = (DashboardCalendarPanel.DailyActivity) item;
                        float amount = chartPlotBounds.resolveFactor(index6);
                        float amount2 = chartPlotBounds.resolveFactorAlt((float) ((double) dailyActivity.getTime() / 3600000.0 / doubleVal));
                        long val3 = (long) Float.floatToRawIntBits(amount);
                        long val4 = (long) Float.floatToRawIntBits(amount2);
                        list2.add(ComposeUnits.offsetBox(ComposeUnits.offset(val3 << 32 | val4 & 4294967295L)));
                    }
                    List list3 = (List) list2;
                    for (int i = 0; i < 3; i++) {
                        float amount3 = chartPlotBounds.resolveFactorAlt((float) i / 2.0F);
                        float left = boundsRect.getLeft();
                        index4 = 0;
                        long val5 = (long) Float.floatToRawIntBits(left);
                        long val6 = (long) Float.floatToRawIntBits(amount3);
                        long val7 = ComposeUnits.offset(val5 << 32 | val6 & 4294967295L);
                        left = boundsRect.getRight();
                        index4 = 0;
                        val5 = (long) Float.floatToRawIntBits(left);
                        val6 = (long) Float.floatToRawIntBits(amount3);
                        long val8 = ComposeUnits.offset(val5 << 32 | val6 & 4294967295L);
                        byte sizeDp = 1;
                        idx = 0;
                        ComposeGraphics.drawLine(drawScope, longVal, val7, val8, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp)), 0, null, 0.0F, null, 0, 496);
                        TextLayoutResult textLayoutResult = ComposeTextUnitReflectBridge.TextMeasurer_measure_7kVAXEo$default(textMeasurer, DashboardCalendarPanel.resolveTextSecondary(doubleVal * (double) i / (double) 2), textStyle, 0, false, 0, 0L, null, null, null, false, null, 2044, null);
                        float left2 = boundsRect.getLeft();
                        idx = (byte) 8;
                        index4 = 0;
                        float amount4 = left2 - ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) idx));
                        long val9 = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(textLayoutResult);
                        float amount5 = amount4 - (float) ((int) (val9 >> 32));
                        long val10 = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(textLayoutResult);
                        float amount6 = amount3 - (float) ((int) (val10 & 4294967295L)) / 2.0F;
                        long val11 = (long) Float.floatToRawIntBits(amount5);
                        long val12 = (long) Float.floatToRawIntBits(amount6);
                        ComposeTextUnitReflectBridge.TextPainterKt_drawText_d8_rzKo$default(drawScope, textLayoutResult, 0L, ComposeUnits.offset(val11 << 32 | val12 & 4294967295L), 0.0F, null, null, null, 0, 250, null);
                    }
                    Integer[] intVals = new Integer[] { 0, CollectionsKt.getLastIndex(list) / 2, CollectionsKt.getLastIndex(list) };
                    Iterable iterable2 = CollectionsKt.distinct(CollectionsKt.listOf(intVals));
                    for (Object item2 : iterable2) {
                        index4 = ((Number) item2).intValue();
                        TextLayoutResult textLayoutResult2 = ComposeTextUnitReflectBridge.TextMeasurer_measure_7kVAXEo$default(textMeasurer, ((DashboardCalendarPanel.DailyActivity) list.get(index4)).getDate().format(DashboardCalendarPanel.DATE_FORMATTER), textStyle, 0, false, 0, 0L, null, null, null, false, null, 2044, null);
                        float amount7 = chartPlotBounds.resolveFactor(index4);
                        long val13 = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(textLayoutResult2);
                        float amount8 = amount7 - (float) ((int) (val13 >> 32)) / 2.0F;
                        float right = boundsRect.getRight();
                        val13 = ComposeTextUnitReflectBridge.TextLayoutResult_getSize_YbymL2g(textLayoutResult2);
                        float amount9 = RangesKt.coerceAtLeast(RangesKt.coerceAtMost(amount8, right - (float) ((int) (val13 >> 32))), boundsRect.getLeft());
                        float bottom = boundsRect.getBottom();
                        byte sizeDp2 = 6;
                        float amount10 = bottom + ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp2));
                        long val14 = (long) Float.floatToRawIntBits(amount9);
                        long val15 = (long) Float.floatToRawIntBits(amount10);
                        ComposeTextUnitReflectBridge.TextPainterKt_drawText_d8_rzKo$default(drawScope, textLayoutResult2, 0L, ComposeUnits.offset(val14 << 32 | val15 & 4294967295L), 0.0F, null, null, null, 0, 250, null);
                    }
                    Path path = DashboardCalendarPanel.resolveFilePath(list3);
                    Path path2 = Path_nonAndroidKt.Path();
                    ComposeGraphicsReflectBridge.Path_addPath_Uv8p0NA$default(path2, path, 0L, 2, null);
                    long val16 = ComposeUnits.offsetUnbox((Offset) CollectionsKt.last(list3));
                    int index7 = 0;
                    int index8 = (int) (val16 >> 32);
                    path2.lineTo(Float.intBitsToFloat(index8), boundsRect.getBottom());
                    long val17 = ComposeUnits.offsetUnbox((Offset) CollectionsKt.first(list3));
                    index7 = 0;
                    index8 = (int) (val17 >> 32);
                    path2.lineTo(Float.intBitsToFloat(index8), boundsRect.getBottom());
                    path2.close();
                    Path path3 = path2;
                    float left3 = boundsRect.getLeft();
                    float amount11 = boundsRect.getRight() - boundsRect.getLeft();
                    byte sizeDp3 = 4;
                    float amount12 = left3 + (amount11 + ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp3))) * KotlinReflectBridge.unboxFloat(animatable.getValue());
                    float amount13 = 0.0F;
                    float amount14 = 0.0F;
                    long val18 = ComposeGraphics.drawScopeSize(drawScope);
                    int index9 = 0;
                    int index10 = (int) (val18 & 4294967295L);
                    byte sizeDp4 = 0;
                    float amount15 = Float.intBitsToFloat(index10);
                    index7 = ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion);
                    DrawScope drawScope2 = drawScope;
                    DrawContext drawContext = drawScope.getDrawContext();
                    long val19 = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(drawContext);
                    drawContext.getCanvas().save();
                    try {
                        DrawTransform transform = drawContext.getTransform();
                        ComposeGraphicsReflectBridge.DrawTransform_clipRect_N_I0leg(transform, amount13, amount14, amount12, amount15, index7);
                        ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(drawScope2, path3, ComposeGraphics.colorWithAlpha(longVal2, 0.12F), 0.0F, null, null, 0, 60, null);
                        byte sizeDp5 = 2;
                        ComposeGraphicsReflectBridge.DrawScope_drawPath_LG529CI$default(drawScope2, path, longVal2, 0.0F, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeGraphics.drawScopeToPx(drawScope2, ComposeUnits.dp((float) sizeDp5)), 0.0F, ComposeGraphics.strokeCapRound(), ComposeGraphics.strokeJoinRound(), null, 18, null), null, 0, 52, null);
                    } finally {
                        drawContext.getCanvas().restore();
                        ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext, val19);
                    }
                    if (intVal != null) {
                        idx = intVal.intValue();
                        long val20 = ComposeUnits.offsetUnbox((Offset) list3.get(idx));
                        long color = ComposeGraphics.colorWithAlpha(longVal2, 0.35F);
                        index9 = (int) (val20 >> 32);
                        float amount16 = Float.intBitsToFloat(index9);
                        float top = boundsRect.getTop();
                        long val21 = (long) Float.floatToRawIntBits(amount16);
                        long val22 = (long) Float.floatToRawIntBits(top);
                        long val23 = ComposeUnits.offset(val21 << 32 | val22 & 4294967295L);
                        index9 = (int) (val20 >> 32);
                        float amount17 = Float.intBitsToFloat(index9);
                        float bottom2 = boundsRect.getBottom();
                        long val24 = (long) Float.floatToRawIntBits(amount17);
                        val22 = (long) Float.floatToRawIntBits(bottom2);
                        long val25 = ComposeUnits.offset(val24 << 32 | val22 & 4294967295L);
                        sizeDp4 = 1;
                        ComposeGraphics.drawLine(drawScope, color, val23, val25, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp4)), 0, null, 0.0F, null, 0, 496);
                        double value = 4.5;
                        ComposeGraphics.drawCircle(drawScope, longVal3, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) value + 0.0F)), val20, 0.0F, null, null, 0, 120);
                        double value2 = 4.5;
                        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) value2 + 0.0F));
                        sizeDp4 = 2;
                        ComposeGraphics.drawCircle(drawScope, longVal2, pxValue, val20, 0.0F, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp4)), 0.0F, 0, 0, null, 30, null), null, 0, 104);
                    } else {
                    }
                    return Unit.INSTANCE;
                }
            }
        }
        return Unit.INSTANCE;
    }

    static void renderPanelAlt(DashboardCalendarPanel.DailyActivity dailyActivity, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1571051097);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(dailyActivity) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            boolean flag = composer2.changed(dailyActivity);
            short mask = 0;
            Object obj = composer2.rememberedValue();
            Object item3;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item3 = obj;
            } else {
                Map byMacro = dailyActivity.getByMacro();
                LinkedHashMap map = new LinkedHashMap();
                for (Entry entry : ((Iterable<java.util.Map.Entry>)(byMacro.entrySet()))) {
                    long val = KotlinReflectBridge.unboxLong(entry.getValue());
                    if (val > 0L) {
                        map.put(entry.getKey(), entry.getValue());
                    }
                }
                Iterable entries = map.entrySet();
                List list = CollectionsKt.sortedWith(entries, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Entry cmpEntry = (Entry)_cmpB1;
         Comparable cmpValue = (Long)cmpEntry.getValue();
         cmpEntry = (Entry)_cmpA1;
         Comparable cmpComparable = cmpValue;
         return ComparisonsKt.compareValues(cmpComparable, (Long)cmpEntry.getValue());
      }));
                composer2.updateRememberedValue(list);
                item3 = list;
            }
            List list2 = (List) item3;
            List list3 = CollectionsKt.take(list2, 4);
            List list4 = CollectionsKt.drop(list2, 4);
            item3 = Modifier.Companion;
            mask = 170;
            float dpSize = ComposeUnits.dp((float) mask);
            mask = 250;
            item3 = ComposeUiReflectBridge.SizeKt_widthIn_VpY3zN4((Modifier) item3, dpSize, ComposeUnits.dp((float) mask));
            byte sizeDp = 8;
            Shape shape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 12;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            long color = ThemeColors.INSTANCE.scrim(composer2, 6);
            byte sizeDp3 = 0;
            byte sizeDp4 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp3);
            sizeDp4 = 2;
            float dpSize4 = ComposeUnits.dp((float) sizeDp4);
            long val2 = (long) Float.floatToRawIntBits(dpSize3);
            long val3 = (long) Float.floatToRawIntBits(dpSize4);
            long val4 = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(val2 << 32 | val3 & 4294967295L);
            item3 = ShadowKt.dropShadow((Modifier) item3, shape, KotlinReflectBridge.newSynthetic(Shadow.class, "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V", dpSize2, color, 0.0F, val4, 0.3F, 0, 36, null));
            sizeDp = 8;
            item3 = ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item3, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            sizeDp = 1;
            dpSize = ComposeUnits.dp((float) sizeDp);
            long color2 = ThemeColors.INSTANCE.divider(composer2, 6);
            sizeDp = 8;
            item3 = ComposeGraphics.border((Modifier) item3, dpSize, color2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            sizeDp = 12;
            dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 10;
            Modifier modifier = ComposeLayout.paddingHV((Modifier) item3, dpSize, ComposeUnits.dp((float) sizeDp));
            byte sizeDp5 = 6;
            obj = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            byte sizeDp6 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy((Vertical) obj, start, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Composer composer4 = composer2;
            String str = dailyActivity.getDate().format(DashboardCalendarPanel.ALT_DATE_FORMATTER);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp = TextUnitKt.getSp(11);
            long sp2 = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color3, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 48, 129002);
            str = dailyActivity.getTime() > 0L ? DashboardCalendarPanel.resolveText(dailyActivity.getTime()) + " macroed" : "No macro time";
            body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val5;
            if (dailyActivity.getTime() > 0L) {
                composer2.startReplaceGroup(771152606);
                sp = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val5 = sp;
            } else {
                composer2.startReplaceGroup(771153598);
                sp = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val5 = sp;
            }
            color3 = val5;
            sp = TextUnitKt.getSp(14);
            sp2 = TextUnitKt.getSp(18);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color3, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 48, 129002);
            if (list3.isEmpty()) {
                composer2.startReplaceGroup(-1863394863);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1863908037);
                item3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp7 = 1;
                BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height((Modifier) item3, ComposeUnits.dp((float) sizeDp7)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
                composer2.startReplaceGroup(771160937);
                Iterable iterable = list3;
                for (Object item : iterable) {
                    Entry entry2 = (Entry) item;
                    String key = (String) entry2.getKey();
                    long val6 = KotlinReflectBridge.unboxLong(entry2.getValue());
                    DashboardCalendarPanel.renderPanelRef((Color) callback.invoke(key), DashboardCalendarPanel.extractText(key), DashboardCalendarPanel.resolveText(val6), composer4, 0);
                }
                composer4.endReplaceGroup();
                if (!list4.isEmpty()) {
                    composer4.startReplaceGroup(-1863621008);
                    String text = "+" + list4.size() + " more";
                    Iterable iterable2 = list4;
                    String text2 = text;
                    Object item4 = null;
                    long val7 = 0L;
                    for (Object item2 : iterable2) {
                        Entry entry3 = (Entry) item2;
                        long val8 = KotlinReflectBridge.unboxLong(entry3.getValue());
                        val7 += val8;
                    }
                    DashboardCalendarPanel.renderPanelRef((Color) item4, text2, DashboardCalendarPanel.resolveText(val7), composer4, 6);
                    composer4.endReplaceGroup();
                } else {
                    composer4.startReplaceGroup(-1863404783);
                    composer4.endReplaceGroup();
                }
                composer4.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelAlt(dailyActivity, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelExtra(DashboardCalendarPanel.MacroSlice macroSlice, double doubleVal, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(2146332895);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(macroSlice) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(doubleVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            androidx.compose.runtime.State state2 = SnapshotStateKt.rememberUpdatedState(callback, composer2, 14 & index >> 6);
            item = DashboardCalendarPanel.canHandleSnakeMessageSecondary(state);
            boolean flag = composer2.changed(state2) | composer2.changed(state);
            sizeDp = 0;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item2;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Boolean boolVal = (Boolean) item;
                item2 = new DashboardCalendarPanel.ExtraAsyncTask(state2, state, null);
                item = boolVal;
                Function2 block = (Function2) item2;
                composer2.updateRememberedValue(block);
                item2 = block;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, 0);
            long val;
            if (DashboardCalendarPanel.canHandleSnakeMessageSecondary(state)) {
                composer2.startReplaceGroup(1041624210);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1041625194);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 6;
            item = ComposeInteraction.hoverable(ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), DashboardCalendarPanel.resolveTimestampAlt(state3), null, 2), mutableInteractionSource2, false, 2);
            sizeDp = 6;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 3;
            obj = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp2 = 6;
            cachedValue = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = (androidx.compose.foundation.layout.Arrangement.Horizontal) cachedValue;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = Modifier.Companion;
            byte sizeDp3 = 9;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3)), RoundedCornerShapeKt.getCircleShape()), macroSlice.getColor(), null, 2), composer2, 0);
            String str = DashboardCalendarPanel.extractText(macroSlice.getText());
            long val2;
            if (DashboardCalendarPanel.canHandleSnakeMessageSecondary(state)) {
                composer2.startReplaceGroup(499895526);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color2;
            } else {
                composer2.startReplaceGroup(499896456);
                long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            long val3 = val2;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(12);
            long sp2 = TextUnitKt.getSp(15);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier2, val3, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 1, 0, null, body_style, composer2, 24576, 25008, 108520);
            String text = MathKt.roundToInt(doubleVal * (double) 100) + "%";
            val3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
            body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            sp = TextUnitKt.getSp(11);
            sp2 = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, val3, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 24576, 48, 129002);
            String text2 = DashboardCalendarPanel.resolveText(macroSlice.getTimestamp());
            val3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            body_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            sp = TextUnitKt.getSp(12);
            sp2 = TextUnitKt.getSp(15);
            item = Modifier.Companion;
            byte sizeDp4 = 52;
            Modifier modifier3 = ComposeLayout.widthIn((Modifier) item, ComposeUnits.dp((float) sizeDp4), 0.0F, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, modifier3, val3, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 24624, 48, 129000);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelState(macroSlice, doubleVal, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContent(ProfileChangelog profileChangelog, List list, MutableState state, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 16;
            byte sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 10;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 54;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            composer.startReplaceGroup(-464959346);
            DashboardCalendarPanel.renderPanelItem("Changelogs", "Latest client releases", composer, 54);
            if (profileChangelog == null) {
                composer.startReplaceGroup(-464931447);
                DashboardCalendarPanel.renderPanelAltAlt("No published changelogs yet", composer, 6);
                composer.endReplaceGroup();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-464830542);
                composer.endReplaceGroup();
                Iterable iterable = list;
                byte sizeDp4 = 0;
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                byte sizeDp5 = 0;
                for (Object item : iterable) {
                    ProfileChangelog profileChangelog2 = (ProfileChangelog) item;
                    list2.add(new ChipItem(profileChangelog2.getId().toString(), "v" + profileChangelog2.getVersion()));
                }
                List list3 = (List) list2;
                String text = profileChangelog.getId().toString();
                sizeDp4 = ((composer.changed(state) | composer.changedInstance(list)) ? (byte) 1 : (byte) 0);
                Object obj = composer.rememberedValue();
                sizeDp5 = 0;
                Object item2;
                if (((sizeDp4) == 0) && obj != Composer.Companion.getEmpty()) {
                    item2 = obj;
                } else {
                    String text2 = text;
                    List list4 = list3;
                    Function1 callback = str -> DashboardCalendarPanel.findItems(list, state, (java.lang.String) str);
                    list3 = list4;
                    text = text2;
                    composer.updateRememberedValue(callback);
                    item2 = callback;
                }
                CustomScrollbarContainer.renderSection(list3, text, (Function1) item2, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), composer, 3072, 0);
                sizeDp4 = 2;
                Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
                sizeDp5 = 48;
                byte sizeDp6 = 0;
                Modifier Companion = Modifier.Companion;
                Horizontal start2 = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical2, start2, composer, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
                int index = 0;
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, Companion);
                String title = profileChangelog.getTitle();
                long color = ThemeColors.INSTANCE.onBackground(composer, 6);
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long sp = TextUnitKt.getSp(16);
                long sp2 = TextUnitKt.getSp(21);
                int index2 = ComposeGraphics.textOverflowEllipsis();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(title, null, color, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 1, 0, null, body_medium_style, composer, 24576, 25008, 108522);
                title = profileChangelog.getDescription();
                if (title == null) {
                    composer.startReplaceGroup(-2085725605);
                    composer.endReplaceGroup();
                    modifier = null;
                } else {
                    composer.startReplaceGroup(-2085725604);
                    sp = ThemeColors.INSTANCE.onSurface(composer, 6);
                    TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                    long sp3 = TextUnitKt.getSp(11);
                    long sp4 = TextUnitKt.getSp(15);
                    int index3 = ComposeGraphics.textOverflowEllipsis();
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(title, null, sp, null, sp3, null, null, null, 0L, null, null, sp4, index3, false, 2, 0, null, body_style, composer, 24576, 25008, 108522);
                    composer.endReplaceGroup();
                }
                composer.endNode();
                composer.startMovableGroup(1786160370, profileChangelog.getId());
                ScrollState scrollState = ScrollKt.rememberScrollState(0, composer, 0, 1);
                Modifier modifier5 = ComposeLayout.columnWeight(columnScope, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 1.0F, false, 2);
                sizeDp6 = 0;
                Alignment topStart = Alignment.Companion.getTopStart();
                boolean matched = false;
                MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
                index = 112 & sizeDp6 << 3;
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier5);
                int index4 = 6 | 112 & sizeDp6 >> 6;
                BoxScope boxScope2 = BoxScopeInstance.INSTANCE;
                String content = profileChangelog.getContent();
                Modifier modifier7 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                byte sizeDp7 = 8;
                byte sizeDp8 = 0;
                MarkdownRenderer.renderScrollableMarkdown(content, ComposeLayout.paddingLTRB(modifier7, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp7), 0.0F, 11), scrollState, composer, 48, 0);
                sizeDp8 = 0;
                float dpSize = ComposeUnits.dp((float) sizeDp8);
                byte sizeDp9 = 0;
                float dpSize2 = ComposeUnits.dp((float) sizeDp9);
                ThemedScrollbars.renderVerticalScrollStateBar(boxScope2, scrollState, null, null, dpSize2, dpSize, composer, 221184 | 14 & index4, 6);
                composer.endNode();
                composer.endMovableGroup();
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(383479929);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state);
                item = state;
            } else {
                item = obj;
            }
            MutableState state2 = (MutableState) item;
            Object cachedValue = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableIntState intState = SnapshotIntStateKt.mutableIntStateOf(0);
                composer2.updateRememberedValue(intState);
                item = intState;
            } else {
                item = cachedValue;
            }
            MutableIntState intState2 = (MutableIntState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(true));
            MutableState state4 = (MutableState) item;
            item = DashboardCalendarPanel.resolveCountSecondary(intState2);
            Object remembered = ComposeStateUtils.remember(composer2, () -> new DashboardCalendarPanel.AltAsyncTask(state4, intState2, state2, null));
            EffectsKt.LaunchedEffect(item, (Function2) remembered, composer2, 0);
            item = DashboardCalendarPanel.resolveEntry(state2);
            Statistics statistics = item != null ? ((ProfileDashboardData)(item)).getStatistics() : null;
            matched = composer2.changed(statistics);
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                item = cachedValue2;
            } else {
                List list = statistics != null ? DashboardCalendarPanel.resolveItems(statistics) : null;
                if (list == null) {
                    list = CollectionsKt.emptyList();
                }
                List list2 = list;
                composer2.updateRememberedValue(list2);
                item = list2;
            }
            obj = (List) item;
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            byte sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            int index = 6 | 112 & sizeDp >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 24;
            byte sizeDp3 = 0;
            PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_0680j_4(ComposeUnits.dp((float) sizeDp2));
            sizeDp3 = 12;
            boolean matched3 = false;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            Modifier modifier4 = modifier3;
            remembered = lazyListState;
            PaddingValues paddingValues2 = paddingValues;
            boolean matched4 = false;
            Vertical vertical = horizontalOrVertical;
            Object item2 = null;
            Object item3 = null;
            boolean matched5 = false;
            Object item4 = null;
            Object item5 = null;
            matched3 = composer2.changedInstance(statistics) | composer2.changedInstance(obj);
            Object cachedValue3 = composer2.rememberedValue();
            Object item6;
            if (!matched3 && cachedValue3 != Composer.Companion.getEmpty()) {
                item6 = cachedValue3;
            } else {
                Object item7 = null;
                Object item8 = null;
                boolean matched6 = false;
                Object item9 = null;
                Object item10 = null;
                Vertical vertical2 = vertical;
                boolean matched7 = false;
                final java.util.List captured2 = (List) obj;
                Function1 callback = lazyListScope -> DashboardCalendarPanel.resolveStatistics(statistics, state4, intState2, state2, captured2, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                modifier4 = modifier3;
                remembered = lazyListState;
                paddingValues2 = paddingValues;
                matched4 = matched7;
                vertical = vertical2;
                item2 = item10;
                item3 = item9;
                matched5 = matched6;
                item4 = item8;
                item5 = item7;
                composer2.updateRememberedValue(callback);
                item6 = callback;
            }
            LazyDslKt.LazyColumn(modifier4, (LazyListState) remembered, paddingValues2, matched4, vertical, (Horizontal) item2, (FlingBehavior) item3, matched5, (OverscrollEffect) item4, (LazyLayoutCacheWindow) item5, (Function1) item6, composer2, 24966, 0, 1000);
            ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer2, 14 & index, 62);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelEntry(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelVariant(long longVal, String str, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1832501971);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(longVal) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 8;
            byte sizeDp2 = 0;
            modifier = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F), null, 2);
            sizeDp = 1;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            long color = ThemeColors.INSTANCE.divider(composer2, 6);
            sizeDp = 8;
            sizeDp2 = 0;
            modifier = ComposeGraphics.border(modifier, dpSize, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            sizeDp = 12;
            sizeDp2 = 0;
            dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 10;
            sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 8;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Modifier modifier4 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            androidx.compose.foundation.layout.Arrangement.Horizontal spaceBetween = Arrangement.INSTANCE.getSpaceBetween();
            byte sizeDp4 = 54;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(spaceBetween, top, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            int index2 = 112 & sizeDp4 << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            byte sizeDp5 = 1;
            byte sizeDp6 = 0;
            Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            byte sizeDp7 = 48;
            Modifier Companion = Modifier.Companion;
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical2, start2, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion);
            DashboardCalendarPanel.renderPanelSecondaryAlt("Leaderboard time", composer2, 6);
            String text = DashboardCalendarPanel.resolveText(longVal);
            long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(12);
            long sp2 = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color2, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 48, 129002);
            composer2.endNode();
            Horizontal end = Alignment.Companion.getEnd();
            sizeDp6 = 1;
            Vertical vertical3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            short mask = 432;
            Modifier Companion2 = Modifier.Companion;
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical3, end, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, Companion2);
            DashboardCalendarPanel.renderPanelSecondaryAlt("Leading macro", composer2, 6);
            long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            TextStyle body_medium_style2 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp3 = TextUnitKt.getSp(12);
            long sp4 = TextUnitKt.getSp(15);
            int index4 = ComposeGraphics.textOverflowEllipsis();
            modifier = Modifier.Companion;
            short mask2 = 165;
            Modifier modifier8 = ComposeLayout.widthIn(modifier, 0.0F, ComposeUnits.dp((float) mask2), 1);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier8, color3, null, sp3, null, null, null, 0L, null, null, sp4, index4, false, 1, 0, null, body_medium_style2, composer2, 24624 | 14 & index >> 3, 25008, 108520);
            composer2.endNode();
            composer2.endNode();
            modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp8 = 4;
            modifier4 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp8)), RoundedCornerShapeKt.getCircleShape()), ThemeColors.INSTANCE.progressTrack(composer2, 6), null, 2);
            sizeDp4 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            index2 = 112 & sizeDp4 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxHeight(SizeKt.fillMaxWidth(Modifier.Companion, RangesKt.coerceIn((float) idx / 100.0F, 0.0F, 1.0F)), 0.0F, 1), RoundedCornerShapeKt.getCircleShape()), ThemeColors.INSTANCE.primary(composer2, 6), null, 2), composer2, 0);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelData(longVal, str, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContentExtra(ProfileLeaderboardSummary profileLeaderboardSummary, BoxScope boxScope, Composer composer, int idx) {
        long val = 0L;
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Object modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 16;
            byte sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.paddingAll(((Modifier) modifier), ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 12;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 54;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            composer.startReplaceGroup(-2039350967);
            DashboardCalendarPanel.renderPanelItem("Leaderboard", "Your current position", composer, 54);
            if (profileLeaderboardSummary == null) {
                composer.startReplaceGroup(-2039329020);
                DashboardCalendarPanel.renderPanelAltAlt("Leaderboard position unavailable", composer, 6);
                composer.endReplaceGroup();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2039223310);
                composer.endReplaceGroup();
                boolean flag = profileLeaderboardSummary.getRank() > 0 && profileLeaderboardSummary.getTotalUsers() > 0;
                int index = flag ? RangesKt.coerceIn(MathKt.roundToInt((double) (profileLeaderboardSummary.getTotalUsers() - profileLeaderboardSummary.getRank()) * 100.0 / (double) profileLeaderboardSummary.getTotalUsers()), 0, 100) : 0;
                String str = flag ? "#" + DashboardCalendarPanel.resolveTextEntry(profileLeaderboardSummary.getRank()) : "Unranked";
                long color = ThemeColors.INSTANCE.primary(composer, 6);
                TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getTITLE_STYLE(), 0L, TextUnitKt.getSp(36), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(42), null, null, null, 0, 0, null, 16646141, null);
                Object semiBold = FontWeight.Companion.getSemiBold();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, 0L, null, ((FontWeight) semiBold), null, 0L, null, null, 0L, 0, false, 0, 0, null, textStyle, composer, 1572864, 0, 131002);
                if (flag) {
                    composer.startReplaceGroup(-2038540814);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Ahead of " + index + "% \u00b7 " + DashboardCalendarPanel.resolveTextEntry(profileLeaderboardSummary.getTotalUsers()) + " ranked users", null, ThemeColors.INSTANCE.onSurface(composer, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(13), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null), composer, 0, 0, 131066);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-2038250034);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Build more public macro time to enter the rankings.", null, ThemeColors.INSTANCE.onSurface(composer, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(13), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null), composer, 6, 0, 131066);
                    composer.endReplaceGroup();
                }
                Iterable entries = profileLeaderboardSummary.getTopMacros().entrySet();
                Iterator it = entries.iterator();
                if (!it.hasNext()) {
                    modifier = null;
                } else {
                    semiBold = it.next();
                    if (!it.hasNext()) {
                        modifier = ((semiBold));
                    } else {
                        Object entry = (semiBold);
                        long val2 = KotlinReflectBridge.unboxLong(((Entry) entry).getValue());
                        do {
                            Object obj = it.next();
                            Entry entry2 = (Entry) obj;
                            long val3 = KotlinReflectBridge.unboxLong(entry2.getValue());
                            if (val2 < val3) {
                                semiBold = obj;
                                val2 = val3;
                            }
                        } while (it.hasNext());
                        modifier = ((semiBold));
                    }
                }
                String text;
                label73: {
                    Entry entry3 = (Entry) modifier;
                    int index2 = flag ? RangesKt.coerceAtLeast(profileLeaderboardSummary.getTotalUsers() - profileLeaderboardSummary.getRank(), 0) : 0;
                    DashboardCalendarPanel.renderPanelData("Users outranked", DashboardCalendarPanel.resolveTextEntry(index2), ThemeColors.INSTANCE.primary(composer, 6), composer, 6);
                    DashboardCalendarPanel.renderPanelData("Visibility", profileLeaderboardSummary.isPublic() ? "Public" : "Private \u00b7 visible to you", profileLeaderboardSummary.isPublic() ? ColorKt.Color(4280468830L) : ColorKt.Color(4294286859L), composer, 6);
                    SpacerKt.Spacer(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), composer, 0);
                    val = profileLeaderboardSummary.getTotalTimeMacroed();
                    if (entry3 != null) {
                        text = (String) entry3.getKey();
                        if (text != null) {
                            String text2 = text;
                            long val4 = val;
                            String text3 = DashboardCalendarPanel.extractText(text2);
                            val = val4;
                            text = text3;
                            if (text3 != null) {
                                break label73;
                            }
                        }
                    }
                    text = "\u2014";
                }
                DashboardCalendarPanel.renderPanelVariant(val, text, index, composer, 0);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderContentExtra(List list, long longVal, MutableState state, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 16;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 6;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            DashboardCalendarPanel.renderPanelItem("Time by Macro", "Your all-time mix", composer, 54);
            modifier = Modifier.Companion;
            byte sizeDp3 = 10;
            SpacerKt.Spacer(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp3)), composer, 6);
            if (list.isEmpty()) {
                composer.startReplaceGroup(-1263204622);
                DashboardCalendarPanel.renderPanelAltAlt("No macro data available", composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1263075290);
                Modifier modifier4 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
                byte sizeDp4 = 18;
                HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
                androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
                short mask = 438;
                MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier4);
                RowScope rowScope = RowScopeInstance.INSTANCE;
                List list2 = list;
                long val = longVal;
                Object text = DashboardCalendarPanel.resolveTextAlt(state);
                byte sizeDp5 = 0;
                Object obj = composer.rememberedValue();
                byte sizeDp6 = 0;
                Object item2;
                if (obj == Composer.Companion.getEmpty()) {
                    String text2 = ((String) text);
                    Function1 callback = str -> DashboardCalendarPanel.resolveUiState(state, (java.lang.String) str);
                    list2 = list;
                    val = longVal;
                    text = text2;
                    composer.updateRememberedValue(callback);
                    item2 = callback;
                } else {
                    item2 = obj;
                }
                item2 = (Function1) item2;
                Modifier Companion = Modifier.Companion;
                short mask2 = 150;
                sizeDp5 = 0;
                DashboardCalendarPanel.renderPanelAlt(list2, val, ((String) text), (Function1) item2, ComposeLayout.size(Companion, ComposeUnits.dp((float) mask2)), composer, 27648, 0);
                Modifier modifier6 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                sizeDp5 = 2;
                Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
                sizeDp6 = 48;
                Horizontal start2 = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical, start2, composer, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier6);
                Composer composer5 = composer;
                composer.startReplaceGroup(-1002200294);
                Iterable iterable = list;
                for (Object item : iterable) {
                    DashboardCalendarPanel.MacroSlice macroSlice = (DashboardCalendarPanel.MacroSlice) item;
                    DashboardCalendarPanel.MacroSlice macroSlice2 = macroSlice;
                    double value = (double) macroSlice.getTimestamp() / (double) longVal;
                    boolean changed = composer5.changed(macroSlice);
                    Object cachedValue = composer5.rememberedValue();
                    if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                        text = cachedValue;
                    } else {
                        double value2 = value;
                        Object callback2 = (kotlin.jvm.functions.Function1) (boolVal -> DashboardCalendarPanel.resolveEntry(macroSlice, state, ((java.lang.Boolean) boolVal).booleanValue()));
                        macroSlice2 = macroSlice;
                        value = value2;
                        composer5.updateRememberedValue(callback2);
                        text = ((callback2));
                    }
                    DashboardCalendarPanel.renderPanelExtra(macroSlice2, value, (kotlin.jvm.functions.Function1)(text), composer5, 0);
                }
                composer5.endReplaceGroup();
                composer.endNode();
                composer.endNode();
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderPanelData(Statistics statistics, List list, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(192749604);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(statistics) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Map timeMacroed = statistics.getTimeMacroed();
            boolean flag = composer2.changed(timeMacroed);
            short mask = 0;
            Object obj = composer2.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                List list2 = DashboardCalendarPanel.collectItems(statistics.getTimeMacroed());
                composer2.updateRememberedValue(list2);
                item = list2;
            }
            List list3 = (List) item;
            Iterable iterable = list3;
            Iterator it = iterable.iterator();
            item = null;
            while (it.hasNext()) {
                Object item2 = it.next();
                DashboardCalendarPanel.MacroSlice macroSlice = (DashboardCalendarPanel.MacroSlice) item2;
                if (Objects.equals(macroSlice.getText(), "Other")) {
                    item = item2;
                    break;
                }
            }
            long val = (DashboardCalendarPanel.MacroSlice) item != null ? ((DashboardCalendarPanel.MacroSlice) item).getColor() : ComposeGraphics.colorUnbox((Color) CollectionsKt.last(DashboardCalendarPanel.items));
            boolean changed = composer2.changed(list3);
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp = 0;
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Function1 actionCallback = new DashboardCalendarPanel.ActionCallback(list3, val);
                composer2.updateRememberedValue(actionCallback);
                item = actionCallback;
            }
            Function1 callback = (Function1) item;
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            mask = 260;
            Modifier modifier = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) mask));
            byte sizeDp2 = 12;
            obj = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            sizeDp = 54;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Horizontal) obj, top, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            DashboardCalendarPanel.renderPanelSecondaryAlt(list, callback, ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 3.0F, false, 2), 0.0F, 1), composer2, 14 & index >> 3, 0);
            DashboardCalendarPanel.renderPanelImpl(list3, ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 2.0F, false, 2), 0.0F, 1), composer2, 0, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelValue(statistics, list, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelState(Statistics statistics, boolean flag, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(316693813);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(statistics) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            UserProfile userProfile = NebulaClient.INSTANCE.getUserProfile();
            Object map = statistics != null ? DashboardCalendarPanel.resolveEntries(statistics) : null;
            if (map == null) {
                map = MapsKt.emptyMap();
            }
            Map map2 = ((Map) map);
            long val = CollectionsKt.sumOfLong(map2.values());
            Object obj = composer2.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                Object item;
                try {
                    item = KotlinResultUtils.of(MinecraftAccessor.getInstance().getUser().getName());
                } catch (Throwable throwable) {
                    item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                }
                String str = "Minecraft account";
                Object text = (KotlinResultUtils.isFailure(item) ? str : item);
                composer2.updateRememberedValue(text);
                map = ((text));
            } else {
                map = obj;
            }
            Object item2 = map;
            String text2 = (String) item2;
            String primaryLabel = userProfile.getPrimaryLabel();
            String text3;
            if (primaryLabel != null) {
                String text4 = primaryLabel;
                String currentLabel = userProfile.getCurrentLabel();
                if (currentLabel != null) {
                    String text5 = currentLabel;
                    text3 = "https://cdn.discordapp.com/avatars/" + text5 + "/" + text4 + ".png?size=128";
                } else {
                    text3 = null;
                }
            } else {
                text3 = null;
            }
            item2 = DashboardCalendarPanel.renderPanelAlt(text3, composer2, 0);
            Painter painter = DashboardCalendarPanel.renderPanelAlt("https://minotar.net/helm/" + text2 + "/96", composer2, 0);
            final androidx.compose.ui.graphics.painter.Painter captured9 = (Painter) item2;
            DashboardCalendarPanel.renderPanelEntry(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposableLambdaKt.rememberComposableLambda(1745246070, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContent(captured9, userProfile, text2, painter, val, flag, action, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelImpl(statistics, flag, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanel(ProfileLeaderboardSummary profileLeaderboardSummary, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(991433881);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(profileLeaderboardSummary) : composer2.changedInstance(profileLeaderboardSummary)) ? 4 : 2);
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
            DashboardCalendarPanel.renderPanelEntry(modifier, ComposableLambdaKt.rememberComposableLambda(1106675994, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContentExtra(profileLeaderboardSummary, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48 | 14 & index >> 3, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelItem(profileLeaderboardSummary, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
