package zip.nebula.client.feature.misc.duel;

import androidx.compose.runtime.internal.StabilityInferred;

public final class MelodyState {
   public final int row;
   public final int rows;
   public final int pointer;
   public final int target;

   public MelodyState(int row2, int rows2, int pointer2, int target2) {
      this.row = row2;
      this.rows = rows2;
      this.pointer = pointer2;
      this.target = target2;
   }

   public final int getRow() {
      return this.row;
   }

   public final int getRows() {
      return this.rows;
   }

   public final int getPointer() {
      return this.pointer;
   }

   public final int getTarget() {
      return this.target;
   }

   public final int getCount() {
      return this.row * 9 + 7;
   }

   public final boolean isState() {
      return this.pointer == this.target;
   }

   @Override
   public String toString() {
      int target2 = this.target;
      int pointer2 = this.pointer;
      int rows2 = this.rows;
      int row2 = this.row;
      return "MelodyState(row=" + row2 + ", rows=" + rows2 + ", pointer=" + pointer2 + ", target=" + target2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.row);
      idx = idx * 31 + Integer.hashCode(this.rows);
      idx = idx * 31 + Integer.hashCode(this.pointer);
      return idx * 31 + Integer.hashCode(this.target);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MelodyState)) {
         return false;
      } else {
         MelodyState melodyState = (MelodyState)other;
         if (this.row != melodyState.row) {
            return false;
         } else if (this.rows != melodyState.rows) {
            return false;
         } else {
            return !(this.pointer != melodyState.pointer) && (this.target == melodyState.target);
         }
      }
   }
}
