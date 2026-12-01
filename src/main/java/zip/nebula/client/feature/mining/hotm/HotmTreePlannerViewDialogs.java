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
final class HotmTreePlannerViewDialogs {
    private HotmTreePlannerViewDialogs() {}

    static void renderSectionExtra(int idx, String str, Modifier modifier, Composer composer2, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1883599292);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((changed & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            byte sizeDp = 2;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            int index2 = 48 | 14 & index >> 6;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            HotmTreePlannerView.renderSectionAlt(String.valueOf(idx), NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(18), null, null, 0, composer2, 3072, 112);
            HotmTreePlannerView.renderSectionAlt(str, NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer2, 6), TextUnitKt.getSp(12), null, null, 0, composer2, 3072 | 14 & index >> 3, 112);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured12 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentAlt(idx, str, captured12, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static int resolveCountForHotmPlan(HotmPlan hotmPlan) {
        Iterable entries = HotmPowderType.getEntries();
        Collection list = new ArrayList();
        for (Object item : entries) {
            HotmPowderType hotmPowderType = (HotmPowderType) item;
            Iterable iterable = hotmPlan.resolveItems(hotmPowderType);
            CollectionsKt.addAll(list, iterable);
        }
        List list2 = (List) list;
        Iterable iterable2 = list2;
        Collection set = new LinkedHashSet();
        for (Object item2 : iterable2) {
            HotmMilestone hotmMilestone = (HotmMilestone) item2;
            set.add(hotmMilestone.getPerkId());
        }
        Set set2 = (Set) set;
        int count = list2.size();
        Iterable unlocks = hotmPlan.getUnlocks();
        int idx = count;
        if (unlocks instanceof Collection && ((Collection) unlocks).isEmpty()) {
            count = 0;
        } else {
            int index = 0;
            for (Object item3 : unlocks) {
                String str = (String) item3;
                if (!set2.contains(str)) {
                    if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            count = index;
        }
        int index2 = count;
        return idx + index2;
    }

    static void renderSectionAlt(HotmPlan hotmPlan, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1239996601);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(hotmPlan) : composer2.changedInstance(hotmPlan)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Iterable entries = HotmPowderType.getEntries();
            int index2 = 0;
            for (Object item : entries) {
                HotmPowderType hotmPowderType = (HotmPowderType) item;
                int count = hotmPlan.resolveItems(hotmPowderType).size();
                index2 += count;
            }
            byte sizeDp = 8;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp3 = 4;
            NebulaUiPrimitives.renderSection("Current plan", ComposeLayout.paddingLTRB(Companion2, ComposeUnits.dp((float) sizeDp3), 0.0F, 0.0F, 0.0F, 14), composer2, 54, 0);
            final int captured11 = index2;
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(-506787830, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> HotmTreePlannerView.composeContentExtra(hotmPlan, captured11, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48, 1);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentAlt(hotmPlan, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit composeContentSecondary(HotmTreePlannerView.HotmPlanChoice hotmPlanChoice, boolean flag, RowScope rowScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            String name = hotmPlanChoice.getName();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val;
            if (flag) {
                composer.startReplaceGroup(1276004694);
                long color = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
                val = color;
            } else {
                composer.startReplaceGroup(1276005684);
                long color2 = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
                val = color2;
            }
            HotmTreePlannerView.renderSectionAlt(name, body_style, val, TextUnitKt.getSp(13), null, null, 1, composer, 1575936, 48);
            HotmTreePlannerView.renderSectionAlt(hotmPlanChoice.getPreset() == HotmPresetPlanType.CUSTOM ? "Custom plan" : "Built-in preset", NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onSurface(composer, 6), TextUnitKt.getSp(11), null, null, 0, composer, 3072, 112);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit onItemSet(Set set, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, float floatVal6, long longVal, long longVal2, DrawScope drawScope) {
        Iterable entries = HotmPerkId.getEntries();
        for (Object item : entries) {
            HotmPerkId hotmPerkId2 = (HotmPerkId) item;
            Sequence sequence = SequencesKt.filter(CollectionsKt.asSequence(HotmPerkId.getEntries()), ((kotlin.jvm.functions.Function1) hotmPerkId -> HotmTreePlannerView.matchesHotmPerkId(hotmPerkId2, (HotmPerkId) hotmPerkId)));
            for (Object item2 : KotlinResultUtils.iterable(sequence)) {
                HotmPerkId hotmPerkId3 = (HotmPerkId) item2;
                boolean flag = set.contains(hotmPerkId2.getLabel()) && set.contains(hotmPerkId3.getLabel());
                float amount = ComposeGraphics.drawScopeToPx(drawScope, floatVal) + ComposeGraphics.drawScopeToPx(drawScope, floatVal2) * (float) hotmPerkId2.getCountPrimary() + ComposeGraphics.drawScopeToPx(drawScope, floatVal3) / (float) 2;
                float amount2 = ComposeGraphics.drawScopeToPx(drawScope, floatVal4) + ComposeGraphics.drawScopeToPx(drawScope, floatVal5) * (float) (10 - hotmPerkId2.getCount()) + ComposeGraphics.drawScopeToPx(drawScope, floatVal6) / (float) 2;
                long val = (long) Float.floatToRawIntBits(amount);
                long val2 = (long) Float.floatToRawIntBits(amount2);
                long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
                float amount3 = ComposeGraphics.drawScopeToPx(drawScope, floatVal) + ComposeGraphics.drawScopeToPx(drawScope, floatVal2) * (float) hotmPerkId3.getCountPrimary() + ComposeGraphics.drawScopeToPx(drawScope, floatVal3) / (float) 2;
                float amount4 = ComposeGraphics.drawScopeToPx(drawScope, floatVal4) + ComposeGraphics.drawScopeToPx(drawScope, floatVal5) * (float) (10 - hotmPerkId3.getCount()) + ComposeGraphics.drawScopeToPx(drawScope, floatVal6) / (float) 2;
                byte sizeDp = 0;
                val2 = (long) Float.floatToRawIntBits(amount3);
                long val4 = (long) Float.floatToRawIntBits(amount4);
                long val5 = ComposeUnits.offset(val2 << 32 | val4 & 4294967295L);
                Pair pair = HotmTreePlannerView.resolvePairForTimestamp(val3, val5, ComposeGraphics.drawScopeToPx(drawScope, floatVal3) / (float) 2, ComposeGraphics.drawScopeToPx(drawScope, floatVal6) / (float) 2);
                long val6 = ComposeUnits.offsetUnbox((Offset) pair.component1());
                long val7 = ComposeUnits.offsetUnbox((Offset) pair.component2());
                if (flag) {
                    sizeDp = 2;
                    ComposeGraphics.drawLine(drawScope, longVal, val6, val7, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp)), ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480);
                } else {
                    sizeDp = 1;
                    ComposeGraphics.drawLine(drawScope, longVal2, val6, val7, ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp)), ComposeGraphics.strokeCapRound(), null, 0.0F, null, 0, 480);
                }
            }
        }
        return Unit.INSTANCE;
    }

    static Unit composeContentExtra(HotmPlan hotmPlan, int idx, ColumnScope columnScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 14;
            Modifier modifier2 = ComposeLayout.paddingHVDefault(modifier, 0.0F, ComposeUnits.dp((float) sizeDp), 1);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            int count = hotmPlan.getUnlocks().size();
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp2 = 16;
            HotmTreePlannerView.renderSectionExtra(count, "Unlocks", ComposeLayout.paddingLTRB(modifier4, ComposeUnits.dp((float) sizeDp2), 0.0F, 0.0F, 0.0F, 14), composer, 48, 0);
            modifier = Modifier.Companion;
            sizeDp2 = 1;
            modifier = ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp2));
            sizeDp2 = 36;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp2)), ThemeColors.INSTANCE.divider(composer, 6), null, 2), composer, 0);
            modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            sizeDp2 = 16;
            HotmTreePlannerView.renderSectionExtra(idx, "Level targets", ComposeLayout.paddingLTRB(modifier4, ComposeUnits.dp((float) sizeDp2), 0.0F, 0.0F, 0.0F, 14), composer, 48, 0);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Pair resolvePairForTimestamp(long longVal, long longVal2, float floatVal, float floatVal2) {
        int idx = (int) (longVal & 4294967295L);
        int index = 0;
        float amount = Float.intBitsToFloat(idx);
        idx = (int) (longVal2 & 4294967295L);
        index = 0;
        Pair pair;
        if (amount == Float.intBitsToFloat(idx)) {
            index = (int) (longVal2 >> 32);
            amount = Float.intBitsToFloat(index);
            index = (int) (longVal >> 32);
            float amount2 = amount > Float.intBitsToFloat(index) ? 1.0F : -1.0F;
            index = (int) (longVal >> 32);
            Offset offset = ComposeUnits.offsetBox(ComposeTextUnitReflectBridge.Offset_copy_dBAh8RU$default(longVal, Float.intBitsToFloat(index) + floatVal * amount2, 0.0F, 2, null));
            index = (int) (longVal2 >> 32);
            pair = TuplesKt.to(offset, ComposeUnits.offsetBox(ComposeTextUnitReflectBridge.Offset_copy_dBAh8RU$default(longVal2, Float.intBitsToFloat(index) - floatVal * amount2, 0.0F, 2, null)));
        } else {
            index = (int) (longVal2 & 4294967295L);
            amount = Float.intBitsToFloat(index);
            index = (int) (longVal & 4294967295L);
            float amount3 = amount > Float.intBitsToFloat(index) ? 1.0F : -1.0F;
            index = (int) (longVal & 4294967295L);
            Offset offset2 = ComposeUnits.offsetBox(ComposeTextUnitReflectBridge.Offset_copy_dBAh8RU$default(longVal, 0.0F, Float.intBitsToFloat(index) + floatVal2 * amount3, 1, null));
            index = (int) (longVal2 & 4294967295L);
            pair = TuplesKt.to(offset2, ComposeUnits.offsetBox(ComposeTextUnitReflectBridge.Offset_copy_dBAh8RU$default(longVal2, 0.0F, Float.intBitsToFloat(index) - floatVal2 * amount3, 1, null)));
        }
        return pair;
    }

    static int resolveCountForHotmPerkId(HotmPerkId hotmPerkId, HotmPlan hotmPlan) {
        List list = hotmPlan.resolveItemsAlt(hotmPerkId);
        if (hotmPerkId != HotmPerkId.CORE_OF_THE_MOUNTAIN) {
            Object intVal = (CollectionsKt.maxOrNull(((Iterable<Comparable>)(list))));
            int idx = (intVal != null ? ((Integer) intVal) : 0) + 10;
            Integer index = hotmPerkId.getIndex();
            return RangesKt.coerceIn(idx, 1, index != null ? index : 1);
        } else {
            Iterable intRange = new IntRange(1, 10);
            Iterator it = intRange.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    int index2 = ((Number) item).intValue();
                    if (list.contains(index2)) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            return (Integer) obj != null ? (Integer) obj : 10;
        }
    }

    static void renderSectionExtra(Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(194523605);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(block) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            int index2 = 0;
            Object remembered = ComposeStateUtils.remember(composer2, () -> HotmTreePlannerView.LayoutMeasurePolicy.INSTANCE);
            MeasurePolicy measurePolicy2 = (MeasurePolicy) remembered;
            index2 = 432 | 14 & index;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier);
            block.invoke(composer2, 14 & index3 >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContent(block, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit onUiState(MutableState state, String str) {
      try {
        CharSequence text = str;
        Appendable sb = new StringBuilder();
        int idx = 0;
        for (int i = text.length(); idx < i; idx++) {
            char ch = text.charAt(idx);
            if (Character.isDigit(ch)) {
                sb.append(ch);
            }
        }
        HotmTreePlannerView.processUiStateData(state, StringsKt.take(((StringBuilder) sb).toString(), 3));
        return Unit.INSTANCE;
    
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }
}
