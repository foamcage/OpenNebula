package zip.nebula.client.network.proxy;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import java.util.Iterator;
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
import zip.nebula.client.ui.screen.settings.ProxyManagerPanel;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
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

   public ProxyListViewModel(CoroutineScope coroutineScope2) {
      this.coroutineScope = coroutineScope2;
      SnapshotStateList snapshotStateList = SnapshotStateKt.mutableStateListOf();
      SnapshotStateList snapshotStateList2 = snapshotStateList;
      Iterable entries = ProxyStore.INSTANCE.getEntries();

      for (Object item : entries) {
         ProxyEntry proxyEntry = (ProxyEntry)item;
         int idx = this.count++;
         snapshotStateList2.add(new ProxyEntryState(idx, proxyEntry));
      }

      this.observableList = snapshotStateList;
      this.uiState = ComposeStateUtils.mutableStateOf(ProxyStore.INSTANCE.isENABLED());
      this.primaryUiState = ComposeStateUtils.mutableStateOf(ProxyStore.INSTANCE.getCount());
      ProxyEntryState orNull = (ProxyEntryState)CollectionsKt.getOrNull(this.observableList, ProxyStore.INSTANCE.getCount());
      Integer intVal;
      if (orNull != null) {
         intVal = orNull.getIndex();
      } else {
         orNull = (ProxyEntryState)CollectionsKt.firstOrNull(this.observableList);
         intVal = orNull != null ? orNull.getIndex() : null;
      }

      this.secondaryUiState = ComposeStateUtils.mutableStateOf(intVal);
      this.observableMap = SnapshotStateKt.mutableStateMapOf();
      this.lookupMap = new LinkedHashMap();
   }

   public final SnapshotStateList getObservableList() {
      return this.observableList;
   }

   public final boolean isState() {
      androidx.compose.runtime.State uiState2 = this.uiState;
      return (Boolean)uiState2.getValue();
   }

   private void processEnabled(boolean flag) {
      MutableState uiState2 = this.uiState;
      Boolean boolVal = flag;
      uiState2.setValue(boolVal);
   }

   private int resolveCount() {
      androidx.compose.runtime.State primaryUiState2 = this.primaryUiState;
      return ((Number)primaryUiState2.getValue()).intValue();
   }

   private void processCount(int idx) {
      MutableState primaryUiState2 = this.primaryUiState;
      Integer intVal = idx;
      primaryUiState2.setValue(intVal);
   }

   public final Integer getIndex() {
      androidx.compose.runtime.State secondaryUiState2 = this.secondaryUiState;
      return (Integer)secondaryUiState2.getValue();
   }

   public final void updateIndex(Integer intVal) {
      MutableState secondaryUiState2 = this.secondaryUiState;
      secondaryUiState2.setValue(intVal);
   }

   public final SnapshotStateMap getObservableMap() {
      return this.observableMap;
   }

   public final ProxyEntryState getState() {
      Iterable observableList2 = this.observableList;
      Iterator it = observableList2.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         ProxyEntryState proxyEntryState = (ProxyEntryState)item;
         int index = proxyEntryState.getIndex();
         Integer index2 = this.getIndex();
         if (index2 != null && index == index2) {
            obj = item;
            break;
         }
      }

      return (ProxyEntryState)obj;
   }

   public final ProxyEntryState getStatePrimary() {
      return this.isState() ? (ProxyEntryState)CollectionsKt.getOrNull(this.observableList, this.resolveCount()) : null;
   }

   public final ProxyProbeState getState(ProxyEntryState proxyEntryState) {
      ProxyProbeState proxyProbeState = (ProxyProbeState)this.observableMap.get(proxyEntryState.getIndex());
      if (proxyProbeState == null) {
         proxyProbeState = ProxyProbeState.Unknown.INSTANCE;
      }

      return proxyProbeState;
   }

   public final void processProxy() {
      ProxyEntry proxyEntry = new ProxyEntry("Proxy " + (this.observableList.size() + 1), "127.0.0.1", 1080);
      ProxyStore.INSTANCE.applyProxyEntry(proxyEntry);
      int idx = this.count++;
      ProxyEntryState proxyEntryState = new ProxyEntryState(idx, proxyEntry);
      this.observableList.add(proxyEntryState);
      this.updateIndex(proxyEntryState.getIndex());
   }

   public final void processTarget(ProxyEntryState proxyEntryState, ProxyEntry proxyEntry) {
      int idx = this.observableList.indexOf(proxyEntryState);
      if (idx >= 0) {
         boolean flag = !Objects.equals(
            ProxyEntry.copyWithDefaults(proxyEntry, proxyEntryState.getStatus().getName(), null, 0, null, null, null, 62, null), proxyEntryState.getStatus()
         );
         proxyEntryState.setStatus(proxyEntry);
         ProxyStore.INSTANCE.applyCount(idx, proxyEntry, false);
         if (flag) {
            Job job = (Job)this.lookupMap.remove(proxyEntryState.getIndex());
            if (job != null) {
               KotlinStdlib.cancelJob(job, null, 1);
            }

            this.observableMap.remove(proxyEntryState.getIndex());
         }

         this.stopTarget();
      }
   }

   public final void applyTarget(ProxyEntryState proxyEntryState) {
      int idx = this.observableList.indexOf(proxyEntryState);
      if (idx >= 0) {
         ProxyStore.INSTANCE.applyCount(idx);
         this.observableList.remove(idx);
         Job job = (Job)this.lookupMap.remove(proxyEntryState.getIndex());
         if (job != null) {
            KotlinStdlib.cancelJob(job, null, 1);
         }

         this.observableMap.remove(proxyEntryState.getIndex());
         this.processCount(ProxyStore.INSTANCE.getCount());
         ProxyEntryState orNull = (ProxyEntryState)CollectionsKt.getOrNull(
            this.observableList, RangesKt.coerceAtMost(idx, CollectionsKt.getLastIndex(this.observableList))
         );
         this.updateIndex(orNull != null ? orNull.getIndex() : null);
      }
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

   public final void removeTarget(ProxyEntryState proxyEntryState) {
      Job job = (Job)this.lookupMap.remove(proxyEntryState.getIndex());
      if (job != null) {
         KotlinStdlib.cancelJob(job, null, 1);
      }

      this.observableMap.put(proxyEntryState.getIndex(), ProxyProbeState.Testing.INSTANCE);
      ProxyEntry status = proxyEntryState.getStatus();
      this.lookupMap
         .put(proxyEntryState.getIndex(), CoroutineUtils.launch(this.coroutineScope, new ProxyListViewModel.PrimaryAsyncTask(status, proxyEntryState, this, null)));
   }

   public final void processTarget() {
      Iterable observableList2 = this.observableList;

      for (Object item : observableList2) {
         ProxyEntryState proxyEntryState = (ProxyEntryState)item;
         this.removeTarget(proxyEntryState);
      }
   }

   private void stopTarget() {
      if (this.activeJob != null) {
         KotlinStdlib.cancelJob(this.activeJob, null, 1);
      }

      this.activeJob = CoroutineUtils.launch(this.coroutineScope, new ProxyListViewModel.AsyncTask(null));
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;

      public AsyncTask(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long timeout_duration = ProxyManagerPanel.getTIMEOUT_DURATION();
               Continuation continuation = this;
               this.label = 1;
               if (KotlinStdlib.delayDuration(timeout_duration, continuation) == coroutineSuspended) {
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
         Function2 asyncTaskEntry = new ProxyListViewModel.AsyncTask.AsyncTaskEntry(null);
         Continuation continuation2 = this;
         this.label = 2;
         return BuildersKt.withContext(io, asyncTaskEntry, continuation2) == coroutineSuspended ? coroutineSuspended : Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new ProxyListViewModel.AsyncTask(continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((ProxyListViewModel.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }

      public static final class AsyncTaskEntry extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;

         public AsyncTaskEntry(Continuation continuation) {
            super(2, continuation);
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  ProxyStore.INSTANCE.updateStateSecondary();
                  return Unit.INSTANCE;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new ProxyListViewModel.AsyncTask.AsyncTaskEntry(continuation);
         }

         public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((ProxyListViewModel.AsyncTask.AsyncTaskEntry)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }

   public static final class PrimaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final ProxyEntry clientClass;
      public final ProxyEntryState primaryClientClass;
      public final ProxyListViewModel this$0;

      public PrimaryAsyncTask(ProxyEntry clientClass2, ProxyEntryState primaryClientClass2, ProxyListViewModel this0, Continuation continuation) {
         super(2, continuation);
         this.clientClass = clientClass2;
         this.primaryClientClass = primaryClientClass2;
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object item;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               item = ProxyStore.INSTANCE;
               ProxyEntry clientClass2 = this.clientClass;
               Continuation continuation = this;
               this.label = 1;
               item = (ProxyStore)((ProxyStore)(item)).executeAsync(clientClass2, continuation);
               if (item == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               item = (ProxyStore)obj;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         ProxyStore.ProxyTestResult proxyTestResult = (ProxyStore.ProxyTestResult)item;
         if (!Objects.equals(this.primaryClientClass.getStatus(), this.clientClass)) {
            return Unit.INSTANCE;
         } else {
            this.this$0
               .getObservableMap()
               .put(
                  Integer.valueOf(this.primaryClientClass.getIndex()),
                  proxyTestResult.isSuccess()
                     ? new ProxyProbeState.Reachable(proxyTestResult.getPing())
                     : new ProxyProbeState.Unreachable(ProxyManagerPanel.resolveTextSecondary(proxyTestResult.getMessage()))
               );
            return Unit.INSTANCE;
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new ProxyListViewModel.PrimaryAsyncTask(this.clientClass, this.primaryClientClass, this.this$0, continuation);
      }

      public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
         return ((ProxyListViewModel.PrimaryAsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeSuspendBody((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
