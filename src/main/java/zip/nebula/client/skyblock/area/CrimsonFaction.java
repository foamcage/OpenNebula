package zip.nebula.client.skyblock.area;

import java.util.Iterator;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.feature.combat.crimson.CrimsonFactionProgressStore;
public enum CrimsonFaction {
   BARBARIAN("Barbarian", new BlockPos(-583, 99, -688), new AABB(-585.0, 101.0, -691.0, -583.0, 104.0, -685.0)),
   MAGE("Mage", new BlockPos(-121, 91, -755), new AABB(-120.0, 93.0, -758.0, -118.0, 96.0, -752.0));

   public static final CrimsonFaction.CompanionHandler Companion = new CrimsonFaction.CompanionHandler(null);
   public final String label;
   public final BlockPos blockPos;
   public final AABB bounds;
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   private CrimsonFaction(String label2, BlockPos blockPos2, AABB bounds2) {
      this.label = label2;
      this.blockPos = blockPos2;
      this.bounds = bounds2;
   }

   public final String getLabel() {
      return this.label;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final AABB getBounds() {
      return this.bounds;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }


   public static final class CompanionHandler {
      public CompanionHandler() {
      }

      public final CrimsonFaction saveData(String str) {
         Iterable entries = CrimsonFaction.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               CrimsonFaction crimsonFaction = (CrimsonFaction)item;
               if (!Objects.equals(crimsonFaction.getLabel(), str)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (CrimsonFaction)obj;
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
