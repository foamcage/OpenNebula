package zip.nebula.client.feature.slayer.voidgloom;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.util.world.TerrainClearanceAnalyzer;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
public final class VoidgloomEscapePlanner {
   public static final VoidgloomEscapePlanner INSTANCE = new VoidgloomEscapePlanner();
   public static final List items;
   public static final WalkPathExecutor.Controls entry = new WalkPathExecutor.Controls(true);
   public static VoidgloomEscapePlanner.SecondaryStateSnapshot secondaryEntry;
   public static final ArrayDeque pendingQueue = new ArrayDeque();
   public static VoidgloomEscapePlanner.StateSnapshot altEntry;
   public static VoidgloomLandingPlanner.Candidate fallbackEntry;
   public static int count;
   public static long TIMESTAMP = -4611686018427387904L;
   public static Vec3 position;
   public static long timestamp;
   public static int secondaryCount;
   public static boolean active;
   public static String text;

   public final WalkPathExecutor.Controls computeEntry() {
      long val;
      long val2;
      VoidgloomEscapePlanner.StateSnapshot stateSnapshot;
      label41: {
         val = System.nanoTime();
         val2 = ServerTickClock.INSTANCE.getTimestampAlt();
         VoidgloomEscapePlanner.BowKind switchMappingsAlt = VoidgloomSoulcryPlanner.INSTANCE.getSwitchMappingsAlt();
         this.processPendingQueue(val2);
         if (altEntry != null) {
            VoidgloomEscapePlanner.StateSnapshot stateSnapshot2 = altEntry;
            stateSnapshot = stateSnapshot2.getSecondaryEntry() == switchMappingsAlt
                  && val2 <= stateSnapshot2.getTimestamp() + (long)2
                  && (!switchMappingsAlt.isSecondaryEnabled() || stateSnapshot2.getCount() == VoidgloomBossTracker.INSTANCE.getTickCounterPrimary())
               ? stateSnapshot2
               : null;
            if (stateSnapshot != null) {
               break label41;
            }
         }

         stateSnapshot = this.resolveEntry(switchMappingsAlt, val2);
      }

      VoidgloomEscapePlanner.StateSnapshot stateSnapshot3 = stateSnapshot;
      this.updateEntry(stateSnapshot3, val, val2);
      return this.resolvePendingQueue(val2);
   }

   public final double getAmount() {
      return SkyBlockItemUtils.resolveEntries(MinecraftAccessor.getPlayer().getInventory().getItem(SlayerMainFeature.INSTANCE.getKillingBossWeaponSlot().intValue() - 1));
   }

   public final void clearState() {
      secondaryEntry = null;
      pendingQueue.clear();
      altEntry = null;
      fallbackEntry = null;
      count = 0;
      TIMESTAMP = -4611686018427387904L;
      position = null;
      secondaryCount = 0;
      active = false;
      text = null;
   }

   private WalkPathExecutor.Controls resolvePendingQueue(long longVal) {
      List list = pendingQueue;
      ListIterator listIterator = list.listIterator(list.size());

      Object obj;
      while (true) {
         if (listIterator.hasPrevious()) {
            Object item = listIterator.previous();
            VoidgloomEscapePlanner.SecondaryStateSnapshot secondaryStateSnapshot = (VoidgloomEscapePlanner.SecondaryStateSnapshot)item;
            if (longVal < secondaryStateSnapshot.getTimestamp()) {
               continue;
            }

            obj = (VoidgloomEscapePlanner.SecondaryStateSnapshot)item;
            break;
         }

         obj = null;
         break;
      }

      if (obj == null) {
         obj = secondaryEntry;
      }

      if (obj != null) {
         WalkPathExecutor.Controls controls = ((VoidgloomEscapePlanner.SecondaryStateSnapshot)(obj)).resolveTimestamp(longVal);
         if (controls != null) {
            return controls;
         }
      }

      return entry;
   }

   private void processPendingQueue(long longVal) {
      while (true) {
         VoidgloomEscapePlanner.SecondaryStateSnapshot secondaryStateSnapshot = (VoidgloomEscapePlanner.SecondaryStateSnapshot)pendingQueue.firstOrNull();
         boolean flag;
         if (secondaryStateSnapshot != null) {
            VoidgloomEscapePlanner.SecondaryStateSnapshot secondaryStateSnapshot2 = secondaryStateSnapshot;
            flag = longVal >= secondaryStateSnapshot2.getTimestamp();
         } else {
            flag = false;
         }

         if (!flag) {
            return;
         }

         secondaryEntry = (VoidgloomEscapePlanner.SecondaryStateSnapshot)pendingQueue.removeFirst();
      }
   }

