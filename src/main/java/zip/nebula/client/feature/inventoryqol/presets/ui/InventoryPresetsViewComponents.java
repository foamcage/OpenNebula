package zip.nebula.client.feature.inventoryqol.presets.ui;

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
import kotlin.reflect.KFunction;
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

/** Extracted helper routines for {@link InventoryPresetsView}. */
final class InventoryPresetsViewComponents {
    private InventoryPresetsViewComponents() {}

    static Unit composeContentExtra(StoragePresetStore storagePresetStore, List list, List list2, StoragePresetsFeature presetsInfoFeature, String str, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(str) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            List list3;
            if (str != null) {
                Iterable iterable = storagePresetStore.resolveItems(str);
                Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    InventoryPreset inventoryPreset = (InventoryPreset) item;
                    list4.add(new InventoryPresetsView.PresetGroupHeader.PresetHolder(inventoryPreset));
                }
                list3 = (List) list4;
            } else {
                Iterable iterable2 = list;
                Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                for (Object item2 : iterable2) {
                    PresetCategory presetCategory = (PresetCategory) item2;
                    list5.add(new InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder(presetCategory));
                }
                Collection collection = (List) list5;
                iterable2 = list2;
                Collection collection2 = collection;
                list5 = new ArrayList();
                for (Object item3 : iterable2) {
                    InventoryPreset inventoryPreset2 = (InventoryPreset) item3;
                    if (inventoryPreset2.isPinned()) {
                        list5.add(item3);
                    }
                }
                iterable2 = (List) list5;
                list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                for (Object item4 : iterable2) {
                    InventoryPreset inventoryPreset3 = (InventoryPreset) item4;
                    list5.add(new InventoryPresetsView.PresetGroupHeader.PresetHolder(inventoryPreset3));
                }
                list3 = CollectionsKt.plus(collection2, (List) list5);
            }
            List list6 = list3;
            byte sizeDp = 0;
            Modifier Companion = Modifier.Companion;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            Composer composer3 = composer;
            if (list6.isEmpty()) {
                composer.startReplaceGroup(-2004501340);
                Modifier Companion2 = Modifier.Companion;
                byte sizeDp2 = 2;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("No presets here yet.", ComposeLayout.paddingHVDefault(Companion2, ComposeUnits.dp((float) sizeDp2), 0.0F, 2), ThemeColors.INSTANCE.onSurface(composer, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, StorageOverlayView.getTextStyleSecondary(), composer, 54, 0, 131064);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2009884074);
                composer.endReplaceGroup();
            }
            composer.startReplaceGroup(-2004496498);
            for (InventoryPresetsView.PresetGroupHeader presetGroupHeader : ((Iterable<InventoryPresetsView.PresetGroupHeader>)(list6))) {
                Modifier Companion3 = Modifier.Companion;
                Pair pair = TuplesKt.to("pinned", presetGroupHeader.getPresetFilterLabel());
                boolean changed = composer3.changedInstance(presetGroupHeader);
                boolean matched = false;
                Object obj = composer3.rememberedValue();
                byte sizeDp3 = 0;
                Object item5;
                if (!changed && obj != Composer.Companion.getEmpty()) {
                    item5 = obj;
                } else {
                    Pair pair2 = pair;
                    Modifier modifier2 = Companion3;
                    Function1 callback = boolVal -> InventoryPresetsView.onPresetGroupHeader(presetGroupHeader, presetsInfoFeature, ((java.lang.Boolean) boolVal).booleanValue());
                    Companion3 = modifier2;
                    pair = pair2;
                    composer3.updateRememberedValue(callback);
                    item5 = callback;
                }
                Modifier modifier3 = StorageOverlayView.transformModifierAlt(Companion3, pair, (Function1) item5);
                sizeDp3 = 0;
                Alignment topStart = Alignment.Companion.getTopStart();
                matched = false;
                MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer3, measurePolicy2, modifier3);
                InventoryPresetsView.renderSection(presetGroupHeader, false, 0.0F, false, true, composer3, 24576, 14);
                composer3.endNode();
            }
            composer3.endReplaceGroup();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSection(RowScope rowScope, InventoryPreset inventoryPreset, boolean flag, long longVal, boolean flag2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(629610930);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(rowScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(inventoryPreset) : composer2.changedInstance(inventoryPreset)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(longVal) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changed(flag2) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if (flag2 && inventoryPreset.isPinned()) {
                composer2.startReplaceGroup(617171733);
                Painter painter = ComposeImageResources.rememberIconPainter("pin", composer2, 6);
                Modifier Companion = Modifier.Companion;
                byte sizeDp = 6;
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Pinned", ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp)), ThemeColors.INSTANCE.onSurface(composer2, 6), composer2, 432 | Painter.$stable, 0);
                Modifier Companion2 = Modifier.Companion;
                sizeDp = 3;
                SpacerKt.Spacer(ComposeLayout.width(Companion2, ComposeUnits.dp((float) sizeDp)), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(617320688);
                composer2.endReplaceGroup();
            }
            String name = inventoryPreset.getName();
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Object textStylePrimary = StorageOverlayView.getTextStylePrimary();
            byte sizeDp2 = 4;
            boolean matched = false;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 24;
            matched = false;
            MarqueeTextWidget.renderSection(name, flag, modifier, ((TextStyle) textStylePrimary), longVal, 0L, null, dpSize, ComposeUnits.dp((float) sizeDp2), composer2, 113246208 | 112 & index >> 3 | 57344 & index << 3, 96);
            Keybind key = inventoryPreset.getKey();
            if (key == null) {
                composer2.startReplaceGroup(617471192);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(617471193);
                Modifier Companion3 = Modifier.Companion;
                byte sizeDp3 = 3;
                SpacerKt.Spacer(ComposeLayout.width(Companion3, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
                InventoryPresetsView.renderSection(key.getText(), composer2, 0);
                composer2.endReplaceGroup();
            }
            if (flag2) {
                composer2.startReplaceGroup(617577988);
                Modifier Companion4 = Modifier.Companion;
                sizeDp2 = 2;
                matched = false;
                SpacerKt.Spacer(ComposeLayout.width(Companion4, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
                name = "pencil";
                String str = "Edit";
                Pair pair = TuplesKt.to("edit", inventoryPreset.getId());
                matched = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(inventoryPreset);
                Object obj = composer2.rememberedValue();
                if (!matched && obj != Composer.Companion.getEmpty()) {
                    textStylePrimary = obj;
                } else {
                    Pair pair2 = pair;
                    String text = "Edit";
                    String text2 = "pencil";
                    Object action = (kotlin.jvm.functions.Function0) (() -> InventoryPresetsView.onPreset(inventoryPreset));
                    name = text2;
                    str = text;
                    pair = pair2;
                    composer2.updateRememberedValue(action);
                    textStylePrimary = ((action));
                }
                InventoryPresetsView.renderSectionAlt(name, str, pair, (kotlin.jvm.functions.Function0)(textStylePrimary), composer2, 54);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(617712528);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContent(rowScope, inventoryPreset, flag, longVal, flag2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1235351450);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            if (StoragePresetsFeature.INSTANCE.isUiStateFallback()) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            IntRect overlayBounds = StoragePresetsFeature.INSTANCE.getOverlayBounds();
            int index = overlayBounds.getLeft() - 4 - 6;
            if (index < 84) {
                ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
                if (scopeUpdateScope2 != null) {
                    scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentPrimary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            int index2 = Math.min(168, index);
            int index3 = overlayBounds.getBottom() - overlayBounds.getTop();
            StoragePresetStore uiStatePrimary = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
            PresetCategory presetCategory = uiStatePrimary.resolveText(uiStatePrimary.getTextPrimary());
            Modifier modifier = StorageOverlayView.transformModifier(Modifier.Companion, composer2, 6);
            float dpSize = ComposeUnits.dp((float) index2);
            modifier = ClipKt.clip(ComposeLayout.sizeWH(modifier, dpSize, ComposeUnits.dp((float) index3)), StorageOverlayView.getCORNER_SHAPE());
            byte sizeDp = 6;
            modifier = InventoryPanelModifiers.inventoryPanelBackground(modifier, ComposeUnits.dp((float) sizeDp), composer2, 48);
            double value = 0.5;
            modifier = ComposeGraphics.border(modifier, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), StorageOverlayView.getCORNER_SHAPE());
            sizeDp = 4;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp3 = 12;
            Modifier modifier4 = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp3));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (presetCategory != null) {
                composer2.startReplaceGroup(-2070705022);
                StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-908590626, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentAlt(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                modifier = Modifier.Companion;
                byte sizeDp4 = 1;
                SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp4)), composer2, 6);
                String name = presetCategory.getName();
                Modifier modifier6 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
                TextStyle textStylePrimary = StorageOverlayView.getTextStylePrimary();
                int index4 = ComposeGraphics.textOverflowEllipsis();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, modifier6, color, null, 0L, null, null, null, 0L, null, null, 0L, index4, false, 1, 0, null, textStylePrimary, composer2, 0, 24960, 110584);
                StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-1566262265, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContent(presetCategory, StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-2070198730);
                Modifier modifier7 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                TextStyle textStylePrimary2 = StorageOverlayView.getTextStylePrimary();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Presets", modifier7, color2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStylePrimary2, composer2, 6, 24576, 114680);
                StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-560731147, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentPrimaryAlt(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                composer2.endReplaceGroup();
            }
            StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-266491623, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentSecondary(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
            composer2.endNode();
            modifier = Modifier.Companion;
            sizeDp3 = 2;
            SpacerKt.Spacer(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
            InventoryPresetsView.renderSection(presetCategory != null ? presetCategory.getId() : null, ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), InventoryPresetsView.PresetEmptyPrompt.INSTANCE.getFunction(), composer2, 384);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope3 = composer2.endRestartGroup();
        if (scopeUpdateScope3 != null) {
            scopeUpdateScope3.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentSecondaryAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(String str, String str2, Object obj, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1356579306);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(obj) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            byte sizeDp = 0;
            boolean flag = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            remembered = Modifier.Companion;
            sizeDp = 10;
            flag = false;
            remembered = ClipKt.clip(ComposeLayout.size((Modifier) remembered, ComposeUnits.dp((float) sizeDp)), StorageOverlayView.getCORNER_SHAPE_SECONDARY());
            long val;
            if (InventoryPresetsView.matchesSnakeMessagePrimary(state)) {
                composer2.startReplaceGroup(1997355176);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1997356129);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            remembered = ComposeInteraction.hoverable(ComposeGraphics.backgroundDefault((Modifier) remembered, val, null, 2), mutableInteractionSource2, false, 2);
            Object item = obj;
            flag = (index & 7168) == 2048;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item2;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier = (Modifier) remembered;
                Function1 callback = boolVal -> InventoryPresetsView.onFunction(action, ((java.lang.Boolean) boolVal).booleanValue());
                remembered = modifier;
                item = obj;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            }
            Modifier modifier2 = ComposeInteraction.pointerHoverIcon(StorageOverlayView.transformModifierAlt((Modifier) remembered, item, (Function1) item2), PointerIcon.Companion.getHand(), false, 2);
            Alignment center = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            remembered = ComposeImageResources.rememberIconPainter(str, composer2, 14 & index);
            item2 = Modifier.Companion;
            byte sizeDp3 = 6;
            item2 = ComposeLayout.size((Modifier) item2, ComposeUnits.dp((float) sizeDp3));
            long val2;
            if (InventoryPresetsView.matchesSnakeMessagePrimary(state)) {
                composer2.startReplaceGroup(-1637674117);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color2;
            } else {
                composer2.startReplaceGroup(-1637673187);
                long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            }
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc((Painter) remembered, str2, (Modifier) item2, val2, composer2, 384 | Painter.$stable | 112 & index, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentAlt(str, str2, obj, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionEntry(StoragePresetsFeature.TimestampHolder timestampHolder, long longVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1116730823);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(timestampHolder) : composer2.changedInstance(timestampHolder)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        label65: {
            if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
                String uiStateInitial = StoragePresetsFeature.INSTANCE.getUiStateInitial();
                if (uiStateInitial == null) {
                    break label65;
                }
                String str = uiStateInitial;
                StoragePresetStore uiStatePrimary = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
                byte sizeDp = 0;
                InventoryPreset inventoryPreset = uiStatePrimary.resolveTextPrimary(str);
                if (inventoryPreset == null) {
                    break label65;
                }
                InventoryPreset inventoryPreset2 = inventoryPreset;
                PresetSlot slotOrAny = inventoryPreset2.getSlotOrAny(timestampHolder.getCount());
                CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
                sizeDp = 0;
                Object obj = composer2.consume(localDensity);
                Density density = (Density) obj;
                sizeDp = 20;
                float pxValue = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) sizeDp));
                long timestamp = timestampHolder.getTimestamp();
                long val = longVal;
                float amount = pxValue;
                Object cachedValue = composer2.rememberedValue();
                Object item;
                if (cachedValue == Composer.Companion.getEmpty()) {
                    long val2 = timestamp;
                    KFunction closePresetSlotMenuRef = new InventoryPresetsView.ClosePresetSlotMenuRef(StoragePresetsFeature.INSTANCE);
                    timestamp = val2;
                    val = longVal;
                    amount = pxValue;
                    composer2.updateRememberedValue(closePresetSlotMenuRef);
                    item = closePresetSlotMenuRef;
                } else {
                    item = cachedValue;
                }
                InventoryPresetsView.renderSectionAlt(timestamp, val, amount, (Function0) item, ComposableLambdaKt.rememberComposableLambda(237705875, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> InventoryPresetsView.composeContentExtra(slotOrAny, timestampHolder, StoragePresetsFeature.INSTANCE, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576 | 112 & index);
            } else {
                composer2.skipToGroupEnd();
            }
            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
                scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentPrimaryExtra(timestampHolder, longVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }
            return;
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentData(timestampHolder, longVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionSecondary(long longVal, long longVal2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(206020630);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(longVal) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal2) ? 32 : 16;
        }
        label59: {
            if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
                String uiStateInitial = StoragePresetsFeature.INSTANCE.getUiStateInitial();
                if (uiStateInitial == null) {
                    break label59;
                }
                String str = uiStateInitial;
                StoragePresetStore uiStatePrimary = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
                InventoryPreset inventoryPreset = uiStatePrimary.resolveTextPrimary(str);
                if (inventoryPreset == null) {
                    break label59;
                }
                InventoryPreset inventoryPreset2 = inventoryPreset;
                CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
                int index2 = 0;
                Object obj = composer2.consume(localDensity);
                Density density = (Density) obj;
                index2 = InventoryPresetsView.COUNT;
                float pxValue = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) index2));
                long val = longVal;
                long val2 = longVal2;
                float amount = pxValue;
                Object cachedValue = composer2.rememberedValue();
                Object item;
                if (cachedValue == Composer.Companion.getEmpty()) {
                    KFunction closePresetCategoryMenuRef = new InventoryPresetsView.ClosePresetCategoryMenuRef(StoragePresetsFeature.INSTANCE);
                    val = longVal;
                    val2 = longVal2;
                    amount = pxValue;
                    composer2.updateRememberedValue(closePresetCategoryMenuRef);
                    item = closePresetCategoryMenuRef;
                } else {
                    item = cachedValue;
                }
                InventoryPresetsView.renderSectionAlt(val, val2, amount, (Function0) item, ComposableLambdaKt.rememberComposableLambda(826648010, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> InventoryPresetsView.composeContentItem(inventoryPreset2, StoragePresetsFeature.INSTANCE, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576 | 14 & index | 112 & index);
            } else {
                composer2.skipToGroupEnd();
            }
            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
                scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentPrimary(longVal, longVal2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }
            return;
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentEntry(longVal, longVal2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(InventoryPreset inventoryPreset, String str, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1701104861);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(inventoryPreset) : composer2.changedInstance(inventoryPreset)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = InventoryPresetsView.transformModifier(Modifier.Companion, 199);
            byte sizeDp = 0;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, top, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier Companion = Modifier.Companion;
            short mask = 190;
            byte sizeDp2 = 0;
            Modifier modifier3 = ComposeLayout.verticalScroll(StorageOverlayView.updateComposeState(ComposeLayout.width(Companion, ComposeUnits.dp((float) mask)), inventoryPreset.getId(), composer2, 6), ScrollKt.rememberScrollState(0, composer2, 0, 1), false, null, false, 14);
            sizeDp2 = 3;
            boolean flag = false;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 48;
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            int index2 = 112 & sizeDp3 << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            InventoryPresetsView.renderSectionAlt(inventoryPreset, composer2, InventoryPreset.COMPOSE_STABILITY | 14 & index);
            InventoryPresetsView.renderSectionSecondary(inventoryPreset, composer2, InventoryPreset.COMPOSE_STABILITY | 14 & index);
            InventoryPresetsView.renderSectionPrimary(inventoryPreset, str, composer2, InventoryPreset.COMPOSE_STABILITY | 14 & index | 112 & index);
            composer2.endNode();
            Companion = Modifier.Companion;
            byte sizeDp4 = 9;
            Modifier modifier5 = ComposeLayout.fillMaxHeight(ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp4)), 0.0F, 1);
            Alignment center = Alignment.Companion.getCenter();
            sizeDp3 = 54;
            flag = false;
            measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
            index2 = 112 & sizeDp3 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            Companion = Modifier.Companion;
            double value = 0.5;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxHeight(ComposeLayout.width(Companion, ComposeUnits.dp((float) value + 0.0F)), 0.0F, 1), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentExtra(inventoryPreset, str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionPrimary(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1793258012);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(inventoryPreset) : composer2.changedInstance(inventoryPreset)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 16;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStylePrimary = StorageOverlayView.getTextStylePrimary();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Editing", null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStylePrimary, composer2, 6, 24576, 114682);
            modifier = Modifier.Companion;
            byte sizeDp2 = 4;
            SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            String name = inventoryPreset.getName();
            long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
            TextStyle textStyle = StorageOverlayView.getTextStyle();
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, color2, null, 0L, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, textStyle, composer2, 0, 24960, 110586);
            modifier = Modifier.Companion;
            sizeDp2 = 4;
            SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            String str = inventoryPreset.isHotbarOnly() ? "Hotbar preset" : "Full preset";
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStyleSecondary = StorageOverlayView.getTextStyleSecondary();
            int index3 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier4, color3, null, 0L, null, null, null, 0L, null, null, 0L, index3, false, 1, 0, null, textStyleSecondary, composer2, 0, 24960, 110584);
            StorageOverlayView.renderSectionPrimary(composer2, 0);
            modifier = Modifier.Companion;
            sizeDp2 = 3;
            SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-1514884711, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentFallback(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentPrimary(inventoryPreset, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit composeContentItem(InventoryPreset inventoryPreset, StoragePresetsFeature presetsInfoFeature, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String str = "No category";
            boolean flag = inventoryPreset.getCategory() == null;
            boolean matched = false;
            boolean changed = composer.changedInstance(inventoryPreset);
            Object obj = composer.rememberedValue();
            Object item;
            if (!changed && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                boolean matched2 = false;
                boolean matched3 = flag;
                String text = "No category";
                Function0 action = () -> InventoryPresetsView.onPresetsInfoFeatureSecondaryAlt(presetsInfoFeature, inventoryPreset);
                str = text;
                flag = matched3;
                matched = matched2;
                composer.updateRememberedValue(action);
                item = action;
            }
            StorageOverlayView.renderSection(str, flag, matched, (Function0) item, composer, 6, 4);
            for (PresetCategory presetCategory : ((Iterable<PresetCategory>)(presetsInfoFeature.getUiStatePrimary().getSecondaryObservableList()))) {
                str = presetCategory.getName();
                flag = Objects.equals(inventoryPreset.getCategory(), presetCategory.getId());
                matched = false;
                boolean matched4 = composer.changedInstance(inventoryPreset) | composer.changedInstance(presetCategory);
                Object cachedValue = composer.rememberedValue();
                if (!matched4 && cachedValue != Composer.Companion.getEmpty()) {
                    item = cachedValue;
                } else {
                    boolean matched5 = false;
                    boolean matched6 = flag;
                    String text2 = str;
                    Function0 action2 = () -> InventoryPresetsView.onPresetsInfoFeatureAlt(presetsInfoFeature, inventoryPreset, presetCategory);
                    str = text2;
                    flag = matched6;
                    matched = matched5;
                    composer.updateRememberedValue(action2);
                    item = action2;
                }
                StorageOverlayView.renderSection(str, flag, matched, (Function0) item, composer, 0, 4);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionSecondary(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1732369427);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(inventoryPreset) : composer2.changedInstance(inventoryPreset)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            SnapshotStateList secondaryObservableList = StoragePresetsFeature.INSTANCE.getUiStatePrimary().getSecondaryObservableList();
            byte sizeDp = 0;
            Object obj = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Offset[] offsets = new Offset[] { ComposeUnits.offsetBox(ComposeUnits.offsetZero()) };
                composer2.updateRememberedValue(offsets);
                item = offsets;
            } else {
                item = obj;
            }
            Offset[] offsets2 = (Offset[]) item;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), StorageOverlayView.getCORNER_SHAPE_PRIMARY()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F), null, 2);
            double value = 0.5;
            item = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), StorageOverlayView.getCORNER_SHAPE_PRIMARY());
            byte sizeDp3 = 5;
            sizeDp = 0;
            Modifier modifier = ComposeLayout.paddingAll((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            sizeDp = 3;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            InventoryPresetsView.renderSectionExtra("Name", ComposableLambdaKt.rememberComposableLambda(1973289919, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentExtra(inventoryPreset, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            InventoryPresetsView.renderSectionExtra("Key", ComposableLambdaKt.rememberComposableLambda(327722024, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentSecondary(StoragePresetsFeature.INSTANCE, inventoryPreset, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            InventoryPresetsView.renderSectionExtra("Type", ComposableLambdaKt.rememberComposableLambda(-423827129, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentEntry(inventoryPreset, StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            InventoryPresetsView.renderSectionExtra("Category", ComposableLambdaKt.rememberComposableLambda(-1175376282, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentAlt(offsets2, StoragePresetsFeature.INSTANCE, inventoryPreset, secondaryObservableList, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            InventoryPresetsView.renderSectionExtra("Pinned", ComposableLambdaKt.rememberComposableLambda(-1926925435, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentPrimaryAlt(inventoryPreset, StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(1506432784, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentSecondaryAlt(inventoryPreset, StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentSecondaryExtra(inventoryPreset, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
