package zip.nebula.client.feature.mining.hotm;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class HotmImportMerge {
   public final HotmPlannerConfig draft;
   public final HotmPlannerConfig persisted;
   public final List imported;

   public HotmImportMerge(HotmPlannerConfig draft2, HotmPlannerConfig persisted2, List imported2) {
      this.draft = draft2;
      this.persisted = persisted2;
      this.imported = imported2;
   }

   public final HotmPlannerConfig getDraft() {
      return this.draft;
   }

   public final HotmPlannerConfig getPersisted() {
      return this.persisted;
   }

   @Override
   public String toString() {
      List imported2 = this.imported;
      HotmPlannerConfig persisted2 = this.persisted;
      HotmPlannerConfig draft2 = this.draft;
      return "HotmImportMerge(draft=" + draft2 + ", persisted=" + persisted2 + ", imported=" + imported2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.draft.hashCode();
      idx = idx * 31 + this.persisted.hashCode();
      return idx * 31 + this.imported.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HotmImportMerge)) {
         return false;
      } else {
         HotmImportMerge hotmImportMerge = (HotmImportMerge)other;
         if (!Objects.equals(this.draft, hotmImportMerge.draft)) {
            return false;
         } else {
            return (Objects.equals(this.persisted, hotmImportMerge.persisted)) && (Objects.equals(this.imported, hotmImportMerge.imported));
         }
      }
   }
}
