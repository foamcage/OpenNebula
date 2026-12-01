package zip.nebula.client.feature.slayer.core;

public final class SlayerTierFormatter {
   public static final String resolveCaseYield(int idx) {
      return switch (idx) {
         case 1 -> "I";
         case 2 -> "II";
         case 3 -> "III";
         case 4 -> "IV";
         case 5 -> "V";
         default -> String.valueOf(idx);
      };
   }
}
