package zip.nebula.client.network.packet;

import kotlin.jvm.internal.DefaultConstructorMarker;

public abstract class InboundPacket implements BinaryPacket {



   public static boolean isGuardInitialized() {
      return true;
   }

   public InboundPacket(DefaultConstructorMarker defaultMarker) {
      this();
   }

   public InboundPacket() {
   }

   static {
      if (!isGuardInitialized()) {
      }

   }

}
