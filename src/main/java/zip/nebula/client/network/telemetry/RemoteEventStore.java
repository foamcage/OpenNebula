package zip.nebula.client.network.telemetry;

import dev.obliqa.ObliqaBootstrapGuard;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.config.RemoteEventsConfig;
public final class RemoteEventStore {
   public static final RemoteEventStore INSTANCE = new RemoteEventStore();
   public static final File CONFIG_FILE = FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "remote-events.json");
   public static final Object STATE_LOCK = new Object();
   public static RemoteEventsConfig config = new RemoteEventsConfig(0, null, 3, null);

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf8ae50} ({@code Java_zip_nebula_client_IIIllIlllIIIlllIIllllIIIIIIlllllIIllIIlIllIlIlIlIllIIlIIIllIllIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIllIlllIIIlllIIllllIIIIIIlllllIIllIIlIllIlIlIlIllIIlIIIllIllIl}
    * @jniSymbol {@code lIlIlIllIllllllIllIllIlIlIlIIIllIllIlIllIllIIlllllIllIIlIIIlIIll}
    */
   public final native void saveConfig();

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public final void removeRule(String str) {
      Object obj = STATE_LOCK;
      synchronized (obj){} // $VF: monitorenter 

      try {
         RemoteEventsConfig remoteEventsConfig = config;
         List bindings = config.getBindings();
         byte sizeDp = 0;
         RemoteEventsConfig remoteEventsConfig2 = remoteEventsConfig;
         Iterable iterable = bindings;
         Collection list = new ArrayList();

         for (Object item : iterable) {
            EventBinding eventBinding = (EventBinding)item;
            if (!Objects.equals(eventBinding.getId(), str)) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         config = RemoteEventsConfig.copyWithDefaults(remoteEventsConfig2, sizeDp, list2, 1, null);
      } finally {
         // $VF: monitorexit
      }

      this.saveConfig();
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf8ae50} ({@code Java_zip_nebula_client_IIIllIlllIIIlllIIllllIIIIIIlllllIIllIIlIllIlIlIlIllIIlIIIllIllIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIllIlllIIIlllIIllllIIIIIIlllllIIllIIlIllIlIlIlIllIIlIIIllIllIl}
    * @jniSymbol {@code IlIlIlllIIlIllllllllIIIIlIIIllIIIlIIlllllIlIlIIlIIllIIlIIlIIIlII}
    */
   public final native void loadConfig();

   // $VF: Extended synchronized range to monitorexit
   public final List getRules() {
      Object obj = STATE_LOCK;
      synchronized (obj) {
         return config.getBindings();
      }
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public final EventBinding findRule(String str) {
      Object obj = STATE_LOCK;
      synchronized (obj){} // $VF: monitorenter 

      EventBinding eventBinding;
      try {
         Iterable bindings = config.getBindings();
         Iterator it = bindings.iterator();

         Object item;
         item = null;
         while (it.hasNext()) {
               Object item2 = it.next();
               EventBinding eventBinding2 = (EventBinding)item2;
               if (!Objects.equals(eventBinding2.getId(), str)) {
                  continue;
               }

               item = item2;
               break;
            }

         eventBinding = (EventBinding)item;
      } finally {
         // $VF: monitorexit
      }

      return eventBinding;
   }

   // $VF: Extended synchronized range to monitorexit
   public final void upsertRule(EventBinding eventBinding) {
      Object obj = STATE_LOCK;
      synchronized (obj) {
         RemoteEventsConfig remoteEventsConfig = config;
         List bindings = config.getBindings();
         byte sizeDp = 0;
         RemoteEventsConfig remoteEventsConfig2 = remoteEventsConfig;
         Iterable iterable = bindings;
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            Iterator it = iterable.iterator();

            matched = false;
            while (it.hasNext()) {

               Object item2 = it.next();
               EventBinding eventBinding2 = (EventBinding)item2;
               if (Objects.equals(eventBinding2.getId(), eventBinding.getId())) {
                  matched = true;
                  break;
               }
            }
         }

         List list;
         if (!matched) {
            list = CollectionsKt.plus(bindings, eventBinding);
         } else {
            iterable = bindings;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               EventBinding eventBinding3 = (EventBinding)item;
               list2.add(Objects.equals(eventBinding3.getId(), eventBinding.getId()) ? eventBinding : eventBinding3);
            }

            list = (List)list2;
         }

         List list3 = list;
         config = RemoteEventsConfig.copyWithDefaults(remoteEventsConfig2, sizeDp, list3, 1, null);
      }

      this.saveConfig();
   }

   // $VF: Extended synchronized range to monitorexit
   public final void updateRule(String str, Function1 callback) {
      Object obj = STATE_LOCK;
      synchronized (obj) {
         RemoteEventsConfig remoteEventsConfig = config;
         List bindings = config.getBindings();
         byte sizeDp = 0;
         RemoteEventsConfig remoteEventsConfig2 = remoteEventsConfig;
         Iterable iterable = bindings;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            EventBinding eventBinding = (EventBinding)item;
            list.add(Objects.equals(eventBinding.getId(), str) ? (EventBinding)callback.invoke(eventBinding) : eventBinding);
         }

         List list2 = (List)list;
         config = RemoteEventsConfig.copyWithDefaults(remoteEventsConfig2, sizeDp, list2, 1, null);
      }

      this.saveConfig();
   }

   public final void setRuleEnabled(String str, boolean flag) {
      this.updateRule(str, ((kotlin.jvm.functions.Function1) eventBinding -> RemoteEventStore.applyEnabledFlag(flag, (EventBinding) eventBinding)));
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf8ae50} ({@code Java_zip_nebula_client_IIIllIlllIIIlllIIllllIIIIIIlllllIIllIIlIllIlIlIlIllIIlIIIllIllIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIllIlllIIIlllIIllllIIIIIIlllllIIllIIlIllIlIlIlIllIIlIIIllIllIl}
    * @jniSymbol {@code lIlllllllIIIlIIllIIIlllIIlIlllIlllllIIIIIlllllIllIlIIlIIIIllllII}
    */
   public final native void reloadConfig();

   public static final EventBinding applyEnabledFlag(boolean flag, EventBinding eventBinding) {
      return EventBinding.copyWithDefaults(eventBinding, null, flag, null, null, null, 29, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   // $VF: Extended synchronized range to monitorexit
   public final void addRule(EventBinding eventBinding) {
      Object obj = STATE_LOCK;
      synchronized (obj) {
         RemoteEventsConfig remoteEventsConfig = config;
         List bindings = config.getBindings();
         byte sizeDp = 0;
         RemoteEventsConfig remoteEventsConfig2 = remoteEventsConfig;
         List list = CollectionsKt.plus(bindings, eventBinding);
         config = RemoteEventsConfig.copyWithDefaults(remoteEventsConfig2, sizeDp, list, 1, null);
      }

      this.saveConfig();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf8ae50}
    * JNI Export: {@code Java_zip_nebula_client_IIIllIlllIIIlllIIllllIIIIIIlllllIIllIIlIllIlIlIlIllIIlIIIllIllIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIIllIlllIIIlllIIllllIIIIIIlllllIIllIIlIllIlIlIlIllIIlIIIllIllIl}
    */
   private static native void $obliqa();

   public static final class SaveConfigTask extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               RemoteEventStore.INSTANCE.saveConfig();
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object invokeSuspendTask(Continuation continuation) {
         return ((RemoteEventStore.SaveConfigTask)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeSuspendTask((Continuation)obj);
      }

      public SaveConfigTask(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new RemoteEventStore.SaveConfigTask(continuation);
      }
   }
}
