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
final class StorageOverlayViewComponents {
    private StorageOverlayViewComponents() {}

    static void renderSection(int idx, boolean flag, Composer composer2, int changed) {
        String str = null;
        composer2 = composer2.startRestartGroup(-2053372757);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            StorageSnapshotState uiState = StoragePresetsFeature.INSTANCE.getUiState();
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 16;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            TextStyle textStyle2 = StorageOverlayView.textStyle;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Storage", null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer2, 6, 12607488, 114682);
            modifier = Modifier.Companion;
            byte sizeDp2 = 4;
            SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            StoragePageKey uiStateResolved = StoragePresetsFeature.INSTANCE.getUiStateResolved();
            String text;
            if (StoragePresetsFeature.INSTANCE.isUiStateMapped() && StoragePresetsFeature.INSTANCE.isUiStateGrouped()) {
                text = "Reading pages to sort...";
            } else if (StoragePresetsFeature.INSTANCE.getUiStateIndexed() != null) {
                label122: {
                    InventoryPreset inventoryPreset = StoragePresetsFeature.INSTANCE.getUiStatePrimary().resolveTextPrimary(StoragePresetsFeature.INSTANCE.getUiStateIndexed());
                    if (inventoryPreset != null) {
                        str = inventoryPreset.getName();
                        if (str != null) {
                            break label122;
                        }
                    }
                    str = "preset";
                }
                text = "Applying " + str + ", " + StoragePresetsFeature.INSTANCE.getCountStateFallback() + " left, Esc stops";
            } else if (StoragePresetsFeature.INSTANCE.isUiStateFiltered()) {
                text = "Putting away, " + StoragePresetsFeature.INSTANCE.getCountStateFallback() + " left, Esc stops";
            } else if (StoragePresetsFeature.INSTANCE.isUiStateSorted()) {
                text = "";
            } else if (StoragePresetsFeature.INSTANCE.isUiStateMapped()) {
                text = "Sorting, " + StoragePresetsFeature.INSTANCE.getCountStateFallback() + " left, Esc stops";
            } else if (uiStateResolved != null) {
                text = "Click an item for " + StoragePresetsFeature.INSTANCE.getUiStatePrimary().getText(uiStateResolved) + "'s icon, Esc cancels";
            } else if (StoragePresetsFeature.INSTANCE.isReadySecondary() && !uiState.getObservableList().isEmpty()) {
                Iterable observableList = uiState.getObservableList();
                int index2;
                if (observableList instanceof Collection && ((Collection) observableList).isEmpty()) {
                    index2 = 0;
                } else {
                    int index3 = 0;
                    for (Object item : observableList) {
                        StoragePageKey storagePageKey = (StoragePageKey) item;
                        if (uiState.getPrimaryObservableList().contains(storagePageKey)) {
                            if (++index3 < 0) {
                                CollectionsKt.throwCountOverflow();
                            }
                        }
                    }
                    index2 = index3;
                }
                text = "Reading " + index2 + "/" + uiState.getObservableList().size();
            } else {
                text = StoragePresetsFeature.INSTANCE.isReadySecondary() ? "Reading..." : (flag ? (idx == 1 ? "1 item" : idx + " items") : "");
            }
            String text2 = text;
            Modifier modifier4 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            long val;
            if (uiStateResolved == null && !StoragePresetsFeature.INSTANCE.isUiStateMapped()) {
                composer2.startReplaceGroup(498641436);
                long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(498640444);
                long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color3;
            }
            long val2 = val;
            TextStyle textStyle3 = StorageOverlayView.textStyleSecondary;
            int index4 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, modifier4, val2, null, 0L, null, null, null, 0L, null, null, 0L, index4, false, 1, 0, null, textStyle3, composer2, 0, 12607872, 110584);
            StorageOverlayView.renderSectionPrimary(composer2, 0);
            modifier = Modifier.Companion;
            byte sizeDp3 = 3;
            SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
            if (StoragePresetsFeature.INSTANCE.isUiStateMapped() && !StoragePresetsFeature.INSTANCE.isUiStateSorted()) {
                composer2.startReplaceGroup(-1721697482);
                StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-2103184271, true, ((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentAlt(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1721558292);
                StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-1540398278, true, ((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentPrimaryAlt(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                modifier = Modifier.Companion;
                byte sizeDp4 = 3;
                SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp4)), composer2, 6);
                modifier = Modifier.Companion;
                boolean matched = false;
                Object rememberedPresets = composer2.rememberedValue();
                byte sizeDp5 = 0;
                Object obj;
                if (rememberedPresets == Composer.Companion.getEmpty()) {
                    Modifier modifier5 = modifier;
                    obj = ((kotlin.jvm.functions.Function0) () -> StorageOverlayView.onPresetsInfoFeaturePrimary(StoragePresetsFeature.INSTANCE));
                    modifier = modifier5;
                    Function0 action = (Function0) obj;
                    composer2.updateRememberedValue(action);
                    obj = action;
                } else {
                    obj = rememberedPresets;
                }
                Modifier modifier6 = StorageOverlayView.transformModifier(modifier, (Function0) obj);
                sizeDp5 = 0;
                Alignment topStart = Alignment.Companion.getTopStart();
                matched = false;
                MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
                StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(362355072, true, ((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentSecondary(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            modifier = Modifier.Companion;
            byte sizeDp6 = 3;
            SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp6)), composer2, 6);
            StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-916196714, true, ((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentFallback(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContent(idx, flag, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit onCount(int idx, List list, long longVal, List list2, long longVal2, Float floatVal, int offset, int step, List list3, List list4, List list5, MutableLongState mutableLongState, List list6, long longVal3, long longVal4, ContentDrawScope contentDrawScope) {
        contentDrawScope.drawContent();
        int index = 0;
        float amount = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(contentDrawScope, ComposeUnits.dp((float) idx));
        if (list != null) {
            Iterator it = list.iterator();
            index = 0;
            while (it.hasNext()) {
                int index2 = index++;
                boolean flag = (Boolean) it.next();
                if (flag) {
                    DrawScope drawScope = contentDrawScope;
                    long val = StorageOverlayView.resolveTimestampForCount(index2, amount);
                    long val2 = (long) Float.floatToRawIntBits(amount);
                    long val3 = (long) Float.floatToRawIntBits(amount);
                    ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope, longVal, val, ComposeUnits.sizeRaw(val2 << 32 | val3 & 4294967295L), 0.0F, null, null, 0, 120, null);
                } else if (!((ItemStack) list2.get(index2)).isEmpty()) {
                    DrawScope drawScope2 = contentDrawScope;
                    long val4 = StorageOverlayView.resolveTimestampForCount(index2, amount);
                    long val5 = (long) Float.floatToRawIntBits(amount);
                    long val6 = (long) Float.floatToRawIntBits(amount);
                    StorageOverlayView.processDrawScope(drawScope2, longVal2, val4, ComposeUnits.sizeRaw(val5 << 32 | val6 & 4294967295L));
                }
            }
        }
        if (floatVal != null && ((0 <= offset) && (offset < list2.size()))) {
            DrawScope drawScope3 = contentDrawScope;
            long color = ComposeGraphics.colorWithAlpha(longVal2, floatVal);
            long val7 = StorageOverlayView.resolveTimestampForCount(offset, amount);
            long val8 = (long) Float.floatToRawIntBits(amount);
            long val9 = (long) Float.floatToRawIntBits(amount);
            StorageOverlayView.processDrawScope(drawScope3, color, val7, ComposeUnits.sizeRaw(val8 << 32 | val9 & 4294967295L));
        }
        if ((0 <= step) && (step < list2.size())) {
            DrawScope drawScope4 = contentDrawScope;
            long val10 = StorageOverlayView.resolveTimestampForCount(step, amount);
            long val11 = (long) Float.floatToRawIntBits(amount);
            long val12 = (long) Float.floatToRawIntBits(amount);
            StorageOverlayView.processDrawScope(drawScope4, longVal2, val10, ComposeUnits.sizeRaw(val11 << 32 | val12 & 4294967295L));
        }
        if (list3 != null) {
            Iterable iterable = list3;
            int index3 = 0;
            for (Object item : iterable) {
                int index4 = index3++;
                if (index4 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                ItemStack stack = (ItemStack) item;
                if (stack != null) {
                    ItemStack orNull = (ItemStack) CollectionsKt.getOrNull(list2, index4);
                    if ((orNull != null) && (orNull.isEmpty())) {
                        DrawScope drawScope5 = contentDrawScope;
                        long val13 = StorageOverlayView.resolveTimestampForCount(index4, amount);
                        long val14 = (long) Float.floatToRawIntBits(amount);
                        long val15 = (long) Float.floatToRawIntBits(amount);
                        ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope5, longVal3, val13, ComposeUnits.sizeRaw(val14 << 32 | val15 & 4294967295L), 0.0F, null, null, 0, 120, null);
                    }
                }
            }
        }
        if (list4 != null) {
            Iterable iterable2 = list4;
            int index5 = 0;
            for (Object item2 : iterable2) {
                int index6 = index5++;
                if (index6 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                boolean matched = (Boolean) item2;
                if (matched) {
                    DrawScope drawScope6 = contentDrawScope;
                    long val16 = StorageOverlayView.resolveTimestampForCount(index6, amount);
                    long val17 = (long) Float.floatToRawIntBits(amount);
                    long val18 = (long) Float.floatToRawIntBits(amount);
                    ComposeGraphicsReflectBridge.DrawScope_drawRect_n_J9OG0$default(drawScope6, longVal3, val16, ComposeUnits.sizeRaw(val17 << 32 | val18 & 4294967295L), 0.0F, null, null, 0, 120, null);
                }
            }
        }
        if (list5 != null) {
            Iterable iterable3 = list5;
            int index7 = 0;
            for (Object item3 : iterable3) {
                int index8 = index7++;
                if (index8 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                boolean matched2 = (Boolean) item3;
                if (matched2) {
                    long val19 = StorageOverlayView.resolveTimestampForCount(index8, amount);
                    float amount2 = amount * 0.3F;
                    byte sizeDp = 1;
                    float amount3 = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(contentDrawScope, ComposeUnits.dp((float) sizeDp));
                    DrawScope drawScope7 = contentDrawScope;
                    long val20 = (long) Float.floatToRawIntBits(amount2);
                    long val21 = (long) Float.floatToRawIntBits(amount2);
                    long val22 = ComposeUnits.offsetPlus(val19, ComposeUnits.offset(val20 << 32 | val21 & 4294967295L));
                    float amount4 = amount - amount2;
                    float amount5 = amount - amount2;
                    val20 = (long) Float.floatToRawIntBits(amount4);
                    val21 = (long) Float.floatToRawIntBits(amount5);
                    ComposeGraphics.drawLine(drawScope7, longVal4, val22, ComposeUnits.offsetPlus(val19, ComposeUnits.offset(val20 << 32 | val21 & 4294967295L)), amount3, 0, null, 0.0F, null, 0, 496);
                    drawScope7 = contentDrawScope;
                    float amount6 = amount - amount2;
                    val20 = (long) Float.floatToRawIntBits(amount6);
                    val21 = (long) Float.floatToRawIntBits(amount2);
                    val22 = ComposeUnits.offsetPlus(val19, ComposeUnits.offset(val20 << 32 | val21 & 4294967295L));
                    float amount7 = amount - amount2;
                    val20 = (long) Float.floatToRawIntBits(amount2);
                    val21 = (long) Float.floatToRawIntBits(amount7);
                    ComposeGraphics.drawLine(drawScope7, longVal4, val22, ComposeUnits.offsetPlus(val19, ComposeUnits.offset(val20 << 32 | val21 & 4294967295L)), amount3, 0, null, 0.0F, null, 0, 496);
                }
            }
        }
        long longValue = mutableLongState.getLongValue();
        for (Pair pair : ((Iterable<kotlin.Pair>)(list6))) {
            int index9 = ((Number) pair.component1()).intValue();
            long val23 = ((Number) pair.component2()).longValue();
            float amount8 = (float) (longValue - val23) / (float) 300000000L;
            if (((0.0F <= amount8) && (amount8 <= 1.0F)) && ((0 <= index9) && (index9 < list2.size()))) {
                DrawScope drawScope8 = contentDrawScope;
                long val24 = StorageOverlayView.resolveTimestampForCount(index9, amount);
                long val25 = (long) Float.floatToRawIntBits(amount);
                long val26 = (long) Float.floatToRawIntBits(amount);
                InventorySkinOverlayView.INSTANCE.applyDrawScope(drawScope8, amount8, val24, ComposeUnits.sizeRaw(val25 << 32 | val26 & 4294967295L), longVal2);
            }
        }
        return Unit.INSTANCE;
    }

    static Unit composeContentAlt(PresetItemMatcher presetItemMatcher, StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback, ItemStack stack, StoragePresetsFeature presetsInfoFeature, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            if (presetItemMatcher == null) {
                composer.startReplaceGroup(-170439032);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-170938752);
                Modifier Companion = Modifier.Companion;
                byte sizeDp = 4;
                Modifier modifier = ComposeLayout.paddingHVDefault(Companion, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
                long color = ThemeColors.INSTANCE.onSurface(composer, 6);
                TextStyle textStyle2 = StorageOverlayView.textStyleSecondary;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Match by", modifier, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer, 54, 12607488, 114680);
                composer.startReplaceGroup(-698246318);
                for (ItemIdentifierType itemIdentifierType : ((Iterable<ItemIdentifierType>)(ItemIdentifierType.getEntries()))) {
                    composer.startReplaceGroup(-170768624);
                    if (PresetItemMatcher.COMPANION.fromMode(presetItemMatcher.getPreviewStack(), itemIdentifierType) == null) {
                        composer.endReplaceGroup();
                    } else {
                        String labelPrimary = itemIdentifierType.getLabelPrimary();
                        boolean matched = presetItemMatcher.getMatchMode() == itemIdentifierType;
                        boolean matched2 = false;
                        boolean matched3 = composer.changedInstance(pageKeyHolderFallback) | composer.changed(itemIdentifierType.ordinal());
                        Object obj = composer.rememberedValue();
                        Object item;
                        if (!matched3 && obj != Composer.Companion.getEmpty()) {
                            item = obj;
                        } else {
                            boolean matched4 = false;
                            boolean matched5 = matched;
                            String str = labelPrimary;
                            Function0 action = () -> StorageOverlayView.onPresetsInfoFeature(presetsInfoFeature, pageKeyHolderFallback, itemIdentifierType);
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
            }
            if (stack == null) {
                composer.startReplaceGroup(-170328920);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-698233653);
                String text = "Reserve item here now";
                boolean matched6 = false;
                boolean matched7 = false;
                boolean changed = composer.changedInstance(pageKeyHolderFallback);
                Object cachedValue = composer.rememberedValue();
                Object item2;
                if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    boolean matched8 = false;
                    boolean matched9 = false;
                    String text2 = "Reserve item here now";
                    Function0 action2 = () -> StorageOverlayView.onPresetsInfoFeatureAlt(presetsInfoFeature, pageKeyHolderFallback);
                    text = text2;
                    matched6 = matched9;
                    matched7 = matched8;
                    composer.updateRememberedValue(action2);
                    item2 = action2;
                }
                StorageOverlayView.renderSection(text, matched6, matched7, (Function0) item2, composer, 6, 6);
                composer.endReplaceGroup();
            }
            if (presetItemMatcher == null) {
                composer.startReplaceGroup(-170215832);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-698229974);
                String text3 = "Clear slot";
                boolean matched10 = false;
                boolean matched11 = true;
                boolean changed2 = composer.changedInstance(pageKeyHolderFallback);
                Object cachedValue2 = composer.rememberedValue();
                Object item3;
                if (!changed2 && cachedValue2 != Composer.Companion.getEmpty()) {
                    item3 = cachedValue2;
                } else {
                    boolean matched12 = true;
                    boolean matched13 = false;
                    String text4 = "Clear slot";
                    Function0 action3 = () -> StorageOverlayView.onPresetsInfoFeaturePrimary(presetsInfoFeature, pageKeyHolderFallback);
                    text3 = text4;
                    matched10 = matched13;
                    matched11 = matched12;
                    composer.updateRememberedValue(action3);
                    item3 = action3;
                }
                StorageOverlayView.renderSection(text3, matched10, matched11, (Function0) item3, composer, 390, 2);
                composer.endReplaceGroup();
            }
            if (presetItemMatcher == null && stack == null) {
                composer.startReplaceGroup(-170144997);
                Modifier Companion2 = Modifier.Companion;
                byte sizeDp3 = 4;
                float dpSize = ComposeUnits.dp((float) sizeDp3);
                sizeDp3 = 2;
                Modifier modifier2 = ComposeLayout.paddingHV(Companion2, dpSize, ComposeUnits.dp((float) sizeDp3));
                long color2 = ThemeColors.INSTANCE.onSurface(composer, 6);
                TextStyle textStyle3 = StorageOverlayView.textStyleSecondary;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Empty slot", modifier2, color2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle3, composer, 54, 12607488, 114680);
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

    static void renderSection(String str, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1564382919);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                flag = false;
            }
            if ((defaultFlags & 4) != 0) {
                flag2 = false;
            }
            byte sizeDp = 0;
            boolean matched = false;
            Object obj = composer2.rememberedValue();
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
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 10;
            matched = false;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            long val;
            if (StorageOverlayView.matchesSnakeMessagePrimary(state)) {
                composer2.startReplaceGroup(-133420756);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-133419772);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            item = ComposeInteraction.hoverable(ComposeGraphics.backgroundDefault((Modifier) item, val, null, 2), mutableInteractionSource2, false, 2);
            String text = str;
            matched = (index & 7168) == 2048;
            Object cachedValue = composer2.rememberedValue();
            short mask = 0;
            Object item2;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier = (Modifier) item;
                Function1 callback = boolVal -> StorageOverlayView.onFunction(action, ((java.lang.Boolean) boolVal).booleanValue());
                item = modifier;
                text = str;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            }
            item = ComposeInteraction.pointerHoverIcon(StorageOverlayView.transformModifierAlt((Modifier) item, text, (Function1) item2), PointerIcon.Companion.getHand(), false, 2);
            sizeDp = 4;
            matched = false;
            Modifier modifier2 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            obj = Alignment.Companion.getCenterVertically();
            mask = 384;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, (androidx.compose.ui.Alignment.Vertical) obj, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String text2 = flag ? "\u2713" : "";
            item = Modifier.Companion;
            byte sizeDp2 = 6;
            Modifier modifier4 = ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp2));
            long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
            TextStyle textStyle2 = StorageOverlayView.textStyleSecondary;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, modifier4, color2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer2, 48, 12607488, 114680);
            boolean matched2 = StorageOverlayView.matchesSnakeMessagePrimary(state);
            item2 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            TextStyle textStyle3 = StorageOverlayView.textStyleSecondary;
            long val2;
            if (flag2) {
                composer2.startReplaceGroup(-1175037757);
                long color3 = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            } else if (flag) {
                composer2.startReplaceGroup(-1175036566);
                long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            } else {
                composer2.startReplaceGroup(-1175035576);
                long color5 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color5;
            }
            byte sizeDp3 = 4;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            byte sizeDp4 = 24;
            MarqueeTextWidget.renderSection(str, matched2, (Modifier) item2, textStyle3, val2, 0L, null, dpSize, ComposeUnits.dp((float) sizeDp4), composer2, 113249280 | 14 & index, 96);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final boolean captured3 = flag;
            final boolean captured4 = flag2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContent(str, captured3, captured4, action, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(StorageOverlayView.MasonryLayout masonryLayout, String str, Map map, Modifier modifier, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(332369634);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(masonryLayout) : composer2.changedInstance(masonryLayout)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(map) : composer2.changedInstance(map)) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            boolean flag = false;
            byte sizeDp = 0;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                CoroutineScope scope = EffectsKt.createCompositionCoroutineScope(EmptyCoroutineContext.INSTANCE, composer2);
                composer2.updateRememberedValue(scope);
                item = scope;
            } else {
                item = obj;
            }
            CoroutineScope scope2 = (CoroutineScope) item;
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            flag = false;
            boolean matched = false;
            Object item2 = composer2.consume(localDensity);
            Density density = (Density) item2;
            androidx.compose.runtime.State state = SnapshotStateKt.rememberUpdatedState(masonryLayout.getYOffsetsByPage(), composer2, 0);
            item = StoragePresetsFeature.INSTANCE.getCountStatePrimary();
            flag = composer2.changed(state) | composer2.changed(scrollState) | composer2.changed(density);
            matched = false;
            item2 = composer2.rememberedValue();
            sizeDp = 0;
            Object item3;
            if (!flag && item2 != Composer.Companion.getEmpty()) {
                item3 = item2;
            } else {
                Integer intVal = (Integer) item;
                item3 = new PresetsInfoFeatureTask(StoragePresetsFeature.INSTANCE, scrollState, density, state, null);
                item = intVal;
                obj = item3;
                composer2.updateRememberedValue(obj);
                item3 = obj;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item3, composer2, 0);
            item = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            item3 = Unit.INSTANCE;
            flag = composer2.changed(density) | composer2.changedInstance(scope2) | composer2.changed(scrollState);
            matched = false;
            item2 = composer2.rememberedValue();
            sizeDp = 0;
            Object item4;
            if (!flag && item2 != Composer.Companion.getEmpty()) {
                item4 = item2;
            } else {
                Unit unit = (Unit) item3;
                Modifier modifier2 = (Modifier) item;
                PointerInputEventHandler densityHolder = new StorageOverlayDensityHolder(density, scope2, scrollState);
                item = modifier2;
                item3 = unit;
                composer2.updateRememberedValue(densityHolder);
                item4 = densityHolder;
            }
            Modifier modifier3 = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item3, (PointerInputEventHandler) item4);
            Alignment topCenter = Alignment.Companion.getTopCenter();
            sizeDp = 48;
            matched = false;
            obj = BoxKt.maybeCachedBoxMeasurePolicy(topCenter, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, (MeasurePolicy) obj, modifier3);
            Modifier modifier5 = ComposeLayout.verticalScroll(SizeKt.wrapContentWidth(Modifier.Companion, Alignment.Companion.getCenterHorizontally(), true), scrollState, false, null, false, 12);
            byte sizeDp2 = 4;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier5);
            Composer composer5 = composer2;
            composer2.startReplaceGroup(1044256493);
            for (List list : ((Iterable<java.util.List>)(masonryLayout.getColumns()))) {
                item = Modifier.Companion;
                short mask2 = 168;
                byte sizeDp3 = 0;
                Modifier modifier7 = ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) mask2));
                sizeDp3 = 4;
                Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
                byte sizeDp4 = 54;
                Horizontal start = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer5, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer5, measurePolicy2, modifier7);
                Composer composer7 = composer5;
                composer5.startReplaceGroup(85992300);
                for (StoragePageKey storagePageKey : ((Iterable<StoragePageKey>)(list))) {
                    composer7.startMovableGroup(85992951, storagePageKey);
                    item4 = (Integer) map.get(storagePageKey);
                    StorageOverlayView.renderSection(storagePageKey, str, item4 != null ? ((Number)(item4)).intValue() : 0, composer7, StoragePageKey.COMPOSE_STABILITY | 112 & index);
                    composer7.endMovableGroup();
                }
                composer7.endReplaceGroup();
                composer5.endNode();
            }
            composer5.endReplaceGroup();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContent(masonryLayout, str, map, modifier, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionAlt(StoragePageKey storagePageKey, boolean flag, boolean flag2, int idx, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(20254107);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(storagePageKey) : composer2.changedInstance(storagePageKey)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changed(idx) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            StoragePresetStore uiStatePrimary = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 12;
            Modifier modifier2 = ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            composer2.startReplaceGroup(-294167359);
            StorageOverlayView.renderSectionSecondary(storagePageKey, composer2, StoragePageKey.COMPOSE_STABILITY | 14 & index);
            modifier = Modifier.Companion;
            byte sizeDp2 = 3;
            byte sizeDp3 = 0;
            SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            Float amount = StorageOverlayView.resolveFactorForEnabled(Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateAlt(), storagePageKey), composer2, 0);
            String text = uiStatePrimary.getText(storagePageKey);
            modifier = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Pair pair = TuplesKt.to("name", storagePageKey);
            boolean matched = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(storagePageKey);
            Object remembered = ComposeStateUtils.remember(composer2, matched, () -> (Function1) (boolVal -> StorageOverlayView.onPresetsInfoFeatureAlt(StoragePresetsFeature.INSTANCE, storagePageKey, ((java.lang.Boolean) boolVal).booleanValue())));
            Modifier modifier5 = ComposeInteraction.pointerHoverIcon(StorageOverlayView.transformModifierAlt(modifier, pair, (Function1) remembered), PointerIcon.Companion.getHand(), false, 2);
            long val;
            if (amount != null) {
                composer2.startReplaceGroup(-286572300);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), amount);
                composer2.endReplaceGroup();
                val = color;
            } else if (flag) {
                composer2.startReplaceGroup(-286570452);
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(-286568854);
                long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val = color3;
            }
            long val2 = val;
            TextStyle textStyle2 = StorageOverlayView.textStylePrimary;
            int index2 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, modifier5, val2, null, 0L, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, textStyle2, composer2, 0, 12607872, 110584);
            if (flag2) {
                composer2.startReplaceGroup(-293555203);
                String str = String.valueOf(idx);
                long val3;
                if (idx > 0) {
                    composer2.startReplaceGroup(-286562196);
                    long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
                    composer2.endReplaceGroup();
                    val3 = color4;
                } else {
                    composer2.startReplaceGroup(-286561204);
                    long color5 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                    composer2.endReplaceGroup();
                    val3 = color5;
                }
                long val4 = val3;
                TextStyle textStyle3 = StorageOverlayView.textStyleSecondary;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val4, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle3, composer2, 0, 12607488, 114682);
                modifier = Modifier.Companion;
                sizeDp3 = 2;
                SpacerKt.Spacer(ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp3)), composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-293364925);
                composer2.endReplaceGroup();
            }
            if (Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateActive(), storagePageKey)) {
                composer2.startReplaceGroup(-293317402);
                StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-398745640, true, ((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentExtra(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-293166525);
                composer2.endReplaceGroup();
                StorageOverlayView.renderSectionExtra(uiStatePrimary.getNONEEnum(storagePageKey), composer2, 0);
                StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-953296890, true, ((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentSecondary(StoragePresetsFeature.INSTANCE, storagePageKey, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                boolean matched2 = uiStatePrimary.getObservableList().contains(storagePageKey);
                StorageOverlayView.renderSection(ComposableLambdaKt.rememberComposableLambda(-185318339, true, ((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentSecondary(matched2, storagePageKey, StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentExtra(storagePageKey, flag, flag2, idx, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionFallback(StoragePageKey storagePageKey, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-61034877);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(storagePageKey) : composer2.changedInstance(storagePageKey)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Unit unit = Unit.INSTANCE;
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Unit unit2 = unit;
                item = ((kotlin.jvm.functions.Function1) disposableEffectScope -> StorageOverlayView.computeDisposableEffectResult(StoragePresetsFeature.INSTANCE, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope));
                unit = unit2;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            } else {
                item = obj;
            }
            EffectsKt.DisposableEffect(unit, (Function1) item, composer2, 54);
            String text = (String) StoragePresetsFeature.INSTANCE.getUiStatePrimary().getObservableMap().get(storagePageKey);
            if (text == null) {
                text = "";
            }
            flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(storagePageKey);
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text2 = text;
                item = ((kotlin.jvm.functions.Function1) str -> StorageOverlayView.onPresetsInfoFeatureItem(StoragePresetsFeature.INSTANCE, storagePageKey, (java.lang.String) str));
                text = text2;
                Function1 callback2 = (Function1) item;
                composer2.updateRememberedValue(callback2);
                item = callback2;
            }
            Function1 callback3 = (Function1) item;
            String text3 = text;
            Modifier modifier = StoragePresetsFeature.INSTANCE.trackFocusModifier(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), "settings name");
            String text4 = text3;
            item = callback3;
            Modifier modifier2 = modifier;
            String displayName = storagePageKey.getDisplayName();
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
                String text5 = displayName;
                Function0 action = () -> StorageOverlayView.onPresetsInfoFeatureFallback(StoragePresetsFeature.INSTANCE);
                text4 = text3;
                item = callback3;
                modifier2 = modifier;
                displayName = text5;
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
            NebulaUiPrimitives.renderSection(text4, (Function1) item, modifier2, displayName, (String) item2, matched, matched2, (TextStyle) item3, sizeDp, (KeyboardOptions) item4, (VisualTransformation) item5, (FocusRequester) item6, (Function2) item7, (Function0) item8, composer2, 0, 3072, 8176);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentFallback(storagePageKey, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionSecondary(StoragePageKey storagePageKey, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(482671243);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(storagePageKey) : composer2.changedInstance(storagePageKey)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            ItemStack stack = (ItemStack) StoragePresetsFeature.INSTANCE.getUiStatePrimary().getPrimaryObservableMap().get(storagePageKey);
            if (stack == null) {
                stack = (ItemStack) StoragePresetsFeature.INSTANCE.getUiState().getPrimaryObservableMap().get(storagePageKey);
                if (stack == null) {
                    stack = storagePageKey.getType() == StorageContainerKind.ENDER_CHEST ? StorageOverlayView.getItemStack() : StorageOverlayView.getItemStackPrimary();
                }
            }
            ItemStack stack2 = stack;
            Float amount = StorageOverlayView.resolveFactorForEnabled(Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateResolved(), storagePageKey), composer2, 0);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 12;
            boolean flag = false;
            Modifier modifier = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp));
            flag = composer2.changed(amount) | composer2.changed(color);
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Modifier modifier2 = modifier;
                item = ((kotlin.jvm.functions.Function1) contentDrawScope -> StorageOverlayView.onFactor(amount, color, (androidx.compose.ui.graphics.drawscope.ContentDrawScope) contentDrawScope));
                modifier = modifier2;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            Modifier modifier3 = DrawModifierKt.drawWithContent(modifier, (Function1) item);
            Alignment center = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            Modifier Companion2 = Modifier.Companion;
            byte sizeDp3 = 10;
            boolean matched2 = false;
            Modifier modifier5 = ComposeLayout.size(Companion2, ComposeUnits.dp((float) sizeDp3));
            boolean matched3 = false;
            boolean matched4 = false;
            Object item2 = null;
            matched2 = composer2.changedInstance(stack2);
            Object cachedValue = composer2.rememberedValue();
            Object item3;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item3 = cachedValue;
            } else {
                Object item4 = null;
                boolean matched5 = false;
                boolean matched6 = false;
                Modifier modifier6 = modifier5;
                Function0 action = () -> StorageOverlayView.transformItemStack(stack2);
                modifier5 = modifier6;
                matched3 = matched6;
                matched4 = matched5;
                item2 = item4;
                composer2.updateRememberedValue(action);
                item3 = action;
            }
            BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(modifier5, matched3, matched4, (Function2) item2, (Function0) item3, 7, null), composer2, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentItem(storagePageKey, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit onItems(List list, int idx, int offset, List list2, List list3, MutableIntState intState, Function1 callback, GuiGraphicsExtractor graphics, float floatVal, float floatVal2) {
        Iterator it = list.iterator();
        int index = 0;
        while (it.hasNext()) {
            int index2 = index++;
            ItemStack stack = (ItemStack) it.next();
            int index3 = index2 % 9 * idx + offset;
            int index4 = index2 / 9 * idx + offset;
            if (stack.isEmpty()) {
                if (list2 != null) {
                    ItemStack orNull = (ItemStack) CollectionsKt.getOrNull(list2, index2);
                    if (orNull != null) {
                        ItemStack stack2 = orNull;
                        graphics.item(stack2, index3, index4);
                    }
                }
            } else {
                graphics.item(stack, index3, index4);
                graphics.itemDecorations(MinecraftAccessor.getInstance().font, stack, index3, index4);
            }
        }
        if (list3 != null) {
            Iterable iterable = list3;
            int index5 = 0;
            for (Object item : iterable) {
                int index6 = index5++;
                if (index6 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                String str = (String) item;
                if (str != null) {
                    Matrix3x2fStack matrix3x2fStack = graphics.pose();
                    matrix3x2fStack.pushMatrix();
                    matrix3x2fStack.translate((float) (index6 % 9 * idx + idx - 4), (float) (index6 / 9 * idx + idx - 5));
                    matrix3x2fStack.scale(0.5F, 0.5F);
                    graphics.text(MinecraftAccessor.getInstance().font, str, 0, 0, -171, true);
                    matrix3x2fStack.popMatrix();
                }
            }
        }
        if (intState.getIntValue() >= 0) {
            boolean flag;
            label127: {
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null && player.containerMenu != null) {
                    ItemStack carried = player.containerMenu.getCarried();
                    if (carried != null) {
                        flag = !carried.isEmpty();
                        break label127;
                    }
                }
                flag = false;
            }
            if (!flag) {
                Matrix3x2fStack matrix3x2fStack2 = graphics.pose();
                double scaledXPos = MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(MinecraftAccessor.getInstance().getWindow());
                double scaledYPos = MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(MinecraftAccessor.getInstance().getWindow());
                int index7 = (int) ((scaledXPos - (double) matrix3x2fStack2.m20()) / (double) ((float) idx * matrix3x2fStack2.m00()));
                int index8 = (int) ((scaledYPos - (double) matrix3x2fStack2.m21()) / (double) ((float) idx * matrix3x2fStack2.m11()));
                int index9 = index8 * 9 + index7;
                boolean matched = scaledXPos >= (double) matrix3x2fStack2.m20() && scaledYPos >= (double) matrix3x2fStack2.m21() && index7 < 9 && ((0 <= index9) && (index9 < list.size())) && graphics.containsPointInScissor((int) scaledXPos, (int) scaledYPos);
                ItemStack stack3 = matched && ((ItemStack) list.get(index9)).isEmpty() ? (list2 != null ? (ItemStack) CollectionsKt.getOrNull(list2, index9) : null) : null;
                if (matched && !((ItemStack) list.get(index9)).isEmpty()) {
                    graphics.setTooltipForNextFrame(MinecraftAccessor.getInstance().font, (ItemStack) list.get(index9), (int) scaledXPos, (int) scaledYPos);
                } else if (stack3 != null) {
                    List list4 = CollectionsKt.toMutableList(Screen.getTooltipFromItem(MinecraftAccessor.getInstance(), stack3));
                    String text = (String) callback.invoke(index9);
                    if (text != null) {
                        String text2 = text;
                        list4.add(Component.literal(text2).withStyle(ChatFormatting.GRAY));
                    }
                    graphics.setComponentTooltipForNextFrame(MinecraftAccessor.getInstance().font, list4, (int) scaledXPos, (int) scaledYPos);
                }
            }
        }
        return Unit.INSTANCE;
    }

    static void renderSectionExtra(StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback, long longVal, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1647600882);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(pageKeyHolderFallback) : composer2.changedInstance(pageKeyHolderFallback)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            StoragePresetsFeature presetsInfoFeature;
            PresetItemMatcher presetItemMatcher;
            ItemStack stack;
            label61: {
                presetsInfoFeature = StoragePresetsFeature.INSTANCE;
                List list = (List) presetsInfoFeature.getUiStatePrimary().getAlternateObservableMap().get(pageKeyHolderFallback.getPageKey());
                presetItemMatcher = list != null ? (PresetItemMatcher) CollectionsKt.getOrNull(list, pageKeyHolderFallback.getCount()) : null;
                List list2 = (List) presetsInfoFeature.getUiState().getObservableMap().get(pageKeyHolderFallback.getPageKey());
                if (list2 != null) {
                    stack = (ItemStack) CollectionsKt.getOrNull(list2, pageKeyHolderFallback.getCount());
                    if (stack != null) {
                        ItemStack stack2 = stack;
                        stack = !stack2.isEmpty() ? stack2 : null;
                        break label61;
                    }
                }
                stack = null;
            }
            ItemStack stack3 = stack;
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            byte sizeDp = 0;
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            sizeDp = 18;
            float pxValue = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) sizeDp));
            long timestamp = pageKeyHolderFallback.getTimestamp();
            long val = longVal;
            float amount = pxValue;
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (cachedValue == Composer.Companion.getEmpty()) {
                long val2 = timestamp;
                KFunction closeSlotMenuRef = new StorageOverlayView.CloseSlotMenuRef(presetsInfoFeature);
                timestamp = val2;
                val = longVal;
                amount = pxValue;
                composer2.updateRememberedValue(closeSlotMenuRef);
                item = closeSlotMenuRef;
            } else {
                item = cachedValue;
            }
            final PresetItemMatcher captured1 = presetItemMatcher;
            final StoragePresetsFeature captured2 = presetsInfoFeature;
            InventoryPresetsView.renderSectionAlt(timestamp, val, amount, (Function0) item, ComposableLambdaKt.rememberComposableLambda(-876703270, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> StorageOverlayView.composeContentAlt(captured1, pageKeyHolderFallback, stack3, captured2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576 | 112 & index);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentExtra(pageKeyHolderFallback, longVal, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionFallback(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1124194810);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            int index = 4;
            byte sizeDp2 = 0;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) index));
            Modifier modifier3 = boxScope.align(Modifier.Companion, Alignment.Companion.getTopCenter());
            index = Math.max(2, StoragePresetsFeature.INSTANCE.getCountStateSecondary() - 14);
            sizeDp2 = 0;
            modifier3 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(modifier3, 0.0F, ComposeUnits.dp((float) index), 1, null), roundedCornerShape), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.92F), null, 2);
            double value = 0.5;
            modifier3 = ComposeGraphics.border(modifier3, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), roundedCornerShape);
            byte sizeDp3 = 5;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 2;
            sizeDp2 = 0;
            Modifier modifier4 = ComposeLayout.paddingHV(modifier3, dpSize, ComposeUnits.dp((float) sizeDp3));
            sizeDp2 = 3;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp4 = 48;
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStyle2 = StorageOverlayView.textStyleSecondary;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Hypixel's storage menu", null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer2, 6, 12607488, 114682);
            if (StoragePresetsFeature.INSTANCE.isInactive()) {
                composer2.startReplaceGroup(1120094026);
                String str = StoragePresetsFeature.INSTANCE.getLabel() + " for Nebula's";
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                TextStyle textStyle3 = StorageOverlayView.textStyleSecondary;
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle3, composer2, 0, 12607488, 114682);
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
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentNext(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit onCount(int idx, List list, float floatVal, MutableIntState intState, List list2, long longVal, Collection collection, long longVal2, DrawScope drawScope) {
        int index = 0;
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) idx));
        index = (byte) 1;
        int index2 = 0;
        float pxValue2 = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) index));
        Iterator it = list.iterator();
        index2 = 0;
        while (it.hasNext()) {
            int index3 = index2++;
            int index4 = ((Number) it.next()).intValue();
            if (index4 != 0) {
                long val = CustomInventoryFeature.INSTANCE.resolveTimestampForCount(index4);
                long val2 = StorageOverlayView.resolveTimestampForCount(index3, pxValue);
                long val3 = (long) Float.floatToRawIntBits(pxValue2);
                long val4 = (long) Float.floatToRawIntBits(pxValue2);
                val2 = ComposeUnits.offsetPlus(val2, ComposeUnits.offset(val3 << 32 | val4 & 4294967295L));
                float amount = pxValue - pxValue2 * (float) 2;
                float amount2 = pxValue - pxValue2 * (float) 2;
                val3 = (long) Float.floatToRawIntBits(amount);
                val4 = (long) Float.floatToRawIntBits(amount2);
                long val5 = ComposeUnits.sizeRaw(val3 << 32 | val4 & 4294967295L);
                amount = ComposeGraphics.drawScopeToPx(drawScope, floatVal);
                val3 = (long) Float.floatToRawIntBits(amount);
                val4 = (long) Float.floatToRawIntBits(amount);
                ComposeGraphics.drawRoundRect(drawScope, val, val2, val5, ComposeUnits.cornerRadius(val3 << 32 | val4 & 4294967295L), null, 0.0F, null, 0, 240);
            }
        }
        index = intState.getIntValue();
        if ((0 <= index) && (index < list2.size())) {
            long val6 = StorageOverlayView.resolveTimestampForCount(index, pxValue);
            long val7 = (long) Float.floatToRawIntBits(pxValue);
            long val8 = (long) Float.floatToRawIntBits(pxValue);
            long val9 = ComposeUnits.sizeRaw(val7 << 32 | val8 & 4294967295L);
            float amount3 = ComposeUiReflectBridge.CornerSize_toPx_TmRCtEA(StorageOverlayView.CORNER_SHAPE_SECONDARY.getTopStart(), ComposeGraphics.drawScopeSize(drawScope), drawScope);
            val7 = (long) Float.floatToRawIntBits(amount3);
            val8 = (long) Float.floatToRawIntBits(amount3);
            ComposeGraphics.drawRoundRect(drawScope, longVal, val6, val9, ComposeUnits.cornerRadius(val7 << 32 | val8 & 4294967295L), null, 0.0F, null, 0, 240);
        }
        Iterator it2 = collection.iterator();
        while (it2.hasNext()) {
            int index5 = ((Number) it2.next()).intValue();
            if ((0 <= index5) && (index5 < list2.size())) {
                long val10 = StorageOverlayView.resolveTimestampForCount(index5, pxValue);
                long val11 = (long) Float.floatToRawIntBits(pxValue);
                long val12 = (long) Float.floatToRawIntBits(pxValue);
                long val13 = ComposeUnits.sizeRaw(val11 << 32 | val12 & 4294967295L);
                float amount4 = ComposeUiReflectBridge.CornerSize_toPx_TmRCtEA(StorageOverlayView.CORNER_SHAPE_SECONDARY.getTopStart(), ComposeGraphics.drawScopeSize(drawScope), drawScope);
                val11 = (long) Float.floatToRawIntBits(amount4);
                val12 = (long) Float.floatToRawIntBits(amount4);
                ComposeGraphics.drawRoundRect(drawScope, longVal2, val10, val13, ComposeUnits.cornerRadius(val11 << 32 | val12 & 4294967295L), null, 0.0F, null, 0, 240);
            }
        }
        return Unit.INSTANCE;
    }

    static void renderSectionExtra(StorageSortAction storageSortAction, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(284244513);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(storageSortAction.ordinal()) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if (storageSortAction == StorageSortAction.NONE) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentEntry(storageSortAction, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            long val;
            if (storageSortAction == StorageSortAction.AUTO_SORT) {
                composer2.startReplaceGroup(-1718925778);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-1718924786);
                long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            Modifier Companion = Modifier.Companion;
            byte sizeDp = 2;
            Modifier modifier = ComposeLayout.paddingLTRB(Companion, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp), 0.0F, 11);
            sizeDp = 2;
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(val2, 0.14F), null, 2);
            sizeDp = 2;
            Modifier modifier3 = ComposeLayout.paddingHVDefault(modifier2, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            String str = storageSortAction == StorageSortAction.AUTO_SORT ? "Auto" : "Stash";
            TextStyle textStyle2 = StorageOverlayView.textStyleSecondary;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer2, 0, 12610560, 106490);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentPrimary(storageSortAction, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSectionPrimary(StoragePageKey storagePageKey, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(447331106);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(storagePageKey) : composer2.changedInstance(storagePageKey)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 18;
            boolean flag = false;
            modifier = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp)), StorageOverlayView.CORNER_SHAPE_SECONDARY), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), null, 2);
            Pair pair = TuplesKt.to("unread", storagePageKey);
            flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(storagePageKey);
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            byte sizeDp2 = 0;
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Pair pair2 = pair;
                Modifier modifier2 = modifier;
                Function1 callback = boolVal -> StorageOverlayView.onPresetsInfoFeaturePrimary(StoragePresetsFeature.INSTANCE, storagePageKey, ((java.lang.Boolean) boolVal).booleanValue());
                modifier = modifier2;
                pair = pair2;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            Modifier modifier3 = ComposeInteraction.pointerHoverIcon(StorageOverlayView.transformModifierAlt(modifier, pair, (Function1) item), PointerIcon.Companion.getHand(), false, 2);
            Alignment center = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStyle2 = StorageOverlayView.textStyleSecondary;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Not read yet, click to open", null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer2, 6, 12607488, 114682);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentPrimaryAlt(storagePageKey, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Animatable resolveAnimatableForPayload(Object obj, int idx, float floatVal, Easing easing, Composer composer, int changed, int defaultFlags) {
        if ((defaultFlags & 2) != 0) {
            idx = 220;
        }
        if ((defaultFlags & 4) != 0) {
            floatVal = 0.0F;
        }
        if ((defaultFlags & 8) != 0) {
            easing = EasingKt.getFastOutSlowInEasing();
        }
        boolean flag = composer.changed(obj);
        Object cachedValue = composer.rememberedValue();
        Object item;
        if (!flag && cachedValue != Composer.Companion.getEmpty()) {
            item = cachedValue;
        } else {
            Animatable animatable = ComposeInteraction.animatable(floatVal, 0.0F, 2);
            composer.updateRememberedValue(animatable);
            item = animatable;
        }
        Animatable animatable2 = (Animatable) item;
        item = animatable2;
        flag = composer.changedInstance(animatable2) | ((changed & 112 ^ 48) > 32 && composer.changed(idx) || (changed & 48) == 32) | ((changed & 7168 ^ 3072) > 2048 && composer.changed(easing) || (changed & 3072) == 2048);
        cachedValue = composer.rememberedValue();
        Object item2;
        if (!flag && cachedValue != Composer.Companion.getEmpty()) {
            item2 = cachedValue;
        } else {
            item2 = new StorageOverlayView.AnimatableTask(animatable2, idx, easing, null);
            item = animatable2;
            Function2 block = (Function2) item2;
            composer.updateRememberedValue(block);
            item2 = block;
        }
        EffectsKt.LaunchedEffect(item, (Function2) item2, composer, Animatable.$stable | AnimationVector1D.$stable);
        return animatable2;
    }

    static PanelLayout computePanelLayout(long longVal, PanelLayout panelLayout) {
        List list = StoragePresetsFeature.INSTANCE.getUiState().getObservableList().toList();
        String uiStateInitial = StoragePresetsFeature.INSTANCE.getUiStateInitial();
        InventoryPreset inventoryPreset;
        if (uiStateInitial != null) {
            String str = uiStateInitial;
            StoragePresetStore uiStatePrimary = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
            inventoryPreset = uiStatePrimary.resolveTextPrimary(str);
        } else {
            inventoryPreset = null;
        }
        boolean flag = inventoryPreset != null;
        byte sizeDp = 0;
        int idx = 0;
        int index = (int) (longVal >> 32) - 12 - 10;
        int index2 = flag ? 199 : 0;
        int index3 = RangesKt.coerceIn((index - index2 + 4) / 172, 1, 6);
        sizeDp = 29;
        int index4 = flag ? InventoryPresetsView.getCount() : 36;
        int index5 = Math.min(index3, Math.min(4, Math.max(list.size(), flag ? 1 : 2)));
        for (idx = StorageOverlayView.transformCount(sizeDp, index4, list, index5); index5 < Math.min(index3, list.size()); idx = StorageOverlayView.transformCount(sizeDp, index4, list, ++index5)) {
            if (idx <= (int) (longVal & 4294967295L)) {
                break;
            }
        }
        int index6 = index2 + index5 * 168 + (index5 - 1) * 4 + 10;
        int index7 = panelLayout.getWidth() == index6 ? panelLayout.getHeight() : 0;
        int index8 = (int) (longVal & 4294967295L);
        int index9 = Math.max(idx, index7);
        int index10 = Math.min(index8, index9);
        return new PanelLayout(index5, index6, Math.max(sizeDp + 36, index10), flag);
    }

    static Unit composeContentSecondary(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            byte sizeDp = 20;
            byte sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp2 = 12;
            float dpSize2 = ComposeUnits.dp((float) sizeDp2);
            boolean flag = !presetsInfoFeature.isUiStateMapped();
            String str = "setting";
            String text = "Page settings";
            boolean changed = composer.changedInstance(storagePageKey);
            Object obj = composer.rememberedValue();
            Object item;
            if (!changed && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text2 = "Page settings";
                String text3 = "setting";
                Function0 action = () -> StorageOverlayView.onPresetsInfoFeatureExtra(presetsInfoFeature, storagePageKey);
                str = text3;
                text = text2;
                composer.updateRememberedValue(action);
                item = action;
            }
            NebulaUiPrimitives.renderSectionAlt(str, text, (Function0) item, null, flag, false, false, dpSize, dpSize2, composer, 113246262, 104);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderSectionAlt(Modifier modifier, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(138863772);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            String str = StoragePresetsFeature.INSTANCE.isReadySecondary() ? "Reading your storage..." : "No pages yet, open the Storage menu once.";
            Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp = 48;
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            TextStyle textStyle2 = StorageOverlayView.textStyleSecondary;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 2, 0, null, textStyle2, composer2, 0, 12607488, 114682);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentExtra(modifier, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit composeContentSecondary(StoragePresetStore storagePresetStore, StoragePageKey storagePageKey, StoragePresetsFeature presetsInfoFeature, StorageSortAction storageSortAction, List list, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
            String text = storagePresetStore.getText(storagePageKey);
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String str = text;
                item = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) (presetsInfoFeature)).updateStateAux(); return kotlin.Unit.INSTANCE; });
                text = str;
                Object kFunction = item;
                composer2.updateRememberedValue(kFunction);
                item = kFunction;
            } else {
                item = obj;
            }
            item = (Function0) item;
            CharSequence text2 = (CharSequence) storagePresetStore.getObservableMap().get(storagePageKey);
            String text3 = text2 == null || StringsKt.isBlank(text2) ? null : storagePageKey.getDisplayName();
            short mask = 400;
            NebulaUiPrimitives.renderSection(text, (Function0) item, null, text3, ComposeUnits.dp((float) mask), false, ComposableLambdaKt.rememberComposableLambda(564833137, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> StorageOverlayView.composeContentData(presetsInfoFeature, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(-60863270, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> StorageOverlayView.composeContentAlt(storagePageKey, storageSortAction, list, storagePresetStore, presetsInfoFeature, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 14180352, 36);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
