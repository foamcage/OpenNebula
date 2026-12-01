package zip.nebula.client.event;

import java.util.Objects;
import zip.nebula.client.network.packet.ModerationPackets.BanwavePacket;
import zip.nebula.client.network.packet.ModerationPackets.ForceDisconnectPacket;

/** Consolidated ModerationEvents family. */
public final class ModerationEvents {
    private ModerationEvents() {}

    public static abstract class BanEvent extends ClientEvent implements DispatchableEvent {

       public static final class Received extends ClientEvent implements DispatchableEvent {
          public final String rawReason;
          public final String reason;
          public final String duration;
          public final String banId;

          public final String getBanId() {
             return this.banId;
          }

          public final String getDuration() {
             return this.duration;
          }

          public Received(String rawReason2, String reason2, String duration2, String banId2) {
             this.rawReason = rawReason2;
             this.reason = reason2;
             this.duration = duration2;
             this.banId = banId2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof BanEvent.Received)) {
                return false;
             } else {
                BanEvent.Received received = (BanEvent.Received)other;
                if (!Objects.equals(this.rawReason, received.rawReason)) {
                   return false;
                } else if (!Objects.equals(this.reason, received.reason)) {
                   return false;
                } else {
                   return (Objects.equals(this.duration, received.duration)) && (Objects.equals(this.banId, received.banId));
                }
             }
          }

          @Override
          public String toString() {
             String banId2 = this.banId;
             String duration2 = this.duration;
             String reason2 = this.reason;
             String rawReason2 = this.rawReason;
             return "Received(rawReason=" + rawReason2 + ", reason=" + reason2 + ", duration=" + duration2 + ", banId=" + banId2 + ")";
          }

          @Override
          public int hashCode() {
             int idx = this.rawReason.hashCode();
             idx = idx * 31 + this.reason.hashCode();
             idx = idx * 31 + this.duration.hashCode();
             return idx * 31 + this.banId.hashCode();
          }

          public final String getReason() {
             return this.reason;
          }

          public final String getRawReason() {
             return this.rawReason;
          }
       }
    }

    public static final class BanwaveEvent extends ClientEvent implements DispatchableEvent {
       public final BanwavePacket packet;

       public BanwaveEvent(BanwavePacket packet2) {
          this.packet = packet2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof BanwaveEvent)) {
             return false;
          } else {
             BanwaveEvent banwaveEvent = (BanwaveEvent)other;
             return Objects.equals(this.packet, banwaveEvent.packet);
          }
       }

       @Override
       public String toString() {
          return "BanwaveEvent(packet=" + this.packet + ")";
       }

       @Override
       public int hashCode() {
          return this.packet.hashCode();
       }
    }

    public static final class ForceDisconnectEvent extends ClientEvent implements DispatchableEvent {
       public final ForceDisconnectPacket packet;

       public ForceDisconnectEvent(ForceDisconnectPacket packet2) {
          this.packet = packet2;
       }

       @Override
       public String toString() {
          return "ForceDisconnectEvent(packet=" + this.packet + ")";
       }

       @Override
       public int hashCode() {
          return this.packet.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ForceDisconnectEvent)) {
             return false;
          } else {
             ForceDisconnectEvent forceDisconnectEvent = (ForceDisconnectEvent)other;
             return Objects.equals(this.packet, forceDisconnectEvent.packet);
          }
       }
    }
}
