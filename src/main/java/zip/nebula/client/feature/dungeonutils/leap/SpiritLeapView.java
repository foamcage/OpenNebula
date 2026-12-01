package zip.nebula.client.feature.dungeonutils.leap;

import java.util.List;
import java.util.Objects;
public final class SpiritLeapView {
   public final List cards;
   public final int hovered;
   public final String pendingName;
   public final float scale;
   public static final int COMPOSE_STABILITY = 8;

   public final String getPendingName() {
      return this.pendingName;
   }

   public final float getScale() {
      return this.scale;
   }

   public final int getHovered() {
      return this.hovered;
   }

   public final List getCards() {
      return this.cards;
   }

   public SpiritLeapView(List cards2, int hovered2, String pendingName2, float scale2) {
      this.cards = cards2;
      this.hovered = hovered2;
      this.pendingName = pendingName2;
      this.scale = scale2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SpiritLeapView)) {
         return false;
      } else {
         SpiritLeapView spiritLeapView = (SpiritLeapView)other;
         if (!Objects.equals(this.cards, spiritLeapView.cards)) {
            return false;
         } else if (this.hovered != spiritLeapView.hovered) {
            return false;
         } else {
            return (Objects.equals(this.pendingName, spiritLeapView.pendingName)) && (Float.compare(this.scale, spiritLeapView.scale) == 0);
         }
      }
   }

   @Override
   public String toString() {
      float scale2 = this.scale;
      String pendingName2 = this.pendingName;
      int hovered2 = this.hovered;
      List cards2 = this.cards;
      return "SpiritLeapView(cards=" + cards2 + ", hovered=" + hovered2 + ", pendingName=" + pendingName2 + ", scale=" + scale2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.cards.hashCode();
      idx = idx * 31 + Integer.hashCode(this.hovered);
      idx = idx * 31 + (this.pendingName == null ? 0 : this.pendingName.hashCode());
      return idx * 31 + Float.hashCode(this.scale);
   }
}
