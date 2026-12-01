package zip.nebula.client.network.packet;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.io.BinaryCodec;

/** Consolidated IrcAndChatPackets family. */
public final class IrcAndChatPackets {
    private IrcAndChatPackets() {}

    public static final class IrcMessagePacket extends OutboundPacket {
       public static final IrcMessagePacket.Companion COMPANION = new IrcMessagePacket.Companion(null);
       public final String message;
       public final short code;

       public IrcMessagePacket(String message2) {
          super(null);
          this.message = message2;
          this.code = 4097;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.message);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          return "IRCMessagePacket(message=" + this.message + ")";
       }

       @Override
       public int hashCode() {
          return this.message.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof IrcMessagePacket)) {
             return false;
          } else {
             IrcMessagePacket ircMessagePacket = (IrcMessagePacket)other;
             return Objects.equals(this.message, ircMessagePacket.message);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final IrcMessagePacket resolveIrcMessage(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new IrcMessagePacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class IrcReceivePacket extends InboundPacket {
       public static final IrcReceivePacket.Companion COMPANION = new IrcReceivePacket.Companion(null);
       public final String name;
       public final String replyingTo;
       public final String message;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.name);
          String replyingTo2 = this.replyingTo;
          if (this.replyingTo == null) {
             replyingTo2 = "";
          }

          BinaryCodec.writeString(byteArrayOutputStream, replyingTo2);
          BinaryCodec.writeString(byteArrayOutputStream, this.message);
          return byteArrayOutputStream.toByteArray();
       }

       public final String getReplyingTo() {
          return this.replyingTo;
       }

       public final String getMessage() {
          return this.message;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public IrcReceivePacket(String name2, String replyingTo2, String message2) {
          super(null);
          this.name = name2;
          this.replyingTo = replyingTo2;
          this.message = message2;
          this.code = 8197;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof IrcReceivePacket)) {
             return false;
          } else {
             IrcReceivePacket ircReceivePacket = (IrcReceivePacket)other;
             if (!Objects.equals(this.name, ircReceivePacket.name)) {
                return false;
             } else {
                return (Objects.equals(this.replyingTo, ircReceivePacket.replyingTo)) && (Objects.equals(this.message, ircReceivePacket.message));
             }
          }
       }

       @Override
       public String toString() {
          String message2 = this.message;
          String replyingTo2 = this.replyingTo;
          String name2 = this.name;
          return "IRCReceivePacket(name=" + name2 + ", replyingTo=" + replyingTo2 + ", message=" + message2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.name.hashCode();
          idx = idx * 31 + (this.replyingTo == null ? 0 : this.replyingTo.hashCode());
          return idx * 31 + this.message.hashCode();
       }

       public final String getName() {
          return this.name;
       }

       public static final class Companion {
          public final IrcReceivePacket resolveIrcReceive(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             String text2 = text.length() > 0 ? text : null;
             text = BinaryCodec.readString(byteBuffer);
             return new IrcReceivePacket(str, text2, text);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }
    }

    public static final class ChatHistoryPacket extends RemoteControlPacket {
       public static final ChatHistoryPacket.Companion COMPANION = new ChatHistoryPacket.Companion(null);
       public final String message;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.message);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public ChatHistoryPacket(String message2) {
          super(null);
          this.message = message2;
          this.code = 16391;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ChatHistoryPacket)) {
             return false;
          } else {
             ChatHistoryPacket chatHistoryPacket = (ChatHistoryPacket)other;
             return Objects.equals(this.message, chatHistoryPacket.message);
          }
       }

       @Override
       public String toString() {
          return "ChatHistoryPacket(message=" + this.message + ")";
       }

       @Override
       public int hashCode() {
          return this.message.hashCode();
       }

       public static final class Companion {
          public final ChatHistoryPacket resolveChatHistory(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new ChatHistoryPacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }
    }

    public static final class DirectSendMessagePacket extends AbstractServerPacket {
       public static final DirectSendMessagePacket.Companion COMPANION = new DirectSendMessagePacket.Companion(null);
       public final java.util.UUID from;
       public final java.util.UUID to;
       public final String message;
       public final String name;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.from.toString());
          BinaryCodec.writeString(byteArrayOutputStream, this.to.toString());
          BinaryCodec.writeString(byteArrayOutputStream, this.message);
          BinaryCodec.writeString(byteArrayOutputStream, this.name);
          return byteArrayOutputStream.toByteArray();
       }

       public final java.util.UUID getTo() {
          return this.to;
       }

       public final String getName() {
          return this.name;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public DirectSendMessagePacket(java.util.UUID from2, java.util.UUID to2, String message2, String name2) {
          super(null);
          this.from = from2;
          this.to = to2;
          this.message = message2;
          this.name = name2;
          this.code = 12289;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof DirectSendMessagePacket)) {
             return false;
          } else {
             DirectSendMessagePacket directSendMessagePacket = (DirectSendMessagePacket)other;
             if (!Objects.equals(this.from, directSendMessagePacket.from)) {
                return false;
             } else if (!Objects.equals(this.to, directSendMessagePacket.to)) {
                return false;
             } else {
                return (Objects.equals(this.message, directSendMessagePacket.message)) && (Objects.equals(this.name, directSendMessagePacket.name));
             }
          }
       }

       @Override
       public String toString() {
          String name2 = this.name;
          String message2 = this.message;
          java.util.UUID to2 = this.to;
          java.util.UUID from2 = this.from;
          return "SendMessagePacket(from=" + from2 + ", to=" + to2 + ", message=" + message2 + ", name=" + name2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.from.hashCode();
          idx = idx * 31 + this.to.hashCode();
          idx = idx * 31 + this.message.hashCode();
          return idx * 31 + this.name.hashCode();
       }

       public final String getMessage() {
          return this.message;
       }

       public final java.util.UUID getFrom() {
          return this.from;
       }

       public static final class Companion {
          public final DirectSendMessagePacket resolveDirectSend(ByteBuffer byteBuffer) {
             java.util.UUID uuid = java.util.UUID.fromString(BinaryCodec.readString(byteBuffer));
             java.util.UUID uuid2 = java.util.UUID.fromString(BinaryCodec.readString(byteBuffer));
             String str = BinaryCodec.readString(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             return new DirectSendMessagePacket(uuid, uuid2, str, text);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }
    }

    public static final class RemoteSendMessagePacket extends RemoteControlPacket {
       public static final RemoteSendMessagePacket.Companion COMPANION = new RemoteSendMessagePacket.Companion(null);
       public final String requestId;
       public final String message;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.requestId);
          BinaryCodec.writeString(byteArrayOutputStream, this.message);
          return byteArrayOutputStream.toByteArray();
       }

       public final String getRequestId() {
          return this.requestId;
       }

       public final String getMessage() {
          return this.message;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public RemoteSendMessagePacket(String requestId2, String message2) {
          super(null);
          this.requestId = requestId2;
          this.message = message2;
          this.code = 16389;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof RemoteSendMessagePacket)) {
             return false;
          } else {
             RemoteSendMessagePacket remoteSendMessagePacket = (RemoteSendMessagePacket)other;
             return (Objects.equals(this.requestId, remoteSendMessagePacket.requestId)) && (Objects.equals(this.message, remoteSendMessagePacket.message));
          }
       }

       @Override
       public String toString() {
          return "SendMessagePacket(requestId=" + this.requestId + ", message=" + this.message + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.requestId.hashCode();
          return idx * 31 + this.message.hashCode();
       }

       public static final class Companion {
          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }

          public final RemoteSendMessagePacket resolveRemoteSend(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             return new RemoteSendMessagePacket(str, text);
          }
       }
    }

    public static final class SayMessagePacket extends InboundPacket {
       public static final SayMessagePacket.Companion COMPANION = new SayMessagePacket.Companion(null);
       public final String account;
       public final String message;
       public final short code;

       public SayMessagePacket(String account2, String message2) {
          super(null);
          this.account = account2;
          this.message = message2;
          this.code = 8205;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.account);
          BinaryCodec.writeString(byteArrayOutputStream, this.message);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          return "SayMessagePacket(account=" + this.account + ", message=" + this.message + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.account.hashCode();
          return idx * 31 + this.message.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof SayMessagePacket)) {
             return false;
          } else {
             SayMessagePacket sayMessagePacket = (SayMessagePacket)other;
             return (Objects.equals(this.account, sayMessagePacket.account)) && (Objects.equals(this.message, sayMessagePacket.message));
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final SayMessagePacket resolveSayMessage(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             return new SayMessagePacket(str, text);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class ShowMessagePacket extends InboundPacket {
       public static final ShowMessagePacket.Companion COMPANION = new ShowMessagePacket.Companion(null);
       public final String message;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.message);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public ShowMessagePacket(String message2) {
          super(null);
          this.message = message2;
          this.code = 8198;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ShowMessagePacket)) {
             return false;
          } else {
             ShowMessagePacket showMessagePacket = (ShowMessagePacket)other;
             return Objects.equals(this.message, showMessagePacket.message);
          }
       }

       @Override
       public String toString() {
          return "ShowMessagePacket(message=" + this.message + ")";
       }

       @Override
       public int hashCode() {
          return this.message.hashCode();
       }

       public final String getMessage() {
          return this.message;
       }

       public static final class Companion {
          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }

          public final ShowMessagePacket resolveShowMessage(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new ShowMessagePacket(str);
          }
       }
    }
}
