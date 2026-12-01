package zip.nebula.client.feature.dungeonutils.map;

import kotlin.Pair;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.protocol.game.ClientboundMapItemDataPacket;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
public final class DungeonMapCoordinateMapper {
   public static final DungeonMapCoordinateMapper INSTANCE = new DungeonMapCoordinateMapper();
   public static Pair pair = new Pair(5, 5);
   public static int count = 16;
   public static double AMOUNT = 0.625;
   public static int secondaryCount = 4;
   public static boolean active;
   public static MapItemSavedData mapData;
   public static boolean secondaryActive;

   public final float resolveAmount(double doubleVal) {
      return (float)((doubleVal - (double)-185) * AMOUNT + ((Number)pair.getSecond()).doubleValue() + (double)((float)count / 2.0F));
   }

   public final int getSecondaryCount() {
      return secondaryCount;
   }

   public final int getCount() {
      return count;
   }

   public final void setSecondaryActive(boolean flag) {
      secondaryActive = flag;
   }

   public final void setActive(boolean flag) {
      active = flag;
   }

   public final boolean isMapperReady() {
      Pair pair2 = this.resolveMapData();
      int idx = ((Number)pair2.component1()).intValue();
      int index = ((Number)pair2.component2()).intValue();
      Integer intVal = index;
      Integer[] intVals = new Integer[]{16, 18};
      if (!NebulaRuntime.isPayloadAlt(intVal, intVals)) {
         return false;
      } else {
         count = index;
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         Pair pair3;
         if (secondaryUi != null && secondaryUi == 0) {
            pair3 = new Pair(22, 22);
         } else {
            int index2 = 1;
            if (secondaryUi != null && secondaryUi == index2) {
               pair3 = new Pair(22, 11);
            } else {
               label55: {
                  index2 = (byte)2;
                  if (secondaryUi == null || secondaryUi != index2) {
                     index2 = (byte)3;
                     if (secondaryUi == null || secondaryUi != index2) {
                        index2 = idx & 127;
                        int index3 = idx >> 7;
                        pair3 = new Pair(index2 % (count + 4), index3 % (count + 4));
                        break label55;
                     }
                  }

                  pair3 = new Pair(11, 11);
               }
            }
         }

         pair = pair3;
         AMOUNT = (double)(count + secondaryCount) / (double)32;
         return true;
      }
   }

   public final float resolveAmountSecondary(double doubleVal) {
      return (float)((doubleVal - (double)-185) * AMOUNT + ((Number)pair.getFirst()).doubleValue() + (double)((float)count / 2.0F));
   }

   public final Pair getPair() {
      return pair;
   }

   public final int resolveCount(MapDecoration mapDecoration) {
      return mapDecoration.y() + 128 >> 1;
   }

   public final MapItemSavedData getMapData() {
      return mapData;
   }

   public final int resolveCountSecondary(MapDecoration mapDecoration) {
      return mapDecoration.x() + 128 >> 1;
   }

   public final void setMapData(MapItemSavedData mapItemSavedData) {
      mapData = mapItemSavedData;
   }

   public final float resolveFactor(MapDecoration mapDecoration) {
      return (float)mapDecoration.rot() * 22.5F;
   }

   public final boolean isActive() {
      return active;
   }

   @Subscribe
   public final void onPre(PacketProcessEvent.Pre pre) {
      if (DungeonBossPhaseTracker.INSTANCE.isActive() && pre.getPacket() instanceof ClientboundMapItemDataPacket) {
         MapId mapId = ((ClientboundMapItemDataPacket)pre.getPacket()).mapId();
         mapData = MinecraftAccessor.getLevel().getMapData(mapId);
         if (mapData == null) {
            mapData = MapItemSavedData.createForClient(
               ((ClientboundMapItemDataPacket)pre.getPacket()).scale(),
               ((ClientboundMapItemDataPacket)pre.getPacket()).locked(),
               MinecraftAccessor.getLevel().dimension()
            );
            MinecraftAccessor.getLevel().overrideMapData(mapId, mapData);
         }

         secondaryActive = true;
      }
   }

   public final boolean isSecondaryActive() {
      return secondaryActive;
   }

   private Pair resolveMapData() {
      int idx = 0;
      int index = 0;
      if (mapData != null && mapData.colors != null) {
         byte[] colors = mapData.colors;
         int index2 = 0;
         int index3 = 0;

         for (int i = colors.length; index3 < i; index3++) {
            byte sizeDp = colors[index3];
            int index4 = index2++;
            if (sizeDp == 30) {
               if (index == 0) {
                  idx = index4;
               }

               index++;
            } else {
               if (index >= 16) {
                  return new Pair(idx, index);
               }

               index = 0;
            }
         }
      }

      return new Pair(idx, index);
   }
}
