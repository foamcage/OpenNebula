package zip.nebula.client.network.proxy;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.BuildersKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.screen.settings.ProxyManagerPanel;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;

public final class ProxyListViewModel {
    public final CoroutineScope coroutineScope;
    public int count;
    public final SnapshotStateList observableList;
    public final MutableState uiState;
    public final MutableState primaryUiState;
    public final MutableState secondaryUiState;
    public final SnapshotStateMap observableMap;
    public final Map lookupMap;
    public Job activeJob;

    @SuppressWarnings("unchecked")
    public ProxyListViewModel(CoroutineScope coroutineScope2) {
        this.coroutineScope = coroutineScope2;
        SnapshotStateList initialList = SnapshotStateKt.mutableStateListOf();
        for (Object item : ProxyStore.INSTANCE.getEntries()) {
            initialList.add(new ProxyEntryState(this.count++, (ProxyEntry) item));
        }

        this.observableList = initialList;
        this.uiState = ComposeStateUtils.mutableStateOf(Boolean.valueOf(ProxyStore.INSTANCE.isENABLED()));
        this.primaryUiState = ComposeStateUtils.mutableStateOf(Integer.valueOf(ProxyStore.INSTANCE.getCount()));
        this.secondaryUiState = ComposeStateUtils.mutableStateOf(resolveInitialSelectedIndex(initialList));
        this.observableMap = SnapshotStateKt.mutableStateMapOf();
        this.lookupMap = new LinkedHashMap();
    }

    private static Integer resolveInitialSelectedIndex(SnapshotStateList list) {
        ProxyEntryState selected = (ProxyEntryState) CollectionsKt.getOrNull(list, ProxyStore.INSTANCE.getCount());
        if (selected != null) {
            return Integer.valueOf(selected.getIndex());
        }
        ProxyEntryState first = (ProxyEntryState) CollectionsKt.firstOrNull(list);
        return first != null ? Integer.valueOf(first.getIndex()) : null;
    }

    public final SnapshotStateList getObservableList() {
        return this.observableList;
    }

    public final boolean isState() {
        State uiState2 = this.uiState;
        return ((Boolean) uiState2.getValue()).booleanValue();
    }

    @SuppressWarnings("unchecked")
    private void processEnabled(boolean flag) {
        this.uiState.setValue(Boolean.valueOf(flag));
    }

    private int resolveCount() {
        State primaryUiState2 = this.primaryUiState;
        return ((Number) primaryUiState2.getValue()).intValue();
    }

    @SuppressWarnings("unchecked")
    private void processCount(int idx) {
        this.primaryUiState.setValue(Integer.valueOf(idx));
    }

    public final Integer getIndex() {
        State secondaryUiState2 = this.secondaryUiState;
        return (Integer) secondaryUiState2.getValue();
    }

    @SuppressWarnings("unchecked")
    public final void updateIndex(Integer intVal) {
        this.secondaryUiState.setValue(intVal);
    }

    public final SnapshotStateMap getObservableMap() {
        return this.observableMap;
    }

    public final ProxyEntryState getState() {
        Integer selectedIdx = this.getIndex();
        if (selectedIdx == null) {
            return null;
        }
        for (Object item : this.observableList) {
            ProxyEntryState entryState = (ProxyEntryState) item;
            if (entryState.getIndex() == selectedIdx.intValue()) {
                return entryState;
            }
        }
        return null;
    }

    public final ProxyEntryState getStatePrimary() {
        return this.isState()
            ? (ProxyEntryState) CollectionsKt.getOrNull(this.observableList, this.resolveCount())
            : null;
    }

    public final ProxyProbeState getState(ProxyEntryState proxyEntryState) {
        ProxyProbeState probeState = (ProxyProbeState) this.observableMap.get(Integer.valueOf(proxyEntryState.getIndex()));
        return probeState != null ? probeState : ProxyProbeState.Unknown.INSTANCE;
    }

    @SuppressWarnings("unchecked")
    public final void processProxy() {
        ProxyEntry proxyEntry = new ProxyEntry("Proxy " + (this.observableList.size() + 1), "127.0.0.1", 1080);
        ProxyStore.INSTANCE.applyProxyEntry(proxyEntry);
        ProxyEntryState proxyEntryState = new ProxyEntryState(this.count++, proxyEntry);
        this.observableList.add(proxyEntryState);
        this.updateIndex(Integer.valueOf(proxyEntryState.getIndex()));
    }

    public final void processTarget(ProxyEntryState proxyEntryState, ProxyEntry proxyEntry) {
        int idx = this.observableList.indexOf(proxyEntryState);
        if (idx < 0) {
            return;
        }
        ProxyEntry normalized = ProxyEntry.copyWithDefaults(
            proxyEntry,
            proxyEntryState.getStatus().getName(),
            null,
            0,
            null,
            null,
            null,
            62,
            null
        );
        boolean endpointChanged = !Objects.equals(normalized, proxyEntryState.getStatus());
        proxyEntryState.setStatus(proxyEntry);
        ProxyStore.INSTANCE.applyCount(idx, proxyEntry, false);
        if (endpointChanged) {
            this.cancelProbeForEntry(proxyEntryState.getIndex());
            this.observableMap.remove(Integer.valueOf(proxyEntryState.getIndex()));
        }
        this.stopTarget();
    }

