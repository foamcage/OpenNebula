package zip.nebula.client.ui.widget.core;

import androidx.compose.runtime.internal.StabilityInferred;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.ui.font.FontRenderStyle;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ChatScrollbar extends AbstractWidget {
   public static final ChatScrollbar INSTANCE = new ChatScrollbar();
   public static GuiEventListener previousFocusedListener;

   public ChatScrollbar() {
      super(0, 0, 0, 0, Component.literal("Chat scrollbar"));
   }

   @Override
   public boolean isMouseOver(double doubleVal, double doubleVal2) {
      return CustomChatFeature.INSTANCE.canHandleDistance(doubleVal, doubleVal2);
   }

   @Override
   public void onClick(MouseButtonEvent mouseButtonEvent, boolean flag) {
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      previousFocusedListener = screen != null ? screen.getFocused() : null;
      CustomChatFeature.INSTANCE.applyDistancePrimary(mouseButtonEvent.y());
   }

   @Override
   public void onDrag(MouseButtonEvent mouseButtonEvent, double doubleVal, double doubleVal2) {
      CustomChatFeature.INSTANCE.applyDistance(mouseButtonEvent.y());
   }

   @Override
   public void onRelease(MouseButtonEvent mouseButtonEvent) {
      CustomChatFeature.INSTANCE.updateStatePrimary();
      Screen screen = MinecraftAccessor.getInstance().gui.screen();
      if (screen != null) {
         screen.setFocused(previousFocusedListener);
      }

      previousFocusedListener = null;
   }

   @Override
   public ComponentPath nextFocusPath(FocusNavigationEvent focusNavigationEvent) {
      return null;
   }

   @Override
   public void playDownSound(SoundManager soundManager) {
   }

   @Override
   public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int idx, int index, float floatVal) {
   }

   @Override
   public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
      narrationElementOutput.add(NarratedElementType.TITLE, this.createNarrationMessage());
   }
}
