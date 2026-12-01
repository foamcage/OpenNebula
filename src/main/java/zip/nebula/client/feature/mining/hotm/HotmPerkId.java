package zip.nebula.client.feature.mining.hotm;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

public enum HotmPerkId {
   MINING_SPEED("mining_speed", "Mining Speed", 1, 3, HotmPowderType.MITHRIL, 50, 3.0, 0, 0, 384, null),
   MINING_SPEED_BOOST("mining_speed_boost", "Mining Speed Boost", 2, 1, null, null, null, 0, 0, 496, null),
   PRECISION_MINING("precision_mining", "Precision Mining", 2, 2, null, null, null, 0, 0, 496, null),
   MINING_FORTUNE("mining_fortune", "Mining Fortune", 2, 3, HotmPowderType.MITHRIL, 50, 3.05, 0, 0, 384, null),
   TITANIUM_INSANIUM("titanium_insanium", "Titanium Insanium", 2, 4, HotmPowderType.MITHRIL, 50, 3.1, 0, 0, 384, null),
   PICKOBULUS("pickobulus", "Pickobulus", 2, 5, null, null, null, 0, 0, 496, null),
   LUCK_OF_THE_CAVE("luck_of_the_cave", "Luck of the Cave", 3, 1, HotmPowderType.MITHRIL, 45, 3.07, 0, 0, 384, null),
   EFFICIENT_MINER("efficient_miner", "Efficient Miner", 3, 3, HotmPowderType.MITHRIL, 100, 2.6, 0, 0, 384, null),
   QUICK_FORGE("quick_forge", "Quick Forge", 3, 5, HotmPowderType.MITHRIL, 20, 3.2, 0, 0, 384, null),
   SKY_MALL("sky_mall", "Sky Mall", 4, 0, null, null, null, 0, 0, 496, null),
   OLD_SCHOOL("old_school", "Old-School", 4, 1, HotmPowderType.GEMSTONE, 20, 4.0, 0, 0, 384, null),
   PROFESSIONAL("professional", "Professional", 4, 2, HotmPowderType.GEMSTONE, 140, 2.3, 0, 0, 384, null),
   MOLE("mole", "Mole", 4, 3, HotmPowderType.GEMSTONE, 200, 2.17883, 0, 0, 384, null),
   GEM_LOVER("gem_lover", "Gem Lover", 4, 4, HotmPowderType.GEMSTONE, 20, 4.0, 0, 0, 384, null),
   SEASONED_MINEMAN("seasoned_mineman", "Seasoned Mineman", 4, 5, HotmPowderType.GEMSTONE, 100, 2.3, 0, 0, 384, null),
   FRONT_LOADED("front_loaded", "Front Loaded", 4, 6, null, null, null, 0, 0, 496, null),
   DAILY_GRIND("daily_grind", "Daily Grind", 5, 1, null, null, null, 0, 0, 496, null),
   CORE_OF_THE_MOUNTAIN("core_of_the_mountain", "Core of the Mountain", 5, 3, null, 10, null, 0, 0, 208, null),
   DAILY_POWDER("daily_powder", "Daily Powder", 5, 5, null, null, null, 0, 0, 496, null),
   TUNNEL_VISION("tunnel_vision", "Tunnel Vision", 6, 0, null, null, null, 0, 0, 496, null),
   BLOCKHEAD("blockhead", "Blockhead", 6, 1, HotmPowderType.GEMSTONE, 20, 4.0, 0, 0, 384, null),
   SUBTERRANEAN_FISHER("subterranean_fisher", "Subterranean Fisher", 6, 2, HotmPowderType.GEMSTONE, 40, 3.07, 0, 0, 384, null),
   KEEP_IT_COOL("keep_it_cool", "Keep It Cool", 6, 3, HotmPowderType.GEMSTONE, 50, 3.07, 0, 0, 384, null),
   LONESOME_MINER("lonesome_miner", "Lonesome Miner", 6, 4, HotmPowderType.GEMSTONE, 45, 3.07, 0, 0, 384, null),
   GREAT_EXPLORER("great_explorer", "Great Explorer", 6, 5, HotmPowderType.GEMSTONE, 20, 4.0, 0, 0, 384, null),
   MANIAC_MINER("maniac_miner", "Maniac Miner", 6, 6, null, null, null, 0, 0, 496, null),
   SPEEDY_MINEMAN("speedy_mineman", "Speedy Mineman", 7, 1, HotmPowderType.GEMSTONE, 50, 3.2, 0, 0, 384, null),
   POWDER_BUFF("powder_buff", "Powder Buff", 7, 3, HotmPowderType.GEMSTONE, 50, 3.2, 0, 0, 384, null),
   FORTUNATE_MINEMAN("fortunate_mineman", "Fortunate Mineman", 7, 5, HotmPowderType.GEMSTONE, 50, 3.2, 0, 0, 384, null),
   MINERS_BLESSING("miners_blessing", "Miner's Blessing", 8, 0, null, null, null, 0, 0, 496, null),
   NO_STONE_UNTURNED("no_stone_unturned", "No Stone Unturned", 8, 1, HotmPowderType.GLACITE, 50, 3.05, 0, 0, 384, null),
   STRONG_ARM("strong_arm", "Strong Arm", 8, 2, HotmPowderType.GLACITE, 100, 2.3, 0, 0, 384, null),
   STEADY_HAND("steady_hand", "Steady Hand", 8, 3, HotmPowderType.GLACITE, 100, 2.6, 0, 0, 384, null),
   WARM_HEART("warm_heart", "Warm Heart", 8, 4, HotmPowderType.GLACITE, 50, 3.1, 0, 0, 384, null),
   SURVEYOR("surveyor", "Surveyor", 8, 5, HotmPowderType.GLACITE, 20, 4.0, 0, 0, 384, null),
   MINESHAFT_MAYHEM("mineshaft_mayhem", "Mineshaft Mayhem", 8, 6, null, null, null, 0, 0, 496, null),
   METAL_HEAD("metal_head", "Metal Head", 9, 1, HotmPowderType.GLACITE, 20, 4.0, 0, 0, 384, null),
   RAGS_TO_RICHES("rags_to_riches", "Rags to Riches", 9, 3, HotmPowderType.GLACITE, 50, 3.05, 0, 0, 384, null),
   EAGER_ADVENTURER("eager_adventurer", "Eager Adventurer", 9, 5, HotmPowderType.GLACITE, 100, 2.3, 0, 0, 384, null),
   GEMSTONE_INFUSION("gemstone_infusion", "Gemstone Infusion", 10, 0, null, null, null, 0, 0, 496, null),
   CRYSTALLINE("crystalline", "Crystalline", 10, 1, HotmPowderType.GLACITE, 50, 3.3, 0, 0, 384, null),
   GIFTS_FROM_THE_DEPARTED("gifts_from_the_departed", "Gifts from the Departed", 10, 2, HotmPowderType.GLACITE, 100, 2.45, 0, 0, 384, null),
   MINING_MASTER("mining_master", "Mining Master", 10, 3, HotmPowderType.GLACITE, 10, 5.0, 8, 0, 256, null),
   DEAD_MANS_CHEST("dead_mans_chest", "Dead Man's Chest", 10, 4, HotmPowderType.GLACITE, 50, 3.2, 0, 0, 384, null),
   VANGUARD_SEEKER("vanguard_seeker", "Vanguard Seeker", 10, 5, HotmPowderType.GLACITE, 50, 3.1, 0, 0, 384, null),
   SHEER_FORCE("sheer_force", "Sheer Force", 10, 6, null, null, null, 0, 0, 496, null);

