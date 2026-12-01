package zip.nebula.client.bootstrap;

import com.mojang.blaze3d.systems.RenderSystem;
import io.netty.util.internal.shaded.org.jctools.queues.SpscLinkedQueue;
import java.io.File;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
import java.util.concurrent.locks.ReentrantLock;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function2;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCursorEnterCallbackI;
import org.lwjgl.glfw.GLFWCursorPosCallbackI;
import org.lwjgl.glfw.GLFWFramebufferSizeCallbackI;
import org.lwjgl.glfw.GLFWMonitorCallbackI;
import org.lwjgl.glfw.GLFWWindowCloseCallbackI;
import org.lwjgl.glfw.GLFWWindowFocusCallbackI;
import org.lwjgl.glfw.GLFWWindowIconifyCallbackI;
import org.lwjgl.glfw.GLFWWindowPosCallbackI;
import org.lwjgl.glfw.GLFWWindowSizeCallbackI;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.mixins.accessor.RenderSystemAccessor;
import zip.nebula.client.ui.render.gpu.GlfwWindowStateTracker;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.restoration.OfflineComposePlatform;
import zip.nebula.restoration.OfflineIdentity;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ClientBootstrap {
   public static final ClientBootstrap INSTANCE = new ClientBootstrap();
   public static final SpscLinkedQueue spscLinkedQueue = new SpscLinkedQueue();
   public static final LinkedBlockingQueue linkedBlockingQueue = new LinkedBlockingQueue();
   public static final AtomicReference atomicReference = new AtomicReference();
   public static final AtomicIntegerArray atomicIntegerArray = new AtomicIntegerArray(349);
   public static final AtomicIntegerArray atomicIntegerArrayPrimary = new AtomicIntegerArray(8);
   public static final AtomicInteger atomicCounter = new AtomicInteger(1);
   public static final AtomicInteger atomicCounterPrimary = new AtomicInteger(0);
   public static final AtomicInteger atomicCounterSecondary = new AtomicInteger(212993);
   public static final Object payload = new Object();
   public static boolean ENABLED;
   public static volatile CompletableFuture completableFuture;
   public static volatile CompletableFuture completableFuturePrimary;
   public static volatile CompletableFuture completableFutureSecondary;
   public static volatile CompletableFuture completableFutureFallback;
   public static volatile boolean ENABLED_PRIMARY;
   public static volatile boolean ENABLED_SECONDARY;
   public static volatile Thread thread;
   public static volatile Thread renderthread;
   public static volatile boolean enabled;

   @JvmStatic
   public static final boolean isReady() {
      return isReadyNext();
   }

   @JvmStatic
   public static final boolean isReadyPrimary() {
      return isReadySecondary();
   }

   @JvmStatic
   public static final boolean isReadySecondary() {
      return ENABLED_SECONDARY && Objects.equals(Thread.currentThread(), renderthread);
   }

   @JvmStatic
   public static final boolean isReadyFallback() {
      if (isReadyAlt() && ENABLED) {
         GLFW.glfwWaitEventsTimeout(0.1);
         return true;
      } else {
         return false;
      }
   }

   @JvmStatic
   public static final void processEnabled(boolean flag) {
      if (ENABLED_SECONDARY) {
         atomicCounter.set(flag ? 1 : 0);
      }
   }

   @JvmStatic
   public static final boolean matchesCount(int idx) {
      return isReadyNext() && idx == 208897;
   }

   @JvmStatic
   public static final void processEnabledPrimary(boolean flag) {
      if (ENABLED_SECONDARY) {
         atomicCounterPrimary.set(flag ? 1 : 0);
      }
   }

   @JvmStatic
   public static final void processGLFWWindowCloseCallbackI(GLFWWindowCloseCallbackI glfwWindowCloseCallbackI, long longVal) {
      if (!ENABLED_SECONDARY) {
         glfwWindowCloseCallbackI.invoke(longVal);
      } else {
         INSTANCE.applyContract(new ClientBootstrap.GLFWWindowCloseCallbackIHolder(glfwWindowCloseCallbackI, longVal));
      }
   }

   @JvmStatic
   public static final boolean isReadyExtra() {
      return INSTANCE.resolveNebula().exists();
   }

   @JvmStatic
   public static final void processEnabledSecondary(boolean flag) {
      File file = INSTANCE.resolveNebula();
      if (flag) {
         file.getParentFile().mkdirs();
         KotlinStdlib.writeText(file, "enabled\n", null, 2);
      } else if (file.exists() && !file.delete()) {
         NebulaClient.INSTANCE.getLOGGER().warn("Failed to delete async window events marker: {}", file.getAbsolutePath());
      }
   }

   @JvmStatic
   public static final boolean matchesCountPrimary(int idx) {
      return isReadyNext() && (idx == 131073 || idx == 131074);
   }

   @JvmStatic
   public static final void processCount(int idx, int index) {
      if (ENABLED_SECONDARY && idx == 208897) {
         atomicCounterSecondary.set(index);
      }
   }

   @JvmStatic
   public static final void updateState() {
      if (!ENABLED_PRIMARY) {
         ENABLED_PRIMARY = true;
         ENABLED_SECONDARY = isReadyAux() && isReadyExtra();
         if (ENABLED_SECONDARY) {
            NebulaClient.INSTANCE.getLOGGER().info("Async window events enabled for this launch");
         }
      }
   }

   @JvmStatic
   public static final void processCountPrimary(int idx, int index) {
      if (ENABLED_SECONDARY && ((0 <= idx) && (idx < 349))) {
         atomicIntegerArray.set(idx, index == 0 ? 0 : 1);
      }
   }

   @JvmStatic
   public static final boolean isENABLED_SECONDARY() {
      return ENABLED_SECONDARY;
   }

   @JvmStatic
   public static final int transformCount(int idx) {
      return switch (idx) {
         case 131073 -> atomicCounter.get();
         case 131074 -> atomicCounterPrimary.get();
         default -> 0;
      };
   }

   @JvmStatic
   public static final boolean isReadyAux() {

      Object obj;
      try {
         obj = KotlinResultUtils.of(System.getProperty("os.name").toLowerCase(Locale.ROOT));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      String str = "";
      String text = (String)(KotlinResultUtils.isFailure(obj) ? str : obj);
      return text.startsWith("win")
         || text.startsWith("mac")
         || text.contains("nux");
   }

   @JvmStatic
   public static final int transformCountPrimary(int idx) {
      return idx == 208897 ? atomicCounterSecondary.get() : 0;
   }

   private void applyContract(ClientBootstrap.Contract contract) {
      if (isReadyAlt()) {
         spscLinkedQueue.offer(contract);
      } else {
         if (!isReadySecondary()) {
            String str;
            String text;
            label31: {
               str = Thread.currentThread().getName();
               if (thread != null) {
                  text = thread.getName();
                  if (text != null) {
                     break label31;
                  }
               }

               text = "GLFW Event Thread";
            }

            String text2;
            label26: {
               if (renderthread != null) {
                  text2 = renderthread.getName();
                  if (text2 != null) {
                     break label26;
                  }
               }

               text2 = "Render thread";
            }

            String text3 = text2;
            String text4 = text;
            String text5 = str;
            String text6 = "Async window event dispatched from " + text5 + "; expected " + text4 + " or " + text3;
            throw new IllegalStateException(text6.toString());
         }

         contract.runBootstrapTask();
      }
   }

   @JvmStatic
   public static final void processGLFWMonitorCallbackI(GLFWMonitorCallbackI glfwMonitorCallbackI, long longVal, int idx) {
      if (!ENABLED_SECONDARY) {
         glfwMonitorCallbackI.invoke(longVal, idx);
      } else {
         INSTANCE.applyContract(new ClientBootstrap.GLFWMonitorCallbackIHolder(glfwMonitorCallbackI, longVal, idx));
      }
   }

   @JvmStatic
   public static final void processGLFWFramebufferSizeCallbackI(GLFWFramebufferSizeCallbackI glfwFramebufferSizeCallbackI, long longVal, int idx, int index) {
      if (!ENABLED_SECONDARY) {
         glfwFramebufferSizeCallbackI.invoke(longVal, idx, index);
      } else {
         ClientBootstrap.HolderFallback.INSTANCE.submitBootstrapPayload(new ClientBootstrap.FramebufferSizeSnapshot(glfwFramebufferSizeCallbackI, longVal, idx, index));
      }
   }

   @JvmStatic
   public static final void processGLFWWindowPosCallbackI(GLFWWindowPosCallbackI glfwWindowPosCallbackI, long longVal, int idx, int index) {
      if (!ENABLED_SECONDARY) {
         glfwWindowPosCallbackI.invoke(longVal, idx, index);
      } else {
         ClientBootstrap.HolderSecondary.INSTANCE.submitBootstrapPayload(new ClientBootstrap.WindowPosSnapshot(glfwWindowPosCallbackI, longVal, idx, index));
      }
   }

   @JvmStatic
   public static final void processGLFWWindowSizeCallbackI(GLFWWindowSizeCallbackI glfwWindowSizeCallbackI, long longVal, int idx, int index) {
      if (!ENABLED_SECONDARY) {
         glfwWindowSizeCallbackI.invoke(longVal, idx, index);
      } else {
         ClientBootstrap.HolderPrimary.INSTANCE.submitBootstrapPayload(new ClientBootstrap.WindowSizeSnapshot(glfwWindowSizeCallbackI, longVal, idx, index));
      }
   }

   @JvmStatic
   public static final boolean isReadyNext() {
      return ENABLED_SECONDARY && thread != null && !isReadyAlt();
   }

   @JvmStatic
   public static final void processCountSecondary(int idx, int index) {
      if (ENABLED_SECONDARY && ((0 <= idx) && (idx < 8))) {
         atomicIntegerArrayPrimary.set(idx, index == 0 ? 0 : 1);
      }
   }

   @JvmStatic
   public static final int transformCountSecondary(int idx) {
      return (!(0 <= idx) || (idx >= 349)) ? 0 : atomicIntegerArray.get(idx);
   }

   @JvmStatic
   public static final boolean isReadyAlt() {
      return ENABLED_SECONDARY && Objects.equals(Thread.currentThread(), thread);
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @JvmStatic
   public static final void updateStatePrimary() {
      Object obj = payload;
      synchronized (obj){} // $VF: monitorenter 

      try {
         if (ENABLED_SECONDARY) {
            enabled = true;
         }

      } finally {
         // $VF: monitorexit
      }
   }

   // $VF: Extended synchronized range to monitorexit
   @JvmStatic
   public static final void updateStateSecondary() {
      Object obj = payload;
      synchronized (obj) {
         enabled = false;
      }

      GlfwWindowStateTracker.INSTANCE.clearAllWindows();
   }

   @JvmStatic
   public static final void processGLFWCursorEnterCallbackI(GLFWCursorEnterCallbackI glfwCursorEnterCallbackI, long longVal, boolean flag) {
      if (!ENABLED_SECONDARY) {
         glfwCursorEnterCallbackI.invoke(longVal, flag);
      } else {
         INSTANCE.applyContract(new ClientBootstrap.GLFWCursorEnterCallbackIHolder(glfwCursorEnterCallbackI, longVal, flag));
      }
   }

   @JvmStatic
   public static final int transformCountFallback(int idx) {
      return (!(0 <= idx) || (idx >= 8)) ? 0 : atomicIntegerArrayPrimary.get(idx);
   }

   public static final void processClientBootstrap(ClientBootstrap clientBootstrap, ClientBootstrap.Contract contract) {
      clientBootstrap.applyContract(contract);
   }

   @JvmStatic
   public static final boolean isReadyActive() {
      return isReadyNext();
   }

   @JvmStatic
   public static final void processTask(Runnable task) {
      if (!ENABLED_SECONDARY) {
         task.run();
      } else {
         INSTANCE.applyContract(new ClientBootstrap.TaskHolderPrimary(task));
      }
   }

   private File resolveNebula() {
      return FabricLoader.getInstance().getGameDir().resolve("Nebula").resolve("async_window_events.enabled").toFile();
   }

   @JvmStatic
   public static final void processGLFWWindowFocusCallbackI(GLFWWindowFocusCallbackI glfwWindowFocusCallbackI, long longVal, boolean flag) {
      if (!ENABLED_SECONDARY) {
         glfwWindowFocusCallbackI.invoke(longVal, flag);
      } else {
         INSTANCE.applyContract(new ClientBootstrap.GLFWWindowFocusCallbackIHolder(glfwWindowFocusCallbackI, longVal, flag));
      }
   }

   @JvmStatic
   public static final void processGLFWWindowIconifyCallbackI(GLFWWindowIconifyCallbackI glfwWindowIconifyCallbackI, long longVal, boolean flag) {
      if (!ENABLED_SECONDARY) {
         glfwWindowIconifyCallbackI.invoke(longVal, flag);
      } else {
         INSTANCE.applyContract(new ClientBootstrap.GLFWWindowIconifyCallbackIHolder(glfwWindowIconifyCallbackI, longVal, flag));
      }
   }

   @JvmStatic
   public static final void processGLFWCursorPosCallbackI(GLFWCursorPosCallbackI glfwCursorPosCallbackI, long longVal, double doubleVal, double doubleVal2) {
      if (!ENABLED_SECONDARY) {
         glfwCursorPosCallbackI.invoke(longVal, doubleVal, doubleVal2);
      } else {
         ClientBootstrap.Holder.INSTANCE.submitBootstrapPayload(new ClientBootstrap.CursorPosSnapshot(glfwCursorPosCallbackI, longVal, doubleVal, doubleVal2));
      }
   }

   @JvmStatic
   public static final void processMinecraft(Minecraft mc, Runnable task) {
      try {
      if (!ENABLED_SECONDARY) {
         task.run();
      } else if (completableFutureSecondary == null) {
         throw new IllegalStateException("Async window events destroy requested before Minecraft construction".toString());
      } else {
         CompletableFuture completableFuture2 = completableFutureSecondary;
         if (completableFutureFallback == null) {
            throw new IllegalStateException("Async window events destroy completion missing".toString());
         } else {
            CompletableFuture completableFuture3 = completableFutureFallback;
            completableFuture2.complete(task);
            INSTANCE.applyMinecraft(mc, completableFuture3);
            INSTANCE.computePayloadPrimary(completableFuture3);
            if (renderthread != null) {
               renderthread.join();
            }

            Throwable ex = (Throwable)atomicReference.get();
            if (ex != null) {
               throw new RuntimeException("Async window events client thread failed", ex);
            }
         }
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   private Object computePayload(CompletableFuture completableFuture2) {
      this.applyMinecraft(null, completableFuture2);
      return this.computePayloadPrimary(completableFuture2);
   }

   public static final void processCompletableFuture(CompletableFuture completableFuture2, CompletableFuture completableFuture3, CompletableFuture completableFuture4, Thread thread2, Throwable ex) {
      atomicReference.compareAndSet(null, ex);
      completableFuture2.completeExceptionally(ex);
      completableFuture3.completeExceptionally(ex);
      completableFuture4.completeExceptionally(ex);
   }

   @JvmStatic
   public static final Object resolvePayloadForCallable(Callable callable) {
      try {
      if (ENABLED_SECONDARY && !isReadyAlt()) {
         FutureTask futureTask = new FutureTask(callable);
         linkedBlockingQueue.add(futureTask);
         INSTANCE.updateStateFallback();

         try {
            return futureTask.get();
         } catch (ExecutionException ex) {
            Throwable cause = ex.getCause();
            if (cause == null) {
               cause = ex;
            }

            throw cause;
         }
      } else {
         return callable.call();
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   private void applyMinecraft(Minecraft mc, CompletableFuture completableFuture2) {
      final kotlin.jvm.functions.Function2 captured1 = (obj, ex) -> ClientBootstrap.onPayload(obj, (java.lang.Throwable) ex);
      completableFuture2.whenComplete(((java.util.function.BiConsumer) (arg, obj2) -> ClientBootstrap.processFunction(captured1, arg, obj2)));

      while (!completableFuture2.isDone()) {
         this.updateStateExtra();
         if (completableFuture2.isDone()) {
            break;
         }

         if (linkedBlockingQueue.isEmpty()) {
            if (enabled && (mc == null || mc.isRunning())) {
               ENABLED = true;

               try {
                  RenderSystem.pollEvents();
               } finally {
                  ENABLED = false;
               }
            } else {
               LockSupport.parkNanos(100000000L);
            }
         }
      }
   }

   @JvmStatic
   public static final boolean isReadyCached() {
      return !ENABLED_SECONDARY;
   }

   @JvmStatic
   public static final void processMinecraftPrimary(Minecraft mc, Runnable task) {
      if (!ENABLED_SECONDARY) {
         task.run();
      } else if (completableFuture == null) {
         throw new IllegalStateException("Async window events run requested before Minecraft construction".toString());
      } else {
         CompletableFuture completableFuture2 = completableFuture;
         if (completableFuturePrimary == null) {
            throw new IllegalStateException("Async window events run completion missing".toString());
         } else {
            CompletableFuture completableFuture3 = completableFuturePrimary;
            completableFuture2.complete(task);
            INSTANCE.applyMinecraft(mc, completableFuture3);
            INSTANCE.computePayloadPrimary(completableFuture3);
            Throwable ex = (Throwable)atomicReference.get();
            if (ex != null) {
               throw new RuntimeException("Async window events client thread failed", ex);
            }
         }
      }
   }

   private Object computePayloadPrimary(CompletableFuture completableFuture2) {
      try {
      try {
         return completableFuture2.get();
      } catch (ExecutionException ex) {
         Throwable cause = ex.getCause();
         if (cause == null) {
            cause = ex;
         }

         throw cause;
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public static final Minecraft resolveMinecraftForGameConfig(GameConfig gameConfig) {
      OfflineComposePlatform.initialize();
      OfflineIdentity.publishFromConfig(gameConfig);
      return resolveMinecraftForGameConfigPrimary(gameConfig);
   }

   @JvmStatic
   private static final Minecraft resolveMinecraftForGameConfigPrimary(GameConfig gameConfig) {
      if (!ENABLED_SECONDARY) {
         return new Minecraft(gameConfig);
      } else {
         thread = Thread.currentThread();
         if (thread != null) {
            thread.setName("GLFW Event Thread");
         }

         atomicReference.set(null);
         enabled = false;
         CompletableFuture completableFuture2 = new CompletableFuture();
         CompletableFuture completableFuture3 = new CompletableFuture();
         CompletableFuture completableFuture4 = new CompletableFuture();
         CompletableFuture completableFuture5 = new CompletableFuture();
         CompletableFuture completableFuture6 = new CompletableFuture();
         completableFuture = completableFuture3;
         completableFuturePrimary = completableFuture4;
         completableFutureSecondary = completableFuture5;
         completableFutureFallback = completableFuture6;
         renderthread = new Thread(((Runnable) () -> ClientBootstrap.processGameConfig(gameConfig, completableFuture2, completableFuture3, completableFuture4, completableFuture5, completableFuture6)), "Render thread");
         renderthread.setUncaughtExceptionHandler(((java.lang.Thread.UncaughtExceptionHandler) (arg, ex) -> ClientBootstrap.processCompletableFuture(completableFuture2, completableFuture4, completableFuture6, arg, ex)));
         renderthread.start();
         return (Minecraft)INSTANCE.computePayload(completableFuture2);
      }
   }

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private void updateStateFallback() {
      LockSupport.unpark(thread);
      Object obj = payload;
      synchronized (obj){} // $VF: monitorenter 

      try {
         if (enabled) {

            try {
               GLFW.glfwPostEmptyEvent();
               Object item = KotlinResultUtils.of(Unit.INSTANCE);
            } catch (Throwable throwable) {
               Object item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }
         }

      } finally {
         // $VF: monitorexit
      }
   }

   @JvmStatic
   public static final void processTaskPrimary(Runnable task) {
      if (ENABLED_SECONDARY && !isReadyAlt()) {
         resolvePayloadForCallable(new ClientBootstrap.TaskHolder(task));
      } else {
         task.run();
      }
   }

   private void updateStateExtra() {
      while (true) {
         FutureTask futureTask = (FutureTask)linkedBlockingQueue.poll();
         if (futureTask == null) {
            return;
         }

         FutureTask futureTask2 = futureTask;
         futureTask2.run();
      }
   }

   @JvmStatic
   public static final void updateStateAux() {
      while (true) {
         ClientBootstrap.Contract contract = (ClientBootstrap.Contract)KotlinReflectBridge.SpscLinkedQueue_poll(spscLinkedQueue);
         if (contract == null) {
            return;
         }

         ClientBootstrap.Contract contract2 = contract;
         contract2.runBootstrapTask();
      }
   }

   public static final Unit onPayload(Object obj, Throwable ex) {
      INSTANCE.updateStateFallback();
      return Unit.INSTANCE;
   }

   public static final void processFunction(Function2 block, Object obj, Object obj2) {
      block.invoke(obj, obj2);
   }

   public static final void processGameConfig(
      GameConfig gameConfig, CompletableFuture completableFuture2, CompletableFuture completableFuture3, CompletableFuture completableFuture4, CompletableFuture completableFuture5, CompletableFuture completableFuture6
   ) {
      try {
         RenderSystemAccessor.setRenderThread(null);
         RenderSystem.initRenderThread();
         Minecraft mc = new Minecraft(gameConfig);
         completableFuture2.complete(mc);
         ((Runnable)completableFuture3.get()).run();
         completableFuture4.complete(null);
         ((Runnable)completableFuture5.get()).run();
         completableFuture6.complete(null);
      } catch (Throwable throwable) {
         NebulaClient.INSTANCE.getLOGGER().error("Async window events client thread failed during startup/run", throwable);
         atomicReference.compareAndSet(null, throwable);
         completableFuture2.completeExceptionally(throwable);
         completableFuture4.completeExceptionally(throwable);
         completableFuture6.completeExceptionally(throwable);
      }
   }

   public static final class CursorPosSnapshot {
      public final GLFWCursorPosCallbackI callback;
      public final long handle;
      public final double xpos;
      public final double ypos;

      public CursorPosSnapshot(GLFWCursorPosCallbackI callback2, long handle2, double xpos2, double ypos2) {
         this.callback = callback2;
         this.handle = handle2;
         this.xpos = xpos2;
         this.ypos = ypos2;
      }

      public final GLFWCursorPosCallbackI getCallback() {
         return this.callback;
      }

      public final long getHandle() {
         return this.handle;
      }

      public final double getXpos() {
         return this.xpos;
      }

      public final double getYpos() {
         return this.ypos;
      }

      @Override
      public String toString() {
         double ypos2 = this.ypos;
         double xpos2 = this.xpos;
         long handle2 = this.handle;
         GLFWCursorPosCallbackI callback2 = this.callback;
         return "CursorPosSnapshot(callback=" + callback2 + ", handle=" + handle2 + ", xpos=" + xpos2 + ", ypos=" + ypos2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.callback.hashCode();
         idx = idx * 31 + Long.hashCode(this.handle);
         idx = idx * 31 + Double.hashCode(this.xpos);
         return idx * 31 + Double.hashCode(this.ypos);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ClientBootstrap.CursorPosSnapshot)) {
            return false;
         } else {
            ClientBootstrap.CursorPosSnapshot cursorPosSnapshot = (ClientBootstrap.CursorPosSnapshot)other;
            if (!Objects.equals(this.callback, cursorPosSnapshot.callback)) {
               return false;
            } else if (this.handle != cursorPosSnapshot.handle) {
               return false;
            } else {
               return !(Double.compare(this.xpos, cursorPosSnapshot.xpos) != 0) && (Double.compare(this.ypos, cursorPosSnapshot.ypos) == 0);
            }
         }
      }
   }

   public static final class FramebufferSizeSnapshot {
      public final GLFWFramebufferSizeCallbackI callback;
      public final long handle;
      public final int width;
      public final int height;

      public FramebufferSizeSnapshot(GLFWFramebufferSizeCallbackI callback2, long handle2, int width2, int height2) {
         this.callback = callback2;
         this.handle = handle2;
         this.width = width2;
         this.height = height2;
      }

      public final GLFWFramebufferSizeCallbackI getCallback() {
         return this.callback;
      }

      public final long getHandle() {
         return this.handle;
      }

      public final int getWidth() {
         return this.width;
      }

      public final int getHeight() {
         return this.height;
      }

      @Override
      public String toString() {
         int height2 = this.height;
         int width2 = this.width;
         long handle2 = this.handle;
         GLFWFramebufferSizeCallbackI callback2 = this.callback;
         return "FramebufferSizeSnapshot(callback=" + callback2 + ", handle=" + handle2 + ", width=" + width2 + ", height=" + height2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.callback.hashCode();
         idx = idx * 31 + Long.hashCode(this.handle);
         idx = idx * 31 + Integer.hashCode(this.width);
         return idx * 31 + Integer.hashCode(this.height);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ClientBootstrap.FramebufferSizeSnapshot)) {
            return false;
         } else {
            ClientBootstrap.FramebufferSizeSnapshot framebufferSizeSnapshot = (ClientBootstrap.FramebufferSizeSnapshot)other;
            if (!Objects.equals(this.callback, framebufferSizeSnapshot.callback)) {
               return false;
            } else if (this.handle != framebufferSizeSnapshot.handle) {
               return false;
            } else {
               return !(this.width != framebufferSizeSnapshot.width) && (this.height == framebufferSizeSnapshot.height);
            }
         }
      }
   }

   public static final class GLFWWindowFocusCallbackIHolder implements ClientBootstrap.Contract {
      public final GLFWWindowFocusCallbackI gLFWWindowFocusCallbackI;
      public final long timestamp;
      public final boolean enabled;

      public GLFWWindowFocusCallbackIHolder(GLFWWindowFocusCallbackI gLFWWindowFocusCallbackI2, long timestamp2, boolean enabled2) {
         this.gLFWWindowFocusCallbackI = gLFWWindowFocusCallbackI2;
         this.timestamp = timestamp2;
         this.enabled = enabled2;
      }

      @Override
      public void runBootstrapTask() {
         this.gLFWWindowFocusCallbackI.invoke(this.timestamp, this.enabled);
      }
   }

   public static final class WindowSizeSnapshot {
      public final GLFWWindowSizeCallbackI callback;
      public final long handle;
      public final int width;
      public final int height;

      public WindowSizeSnapshot(GLFWWindowSizeCallbackI callback2, long handle2, int width2, int height2) {
         this.callback = callback2;
         this.handle = handle2;
         this.width = width2;
         this.height = height2;
      }

      public final GLFWWindowSizeCallbackI getCallback() {
         return this.callback;
      }

      public final long getHandle() {
         return this.handle;
      }

      public final int getWidth() {
         return this.width;
      }

      public final int getHeight() {
         return this.height;
      }

      @Override
      public String toString() {
         int height2 = this.height;
         int width2 = this.width;
         long handle2 = this.handle;
         GLFWWindowSizeCallbackI callback2 = this.callback;
         return "WindowSizeSnapshot(callback=" + callback2 + ", handle=" + handle2 + ", width=" + width2 + ", height=" + height2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.callback.hashCode();
         idx = idx * 31 + Long.hashCode(this.handle);
         idx = idx * 31 + Integer.hashCode(this.width);
         return idx * 31 + Integer.hashCode(this.height);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ClientBootstrap.WindowSizeSnapshot)) {
            return false;
         } else {
            ClientBootstrap.WindowSizeSnapshot windowSizeSnapshot = (ClientBootstrap.WindowSizeSnapshot)other;
            if (!Objects.equals(this.callback, windowSizeSnapshot.callback)) {
               return false;
            } else if (this.handle != windowSizeSnapshot.handle) {
               return false;
            } else {
               return !(this.width != windowSizeSnapshot.width) && (this.height == windowSizeSnapshot.height);
            }
         }
      }
   }

   public interface Contract {
      void runBootstrapTask();
   }

   public static final class Holder extends ClientBootstrap.LockHolder {
      public static final ClientBootstrap.Holder INSTANCE = new ClientBootstrap.Holder();

      public void applyCursorPosSnapshot(ClientBootstrap.CursorPosSnapshot cursorPosSnapshot) {
         cursorPosSnapshot.getCallback().invoke(cursorPosSnapshot.getHandle(), cursorPosSnapshot.getXpos(), cursorPosSnapshot.getYpos());
      }

      @Override
      public void applyBootstrapPayload(Object obj) {
         this.applyCursorPosSnapshot((ClientBootstrap.CursorPosSnapshot)obj);
      }
   }

   public static final class TaskHolder implements Callable {
      public final Runnable task;

      public TaskHolder(Runnable task2) {
         this.task = task2;
      }

      public final Void getVoidValue() {
         this.task.run();
         return null;
      }

      @Override
      public Object call() {
         return this.getVoidValue();
      }
   }

   public static final class WindowPosSnapshot {
      public final GLFWWindowPosCallbackI callback;
      public final long handle;
      public final int xpos;
      public final int ypos;

      public WindowPosSnapshot(GLFWWindowPosCallbackI callback2, long handle2, int xpos2, int ypos2) {
         this.callback = callback2;
         this.handle = handle2;
         this.xpos = xpos2;
         this.ypos = ypos2;
      }

      public final GLFWWindowPosCallbackI getCallback() {
         return this.callback;
      }

      public final long getHandle() {
         return this.handle;
      }

      public final int getXpos() {
         return this.xpos;
      }

      public final int getYpos() {
         return this.ypos;
      }

      @Override
      public String toString() {
         int ypos2 = this.ypos;
         int xpos2 = this.xpos;
         long handle2 = this.handle;
         GLFWWindowPosCallbackI callback2 = this.callback;
         return "WindowPosSnapshot(callback=" + callback2 + ", handle=" + handle2 + ", xpos=" + xpos2 + ", ypos=" + ypos2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.callback.hashCode();
         idx = idx * 31 + Long.hashCode(this.handle);
         idx = idx * 31 + Integer.hashCode(this.xpos);
         return idx * 31 + Integer.hashCode(this.ypos);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ClientBootstrap.WindowPosSnapshot)) {
            return false;
         } else {
            ClientBootstrap.WindowPosSnapshot windowPosSnapshot = (ClientBootstrap.WindowPosSnapshot)other;
            if (!Objects.equals(this.callback, windowPosSnapshot.callback)) {
               return false;
            } else if (this.handle != windowPosSnapshot.handle) {
               return false;
            } else {
               return !(this.xpos != windowPosSnapshot.xpos) && (this.ypos == windowPosSnapshot.ypos);
            }
         }
      }
   }

   public abstract static class LockHolder implements ClientBootstrap.Contract {
      public final ReentrantLock lock = new ReentrantLock();
      public boolean enabled;
      public Object payload;

      public final void submitBootstrapPayload(Object obj) {
         boolean flag = false;
         this.lock.lock();

         try {
            this.payload = obj;
            if (!this.enabled) {
               this.enabled = true;
               flag = true;
            }
         } finally {
            this.lock.unlock();
         }

         if (flag) {
            ClientBootstrap.processClientBootstrap(ClientBootstrap.INSTANCE, this);
         }
      }

      @Override
      public void runBootstrapTask() {
         Object obj = null;
         this.lock.lock();

         label38: {
            try {
               this.enabled = false;
               if (this.payload != null) {
                  obj = this.payload;
                  break label38;
               }
            } finally {
               this.lock.unlock();
            }

            return;
         }

         this.applyBootstrapPayload(obj);
      }

      public abstract void applyBootstrapPayload(Object obj);
   }

   public static final class HolderPrimary extends ClientBootstrap.LockHolder {
      public static final ClientBootstrap.HolderPrimary INSTANCE = new ClientBootstrap.HolderPrimary();

      public void applyWindowSizeSnapshot(ClientBootstrap.WindowSizeSnapshot windowSizeSnapshot) {
         windowSizeSnapshot.getCallback().invoke(windowSizeSnapshot.getHandle(), windowSizeSnapshot.getWidth(), windowSizeSnapshot.getHeight());
      }

      @Override
      public void applyBootstrapPayload(Object obj) {
         this.applyWindowSizeSnapshot((ClientBootstrap.WindowSizeSnapshot)obj);
      }
   }

   public static final class TaskHolderPrimary implements ClientBootstrap.Contract {
      public final Runnable task;

      public TaskHolderPrimary(Runnable task2) {
         this.task = task2;
      }

      @Override
      public void runBootstrapTask() {
         this.task.run();
      }
   }

   public static final class HolderSecondary extends ClientBootstrap.LockHolder {
      public static final ClientBootstrap.HolderSecondary INSTANCE = new ClientBootstrap.HolderSecondary();

      public void applyWindowPosSnapshot(ClientBootstrap.WindowPosSnapshot windowPosSnapshot) {
         windowPosSnapshot.getCallback().invoke(windowPosSnapshot.getHandle(), windowPosSnapshot.getXpos(), windowPosSnapshot.getYpos());
      }

      @Override
      public void applyBootstrapPayload(Object obj) {
         this.applyWindowPosSnapshot((ClientBootstrap.WindowPosSnapshot)obj);
      }
   }

   public static final class GLFWMonitorCallbackIHolder implements ClientBootstrap.Contract {
      public final GLFWMonitorCallbackI gLFWMonitorCallbackI;
      public final long timestamp;
      public final int count;

      public GLFWMonitorCallbackIHolder(GLFWMonitorCallbackI gLFWMonitorCallbackI2, long timestamp2, int count2) {
         this.gLFWMonitorCallbackI = gLFWMonitorCallbackI2;
         this.timestamp = timestamp2;
         this.count = count2;
      }

      @Override
      public void runBootstrapTask() {
         this.gLFWMonitorCallbackI.invoke(this.timestamp, this.count);
      }
   }

   public static final class GLFWCursorEnterCallbackIHolder implements ClientBootstrap.Contract {
      public final GLFWCursorEnterCallbackI gLFWCursorEnterCallbackI;
      public final long timestamp;
      public final boolean enabled;

      public GLFWCursorEnterCallbackIHolder(GLFWCursorEnterCallbackI gLFWCursorEnterCallbackI2, long timestamp2, boolean enabled2) {
         this.gLFWCursorEnterCallbackI = gLFWCursorEnterCallbackI2;
         this.timestamp = timestamp2;
         this.enabled = enabled2;
      }

      @Override
      public void runBootstrapTask() {
         this.gLFWCursorEnterCallbackI.invoke(this.timestamp, this.enabled);
      }
   }

   public static final class HolderFallback extends ClientBootstrap.LockHolder {
      public static final ClientBootstrap.HolderFallback INSTANCE = new ClientBootstrap.HolderFallback();

      public void applyFramebufferSizeSnapshot(ClientBootstrap.FramebufferSizeSnapshot framebufferSizeSnapshot) {
         framebufferSizeSnapshot.getCallback().invoke(framebufferSizeSnapshot.getHandle(), framebufferSizeSnapshot.getWidth(), framebufferSizeSnapshot.getHeight());
      }

      @Override
      public void applyBootstrapPayload(Object obj) {
         this.applyFramebufferSizeSnapshot((ClientBootstrap.FramebufferSizeSnapshot)obj);
      }
   }

   public static final class GLFWWindowCloseCallbackIHolder implements ClientBootstrap.Contract {
      public final GLFWWindowCloseCallbackI gLFWWindowCloseCallbackI;
      public final long timestamp;

      public GLFWWindowCloseCallbackIHolder(GLFWWindowCloseCallbackI gLFWWindowCloseCallbackI2, long timestamp2) {
         this.gLFWWindowCloseCallbackI = gLFWWindowCloseCallbackI2;
         this.timestamp = timestamp2;
      }

      @Override
      public void runBootstrapTask() {
         this.gLFWWindowCloseCallbackI.invoke(this.timestamp);
      }
   }

   public static final class GLFWWindowIconifyCallbackIHolder implements ClientBootstrap.Contract {
      public final GLFWWindowIconifyCallbackI gLFWWindowIconifyCallbackI;
      public final long timestamp;
      public final boolean enabled;

      public GLFWWindowIconifyCallbackIHolder(GLFWWindowIconifyCallbackI gLFWWindowIconifyCallbackI2, long timestamp2, boolean enabled2) {
         this.gLFWWindowIconifyCallbackI = gLFWWindowIconifyCallbackI2;
         this.timestamp = timestamp2;
         this.enabled = enabled2;
      }

      @Override
      public void runBootstrapTask() {
         this.gLFWWindowIconifyCallbackI.invoke(this.timestamp, this.enabled);
      }
   }
}
