package zip.nebula.client.ui.theme;

import androidx.compose.ui.graphics.ColorKt;

public final class ThemePaletteFactory {
   public static final long toComposeColor(long longVal) {
      return ColorKt.Color((int)longVal);
   }

   public static final ThemePalette createDarkPalette() {
      return new ThemePalette(
         4280164400L,
         4280559418L,
         4281020229L,
         4293191408L,
         4288915651L,
         4291020762L,
         4289170426L,
         4294967295L,
         4287323382L,
         4294967295L,
         4291081725L,
         4285428625L,
         4281743954L,
         4294472049L,
         4294967295L,
         4278190080L,
         4294967295L,
         452984831L,
         452984831L,
         4279900698L,
         864585864L,
         4294967295L,
         4289374890L,
         4287137928L
      );
   }

   public static final ThemePalette createLightPalette() {
      return new ThemePalette(
         4294178041L,
         4294967295L,
         4293454322L,
         4280164400L,
         4284244088L,
         4282862433L,
         4286331629L,
         4294967295L,
         4285343961L,
         4294967295L,
         4287323382L,
         4287270563L,
         4292533478L,
         4292617766L,
         4294967295L,
         4278190080L,
         4278190080L,
         436207616L,
         436207616L,
         4294111986L,
         855638016L,
         4280427042L,
         4283782485L,
         4286019447L
      );
   }
}
