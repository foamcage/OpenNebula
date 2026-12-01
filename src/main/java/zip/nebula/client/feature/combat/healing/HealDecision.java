package zip.nebula.client.feature.combat.healing;
import java.util.Objects;
import zip.nebula.client.feature.slayer.core.HotbarHeal;
public final class HealDecision {
   public final HotbarHeal heal;
   public final String reason;

   public final HotbarHeal getHeal() {
      return this.heal;
   }

   public final String getReason() {
      return this.reason;
   }

   public HealDecision(HotbarHeal heal2, String reason2) {
      this.heal = heal2;
      this.reason = reason2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HealDecision)) {
         return false;
      } else {
         HealDecision healDecision = (HealDecision)other;
         return (Objects.equals(this.heal, healDecision.heal)) && (Objects.equals(this.reason, healDecision.reason));
      }
   }

   @Override
   public String toString() {
      return "HealDecision(heal=" + this.heal + ", reason=" + this.reason + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.heal == null ? 0 : this.heal.hashCode();
      return idx * 31 + this.reason.hashCode();
   }
}
