package zip.nebula.client.network.packet;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.time.Instant;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonBuilder;
import zip.nebula.client.network.dto.telemetry.AccountStatistics;
import zip.nebula.client.network.dto.telemetry.ProfileStatistics;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.io.BinaryCodec;
import zip.nebula.client.util.kotlin.JsonUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

/** Consolidated SessionPackets family. */
public final class SessionPackets {
    private SessionPackets() {}

    public static final class ConnectAccountPacket extends InboundPacket {
       public static final ConnectAccountPacket.Companion COMPANION = new ConnectAccountPacket.Companion(null);
       public final String account;
       public final short code;

       public ConnectAccountPacket(String account2) {
          super(null);
          this.account = account2;
          this.code = 8203;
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
          return "ConnectAccountPacket(account=" + this.account + ")";
       }

       @Override
       public int hashCode() {
          return this.account.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ConnectAccountPacket)) {
             return false;
          } else {
             ConnectAccountPacket connectAccountPacket = (ConnectAccountPacket)other;
             return Objects.equals(this.account, connectAccountPacket.account);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final ConnectAccountPacket resolveConnectAccount(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new ConnectAccountPacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class DisconnectAccountPacket extends InboundPacket {
       public static final DisconnectAccountPacket.Companion COMPANION = new DisconnectAccountPacket.Companion(null);
       public final String account;
       public final short code;

       public DisconnectAccountPacket(String account2) {
          super(null);
          this.account = account2;
          this.code = 8204;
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
          return "DisconnectAccountPacket(account=" + this.account + ")";
       }

       @Override
       public int hashCode() {
          return this.account.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof DisconnectAccountPacket)) {
             return false;
          } else {
             DisconnectAccountPacket disconnectAccountPacket = (DisconnectAccountPacket)other;
             return Objects.equals(this.account, disconnectAccountPacket.account);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final DisconnectAccountPacket resolveDisconnectAccount(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new DisconnectAccountPacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class ClientLifecyclePacket extends RemoteControlPacket {
       public static final ClientLifecyclePacket.Companion COMPANION = new ClientLifecyclePacket.Companion(null);
       public final String requestId;
       public final int action;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.requestId);
          BinaryCodec.writeInt(byteArrayOutputStream, this.action);
          return byteArrayOutputStream.toByteArray();
       }

       public final String getRequestId() {
          return this.requestId;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public ClientLifecyclePacket(String requestId2, int action2) {
          super(null);
          this.requestId = requestId2;
          this.action = action2;
          this.code = 16388;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ClientLifecyclePacket)) {
             return false;
          } else {
             ClientLifecyclePacket clientLifecyclePacket = (ClientLifecyclePacket)other;
             return (Objects.equals(this.requestId, clientLifecyclePacket.requestId)) && (this.action == clientLifecyclePacket.action);
          }
       }

       @Override
       public String toString() {
          return "ClientLifecyclePacket(requestId=" + this.requestId + ", action=" + this.action + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.requestId.hashCode();
          return idx * 31 + Integer.hashCode(this.action);
       }

       public final int getAction() {
          return this.action;
       }

       public static final class Companion {
          public final ClientLifecyclePacket resolveClientLifecycle(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             int idx = BinaryCodec.readInt(byteBuffer);
             return new ClientLifecyclePacket(str, idx);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }
    }

    public static final class ClientUpdatePacket extends InboundPacket {
       public static final ClientUpdatePacket.Companion COMPANION = new ClientUpdatePacket.Companion(null);
       public final String version;
       public final short code;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.version);
          return byteArrayOutputStream.toByteArray();
       }

       public final String getVersion() {
          return this.version;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public ClientUpdatePacket(String version2) {
          super(null);
          this.version = version2;
          this.code = 8193;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ClientUpdatePacket)) {
             return false;
          } else {
             ClientUpdatePacket clientUpdatePacket = (ClientUpdatePacket)other;
             return Objects.equals(this.version, clientUpdatePacket.version);
          }
       }

       @Override
       public String toString() {
          return "ClientUpdatePacket(version=" + this.version + ")";
       }

