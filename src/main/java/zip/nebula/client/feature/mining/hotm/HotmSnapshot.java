package zip.nebula.client.feature.mining.hotm;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class HotmSnapshot {
   public final int hotmTier;
   public final int availableTokens;
   public final Set unlocked;
   public final Set unlockable;
   public final Map levels;
   public final Set scannedTiers;
   public final boolean tierKnown;
   public final boolean tokensKnown;
   public final HotmPowderCost coreUpgrade;

   public static HotmSnapshot copyWithDefaults(
      HotmSnapshot hotmSnapshot,
      int idx,
      int index,
      Set set,
      Set set2,
      Map map,
      Set set3,
      boolean flag,
      boolean flag2,
      HotmPowderCost hotmPowderCost,
      int offset,
      Object obj
   ) {
      if ((offset & 1) != 0) {
         idx = hotmSnapshot.hotmTier;
      }

      if ((offset & 2) != 0) {
         index = hotmSnapshot.availableTokens;
      }

      if ((offset & 4) != 0) {
         set = hotmSnapshot.unlocked;
      }

      if ((offset & 8) != 0) {
         set2 = hotmSnapshot.unlockable;
      }

      if ((offset & 16) != 0) {
         map = hotmSnapshot.levels;
      }

      if ((offset & 32) != 0) {
         set3 = hotmSnapshot.scannedTiers;
      }

      if ((offset & 64) != 0) {
         flag = hotmSnapshot.tierKnown;
      }

      if ((offset & 128) != 0) {
         flag2 = hotmSnapshot.tokensKnown;
      }

      if ((offset & 256) != 0) {
         hotmPowderCost = hotmSnapshot.coreUpgrade;
      }

      return hotmSnapshot.copy(idx, index, set, set2, map, set3, flag, flag2, hotmPowderCost);
   }

   public final HotmPowderCost getCoreUpgrade() {
      return this.coreUpgrade;
   }

   public final boolean isTokensKnown() {
      return this.tokensKnown;
   }

   public final Set getScannedTiers() {
      return this.scannedTiers;
   }

   public final HotmSnapshot mergeScannedTiers(IntRange intRange, Collection collection, Integer intVal, Integer intVal2) {
      Sequence sequence = SequencesKt.filter(CollectionsKt.asSequence(HotmPerkId.getEntries()), ((kotlin.jvm.functions.Function1) hotmPerkId -> HotmSnapshot.isPerkInTierRange(intRange, (HotmPerkId) hotmPerkId)));
      Collection set = new LinkedHashSet();
      int idx = 0;

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         HotmPerkId hotmPerkId2 = (HotmPerkId)item;
         set.add(hotmPerkId2.getLabel());
      }

      Set set2 = (Set)set;
      int index = intVal != null ? RangesKt.coerceIn((int)(intVal), (int)(1), (int)(10)) : this.hotmTier;
      int index2 = intVal2 != null ? intVal2 : this.availableTokens;
      Set set3 = SetsKt.minus(this.unlocked, set2);
      Iterable iterable = collection;
      Set set4 = set3;
      int index3 = index2;
      int index4 = index;
      Collection list = new ArrayList();

      for (Object item2 : iterable) {
         HotmMenuNode hotmMenuNode = (HotmMenuNode)item2;
         if (hotmMenuNode.isUnlocked()) {
            list.add(item2);
         }
      }

      List list2 = (List)list;
      Iterable iterable2 = list2;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

      for (Object item3 : iterable2) {
         HotmMenuNode hotmMenuNode2 = (HotmMenuNode)item3;
         list.add(hotmMenuNode2.getPerk().getLabel());
      }

      list2 = (List)list;
      set3 = SetsKt.plus(set4, list2);
      Set set5 = SetsKt.minus(this.unlockable, set2);
      Iterable iterable3 = collection;
      Set set6 = set5;
      set4 = set3;
      list = new ArrayList();

      for (Object item4 : iterable3) {
         HotmMenuNode hotmMenuNode3 = (HotmMenuNode)item4;
         if (hotmMenuNode3.isUnlockAvailable()) {
            list.add(item4);
         }
      }

      List list3 = (List)list;
      Iterable iterable4 = list3;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable4, 10));

      for (Object item5 : iterable4) {
         HotmMenuNode hotmMenuNode4 = (HotmMenuNode)item5;
         list.add(hotmMenuNode4.getPerk().getLabel());
      }

      list3 = (List)list;
      set5 = SetsKt.plus(set6, list3);
      Map map = MapsKt.minus(this.levels, set2);
      Iterable iterable5 = collection;
      Map map2 = map;
      Set set7 = set5;
      idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable5, 10)), 16);
      Map map3 = new LinkedHashMap(idx);

      for (Object item6 : iterable5) {
         HotmMenuNode hotmMenuNode5 = (HotmMenuNode)item6;
         Pair pair = TuplesKt.to(hotmMenuNode5.getPerk().getLabel(), hotmMenuNode5.getLevel());
         map3.put(pair.getFirst(), pair.getSecond());
      }

      HotmSnapshot hotmSnapshot = this;
      index = index4;
      index2 = index3;
      set3 = set4;
      set5 = set7;
      map = MapsKt.plus(map2, map3);
      Set set8 = SetsKt.plus(this.scannedTiers, intRange);
      boolean matched = this.tierKnown || intVal != null;
      boolean matched2 = this.tokensKnown || intVal2 != null;
      int first = intRange.getFirst();
      int last = intRange.getLast();
      idx = HotmPerkId.CORE_OF_THE_MOUNTAIN.getCount();
      HotmPowderCost hotmPowderCost;
      if ((first <= idx) && (idx <= last)) {
         Iterable iterable6 = collection;
         boolean matched3 = matched2;
         boolean matched4 = matched;
         Set set9 = set8;
         Map map4 = map;

         label87: {
            for (Object item7 : iterable6) {
               HotmMenuNode hotmMenuNode6 = (HotmMenuNode)item7;
               if (hotmMenuNode6.getPerk() == HotmPerkId.CORE_OF_THE_MOUNTAIN) {
                  hotmSnapshot = (HotmSnapshot)item7;
                  break label87;
               }
            }

            hotmSnapshot = null;
         }

         Object obj = hotmSnapshot;
         hotmSnapshot = this;
         index = index4;
         index2 = index3;
         set3 = set4;
         set5 = set7;
         map = map4;
         set8 = set9;
         matched = matched4;
         matched2 = matched3;
         hotmPowderCost = (HotmMenuNode)obj != null ? ((HotmMenuNode)obj).getNextUpgrade() : null;
      } else {
         hotmPowderCost = this.coreUpgrade;
      }

      return hotmSnapshot.copy(index, index2, set3, set5, map, set8, matched, matched2, hotmPowderCost);
   }

   public final boolean isTierKnown() {
      return this.tierKnown;
   }

   public final Set getUnlockable() {
      return this.unlockable;
   }

   public final boolean isPerkUnlocked(HotmPerkId hotmPerkId) {
      return this.unlocked.contains(hotmPerkId.getLabel());
   }

   public final int getHotmTier() {
      return this.hotmTier;
   }

   public final HotmSnapshot clearScannedTiers() {
      return copyWithDefaults(this, 0, 0, null, null, null, SetsKt.emptySet(), false, false, null, 287, null);
   }

   public final HotmSnapshot copy(int idx, int index, Set set, Set set2, Map map, Set set3, boolean flag, boolean flag2, HotmPowderCost hotmPowderCost) {
      return new HotmSnapshot(idx, index, set, set2, map, set3, flag, flag2, hotmPowderCost);
   }

   public static final boolean isPerkInTierRange(IntRange intRange, HotmPerkId hotmPerkId) {
      int first = intRange.getFirst();
      int last = intRange.getLast();
      int count = hotmPerkId.getCount();
      return (first <= count) && (count <= last);
   }

   public final int getAvailableTokens() {
      return this.availableTokens;
   }

   public HotmSnapshot() {
      this(0, 0, null, null, null, null, false, false, null, 511, null);
   }

   public HotmSnapshot(
      int idx, int index, Set set, Set set2, Map map, Set set3, boolean flag, boolean flag2, HotmPowderCost hotmPowderCost, int offset, DefaultConstructorMarker defaultMarker
   ) {
      if ((offset & 1) != 0) {
         idx = 1;
      }

      if ((offset & 2) != 0) {
         index = 0;
      }

      if ((offset & 4) != 0) {
         set = SetsKt.emptySet();
      }

      if ((offset & 8) != 0) {
         set2 = SetsKt.emptySet();
      }

      if ((offset & 16) != 0) {
         map = MapsKt.emptyMap();
      }

      if ((offset & 32) != 0) {
         set3 = SetsKt.emptySet();
      }

      if ((offset & 64) != 0) {
         flag = false;
      }

      if ((offset & 128) != 0) {
         flag2 = false;
      }

      if ((offset & 256) != 0) {
         hotmPowderCost = null;
      }

      this(idx, index, set, set2, map, set3, flag, flag2, hotmPowderCost);
   }

   public HotmSnapshot(int hotmTier2, int availableTokens2, Set unlocked2, Set unlockable2, Map levels2, Set scannedTiers2, boolean tierKnown2, boolean tokensKnown2, HotmPowderCost coreUpgrade2) {
      super();
      this.hotmTier = hotmTier2;
      this.availableTokens = availableTokens2;
      this.unlocked = unlocked2;
      this.unlockable = unlockable2;
      this.levels = levels2;
      this.scannedTiers = scannedTiers2;
      this.tierKnown = tierKnown2;
      this.tokensKnown = tokensKnown2;
      this.coreUpgrade = coreUpgrade2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotmSnapshot)) {
         return false;
      } else {
         HotmSnapshot hotmSnapshot = (HotmSnapshot)other;
         if (this.hotmTier != hotmSnapshot.hotmTier) {
            return false;
         } else if (this.availableTokens != hotmSnapshot.availableTokens) {
            return false;
         } else if (!Objects.equals(this.unlocked, hotmSnapshot.unlocked)) {
            return false;
         } else if (!Objects.equals(this.unlockable, hotmSnapshot.unlockable)) {
            return false;
         } else if (!Objects.equals(this.levels, hotmSnapshot.levels)) {
            return false;
         } else if (!Objects.equals(this.scannedTiers, hotmSnapshot.scannedTiers)) {
            return false;
         } else if (this.tierKnown != hotmSnapshot.tierKnown) {
            return false;
         } else {
            return !(this.tokensKnown != hotmSnapshot.tokensKnown) && (Objects.equals(this.coreUpgrade, hotmSnapshot.coreUpgrade));
         }
      }
   }

   @Override
   public String toString() {
      HotmPowderCost coreUpgrade2 = this.coreUpgrade;
      boolean tokensKnown2 = this.tokensKnown;
      boolean tierKnown2 = this.tierKnown;
      Set scannedTiers2 = this.scannedTiers;
      Map levels2 = this.levels;
      Set unlockable2 = this.unlockable;
      Set unlocked2 = this.unlocked;
      int availableTokens2 = this.availableTokens;
      int hotmTier2 = this.hotmTier;
      return "HotmSnapshot(hotmTier="
         + hotmTier2
         + ", availableTokens="
         + availableTokens2
         + ", unlocked="
         + unlocked2
         + ", unlockable="
         + unlockable2
         + ", levels="
         + levels2
         + ", scannedTiers="
         + scannedTiers2
         + ", tierKnown="
         + tierKnown2
         + ", tokensKnown="
         + tokensKnown2
         + ", coreUpgrade="
         + coreUpgrade2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.hotmTier);
      idx = idx * 31 + Integer.hashCode(this.availableTokens);
      idx = idx * 31 + this.unlocked.hashCode();
      idx = idx * 31 + this.unlockable.hashCode();
      idx = idx * 31 + this.levels.hashCode();
      idx = idx * 31 + this.scannedTiers.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.tierKnown);
      idx = idx * 31 + Boolean.hashCode(this.tokensKnown);
      return idx * 31 + (this.coreUpgrade == null ? 0 : this.coreUpgrade.hashCode());
   }

   public final int getPerkLevel(HotmPerkId hotmPerkId) {
      Integer intVal = (Integer)this.levels.get(hotmPerkId.getLabel());
      return intVal != null ? intVal : 0;
   }

   public final Map getLevels() {
      return this.levels;
   }
}
