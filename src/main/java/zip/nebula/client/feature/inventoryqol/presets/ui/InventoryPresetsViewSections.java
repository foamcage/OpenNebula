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
final class InventoryPresetsViewSections {
    private InventoryPresetsViewSections() {}

    static void renderSectionAlt(InventoryPreset inventoryPreset, Composer composer2, int idx) {
        Object obj = null;
        composer2 = composer2.startRestartGroup(-1433387529);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(inventoryPreset) : composer2.changedInstance(inventoryPreset)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            StoragePresetsFeature presetsInfoFeature;
            long val;
            Integer intVal;
            int index2;
            ItemStack stack;
            label178: {
                presetsInfoFeature = StoragePresetsFeature.INSTANCE;
                val = ThemeColors.INSTANCE.primary(composer2, 6);
                intVal = presetsInfoFeature.getUiStateCached() != null ? presetsInfoFeature.getUiStatePending() : null;
                StoragePresetsFeature.TimestampHolder uiStateFinal = presetsInfoFeature.getUiStateFinal();
                index2 = uiStateFinal != null ? uiStateFinal.getCount() : -1;
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    Inventory inventory = player.getInventory();
                    if (inventory != null) {
                        stack = inventory.getItem(8);
                        if (stack != null) {
                            break label178;
                        }
                    }
                }
                stack = ItemStack.EMPTY;
            }
            ItemStack stack2 = stack;
            Modifier Companion = Modifier.Companion;
            short mask = 190;
            Modifier modifier = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.width(Companion, ComposeUnits.dp((float) mask)), StorageOverlayView.getCORNER_SHAPE_PRIMARY()), ComposeGraphics.colorWithAlpha(val, 0.06F), null, 2);
            byte sizeDp = 1;
            Modifier modifier2 = ComposeGraphics.border(modifier, ComposeUnits.dp((float) sizeDp), val, StorageOverlayView.getCORNER_SHAPE_PRIMARY());
            sizeDp = 5;
            Modifier modifier3 = ComposeLayout.paddingAll(modifier2, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            Composer composer4 = composer2;
            composer2.startReplaceGroup(-239673951);
            Pair[] pairs = new Pair[] { TuplesKt.to(InventoryPresetsView.items, 4), TuplesKt.to(InventoryPresetsView.itemsPrimary, 0) };
            for (Pair pair : CollectionsKt.listOf(pairs)) {
                List list = (List) pair.component1();
                int index3 = ((Number) pair.component2()).intValue();
                Iterable iterable = list;
                boolean matched = false;
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    int index4 = ((Number) item).intValue();
                    list2.add(intVal != null && index4 == intVal ? PresetSlot.COMPANION.getPresetSlot() : inventoryPreset.getSlotOrAny(index4));
                }
                List list3 = (List) list2;
                iterable = list;
                matched = false;
                list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                int index5 = 0;
                for (Object item2 : iterable) {
                    int index6 = index5++;
                    if (index6 < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    int index7 = ((Number) item2).intValue();
                    if (index7 == 8) {
                        stack = stack2;
                    } else {
                        label129: {
                            PresetItemMatcher itemStack = ((PresetSlot) list3.get(index6)).getItem();
                            if (itemStack != null) {
                                stack = itemStack.getPreviewStack();
                                if (stack != null) {
                                    break label129;
                                }
                            }
                            stack = ItemStack.EMPTY;
                        }
                    }
                    list2.add(stack);
                }
                List list4 = (List) list2;
                Pair pair2 = TuplesKt.to("preset", CollectionsKt.first(list));
                int index8 = list.indexOf(index2);
                iterable = list3;
                Object item6 = null;
                Object item7 = null;
                Object item8 = null;
                Object item9 = null;
                int index9 = index8;
                Pair pair3 = pair2;
                byte sizeDp3 = 20;
                List list5 = list4;
                matched = false;
                list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item3 : iterable) {
                    label142: {
                        PresetSlot presetSlot = (PresetSlot) item3;
                        PresetItemMatcher itemStack2 = presetSlot.getItem();
                        if (itemStack2 != null) {
                            ItemIdentifierType matchMode = itemStack2.getMatchMode();
                            if (matchMode != null) {
                                obj = matchMode.getLabel();
                                break label142;
                            }
                        }
                        obj = null;
                    }
                    list2.add(obj);
                }
                List list6 = (List) list2;
                iterable = list3;
                matched = false;
                list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item4 : iterable) {
                    PresetSlot presetSlot2 = (PresetSlot) item4;
                    list2.add(presetSlot2.getRule() == PresetSlotMatchMode.EMPTY);
                }
                List list7 = (List) list2;
                iterable = list;
                matched = false;
                list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item5 : iterable) {
                    int index10 = ((Number) item5).intValue();
                    list2.add(index10 == 8);
                }
                List list8 = (List) list2;
                List list9 = list5;
                byte sizeDp4 = sizeDp3;
                pair2 = pair3;
                index8 = index9;
                Object item10 = item9;
                Object item11 = item8;
                Object item12 = item7;
                Object item13 = item6;
                List list10 = list6;
                List list11 = list7;
                List list12 = list8;
                byte sizeDp5 = 0;
                matched = composer4.changedInstance(list);
                Object cachedValue = composer4.rememberedValue();
                Object item14;
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    item14 = cachedValue;
                } else {
                    byte sizeDp6 = 0;
                    final StoragePresetsFeature captured6 = presetsInfoFeature;
                    Function2 block = (number, offset) -> InventoryPresetsView.onPresetsInfoFeature(captured6, list, KotlinReflectBridge.unboxInt(number), (androidx.compose.ui.geometry.Offset) offset);
                    list9 = list5;
                    sizeDp4 = sizeDp3;
                    pair2 = pair3;
                    index8 = index9;
                    item10 = item9;
                    item11 = item8;
                    item12 = item7;
                    item13 = item6;
                    list10 = list6;
                    list11 = list7;
                    list12 = list8;
                    sizeDp5 = sizeDp6;
                    composer4.updateRememberedValue(block);
                    item14 = block;
                }
                item14 = (Function2) item14;
                Object item15 = null;
                Object item16 = null;
                Object item17 = null;
                matched = composer4.changedInstance(list);
                cachedValue = composer4.rememberedValue();
                Object item18;
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    item18 = cachedValue;
                } else {
                    Object item19 = null;
                    Object item20 = null;
                    Object item21 = null;
                    Function2 block2 = (Function2) item14;
                    byte sizeDp7 = sizeDp5;
                    list8 = list12;
                    list7 = list11;
                    list6 = list10;
                    item6 = item13;
                    item7 = item12;
                    item8 = item11;
                    item9 = item10;
                    index9 = index8;
                    pair3 = pair2;
                    sizeDp3 = sizeDp4;
                    list5 = list9;
                    final StoragePresetsFeature captured7 = presetsInfoFeature;
                    Function2 block3 = (number, boolVal) -> InventoryPresetsView.onPresetsInfoFeatureAlt(captured7, list, KotlinReflectBridge.unboxInt(number), ((java.lang.Boolean) boolVal).booleanValue());
                    list9 = list5;
                    sizeDp4 = sizeDp3;
                    pair2 = pair3;
                    index8 = index9;
                    item10 = item9;
                    item11 = item8;
                    item12 = item7;
                    item13 = item6;
                    list10 = list6;
                    list11 = list7;
                    list12 = list8;
                    sizeDp5 = sizeDp7;
                    item14 = block2;
                    item15 = item21;
                    item16 = item20;
                    item17 = item19;
                    composer4.updateRememberedValue(block3);
                    item18 = block3;
                }
                StorageOverlayView.renderSection(list9, sizeDp4, pair2, index8, (List) item10, (List) item11, (List) item12, (Function1) item13, list10, list11, list12, sizeDp5, (Function2) item14, (OverlayActionCallbacks) item15, (Collection) item16, (Function1) item17, (Function2) item18, composer4, 24624, 0, 59616);
                if (index3 > 0) {
                    composer4.startReplaceGroup(-239648448);
                    Modifier Companion2 = Modifier.Companion;
                    matched = false;
                    SpacerKt.Spacer(ComposeLayout.height(Companion2, ComposeUnits.dp((float) index3)), composer4, 0);
                    composer4.endReplaceGroup();
                } else {
                    composer4.startReplaceGroup(1160862497);
                    composer4.endReplaceGroup();
                }
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentExtra(inventoryPreset, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionPrimary(InventoryPreset inventoryPreset, String str, Composer composer2, int idx) {
        String text = null;
        int index = 0;
        composer2 = composer2.startRestartGroup(-1401073585);
        int index2 = idx;
        if ((idx & 6) == 0) {
            index2 = idx | (((idx & 8) == 0 ? composer2.changed(inventoryPreset) : composer2.changedInstance(inventoryPreset)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index2 |= composer2.changed(str) ? 32 : 16;
        }
        if (composer2.shouldExecute((index2 & 19) != 18, index2 & 1)) {
            SkyBlockPet skyBlockPet = PetsFeature.INSTANCE.resolveContextForLabel(inventoryPreset.getPet());
            Iterable items2 = PetsFeature.INSTANCE.getItems();
            byte sizeDp = 0;
            Collection list = new ArrayList();
            byte sizeDp2 = 0;
            for (Object item : items2) {
                SkyBlockPet skyBlockPet2 = (SkyBlockPet) item;
                if (str.length() == 0 || StringsKt.contains(skyBlockPet2.getName(), str, true) || StringsKt.contains(skyBlockPet2.getCategory(), str, true) || StringsKt.contains(KotlinStdlib.replaceChar(skyBlockPet2.getTier(), '_', ' ', false, 4), str, true)) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            Modifier modifier = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), StorageOverlayView.getCORNER_SHAPE_PRIMARY()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F), null, 2);
            double value = 0.5;
            modifier = ComposeGraphics.border(modifier, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), StorageOverlayView.getCORNER_SHAPE_PRIMARY());
            byte sizeDp3 = 5;
            sizeDp = 0;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp3));
            sizeDp = 3;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            composer2.startReplaceGroup(-1830843440);
            modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp4 = 12;
            boolean matched = false;
            Modifier modifier4 = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp4));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            RowScope rowScope;
            label141: {
                rowScope = RowScopeInstance.INSTANCE;
                modifier = Modifier.Companion;
                byte sizeDp5 = 34;
                Modifier modifier6 = ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp5));
                long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
                TextStyle textStyleSecondary = StorageOverlayView.getTextStyleSecondary();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Pet", modifier6, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyleSecondary, composer2, 54, 24576, 114680);
                if (skyBlockPet != null) {
                    text = skyBlockPet.getName();
                    if (text != null) {
                        break label141;
                    }
                }
                text = inventoryPreset.getPet() != null ? "Not in the cache" : "None";
            }
            String text2 = text;
            Modifier modifier7 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            long val;
            if (skyBlockPet != null) {
                composer2.startReplaceGroup(-1620886400);
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(-1620885470);
                long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val = color3;
            }
            long val2 = val;
            TextStyle textStylePrimary = StorageOverlayView.getTextStylePrimary();
            int index3 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, modifier7, val2, null, 0L, null, null, null, 0L, null, null, 0L, index3, false, 1, 0, null, textStylePrimary, composer2, 0, 24960, 110584);
            composer2.endNode();
            if (list2.isEmpty()) {
                composer2.startReplaceGroup(-1830287797);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str.length() == 0 ? "Open your Pets menu once so Nebula knows your pets." : "No pets match.", null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, StorageOverlayView.getTextStyleSecondary(), composer2, 0, 0, 131066);
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1830043703);
                composer2.endReplaceGroup();
                Iterable iterable = list2;
                matched = false;
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item2 : iterable) {
                    SkyBlockPet skyBlockPet3 = (SkyBlockPet) item2;
                    list3.add(skyBlockPet3.getItemStack());
                }
                List list4 = (List) list3;
                Pair pair = TuplesKt.to("pets", inventoryPreset.getId());
                Object obj = null;
                Object item3 = null;
                Object item4 = null;
                Object item5 = null;
                Object item6 = null;
                Object item7 = null;
                Object item8 = null;
                byte sizeDp6 = -1;
                Pair pair2 = pair;
                byte sizeDp7 = 20;
                List list5 = list4;
                matched = false;
                int index4 = 0;
                Iterator it = list2.iterator();
                index = -1;
                while (it.hasNext()) {
                    Object item9 = it.next();
                    SkyBlockPet skyBlockPet4 = (SkyBlockPet) item9;
                    if (Objects.equals(skyBlockPet4.getUniqueId(), inventoryPreset.getPet())) {
                        index = index4;
                        break;
                    }
                    index4++;
                }
                int index5 = index;
                List list6 = list5;
                byte sizeDp8 = sizeDp7;
                pair = pair2;
                byte sizeDp9 = sizeDp6;
                Object item10 = item8;
                Object item11 = item7;
                Object item12 = item6;
                Object item13 = item5;
                Object item14 = item4;
                Object item15 = item3;
                Object item16 = obj;
                int index6 = index5;
                Object item17 = null;
                Object item18 = null;
                Object item19 = null;
                Object item20 = null;
                matched = ((index2 & 14) == 4 || (index2 & 8) != 0 && composer2.changedInstance(inventoryPreset)) | composer2.changedInstance(list2);
                Object cachedValue = composer2.rememberedValue();
                Object item21;
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    item21 = cachedValue;
                } else {
                    Object item22 = null;
                    Object item23 = null;
                    Object item24 = null;
                    Object item25 = null;
                    Function2 block = (number, boolVal) -> InventoryPresetsView.onPresetsInfoFeature(StoragePresetsFeature.INSTANCE, inventoryPreset, list2, KotlinReflectBridge.unboxInt(number), ((java.lang.Boolean) boolVal).booleanValue());
                    list6 = list5;
                    sizeDp8 = sizeDp7;
                    pair = pair2;
                    sizeDp9 = sizeDp6;
                    item10 = item8;
                    item11 = item7;
                    item12 = item6;
                    item13 = item5;
                    item14 = item4;
                    item15 = item3;
                    item16 = obj;
                    index6 = index5;
                    item17 = item25;
                    item18 = item24;
                    item19 = item23;
                    item20 = item22;
                    composer2.updateRememberedValue(block);
                    item21 = block;
                }
                StorageOverlayView.renderSection(list6, sizeDp8, pair, sizeDp9, (List) item10, (List) item11, (List) item12, (Function1) item13, (List) item14, (List) item15, (List) item16, index6, (Function2) item17, (OverlayActionCallbacks) item18, (Collection) item19, (Function1) item20, (Function2) item21, composer2, 27696, 0, 63456);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentPrimaryAlt(inventoryPreset, str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(InventoryPresetsView.PresetGroupHeader presetGroupHeader, boolean flag, float floatVal, boolean flag2, boolean flag3, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-148563040);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(presetGroupHeader) : composer2.changedInstance(presetGroupHeader)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(floatVal) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(flag2) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(flag3) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                flag = false;
            }
            if ((defaultFlags & 4) != 0) {
                floatVal = 0.0F;
            }
            if ((defaultFlags & 8) != 0) {
                flag2 = false;
            }
            if ((defaultFlags & 16) != 0) {
                flag3 = false;
            }
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            boolean matched = presetGroupHeader instanceof InventoryPresetsView.PresetGroupHeader.PresetHolder && Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateInitial(), presetGroupHeader.getPresetFilterLabel());
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 12;
            boolean matched2 = false;
            item = ZIndexModifierKt.zIndex(ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp)), flag ? 1.0F : 0.0F);
            matched2 = (index & 896) == 256;
            Object cachedValue = composer2.rememberedValue();
            short mask = 0;
            Object item2;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier = (Modifier) item;
                final float captured1 = floatVal;
                item2 = ((kotlin.jvm.functions.Function1) density -> InventoryPresetsView.resolveIntOffsetForRatio(captured1, (androidx.compose.ui.unit.Density) density));
                item = modifier;
                Function1 callback = (Function1) item2;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            }
            item = ClipKt.clip(OffsetKt.offset((Modifier) item, (Function1) item2), StorageOverlayView.getCORNER_SHAPE_SECONDARY());
            long val;
            if (flag) {
                composer2.startReplaceGroup(-1035138738);
                long color2 = ThemeColors.INSTANCE.surface(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            } else if (flag2) {
                composer2.startReplaceGroup(-1035136941);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorWithAlpha(color, 0.22F);
            } else if (matched) {
                composer2.startReplaceGroup(-1035135085);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorWithAlpha(color, 0.14F);
            } else if (InventoryPresetsView.matchesSnakeMessage(state)) {
                composer2.startReplaceGroup(-1035132813);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val = color3;
            } else {
                composer2.startReplaceGroup(-1035131093);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            item = ComposeGraphics.backgroundDefault((Modifier) item, val, null, 2);
            if (!flag && !flag2) {
                item2 = Modifier.Companion;
            } else {
                item2 = Modifier.Companion;
                double value = 0.5;
                item2 = ComposeGraphics.border((Modifier) item2, ComposeUnits.dp((float) value + 0.0F), color, StorageOverlayView.getCORNER_SHAPE_SECONDARY());
            }
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.hoverable(((Modifier) item).then((Modifier) item2), mutableInteractionSource2, false, 2), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 2;
            matched2 = false;
            Modifier modifier2 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask = 384;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            int index2 = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            switch ((Object) (presetGroupHeader)) {
               case zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder _ -> {
      composer2.startReplaceGroup(689969608);
      InventoryPresetsView.renderSection(rowScope, ((InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder) presetGroupHeader).getPresetCategory(), InventoryPresetsView.matchesSnakeMessage(state), !flag3, composer2, 14 & index2 | PresetCategory.COMPOSE_STABILITY << 3);
      composer2.endReplaceGroup();
               }
               case zip.nebula.client.feature.inventoryqol.presets.ui.InventoryPresetsView.PresetGroupHeader.PresetHolder _ -> {
      composer2.startReplaceGroup(-85669355);
      Float amount = StorageOverlayView.resolveFactorForEnabled(Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateIndexed(), presetGroupHeader.getPresetFilterLabel()), composer2, 0);
      item2 = ((InventoryPresetsView.PresetGroupHeader.PresetHolder) presetGroupHeader).getPreset();
      boolean matched3 = InventoryPresetsView.matchesSnakeMessage(state);
      long val2;
      if (amount != null) {
                        composer2.startReplaceGroup(689978426);
                        composer2.endReplaceGroup();
                        val2 = ComposeGraphics.colorWithAlpha(color, amount);
                    } else if (matched) {
                        composer2.startReplaceGroup(689979722);
                        composer2.endReplaceGroup();
                        val2 = color;
                    } else {
                        composer2.startReplaceGroup(689980495);
                        long color4 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                        composer2.endReplaceGroup();
                        val2 = color4;
                    }
      InventoryPresetsView.renderSection(rowScope, (InventoryPreset) item2, matched3, val2, !flag3, composer2, 14 & index2 | InventoryPreset.COMPOSE_STABILITY << 3);
      composer2.endReplaceGroup();
               }
               case null, default -> {
      composer2.startReplaceGroup(689968431);
      composer2.endReplaceGroup();
      throw new NoWhenBranchMatchedException();
               }
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean captured2 = flag;
            final float captured3 = floatVal;
            final boolean captured4 = flag2;
            final boolean captured5 = flag3;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContent(presetGroupHeader, captured2, captured3, captured4, captured5, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionPrimary(Composer composer2, int idx) {
        String text = null;
        composer2 = composer2.startRestartGroup(-1536841062);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            StoragePresetStore uiStatePrimary = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
            List items2 = StoragePresetsFeature.INSTANCE.getItems();
            Iterable secondaryObservableList = uiStatePrimary.getSecondaryObservableList();
            int index = 0;
            Collection list = new ArrayList();
            boolean flag = false;
            for (Object item : secondaryObservableList) {
                PresetCategory presetCategory = (PresetCategory) item;
                if (presetCategory.isPinned()) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            secondaryObservableList = items2;
            index = 0;
            boolean matched;
            if (secondaryObservableList instanceof Collection && ((Collection) secondaryObservableList).isEmpty()) {
                matched = true;
            } else {
                Iterator it = secondaryObservableList.iterator();
                matched = true;
                while (it.hasNext()) {
                    Object obj = it.next();
                    InventoryPreset inventoryPreset = (InventoryPreset) obj;
                    if (inventoryPreset.isPinned()) {
                        matched = false;
                        break;
                    }
                }
            }
            if (matched && list2.isEmpty()) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentFallbackAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            IntRect overlayBounds = PresetOverlayWindow.INSTANCE.getOverlayBounds();
            index = overlayBounds.getBottom() - overlayBounds.getTop();
            if (uiStatePrimary.isState()) {
                composer2.startReplaceGroup(319664205);
                Modifier Companion = Modifier.Companion;
                int index2 = 10;
                float dpSize = ComposeUnits.dp((float) index2);
                index2 = Math.min(index, 44);
                Modifier modifier = ClipKt.clip(ComposeLayout.sizeWH(Companion, dpSize, ComposeUnits.dp((float) index2)), StorageOverlayView.getCORNER_SHAPE_PRIMARY());
                byte sizeDp = 4;
                Modifier modifier2 = InventoryPanelModifiers.inventoryPanelBackground(modifier, ComposeUnits.dp((float) sizeDp), composer2, 48);
                double value = 0.5;
                flag = false;
                Modifier modifier3 = ComposeGraphics.border(modifier2, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), StorageOverlayView.getCORNER_SHAPE_PRIMARY());
                String text2 = "pinned tab";
                boolean changed = composer2.changedInstance(uiStatePrimary);
                flag = false;
                Object cachedValue = composer2.rememberedValue();
                byte sizeDp2 = 0;
                Object item2;
                if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    String text3 = "pinned tab";
                    Modifier modifier4 = modifier3;
                    Function1 callback = boolVal -> InventoryPresetsView.onNames(uiStatePrimary, ((java.lang.Boolean) boolVal).booleanValue());
                    modifier3 = modifier4;
                    text2 = text3;
                    composer2.updateRememberedValue(callback);
                    item2 = callback;
                }
                Modifier modifier5 = ComposeInteraction.pointerHoverIcon(StorageOverlayView.transformModifierAlt(modifier3, text2, (Function1) item2), PointerIcon.Companion.getHand(), false, 2);
                Alignment center = Alignment.Companion.getCenter();
                sizeDp2 = 48;
                flag = false;
                MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier5);
                Painter painter = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
                item2 = Modifier.Companion;
                byte sizeDp3 = 6;
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Show presets", ComposeLayout.size((Modifier) item2, ComposeUnits.dp((float) sizeDp3)), ThemeColors.INSTANCE.onSurface(composer2, 6), composer2, 432 | Painter.$stable, 0);
                composer2.endNode();
                composer2.endReplaceGroup();
                ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
                if (scopeUpdateScope2 != null) {
                    scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentExtraAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            composer2.startReplaceGroup(320182184);
            composer2.endReplaceGroup();
            PresetCategory presetCategory2 = uiStatePrimary.resolveText(uiStatePrimary.getTextAlt());
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp4 = 100;
            flag = false;
            Modifier modifier7 = ClipKt.clip(ComposeLayout.width(Companion2, ComposeUnits.dp((float) sizeDp4)), StorageOverlayView.getCORNER_SHAPE());
            byte sizeDp5 = 6;
            flag = false;
            Modifier modifier8 = InventoryPanelModifiers.inventoryPanelBackground(modifier7, ComposeUnits.dp((float) sizeDp5), composer2, 48);
            double value2 = 0.5;
            Modifier modifier9 = ComposeGraphics.border(modifier8, ComposeUnits.dp((float) value2 + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), StorageOverlayView.getCORNER_SHAPE());
            byte sizeDp6 = 4;
            flag = false;
            Modifier modifier10 = ComposeLayout.paddingAll(modifier9, ComposeUnits.dp((float) sizeDp6));
            byte sizeDp7 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier10);
            Modifier modifier12 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp8 = 12;
            Modifier modifier13 = ComposeLayout.height(modifier12, ComposeUnits.dp((float) sizeDp8));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(start2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier13);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (presetCategory2 != null) {
                composer2.startReplaceGroup(-1232138112);
                StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(333662166, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentExtraExtra(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                Modifier Companion3 = Modifier.Companion;
                byte sizeDp9 = 1;
                SpacerKt.Spacer(ComposeLayout.width(Companion3, ComposeUnits.dp((float) sizeDp9)), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1231940146);
                composer2.endReplaceGroup();
            }
            label95: {
                if (presetCategory2 != null) {
                    text = presetCategory2.getName();
                    if (text != null) {
                        break label95;
                    }
                }
                text = "Presets";
            }
            String text4 = text;
            Modifier modifier15 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            TextStyle textStylePrimary = StorageOverlayView.getTextStylePrimary();
            int index3 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text4, modifier15, color, null, 0L, null, null, null, 0L, null, null, 0L, index3, false, 1, 0, null, textStylePrimary, composer2, 0, 24960, 110584);
            StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-1862382277, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentEntry(uiStatePrimary, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
            composer2.endNode();
            Modifier Companion4 = Modifier.Companion;
            sizeDp8 = 2;
            SpacerKt.Spacer(ComposeLayout.height(Companion4, ComposeUnits.dp((float) sizeDp8)), composer2, 6);
            InventoryPresetsView.renderSection(presetCategory2 != null ? presetCategory2.getId() : null, Modifier.Companion, ComposableLambdaKt.rememberComposableLambda(-2113608254, true, ((kotlin.jvm.functions.Function3) (str, composer, number) -> InventoryPresetsView.composeContentExtra(uiStatePrimary, list2, items2, StoragePresetsFeature.INSTANCE, (java.lang.String) str, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 432);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope3 = composer2.endRestartGroup();
        if (scopeUpdateScope3 != null) {
            scopeUpdateScope3.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentAux(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(List list, Modifier modifier, Composer composer2, int idx) {
        boolean flag = false;
        Object obj = null;
        composer2 = composer2.startRestartGroup(875963653);
        int index2 = idx;
        if ((idx & 6) == 0) {
            index2 = idx | (((idx & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index2 |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index2 & 19) != 18, index2 & 1)) {
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState state2 = (MutableState) remembered;
            Iterable iterable = list;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            byte sizeDp = 0;
            for (Object item : iterable) {
                InventoryPresetsView.PresetGroupHeader presetGroupHeader = (InventoryPresetsView.PresetGroupHeader) item;
                list2.add(presetGroupHeader.getPresetFilterLabel());
            }
            List list3 = (List) list2;
            Modifier modifier2 = ComposeLayout.verticalScroll(modifier, ScrollKt.rememberScrollState(0, composer2, 0, 1), false, null, false, 14);
            sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            remembered = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            List list4 = list3;
            boolean matched2 = (index2 & 14) == 4 || (index2 & 8) != 0 && composer2.changedInstance(list);
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item2;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier4 = (Modifier) remembered;
                PointerInputEventHandler itemsHolder = new ItemsHolder(list, state2, StoragePresetsFeature.INSTANCE);
                remembered = modifier4;
                list4 = list3;
                composer2.updateRememberedValue(itemsHolder);
                item2 = itemsHolder;
            }
            Modifier modifier5 = SuspendingPointerInputFilterKt.pointerInput((Modifier) remembered, list4, (PointerInputEventHandler) item2);
            sizeDp2 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            Composer composer4;
            InventoryPresetsView.PresetScrollMetrics presetScrollMetrics;
            float amount;
            label166: {
                composer4 = composer2;
                presetScrollMetrics = (InventoryPresetsView.PresetScrollMetrics) state2.getValue();
                CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
                byte sizeDp3 = 0;
                Object item3 = composer2.consume(localDensity);
                Density density = (Density) item3;
                sizeDp3 = 12;
                amount = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) sizeDp3));
                if (presetScrollMetrics != null && presetScrollMetrics.getIndex() != null) {
                    remembered = presetScrollMetrics.getIndex();
                    int count = presetScrollMetrics.getCount();
                    if ((remembered == null || ((Number)(remembered)).intValue() != count) && list.get(presetScrollMetrics.getCount()) instanceof InventoryPresetsView.PresetGroupHeader.PresetHolder && CollectionsKt.getOrNull(list, presetScrollMetrics.getIndex()) instanceof InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder) {
                        flag = true;
                        break label166;
                    }
                }
                flag = false;
            }
            boolean matched3;
            label155: {
                matched3 = flag;
                if (presetScrollMetrics != null) {
                    remembered = !matched3 ? presetScrollMetrics : null;
                    if ((!matched3 ? presetScrollMetrics : null) != null) {
                        InventoryPresetsView.PresetScrollMetrics presetScrollMetrics2 = (InventoryPresetsView.PresetScrollMetrics) remembered;
                        remembered = InventoryPresetsView.transformCount(presetScrollMetrics2.getCount(), presetScrollMetrics2.getRatio(), amount, list.size());
                        break label155;
                    }
                }
                remembered = null;
            }
            Integer intVal = (Integer) remembered;
            composer2.startReplaceGroup(1727089552);
            Iterator it = list.iterator();
            int index3 = 0;
            while (it.hasNext()) {
                int index4 = index3++;
                InventoryPresetsView.PresetGroupHeader presetGroupHeader2 = (InventoryPresetsView.PresetGroupHeader) it.next();
                float amount2;
                if (presetScrollMetrics == null) {
                    amount2 = 0.0F;
                } else if (index4 == presetScrollMetrics.getCount()) {
                    amount2 = presetScrollMetrics.getRatio();
                } else if (intVal == null) {
                    amount2 = 0.0F;
                } else {
                    int index5 = presetScrollMetrics.getCount() + 1;
                    if ((index4 <= intVal) && (index5 <= index4)) {
                        amount2 = -amount;
                    } else {
                        index5 = intVal;
                        amount2 = ((index4 < presetScrollMetrics.getCount()) && (index5 <= index4)) ? amount : 0.0F;
                    }
                }
                float amount3;
                boolean matched4;
                label142: {
                    amount3 = amount2;
                    obj = ((presetScrollMetrics != null) && (index4 == presetScrollMetrics.getCount()));
                    if (matched3) {
                        Integer index = presetScrollMetrics.getIndex();
                        if (index != null && index4 == index) {
                            matched4 = true;
                            break label142;
                        }
                    }
                    matched4 = false;
                }
                InventoryPresetsView.renderSection(presetGroupHeader2, ((Boolean)(obj)).booleanValue(), amount3, matched4, false, composer4, 0, 16);
            }
            composer4.endReplaceGroup();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentAlt(list, modifier, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(long longVal, long longVal2, float floatVal, Function0 action, Function3 content, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(44759491);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(longVal) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(floatVal) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(content) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            byte sizeDp = 3;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp));
            Animatable animatable = StorageOverlayView.resolveAnimatableForPayload(ComposeUnits.offsetBox(longVal), 140, 0.0F, null, composer2, 48 | 14 & index, 12);
            boolean flag = false;
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                boolean[] flags = new boolean[] { false };
                composer2.updateRememberedValue(flags);
                item = flags;
            } else {
                item = obj;
            }
            boolean[] flags2 = (boolean[]) item;
            item = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Object offset = ComposeUnits.offsetBox(longVal);
            flag = (index & 7168) == 2048;
            matched = false;
            obj = composer2.rememberedValue();
            sizeDp2 = 0;
            Object item2;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                Offset offset2 = ((Offset) offset);
                Modifier modifier = (Modifier) item;
                PointerInputEventHandler functionHolder = new InventoryPresetsView.FunctionHolder(action);
                item = modifier;
                offset = offset2;
                composer2.updateRememberedValue(functionHolder);
                item2 = functionHolder;
            }
            Modifier modifier2 = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, offset, (PointerInputEventHandler) item2);
            sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            item = Modifier.Companion;
            boolean matched2 = (index & 14) == 4 | (index & 112) == 32 | composer2.changedInstance(flags2) | (index & 896) == 256;
            Object cachedValue = composer2.rememberedValue();
            int index2 = 0;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                offset = cachedValue;
            } else {
                Modifier modifier4 = (Modifier) item;
                Function3 content2 = (measureScope, measurable, constraints) -> InventoryPresetsView.computeMeasureResult(longVal, longVal2, flags2, floatVal, (androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints);
                item = modifier4;
                Object content3 = content2;
                composer2.updateRememberedValue(content3);
                offset = ((content3));
            }
            item = LayoutModifierKt.layout((Modifier) item, (kotlin.jvm.functions.Function3)(offset));
            matched2 = composer2.changedInstance(animatable) | composer2.changedInstance(flags2);
            cachedValue = composer2.rememberedValue();
            index2 = 0;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                offset = cachedValue;
            } else {
                Modifier modifier5 = (Modifier) item;
                Function1 callback = graphicsLayerScope -> InventoryPresetsView.onAnimatable(animatable, flags2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                item = modifier5;
                Object callback2 = callback;
                composer2.updateRememberedValue(callback2);
                offset = ((callback2));
            }
            item = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (kotlin.jvm.functions.Function1)(offset));
            byte sizeDp3 = 74;
            matched2 = false;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp3)), roundedCornerShape), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            double value = 0.5;
            item = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), roundedCornerShape);
            Unit unit = Unit.INSTANCE;
            matched2 = false;
            cachedValue = composer2.rememberedValue();
            index2 = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Unit unit2 = unit;
                Modifier modifier6 = (Modifier) item;
                PointerInputEventHandler pointerInputEventHandler = InventoryPresetsView.Holder.INSTANCE;
                item = modifier6;
                unit = unit2;
                composer2.updateRememberedValue(pointerInputEventHandler);
                item2 = pointerInputEventHandler;
            } else {
                item2 = cachedValue;
            }
            item = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, unit, (PointerInputEventHandler) item2);
            sizeDp3 = 2;
            matched2 = false;
            Modifier modifier7 = ComposeLayout.paddingHVDefault((Modifier) item, 0.0F, ComposeUnits.dp((float) sizeDp3), 1);
            index2 = 7168 & index >> 3;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier7);
            content.invoke(ColumnScopeInstance.INSTANCE, composer2, 6 | 112 & index2 >> 6);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentAlt(longVal, longVal2, floatVal, action, content, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(RowScope rowScope, PresetCategory presetCategory, boolean flag, boolean flag2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1286499498);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(rowScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(presetCategory) : composer2.changedInstance(presetCategory)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(flag2) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if (flag2 && presetCategory.isPinned()) {
                composer2.startReplaceGroup(2113500445);
                Painter painter = ComposeImageResources.rememberIconPainter("pin", composer2, 6);
                Modifier Companion = Modifier.Companion;
                byte sizeDp = 6;
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Pinned", ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp)), ThemeColors.INSTANCE.onSurface(composer2, 6), composer2, 432 | Painter.$stable, 0);
                Modifier Companion2 = Modifier.Companion;
                sizeDp = 3;
                SpacerKt.Spacer(ComposeLayout.width(Companion2, ComposeUnits.dp((float) sizeDp)), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2113649400);
                composer2.endReplaceGroup();
            }
            String name = presetCategory.getName();
            Modifier modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Object textStylePrimary = StorageOverlayView.getTextStylePrimary();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            byte sizeDp2 = 4;
            boolean matched = false;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 24;
            matched = false;
            MarqueeTextWidget.renderSection(name, flag, modifier, ((TextStyle) textStylePrimary), color, 0L, null, dpSize, ComposeUnits.dp((float) sizeDp2), composer2, 113246208 | 112 & index >> 3, 96);
            Modifier Companion3 = Modifier.Companion;
            sizeDp2 = 2;
            matched = false;
            SpacerKt.Spacer(ComposeLayout.width(Companion3, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            String str = String.valueOf(StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveItems(presetCategory.getId()).size());
            long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStyleSecondary = StorageOverlayView.getTextStyleSecondary();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyleSecondary, composer2, 0, 24576, 114682);
            Keybind key = presetCategory.getKey();
            if (key == null) {
                composer2.startReplaceGroup(2113979456);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2113979457);
                Modifier Companion4 = Modifier.Companion;
                byte sizeDp3 = 3;
                SpacerKt.Spacer(ComposeLayout.width(Companion4, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
                InventoryPresetsView.renderSection(key.getText(), composer2, 0);
                composer2.endReplaceGroup();
            }
            if (!flag2) {
                composer2.startReplaceGroup(2114247576);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(2114087089);
                Modifier Companion5 = Modifier.Companion;
                sizeDp2 = 2;
                matched = false;
                SpacerKt.Spacer(ComposeLayout.width(Companion5, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
                name = "setting";
                String text = "Category settings";
                Pair pair = TuplesKt.to("settings", presetCategory.getId());
                matched = (index & 112) == 32 || (index & 64) != 0 && composer2.changedInstance(presetCategory);
                Object rememberedCatSettings = composer2.rememberedValue();
                if (!matched && rememberedCatSettings != Composer.Companion.getEmpty()) {
                    textStylePrimary = rememberedCatSettings;
                } else {
                    Pair pair2 = pair;
                    String text2 = "Category settings";
                    String text3 = "setting";
                    Object action = (kotlin.jvm.functions.Function0) (() -> InventoryPresetsView.onPresetCategory(presetCategory));
                    name = text3;
                    text = text2;
                    pair = pair2;
                    composer2.updateRememberedValue(action);
                    textStylePrimary = ((action));
                }
                InventoryPresetsView.renderSectionAlt(name, text, pair, (kotlin.jvm.functions.Function0)(textStylePrimary), composer2, 54);
                composer2.endReplaceGroup();
            }
            Modifier Companion6 = Modifier.Companion;
            sizeDp2 = 2;
            matched = false;
            SpacerKt.Spacer(ComposeLayout.width(Companion6, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            Painter painter2 = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
            modifier = Modifier.Companion;
            sizeDp2 = 6;
            matched = false;
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter2, null, ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp2)), ThemeColors.INSTANCE.onSurface(composer2, 6), composer2, 432 | Painter.$stable, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContent(rowScope, presetCategory, flag, flag2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionItem(String str2, String str3, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1009111902);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str2) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str3) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Unit unit = Unit.INSTANCE;
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Unit unit2 = unit;
                item = ((kotlin.jvm.functions.Function1) disposableEffectScope -> InventoryPresetsView.computeDisposableEffectResult(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope));
                unit = unit2;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            } else {
                item = obj;
            }
            EffectsKt.DisposableEffect(unit, (Function1) item, composer2, 54);
            String text = str3;
            flag = (index & 14) == 4;
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                item = ((kotlin.jvm.functions.Function1) str -> InventoryPresetsView.onPresetsInfoFeatureSecondary(StoragePresetsFeature.INSTANCE, str2, (java.lang.String) str));
                text = str3;
                Function1 callback2 = (Function1) item;
                composer2.updateRememberedValue(callback2);
                item = callback2;
            }
            Function1 callback3 = (Function1) item;
            String text2 = text;
            Modifier modifier = StoragePresetsFeature.INSTANCE.trackFocusModifier(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "preset name");
            String text3 = text2;
            item = callback3;
            Modifier modifier2 = modifier;
            String text4 = "Preset";
            Object item2 = null;
            boolean matched = false;
            boolean matched2 = false;
            Object item3 = null;
            byte sizeDp = 0;
            Object item4 = null;
            Object item5 = null;
            Object item6 = null;
            Object item7 = null;
            flag = false;
            obj = composer2.rememberedValue();
            Object item8;
            if (obj == Composer.Companion.getEmpty()) {
                Object item9 = null;
                Object item10 = null;
                Object item11 = null;
                Object item12 = null;
                byte sizeDp2 = 0;
                Object item13 = null;
                boolean matched3 = false;
                boolean matched4 = false;
                Object item14 = null;
                String text5 = "Preset";
                Function0 action = () -> InventoryPresetsView.onPresetsInfoFeaturePrimary(StoragePresetsFeature.INSTANCE);
                text3 = text2;
                item = callback3;
                modifier2 = modifier;
                text4 = text5;
                item2 = item14;
                matched = matched4;
                matched2 = matched3;
                item3 = item13;
                sizeDp = sizeDp2;
                item4 = item12;
                item5 = item11;
                item6 = item10;
                item7 = item9;
                composer2.updateRememberedValue(action);
                item8 = action;
            } else {
                item8 = obj;
            }
            NebulaUiPrimitives.renderSection(text3, (Function1) item, modifier2, text4, (String) item2, matched, matched2, (TextStyle) item3, sizeDp, (KeyboardOptions) item4, (VisualTransformation) item5, (FocusRequester) item6, (Function2) item7, (Function0) item8, composer2, 3072 | 14 & index >> 3, 3072, 8176);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentState(str2, str3, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionPrimaryAlt(String str2, String str3, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1121133507);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str2) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str3) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Unit unit = Unit.INSTANCE;
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Unit unit2 = unit;
                item = ((kotlin.jvm.functions.Function1) disposableEffectScope -> InventoryPresetsView.computeDisposableEffectResultPrimary(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope));
                unit = unit2;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            } else {
                item = obj;
            }
            EffectsKt.DisposableEffect(unit, (Function1) item, composer2, 54);
            String text = str3;
            flag = (index & 14) == 4;
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                item = ((kotlin.jvm.functions.Function1) str -> InventoryPresetsView.onPresetsInfoFeaturePrimary(StoragePresetsFeature.INSTANCE, str2, (java.lang.String) str));
                text = str3;
                Function1 callback2 = (Function1) item;
                composer2.updateRememberedValue(callback2);
                item = callback2;
            }
            Function1 callback3 = (Function1) item;
            String text2 = text;
            Modifier modifier = StoragePresetsFeature.INSTANCE.trackFocusModifier(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "category name");
            String text3 = text2;
            item = callback3;
            Modifier modifier2 = modifier;
            String text4 = "Category";
            Object item2 = null;
            boolean matched = false;
            boolean matched2 = false;
            Object item3 = null;
            byte sizeDp = 0;
            Object item4 = null;
            Object item5 = null;
            Object item6 = null;
            Object item7 = null;
            flag = false;
            obj = composer2.rememberedValue();
            Object item8;
            if (obj == Composer.Companion.getEmpty()) {
                Object item9 = null;
                Object item10 = null;
                Object item11 = null;
                Object item12 = null;
                byte sizeDp2 = 0;
                Object item13 = null;
                boolean matched3 = false;
                boolean matched4 = false;
                Object item14 = null;
                String text5 = "Category";
                Function0 action = () -> InventoryPresetsView.onPresetsInfoFeatureFallback(StoragePresetsFeature.INSTANCE);
                text3 = text2;
                item = callback3;
                modifier2 = modifier;
                text4 = text5;
                item2 = item14;
                matched = matched4;
                matched2 = matched3;
                item3 = item13;
                sizeDp = sizeDp2;
                item4 = item12;
                item5 = item11;
                item6 = item10;
                item7 = item9;
                composer2.updateRememberedValue(action);
                item8 = action;
            } else {
                item8 = obj;
            }
            NebulaUiPrimitives.renderSection(text3, (Function1) item, modifier2, text4, (String) item2, matched, matched2, (TextStyle) item3, sizeDp, (KeyboardOptions) item4, (VisualTransformation) item5, (FocusRequester) item6, (Function2) item7, (Function0) item8, composer2, 3072 | 14 & index >> 3, 3072, 8176);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPresetsView.composeContentPrimarySecondary(str2, str3, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit composeContentExtra(PresetSlot presetSlot, StoragePresetsFeature.TimestampHolder timestampHolder, StoragePresetsFeature presetsInfoFeature, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            PresetItemMatcher itemStack = presetSlot.getItem();
            if (presetSlot.getRule() == PresetSlotMatchMode.ITEM && itemStack != null) {
                composer.startReplaceGroup(-905247111);
                Modifier Companion = Modifier.Companion;
                byte sizeDp = 4;
                Modifier modifier = ComposeLayout.paddingHVDefault(Companion, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
                long color = ThemeColors.INSTANCE.onSurface(composer, 6);
                TextStyle textStyleSecondary = StorageOverlayView.getTextStyleSecondary();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Match by", modifier, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyleSecondary, composer, 54, 24576, 114680);
                composer.startReplaceGroup(802086969);
                for (ItemIdentifierType itemIdentifierType : ((Iterable<ItemIdentifierType>)(ItemIdentifierType.getEntries()))) {
                    composer.startReplaceGroup(-905076983);
                    if (PresetItemMatcher.COMPANION.fromMode(itemStack.getPreviewStack(), itemIdentifierType) == null) {
                        composer.endReplaceGroup();
                    } else {
                        String labelPrimary = itemIdentifierType.getLabelPrimary();
                        boolean matched = itemStack.getMatchMode() == itemIdentifierType;
                        boolean matched2 = false;
                        boolean matched3 = composer.changedInstance(timestampHolder) | composer.changed(itemIdentifierType.ordinal());
                        Object obj = composer.rememberedValue();
                        Object item;
                        if (!matched3 && obj != Composer.Companion.getEmpty()) {
                            item = obj;
                        } else {
                            boolean matched4 = false;
                            boolean matched5 = matched;
                            String str = labelPrimary;
                            Function0 action = () -> InventoryPresetsView.onPresetsInfoFeatureExtra(presetsInfoFeature, timestampHolder, itemIdentifierType);
                            labelPrimary = str;
                            matched = matched5;
                            matched2 = matched4;
                            composer.updateRememberedValue(action);
                            item = action;
                        }
                        StorageOverlayView.renderSection(labelPrimary, matched, matched2, (Function0) item, composer, 0, 4);
                        composer.endReplaceGroup();
                    }
                }
                composer.endReplaceGroup();
                Companion = Modifier.Companion;
                byte sizeDp2 = 2;
                Companion = ComposeLayout.fillMaxWidth(ComposeLayout.paddingHVDefault(Companion, 0.0F, ComposeUnits.dp((float) sizeDp2), 1), 0.0F, 1);
                double value = 0.5;
                BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(Companion, ComposeUnits.dp((float) value + 0.0F)), ThemeColors.INSTANCE.divider(composer, 6), null, 2), composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-904764689);
                composer.endReplaceGroup();
            }
            String text = "Any, left as it is";
            boolean matched6 = presetSlot.getRule() == PresetSlotMatchMode.ANY;
            boolean matched7 = false;
            boolean changed = composer.changedInstance(timestampHolder);
            Object cachedValue = composer.rememberedValue();
            Object item2;
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                boolean matched8 = false;
                boolean matched9 = matched6;
                String text2 = "Any, left as it is";
                Function0 action2 = () -> InventoryPresetsView.onPresetsInfoFeatureEntry(presetsInfoFeature, timestampHolder);
                text = text2;
                matched6 = matched9;
                matched7 = matched8;
                composer.updateRememberedValue(action2);
                item2 = action2;
            }
            StorageOverlayView.renderSection(text, matched6, matched7, (Function0) item2, composer, 6, 4);
            text = "Must be empty";
            matched6 = presetSlot.getRule() == PresetSlotMatchMode.EMPTY;
            matched7 = false;
            changed = composer.changedInstance(timestampHolder);
            cachedValue = composer.rememberedValue();
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                boolean matched10 = false;
                boolean matched11 = matched6;
                String text3 = "Must be empty";
                Function0 action3 = () -> InventoryPresetsView.onPresetsInfoFeaturePrimaryAlt(presetsInfoFeature, timestampHolder);
                text = text3;
                matched6 = matched11;
                matched7 = matched10;
                composer.updateRememberedValue(action3);
                item2 = action3;
            }
            StorageOverlayView.renderSection(text, matched6, matched7, (Function0) item2, composer, 6, 4);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static Unit composeContentSecondary(String str, PresetCategory presetCategory, StoragePresetsFeature presetsInfoFeature, ColumnScope columnScope, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(columnScope) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = ComposeLayout.verticalScroll(columnScope.weight(Modifier.Companion, 1.0F, false), ScrollKt.rememberScrollState(0, composer, 0, 1), false, null, false, 14);
            byte sizeDp = 20;
            byte sizeDp2 = 0;
            modifier = ComposeLayout.paddingHVDefault(modifier, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            sizeDp = 8;
            sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.paddingLTRB(modifier, 0.0F, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp), 7);
            sizeDp2 = 8;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
            NebulaUiPrimitives.renderSection("Name", null, composer, 6, 2);
            InventoryPresetsView.renderSectionPrimaryAlt(str, presetCategory.getName(), composer, 0);
            NebulaUiPrimitives.renderSection("Key", null, composer, 6, 2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp4 = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, Companion);
            String text;
            if (presetsInfoFeature.isUiStateDeferred()) {
                text = "Press a key, Esc clears";
            } else {
                label96: {
                    Keybind key = presetCategory.getKey();
                    if (key != null) {
                        text = key.getText();
                        if (text != null) {
                            break label96;
                        }
                    }
                    text = "None";
                }
            }
            boolean matched = false;
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text2 = text;
                item = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) (presetsInfoFeature)).updateStatePending(); return kotlin.Unit.INSTANCE; });
                text = text2;
                Object kFunction = item;
                composer.updateRememberedValue(kFunction);
                item = kFunction;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(text, (Function0) item, null, "keyboard", presetsInfoFeature.isUiStateDeferred() ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary, false, composer, 3072, 36);
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(12);
            long sp2 = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Each press applies the next preset in it.", null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer, 24582, 48, 129002);
            composer.endNode();
            Modifier modifier5 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            short mask2 = 390;
            androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(start2, centerVertically2, composer, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier5);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier7 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp5 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            obj = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(top, (Horizontal) obj, composer, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy4, modifier7);
            NebulaUiPrimitives.renderSection("Pin to inventory", null, composer, 6, 2);
            long color2 = ThemeColors.INSTANCE.onSurface(composer, 6);
            TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp3 = TextUnitKt.getSp(12);
            long sp4 = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Shows it beside your inventory, a click opens it.", null, color2, null, sp3, null, null, null, 0L, null, null, sp4, 0, false, 0, 0, null, body_style2, composer, 24582, 48, 129002);
            composer.endNode();
            boolean isPinned = presetCategory.isPinned();
            matched = composer.changed(str);
            item = ComposeStateUtils.remember(composer, matched, () -> (Function1) (boolVal -> InventoryPresetsView.onPresetsInfoFeatureEntry(presetsInfoFeature, str, ((java.lang.Boolean) boolVal).booleanValue())));
            NebulaUiPrimitives.renderSection(isPinned, (Function1) item, null, false, composer, 0, 12);
            composer.endNode();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
