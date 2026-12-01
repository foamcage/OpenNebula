package zip.nebula.client.mixins.compose;

import java.nio.ByteBuffer;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.concurrent.Callable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCharCallback;
import org.lwjgl.glfw.GLFWCharCallbackI;
import org.lwjgl.glfw.GLFWCursorEnterCallback;
import org.lwjgl.glfw.GLFWCursorEnterCallbackI;
import org.lwjgl.glfw.GLFWCursorPosCallback;
import org.lwjgl.glfw.GLFWCursorPosCallbackI;
import org.lwjgl.glfw.GLFWDropCallback;
import org.lwjgl.glfw.GLFWDropCallbackI;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWErrorCallbackI;
import org.lwjgl.glfw.GLFWFramebufferSizeCallback;
import org.lwjgl.glfw.GLFWFramebufferSizeCallbackI;
import org.lwjgl.glfw.GLFWIMEStatusCallback;
import org.lwjgl.glfw.GLFWIMEStatusCallbackI;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.glfw.GLFWImage.Buffer;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWKeyCallbackI;
import org.lwjgl.glfw.GLFWMonitorCallback;
import org.lwjgl.glfw.GLFWMonitorCallbackI;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallbackI;
import org.lwjgl.glfw.GLFWPreeditCallback;
import org.lwjgl.glfw.GLFWPreeditCallbackI;
import org.lwjgl.glfw.GLFWScrollCallback;
import org.lwjgl.glfw.GLFWScrollCallbackI;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.glfw.GLFWWindowCloseCallback;
import org.lwjgl.glfw.GLFWWindowCloseCallbackI;
import org.lwjgl.glfw.GLFWWindowContentScaleCallback;
import org.lwjgl.glfw.GLFWWindowContentScaleCallbackI;
import org.lwjgl.glfw.GLFWWindowFocusCallback;
import org.lwjgl.glfw.GLFWWindowFocusCallbackI;
import org.lwjgl.glfw.GLFWWindowIconifyCallback;
import org.lwjgl.glfw.GLFWWindowIconifyCallbackI;
import org.lwjgl.glfw.GLFWWindowPosCallback;
import org.lwjgl.glfw.GLFWWindowPosCallbackI;
import org.lwjgl.glfw.GLFWWindowSizeCallback;
import org.lwjgl.glfw.GLFWWindowSizeCallbackI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.core.InputInterceptor;
import zip.nebula.client.nativebridge.MacOpenGlContextGuard;
import zip.nebula.client.ui.compose.bridge.GlfwCallbackRegistry;
import zip.nebula.client.ui.render.gpu.GlfwWindowStateTracker;

