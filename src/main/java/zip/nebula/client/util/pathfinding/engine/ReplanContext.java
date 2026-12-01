package zip.nebula.client.util.pathfinding.engine;

import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.rotation.core.Rotation;
public final class ReplanContext {
   public final Vec3 from;
   public final PlayerPostureState motion;
   public final Integer segment;
   public final Rotation view;
   public final List avoid;
   public final List refused;
   public final boolean fresh;

   public ReplanContext(Vec3 from2, PlayerPostureState motion2, Integer segment2, Rotation view2, List avoid2, List refused2, boolean fresh2) {
      this.from = from2;
      this.motion = motion2;
      this.segment = segment2;
      this.view = view2;
      this.avoid = avoid2;
      this.refused = refused2;
      this.fresh = fresh2;
   }

   public ReplanContext(
      Vec3 vec, PlayerPostureState playerPostureState, Integer intVal, Rotation rotation, List list, List list2, boolean flag, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 4) != 0) {
         intVal = null;
      }

      if ((idx & 8) != 0) {
         rotation = new Rotation(0.0F, 0.0F);
      }

      if ((idx & 16) != 0) {
         list = CollectionsKt.emptyList();
      }

      if ((idx & 32) != 0) {
         list2 = CollectionsKt.emptyList();
      }

      if ((idx & 64) != 0) {
         flag = false;
      }

      this(vec, playerPostureState, intVal, rotation, list, list2, flag);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ReplanContext)) {
         return false;
      } else {
         ReplanContext replanContext = (ReplanContext)other;
         if (!Objects.equals(this.from, replanContext.from)) {
            return false;
         } else if (this.motion != replanContext.motion) {
            return false;
         } else if (!Objects.equals(this.segment, replanContext.segment)) {
            return false;
         } else if (!Objects.equals(this.view, replanContext.view)) {
            return false;
         } else if (!Objects.equals(this.avoid, replanContext.avoid)) {
            return false;
         } else {
            return (Objects.equals(this.refused, replanContext.refused)) && (this.fresh == replanContext.fresh);
         }
      }
   }

   @Override
   public String toString() {
      boolean fresh2 = this.fresh;
      List refused2 = this.refused;
      List avoid2 = this.avoid;
      Rotation view2 = this.view;
      Integer segment2 = this.segment;
      PlayerPostureState motion2 = this.motion;
      Vec3 from2 = this.from;
      return "Replan(from="
         + from2
         + ", motion="
         + motion2
         + ", segment="
         + segment2
         + ", view="
         + view2
         + ", avoid="
         + avoid2
         + ", refused="
         + refused2
         + ", fresh="
         + fresh2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.from.hashCode();
      idx = idx * 31 + this.motion.hashCode();
      idx = idx * 31 + (this.segment == null ? 0 : this.segment.hashCode());
      idx = idx * 31 + this.view.hashCode();
      idx = idx * 31 + this.avoid.hashCode();
      idx = idx * 31 + this.refused.hashCode();
      return idx * 31 + Boolean.hashCode(this.fresh);
   }

   public final List getAvoid() {
      return this.avoid;
   }

   public final boolean isFresh() {
      return this.fresh;
   }

   public final Vec3 getFrom() {
      return this.from;
   }

   public final Integer getSegment() {
      return this.segment;
   }

   public final List getRefused() {
      return this.refused;
   }

   public final Rotation getView() {
      return this.view;
   }

   public final PlayerPostureState getMotion() {
      return this.motion;
   }

   public ReplanContext(Vec3 vec, PlayerPostureState playerPostureState, boolean flag) {
      this(vec, playerPostureState, (Integer) null, (Rotation) null, (java.util.List) null, (java.util.List) null, flag, 60, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ReplanContext(Vec3 vec, PlayerPostureState playerPostureState, Integer intVal, Rotation rotation, java.util.List list, java.util.List list2) {
      this(vec, playerPostureState, intVal, rotation, list, list2, false, 64, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ReplanContext(Vec3 vec, PlayerPostureState playerPostureState, Integer intVal, Rotation rotation, java.util.List list) {
      this(vec, playerPostureState, intVal, rotation, list, (java.util.List) null, false, 96, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ReplanContext(Vec3 vec, PlayerPostureState playerPostureState, Integer intVal, Rotation rotation) {
      this(vec, playerPostureState, intVal, rotation, (java.util.List) null, (java.util.List) null, false, 112, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
