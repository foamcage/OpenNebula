package zip.nebula.client.network.packet;

import zip.nebula.client.network.packet.CosmeticPackets.AllCosmeticsPacket;
import zip.nebula.client.network.packet.CosmeticPackets.CosmeticUpdatePacket;
import zip.nebula.client.network.packet.CosmeticPackets.RequestCosmeticsPacket;
import zip.nebula.client.network.packet.IrcAndChatPackets.ChatHistoryPacket;
import zip.nebula.client.network.packet.IrcAndChatPackets.DirectSendMessagePacket;
import zip.nebula.client.network.packet.IrcAndChatPackets.IrcMessagePacket;
import zip.nebula.client.network.packet.IrcAndChatPackets.IrcReceivePacket;
import zip.nebula.client.network.packet.IrcAndChatPackets.RemoteSendMessagePacket;
import zip.nebula.client.network.packet.IrcAndChatPackets.SayMessagePacket;
import zip.nebula.client.network.packet.IrcAndChatPackets.ShowMessagePacket;
import zip.nebula.client.network.packet.MacroControlPackets.AccountToggleMacroPacket;
import zip.nebula.client.network.packet.MacroControlPackets.CustomEventPacket;
import zip.nebula.client.network.packet.MacroControlPackets.MacroPingPacket;
import zip.nebula.client.network.packet.MacroControlPackets.MacroStartPacket;
import zip.nebula.client.network.packet.MacroControlPackets.MacroStopPacket;
import zip.nebula.client.network.packet.MacroControlPackets.MacroTimeWarningPacket;
import zip.nebula.client.network.packet.MacroControlPackets.PressKeyPacket;
import zip.nebula.client.network.packet.MacroControlPackets.RemoteToggleMacroPacket;
import zip.nebula.client.network.packet.MacroControlPackets.RequestMacroTimeWarningPacket;
import zip.nebula.client.network.packet.MacroControlPackets.SelectMacroPacket;
import zip.nebula.client.network.packet.ModerationPackets.BanwavePacket;
import zip.nebula.client.network.packet.ModerationPackets.FailsafeTriggeredPacket;
import zip.nebula.client.network.packet.ModerationPackets.ForceDisconnectPacket;
import zip.nebula.client.network.packet.ModerationPackets.LoadFailsafeReactionsPacket;
import zip.nebula.client.network.packet.SessionPackets.ClientLifecyclePacket;
import zip.nebula.client.network.packet.SessionPackets.ClientUpdatePacket;
import zip.nebula.client.network.packet.SessionPackets.ConnectAccountPacket;
import zip.nebula.client.network.packet.SessionPackets.DisconnectAccountPacket;
import zip.nebula.client.network.packet.SessionPackets.InfoPacket;
import zip.nebula.client.network.packet.SessionPackets.InformationPacket;
import zip.nebula.client.network.packet.SessionPackets.ResponsePacket;
import zip.nebula.client.network.packet.SessionPackets.RpcResponsePacket;
import zip.nebula.client.network.packet.SessionPackets.SessionSyncPacket;
import zip.nebula.client.network.packet.SkyBlockSyncPackets.AddServerStructurePacket;
import zip.nebula.client.network.packet.SkyBlockSyncPackets.AuctionInfoHintPacket;
import zip.nebula.client.network.packet.SkyBlockSyncPackets.AuctionInfoPacket;
import zip.nebula.client.network.packet.SkyBlockSyncPackets.GetServerStructuresPacket;
import zip.nebula.client.network.packet.TelemetryPackets.FileResponsePacket;
import zip.nebula.client.network.packet.TelemetryPackets.HudStatsPacket;
import zip.nebula.client.network.packet.TelemetryPackets.RequestFilePacket;
import zip.nebula.client.network.packet.TelemetryPackets.ScreenshotPacket;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import kotlin.Unit;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.StringCompanionObject;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonBuilder;
import zip.nebula.client.network.dto.telemetry.AccountStatistics;
import zip.nebula.client.network.dto.telemetry.ProfileStatistics;
import zip.nebula.client.util.io.BinaryCodec;
import zip.nebula.client.util.kotlin.JsonUtils;
public final class BackendPacketDecoder {
   public static final BackendPacketDecoder INSTANCE = new BackendPacketDecoder();

