package zip.nebula.client.feature.economy;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.feature.economy.auction.AuctionListingSummary;
import zip.nebula.client.feature.economy.tracker.MuseumProgressSnapshot;
public final class MuseumAuctionCatalog {
   public static final MuseumAuctionCatalog INSTANCE = new MuseumAuctionCatalog();
   public static boolean ENABLED;

   public final boolean isENABLED() {
      return ENABLED;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf94220} ({@code Java_zip_nebula_client_IIllllIlIIIlllIllllIIlIIlIIIIllllIIlllllIlIIIlIllIlllIIIIlIIllII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIllllIlIIIlllIllllIIlIIlIIIIllllIIlllllIlIIIlIllIlllIIIIlIIllII}
    * @jniSymbol {@code IlIlIIlllIIlIIIlIllllIIIlllIlIIIlIlIlIIIlIIllIlIllIlllIllIIIlllI}
    */
   public final native void executeNativeItemSet(Set set, long longVal, long longVal2, long longVal3, Function1 callback);

   public final MuseumAuctionCatalog.SkyblockItem computeSkyblockItem(AuctionListingSummary auctionListingSummary) {
      return new MuseumAuctionCatalog.SkyblockItem(auctionListingSummary.getLabel(), auctionListingSummary.getLabelPrimary(), auctionListingSummary.getLabelSecondary(), auctionListingSummary.getTimestamp());
   }

   private static final Unit onFunction(Function1 callback, byte byteVal, byte[] byteVals) {
      ENABLED = false;
      Function1 callback2 = callback;
      MuseumProgressSnapshot museumProgressSnapshot;
      if (byteVal == 0) {

         Object obj;
         try {
            obj = KotlinResultUtils.of(MuseumProgressSnapshot.COMPANION.computeMuseumProgressSnapshot(byteVals));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         callback2 = callback;
         museumProgressSnapshot = (MuseumProgressSnapshot)(KotlinResultUtils.isFailure(obj) ? null : obj);
      } else {
         museumProgressSnapshot = null;
      }

      callback2.invoke(museumProgressSnapshot);
      return Unit.INSTANCE;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf94220}
    * JNI Export: {@code Java_zip_nebula_client_IIllllIlIIIlllIllllIIlIIlIIIIllllIIlllllIlIIIlIllIlllIIIIlIIllII__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIllllIlIIIlllIllllIIlIIlIIIIllllIIlllllIlIIIlIllIlllIIIIlIIllII}
    */
   private static native void $obliqa();

   public static final class SkyblockItem {
      public final String id;
      public final String name;
      public final String tier;
      public Long price;
      public static final int COUNT = 8;

      public final String getName() {
         return this.name;
      }

      public final String getTier() {
         return this.tier;
      }

      public SkyblockItem(String id2, String name2, String tier2, Long price2) {
         this.id = id2;
         this.name = name2;
         this.tier = tier2;
         this.price = price2;
      }

      public SkyblockItem(String str, String str2, String str3, Long longVal, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 4) != 0) {
            str3 = null;
         }

         if ((idx & 8) != 0) {
            longVal = null;
         }

         this(str, str2, str3, longVal);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MuseumAuctionCatalog.SkyblockItem)) {
            return false;
         } else {
            MuseumAuctionCatalog.SkyblockItem skyblockItem = (MuseumAuctionCatalog.SkyblockItem)other;
            if (!Objects.equals(this.id, skyblockItem.id)) {
               return false;
            } else if (!Objects.equals(this.name, skyblockItem.name)) {
               return false;
            } else {
               return (Objects.equals(this.tier, skyblockItem.tier)) && (Objects.equals(this.price, skyblockItem.price));
            }
         }
      }

      @Override
      public String toString() {
         Long price2 = this.price;
         String tier2 = this.tier;
         String name2 = this.name;
         String id2 = this.id;
         return "SkyblockItem(id=" + id2 + ", name=" + name2 + ", tier=" + tier2 + ", price=" + price2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.id.hashCode();
         idx = idx * 31 + this.name.hashCode();
         idx = idx * 31 + (this.tier == null ? 0 : this.tier.hashCode());
         return idx * 31 + (this.price == null ? 0 : this.price.hashCode());
      }

      public final String getId() {
         return this.id;
      }

      public final Long getPrice() {
         return this.price;
      }
   
      public SkyblockItem(String str, String str2) {
         this(str, str2, (String) null, (Long) null, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
