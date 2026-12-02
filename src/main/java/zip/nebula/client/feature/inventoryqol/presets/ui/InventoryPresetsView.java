package zip.nebula.client.feature.inventoryqol.presets.ui;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedContentKt;
import androidx.compose.animation.AnimatedContentScope;
import androidx.compose.animation.AnimatedContentTransitionScope;
import androidx.compose.animation.ContentTransform;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.TweenSpec;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.OffsetKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableInferredTarget;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.ZIndexModifierKt;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.TransformOriginKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerButton;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureResult;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.layout.Placeable;
import androidx.compose.ui.layout.Placeable.PlacementScope;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.VisualTransformation;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntOffset;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.skyblock.pet.SkyBlockPet;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.inventoryqol.custom.OverlayActionCallbacks;
import zip.nebula.client.feature.inventoryqol.pets.PetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PresetCategory;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlot;
import zip.nebula.client.feature.inventoryqol.presets.PresetSlotMatchMode;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
public final class InventoryPresetsView {

    public static final int COUNT;

    public static final int COUNT_PRIMARY;

    public static final List items = CollectionsKt.toList(RangesKt.until(9, 36));

    public static final List itemsPrimary = CollectionsKt.toList(RangesKt.until(0, 9));

    public static final int getCount() {
        int idx = (PetsFeature.INSTANCE.getItems().size() + 9 - 1) / 9;
        int index2 = 25 + Math.max(1, idx) * 20;
        return 97 + COUNT_PRIMARY + 3 + index2;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSection(composer2, idx);
    }

