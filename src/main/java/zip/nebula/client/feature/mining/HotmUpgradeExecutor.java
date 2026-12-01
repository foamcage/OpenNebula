package zip.nebula.client.feature.mining;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;

import zip.nebula.client.feature.mining.hotm.HotmMilestone;
import zip.nebula.client.feature.mining.hotm.HotmPerkAction;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPowderBalances;
import zip.nebula.client.feature.mining.hotm.HotmPowderCost;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.feature.mining.hotm.HotmSnapshot;
public final class HotmUpgradeExecutor {
   public static final HotmUpgradeExecutor INSTANCE = new HotmUpgradeExecutor();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd6e30} ({@code Java_zip_nebula_client_lllIllllIIIlIIllllllIIlllIIlIlIIlIIIlIIIlIlIlIIllIIlIlIIlIIlllII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIllllIIIlIIllllllIIlllIIlIlIIlIIIlIIIlIlIlIIllIIlIlIIlIIlllII}
    * @jniSymbol {@code IIllIllIIlIllIllIIIIIlIlIllIIllIIIIIllIIIIIIlIIIIIlIlIllIlIlIlIl}
    */
   public final native boolean executeHotmUpgradeBatch(
      HotmPlan hotmPlan, HotmSnapshot hotmSnapshot, HotmPowderBalances hotmPowderBalances, int idx
   );

   public static boolean invokeWithDefaults(
      HotmUpgradeExecutor hotmUpgradeExecutor, HotmPlan hotmPlan, HotmSnapshot hotmSnapshot, HotmPowderBalances hotmPowderBalances, int idx, int index, Object obj
   ) {
      if ((index & 8) != 0) {
         idx = 1;
      }

      return hotmUpgradeExecutor.executeHotmUpgradeBatch(hotmPlan, hotmSnapshot, hotmPowderBalances, idx);
   }

   private int resolveCount(HotmPlan hotmPlan, HotmSnapshot hotmSnapshot) {
      HotmPerkId CORE_OF_THE_MOUNTAIN = HotmPerkId.CORE_OF_THE_MOUNTAIN;
      Iterable entries = HotmPowderType.getEntries();
      int idx = 0;

      for (Object item : entries) {
         HotmPowderType hotmPowderType = (HotmPowderType)item;
         Map map = new LinkedHashMap();
         int index = 0;

         for (HotmMilestone hotmMilestone : ((Iterable<HotmMilestone>)(hotmPlan.resolveItems(hotmPowderType)))) {
            HotmPerkId hotmPerkId = HotmPerkId.Companion.resolveHotmPerkIdForLabelPrimary(hotmMilestone.getPerkId());
            if (hotmPerkId != null) {
               HotmPerkId hotmPerkId2 = hotmPerkId;
               if (hotmSnapshot.isPerkUnlocked(hotmPerkId2)) {
                  if (hotmPerkId2 == CORE_OF_THE_MOUNTAIN) {
                     HotmPowderCost coreUpgrade = hotmSnapshot.getCoreUpgrade();
                     if ((coreUpgrade != null ? coreUpgrade.getPowder() : null) == hotmPowderType && hotmSnapshot.getPerkLevel(CORE_OF_THE_MOUNTAIN) < hotmMilestone.getTargetLevel()) {
                        break;
                     }
                  } else {
                     Integer intVal = (Integer)map.get(hotmPerkId2);
                     int index2 = intVal != null ? intVal : RangesKt.coerceAtLeast(hotmSnapshot.getPerkLevel(hotmPerkId2), 1);
                     if (hotmMilestone.getTargetLevel() > index2) {
                        index += hotmMilestone.getTargetLevel() - index2;
                        map.put(hotmPerkId2, hotmMilestone.getTargetLevel());
                     }
                  }
               }
            }
         }

         idx += index;
      }

      return idx;
   }

   public final boolean isUnknown(HotmPlan hotmPlan, HotmSnapshot hotmSnapshot) {
      return hotmSnapshot.isTokensKnown() && this.resolveIndex(hotmPlan, hotmSnapshot) == null;
   }

   public final Integer resolveIndex(HotmPlan hotmPlan, HotmSnapshot hotmSnapshot) {
      Sequence sequence = SequencesKt.plus(
         CollectionsKt.asSequence(hotmPlan.getUnlocks()),
         SequencesKt.flatMap(CollectionsKt.asSequence(HotmPowderType.getEntries()), ((kotlin.jvm.functions.Function1) hotmPowderType -> HotmUpgradeExecutor.resolveSequence(hotmPlan, (HotmPowderType) hotmPowderType)))
      );
      Iterator it = SequencesKt.mapNotNull(sequence, ((kotlin.jvm.functions.Function1) (_a0) -> ((HotmPerkId.CompanionHandler)(HotmPerkId.Companion)).resolveHotmPerkIdForLabelPrimary(((java.lang.String) _a0)))).iterator();
      Comparable comparable;
      if (!it.hasNext()) {
         comparable = null;
      } else {
         HotmPerkId hotmPerkId = (HotmPerkId)it.next();
         Comparable count = hotmPerkId.getCount();

         while (it.hasNext()) {
            HotmPerkId hotmPerkId2 = (HotmPerkId)it.next();
            Comparable count2 = hotmPerkId2.getCount();
            if (count.compareTo(count2) < 0) {
               count = count2;
            }
         }

         comparable = count;
      }

      int idx = (Integer)comparable != null ? (Integer)comparable : 0;
      int index = hotmSnapshot.isTierKnown() ? Math.min(idx, hotmSnapshot.getHotmTier()) : idx;
      Iterable intRange = new IntRange(1, index);
      Iterator it2 = intRange.iterator();

      comparable = null;
      while (it2.hasNext()) {
            Object obj = it2.next();
            int index2 = ((Number)obj).intValue();
            if (hotmSnapshot.getScannedTiers().contains(index2)) {
               continue;
            }

            comparable = (Comparable)obj;
            break;
         }

      return (Integer)comparable;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd6e30} ({@code Java_zip_nebula_client_lllIllllIIIlIIllllllIIlllIIlIlIIlIIIlIIIlIlIlIIllIIlIlIIlIIlllII__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIllllIIIlIIllllllIIlllIIlIlIIlIIIlIIIlIlIlIIllIIlIlIIlIIlllII}
    * @jniSymbol {@code IllIllIlIIIIIlllIllIIlIIIlIllIlIlIIIIllllllIllIlllllllIIllIllIll}
    */
   public final native HotmPerkAction selectNextHotmUpgrade(
      HotmPlan hotmPlan, HotmSnapshot hotmSnapshot, HotmPowderBalances hotmPowderBalances
   );

   public final boolean isMININGSPEEDEnum(HotmPerkId hotmPerkId, HotmSnapshot hotmSnapshot) {
      if (hotmPerkId != HotmPerkId.MINING_SPEED && hotmPerkId != HotmPerkId.CORE_OF_THE_MOUNTAIN) {
         Iterable entries = HotmPerkId.getEntries();
         boolean flag;
         if (entries instanceof Collection && ((Collection)entries).isEmpty()) {
            flag = false;
         } else {
            Iterator it = entries.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               HotmPerkId hotmPerkId2 = (HotmPerkId)obj;
               if (hotmSnapshot.isPerkUnlocked(hotmPerkId2) && hotmPerkId.canHandleHotmPerkId(hotmPerkId2)) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      } else {
         return true;
      }
   }

   public static final Sequence resolveSequence(HotmPlan hotmPlan, HotmPowderType hotmPowderType) {
      return SequencesKt.map(CollectionsKt.asSequence(hotmPlan.resolveItems(hotmPowderType)), HotmUpgradeExecutor.PerkId.INSTANCE);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfd6e30}
    * JNI Export: {@code Java_zip_nebula_client_lllIllllIIIlIIllllllIIlllIIlIlIIlIIIlIIIlIlIlIIllIIlIlIIlIIlllII__00024obliqa}
    * Original Class: {@code zip/nebula/client/lllIllllIIIlIIllllllIIlllIIlIlIIlIIIlIIIlIlIlIIllIIlIlIIlIIlllII}
    */
   private static native void $obliqa();



   public static final class PerkId extends PropertyReference1Impl {
      public static final HotmUpgradeExecutor.PerkId INSTANCE = new HotmUpgradeExecutor.PerkId();

      public PerkId() {
         super(HotmMilestone.class, "perkId", "getPerkId()Ljava/lang/String;", 0);
      }

      @Override
      public Object get(Object obj) {
         return ((HotmMilestone)obj).getPerkId();
      }
   }
}
