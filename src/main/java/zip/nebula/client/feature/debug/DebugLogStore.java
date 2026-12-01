package zip.nebula.client.feature.debug;

import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class DebugLogStore {
   public static final DebugLogStore INSTANCE = new DebugLogStore();
   public static final Object payload = new Object();
   public static final AtomicLong epochCounter = new AtomicLong();
   public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
   public static final DateTimeFormatter PRIMARY_DATE_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
   public static boolean enabled;
   public static BufferedWriter logWriter;
   public static boolean primaryEnabled;
   public static final ArrayDeque pendingQueue = new ArrayDeque();
   public static final SnapshotStateList observableList = SnapshotStateKt.mutableStateListOf();
   public static Function2 composableContent;
   public static long timestamp;
   public static long primaryTimestamp;
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) DebugLogStore::formatDebug));

   public final void applyText(String str) {
      this.resetDebug(null, str);
   }

   public final File getDebugLogs() {
      return FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "debug_logs");
   }

   public final File getTargetFile() {
      Lazy lazy = lazyValue;
      return (File)lazy.getValue();
   }

   public static final File formatDebug() {
      return FilesKt.resolve(INSTANCE.getDebugLogs(), "debug-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")) + ".log");
   }

   public static final CharSequence resolveCharSequence(Pair pair) {
      return (CharSequence)pair.getSecond();
   }

   public final void setComposableContent(Function2 block) {
      composableContent = block;
   }

   public static final void processTarget(DebugLogEntry debugLogEntry) {
      long nowNanos = System.nanoTime();
      int idx = observableList.size() - 2000 + 1;
      if (idx > 0) {
         for (int i = 0; i < idx; i++) {
            observableList.remove(0);
         }
      }

      observableList.add(debugLogEntry);
      timestamp = timestamp + (System.nanoTime() - nowNanos);
      int index = ((int)(primaryTimestamp++));
   }

   public final Function2 getComposableContent() {
      return composableContent;
   }

   // $VF: Extended synchronized range to monitorexit
   public final void resetDebug(String str, String str2) {
      if (composableContent != null) {
         String text = str;
         if (str == null) {
            text = "Debug";
         }

         composableContent.invoke(text, str2);
      }

      this.processTargetPrimary();
      LocalDateTime localDateTime = LocalDateTime.now();
      DebugLogEntry debugLogEntry = new DebugLogEntry(epochCounter.incrementAndGet(), localDateTime.format(PRIMARY_DATE_FORMATTER), str, str2);
      Object obj = payload;
      synchronized (obj) {
         String text2 = str;
         if (str == null) {
            text2 = "Debug";
         }

         String text3 = text2;
         String text4 = (KotlinStdlib.replaceString(str2, "\r", "\\r", false, 4)).replace("\n", "\\n");
         pendingQueue.addLast(TuplesKt.to(kotlin.time.Clock.System.INSTANCE.now(), localDateTime.format(DATE_FORMATTER) + "\t" + text3 + "\t" + text4));

         while (pendingQueue.size() > 2000) {
            pendingQueue.removeFirst();
         }

         try {
            if (logWriter != null) {
               BufferedWriter bufferedWriter = logWriter;
               bufferedWriter.write(localDateTime.format(DATE_FORMATTER) + "\t" + text3 + "\t" + text4);
               bufferedWriter.newLine();
               bufferedWriter.flush();
            } else {
               text2 = null;
            }
         } catch (Throwable throwable) {
            INSTANCE.processThrowable(throwable);
         }
      }

      NebulaRuntime.processCompletionCallbackPrimary(((Runnable) () -> DebugLogStore.processTarget(debugLogEntry)));
   }

   public final SnapshotStateList getObservableList() {
      return observableList;
   }


   private void processThrowable(Throwable ex) {
      if (!primaryEnabled) {
         primaryEnabled = true;
         NebulaClient.INSTANCE.getLOGGER().error("Failed to write debug log", ex);
      }
   }

   public final long getPrimaryTimestamp() {
      return primaryTimestamp;
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public final void processTarget() {
      Object obj = payload;
      synchronized (obj){} // $VF: monitorenter 

      try {
         if (logWriter != null) {
            BufferedWriter bufferedWriter = logWriter;

            try {
               bufferedWriter.flush();
               bufferedWriter.close();
            } catch (Throwable throwable) {
               INSTANCE.processThrowable(throwable);
            } finally {
               logWriter = null;
            }
         } else {
         }
      } finally {
         // $VF: monitorexit
      }
   }

   public final long getTimestamp() {
      return timestamp;
   }

   public final int getCount() {
      File[] files = this.getDebugLogs().listFiles();
      int idx;
      if (files != null) {
         File[] files2 = files;
         int index = 0;
         int index2 = 0;

         for (int i = files2.length; index2 < i; index2++) {
            File file = files2[index2];
            if (file.isFile()
               && Instant.Companion
                     .fromEpochMilliseconds(file.lastModified())
                     .compareTo(KotlinReflectBridge.Instant_minus_LRDsOJo(kotlin.time.Clock.System.INSTANCE.now(), DurationKt.toDuration(10, DurationUnit.DAYS)))
                  < 0
               && file.delete()) {
               index++;
            }
         }

         idx = index;
      } else {
         idx = 0;
      }

      return idx;
   }


   public static final boolean isLastUpdateInstant(Instant instant, Pair pair) {
      return ((Instant)pair.getFirst()).compareTo(instant) >= 0;
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public final void processTargetPrimary() {
      Object obj = payload;
      synchronized (obj){} // $VF: monitorenter 

      try {
         if (enabled) {
            return;
         }

         enabled = true;
         if (NebulaClient.INSTANCE.isDevUser()) {
            try {
               INSTANCE.getDebugLogs().mkdirs();
               INSTANCE.getCount();
               File targetFile = INSTANCE.getTargetFile();
               Charset UTF_8 = Charsets.UTF_8;
               short mask = 8192;
               Writer outputStreamWriter = new OutputStreamWriter(new FileOutputStream(targetFile), UTF_8);
               BufferedWriter bufferedWriter = outputStreamWriter instanceof BufferedWriter ? (BufferedWriter)outputStreamWriter : new BufferedWriter(outputStreamWriter, mask);
               String version = NebulaClient.INSTANCE.getVERSION();
               String str = StringsKt.take(NebulaClient.INSTANCE.getCOMMIT_HASH(), 7);
               String branch = NebulaClient.INSTANCE.getBRANCH();
               String text = version;
               bufferedWriter.write("# NebulaClient " + text + " (" + branch + "@" + str + ") debug log");
               bufferedWriter.newLine();
               bufferedWriter.flush();
               logWriter = bufferedWriter;
               ShutdownHookManager.INSTANCE.registerShutdownHook(new DebugLogStore.CoroutineTask(null));
            } catch (Throwable throwable) {
               logWriter = null;
               INSTANCE.processThrowable(throwable);
            }

            return;
         }
      } finally {
         // $VF: monitorexit
      }
   }

   static {
   }

   // $VF: Extended synchronized range to monitorexit
   public final String resolveText(long longVal) {
      Object obj = payload;
      synchronized (obj) {
         Instant instant = KotlinReflectBridge.Instant_minus_LRDsOJo(kotlin.time.Clock.System.INSTANCE.now(), longVal);
         return KotlinReflectBridge.SequencesKt_joinToString$default(
            SequencesKt.filter(CollectionsKt.asSequence(pendingQueue), ((kotlin.jvm.functions.Function1) pair -> DebugLogStore.isLastUpdateInstant(instant, (kotlin.Pair) pair))),
            "\n",
            null,
            null,
            0,
            null,
            ((kotlin.jvm.functions.Function1) pair -> DebugLogStore.resolveCharSequence((kotlin.Pair) pair)),
            30,
            null
         );
      }
   }

   public static final class CoroutineTask extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      public CoroutineTask(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               DebugLogStore.INSTANCE.processTarget();
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new DebugLogStore.CoroutineTask(continuation);
      }

      public final Object invokeSuspendBody(Continuation continuation) {
         return ((DebugLogStore.CoroutineTask)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeSuspendBody((Continuation)obj);
      }
   }
}
