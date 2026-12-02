package zip.nebula.client.ui.hud.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.scene.ComposeScene;
import java.util.Collection;
import java.util.Iterator;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.feature.debug.DebugHudRegistry;
import zip.nebula.client.ui.compose.input.ComposeInputBridge;
import zip.nebula.client.ui.compose.runtime.ComposeOverlayWidget;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
public final class HudOverlayInputHandler {
   public static final HudOverlayInputHandler INSTANCE = new HudOverlayInputHandler();
   public static final MutableComponent HUD_TITLE = Component.literal("HUD");
   public static final ComposeOverlayWidget defaultBridge = new ComposeOverlayWidget(
      HUD_TITLE, ((kotlin.jvm.functions.Function0) HudOverlayInputHandler::provideDefaultScene), ((kotlin.jvm.functions.Function2) (number, number2) -> HudOverlayInputHandler.isPointerOverInteractiveHud(KotlinReflectBridge.unboxDouble(number), KotlinReflectBridge.unboxDouble(number2)))
   );
   public static final ComposeInputBridge debugLogsScrollRouter = new ComposeInputBridge(((kotlin.jvm.functions.Function0) HudOverlayInputHandler::provideScopedScene));

   public static final ComposeScene provideDefaultScene() {
      return HudOverlayRenderer.INSTANCE.getOrCreateScene();
   }

   public final ComposeOverlayWidget getDefaultBridge() {
      return defaultBridge;
   }

   public final void pollDefaultBridge() {
      if (!(MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen)) {
         defaultBridge.closeComposeScene();
      }
   }

   public static final ComposeScene provideScrollScene() {
      return HudOverlayRenderer.INSTANCE.getOrCreateScene();
   }

   @JvmStatic
   public static final boolean tryHandleDebugLogsScroll(long longVal, double doubleVal, double doubleVal2) {
      if (GLFW.glfwGetKey(longVal, 341) != 1 && GLFW.glfwGetKey(longVal, 345) != 1) {
         return false;
      } else if (!DebugHudRegistry.getHudPanel().isStateAlternate()) {
         return false;
      } else {
         Rect rect = HudLayoutRegistry.INSTANCE.resolveBoundsRect(DebugHudRegistry.getHudPanel());
         if (rect == null) {
            return false;
         } else {
            Rect rect2 = rect;
            debugLogsScrollRouter.dispatchScrollEvent(ComposeTextUnitReflectBridge.Rect_getCenter_F1C5BW0(rect2), doubleVal, doubleVal2);
            return true;
         }
      }
   }

   public static final boolean isPointerOverInteractiveHud(double doubleVal, double doubleVal2) {
      return INSTANCE.isCursorOverHudElement(doubleVal, doubleVal2);
   }

   public static final boolean evaluateScopedHitTest(Function1 callback, double doubleVal, double doubleVal2) {
      float amount = (float)(doubleVal * (double)MinecraftAccessor.getInstance().getWindow().getGuiScale());
      float amount2 = (float)(doubleVal2 * (double)MinecraftAccessor.getInstance().getWindow().getGuiScale());
      long val = (long)Float.floatToRawIntBits(amount);
      long val2 = (long)Float.floatToRawIntBits(amount2);
      return !(Boolean)callback.invoke(ComposeUnits.offsetBox(ComposeUnits.offset(val << 32 | val2 & 4294967295L)));
   }

   private boolean isCursorOverHudElement(double doubleVal, double doubleVal2) {
      if (!HudLayoutRegistry.INSTANCE.isState() && !MinecraftAccessor.getInstance().gui.hud.isHidden()) {
         float amount = (float)(doubleVal * (double)MinecraftAccessor.getInstance().getWindow().getGuiScale());
         float amount2 = (float)(doubleVal2 * (double)MinecraftAccessor.getInstance().getWindow().getGuiScale());
         long val = (long)Float.floatToRawIntBits(amount);
         long val2 = (long)Float.floatToRawIntBits(amount2);
         long val3 = ComposeUnits.offset(val << 32 | val2 & 4294967295L);
         Iterable observableList = HudLayoutRegistry.INSTANCE.getObservableList();
         boolean matched;
         if (observableList instanceof Collection && ((Collection)observableList).isEmpty()) {
            matched = false;
         } else {
            Iterator it = observableList.iterator();

            while (true) {
               if (!it.hasNext()) {
                  matched = false;
                  break;
               }

               label37: {
                  Object obj = it.next();
                  HudPanelEntry hudPanelEntry = (HudPanelEntry)obj;
                  if (hudPanelEntry.isPrimaryEnabled() && HudLayoutRegistry.INSTANCE.isHudPanel(hudPanelEntry)) {
                     Rect rect = HudLayoutRegistry.INSTANCE.resolveBoundsRect(hudPanelEntry);
                     if ((rect != null) && (ComposeUnits.rectContains(rect, val3))) {
                        matched = true;
                        break label37;
                     }
                  }

                  matched = false;
               }

               if (matched) {
                  matched = true;
                  break;
               }
            }
         }

         return matched;
      } else {
         return false;
      }
   }

   public final ComposeOverlayWidget createScopedBridge(Function1 callback) {
      return new ComposeOverlayWidget(HUD_TITLE, ((kotlin.jvm.functions.Function0) HudOverlayInputHandler::provideScrollScene), ((kotlin.jvm.functions.Function2) (number, number2) -> HudOverlayInputHandler.evaluateScopedHitTest(callback, KotlinReflectBridge.unboxDouble(number), KotlinReflectBridge.unboxDouble(number2))));
   }

   public static final ComposeScene provideScopedScene() {
      return HudOverlayRenderer.INSTANCE.getOrCreateScene();
   }
}