   private VoidgloomEscapePlanner.StateSnapshot resolveEntry(VoidgloomEscapePlanner.BowKind bowKind, long longVal) {
      PlayerPhysicsSimulator position2 = VoidgloomLandingPlanner.INSTANCE.getPosition();
      EnderMan enderMan = VoidgloomBossTracker.INSTANCE.getEnderMan();
      Vec3 vecAlt = VoidgloomBossTracker.INSTANCE.getVecAlt();
      this.updateTimestamp(position2, vecAlt, bowKind, longVal);
      VoidgloomEscapePlanner.NeverKind neverKind = this.resolveActive(bowKind);
      Iterable iterable = RangesKt.until(0, 3);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      Iterator it = iterable.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         list.add(INSTANCE.resolvePendingQueue(longVal + (long)idx));
      }

      List list2 = (List)list;
      Function2 block = VoidgloomBeamController.INSTANCE.resolveBiHandler(VoidgloomSoulcryPlanner.INSTANCE.getSwitchMappingsPrimary());
      double value = bowKind.isSecondaryEnabled() ? this.getAmount() : bowKind.getDeferredAmount();
      double value2 = bowKind.isSecondaryEnabled() ? RangesKt.coerceAtLeast(value - bowKind.getDeferredAmount(), 0.0) * 0.6 : 0.0;
      VoidgloomLandingPlanner.SecondaryPositionState secondaryPositionState = new VoidgloomLandingPlanner.SecondaryPositionState(
         position2,
         vecAlt,
         enderMan.getVehicle() != null,
         VoidgloomSoulcryPlanner.INSTANCE.getVecSecondary(),
         list2,
         longVal,
         VoidgloomBossTracker.INSTANCE.resolveDistanceForVec(position2.getPosition()),
         VoidgloomSoulcryPlanner.INSTANCE.getVec(),
         VoidgloomSoulcryPlanner.INSTANCE.getVecPrimary(),
         bowKind.getAltAmount() + value2,
         block
      );
      VoidgloomEscapePlanner.StateSnapshot stateSnapshot = new VoidgloomEscapePlanner.StateSnapshot(secondaryPositionState, bowKind, neverKind, active, value, value2);
      stateSnapshot.getDeque()
         .addAll(
            this.resolveItems(
               neverKind, bowKind, neverKind != VoidgloomEscapePlanner.NeverKind.ALWAYS && bowKind.isEnabled() && VoidgloomBossTracker.INSTANCE.getIndex() == null || active
            )
         );
      altEntry = stateSnapshot;
      return stateSnapshot;
   }

   private void updateTimestamp(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, VoidgloomEscapePlanner.BowKind bowKind, long longVal) {
      int idx = RangesKt.coerceIn((int)(longVal - timestamp), 1, 5);
      double value = position != null ? WorldUtils.horizontalDistance(position, playerPhysicsSimulator.getPosition()) : Double.MAX_VALUE;
      double horizDist = WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), vec);
      double value2 = VoidgloomLandingPlanner.INSTANCE.computeDistance(horizDist, playerPhysicsSimulator.getDistanceAlternate(), vec.y);
      boolean flag = bowKind.isEnabled() && (value2 < bowKind.getExtraAmount() || horizDist < bowKind.getAmount() - 1.0);
      secondaryCount = flag && value < 0.15 * (double)idx ? secondaryCount + idx : 0;
      position = playerPhysicsSimulator.getPosition();
      timestamp = longVal;
      boolean matched = secondaryCount >= 20;
      if (matched && !active) {
         String macroName = VoidgloomSlayerMacroFeature.INSTANCE.getMacroName();
         int index = secondaryCount;
         double value3 = NebulaRuntime.computeDistance(horizDist, 1);
         int index2 = index;
         NebulaChatLogger.logText(macroName, "Planner: Escape mode after " + index2 + " stuck ticks (d=" + value3 + ")");
      }

      active = matched;
   }

   private VoidgloomEscapePlanner.NeverKind resolveActive(VoidgloomEscapePlanner.BowKind bowKind) {
      return VoidgloomSlayerMacroFeature.INSTANCE.isFinalDestination() && !active
         ? VoidgloomEscapePlanner.NeverKind.ALWAYS
         : (bowKind.isSecondaryEnabled() ? VoidgloomEscapePlanner.NeverKind.STILL : VoidgloomEscapePlanner.NeverKind.NEVER);
   }

   private List resolveItems(VoidgloomEscapePlanner.NeverKind neverKind, VoidgloomEscapePlanner.BowKind bowKind, boolean flag) {
      List listBuilder = CollectionsKt.createListBuilder();
      List list = listBuilder;
      List list2 = CollectionsKt.listOf(Boolean.valueOf(neverKind == VoidgloomEscapePlanner.NeverKind.ALWAYS));
      listBuilder.add(new VoidgloomLandingPlanner.Candidate(0, 0, neverKind != VoidgloomEscapePlanner.NeverKind.NEVER, 0));
      if (neverKind == VoidgloomEscapePlanner.NeverKind.STILL) {
         listBuilder.add(new VoidgloomLandingPlanner.Candidate(0, 0, false, 0));
      }

      for (Pair pair : ((Iterable<kotlin.Pair>)(VoidgloomLandingPlanner.INSTANCE.getItems()))) {
         int idx = ((Number)pair.component1()).intValue();
         int index = ((Number)pair.component2()).intValue();

         for (boolean matched : (Iterable<Boolean>) list2) {
            list.add(new VoidgloomLandingPlanner.Candidate(idx, index, matched, 0));
            Object list3;
            if (matched) {
               Object secondaryItems = bowKind.getSecondaryItems();
               if (((Collection) secondaryItems).isEmpty()) {
                  list3 = bowKind.getItems();
               } else {
                  list3 = ((secondaryItems));
               }

               list3 = ((List) list3);
            } else {
               list3 = bowKind.getItems();
            }

            Iterable iterable = ((List) list3);

            for (Object item : iterable) {
               int index2 = ((Number)item).intValue();
               list.add(new VoidgloomLandingPlanner.Candidate(idx, index, matched, index2));
            }
         }
      }

      if (flag) {
         list.add(new VoidgloomLandingPlanner.Candidate(0, 0, false, 0, true));
         Iterable items2 = VoidgloomLandingPlanner.INSTANCE.getItems();

         for (Object item2 : items2) {
            Pair pair2 = (Pair)item2;
            int index3 = ((Number)pair2.component1()).intValue();
            int index4 = ((Number)pair2.component2()).intValue();
            list.add(new VoidgloomLandingPlanner.Candidate(index3, index4, false, 0, true));
         }
      }

      return CollectionsKt.build(listBuilder);
   }

   private void updateEntry(VoidgloomEscapePlanner.StateSnapshot stateSnapshot, long longVal, long longVal2) {
      long nowNanos = System.nanoTime();
      int fallbackCount = stateSnapshot.getFallbackCount();
      boolean flag = false;

      while (!flag && System.nanoTime() - longVal < 2000000L && stateSnapshot.getFallbackCount() - fallbackCount < 384) {
         flag = this.canHandleEntry(stateSnapshot);
      }

      stateSnapshot.setSecondaryTimestamp(stateSnapshot.getSecondaryTimestamp() + (System.nanoTime() - nowNanos));
      if (flag) {
         this.updateEntry(stateSnapshot, longVal2);
      }
   }

   private boolean canHandleEntry(VoidgloomEscapePlanner.StateSnapshot stateSnapshot) {
      VoidgloomLandingPlanner.Candidate candidate = (VoidgloomLandingPlanner.Candidate)stateSnapshot.getDeque().removeFirstOrNull();
      if (candidate != null) {
         VoidgloomLandingPlanner.PositionState positionState = this.resolveEntry(stateSnapshot, candidate, 0.0F);
         stateSnapshot.setFallbackCount(stateSnapshot.getFallbackCount() + positionState.getSecondaryCount());
         if (positionState.getText() == null) {
            stateSnapshot.getItems().add(new VoidgloomEscapePlanner.EntryAlt(positionState, this.resolveAmount(stateSnapshot, positionState)));
         } else {
            stateSnapshot.getSecondaryItems().add(positionState);
         }

         return false;
      } else {
         VoidgloomEscapePlanner.EntryAlt orNull = (VoidgloomEscapePlanner.EntryAlt)CollectionsKt.getOrNull(stateSnapshot.getLazyValue(), stateSnapshot.getAltCount());
         if (orNull != null) {
            VoidgloomEscapePlanner.EntryAlt entryAlt = orNull;
            orNull = stateSnapshot.getAltCount() < 4 ? entryAlt : null;
            if (orNull != null) {
               VoidgloomEscapePlanner.EntryAlt entryAlt2 = orNull;
               int altCount = stateSnapshot.getAltCount();
               stateSnapshot.setAltCount(altCount + 1);
               if (this.canHandleEntry(stateSnapshot, entryAlt2.getEntry())) {
                  stateSnapshot.setFallbackEntry(entryAlt2);
               }

               return stateSnapshot.getFallbackEntry() != null;
            }
         }

         return true;
      }
   }

   private boolean canHandleEntry(VoidgloomEscapePlanner.StateSnapshot stateSnapshot, VoidgloomLandingPlanner.PositionState positionState) {
      if (!VoidgloomLandingPlanner.INSTANCE.canHandleEntry(positionState, stateSnapshot.getEntry(), stateSnapshot.getAltAmount())) {
         return false;
      } else {
         Iterator it = items.iterator();

         while (it.hasNext()) {
            float amount2 = ((Number)it.next()).floatValue();
            VoidgloomLandingPlanner.PositionState positionState2 = this.resolveEntry(stateSnapshot, positionState.getEntry(), amount2);
            stateSnapshot.setFallbackCount(stateSnapshot.getFallbackCount() + positionState2.getSecondaryCount());
            if (positionState2.getText() != null) {
               return false;
            }
         }

         return true;
      }
   }

   private VoidgloomLandingPlanner.PositionState resolveEntry(VoidgloomEscapePlanner.StateSnapshot stateSnapshot, VoidgloomLandingPlanner.Candidate candidate, float floatVal) {
      return VoidgloomLandingPlanner.INSTANCE.resolveEntry(stateSnapshot.getEntry(), candidate, stateSnapshot.getSecondaryCount(), stateSnapshot.getAltAmount(), floatVal, stateSnapshot.getSecondaryEntry().isEnabled());
   }

   private void updateEntry(VoidgloomEscapePlanner.StateSnapshot stateSnapshot, long longVal) {
      VoidgloomEscapePlanner.EntryAlt entryAlt;
      VoidgloomEscapePlanner.CertifiedKind certifiedKind;
      VoidgloomLandingPlanner.Candidate candidate;
      label69: {
         entryAlt = stateSnapshot.getFallbackEntry();
         certifiedKind = entryAlt != null ? VoidgloomEscapePlanner.CertifiedKind.CERTIFIED : (!stateSnapshot.getItems().isEmpty() ? VoidgloomEscapePlanner.CertifiedKind.RECOVERY_ONLY : VoidgloomEscapePlanner.CertifiedKind.NO_SAFE_ACTION);
         if (entryAlt != null) {
            VoidgloomLandingPlanner.PositionState entry2 = entryAlt.getEntry();
            if (entry2 != null) {
               candidate = entry2.getEntry();
               if (candidate != null) {
                  break label69;
               }
            }
         }

         candidate = new VoidgloomLandingPlanner.Candidate(0, 0, true, 0);
      }

      VoidgloomLandingPlanner.Candidate candidate2;
      label63: {
         candidate2 = candidate;
         if (entryAlt != null) {
            VoidgloomLandingPlanner.PositionState entry3 = entryAlt.getEntry();
            if (entry3 != null) {
               candidate = entry3.getEntry();
               break label63;
            }
         }

         candidate = null;
      }

      fallbackEntry = candidate;
      altEntry = null;
      if (candidate2.isJump() && longVal > stateSnapshot.getTimestamp()) {
         fallbackEntry = null;
      } else {
         if (candidate2.getStrafe() != 0) {
            if (count != 0 && candidate2.getStrafe() != count) {
               TIMESTAMP = longVal;
            }

            count = candidate2.getStrafe();
         }

         pendingQueue.addLast(new VoidgloomEscapePlanner.SecondaryStateSnapshot(candidate2, stateSnapshot.getTimestamp(), stateSnapshot.getSecondaryCount()));
      }

      this.updateEntry(stateSnapshot, candidate2, certifiedKind, longVal);
   }

   private double resolveAmount(VoidgloomEscapePlanner.StateSnapshot stateSnapshot, VoidgloomLandingPlanner.PositionState positionState) {
      VoidgloomEscapePlanner.BowKind secondaryEntry2 = stateSnapshot.getSecondaryEntry();
      VoidgloomLandingPlanner.SecondaryPositionState entry2 = stateSnapshot.getEntry();
      VoidgloomLandingPlanner.Candidate entry3 = positionState.getEntry();
      PlayerPhysicsSimulator position2 = positionState.getPosition();
      double value = 1.0;
      double value2 = 0.0;
      double value3 = 0.0;
      int idx = 0;

      for (int i = positionState.getCount(); idx < i; idx++) {
         value3 += value
            * this.resolveAmount(
               secondaryEntry2, stateSnapshot.getSecondaryAmount(), positionState.getAmountArray()[idx], positionState.getSecondaryAmountArray()[idx], positionState.getFallbackAmountArray()[idx], positionState.getExtraAmountArray()[idx]
            );
         value2 += value;
         value *= 0.97;
      }

      double horizDist = WorldUtils.horizontalDistance(position2.getPosition(), positionState.getSecondaryPosition());
      double value4 = VoidgloomLandingPlanner.INSTANCE.computeDistance(horizDist, position2.getDistanceAlternate(), positionState.getSecondaryPosition().y);
      value3 += 10.0 * this.resolveAmount(secondaryEntry2, stateSnapshot.getSecondaryAmount(), horizDist, entry2.resolveExtraPosition(position2.getPosition(), positionState.getSecondaryPosition()), value4, Double.MAX_VALUE);
      value2 += 10.0;
      double value5 = value3 / value2;
      if (!entry3.isEnabled() && (stateSnapshot.getFallbackAmount() < secondaryEntry2.getAmount() || stateSnapshot.getFallbackAmount() > secondaryEntry2.getSecondaryAmount() + stateSnapshot.getSecondaryAmount())) {
         value5 += 0.3;
      }

      value5 += 0.6 * (double)positionState.getAltCount() / (double)positionState.getCount();
      value5 += secondaryEntry2.getExtendedAmount() * (double)positionState.getFallbackCount() / (double)positionState.getCount();
      value5 += secondaryEntry2.getPendingAmount() * positionState.getAmount() / (double)positionState.getCount();
      Iterable iterable = RangesKt.until(0, positionState.getCount());
      int index;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         index = 0;
      } else {
         int index2 = 0;
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int index3 = ((IntIterator)it).nextInt();
            if (positionState.getAltAmountArray()[index3] > stateSnapshot.getAmount()) {
               if (++index2 < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         index = index2;
      }

      int index4 = index;
      value5 += 2.0 * (double)index4 / (double)positionState.getCount();
      if (entry3.isEnabled() && this.canHandleEntryAlt(entry2, positionState)) {
         value5 += 0.6;
      }

      value5 += (entry2.getBiHandler() != null ? 2.0 : 0.4) * (double)positionState.getExtraCount();
      if (!Objects.equals(entry3, fallbackEntry)) {
         value5 += 0.4;
      }

      if (entry3.getStrafe() != 0 && count != 0 && entry3.getStrafe() != count && entry2.getTimestamp() - TIMESTAMP < 20L) {
         value5++;
      }

      double value6 = entry2.getAltAmount() - positionState.getSecondaryAmount();
      if (value6 > 0.6) {
         value5 += 0.25 * value6;
      }

      if (value6 > 3.05) {
         value5 += 0.5 * value6;
      }

      value5 += 3.0 * positionState.getAltAmount() / (double)positionState.getCount();
      value5 += 15.0 * positionState.getFallbackAmount() / (double)positionState.getCount();
      value5 += 2.0 * (1.0 - TerrainClearanceAnalyzer.INSTANCE.getOpennessRatio(position2.getDistanceSecondary(), position2.getDistanceInternal(), position2.getDistanceAlternate()));
      if (TerrainClearanceAnalyzer.INSTANCE.getNearestDropDistance(position2.getDistanceSecondary(), position2.getDistanceInternal(), position2.getDistanceAlternate()) < 1.5) {
         value5++;
      }

      value5 += 2.5 * (1.0 - TerrainClearanceAnalyzer.INSTANCE.getEscapeClearance(position2.getDistanceSecondary(), position2.getDistanceInternal(), position2.getDistanceAlternate(), positionState.getSecondaryPosition()) / 6.0);
      if (stateSnapshot.getAltEntry() == VoidgloomEscapePlanner.NeverKind.STILL && !entry3.isEnabled()) {
         boolean isSneak = entry3.isSneak();
         WalkPathExecutor.Controls controls = (WalkPathExecutor.Controls)CollectionsKt.lastOrNull(entry2.getItems());
         if (isSneak != (!(controls != null) || (controls.isSneak()))) {
            value5 += 0.3;
         }
      }

      return value5;
   }

   private double resolveAmount(VoidgloomEscapePlanner.BowKind bowKind, double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5) {
      double value = bowKind.getSecondaryAmount() + doubleVal;
      double value2 = doubleVal2 < bowKind.getAmount() ? bowKind.getAmount() - doubleVal2 : (doubleVal2 > value ? doubleVal2 - value : 0.0);
      double value3 = 1.0 * value2 * value2 + bowKind.getFallbackAmount() * doubleVal3 * doubleVal3;
      if (doubleVal4 < bowKind.getExtraAmount()) {
         value3 += 10.0 * (bowKind.getExtraAmount() - doubleVal4) * (bowKind.getExtraAmount() - doubleVal4);
      }

      if (doubleVal5 < bowKind.getAuxAmount()) {
         value3 += 3.0 * (bowKind.getAuxAmount() - doubleVal5) * (bowKind.getAuxAmount() - doubleVal5);
      }

      return value3;
   }

   private boolean canHandleEntryAlt(VoidgloomLandingPlanner.SecondaryPositionState secondaryPositionState, VoidgloomLandingPlanner.PositionState positionState) {
      PlayerPhysicsSimulator position2 = positionState.getPosition();
      VoidgloomLandingPlanner.Candidate entry2 = positionState.getEntry();
      double horizDist = WorldUtils.horizontalDistance(position2.getPosition(), secondaryPositionState.getPosition().getPosition());
      double value = entry2.isSneak() ? secondaryPositionState.getPosition().getDistancePrimary() : (entry2.isSecondaryEnabled() ? 1.3 : 1.0);
      int idx = entry2.getPulse() > 0 ? entry2.getPulse() : positionState.getCount();
      return horizDist < 0.18 * secondaryPositionState.getPosition().getDistance() * 2.16 * value * (double)idx;
   }

   private void updateEntry(VoidgloomEscapePlanner.StateSnapshot stateSnapshot, VoidgloomLandingPlanner.Candidate candidate, VoidgloomEscapePlanner.CertifiedKind certifiedKind, long longVal) {
      String str = candidate.getText() + " " + certifiedKind;
      if (!Objects.equals(str, text)) {
         VoidgloomEscapePlanner.EntryAlt entryAlt;
         String text3;
         label54: {
            text = str;
            entryAlt = stateSnapshot.getFallbackEntry();
            if (entryAlt != null) {
               VoidgloomLandingPlanner.PositionState entry2 = entryAlt.getEntry();
               if (entry2 != null) {
                  VoidgloomLandingPlanner.PositionState positionState = entry2;
                  text3 = " -> " + NebulaRuntime.computeDistance(positionState.getAmountArray()[positionState.getCount() - 1], 1);
                  if (text3 != null) {
                     break label54;
                  }
               }
            }

            text3 = "";
         }

         String text4 = text3;
         Iterable secondaryItems = stateSnapshot.getSecondaryItems();
         String formatted = KotlinStringUtils.joinToString(GroupingKt.eachCount(new VoidgloomEscapePlanner.SecondaryEntry(secondaryItems)).entrySet(), ", ", ((kotlin.jvm.functions.Function1) entry -> VoidgloomEscapePlanner.resolveText((java.util.Map.Entry) entry)));
         String text5 = formatted.length() == 0 ? "" : " (" + formatted + ")";
         double value = NebulaRuntime.computeDistance((double)stateSnapshot.getSecondaryTimestamp() / 1000000.0, 1);
         String text6 = stateSnapshot.isEnabled() ? ", escape" : "";
         String text7 = stateSnapshot.getEntry().getBiHandler() != null && entryAlt != null
            ? ", no bow shot at " + entryAlt.getEntry().getExtraCount() + "/2 checks"
            : "";
         double value2 = entryAlt != null ? entryAlt.getAmount() : Double.NaN;
         text3 = VoidgloomSlayerMacroFeature.INSTANCE.getMacroName();
         String text2 = candidate.getText();
         double value3 = NebulaRuntime.computeDistance(stateSnapshot.getFallbackAmount(), 1);
         double value4 = NebulaRuntime.computeDistance(value2, 2);
         int count2 = stateSnapshot.getItems().size();
         int count3 = stateSnapshot.getSecondaryItems().size();
         long val = longVal - stateSnapshot.getEntry().getTimestamp() + 1L;
         int fallbackCount = stateSnapshot.getFallbackCount();
         int idx = count3;
         int index = count2;
         double value5 = value4;
         double value6 = value3;
         String text8 = text2;
         NebulaChatLogger.logText(
            text3,
            "Planner: Plan "
               + text8
               + " "
               + certifiedKind
               + " d "
               + value6
               + text4
               + " score "
               + value5
               + ", "
               + index
               + " ok, "
               + idx
               + " rejected"
               + text5
               + ", "
               + fallbackCount
               + " sims over "
               + val
               + "t, "
               + value
               + " ms"
               + text6
               + text7
         );
      }
   }

   public static final CharSequence resolveText(Entry entry2) {
      return entry2.getKey() + " " + entry2.getValue();
   }

   static {
      Float[] floatVals = new Float[]{7.0F, -7.0F};
      items = CollectionsKt.listOf(floatVals);
   }

   public static enum BowKind {
      BOW(3.0, 11.5, 9.75, 0.04, 3.0, 5.0, 0.0, Double.MAX_VALUE, 0.0, true, CollectionsKt.listOf(new Integer[]{6, 12}), CollectionsKt.emptyList()),
      BOW_NEAR(3.0, 6.0, 3.5, 0.1, 3.0, 1.0, 0.6, Double.MAX_VALUE, 0.0, true, CollectionsKt.listOf(new Integer[]{6, 12}), CollectionsKt.emptyList()),
      KEEP(8.5, 11.5, 9.75, 0.04, 8.5, 5.0, 0.0, Double.MAX_VALUE, 0.0, true, CollectionsKt.listOf(new Integer[]{6, 12}), CollectionsKt.emptyList()),
      HIDE( 0.0, Double.MAX_VALUE, 8.5, 0.04, 4.5, 3.0, 0.0, Double.MAX_VALUE, 0.0, false, CollectionsKt.listOf(new Integer[]{6, 12}), CollectionsKt.emptyList() ),
      MELEE(1.4, 2.4, 1.9, 0.1, 1.3, 1.0, 0.6, 3.0, 0.1, false, CollectionsKt.listOf(new Integer[]{3, 6}), CollectionsKt.listOf(Integer.valueOf(6))),
      WINDOW(1.4, 2.9, 2.6, 0.5, 1.3, 1.0, 0.6, 3.0, 0.0, false, CollectionsKt.listOf(new Integer[]{2, 4}), CollectionsKt.listOf(Integer.valueOf(6)));

      public final double amount;
      public final double secondaryAmount;
      public final double altAmount;
      public final double fallbackAmount;
      public final double extraAmount;
      public final double auxAmount;
      public final double extendedAmount;
      public final double deferredAmount;
      public final double pendingAmount;
      public final boolean enabled;
      public final List items;
      public final List secondaryItems;
      public final boolean secondaryEnabled;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private BowKind(
         double amount2,
         double secondaryAmount2,
         double altAmount2,
         double fallbackAmount2,
         double extraAmount2,
         double auxAmount2,
         double extendedAmount2,
         double deferredAmount2,
         double pendingAmount2,
         boolean enabled2,
         List items2,
         List secondaryItems2
      ) {
         this.amount = amount2;
         this.secondaryAmount = secondaryAmount2;
         this.altAmount = altAmount2;
         this.fallbackAmount = fallbackAmount2;
         this.extraAmount = extraAmount2;
         this.auxAmount = auxAmount2;
         this.extendedAmount = extendedAmount2;
         this.deferredAmount = deferredAmount2;
         this.pendingAmount = pendingAmount2;
         this.enabled = enabled2;
         this.items = items2;
         this.secondaryItems = secondaryItems2;
         this.secondaryEnabled = this.deferredAmount < Double.MAX_VALUE;
      }

      public final double getAmount() {
         return this.amount;
      }

      public final double getSecondaryAmount() {
         return this.secondaryAmount;
      }

      public final double getAltAmount() {
         return this.altAmount;
      }

      public final double getFallbackAmount() {
         return this.fallbackAmount;
      }

      public final double getExtraAmount() {
         return this.extraAmount;
      }

      public final double getAuxAmount() {
         return this.auxAmount;
      }

      public final double getExtendedAmount() {
         return this.extendedAmount;
      }

      public final double getDeferredAmount() {
         return this.deferredAmount;
      }

      public final double getPendingAmount() {
         return this.pendingAmount;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final List getItems() {
         return this.items;
      }

      public final List getSecondaryItems() {
         return this.secondaryItems;
      }

      public final boolean isSecondaryEnabled() {
         return this.secondaryEnabled;
      }


   }

   public static enum CertifiedKind {
      CERTIFIED,
      RECOVERY_ONLY,
      NO_SAFE_ACTION;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static enum NeverKind {
      NEVER,
      STILL,
      ALWAYS;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class StateSnapshot {
      public final VoidgloomLandingPlanner.SecondaryPositionState entry;
      public final VoidgloomEscapePlanner.BowKind secondaryEntry;
      public final VoidgloomEscapePlanner.NeverKind altEntry;
      public final boolean enabled;
      public final double amount;
      public final double secondaryAmount;
      public final int count;
      public final long timestamp;
      public final int secondaryCount;
      public final double altAmount;
      public final double fallbackAmount;
      public final ArrayDeque deque;
      public final ArrayList items;
      public final ArrayList secondaryItems;
      public final Lazy lazyValue;
      public int altCount;
      public VoidgloomEscapePlanner.EntryAlt fallbackEntry;
      public int fallbackCount;
      public long secondaryTimestamp;

      public StateSnapshot(VoidgloomLandingPlanner.SecondaryPositionState entry2, VoidgloomEscapePlanner.BowKind secondaryEntry2, VoidgloomEscapePlanner.NeverKind altEntry2, boolean enabled2, double amount2, double secondaryAmount2) {
         super();
         this.entry = entry2;
         this.secondaryEntry = secondaryEntry2;
         this.altEntry = altEntry2;
         this.enabled = enabled2;
         this.amount = amount2;
         this.secondaryAmount = secondaryAmount2;
         this.count = VoidgloomBossTracker.INSTANCE.getTickCounterPrimary();
         this.timestamp = this.entry.getTimestamp() + (long)3;
         this.secondaryCount = this.enabled ? 40 : 20;
         this.altAmount = this.enabled ? 6.05 : 3.05;
         this.fallbackAmount = WorldUtils.horizontalDistance(this.entry.getPosition().getPosition(), this.entry.getSecondaryPosition());
         this.deque = new ArrayDeque();
         this.items = new ArrayList();
         this.secondaryItems = new ArrayList();
         this.lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> VoidgloomEscapePlanner.StateSnapshot.sortItems(this)));
      }

      public final VoidgloomLandingPlanner.SecondaryPositionState getEntry() {
         return this.entry;
      }

      public final VoidgloomEscapePlanner.BowKind getSecondaryEntry() {
         return this.secondaryEntry;
      }

      public final VoidgloomEscapePlanner.NeverKind getAltEntry() {
         return this.altEntry;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final double getAmount() {
         return this.amount;
      }

      public final double getSecondaryAmount() {
         return this.secondaryAmount;
      }

      public final int getCount() {
         return this.count;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      public final double getAltAmount() {
         return this.altAmount;
      }

      public final double getFallbackAmount() {
         return this.fallbackAmount;
      }

      public final ArrayDeque getDeque() {
         return this.deque;
      }

      public final ArrayList getItems() {
         return this.items;
      }

      public final ArrayList getSecondaryItems() {
         return this.secondaryItems;
      }

      public final List getLazyValue() {
         Lazy lazyValue2 = this.lazyValue;
         return (List)lazyValue2.getValue();
      }

      public final int getAltCount() {
         return this.altCount;
      }

      public final void setAltCount(int altCount2) {
         this.altCount = altCount2;
      }

      public final VoidgloomEscapePlanner.EntryAlt getFallbackEntry() {
         return this.fallbackEntry;
      }

      public final void setFallbackEntry(VoidgloomEscapePlanner.EntryAlt fallbackEntry2) {
         this.fallbackEntry = fallbackEntry2;
      }

      public final int getFallbackCount() {
         return this.fallbackCount;
      }

      public final void setFallbackCount(int fallbackCount2) {
         this.fallbackCount = fallbackCount2;
      }

      public final long getSecondaryTimestamp() {
         return this.secondaryTimestamp;
      }

      public final void setSecondaryTimestamp(long secondaryTimestamp2) {
         this.secondaryTimestamp = secondaryTimestamp2;
      }

      public static final List sortItems(VoidgloomEscapePlanner.StateSnapshot stateSnapshot) {
         Iterable items2 = stateSnapshot.items;
         return CollectionsKt.sortedWith(items2, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         VoidgloomEscapePlanner.EntryAlt cmpEntryAlt = (VoidgloomEscapePlanner.EntryAlt)_cmpA1;
         Comparable cmpAmount = cmpEntryAlt.getAmount();
         cmpEntryAlt = (VoidgloomEscapePlanner.EntryAlt)_cmpB1;
         Comparable cmpComparable = cmpAmount;
         return ComparisonsKt.compareValues(cmpComparable, cmpEntryAlt.getAmount());
      }));
      }
   }

   public static final class EntryAlt {
      public final VoidgloomLandingPlanner.PositionState entry;
      public final double amount;

      public EntryAlt(VoidgloomLandingPlanner.PositionState entry2, double amount2) {
         this.entry = entry2;
         this.amount = amount2;
      }

      public final VoidgloomLandingPlanner.PositionState getEntry() {
         return this.entry;
      }

      public final double getAmount() {
         return this.amount;
      }
   }

   public static final class SecondaryStateSnapshot {
      public final VoidgloomLandingPlanner.Candidate entry;
      public final long timestamp;
      public final int count;

      public SecondaryStateSnapshot(VoidgloomLandingPlanner.Candidate entry2, long timestamp2, int count2) {
         this.entry = entry2;
         this.timestamp = timestamp2;
         this.count = count2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final WalkPathExecutor.Controls resolveTimestamp(long longVal) {
         int idx = (int)(longVal - this.timestamp);
         return idx >= this.count ? new WalkPathExecutor.Controls(this.entry.isSneak()) : this.entry.resolveJump(idx);
      }
   }

   public static final class SecondaryEntry implements Grouping {
      public final Iterable items;

      public SecondaryEntry(Iterable items2) {
         this.items = items2;
      }

      @Override
      public Iterator sourceIterator() {
         return this.items.iterator();
      }

      @Override
      public Object keyOf(Object obj) {
         VoidgloomLandingPlanner.PositionState positionState = (VoidgloomLandingPlanner.PositionState)obj;
         return positionState.getText();
      }
   }

}
