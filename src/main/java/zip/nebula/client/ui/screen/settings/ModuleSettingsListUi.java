package zip.nebula.client.ui.screen.settings;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListItemInfo;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusManager;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.layout.LayoutCoordinates;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics.Kotlin;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.flow.Flow;
import kotlinx.coroutines.flow.FlowCollector;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.compose.runtime.SuspendEditGuard;
import zip.nebula.client.ui.screen.settings.module.ModuleSettingsBrowserContent;
import zip.nebula.client.ui.screen.settings.module.ModuleSettingsSidebarUi;
import zip.nebula.client.ui.widget.surface.SettingPanelRenderer;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.CoroutineUtils;

public final class ModuleSettingsListUi {

    public static final float FACTOR = ComposeUnits.dp(24.0F);
    public static final float PRIMARY_FACTOR = ComposeUnits.dp(24.0F);

    private ModuleSettingsListUi() {
    }

    public static final Object resolveLazyListState(LazyListState lazyListState) {
        return TuplesKt.to(lazyListState.getFirstVisibleItemIndex(), lazyListState.getFirstVisibleItemScrollOffset());
    }

    public static final SettingSearchIndex resolveStateHolder(State state) {
        return (SettingSearchIndex) state.getValue();
    }

    public static final boolean isSetting(Setting setting, String str) {
        if (setting instanceof BannerSetting) {
            return false;
        }
        if (StringsKt.contains(setting.getName(), str, true)) {
            return true;
        }
        String description = setting.getDescription();
        return description != null && StringsKt.contains(description, str, true);
    }

    @Composable
    public static final void renderSection(
            ConfigManager configManager, String str2, Function0 action, String str3, String str4, String str5,
            Modifier modifier, String str6, Setting setting, Function1 callback,
            Composer composer2, int idx, int defaultFlags
    ) {
        ModuleSettingsBrowserContent.renderBrowserSection(
                configManager, str2, action, str3, str4, str5, modifier, str6,
                setting, callback, composer2, idx, defaultFlags
        );
    }

    public static final Setting resolveSettingPrimary(MutableState state) {
        return (Setting) state.getValue();
    }

    public static final Setting resolveSettingAlternate(MutableState state) {
        return (Setting) state.getValue();
    }

    public static final void processUiState(MutableState state, Setting setting) {
        state.setValue(setting);
    }

    public static final void processUiStatePrimaryAlt(MutableState state, Setting setting) {
        state.setValue(setting);
    }

    public static final void processUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    public static final void processUiStatePrimary(MutableState state, String str) {
        state.setValue(str);
    }

    public static final void processUiStateSecondary(MutableState state, String str) {
        state.setValue(str);
    }

    public static final void processUiStateExtra(MutableState state, boolean flag) {
        state.setValue(flag);
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return (Boolean) state.getValue();
    }

    public static final String resolveTextAlternate(MutableState state) {
        return (String) state.getValue();
    }

    public static final Unit resolveTextAlt(String str) {
        return Unit.INSTANCE;
    }

    public static final Function1 resolveTransformCallback(State state) {
        return (Function1) state.getValue();
    }

    public static final Unit resolveTransformCallback(Function1 callback, String str) {
        callback.invoke(str);
        return Unit.INSTANCE;
    }

    public static final void processCoroutineScopePrimary(
            CoroutineScope scope, MutableState state, MutableState state2, MutableState state3,
            State state4, SuspendEditGuard suspendEditGuard, LazyListState lazyListState, String str
    ) {
        state.setValue(str);
        Job activeJob = (Job) state2.getValue();
        if (activeJob != null) {
            KotlinStdlib.cancelJob(activeJob, null, 1);
        }
        Job newJob = CoroutineUtils.launch(
                scope, new PrimaryAsyncTask(str, state3, state4, suspendEditGuard, lazyListState, null)
        );
        state2.setValue(newJob);
    }

    public static final Unit resolveTimestamp(long longVal, ContentDrawScope contentDrawScope) {
        return ModuleSettingsSidebarUi.drawRightBorder(longVal, contentDrawScope);
    }

    public static final Unit resolveTimestamp(
            long longVal, Set set, String str, long longVal2,
            Animatable animatable, Animatable animatable2, MutableState state, DrawScope drawScope
    ) {
        return ModuleSettingsSidebarUi.drawIndicatorRail(
                longVal, set, str, longVal2, animatable, animatable2, state, drawScope
        );
    }

