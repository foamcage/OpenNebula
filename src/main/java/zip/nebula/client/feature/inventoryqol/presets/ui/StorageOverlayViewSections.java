package zip.nebula.client.feature.inventoryqol.presets.ui;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.AnimationVector1D;
import androidx.compose.animation.core.Easing;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.InfiniteTransitionKt;
import androidx.compose.animation.core.RepeatMode;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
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
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SizeKt;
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
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MonotonicFrameClockKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.RenderEffect;
import androidx.compose.ui.graphics.RenderEffectKt;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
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
import androidx.compose.ui.unit.DensityKt;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Ref.FloatRef;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowKt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.skyblock.item.ItemIdentifierType;
import zip.nebula.client.skyblock.menu.StoragePresetStore;
import zip.nebula.client.skyblock.menu.StorageSnapshotState;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.MarqueeTextWidget;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.custom.OverlayActionCallbacks;
import zip.nebula.client.feature.inventoryqol.custom.PanelFrame;
import zip.nebula.client.feature.inventoryqol.custom.PanelLayout;
import zip.nebula.client.feature.inventoryqol.custom.RecacheButtonWidget;
import zip.nebula.client.feature.inventoryqol.presets.InventoryPreset;
import zip.nebula.client.feature.inventoryqol.presets.PresetItemMatcher;
import zip.nebula.client.feature.inventoryqol.presets.StorageContainerKind;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexProvider;
import zip.nebula.client.feature.inventoryqol.presets.StorageIndexSerializer;
import zip.nebula.client.feature.inventoryqol.presets.StoragePageKey;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.sort.StorageSortAction;
import zip.nebula.client.feature.inventoryqol.search.InventorySearchMatcher;
import zip.nebula.client.feature.inventoryqol.wardrobe.InventorySkinOverlayView;

/** Extracted helper routines for {@link StorageOverlayView}. */
final class StorageOverlayViewSections {
    private StorageOverlayViewSections() {}

