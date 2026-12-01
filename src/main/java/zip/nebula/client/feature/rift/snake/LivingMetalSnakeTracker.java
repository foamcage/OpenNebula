package zip.nebula.client.feature.rift.snake;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.Instant;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
public final class LivingMetalSnakeTracker {
   public LivingMetalSnake snakeHistory;
   public List items;
   public int count;
   public Instant lastUpdateInstant;
   public final Set itemSet;
   public int primaryCount;
   public final LivingMetalZone cAVE;

   public LivingMetalSnakeTracker(LivingMetalSnake snakeHistory2) {
      this.snakeHistory = snakeHistory2;
      this.items = snakeHistory2.getBlocks();
      this.itemSet = new LinkedHashSet();
      LivingMetalZone livingMetalZone = LivingCaveZoneCache.INSTANCE.findReachableZoneForBlock(this.getBlockPos(), SnakePositioningSolver.INSTANCE.getBlockReach());
      if (livingMetalZone == null) {
         livingMetalZone = LivingCaveZoneCache.INSTANCE.getCurrentZoneByY();
      }

      this.cAVE = livingMetalZone;
   }

   public final LivingMetalSnake getSnakeHistory() {
      return this.snakeHistory;
   }

   public final List getItems() {
      return this.items;
   }

   public final BlockPos getBlockPos() {
      return (BlockPos)CollectionsKt.first(this.items);
   }

   public final BlockPos getBlockPosPrimary() {
      return (BlockPos)CollectionsKt.last(this.items);
   }

   public final int getCount() {
      return this.items.size();
   }

   public final LivingMetalZone getCAVE() {
      return this.cAVE;
   }

   public final boolean isState() {
      Iterable items2 = LivingCaveSnakesFeature.INSTANCE.getITEMS();
      boolean flag;
      if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
         flag = false;
      } else {
         for (Object item : items2) {
            LivingMetalSnake livingMetalSnake = (LivingMetalSnake)item;
            if (livingMetalSnake == this.snakeHistory) {
               return true;
            }
         }

         flag = false;
      }

      return flag;
   }

   public final boolean isStatePrimary() {
      return KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), this.snakeHistory.getLastHeadAdvanceTime()), SnakeStepTimeout.computeStepTimeout(this.snakeHistory))
         > 0;
   }

   public final String getText() {
      String label = this.cAVE.getLabel();
      Duration medianStepInterval = this.snakeHistory.getMedianStepInterval();
      return "on the "
         + label
         + " floor, a step every "
         + (medianStepInterval != null ? KotlinStdlib.durationInWholeMillis(KotlinStdlib.durationUnbox(medianStepInterval)) : "?")
         + " ms";
   }

   public final boolean isStateSecondary() {
      return this.count >= 10;
   }

   public final void processTarget() {
      if (!this.isState()) {
         Iterable items2 = this.items;
         Collection list = new ArrayList();

         for (Object item : items2) {
            BlockPos pos = (BlockPos)item;
            if (SnakePositioningSolver.INSTANCE.isSnakeBlock(pos)) {
               list.add(item);
            }
         }

         LivingMetalSnake livingMetalSnake = LivingCaveSnakesFeature.INSTANCE.resolveComponent((List)list);
         if (livingMetalSnake != null) {
            LivingMetalSnake livingMetalSnake2 = livingMetalSnake;
            this.snakeHistory = livingMetalSnake2;
         }
      }

      if (this.isState() && this.snakeHistory.getLength() > 0) {
         this.items = this.snakeHistory.getBlocks();
      }

      Iterable items3 = this.items;
      boolean matched;
      if (items3 instanceof Collection && ((Collection)items3).isEmpty()) {
         matched = false;
      } else {
         Iterator it = items3.iterator();

         matched = false;
         while (it.hasNext()) {

            Object obj = it.next();
            BlockPos pos2 = (BlockPos)obj;
            if (SnakePositioningSolver.INSTANCE.isSnakeBlock(pos2)) {
               matched = true;
               break;
            }
         }
      }

      boolean matched2 = matched;
      this.count = matched2 ? 0 : this.count + 1;
      if (this.isState() && this.isStatePrimary() && !Objects.equals(this.lastUpdateInstant, this.snakeHistory.getLastHeadAdvanceTime())) {
         this.lastUpdateInstant = this.snakeHistory.getLastHeadAdvanceTime();
         this.isStateAlternate();
      }
   }

   private boolean isStateAlternate() {
      if (!this.isState()) {
         return false;
      } else {
         List list = LivingCaveSnakesFeature.INSTANCE.collectItems(this.snakeHistory);
         if (list.isEmpty()) {
            return false;
         } else {
            CollectionsKt.addAll(this.itemSet, list);
            this.items = this.snakeHistory.getBlocks();
            NebulaChatLogger.logText(
               LivingMetalSnakeMacroFeature.INSTANCE.getMacroName(),
               "Found " + list.size() + " blocks past the tail, the tail is " + this.getBlockPosPrimary().toShortString() + " now"
            );
            return true;
         }
      }
   }

   public final boolean isBlockPos(BlockPos pos) {
      this.primaryCount++;
      if (this.primaryCount > 3 || !this.isState()) {
         return false;
      } else if (this.itemSet.contains(pos)) {
         LivingCaveSnakesFeature.INSTANCE.recordComponent(this.snakeHistory, pos);
         this.itemSet.remove(pos);
         this.items = this.snakeHistory.getBlocks();
         return true;
      } else {
         return this.isStateAlternate();
      }
   }

   public final boolean isItems(List list) {
      Iterable iterable = list;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         Iterator it = iterable.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            BlockPos pos = (BlockPos)obj;
            if (this.items.contains(pos)) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }

}
