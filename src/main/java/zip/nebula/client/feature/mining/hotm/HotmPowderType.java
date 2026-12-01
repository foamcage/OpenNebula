package zip.nebula.client.feature.mining.hotm;

import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.internal.EnumsKt;

@Serializable
public enum HotmPowderType {
   MITHRIL("Mithril"),
   GEMSTONE("Gemstone"),
   GLACITE("Glacite");

   public static final HotmPowderType.CompanionHandler Companion = new HotmPowderType.CompanionHandler(null);
   public final String label;
   public static final Lazy lazyValue = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HotmPowderType::encodePayload));
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   public final String getLabel() {
      return this.label;
   }

   private HotmPowderType(String label2) {
      this.label = label2;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   public static final KSerializer encodePayload() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.feature.mining.HotmPowderType", values());
   }


   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