    static void renderSectionSecondary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1605450753);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            if (StoragePresetsFeature.INSTANCE.isUiStateFallback()) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentFallbackAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            IntRect overlayBounds = StoragePresetsFeature.INSTANCE.getOverlayBounds();
            long containerSize = StoragePresetsFeature.INSTANCE.getContainerSize();
            boolean flag = false;
            int index = (int) (containerSize >> 32) - overlayBounds.getRight() - 4 - 6 - 6;
            byte sizeDp;
            if (index >= 162) {
                sizeDp = 18;
            } else {
                if (index < 144) {
                    ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
                    if (scopeUpdateScope2 != null) {
                        scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentExtraAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                    }
                    return;
                }
                sizeDp = 16;
            }
            byte sizeDp2 = sizeDp;
            List itemsPrimary = StoragePresetsFeature.INSTANCE.getUiState().getItemsPrimary();
            flag = StoragePresetsFeature.INSTANCE.isUiStateNext();
            Float amount = StorageOverlayView.resolveFactorForEnabled(Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateAlt(), StorageIndexProvider.INSTANCE), composer2, 0);
            Modifier modifier = StorageOverlayView.transformModifier(Modifier.Companion, composer2, 6);
            int index2 = 9 * sizeDp2 + 6;
            Modifier modifier2 = ComposeLayout.width(modifier, ComposeUnits.dp((float) index2));
            byte sizeDp3 = 4;
            Modifier modifier3 = InventoryPanelModifiers.inventoryPanelBackground(modifier2, ComposeUnits.dp((float) sizeDp3), composer2, 48);
            float amount2;
            if (flag) {
                sizeDp3 = 1;
                amount2 = ComposeUnits.dp((float) sizeDp3);
            } else {
                double value = 0.5;
                amount2 = ComposeUnits.dp((float) value + 0.0F);
            }
            long val;
            if (flag) {
                composer2.startReplaceGroup(944936206);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(944937192);
                long color2 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            Modifier modifier4 = ComposeGraphics.border(modifier3, amount2, val, StorageOverlayView.CORNER_SHAPE_PRIMARY);
            sizeDp3 = 3;
            Modifier modifier5 = ComposeLayout.paddingAll(modifier4, ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier5);
            composer2.startReplaceGroup(172431113);
            Modifier modifier7 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp5 = 12;
            byte sizeDp6 = 0;
            Modifier modifier8 = ComposeLayout.height(modifier7, ComposeUnits.dp((float) sizeDp5));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            int index3 = 112 & mask << 3;
            int index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier8);
            Composer composer5 = composer2;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier10 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            String str = "index";
            int index5 = 0;
            Object obj = composer2.rememberedValue();
            boolean matched = false;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text = "index";
                Modifier modifier11 = modifier10;
                Function1 callback = boolVal -> StorageOverlayView.onPresetsInfoFeatureSecondary(StoragePresetsFeature.INSTANCE, ((java.lang.Boolean) boolVal).booleanValue());
                modifier10 = modifier11;
                str = text;
                composer2.updateRememberedValue(callback);
                item = callback;
            } else {
                item = obj;
            }
            Modifier modifier12 = ComposeInteraction.pointerHoverIcon(StorageOverlayView.transformModifierAlt(modifier10, str, (Function1) item), PointerIcon.Companion.getHand(), false, 2);
            long val2;
            if (amount != null) {
                composer2.startReplaceGroup(2060627676);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), amount);
                composer2.endReplaceGroup();
                val2 = color3;
            } else if (flag) {
                composer2.startReplaceGroup(2060629652);
                long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            } else {
                composer2.startReplaceGroup(2060631378);
                long color5 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color5;
            }
            long val3 = val2;
            TextStyle textStyle2 = StorageOverlayView.textStylePrimary;
            int index6 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Storage", modifier12, val3, null, 0L, null, null, null, 0L, null, null, 0L, index6, false, 1, 0, null, textStyle2, composer2, 6, 12607872, 110584);
            composer2.startReplaceGroup(2060636439);
            for (Pair pair : ((Iterable<kotlin.Pair>)(StorageIndexSerializer.INSTANCE.transformItems(itemsPrimary)))) {
                index5 = ((Number) pair.component1()).intValue();
                ItemStack stack = (ItemStack) pair.component2();
                Modifier Companion = Modifier.Companion;
                byte sizeDp7 = 2;
                matched = false;
                SpacerKt.Spacer(ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp7)), composer5, 6);
                Modifier Companion2 = Modifier.Companion;
                byte sizeDp8 = 12;
                matched = false;
                Modifier modifier13 = ComposeLayout.size(Companion2, ComposeUnits.dp((float) sizeDp8));
                Pair pair2 = TuplesKt.to("button", index5);
                matched = composer5.changed(index5);
                boolean matched2 = false;
                Object cachedValue = composer5.rememberedValue();
                byte sizeDp9 = 0;
                Object item2;
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    Pair pair3 = pair2;
                    Modifier modifier14 = modifier13;
                    final int captured26 = index5;
                    Function1 callback2 = boolVal -> StorageOverlayView.onPresetsInfoFeatureSecondary(StoragePresetsFeature.INSTANCE, captured26, ((java.lang.Boolean) boolVal).booleanValue());
                    modifier13 = modifier14;
                    pair2 = pair3;
                    composer5.updateRememberedValue(callback2);
                    item2 = callback2;
                }
                Modifier modifier15 = ComposeInteraction.pointerHoverIcon(StorageOverlayView.transformModifierAlt(modifier13, pair2, (Function1) item2), PointerIcon.Companion.getHand(), false, 2);
                matched = composer5.changedInstance(stack);
                matched2 = false;
                cachedValue = composer5.rememberedValue();
                sizeDp9 = 0;
                Object item3;
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    item3 = cachedValue;
                } else {
                    Modifier modifier16 = modifier15;
                    Function0 action = () -> StorageOverlayView.transformItemStackPrimary(stack);
                    modifier15 = modifier16;
                    Function0 action2 = action;
                    composer5.updateRememberedValue(action2);
                    item3 = action2;
                }
                obj = ComposeGuiBridge.resolveModifierPrimary(modifier15, (Function0) item3);
                Alignment center = Alignment.Companion.getCenter();
                sizeDp9 = 48;
                matched2 = false;
                MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched2);
                ComposeLayoutHelpers.beginLayoutNode(composer5, measurePolicy3, (Modifier) obj);
                Modifier Companion3 = Modifier.Companion;
                byte sizeDp10 = 10;
                boolean matched3 = false;
                Modifier modifier18 = ComposeLayout.size(Companion3, ComposeUnits.dp((float) sizeDp10));
                boolean matched4 = false;
                boolean matched5 = false;
                Object item4 = null;
                matched3 = composer5.changedInstance(stack);
                Object cachedValue2 = composer5.rememberedValue();
                Object item5;
                if (!matched3 && cachedValue2 != Composer.Companion.getEmpty()) {
                    item5 = cachedValue2;
                } else {
                    Object item6 = null;
                    boolean matched6 = false;
                    boolean matched7 = false;
                    Modifier modifier19 = modifier18;
                    Function0 action3 = () -> StorageOverlayView.transformItemStackSecondary(stack);
                    modifier18 = modifier19;
                    matched4 = matched7;
                    matched5 = matched6;
                    item4 = item6;
                    composer5.updateRememberedValue(action3);
                    item5 = action3;
                }
                BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(modifier18, matched4, matched5, (Function2) item4, (Function0) item5, 7, null), composer5, 0);
                composer5.endNode();
            }
            composer5.endReplaceGroup();
            composer2.endNode();
            Modifier Companion4 = Modifier.Companion;
            sizeDp5 = 2;
            sizeDp6 = 0;
            SpacerKt.Spacer(ComposeLayout.height(Companion4, ComposeUnits.dp((float) sizeDp5)), composer2, 6);
            if (itemsPrimary.size() < StorageIndexSerializer.INSTANCE.transformCount(26) + 1) {
                composer2.startReplaceGroup(173748519);
                Modifier modifier20 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                sizeDp6 = 0;
                Modifier modifier21 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier20, ComposeUnits.dp((float) sizeDp2)), StorageOverlayView.CORNER_SHAPE_SECONDARY), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), null, 2);
                String text2 = "index unread";
                sizeDp6 = 0;
                Object cachedValue3 = composer2.rememberedValue();
                byte sizeDp11 = 0;
                Object item7;
                if (cachedValue3 == Composer.Companion.getEmpty()) {
                    String text3 = "index unread";
                    Modifier modifier22 = modifier21;
                    Function1 callback3 = boolVal -> StorageOverlayView.onPresetsInfoFeaturePrimaryExtra(StoragePresetsFeature.INSTANCE, ((java.lang.Boolean) boolVal).booleanValue());
                    modifier21 = modifier22;
                    text2 = text3;
                    composer2.updateRememberedValue(callback3);
                    item7 = callback3;
                } else {
                    item7 = cachedValue3;
                }
                Modifier modifier23 = ComposeInteraction.pointerHoverIcon(StorageOverlayView.transformModifierAlt(modifier21, text2, (Function1) item7), PointerIcon.Companion.getHand(), false, 2);
                Alignment center2 = Alignment.Companion.getCenter();
                sizeDp11 = 48;
                boolean matched8 = false;
                measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center2, matched8);
                index3 = 112 & sizeDp11 << 3;
                index4 = 896 & index3 << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier23);
                long color6 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                TextStyle textStyle3 = StorageOverlayView.textStyleSecondary;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Not read yet, click to open", null, color6, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle3, composer2, 6, 12607488, 114682);
                composer2.endNode();
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(174286679);
                composer2.endReplaceGroup();
                sizeDp6 = 27;
                ArrayList list = new ArrayList(sizeDp6);
                for (int i = 0; i < sizeDp6; i++) {
                    list.add((ItemStack) itemsPrimary.get(StorageIndexSerializer.INSTANCE.transformCount(i)));
                }
                List list2 = list;
                List list3 = list2;
                byte sizeDp12 = sizeDp2;
                String text4 = "index cells";
                byte sizeDp13 = -1;
                Object item8 = null;
                Object item9 = null;
                Object item10 = null;
                Object item11 = null;
                Object item12 = null;
                Object item13 = null;
                Object item14 = null;
                byte sizeDp14 = 0;
                Object item15 = null;
                Object item16 = null;
                Object item17 = null;
                Object item18 = null;
                Object cachedValue4 = composer2.rememberedValue();
                Object item19;
                if (cachedValue4 == Composer.Companion.getEmpty()) {
                    Object item20 = null;
                    Object item21 = null;
                    Object item22 = null;
                    Object item23 = null;
                    byte sizeDp15 = 0;
                    Object item24 = null;
                    Object item25 = null;
                    Object item26 = null;
                    Object item27 = null;
                    Object item28 = null;
                    Object item29 = null;
                    Object item30 = null;
                    byte sizeDp16 = -1;
                    String text5 = "index cells";
                    Function2 block = (number, boolVal) -> StorageOverlayView.onPresetsInfoFeaturePrimaryAlt(StoragePresetsFeature.INSTANCE, ((java.lang.Number) number).intValue(), ((java.lang.Boolean) boolVal).booleanValue());
                    list3 = list2;
                    sizeDp12 = sizeDp2;
                    text4 = text5;
                    sizeDp13 = sizeDp16;
                    item8 = item30;
                    item9 = item29;
                    item10 = item28;
                    item11 = item27;
                    item12 = item26;
                    item13 = item25;
                    item14 = item24;
                    sizeDp14 = sizeDp15;
                    item15 = item23;
                    item16 = item22;
                    item17 = item21;
                    item18 = item20;
                    composer2.updateRememberedValue(block);
                    item19 = block;
                } else {
                    item19 = cachedValue4;
                }
                StorageOverlayView.renderSection(list3, sizeDp12, text4, sizeDp13, (List) item8, (List) item9, (List) item10, (Function1) item11, (List) item12, (List) item13, (List) item14, sizeDp14, (Function2) item15, (OverlayActionCallbacks) item16, (Collection) item17, (Function1) item18, (Function2) item19, composer2, 28032, 1572864, 65504);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope3 = composer2.endRestartGroup();
        if (scopeUpdateScope3 != null) {
            scopeUpdateScope3.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentAux(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1935945720);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            if (StoragePresetsFeature.INSTANCE.isUiStateFallback()) {
                composer2.startReplaceGroup(938169970);
                StorageOverlayView.renderSectionFallback(composer2, 0);
                composer2.endReplaceGroup();
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            composer2.startReplaceGroup(938193034);
            composer2.endReplaceGroup();
            String str = InventorySearchMatcher.INSTANCE.transformLabel(StoragePresetsFeature.INSTANCE.getUiStateSecondary());
            StorageSnapshotState uiState = StoragePresetsFeature.INSTANCE.getUiState();
            List list = uiState.getObservableList().toList();
            Object map;
            if (str.length() == 0) {
                map = MapsKt.emptyMap();
            } else {
                Iterable iterable = list;
                LinkedHashMap map2 = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
                Map map3 = map2;
                for (Object item : iterable) {
                    StoragePageKey storagePageKey = (StoragePageKey) item;
                    List list2 = (List) uiState.getObservableMap().get(storagePageKey);
                    int index;
                    if (list2 == null) {
                        index = 0;
                    } else {
                        Iterable iterable2 = list2;
                        if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                            index = 0;
                        } else {
                            int index2 = 0;
                            for (Object item2 : iterable2) {
                                ItemStack stack = (ItemStack) item2;
                                if (InventorySearchMatcher.INSTANCE.canHandleItemStack(stack, str)) {
                                    if (++index2 < 0) {
                                        CollectionsKt.throwCountOverflow();
                                    }
                                }
                            }
                            index = index2;
                        }
                    }
                    Integer intVal = index;
                    map3.put(item, intVal);
                }
                map = map3;
            }
            Map map4 = ((Map) map);
            String uiStateInitial = StoragePresetsFeature.INSTANCE.getUiStateInitial();
            InventoryPreset inventoryPreset;
            if (uiStateInitial != null) {
                String text = uiStateInitial;
                StoragePresetStore uiStatePrimary = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
                inventoryPreset = uiStatePrimary.resolveTextPrimary(text);
            } else {
                inventoryPreset = null;
            }
            InventoryPreset inventoryPreset2 = inventoryPreset;
            int columns = StoragePresetsFeature.INSTANCE.getUiStateMerged().getColumns();
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                Object inventoryPresets = new InventoryPreset[1];
                composer2.updateRememberedValue(inventoryPresets);
                map = ((inventoryPresets));
            } else {
                map = obj;
            }
            Object inventoryPresets2 = (map);
            flag = composer2.changedInstance(inventoryPreset2) | composer2.changedInstance(inventoryPresets2);
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                map = obj;
            } else {
                Object action = (kotlin.jvm.functions.Function0) (() -> StorageOverlayView.onPreset(inventoryPreset2, ((InventoryPreset[]) inventoryPresets2)));
                composer2.updateRememberedValue(action);
                map = ((action));
            }
            EffectsKt.SideEffect((Function0) map, composer2, 0);
            Object cachedValue = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object state = SnapshotStateKt.derivedStateOf(((kotlin.jvm.functions.Function0) () -> StorageOverlayView.matchesPresetsInfoFeature(StoragePresetsFeature.INSTANCE)));
                composer2.updateRememberedValue(state);
                map = ((state));
            } else {
                map = cachedValue;
            }
            androidx.compose.runtime.State state2 = (androidx.compose.runtime.State) map;
            InventoryPreset inventoryPreset3 = inventoryPreset2;
            if (inventoryPreset2 == null) {
                InventoryPreset inventoryPreset4 = ((InventoryPreset[]) inventoryPresets2)[0];
                if (((InventoryPreset[]) inventoryPresets2)[0] != null) {
                    obj = inventoryPreset4;
                    matched = false;
                    inventoryPreset3 = (InventoryPreset) (StorageOverlayView.matchesSnakeMessage(state2) ? obj : null);
                } else {
                    inventoryPreset3 = null;
                }
            }
            InventoryPreset inventoryPreset5 = inventoryPreset3;
            matched = false;
            Object cachedValue2 = composer2.rememberedValue();
            byte sizeDp = 0;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Object state3 = ComposeStateUtils.mutableStateOf(ComposeUnits.offsetBox(ComposeUnits.offsetZero()));
                composer2.updateRememberedValue(state3);
                map = ((state3));
            } else {
                map = cachedValue2;
            }
            MutableState state4 = (MutableState) map;
            Modifier modifier = ClipKt.clip(StorageOverlayView.transformModifier(StorageOverlayView.transformModifier(Modifier.Companion, composer2, 6)), StorageOverlayView.CORNER_SHAPE);
            matched = false;
            cachedValue2 = composer2.rememberedValue();
            sizeDp = 0;
            Object item3;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Modifier modifier2 = modifier;
                item3 = ((kotlin.jvm.functions.Function1) layoutCoordinates -> StorageOverlayView.onUiState(state4, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates));
                modifier = modifier2;
                Function1 callback = (Function1) item3;
                composer2.updateRememberedValue(callback);
                item3 = callback;
            } else {
                item3 = cachedValue2;
            }
            obj = OnGloballyPositionedModifierKt.onGloballyPositioned(modifier, (Function1) item3);
            sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier modifier4 = boxScope.matchParentSize(Modifier.Companion);
            byte sizeDp2 = 6;
            Modifier modifier5 = InventoryPanelModifiers.inventoryPanelBackground(modifier4, ComposeUnits.dp((float) sizeDp2), composer2, 48);
            double value = 0.5;
            BoxKt.Box(ComposeGraphics.border(modifier5, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), StorageOverlayView.CORNER_SHAPE), composer2, 0);
            Modifier modifier6 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            item3 = Unit.INSTANCE;
            Object cachedValue3 = composer2.rememberedValue();
            byte sizeDp3 = 0;
            Object item4;
            if (cachedValue3 == Composer.Companion.getEmpty()) {
                Unit unit = (Unit) item3;
                Modifier modifier7 = modifier6;
                PointerInputEventHandler presetsInfoFeatureHolder = new StorageOverlayView.PresetsInfoFeatureHolder(StoragePresetsFeature.INSTANCE);
                modifier6 = modifier7;
                item3 = unit;
                composer2.updateRememberedValue(presetsInfoFeatureHolder);
                item4 = presetsInfoFeatureHolder;
            } else {
                item4 = cachedValue3;
            }
            Modifier modifier8 = SuspendingPointerInputFilterKt.pointerInput(modifier6, item3, (PointerInputEventHandler) item4);
            sizeDp2 = 5;
            Modifier modifier9 = ComposeLayout.paddingAll(modifier8, ComposeUnits.dp((float) sizeDp2));
            sizeDp3 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier9);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Modifier modifier11 = StorageOverlayView.updateComposeState(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), inventoryPreset2 != null ? inventoryPreset2.getId() : null, composer2, 6);
            byte sizeDp4 = 0;
            Alignment topStart2 = Alignment.Companion.getTopStart();
            boolean matched2 = false;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched2);
            int index3 = 112 & sizeDp4 << 3;
            int index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier11);
            if (inventoryPreset2 != null) {
                composer2.startReplaceGroup(1305495729);
                InventoryPresetsView.renderSectionPrimary(inventoryPreset2, composer2, InventoryPreset.COMPOSE_STABILITY);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1305496806);
                StorageOverlayView.renderSection(CollectionsKt.sumOfInt(map4.values()), str.length() > 0, composer2, 0);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            Modifier Companion = Modifier.Companion;
            byte sizeDp5 = 3;
            SpacerKt.Spacer(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp5)), composer2, 6);
            modifier11 = ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2);
            sizeDp4 = 0;
            androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
            androidx.compose.ui.Alignment.Vertical top2 = Alignment.Companion.getTop();
            measurePolicy3 = RowKt.rowMeasurePolicy(start2, top2, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            index3 = 112 & sizeDp4 << 3;
            index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier11);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (inventoryPreset5 == null) {
                composer2.startReplaceGroup(-1434839930);
                composer2.endReplaceGroup();
                map = null;
            } else {
                composer2.startReplaceGroup(-1434839929);
                InventoryPresetsView.renderSectionAlt(inventoryPreset5, str, composer2, InventoryPreset.COMPOSE_STABILITY);
                composer2.endReplaceGroup();
            }
            Modifier modifier13 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp6 = 0;
            Vertical top3 = Arrangement.INSTANCE.getTop();
            Horizontal start3 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(top3, start3, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier13);
            ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;
            if (list.isEmpty()) {
                composer2.startReplaceGroup(354968673);
                StorageOverlayView.renderSectionAlt(ComposeLayout.columnWeight(columnScope2, Modifier.Companion, 1.0F, false, 2), composer2, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(354973285);
                StorageOverlayView.renderSection(new StorageOverlayView.MasonryLayout(list, columns), str, map4, StorageOverlayView.updateComposeState(ComposeLayout.columnWeight(columnScope2, Modifier.Companion, 1.0F, false, 2), columns, composer2, 0), composer2, 0);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
            StoragePresetsFeature.PageKeyHolderFallback uiStateCurrent = StoragePresetsFeature.INSTANCE.getUiStateCurrent();
            if (uiStateCurrent == null) {
                composer2.startReplaceGroup(-992269368);
                composer2.endReplaceGroup();
                map = null;
            } else {
                composer2.startReplaceGroup(-992269367);
                StorageOverlayView.renderSectionExtra(uiStateCurrent, ComposeUnits.offsetUnbox((Offset) state4.getValue()), composer2, StoragePresetsFeature.PageKeyHolderFallback.COUNT);
                composer2.endReplaceGroup();
            }
            StoragePresetsFeature.TimestampHolder uiStateFinal = StoragePresetsFeature.INSTANCE.getUiStateFinal();
            if (uiStateFinal == null) {
                composer2.startReplaceGroup(-992197758);
                composer2.endReplaceGroup();
                map = null;
            } else {
                composer2.startReplaceGroup(-992197757);
                InventoryPresetsView.renderSectionEntry(uiStateFinal, ComposeUnits.offsetUnbox((Offset) state4.getValue()), composer2, StoragePresetsFeature.TimestampHolder.COUNT);
                composer2.endReplaceGroup();
            }
            Offset uiStateShared = StoragePresetsFeature.INSTANCE.getUiStateShared();
            if (uiStateShared == null) {
                composer2.startReplaceGroup(-992116445);
                composer2.endReplaceGroup();
                map = null;
            } else {
                composer2.startReplaceGroup(-992116444);
                long val = ComposeUnits.offsetUnbox(uiStateShared);
                InventoryPresetsView.renderSectionSecondary(val, ComposeUnits.offsetUnbox((Offset) state4.getValue()), composer2, 0);
                composer2.endReplaceGroup();
            }
            StoragePageKey uiStateDerived = StoragePresetsFeature.INSTANCE.getUiStateDerived();
            if (uiStateDerived == null) {
                composer2.startReplaceGroup(-992042355);
                composer2.endReplaceGroup();
                map = null;
            } else {
                composer2.startReplaceGroup(-992042354);
                StorageOverlayView.renderSectionSecondaryAlt(uiStateDerived, composer2, StoragePageKey.COMPOSE_STABILITY);
                composer2.endReplaceGroup();
            }
            String uiStateScoped = StoragePresetsFeature.INSTANCE.getUiStateScoped();
            if (uiStateScoped == null) {
                composer2.startReplaceGroup(-991973721);
                composer2.endReplaceGroup();
                map = null;
            } else {
                composer2.startReplaceGroup(-991973720);
                InventoryPresetsView.renderSectionPrimaryAlt(uiStateScoped, composer2, 0);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentPrimary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(List list, int idx, Object obj, int offset, List list2, List list3, List list4, Function1 callback, List list5, List list6, List list7, int step, Function2 block, OverlayActionCallbacks overlayActionCallbacks, Collection collection, Function1 callback2, Function2 block2, Composer composer2, int cursor, int primaryChanged, int defaultFlags) {
        composer2 = composer2.startRestartGroup(2105673260);
        int index = cursor;
        int index2 = primaryChanged;
        if ((cursor & 6) == 0) {
            index = cursor | (((cursor & 8) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 4 : 2);
        }
        if ((cursor & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((cursor & 384) == 0) {
            index |= composer2.changedInstance(obj) ? 256 : 128;
        }
        if ((cursor & 3072) == 0) {
            index |= composer2.changed(offset) ? 2048 : 1024;
        }
        if ((cursor & 24576) == 0) {
            index |= ((cursor & 32768) == 0 ? composer2.changed(list2) : composer2.changedInstance(list2)) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((cursor & 196608) == 0) {
            index |= ((cursor & 262144) == 0 ? composer2.changed(list3) : composer2.changedInstance(list3)) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((cursor & 1572864) == 0) {
            index |= ((cursor & 2097152) == 0 ? composer2.changed(list4) : composer2.changedInstance(list4)) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((cursor & 12582912) == 0) {
            index |= composer2.changedInstance(callback) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            index |= 100663296;
        } else if ((cursor & 100663296) == 0) {
            index |= ((cursor & 134217728) == 0 ? composer2.changed(list5) : composer2.changedInstance(list5)) ? 67108864 : 33554432;
        }
        if ((defaultFlags & 512) != 0) {
            index |= 805306368;
        } else if ((cursor & 805306368) == 0) {
            index |= ((cursor & 1073741824) == 0 ? composer2.changed(list6) : composer2.changedInstance(list6)) ? 536870912 : 268435456;
        }
        if ((defaultFlags & 1024) != 0) {
            index2 = primaryChanged | 6;
        } else if ((primaryChanged & 6) == 0) {
            index2 = primaryChanged | (((primaryChanged & 8) == 0 ? composer2.changed(list7) : composer2.changedInstance(list7)) ? 4 : 2);
        }
        if ((defaultFlags & 2048) != 0) {
            index2 |= 48;
        } else if ((primaryChanged & 48) == 0) {
            index2 |= composer2.changed(step) ? 32 : 16;
        }
        if ((defaultFlags & 4096) != 0) {
            index2 |= 384;
        } else if ((primaryChanged & 384) == 0) {
            index2 |= composer2.changedInstance(block) ? 256 : 128;
        }
        if ((defaultFlags & 8192) != 0) {
            index2 |= 3072;
        } else if ((primaryChanged & 3072) == 0) {
            index2 |= composer2.changed(overlayActionCallbacks) ? 2048 : 1024;
        }
        if ((defaultFlags & 16384) != 0) {
            index2 |= 24576;
        } else if ((primaryChanged & 24576) == 0) {
            index2 |= ((primaryChanged & 32768) == 0 ? composer2.changed(collection) : composer2.changedInstance(collection)) ? 16384 : 8192;
        }
        if ((defaultFlags & 32768) != 0) {
            index2 |= 196608;
        } else if ((primaryChanged & 196608) == 0) {
            index2 |= composer2.changedInstance(callback2) ? 131072 : 65536;
        }
        if ((primaryChanged & 1572864) == 0) {
            index2 |= composer2.changedInstance(block2) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378 || (index2 & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 32) != 0) {
                list3 = CollectionsKt.emptyList();
            }
            if ((defaultFlags & 64) != 0) {
                list4 = null;
            }
            if ((defaultFlags & 128) != 0) {
                Object remembered = ComposeStateUtils.remember(composer2, () -> (Function1) (number -> StorageOverlayView.resolveLabelForCount(((java.lang.Number) number).intValue())));
                callback = (Function1) remembered;
            }
            if ((defaultFlags & 256) != 0) {
                list5 = null;
            }
            if ((defaultFlags & 512) != 0) {
                list6 = null;
            }
            if ((defaultFlags & 1024) != 0) {
                list7 = null;
            }
            if ((defaultFlags & 2048) != 0) {
                step = -1;
            }
            if ((defaultFlags & 4096) != 0) {
                block = null;
            }
            if ((defaultFlags & 8192) != 0) {
                overlayActionCallbacks = null;
            }
            if ((defaultFlags & 16384) != 0) {
                collection = CollectionsKt.emptyList();
            }
            if ((defaultFlags & 32768) != 0) {
                callback2 = null;
            }
            int index3 = (list.size() + 9 - 1) / 9;
            Object remembered2 = ComposeStateUtils.remember(composer2, () -> SnapshotIntStateKt.mutableIntStateOf(-1));
            MutableIntState intState2 = (MutableIntState) remembered2;
            Iterable iterable = list;
            Collection list8 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                ItemStack stack = (ItemStack) item;
                list8.add(CustomInventoryFeature.INSTANCE.resolveCountForItemStackPrimary(stack));
            }
            List list9 = (List) list8;
            float ratioPrimary = CustomInventoryFeature.INSTANCE.getRatioPrimary();
            Float amount = StorageOverlayView.resolveFactorForEnabled(offset >= 0, composer2, 0);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            long color2 = ComposeGraphics.colorWithAlpha(color, StoragePresetsFeature.INSTANCE.getUiStateResolved() != null ? 0.3F : 0.16F);
            long val = InventorySearchMatcher.INSTANCE.resolveTimestampForComposer(composer2, 6);
            long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.55F);
            long color4 = ComposeGraphics.colorWithAlpha(color, 0.3F);
            long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            int index4 = 0;
            Object item2 = composer2.consume(localDensity);
            Density density = (Density) item2;
            index4 = 0;
            remembered2 = ComposeStateUtils.remember(composer2, () -> new Offset[] { ComposeUnits.offsetBox(ComposeUnits.offsetZero()) });
            Offset[] offsets2 = (Offset[]) remembered2;
            int index5 = (idx - 16) / 2;
            Object cachedValue = composer2.rememberedValue();
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableLongState mutableLongState = SnapshotLongStateKt.mutableLongStateOf(System.nanoTime());
                composer2.updateRememberedValue(mutableLongState);
                remembered2 = mutableLongState;
            } else {
                remembered2 = cachedValue;
            }
            MutableLongState mutableLongState2 = (MutableLongState) remembered2;
            remembered2 = list3;
            boolean matched = (index & 458752) == 131072 || (index & 262144) != 0 && composer2.changedInstance(list3);
            cachedValue = composer2.rememberedValue();
            Object item3;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                item3 = new StorageOverlayView.ItemsTask(list3, mutableLongState2, null);
                remembered2 = list3;
                Function2 block3 = (Function2) item3;
                composer2.updateRememberedValue(block3);
                item3 = block3;
            }
            EffectsKt.LaunchedEffect(remembered2, (Function2) item3, composer2, 14 & index >> 15);
            remembered2 = Modifier.Companion;
            index4 = Math.min(9, RangesKt.coerceAtLeast(list.size(), 1)) * idx;
            float dpSize = ComposeUnits.dp((float) index4);
            index4 = index3 * idx;
            remembered2 = ComposeGraphics.background(ComposeLayout.sizeWH((Modifier) remembered2, dpSize, ComposeUnits.dp((float) index4)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), StorageOverlayView.CORNER_SHAPE_SECONDARY);
            boolean changed = composer2.changedInstance(offsets2);
            cachedValue = composer2.rememberedValue();
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                Modifier modifier = (Modifier) remembered2;
                item3 = ((kotlin.jvm.functions.Function1) layoutCoordinates -> StorageOverlayView.onOffsetArray(offsets2, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates));
                remembered2 = modifier;
                Function1 callback4 = (Function1) item3;
                composer2.updateRememberedValue(callback4);
                item3 = callback4;
            }
            remembered2 = OnGloballyPositionedModifierKt.onGloballyPositioned((Modifier) remembered2, (Function1) item3);
            item3 = obj;
            int count = list.size();
            int index6 = idx;
            MutableIntState intState3 = intState2;
            OverlayActionCallbacks overlayActionCallbacks2 = overlayActionCallbacks;
            Function1 callback5 = callback2;
            boolean matched2 = (index2 & 896) == 256 | composer2.changed(density) | (index & 112) == 32 | composer2.changedInstance(offsets2) | (index2 & 3670016) == 1048576;
            cachedValue = composer2.rememberedValue();
            Object item4;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item4 = cachedValue;
            } else {
                int index7 = count;
                Modifier modifier2 = (Modifier) remembered2;
                final kotlin.jvm.functions.Function2 captured5 = block;
                Function2 block4 = (number, boolVal) -> StorageOverlayView.onFunction(captured5, density, offsets2, block2, idx, ((java.lang.Number) number).intValue(), ((java.lang.Boolean) boolVal).booleanValue());
                remembered2 = modifier2;
                item3 = obj;
                count = index7;
                index6 = idx;
                intState3 = intState2;
                overlayActionCallbacks2 = overlayActionCallbacks;
                callback5 = callback2;
                composer2.updateRememberedValue(block4);
                item4 = block4;
            }
            remembered2 = ComposeInteraction.pointerHoverIcon(StorageOverlayView.transformModifier((Modifier) remembered2, item3, count, index6, intState3, overlayActionCallbacks2, callback5, (Function2) item4), PointerIcon.Companion.getHand(), false, 2);
            boolean matched3 = (index & 112) == 32 | composer2.changedInstance(list9) | composer2.changed(ratioPrimary) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(list)) | composer2.changed(color2) | ((index2 & 57344) == 16384 || (index2 & 32768) != 0 && composer2.changedInstance(collection)) | composer2.changed(color4);
            cachedValue = composer2.rememberedValue();
            if (!matched3 && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                Modifier modifier3 = (Modifier) remembered2;
                final java.util.Collection captured6 = collection;
                item3 = ((kotlin.jvm.functions.Function1) drawScope -> StorageOverlayView.onCount(idx, list9, ratioPrimary, intState2, list, color2, captured6, color4, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope));
                remembered2 = modifier3;
                Function1 callback6 = (Function1) item3;
                composer2.updateRememberedValue(callback6);
                item3 = callback6;
            }
            remembered2 = DrawModifierKt.drawBehind((Modifier) remembered2, (Function1) item3);
            boolean matched4 = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(list)) | (index & 112) == 32 | composer2.changed(index5) | ((index & 3670016) == 1048576 || (index & 2097152) != 0 && composer2.changedInstance(list4)) | ((index & 234881024) == 67108864 || (index & 134217728) != 0 && composer2.changedInstance(list5)) | (index & 29360128) == 8388608;
            cachedValue = composer2.rememberedValue();
            if (!matched4 && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                Modifier modifier4 = (Modifier) remembered2;
                final java.util.List captured7 = list4;
                final java.util.List captured8 = list5;
                final kotlin.jvm.functions.Function1 captured9 = callback;
                item3 = ((kotlin.jvm.functions.Function3) (graphics, number, number2) -> StorageOverlayView.onItems(list, idx, index5, captured7, captured8, intState2, captured9, (GuiGraphicsExtractor) graphics, ((java.lang.Number) number).floatValue(), ((java.lang.Number) number2).floatValue()));
                remembered2 = modifier4;
                Function3 content = (Function3) item3;
                composer2.updateRememberedValue(content);
                item3 = content;
            }
            remembered2 = ComposeGuiBridge.resolveModifierAlt((Modifier) remembered2, (Function3) item3);
            boolean matched5 = (index & 112) == 32 | ((index & 57344) == 16384 || (index & 32768) != 0 && composer2.changedInstance(list2)) | composer2.changed(val) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(list)) | composer2.changed(color) | composer2.changed(amount) | (index & 7168) == 2048 | (index2 & 112) == 32 | ((index & 3670016) == 1048576 || (index & 2097152) != 0 && composer2.changedInstance(list4)) | composer2.changed(color3) | ((index2 & 14) == 4 || (index2 & 8) != 0 && composer2.changedInstance(list7)) | ((index & 1879048192) == 536870912 || (index & 1073741824) != 0 && composer2.changedInstance(list6)) | composer2.changed(color5) | ((index & 458752) == 131072 || (index & 262144) != 0 && composer2.changedInstance(list3));
            cachedValue = composer2.rememberedValue();
            if (!matched5 && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                Modifier modifier5 = (Modifier) remembered2;
                final int captured10 = step;
                final java.util.List captured11 = list4;
                final java.util.List captured12 = list7;
                final java.util.List captured13 = list6;
                final java.util.List captured14 = list3;
                item3 = ((kotlin.jvm.functions.Function1) contentDrawScope -> StorageOverlayView.onCount(idx, list2, val, list, color, amount, offset, captured10, captured11, captured12, captured13, mutableLongState2, captured14, color3, color5, (androidx.compose.ui.graphics.drawscope.ContentDrawScope) contentDrawScope));
                remembered2 = modifier5;
                Function1 callback7 = (Function1) item3;
                composer2.updateRememberedValue(callback7);
                item3 = callback7;
            }
            BoxKt.Box(DrawModifierKt.drawWithContent((Modifier) remembered2, (Function1) item3), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final java.util.List captured15 = list3;
            final java.util.List captured16 = list4;
            final kotlin.jvm.functions.Function1 captured17 = callback;
            final java.util.List captured18 = list5;
            final java.util.List captured19 = list6;
            final java.util.List captured20 = list7;
            final int captured21 = step;
            final kotlin.jvm.functions.Function2 captured22 = block;
            final OverlayActionCallbacks captured23 = overlayActionCallbacks;
            final java.util.Collection captured24 = collection;
            final kotlin.jvm.functions.Function1 captured25 = callback2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContent(list, idx, obj, offset, list2, captured15, captured16, captured17, captured18, captured19, captured20, captured21, captured22, captured23, captured24, captured25, block2, cursor, primaryChanged, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit composeContentAlt(StoragePageKey storagePageKey, StorageSortAction storageSortAction, List list, StoragePresetStore storagePresetStore, StoragePresetsFeature presetsInfoFeature, ColumnScope columnScope, Composer composer, int idx) {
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
            StorageOverlayView.renderSectionFallback(storagePageKey, composer, StoragePageKey.COMPOSE_STABILITY);
            NebulaUiPrimitives.renderSection("Icon", null, composer, 6, 2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp4 = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, Companion);
            boolean matched = false;
            ItemStack stack = (ItemStack) storagePresetStore.getPrimaryObservableMap().get(storagePageKey);
            if (stack == null) {
                stack = (ItemStack) presetsInfoFeature.getUiState().getPrimaryObservableMap().get(storagePageKey);
                if (stack == null) {
                    stack = storagePageKey.getType() == StorageContainerKind.ENDER_CHEST ? StorageOverlayView.getItemStack() : StorageOverlayView.getItemStackPrimary();
                }
            }
            ItemStack stack2 = stack;
            modifier = Modifier.Companion;
            byte sizeDp5 = 32;
            boolean matched2 = false;
            modifier = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp5));
            boolean matched3 = false;
            boolean matched4 = false;
            Object obj = null;
            matched2 = composer.changedInstance(stack2);
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Object item2 = null;
                boolean matched5 = false;
                boolean matched6 = false;
                Modifier modifier5 = modifier;
                Function0 action = () -> StorageOverlayView.transformItemStackFallback(stack2);
                modifier = modifier5;
                matched3 = matched6;
                matched4 = matched5;
                obj = item2;
                composer.updateRememberedValue(action);
                item = action;
            }
            BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(modifier, matched3, matched4, (Function2) obj, (Function0) item, 7, null), composer, 0);
            String str = "Pick from items";
            matched2 = composer.changedInstance(storagePageKey);
            cachedValue = composer.rememberedValue();
            Object item3;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                String text = "Pick from items";
                Function0 action2 = () -> StorageOverlayView.onPresetsInfoFeatureSecondaryAlt(presetsInfoFeature, storagePageKey);
                str = text;
                Function0 action3 = action2;
                composer.updateRememberedValue(action3);
                item3 = action3;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item3, null, "image", null, false, composer, 3078, 52);
            String text2 = "Hypixel's";
            matched2 = composer.changedInstance(storagePageKey);
            cachedValue = composer.rememberedValue();
            Object item4;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item4 = cachedValue;
            } else {
                String text3 = "Hypixel's";
                Function0 action4 = () -> StorageOverlayView.onPresetsInfoFeatureFallback(presetsInfoFeature, storagePageKey);
                text2 = text3;
                Function0 action5 = action4;
                composer.updateRememberedValue(action5);
                item4 = action5;
            }
            NebulaUiPrimitives.renderSection(text2, (Function0) item4, null, null, null, storagePresetStore.getPrimaryObservableMap().containsKey(storagePageKey), composer, 6, 28);
            composer.endNode();
            NebulaUiPrimitives.renderSection("Sorter", null, composer, 6, 2);
            byte sizeDp6 = 6;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            byte sizeDp7 = 48;
            Modifier Companion2 = Modifier.Companion;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal2, top, composer, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, Companion2);
            Composer composer5 = composer;
            composer.startReplaceGroup(-1954524104);
            for (StorageSortAction storageSortAction2 : ((Iterable<StorageSortAction>)(StorageSortAction.getEntries()))) {
                String label = storageSortAction2.getLabel();
                boolean matched7 = composer5.changedInstance(storagePageKey) | composer5.changed(storageSortAction2.ordinal());
                matched2 = false;
                Object cachedValue2 = composer5.rememberedValue();
                Object item5;
                if (!matched7 && cachedValue2 != Composer.Companion.getEmpty()) {
                    item5 = cachedValue2;
                } else {
                    String text4 = label;
                    Function0 action6 = () -> StorageOverlayView.onPresetsInfoFeatureEntry(presetsInfoFeature, storagePageKey, storageSortAction2);
                    label = text4;
                    Function0 action7 = action6;
                    composer5.updateRememberedValue(action7);
                    item5 = action7;
                }
                NebulaUiPrimitives.renderSection(label, (Function0) item5, null, null, storageSortAction2 == storageSortAction ? ButtonStyleVariant.Primary : ButtonStyleVariant.Secondary, storageSortAction2 != StorageSortAction.AUTO_SORT || list != null, composer5, 0, 12);
            }
            composer5.endReplaceGroup();
            composer.endNode();
            String text5 = switch(storageSortAction) {
                case NONE ->
                    list == null ? "Open the page once to use Auto Sort." : "The sorter leaves this page alone. Presets still take items from it.";
                case AUTO_SORT ->
                    "Every item has its slot. Sorting puts reserved items back and moves the rest to the stash.";
                case STASH ->
                    "A general store: stacks merge and items group by type, across all stash pages.";
                default ->
                    throw new NoWhenBranchMatchedException();
            };
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(12);
            long sp2 = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text5, null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer, 24576, 48, 129002);
            if (storageSortAction == StorageSortAction.AUTO_SORT && list != null) {
                composer.startReplaceGroup(-1829023510);
                NebulaUiPrimitives.renderSection("Layout", null, composer, 6, 2);
                sizeDp6 = 6;
                androidx.compose.foundation.layout.Arrangement.Horizontal horizontal3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
                sizeDp7 = 48;
                Modifier Companion3 = Modifier.Companion;
                androidx.compose.ui.Alignment.Vertical top2 = Alignment.Companion.getTop();
                MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(horizontal3, top2, composer, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy4, Companion3);
                String text6 = "Edit Layout";
                matched = composer.changedInstance(storagePageKey);
                Object cachedValue3 = composer.rememberedValue();
                matched2 = false;
                Object item6;
                if (!matched && cachedValue3 != Composer.Companion.getEmpty()) {
                    item6 = cachedValue3;
                } else {
                    String text7 = "Edit Layout";
                    Function0 action8 = () -> StorageOverlayView.onPresetsInfoFeatureExtraAlt(presetsInfoFeature, storagePageKey);
                    text6 = text7;
                    Function0 action9 = action8;
                    composer.updateRememberedValue(action9);
                    item6 = action9;
                }
                NebulaUiPrimitives.renderSection(text6, (Function0) item6, null, "pencil", null, false, composer, 3078, 52);
                String text8 = "Save Layout";
                matched = composer.changedInstance(storagePageKey);
                Object cachedValue4 = composer.rememberedValue();
                matched2 = false;
                Object item7;
                if (!matched && cachedValue4 != Composer.Companion.getEmpty()) {
                    item7 = cachedValue4;
                } else {
                    String text9 = "Save Layout";
                    Function0 action10 = () -> StorageOverlayView.onPresetsInfoFeatureAux(presetsInfoFeature, storagePageKey);
                    text8 = text9;
                    Function0 action11 = action10;
                    composer.updateRememberedValue(action11);
                    item7 = action11;
                }
                NebulaUiPrimitives.renderSection(text8, (Function0) item7, null, "check", null, false, composer, 3078, 52);
                composer.endNode();
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1828677550);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionAlt(StoragePageKey storagePageKey, List list, String str, Composer composer2, int idx) {
        int index = 0;
        composer2 = composer2.startRestartGroup(1906348043);
        int index2 = idx;
        if ((idx & 6) == 0) {
            index2 = idx | (((idx & 8) == 0 ? composer2.changed(storagePageKey) : composer2.changedInstance(storagePageKey)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index2 |= ((idx & 64) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index2 |= composer2.changed(str) ? 256 : 128;
        }
        if (composer2.shouldExecute((index2 & 147) != 146, index2 & 1)) {
            Object list2;
            if (str.length() == 0) {
                list2 = null;
            } else {
                Iterable iterable = list;
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    ItemStack stack = (ItemStack) item;
                    list3.add(!InventorySearchMatcher.INSTANCE.canHandleItemStack(stack, str));
                }
                list2 = list3;
            }
            List list4;
            label240: {
                list4 = ((List) list2);
                Pair uiStateAux = StoragePresetsFeature.INSTANCE.getUiStateAux();
                if (uiStateAux != null) {
                    Pair pair = uiStateAux;
                    Pair pair2 = Objects.equals(pair.getFirst(), storagePageKey) ? pair : null;
                    if (pair2 != null) {
                        index = ((Number) pair2.getSecond()).intValue();
                        break label240;
                    }
                }
                index = -1;
            }
            int index3 = index;
            Iterable stateList = StoragePresetsFeature.INSTANCE.getStateList();
            Collection list5 = new ArrayList();
            boolean matched = false;
            for (Object item2 : stateList) {
                StoragePresetsFeature.PageKeyHolderExtra pageKeyHolderExtra = (StoragePresetsFeature.PageKeyHolderExtra) item2;
                if (Objects.equals(pageKeyHolderExtra.getPageKey(), storagePageKey)) {
                    list5.add(item2);
                }
            }
            stateList = (List) list5;
            list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(stateList, 10));
            matched = false;
            for (Object item3 : stateList) {
                StoragePresetsFeature.PageKeyHolderExtra pageKeyHolderExtra2 = (StoragePresetsFeature.PageKeyHolderExtra) item3;
                list5.add(TuplesKt.to(pageKeyHolderExtra2.getCount(), pageKeyHolderExtra2.getTimestamp()));
            }
            List list6 = (List) list5;
            List list7 = StoragePresetsFeature.INSTANCE.getUiStatePrimary().getNONEEnum(storagePageKey) == StorageSortAction.AUTO_SORT ? (List) StoragePresetsFeature.INSTANCE.getUiStatePrimary().getAlternateObservableMap().get(storagePageKey) : null;
            if (list7 == null) {
                list2 = null;
            } else {
                List list8 = list7;
                matched = false;
                Iterable indices = CollectionsKt.getIndices(list);
                Collection list9 = new ArrayList(CollectionsKt.collectionSizeOrDefault(indices, 10));
                Iterator it = indices.iterator();
                while (it.hasNext()) {
                    int index4 = ((IntIterator) it).nextInt();
                    PresetItemMatcher orNull = (PresetItemMatcher) CollectionsKt.getOrNull(list8, index4);
                    PresetItemMatcher presetItemMatcher;
                    if (orNull != null) {
                        PresetItemMatcher presetItemMatcher2 = orNull;
                        presetItemMatcher = ((ItemStack) list.get(index4)).isEmpty() ? presetItemMatcher2 : null;
                    } else {
                        presetItemMatcher = null;
                    }
                    list9.add(presetItemMatcher);
                }
                list2 = list9;
            }
            List list10 = ((List) list2);
            matched = (index2 & 14) == 4 || (index2 & 8) != 0 && composer2.changed(storagePageKey);
            Object collection = composer2.rememberedValue();
            if (!matched && collection != Composer.Companion.getEmpty()) {
                list2 = ((collection));
            } else {
                Object overlayActionCallbacks = new OverlayActionCallbacks(((kotlin.jvm.functions.Function2) (number, boolVal) -> StorageOverlayView.matchesPresetsInfoFeature(StoragePresetsFeature.INSTANCE, storagePageKey, ((java.lang.Number) number).intValue(), ((java.lang.Boolean) boolVal).booleanValue())), ((kotlin.jvm.functions.Function1) (_a0) -> { ((StoragePresetsFeature) (StoragePresetsFeature.INSTANCE)).applyCountPrimary(((Integer) _a0).intValue()); return kotlin.Unit.INSTANCE; }), ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) (StoragePresetsFeature.INSTANCE)).updateStateInitial(); return kotlin.Unit.INSTANCE; }));
                composer2.updateRememberedValue(overlayActionCallbacks);
                list2 = ((overlayActionCallbacks));
            }
            Object overlayActionCallbacks2 = (list2);
            list2 = list;
            byte sizeDp = 18;
            StoragePageKey storagePageKey2 = storagePageKey;
            int index5 = index3;
            List list11 = list4;
            List list12 = list6;
            List list13;
            if (list10 == null) {
                list13 = null;
            } else {
                Iterable iterable2 = list10;
                byte sizeDp2 = 18;
                matched = false;
                collection = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                for (Object item4 : iterable2) {
                    PresetItemMatcher presetItemMatcher3 = (PresetItemMatcher) item4;
                    ((Collection) collection).add(presetItemMatcher3 != null ? presetItemMatcher3.getPreviewStack() : null);
                }
                List list14 = (List) collection;
                list2 = list;
                sizeDp = sizeDp2;
                storagePageKey2 = storagePageKey;
                index5 = index3;
                list11 = list4;
                list12 = list6;
                list13 = list14;
            }
            matched = composer2.changedInstance(list10);
            Object obj = ComposeStateUtils.remember(composer2, matched, () -> (Function1) (number -> StorageOverlayView.resolveLabelForItems(list10, StoragePresetsFeature.INSTANCE, ((java.lang.Number) number).intValue())));
            Collection collection2;
            Object item5;
            Object item6;
            Object item7;
            byte sizeDp3;
            Object item8;
            OverlayActionCallbacks overlayActionCallbacks3;
            label182: {
                obj = (Function1) obj;
                item5 = null;
                item6 = null;
                item7 = null;
                sizeDp3 = 0;
                item8 = null;
                overlayActionCallbacks3 = ((OverlayActionCallbacks) overlayActionCallbacks2);
                StoragePresetsFeature.PageKeyHolderPrimary uiStateFormatted = StoragePresetsFeature.INSTANCE.getUiStateFormatted();
                if (uiStateFormatted != null) {
                    StoragePresetsFeature.PageKeyHolderPrimary pageKeyHolderPrimary = uiStateFormatted;
                    Object item9 = null;
                    byte sizeDp4 = 0;
                    Object item10 = null;
                    Object item11 = null;
                    Object item12 = null;
                    Function1 callback2 = (Function1) obj;
                    List list19 = list13;
                    List list20 = list12;
                    List list21 = list11;
                    int index6 = index5;
                    StoragePageKey storagePageKey4 = storagePageKey2;
                    byte sizeDp5 = sizeDp;
                    List list22 = ((List) list2);
                    boolean matched2 = Objects.equals(pageKeyHolderPrimary.getPageKey(), storagePageKey);
                    list2 = list22;
                    sizeDp = sizeDp5;
                    storagePageKey2 = storagePageKey4;
                    index5 = index6;
                    list11 = list21;
                    list12 = list20;
                    list13 = list19;
                    obj = callback2;
                    item5 = item12;
                    item6 = item11;
                    item7 = item10;
                    sizeDp3 = sizeDp4;
                    item8 = item9;
                    overlayActionCallbacks3 = ((OverlayActionCallbacks) overlayActionCallbacks2);
                    StoragePresetsFeature.PageKeyHolderPrimary pageKeyHolderPrimary2 = matched2 ? pageKeyHolderPrimary : null;
                    if ((matched2 ? pageKeyHolderPrimary : null) != null) {
                        SnapshotStateList stateList2 = pageKeyHolderPrimary2.getStateList();
                        if (stateList2 != null) {
                            collection2 = stateList2;
                            break label182;
                        }
                    }
                }
                collection2 = CollectionsKt.emptyList();
            }
            matched = (index2 & 14) == 4 || (index2 & 8) != 0 && composer2.changedInstance(storagePageKey);
            Object remembered = ComposeStateUtils.remember(composer2, matched, () -> (Function1) (number -> StorageOverlayView.onPresetsInfoFeatureExtra(StoragePresetsFeature.INSTANCE, storagePageKey, ((java.lang.Number) number).intValue())));
            remembered = (Function1) remembered;
            matched = (index2 & 14) == 4 || (index2 & 8) != 0 && composer2.changedInstance(storagePageKey);
            Object remembered2 = ComposeStateUtils.remember(composer2, matched, () -> (Function2) ((number, boolVal) -> StorageOverlayView.onPresetsInfoFeaturePrimary(StoragePresetsFeature.INSTANCE, storagePageKey, ((java.lang.Number) number).intValue(), ((java.lang.Boolean) boolVal).booleanValue())));
            StorageOverlayView.renderSection(((List) list2), sizeDp, storagePageKey2, index5, list11, list12, list13, (Function1) obj, (List) item5, (List) item6, (List) item7, sizeDp3, (Function2) item8, overlayActionCallbacks3, collection2, (Function1) remembered, (Function2) remembered2, composer2, 48 | 14 & index2 >> 3 | StoragePageKey.COMPOSE_STABILITY << 6 | 896 & index2 << 6, 0, 7936);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentAlt(storagePageKey, list, str, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(StoragePageKey storagePageKey, int idx, Composer composer2, int changed) {
        int index = 0;
        Object obj = null;
        Object item3 = null;
        composer2 = composer2.startRestartGroup(2061361184);
        int index2 = changed;
        if ((changed & 6) == 0) {
            index2 = changed | (((changed & 8) == 0 ? composer2.changed(storagePageKey) : composer2.changedInstance(storagePageKey)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index2 |= composer2.changed(idx) ? 32 : 16;
        }
        if (composer2.shouldExecute((index2 & 19) != 18, index2 & 1)) {
            List list = (List) StoragePresetsFeature.INSTANCE.getUiStatePrimary().getAlternateObservableMap().get(storagePageKey);
            if (list == null) {
                list = CollectionsKt.emptyList();
            }
            List list2 = list;
            Integer intVal = StoragePresetsFeature.INSTANCE.getUiStateCached() != null ? StoragePresetsFeature.INSTANCE.getUiStatePending() : null;
            ArrayList list3 = new ArrayList(idx);
            for (int i = 0; i < idx; i++) {
                list3.add(intVal != null && i == intVal ? null : (PresetItemMatcher) CollectionsKt.getOrNull(list2, i));
            }
            List list4;
            label149: {
                list4 = list3;
                StoragePresetsFeature.PageKeyHolderFallback uiStateCurrent = StoragePresetsFeature.INSTANCE.getUiStateCurrent();
                if (uiStateCurrent != null) {
                    StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback = uiStateCurrent;
                    StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback2 = Objects.equals(pageKeyHolderFallback.getPageKey(), storagePageKey) ? pageKeyHolderFallback : null;
                    if (pageKeyHolderFallback2 != null) {
                        index = pageKeyHolderFallback2.getCount();
                        break label149;
                    }
                }
                index = -1;
            }
            int index3 = index;
            Iterable iterable = list4;
            boolean flag = false;
            Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                label137: {
                    PresetItemMatcher presetItemMatcher = (PresetItemMatcher) item;
                    if (presetItemMatcher != null) {
                        obj = presetItemMatcher.getPreviewStack();
                        if (obj != null) {
                            break label137;
                        }
                    }
                    obj = ItemStack.EMPTY;
                }
                list5.add(obj);
            }
            list = (List) list5;
            Pair pair = TuplesKt.to("layout", storagePageKey);
            iterable = list4;
            Object item4 = null;
            Object item5 = null;
            Object item6 = null;
            Object item7 = null;
            Pair pair2 = pair;
            byte sizeDp = 18;
            List list6 = list;
            flag = false;
            list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item2 : iterable) {
                label125: {
                    PresetItemMatcher presetItemMatcher2 = (PresetItemMatcher) item2;
                    if (presetItemMatcher2 != null) {
                        ItemIdentifierType matchMode = presetItemMatcher2.getMatchMode();
                        if (matchMode != null) {
                            item3 = matchMode.getLabel();
                            break label125;
                        }
                    }
                    item3 = null;
                }
                list5.add(item3);
            }
            List list7 = (List) list5;
            list = list6;
            byte sizeDp2 = sizeDp;
            pair = pair2;
            int index4 = index3;
            Object item8 = item7;
            Object item9 = item6;
            Object item10 = item5;
            Object item11 = item4;
            List list8 = list7;
            Object item12 = null;
            Object item13 = null;
            byte sizeDp3 = 0;
            flag = (index2 & 14) == 4 || (index2 & 8) != 0 && composer2.changedInstance(storagePageKey);
            Object cachedValue = composer2.rememberedValue();
            Object item14;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item14 = cachedValue;
            } else {
                byte sizeDp4 = 0;
                Object item15 = null;
                Object item16 = null;
                Function2 block = (number, offset) -> StorageOverlayView.onPresetsInfoFeature(StoragePresetsFeature.INSTANCE, storagePageKey, ((java.lang.Number) number).intValue(), (androidx.compose.ui.geometry.Offset) offset);
                list = list6;
                sizeDp2 = sizeDp;
                pair = pair2;
                index4 = index3;
                item8 = item7;
                item9 = item6;
                item10 = item5;
                item11 = item4;
                list8 = list7;
                item12 = item16;
                item13 = item15;
                sizeDp3 = sizeDp4;
                composer2.updateRememberedValue(block);
                item14 = block;
            }
            item14 = (Function2) item14;
            Object item17 = null;
            Object item18 = null;
            Object item19 = null;
            flag = (index2 & 14) == 4 || (index2 & 8) != 0 && composer2.changedInstance(storagePageKey);
            cachedValue = composer2.rememberedValue();
            Object item20;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item20 = cachedValue;
            } else {
                Object item21 = null;
                Object item22 = null;
                Object item23 = null;
                Function2 block2 = (Function2) item14;
                byte sizeDp5 = sizeDp3;
                Object item24 = item13;
                Object item25 = item12;
                list7 = list8;
                item4 = item11;
                item5 = item10;
                item6 = item9;
                item7 = item8;
                int index5 = index4;
                pair2 = pair;
                sizeDp = sizeDp2;
                list6 = list;
                Function2 block3 = (number, boolVal) -> StorageOverlayView.onPresetsInfoFeatureAlt(StoragePresetsFeature.INSTANCE, storagePageKey, ((java.lang.Number) number).intValue(), ((java.lang.Boolean) boolVal).booleanValue());
                list = list6;
                sizeDp2 = sizeDp;
                pair = pair2;
                index4 = index5;
                item8 = item7;
                item9 = item6;
                item10 = item5;
                item11 = item4;
                list8 = list7;
                item12 = item25;
                item13 = item24;
                sizeDp3 = sizeDp5;
                item14 = block2;
                item17 = item23;
                item18 = item22;
                item19 = item21;
                composer2.updateRememberedValue(block3);
                item20 = block3;
            }
            StorageOverlayView.renderSection(list, sizeDp2, pair, index4, (List) item8, (List) item9, (List) item10, (Function1) item11, list8, (List) item12, (List) item13, sizeDp3, (Function2) item14, (OverlayActionCallbacks) item17, (Collection) item18, (Function1) item19, (Function2) item20, composer2, 24624 | StoragePageKey.COMPOSE_STABILITY << 6, 0, 61152);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentAlt(storagePageKey, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(StoragePageKey storagePageKey, String str, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(1534930142);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(storagePageKey) : composer2.changedInstance(storagePageKey)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(idx) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            List list = (List) StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey);
            boolean flag = StoragePresetsFeature.INSTANCE.getUiStatePrimary().getObservableList().contains(storagePageKey) || str.length() > 0 && idx == 0;
            boolean matched = Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateExtra(), storagePageKey);
            boolean matched2 = Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateActive(), storagePageKey);
            boolean matched3 = matched || matched2;
            Modifier Companion = Modifier.Companion;
            short mask = 168;
            Companion = ClipKt.clip(ComposeLayout.width(Companion, ComposeUnits.dp((float) mask)), StorageOverlayView.CORNER_SHAPE_PRIMARY);
            long val;
            if (matched2) {
                composer2.startReplaceGroup(1894100529);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1894101969);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
                val = color2;
            }
            Companion = ComposeGraphics.backgroundDefault(Companion, val, null, 2);
            float amount;
            if (matched3) {
                byte sizeDp = 1;
                amount = ComposeUnits.dp((float) sizeDp);
            } else {
                double value = 0.5;
                amount = ComposeUnits.dp((float) value + 0.0F);
            }
            long val2;
            if (matched3) {
                composer2.startReplaceGroup(1894105131);
                long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            } else {
                composer2.startReplaceGroup(1894106117);
                long color4 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            }
            Companion = ComposeGraphics.border(Companion, amount, val2, StorageOverlayView.CORNER_SHAPE_PRIMARY);
            byte sizeDp2 = 3;
            Modifier modifier = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            composer2.startReplaceGroup(-1614730791);
            StorageOverlayView.renderSectionAlt(storagePageKey, matched, str.length() > 0, idx, composer2, StoragePageKey.COMPOSE_STABILITY | 14 & index | 7168 & index << 3);
            if (flag && !matched2) {
                composer2.endReplaceGroup();
            } else {
                Companion = Modifier.Companion;
                byte sizeDp4 = 2;
                SpacerKt.Spacer(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp4)), composer2, 6);
                Companion = Modifier.Companion;
                sizeDp4 = 90;
                Modifier modifier3 = ComposeLayout.heightIn(Companion, ComposeUnits.dp((float) sizeDp4), 0.0F, 2);
                byte sizeDp5 = 6;
                Alignment topStart = Alignment.Companion.getTopStart();
                boolean matched4 = false;
                MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched4);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
                if (list == null) {
                    composer2.startReplaceGroup(559330097);
                    StorageOverlayView.renderSectionPrimary(storagePageKey, composer2, StoragePageKey.COMPOSE_STABILITY | 14 & index);
                    composer2.endReplaceGroup();
                } else if (matched2) {
                    composer2.startReplaceGroup(559331485);
                    StorageOverlayView.renderSectionAlt(storagePageKey, list.size(), composer2, StoragePageKey.COMPOSE_STABILITY | 14 & index);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(559333149);
                    StorageOverlayView.renderSectionAlt(storagePageKey, list, str, composer2, StoragePageKey.COMPOSE_STABILITY | 14 & index | 896 & index << 3);
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContent(storagePageKey, str, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
