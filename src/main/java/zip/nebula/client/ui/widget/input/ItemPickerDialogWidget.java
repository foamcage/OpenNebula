package zip.nebula.client.ui.widget.input;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.commissions.ForgeState;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.miningqol.forge.ForgeSlot;
import zip.nebula.client.feature.miningqol.forge.ForgeSlotState;
import zip.nebula.client.feature.miningqol.forge.ForgeStateStorage;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ForgeSetupSettingState;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.input.picker.ItemPickerGridUi;
import zip.nebula.client.ui.widget.surface.SettingRowContainer;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class ItemPickerDialogWidget {

    public static final float FACTOR = ComposeUnits.dp(36.0F);
    public static final float PRIMARY_FACTOR = ComposeUnits.dp(6.0F);
    public static final float SECONDARY_FACTOR = ComposeUnits.dp(280.0F);

    private ItemPickerDialogWidget() {
    }

    private static boolean hasAnyNonNullSlot(Iterable slots) {
        if (slots instanceof Collection collection && collection.isEmpty()) {
            return false;
        }
        for (Object item : slots) {
            if (item != null) {
                return true;
            }
        }
        return false;
    }

    private static String firstNonNullSlot(Iterable slots) {
        for (Object item : slots) {
            if (item != null) {
                return (String) item;
            }
        }
        return null;
    }

    public static ForgeSetup toggleSameForAllMode(ForgeSetup forgeSetup) {
        if (forgeSetup.isSameForAll()) {
            List slots;
            if (hasAnyNonNullSlot(forgeSetup.getSlots())) {
                slots = forgeSetup.getSlots();
            } else {
                List<String> filled = new ArrayList<>(7);
                for (int i = 0; i < 7; i++) {
                    filled.add(forgeSetup.getAll());
                }
                slots = filled;
            }
            return ForgeSetup.copyWithDefaults(forgeSetup, false, null, slots, 2, null);
        }
        String allValue = forgeSetup.getAll();
        if (allValue == null) {
            allValue = firstNonNullSlot(forgeSetup.getSlots());
        }
        return ForgeSetup.copyWithDefaults(forgeSetup, true, allValue, null, 4, null);
    }

    public static ForgeSetup updateSlotSelection(String itemId, int slotIndex, ForgeSetup forgeSetup) {
        if (forgeSetup.isSameForAll()) {
            return ForgeSetup.copyWithDefaults(forgeSetup, false, itemId, null, 5, null);
        }
        List mutableSlots = CollectionsKt.toMutableList(forgeSetup.getSlots());
        mutableSlots.set(slotIndex, itemId);
        return ForgeSetup.copyWithDefaults(forgeSetup, false, null, mutableSlots, 3, null);
    }

    private static double resolveForgeTimeMultiplier(ForgeState forgeState) {
        Double fetchedQuickForge = MiningStatsFetcher.INSTANCE.getScore();
        double reduction;
        if (fetchedQuickForge != null) {
            reduction = fetchedQuickForge;
        } else {
            Double storedQuickForge = forgeState != null ? forgeState.getQuickForge() : null;
            reduction = storedQuickForge != null ? storedQuickForge : 0.0;
        }
        return 1.0 - reduction;
    }

    private static ForgeSlotState resolveSlotState(ForgeState forgeState, int slotIndex) {
        if (forgeState == null) {
            return null;
        }
        List slots = forgeState.getSlots();
        if (slots == null) {
            return null;
        }
        ForgeSlot slot = (ForgeSlot) CollectionsKt.getOrNull(slots, slotIndex);
        return slot != null ? slot.getState() : null;
    }

    public static void renderSection(
        ForgeSetupSettingState forgeSetupSettingState,
        Modifier modifier,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(2109326763);
        int index = idx;
        if ((idx & 6) == 0) {
            boolean descChanged = (idx & 8) == 0
                ? composer2.changed(forgeSetupSettingState)
                : composer2.changedInstance(forgeSetupSettingState);
            index = idx | (descChanged ? 4 : 2);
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
            State setupState = forgeSetupSettingState.observeAsState(
                composer2, ForgeSetupSettingState.STABILITY_FLAGS | 14 & index
            );
            boolean settingChanged = (index & 14) == 4
                || ((index & 8) != 0 && composer2.changed(forgeSetupSettingState));
            Object cachedMutator = composer2.rememberedValue();
            if (settingChanged || cachedMutator == Composer.Companion.getEmpty()) {
                Function1 mutator = transform -> {
                    forgeSetupSettingState.updateValue(
                        ((Function1) transform).invoke(forgeSetupSettingState.getSetting().getValue())
                    );
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(mutator);
                cachedMutator = mutator;
            }
            Function1 applyTransform = (Function1) cachedMutator;

            ForgeState forgeState = ForgeStateStorage.INSTANCE.getForgeState();
            double timeMultiplier = resolveForgeTimeMultiplier(forgeState);
            ForgeSetup currentSetup = (ForgeSetup) setupState.getValue();
            boolean isSameForAll = currentSetup.isSameForAll();

            Object cachedActiveSlot = composer2.rememberedValue();
            if (cachedActiveSlot == Composer.Companion.getEmpty()) {
                cachedActiveSlot = ComposeStateUtils.mutableStateOf(null);
                composer2.updateRememberedValue(cachedActiveSlot);
            }
            MutableState activeSlotState = (MutableState) cachedActiveSlot;

            MutableInteractionSource groupHoverSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2, () -> InteractionSourceKt.MutableInteractionSource()
            );
            State groupHoveredState = HoverInteractionKt.collectIsHoveredAsState(groupHoverSource, composer2, 6);
            boolean groupHovered = (Boolean) groupHoveredState.getValue();
            Integer activeSlotIndex = (Integer) activeSlotState.getValue();

            long groupBgTarget;
            if (!isSameForAll) {
                composer2.startReplaceGroup(-161520682);
                composer2.endReplaceGroup();
                groupBgTarget = ComposeGraphics.colorTransparent();
            } else if (activeSlotIndex == null && !groupHovered) {
                composer2.startReplaceGroup(-161516226);
                groupBgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-161518115);
                groupBgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            }
            State groupBgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                groupBgTarget, null, null, null, composer2, 0, 14
            );

            long groupBorderTarget;
            if (!isSameForAll) {
                composer2.startReplaceGroup(-161512266);
                composer2.endReplaceGroup();
                groupBorderTarget = ComposeGraphics.colorTransparent();
            } else if (activeSlotIndex != null) {
                composer2.startReplaceGroup(-161510472);
                groupBorderTarget = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if (groupHovered) {
                composer2.startReplaceGroup(-161508291);
                groupBorderTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-161506670);
                groupBorderTarget = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State groupBorderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                groupBorderTarget, null, null, null, composer2, 0, 14
            );
            State dividerAlphaState = AnimateAsStateKt.animateFloatAsState(
                isSameForAll ? 1.0F : 0.0F, null, 0.0F, null, null, composer2, 0, 30
            );

            Modifier outerColMod = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            MeasurePolicy outerColPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerColPolicy, outerColMod);

            SettingRowContainer.renderSection(
                forgeSetupSettingState.getSetting().getName(),
                forgeSetupSettingState.getSetting().getDescription(),
                null,
                forgeSetupSettingState,
                EmptyOverlayContent.INSTANCE.getEmptyContentLambda(),
                composer2,
                24576 | ForgeSetupSettingState.STABILITY_FLAGS << 9 | 7168 & index << 9,
                4
            );

            Modifier contentRowMod = ComposeLayout.paddingLTRB(
                Modifier.Companion, ComposeUnits.dp(20.0F), 0.0F, ComposeUnits.dp(20.0F), ComposeUnits.dp(14.0F), 2
            );
            MeasurePolicy contentRowPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)), Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, contentRowPolicy, contentRowMod);

            Modifier slotsContainerMod = ComposeInteraction.hoverable(
                ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(Modifier.Companion, NebulaUiPrimitives.getCORNER_SHAPE()),
                        ComposeGraphics.colorUnbox((Color) groupBgColorState.getValue()),
                        null, 2
                    ),
                    ComposeUnits.dp(1.0F),
                    ComposeGraphics.colorUnbox((Color) groupBorderColorState.getValue()),
                    NebulaUiPrimitives.getCORNER_SHAPE()
                ),
                groupHoverSource, false, 2
            );
            MeasurePolicy slotsRowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, slotsRowPolicy, slotsContainerMod);

            Composer loopComposer = composer2;
            composer2.startReplaceGroup(-1196560515);
            for (int i = 0; i < 7; i++) {
                if (i > 0) {
                    loopComposer.startReplaceGroup(1561368947);
                    Modifier sepBoxMod = ComposeLayout.sizeWH(Modifier.Companion, PRIMARY_FACTOR, FACTOR);
                    MeasurePolicy sepBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
                    ComposeLayoutHelpers.beginLayoutNode(loopComposer, sepBoxPolicy, sepBoxMod);
                    Modifier barSizeMod = ComposeLayout.sizeWH(
                        Modifier.Companion, ComposeUnits.dp(1.0F), ComposeUnits.dp(16.0F)
                    );
                    boolean alphaChanged = loopComposer.changed(dividerAlphaState);
                    Object cachedLayerCb = loopComposer.rememberedValue();
                    if (alphaChanged || cachedLayerCb == Composer.Companion.getEmpty()) {
                        Function1 layerCb = layerScope -> {
                            ((GraphicsLayerScope) layerScope).setAlpha(
                                KotlinReflectBridge.unboxFloat(dividerAlphaState.getValue())
                            );
                            return Unit.INSTANCE;
                        };
                        loopComposer.updateRememberedValue(layerCb);
                        cachedLayerCb = layerCb;
                    }
                    BoxKt.Box(
                        ComposeGraphics.backgroundDefault(
                            GraphicsLayerModifierKt.graphicsLayer(barSizeMod, (Function1) cachedLayerCb),
                            ThemeColors.INSTANCE.divider(loopComposer, 6),
                            null, 2
                        ),
                        loopComposer, 0
                    );
                    loopComposer.endNode();
                    loopComposer.endReplaceGroup();
                } else {
                    loopComposer.startReplaceGroup(1561805241);
                    loopComposer.endReplaceGroup();
                }

                ForgeSetup liveSetup = (ForgeSetup) setupState.getValue();
                String slotItemId = isSameForAll ? liveSetup.getAll() : (String) liveSetup.getSlots().get(i);
                boolean isLocked = resolveSlotState(forgeState, i) == ForgeSlotState.UNAVAILABLE;
                Integer selectedIdx = (Integer) activeSlotState.getValue();
                boolean isSelected = selectedIdx != null && selectedIdx == i;
                boolean anyPopupOpen = selectedIdx != null;

                boolean idxChanged = loopComposer.changed(i);
                Object cachedOnSelect = loopComposer.rememberedValue();
                if (idxChanged || cachedOnSelect == Composer.Companion.getEmpty()) {
                    final int capturedSlot = i;
                    Function0 onSelect = () -> {
                        activeSlotState.setValue(capturedSlot);
                        return Unit.INSTANCE;
                    };
                    loopComposer.updateRememberedValue(onSelect);
                    cachedOnSelect = onSelect;
                }

                Object cachedOnDismiss = loopComposer.rememberedValue();
                if (cachedOnDismiss == Composer.Companion.getEmpty()) {
                    Function0 onDismiss = () -> {
                        activeSlotState.setValue(null);
                        return Unit.INSTANCE;
                    };
                    loopComposer.updateRememberedValue(onDismiss);
                    cachedOnDismiss = onDismiss;
                }

                boolean pickDepsChanged = loopComposer.changed(applyTransform) | loopComposer.changed(i);
                Object cachedOnPick = loopComposer.rememberedValue();
                if (pickDepsChanged || cachedOnPick == Composer.Companion.getEmpty()) {
                    final int capturedSlot = i;
                    Function1 onPick = str -> {
                        activeSlotState.setValue(null);
                        applyTransform.invoke(
                            (Function1) (setup -> updateSlotSelection((String) str, capturedSlot, (ForgeSetup) setup))
                        );
                        return Unit.INSTANCE;
                    };
                    loopComposer.updateRememberedValue(onPick);
                    cachedOnPick = onPick;
                }

                ItemPickerGridUi.renderSlotCell(
                    slotItemId, isLocked, isSameForAll, isSelected, anyPopupOpen,
                    timeMultiplier, (Function0) cachedOnSelect, (Function0) cachedOnDismiss,
                    (Function1) cachedOnPick, loopComposer, 12582912
                );
            }
            loopComposer.endReplaceGroup();
            composer2.endNode();

            MutableInteractionSource linkHoverSource = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2, () -> InteractionSourceKt.MutableInteractionSource()
            );
            State linkHoveredState = HoverInteractionKt.collectIsHoveredAsState(linkHoverSource, composer2, 6);
            Modifier linkBoxMod = ComposeInteraction.hoverable(Modifier.Companion, linkHoverSource, false, 2);
            ComposeLayoutHelpers.beginLayoutNode(
                composer2, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false), linkBoxMod
            );

            boolean mutatorChanged = composer2.changed(applyTransform);
            Object cachedToggleSame = composer2.rememberedValue();
            if (mutatorChanged || cachedToggleSame == Composer.Companion.getEmpty()) {
                Function0 toggleSameFn = () -> {
                    activeSlotState.setValue(null);
                    applyTransform.invoke((Function1) (setup -> toggleSameForAllMode((ForgeSetup) setup)));
                    return Unit.INSTANCE;
                };
                composer2.updateRememberedValue(toggleSameFn);
                cachedToggleSame = toggleSameFn;
            }
            NebulaUiPrimitives.renderSectionAlt(
                "link-2", "Same item in every slot", (Function0) cachedToggleSame,
                null, false, false, isSameForAll, ComposeUnits.dp(28.0F), ComposeUnits.dp(14.0F),
                composer2, 113246262, 56
            );
            if ((Boolean) linkHoveredState.getValue()) {
                composer2.startReplaceGroup(-2101485180);
                ItemPickerGridUi.renderHoverTooltip("Same item in every slot", composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-721507113);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSection(
                    forgeSetupSettingState, capturedMod, (Composer) composer,
                    RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static final class EmptyOverlayContent {

        public static final EmptyOverlayContent INSTANCE = new EmptyOverlayContent();
        public static Function2 emptyContentLambda = ComposableLambdaKt.composableLambdaInstance(
            230240245,
            false,
            (Function2) (composer, number) -> renderEmptyContent((Composer) composer, ((Number) number).intValue())
        );

        public Function2 getEmptyContentLambda() {
            return emptyContentLambda;
        }

        public static Unit renderEmptyContent(Composer composer, int idx) {
            if (!composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
