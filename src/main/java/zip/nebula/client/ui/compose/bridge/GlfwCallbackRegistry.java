package zip.nebula.client.ui.compose.bridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.HashMap;
import java.util.Map;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCursorEnterCallback;
import org.lwjgl.glfw.GLFWCursorEnterCallbackI;
import org.lwjgl.glfw.GLFWCursorPosCallback;
import org.lwjgl.glfw.GLFWCursorPosCallbackI;
import org.lwjgl.glfw.GLFWFramebufferSizeCallback;
import org.lwjgl.glfw.GLFWFramebufferSizeCallbackI;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWKeyCallbackI;
import org.lwjgl.glfw.GLFWMonitorCallback;
import org.lwjgl.glfw.GLFWMonitorCallbackI;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallbackI;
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
import org.lwjgl.system.Callback;
import org.lwjgl.system.CallbackI;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.nativebridge.OverlayMouseButtonTracker;
import zip.nebula.client.ui.render.gpu.GlfwWindowStateTracker;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class GlfwCallbackRegistry {
   public static final GlfwCallbackRegistry INSTANCE = new GlfwCallbackRegistry();
   public static GlfwCallbackRegistry.StateData nestedState;
   public static final HashMap entryMap = new HashMap();
   public static final HashMap primaryEntryMap = new HashMap();
   public static final HashMap secondaryEntryMap = new HashMap();
   public static final HashMap alternateEntryMap = new HashMap();
   public static final HashMap fallbackEntryMap = new HashMap();
   public static final HashMap extendedEntryMap = new HashMap();
   public static final HashMap internalEntryMap = new HashMap();
   public static final HashMap directEntryMap = new HashMap();
   public static final HashMap cachedEntryMap = new HashMap();
   public static final HashMap resolvedEntryMap = new HashMap();
   public static final HashMap checkedEntryMap = new HashMap();

   public final void applyTimestamp(long longVal) {
      resolveGLFWFramebufferSizeCallback(longVal, null);
      resolveGLFWWindowPosCallback(longVal, null);
      resolveGLFWWindowSizeCallback(longVal, null);
      resolveGLFWWindowContentScaleCallback(longVal, null);
      resolveGLFWCursorPosCallback(longVal, null);
   }

   @JvmStatic
   public static final GLFWMonitorCallback resolveGLFWMonitorCallback(GLFWMonitorCallbackI glfwMonitorCallbackI) {
      INSTANCE.processTargetPrimary();
      GlfwCallbackRegistry.StateData stateData = nestedState;
      if (stateData != null) {
         GLFWMonitorCallbackI callbackI = (GLFWMonitorCallbackI)stateData.getCallbackI();
         stateData.setCallbackI(glfwMonitorCallbackI);
         GLFWMonitorCallback glfwMonitorCallback;
         if (callbackI != null) {
            glfwMonitorCallback = GLFWMonitorCallback.create(callbackI);
         } else {
            glfwMonitorCallback = null;
         }

         return glfwMonitorCallback;
      } else if (glfwMonitorCallbackI == null) {
         return GLFWMonitorCallback.createSafe(GLFW.nglfwSetMonitorCallback(0L));
      } else {
         stateData = new GlfwCallbackRegistry.StateData(glfwMonitorCallbackI);
         final GlfwCallbackRegistry.StateData captured1 = stateData;
         GLFWMonitorCallback glfwMonitorCallback2 = GLFWMonitorCallback.create(((org.lwjgl.glfw.GLFWMonitorCallbackI) (arg, idx) -> GlfwCallbackRegistry.processTarget(captured1, arg, idx)));
         stateData.setCallback(glfwMonitorCallback2);
         boolean flag = false;

         try {
            GLFWMonitorCallback glfwMonitorCallback3 = GLFWMonitorCallback.createSafe(GLFW.nglfwSetMonitorCallback(glfwMonitorCallback2.address()));
            nestedState = stateData;
            flag = true;
            return glfwMonitorCallback3;
         } finally {
            if (!flag) {
               glfwMonitorCallback2.free();
            }
         }
      }
   }

   @JvmStatic
   public static final GLFWKeyCallback resolveGLFWKeyCallback(long longVal, GLFWKeyCallbackI glfwKeyCallbackI) {
      return (GLFWKeyCallback)invokeWithDefaults(
         INSTANCE,
         entryMap,
         longVal,
         glfwKeyCallbackI,
         ((kotlin.jvm.functions.Function1) stateData -> GlfwCallbackRegistry.resolveGLFWKeyCallback((GlfwCallbackRegistry.StateData) stateData)),
         ((kotlin.jvm.functions.Function1) obj -> GLFWKeyCallback.createSafe((KotlinReflectBridge.unboxLong(obj)))),
         ((kotlin.jvm.functions.Function1) obj -> GLFWKeyCallback.create(((GLFWKeyCallbackI)obj))),
         ((kotlin.jvm.functions.Function2) (obj, obj2) -> GLFW.nglfwSetKeyCallback((KotlinReflectBridge.unboxLong(obj)), (KotlinReflectBridge.unboxLong(obj2)))),
         false,
         128,
         null
      );
   }

   @JvmStatic
   public static final GLFWCursorPosCallback resolveGLFWCursorPosCallback(long longVal, GLFWCursorPosCallbackI glfwCursorPosCallbackI) {
      return (GLFWCursorPosCallback)INSTANCE.resolveCallback(
         primaryEntryMap,
         longVal,
         glfwCursorPosCallbackI,
         ((kotlin.jvm.functions.Function1) stateData -> GlfwCallbackRegistry.resolveGLFWCursorPosCallback((GlfwCallbackRegistry.StateData) stateData)),
         ((kotlin.jvm.functions.Function1) obj -> GLFWCursorPosCallback.createSafe((KotlinReflectBridge.unboxLong(obj)))),
         ((kotlin.jvm.functions.Function1) obj -> GLFWCursorPosCallback.create(((GLFWCursorPosCallbackI)obj))),
         ((kotlin.jvm.functions.Function2) (obj, obj2) -> GLFW.nglfwSetCursorPosCallback((KotlinReflectBridge.unboxLong(obj)), (KotlinReflectBridge.unboxLong(obj2)))),
         true
      );
   }

   @JvmStatic
   public static final GLFWMouseButtonCallback resolveGLFWMouseButtonCallback(long longVal, GLFWMouseButtonCallbackI glfwMouseButtonCallbackI) {
      return (GLFWMouseButtonCallback)invokeWithDefaults(
         INSTANCE,
         secondaryEntryMap,
         longVal,
         glfwMouseButtonCallbackI,
         ((kotlin.jvm.functions.Function1) stateData -> GlfwCallbackRegistry.resolveGLFWMouseButtonCallback((GlfwCallbackRegistry.StateData) stateData)),
         ((kotlin.jvm.functions.Function1) obj -> GLFWMouseButtonCallback.createSafe((KotlinReflectBridge.unboxLong(obj)))),
         ((kotlin.jvm.functions.Function1) obj -> GLFWMouseButtonCallback.create(((GLFWMouseButtonCallbackI)obj))),
         ((kotlin.jvm.functions.Function2) (obj, obj2) -> GLFW.nglfwSetMouseButtonCallback((KotlinReflectBridge.unboxLong(obj)), (KotlinReflectBridge.unboxLong(obj2)))),
         false,
         128,
         null
      );
   }

   @JvmStatic
   public static final GLFWWindowCloseCallback resolveGLFWWindowCloseCallback(long longVal, GLFWWindowCloseCallbackI glfwWindowCloseCallbackI) {
      return (GLFWWindowCloseCallback)invokeWithDefaults(
         INSTANCE,
         alternateEntryMap,
         longVal,
         glfwWindowCloseCallbackI,
         ((kotlin.jvm.functions.Function1) stateData -> GlfwCallbackRegistry.resolveGLFWWindowCloseCallback((GlfwCallbackRegistry.StateData) stateData)),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowCloseCallback.createSafe((KotlinReflectBridge.unboxLong(obj)))),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowCloseCallback.create(((GLFWWindowCloseCallbackI)obj))),
         ((kotlin.jvm.functions.Function2) (obj, obj2) -> GLFW.nglfwSetWindowCloseCallback((KotlinReflectBridge.unboxLong(obj)), (KotlinReflectBridge.unboxLong(obj2)))),
         false,
         128,
         null
      );
   }

   @JvmStatic
   public static final GLFWFramebufferSizeCallback resolveGLFWFramebufferSizeCallback(long longVal, GLFWFramebufferSizeCallbackI glfwFramebufferSizeCallbackI) {
      return (GLFWFramebufferSizeCallback)INSTANCE.resolveCallback(
         fallbackEntryMap,
         longVal,
         glfwFramebufferSizeCallbackI,
         ((kotlin.jvm.functions.Function1) stateData -> GlfwCallbackRegistry.resolveGLFWFramebufferSizeCallback((GlfwCallbackRegistry.StateData) stateData)),
         ((kotlin.jvm.functions.Function1) obj -> GLFWFramebufferSizeCallback.createSafe((KotlinReflectBridge.unboxLong(obj)))),
         ((kotlin.jvm.functions.Function1) obj -> GLFWFramebufferSizeCallback.create(((GLFWFramebufferSizeCallbackI)obj))),
         ((kotlin.jvm.functions.Function2) (obj, obj2) -> GLFW.nglfwSetFramebufferSizeCallback((KotlinReflectBridge.unboxLong(obj)), (KotlinReflectBridge.unboxLong(obj2)))),
         true
      );
   }

   @JvmStatic
   public static final GLFWWindowPosCallback resolveGLFWWindowPosCallback(long longVal, GLFWWindowPosCallbackI glfwWindowPosCallbackI) {
      return (GLFWWindowPosCallback)INSTANCE.resolveCallback(
         extendedEntryMap,
         longVal,
         glfwWindowPosCallbackI,
         ((kotlin.jvm.functions.Function1) stateData -> GlfwCallbackRegistry.resolveGLFWWindowPosCallback((GlfwCallbackRegistry.StateData) stateData)),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowPosCallback.createSafe((KotlinReflectBridge.unboxLong(obj)))),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowPosCallback.create(((GLFWWindowPosCallbackI)obj))),
         ((kotlin.jvm.functions.Function2) (obj, obj2) -> GLFW.nglfwSetWindowPosCallback((KotlinReflectBridge.unboxLong(obj)), (KotlinReflectBridge.unboxLong(obj2)))),
         true
      );
   }

   @JvmStatic
   public static final GLFWWindowSizeCallback resolveGLFWWindowSizeCallback(long longVal, GLFWWindowSizeCallbackI glfwWindowSizeCallbackI) {
      return (GLFWWindowSizeCallback)INSTANCE.resolveCallback(
         internalEntryMap,
         longVal,
         glfwWindowSizeCallbackI,
         ((kotlin.jvm.functions.Function1) stateData -> GlfwCallbackRegistry.resolveGLFWWindowSizeCallback((GlfwCallbackRegistry.StateData) stateData)),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowSizeCallback.createSafe((KotlinReflectBridge.unboxLong(obj)))),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowSizeCallback.create(((GLFWWindowSizeCallbackI)obj))),
         ((kotlin.jvm.functions.Function2) (obj, obj2) -> GLFW.nglfwSetWindowSizeCallback((KotlinReflectBridge.unboxLong(obj)), (KotlinReflectBridge.unboxLong(obj2)))),
         true
      );
   }

   @JvmStatic
   public static final GLFWWindowContentScaleCallback resolveGLFWWindowContentScaleCallback(long longVal, GLFWWindowContentScaleCallbackI glfwWindowContentScaleCallbackI) {
      return (GLFWWindowContentScaleCallback)INSTANCE.resolveCallback(
         directEntryMap,
         longVal,
         glfwWindowContentScaleCallbackI,
         ((kotlin.jvm.functions.Function1) stateData -> GlfwCallbackRegistry.resolveGLFWWindowContentScaleCallback((GlfwCallbackRegistry.StateData) stateData)),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowContentScaleCallback.createSafe((KotlinReflectBridge.unboxLong(obj)))),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowContentScaleCallback.create(((GLFWWindowContentScaleCallbackI)obj))),
         ((kotlin.jvm.functions.Function2) (obj, obj2) -> GLFW.nglfwSetWindowContentScaleCallback((KotlinReflectBridge.unboxLong(obj)), (KotlinReflectBridge.unboxLong(obj2)))),
         true
      );
   }

   @JvmStatic
   public static final GLFWWindowFocusCallback resolveGLFWWindowFocusCallback(long longVal, GLFWWindowFocusCallbackI glfwWindowFocusCallbackI) {
      return (GLFWWindowFocusCallback)invokeWithDefaults(
         INSTANCE,
         cachedEntryMap,
         longVal,
         glfwWindowFocusCallbackI,
         ((kotlin.jvm.functions.Function1) stateData -> GlfwCallbackRegistry.resolveGLFWWindowFocusCallback((GlfwCallbackRegistry.StateData) stateData)),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowFocusCallback.createSafe((KotlinReflectBridge.unboxLong(obj)))),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowFocusCallback.create(((GLFWWindowFocusCallbackI)obj))),
         ((kotlin.jvm.functions.Function2) (obj, obj2) -> GLFW.nglfwSetWindowFocusCallback((KotlinReflectBridge.unboxLong(obj)), (KotlinReflectBridge.unboxLong(obj2)))),
         false,
         128,
         null
      );
   }

   @JvmStatic
   public static final GLFWCursorEnterCallback resolveGLFWCursorEnterCallback(long longVal, GLFWCursorEnterCallbackI glfwCursorEnterCallbackI) {
      return (GLFWCursorEnterCallback)invokeWithDefaults(
         INSTANCE,
         resolvedEntryMap,
         longVal,
         glfwCursorEnterCallbackI,
         ((kotlin.jvm.functions.Function1) stateData -> GlfwCallbackRegistry.resolveGLFWCursorEnterCallback((GlfwCallbackRegistry.StateData) stateData)),
         ((kotlin.jvm.functions.Function1) obj -> GLFWCursorEnterCallback.createSafe((KotlinReflectBridge.unboxLong(obj)))),
         ((kotlin.jvm.functions.Function1) obj -> GLFWCursorEnterCallback.create(((GLFWCursorEnterCallbackI)obj))),
         ((kotlin.jvm.functions.Function2) (obj, obj2) -> GLFW.nglfwSetCursorEnterCallback((KotlinReflectBridge.unboxLong(obj)), (KotlinReflectBridge.unboxLong(obj2)))),
         false,
         128,
         null
      );
   }

   @JvmStatic
   public static final GLFWWindowIconifyCallback resolveGLFWWindowIconifyCallback(long longVal, GLFWWindowIconifyCallbackI glfwWindowIconifyCallbackI) {
      return (GLFWWindowIconifyCallback)invokeWithDefaults(
         INSTANCE,
         checkedEntryMap,
         longVal,
         glfwWindowIconifyCallbackI,
         ((kotlin.jvm.functions.Function1) stateData -> GlfwCallbackRegistry.resolveGLFWWindowIconifyCallback((GlfwCallbackRegistry.StateData) stateData)),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowIconifyCallback.createSafe((KotlinReflectBridge.unboxLong(obj)))),
         ((kotlin.jvm.functions.Function1) obj -> GLFWWindowIconifyCallback.create(((GLFWWindowIconifyCallbackI)obj))),
         ((kotlin.jvm.functions.Function2) (obj, obj2) -> GLFW.nglfwSetWindowIconifyCallback((KotlinReflectBridge.unboxLong(obj)), (KotlinReflectBridge.unboxLong(obj2)))),
         false,
         128,
         null
      );
   }

   @JvmStatic
   public static final void processTimestamp(long longVal) {
      INSTANCE.processTargetPrimary();
      GlfwWindowStateTracker.INSTANCE.unregisterWindow(longVal);
      INSTANCE.removeLookupMap(entryMap, longVal);
      INSTANCE.removeLookupMap(primaryEntryMap, longVal);
      INSTANCE.removeLookupMap(secondaryEntryMap, longVal);
      INSTANCE.removeLookupMap(alternateEntryMap, longVal);
      INSTANCE.removeLookupMap(fallbackEntryMap, longVal);
      INSTANCE.removeLookupMap(extendedEntryMap, longVal);
      INSTANCE.removeLookupMap(internalEntryMap, longVal);
      INSTANCE.removeLookupMap(directEntryMap, longVal);
      INSTANCE.removeLookupMap(cachedEntryMap, longVal);
      INSTANCE.removeLookupMap(resolvedEntryMap, longVal);
      INSTANCE.removeLookupMap(checkedEntryMap, longVal);
   }

   @JvmStatic
   public static final void removeTimestamp(long longVal) {
      INSTANCE.processTargetPrimary();
      GlfwWindowStateTracker.INSTANCE.unregisterWindow(longVal);
      entryMap.remove(longVal);
      primaryEntryMap.remove(longVal);
      secondaryEntryMap.remove(longVal);
      alternateEntryMap.remove(longVal);
      fallbackEntryMap.remove(longVal);
      extendedEntryMap.remove(longVal);
      internalEntryMap.remove(longVal);
      directEntryMap.remove(longVal);
      cachedEntryMap.remove(longVal);
      resolvedEntryMap.remove(longVal);
      checkedEntryMap.remove(longVal);
   }

   @JvmStatic
   public static final void processTarget() {
      INSTANCE.processTargetPrimary();
      GlfwWindowStateTracker.INSTANCE.clearAllWindows();
      if (nestedState != null) {
         Callback callback = nestedState.getCallback();
         if (callback != null) {
            callback.free();
         }
      }

      nestedState = null;
      INSTANCE.processLookupMap(entryMap);
      INSTANCE.processLookupMap(primaryEntryMap);
      INSTANCE.processLookupMap(secondaryEntryMap);
      INSTANCE.processLookupMap(alternateEntryMap);
      INSTANCE.processLookupMap(fallbackEntryMap);
      INSTANCE.processLookupMap(extendedEntryMap);
      INSTANCE.processLookupMap(internalEntryMap);
      INSTANCE.processLookupMap(directEntryMap);
      INSTANCE.processLookupMap(cachedEntryMap);
      INSTANCE.processLookupMap(resolvedEntryMap);
      INSTANCE.processLookupMap(checkedEntryMap);
   }

   private Callback resolveCallback(Map map, long longVal, CallbackI callbackI, Function1 callback, Function1 callback2, Function1 callback3, Function2 block, boolean flag) {
      this.processTargetPrimary();
      GlfwCallbackRegistry.StateData stateData = (GlfwCallbackRegistry.StateData)map.get(longVal);
      if (stateData != null) {
         CallbackI callbackI2 = stateData.getCallbackI();
         stateData.setCallbackI(callbackI);
         return callbackI2 != null ? (Callback)callback3.invoke(callbackI2) : null;
      } else if (callbackI == null && !flag) {
         return (Callback)callback2.invoke(block.invoke(longVal, 0L));
      } else {
         stateData = new GlfwCallbackRegistry.StateData(callbackI);
         Callback callback4 = (Callback)callback.invoke(stateData);
         stateData.setCallback(callback4);
         boolean matched = false;

         try {
            Callback callback5 = (Callback)callback2.invoke(block.invoke(longVal, callback4.address()));
            map.put(longVal, stateData);
            matched = true;
            return callback5;
         } finally {
            if (!matched) {
               callback4.free();
            }
         }
      }
   }

   public static Callback invokeWithDefaults(
      GlfwCallbackRegistry glfwCallbackRegistry,
      Map map,
      long longVal,
      CallbackI callbackI,
      Function1 callback,
      Function1 callback2,
      Function1 callback3,
      Function2 block,
      boolean flag,
      int idx,
      Object obj
   ) {
      if ((idx & 128) != 0) {
         flag = false;
      }

      return glfwCallbackRegistry.resolveCallback(map, longVal, callbackI, callback, callback2, callback3, block, flag);
   }

   private void processTargetPrimary() {
      if (!ClientBootstrap.isReadyAlt()) {
         String str = "GLFW callback registry accessed outside the platform thread";
         throw new IllegalStateException(str.toString());
      }
   }

   private void removeLookupMap(Map map, long longVal) {
      GlfwCallbackRegistry.StateData stateData = (GlfwCallbackRegistry.StateData)map.remove(longVal);
      if (stateData != null) {
         Callback callback = stateData.getCallback();
         if (callback != null) {
            callback.free();
         }
      }
   }

   private void processLookupMap(Map map) {
      Iterable values = map.values();

      for (Object item : values) {
         GlfwCallbackRegistry.StateData stateData = (GlfwCallbackRegistry.StateData)item;
         stateData.getCallback().free();
      }

      map.clear();
   }

   public static final void processTarget(GlfwCallbackRegistry.StateData stateData, long longVal, int idx) {
      GLFWMonitorCallbackI callbackI = (GLFWMonitorCallbackI)stateData.getCallbackI();
      if (callbackI != null) {
         GLFWMonitorCallbackI glfwMonitorCallbackI = callbackI;
         ClientBootstrap.processGLFWMonitorCallbackI(glfwMonitorCallbackI, longVal, idx);
      }
   }

   public static final void processTarget(GlfwCallbackRegistry.StateData stateData, long longVal, int idx, int index, int offset, int step) {
      ClientBootstrap.processCountPrimary(idx, offset);
      GLFWKeyCallbackI callbackI = (GLFWKeyCallbackI)stateData.getCallbackI();
      if (callbackI != null) {
         callbackI.invoke(longVal, idx, index, offset, step);
      }
   }

   public static final GLFWKeyCallback resolveGLFWKeyCallback(GlfwCallbackRegistry.StateData stateData) {
      return GLFWKeyCallback.create(((org.lwjgl.glfw.GLFWKeyCallbackI) (arg, idx, index, offset, step) -> GlfwCallbackRegistry.processTarget(stateData, arg, idx, index, offset, step)));
   }

   public static final void processTarget(GlfwCallbackRegistry.StateData stateData, long longVal, double doubleVal, double doubleVal2) {
      GlfwWindowStateTracker.INSTANCE.onCursorPosChanged(longVal, doubleVal, doubleVal2);
      GLFWCursorPosCallbackI callbackI = (GLFWCursorPosCallbackI)stateData.getCallbackI();
      if (callbackI != null) {
         GLFWCursorPosCallbackI glfwCursorPosCallbackI = callbackI;
         ClientBootstrap.processGLFWCursorPosCallbackI(glfwCursorPosCallbackI, longVal, doubleVal, doubleVal2);
      }
   }

   public static final GLFWCursorPosCallback resolveGLFWCursorPosCallback(GlfwCallbackRegistry.StateData stateData) {
      return GLFWCursorPosCallback.create(((org.lwjgl.glfw.GLFWCursorPosCallbackI) (arg, doubleVal, doubleVal2) -> GlfwCallbackRegistry.processTarget(stateData, arg, doubleVal, doubleVal2)));
   }

   public static final void processTarget(GlfwCallbackRegistry.StateData stateData, long longVal, int idx, int index, int offset) {
      if (!OverlayMouseButtonTracker.onMouseButtonEvent(longVal, idx, index)) {
         ClientBootstrap.processCountSecondary(idx, index);
         GLFWMouseButtonCallbackI callbackI = (GLFWMouseButtonCallbackI)stateData.getCallbackI();
         if (callbackI != null) {
            callbackI.invoke(longVal, idx, index, offset);
         }
      }
   }

   public static final GLFWMouseButtonCallback resolveGLFWMouseButtonCallback(GlfwCallbackRegistry.StateData stateData) {
      return GLFWMouseButtonCallback.create(((org.lwjgl.glfw.GLFWMouseButtonCallbackI) (arg, idx, index, offset) -> GlfwCallbackRegistry.processTarget(stateData, arg, idx, index, offset)));
   }

   public static final void processTarget(GlfwCallbackRegistry.StateData stateData, long longVal) {
      GLFWWindowCloseCallbackI callbackI = (GLFWWindowCloseCallbackI)stateData.getCallbackI();
      if (callbackI != null) {
         GLFWWindowCloseCallbackI glfwWindowCloseCallbackI = callbackI;
         ClientBootstrap.processGLFWWindowCloseCallbackI(glfwWindowCloseCallbackI, longVal);
      }
   }

   public static final GLFWWindowCloseCallback resolveGLFWWindowCloseCallback(GlfwCallbackRegistry.StateData stateData) {
      return GLFWWindowCloseCallback.create(((org.lwjgl.glfw.GLFWWindowCloseCallbackI) arg -> GlfwCallbackRegistry.processTarget(stateData, arg)));
   }

   public static final void processTargetAlt(GlfwCallbackRegistry.StateData stateData, long longVal, int idx, int index) {
      GlfwWindowStateTracker.INSTANCE.onWindowPosChanged(longVal, idx, index);
      GLFWFramebufferSizeCallbackI callbackI = (GLFWFramebufferSizeCallbackI)stateData.getCallbackI();
      if (callbackI != null) {
         GLFWFramebufferSizeCallbackI glfwFramebufferSizeCallbackI = callbackI;
         ClientBootstrap.processGLFWFramebufferSizeCallbackI(glfwFramebufferSizeCallbackI, longVal, idx, index);
      }
   }

   public static final GLFWFramebufferSizeCallback resolveGLFWFramebufferSizeCallback(GlfwCallbackRegistry.StateData stateData) {
      return GLFWFramebufferSizeCallback.create(((org.lwjgl.glfw.GLFWFramebufferSizeCallbackI) (arg, idx, index) -> GlfwCallbackRegistry.processTargetAlt(stateData, arg, idx, index)));
   }

   public static final void processTargetPrimary(GlfwCallbackRegistry.StateData stateData, long longVal, int idx, int index) {
      GlfwWindowStateTracker.INSTANCE.onFramebufferSizeChanged(longVal, idx, index);
      GLFWWindowPosCallbackI callbackI = (GLFWWindowPosCallbackI)stateData.getCallbackI();
      if (callbackI != null) {
         GLFWWindowPosCallbackI glfwWindowPosCallbackI = callbackI;
         ClientBootstrap.processGLFWWindowPosCallbackI(glfwWindowPosCallbackI, longVal, idx, index);
      }
   }

   public static final GLFWWindowPosCallback resolveGLFWWindowPosCallback(GlfwCallbackRegistry.StateData stateData) {
      return GLFWWindowPosCallback.create(((org.lwjgl.glfw.GLFWWindowPosCallbackI) (arg, idx, index) -> GlfwCallbackRegistry.processTargetPrimary(stateData, arg, idx, index)));
   }

   public static final void processTargetSecondary(GlfwCallbackRegistry.StateData stateData, long longVal, int idx, int index) {
      GlfwWindowStateTracker.INSTANCE.onWindowSizeChanged(longVal, idx, index);
      GLFWWindowSizeCallbackI callbackI = (GLFWWindowSizeCallbackI)stateData.getCallbackI();
      if (callbackI != null) {
         GLFWWindowSizeCallbackI glfwWindowSizeCallbackI = callbackI;
         ClientBootstrap.processGLFWWindowSizeCallbackI(glfwWindowSizeCallbackI, longVal, idx, index);
      }
   }

   public static final GLFWWindowSizeCallback resolveGLFWWindowSizeCallback(GlfwCallbackRegistry.StateData stateData) {
      return GLFWWindowSizeCallback.create(((org.lwjgl.glfw.GLFWWindowSizeCallbackI) (arg, idx, index) -> GlfwCallbackRegistry.processTargetSecondary(stateData, arg, idx, index)));
   }

   public static final void processGLFWWindowContentScaleCallbackI(GLFWWindowContentScaleCallbackI glfwWindowContentScaleCallbackI, long longVal, float floatVal, float floatVal2) {
      glfwWindowContentScaleCallbackI.invoke(longVal, floatVal, floatVal2);
   }

   public static final void processTargetExtra(GlfwCallbackRegistry.StateData stateData, long longVal, float floatVal, float floatVal2) {
      GlfwWindowStateTracker.INSTANCE.onContentScaleChanged(longVal, floatVal, floatVal2);
      GLFWWindowContentScaleCallbackI callbackI = (GLFWWindowContentScaleCallbackI)stateData.getCallbackI();
      if (callbackI != null) {
         GLFWWindowContentScaleCallbackI glfwWindowContentScaleCallbackI = callbackI;
         ClientBootstrap.processTask(((Runnable) () -> GlfwCallbackRegistry.processGLFWWindowContentScaleCallbackI(glfwWindowContentScaleCallbackI, longVal, floatVal, floatVal2)));
      }
   }

   public static final GLFWWindowContentScaleCallback resolveGLFWWindowContentScaleCallback(GlfwCallbackRegistry.StateData stateData) {
      return GLFWWindowContentScaleCallback.create(((org.lwjgl.glfw.GLFWWindowContentScaleCallbackI) (arg, floatVal, floatVal2) -> GlfwCallbackRegistry.processTargetExtra(stateData, arg, floatVal, floatVal2)));
   }

   public static final void processTargetAlt(GlfwCallbackRegistry.StateData stateData, long longVal, boolean flag) {
      ClientBootstrap.processEnabled(flag);
      GLFWWindowFocusCallbackI callbackI = (GLFWWindowFocusCallbackI)stateData.getCallbackI();
      if (callbackI != null) {
         GLFWWindowFocusCallbackI glfwWindowFocusCallbackI = callbackI;
         ClientBootstrap.processGLFWWindowFocusCallbackI(glfwWindowFocusCallbackI, longVal, flag);
      }
   }

   public static final GLFWWindowFocusCallback resolveGLFWWindowFocusCallback(GlfwCallbackRegistry.StateData stateData) {
      return GLFWWindowFocusCallback.create(((org.lwjgl.glfw.GLFWWindowFocusCallbackI) (arg, flag) -> GlfwCallbackRegistry.processTargetAlt(stateData, arg, flag)));
   }

   public static final void processTargetPrimary(GlfwCallbackRegistry.StateData stateData, long longVal, boolean flag) {
      GLFWCursorEnterCallbackI callbackI = (GLFWCursorEnterCallbackI)stateData.getCallbackI();
      if (callbackI != null) {
         GLFWCursorEnterCallbackI glfwCursorEnterCallbackI = callbackI;
         ClientBootstrap.processGLFWCursorEnterCallbackI(glfwCursorEnterCallbackI, longVal, flag);
      }
   }

   public static final GLFWCursorEnterCallback resolveGLFWCursorEnterCallback(GlfwCallbackRegistry.StateData stateData) {
      return GLFWCursorEnterCallback.create(((org.lwjgl.glfw.GLFWCursorEnterCallbackI) (arg, flag) -> GlfwCallbackRegistry.processTargetPrimary(stateData, arg, flag)));
   }

   public static final void processTargetSecondary(GlfwCallbackRegistry.StateData stateData, long longVal, boolean flag) {
      ClientBootstrap.processEnabledPrimary(flag);
      GLFWWindowIconifyCallbackI callbackI = (GLFWWindowIconifyCallbackI)stateData.getCallbackI();
      if (callbackI != null) {
         GLFWWindowIconifyCallbackI glfwWindowIconifyCallbackI = callbackI;
         ClientBootstrap.processGLFWWindowIconifyCallbackI(glfwWindowIconifyCallbackI, longVal, flag);
      }
   }

   public static final GLFWWindowIconifyCallback resolveGLFWWindowIconifyCallback(GlfwCallbackRegistry.StateData stateData) {
      return GLFWWindowIconifyCallback.create(((org.lwjgl.glfw.GLFWWindowIconifyCallbackI) (arg, flag) -> GlfwCallbackRegistry.processTargetSecondary(stateData, arg, flag)));
   }
































   public static final class StateData {
      public volatile CallbackI callbackI;
      public Callback callback;

      public StateData(CallbackI callbackI2) {
         this.callbackI = callbackI2;
      }

      public final CallbackI getCallbackI() {
         return this.callbackI;
      }

      public final void setCallbackI(CallbackI callbackI2) {
         this.callbackI = callbackI2;
      }

      public final Callback getCallback() {
         return this.callback != null ? this.callback : null;
      }

      public final void setCallback(Callback callback2) {
         this.callback = callback2;
      }
   }


}
