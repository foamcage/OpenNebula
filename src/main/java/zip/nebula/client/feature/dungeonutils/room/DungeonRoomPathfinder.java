package zip.nebula.client.feature.dungeonutils.room;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;

import zip.nebula.client.feature.dungeonutils.map.DungeonDoor;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoorType;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
public final class DungeonRoomPathfinder {
   public static final DungeonRoomPathfinder INSTANCE = new DungeonRoomPathfinder();
   public static final int[][] intArrayArray;

   public final List resolveItems(DungeonRoom dungeonRoom, DungeonRoom dungeonRoom2) {
      if (!RestrictedDungeonRooms.INSTANCE.isRestrictedRoom(dungeonRoom.getData()) && !RestrictedDungeonRooms.INSTANCE.isRestrictedRoom(dungeonRoom2.getData())) {
         int idx = this.resolveCount(dungeonRoom2.getGridX());
         int index = this.resolveCountSecondary(dungeonRoom2.getGridZ());
         PriorityQueue priorityQueue = new PriorityQueue();
         HashSet set = new HashSet();
         DungeonRoomPathfinder.StateSnapshot stateSnapshot = new DungeonRoomPathfinder.StateSnapshot(dungeonRoom, null, idx, index);
         priorityQueue.add(stateSnapshot);

         while (!priorityQueue.isEmpty()) {
            DungeonRoomPathfinder.StateSnapshot stateSnapshot2 = (DungeonRoomPathfinder.StateSnapshot)priorityQueue.poll();
            if (stateSnapshot2.getEntry() == dungeonRoom2) {
               return this.resolveItems(stateSnapshot2);
            }

            if (set.add(stateSnapshot2.getExtraCount())) {
               for (DungeonRoomPathfinder.StateSnapshot stateSnapshot3 : ((Iterable<DungeonRoomPathfinder.StateSnapshot>)(this.resolveItems(stateSnapshot2, idx, index)))) {
                  if (!RestrictedDungeonRooms.INSTANCE.isRestrictedRoom(stateSnapshot3.getEntry().getData()) && !set.contains(stateSnapshot3.getExtraCount())) {
                     priorityQueue.add(stateSnapshot3);
                  }
               }
            }
         }

         return CollectionsKt.emptyList();
      } else {
         return CollectionsKt.emptyList();
      }
   }

   private List resolveItems(DungeonRoomPathfinder.StateSnapshot stateSnapshot, int idx, int offset) {
      List list = new ArrayList();
      DungeonGridCell[] clientInterfaceArray = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray();
      int[][] idxsArr = intArrayArray;
      int index = 0;

      for (int i = ((Object[])idxsArr).length; index < i; index++) {
         int[] idxs = idxsArr[index];
         int index2 = idxs[0];
         int index3 = idxs[1];
         int index4 = stateSnapshot.getAltCount() + index2;
         int index5 = stateSnapshot.getFallbackCount() + index3;
         int index6 = stateSnapshot.getAltCount() * 2 + index2;
         int index7 = stateSnapshot.getFallbackCount() * 2 + index3;
         if (((0 <= index4) && (index4 < 6)) && ((0 <= index5) && (index5 < 6)) && ((0 <= index6) && (index6 < 11)) && ((0 <= index7) && (index7 < 11))) {
            int index8 = index4 * 2 + index5 * 22;
            Object orNull = ArraysKt.getOrNull(clientInterfaceArray, index8);
            if (orNull instanceof DungeonRoom) {
               DungeonRoom dungeonRoom = (orNull instanceof DungeonRoom ? (DungeonRoom)orNull : null);
               orNull = ArraysKt.getOrNull(clientInterfaceArray, index6 + index7 * 11);
               DungeonDoor dungeonDoor = orNull instanceof DungeonDoor ? (DungeonDoor)orNull : null;
               if (dungeonDoor == null || dungeonDoor.isOpened() || dungeonDoor.getType() != DungeonDoorType.WITHER && dungeonDoor.getType() != DungeonDoorType.BLOOD) {
                  boolean flag = dungeonRoom.getUnknown() == stateSnapshot.getEntry().getUnknown();
                  if (flag || dungeonDoor != null) {
                     list.add(new DungeonRoomPathfinder.StateSnapshot(dungeonRoom, stateSnapshot, idx, offset));
                  }
               }
            }
         }
      }

      return list;
   }

