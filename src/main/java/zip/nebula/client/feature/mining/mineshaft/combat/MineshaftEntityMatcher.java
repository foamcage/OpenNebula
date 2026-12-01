package zip.nebula.client.feature.mining.mineshaft.combat;



import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
public final class MineshaftEntityMatcher {
   public final int count;
   public MineshaftMobType bowman;
   public ShaftPoint entry;
   public boolean enabled;
   public boolean secondaryEnabled;
   public boolean altEnabled;
   public boolean fallbackEnabled;
   public Long timestamp;
   public double amount;
   public boolean extraEnabled;
   public boolean auxEnabled;

   public final boolean isSecondaryEnabled() {
      return this.secondaryEnabled;
   }

   public final void setAuxEnabled(boolean auxEnabled2) {
      this.auxEnabled = auxEnabled2;
   }

   public final Long getTimestamp() {
      return this.timestamp;
   }

   public final void setFallbackEnabled(boolean fallbackEnabled2) {
      this.fallbackEnabled = fallbackEnabled2;
   }

   public final MineshaftMobType getBowman() {
      return this.bowman;
   }

   public final void setExtraEnabled(boolean extraEnabled2) {
      this.extraEnabled = extraEnabled2;
   }

   public final void setSecondaryEnabled(boolean secondaryEnabled2) {
      this.secondaryEnabled = secondaryEnabled2;
   }

   public final void setEntry(ShaftPoint entry2) {
      this.entry = entry2;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final void setAmount(double amount2) {
      this.amount = amount2;
   }

   public final boolean isAuxEnabled() {
      return this.auxEnabled;
   }

   public final void setAltEnabled(boolean altEnabled2) {
      this.altEnabled = altEnabled2;
   }

   public final double getAmount() {
      return this.amount;
   }

   public final void setEnabled(boolean enabled2) {
      this.enabled = enabled2;
   }

   public final String getBowmanAlt() {
      return this.bowman.getLabel() + " #" + this.count;
   }

   public MineshaftEntityMatcher(int count2, MineshaftMobType bowman2, ShaftPoint entry2) {
      this.count = count2;
      this.bowman = bowman2;
      this.entry = entry2;
      this.enabled = true;
      this.amount = Double.MAX_VALUE;
   }

   public final int getCount() {
      return this.count;
   }

   public final MineshaftMobFact getCountAlt() {
      return new MineshaftMobFact(
         this.count,
         this.bowman,
         this.entry,
         this.enabled,
         this.secondaryEnabled,
         this.altEnabled,
         this.fallbackEnabled,
         this.amount,
         this.extraEnabled,
         this.timestamp,
         this.auxEnabled
      );
   }

   public final void setBowman(MineshaftMobType bowman2) {
      this.bowman = bowman2;
   }

   public final void setTimestamp(Long timestamp2) {
      this.timestamp = timestamp2;
   }
}