@Mixin(
   value = {GLFW.class},
   remap = false
)
public abstract class MixinGLFW {
   @Inject(
      method = {"glfwInit()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCallbackInfoReturnable(CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) MixinGLFW::resolveActive), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwInitHint(II)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCount(int idx, int index, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processCountPrimaryAlt(idx, index)), callbackInfo);
   }

   @Inject(
      method = {"glfwDefaultWindowHints()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCallbackInfo(CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) org.lwjgl.glfw.GLFW::glfwDefaultWindowHints), callbackInfo);
   }

   @Inject(
      method = {"glfwWindowHint(II)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCountPrimary(int idx, int index, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processCountAlt(idx, index)), callbackInfo);
   }

   @Inject(
      method = {"glfwCreateWindow(IILjava/lang/CharSequence;JJ)J"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCount(int idx, int index, CharSequence str, long longVal, long longVal2, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveTimestampAlt(idx, index, str, longVal, longVal2)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwCreateWindow(IILjava/nio/ByteBuffer;JJ)J"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCountAlt(int idx, int index, ByteBuffer byteBuffer, long longVal, long longVal2, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveTimestamp(idx, index, byteBuffer, longVal, longVal2)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwCreateWindow(IILjava/lang/CharSequence;JJ)J", "glfwCreateWindow(IILjava/nio/ByteBuffer;JJ)J"},
      at = {@At("RETURN")}
   )
   private static void processCallbackInfoReturnablePrimary(CallbackInfoReturnable callbackInfoReturnable) {
      if (ClientBootstrap.isReadyAlt()) {
         GlfwWindowStateTracker.registerWindow((Long)callbackInfoReturnable.getReturnValue());
         MacOpenGlContextGuard.installHookIfSupported();
      }
   }

   @Inject(
      method = {"glfwGetPrimaryMonitor()J"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCallbackInfoReturnableSecondary(CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) org.lwjgl.glfw.GLFW::glfwGetPrimaryMonitor), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwGetMonitors()Lorg/lwjgl/PointerBuffer;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCallbackInfoReturnableAlternate(CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) org.lwjgl.glfw.GLFW::glfwGetMonitors), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetMonitorCallback(Lorg/lwjgl/glfw/GLFWMonitorCallbackI;)Lorg/lwjgl/glfw/GLFWMonitorCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processGLFWMonitorCallbackI(GLFWMonitorCallbackI glfwMonitorCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWMonitorCallback(glfwMonitorCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwGetMonitorName(J)Ljava/lang/String;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestamp(long longVal, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveTextPrimary(longVal)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwGetMonitorWorkarea(J[I[I[I[I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestamp(long longVal, int[] idxs, int[] idxs2, int[] idxs3, int[] idxs4, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampExtra(longVal, idxs, idxs2, idxs3, idxs4)), callbackInfo);
   }

   @Inject(
      method = {"glfwGetMonitorWorkarea(JLjava/nio/IntBuffer;Ljava/nio/IntBuffer;Ljava/nio/IntBuffer;Ljava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampAlt(long longVal, IntBuffer intBuffer, IntBuffer intBuffer2, IntBuffer intBuffer3, IntBuffer intBuffer4, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampAlt(longVal, intBuffer, intBuffer2, intBuffer3, intBuffer4)), callbackInfo);
   }

   @Inject(
      method = {"glfwGetVideoModes(J)Lorg/lwjgl/glfw/GLFWVidMode$Buffer;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampPrimary(long longVal, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveBuffer(longVal)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwGetMonitorPos(J[I[I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestamp(long longVal, int[] idxs, int[] idxs2, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampAlternateExtra(longVal, idxs, idxs2)), callbackInfo);
   }

   @Inject(
      method = {"glfwGetVideoMode(J)Lorg/lwjgl/glfw/GLFWVidMode;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampSecondary(long longVal, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWVidMode(longVal)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwGetFramebufferSize(J[I[I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampPrimary(long longVal, int[] idxs, int[] idxs2, CallbackInfo callbackInfo) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = GlfwWindowStateTracker.getWindowMetrics(longVal);
      if (windowMetrics != null) {
         GlfwWindowStateTracker.IntPair windowPos = windowMetrics.getWindowPos();
         if (idxs != null) {
            idxs[0] = windowPos.getX();
         }

         if (idxs2 != null) {
            idxs2[0] = windowPos.getY();
         }

         callbackInfo.cancel();
      } else {
         stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampSecondarySecondary(longVal, idxs, idxs2)), callbackInfo);
      }
   }

   @Inject(
      method = {"glfwGetFramebufferSize(JLjava/nio/IntBuffer;Ljava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampAlt(long longVal, IntBuffer intBuffer, IntBuffer intBuffer2, CallbackInfo callbackInfo) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = GlfwWindowStateTracker.getWindowMetrics(longVal);
      if (windowMetrics != null) {
         GlfwWindowStateTracker.IntPair windowPos = windowMetrics.getWindowPos();
         if (intBuffer != null) {
            intBuffer.put(intBuffer.position(), windowPos.getX());
         }

         if (intBuffer2 != null) {
            intBuffer2.put(intBuffer2.position(), windowPos.getY());
         }

         callbackInfo.cancel();
      } else {
         stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampSecondaryExtra(longVal, intBuffer, intBuffer2)), callbackInfo);
      }
   }

   @Inject(
      method = {"glfwGetWindowPos(J[I[I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampSecondary(long longVal, int[] idxs, int[] idxs2, CallbackInfo callbackInfo) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = GlfwWindowStateTracker.getWindowMetrics(longVal);
      if (windowMetrics != null) {
         GlfwWindowStateTracker.IntPair windowSize = windowMetrics.getWindowSize();
         if (idxs != null) {
            idxs[0] = windowSize.getX();
         }

         if (idxs2 != null) {
            idxs2[0] = windowSize.getY();
         }

         callbackInfo.cancel();
      } else {
         stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampPrimaryEntry(longVal, idxs, idxs2)), callbackInfo);
      }
   }

   @Inject(
      method = {"glfwGetWindowPos(JLjava/nio/IntBuffer;Ljava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampPrimaryAlt(long longVal, IntBuffer intBuffer, IntBuffer intBuffer2, CallbackInfo callbackInfo) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = GlfwWindowStateTracker.getWindowMetrics(longVal);
      if (windowMetrics != null) {
         GlfwWindowStateTracker.IntPair windowSize = windowMetrics.getWindowSize();
         if (intBuffer != null) {
            intBuffer.put(intBuffer.position(), windowSize.getX());
         }

         if (intBuffer2 != null) {
            intBuffer2.put(intBuffer2.position(), windowSize.getY());
         }

         callbackInfo.cancel();
      } else {
         stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampPrimarySecondary(longVal, intBuffer, intBuffer2)), callbackInfo);
      }
   }

   @Inject(
      method = {"glfwGetWindowSize(J[I[I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampAlternate(long longVal, int[] idxs, int[] idxs2, CallbackInfo callbackInfo) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = GlfwWindowStateTracker.getWindowMetrics(longVal);
      if (windowMetrics != null) {
         GlfwWindowStateTracker.IntPair framebufferSize = windowMetrics.getFramebufferSize();
         if (idxs != null) {
            idxs[0] = framebufferSize.getX();
         }

         if (idxs2 != null) {
            idxs2[0] = framebufferSize.getY();
         }

         callbackInfo.cancel();
      } else {
         stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampExtraQ(longVal, idxs, idxs2)), callbackInfo);
      }
   }

   @Inject(
      method = {"glfwGetWindowSize(JLjava/nio/IntBuffer;Ljava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampSecondaryAlt(long longVal, IntBuffer intBuffer, IntBuffer intBuffer2, CallbackInfo callbackInfo) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = GlfwWindowStateTracker.getWindowMetrics(longVal);
      if (windowMetrics != null) {
         GlfwWindowStateTracker.IntPair framebufferSize = windowMetrics.getFramebufferSize();
         if (intBuffer != null) {
            intBuffer.put(intBuffer.position(), framebufferSize.getX());
         }

         if (intBuffer2 != null) {
            intBuffer2.put(intBuffer2.position(), framebufferSize.getY());
         }

         callbackInfo.cancel();
      } else {
         stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampExtraP(longVal, intBuffer, intBuffer2)), callbackInfo);
      }
   }

   @Inject(
      method = {"glfwGetWindowContentScale(J[F[F)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtra(long longVal, float[] floatVals, float[] floatVals2, CallbackInfo callbackInfo) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = GlfwWindowStateTracker.getWindowMetrics(longVal);
      if (windowMetrics != null) {
         GlfwWindowStateTracker.FloatPair contentScale = windowMetrics.getContentScale();
         if (floatVals != null) {
            floatVals[0] = contentScale.getX();
         }

         if (floatVals2 != null) {
            floatVals2[0] = contentScale.getY();
         }

         callbackInfo.cancel();
      } else {
         stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampExtraO(longVal, floatVals, floatVals2)), callbackInfo);
      }
   }

   @Inject(
      method = {"glfwGetWindowContentScale(JLjava/nio/FloatBuffer;Ljava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampEntry(long longVal, FloatBuffer floatBuffer, FloatBuffer floatBuffer2, CallbackInfo callbackInfo) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = GlfwWindowStateTracker.getWindowMetrics(longVal);
      if (windowMetrics != null) {
         GlfwWindowStateTracker.FloatPair contentScale = windowMetrics.getContentScale();
         if (floatBuffer != null) {
            floatBuffer.put(floatBuffer.position(), contentScale.getX());
         }

         if (floatBuffer2 != null) {
            floatBuffer2.put(floatBuffer2.position(), contentScale.getY());
         }

         callbackInfo.cancel();
      } else {
         stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampExtraN(longVal, floatBuffer, floatBuffer2)), callbackInfo);
      }
   }

   @Inject(
      method = {"glfwGetCursorPos(J[D[D)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampItem(long longVal, double[] doubleVals, double[] doubleVals2, CallbackInfo callbackInfo) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = GlfwWindowStateTracker.getWindowMetrics(longVal);
      if (windowMetrics != null) {
         GlfwWindowStateTracker.DoublePair cursorPos = windowMetrics.getCursorPos();
         if (doubleVals != null) {
            doubleVals[0] = cursorPos.getX();
         }

         if (doubleVals2 != null) {
            doubleVals2[0] = cursorPos.getY();
         }

         callbackInfo.cancel();
      } else {
         stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampExtraM(longVal, doubleVals, doubleVals2)), callbackInfo);
      }
   }

   @Inject(
      method = {"glfwGetCursorPos(JLjava/nio/DoubleBuffer;Ljava/nio/DoubleBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampData(long longVal, DoubleBuffer doubleBuffer, DoubleBuffer doubleBuffer2, CallbackInfo callbackInfo) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = GlfwWindowStateTracker.getWindowMetrics(longVal);
      if (windowMetrics != null) {
         GlfwWindowStateTracker.DoublePair cursorPos = windowMetrics.getCursorPos();
         if (doubleBuffer != null) {
            doubleBuffer.put(doubleBuffer.position(), cursorPos.getX());
         }

         if (doubleBuffer2 != null) {
            doubleBuffer2.put(doubleBuffer2.position(), cursorPos.getY());
         }

         callbackInfo.cancel();
      } else {
         stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampExtraL(longVal, doubleBuffer, doubleBuffer2)), callbackInfo);
      }
   }

   @Inject(
      method = {"glfwGetWindowMonitor(J)J"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampAlternate(long longVal, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveTimestampAlt(longVal)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwGetError(Lorg/lwjgl/PointerBuffer;)I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processPointerBuffer(PointerBuffer pointerBuffer, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveIndexAlt(pointerBuffer)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwGetPlatform()I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCallbackInfoReturnableFallback(CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) org.lwjgl.glfw.GLFW::glfwGetPlatform), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwPlatformSupported(I)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCount(int idx, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveActive(idx)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwPollEvents()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void stopCallbackInfo(CallbackInfo callbackInfo) {
      if (ClientBootstrap.isReadyNext() || ClientBootstrap.isReadyFallback()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"glfwSetErrorCallback(Lorg/lwjgl/glfw/GLFWErrorCallbackI;)Lorg/lwjgl/glfw/GLFWErrorCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processGLFWErrorCallbackI(GLFWErrorCallbackI glfwErrorCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWErrorCallback(glfwErrorCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetWindowIcon(JLorg/lwjgl/glfw/GLFWImage$Buffer;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestamp(long longVal, Buffer buffer, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampData(longVal, buffer)), callbackInfo);
   }

   @Inject(
      method = {"glfwSetWindowPos(JII)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampState(long longVal, int idx, int index, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampAlternateAlt(longVal, idx, index)), callbackInfo);
   }

   @Inject(
      method = {"glfwSetWindowSize(JII)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampPrimaryExtra(long longVal, int idx, int index, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampSecondaryAlt(longVal, idx, index)), callbackInfo);
   }

   @Inject(
      method = {"glfwSetWindowSizeLimits(JIIII)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtra(long longVal, int idx, int index, int offset, int step, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampPrimary(longVal, idx, index, offset, step)), callbackInfo);
   }

   @Inject(
      method = {"glfwSetWindowMonitor(JJIIIII)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestamp(long longVal, long longVal2, int idx, int index, int offset, int step, int cursor, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestamp(longVal, longVal2, idx, index, offset, step, cursor)), callbackInfo);
   }

   @Inject(
      method = {"glfwSetWindowTitle(JLjava/lang/CharSequence;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampAlt(long longVal, CharSequence str, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampPrimaryExtra(longVal, str)), callbackInfo);
   }

   @Inject(
      method = {"glfwSetWindowAttrib(JII)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampSecondaryExtra(long longVal, int idx, int index, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampPrimaryExtra(longVal, idx, index)), callbackInfo);
   }

   @Inject(
      method = {"glfwGetWindowAttrib(JI)I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtra(long longVal, int idx, CallbackInfoReturnable callbackInfoReturnable) {
      if (ClientBootstrap.matchesCountPrimary(idx)) {
         callbackInfoReturnable.setReturnValue(ClientBootstrap.transformCount(idx));
      } else {
         processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveIndexPrimary(longVal, idx)), callbackInfoReturnable);
      }
   }

   @Inject(
      method = {"glfwIconifyWindow(J)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampAlt(long longVal, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampCached(longVal)), callbackInfo);
   }

   @Inject(
      method = {"glfwRestoreWindow(J)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampPrimaryAlt(long longVal, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampDirect(longVal)), callbackInfo);
   }

   @Inject(
      method = {"glfwMaximizeWindow(J)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampSecondaryAlt(long longVal, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampInternal(longVal)), callbackInfo);
   }

   @Inject(
      method = {"glfwShowWindow(J)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampAlternateAlt(long longVal, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampExtended(longVal)), callbackInfo);
   }

   @Inject(
      method = {"glfwHideWindow(J)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampFallback(long longVal, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampFallback(longVal)), callbackInfo);
   }

   @Inject(
      method = {"glfwFocusWindow(J)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtended(long longVal, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampAlternate(longVal)), callbackInfo);
   }

   @Inject(
      method = {"glfwRequestWindowAttention(J)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampInternal(long longVal, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampSecondary(longVal)), callbackInfo);
   }

   @Inject(
      method = {"glfwDestroyWindow(J)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampDirect(long longVal, CallbackInfo callbackInfo) {
      if (ClientBootstrap.isReadyNext() && longVal != 0L && GLFW.glfwGetCurrentContext() == longVal) {
         GLFW.glfwMakeContextCurrent(0L);
      }

      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampPrimary(longVal)), callbackInfo);
   }

   @Inject(
      method = {"glfwDestroyWindow(J)V"},
      at = {@At("RETURN")}
   )
   private static void processTimestampCached(long longVal, CallbackInfo callbackInfo) {
      if (ClientBootstrap.isReadyAlt()) {
         GlfwCallbackRegistry.processTimestamp(longVal);
      }
   }

   @Inject(
      method = {"glfwTerminate()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCallbackInfoPrimary(CallbackInfo callbackInfo) {
      if (ClientBootstrap.isReadyAlt()) {
         ClientBootstrap.updateStateSecondary();
      }

      stopCompletionCallback(((Runnable) MixinGLFW::processTarget), callbackInfo);
   }

   @Inject(
      method = {"glfwTerminate()V"},
      at = {@At("RETURN")}
   )
   private static void processCallbackInfoSecondary(CallbackInfo callbackInfo) {
      if (ClientBootstrap.isReadyAlt()) {
         GlfwCallbackRegistry.processTarget();
      }
   }

   @Inject(
      method = {"glfwSetInputMode(JII)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampAlternateAlt(long longVal, int idx, int index, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampExtraK(longVal, idx, index)), callbackInfo);
   }

   @Inject(
      method = {"glfwGetInputMode(JI)I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampPrimary(long longVal, int idx, CallbackInfoReturnable callbackInfoReturnable) {
      if (ClientBootstrap.matchesCount(idx)) {
         callbackInfoReturnable.setReturnValue(ClientBootstrap.transformCountPrimary(idx));
      } else {
         processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveIndex(longVal, idx)), callbackInfoReturnable);
      }
   }

   @Inject(
      method = {"glfwGetKey(JI)I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampSecondary(long longVal, int idx, CallbackInfoReturnable callbackInfoReturnable) {
      if (InputInterceptor.isKeyBlocked(idx)) {
         callbackInfoReturnable.setReturnValue(0);
      } else {
         if (ClientBootstrap.isReadyActive()) {
            callbackInfoReturnable.setReturnValue(ClientBootstrap.transformCountSecondary(idx));
         }
      }
   }

   @Inject(
      method = {"glfwGetMouseButton(JI)I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampAlternate(long longVal, int idx, CallbackInfoReturnable callbackInfoReturnable) {
      if (InputInterceptor.isMouseButtonBlocked(idx)) {
         callbackInfoReturnable.setReturnValue(0);
      } else {
         if (ClientBootstrap.isReady()) {
            callbackInfoReturnable.setReturnValue(ClientBootstrap.transformCountFallback(idx));
         }
      }
   }

   @Inject(
      method = {"glfwGetKeyName(II)Ljava/lang/String;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCountAlt(int idx, int index, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveText(idx, index)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwGetKeyScancode(I)I"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCountPrimary(int idx, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveIndex(idx)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwRawMouseMotionSupported()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCallbackInfoReturnableExtended(CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) org.lwjgl.glfw.GLFW::glfwRawMouseMotionSupported), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwGetClipboardString(J)Ljava/lang/String;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampFallbackAlt(long longVal, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveText(longVal)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetClipboardString(JLjava/nio/ByteBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampEntry(long longVal, ByteBuffer byteBuffer, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampItem(longVal, byteBuffer)), callbackInfo);
   }

   @Inject(
      method = {"glfwSetClipboardString(JLjava/lang/CharSequence;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampPrimaryAlt(long longVal, CharSequence str, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampEntry(longVal, str)), callbackInfo);
   }

   @Inject(
      method = {"glfwSetPreeditCursorRectangle(JIIII)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampPrimary(long longVal, int idx, int index, int offset, int step, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestamp(longVal, idx, index, offset, step)), callbackInfo);
   }

   @Inject(
      method = {"glfwCreateCursor(Lorg/lwjgl/glfw/GLFWImage;II)J"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processGLFWImage(GLFWImage glfwImage, int idx, int index, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveTimestamp(glfwImage, idx, index)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwDestroyCursor(J)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampResolved(long longVal, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestamp(longVal)), callbackInfo);
   }

   @Inject(
      method = {"glfwSetCursorPos(JDD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampHelper(long longVal, double doubleVal, double doubleVal2, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampExtraJ(longVal, doubleVal, doubleVal2)), callbackInfo);
   }

   @Inject(
      method = {"glfwCreateStandardCursor(I)J"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processCountSecondary(int idx, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveTimestamp(idx)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetCursor(JJ)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampItem(long longVal, long longVal2, CallbackInfo callbackInfo) {
      stopCompletionCallback(((Runnable) () -> MixinGLFW.processTimestampExtra(longVal, longVal2)), callbackInfo);
   }

   @Inject(
      method = {"glfwSetKeyCallback(JLorg/lwjgl/glfw/GLFWKeyCallbackI;)Lorg/lwjgl/glfw/GLFWKeyCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampData(long longVal, GLFWKeyCallbackI glfwKeyCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWKeyCallback(longVal, glfwKeyCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetCharCallback(JLorg/lwjgl/glfw/GLFWCharCallbackI;)Lorg/lwjgl/glfw/GLFWCharCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampState(long longVal, GLFWCharCallbackI glfwCharCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWCharCallback(longVal, glfwCharCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetPreeditCallback(JLorg/lwjgl/glfw/GLFWPreeditCallbackI;)Lorg/lwjgl/glfw/GLFWPreeditCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampHelper(long longVal, GLFWPreeditCallbackI glfwPreeditCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWPreeditCallback(longVal, glfwPreeditCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetIMEStatusCallback(JLorg/lwjgl/glfw/GLFWIMEStatusCallbackI;)Lorg/lwjgl/glfw/GLFWIMEStatusCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampImpl(long longVal, GLFWIMEStatusCallbackI glfwimeStatusCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWIMEStatusCallback(longVal, glfwimeStatusCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetCursorPosCallback(JLorg/lwjgl/glfw/GLFWCursorPosCallbackI;)Lorg/lwjgl/glfw/GLFWCursorPosCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampVariant(long longVal, GLFWCursorPosCallbackI glfwCursorPosCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWCursorPosCallback(longVal, glfwCursorPosCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetMouseButtonCallback(JLorg/lwjgl/glfw/GLFWMouseButtonCallbackI;)Lorg/lwjgl/glfw/GLFWMouseButtonCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampValue(long longVal, GLFWMouseButtonCallbackI glfwMouseButtonCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWMouseButtonCallback(longVal, glfwMouseButtonCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetScrollCallback(JLorg/lwjgl/glfw/GLFWScrollCallbackI;)Lorg/lwjgl/glfw/GLFWScrollCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampRef(long longVal, GLFWScrollCallbackI glfwScrollCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWScrollCallback(longVal, glfwScrollCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetDropCallback(JLorg/lwjgl/glfw/GLFWDropCallbackI;)Lorg/lwjgl/glfw/GLFWDropCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtraA(long longVal, GLFWDropCallbackI glfwDropCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallable(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWDropCallback(longVal, glfwDropCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetWindowCloseCallback(JLorg/lwjgl/glfw/GLFWWindowCloseCallbackI;)Lorg/lwjgl/glfw/GLFWWindowCloseCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtraB(long longVal, GLFWWindowCloseCallbackI glfwWindowCloseCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWWindowCloseCallback(longVal, glfwWindowCloseCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetFramebufferSizeCallback(JLorg/lwjgl/glfw/GLFWFramebufferSizeCallbackI;)Lorg/lwjgl/glfw/GLFWFramebufferSizeCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtraC(long longVal, GLFWFramebufferSizeCallbackI glfwFramebufferSizeCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWFramebufferSizeCallback(longVal, glfwFramebufferSizeCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetWindowPosCallback(JLorg/lwjgl/glfw/GLFWWindowPosCallbackI;)Lorg/lwjgl/glfw/GLFWWindowPosCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtraD(long longVal, GLFWWindowPosCallbackI glfwWindowPosCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWWindowPosCallback(longVal, glfwWindowPosCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetWindowSizeCallback(JLorg/lwjgl/glfw/GLFWWindowSizeCallbackI;)Lorg/lwjgl/glfw/GLFWWindowSizeCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtraE(long longVal, GLFWWindowSizeCallbackI glfwWindowSizeCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWWindowSizeCallback(longVal, glfwWindowSizeCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetWindowContentScaleCallback(JLorg/lwjgl/glfw/GLFWWindowContentScaleCallbackI;)Lorg/lwjgl/glfw/GLFWWindowContentScaleCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtraF(long longVal, GLFWWindowContentScaleCallbackI glfwWindowContentScaleCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWWindowContentScaleCallback(longVal, glfwWindowContentScaleCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetWindowFocusCallback(JLorg/lwjgl/glfw/GLFWWindowFocusCallbackI;)Lorg/lwjgl/glfw/GLFWWindowFocusCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtraG(long longVal, GLFWWindowFocusCallbackI glfwWindowFocusCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWWindowFocusCallback(longVal, glfwWindowFocusCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetCursorEnterCallback(JLorg/lwjgl/glfw/GLFWCursorEnterCallbackI;)Lorg/lwjgl/glfw/GLFWCursorEnterCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtraH(long longVal, GLFWCursorEnterCallbackI glfwCursorEnterCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWCursorEnterCallback(longVal, glfwCursorEnterCallbackI)), callbackInfoReturnable);
   }

   @Inject(
      method = {"glfwSetWindowIconifyCallback(JLorg/lwjgl/glfw/GLFWWindowIconifyCallbackI;)Lorg/lwjgl/glfw/GLFWWindowIconifyCallback;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void processTimestampExtraI(long longVal, GLFWWindowIconifyCallbackI glfwWindowIconifyCallbackI, CallbackInfoReturnable callbackInfoReturnable) {
      processCallablePrimary(((java.util.concurrent.Callable) () -> MixinGLFW.resolveGLFWWindowIconifyCallback(longVal, glfwWindowIconifyCallbackI)), callbackInfoReturnable);
   }

   @Unique
   private static void stopCompletionCallback(Runnable task, CallbackInfo callbackInfo) {
      if (ClientBootstrap.isReadyNext()) {
         ClientBootstrap.processTaskPrimary(task);
         callbackInfo.cancel();
      }
   }

   @Unique
   private static void processCallable(Callable callable, CallbackInfoReturnable callbackInfoReturnable) {
      if (ClientBootstrap.isReadyNext()) {
         callbackInfoReturnable.setReturnValue(ClientBootstrap.resolvePayloadForCallable(callable));
      }
   }

   @Unique
   private static void processCallablePrimary(Callable callable, CallbackInfoReturnable callbackInfoReturnable) {
      if (ClientBootstrap.isReadyAlt() || ClientBootstrap.isReadyNext()) {
         callbackInfoReturnable.setReturnValue(ClientBootstrap.resolvePayloadForCallable(callable));
      }
   }

   private static GLFWWindowIconifyCallback resolveGLFWWindowIconifyCallback(long longVal, GLFWWindowIconifyCallbackI glfwWindowIconifyCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWWindowIconifyCallback(longVal, glfwWindowIconifyCallbackI);
   }

   private static GLFWCursorEnterCallback resolveGLFWCursorEnterCallback(long longVal, GLFWCursorEnterCallbackI glfwCursorEnterCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWCursorEnterCallback(longVal, glfwCursorEnterCallbackI);
   }

   private static GLFWWindowFocusCallback resolveGLFWWindowFocusCallback(long longVal, GLFWWindowFocusCallbackI glfwWindowFocusCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWWindowFocusCallback(longVal, glfwWindowFocusCallbackI);
   }

   private static GLFWWindowContentScaleCallback resolveGLFWWindowContentScaleCallback(long longVal, GLFWWindowContentScaleCallbackI glfwWindowContentScaleCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWWindowContentScaleCallback(longVal, glfwWindowContentScaleCallbackI);
   }

   private static GLFWWindowSizeCallback resolveGLFWWindowSizeCallback(long longVal, GLFWWindowSizeCallbackI glfwWindowSizeCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWWindowSizeCallback(longVal, glfwWindowSizeCallbackI);
   }

   private static GLFWWindowPosCallback resolveGLFWWindowPosCallback(long longVal, GLFWWindowPosCallbackI glfwWindowPosCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWWindowPosCallback(longVal, glfwWindowPosCallbackI);
   }

   private static GLFWFramebufferSizeCallback resolveGLFWFramebufferSizeCallback(long longVal, GLFWFramebufferSizeCallbackI glfwFramebufferSizeCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWFramebufferSizeCallback(longVal, glfwFramebufferSizeCallbackI);
   }

   private static GLFWWindowCloseCallback resolveGLFWWindowCloseCallback(long longVal, GLFWWindowCloseCallbackI glfwWindowCloseCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWWindowCloseCallback(longVal, glfwWindowCloseCallbackI);
   }

   private static GLFWDropCallback resolveGLFWDropCallback(long longVal, GLFWDropCallbackI glfwDropCallbackI) {
      return GLFW.glfwSetDropCallback(longVal, glfwDropCallbackI);
   }

   private static GLFWScrollCallback resolveGLFWScrollCallback(long longVal, GLFWScrollCallbackI glfwScrollCallbackI) {
      return GLFW.glfwSetScrollCallback(longVal, glfwScrollCallbackI);
   }

   private static GLFWMouseButtonCallback resolveGLFWMouseButtonCallback(long longVal, GLFWMouseButtonCallbackI glfwMouseButtonCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWMouseButtonCallback(longVal, glfwMouseButtonCallbackI);
   }

   private static GLFWCursorPosCallback resolveGLFWCursorPosCallback(long longVal, GLFWCursorPosCallbackI glfwCursorPosCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWCursorPosCallback(longVal, glfwCursorPosCallbackI);
   }

   private static GLFWIMEStatusCallback resolveGLFWIMEStatusCallback(long longVal, GLFWIMEStatusCallbackI glfwimeStatusCallbackI) {
      return GLFW.glfwSetIMEStatusCallback(longVal, glfwimeStatusCallbackI);
   }

   private static GLFWPreeditCallback resolveGLFWPreeditCallback(long longVal, GLFWPreeditCallbackI glfwPreeditCallbackI) {
      return GLFW.glfwSetPreeditCallback(longVal, glfwPreeditCallbackI);
   }

   private static GLFWCharCallback resolveGLFWCharCallback(long longVal, GLFWCharCallbackI glfwCharCallbackI) {
      return GLFW.glfwSetCharCallback(longVal, glfwCharCallbackI);
   }

   private static GLFWKeyCallback resolveGLFWKeyCallback(long longVal, GLFWKeyCallbackI glfwKeyCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWKeyCallback(longVal, glfwKeyCallbackI);
   }

   private static void processTimestampExtra(long longVal, long longVal2) {
      GLFW.glfwSetCursor(longVal, longVal2);
   }

   private static Long resolveTimestamp(int idx) {
      return GLFW.glfwCreateStandardCursor(idx);
   }

   private static void processTimestampExtraJ(long longVal, double doubleVal, double doubleVal2) {
      GLFW.glfwSetCursorPos(longVal, doubleVal, doubleVal2);
      GlfwWindowStateTracker.refreshCursorPos(longVal);
   }

   private static void processTimestamp(long longVal) {
      GLFW.glfwDestroyCursor(longVal);
   }

   private static Long resolveTimestamp(GLFWImage glfwImage, int idx, int index) {
      return GLFW.glfwCreateCursor(glfwImage, idx, index);
   }

   private static void processTimestamp(long longVal, int idx, int index, int offset, int step) {
      GLFW.glfwSetPreeditCursorRectangle(longVal, idx, index, offset, step);
   }

   private static void processTimestampEntry(long longVal, CharSequence str) {
      GLFW.glfwSetClipboardString(longVal, str);
   }

   private static void processTimestampItem(long longVal, ByteBuffer byteBuffer) {
      GLFW.glfwSetClipboardString(longVal, byteBuffer);
   }

   private static String resolveText(long longVal) {
      return GLFW.glfwGetClipboardString(longVal);
   }

   private static Integer resolveIndex(int idx) {
      return GLFW.glfwGetKeyScancode(idx);
   }

   private static String resolveText(int idx, int index) {
      return GLFW.glfwGetKeyName(idx, index);
   }

   private static Integer resolveIndex(long longVal, int idx) {
      return GLFW.glfwGetInputMode(longVal, idx);
   }

   private static void processTimestampExtraK(long longVal, int idx, int index) {
      GLFW.glfwSetInputMode(longVal, idx, index);
      ClientBootstrap.processCount(idx, index);
      if (idx == 208897) {
         GlfwWindowStateTracker.refreshCursorPos(longVal);
      }
   }

   private static void processTarget() {
      try {
         GLFW.glfwTerminate();
      } finally {
         GlfwCallbackRegistry.processTarget();
      }
   }

   private static void processTimestampPrimary(long longVal) {
      GLFW.glfwDestroyWindow(longVal);
      GlfwCallbackRegistry.processTimestamp(longVal);
   }

   private static void processTimestampSecondary(long longVal) {
      GLFW.glfwRequestWindowAttention(longVal);
   }

   private static void processTimestampAlternate(long longVal) {
      GLFW.glfwFocusWindow(longVal);
      ClientBootstrap.processEnabled(true);
   }

   private static void processTimestampFallback(long longVal) {
      GLFW.glfwHideWindow(longVal);
   }

   private static void processTimestampExtended(long longVal) {
      GLFW.glfwShowWindow(longVal);
   }

   private static void processTimestampInternal(long longVal) {
      GLFW.glfwMaximizeWindow(longVal);
   }

   private static void processTimestampDirect(long longVal) {
      GLFW.glfwRestoreWindow(longVal);
      ClientBootstrap.processEnabledPrimary(false);
   }

   private static void processTimestampCached(long longVal) {
      GLFW.glfwIconifyWindow(longVal);
      ClientBootstrap.processEnabledPrimary(true);
   }

   private static Integer resolveIndexPrimary(long longVal, int idx) {
      return GLFW.glfwGetWindowAttrib(longVal, idx);
   }

   private static void processTimestampPrimaryExtra(long longVal, int idx, int index) {
      GLFW.glfwSetWindowAttrib(longVal, idx, index);
   }

   private static void processTimestampPrimaryExtra(long longVal, CharSequence str) {
      GLFW.glfwSetWindowTitle(longVal, str);
   }

   private static void processTimestamp(long longVal, long longVal2, int idx, int index, int offset, int step, int cursor) {
      GLFW.glfwSetWindowMonitor(longVal, longVal2, idx, index, offset, step, cursor);
   }

   private static void processTimestampPrimary(long longVal, int idx, int index, int offset, int step) {
      GLFW.glfwSetWindowSizeLimits(longVal, idx, index, offset, step);
   }

   private static void processTimestampSecondaryAlt(long longVal, int idx, int index) {
      GLFW.glfwSetWindowSize(longVal, idx, index);
   }

   private static void processTimestampAlternateAlt(long longVal, int idx, int index) {
      GLFW.glfwSetWindowPos(longVal, idx, index);
   }

   private static void processTimestampData(long longVal, Buffer buffer) {
      GLFW.glfwSetWindowIcon(longVal, buffer);
   }

   private static GLFWErrorCallback resolveGLFWErrorCallback(GLFWErrorCallbackI glfwErrorCallbackI) {
      return GLFW.glfwSetErrorCallback(glfwErrorCallbackI);
   }

   private static Boolean resolveActive(int idx) {
      return GLFW.glfwPlatformSupported(idx);
   }

   private static Integer resolveIndexAlt(PointerBuffer pointerBuffer) {
      return GLFW.glfwGetError(pointerBuffer);
   }

   private static Long resolveTimestampAlt(long longVal) {
      return GLFW.glfwGetWindowMonitor(longVal);
   }

   private static void processTimestampExtraL(long longVal, DoubleBuffer doubleBuffer, DoubleBuffer doubleBuffer2) {
      GLFW.glfwGetCursorPos(longVal, doubleBuffer, doubleBuffer2);
   }

   private static void processTimestampExtraM(long longVal, double[] doubleVals, double[] doubleVals2) {
      GLFW.glfwGetCursorPos(longVal, doubleVals, doubleVals2);
   }

   private static void processTimestampExtraN(long longVal, FloatBuffer floatBuffer, FloatBuffer floatBuffer2) {
      GLFW.glfwGetWindowContentScale(longVal, floatBuffer, floatBuffer2);
   }

   private static void processTimestampExtraO(long longVal, float[] floatVals, float[] floatVals2) {
      GLFW.glfwGetWindowContentScale(longVal, floatVals, floatVals2);
   }

   private static void processTimestampExtraP(long longVal, IntBuffer intBuffer, IntBuffer intBuffer2) {
      GLFW.glfwGetWindowSize(longVal, intBuffer, intBuffer2);
   }

   private static void processTimestampExtraQ(long longVal, int[] idxs, int[] idxs2) {
      GLFW.glfwGetWindowSize(longVal, idxs, idxs2);
   }

   private static void processTimestampPrimarySecondary(long longVal, IntBuffer intBuffer, IntBuffer intBuffer2) {
      GLFW.glfwGetWindowPos(longVal, intBuffer, intBuffer2);
   }

   private static void processTimestampPrimaryEntry(long longVal, int[] idxs, int[] idxs2) {
      GLFW.glfwGetWindowPos(longVal, idxs, idxs2);
   }

   private static void processTimestampSecondaryExtra(long longVal, IntBuffer intBuffer, IntBuffer intBuffer2) {
      GLFW.glfwGetFramebufferSize(longVal, intBuffer, intBuffer2);
   }

   private static void processTimestampSecondarySecondary(long longVal, int[] idxs, int[] idxs2) {
      GLFW.glfwGetFramebufferSize(longVal, idxs, idxs2);
   }

   private static GLFWVidMode resolveGLFWVidMode(long longVal) {
      return GLFW.glfwGetVideoMode(longVal);
   }

   private static void processTimestampAlternateExtra(long longVal, int[] idxs, int[] idxs2) {
      GLFW.glfwGetMonitorPos(longVal, idxs, idxs2);
   }

   private static org.lwjgl.glfw.GLFWVidMode.Buffer resolveBuffer(long longVal) {
      return GLFW.glfwGetVideoModes(longVal);
   }

   private static void processTimestampAlt(long longVal, IntBuffer intBuffer, IntBuffer intBuffer2, IntBuffer intBuffer3, IntBuffer intBuffer4) {
      GLFW.glfwGetMonitorWorkarea(longVal, intBuffer, intBuffer2, intBuffer3, intBuffer4);
   }

   private static void processTimestampExtra(long longVal, int[] idxs, int[] idxs2, int[] idxs3, int[] idxs4) {
      GLFW.glfwGetMonitorWorkarea(longVal, idxs, idxs2, idxs3, idxs4);
   }

   private static String resolveTextPrimary(long longVal) {
      return GLFW.glfwGetMonitorName(longVal);
   }

   private static GLFWMonitorCallback resolveGLFWMonitorCallback(GLFWMonitorCallbackI glfwMonitorCallbackI) {
      return GlfwCallbackRegistry.resolveGLFWMonitorCallback(glfwMonitorCallbackI);
   }

   private static Long resolveTimestamp(int idx, int index, ByteBuffer byteBuffer, long longVal, long longVal2) {
      return GLFW.glfwCreateWindow(idx, index, byteBuffer, longVal, longVal2);
   }

   private static Long resolveTimestampAlt(int idx, int index, CharSequence str, long longVal, long longVal2) {
      return GLFW.glfwCreateWindow(idx, index, str, longVal, longVal2);
   }

   private static void processCountAlt(int idx, int index) {
      GLFW.glfwWindowHint(idx, index);
   }

   private static void processCountPrimaryAlt(int idx, int index) {
      GLFW.glfwInitHint(idx, index);
   }

   private static Boolean resolveActive() {
      boolean flag = GLFW.glfwInit();
      if (flag) {
         ClientBootstrap.updateStatePrimary();
      }

      return flag;
   }
}
