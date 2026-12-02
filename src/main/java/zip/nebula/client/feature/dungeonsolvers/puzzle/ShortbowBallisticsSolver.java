package zip.nebula.client.feature.dungeonsolvers.puzzle;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.Rotation;

public final class ShortbowBallisticsSolver {
   public static final ShortbowBallisticsSolver INSTANCE = new ShortbowBallisticsSolver();

   public final boolean canPosition(Vec3 vec, Rotation rotation, BowStats bowStats, ShortbowBallisticsSolver.BallisticsQuery ballisticsQuery) {
      Vec3 vec2 = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(vec);
      Vec3 vec3 = BowTrajectorySolver.INSTANCE.initialVelocity(rotation, bowStats.getSpeed());
      if (!this.canPosition(vec2, vec3, ballisticsQuery)) {
         return false;
      } else {
         Iterable iterable = this.collectItems(vec3, bowStats.getScatter() * 1.5);
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            label93: {
               for (Object item : iterable) {
                  Vec3 vec4 = (Vec3)item;
                  if (!INSTANCE.canPosition(vec2, vec4, ballisticsQuery)) {
                     matched = true;
                     break label93;
                  }
               }

               matched = false;
            }
         }

         if (matched) {
            return false;
         } else {
            iterable = collectItems(this, vec, rotation, bowStats, ballisticsQuery.getItems(), 0, ballisticsQuery.getHandlerCallback(), 16, null);
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched = false;
            } else {
               Iterator it = iterable.iterator();

               matched = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  BowTrajectorySolver.MultiTargetHit multiTargetHit = (BowTrajectorySolver.MultiTargetHit)obj;
                  if (multiTargetHit != null && !(Boolean)ballisticsQuery.getActiveHandlerCallback().invoke(multiTargetHit) && (Boolean)ballisticsQuery.getCurrentHandlerCallback().invoke(multiTargetHit)) {
                     matched = true;
                     break;
                  }
               }
            }

