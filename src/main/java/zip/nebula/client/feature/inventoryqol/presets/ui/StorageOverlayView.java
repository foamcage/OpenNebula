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
public final class StorageOverlayView {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final RoundedCornerShape CORNER_SHAPE_PRIMARY;

    public static final RoundedCornerShape CORNER_SHAPE_SECONDARY;

    public static final TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(8), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(10), null, null, null, 0, 0, null, 16646141, null);

    public static final TextStyle textStylePrimary = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(7), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(9), null, null, null, 0, 0, null, 16646141, null);

    public static final TextStyle textStyleSecondary = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(6), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(8), null, null, null, 0, 0, null, 16646141, null);

    public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) StorageOverlayView::getItemStackSecondary));

    public static final Lazy lazyValuePrimary = LazyKt.lazy(((kotlin.jvm.functions.Function0) StorageOverlayView::getItemStackFallback));

    public static final RoundedCornerShape getCORNER_SHAPE() {
        return CORNER_SHAPE;
    }

    public static final RoundedCornerShape getCORNER_SHAPE_PRIMARY() {
        return CORNER_SHAPE_PRIMARY;
    }

    public static final RoundedCornerShape getCORNER_SHAPE_SECONDARY() {
        return CORNER_SHAPE_SECONDARY;
    }

    public static final TextStyle getTextStyle() {
        return textStyle;
    }

    public static final TextStyle getTextStylePrimary() {
        return textStylePrimary;
    }

    public static final TextStyle getTextStyleSecondary() {
        return textStyleSecondary;
    }

    static final ItemStack getItemStack() {
        Lazy lazy = lazyValue;
        return (ItemStack) lazy.getValue();
    }

    static final ItemStack getItemStackPrimary() {
        Lazy lazy = lazyValuePrimary;
        return (ItemStack) lazy.getValue();
    }

    public static final PanelLayout computePanelLayout(long longVal, PanelLayout panelLayout) {
        return StorageOverlayViewComponents.computePanelLayout(longVal, panelLayout);
    }

    @Composable
    public static final Animatable resolveAnimatableForPayload(Object obj, int idx, float floatVal, Easing easing, Composer composer, int changed, int defaultFlags) {
        return StorageOverlayViewComponents.resolveAnimatableForPayload(obj, idx, floatVal, easing, composer, changed, defaultFlags);
    }

    @Composable
    public static final Modifier transformModifier(Modifier modifier, Composer composer, int idx) {
        Animatable animatable = resolveAnimatableForPayload(StoragePresetsFeature.INSTANCE.getCountStatePrimary(), 250, 0.0F, EasingFunctionsKt.getEaseOut(), composer, 48, 4);
        Modifier modifier2 = modifier;
        boolean flag = composer.changedInstance(animatable);
        Object obj = composer.rememberedValue();
        Object item;
        if (!flag && obj != Composer.Companion.getEmpty()) {
            item = obj;
        } else {
            item = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> StorageOverlayView.onAnimatable(animatable, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
            modifier2 = modifier;
            Function1 callback = (Function1) item;
            composer.updateRememberedValue(callback);
            item = callback;
        }
        return GraphicsLayerModifierKt.graphicsLayer(modifier2, (Function1) item);
    }

    static final Modifier transformModifier(Modifier modifier) {
        return LayoutModifierKt.layout(modifier, ((kotlin.jvm.functions.Function3) (measureScope, measurable, constraints) -> StorageOverlayView.computeMeasureResult((androidx.compose.ui.layout.MeasureScope) measureScope, (androidx.compose.ui.layout.Measurable) measurable, (androidx.compose.ui.unit.Constraints) constraints)));
    }

    @Composable
    public static final Modifier updateComposeState(Modifier modifier, Object obj, Composer composer, int idx) {
        boolean flag = false;
        Object remembered = ComposeStateUtils.remember(composer, () -> new boolean[] { false });
        boolean[] flags2 = (boolean[]) remembered;
        Animatable animatable = resolveAnimatableForPayload(obj, 0, flags2[0] ? 0.0F : 1.0F, null, composer, 14 & idx >> 3, 10);
        flag = composer.changedInstance(flags2);
        remembered = ComposeStateUtils.remember(composer, flag, () -> (Function0) (() -> StorageOverlayView.onEnabledArray(flags2)));
        EffectsKt.SideEffect((Function0) remembered, composer, 0);
        remembered = modifier;
        boolean changed = composer.changedInstance(animatable);
        Object cachedValue = composer.rememberedValue();
        Object item;
        if (!changed && cachedValue != Composer.Companion.getEmpty()) {
            item = cachedValue;
        } else {
            item = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> StorageOverlayView.onAnimatablePrimary(animatable, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
            remembered = modifier;
            Function1 callback = (Function1) item;
            composer.updateRememberedValue(callback);
            item = callback;
        }
        return GraphicsLayerModifierKt.graphicsLayer((Modifier) remembered, (Function1) item);
    }

    @Composable
    @ComposableInferredTarget(scheme = "[0[0]]")
    public static final void renderSection(Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1201274082);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(block) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            CompositionLocalKt.CompositionLocalProvider(CompositionLocalsKt.getLocalDensity().provides(DensityKt.Density(density.getDensity() * 0.5F, density.getFontScale())), block, composer2, ProvidedValue.$stable | 112 & index << 3);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContent(block, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer composer2, int idx) {
        StorageOverlayViewSections.renderSection(composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(int idx, boolean flag, Composer composer2, int changed) {
        StorageOverlayViewComponents.renderSection(idx, flag, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionPrimary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-927426235);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Object remembered = ComposeStateUtils.remember(composer2, () -> new FocusRequester());
            FocusRequester focusRequester2 = (FocusRequester) remembered;
            remembered = StoragePresetsFeature.INSTANCE.getCountState();
            Object remembered2 = ComposeStateUtils.remember(composer2, () -> new StorageOverlayView.PresetsInfoFeatureTaskPrimary(StoragePresetsFeature.INSTANCE, focusRequester2, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer2, 0);
            renderSection(ComposableLambdaKt.rememberComposableLambda(-1044180916, true, ((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentAlt(StoragePresetsFeature.INSTANCE, focusRequester2, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentSecondaryAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(Modifier modifier, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionAlt(modifier, composer2, idx);
    }

    static final int resolveCountForPageKey(StoragePageKey storagePageKey) {
        byte sizeDp = 18;
        if (StoragePresetsFeature.INSTANCE.getUiStatePrimary().getObservableList().contains(storagePageKey) && !Objects.equals(StoragePresetsFeature.INSTANCE.getUiStateActive(), storagePageKey)) {
            return sizeDp;
        } else {
            List list = (List) StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey);
            int idx = ((list != null ? list.size() : 0) + 9 - 1) / 9;
            return sizeDp + 2 + Math.max(idx, 5) * 18;
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(StorageOverlayView.MasonryLayout masonryLayout, String str, Map map, Modifier modifier, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSection(masonryLayout, str, map, modifier, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSection(StoragePageKey storagePageKey, String str, int idx, Composer composer2, int changed) {
        StorageOverlayViewSections.renderSection(storagePageKey, str, idx, composer2, changed);
    }

    @Composable
    static final void renderSectionAlt(StoragePageKey storagePageKey, int idx, Composer composer2, int changed) {
        StorageOverlayViewSections.renderSectionAlt(storagePageKey, idx, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback, long longVal, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionExtra(pageKeyHolderFallback, longVal, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(String str, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx, int defaultFlags) {
        StorageOverlayViewComponents.renderSection(str, flag, flag2, action, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionAlt(StoragePageKey storagePageKey, boolean flag, boolean flag2, int idx, Composer composer2, int changed) {
        StorageOverlayViewComponents.renderSectionAlt(storagePageKey, flag, flag2, idx, composer2, changed);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionExtra(StorageSortAction storageSortAction, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionExtra(storageSortAction, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondary(StoragePageKey storagePageKey, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionSecondary(storagePageKey, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionPrimary(StoragePageKey storagePageKey, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionPrimary(storagePageKey, composer2, idx);
    }

    @Composable
    static final void renderSectionAlt(StoragePageKey storagePageKey, List list, String str, Composer composer2, int idx) {
        StorageOverlayViewSections.renderSectionAlt(storagePageKey, list, str, composer2, idx);
    }

    @Composable
    public static final void renderSection(List list, int idx, Object obj, int index, List list2, List list3, List list4, Function1 callback, List list5, List list6, List list7, int offset, Function2 block, OverlayActionCallbacks overlayActionCallbacks, Collection collection, Function1 callback2, Function2 block2, Composer composer2, int step, int changed, int defaultFlags) {
        StorageOverlayViewSections.renderSection(list, idx, obj, index, list2, list3, list4, callback, list5, list6, list7, offset, block, overlayActionCallbacks, collection, callback2, block2, composer2, step, changed, defaultFlags);
    }

    public static final long resolveTimestampForCount(int idx, float floatVal) {
        float amount = (float) (idx % 9) * floatVal;
        float amount2 = (float) (idx / 9) * floatVal;
        long val = (long) Float.floatToRawIntBits(amount);
        long val2 = (long) Float.floatToRawIntBits(amount2);
        return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
    }

    public static final void processDrawScope(DrawScope drawScope, long longVal, long longVal2, long longVal3) {
        byte sizeDp = 1;
        float pxValue = ComposeGraphics.drawScopeToPx(drawScope, ComposeUnits.dp((float) sizeDp));
        float amount = ComposeUiReflectBridge.CornerSize_toPx_TmRCtEA(CORNER_SHAPE_SECONDARY.getTopStart(), longVal3, drawScope);
        float amount2 = pxValue / (float) 2;
        float amount3 = pxValue / (float) 2;
        long val = (long) Float.floatToRawIntBits(amount2);
        long val2 = (long) Float.floatToRawIntBits(amount3);
        long val3 = ComposeUnits.offsetPlus(longVal2, ComposeUnits.offset(val << 32 | val2 & 4294967295L));
        int idx = (int) (longVal3 >> 32);
        int index = 0;
        float amount4 = Float.intBitsToFloat(idx) - pxValue;
        index = (int) (longVal3 & 4294967295L);
        amount3 = Float.intBitsToFloat(index) - pxValue;
        val = (long) Float.floatToRawIntBits(amount4);
        val2 = (long) Float.floatToRawIntBits(amount3);
        long val4 = ComposeUnits.sizeRaw(val << 32 | val2 & 4294967295L);
        float amount5 = amount - pxValue / (float) 2;
        val = (long) Float.floatToRawIntBits(amount5);
        val2 = (long) Float.floatToRawIntBits(amount5);
        ComposeGraphics.drawRoundRect(drawScope, longVal, val3, val4, ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L), KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", pxValue, 0.0F, 0, 0, null, 30, null), 0.0F, null, 0, 224);
    }

    static final Modifier transformModifier(Modifier modifier, Object obj, int idx, int index, MutableIntState intState, OverlayActionCallbacks overlayActionCallbacks, Function1 callback, Function2 block) {
        Object[] objs = new Object[] { obj, idx, index, overlayActionCallbacks != null };
        return SuspendingPointerInputFilterKt.pointerInput(modifier, objs, new OverlayActionCallbacksHolder(index, overlayActionCallbacks, block, intState, callback, idx));
    }

    public static final Modifier transformModifierAlt(Modifier modifier, Object obj, Function1 callback) {
        return SuspendingPointerInputFilterKt.pointerInput(modifier, obj, new StorageOverlayView.FunctionHolder(callback));
    }

    @Composable
    public static final Float resolveFactorForEnabled(boolean flag, Composer composer, int idx) {
        composer.startReplaceGroup(744207546);
        if (!flag) {
            composer.endReplaceGroup();
            return null;
        } else {
            InfiniteTransition infiniteTransition = InfiniteTransitionKt.rememberInfiniteTransition(null, composer, 0, 1);
            float amount = ((Number) InfiniteTransitionKt.animateFloat(infiniteTransition, 0.25F, 1.0F, ComposeUiReflectBridge.AnimationSpecKt_infiniteRepeatable_9IiC70o$default(ComposeInteraction.tween(450, 0, null, 6), RepeatMode.Reverse, 0L, 4, null), null, composer, 432 | InfiniteTransition.$stable | InfiniteRepeatableSpec.$stable << 9, 8).getValue()).floatValue();
            composer.endReplaceGroup();
            return amount;
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSectionSecondary(Composer composer2, int idx) {
        StorageOverlayViewSections.renderSectionSecondary(composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionSecondaryAlt(StoragePageKey storagePageKey, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1159866744);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(storagePageKey) : composer2.changedInstance(storagePageKey)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            StoragePresetStore uiStatePrimary = StoragePresetsFeature.INSTANCE.getUiStatePrimary();
            List list = (List) StoragePresetsFeature.INSTANCE.getUiState().getObservableMap().get(storagePageKey);
            StorageSortAction noneEnum = uiStatePrimary.getNONEEnum(storagePageKey);
            renderSection(ComposableLambdaKt.rememberComposableLambda(-792694577, true, ((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentSecondary(uiStatePrimary, storagePageKey, StoragePresetsFeature.INSTANCE, noneEnum, list, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 6);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> StorageOverlayView.composeContentSecondaryAlt(storagePageKey, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionFallback(StoragePageKey storagePageKey, Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionFallback(storagePageKey, composer2, idx);
    }

    public static final Modifier transformModifier(Modifier modifier, Function0 action) {
        return SuspendingPointerInputFilterKt.pointerInput(modifier, Unit.INSTANCE, new StorageOverlayView.FunctionHolderPrimary(action));
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderSectionFallback(Composer composer2, int idx) {
        StorageOverlayViewComponents.renderSectionFallback(composer2, idx);
    }

    static final int transformCount(int idx, int index, List list, int offset) {
        return idx + Math.max(index, new StorageOverlayView.MasonryLayout(list, offset).getTotalHeight());
    }

    static final boolean matchesSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final Map computeLookupMap(androidx.compose.runtime.State state) {
        return (Map) state.getValue();
    }

    static final boolean matchesSnakeMessagePrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final ItemStack getItemStackSecondary() {
        return new ItemStack(Items.ENDER_CHEST);
    }

    public static final ItemStack getItemStackFallback() {
        return new ItemStack(Items.CHEST);
    }

    public static final Unit onAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        float amount = ((Number) animatable.getValue()).floatValue();
        graphicsLayerScope.setAlpha(amount);
        RenderEffect renderEffect;
        if (amount < 1.0F) {
            float amount2 = 1.0F - amount;
            byte sizeDp = 4;
            renderEffect = RenderEffectKt.OffsetEffect(0.0F, (float) MathKt.roundToInt(amount2 * ComposeGraphicsReflectBridge.GraphicsLayerScope_toPx_0680j_4(graphicsLayerScope, ComposeUnits.dp((float) sizeDp))));
        } else {
            renderEffect = null;
        }
        graphicsLayerScope.setRenderEffect(renderEffect);
        return Unit.INSTANCE;
    }

    public static final Unit onPlaceable(Placeable placeable, PlacementScope placementScope) {
        ComposeLayout.place(placementScope, placeable, 0, 0, 0.0F, 4);
        return Unit.INSTANCE;
    }

    public static final MeasureResult computeMeasureResult(MeasureScope measureScope, Measurable measurable, Constraints constraints) {
        PanelFrame uiStateParsed = StoragePresetsFeature.INSTANCE.getUiStateParsed();
        long val = ComposeUnits.constraintsUnbox(constraints);
        float width = uiStateParsed.getWidth();
        int idx = 0;
        int index = ComposeTextUnitReflectBridge.ConstraintsKt_constrainWidth_K40F9xA(val, ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp(width + 0.0F)));
        val = ComposeUnits.constraintsUnbox(constraints);
        idx = uiStateParsed.getHeight();
        int index2 = ComposeTextUnitReflectBridge.ConstraintsKt_constrainHeight_K40F9xA(val, ComposeUiReflectBridge.MeasureScope_roundToPx_0680j_4(measureScope, ComposeUnits.dp((float) idx)));
        Placeable placeable = ComposeLayout.measure(measurable, ComposeTextUnitReflectBridge.Constraints$Companion_fixed_JhjzzOo(Constraints.Companion, index, index2));
        return ComposeLayout.layout(measureScope, index, index2, null, ((kotlin.jvm.functions.Function1) placementScope -> StorageOverlayView.onPlaceable(placeable, (androidx.compose.ui.layout.Placeable.PlacementScope) placementScope)), 4);
    }

    public static final Unit onEnabledArray(boolean[] flags) {
        flags[0] = true;
        return Unit.INSTANCE;
    }

    public static final Unit onAnimatablePrimary(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(((Number) animatable.getValue()).floatValue());
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(Function2 block, int idx, Composer composer, int changed) {
        renderSection(block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPreset(InventoryPreset inventoryPreset, InventoryPreset[] inventoryPresets) {
        if (inventoryPreset != null) {
            inventoryPresets[0] = inventoryPreset;
        }
        return Unit.INSTANCE;
    }

    public static final boolean matchesPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature) {
        return presetsInfoFeature.getUiStateParsed().getEditor() > 0.0F;
    }

    public static final Unit onUiState(MutableState state, LayoutCoordinates layoutCoordinates) {
        state.setValue(ComposeUnits.offsetBox(LayoutCoordinatesKt.positionInRoot(layoutCoordinates)));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "Stop";
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text = "Stop";
                item = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) (presetsInfoFeature)).updateStateDerived(); return kotlin.Unit.INSTANCE; });
                str = text;
                Object kFunction = item;
                composer.updateRememberedValue(kFunction);
                item = kFunction;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, "x", ButtonStyleVariant.Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature) {
        StoragePresetsFeature.processPresetsInfoFeature(presetsInfoFeature, null, 1, null);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentPrimaryAlt(StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "Put Away";
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text = "Put Away";
                item = ((kotlin.jvm.functions.Function0) () -> StorageOverlayView.onPresetsInfoFeature(presetsInfoFeature));
                str = text;
                Function0 action = (Function0) item;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, "download", null, false, composer, 3126, 52);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeaturePrimary(StoragePresetsFeature presetsInfoFeature) {
        presetsInfoFeature.applyEnabled(true);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureSecondary(StoragePresetsFeature presetsInfoFeature) {
        presetsInfoFeature.applyEnabled(false);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "Sort";
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text = "Sort";
                item = ((kotlin.jvm.functions.Function0) () -> StorageOverlayView.onPresetsInfoFeatureSecondary(presetsInfoFeature));
                str = text;
                Function0 action = (Function0) item;
                composer.updateRememberedValue(action);
                item = action;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, "list-ordered", null, false, composer, 3126, 52);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentFallback(StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean isInactivePrimary = presetsInfoFeature.isInactivePrimary();
            boolean flag = presetsInfoFeature.isReadySecondary() || presetsInfoFeature.isUiStateMapped() && !presetsInfoFeature.isUiStateSorted();
            Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) presetsInfoFeature).updateStateNext(); return kotlin.Unit.INSTANCE; }));
            RecacheButtonWidget.renderSection(isInactivePrimary, flag, (Function0) remembered, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(int idx, boolean flag, int index, Composer composer, int changed) {
        renderSection(idx, flag, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature, String str) {
        presetsInfoFeature.setUiStateSecondary(str);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(StoragePresetsFeature presetsInfoFeature, FocusRequester focusRequester, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String uiStateSecondary = presetsInfoFeature.getUiStateSecondary();
            Object remembered = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function1) str -> StorageOverlayView.onPresetsInfoFeature(presetsInfoFeature, (java.lang.String) str)));
            Function1 callback2 = (Function1) remembered;
            String text = uiStateSecondary;
            remembered = Modifier.Companion;
            byte sizeDp = 120;
            Modifier modifier = presetsInfoFeature.trackFocusModifier(ComposeLayout.width((Modifier) remembered, ComposeUnits.dp((float) sizeDp)), "search");
            NebulaUiPrimitives.renderSection(text, callback2, modifier, "Search storage", "search", false, false, null, 0, null, null, focusRequester, null, null, composer, 27696, 48, 14304);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentSecondaryAlt(int idx, Composer composer, int changed) {
        renderSectionPrimary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(Modifier modifier, int idx, Composer composer, int changed) {
        renderSectionAlt(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(StorageOverlayView.MasonryLayout masonryLayout, String str, Map map, Modifier modifier, int idx, Composer composer, int changed) {
        renderSection(masonryLayout, str, map, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(StoragePageKey storagePageKey, String str, int idx, int index, Composer composer, int changed) {
        renderSection(storagePageKey, str, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, int idx, Offset offset) {
        presetsInfoFeature.applyPageKeyExtra(storagePageKey, idx, ComposeUnits.offsetUnbox(offset));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureAlt(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, int idx, boolean flag) {
        if (!flag) {
            presetsInfoFeature.applyPageKeySecondary(storagePageKey, idx);
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(StoragePageKey storagePageKey, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(storagePageKey, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature, StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback, ItemIdentifierType itemIdentifierType) {
        presetsInfoFeature.applyPageKey(pageKeyHolderFallback.getPageKey(), pageKeyHolderFallback.getCount(), itemIdentifierType);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureAlt(StoragePresetsFeature presetsInfoFeature, StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback) {
        presetsInfoFeature.applyPageKeyPrimary(pageKeyHolderFallback.getPageKey(), pageKeyHolderFallback.getCount());
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeaturePrimary(StoragePresetsFeature presetsInfoFeature, StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback) {
        presetsInfoFeature.applyPageKeyFallback(pageKeyHolderFallback.getPageKey(), pageKeyHolderFallback.getCount());
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(PresetItemMatcher presetItemMatcher, StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback, ItemStack stack, StoragePresetsFeature presetsInfoFeature, ColumnScope columnScope, Composer composer, int idx) {
        return StorageOverlayViewComponents.composeContentAlt(presetItemMatcher, pageKeyHolderFallback, stack, presetsInfoFeature, columnScope, composer, idx);
    }

    public static final Unit composeContentExtra(StoragePresetsFeature.PageKeyHolderFallback pageKeyHolderFallback, long longVal, int idx, Composer composer, int changed) {
        renderSectionExtra(pageKeyHolderFallback, longVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFunction(Function0 action, boolean flag) {
        if (!flag) {
            action.invoke();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(String str, boolean flag, boolean flag2, Function0 action, int idx, int index, Composer composer, int changed) {
        renderSection(str, flag, flag2, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureAlt(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, boolean flag) {
        if (!flag) {
            presetsInfoFeature.applyContext(storagePageKey);
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentExtra(StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = "Done";
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text = "Done";
                item = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) (presetsInfoFeature)).updateStatePrimary(); return kotlin.Unit.INSTANCE; });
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

    public static final Unit onPresetsInfoFeatureExtra(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey) {
        presetsInfoFeature.applyPageKeyExtra(storagePageKey);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, Composer composer, int idx) {
        return StorageOverlayViewComponents.composeContentSecondary(presetsInfoFeature, storagePageKey, composer, idx);
    }

    public static final Unit onPresetsInfoFeaturePrimaryAlt(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey) {
        presetsInfoFeature.applyPageKeySecondary(storagePageKey);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(boolean flag, StoragePageKey storagePageKey, StoragePresetsFeature presetsInfoFeature, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String str = flag ? "chevron-right" : "chevron-down";
            String text = flag ? "Expand" : "Collapse";
            boolean changed = composer.changedInstance(storagePageKey);
            Object remembered = ComposeStateUtils.remember(composer, changed, () -> (Function0) (() -> StorageOverlayView.onPresetsInfoFeaturePrimaryAlt(presetsInfoFeature, storagePageKey)));
            remembered = (Function0) remembered;
            byte sizeDp = 20;
            changed = false;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            changed = false;
            NebulaUiPrimitives.renderSectionAlt(str, text, (Function0) remembered, null, false, false, false, dpSize, ComposeUnits.dp((float) sizeDp), composer, 113246208, 120);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(StoragePageKey storagePageKey, boolean flag, boolean flag2, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(storagePageKey, flag, flag2, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentEntry(StorageSortAction storageSortAction, int idx, Composer composer, int changed) {
        renderSectionExtra(storageSortAction, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(StorageSortAction storageSortAction, int idx, Composer composer, int changed) {
        renderSectionExtra(storageSortAction, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFactor(Float floatVal, long longVal, ContentDrawScope contentDrawScope) {
        contentDrawScope.drawContent();
        if (floatVal != null) {
            processDrawScope(contentDrawScope, ComposeGraphics.colorWithAlpha(longVal, floatVal), ComposeUnits.offsetZero(), ComposeGraphics.contentDrawScopeSize(contentDrawScope));
        }
        return Unit.INSTANCE;
    }

    public static final ItemStack transformItemStack(ItemStack stack) {
        return stack;
    }

    public static final Unit composeContentItem(StoragePageKey storagePageKey, int idx, Composer composer, int changed) {
        renderSectionSecondary(storagePageKey, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeaturePrimary(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, boolean flag) {
        if (!flag) {
            presetsInfoFeature.applyContext(storagePageKey);
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimaryAlt(StoragePageKey storagePageKey, int idx, Composer composer, int changed) {
        renderSectionPrimary(storagePageKey, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final boolean matchesPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, int idx, boolean flag) {
        return presetsInfoFeature.canHandlePageKey(storagePageKey, idx, flag);
    }

    public static final String resolveLabelForItems(List list, StoragePresetsFeature presetsInfoFeature, int idx) {
        PresetItemMatcher presetItemMatcher = list != null ? (PresetItemMatcher) CollectionsKt.getOrNull(list, idx) : null;
        String str;
        if (presetItemMatcher == null) {
            str = null;
        } else {
            str = presetsInfoFeature.resolveLabelForContext(presetItemMatcher);
            if (str != null) {
                String text = str;
                str = "Reserved here, now in " + text + ", click to bring it";
                if ("Reserved here, now in " + text + ", click to bring it" != null) {
                    return str;
                }
            }
            str = "Reserved here, not found";
        }
        return str;
    }

    public static final Unit onPresetsInfoFeatureExtra(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, int idx) {
        presetsInfoFeature.applyPageKeyAlt(storagePageKey, idx);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeaturePrimary(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, int idx, boolean flag) {
        presetsInfoFeature.applyPageKeyAlt(storagePageKey, idx, flag);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(StoragePageKey storagePageKey, List list, String str, int idx, Composer composer, int changed) {
        renderSectionAlt(storagePageKey, list, str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final String resolveLabelForCount(int idx) {
        return null;
    }

    public static final Unit onOffsetArray(Offset[] offsets, LayoutCoordinates layoutCoordinates) {
        offsets[0] = ComposeUnits.offsetBox(LayoutCoordinatesKt.positionInRoot(layoutCoordinates));
        return Unit.INSTANCE;
    }

    public static final Unit onFunction(Function2 block, Density density, Offset[] offsets, Function2 block2, int idx, int index, boolean flag) {
        if (flag && block != null) {
            float pxValue = ComposeUnits.densityToPx(density, ComposeUnits.dp((float) idx));
            Integer intVal = index;
            long val = ComposeUnits.offsetUnbox(offsets[0]);
            float amount = (float) (index % 9) * pxValue;
            float amount2 = (float) (index / 9 + 1) * pxValue;
            long val2 = (long) Float.floatToRawIntBits(amount);
            long val3 = (long) Float.floatToRawIntBits(amount2);
            block.invoke(intVal, ComposeUnits.offsetBox(ComposeUnits.offsetPlus(val, ComposeUnits.offset(val2 << 32 | val3 & 4294967295L))));
        } else {
            block2.invoke(index, flag);
        }
        return Unit.INSTANCE;
    }

    public static final Unit onCount(int idx, List list, float floatVal, MutableIntState intState, List list2, long longVal, Collection collection, long longVal2, DrawScope drawScope) {
        return StorageOverlayViewComponents.onCount(idx, list, floatVal, intState, list2, longVal, collection, longVal2, drawScope);
    }

    public static final Unit onItems(List list, int idx, int index, List list2, List list3, MutableIntState intState, Function1 callback, GuiGraphicsExtractor graphics, float floatVal, float floatVal2) {
        return StorageOverlayViewComponents.onItems(list, idx, index, list2, list3, intState, callback, graphics, floatVal, floatVal2);
    }

    public static final Unit onCount(int idx, List list, long longVal, List list2, long longVal2, Float floatVal, int index, int offset, List list3, List list4, List list5, MutableLongState mutableLongState, List list6, long longVal3, long longVal4, ContentDrawScope contentDrawScope) {
        return StorageOverlayViewComponents.onCount(idx, list, longVal, list2, longVal2, floatVal, index, offset, list3, list4, list5, mutableLongState, list6, longVal3, longVal4, contentDrawScope);
    }

    public static final Unit composeContent(List list, int idx, Object obj, int index, List list2, List list3, List list4, Function1 callback, List list5, List list6, List list7, int offset, Function2 block, OverlayActionCallbacks overlayActionCallbacks, Collection collection, Function1 callback2, Function2 block2, int step, int cursor, int count, Composer composer, int changed) {
        renderSection(list, idx, obj, index, list2, list3, list4, callback, list5, list6, list7, offset, block, overlayActionCallbacks, collection, callback2, block2, composer, RecomposeScopeImplKt.updateChangedFlags(step | 1), RecomposeScopeImplKt.updateChangedFlags(cursor), count);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentFallbackAlt(int idx, Composer composer, int changed) {
        renderSectionSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtraAlt(int idx, Composer composer, int changed) {
        renderSectionSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureSecondary(StoragePresetsFeature presetsInfoFeature, boolean flag) {
        if (!flag) {
            presetsInfoFeature.applyContext(StorageIndexProvider.INSTANCE);
        }
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureSecondary(StoragePresetsFeature presetsInfoFeature, int idx, boolean flag) {
        presetsInfoFeature.applyCount(idx, flag);
        return Unit.INSTANCE;
    }

    public static final ItemStack transformItemStackPrimary(ItemStack stack) {
        return stack;
    }

    public static final ItemStack transformItemStackSecondary(ItemStack stack) {
        return stack;
    }

    public static final Unit onPresetsInfoFeaturePrimaryExtra(StoragePresetsFeature presetsInfoFeature, boolean flag) {
        if (!flag) {
            presetsInfoFeature.applyContext(StorageIndexProvider.INSTANCE);
        }
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeaturePrimaryAlt(StoragePresetsFeature presetsInfoFeature, int idx, boolean flag) {
        presetsInfoFeature.applyCount(StorageIndexSerializer.INSTANCE.transformCount(idx), flag);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAux(int idx, Composer composer, int changed) {
        renderSectionSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentData(StoragePresetsFeature presetsInfoFeature, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String str = "Done";
            Object obj = composer.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                String text = "Done";
                item = ((kotlin.jvm.functions.Function0) () -> { ((StoragePresetsFeature) (presetsInfoFeature)).updateStateAux(); return kotlin.Unit.INSTANCE; });
                str = text;
                Object kFunction = item;
                composer.updateRememberedValue(kFunction);
                item = kFunction;
            } else {
                item = obj;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, null, ButtonStyleVariant.Primary, false, composer, 24582, 44);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final ItemStack transformItemStackFallback(ItemStack stack) {
        return stack;
    }

    public static final Unit onPresetsInfoFeatureSecondaryAlt(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey) {
        presetsInfoFeature.applyPageKeyFallback(storagePageKey);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureFallback(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey) {
        presetsInfoFeature.applyPageKeyPrimary(storagePageKey);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureEntry(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, StorageSortAction storageSortAction) {
        presetsInfoFeature.applyPageKeyExtra(storagePageKey, storageSortAction);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureExtraAlt(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey) {
        presetsInfoFeature.applyPageKeyNext(storagePageKey);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureAux(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey) {
        presetsInfoFeature.applyPageKeyAux(storagePageKey);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(StoragePageKey storagePageKey, StorageSortAction storageSortAction, List list, StoragePresetStore storagePresetStore, StoragePresetsFeature presetsInfoFeature, ColumnScope columnScope, Composer composer, int idx) {
        return StorageOverlayViewSections.composeContentAlt(storagePageKey, storageSortAction, list, storagePresetStore, presetsInfoFeature, columnScope, composer, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(StoragePresetStore storagePresetStore, StoragePageKey storagePageKey, StoragePresetsFeature presetsInfoFeature, StorageSortAction storageSortAction, List list, Composer composer2, int idx) {
        return StorageOverlayViewComponents.composeContentSecondary(storagePresetStore, storagePageKey, presetsInfoFeature, storageSortAction, list, composer2, idx);
    }

    public static final Unit composeContentSecondaryAlt(StoragePageKey storagePageKey, int idx, Composer composer, int changed) {
        renderSectionSecondaryAlt(storagePageKey, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final DisposableEffectResult computeDisposableEffectResult(StoragePresetsFeature presetsInfoFeature, DisposableEffectScope disposableEffectScope) {
        return new StorageOverlayView.SettingsNameEntry(presetsInfoFeature);
    }

    public static final Unit onPresetsInfoFeatureItem(StoragePresetsFeature presetsInfoFeature, StoragePageKey storagePageKey, String str) {
        presetsInfoFeature.applyPageKey(storagePageKey, str);
        return Unit.INSTANCE;
    }

    public static final Unit onPresetsInfoFeatureFallback(StoragePresetsFeature presetsInfoFeature) {
        presetsInfoFeature.requestFocusRefresh();
        return Unit.INSTANCE;
    }

    public static final Unit composeContentFallback(StoragePageKey storagePageKey, int idx, Composer composer, int changed) {
        renderSectionFallback(storagePageKey, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContentNext(int idx, Composer composer, int changed) {
        renderSectionFallback(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCountForPageKeyPrimary(StoragePageKey storagePageKey) {
        return resolveCountForPageKey(storagePageKey);
    }

    public static final Map computeLookupMapPrimary(androidx.compose.runtime.State state) {
        return computeLookupMap(state);
    }

    static {
        byte byteVal = 6;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        byteVal = 4;
        CORNER_SHAPE_PRIMARY = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        byteVal = 3;
        CORNER_SHAPE_SECONDARY = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
    }

    public static final class ItemsTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final List items;

        public final MutableLongState mutableLongState;

        public ItemsTask(List items2, MutableLongState mutableLongState2, Continuation continuation) {
            super(2, continuation);
            this.items = items2;
            this.mutableLongState = mutableLongState2;
        }

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            Function1 callback;
            Continuation continuation;
            do {
                Iterable items2 = this.items;
                boolean flag;
                if (items2 instanceof Collection && ((Collection) items2).isEmpty()) {
                    flag = false;
                } else {
                    label61: {
                        for (Object item : items2) {
                            Pair pair = (Pair) item;
                            if (System.nanoTime() - ((Number) pair.getSecond()).longValue() < 300000000L) {
                                flag = true;
                                break label61;
                            }
                        }
                        flag = false;
                    }
                }
                if (!flag) {
                    return Unit.INSTANCE;
                }
                callback = ((kotlin.jvm.functions.Function1) number -> StorageOverlayView.ItemsTask.onMutableLongState(this.mutableLongState, ((java.lang.Number) number).longValue()));
                continuation = this;
                this.label = 1;
            } while (MonotonicFrameClockKt.withFrameNanos(callback, continuation) != coroutineSuspended);
            return coroutineSuspended;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new StorageOverlayView.ItemsTask(this.items, this.mutableLongState, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((StorageOverlayView.ItemsTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final Unit onMutableLongState(MutableLongState mutableLongState2, long longVal) {
            mutableLongState2.setLongValue(System.nanoTime());
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class CloseSlotMenuRef extends FunctionReferenceImpl implements Function0 {

        public CloseSlotMenuRef(Object obj) {
            super(0, obj, StoragePresetsFeature.class, "closeSlotMenu", "closeSlotMenu()V", 0);
        }

        public final void dispatchTarget() {
            ((StoragePresetsFeature) this.receiver).updateStateSecondary();
        }

        @Override
        public Object invoke() {
            this.dispatchTarget();
            return Unit.INSTANCE;
        }
    }



    public static final class AnimatableTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Animatable animatable;

        public final int coroutineLabel;

        public final Easing easing;

        public AnimatableTask(Animatable animatable2, int coroutineLabel2, Easing easing2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
            this.coroutineLabel = coroutineLabel2;
            this.easing = easing2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Animatable animatable2 = this.animatable;
                    Float amount = Float.valueOf(1.0F);
                    AnimationSpec animationSpec = ComposeInteraction.tween(this.coroutineLabel, 0, this.easing, 2);
                    Continuation continuation = this;
                    this.label = 1;
                    if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new StorageOverlayView.AnimatableTask(this.animatable, this.coroutineLabel, this.easing, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((StorageOverlayView.AnimatableTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }





    public static final class PresetsInfoFeatureHolder implements PointerInputEventHandler {

        public final StoragePresetsFeature presetsInfoFeature;

        public PresetsInfoFeatureHolder(StoragePresetsFeature presetsInfoFeature2) {
            this.presetsInfoFeature = presetsInfoFeature2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(pointerInputScope, null, null, null, ((kotlin.jvm.functions.Function1) offset -> StorageOverlayView.PresetsInfoFeatureHolder.onPresetsInfoFeature(this.presetsInfoFeature, (androidx.compose.ui.geometry.Offset) offset)), 7, continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit onPresetsInfoFeature(StoragePresetsFeature presetsInfoFeature2, Offset offset) {
            presetsInfoFeature2.requestFocusRefresh();
            presetsInfoFeature2.updateState();
            return Unit.INSTANCE;
        }
    }

    public static final class FunctionHolder implements PointerInputEventHandler {

        public final Function1 function;

        public FunctionHolder(Function1 function2) {
            this.function = function2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(new StorageOverlayView.FunctionHolder.FunctionTask(this.function, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final class FunctionTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final Function1 function;

            public FunctionTask(Function1 function2, Continuation continuation) {
                super(2, continuation);
                this.function = function2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        PointerEventPass Main = PointerEventPass.Main;
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.label = 1;
                        item = receiver2.awaitPointerEvent(Main, continuation);
                        if (item == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        item = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) item;
                    if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), ComposeUiReflectBridge.PointerEventType$Companion_getPress_7fucELk(PointerEventType.Companion))) {
                        item = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
                        if (item != null) {
                            PointerInputChange pointerInputChange = (PointerInputChange) item;
                            PointerButton pointerButton = ComposeUiReflectBridge.PointerEvent_getButton_RaE_XpY(pointerEvent);
                            int idx = ComposeUiReflectBridge.PointerButton$Companion_getPrimary_UOkNmuc(PointerButton.Companion);
                            if (!(pointerButton == null) && (ComposeInteraction.pointerButtonEquals(ComposeUiReflectBridge.PointerButton_unbox_impl(pointerButton), idx))) {
                                this.function.invoke(Boolean.valueOf(false));
                                pointerInputChange.consume();
                            } else {
                                idx = ComposeUiReflectBridge.PointerButton$Companion_getSecondary_UOkNmuc(PointerButton.Companion);
                                if (!(pointerButton == null) && (ComposeInteraction.pointerButtonEquals(ComposeUiReflectBridge.PointerButton_unbox_impl(pointerButton), idx))) {
                                    this.function.invoke(Boolean.valueOf(true));
                                    pointerInputChange.consume();
                                }
                            }
                        }
                    }
                    PointerEventPass Main2 = PointerEventPass.Main;
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.label = 1;
                    item = receiver2.awaitPointerEvent(Main2, continuation2);
                } while (item != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                StorageOverlayView.FunctionHolder.FunctionTask functionTask = new StorageOverlayView.FunctionHolder.FunctionTask(this.function, continuation);
                functionTask.receiver = obj;
                return functionTask;
            }

            public final Object executeAsync(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((StorageOverlayView.FunctionHolder.FunctionTask) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.executeAsync((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }



    public static final class FunctionHolderPrimary implements PointerInputEventHandler {

        public final Function0 function;

        public FunctionHolderPrimary(Function0 function2) {
            this.function = function2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(new StorageOverlayView.FunctionHolderPrimary.FunctionTask(this.function, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final class FunctionTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final Function0 function;

            public FunctionTask(Function0 function2, Continuation continuation) {
                super(2, continuation);
                this.function = function2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item2;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        PointerEventPass Initial = PointerEventPass.Initial;
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.label = 1;
                        item2 = receiver2.awaitPointerEvent(Initial, continuation);
                        if (item2 == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        item2 = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) item2;
                    if (ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), ComposeUiReflectBridge.PointerEventType$Companion_getPress_7fucELk(PointerEventType.Companion))) {
                        PointerButton pointerButton = ComposeUiReflectBridge.PointerEvent_getButton_RaE_XpY(pointerEvent);
                        int idx = ComposeUiReflectBridge.PointerButton$Companion_getSecondary_UOkNmuc(PointerButton.Companion);
                        if (!(pointerButton == null) && (ComposeInteraction.pointerButtonEquals(ComposeUiReflectBridge.PointerButton_unbox_impl(pointerButton), idx))) {
                            Iterable changes = pointerEvent.getChanges();
                            for (Object item : changes) {
                                PointerInputChange pointerInputChange = (PointerInputChange) item;
                                pointerInputChange.consume();
                            }
                            this.function.invoke();
                        }
                    }
                    PointerEventPass Initial2 = PointerEventPass.Initial;
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.label = 1;
                    item2 = receiver2.awaitPointerEvent(Initial2, continuation2);
                } while (item2 != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                StorageOverlayView.FunctionHolderPrimary.FunctionTask functionTask = new StorageOverlayView.FunctionHolderPrimary.FunctionTask(this.function, continuation);
                functionTask.receiver = obj;
                return functionTask;
            }

            public final Object executeAsync(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((StorageOverlayView.FunctionHolderPrimary.FunctionTask) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.executeAsync((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }



    public static final class PresetsInfoFeatureTaskPrimary extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final StoragePresetsFeature presetsInfoFeature;

        public final FocusRequester focusRequester;

        public PresetsInfoFeatureTaskPrimary(StoragePresetsFeature presetsInfoFeature2, FocusRequester focusRequester2, Continuation continuation) {
            super(2, continuation);
            this.presetsInfoFeature = presetsInfoFeature2;
            this.focusRequester = focusRequester2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (this.presetsInfoFeature.getCountState() > 0) {
                        ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new StorageOverlayView.PresetsInfoFeatureTaskPrimary(this.presetsInfoFeature, this.focusRequester, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((StorageOverlayView.PresetsInfoFeatureTaskPrimary) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    

    public static final class SettingsNameEntry implements DisposableEffectResult {

        public final StoragePresetsFeature presetsInfoFeature;

        public SettingsNameEntry(StoragePresetsFeature presetsInfoFeature2) {
            this.presetsInfoFeature = presetsInfoFeature2;
        }

        @Override
        public void dispose() {
            this.presetsInfoFeature.unregisterFocusTarget("settings name");
        }
    }

   public final static class MasonryLayout {
      public final List columns;
      public final Map yOffsetsByPage;
      public final int totalHeight;

      public MasonryLayout(List list, int idx) {
         ArrayList list2 = new ArrayList(idx);

         for (int i = 0; i < idx; i++) {
            list2.add(new ArrayList());
         }

         List list3 = list2;
         HashMap map = new HashMap();
         int index = 0;

         int[] idxs;
         for (idxs = new int[idx]; index < idx; index++) {
            idxs[index] = -4;
         }

         int[] idxs2 = idxs;

         for (StoragePageKey storagePageKey : ((Iterable<StoragePageKey>)(list))) {
            Iterable indices = ArraysKt.getIndices(idxs2);
            Iterator it = indices.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            }

            int index2 = ((IntIterator)it).nextInt();
            int index3;
            if (!it.hasNext()) {
               index3 = index2;
            } else {
               int index4 = 0;
               int index5 = idxs2[index2];

               do {
                  index4 = ((IntIterator)it).nextInt();
                  int index6 = idxs2[index4];
                  if (index5 > index6) {
                     index2 = index4;
                     index5 = index6;
                  }
               } while (it.hasNext());

               index3 = index2;
            }

            int index7 = index3;
            Map map2 = map;
            Integer intVal = idxs2[index7] + 4;
            map2.put(storagePageKey, intVal);
            idxs2[index7] += 4 + StorageOverlayView.resolveCountForPageKeyPrimary(storagePageKey);
            ((Collection)list3.get(index7)).add(storagePageKey);
         }

         this.columns = list3;
         this.yOffsetsByPage = map;
         this.totalHeight = RangesKt.coerceAtLeast(ArraysKt.maxOrThrow(idxs2), 0);
      }

      public final List getColumns() {
         return this.columns;
      }

      public final Map getYOffsetsByPage() {
         return this.yOffsetsByPage;
      }

      public final int getTotalHeight() {
         return this.totalHeight;
      }
   }
}
