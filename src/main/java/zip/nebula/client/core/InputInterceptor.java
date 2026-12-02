package zip.nebula.client.core;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.ChatComponent.ChatMethod;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import zip.nebula.client.event.InputEvents.KeyStateEvent;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.feature.misc.duel.DuelSessionManager;
import zip.nebula.client.feature.misc.duel.MinigameDuelOverlay;
import zip.nebula.client.mixins.input.MixinKeyMapping;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;

public final class InputInterceptor {
    public static final InputInterceptor INSTANCE = new InputInterceptor();
    public static volatile boolean intercepting;
    public static final ThreadLocal passthroughActive = ThreadLocal.withInitial((Supplier) InputInterceptor::initialPassthroughState);
    public static final Set physicalKeysDown = new LinkedHashSet();
    public static final Set physicalMouseDown = new LinkedHashSet();
    public static final KeySetView suppressedKeys = ConcurrentHashMap.newKeySet();
    public static final KeySetView suppressedMouseButtons = ConcurrentHashMap.newKeySet();
    public static final Set chatHeldMouseButtons = new LinkedHashSet();
    public static boolean wasMouseGrabbed;
    public static boolean pendingChatOpen;
    public static ChatMethod queuedChatMethod;
    public static final InputInterceptor.KeyInputSnapshot virtualKeyState = new InputInterceptor.KeyInputSnapshot();

    @JvmStatic
    public static final void onVirtualKeyReleased(KeyMapping keyMapping) {
        virtualKeyState.removeAllForKey(keyMapping);
    }

    @JvmStatic
    public static final void onKeyClicked(Key key) {
        for (Object item : InputController.INSTANCE.getMappingsForKey(key)) {
            virtualKeyState.incrementClickCount((KeyMapping) item);
        }
    }

    @JvmStatic
    public static final void onVirtualKeyPressed(KeyMapping keyMapping) {
        virtualKeyState.decrementClickCount(keyMapping);
    }

    @JvmStatic
    public static final void onVirtualKeyConsumed(KeyMapping keyMapping) {
        virtualKeyState.clearHeldKey(keyMapping);
    }

    @JvmStatic
    public static final boolean isMouseButtonBlocked(int idx) {
        return !(Boolean) passthroughActive.get() && (intercepting || suppressedMouseButtons.contains(idx));
    }

    @JvmStatic
    public static final boolean isKeyBlocked(int idx) {
        return !(Boolean) passthroughActive.get() && (intercepting || suppressedKeys.contains(idx));
    }

    public static final Boolean initialPassthroughState() {
        return false;
    }

    private double getScaledMouseY() {
        return MinecraftAccessor.getInstance().mouseHandler.ypos()
            * (double) MinecraftAccessor.getInstance().getWindow().getGuiScaledHeight()
            / (double) MinecraftAccessor.getInstance().getWindow().getScreenHeight();
    }

    public static final Unit releasePhysicalMapping(KeyMapping keyMapping) {
        ((MixinKeyMapping) keyMapping).setHeldDown(false);
        return Unit.INSTANCE;
    }

    private double getScaledMouseX() {
        return MinecraftAccessor.getInstance().mouseHandler.xpos()
            * (double) MinecraftAccessor.getInstance().getWindow().getGuiScaledWidth()
            / (double) MinecraftAccessor.getInstance().getWindow().getScreenWidth();
    }

    public final void setIntercepting(boolean flag) {
        if (intercepting == flag) {
            return;
        }
        if (flag) {
            this.suppressAndReleasePhysicalInputs();
        }
        intercepting = flag;
        if (flag) {
            MinecraftAccessor.getInstance().mouseHandler.releaseMouse();
        } else {
            this.restoreInputStateAfterIntercept();
        }
    }

    private void suppressAndReleasePhysicalInputs() {
        wasMouseGrabbed = MinecraftAccessor.getInstance().mouseHandler.isMouseGrabbed();
        virtualKeyState.drainAndApply(
            (Function1) keyMapping -> InputInterceptor.releasePhysicalMapping((KeyMapping) keyMapping),
            (Function2) (keyMapping, number) -> InputInterceptor.subtractMappingClicks((KeyMapping) keyMapping, KotlinReflectBridge.unboxInt(number))
        );
        CollectionsKt.addAll(suppressedKeys, physicalKeysDown);
        CollectionsKt.addAll(suppressedMouseButtons, physicalMouseDown);

        List<Key> releasedKeys = new ArrayList<>();
        for (Object item : physicalKeysDown) {
            int keyCode = ((Number) item).intValue();
            if (keyCode >= 0) {
                releasedKeys.add(Type.KEYSYM.getOrCreate(keyCode));
            }
        }
        for (Object item : physicalMouseDown) {
            int buttonCode = ((Number) item).intValue();
            releasedKeys.add(Type.MOUSE.getOrCreate(buttonCode));
        }
        for (Key key : releasedKeys) {
            new KeyStateEvent(key, false).postEvent();
            new RawKeyEvent(key, 0).postEvent();
        }
    }

