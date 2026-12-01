package zip.nebula.client.ui.compose.runtime;

import androidx.compose.ui.scene.ComposeScene;
import com.mojang.blaze3d.platform.Window;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.FunctionReferenceImpl;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.ui.compose.input.ComposeInputBridge;
public abstract class ComposeAbstractWidget extends AbstractWidget {
   public final ComposeInputBridge inputBridge = new ComposeInputBridge(((kotlin.jvm.functions.Function0) () -> ((ComposeAbstractWidget)(this)).createComposeScene()));

   @Override
   public boolean mouseScrolled(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      if (!this.isMouseOver(doubleVal, doubleVal2)) {
         return false;
      } else {
         this.inputBridge.onMouseScrolled(doubleVal, doubleVal2, doubleVal3, doubleVal4);
         return true;
      }
   }

   @Override
   public void playDownSound(SoundManager soundManager) {
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
      narrationElementOutput.add(NarratedElementType.TITLE, this.createNarrationMessage());
   }

   @Override
   public void onRelease(MouseButtonEvent mouseButtonEvent) {
      this.inputBridge.onMouseReleased(mouseButtonEvent);
   }

   @Override
   public void onDrag(MouseButtonEvent mouseButtonEvent, double doubleVal, double doubleVal2) {
      this.inputBridge.onMouseMoved(mouseButtonEvent.x(), mouseButtonEvent.y());
   }

   @Override
   public void onClick(MouseButtonEvent mouseButtonEvent, boolean flag) {
      this.inputBridge.onMousePressed(mouseButtonEvent);
   }

   public final void closeComposeScene() {
      this.inputBridge.releaseAllInputs();
   }

   public ComposeAbstractWidget(Component component) {
      super(0, 0, 0, 0, component);
   }

   public abstract ComposeScene createComposeScene();

   public final void syncWindowScale() {
      Window window = MinecraftAccessor.getInstance().getWindow();
      double scaledXPos = MinecraftAccessor.getInstance().mouseHandler.getScaledXPos(window);
      double scaledYPos = MinecraftAccessor.getInstance().mouseHandler.getScaledYPos(window);
      if (!this.isMouseOver(scaledXPos, scaledYPos) && !this.inputBridge.hasPressedButtons()) {
         this.inputBridge.onMouseExit();
      } else {
         this.inputBridge.onMouseMoved(scaledXPos, scaledYPos);
      }

      this.inputBridge.pollReleasedButtons(scaledXPos, scaledYPos);
   }

   public final ComposeInputBridge getSceneHost() {
      return this.inputBridge;
   }

}
