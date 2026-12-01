package zip.nebula.client.feature.carnival;

import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;

public interface CarnivalMinigame {
   void onGameStart();

   default void onContainerClick(EntityTrackEvent entityTrackEvent) {
   }

   default void onBlockUpdate(BlockUpdateEvent.Changed changed) {
   }

   String getGameName();

   Vec3 getStartPosition();

   String getNpcName();

   String getStartChatTrigger();

   void onGameStop();

   default void onPacketReceive(PacketProcessEvent.Pre pre) {
   }

   String getEndChatTrigger();

   default void onClientTick(PacketEvent.Send send) {
   }

   default void onRenderWorld(Render3DEvent render3DEvent) {
   }

   default void onChatMessage(ChatEvent.Receive receive) {
   }
}
