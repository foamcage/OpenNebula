package zip.nebula.client.feature.combat.crimson.rescue;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.IntRange;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.feature.combat.core.GuardState;
public final class RescueGuardStealthSolver {
   public static final RescueGuardStealthSolver INSTANCE = new RescueGuardStealthSolver();
   public static final double THRESHOLD = Math.cos(Math.toRadians(32.0));
   public static final LinkedHashMap orderedMap = new LinkedHashMap();
   public static int counter;
   public static final StateLogger rescueGuards = new StateLogger("Rescue Guards");

   public final LinkedHashMap getOrderedMap() {
      return orderedMap;
   }

   public final void resetGuardStealth() {
      orderedMap.clear();
      rescueGuards.reset();
   }

   public final void updateGuardStealth() {
      Iterable values = orderedMap.values();

      for (Object item : values) {
         RescueGuardTracker rescueGuardTracker = (RescueGuardTracker)item;
         rescueGuardTracker.resetRescueGuard();
      }
   }

   public final void updateGuardStealthNow() {
      HashSet set = new HashSet();

      for (Entity entity : ((Iterable<Entity>)(KotlinResultUtils.iterable(MobHeadTextureUtil.getSequence())))) {
         if (entity instanceof Player
            && entity != MinecraftAccessor.getPlayer()
            && !MobHeadTextureUtil.matchesPlayerPrimary((Player)entity)
            && Objects.equals(BuiltInRegistries.ITEM.getKey(((Player)entity).getItemBySlot(EquipmentSlot.HEAD).getItem()).getPath(), "black_banner")
            && Objects.equals(((Player)entity).getMainHandItem().getItem(), Items.WOODEN_SWORD)) {
            set.add(((Player)entity).getId());
            GuardState guardState = new GuardState(((Player)entity).getX(), ((Player)entity).getY(), ((Player)entity).getZ(), ((Player)entity).yHeadRot);
            Map map = orderedMap;
            Integer id = ((Player)entity).getId();
            Object obj = map.get(id);
            Object item9;
            if (obj == null) {
               RescueGuardTracker rescueGuardTracker = new RescueGuardTracker(((Player)entity).getId(), guardState);
               map.put(id, rescueGuardTracker);
               item9 = rescueGuardTracker;
            } else {
               item9 = obj;
            }

            ((RescueGuardTracker)item9).setGuardState(guardState);
         }
      }

      Iterable values = orderedMap.values();

      for (Object item : values) {
         RescueGuardTracker rescueGuardTracker2 = (RescueGuardTracker)item;
         if (!set.contains(rescueGuardTracker2.getX())) {
            rescueGuardTracker2.updateRescueGuard();
         }
      }

      counter++;
      if (counter % 20 == 0) {
         values = orderedMap.values();

         for (Object item2 : values) {
            RescueGuardTracker rescueGuardTracker3 = (RescueGuardTracker)item2;
            rescueGuardTracker3.updateRescueGuardSafe();
         }

         StateLogger stateLogger = rescueGuards;
         int count = orderedMap.size();
         int count2 = set.size();
         values = orderedMap.values();
         int idx = count2;
         int index = count;
         StateLogger stateLogger2 = stateLogger;
         Collection list = new ArrayList();

         for (Object item3 : values) {
            RescueGuardTracker rescueGuardTracker4 = (RescueGuardTracker)item3;
            if (rescueGuardTracker4.shouldRescueGuard()) {
               list.add(item3);
            }
         }

         List list2 = (List)list;
         values = list2;
         list = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));

         for (Object item4 : values) {
            RescueGuardTracker rescueGuardTracker5 = (RescueGuardTracker)item4;
            list.add(rescueGuardTracker5.getX());
         }

         list2 = (List)list;
         values = orderedMap.values();
         list = new ArrayList();

         for (Object item5 : values) {
            RescueGuardTracker rescueGuardTracker6 = (RescueGuardTracker)item5;
            if (rescueGuardTracker6.shouldRescueGuardNow() && !rescueGuardTracker6.shouldRescueGuard()) {
               list.add(item5);
            }
         }

