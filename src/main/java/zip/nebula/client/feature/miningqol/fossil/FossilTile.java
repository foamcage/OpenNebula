package zip.nebula.client.feature.miningqol.fossil;

public final class FossilTile {
   public final int x;
   public final int y;

   public final int getFossilTile() {
      return this.x + this.y * 9;
   }



   public FossilTile(int idx) {
      this(idx % 9, idx / 9);
   }

   public FossilTile(int x2, int y2) {
      this.x = x2;
      this.y = y2;
   }

   static {
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FossilTile)) {
         return false;
      } else {
         FossilTile fossilTile = (FossilTile)other;
         return !(this.x != fossilTile.x) && (this.y == fossilTile.y);
      }
   }

   @Override
   public String toString() {
      return "FossilTile(x=" + this.x + ", y=" + this.y + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.x);
      return idx * 31 + Integer.hashCode(this.y);
   }


   public final int getY() {
      return this.y;
   }

   public final int getX() {
      return this.x;
   }
}
