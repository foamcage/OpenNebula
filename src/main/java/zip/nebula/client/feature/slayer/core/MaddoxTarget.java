package zip.nebula.client.feature.slayer.core;


public final class MaddoxTarget {
   public final SlayerBossType slayerType;
   public final int tier;

   public final SlayerBossType getSlayerType() {
      return this.slayerType;
   }

   public final int getTier() {
      return this.tier;
   }

   public MaddoxTarget(SlayerBossType slayerType2, int tier2) {
      this.slayerType = slayerType2;
      this.tier = tier2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MaddoxTarget)) {
         return false;
      } else {
         MaddoxTarget maddoxTarget = (MaddoxTarget)other;
         return !(this.slayerType != maddoxTarget.slayerType) && (this.tier == maddoxTarget.tier);
      }
   }

   @Override
   public String toString() {
      return "MaddoxTarget(slayerType=" + this.slayerType + ", tier=" + this.tier + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.slayerType.hashCode();
      return idx * 31 + Integer.hashCode(this.tier);
   }
}
