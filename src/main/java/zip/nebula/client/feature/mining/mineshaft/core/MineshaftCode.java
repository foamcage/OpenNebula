package zip.nebula.client.feature.mining.mineshaft.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class MineshaftCode {
   public final String typeCode;
   public final char variantChar;
   public final MineshaftCrystalType shaftType;
   public final boolean crystalVariant;
   @JvmField
   public static final int COMPOSE_STABILITY = 0;

   public MineshaftCode(String typeCode2, char variantChar2) {
      super();
      this.typeCode = typeCode2;
      this.variantChar = variantChar2;
      this.shaftType = MineshaftCrystalType.Companion.computeMineshaftCrystalType(this.typeCode);
      this.crystalVariant = this.variantChar == 'C';
   }

   public final String getTypeCode() {
      return this.typeCode;
   }

   public final char getVariantChar() {
      return this.variantChar;
   }

   public final MineshaftCrystalType getShaftType() {
      return this.shaftType;
   }

   public final boolean isCrystalVariant() {
      return this.crystalVariant;
   }

   @Override
   public String toString() {
      return this.typeCode + "_" + this.variantChar;
   }

   @Override
   public int hashCode() {
      int idx = this.typeCode.hashCode();
      return idx * 31 + Character.hashCode(this.variantChar);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MineshaftCode)) {
         return false;
      } else {
         MineshaftCode mineshaftCode = (MineshaftCode)other;
         return (Objects.equals(this.typeCode, mineshaftCode.typeCode)) && (this.variantChar == mineshaftCode.variantChar);
      }
   }
}
