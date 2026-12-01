package zip.nebula.client.feature.mining.powder;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Objects;
import kotlin.jvm.functions.Function0;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class PowderMacroLogger {
   public static final PowderMacroLogger INSTANCE = new PowderMacroLogger();
   public static final boolean ENABLED = true;
   public static final HashMap entryMap = new HashMap();

   public final boolean isENABLED() {
      return ENABLED;
   }

   public final void registerText(String str, Object obj, Function0 action) {
      if (ENABLED) {
         String text = String.valueOf(obj);
         if (!Objects.equals(entryMap.put(str, text), text)) {
            NebulaChatLogger.logText("Powder Macro", (String)action.invoke());
         }
      }
   }

   public final void resetState() {
      entryMap.clear();
   }

   public final String resolveText(Vec3 vec) {
      Locale ROOT = Locale.ROOT;
      String str = "%.1f %.1f %.1f";
      Object[] objs = new Object[]{vec.x, vec.y, vec.z};
      return String.format(ROOT, str, objs);
   }

   public final String resolveVarGetY(BlockPos pos) {
      return pos.getX() + " " + pos.getY() + " " + pos.getZ();
   }

   public final String resolveText(double doubleVal, int idx) {
      Locale ROOT = Locale.ROOT;
      String str = "%." + idx + "f";
      Object[] objs = new Object[]{doubleVal};
      return String.format(ROOT, str, objs);
   }

   public static String invokeWithDefaults(PowderMacroLogger powderMacroLogger, double doubleVal, int idx, int index, Object obj) {
      if ((index & 1) != 0) {
         idx = 1;
      }

      return powderMacroLogger.resolveText(doubleVal, idx);
   }

   public final String resolveTextAlt(float floatVal, int idx) {
      return this.resolveText((double)floatVal, idx);
   }

   public static String invokeWithDefaultsAlt(PowderMacroLogger powderMacroLogger, float floatVal, int idx, int index, Object obj) {
      if ((index & 1) != 0) {
         idx = 1;
      }

      return powderMacroLogger.resolveTextAlt(floatVal, idx);
   }

   public final String resolveTextAlt(double doubleVal) {
      Locale ROOT = Locale.ROOT;
      String str = "%.0f\u00b0";
      Object[] objs = new Object[]{doubleVal};
      return String.format(ROOT, str, objs);
   }

   public final String resolveTextExtra(float floatVal) {
      return this.resolveTextAlt((double)floatVal);
   }

   public final String resolveTextSecondary(BlockState blockState) {
      return BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).getPath();
   }

   public final String resolveTextEntry(BlockPos pos) {
      return this.resolveTextSecondary(WorldUtils.getBlockStateOrCached(pos)) + "@" + this.resolveVarGetY(pos);
   }
}
