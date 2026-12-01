package zip.nebula.client.ui.font;

import java.util.List;
import java.util.Objects;
import kotlin.Lazy;
import kotlin.LazyKt;
import net.minecraft.util.FormattedCharSequence;
import zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class MinecraftLine {
   public final List runs;
   public final boolean shadow;
   public final Lazy lazyValue;
   public final Lazy lazyValuePrimary;
   public final int count;
   public static final int COUNT = 0;

   public static final FormattedCharSequence computeFormattedCharSequence(MinecraftLine minecraftLine) {
      return MinecraftTextRenderer.toMinecraftComponent(minecraftLine.runs).getVisualOrderText();
   }

   public final boolean isShadow() {
      return this.shadow;
   }

   public final int getCount() {
      Lazy lazyValuePrimary2 = this.lazyValuePrimary;
      return ((Number)lazyValuePrimary2.getValue()).intValue();
   }

   public MinecraftLine(List runs2, boolean shadow2) {
      this.runs = runs2;
      this.shadow = shadow2;
      this.lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> MinecraftLine.computeFormattedCharSequence(this)));
      this.lazyValuePrimary = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> MinecraftLine.resolveCountForMinecraftLine(this)));
      this.count = MinecraftAccessor.getInstance().font.lineHeight + (this.shadow ? 1 : 0);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MinecraftLine)) {
         return false;
      } else {
         MinecraftLine minecraftLine = (MinecraftLine)other;
         return (Objects.equals(this.runs, minecraftLine.runs)) && (this.shadow == minecraftLine.shadow);
      }
   }

   @Override
   public String toString() {
      return "MinecraftLine(runs=" + this.runs + ", shadow=" + this.shadow + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.runs.hashCode();
      return idx * 31 + Boolean.hashCode(this.shadow);
   }

   public final int getCountAlt() {
      return this.count;
   }

   public static final int resolveCountForMinecraftLine(MinecraftLine minecraftLine) {
      return MinecraftAccessor.getInstance().font.width(minecraftLine.getFormattedCharSequence()) + (minecraftLine.shadow ? 1 : 0);
   }

   public final FormattedCharSequence getFormattedCharSequence() {
      Lazy lazyValue2 = this.lazyValue;
      return (FormattedCharSequence)lazyValue2.getValue();
   }
}
