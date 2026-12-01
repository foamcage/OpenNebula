package zip.nebula.client.feature.visuals.hud;

public final class ChatBoundsMetrics {
   public final float ratio;
   public final float ratioPrimary;
   public final float ratioSecondary;
   public final float ratioFallback;
   public final float ratioExtra;

   public final float getRatioFallback() {
      return this.ratioFallback;
   }

   public final float getRatioPrimary() {
      return this.ratioPrimary;
   }

   public final float getRatioSecondary() {
      return this.ratioSecondary;
   }

   public final float getRatio() {
      return this.ratio;
   }

   public ChatBoundsMetrics(float ratio2, float ratioPrimary2, float ratioSecondary2, float ratioFallback2, float ratioExtra2) {
      this.ratio = ratio2;
      this.ratioPrimary = ratioPrimary2;
      this.ratioSecondary = ratioSecondary2;
      this.ratioFallback = ratioFallback2;
      this.ratioExtra = ratioExtra2;
   }

   public final float getRatioExtra() {
      return this.ratioExtra;
   }
}