       @Override
       public int hashCode() {
          return this.version.hashCode();
       }

       public static final class Companion {
          public final ClientUpdatePacket resolveClientUpdate(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new ClientUpdatePacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }
    }

    public static final class SessionSyncPacket extends OutboundPacket {
       public static final SessionSyncPacket.Companion COMPANION = new SessionSyncPacket.Companion(null);
       public final String sessionToken;
       public final Instant timestamp;
       public final String accountName;
       public final String accountUuid;
       public final String clientVersion;
       public final List enabledModules;
       public final List loadedMods;
       public final List activeFeatures;
       public final String serverAddress;
       public final boolean inSkyblock;
       public final String skyblockArea;
       public final String profileName;
       public final List flagsList;
       public final String hardwareFingerprint;
       public final String optionalMetadata;
       public final Boolean optionalFlag;
       public final AccountStatistics accountStatistics;
       public final Map profileStatistics;
       public final short packetId;
       public static final Json JSON_CODEC = JsonUtils.json(((kotlin.jvm.functions.Function1) jsonBuilder -> SessionSyncPacket.configureJson((kotlinx.serialization.json.JsonBuilder) jsonBuilder)));
       public static final KSerializer ACCOUNT_STATS_SERIALIZER = BuiltinSerializersKt.getNullable(AccountStatistics.Companion.serializer());
       public static final KSerializer PROFILE_STATS_MAP_SERIALIZER = BuiltinSerializersKt.MapSerializer(
          BuiltinSerializersKt.serializer(StringCompanionObject.INSTANCE), ProfileStatistics.Companion.serializer()
       );

       public SessionSyncPacket(
          String sessionToken2,
          Instant timestamp2,
          String accountName2,
          String accountUuid2,
          String clientVersion2,
          List enabledModules2,
          List loadedMods2,
          List activeFeatures2,
          String serverAddress2,
          boolean inSkyblock2,
          String skyblockArea2,
          String profileName2,
          List flagsList2,
          String hardwareFingerprint2,
          String optionalMetadata2,
          Boolean optionalFlag2,
          AccountStatistics accountStatistics2,
          Map profileStatistics2
       ) {
          super(null);
          this.sessionToken = sessionToken2;
          this.timestamp = timestamp2;
          this.accountName = accountName2;
          this.accountUuid = accountUuid2;
          this.clientVersion = clientVersion2;
          this.enabledModules = enabledModules2;
          this.loadedMods = loadedMods2;
          this.activeFeatures = activeFeatures2;
          this.serverAddress = serverAddress2;
          this.inSkyblock = inSkyblock2;
          this.skyblockArea = skyblockArea2;
          this.profileName = profileName2;
          this.flagsList = flagsList2;
          this.hardwareFingerprint = hardwareFingerprint2;
          this.optionalMetadata = optionalMetadata2;
          this.optionalFlag = optionalFlag2;
          this.accountStatistics = accountStatistics2;
          this.profileStatistics = profileStatistics2;
          this.packetId = 4113;
       }

       @Override
       public short getPacketId() {
          return this.packetId;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.sessionToken);
          BinaryCodec.writeString(byteArrayOutputStream, this.timestamp.toString());
          BinaryCodec.writeString(byteArrayOutputStream, this.accountName);
          BinaryCodec.writeString(byteArrayOutputStream, this.accountUuid);
          BinaryCodec.writeString(byteArrayOutputStream, this.clientVersion);
          BinaryCodec.writeString(byteArrayOutputStream, KotlinStringUtils.joinToString(this.enabledModules, "|||"));
          BinaryCodec.writeString(byteArrayOutputStream, KotlinStringUtils.joinToString(this.loadedMods, "|||"));
          BinaryCodec.writeString(byteArrayOutputStream, KotlinStringUtils.joinToString(this.activeFeatures, "|||"));
          BinaryCodec.writeString(byteArrayOutputStream, this.serverAddress);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.inSkyblock);
          BinaryCodec.writeString(byteArrayOutputStream, this.skyblockArea);
          BinaryCodec.writeString(byteArrayOutputStream, this.profileName);
          BinaryCodec.writeString(byteArrayOutputStream, KotlinStringUtils.joinToString(this.flagsList, "|||"));
          BinaryCodec.writeString(byteArrayOutputStream, this.hardwareFingerprint);
          String optionalMetadata2 = this.optionalMetadata;
          if (this.optionalMetadata == null) {
             optionalMetadata2 = "";
          }

