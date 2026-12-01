package zip.nebula.client.feature.miningqol.fossil;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
public final class FossilShape {
   public final List tiles;

   public FossilShape(List tiles2) {
      this.tiles = tiles2;
   }

   public final List getTiles() {
      return this.tiles;
   }

   public final int getFossilShape() {
      Iterator it = this.tiles.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         FossilTile fossilTile = (FossilTile)it.next();
         int idx = 0;
         int x = fossilTile.getX();

         while (it.hasNext()) {
            FossilTile fossilTile2 = (FossilTile)it.next();
            idx = fossilTile2.getX();
            if (x < idx) {
               x = idx;
            }
         }

         Iterable tiles2 = this.tiles;
         it = tiles2.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            fossilTile = (FossilTile)it.next();
            int index = 0;
            int x2 = fossilTile.getX();

            while (it.hasNext()) {
               FossilTile fossilTile3 = (FossilTile)it.next();
               index = fossilTile3.getX();
               if (x2 > index) {
                  x2 = index;
               }
            }

            return x - x2;
         }
      }
   }

   public final int getFossilShapeNow() {
      Iterator it = this.tiles.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         FossilTile fossilTile = (FossilTile)it.next();
         int idx = 0;
         int y = fossilTile.getY();

         while (it.hasNext()) {
            FossilTile fossilTile2 = (FossilTile)it.next();
            idx = fossilTile2.getY();
            if (y < idx) {
               y = idx;
            }
         }

         Iterable tiles2 = this.tiles;
         it = tiles2.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            fossilTile = (FossilTile)it.next();
            int index = 0;
            int y2 = fossilTile.getY();

            while (it.hasNext()) {
               FossilTile fossilTile3 = (FossilTile)it.next();
               index = fossilTile3.getY();
               if (y2 > index) {
                  y2 = index;
               }
            }

            return y - y2;
         }
      }
   }

   public final FossilShape resolveFossilShape(int idx, int index) {
      Iterable tiles2 = this.tiles;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(tiles2, 10));

      for (Object item : tiles2) {
         FossilTile fossilTile = (FossilTile)item;
         list.add(new FossilTile(fossilTile.getX() + idx, fossilTile.getY() + index));
      }

      List list2 = (List)list;
      return new FossilShape(list2);
   }

   public final FossilShape resolveFossilShape(int idx) {
      int fossilShape = this.getFossilShape();
      int fossilShapeNow = this.getFossilShapeNow();

      return switch (idx) {
         case 90 -> {
            Iterable tiles2 = this.tiles;
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(tiles2, 10));

            for (Object item : tiles2) {
               FossilTile fossilTile = (FossilTile)item;
               list.add(new FossilTile(fossilTile.getY(), fossilShape - fossilTile.getX()));
            }

            List list2 = (List)list;
            yield new FossilShape(list2);
         }
         case 180 -> {
            Iterable tiles3 = this.tiles;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(tiles3, 10));

            for (Object item2 : tiles3) {
               FossilTile fossilTile2 = (FossilTile)item2;
               list3.add(new FossilTile(fossilShape - fossilTile2.getX(), fossilShapeNow - fossilTile2.getY()));
            }

            List list4 = (List)list3;
            yield new FossilShape(list4);
         }
         case 270 -> {
            Iterable tiles4 = this.tiles;
            Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(tiles4, 10));

            for (Object item3 : tiles4) {
               FossilTile fossilTile3 = (FossilTile)item3;
               list5.add(new FossilTile(fossilShapeNow - fossilTile3.getY(), fossilTile3.getX()));
            }

            List list6 = (List)list5;
            yield new FossilShape(list6);
         }
         default -> this;
      };
   }

   public final FossilShape getFossilShapeSafe() {
      int fossilShapeNow = this.getFossilShapeNow();
      Iterable tiles2 = this.tiles;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(tiles2, 10));

      for (Object item : tiles2) {
         FossilTile fossilTile = (FossilTile)item;
         list.add(new FossilTile(fossilTile.getX(), fossilShapeNow - fossilTile.getY()));
      }

      List list2 = (List)list;
      return new FossilShape(list2);
   }

   @Override
   public String toString() {
      return "FossilShape(tiles=" + this.tiles + ")";
   }

   @Override
   public int hashCode() {
      return this.tiles.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FossilShape)) {
         return false;
      } else {
         FossilShape fossilShape = (FossilShape)other;
         return Objects.equals(this.tiles, fossilShape.tiles);
      }
   }
}
