package zip.nebula.client.feature.mining.mineshaft.corpse;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
public interface CorpseLootStrategy {
   public static final class Helper implements CorpseLootStrategy {
      public static final CorpseLootStrategy.Helper INSTANCE = new CorpseLootStrategy.Helper();

      @Override
      public String toString() {
         return "None";
      }

      @Override
      public int hashCode() {
         return -1125709172;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof CorpseLootStrategy.Helper);
      }
   }

   public static final class At implements CorpseLootStrategy {
      public final Vec3 cell;
      public final BlockPos blocker;

      public At(Vec3 cell2, BlockPos blocker2) {
         this.cell = cell2;
         this.blocker = blocker2;
      }

      public final Vec3 getCell() {
         return this.cell;
      }

      public final BlockPos getBlocker() {
         return this.blocker;
      }

      @Override
      public String toString() {
         return "At(cell=" + this.cell + ", blocker=" + this.blocker + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.cell.hashCode();
         return idx * 31 + (this.blocker == null ? 0 : this.blocker.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CorpseLootStrategy.At)) {
            return false;
         } else {
            CorpseLootStrategy.At at = (CorpseLootStrategy.At)other;
            return (Objects.equals(this.cell, at.cell)) && (Objects.equals(this.blocker, at.blocker));
         }
      }
   }

   public static final class Unreachable implements CorpseLootStrategy {
      public final List cells;
      public final WalkPath walk;
      @JvmField
      public static final int count = WalkPath.STABILITY_FLAGS;

      public Unreachable(List cells2, WalkPath walk2) {
         this.cells = cells2;
         this.walk = walk2;
      }

      public final List getCells() {
         return this.cells;
      }

      public final WalkPath getWalk() {
         return this.walk;
      }

      @Override
      public String toString() {
         return "Unreachable(cells=" + this.cells + ", walk=" + this.walk + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.cells.hashCode();
         return idx * 31 + (this.walk == null ? 0 : this.walk.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CorpseLootStrategy.Unreachable)) {
            return false;
         } else {
            CorpseLootStrategy.Unreachable unreachable = (CorpseLootStrategy.Unreachable)other;
            return (Objects.equals(this.cells, unreachable.cells)) && (Objects.equals(this.walk, unreachable.walk));
         }
      }
   }
}
