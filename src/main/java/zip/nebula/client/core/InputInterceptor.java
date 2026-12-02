package zip.nebula.client.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentHashMap.KeySetView;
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
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import zip.nebula.client.event.InputEvents.KeyStateEvent;
import zip.nebula.client.event.InputEvents.RawKeyEvent;
import zip.nebula.client.feature.misc.duel.DuelSessionManager;
import zip.nebula.client.feature.misc.duel.MinigameDuelOverlay;
import zip.nebula.client.mixins.input.MixinKeyMapping;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MouseUngrabController;
import net.minecraft.client.gui.components.ChatComponent;
public final class InputInterceptor {
   public static final InputInterceptor INSTANCE = new InputInterceptor();
   public static volatile boolean intercepting;
   public static final ThreadLocal passthroughActive = ThreadLocal.withInitial(((java.util.function.Supplier) InputInterceptor::initialPassthroughState));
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
      Iterable mappingsForKey = InputController.INSTANCE.getMappingsForKey(key);
      InputInterceptor.KeyInputSnapshot keyInputSnapshot = virtualKeyState;

      for (Object item : mappingsForKey) {
         KeyMapping keyMapping = (KeyMapping)item;
         keyInputSnapshot.incrementClickCount(keyMapping);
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
      return !(Boolean)passthroughActive.get() && (intercepting || suppressedMouseButtons.contains(idx));
   }

   @JvmStatic
   public static final boolean isKeyBlocked(int idx) {
      return !(Boolean)passthroughActive.get() && (intercepting || suppressedKeys.contains(idx));
   }

   public static final Boolean initialPassthroughState() {
      return false;
   }

   private double getScaledMouseY() {
      return MinecraftAccessor.getInstance().mouseHandler.ypos()
         * (double)MinecraftAccessor.getInstance().getWindow().getGuiScaledHeight()
         / (double)MinecraftAccessor.getInstance().getWindow().getScreenHeight();
   }

   public static final Unit releasePhysicalMapping(KeyMapping keyMapping) {
      ((MixinKeyMapping)keyMapping).setHeldDown(false);
      return Unit.INSTANCE;
   }

   private double getScaledMouseX() {
      return MinecraftAccessor.getInstance().mouseHandler.xpos()
         * (double)MinecraftAccessor.getInstance().getWindow().getGuiScaledWidth()
         / (double)MinecraftAccessor.getInstance().getWindow().getScreenWidth();
   }

   public final void setIntercepting(boolean flag) {
      if (intercepting != flag) {
         if (flag) {
            wasMouseGrabbed = MinecraftAccessor.getInstance().mouseHandler.isMouseGrabbed();
            virtualKeyState.drainAndApply(((kotlin.jvm.functions.Function1) keyMapping -> InputInterceptor.releasePhysicalMapping((KeyMapping) keyMapping)), ((kotlin.jvm.functions.Function2) (keyMapping, number) -> InputInterceptor.subtractMappingClicks((KeyMapping) keyMapping, KotlinReflectBridge.unboxInt(number))));
            Collection collection = suppressedKeys;
            CollectionsKt.addAll(collection, physicalKeysDown);
            collection = suppressedMouseButtons;
            CollectionsKt.addAll(collection, physicalMouseDown);
            Iterable iterable = physicalKeysDown;
            Collection list = new ArrayList();

            for (Object item : iterable) {
               int idx = ((Number)item).intValue();
               if (idx >= 0) {
                  list.add(item);
               }
            }

            iterable = (List)list;
            list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item2 : iterable) {
               int index = ((Number)item2).intValue();
               list.add(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(index));
            }

            Collection collection2 = (List)list;
            iterable = physicalMouseDown;
            Collection collection3 = collection2;
            list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item3 : iterable) {
               int index2 = ((Number)item3).intValue();
               list.add(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(index2));
            }

            List list2 = CollectionsKt.plus(collection3, (List)list);
            iterable = list2;

            for (Object item4 : iterable) {
               Key key = (Key)item4;
               new KeyStateEvent(key, false).postEvent();
               new RawKeyEvent(key, 0).postEvent();
            }
         }

