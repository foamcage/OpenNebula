package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.math.MathKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class BacteTelegraphTracker {
   public static final BacteTelegraphTracker INSTANCE = new BacteTelegraphTracker();
   public static final Regex DURATION_SECONDS_REGEX = new Regex("(\\d+(?:\\.\\d+)?)s");
   public static final Block BLOCK = (Block)Blocks.DYED_TERRACOTTA.yellow();
   public static final Set TRACKED_SET;
   public static List items = CollectionsKt.emptyList();
   public static BacteTelegraphTracker.SafeSliceSector safeSliceSector;
   public static BacteTelegraphTracker.Border border;

   public final List getItems() {
      return items;
   }

   public final BacteTelegraphTracker.SafeSliceSector getSafeSliceSector() {
      return safeSliceSector;
   }

   public final void handleBlockPos(
      BlockPos pos, BlockState blockState, BlockState blockState2, long longVal
   ) {
      if (pos.getY() == 67) {
         long val = this.resolveBacteTelegraphAlt(pos.getX(), pos.getZ());
         if (Objects.equals(blockState2.getBlock(), BLOCK) && !Objects.equals(blockState.getBlock(), BLOCK)) {
            Iterable iterable = items;
            Iterator it = iterable.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {

               Object item = it.next();
               BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid = (BacteTelegraphTracker.SpikeSquareGrid)item;
               if (spikeSquareGrid.canSquareGrid(pos.getX(), pos.getZ(), longVal)) {
                  obj = item;
                  break;
               }
            }

            obj = (BacteTelegraphTracker.SpikeSquareGrid)obj;
            if ((BacteTelegraphTracker.SpikeSquareGrid)obj == null) {
               BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid2 = new BacteTelegraphTracker.SpikeSquareGrid(pos.getX(), pos.getZ(), pos.getX(), pos.getZ(), longVal);
               items = CollectionsKt.plus(items, spikeSquareGrid2);
               obj = spikeSquareGrid2;
            }

            BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid3 = (BacteTelegraphTracker.SpikeSquareGrid)obj;
            spikeSquareGrid3.recordSquareGrid(pos.getX(), pos.getZ());
         } else if (TRACKED_SET.contains(blockState2.getBlock()) && !TRACKED_SET.contains(blockState.getBlock())) {
            List list = items;
            ListIterator listIterator = list.listIterator(list.size());

            Object item2;
            while (true) {
               if (!listIterator.hasPrevious()) {
                  item2 = null;
                  break;
               }

               Object item3 = listIterator.previous();
               BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid4 = (BacteTelegraphTracker.SpikeSquareGrid)item3;
               if (spikeSquareGrid4.canSquareGrid(pos.getX(), pos.getZ())) {
                  item2 = (BacteTelegraphTracker.SpikeSquareGrid)item3;
                  break;
               }
            }

            if (item2 != null) {
               HashSet visitedSet = ((BacteTelegraphTracker.SpikeSquareGrid)(item2)).getVisitedSet();
               if (visitedSet != null) {
                  visitedSet.add(val);
               }
            }
         } else if (TRACKED_SET.contains(blockState.getBlock()) && !TRACKED_SET.contains(blockState2.getBlock())) {
            Iterable iterable2 = items;
            Iterator it2 = iterable2.iterator();

            Object item4;
            item4 = null;
            while (it2.hasNext()) {

               Object item5 = it2.next();
               BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid5 = (BacteTelegraphTracker.SpikeSquareGrid)item5;
               if (spikeSquareGrid5.getVisitedSet().contains(val)) {
                  item4 = item5;
                  break;
               }
            }

            item4 = (BacteTelegraphTracker.SpikeSquareGrid)item4;
            if ((BacteTelegraphTracker.SpikeSquareGrid)item4 == null) {
               return;
            }

            BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid6 = (BacteTelegraphTracker.SpikeSquareGrid)item4;
            spikeSquareGrid6.getVisitedSet().remove(val);
            if (spikeSquareGrid6.getVisitedSet().isEmpty()) {
               items = CollectionsKt.minus(items, spikeSquareGrid6);
            }
         }
      }
   }

   public final void setBacteTelegraph(long longVal) {
      int count = items.size();
      Iterable iterable = items;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid = (BacteTelegraphTracker.SpikeSquareGrid)item;
         if (longVal - spikeSquareGrid.getLastTimestamp() <= 83L) {
            list.add(item);
         }
      }

      items = (List)list;
      if (items.size() != count) {
         NebulaChatLogger.logText("Bacte Telegraphs", count - items.size() + " spike squares timed out");
      }

      this.handleBacteTelegraph(longVal);
   }

   public final void handleText(String str, long longVal) {
      if (safeSliceSector != null) {
         BacteTelegraphTracker.SafeSliceSector safeSliceSector2 = safeSliceSector;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            boolean flag = BacteTelegraphTracker.SafeSliceSector.canSafeSliceSector(safeSliceSector2, player2.getX(), player2.getZ(), 0.0, 4, null);
            double[] doubleVals = new double[]{safeSliceSector2.getCurrentThreshold() - player2.getX(), player2.getZ() - safeSliceSector2.getActiveThreshold(), safeSliceSector2.getPrimaryThreshold() - player2.getZ()};
            double value = ComparisonsKt.minOf(player2.getX() - safeSliceSector2.getThreshold(), doubleVals);
            if (str.contains("SAFE SLICE")) {
               if (!flag) {
                  String text = "%.2f";
                  Object[] objs = new Object[]{-value};
                  NebulaChatLogger.logText(
                     "Bacte Telegraphs", "SAFE SLICE shown " + String.format(text, objs) + " outside the safe area"
                  );
               }
            } else if (str.contains("//")
               || str.contains("\\\\")) {
               MatchResult match = KotlinStringUtils.regexFind(DURATION_SECONDS_REGEX, str);
               if (match != null) {
                  List groups = match.getGroupValues();
                  if (groups != null) {
                     String text2 = (String)groups.get(1);
                     if (text2 != null) {
                        Double parsedDouble = StringsKt.toDoubleOrNull(text2);
                        if (parsedDouble != null) {
                           double value2 = parsedDouble;
                           safeSliceSector2.setActiveLastTimestamp(longVal + MathKt.roundToLong(value2 * 20.0));
                           if (flag) {
                              String text3 = "%.2f";
                              Object[] objs2 = new Object[]{value};
                              String formatted = String.format(text3, objs2);
                              NebulaChatLogger.logText("Bacte Telegraphs", "Slice countdown shown " + formatted + " inside the safe area (" + value2 + "s)");
                           }

                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public final void updateBacteTelegraph() {
      items = CollectionsKt.emptyList();
      safeSliceSector = null;
      border = null;
   }

   private void handleBacteTelegraph(long longVal) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         WorldBorder worldBorder = level.getWorldBorder();
         if (worldBorder != null) {
            WorldBorder worldBorder2 = worldBorder;
            BacteTelegraphTracker.Border border2 = new BacteTelegraphTracker.Border(worldBorder2.getCenterX(), worldBorder2.getCenterZ(), worldBorder2.getLerpTarget());
            this.formatBorder(border2, worldBorder2.getSize());
            double value = Math.min(worldBorder2.getSize(), border2.getTarget()) / 2.0;
            boolean flag = value - Math.abs(BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x - border2.getX()) < 23.3
               || value - Math.abs(BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z - border2.getZ()) < 23.3;
            if (!flag) {
               if (safeSliceSector != null) {
                  NebulaChatLogger.logText("Bacte Telegraphs", "Slice over");
               }

               safeSliceSector = null;
               return;
            }

            if (Objects.equals(safeSliceSector != null ? safeSliceSector.getBorder() : null, border2)) {
               return;
            }

            int idx = BacteFightTracker.INSTANCE.getTentacleRootTick() != null ? 160 : 110;
            BacteTelegraphTracker.SafeSliceSector safeSliceSector2 = new BacteTelegraphTracker.SafeSliceSector(
               this.resolveBacteTelegraph(border2.getX() - value, BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x) + 1.0,
               this.resolveBacteTelegraph(border2.getZ() - value, BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z) + 1.0,
               this.resolveBacteTelegraph(border2.getX() + value, BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().x) - 1.0,
               this.resolveBacteTelegraph(border2.getZ() + value, BacteArenaOverlayFeature.INSTANCE.getTARGET_POSITION().z) - 1.0,
               border2,
               longVal,
               longVal + (long)idx
            );
            safeSliceSector = safeSliceSector2;
            String str = "%.1f";
            Object[] objs = new Object[]{safeSliceSector2.getThreshold()};
            String formatted = String.format(str, objs);
            str = "%.1f";
            objs = new Object[]{safeSliceSector2.getCurrentThreshold()};
            String formatted2 = String.format(str, objs);
            str = "%.1f";
            objs = new Object[]{safeSliceSector2.getActiveThreshold()};
            String formatted3 = String.format(str, objs);
            str = "%.1f";
            objs = new Object[]{safeSliceSector2.getPrimaryThreshold()};
            String formatted4 = String.format(str, objs);
            String text = formatted3;
            String text2 = formatted2;
            String text3 = formatted;
            NebulaChatLogger.logText("Bacte Telegraphs", "Slice: safe x " + text3 + " to " + text2 + ", z " + text + " to " + formatted4 + ", " + idx + "t");
            return;
         }
      }
   }

   private double resolveBacteTelegraph(double doubleVal, double doubleVal2) {
      return Math.abs(doubleVal - doubleVal2) <= 1.0 ? doubleVal2 : doubleVal;
   }

   private void formatBorder(BacteTelegraphTracker.Border border2, double doubleVal) {
      if (!Objects.equals(border2, border)) {
         border = border2;
         String str = "%.1f";
         Object[] objs = new Object[]{border2.getX()};
         String formatted = String.format(str, objs);
         str = "%.1f";
         objs = new Object[]{border2.getZ()};
         String formatted2 = String.format(str, objs);
         str = "%.1f";
         objs = new Object[]{border2.getTarget()};
         String formatted3 = String.format(str, objs);
         str = "%.1f";
         objs = new Object[]{doubleVal};
         String formatted4 = String.format(str, objs);
         String text = formatted3;
         String text2 = formatted2;
         String text3 = formatted;
         NebulaChatLogger.logText("Bacte Telegraphs", "World border: centre " + text3 + ", " + text2 + " to " + text + " (size " + formatted4 + " now)");
      }
   }

   private long resolveBacteTelegraphAlt(int idx, int index) {
      return (long)idx << 32 | (long)index & 4294967295L;
   }

   public static final long resolveBacteTelegraphTracker(BacteTelegraphTracker bacteTelegraphTracker, int idx, int index) {
      return bacteTelegraphTracker.resolveBacteTelegraphAlt(idx, index);
   }

   static {
      Block[] blocks = new Block[]{BLOCK, (Block)Blocks.DYED_TERRACOTTA.orange(), (Block)Blocks.DYED_TERRACOTTA.red()};
      TRACKED_SET = SetsKt.setOf(blocks);
   }

   public static final class SafeSliceSector {
      public final double threshold;
      public final double activeThreshold;
      public final double currentThreshold;
      public final double primaryThreshold;
      public final BacteTelegraphTracker.Border border;
      public final long lastTimestamp;
      public long activeLastTimestamp;

      public SafeSliceSector(double threshold2, double activeThreshold2, double currentThreshold2, double primaryThreshold2, BacteTelegraphTracker.Border border2, long lastTimestamp2, long activeLastTimestamp2) {
         this.threshold = threshold2;
         this.activeThreshold = activeThreshold2;
         this.currentThreshold = currentThreshold2;
         this.primaryThreshold = primaryThreshold2;
         this.border = border2;
         this.lastTimestamp = lastTimestamp2;
         this.activeLastTimestamp = activeLastTimestamp2;
      }

      public final double getThreshold() {
         return this.threshold;
      }

      public final double getActiveThreshold() {
         return this.activeThreshold;
      }

      public final double getCurrentThreshold() {
         return this.currentThreshold;
      }

      public final double getPrimaryThreshold() {
         return this.primaryThreshold;
      }

      public final BacteTelegraphTracker.Border getBorder() {
         return this.border;
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public final long getActiveLastTimestamp() {
         return this.activeLastTimestamp;
      }

      public final void setActiveLastTimestamp(long activeLastTimestamp2) {
         this.activeLastTimestamp = activeLastTimestamp2;
      }

      public final boolean canSliceSector(double doubleVal, double doubleVal2, double doubleVal3) {
         return doubleVal >= this.threshold + doubleVal3 && doubleVal <= this.currentThreshold - doubleVal3 && doubleVal2 >= this.activeThreshold + doubleVal3 && doubleVal2 <= this.primaryThreshold - doubleVal3;
      }

      public static boolean canSafeSliceSector(BacteTelegraphTracker.SafeSliceSector safeSliceSector2, double doubleVal, double doubleVal2, double doubleVal3, int idx, Object obj) {
         if ((idx & 4) != 0) {
            doubleVal3 = 0.0;
         }

         return safeSliceSector2.canSliceSector(doubleVal, doubleVal2, doubleVal3);
      }

      public final double resolveBounds(AABB bounds) {
         return Math.max(Math.max(this.threshold - bounds.minX, bounds.maxX - this.currentThreshold), Math.max(this.activeThreshold - bounds.minZ, bounds.maxZ - this.primaryThreshold));
      }
   }

   public static final class Border {
      public final double x;
      public final double z;
      public final double target;

      public Border(double x2, double z2, double target2) {
         this.x = x2;
         this.z = z2;
         this.target = target2;
      }

      public final double getX() {
         return this.x;
      }

      public final double getZ() {
         return this.z;
      }

      public final double getTarget() {
         return this.target;
      }

      @Override
      public String toString() {
         double target2 = this.target;
         double z2 = this.z;
         double x2 = this.x;
         return "Border(x=" + x2 + ", z=" + z2 + ", target=" + target2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.x);
         idx = idx * 31 + Double.hashCode(this.z);
         return idx * 31 + Double.hashCode(this.target);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BacteTelegraphTracker.Border)) {
            return false;
         } else {
            BacteTelegraphTracker.Border border2 = (BacteTelegraphTracker.Border)other;
            if (Double.compare(this.x, border2.x) != 0) {
               return false;
            } else {
               return !(Double.compare(this.z, border2.z) != 0) && (Double.compare(this.target, border2.target) == 0);
            }
         }
      }
   }

   public static final class SpikeSquareGrid {
      public int counter;
      public int activeCounter;
      public int currentCounter;
      public int primaryCounter;
      public final long lastTimestamp;
      public final HashSet visitedSet;

      public SpikeSquareGrid(int counter2, int activeCounter2, int currentCounter2, int primaryCounter2, long lastTimestamp2) {
         this.counter = counter2;
         this.activeCounter = activeCounter2;
         this.currentCounter = currentCounter2;
         this.primaryCounter = primaryCounter2;
         this.lastTimestamp = lastTimestamp2;
         this.visitedSet = new HashSet();
      }

      public final int getCounter() {
         return this.counter;
      }

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public final int getCurrentCounter() {
         return this.currentCounter;
      }

      public final int getPrimaryCounter() {
         return this.primaryCounter;
      }

      public final long getLastTimestamp() {
         return this.lastTimestamp;
      }

      public final HashSet getVisitedSet() {
         return this.visitedSet;
      }

      public final boolean canSquareGrid(int idx, int index, long longVal) {
         return Math.abs(longVal - this.lastTimestamp) <= 3L
            && Math.max(this.currentCounter, idx) - Math.min(this.counter, idx) < 7
            && Math.max(this.primaryCounter, index) - Math.min(this.activeCounter, index) < 7;
      }

      public final boolean canSquareGrid(int idx, int index) {
         int counter2 = this.counter;
         if ((idx <= this.currentCounter) && (counter2 <= idx)) {
            counter2 = this.activeCounter;
            if ((index <= this.primaryCounter) && (counter2 <= index)) {
               return true;
            }
         }

         return false;
      }

      public final void recordSquareGrid(int idx, int index) {
         this.visitedSet.add(BacteTelegraphTracker.resolveBacteTelegraphTracker(BacteTelegraphTracker.INSTANCE, idx, index));
         this.counter = Math.min(this.counter, idx);
         this.activeCounter = Math.min(this.activeCounter, index);
         this.currentCounter = Math.max(this.currentCounter, idx);
         this.primaryCounter = Math.max(this.primaryCounter, index);
      }
   }
}
