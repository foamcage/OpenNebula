package zip.nebula.client.event;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.azureaaron.hmapi.network.packet.s2c.HelloS2CPacket;
import net.azureaaron.hmapi.network.packet.v1.s2c.LocationUpdateS2CPacket;
import net.azureaaron.hmapi.network.packet.v1.s2c.PlayerInfoS2CPacket;
import net.azureaaron.hmapi.network.packet.v2.s2c.PartyInfoS2CPacket;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import zip.nebula.client.mixins.network.MixinClientCommonPacketListenerImpl;

/** Consolidated PacketEvents family. */
public final class PacketEvents {
    private PacketEvents() {}

    public static abstract class PacketEvent extends ClientEvent implements CancellableEvent, DispatchableEvent {
       public final CancellableDelegate cancellable = new CancellableDelegate();
       public final Packet packet;
       public final Connection connection;
       public static final int COUNT;



       @Override
       public boolean isCancelled() {
          return this.cancellable.isCancelled();
       }

       public Packet getPacket() {
          return this.packet;
       }

       public PacketEvent(Packet packet2, Connection connection2) {
          this.packet = packet2;
          this.connection = connection2;
       }

       static {

          COUNT = 8;
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellable.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellable.cancel();
       }

       public static final class Receive extends PacketEvent {
          public final Packet packet;
          public final Connection connection;

          @Override
          public Packet getPacket() {
             return this.packet;
          }

          public Receive(Packet packet2, Connection connection2) {
             super(packet2, connection2);
             this.packet = packet2;
             this.connection = connection2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof PacketEvent.Receive)) {
                return false;
             } else {
                PacketEvent.Receive receive = (PacketEvent.Receive)other;
                return (Objects.equals(this.packet, receive.packet)) && (Objects.equals(this.connection, receive.connection));
             }
          }

          @Override
          public String toString() {
             return "Receive(packet=" + this.packet + ", connection=" + this.connection + ")";
          }

