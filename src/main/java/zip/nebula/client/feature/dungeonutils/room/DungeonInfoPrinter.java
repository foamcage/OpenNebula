package zip.nebula.client.feature.dungeonutils.room;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.dungeonsolvers.puzzle.DungeonPuzzleType;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoor;
import zip.nebula.client.feature.dungeonutils.map.DungeonDoorType;
import zip.nebula.client.feature.dungeonutils.map.DungeonGridCell;
import zip.nebula.client.feature.dungeonutils.map.DungeonPartyScanner;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonRuntimeFlags;
public final class DungeonInfoPrinter {
   public static final DungeonInfoPrinter INSTANCE = new DungeonInfoPrinter();
   public static long timestamp;
   public static boolean active;
   public static boolean secondaryActive;
   public static final boolean[] enabledArray = new boolean[121];
   public static final boolean[] secondaryEnabledArray = new boolean[121];

   public final boolean checkActive() {
      return !active && System.currentTimeMillis() - timestamp >= 250L && DungeonBossPhaseTracker.INSTANCE.getSecondaryUi() != null;
   }

   public final void updateActive() {
      active = true;

      try {
         this.processInfoPrinter();
         if (DungeonPartyScanner.INSTANCE.isActive()) {
            DungeonPartyScanner.INSTANCE.updatePartyScannerAlt();
         }

         Iterable printDungeon = DungeonScannerFeature.CannotRenameState.INSTANCE.getPrintDungeon();

         for (Object item : printDungeon) {
            DungeonRoomNameUtil dungeonRoomNameUtil = (DungeonRoomNameUtil)item;
            if (dungeonRoomNameUtil.getRoomTransform() == null) {
               dungeonRoomNameUtil.applyRoomTransform(DungeonRoomShapeDetector.INSTANCE.resolveEntry(dungeonRoomNameUtil));
            }
         }

         boolean[] flags = enabledArray;
         int idx = 0;
         int length = flags.length;

         boolean flag;
         flag = true;
         for (; idx < length; idx++) {

            boolean matched = flags[idx];
            if (!matched) {
               flag = false;
               break;
            }

            }

         boolean matched2 = flag;
         if (matched2 && !secondaryActive) {
            this.updateInfoPrinter();
         }

         secondaryActive = matched2;
      } finally {
         timestamp = System.currentTimeMillis();
         active = false;
      }
   }

   public final boolean shouldEnabledArray(int idx) {
      boolean[] flags = enabledArray;
      boolean flag;
      if ((0 <= idx) && (idx < flags.length)) {
         flag = flags[idx];
      } else {
         flag = false;
      }

      return flag;
   }

