package zip.nebula.client.feature.mining.mineshaft.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.pathfinding.grid.PathBlockInfo;
import zip.nebula.client.util.pathfinding.grid.PathNodeGrid;
import zip.nebula.client.util.world.BlockArea;

import zip.nebula.client.feature.mining.block.MiningBlockShapeParser;
public final class MineshaftGridWorldView implements PathNodeGrid {
   public static final MineshaftGridWorldView.Companion COMPANION = new MineshaftGridWorldView.Companion(null);
   public final BlockArea entry;
   public final List items;
   public final short[] codeArray;
   public final PathBlockInfo secondaryEntry;
   public final int count;
   public final int secondaryCount;
   public final HashMap lookupMap;

   public MineshaftGridWorldView(BlockArea entry2, List items2, short[] codeArray2, PathBlockInfo secondaryEntry2) {
      this.entry = entry2;
      this.items = items2;
      this.codeArray = codeArray2;
      this.secondaryEntry = secondaryEntry2;
      this.count = this.entry.getMaxY() - this.entry.getMinY() + 1;
      this.secondaryCount = this.entry.getMaxZ() - this.entry.getMinZ() + 1;
      this.lookupMap = new HashMap();
      if (this.codeArray.length != (this.entry.getMaxX() - this.entry.getMinX() + 1) * this.count * this.secondaryCount) {
         String str = "the ids don't fill the area";
         throw new IllegalArgumentException(str.toString());
      } else {
         Iterable items3 = this.items;
         int idx = 0;

         for (Object item : items3) {
            int index = idx++;
            if (index < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            PathBlockInfo pathBlockInfo = (PathBlockInfo)item;
            this.lookupMap.putIfAbsent(pathBlockInfo, (short)index);
         }
      }
   }

   public MineshaftGridWorldView(BlockArea blockArea, List list, short[] shortVals, PathBlockInfo pathBlockInfo, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 8) != 0) {
         pathBlockInfo = MiningBlockShapeParser.INSTANCE.getFULL_CUBE_SHAPE();
      }

      this(blockArea, list, shortVals, pathBlockInfo);
   }

   private int resolveEntry(int idx, int index, int offset) {
      return ((idx - this.entry.getMinX()) * this.count + (index - this.entry.getMinY())) * this.secondaryCount + (offset - this.entry.getMinZ());
   }

   @Override
   public PathBlockInfo getNodeState(int idx, int index, int offset) {
      return !this.entry.contains(idx, index, offset) ? this.secondaryEntry : (PathBlockInfo)this.items.get(this.codeArray[this.resolveEntry(idx, index, offset)]);
   }

   public final void updateEntry(int idx, int index, int offset, PathBlockInfo pathBlockInfo) {
      if (this.entry.contains(idx, index, offset)) {
         Map lookupMap2 = this.lookupMap;
         Object obj = lookupMap2.get(pathBlockInfo);
         Object item;
         if (obj == null) {
            this.items.add(pathBlockInfo);
            Short mask = (short)(this.items.size() - 1);
            lookupMap2.put(pathBlockInfo, mask);
            item = mask;
         } else {
            item = obj;
         }

         short mask2 = ((Number)item).shortValue();
         this.codeArray[this.resolveEntry(idx, index, offset)] = mask2;
      }
   }

   public static final class Companion {
      public Companion() {
      }

      public final MineshaftGridWorldView resolveMineshaftGrid(BlockArea blockArea) {
         PathBlockInfo[] pathBlockInfos = new PathBlockInfo[]{MiningBlockShapeParser.INSTANCE.getFULL_CUBE_SHAPE()};
         return new MineshaftGridWorldView(blockArea, CollectionsKt.mutableListOf(pathBlockInfos), new short[(blockArea.getMaxX() - blockArea.getMinX() + 1)
               * (blockArea.getMaxY() - blockArea.getMinY() + 1)
               * (blockArea.getMaxZ() - blockArea.getMinZ() + 1)]);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public MineshaftGridWorldView(BlockArea blockArea, java.util.List list, short[] shortVals) {
      this(blockArea, list, shortVals, (PathBlockInfo) null, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