   public final BinaryPacket resolveByte(byte[] byteVals) {
      if (byteVals.length < 2) {
         return null;
      } else {
         ByteBuffer byteBuffer = ByteBuffer.wrap(byteVals).order(ByteOrder.BIG_ENDIAN);
         short mask = byteBuffer.getShort();
         return mask == 4097
            ? IrcMessagePacket.COMPANION.resolveIrcMessage(byteBuffer)
            : (
               mask == 4101
                  ? MacroStartPacket.COMPANION.resolveMacroStart(byteBuffer)
                  : (
                     mask == 4102
                        ? MacroPingPacket.COMPANION.resolveMacroPing(byteBuffer)
                        : (
                           mask == 4103
                              ? FailsafeTriggeredPacket.COMPANION.parseFailsafeTriggered(byteBuffer)
                              : (
                                 mask == 4111
                                    ? RequestFilePacket.COMPANION.resolveRequestFile(byteBuffer)
                                    : (
                                       mask == 4112
                                          ? RequestCosmeticsPacket.COMPANION.resolveRequestCosmetics(byteBuffer)
                                          : (
                                             mask == 4120
                                                ? BackendPacketDecoder.HeartbeatPacket.COMPANION.createByteBuffer(byteBuffer)
                                                : (
                                                   mask == 4113
                                                      ? SessionSyncPacket.COMPANION.decode(byteBuffer)
                                                      : (
                                                         mask == 4121
                                                            ? BackendPacketDecoder.StatisticsSyncPacket.COMPANION.decode(byteBuffer)
                                                            : (
                                                               mask == 4116
                                                                  ? RequestMacroTimeWarningPacket.INSTANCE.resolveRequestMacro(byteBuffer)
                                                                  : (
                                                                     mask == 4098
                                                                        ? BackendPacketDecoder.KeepAliveRequestPacket.COMPANION.decode(byteBuffer)
                                                                        : (
                                                                           mask == 4117
                                                                              ? MacroStopPacket.COMPANION.resolveMacroStop(byteBuffer)
                                                                              : (
                                                                                 mask == 4118
                                                                                    ? AuctionInfoPacket.COMPANION.resolveAuctionInfo(byteBuffer)
                                                                                    : (
                                                                                       mask == 4119
                                                                                          ? AuctionInfoHintPacket.COMPANION.resolveAuctionInfo(byteBuffer)
                                                                                          : (
                                                                                             mask == 4099
                                                                                                ? AddServerStructurePacket.COMPANION.resolveAddServerStructurePacket(byteBuffer)
                                                                                                : (
                                                                                                   mask == 4122
                                                                                                      ? BackendPacketDecoder.MetadataUpdatePacket.COMPANION.decode(byteBuffer)
                                                                                                      : (
                                                                                                         mask == 4123
                                                                                                            ? BackendPacketDecoder.RpcRequestPacket.COMPANION.decode(byteBuffer)
                                                                                                            : (
                                                                                                               mask == 8193
                                                                                                                  ? ClientUpdatePacket.COMPANION
                                                                                                                     .resolveClientUpdate(byteBuffer)
                                                                                                                  : (
                                                                                                                     mask == 8194
                                                                                                                        ? ForceDisconnectPacket.COMPANION
                                                                                                                           .resolveForceDisconnect(byteBuffer)
                                                                                                                        : (
                                                                                                                           mask == 8195
                                                                                                                              ? AllCosmeticsPacket.COMPANION
                                                                                                                                 .resolveAllCosmetics(byteBuffer)
                                                                                                                              : (
                                                                                                                                 mask == 8196
                                                                                                                                    ? CosmeticUpdatePacket.COMPANION
                                                                                                                                       .resolveCosmeticUpdate(byteBuffer)
                                                                                                                                    : (
                                                                                                                                       mask == 8197
                                                                                                                                          ? IrcReceivePacket.COMPANION
                                                                                                                                             .resolveIrcReceive(byteBuffer)
                                                                                                                                          : (
                                                                                                                                             mask == 8198
                                                                                                                                                ? ShowMessagePacket.COMPANION
                                                                                                                                                   .resolveShowMessage(
                                                                                                                                                      byteBuffer
                                                                                                                                                   )
                                                                                                                                                : (
                                                                                                                                                   mask == 8199
                                                                                                                                                      ? InfoPacket.COMPANION
                                                                                                                                                         .resolveInfoPacket(
                                                                                                                                                            byteBuffer
                                                                                                                                                         )
                                                                                                                                                      : (
                                                                                                                                                         mask
                                                                                                                                                               == 8200
                                                                                                                                                            ? AccountToggleMacroPacket.COMPANION
                                                                                                                                                               .resolveAccountToggle(
                                                                                                                                                                  byteBuffer
                                                                                                                                                               )
                                                                                                                                                            : (
                                                                                                                                                               mask
                                                                                                                                                                     == 8201
                                                                                                                                                                  ? HudStatsPacket.COMPANION
                                                                                                                                                                     .resolveHudStats(
                                                                                                                                                                        byteBuffer
                                                                                                                                                                     )
                                                                                                                                                                  : (
                                                                                                                                                                     mask
                                                                                                                                                                           == 8203
                                                                                                                                                                        ? ConnectAccountPacket.COMPANION
                                                                                                                                                                           .resolveConnectAccount(
                                                                                                                                                                              byteBuffer
                                                                                                                                                                           )
                                                                                                                                                                        : (
                                                                                                                                                                           mask
                                                                                                                                                                                 == 8204
                                                                                                                                                                              ? DisconnectAccountPacket.COMPANION
                                                                                                                                                                                 .resolveDisconnectAccount(
                                                                                                                                                                                    byteBuffer
                                                                                                                                                                                 )
                                                                                                                                                                              : (
                                                                                                                                                                                 mask
                                                                                                                                                                                       == 8205
                                                                                                                                                                                    ? SayMessagePacket.COMPANION
                                                                                                                                                                                       .resolveSayMessage(
                                                                                                                                                                                          byteBuffer
                                                                                                                                                                                       )
                                                                                                                                                                                    : (
                                                                                                                                                                                       mask
                                                                                                                                                                                             == 8206
                                                                                                                                                                                          ? PressKeyPacket.COMPANION
                                                                                                                                                                                             .resolvePressKey(
                                                                                                                                                                                                byteBuffer
                                                                                                                                                                                             )
                                                                                                                                                                                          : (
                                                                                                                                                                                             mask
                                                                                                                                                                                                   == 8208
                                                                                                                                                                                                ? FileResponsePacket.COMPANION
                                                                                                                                                                                                   .resolveFileResponse(
                                                                                                                                                                                                      byteBuffer
                                                                                                                                                                                                   )
                                                                                                                                                                                                : (
                                                                                                                                                                                                   mask
                                                                                                                                                                                                         == 8210
                                                                                                                                                                                                      ? SelectMacroPacket.COMPANION
                                                                                                                                                                                                         .resolveSelectMacro(
                                                                                                                                                                                                            byteBuffer
                                                                                                                                                                                                         )
                                                                                                                                                                                                      : (
                                                                                                                                                                                                         mask
                                                                                                                                                                                                               == 8214
                                                                                                                                                                                                            ? BanwavePacket
                                                                                                                                                                                                               .decode(
                                                                                                                                                                                                                  byteBuffer
                                                                                                                                                                                                               )
                                                                                                                                                                                                            : (
                                                                                                                                                                                                               mask
                                                                                                                                                                                                                     == 8215
                                                                                                                                                                                                                  ? LoadFailsafeReactionsPacket.COMPANION
                                                                                                                                                                                                                     .findLoadFailsafe(
                                                                                                                                                                                                                        byteBuffer
                                                                                                                                                                                                                     )
                                                                                                                                                                                                                  : (
                                                                                                                                                                                                                     mask
                                                                                                                                                                                                                           == 8212
                                                                                                                                                                                                                        ? MacroTimeWarningPacket.COMPANION
                                                                                                                                                                                                                           .resolveMacroTime(
                                                                                                                                                                                                                              byteBuffer
                                                                                                                                                                                                                           )
                                                                                                                                                                                                                        : (
                                                                                                                                                                                                                           mask
                                                                                                                                                                                                                                 == 8216
                                                                                                                                                                                                                              ? BackendPacketDecoder.ServerMessagePacket.COMPANION
                                                                                                                                                                                                                                 .decode(
                                                                                                                                                                                                                                    byteBuffer
                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                              : (
                                                                                                                                                                                                                                 mask
                                                                                                                                                                                                                                       == 8217
                                                                                                                                                                                                                                    ? RpcResponsePacket.COMPANION
                                                                                                                                                                                                                                       .decode(
                                                                                                                                                                                                                                          byteBuffer
                                                                                                                                                                                                                                       )
                                                                                                                                                                                                                                    : (
                                                                                                                                                                                                                                       mask
                                                                                                                                                                                                                                             == 12289
                                                                                                                                                                                                                                          ? DirectSendMessagePacket.COMPANION
                                                                                                                                                                                                                                             .resolveDirectSend(
                                                                                                                                                                                                                                                byteBuffer
                                                                                                                                                                                                                                             )
                                                                                                                                                                                                                                          : (
                                                                                                                                                                                                                                             mask
                                                                                                                                                                                                                                                   == 12290
                                                                                                                                                                                                                                                ? GetServerStructuresPacket.COMPANION
                                                                                                                                                                                                                                                   .resolveGetServerStructuresPacket(
                                                                                                                                                                                                                                                      byteBuffer
                                                                                                                                                                                                                                                   )
                                                                                                                                                                                                                                                : (
                                                                                                                                                                                                                                                   mask
                                                                                                                                                                                                                                                         == 16384
                                                                                                                                                                                                                                                      ? ResponsePacket.COMPANION
                                                                                                                                                                                                                                                         .resolveResponsePacket(
                                                                                                                                                                                                                                                            byteBuffer
                                                                                                                                                                                                                                                         )
                                                                                                                                                                                                                                                      : (
                                                                                                                                                                                                                                                         mask
                                                                                                                                                                                                                                                               == 16385
                                                                                                                                                                                                                                                            ? InformationPacket.COMPANION
                                                                                                                                                                                                                                                               .resolveInformationPacket(
                                                                                                                                                                                                                                                                  byteBuffer
                                                                                                                                                                                                                                                               )
                                                                                                                                                                                                                                                            : (
                                                                                                                                                                                                                                                               mask
                                                                                                                                                                                                                                                                     == 16386
                                                                                                                                                                                                                                                                  ? ScreenshotPacket.COMPANION
                                                                                                                                                                                                                                                                     .resolveScreenshotPacket(
                                                                                                                                                                                                                                                                        byteBuffer
                                                                                                                                                                                                                                                                     )
                                                                                                                                                                                                                                                                  : (
                                                                                                                                                                                                                                                                     mask
                                                                                                                                                                                                                                                                           == 16387
                                                                                                                                                                                                                                                                        ? RemoteToggleMacroPacket.COMPANION
                                                                                                                                                                                                                                                                           .resolveRemoteToggle(
                                                                                                                                                                                                                                                                              byteBuffer
                                                                                                                                                                                                                                                                           )
                                                                                                                                                                                                                                                                        : (
                                                                                                                                                                                                                                                                           mask
                                                                                                                                                                                                                                                                                 == 16388
                                                                                                                                                                                                                                                                              ? ClientLifecyclePacket.COMPANION
                                                                                                                                                                                                                                                                                 .resolveClientLifecycle(
                                                                                                                                                                                                                                                                                    byteBuffer
                                                                                                                                                                                                                                                                                 )
                                                                                                                                                                                                                                                                              : (
                                                                                                                                                                                                                                                                                 mask
                                                                                                                                                                                                                                                                                       == 16389
                                                                                                                                                                                                                                                                                    ? RemoteSendMessagePacket.COMPANION
                                                                                                                                                                                                                                                                                       .resolveRemoteSend(
                                                                                                                                                                                                                                                                                          byteBuffer
                                                                                                                                                                                                                                                                                       )
                                                                                                                                                                                                                                                                                    : (
                                                                                                                                                                                                                                                                                       mask
                                                                                                                                                                                                                                                                                             == 16390
                                                                                                                                                                                                                                                                                          ? CustomEventPacket.COMPANION
                                                                                                                                                                                                                                                                                             .resolveCustomEvent(
                                                                                                                                                                                                                                                                                                byteBuffer
                                                                                                                                                                                                                                                                                             )
                                                                                                                                                                                                                                                                                          : (
                                                                                                                                                                                                                                                                                             mask
                                                                                                                                                                                                                                                                                                   == 16391
                                                                                                                                                                                                                                                                                                ? ChatHistoryPacket.COMPANION
                                                                                                                                                                                                                                                                                                   .resolveChatHistory(
                                                                                                                                                                                                                                                                                                      byteBuffer
                                                                                                                                                                                                                                                                                                   )
                                                                                                                                                                                                                                                                                                : null
                                                                                                                                                                                                                                                                                          )
                                                                                                                                                                                                                                                                                    )
                                                                                                                                                                                                                                                                              )
                                                                                                                                                                                                                                                                        )
                                                                                                                                                                                                                                                                  )
                                                                                                                                                                                                                                                            )
                                                                                                                                                                                                                                                      )
                                                                                                                                                                                                                                                )
                                                                                                                                                                                                                                          )
                                                                                                                                                                                                                                    )
                                                                                                                                                                                                                              )
                                                                                                                                                                                                                        )
                                                                                                                                                                                                                  )
                                                                                                                                                                                                            )
                                                                                                                                                                                                      )
                                                                                                                                                                                                )
                                                                                                                                                                                          )
                                                                                                                                                                                    )
                                                                                                                                                                              )
                                                                                                                                                                        )
                                                                                                                                                                  )
                                                                                                                                                            )
                                                                                                                                                      )
                                                                                                                                                )
                                                                                                                                          )
                                                                                                                                    )
                                                                                                                              )
                                                                                                                        )
                                                                                                                  )
                                                                                                            )
                                                                                                      )
                                                                                                )
                                                                                          )
                                                                                    )
                                                                              )
                                                                        )
                                                                  )
                                                            )
                                                      )
                                                )
                                          )
                                    )
                              )
                        )
                  )
            );
      }
   }

   public final static class ServerMessagePacket extends InboundPacket {
      public static final BackendPacketDecoder.ServerMessagePacket.Companion COMPANION = new BackendPacketDecoder.ServerMessagePacket.Companion(null);
      public final String message;
      public final short packetId;

      public ServerMessagePacket(String message2) {
         super(null);
         this.message = message2;
         this.packetId = 8216;
      }

      @Override
      public short getPacketId() {
         return this.packetId;
      }

      @Override
      public byte[] encodePayload() {
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
         BinaryCodec.writeString(byteArrayOutputStream, this.message);
         return byteArrayOutputStream.toByteArray();
      }

      public static final class Companion {
         public Companion() {
         }

         public final BackendPacketDecoder.ServerMessagePacket decode(ByteBuffer byteBuffer) {
            return new BackendPacketDecoder.ServerMessagePacket(BinaryCodec.readString(byteBuffer));
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public final static class KeepAliveRequestPacket extends OutboundPacket {
      public static final BackendPacketDecoder.KeepAliveRequestPacket.Companion COMPANION = new BackendPacketDecoder.KeepAliveRequestPacket.Companion(null);
      public final short packetId = 4098;

      public KeepAliveRequestPacket() {
         super(null);
      }

      @Override
      public short getPacketId() {
         return this.packetId;
      }

      @Override
      public byte[] encodePayload() {
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
         return byteArrayOutputStream.toByteArray();
      }

      public static final class Companion {
         public Companion() {
         }

         public final BackendPacketDecoder.KeepAliveRequestPacket decode(ByteBuffer byteBuffer) {
            return new BackendPacketDecoder.KeepAliveRequestPacket();
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public final static class RpcRequestPacket extends OutboundPacket {
      public static final BackendPacketDecoder.RpcRequestPacket.Companion COMPANION = new BackendPacketDecoder.RpcRequestPacket.Companion(null);
      public final int requestId;
      public final short actionId;
      public final byte[] payload;
      public final short packetId;

      public RpcRequestPacket(int requestId2, short actionId2, byte[] payload2) {
         super(null);
         this.requestId = requestId2;
         this.actionId = actionId2;
         this.payload = payload2;
         this.packetId = 4123;
      }

      @Override
      public short getPacketId() {
         return this.packetId;
      }

      @Override
      public byte[] encodePayload() {
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
         BinaryCodec.writeInt(byteArrayOutputStream, this.requestId);
         BinaryCodec.writeShort(byteArrayOutputStream, this.actionId);
         BinaryPacketCodec.sendByteArrayOutputStream(byteArrayOutputStream, this.payload);
         return byteArrayOutputStream.toByteArray();
      }

      public static final class Companion {
         public Companion() {
         }

         public final BackendPacketDecoder.RpcRequestPacket decode(ByteBuffer byteBuffer) {
            int idx = BinaryCodec.readInt(byteBuffer);
            short mask = BinaryCodec.readShort(byteBuffer);
            byte[] byteVals = BinaryPacketCodec.resolveFlagByte(byteBuffer);
            return new BackendPacketDecoder.RpcRequestPacket(idx, mask, byteVals);
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public final static class MetadataUpdatePacket extends OutboundPacket {
      public static final BackendPacketDecoder.MetadataUpdatePacket.Companion COMPANION = new BackendPacketDecoder.MetadataUpdatePacket.Companion(null);
      public final String key;
      public final String value;
      public final short packetId;

      public MetadataUpdatePacket(String key2, String value2) {
         super(null);
         this.key = key2;
         this.value = value2;
         this.packetId = 4122;
      }

      @Override
      public short getPacketId() {
         return this.packetId;
      }

      @Override
      public byte[] encodePayload() {
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
         BinaryCodec.writeString(byteArrayOutputStream, this.key);
         BinaryCodec.writeString(byteArrayOutputStream, this.value);
         return byteArrayOutputStream.toByteArray();
      }

      public static final class Companion {
         public Companion() {
         }

         public final BackendPacketDecoder.MetadataUpdatePacket decode(ByteBuffer byteBuffer) {
            String str = BinaryCodec.readString(byteBuffer);
            String text = BinaryCodec.readString(byteBuffer);
            return new BackendPacketDecoder.MetadataUpdatePacket(str, text);
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public final static class StatisticsSyncPacket extends OutboundPacket {
      public static final BackendPacketDecoder.StatisticsSyncPacket.Companion COMPANION = new BackendPacketDecoder.StatisticsSyncPacket.Companion(null);
      public final String accountId;
      public final AccountStatistics accountStatistics;
      public final Map profileStatistics;
      public final short packetId;
      public static final Json JSON_CODEC = JsonUtils.json(((kotlin.jvm.functions.Function1) jsonBuilder -> BackendPacketDecoder.StatisticsSyncPacket.configureJson((kotlinx.serialization.json.JsonBuilder) jsonBuilder)));
      public static final KSerializer ACCOUNT_STATS_SERIALIZER = AccountStatistics.Companion.serializer();
      public static final KSerializer PROFILE_STATS_MAP_SERIALIZER = BuiltinSerializersKt.MapSerializer(
         BuiltinSerializersKt.serializer(StringCompanionObject.INSTANCE), ProfileStatistics.Companion.serializer()
      );

      @Override
      public byte[] encodePayload() {
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
         BinaryCodec.writeString(byteArrayOutputStream, this.accountId);
         BinaryCodec.writeString(byteArrayOutputStream, JSON_CODEC.encodeToString(ACCOUNT_STATS_SERIALIZER, this.accountStatistics));
         BinaryCodec.writeString(byteArrayOutputStream, JSON_CODEC.encodeToString(PROFILE_STATS_MAP_SERIALIZER, this.profileStatistics));
         return byteArrayOutputStream.toByteArray();
      }

      public static final KSerializer getACCOUNT_STATS_SERIALIZER() {
         return ACCOUNT_STATS_SERIALIZER;
      }

      public static final Json getJSON_CODEC() {
         return JSON_CODEC;
      }

      public static final Unit configureJson(JsonBuilder jsonBuilder) {
         jsonBuilder.setIgnoreUnknownKeys(true);
         jsonBuilder.setEncodeDefaults(true);
         return Unit.INSTANCE;
      }

      @Override
      public short getPacketId() {
         return this.packetId;
      }

      public StatisticsSyncPacket(String accountId2, AccountStatistics accountStatistics2, Map profileStatistics2) {
         super(null);
         this.accountId = accountId2;
         this.accountStatistics = accountStatistics2;
         this.profileStatistics = profileStatistics2;
         this.packetId = 4121;
      }

      public static final KSerializer getPROFILE_STATS_MAP_SERIALIZER() {
         return PROFILE_STATS_MAP_SERIALIZER;
      }

      public static final class Companion {
         public final BackendPacketDecoder.StatisticsSyncPacket decode(ByteBuffer byteBuffer) {
            String str = BinaryCodec.readString(byteBuffer);
            AccountStatistics accountStatistics2 = (AccountStatistics)BackendPacketDecoder.StatisticsSyncPacket.getJSON_CODEC()
               .decodeFromString(BackendPacketDecoder.StatisticsSyncPacket.getACCOUNT_STATS_SERIALIZER(), BinaryCodec.readString(byteBuffer));
            Map map = (Map)BackendPacketDecoder.StatisticsSyncPacket.getJSON_CODEC().decodeFromString(BackendPacketDecoder.StatisticsSyncPacket.getPROFILE_STATS_MAP_SERIALIZER(), BinaryCodec.readString(byteBuffer));
            return new BackendPacketDecoder.StatisticsSyncPacket(str, accountStatistics2, map);
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }

         public Companion() {
         }
      }
   }

   public final static class HeartbeatPacket extends OutboundPacket {
      public static final BackendPacketDecoder.HeartbeatPacket.Companion COMPANION = new BackendPacketDecoder.HeartbeatPacket.Companion(null);
      public final short code;
      public final short primaryCode;

      public HeartbeatPacket(short code2) {
         super(null);
         this.code = code2;
         this.primaryCode = 4120;
      }

      public HeartbeatPacket(short shortVal, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            shortVal = 0;
         }

         this(shortVal);
      }

      @Override
      public short getPacketId() {
         return this.primaryCode;
      }

      @Override
      public byte[] encodePayload() {
         ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
         BinaryCodec.writeShort(byteArrayOutputStream, this.getPacketId());
         BinaryCodec.writeShort(byteArrayOutputStream, this.code);
         return byteArrayOutputStream.toByteArray();
      }

      public HeartbeatPacket() {
         this((short)0, 1, null);
      }

      public static final class Companion {
         public Companion() {
         }

         public final BackendPacketDecoder.HeartbeatPacket createByteBuffer(ByteBuffer byteBuffer) {
            short mask = BinaryCodec.readShort(byteBuffer);
            return new BackendPacketDecoder.HeartbeatPacket(mask);
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }
}
