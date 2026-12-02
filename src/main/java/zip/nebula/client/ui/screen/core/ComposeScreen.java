package zip.nebula.client.ui.screen.core;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.scene.ComposeScene;
import androidx.compose.ui.scene.ComposeSceneContext;
import kotlin.Unit;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.input.ComposeInputBridge;
import zip.nebula.client.ui.compose.bridge.ComposeSceneManager;
import zip.nebula.client.ui.screen.settings.NebulaMenuBackground;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public abstract class ComposeScreen extends Screen {
   public final boolean active;
   public final ComposeScene composeScene;
   public final ComposeInputBridge composeHost;
   public final MutableState mutableState;
   public final androidx.compose.runtime.State uiState;
   public final MutableState activeMutableState;
   public boolean currentActive;

   @Override
   public void extractRenderState(GuiGraphicsExtractor graphics, int idx, int index, float floatVal) {
      this.renderBackground(graphics);
      ComposeGuiBridge.invokeWithDefaults(graphics, this.composeScene, 0L, 0.0F, 0.0F, 14, null);
      super.extractRenderState(graphics, idx, index, floatVal);
   }

   @Override
   public void extractBackground(GuiGraphicsExtractor graphics, int idx, int index, float floatVal) {
      if (this.active) {
         super.extractBackground(graphics, idx, index, floatVal);
      }
   }

   @Override
   public void repositionElements() {
      this.updateComposeScreen();
      super.repositionElements();
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return !(Boolean)this.activeMutableState.getValue();
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
      if (super.mouseClicked(mouseButtonEvent, flag)) {
         return true;
      } else {
         this.composeHost.onMousePressed(mouseButtonEvent);
         return true;
      }
   }

   @Override
   public boolean mouseScrolled(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      if (super.mouseScrolled(doubleVal, doubleVal2, doubleVal3, doubleVal4)) {
         return true;
      } else {
         this.composeHost.onMouseScrolled(doubleVal, doubleVal2, doubleVal3, doubleVal4);
         return true;
      }
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
      return (this.composeHost.onMouseReleased(mouseButtonEvent)) || (super.mouseReleased(mouseButtonEvent));
   }

   @Override
   public boolean keyReleased(KeyEvent keyEvent) {
      this.composeHost.onKeyReleased(keyEvent);
      return super.keyReleased(keyEvent);
   }

   public void renderBackground(GuiGraphicsExtractor graphics) {
      if (!this.active && this.minecraft != null && this.minecraft.level == null) {
         NebulaMenuBackground.INSTANCE.processGuiGraphics(graphics, true);
      }
   }

   public static final ComposeScene resolveComposeScene(ComposeScreen composeScreen) {
      return composeScreen.composeScene;
   }

   @Override
   public boolean keyPressed(KeyEvent keyEvent) {
      this.composeHost.onKeyPressed(keyEvent);
      return super.keyPressed(keyEvent);
   }

   @Override
   public void mouseMoved(double doubleVal, double doubleVal2) {
      super.mouseMoved(doubleVal, doubleVal2);
      this.composeHost.onMouseMoved(doubleVal, doubleVal2);
   }

   @Override
   public boolean charTyped(CharacterEvent characterEvent) {
      this.composeHost.onCharTyped(characterEvent);
      return true;
   }

   public abstract void renderContent(Composer composer, int idx);

   public final androidx.compose.runtime.State getTransitionState() {
      return this.uiState;
   }

   public final ComposeScene getComposeScene() {
      return this.composeScene;
   }

   public static final Unit renderCompose(ComposeScreen composeScreen, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         composeScreen.renderContent(composer, 0);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public ComposeScreen(String str, boolean active2) {
      super(Component.nullToEmpty(str));
      this.active = active2;
      this.composeScene = ComposeSceneManager.createSceneWithDefaults(null, 1, null);
      this.composeHost = new ComposeInputBridge(((kotlin.jvm.functions.Function0) () -> ComposeScreen.resolveComposeScene(this)));
      this.mutableState = ComposeStateUtils.mutableStateOf(new MutableTransitionState(false));
      this.uiState = this.mutableState;
      this.activeMutableState = ComposeStateUtils.mutableStateOf(false);
   }

   @Override
   public void added() {
      this.updateComposeScreenNow();
      this.updateComposeScreen();
      MutableState mutableState2 = this.mutableState;
      MutableTransitionState mutableTransitionState = new MutableTransitionState(false);
      MutableState state = mutableState2;
      mutableTransitionState.setTargetState(true);
      state.setValue(mutableTransitionState);
      super.added();
   }

   @Override
   public void removed() {
      this.composeHost.releaseAllInputs();
      ((ComposeSceneContext)this.composeScene).getPlatformContext().setPointerIcon(PointerIcon.Companion.getDefault());
      super.removed();
   }

   private void updateComposeScreen() {
      ComposeScene composeScene2 = this.composeScene;
      int width2 = MinecraftAccessor.getInstance().getWindow().getWidth();
      int height2 = MinecraftAccessor.getInstance().getWindow().getHeight();
      ComposeUiReflectBridge.ComposeScene_setSize_fhxjrPA(
         composeScene2, ComposeUnits.intSizeBox(ComposeUnits.intSize((long)width2 << 32 | (long)height2 & 4294967295L))
      );
      this.composeScene.setDensity(ComposeTextUnitReflectBridge.DensityKt_Density$default(MinecraftAccessor.getWindowContentScale(), 0.0F, 2, null));
   }

   public final MutableState getEscBlockedState() {
      return this.activeMutableState;
   }

   private void updateComposeScreenNow() {
      if (!this.currentActive) {
         this.currentActive = true;
         ComposeSceneManager.setSceneContent(
            this.composeScene, ComposableLambdaKt.composableLambdaInstance(2086655598, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ComposeScreen.renderCompose(this, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())))
         );
      }
   }
}
