package zip.nebula.client.feature.inventoryqol.presets.ui.inventory;

import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.TweenSpec;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.TransformOriginKt;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntOffset;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PresetCategory;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlotMatchMode;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.skyblock.pet.SkyBlockPet;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class InventoryPresetsCallbacks {

    private InventoryPresetsCallbacks() {
    }

    public static ContentTransform buildSlideTransform(AnimatedContentTransitionScope scope) {
        boolean forward = scope.getTargetState() != null;
        TweenSpec tweenSpec = ComposeInteraction.tween(180, 0, null, 6);
        return scope.using(
                AnimatedContentKt.togetherWith(
                        EnterExitTransitionKt.slideInHorizontally(
                                tweenSpec,
                                number -> slideInOffset(forward, KotlinReflectBridge.unboxInt(number))
                        ),
                        EnterExitTransitionKt.slideOutHorizontally(
                                tweenSpec,
                                number -> slideOutOffset(forward, KotlinReflectBridge.unboxInt(number))
                        )
                ),
                ComposeUiReflectBridge.AnimatedContentKt_SizeTransform$default(true, null, 2, null)
        );
    }

    private static int slideInOffset(boolean forward, int fullWidth) {
        return forward ? fullWidth : -fullWidth;
    }

    private static int slideOutOffset(boolean forward, int fullWidth) {
        return forward ? -fullWidth : fullWidth;
    }

    public static IntOffset verticalDragOffset(float dyPx, Density density) {
        int roundedY = MathKt.roundToInt(dyPx);
        return ComposeUnits.intOffsetBox(ComposeUnits.intOffset((long) roundedY & 4294967295L));
    }

    public static Unit openCategorySettings(PresetCategory category) {
        StoragePresetsFeature.INSTANCE.applyLabelPrimary(category.getId());
        return Unit.INSTANCE;
    }

    public static Unit openPresetEditor(InventoryPreset preset) {
        StoragePresetsFeature.INSTANCE.applyLabelFallback(preset.getId());
        return Unit.INSTANCE;
    }

    public static Unit invokeOnLeftClick(Function0 action, boolean rightClick) {
        if (!rightClick) {
            action.invoke();
        }
        return Unit.INSTANCE;
    }

    public static MeasureResult measureAnchoredPopup(
            long anchorRootOffset,
            long panelRootOffset,
            boolean[] flippedUpFlag,
            float cellHeightPx,
            MeasureScope measureScope,
            Measurable measurable,
            Constraints constraints
    ) {
        Placeable placeable = ComposeLayout.measure(
                measurable, ComposeTextUnitReflectBridge.ConstraintsKt_Constraints$default(0, 0, 0, 0, 15, null)
        );
        long rel = ComposeUnits.offsetMinus(anchorRootOffset, panelRootOffset);
        int maxW = ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints));
        int maxH = ComposeUnits.constraintsMaxHeight(ComposeUnits.constraintsUnbox(constraints));
        int x = RangesKt.coerceIn(
                (int) Float.intBitsToFloat((int) (rel >> 32)),
                0,
                RangesKt.coerceAtLeast(maxW - placeable.getWidth(), 0)
        );
        float rawY = Float.intBitsToFloat((int) (rel & 4294967295L));
        flippedUpFlag[0] = rawY + (float) placeable.getHeight() > (float) maxH;
        int y = flippedUpFlag[0]
                ? RangesKt.coerceAtLeast((int) (rawY - cellHeightPx - (float) placeable.getHeight()), 0)
                : (int) rawY;
        return ComposeLayout.layout(
                measureScope,
                maxW,
                maxH,
                null,
                placementScope -> placePopupAt(placeable, x, y, (PlacementScope) placementScope),
                4
        );
    }

    private static Unit placePopupAt(Placeable placeable, int x, int y, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, x, y, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static Unit applyPopupScaleLayer(Animatable animatable, boolean[] flippedUpFlag, GraphicsLayerScope layerScope) {
        float progress = ((Number) animatable.getValue()).floatValue();
        float scale = 0.9F + 0.100000024F * progress;
        layerScope.setAlpha(progress);
        layerScope.setScaleX(scale);
        layerScope.setScaleY(scale);
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setTransformOrigin___ExYCQ(
                layerScope, TransformOriginKt.TransformOrigin(0.0F, flippedUpFlag[0] ? 1.0F : 0.0F)
        );
        return Unit.INSTANCE;
    }

    public static Unit applyEditorPanelClipLayer(GraphicsLayerScope layerScope) {
        layerScope.setAlpha(StoragePresetsFeature.INSTANCE.getUiStateParsed().getEditor());
        layerScope.setClip(true);
        return Unit.INSTANCE;
    }

    public static MeasureResult measureAnimatedEditorWidth(
            int targetWidthDp,
            MeasureScope measureScope,
            Measurable measurable,
            Constraints constraints
    ) {
        int fullWidthPx = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp((float) targetWidthDp));
        Placeable placeable = ComposeLayout.measure(
                measurable,
                ComposeTextUnitReflectBridge.Constraints$Companion_fixed_JhjzzOo(
                        Constraints.Companion, fullWidthPx, ComposeUnits.constraintsMaxHeight(ComposeUnits.constraintsUnbox(constraints))
                )
        );
        int animatedWidth = MathKt.roundToInt((float) fullWidthPx * StoragePresetsFeature.INSTANCE.getUiStateParsed().getEditor());
        return ComposeLayout.layout(
                measureScope,
                animatedWidth,
                placeable.getHeight(),
                null,
                placementScope -> placePopupAt(placeable, 0, 0, (PlacementScope) placementScope),
                4
        );
    }

    public static Unit openPresetSlotContextMenu(StoragePresetsFeature feature, List slotIndices, int cellIdx, Offset offset) {
        feature.applyCountExtra(((Number) slotIndices.get(cellIdx)).intValue(), ComposeUnits.offsetUnbox(offset));
        return Unit.INSTANCE;
    }

    public static Unit handlePresetSlotClick(StoragePresetsFeature feature, List slotIndices, int cellIdx, boolean rightClick) {
        if (!rightClick) {
            feature.applyCount(((Number) slotIndices.get(cellIdx)).intValue());
        }
        return Unit.INSTANCE;
    }

    public static Unit updateButtonBottomLeftAnchor(Offset[] anchorHolder, LayoutCoordinates coords) {
        long rootPos = LayoutCoordinatesKt.positionInRoot(coords);
        long size = ComposeUiReflectBridge.LayoutCoordinates_getSize_YbymL2g(coords);
        float heightPx = (float) ((int) (size & 4294967295L));
        long zeroBits = (long) Float.floatToRawIntBits(0.0F);
        long yBits = (long) Float.floatToRawIntBits(heightPx);
        anchorHolder[0] = ComposeUnits.offsetBox(
                ComposeUnits.offsetPlus(rootPos, ComposeUnits.offset((zeroBits << 32) | (yBits & 4294967295L)))
        );
        return Unit.INSTANCE;
    }

    public static Unit clearPresetCategory(StoragePresetsFeature feature, InventoryPreset preset) {
        feature.applyLabelPrimaryAlt(preset.getId(), null);
        return Unit.INSTANCE;
    }

    public static Unit assignPresetCategory(StoragePresetsFeature feature, InventoryPreset preset, PresetCategory category) {
        feature.applyLabelPrimaryAlt(preset.getId(), category.getId());
        return Unit.INSTANCE;
    }

    public static Unit togglePresetPetSelection(
            StoragePresetsFeature feature,
            InventoryPreset preset,
            List pets,
            int petIdx,
            boolean rightClick
    ) {
        if (!rightClick && Objects.equals(feature.getUiStateInitial(), preset.getId())) {
            String uniqueId = ((SkyBlockPet) pets.get(petIdx)).getUniqueId();
            boolean shouldSelect = !Objects.equals(uniqueId, preset.getPet());
            feature.applyLabelSecondary(preset.getId(), shouldSelect ? uniqueId : null);
        }
        return Unit.INSTANCE;
    }

    public static Unit selectPresetSlotMatchMode(
            StoragePresetsFeature feature,
            StoragePresetsFeature.TimestampHolder holder,
            ItemIdentifierType mode
    ) {
        feature.applyCountSecondary(holder.getCount(), mode);
        return Unit.INSTANCE;
    }

    public static Unit setPresetSlotRuleAny(StoragePresetsFeature feature, StoragePresetsFeature.TimestampHolder holder) {
        feature.applyCountAlt(holder.getCount(), PresetSlotMatchMode.ANY);
        return Unit.INSTANCE;
    }

    public static Unit setPresetSlotRuleEmpty(StoragePresetsFeature feature, StoragePresetsFeature.TimestampHolder holder) {
        feature.applyCountAlt(holder.getCount(), PresetSlotMatchMode.EMPTY);
        return Unit.INSTANCE;
    }

    public static DisposableEffectResult createPresetNameDisposeEffect(StoragePresetsFeature feature, DisposableEffectScope scope) {
        return new PresetNameEntry(feature);
    }

    public static DisposableEffectResult createCategoryNameDisposeEffect(StoragePresetsFeature feature, DisposableEffectScope scope) {
        return new CategoryNameEntry(feature);
    }

    public static Unit updatePresetName(StoragePresetsFeature feature, String presetId, String newName) {
        feature.applyLabelAlt(presetId, newName);
        return Unit.INSTANCE;
    }

    public static Unit updateCategoryName(StoragePresetsFeature feature, String categoryId, String newName) {
        feature.applyLabelFallback(categoryId, newName);
        return Unit.INSTANCE;
    }

    public static Unit refreshFocus(StoragePresetsFeature feature) {
        feature.requestFocusRefresh();
        return Unit.INSTANCE;
    }

    public static Unit unfoldPinnedTabOnLeftClick(StoragePresetStore store, boolean rightClick) {
        if (!rightClick) {
            store.processTarget();
        }
        return Unit.INSTANCE;
    }

    public static Unit toggleCategoryPinned(StoragePresetsFeature feature, String categoryId, boolean pinned) {
        feature.applyLabelExtra(categoryId);
        return Unit.INSTANCE;
    }

    public static Unit handlePinnedGroupRowClick(
            InventoryPresetsView.PresetGroupHeader header,
            StoragePresetsFeature feature,
            boolean rightClick
    ) {
        if (rightClick) {
            return Unit.INSTANCE;
        }
        switch ((Object) header) {
            case InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder _ ->
                    feature.applyLabelSecondary(header.getPresetFilterLabel());
            case InventoryPresetsView.PresetGroupHeader.PresetHolder _ ->
                    feature.applyLabelAlt(header.getPresetFilterLabel());
            case null, default -> throw new NoWhenBranchMatchedException();
        }
        return Unit.INSTANCE;
    }

    public static Unit recomposeSidebarPanel(int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeAnimatedCategoryHost(
            String categoryId,
            Modifier modifier,
            Function3 content,
            int idx,
            Composer composer,
            int changed
    ) {
        InventoryPresetsView.renderSection(categoryId, modifier, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeDraggablePresetList(List items, Modifier modifier, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSection(items, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposePresetGroupRow(
            InventoryPresetsView.PresetGroupHeader header,
            boolean dragging,
            float offsetPx,
            boolean dropTarget,
            boolean compactPinned,
            int idx,
            int defaultFlags,
            Composer composer,
            int changed
    ) {
        InventoryPresetsView.renderSection(
                header, dragging, offsetPx, dropTarget, compactPinned, composer,
                RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
        );
        return Unit.INSTANCE;
    }

    public static Unit recomposeCategoryRowContent(
            RowScope rowScope,
            PresetCategory category,
            boolean hovered,
            boolean showActions,
            int idx,
            Composer composer,
            int changed
    ) {
        InventoryPresetsView.renderSection(rowScope, category, hovered, showActions, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposePresetRowContent(
            RowScope rowScope,
            InventoryPreset preset,
            boolean hovered,
            long textColor,
            boolean showActions,
            int idx,
            Composer composer,
            int changed
    ) {
        InventoryPresetsView.renderSection(
                rowScope, preset, hovered, textColor, showActions, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static Unit recomposeSmallIconButton(
            String icon,
            String tooltip,
            Object inputKey,
            Function0 action,
            int idx,
            Composer composer,
            int changed
    ) {
        InventoryPresetsView.renderSectionAlt(icon, tooltip, inputKey, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeKeybindBadge(String text, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSection(text, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeAnchoredPopup(
            long anchorOffset,
            long panelOrigin,
            float cellHeightPx,
            Function0 onClose,
            Function3 content,
            int idx,
            Composer composer,
            int changed
    ) {
        InventoryPresetsView.renderSectionAlt(
                anchorOffset, panelOrigin, cellHeightPx, onClose, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static Unit recomposePresetSlotsCard(InventoryPreset preset, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSectionAlt(preset, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeEditingHeader(InventoryPreset preset, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSectionPrimary(preset, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeEditorPane(InventoryPreset preset, String searchQuery, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSectionAlt(preset, searchQuery, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeEditorSettingsCard(InventoryPreset preset, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSectionSecondary(preset, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeLabeledFieldRow(String label, Function2 content, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSectionExtra(label, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeCategoryPickerPopup(long anchorOffset, long panelOrigin, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSectionSecondary(anchorOffset, panelOrigin, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposePetSelectorCard(InventoryPreset preset, String searchQuery, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSectionPrimary(preset, searchQuery, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposePresetSlotMenuPopup(
            StoragePresetsFeature.TimestampHolder holder,
            long panelOrigin,
            int idx,
            Composer composer,
            int changed
    ) {
        InventoryPresetsView.renderSectionEntry(holder, panelOrigin, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposePresetNameField(String presetId, String name, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSectionItem(presetId, name, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeCategoryNameField(String categoryId, String name, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSectionPrimaryAlt(categoryId, name, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposePinnedOverlayPanel(int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static Unit recomposeCategorySettingsDialogHost(String categoryId, int idx, Composer composer, int changed) {
        InventoryPresetsView.renderSectionPrimaryAlt(categoryId, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final class PresetNameEntry implements DisposableEffectResult {

        private final StoragePresetsFeature feature;

        public PresetNameEntry(StoragePresetsFeature feature) {
            this.feature = feature;
        }

        @Override
        public void dispose() {
            this.feature.unregisterFocusTarget("preset name");
        }
    }

    public static final class CategoryNameEntry implements DisposableEffectResult {

        private final StoragePresetsFeature feature;

        public CategoryNameEntry(StoragePresetsFeature feature) {
            this.feature = feature;
        }

        @Override
        public void dispose() {
            this.feature.unregisterFocusTarget("category name");
        }
    }

    public static final class SwallowTapHandler implements PointerInputEventHandler {

        public static final SwallowTapHandler INSTANCE = new SwallowTapHandler();

        @Override
        public final Object invoke(PointerInputScope scope, Continuation continuation) {
            Object result = ComposeInteraction.detectTapGestures(scope, null, null, null, offset -> Unit.INSTANCE, 7, continuation);
            return result == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? result : Unit.INSTANCE;
        }
    }

    public static final class DismissBackdropTapHandler implements PointerInputEventHandler {

        private final Function0 onDismiss;

        public DismissBackdropTapHandler(Function0 onDismiss) {
            this.onDismiss = onDismiss;
        }

        @Override
        public final Object invoke(PointerInputScope scope, Continuation continuation) {
            Object result = ComposeInteraction.detectTapGestures(
                    scope,
                    null,
                    null,
                    null,
                    offset -> {
                        this.onDismiss.invoke();
                        return Unit.INSTANCE;
                    },
                    7,
                    continuation
            );
            return result == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? result : Unit.INSTANCE;
        }
    }

    public static final class ClosePresetSlotMenuRef extends FunctionReferenceImpl implements Function0 {

        public ClosePresetSlotMenuRef(Object receiver) {
            super(0, receiver, StoragePresetsFeature.class, "closePresetSlotMenu", "closePresetSlotMenu()V", 0);
        }

        public final void dispatchTarget() {
            ((StoragePresetsFeature) this.receiver).updateStateCached();
        }

        @Override
        public Object invoke() {
            this.dispatchTarget();
            return Unit.INSTANCE;
        }
    }

    public static final class ClosePresetCategoryMenuRef extends FunctionReferenceImpl implements Function0 {

        public ClosePresetCategoryMenuRef(Object receiver) {
            super(0, receiver, StoragePresetsFeature.class, "closePresetCategoryMenu", "closePresetCategoryMenu()V", 0);
        }

        public final void dispatchTarget() {
            ((StoragePresetsFeature) this.receiver).updateStateMapped();
        }

        @Override
        public Object invoke() {
            this.dispatchTarget();
            return Unit.INSTANCE;
        }
    }
}
