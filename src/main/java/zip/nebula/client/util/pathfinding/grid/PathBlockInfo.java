package zip.nebula.client.util.pathfinding.grid;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.mining.block.MiningBlockShapeParser;
import zip.nebula.client.util.math.BoundingBoxD;
public final class PathBlockInfo {
   public final List collisionBoxes;
   public final List outlineBoxes;
   public final String blockId;
   public final boolean solid;
   public final boolean passable;
   public final boolean climbable;
   public final boolean liquid;
   public final double minY;
   public final double maxY;
   public BoundingBoxD cachedCategory;

   public PathBlockInfo(List collisionBoxes2, List outlineBoxes2, String blockId2, boolean solid2, boolean passable2) {
      this.collisionBoxes = collisionBoxes2;
      this.outlineBoxes = outlineBoxes2;
      this.blockId = blockId2;
      this.solid = solid2;
      this.passable = passable2;
      this.climbable = this.outlineBoxes.isEmpty();
      this.liquid = this.collisionBoxes.size() == 1 && Objects.equals(this.collisionBoxes.get(0), MiningBlockShapeParser.INSTANCE.getFULL_CUBE_BOX());
      Iterable outlineBoxes3 = this.outlineBoxes;
      Iterator it = outlineBoxes3.iterator();
      Double value;
      if (!it.hasNext()) {
         value = null;
      } else {
         BoundingBoxD boundingBoxD = (BoundingBoxD)it.next();
         double maxY2 = boundingBoxD.getMaxY();

         while (it.hasNext()) {
            BoundingBoxD boundingBoxD2 = (BoundingBoxD)it.next();
            double maxY3 = boundingBoxD2.getMaxY();
            maxY2 = Math.max(maxY2, maxY3);
         }

         value = maxY2;
      }

      this.minY = value != null ? value : 0.0;
      outlineBoxes3 = this.outlineBoxes;
      it = outlineBoxes3.iterator();
      if (!it.hasNext()) {
         value = null;
      } else {
         BoundingBoxD boundingBoxD3 = (BoundingBoxD)it.next();
         double minY2 = boundingBoxD3.getMinY();

         while (it.hasNext()) {
            BoundingBoxD boundingBoxD4 = (BoundingBoxD)it.next();
            double minY3 = boundingBoxD4.getMinY();
            minY2 = Math.min(minY2, minY3);
         }

         value = minY2;
      }

      this.maxY = value != null ? value : 1.0;
      PathBlockInfo pathBlockInfo = this;
      BoundingBoxD boundingBoxD5;
      if (this.collisionBoxes.isEmpty()) {
         boundingBoxD5 = null;
      } else {
         Iterable collisionBoxes3 = this.collisionBoxes;
         Iterator it2 = collisionBoxes3.iterator();
         if (!it2.hasNext()) {
            throw new NoSuchElementException();
         }

         BoundingBoxD boundingBoxD6 = (BoundingBoxD)it2.next();
         double minX = boundingBoxD6.getMinX();

         while (it2.hasNext()) {
            BoundingBoxD boundingBoxD7 = (BoundingBoxD)it2.next();
            double minX2 = boundingBoxD7.getMinX();
            minX = Math.min(minX, minX2);
         }

         collisionBoxes3 = this.collisionBoxes;
         Iterator it3 = collisionBoxes3.iterator();
         if (!it3.hasNext()) {
            throw new NoSuchElementException();
         }

         BoundingBoxD boundingBoxD8 = (BoundingBoxD)it3.next();
         minX = boundingBoxD8.getMinY();

         while (it3.hasNext()) {
            BoundingBoxD boundingBoxD9 = (BoundingBoxD)it3.next();
            double minY4 = boundingBoxD9.getMinY();
            minX = Math.min(minX, minY4);
         }

         collisionBoxes3 = this.collisionBoxes;
         Iterator it4 = collisionBoxes3.iterator();
         if (!it4.hasNext()) {
            throw new NoSuchElementException();
         }

         BoundingBoxD boundingBoxD10 = (BoundingBoxD)it4.next();
         minX = boundingBoxD10.getMinZ();

         while (it4.hasNext()) {
            BoundingBoxD boundingBoxD11 = (BoundingBoxD)it4.next();
            double minZ = boundingBoxD11.getMinZ();
            minX = Math.min(minX, minZ);
         }

         collisionBoxes3 = this.collisionBoxes;
         Iterator it5 = collisionBoxes3.iterator();
         if (!it5.hasNext()) {
            throw new NoSuchElementException();
         }

         BoundingBoxD boundingBoxD12 = (BoundingBoxD)it5.next();
         minX = boundingBoxD12.getMaxX();

         while (it5.hasNext()) {
            BoundingBoxD boundingBoxD13 = (BoundingBoxD)it5.next();
            double maxX = boundingBoxD13.getMaxX();
            minX = Math.max(minX, maxX);
         }

         collisionBoxes3 = this.collisionBoxes;
         Iterator it6 = collisionBoxes3.iterator();
         if (!it6.hasNext()) {
            throw new NoSuchElementException();
         }

         BoundingBoxD boundingBoxD14 = (BoundingBoxD)it6.next();
         minX = boundingBoxD14.getMaxY();

         while (it6.hasNext()) {
            BoundingBoxD boundingBoxD15 = (BoundingBoxD)it6.next();
            double maxY4 = boundingBoxD15.getMaxY();
            minX = Math.max(minX, maxY4);
         }

         collisionBoxes3 = this.collisionBoxes;
         Iterator it7 = collisionBoxes3.iterator();
         if (!it7.hasNext()) {
            throw new NoSuchElementException();
         }

         BoundingBoxD boundingBoxD16 = (BoundingBoxD)it7.next();
         minX = boundingBoxD16.getMaxZ();

         while (it7.hasNext()) {
            BoundingBoxD boundingBoxD17 = (BoundingBoxD)it7.next();
            double maxZ = boundingBoxD17.getMaxZ();
            minX = Math.max(minX, maxZ);
         }

         pathBlockInfo = this;
         boundingBoxD5 = new BoundingBoxD(minX, minX, minX, minX, minX, minX);
      }

      pathBlockInfo.cachedCategory = boundingBoxD5;
   }

   public PathBlockInfo(List list, List list2, String str, boolean flag, boolean flag2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         str = null;
      }

      if ((idx & 8) != 0) {
         flag = false;
      }

      if ((idx & 16) != 0) {
         flag2 = false;
      }

      this(list, list2, str, flag, flag2);
   }

   public final List getOutlineBoxes() {
      return this.outlineBoxes;
   }

   public final String getBlockId() {
      return this.blockId;
   }

   public final boolean isSolid() {
      return this.solid;
   }

   public final boolean isClimbable() {
      return this.climbable;
   }

   public final boolean isLiquid() {
      return this.liquid;
   }

   public final double getMinY() {
      return this.minY;
   }

   public final double getMaxY() {
      return this.maxY;
   }

   public PathBlockInfo(java.util.List list, java.util.List list2, boolean flag) {
      this(list, list2, (String) null, false, flag, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public PathBlockInfo(java.util.List list, java.util.List list2) {
      this(list, list2, (String) null, false, false, 28, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public PathBlockInfo(java.util.List list, java.util.List list2, String str, boolean flag) {
      this(list, list2, str, flag, false, 16, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public PathBlockInfo(java.util.List list, java.util.List list2, String str) {
      this(list, list2, str, false, false, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
