package zip.nebula.client.feature.autonucleus.crystal;

import java.util.Iterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.mining.core.AreaBounds;
import zip.nebula.client.feature.mining.powder.PowderTunnelScanner;

public enum CrystalHollowsRegion {
   JUNGLE("Jungle", new AreaBounds(202, 512, 202, 512), new BlockPos(474, 115, 474), new BlockPos(462, 118, 461)),
   MITHRIL_DEPOSITS("Mithril Deposits", new AreaBounds(512, 823, 202, 512), new BlockPos(552, 115, 475), new BlockPos(562, 117, 466)),
   GOBLIN_HOLDOUT("Goblin Holdout", new AreaBounds(202, 512, 512, 823), new BlockPos(473, 115, 552), new BlockPos(463, 119, 562)),
   PRECURSOR_REMNANTS("Precursor Remnants", new AreaBounds(512, 823, 512, 823), new BlockPos(555, 115, 554), new BlockPos(562, 118, 561));

   public static final CrystalHollowsRegion.CompanionHandler Companion = new CrystalHollowsRegion.CompanionHandler(null);
   public final String label;
   public final AreaBounds areaBounds;
   public final BlockPos blockPos;
   public final BlockPos blockPosPrimary;
   public static final double NUCLEUS_CENTRE = 513.0;
   public static final BlockPos BLOCK_POS = new BlockPos(513, 105, 526);
   public static final AreaBounds areaBoundsPrimary = new AreaBounds(462, 564, 461, 565);
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   public static final BlockPos getBLOCK_POS() {
      return BLOCK_POS;
   }

   public final AreaBounds getAreaBounds() {
      return this.areaBounds;
   }


   private CrystalHollowsRegion(String label2, AreaBounds areaBounds2, BlockPos blockPos2, BlockPos blockPosPrimary2) {
      this.label = label2;
      this.areaBounds = areaBounds2;
      this.blockPos = blockPos2;
      this.blockPosPrimary = blockPosPrimary2;
   }

   @Override
   public String toString() {
      return this.label;
   }

   public final String getLabel() {
      return this.label;
   }

   public static final AreaBounds getAreaBoundsPrimary() {
      return areaBoundsPrimary;
   }

   public final BlockPos getBlockPosPrimary() {
      return this.blockPosPrimary;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public static final class CompanionHandler {
      public final BlockPos getBlockPos() {
         return CrystalHollowsRegion.getBLOCK_POS();
      }

      public final CrystalHollowsRegion computeCrystalHollowsRegion(Vec3 vec) {
         Iterable entries = CrystalHollowsRegion.getEntries();
         Iterator it = entries.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               CrystalHollowsRegion crystalHollowsRegion = (CrystalHollowsRegion)item;
               if (!AreaBounds.containsDefault(crystalHollowsRegion.getAreaBounds(), vec, 0.0, 2, null)) {
                  continue;
               }

               obj = item;
               break;
            }

         return (CrystalHollowsRegion)obj;
      }

      public CompanionHandler() {
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public final boolean canHandleVec(Vec3 vec, double doubleVal) {
         if (!CrystalHollowsRegion.getAreaBoundsPrimary().contains(vec, -doubleVal)) {
            return false;
         } else {
            CrystalHollowsRegion crystalHollowsRegion = this.computeCrystalHollowsRegion(vec);
            if (crystalHollowsRegion == null) {
               return true;
            } else {
               CrystalHollowsRegion crystalHollowsRegion2 = crystalHollowsRegion;
               double value = Math.abs((double)crystalHollowsRegion2.getBlockPosPrimary().getX() + 0.5 - 513.0) + Math.abs((double)crystalHollowsRegion2.getBlockPosPrimary().getZ() + 0.5 - 513.0);
               return Math.abs(vec.x - 513.0) + Math.abs(vec.z - 513.0) < value - 1.5;
            }
         }
      }

      public static boolean matchesContext(CrystalHollowsRegion.CompanionHandler companionHandler, Vec3 vec, double doubleVal, int idx, Object obj) {
         if ((idx & 2) != 0) {
            doubleVal = 0.0;
         }

         return companionHandler.canHandleVec(vec, doubleVal);
      }
   }
}
