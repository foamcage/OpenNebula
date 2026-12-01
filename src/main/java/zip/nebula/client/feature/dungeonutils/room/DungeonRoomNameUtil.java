package zip.nebula.client.feature.dungeonutils.room;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.feature.dungeonsolvers.puzzle.DungeonPuzzleType;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
public final class DungeonRoomNameUtil {
   public String unknown;
   public Pair pair;
   public Pair pairPrimary;
   public boolean enabled;
   public RoomTransform roomTransform;
   public DungeonRoom room;
   public final List items;
   public static final int COUNT = 8;

   private void applyCount(int idx, int index, DungeonRoom dungeonRoom) {
      Iterable items2 = this.items;
      boolean flag;
      if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
         flag = true;
      } else {
         Iterator it = items2.iterator();

         flag = true;
         while (it.hasNext()) {

            Object obj = it.next();
            Pair pair2 = (Pair)obj;
            if (((DungeonRoom)pair2.getFirst()).getGridX() == dungeonRoom.getGridX() && ((DungeonRoom)pair2.getFirst()).getGridZ() == dungeonRoom.getGridZ()) {
               flag = false;
               break;
            }
         }
      }

      if (flag) {
         this.applyRoomTransform(null);
         DungeonScannerFeature.CannotRenameState.INSTANCE.updateTimestamp();
      }

      if (Objects.equals(this.getRoom().getData().getName(), "Unknown")) {
         if (!Objects.equals(dungeonRoom.getData().getName(), "Unknown")) {
            this.applyCountPrimary(idx, index, dungeonRoom);
            this.applyLabel(dungeonRoom.getData().getName());
            this.getRoom().setData(dungeonRoom.getData());
         }
      } else if (Objects.equals(dungeonRoom.getData().getName(), "Unknown")) {
         dungeonRoom.setData(this.getRoom().getData());
      }

