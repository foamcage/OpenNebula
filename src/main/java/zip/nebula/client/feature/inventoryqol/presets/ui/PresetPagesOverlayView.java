package zip.nebula.client.feature.inventoryqol.presets.ui;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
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
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalKt;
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
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.DensityKt;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.wardrobe.WardrobeSlot;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.inventoryqol.custom.RecacheButtonWidget;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeCacheModel;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeSlotStatus;
public final class PresetPagesOverlayView {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final RoundedCornerShape CORNER_SHAPE_PRIMARY;

    public static final TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(8), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(10), null, null, null, 0, 0, null, 16646141, null);

    public static final TextStyle textStylePrimary = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(7), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(9), null, null, null, 0, 0, null, 16646141, null);

    public static final TextStyle textStyleSecondary = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(6), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(8), null, null, null, 0, 0, null, 16646141, null);

    public static final TextStyle textStyleFallback = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getMONO_STYLE(), 0L, TextUnitKt.getSp(5.5), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(7), null, null, null, 0, 0, null, 16646141, null);

    @Composable
    @ComposableInferredTarget(scheme = "[0[0]]")
    static final void renderSection(Function2 block, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(2106979316);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changedInstance(block) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object entry = primaryComposer.consume(localDensity);
            Density density = (Density) entry;
            CompositionLocalKt.CompositionLocalProvider(CompositionLocalsKt.getLocalDensity().provides(DensityKt.Density(density.getDensity() * 0.5F, density.getFontScale())), block, primaryComposer, ProvidedValue.$stable | 112 & index << 3);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContent(block, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer composer, int changed) {
        PresetPagesOverlayViewSections.renderSectionAlt(abstractPresetOverlayFeature, composer, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(AbstractPresetOverlayFeature abstractPresetOverlayFeature, List list, List primaryList, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1557726808);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(abstractPresetOverlayFeature) : primaryComposer.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? primaryComposer.changed(list) : primaryComposer.changedInstance(list)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= ((changed & 512) == 0 ? primaryComposer.changed(primaryList) : primaryComposer.changedInstance(primaryList)) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 147) != 146, index & 1)) {
            LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, primaryComposer, 0, 3);
            final Composer scopeComposer = primaryComposer;
            Object remembered = ComposeStateUtils.remember(primaryComposer, () -> EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, scopeComposer));
            CoroutineScope scope = (CoroutineScope) remembered;
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Collection collection = (Collection) primaryComposer.consume(localDensity);
            Density density = (Density) collection;
            Iterable iterable = list;
            collection = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                WardrobeSlot wardrobeSlot = (WardrobeSlot) item;
                collection.add(wardrobeSlot.getSlotNumber());
            }
            remembered = CollectionsKt.plus((List) collection, !list.isEmpty() && !primaryList.isEmpty() ? CollectionsKt.listOf(Integer.valueOf(-1)) : CollectionsKt.emptyList());
            Iterable primaryIterable = primaryList;
            Collection primaryCollection = (Collection) remembered;
            collection = new ArrayList(CollectionsKt.collectionSizeOrDefault(primaryIterable, 10));
            for (Object entry : primaryIterable) {
                WardrobeSlot primaryWardrobeSlot = (WardrobeSlot) entry;
                collection.add(primaryWardrobeSlot.getSlotNumber());
            }
            List secondaryList = CollectionsKt.plus(primaryCollection, (List) collection);
            Iterable secondaryIterable = CollectionsKt.plus(list, primaryList);
            int count = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(secondaryIterable, 10)), 16);
            Map map = new LinkedHashMap(count);
            for (Object primaryEntry : secondaryIterable) {
                WardrobeSlot secondaryWardrobeSlot = (WardrobeSlot) primaryEntry;
                map.put(secondaryWardrobeSlot.getSlotNumber(), primaryEntry);
            }
            boolean scrollEffectChanged = primaryComposer.changedInstance(secondaryList) | primaryComposer.changedInstance(map) | primaryComposer.changed(lazyListState);
            Function2 scrollEffect = ComposeStateUtils.remember(primaryComposer, scrollEffectChanged,
                    () -> new PresetPagesOverlayView.ItemsTask(secondaryList, lazyListState, map, null));
            EffectsKt.LaunchedEffect(abstractPresetOverlayFeature.getVisiblePageCount(), scrollEffect, primaryComposer, 0);
            Modifier rowContainerModifier = ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(88.0F));
            boolean pointerChanged = primaryComposer.changed(density) | primaryComposer.changedInstance(scope) | primaryComposer.changed(lazyListState);
            PointerInputEventHandler scrollHandler = ComposeStateUtils.remember(primaryComposer, pointerChanged,
                    () -> new DensityHolder(density, scope, lazyListState));
            Modifier modifier = SuspendingPointerInputFilterKt.pointerInput(rowContainerModifier, Unit.INSTANCE, scrollHandler);
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, modifier);
            PaddingValues contentPadding = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4$default(0.0F, ComposeUnits.dp(1.0F), 0.0F, 0.0F, 13, null);
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp(3.0F));
            boolean rowContentChanged = primaryComposer.changedInstance(secondaryList) | primaryComposer.changedInstance(map) | ((index & 14) == 4 || (index & 8) != 0 && primaryComposer.changedInstance(abstractPresetOverlayFeature));
            Function1 rowContent = ComposeStateUtils.remember(primaryComposer, rowContentChanged,
                    () -> (Function1) lazyListScope -> PresetPagesOverlayView.onItems(secondaryList, map, abstractPresetOverlayFeature, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope));
            LazyDslKt.LazyRow(null, lazyListState, contentPadding, false, horizontal, null, null, false, null, null, rowContent, primaryComposer, 12607872, 0, 873);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContent(abstractPresetOverlayFeature, list, primaryList, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final boolean matchesAbstractPresetOverlayFeature(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, String label) {
        if (StringsKt.isBlank(label)) {
            return true;
        } else {
            String text = StringsKt.trim(label).toString();
            if (!StringsKt.contains(abstractPresetOverlayFeature.resolveSlotDisplayName(wardrobeSlot), text, true)) {
                Iterable armorItems = wardrobeSlot.getArmorItems();
                boolean enabled;
                if (armorItems instanceof Collection && ((Collection) armorItems).isEmpty()) {
                    enabled = false;
                } else {
                    enabled = false;
                    for (Object entry : armorItems) {
                        ItemStack stack = (ItemStack) entry;
                        if (!stack.isEmpty() && StringsKt.contains(stack.getHoverName().getString(), text, true)) {
                            enabled = true;
                            break;
                        }
                    }
                }
                if (!enabled) {
                    return false;
                }
            }
            return true;
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer primaryComposer, int primaryChanged) {
        primaryComposer = primaryComposer.startRestartGroup(475929536);
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (((primaryChanged & 8) == 0 ? primaryComposer.changed(abstractPresetOverlayFeature) : primaryComposer.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if ((primaryChanged & 48) == 0) {
            index |= primaryComposer.changed(changed) ? 32 : 16;
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            boolean isEditModeActive = abstractPresetOverlayFeature.isEditModeActive();
            WardrobeCacheModel cachedPages = abstractPresetOverlayFeature.getCachedPages();
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Modifier sizeDp = ComposeLayout.height(modifier, ComposeUnits.dp(16.0F));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, primaryComposer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, sizeDp);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String searchQuery = abstractPresetOverlayFeature.getSearchQuery();
            if (searchQuery == null) {
                primaryComposer.startReplaceGroup(-501225463);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-501225462);
                final java.lang.String label = searchQuery;
                renderSection(ComposableLambdaKt.rememberComposableLambda(-2059127455, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentExtra(label, abstractPresetOverlayFeature, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 6);
                modifier = Modifier.Companion;
                SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp(3.0F)), primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            }
            searchQuery = abstractPresetOverlayFeature.getOverlayTitle();
            long color = ThemeColors.INSTANCE.onBackground(primaryComposer, 6);
            TextStyle primaryTextStyle = textStyle;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(searchQuery, null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, primaryTextStyle, primaryComposer, 0, 12607488, 114682);
            modifier = Modifier.Companion;
            byte primarySizeDp = 0;
            SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp(5.0F)), primaryComposer, 6);
            searchQuery = isEditModeActive ? "Page " + abstractPresetOverlayFeature.getActiveSlotIndex() + " of " + cachedPages.getCountState() : (abstractPresetOverlayFeature.isScanningPages() && cachedPages.getCountState() > 0 ? "Reading pages " + cachedPages.getStateList().size() + "/" + cachedPages.getCountState() : (changed == 1 ? "1 set" : changed + " sets"));
            color = ThemeColors.INSTANCE.onSurface(primaryComposer, 6);
            primaryTextStyle = textStyleSecondary;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(searchQuery, null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, primaryTextStyle, primaryComposer, 0, 12610560, 106490);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), primaryComposer, 0);
            if (isEditModeActive) {
                primaryComposer.startReplaceGroup(-708881398);
                renderSectionSecondary(abstractPresetOverlayFeature, primaryComposer, AbstractPresetOverlayFeature.COUNT | 14 & index);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-708880499);
                renderSectionPrimary(abstractPresetOverlayFeature, primaryComposer, AbstractPresetOverlayFeature.COUNT | 14 & index);
                primaryComposer.endReplaceGroup();
            }
            modifier = Modifier.Companion;
            primarySizeDp = 4;
            SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) primarySizeDp)), primaryComposer, 6);
            if (!isEditModeActive) {
                primaryComposer.startReplaceGroup(-500381952);
                renderSection(ComposableLambdaKt.rememberComposableLambda(1961232931, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContent(abstractPresetOverlayFeature, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 6);
                modifier = Modifier.Companion;
                primarySizeDp = 3;
                SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) primarySizeDp)), primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-500253178);
                primaryComposer.endReplaceGroup();
            }
            renderSection(ComposableLambdaKt.rememberComposableLambda(1869082037, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentSecondary(isEditModeActive, abstractPresetOverlayFeature, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 6);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContent(abstractPresetOverlayFeature, changed, primaryChanged, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-96407386);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(abstractPresetOverlayFeature) : primaryComposer.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            boolean enabled = false;
            Object remembered = ComposeStateUtils.remember(primaryComposer, () -> new FocusRequester());
            FocusRequester focusRequester = (FocusRequester) remembered;
            remembered = abstractPresetOverlayFeature.getTotalSlotCount();
            enabled = (index & 14) == 4 || (index & 8) != 0 && primaryComposer.changedInstance(abstractPresetOverlayFeature);
            Object primaryRemembered = ComposeStateUtils.remember(primaryComposer, enabled, () -> new PresetPagesOverlayView.AbstractPresetOverlayFeatureTask(abstractPresetOverlayFeature, focusRequester, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) primaryRemembered, primaryComposer, 0);
            renderSection(ComposableLambdaKt.rememberComposableLambda(-342193107, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentEntry(abstractPresetOverlayFeature, focusRequester, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 6);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentSecondaryAlt(abstractPresetOverlayFeature, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondary(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(1282427709);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(abstractPresetOverlayFeature) : primaryComposer.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            int countState = abstractPresetOverlayFeature.getCachedPages().getCountState();
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp(2.0F));
            byte sizeDp = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, primaryComposer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, Companion);
            Composer secondaryComposer = primaryComposer;
            primaryComposer.startReplaceGroup(679629860);
            int count = 1;
            for (; count <= countState; count++) {
                    boolean enabled = count == abstractPresetOverlayFeature.getActiveSlotIndex();
                    boolean matched = !enabled && !abstractPresetOverlayFeature.isBindingKeyActive();
                    MutableInteractionSource interactionSource = ComposeStateUtils.remember(secondaryComposer, InteractionSourceKt::MutableInteractionSource);
                    androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(interactionSource, secondaryComposer, 6);
                    long colorValue;
                    if (enabled) {
                        secondaryComposer.startReplaceGroup(679641067);
                        long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(secondaryComposer, 6), 0.2F);
                        secondaryComposer.endReplaceGroup();
                        colorValue = color;
                    } else if (matchesSnakeMessage(state) && matched) {
                        secondaryComposer.startReplaceGroup(679643659);
                        long primaryColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(secondaryComposer, 6), 0.1F);
                        secondaryComposer.endReplaceGroup();
                        colorValue = primaryColor;
                    } else {
                        secondaryComposer.startReplaceGroup(679645804);
                        long secondaryColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(secondaryComposer, 6), 0.05F);
                        secondaryComposer.endReplaceGroup();
                        colorValue = secondaryColor;
                    }
                    androidx.compose.runtime.State animatedColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(colorValue, ComposeInteraction.tween(120, 0, null, 6), null, null, secondaryComposer, 48, 12);
                    Modifier pageChipBase = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)), CORNER_SHAPE_PRIMARY), computeTimestamp(animatedColorState), null, 2);
                    float dpSize = ComposeUnits.dp(0.5F);
                    long primaryColorValue;
                    if (enabled) {
                        secondaryComposer.startReplaceGroup(679653062);
                        long activeColor = ThemeColors.INSTANCE.primary(secondaryComposer, 6);
                        secondaryComposer.endReplaceGroup();
                        primaryColorValue = activeColor;
                    } else {
                        secondaryComposer.startReplaceGroup(679654048);
                        long currentColor = ThemeColors.INSTANCE.divider(secondaryComposer, 6);
                        secondaryComposer.endReplaceGroup();
                        primaryColorValue = currentColor;
                    }
                    Modifier pageChipBordered = ComposeGraphics.border(pageChipBase, dpSize, primaryColorValue, CORNER_SHAPE_PRIMARY);
                    boolean clickChanged = ((index & 14) == 4 || (index & 8) != 0 && primaryComposer.changedInstance(abstractPresetOverlayFeature)) | primaryComposer.changed(count);
                    final int capturedSlot = count;
                    Function0 onSlotClick = ComposeStateUtils.remember(secondaryComposer, clickChanged,
                            () -> (Function0) () -> PresetPagesOverlayView.onAbstractPresetOverlayFeatureAlt(abstractPresetOverlayFeature, capturedSlot));
                    Modifier modifier = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(pageChipBordered, interactionSource, null, matched, null, null, onSlotClick, 24), matched ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
                    MeasurePolicy boxMeasurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
                    ComposeLayoutHelpers.beginLayoutNode(secondaryComposer, boxMeasurePolicy, modifier);
                    String label = String.valueOf(count);
                    long secondaryColorValue;
                    if (enabled) {
                        secondaryComposer.startReplaceGroup(-1338690210);
                        long targetColor = ThemeColors.INSTANCE.primary(secondaryComposer, 6);
                        secondaryComposer.endReplaceGroup();
                        secondaryColorValue = targetColor;
                    } else {
                        secondaryComposer.startReplaceGroup(-1338689218);
                        long innerColor = ThemeColors.INSTANCE.onSurface(secondaryComposer, 6);
                        secondaryComposer.endReplaceGroup();
                        secondaryColorValue = innerColor;
                    }
                    long activeColorValue = secondaryColorValue;
                    TextStyle primaryTextStyle = textStyleSecondary;
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, activeColorValue, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, primaryTextStyle, secondaryComposer, 0, 12607488, 114682);
                    secondaryComposer.endNode();
                                }
            secondaryComposer.endReplaceGroup();
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentFallback(abstractPresetOverlayFeature, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionFallback(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-917376940);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(abstractPresetOverlayFeature) : primaryComposer.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            String label = !StringsKt.isBlank(abstractPresetOverlayFeature.getSlotNameDraft()) ? "No sets match \"" + StringsKt.trim(abstractPresetOverlayFeature.getSlotNameDraft()).toString() + "\"." : (abstractPresetOverlayFeature.isScanningPages() ? "Reading your sets..." : abstractPresetOverlayFeature.getEmptyOverlayMessage());
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Modifier sizeDp = ComposeLayout.height(modifier, ComposeUnits.dp(87.0F));
            Alignment center = Alignment.Companion.getCenter();
            boolean enabled = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, enabled);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, sizeDp);
            long color = ThemeColors.INSTANCE.onSurface(primaryComposer, 6);
            TextStyle primaryTextStyle = textStyleSecondary;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 2, 0, null, primaryTextStyle, primaryComposer, 0, 12607488, 114682);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentExtraAlt(abstractPresetOverlayFeature, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, Composer composer, int changed) {
        PresetPagesOverlayViewSections.renderSectionAlt(abstractPresetOverlayFeature, wardrobeSlot, composer, changed);
    }

    static final Modifier transformModifier(Modifier modifier, float dimension, long colorValue) {
        return DrawModifierKt.drawBehind(modifier, ((kotlin.jvm.functions.Function1) drawScope -> PresetPagesOverlayView.onRatio(dimension, colorValue, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, int changed, boolean enabled, Composer composer, int primaryChanged) {
        PresetPagesOverlayViewSections.renderSection(abstractPresetOverlayFeature, wardrobeSlot, changed, enabled, composer, primaryChanged);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, boolean enabled, boolean primaryEnabled, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(563757642);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(abstractPresetOverlayFeature) : primaryComposer.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? primaryComposer.changed(wardrobeSlot) : primaryComposer.changedInstance(wardrobeSlot)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(enabled) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changed(primaryEnabled) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            String label = abstractPresetOverlayFeature.findSlotDisplayLabel(wardrobeSlot.getSlotNumber());
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            modifier = ClipKt.clip(ComposeLayout.height(modifier, ComposeUnits.dp(10.0F)), CORNER_SHAPE_PRIMARY);
            long colorValue;
            if (primaryEnabled) {
                primaryComposer.startReplaceGroup(605223004);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(primaryComposer, 6), 0.2F);
                primaryComposer.endReplaceGroup();
                colorValue = color;
            } else {
                primaryComposer.startReplaceGroup(605224152);
                long primaryColor = ThemeColors.INSTANCE.background(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
                colorValue = primaryColor;
            }
            Modifier primaryModifier = ComposeGraphics.backgroundDefault(modifier, colorValue, null, 2);
            if (!enabled) {
                primaryComposer.startReplaceGroup(605228242);
                primaryComposer.endReplaceGroup();
                modifier = primaryModifier;
            } else {
                primaryComposer.startReplaceGroup(605226988);
                modifier = primaryModifier;
                boolean clickChanged = ((index & 14) == 4 || (index & 8) != 0 && primaryComposer.changedInstance(abstractPresetOverlayFeature)) | ((index & 112) == 32 || (index & 64) != 0 && primaryComposer.changedInstance(wardrobeSlot));
                Function0 onSlotClick = ComposeStateUtils.remember(primaryComposer, clickChanged,
                        () -> (Function0) () -> PresetPagesOverlayView.onAbstractPresetOverlayFeaturePrimary(abstractPresetOverlayFeature, wardrobeSlot));
                Modifier secondaryModifier = ComposeInteraction.pointerHoverIcon(ComposeUiReflectBridge.ClickableKt_clickable_oSLSa3U$default(primaryModifier, false, null, null, null, onSlotClick, 15, null), PointerIcon.Companion.getHand(), false, 2);
                primaryComposer.endReplaceGroup();
                modifier = secondaryModifier;
            }
            Modifier activeModifier = modifier;
            Alignment center = Alignment.Companion.getCenter();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, activeModifier);
            String text = label;
            if (label == null) {
                text = String.valueOf(wardrobeSlot.getSlotNumber());
            }
            String primaryText = text;
            long primaryColorValue;
            if (label != null) {
                primaryComposer.startReplaceGroup(-843148689);
                long secondaryColor = ThemeColors.INSTANCE.onBackground(primaryComposer, 6);
                primaryComposer.endReplaceGroup();
                primaryColorValue = secondaryColor;
            } else {
                primaryComposer.startReplaceGroup(-843147305);
                long activeColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.55F);
                primaryComposer.endReplaceGroup();
                primaryColorValue = activeColor;
            }
            long secondaryColorValue = primaryColorValue;
            TextStyle primaryTextStyle = textStyleFallback;
            int count = ComposeGraphics.textOverflowClip();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(primaryText, null, secondaryColorValue, null, 0L, null, null, null, 0L, null, null, 0L, count, false, 1, 0, null, primaryTextStyle, primaryComposer, 0, 12610944, 102394);
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentAlt(abstractPresetOverlayFeature, wardrobeSlot, enabled, primaryEnabled, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-2002017282);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(abstractPresetOverlayFeature) : primaryComposer.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            WardrobeCacheModel cachedPages = abstractPresetOverlayFeature.getCachedPages();
            Integer selectedSlotIndex = abstractPresetOverlayFeature.getSelectedSlotIndex();
            WardrobeSlot wardrobeSlot = selectedSlotIndex != null
                    ? (WardrobeSlot) cachedPages.getSnapshotStateMap().get(selectedSlotIndex.intValue())
                    : null;
            if (wardrobeSlot == null) {
                for (Object entry : cachedPages.getSnapshotStateMap().values()) {
                    WardrobeSlot candidate = (WardrobeSlot) entry;
                    if (candidate.getStatus() == WardrobeSlotStatus.EQUIPPED) {
                        wardrobeSlot = candidate;
                        break;
                    }
                }
            }
            WardrobeSlot primaryWardrobeSlot = wardrobeSlot;
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Modifier sizeDp = ComposeLayout.height(modifier, ComposeUnits.dp(14.0F));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp(4.0F));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, primaryComposer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, sizeDp);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier primaryModifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            androidx.compose.ui.Alignment.Vertical primaryCenterVertically = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical primarySizeDp = ComposeLayout.spacedBy(ComposeUnits.dp(4.0F));
            androidx.compose.foundation.layout.Arrangement.Horizontal primaryHorizontal = primarySizeDp;
            short primaryMask = 432;
            MeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(primaryHorizontal, primaryCenterVertically, primaryComposer, 14 & primaryMask >> 3 | 112 & primaryMask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, rowMeasurePolicy, primaryModifier);
            RowScope primaryRowScope = RowScopeInstance.INSTANCE;
            if (primaryWardrobeSlot != null) {
                primaryComposer.startReplaceGroup(-368373831);
                String label = abstractPresetOverlayFeature.resolveSlotDisplayName(primaryWardrobeSlot);
                Modifier secondaryModifier = primaryRowScope.weight(Modifier.Companion, 1.0F, false);
                long color = ThemeColors.INSTANCE.onBackground(primaryComposer, 6);
                TextStyle primaryTextStyle = textStylePrimary;
                int count = ComposeGraphics.textOverflowEllipsis();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, secondaryModifier, color, null, 0L, null, null, null, 0L, null, null, 0L, count, false, 1, 0, null, primaryTextStyle, primaryComposer, 0, 12607872, 110584);
                label = "Slot " + primaryWardrobeSlot.getSlotNumber();
                long primaryColor = ThemeColors.INSTANCE.onSurface(primaryComposer, 6);
                TextStyle secondaryTextStyle = textStyleSecondary;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, primaryColor, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, secondaryTextStyle, primaryComposer, 0, 12610560, 106490);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-368063428);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
            if (abstractPresetOverlayFeature.isPresetCacheReady()) {
                primaryComposer.startReplaceGroup(-696026904);
                String text = abstractPresetOverlayFeature.getActivePresetName() + " Hypixel's menu";
                long secondaryColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.6F);
                TextStyle activeTextStyle = textStyleSecondary;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, secondaryColor, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, activeTextStyle, primaryComposer, 0, 12610560, 106490);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-695880832);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentAux(abstractPresetOverlayFeature, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAux(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1869847518);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(abstractPresetOverlayFeature) : primaryComposer.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            Integer contextMenuSlotIndex = abstractPresetOverlayFeature.getContextMenuSlotIndex();
            WardrobeSlot wardrobeSlot;
            if (contextMenuSlotIndex != null) {
                int count = contextMenuSlotIndex.intValue();
                wardrobeSlot = (WardrobeSlot) abstractPresetOverlayFeature.getCachedPages().getSnapshotStateMap().get(count);
            } else {
                wardrobeSlot = null;
            }
            WardrobeSlot primaryWardrobeSlot = wardrobeSlot;
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Modifier sizeDp = ComposeLayout.height(modifier, ComposeUnits.dp(14.0F));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp(4.0F));
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, primaryComposer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, sizeDp);
            primaryComposer.startReplaceGroup(-1712092647);
            if (primaryWardrobeSlot == null) {
                primaryComposer.endReplaceGroup();
            } else {
                int slotNumber = primaryWardrobeSlot.getSlotNumber();
                contextMenuSlotIndex = abstractPresetOverlayFeature.getExpandedSlotIndex();
                boolean enabled = contextMenuSlotIndex != null && contextMenuSlotIndex == slotNumber;
                renderSection(ComposableLambdaKt.rememberComposableLambda(-2102001779, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentExtra(abstractPresetOverlayFeature, slotNumber, primaryWardrobeSlot, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 6);
                renderSection(ComposableLambdaKt.rememberComposableLambda(2121195716, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentNext(abstractPresetOverlayFeature, slotNumber, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 6);
                renderSection(ComposableLambdaKt.rememberComposableLambda(-2001357499, true, ((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentSecondary(enabled, abstractPresetOverlayFeature, slotNumber, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), primaryComposer, 54), primaryComposer, 6);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentAltAlt(abstractPresetOverlayFeature, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionNext(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer primaryComposer, int changed) {
        primaryComposer = primaryComposer.startRestartGroup(-1210003749);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? primaryComposer.changed(abstractPresetOverlayFeature) : primaryComposer.changedInstance(abstractPresetOverlayFeature)) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean enabled = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, enabled);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, measurePolicy, modifier);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            int count = 4;
            byte sizeDp = 0;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) count));
            Modifier primaryModifier = boxScope.align(Modifier.Companion, Alignment.Companion.getTopCenter());
            count = Math.max(2, abstractPresetOverlayFeature.getSelectedPageIndex() - 14);
            sizeDp = 0;
            primaryModifier = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(primaryModifier, 0.0F, ComposeUnits.dp((float) count), 1, null), roundedCornerShape), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(primaryComposer, 6), 0.92F), null, 2);
            double value = 0.5;
            primaryModifier = ComposeGraphics.border(primaryModifier, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(primaryComposer, 6), roundedCornerShape);
            byte primarySizeDp = 5;
            sizeDp = 0;
            float dpSize = ComposeUnits.dp((float) primarySizeDp);
            primarySizeDp = 2;
            sizeDp = 0;
            Modifier secondarySizeDp = ComposeLayout.paddingHV(primaryModifier, dpSize, ComposeUnits.dp((float) primarySizeDp));
            sizeDp = 3;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte activeSizeDp = 48;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(horizontal, top, primaryComposer, 14 & activeSizeDp >> 3 | 112 & activeSizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, rowMeasurePolicy, secondarySizeDp);
            String label = "Hypixel's " + abstractPresetOverlayFeature.getOverlayStorageKey();
            long color = ThemeColors.INSTANCE.onSurface(primaryComposer, 6);
            TextStyle primaryTextStyle = textStyleSecondary;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, primaryTextStyle, primaryComposer, 0, 12607488, 114682);
            label = abstractPresetOverlayFeature.getActivePresetName() + " for Nebula's";
            color = ThemeColors.INSTANCE.primary(primaryComposer, 6);
            primaryTextStyle = textStyleSecondary;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(label, null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, primaryTextStyle, primaryComposer, 0, 12607488, 114682);
            primaryComposer.endNode();
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> PresetPagesOverlayView.composeContentActive(abstractPresetOverlayFeature, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final boolean matchesSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final boolean matchesSnakeMessagePrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long computeTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final float resolveRatioForSnakeMessage(androidx.compose.runtime.State state) {
        return ComposeUnits.dpUnbox((Dp) state.getValue());
    }

    static final boolean matchesSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long computeTimestampFallback(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit composeContent(Function2 block, int changed, Composer composer, int primaryChanged) {
        renderSection(block, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(abstractPresetOverlayFeature, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(abstractPresetOverlayFeature, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Object resolvePayloadForCount(int changed) {
        return changed;
    }

    public static final Unit onItems(List list, Map map, AbstractPresetOverlayFeature abstractPresetOverlayFeature, LazyListScope lazyListScope) {
        Function1 callback = number -> PresetPagesOverlayView.resolvePayloadForCount(((java.lang.Number) number).intValue());
        Function1 primaryCallback = PresetPagesOverlayView.ConsumerCallback.INSTANCE;
        lazyListScope.items(list.size(), callback != null ? new PresetPagesOverlayView.ConsumerCallbackPrimary(callback, list) : null, new PresetPagesOverlayView.ConsumerCallbackSecondary(primaryCallback, list), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new PresetPagesOverlayView.CallbackAdapter(list, map, abstractPresetOverlayFeature)))));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(AbstractPresetOverlayFeature abstractPresetOverlayFeature, List list, List primaryList, int changed, Composer composer, int primaryChanged) {
        renderSection(abstractPresetOverlayFeature, list, primaryList, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(String label, AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String text = "chevron-left";
            CharSequence primaryText = label;
            Object entry;
            if (primaryText.length() == 0) {
                String chevronLeftText = "chevron-left";
                entry = "Go Back";
                text = chevronLeftText;
            } else {
                entry = primaryText;
            }
            entry = (String) entry;
            boolean hasChanged = composer.changedInstance(abstractPresetOverlayFeature);
            Function0 onBack = ComposeStateUtils.remember(composer, hasChanged,
                    () -> (Function0) () -> { abstractPresetOverlayFeature.refreshOverlayPages(); return Unit.INSTANCE; });
            NebulaUiPrimitives.renderSectionAlt(text, (String) entry, onBack, null, false, false, false, 0.0F, ComposeUnits.dp(15.0F), composer, 100663302, 248);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 3) != 2, primaryChanged & 1)) {
            boolean enabled = abstractPresetOverlayFeature.canRefreshPages();
            boolean isScanningPages = abstractPresetOverlayFeature.isScanningPages();
            boolean changed = composer.changedInstance(abstractPresetOverlayFeature);
            Function0 onRecache = ComposeStateUtils.remember(composer, changed,
                    () -> (Function0) () -> { abstractPresetOverlayFeature.requestBackgroundScan(); return Unit.INSTANCE; });
            RecacheButtonWidget.renderSection(enabled, isScanningPages, onRecache, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(boolean enabled, AbstractPresetOverlayFeature abstractPresetOverlayFeature, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            Function0 onToggleEdit = ComposeStateUtils.remember(composer, composer.changedInstance(abstractPresetOverlayFeature),
                    () -> (Function0) () -> { abstractPresetOverlayFeature.toggleEditMode(); return Unit.INSTANCE; });
            NebulaUiPrimitives.renderSection(enabled ? "Done" : "Edit", onToggleEdit, null, enabled ? "check" : "pencil", enabled ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary, false, composer, 0, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSection(abstractPresetOverlayFeature, changed, composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractPresetOverlayFeature(AbstractPresetOverlayFeature abstractPresetOverlayFeature, String label) {
        abstractPresetOverlayFeature.setSlotNameDraft(label);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentEntry(AbstractPresetOverlayFeature abstractPresetOverlayFeature, FocusRequester focusRequester, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 3) != 2, changed & 1)) {
            String slotNameDraft = abstractPresetOverlayFeature.getSlotNameDraft();
            boolean hasChanged = composer.changedInstance(abstractPresetOverlayFeature);
            Object remembered = ComposeStateUtils.remember(composer, hasChanged, () -> ((kotlin.jvm.functions.Function1) entry -> PresetPagesOverlayView.onAbstractPresetOverlayFeature(abstractPresetOverlayFeature, (java.lang.String) entry)));
            Function1 callback = (Function1) remembered;
            String text = slotNameDraft;
            remembered = Modifier.Companion;
            Modifier modifier = abstractPresetOverlayFeature.trackFocusModifier(ComposeLayout.width((Modifier) remembered, ComposeUnits.dp(150.0F)), "search");
            NebulaUiPrimitives.renderSection(text, callback, modifier, "Search sets", "search", false, false, null, 0, null, null, focusRequester, null, null, composer, 27648, 48, 14304);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondaryAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        renderSectionPrimary(abstractPresetOverlayFeature, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractPresetOverlayFeatureAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed) {
        abstractPresetOverlayFeature.beginKeybindCapture(changed);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentFallback(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        renderSectionSecondary(abstractPresetOverlayFeature, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtraAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        renderSectionFallback(abstractPresetOverlayFeature, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractPresetOverlayFeatureExtra(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot) {
        abstractPresetOverlayFeature.triggerSlotSwap(wardrobeSlot.getSlotNumber());
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(abstractPresetOverlayFeature, wardrobeSlot, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onRatio(float dimension, long colorValue, DrawScope drawScope) {
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, dimension);
        float amount = ComposeUiReflectBridge.CornerSize_toPx_TmRCtEA(CORNER_SHAPE.getTopStart(), ComposeGraphics.drawScopeSize(drawScope), drawScope);
        float primaryAmount = pxValue / (float) 2;
        float secondaryAmount = pxValue / (float) 2;
        long primaryColorValue = (long) Float.floatToRawIntBits(primaryAmount);
        long secondaryColorValue = (long) Float.floatToRawIntBits(secondaryAmount);
        long activeColorValue = ComposeUnits.offset(primaryColorValue << 32 | secondaryColorValue & 4294967295L);
        long currentColorValue = ComposeGraphics.drawScopeSize(drawScope);
        int changed = (int) (currentColorValue >> 32);
        int index = 0;
        primaryAmount = Float.intBitsToFloat(changed) - pxValue;
        long targetColorValue = ComposeGraphics.drawScopeSize(drawScope);
        index = (int) (targetColorValue & 4294967295L);
        secondaryAmount = Float.intBitsToFloat(index) - pxValue;
        primaryColorValue = (long) Float.floatToRawIntBits(primaryAmount);
        secondaryColorValue = (long) Float.floatToRawIntBits(secondaryAmount);
        long innerColorValue = ComposeUnits.sizeRaw(primaryColorValue << 32 | secondaryColorValue & 4294967295L);
        primaryAmount = amount - pxValue / (float) 2;
        primaryColorValue = (long) Float.floatToRawIntBits(primaryAmount);
        secondaryColorValue = (long) Float.floatToRawIntBits(primaryAmount);
        ComposeGraphics.drawRoundRect(drawScope, colorValue, activeColorValue, innerColorValue, ComposeUnits.cornerRadius(primaryColorValue << 32 | secondaryColorValue & 4294967295L), KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", pxValue, 0.0F, 0, 0, null, 30, null), 0.0F, null, 0, 224);
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractPresetOverlayFeature(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, int changed) {
        abstractPresetOverlayFeature.openSlotActionMenu(wardrobeSlot, changed);
        return Unit.INSTANCE;
    }

    public static final Unit onResourceId(Identifier identifier, GuiGraphicsExtractor graphics, float dimension, float primaryDimension) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifier, 0, 0, 16, 16, 0.4F);
        return Unit.INSTANCE;
    }

    public static final ItemStack transformItemStack(ItemStack stack) {
        return stack;
    }

    public static final Unit composeContent(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, int changed, boolean enabled, int primaryChanged, Composer composer, int secondaryChanged) {
        renderSection(abstractPresetOverlayFeature, wardrobeSlot, changed, enabled, composer, RecomposeScopeImplKt.updateChangedFlags(primaryChanged | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractPresetOverlayFeaturePrimary(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot) {
        abstractPresetOverlayFeature.toggleSlotContextMenu(wardrobeSlot.getSlotNumber());
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, boolean enabled, boolean primaryEnabled, int changed, Composer composer, int primaryChanged) {
        renderSectionAlt(abstractPresetOverlayFeature, wardrobeSlot, enabled, primaryEnabled, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAux(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        renderSectionExtra(abstractPresetOverlayFeature, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractPresetOverlayFeatureAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, String label) {
        abstractPresetOverlayFeature.renameCustomSlot(changed, label);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, WardrobeSlot wardrobeSlot, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 3) != 2, primaryChanged & 1)) {
            String customSlotName = abstractPresetOverlayFeature.getCustomSlotName(changed);
            if (customSlotName == null) {
                customSlotName = "";
            }
            boolean hasChanged = composer.changedInstance(abstractPresetOverlayFeature) | composer.changed(changed);
            Object remembered = ComposeStateUtils.remember(composer, hasChanged, () -> ((kotlin.jvm.functions.Function1) entry -> PresetPagesOverlayView.onAbstractPresetOverlayFeatureAlt(abstractPresetOverlayFeature, changed, (java.lang.String) entry)));
            Function1 callback = (Function1) remembered;
            String text = customSlotName;
            remembered = Modifier.Companion;
            Modifier modifier = abstractPresetOverlayFeature.trackFocusModifier(ComposeLayout.width((Modifier) remembered, ComposeUnits.dp(150.0F)), "name");
            NebulaUiPrimitives.renderSection(text, callback, modifier, abstractPresetOverlayFeature.formatPresetSlotTitle(wardrobeSlot), null, false, false, null, 0, null, null, null, null, null, composer, 0, 0, 16368);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractPresetOverlayFeaturePrimaryAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed) {
        abstractPresetOverlayFeature.toggleSlotPin(changed);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentNext(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 3) != 2, primaryChanged & 1)) {
            String pinText = "pin";
            String text = abstractPresetOverlayFeature.isSlotPinned(changed) ? "Unpin" : "Pin";
            boolean hasChanged = composer.changedInstance(abstractPresetOverlayFeature) | composer.changed(changed);
            Object item = ComposeStateUtils.remember(composer, hasChanged,
                    () -> (Function0) () -> PresetPagesOverlayView.onAbstractPresetOverlayFeaturePrimaryAlt(abstractPresetOverlayFeature, changed));
            boolean isSlotPinned = abstractPresetOverlayFeature.isSlotPinned(changed);
            hasChanged = false;
            NebulaUiPrimitives.renderSectionAlt(pinText, text, (Function0) item, null, false, false, isSlotPinned, 0.0F, ComposeUnits.dp(13.0F), composer, 100663302, 184);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onAbstractPresetOverlayFeatureSecondary(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed) {
        abstractPresetOverlayFeature.toggleSlotExpanded(changed);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(boolean enabled, AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        if (composer.shouldExecute((primaryChanged & 3) != 2, primaryChanged & 1)) {
            String label;
            if (enabled) {
                label = "Press a key, Esc clears";
            } else {
                label = abstractPresetOverlayFeature.findSlotSubtitle(changed);
                if (label == null) {
                    label = "None";
                }
                label = "Key: " + label;
            }
            boolean matched = composer.changedInstance(abstractPresetOverlayFeature) | composer.changed(changed);
            Object remembered = ComposeStateUtils.remember(composer, matched, () -> ((kotlin.jvm.functions.Function0) () -> PresetPagesOverlayView.onAbstractPresetOverlayFeatureSecondary(abstractPresetOverlayFeature, changed)));
            NebulaUiPrimitives.renderSection(label, (Function0) remembered, null, "keyboard", enabled ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary, false, composer, 3072, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAltAlt(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        renderSectionAux(abstractPresetOverlayFeature, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentActive(AbstractPresetOverlayFeature abstractPresetOverlayFeature, int changed, Composer composer, int primaryChanged) {
        renderSectionNext(abstractPresetOverlayFeature, composer, RecomposeScopeImplKt.updateChangedFlags(changed | 1));
        return Unit.INSTANCE;
    }

    public static final boolean matchesSnakeMessageFallback(androidx.compose.runtime.State state) {
        return matchesSnakeMessagePrimary(state);
    }

    public static final void processAbstractPresetOverlayFeature(AbstractPresetOverlayFeature abstractPresetOverlayFeature, WardrobeSlot wardrobeSlot, Composer composer, int changed) {
        renderSectionAlt(abstractPresetOverlayFeature, wardrobeSlot, composer, changed);
    }

    static {
        byte dpAmount = 4;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) dpAmount));
        dpAmount = 3;
        CORNER_SHAPE_PRIMARY = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) dpAmount));
    }

    public static final class ConsumerCallback implements Function1 {

        public static final PresetPagesOverlayView.ConsumerCallback INSTANCE = new PresetPagesOverlayView.ConsumerCallback();

        public final Void resolveVoidValueForPayload(Object entry) {
            return null;
        }

        @Override
        public Object invoke(Object entry) {
            return this.resolveVoidValueForPayload(entry);
        }
    }


    public static final class CallbackAdapter implements Function4 {

        public final List items;

        public final Map lookupMap;

        public final AbstractPresetOverlayFeature abstractPresetOverlayFeature;

        public CallbackAdapter(List primaryItems, Map primaryLookupMap, AbstractPresetOverlayFeature primaryAbstractPresetOverlayFeature) {
            this.items = primaryItems;
            this.lookupMap = primaryLookupMap;
            this.abstractPresetOverlayFeature = primaryAbstractPresetOverlayFeature;
        }

        @Composable
        public final void applyLazyItemScope(LazyItemScope lazyItemScope, int itemIndex, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(itemIndex) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                Object entry = this.items.get(itemIndex);
                int count = ((Number) entry).intValue();
                composer.startReplaceGroup(1850075989);
                WardrobeSlot wardrobeSlot = (WardrobeSlot) this.lookupMap.get(count);
                if (wardrobeSlot == null) {
                    composer.startReplaceGroup(-494507824);
                    Modifier Companion = Modifier.Companion;
                    byte sizeDp = 8;
                    Companion = ComposeLayout.paddingHVDefault(Companion, 0.0F, ComposeUnits.dp((float) sizeDp), 1);
                    sizeDp = 1;
                    Companion = ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp));
                    sizeDp = 71;
                    BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp)), ThemeColors.INSTANCE.divider(composer, 6), null, 2), composer, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-494503630);
                    PresetPagesOverlayView.processAbstractPresetOverlayFeature(this.abstractPresetOverlayFeature, wardrobeSlot, composer, AbstractPresetOverlayFeature.COUNT | WardrobeSlot.COMPOSE_STABILITY << 3);
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry, Object secondaryEntry, Object activeEntry) {
            this.applyLazyItemScope((LazyItemScope) entry, ((Number) primaryEntry).intValue(), (Composer) secondaryEntry, ((Number) activeEntry).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class AbstractPresetOverlayFeatureTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final AbstractPresetOverlayFeature abstractPresetOverlayFeature;

        public final FocusRequester focusRequester;

        public AbstractPresetOverlayFeatureTask(AbstractPresetOverlayFeature primaryAbstractPresetOverlayFeature, FocusRequester primaryFocusRequester, Continuation continuation) {
            super(2, continuation);
            this.abstractPresetOverlayFeature = primaryAbstractPresetOverlayFeature;
            this.focusRequester = primaryFocusRequester;
        }

        @Override
        public final Object invokeSuspend(Object entry) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(entry);
                    if (this.abstractPresetOverlayFeature.getTotalSlotCount() > 0) {
                        ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object entry, Continuation continuation) {
            return new PresetPagesOverlayView.AbstractPresetOverlayFeatureTask(this.abstractPresetOverlayFeature, this.focusRequester, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((PresetPagesOverlayView.AbstractPresetOverlayFeatureTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry) {
            return this.launchCoroutine((CoroutineScope) entry, (Continuation) primaryEntry);
        }
    }

    public static final class AbstractPresetOverlayFeatureTaskPrimary extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final AbstractPresetOverlayFeature abstractPresetOverlayFeature;

        public final WardrobeSlot context;

        public final androidx.compose.runtime.State snakeMessage;

        public AbstractPresetOverlayFeatureTaskPrimary(AbstractPresetOverlayFeature primaryAbstractPresetOverlayFeature, WardrobeSlot primaryContext, androidx.compose.runtime.State primarySnakeMessage, Continuation continuation) {
            super(2, continuation);
            this.abstractPresetOverlayFeature = primaryAbstractPresetOverlayFeature;
            this.context = primaryContext;
            this.snakeMessage = primarySnakeMessage;
        }

        @Override
        public final Object invokeSuspend(Object entry) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(entry);
                    if (PresetPagesOverlayView.matchesSnakeMessageFallback(this.snakeMessage)) {
                        this.abstractPresetOverlayFeature.setSelectedSlotIndex(Integer.valueOf(this.context.getSlotNumber()));
                    } else {
                        Integer selectedSlotIndex = this.abstractPresetOverlayFeature.getSelectedSlotIndex();
                        int slotNumber = this.context.getSlotNumber();
                        if (selectedSlotIndex != null && selectedSlotIndex == slotNumber) {
                            this.abstractPresetOverlayFeature.setSelectedSlotIndex(null);
                        }
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object entry, Continuation continuation) {
            return new PresetPagesOverlayView.AbstractPresetOverlayFeatureTaskPrimary(this.abstractPresetOverlayFeature, this.context, this.snakeMessage, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((PresetPagesOverlayView.AbstractPresetOverlayFeatureTaskPrimary) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry) {
            return this.launchCoroutine((CoroutineScope) entry, (Continuation) primaryEntry);
        }
    }


    public static final class ConsumerCallbackPrimary implements Function1 {

        public final Function1 function;

        public final List items;

        public ConsumerCallbackPrimary(Function1 primaryFunction, List primaryItems) {
            this.function = primaryFunction;
            this.items = primaryItems;
        }

        public final Object resolvePayloadForCount(int changed) {
            return this.function.invoke(this.items.get(changed));
        }

        @Override
        public Object invoke(Object entry) {
            return this.resolvePayloadForCount(((Number) entry).intValue());
        }
    }

    public static final class ItemsTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final List items;

        public final LazyListState lazyListState;

        public final Map lookupMap;

        public ItemsTask(List primaryItems, LazyListState primaryLazyListState, Map primaryLookupMap, Continuation continuation) {
            super(2, continuation);
            this.items = primaryItems;
            this.lazyListState = primaryLazyListState;
            this.lookupMap = primaryLookupMap;
        }

        @Override
        public final Object invokeSuspend(Object entry) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(entry);
                    List primaryItems = this.items;
                    Map primaryLookupMap = this.lookupMap;
                    boolean enabled = false;
                    int changed = 0;
                    int equippedPosition = -1;
                    int listPos = 0;
                    for (Object item : primaryItems) {
                        int slotNumber = ((Number) item).intValue();
                        WardrobeSlot wardrobeSlot = (WardrobeSlot) primaryLookupMap.get(slotNumber);
                        if (wardrobeSlot != null && wardrobeSlot.getStatus() == WardrobeSlotStatus.EQUIPPED) {
                            equippedPosition = listPos;
                            break;
                        }
                        listPos++;
                    }
                    ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(this.lazyListState, Math.max(0, equippedPosition - 2), 0, 2, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object entry, Continuation continuation) {
            return new PresetPagesOverlayView.ItemsTask(this.items, this.lazyListState, this.lookupMap, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((PresetPagesOverlayView.ItemsTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry) {
            return this.launchCoroutine((CoroutineScope) entry, (Continuation) primaryEntry);
        }
    }

    public static final class AbstractPresetOverlayFeatureHolder implements PointerInputEventHandler {

        public final AbstractPresetOverlayFeature abstractPresetOverlayFeature;

        public AbstractPresetOverlayFeatureHolder(AbstractPresetOverlayFeature primaryAbstractPresetOverlayFeature) {
            this.abstractPresetOverlayFeature = primaryAbstractPresetOverlayFeature;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object entry = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> PresetPagesOverlayView.AbstractPresetOverlayFeatureHolder.onAbstractPresetOverlayFeature(this.abstractPresetOverlayFeature, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return entry == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? entry : Unit.INSTANCE;
        }

        public static final Unit onAbstractPresetOverlayFeature(AbstractPresetOverlayFeature primaryAbstractPresetOverlayFeature, Offset offset) {
            primaryAbstractPresetOverlayFeature.requestFocusRefresh();
            return Unit.INSTANCE;
        }
    }

    public static final class ConsumerCallbackSecondary implements Function1 {

        public final Function1 function;

        public final List items;

        public ConsumerCallbackSecondary(Function1 primaryFunction, List primaryItems) {
            this.function = primaryFunction;
            this.items = primaryItems;
        }

        public final Object resolvePayloadForCount(int changed) {
            return this.function.invoke(this.items.get(changed));
        }

        @Override
        public Object invoke(Object entry) {
            return this.resolvePayloadForCount(((Number) entry).intValue());
        }
    }

}
