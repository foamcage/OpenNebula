package zip.nebula.client.ui.hud.overlay;

import androidx.compose.runtime.Immutable;
import java.util.List;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.visuals.hud.CustomScoreboardFeature;
@Immutable
public interface ScoreboardLineElement {
   public static final class DividerEntry implements ScoreboardLineElement {
      public static final ScoreboardLineElement.DividerEntry INSTANCE = new ScoreboardLineElement.DividerEntry();

      @Override
      public boolean equals(Object other) {
         return (this == other) || (other instanceof ScoreboardLineElement.DividerEntry);
      }

      @Override
      public String toString() {
         return "Divider";
      }

      @Override
      public int hashCode() {
         return 679544708;
      }
   }

   public static final class Line implements ScoreboardLineElement {
      public final List name;
      public final List score;
      public final boolean accent;
      public final CustomScoreboardFeature.Direction alignment;

      public final CustomScoreboardFeature.Direction getAlignment() {
         return this.alignment;
      }

      public final List getScore() {
         return this.score;
      }

      public Line(List name2, List score2, boolean accent2, CustomScoreboardFeature.Direction alignment2) {
         this.name = name2;
         this.score = score2;
         this.accent = accent2;
         this.alignment = alignment2;
      }

      public Line(List list, List list2, boolean flag, CustomScoreboardFeature.Direction direction, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 4) != 0) {
            flag = false;
         }

         if ((idx & 8) != 0) {
            direction = null;
         }

         this(list, list2, flag, direction);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ScoreboardLineElement.Line)) {
            return false;
         } else {
            ScoreboardLineElement.Line line = (ScoreboardLineElement.Line)other;
            if (!Objects.equals(this.name, line.name)) {
               return false;
            } else if (!Objects.equals(this.score, line.score)) {
               return false;
            } else {
               return !(this.accent != line.accent) && (this.alignment == line.alignment);
            }
         }
      }

      @Override
      public String toString() {
         CustomScoreboardFeature.Direction alignment2 = this.alignment;
         boolean accent2 = this.accent;
         List score2 = this.score;
         List name2 = this.name;
         return "Line(name=" + name2 + ", score=" + score2 + ", accent=" + accent2 + ", alignment=" + alignment2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         idx = idx * 31 + this.score.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.accent);
         return idx * 31 + (this.alignment == null ? 0 : this.alignment.hashCode());
      }

      public final boolean isAccent() {
         return this.accent;
      }

      public final List getName() {
         return this.name;
      }
   
      public Line(java.util.List list, java.util.List list2) {
         this(list, list2, false, (CustomScoreboardFeature.Direction) null, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
