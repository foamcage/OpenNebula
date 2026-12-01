package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import java.util.Set;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftBuffItemType;
public interface MineshaftStepAction {
   String getActionLabel();

   public static final class Kill implements MineshaftStepAction {
      public final Integer count;
      public final String actionLabel;

      public Kill(Integer count2) {
         this.count = count2;
         this.actionLabel = "Kill";
      }

      public final Integer getCount() {
         return this.count;
      }

      @Override
      public String getActionLabel() {
         return this.actionLabel;
      }

      @Override
      public String toString() {
         return "Kill(count=" + this.count + ")";
      }

      @Override
      public int hashCode() {
         return this.count == null ? 0 : this.count.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftStepAction.Kill)) {
            return false;
         } else {
            MineshaftStepAction.Kill kill = (MineshaftStepAction.Kill)other;
            return Objects.equals(this.count, kill.count);
         }
      }
   }

   public static final class Stop implements MineshaftStepAction {
      public static final MineshaftStepAction.Stop INSTANCE = new MineshaftStepAction.Stop();
      public static final String ACTION_LABEL = "Stop";

      @Override
      public String getActionLabel() {
         return ACTION_LABEL;
      }

      @Override
      public String toString() {
         return "Stop";
      }

      @Override
      public int hashCode() {
         return 1677463092;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftStepAction.Stop);
      }
   }

   public static final class Prepare implements MineshaftStepAction {
      public static final MineshaftStepAction.Prepare INSTANCE = new MineshaftStepAction.Prepare();
      public static final String ACTION_LABEL = "Prepare";

      @Override
      public String getActionLabel() {
         return ACTION_LABEL;
      }

      @Override
      public String toString() {
         return "Prepare";
      }

      @Override
      public int hashCode() {
         return -1370422891;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftStepAction.Prepare);
      }
   }

   public static final class Crystal implements MineshaftStepAction {
      public static final MineshaftStepAction.Crystal INSTANCE = new MineshaftStepAction.Crystal();
      public static final String ACTION_LABEL = "Crystal";

      @Override
      public String getActionLabel() {
         return ACTION_LABEL;
      }

      @Override
      public String toString() {
         return "Crystal";
      }

      @Override
      public int hashCode() {
         return -4491324;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftStepAction.Crystal);
      }
   }

   public static final class Keys implements MineshaftStepAction {
      public final Set types;
      public final String actionLabel;

      public Keys(Set types2) {
         this.types = types2;
         this.actionLabel = "Keys";
      }

      public final Set getTypes() {
         return this.types;
      }

      @Override
      public String getActionLabel() {
         return this.actionLabel;
      }

      @Override
      public String toString() {
         return "Keys(types=" + this.types + ")";
      }

      @Override
      public int hashCode() {
         return this.types.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftStepAction.Keys)) {
            return false;
         } else {
            MineshaftStepAction.Keys keys = (MineshaftStepAction.Keys)other;
            return Objects.equals(this.types, keys.types);
         }
      }
   }

   public static final class Sweep implements MineshaftStepAction {
      public final Set types;
      public final Integer count;
      public final boolean fossils;
      public final String actionLabel;

      public Sweep(Set types2, Integer count2, boolean fossils2) {
         this.types = types2;
         this.count = count2;
         this.fossils = fossils2;
         this.actionLabel = "Sweep";
      }

      public final Set getTypes() {
         return this.types;
      }

      public final Integer getCount() {
         return this.count;
      }

      public final boolean isFossils() {
         return this.fossils;
      }

      @Override
      public String getActionLabel() {
         return this.actionLabel;
      }

      @Override
      public String toString() {
         boolean fossils2 = this.fossils;
         Integer count2 = this.count;
         Set types2 = this.types;
         return "Sweep(types=" + types2 + ", count=" + count2 + ", fossils=" + fossils2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.types.hashCode();
         idx = idx * 31 + (this.count == null ? 0 : this.count.hashCode());
         return idx * 31 + Boolean.hashCode(this.fossils);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftStepAction.Sweep)) {
            return false;
         } else {
            MineshaftStepAction.Sweep sweep = (MineshaftStepAction.Sweep)other;
            if (!Objects.equals(this.types, sweep.types)) {
               return false;
            } else {
               return (Objects.equals(this.count, sweep.count)) && (this.fossils == sweep.fossils);
            }
         }
      }
   }

   public static final class Littlefoot implements MineshaftStepAction {
      public static final MineshaftStepAction.Littlefoot INSTANCE = new MineshaftStepAction.Littlefoot();
      public static final String ACTION_LABEL = "Littlefoot";

      @Override
      public String getActionLabel() {
         return ACTION_LABEL;
      }

      @Override
      public String toString() {
         return "Littlefoot";
      }

      @Override
      public int hashCode() {
         return 1494498582;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftStepAction.Littlefoot);
      }
   }

   public static final class Loot implements MineshaftStepAction {
      public final Set types;
      public final boolean fossils;
      public final String actionLabel;

      public Loot(Set types2, boolean fossils2) {
         this.types = types2;
         this.fossils = fossils2;
         this.actionLabel = "Loot";
      }

      public Loot(Set set, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            flag = false;
         }

         this(set, flag);
      }

      public final Set getTypes() {
         return this.types;
      }

      public final boolean isFossils() {
         return this.fossils;
      }

      @Override
      public String getActionLabel() {
         return this.actionLabel;
      }

      @Override
      public String toString() {
         return "Loot(types=" + this.types + ", fossils=" + this.fossils + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.types.hashCode();
         return idx * 31 + Boolean.hashCode(this.fossils);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftStepAction.Loot)) {
            return false;
         } else {
            MineshaftStepAction.Loot loot = (MineshaftStepAction.Loot)other;
            return (Objects.equals(this.types, loot.types)) && (this.fossils == loot.fossils);
         }
      }
   
      public Loot(java.util.Set set) {
         this(set, false, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class Mine implements MineshaftStepAction {
      public static final MineshaftStepAction.Mine INSTANCE = new MineshaftStepAction.Mine();
      public static final String ACTION_LABEL = "Mine";

      @Override
      public String getActionLabel() {
         return ACTION_LABEL;
      }

      @Override
      public String toString() {
         return "Mine";
      }

      @Override
      public int hashCode() {
         return 1677273733;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftStepAction.Mine);
      }
   }

   public static final class Leave implements MineshaftStepAction {
      public static final MineshaftStepAction.Leave INSTANCE = new MineshaftStepAction.Leave();
      public static final String ACTION_LABEL = "Leave";

      @Override
      public String getActionLabel() {
         return ACTION_LABEL;
      }

      @Override
      public String toString() {
         return "Leave";
      }

      @Override
      public int hashCode() {
         return 454823621;
      }

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof MineshaftStepAction.Leave);
      }
   }

   public static final class Buff implements MineshaftStepAction {
      public final MineshaftBuffItemType item;
      public final String actionLabel;

      public Buff(MineshaftBuffItemType item2) {
         this.item = item2;
         this.actionLabel = this.item.getText();
      }

      public final MineshaftBuffItemType getItem() {
         return this.item;
      }

      @Override
      public String getActionLabel() {
         return this.actionLabel;
      }

      @Override
      public String toString() {
         return "Buff(item=" + this.item + ")";
      }

      @Override
      public int hashCode() {
         return this.item.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MineshaftStepAction.Buff)) {
            return false;
         } else {
            MineshaftStepAction.Buff buff = (MineshaftStepAction.Buff)other;
            return this.item == buff.item;
         }
      }
   }
}
