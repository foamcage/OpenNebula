package zip.nebula.client.feature.inventoryqol.presets.ui;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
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
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.DensityKt;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Ref.FloatRef;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.custom.RecacheButtonWidget;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeCacheModel;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeSlotStatus;

/** Extracted helper routines for {@link PresetPagesOverlayView}. */
final class PresetPagesOverlayViewSections {
    private PresetPagesOverlayViewSections() {}

    static void renderSectionAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1831793341);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(abstractPresetOverlayFeature) : composer2.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(wardrobeSlot) : composer2.changedInstance(wardrobeSlot)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            boolean flag;
            boolean matched;
            boolean matched2;
            boolean matched3;
            label229: {
                flag = abstractPresetOverlayFeature.isEditModeActive();
                matched = wardrobeSlot.getStatus() == WardrobeSlotStatus.EQUIPPED;
                Integer renamingSlotIndex = abstractPresetOverlayFeature.getRenamingSlotIndex();
                int slotNumber = wardrobeSlot.getSlotNumber();
                matched2 = renamingSlotIndex != null && renamingSlotIndex == slotNumber;
                if (flag) {
                    Integer contextMenuSlotIndex = abstractPresetOverlayFeature.getContextMenuSlotIndex();
                    int slotNumber2 = wardrobeSlot.getSlotNumber();
                    if (contextMenuSlotIndex != null && contextMenuSlotIndex == slotNumber2) {
                        matched3 = true;
                        break label229;
                    }
                }
                matched3 = false;
            }
            boolean matched4 = matched3;
            boolean matched5 = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            Boolean boolVal = PresetPagesOverlayView.matchesSnakeMessagePrimary(state);
            matched5 = composer2.changed(state) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(abstractPresetOverlayFeature)) | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(wardrobeSlot));
            Object remembered2 = ComposeStateUtils.remember(composer2, matched5, () -> new PresetPagesOverlayView.AbstractPresetOverlayFeatureTaskPrimary(abstractPresetOverlayFeature, wardrobeSlot, state, null));
            EffectsKt.LaunchedEffect(boolVal, (Function2) remembered2, composer2, 0);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            boolean matched6 = PresetPagesOverlayView.matchesSnakeMessagePrimary(state) && !flag;
            long val;
            if (matched || matched4) {
                composer2.startReplaceGroup(-583169117);
                composer2.endReplaceGroup();
                val = color;
            } else if (matched6) {
                composer2.startReplaceGroup(-583167952);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorWithAlpha(color, 0.45F);
            } else {
                composer2.startReplaceGroup(-583166300);
                long color2 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            long val2;
            if (matched) {
                composer2.startReplaceGroup(-583162192);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorWithAlpha(color, 0.14F);
            } else if (matched6) {
                composer2.startReplaceGroup(-583160208);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val2 = color3;
            } else {
                composer2.startReplaceGroup(-583158744);
                composer2.endReplaceGroup();
                val2 = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            float amount;
            if (matched6) {
                byte sizeDp = 1;
                amount = ComposeUnits.dp((float) sizeDp);
            } else {
                byte sizeDp2 = 0;
                amount = ComposeUnits.dp((float) sizeDp2);
            }
            androidx.compose.runtime.State state4 = ComposeUiReflectBridge.AnimateAsStateKt_animateDpAsState_AjpBEmI(amount, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            Float amount2;
            if (matched2) {
                composer2.startReplaceGroup(-897817053);
                InfiniteTransition infiniteTransition = InfiniteTransitionKt.rememberInfiniteTransition(null, composer2, 0, 1);
                float amount3 = ((Number) InfiniteTransitionKt.animateFloat(infiniteTransition, 0.25F, 1.0F, ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(ComposeInteraction.tween(450, 0, null, 6), RepeatMode.Reverse, 0L, 4, null), null, composer2, 432 | InfiniteTransition.$stable | InfiniteRepeatableSpec.$stable << 9, 8).getValue()).floatValue();
                composer2.endReplaceGroup();
                amount2 = amount3;
            } else {
                composer2.startReplaceGroup(-897655296);
                composer2.endReplaceGroup();
                amount2 = null;
            }
            Float amount4 = amount2;
            Modifier Companion = Modifier.Companion;
            float amount5 = PresetPagesOverlayView.resolveRatioForSnakeMessage(state4);
            Modifier modifier = ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(Companion, 0.0F, ComposeUnits.dp(-amount5 + 0.0F), 1, null);
            byte sizeDp3 = 22;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            byte sizeDp4 = 87;
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.sizeWH(modifier, dpSize, ComposeUnits.dp((float) sizeDp4)), PresetPagesOverlayView.CORNER_SHAPE), ThemeColors.INSTANCE.surfaceVariant(composer2, 6), null, 2), PresetPagesOverlayView.computeTimestampSecondary(state3), null, 2);
            float amount6;
            if (!matched && !matched4 && !matched2) {
                double value = 0.5;
                amount6 = ComposeUnits.dp((float) value + 0.0F);
            } else {
                byte sizeDp5 = 1;
                amount6 = ComposeUnits.dp((float) sizeDp5);
            }
            long val3;
            if (amount4 != null) {
                float amount7 = amount4.floatValue();
                float amount8 = amount6;
                Modifier modifier3 = modifier2;
                long color4 = ComposeGraphics.colorWithAlpha(color, amount7);
                modifier2 = modifier3;
                amount6 = amount8;
                val3 = color4;
            } else {
                val3 = PresetPagesOverlayView.computeTimestampPrimary(state2);
            }
            Modifier modifier4 = ComposeInteraction.hoverable(PresetPagesOverlayView.transformModifier(modifier2, amount6, val3), mutableInteractionSource2, false, 2);
            if (flag) {
                composer2.startReplaceGroup(-583133307);
                composer2.endReplaceGroup();
                remembered2 = Modifier.Companion;
            } else {
                composer2.startReplaceGroup(-583130817);
                remembered2 = Modifier.Companion;
                MutableInteractionSource mutableInteractionSource3 = mutableInteractionSource2;
                Object item = null;
                boolean matched7 = false;
                Object item2 = null;
                Object item3 = null;
                boolean matched8 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(abstractPresetOverlayFeature)) | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(wardrobeSlot));
                Object cachedValue = composer2.rememberedValue();
                Object item4;
                if (!matched8 && cachedValue != Composer.Companion.getEmpty()) {
                    item4 = cachedValue;
                } else {
                    Object item5 = null;
                    Object item6 = null;
                    boolean matched9 = false;
                    Object item7 = null;
                    Modifier modifier5 = (Modifier) remembered2;
                    Modifier modifier6 = modifier4;
                    Function0 action = () -> PresetPagesOverlayView.onAbstractPresetOverlayFeatureExtra(abstractPresetOverlayFeature, wardrobeSlot);
                    modifier4 = modifier6;
                    remembered2 = modifier5;
                    mutableInteractionSource3 = mutableInteractionSource2;
                    item = item7;
                    matched7 = matched9;
                    item2 = item6;
                    item3 = item5;
                    composer2.updateRememberedValue(action);
                    item4 = action;
                }
                Modifier modifier7 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable((Modifier) remembered2, mutableInteractionSource3, (Indication) item, matched7, (String) item2, (Role) item3, (Function0) item4, 28), PointerIcon.Companion.getHand(), false, 2);
                composer2.endReplaceGroup();
                remembered2 = modifier7;
            }
            Modifier modifier8 = modifier4.then((Modifier) remembered2);
            byte sizeDp6 = 2;
            Modifier modifier9 = ComposeLayout.paddingAll(modifier8, ComposeUnits.dp((float) sizeDp6));
            byte sizeDp7 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier9);
            Modifier modifier11 = ComposeGraphics.background(Modifier.Companion, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), PresetPagesOverlayView.CORNER_SHAPE_PRIMARY);
            byte sizeDp8 = 0;
            Vertical top2 = Arrangement.INSTANCE.getTop();
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top2, start2, composer2, 14 & sizeDp8 >> 3 | 112 & sizeDp8 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier11);
            Composer composer5 = composer2;
            composer2.startReplaceGroup(-962083988);
            for (int i = 0; i < 4; i++) {
                PresetPagesOverlayView.renderSection(abstractPresetOverlayFeature, wardrobeSlot, i, flag, composer5, AbstractPresetOverlayFeature.COUNT | 14 & index | WardrobeSlot.COMPOSE_STABILITY << 3 | 112 & index);
            }
            composer5.endReplaceGroup();
            composer2.endNode();
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp9 = 1;
            SpacerKt.Spacer(ComposeLayout.height(Companion2, ComposeUnits.dp((float) sizeDp9)), composer2, 6);
            PresetPagesOverlayView.renderSectionAlt(abstractPresetOverlayFeature, wardrobeSlot, flag, matched4, composer2, AbstractPresetOverlayFeature.COUNT | 14 & index | WardrobeSlot.COMPOSE_STABILITY << 3 | 112 & index);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentAlt(abstractPresetOverlayFeature, wardrobeSlot, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer composer2, int idx) {
        boolean flag = false;
        composer2 = composer2.startRestartGroup(-2074424525);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(abstractPresetOverlayFeature) : composer2.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if (abstractPresetOverlayFeature.isRecachingPages()) {
                composer2.startReplaceGroup(1103458259);
                PresetPagesOverlayView.renderSectionNext(abstractPresetOverlayFeature, composer2, AbstractPresetOverlayFeature.COUNT | 14 & index);
                composer2.endReplaceGroup();
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentAlt(abstractPresetOverlayFeature, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            composer2.startReplaceGroup(1103485167);
            composer2.endReplaceGroup();
            boolean isEditModeActive = abstractPresetOverlayFeature.isEditModeActive();
            Iterable values = abstractPresetOverlayFeature.getCachedPages().getSnapshotStateMap().values();
            List list = CollectionsKt.sortedWith(values, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         WardrobeSlot cmpWardrobeSlot = (WardrobeSlot)_cmpA1;
         Comparable cmpSlotNumber = cmpWardrobeSlot.getSlotNumber();
         cmpWardrobeSlot = (WardrobeSlot)_cmpB1;
         Comparable cmpComparable = cmpSlotNumber;
         return ComparisonsKt.compareValues(cmpComparable, cmpWardrobeSlot.getSlotNumber());
      }));
            List list2;
            if (isEditModeActive) {
                Iterable iterable = list;
                Collection list3 = new ArrayList();
                for (Object item : iterable) {
                    WardrobeSlot wardrobeSlot = (WardrobeSlot) item;
                    if (wardrobeSlot.getPage() == abstractPresetOverlayFeature.getActiveSlotIndex() && wardrobeSlot.getStatus() != WardrobeSlotStatus.LOCKED) {
                        list3.add(item);
                    }
                }
                list2 = (List) list3;
            } else {
                Iterable iterable2 = list;
                Collection list4 = new ArrayList();
                for (Object item2 : iterable2) {
                    WardrobeSlot wardrobeSlot2 = (WardrobeSlot) item2;
                    if (wardrobeSlot2.getStatus() != WardrobeSlotStatus.LOCKED && wardrobeSlot2.getStatus() != WardrobeSlotStatus.EMPTY && PresetPagesOverlayView.matchesAbstractPresetOverlayFeature(abstractPresetOverlayFeature, wardrobeSlot2, abstractPresetOverlayFeature.getSlotNameDraft())) {
                        list4.add(item2);
                    }
                }
                list2 = (List) list4;
            }
            List list5 = list2;
            if (isEditModeActive) {
                list2 = CollectionsKt.emptyList();
            } else {
                Iterable iterable3 = list5;
                Collection list6 = new ArrayList();
                for (Object item3 : iterable3) {
                    WardrobeSlot wardrobeSlot3 = (WardrobeSlot) item3;
                    if (abstractPresetOverlayFeature.isSlotPinned(wardrobeSlot3.getSlotNumber())) {
                        list6.add(item3);
                    }
                }
                list2 = (List) list6;
            }
            List list7 = list2;
            if (list7.isEmpty()) {
                list2 = list5;
            } else {
                Iterable iterable4 = list5;
                Collection list8 = new ArrayList();
                for (Object item4 : iterable4) {
                    WardrobeSlot wardrobeSlot4 = (WardrobeSlot) item4;
                    if (!list7.contains(wardrobeSlot4)) {
                        list8.add(item4);
                    }
                }
                list2 = (List) list8;
            }
            List list9;
            List list10;
            int index2;
            label134: {
                list9 = list2;
                list10 = CollectionsKt.plus(list7, list9);
                long containerSize = abstractPresetOverlayFeature.getContainerSize();
                short mask = 232;
                int index3 = (int) (containerSize >> 32) - 8;
                index2 = Math.min(mask, index3);
                mask = 133;
                if (!isEditModeActive) {
                    if (mask > (int) (containerSize & 4294967295L)) {
                        flag = false;
                        break label134;
                    }
                }
                flag = true;
            }
            boolean matched = flag;
            byte sizeDp = 6;
            boolean matched2 = false;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp));
            Modifier Companion = Modifier.Companion;
            matched2 = false;
            Modifier modifier = ComposeLayout.width(Companion, ComposeUnits.dp((float) index2));
            sizeDp = 6;
            matched2 = false;
            Modifier modifier2 = InventoryPanelModifiers.inventoryPanelBackground(modifier, ComposeUnits.dp((float) sizeDp), composer2, 48);
            double value = 0.5;
            Modifier modifier3 = ComposeGraphics.border(modifier2, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), roundedCornerShape);
            Unit unit = Unit.INSTANCE;
            matched2 = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(abstractPresetOverlayFeature);
            Object obj = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item5;
            if (!matched2 && obj != Composer.Companion.getEmpty()) {
                item5 = obj;
            } else {
                Unit unit2 = unit;
                Modifier modifier4 = modifier3;
                PointerInputEventHandler abstractPresetOverlayFeatureHolder = new PresetPagesOverlayView.AbstractPresetOverlayFeatureHolder(abstractPresetOverlayFeature);
                modifier3 = modifier4;
                unit = unit2;
                composer2.updateRememberedValue(abstractPresetOverlayFeatureHolder);
                item5 = abstractPresetOverlayFeatureHolder;
            }
            Modifier modifier5 = SuspendingPointerInputFilterKt.pointerInput(modifier3, unit, (PointerInputEventHandler) item5);
            sizeDp = 5;
            matched2 = false;
            Modifier modifier6 = ComposeLayout.paddingAll(modifier5, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier6);
            PresetPagesOverlayView.renderSection(abstractPresetOverlayFeature, list5.size(), composer2, AbstractPresetOverlayFeature.COUNT | 14 & index);
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp3 = 3;
            SpacerKt.Spacer(ComposeLayout.height(Companion2, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
            if (list10.isEmpty()) {
                composer2.startReplaceGroup(1848622701);
                PresetPagesOverlayView.renderSectionFallback(abstractPresetOverlayFeature, composer2, AbstractPresetOverlayFeature.COUNT | 14 & index);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1848623415);
                PresetPagesOverlayView.renderSection(abstractPresetOverlayFeature, list7, list9, composer2, AbstractPresetOverlayFeature.COUNT | 14 & index);
                composer2.endReplaceGroup();
            }
            if (matched) {
                composer2.startReplaceGroup(1472799317);
                Modifier Companion3 = Modifier.Companion;
                sizeDp3 = 2;
                SpacerKt.Spacer(ComposeLayout.height(Companion3, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
                if (isEditModeActive) {
                    composer2.startReplaceGroup(1848626988);
                    PresetPagesOverlayView.renderSectionAux(abstractPresetOverlayFeature, composer2, AbstractPresetOverlayFeature.COUNT | 14 & index);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1848627660);
                    PresetPagesOverlayView.renderSectionExtra(abstractPresetOverlayFeature, composer2, AbstractPresetOverlayFeature.COUNT | 14 & index);
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1472906949);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentPrimary(abstractPresetOverlayFeature, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, int idx, boolean flag, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(863567514);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(abstractPresetOverlayFeature) : composer2.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? composer2.changed(wardrobeSlot) : composer2.changedInstance(wardrobeSlot)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changed(flag) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            ItemStack stack = (ItemStack) wardrobeSlot.getArmorItems().get(idx);
            int index2 = 0;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = (Modifier) obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            index2 = CustomInventoryFeature.INSTANCE.resolveCountForItemStackPrimary(stack);
            long val;
            if (!PresetPagesOverlayView.matchesSnakeMessageSecondary(state) || !flag && stack.isEmpty()) {
                composer2.startReplaceGroup(959709674);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.0F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(959708045);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.16F);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            item = Modifier.Companion;
            byte sizeDp = 18;
            item = ComposeInteraction.hoverable(ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp)), mutableInteractionSource2, false, 2);
            Object modifier;
            if (!flag) {
                composer2.startReplaceGroup(959716994);
                composer2.endReplaceGroup();
                modifier = Modifier.Companion;
            } else {
                composer2.startReplaceGroup(959714996);
                modifier = Modifier.Companion;
                MutableInteractionSource mutableInteractionSource3 = mutableInteractionSource2;
                Object item2 = null;
                boolean matched = false;
                Object item3 = null;
                Object item4 = null;
                boolean matched2 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(abstractPresetOverlayFeature)) | ((index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(wardrobeSlot)) | (index & 896) == 256;
                Object cachedValue = composer2.rememberedValue();
                Object item5;
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                    item5 = cachedValue;
                } else {
                    Object item6 = null;
                    Object item7 = null;
                    boolean matched3 = false;
                    Object item8 = null;
                    Modifier modifier2 = ((Modifier) modifier);
                    Modifier modifier3 = ((androidx.compose.ui.Modifier)(item));
                    Function0 action = () -> PresetPagesOverlayView.onAbstractPresetOverlayFeature(abstractPresetOverlayFeature, wardrobeSlot, idx);
                    item = modifier3;
                    modifier = modifier2;
                    mutableInteractionSource3 = mutableInteractionSource2;
                    item2 = item8;
                    matched = matched3;
                    item3 = item7;
                    item4 = item6;
                    composer2.updateRememberedValue(action);
                    item5 = action;
                }
                obj = ComposeInteraction.clickable(((Modifier) modifier), mutableInteractionSource3, (Indication) item2, matched, (String) item3, (Role) item4, (Function0) item5, 28);
                composer2.endReplaceGroup();
                modifier = obj;
            }
            obj = ((Modifier) item).then(((Modifier) modifier));
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched4 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched4);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            if (index2 != 0) {
                composer2.startReplaceGroup(-2001823436);
                item = boxScope.matchParentSize(Modifier.Companion);
                byte sizeDp3 = 1;
                BoxKt.Box(ComposeGraphics.background(ComposeLayout.paddingAll(((androidx.compose.ui.Modifier)(item)), ComposeUnits.dp((float) sizeDp3)), CustomInventoryFeature.INSTANCE.resolveTimestampForCount(index2), CustomInventoryFeature.INSTANCE.getShape()), composer2, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1926872894);
                composer2.endReplaceGroup();
            }
            BoxKt.Box(ComposeGraphics.background(boxScope.matchParentSize(Modifier.Companion), PresetPagesOverlayView.computeTimestampFallback(state2), PresetPagesOverlayView.CORNER_SHAPE_PRIMARY), composer2, 0);
            Identifier slotPlaceholderIcon = abstractPresetOverlayFeature.getSlotPlaceholderIcon(idx);
            if (stack.isEmpty()) {
                composer2.startReplaceGroup(-1926724435);
                if (slotPlaceholderIcon == null) {
                    composer2.startReplaceGroup(-1926724436);
                    composer2.endReplaceGroup();
                    item = null;
                } else {
                    composer2.startReplaceGroup(-1926724435);
                    item = Modifier.Companion;
                    byte sizeDp4 = 16;
                    boolean matched5 = false;
                    item = ComposeLayout.size(((androidx.compose.ui.Modifier)(item)), ComposeUnits.dp((float) sizeDp4));
                    matched5 = composer2.changedInstance(slotPlaceholderIcon);
                    Object cachedValue2 = composer2.rememberedValue();
                    if (!matched5 && cachedValue2 != Composer.Companion.getEmpty()) {
                        modifier = cachedValue2;
                    } else {
                        Modifier modifier5 = ((androidx.compose.ui.Modifier)(item));
                        Function3 content = (graphics, number, number2) -> PresetPagesOverlayView.onResourceId(slotPlaceholderIcon, (GuiGraphicsExtractor) graphics, ((java.lang.Number) number).floatValue(), ((java.lang.Number) number2).floatValue());
                        item = modifier5;
                        Object content2 = content;
                        composer2.updateRememberedValue(content2);
                        modifier = ((content2));
                    }
                    ComposeGuiBridge.renderSection(((androidx.compose.ui.Modifier)(item)), (Function3) modifier, composer2, 6, 0);
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-2001810913);
                item = Modifier.Companion;
                byte sizeDp5 = 16;
                boolean matched6 = false;
                item = ComposeLayout.size(((androidx.compose.ui.Modifier)(item)), ComposeUnits.dp((float) sizeDp5));
                boolean matched7 = false;
                boolean matched8 = true;
                Object item9 = null;
                matched6 = composer2.changedInstance(stack);
                Object cachedValue3 = composer2.rememberedValue();
                Object item10;
                if (!matched6 && cachedValue3 != Composer.Companion.getEmpty()) {
                    item10 = cachedValue3;
                } else {
                    Object item11 = null;
                    boolean matched9 = true;
                    boolean matched10 = false;
                    Modifier modifier6 = ((androidx.compose.ui.Modifier)(item));
                    Function0 action2 = () -> PresetPagesOverlayView.transformItemStack(stack);
                    item = modifier6;
                    matched7 = matched10;
                    matched8 = matched9;
                    item9 = item11;
                    composer2.updateRememberedValue(action2);
                    item10 = action2;
                }
                BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(((androidx.compose.ui.Modifier)(item)), matched7, matched8, (Function2) item9, (Function0) item10, 5, null), composer2, 0);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContent(abstractPresetOverlayFeature, wardrobeSlot, idx, flag, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