            return !(matched) && (this.canPositionNow(vec, rotation, bowStats, ballisticsQuery));
         }
      }
   }

   private boolean canPositionNow(Vec3 vec, Rotation rotation, BowStats bowStats, ShortbowBallisticsSolver.BallisticsQuery ballisticsQuery) {
      if (ballisticsQuery.getActiveItems().isEmpty()) {
         return true;
      } else {
         Iterable activeItems = ballisticsQuery.getActiveItems();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(activeItems, 10));

         for (Object item : activeItems) {
            AABB bounds = (AABB)item;
            list.add(bounds.inflate(0.1));
         }

         List list2 = (List)list;
         Vec3 vec2 = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(vec);
         Vec3 vec3 = BowTrajectorySolver.INSTANCE.initialVelocity(rotation, bowStats.getSpeed());
         List list3 = CollectionsKt.plus(CollectionsKt.listOf(vec3), this.collectItems(vec3, bowStats.getScatter() * 1.5));
         Iterable iterable = list3;
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            Iterator it = iterable.iterator();

            matched = false;
            while (it.hasNext()) {

               Object obj = it.next();
               Vec3 vec4 = (Vec3)obj;
               if (INSTANCE.hasProjectileTrace(
                  BowTrajectorySolver.traceMultipleTargetsDefault(BowTrajectorySolver.INSTANCE, vec2, vec4, list2, 0, ballisticsQuery.getHandlerCallback(), null, 40, null)
               )) {
                  matched = true;
                  break;
               }
            }
         }

         if (matched) {
            return false;
         } else {
            Iterable iterable2 = collectItems(this, vec, rotation, bowStats, list2, 0, ballisticsQuery.getHandlerCallback(), 16, null);
            if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
               matched = true;
            } else {
               Iterator it2 = iterable2.iterator();

               matched = true;
               while (it2.hasNext()) {

                  Object item2 = it2.next();
                  BowTrajectorySolver.MultiTargetHit multiTargetHit = (BowTrajectorySolver.MultiTargetHit)item2;
                  if (this.hasProjectileTrace(multiTargetHit)) {
                     matched = false;
                     break;
                  }
               }
            }

            return matched;
         }
      }
   }

   private boolean hasProjectileTrace(BowTrajectorySolver.MultiTargetHit multiTargetHit) {
      return multiTargetHit != null && multiTargetHit.getTargetIndex() >= 0;
   }

   public final List collectItems(Vec3 vec, Rotation rotation, BowStats bowStats, List list, int idx, Function1 callback) {
      BowStats.SideArrows sideArrows = bowStats.getSideArrows();
      if (sideArrows == null) {
         return CollectionsKt.emptyList();
      } else {
         BowStats.SideArrows sideArrows2 = sideArrows;
         Vec3 vec2 = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(vec);
         Vec3 vec3 = BowTrajectorySolver.INSTANCE.simulateUnobstructedPosition(vec2, BowTrajectorySolver.INSTANCE.initialVelocity(rotation, bowStats.getSpeed()), sideArrows2.getDelay());
         if (vec3 != null) {
            Vec3 vec4 = vec3.subtract(0.0, sideArrows2.getDrop(), 0.0);
            if (vec4 != null) {
               Vec3 vec5 = vec4;
               Iterable yaws = sideArrows2.getYaws();
               Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(yaws, 10));

               for (Object item : yaws) {
                  float amount = ((Number)item).floatValue();
                  list2.add(
                     BowTrajectorySolver.INSTANCE
                        .traceMultipleTargets(
                           vec5,
                           BowTrajectorySolver.INSTANCE.initialVelocity(new Rotation(rotation.getYaw() + amount, rotation.getPitch()), bowStats.getSpeed()),
                           list,
                           idx,
                           callback,
                           ((kotlin.jvm.functions.Function1) number -> ShortbowBallisticsSolver.resolveSideArrows(sideArrows2, KotlinReflectBridge.unboxInt(number)))
                        )
                  );
               }

               return (List)list2;
            }
         }

         return CollectionsKt.emptyList();
      }
   }

   public static List collectItems(
      ShortbowBallisticsSolver shortbowBallisticsSolver, Vec3 vec, Rotation rotation, BowStats bowStats, List list, int idx, Function1 callback, int index, Object obj
   ) {
      if ((index & 16) != 0) {
         idx = 100;
      }

      return shortbowBallisticsSolver.collectItems(vec, rotation, bowStats, list, idx, callback);
   }

   public final Rotation resolveRotation(Vec3 vec, List list, BowStats bowStats, ShortbowBallisticsSolver.BallisticsQuery ballisticsQuery) {
      Vec3 vec2 = BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(vec);
      MouseGcdGrid mouseGcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);

      for (Vec3 vec3 : ((Iterable<Vec3>)(list))) {
         BowTrajectorySolver.AimSolution aimSolution = BowTrajectorySolver.INSTANCE.solveLeadingAim(vec2, bowStats.getSpeed(), ((kotlin.jvm.functions.Function1) number -> ShortbowBallisticsSolver.resolvePosition(vec3, KotlinReflectBridge.unboxDouble(number))));
         if (aimSolution != null) {
            Rotation rotation2 = aimSolution.getRotation();
            if (rotation2 != null) {
               Rotation rotation3 = rotation2;
               Rotation rotation4;
               if (mouseGcdGrid != null) {
                  rotation4 = mouseGcdGrid.findNearestValidStep(rotation3, 1, ((kotlin.jvm.functions.Function1) rotation -> ShortbowBallisticsSolver.canPositionAlt(vec, bowStats, ballisticsQuery, (Rotation) rotation)));
               } else {
                  rotation4 = INSTANCE.canPosition(vec, rotation3, bowStats, ballisticsQuery) ? rotation3 : null;
               }

               Rotation rotation5 = rotation4;
               if (rotation5 != null) {
                  return rotation5;
               }
            }
         }
      }

      return null;
   }

   public final BowTrajectorySolver.MultiTargetHit resolveBallisticsQuery(Vec3 vec, Rotation rotation, BowStats bowStats, List list, int idx, Function1 callback) {
      return BowTrajectorySolver.traceMultipleTargetsDefault(
         BowTrajectorySolver.INSTANCE,
         BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(vec),
         BowTrajectorySolver.INSTANCE.initialVelocity(rotation, bowStats.getSpeed()),
         list,
         idx,
         callback,
         null,
         32,
         null
      );
   }

   private boolean canPosition(Vec3 vec, Vec3 vec2, ShortbowBallisticsSolver.BallisticsQuery ballisticsQuery) {
      BowTrajectorySolver.MultiTargetHit multiTargetHit = BowTrajectorySolver.traceMultipleTargetsDefault(
         BowTrajectorySolver.INSTANCE, vec, vec2, ballisticsQuery.getItems(), 0, ballisticsQuery.getHandlerCallback(), null, 40, null
      );
      boolean flag;
      if (multiTargetHit != null) {
         BowTrajectorySolver.MultiTargetHit multiTargetHit2 = multiTargetHit;
         flag = (Boolean)ballisticsQuery.getActiveHandlerCallback().invoke(multiTargetHit2);
      } else {
         flag = false;
      }

      return flag;
   }

   private List collectItems(Vec3 vec, double doubleVal) {
      double count = vec.length();
      Vec3 vec2 = vec.normalize();
      Vec3 vec3 = vec2.cross(new Vec3(0.0, 1.0, 0.0));
      Vec3 vec4 = vec3.lengthSqr() < 1.0E-9 ? new Vec3(1.0, 0.0, 0.0) : vec3.normalize();
      Vec3 vec5 = vec4.cross(vec2);
      double value = Math.toRadians(doubleVal);
      Iterable iterable = RangesKt.until(0, 8);
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      Iterator it = iterable.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         double value2 = (Math.PI * 2) * (double)idx / (double)8;
         Vec3 vec6 = vec4.scale(Math.cos(value2)).add(vec5.scale(Math.sin(value2))).scale(Math.sin(value));
         list.add(vec2.scale(Math.cos(value)).add(vec6).scale(count));
      }

      return (List)list;
   }

   public static final double resolveSideArrows(BowStats.SideArrows sideArrows, int idx) {
      return sideArrows.getMargin();
   }

   public static final Vec3 resolvePosition(Vec3 vec, double doubleVal) {
      return vec;
   }

   public static final boolean canPositionAlt(Vec3 vec, BowStats bowStats, ShortbowBallisticsSolver.BallisticsQuery ballisticsQuery, Rotation rotation) {
      return INSTANCE.canPosition(vec, rotation, bowStats, ballisticsQuery);
   }

   public static final class BallisticsQuery {
      public final List items;
      public final Function1 handlerCallback;
      public final Function1 activeHandlerCallback;
      public final Function1 currentHandlerCallback;
      public final List activeItems;

      public final List getActiveItems() {
         return this.activeItems;
      }

      public final Function1 getCurrentHandlerCallback() {
         return this.currentHandlerCallback;
      }

      public final List getItems() {
         return this.items;
      }

      public final Function1 getActiveHandlerCallback() {
         return this.activeHandlerCallback;
      }

      public BallisticsQuery(List items2, Function1 handlerCallback2, Function1 activeHandlerCallback2, Function1 currentHandlerCallback2, List activeItems2) {
         super();
         this.items = items2;
         this.handlerCallback = handlerCallback2;
         this.activeHandlerCallback = activeHandlerCallback2;
         this.currentHandlerCallback = currentHandlerCallback2;
         this.activeItems = activeItems2;
      }

      public BallisticsQuery(List list, Function1 callback, Function1 callback2, Function1 callback3, List list2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 16) != 0) {
            list2 = CollectionsKt.emptyList();
         }

         this(list, callback, callback2, callback3, list2);
      }

      public final Function1 getHandlerCallback() {
         return this.handlerCallback;
      }
   
      public BallisticsQuery(java.util.List list, kotlin.jvm.functions.Function1 callback, kotlin.jvm.functions.Function1 callback2, kotlin.jvm.functions.Function1 callback3) {
         this(list, callback, callback2, callback3, (java.util.List) null, 16, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
