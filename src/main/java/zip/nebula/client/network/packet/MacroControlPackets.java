package zip.nebula.client.network.packet;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Map.Entry;
import java.util.Map;
import java.util.Objects;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.io.BinaryCodec;

/** Consolidated MacroControlPackets family. */
public final class MacroControlPackets {
    private MacroControlPackets() {}

    public static final class AccountToggleMacroPacket extends InboundPacket {
       public static final AccountToggleMacroPacket.Companion COMPANION = new AccountToggleMacroPacket.Companion(null);
       public final String account;
       public final short code;

       public AccountToggleMacroPacket(String account2) {
          super(null);
          this.account = account2;
          this.code = 8200;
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
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          return "ToggleMacroPacket(account=" + this.account + ")";
       }

       @Override
       public int hashCode() {
          return this.account.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof AccountToggleMacroPacket)) {
             return false;
          } else {
             AccountToggleMacroPacket accountToggleMacroPacket = (AccountToggleMacroPacket)other;
             return Objects.equals(this.account, accountToggleMacroPacket.account);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final AccountToggleMacroPacket resolveAccountToggle(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             BinaryCodec.readString(byteBuffer);
             return new AccountToggleMacroPacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class RemoteToggleMacroPacket extends RemoteControlPacket {
       public static final RemoteToggleMacroPacket.Companion COMPANION = new RemoteToggleMacroPacket.Companion(null);
       public final String requestId;
       public final String macro;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.requestId);
          String macro2 = this.macro;
          if (this.macro == null) {
             macro2 = "";
          }

          BinaryCodec.writeString(byteArrayOutputStream, macro2);
          return byteArrayOutputStream.toByteArray();
       }

       public final String getMacro() {
          return this.macro;
       }

       public final String getRequestId() {
          return this.requestId;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public RemoteToggleMacroPacket(String requestId2, String macro2) {
          super(null);
          this.requestId = requestId2;
          this.macro = macro2;
          this.code = 16387;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof RemoteToggleMacroPacket)) {
             return false;
          } else {
             RemoteToggleMacroPacket remoteToggleMacroPacket = (RemoteToggleMacroPacket)other;
             return (Objects.equals(this.requestId, remoteToggleMacroPacket.requestId)) && (Objects.equals(this.macro, remoteToggleMacroPacket.macro));
          }
       }

       @Override
       public String toString() {
          return "ToggleMacroPacket(requestId=" + this.requestId + ", macro=" + this.macro + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.requestId.hashCode();
          return idx * 31 + (this.macro == null ? 0 : this.macro.hashCode());
       }

       public static final class Companion {
          public Companion() {
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public final RemoteToggleMacroPacket resolveRemoteToggle(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             String text2 = text.length() > 0 ? text : null;
             return new RemoteToggleMacroPacket(str, text2);
          }
       }
    }

    public static final class SelectMacroPacket extends InboundPacket {
       public static final SelectMacroPacket.Companion COMPANION = new SelectMacroPacket.Companion(null);
       public final String account;
       public final String macro;
       public final short code;

