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
final class DashboardCalendarPanelComponents {
    private DashboardCalendarPanelComponents() {}

    static void renderPanel(Painter painter, String str, int idx, Shape shape, Composer composer2, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-993103396);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(painter) : composer2.changedInstance(painter)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= (defaultFlags & 8) == 0 && composer2.changed(shape) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            composer2.startDefaults();
            if ((changed & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 8) != 0) {
                    index &= -7169;
                }
            } else if ((defaultFlags & 8) != 0) {
                shape = RoundedCornerShapeKt.getCircleShape();
                index &= -7169;
            }
            composer2.endDefaults();
            Modifier Companion = Modifier.Companion;
            Companion = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Companion, ComposeUnits.dp((float) idx)), shape), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.14F), null, 2);
            byte sizeDp = 1;
            Modifier modifier = ComposeGraphics.border(Companion, ComposeUnits.dp((float) sizeDp), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.3F), shape);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            if (painter != null) {
                composer2.startReplaceGroup(-1234691782);
                ContentScale crop = ContentScale.Companion.getCrop();
                Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                ImageKt.Image(painter, null, modifier3, null, crop, 0.0F, null, composer2, 25008 | Painter.$stable | 14 & index, 104);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1234464428);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
                long sp = TextUnitKt.getSp((double) idx / 2.4);
                FontWeight semiBold = FontWeight.Companion.getSemiBold();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, semiBold, null, 0L, null, null, 0L, 0, false, 0, 0, null, title_style, composer2, 1572864 | 14 & index >> 3, 0, 130986);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.graphics.Shape captured10 = shape;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanel(painter, str, idx, captured10, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelRef(Color color, String str, String str2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1923251448);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(color) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str2) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier Companion = Modifier.Companion;
            byte sizeDp2 = 7;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp2)), RoundedCornerShapeKt.getCircleShape()), color != null ? ComposeGraphics.colorUnbox(color) : ComposeGraphics.colorTransparent(), null, 2), composer2, 0);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val;
            if (color == null) {
                composer2.startReplaceGroup(177693390);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(177694537);
                long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val = color3;
            }
            long val2 = val;
            long sp = TextUnitKt.getSp(12);
            long sp2 = TextUnitKt.getSp(15);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier3, val2, null, sp, null, null, null, 0L, null, null, sp2, index2, false, 1, 0, null, body_style, composer2, 24576 | 14 & index >> 3, 25008, 108520);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            val2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            sp = TextUnitKt.getSp(12);
            sp2 = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, val2, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index >> 6, 48, 129002);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelEntry(color, str, str2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelSecondaryAlt(List list, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(33098087);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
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
            boolean flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(list);
            Object obj = composer2.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                item = (ProfileChangelog) CollectionsKt.firstOrNull(list);
                MutableState state = ComposeStateUtils.mutableStateOf(item != null ? ((ProfileChangelog) item).getId() : null);
                composer2.updateRememberedValue(state);
                item = state;
            }
            MutableState state2 = (MutableState) item;
            Iterable iterable = list;
            Iterator it = iterable.iterator();
            item = null;
            while (it.hasNext()) {
                Object item2 = it.next();
                ProfileChangelog profileChangelog = (ProfileChangelog) item2;
                if (Objects.equals(profileChangelog.getId(), DashboardCalendarPanel.resolveTextSecondaryAlt(state2))) {
                    item = item2;
                    break;
                }
            }
            item = (ProfileChangelog) item;
            if ((ProfileChangelog) item == null) {
                item = (ProfileChangelog) CollectionsKt.firstOrNull(list);
            }
            ProfileChangelog profileChangelog2 = (ProfileChangelog) item;
            DashboardCalendarPanel.renderPanelEntry(modifier, ComposableLambdaKt.rememberComposableLambda(-1329301114, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContent(profileChangelog2, list, state2, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48 | 14 & index >> 3, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured13 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelAlt(list, captured13, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelState(String str, Painter painter, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1130085805);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(painter) : composer2.changedInstance(painter)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier Companion = Modifier.Companion;
            short mask = 188;
            Modifier modifier = ComposeLayout.width(Companion, ComposeUnits.dp((float) mask));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask2 = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String text = StringsKt.take(str, 1).toUpperCase(Locale.ROOT);
            byte sizeDp2 = 8;
            byte sizeDp3 = 0;
            DashboardCalendarPanel.renderPanel(painter, text, 42, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp2)), composer2, 384 | Painter.$stable | 14 & index >> 3, 0);
            Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            sizeDp3 = 2;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(10), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(12), null, null, null, 0, 0, null, 16646141, null);
            FontWeight bold = FontWeight.Companion.getBold();
            long sp = TextUnitKt.getSp(1);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("MINECRAFT", null, color, null, 0L, null, bold, null, sp, null, null, 0L, 0, false, 0, 0, null, textStyle, composer2, 102236166, 0, 130746);
            color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(14), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(17), null, null, null, 0, 0, null, 16646141, null);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, 0L, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, textStyle, composer2, 14 & index, 24960, 110586);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelSecondary(str, painter, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContent(Painter painter, UserProfile userProfile, String str, Painter painter2, long longVal, boolean flag, Function0 action, BoxScope boxScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 18;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 16;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 14;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            int index = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            DashboardCalendarPanel.renderPanel(painter, StringsKt.take(userProfile.getActiveLabel(), 1).toUpperCase(Locale.ROOT), 58, null, composer2, 384 | Painter.$stable, 8);
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp3 = 5;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            byte sizeDp5 = 10;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            short mask2 = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            String text = "Welcome " + userProfile.getActiveLabel();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getTITLE_STYLE(), 0L, TextUnitKt.getSp(21), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(26), null, null, null, 0, 0, null, 16646141, null);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier7 = rowScope2.weight(Modifier.Companion, 1.0F, false);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, modifier7, color, null, 0L, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, textStyle, composer2, 0, 24960, 110584);
            DashboardCalendarPanel.renderPanelFallback(DashboardCalendarPanel.extractText(userProfile.getRole().name()), composer2, 0);
            composer2.endNode();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(longVal > 0L ? "You've macroed for " + DashboardCalendarPanel.resolveText(longVal) + " today." : "You haven't macroed today yet.", null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(12), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(15), null, null, null, 0, 0, null, 16646141, null), composer2, 0, 0, 131066);
            composer2.endNode();
            DashboardCalendarPanel.renderPanelState(str, painter2, composer2, Painter.$stable << 3);
            AnimatedVisibilityKt.AnimatedVisibility(rowScope, false, null, null, null, null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-171815502, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> DashboardCalendarPanel.renderContentAlt(flag, action, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1572912 | 14 & index, 30);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderContentData(DashboardCalendarPanel.DashboardMetric dashboardMetric, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 16;
            byte sizeDp2 = 0;
            Modifier modifier = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 8;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 54;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp4 = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            short mask = 432;
            Modifier Companion2 = Modifier.Companion;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, Companion2);
            Companion = Modifier.Companion;
            byte sizeDp5 = 24;
            Companion = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp5));
            sizeDp5 = 6;
            Modifier modifier4 = ComposeGraphics.backgroundDefault(ClipKt.clip(Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp5))), ComposeGraphics.colorWithAlpha(dashboardMetric.getColor(), 0.12F), null, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp6 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier4);
            Painter painter = ComposeImageResources.rememberIconPainter(dashboardMetric.getIcon(), composer, 0);
            long color = dashboardMetric.getColor();
            Companion = Modifier.Companion;
            byte sizeDp7 = 13;
            Modifier modifier6 = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp7));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier6, color, composer, 432 | Painter.$stable, 0);
            composer.endNode();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(dashboardMetric.getLabel(), null, ThemeColors.INSTANCE.onSurface(composer, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(12), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null), composer, 0, 0, 131066);
            composer.endNode();
            String value = dashboardMetric.getValue();
            long color2 = ThemeColors.INSTANCE.onBackground(composer, 6);
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getTITLE_STYLE(), 0L, TextUnitKt.getSp(22), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(28), null, null, null, 0, 0, null, 16646141, null);
            FontWeight semiBold = FontWeight.Companion.getSemiBold();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(value, null, color2, null, 0L, null, semiBold, null, 0L, null, null, 0L, 0, false, 0, 0, null, textStyle, composer, 1572864, 0, 131002);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit renderFactor(float floatVal, float floatVal2, List list, List list2, Animatable animatable, Map map, Animatable animatable2, float floatVal3, DrawScope drawScope) {
        long val = ComposeGraphics.drawScopeSize(drawScope);
        int idx = 0;
        int index = (int) (val >> 32);
        int index2 = 0;
        float amount = Float.intBitsToFloat(index);
        long val2 = ComposeGraphics.drawScopeSize(drawScope);
        index2 = (int) (val2 & 4294967295L);
        int index3 = 0;
        float amount2 = Float.intBitsToFloat(index2);
        float amount3 = Math.min(amount, amount2) - floatVal - floatVal2;
        long val3 = ComposeGraphics.drawScopeSize(drawScope);
        index3 = (int) (val3 >> 32);
        int index4 = 0;
        float amount4 = (Float.intBitsToFloat(index3) - amount3) / 2.0F;
        long val4 = ComposeGraphics.drawScopeSize(drawScope);
        idx = 0;
        int index5 = 0;
        index4 = (int) (val4 & 4294967295L);
        float amount5 = (Float.intBitsToFloat(index4) - amount3) / 2.0F;
        long val5 = (long) Float.floatToRawIntBits(amount4);
        long val6 = (long) Float.floatToRawIntBits(amount5);
        val = ComposeUnits.offset(val5 << 32 | val6 & 4294967295L);
        float amount6 = -90.0F;
        Iterable iterable = list;
        idx = 0;
        for (Object item : iterable) {
            index5 = idx++;
            if (index5 < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            DashboardCalendarPanel.MacroSlice macroSlice = (DashboardCalendarPanel.MacroSlice) item;
            float amount7 = KotlinReflectBridge.unboxFloat(list2.get(index5)) * KotlinReflectBridge.unboxFloat(animatable.getValue());
            Animatable animatable3 = (Animatable) map.get(macroSlice.getText());
            float amount8 = animatable3 != null ? KotlinReflectBridge.unboxFloat(animatable3.getValue()) : 0.0F;
            float amount9 = 1.0F - 0.55F * KotlinReflectBridge.unboxFloat(animatable2.getValue()) * (1.0F - amount8);
            if (amount7 > floatVal3) {
                long color = ComposeGraphics.colorWithAlpha(macroSlice.getColor(), amount9);
                float amount10 = amount6 + floatVal3 / 2.0F;
                float amount11 = amount7 - floatVal3;
                long val7 = (long) Float.floatToRawIntBits(amount3);
                long val8 = (long) Float.floatToRawIntBits(amount3);
                ComposeGraphicsReflectBridge.DrawScope_drawArc_yD3GUKo$default(drawScope, color, amount10, amount11, false, val, ComposeUnits.sizeRaw(val7 << 32 | val8 & 4294967295L), 0.0F, KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", floatVal + floatVal2 * amount8, 0.0F, 0, 0, null, 30, null), null, 0, 832, null);
            }
            amount6 += amount7;
        }
        return Unit.INSTANCE;
    }

    static Unit renderContentSecondary(List list, Function1 callback, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 16;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 6;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            DashboardCalendarPanel.renderPanelItem("Activity", "Daily macro time over the last 30 days. Hover a day for details.", composer, 54);
            modifier = Modifier.Companion;
            byte sizeDp3 = 12;
            SpacerKt.Spacer(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp3)), composer, 6);
            Iterable iterable = list;
            boolean matched;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                matched = true;
            } else {
                label60: {
                    for (Object item : iterable) {
                        DashboardCalendarPanel.DailyActivity dailyActivity = (DashboardCalendarPanel.DailyActivity) item;
                        if (dailyActivity.getTime() > 0L) {
                            matched = false;
                            break label60;
                        }
                    }
                    matched = true;
                }
            }
            if (matched) {
                composer.startReplaceGroup(2105019528);
                DashboardCalendarPanel.renderPanelAltAlt("No recent macro activity", composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(2105101337);
                DashboardCalendarPanel.renderPanelSecondary(list, callback, ComposeLayout.columnWeight(columnScope, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), 1.0F, false, 2), composer, 0, 0);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderPanelImpl(List list, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1105224288);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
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
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState state2 = (MutableState) remembered;
            boolean matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(list);
            Object cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                remembered = cachedValue;
            } else {
                Iterable iterable = list;
                long val = 0L;
                for (Object item : iterable) {
                    DashboardCalendarPanel.MacroSlice macroSlice = (DashboardCalendarPanel.MacroSlice) item;
                    long timestamp = macroSlice.getTimestamp();
                    val += timestamp;
                }
                Long val2 = RangesKt.coerceAtLeast(val, 1L);
                composer2.updateRememberedValue(val2);
                remembered = val2;
            }
            long val3 = KotlinReflectBridge.unboxLong(remembered);
            DashboardCalendarPanel.renderPanelEntry(modifier, ComposableLambdaKt.rememberComposableLambda(1804617407, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContentExtra(list, val3, state2, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48 | 14 & index >> 3, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured12 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelSecondaryExtra(list, captured12, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static List collectItems(Map map) {
        LinkedHashMap map2 = new LinkedHashMap();
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            long val = KotlinReflectBridge.unboxLong(entry.getValue());
            if (val > 0L) {
                map2.put(entry.getKey(), entry.getValue());
            }
        }
        Iterable entries = map2.entrySet();
        List list = CollectionsKt.sortedWith(entries, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         Entry cmpEntry = (Entry)_cmpB2;
         Comparable cmpValue = (Long)cmpEntry.getValue();
         cmpEntry = (Entry)_cmpA2;
         Comparable cmpComparable = cmpValue;
         return ComparisonsKt.compareValues(cmpComparable, (Long)cmpEntry.getValue());
      }));
        if (list.isEmpty()) {
            return CollectionsKt.emptyList();
        } else {
            Iterable iterable = CollectionsKt.take(list, 6);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            int idx = 0;
            for (Object item : iterable) {
                int index = idx++;
                if (index < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                Entry entry2 = (Entry) item;
                list2.add(new DashboardCalendarPanel.MacroSlice((String) entry2.getKey(), KotlinReflectBridge.unboxLong(entry2.getValue()), ComposeGraphics.colorUnbox((Color) DashboardCalendarPanel.items.get(index)), null));
            }
            List list3 = (List) list2;
            Iterable iterable2 = CollectionsKt.drop(list, 6);
            long val2 = 0L;
            for (Object item2 : iterable2) {
                Entry entry3 = (Entry) item2;
                long val3 = KotlinReflectBridge.unboxLong(entry3.getValue());
                val2 += val3;
            }
            return val2 > 0L ? CollectionsKt.plus(list3, new DashboardCalendarPanel.MacroSlice("Other", val2, ComposeGraphics.colorUnbox((Color) CollectionsKt.last(DashboardCalendarPanel.items)), null)) : list3;
        }
    }

    static void renderPanelItem(String str, String str2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1012290219);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            byte sizeDp = 2;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            String text = str.toUpperCase(Locale.ROOT);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(11);
            long sp2 = TextUnitKt.getSp(14);
            FontWeight bold = FontWeight.Companion.getBold();
            long sp3 = TextUnitKt.getSp(1);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp, null, bold, null, sp3, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 102260736, 48, 128682);
            long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp4 = TextUnitKt.getSp(12);
            long sp5 = TextUnitKt.getSp(16);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color2, null, sp4, null, null, null, 0L, null, null, sp5, 0, false, 0, 0, null, body_style2, composer2, 24576 | 14 & index >> 3, 48, 129002);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelExtraA(str, str2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContentAlt(boolean flag, Function0 action, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 34;
            Modifier modifier = ComposeUiReflectBridge.ClickableKt_clickable_oSLSa3U$default(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp)), RoundedCornerShapeKt.getCircleShape()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.12F), null, 2), !flag, null, null, null, action, 14, null);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            if (flag) {
                composer.startReplaceGroup(-889902501);
                Companion = Modifier.Companion;
                byte sizeDp3 = 18;
                Companion = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp3));
                long color = ThemeColors.INSTANCE.primary(composer, 6);
                sizeDp3 = 2;
                ComposeUiReflectBridge.ProgressIndicatorKt_CircularProgressIndicator_4lLiAd8(Companion, color, ComposeUnits.dp((float) sizeDp3), 0L, 0, 0.0F, composer, 390, 56);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-889601274);
                Painter painter = ComposeImageResources.rememberIconPainter("refresh-cw", composer, 6);
                long color2 = ThemeColors.INSTANCE.onSurface(composer, 6);
                Companion = Modifier.Companion;
                byte sizeDp4 = 18;
                Modifier modifier3 = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp4));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Refresh profile", modifier3, color2, composer, 432 | Painter.$stable, 0);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderPanelData(String str, String str2, long longVal, Composer composer2, int idx) {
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
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            androidx.compose.foundation.layout.Arrangement.Horizontal spaceBetween = Arrangement.INSTANCE.getSpaceBetween();
            byte sizeDp = 54;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(spaceBetween, top, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index, 0, 131050);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp2 = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, longVal, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index >> 3 | 896 & index, 0, 131050);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanel(str, str2, longVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContentSecondary(List list, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 8;
            byte sizeDp2 = 0;
            modifier = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer, 6), 0.08F), null, 2);
            sizeDp = 1;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer, 6), 0.25F);
            sizeDp = 8;
            sizeDp2 = 0;
            modifier = ComposeGraphics.border(modifier, dpSize, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
            sizeDp = 10;
            sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            Painter painter = ComposeImageResources.rememberIconPainter("alert-triangle", composer, 6);
            long color2 = ThemeColors.INSTANCE.error(composer, 6);
            modifier = Modifier.Companion;
            byte sizeDp3 = 16;
            Modifier modifier4 = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier4, color2, composer, 432 | Painter.$stable, 0);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(KotlinStringUtils.joinToString(list, " \u00b7 "), null, ThemeColors.INSTANCE.onSurface(composer, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(11), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null), composer, 0, 0, 131066);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderPanelFallback(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(948844262);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            Modifier modifier = ClipKt.clip(Modifier.Companion, RoundedCornerShapeKt.getCircleShape());
            byte sizeDp = 1;
            modifier = ComposeGraphics.backgroundDefault(ComposeGraphics.border(modifier, ComposeUnits.dp((float) sizeDp), ComposeGraphics.colorWithAlpha(color, 0.3F), RoundedCornerShapeKt.getCircleShape()), ComposeGraphics.colorWithAlpha(color, 0.08F), null, 2);
            sizeDp = 8;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 2;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            String text = str.toUpperCase(Locale.ROOT);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(9);
            long sp2 = TextUnitKt.getSp(13);
            long sp3 = TextUnitKt.getSp(1);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp, null, null, null, sp3, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 100687872, 48, 128746);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelExtra(str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelEntry(Modifier modifier, Function3 content, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-87356815);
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
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, DashboardCalendarPanel.roundedCornerShape), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.5F), null, 2);
            byte sizeDp = 1;
            Modifier modifier3 = ComposeGraphics.border(modifier2, ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.divider(composer2, 6), DashboardCalendarPanel.roundedCornerShape);
            int index2 = 7168 & index << 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            content.invoke(BoxScopeInstance.INSTANCE, composer2, 6 | 112 & index2 >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured5 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelHelper(captured5, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelSecondary(Statistics statistics, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1206965867);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(statistics) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            DashboardCalendarPanel.DashboardMetric[] dashboardMetrics = new DashboardCalendarPanel.DashboardMetric[] { new DashboardCalendarPanel.DashboardMetric("Macro Time", DashboardCalendarPanel.resolveText(statistics.getTotalTimeMacroed()), "power", ThemeColors.INSTANCE.primary(composer2, 6), null), new DashboardCalendarPanel.DashboardMetric("Profit", statistics.getTotalProfit() == 0.0 ? "N/A" : DashboardCalendarPanel.resolveTextAltAlt(statistics.getTotalProfit()), "cube", ColorKt.Color(4294286859L), null), new DashboardCalendarPanel.DashboardMetric("EXP Gained", DashboardCalendarPanel.resolveTextAltAlt(statistics.getTotalExpGained()), "arrow-up", ColorKt.Color(4280468830L), null), new DashboardCalendarPanel.DashboardMetric("Macro Starts", DashboardCalendarPanel.resolveTextAltAlt((double) statistics.getTotalMacroStarts()), "milestone", ThemeColors.INSTANCE.secondary(composer2, 6), null), new DashboardCalendarPanel.DashboardMetric("Failsafes", DashboardCalendarPanel.resolveTextAltAlt((double) statistics.getTotalFailsafes()), "alert-triangle", ThemeColors.INSTANCE.error(composer2, 6), null) };
            List list = CollectionsKt.listOf(dashboardMetrics);
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 12;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 54;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Composer composer4 = composer2;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            composer2.startReplaceGroup(-1697545687);
            Iterable iterable = list;
            for (Object item : iterable) {
                DashboardCalendarPanel.DashboardMetric dashboardMetric = (DashboardCalendarPanel.DashboardMetric) item;
                DashboardCalendarPanel.renderPanelEntry(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), ComposableLambdaKt.rememberComposableLambda(1022900189, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContentData(dashboardMetric, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer4, 54), composer4, 48, 0);
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelEntry(statistics, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelImpl(List list, ProfileLeaderboardSummary profileLeaderboardSummary, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1515802612);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(profileLeaderboardSummary) : composer2.changedInstance(profileLeaderboardSummary)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            short mask = 300;
            byte sizeDp = 0;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp((float) mask));
            sizeDp = 12;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 54;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            DashboardCalendarPanel.renderPanelSecondaryAlt(list, ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 3.0F, false, 2), 0.0F, 1), composer2, 14 & index, 0);
            DashboardCalendarPanel.renderPanel(profileLeaderboardSummary, ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 2.0F, false, 2), 0.0F, 1), composer2, ProfileLeaderboardSummary.STABILITY_FLAGS | 14 & index >> 3, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelItem(list, profileLeaderboardSummary, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelHelper(BoxScope boxScope, long longVal, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(887108806);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(boxScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(block) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier modifier = boxScope.matchParentSize(Modifier.Companion);
            boolean flag = (index & 112) == 32;
            int index2 = 0;
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> new DashboardCalendarPanel.LayoutMeasurePolicy(longVal));
            MeasurePolicy measurePolicy = (MeasurePolicy) remembered;
            index2 = 14 & index >> 6;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            block.invoke(composer2, 14 & index3 >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelExtra(boxScope, longVal, block, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit resolveStatistics(Statistics statistics, MutableState state, MutableIntState intState, MutableState state2, List list, LazyListScope lazyListScope) {
        ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, null, null, ComposableLambdaKt.composableLambdaInstance(1261590872, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContentAlt(statistics, state, intState, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 3, null);
        ProfileDashboardData profileDashboardData = DashboardCalendarPanel.resolveEntry(state2);
        if (profileDashboardData != null) {
            List errors = profileDashboardData.getErrors();
            if (errors != null) {
                List list2 = errors;
                List list3 = !list2.isEmpty() ? list2 : null;
                if (list3 != null) {
                    List list4 = list3;
                    ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, null, null, ComposableLambdaKt.composableLambdaInstance(-1014698101, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContentEntry(list4, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 3, null);
                }
            }
        }
        if (DashboardCalendarPanel.canHandleUiState(state) && DashboardCalendarPanel.resolveEntry(state2) == null) {
            ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, null, null, DashboardCalendarPanel.EmptyDashboardSlot.INSTANCE.getPlaceholderItemSlot(), 3, null);
        } else {
            profileDashboardData = DashboardCalendarPanel.resolveEntry(state2);
            if ((profileDashboardData != null) && (!profileDashboardData.hasAnyData())) {
                ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, null, null, ComposableLambdaKt.composableLambdaInstance(1586090452, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContentAlt(intState, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 3, null);
            } else {
                if (statistics != null) {
                    ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, null, null, ComposableLambdaKt.composableLambdaInstance(-885877630, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContentItem(statistics, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 3, null);
                    ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, null, null, ComposableLambdaKt.composableLambdaInstance(-1907939143, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContentExtra(statistics, list, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 3, null);
                }
                ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, null, null, ComposableLambdaKt.composableLambdaInstance(-1426968012, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> DashboardCalendarPanel.renderContent(state2, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 3, null);
            }
        }
        return Unit.INSTANCE;
    }

    static Path resolveFilePath(List list) {
        Path path = Path_nonAndroidKt.Path();
        Path path2 = path;
        long val = ComposeUnits.offsetUnbox((Offset) CollectionsKt.first(list));
        int idx = (int) (val >> 32);
        float amount = Float.intBitsToFloat(idx);
        val = ComposeUnits.offsetUnbox((Offset) CollectionsKt.first(list));
        idx = (int) (val & 4294967295L);
        path.moveTo(amount, Float.intBitsToFloat(idx));
        int index = 1;
        for (int i = list.size(); index < i; index++) {
            long val2 = ComposeUnits.offsetUnbox((Offset) list.get(index - 1));
            long val3 = ComposeUnits.offsetUnbox((Offset) list.get(index));
            int index2 = (int) (val2 >> 32);
            float amount2 = Float.intBitsToFloat(index2);
            index2 = (int) (val3 >> 32);
            float amount3 = (amount2 + Float.intBitsToFloat(index2)) / 2.0F;
            index2 = (int) (val2 & 4294967295L);
            float amount4 = Float.intBitsToFloat(index2);
            index2 = (int) (val3 & 4294967295L);
            float amount5 = Float.intBitsToFloat(index2);
            index2 = (int) (val3 >> 32);
            float amount6 = Float.intBitsToFloat(index2);
            index2 = (int) (val3 & 4294967295L);
            path2.cubicTo(amount3, amount4, amount3, amount5, amount6, Float.intBitsToFloat(index2));
        }
        return path;
    }

    static Painter renderPanelAlt(String str, Composer composer, int idx) {
        boolean flag = (idx & 14 ^ 6) > 4 && composer.changed(str) || (idx & 6) == 4;
        Object obj = composer.rememberedValue();
        Object item;
        if (!flag && obj != Composer.Companion.getEmpty()) {
            item = obj;
        } else {
            MutableState state = ComposeStateUtils.mutableStateOf(null);
            composer.updateRememberedValue(state);
            item = state;
        }
        MutableState state2 = (MutableState) item;
        item = str;
        flag = ((idx & 14 ^ 6) > 4 && composer.changed(str) || (idx & 6) == 4) | composer.changed(state2);
        obj = composer.rememberedValue();
        Object item2;
        if (!flag && obj != Composer.Companion.getEmpty()) {
            item2 = obj;
        } else {
            item2 = new ExtendedAsyncTask(str, state2, null);
            item = str;
            Function2 block = (Function2) item2;
            composer.updateRememberedValue(block);
            item2 = block;
        }
        EffectsKt.LaunchedEffect(item, (Function2) item2, composer, 14 & idx);
        return DashboardCalendarPanel.resolvePainter(state2);
    }

    static void renderPanelSecondaryAlt(List list, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1229022647);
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
            DashboardCalendarPanel.renderPanelEntry(modifier, ComposableLambdaKt.rememberComposableLambda(-1179668568, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderContentSecondary(list, callback, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48 | 14 & index >> 6, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured11 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelSecondary(list, callback, captured11, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static List resolveItems(Statistics statistics) {
        Iterable entries = statistics.getDailyTimeMacroed().entrySet();
        int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries, 10)), 16);
        Map map = new LinkedHashMap(idx);
        for (Object item : entries) {
            Entry entry = (Entry) item;
            Pair pair = TuplesKt.to(((LocalDate) entry.getKey()).toString(), entry.getValue());
            map.put(pair.getFirst(), pair.getSecond());
        }
        Map map2 = map;
        java.time.LocalDate localDate = java.time.LocalDate.now(ZoneId.systemDefault());
        Iterable iterable = RangesKt.downTo(29, 0);
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        Iterator it = iterable.iterator();
        while (it.hasNext()) {
            int index = ((IntIterator) it).nextInt();
            java.time.LocalDate localDate2 = localDate.minusDays((long) index);
            Map map3 = (Map) map2.get(localDate2.toString());
            if (map3 == null) {
                map3 = MapsKt.emptyMap();
            }
            Map map4 = map3;
            list.add(new DashboardCalendarPanel.DailyActivity(localDate2, CollectionsKt.sumOfLong(map4.values()), map4));
        }
        return (List) list;
    }

    static Map resolveEntries(Statistics statistics) {
        String str = java.time.LocalDate.now(ZoneId.systemDefault()).toString();
        Iterable entries = statistics.getDailyTimeMacroed().entrySet();
        Iterator it = entries.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                Entry entry = (Entry) item;
                if (!Objects.equals(((LocalDate) entry.getKey()).toString(), str)) {
                    continue;
                }
                obj = item;
                break;
            }
        obj = (Entry) obj != null ? (Map) ((Entry) obj).getValue() : null;
        if (obj == null) {
            obj = MapsKt.emptyMap();
        }
        return ((java.util.Map)(obj));
    }

    static Unit renderPanel(Function0 action, BoxScope boxScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(boxScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = boxScope.align(Modifier.Companion, Alignment.Companion.getCenter());
            Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
            byte sizeDp = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical vertical = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, centerHorizontally, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Profile data is unavailable", null, ThemeColors.INSTANCE.onBackground(composer, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer, 6, 0, 131066);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Check your connection and try again.", null, ThemeColors.INSTANCE.onSurface(composer, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, NebulaTypography.INSTANCE.getBODY_STYLE(), composer, 6, 0, 131066);
            RouteDropdownMenu.renderPanel("Retry", "refresh-cw", true, action, false, composer, 438, 16);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderPanelSecondaryAlt(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-199674052);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            String text = str.toUpperCase(Locale.ROOT);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(9);
            long sp2 = TextUnitKt.getSp(12);
            FontWeight bold = FontWeight.Companion.getBold();
            long sp3 = TextUnitKt.getSp(0.8);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp, null, bold, null, sp3, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 102260736, 48, 128682);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelSecondary(str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelAltAlt(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1399251367);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp = 54;
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(13), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777213, null), composer2, 14 & index, 0, 131066);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelAltAlt(str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContentAlt(Statistics statistics, MutableState state, MutableIntState intState, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Statistics statistics2 = statistics;
            boolean flag = DashboardCalendarPanel.canHandleUiState(state);
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                boolean matched = flag;
                Function0 action = () -> DashboardCalendarPanel.resolveMutableIntSecondary(intState);
                statistics2 = statistics;
                flag = matched;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = obj;
            }
            DashboardCalendarPanel.renderPanelState(statistics2, flag, (Function0) item, composer, 384);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static String resolveText(long longVal) {
        if (longVal <= 0L) {
            return "0m";
        } else {
            long val = longVal / (long) '\uea60';
            long val2 = val / (long) 1440;
            long val3 = val / (long) 60 % (long) 24;
            long val4 = val % (long) 60;
            List listBuilder = CollectionsKt.createListBuilder();
            if (val2 > 0L) {
                listBuilder.add(val2 + "d");
            }
            if (val3 > 0L) {
                listBuilder.add(val3 + "h");
            }
            if (val4 > 0L || listBuilder.isEmpty()) {
                listBuilder.add(val4 + "m");
            }
            return KotlinStringUtils.joinToString(CollectionsKt.take(CollectionsKt.build(listBuilder), 2), " ");
        }
    }

    static Unit findItems(List list, MutableState state, String str) {
        Iterable iterable = list;
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                ProfileChangelog profileChangelog = (ProfileChangelog) item;
                if (!Objects.equals(profileChangelog.getId().toString(), str)) {
                    continue;
                }
                obj = item;
                break;
            }
        DashboardCalendarPanel.updateUiStateItem(state, (ProfileChangelog) obj != null ? ((ProfileChangelog) obj).getId() : null);
        return Unit.INSTANCE;
    }

    static void renderPanelExtra(Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-317012043);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            short mask = 220;
            DashboardCalendarPanel.renderPanelEntry(ComposeLayout.height(modifier, ComposeUnits.dp((float) mask)), ComposableLambdaKt.rememberComposableLambda(1003971574, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> DashboardCalendarPanel.renderPanel(action, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> DashboardCalendarPanel.renderPanelHelper(action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
