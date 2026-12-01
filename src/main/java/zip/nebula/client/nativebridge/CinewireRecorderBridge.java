package zip.nebula.client.nativebridge;

import java.io.File;
import java.nio.file.Path;
import java.util.Objects;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.io.FilesKt;
import zip.nebula.client.identity.IdentityService;
public final class CinewireRecorderBridge {
   public static final CinewireRecorderBridge INSTANCE = new CinewireRecorderBridge();
   public static volatile boolean enabled;
   public static String label;

   public static String getLabel() {
      return label;
   }

   private final Object computeNativeContinuation(Continuation continuation) {
      return null;
   }

   public final boolean checkNativeCount(int idx, int index) {
      return false;
   }

   public static final Object executeAsync(CinewireRecorderBridge cinewireRecorderBridge, Continuation continuation) {
      return cinewireRecorderBridge.computeNativeContinuation(continuation);
   }

   public final String computeNativeLabel(String str) {
      return "";
   }

   public static void setLabel(String str) {
      label = str;
   }

   public final void runNativeAction() {
   }

   private final void executeNativePath(Path path, Path path2, String str) {
   }

   public final void applyTimestamp(long longVal) {
   }

   public final boolean isEnabled() {
      if (!enabled) {
         IdentityService.INSTANCE.awaitBootstrapComplete();
      }

      return enabled;
   }

   private static final boolean matchesLabel(String str, String str2, File file) {
      return file.isFile() && Objects.equals(FilesKt.getExtension(file), str) && !Objects.equals(file.getName(), str2);
   }

   static {
      setLabel("xb34z");
   }

public final Object computeNativeContinuationPrimary(Continuation continuation) {
   return null;
}

   public final void executeNativeLabel(String str) {
   }

   public static final class AsyncTask extends ContinuationImpl {
      public Object coroutineSlot;
      public Object coroutineSlotPrimary;
      public Object coroutineSlotSecondary;
      public Object coroutineSlotFallback;
      public Object coroutineSlotExtra;
      public Object coroutineSlotAux;
      public Object coroutineSlotNext;
      public Object result;
      public final CinewireRecorderBridge this$0;
      public int coroutineLabel;

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.coroutineLabel |= Integer.MIN_VALUE;
         return CinewireRecorderBridge.executeAsync(this.this$0, this);
      }

      public AsyncTask(CinewireRecorderBridge this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }
   }

   public static final class AsyncTaskPrimary extends ContinuationImpl {
      public Object result;
      public final CinewireRecorderBridge this$0;
      public int coroutineLabel;

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.coroutineLabel |= Integer.MIN_VALUE;
         return this.this$0.computeNativeContinuationPrimary(this);
      }

      public AsyncTaskPrimary(CinewireRecorderBridge this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }
   }
}
