package zip.nebula.client.ui.compose.runtime;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnGloballyPositionedModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.scene.ComposeScene;
import androidx.compose.ui.unit.IntRect;
import androidx.compose.ui.unit.IntSize;
import com.mojang.blaze3d.platform.Window;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.mixins.accessor.AbstractContainerScreenAccessor;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.bridge.ComposeSceneCache;
import zip.nebula.client.ui.compose.input.ComposeInputBridge;
public abstract class ContainerComposeOverlay {

    public static final ContainerComposeOverlay.Companion COMPANION = new ContainerComposeOverlay.Companion(null);

    public boolean closeOnEscape;

    public final Function2 rootContent = ComposableLambdaKt.composableLambdaInstance(1194528773, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ContainerComposeOverlay.renderRootComposable(this, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

    public final ComposeInputBridge inputBridge = new ComposeInputBridge(((kotlin.jvm.functions.Function0) () -> ContainerComposeOverlay.createComposeScene(this)));

    public final MutableState headerSizeState = ComposeStateUtils.mutableStateOf(ComposeUnits.intSizeBox(ComposeUnits.intSizeZero()));

    public final MutableState containerBoundsState = ComposeStateUtils.mutableStateOf(IntRect.Companion.getZero());

    public Rect topPanelBounds = Rect.Companion.getZero();

    public Rect rightPanelBounds = Rect.Companion.getZero();

    public Rect leftPanelBounds = Rect.Companion.getZero();

    public Rect bottomPanelBounds = Rect.Companion.getZero();

    public final HashMap trackedRegionBounds = new HashMap();

    public final HashSet focusedKeys = new HashSet();

    public final MutableIntState clearFocusGeneration = SnapshotIntStateKt.mutableIntStateOf(0);

    public static final int STABILITY = 8;

    public boolean isContainerSlot(Slot slot) {
        return !(slot.container instanceof Inventory);
    }

    public boolean shouldHideSlotItem(ItemStack stack) {
        return false;
    }

    public static final Unit recomposeRoot(ContainerComposeOverlay containerComposeOverlay, int idx, Composer composer, int changed) {
        containerComposeOverlay.composeRoot(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public final long getContainerSize() {
        androidx.compose.runtime.State headerSizeState2 = this.headerSizeState;
        return ComposeUnits.intSizeUnbox((IntSize) headerSizeState2.getValue());
    }

    public static final Unit onLeftPanelPositioned(ContainerComposeOverlay containerComposeOverlay, LayoutCoordinates layoutCoordinates) {
        containerComposeOverlay.leftPanelBounds = containerComposeOverlay.toGuiScaledRect(LayoutCoordinatesKt.boundsInRoot(layoutCoordinates));
        return Unit.INSTANCE;
    }

    public final void renderOverlay(AbstractContainerScreen abstractContainerScreen, GuiGraphicsExtractor graphics) {
        int idx = COMPANION.getInventoryDividerY(abstractContainerScreen) - 3;
        if (idx > 0) {
            Window window = MinecraftAccessor.getInstance().getWindow();
            double scaledXPos = MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(window);
            double scaledYPos = MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(window);
            if (!this.shouldRenderForScreen(abstractContainerScreen) || !this.isPointOverOverlay(scaledXPos, scaledYPos) && !this.inputBridge.hasPressedButtons()) {
                this.inputBridge.onMouseExit();
            } else {
                this.inputBridge.onMouseMoved(scaledXPos, scaledYPos);
            }
            int guiScaledWidth = window.getGuiScaledWidth();
            this.setHeaderSize(ComposeUnits.intSize((long) guiScaledWidth << 32 | (long) idx & 4294967295L));
            AbstractContainerScreenAccessor abstractContainerScreenAccessor = (AbstractContainerScreenAccessor) abstractContainerScreen;
            int index = abstractContainerScreenAccessor.nebulaClient$getLeftPos();
            IntRect intRect = new IntRect(index, abstractContainerScreen instanceof ContainerScreen ? COMPANION.getInventoryDividerY(abstractContainerScreen) : abstractContainerScreenAccessor.nebulaClient$getTopPos(), index + abstractContainerScreenAccessor.nebulaClient$getImageWidth(), abstractContainerScreenAccessor.nebulaClient$getTopPos() + abstractContainerScreenAccessor.nebulaClient$getImageHeight());
            if (!Objects.equals(intRect, this.getOverlayBounds())) {
                this.setContainerBounds(intRect);
            }
            Snapshot.Companion.sendApplyNotifications();
            ComposeGuiBridge.valueWithDefaults(graphics, this, 0.0F, 0.0F, (float) window.getGuiScaledWidth(), (float) window.getGuiScaledHeight(), ComposeGuiBridge.resolveDensityPrimary(), false, this.rootContent, 64, null);
        }
    }

    public abstract boolean shouldInterceptSlotClicks(AbstractContainerScreen abstractContainerScreen);

    public abstract void renderContent(Composer composer, int idx);

    public final void requestFocusRefresh() {
        if (this.hasActiveFocus()) {
            int clearFocusGeneration2 = this.getClearFocusGeneration();
            this.setClearFocusGeneration(clearFocusGeneration2 + 1);
        }
    }

    public boolean onKeyPressed(AbstractContainerScreen abstractContainerScreen, KeyEvent keyEvent) {
        return false;
    }

    public static final Unit renderRootComposable(ContainerComposeOverlay containerComposeOverlay, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            containerComposeOverlay.composeRoot(composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public void renderTopBar(Composer composer, int idx) {
        composer.startReplaceGroup(26929715);
        composer.endReplaceGroup();
    }

    public boolean isVisibleForScreen(AbstractContainerScreen abstractContainerScreen) {
        return this.shouldInterceptSlotClicks(abstractContainerScreen);
    }

    public final void clearFocusState() {
        this.inputBridge.releaseAllInputs();
        this.focusedKeys.clear();
    }

    public final boolean handleKeyEvent(AbstractContainerScreen abstractContainerScreen, KeyEvent keyEvent) {
        if (!this.hasActiveFocus()) {
            return this.onKeyPressed(abstractContainerScreen, keyEvent);
        } else if (this.onFocusedKeyPressed(abstractContainerScreen, keyEvent)) {
            return true;
        } else if (keyEvent.isEscape()) {
            this.requestFocusRefresh();
            return !this.shouldShowAboveSlots();
        } else {
            this.inputBridge.onKeyPressed(keyEvent);
            return true;
        }
    }

    public static final Unit renderPanelSlots(ContainerComposeOverlay containerComposeOverlay, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
            Modifier Companion2 = Modifier.Companion;
            long containerSize = containerComposeOverlay.getContainerSize();
            boolean matched = false;
            byte sizeDp2 = 0;
            int index = (int) (containerSize >> 32);
            int index2 = 0;
            float dpSize = ComposeUnits.dp((float) index);
            containerSize = containerComposeOverlay.getContainerSize();
            matched = false;
            sizeDp2 = 0;
            index = (int) (containerSize & 4294967295L);
            index2 = 0;
            Modifier modifier3 = ComposeLayout.sizeWH(Companion2, dpSize, ComposeUnits.dp((float) index));
            Alignment bottomCenter = Alignment.Companion.getBottomCenter();
            byte sizeDp3 = 48;
            sizeDp2 = 0;
            matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(bottomCenter, matched);
            int index3 = 0;
            int index4 = 0;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier3);
            Companion2 = Modifier.Companion;
            boolean changed = composer.changedInstance(containerComposeOverlay);
            boolean matched2 = false;
            Object obj = composer.rememberedValue();
            byte sizeDp4 = 0;
            Object item;
            if (!changed && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Modifier modifier5 = Companion2;
                Function1 callback = layoutCoordinates -> ContainerComposeOverlay.onTopPanelPositioned(containerComposeOverlay, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates);
                Companion2 = modifier5;
                Function1 callback2 = callback;
                composer.updateRememberedValue(callback2);
                item = callback2;
            }
            Modifier modifier6 = OnGloballyPositionedModifierKt.onGloballyPositioned(Companion2, (Function1) item);
            sizeDp4 = 0;
            Alignment topStart2 = Alignment.Companion.getTopStart();
            matched2 = false;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched2);
            int index5 = 0;
            int index6 = 0;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier6);
            containerComposeOverlay.renderContent(composer, 0);
            composer.endNode();
            composer.endNode();
            IntRect overlayBounds = containerComposeOverlay.getOverlayBounds();
            Companion2 = Modifier.Companion;
            index2 = overlayBounds.getRight() + 4;
            matched = false;
            dpSize = ComposeUnits.dp((float) index2);
            index2 = overlayBounds.getTop();
            matched = false;
            Companion2 = ComposeLayout.offsetDp(Companion2, dpSize, ComposeUnits.dp((float) index2));
            matched = composer.changedInstance(containerComposeOverlay);
            boolean matched3 = false;
            Object cachedValue = composer.rememberedValue();
            sizeDp2 = 0;
            Object item2;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier8 = Companion2;
                Function1 callback3 = layoutCoordinates -> ContainerComposeOverlay.onRightPanelPositioned(containerComposeOverlay, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates);
                Companion2 = modifier8;
                Function1 callback4 = callback3;
                composer.updateRememberedValue(callback4);
                item2 = callback4;
            }
            Modifier modifier9 = OnGloballyPositionedModifierKt.onGloballyPositioned(Companion2, (Function1) item2);
            sizeDp2 = 0;
            Alignment topStart3 = Alignment.Companion.getTopStart();
            matched3 = false;
            MeasurePolicy measurePolicy4 = BoxKt.maybeCachedBoxMeasurePolicy(topStart3, matched3);
            index3 = 112 & sizeDp2 << 3;
            index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy4, modifier9);
            containerComposeOverlay.renderTopBar(composer, 0);
            composer.endNode();
            Companion2 = Modifier.Companion;
            int index7 = 0;
            matched = false;
            dpSize = ComposeUnits.dp((float) index7);
            index7 = overlayBounds.getTop();
            matched = false;
            Companion2 = ComposeLayout.offsetDp(Companion2, dpSize, ComposeUnits.dp((float) index7));
            index7 = RangesKt.coerceAtLeast(overlayBounds.getLeft() - 4, 0);
            matched = false;
            Modifier modifier11 = ComposeLayout.width(Companion2, ComposeUnits.dp((float) index7));
            Alignment topEnd = Alignment.Companion.getTopEnd();
            sizeDp2 = 48;
            matched3 = false;
            measurePolicy4 = BoxKt.maybeCachedBoxMeasurePolicy(topEnd, matched3);
            index3 = 112 & sizeDp2 << 3;
            index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy4, modifier11);
            Companion2 = Modifier.Companion;
            matched2 = composer.changedInstance(containerComposeOverlay);
            Object cachedValue2 = composer.rememberedValue();
            byte sizeDp5 = 0;
            Object item3;
            if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                item3 = cachedValue2;
            } else {
                Modifier modifier13 = Companion2;
                Function1 callback5 = layoutCoordinates -> ContainerComposeOverlay.onLeftPanelPositioned(containerComposeOverlay, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates);
                Companion2 = modifier13;
                Function1 callback6 = callback5;
                composer.updateRememberedValue(callback6);
                item3 = callback6;
            }
            Modifier modifier14 = OnGloballyPositionedModifierKt.onGloballyPositioned(Companion2, (Function1) item3);
            sizeDp5 = 0;
            Alignment topStart4 = Alignment.Companion.getTopStart();
            boolean matched4 = false;
            MeasurePolicy measurePolicy5 = BoxKt.maybeCachedBoxMeasurePolicy(topStart4, matched4);
            index5 = 112 & sizeDp5 << 3;
            index6 = 896 & index5 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy5, modifier14);
            containerComposeOverlay.renderSidePanel(composer, 0);
            composer.endNode();
            composer.endNode();
            Companion2 = Modifier.Companion;
            index7 = overlayBounds.getLeft();
            matched = false;
            dpSize = ComposeUnits.dp((float) index7);
            index7 = overlayBounds.getBottom() + 4;
            matched = false;
            Companion2 = ComposeLayout.offsetDp(Companion2, dpSize, ComposeUnits.dp((float) index7));
            index7 = overlayBounds.getWidth();
            matched = false;
            Modifier modifier16 = ComposeLayout.width(Companion2, ComposeUnits.dp((float) index7));
            Alignment topCenter = Alignment.Companion.getTopCenter();
            sizeDp2 = 48;
            matched3 = false;
            measurePolicy4 = BoxKt.maybeCachedBoxMeasurePolicy(topCenter, matched3);
            index3 = 112 & sizeDp2 << 3;
            index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy4, modifier16);
            Companion2 = Modifier.Companion;
            matched2 = composer.changedInstance(containerComposeOverlay);
            Object cachedValue3 = composer.rememberedValue();
            byte sizeDp6 = 0;
            Object item4;
            if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
                item4 = cachedValue3;
            } else {
                Modifier modifier18 = Companion2;
                Function1 callback7 = layoutCoordinates -> ContainerComposeOverlay.onBottomPanelPositioned(containerComposeOverlay, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates);
                Companion2 = modifier18;
                Function1 callback8 = callback7;
                composer.updateRememberedValue(callback8);
                item4 = callback8;
            }
            Modifier modifier19 = OnGloballyPositionedModifierKt.onGloballyPositioned(Companion2, (Function1) item4);
            sizeDp6 = 0;
            Alignment topStart5 = Alignment.Companion.getTopStart();
            boolean matched5 = false;
            measurePolicy5 = BoxKt.maybeCachedBoxMeasurePolicy(topStart5, matched5);
            index5 = 112 & sizeDp6 << 3;
            index6 = 896 & index5 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy5, modifier19);
            containerComposeOverlay.renderFooter(composer, 0);
            composer.endNode();
            composer.endNode();
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit recomposeTrackedRegion(ContainerComposeOverlay containerComposeOverlay, Object obj, Function2 block, int idx, Composer composer, int changed) {
        containerComposeOverlay.renderFocusableRegion(obj, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public final boolean handleMouseRelease(MouseButtonEvent mouseButtonEvent) {
        return this.inputBridge.onMouseReleased(mouseButtonEvent);
    }

    private int getClearFocusGeneration() {
        IntState clearFocusGeneration2 = this.clearFocusGeneration;
        return clearFocusGeneration2.getIntValue();
    }

    public final boolean handleMouseDrag(MouseButtonEvent mouseButtonEvent) {
        if (!this.inputBridge.hasPressedButtons()) {
            return false;
        } else {
            this.inputBridge.onMouseMoved(mouseButtonEvent.x(), mouseButtonEvent.y());
            return true;
        }
    }

    private boolean containsPoint(Rect rect, double doubleVal, double doubleVal2) {
        return doubleVal >= (double) rect.getLeft() && doubleVal < (double) rect.getRight() && doubleVal2 >= (double) rect.getTop() && doubleVal2 < (double) rect.getBottom();
    }

    public static final HashMap getTrackedRegionBounds(ContainerComposeOverlay containerComposeOverlay) {
        return containerComposeOverlay.trackedRegionBounds;
    }

    public final IntRect getOverlayBounds() {
        androidx.compose.runtime.State containerBoundsState2 = this.containerBoundsState;
        return (IntRect) containerBoundsState2.getValue();
    }

    public static final Unit onTrackedRegionPositioned(ContainerComposeOverlay containerComposeOverlay, Object obj, LayoutCoordinates layoutCoordinates) {
        containerComposeOverlay.trackedRegionBounds.put(obj, containerComposeOverlay.toGuiScaledRect(LayoutCoordinatesKt.boundsInRoot(layoutCoordinates)));
        return Unit.INSTANCE;
    }

    private void composeRoot(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(647877071);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(this) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            CompositionLocal localFocusManager = CompositionLocalsKt.getLocalFocusManager();
            Object obj = composer2.consume(localFocusManager);
            FocusManager focusManager = (FocusManager) obj;
            Integer clearFocusGeneration2 = this.getClearFocusGeneration();
            boolean matched = composer2.changedInstance(this) | composer2.changedInstance(focusManager);
            Object remembered = ComposeStateUtils.remember(composer2, matched, () -> new ContainerComposeOverlay.ClearFocusEffect(this, focusManager, null));
            EffectsKt.LaunchedEffect(clearFocusGeneration2, (Function2) remembered, composer2, 0);
            NebulaTheme.provideTheme(null, null, null, ComposableLambdaKt.rememberComposableLambda(-1588464301, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ContainerComposeOverlay.renderPanelSlots(this, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3072, 7);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ContainerComposeOverlay.recomposeRoot(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public void renderFooter(Composer composer, int idx) {
        composer.startReplaceGroup(-701300136);
        composer.endReplaceGroup();
    }

    public final boolean hasActiveFocus() {
        return !this.focusedKeys.isEmpty();
    }

    public final boolean handleMouseScroll(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
        if (!this.isPointOverOverlay(doubleVal, doubleVal2)) {
            return false;
        } else {
            this.inputBridge.onMouseScrolled(doubleVal, doubleVal2, doubleVal3, doubleVal4);
            return true;
        }
    }

    public void renderSidePanel(Composer composer, int idx) {
        composer.startReplaceGroup(-1084308593);
        composer.endReplaceGroup();
    }

    public final void renderFocusableRegion(Object obj, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(33805499);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(obj) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(block) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(this) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            Object item = obj;
            boolean flag = composer2.changedInstance(this) | composer2.changedInstance(obj);
            boolean matched = false;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item2;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                item2 = ((kotlin.jvm.functions.Function1) disposableEffectScope -> ContainerComposeOverlay.registerRegionDisposal(this, obj, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope));
                item = obj;
                Function1 callback = (Function1) item2;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            }
            EffectsKt.DisposableEffect(item, (Function1) item2, composer2, 14 & index);
            item = Modifier.Companion;
            flag = composer2.changedInstance(this) | composer2.changedInstance(obj);
            matched = false;
            cachedValue = composer2.rememberedValue();
            sizeDp = 0;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) layoutCoordinates -> ContainerComposeOverlay.onTrackedRegionPositioned(this, obj, (androidx.compose.ui.layout.LayoutCoordinates) layoutCoordinates));
                item = modifier;
                Function1 callback2 = (Function1) item2;
                composer2.updateRememberedValue(callback2);
                item2 = callback2;
            }
            Modifier modifier2 = OnGloballyPositionedModifierKt.onGloballyPositioned((Modifier) item, (Function1) item2);
            sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            block.invoke(composer2, 14 & index >> 3);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ContainerComposeOverlay.recomposeTrackedRegion(this, obj, block, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public boolean shouldRenderForScreen(AbstractContainerScreen abstractContainerScreen) {
        return this.shouldInterceptSlotClicks(abstractContainerScreen);
    }

    public static final Unit onTopPanelPositioned(ContainerComposeOverlay containerComposeOverlay, LayoutCoordinates layoutCoordinates) {
        containerComposeOverlay.topPanelBounds = containerComposeOverlay.toGuiScaledRect(LayoutCoordinatesKt.boundsInRoot(layoutCoordinates));
        return Unit.INSTANCE;
    }

    private boolean isPointOverOverlay(double doubleVal, double doubleVal2) {
        if (this.containsPoint(this.rightPanelBounds, doubleVal, doubleVal2) || this.containsPoint(this.leftPanelBounds, doubleVal, doubleVal2) || this.containsPoint(this.bottomPanelBounds, doubleVal, doubleVal2)) {
            return true;
        } else if (this.trackedRegionBounds.isEmpty()) {
            return this.containsPoint(this.topPanelBounds, doubleVal, doubleVal2);
        } else {
            Iterable values = this.trackedRegionBounds.values();
            boolean flag;
            if (((Collection) values).isEmpty()) {
                flag = false;
            } else {
                Iterator it = values.iterator();
                flag = false;
                while (it.hasNext()) {
                    Object obj = it.next();
                    Rect rect = (Rect) obj;
                    if (this.containsPoint(rect, doubleVal, doubleVal2)) {
                        flag = true;
                        break;
                    }
                }
            }
            return flag;
        }
    }

    public final Modifier trackFocusModifier(Modifier modifier, Object obj) {
        return FocusChangedModifierKt.onFocusChanged(modifier, ((kotlin.jvm.functions.Function1) focusState -> ContainerComposeOverlay.onWidgetFocusChanged(this, obj, (androidx.compose.ui.focus.FocusState) focusState)));
    }

    public static final ComposeScene createComposeScene(ContainerComposeOverlay containerComposeOverlay) {
        return ComposeSceneCache.getOrCreateSceneDefault(ComposeSceneCache.INSTANCE, containerComposeOverlay, false, containerComposeOverlay.rootContent, 2, null);
    }

    private void setClearFocusGeneration(int idx) {
        MutableIntState clearFocusGeneration2 = this.clearFocusGeneration;
        clearFocusGeneration2.setIntValue(idx);
    }

    public boolean shouldShowAboveSlots() {
        return this.closeOnEscape;
    }

    public static final Unit onRightPanelPositioned(ContainerComposeOverlay containerComposeOverlay, LayoutCoordinates layoutCoordinates) {
        containerComposeOverlay.rightPanelBounds = containerComposeOverlay.toGuiScaledRect(LayoutCoordinatesKt.boundsInRoot(layoutCoordinates));
        return Unit.INSTANCE;
    }

    public static final DisposableEffectResult registerRegionDisposal(ContainerComposeOverlay containerComposeOverlay, Object obj, DisposableEffectScope disposableEffectScope) {
        return new ContainerComposeOverlay.RegionBoundsDisposal(containerComposeOverlay, obj);
    }

    public boolean onFocusedKeyPressed(AbstractContainerScreen abstractContainerScreen, KeyEvent keyEvent) {
        return false;
    }

    private void setHeaderSize(long longVal) {
        MutableState headerSizeState2 = this.headerSizeState;
        IntSize intSize = ComposeUnits.intSizeBox(longVal);
        headerSizeState2.setValue(intSize);
    }

    public static final Unit onWidgetFocusChanged(ContainerComposeOverlay containerComposeOverlay, Object obj, FocusState focusState) {
        if (focusState.getHasFocus()) {
            containerComposeOverlay.focusedKeys.add(obj);
        } else {
            containerComposeOverlay.focusedKeys.remove(obj);
        }
        return Unit.INSTANCE;
    }

    private Rect toGuiScaledRect(Rect rect) {
        float guiScale = (float) MinecraftAccessor.getInstance().getWindow().getGuiScale();
        return new Rect(rect.getLeft() / guiScale, rect.getTop() / guiScale, rect.getRight() / guiScale, rect.getBottom() / guiScale);
    }

    public final boolean handleCharTyped(CharacterEvent characterEvent) {
        if (!this.hasActiveFocus()) {
            return false;
        } else {
            this.inputBridge.onCharTyped(characterEvent);
            return true;
        }
    }

    public static final Unit onBottomPanelPositioned(ContainerComposeOverlay containerComposeOverlay, LayoutCoordinates layoutCoordinates) {
        containerComposeOverlay.bottomPanelBounds = containerComposeOverlay.toGuiScaledRect(LayoutCoordinatesKt.boundsInRoot(layoutCoordinates));
        return Unit.INSTANCE;
    }

    private void setContainerBounds(IntRect intRect) {
        MutableState containerBoundsState2 = this.containerBoundsState;
        containerBoundsState2.setValue(intRect);
    }

    public final boolean handleMouseClick(MouseButtonEvent mouseButtonEvent) {
        if (!this.isPointOverOverlay(mouseButtonEvent.x(), mouseButtonEvent.y())) {
            this.requestFocusRefresh();
            return false;
        } else {
            this.inputBridge.onMousePressed(mouseButtonEvent);
            return true;
        }
    }

    public Integer getSlotHighlightColor(AbstractContainerScreen abstractContainerScreen, long longVal) {
        return null;
    }

    public final void unregisterFocusTarget(Object obj) {
        this.focusedKeys.remove(obj);
    }

    public static final int getClearFocusGenerationBridge(ContainerComposeOverlay containerComposeOverlay) {
        return containerComposeOverlay.getClearFocusGeneration();
    }

    public final void updateScreenLayout(AbstractContainerScreen abstractContainerScreen) {
        int width = abstractContainerScreen.width;
        int idx = abstractContainerScreen.height - 8 - 97 - 4 - 3;
        long val = ComposeUnits.intSize((long) width << 32 | (long) idx & 4294967295L);
        Integer slotHighlightColor = this.getSlotHighlightColor(abstractContainerScreen, val);
        if (slotHighlightColor != null) {
            width = slotHighlightColor;
            AbstractContainerScreenAccessor abstractContainerScreenAccessor = (AbstractContainerScreenAccessor) abstractContainerScreen;
            abstractContainerScreenAccessor.nebulaClient$setTopPos((abstractContainerScreen.height - abstractContainerScreenAccessor.nebulaClient$getImageHeight() - 4) - RangesKt.coerceAtLeast(((int) (val & 4294967295L) - width) / 2, 0));
        }
    }

    public static final class RegionBoundsDisposal implements DisposableEffectResult {

        public final ContainerComposeOverlay this$0;

        public final Object regionKey;

        public RegionBoundsDisposal(ContainerComposeOverlay this0, Object regionKey2) {
            this.this$0 = this0;
            this.regionKey = regionKey2;
        }

        @Override
        public void dispose() {
            ContainerComposeOverlay.getTrackedRegionBounds(this.this$0).remove(this.regionKey);
        }
    }

    public static final class ClearFocusEffect extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final ContainerComposeOverlay this$0;

        public final FocusManager focusManager;

        public ClearFocusEffect(ContainerComposeOverlay this0, FocusManager focusManager2, Continuation continuation) {
            super(2, continuation);
            this.this$0 = this0;
            this.focusManager = focusManager2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (ContainerComposeOverlay.getClearFocusGenerationBridge(this.this$0) > 0) {
                        this.focusManager.clearFocus(true);
                    }
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new ContainerComposeOverlay.ClearFocusEffect(this.this$0, this.focusManager, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((ContainerComposeOverlay.ClearFocusEffect) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class Companion {

        public final void centerContainerVertically(AbstractContainerScreen abstractContainerScreen) {
            AbstractContainerScreenAccessor abstractContainerScreenAccessor = (AbstractContainerScreenAccessor) abstractContainerScreen;
            abstractContainerScreenAccessor.nebulaClient$setTopPos((abstractContainerScreen.height - abstractContainerScreenAccessor.nebulaClient$getImageHeight()) / 2);
        }

        public final int getInventoryDividerY(AbstractContainerScreen abstractContainerScreen) {
            AbstractContainerScreenAccessor abstractContainerScreenAccessor = (AbstractContainerScreenAccessor) abstractContainerScreen;
            return abstractContainerScreenAccessor.nebulaClient$getTopPos() + abstractContainerScreenAccessor.nebulaClient$getImageHeight() - 97 - 4;
        }

        public Companion(DefaultConstructorMarker defaultMarker) {
            this();
        }

        public Companion() {
        }
    }
}
