package zip.nebula.client.ui.screen.settings.module;

import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.foundation.gestures.ScrollExtensionsKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListItemInfo;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.ModuleFilterChipItem;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;
import zip.nebula.client.ui.screen.settings.ModuleSettingsBodyUi;
import zip.nebula.client.ui.screen.settings.ModuleSettingsView;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class ModuleSettingsChipComponents {

    private ModuleSettingsChipComponents() {
    }

    private static int dirtyModuleBit(Composer composer, ModuleBase moduleBase, int idx) {
        boolean changed = (idx & 8) == 0 ? composer.changed(moduleBase) : composer.changedInstance(moduleBase);
        return changed ? 4 : 2;
    }

    private static boolean readBoolState(State state) {
        return (Boolean) state.getValue();
    }

    private static long readColorState(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static float readDpState(State state) {
        return ComposeUnits.dpUnbox((Dp) state.getValue());
    }

    private static ModuleSettingsBodyUi.SuspendContinuation unwrapContinuation(Continuation continuation) {
        if (continuation instanceof ModuleSettingsBodyUi.SuspendContinuation existing
                && (existing.secondaryCount & Integer.MIN_VALUE) != 0) {
            existing.secondaryCount -= Integer.MIN_VALUE;
            return existing;
        }
        return new ModuleSettingsBodyUi.SuspendContinuation(continuation);
    }

    private static LazyListItemInfo findVisibleItemByIndex(LazyListState lazyListState, int targetIdx) {
        for (Object item : lazyListState.getLayoutInfo().getVisibleItemsInfo()) {
            LazyListItemInfo info = (LazyListItemInfo) item;
            if (info.getIndex() == targetIdx) {
                return info;
            }
        }
        return null;
    }

    private static float computeChipScrollDelta(LazyListItemInfo itemInfo, int viewportWidth, float marginPx) {
        if ((float) itemInfo.getOffset() < marginPx) {
            return (float) itemInfo.getOffset() - marginPx;
        }
        float itemEnd = (float) (itemInfo.getOffset() + itemInfo.getSize());
        if (itemEnd > (float) viewportWidth - marginPx) {
            return (float) (itemInfo.getOffset() + itemInfo.getSize() - viewportWidth) + marginPx;
        }
        return 0.0F;
    }

    public static void updateSelectedCategoryFromScroll(
            LazyListState lazyListState, List items, ModuleNavigationState navState
    ) {
        LazyListItemInfo centeredInfo = null;
        for (Object item : lazyListState.getLayoutInfo().getVisibleItemsInfo()) {
            LazyListItemInfo info = (LazyListItemInfo) item;
            if (info.getOffset() + info.getSize() / 2 >= 0) {
                centeredInfo = info;
                break;
            }
        }
        if (centeredInfo == null) {
            return;
        }
        ModuleFilterChipItem chipItem =
                (ModuleFilterChipItem) CollectionsKt.getOrNull(items, centeredInfo.getIndex());
        if (chipItem != null) {
            navState.setSelectedCategory(chipItem.getLabel());
        }
    }

    @Composable
    public static void renderLazyChipSlot(
            List items, ModuleBase currentModule, Function1 onSelect, MutableState highlightedState,
            LazyItemScope lazyItemScope, int idx, Composer composer, int changed
    ) {
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer.changed(idx) ? 32 : 16;
        }
        if (composer.shouldExecute((index & 147) != 146, index & 1)) {
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventStart(
                        802480018, index, -1,
                        "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)"
                );
            }
            int slotBits = 14 & index;
            ModuleFilterChipItem chipItem = (ModuleFilterChipItem) items.get(idx);
            composer.startReplaceGroup(-1114493301);
            switch (chipItem) {
                case ModuleFilterChipItem.ModuleChip chip -> {
                    composer.startReplaceGroup(933881548);
                    ModuleBase mod = chip.getModule();
                    boolean isSelected = mod == currentModule;
                    boolean isHighlighted = Objects.equals(
                            ModuleSettingsBodyUi.resolveTextPrimary(highlightedState), chip.getLabel()
                    );
                    boolean clickChanged = composer.changed(onSelect)
                            | (((slotBits & 112 ^ 48) > 32 && composer.changedInstance(chipItem))
                                    || (slotBits & 48) == 32);
                    Object rememberedClick = ComposeStateUtils.remember(
                            composer, clickChanged,
                            () -> new ModuleSettingsBodyUi.SecondaryActionEntry(onSelect, chipItem)
                    );
                    ModuleSettingsBodyUi.renderSectionPrimaryAlt(
                            mod, isSelected, isHighlighted, (Function0) rememberedClick,
                            composer, ModuleBase.STABILITY_FLAGS
                    );
                    composer.endReplaceGroup();
                }
                case ModuleFilterChipItem.CategorySeparator ignored -> {
                    composer.startReplaceGroup(933891845);
                    ModuleSettingsBodyUi.renderSectionPrimary(composer, 0);
                    composer.endReplaceGroup();
                }
                case null, default -> {
                    composer.startReplaceGroup(933879928);
                    composer.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
            }
            composer.endReplaceGroup();
            if (ComposerKt.isTraceInProgress()) {
                ComposerKt.traceEventEnd();
            }
        } else {
            composer.skipToGroupEnd();
        }
    }

    public static Object scrollChipIntoViewport(
            LazyListState lazyListState, int idx, float floatVal, Continuation continuation
    ) {
        ModuleSettingsBodyUi.SuspendContinuation state = unwrapContinuation(continuation);
        Object result = state.result;
        Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        switch (state.secondaryCount) {
            case 0 -> {
                ResultKt.throwOnFailure(result);
                LazyListItemInfo visibleInfo = findVisibleItemByIndex(lazyListState, idx);
                if (visibleInfo == null) {
                    int scrollIdx = RangesKt.coerceAtLeast(idx - 1, 0);
                    state.payload = SpillingKt.nullOutSpilledVariable(lazyListState);
                    state.primaryPayload = SpillingKt.nullOutSpilledVariable(null);
                    state.count = idx;
                    state.factor = floatVal;
                    state.secondaryCount = 1;
                    Object scrolled = ComposeUiReflectBridge.LazyListState_animateScrollToItem$default(
                            lazyListState, scrollIdx, 0, state, 2, null
                    );
                    if (scrolled == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    return Unit.INSTANCE;
                }
                long rawViewport = ComposeUiReflectBridge.LazyListLayoutInfo_getViewportSize_YbymL2g(
                        lazyListState.getLayoutInfo()
                );
                int viewportWidth = (int) (rawViewport >> 32);
                float scrollDelta = computeChipScrollDelta(visibleInfo, viewportWidth, floatVal);
                if (scrollDelta == 0.0F) {
                    return Unit.INSTANCE;
                }
                AnimationSpec spec = ComposeInteraction.tween(320, 0, ModuleSettingsView.getEASING_CURVE(), 2);
                state.payload = SpillingKt.nullOutSpilledVariable(lazyListState);
                state.primaryPayload = SpillingKt.nullOutSpilledVariable(visibleInfo);
                state.count = idx;
                state.factor = floatVal;
                state.primaryCount = viewportWidth;
                state.primaryFactor = scrollDelta;
                state.secondaryCount = 2;
                if (ScrollExtensionsKt.animateScrollBy(lazyListState, scrollDelta, spec, state) == coroutineSuspended) {
                    return coroutineSuspended;
                }
            }
            case 1 -> {
                ResultKt.throwOnFailure(result);
                return Unit.INSTANCE;
            }
            case 2 -> ResultKt.throwOnFailure(result);
            default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderBackButton(
            Function0 action, Modifier modifier, Composer composer2, int idx, int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(456349070);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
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
            Object rememberedInteraction = composer2.rememberedValue();
            if (rememberedInteraction == Composer.Companion.getEmpty()) {
                rememberedInteraction = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(rememberedInteraction);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedInteraction;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);

            long bgTarget;
            if (readBoolState(hoveredState)) {
                composer2.startReplaceGroup(464802113);
                bgTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(464803097);
                composer2.endReplaceGroup();
                bgTarget = ComposeGraphics.colorTransparent();
            }
            State bgColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    bgTarget, null, null, null, composer2, 0, 14
            );

            long iconTarget;
            if (readBoolState(hoveredState)) {
                composer2.startReplaceGroup(464806139);
                iconTarget = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(464807131);
                iconTarget = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            State iconColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    iconTarget, null, null, null, composer2, 0, 14
            );

            State hoverAnimState = AnimateAsStateKt.animateFloatAsState(
                    readBoolState(hoveredState) ? 1.0F : 0.0F,
                    ComposeUiReflectBridge.AnimationSpecKt_spring$default(0.0F, 400.0F, null, 5, null),
                    0.0F, null, null, composer2, 48, 28
            );
            Modifier btnClip = ClipKt.clip(
                    ComposeLayout.size(modifier, ComposeUnits.dp(36.0F)),
                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
            );
            Modifier btnMod = ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                            ComposeGraphics.backgroundDefault(btnClip, readColorState(bgColorState), null, 2),
                            interactionSource, null, false, null, null, action, 28
                    ),
                    PointerIcon.Companion.getHand(), false, 2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, btnMod);

            Painter gridIcon = ComposeImageResources.rememberIconPainter("layout-grid", composer2, 6);
            boolean animChanged = composer2.changed(hoverAnimState);
            Object rememberedGridLayer = composer2.rememberedValue();
            if (animChanged || rememberedGridLayer == Composer.Companion.getEmpty()) {
                rememberedGridLayer = (Function1) (layer -> ModuleSettingsBodyUi.resolveStateHolderPrimary(
                        hoverAnimState, (GraphicsLayerScope) layer
                ));
                composer2.updateRememberedValue(rememberedGridLayer);
            }
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    gridIcon, null,
                    GraphicsLayerModifierKt.graphicsLayer(
                            ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(16.0F)),
                            (Function1) rememberedGridLayer
                    ),
                    readColorState(iconColorState), composer2, 48 | Painter.$stable, 0
            );

            Painter chevronIcon = ComposeImageResources.rememberIconPainter("chevron-left", composer2, 6);
            Object rememberedChevronLayer = composer2.rememberedValue();
            if (animChanged || rememberedChevronLayer == Composer.Companion.getEmpty()) {
                rememberedChevronLayer = (Function1) (layer -> ModuleSettingsBodyUi.resolveStateHolder(
                        hoverAnimState, (GraphicsLayerScope) layer
                ));
                composer2.updateRememberedValue(rememberedChevronLayer);
            }
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    chevronIcon, "Back to all modules",
                    GraphicsLayerModifierKt.graphicsLayer(
                            ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(16.0F)),
                            (Function1) rememberedChevronLayer
                    ),
                    readColorState(iconColorState), composer2, 48 | Painter.$stable, 0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier cMod = modifier;
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsBodyUi.renderContent(
                            action, cMod, idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderCategorySeparator(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1045793299);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier sepMod = ClipKt.clip(
                    ComposeLayout.height(
                            ComposeLayout.width(
                                    ComposeLayout.paddingHVDefault(Modifier.Companion, ComposeUnits.dp(8.0F), 0.0F, 2),
                                    ComposeUnits.dp(2.0F)
                            ),
                            ComposeUnits.dp(36.0F)
                    ),
                    RoundedCornerShapeKt.getCircleShape()
            );
            BoxKt.Box(
                    ComposeGraphics.backgroundDefault(
                            sepMod, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.35F),
                            null, 2
                    ),
                    composer2, 0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsBodyUi.renderContent(
                            idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }

    @Composable
    public static void renderModuleChip(
            ModuleBase moduleBase, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx
    ) {
        composer2 = composer2.startRestartGroup(581825622);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyModuleBit(composer2, moduleBase, idx);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            MutableInteractionSource interactionSource = (MutableInteractionSource) ComposeStateUtils.remember(
                    composer2, InteractionSourceKt::MutableInteractionSource
            );
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            boolean hasSettings = !moduleBase.getConfigManager().getCategories().isEmpty();
            long accent = ModuleSettingsView.resolveTimestampForModuleBase(
                    moduleBase, composer2, ModuleBase.STABILITY_FLAGS | (14 & index)
            );

            long borderTarget;
            if (flag || flag2) {
                composer2.startReplaceGroup(788691336);
                composer2.endReplaceGroup();
                borderTarget = ComposeGraphics.colorWithAlpha(accent, 0.6F);
            } else if (readBoolState(hoveredState)) {
                composer2.startReplaceGroup(788692968);
                composer2.endReplaceGroup();
                borderTarget = ComposeGraphics.colorWithAlpha(accent, 0.4F);
            } else {
                composer2.startReplaceGroup(788694589);
                borderTarget = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State borderState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    borderTarget, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12
            );

            long tintTarget;
            if (flag || flag2) {
                composer2.startReplaceGroup(788701001);
                composer2.endReplaceGroup();
                tintTarget = ComposeGraphics.colorWithAlpha(accent, 0.08F);
            } else if (readBoolState(hoveredState)) {
                composer2.startReplaceGroup(788703081);
                tintTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.02F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(788704545);
                composer2.endReplaceGroup();
                tintTarget = ComposeGraphics.colorTransparent();
            }
            State tintState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    tintTarget, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12
            );

            State liftState = AnimateAsStateKt.animateFloatAsState(
                    readBoolState(hoveredState) && !flag ? 1.0F : 0.0F,
                    ComposeUiReflectBridge.AnimationSpecKt_spring$default(0.0F, 400.0F, null, 5, null),
                    0.0F, null, null, composer2, 48, 28
            );
            State pillHeightState = ComposeUiReflectBridge.AnimateAsStateKt_animateDpAsState_AjpBEmI(
                    ComposeUnits.dp(flag ? 22.0F : 0.0F),
                    ComposeUiReflectBridge.AnimationSpecKt_spring$default(0.7F, 400.0F, null, 4, null),
                    null, null, composer2, 48, 12
            );

            long gearTarget;
            if (flag) {
                composer2.startReplaceGroup(788721084);
                composer2.endReplaceGroup();
                gearTarget = accent;
            } else {
                composer2.startReplaceGroup(788722313);
                gearTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.35F);
                composer2.endReplaceGroup();
            }
            State gearColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    gearTarget, null, null, null, composer2, 0, 14
            );

            long catTarget;
            if (flag) {
                composer2.startReplaceGroup(788725545);
                composer2.endReplaceGroup();
                catTarget = ComposeGraphics.colorWithAlpha(accent, 0.85F);
            } else {
                composer2.startReplaceGroup(788727176);
                catTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                composer2.endReplaceGroup();
            }
            State catColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    catTarget, null, null, null, composer2, 0, 14
            );

            boolean liftChanged = composer2.changed(liftState);
            Object rememberedLiftLayer = composer2.rememberedValue();
            if (liftChanged || rememberedLiftLayer == Composer.Companion.getEmpty()) {
                rememberedLiftLayer = (Function1) (layer -> ModuleSettingsBodyUi.resolveStateHolderSecondary(
                        liftState, (GraphicsLayerScope) layer
                ));
                composer2.updateRememberedValue(rememberedLiftLayer);
            }
            Modifier sizedClip = ClipKt.clip(
                    ComposeLayout.sizeWH(
                            GraphicsLayerModifierKt.graphicsLayer(Modifier.Companion, (Function1) rememberedLiftLayer),
                            ModuleSettingsBodyUi.FACTOR, ModuleSettingsBodyUi.PRIMARY_FACTOR
                    ),
                    ModuleSettingsBodyUi.CORNER_SHAPE
            );
            Modifier chipBg = ComposeGraphics.backgroundDefault(
                    ComposeGraphics.backgroundDefault(
                            sizedClip,
                            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.5F),
                            null, 2
                    ),
                    readColorState(tintState), null, 2
            );
            Modifier chipMod = ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                            ComposeGraphics.border(
                                    chipBg, ComposeUnits.dp(1.0F), readColorState(borderState),
                                    ModuleSettingsBodyUi.CORNER_SHAPE
                            ),
                            interactionSource, null, false, null, null, action, 28
                    ),
                    PointerIcon.Companion.getHand(), false, 2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, chipMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            Modifier pillMod = ClipKt.clip(
                    ComposeLayout.height(
                            ComposeLayout.width(
                                    ComposeLayout.paddingLTRB(
                                            boxScope.align(Modifier.Companion, Alignment.Companion.getCenterStart()),
                                            ComposeUnits.dp(5.0F), 0.0F, 0.0F, 0.0F, 14
                                    ),
                                    ComposeUnits.dp(3.0F)
                            ),
                            readDpState(pillHeightState)
                    ),
                    RoundedCornerShapeKt.getCircleShape()
            );
            BoxKt.Box(ComposeGraphics.backgroundDefault(pillMod, accent, null, 2), composer2, 0);

            Modifier innerRowMod = ComposeLayout.paddingLTRB(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(14.0F), 0.0F, ComposeUnits.dp(12.0F), 0.0F, 10
            );
            Horizontal rowSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(10.0F));
            MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    rowSpacing, Alignment.Companion.getCenterVertically(), composer2, 54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, rowPolicy, innerRowMod);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            ModuleSettingsView.renderSection(
                    moduleBase, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(18.0F)), accent,
                    composer2, 48 | ModuleBase.STABILITY_FLAGS | (14 & index), 0
            );
            MeasurePolicy textColPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(
                    composer2, textColPolicy, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2)
            );
            MeasurePolicy titleRowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getCenterVertically(), composer2, 48
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, titleRowPolicy, Modifier.Companion);
            RowScope titleRowScope = RowScopeInstance.INSTANCE;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    moduleBase.getModuleName(),
                    ComposeLayout.rowWeight(titleRowScope, Modifier.Companion, 1.0F, false, 2),
                    ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(13),
                    null, null, null, 0L, null, null, TextUnitKt.getSp(18),
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576, 25008, 108520
            );
            if (hasSettings) {
                composer2.startReplaceGroup(-198576854);
                Painter gear = ComposeImageResources.rememberIconPainter("setting", composer2, 6);
                Modifier gearMod = ComposeLayout.size(
                        ComposeLayout.paddingLTRB(Modifier.Companion, ComposeUnits.dp(6.0F), 0.0F, 0.0F, 0.0F, 14),
                        ComposeUnits.dp(11.0F)
                );
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                        gear, null, gearMod, readColorState(gearColorState), composer2, 432 | Painter.$stable, 0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-198218680);
                composer2.endReplaceGroup();
            }
            composer2.endNode();

            String upperCat = moduleBase.getCategoryName().toUpperCase(Locale.ROOT);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    upperCat, null, readColorState(catColorState), null, TextUnitKt.getSp(9),
                    null, null, null, TextUnitKt.getSp(0.8), null, null, TextUnitKt.getSp(12),
                    ComposeGraphics.textOverflowEllipsis(), false, 1, 0, null,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 100687872, 25008, 108266
            );
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                    (composer, number) -> ModuleSettingsBodyUi.renderContent(
                            moduleBase, flag, flag2, action, idx, (Composer) composer, ((Number) number).intValue()
                    )
            );
        }
    }
}