          BinaryCodec.writeString(byteArrayOutputStream, optionalMetadata2);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.optionalFlag != null ? this.optionalFlag : false);
          BinaryCodec.writeString(byteArrayOutputStream, JSON_CODEC.encodeToString(ACCOUNT_STATS_SERIALIZER, this.accountStatistics));
          BinaryCodec.writeString(byteArrayOutputStream, JSON_CODEC.encodeToString(PROFILE_STATS_MAP_SERIALIZER, this.profileStatistics));
          return byteArrayOutputStream.toByteArray();
       }

       public static final Unit configureJson(JsonBuilder jsonBuilder) {
          jsonBuilder.setIgnoreUnknownKeys(true);
          jsonBuilder.setEncodeDefaults(true);
          return Unit.INSTANCE;
       }

       public static final Json getJSON_CODEC() {
          return JSON_CODEC;
       }

       public static final KSerializer getACCOUNT_STATS_SERIALIZER() {
          return ACCOUNT_STATS_SERIALIZER;
       }

       public static final KSerializer getPROFILE_STATS_MAP_SERIALIZER() {
          return PROFILE_STATS_MAP_SERIALIZER;
       }

       public static final class Companion {
          public Companion() {
          }

          public final SessionSyncPacket decode(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             Instant instant = Instant.Companion.parse(BinaryCodec.readString(byteBuffer));
             String text = BinaryCodec.readString(byteBuffer);
             String text2 = BinaryCodec.readString(byteBuffer);
             String text3 = BinaryCodec.readString(byteBuffer);
             CharSequence text4 = BinaryCodec.readString(byteBuffer);
             String[] strs = new String[]{"|||"};
             List list = KotlinStdlib.splitStrings(text4, strs, false, 0, 6);
             text4 = BinaryCodec.readString(byteBuffer);
             String[] strs2 = new String[]{"|||"};
             List list2 = KotlinStdlib.splitStrings(text4, strs2, false, 0, 6);
             text4 = BinaryCodec.readString(byteBuffer);
             String[] strs3 = new String[]{"|||"};
             List list3 = KotlinStdlib.splitStrings(text4, strs3, false, 0, 6);
             String text5 = BinaryCodec.readString(byteBuffer);
             boolean flag = BinaryCodec.readBoolean(byteBuffer);
             String text6 = BinaryCodec.readString(byteBuffer);
             String text7 = BinaryCodec.readString(byteBuffer);
             text4 = BinaryCodec.readString(byteBuffer);
             String[] strs4 = new String[]{"|||"};
             List list4 = KotlinStdlib.splitStrings(text4, strs4, false, 0, 6);
             String text8 = BinaryCodec.readString(byteBuffer);
             String text9;
             if (byteBuffer.hasRemaining()) {
                String text10 = BinaryCodec.readString(byteBuffer);
                text9 = text10.length() > 0 ? text10 : null;
             } else {
                text9 = null;
             }

             String text11 = text9;
             boolean matched = (byteBuffer.hasRemaining()) && (BinaryCodec.readBoolean(byteBuffer));
             AccountStatistics accountStatistics2;
             if (byteBuffer.hasRemaining()) {

                Object obj;
                try {
                   obj = this;
                   obj = KotlinResultUtils.of((AccountStatistics)SessionSyncPacket.getJSON_CODEC()
                         .decodeFromString(SessionSyncPacket.getACCOUNT_STATS_SERIALIZER(), BinaryCodec.readString(byteBuffer)));
                } catch (Throwable throwable) {
                   obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
                }

                accountStatistics2 = (AccountStatistics)(KotlinResultUtils.isFailure(obj) ? null : obj);
             } else {
                accountStatistics2 = null;
             }

             AccountStatistics accountStatistics3 = accountStatistics2;
             Map map;
             if (byteBuffer.hasRemaining()) {

                Object item;
                try {
                   item = this;
                   item = KotlinResultUtils.of((Map)SessionSyncPacket.getJSON_CODEC().decodeFromString(SessionSyncPacket.getPROFILE_STATS_MAP_SERIALIZER(), BinaryCodec.readString(byteBuffer)));
                } catch (Throwable throwable2) {
                   item = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
                }

                Map map2 = MapsKt.emptyMap();
                map = (Map)(KotlinResultUtils.isFailure(item) ? map2 : item);
             } else {
                map = MapsKt.emptyMap();
             }

             Map map3 = map;
             return new SessionSyncPacket(str, instant, text, text2, text3, list, list2, list3, text5, flag, text6, text7, list4, text8, text11, matched, accountStatistics3, map3);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class InfoPacket extends InboundPacket {
       public static final InfoPacket.Companion COMPANION = new InfoPacket.Companion(null);
       public final String account;
       public final short code;

       public InfoPacket(String account2) {
          super(null);
          this.account = account2;
          this.code = 8199;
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
          return "InfoPacket(account=" + this.account + ")";
       }

       @Override
       public int hashCode() {
          return this.account.hashCode();
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof InfoPacket)) {
             return false;
          } else {
             InfoPacket infoPacket = (InfoPacket)other;
             return Objects.equals(this.account, infoPacket.account);
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final InfoPacket resolveInfoPacket(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             return new InfoPacket(str);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class InformationPacket extends RemoteControlPacket {
       public static final InformationPacket.Companion COMPANION = new InformationPacket.Companion(null);
       public final String requestId;
       public final Boolean request;
       public final Boolean onServer;
       public final Boolean onHypixel;
       public final Boolean onSkyblock;
       public final String location;
       public final String currentArea;
       public final Boolean macroing;
       public final String lastMacro;
       public final List availableMacros;
       public final String extraData;
       public final Map macroCategories;
       public final short code;
       public static final Json jsonCodec = JsonUtils.json(((kotlin.jvm.functions.Function1) jsonBuilder -> InformationPacket.resolveJsonBuilder((kotlinx.serialization.json.JsonBuilder) jsonBuilder)));
       public static final KSerializer serializer = BuiltinSerializersKt.MapSerializer(
          BuiltinSerializersKt.serializer(StringCompanionObject.INSTANCE), BuiltinSerializersKt.serializer(StringCompanionObject.INSTANCE)
       );

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.requestId);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.request != null ? this.request : true);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.onServer != null ? this.onServer : true);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.onHypixel != null ? this.onHypixel : false);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.onSkyblock != null ? this.onSkyblock : false);
          String location2 = this.location;
          if (this.location == null) {
             location2 = "";
          }

          BinaryCodec.writeString(byteArrayOutputStream, location2);
          location2 = this.currentArea;
          if (this.currentArea == null) {
             location2 = "";
          }

          BinaryCodec.writeString(byteArrayOutputStream, location2);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.macroing != null ? this.macroing : false);
          location2 = this.lastMacro;
          if (this.lastMacro == null) {
             location2 = "";
          }

          BinaryCodec.writeString(byteArrayOutputStream, location2);
          List availableMacros2 = this.availableMacros;
          if (this.availableMacros == null) {
             availableMacros2 = CollectionsKt.emptyList();
          }

          BinaryCodec.writeString(byteArrayOutputStream, KotlinStringUtils.joinToString(availableMacros2, ","));
          location2 = this.extraData;
          if (this.extraData == null) {
             location2 = "";
          }

          BinaryCodec.writeString(byteArrayOutputStream, location2);
          SerializationStrategy serializationStrategy = serializer;
          Map macroCategories2 = this.macroCategories;
          if (this.macroCategories == null) {
             macroCategories2 = MapsKt.emptyMap();
          }

          BinaryCodec.writeString(byteArrayOutputStream, jsonCodec.encodeToString(serializationStrategy, macroCategories2));
          return byteArrayOutputStream.toByteArray();
       }

       public static final KSerializer getSerializer() {
          return serializer;
       }

       public static final Unit resolveJsonBuilder(JsonBuilder jsonBuilder) {
          jsonBuilder.setIgnoreUnknownKeys(true);
          jsonBuilder.setEncodeDefaults(true);
          return Unit.INSTANCE;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       public InformationPacket(
          String requestId2,
          Boolean request2,
          Boolean onServer2,
          Boolean onHypixel2,
          Boolean onSkyblock2,
          String location2,
          String currentArea2,
          Boolean macroing2,
          String lastMacro2,
          List availableMacros2,
          String extraData2,
          Map macroCategories2
       ) {
          super(null);
          this.requestId = requestId2;
          this.request = request2;
          this.onServer = onServer2;
          this.onHypixel = onHypixel2;
          this.onSkyblock = onSkyblock2;
          this.location = location2;
          this.currentArea = currentArea2;
          this.macroing = macroing2;
          this.lastMacro = lastMacro2;
          this.availableMacros = availableMacros2;
          this.extraData = extraData2;
          this.macroCategories = macroCategories2;
          this.code = 16385;
       }

       public InformationPacket(
          String str,
          Boolean boolVal,
          Boolean boolVal2,
          Boolean boolVal3,
          Boolean boolVal4,
          String location,
          String currentArea,
          Boolean boolVal5,
          String lastMacro,
          List list,
          String extraData,
          Map map,
          int idx,
          DefaultConstructorMarker defaultMarker
       ) {
          if ((idx & 2) != 0) {
             boolVal = true;
          }

          if ((idx & 4) != 0) {
             boolVal2 = null;
          }

          if ((idx & 8) != 0) {
             boolVal3 = null;
          }

          if ((idx & 16) != 0) {
             boolVal4 = null;
          }

          if ((idx & 32) != 0) {
             location = null;
          }

          if ((idx & 64) != 0) {
             currentArea = null;
          }

          if ((idx & 128) != 0) {
             boolVal5 = null;
          }

          if ((idx & 256) != 0) {
             lastMacro = null;
          }

          if ((idx & 512) != 0) {
             list = null;
          }

          if ((idx & 1024) != 0) {
             extraData = null;
          }

          if ((idx & 2048) != 0) {
             map = null;
          }

          this(str, boolVal, boolVal2, boolVal3, boolVal4, location, currentArea, boolVal5, lastMacro, list, extraData, map);
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof InformationPacket)) {
             return false;
          } else {
             InformationPacket informationPacket = (InformationPacket)other;
             if (!Objects.equals(this.requestId, informationPacket.requestId)) {
                return false;
             } else if (!Objects.equals(this.request, informationPacket.request)) {
                return false;
             } else if (!Objects.equals(this.onServer, informationPacket.onServer)) {
                return false;
             } else if (!Objects.equals(this.onHypixel, informationPacket.onHypixel)) {
                return false;
             } else if (!Objects.equals(this.onSkyblock, informationPacket.onSkyblock)) {
                return false;
             } else if (!Objects.equals(this.location, informationPacket.location)) {
                return false;
             } else if (!Objects.equals(this.currentArea, informationPacket.currentArea)) {
                return false;
             } else if (!Objects.equals(this.macroing, informationPacket.macroing)) {
                return false;
             } else if (!Objects.equals(this.lastMacro, informationPacket.lastMacro)) {
                return false;
             } else if (!Objects.equals(this.availableMacros, informationPacket.availableMacros)) {
                return false;
             } else {
                return (Objects.equals(this.extraData, informationPacket.extraData)) && (Objects.equals(this.macroCategories, informationPacket.macroCategories));
             }
          }
       }

       @Override
       public String toString() {
          Map macroCategories2 = this.macroCategories;
          String extraData2 = this.extraData;
          List availableMacros2 = this.availableMacros;
          String lastMacro2 = this.lastMacro;
          Boolean macroing2 = this.macroing;
          String currentArea2 = this.currentArea;
          String location2 = this.location;
          Boolean onSkyblock2 = this.onSkyblock;
          Boolean onHypixel2 = this.onHypixel;
          Boolean onServer2 = this.onServer;
          Boolean request2 = this.request;
          String requestId2 = this.requestId;
          return "InformationPacket(requestId="
             + requestId2
             + ", request="
             + request2
             + ", onServer="
             + onServer2
             + ", onHypixel="
             + onHypixel2
             + ", onSkyblock="
             + onSkyblock2
             + ", location="
             + location2
             + ", currentArea="
             + currentArea2
             + ", macroing="
             + macroing2
             + ", lastMacro="
             + lastMacro2
             + ", availableMacros="
             + availableMacros2
             + ", extraData="
             + extraData2
             + ", macroCategories="
             + macroCategories2
             + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.requestId.hashCode();
          idx = idx * 31 + (this.request == null ? 0 : this.request.hashCode());
          idx = idx * 31 + (this.onServer == null ? 0 : this.onServer.hashCode());
          idx = idx * 31 + (this.onHypixel == null ? 0 : this.onHypixel.hashCode());
          idx = idx * 31 + (this.onSkyblock == null ? 0 : this.onSkyblock.hashCode());
          idx = idx * 31 + (this.location == null ? 0 : this.location.hashCode());
          idx = idx * 31 + (this.currentArea == null ? 0 : this.currentArea.hashCode());
          idx = idx * 31 + (this.macroing == null ? 0 : this.macroing.hashCode());
          idx = idx * 31 + (this.lastMacro == null ? 0 : this.lastMacro.hashCode());
          idx = idx * 31 + (this.availableMacros == null ? 0 : this.availableMacros.hashCode());
          idx = idx * 31 + (this.extraData == null ? 0 : this.extraData.hashCode());
          return idx * 31 + (this.macroCategories == null ? 0 : this.macroCategories.hashCode());
       }

       public static final Json getJsonCodec() {
          return jsonCodec;
       }

       public final String getRequestId() {
          return this.requestId;
       }

       public static final class Companion {
          public final InformationPacket resolveInformationPacket(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             boolean flag = BinaryCodec.readBoolean(byteBuffer);
             boolean matched = BinaryCodec.readBoolean(byteBuffer);
             boolean matched2 = BinaryCodec.readBoolean(byteBuffer);
             boolean matched3 = BinaryCodec.readBoolean(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             String text2 = BinaryCodec.readString(byteBuffer);
             String text3 = text2.length() > 0 ? text2 : null;
             boolean matched4 = BinaryCodec.readBoolean(byteBuffer);
             String text4 = BinaryCodec.readString(byteBuffer);
             String text5 = text4.length() > 0 ? text4 : null;
             String text6 = BinaryCodec.readString(byteBuffer);
             String text7 = text6.length() > 0 ? text6 : null;
             List list;
             if (text7 != null) {
                CharSequence text8 = text7;
                String[] strs = new String[]{","};
                list = KotlinStdlib.splitStrings(text8, strs, false, 0, 6);
             } else {
                list = null;
             }

             List list2 = list;
             String text9 = BinaryCodec.readString(byteBuffer);
             String text10 = text9.length() > 0 ? text9 : null;
             Map map;
             if (byteBuffer.hasRemaining()) {
                String text11 = BinaryCodec.readString(byteBuffer);
                text7 = text11.length() > 0 ? text11 : null;
                if (text7 != null) {
                   String text12 = text7;
                   map = (Map)InformationPacket.getJsonCodec().decodeFromString(InformationPacket.getSerializer(), text12);
                } else {
                   map = null;
                }
             } else {
                map = null;
             }

             Map map2 = map;
             return new InformationPacket(str, flag, matched, matched2, matched3, text, text3, matched4, text5, list2, text10, map2);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }

       public InformationPacket(String str, Boolean boolVal, Boolean boolVal2, Boolean boolVal3, Boolean boolVal4, String location, String currentArea, Boolean boolVal5, String lastMacro, String text, java.util.Map map) {
          this(str, boolVal, boolVal2, boolVal3, boolVal4, location, currentArea, boolVal5, lastMacro, (java.util.List) null, text, map, 512, (kotlin.jvm.internal.DefaultConstructorMarker) null);
       }
    }

    public static final class ResponsePacket extends RemoteControlPacket {
       public static final ResponsePacket.Companion COMPANION = new ResponsePacket.Companion(null);
       public final String requestId;
       public final boolean response;
       public final String extraData;
       public final short code;

       public ResponsePacket(String requestId2, boolean response2, String extraData2) {
          super(null);
          this.requestId = requestId2;
          this.response = response2;
          this.extraData = extraData2;
          this.code = 16384;
       }

       @Override
       public short getPacketId() {
          return this.code;
       }

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeString(byteArrayOutputStream, this.requestId);
          BinaryCodec.writeBoolean(byteArrayOutputStream, this.response);
          String extraData2 = this.extraData;
          if (this.extraData == null) {
             extraData2 = "";
          }

          BinaryCodec.writeString(byteArrayOutputStream, extraData2);
          return byteArrayOutputStream.toByteArray();
       }

       @Override
       public String toString() {
          String extraData2 = this.extraData;
          boolean response2 = this.response;
          String requestId2 = this.requestId;
          return "ResponsePacket(requestId=" + requestId2 + ", response=" + response2 + ", extraData=" + extraData2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.requestId.hashCode();
          idx = idx * 31 + Boolean.hashCode(this.response);
          return idx * 31 + (this.extraData == null ? 0 : this.extraData.hashCode());
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ResponsePacket)) {
             return false;
          } else {
             ResponsePacket responsePacket = (ResponsePacket)other;
             if (!Objects.equals(this.requestId, responsePacket.requestId)) {
                return false;
             } else {
                return !(this.response != responsePacket.response) && (Objects.equals(this.extraData, responsePacket.extraData));
             }
          }
       }

       public static final class Companion {
          public Companion() {
          }

          public final ResponsePacket resolveResponsePacket(ByteBuffer byteBuffer) {
             String str = BinaryCodec.readString(byteBuffer);
             boolean flag = BinaryCodec.readBoolean(byteBuffer);
             String text = BinaryCodec.readString(byteBuffer);
             String text2 = text.length() > 0 ? text : null;
             return new ResponsePacket(str, flag, text2);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }

    public static final class RpcResponsePacket extends InboundPacket {
       public static final RpcResponsePacket.Companion COMPANION = new RpcResponsePacket.Companion(null);
       public final int requestId;
       public final byte statusCode;
       public final byte[] payload;
       public final short packetId;

       @Override
       public byte[] encodePayload() {
          ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
          BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
          BinaryCodec.writeInt(byteArrayOutputStream, this.requestId);
          byteArrayOutputStream.write(this.statusCode);
          BinaryPacketCodec.sendByteArrayOutputStream(byteArrayOutputStream, this.payload);
          return byteArrayOutputStream.toByteArray();
       }

       public final int getRequestId() {
          return this.requestId;
       }

       @Override
       public short getPacketId() {
          return this.packetId;
       }

       public RpcResponsePacket(int requestId2, byte statusCode2, byte[] payload2) {
          super(null);
          this.requestId = requestId2;
          this.statusCode = statusCode2;
          this.payload = payload2;
          this.packetId = 8217;
       }

       public final byte[] getPayload() {
          return this.payload;
       }

       public final byte getStatusCode() {
          return this.statusCode;
       }

       public static final class Companion {
          public final RpcResponsePacket decode(ByteBuffer byteBuffer) {
             int idx = BinaryCodec.readInt(byteBuffer);
             byte sizeDp = byteBuffer.get();
             byte[] byteVals = BinaryPacketCodec.resolveFlagByte(byteBuffer);
             return new RpcResponsePacket(idx, sizeDp, byteVals);
          }

          public Companion(DefaultConstructorMarker defaultMarker) {
             this();
          }

          public Companion() {
          }
       }
    }
}