         intercepting = flag;
         if (flag) {
            MinecraftAccessor.getInstance().mouseHandler.releaseMouse();
         } else {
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
      }
   }

   @JvmStatic
   public static final boolean onCharTyped(long longVal, CharacterEvent characterEvent) {
      if (intercepting && longVal == MinecraftAccessor.getInstance().getWindow().handle()) {
         if (!pendingChatOpen) {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            if (screen instanceof ChatScreen) {
               ChatScreen chatScreen = (screen instanceof ChatScreen ? (ChatScreen)screen : null);
               passthroughActive.set(true);

               try {
                  boolean flag = chatScreen.charTyped(characterEvent);
               } finally {
                  passthroughActive.set(false);
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @JvmStatic
   public static final boolean onKeyEvent(long longVal, int idx, KeyEvent keyEvent) {
      if (longVal != MinecraftAccessor.getInstance().getWindow().handle()) {
         return false;
      } else {
         int index = keyEvent.key();
         if (idx == 0) {
            physicalKeysDown.remove(index);
         } else {
            physicalKeysDown.add(index);
         }

         if (!intercepting) {
            if (!suppressedKeys.contains(index)) {
               return false;
            } else {
               if (idx == 0) {
                  suppressedKeys.remove(index);
               }

               return true;
            }
         } else {
            if (idx == 0) {
               suppressedKeys.remove(index);
            } else {
               suppressedKeys.add(index);
            }

            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            ChatScreen chatScreen = screen instanceof ChatScreen ? (ChatScreen)screen : null;
            if (chatScreen != null) {
               passthroughActive.set(true);

               try {
                  if (idx == 0) {
                     chatScreen.keyReleased(keyEvent);
                  } else {
                     chatScreen.keyPressed(keyEvent);
                  }
               } finally {
                  passthroughActive.set(false);
               }
            } else if (idx == 1) {
               Key key = InputConstants.getKey(keyEvent);
               if (index == 256) {
                  DuelSessionManager.INSTANCE.processTarget();
               } else if (Objects.equals(key, InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyChat))
                  || Objects.equals(key, InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyCommand))) {
                  ChatMethod chatMethod = Objects.equals(key, InputController.INSTANCE.getBoundKey(MinecraftAccessor.getInstance().options.keyCommand))
                     ? ChatMethod.COMMAND
                     : ChatMethod.MESSAGE;
                  pendingChatOpen = true;
                  MinecraftAccessor.getInstance().schedule(((Runnable) () -> InputInterceptor.queueOpenChat(chatMethod)));
               }
            }

            return true;
         }
      }
   }

   public static final Unit subtractMappingClicks(KeyMapping keyMapping, int idx) {
      MixinKeyMapping mixinKeyMapping = (MixinKeyMapping)keyMapping;
      mixinKeyMapping.setClickCount(RangesKt.coerceAtLeast(mixinKeyMapping.getClickCount() - idx, 0));
      return Unit.INSTANCE;
   }

   @JvmStatic
   public static final boolean onMouseScroll(long longVal, double doubleVal, double doubleVal2) {
      if (intercepting && longVal == MinecraftAccessor.getInstance().getWindow().handle()) {
         if (!MinigameDuelOverlay.INSTANCE.isCursorInsideOverlay()) {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            if (screen instanceof ChatScreen) {
               ChatScreen chatScreen = (screen instanceof ChatScreen ? (ChatScreen)screen : null);
               passthroughActive.set(true);

               try {
                  boolean flag = chatScreen.mouseScrolled(INSTANCE.getScaledMouseX(), INSTANCE.getScaledMouseY(), doubleVal, doubleVal2);
               } finally {
                  passthroughActive.set(false);
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @JvmStatic
   public static final boolean onMouseButton(long longVal, MouseButtonInfo mouseButtonInfo, int idx) {
      if (longVal != MinecraftAccessor.getInstance().getWindow().handle()) {
         return false;
      } else {
         int index = mouseButtonInfo.button();
         if (idx == 0) {
            physicalMouseDown.remove(index);
         } else {
            physicalMouseDown.add(index);
         }

         if (!intercepting) {
            if (!suppressedMouseButtons.contains(index)) {
               return false;
            } else {
               if (idx == 0) {
                  suppressedMouseButtons.remove(index);
               }

               return true;
            }
         } else {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            ChatScreen chatScreen = screen instanceof ChatScreen ? (ChatScreen)screen : null;
            if (idx == 1 && chatScreen != null && !MinigameDuelOverlay.INSTANCE.isCursorInsideOverlay()) {
               chatHeldMouseButtons.add(index);
            }

            if (chatHeldMouseButtons.contains(index) && chatScreen != null) {
               MouseButtonEvent mouseButtonEvent = new MouseButtonEvent(INSTANCE.getScaledMouseX(), INSTANCE.getScaledMouseY(), mouseButtonInfo);
               passthroughActive.set(true);

               try {
                  Boolean boolVal = idx == 1 ? chatScreen.mouseClicked(mouseButtonEvent, false) : chatScreen.mouseReleased(mouseButtonEvent);
               } finally {
                  passthroughActive.set(false);
               }
            } else {
               MinigameDuelOverlay.INSTANCE.dispatchMouseButton(index, idx == 1);
            }

            if (idx == 0) {
               chatHeldMouseButtons.remove(index);
               suppressedMouseButtons.remove(index);
            } else {
               suppressedMouseButtons.add(index);
            }

            return true;
         }
      }
   }

   @JvmStatic
   public static final boolean onCursorMove(long longVal) {
      if (intercepting && longVal == MinecraftAccessor.getInstance().getWindow().handle()) {
         MinigameDuelOverlay.INSTANCE.dispatchPointerMove();
         if (!MinigameDuelOverlay.INSTANCE.isCursorInsideOverlay()) {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            if (screen instanceof ChatScreen) {
               (screen instanceof ChatScreen ? (ChatScreen)screen : null).mouseMoved(INSTANCE.getScaledMouseX(), INSTANCE.getScaledMouseY());
            }
         }

         return true;
      } else {
         return false;
      }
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
      Iterable mappingsForKey = InputController.INSTANCE.getMappingsForKey(key);

      for (Object item : mappingsForKey) {
         KeyMapping keyMapping = (KeyMapping)item;
         virtualKeyState.setKeyHeld(keyMapping, keyMapping.isDown());
      }
   }

   public final void flushQueuedChatOpen() {
      if (queuedChatMethod != null) {
         ChatMethod chatMethod = queuedChatMethod;
         if (intercepting
            && !pendingChatOpen
            && MinecraftAccessor.getInstance().player != null
            && MinecraftAccessor.getInstance().gui.screen() == null) {
            queuedChatMethod = null;
            MinecraftAccessor.getInstance().gui.openChatScreen(chatMethod);
         }
      }
   }

   public final static class KeyInputSnapshot {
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
         Integer intVal = (Integer)this.pendingClickCounts.get(obj);
         if (intVal != null) {
            int idx = intVal;
            if (idx <= 1) {
               this.pendingClickCounts.remove(obj);
            } else {
               this.pendingClickCounts.put(obj, idx - 1);
            }
         }
      }

      public final void incrementClickCount(Object obj) {
         Map pendingClickCounts2 = this.pendingClickCounts;
         Integer intVal = (Integer)this.pendingClickCounts.get(obj);
         Integer intVal2 = (intVal != null ? intVal : 0) + 1;
         pendingClickCounts2.put(obj, intVal2);
      }

      public final void drainAndApply(Function1 callback, Function2 block) {
         List list = CollectionsKt.toList(this.heldKeys);
         Map map = MapsKt.toMap(this.pendingClickCounts);
         this.heldKeys.clear();
         this.pendingClickCounts.clear();
         Iterable iterable = list;

         for (Object item : iterable) {
            callback.invoke(item);
         }

         map.forEach(((java.util.function.BiConsumer) (arg, obj) -> InputInterceptor.KeyInputSnapshot.invokeClickRestorer(block, arg, obj)));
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
