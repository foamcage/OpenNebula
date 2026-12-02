package zip.nebula.client.ui.screen.dashboard;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.key.KeyEvent;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.screen.core.SpotlightEntry;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class MacroDashboardPanel {
    public static final RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F));
    public static final RoundedCornerShape secondaryRoundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F));
    public static final RoundedCornerShape altRoundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));

    static final void updateEntry(SpotlightEntry spotlightEntry) {
        Function1 onTriggerCallback = spotlightEntry.getKeybind().getOnTriggerCallback();
        if (onTriggerCallback != null) {
            onTriggerCallback.invoke(Boolean.TRUE);
            onTriggerCallback.invoke(Boolean.FALSE);
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(Function0 action, Composer composer2, int idx, int defaultFlags) {
        MacroDashboardPanelSections.renderPanel(action, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(String str, Function1 callback, FocusRequester focusRequester, Composer composer2, int idx) {
        MacroDashboardWidgetsUi.renderSearchHeader(str, callback, focusRequester, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(Modifier modifier, List list, int idx, String str, String str2, Integer intVal, Function1 callback, Composer composer2, int changed, int defaultFlags) {
        MacroDashboardPanelSections.renderPanel(modifier, list, idx, str, str2, intVal, callback, composer2, changed, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanelAlt(String str, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        MacroDashboardWidgetsUi.renderEmptyState(str, modifier, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(String str, Composer composer2, int idx) {
        MacroDashboardWidgetsUi.renderSectionHeader(str, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanelExtra(SpotlightEntry spotlightEntry, boolean flag, Function0 action, Composer composer2, int idx) {
        MacroDashboardWidgetsUi.renderSpotlightRow(spotlightEntry, flag, action, composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanelAlt(Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        MacroDashboardWidgetsUi.renderRunningBadge(modifier, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(Modifier modifier, String str, Painter painter, boolean flag, Composer composer2, int idx, int defaultFlags) {
        MacroDashboardWidgetsUi.renderKeycap(modifier, str, painter, flag, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderContent(Composer composer2, int idx) {
        MacroDashboardWidgetsUi.renderFooterLegend(composer2, idx);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderPanel(String str, List list, List list2, Composer composer2, int idx, int defaultFlags) {
        MacroDashboardWidgetsUi.renderShortcutHint(str, list, list2, composer2, idx, defaultFlags);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static final void renderContentSecondary(Composer composer2, int idx) {
        MacroDashboardWidgetsUi.renderDivider(composer2, idx);
    }

    static final boolean canHandleUiState(MutableState state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    static final void updateUiState(MutableState state, boolean flag) {
        state.setValue(Boolean.valueOf(flag));
    }

    static final String resolveText(MutableState state) {
        return (String) state.getValue();
    }

    static final void updateUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    static final Integer resolveCount(MutableState state) {
        return (Integer) state.getValue();
    }

    static final void updateUiStateExtra(MutableState state, Integer intVal) {
        state.setValue(intVal);
    }

    static final void updateCallback(Function0 action, MutableState state, SpotlightEntry spotlightEntry) {
        if (spotlightEntry.hasState()) {
            updateUiStateExtra(state, null);
            updateEntry(spotlightEntry);
            action.invoke();
        }
    }

    static final boolean canHandleSnakeMessage(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    static final long resolveTimestamp(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final int resolveCount(boolean flag, int idx, int index) {
        if (!flag) {
            return index;
        }
        return index < idx ? index + 1 : index + 2;
    }

    static final boolean canHandleSnakeMessageSecondary(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    static final long resolveTimestampSecondary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long resolveTimestampAlt(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final float resolveFactor(State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final Unit resolveMacroDashboard() {
        MinecraftAccessor.getInstance().gui.setScreen(null);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state, String str) {
        updateUiStateAlt(state, str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateSecondary(MutableState state, String str) {
        updateUiState(state, Objects.equals(str, "all"));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(Function0 action, int idx, int index, Composer composer, int changed) {
        renderPanel(action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandler(Function1 callback) {
        callback.invoke("");
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(Function1 callback, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        return MacroDashboardWidgetsUi.renderClearSearchButton(callback, animatedVisibilityScope, composer, idx);
    }

    public static final Unit renderPanelAlt(String str, Function1 callback, FocusRequester focusRequester, int idx, Composer composer, int changed) {
        renderPanel(str, callback, focusRequester, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(Modifier modifier, List list, int idx, String str, String str2, Integer intVal, Function1 callback, int index, int offset, Composer composer, int changed) {
        renderPanel(modifier, list, idx, str, str2, intVal, callback, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
        return Unit.INSTANCE;
    }

    public static final Object resolveCount(int idx, SpotlightEntry spotlightEntry) {
        return spotlightEntry.getUniqueId();
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContentAlt(String str, LazyItemScope lazyItemScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderPanel(str, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Object resolveCountSecondary(int idx, SpotlightEntry spotlightEntry) {
        return spotlightEntry.getUniqueId();
    }

    public static final Object resolveCountAlt(int idx, SpotlightEntry spotlightEntry) {
        return spotlightEntry.getUniqueId();
    }

    public static final Unit resolveRecentMacros(boolean flag, List list, int idx, List list2, Integer intVal, Function1 callback, String str, LazyListScope lazyListScope) {
        if (flag) {
            ComposeUiReflectBridge.LazyListScope_item$default(lazyListScope, "recent-macros-header", null, RecentMacrosHeader.INSTANCE.getComposableLambda(), 2, null);
            List recentSlice = CollectionsKt.take(list, idx);
            Function2 recentKeySelector = (number, spotlightEntry) -> resolveCount(KotlinReflectBridge.unboxInt(number), (SpotlightEntry) spotlightEntry);
            lazyListScope.items(
                recentSlice.size(),
                new ActionCallback(recentKeySelector, recentSlice),
                new SecondaryActionCallback(recentSlice),
                (Function4) ComposableLambdaKt.composableLambdaInstance(2039820996, true, new CachedActionCallback(recentSlice, intVal, callback))
            );
            if (!list2.isEmpty()) {
                ComposeUiReflectBridge.LazyListScope_item$default(
                    lazyListScope,
                    "remaining-keybinds-header",
                    null,
                    ComposableLambdaKt.composableLambdaInstance(
                        1587864938,
                        true,
                        (Function3) (lazyItemScope, composer, number) -> renderContentAlt(
                            str, (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
                        )
                    ),
                    2,
                    null
                );
                Function2 remainingKeySelector = (number, spotlightEntry) -> resolveCountSecondary(KotlinReflectBridge.unboxInt(number), (SpotlightEntry) spotlightEntry);
                lazyListScope.items(
                    list2.size(),
                    new DeferredActionCallback(remainingKeySelector, list2),
                    new LatestActionCallback(list2),
                    (Function4) ComposableLambdaKt.composableLambdaInstance(2039820996, true, new PendingActionCallback(list2, idx, intVal, callback))
                );
            }
        } else {
            Function2 allKeySelector = (number, spotlightEntry) -> resolveCountAlt(KotlinReflectBridge.unboxInt(number), (SpotlightEntry) spotlightEntry);
            lazyListScope.items(
                list.size(),
                new ExtraActionCallback(allKeySelector, list),
                new NextActionCallback(list),
                (Function4) ComposableLambdaKt.composableLambdaInstance(2039820996, true, new FallbackActionCallback(list, intVal, callback))
            );
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(Modifier modifier, List list, int idx, String str, String str2, Integer intVal, Function1 callback, int index, int offset, Composer composer, int changed) {
        renderPanel(modifier, list, idx, str, str2, intVal, callback, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(String str, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelExtra(String str, int idx, Composer composer, int changed) {
        renderPanel(str, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveEntry(SpotlightEntry spotlightEntry, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(spotlightEntry.hasState() ? 1.0F : 0.5F);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(SpotlightEntry spotlightEntry, boolean flag, Function0 action, int idx, Composer composer, int changed) {
        renderPanelExtra(spotlightEntry, flag, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelEntry(Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(Modifier modifier, String str, Painter painter, boolean flag, int idx, int index, Composer composer, int changed) {
        renderPanel(modifier, str, painter, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(String str, List list, List list2, int idx, int index, Composer composer, int changed) {
        renderPanel(str, list, list2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(int idx, Composer composer, int changed) {
        renderContentSecondary(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final void renderPanelSecondaryAlt(String str, Composer composer, int idx) {
        renderPanel(str, composer, idx);
    }

    public static final void updateUiStateSecondary(MutableState state, Integer intVal) {
        updateUiStateExtra(state, intVal);
    }

    public static final Integer resolveCountSecondary(MutableState state) {
        return resolveCount(state);
    }

    public static final void updateCallbackSecondary(Function0 action, MutableState state, SpotlightEntry spotlightEntry) {
        updateCallback(action, state, spotlightEntry);
    }

    public static final void updateUiStateSecondaryAlt(MutableState state, boolean flag) {
        updateUiState(state, flag);
    }

    public static final boolean canHandleUiStateSecondary(MutableState state) {
        return canHandleUiState(state);
    }

    public static final int resolveCountSecondary(boolean flag, int idx, int index) {
        return resolveCount(flag, idx, index);
    }

    public static final void renderPanelSecondaryAlt(SpotlightEntry spotlightEntry, boolean flag, Function0 action, Composer composer, int idx) {
        renderPanelExtra(spotlightEntry, flag, action, composer, idx);
    }

    public static final class ActionCallback implements Function1 {
        public final Function2 biHandler;
        public final List items;

        public ActionCallback(Function2 biHandler2, List items2) {
            this.biHandler = biHandler2;
            this.items = items2;
        }

        public final Object resolveBiHandler(int idx) {
            return this.biHandler.invoke(Integer.valueOf(idx), this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveBiHandler(((Number) obj).intValue());
        }
    }

    public static final class SecondaryActionCallback implements Function1 {
        public final List items;

        public SecondaryActionCallback(List items2) {
            this.items = items2;
        }

        public final Object resolveItems(int idx) {
            this.items.get(idx);
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveItems(((Number) obj).intValue());
        }
    }

    public static final class AltActionCallback implements Function1 {
        public final List items;
        public final MutableState uiState;
        public final Function0 callback;
        public final MutableState secondaryUiState;

        public AltActionCallback(List items2, MutableState uiState2, Function0 callback2, MutableState secondaryUiState2) {
            this.items = items2;
            this.uiState = uiState2;
            this.callback = callback2;
            this.secondaryUiState = secondaryUiState2;
        }

        public final Boolean resolveFlag(Object obj) {
            return MacroDashboardItemsUi.handleDashboardKeyEvent(this.items, this.uiState, this.callback, this.secondaryUiState, obj);
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent) obj));
        }
    }

    public static final class FallbackActionCallback implements Function4 {
        public final List items;
        public final Integer count;
        public final Function1 handler;

        public FallbackActionCallback(List items2, Integer count2, Function1 handler2) {
            this.items = items2;
            this.count = count2;
            this.handler = handler2;
        }

        @Composable
        public final void renderPanel(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            MacroDashboardItemsUi.renderIndexedSpotlightItem(this.items, 0, this.count, this.handler, -1762458663, 0, lazyItemScope, idx, composer, changed);
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderPanel((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class ExtraActionCallback implements Function1 {
        public final Function2 biHandler;
        public final List items;

        public ExtraActionCallback(Function2 biHandler2, List items2) {
            this.biHandler = biHandler2;
            this.items = items2;
        }

        public final Object resolveBiHandler(int idx) {
            return this.biHandler.invoke(Integer.valueOf(idx), this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveBiHandler(((Number) obj).intValue());
        }
    }

    public static final class AuxiliaryActionCallback implements Function0 {
        public final Function1 handler;
        public final SpotlightEntry entry;

        public AuxiliaryActionCallback(Function1 handler2, SpotlightEntry entry2) {
            this.handler = handler2;
            this.entry = entry2;
        }

        public final void updateHandler() {
            this.handler.invoke(this.entry);
        }

        @Override
        public Object invoke() {
            this.updateHandler();
            return Unit.INSTANCE;
        }
    }

    public static final class ExtendedActionCallback implements Function0 {
        public final Function1 handler;
        public final SpotlightEntry entry;

        public ExtendedActionCallback(Function1 handler2, SpotlightEntry entry2) {
            this.handler = handler2;
            this.entry = entry2;
        }

        public final void updateHandler() {
            this.handler.invoke(this.entry);
        }

        @Override
        public Object invoke() {
            this.updateHandler();
            return Unit.INSTANCE;
        }
    }

    public static final class InvokeAndCloseRef extends FunctionReferenceImpl implements Function1 {
        public final Function0 callback;
        public final MutableState uiState;

        public InvokeAndCloseRef(Function0 callback2, MutableState uiState2) {
            super(1, Kotlin.class, "invokeAndClose", "CommandPalette$invokeAndClose(Lkotlin/jvm/functions/Function0;Landroidx/compose/runtime/MutableState;Lzip/nebula/client/ui/screen/SpotlightEntry;)V", 0);
            this.callback = callback2;
            this.uiState = uiState2;
        }

        public final void setCallback(SpotlightEntry spotlightEntry) {
            updateCallbackSecondary(this.callback, this.uiState, spotlightEntry);
        }

        @Override
        public Object invoke(Object obj) {
            this.setCallback((SpotlightEntry) obj);
            return Unit.INSTANCE;
        }
    }

    public static final class DeferredActionCallback implements Function1 {
        public final Function2 biHandler;
        public final List items;

        public DeferredActionCallback(Function2 biHandler2, List items2) {
            this.biHandler = biHandler2;
            this.items = items2;
        }

        public final Object resolveBiHandler(int idx) {
            return this.biHandler.invoke(Integer.valueOf(idx), this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveBiHandler(((Number) obj).intValue());
        }
    }

    public static final class PendingActionCallback implements Function4 {
        public final List items;
        public final int count;
        public final Integer secondaryCount;
        public final Function1 handler;

        public PendingActionCallback(List items2, int count2, Integer secondaryCount2, Function1 handler2) {
            this.items = items2;
            this.count = count2;
            this.secondaryCount = secondaryCount2;
            this.handler = handler2;
        }

        @Composable
        public final void renderPanel(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            MacroDashboardItemsUi.renderIndexedSpotlightItem(this.items, this.count, this.secondaryCount, this.handler, 2027203332, 1, lazyItemScope, idx, composer, changed);
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderPanel((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final FocusRequester focusRequester;

        public SecondaryAsyncTask(FocusRequester focusRequester2, Continuation continuation) {
            super(2, continuation);
            this.focusRequester = focusRequester2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(this.focusRequester, 0, 1, null);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new SecondaryAsyncTask(this.focusRequester, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class CachedActionCallback implements Function4 {
        public final List items;
        public final Integer count;
        public final Function1 handler;

        public CachedActionCallback(List items2, Integer count2, Function1 handler2) {
            this.items = items2;
            this.count = count2;
            this.handler = handler2;
        }

        @Composable
        public final void renderPanel(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            MacroDashboardItemsUi.renderIndexedSpotlightItem(this.items, 0, this.count, this.handler, -492299198, 2, lazyItemScope, idx, composer, changed);
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderPanel((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class LatestActionCallback implements Function1 {
        public final List items;

        public LatestActionCallback(List items2) {
            this.items = items2;
        }

        public final Object resolveItems(int idx) {
            this.items.get(idx);
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveItems(((Number) obj).intValue());
        }
    }

    public static final class AltAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final MutableState uiState;
        public final List items;

        public AltAsyncTask(MutableState uiState2, List items2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
            this.items = items2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Integer current = resolveCountSecondary(this.uiState);
                    Integer next = null;
                    if (current != null) {
                        int idx = current.intValue();
                        if (idx >= 0 && idx < this.items.size()) {
                            next = current;
                        }
                    }
                    updateUiStateSecondary(this.uiState, next);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AltAsyncTask(this.uiState, this.items, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((AltAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class PreviousActionCallback implements Function0 {
        public final Function1 handler;
        public final SpotlightEntry entry;

        public PreviousActionCallback(Function1 handler2, SpotlightEntry entry2) {
            this.handler = handler2;
            this.entry = entry2;
        }

        public final void updateHandler() {
            this.handler.invoke(this.entry);
        }

        @Override
        public Object invoke() {
            this.updateHandler();
            return Unit.INSTANCE;
        }
    }

    public static final class NextActionCallback implements Function1 {
        public final List items;

        public NextActionCallback(List items2) {
            this.items = items2;
        }

        public final Object resolveItems(int idx) {
            this.items.get(idx);
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveItems(((Number) obj).intValue());
        }
    }

    public static final class RecentMacrosHeader {
        public static final RecentMacrosHeader INSTANCE = new RecentMacrosHeader();
        public static Function3 composableLambda = ComposableLambdaKt.composableLambdaInstance(
            -1028856497,
            false,
            (Function3) (lazyItemScope, composer, number) -> renderRecentMacros(
                (LazyItemScope) lazyItemScope, (Composer) composer, ((Number) number).intValue()
            )
        );

        public final Function3 getComposableLambda() {
            return composableLambda;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderRecentMacros(LazyItemScope lazyItemScope, Composer composer, int idx) {
            if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                renderPanelSecondaryAlt("Recent macros", composer, 6);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
