package zip.nebula.client.network.packet;

public interface BinaryPacket {
   byte[] encodePayload();

   short getPacketId();
}
