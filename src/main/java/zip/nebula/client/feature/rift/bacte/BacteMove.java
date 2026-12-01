package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;

public final class BacteMove {
   public static final BacteMove.Companion COMPANION = new BacteMove.Companion(null);
   public final int forward;
   public final int strafe;
   public final int pulse;
   public final boolean active;
   public final String label;
   public static final List ITEMS;
   public static final Map ENTRIES_BY_KEY;
   public static final BacteMove INSTANCE = new BacteMove(0, 0);

   public BacteMove(int forward2, int strafe2, int pulse2) {
      this.forward = forward2;
      this.strafe = strafe2;
      this.pulse = pulse2;
      this.active = this.forward != 0 || this.strafe != 0;
      String str = (String)ENTRIES_BY_KEY.get(TuplesKt.to(this.forward, this.strafe));
      if (str == null) {
         str = "still";
      }

      this.label = str + (this.pulse > 0 ? "~" + this.pulse : "");
   }

   public BacteMove(int idx, int index, int offset, int step, DefaultConstructorMarker defaultMarker) {
      if ((step & 4) != 0) {
         offset = 0;
      }

      this(idx, index, offset);
   }

   public final int getForward() {
      return this.forward;
   }

   public final int getStrafe() {
      return this.strafe;
   }

   public final String getLabel() {
      return this.label;
   }

   public final WalkPathExecutor.Controls resolveComponent(int idx) {
      if (this.active) {
         int pulse2 = this.pulse;
         if (!(1 <= pulse2) || (pulse2 > idx)) {
            return new WalkPathExecutor.Controls(this.forward, this.strafe, this.forward > 0 && this.pulse == 0);
         }
      }

      return new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
   }

   public final BacteMove resolveBacteMove(int idx) {
      return this.pulse == 0 ? this : (idx < this.pulse ? copyWithDefaults(this, 0, 0, this.pulse - idx, 3, null) : INSTANCE);
   }

   public final BacteMove copy(int idx, int index, int offset) {
      return new BacteMove(idx, index, offset);
   }

   public static BacteMove copyWithDefaults(BacteMove bacteMove, int idx, int index, int offset, int step, Object obj) {
      if ((step & 1) != 0) {
         idx = bacteMove.forward;
      }

      if ((step & 2) != 0) {
         index = bacteMove.strafe;
      }

      if ((step & 4) != 0) {
         offset = bacteMove.pulse;
      }

      return bacteMove.copy(idx, index, offset);
   }

   @Override
   public String toString() {
      int pulse2 = this.pulse;
      int strafe2 = this.strafe;
      int forward2 = this.forward;
      return "BacteMove(forward=" + forward2 + ", strafe=" + strafe2 + ", pulse=" + pulse2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.forward);
      idx = idx * 31 + Integer.hashCode(this.strafe);
      return idx * 31 + Integer.hashCode(this.pulse);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BacteMove)) {
         return false;
      } else {
         BacteMove bacteMove = (BacteMove)other;
         if (this.forward != bacteMove.forward) {
            return false;
         } else {
            return !(this.strafe != bacteMove.strafe) && (this.pulse == bacteMove.pulse);
         }
      }
   }

   public static final List getITEMS() {
      return ITEMS;
   }

   public static final BacteMove getINSTANCE() {
      return INSTANCE;
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(1, 0),
         TuplesKt.to(1, 1),
         TuplesKt.to(0, 1),
         TuplesKt.to(-1, 1),
         TuplesKt.to(-1, 0),
         TuplesKt.to(-1, -1),
         TuplesKt.to(0, -1),
         TuplesKt.to(1, -1)
      };
      ITEMS = CollectionsKt.listOf(pairs);
      Iterable iterable = ITEMS;
      String[] strs = new String[]{"W", "WA", "A", "SA", "S", "SD", "D", "WD"};
      ENTRIES_BY_KEY = MapsKt.toMap(CollectionsKt.zip(iterable, CollectionsKt.listOf(strs)));
   }

   public static final class Companion {
      public Companion() {
      }

      public final List getItems() {
         return BacteMove.getITEMS();
      }

      public final BacteMove getBacteMove() {
         return BacteMove.getINSTANCE();
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public BacteMove(int idx, int index) {
      this(idx, index, 0, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