      dungeonRoom.setUnknown(this);
      final kotlin.jvm.functions.Function1 captured1 = pair -> DungeonRoomNameUtil.matchesRoom(dungeonRoom, (kotlin.Pair) pair);
      this.items.removeIf(((java.util.function.Predicate) arg -> DungeonRoomNameUtil.matchesFunction(captured1, arg)));
      this.items.add(TuplesKt.to(dungeonRoom, new Pair(idx, index)));
      if (idx < ((Number)this.pair.getFirst()).intValue()
         || idx == ((Number)this.pair.getFirst()).intValue() && index < ((Number)this.pair.getSecond()).intValue()) {
         this.pair = new Pair(idx, index);
         this.room = dungeonRoom;
         if (this.unknown.startsWith("Unknown")) {
            this.applyLabel("Unknown_" + idx + "_" + index);
         }
      }
   }

   private void applyLabel(String str) {
      if (!Objects.equals(this.unknown, str)) {
         String unknown2 = this.unknown;
         this.unknown = str;
         DungeonScannerFeature.CannotRenameState.INSTANCE.pruneCannotRename(this, unknown2);
      }
   }

   public static final boolean matchesFunction(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   private void applyCountPrimary(int idx, int index, DungeonRoom dungeonRoom) {
      DungeonScannerFeature.CannotRenameState.INSTANCE.setAltCount(DungeonScannerFeature.CannotRenameState.INSTANCE.getAltCount() + dungeonRoom.getData().getCrypts());
      DungeonScannerFeature.CannotRenameState.INSTANCE.setFallbackCount(DungeonScannerFeature.CannotRenameState.INSTANCE.getFallbackCount() + dungeonRoom.getData().getSecrets());
      switch (dungeonRoom.getData().getType()) {
         case ENTRANCE:
            DungeonRoomCell.INSTANCE.setFactor(index == 0 ? 180.0F : (idx == 0 ? -90.0F : (idx > index ? 90.0F : 0.0F)));
            break;
         case TRAP:
            DungeonScannerFeature.CannotRenameState cannotRenameState = DungeonScannerFeature.CannotRenameState.INSTANCE;
            CharSequence name = dungeonRoom.getData().getName();
            String[] strs = new String[]{" "};
            cannotRenameState.setText((String)KotlinStdlib.splitStrings(name, strs, false, 0, 6).get(0));
            break;
         case PUZZLE:
            DungeonPuzzleType dungeonPuzzleType = DungeonPuzzleType.Companion.computeDungeonPuzzleType(dungeonRoom.getData().getName());
            if (dungeonPuzzleType != null) {
               DungeonPuzzleType dungeonPuzzleType2 = dungeonPuzzleType;
               Boolean boolVal = (Boolean)DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().putIfAbsent(dungeonPuzzleType2, false);
            }
      }
   }

   public final RoomTransform getRoomTransform() {
      return this.roomTransform;
   }

   public static final boolean matchesRoom(DungeonRoom dungeonRoom, Pair pair2) {
      return ((DungeonRoom)pair2.getFirst()).getGridX() == dungeonRoom.getGridX() && ((DungeonRoom)pair2.getFirst()).getGridZ() == dungeonRoom.getGridZ();
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final String getUnknown() {
      return this.unknown;
   }

   public final Pair getPairPrimary() {
      return this.pairPrimary;
   }

   public final List getItems() {
      return this.items;
   }

   public DungeonRoomNameUtil(int idx, int index, DungeonRoom room2) {
      this.unknown = Objects.equals(room2.getData().getName(), "Unknown") ? "Unknown_" + idx + "_" + index : room2.getData().getName();
      this.pair = new Pair(idx, index);
      this.pairPrimary = new Pair(idx, index);
      this.room = room2;
      Pair[] pairs = new Pair[]{TuplesKt.to(room2, new Pair(idx, index))};
      this.items = CollectionsKt.mutableListOf(pairs);
      if (!Objects.equals(room2.getData().getName(), "Unknown")) {
         this.applyCountPrimary(idx, index, room2);
      }

      room2.setUnknown(this);
      DungeonScannerFeature.CannotRenameState.INSTANCE.recordPrintDungeon(this);
   }

   public final void applyCountSecondary(int idx, int index, DungeonRoom dungeonRoom) {
      this.applyCount(idx, index, dungeonRoom);
      this.updateState();
   }

   public final Pair getPair() {
      return this.pair;
   }

   public final void applyRoomTransform(RoomTransform roomTransform2) {
      if (!Objects.equals(this.roomTransform, roomTransform2)) {
         this.roomTransform = roomTransform2;
         DungeonScannerFeature.CannotRenameState.INSTANCE.updatePrintTeam();
      }
   }

   private void updateState() {
      if (this.items.size() == 1) {
         this.pairPrimary = (Pair)((Pair)CollectionsKt.first(this.items)).getSecond();
      } else {
         Iterable items2 = this.items;
         Collection list = new ArrayList();

         for (Object item : items2) {
            Pair pair2 = (Pair)item;
            Pair pair3 = (Pair)pair2.component2();
            Pair pair4 = ((Number)pair3.getFirst()).intValue() % 2 == 0 && ((Number)pair3.getSecond()).intValue() % 2 == 0 ? pair3 : null;
            if (pair4 != null) {
               Pair pair5 = pair4;
               list.add(pair5);
            }
         }

         List list2 = (List)list;
         if (!list2.isEmpty()) {
            Iterable iterable = list2;
            Map map = new LinkedHashMap();

            for (Object item2 : iterable) {
               Pair pair6 = (Pair)item2;
               Integer intVal = ((Number)pair6.getFirst()).intValue();
               Object obj = map.get(intVal);
               Object item6;
               if (obj == null) {
                  List list3 = new ArrayList();
                  map.put(intVal, list3);
                  item6 = list3;
               } else {
                  item6 = obj;
               }

               List list4 = (List)item6;
               list4.add(item2);
            }

            Iterable entries = map.entrySet();
            List list5 = CollectionsKt.sortedWith(entries, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         Entry cmpEntry = (Entry)_cmpB1;
         Comparable cmpCount = ((List)cmpEntry.getValue()).size();
         cmpEntry = (Entry)_cmpA1;
         Comparable cmpComparable = cmpCount;
         return ComparisonsKt.compareValues(cmpComparable, ((List)cmpEntry.getValue()).size());
      }));
            Iterable iterable2 = list2;
            Map map2 = new LinkedHashMap();

            for (Object item3 : iterable2) {
               Pair pair7 = (Pair)item3;
               Integer intVal2 = ((Number)pair7.getSecond()).intValue();
               Object item7 = map2.get(intVal2);
               Object item8;
               if (item7 == null) {
                  List list6 = new ArrayList();
                  map2.put(intVal2, list6);
                  item8 = list6;
               } else {
                  item8 = item7;
               }

               List list7 = (List)item8;
               list7.add(item3);
            }

            Iterable entries2 = map2.entrySet();
            List list8 = CollectionsKt.sortedWith(entries2, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         Entry cmpEntry2 = (Entry)_cmpB2;
         Comparable cmpCount2 = ((List)cmpEntry2.getValue()).size();
         cmpEntry2 = (Entry)_cmpA2;
         Comparable cmpComparable2 = cmpCount2;
         return ComparisonsKt.compareValues(cmpComparable2, ((List)cmpEntry2.getValue()).size());
      }));
            DungeonRoomNameUtil dungeonRoomNameUtil = this;
            Pair pair8;
            if (list8.size() == 1 || ((List)((Entry)list8.get(0)).getValue()).size() != ((List)((Entry)list8.get(1)).getValue()).size()) {
               Iterable iterable3 = list5;
               int idx = 0;

               for (Object item4 : iterable3) {
                  Entry entry = (Entry)item4;
                  int index = ((Number)entry.getKey()).intValue();
                  idx += index;
               }

               dungeonRoomNameUtil = this;
               pair8 = TuplesKt.to(idx / list5.size(), ((Entry)list8.get(0)).getKey());
            } else if (list5.size() != 1 && ((List)((Entry)list5.get(0)).getValue()).size() == ((List)((Entry)list5.get(1)).getValue()).size()) {
               pair8 = TuplesKt.to(
                  (((Number)((Entry)list5.get(0)).getKey()).intValue() + ((Number)((Entry)list5.get(1)).getKey()).intValue()) / 2,
                  (((Number)((Entry)list8.get(0)).getKey()).intValue() + ((Number)((Entry)list8.get(1)).getKey()).intValue()) / 2
               );
            } else {
               pair8 = (Pair)((Entry)list5.get(0)).getKey();
               Iterable iterable4 = list8;
               Object item9 = pair8;
               int index2 = 0;

               for (Object item5 : iterable4) {
                  Entry entry2 = (Entry)item5;
                  int index3 = ((Number)entry2.getKey()).intValue();
                  index2 += index3;
               }

               dungeonRoomNameUtil = this;
               pair8 = TuplesKt.to(item9, index2 / list8.size());
            }

            dungeonRoomNameUtil.pairPrimary = pair8;
         }
      }
   }

   public final void setEnabled(boolean enabled2) {
      this.enabled = enabled2;
   }

   public final DungeonRoom getRoom() {
      DungeonGridCell dungeonGridCell = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[((Number)this.pair.getSecond()).intValue() * 11
         + ((Number)this.pair.getFirst()).intValue()];
      DungeonRoom dungeonRoom = dungeonGridCell instanceof DungeonRoom ? (DungeonRoom)dungeonGridCell : null;
      if (!(dungeonGridCell instanceof DungeonRoom)) {
         dungeonRoom = this.room;
      }

      return dungeonRoom;
   }

   public final void applyIterable(Iterable iterable) {

      for (Object item : iterable) {
         Pair pair2 = (Pair)item;
         int idx = ((Number)pair2.component1()).intValue();
         int index = ((Number)pair2.component2()).intValue();
         DungeonGridCell dungeonGridCell = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[index * 11 + idx];
         if (dungeonGridCell instanceof DungeonRoom && !Objects.equals(((DungeonRoom)dungeonGridCell).getUnknown(), this)) {
            DungeonRoomNameUtil unknown2 = ((DungeonRoom)dungeonGridCell).getUnknown();
            if (unknown2 != null) {
               DungeonRoomNameUtil dungeonRoomNameUtil = unknown2;
               DungeonScannerFeature.CannotRenameState.INSTANCE.prunePrintDungeon(dungeonRoomNameUtil);
            }

            this.applyCount(idx, index, (DungeonRoom)dungeonGridCell);
         }
      }

      this.updateState();
   }

   


}
