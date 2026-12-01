package zip.nebula.client.feature.combat.weapons;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
public final class MeleeBandEvaluator {
   public final com.github.benmanes.caffeine.cache.Cache entryCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
   public List items = CollectionsKt.emptyList();
   public static final int COUNT;

   public final void resetState() {
      this.entryCache.invalidateAll();
      this.items = CollectionsKt.emptyList();
   }


   private double resolveDistance(int idx, long longVal) {
      long val = longVal ^ (long)idx * -7046029254386353131L;
      val = (val ^ val >>> 30) * -4658895280553007687L;
      val ^= val >>> 27;
      return ((double)(val >>> 11) * 1.110223E-16F * 2.0 - 1.0) * 0.3;
   }


   public final void registerPosition(Vec3 vec) {
      this.entryCache.put(BlockPos.containing(vec), Unit.INSTANCE);
   }

   public final void processWorldRenderer(Render3DEvent render3DEvent, MeleeBandEvaluator.PositionEntry positionEntry) {
      List items2 = this.items;
      if (!items2.isEmpty()) {
         Iterator it = items2.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            MeleeBandEvaluator.PositionEntry positionEntry2 = (MeleeBandEvaluator.PositionEntry)it.next();
            double primaryDistance = positionEntry2.getPrimaryDistance();

            while (it.hasNext()) {
               MeleeBandEvaluator.PositionEntry positionEntry3 = (MeleeBandEvaluator.PositionEntry)it.next();
               double primaryDistance2 = positionEntry3.getPrimaryDistance();
               primaryDistance = Math.min(primaryDistance, primaryDistance2);
            }

            double value = primaryDistance;
            Iterator it2 = items2.iterator();
            if (!it2.hasNext()) {
               throw new NoSuchElementException();
            } else {
               MeleeBandEvaluator.PositionEntry positionEntry4 = (MeleeBandEvaluator.PositionEntry)it2.next();
               double primaryDistance3 = positionEntry4.getPrimaryDistance();

               while (it2.hasNext()) {
                  MeleeBandEvaluator.PositionEntry positionEntry5 = (MeleeBandEvaluator.PositionEntry)it2.next();
                  double primaryDistance4 = positionEntry5.getPrimaryDistance();
                  primaryDistance3 = Math.max(primaryDistance3, primaryDistance4);
               }

               double value2 = primaryDistance3;

               for (MeleeBandEvaluator.PositionEntry positionEntry6 : ((Iterable<MeleeBandEvaluator.PositionEntry>)(items2))) {
                  float amount = value2 > value ? (float)((positionEntry6.getPrimaryDistance() - value) / (value2 - value)) : 0.0F;
                  Color color = ((positionEntry != null) && (positionEntry6.getCount() == positionEntry.getCount()))
                     ? Color.WHITE
                     : new Color(amount, 1.0F - amount, positionEntry6.isEnabled() ? 1.0F : 0.0F);
                  WorldRender3D.INSTANCE
                     .handleRenderDEvent(
                        render3DEvent,
                        WorldUtils.boxAround(positionEntry6.getPosition().add(0.0, 0.05, 0.0), 0.12, 0.05, 0.12),
                        ColorUtil.withAlpha(color, 90),
                        ColorUtil.withAlpha(color, 200),
                        1.0,
                        false,
                        false
                     );
               }
            }
         }
      }
   }

   private double resolveDistance(Vec3 vec, Vec3 vec2, Vec3 vec3, double doubleVal) {
      Vec3 vec4 = new Vec3(vec3.x - vec2.x, 0.0, vec3.z - vec2.z);
      Vec3 vec5 = new Vec3(vec.x - vec3.x, 0.0, vec.z - vec3.z);
      double value = Math.sqrt(vec4.lengthSqr() * vec5.lengthSqr());
      if (value < 1.0E-6) {
         return 0.0;
      } else {
         double value2 = (vec4.z * vec5.x - vec4.x * vec5.z) / value;
         return RangesKt.coerceAtLeast(-value2 * doubleVal, 0.0);
      }
   }

   private double resolveDistance(MeleeBandEvaluator.PrimaryPositionEntry primaryPositionEntry, Vec3 vec, Vec3 vec2, double doubleVal, double doubleVal2, long longVal, List list) {
      double horizDist = WorldUtils.horizontalDistance(primaryPositionEntry.getPosition(), vec2);
      double value = primaryPositionEntry.isEnabled() ? 0.0 : RangesKt.coerceAtLeast(1.0 - horizDist, 0.0);
      double value2 = primaryPositionEntry.isEnabled() ? horizDist : Math.abs(horizDist - doubleVal);
      Iterable iterable = list;
      int idx;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         idx = 0;
      } else {
         int index = 0;

         for (Object item : iterable) {
            Vec3 vec3 = (Vec3)item;
            if (vec3.distanceToSqr(primaryPositionEntry.getPosition()) < 2.25) {
               if (++index < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         idx = index;
      }

      int index2 = RangesKt.coerceAtMost(idx, 3);
      return 0.6 * primaryPositionEntry.getPosition().distanceTo(vec)
         + 3.0 * Math.abs(primaryPositionEntry.getPosition().y - vec.y)
         + 2.0 * value2
         + 6.0 * value
         + 0.8 * this.resolveDistance(primaryPositionEntry.getPosition(), vec, vec2, doubleVal2)
         + 0.5 * (double)index2
         + (primaryPositionEntry.isEnabled() ? 1.0 : 0.0)
         + this.resolveDistance(primaryPositionEntry.getCount(), longVal);
   }

   static {

      COUNT = 8;
   }

   public final List getItems() {
      return this.items;
   }

   public final boolean hasPosition(Vec3 vec) {
      return this.entryCache.getIfPresent(BlockPos.containing(vec)) != null;
   }

   public final MeleeBandEvaluator.PositionEntry resolveItems(List list, MeleeBandEvaluator.PositionEntry positionEntry, Vec3 vec, Vec3 vec2, double doubleVal, double doubleVal2, long longVal, List list2) {
      Iterable iterable = list;
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         MeleeBandEvaluator.PrimaryPositionEntry primaryPositionEntry = (MeleeBandEvaluator.PrimaryPositionEntry)item;
         list3.add(
            new MeleeBandEvaluator.PositionEntry(
               primaryPositionEntry.getCount(),
               primaryPositionEntry.getPosition(),
               primaryPositionEntry.getDistance(),
               primaryPositionEntry.isEnabled(),
               this.resolveDistance(primaryPositionEntry, vec, vec2, doubleVal, doubleVal2, longVal, list2)
            )
         );
      }

      List list4 = (List)list3;
      this.items = list4;
      Iterable iterable2 = list4;
      Iterator it = iterable2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item3 = it.next();
         if (!it.hasNext()) {
            obj = item3;
         } else {
            MeleeBandEvaluator.PositionEntry positionEntry2 = (MeleeBandEvaluator.PositionEntry)item3;
            double primaryDistance = positionEntry2.getPrimaryDistance();

            do {
               Object item4 = it.next();
               MeleeBandEvaluator.PositionEntry positionEntry3 = (MeleeBandEvaluator.PositionEntry)item4;
               double primaryDistance2 = positionEntry3.getPrimaryDistance();
               if (Double.compare(primaryDistance, primaryDistance2) > 0) {
                  item3 = item4;
                  primaryDistance = primaryDistance2;
               }
            } while (it.hasNext());

            obj = item3;
         }
      }

      obj = (MeleeBandEvaluator.PositionEntry)obj;
      if ((MeleeBandEvaluator.PositionEntry)obj == null) {
         return null;
      } else {
         MeleeBandEvaluator.PositionEntry positionEntry4 = (MeleeBandEvaluator.PositionEntry)obj;
         if (positionEntry != null) {
            MeleeBandEvaluator.PositionEntry positionEntry5 = positionEntry;
            Iterable iterable3 = list4;

            label55: {
               for (Object item2 : iterable3) {
                  MeleeBandEvaluator.PositionEntry positionEntry6 = (MeleeBandEvaluator.PositionEntry)item2;
                  if (positionEntry6.getCount() == positionEntry5.getCount()) {
                     obj = item2;
                     break label55;
                  }
               }

               obj = null;
            }

            obj = (MeleeBandEvaluator.PositionEntry)obj;
            if ((MeleeBandEvaluator.PositionEntry)obj != null) {
               MeleeBandEvaluator.PositionEntry positionEntry7 = (MeleeBandEvaluator.PositionEntry)obj;
               return positionEntry4.getPrimaryDistance() < positionEntry7.getPrimaryDistance() - 1.5 ? positionEntry4 : positionEntry7;
            }
         }

         return positionEntry4;
      }
   }

   public static final class PositionEntry {
      public final int count;
      public final Vec3 position;
      public final double distance;
      public final boolean enabled;
      public final double primaryDistance;

      public PositionEntry(int count2, Vec3 position2, double distance2, boolean enabled2, double primaryDistance2) {
         this.count = count2;
         this.position = position2;
         this.distance = distance2;
         this.enabled = enabled2;
         this.primaryDistance = primaryDistance2;
      }

      public final int getCount() {
         return this.count;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final double getPrimaryDistance() {
         return this.primaryDistance;
      }
   }


   public static final class PrimaryPositionEntry {
      public final int count;
      public final Vec3 position;
      public final double distance;
      public final boolean enabled;

      public PrimaryPositionEntry(int count2, Vec3 position2, double distance2, boolean enabled2) {
         this.count = count2;
         this.position = position2;
         this.distance = distance2;
         this.enabled = enabled2;
      }

      public final int getCount() {
         return this.count;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }
   }
}
