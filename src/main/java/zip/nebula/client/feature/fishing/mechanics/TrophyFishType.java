package zip.nebula.client.feature.fishing.mechanics;

import java.util.Iterator;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
import zip.nebula.client.feature.combat.core.TrophyFishingSpot;
import zip.nebula.client.feature.combat.crimson.VolcanoStateTracker;
public enum TrophyFishType {
   BLOBFISH("Blobfish", TrophyFishType.DataHolder.INSTANCE.getContext(), 0, null, 12, null),
   FLYFISH("Flyfish", TrophyFishType.DataHolder.INSTANCE.getContextPrimary(), 0, null, 12, null),
   GOLDEN_FISH("Golden Fish", null, 0, null, 12, null),
   GUSHER("Gusher", TrophyFishType.DataHolder.INSTANCE.getContext(), 0, null, 12, null),
   LAVAHORSE("Lavahorse", TrophyFishType.DataHolder.INSTANCE.getContext(), 0, null, 12, null),
   MANA_RAY("Mana Ray", TrophyFishType.DataHolder.INSTANCE.getContext(), 0, null, 12, null),
   MOLDFIN("Moldfin", TrophyFishType.DataHolder.INSTANCE.getContextFallback(), 0, null, 12, null),
   SKELETON_FISH("Skeleton Fish", TrophyFishType.DataHolder.INSTANCE.getContext(), 0, null, 12, null),
   SLUGFISH("Slugfish", TrophyFishType.DataHolder.INSTANCE.getContext(), 20, null, 8, null),
   SOUL_FISH("Soul Fish", TrophyFishType.DataHolder.INSTANCE.getContextExtra(), 0, "Stronghold", 4, null),
   STEAMING_HOT_FLOUNDER("Steaming-Hot Flounder", TrophyFishType.DataHolder.INSTANCE.getContextPrimary(), 0, null, 12, null),
   SULPHUR_SKITTER("Sulphur Skitter", TrophyFishType.DataHolder.INSTANCE.getContextSecondary(), 0, null, 12, null),
   VOLCANIC_STONEFISH("Volcanic Stonefish", TrophyFishType.DataHolder.INSTANCE.getContext(), 0, null, 12, null);

   public static final TrophyFishType.CompanionHandler Companion = new TrophyFishType.CompanionHandler(null);
   public final String label;
   public final TrophyFishingSpot context;
   public final int count;
   public final String labelPrimary;
   public final boolean enabled;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private TrophyFishType(String label2, TrophyFishingSpot context2, int count2, String labelPrimary2) {
      this.label = label2;
      this.context = context2;
      this.count = count2;
      this.labelPrimary = labelPrimary2;
      this.enabled = Objects.equals(this.context, TrophyFishType.DataHolder.INSTANCE.getContextPrimary())
         || Objects.equals(this.context, TrophyFishType.DataHolder.INSTANCE.getContextSecondary());
   }

   TrophyFishType(String str, TrophyFishingSpot trophyFishingSpot, int idx, String str2, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 4) != 0) {
         idx = 0;
      }

      if ((index & 8) != 0) {
         str2 = null;
      }

      this(str, trophyFishingSpot, idx, str2);
   }

   public final String getLabel() {
      return this.label;
   }

   public final TrophyFishingSpot getContext() {
      return this.context;
   }

   public final int getCount() {
      return this.count;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   public static final class DataHolder {
      public static final TrophyFishType.DataHolder INSTANCE = new TrophyFishType.DataHolder();
      public static final TrophyFishingSpot context = new TrophyFishingSpot(new BlockPos(-465, 97, -741), new BlockPos(-461, 97, -746));
      public static final TrophyFishingSpot contextPrimary = new TrophyFishingSpot(VolcanoStateTracker.INSTANCE.getANCHOR_POS(), new BlockPos(-377, 117, -767));
      public static final TrophyFishingSpot contextSecondary = new TrophyFishingSpot(
         new BlockPos(-372, 117, -777), new BlockPos(-377, 117, -772), contextPrimary.getTargetPos()
      );
      public static final TrophyFishingSpot contextFallback = new TrophyFishingSpot(new BlockPos(-245, 73, -727), new BlockPos(-248, 72, -738));
      public static final TrophyFishingSpot contextExtra = new TrophyFishingSpot(new BlockPos(-319, 112, -477), new BlockPos(-313, 112, -477));

      public final TrophyFishingSpot getContext() {
         return context;
      }

      public final TrophyFishingSpot getContextPrimary() {
         return contextPrimary;
      }

      public final TrophyFishingSpot getContextSecondary() {
         return contextSecondary;
      }

      public final TrophyFishingSpot getContextFallback() {
         return contextFallback;
      }

      public final TrophyFishingSpot getContextExtra() {
         return contextExtra;
      }
   }

   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final TrophyFishType saveData(String str) {
         Iterable entries = TrophyFishType.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               TrophyFishType trophyFishType = (TrophyFishType)item;
               if (!Objects.equals(trophyFishType.getLabel(), str)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (TrophyFishType)obj;
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
