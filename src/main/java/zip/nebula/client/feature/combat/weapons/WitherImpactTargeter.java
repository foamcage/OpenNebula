package zip.nebula.client.feature.combat.weapons;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationTimingCalculator;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.core.WitherImpactController;
public final class WitherImpactTargeter {
   public final WitherImpactController.WitherImpactWeaponSettings entry;
   public final Function2 biHandler;
   public WitherImpactTargeter.PositionState secondaryEntry;
   public WitherImpactTargeter.SecondaryPositionState altEntry;
   public final HashMap lookupMap;
   public int count;
   public boolean enabled;
   public static final int secondaryCount;
   public static final List items;
   public static final List secondaryItems;
   public static final float[] factorArray;
   public static final float[] secondaryFactorArray;

   public final void updateSecondaryEntry() {
      this.secondaryEntry = null;
      this.altEntry = null;
      this.enabled = false;
   }

   private Pair resolvePair(WitherImpactTargeter.PositionState positionState, double doubleVal) {
      Iterable items2 = positionState.getItems();
      Collection list = new ArrayList();

      for (Object item : items2) {
         LivingEntity livingEntity = (LivingEntity)item;
         if (livingEntity.position().distanceToSqr(positionState.getSecondaryPosition()) <= doubleVal * doubleVal) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      if (list2.isEmpty()) {
         return null;
      } else {
         Vec3 secondaryPosition = positionState.getSecondaryPosition();

         for (LivingEntity livingEntity2 : ((Iterable<LivingEntity>)(list2))) {
            secondaryPosition = secondaryPosition.add(livingEntity2.position());
         }

         return TuplesKt.to(secondaryPosition.scale(1.0 / (double)(list2.size() + 1)), list2.size());
      }
   }

   private static final void updateCount(
      WitherImpactTargeter witherImpactTargeter, WitherImpactTargeter.SecondaryPositionState secondaryPositionState, Vec3 vec, Vec3 vec2, WitherImpactTargeter.PositionState positionState, ArrayList list, int idx, String str, Rotation rotation, float floatVal
   ) {
      int index = witherImpactTargeter.count++;
      boolean flag = (secondaryPositionState != null ? secondaryPositionState.getEntry() : null) == WitherImpactTargeter.ImpactKind.IMPACT && secondaryPositionState.getCount() == idx;
      Vec3 vec3 = witherImpactTargeter.resolveSecondaryEntry(rotation, WitherImpactTargeter.ImpactKind.IMPACT, vec);
      String text2 = witherImpactTargeter.computeDistance(vec, vec3, vec2, positionState.isEnabled(), flag);
      if (text2 != null) {
         witherImpactTargeter.lookupMap.merge(text2, 1, ((java.util.function.BiFunction) (arg, obj) -> WitherImpactTargeter.resolveCount(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
      } else {
         boolean matched = witherImpactTargeter.canHandlePosition(vec, vec3);
         Iterable items2 = positionState.getItems();
         byte sizeDp = 1;
         int index2;
         if (items2 instanceof Collection && ((Collection)items2).isEmpty()) {
            index2 = 0;
         } else {
            int index3 = 0;

            for (Object item : items2) {
               LivingEntity livingEntity = (LivingEntity)item;
               if (livingEntity.position().distanceToSqr(vec3) <= witherImpactTargeter.entry.getExplosionRadius() * witherImpactTargeter.entry.getExplosionRadius()) {
                  if (++index3 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            index2 = index3;
         }

         int index4 = index2;
         int index5 = sizeDp + index4;
         double value = matched ? witherImpactTargeter.entry.getCloseRangeThreshold() : witherImpactTargeter.entry.getExplosionRadius();
         double value2 = (double)(floatVal / 20.0F)
            + (matched ? (double)RotationTimingCalculator.INSTANCE.getFactor() + 2.0 : 0.0)
            - 3.0 * (double)(index5 - 1)
            + 1.0 * vec3.distanceTo(vec2) / value;
         list.add(new WitherImpactTargeter.SecondaryPositionState(WitherImpactTargeter.ImpactKind.IMPACT, idx, str, rotation, vec3, matched, index5, value2));
      }
   }

   public static Vec3 invokeWithDefaults(WitherImpactTargeter witherImpactTargeter, Vec3 vec, Rotation rotation, WitherImpactTargeter.PositionState positionState, int idx, boolean flag, int index, Object obj) {
      if ((index & 16) != 0) {
         flag = false;
      }

      return witherImpactTargeter.resolvePosition(vec, rotation, positionState, idx, flag);
   }

   public final boolean shouldSecondaryEntry(Rotation rotation, WitherImpactTargeter.ImpactKind impactKind, Vec3 vec) {
      if (this.secondaryEntry == null) {
         return false;
      } else {
         WitherImpactTargeter.PositionState secondaryEntry2 = this.secondaryEntry;

         return switch (impactKind) {
            case IMPACT -> this.computeDistance(vec, this.resolveSecondaryEntry(rotation, impactKind, vec), secondaryEntry2.getSecondaryPosition(), secondaryEntry2.isEnabled(), true) == null;
            case HOP -> {
               Integer count2 = secondaryEntry2.getCount();
               Vec3 vec2;
               if (count2 != null) {
                  int idx = count2.intValue();
                  vec2 = invokeWithDefaults(this, vec, rotation, secondaryEntry2, idx, false, 16, null);
               } else {
                  vec2 = null;
               }

               yield vec2 != null;
            }
            default -> throw new NoWhenBranchMatchedException();
         };
      }
   }

   private String computeDistance(Vec3 vec, Vec3 vec2, Vec3 vec3, boolean flag, boolean flag2) {
      double value = flag2 && vec2.distanceTo(vec) <= 1.5 ? this.entry.getExplosionRadius() : this.entry.getCloseRangeThreshold();
      if (vec2.distanceToSqr(vec3) > value * value) {
         return "far";
      } else if (!this.canHandlePosition(vec, vec2)) {
         return null;
      } else {
         return flag ? "moves" : (String)this.biHandler.invoke(vec, vec2);
      }
   }

   private static final void computeDistance(
      Vec3 vec,
      Rotation rotation,
      WitherImpactTargeter witherImpactTargeter,
      WitherImpactTargeter.SecondaryPositionState secondaryPositionState,
      Vec3 vec2,
      Vec3 vec3,
      WitherImpactTargeter.PositionState positionState,
      ArrayList list,
      int idx,
      String str,
      Vec3 vec4
   ) {
      if (!(vec4.distanceToSqr(vec) < 0.01)) {
         Rotation rotation2 = Rotation.COMPANION.resolveRotationSecondary(vec4, vec);
         updateCount(witherImpactTargeter, secondaryPositionState, vec2, vec3, positionState, list, idx, str, rotation2, rotation.computeDistance(rotation2));
      }
   }


   private Vec3 resolvePosition(Vec3 vec, Rotation rotation, WitherImpactTargeter.PositionState positionState, int idx, boolean flag) {
      Vec3 vec2 = NativePathfinderBridge.INSTANCE.raycastTeleportPoint(vec, 1.62, rotation, idx);
      if (vec2 == null) {
         return resolveLookupMap(flag, this, "refused");
      } else {
         Vec3 vec3 = vec2;
         if (vec3.distanceTo(vec) <= 1.5) {
            return resolveLookupMap(flag, this, "short");
         } else {
            String str = (String)this.biHandler.invoke(vec, vec3);
            if (str != null) {
               return resolveLookupMap(flag, this, str);
            } else {
               double value = vec.distanceTo(positionState.getSecondaryPosition()) - vec3.distanceTo(positionState.getSecondaryPosition());
               return value < 0.6 * (double)idx && !this.computeDistance(vec3, positionState.getEntry().getEntity(), positionState.getSecondaryPosition())
                  ? resolveLookupMap(flag, this, "no gain")
                  : vec3;
            }
         }
      }
   }

   private void updateEntry(WitherImpactTargeter.PositionState positionState, WitherImpactTargeter.SecondaryPositionState secondaryPositionState, WitherImpactTargeter.SecondaryPositionState secondaryPositionState2, Rotation rotation, long longVal) {
      String str = null;
      double value = NebulaRuntime.computeDistance(positionState.getPosition().distanceTo(positionState.getSecondaryPosition()), 1);
      int count2 = this.count;
      int idx = CollectionsKt.sumOfInt(this.lookupMap.values());
      String text3 = this.lookupMap.isEmpty()
         ? ""
         : " ("
            + KotlinStdlib.joinToString(this.lookupMap.entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> WitherImpactTargeter.resolveText((java.util.Map.Entry) entry)), 31)
            + ")";
      double value2 = NebulaRuntime.computeDistance((double)(System.nanoTime() - longVal) / 1000000.0, 2);
      String text4 = text3;
      int index = idx;
      String text5 = count2 + " tried, " + index + " rejected" + text4 + ", " + value2 + " ms";
      if (secondaryPositionState2 == null) {
         if (!this.enabled) {
            NebulaChatLogger.logText("Wither Impact", "No cast from here (d=" + value + "), " + text5);
         }

         this.enabled = true;
      } else {
         this.enabled = false;
         if (secondaryPositionState == null || secondaryPositionState.getEntry() != secondaryPositionState2.getEntry() || secondaryPositionState.getCount() != secondaryPositionState2.getCount()) {
            label44: {
               if (secondaryPositionState != null) {
                  double value3 = NebulaRuntime.computeDistance(secondaryPositionState.getAmount(), 1);
                  String text = secondaryPositionState.getText();
                  str = " (was " + text + " " + value3 + ")";
                  if (" (was " + text + " " + value3 + ")" != null) {
                     break label44;
                  }
               }

               str = "";
            }

            String text6 = str;
            String text7;
            if (secondaryPositionState2.getEntry() == WitherImpactTargeter.ImpactKind.HOP) {
               double value4 = NebulaRuntime.computeDistance(secondaryPositionState2.getPosition().distanceTo(positionState.getSecondaryPosition()), 1);
               text7 = "Hop " + value + " -> " + value4 + " from the target";
            } else {
               String text2 = secondaryPositionState2.getText();
               double value5 = NebulaRuntime.computeDistance(secondaryPositionState2.getPosition().distanceTo(positionState.getSecondaryPosition()), 1);
               int secondaryCount2 = secondaryPositionState2.getSecondaryCount();
               double value6 = value5;
               String text8 = text2;
               text7 = "Plan " + text8 + " lands " + value6 + " from the target, " + secondaryCount2 + " mobs";
            }

            String text9 = text7;
            int index2 = (int)rotation.computeDistance(secondaryPositionState2.getRotation());
            double value7 = NebulaRuntime.computeDistance(secondaryPositionState2.getAmount(), 1);
            int index3 = index2;
            NebulaChatLogger.logText("Wither Impact", text9 + ", turn " + index3 + ", score " + value7 + text6 + ", " + text5);
         }
      }
   }

   private List resolveItems(WitherImpactTargeter.PositionState positionState, int idx, Rotation rotation) {
      Vec3 position = positionState.getPosition();
      Vec3 secondaryPosition = positionState.getSecondaryPosition();
      LivingEntity entity = positionState.getEntry().getEntity();
      Vec3 vec = position.add(0.0, 1.62, 0.0);
      Rotation rotation2 = Rotation.COMPANION.resolveRotationSecondary(secondaryPosition.add(0.0, (double)entity.getEyeHeight(), 0.0), vec);
      ArrayList list = new ArrayList();
      int index = 0;
      float[] floatVals = factorArray;
      int index2 = 0;

      for (int i = floatVals.length; index2 < i; index2++) {
         float amount2 = floatVals[index2];
         float[] floatVals2 = secondaryFactorArray;
         int index3 = 0;

         for (int j = floatVals2.length; index3 < j; index3++) {
            float amount3 = floatVals2[index3];
            int index4 = index++;
            int index5 = this.count++;
            Rotation rotation3 = new Rotation(rotation2.getYaw() + amount3, RangesKt.coerceIn(rotation2.getPitch() + amount2, -90.0F, 90.0F));
            Vec3 vec2 = this.resolvePosition(position, rotation3, positionState, idx, true);
            if (vec2 != null) {
               Vec3 vec3 = vec2;
               boolean flag = this.computeDistance(vec3, entity, secondaryPosition);
               double value = (double)(rotation.computeDistance(rotation3) / 20.0F) + vec3.distanceTo(secondaryPosition) * 2.0 + (flag ? 0.0 : 5.0);
               list.add(new WitherImpactTargeter.SecondaryPositionState(WitherImpactTargeter.ImpactKind.HOP, index4, "HOP", rotation3, vec3, true, 0, value));
            }
         }
      }

      return list;
   }

   private List resolveItemsAlt(WitherImpactTargeter.PositionState positionState, WitherImpactTargeter.SecondaryPositionState secondaryPositionState, Rotation rotation) {
      Vec3 position = positionState.getPosition();
      Vec3 secondaryPosition = positionState.getSecondaryPosition();
      LivingEntity entity = positionState.getEntry().getEntity();
      Vec3 vec = position.add(0.0, 1.62, 0.0);
      ArrayList list = new ArrayList();
      double value = this.entry.getTeleportDistance() + this.entry.getExplosionRadius() + 1.0;
      if (position.distanceToSqr(secondaryPosition) > value * value) {
         return list;
      } else {
         Rotation rotation2 = new Rotation((double)rotation.getYaw(), this.entry.getDownPitch() + (double)1.5F);
         updateCount(this, secondaryPositionState, position, secondaryPosition, positionState, list, 0, "DOWN", rotation2, Math.abs(rotation2.getPitch() - rotation.getPitch()));
         computeDistance(vec, rotation, this, secondaryPositionState, position, secondaryPosition, positionState, list, 1, "FEET", secondaryPosition);
         Iterable iterable = items;
         int idx = 0;

         for (Object item : iterable) {
            int index = idx++;
            if (index < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            Pair pair = (Pair)item;
            String str = (String)pair.component1();
            double value2 = ((Number)pair.component2()).doubleValue();
            computeDistance(vec, rotation, this, secondaryPositionState, position, secondaryPosition, positionState, list, 10 + index, str, secondaryPosition.add(0.0, (double)entity.getBbHeight() * value2, 0.0));
         }

         computeDistance(vec, rotation, this, secondaryPositionState, position, secondaryPosition, positionState, list, 2, "EYES", secondaryPosition.add(0.0, (double)entity.getEyeHeight(), 0.0));

         for (LivingEntity livingEntity : ((Iterable<LivingEntity>)(CollectionsKt.take(positionState.getItems(), 8)))) {
            computeDistance(vec, rotation, this, secondaryPositionState, position, secondaryPosition, positionState, list, 100 + livingEntity.getId() * 2, "MOB", livingEntity.position());
            computeDistance(vec, rotation, this, secondaryPositionState, position, secondaryPosition, positionState, list, 100 + livingEntity.getId() * 2 + 1, "BETWEEN", secondaryPosition.lerp(livingEntity.position(), 0.5));
         }

         Pair pair2 = this.resolvePair(positionState, this.entry.getExplosionRadius());
         Pair pair3 = this.resolvePair(positionState, this.entry.getExplosionRadius() + this.entry.getCloseRangeThreshold());
         if (pair2 != null) {
            computeDistance(vec, rotation, this, secondaryPositionState, position, secondaryPosition, positionState, list, 20, "CLUSTER", (Vec3)pair2.getFirst());
         }

         if (pair3 != null) {
            Pair pair4 = (!(pair2 != null) || (((Number)pair3.getSecond()).intValue() != ((Number)pair2.getSecond()).intValue())) ? pair3 : null;
            if (pair4 != null) {
               Pair pair5 = pair4;
               computeDistance(vec, rotation, this, secondaryPositionState, position, secondaryPosition, positionState, list, 21, "GROUP", (Vec3)pair5.getFirst());
            }
         }

         return list;
      }
   }

   public static final Integer resolveCount(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   public WitherImpactTargeter(WitherImpactController.WitherImpactWeaponSettings entry2, Function2 biHandler2) {
      this.entry = entry2;
      this.biHandler = biHandler2;
      this.lookupMap = new HashMap();
   }

   static {

      secondaryCount = 8;
      Pair[] pairs = new Pair[]{TuplesKt.to("BODY", 0.55), TuplesKt.to("HIGH", 0.85), TuplesKt.to("LOW", 0.25)};
      items = CollectionsKt.listOf(pairs);
      Double[] doubleVals = new Double[]{0.55, 0.0, 0.85};
      secondaryItems = CollectionsKt.listOf(doubleVals);
      float[] floatVals = new float[]{0.0F, -5.0F, -10.0F};
      factorArray = floatVals;
      float[] floatVals2 = new float[]{0.0F, -10.0F, 10.0F};
      secondaryFactorArray = floatVals2;
   }

   public final Vec3 resolveSecondaryEntry(Rotation rotation, WitherImpactTargeter.ImpactKind impactKind, Vec3 vec) {
      int idx;
      if (impactKind == WitherImpactTargeter.ImpactKind.HOP) {
         if (this.secondaryEntry == null) {
            return vec;
         }

         Integer count2 = this.secondaryEntry.getCount();
         if (count2 == null) {
            return vec;
         }

         idx = count2;
      } else {
         idx = (int)this.entry.getTeleportDistance();
      }

      int index = idx;
      Vec3 vec2 = NativePathfinderBridge.INSTANCE.raycastTeleportPoint(vec, 1.62, rotation, index);
      if (vec2 == null) {
         vec2 = vec;
      }

      return vec2;
   }

   public static final Integer resolveCountSecondary(Function2 block, Object obj, Object obj2) {
      return (Integer)block.invoke(obj, obj2);
   }

   private boolean canHandlePosition(Vec3 vec, Vec3 vec2) {
      return !Objects.equals(BlockPos.containing(vec2), BlockPos.containing(vec));
   }


   public final boolean computeDistance(Vec3 vec, LivingEntity livingEntity, Vec3 vec2) {
      if (vec.distanceToSqr(vec2) <= this.entry.getCloseRangeThreshold() * this.entry.getCloseRangeThreshold()) {
         return true;
      } else {
         Vec3 vec3 = vec.add(0.0, 1.62, 0.0);
         Iterable iterable = secondaryItems;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            for (Object item : iterable) {
               double value = ((Number)item).doubleValue();
               Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(vec2.add(0.0, (double)livingEntity.getBbHeight() * value, 0.0), vec3);
               if (this.computeDistance(vec, this.resolveSecondaryEntry(rotation, WitherImpactTargeter.ImpactKind.IMPACT, vec), vec2, false, false) == null) {
                  return true;
               }
            }

            flag = false;
         }

         return flag;
      }
   }

   public final WitherImpactTargeter.SecondaryPositionState computeSecondaryEntry(WitherImpactTargeter.PositionState secondaryEntry2) {
      long nowNanos = System.nanoTime();
      this.secondaryEntry = secondaryEntry2;
      this.lookupMap.clear();
      this.count = 0;
      WitherImpactTargeter.SecondaryPositionState altEntry2 = this.altEntry;
      Rotation rotationSecondary = Rotation.COMPANION.getRotationSecondary();
      Object count2 = secondaryEntry2.getCount();
      if (count2 != null) {
         Integer intVal = (Integer)count2;
         int idx = intVal.intValue();
         count2 = !secondaryEntry2.isEnabled() ? intVal : null;
      } else {
         count2 = null;
      }

      Integer intVal2 = (Integer)count2;
      Collection collection = this.resolveItemsAlt(secondaryEntry2, altEntry2, rotationSecondary);
      if (collection.isEmpty()) {
         count2 = intVal2 != null ? this.resolveItems(secondaryEntry2, intVal2, rotationSecondary) : CollectionsKt.emptyList();
      } else {
         count2 = collection;
      }

      List list = (List)count2;
      Iterable iterable = list;
      Iterator it = iterable.iterator();
      if (!it.hasNext()) {
         count2 = null;
      } else {
         Object obj = it.next();
         if (!it.hasNext()) {
            count2 = obj;
         } else {
            WitherImpactTargeter.SecondaryPositionState secondaryPositionState = (WitherImpactTargeter.SecondaryPositionState)obj;
            double amount = secondaryPositionState.getAmount();

            do {
               Object item = it.next();
               WitherImpactTargeter.SecondaryPositionState secondaryPositionState2 = (WitherImpactTargeter.SecondaryPositionState)item;
               double amount2 = secondaryPositionState2.getAmount();
               if (Double.compare(amount, amount2) > 0) {
                  obj = item;
                  amount = amount2;
               }
            } while (it.hasNext());

            count2 = obj;
         }
      }

      WitherImpactTargeter.SecondaryPositionState secondaryPositionState3 = (WitherImpactTargeter.SecondaryPositionState)count2;
      WitherImpactTargeter.SecondaryPositionState secondaryPositionState4;
      if (altEntry2 != null) {
         WitherImpactTargeter.SecondaryPositionState secondaryPositionState5 = altEntry2;
         Iterable iterable2 = list;
         Iterator it2 = iterable2.iterator();

         count2 = null;
         while (it2.hasNext()) {

            Object item2 = it2.next();
            WitherImpactTargeter.SecondaryPositionState secondaryPositionState6 = (WitherImpactTargeter.SecondaryPositionState)item2;
            if (secondaryPositionState6.getEntry() == secondaryPositionState5.getEntry() && secondaryPositionState6.getCount() == secondaryPositionState5.getCount()) {
               count2 = item2;
               break;
            }
         }

         secondaryPositionState4 = (WitherImpactTargeter.SecondaryPositionState)count2;
      } else {
         secondaryPositionState4 = null;
      }

      WitherImpactTargeter.SecondaryPositionState secondaryPositionState7 = secondaryPositionState4;
      WitherImpactTargeter.SecondaryPositionState secondaryPositionState8 = secondaryPositionState7 != null && secondaryPositionState3 != null && secondaryPositionState3.getAmount() >= secondaryPositionState7.getAmount() - 1.5 ? secondaryPositionState7 : secondaryPositionState3;
      this.updateEntry(secondaryEntry2, altEntry2, secondaryPositionState8, rotationSecondary, nowNanos);
      this.altEntry = secondaryPositionState8;
      return secondaryPositionState8;
   }

   public static final CharSequence resolveText(Entry entry2) {
      return entry2.getKey() + " " + entry2.getValue();
   }

   private static final Vec3 resolveLookupMap(boolean flag, WitherImpactTargeter witherImpactTargeter, String str) {
      if (flag) {
         witherImpactTargeter.lookupMap.merge(str, 1, ((java.util.function.BiFunction) (arg, obj) -> WitherImpactTargeter.resolveCountSecondary(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
      }

      return null;
   }

   



   public static final class PositionState {
      public final MobMotionTracker entry;
      public final Vec3 position;
      public final Vec3 secondaryPosition;
      public final boolean enabled;
      public final Integer count;
      public final List items;

      public PositionState(MobMotionTracker entry2, Vec3 position2, Vec3 secondaryPosition2, boolean enabled2, Integer count2, List items2) {
         this.entry = entry2;
         this.position = position2;
         this.secondaryPosition = secondaryPosition2;
         this.enabled = enabled2;
         this.count = count2;
         this.items = items2;
      }

      public final MobMotionTracker getEntry() {
         return this.entry;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final Vec3 getSecondaryPosition() {
         return this.secondaryPosition;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final Integer getCount() {
         return this.count;
      }

      public final List getItems() {
         return this.items;
      }
   }

   public static enum ImpactKind {
      IMPACT,
      HOP;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


   public static final class SecondaryPositionState {
      public final WitherImpactTargeter.ImpactKind entry;
      public final int count;
      public final String text;
      public final Rotation rotation;
      public final Vec3 position;
      public final boolean enabled;
      public final int secondaryCount;
      public final double amount;
      public final boolean secondaryEnabled;

      public SecondaryPositionState(WitherImpactTargeter.ImpactKind entry2, int count2, String text2, Rotation rotation2, Vec3 position2, boolean enabled2, int secondaryCount2, double amount2) {
         super();
         this.entry = entry2;
         this.count = count2;
         this.text = text2;
         this.rotation = rotation2;
         this.position = position2;
         this.enabled = enabled2;
         this.secondaryCount = secondaryCount2;
         this.amount = amount2;
         this.secondaryEnabled = this.entry == WitherImpactTargeter.ImpactKind.IMPACT && this.count == 0;
      }

      public final WitherImpactTargeter.ImpactKind getEntry() {
         return this.entry;
      }

      public final int getCount() {
         return this.count;
      }

      public final String getText() {
         return this.text;
      }

      public final Rotation getRotation() {
         return this.rotation;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      public final double getAmount() {
         return this.amount;
      }

      public final boolean isSecondaryEnabled() {
         return this.secondaryEnabled;
      }
   }
}