    public final void applyTarget(ProxyEntryState proxyEntryState) {
        int idx = this.observableList.indexOf(proxyEntryState);
        if (idx < 0) {
            return;
        }
        ProxyStore.INSTANCE.applyCount(idx);
        this.observableList.remove(idx);
        this.cancelProbeForEntry(proxyEntryState.getIndex());
        this.observableMap.remove(Integer.valueOf(proxyEntryState.getIndex()));
        this.processCount(ProxyStore.INSTANCE.getCount());

        int clampedIdx = RangesKt.coerceAtMost(idx, CollectionsKt.getLastIndex(this.observableList));
        ProxyEntryState nextSelected = (ProxyEntryState) CollectionsKt.getOrNull(this.observableList, clampedIdx);
        this.updateIndex(nextSelected != null ? Integer.valueOf(nextSelected.getIndex()) : null);
    }

    public final void applyTargetPrimary(ProxyEntryState proxyEntryState) {
        ProxyStore.INSTANCE.applyCountPrimary(this.observableList.indexOf(proxyEntryState));
        this.processCount(ProxyStore.INSTANCE.getCount());
        this.applyEnabled(true);
    }

    public final void applyEnabled(boolean flag) {
        this.processEnabled(flag);
        ProxyStore.INSTANCE.applyEnabled(flag);
    }

    @SuppressWarnings("unchecked")
    public final void removeTarget(ProxyEntryState proxyEntryState) {
        int entryIdx = proxyEntryState.getIndex();
        this.cancelProbeForEntry(entryIdx);
        this.observableMap.put(Integer.valueOf(entryIdx), ProxyProbeState.Testing.INSTANCE);
        Job probeJob = CoroutineUtils.launch(
            this.coroutineScope,
            new PrimaryAsyncTask(proxyEntryState.getStatus(), proxyEntryState, this, null)
        );
        this.lookupMap.put(Integer.valueOf(entryIdx), probeJob);
    }

    private void cancelProbeForEntry(int entryIdx) {
        Job job = (Job) this.lookupMap.remove(Integer.valueOf(entryIdx));
        if (job != null) {
            KotlinStdlib.cancelJob(job, null, 1);
        }
    }

    public final void processTarget() {
        for (Object item : this.observableList) {
            this.removeTarget((ProxyEntryState) item);
        }
    }

    private void stopTarget() {
        if (this.activeJob != null) {
            KotlinStdlib.cancelJob(this.activeJob, null, 1);
        }
        this.activeJob = CoroutineUtils.launch(this.coroutineScope, new AsyncTask(null));
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;

        public AsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        @SuppressWarnings("unchecked")
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(ProxyManagerPanel.getTIMEOUT_DURATION(), this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                case 2:
                    ResultKt.throwOnFailure(obj);
                    return Unit.INSTANCE;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            CoroutineContext io = Dispatchers.getIO();
            this.label = 2;
            return BuildersKt.withContext(io, new AsyncTaskEntry(null), this) == coroutineSuspended
                ? coroutineSuspended
                : Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public static final class AsyncTaskEntry extends SuspendLambda implements Function2<Object, Object, Object> {
            public int label;

            public AsyncTaskEntry(Continuation continuation) {
                super(2, continuation);
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                if (this.label != 0) {
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                ResultKt.throwOnFailure(obj);
                ProxyStore.INSTANCE.updateStateSecondary();
                return Unit.INSTANCE;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                return new AsyncTaskEntry(continuation);
            }

            public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
                return ((AsyncTaskEntry) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final ProxyEntry clientClass;
        public final ProxyEntryState primaryClientClass;
        public final ProxyListViewModel this$0;

        public PrimaryAsyncTask(
            ProxyEntry clientClass2,
            ProxyEntryState primaryClientClass2,
            ProxyListViewModel this0,
            Continuation continuation
        ) {
            super(2, continuation);
            this.clientClass = clientClass2;
            this.primaryClientClass = primaryClientClass2;
            this.this$0 = this0;
        }

        @Override
        @SuppressWarnings("unchecked")
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object item;
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    this.label = 1;
                    item = ProxyStore.INSTANCE.executeAsync(this.clientClass, this);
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

            ProxyStore.ProxyTestResult result = (ProxyStore.ProxyTestResult) item;
            if (!Objects.equals(this.primaryClientClass.getStatus(), this.clientClass)) {
                return Unit.INSTANCE;
            }
            ProxyProbeState nextState = result.isSuccess()
                ? new ProxyProbeState.Reachable(result.getPing())
                : new ProxyProbeState.Unreachable(ProxyManagerPanel.resolveTextSecondary(result.getMessage()));
            this.this$0.getObservableMap().put(Integer.valueOf(this.primaryClientClass.getIndex()), nextState);
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new PrimaryAsyncTask(this.clientClass, this.primaryClientClass, this.this$0, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((PrimaryAsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
