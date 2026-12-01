package zip.nebula.client.ui.compose.runtime;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.jvm.JvmStatic;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import zip.nebula.client.event.RenderEvents.ScreenRenderPreEvent;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ContainerOverlayRegistry {
   public static final ContainerOverlayRegistry INSTANCE = new ContainerOverlayRegistry();
   public static final List overlays = new ArrayList();

   @JvmStatic
   public static final boolean handleKeyPressed(AbstractContainerScreen abstractContainerScreen, KeyEvent keyEvent) {
      Iterable iterable = overlays;
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         ContainerComposeOverlay containerComposeOverlay = (ContainerComposeOverlay)item;
         if (containerComposeOverlay.shouldRenderForScreen(abstractContainerScreen) && containerComposeOverlay.hasActiveFocus()) {
            obj = item;
            break;
         }
      }

      ContainerComposeOverlay containerComposeOverlay2 = (ContainerComposeOverlay)obj;
      if (containerComposeOverlay2 != null) {
         return containerComposeOverlay2.handleKeyEvent(abstractContainerScreen, keyEvent);
      } else {
         obj = findActiveOverlay(abstractContainerScreen);
         return (obj != null) && (((ContainerComposeOverlay)obj).handleKeyEvent(abstractContainerScreen, keyEvent));
      }
   }

   @JvmStatic
   public static final ContainerComposeOverlay findActiveOverlay(AbstractContainerScreen abstractContainerScreen) {
      Iterable iterable = overlays;
      Iterator it = iterable.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            ContainerComposeOverlay containerComposeOverlay = (ContainerComposeOverlay)item;
            if (!containerComposeOverlay.shouldInterceptSlotClicks(abstractContainerScreen)) {
               continue;
            }

            obj = item;
            break;
         }

      return (ContainerComposeOverlay)obj;
   }

   @JvmStatic
   public static final boolean handleMouseDragged(AbstractContainerScreen abstractContainerScreen, MouseButtonEvent mouseButtonEvent) {
      Iterable iterable = overlays;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            ContainerComposeOverlay containerComposeOverlay = (ContainerComposeOverlay)obj;
            if (containerComposeOverlay.shouldRenderForScreen(abstractContainerScreen) && containerComposeOverlay.handleMouseDrag(mouseButtonEvent)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   @JvmStatic
   public static final boolean handleMouseReleased(AbstractContainerScreen abstractContainerScreen, MouseButtonEvent mouseButtonEvent) {
      Iterable iterable = overlays;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            ContainerComposeOverlay containerComposeOverlay = (ContainerComposeOverlay)obj;
            if (containerComposeOverlay.shouldRenderForScreen(abstractContainerScreen) && containerComposeOverlay.handleMouseRelease(mouseButtonEvent)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   @JvmStatic
   public static final void renderOverlays(AbstractContainerScreen abstractContainerScreen, GuiGraphicsExtractor graphics) {
      for (ContainerComposeOverlay containerComposeOverlay : ((Iterable<ContainerComposeOverlay>)(overlays))) {
         if (containerComposeOverlay.isVisibleForScreen(abstractContainerScreen)) {
            containerComposeOverlay.renderOverlay(abstractContainerScreen, graphics);
         }
      }
   }

   @JvmStatic
   public static final boolean handleMouseClicked(AbstractContainerScreen abstractContainerScreen, MouseButtonEvent mouseButtonEvent) {
      Iterable iterable = overlays;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            ContainerComposeOverlay containerComposeOverlay = (ContainerComposeOverlay)obj;
            if (containerComposeOverlay.shouldRenderForScreen(abstractContainerScreen) && containerComposeOverlay.handleMouseClick(mouseButtonEvent)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   @JvmStatic
   public static final boolean handleMouseScrolled(AbstractContainerScreen abstractContainerScreen, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      Iterable iterable = overlays;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            ContainerComposeOverlay containerComposeOverlay = (ContainerComposeOverlay)obj;
            if (containerComposeOverlay.shouldRenderForScreen(abstractContainerScreen) && containerComposeOverlay.handleMouseScroll(doubleVal, doubleVal2, doubleVal3, doubleVal4)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

   public final List getOverlays() {
      return overlays;
   }

   @JvmStatic
   public static final boolean handleCharTyped(CharacterEvent characterEvent) {
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      if (!(screen instanceof AbstractContainerScreen)) {
         return false;
      } else {
         AbstractContainerScreen abstractContainerScreen = (screen instanceof AbstractContainerScreen ? (AbstractContainerScreen)screen : null);
         Iterable iterable = overlays;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               ContainerComposeOverlay containerComposeOverlay = (ContainerComposeOverlay)obj;
               if (containerComposeOverlay.shouldRenderForScreen(abstractContainerScreen) && containerComposeOverlay.handleCharTyped(characterEvent)) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }
   }

   @Subscribe
   public final void onScreenRenderPreEvent(ScreenRenderPreEvent screenRenderPreEvent) {
      Screen screen = screenRenderPreEvent.getScreen();
      if (screen instanceof AbstractContainerScreen) {
         AbstractContainerScreen abstractContainerScreen = (screen instanceof AbstractContainerScreen ? (AbstractContainerScreen)screen : null);
         ContainerComposeOverlay containerComposeOverlay = findActiveOverlay(abstractContainerScreen);
         if (containerComposeOverlay != null) {
            containerComposeOverlay.updateScreenLayout(abstractContainerScreen);
         }
      }
   }
}
