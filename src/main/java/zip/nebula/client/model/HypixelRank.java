package zip.nebula.client.model;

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
public enum HypixelRank {
   NONE,
   VIP,
   MVP,
   MVP_PLUS_PLUS;

   public static final HypixelRank.CompanionAlt Companion = new HypixelRank.CompanionAlt(null);
   public static final Lazy $cachedSerializer$delegate = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) HypixelRank::_init_$_anonymous_));
   public static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   public static final KSerializer _init_$_anonymous_() {
      return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.HypixelRank", values());
   }

   public static final Lazy cachedSerializerDelegate() {
      return $cachedSerializer$delegate;
   }


   public static final class CompanionAlt {
      private KSerializer get$cachedSerializer() {
         return (KSerializer)HypixelRank.cachedSerializerDelegate().getValue();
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
