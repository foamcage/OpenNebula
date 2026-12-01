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
final class HotmTreePlannerViewComponents {
    private HotmTreePlannerViewComponents() {}

    static Unit composeContent(Set set, long longVal, long longVal2, HotmPerkId hotmPerkId, Function1 callback, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(boxWithConstraintsScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            byte sizeDp = 32;
            byte sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            float amount = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxWithConstraintsScope);
            byte sizeDp3 = 0;
            float dpSize2 = ComposeUnits.dp(amount - dpSize + 0.0F);
            byte sizeDp4 = 48;
            sizeDp3 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp4);
            sizeDp3 = 0;
            float dpSize4 = ComposeUnits.dp(dpSize2 - dpSize3 + 0.0F);
            sizeDp4 = 7;
            sizeDp3 = 0;
            Dp dp = ComposeUnits.dpBox(ComposeUnits.dp(dpSize4 / (float) sizeDp4 + 0.0F));
            sizeDp2 = 68;
            byte sizeDp5 = 0;
            Object dp2 = ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp2));
            sizeDp2 = 96;
            sizeDp5 = 0;
            float amount2 = ComposeUnits.dpUnbox((Dp) RangesKt.coerceIn(dp, ((Dp) dp2), ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp2))));
            float amount3 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(boxWithConstraintsScope);
            sizeDp3 = 45;
            byte sizeDp6 = 0;
            float dpSize5 = ComposeUnits.dp((float) sizeDp3);
            sizeDp6 = 0;
            float dpSize6 = ComposeUnits.dp(amount3 - dpSize5 + 0.0F);
            sizeDp3 = 10;
            sizeDp6 = 0;
            dp = ComposeUnits.dpBox(ComposeUnits.dp(dpSize6 / (float) sizeDp3 + 0.0F));
            sizeDp5 = 32;
            byte sizeDp7 = 0;
            dp2 = ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp5));
            sizeDp5 = 46;
            sizeDp7 = 0;
            float amount4 = ComposeUnits.dpUnbox((Dp) RangesKt.coerceIn(dp, ((Dp) dp2), ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp5))));
            float amount5 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxWithConstraintsScope);
            byte sizeDp8 = 0;
            float dpSize7 = ComposeUnits.dp(amount5 - dpSize + 0.0F);
            sizeDp8 = 0;
            float dpSize8 = ComposeUnits.dp(dpSize7 - amount2 + 0.0F);
            sizeDp6 = 6;
            sizeDp8 = 0;
            dp = ComposeUnits.dpBox(ComposeUnits.dp(dpSize8 / (float) sizeDp6 + 0.0F));
            sizeDp7 = 120;
            byte sizeDp9 = 0;
            float amount6 = ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtMost(dp, ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp7))));
            float amount7 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(boxWithConstraintsScope);
            byte sizeDp10 = 0;
            float dpSize9 = ComposeUnits.dp(amount7 - amount4 + 0.0F);
            sizeDp8 = 9;
            sizeDp10 = 0;
            dp = ComposeUnits.dpBox(ComposeUnits.dp(dpSize9 / (float) sizeDp8 + 0.0F));
            sizeDp9 = 66;
            float amount8 = ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtMost(dp, ComposeUnits.dpBox(ComposeUnits.dp((float) sizeDp9))));
            sizeDp10 = 6;
            byte sizeDp11 = 0;
            float dpSize10 = ComposeUnits.dp(amount6 * (float) sizeDp10 + 0.0F);
            sizeDp11 = 0;
            float dpSize11 = ComposeUnits.dp(dpSize10 + amount2 + 0.0F);
            sizeDp11 = 9;
            float dpSize12 = ComposeUnits.dp(amount8 * (float) sizeDp11 + 0.0F);
            float dpSize13 = ComposeUnits.dp(dpSize12 + amount4 + 0.0F);
            float amount9 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxWithConstraintsScope);
            float dpSize14 = ComposeUnits.dp(amount9 - dpSize + 0.0F);
            float dpSize15 = ComposeUnits.dp(dpSize14 - dpSize11 + 0.0F);
            byte sizeDp12 = 2;
            float dpSize16 = ComposeUnits.dp(dpSize15 / (float) sizeDp12 + 0.0F);
            byte sizeDp13 = 0;
            float dpSize17 = ComposeUnits.dp(dpSize + dpSize16 + 0.0F);
            float amount10 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(boxWithConstraintsScope);
            float dpSize18 = ComposeUnits.dp(amount10 - dpSize13 + 0.0F);
            sizeDp13 = 2;
            float dpSize19 = ComposeUnits.dp(dpSize18 / (float) sizeDp13 + 0.0F);
            Modifier modifier = boxWithConstraintsScope.matchParentSize(Modifier.Companion);
            boolean matched = composer.changedInstance(set) | composer.changed(dpSize17) | composer.changed(amount6) | composer.changed(amount2) | composer.changed(dpSize19) | composer.changed(amount8) | composer.changed(amount4) | composer.changed(longVal) | composer.changed(longVal2);
            Object obj = composer.rememberedValue();
            if (!matched && obj != Composer.Companion.getEmpty()) {
                dp2 = obj;
            } else {
                Modifier modifier2 = modifier;
                Function1 callback2 = drawScope -> HotmTreePlannerView.onItemSet(set, dpSize17, amount6, amount2, dpSize19, amount8, amount4, longVal, longVal2, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope);
                modifier = modifier2;
                Object callback3 = callback2;
                composer.updateRememberedValue(callback3);
                dp2 = ((callback3));
            }
            CanvasKt.Canvas(modifier, (kotlin.jvm.functions.Function1)(dp2), composer, 0);
            composer.startReplaceGroup(-115996244);
            Iterable intRange = new IntRange(1, 10);
            matched = false;
            Iterator it = intRange.iterator();
            while (it.hasNext()) {
                int index2 = ((IntIterator) it).nextInt();
                Modifier Companion = Modifier.Companion;
                int index3 = 10 - index2;
                float dpSize20 = ComposeUnits.dp(amount8 * (float) index3 + 0.0F);
                boolean matched2 = false;
                Modifier modifier3 = ComposeLayout.height(ComposeLayout.width(ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(Companion, 0.0F, ComposeUnits.dp(dpSize19 + dpSize20 + 0.0F), 1, null), dpSize), amount4);
                Alignment centerStart = Alignment.Companion.getCenterStart();
                byte sizeDp14 = 48;
                matched2 = false;
                MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(centerStart, matched2);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier3);
                HotmTreePlannerView.renderSectionAlt("T" + index2, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F), TextUnitKt.getSp(11), null, null, 0, composer, 3072, 112);
                composer.endNode();
            }
            composer.endReplaceGroup();
            Iterable entries = HotmPerkId.getEntries();
            matched = false;
            for (Object item : entries) {
                HotmPerkId hotmPerkId2 = (HotmPerkId) item;
                HotmPerkId hotmPerkId3 = hotmPerkId2;
                boolean matched3 = set.contains(hotmPerkId2.getLabel());
                boolean matched4 = hotmPerkId2 == hotmPerkId;
                Modifier Companion2 = Modifier.Companion;
                int countPrimary = hotmPerkId2.getCountPrimary();
                float dpSize21 = ComposeUnits.dp(amount6 * (float) countPrimary + 0.0F);
                int index4 = 0;
                float dpSize22 = ComposeUnits.dp(dpSize17 + dpSize21 + 0.0F);
                index4 = 10 - hotmPerkId2.getCount();
                dpSize21 = ComposeUnits.dp(amount8 * (float) index4 + 0.0F);
                Companion2 = ComposeLayout.sizeWH(ComposeLayout.offsetDp(Companion2, dpSize22, ComposeUnits.dp(dpSize19 + dpSize21 + 0.0F)), amount2, amount4);
                boolean matched5 = composer.changed(callback) | composer.changed(hotmPerkId2.ordinal());
                Object cachedValue = composer.rememberedValue();
                Object item2;
                if (!matched5 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    Modifier modifier5 = Companion2;
                    boolean matched6 = matched4;
                    boolean matched7 = matched3;
                    Function0 action = () -> HotmTreePlannerView.onFunctionEntry(callback, hotmPerkId2);
                    hotmPerkId3 = hotmPerkId2;
                    matched3 = matched7;
                    matched4 = matched6;
                    Companion2 = modifier5;
                    composer.updateRememberedValue(action);
                    item2 = action;
                }
                HotmTreePlannerView.renderSection(hotmPerkId3, matched3, matched4, Companion2, (Function0) item2, composer, 0);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSection(HotmPerkId hotmPerkId, boolean flag, boolean flag2, Modifier modifier, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1693546124);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(hotmPerkId.ordinal()) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(action) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            Object obj = composer2.rememberedValue();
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
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, NebulaUiPrimitives.getCORNER_SHAPE()), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            long val;
            if (flag2) {
                composer2.startReplaceGroup(294796198);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorWithAlpha(color, 0.2F);
            } else if (flag) {
                composer2.startReplaceGroup(294798151);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorWithAlpha(color, 0.07F);
            } else if (HotmTreePlannerView.matchesSnakeMessagePrimary(state)) {
                composer2.startReplaceGroup(294800423);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(294802143);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            item = ComposeGraphics.backgroundDefault((Modifier) item, val, null, 2);
            float amount;
            if (flag2) {
                double value = 2.5;
                amount = ComposeUnits.dp((float) value + 0.0F);
            } else if (flag) {
                double value2 = 1.5;
                amount = ComposeUnits.dp((float) value2 + 0.0F);
            } else {
                byte sizeDp = 1;
                amount = ComposeUnits.dp((float) sizeDp);
            }
            long val2;
            if (flag || flag2) {
                composer2.startReplaceGroup(294811742);
                composer2.endReplaceGroup();
                val2 = color;
            } else if (HotmTreePlannerView.matchesSnakeMessagePrimary(state)) {
                composer2.startReplaceGroup(294813446);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(color, 0.4F);
            } else {
                composer2.startReplaceGroup(294815591);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.divider(composer2, 6), 0.65F);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) item, amount, val2, NebulaUiPrimitives.getCORNER_SHAPE()), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp2 = 6;
            obj = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp3 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            item = hotmPerkId.getLabelPrimary();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            if (!flag2 && !flag && !HotmTreePlannerView.matchesSnakeMessagePrimary(state)) {
                composer2.startReplaceGroup(155344891);
                long color4 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            } else {
                composer2.startReplaceGroup(155343961);
                long color5 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color5;
            }
            HotmTreePlannerView.renderSectionAlt((String) item, body_medium_style, val2, TextUnitKt.getSp(12), null, ComposeGraphics.textAlignBox(ComposeGraphics.textAlignCenter()), 2, composer2, 1575936, 16);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentExtra(hotmPerkId, flag, flag2, modifier, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(HotmSummaryCategory hotmSummaryCategory, int idx, boolean flag, Function0 action, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(643362201);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(hotmSummaryCategory.ordinal()) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            long val = HotmTreePlannerView.computeTimestampAlt(hotmSummaryCategory);
            Object obj = composer2.rememberedValue();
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
            long val2;
            if (flag) {
                composer2.startReplaceGroup(-204204469);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val2 = color;
            } else if (HotmTreePlannerView.matchesSnakeMessageFallback(state)) {
                composer2.startReplaceGroup(-204202484);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val2 = color2;
            } else {
                composer2.startReplaceGroup(-204201020);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getCORNER_SHAPE()), HotmTreePlannerView.computeTimestamp(state2), null, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp = 12;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            byte sizeDp2 = 9;
            Modifier modifier = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp2));
            obj = Alignment.Companion.getCenterVertically();
            byte sizeDp3 = 10;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, (Vertical) obj, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            item = Modifier.Companion;
            byte sizeDp4 = 8;
            byte sizeDp5 = 0;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp4)), RoundedCornerShapeKt.getCircleShape()), val, null, 2), composer2, 0);
            Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            sizeDp5 = 1;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            byte sizeDp6 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            item = hotmSummaryCategory.getLabel();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val3;
            if (flag) {
                composer2.startReplaceGroup(-1825074272);
                long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color3;
            } else {
                composer2.startReplaceGroup(-1825073282);
                long color4 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color4;
            }
            HotmTreePlannerView.renderSectionAlt((String) item, body_medium_style, val3, TextUnitKt.getSp(13), null, null, 0, composer2, 3072, 112);
            HotmTreePlannerView.renderSectionAlt(hotmSummaryCategory == HotmSummaryCategory.UNLOCKS ? "Token path" : "Powder targets", NebulaTypography.INSTANCE.getBODY_STYLE(), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F), TextUnitKt.getSp(11), null, null, 0, composer2, 3072, 112);
            composer2.endNode();
            item = String.valueOf(idx);
            long val4;
            if (flag) {
                composer2.startReplaceGroup(-347487613);
                composer2.endReplaceGroup();
                val4 = val;
            } else {
                composer2.startReplaceGroup(-347486838);
                long color5 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color5;
            }
            NebulaUiPrimitives.renderSection((String) item, val4, null, composer2, 0, 4);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentItem(hotmSummaryCategory, idx, flag, action, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(String str, String str2, String str3, Function0 action, Function2 block, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1397819760);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(str3) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(block) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                str3 = null;
            }
            if ((defaultFlags & 8) != 0) {
                action = null;
            }
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            boolean flag = action != null;
            byte sizeDp = (((index & 7168) == 2048) ? (byte) 1 : (byte) 0);
            Object obj = composer2.rememberedValue();
            short mask = 0;
            Object item;
            if (((sizeDp) == 0) && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                boolean matched = flag;
                Modifier modifier2 = modifier;
                final kotlin.jvm.functions.Function0 captured8 = action;
                Function0 action2 = () -> HotmTreePlannerView.onFunctionAlt(captured8);
                modifier = modifier2;
                flag = matched;
                composer2.updateRememberedValue(action2);
                item = action2;
            }
            modifier = ComposeInteraction.pointerHoverIcon(HotmTreePlannerView.transformModifier(modifier, flag, (Function0) item, composer2, 6, 0), action != null ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
            byte sizeDp2 = 16;
            sizeDp = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 12;
            sizeDp = 0;
            Modifier modifier3 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp2));
            sizeDp = 12;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp3 = 2;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            HotmTreePlannerView.renderSectionAlt(str, NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(13), null, null, 0, composer2, 3072 | 14 & index, 112);
            HotmTreePlannerView.renderSectionAlt(str2, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3072 | 14 & index >> 3, 112);
            if (str3 != null) {
                composer2.startReplaceGroup(-616445544);
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
                long sp = TextUnitKt.getSp(12);
                Modifier Companion = Modifier.Companion;
                byte sizeDp5 = 2;
                HotmTreePlannerView.renderSectionAlt(str3, body_medium_style, color, sp, ComposeLayout.paddingLTRB(Companion, 0.0F, ComposeUnits.dp((float) sizeDp5), 0.0F, 0.0F, 13), null, 0, composer2, 27648 | 14 & index >> 6, 96);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-616303316);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            block.invoke(composer2, 14 & index >> 12);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final java.lang.String captured9 = str3;
            final kotlin.jvm.functions.Function0 captured10 = action;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContent(str, str2, captured9, captured10, block, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(HotmPlannerConfig hotmPlannerConfig, Function1 callback, Function1 callback2, Function1 callback3, Function1 callback4, Function0 action, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-771486520);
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
            index |= composer2.changedInstance(callback3) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback4) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(action) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(modifier) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 64) != 0) {
                modifier = Modifier.Companion;
            }
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
            Modifier modifier2 = ComposeGraphics.backgroundDefault(modifier, ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            byte sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            int index2 = 6 | 112 & sizeDp >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier modifier4 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 24;
            byte sizeDp3 = 0;
            PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_0680j_4(ComposeUnits.dp((float) sizeDp2));
            sizeDp3 = 24;
            boolean matched = false;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            Modifier modifier5 = modifier4;
            LazyListState lazyListState2 = lazyListState;
            PaddingValues paddingValues2 = paddingValues;
            boolean matched2 = false;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = horizontalOrVertical;
            Object obj = null;
            Object item = null;
            boolean matched3 = false;
            Object item2 = null;
            Object item3 = null;
            matched = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(hotmPlannerConfig)) | (index & 112) == 32 | (index & 896) == 256 | (index & 7168) == 2048 | (index & 57344) == 16384 | (index & 458752) == 131072;
            Object cachedValue = composer2.rememberedValue();
            Object item4;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item4 = cachedValue;
            } else {
                Object item5 = null;
                Object item6 = null;
                boolean matched4 = false;
                Object item7 = null;
                Object item8 = null;
                androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = vertical;
                boolean matched5 = false;
                Function1 callback5 = lazyListScope -> HotmTreePlannerView.resolveIntro(hotmPlannerConfig, callback, callback2, action, callback3, callback4, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                modifier5 = modifier4;
                lazyListState2 = lazyListState;
                paddingValues2 = paddingValues;
                matched2 = matched5;
                vertical = vertical2;
                obj = item8;
                item = item7;
                matched3 = matched4;
                item2 = item6;
                item3 = item5;
                composer2.updateRememberedValue(callback5);
                item4 = callback5;
            }
            LazyDslKt.LazyColumn(modifier5, lazyListState2, paddingValues2, matched2, vertical, (androidx.compose.ui.Alignment.Horizontal) obj, (FlingBehavior) item, matched3, (OverscrollEffect) item2, (LazyLayoutCacheWindow) item3, (Function1) item4, composer2, 24966, 0, 1000);
            byte sizeDp4 = 16;
            ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, ComposeUnits.dp((float) sizeDp4), 0.0F, null, composer2, 24576 | 14 & index2, 54);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured13 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContent(hotmPlannerConfig, callback, callback2, callback3, callback4, action, captured13, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit composeContentPrimary(HotmPlannerConfig hotmPlannerConfig, Function0 action, Function1 callback, Function1 callback2, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            composer.startReplaceGroup(-1056823517);
            Iterable customPlans = hotmPlannerConfig.getCustomPlans();
            for (Object item : customPlans) {
                HotmSavedPlan hotmSavedPlan;
                boolean flag;
                String str;
                String text;
                String text2;
                label53: {
                    hotmSavedPlan = (HotmSavedPlan) item;
                    composer.startMovableGroup(427087027, composer.joinKey("custom", hotmSavedPlan.getId()));
                    str = hotmSavedPlan.getName();
                    text = "A custom HOTM upgrade path you can edit at any time.";
                    text2 = HotmTreePlannerView.resolveLabelForHotmPlan(hotmSavedPlan.getPlan());
                    if (hotmPlannerConfig.getPreset() == HotmPresetPlanType.CUSTOM) {
                        HotmSavedPlan hotmSaved = hotmPlannerConfig.getHotmSaved();
                        if (Objects.equals(hotmSaved != null ? hotmSaved.getId() : null, hotmSavedPlan.getId())) {
                            flag = true;
                            break label53;
                        }
                    }
                    flag = false;
                }
                boolean matched = false;
                boolean matched2 = !hotmSavedPlan.getPlan().getItems().isEmpty();
                String text3 = "pencil";
                boolean matched3 = composer.changed(callback) | composer.changedInstance(hotmSavedPlan);
                Object obj = composer.rememberedValue();
                Object item2;
                if (!matched3 && obj != Composer.Companion.getEmpty()) {
                    item2 = obj;
                } else {
                    String text4 = "pencil";
                    boolean matched4 = matched2;
                    boolean matched5 = false;
                    boolean matched6 = flag;
                    String text5 = text2;
                    String text6 = "A custom HOTM upgrade path you can edit at any time.";
                    String text7 = str;
                    final HotmSavedPlan captured21 = hotmSavedPlan;
                    Function0 action2 = () -> HotmTreePlannerView.onFunctionSecondary(callback, captured21);
                    str = text7;
                    text = text6;
                    text2 = text5;
                    flag = matched6;
                    matched = matched5;
                    matched2 = matched4;
                    text3 = text4;
                    composer.updateRememberedValue(action2);
                    item2 = action2;
                }
                item2 = (Function0) item2;
                matched3 = composer.changed(callback2) | composer.changedInstance(hotmSavedPlan);
                obj = composer.rememberedValue();
                Object item3;
                if (!matched3 && obj != Composer.Companion.getEmpty()) {
                    item3 = obj;
                } else {
                    Function0 action3 = (Function0) item2;
                    String text8 = text3;
                    boolean matched7 = matched2;
                    boolean matched8 = matched;
                    boolean matched9 = flag;
                    String text9 = text2;
                    String text10 = text;
                    String text11 = str;
                    final HotmSavedPlan captured22 = hotmSavedPlan;
                    Function0 action4 = () -> HotmTreePlannerView.onFunctionPrimaryExtra(callback2, captured22);
                    str = text11;
                    text = text10;
                    text2 = text9;
                    flag = matched9;
                    matched = matched8;
                    matched2 = matched7;
                    text3 = text8;
                    item2 = action3;
                    composer.updateRememberedValue(action4);
                    item3 = action4;
                }
                HotmTreePlannerView.renderSection(str, text, text2, flag, matched, matched2, text3, (Function0) item2, (Function0) item3, composer, 1572912, 16);
                composer.endMovableGroup();
            }
            composer.endReplaceGroup();
            composer.startMovableGroup(-1056795757, composer.joinKey("action", "new-plan"));
            HotmTreePlannerView.renderSection(action, composer, 0);
            composer.endMovableGroup();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSection(Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-218794032);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Object obj = composer2.rememberedValue();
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
            long val;
            if (HotmTreePlannerView.matchesSnakeMessageExtra(state)) {
                composer2.startReplaceGroup(192340515);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(192341499);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            long val2;
            if (HotmTreePlannerView.matchesSnakeMessageExtra(state)) {
                composer2.startReplaceGroup(192346178);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val2 = color2;
            } else {
                composer2.startReplaceGroup(192347319);
                long color3 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            short mask = 152;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) mask)), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), HotmTreePlannerView.computeTimestampPrimary(state2), null, 2);
            byte sizeDp = 1;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp), HotmTreePlannerView.computeTimestampFallback(state3), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp2 = 16;
            obj = ComposeLayout.paddingAll((Modifier) item, ComposeUnits.dp((float) sizeDp2));
            androidx.compose.foundation.layout.Arrangement.Vertical center = Arrangement.INSTANCE.getCenter();
            androidx.compose.ui.Alignment.Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
            short mask2 = 432;
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(center, centerHorizontally, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            item = Modifier.Companion;
            byte sizeDp3 = 32;
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3)), NebulaUiPrimitives.getCORNER_SHAPE()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.12F), null, 2);
            Alignment center2 = Alignment.Companion.getCenter();
            byte sizeDp4 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center2, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier2);
            Painter painter = ComposeImageResources.rememberIconPainter("plus", composer2, 6);
            long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
            item = Modifier.Companion;
            byte sizeDp5 = 15;
            Modifier modifier4 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp5));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier4, color4, composer2, 432 | Painter.$stable, 0);
            composer2.endNode();
            item = Modifier.Companion;
            sizeDp3 = 10;
            SpacerKt.Spacer(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
            HotmTreePlannerView.renderSectionAlt("Create a new plan", NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(14), null, null, 0, composer2, 3078, 112);
            HotmTreePlannerView.renderSectionAlt("Start with an empty, reusable path.", NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3078, 112);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentExtra(action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit composeContent(HotmPerkId hotmPerkId, HotmPlan hotmPlan, float floatVal, Function1 callback, Function1 callback2, boolean flag, String str, Function0 action, Function1 callback3, Function1 callback4, Function2 block, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(boxWithConstraintsScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            float amount = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxWithConstraintsScope);
            short mask = 1100;
            boolean matched = false;
            boolean matched2 = ComposeUnits.dpCompare(amount, ComposeUnits.dp((float) mask)) >= 0;
            if (matched2) {
                composer.startReplaceGroup(1726802435);
                Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                byte sizeDp = 6;
                Horizontal start = Arrangement.INSTANCE.getStart();
                Vertical top = Alignment.Companion.getTop();
                MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, top, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
                RowScope rowScope = RowScopeInstance.INSTANCE;
                HotmPlan hotmPlan2 = hotmPlan;
                HotmPerkId hotmPerkId2 = hotmPerkId;
                float amount2 = floatVal;
                boolean matched3 = composer.changed(callback) | composer.changed(floatVal);
                Object obj = composer.rememberedValue();
                Object item;
                if (!matched3 && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    Function1 callback5 = number -> HotmTreePlannerView.onFunctionPrimary(callback, floatVal, ((java.lang.Number) number).intValue());
                    hotmPlan2 = hotmPlan;
                    hotmPerkId2 = hotmPerkId;
                    amount2 = floatVal;
                    composer.updateRememberedValue(callback5);
                    item = callback5;
                }
                item = (Function1) item;
                Modifier modifier3 = ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
                short mask2 = 20;
                matched3 = false;
                HotmTreePlannerView.renderSection(hotmPlan2, hotmPerkId2, amount2, (Function1) item, ComposeLayout.paddingAll(modifier3, ComposeUnits.dp((float) mask2)), callback2, composer, HotmPlan.COMPOSE_STABILITY, 0);
                HotmTreePlannerView.renderSection(composer, 0);
                Modifier Companion = Modifier.Companion;
                mask2 = 380;
                matched3 = false;
                HotmTreePlannerView.processHotmPlan(hotmPlan, hotmPerkId, flag, str, action, callback3, callback4, block, ComposeLayout.fillMaxHeight(ComposeLayout.width(Companion, ComposeUnits.dp((float) mask2)), 0.0F, 1), composer, 100663296 | HotmPlan.COMPOSE_STABILITY, 0);
                composer.endNode();
                composer.endReplaceGroup();
            } else if (hotmPerkId == null) {
                composer.startReplaceGroup(1727960719);
                HotmPlan hotmPlan3 = hotmPlan;
                Object item2 = null;
                float amount3 = floatVal;
                matched = composer.changed(callback) | composer.changed(floatVal);
                Object cachedValue = composer.rememberedValue();
                Object item3;
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    item3 = cachedValue;
                } else {
                    Object item4 = null;
                    Function1 callback6 = number -> HotmTreePlannerView.onFunctionAlt(callback, floatVal, ((java.lang.Number) number).intValue());
                    hotmPlan3 = hotmPlan;
                    item2 = item4;
                    amount3 = floatVal;
                    composer.updateRememberedValue(callback6);
                    item3 = callback6;
                }
                item3 = (Function1) item3;
                Modifier modifier4 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                byte sizeDp2 = 20;
                matched = false;
                HotmTreePlannerView.renderSection(hotmPlan3, (HotmPerkId) item2, amount3, (Function1) item3, ComposeLayout.paddingAll(modifier4, ComposeUnits.dp((float) sizeDp2)), callback2, composer, 24624 | HotmPlan.COMPOSE_STABILITY, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1728378475);
                HotmTreePlannerView.processHotmPlan(hotmPlan, hotmPerkId, flag, str, action, callback3, callback4, block, ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), composer, 100663296 | HotmPlan.COMPOSE_STABILITY, 0);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit composeContent(HotmPerkId hotmPerkId, float floatVal, Function1 callback, Function0 action, int idx, HotmPlan hotmPlan, Function1 callback2, boolean flag, String str, Function1 callback3, Function1 callback4, Function2 block, BoxWithConstraintsScope boxWithConstraintsScope2, Composer composer2, int changed) {
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(boxWithConstraintsScope2) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            float amount = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxWithConstraintsScope2);
            short mask = 1100;
            boolean matched = ComposeUnits.dpCompare(amount, ComposeUnits.dp((float) mask)) >= 0 || hotmPerkId == null;
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Modifier modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 64;
            Modifier modifier4 = ComposeLayout.height(modifier3, ComposeUnits.dp((float) sizeDp2));
            sizeDp2 = 20;
            Modifier modifier5 = ComposeLayout.paddingHVDefault(modifier4, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask2 = 390;
            Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier7 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp3 = 2;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 48;
            androidx.compose.ui.Alignment.Horizontal start3 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical, start3, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier7);
            HotmTreePlannerView.renderSectionAlt("Build your path", NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(15), null, null, 0, composer2, 3078, 112);
            HotmTreePlannerView.renderSectionAlt(idx == 0 ? "Choose a perk, then set how the upgrader should handle it." : idx + " planned actions \u00b7 choose another perk to continue.", NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3072, 112);
            composer2.endNode();
            if (!matched) {
                composer2.startReplaceGroup(602273614);
                ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
                NebulaUiPrimitives.renderSection("Back to tree", action, null, "chevron-left", Ghost, false, composer2, 27654, 36);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(601634952);
                HotmTreePlannerView.renderSectionAlt("Drag empty space to pan \u00b7 scroll to zoom", NebulaTypography.INSTANCE.getBODY_STYLE(), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F), TextUnitKt.getSp(12), null, null, 0, composer2, 3078, 112);
                Modifier Companion = Modifier.Companion;
                byte sizeDp5 = 12;
                boolean matched2 = false;
                SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp5)), composer2, 6);
                amount = floatVal;
                matched2 = composer2.changed(callback) | composer2.changed(floatVal);
                Object obj = composer2.rememberedValue();
                Object item;
                if (!matched2 && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    Function0 action2 = () -> HotmTreePlannerView.onFunctionAlt(callback, floatVal);
                    amount = floatVal;
                    composer2.updateRememberedValue(action2);
                    item = action2;
                }
                item = (Function0) item;
                matched2 = composer2.changed(callback);
                Object remembered = ComposeStateUtils.remember(composer2, matched2, () -> (Function0) (() -> HotmTreePlannerView.onFunction(callback)));
                remembered = (Function0) remembered;
                matched2 = composer2.changed(callback) | composer2.changed(floatVal);
                Object remembered2 = ComposeStateUtils.remember(composer2, matched2, () -> (Function0) (() -> HotmTreePlannerView.onFunctionPrimary(callback, floatVal)));
                HotmTreePlannerView.renderSectionSecondary(amount, (Function0) item, (Function0) remembered, (Function0) remembered2, composer2, 0);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            NebulaUiPrimitives.renderSection(null, composer2, 0, 1);
            BoxWithConstraintsKt.BoxWithConstraints(ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1), null, false, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(-761159432, true, ((kotlin.jvm.functions.Function3) (boxWithConstraintsScope, composer, number) -> HotmTreePlannerView.composeContent(hotmPerkId, hotmPlan, floatVal, callback, callback2, flag, str, action, callback3, callback4, block, (androidx.compose.foundation.layout.BoxWithConstraintsScope) boxWithConstraintsScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 3072, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit composeContent(boolean flag, HotmPerkId hotmPerkId, boolean flag2, Function1 callback, boolean flag3, boolean flag4, boolean flag5, int idx, boolean flag6, List list, Integer intVal, String str, Function1 callback2, ColumnScope columnScope, Composer composer2, int changed) {
        if (composer2.shouldExecute((changed & 17) != 16, changed & 1)) {
            String text = flag ? "Unlock already queued" : "Unlock this perk first";
            String text2 = flag ? "This perk is already included in the unlock path." : (hotmPerkId.getIndex() == null ? "Token perks must be unlocked before the action can finish." : "Turn this off only if the perk is already unlocked on your profile.");
            Object intVal2 = null;
            Function0 action;
            if (!flag2) {
                composer2.startReplaceGroup(-1725566741);
                composer2.endReplaceGroup();
                action = null;
            } else {
                composer2.startReplaceGroup(-1725604560);
                boolean matched = composer2.changed(callback) | composer2.changed(flag3);
                Object obj = composer2.rememberedValue();
                if (!matched && obj != Composer.Companion.getEmpty()) {
                    action = (Function0) obj;
                } else {
                    Object item2 = null;
                    String text3 = text2;
                    String text4 = text;
                    Function0 action2 = () -> HotmTreePlannerView.onFunctionItem(callback, flag3);
                    text = text4;
                    text2 = text3;
                    intVal2 = item2;
                    composer2.updateRememberedValue(action2);
                    action = action2;
                }
                Function0 action3 = action;
                composer2.endReplaceGroup();
                action = action3;
            }
            HotmTreePlannerView.renderSection(text, text2, ((java.lang.String)(intVal2)), action, ComposableLambdaKt.rememberComposableLambda(-822357366, true, ((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContent(flag, flag3, hotmPerkId, callback, flag2, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576, 4);
            if (flag4) {
                composer2.startReplaceGroup(-1725221958);
                int index = 16;
                float dpSize = ComposeUnits.dp((float) index);
                index = (byte) 16;
                NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) index), composer2, 54, 0);
                text = "Target level";
                text2 = flag5 ? "Each target buys every level up to it. You can also insert intermediate targets before a higher one." : (idx == 0 ? "Choose the exact level this target should reach." : "The previous target is level " + idx + "; the next one must be higher.");
                if (flag5 && flag6) {
                    Iterable iterable = list;
                    String text5 = text2;
                    String text6 = "Target level";
                    Collection list2 = new ArrayList();
                    for (Object item : iterable) {
                        int index2 = ((Number) item).intValue();
                        if (index2 < intVal) {
                            list2.add(item);
                        }
                    }
                    List list3 = (List) list2;
                    text = text6;
                    text2 = text5;
                    intVal2 = (CollectionsKt.maxOrNull(((Iterable<Comparable>)(list3))));
                    index = intVal2 != null ? ((Integer) intVal2) : 0;
                    intVal2 = ((HotmPerkDetailPanel.resolveText(hotmPerkId, index, intVal)));
                } else {
                    intVal2 = null;
                }
                HotmTreePlannerView.renderSection(text, text2, (java.lang.String)(intVal2), null, ComposableLambdaKt.rememberComposableLambda(-810855217, true, ((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentEntry(flag6, str, callback2, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24582, 8);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1724062992);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit composeContent(Density density, Function1 callback, androidx.compose.runtime.State state, androidx.compose.runtime.State state2, MutableFloatState floatState, MutableFloatState floatState2, HotmPlan hotmPlan, HotmPerkId hotmPerkId, Function1 callback2, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(boxWithConstraintsScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            float pxValue = ComposeUnits.densityToPx(density, ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(boxWithConstraintsScope));
            boolean flag = false;
            float pxValue2 = ComposeUnits.densityToPx(density, ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(boxWithConstraintsScope));
            Modifier modifier = ComposeInteraction.pointerHoverIcon(HotmTreePlannerView.transformModifier(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), callback), PointerIcon.Companion.getHand(), false, 2);
            Float amount = pxValue;
            Float amount2 = pxValue2;
            flag = composer.changed(pxValue) | composer.changed(state) | composer.changed(pxValue2);
            boolean matched = false;
            Object obj = composer.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Float amount3 = amount2;
                Float amount4 = amount;
                Modifier modifier2 = modifier;
                PointerInputEventHandler ratioHolder = new HotmTreePlannerView.RatioHolder(pxValue, pxValue2, state, floatState, floatState2);
                modifier = modifier2;
                amount = amount4;
                amount2 = amount3;
                composer.updateRememberedValue(ratioHolder);
                item = ratioHolder;
            }
            Modifier modifier3 = SuspendingPointerInputFilterKt.pointerInput(modifier, amount, amount2, (PointerInputEventHandler) item);
            sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier3);
            HotmPlan hotmPlan2 = hotmPlan;
            HotmPerkId hotmPerkId2 = hotmPerkId;
            Modifier modifier5 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean changed = composer.changed(state2);
            Object cachedValue = composer.rememberedValue();
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Modifier modifier6 = modifier5;
                Function1 callback3 = graphicsLayerScope -> HotmTreePlannerView.onSnakeMessage(state2, floatState, floatState2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                hotmPlan2 = hotmPlan;
                hotmPerkId2 = hotmPerkId;
                modifier5 = modifier6;
                composer.updateRememberedValue(callback3);
                item = callback3;
            }
            HotmTreePlannerView.renderSectionAlt(hotmPlan2, hotmPerkId2, GraphicsLayerModifierKt.graphicsLayer(modifier5, (Function1) item), callback2, composer, HotmPlan.COMPOSE_STABILITY, 0);
            composer.endNode();
            Float amount5 = HotmTreePlannerView.resolveRatioForSnakeMessagePrimary(state2);
            amount = pxValue;
            amount2 = pxValue2;
            flag = composer.changed(pxValue) | composer.changed(state2) | composer.changed(pxValue2);
            matched = false;
            item = ComposeStateUtils.remember(composer, flag, () -> new HotmTreePlannerView.RatioTask(pxValue, pxValue2, state2, floatState, floatState2, null));
            EffectsKt.LaunchedEffect(amount5, amount, amount2, (Function2) item, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionAlt(String str, String str2, long longVal, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-527899311);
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
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            composer2.startDefaults();
            if ((idx & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    index &= -897;
                }
            } else if ((defaultFlags & 4) != 0) {
                longVal = ThemeColors.INSTANCE.onSurface(composer2, 6);
                index &= -897;
            }
            composer2.endDefaults();
            Modifier modifier = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), ComposeGraphics.colorWithAlpha(longVal, 0.07F), null, 2);
            byte sizeDp = 1;
            byte sizeDp2 = 0;
            modifier = ComposeGraphics.border(modifier, ComposeUnits.dp((float) sizeDp), ComposeGraphics.colorWithAlpha(longVal, 0.22F), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE());
            sizeDp = 16;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.paddingHV(modifier, dpSize, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 2;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val;
            if (ComposeGraphics.colorEquals(longVal, ThemeColors.INSTANCE.onSurface(composer2, 6))) {
                composer2.startReplaceGroup(-929177038);
                long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-929176500);
                composer2.endReplaceGroup();
                val = longVal;
            }
            HotmTreePlannerView.renderSectionAlt(str, body_medium_style, val, TextUnitKt.getSp(13), null, null, 0, composer2, 3072 | 14 & index, 112);
            HotmTreePlannerView.renderSectionAlt(str2, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3072 | 14 & index >> 3, 112);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final long captured7 = longVal;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentSecondary(str, str2, captured7, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit composeContentPrimary(HotmPlannerConfig hotmPlannerConfig, Function1 callback, Function1 callback2, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Iterable iterable = HotmTreePlannerView.items;
            for (Object item : iterable) {
                HotmPresetPlanType hotmPresetPlanType = (HotmPresetPlanType) item;
                HotmPlan hotmPlan = (HotmPlan) hotmPlannerConfig.getPresetOverrides().get(hotmPresetPlanType);
                if (hotmPlan == null) {
                    hotmPlan = hotmPresetPlanType.getHotmPlan();
                }
                HotmPlan hotmPlan2 = hotmPlan;
                composer.startMovableGroup(-1074391687, composer.joinKey("preset", hotmPresetPlanType));
                String label = hotmPresetPlanType.getLabel();
                String str = switch(hotmPresetPlanType) {
                    case DWARVEN_COMMISSIONS ->
                        "Recommended progression while running Dwarven commissions.";
                    case MITHRIL_POWDER ->
                        "Prioritizes the perks used for Mithril Powder grinding.";
                    case GEMSTONE_POWDER ->
                        "Prioritizes Great Explorer, Mole and Powder Buff for Gemstone Powder grinding.";
                    case BALANCED ->
                        "Spreads progression across every available powder type.";
                    case CUSTOM ->
                        "";
                };
                String text = HotmTreePlannerView.resolveLabelForHotmPlan(hotmPlan2);
                boolean flag = hotmPlannerConfig.getPreset() == hotmPresetPlanType;
                boolean matched = hotmPlannerConfig.getPresetOverrides().containsKey(hotmPresetPlanType);
                boolean matched2 = !hotmPlan2.getItems().isEmpty();
                String text2 = "tree";
                boolean matched3 = composer.changed(callback) | composer.changed(hotmPresetPlanType.ordinal());
                Object obj = composer.rememberedValue();
                Object item2;
                if (!matched3 && obj != Composer.Companion.getEmpty()) {
                    item2 = obj;
                } else {
                    String text3 = "tree";
                    boolean matched4 = matched2;
                    boolean matched5 = matched;
                    boolean matched6 = flag;
                    String text4 = text;
                    String text5 = str;
                    String text6 = label;
                    Function0 action = () -> HotmTreePlannerView.onFunctionPrimaryAlt(callback, hotmPresetPlanType);
                    label = text6;
                    str = text5;
                    text = text4;
                    flag = matched6;
                    matched = matched5;
                    matched2 = matched4;
                    text2 = text3;
                    composer.updateRememberedValue(action);
                    item2 = action;
                }
                item2 = (Function0) item2;
                matched3 = composer.changed(callback2) | composer.changed(hotmPresetPlanType.ordinal());
                Object remembered = ComposeStateUtils.remember(composer, matched3, () -> (Function0) (() -> HotmTreePlannerView.onFunctionExtra(callback2, hotmPresetPlanType)));
                HotmTreePlannerView.renderSection(label, str, text, flag, matched, matched2, text2, (Function0) item2, (Function0) remembered, composer, 1572864, 0);
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSection(float floatVal, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-860330539);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(floatVal) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            byte sizeDp = 0;
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            remembered = ComposeLayout.fillMaxHeight(Modifier.Companion, 0.0F, 1);
            sizeDp = 44;
            remembered = ClipKt.clip(ComposeLayout.widthIn((Modifier) remembered, ComposeUnits.dp((float) sizeDp), 0.0F, 2), NebulaUiPrimitives.getCORNER_SHAPE());
            long val;
            if (HotmTreePlannerView.matchesSnakeMessage(state)) {
                composer2.startReplaceGroup(-2143915640);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-2143914656);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            remembered = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault((Modifier) remembered, val, null, 2), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 6;
            Modifier modifier = ComposeLayout.paddingHVDefault((Modifier) remembered, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            remembered = (int) (floatVal * (float) 100) + "%";
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val2;
            if (HotmTreePlannerView.matchesSnakeMessage(state)) {
                composer2.startReplaceGroup(1134491686);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color2;
            } else {
                composer2.startReplaceGroup(1134492616);
                long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            HotmTreePlannerView.renderSectionAlt((String) remembered, body_medium_style, val2, TextUnitKt.getSp(12), null, null, 0, composer2, 3072, 112);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContent(floatVal, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(HotmPlan hotmPlan, HotmPerkId hotmPerkId, boolean flag, String str, float floatVal, Function1 callback, Function1 callback2, Function0 action, Function1 callback3, Function1 callback4, Function2 block, Modifier modifier, Composer composer2, int idx, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-40776490);
        int index = idx;
        int index2 = changed;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(hotmPlan) : composer2.changedInstance(hotmPlan)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(hotmPerkId == null ? -1 : hotmPerkId.ordinal()) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(str) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(floatVal) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(callback2) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(action) ? 8388608 : 4194304;
        }
        if ((idx & 100663296) == 0) {
            index |= composer2.changedInstance(callback3) ? 67108864 : 33554432;
        }
        if ((idx & 805306368) == 0) {
            index |= composer2.changedInstance(callback4) ? 536870912 : 268435456;
        }
        if ((changed & 6) == 0) {
            index2 = changed | (composer2.changedInstance(block) ? 4 : 2);
        }
        if ((defaultFlags & 2048) != 0) {
            index2 |= 48;
        } else if ((changed & 48) == 0) {
            index2 |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378 || (index2 & 19) != 18, index & 1)) {
            if ((defaultFlags & 2048) != 0) {
                modifier = Modifier.Companion;
            }
            int index3 = HotmTreePlannerView.resolveCountForHotmPlan(hotmPlan);
            BoxWithConstraintsKt.BoxWithConstraints(ComposeGraphics.backgroundDefault(modifier, ThemeColors.INSTANCE.background(composer2, 6), null, 2), null, false, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(-952734932, true, ((kotlin.jvm.functions.Function3) (boxWithConstraintsScope, composer, number) -> HotmTreePlannerView.composeContent(hotmPerkId, floatVal, callback, action, index3, hotmPlan, callback2, flag, str, callback3, callback4, block, (androidx.compose.foundation.layout.BoxWithConstraintsScope) boxWithConstraintsScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 3072, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured25 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContent(hotmPlan, hotmPerkId, flag, str, floatVal, callback, callback2, action, callback3, callback4, block, captured25, idx, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(HotmPlan hotmPlan, HotmPerkId hotmPerkId, Modifier modifier, Function1 callback, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1893550352);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(hotmPlan) : composer2.changedInstance(hotmPlan)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(hotmPerkId == null ? -1 : hotmPerkId.ordinal()) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            long color = ThemeColors.INSTANCE.divider(composer2, 6);
            long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
            Set set = SetsKt.createSetBuilder();
            Set set2 = set;
            set.addAll(hotmPlan.getUnlocks());
            Iterable entries = HotmPowderType.getEntries();
            for (Object item : entries) {
                HotmPowderType hotmPowderType = (HotmPowderType) item;
                Iterable iterable = hotmPlan.resolveItems(hotmPowderType);
                Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item2 : iterable) {
                    HotmMilestone hotmMilestone = (HotmMilestone) item2;
                    list.add(hotmMilestone.getPerkId());
                }
                set2.addAll((List) list);
            }
            Set set3 = SetsKt.build(set);
            BoxWithConstraintsKt.BoxWithConstraints(modifier, null, false, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(1358536934, true, ((kotlin.jvm.functions.Function3) (boxWithConstraintsScope, composer, number) -> HotmTreePlannerView.composeContent(set3, color2, color, hotmPerkId, callback, (androidx.compose.foundation.layout.BoxWithConstraintsScope) boxWithConstraintsScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 3072 | 14 & index >> 6, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured28 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentAlt(hotmPlan, hotmPerkId, captured28, callback, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(HotmPlan hotmPlan, HotmPerkId hotmPerkId, float floatVal, Function1 callback, Modifier modifier, Function1 callback2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(112783757);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(hotmPlan) : composer2.changedInstance(hotmPlan)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(hotmPerkId == null ? -1 : hotmPerkId.ordinal()) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(floatVal) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(modifier) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback2) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            androidx.compose.runtime.State state = AnimateAsStateKt.animateFloatAsState(floatVal, ComposeInteraction.tween(140, 0, null, 6), 0.0F, null, null, composer2, 48 | 14 & index >> 6, 28);
            androidx.compose.runtime.State state2 = SnapshotStateKt.rememberUpdatedState(HotmTreePlannerView.resolveRatioForSnakeMessagePrimary(state), composer2, 0);
            Object remembered = ComposeStateUtils.remember(composer2, () -> PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F));
            MutableFloatState floatState2 = (MutableFloatState) remembered;
            remembered = ComposeStateUtils.remember(composer2, () -> PrimitiveSnapshotStateKt.mutableFloatStateOf(0.0F));
            MutableFloatState floatState4 = (MutableFloatState) remembered;
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object item = composer2.consume(localDensity);
            Density density = (Density) item;
            BoxWithConstraintsKt.BoxWithConstraints(ClipKt.clip(modifier, NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), null, false, (((kotlin.jvm.functions.Function3) ComposableLambdaKt.rememberComposableLambda(1029744483, true, ((kotlin.jvm.functions.Function3) (boxWithConstraintsScope, composer, number) -> HotmTreePlannerView.composeContent(density, callback, state2, state, floatState2, floatState4, hotmPlan, hotmPerkId, callback2, (androidx.compose.foundation.layout.BoxWithConstraintsScope) boxWithConstraintsScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 3072, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured20 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentAlt(hotmPlan, hotmPerkId, floatVal, callback, captured20, callback2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionSecondary(float floatVal, Function0 action, Function0 action2, Function0 action3, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-928685022);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(floatVal) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action3) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Modifier modifier = ClipKt.clip(ComposeLayout.height(Modifier.Companion, NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE());
            byte sizeDp = 1;
            modifier = ComposeGraphics.border(modifier, ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.divider(composer2, 6), NebulaUiPrimitives.getCORNER_SHAPE());
            sizeDp = 1;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 384;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            boolean matched = floatVal > 1.0F;
            byte sizeDp2 = 30;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 13;
            NebulaUiPrimitives.renderSectionAlt("minus", "Zoom out", action, null, matched, false, false, dpSize, ComposeUnits.dp((float) sizeDp2), composer2, 113246262 | 896 & index << 3, 104);
            HotmTreePlannerView.renderSection(floatVal, action2, composer2, 14 & index | 112 & index >> 3);
            matched = floatVal < 1.5F;
            sizeDp2 = 30;
            dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 13;
            NebulaUiPrimitives.renderSectionAlt("plus", "Zoom in", action3, null, matched, false, false, dpSize, ComposeUnits.dp((float) sizeDp2), composer2, 113246262 | 896 & index >> 3, 104);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentEntry(floatVal, action, action2, action3, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit composeContentExtra(List list, HotmPlanSettingState hotmPlanSettingState, androidx.compose.runtime.State state, MutableState state2, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable iterable = list;
            for (Object item : iterable) {
                HotmTreePlannerView.HotmPlanChoice hotmPlanChoice;
                boolean flag;
                label43: {
                    label42: {
                        hotmPlanChoice = (HotmTreePlannerView.HotmPlanChoice) item;
                        if (HotmTreePlannerView.computeHotmPlannerConfigAlt(state).getPreset() == hotmPlanChoice.getPreset()) {
                            if (hotmPlanChoice.getPreset() != HotmPresetPlanType.CUSTOM) {
                                break label42;
                            }
                            HotmSavedPlan hotmSaved = HotmTreePlannerView.computeHotmPlannerConfigAlt(state).getHotmSaved();
                            if (Objects.equals(hotmSaved != null ? hotmSaved.getId() : null, hotmPlanChoice.getCustomPlanId())) {
                                break label42;
                            }
                        }
                        flag = false;
                        break label43;
                    }
                    flag = true;
                }
                boolean matched = flag;
                boolean matched2 = composer2.changedInstance(hotmPlanSettingState) | composer2.changed(state) | composer2.changed(hotmPlanChoice);
                Object obj = composer2.rememberedValue();
                Object item2;
                if (!matched2 && obj != Composer.Companion.getEmpty()) {
                    item2 = obj;
                } else {
                    final HotmTreePlannerView.HotmPlanChoice captured18 = hotmPlanChoice;
                    Function0 action = () -> HotmTreePlannerView.onContext(hotmPlanSettingState, captured18, state, state2);
                    composer2.updateRememberedValue(action);
                    item2 = action;
                }
                final HotmTreePlannerView.HotmPlanChoice captured19 = hotmPlanChoice;
                NebulaDropdownMenu.renderSection((Function0) item2, null, matched, null, ComposableLambdaKt.rememberComposableLambda(765162591, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> HotmTreePlannerView.composeContentSecondary(captured19, matched, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576, 10);
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionAlt(String str, String str2, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-2054802151);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(block) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            byte sizeDp = 12;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp3 = 4;
            byte sizeDp4 = 0;
            Modifier modifier2 = ComposeLayout.paddingLTRB(Companion2, ComposeUnits.dp((float) sizeDp3), 0.0F, 0.0F, 0.0F, 14);
            sizeDp4 = 4;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            byte sizeDp5 = 54;
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical2, start2, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier2);
            NebulaUiPrimitives.renderSection(str, null, composer2, 14 & index, 2);
            HotmTreePlannerView.renderSectionAlt(str2, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3072 | 14 & index >> 3, 112);
            composer2.endNode();
            block.invoke(composer2, 14 & index >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentExtra(str, str2, block, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit onUiStateAlt(MutableState state, HotmPlan hotmPlan, MutableState state2, MutableState state3, MutableState state4, Integer intVal, boolean flag) {
        MutableState state5 = null;
        HotmPerkId hotmPerkId = HotmTreePlannerView.resolveHotmPerkIdForUiState(state);
        if (hotmPerkId != null) {
            HotmPerkId hotmPerkId2;
            HotmSummaryCategory hotmSummaryCategory;
            label41: {
                hotmPerkId2 = hotmPerkId;
                HotmTreePlannerView.processHotmPlan(hotmPlan, state2, state3, hotmPerkId2, intVal, flag);
                state5 = state4;
                HotmPowderType hotmPowderType = hotmPerkId2.resolveHotmPowderTypeForCount(intVal != null ? intVal : 1);
                if (hotmPowderType != null) {
                    HotmPowderType hotmPowderType2 = hotmPowderType;
                    Iterable entries = HotmSummaryCategory.getEntries();
                    Iterator it = entries.iterator();
                    Object obj;
                    HotmSummaryCategory hotmSummaryCategory2;
                    do {
                        if (!it.hasNext()) {
                            throw new NoSuchElementException("Collection contains no element matching the predicate.");
                        }
                        obj = it.next();
                        hotmSummaryCategory2 = (HotmSummaryCategory) obj;
                    } while (hotmSummaryCategory2.getHotmPowderType() != hotmPowderType2);
                    hotmSummaryCategory = (HotmSummaryCategory) obj;
                    state5 = state4;
                    if (hotmSummaryCategory != null) {
                        break label41;
                    }
                }
                hotmSummaryCategory = HotmSummaryCategory.UNLOCKS;
            }
            HotmTreePlannerView.processUiStateHelper(state5, hotmSummaryCategory);
            if (hotmPerkId2 != HotmPerkId.CORE_OF_THE_MOUNTAIN) {
                HotmTreePlannerView.processUiStateEntry(state, null);
            }
        }
        return Unit.INSTANCE;
    }
}
