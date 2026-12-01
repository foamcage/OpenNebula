package zip.nebula.client.ui.compose.input;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.input.key.Key;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.pointer.PointerButton;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.scene.ComposeScene;
import com.sun.jna.Platform;
import com.sun.jna.ptr.IntByReference;
import java.awt.Component;
import java.awt.event.KeyEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.nativebridge.WindowsScrollSettings;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class ComposeInputBridge {
   public static final ComposeInputBridge.Companion COMPANION = new ComposeInputBridge.Companion(null);
   public final Function0 sceneProvider;
   public double originX;
   public double originY;
   public final HashSet pressedButtons;
   public Offset lastPointerOffset;
   public static final Component AWT_EVENT_SOURCE = new Component() {
   };

   public final void onCharTyped(CharacterEvent characterEvent) {
      ComposeUiReflectBridge.ComposeScene_sendKeyEvent_ZmokQxo(
         (ComposeScene)this.sceneProvider.invoke(),
         ComposeUiReflectBridge.KeyEvent_desktopKt_KeyEvent_4Zc56iI$default(
            ComposeKeys.Unknown,
            ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion),
            characterEvent.codepoint(),
            false,
            false,
            false,
            false,
            new KeyEvent(AWT_EVENT_SOURCE, 400, System.nanoTime() / (long)1000000, 0, 0, (char)characterEvent.codepoint(), 0),
            120,
            null
         )
      );
   }

   public final void releaseAllInputs() {
      Iterator it = this.pressedButtons.iterator();

      while (it.hasNext()) {
         int idx = ((Number)it.next()).intValue();
         ComposeScene composeScene = (ComposeScene)this.sceneProvider.invoke();
         int index = ComposeUiReflectBridge.PointerEventType$Companion_getRelease_7fucELk(PointerEventType.Companion);
         float amount = -1.0F;
         float amount2 = -1.0F;
         long val = (long)Float.floatToRawIntBits(amount);
         long val2 = (long)Float.floatToRawIntBits(amount2);
         ComposeUiReflectBridge.ComposeScene_sendPointerEvent_r7NapbU$default(
            composeScene,
            index,
            ComposeUnits.offset(val << 32 | val2 & 4294967295L),
            0L,
            0L,
            0,
            null,
            null,
            null,
            ComposeUiReflectBridge.PointerButton_box_impl(COMPANION.toPointerButton(idx)),
            0.0F,
            0L,
            1788,
            null
         );
      }

      this.pressedButtons.clear();
      this.onMouseExit();
   }

   public final void setOriginX(double originX2) {
      this.originX = originX2;
   }

   public final void setOriginY(double originY2) {
      this.originY = originY2;
   }

   private void dispatchKeyEvent(net.minecraft.client.input.KeyEvent keyEvent, int idx, int offset) {
      int index = ComposeInputKeyMapper.glfwKeyToAwtKeyCode(keyEvent.key());
      ComposeScene composeScene = (ComposeScene)this.sceneProvider.invoke();
      long val = ComposeInputKeyMapper.glfwKeyToComposeKey(keyEvent.key());
      boolean isEitherKeyDown = COMPANION.isEitherKeyDown(341, 345);
      boolean isEitherKeyDown2 = COMPANION.isEitherKeyDown(340, 344);
      boolean isEitherKeyDown3 = COMPANION.isEitherKeyDown(342, 346);
      boolean isEitherKeyDown4 = COMPANION.isEitherKeyDown(343, 347);
      KeyEvent keyEvent2 = new KeyEvent(AWT_EVENT_SOURCE, offset, System.nanoTime() / (long)1000000, COMPANION.getAwtModifierMask(), index, '\u0000', 1);
      ComposeUiReflectBridge.ComposeScene_sendKeyEvent_ZmokQxo(
         composeScene, ComposeUiReflectBridge.KeyEvent_desktopKt_KeyEvent_4Zc56iI(val, idx, index, isEitherKeyDown, isEitherKeyDown4, isEitherKeyDown3, isEitherKeyDown2, keyEvent2)
      );
   }

   public static final Component getAWT_EVENT_SOURCE() {
      return AWT_EVENT_SOURCE;
   }

   public final void onMouseExit() {
      if (this.lastPointerOffset != null) {
         long val = ComposeUnits.offsetUnbox(this.lastPointerOffset);
         this.lastPointerOffset = null;
         ComposeUiReflectBridge.ComposeScene_sendPointerEvent_r7NapbU$default(
            (ComposeScene)this.sceneProvider.invoke(),
            ComposeUiReflectBridge.PointerEventType$Companion_getExit_7fucELk(PointerEventType.Companion),
            val,
            0L,
            0L,
            0,
            null,
            null,
            null,
            null,
            0.0F,
            0L,
            2044,
            null
         );
      }
   }

   public final void onKeyReleased(net.minecraft.client.input.KeyEvent keyEvent) {
      this.dispatchKeyEvent(keyEvent, ComposeUiReflectBridge.KeyEventType$Companion_getKeyUp_CS__XNY(KeyEventType.Companion), 402);
   }

   public final boolean onMouseReleased(MouseButtonEvent mouseButtonEvent) {
      if (!this.pressedButtons.remove(mouseButtonEvent.button())) {
         return false;
      } else {
         ComposeUiReflectBridge.ComposeScene_sendPointerEvent_r7NapbU$default(
            (ComposeScene)this.sceneProvider.invoke(),
            ComposeUiReflectBridge.PointerEventType$Companion_getRelease_7fucELk(PointerEventType.Companion),
            this.toSceneOffset(mouseButtonEvent.x(), mouseButtonEvent.y()),
            0L,
            0L,
            0,
            null,
            null,
            null,
            ComposeUiReflectBridge.PointerButton_box_impl(COMPANION.toPointerButton(mouseButtonEvent.button())),
            0.0F,
            0L,
            1788,
            null
         );
         return true;
      }
   }

   public final void onMousePressed(MouseButtonEvent mouseButtonEvent) {
      this.pressedButtons.add(mouseButtonEvent.button());
      ComposeUiReflectBridge.ComposeScene_sendPointerEvent_r7NapbU$default(
         (ComposeScene)this.sceneProvider.invoke(),
         ComposeUiReflectBridge.PointerEventType$Companion_getPress_7fucELk(PointerEventType.Companion),
         this.toSceneOffset(mouseButtonEvent.x(), mouseButtonEvent.y()),
         0L,
         0L,
         0,
         null,
         null,
         null,
         ComposeUiReflectBridge.PointerButton_box_impl(COMPANION.toPointerButton(mouseButtonEvent.button())),
         0.0F,
         0L,
         1788,
         null
      );
   }

   public final void onMouseScrolled(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      this.dispatchScrollEvent(this.toSceneOffset(doubleVal, doubleVal2), doubleVal3, doubleVal4);
   }

   public final void dispatchScrollEvent(long longVal, double doubleVal, double doubleVal2) {
      ComposeScene composeScene = (ComposeScene)this.sceneProvider.invoke();
      int idx = ComposeUiReflectBridge.PointerEventType$Companion_getScroll_7fucELk(PointerEventType.Companion);
      float amount = -((float)doubleVal);
      float amount2 = -((float)doubleVal2);
      long val = (long)Float.floatToRawIntBits(amount);
      long val2 = (long)Float.floatToRawIntBits(amount2);
      ComposeUiReflectBridge.ComposeScene_sendPointerEvent_r7NapbU$default(
         composeScene,
         idx,
         longVal,
         ComposeUnits.offset(val << 32 | val2 & 4294967295L),
         0L,
         0,
         null,
         null,
         COMPANION.createAwtScrollEvent(longVal, doubleVal, doubleVal2),
         null,
         0.0F,
         0L,
         1912,
         null
      );
   }

   public final long toSceneOffset(double doubleVal, double doubleVal2) {
      int guiScale = MinecraftAccessor.getInstance().getWindow().getGuiScale();
      float amount = (float)((doubleVal - this.originX) * (double)guiScale);
      float amount2 = (float)((doubleVal2 - this.originY) * (double)guiScale);
      long val = (long)Float.floatToRawIntBits(amount);
      long val2 = (long)Float.floatToRawIntBits(amount2);
      return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
   }

   public final boolean hasPressedButtons() {
      return !this.pressedButtons.isEmpty();
   }

   public final void pollReleasedButtons(double doubleVal, double doubleVal2) {
      if (!this.pressedButtons.isEmpty()) {
         long val = MinecraftAccessor.getInstance().getWindow().handle();
         long val2 = this.toSceneOffset(doubleVal, doubleVal2);
         Iterable pressedButtons2 = this.pressedButtons;
         int idx = 0;
         Collection list = new ArrayList();

         for (Object item : pressedButtons2) {
            int index = ((Number)item).intValue();
            if (GLFW.glfwGetMouseButton(val, index) != 1) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         Iterator it = list2.iterator();

         while (it.hasNext()) {
            idx = ((Number)it.next()).intValue();
            this.pressedButtons.remove(idx);
            ComposeUiReflectBridge.ComposeScene_sendPointerEvent_r7NapbU$default(
               (ComposeScene)this.sceneProvider.invoke(),
               ComposeUiReflectBridge.PointerEventType$Companion_getRelease_7fucELk(PointerEventType.Companion),
               val2,
               0L,
               0L,
               0,
               null,
               null,
               null,
               ComposeUiReflectBridge.PointerButton_box_impl(COMPANION.toPointerButton(idx)),
               0.0F,
               0L,
               1788,
               null
            );
         }
      }
   }

   public final void onKeyPressed(net.minecraft.client.input.KeyEvent keyEvent) {
      this.dispatchKeyEvent(keyEvent, ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion), 401);
   }

   public ComposeInputBridge(Function0 sceneProvider2) {
      this.sceneProvider = sceneProvider2;
      this.pressedButtons = new HashSet();
   }

   public final void onMouseMoved(double doubleVal, double doubleVal2) {
      long val = this.toSceneOffset(doubleVal, doubleVal2);
      if (!ComposeTextUnitReflectBridge.Offset_equals_impl(val, this.lastPointerOffset)) {
         this.lastPointerOffset = ComposeUnits.offsetBox(val);
         ComposeUiReflectBridge.ComposeScene_sendPointerEvent_r7NapbU$default(
            (ComposeScene)this.sceneProvider.invoke(),
            ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion),
            val,
            0L,
            0L,
            0,
            null,
            null,
            null,
            null,
            0.0F,
            0L,
            2044,
            null
         );
      }
   }

   public static final class Companion {
      public final Component getAwtEventSource() {
         return ComposeInputBridge.getAWT_EVENT_SOURCE();
      }

      public final Pair queryWindowsScrollLines(double doubleVal, double doubleVal2) {
         if (!Platform.isWindows()) {
            return null;
         } else {
            int idx = Math.abs(doubleVal) > Math.abs(doubleVal2) ? 108 : 104;
            IntByReference intByReference = new IntByReference();

            Object obj;
            try {
               obj = this;
               obj = KotlinResultUtils.of(WindowsScrollSettings.Companion.getWindowsScrollSettings().SystemParametersInfoW(idx, 0, intByReference, 0));
            } catch (Throwable throwable) {
               obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }

            Boolean boolVal = false;
            boolean flag = (Boolean)(KotlinResultUtils.isFailure(obj) ? boolVal : obj);
            if (!flag) {
               return null;
            } else {
               return intByReference.getValue() == -1 ? TuplesKt.to(1, 1) : TuplesKt.to(0, RangesKt.coerceAtLeast(intByReference.getValue(), 0));
            }
         }
      }

      public final MouseWheelEvent createAwtScrollEvent(long longVal, double doubleVal, double doubleVal2) {
         Pair pair = this.queryWindowsScrollLines(doubleVal, doubleVal2);
         if (pair == null) {
            return null;
         } else {
            Pair pair2 = pair;
            int idx = ((Number)pair2.component1()).intValue();
            int index = ((Number)pair2.component2()).intValue();
            int index2 = (int)(longVal >> 32);
            int index3 = 0;
            int index4 = MathKt.roundToInt(Float.intBitsToFloat(index2));
            index3 = (int)(longVal & 4294967295L);
            int index5 = MathKt.roundToInt(Float.intBitsToFloat(index3));
            return new MouseWheelEvent(
               this.getAwtEventSource(), 507, System.currentTimeMillis(), 0, index4, index5, index4, index5, 0, false, idx, index, MathKt.roundToInt(-doubleVal2), -doubleVal2
            );
         }
      }

      public final boolean isEitherKeyDown(int idx, int index) {
         long val = MinecraftAccessor.getInstance().getWindow().handle();
         return GLFW.glfwGetKey(val, idx) == 1 || GLFW.glfwGetKey(val, index) == 1;
      }

      public final int toPointerButton(int idx) {
         return switch (idx) {
            case 0 -> ComposeUiReflectBridge.PointerButton$Companion_getPrimary_UOkNmuc(PointerButton.Companion);
            case 1 -> ComposeUiReflectBridge.PointerButton$Companion_getSecondary_UOkNmuc(PointerButton.Companion);
            case 2 -> ComposeUiReflectBridge.PointerButton$Companion_getTertiary_UOkNmuc(PointerButton.Companion);
            case 3 -> ComposeUiReflectBridge.PointerButton$Companion_getBack_UOkNmuc(PointerButton.Companion);
            case 4 -> ComposeUiReflectBridge.PointerButton$Companion_getForward_UOkNmuc(PointerButton.Companion);
            default -> ComposeUiReflectBridge.PointerButton_constructor_impl(idx);
         };
      }

      public final int getAwtModifierMask() {
         short mask = 0;
         if (this.isEitherKeyDown(341, 345)) {
            mask |= 128;
         }

         if (this.isEitherKeyDown(342, 346)) {
            mask |= 512;
         }

         if (this.isEitherKeyDown(340, 344)) {
            mask |= 64;
         }

         if (this.isEitherKeyDown(343, 347)) {
            mask |= 256;
         }

         return mask;
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }
}
