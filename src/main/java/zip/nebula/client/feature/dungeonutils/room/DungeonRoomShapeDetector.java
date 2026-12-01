package zip.nebula.client.feature.dungeonutils.room;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class DungeonRoomShapeDetector {
   public static final DungeonRoomShapeDetector INSTANCE = new DungeonRoomShapeDetector();

   public final RoomTransform resolveEntry(DungeonRoomNameUtil dungeonRoomNameUtil) {
      RoomData data = dungeonRoomNameUtil.getRoom().getData();
      Iterable items = dungeonRoomNameUtil.getItems();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));

      for (Object item : items) {
         Pair pair = (Pair)item;
         list.add((DungeonRoom)pair.getFirst());
      }

      items = (List)list;
      list = new ArrayList();

      for (Object item2 : items) {
         DungeonRoom dungeonRoom = (DungeonRoom)item2;
         if (!dungeonRoom.isEnabled()) {
            list.add(item2);
         }
      }

      items = (List)list;
      HashSet set = new HashSet();
      ArrayList list2 = new ArrayList();

      for (Object item3 : items) {
         DungeonRoom dungeonRoom2 = (DungeonRoom)item3;
         Pair pair2 = TuplesKt.to(dungeonRoom2.getGridX(), dungeonRoom2.getGridZ());
         if (set.add(pair2)) {
            list2.add(item3);
         }
      }

      List list3 = list2;
      if (data.getCount() == 0 || list3.size() != data.getCount()) {
         return null;
      } else if (data.getType() == DungeonRoomCategory.FAIRY) {
         DungeonRoom dungeonRoom3 = (DungeonRoom)CollectionsKt.singleOrNull(list3);
         if (dungeonRoom3 == null) {
            return null;
         } else {
            DungeonRoom dungeonRoom4 = dungeonRoom3;
            return new RoomTransform(new BlockPos(dungeonRoom4.getGridX() - 15, 0, dungeonRoom4.getGridZ() - 15), 0);
         }
      } else {
         Iterator it = list3.iterator();

         Integer intVal;
         while (true) {
            if (!it.hasNext()) {
               intVal = null;
               break;
            }

            DungeonRoom dungeonRoom5 = (DungeonRoom)it.next();
            intVal = dungeonRoom5.getIndex();
            label82:
            if (intVal == null) {
               intVal = DungeonRoomCatalog.INSTANCE.resolveCountSecondary(dungeonRoom5.getGridX(), dungeonRoom5.getGridZ());
               if (intVal != null) {
                  Integer intVal2 = intVal;
                  int idx = intVal2.intValue();
                  intVal = idx > 0 ? intVal2 : null;
                  if ((idx > 0 ? intVal2 : null) != null) {
                     intVal2 = intVal;
                     idx = intVal2.intValue();
                     dungeonRoom5.setIndex(idx);
                     intVal = intVal2;
                     break label82;
                  }
               }

               intVal = null;
            }

            Integer intVal3 = intVal;
            if (intVal3 != null) {
               intVal = intVal3;
               break;
            }
         }

         if (intVal == null) {
            return null;
         } else {
            int index = intVal;
            String shape = data.getShape();
            Iterable iterable = list3;
            String str = shape;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item4 : iterable) {
               DungeonRoom dungeonRoom6 = (DungeonRoom)item4;
               list4.add(new BlockPos(dungeonRoom6.getGridX(), 0, dungeonRoom6.getGridZ()));
            }

            List list5 = (List)list4;
            return this.resolveEntry(str, list5, index, ((kotlin.jvm.functions.Function1) pos -> DungeonRoomShapeDetector.resolveFlag((BlockPos) pos)));
         }
      }
   }

   public final RoomTransform resolveEntry(String str, List list, int idx, Function1 callback) {
      byte sizeDp;
      label156: {
         label155: {
            switch (str.hashCode()) {
               case 76:
                  if (!str.equals("L")) {
                     return null;
                  }
                  break label155;
               case 50858:
                  if (!str.equals("1x1")) {
                     return null;
                  }

                  sizeDp = 1;
                  break label156;
               case 50859:
                  if (!str.equals("1x2")) {
                     return null;
                  }

                  sizeDp = 2;
                  break label156;
               case 50860:
                  if (!str.equals("1x3")) {
                     return null;
                  }
                  break label155;
               case 50861:
                  if (!str.equals("1x4")) {
                     return null;
                  }
                  break;
               case 51820:
                  if (!str.equals("2x2")) {
                     return null;
                  }
                  break;
               default:
                  return null;
            }

            sizeDp = 4;
            break label156;
         }

         sizeDp = 3;
      }

      byte sizeDp2 = sizeDp;
      List list2 = CollectionsKt.distinct(list);
      if (idx > 0 && list2.size() == sizeDp2) {
         List list3;
         if (Objects.equals(str, "L")) {
            Iterable iterable = list2;
            Collection list4 = new ArrayList();

            for (Object item : iterable) {
               BlockPos pos = (BlockPos)item;
               Iterable iterable2 = resolveItems(idx, pos.getX(), pos.getZ(), pos.getX(), pos.getZ());
               CollectionsKt.addAll(list4, iterable2);
            }

            list3 = (List)list4;
         } else {
            Iterable iterable3 = list2;
            Iterator it = iterable3.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            }

            BlockPos pos2 = (BlockPos)it.next();
            int index = 0;
            int x = pos2.getX();

            while (it.hasNext()) {
               BlockPos pos3 = (BlockPos)it.next();
               index = pos3.getX();
               if (x > index) {
                  x = index;
               }
            }

            iterable3 = list2;
            it = iterable3.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            }

            pos2 = (BlockPos)it.next();
            int index2 = 0;
            int z = pos2.getZ();

            while (it.hasNext()) {
               BlockPos pos4 = (BlockPos)it.next();
               index2 = pos4.getZ();
               if (z > index2) {
                  z = index2;
               }
            }

            iterable3 = list2;
            it = iterable3.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            }

            pos2 = (BlockPos)it.next();
            int index3 = 0;
            int x2 = pos2.getX();

            while (it.hasNext()) {
               BlockPos pos5 = (BlockPos)it.next();
               index3 = pos5.getX();
               if (x2 < index3) {
                  x2 = index3;
               }
            }

            iterable3 = list2;
            it = iterable3.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            }

            pos2 = (BlockPos)it.next();
            int index4 = 0;
            int z2 = pos2.getZ();

            while (it.hasNext()) {
               BlockPos pos6 = (BlockPos)it.next();
               index4 = pos6.getZ();
               if (z2 < index4) {
                  z2 = index4;
               }
            }

            list3 = resolveItems(idx, x, z, x2, z2);
         }

         List list5 = list3;
         List list6 = new ArrayList();

         for (Pair pair : ((Iterable<kotlin.Pair>)(list5))) {
            int index5 = ((Number)pair.component1()).intValue();
            BlockPos pos7 = (BlockPos)pair.component2();
            Boolean boolVal = (Boolean)callback.invoke(pos7);
            if (boolVal == null) {
               return null;
            }

            if (boolVal) {
               list6.add(new RoomTransform(new BlockPos(pos7.getX(), 0, pos7.getZ()), index5 * 90));
            }
         }

         return (RoomTransform)CollectionsKt.singleOrNull(CollectionsKt.distinct(list6));
      } else {
         return null;
      }
   }

   private static final List resolveItems(int idx, int offset, int step, int cursor, int count) {
      BlockPos[] posArr = new BlockPos[4];
      posArr[0] = new BlockPos(offset - 15, idx, step - 15);
      posArr[1] = new BlockPos(cursor + 15, idx, step - 15);
      posArr[2] = new BlockPos(cursor + 15, idx, count + 15);
      posArr[3] = new BlockPos(offset - 15, idx, count + 15);
      Iterable iterable = CollectionsKt.listOf(posArr);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      int index = 0;

      for (Object item : iterable) {
         int index2 = index++;
         if (index2 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         BlockPos pos = (BlockPos)item;
         list.add(TuplesKt.to(index2, pos));
      }

      return (List)list;
   }

   public static final Boolean resolveFlag(BlockPos pos) {
      LevelChunk levelChunk = DungeonRoomCatalog.INSTANCE.resolveLevelChunk(pos.getX(), pos.getZ());
      if (levelChunk != null) {
         BlockState blockState = levelChunk.getBlockState(pos);
         if (blockState != null) {
            BlockState blockState2 = blockState;
            return Objects.equals(blockState2.getBlock(), Blocks.DYED_TERRACOTTA.blue());
         }
      }

      return null;
   }
}
