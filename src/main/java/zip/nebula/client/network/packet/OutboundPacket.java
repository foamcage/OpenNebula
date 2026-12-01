package zip.nebula.client.network.packet;

import kotlin.jvm.internal.DefaultConstructorMarker;

public abstract class OutboundPacket implements BinaryPacket {



   public OutboundPacket() {
   }

   public OutboundPacket(DefaultConstructorMarker defaultMarker) {
      this();
   }

   static {
      if (isGuardTriggered()) {
      }

   }

   public static boolean isGuardTriggered() {
      return false;
   }

}