   private List resolveItems(DungeonRoomPathfinder.StateSnapshot stateSnapshot) {
      List list = new ArrayList();
      DungeonRoomNameUtil dungeonRoomNameUtil = null;
      DungeonRoom dungeonRoom = null;
      int auxCount = stateSnapshot.getAuxCount();

      for (DungeonRoomPathfinder.StateSnapshot stateSnapshot2 = stateSnapshot; stateSnapshot2 != null; stateSnapshot2 = stateSnapshot2.getSecondaryEntry()) {
         DungeonRoomNameUtil unknown = stateSnapshot2.getEntry().getUnknown();
         if (unknown == null) {
            break;
         }

         DungeonRoomNameUtil dungeonRoomNameUtil2 = unknown;
         DungeonRoom dungeonRoom2 = dungeonRoomNameUtil != dungeonRoomNameUtil2 ? dungeonRoom : null;
         if (dungeonRoom2 != null || stateSnapshot2.getAuxCount() == auxCount) {
            list.add(new RoomCandidate(dungeonRoomNameUtil2, stateSnapshot2.getEntry(), dungeonRoom2, auxCount - stateSnapshot2.getAuxCount()));
         }

         dungeonRoom = stateSnapshot2.getEntry();
         dungeonRoomNameUtil = dungeonRoom.getUnknown();
      }

      CollectionsKt.reverse(list);
      return list;
   }

   private int resolveCount(int idx) {
      return idx - -185 + 15 >> 5;
   }

   private int resolveCountSecondary(int idx) {
      return idx - -185 + 15 >> 5;
   }

   public static final int resolveCount(DungeonRoomPathfinder dungeonRoomPathfinder, int idx) {
      return dungeonRoomPathfinder.resolveCount(idx);
   }

   public static final int resolveCountSecondary(DungeonRoomPathfinder dungeonRoomPathfinder, int idx) {
      return dungeonRoomPathfinder.resolveCountSecondary(idx);
   }

   static {
      int[][] idxsArr = new int[4][];
      int[] idxs = new int[]{0, 1};
      idxsArr[0] = idxs;
      idxs = new int[]{1, 0};
      idxsArr[1] = idxs;
      idxs = new int[]{0, -1};
      idxsArr[2] = idxs;
      idxs = new int[]{-1, 0};
      idxsArr[3] = idxs;
      intArrayArray = idxsArr;
   }



   public static final class StateSnapshot implements Comparable {
      public final DungeonRoom entry;
      public final DungeonRoomPathfinder.StateSnapshot secondaryEntry;
      public final int count;
      public final int secondaryCount;
      public final int altCount;
      public final int fallbackCount;
      public final int extraCount;
      public int auxCount;

      public StateSnapshot(DungeonRoom entry2, DungeonRoomPathfinder.StateSnapshot secondaryEntry2, int count2, int secondaryCount2) {
         this.entry = entry2;
         this.secondaryEntry = secondaryEntry2;
         this.count = count2;
         this.secondaryCount = secondaryCount2;
         this.altCount = DungeonRoomPathfinder.resolveCount(DungeonRoomPathfinder.INSTANCE, this.entry.getGridX());
         this.fallbackCount = DungeonRoomPathfinder.resolveCountSecondary(DungeonRoomPathfinder.INSTANCE, this.entry.getGridZ());
         this.extraCount = this.altCount + this.fallbackCount * 6;
         DungeonRoomPathfinder.StateSnapshot stateSnapshot = this;
         int idx;
         if (this.secondaryEntry != null) {
            DungeonRoomPathfinder.StateSnapshot secondaryEntry3 = this.secondaryEntry;
            int index = secondaryEntry3.auxCount + 1;
            stateSnapshot = this;
            idx = index;
         } else {
            idx = 0;
         }

         stateSnapshot.auxCount = idx;
      }

      public final DungeonRoom getEntry() {
         return this.entry;
      }

      public final DungeonRoomPathfinder.StateSnapshot getSecondaryEntry() {
         return this.secondaryEntry;
      }

      public final int getAltCount() {
         return this.altCount;
      }

      public final int getFallbackCount() {
         return this.fallbackCount;
      }

      public final int getExtraCount() {
         return this.extraCount;
      }

      public final int getAuxCount() {
         return this.auxCount;
      }

      private int getAuxCountComponent() {
         return this.auxCount;
      }

      private int resolveAltCount() {
         return Math.abs(this.altCount - this.count) + Math.abs(this.fallbackCount - this.secondaryCount);
      }

      private int resolveCount() {
         return this.getAuxCountComponent() + this.resolveAltCount();
      }

      public int compareCount(DungeonRoomPathfinder.StateSnapshot stateSnapshot) {
         return Intrinsics.compare(this.resolveCount(), stateSnapshot.resolveCount());
      }

      @Override
      public boolean equals(Object other) {
         return other instanceof DungeonRoomPathfinder.StateSnapshot && ((DungeonRoomPathfinder.StateSnapshot)other).extraCount == this.extraCount;
      }

      @Override
      public int hashCode() {
         return this.extraCount;
      }

      @Override
      public int compareTo(Object obj) {
         return this.compareCount((DungeonRoomPathfinder.StateSnapshot)obj);
      }
   }
}
