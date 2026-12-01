package zip.nebula.client.feature.rift.crux;

import java.util.Iterator;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
public enum CruxAccessoryTier {
   TALISMAN(1, "Crux Talisman", RiftCruxMobType.SHY, 8),
   RING(2, "Crux Ring", RiftCruxMobType.SHADOW, 16),
   ARTIFACT(3, "Crux Artifact", RiftCruxMobType.VOLT, 16),
   RELIC(4, "Crux Relic", RiftCruxMobType.SCRIBE, 16),
   HEIRLOOM(5, "Crux Heirloom", RiftCruxMobType.FROZILLE, 24),
   CHRONOMICON(6, "Crux Chronomicon", RiftCruxMobType.SPLATTER, 32),
   STARSTONE(7, "Celestial Starstone", RiftCruxMobType.PUFF, 128);

   public static final CruxAccessoryTier.CompanionHandler Companion = new CruxAccessoryTier.CompanionHandler(null);
   public final int count;
   public final String label;
   public final RiftCruxMobType riftCruxMobType;
   public final int countPrimary;
   public final String labelPrimary;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private CruxAccessoryTier(int count2, String label2, RiftCruxMobType riftCruxMobType2, int countPrimary2) {
      this.count = count2;
      this.label = label2;
      this.riftCruxMobType = riftCruxMobType2;
      this.countPrimary = countPrimary2;
      this.labelPrimary = "CRUX_TALISMAN_" + this.count;
   }

   public final int getCount() {
      return this.count;
   }

   public final String getLabel() {
      return this.label;
   }

   public final RiftCruxMobType getRiftCruxMobType() {
      return this.riftCruxMobType;
   }

   public final int getCountPrimary() {
      return this.countPrimary;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public final CruxAccessoryTier getCruxAccessoryTier() {
      return (CruxAccessoryTier)CollectionsKt.getOrNull(getEntries(), this.ordinal() + 1);
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final CruxAccessoryTier computeCruxAccessoryTier(String str) {
         Iterable entries = CruxAccessoryTier.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               CruxAccessoryTier cruxAccessoryTier = (CruxAccessoryTier)item;
               if (!Objects.equals(cruxAccessoryTier.getLabelPrimary(), str)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (CruxAccessoryTier)obj;
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
