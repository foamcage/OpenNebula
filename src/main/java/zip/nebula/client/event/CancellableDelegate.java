package zip.nebula.client.event;


public class CancellableDelegate implements CancellableEvent {
   public boolean cancelled;
   public static final int COUNT;



   @Override
   public boolean isCancelled() {
      return this.cancelled;
   }

   static {

      COUNT = 8;
   }

   @Override
   public void setCancelled(boolean cancelled2) {
      this.cancelled = cancelled2;
   }

}