         List list3 = (List)list;
         values = list3;
         list = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));

         for (Object item6 : values) {
            RescueGuardTracker rescueGuardTracker7 = (RescueGuardTracker)item6;
            list.add(rescueGuardTracker7.getX());
         }

         list3 = (List)list;
         values = orderedMap.values();
         list = new ArrayList();

         for (Object item7 : values) {
            RescueGuardTracker rescueGuardTracker8 = (RescueGuardTracker)item7;
            if ((rescueGuardTracker8.shouldRescueGuard() || rescueGuardTracker8.shouldRescueGuardNow()) && rescueGuardTracker8.getCount() == null) {
               list.add(item7);
            }
         }

         List list4 = (List)list;
         values = list4;
         list = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));

         for (Object item8 : values) {
            RescueGuardTracker rescueGuardTracker9 = (RescueGuardTracker)item8;
            list.add(rescueGuardTracker9.getX());
         }

         list4 = (List)list;
         stateLogger2.log(index + " guards, " + idx + " in sight. Walking: " + list2 + ", turning: " + list3 + ", rounds not known yet: " + list4);
      }
   }

   public final boolean computeGuardState(GuardState guardState, Vec3 vec, double doubleVal) {
      return vec.distanceToSqr(guardState.getX(), guardState.getY(), guardState.getZ()) <= doubleVal * doubleVal;
   }

   public final boolean canGuardState(GuardState guardState, Vec3 vec, double doubleVal, double doubleVal2) {
      Vec3 vec2 = new Vec3(guardState.getX(), guardState.getY() + 1.62, guardState.getZ());
      Vec3 vec3 = vec.add(0.0, 1.5, 0.0);
      Vec3 vec4 = vec3.subtract(vec2);
      double count = vec4.length();
      if (!(count > doubleVal) && !(count < 0.001)) {
         double value = Math.toRadians((double)guardState.getYaw());
         return !((-Math.sin(value) * vec4.x + Math.cos(value) * vec4.z) / count < doubleVal2) && (this.isPosition(vec2, vec3) || this.isPosition(vec2, vec.add(0.0, 0.9, 0.0)));
      } else {
         return false;
      }
   }

   private boolean isPosition(Vec3 vec, Vec3 vec2) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return false;
      } else {
         ClientLevel level2 = level;
         return level2.clip(new ClipContext(vec, vec2, Block.COLLIDER, Fluid.NONE, MinecraftAccessor.getPlayer())).getType()
            == HitResult.Type.MISS;
      }
   }

   public final String formatHeard(GuardState guardState, Vec3 vec, boolean flag) {
      return this.computeGuardState(guardState, vec, (flag ? 3.0 : 5.0) + 0.75) ? "heard" : (this.canGuardState(guardState, vec, 10.75, THRESHOLD) ? "seen" : null);
   }

   public final List collectItems(RescueGuardTracker rescueGuardTracker, double doubleVal, Set set) {
      Iterable collection = rescueGuardTracker.getCollection();
      Collection list = new ArrayList();

      for (Object item : collection) {
         GuardState guardState = (GuardState)item;
         if (!rescueGuardTracker.getVisitedSet().contains(guardState)) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      if (list2.isEmpty() && rescueGuardTracker.getSecondaryThreshold() == doubleVal) {
         return rescueGuardTracker.getItems();
      } else {
         collection = list2;

         for (Object item2 : collection) {
            GuardState guardState2 = (GuardState)item2;
            INSTANCE.handleGuardState(guardState2, rescueGuardTracker.getActiveVisitedSet());
         }

         CollectionsKt.addAll(rescueGuardTracker.getVisitedSet(), list2);
         rescueGuardTracker.setSecondaryThreshold(doubleVal);
         ArrayList list3 = new ArrayList();
         Iterable visitedSet = rescueGuardTracker.getVisitedSet();
         Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(visitedSet, 10));

         for (Object item3 : visitedSet) {
            GuardState guardState3 = (GuardState)item3;
            list4.add(guardState3.getPosition());
         }

         Iterable iterable = CollectionsKt.distinct((List)list4);

         for (Object item4 : iterable) {
            Vec3 vec = (Vec3)item4;
            list3.add(new SpatialRegion.Sphere(vec, doubleVal));
         }

         Collection collection2 = list3;
         Iterable activeVisitedSet = rescueGuardTracker.getActiveVisitedSet();
         list = new HashSet();

         for (Object item5 : activeVisitedSet) {
            BlockPos pos = (BlockPos)item5;
            if (!set.contains(pos)) {
               list.add(item5);
            }
         }

         CollectionsKt.addAll(collection2, this.collectItems((Set)list));
         rescueGuardTracker.setItems(list3);
         int x = rescueGuardTracker.getX();
         int count = rescueGuardTracker.getVisitedSet().size();
         int count2 = rescueGuardTracker.getActiveVisitedSet().size();
         int count3 = list3.size();
         int idx = count2;
         int index = count;
         int index2 = x;
         NebulaChatLogger.logText("Rescue Guards", "Guard " + index2 + ": " + index + " states, " + idx + " blocks in sight, " + count3 + " areas");
         return list3;
      }
   }

   private void handleGuardState(GuardState guardState, HashSet set) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         ClientLevel level2 = level;
         double value = 10.75;
         MutableBlockPos mutableBlockPos = new MutableBlockPos();
         int idx = (int)Math.floor(guardState.getX() - value);
         int index = (int)Math.floor(guardState.getX() + value);
         for (; idx <= index; idx++) {
               int index2 = (int)Math.floor(guardState.getZ() - value);
               int index3 = (int)Math.floor(guardState.getZ() + value);
               for (; index2 <= index3; index2++) {
                     int index4 = (int)Math.floor(guardState.getY()) - 6;
                     int index5 = (int)Math.floor(guardState.getY()) + 8;
                     for (; index4 <= index5; index4++) {
                           mutableBlockPos.set(idx, index4, index2);
                           if (!set.contains(mutableBlockPos)
                              && level2.getBlockState(mutableBlockPos).getCollisionShape(level2, mutableBlockPos).isEmpty()
                              && this.canGuardState(guardState, Vec3.atBottomCenterOf(mutableBlockPos), value, THRESHOLD)) {
                              set.add(mutableBlockPos.immutable());
                           }

                     }

               }

         }
      }
   }

   private List collectItems(Set set) {
      HashMap map = new HashMap();
      Iterable iterable = set;
      Map map2 = new LinkedHashMap();

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         Pair pair2 = TuplesKt.to(pos.getX(), pos.getZ());
         Object obj = map2.get(pair2);
         Object item4;
         if (obj == null) {
            List list = new ArrayList();
            map2.put(pair2, list);
            item4 = list;
         } else {
            item4 = obj;
         }

         List list2 = (List)item4;
         list2.add(item);
      }


      for (Entry entry : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
         Pair key = (Pair)entry.getKey();
         List value = (List)entry.getValue();
         Iterable iterable2 = value;
         Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item2 : iterable2) {
            BlockPos pos2 = (BlockPos)item2;
            list3.add(pos2.getY());
         }

         List list4 = CollectionsKt.sorted((List)list3);
         IntRef intRef = new IntRef();
         intRef.element = ((Number)CollectionsKt.first(list4)).intValue();
         Iterable iterable3 = list4;
         int idx = 0;

         for (Object item3 : iterable3) {
            int index = idx++;
            if (index < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            int index2 = ((Number)item3).intValue();
            if (index == CollectionsKt.getLastIndex(list4) || ((Number)list4.get(index + 1)).intValue() != index2 + 1) {
               Map map3 = map;
               Pair pair3 = TuplesKt.to(intRef.element, index2);
               Object item5 = map3.get(pair3);
               Object item6;
               if (item5 == null) {
                  HashSet set2 = new HashSet();
                  map3.put(pair3, set2);
                  item6 = set2;
               } else {
                  item6 = (IntRef)item5;
               }

               ((Collection)item6).add(key);
               item6 = intRef;
               int index3 = index + 1;
               Object item7;
               if ((0 <= index3) && (index3 < list4.size())) {
                  item7 = list4.get(index3);
               } else {
                  item7 = index2;
                  item6 = intRef;
               }

               ((IntRef) item6).element = ((Number)item7).intValue();
            }
         }
      }

      ArrayList list5 = new ArrayList();
      Map map4 = map;

      for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map4.entrySet()))) {
         Pair key2 = (Pair)entry2.getKey();
         HashSet value2 = (HashSet)entry2.getValue();

         while (!value2.isEmpty()) {
            Iterable iterable4 = value2;
            Function1[] callbacks = new Function1[]{((kotlin.jvm.functions.Function1) pair -> RescueGuardStealthSolver.resolveComparable((kotlin.Pair) pair)), ((kotlin.jvm.functions.Function1) pair -> RescueGuardStealthSolver.resolveComparableNow((kotlin.Pair) pair))};
            Pair pair4 = (Pair)CollectionsKt.minWithOrThrow(iterable4, ComparisonsKt.compareBy(callbacks));
            int index4 = ((Number)pair4.component1()).intValue();
            int index5 = ((Number)pair4.component2()).intValue();
            int index6 = index4;

            while (value2.contains(TuplesKt.to(index6 + 1, index5))) {
               index6++;
            }

            int index7 = 0;
            index7 = index5;

            while (true) {
               Iterable intRange = new IntRange(index4, index6);
               int index8 = 0;
               boolean matched;
               if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
                  matched = true;
               } else {
                  Iterator it = intRange.iterator();

                  matched = true;
                  while (it.hasNext()) {

                     int index9 = ((IntIterator)it).nextInt();
                     if (!value2.contains(TuplesKt.to(index9, index7 + 1))) {
                        matched = false;
                        break;
                     }
                  }
               }

               if (!matched) {
                  int index10 = index4;
                  index8 = index6;
                  for (; index10 <= index8; index10++) {
                        int index11 = index5;
                        int index12 = index7;
                        for (; index11 <= index12; index11++) {
                              value2.remove(TuplesKt.to(index10, index11));
                                                      }

                                          }

                  list5.add(
                     new SpatialRegion.Box(
                        new AABB(
                           (double)index4,
                           (double)((Number)key2.getFirst()).intValue(),
                           (double)index5,
                           (double)index6 + 1.0,
                           ((Number)key2.getSecond()).doubleValue() + 1.0,
                           (double)index7 + 1.0
                        )
                     )
                  );
                  break;
               }

               index7++;
            }
         }
      }

      return list5;
   }

   public static final Comparable resolveComparable(Pair pair) {
      return (Comparable)pair.getFirst();
   }

   public static final Comparable resolveComparableNow(Pair pair) {
      return (Comparable)pair.getSecond();
   }
}
