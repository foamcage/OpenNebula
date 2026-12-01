package zip.nebula.client.feature.economy.auction;

import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class AuctionSettings {
   public final double maxPrice;
   public final long overpay;
   public final String auctionId;
   public final Function1 callback;
   public final Function1 failCallback;

   public final String getAuctionId() {
      return this.auctionId;
   }

   public final Function1 getCallback() {
      return this.callback;
   }

   public final double getMaxPrice() {
      return this.maxPrice;
   }

   public final Function1 getFailCallback() {
      return this.failCallback;
   }

   public final long getOverpay() {
      return this.overpay;
   }

   public AuctionSettings(double maxPrice2, long overpay2, String auctionId2, Function1 callback2, Function1 failCallback2) {
      this.maxPrice = maxPrice2;
      this.overpay = overpay2;
      this.auctionId = auctionId2;
      this.callback = callback2;
      this.failCallback = failCallback2;
   }

   public AuctionSettings(double doubleVal, long longVal, String str, Function1 callback2, Function1 callback3, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         str = null;
      }

      if ((idx & 8) != 0) {
         callback2 = null;
      }

      if ((idx & 16) != 0) {
         callback3 = null;
      }

      this(doubleVal, longVal, str, callback2, callback3);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AuctionSettings)) {
         return false;
      } else {
         AuctionSettings auctionSettings = (AuctionSettings)other;
         if (Double.compare(this.maxPrice, auctionSettings.maxPrice) != 0) {
            return false;
         } else if (this.overpay != auctionSettings.overpay) {
            return false;
         } else if (!Objects.equals(this.auctionId, auctionSettings.auctionId)) {
            return false;
         } else {
            return (Objects.equals(this.callback, auctionSettings.callback)) && (Objects.equals(this.failCallback, auctionSettings.failCallback));
         }
      }
   }

   @Override
   public String toString() {
      Function1 failCallback2 = this.failCallback;
      Function1 callback2 = this.callback;
      String auctionId2 = this.auctionId;
      long overpay2 = this.overpay;
      double maxPrice2 = this.maxPrice;
      return "AuctionSettings(maxPrice=" + maxPrice2 + ", overpay=" + overpay2 + ", auctionId=" + auctionId2 + ", callback=" + callback2 + ", failCallback=" + failCallback2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Double.hashCode(this.maxPrice);
      idx = idx * 31 + Long.hashCode(this.overpay);
      idx = idx * 31 + (this.auctionId == null ? 0 : this.auctionId.hashCode());
      idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
      return idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
   }

   public AuctionSettings(double doubleVal, long longVal, String str) {
      this(doubleVal, longVal, str, (kotlin.jvm.functions.Function1) null, (kotlin.jvm.functions.Function1) null, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public AuctionSettings(double doubleVal, long longVal, kotlin.jvm.functions.Function1 callback2, kotlin.jvm.functions.Function1 callback3) {
      this(doubleVal, longVal, (String) null, callback2, callback3, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
