package zip.nebula.client.feature.economy.tracker;

import java.util.List;

public final class MuseumDonationEntry {
   public final String label;
   public final List items;
   public final long timestamp;
   public final int count;
   public final List itemsPrimary;

   public MuseumDonationEntry(String label2, List items2, long timestamp2, int count2, List itemsPrimary2) {
      this.label = label2;
      this.items = items2;
      this.timestamp = timestamp2;
      this.count = count2;
      this.itemsPrimary = itemsPrimary2;
   }

   public final String getLabel() {
      return this.label;
   }

   public final List getItems() {
      return this.items;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final int getCount() {
      return this.count;
   }

   public final List getItemsPrimary() {
      return this.itemsPrimary;
   }
}