   public static final HotmPerkId.CompanionHandler Companion = new HotmPerkId.CompanionHandler(null);
   public final String label;
   public final String labelPrimary;
   public final int count;
   public final int countPrimary;
   public final HotmPowderType hotmPowderType;
   public final Integer index;
   public final Double score;
   public final int countSecondary;
   public final int countFallback;
   public static final long[] timestampArray;
   public static final Map lookupMap;
   public static final Map lookupMapPrimary;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final Integer getIndex() {
      return this.index;
   }

   public final IntRange computeIntRange(HotmPowderType hotmPowderType2) {
      IntRange intRange;
      if (this == CORE_OF_THE_MOUNTAIN) {
         switch (hotmPowderType2) {
            case MITHRIL:
               intRange = new IntRange(1, 3);
               break;
            case GEMSTONE:
               intRange = new IntRange(4, 7);
               break;
            case GLACITE:
               intRange = new IntRange(8, 10);
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      } else {
         intRange = this.hotmPowderType == hotmPowderType2 ? new IntRange(1, this.index != null ? this.index : 0) : IntRange.Companion.getEMPTY();
      }

      return intRange;
   }

   public final long resolveTimestampForCount(int idx, int offset) {
      if (offset < idx) {
         String str = "Failed requirement.";
         throw new IllegalArgumentException(str.toString());
      } else {
         Iterable iterable = RangesKt.until(RangesKt.coerceAtLeast(idx, 1), offset);
         long val = 0L;
         Iterator it = iterable.iterator();

         while (it.hasNext()) {
            int index2 = ((IntIterator)it).nextInt();
            long val2 = this.resolveTimestampForCount(index2);
            val += val2;
         }

         return val;
      }
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public final String getLabel() {
      return this.label;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public static final Map getLookupMapPrimary() {
      return lookupMapPrimary;
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }

   private HotmPerkId(String label2, String labelPrimary2, int count2, int countPrimary2, HotmPowderType hotmPowderType2, Integer index2, Double score2, int countSecondary2, int countFallback2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
      this.count = count2;
      this.countPrimary = countPrimary2;
      this.hotmPowderType = hotmPowderType2;
      this.index = index2;
      this.score = score2;
      this.countSecondary = countSecondary2;
      this.countFallback = countFallback2;
   }

   HotmPerkId(
      String str,
      String str2,
      int idx,
      int offset,
      HotmPowderType hotmPowderType2,
      Integer intVal,
      Double doubleVal,
      int step,
      int cursor,
      int limit,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((limit & 16) != 0) {
         hotmPowderType2 = null;
      }

      if ((limit & 32) != 0) {
         intVal = null;
      }

      if ((limit & 64) != 0) {
         doubleVal = null;
      }

      if ((limit & 128) != 0) {
         step = 2;
      }

      if ((limit & 256) != 0) {
         cursor = 1;
      }

      this(str, str2, idx, offset, hotmPowderType2, intVal, doubleVal, step, cursor);
   }

   static {
      long[] longVals = new long[]{0L, 50000L, 100000L, 200000L, 300000L, 400000L, 500000L, 750000L, 1000000L, 1250000L};
      timestampArray = longVals;
      Iterable entries = getEntries();
      int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries, 10)), 16);
      Map map = new LinkedHashMap(idx);

      for (Object item : entries) {
         HotmPerkId hotmPerkId = (HotmPerkId)item;
         map.put(hotmPerkId.label, item);
      }

      lookupMap = map;
      Iterable entries2 = getEntries();
      idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries2, 10)), 16);
      map = new LinkedHashMap(idx);

      for (Object item2 : entries2) {
         HotmPerkId hotmPerkId2 = (HotmPerkId)item2;
         map.put(hotmPerkId2.labelPrimary.toLowerCase(Locale.ROOT), item2);
      }

      lookupMapPrimary = map;
   }

   public final HotmPowderType resolveHotmPowderTypeForCount(int idx) {
      return this == CORE_OF_THE_MOUNTAIN
         ? (
            ((1 <= idx) && (idx < 4))
               ? HotmPowderType.MITHRIL
               : (((4 <= idx) && (idx < 8)) ? HotmPowderType.GEMSTONE : (((8 <= idx) && (idx < 11)) ? HotmPowderType.GLACITE : null))
         )
         : this.hotmPowderType;
   }

   public final HotmPowderType getHotmPowderType() {
      return this.hotmPowderType;
   }

   public final int getCount() {
      return this.count;
   }


   public final long resolveTimestampForCount(int idx) {
      if (this == CORE_OF_THE_MOUNTAIN) {
         if (!(0 <= idx) || (idx >= timestampArray.length)) {
            String str = "Invalid " + this.labelPrimary + " level: " + idx;
            throw new IllegalArgumentException(str.toString());
         } else {
            return timestampArray[idx];
         }
      } else if (this.index == null || this.score == null) {
         String text = this.labelPrimary + " is not levelled with powder";
         throw new IllegalArgumentException(text.toString());
      } else if (!(0 <= idx) || (idx >= this.index)) {
         String text2 = "Invalid " + this.labelPrimary + " level: " + idx;
         throw new IllegalArgumentException(text2.toString());
      } else {
         return (long)Math.floor(Math.pow((double)(idx + this.countSecondary), this.score));
      }
   }

   public final boolean canHandleHotmPerkId(HotmPerkId hotmPerkId) {
      return Math.abs(this.count - hotmPerkId.count) + Math.abs(this.countPrimary - hotmPerkId.countPrimary) == 1;
   }

   public static final Map getLookupMap() {
      return lookupMap;
   }

   public final int getCountFallback() {
      return this.countFallback;
   }

   

   public static final class CompanionHandler {
      public final HotmPerkId resolveHotmPerkIdForLabel(String str) {
         return (HotmPerkId)HotmPerkId.getLookupMapPrimary().get(StringsKt.trim(str).toString().toLowerCase(Locale.ROOT));
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }

      public final HotmPerkId resolveHotmPerkIdForLabelPrimary(String str) {
         return (HotmPerkId)HotmPerkId.getLookupMap().get(str);
      }
   }
}