    static final List resolveItemsForLabel(String str) {
        StoragePresetStore uiStatePrimary = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
        if (str != null) {
            Iterable iterable = uiStatePrimary.resolveItems(str);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                InventoryPreset inventoryPreset = (InventoryPreset) item;
                list.add(new InventoryPresetsView.PresetGroupHeader.PresetHolder(inventoryPreset));
            }
            return (List) list;
        } else {
            Iterable secondaryObservableList = uiStatePrimary.getSecondaryObservableList();
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(secondaryObservableList, 10));
            for (Object item2 : secondaryObservableList) {
                PresetCategory presetCategory = (PresetCategory) item2;
                list2.add(new InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder(presetCategory));
            }
            Collection collection = (List) list2;
            secondaryObservableList = uiStatePrimary.resolveItems(null);
            Collection collection2 = collection;
            list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(secondaryObservableList, 10));
            for (Object item3 : secondaryObservableList) {
                InventoryPreset inventoryPreset2 = (InventoryPreset) item3;
                list2.add(new InventoryPresetsView.PresetGroupHeader.PresetHolder(inventoryPreset2));
            }
            return CollectionsKt.plus(collection2, (List) list2);
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[0[0]]")
    static final void renderSection(String str2, Modifier modifier, Function3 content, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1868942278);
        int index2 = idx;
        if ((idx & 6) == 0) {
            index2 = idx | (composer2.changed(str2) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index2 |= composer2.changed(modifier) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index2 |= composer2.changedInstance(content) ? 256 : 128;
        }
        if (composer2.shouldExecute((index2 & 147) != 146, index2 & 1)) {
            String text = str2;
            Modifier modifier2 = ClipKt.clipToBounds(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1));
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Modifier modifier3 = modifier2;
                Function1 callback = animatedContentTransitionScope -> InventoryPresetsView.computeContentTransform((androidx.compose.animation.AnimatedContentTransitionScope) animatedContentTransitionScope);
                text = str2;
                modifier2 = modifier3;
                composer2.updateRememberedValue(callback);
                item = callback;
            } else {
                item = obj;
            }
            AnimatedContentKt.AnimatedContent(text, modifier2, (Function1) item, Alignment.Companion.getTopStart(), null, null, ((kotlin.jvm.functions.Function4)(ComposableLambdaKt.rememberComposableLambda(-427390896, true, ((kotlin.jvm.functions.Function4) (animatedContentScope, str, composer, number) -> InventoryPresetsView.composeContent(content, (androidx.compose.animation.AnimatedContentScope) animatedContentScope, (java.lang.String) str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1576320 | 14 & index2, 48);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContent(str2, modifier, content, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(List list, Modifier modifier, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSection(list, modifier, composer2, idx);
    }

    static final int transformCount(int idx, float floatVal, float floatVal2, int index) {
        return RangesKt.coerceIn(idx + MathKt.roundToInt(floatVal / floatVal2), 0, index - 1);
    }

    static final void processPresetGroupHeader(InventoryPresetsView.PresetGroupHeader presetGroupHeader) {
        switch ((Object) (presetGroupHeader)) {
           case zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder _ -> {
      StoragePresetsFeature.INSTANCE.applyLabelPrimary(presetGroupHeader.getPresetFilterLabel());
           }
           case zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView.PresetGroupHeader.PresetHolder _ -> {
      StoragePresetsFeature.INSTANCE.applyLabelFallback(presetGroupHeader.getPresetFilterLabel());
           }
           case null, default -> {
      throw new NoWhenBranchMatchedException();
           }
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(InventoryPresetsView.PresetGroupHeader presetGroupHeader, boolean flag, float floatVal, boolean flag2, boolean flag3, Composer composer2, int idx, int defaultFlags) {
        InventoryPresetsViewSections.renderSection(presetGroupHeader, flag, floatVal, flag2, flag3, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(RowScope rowScope, PresetCategory presetCategory, boolean flag, boolean flag2, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSection(rowScope, presetCategory, flag, flag2, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(RowScope rowScope, InventoryPreset inventoryPreset, boolean flag, long longVal, boolean flag2, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSection(rowScope, inventoryPreset, flag, longVal, flag2, composer2, idx);
    }

    @Composable
    static final void renderSectionAlt(String str, String str2, Object obj, Function0 action, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionAlt(str, str2, obj, action, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-812135468);
        int index2 = idx;
        if ((idx & 6) == 0) {
            index2 = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((index2 & 3) != 2, index2 & 1)) {
            byte sizeDp = 2;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp));
            Modifier Companion = Modifier.Companion;
            sizeDp = 8;
            Companion = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp)), roundedCornerShape), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F), null, 2);
            double value = 0.5;
            boolean matched = false;
            Companion = ComposeGraphics.border(Companion, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), roundedCornerShape);
            sizeDp = 2;
            Modifier modifier = ComposeLayout.paddingHVDefault(Companion, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStyleSecondary = StorageOverlayView.getTextStyleSecondary();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyleSecondary, composer2, 14 & index2, 27648, 106490);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentAlt(str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    public static final void renderSectionAlt(long longVal, long longVal2, float floatVal, Function0 action, Function3 content, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSectionAlt(longVal, longVal2, floatVal, action, content, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAlt(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSectionAlt(inventoryPreset, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimary(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionPrimary(inventoryPreset, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionAlt(InventoryPreset inventoryPreset, String str, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionAlt(inventoryPreset, str, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondary(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionSecondary(inventoryPreset, composer2, idx);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[androidx.compose.ui.UiComposable[androidx.compose.ui.UiComposable]]")
    static final void renderSectionExtra(String str, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(776255460);
        int index2 = idx;
        if ((idx & 6) == 0) {
            index2 = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index2 |= composer2.changedInstance(block) ? 32 : 16;
        }
        if (composer2.shouldExecute((index2 & 19) != 18, index2 & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            int index3 = COUNT;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp((float) index3));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            modifier = Modifier.Companion;
            byte sizeDp = 34;
            boolean flag = false;
            Modifier modifier4 = ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp));
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStyleSecondary = StorageOverlayView.getTextStyleSecondary();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier4, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyleSecondary, composer2, 48 | 14 & index2, 24576, 114680);
            modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            flag = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            StorageOverlayView.renderSection(block, composer2, 14 & index2 >> 3);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentSecondary(str, block, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionSecondary(long longVal, long longVal2, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionSecondary(longVal, longVal2, composer2, idx);
    }

    static final Modifier transformModifier(Modifier modifier, int idx) {
        return LayoutModifierKt.layout(GraphicsLayerModifierKt.graphicsLayer(modifier, ((kotlin.jvm.functions.Function1) graphicsLayerScope -> InventoryPresetsView.onGraphicsLayerScope((androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope))), ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> InventoryPresetsView.resolveMeasureResultForCount(idx, (androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints)));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(InventoryPreset inventoryPreset, String str, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSectionPrimary(inventoryPreset, str, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionEntry(StoragePresetsFeature.TimestampHolder timestampHolder, long longVal, Composer composer2, int idx) {
        InventoryPresetsViewComponents.renderSectionEntry(timestampHolder, longVal, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionItem(String str2, String str3, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSectionItem(str2, str3, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimary(Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSectionPrimary(composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimaryAlt(String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1216909186);
        int index2 = idx;
        if ((idx & 6) == 0) {
            index2 = idx | (composer2.changed(str) ? 4 : 2);
        }
        if (composer2.shouldExecute((index2 & 3) != 2, index2 & 1)) {
            PresetCategory presetCategory = StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveText(str);
            if (presetCategory == null) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentPrimaryExtra(str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            PresetCategory presetCategory2 = presetCategory;
            int count = StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveItems(str).size();
            StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(1960322907, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentEntry(presetCategory2, StoragePresetsFeature.INSTANCE, count, str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentSecondarySecondary(str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimaryAlt(String str2, String str3, Composer composer2, int idx) {
        InventoryPresetsViewSections.renderSectionPrimaryAlt(str2, str3, composer2, idx);
    }

    static final boolean matchesSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final boolean matchesSnakeMessagePrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit composeContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature) {
        presetsInfoFeature.applyLabelAux(null);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "chevron-left";
            String text = "All presets";
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text2 = "All presets";
                String text3 = "chevron-left";
                Function0 action = () -> InventoryPresetsView.onPresetsInfoFeature(presetsInfoFeature);
                str = text3;
                text = text2;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = obj;
            }
            item = (Function0) item;
            byte sizeDp = 20;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            NebulaUiPrimitives.renderSectionAlt(str, text, (Function0) item, null, false, false, false, dpSize, ComposeUnits.dp((float) sizeDp), composer, 113246646, 120);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature, PresetCategory presetCategory) {
        presetsInfoFeature.applyLabelPrimary(presetCategory.getId());
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(PresetCategory presetCategory, StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "setting";
            String text = "Category settings";
            boolean flag = composer.changedInstance(presetCategory);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text2 = "Category settings";
                String text3 = "setting";
                Function0 action = () -> InventoryPresetsView.onPresetsInfoFeature(presetsInfoFeature, presetCategory);
                str = text3;
                text = text2;
                composer.updateRememberedValue(action);
                item = action;
            }
            item = (Function0) item;
            byte sizeDp = 20;
            flag = false;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            flag = false;
            NebulaUiPrimitives.renderSectionAlt(str, text, (Function0) item, null, false, false, false, dpSize, ComposeUnits.dp((float) sizeDp), composer, 113246262, 120);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentPrimaryAlt(StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "folder-open";
            String text = "New category";
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text2 = "New category";
                String text3 = "folder-open";
                kotlin.jvm.functions.Function0 newCategoryRef = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) presetsInfoFeature).updateStateActive(); return kotlin.Unit.INSTANCE; });
                str = text3;
                text = text2;
                composer.updateRememberedValue(newCategoryRef);
                item = newCategoryRef;
            } else {
                item = obj;
            }
            item = (Function0) item;
            byte sizeDp = 20;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            NebulaUiPrimitives.renderSectionAlt(str, text, (Function0) item, null, false, false, false, dpSize, ComposeUnits.dp((float) sizeDp), composer, 113246262, 120);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "plus";
            String text = "New preset";
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text2 = "New preset";
                String text3 = "plus";
                kotlin.jvm.functions.Function0 newPresetRef = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) presetsInfoFeature).updateStateTracked(); return kotlin.Unit.INSTANCE; });
                str = text3;
                text = text2;
                composer.updateRememberedValue(newPresetRef);
                item = newPresetRef;
            } else {
                item = obj;
            }
            item = (Function0) item;
            byte sizeDp = 20;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            NebulaUiPrimitives.renderSectionAlt(str, text, (Function0) item, null, false, false, false, dpSize, ComposeUnits.dp((float) sizeDp), composer, 113246262, 120);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondaryAlt(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCountForEnabled(boolean flag, int idx) {
        return flag ? idx : -idx;
    }

    public static final int resolveCountForEnabledPrimary(boolean flag, int idx) {
        return flag ? -idx : idx;
    }

    public static final ContentTransform computeContentTransform(AnimatedContentTransitionScope animatedContentTransitionScope) {
        boolean flag = animatedContentTransitionScope.getTargetState() != null;
        TweenSpec tweenSpec = ComposeInteraction.tween(180, 0, null, 6);
        return animatedContentTransitionScope.using(AnimatedContentKt.togetherWith(EnterExitTransitionKt.slideInHorizontally(tweenSpec, ((kotlin.jvm.functions.Function1) number -> InventoryPresetsView.resolveCountForEnabled(flag, KotlinReflectBridge.unboxInt(number)))), EnterExitTransitionKt.slideOutHorizontally(tweenSpec, ((kotlin.jvm.functions.Function1) number -> InventoryPresetsView.resolveCountForEnabledPrimary(flag, KotlinReflectBridge.unboxInt(number))))), ComposeUiReflectBridge.AnimatedContentKt_SizeTransform$default(true, null, 2, null));
    }

    @Composable
    public static final Unit composeContent(Function3 content, AnimatedContentScope animatedContentScope, String str, Composer composer, int idx) {
        int index2 = idx;
        if ((idx & 48) == 0) {
            index2 = idx | (composer.changed(str) ? 32 : 16);
        }
        if (composer.shouldExecute((index2 & 145) != 144, index2 & 1)) {
            content.invoke(str, composer, 14 & index2 >> 3);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(String str, Modifier modifier, Function3 content, int idx, Composer composer, int changed) {
        renderSection(str, modifier, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(List list, Modifier modifier, int idx, Composer composer, int changed) {
        renderSection(list, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final IntOffset resolveIntOffsetForRatio(float floatVal, Density density) {
        byte sizeDp = 0;
        int idx = MathKt.roundToInt(floatVal);
        return ComposeUnits.intOffsetBox(ComposeUnits.intOffset((long) sizeDp << 32 | (long) idx & 4294967295L));
    }

    public static final Unit composeContent(InventoryPresetsView.PresetGroupHeader presetGroupHeader, boolean flag, float floatVal, boolean flag2, boolean flag3, int idx, int index, Composer composer, int changed) {
        renderSection(presetGroupHeader, flag, floatVal, flag2, flag3, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetCategory(PresetCategory presetCategory) {
        StoragePresetsFeature.INSTANCE.applyLabelPrimary(presetCategory.getId());
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(RowScope rowScope, PresetCategory presetCategory, boolean flag, boolean flag2, int idx, Composer composer, int changed) {
        renderSection(rowScope, presetCategory, flag, flag2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPreset(InventoryPreset inventoryPreset) {
        StoragePresetsFeature.INSTANCE.applyLabelFallback(inventoryPreset.getId());
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(RowScope rowScope, InventoryPreset inventoryPreset, boolean flag, long longVal, boolean flag2, int idx, Composer composer, int changed) {
        renderSection(rowScope, inventoryPreset, flag, longVal, flag2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFunction(Function0 action, boolean flag) {
        if (!flag) {
            action.invoke();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(String str, String str2, Object obj, Function0 action, int idx, Composer composer, int changed) {
        renderSectionAlt(str, str2, obj, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(String str, int idx, Composer composer, int changed) {
        renderSection(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPlaceable(Placeable placeable, int idx, int index, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, idx, index, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult computeMeasureResult(long longVal, long longVal2, boolean[] flags, float floatVal, MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.ConstraintsKt_Constraints$default(0, 0, 0, 0, 15, null));
        long val = ComposeUnits.offsetMinus(longVal, longVal2);
        int idx = (int) (val >> 32);
        int index2 = 0;
        int index3 = RangesKt.coerceIn((int) Float.intBitsToFloat(idx), 0, RangesKt.coerceAtLeast(ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints)) - placeable.getWidth(), 0));
        idx = (int) (val & 4294967295L);
        index2 = 0;
        flags[0] = Float.intBitsToFloat(idx) + (float) placeable.getHeight() > (float) ComposeUnits.constraintsMaxHeight(ComposeUnits.constraintsUnbox(constraints));
        int index4;
        if (flags[0]) {
            index2 = (int) (val & 4294967295L);
            index4 = RangesKt.coerceAtLeast((int) (Float.intBitsToFloat(index2) - floatVal - (float) placeable.getHeight()), 0);
        } else {
            index2 = (int) (val & 4294967295L);
            index4 = (int) Float.intBitsToFloat(index2);
        }
        int index5 = index4;
        return ComposeLayout.layout(measureScope, ComposeUnits.constraintsMaxWidth(ComposeUnits.constraintsUnbox(constraints)), ComposeUnits.constraintsMaxHeight(ComposeUnits.constraintsUnbox(constraints)), null, ((kotlin.jvm.functions.Function1) placementScope -> InventoryPresetsView.onPlaceable(placeable, index3, index5, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    public static final Unit onAnimatable(Animatable animatable, boolean[] flags, GraphicsLayerScope graphicsLayerScope) {
        float amount = 0.9F + 0.100000024F * ((Number) animatable.getValue()).floatValue();
        graphicsLayerScope.setAlpha(((Number) animatable.getValue()).floatValue());
        graphicsLayerScope.setScaleX(amount);
        graphicsLayerScope.setScaleY(amount);
        ComposeGraphicsReflectBridge.GraphicsLayerScope_setTransformOrigin___ExYCQ(graphicsLayerScope, TransformOriginKt.TransformOrigin(0.0F, flags[0] ? 1.0F : 0.0F));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(long longVal, long longVal2, float floatVal, Function0 action, Function3 content, int idx, Composer composer, int changed) {
        renderSectionAlt(longVal, longVal2, floatVal, action, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature, List list, int idx, Offset offset) {
        presetsInfoFeature.applyCountExtra(((Number) list.get(idx)).intValue(), ComposeUnits.offsetUnbox(offset));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureAlt(StoragePresetsFeature presetsInfoFeature, List list, int idx, boolean flag) {
        if (!flag) {
            presetsInfoFeature.applyCount(((Number) list.get(idx)).intValue());
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(InventoryPreset inventoryPreset, int idx, Composer composer, int changed) {
        renderSectionAlt(inventoryPreset, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentFallback(StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "Done";
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text = "Done";
                item = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) (presetsInfoFeature)).updateStateScoped(); return kotlin.Unit.INSTANCE; });
                str = text;
                Object kFunction = item;
                composer.updateRememberedValue(kFunction);
                item = kFunction;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, "check", ButtonStyleVariant.Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(InventoryPreset inventoryPreset, int idx, Composer composer, int changed) {
        renderSectionPrimary(inventoryPreset, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(InventoryPreset inventoryPreset, String str, int idx, Composer composer, int changed) {
        renderSectionAlt(inventoryPreset, str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(InventoryPreset inventoryPreset, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            renderSectionItem(inventoryPreset.getId(), inventoryPreset.getName(), composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(StoragePresetsFeature presetsInfoFeature, InventoryPreset inventoryPreset, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str;
            if (presetsInfoFeature.isUiStateLocal()) {
                str = "Press a key, Esc clears";
            } else {
                label41: {
                    Keybind key = inventoryPreset.getKey();
                    if (key != null) {
                        str = key.getText();
                        if (str != null) {
                            break label41;
                        }
                    }
                    str = "None";
                }
            }
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text = str;
                item = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) (presetsInfoFeature)).updateStateExtra(); return kotlin.Unit.INSTANCE; });
                str = text;
                Object kFunction = item;
                composer.updateRememberedValue(kFunction);
                item = kFunction;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, "keyboard", presetsInfoFeature.isUiStateLocal() ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary, false, composer, 3072, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureAlt(StoragePresetsFeature presetsInfoFeature, boolean flag) {
        presetsInfoFeature.applyEnabledPrimary(flag);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentEntry(InventoryPreset inventoryPreset, StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            byte sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            Composer composer3 = composer;
            composer.startReplaceGroup(-1104457160);
            Pair[] pairs = new Pair[] { TuplesKt.to(false, "Full inventory"), TuplesKt.to(true, "Hotbar") };
            for (Pair pair : CollectionsKt.listOf(pairs)) {
                boolean flag = (Boolean) pair.component1();
                String str = (String) pair.component2();
                String text = str;
                boolean changed = composer3.changed(flag);
                Object obj = composer3.rememberedValue();
                Object item;
                if (!changed && obj != Composer.Companion.getEmpty()) {
                    item = obj;
                } else {
                    item = ((kotlin.jvm.functions.Function0) () -> InventoryPresetsView.onPresetsInfoFeatureAlt(presetsInfoFeature, flag));
                    text = str;
                    Function0 action = (Function0) item;
                    composer3.updateRememberedValue(action);
                    item = action;
                }
                NebulaUiPrimitives.renderSection(text, (Function0) item, null, null, inventoryPreset.isHotbarOnly() == flag ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary, false, composer3, 0, 44);
            }
            composer3.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onOffsetArray(Offset[] offsets, LayoutCoordinates layoutCoordinates) {
        long val = LayoutCoordinatesKt.positionInRoot(layoutCoordinates);
        float amount = 0.0F;
        long val2 = ComposeUiReflectBridge.LayoutCoordinates_getSize_YbymL2g(layoutCoordinates);
        float amount2 = (float) ((int) (val2 & 4294967295L));
        long val3 = (long) Float.floatToRawIntBits(amount);
        long val4 = (long) Float.floatToRawIntBits(amount2);
        offsets[0] = ComposeUnits.offsetBox(ComposeUnits.offsetPlus(val, ComposeUnits.offset(val3 << 32 | val4 & 4294967295L)));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureExtra(StoragePresetsFeature presetsInfoFeature, Offset[] offsets) {
        presetsInfoFeature.applyTimestamp(ComposeUnits.offsetUnbox(offsets[0]));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(Offset[] offsets, StoragePresetsFeature presetsInfoFeature, InventoryPreset inventoryPreset, SnapshotStateList snapshotStateList, Composer composer, int idx) {
        String str = null;
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Modifier Companion = Modifier.Companion;
            boolean flag = composer.changedInstance(offsets);
            boolean matched = false;
            Object obj = composer.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Modifier modifier = Companion;
                item = ((kotlin.jvm.functions.Function1) layoutCoordinates -> InventoryPresetsView.onOffsetArray(offsets, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates));
                Companion = modifier;
                Function1 callback = (Function1) item;
                composer.updateRememberedValue(callback);
                item = callback;
            }
            Modifier modifier2 = OnGloballyPositionedModifierKt.onGloballyPositioned(Companion, (Function1) item);
            sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            label42: {
                PresetCategory presetCategory = presetsInfoFeature.getUiStatePrimary().resolveText(inventoryPreset.getCategory());
                if (presetCategory != null) {
                    str = presetCategory.getName();
                    if (str != null) {
                        break label42;
                    }
                }
                str = "None";
            }
            boolean changed = composer.changedInstance(offsets);
            item = ComposeStateUtils.remember(composer, changed, () -> ((kotlin.jvm.functions.Function0) () -> InventoryPresetsView.onPresetsInfoFeatureExtra(presetsInfoFeature, offsets)));
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, "folder-open", null, !snapshotStateList.isEmpty(), composer, 3072, 20);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature, InventoryPreset inventoryPreset, boolean flag) {
        presetsInfoFeature.applyLabelPending(inventoryPreset.getId());
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentPrimaryAlt(InventoryPreset inventoryPreset, StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            boolean isPinned = inventoryPreset.isPinned();
            boolean flag = composer.changedInstance(inventoryPreset);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> (Function1) (boolVal -> InventoryPresetsView.onPresetsInfoFeature(presetsInfoFeature, inventoryPreset, ((java.lang.Boolean) boolVal).booleanValue())));
            NebulaUiPrimitives.renderSection(isPinned, (Function1) remembered, null, false, composer, 0, 12);
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(12);
            long sp2 = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Shown beside your inventory", null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 1, 0, null, body_style, composer, 24582, 24624, 112618);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureSecondary(StoragePresetsFeature presetsInfoFeature, InventoryPreset inventoryPreset) {
        presetsInfoFeature.applyLabelActive(inventoryPreset.getId());
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeaturePrimary(StoragePresetsFeature presetsInfoFeature, InventoryPreset inventoryPreset) {
        presetsInfoFeature.applyLabel(inventoryPreset.getId());
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondaryAlt(InventoryPreset inventoryPreset, StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Modifier modifier = ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getFACTOR());
            byte sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String str = "Duplicate";
            boolean flag = composer.changedInstance(inventoryPreset);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text = "Duplicate";
                item = ((kotlin.jvm.functions.Function0) () -> InventoryPresetsView.onPresetsInfoFeatureSecondary(presetsInfoFeature, inventoryPreset));
                str = text;
                Function0 action = (Function0) item;
                composer.updateRememberedValue(action);
                item = action;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), "copy", null, false, composer, 3078, 48);
            str = "Delete";
            flag = composer.changedInstance(inventoryPreset);
            obj = composer.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text2 = "Delete";
                item = ((kotlin.jvm.functions.Function0) () -> InventoryPresetsView.onPresetsInfoFeaturePrimary(presetsInfoFeature, inventoryPreset));
                str = text2;
                Function0 action2 = (Function0) item;
                composer.updateRememberedValue(action2);
                item = action2;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), "trash-2", ButtonStyleVariant.Danger, false, composer, 27654, 32);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondaryExtra(InventoryPreset inventoryPreset, int idx, Composer composer, int changed) {
        renderSectionSecondary(inventoryPreset, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondary(String str, Function2 block, int idx, Composer composer, int changed) {
        renderSectionExtra(str, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentEntry(long longVal, long longVal2, int idx, Composer composer, int changed) {
        renderSectionSecondary(longVal, longVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureSecondaryAlt(StoragePresetsFeature presetsInfoFeature, InventoryPreset inventoryPreset) {
        presetsInfoFeature.applyLabelPrimaryAlt(inventoryPreset.getId(), null);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureAlt(StoragePresetsFeature presetsInfoFeature, InventoryPreset inventoryPreset, PresetCategory presetCategory) {
        presetsInfoFeature.applyLabelPrimaryAlt(inventoryPreset.getId(), presetCategory.getId());
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentItem(InventoryPreset inventoryPreset, StoragePresetsFeature presetsInfoFeature, ColumnScope columnScope, Composer composer, int idx) {
        return InventoryPresetsViewComponents.composeContentItem(inventoryPreset, presetsInfoFeature, columnScope, composer, idx);
    }

    public static final Unit composeContentPrimary(long longVal, long longVal2, int idx, Composer composer, int changed) {
        renderSectionSecondary(longVal, longVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onGraphicsLayerScope(GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(StoragePresetsFeature.INSTANCE.getUiStateParsed().getEditor());
        graphicsLayerScope.setClip(true);
        return Unit.INSTANCE;
    }

    public static final Unit onPlaceable(Placeable placeable, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, 0, 0, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult resolveMeasureResultForCount(int idx, MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        int index2 = ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp((float) idx));
        Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints$Companion_fixed_JhjzzOo(Constraints.Companion, index2, ComposeUnits.constraintsMaxHeight(ComposeUnits.constraintsUnbox(constraints))));
        return ComposeLayout.layout(measureScope, MathKt.roundToInt((float) index2 * StoragePresetsFeature.INSTANCE.getUiStateParsed().getEditor()), placeable.getHeight(), null, ((kotlin.jvm.functions.Function1) placementScope -> InventoryPresetsView.onPlaceable(placeable, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    public static final Unit onPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature, InventoryPreset inventoryPreset, List list, int idx, boolean flag) {
        if (!flag && Objects.equals(presetsInfoFeature.getUiStateInitial(), inventoryPreset.getId())) {
            String id = inventoryPreset.getId();
            String uniqueId = ((SkyBlockPet) list.get(idx)).getUniqueId();
            String str = id;
            boolean matched = !Objects.equals(uniqueId, inventoryPreset.getPet());
            presetsInfoFeature.applyLabelSecondary(str, matched ? uniqueId : null);
            return Unit.INSTANCE;
        } else {
            return Unit.INSTANCE;
        }
    }

    public static final Unit composeContentPrimaryAlt(InventoryPreset inventoryPreset, String str, int idx, Composer composer, int changed) {
        renderSectionPrimary(inventoryPreset, str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentData(StoragePresetsFeature.TimestampHolder timestampHolder, long longVal, int idx, Composer composer, int changed) {
        renderSectionEntry(timestampHolder, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureExtra(StoragePresetsFeature presetsInfoFeature, StoragePresetsFeature.TimestampHolder timestampHolder, ItemIdentifierType itemIdentifierType) {
        presetsInfoFeature.applyCountSecondary(timestampHolder.getCount(), itemIdentifierType);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureEntry(StoragePresetsFeature presetsInfoFeature, StoragePresetsFeature.TimestampHolder timestampHolder) {
        presetsInfoFeature.applyCountAlt(timestampHolder.getCount(), PresetSlotMatchMode.ANY);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeaturePrimaryAlt(StoragePresetsFeature presetsInfoFeature, StoragePresetsFeature.TimestampHolder timestampHolder) {
        presetsInfoFeature.applyCountAlt(timestampHolder.getCount(), PresetSlotMatchMode.EMPTY);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(PresetSlot presetSlot, StoragePresetsFeature.TimestampHolder timestampHolder, StoragePresetsFeature presetsInfoFeature, ColumnScope columnScope, Composer composer, int idx) {
        return InventoryPresetsViewSections.composeContentExtra(presetSlot, timestampHolder, presetsInfoFeature, columnScope, composer, idx);
    }

    public static final Unit composeContentPrimaryExtra(StoragePresetsFeature.TimestampHolder timestampHolder, long longVal, int idx, Composer composer, int changed) {
        renderSectionEntry(timestampHolder, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final DisposableEffectResult computeDisposableEffectResult(StoragePresetsFeature presetsInfoFeature, DisposableEffectScope disposableEffectScope) {
        return new InventoryPresetsView.PresetNameEntry(presetsInfoFeature);
    }

    public static final Unit onPresetsInfoFeatureSecondary(StoragePresetsFeature presetsInfoFeature, String str, String str2) {
        presetsInfoFeature.applyLabelAlt(str, str2);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeaturePrimary(StoragePresetsFeature presetsInfoFeature) {
        presetsInfoFeature.requestFocusRefresh();
        return Unit.INSTANCE;
    }

    public static final Unit composeContentState(String str, String str2, int idx, Composer composer, int changed) {
        renderSectionItem(str, str2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentFallbackAlt(int idx, Composer composer, int changed) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onNames(StoragePresetStore storagePresetStore, boolean flag) {
        if (!flag) {
            storagePresetStore.processTarget();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtraAlt(int idx, Composer composer, int changed) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureSecondary(StoragePresetsFeature presetsInfoFeature) {
        presetsInfoFeature.applyLabelSecondary(null);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtraExtra(StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "chevron-left";
            String text = "All presets";
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text2 = "All presets";
                String text3 = "chevron-left";
                Function0 action = () -> InventoryPresetsView.onPresetsInfoFeatureSecondary(presetsInfoFeature);
                str = text3;
                text = text2;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = obj;
            }
            item = (Function0) item;
            byte sizeDp = 20;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            NebulaUiPrimitives.renderSectionAlt(str, text, (Function0) item, null, false, false, false, dpSize, ComposeUnits.dp((float) sizeDp), composer, 113246646, 120);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentEntry(StoragePresetStore storagePresetStore, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "chevron-left";
            String text = "Fold";
            boolean flag = composer.changedInstance(storagePresetStore);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text2 = "Fold";
                String text3 = "chevron-left";
                kotlin.jvm.functions.Function0 togglePinCollapsedRef = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetStore) storagePresetStore).processTarget(); return kotlin.Unit.INSTANCE; });
                str = text3;
                text = text2;
                composer.updateRememberedValue(togglePinCollapsedRef);
                item = togglePinCollapsedRef;
            }
            item = (Function0) item;
            byte sizeDp = 20;
            flag = false;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            flag = false;
            NebulaUiPrimitives.renderSectionAlt(str, text, (Function0) item, null, false, false, false, dpSize, ComposeUnits.dp((float) sizeDp), composer, 113246262, 120);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onPresetGroupHeader(InventoryPresetsView.PresetGroupHeader presetGroupHeader, StoragePresetsFeature presetsInfoFeature, boolean flag) {
        if (flag) {
            return Unit.INSTANCE;
        } else {
            switch ((Object) (presetGroupHeader)) {
               case zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder _ -> {
      presetsInfoFeature.applyLabelSecondary(presetGroupHeader.getPresetFilterLabel());
               }
               case zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView.PresetGroupHeader.PresetHolder _ -> {
      presetsInfoFeature.applyLabelAlt(presetGroupHeader.getPresetFilterLabel());
               }
               case null, default -> {
      throw new NoWhenBranchMatchedException();
               }
            }
            return Unit.INSTANCE;
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(StoragePresetStore storagePresetStore, List list, List list2, StoragePresetsFeature presetsInfoFeature, String str, Composer composer, int idx) {
        return InventoryPresetsViewComponents.composeContentExtra(storagePresetStore, list, list2, presetsInfoFeature, str, composer, idx);
    }

    public static final Unit composeContentAux(int idx, Composer composer, int changed) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimaryExtra(String str, int idx, Composer composer, int changed) {
        renderSectionPrimaryAlt(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureItem(StoragePresetsFeature presetsInfoFeature, String str) {
        presetsInfoFeature.applyLabelCached(str);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentHelper(String str, StoragePresetsFeature presetsInfoFeature, RowScope rowScope, Composer composer, int idx) {
        int index2 = idx;
        if ((idx & 6) == 0) {
            index2 = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index2 & 19) != 18, index2 & 1)) {
            String text = "Delete";
            boolean flag = composer.changed(str);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text2 = "Delete";
                item = ((kotlin.jvm.functions.Function0) () -> InventoryPresetsView.onPresetsInfoFeatureItem(presetsInfoFeature, str));
                text = text2;
                Function0 action = (Function0) item;
                composer.updateRememberedValue(action);
                item = action;
            }
            NebulaUiPrimitives.renderSection(text, (Function0) item, null, "trash-2", ButtonStyleVariant.Danger, false, composer, 27654, 36);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 0);
            text = "Done";
            flag = false;
            obj = composer.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                String text3 = "Done";
                item = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) (presetsInfoFeature)).updateStateFallback(); return kotlin.Unit.INSTANCE; });
                text = text3;
                Object kFunction = item;
                composer.updateRememberedValue(kFunction);
                item = kFunction;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(text, (Function0) item, null, null, ButtonStyleVariant.Primary, false, composer, 24582, 44);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureEntry(StoragePresetsFeature presetsInfoFeature, String str, boolean flag) {
        presetsInfoFeature.applyLabelExtra(str);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(String str, PresetCategory presetCategory, StoragePresetsFeature presetsInfoFeature, ColumnScope columnScope, Composer composer, int idx) {
        return InventoryPresetsViewSections.composeContentSecondary(str, presetCategory, presetsInfoFeature, columnScope, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentEntry(PresetCategory presetCategory, StoragePresetsFeature presetsInfoFeature, int idx, String str, Composer composer2, int changed) {
        if (composer2.shouldExecute((changed & 3) != 2, changed & 1)) {
            String name = presetCategory.getName();
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text = name;
                item = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) (presetsInfoFeature)).updateStateFallback(); return kotlin.Unit.INSTANCE; });
                name = text;
                Object kFunction = item;
                composer2.updateRememberedValue(kFunction);
                item = kFunction;
            } else {
                item = obj;
            }
            item = (Function0) item;
            String text2 = idx == 1 ? "1 preset" : idx + " presets";
            short mask = 400;
            NebulaUiPrimitives.renderSection(name, (Function0) item, null, text2, ComposeUnits.dp((float) mask), false, ComposableLambdaKt.rememberComposableLambda(-380169607, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> InventoryPresetsView.composeContentHelper(str, presetsInfoFeature, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(-1799964432, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> InventoryPresetsView.composeContentSecondary(str, presetCategory, presetsInfoFeature, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 14180352, 36);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondarySecondary(String str, int idx, Composer composer, int changed) {
        renderSectionPrimaryAlt(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final DisposableEffectResult computeDisposableEffectResultPrimary(StoragePresetsFeature presetsInfoFeature, DisposableEffectScope disposableEffectScope) {
        return new InventoryPresetsView.CategoryNameEntry(presetsInfoFeature);
    }

    public static final Unit onPresetsInfoFeaturePrimary(StoragePresetsFeature presetsInfoFeature, String str, String str2) {
        presetsInfoFeature.applyLabelFallback(str, str2);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureFallback(StoragePresetsFeature presetsInfoFeature) {
        presetsInfoFeature.requestFocusRefresh();
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimarySecondary(String str, String str2, int idx, Composer composer, int changed) {
        renderSectionPrimaryAlt(str, str2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final List resolveItemsForLabelPrimary(String str) {
        return resolveItemsForLabel(str);
    }

    public static final void processItems(List list, Modifier modifier, Composer composer, int idx) {
        renderSection(list, modifier, composer, idx);
    }

    public static final void processPresetGroupHeaderPrimary(InventoryPresetsView.PresetGroupHeader presetGroupHeader) {
        processPresetGroupHeader(presetGroupHeader);
    }

    public static final int transformCountPrimary(int idx, float floatVal, float floatVal2, int index) {
        return transformCount(idx, floatVal, floatVal2, index);
    }

    static {
        float factor = NebulaUiPrimitives.getFACTOR();
        float floatVal = 0.5F;
        COUNT = MathKt.roundToInt(ComposeUnits.dp(factor * floatVal + 0.0F));
        COUNT_PRIMARY = 10 + 6 * COUNT + 15;
    }


    public static final class PresetNameEntry implements DisposableEffectResult {

        public final StoragePresetsFeature presetsInfoFeature;

        public PresetNameEntry(StoragePresetsFeature presetsInfoFeature2) {
            this.presetsInfoFeature = presetsInfoFeature2;
        }

        @Override
        public void dispose() {
            this.presetsInfoFeature.unregisterFocusTarget("preset name");
        }
    }


    public static final class Holder implements PointerInputEventHandler {

        public static final InventoryPresetsView.Holder INSTANCE = new InventoryPresetsView.Holder();

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> InventoryPresetsView.Holder.onOffset((androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit onOffset(Offset offset) {
            return Unit.INSTANCE;
        }
    }

    public static final class FunctionHolder implements PointerInputEventHandler {

        public final Function0 function;

        public FunctionHolder(Function0 function2) {
            this.function = function2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> InventoryPresetsView.FunctionHolder.onFunction(this.function, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit onFunction(Function0 action, Offset offset) {
            action.invoke();
            return Unit.INSTANCE;
        }
    }

    public static final class ClosePresetSlotMenuRef extends FunctionReferenceImpl implements Function0 {

        public ClosePresetSlotMenuRef(Object obj) {
            super(0, obj, StoragePresetsFeature.class, "closePresetSlotMenu", "closePresetSlotMenu()V", 0);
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


    public static final class CategoryNameEntry implements DisposableEffectResult {

        public final StoragePresetsFeature presetsInfoFeature;

        public CategoryNameEntry(StoragePresetsFeature presetsInfoFeature2) {
            this.presetsInfoFeature = presetsInfoFeature2;
        }

        @Override
        public void dispose() {
            this.presetsInfoFeature.unregisterFocusTarget("category name");
        }
    }




    public static final class ClosePresetCategoryMenuRef extends FunctionReferenceImpl implements Function0 {

        public ClosePresetCategoryMenuRef(Object obj) {
            super(0, obj, StoragePresetsFeature.class, "closePresetCategoryMenu", "closePresetCategoryMenu()V", 0);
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




   public final static class PresetScrollMetrics {
      public final int count;
      public final float ratio;
      public final Integer index;

      public PresetScrollMetrics(int count2, float ratio2, Integer index2) {
         this.count = count2;
         this.ratio = ratio2;
         this.index = index2;
      }

      public final int getCount() {
         return this.count;
      }

      public final float getRatio() {
         return this.ratio;
      }

      public final Integer getIndex() {
         return this.index;
      }
   }

   public abstract static class PresetGroupHeader {
      public final String label;

      public PresetGroupHeader(String label2) {
         this.label = label2;
      }

      public final String getPresetFilterLabel() {
         return this.label;
      }

      public PresetGroupHeader(String str, DefaultConstructorMarker defaultMarker) {
         this(str);
      }

      public static final class PresetHolder extends InventoryPresetsView.PresetGroupHeader {
         public final InventoryPreset preset;
         @JvmField
         public static final int COUNT = InventoryPreset.COMPOSE_STABILITY;

         public PresetHolder(InventoryPreset preset2) {
            super(preset2.getId(), null);
            this.preset = preset2;
         }

         public final InventoryPreset getPreset() {
            return this.preset;
         }
      }

      public static final class PresetCategoryHolder extends InventoryPresetsView.PresetGroupHeader {
         public final PresetCategory presetCategory;
         @JvmField
         public static final int COUNT = PresetCategory.COMPOSE_STABILITY;

         public PresetCategoryHolder(PresetCategory presetCategory2) {
            super(presetCategory2.getId(), null);
            this.presetCategory = presetCategory2;
         }

         public final PresetCategory getPresetCategory() {
            return this.presetCategory;
         }
      }
   }

   public final static class PresetEmptyPrompt {
      public static final InventoryPresetsView.PresetEmptyPrompt INSTANCE = new InventoryPresetsView.PresetEmptyPrompt();
      public static Function3 function = ComposableLambdaKt.composableLambdaInstance(535437682, false, ((kotlin.jvm.functions.Function3) (str, composer, number) -> InventoryPresetsView.PresetEmptyPrompt.composeContent((java.lang.String) str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getFunction() {
         return function;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit composeContent(String str, Composer composer, int idx) {
         int index2 = idx;
         if ((idx & 6) == 0) {
            index2 = idx | (composer.changed(str) ? 4 : 2);
         }

         if (composer.shouldExecute((index2 & 19) != 18, index2 & 1)) {
            List list = InventoryPresetsView.resolveItemsForLabelPrimary(str);
            if (list.isEmpty()) {
               composer.startReplaceGroup(-284461182);
               String text = str == null ? "New captures your inventory as a preset." : "New captures your inventory into this category.";
               Modifier Companion = Modifier.Companion;
               byte sizeDp = 2;
               ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                  text,
                  ComposeLayout.paddingHVDefault(Companion, ComposeUnits.dp((float)sizeDp), 0.0F, 2),
                  ThemeColors.INSTANCE.onSurface(composer, 6),
                  null,
                  0L,
                  null,
                  null,
                  null,
                  0L,
                  null,
                  null,
                  0L,
                  0,
                  false,
                  0,
                  0,
                  null,
                  StorageOverlayView.getTextStyleSecondary(),
                  composer,
                  48,
                  0,
                  131064
               );
               composer.endReplaceGroup();
            } else {
               composer.startReplaceGroup(-840450564);
               InventoryPresetsView.processItems(list, ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), composer, 48);
               composer.endReplaceGroup();
            }
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
