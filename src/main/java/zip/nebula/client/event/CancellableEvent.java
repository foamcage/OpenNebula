package zip.nebula.client.event;

public interface CancellableEvent {
   boolean isCancelled();

   void setCancelled(boolean flag);

   default void cancel() {
      this.setCancelled(true);
   }
}