    private void restoreInputStateAfterIntercept() {
        queuedChatMethod = null;
        MinigameDuelOverlay.INSTANCE.releaseAllButtonsAndReset();
        chatHeldMouseButtons.clear();
        if (MinecraftAccessor.getInstance().gui.screen() == null
            && !MouseUngrabController.INSTANCE.isMouseUngrabbed()
            && (wasMouseGrabbed || MacroLifecycleManager.INSTANCE.hasState())) {
            MinecraftAccessor.getInstance().mouseHandler.grabMouse();
            MinecraftAccessor.getInstance().missTime = 0;
        }
    }

    @JvmStatic
    public static final boolean onCharTyped(long longVal, CharacterEvent characterEvent) {
        if (!intercepting || longVal != MinecraftAccessor.getInstance().getWindow().handle()) {
            return false;
        }
        if (!pendingChatOpen && MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen chatScreen) {
            passthroughActive.set(true);
            try {
                chatScreen.charTyped(characterEvent);
            } finally {
                passthroughActive.set(false);
            }
        }
        return true;
    }

    @JvmStatic
    public static final boolean onKeyEvent(long longVal, int idx, KeyEvent keyEvent) {
        if (longVal != MinecraftAccessor.getInstance().getWindow().handle()) {
            return false;
        }
        int keyCode = keyEvent.key();
        if (idx == 0) {
            physicalKeysDown.remove(keyCode);
        } else {
            physicalKeysDown.add(keyCode);
        }

        if (!intercepting) {
            if (!suppressedKeys.contains(keyCode)) {
                return false;
            }
            if (idx == 0) {
                suppressedKeys.remove(keyCode);
            }
            return true;
        }

        dispatchInterceptedKeyEvent(idx, keyCode, keyEvent);
        return true;
    }

