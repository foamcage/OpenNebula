package zip.nebula.client.feature.inventoryqol.presets.ui;

import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.Easing;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.DensityKt;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import zip.nebula.client.feature.inventoryqol.custom.OverlayActionCallbacks;
import zip.nebula.client.feature.inventoryqol.custom.PanelLayout;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StorageOverlayCallbacks;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StorageOverlayHandlers;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StorageToolbarLambdas;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class StorageOverlayView {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final RoundedCornerShape CORNER_SHAPE_PRIMARY;

    public static final RoundedCornerShape CORNER_SHAPE_SECONDARY;

    public static final TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(8), null, null, null, null, null, 0L,
            null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(10), null, null, null, 0, 0, null, 16646141, null
    );

    public static final TextStyle textStylePrimary = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(7), null, null, null, null, null, 0L,
            null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(9), null, null, null, 0, 0, null, 16646141, null
    );

    public static final TextStyle textStyleSecondary = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(6), null, null, null, null, null, 0L,
            null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(8), null, null, null, 0, 0, null, 16646141, null
    );

    public static final Lazy lazyValue = LazyKt.lazy((Function0) StorageOverlayView::getItemStackSecondary);

    public static final Lazy lazyValuePrimary = LazyKt.lazy((Function0) StorageOverlayView::getItemStackFallback);

    public static final RoundedCornerShape getCORNER_SHAPE() {
        return CORNER_SHAPE;
    }

    public static final RoundedCornerShape getCORNER_SHAPE_PRIMARY() {
        return CORNER_SHAPE_PRIMARY;
    }

    public static final RoundedCornerShape getCORNER_SHAPE_SECONDARY() {
        return CORNER_SHAPE_SECONDARY;
    }

    public static final TextStyle getTextStyle() {
        return textStyle;
    }

    public static final TextStyle getTextStylePrimary() {
        return textStylePrimary;
    }

    public static final TextStyle getTextStyleSecondary() {
        return textStyleSecondary;
    }

    public static final ItemStack getItemStack() {
        return (ItemStack) lazyValue.getValue();
    }

    public static final ItemStack getItemStackPrimary() {
        return (ItemStack) lazyValuePrimary.getValue();
    }

    public static final ItemStack getItemStackSecondary() {
        return new ItemStack(Items.ENDER_CHEST);
    }

    public static final ItemStack getItemStackFallback() {
        return new ItemStack(Items.CHEST);
    }

    public static final PanelLayout computePanelLayout(long longVal, PanelLayout panelLayout) {
        return StorageOverlayViewComponents.computePanelLayout(longVal, panelLayout);
    }

    @Composable
    public static final Animatable resolveAnimatableForPayload(
            Object obj,
            int idx,
            float floatVal,
            Easing easing,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        return StorageOverlayViewComponents.resolveAnimatableForPayload(obj, idx, floatVal, easing, composer, changed, defaultFlags);
    }

    @Composable
    public static final Modifier transformModifier(Modifier modifier, Composer composer, int idx) {
        Animatable animatable = resolveAnimatableForPayload(
                StoragePresetsFeature.INSTANCE.getCountStatePrimary(), 250, 0.0F, EasingFunctionsKt.getEaseOut(), composer, 48, 4
        );
        boolean changed = composer.changedInstance(animatable);
        Object cached = composer.rememberedValue();
        if (changed || cached == Composer.Companion.getEmpty()) {
            cached = (Function1) layerScope -> StorageOverlayHandlers.applySlideFadeLayer(animatable, (GraphicsLayerScope) layerScope);
            composer.updateRememberedValue(cached);
        }
        return GraphicsLayerModifierKt.graphicsLayer(modifier, (Function1) cached);
    }

    public static final Modifier transformModifier(Modifier modifier) {
        return LayoutModifierKt.layout(
                modifier,
                (measureScope, measurable, constraints) -> StorageOverlayHandlers.measureOverlayPanelFrame(
                        (MeasureScope) measureScope, (Measurable) measurable, (Constraints) constraints
                )
        );
    }

    @Composable
    public static final Modifier updateComposeState(Modifier modifier, Object obj, Composer composer, int idx) {
        boolean[] seenFlag = (boolean[]) ComposeStateUtils.remember(composer, () -> new boolean[]{false});
        Animatable animatable = resolveAnimatableForPayload(
                obj, 0, seenFlag[0] ? 0.0F : 1.0F, null, composer, 14 & (idx >> 3), 10
        );
        boolean flagChanged = composer.changedInstance(seenFlag);
        Function0 sideEffect = (Function0) ComposeStateUtils.remember(
                composer, flagChanged, () -> (Function0) () -> StorageOverlayView.onEnabledArray(seenFlag)
        );
        EffectsKt.SideEffect(sideEffect, composer, 0);
        boolean animChanged = composer.changedInstance(animatable);
        Object cachedLayer = composer.rememberedValue();
        if (animChanged || cachedLayer == Composer.Companion.getEmpty()) {
            cachedLayer = (Function1) layerScope -> StorageOverlayView.onAnimatablePrimary(animatable, (GraphicsLayerScope) layerScope);
            composer.updateRememberedValue(cachedLayer);
        }
        return GraphicsLayerModifierKt.graphicsLayer(modifier, (Function1) cachedLayer);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[0[0]]")
    public static final void renderSection(Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1201274082);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changedInstance(block) ? 4 : 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) composer2.consume(localDensity);
            CompositionLocalKt.CompositionLocalProvider(
                    CompositionLocalsKt.getLocalDensity().provides(DensityKt.Density(density.getDensity() * 0.5F, density.getFontScale())),
                    block,
                    composer2,
                    ProvidedValue.$stable | (112 & (dirty << 3))
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayView.composeContent(
                    block, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer composer2, int idx) {
        StorageOverlayViewSections.renderSection(composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(int idx, boolean flag, Composer composer2, int changed) {
        StorageOverlayViewComponents.renderSection(idx, flag, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-927426235);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            FocusRequester focusRequester = (FocusRequester) ComposeStateUtils.remember(composer2, FocusRequester::new);
            Object focusTask = ComposeStateUtils.remember(
                    composer2,
                    () -> new StorageOverlayHandlers.PresetsInfoFeatureTaskPrimary(StoragePresetsFeature.INSTANCE, focusRequester, null)
            );
            EffectsKt.LaunchedEffect(StoragePresetsFeature.INSTANCE.getCountState(), (Function2) focusTask, composer2, 0);
            renderSection(
                    ComposableLambdaKt.rememberComposableLambda(
                            -1044180916,
                            true,
                            (Function2) (composer, number) -> StorageToolbarLambdas.composeSearchField(
                                    StoragePresetsFeature.INSTANCE, focusRequester, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    6
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeSearchBar(
                    idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAlt(Modifier modifier, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionAlt(modifier, composer2, idx);
    }

    static final int resolveCountForPageKey(StoragePageKey storagePageKey) {
        int headerDp = 18;
        if (StoragePresetsFeature.INSTANCE.getUiStatePrimary().getObservableList().contains(storagePageKey)
                && !Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateActive(), storagePageKey)) {
            return headerDp;
        }
        List list = (List) StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey);
        int rows = ((list != null ? list.size() : 0) + 8) / 9;
        return headerDp + 2 + Math.max(rows, 5) * 18;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(
            StorageOverlayView.MasonryLayout masonryLayout,
            String str,
            Map map,
            Modifier modifier,
            Composer composer2,
            int idx
    ) {
        StorageOverlayViewComponents.renderSection(masonryLayout, str, map, modifier, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(StoragePageKey storagePageKey, String str, int idx, Composer composer2, int changed) {
        StorageOverlayViewSections.renderSection(storagePageKey, str, idx, composer2, changed);
    }

    @Composable
    public static final void renderSectionAlt(StoragePageKey storagePageKey, int idx, Composer composer2, int changed) {
        StorageOverlayViewSections.renderSectionAlt(storagePageKey, idx, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionExtra(StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback, long longVal, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionExtra(pageKeyHolderFallback, longVal, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(String str, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx, int defaultFlags) {
        StorageOverlayViewComponents.renderSection(str, flag, flag2, action, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAlt(StoragePageKey storagePageKey, boolean flag, boolean flag2, int idx, Composer composer2, int changed) {
        StorageOverlayViewComponents.renderSectionAlt(storagePageKey, flag, flag2, idx, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionExtra(StorageSortAction storageSortAction, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionExtra(storageSortAction, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionSecondary(StoragePageKey storagePageKey, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionSecondary(storagePageKey, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimary(StoragePageKey storagePageKey, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionPrimary(storagePageKey, composer2, idx);
    }

    @Composable
    public static final void renderSectionAlt(StoragePageKey storagePageKey, List list, String str, Composer composer2, int idx) {
        StorageOverlayViewSections.renderSectionAlt(storagePageKey, list, str, composer2, idx);
    }

    @Composable
    public static final void renderSection(
            List list,
            int idx,
            Object obj,
            int index,
            List list2,
            List list3,
            List list4,
            Function1 callback,
            List list5,
            List list6,
            List list7,
            int offset,
            Function2 block,
            OverlayActionCallbacks overlayActionCallbacks,
            Collection collection,
            Function1 callback2,
            Function2 block2,
            Composer composer2,
            int step,
            int changed,
            int defaultFlags
    ) {
        StorageOverlayViewSections.renderSection(
                list, idx, obj, index, list2, list3, list4, callback,
                list5, list6, list7, offset, block, overlayActionCallbacks,
                collection, callback2, block2, composer2, step, changed, defaultFlags
        );
    }

    public static final long resolveTimestampForCount(int idx, float floatVal) {
        float x = (float) (idx % 9) * floatVal;
        float y = (float) (idx / 9) * floatVal;
        long xBits = (long) Float.floatToRawIntBits(x);
        long yBits = (long) Float.floatToRawIntBits(y);
        return ComposeUnits.offset((xBits << 32) | (yBits & 4294967295L));
    }

    public static final void processDrawScope(DrawScope drawScope, long longVal, long longVal2, long longVal3) {
        StorageOverlayHandlers.drawSlotBorderRect(drawScope, longVal, longVal2, longVal3);
    }

    public static final Modifier transformModifier(
            Modifier modifier,
            Object obj,
            int idx,
            int index,
            MutableIntState intState,
            OverlayActionCallbacks overlayActionCallbacks,
            Function1 callback,
            Function2 block
    ) {
        Object[] keys = new Object[]{obj, idx, index, overlayActionCallbacks != null};
        return SuspendingPointerInputFilterKt.pointerInput(
                modifier,
                keys,
                new OverlayActionCallbacksHolder(index, overlayActionCallbacks, block, intState, callback, idx)
        );
    }

    public static final Modifier transformModifierAlt(Modifier modifier, Object obj, Function1 callback) {
        return SuspendingPointerInputFilterKt.pointerInput(modifier, obj, new StorageOverlayHandlers.FunctionHolder(callback));
    }

    @Composable
    public static final Float resolveFactorForEnabled(boolean flag, Composer composer, int idx) {
        composer.startReplaceGroup(744207546);
        if (!flag) {
            composer.endReplaceGroup();
            return null;
        }
        InfiniteTransition transition = InfiniteTransitionKt.rememberInfiniteTransition(null, composer, 0, 1);
        float value = ((Number) InfiniteTransitionKt.animateFloat(
                transition,
                0.25F,
                1.0F,
                ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(
                        ComposeInteraction.tween(450, 0, null, 6), RepeatMode.Reverse, 0L, 4, null
                ),
                null,
                composer,
                432 | InfiniteTransition.$stable | (InfiniteRepeatableSpec.$stable << 9),
                8
        ).getValue()).floatValue();
        composer.endReplaceGroup();
        return value;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionSecondary(Composer composer2, int idx) {
        StorageOverlayViewSections.renderSectionSecondary(composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionSecondaryAlt(StoragePageKey storagePageKey, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1159866744);
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean keyChanged = (idx & 8) == 0 ? composer2.changed(storagePageKey) : composer2.changedInstance(storagePageKey);
            dirty = idx | (keyChanged ? 4 : 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            StoragePresetStore presetStore = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
            List stacks = (List) StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey);
            StorageSortAction sortAction = presetStore.getNONEEnum(storagePageKey);
            renderSection(
                    ComposableLambdaKt.rememberComposableLambda(
                            -792694577,
                            true,
                            (Function2) (composer, number) -> StorageOverlayViewComponents.composeContentSecondary(
                                    presetStore, storagePageKey, StoragePresetsFeature.INSTANCE, sortAction, stacks,
                                    (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    6
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeSettingsDialogHost(
                    storagePageKey, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionFallback(StoragePageKey storagePageKey, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionFallback(storagePageKey, composer2, idx);
    }

    public static final Modifier transformModifier(Modifier modifier, Function0 action) {
        return SuspendingPointerInputFilterKt.pointerInput(modifier, Unit.INSTANCE, new StorageOverlayHandlers.FunctionHolderPrimary(action));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionFallback(Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionFallback(composer2, idx);
    }

    public static final int transformCount(int idx, int index, List list, int offset) {
        return idx + Math.max(index, new StorageOverlayView.MasonryLayout(list, offset).getTotalHeight());
    }

    public static final boolean matchesSnakeMessage(State state) {
        return (Boolean) state.getValue();
    }

    static final Map computeLookupMap(State state) {
        return (Map) state.getValue();
    }

    public static final boolean matchesSnakeMessagePrimary(State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit onPlaceable(Placeable placeable, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, 0, 0, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult computeMeasureResult(MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        return StorageOverlayHandlers.measureOverlayPanelFrame(measureScope, measurable, constraints);
    }

    public static final Unit onEnabledArray(boolean[] flags) {
        flags[0] = true;
        return Unit.INSTANCE;
    }

    public static final Unit onAnimatablePrimary(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(((Number) animatable.getValue()).floatValue());
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(Function2 block, int idx, Composer composer, int changed) {
        renderSection(block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCountForPageKeyPrimary(StoragePageKey storagePageKey) {
        return resolveCountForPageKey(storagePageKey);
    }

    public static final Map computeLookupMapPrimary(State state) {
        return computeLookupMap(state);
    }

    static {
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
        CORNER_SHAPE_PRIMARY = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F));
        CORNER_SHAPE_SECONDARY = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(3.0F));
    }

    public static final class MasonryLayout {

        public final List columns;
        public final Map yOffsetsByPage;
        public final int totalHeight;

        public MasonryLayout(List pages, int columnCount) {
            List<List<StoragePageKey>> cols = new ArrayList<>(columnCount);
            int[] heights = new int[columnCount];
            for (int i = 0; i < columnCount; i++) {
                cols.add(new ArrayList<>());
                heights[i] = -4;
            }
            Map<StoragePageKey, Integer> yOffsets = new HashMap<>();
            for (StoragePageKey pageKey : (Iterable<StoragePageKey>) pages) {
                int shortestCol = findShortestColumnIndex(heights);
                yOffsets.put(pageKey, heights[shortestCol] + 4);
                heights[shortestCol] += 4 + StorageOverlayView.resolveCountForPageKeyPrimary(pageKey);
                cols.get(shortestCol).add(pageKey);
            }
            this.columns = cols;
            this.yOffsetsByPage = yOffsets;
            this.totalHeight = RangesKt.coerceAtLeast(ArraysKt.maxOrThrow(heights), 0);
        }

        private static int findShortestColumnIndex(int[] heights) {
            int bestIdx = 0;
            int bestHeight = heights[0];
            for (int i = 1; i < heights.length; i++) {
                if (heights[i] < bestHeight) {
                    bestIdx = i;
                    bestHeight = heights[i];
                }
            }
            return bestIdx;
        }

        public final List getColumns() {
            return this.columns;
        }

        public final Map getYOffsetsByPage() {
            return this.yOffsetsByPage;
        }

        public final int getTotalHeight() {
            return this.totalHeight;
        }
    }
}
