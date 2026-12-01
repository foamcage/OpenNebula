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

public final class OverlayActionCallbacksHolder implements PointerInputEventHandler {

        public final int count;

        public final OverlayActionCallbacks overlayActionCallbacks;

        public final Function2 function;

        public final MutableIntState countState;

        public final Function1 functionPrimary;

        public final int countPrimary;

        public OverlayActionCallbacksHolder(int count2, OverlayActionCallbacks overlayActionCallbacks2, Function2 function2, MutableIntState countState2, Function1 functionPrimary2, int countPrimary2) {
            this.count = count2;
            this.overlayActionCallbacks = overlayActionCallbacks2;
            this.function = function2;
            this.countState = countState2;
            this.functionPrimary = functionPrimary2;
            this.countPrimary = countPrimary2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            int count2 = this.count;
            float amount = ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(pointerInputScope, ComposeUnits.dp((float) count2));
            Object obj = pointerInputScope.awaitPointerEventScope(new OverlayActionCallbacksHolder.OverlayActionCallbacksTask(this.overlayActionCallbacks, this.function, this.countState, this.functionPrimary, amount, this.countPrimary, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        private static final void processCountState(MutableIntState intState, Function1 callback, int idx) {
            if (intState.getIntValue() != idx) {
                intState.setIntValue(idx);
                if (callback != null) {
                    callback.invoke(idx);
                }
            }
        }

        private static final int resolveCountForRatio(float floatVal, int idx, long longVal) {
            int index = (int) (longVal >> 32);
            int index2 = 0;
            int index3 = (int) (Float.intBitsToFloat(index) / floatVal);
            index2 = (int) (longVal & 4294967295L);
            int index4 = (int) (Float.intBitsToFloat(index2) / floatVal) * 9 + index3;
            index2 = (int) (longVal >> 32);
            if (Float.intBitsToFloat(index2) >= 0.0F) {
                index2 = (int) (longVal & 4294967295L);
                if (Float.intBitsToFloat(index2) >= 0.0F && index3 < 9 && index4 < idx) {
                    return index4;
                }
            }
            return -1;
        }

        public static final void processCountStatePrimary(MutableIntState intState, Function1 callback, int idx) {
            processCountState(intState, callback, idx);
        }

        public static final int resolveCountForRatioPrimary(float floatVal, int idx, long longVal) {
            return resolveCountForRatio(floatVal, idx, longVal);
        }

        public static final class OverlayActionCallbacksTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int coroutineLabel;

            public int label;

            public Object receiver;

            public final OverlayActionCallbacks overlayActionCallbacks;

            public final Function2 function;

            public final MutableIntState countState;

            public final Function1 functionPrimary;

            public final float ratio;

            public final int coroutineLabelPrimary;

            public OverlayActionCallbacksTask(OverlayActionCallbacks overlayActionCallbacks2, Function2 function2, MutableIntState countState2, Function1 functionPrimary2, float ratio2, int coroutineLabelPrimary2, Continuation continuation) {
                super(2, continuation);
                this.overlayActionCallbacks = overlayActionCallbacks2;
                this.function = function2;
                this.countState = countState2;
                this.functionPrimary = functionPrimary2;
                this.ratio = ratio2;
                this.coroutineLabelPrimary = coroutineLabelPrimary2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                int idx;
                Object item;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        idx = 0;
                        PointerEventPass Main = PointerEventPass.Main;
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.coroutineLabel = idx;
                        this.label = 1;
                        item = receiver2.awaitPointerEvent(Main, continuation);
                        if (item == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        idx = this.coroutineLabel;
                        ResultKt.throwOnFailure(obj);
                        item = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) item;
                    item = (PointerInputChange) CollectionsKt.firstOrNull(pointerEvent.getChanges());
                    if (item != null) {
                        PointerInputChange pointerInputChange = (PointerInputChange) item;
                        int index = ComposeInteraction.pointerEventType(pointerEvent);
                        if (ComposeInteraction.pointerEventTypeEquals(index, ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion))) {
                            OverlayActionCallbacksHolder.processCountStatePrimary(this.countState, this.functionPrimary, -1);
                        } else if (!ComposeInteraction.pointerEventTypeEquals(index, ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion))) {
                            if (ComposeInteraction.pointerEventTypeEquals(index, ComposeUiReflectBridge.PointerEventType$Companion_getEnter_7fucELk(PointerEventType.Companion))) {
                                int index2 = OverlayActionCallbacksHolder.resolveCountForRatioPrimary(this.ratio, this.coroutineLabelPrimary, ComposeInteraction.pointerPosition(pointerInputChange));
                                OverlayActionCallbacksHolder.processCountStatePrimary(this.countState, this.functionPrimary, index2);
                                if (idx != 0) {
                                    if (index2 >= 0) {
                                        if (this.overlayActionCallbacks != null) {
                                            this.overlayActionCallbacks.getFunctionPrimary().invoke(Integer.valueOf(index2));
                                        }
                                    }
                                    pointerInputChange.consume();
                                }
                            } else if (ComposeInteraction.pointerEventTypeEquals(index, ComposeUiReflectBridge.PointerEventType$Companion_getPress_7fucELk(PointerEventType.Companion))) {
                                int index3 = OverlayActionCallbacksHolder.resolveCountForRatioPrimary(this.ratio, this.coroutineLabelPrimary, ComposeInteraction.pointerPosition(pointerInputChange));
                                if (index3 >= 0) {
                                    PointerButton pointerButton = ComposeUiReflectBridge.PointerEvent_getButton_RaE_XpY(pointerEvent);
                                    int index4 = ComposeUiReflectBridge.PointerButton$Companion_getPrimary_UOkNmuc(PointerButton.Companion);
                                    if (!(pointerButton == null) && (ComposeInteraction.pointerButtonEquals(ComposeUiReflectBridge.PointerButton_unbox_impl(pointerButton), index4))) {
                                        boolean flag = false;
                                        if (this.overlayActionCallbacks != null ? (Boolean) this.overlayActionCallbacks.getFunction().invoke(Integer.valueOf(index3), Boolean.valueOf(flag)) : false) {
                                            idx = 1;
                                        } else {
                                            this.function.invoke(Integer.valueOf(index3), Boolean.valueOf(flag));
                                        }
                                        pointerInputChange.consume();
                                    } else {
                                        index4 = ComposeUiReflectBridge.PointerButton$Companion_getSecondary_UOkNmuc(PointerButton.Companion);
                                        if (!(pointerButton == null) && (ComposeInteraction.pointerButtonEquals(ComposeUiReflectBridge.PointerButton_unbox_impl(pointerButton), index4))) {
                                            boolean matched = true;
                                            if (this.overlayActionCallbacks != null ? (Boolean) this.overlayActionCallbacks.getFunction().invoke(Integer.valueOf(index3), Boolean.valueOf(matched)) : false) {
                                                idx = 1;
                                            } else {
                                                this.function.invoke(Integer.valueOf(index3), Boolean.valueOf(matched));
                                            }
                                            pointerInputChange.consume();
                                        }
                                    }
                                }
                            } else if (ComposeInteraction.pointerEventTypeEquals(index, ComposeUiReflectBridge.PointerEventType$Companion_getRelease_7fucELk(PointerEventType.Companion)) && idx != 0) {
                                idx = 0;
                                if (this.overlayActionCallbacks != null) {
                                    this.overlayActionCallbacks.getFunctionSecondary().invoke();
                                }
                                pointerInputChange.consume();
                            }
                        } else {
                            int index5 = OverlayActionCallbacksHolder.resolveCountForRatioPrimary(this.ratio, this.coroutineLabelPrimary, ComposeInteraction.pointerPosition(pointerInputChange));
                            OverlayActionCallbacksHolder.processCountStatePrimary(this.countState, this.functionPrimary, index5);
                            if (idx != 0) {
                                if (index5 >= 0) {
                                    if (this.overlayActionCallbacks != null) {
                                        this.overlayActionCallbacks.getFunctionPrimary().invoke(Integer.valueOf(index5));
                                    }
                                }
                                pointerInputChange.consume();
                            }
                        }
                    }
                    PointerEventPass Main2 = PointerEventPass.Main;
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.coroutineLabel = idx;
                    this.label = 1;
                    item = receiver2.awaitPointerEvent(Main2, continuation2);
                } while (item != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                OverlayActionCallbacksHolder.OverlayActionCallbacksTask overlayActionCallbacksTask = new OverlayActionCallbacksHolder.OverlayActionCallbacksTask(this.overlayActionCallbacks, this.function, this.countState, this.functionPrimary, this.ratio, this.coroutineLabelPrimary, continuation);
                overlayActionCallbacksTask.receiver = obj;
                return overlayActionCallbacksTask;
            }

            public final Object executeAsync(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((OverlayActionCallbacksHolder.OverlayActionCallbacksTask) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.executeAsync((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }
