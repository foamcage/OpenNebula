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
public enum CosmeticVisibility {
   PUBLIC,
   SELF_ONLY,
   DISABLED;

   public static final CosmeticVisibility.CompanionAlt Companion = new CosmeticVisibility.CompanionAlt(null);
   public static final Lazy $cachedSerializer$delegate = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) CosmeticVisibility::_init_$_anonymous_));
   public static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   public static final KSerializer _init_$_anonymous_() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.CosmeticVisibility", values());
   }

   public static final Lazy cachedSerializerDelegate() {
      return $cachedSerializer$delegate;
   }


   public static final class CompanionAlt {
      private KSerializer get$cachedSerializer() {
         return (KSerializer)CosmeticVisibility.cachedSerializerDelegate().getValue();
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
