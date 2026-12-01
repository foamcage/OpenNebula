package zip.nebula.client.util.pathfinding.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.AABB;
import zip.nebula.client.util.io.LittleEndianByteWriter;
public final class SmoothRules {
   public final boolean slimeGuard;
   public final List noShortcut;

   public SmoothRules(boolean slimeGuard2, List noShortcut2) {
      this.slimeGuard = slimeGuard2;
      this.noShortcut = noShortcut2;
   }

   public SmoothRules(boolean flag, List list, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      if ((idx & 2) != 0) {
         list = CollectionsKt.emptyList();
      }

      this(flag, list);
   }

   public final boolean isSlimeGuard() {
      return this.slimeGuard;
   }

   public final List getNoShortcut() {
      return this.noShortcut;
   }

   public final void writeTo(LittleEndianByteWriter littleEndianByteWriter2) {
      littleEndianByteWriter2.resolveEnabled(this.slimeGuard);
      littleEndianByteWriter2.resolveCollection(this.noShortcut, ((kotlin.jvm.functions.Function2) (littleEndianByteWriter, bounds) -> SmoothRules.writeNoShortcutBox((LittleEndianByteWriter) littleEndianByteWriter, (AABB) bounds)));
   }

   @Override
   public String toString() {
      return "SmoothRules(slimeGuard=" + this.slimeGuard + ", noShortcut=" + this.noShortcut + ")";
   }

   @Override
   public int hashCode() {
      int idx = Boolean.hashCode(this.slimeGuard);
      return idx * 31 + this.noShortcut.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SmoothRules)) {
         return false;
      } else {
         SmoothRules smoothRules = (SmoothRules)other;
         return !(this.slimeGuard != smoothRules.slimeGuard) && (Objects.equals(this.noShortcut, smoothRules.noShortcut));
      }
   }

   public SmoothRules() {
      this(false, null, 3, null);
   }

   public static final Unit writeNoShortcutBox(LittleEndianByteWriter littleEndianByteWriter, AABB bounds) {
      littleEndianByteWriter.resolveBoundingBox(bounds);
      return Unit.INSTANCE;
   }

   public SmoothRules(boolean flag) {
      this(flag, (java.util.List) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public SmoothRules(java.util.List list) {
      this(false, list, 1, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