          @Override
          public int hashCode() {
             int idx = this.packet.hashCode();
             return idx * 31 + this.connection.hashCode();
          }
       }

       public static final class Send extends PacketEvent {
          public final Packet packet;
          public final Connection connection;

          @Override
          public Packet getPacket() {
             return this.packet;
          }

          public Send(Packet packet2, Connection connection2) {
             super(packet2, connection2);
             this.packet = packet2;
             this.connection = connection2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof PacketEvent.Send)) {
                return false;
             } else {
                PacketEvent.Send send = (PacketEvent.Send)other;
                return (Objects.equals(this.packet, send.packet)) && (Objects.equals(this.connection, send.connection));
             }
          }

          @Override
          public String toString() {
             return "Send(packet=" + this.packet + ", connection=" + this.connection + ")";
          }

          @Override
          public int hashCode() {
             int idx = this.packet.hashCode();
             return idx * 31 + this.connection.hashCode();
          }
       }
    }

    public static abstract class PacketProcessEvent extends ClientEvent implements DispatchableEvent {
       public final Packet packet;
       public final ClientCommonPacketListenerImpl packetListener;


       public Packet getPacket() {
          return this.packet;
       }

       public ClientCommonPacketListenerImpl getPacketListener() {
          return this.packetListener;
       }


       public final Connection getConnection() {
          return ((MixinClientCommonPacketListenerImpl)this.getPacketListener()).getConnection();
       }


       public PacketProcessEvent(Packet packet2, ClientCommonPacketListenerImpl packetListener2) {
          this.packet = packet2;
          this.packetListener = packetListener2;
       }

       public PacketProcessEvent(Packet packet2, ClientCommonPacketListenerImpl clientCommonPacketListenerImpl, DefaultConstructorMarker defaultMarker) {
          this(packet2, clientCommonPacketListenerImpl);
       }



       public static final class Post extends PacketProcessEvent {
          public final Packet packet;
          public final ClientCommonPacketListenerImpl packetListener;

          @Override
          public Packet getPacket() {
             return this.packet;
          }

          @Override
          public ClientCommonPacketListenerImpl getPacketListener() {
             return this.packetListener;
          }

          public Post(Packet packet2, ClientCommonPacketListenerImpl packetListener2) {
             super(packet2, packetListener2, null);
             this.packet = packet2;
             this.packetListener = packetListener2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof PacketProcessEvent.Post)) {
                return false;
             } else {
                PacketProcessEvent.Post post = (PacketProcessEvent.Post)other;
                return (Objects.equals(this.packet, post.packet)) && (Objects.equals(this.packetListener, post.packetListener));
             }
          }

          @Override
          public String toString() {
             return "Post(packet=" + this.packet + ", packetListener=" + this.packetListener + ")";
          }

          @Override
          public int hashCode() {
             int idx = this.packet.hashCode();
             return idx * 31 + this.packetListener.hashCode();
          }
       }

       public static final class Pre extends PacketProcessEvent implements CancellableEvent {
          public final CancellableDelegate cancellationDelegate = new CancellableDelegate();
          public final Packet packet;
          public final ClientCommonPacketListenerImpl packetListener;

          @Override
          public Packet getPacket() {
             return this.packet;
          }

          @Override
          public ClientCommonPacketListenerImpl getPacketListener() {
             return this.packetListener;
          }

          @Override
          public boolean isCancelled() {
             return this.cancellationDelegate.isCancelled();
          }

          public Pre(Packet packet2, ClientCommonPacketListenerImpl packetListener2) {
             super(packet2, packetListener2, null);
             this.packet = packet2;
             this.packetListener = packetListener2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof PacketProcessEvent.Pre)) {
                return false;
             } else {
                PacketProcessEvent.Pre pre = (PacketProcessEvent.Pre)other;
                return (Objects.equals(this.packet, pre.packet)) && (Objects.equals(this.packetListener, pre.packetListener));
             }
          }

          @Override
          public String toString() {
             return "Pre(packet=" + this.packet + ", packetListener=" + this.packetListener + ")";
          }

          @Override
          public int hashCode() {
             int idx = this.packet.hashCode();
             return idx * 31 + this.packetListener.hashCode();
          }

          @Override
          public void setCancelled(boolean flag) {
             this.cancellationDelegate.setCancelled(flag);
          }

          @Override
          public void cancel() {
             this.cancellationDelegate.cancel();
          }
       }
    }

    public static final class PostPacketProcessEvent extends ClientEvent implements DispatchableEvent {
    }

    public static final class HelloPacketEvent extends ClientEvent implements DispatchableEvent {
       public final HelloS2CPacket packet;

       public HelloPacketEvent(HelloS2CPacket packet2) {
          this.packet = packet2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof HelloPacketEvent)) {
             return false;
          } else {
             HelloPacketEvent helloPacketEvent = (HelloPacketEvent)other;
             return Objects.equals(this.packet, helloPacketEvent.packet);
          }
       }

       @Override
       public String toString() {
          return "HelloPacketEvent(packet=" + this.packet + ")";
       }

       @Override
       public int hashCode() {
          return this.packet.hashCode();
       }
    }

    public static final class LocationPacketEvent extends ClientEvent implements DispatchableEvent {
       public final LocationUpdateS2CPacket packet;

       public final LocationUpdateS2CPacket getPacket() {
          return this.packet;
       }

       public LocationPacketEvent(LocationUpdateS2CPacket packet2) {
          this.packet = packet2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof LocationPacketEvent)) {
             return false;
          } else {
             LocationPacketEvent locationPacketEvent = (LocationPacketEvent)other;
             return Objects.equals(this.packet, locationPacketEvent.packet);
          }
       }

       @Override
       public String toString() {
          return "LocationPacketEvent(packet=" + this.packet + ")";
       }

       @Override
       public int hashCode() {
          return this.packet.hashCode();
       }
    }

    public static final class PartyInfoPacketEvent extends ClientEvent implements DispatchableEvent {
       public final PartyInfoS2CPacket packet;

       public final PartyInfoS2CPacket getPacket() {
          return this.packet;
       }

       public PartyInfoPacketEvent(PartyInfoS2CPacket packet2) {
          this.packet = packet2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof PartyInfoPacketEvent)) {
             return false;
          } else {
             PartyInfoPacketEvent partyInfoPacketEvent = (PartyInfoPacketEvent)other;
             return Objects.equals(this.packet, partyInfoPacketEvent.packet);
          }
       }

       @Override
       public String toString() {
          return "PartyInfoPacketEvent(packet=" + this.packet + ")";
       }

       @Override
       public int hashCode() {
          return this.packet.hashCode();
       }
    }

    public static final class PlayerInfoPacketEvent extends ClientEvent implements DispatchableEvent {
       public final PlayerInfoS2CPacket packet;

       public PlayerInfoPacketEvent(PlayerInfoS2CPacket packet2) {
          this.packet = packet2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof PlayerInfoPacketEvent)) {
             return false;
          } else {
             PlayerInfoPacketEvent playerInfoPacketEvent = (PlayerInfoPacketEvent)other;
             return Objects.equals(this.packet, playerInfoPacketEvent.packet);
          }
       }

       @Override
       public String toString() {
          return "PlayerInfoPacketEvent(packet=" + this.packet + ")";
       }

       @Override
       public int hashCode() {
          return this.packet.hashCode();
       }

       public final PlayerInfoS2CPacket getPacket() {
          return this.packet;
       }
    }

    public static final class FileResponseEvent extends ClientEvent implements DispatchableEvent {
       public final String url;

       public FileResponseEvent(String url2) {
          this.url = url2;
       }

       @Override
       public String toString() {
          return "FileResponseEvent(url=" + this.url + ")";
       }

       @Override
       public int hashCode() {
          return this.url.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof FileResponseEvent)) {
             return false;
          } else {
             FileResponseEvent fileResponseEvent = (FileResponseEvent)other;
             return Objects.equals(this.url, fileResponseEvent.url);
          }
       }
    }
}
