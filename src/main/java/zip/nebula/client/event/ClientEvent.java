package zip.nebula.client.event;

public abstract class ClientEvent {
   public static final int COUNT;

   public final boolean postEvent() {
      return ClientEventBus.postEvent(this);
   }

   static {

      COUNT = 8;
   }


}
