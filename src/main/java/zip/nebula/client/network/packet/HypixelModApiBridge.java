package zip.nebula.client.network.packet;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import me.kbrewster.eventbus.Subscribe;
import net.azureaaron.hmapi.data.error.ErrorReason;
import net.azureaaron.hmapi.data.error.ModApiErrorReason;
import net.azureaaron.hmapi.events.HypixelPacketEvents;
import net.azureaaron.hmapi.network.HypixelNetworking;
import net.azureaaron.hmapi.network.packet.s2c.ErrorS2CPacket;
import net.azureaaron.hmapi.network.packet.s2c.HelloS2CPacket;
import net.azureaaron.hmapi.network.packet.s2c.HypixelS2CPacket;
import net.azureaaron.hmapi.network.packet.v1.s2c.LocationUpdateS2CPacket;
import net.azureaaron.hmapi.network.packet.v1.s2c.PlayerInfoS2CPacket;
import net.azureaaron.hmapi.network.packet.v2.s2c.PartyInfoS2CPacket;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.HelloPacketEvent;
import zip.nebula.client.event.InventoryEvents.ItemTooltipEvent;
import zip.nebula.client.event.PacketEvents.LocationPacketEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.PacketEvents.PartyInfoPacketEvent;
import zip.nebula.client.event.PacketEvents.PlayerInfoPacketEvent;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class HypixelModApiBridge {
   public static final HypixelModApiBridge INSTANCE = new HypixelModApiBridge();
   public static final Identifier identifier = Identifier.fromNamespaceAndPath("nebula", "last");

   private void updateErrorC(ErrorS2CPacket errorS2CPacket, String str) {
      if (errorS2CPacket.reason() != ModApiErrorReason.RATE_LIMITED) {
         int idx = errorS2CPacket.reason().id();
         ErrorReason errorReason = errorS2CPacket.reason();
         String text = errorReason instanceof Enum ? (errorReason instanceof Enum ? (Enum)errorReason : null).name() : null;
         int index = idx;
         NebulaRuntime.valueWithDefaults("Unexpected error on " + str + " hypixel packet: " + index + " - " + text, null, 2, null);
      }
   }

   public static final void onHypixelS2CPacket(HypixelS2CPacket hypixelS2CPacket) {
      if (hypixelS2CPacket instanceof ErrorS2CPacket) {
         INSTANCE.updateErrorC((ErrorS2CPacket)hypixelS2CPacket, "PlayerInfo");
      } else {
         new PlayerInfoPacketEvent((PlayerInfoS2CPacket)hypixelS2CPacket).postEvent();
      }
   }

   public static final void onHypixelS2CPacketSecondary(HypixelS2CPacket hypixelS2CPacket) {
      if (hypixelS2CPacket instanceof ErrorS2CPacket) {
         INSTANCE.updateErrorC((ErrorS2CPacket)hypixelS2CPacket, "Hello");
      } else {
         new HelloPacketEvent((HelloS2CPacket)hypixelS2CPacket).postEvent();
      }
   }

   public static final void updateItemStack(ItemStack stack, TooltipContext tooltipContext, TooltipFlag tooltipFlag, List list) {
      new ItemTooltipEvent(stack, list).postEvent();
   }

   public static final Unit registerObjectInt(Object2IntOpenHashMap object2IntOpenHashMap) {
      object2IntOpenHashMap.put(LocationUpdateS2CPacket.ID, 1);
      return Unit.INSTANCE;
   }

   public static final void onHypixelS2CPacketAlt(HypixelS2CPacket hypixelS2CPacket) {
      if (hypixelS2CPacket instanceof ErrorS2CPacket) {
         INSTANCE.updateErrorC((ErrorS2CPacket)hypixelS2CPacket, "LocationUpdate");
      } else {
         new LocationPacketEvent((LocationUpdateS2CPacket)hypixelS2CPacket).postEvent();
      }
   }

   public static final void onHypixelS2CPacketFallback(HypixelS2CPacket hypixelS2CPacket) {
      if (hypixelS2CPacket instanceof ErrorS2CPacket) {
         INSTANCE.updateErrorC((ErrorS2CPacket)hypixelS2CPacket, "PartyInfo");
      } else {
         new PartyInfoPacketEvent((PartyInfoS2CPacket)hypixelS2CPacket).postEvent();
      }
   }

   static {
      HypixelPacketEvents.HELLO.register(((net.azureaaron.hmapi.events.HypixelPacketEvents.PacketCallback) HypixelModApiBridge::onHypixelS2CPacketSecondary));
      HypixelPacketEvents.PARTY_INFO.register(((net.azureaaron.hmapi.events.HypixelPacketEvents.PacketCallback) HypixelModApiBridge::onHypixelS2CPacketFallback));
      HypixelPacketEvents.PLAYER_INFO.register(((net.azureaaron.hmapi.events.HypixelPacketEvents.PacketCallback) HypixelModApiBridge::onHypixelS2CPacket));
      HypixelPacketEvents.LOCATION_UPDATE.register(((net.azureaaron.hmapi.events.HypixelPacketEvents.PacketCallback) HypixelModApiBridge::onHypixelS2CPacketAlt));
      final kotlin.jvm.functions.Function1 captured1 = object2IntOpenHashMap -> HypixelModApiBridge.registerObjectInt((it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap) object2IntOpenHashMap);
      HypixelNetworking.registerToEvents(
         (Object2IntMap)Util.make(new Object2IntOpenHashMap(), ((java.util.function.Consumer) arg -> HypixelModApiBridge.updateHandler(captured1, arg)))
      );
      ItemTooltipCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, identifier);
      ItemTooltipCallback.EVENT.register(identifier, ((net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback) HypixelModApiBridge::updateItemStack));
   }

   @Subscribe(
      priority = -10
   )
   public final void onPre(MinecraftTickEvent.Pre pre) {
      if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
         new ClientTickEvent.Start().postEvent();
      }
   }

   @Subscribe(
      priority = -10
   )
   public final void onPost(MinecraftTickEvent.Post post) {
      if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
         new ClientTickEvent.End().postEvent();
      }
   }

   public static final void updateHandler(Function1 callback, Object obj) {
      callback.invoke(obj);
   }
}
