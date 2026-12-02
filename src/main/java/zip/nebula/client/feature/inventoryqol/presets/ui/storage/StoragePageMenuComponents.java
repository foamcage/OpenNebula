package zip.nebula.client.feature.inventoryqol.presets.ui.storage;

import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import java.util.List;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView;
import zip.nebula.client.feature.inventoryqol.presets.ui.StorageOverlayView;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class StoragePageMenuComponents {

    private StoragePageMenuComponents() {
    }

    private static int dirtyBit(Composer composer, Object target, int changed, int stabilityMask, int changedBit, int unchangedBit) {
        boolean isChanged = (changed & stabilityMask) == 0 ? composer.changed(target) : composer.changedInstance(target);
        return isChanged ? changedBit : unchangedBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composeSlotContextMenuBody(
            PresetItemMatcher currentMatcher,
            StoragePresetsFeature.PageKeyHolderFallback menuContext,
            ItemStack currentStack,
            StoragePresetsFeature feature,
            ColumnScope columnScope,
            Composer composer,
            int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            if (currentMatcher == null) {
                composer.startReplaceGroup(-170439032);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-170938752);
                Modifier headerMod = ComposeLayout.paddingHVDefault(Modifier.Companion, ComposeUnits.dp(4.0F), 0.0F, 2);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "Match by", headerMod, ThemeColors.INSTANCE.onSurface(composer, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                        StorageOverlayView.textStyleSecondary, composer, 54, 12607488, 114680
                );
                composer.startReplaceGroup(-698246318);
                for (ItemIdentifierType mode : ItemIdentifierType.values()) {
                    composer.startReplaceGroup(-170768624);
                    if (PresetItemMatcher.COMPANION.fromMode(currentMatcher.getPreviewStack(), mode) != null) {
                        boolean selected = currentMatcher.getMatchMode() == mode;
                        boolean modeChanged = composer.changedInstance(menuContext) | composer.changed(mode.ordinal());
                        Object cachedSelect = composer.rememberedValue();
                        if (modeChanged || cachedSelect == Composer.Companion.getEmpty()) {
                            cachedSelect = (Function0) () -> StorageOverlayCallbacks.selectSlotMatchMode(feature, menuContext, mode);
                            composer.updateRememberedValue(cachedSelect);
                        }
                        StorageOverlayView.renderSection(mode.getLabelPrimary(), selected, false, (Function0) cachedSelect, composer, 0, 4);
                    }
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
                Modifier dividerMod = ComposeLayout.fillMaxWidth(
                        ComposeLayout.paddingHVDefault(Modifier.Companion, 0.0F, ComposeUnits.dp(2.0F), 1), 0.0F, 1
                );
                BoxKt.Box(
                        ComposeGraphics.backgroundDefault(
                                ComposeLayout.height(dividerMod, ComposeUnits.dp(0.5F)),
                                ThemeColors.INSTANCE.divider(composer, 6),
                                null, 2
                        ),
                        composer, 0
                );
                composer.endReplaceGroup();
            }

            if (currentStack == null) {
                composer.startReplaceGroup(-170328920);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-698233653);
                boolean ctxChanged = composer.changedInstance(menuContext);
                Object cachedReserve = composer.rememberedValue();
                if (ctxChanged || cachedReserve == Composer.Companion.getEmpty()) {
                    cachedReserve = (Function0) () -> StorageOverlayCallbacks.reserveCurrentItemInSlot(feature, menuContext);
                    composer.updateRememberedValue(cachedReserve);
                }
                StorageOverlayView.renderSection("Reserve item here now", false, false, (Function0) cachedReserve, composer, 6, 6);
                composer.endReplaceGroup();
            }

            if (currentMatcher == null) {
                composer.startReplaceGroup(-170215832);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-698229974);
                boolean ctxChanged = composer.changedInstance(menuContext);
                Object cachedClear = composer.rememberedValue();
                if (ctxChanged || cachedClear == Composer.Companion.getEmpty()) {
                    cachedClear = (Function0) () -> StorageOverlayCallbacks.clearReservedSlot(feature, menuContext);
                    composer.updateRememberedValue(cachedClear);
                }
                StorageOverlayView.renderSection("Clear slot", false, true, (Function0) cachedClear, composer, 390, 2);
                composer.endReplaceGroup();
            }

            if (currentMatcher == null && currentStack == null) {
                composer.startReplaceGroup(-170144997);
                Modifier emptyLabelMod = ComposeLayout.paddingHV(Modifier.Companion, ComposeUnits.dp(4.0F), ComposeUnits.dp(2.0F));
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "Empty slot", emptyLabelMod, ThemeColors.INSTANCE.onSurface(composer, 6),
                        null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                        StorageOverlayView.textStyleSecondary, composer, 54, 12607488, 114680
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-169999576);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderMenuOptionRow(
            String label,
            boolean isChecked,
            boolean isDestructive,
            Function0 onClick,
            Composer composer2,
            int idx,
            int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-1564382919);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(label) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            dirty |= 48;
        } else if ((idx & 48) == 0) {
            dirty |= composer2.changed(isChecked) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            dirty |= 384;
        } else if ((idx & 384) == 0) {
            dirty |= composer2.changed(isDestructive) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer2.changedInstance(onClick) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            if ((defaultFlags & 2) != 0) {
                isChecked = false;
            }
            if ((defaultFlags & 4) != 0) {
                isDestructive = false;
            }
            Object rememberedSource = composer2.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            Modifier rowMod = ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(10.0F));
            long hoverBg;
            if (StorageOverlayView.matchesSnakeMessagePrimary(hoveredState)) {
                composer2.startReplaceGroup(-133420756);
                hoverBg = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-133419772);
                composer2.endReplaceGroup();
                hoverBg = ComposeGraphics.colorTransparent();
            }
            rowMod = ComposeInteraction.hoverable(ComposeGraphics.backgroundDefault(rowMod, hoverBg, null, 2), interactionSource, false, 2);

            boolean actionChanged = (dirty & 7168) == 2048;
            Object cachedPressCb = composer2.rememberedValue();
            if (actionChanged || cachedPressCb == Composer.Companion.getEmpty()) {
                cachedPressCb = (Function1) rightObj -> StorageOverlayCallbacks.invokeOnLeftClick(onClick, ((Boolean) rightObj).booleanValue());
                composer2.updateRememberedValue(cachedPressCb);
            }
            rowMod = ComposeInteraction.pointerHoverIcon(
                    StorageOverlayView.transformModifierAlt(rowMod, label, (Function1) cachedPressCb),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
            );
            Modifier paddedMod = ComposeLayout.paddingHVDefault(rowMod, ComposeUnits.dp(4.0F), 0.0F, 2);
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, paddedMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    isChecked ? "\u2713" : "",
                    ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(6.0F)),
                    ThemeColors.INSTANCE.primary(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    StorageOverlayView.textStyleSecondary, composer2, 48, 12607488, 114680
            );
            long labelColor;
            if (isDestructive) {
                composer2.startReplaceGroup(-1175037757);
                labelColor = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
            } else if (isChecked) {
                composer2.startReplaceGroup(-1175036566);
                labelColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1175035576);
                labelColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            }
            MarqueeTextWidget.renderSection(
                    label,
                    StorageOverlayView.matchesSnakeMessagePrimary(hoveredState),
                    ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                    StorageOverlayView.textStyleSecondary,
                    labelColor,
                    0L, null,
                    ComposeUnits.dp(4.0F),
                    ComposeUnits.dp(24.0F),
                    composer2,
                    113249280 | (14 & dirty),
                    96
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean fChecked = isChecked;
            final boolean fDestructive = isDestructive;
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeMenuOptionRow(
                    label, fChecked, fDestructive, onClick, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderPageNameField(StoragePageKey pageKey, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-61034877);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, pageKey, idx, 8, 4, 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Object cachedDisposeCb = composer2.rememberedValue();
            if (cachedDisposeCb == Composer.Companion.getEmpty()) {
                cachedDisposeCb = (Function1) scope -> StorageOverlayCallbacks.createSettingsNameDisposeEffect(
                        StoragePresetsFeature.INSTANCE, (DisposableEffectScope) scope
                );
                composer2.updateRememberedValue(cachedDisposeCb);
            }
            EffectsKt.DisposableEffect(Unit.INSTANCE, (Function1) cachedDisposeCb, composer2, 54);

            String currentName = (String) StoragePresetsFeature.INSTANCE.getUiStatePrimary().getObservableMap().get(pageKey);
            if (currentName == null) {
                currentName = "";
            }
            boolean keyChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changedInstance(pageKey));
            Object cachedOnChange = composer2.rememberedValue();
            if (keyChanged || cachedOnChange == Composer.Companion.getEmpty()) {
                cachedOnChange = (Function1) text -> StorageOverlayCallbacks.updateCustomPageName(
                        StoragePresetsFeature.INSTANCE, pageKey, (String) text
                );
                composer2.updateRememberedValue(cachedOnChange);
            }
            Modifier focusMod = StoragePresetsFeature.INSTANCE.trackFocusModifier(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "settings name"
            );
            Object cachedOnDone = composer2.rememberedValue();
            if (cachedOnDone == Composer.Companion.getEmpty()) {
                cachedOnDone = (Function0) () -> StorageOverlayCallbacks.refreshOverlayFocus(StoragePresetsFeature.INSTANCE);
                composer2.updateRememberedValue(cachedOnDone);
            }
            NebulaUiPrimitives.renderSection(
                    currentName, (Function1) cachedOnChange, focusMod, pageKey.getDisplayName(),
                    null, false, false, null, 0, null, null, null, null, (Function0) cachedOnDone,
                    composer2, 0, 3072, 8176
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposePageNameField(
                    pageKey, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderPageHeaderIcon(StoragePageKey pageKey, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(482671243);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, pageKey, idx, 8, 4, 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            ItemStack iconStack = StoragePageCardSections.resolvePageIconStack(
                    pageKey, StoragePresetsFeature.INSTANCE.getUiStatePrimary(), StoragePresetsFeature.INSTANCE
            );
            Float pulseAlpha = StorageOverlayView.resolveFactorForEnabled(
                    Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateResolved(), pageKey), composer2, 0
            );
            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            Modifier outerMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(12.0F));
            boolean drawChanged = composer2.changed(pulseAlpha) | composer2.changed(primaryColor);
            Object cachedDrawCb = composer2.rememberedValue();
            if (drawChanged || cachedDrawCb == Composer.Companion.getEmpty()) {
                cachedDrawCb = (Function1) scope -> StorageOverlayCallbacks.drawPulseBorderOverlay(
                        pulseAlpha, primaryColor, (ContentDrawScope) scope
                );
                composer2.updateRememberedValue(cachedDrawCb);
            }
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, DrawModifierKt.drawWithContent(outerMod, (Function1) cachedDrawCb));

            Modifier iconMod = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(10.0F));
            boolean stackChanged = composer2.changedInstance(iconStack);
            Object cachedStackProvider = composer2.rememberedValue();
            if (stackChanged || cachedStackProvider == Composer.Companion.getEmpty()) {
                cachedStackProvider = (Function0) () -> StorageOverlayCallbacks.identityStack(iconStack);
                composer2.updateRememberedValue(cachedStackProvider);
            }
            BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(iconMod, false, false, null, (Function0) cachedStackProvider, 7, null), composer2, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposePageHeaderIcon(
                    pageKey, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSlotContextMenuPopup(
            StoragePresetsFeature.PageKeyHolderFallback menuContext,
            long panelOriginOffset,
            Composer composer2,
            int idx
    ) {
        composer2 = composer2.startRestartGroup(-1647600882);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, menuContext, idx, 8, 4, 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(panelOriginOffset) ? 32 : 16;
        }
        if (composer2.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            StoragePresetsFeature feature = StoragePresetsFeature.INSTANCE;
            List matchers = (List) feature.getUiStatePrimary().getAlternateObservableMap().get(menuContext.getPageKey());
            PresetItemMatcher currentMatcher = matchers != null
                    ? (PresetItemMatcher) CollectionsKt.getOrNull(matchers, menuContext.getCount())
                    : null;
            ItemStack nonEmptyStack = resolveNonEmptyCachedPageSlot(feature, menuContext.getPageKey(), menuContext.getCount());

            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) composer2.consume(localDensity);
            float cellPx = ComposeUnits.densityToPx(density, ComposeUnits.dp(18.0F));
            Object cachedCloseRef = composer2.rememberedValue();
            if (cachedCloseRef == Composer.Companion.getEmpty()) {
                cachedCloseRef = new StorageOverlayHandlers.CloseSlotMenuRef(feature);
                composer2.updateRememberedValue(cachedCloseRef);
            }
            InventoryPresetsView.renderSectionAlt(
                    menuContext.getTimestamp(),
                    panelOriginOffset,
                    cellPx,
                    (Function0) cachedCloseRef,
                    ComposableLambdaKt.rememberComposableLambda(
                            -876703270,
                            true,
                            (Function3) (colScope, composer, number) -> StoragePageMenuComponents.composeSlotContextMenuBody(
                                    currentMatcher, menuContext, nonEmptyStack, feature,
                                    (ColumnScope) colScope, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    24576 | (112 & dirty)
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeSlotContextMenuPopup(
                    menuContext, panelOriginOffset, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static ItemStack resolveNonEmptyCachedPageSlot(StoragePresetsFeature feature, StoragePageKey pageKey, int slotIdx) {
        List stacks = (List) feature.getUiState().getObservableMap().get(pageKey);
        ItemStack stack = stacks != null ? (ItemStack) CollectionsKt.getOrNull(stacks, slotIdx) : null;
        return stack != null && !stack.isEmpty() ? stack : null;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderSortActionBadge(StorageSortAction sortAction, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(284244513);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(sortAction.ordinal()) ? 4 : 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            if (sortAction == StorageSortAction.NONE) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeSortActionBadge(
                            sortAction, idx, (Composer) composer, ((Number) number).intValue()
                    ));
                }
                return;
            }
            long badgeColor;
            if (sortAction == StorageSortAction.AUTO_SORT) {
                composer2.startReplaceGroup(-1718925778);
                badgeColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1718924786);
                badgeColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            Modifier badgeMod = ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, 0.0F, ComposeUnits.dp(2.0F), 0.0F, 11);
            badgeMod = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(badgeMod, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(2.0F))),
                    ComposeGraphics.colorWithAlpha(badgeColor, 0.14F),
                    null, 2
            );
            badgeMod = ComposeLayout.paddingHVDefault(badgeMod, ComposeUnits.dp(2.0F), 0.0F, 2);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, badgeMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    sortAction == StorageSortAction.AUTO_SORT ? "Auto" : "Stash",
                    null, badgeColor, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    StorageOverlayView.textStyleSecondary, composer2, 0, 12610560, 106490
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeSortActionBadge(
                    sortAction, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static void renderUnreadPagePlaceholder(StoragePageKey pageKey, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(447331106);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | dirtyBit(composer2, pageKey, idx, 8, 4, 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Modifier boxMod = ComposeGraphics.backgroundDefault(
                    ClipKt.clip(
                            ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(18.0F)),
                            StorageOverlayView.CORNER_SHAPE_SECONDARY
                    ),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F),
                    null, 2
            );
            Pair<String, StoragePageKey> inputKey = TuplesKt.to("unread", pageKey);
            boolean keyChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changedInstance(pageKey));
            Object cachedPressCb = composer2.rememberedValue();
            if (keyChanged || cachedPressCb == Composer.Companion.getEmpty()) {
                cachedPressCb = (Function1) rightObj -> StorageOverlayCallbacks.openStoragePageOnLeftClick(
                        StoragePresetsFeature.INSTANCE, pageKey, ((Boolean) rightObj).booleanValue()
                );
                composer2.updateRememberedValue(cachedPressCb);
            }
            Modifier clickMod = ComposeInteraction.pointerHoverIcon(
                    StorageOverlayView.transformModifierAlt(boxMod, inputKey, (Function1) cachedPressCb),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, clickMod);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Not read yet, click to open", null, ThemeColors.INSTANCE.onSurface(composer2, 6),
                    null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null,
                    StorageOverlayView.textStyleSecondary, composer2, 6, 12607488, 114682
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> StorageOverlayCallbacks.recomposeUnreadPlaceholder(
                    pageKey, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePageSettingsIconButton(StoragePresetsFeature feature, StoragePageKey pageKey, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean keyChanged = composer.changedInstance(pageKey);
            Object cachedAction = composer.rememberedValue();
            if (keyChanged || cachedAction == Composer.Companion.getEmpty()) {
                cachedAction = (Function0) () -> StorageOverlayCallbacks.openPageSettings(feature, pageKey);
                composer.updateRememberedValue(cachedAction);
            }
            NebulaUiPrimitives.renderSectionAlt(
                    "setting", "Page settings", (Function0) cachedAction, null,
                    !feature.isUiStateMapped(), false, false,
                    ComposeUnits.dp(20.0F), ComposeUnits.dp(12.0F),
                    composer, 113246262, 104
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static Unit composePageSettingsDialog(
            StoragePresetStore presetStore,
            StoragePageKey pageKey,
            StoragePresetsFeature feature,
            StorageSortAction sortAction,
            List pageStacks,
            Composer composer2,
            int idx
    ) {
        if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
            String title = presetStore.getText(pageKey);
            Object cachedClose = composer2.rememberedValue();
            if (cachedClose == Composer.Companion.getEmpty()) {
                cachedClose = (Function0) () -> {
                    feature.updateStateAux();
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(cachedClose);
            }
            CharSequence customName = (CharSequence) presetStore.getObservableMap().get(pageKey);
            String subtitle = customName == null || StringsKt.isBlank(customName) ? null : pageKey.getDisplayName();
            NebulaUiPrimitives.renderSection(
                    title,
                    (Function0) cachedClose,
                    null,
                    subtitle,
                    ComposeUnits.dp(400.0F),
                    false,
                    ComposableLambdaKt.rememberComposableLambda(
                            564833137,
                            true,
                            (Function3) (rowScope, composer, number) -> StorageToolbarLambdas.composePageSettingsDoneButton(
                                    feature, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    ComposableLambdaKt.rememberComposableLambda(
                            -60863270,
                            true,
                            (Function3) (colScope, composer, number) -> StoragePageCardSections.composePageSettingsBody(
                                    pageKey, sortAction, pageStacks, presetStore, feature,
                                    (ColumnScope) colScope, (Composer) composer, ((Number) number).intValue()
                            ),
                            composer2,
                            54
                    ),
                    composer2,
                    14180352,
                    36
            );
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
