package zip.nebula.client.feature.mining.hotm;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.FloatState;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.PrimitiveSnapshotStateKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.TransformOrigin;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.IntrinsicMeasureScope;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.text.input.VisualTransformation;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.CircularList;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;

/** Extracted helper routines for {@link HotmTreePlannerView}. */
final class HotmTreePlannerViewSections {
    private HotmTreePlannerViewSections() {}

    static void renderSectionEntry(HotmPlannerConfig hotmPlannerConfig, Function1 callback, Function1 callback2, Function0 action, Composer composer2, int idx) {
        boolean flag = false;
        composer2 = composer2.startRestartGroup(-98850793);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(hotmPlannerConfig) : composer2.changedInstance(hotmPlannerConfig)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(hotmPlannerConfig.getHotmPlannerAlt());
                composer2.updateRememberedValue(state);
                item = state;
            } else {
                item = obj;
            }
            MutableState state2 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(hotmPlannerConfig.getHotmPlannerAlt()));
            MutableState state4 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(HotmPlannerTab.LIBRARY));
            MutableState state6 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(HotmSummaryCategory.MITHRIL));
            MutableState state8 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> PrimitiveSnapshotStateKt.mutableFloatStateOf(1.0F));
            obj = (MutableFloatState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(true));
            MutableState state10 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState state12 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf("10"));
            MutableState state14 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state16 = (MutableState) item;
            Object cachedValue = composer2.rememberedValue();
            int index2 = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state17 = ComposeStateUtils.mutableStateOf(HotmTreePlannerView.computeHotmPlannerConfigPrimary(state4).getText());
                composer2.updateRememberedValue(state17);
                item = state17;
            } else {
                item = cachedValue;
            }
            MutableState state18 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state20 = (MutableState) item;
            index2 = 0;
            Object cachedValue2 = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                MutableState state21 = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(state21);
                item = state21;
            } else {
                item = cachedValue2;
            }
            MutableState state22 = (MutableState) item;
            index2 = 0;
            Object cachedValue3 = composer2.rememberedValue();
            byte sizeDp = 0;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                MutableState state23 = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());
                composer2.updateRememberedValue(state23);
                item = state23;
            } else {
                item = cachedValue3;
            }
            MutableState state24 = (MutableState) item;
            HotmPlan hotmPlan = HotmTreePlannerView.computeHotmPlannerConfigPrimary(state4).getHotmPlan();
            index2 = HotmTreePlannerView.resolveCountForHotmPlan(hotmPlan);
            List items2 = hotmPlan.getItems();
            Iterable values = HotmTreePlannerView.computeHotmPlannerConfigPrimary(state4).getPresetOverrides().values();
            boolean matched2;
            if (values instanceof Collection && ((Collection) values).isEmpty()) {
                matched2 = true;
            } else {
                Iterator it = values.iterator();
                matched2 = true;
                while (it.hasNext()) {
                    Object item2 = it.next();
                    HotmPlan hotmPlan2 = (HotmPlan) item2;
                    if (!hotmPlan2.getItems().isEmpty()) {
                        matched2 = false;
                        break;
                    }
                }
            }
            label485: {
                if (matched2) {
                    Iterable customPlans = HotmTreePlannerView.computeHotmPlannerConfigPrimary(state4).getCustomPlans();
                    boolean matched3;
                    if (customPlans instanceof Collection && ((Collection) customPlans).isEmpty()) {
                        matched3 = true;
                    } else {
                        Iterator it2 = customPlans.iterator();
                        matched3 = true;
                        while (it2.hasNext()) {
                            Object item3 = it2.next();
                            HotmSavedPlan hotmSavedPlan = (HotmSavedPlan) item3;
                            if (!hotmSavedPlan.getPlan().getItems().isEmpty()) {
                                matched3 = false;
                                break;
                            }
                        }
                    }
                    if (matched3) {
                        flag = true;
                        break label485;
                    }
                }
                flag = false;
            }
            matched = flag;
            item = HotmTreePlannerView.computeHotmTransferMode(state22) != null;
            boolean matched4 = false;
            Object cachedValue4 = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item4;
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                Boolean boolVal2 = (Boolean) item;
                Function1 callback3 = disposableEffectScope -> HotmTreePlannerView.computeDisposableEffectResult(state22, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope);
                item = boolVal2;
                composer2.updateRememberedValue(callback3);
                item4 = callback3;
            } else {
                item4 = cachedValue4;
            }
            EffectsKt.DisposableEffect(item, (Function1) item4, composer2, 48);
            item = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            sizeDp = 40;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 28;
            Modifier modifier = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp));
            Alignment center = Alignment.Companion.getCenter();
            sizeDp2 = 54;
            matched4 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched4);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            item = Modifier.Companion;
            short mask = 1540;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxSize(ComposeLayout.widthIn((Modifier) item, 0.0F, ComposeUnits.dp((float) mask), 1), 0.0F, 1), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            byte sizeDp3 = 1;
            Modifier modifier3 = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp3), ThemeColors.INSTANCE.divider(composer2, 6), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE());
            byte sizeDp4 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp5 = 58;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp5));
            sizeDp5 = 20;
            float dpSize2 = ComposeUnits.dp((float) sizeDp5);
            sizeDp5 = 12;
            Modifier modifier5 = ComposeLayout.paddingLTRB((Modifier) item, dpSize2, 0.0F, ComposeUnits.dp((float) sizeDp5), 0.0F, 10);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp6 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            Horizontal horizontal = horizontalOrVertical;
            short mask2 = 438;
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            int index3 = 112 & mask2 << 3;
            int index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier7 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            byte sizeDp7 = 12;
            HorizontalOrVertical horizontalOrVertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
            Horizontal horizontal2 = horizontalOrVertical2;
            short mask3 = 432;
            MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer2, 14 & mask3 >> 3 | 112 & mask3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier7);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            Painter painter = ComposeImageResources.rememberIconPainter("tree", composer2, 6);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            item = Modifier.Companion;
            byte sizeDp8 = 18;
            Modifier modifier9 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp8));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier9, color, composer2, 432 | Painter.$stable, 0);
            HotmTreePlannerView.renderSectionAlt("Auto HOTM Upgrader", NebulaTypography.INSTANCE.getTITLE_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(20), null, null, 1, composer2, 1575942, 48);
            item = Modifier.Companion;
            byte sizeDp9 = 16;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp9));
            byte sizeDp10 = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp10)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F), null, 2), composer2, 0);
            HotmTreePlannerView.renderSectionAlt(HotmTreePlannerView.computeHotmPlannerTab(state6) == HotmPlannerTab.LIBRARY ? "Choose a plan for the macro to follow." : "Build the upgrade path in the order you want it followed.", NebulaTypography.INSTANCE.getSUBTITLE_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(13), ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2), null, 1, composer2, 1575936, 32);
            composer2.endNode();
            item = "Export";
            Object cachedValue5 = composer2.rememberedValue();
            if (cachedValue5 == Composer.Companion.getEmpty()) {
                String text = "Export";
                item4 = ((kotlin.jvm.functions.Function0) () -> HotmTreePlannerView.onUiStateFallback(state22));
                item = text;
                Function0 action2 = (Function0) item4;
                composer2.updateRememberedValue(action2);
                item4 = action2;
            } else {
                item4 = cachedValue5;
            }
            NebulaUiPrimitives.renderSection((String) item, (Function0) item4, null, "arrow-up", null, false, composer2, 3126, 52);
            item = "Import";
            Object cachedValue6 = composer2.rememberedValue();
            if (cachedValue6 == Composer.Companion.getEmpty()) {
                String text2 = "Import";
                item4 = ((kotlin.jvm.functions.Function0) () -> HotmTreePlannerView.onUiStateSecondary(state24, state22));
                item = text2;
                Function0 action3 = (Function0) item4;
                composer2.updateRememberedValue(action3);
                item4 = action3;
            } else {
                item4 = cachedValue6;
            }
            NebulaUiPrimitives.renderSection((String) item, (Function0) item4, null, "arrow-down", null, false, composer2, 3126, 52);
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            item = "Save";
            boolean matched5 = (index & 112) == 32 | (index & 7168) == 2048;
            Object cachedValue7 = composer2.rememberedValue();
            if (!matched5 && cachedValue7 != Composer.Companion.getEmpty()) {
                item4 = cachedValue7;
            } else {
                String text3 = "Save";
                item4 = ((kotlin.jvm.functions.Function0) () -> HotmTreePlannerView.onFunction(callback, action, state4));
                item = text3;
                Function0 action4 = (Function0) item4;
                composer2.updateRememberedValue(action4);
                item4 = action4;
            }
            NebulaUiPrimitives.renderSection((String) item, (Function0) item4, null, "check", Primary, matched, composer2, 27654, 4);
            item = Modifier.Companion;
            byte sizeDp11 = 4;
            SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp11)), composer2, 6);
            NebulaUiPrimitives.renderSectionAlt("x", "Close without saving", action, null, false, false, false, 0.0F, 0.0F, composer2, 54 | 896 & index >> 3, 504);
            composer2.endNode();
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            if (HotmTreePlannerView.computeHotmPlannerTab(state6) == HotmPlannerTab.LIBRARY) {
                composer2.startReplaceGroup(1388867977);
                item = HotmTreePlannerView.computeHotmPlannerConfigPrimary(state4);
                item4 = ComposeStateUtils.remember(composer2, () -> (Function1) (hotmPresetPlanType -> HotmTreePlannerView.onUiStateAlt(state4, state12, state16, state20, state18, (HotmPresetPlanType) hotmPresetPlanType)));
                item4 = (Function1) item4;
                Object remembered = ComposeStateUtils.remember(composer2, () -> (Function1) (hotmPresetPlanType -> HotmTreePlannerView.onUiStateExtra(state4, state12, state16, state20, state18, state6, (HotmPresetPlanType) hotmPresetPlanType)));
                remembered = (Function1) remembered;
                Object remembered2 = ComposeStateUtils.remember(composer2, () -> (Function1) (str -> HotmTreePlannerView.onUiStateExtra(state4, state12, state16, state20, state18, (java.lang.String) str)));
                remembered2 = (Function1) remembered2;
                Object remembered3 = ComposeStateUtils.remember(composer2, () -> (Function1) (str -> HotmTreePlannerView.onUiState(state4, state12, state16, state20, state18, state6, (java.lang.String) str)));
                remembered3 = (Function1) remembered3;
                Object remembered4 = ComposeStateUtils.remember(composer2, () -> (Function0) (() -> HotmTreePlannerView.onUiStatePrimary(state4, state12, state16, state20, state18, state6)));
                HotmTreePlannerView.renderSection((HotmPlannerConfig) item, (Function1) item4, (Function1) remembered, (Function1) remembered2, (Function1) remembered3, (Function0) remembered4, ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1), composer2, 224688 | HotmPlannerConfig.COMPOSE_STABILITY, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1389779253);
                item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                sizeDp5 = 60;
                item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp5));
                sizeDp5 = 16;
                modifier5 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp5), 0.0F, 2);
                Vertical centerVertically3 = Alignment.Companion.getCenterVertically();
                sizeDp6 = 8;
                HorizontalOrVertical horizontalOrVertical3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
                Horizontal horizontal3 = horizontalOrVertical3;
                mask2 = 438;
                measurePolicy3 = RowKt.rowMeasurePolicy(horizontal3, centerVertically3, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
                index3 = 112 & mask2 << 3;
                index4 = 896 & index3 << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
                rowScope = RowScopeInstance.INSTANCE;
                ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
                item = "Plans";
                horizontalOrVertical2 = (HorizontalOrVertical) composer2.rememberedValue();
                if (horizontalOrVertical2 == Composer.Companion.getEmpty()) {
                    String text4 = "Plans";
                    item4 = ((kotlin.jvm.functions.Function0) () -> HotmTreePlannerView.onUiState(state12, state16, state20, state6));
                    item = text4;
                    Function0 action6 = (Function0) item4;
                    composer2.updateRememberedValue(action6);
                    item4 = action6;
                } else {
                    item4 = horizontalOrVertical2;
                }
                NebulaUiPrimitives.renderSection((String) item, (Function0) item4, null, "chevron-left", Ghost, false, composer2, 27702, 36);
                item = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                byte sizeDp12 = 4;
                modifier7 = ComposeLayout.paddingLTRB((Modifier) item, ComposeUnits.dp((float) sizeDp12), 0.0F, 0.0F, 0.0F, 14);
                byte sizeDp13 = 2;
                androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp13));
                byte sizeDp14 = 48;
                androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy5 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp14 >> 3 | 112 & sizeDp14 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, modifier7);
                if (HotmTreePlannerView.matchesUiState(state16)) {
                    composer2.startReplaceGroup(228799693);
                    item = HotmTreePlannerView.resolveLabelForUiState(state18);
                    Object cachedValue8 = composer2.rememberedValue();
                    if (cachedValue8 == Composer.Companion.getEmpty()) {
                        String text5 = (String) item;
                        item4 = ((kotlin.jvm.functions.Function1) str -> HotmTreePlannerView.onUiStatePrimary(state18, (java.lang.String) str));
                        item = text5;
                        Function1 callback18 = (Function1) item4;
                        composer2.updateRememberedValue(callback18);
                        item4 = callback18;
                    } else {
                        item4 = cachedValue8;
                    }
                    item4 = (Function1) item4;
                    Modifier Companion = Modifier.Companion;
                    short mask4 = 300;
                    Companion = ComposeLayout.fillMaxWidth(ComposeLayout.widthIn(Companion, 0.0F, ComposeUnits.dp((float) mask4), 1), 0.0F, 1);
                    String text6 = "Plan name";
                    Object item5 = null;
                    boolean matched6 = false;
                    boolean matched7 = false;
                    TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                    byte sizeDp15 = 0;
                    Object item6 = null;
                    Object item7 = null;
                    Object item8 = null;
                    Object item9 = null;
                    cachedValue8 = composer2.rememberedValue();
                    Object item10;
                    if (cachedValue8 == Composer.Companion.getEmpty()) {
                        Object item11 = null;
                        Object item12 = null;
                        Object item13 = null;
                        Object item14 = null;
                        byte sizeDp16 = 0;
                        TextStyle textStyle = body_medium_style;
                        boolean matched8 = false;
                        boolean matched9 = false;
                        Object item15 = null;
                        String text7 = "Plan name";
                        Modifier modifier11 = Companion;
                        Function1 callback19 = (Function1) item4;
                        String text8 = (String) item;
                        Function0 action7 = () -> HotmTreePlannerView.onUiStatePrimary(state18, state4, state16);
                        item = text8;
                        item4 = callback19;
                        Companion = modifier11;
                        text6 = text7;
                        item5 = item15;
                        matched6 = matched9;
                        matched7 = matched8;
                        body_medium_style = textStyle;
                        sizeDp15 = sizeDp16;
                        item6 = item14;
                        item7 = item13;
                        item8 = item12;
                        item9 = item11;
                        composer2.updateRememberedValue(action7);
                        item10 = action7;
                    } else {
                        item10 = cachedValue8;
                    }
                    NebulaUiPrimitives.renderSection((String) item, (Function1) item4, Companion, text6, (String) item5, matched6, matched7, body_medium_style, sizeDp15, (KeyboardOptions) item6, (VisualTransformation) item7, (FocusRequester) item8, (Function2) item9, (Function0) item10, composer2, 3504, 3072, 8048);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(229306450);
                    HotmTreePlannerView.renderSectionAlt(HotmTreePlannerView.computeHotmPlannerConfigPrimary(state4).getText(), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(15), null, null, 1, composer2, 1575936, 48);
                    composer2.endReplaceGroup();
                }
                item = !items2.isEmpty() ? (String) CollectionsKt.first(items2) : (HotmTreePlannerView.computeHotmPlannerConfigPrimary(state4).getPreset() == HotmPresetPlanType.CUSTOM ? index2 + " planned actions \u00b7 Custom plan" : (HotmTreePlannerView.computeHotmPlannerConfigPrimary(state4).isConfigReady() ? index2 + " planned actions \u00b7 Modified preset" : index2 + " planned actions \u00b7 Built-in preset"));
                item4 = NebulaTypography.INSTANCE.getBODY_STYLE();
                long val;
                if (!items2.isEmpty()) {
                    composer2.startReplaceGroup(1947084855);
                    long color2 = ThemeColors.INSTANCE.error(composer2, 6);
                    composer2.endReplaceGroup();
                    val = color2;
                } else {
                    composer2.startReplaceGroup(1947085630);
                    long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                    composer2.endReplaceGroup();
                    val = color3;
                }
                HotmTreePlannerView.renderSectionAlt((String) item, (TextStyle) item4, val, TextUnitKt.getSp(12), null, null, 1, composer2, 1575936, 48);
                composer2.endNode();
                if (HotmTreePlannerView.computeHotmPlannerConfigPrimary(state4).getPreset() == HotmPresetPlanType.CUSTOM) {
                    composer2.startReplaceGroup(112970034);
                    if (HotmTreePlannerView.matchesUiState(state16)) {
                        composer2.startReplaceGroup(112999639);
                        ButtonStyleVariant Primary2 = ButtonStyleVariant.Primary;
                        boolean matched10 = !StringsKt.isBlank(HotmTreePlannerView.resolveLabelForUiState(state18));
                        item = "Done";
                        Object cachedValue9 = composer2.rememberedValue();
                        if (cachedValue9 == Composer.Companion.getEmpty()) {
                            String text9 = "Done";
                            item4 = ((kotlin.jvm.functions.Function0) () -> HotmTreePlannerView.onUiState(state18, state4, state16));
                            item = text9;
                            Function0 action8 = (Function0) item4;
                            composer2.updateRememberedValue(action8);
                            item4 = action8;
                        } else {
                            item4 = cachedValue9;
                        }
                        NebulaUiPrimitives.renderSection((String) item, (Function0) item4, null, "check", Primary2, matched10, composer2, 27702, 4);
                        composer2.endReplaceGroup();
                    } else {
                        composer2.startReplaceGroup(113390270);
                        item = "Rename";
                        Object cachedValue10 = composer2.rememberedValue();
                        if (cachedValue10 == Composer.Companion.getEmpty()) {
                            String text10 = "Rename";
                            item4 = ((kotlin.jvm.functions.Function0) () -> HotmTreePlannerView.onUiStatePrimary(state4, state18, state16, state20));
                            item = text10;
                            Function0 action9 = (Function0) item4;
                            composer2.updateRememberedValue(action9);
                            item4 = action9;
                        } else {
                            item4 = cachedValue10;
                        }
                        NebulaUiPrimitives.renderSection((String) item, (Function0) item4, null, "pencil", null, false, composer2, 3126, 52);
                        String text11 = HotmTreePlannerView.matchesUiStateFallback(state20) ? "Confirm" : "Delete";
                        ButtonStyleVariant Danger = ButtonStyleVariant.Danger;
                        item = text11;
                        Object cachedValue11 = composer2.rememberedValue();
                        if (cachedValue11 == Composer.Companion.getEmpty()) {
                            item4 = ((kotlin.jvm.functions.Function0) () -> HotmTreePlannerView.onUiState(state20, state4, state12, state16, state18, state6));
                            item = text11;
                            Function0 action10 = (Function0) item4;
                            composer2.updateRememberedValue(action10);
                            item4 = action10;
                        } else {
                            item4 = cachedValue11;
                        }
                        NebulaUiPrimitives.renderSection((String) item, (Function0) item4, null, "trash-2", Danger, false, composer2, 27696, 36);
                        composer2.endReplaceGroup();
                    }
                    composer2.endReplaceGroup();
                } else if (HotmTreePlannerView.computeHotmPlannerConfigPrimary(state4).isConfigReady()) {
                    composer2.startReplaceGroup(114574408);
                    item = "Reset preset";
                    Object cachedValue12 = composer2.rememberedValue();
                    if (cachedValue12 == Composer.Companion.getEmpty()) {
                        String text12 = "Reset preset";
                        item4 = ((kotlin.jvm.functions.Function0) () -> HotmTreePlannerView.onUiState(state4, state12, state16, state20, state18));
                        item = text12;
                        Function0 action11 = (Function0) item4;
                        composer2.updateRememberedValue(action11);
                        item4 = action11;
                    } else {
                        item4 = cachedValue12;
                    }
                    NebulaUiPrimitives.renderSection((String) item, (Function0) item4, null, "refresh-cw", null, false, composer2, 3126, 52);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(114727207);
                    composer2.endReplaceGroup();
                }
                if (!HotmTreePlannerView.matchesUiState(state16)) {
                    composer2.startReplaceGroup(114787874);
                    if (HotmTreePlannerView.computeHotmPlannerTab(state6) == HotmPlannerTab.ORDER) {
                        composer2.startReplaceGroup(114826903);
                        item = Modifier.Companion;
                        byte sizeDp17 = 4;
                        SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp17)), composer2, 6);
                        item = "Continue building";
                        Object cachedValue13 = composer2.rememberedValue();
                        if (cachedValue13 == Composer.Companion.getEmpty()) {
                            String text13 = "Continue building";
                            item4 = ((kotlin.jvm.functions.Function0) () -> HotmTreePlannerView.onUiStateNext(state6));
                            item = text13;
                            Function0 action12 = (Function0) item4;
                            composer2.updateRememberedValue(action12);
                            item4 = action12;
                        } else {
                            item4 = cachedValue13;
                        }
                        NebulaUiPrimitives.renderSection((String) item, (Function0) item4, null, "tree", null, false, composer2, 3126, 52);
                        composer2.endReplaceGroup();
                    } else if (index2 > 0) {
                        composer2.startReplaceGroup(115065882);
                        item = Modifier.Companion;
                        byte sizeDp18 = 4;
                        SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp18)), composer2, 6);
                        item = "Review plan";
                        Object cachedValue14 = composer2.rememberedValue();
                        if (cachedValue14 == Composer.Companion.getEmpty()) {
                            String text14 = "Review plan";
                            item4 = ((kotlin.jvm.functions.Function0) () -> HotmTreePlannerView.onUiStatePrimaryAlt(state12, state6));
                            item = text14;
                            Function0 action13 = (Function0) item4;
                            composer2.updateRememberedValue(action13);
                            item4 = action13;
                        } else {
                            item4 = cachedValue14;
                        }
                        NebulaUiPrimitives.renderSection((String) item, (Function0) item4, null, "list-ordered", null, false, composer2, 3126, 52);
                        composer2.endReplaceGroup();
                    } else {
                        composer2.startReplaceGroup(115508903);
                        composer2.endReplaceGroup();
                    }
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(115530727);
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
                if (HotmTreePlannerView.computeHotmPlannerTab(state6) == HotmPlannerTab.BUILD) {
                    composer2.startReplaceGroup(1394796727);
                    item = hotmPlan;
                    item4 = HotmTreePlannerView.resolveHotmPerkIdForUiState(state12);
                    boolean matched11 = HotmTreePlannerView.matchesUiStatePrimary(state10);
                    String text15 = HotmTreePlannerView.resolveLabelForUiStatePrimary(state14);
                    float amount = HotmTreePlannerView.resolveRatioForProgressState((MutableFloatState) obj);
                    boolean matched12 = false;
                    Object cachedValue15 = composer2.rememberedValue();
                    Object item16;
                    if (cachedValue15 == Composer.Companion.getEmpty()) {
                        float amount2 = amount;
                        String text16 = text15;
                        boolean matched13 = matched11;
                        HotmPerkId hotmPerkId2 = (HotmPerkId) item4;
                        final androidx.compose.runtime.MutableFloatState captured27 = (MutableFloatState) obj;
                        Function1 callback20 = number -> HotmTreePlannerView.onProgressState(captured27, ((java.lang.Number) number).floatValue());
                        item = hotmPlan;
                        item4 = hotmPerkId2;
                        matched11 = matched13;
                        text15 = text16;
                        amount = amount2;
                        composer2.updateRememberedValue(callback20);
                        item16 = callback20;
                    } else {
                        item16 = cachedValue15;
                    }
                    item16 = (Function1) item16;
                    matched12 = composer2.changedInstance(hotmPlan);
                    Object remembered5 = ComposeStateUtils.remember(composer2, matched12, () -> (Function1) (hotmPerkId -> HotmTreePlannerView.onHotmPlan(hotmPlan, state12, state10, state14, (HotmPerkId) hotmPerkId)));
                    remembered5 = (Function1) remembered5;
                    matched12 = false;
                    Object remembered6 = ComposeStateUtils.remember(composer2, () -> (Function0) (() -> HotmTreePlannerView.onUiStateAux(state12)));
                    remembered6 = (Function0) remembered6;
                    matched12 = false;
                    Object remembered7 = ComposeStateUtils.remember(composer2, () -> (Function1) (boolVal -> HotmTreePlannerView.onUiStateAlt(state10, ((java.lang.Boolean) boolVal).booleanValue())));
                    remembered7 = (Function1) remembered7;
                    matched12 = false;
                    Object remembered8 = ComposeStateUtils.remember(composer2, () -> (Function1) (str -> HotmTreePlannerView.onUiState(state14, (java.lang.String) str)));
                    remembered8 = (Function1) remembered8;
                    matched12 = composer2.changedInstance(hotmPlan);
                    Object remembered9 = ComposeStateUtils.remember(composer2, matched12, () -> (Function2) ((intVal, boolVal) -> HotmTreePlannerView.onUiStateAlt(state12, hotmPlan, state4, state14, state8, (java.lang.Integer) intVal, ((java.lang.Boolean) boolVal).booleanValue())));
                    HotmTreePlannerView.renderSection((HotmPlan) item, (HotmPerkId) item4, matched11, text15, amount, (Function1) item16, (Function1) remembered5, (Function0) remembered6, (Function1) remembered7, (Function1) remembered8, (Function2) remembered9, ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1), composer2, 918749184 | HotmPlan.COMPOSE_STABILITY, 0, 0);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1396313619);
                    item = hotmPlan;
                    item4 = HotmTreePlannerView.computeHotmSummaryCategory(state8);
                    List list = items2;
                    Object cachedValue16 = composer2.rememberedValue();
                    Object item17;
                    if (cachedValue16 == Composer.Companion.getEmpty()) {
                        HotmSummaryCategory hotmSummaryCategory2 = (HotmSummaryCategory) item4;
                        Function1 callback36 = hotmSummaryCategory -> HotmTreePlannerView.onUiStateExtra(state8, (HotmSummaryCategory) hotmSummaryCategory);
                        item = hotmPlan;
                        item4 = hotmSummaryCategory2;
                        list = items2;
                        composer2.updateRememberedValue(callback36);
                        item17 = callback36;
                    } else {
                        item17 = cachedValue16;
                    }
                    item17 = (Function1) item17;
                    Object remembered10 = ComposeStateUtils.remember(composer2, () -> new HotmTreePlannerView.SetPlanRef(state4));
                    HotmTreePlannerView.renderSectionAlt((HotmPlan) item, (HotmSummaryCategory) item4, list, (Function1) item17, (Function1) remembered10, ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1), composer2, 27648 | HotmPlan.COMPOSE_STABILITY, 0);
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            HotmTransferMode hotmTransferMode = HotmTreePlannerView.computeHotmTransferMode(state22);
            switch(hotmTransferMode) {
                case null:
                    composer2.startReplaceGroup(2003716867);
                    composer2.endReplaceGroup();
                    break;
                case EXPORT:
                    composer2.startReplaceGroup(-905201105);
                    item = HotmTreePlannerView.computeHotmPlannerConfigPrimary(state4);
                    boolean matched14 = false;
                    boolean matched15 = false;
                    Object cachedValue17 = composer2.rememberedValue();
                    boolean matched16 = false;
                    if (cachedValue17 == Composer.Companion.getEmpty()) {
                        HotmPlannerConfig hotmPlannerConfig7 = (HotmPlannerConfig) item;
                        Function0 action18 = () -> HotmTreePlannerView.onUiStateExtra(state22);
                        item = hotmPlannerConfig7;
                        composer2.updateRememberedValue(action18);
                        item4 = action18;
                    } else {
                        item4 = cachedValue17;
                    }
                    HotmPlanSharingCodec.renderSection((HotmPlannerConfig) item, (Function0) item4, composer2, 48 | HotmPlannerConfig.COMPOSE_STABILITY);
                    composer2.endReplaceGroup();
                    break;
                case IMPORT:
                    composer2.startReplaceGroup(-905198234);
                    item = HotmTreePlannerView.resolveItemsForUiState(state24);
                    boolean matched17 = (index & 896) == 256;
                    boolean matched18 = false;
                    Object cachedValue18 = composer2.rememberedValue();
                    boolean matched19 = false;
                    if (!matched17 && cachedValue18 != Composer.Companion.getEmpty()) {
                        item4 = cachedValue18;
                    } else {
                        List list3 = (List) item;
                        KFunction importPlansRef = new HotmTreePlannerView.ImportPlansRef(callback2, state4, state2, state12, state16, state20, state18, state6);
                        item = list3;
                        composer2.updateRememberedValue(importPlansRef);
                        item4 = importPlansRef;
                    }
                    item4 = (Function1) item4;
                    matched17 = false;
                    matched18 = false;
                    Object cachedValue19 = composer2.rememberedValue();
                    boolean matched20 = false;
                    Object item18;
                    if (cachedValue19 == Composer.Companion.getEmpty()) {
                        Function1 callback38 = (Function1) item4;
                        List list4 = (List) item;
                        Function0 action19 = () -> HotmTreePlannerView.onUiStateSecondary(state22);
                        item = list4;
                        item4 = callback38;
                        composer2.updateRememberedValue(action19);
                        item18 = action19;
                    } else {
                        item18 = cachedValue19;
                    }
                    HotmPlanSharingCodec.renderSection((List) item, (Function1) item4, (Function0) item18, composer2, 384);
                    composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentState(hotmPlannerConfig, callback, callback2, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, List list, Function1 callback, Function1 callback2, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1296594399);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(hotmPlan) : composer2.changedInstance(hotmPlan)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(hotmSummaryCategory.ordinal()) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback2) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(modifier) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            if ((defaultFlags & 32) != 0) {
                modifier = Modifier.Companion;
            }
            Iterable entries = HotmSummaryCategory.getEntries();
            Collection list2 = new ArrayList();
            for (Object item : entries) {
                HotmSummaryCategory hotmSummaryCategory2 = (HotmSummaryCategory) item;
                if (hotmSummaryCategory2 == HotmSummaryCategory.UNLOCKS ? !hotmPlan.getUnlocks().isEmpty() : !hotmPlan.resolveItems(hotmSummaryCategory2.getHotmPowderType()).isEmpty()) {
                    list2.add(item);
                }
            }
            List list3 = (List) list2;
            HotmSummaryCategory hotmSummaryCategory3 = list3.contains(hotmSummaryCategory) ? hotmSummaryCategory : null;
            HotmSummaryCategory hotmSummaryCategory4 = hotmSummaryCategory3;
            if (hotmSummaryCategory3 == null) {
                hotmSummaryCategory4 = (HotmSummaryCategory) CollectionsKt.firstOrNull(list3);
            }
            HotmSummaryCategory hotmSummaryCategory5 = hotmSummaryCategory4;
            hotmSummaryCategory4 = hotmSummaryCategory5;
            boolean matched = composer2.changed(hotmSummaryCategory5 == null ? -1 : hotmSummaryCategory5.ordinal()) | (index & 112) == 32 | (index & 7168) == 2048;
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item3;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item3 = obj;
            } else {
                Function2 hotmSummaryCategoryTask = new HotmTreePlannerView.HotmSummaryCategoryTask(hotmSummaryCategory5, hotmSummaryCategory, callback, null);
                hotmSummaryCategory4 = hotmSummaryCategory5;
                composer2.updateRememberedValue(hotmSummaryCategoryTask);
                item3 = hotmSummaryCategoryTask;
            }
            EffectsKt.LaunchedEffect(hotmSummaryCategory4, (Function2) item3, composer2, 0);
            Modifier modifier2 = ComposeGraphics.backgroundDefault(modifier, ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            sizeDp = 0;
            Horizontal start = Arrangement.INSTANCE.getStart();
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, top, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier Companion = Modifier.Companion;
            short mask = 280;
            byte sizeDp2 = 0;
            Modifier modifier4 = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxHeight(ComposeLayout.width(Companion, ComposeUnits.dp((float) mask)), 0.0F, 1), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            byte sizeDp3 = 20;
            sizeDp2 = 0;
            Modifier modifier5 = ComposeLayout.paddingAll(modifier4, ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top2 = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top2, start2, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            int index2 = 112 & sizeDp4 << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            HotmTreePlannerView.renderSectionAlt("Plan order", NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(15), null, null, 0, composer2, 3078, 112);
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp5 = 2;
            byte sizeDp6 = 0;
            SpacerKt.Spacer(ComposeLayout.height(Companion2, ComposeUnits.dp((float) sizeDp5)), composer2, 6);
            HotmTreePlannerView.renderSectionAlt("Each resource has its own priority queue. Choose one to review or reorder it.", NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3078, 112);
            Modifier Companion3 = Modifier.Companion;
            sizeDp5 = 20;
            sizeDp6 = 0;
            SpacerKt.Spacer(ComposeLayout.height(Companion3, ComposeUnits.dp((float) sizeDp5)), composer2, 6);
            item3 = Modifier.Companion;
            sizeDp5 = 4;
            sizeDp6 = 0;
            NebulaUiPrimitives.renderSection("Queues", ComposeLayout.paddingLTRB((Modifier) item3, ComposeUnits.dp((float) sizeDp5), 0.0F, 0.0F, 0.0F, 14), composer2, 54, 0);
            Modifier Companion4 = Modifier.Companion;
            sizeDp5 = 8;
            sizeDp6 = 0;
            SpacerKt.Spacer(ComposeLayout.height(Companion4, ComposeUnits.dp((float) sizeDp5)), composer2, 6);
            sizeDp6 = 2;
            int index4 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            byte sizeDp7 = 48;
            byte sizeDp8 = 0;
            Modifier Companion5 = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start3 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical, start3, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            int index5 = 112 & sizeDp7 << 3;
            short mask2 = 0;
            int index6 = 896 & index5 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion5);
            int index7 = 0;
            Composer composer6 = composer2;
            composer2.startReplaceGroup(215862841);
            Iterable iterable = list3;
            for (Object item2 : iterable) {
                HotmSummaryCategory hotmSummaryCategory6 = (HotmSummaryCategory) item2;
                int index8 = hotmSummaryCategory6 == HotmSummaryCategory.UNLOCKS ? hotmPlan.getUnlocks().size() : hotmPlan.resolveItems(hotmSummaryCategory6.getHotmPowderType()).size();
                hotmSummaryCategory4 = hotmSummaryCategory6;
                int index9 = index8;
                boolean matched2 = hotmSummaryCategory6 == hotmSummaryCategory5;
                boolean matched3 = (index & 7168) == 2048 | composer2.changed(hotmSummaryCategory6.ordinal());
                Object cachedValue = composer6.rememberedValue();
                Object item4;
                if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                    item4 = cachedValue;
                } else {
                    boolean matched4 = matched2;
                    Function0 action = () -> HotmTreePlannerView.onFunction(callback, hotmSummaryCategory6);
                    hotmSummaryCategory4 = hotmSummaryCategory6;
                    index9 = index8;
                    matched2 = matched4;
                    composer6.updateRememberedValue(action);
                    item4 = action;
                }
                HotmTreePlannerView.renderSection(hotmSummaryCategory4, index9, matched2, (Function0) item4, composer6, 0);
            }
            composer6.endReplaceGroup();
            composer2.endNode();
            SpacerKt.Spacer(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            HotmTreePlannerView.renderSectionAlt(hotmPlan, composer2, HotmPlan.COMPOSE_STABILITY | 14 & index);
            composer2.endNode();
            HotmTreePlannerView.renderSection(composer2, 0);
            Modifier modifier8 = ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            sizeDp3 = 24;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 20;
            sizeDp2 = 0;
            Modifier modifier9 = ComposeLayout.paddingHV(modifier8, dpSize, ComposeUnits.dp((float) sizeDp3));
            sizeDp2 = 16;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            sizeDp4 = 48;
            start2 = Alignment.Companion.getStart();
            measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical2, start2, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            index2 = 112 & sizeDp4 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier9);
            columnScope = ColumnScopeInstance.INSTANCE;
            if (hotmSummaryCategory5 == null) {
                composer2.startReplaceGroup(123886685);
                NebulaUiPrimitives.renderSectionAlt("list-ordered", "Nothing to review yet", "Continue building the plan to add unlocks or level targets.", ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), null, composer2, 438, 16);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(124249633);
                long val = HotmTreePlannerView.computeTimestampAlt(hotmSummaryCategory5);
                index4 = hotmSummaryCategory5 == HotmSummaryCategory.UNLOCKS ? hotmPlan.getUnlocks().size() : hotmPlan.resolveItems(hotmSummaryCategory5.getHotmPowderType()).size();
                Modifier modifier10 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                Vertical centerVertically = Alignment.Companion.getCenterVertically();
                sizeDp8 = 12;
                HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp8));
                Horizontal horizontal = horizontalOrVertical;
                short mask3 = 438;
                mask2 = 0;
                MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask3 >> 3 | 112 & mask3 >> 3);
                int index10 = 112 & mask3 << 3;
                index7 = 896 & index10 << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier10);
                RowScope rowScope2 = RowScopeInstance.INSTANCE;
                Modifier Companion6 = Modifier.Companion;
                byte sizeDp9 = 36;
                byte sizeDp10 = 0;
                Modifier modifier12 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Companion6, ComposeUnits.dp((float) sizeDp9)), NebulaUiPrimitives.getCORNER_SHAPE()), ComposeGraphics.colorWithAlpha(val, 0.12F), null, 2);
                Alignment center = Alignment.Companion.getCenter();
                byte sizeDp11 = 48;
                boolean matched5 = false;
                MeasurePolicy measurePolicy5 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched5);
                int index11 = 112 & sizeDp11 << 3;
                int index12 = 896 & index11 << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, modifier12);
                Painter painter = ComposeImageResources.rememberIconPainter("list-ordered", composer2, 6);
                Modifier Companion7 = Modifier.Companion;
                byte sizeDp12 = 16;
                Modifier modifier14 = ComposeLayout.size(Companion7, ComposeUnits.dp((float) sizeDp12));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier14, val, composer2, 432 | Painter.$stable, 0);
                composer2.endNode();
                Modifier modifier15 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
                sizeDp10 = 2;
                matched5 = false;
                androidx.compose.foundation.layout.Arrangement.Vertical vertical3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp10));
                sizeDp11 = 48;
                androidx.compose.ui.Alignment.Horizontal start4 = Alignment.Companion.getStart();
                measurePolicy5 = ColumnKt.columnMeasurePolicy(vertical3, start4, composer2, 14 & sizeDp11 >> 3 | 112 & sizeDp11 >> 3);
                index11 = 112 & sizeDp11 << 3;
                index12 = 896 & index11 << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, modifier15);
                HotmTreePlannerView.renderSectionAlt(hotmSummaryCategory5.getLabel() + " queue", NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(15), null, null, 0, composer2, 3072, 112);
                HotmTreePlannerView.renderSectionAlt(hotmSummaryCategory5 == HotmSummaryCategory.UNLOCKS ? "Top items are attempted first when tokens are available. Use the arrows to change priority." : "Targets run from top to bottom as " + hotmSummaryCategory5.getLabel() + " Powder becomes available. Use the arrows to reorder.", NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3072, 112);
                composer2.endNode();
                NebulaUiPrimitives.renderSection(index4 + " items", val, null, composer2, 0, 4);
                composer2.endNode();
                HotmPerkDetailPanel.renderSection(hotmPlan, hotmSummaryCategory5, callback2, ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1), composer2, HotmPlan.COMPOSE_STABILITY | 14 & index | 896 & index >> 6, 0);
                composer2.endReplaceGroup();
            }
            String str = (String) CollectionsKt.firstOrNull(list);
            if (str == null) {
                composer2.startReplaceGroup(126171942);
                composer2.endReplaceGroup();
                hotmSummaryCategory4 = null;
            } else {
                composer2.startReplaceGroup(126171943);
                Modifier modifier16 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
                sizeDp8 = 8;
                HorizontalOrVertical horizontalOrVertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp8));
                Horizontal horizontal2 = horizontalOrVertical2;
                mask2 = 438;
                MeasurePolicy measurePolicy6 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
                index6 = 112 & mask2 << 3;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy6, modifier16);
                Painter painter2 = ComposeImageResources.rememberIconPainter("alert-triangle", composer2, 6);
                long color = ThemeColors.INSTANCE.error(composer2, 6);
                Modifier Companion8 = Modifier.Companion;
                byte sizeDp13 = 14;
                Modifier modifier18 = ComposeLayout.size(Companion8, ComposeUnits.dp((float) sizeDp13));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter2, null, modifier18, color, composer2, 432 | Painter.$stable, 0);
                HotmTreePlannerView.renderSectionAlt(str, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.error(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3072, 112);
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured26 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContent(hotmPlan, hotmSummaryCategory, list, callback, callback2, captured26, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void processHotmPlan(HotmPlan hotmPlan, HotmPerkId hotmPerkId, boolean flag, String str, Function0 action, Function1 callback, Function1 callback2, Function2 block, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        int index3 = 0;
        Object obj = null;
        Object item = null;
        boolean matched = false;
        boolean matched2 = false;
        composer2 = composer2.startRestartGroup(1175060693);
        int index4 = idx;
        if ((idx & 6) == 0) {
            index4 = idx | (((idx & 8) == 0 ? composer2.changed(hotmPlan) : composer2.changedInstance(hotmPlan)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index4 |= composer2.changed(hotmPerkId == null ? -1 : hotmPerkId.ordinal()) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index4 |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index4 |= composer2.changed(str) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index4 |= composer2.changedInstance(action) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index4 |= composer2.changedInstance(callback) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index4 |= composer2.changedInstance(callback2) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index4 |= composer2.changedInstance(block) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            index4 |= 100663296;
        } else if ((idx & 100663296) == 0) {
            index4 |= composer2.changed(modifier) ? 67108864 : 33554432;
        }
        if (composer2.shouldExecute((index4 & 38347923) != 38347922, index4 & 1)) {
            if ((defaultFlags & 256) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier modifier2 = ComposeGraphics.backgroundDefault(modifier, ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            byte sizeDp = 20;
            byte sizeDp2 = 0;
            Modifier modifier3 = ComposeLayout.paddingAll(modifier2, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 16;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;
            composer2.startReplaceGroup(1066428087);
            if (hotmPerkId == null) {
                composer2.startReplaceGroup(1066295902);
                byte sizeDp4 = 4;
                androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
                byte sizeDp5 = 48;
                Modifier Companion = Modifier.Companion;
                androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical2, start2, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion);
                Vertical centerVertically = Alignment.Companion.getCenterVertically();
                byte sizeDp6 = 8;
                Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
                short mask = 432;
                Modifier Companion2 = Modifier.Companion;
                MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion2);
                Painter painter = ComposeImageResources.rememberIconPainter("crosshair", composer2, 6);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                modifier2 = Modifier.Companion;
                byte sizeDp7 = 15;
                Modifier modifier7 = ComposeLayout.size(modifier2, ComposeUnits.dp((float) sizeDp7));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier7, color, composer2, 432 | Painter.$stable, 0);
                HotmTreePlannerView.renderSectionAlt("Choose a perk", NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(15), null, null, 0, composer2, 3078, 112);
                composer2.endNode();
                HotmTreePlannerView.renderSectionAlt("Select a perk on the tree to add an unlock or level target to this plan.", NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3078, 112);
                composer2.endNode();
                HotmTreePlannerView.renderSectionAlt(hotmPlan, composer2, HotmPlan.COMPOSE_STABILITY | 14 & index4);
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1067057975);
                composer2.endReplaceGroup();
                Modifier modifier8 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                Vertical top = Alignment.Companion.getTop();
                short mask2 = 390;
                int index5 = 0;
                Horizontal start3 = Arrangement.INSTANCE.getStart();
                MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(start3, top, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier8);
                RowScope rowScope = RowScopeInstance.INSTANCE;
                Modifier modifier10 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                byte sizeDp8 = 2;
                androidx.compose.foundation.layout.Arrangement.Vertical vertical3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp8));
                byte sizeDp9 = 48;
                androidx.compose.ui.Alignment.Horizontal start4 = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy5 = ColumnKt.columnMeasurePolicy(vertical3, start4, composer2, 14 & sizeDp9 >> 3 | 112 & sizeDp9 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, modifier10);
                HotmTreePlannerView.renderSectionAlt(hotmPerkId.getLabelPrimary(), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(15), null, null, 0, composer2, 3072, 112);
                String text;
                if (hotmPerkId == HotmPerkId.CORE_OF_THE_MOUNTAIN) {
                    text = "Tier 5 \u00b7 Max 10 \u00b7 Mixed powder";
                } else {
                    String text2;
                    label282: {
                        index3 = hotmPerkId.getCount();
                        Integer index = hotmPerkId.getIndex();
                        if (index != null) {
                            int index6 = index.intValue();
                            int index7 = index3;
                            HotmPowderType hotmPowderType = hotmPerkId.getHotmPowderType();
                            String text3 = " \u00b7 Max " + index6 + " \u00b7 " + (hotmPowderType != null ? hotmPowderType.getLabel() : null) + " Powder";
                            index3 = index7;
                            text2 = text3;
                            if (text3 != null) {
                                break label282;
                            }
                        }
                        text2 = " \u00b7 Token unlock";
                    }
                    String text4 = text2;
                    int index8 = index3;
                    text = "Tier " + index8 + text4;
                }
                HotmTreePlannerView.renderSectionAlt(text, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3072, 112);
                composer2.endNode();
                byte sizeDp10 = 28;
                float dpSize = ComposeUnits.dp((float) sizeDp10);
                byte sizeDp11 = 13;
                NebulaUiPrimitives.renderSectionAlt("x", "Close", action, null, false, false, false, dpSize, ComposeUnits.dp((float) sizeDp11), composer2, 113246262 | 896 & index4 >> 6, 120);
                composer2.endNode();
                NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
                if (hotmPerkId == HotmPerkId.CORE_OF_THE_MOUNTAIN) {
                    composer2.startReplaceGroup(1068011194);
                    HotmTreePlannerView.renderSectionAlt("Core progression", "Level 1 is free. Levels 2\u20133 use Mithril, 4\u20137 Gemstone, and 8\u201310 Glacite. Add targets between other perks in each powder queue.", 0L, composer2, 54, 4);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1068192823);
                    composer2.endReplaceGroup();
                }
                Integer intVal;
                label275: {
                    obj = hotmPlan.resolveItemsAlt(hotmPerkId);
                    Integer intVal2 = (Integer) CollectionsKt.maxOrNull(((Iterable<Comparable>)(((Iterable)(obj)))));
                    item = intVal2 != null ? intVal2 : 0;
                    matched = hotmPerkId == HotmPerkId.CORE_OF_THE_MOUNTAIN;
                    intVal = StringsKt.toIntOrNull(str);
                    if (intVal != null) {
                        Integer index2 = hotmPerkId.getIndex();
                        index5 = index2 != null ? index2 : 0;
                        int index9 = intVal;
                        if (((1 <= index9) && (index9 <= index5)) && (matched ? !((CircularList)(obj)).contains(intVal) : intVal > ((Number) item).intValue())) {
                            matched2 = true;
                            break label275;
                        }
                    }
                    matched2 = false;
                }
                boolean matched3 = matched2;
                boolean matched4 = hotmPlan.getUnlocks().contains(hotmPerkId.getLabel());
                boolean matched5 = hotmPerkId.getIndex() == null ? !matched4 : matched3;
                boolean matched6 = !matched4 && hotmPerkId.getIndex() != null;
                boolean matched7 = hotmPerkId.getIndex() != null && (matched ? CollectionsKt.distinct(((Iterable)(obj))).size() < 10 : ((Number) item).intValue() < hotmPerkId.getIndex());
                final boolean captured1 = matched;
                final int captured2 = ((Number)(item)).intValue();
                final java.util.List captured3 = ((java.util.List)(obj));
                final java.lang.Integer captured4 = intVal;
                NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(-803084622, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> HotmTreePlannerView.composeContent(matched4, hotmPerkId, matched6, callback, flag, matched7, captured1, captured2, matched3, captured3, captured4, str, callback2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48, 1);
                if (!matched7 && hotmPerkId.getIndex() != null) {
                    composer2.startReplaceGroup(1071151618);
                    HotmTreePlannerView.renderSectionAlt("Maximum target reached", "Your plan already takes " + hotmPerkId.getLabelPrimary() + " to level " + hotmPerkId.getIndex() + ".", ThemeColors.INSTANCE.primary(composer2, 6), composer2, 6, 0);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1071387063);
                    composer2.endReplaceGroup();
                }
                SpacerKt.Spacer(ComposeLayout.columnWeight(columnScope2, Modifier.Companion, 1.0F, false, 2), composer2, 0);
                if (matched5) {
                    composer2.startReplaceGroup(1071470453);
                    ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
                    Modifier modifier12 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                    String text5 = "Add to plan";
                    boolean matched8 = (index4 & 29360128) == 8388608 | composer2.changed(intVal) | (index4 & 112) == 32 | composer2.changed(matched4) | (index4 & 896) == 256;
                    Object rememberedAction = composer2.rememberedValue();
                    Object item2;
                    if (!matched8 && rememberedAction != Composer.Companion.getEmpty()) {
                        item2 = rememberedAction;
                    } else {
                        String text6 = "Add to plan";
                        final java.lang.Integer captured5 = intVal;
                        item2 = ((kotlin.jvm.functions.Function0) () -> HotmTreePlannerView.onFunction(block, captured5, matched4, flag, hotmPerkId));
                        text5 = text6;
                        Function0 action2 = (Function0) item2;
                        composer2.updateRememberedValue(action2);
                        item2 = action2;
                    }
                    NebulaUiPrimitives.renderSection(text5, (Function0) item2, modifier12, "plus", Primary, false, composer2, 28038, 32);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1071877607);
                    Modifier modifier13 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                    NebulaUiPrimitives.renderSection("Choose another perk", action, modifier13, "chevron-left", null, false, composer2, 3462 | 112 & index4 >> 9, 48);
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured6 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentAlt(hotmPlan, hotmPerkId, flag, str, action, callback, callback2, block, captured6, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(String str, String str2, String str3, boolean flag, boolean flag2, boolean flag3, String str4, Function0 action, Function0 action2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(622857457);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str3) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(flag) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(flag2) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(flag3) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changed(str4) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(action) ? 8388608 : 4194304;
        }
        if ((idx & 100663296) == 0) {
            index |= composer2.changedInstance(action2) ? 67108864 : 33554432;
        }
        if (composer2.shouldExecute((index & 38347923) != 38347922, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                flag2 = false;
            }
            if ((defaultFlags & 32) != 0) {
                flag3 = false;
            }
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            short mask = 152;
            byte sizeDp = 0;
            modifier = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, ComposeUnits.dp((float) mask)), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            long val;
            if (flag) {
                composer2.startReplaceGroup(1565577315);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1565578268);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            modifier = ComposeGraphics.backgroundDefault(modifier, val, null, 2);
            byte sizeDp2 = 1;
            sizeDp = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(1565580803);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.5F);
                composer2.endReplaceGroup();
                val2 = color2;
            } else {
                composer2.startReplaceGroup(1565581944);
                long color3 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            modifier = ComposeGraphics.border(modifier, dpSize, val2, NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE());
            sizeDp2 = 16;
            sizeDp = 0;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp2));
            sizeDp = 8;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp3 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Modifier modifier4 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp4 = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            Horizontal horizontal = horizontalOrVertical;
            short mask2 = 438;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            int index2 = 112 & mask2 << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            modifier = Modifier.Companion;
            byte sizeDp5 = 30;
            Modifier modifier6 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp5)), NebulaUiPrimitives.getCORNER_SHAPE()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.12F), null, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp6 = 48;
            byte sizeDp7 = 0;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(center, ((sizeDp7) != 0));
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier6);
            Painter painter = ComposeImageResources.rememberIconPainter(str4, composer2, 14 & index >> 18);
            long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
            modifier = Modifier.Companion;
            byte sizeDp8 = 15;
            Modifier modifier8 = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp8));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier8, color4, composer2, 432 | Painter.$stable, 0);
            composer2.endNode();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            if (flag) {
                composer2.startReplaceGroup(-1901120520);
                long color5 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color5;
            } else {
                composer2.startReplaceGroup(-1901119530);
                long color6 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color6;
            }
            HotmTreePlannerView.renderSectionAlt(str, body_medium_style, val2, TextUnitKt.getSp(14), ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), null, 1, composer2, 1575936 | 14 & index, 32);
            if (flag3) {
                composer2.startReplaceGroup(-1901113923);
                NebulaUiPrimitives.renderSection("Needs attention", ThemeColors.INSTANCE.error(composer2, 6), null, composer2, 6, 4);
                composer2.endReplaceGroup();
            } else if (flag2) {
                composer2.startReplaceGroup(-1901111395);
                NebulaUiPrimitives.renderSection("Modified", ThemeColors.INSTANCE.primary(composer2, 6), null, composer2, 6, 4);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1195150839);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            HotmTreePlannerView.renderSectionAlt(str2, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 2, composer2, 1575936 | 14 & index >> 3, 48);
            SpacerKt.Spacer(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            modifier4 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp4 = 6;
            horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            Horizontal horizontal2 = horizontalOrVertical;
            mask2 = 438;
            measurePolicy2 = RowKt.rowMeasurePolicy(horizontal2, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            index2 = 112 & mask2 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            rowScope = RowScopeInstance.INSTANCE;
            Painter painter2 = ComposeImageResources.rememberIconPainter("list-ordered", composer2, 6);
            long color7 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            modifier = Modifier.Companion;
            sizeDp6 = 13;
            Modifier modifier9 = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp6));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter2, null, modifier9, color7, composer2, 432 | Painter.$stable, 0);
            HotmTreePlannerView.renderSectionAlt(str3, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), null, 1, composer2, 1575936 | 14 & index >> 6, 32);
            if (flag) {
                composer2.startReplaceGroup(-1347854509);
                modifier = ComposeLayout.height(Modifier.Companion, NebulaUiPrimitives.getFACTOR());
                byte sizeDp9 = 8;
                Modifier modifier10 = ComposeLayout.paddingHVDefault(modifier, ComposeUnits.dp((float) sizeDp9), 0.0F, 2);
                Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
                sizeDp7 = 6;
                HorizontalOrVertical horizontalOrVertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
                Horizontal horizontal3 = horizontalOrVertical2;
                short mask3 = 432;
                MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(horizontal3, centerVertically2, composer2, 14 & mask3 >> 3 | 112 & mask3 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier10);
                Painter painter3 = ComposeImageResources.rememberIconPainter("check", composer2, 6);
                long color8 = ThemeColors.INSTANCE.primary(composer2, 6);
                modifier = Modifier.Companion;
                byte sizeDp10 = 13;
                Modifier modifier12 = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp10));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter3, null, modifier12, color8, composer2, 432 | Painter.$stable, 0);
                HotmTreePlannerView.renderSectionAlt("In use", NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.primary(composer2, 6), TextUnitKt.getSp(13), null, null, 0, composer2, 3078, 112);
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1347340374);
                ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
                NebulaUiPrimitives.renderSection("Use plan", action, null, null, Primary, false, composer2, 24582 | 112 & index >> 18, 44);
                composer2.endReplaceGroup();
            }
            NebulaUiPrimitives.renderSection("Edit", action2, null, "pencil", null, false, composer2, 3078 | 112 & index >> 21, 52);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean captured23 = flag2;
            final boolean captured24 = flag3;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContent(str, str2, str3, flag, captured23, captured24, str4, action, action2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(HotmPlanSettingState hotmPlanSettingState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-536200310);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(hotmPlanSettingState) : composer2.changedInstance(hotmPlanSettingState)) ? 4 : 2);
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
            androidx.compose.runtime.State state = hotmPlanSettingState.observeAsState(composer2, HotmPlanSettingState.COMPOSE_STABILITY | 14 & index);
            Object obj = composer2.rememberedValue();
            Object item3;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state2 = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state2);
                item3 = state2;
            } else {
                item3 = obj;
            }
            MutableState state3 = (MutableState) item3;
            Object cachedValue = composer2.rememberedValue();
            short mask = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item3 = mutableInteractionSource;
            } else {
                item3 = cachedValue;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item3;
            androidx.compose.runtime.State state4 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            obj = HotmTreePlannerView.items;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault((Iterable) obj, 10));
            for (Object item : ((Iterable)(obj))) {
                HotmPresetPlanType hotmPresetPlanType = (HotmPresetPlanType) item;
                list.add(new HotmTreePlannerView.HotmPlanChoice(hotmPresetPlanType.getLabel(), hotmPresetPlanType));
            }
            item3 = (List) list;
            obj = HotmTreePlannerView.computeHotmPlannerConfigAlt(state).getCustomPlans();
            Collection collection = (Collection) item3;
            list = new ArrayList(CollectionsKt.collectionSizeOrDefault((Iterable) obj, 10));
            for (Object item2 : ((Iterable)(obj))) {
                HotmSavedPlan hotmSavedPlan = (HotmSavedPlan) item2;
                list.add(new HotmTreePlannerView.HotmPlanChoice(hotmSavedPlan.getName(), HotmPresetPlanType.CUSTOM, hotmSavedPlan.getId()));
            }
            List list2 = CollectionsKt.plus(collection, (List) list);
            long val;
            if (!HotmTreePlannerView.matchesUiStateSecondary(state3) && !HotmTreePlannerView.matchesSnakeMessageSecondary(state4)) {
                composer2.startReplaceGroup(107598301);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(107596892);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color2;
            }
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            androidx.compose.runtime.State state5 = AnimateAsStateKt.animateFloatAsState(HotmTreePlannerView.matchesUiStateSecondary(state3) ? 180.0F : 0.0F, ComposeInteraction.tween(120, 0, null, 6), 0.0F, null, null, composer2, 48, 28);
            mask = 320;
            Modifier modifier2 = ComposeLayout.width(modifier, ComposeUnits.dp((float) mask));
            byte sizeDp = 8;
            Horizontal horizontal = ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(Arrangement.INSTANCE, ComposeUnits.dp((float) sizeDp), Alignment.Companion.getEnd());
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask2 = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Modifier modifier4 = ComposeLayout.width(Modifier.Companion, HotmTreePlannerView.RATIO);
            byte sizeDp2 = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            item3 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE()), HotmTreePlannerView.computeTimestampSecondary((androidx.compose.runtime.State) obj), null, 2);
            Object mutableInteractionSource3 = mutableInteractionSource2;
            Object item4 = null;
            boolean matched2 = false;
            Object item5 = null;
            Object item6 = null;
            byte sizeDp3 = 0;
            Object cachedValue2 = composer2.rememberedValue();
            short mask3 = 0;
            Object item7;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Object item8 = null;
                Object item9 = null;
                boolean matched3 = false;
                Object item10 = null;
                Modifier modifier6 = (Modifier) item3;
                Function0 action = () -> HotmTreePlannerView.onUiStatePrimary(state3);
                item3 = modifier6;
                mutableInteractionSource3 = mutableInteractionSource2;
                item4 = item10;
                matched2 = matched3;
                item5 = item9;
                item6 = item8;
                composer2.updateRememberedValue(action);
                item7 = action;
            } else {
                item7 = cachedValue2;
            }
            item3 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable((Modifier) item3, ((MutableInteractionSource) mutableInteractionSource3), (Indication) item4, matched2, (String) item5, (Role) item6, (Function0) item7, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp4 = 12;
            sizeDp3 = 0;
            Modifier modifier7 = ComposeLayout.paddingHVDefault((Modifier) item3, ComposeUnits.dp((float) sizeDp4), 0.0F, 2);
            sizeDp3 = 8;
            Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            mask3 = 432;
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer2, 14 & mask3 >> 3 | 112 & mask3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier7);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            HotmTreePlannerView.renderSectionAlt(HotmTreePlannerView.computeHotmPlannerConfigAlt(state).getText(), NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(13), ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), null, 1, composer2, 1575936, 32);
            Painter painter = ComposeImageResources.rememberIconPainter("chevron-down", composer2, 6);
            long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            item3 = Modifier.Companion;
            byte sizeDp5 = 10;
            boolean matched4 = false;
            item3 = ComposeLayout.size((Modifier) item3, ComposeUnits.dp((float) sizeDp5));
            matched4 = composer2.changed(state5);
            Object cachedValue3 = composer2.rememberedValue();
            if (!matched4 && cachedValue3 != Composer.Companion.getEmpty()) {
                mutableInteractionSource3 = cachedValue3;
            } else {
                Modifier modifier9 = (Modifier) item3;
                Function1 callback = graphicsLayerScope -> HotmTreePlannerView.onSnakeMessage(state5, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                item3 = modifier9;
                Object callback2 = callback;
                composer2.updateRememberedValue(callback2);
                mutableInteractionSource3 = ((callback2));
            }
            Modifier modifier10 = GraphicsLayerModifierKt.graphicsLayer((Modifier) item3, (Function1) mutableInteractionSource3);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Choose HOTM plan", modifier10, color3, composer2, 48 | Painter.$stable, 0);
            composer2.endNode();
            boolean matched5 = HotmTreePlannerView.matchesUiStateSecondary(state3);
            cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                boolean matched6 = matched5;
                Object action2 = (kotlin.jvm.functions.Function0) (() -> HotmTreePlannerView.onUiState(state3));
                matched5 = matched6;
                composer2.updateRememberedValue(action2);
                mutableInteractionSource3 = ((action2));
            } else {
                mutableInteractionSource3 = cachedValue2;
            }
            NebulaDropdownMenu.renderSection(matched5, (Function0) mutableInteractionSource3, HotmTreePlannerView.RATIO, 0.0F, 0L, null, null, ComposableLambdaKt.rememberComposableLambda(-1905183059, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> HotmTreePlannerView.composeContentExtra(list2, hotmPlanSettingState, state, state3, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 12583344, 120);
            composer2.endNode();
            item3 = "Open Planner";
            boolean matched7 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(hotmPlanSettingState);
            matched = false;
            Object cachedValue4 = composer2.rememberedValue();
            if (!matched7 && cachedValue4 != Composer.Companion.getEmpty()) {
                mutableInteractionSource3 = cachedValue4;
            } else {
                String str = "Open Planner";
                Function0 action3 = () -> HotmTreePlannerView.onContext(hotmPlanSettingState);
                item3 = str;
                Object action4 = action3;
                composer2.updateRememberedValue(action4);
                mutableInteractionSource3 = ((action4));
            }
            NebulaUiPrimitives.renderSection((String) item3, (Function0) mutableInteractionSource3, null, null, null, false, composer2, 6, 60);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured14 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContent(hotmPlanSettingState, captured14, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(String str, TextStyle textStyle, long longVal, long longVal2, Modifier modifier, TextAlign textAlign, int idx, Composer composer2, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-58722367);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(str) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(textStyle) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(longVal) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changed(longVal2) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((changed & 24576) == 0) {
            index |= composer2.changed(modifier) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((changed & 196608) == 0) {
            index |= composer2.changed(textAlign) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((changed & 1572864) == 0) {
            index |= composer2.changed(idx) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 32) != 0) {
                textAlign = null;
            }
            if ((defaultFlags & 64) != 0) {
                idx = Integer.MAX_VALUE;
            }
            float amount = 1.3F;
            ComposeTextUnitReflectBridge.TextUnitKt_checkArithmetic__R2X_6o(longVal2);
            long val = TextUnitKt.pack(ComposeTextUnitReflectBridge.TextUnit_getRawType_impl(longVal2), ComposeTextUnitReflectBridge.TextUnit_getValue_impl(longVal2) * amount);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier, longVal, null, longVal2, null, null, null, 0L, null, textAlign, val, index2, false, idx, 0, null, textStyle, composer2, 14 & index | 112 & index >> 9 | 896 & index | 57344 & index << 3, 384 | 14 & index >> 15 | 57344 & index >> 6 | 29360128 & index << 18, 107496);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured15 = modifier;
            final androidx.compose.ui.text.style.TextAlign captured16 = textAlign;
            final int captured17 = idx;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentAlt(str, textStyle, longVal, longVal2, captured15, captured16, captured17, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
