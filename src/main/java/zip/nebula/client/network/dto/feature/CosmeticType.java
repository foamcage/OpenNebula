package zip.nebula.client.network.dto.feature;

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
public enum CosmeticType {
   NICK,
   CAPE,
   TRIM;

   public static final CosmeticType.CompanionAlt Companion = new CosmeticType.CompanionAlt(null);
   public static final Lazy $cachedSerializer$delegate = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CosmeticType::_init_$_anonymous_));
   public static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   public static final KSerializer _init_$_anonymous_() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.CosmeticType", values());
   }

   public static final Lazy cachedSerializerDelegate() {
      return $cachedSerializer$delegate;
   }


   public static final class CompanionAlt {
      private KSerializer get$cachedSerializer() {
         return (KSerializer)CosmeticType.cachedSerializerDelegate().getValue();
      }

      public CompanionAlt(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionAlt() {
      }

      public final KSerializer serializer() {
         return this.get$cachedSerializer();
      }
   }
}