    public static final Unit resolveObservableMap(
            SnapshotStateMap snapshotStateMap, String str, LayoutCoordinates layoutCoordinates
    ) {
        return ModuleSettingsSidebarUi.recordCategoryBounds(snapshotStateMap, str, layoutCoordinates);
    }

    public static final Unit resolveTarget(
            SettingSearchIndex settingSearchIndex, String str, MutableState state,
            Function0 action, MutableState state2, MutableState state3, LazyListScope lazyListScope
    ) {
        for (Object item : settingSearchIndex.getGroups()) {
            FilteredModuleSettingsSection section = (FilteredModuleSettingsSection) item;
            Function3 headerLambda = ComposableLambdaKt.composableLambdaInstance(
                    -1384318922, true,
                    (Function3) (scope, c, num) -> renderContent(
                            section, str, state, action, state2,
                            (LazyItemScope) scope, (Composer) c, ((Number) num).intValue()
                    )
            );
            lazyListScope.item("category/" + section.getTitle(), "category", headerLambda);
            SettingPanelRenderer.appendSettingItems(
                    lazyListScope, section.getTitle(), section.getEntries(),
                    ComposeUnits.dp(28.0F), (Setting) state3.getValue()
            );
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(
            FilteredModuleSettingsSection section, Function0 action, MutableState state
    ) {
        Setting firstSetting = ((SettingUiState) CollectionsKt.first(section.getEntries())).getSetting();
        state.setValue(firstSetting);
        action.invoke();
        return Unit.INSTANCE;
    }

    @Composable
    public static final Unit renderContent(
            FilteredModuleSettingsSection section, String str, MutableState state, Function0 action,
            MutableState state2, LazyItemScope lazyItemScope, Composer composer2, int idx
    ) {
        return ModuleSettingsBrowserContent.renderCategoryHeaderItem(
                section, str, state, action, state2, lazyItemScope, composer2, idx
        );
    }

    @Composable
    public static final Unit renderContentAlt(
            Function0 action, FilteredModuleSettingsSection section, MutableState state,
            Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean changed = composer.changed(action) | composer.changedInstance(section);
            Function0 onClick = (Function0) ComposeStateUtils.remember(
                    composer, changed, () -> (Function0) () -> resolveTarget(section, action, state)
            );
            ModuleSettingsBrowserContent.renderJumpChip(onClick, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static final Unit renderContentExtra(
            String str, String str2, Function1 callback,
            AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            boolean isSelected = Objects.equals(str, str2);
            boolean changed = composer.changed(callback) | composer.changed(str);
            Object rememberedClick = composer.rememberedValue();
            if (changed || rememberedClick == Composer.Companion.getEmpty()) {
                rememberedClick = (Function0) () -> resolveTransformCallback(callback, str);
                composer.updateRememberedValue(rememberedClick);
            }
            ModuleSettingsSidebarUi.renderCategoryItem(str, isSelected, (Function0) rememberedClick, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(Function0 action, int idx, Composer composer, int changed) {
        ModuleSettingsBrowserContent.renderJumpChip(action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            String str, String str2, String str3, int idx, Composer composer, int changed
    ) {
        ModuleSettingsBrowserContent.renderEmptyPlaceholder(
                str, str2, str3, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, String str2, int idx, Composer composer, int changed) {
        ModuleSettingsSidebarUi.renderModuleHeaderSummary(
                str, str2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            ConfigManager configManager, String str, Function0 action, String str2, String str3, String str4,
            Modifier modifier, String str5, Setting setting, Function1 callback,
            int idx, int index, Composer composer, int changed
    ) {
        renderSection(
                configManager, str, action, str2, str3, str4, modifier, str5, setting, callback,
                composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(
            String str, boolean flag, Function0 action, int idx, Composer composer, int changed
    ) {
        ModuleSettingsSidebarUi.renderCategoryItem(
                str, flag, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1)
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            List list, Set set, String str, Function1 callback, ScrollState scrollState,
            Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        ModuleSettingsSidebarUi.renderCategoryListWithIndicator(
                list, set, str, callback, scrollState, modifier,
                composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(
            String str, String str2, List list, Set set, String str3, Function1 callback,
            Modifier modifier, int idx, int index, Composer composer, int changed
    ) {
        ModuleSettingsSidebarUi.renderCategoriesSidebar(
                str, str2, list, set, str3, callback, modifier,
                composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index
        );
        return Unit.INSTANCE;
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final LazyListState lazyListState;
        public final float factor;
        public final State stateHolder;
        public final SuspendEditGuard clientClass;
        public final MutableState uiState;

        public AsyncTask(
                LazyListState lazyListState2, float factor2, State stateHolder2,
                SuspendEditGuard clientClass2, MutableState uiState2, Continuation continuation
        ) {
            super(2, continuation);
            this.lazyListState = lazyListState2;
            this.factor = factor2;
            this.stateHolder = stateHolder2;
            this.clientClass = clientClass2;
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    Flow flow = SnapshotStateKt.snapshotFlow(
                            () -> resolvePair(this.lazyListState, this.factor, this.stateHolder)
                    );
                    FlowCollector collector = new StateData(this.clientClass, this.uiState);
                    this.label = 1;
                    if (flow.collect(collector, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        public static final Pair resolvePair(LazyListState lazyListState2, float floatVal, State state) {
            LazyListItemInfo matchedItem = null;
            for (Object item : lazyListState2.getLayoutInfo().getVisibleItemsInfo()) {
                LazyListItemInfo info = (LazyListItemInfo) item;
                if ((float) (info.getOffset() + info.getSize()) > floatVal) {
                    matchedItem = info;
                    break;
                }
            }
            Object scrollPos = ModuleSettingsListUi.resolveLazyListState(lazyListState2);
            String group = matchedItem != null
                    ? (String) CollectionsKt.getOrNull(
                            ModuleSettingsListUi.resolveStateHolder(state).getGroupByFlatIndex(),
                            matchedItem.getIndex()
                    )
                    : null;
            return TuplesKt.to(scrollPos, group);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(
                    this.lazyListState, this.factor, this.stateHolder, this.clientClass, this.uiState, continuation
            );
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        public static final class StateData implements FlowCollector {

            public final SuspendEditGuard clientClass;
            public final MutableState uiState;

            public StateData(SuspendEditGuard clientClass2, MutableState uiState2) {
                this.clientClass = clientClass2;
                this.uiState = uiState2;
            }

            public final Object resolvePair(Pair pair, Continuation continuation) {
                Object pos = pair.component1();
                String group = (String) pair.component2();
                if (group != null && this.clientClass.consumeExternalChange(pos)) {
                    ModuleSettingsListUi.processUiStatePrimary(this.uiState, group);
                }
                return Unit.INSTANCE;
            }

            @Override
            public Object emit(Object obj, Continuation continuation) {
                return this.resolvePair((Pair) obj, continuation);
            }
        }
    }

    public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final String text;
        public final State stateHolder;

        public SecondaryAsyncTask(String text2, State stateHolder2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
            this.stateHolder = stateHolder2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            if (this.text != null) {
                ModuleSettingsListUi.resolveTransformCallback(this.stateHolder).invoke(this.text);
            }
            return Unit.INSTANCE;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((SecondaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new SecondaryAsyncTask(this.text, this.stateHolder, continuation);
        }
    }

    public static final class PointerInputHandler implements PointerInputEventHandler {

        public final FocusManager focusManager;

        public PointerInputHandler(FocusManager focusManager2) {
            this.focusManager = focusManager2;
        }

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = ComposeInteraction.detectTapGestures(
                    pointerInputScope, null, null, null,
                    offset -> resolveFocusManager(this.focusManager, (Offset) offset), 7, continuation
            );
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public static final Unit resolveFocusManager(FocusManager focusManager2, Offset offset) {
            ComposeUiReflectBridge.FocusManager_clearFocus$default(focusManager2, false, 1, null);
            return Unit.INSTANCE;
        }
    }

    public static final class AlternateAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final String text;
        public final LazyListState lazyListState;
        public final MutableState uiState;
        public final MutableState primaryUiState;
        public final State stateHolder;
        public final MutableState secondaryUiState;
        public final MutableState alternateUiState;

        public AlternateAsyncTask(
                String text2, LazyListState lazyListState2, MutableState uiState2,
                MutableState primaryUiState2, State stateHolder2, MutableState secondaryUiState2,
                MutableState alternateUiState2, Continuation continuation
        ) {
            super(2, continuation);
            this.text = text2;
            this.lazyListState = lazyListState2;
            this.uiState = uiState2;
            this.primaryUiState = primaryUiState2;
            this.stateHolder = stateHolder2;
            this.secondaryUiState = secondaryUiState2;
            this.alternateUiState = alternateUiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            if (Objects.equals(this.text, ModuleSettingsListUi.resolveTextAlternate(this.uiState))) {
                return Unit.INSTANCE;
            }
            ModuleSettingsListUi.processUiStateAlt(this.uiState, this.text);
            Setting pendingSetting = ModuleSettingsListUi.resolveSettingPrimary(this.primaryUiState);
            ModuleSettingsListUi.processUiState(this.primaryUiState, null);
            Integer flatIdx = pendingSetting != null
                    ? ModuleSettingsListUi.resolveStateHolder(this.stateHolder).findSettingFlatIndex(pendingSetting)
                    : null;
            if (flatIdx != null) {
                String group = (String) ModuleSettingsListUi.resolveStateHolder(this.stateHolder)
                        .getGroupByFlatIndex().get(flatIdx.intValue());
                ModuleSettingsListUi.processUiStatePrimary(this.secondaryUiState, group);
                ModuleSettingsListUi.processUiStatePrimaryAlt(this.alternateUiState, pendingSetting);
            }
            int scrollTarget = flatIdx != null ? flatIdx.intValue() - 1 : 0;
            ComposeUiReflectBridge.LazyListState_requestScrollToItem$default(
                    this.lazyListState, scrollTarget, 0, 2, null
            );
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AlternateAsyncTask(
                    this.text, this.lazyListState, this.uiState, this.primaryUiState,
                    this.stateHolder, this.secondaryUiState, this.alternateUiState, continuation
            );
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AlternateAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class FallbackAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final MutableState uiState;

        public FallbackAsyncTask(MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0 -> {
                    ResultKt.throwOnFailure(obj);
                    if (ModuleSettingsListUi.resolveSettingAlternate(this.uiState) == null) {
                        return Unit.INSTANCE;
                    }
                    long highlightDuration = DurationKt.toDuration(1.5, DurationUnit.SECONDS);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(highlightDuration, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                case 1 -> ResultKt.throwOnFailure(obj);
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ModuleSettingsListUi.processUiStatePrimaryAlt(this.uiState, null);
            return Unit.INSTANCE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new FallbackAsyncTask(this.uiState, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((FallbackAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class JumpToRef extends FunctionReferenceImpl implements Function1 {

        public final CoroutineScope coroutineScope;
        public final MutableState uiState;
        public final MutableState primaryUiState;
        public final MutableState secondaryUiState;
        public final State stateHolder;
        public final SuspendEditGuard clientClass;
        public final LazyListState lazyListState;

        public JumpToRef(
                CoroutineScope coroutineScope2, MutableState uiState2, MutableState primaryUiState2,
                MutableState secondaryUiState2, State stateHolder2, SuspendEditGuard clientClass2,
                LazyListState lazyListState2
        ) {
            super(
                    1, Kotlin.class, "jumpTo",
                    "SettingsBrowser$jumpTo(Lkotlinx/coroutines/CoroutineScope;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/MutableState;Landroidx/compose/runtime/State;Lzip/nebula/client/ui/compose/SuspendEditGuard;Landroidx/compose/foundation/lazy/LazyListState;Ljava/lang/String;)V",
                    0
            );
            this.coroutineScope = coroutineScope2;
            this.uiState = uiState2;
            this.primaryUiState = primaryUiState2;
            this.secondaryUiState = secondaryUiState2;
            this.stateHolder = stateHolder2;
            this.clientClass = clientClass2;
            this.lazyListState = lazyListState2;
        }

        @Override
        public Object invoke(Object obj) {
            this.applyText((String) obj);
            return Unit.INSTANCE;
        }

        public final void applyText(String str) {
            ModuleSettingsListUi.processCoroutineScopePrimary(
                    this.coroutineScope, this.uiState, this.primaryUiState, this.secondaryUiState,
                    this.stateHolder, this.clientClass, this.lazyListState, str
            );
        }
    }
}
