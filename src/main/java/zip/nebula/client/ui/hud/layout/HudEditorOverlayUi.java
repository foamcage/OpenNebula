package zip.nebula.client.ui.hud.layout;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutCoordinatesKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.IntSize;
import java.util.List;
import java.util.Map;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.CleanupDisposableEffect;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class HudEditorOverlayUi {

    public static final long TIMESTAMP = ColorKt.Color(4283096704L);

    public static final float FACTOR;

    public static final RoundedCornerShape CORNER_SHAPE;

    static {
        FACTOR = ComposeUnits.dp(260.0F);
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(10.0F));
    }

    public static final Unit resolveItems(List list, List list2, long longVal, DrawScope drawScope) {
        return HudEditorPanelUi.drawSnapGuideLines(list, list2, longVal, drawScope);
    }

    public static final Unit resolveHudPanel(HudPanelEntry hudPanelEntry) {
        HudEditorState.INSTANCE.selectElement(hudPanelEntry);
        return Unit.INSTANCE;
    }

    public static final Unit resolveHudPanel(HudPanelEntry hudPanelEntry, boolean flag) {
        hudPanelEntry.applyEnabled(!hudPanelEntry.isStatePrimary());
        if (hudPanelEntry.isStatePrimary() && flag) {
            HudEditorState.INSTANCE.selectElement(null);
        }
        return Unit.INSTANCE;
    }

    public static final Object resolveHudPanelPrimary(HudPanelEntry hudPanelEntry) {
        return hudPanelEntry.getText();
    }

    public static final Unit resolveDensity(Density density) {
        float pxValue = ComposeUnits.densityToPx(density, ComposeUnits.dp(6.0F));
        HudEditorState.INSTANCE.setSnapThresholdPx(pxValue);
        HudEditorState.INSTANCE.setSnapSpacingPx(2.0F * HudLayoutRegistry.INSTANCE.getFactor());
        return Unit.INSTANCE;
    }

    public static final DisposableEffectResult createDisposableEffectResult(DisposableEffectScope disposableEffectScope) {
        return new CleanupDisposableEffect();
    }

    public static final Unit resolveFocusState(FocusState focusState) {
        HudEditorState.INSTANCE.setInspectorVisible(focusState.getHasFocus());
        return Unit.INSTANCE;
    }

    public static final Unit resolveLayoutCoordinates(LayoutCoordinates layoutCoordinates) {
        HudEditorState.INSTANCE.setInspectorPanelBounds(LayoutCoordinatesKt.boundsInRoot(layoutCoordinates));
        return Unit.INSTANCE;
    }

    public static final Unit resolveLayoutCoordinatesPrimary(LayoutCoordinates layoutCoordinates) {
        HudEditorState.INSTANCE.setInspectorPanelBounds(LayoutCoordinatesKt.boundsInRoot(layoutCoordinates));
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        state.setValue(str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveIntSize(IntSize intSize) {
        HudLayoutRegistry.INSTANCE.applyTimestamp(ComposeUnits.intSizeUnbox(intSize));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget() {
        HudEditorState.INSTANCE.setGuidesVisible(!HudEditorState.INSTANCE.isGuidesVisible());
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary() {
        HudEditorState.INSTANCE.setSnapEnabled(true);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetSecondary() {
        HudEditorState.INSTANCE.setSnapEnabled(false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveLookupMap(Map map, LazyListScope lazyListScope) {
        return HudEditorPanelUi.populateGroupedLazyList(map, lazyListScope);
    }

    public static final Unit resolveCount(int idx, List list) {
        boolean hideAll = idx == list.size();
        for (Object item : list) {
            HudPanelEntry hudPanelEntry = (HudPanelEntry) item;
            hudPanelEntry.applyEnabled(hideAll);
        }
        if (hideAll && CollectionsKt.contains(list, HudEditorState.INSTANCE.getSelectedElement())) {
            HudEditorState.INSTANCE.selectElement(null);
        }
        return Unit.INSTANCE;
    }

    public static final void renderSection(boolean flag, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1247280823);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(block) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Density density = (Density) composer2.consume(CompositionLocalsKt.getLocalDensity());
            Function1 sizeCallback = (Function1) ComposeStateUtils.remember(
                composer2, () -> (Function1) intSize -> resolveIntSize((IntSize) intSize)
            );
            Modifier outerMod = OnRemeasuredModifierKt.onSizeChanged(
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), sizeCallback
            );
            MeasurePolicy outerPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerPolicy, outerMod);
            if (!flag) {
                composer2.startReplaceGroup(2000029905);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1999470603);
                boolean densityChanged = composer2.changed(density);
                Object cachedSideEffect = composer2.rememberedValue();
                Function0 densityEffect;
                if (!densityChanged && cachedSideEffect != Composer.Companion.getEmpty()) {
                    densityEffect = (Function0) cachedSideEffect;
                } else {
                    densityEffect = () -> resolveDensity(density);
                    composer2.updateRememberedValue(densityEffect);
                }
                EffectsKt.SideEffect(densityEffect, composer2, 0);
                Modifier scrimMod = ComposeGraphics.backgroundDefault(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.25F),
                    null,
                    2
                );
                PointerInputEventHandler pointerHandler = (PointerInputEventHandler) ComposeStateUtils.remember(
                    composer2, () -> PointerInputHandler.INSTANCE
                );
                BoxKt.Box(
                    SuspendingPointerInputFilterKt.pointerInput(scrimMod, Unit.INSTANCE, pointerHandler),
                    composer2,
                    0
                );
                composer2.endReplaceGroup();
            }
            Modifier innerMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            MeasurePolicy innerPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, innerPolicy, innerMod);
            block.invoke(composer2, 14 & index >> 3);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> renderContent(
                flag, block, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    public static final void renderSectionSecondary(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-249393141);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            Modifier fillMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, boxPolicy, fillMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            HudEditorPanelUi.renderSnapGuidesCanvas(composer2, 0);
            HudEditorPanelUi.renderInspectorFloatingPanel(boxScope, composer2, 6);
            composer2.endNode();
            Function1 cleanupEffect = (Function1) ComposeStateUtils.remember(
                composer2,
                () -> (Function1) disposableScope -> createDisposableEffectResult((DisposableEffectScope) disposableScope)
            );
            EffectsKt.DisposableEffect(Unit.INSTANCE, cleanupEffect, composer2, 54);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (composer, number) -> renderContentSecondary(
                idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    public static final void renderSectionPrimary(HudPanelEntry hudPanelEntry, Composer composer, int idx) {
        HudEditorToolbarUi.renderPanelEntryRow(hudPanelEntry, composer, idx);
    }

    public static final Unit renderContent(BoxScope boxScope, int idx, Composer composer, int changed) {
        HudEditorPanelUi.renderInspectorFloatingPanel(boxScope, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        VisibilityState visibilityState, String str, Function0 action, int idx, Composer composer, int changed
    ) {
        HudEditorToolbarUi.renderVisibilityButton(
            visibilityState, str, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(boolean flag, Function2 block, int idx, Composer composer, int changed) {
        renderSection(flag, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        HudEditorPanelUi.renderSnapGuidesCanvas(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
        Modifier modifier, VisibilityState visibilityState, String str, Function0 action,
        boolean flag, Function0 action2, Function3 content, int idx, int index, Composer composer, int changed
    ) {
        HudEditorToolbarUi.renderInspectorRowFrame(
            modifier, visibilityState, str, action, flag, action2, content, composer,
            RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(int idx, Composer composer, int changed) {
        HudEditorToolbarUi.renderInspectorFooter(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(BoxScope boxScope, int idx, Composer composer, int changed) {
        HudEditorPanelUi.renderInspectorFloatingPanel(boxScope, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(int idx, Composer composer, int changed) {
        renderSectionSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(HudPanelEntry hudPanelEntry, int idx, Composer composer, int changed) {
        HudEditorToolbarUi.renderPanelEntryRow(hudPanelEntry, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(
        String str, List list, LazyItemScope lazyItemScope, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            HudEditorToolbarUi.renderGroupHeaderRow(str, list, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlternate(int idx, Composer composer, int changed) {
        HudEditorPanelUi.renderSnapGuidesCanvas(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(HudPanelEntry hudPanelEntry, RowScope rowScope, Composer composer, int idx) {
        return HudEditorToolbarUi.renderPanelEntryContent(hudPanelEntry, rowScope, composer, idx);
    }

    public static final Unit renderContentAlt(String str, List list, int idx, Composer composer, int changed) {
        HudEditorToolbarUi.renderGroupHeaderRow(str, list, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(MutableState state, Map map, BoxScope boxScope, Composer composer, int idx) {
        return HudEditorPanelUi.renderInspectorExpandedContent(state, map, boxScope, composer, idx);
    }

    public static final Unit renderContentExtra(String str, RowScope rowScope, Composer composer, int idx) {
        return HudEditorToolbarUi.renderGroupHeaderLabel(str, rowScope, composer, idx);
    }

    public static final class ActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public ActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }
    }

    public static final class PointerInputHandler implements PointerInputEventHandler {

        public static final PointerInputHandler INSTANCE = new PointerInputHandler();

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(
                pointerInputScope, null, null, null,
                (Function1) offset -> resolveOffset((Offset) offset), 7, continuation
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolveOffset(Offset offset) {
            HudEditorState.INSTANCE.selectElement(null);
            HudEditorState.INSTANCE.bumpLayoutRevision();
            return Unit.INSTANCE;
        }
    }

    public static final class AndroidxCompose implements Function4 {

        public final List items;

        public AndroidxCompose(List items2) {
            this.items = items2;
        }

        @Composable
        public final void renderSection(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(
                        802480018, index, -1,
                        "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)"
                    );
                }
                int index2 = 14 & index;
                HudPanelEntry hudPanelEntry = (HudPanelEntry) this.items.get(idx);
                composer.startReplaceGroup(-1206902608);
                renderSectionPrimary(hudPanelEntry, composer, HudPanelEntry.STABILITY_FLAGS | 14 & index2 >> 3);
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderSection(
                (LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue()
            );
            return Unit.INSTANCE;
        }
    }

    public static final class PrimaryActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        public PrimaryActionEntry(Function1 transformCallback2, List items2) {
            this.transformCallback = transformCallback2;
            this.items = items2;
        }

        public final Object getCount(int idx) {
            return this.transformCallback.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.getCount(((Number) obj).intValue());
        }
    }

    public static final class Holder implements Function1 {

        public static final Holder INSTANCE = new Holder();

        public final Void resolveVoid(Object obj) {
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveVoid(obj);
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final FocusManager focusManager;

        public AsyncTask(FocusManager focusManager2, Continuation continuation) {
            super(2, continuation);
            this.focusManager = focusManager2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ComposeUiReflectBridge.FocusManager_clearFocus$default(this.focusManager, false, 1, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(this.focusManager, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public enum VisibilityState {
        Shown,
        Mixed,
        Hidden;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }
}