    private static void dispatchInterceptedKeyEvent(int action, int keyCode, KeyEvent keyEvent) {
        if (action == 0) {
            suppressedKeys.remove(keyCode);
        } else {
            suppressedKeys.add(keyCode);
        }

        if (MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen chatScreen) {
            passthroughActive.set(true);
            try {
                if (action == 0) {
                    chatScreen.keyReleased(keyEvent);
                } else {
                    chatScreen.keyPressed(keyEvent);
                }
            } finally {
                passthroughActive.set(false);
            }
            return;
        }

        if (action != 1) {
            return;
        }
        if (keyCode == 256) {
            DuelSessionManager.INSTANCE.processTarget();
            return;
        }
        Key key = InputConstants.getKey(keyEvent);
        Key chatKey = InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyChat);
        Key commandKey = InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyCommand);
        if (Objects.equals(key, chatKey) || Objects.equals(key, commandKey)) {
            ChatMethod chatMethod = Objects.equals(key, commandKey) ? ChatMethod.COMMAND : ChatMethod.MESSAGE;
            pendingChatOpen = true;
            MinecraftAccessor.getInstance().schedule(() -> InputInterceptor.queueOpenChat(chatMethod));
        }
    }

    public static final Unit subtractMappingClicks(KeyMapping keyMapping, int idx) {
        MixinKeyMapping mixinKeyMapping = (MixinKeyMapping) keyMapping;
        mixinKeyMapping.setClickCount(RangesKt.coerceAtLeast(mixinKeyMapping.getClickCount() - idx, 0));
        return Unit.INSTANCE;
    }

    @JvmStatic
    public static final boolean onMouseScroll(long longVal, double doubleVal, double doubleVal2) {
        if (!intercepting || longVal != MinecraftAccessor.getInstance().getWindow().handle()) {
            return false;
        }
        if (!MinigameDuelOverlay.INSTANCE.isCursorInsideOverlay()
            && MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen chatScreen) {
            passthroughActive.set(true);
            try {
                chatScreen.mouseScrolled(INSTANCE.getScaledMouseX(), INSTANCE.getScaledMouseY(), doubleVal, doubleVal2);
            } finally {
                passthroughActive.set(false);
            }
        }
        return true;
    }

    @JvmStatic
    public static final boolean onMouseButton(long longVal, MouseButtonInfo mouseButtonInfo, int idx) {
        if (longVal != MinecraftAccessor.getInstance().getWindow().handle()) {
            return false;
        }
        int button = mouseButtonInfo.button();
        if (idx == 0) {
            physicalMouseDown.remove(button);
        } else {
            physicalMouseDown.add(button);
        }

        if (!intercepting) {
            if (!suppressedMouseButtons.contains(button)) {
                return false;
            }
            if (idx == 0) {
                suppressedMouseButtons.remove(button);
            }
            return true;
        }

        dispatchInterceptedMouseButton(mouseButtonInfo, button, idx);
        return true;
    }

    private static void dispatchInterceptedMouseButton(MouseButtonInfo mouseButtonInfo, int button, int action) {
        ChatScreen chatScreen = MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen cs ? cs : null;
        if (action == 1 && chatScreen != null && !MinigameDuelOverlay.INSTANCE.isCursorInsideOverlay()) {
            chatHeldMouseButtons.add(button);
        }

        if (chatHeldMouseButtons.contains(button) && chatScreen != null) {
            MouseButtonEvent mouseButtonEvent = new MouseButtonEvent(
                INSTANCE.getScaledMouseX(),
                INSTANCE.getScaledMouseY(),
                mouseButtonInfo
            );
            passthroughActive.set(true);
            try {
                if (action == 1) {
                    chatScreen.mouseClicked(mouseButtonEvent, false);
                } else {
                    chatScreen.mouseReleased(mouseButtonEvent);
                }
            } finally {
                passthroughActive.set(false);
            }
        } else {
            MinigameDuelOverlay.INSTANCE.dispatchMouseButton(button, action == 1);
        }

        if (action == 0) {
            chatHeldMouseButtons.remove(button);
            suppressedMouseButtons.remove(button);
        } else {
            suppressedMouseButtons.add(button);
        }
    }

    @JvmStatic
    public static final boolean onCursorMove(long longVal) {
        if (!intercepting || longVal != MinecraftAccessor.getInstance().getWindow().handle()) {
            return false;
        }
        MinigameDuelOverlay.INSTANCE.dispatchPointerMove();
        if (!MinigameDuelOverlay.INSTANCE.isCursorInsideOverlay()
            && MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen chatScreen) {
            chatScreen.mouseMoved(INSTANCE.getScaledMouseX(), INSTANCE.getScaledMouseY());
        }
        return true;
    }

    public final boolean isIntercepting() {
        return intercepting;
    }

    @JvmStatic
    public static final void onVirtualKeyReset(KeyMapping keyMapping) {
        virtualKeyState.clearClickCount(keyMapping);
    }

    public static final void queueOpenChat(ChatMethod chatMethod) {
        pendingChatOpen = false;
        if (intercepting) {
            queuedChatMethod = chatMethod;
            INSTANCE.flushQueuedChatOpen();
        }
    }

    @JvmStatic
    public static final void syncKeyDownState(Key key) {
        for (Object item : InputController.INSTANCE.getMappingsForKey(key)) {
            KeyMapping keyMapping = (KeyMapping) item;
            virtualKeyState.setKeyHeld(keyMapping, keyMapping.isDown());
        }
    }

    public final void flushQueuedChatOpen() {
        ChatMethod chatMethod = queuedChatMethod;
        if (chatMethod == null) {
            return;
        }
        if (intercepting
            && !pendingChatOpen
            && MinecraftAccessor.getInstance().player != null
            && MinecraftAccessor.getInstance().gui.screen() == null) {
            queuedChatMethod = null;
            MinecraftAccessor.getInstance().gui.openChatScreen(chatMethod);
        }
    }

    public static final class KeyInputSnapshot {
        public final Set heldKeys = new LinkedHashSet();
        public final Map pendingClickCounts = new LinkedHashMap();

        public final void removeAllForKey(Object obj) {
            this.heldKeys.remove(obj);
            this.pendingClickCounts.remove(obj);
        }

        public static final void invokeClickRestorer(Function2 block, Object obj, Object obj2) {
            block.invoke(obj, obj2);
        }

        public final void clearHeldKey(Object obj) {
            this.heldKeys.remove(obj);
        }

        public final void decrementClickCount(Object obj) {
            Integer count = (Integer) this.pendingClickCounts.get(obj);
            if (count == null) {
                return;
            }
            if (count <= 1) {
                this.pendingClickCounts.remove(obj);
            } else {
                this.pendingClickCounts.put(obj, count - 1);
            }
        }

        public final void incrementClickCount(Object obj) {
            Integer count = (Integer) this.pendingClickCounts.get(obj);
            this.pendingClickCounts.put(obj, (count != null ? count : 0) + 1);
        }

        public final void drainAndApply(Function1 callback, Function2 block) {
            List heldSnapshot = CollectionsKt.toList(this.heldKeys);
            Map clicksSnapshot = MapsKt.toMap(this.pendingClickCounts);
            this.heldKeys.clear();
            this.pendingClickCounts.clear();

            for (Object item : heldSnapshot) {
                callback.invoke(item);
            }
            clicksSnapshot.forEach((BiConsumer) (arg, obj) -> InputInterceptor.KeyInputSnapshot.invokeClickRestorer(block, arg, obj));
        }

        public final void setKeyHeld(Object obj, boolean flag) {
            if (flag) {
                this.heldKeys.add(obj);
            } else {
                this.heldKeys.remove(obj);
            }
        }

        public final void clearClickCount(Object obj) {
            this.pendingClickCounts.remove(obj);
        }
    }
}
