package zip.nebula.client.ui.compose.runtime;

import androidx.compose.ui.scene.ComposeScene;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ComposeOverlayWidget extends ComposeAbstractWidget {
   public final Function0 actionCallback;
   public final Function2 composableContent;

   @Override
   public boolean isMouseOver(double doubleVal, double doubleVal2) {
      return this.isActive() && (Boolean)this.composableContent.invoke(doubleVal, doubleVal2);
   }

   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent focusNavigationEvent) {
      return null;
   }

   @Override
   public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int idx, int index, float floatVal) {
      this.setRectangle(
         MinecraftAccessor.getInstance().getWindow().getGuiScaledWidth(), MinecraftAccessor.getInstance().getWindow().getGuiScaledHeight(), 0, 0
      );
      this.syncWindowScale();
   }

   public ComposeOverlayWidget(Component component, Function0 actionCallback2, Function2 composableContent2) {
      super(component);
      this.actionCallback = actionCallback2;
      this.composableContent = composableContent2;
   }

   @Override
   public ComposeScene createComposeScene() {
      return (ComposeScene)this.actionCallback.invoke();
   }
}
