package zip.nebula.client.network.packet;

import kotlin.jvm.internal.DefaultConstructorMarker;

public abstract class AbstractServerPacket implements BinaryPacket {
   public static String label;

   public static String getLabel() {
      return label;
   }

   public AbstractServerPacket() {
   }

   public AbstractServerPacket(DefaultConstructorMarker defaultMarker) {
      this();
   }

   static {
      if (getLabel() == null) {
         setLabel("VWomoc");
      }

   }

   public static void setLabel(String str) {
      label = str;
   }

}
