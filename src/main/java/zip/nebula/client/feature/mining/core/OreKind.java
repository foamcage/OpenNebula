package zip.nebula.client.feature.mining.core;

public final class OreKind {
   public final int family;
   public final double worth;
   public final boolean leavesBedrock;

   public final int getFamily() {
      return this.family;
   }

   public final double getWorth() {
      return this.worth;
   }

   public final boolean isLeavesBedrock() {
      return this.leavesBedrock;
   }

   public OreKind(int family2, double worth2, boolean leavesBedrock2) {
      this.family = family2;
      this.worth = worth2;
      this.leavesBedrock = leavesBedrock2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof OreKind)) {
         return false;
      } else {
         OreKind oreKind = (OreKind)other;
         if (this.family != oreKind.family) {
            return false;
         } else {
            return !(Double.compare(this.worth, oreKind.worth) != 0) && (this.leavesBedrock == oreKind.leavesBedrock);
         }
      }
   }

   @Override
   public String toString() {
      boolean leavesBedrock2 = this.leavesBedrock;
      double worth2 = this.worth;
      int family2 = this.family;
      return "OreKind(family=" + family2 + ", worth=" + worth2 + ", leavesBedrock=" + leavesBedrock2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.family);
      idx = idx * 31 + Double.hashCode(this.worth);
      return idx * 31 + Boolean.hashCode(this.leavesBedrock);
   }
}
