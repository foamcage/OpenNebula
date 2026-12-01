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

public final class ItemsHolder implements PointerInputEventHandler {

        public final List items;

        public final MutableState uiState;

        public final StoragePresetsFeature presetsInfoFeature;

        public ItemsHolder(List items2, MutableState uiState2, StoragePresetsFeature presetsInfoFeature2) {
            this.items = items2;
            this.uiState = uiState2;
            this.presetsInfoFeature = presetsInfoFeature2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            byte sizeDp = 12;
            byte sizeDp2 = 0;
            float amount = ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(pointerInputScope, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 3;
            float amount2 = ComposeUiReflectBridge.PointerInputScope_toPx_0680j_4(pointerInputScope, ComposeUnits.dp((float) sizeDp2));
            Object obj = pointerInputScope.awaitPointerEventScope(new ItemsHolder.RatioTask(this.items, amount2, this.uiState, this.presetsInfoFeature, amount, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        private static final Integer resolveIndexForRatio(float floatVal, List list, float floatVal2) {
            Integer intVal = (int) (floatVal2 / floatVal);
            int idx = intVal.intValue();
            return floatVal2 >= 0.0F && ((0 <= idx) && (idx < list.size())) ? intVal : null;
        }

        private static final boolean matchesItems(List list, int idx, Integer intVal) {
            return intVal != null && intVal != idx && list.get(idx) instanceof InventoryPresetsView.PresetGroupHeader.PresetHolder && list.get(intVal) instanceof InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder;
        }

        public static final Integer resolveIndexForRatioPrimary(float floatVal, List list, float floatVal2) {
            return resolveIndexForRatio(floatVal, list, floatVal2);
        }

        public static final boolean matchesItemsPrimary(List list, int idx, Integer intVal) {
            return matchesItems(list, idx, intVal);
        }

        public static final class RatioTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public Object coroutineSlot;

            public Object coroutineSlotPrimary;

            public Object coroutineSlotSecondary;

            public int coroutineLabel;

            public int coroutineLabelPrimary;

            public float ratio;

            public int coroutineLabelSecondary;

            public Object receiver;

            public final List items;

            public final float ratioPrimary;

            public final MutableState uiState;

            public final StoragePresetsFeature presetsInfoFeature;

            public final float ratioSecondary;

            public RatioTask(List items2, float ratioPrimary2, MutableState uiState2, StoragePresetsFeature presetsInfoFeature2, float ratioSecondary2, Continuation continuation) {
                super(2, continuation);
                this.items = items2;
                this.ratioPrimary = ratioPrimary2;
                this.uiState = uiState2;
                this.presetsInfoFeature = presetsInfoFeature2;
                this.ratioSecondary = ratioSecondary2;
            }

            @Override
            public final Object invokeSuspend(Object param1) {
                AwaitPointerEventScope scope = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                int hitIndex = 0;
                float startY = 0.0F;
                boolean dragging = false;
                InventoryPresetsView.PresetGroupHeader pressedEntry = null;
                PointerEvent pressEvent = null;
                PointerInputChange pressChange = null;
                boolean resumeInner = false;
                PointerEvent pendingEvent = null;

                switch (this.coroutineLabelSecondary) {
                    case 0:
                        ResultKt.throwOnFailure(param1);
                        break;
                    case 1:
                        ResultKt.throwOnFailure(param1);
                        pendingEvent = (PointerEvent) param1;
                        break;
                    case 2:
                        dragging = this.coroutineLabelPrimary != 0;
                        startY = this.ratio;
                        hitIndex = this.coroutineLabel;
                        pressedEntry = (InventoryPresetsView.PresetGroupHeader) this.coroutineSlotSecondary;
                        pressChange = (PointerInputChange) this.coroutineSlotPrimary;
                        pressEvent = (PointerEvent) this.coroutineSlot;
                        ResultKt.throwOnFailure(param1);
                        pendingEvent = (PointerEvent) param1;
                        resumeInner = true;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }

                while (true) {
                    if (!resumeInner) {
                        if (pendingEvent == null) {
                            this.receiver = scope;
                            this.coroutineSlot = null;
                            this.coroutineSlotPrimary = null;
                            this.coroutineSlotSecondary = null;
                            this.coroutineLabelSecondary = 1;
                            Object res = scope.awaitPointerEvent(PointerEventPass.Main, this);
                            if (res == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            pendingEvent = (PointerEvent) res;
                        }
                        pressEvent = pendingEvent;
                        pendingEvent = null;
                        if (!ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pressEvent), ComposeUiReflectBridge.PointerEventType$Companion_getPress_7fucELk(PointerEventType.Companion))) {
                            continue;
                        }
                        PointerInputChange firstChange = (PointerInputChange) CollectionsKt.firstOrNull(pressEvent.getChanges());
                        if (firstChange == null || firstChange.isConsumed()) {
                            continue;
                        }
                        pressChange = firstChange;
                        float pressY = Float.intBitsToFloat((int) (ComposeInteraction.pointerPosition(pressChange) & 0xFFFFFFFFL));
                        Integer resolvedIndex = ItemsHolder.resolveIndexForRatioPrimary(this.ratioSecondary, this.items, pressY);
                        if (resolvedIndex == null) {
                            continue;
                        }
                        hitIndex = resolvedIndex;
                        pressChange.consume();
                        pressedEntry = (InventoryPresetsView.PresetGroupHeader) this.items.get(hitIndex);
                        PointerButton button = ComposeUiReflectBridge.PointerEvent_getButton_RaE_XpY(pressEvent);
                        int secondaryBtn = ComposeUiReflectBridge.PointerButton$Companion_getSecondary_UOkNmuc(PointerButton.Companion);
                        if (button != null && ComposeInteraction.pointerButtonEquals(ComposeUiReflectBridge.PointerButton_unbox_impl(button), secondaryBtn)) {
                            InventoryPresetsView.processPresetGroupHeaderPrimary(pressedEntry);
                            continue;
                        }
                        int primaryBtn = ComposeUiReflectBridge.PointerButton$Companion_getPrimary_UOkNmuc(PointerButton.Companion);
                        if (button == null || !ComposeInteraction.pointerButtonEquals(ComposeUiReflectBridge.PointerButton_unbox_impl(button), primaryBtn)) {
                            continue;
                        }
                        startY = Float.intBitsToFloat((int) (ComposeInteraction.pointerPosition(pressChange) & 0xFFFFFFFFL));
                        dragging = false;
                    }

                    while (true) {
                        PointerEvent moveOrReleaseEvent;
                        if (resumeInner) {
                            moveOrReleaseEvent = pendingEvent;
                            pendingEvent = null;
                            resumeInner = false;
                        } else {
                            this.receiver = scope;
                            this.coroutineSlot = SpillingKt.nullOutSpilledVariable(pressEvent);
                            this.coroutineSlotPrimary = SpillingKt.nullOutSpilledVariable(pressChange);
                            this.coroutineSlotSecondary = pressedEntry;
                            this.coroutineLabel = hitIndex;
                            this.ratio = startY;
                            this.coroutineLabelPrimary = dragging ? 1 : 0;
                            this.coroutineLabelSecondary = 2;
                            Object res = scope.awaitPointerEvent(PointerEventPass.Main, this);
                            if (res == coroutineSuspended) {
                                return coroutineSuspended;
                            }
                            moveOrReleaseEvent = (PointerEvent) res;
                        }
                        PointerInputChange nextChange = (PointerInputChange) CollectionsKt.firstOrNull(moveOrReleaseEvent.getChanges());
                        if (nextChange == null) {
                            break;
                        }
                        float currentY = Float.intBitsToFloat((int) (ComposeInteraction.pointerPosition(nextChange) & 0xFFFFFFFFL));
                        float deltaY = currentY - startY;
                        Integer hoveredIndex = ItemsHolder.resolveIndexForRatioPrimary(this.ratioSecondary, this.items, currentY);
                        int eventType = ComposeInteraction.pointerEventType(moveOrReleaseEvent);
                        if (ComposeInteraction.pointerEventTypeEquals(eventType, ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion))) {
                            if (!dragging && Math.abs(deltaY) > this.ratioPrimary) {
                                dragging = true;
                            }
                            if (dragging) {
                                this.uiState.setValue(new InventoryPresetsView.PresetScrollMetrics(hitIndex, deltaY, hoveredIndex));
                            }
                            nextChange.consume();
                        } else if (ComposeInteraction.pointerEventTypeEquals(eventType, ComposeUiReflectBridge.PointerEventType$Companion_getRelease_7fucELk(PointerEventType.Companion))) {
                            nextChange.consume();
                            this.uiState.setValue(null);
                            if (!dragging) {
                                if (pressedEntry instanceof InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder) {
                                    this.presetsInfoFeature.applyLabelAux(pressedEntry.getPresetFilterLabel());
                                } else if (pressedEntry instanceof InventoryPresetsView.PresetGroupHeader.PresetHolder) {
                                    this.presetsInfoFeature.applyLabelAlt(pressedEntry.getPresetFilterLabel());
                                } else {
                                    throw new NoWhenBranchMatchedException();
                                }
                            } else if (ItemsHolder.matchesItemsPrimary(this.items, hitIndex, hoveredIndex)) {
                                InventoryPresetsView.PresetGroupHeader targetHeader = (InventoryPresetsView.PresetGroupHeader) this.items.get(hoveredIndex);
                                this.presetsInfoFeature.applyLabelPrimaryAlt(pressedEntry.getPresetFilterLabel(), targetHeader.getPresetFilterLabel());
                            } else {
                                List reordered = CollectionsKt.toMutableList((Collection) this.items);
                                int targetPosition = InventoryPresetsView.transformCountPrimary(hitIndex, deltaY, this.ratioSecondary, this.items.size());
                                reordered.add(targetPosition, reordered.remove(hitIndex));
                                if (pressedEntry instanceof InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder) {
                                    List categoryLabels = new ArrayList();
                                    for (Object elem : reordered) {
                                        if (elem instanceof InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder) {
                                            categoryLabels.add(((InventoryPresetsView.PresetGroupHeader.PresetCategoryHolder) elem).getPresetFilterLabel());
                                        }
                                    }
                                    this.presetsInfoFeature.applyItemsPrimary(categoryLabels);
                                } else {
                                    List presetLabels = new ArrayList();
                                    for (Object elem : reordered) {
                                        if (elem instanceof InventoryPresetsView.PresetGroupHeader.PresetHolder) {
                                            presetLabels.add(((InventoryPresetsView.PresetGroupHeader.PresetHolder) elem).getPresetFilterLabel());
                                        }
                                    }
                                    this.presetsInfoFeature.applyItems(presetLabels);
                                }
                            }
                            break;
                        }
                    }
                }
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                ItemsHolder.RatioTask ratioTask = new ItemsHolder.RatioTask(this.items, this.ratioPrimary, this.uiState, this.presetsInfoFeature, this.ratioSecondary, continuation);
                ratioTask.receiver = obj;
                return ratioTask;
            }

            public final Object executeAsync(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((ItemsHolder.RatioTask) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.executeAsync((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }
