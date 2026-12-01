package zip.nebula.client.network.packet;

import kotlin.jvm.internal.DefaultConstructorMarker;

public abstract class RemoteControlPacket implements BinaryPacket {
   public static String[] packetGuardMarkers;

   public RemoteControlPacket() {
   }

   public RemoteControlPacket(DefaultConstructorMarker defaultMarker) {
      this();
   }

   static {
      if (getPacketGuardMarkers() != null) {
         setPacketGuardMarkers(new String[3]);
      }

   }

   public static String[] getPacketGuardMarkers() {
      return packetGuardMarkers;
   }

   public static void setPacketGuardMarkers(String[] strs) {
      packetGuardMarkers = strs;
   }

}
