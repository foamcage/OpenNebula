package zip.nebula.client.feature.mining.hotm;

import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.internal.EnumsKt;

@Serializable
public enum HotmPresetPlanType {
   DWARVEN_COMMISSIONS("Dwarven Commissions"),
   MITHRIL_POWDER("Mithril Powder Grinding"),
   GEMSTONE_POWDER("Gemstone Powder Grinding"),
   BALANCED("Balanced"),
   CUSTOM("Custom");

   public static final HotmPresetPlanType.CompanionHandler Companion = new HotmPresetPlanType.CompanionHandler(null);
   public final String label;
   public static final Lazy lazyValue = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HotmPresetPlanType::encodePayload));
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public final String getLabel() {
      return this.label;
   }


   public final HotmPlan getHotmPlan() {
      return switch (this) {
         case DWARVEN_COMMISSIONS -> HotmTreePresets.INSTANCE.getDWARVEN_COMMISSIONS();
         case MITHRIL_POWDER -> HotmTreePresets.INSTANCE.getMITHRIL_POWDER();
         case GEMSTONE_POWDER -> HotmTreePresets.INSTANCE.getGEMSTONE_POWDER();
         case BALANCED -> HotmTreePresets.INSTANCE.getBALANCED();
         case CUSTOM -> throw new IllegalStateException("Custom plan is stored in HotmPlannerConfig".toString());
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final KSerializer encodePayload() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.feature.mining.HotmPresetPlanType", values());
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   private HotmPresetPlanType(String label2) {
      this.label = label2;
   }

   public static final Lazy getLazyValue() {
      return lazyValue;
   }

   

   public static final class CompanionHandler {
      private KSerializer encodePayload() {
         return (KSerializer)HotmPresetPlanType.getLazyValue().getValue();
      }

      public final KSerializer getKSerializer() {
         return this.encodePayload();
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }
   }
}
