package zip.nebula.client.feature.inventoryqol.presets.ui;

import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationVector1D;
import androidx.compose.animation.core.Easing;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.custom.PanelLayout;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StorageOverlayCallbacks;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StorageOverlayHandlers;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StoragePageMenuComponents;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StorageSlotGridCanvas;
import zip.nebula.client.feature.inventoryqol.presets.ui.storage.StorageToolbarLambdas;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.skyblock.menu.StorageSnapshotState;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

/** Extracted helper routines for {@link StorageOverlayView}. */
final class StorageOverlayViewComponents {

    private StorageOverlayViewComponents() {
    }

    private static int dirtyBit(Composer composer, Object target, int changed, int stabilityMask, int changedBit, int unchangedBit) {
        boolean isChanged = (changed & stabilityMask) == 0 ? composer.changed(target) : composer.changedInstance(target);
        return isChanged ? changedBit : unchangedBit;
    }

    static void renderSection(int idx, boolean flag, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-2053372757);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer2.changed(flag) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            StorageSnapshotState uiState = StoragePresetsFeature.INSTANCE.getUiState();
            Modifier rowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(16.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Storage", null, ThemeColors.INSTANCE.onBackground(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    StorageOverlayView.textStyle, composer2, 6, 12607488, 114682
            );
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), composer2, 6);

            StoragePageKey iconTargetPage = StoragePresetsFeature.INSTANCE.getUiStateResolved();
            String statusText = StorageToolbarLambdas.resolveHeaderStatusText(idx, flag, uiState, iconTargetPage);
            long statusColor;
            if (iconTargetPage == null && !StoragePresetsFeature.INSTANCE.isUiStateMapped()) {
                composer2.startReplaceGroup(498641436);
                statusColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(498640444);
                statusColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    statusText,
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    statusColor,
                    null, 0L, null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                    StorageOverlayView.textStyleSecondary, composer2, 0, 12607872, 110584
            );

            StorageOverlayView.renderSectionPrimary(composer2, 0);
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(3.0F)), composer2, 6);

            if (StoragePresetsFeature.INSTANCE.isUiStateMapped() && !StoragePresetsFeature.INSTANCE.isUiStateSorted()) {
                composer2.startReplaceGroup(-1721697482);
                StorageOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                -2103184271,
                                true,
                                (Function2) (composer, number) -> StorageToolbarLambdas.composeStopButton(
                                        StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                                ),
                                composer2,
                                54
                        ),
                        composer2,
                        6
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1721558292);
                StorageOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                -1540398278,
                                true,
                                (Function2) (composer, number) -> StorageToolbarLambdas.composePutAwayButton(
                                        StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                                ),
                                composer2,
                                54
                        ),
                        composer2,
                        6
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(3.0F)), composer2, 6);

                Object cachedRightClickSort = composer2.rememberedValue();
                if (cachedRightClickSort == Composer.Companion.getEmpty()) {
                    cachedRightClickSort = (Function0) () -> StorageOverlayCallbacks.sortAllPages(StoragePresetsFeature.INSTANCE);
                    composer2.updateRememberedValue(cachedRightClickSort);
                }
                Modifier sortBoxMod = StorageOverlayView.transformModifier(Modifier.Companion, (Function0) cachedRightClickSort);
                MeasurePolicy sortBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
                ComposeLayoutHelpers.beginLayoutNode(composer2, sortBoxPolicy, sortBoxMod);
                StorageOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                362355072,
                                true,
                                (Function2) (composer, number) -> StorageToolbarLambdas.composeSortButton(
                                        StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                                ),
                                composer2,
                                54
                        ),
                        composer2,
                        6
                );
                composer2.endNode();
                composer2.endReplaceGroup();
            }

            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(3.0F)), composer2, 6);
            StorageOverlayView.renderSection(
                    ComposableLambdaKt.rememberComposableLambda(
                            -916196714,
                            true,
                            (Function2) (composer, number) -> StorageToolbarLambdas.composeRecacheButton(
                                    StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    6
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeHeaderRow(
                    idx, flag, changed, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static Unit onCount(
            int idx,
            List list,
            long longVal,
            List list2,
            long longVal2,
            Float floatVal,
            int offset,
            int step,
            List list3,
            List list4,
            List list5,
            MutableLongState mutableLongState,
            List list6,
            long longVal3,
            long longVal4,
            ContentDrawScope contentDrawScope
    ) {
        return StorageSlotGridCanvas.drawGridForegroundOverlays(
                idx, list, longVal, list2, longVal2, floatVal, offset, step,
                list3, list4, list5, mutableLongState, list6, longVal3, longVal4, contentDrawScope
        );
    }

    static Unit composeContentAlt(
            PresetItemMatcher presetItemMatcher,
            StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback,
            ItemStack stack,
            StoragePresetsFeature presetsInfoFeature,
            ColumnScope columnScope,
            Composer composer,
            int idx
    ) {
        return StoragePageMenuComponents.composeSlotContextMenuBody(
                presetItemMatcher, pageKeyHolderFallback, stack, presetsInfoFeature, columnScope, composer, idx
        );
    }

    static void renderSection(String str, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx, int defaultFlags) {
        StoragePageMenuComponents.renderMenuOptionRow(str, flag, flag2, action, composer2, idx, defaultFlags);
    }

    static void renderSection(
            StorageOverlayView.MasonryLayout masonryLayout,
            String str,
            Map map,
            Modifier modifier,
            Composer composer2,
            int idx
    ) {
        composer2 = composer2.startRestartGroup(332369634);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, masonryLayout, idx, 8, 4, 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(str) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= dirtyBit(composer2, map, idx, 512, 256, 128);
        }
        if ((idx & 3072) == 0) {
            dirty |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            Object cachedScope = composer2.rememberedValue();
            if (cachedScope == Composer.Companion.getEmpty()) {
                cachedScope = EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, composer2);
                composer2.updateRememberedValue(cachedScope);
            }
            CoroutineScope scope = (CoroutineScope) cachedScope;
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) composer2.consume(localDensity);
            State yOffsetsState = SnapshotStateKt.rememberUpdatedState(masonryLayout.getYOffsetsByPage(), composer2, 0);

            Integer scrollTrigger = StoragePresetsFeature.INSTANCE.getCountStatePrimary();
            boolean scrollTaskChanged = composer2.changed(yOffsetsState) | composer2.changed(scrollState) | composer2.changed(density);
            Object cachedScrollTask = composer2.rememberedValue();
            if (scrollTaskChanged || cachedScrollTask == Composer.Companion.getEmpty()) {
                cachedScrollTask = new PresetsInfoFeatureTask(StoragePresetsFeature.INSTANCE, scrollState, density, yOffsetsState, null);
                composer2.updateRememberedValue(cachedScrollTask);
            }
            EffectsKt.LaunchedEffect(scrollTrigger, (Function2) cachedScrollTask, composer2, 0);

            Modifier outerMod = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            boolean wheelChanged = composer2.changed(density) | composer2.changedInstance(scope) | composer2.changed(scrollState);
            Object cachedWheelHandler = composer2.rememberedValue();
            if (wheelChanged || cachedWheelHandler == Composer.Companion.getEmpty()) {
                cachedWheelHandler = new StorageOverlayDensityHolder(density, scope, scrollState);
                composer2.updateRememberedValue(cachedWheelHandler);
            }
            Modifier inputMod = SuspendingPointerInputFilterKt.pointerInput(outerMod, Unit.INSTANCE, (PointerInputEventHandler) cachedWheelHandler);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, inputMod);

            Modifier scrollRowMod = ComposeLayout.verticalScroll(
                    SizeKt.wrapContentWidth(Modifier.Companion, Alignment.Companion.getCenterHorizontally(), true),
                    scrollState, false, null, false, 12
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getTop(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, scrollRowMod);
            composer2.startReplaceGroup(1044256493);
            for (List columnPages : (Iterable<List>) masonryLayout.getColumns()) {
                Modifier colMod = ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(168.0F));
                Vertical colSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(4.0F));
                Horizontal start = Alignment.Companion.getStart();
                MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(colSpacing, start, composer2, 6);
                ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, colMod);
                composer2.startReplaceGroup(85992300);
                for (StoragePageKey pageKey : (Iterable<StoragePageKey>) columnPages) {
                    composer2.startMovableGroup(85992951, pageKey);
                    Object countObj = map.get(pageKey);
                    int matchCount = countObj != null ? ((Number) countObj).intValue() : 0;
                    StorageOverlayView.renderSection(
                            pageKey, str, matchCount, composer2, StoragePageKey.COMPOSE_STABILITY | (112 & dirty)
                    );
                    composer2.endMovableGroup();
                }
                composer2.endReplaceGroup();
                composer2.endNode();
            }
            composer2.endReplaceGroup();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeMasonry(
                    masonryLayout, str, map, modifier, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSectionAlt(StoragePageKey storagePageKey, boolean flag, boolean flag2, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(20254107);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(composer2, storagePageKey, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer2.changed(flag) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            dirty |= composer2.changed(idx) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            StoragePresetStore presetStore = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
            Modifier rowMod = ComposeLayout.height(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(12.0F)
            );
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, rowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            composer2.startReplaceGroup(-294167359);

            StorageOverlayView.renderSectionSecondary(storagePageKey, composer2, StoragePageKey.COMPOSE_STABILITY | (14 & dirty));
            SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(3.0F)), composer2, 6);

            Float pulseAlpha = StorageOverlayView.resolveFactorForEnabled(
                    Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateAlt(), storagePageKey), composer2, 0
            );
            String title = presetStore.getText(storagePageKey);
            Modifier weightMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Pair<String, StoragePageKey> inputKey = TuplesKt.to("name", storagePageKey);
            boolean keyInstChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changedInstance(storagePageKey));
            Object cachedPressCb = ComposeStateUtils.remember(
                    composer2,
                    keyInstChanged,
                    () -> (Function1) (boolVal -> StorageOverlayCallbacks.openStoragePageOnLeftClick(
                            StoragePresetsFeature.INSTANCE, storagePageKey, ((Boolean) boolVal).booleanValue()
                    ))
            );
            Modifier titleMod = ComposeInteraction.pointerHoverIcon(
                    StorageOverlayView.transformModifierAlt(weightMod, inputKey, (Function1) cachedPressCb),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
            );
            long titleColor;
            if (pulseAlpha != null) {
                composer2.startReplaceGroup(-286572300);
                titleColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), pulseAlpha.floatValue());
                composer2.endReplaceGroup();
            } else if (flag) {
                composer2.startReplaceGroup(-286570452);
                titleColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-286568854);
                titleColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    title, titleMod, titleColor, null, 0L, null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                    StorageOverlayView.textStylePrimary, composer2, 0, 12607872, 110584
            );

            if (flag2) {
                composer2.startReplaceGroup(-293555203);
                long countColor;
                if (idx > 0) {
                    composer2.startReplaceGroup(-286562196);
                    countColor = ThemeColors.INSTANCE.primary(composer2, 6);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-286561204);
                    countColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                    composer2.endReplaceGroup();
                }
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        String.valueOf(idx), null, countColor, null, 0L, null, null, null, 0L, null, null, 0L,
                        0, false, 1, 0, null,
                        StorageOverlayView.textStyleSecondary, composer2, 0, 12607488, 114682
                );
                SpacerKt.Spacer(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(2.0F)), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-293364925);
                composer2.endReplaceGroup();
            }

            if (Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateActive(), storagePageKey)) {
                composer2.startReplaceGroup(-293317402);
                StorageOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                -398745640,
                                true,
                                (Function2) (composer, number) -> StorageToolbarLambdas.composeEditLayoutDoneButton(
                                        StoragePresetsFeature.INSTANCE, (Composer) composer, ((Number) number).intValue()
                                ),
                                composer2,
                                54
                        ),
                        composer2,
                        6
                );
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-293166525);
                composer2.endReplaceGroup();
                StorageOverlayView.renderSectionExtra(presetStore.getNONEEnum(storagePageKey), composer2, 0);
                StorageOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                -953296890,
                                true,
                                (Function2) (composer, number) -> StoragePageMenuComponents.composePageSettingsIconButton(
                                        StoragePresetsFeature.INSTANCE, storagePageKey, (Composer) composer, ((Number) number).intValue()
                                ),
                                composer2,
                                54
                        ),
                        composer2,
                        6
                );
                boolean isCollapsed = presetStore.getObservableList().contains(storagePageKey);
                StorageOverlayView.renderSection(
                        ComposableLambdaKt.rememberComposableLambda(
                                -185318339,
                                true,
                                (Function2) (composer, number) -> StorageToolbarLambdas.composePageCollapseChevron(
                                        isCollapsed, storagePageKey, StoragePresetsFeature.INSTANCE,
                                        (Composer) composer, ((Number) number).intValue()
                                ),
                                composer2,
                                54
                        ),
                        composer2,
                        6
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposePageHeader(
                    storagePageKey, flag, flag2, idx, changed, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSectionFallback(StoragePageKey storagePageKey, Composer composer2, int idx) {
        StoragePageMenuComponents.renderPageNameField(storagePageKey, composer2, idx);
    }

    static void renderSectionSecondary(StoragePageKey storagePageKey, Composer composer2, int idx) {
        StoragePageMenuComponents.renderPageHeaderIcon(storagePageKey, composer2, idx);
    }

    static Unit onItems(
            List list,
            int idx,
            int offset,
            List list2,
            List list3,
            MutableIntState intState,
            Function1 callback,
            GuiGraphicsExtractor graphics,
            float floatVal,
            float floatVal2
    ) {
        return StorageSlotGridCanvas.drawGridItemsAndTooltip(
                list, idx, offset, list2, list3, intState, callback, graphics, floatVal, floatVal2
        );
    }

    static void renderSectionExtra(StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback, long longVal, Composer composer2, int idx) {
        StoragePageMenuComponents.renderSlotContextMenuPopup(pageKeyHolderFallback, longVal, composer2, idx);
    }

    static void renderSectionFallback(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1124194810);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier fullMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, fullMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            RoundedCornerShape pillShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F));
            int topOffsetDp = Math.max(2, StoragePresetsFeature.INSTANCE.getCountStateSecondary() - 14);
            Modifier pillMod = boxScope.align(Modifier.Companion, Alignment.Companion.getTopCenter());
            pillMod = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                            ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(pillMod, 0.0F, ComposeUnits.dp((float) topOffsetDp), 1, null),
                            pillShape
                    ),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.92F),
                    null,
                    2
            );
            pillMod = ComposeGraphics.border(pillMod, ComposeUnits.dp(0.5F), ThemeColors.INSTANCE.divider(composer2, 6), pillShape);
            pillMod = ComposeLayout.paddingHV(pillMod, ComposeUnits.dp(5.0F), ComposeUnits.dp(2.0F));

            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    ComposeLayout.spacedBy(ComposeUnits.dp(3.0F)), Alignment.Companion.getTop(), composer2, 6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, pillMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Hypixel's storage menu", null, ThemeColors.INSTANCE.onSurface(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    StorageOverlayView.textStyleSecondary, composer2, 6, 12607488, 114682
            );
            if (StoragePresetsFeature.INSTANCE.isInactive()) {
                composer2.startReplaceGroup(1120094026);
                String hint = StoragePresetsFeature.INSTANCE.getLabel() + " for Nebula's";
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        hint, null, ThemeColors.INSTANCE.primary(composer2, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                        StorageOverlayView.textStyleSecondary, composer2, 0, 12607488, 114682
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1120205502);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeFallbackPill(
                    idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static Unit onCount(
            int idx,
            List list,
            float floatVal,
            MutableIntState intState,
            List list2,
            long longVal,
            Collection collection,
            long longVal2,
            DrawScope drawScope
    ) {
        return StorageSlotGridCanvas.drawGridBackgroundHighlights(
                idx, list, floatVal, intState, list2, longVal, collection, longVal2, drawScope
        );
    }

    static void renderSectionExtra(StorageSortAction storageSortAction, Composer composer2, int idx) {
        StoragePageMenuComponents.renderSortActionBadge(storageSortAction, composer2, idx);
    }

    static void renderSectionPrimary(StoragePageKey storagePageKey, Composer composer2, int idx) {
        StoragePageMenuComponents.renderUnreadPagePlaceholder(storagePageKey, composer2, idx);
    }

    static Animatable resolveAnimatableForPayload(
            Object obj,
            int idx,
            float floatVal,
            Easing easing,
            Composer composer,
            int changed,
            int defaultFlags
    ) {
        if ((defaultFlags & 2) != 0) {
            idx = 220;
        }
        if ((defaultFlags & 4) != 0) {
            floatVal = 0.0F;
        }
        if ((defaultFlags & 8) != 0) {
            easing = EasingKt.getFastOutSlowInEasing();
        }
        boolean targetChanged = composer.changed(obj);
        Object cachedAnim = composer.rememberedValue();
        if (targetChanged || cachedAnim == Composer.Companion.getEmpty()) {
            cachedAnim = ComposeInteraction.animatable(floatVal, 0.0F, 2);
            composer.updateRememberedValue(cachedAnim);
        }
        Animatable animatable = (Animatable) cachedAnim;
        boolean durationChanged = ((changed & 112 ^ 48) > 32 && composer.changed(idx)) || (changed & 48) == 32;
        boolean easingChanged = ((changed & 7168 ^ 3072) > 2048 && composer.changed(easing)) || (changed & 3072) == 2048;
        boolean taskChanged = composer.changedInstance(animatable) | durationChanged | easingChanged;
        Object cachedTask = composer.rememberedValue();
        if (taskChanged || cachedTask == Composer.Companion.getEmpty()) {
            cachedTask = new StorageOverlayHandlers.AnimatableTask(animatable, idx, easing, null);
            composer.updateRememberedValue(cachedTask);
        }
        EffectsKt.LaunchedEffect(animatable, (Function2) cachedTask, composer, Animatable.$stable | AnimationVector1D.$stable);
        return animatable;
    }

    static PanelLayout computePanelLayout(long longVal, PanelLayout panelLayout) {
        return StorageSlotGridCanvas.computePanelLayout(longVal, panelLayout);
    }

    static Unit composeContentSecondary(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, Composer composer, int idx) {
        return StoragePageMenuComponents.composePageSettingsIconButton(presetsInfoFeature, storagePageKey, composer, idx);
    }

    static void renderSectionAlt(Modifier modifier, Composer composer2, int idx) {
        StorageToolbarLambdas.renderEmptyStorageMessage(modifier, composer2, idx);
    }

    static Unit composeContentSecondary(
            StoragePresetStore storagePresetStore,
            StoragePageKey storagePageKey,
            StoragePresetsFeature presetsInfoFeature,
            StorageSortAction storageSortAction,
            List list,
            Composer composer2,
            int idx
    ) {
        return StoragePageMenuComponents.composePageSettingsDialog(
                storagePresetStore, storagePageKey, presetsInfoFeature, storageSortAction, list, composer2, idx
        );
    }
}
