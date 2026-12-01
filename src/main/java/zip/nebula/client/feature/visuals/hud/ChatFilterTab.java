package zip.nebula.client.feature.visuals.hud;

import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.scene.ComposeScene;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import zip.nebula.client.ui.compose.runtime.ComposeAbstractWidget;
import zip.nebula.client.ui.font.FontRenderStyle;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ChatFilterTab extends ComposeAbstractWidget {
   public static final ChatFilterTab INSTANCE = new ChatFilterTab();
   public static GuiEventListener guiEventListener;

   public ChatFilterTab() {
      super(Component.literal("Chat filter"));
   }

   @Override
   public ComposeScene createComposeScene() {
      return CustomChatFeature.INSTANCE.getComposeScene();
   }

   @Override
   public boolean isMouseOver(double doubleVal, double doubleVal2) {
      return CustomChatFeature.INSTANCE.canHandleDistancePrimary(doubleVal, doubleVal2);
   }

   @Override
   public void onClick(MouseButtonEvent mouseButtonEvent, boolean flag) {
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      guiEventListener = screen != null ? screen.getFocused() : null;
      if (CustomChatFeature.INSTANCE.canHandleDistanceSecondary(mouseButtonEvent.x(), mouseButtonEvent.y())) {
         this.getSceneHost().onMousePressed(mouseButtonEvent);
      } else {
         CustomChatFeature.INSTANCE.updateStateSecondary();
      }
   }

   @Override
   public void onRelease(MouseButtonEvent mouseButtonEvent) {
      this.getSceneHost().onMouseReleased(mouseButtonEvent);
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      if (screen != null) {
         screen.setFocused(guiEventListener);
      }

      guiEventListener = null;
   }

   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent focusNavigationEvent) {
      return null;
   }

   @Override
   public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int idx, int index, float floatVal) {
      this.syncWindowScale();
   }

   static {
      INSTANCE.getSceneHost().setOriginX(2.0);
   }
}
