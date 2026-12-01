package zip.nebula.client.feature.economy.auction;

public final class AuctionListingSummary {
   public final String label;
   public final String labelPrimary;
   public final String labelSecondary;
   public final long timestamp;

   public AuctionListingSummary(String label2, String labelPrimary2, String labelSecondary2, long timestamp2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
      this.labelSecondary = labelSecondary2;
      this.timestamp = timestamp2;
   }

   public final String getLabel() {
      return this.label;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public final String getLabelSecondary() {
      return this.labelSecondary;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }


}