   private void processInfoPrinter() {

      for (int i = 0; i < 11; i++) {
         for (int j = 0; j < 11; j++) {
            int idx = i + j * 11;
            DungeonGridCell dungeonGridCell = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[idx];
            if (!enabledArray[idx] || secondaryEnabledArray[idx] && !(dungeonGridCell instanceof UnknownDungeonRoom)) {
               enabledArray[idx] = false;
               int index = -185 + i * 16;
               int index2 = -185 + j * 16;
               Integer intVal = DungeonRoomCatalog.INSTANCE.resolveCountSecondary(index, index2);
               if (intVal != null) {
                  int index3 = intVal;
                  if (index3 <= 0) {
                     if (!secondaryEnabledArray[idx]) {
                        DungeonScannerFeature.CannotRenameState.INSTANCE.updateTimestamp();
                     }

                     secondaryEnabledArray[idx] = true;
                     enabledArray[idx] = dungeonGridCell instanceof UnknownDungeonRoom;
                  } else {
                     secondaryEnabledArray[idx] = false;
                     DungeonGridCell dungeonGridCell2 = this.resolveEntry(index, index2, j, i, index3);
                     if (dungeonGridCell2 != null) {
                        DungeonGridCell dungeonGridCell3 = dungeonGridCell2;
                        dungeonGridCell3.setCheckmark(dungeonGridCell.getCheckmark());
                        if (dungeonGridCell3 instanceof DungeonRoom) {
                           DungeonRoomNameUtil dungeonRoomNameUtil = dungeonGridCell instanceof DungeonRoom
                              ? (dungeonGridCell instanceof DungeonRoom ? (DungeonRoom)dungeonGridCell : null).getUnknown()
                              : null;
                           DungeonRoomNameUtil dungeonRoomNameUtil2 = (DungeonRoomNameUtil)DungeonScannerFeature.CannotRenameState.INSTANCE
                              .getPrintDungeonInfo()
                              .get(((DungeonRoom)dungeonGridCell3).getData().getName());
                           if (dungeonRoomNameUtil2 == null) {
                              dungeonRoomNameUtil2 = dungeonRoomNameUtil;
                           }

                           DungeonRoomNameUtil dungeonRoomNameUtil3 = dungeonRoomNameUtil2;
                           if (dungeonRoomNameUtil3 == null) {
                              new DungeonRoomNameUtil(i, j, (DungeonRoom)dungeonGridCell3);
                           } else {
                              if (dungeonRoomNameUtil != null && dungeonRoomNameUtil != dungeonRoomNameUtil3) {
                                 Iterable items = dungeonRoomNameUtil.getItems();
                                 Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));

                                 for (Object item : items) {
                                    Pair pair = (Pair)item;
                                    list.add((Pair)pair.getSecond());
                                 }

                                 dungeonRoomNameUtil3.applyIterable((List)list);
                              }

                              dungeonRoomNameUtil3.applyCountSecondary(i, j, (DungeonRoom)dungeonGridCell3);
                           }

                           DungeonPartyScanner.INSTANCE.setActive(true);
                        }

                        DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[idx] = dungeonGridCell3;
                        DungeonScannerFeature.CannotRenameState.INSTANCE.updateTimestamp();
                        enabledArray[idx] = true;
                        DungeonRuntimeFlags.INSTANCE.setActive(true);
                     }
                  }
               }
            }
         }
      }
   }

   private DungeonGridCell resolveEntry(int idx, int offset, int step, int cursor, int count) {
      boolean flag = (step & 1) == 0;
      boolean matched = (cursor & 1) == 0;
      DungeonGridCell dungeonGridCell;
      if (flag && matched) {
         Integer intVal = DungeonRoomCatalog.INSTANCE.resolveCount(idx, offset);
         if (intVal == null) {
            return null;
         }

         int index = intVal;
         DungeonRoom dungeonRoom = null;
         RoomData roomData = DungeonRoomCatalog.INSTANCE.resolveSecondaryEntries(index);
         if (roomData == null) {
            return null;
         }

         dungeonRoom = new DungeonRoom(idx, offset, roomData);
         DungeonRoom dungeonRoom2 = dungeonRoom;
         dungeonRoom2.setCount(index);
         dungeonRoom2.setIndex(count);
         dungeonGridCell = dungeonRoom2;
      } else if (!flag && !matched) {
         DungeonGridCell dungeonGridCell2 = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[cursor - 1 + (step - 1) * 11];
         DungeonRoom dungeonRoom3;
         if (dungeonGridCell2 instanceof DungeonRoom && !Objects.equals(((DungeonRoom)dungeonGridCell2).getData().getName(), "Unknown")) {
            DungeonRoom dungeonRoom4 = new DungeonRoom(idx, offset, ((DungeonRoom)dungeonGridCell2).getData());
            dungeonRoom4.setEnabled(true);
            dungeonRoom3 = dungeonRoom4;
         } else {
            dungeonRoom3 = null;
         }

         dungeonGridCell = dungeonRoom3;
      } else {
         Integer intVal2 = count;
         Integer[] intVals = new Integer[]{73, 74, 81, 82};
         if (NebulaRuntime.isPayloadAlt(intVal2, intVals)) {
            DungeonDoor dungeonDoor = null;
            Block block = WorldUtils.getLoadedBlockState(new BlockPos(idx, 69, offset)).getBlock();
            DungeonDoorType dungeonDoorType;
            if (Objects.equals(block, Blocks.COAL_BLOCK)) {
               int secondaryCount = DungeonScannerFeature.CannotRenameState.INSTANCE.getSecondaryCount();
               DungeonScannerFeature.CannotRenameState.INSTANCE.setSecondaryCount(secondaryCount + 1);
               dungeonDoorType = DungeonDoorType.WITHER;
            } else {
               dungeonDoorType = Objects.equals(block, Blocks.INFESTED_CHISELED_STONE_BRICKS)
                  ? DungeonDoorType.ENTRANCE
                  : (Objects.equals(block, Blocks.DYED_TERRACOTTA.red()) ? DungeonDoorType.BLOOD : DungeonDoorType.NORMAL);
            }

            dungeonDoor = new DungeonDoor(idx, offset, dungeonDoorType);
            dungeonGridCell = dungeonDoor;
         } else {
            DungeonGridCell dungeonGridCell3 = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray()[flag ? step * 11 + cursor - 1 : (step - 1) * 11 + cursor];
            if (!(dungeonGridCell3 instanceof DungeonRoom) || Objects.equals(((DungeonRoom)dungeonGridCell3).getData().getName(), "Unknown")) {
               dungeonGridCell = null;
            } else if (((DungeonRoom)dungeonGridCell3).getData().getType() == DungeonRoomCategory.ENTRANCE) {
               dungeonGridCell = new DungeonDoor(idx, offset, DungeonDoorType.ENTRANCE);
            } else {
               DungeonRoom dungeonRoom5 = new DungeonRoom(idx, offset, ((DungeonRoom)dungeonGridCell3).getData());
               dungeonRoom5.setEnabled(true);
               dungeonGridCell = dungeonRoom5;
            }
         }
      }

      return dungeonGridCell;
   }

   public static final CharSequence resolveText(Entry entry) {
      return ((DungeonPuzzleType)entry.getKey()).getLabel();
   }

   public final void updateEnabledArray() {
      KotlinReflectBridge.ArraysKt_fill$default_6(enabledArray, false, 0, 0, 6, null);
      KotlinReflectBridge.ArraysKt_fill$default_6(secondaryEnabledArray, false, 0, 0, 6, null);
      secondaryActive = false;
      active = false;
      timestamp = 0L;
   }

   private void updateInfoPrinter() {
      if (DungeonScannerFeature.INSTANCE.getPrintDungeonInfo()) {
         float amount = (float)Math.ceil((double)((float)DungeonScannerFeature.CannotRenameState.INSTANCE.getFallbackCount() * ScoreCalculationFeature.INSTANCE.getFactor()));
         byte sizeDp = 7;
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         Integer[] intVals = new Integer[]{6, 7};
         if (NebulaRuntime.isPayloadAlt(secondaryUi, intVals)) {
            sizeDp += 2;
         }

         if (ScoreCalculationFeature.INSTANCE.isEzpz()) {
            sizeDp += 10;
         }

         int idx = (int)((float)Math.ceil((double)(amount * (float)(40 - sizeDp) / (float)40)));
         String[] strs = new String[]{
            "&dDungeon Info:",
            "&dPuzzles:",
            KotlinStdlib.joinToString(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().entrySet(), "\n&d- &9", "&d- &9", null, 0, null, ((kotlin.jvm.functions.Function1) entry -> DungeonInfoPrinter.resolveText((java.util.Map.Entry) entry)), 28),
            "&dTrap: &c" + DungeonScannerFeature.CannotRenameState.INSTANCE.getText(),
            "&dWither Doors: &c" + (DungeonScannerFeature.CannotRenameState.INSTANCE.getSecondaryCount() - 1),
            "&dTotal Crypts: &c" + DungeonScannerFeature.CannotRenameState.INSTANCE.getAltCount(),
            "&dTotal Secrets: &c" + DungeonScannerFeature.CannotRenameState.INSTANCE.getFallbackCount(),
            "&dMinimum Secrets: &a" + idx
         };
         List list = CollectionsKt.listOf(strs);
         NebulaChatLogger.processTextAlternate(KotlinStringUtils.joinToString(list, "\n"));
      }

      DungeonGridCell[] clientInterfaceArray = DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray();
      int index = 0;
      int index2 = 0;

      for (int i = clientInterfaceArray.length; index2 < i; index2++) {
         DungeonGridCell dungeonGridCell = clientInterfaceArray[index2];
         if (dungeonGridCell instanceof DungeonRoom && !((DungeonRoom)dungeonGridCell).isEnabled()) {
            index++;
         }
      }

      DungeonScannerFeature.CannotRenameState.INSTANCE.setCount(index);
   }

   public final boolean isSecondaryActive() {
      return secondaryActive;
   }
}
