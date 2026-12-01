package zip.nebula.client.event;
import java.util.Objects;
import net.minecraft.client.gui.screens.Screen;
public final class ScreenOpenEvent extends ClientEvent implements CancellableEvent, DispatchableEvent {
   public final CancellableDelegate cancellationDelegate = new CancellableDelegate();
   public final Screen screen;

   @Override
   public boolean isCancelled() {
      return this.cancellationDelegate.isCancelled();
   }

   public ScreenOpenEvent(Screen screen2) {
      this.screen = screen2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ScreenOpenEvent)) {
         return false;
      } else {
         ScreenOpenEvent screenOpenEvent = (ScreenOpenEvent)other;
         return Objects.equals(this.screen, screenOpenEvent.screen);
      }
   }

   @Override
   public String toString() {
      return "ScreenOpenEvent(screen=" + this.screen + ")";
   }

   @Override
   public int hashCode() {
      return this.screen == null ? 0 : this.screen.hashCode();
   }

   @Override
   public void setCancelled(boolean flag) {
      this.cancellationDelegate.setCancelled(flag);
   }

   @Override
   public void cancel() {
      this.cancellationDelegate.cancel();
   }

   public final Screen getScreen() {
      return this.screen;
   }
}
