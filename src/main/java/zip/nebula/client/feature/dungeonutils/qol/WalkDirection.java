package zip.nebula.client.feature.dungeonutils.qol;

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
public enum WalkDirection {
   Forward,
   Left,
   Right,
   Back;

   public static final WalkDirection.CompanionHandler Companion = new WalkDirection.CompanionHandler(null);
   public static final Lazy lazyValue = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) WalkDirection::createSerializer));
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static final Lazy getLazyValue() {
      return lazyValue;
   }


   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public static final KSerializer createSerializer() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.feature.dungeonutils.WalkDirection", values());
   }

   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final KSerializer createSerializer() {
         return this.createSerializerSecondary();
      }

      private KSerializer createSerializerSecondary() {
         return (KSerializer)WalkDirection.getLazyValue().getValue();
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
