package zip.nebula.client.feature.mining.hotm;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.FloatState;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.TransformOrigin;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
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
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.KeyboardType;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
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
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.runtime.HotmPlanSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class HotmTreePlannerView {

    public static final float RATIO;

    public static final List items;

    static final void renderSection(HotmSummaryCategory hotmSummaryCategory, int changed, boolean enabled, Function0 action, Composer composer, int primaryChanged) {
        HotmTreePlannerViewComponents.renderSection(hotmSummaryCategory, changed, enabled, action, composer, primaryChanged);
    }

    static final String resolveLabelForHotmPlan(HotmPlan hotmPlan) {
        Iterable entries = HotmPowderType.getEntries();
        int changed = 0;
        for (Object item : entries) {
            HotmPowderType hotmPowderType = (HotmPowderType) item;
            int count = hotmPlan.resolveItems(hotmPowderType).size();
            changed += count;
        }
        return hotmPlan.getUnlocks().size() + " unlocks \u00b7 " + changed + " level targets";
    }

    static final void processHotmPlan(HotmPlan hotmPlan, HotmPerkId hotmPerkId, boolean enabled, String label, Function0 action, Function1 callback, Function1 primaryCallback, Function2 block, Modifier modifier, Composer composer, int changed, int defaultFlags) {
        HotmTreePlannerViewSections.processHotmPlan(hotmPlan, hotmPerkId, enabled, label, action, callback, primaryCallback, block, modifier, composer, changed, defaultFlags);
    }

    public static final Unit onSnakeMessage(androidx.compose.runtime.State state, MutableFloatState floatState, MutableFloatState primaryFloatState, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setScaleX(resolveRatioForSnakeMessagePrimary(state));
        graphicsLayerScope.setScaleY(resolveRatioForSnakeMessagePrimary(state));
        graphicsLayerScope.setTranslationX(resolveRatioForProgressStateFallback(floatState));
        graphicsLayerScope.setTranslationY(resolveRatioForProgressStatePrimary(primaryFloatState));
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setTransformOrigin___ExYCQ(graphicsLayerScope, ComposeGraphicsReflectBridge.TransformOrigin$Companion_getCenter_SzJe1aQ(TransformOrigin.Companion));
        return Unit.INSTANCE;
    }

    static final void renderSection(Function0 action, Composer composer, int changed) {
        HotmTreePlannerViewComponents.renderSection(action, composer, changed);
    }

    static final long computeTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final DisposableEffectResult computeDisposableEffectResult(MutableState state, DisposableEffectScope disposableEffectScope) {
        boolean enabled = computeHotmTransferMode(state) != null;
        if (enabled) {
            HotmPlannerScreen.INSTANCE.getEscBlockedState().setValue(true);
        }
        return new HotmTreePlannerView.EnabledHolder(enabled);
    }

    static final void renderSectionAlt(String label, String primaryLabel, long colorValue, Composer composer, int changed, int defaultFlags) {
        HotmTreePlannerViewComponents.renderSectionAlt(label, primaryLabel, colorValue, composer, changed, defaultFlags);
    }

    public static final Unit onUiState(MutableState state) {
        processUiStateSecondaryAlt(state, false);
        return Unit.INSTANCE;
    }

    static final void renderSection(String label, String primaryLabel, String secondaryLabel, Function0 action, Function2 block, Composer composer, int changed, int defaultFlags) {
        HotmTreePlannerViewComponents.renderSection(label, primaryLabel, secondaryLabel, action, block, composer, changed, defaultFlags);
    }

    static final long computeTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final int resolveCountForHotmPerkId(HotmPerkId hotmPerkId, HotmPlan hotmPlan) {
        return HotmTreePlannerViewDialogs.resolveCountForHotmPerkId(hotmPerkId, hotmPlan);
    }

    static final void renderSectionAlt(HotmPlan hotmPlan, Composer composer, int changed) {
        HotmTreePlannerViewDialogs.renderSectionAlt(hotmPlan, composer, changed);
    }

    public static final Unit onUiStatePrimary(MutableState state) {
        processUiStateSecondaryAlt(state, !matchesUiStateSecondary(state));
        return Unit.INSTANCE;
    }

    static final boolean matchesSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit composeContent(boolean enabled, boolean primaryEnabled, HotmPerkId hotmPerkId, Function1 callback, boolean secondaryEnabled, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            NebulaUiPrimitives.renderSection(enabled || primaryEnabled || hotmPerkId.getIndex() == null, callback, null, secondaryEnabled, composer, 0, 4);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final HotmTransferMode computeHotmTransferMode(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (HotmTransferMode) primaryState.getValue();
    }

    static final Pair resolvePairForTimestamp(long colorValue, long primaryColorValue, float dimension, float primaryDimension) {
        return HotmTreePlannerViewDialogs.resolvePairForTimestamp(colorValue, primaryColorValue, dimension, primaryDimension);
    }

    public static final Unit onFunction(Function1 callback, Function0 action, MutableState state) {
        callback.invoke(computeHotmPlannerConfigPrimary(state).getHotmPlannerAlt());
        action.invoke();
        return Unit.INSTANCE;
    }

    public static final Unit onUiState(MutableState state, String label) {
        return HotmTreePlannerViewDialogs.onUiState(state, label);
    }

    static final boolean matchesUiState(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    public static final Unit composeContent(float dimension, Function0 action, int changed, Composer composer, int primaryChanged) {
        renderSection(dimension, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(HotmPlannerConfig hotmPlannerConfig, Function1 callback, Function1 primaryCallback, Composer primaryComposer, int changed) {
        if (primaryComposer.shouldExecute((changed & 3) != 2, changed & 1)) {
            renderSectionExtra(ComposableLambdaKt.rememberComposableLambda(-618459426, true, ((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentPrimary(hotmPlannerConfig, callback, primaryCallback, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 6);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveIntro(HotmPlannerConfig hotmPlannerConfig, Function1 callback, Function1 primaryCallback, Function0 action, Function1 secondaryCallback, Function1 activeCallback, LazyListScope lazyListScope) {
        ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, "intro", null, HotmTreePlannerView.PlanPickerHeaderContent.INSTANCE.getHeaderContentLambda(), 2, null);
        ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, "presets", null, ComposableLambdaKt.composableLambdaInstance(1153133568, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> HotmTreePlannerView.composeContentSecondary(hotmPlannerConfig, callback, primaryCallback, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 2, null);
        ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, "custom", null, ComposableLambdaKt.composableLambdaInstance(-562465023, true, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> HotmTreePlannerView.composeContentData(hotmPlannerConfig, action, secondaryCallback, activeCallback, (androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue()))), 2, null);
        return Unit.INSTANCE;
    }

    static final void renderSectionExtra(int changed, String label, Modifier modifier, Composer composer, int primaryChanged, int defaultFlags) {
        HotmTreePlannerViewDialogs.renderSectionExtra(changed, label, modifier, composer, primaryChanged, defaultFlags);
    }

    static final void processProgressState(MutableFloatState floatState, float dimension) {
        floatState.setFloatValue(dimension);
    }

    static final void processProgressStatePrimary(MutableFloatState floatState, float dimension) {
        floatState.setFloatValue(dimension);
    }

    public static final Unit onUiState(MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, MutableState targetState) {
        if (matchesUiStateFallback(state)) {
            processUiState(primaryState, secondaryState, activeState, state, currentState, computeHotmPlannerConfigPrimary(primaryState).getHotmPlannerSecondary());
            processUiStateItem(targetState, HotmPlannerTab.LIBRARY);
        } else {
            processUiStatePrimary(state, true);
        }
        return Unit.INSTANCE;
    }

    static final void renderSection(HotmPlannerConfig hotmPlannerConfig, Function1 callback, Function1 primaryCallback, Function1 secondaryCallback, Function1 activeCallback, Function0 action, Modifier modifier, Composer composer, int changed, int defaultFlags) {
        HotmTreePlannerViewComponents.renderSection(hotmPlannerConfig, callback, primaryCallback, secondaryCallback, activeCallback, action, modifier, composer, changed, defaultFlags);
    }

    public static final void renderSection(HotmPlanSettingState hotmPlanSettingState, Modifier modifier, Composer composer, int changed, int defaultFlags) {
        HotmTreePlannerViewSections.renderSection(hotmPlanSettingState, modifier, composer, changed, defaultFlags);
    }

    public static final Unit onUiState(MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, MutableState targetState, String label) {
        processUiState(state, primaryState, secondaryState, activeState, currentState, targetState, HotmPlannerConfig.copyWithDefaults(computeHotmPlannerConfigPrimary(state), 0, HotmPresetPlanType.CUSTOM, null, null, null, label, 29, null));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(int changed, String label, Modifier modifier, int primaryChanged, int secondaryChanged, Composer composer, int activeChanged) {
        renderSectionExtra(changed, label, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1), secondaryChanged);
        return Unit.INSTANCE;
    }

    static final float resolveRatioForProgressState(MutableFloatState floatState) {
        FloatState primaryFloatState = floatState;
        return primaryFloatState.getFloatValue();
    }

    public static final Unit composeContent(Density density, Function1 callback, androidx.compose.runtime.State state, androidx.compose.runtime.State primaryState, MutableFloatState floatState, MutableFloatState primaryFloatState, HotmPlan hotmPlan, HotmPerkId hotmPerkId, Function1 primaryCallback, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int changed) {
        return HotmTreePlannerViewComponents.composeContent(density, callback, state, primaryState, floatState, primaryFloatState, hotmPlan, hotmPerkId, primaryCallback, boxWithConstraintsScope, composer, changed);
    }

    static final List resolveItemsForUiState(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (List) primaryState.getValue();
    }

    static final float resolveRatioForProgressStatePrimary(MutableFloatState floatState) {
        FloatState primaryFloatState = floatState;
        return primaryFloatState.getFloatValue();
    }

    static final boolean matchesUiStatePrimary(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    static final float resolveRatioForSnakeMessage(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    public static final Unit onItemSet(Set set, float dimension, float primaryDimension, float secondaryDimension, float activeDimension, float currentDimension, float targetDimension, long colorValue, long primaryColorValue, DrawScope drawScope) {
        return HotmTreePlannerViewDialogs.onItemSet(set, dimension, primaryDimension, secondaryDimension, activeDimension, currentDimension, targetDimension, colorValue, primaryColorValue, drawScope);
    }

    public static final Unit onFunctionAlt(Function1 callback, float dimension, int changed) {
        callback.invoke(dimension + (float) changed * 0.1F);
        return Unit.INSTANCE;
    }

    static final void processFunction(Function1 callback, MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, MutableState targetState, MutableState innerState, List list) {
        HotmImportMerge hotmImportMerge = HotmPlanSharingCodec.resolveCustomPlan(computeHotmPlannerConfigPrimary(state), computeHotmPlannerConfig(primaryState), list);
        HotmPlannerConfig hotmPlannerAlt = hotmImportMerge.getPersisted().getHotmPlannerAlt();
        processUiStatePrimaryExtra(primaryState, hotmPlannerAlt);
        processUiStateSecondary(state, hotmImportMerge.getDraft());
        callback.invoke(hotmPlannerAlt);
        processUiStateEntry(secondaryState, null);
        processUiStateFallback(activeState, false);
        processUiStatePrimary(currentState, false);
        processUiStatePrimarySecondary(targetState, hotmImportMerge.getDraft().getText());
        processUiStateItem(innerState, HotmPlannerTab.LIBRARY);
    }

    public static final int resolveCountForHotmPlan(HotmPlan hotmPlan) {
        return HotmTreePlannerViewDialogs.resolveCountForHotmPlan(hotmPlan);
    }

    public static final Unit onUiStatePrimary(MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, MutableState targetState) {
        processUiState(state, primaryState, secondaryState, activeState, currentState, targetState, HotmPlannerConfig.copyWithDefaults(computeHotmPlannerConfigPrimary(state), null, null, 3, null));
        return Unit.INSTANCE;
    }

    public static final void renderSectionAlt(String label, TextStyle textStyle, long colorValue, long primaryColorValue, Modifier modifier, TextAlign textAlign, int changed, Composer composer, int primaryChanged, int defaultFlags) {
        HotmTreePlannerViewSections.renderSectionAlt(label, textStyle, colorValue, primaryColorValue, modifier, textAlign, changed, composer, primaryChanged, defaultFlags);
    }

    public static final Unit onFunction(Function1 callback, HotmSummaryCategory hotmSummaryCategory) {
        callback.invoke(hotmSummaryCategory);
        return Unit.INSTANCE;
    }

    static final void processUiState(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    public static final Unit onUiStateSecondary(MutableState state) {
        processUiStateExtra(state, null);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(List list, HotmPlanSettingState hotmPlanSettingState, androidx.compose.runtime.State state, MutableState primaryState, ColumnScope columnScope, Composer composer, int changed) {
        return HotmTreePlannerViewComponents.composeContentExtra(list, hotmPlanSettingState, state, primaryState, columnScope, composer, changed);
    }

    static final void processUiStatePrimary(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    public static final Unit onFunctionPrimary(Function1 callback, float dimension, int changed) {
        callback.invoke(dimension + (float) changed * 0.1F);
        return Unit.INSTANCE;
    }

    static final Modifier transformModifier(Modifier modifier, Function1 callback) {
        return SuspendingPointerInputFilterKt.pointerInput(modifier, callback, new HotmTreePlannerView.FunctionHolder(callback));
    }

    public static final Unit composeContentSecondary(String label, String primaryLabel, long colorValue, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionAlt(label, primaryLabel, colorValue, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(Function2 block, int changed, Composer composer, int primaryChanged) {
        renderSectionExtra(block, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onUiState(MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState) {
        processUiStateEntry(state, null);
        processUiStateFallback(primaryState, false);
        processUiStatePrimary(secondaryState, false);
        processUiStateItem(activeState, HotmPlannerTab.LIBRARY);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(HotmPlan hotmPlan, int changed, ColumnScope columnScope, Composer composer, int primaryChanged) {
        return HotmTreePlannerViewDialogs.composeContentExtra(hotmPlan, changed, columnScope, composer, primaryChanged);
    }

    public static final Unit onFunctionAlt(Function1 callback, float dimension) {
        callback.invoke(dimension - 0.1F);
        return Unit.INSTANCE;
    }

    static final long computeTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit composeContentPrimary(HotmPlannerConfig hotmPlannerConfig, Function1 callback, Function1 primaryCallback, Composer composer, int changed) {
        return HotmTreePlannerViewComponents.composeContentPrimary(hotmPlannerConfig, callback, primaryCallback, composer, changed);
    }

    public static final Unit onFunctionExtra(Function1 callback, HotmPresetPlanType hotmPresetPlanType) {
        callback.invoke(hotmPresetPlanType);
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, List list, Function1 callback, Function1 primaryCallback, Modifier modifier, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionAlt(hotmPlan, hotmSummaryCategory, list, callback, primaryCallback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(HotmPlanSettingState hotmPlanSettingState, Modifier modifier, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSection(hotmPlanSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateAlt(MutableState state, HotmPlan hotmPlan, MutableState primaryState, MutableState secondaryState, MutableState activeState, Integer count, boolean enabled) {
        return HotmTreePlannerViewComponents.onUiStateAlt(state, hotmPlan, primaryState, secondaryState, activeState, count, enabled);
    }

    static final void processHotmPlan(HotmPlan hotmPlan, MutableState state, MutableState primaryState, HotmPerkId hotmPerkId, Integer count, boolean enabled) {
        HotmPlan primaryHotmPlan = enabled && !hotmPlan.getUnlocks().contains(hotmPerkId.getLabel()) ? HotmPlan.copyWithDefaults(hotmPlan, 0, CollectionsKt.plus(hotmPlan.getUnlocks(), hotmPerkId.getLabel()), null, null, null, null, 61, null) : hotmPlan;
        if (count != null && hotmPerkId.getIndex() != null) {
            primaryHotmPlan = primaryHotmPlan.resolveHotmPlanAlt(hotmPerkId, count);
        }
        processUiStatePrimaryAlt(state, primaryHotmPlan);
        processUiStateData(primaryState, String.valueOf(resolveCountForHotmPerkId(hotmPerkId, primaryHotmPlan)));
    }

    public static final Unit onUiStateAlt(MutableState state, boolean enabled) {
        processUiState(state, enabled);
        return Unit.INSTANCE;
    }

    public static final Unit onUiState(MutableState state, MutableState primaryState, MutableState secondaryState) {
        processUiState(state, primaryState, secondaryState);
        return Unit.INSTANCE;
    }

    static final boolean matchesUiStateSecondary(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    static final long computeTimestampFallback(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final int transformCount(int changed, int primaryChanged, int secondaryChanged) {
        return transformCountPrimary(changed, primaryChanged, secondaryChanged);
    }

    public static final void processFunctionPrimary(Function1 callback, MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, MutableState targetState, MutableState innerState, List list) {
        processFunction(callback, state, primaryState, secondaryState, activeState, currentState, targetState, innerState, list);
    }

    static final boolean matchesSnakeMessagePrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit composeContentAlt(HotmPlannerConfig hotmPlannerConfig, Function0 action, Function1 callback, Function1 primaryCallback, Composer primaryComposer, int changed) {
        if (primaryComposer.shouldExecute((changed & 3) != 2, changed & 1)) {
            renderSectionExtra(ComposableLambdaKt.rememberComposableLambda(1960909279, true, ((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentPrimary(hotmPlannerConfig, action, callback, primaryCallback, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 6);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateExtra(MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, MutableState targetState, HotmPresetPlanType hotmPresetPlanType) {
        processUiState(state, primaryState, secondaryState, activeState, currentState, targetState, HotmPlannerConfig.copyWithDefaults(computeHotmPlannerConfigPrimary(state), 0, hotmPresetPlanType, null, null, null, null, 61, null));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(String label, String primaryLabel, String secondaryLabel, Function0 action, Function2 block, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSection(label, primaryLabel, secondaryLabel, action, block, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    static final void renderSection(HotmPerkId hotmPerkId, boolean enabled, boolean primaryEnabled, Modifier modifier, Function0 action, Composer composer, int changed) {
        HotmTreePlannerViewComponents.renderSection(hotmPerkId, enabled, primaryEnabled, modifier, action, composer, changed);
    }

    static final void renderSection(HotmPlan hotmPlan, HotmPerkId hotmPerkId, float dimension, Function1 callback, Modifier modifier, Function1 primaryCallback, Composer composer, int changed, int defaultFlags) {
        HotmTreePlannerViewComponents.renderSection(hotmPlan, hotmPerkId, dimension, callback, modifier, primaryCallback, composer, changed, defaultFlags);
    }

    public static final Unit composeContentSecondary(HotmTreePlannerView.HotmPlanChoice hotmPlanChoice, boolean enabled, RowScope rowScope, Composer composer, int changed) {
        return HotmTreePlannerViewDialogs.composeContentSecondary(hotmPlanChoice, enabled, rowScope, composer, changed);
    }

    static final void processUiState(MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, HotmPlannerConfig hotmPlannerConfig) {
        processUiStateSecondary(state, hotmPlannerConfig);
        processUiStateEntry(primaryState, null);
        processUiStateFallback(secondaryState, false);
        processUiStatePrimary(activeState, false);
        processUiStatePrimarySecondary(currentState, hotmPlannerConfig.getText());
    }

    static final void processUiStateAlt(MutableState state, List list) {
        state.setValue(list);
    }

    static final HotmSummaryCategory computeHotmSummaryCategory(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (HotmSummaryCategory) primaryState.getValue();
    }

    static final boolean matchesSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final String resolveLabelForUiState(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (String) primaryState.getValue();
    }

    static final void processUiStateExtra(MutableState state, HotmTransferMode hotmTransferMode) {
        state.setValue(hotmTransferMode);
    }

    static final Modifier transformModifier(Modifier modifier, boolean enabled, Function0 action, Composer composer, int changed, int defaultFlags) {
        if ((defaultFlags & 1) != 0) {
            enabled = true;
        }
        boolean matched = (changed & 112 ^ 48) > 32 && composer.changed(enabled) || (changed & 48) == 32;
        Object remembered = ComposeStateUtils.remember(composer, matched, () -> InteractionSourceKt.MutableInteractionSource());
        MutableInteractionSource interactionSource = (MutableInteractionSource) remembered;
        return ComposeInteraction.clickable(modifier, interactionSource, null, enabled, null, null, action, 24);
    }

    public static final float resolveRatioForProgressStateSecondary(MutableFloatState floatState) {
        return resolveRatioForProgressStateFallback(floatState);
    }

    static final void processUiStateSecondary(MutableState state, HotmPlannerConfig hotmPlannerConfig) {
        state.setValue(hotmPlannerConfig);
    }

    public static final Unit composeContentEntry(float dimension, Function0 action, Function0 primaryAction, Function0 secondaryAction, int changed, Composer composer, int primaryChanged) {
        renderSectionSecondary(dimension, action, primaryAction, secondaryAction, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentItem(HotmSummaryCategory hotmSummaryCategory, int changed, boolean enabled, Function0 action, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSection(hotmSummaryCategory, changed, enabled, action, composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1));
        return Unit.INSTANCE;
    }

    static final void processUiStateSecondaryAlt(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    static final HotmPerkId resolveHotmPerkIdForUiState(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (HotmPerkId) primaryState.getValue();
    }

    public static final Unit composeContentAlt(HotmPlan hotmPlan, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(hotmPlan, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onUiStatePrimary(MutableState state, MutableState primaryState, MutableState secondaryState) {
        processUiState(state, primaryState, secondaryState);
        return Unit.INSTANCE;
    }

    public static final Unit onUiStatePrimary(MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState) {
        processUiStatePrimarySecondary(primaryState, computeHotmPlannerConfigPrimary(state).getText());
        processUiStateFallback(secondaryState, true);
        processUiStatePrimary(activeState, false);
        return Unit.INSTANCE;
    }

    static final void processUiStateEntry(MutableState state, HotmPerkId hotmPerkId) {
        state.setValue(hotmPerkId);
    }

    static final HotmPlannerConfig computeHotmPlannerConfig(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (HotmPlannerConfig) primaryState.getValue();
    }

    public static final Unit onProgressState(MutableFloatState floatState, float dimension) {
        processProgressState(floatState, RangesKt.coerceIn(dimension, 1.0F, 1.5F));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(String label, String primaryLabel, String secondaryLabel, boolean enabled, boolean primaryEnabled, boolean secondaryEnabled, String activeLabel, Function0 action, Function0 primaryAction, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSection(label, primaryLabel, secondaryLabel, enabled, primaryEnabled, secondaryEnabled, activeLabel, action, primaryAction, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final boolean matchesHotmPerkId(HotmPerkId hotmPerkId, HotmPerkId primaryHotmPerkId) {
        return primaryHotmPerkId.ordinal() > hotmPerkId.ordinal() && hotmPerkId.canHandleHotmPerkId(primaryHotmPerkId);
    }

    static final void renderSectionSecondary(float dimension, Function0 action, Function0 primaryAction, Function0 secondaryAction, Composer composer, int changed) {
        HotmTreePlannerViewComponents.renderSectionSecondary(dimension, action, primaryAction, secondaryAction, composer, changed);
    }

    public static final Unit composeContentPrimary(HotmPlannerConfig hotmPlannerConfig, Function0 action, Function1 callback, Function1 primaryCallback, Composer composer, int changed) {
        return HotmTreePlannerViewComponents.composeContentPrimary(hotmPlannerConfig, action, callback, primaryCallback, composer, changed);
    }

    public static final Unit composeContent(HotmPlan hotmPlan, HotmPerkId hotmPerkId, boolean enabled, String label, float dimension, Function1 callback, Function1 primaryCallback, Function0 action, Function1 secondaryCallback, Function1 activeCallback, Function2 block, Modifier modifier, int changed, int primaryChanged, int secondaryChanged, Composer composer, int activeChanged) {
        renderSection(hotmPlan, hotmPerkId, enabled, label, dimension, callback, primaryCallback, action, secondaryCallback, activeCallback, block, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), RecomposeScopeImplKt.updateChangedFlags(primaryChanged), secondaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentData(HotmPlannerConfig hotmPlannerConfig, Function0 action, Function1 callback, Function1 primaryCallback, LazyItemScope lazyItemScope, Composer primaryComposer, int changed) {
        if (primaryComposer.shouldExecute((changed & 17) != 16, changed & 1)) {
            renderSectionAlt("Your plans", "Create as many reusable HOTM paths as you need.", ComposableLambdaKt.rememberComposableLambda(-511557821, true, ((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentAlt(hotmPlannerConfig, action, callback, primaryCallback, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 438);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final int transformCount(int changed, int primaryChanged, int secondaryChanged, int activeChanged, int currentChanged) {
        if (primaryChanged <= 0) {
            return 0;
        } else {
            int index = RangesKt.coerceAtLeast((changed + activeChanged) / (secondaryChanged + activeChanged), 1);
            return Math.min(primaryChanged, Math.min(index, currentChanged));
        }
    }

    public static final Unit composeContentExtra(String label, String primaryLabel, Function2 block, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(label, primaryLabel, block, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    static final int transformCountPrimary(int changed, int primaryChanged, int secondaryChanged) {
        return primaryChanged <= 0 ? 0 : (changed - secondaryChanged * (primaryChanged - 1)) / primaryChanged;
    }

    public static final void processProgressStateSecondary(MutableFloatState floatState, float dimension) {
        processProgressStatePrimary(floatState, dimension);
    }

    static final void processProgressStateFallback(MutableFloatState floatState, float dimension) {
        floatState.setFloatValue(dimension);
    }

    public static final Unit onFunction(Function2 block, Integer count, boolean enabled, boolean primaryEnabled, HotmPerkId hotmPerkId) {
        boolean matched = hotmPerkId.getIndex() != null;
        block.invoke(matched ? count : null, !enabled && (primaryEnabled || hotmPerkId.getIndex() == null));
        return Unit.INSTANCE;
    }

    static final void renderSectionExtra(Function2 block, Composer composer, int changed) {
        HotmTreePlannerViewDialogs.renderSectionExtra(block, composer, changed);
    }

    static final void processUiStateItem(MutableState state, HotmPlannerTab hotmPlannerTab) {
        state.setValue(hotmPlannerTab);
    }

    public static int transformCount(int changed, int primaryChanged, int secondaryChanged, int activeChanged, int currentChanged, int targetChanged, Object entry) {
        if ((targetChanged & 16) != 0) {
            currentChanged = 3;
        }
        return transformCount(changed, primaryChanged, secondaryChanged, activeChanged, currentChanged);
    }

    static final void renderSection(String label, String primaryLabel, String secondaryLabel, boolean enabled, boolean primaryEnabled, boolean secondaryEnabled, String activeLabel, Function0 action, Function0 primaryAction, Composer composer, int changed, int defaultFlags) {
        HotmTreePlannerViewSections.renderSection(label, primaryLabel, secondaryLabel, enabled, primaryEnabled, secondaryEnabled, activeLabel, action, primaryAction, composer, changed, defaultFlags);
    }

    static final String resolveLabelForUiStatePrimary(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (String) primaryState.getValue();
    }

    public static final Unit composeContent(Set set, long colorValue, long primaryColorValue, HotmPerkId hotmPerkId, Function1 callback, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int changed) {
        return HotmTreePlannerViewComponents.composeContent(set, colorValue, primaryColorValue, hotmPerkId, callback, boxWithConstraintsScope, composer, changed);
    }

    public static final Unit composeContentAlt(HotmPlan hotmPlan, HotmPerkId hotmPerkId, boolean enabled, String label, Function0 action, Function1 callback, Function1 primaryCallback, Function2 block, Modifier modifier, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        processHotmPlan(hotmPlan, hotmPerkId, enabled, label, action, callback, primaryCallback, block, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    static final void processUiStateData(MutableState state, String label) {
        state.setValue(label);
    }

    public static final Unit onFunctionPrimary(Function1 callback, float dimension) {
        callback.invoke(dimension + 0.1F);
        return Unit.INSTANCE;
    }

    static {
        short shortVal = 190;
        RATIO = ComposeUnits.dp((float) shortVal);
        Iterable entries = HotmPresetPlanType.getEntries();
        Collection list = new ArrayList();
        for (Object item : entries) {
            HotmPresetPlanType hotmPresetPlanType = (HotmPresetPlanType) item;
            if (hotmPresetPlanType != HotmPresetPlanType.CUSTOM) {
                list.add(item);
            }
        }
        items = (List) list;
    }

    public static final Unit onSnakeMessage(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setRotationZ(resolveRatioForSnakeMessageFallback(state));
        return Unit.INSTANCE;
    }

    static final void renderSection(HotmPlan hotmPlan, HotmPerkId hotmPerkId, boolean enabled, String label, float dimension, Function1 callback, Function1 primaryCallback, Function0 action, Function1 secondaryCallback, Function1 activeCallback, Function2 block, Modifier modifier, Composer composer, int changed, int defaultFlags, int primaryChanged) {
        HotmTreePlannerViewComponents.renderSection(hotmPlan, hotmPerkId, enabled, label, dimension, callback, primaryCallback, action, secondaryCallback, activeCallback, block, modifier, composer, changed, defaultFlags, primaryChanged);
    }

    public static final Unit composeContent(HotmPerkId hotmPerkId, float dimension, Function1 callback, Function0 action, int changed, HotmPlan hotmPlan, Function1 primaryCallback, boolean enabled, String label, Function1 secondaryCallback, Function1 activeCallback, Function2 block, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int primaryChanged) {
        return HotmTreePlannerViewComponents.composeContent(hotmPerkId, dimension, callback, action, changed, hotmPlan, primaryCallback, enabled, label, secondaryCallback, activeCallback, block, boxWithConstraintsScope, composer, primaryChanged);
    }

    static final void renderSectionAlt(HotmPlan hotmPlan, HotmSummaryCategory hotmSummaryCategory, List list, Function1 callback, Function1 primaryCallback, Modifier modifier, Composer composer, int changed, int defaultFlags) {
        HotmTreePlannerViewSections.renderSectionAlt(hotmPlan, hotmSummaryCategory, list, callback, primaryCallback, modifier, composer, changed, defaultFlags);
    }

    static final void processUiState(MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, MutableState targetState, HotmPlannerConfig hotmPlannerConfig) {
        processUiState(state, primaryState, secondaryState, activeState, currentState, hotmPlannerConfig);
        processUiStateItem(targetState, HotmPlannerTab.BUILD);
    }

    public static final Unit onFunction(Function1 callback) {
        callback.invoke(1.0F);
        return Unit.INSTANCE;
    }

    public static final long computeTimestampAlt(HotmSummaryCategory hotmSummaryCategory) {
        return switch(hotmSummaryCategory) {
            case UNLOCKS ->
                ColorKt.Color(4293048395L);
            case MITHRIL ->
                ColorKt.Color(4283222439L);
            case GEMSTONE ->
                ColorKt.Color(4293222308L);
            case GLACITE ->
                ColorKt.Color(4284921599L);
        };
    }

    public static final void processUiStateState(MutableState state, HotmPlan hotmPlan) {
        processUiStatePrimaryAlt(state, hotmPlan);
    }

    static final void renderSection(Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(2030206205);
        if (primaryComposer.shouldExecute(changed != 0, changed & 1)) {
            Modifier modifier = ComposeLayout.fillMaxHeight(Modifier.Companion, 0.0F, 1);
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.width(modifier, ComposeUnits.dp(1.0F)), ThemeColors.INSTANCE.divider(primaryComposer, 6), null, 2), primaryComposer, 0);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContent(changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit onUiStateFallback(MutableState state) {
        processUiStateExtra(state, HotmTransferMode.EXPORT);
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(boolean enabled, HotmPerkId hotmPerkId, boolean primaryEnabled, Function1 callback, boolean secondaryEnabled, boolean activeEnabled, boolean currentEnabled, int changed, boolean targetEnabled, List list, Integer count, String label, Function1 primaryCallback, ColumnScope columnScope, Composer composer, int primaryChanged) {
        return HotmTreePlannerViewComponents.composeContent(enabled, hotmPerkId, primaryEnabled, callback, secondaryEnabled, activeEnabled, currentEnabled, changed, targetEnabled, list, count, label, primaryCallback, columnScope, composer, primaryChanged);
    }

    static final boolean matchesSnakeMessageFallback(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit onUiStateAlt(MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, HotmPresetPlanType hotmPresetPlanType) {
        processUiState(state, primaryState, secondaryState, activeState, currentState, HotmPlannerConfig.copyWithDefaults(computeHotmPlannerConfigPrimary(state), 0, hotmPresetPlanType, null, null, null, null, 61, null));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(int changed, Composer composer, int primaryChanged) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final void renderSectionEntry(HotmPlannerConfig hotmPlannerConfig, Function1 callback, Function1 primaryCallback, Function0 action, Composer composer, int changed) {
        HotmTreePlannerViewSections.renderSectionEntry(hotmPlannerConfig, callback, primaryCallback, action, composer, changed);
    }

    static final float resolveRatioForSnakeMessagePrimary(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    public static final Unit onFunctionAlt(Function0 action) {
        if (action != null) {
            action.invoke();
        }
        return Unit.INSTANCE;
    }

    static final float resolveRatioForProgressStateFallback(MutableFloatState floatState) {
        FloatState primaryFloatState = floatState;
        return primaryFloatState.getFloatValue();
    }

    static final HotmPlannerTab computeHotmPlannerTab(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (HotmPlannerTab) primaryState.getValue();
    }

    public static final float resolveRatioForSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return resolveRatioForSnakeMessagePrimary(state);
    }

    static final void processUiStatePrimaryAlt(MutableState state, HotmPlan hotmPlan) {
        processUiStateSecondary(state, computeHotmPlannerConfigPrimary(state).resolveHotmPlannerAlt(hotmPlan));
    }

    static final HotmPlannerConfig computeHotmPlannerConfigPrimary(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (HotmPlannerConfig) primaryState.getValue();
    }

    public static final List getItems() {
        return items;
    }

    static final void processUiStatePrimaryExtra(MutableState state, HotmPlannerConfig hotmPlannerConfig) {
        state.setValue(hotmPlannerConfig);
    }

    static final void processUiState(MutableState state, MutableState primaryState, MutableState secondaryState) {
        if (!StringsKt.isBlank(resolveLabelForUiState(state))) {
            processUiStateSecondary(primaryState, computeHotmPlannerConfigPrimary(primaryState).resolveHotmPlanner(resolveLabelForUiState(state)));
            processUiStateFallback(secondaryState, false);
        }
    }

    public static final Unit onUiStatePrimary(MutableState state, String label) {
        processUiStatePrimarySecondary(state, StringsKt.take(label, 40));
        return Unit.INSTANCE;
    }

    static final HotmPlannerConfig computeHotmPlannerConfigAlt(androidx.compose.runtime.State state) {
        return (HotmPlannerConfig) state.getValue();
    }

    public static final Unit composeContentSecondary(HotmPlannerConfig hotmPlannerConfig, Function1 callback, Function1 primaryCallback, LazyItemScope lazyItemScope, Composer primaryComposer, int changed) {
        if (primaryComposer.shouldExecute((changed & 17) != 16, changed & 1)) {
            renderSectionAlt("Built-in plans", "Edit these directly and reset them to their defaults whenever you need to.", ComposableLambdaKt.rememberComposableLambda(1204040770, true, ((kotlin.jvm.functions.Function2) (composer, number) -> HotmTreePlannerView.composeContentAlt(hotmPlannerConfig, callback, primaryCallback, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 438);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final float resolveRatioForSnakeMessageFallback(androidx.compose.runtime.State state) {
        return ((Number) state.getValue()).floatValue();
    }

    public static final Unit composeContentEntry(boolean enabled, String label, Function1 callback, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            Modifier Companion = Modifier.Companion;
            int index = 72;
            Modifier modifier = ComposeLayout.width(Companion, ComposeUnits.dp((float) index));
            index = ComposeGraphics.textAlignCenter();
            KeyboardOptions keyboardOptions = KotlinReflectBridge.newSynthetic(KeyboardOptions.class, "(ILjava/lang/Boolean;IILandroidx/compose/ui/text/input/PlatformImeOptions;Ljava/lang/Boolean;Landroidx/compose/ui/text/intl/LocaleList;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", 0, null, ComposeTextUnitReflectBridge.KeyboardType$Companion_getNumber_PjHm6EE(KeyboardType.Companion), 0, null, null, null, 123, null);
            boolean matched = !enabled;
            NebulaUiPrimitives.renderSection(label, callback, modifier, null, null, false, matched, null, index, keyboardOptions, null, null, null, null, composer, 805306752, 0, 15544);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final void processUiStateFallback(MutableState state, boolean enabled) {
        Boolean primaryEnabled = enabled;
        state.setValue(primaryEnabled);
    }

    public static final Unit composeContentAlt(HotmPlan hotmPlan, HotmPerkId hotmPerkId, float dimension, Function1 callback, Modifier modifier, Function1 primaryCallback, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSection(hotmPlan, hotmPerkId, dimension, callback, modifier, primaryCallback, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final void processProgressStateExtra(MutableFloatState floatState, float dimension) {
        processProgressStateFallback(floatState, dimension);
    }

    public static final Unit onUiStateExtra(MutableState state, HotmSummaryCategory hotmSummaryCategory) {
        processUiStateHelper(state, hotmSummaryCategory);
        return Unit.INSTANCE;
    }

    static final void processUiStatePrimarySecondary(MutableState state, String label) {
        state.setValue(label);
    }

    public static final Unit onFunctionSecondary(Function1 callback, HotmSavedPlan hotmSavedPlan) {
        callback.invoke(hotmSavedPlan.getId());
        return Unit.INSTANCE;
    }

    public static final Unit onContext(HotmPlanSettingState hotmPlanSettingState) {
        HotmPlannerScreen.INSTANCE.updateState(hotmPlanSettingState);
        return Unit.INSTANCE;
    }

    public static final Unit onContext(HotmPlanSettingState hotmPlanSettingState, HotmTreePlannerView.HotmPlanChoice hotmPlanChoice, androidx.compose.runtime.State state, MutableState primaryState) {
        HotmPlannerConfig hotmPlannerConfig = computeHotmPlannerConfigAlt(state);
        HotmPresetPlanType preset = hotmPlanChoice.getPreset();
        String customPlanId = hotmPlanChoice.getCustomPlanId();
        if (customPlanId == null) {
            customPlanId = computeHotmPlannerConfigAlt(state).getSelectedCustomPlanId();
        }
        hotmPlanSettingState.updateValue(HotmPlannerConfig.copyWithDefaults(hotmPlannerConfig, 0, preset, null, null, null, customPlanId, 29, null));
        processUiStateSecondaryAlt(primaryState, false);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(HotmPlan hotmPlan, HotmPerkId hotmPerkId, Modifier modifier, Function1 callback, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSectionAlt(hotmPlan, hotmPerkId, modifier, callback, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateSecondary(MutableState state, MutableState primaryState) {
        List list = HotmPlanSharingCodec.resolveItems();
        if (list != null) {
            List primaryList = list;
            processUiStateAlt(state, primaryList);
            processUiStateExtra(primaryState, HotmTransferMode.IMPORT);
        }
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateExtra(MutableState state) {
        processUiStateExtra(state, null);
        return Unit.INSTANCE;
    }

    public static final float resolveRatioForProgressStateExtra(MutableFloatState floatState) {
        return resolveRatioForProgressStatePrimary(floatState);
    }

    public static final Unit onFunctionPrimaryAlt(Function1 callback, HotmPresetPlanType hotmPresetPlanType) {
        callback.invoke(hotmPresetPlanType);
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateExtra(MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState, String label) {
        processUiState(state, primaryState, secondaryState, activeState, currentState, HotmPlannerConfig.copyWithDefaults(computeHotmPlannerConfigPrimary(state), 0, HotmPresetPlanType.CUSTOM, null, null, null, label, 29, null));
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateAux(MutableState state) {
        processUiStateEntry(state, null);
        return Unit.INSTANCE;
    }

    public static final Unit onFunctionPrimaryExtra(Function1 callback, HotmSavedPlan hotmSavedPlan) {
        callback.invoke(hotmSavedPlan.getId());
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(HotmPerkId hotmPerkId, HotmPlan hotmPlan, float dimension, Function1 callback, Function1 primaryCallback, boolean enabled, String label, Function0 action, Function1 secondaryCallback, Function1 activeCallback, Function2 block, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int changed) {
        return HotmTreePlannerViewComponents.composeContent(hotmPerkId, hotmPlan, dimension, callback, primaryCallback, enabled, label, action, secondaryCallback, activeCallback, block, boxWithConstraintsScope, composer, changed);
    }

    public static final Unit onHotmPlan(HotmPlan hotmPlan, MutableState state, MutableState primaryState, MutableState secondaryState, HotmPerkId hotmPerkId) {
        processUiStateEntry(state, hotmPerkId);
        processUiState(primaryState, hotmPerkId.getIndex() == null || !hotmPlan.getUnlocks().contains(hotmPerkId.getLabel()));
        processUiStateData(secondaryState, String.valueOf(resolveCountForHotmPerkId(hotmPerkId, hotmPlan)));
        return Unit.INSTANCE;
    }

    public static final Unit onUiState(MutableState state, MutableState primaryState, MutableState secondaryState, MutableState activeState, MutableState currentState) {
        processUiState(state, primaryState, secondaryState, activeState, currentState, computeHotmPlannerConfigPrimary(state).getHotmPlanner());
        return Unit.INSTANCE;
    }

    static final boolean matchesUiStateFallback(MutableState state) {
        androidx.compose.runtime.State primaryState = state;
        return (Boolean) primaryState.getValue();
    }

    public static final Unit composeContentExtra(Function0 action, int changed, Composer composer, int primaryChanged) {
        renderSection(action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(HotmPlannerConfig hotmPlannerConfig, Function1 callback, Function1 primaryCallback, Function1 secondaryCallback, Function1 activeCallback, Function0 action, Modifier modifier, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSection(hotmPlannerConfig, callback, primaryCallback, secondaryCallback, activeCallback, action, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1), primaryChanged);
        return Unit.INSTANCE;
    }

    static final void renderSection(float dimension, Function0 action, Composer composer, int changed) {
        HotmTreePlannerViewComponents.renderSection(dimension, action, composer, changed);
    }

    public static final Unit onUiStateNext(MutableState state) {
        processUiStateItem(state, HotmPlannerTab.BUILD);
        return Unit.INSTANCE;
    }

    public static final Unit onUiStatePrimaryAlt(MutableState state, MutableState primaryState) {
        processUiStateEntry(state, null);
        processUiStateItem(primaryState, HotmPlannerTab.ORDER);
        return Unit.INSTANCE;
    }

    static final void renderSectionAlt(String label, String primaryLabel, Function2 block, Composer composer, int changed) {
        HotmTreePlannerViewComponents.renderSectionAlt(label, primaryLabel, block, composer, changed);
    }

    static final boolean matchesSnakeMessageExtra(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit onFunctionEntry(Function1 callback, HotmPerkId hotmPerkId) {
        callback.invoke(hotmPerkId);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(String label, TextStyle textStyle, long colorValue, long primaryColorValue, Modifier modifier, TextAlign textAlign, int changed, int primaryChanged, int secondaryChanged, Composer composer, int activeChanged) {
        renderSectionAlt(label, textStyle, colorValue, primaryColorValue, modifier, textAlign, changed, composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1), secondaryChanged);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentState(HotmPlannerConfig hotmPlannerConfig, Function1 callback, Function1 primaryCallback, Function0 action, int changed, Composer composer, int primaryChanged) {
        renderSectionEntry(hotmPlannerConfig, callback, primaryCallback, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final float resolveRatioForSnakeMessageExtra(androidx.compose.runtime.State state) {
        return resolveRatioForSnakeMessage(state);
    }

    static final void processUiStateHelper(MutableState state, HotmSummaryCategory hotmSummaryCategory) {
        state.setValue(hotmSummaryCategory);
    }

    public static final Unit onFunctionItem(Function1 callback, boolean enabled) {
        callback.invoke(!enabled);
        return Unit.INSTANCE;
    }

    static final void renderSectionAlt(HotmPlan hotmPlan, HotmPerkId hotmPerkId, Modifier modifier, Function1 callback, Composer composer, int changed, int defaultFlags) {
        HotmTreePlannerViewComponents.renderSectionAlt(hotmPlan, hotmPerkId, modifier, callback, composer, changed, defaultFlags);
    }

    public static final Unit composeContentExtra(HotmPerkId hotmPerkId, boolean enabled, boolean primaryEnabled, Modifier modifier, Function0 action, int changed, Composer composer, int primaryChanged) {
        renderSection(hotmPerkId, enabled, primaryEnabled, modifier, action, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final class HotmSummaryCategoryTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final HotmSummaryCategory hotmSummaryCategory;

        public final HotmSummaryCategory hotmSummaryCategoryPrimary;

        public final Function1 function;

        public HotmSummaryCategoryTask(HotmSummaryCategory primaryHotmSummaryCategory, HotmSummaryCategory primaryHotmSummaryCategoryPrimary, Function1 primaryFunction, Continuation continuation) {
            super(2, continuation);
            this.hotmSummaryCategory = primaryHotmSummaryCategory;
            this.hotmSummaryCategoryPrimary = primaryHotmSummaryCategoryPrimary;
            this.function = primaryFunction;
        }

        @Override
        public final Object invokeSuspend(Object entry) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(entry);
                    if (this.hotmSummaryCategory != null && this.hotmSummaryCategory != this.hotmSummaryCategoryPrimary) {
                        this.function.invoke(this.hotmSummaryCategory);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object entry, Continuation continuation) {
            return new HotmTreePlannerView.HotmSummaryCategoryTask(this.hotmSummaryCategory, this.hotmSummaryCategoryPrimary, this.function, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((HotmTreePlannerView.HotmSummaryCategoryTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry) {
            return this.launchCoroutine((CoroutineScope) entry, (Continuation) primaryEntry);
        }
    }

    public static final class RatioTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final float ratio;

        public final float ratioPrimary;

        public final androidx.compose.runtime.State snakeMessage;

        public final MutableFloatState progressState;

        public final MutableFloatState progressStatePrimary;

        public RatioTask(float primaryRatio, float primaryRatioPrimary, androidx.compose.runtime.State primarySnakeMessage, MutableFloatState primaryProgressState, MutableFloatState primaryProgressStatePrimary, Continuation continuation) {
            super(2, continuation);
            this.ratio = primaryRatio;
            this.ratioPrimary = primaryRatioPrimary;
            this.snakeMessage = primarySnakeMessage;
            this.progressState = primaryProgressState;
            this.progressStatePrimary = primaryProgressStatePrimary;
        }

        @Override
        public final Object invokeSuspend(Object entry) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(entry);
                    float amount = this.ratio * RangesKt.coerceAtLeast(HotmTreePlannerView.resolveRatioForSnakeMessageSecondary(this.snakeMessage) - 1.0F, 0.0F) / 2.0F;
                    float primaryAmount = this.ratioPrimary * RangesKt.coerceAtLeast(HotmTreePlannerView.resolveRatioForSnakeMessageSecondary(this.snakeMessage) - 1.0F, 0.0F) / 2.0F;
                    HotmTreePlannerView.processProgressStateSecondary(this.progressState, RangesKt.coerceIn(HotmTreePlannerView.resolveRatioForProgressStateSecondary(this.progressState), -amount, amount));
                    HotmTreePlannerView.processProgressStateExtra(this.progressStatePrimary, RangesKt.coerceIn(HotmTreePlannerView.resolveRatioForProgressStateExtra(this.progressStatePrimary), -primaryAmount, primaryAmount));
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object entry, Continuation continuation) {
            return new HotmTreePlannerView.RatioTask(this.ratio, this.ratioPrimary, this.snakeMessage, this.progressState, this.progressStatePrimary, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((HotmTreePlannerView.RatioTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry) {
            return this.launchCoroutine((CoroutineScope) entry, (Continuation) primaryEntry);
        }
    }

    public static final class LayoutMeasurePolicy extends zip.nebula.client.ui.compose.adapter.MeasurePolicyAdapter {

        public static final HotmTreePlannerView.LayoutMeasurePolicy INSTANCE = new HotmTreePlannerView.LayoutMeasurePolicy();

        public final MeasureResult measure_3p2s80s(MeasureScope measureScope, List list, long colorValue) {
            if (list.isEmpty()) {
                return ComposeLayout.layout(measureScope, ComposeUnits.constraintsMaxWidth(colorValue), 0, null, ((kotlin.jvm.functions.Function1) placementScope -> HotmTreePlannerView.LayoutMeasurePolicy.onPlacementScope((androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
            } else {
                int changed = 16;
                short mask = 0;
                int index = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp((float) changed));
                int primaryCount = ComposeUnits.constraintsMaxWidth(colorValue);
                int count = list.size();
                mask = 300;
                changed = HotmTreePlannerView.transformCount(primaryCount, count, ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp((float) mask)), index, 0, 16, null);
                List listBuilder = CollectionsKt.createListBuilder();
                List primaryList = listBuilder;
                int secondaryCount = 0;
                while (secondaryCount < list.size()) {
                    int activeCount = Math.min(changed, list.size() - secondaryCount);
                    int currentCount = HotmTreePlannerView.transformCount(ComposeUnits.constraintsMaxWidth(colorValue), activeCount, index);
                    Iterable iterable = list.subList(secondaryCount, secondaryCount + activeCount);
                    Collection secondaryList = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                    for (Object item : iterable) {
                        Measurable measurable = (Measurable) item;
                        secondaryList.add(ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints_copy_Zbe2FdA$default(colorValue, currentCount, currentCount, 0, 0, 8, null)));
                    }
                    primaryList.add((List) secondaryList);
                    secondaryCount += activeCount;
                }
                List activeList = CollectionsKt.build(listBuilder);
                Iterable primaryIterable = activeList;
                Collection currentList = new ArrayList(CollectionsKt.collectionSizeOrDefault(primaryIterable, 10));
                for (Object entry : primaryIterable) {
                    List targetList = (List) entry;
                    Iterator it = targetList.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    Placeable placeable = (Placeable) it.next();
                    int targetCount = 0;
                    int height = placeable.getHeight();
                    while (it.hasNext()) {
                        Placeable primaryPlaceable = (Placeable) it.next();
                        targetCount = primaryPlaceable.getHeight();
                        if (height < targetCount) {
                            height = targetCount;
                        }
                    }
                    currentList.add(height);
                }
                List innerList = (List) currentList;
                int innerCount = CollectionsKt.sumOfInt(innerList) + index * (activeList.size() - 1);
                return ComposeLayout.layout(measureScope, ComposeUnits.constraintsMaxWidth(colorValue), innerCount, null, ((kotlin.jvm.functions.Function1) placementScope -> HotmTreePlannerView.LayoutMeasurePolicy.onItems(activeList, colorValue, index, innerList, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
            }
        }

        @Override
        public int minIntrinsicWidth(IntrinsicMeasureScope intrinsicMeasureScope, List list, int height) {
            return super.minIntrinsicWidth(intrinsicMeasureScope, list, height);
        }

        @Override
        public int minIntrinsicHeight(IntrinsicMeasureScope intrinsicMeasureScope, List list, int width) {
            return super.minIntrinsicHeight(intrinsicMeasureScope, list, width);
        }

        @Override
        public int maxIntrinsicWidth(IntrinsicMeasureScope intrinsicMeasureScope, List list, int height) {
            return super.maxIntrinsicWidth(intrinsicMeasureScope, list, height);
        }

        @Override
        public int maxIntrinsicHeight(IntrinsicMeasureScope intrinsicMeasureScope, List list, int width) {
            return super.maxIntrinsicHeight(intrinsicMeasureScope, list, width);
        }

        public static final Unit onPlacementScope(PlacementScope placementScope) {
            return Unit.INSTANCE;
        }

        public static final Unit onItems(List list, long colorValue, int changed, List primaryList, PlacementScope placementScope) {
            int index = 0;
            Iterable iterable = list;
            int count = 0;
            for (Object item : iterable) {
                int primaryCount = count++;
                if (primaryCount < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                List secondaryList = (List) item;
                int secondaryCount = HotmTreePlannerView.transformCount(ComposeUnits.constraintsMaxWidth(colorValue), secondaryList.size(), changed);
                Iterable primaryIterable = secondaryList;
                int activeCount = 0;
                for (Object entry : primaryIterable) {
                    int currentCount = activeCount++;
                    if (currentCount < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    Placeable placeable = (Placeable) entry;
                    ComposeUiReflectBridge.Placeable$PlacementScope_placeRelative$default(placementScope, placeable, currentCount * (secondaryCount + changed), index, 0.0F, 4, null);
                }
                index += ((Number) primaryList.get(primaryCount)).intValue() + changed;
            }
            return Unit.INSTANCE;
        }
    }

    public static final class RatioHolder implements PointerInputEventHandler {

        public final float ratio;

        public final float ratioPrimary;

        public final androidx.compose.runtime.State snakeMessage;

        public final MutableFloatState progressState;

        public final MutableFloatState progressStatePrimary;

        public RatioHolder(float primaryRatio, float primaryRatioPrimary, androidx.compose.runtime.State primarySnakeMessage, MutableFloatState primaryProgressState, MutableFloatState primaryProgressStatePrimary) {
            this.ratio = primaryRatio;
            this.ratioPrimary = primaryRatioPrimary;
            this.snakeMessage = primarySnakeMessage;
            this.progressState = primaryProgressState;
            this.progressStatePrimary = primaryProgressStatePrimary;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object entry = ComposeUiReflectBridge.DragGestureDetectorKt_detectDragGestures$default(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function2) (pointerInputChange, offset) -> HotmTreePlannerView.RatioHolder.onRatio(this.ratio, this.ratioPrimary, this.snakeMessage, this.progressState, this.progressStatePrimary, (androidx.compose.ui.input.pointer.PointerInputChange) pointerInputChange, (androidx.compose.ui.geometry.Offset) offset)), continuation, 7, null);
            return entry == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? entry : Unit.INSTANCE;
        }

        public static final Unit onRatio(float dimension, float primaryDimension, androidx.compose.runtime.State state, MutableFloatState floatState, MutableFloatState primaryFloatState, PointerInputChange pointerInputChange, Offset offset) {
            pointerInputChange.consume();
            float amount = dimension * RangesKt.coerceAtLeast(HotmTreePlannerView.resolveRatioForSnakeMessageExtra(state) - 1.0F, 0.0F) / 2.0F;
            float primaryAmount = primaryDimension * RangesKt.coerceAtLeast(HotmTreePlannerView.resolveRatioForSnakeMessageExtra(state) - 1.0F, 0.0F) / 2.0F;
            float secondaryAmount = HotmTreePlannerView.resolveRatioForProgressStateSecondary(floatState);
            long colorValue = ComposeUnits.offsetUnbox(offset);
            int changed = (int) (colorValue >> 32);
            HotmTreePlannerView.processProgressStateSecondary(floatState, RangesKt.coerceIn(secondaryAmount + Float.intBitsToFloat(changed), -amount, amount));
            secondaryAmount = HotmTreePlannerView.resolveRatioForProgressStateExtra(primaryFloatState);
            colorValue = ComposeUnits.offsetUnbox(offset);
            changed = (int) (colorValue & 4294967295L);
            HotmTreePlannerView.processProgressStateExtra(primaryFloatState, RangesKt.coerceIn(secondaryAmount + Float.intBitsToFloat(changed), -primaryAmount, primaryAmount));
            return Unit.INSTANCE;
        }
    }

    public static final class ImportPlansRef extends FunctionReferenceImpl implements Function1 {

        public final Function1 function;

        public final MutableState uiState;

        public final MutableState uiStatePrimary;

        public final MutableState uiStateSecondary;

        public final MutableState uiStateFallback;

        public final MutableState uiStateExtra;

        public final MutableState uiStateAux;

        public final MutableState uiStateNext;

        public ImportPlansRef(Function1 primaryFunction, MutableState primaryUiState, MutableState primaryUiStatePrimary, MutableState primaryUiStateSecondary, MutableState primaryUiStateFallback, MutableState primaryUiStateExtra, MutableState primaryUiStateAux, MutableState primaryUiStateNext) {
            super(1, Kotlin.class, "importPlans", "HotmPlannerScreen$importPlans(Lkotlin/jvm/functions/Function1;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/MutableState;Ljava/util/List;)V", 0);
            this.function = primaryFunction;
            this.uiState = primaryUiState;
            this.uiStatePrimary = primaryUiStatePrimary;
            this.uiStateSecondary = primaryUiStateSecondary;
            this.uiStateFallback = primaryUiStateFallback;
            this.uiStateExtra = primaryUiStateExtra;
            this.uiStateAux = primaryUiStateAux;
            this.uiStateNext = primaryUiStateNext;
        }

        public final void applyItems(List list) {
            HotmTreePlannerView.processFunctionPrimary(this.function, this.uiState, this.uiStatePrimary, this.uiStateSecondary, this.uiStateFallback, this.uiStateExtra, this.uiStateAux, this.uiStateNext, list);
        }

        @Override
        public Object invoke(Object entry) {
            this.applyItems((List) entry);
            return Unit.INSTANCE;
        }
    }

    public static final class EnabledHolder implements DisposableEffectResult {

        public final boolean enabled;

        public EnabledHolder(boolean primaryEnabled) {
            this.enabled = primaryEnabled;
        }

        @Override
        public void dispose() {
            if (this.enabled) {
                HotmPlannerScreen.INSTANCE.getEscBlockedState().setValue(false);
            }
        }
    }

    public static final class SetPlanRef extends FunctionReferenceImpl implements Function1 {

        public final MutableState uiState;

        public SetPlanRef(MutableState primaryUiState) {
            super(1, Kotlin.class, "setPlan", "HotmPlannerScreen$setPlan(Landroidx/compose/runtime/MutableState;Lzip/nebula/client/feature/mining/HotmPlan;)V", 0);
            this.uiState = primaryUiState;
        }

        public final void applyHotmPlan(HotmPlan hotmPlan) {
            HotmTreePlannerView.processUiStateState(this.uiState, hotmPlan);
        }

        @Override
        public Object invoke(Object entry) {
            this.applyHotmPlan((HotmPlan) entry);
            return Unit.INSTANCE;
        }
    }

    public static final class FunctionHolder implements PointerInputEventHandler {

        public final Function1 function;

        public FunctionHolder(Function1 primaryFunction) {
            this.function = primaryFunction;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object entry = pointerInputScope.awaitPointerEventScope(new HotmTreePlannerView.FunctionHolder.FunctionTask(this.function, null), continuation);
            return entry == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? entry : Unit.INSTANCE;
        }

        public static final class FunctionTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final Function1 function;

            public FunctionTask(Function1 primaryFunction, Continuation continuation) {
                super(2, continuation);
                this.function = primaryFunction;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object entry) {
                AwaitPointerEventScope primaryReceiver = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object primaryEntry;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(entry);
                        PointerEventPass Initial = PointerEventPass.Initial;
                        Continuation continuation = this;
                        this.receiver = primaryReceiver;
                        this.label = 1;
                        primaryEntry = primaryReceiver.awaitPointerEvent(Initial, continuation);
                        if (primaryEntry == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(entry);
                        primaryEntry = entry;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) primaryEntry;
                    if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(PointerEventType.Companion))) {
                        primaryEntry = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
                        if (primaryEntry != null) {
                            long colorValue = ComposeUiReflectBridge.PointerInputChange_getScrollDelta_F1C5BW0((PointerInputChange) primaryEntry);
                            int changed = (int) (colorValue & 4294967295L);
                            float amount = Float.intBitsToFloat(changed);
                            if (amount != 0.0F) {
                                Iterable changes = pointerEvent.getChanges();
                                for (Object item : changes) {
                                    PointerInputChange pointerInputChange = (PointerInputChange) item;
                                    pointerInputChange.consume();
                                }
                                this.function.invoke(Integer.valueOf(amount < 0.0F ? 1 : -1));
                            }
                        }
                    }
                    PointerEventPass primaryInitial = PointerEventPass.Initial;
                    Continuation primaryContinuation = this;
                    this.receiver = primaryReceiver;
                    this.label = 1;
                    primaryEntry = primaryReceiver.awaitPointerEvent(primaryInitial, primaryContinuation);
                } while (primaryEntry != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object entry, Continuation continuation) {
                HotmTreePlannerView.FunctionHolder.FunctionTask functionTask = new HotmTreePlannerView.FunctionHolder.FunctionTask(this.function, continuation);
                functionTask.receiver = entry;
                return functionTask;
            }

            public final Object executeAsync(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((HotmTreePlannerView.FunctionHolder.FunctionTask) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object entry, Object primaryEntry) {
                return this.executeAsync((AwaitPointerEventScope) entry, (Continuation) primaryEntry);
            }
        }
    }

   public final static class PlanPickerHeaderContent {
      public static final HotmTreePlannerView.PlanPickerHeaderContent INSTANCE = new HotmTreePlannerView.PlanPickerHeaderContent();
      public static Function3 headerContentLambda = ComposableLambdaKt.composableLambdaInstance(261977033, false, ((kotlin.jvm.functions.Function3) (lazyItemScope, composer, number) -> HotmTreePlannerView.PlanPickerHeaderContent.renderPlanPickerHeader((androidx.compose.foundation.lazy.LazyItemScope) lazyItemScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getHeaderContentLambda() {
         return headerContentLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderPlanPickerHeader(LazyItemScope lazyItemScope, Composer composer, int changed) {
         if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp(4.0F));
            byte sizeDp = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            HotmTreePlannerView.renderSectionAlt(
               "Choose a plan",
               NebulaTypography.INSTANCE.getTITLE_STYLE(),
               ThemeColors.INSTANCE.onBackground(composer, 6),
               TextUnitKt.getSp(18),
               null,
               null,
               0,
               composer,
               3078,
               112
            );
            HotmTreePlannerView.renderSectionAlt(
               "Start with a recommended preset or create a reusable path of your own.",
               NebulaTypography.INSTANCE.getBODY_STYLE(),
               ThemeColors.INSTANCE.onSurface(composer, 6),
               TextUnitKt.getSp(13),
               null,
               null,
               0,
               composer,
               3078,
               112
            );
            composer.endNode();
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

   public final static class HotmPlanChoice {
      public final String name;
      public final HotmPresetPlanType preset;
      public final String customPlanId;

      public final String getCustomPlanId() {
         return this.customPlanId;
      }

      public final String getName() {
         return this.name;
      }

      public HotmPlanChoice(String primaryName, HotmPresetPlanType primaryPreset, String primaryCustomPlanId) {
         this.name = primaryName;
         this.preset = primaryPreset;
         this.customPlanId = primaryCustomPlanId;
      }

      public HotmPlanChoice(String label, HotmPresetPlanType hotmPresetPlanType, String primaryLabel, int changed, DefaultConstructorMarker defaultMarker) {
         if ((changed & 4) != 0) {
            primaryLabel = null;
         }

         this(label, hotmPresetPlanType, primaryLabel);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof HotmTreePlannerView.HotmPlanChoice)) {
            return false;
         } else {
            HotmTreePlannerView.HotmPlanChoice hotmPlanChoice = (HotmTreePlannerView.HotmPlanChoice)other;
            if (!Objects.equals(this.name, hotmPlanChoice.name)) {
               return false;
            } else {
               return !(this.preset != hotmPlanChoice.preset) && (Objects.equals(this.customPlanId, hotmPlanChoice.customPlanId));
            }
         }
      }

      @Override
      public String toString() {
         String primaryCustomPlanId = this.customPlanId;
         HotmPresetPlanType primaryPreset = this.preset;
         String primaryName = this.name;
         return "HotmPlanChoice(name=" + primaryName + ", preset=" + primaryPreset + ", customPlanId=" + primaryCustomPlanId + ")";
      }

      @Override
      public int hashCode() {
         int changed = this.name.hashCode();
         changed = changed * 31 + this.preset.hashCode();
         return changed * 31 + (this.customPlanId == null ? 0 : this.customPlanId.hashCode());
      }

      public final HotmPresetPlanType getPreset() {
         return this.preset;
      }
   
      public HotmPlanChoice(String label, HotmPresetPlanType hotmPresetPlanType) {
         this(label, hotmPresetPlanType, (String) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
