package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
public final class MineshaftMobFact {
   public final int id;
   public final MineshaftMobType kind;
   public final ShaftPoint spot;
   public final boolean tracked;
   public final boolean killed;
   public final boolean hostile;
   public final boolean angered;
   public final double reach;
   public final boolean clearLine;
   public final Long shotTick;
   public final boolean confirmed;
   public final boolean enabled;
   public final String text;

   public MineshaftMobFact(
      int id2,
      MineshaftMobType kind2,
      ShaftPoint spot2,
      boolean tracked2,
      boolean killed2,
      boolean hostile2,
      boolean angered2,
      double reach2,
      boolean clearLine2,
      Long shotTick2,
      boolean confirmed2
   ) {
      super();
      this.id = id2;
      this.kind = kind2;
      this.spot = spot2;
      this.tracked = tracked2;
      this.killed = killed2;
      this.hostile = hostile2;
      this.angered = angered2;
      this.reach = reach2;
      this.clearLine = clearLine2;
      this.shotTick = shotTick2;
      this.confirmed = confirmed2;
      this.enabled = !this.killed;
      this.text = this.kind.getLabel() + " #" + this.id;
   }

   public final int getId() {
      return this.id;
   }

   public final MineshaftMobType getKind() {
      return this.kind;
   }

   public final ShaftPoint getSpot() {
      return this.spot;
   }

   public final boolean isTracked() {
      return this.tracked;
   }

   public final boolean isKilled() {
      return this.killed;
   }

   public final boolean isHostile() {
      return this.hostile;
   }

   public final boolean isAngered() {
      return this.angered;
   }

   public final double getReach() {
      return this.reach;
   }

   public final boolean isClearLine() {
      return this.clearLine;
   }

   public final Long getShotTick() {
      return this.shotTick;
   }

   public final boolean isConfirmed() {
      return this.confirmed;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final String getText() {
      return this.text;
   }

   @Override
   public String toString() {
      boolean confirmed2 = this.confirmed;
      Long shotTick2 = this.shotTick;
      boolean clearLine2 = this.clearLine;
      double reach2 = this.reach;
      boolean angered2 = this.angered;
      boolean hostile2 = this.hostile;
      boolean killed2 = this.killed;
      boolean tracked2 = this.tracked;
      ShaftPoint spot2 = this.spot;
      MineshaftMobType kind2 = this.kind;
      int id2 = this.id;
      return "MobFact(id="
         + id2
         + ", kind="
         + kind2
         + ", spot="
         + spot2
         + ", tracked="
         + tracked2
         + ", killed="
         + killed2
         + ", hostile="
         + hostile2
         + ", angered="
         + angered2
         + ", reach="
         + reach2
         + ", clearLine="
         + clearLine2
         + ", shotTick="
         + shotTick2
         + ", confirmed="
         + confirmed2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.id);
      idx = idx * 31 + this.kind.hashCode();
      idx = idx * 31 + this.spot.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.tracked);
      idx = idx * 31 + Boolean.hashCode(this.killed);
      idx = idx * 31 + Boolean.hashCode(this.hostile);
      idx = idx * 31 + Boolean.hashCode(this.angered);
      idx = idx * 31 + Double.hashCode(this.reach);
      idx = idx * 31 + Boolean.hashCode(this.clearLine);
      idx = idx * 31 + (this.shotTick == null ? 0 : this.shotTick.hashCode());
      return idx * 31 + Boolean.hashCode(this.confirmed);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MineshaftMobFact)) {
         return false;
      } else {
         MineshaftMobFact mineshaftMobFact = (MineshaftMobFact)other;
         if (this.id != mineshaftMobFact.id) {
            return false;
         } else if (this.kind != mineshaftMobFact.kind) {
            return false;
         } else if (!Objects.equals(this.spot, mineshaftMobFact.spot)) {
            return false;
         } else if (this.tracked != mineshaftMobFact.tracked) {
            return false;
         } else if (this.killed != mineshaftMobFact.killed) {
            return false;
         } else if (this.hostile != mineshaftMobFact.hostile) {
            return false;
         } else if (this.angered != mineshaftMobFact.angered) {
            return false;
         } else if (Double.compare(this.reach, mineshaftMobFact.reach) != 0) {
            return false;
         } else if (this.clearLine != mineshaftMobFact.clearLine) {
            return false;
         } else {
            return (Objects.equals(this.shotTick, mineshaftMobFact.shotTick)) && (this.confirmed == mineshaftMobFact.confirmed);
         }
      }
   }
}