       public SelectMacroPacket(String account2, String macro2) {
          super(null);
          this.account = account2;
          this.macro = macro2;
          this.code = 8210;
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
          BinaryCodec.writeString(byteArrayOutputStream, this.macro);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          return "SelectMacroPacket(account=" + this.account + ", macro=" + this.macro + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.account.hashCode();
          return idx * 31 + this.macro.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof SelectMacroPacket)) {
             return false;
          } else {
             SelectMacroPacket selectMacroPacket = (SelectMacroPacket)other;
             return (Objects.equals(this.account, selectMacroPacket.account)) && (Objects.equals(this.macro, selectMacroPacket.macro));
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final SelectMacroPacket resolveSelectMacro(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             return new SelectMacroPacket(str, text);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class MacroStartPacket extends OutboundPacket {
       public static final MacroStartPacket.Companion COMPANION = new MacroStartPacket.Companion(null);
       public final String macroType;
       public final short code;

       public MacroStartPacket(String macroType2) {
          super(null);
          this.macroType = macroType2;
          this.code = 4101;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.macroType);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          return "MacroStartPacket(macroType=" + this.macroType + ")";
       }

       @Override
       public int hashCode() {
          return this.macroType.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof MacroStartPacket)) {
             return false;
          } else {
             MacroStartPacket macroStartPacket = (MacroStartPacket)other;
             return Objects.equals(this.macroType, macroStartPacket.macroType);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final MacroStartPacket resolveMacroStart(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new MacroStartPacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class MacroStopPacket extends OutboundPacket {
       public static final MacroStopPacket.Companion COMPANION = new MacroStopPacket.Companion(null);
       public final String macroType;
       public final short code;

       public MacroStopPacket(String macroType2) {
          super(null);
          this.macroType = macroType2;
          this.code = 4117;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.macroType);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          return "MacroStopPacket(macroType=" + this.macroType + ")";
       }

       @Override
       public int hashCode() {
          return this.macroType.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof MacroStopPacket)) {
             return false;
          } else {
             MacroStopPacket macroStopPacket = (MacroStopPacket)other;
             return Objects.equals(this.macroType, macroStopPacket.macroType);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final MacroStopPacket resolveMacroStop(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new MacroStopPacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class MacroPingPacket extends OutboundPacket {
       public static final MacroPingPacket.Companion COMPANION = new MacroPingPacket.Companion(null);
       public final String macroType;
       public final double profitSinceLastPing;
       public final double expSinceLastPing;
       public final short code;

       public MacroPingPacket(String macroType2, double profitSinceLastPing2, double expSinceLastPing2) {
          super(null);
          this.macroType = macroType2;
          this.profitSinceLastPing = profitSinceLastPing2;
          this.expSinceLastPing = expSinceLastPing2;
          this.code = 4102;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.macroType);
          BinaryCodec.writeDouble(byteArrayOutputStream, this.profitSinceLastPing);
          BinaryCodec.writeDouble(byteArrayOutputStream, this.expSinceLastPing);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          double expSinceLastPing2 = this.expSinceLastPing;
          double profitSinceLastPing2 = this.profitSinceLastPing;
          String macroType2 = this.macroType;
          return "MacroPingPacket(macroType=" + macroType2 + ", profitSinceLastPing=" + profitSinceLastPing2 + ", expSinceLastPing=" + expSinceLastPing2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.macroType.hashCode();
          idx = idx * 31 + Double.hashCode(this.profitSinceLastPing);
          return idx * 31 + Double.hashCode(this.expSinceLastPing);
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof MacroPingPacket)) {
             return false;
          } else {
             MacroPingPacket macroPingPacket = (MacroPingPacket)other;
             if (!Objects.equals(this.macroType, macroPingPacket.macroType)) {
                return false;
             } else {
                return !(Double.compare(this.profitSinceLastPing, macroPingPacket.profitSinceLastPing) != 0) && (Double.compare(this.expSinceLastPing, macroPingPacket.expSinceLastPing) == 0);
             }
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final MacroPingPacket resolveMacroPing(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             double value = BinaryCodec.readDouble(byteBuffer);
             double value2 = BinaryCodec.readDouble(byteBuffer);
             return new MacroPingPacket(str, value, value2);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class MacroTimeWarningPacket extends InboundPacket {
       public static final MacroTimeWarningPacket.Companion COMPANION = new MacroTimeWarningPacket.Companion(null);
       public final Map macroedMs;
       public final short code;

       public final Map getMacroedMs() {
          return this.macroedMs;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeInt(byteArrayOutputStream, this.macroedMs.size());
          Map macroedMs2 = this.macroedMs;

          for (Entry entry : ((Iterable<java.util.Map.Entry>)(macroedMs2.entrySet()))) {
             int idx = ((Number)entry.getKey()).intValue();
             long val = ((Number)entry.getValue()).longValue();
             BinaryCodec.writeInt(byteArrayOutputStream, idx);
             BinaryCodec.writeLong(byteArrayOutputStream, val);
          }

          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public MacroTimeWarningPacket(Map macroedMs2) {
          super(null);
          this.macroedMs = macroedMs2;
          this.code = 8212;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof MacroTimeWarningPacket)) {
             return false;
          } else {
             MacroTimeWarningPacket macroTimeWarningPacket = (MacroTimeWarningPacket)other;
             return Objects.equals(this.macroedMs, macroTimeWarningPacket.macroedMs);
          }
       }

       @Override
       public String toString() {
          return "MacroTimeWarningPacket(macroedMs=" + this.macroedMs + ")";
       }

       @Override
       public int hashCode() {
          return this.macroedMs.hashCode();
       }

       public static final class Companion {
          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }

          public final MacroTimeWarningPacket resolveMacroTime(ByteBuffer byteBuffer) {
             int idx = BinaryCodec.readInt(byteBuffer);
             ArrayList list = new ArrayList(idx);

             for (int i = 0; i < idx; i++) {
                list.add(TuplesKt.to(BinaryCodec.readInt(byteBuffer), BinaryCodec.readLong(byteBuffer)));
             }

             Map map = MapsKt.toMap(list);
             return new MacroTimeWarningPacket(map);
          }
       }
    }

    public static final class RequestMacroTimeWarningPacket extends OutboundPacket {
       public static final RequestMacroTimeWarningPacket INSTANCE = new RequestMacroTimeWarningPacket();
       public static final short code = 4116;

       public RequestMacroTimeWarningPacket() {
          super(null);
       }

       @Override
       public short getPacketId() {
          return code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          return byteArrayOutputStream.toByteArray();
       }

       public final RequestMacroTimeWarningPacket resolveRequestMacro(ByteBuffer byteBuffer) {
          return this;
       }

       @Override
       public String toString() {
          return "RequestMacroTimeWarningPacket";
       }

       @Override
       public int hashCode() {
          return 1995189598;
       }

       @Override
       public boolean equals(Object other) {
          return (this == other) || (other instanceof RequestMacroTimeWarningPacket);
       }
    }

    public static final class PressKeyPacket extends InboundPacket {
       public static final PressKeyPacket.Companion COMPANION = new PressKeyPacket.Companion(null);
       public final String account;
       public final String key;
       public final short code;

       public PressKeyPacket(String account2, String key2) {
          super(null);
          this.account = account2;
          this.key = key2;
          this.code = 8206;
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
          BinaryCodec.writeString(byteArrayOutputStream, this.key);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          return "PressKeyPacket(account=" + this.account + ", key=" + this.key + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.account.hashCode();
          return idx * 31 + this.key.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof PressKeyPacket)) {
             return false;
          } else {
             PressKeyPacket pressKeyPacket = (PressKeyPacket)other;
             return (Objects.equals(this.account, pressKeyPacket.account)) && (Objects.equals(this.key, pressKeyPacket.key));
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final PressKeyPacket resolvePressKey(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             return new PressKeyPacket(str, text);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class CustomEventPacket extends RemoteControlPacket {
       public static final CustomEventPacket.Companion COMPANION = new CustomEventPacket.Companion(null);
       public final String type;
       public final String extraData;
       public final String screenshot;
       public final short code;

       public CustomEventPacket(String type2, String extraData2, String screenshot2) {
          super(null);
          this.type = type2;
          this.extraData = extraData2;
          this.screenshot = screenshot2;
          this.code = 16390;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.type);
          BinaryCodec.writeString(byteArrayOutputStream, this.extraData);
          BinaryCodec.writeString(byteArrayOutputStream, this.screenshot);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          String screenshot2 = this.screenshot;
          String extraData2 = this.extraData;
          String type2 = this.type;
          return "CustomEventPacket(type=" + type2 + ", extraData=" + extraData2 + ", screenshot=" + screenshot2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.type.hashCode();
          idx = idx * 31 + this.extraData.hashCode();
          return idx * 31 + this.screenshot.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof CustomEventPacket)) {
             return false;
          } else {
             CustomEventPacket customEventPacket = (CustomEventPacket)other;
             if (!Objects.equals(this.type, customEventPacket.type)) {
                return false;
             } else {
                return (Objects.equals(this.extraData, customEventPacket.extraData)) && (Objects.equals(this.screenshot, customEventPacket.screenshot));
             }
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final CustomEventPacket resolveCustomEvent(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             String text2 = BinaryCodec.readString(byteBuffer);
             return new CustomEventPacket(str, text, text2);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }
}
