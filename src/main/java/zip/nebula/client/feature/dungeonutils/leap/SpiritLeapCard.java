package zip.nebula.client.feature.dungeonutils.leap;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import net.minecraft.world.entity.player.PlayerSkin;
public final class SpiritLeapCard {
   public final String name;
   public final String className;
   public final int color;
   public final PlayerSkin skin;
   public final boolean dead;
   public final boolean available;
   public final boolean doorOpener;
   public final String key;

   public SpiritLeapCard(String name2, String className2, int color2, PlayerSkin skin2, boolean dead2, boolean available2, boolean doorOpener2, String key2) {
      this.name = name2;
      this.className = className2;
      this.color = color2;
      this.skin = skin2;
      this.dead = dead2;
      this.available = available2;
      this.doorOpener = doorOpener2;
      this.key = key2;
   }

   public final String getName() {
      return this.name;
   }

   public final String getClassName() {
      return this.className;
   }

   public final int getColor() {
      return this.color;
   }

   public final PlayerSkin getSkin() {
      return this.skin;
   }

   public final boolean isDead() {
      return this.dead;
   }

   public final boolean isAvailable() {
      return this.available;
   }

   public final boolean isDoorOpener() {
      return this.doorOpener;
   }

   public final String getKey() {
      return this.key;
   }

   @Override
   public String toString() {
      String key2 = this.key;
      boolean doorOpener2 = this.doorOpener;
      boolean available2 = this.available;
      boolean dead2 = this.dead;
      PlayerSkin skin2 = this.skin;
      int color2 = this.color;
      String className2 = this.className;
      String name2 = this.name;
      return "SpiritLeapCard(name="
         + name2
         + ", className="
         + className2
         + ", color="
         + color2
         + ", skin="
         + skin2
         + ", dead="
         + dead2
         + ", available="
         + available2
         + ", doorOpener="
         + doorOpener2
         + ", key="
         + key2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.name.hashCode();
      idx = idx * 31 + this.className.hashCode();
      idx = idx * 31 + Integer.hashCode(this.color);
      idx = idx * 31 + (this.skin == null ? 0 : this.skin.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.dead);
      idx = idx * 31 + Boolean.hashCode(this.available);
      idx = idx * 31 + Boolean.hashCode(this.doorOpener);
      return idx * 31 + this.key.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SpiritLeapCard)) {
         return false;
      } else {
         SpiritLeapCard spiritLeapCard = (SpiritLeapCard)other;
         if (!Objects.equals(this.name, spiritLeapCard.name)) {
            return false;
         } else if (!Objects.equals(this.className, spiritLeapCard.className)) {
            return false;
         } else if (this.color != spiritLeapCard.color) {
            return false;
         } else if (!Objects.equals(this.skin, spiritLeapCard.skin)) {
            return false;
         } else if (this.dead != spiritLeapCard.dead) {
            return false;
         } else if (this.available != spiritLeapCard.available) {
            return false;
         } else {
            return !(this.doorOpener != spiritLeapCard.doorOpener) && (Objects.equals(this.key, spiritLeapCard.key));
         }
      }
   }
}
