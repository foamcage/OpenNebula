package zip.nebula.client.feature.debug;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.common.CommonPacketTypes;
import net.minecraft.network.protocol.configuration.ConfigurationPacketTypes;
import net.minecraft.network.protocol.cookie.CookiePacketTypes;
import net.minecraft.network.protocol.game.ClientboundBlockDestructionPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundBlockEventPacket;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.GamePacketTypes;
import net.minecraft.network.protocol.handshake.HandshakePacketTypes;
import net.minecraft.network.protocol.login.LoginPacketTypes;
import net.minecraft.network.protocol.ping.PingPacketTypes;
import net.minecraft.network.protocol.status.StatusPacketTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.failsafes.RecordingFeature;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class PacketDumpFormatter {
   public static final PacketDumpFormatter INSTANCE;
   public static final long TIMESTAMP;
   public static final ArrayDeque queue;
   public static final Set itemSet;
   public static volatile Vec3 vec;
   public static volatile int count;
   public static volatile Map lookupMap;
   public static final ConcurrentHashMap concurrentMap;

   // $VF: Extended synchronized range to monitorexit
   public final String getLabel() {
      Instant instant = System.INSTANCE.now();
      ArrayDeque arrayDeque = queue;
      List list;
      synchronized (arrayDeque) {
         INSTANCE.applyStartedAt(instant);
         List list2 = CollectionsKt.toList(queue);
         list = list2;
      }

      List list3 = list;
      return KotlinStringUtils.joinToString(list3, "\n", ((kotlin.jvm.functions.Function1) packetHolder -> PacketDumpFormatter.resolveTextForPacketHolder((PacketDumpFormatter.PacketHolder) packetHolder)));
   }

   @Subscribe
   public final void onSend(PacketEvent.Send send) {
      this.applyPacket(send.getPacket(), "SEND");
   }


   private boolean canHandlePacket(Packet packet) {
      return !(itemSet.contains(packet.type())) && ((
            packet instanceof ClientboundBlockDestructionPacket
               ? this.canHandleDistance(
                  (double)((ClientboundBlockDestructionPacket)packet).getPos().getX(),
                  (double)((ClientboundBlockDestructionPacket)packet).getPos().getY(),
                  (double)((ClientboundBlockDestructionPacket)packet).getPos().getZ()
               )
               : (
                  packet instanceof ClientboundBlockEntityDataPacket
                     ? this.canHandleDistance(
                        (double)((ClientboundBlockEntityDataPacket)packet).getPos().getX(),
                        (double)((ClientboundBlockEntityDataPacket)packet).getPos().getY(),
                        (double)((ClientboundBlockEntityDataPacket)packet).getPos().getZ()
                     )
                     : (
                        packet instanceof ClientboundBlockEventPacket
                           ? this.canHandleDistance(
                              (double)((ClientboundBlockEventPacket)packet).getPos().getX(),
                              (double)((ClientboundBlockEventPacket)packet).getPos().getY(),
                              (double)((ClientboundBlockEventPacket)packet).getPos().getZ()
                           )
                           : (
                              packet instanceof ClientboundBlockUpdatePacket
                                 ? this.canHandleDistance(
                                    (double)((ClientboundBlockUpdatePacket)packet).getPos().getX(),
                                    (double)((ClientboundBlockUpdatePacket)packet).getPos().getY(),
                                    (double)((ClientboundBlockUpdatePacket)packet).getPos().getZ()
                                 )
                                 : (
                                    packet instanceof ClientboundLevelEventPacket
                                       ? ((ClientboundLevelEventPacket)packet).isGlobalEvent()
                                          || this.canHandleDistance(
                                             (double)((ClientboundLevelEventPacket)packet).getPos().getX(),
                                             (double)((ClientboundLevelEventPacket)packet).getPos().getY(),
                                             (double)((ClientboundLevelEventPacket)packet).getPos().getZ()
                                          )
                                       : (
                                          packet instanceof ClientboundSoundPacket
                                             ? this.canHandleDistance(
                                                ((ClientboundSoundPacket)packet).getX(),
                                                ((ClientboundSoundPacket)packet).getY(),
                                                ((ClientboundSoundPacket)packet).getZ()
                                             )
                                             : (
                                                packet instanceof ClientboundLevelParticlesPacket
                                                   ? this.canHandleDistance(
                                                      ((ClientboundLevelParticlesPacket)packet).getX(),
                                                      ((ClientboundLevelParticlesPacket)packet).getY(),
                                                      ((ClientboundLevelParticlesPacket)packet).getZ()
                                                   )
                                                   : (
                                                      packet instanceof ClientboundSetEntityMotionPacket
                                                         ? lookupMap.containsKey(((ClientboundSetEntityMotionPacket)packet).id())
                                                         : (
                                                            packet instanceof ClientboundEntityPositionSyncPacket
                                                               ? this.canHandleCount(((ClientboundEntityPositionSyncPacket)packet).id())
                                                               : (
                                                                  packet instanceof ClientboundMoveEntityPacket
                                                                     ? this.canHandleCount(((ClientboundMoveEntityPacket)packet).entityId)
                                                                     : (
                                                                        !(packet instanceof ClientboundRotateHeadPacket) || (this.canHandleCount(((ClientboundRotateHeadPacket)packet).entityId))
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
         ));
   }

   public static final boolean matchesFunction(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }


   private boolean canHandleCount(int idx) {
      if (idx != count && !Objects.equals(lookupMap.get(idx), false)) {
         long nowMs = java.lang.System.currentTimeMillis();
         Long val = (Long)concurrentMap.get(idx);
         if (val != null && nowMs - val < KotlinStdlib.durationInWholeMillis(TIMESTAMP)) {
            return false;
         } else {
            concurrentMap.put(idx, nowMs);
            return true;
         }
      } else {
         return true;
      }
   }

   @Subscribe
   public final void onReceive(PacketEvent.Receive receive) {
      this.applyPacket(receive.getPacket(), "RECV");
   }

   private boolean canHandleDistance(double doubleVal, double doubleVal2, double doubleVal3) {
      boolean flag;
      if (vec != null) {
         double distSq = vec.distanceToSqr(doubleVal, doubleVal2, doubleVal3);
         flag = !(distSq < 900.0);
      } else {
         flag = false;
      }

      return !flag;
   }

   static {

      INSTANCE = new PacketDumpFormatter();
      TIMESTAMP = DurationKt.toDuration(1, DurationUnit.SECONDS);
      queue = new ArrayDeque();
      PacketType[] packetTypes = new PacketType[]{
         CommonPacketTypes.CLIENTBOUND_CUSTOM_REPORT_DETAILS,
         CommonPacketTypes.CLIENTBOUND_RESOURCE_PACK_POP,
         CommonPacketTypes.CLIENTBOUND_RESOURCE_PACK_PUSH,
         CommonPacketTypes.CLIENTBOUND_SERVER_LINKS,
         CommonPacketTypes.CLIENTBOUND_STORE_COOKIE,
         CommonPacketTypes.CLIENTBOUND_UPDATE_TAGS,
         CommonPacketTypes.SERVERBOUND_CLIENT_INFORMATION,
         CommonPacketTypes.SERVERBOUND_CUSTOM_CLICK_ACTION,
         CommonPacketTypes.SERVERBOUND_CUSTOM_PAYLOAD,
         CommonPacketTypes.SERVERBOUND_RESOURCE_PACK,
         ConfigurationPacketTypes.CLIENTBOUND_CODE_OF_CONDUCT,
         ConfigurationPacketTypes.CLIENTBOUND_FINISH_CONFIGURATION,
         ConfigurationPacketTypes.CLIENTBOUND_REGISTRY_DATA,
         ConfigurationPacketTypes.CLIENTBOUND_RESET_CHAT,
         ConfigurationPacketTypes.CLIENTBOUND_SELECT_KNOWN_PACKS,
         ConfigurationPacketTypes.CLIENTBOUND_UPDATE_ENABLED_FEATURES,
         ConfigurationPacketTypes.SERVERBOUND_ACCEPT_CODE_OF_CONDUCT,
         ConfigurationPacketTypes.SERVERBOUND_FINISH_CONFIGURATION,
         ConfigurationPacketTypes.SERVERBOUND_SELECT_KNOWN_PACKS,
         CookiePacketTypes.CLIENTBOUND_COOKIE_REQUEST,
         CookiePacketTypes.SERVERBOUND_COOKIE_RESPONSE,
         LoginPacketTypes.CLIENTBOUND_CUSTOM_QUERY,
         LoginPacketTypes.CLIENTBOUND_HELLO,
         LoginPacketTypes.CLIENTBOUND_LOGIN_COMPRESSION,
         LoginPacketTypes.CLIENTBOUND_LOGIN_FINISHED,
         LoginPacketTypes.SERVERBOUND_CUSTOM_QUERY_ANSWER,
         LoginPacketTypes.SERVERBOUND_HELLO,
         LoginPacketTypes.SERVERBOUND_KEY,
         LoginPacketTypes.SERVERBOUND_LOGIN_ACKNOWLEDGED,
         PingPacketTypes.CLIENTBOUND_PONG_RESPONSE,
         PingPacketTypes.SERVERBOUND_PING_REQUEST,
         StatusPacketTypes.CLIENTBOUND_STATUS_RESPONSE,
         StatusPacketTypes.SERVERBOUND_STATUS_REQUEST,
         HandshakePacketTypes.CLIENT_INTENTION,
         GamePacketTypes.CLIENTBOUND_BUNDLE,
         GamePacketTypes.CLIENTBOUND_BUNDLE_DELIMITER,
         GamePacketTypes.CLIENTBOUND_CHUNKS_BIOMES,
         GamePacketTypes.CLIENTBOUND_COMMAND_SUGGESTIONS,
         GamePacketTypes.CLIENTBOUND_COMMANDS,
         GamePacketTypes.CLIENTBOUND_CUSTOM_CHAT_COMPLETIONS,
         GamePacketTypes.CLIENTBOUND_DEBUG_BLOCK_VALUE,
         GamePacketTypes.CLIENTBOUND_DEBUG_CHUNK_VALUE,
         GamePacketTypes.CLIENTBOUND_DEBUG_ENTITY_VALUE,
         GamePacketTypes.CLIENTBOUND_DEBUG_EVENT,
         GamePacketTypes.CLIENTBOUND_DEBUG_SAMPLE,
         GamePacketTypes.CLIENTBOUND_GAME_TEST_HIGHLIGHT_POS,
         GamePacketTypes.CLIENTBOUND_LEVEL_CHUNK_WITH_LIGHT,
         GamePacketTypes.CLIENTBOUND_LIGHT_UPDATE,
         GamePacketTypes.CLIENTBOUND_MOVE_MINECART_ALONG_TRACK,
         GamePacketTypes.CLIENTBOUND_SECTION_BLOCKS_UPDATE,
         GamePacketTypes.CLIENTBOUND_TAG_QUERY,
         GamePacketTypes.CLIENTBOUND_TEST_INSTANCE_BLOCK_STATUS,
         GamePacketTypes.CLIENTBOUND_UPDATE_RECIPES,
         GamePacketTypes.SERVERBOUND_BLOCK_ENTITY_TAG_QUERY,
         GamePacketTypes.SERVERBOUND_CHAT,
         GamePacketTypes.SERVERBOUND_CHAT_ACK,
         GamePacketTypes.SERVERBOUND_CHAT_COMMAND,
         GamePacketTypes.SERVERBOUND_CHAT_COMMAND_SIGNED,
         GamePacketTypes.SERVERBOUND_CHAT_SESSION_UPDATE,
         GamePacketTypes.SERVERBOUND_COMMAND_SUGGESTION,
         GamePacketTypes.SERVERBOUND_DEBUG_SUBSCRIPTION_REQUEST,
         GamePacketTypes.SERVERBOUND_EDIT_BOOK,
         GamePacketTypes.SERVERBOUND_ENTITY_TAG_QUERY,
         GamePacketTypes.SERVERBOUND_JIGSAW_GENERATE,
         GamePacketTypes.SERVERBOUND_MOVE_VEHICLE,
         GamePacketTypes.SERVERBOUND_PADDLE_BOAT,
         GamePacketTypes.SERVERBOUND_RENAME_ITEM,
         GamePacketTypes.SERVERBOUND_SET_COMMAND_BLOCK,
         GamePacketTypes.SERVERBOUND_SET_COMMAND_MINECART,
         GamePacketTypes.SERVERBOUND_SET_CREATIVE_MODE_SLOT,
         GamePacketTypes.SERVERBOUND_SET_JIGSAW_BLOCK,
         GamePacketTypes.SERVERBOUND_SET_STRUCTURE_BLOCK,
         GamePacketTypes.SERVERBOUND_SET_TEST_BLOCK,
         GamePacketTypes.SERVERBOUND_SIGN_UPDATE,
         GamePacketTypes.SERVERBOUND_TEST_INSTANCE_BLOCK_ACTION
      };
      itemSet = SetsKt.setOf(packetTypes);
      count = -1;
      lookupMap = MapsKt.emptyMap();
      concurrentMap = new ConcurrentHashMap();
   }

   public static final CharSequence resolveTextForPacketHolder(PacketDumpFormatter.PacketHolder packetHolder) {

      Object obj;
      try {
         obj = KotlinResultUtils.of(packetHolder.getStartedAt() + " " + PacketLoggerFeature.INSTANCE.resolveLabelForPayload(packetHolder.getPacket(), packetHolder.getLabel(), true));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      Object ex = KotlinResultUtils.exceptionOrNull(obj);
      if (ex == null) {
         ex = ((obj));
      } else {
         obj = ex;
         Instant startedAt = packetHolder.getStartedAt();
         String label = packetHolder.getLabel();
         String simpleName = packetHolder.getPacket().getClass().getSimpleName();
         String message = ((Throwable) obj).getMessage();
         String str = simpleName;
         String text = label;
         ex = ((startedAt + " [" + text + "] " + str + " { error: " + message + " }"));
      }

      return (CharSequence)ex;
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (RecordingFeature.INSTANCE.isActive()) {
         Map map;
         label67: {
            LocalPlayer player = MinecraftAccessor.getInstance().player;
            vec = player != null ? player.position() : null;
            count = player != null ? player.getId() : -1;
            ClientLevel level = MinecraftAccessor.getInstance().level;
            if (level != null) {
               Iterable iterable = level.entitiesForRendering();
               if (iterable != null) {
                  Collection list = new ArrayList();

                  for (Object item : iterable) {
                     Entity entity = (Entity)item;
                     if (INSTANCE.canHandleDistance(entity.getX(), entity.getY(), entity.getZ())) {
                        list.add(item);
                     }
                  }

                  Iterable iterable2 = (List)list;
                  int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable2, 10)), 16);
                  Map map2 = new LinkedHashMap(idx);

                  for (Object item2 : iterable2) {
                     Entity entity2 = (Entity)item2;
                     Pair pair = TuplesKt.to(entity2.getId(), entity2 instanceof RemotePlayer && MobHeadTextureUtil.matchesPlayerPrimary((Player)entity2));
                     map2.put(pair.getFirst(), pair.getSecond());
                  }

                  map = map2;
                  break label67;
               }
            }

            map = null;
         }

         if (map == null) {
            map = MapsKt.emptyMap();
         }

         lookupMap = map;
         long nowMs = java.lang.System.currentTimeMillis();
         final kotlin.jvm.functions.Function1 captured1 = longVal -> PacketDumpFormatter.matchesTimestamp(nowMs, (java.lang.Long) longVal);
         concurrentMap.values().removeIf(((java.util.function.Predicate) arg -> PacketDumpFormatter.matchesFunction(captured1, arg)));
      }
   }

   // $VF: Extended synchronized range to monitorexit
   private void applyPacket(Packet packet, String str) {
      if (RecordingFeature.INSTANCE.isActive() && this.canHandlePacket(packet)) {
         ArrayDeque arrayDeque = queue;
         synchronized (arrayDeque) {
            Instant instant = System.INSTANCE.now();
            INSTANCE.applyStartedAt(instant);
            queue.addLast(new PacketDumpFormatter.PacketHolder(packet, str, instant));

            while (queue.size() > 100000) {
               queue.removeFirst();
            }

         }
      }
   }

   private void applyStartedAt(Instant instant) {
      while (true) {
         boolean flag;
         label28: {
            PacketDumpFormatter.PacketHolder packetHolder = (PacketDumpFormatter.PacketHolder)queue.peekFirst();
            if (packetHolder != null) {
               Instant startedAt = packetHolder.getStartedAt();
               if (startedAt != null) {
                  Instant instant2 = startedAt;
                  flag = instant2.compareTo(KotlinReflectBridge.Instant_minus_LRDsOJo(instant, DurationKt.toDuration(30, DurationUnit.SECONDS))) <= 0;
                  break label28;
               }
            }

            flag = false;
         }

         if (!flag) {
            return;
         }

         queue.removeFirst();
      }
   }

   public static final boolean matchesTimestamp(long longVal, Long longVal2) {
      return longVal - longVal2 >= KotlinStdlib.durationInWholeMillis(TIMESTAMP);
   }

   public static final class PacketHolder {
      public final Packet packet;
      public final String label;
      public final Instant startedAt;

      public final String getLabel() {
         return this.label;
      }

      public final Packet getPacket() {
         return this.packet;
      }

      public PacketHolder(Packet packet2, String label2, Instant startedAt2) {
         this.packet = packet2;
         this.label = label2;
         this.startedAt = startedAt2;
      }

      public final Instant getStartedAt() {
         return this.startedAt;
      }
   }
}
