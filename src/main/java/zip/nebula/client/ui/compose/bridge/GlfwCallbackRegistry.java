package zip.nebula.client.ui.compose.bridge;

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
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class GlfwCallbackRegistry {
    public static final GlfwCallbackRegistry INSTANCE = new GlfwCallbackRegistry();
    public static StateData nestedState;
    public static final HashMap<Long, StateData> entryMap = new HashMap<>();
    public static final HashMap<Long, StateData> primaryEntryMap = new HashMap<>();
    public static final HashMap<Long, StateData> secondaryEntryMap = new HashMap<>();
    public static final HashMap<Long, StateData> alternateEntryMap = new HashMap<>();
    public static final HashMap<Long, StateData> fallbackEntryMap = new HashMap<>();
    public static final HashMap<Long, StateData> extendedEntryMap = new HashMap<>();
    public static final HashMap<Long, StateData> internalEntryMap = new HashMap<>();
    public static final HashMap<Long, StateData> directEntryMap = new HashMap<>();
    public static final HashMap<Long, StateData> cachedEntryMap = new HashMap<>();
    public static final HashMap<Long, StateData> resolvedEntryMap = new HashMap<>();
    public static final HashMap<Long, StateData> checkedEntryMap = new HashMap<>();

    private GlfwCallbackRegistry() {
    }

    public void applyTimestamp(long windowHandle) {
        resolveGLFWFramebufferSizeCallback(windowHandle, null);
        resolveGLFWWindowPosCallback(windowHandle, null);
        resolveGLFWWindowSizeCallback(windowHandle, null);
        resolveGLFWWindowContentScaleCallback(windowHandle, null);
        resolveGLFWCursorPosCallback(windowHandle, null);
    }

    @JvmStatic
    public static GLFWMonitorCallback resolveGLFWMonitorCallback(GLFWMonitorCallbackI delegate) {
        INSTANCE.ensurePlatformThread();
        StateData existing = nestedState;
        if (existing != null) {
            GLFWMonitorCallbackI previous = (GLFWMonitorCallbackI) existing.getCallbackI();
            existing.setCallbackI(delegate);
            return previous != null ? GLFWMonitorCallback.create(previous) : null;
        }
        if (delegate == null) {
            return GLFWMonitorCallback.createSafe(GLFW.nglfwSetMonitorCallback(0L));
        }

        StateData created = new StateData(delegate);
        GLFWMonitorCallback nativeCallback = GLFWMonitorCallback.create(
            (monitor, event) -> processTarget(created, monitor, event)
        );
        created.setCallback(nativeCallback);
        boolean registered = false;
        try {
            GLFWMonitorCallback previousCallback = GLFWMonitorCallback.createSafe(
                GLFW.nglfwSetMonitorCallback(nativeCallback.address())
            );
            nestedState = created;
            registered = true;
            return previousCallback;
        } finally {
            if (!registered) {
                nativeCallback.free();
            }
        }
    }

    @JvmStatic
    public static GLFWKeyCallback resolveGLFWKeyCallback(long window, GLFWKeyCallbackI delegate) {
        return (GLFWKeyCallback) invokeWithDefaults(
            INSTANCE,
            entryMap,
            window,
            delegate,
            stateData -> resolveGLFWKeyCallback((StateData) stateData),
            addr -> GLFWKeyCallback.createSafe(KotlinReflectBridge.unboxLong(addr)),
            cb -> GLFWKeyCallback.create((GLFWKeyCallbackI) cb),
            (win, addr) -> GLFW.nglfwSetKeyCallback(KotlinReflectBridge.unboxLong(win), KotlinReflectBridge.unboxLong(addr)),
            false,
            128,
            null
        );
    }

    @JvmStatic
    public static GLFWCursorPosCallback resolveGLFWCursorPosCallback(long window, GLFWCursorPosCallbackI delegate) {
        return (GLFWCursorPosCallback) INSTANCE.resolveCallback(
            primaryEntryMap,
            window,
            delegate,
            stateData -> resolveGLFWCursorPosCallback((StateData) stateData),
            addr -> GLFWCursorPosCallback.createSafe(KotlinReflectBridge.unboxLong(addr)),
            cb -> GLFWCursorPosCallback.create((GLFWCursorPosCallbackI) cb),
            (win, addr) -> GLFW.nglfwSetCursorPosCallback(KotlinReflectBridge.unboxLong(win), KotlinReflectBridge.unboxLong(addr)),
            true
        );
    }

    @JvmStatic
    public static GLFWMouseButtonCallback resolveGLFWMouseButtonCallback(long window, GLFWMouseButtonCallbackI delegate) {
        return (GLFWMouseButtonCallback) invokeWithDefaults(
            INSTANCE,
            secondaryEntryMap,
            window,
            delegate,
            stateData -> resolveGLFWMouseButtonCallback((StateData) stateData),
            addr -> GLFWMouseButtonCallback.createSafe(KotlinReflectBridge.unboxLong(addr)),
            cb -> GLFWMouseButtonCallback.create((GLFWMouseButtonCallbackI) cb),
            (win, addr) -> GLFW.nglfwSetMouseButtonCallback(KotlinReflectBridge.unboxLong(win), KotlinReflectBridge.unboxLong(addr)),
            false,
            128,
            null
        );
    }

    @JvmStatic
    public static GLFWWindowCloseCallback resolveGLFWWindowCloseCallback(long window, GLFWWindowCloseCallbackI delegate) {
        return (GLFWWindowCloseCallback) invokeWithDefaults(
            INSTANCE,
            alternateEntryMap,
            window,
            delegate,
            stateData -> resolveGLFWWindowCloseCallback((StateData) stateData),
            addr -> GLFWWindowCloseCallback.createSafe(KotlinReflectBridge.unboxLong(addr)),
            cb -> GLFWWindowCloseCallback.create((GLFWWindowCloseCallbackI) cb),
            (win, addr) -> GLFW.nglfwSetWindowCloseCallback(KotlinReflectBridge.unboxLong(win), KotlinReflectBridge.unboxLong(addr)),
            false,
            128,
            null
        );
    }

    @JvmStatic
    public static GLFWFramebufferSizeCallback resolveGLFWFramebufferSizeCallback(
        long window,
        GLFWFramebufferSizeCallbackI delegate
    ) {
        return (GLFWFramebufferSizeCallback) INSTANCE.resolveCallback(
            fallbackEntryMap,
            window,
            delegate,
            stateData -> resolveGLFWFramebufferSizeCallback((StateData) stateData),
            addr -> GLFWFramebufferSizeCallback.createSafe(KotlinReflectBridge.unboxLong(addr)),
            cb -> GLFWFramebufferSizeCallback.create((GLFWFramebufferSizeCallbackI) cb),
            (win, addr) -> GLFW.nglfwSetFramebufferSizeCallback(KotlinReflectBridge.unboxLong(win), KotlinReflectBridge.unboxLong(addr)),
            true
        );
    }

    @JvmStatic
    public static GLFWWindowPosCallback resolveGLFWWindowPosCallback(long window, GLFWWindowPosCallbackI delegate) {
        return (GLFWWindowPosCallback) INSTANCE.resolveCallback(
            extendedEntryMap,
            window,
            delegate,
            stateData -> resolveGLFWWindowPosCallback((StateData) stateData),
            addr -> GLFWWindowPosCallback.createSafe(KotlinReflectBridge.unboxLong(addr)),
            cb -> GLFWWindowPosCallback.create((GLFWWindowPosCallbackI) cb),
            (win, addr) -> GLFW.nglfwSetWindowPosCallback(KotlinReflectBridge.unboxLong(win), KotlinReflectBridge.unboxLong(addr)),
            true
        );
    }

    @JvmStatic
    public static GLFWWindowSizeCallback resolveGLFWWindowSizeCallback(long window, GLFWWindowSizeCallbackI delegate) {
        return (GLFWWindowSizeCallback) INSTANCE.resolveCallback(
            internalEntryMap,
            window,
            delegate,
            stateData -> resolveGLFWWindowSizeCallback((StateData) stateData),
            addr -> GLFWWindowSizeCallback.createSafe(KotlinReflectBridge.unboxLong(addr)),
            cb -> GLFWWindowSizeCallback.create((GLFWWindowSizeCallbackI) cb),
            (win, addr) -> GLFW.nglfwSetWindowSizeCallback(KotlinReflectBridge.unboxLong(win), KotlinReflectBridge.unboxLong(addr)),
            true
        );
    }

    @JvmStatic
    public static GLFWWindowContentScaleCallback resolveGLFWWindowContentScaleCallback(
        long window,
        GLFWWindowContentScaleCallbackI delegate
    ) {
        return (GLFWWindowContentScaleCallback) INSTANCE.resolveCallback(
            directEntryMap,
            window,
            delegate,
            stateData -> resolveGLFWWindowContentScaleCallback((StateData) stateData),
            addr -> GLFWWindowContentScaleCallback.createSafe(KotlinReflectBridge.unboxLong(addr)),
            cb -> GLFWWindowContentScaleCallback.create((GLFWWindowContentScaleCallbackI) cb),
            (win, addr) -> GLFW.nglfwSetWindowContentScaleCallback(KotlinReflectBridge.unboxLong(win), KotlinReflectBridge.unboxLong(addr)),
            true
        );
    }

    @JvmStatic
    public static GLFWWindowFocusCallback resolveGLFWWindowFocusCallback(long window, GLFWWindowFocusCallbackI delegate) {
        return (GLFWWindowFocusCallback) invokeWithDefaults(
            INSTANCE,
            cachedEntryMap,
            window,
            delegate,
            stateData -> resolveGLFWWindowFocusCallback((StateData) stateData),
            addr -> GLFWWindowFocusCallback.createSafe(KotlinReflectBridge.unboxLong(addr)),
            cb -> GLFWWindowFocusCallback.create((GLFWWindowFocusCallbackI) cb),
            (win, addr) -> GLFW.nglfwSetWindowFocusCallback(KotlinReflectBridge.unboxLong(win), KotlinReflectBridge.unboxLong(addr)),
            false,
            128,
            null
        );
    }

    @JvmStatic
    public static GLFWCursorEnterCallback resolveGLFWCursorEnterCallback(long window, GLFWCursorEnterCallbackI delegate) {
        return (GLFWCursorEnterCallback) invokeWithDefaults(
            INSTANCE,
            resolvedEntryMap,
            window,
            delegate,
            stateData -> resolveGLFWCursorEnterCallback((StateData) stateData),
            addr -> GLFWCursorEnterCallback.createSafe(KotlinReflectBridge.unboxLong(addr)),
            cb -> GLFWCursorEnterCallback.create((GLFWCursorEnterCallbackI) cb),
            (win, addr) -> GLFW.nglfwSetCursorEnterCallback(KotlinReflectBridge.unboxLong(win), KotlinReflectBridge.unboxLong(addr)),
            false,
            128,
            null
        );
    }

    @JvmStatic
    public static GLFWWindowIconifyCallback resolveGLFWWindowIconifyCallback(long window, GLFWWindowIconifyCallbackI delegate) {
        return (GLFWWindowIconifyCallback) invokeWithDefaults(
            INSTANCE,
            checkedEntryMap,
            window,
            delegate,
            stateData -> resolveGLFWWindowIconifyCallback((StateData) stateData),
            addr -> GLFWWindowIconifyCallback.createSafe(KotlinReflectBridge.unboxLong(addr)),
            cb -> GLFWWindowIconifyCallback.create((GLFWWindowIconifyCallbackI) cb),
            (win, addr) -> GLFW.nglfwSetWindowIconifyCallback(KotlinReflectBridge.unboxLong(win), KotlinReflectBridge.unboxLong(addr)),
            false,
            128,
            null
        );
    }

    @JvmStatic
    public static void processTimestamp(long windowHandle) {
        INSTANCE.ensurePlatformThread();
        GlfwWindowStateTracker.INSTANCE.unregisterWindow(windowHandle);
        INSTANCE.removeAndFreeCallback(entryMap, windowHandle);
        INSTANCE.removeAndFreeCallback(primaryEntryMap, windowHandle);
        INSTANCE.removeAndFreeCallback(secondaryEntryMap, windowHandle);
        INSTANCE.removeAndFreeCallback(alternateEntryMap, windowHandle);
        INSTANCE.removeAndFreeCallback(fallbackEntryMap, windowHandle);
        INSTANCE.removeAndFreeCallback(extendedEntryMap, windowHandle);
        INSTANCE.removeAndFreeCallback(internalEntryMap, windowHandle);
        INSTANCE.removeAndFreeCallback(directEntryMap, windowHandle);
        INSTANCE.removeAndFreeCallback(cachedEntryMap, windowHandle);
        INSTANCE.removeAndFreeCallback(resolvedEntryMap, windowHandle);
        INSTANCE.removeAndFreeCallback(checkedEntryMap, windowHandle);
    }

    @JvmStatic
    public static void removeTimestamp(long windowHandle) {
        INSTANCE.ensurePlatformThread();
        GlfwWindowStateTracker.INSTANCE.unregisterWindow(windowHandle);
        entryMap.remove(windowHandle);
        primaryEntryMap.remove(windowHandle);
        secondaryEntryMap.remove(windowHandle);
        alternateEntryMap.remove(windowHandle);
        fallbackEntryMap.remove(windowHandle);
        extendedEntryMap.remove(windowHandle);
        internalEntryMap.remove(windowHandle);
        directEntryMap.remove(windowHandle);
        cachedEntryMap.remove(windowHandle);
        resolvedEntryMap.remove(windowHandle);
        checkedEntryMap.remove(windowHandle);
    }

    @JvmStatic
    public static void processTarget() {
        INSTANCE.ensurePlatformThread();
        GlfwWindowStateTracker.INSTANCE.clearAllWindows();
        if (nestedState != null) {
            Callback monitorCallback = nestedState.getCallback();
            if (monitorCallback != null) {
                monitorCallback.free();
            }
        }
        nestedState = null;

        INSTANCE.freeAllCallbacks(entryMap);
        INSTANCE.freeAllCallbacks(primaryEntryMap);
        INSTANCE.freeAllCallbacks(secondaryEntryMap);
        INSTANCE.freeAllCallbacks(alternateEntryMap);
        INSTANCE.freeAllCallbacks(fallbackEntryMap);
        INSTANCE.freeAllCallbacks(extendedEntryMap);
        INSTANCE.freeAllCallbacks(internalEntryMap);
        INSTANCE.freeAllCallbacks(directEntryMap);
        INSTANCE.freeAllCallbacks(cachedEntryMap);
        INSTANCE.freeAllCallbacks(resolvedEntryMap);
        INSTANCE.freeAllCallbacks(checkedEntryMap);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Callback resolveCallback(
        Map map,
        long windowHandle,
        CallbackI delegate,
        Function1 wrapperFactory,
        Function1 safePointerFactory,
        Function1 previousAdapterFactory,
        Function2 nativeSetter,
        boolean installEvenWhenNull
    ) {
        this.ensurePlatformThread();
        StateData stateData = (StateData) map.get(windowHandle);
        if (stateData != null) {
            CallbackI previous = stateData.getCallbackI();
            stateData.setCallbackI(delegate);
            return previous != null ? (Callback) previousAdapterFactory.invoke(previous) : null;
        }
        if (delegate == null && !installEvenWhenNull) {
            return (Callback) safePointerFactory.invoke(nativeSetter.invoke(windowHandle, 0L));
        }

        StateData created = new StateData(delegate);
        Callback nativeCallback = (Callback) wrapperFactory.invoke(created);
        created.setCallback(nativeCallback);
        boolean registered = false;
        try {
            Callback previous = (Callback) safePointerFactory.invoke(
                nativeSetter.invoke(windowHandle, nativeCallback.address())
            );
            map.put(windowHandle, created);
            registered = true;
            return previous;
        } finally {
            if (!registered) {
                nativeCallback.free();
            }
        }
    }

    @SuppressWarnings("rawtypes")
    public static Callback invokeWithDefaults(
        GlfwCallbackRegistry registry,
        Map map,
        long windowHandle,
        CallbackI delegate,
        Function1 wrapperFactory,
        Function1 safePointerFactory,
        Function1 previousAdapterFactory,
        Function2 nativeSetter,
        boolean installEvenWhenNull,
        int defaultMask,
        Object marker
    ) {
        if ((defaultMask & 128) != 0) {
            installEvenWhenNull = false;
        }
        return registry.resolveCallback(
            map,
            windowHandle,
            delegate,
            wrapperFactory,
            safePointerFactory,
            previousAdapterFactory,
            nativeSetter,
            installEvenWhenNull
        );
    }

    private void ensurePlatformThread() {
        if (!ClientBootstrap.isReadyAlt()) {
            throw new IllegalStateException("GLFW callback registry accessed outside the platform thread");
        }
    }

    private void removeAndFreeCallback(Map<Long, StateData> map, long windowHandle) {
        StateData removed = map.remove(windowHandle);
        if (removed != null) {
            Callback callback = removed.getCallback();
            if (callback != null) {
                callback.free();
            }
        }
    }

    private void freeAllCallbacks(Map<Long, StateData> map) {
        for (StateData stateData : map.values()) {
            Callback callback = stateData.getCallback();
            if (callback != null) {
                callback.free();
            }
        }
        map.clear();
    }

    public static void processTarget(StateData stateData, long monitor, int event) {
        GLFWMonitorCallbackI delegate = (GLFWMonitorCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            ClientBootstrap.processGLFWMonitorCallbackI(delegate, monitor, event);
        }
    }

    public static void processTarget(StateData stateData, long window, int key, int scancode, int action, int mods) {
        ClientBootstrap.processCountPrimary(key, action);
        GLFWKeyCallbackI delegate = (GLFWKeyCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            delegate.invoke(window, key, scancode, action, mods);
        }
    }

    public static GLFWKeyCallback resolveGLFWKeyCallback(StateData stateData) {
        return GLFWKeyCallback.create(
            (window, key, scancode, action, mods) -> processTarget(stateData, window, key, scancode, action, mods)
        );
    }

    public static void processTarget(StateData stateData, long window, double xpos, double ypos) {
        GlfwWindowStateTracker.INSTANCE.onCursorPosChanged(window, xpos, ypos);
        GLFWCursorPosCallbackI delegate = (GLFWCursorPosCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            ClientBootstrap.processGLFWCursorPosCallbackI(delegate, window, xpos, ypos);
        }
    }

    public static GLFWCursorPosCallback resolveGLFWCursorPosCallback(StateData stateData) {
        return GLFWCursorPosCallback.create((window, xpos, ypos) -> processTarget(stateData, window, xpos, ypos));
    }

    public static void processTarget(StateData stateData, long window, int button, int action, int mods) {
        if (OverlayMouseButtonTracker.onMouseButtonEvent(window, button, action)) {
            return;
        }
        ClientBootstrap.processCountSecondary(button, action);
        GLFWMouseButtonCallbackI delegate = (GLFWMouseButtonCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            delegate.invoke(window, button, action, mods);
        }
    }

    public static GLFWMouseButtonCallback resolveGLFWMouseButtonCallback(StateData stateData) {
        return GLFWMouseButtonCallback.create(
            (window, button, action, mods) -> processTarget(stateData, window, button, action, mods)
        );
    }

    public static void processTarget(StateData stateData, long window) {
        GLFWWindowCloseCallbackI delegate = (GLFWWindowCloseCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            ClientBootstrap.processGLFWWindowCloseCallbackI(delegate, window);
        }
    }

    public static GLFWWindowCloseCallback resolveGLFWWindowCloseCallback(StateData stateData) {
        return GLFWWindowCloseCallback.create(window -> processTarget(stateData, window));
    }

    public static void processTargetAlt(StateData stateData, long window, int width, int height) {
        GlfwWindowStateTracker.INSTANCE.onWindowPosChanged(window, width, height);
        GLFWFramebufferSizeCallbackI delegate = (GLFWFramebufferSizeCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            ClientBootstrap.processGLFWFramebufferSizeCallbackI(delegate, window, width, height);
        }
    }

    public static GLFWFramebufferSizeCallback resolveGLFWFramebufferSizeCallback(StateData stateData) {
        return GLFWFramebufferSizeCallback.create((window, width, height) -> processTargetAlt(stateData, window, width, height));
    }

    public static void processTargetPrimary(StateData stateData, long window, int xpos, int ypos) {
        GlfwWindowStateTracker.INSTANCE.onFramebufferSizeChanged(window, xpos, ypos);
        GLFWWindowPosCallbackI delegate = (GLFWWindowPosCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            ClientBootstrap.processGLFWWindowPosCallbackI(delegate, window, xpos, ypos);
        }
    }

    public static GLFWWindowPosCallback resolveGLFWWindowPosCallback(StateData stateData) {
        return GLFWWindowPosCallback.create((window, xpos, ypos) -> processTargetPrimary(stateData, window, xpos, ypos));
    }

    public static void processTargetSecondary(StateData stateData, long window, int width, int height) {
        GlfwWindowStateTracker.INSTANCE.onWindowSizeChanged(window, width, height);
        GLFWWindowSizeCallbackI delegate = (GLFWWindowSizeCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            ClientBootstrap.processGLFWWindowSizeCallbackI(delegate, window, width, height);
        }
    }

    public static GLFWWindowSizeCallback resolveGLFWWindowSizeCallback(StateData stateData) {
        return GLFWWindowSizeCallback.create((window, width, height) -> processTargetSecondary(stateData, window, width, height));
    }

    public static void processGLFWWindowContentScaleCallbackI(
        GLFWWindowContentScaleCallbackI delegate,
        long window,
        float xscale,
        float yscale
    ) {
        delegate.invoke(window, xscale, yscale);
    }

    public static void processTargetExtra(StateData stateData, long window, float xscale, float yscale) {
        GlfwWindowStateTracker.INSTANCE.onContentScaleChanged(window, xscale, yscale);
        GLFWWindowContentScaleCallbackI delegate = (GLFWWindowContentScaleCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            ClientBootstrap.processTask(() -> processGLFWWindowContentScaleCallbackI(delegate, window, xscale, yscale));
        }
    }

    public static GLFWWindowContentScaleCallback resolveGLFWWindowContentScaleCallback(StateData stateData) {
        return GLFWWindowContentScaleCallback.create(
            (window, xscale, yscale) -> processTargetExtra(stateData, window, xscale, yscale)
        );
    }

    public static void processTargetAlt(StateData stateData, long window, boolean focused) {
        ClientBootstrap.processEnabled(focused);
        GLFWWindowFocusCallbackI delegate = (GLFWWindowFocusCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            ClientBootstrap.processGLFWWindowFocusCallbackI(delegate, window, focused);
        }
    }

    public static GLFWWindowFocusCallback resolveGLFWWindowFocusCallback(StateData stateData) {
        return GLFWWindowFocusCallback.create((window, focused) -> processTargetAlt(stateData, window, focused));
    }

    public static void processTargetPrimary(StateData stateData, long window, boolean entered) {
        GLFWCursorEnterCallbackI delegate = (GLFWCursorEnterCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            ClientBootstrap.processGLFWCursorEnterCallbackI(delegate, window, entered);
        }
    }

    public static GLFWCursorEnterCallback resolveGLFWCursorEnterCallback(StateData stateData) {
        return GLFWCursorEnterCallback.create((window, entered) -> processTargetPrimary(stateData, window, entered));
    }

    public static void processTargetSecondary(StateData stateData, long window, boolean iconified) {
        ClientBootstrap.processEnabledPrimary(iconified);
        GLFWWindowIconifyCallbackI delegate = (GLFWWindowIconifyCallbackI) stateData.getCallbackI();
        if (delegate != null) {
            ClientBootstrap.processGLFWWindowIconifyCallbackI(delegate, window, iconified);
        }
    }

    public static GLFWWindowIconifyCallback resolveGLFWWindowIconifyCallback(StateData stateData) {
        return GLFWWindowIconifyCallback.create((window, iconified) -> processTargetSecondary(stateData, window, iconified));
    }

    public static final class StateData {
        public volatile CallbackI callbackI;
        public Callback callback;

        public StateData(CallbackI callbackI) {
            this.callbackI = callbackI;
        }

        public CallbackI getCallbackI() {
            return this.callbackI;
        }

        public void setCallbackI(CallbackI callbackI) {
            this.callbackI = callbackI;
        }

        public Callback getCallback() {
            return this.callback;
        }

        public void setCallback(Callback callback) {
            this.callback = callback;
        }
    }
}
