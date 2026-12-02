package zip.nebula.client.feature.combat.weapons;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.SortedMap;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.hunting.MobMotionTracker;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
public final class MeleeJumpAttackPlanner {
   public final Function1 transformCallback;
   public final Function1 primaryTransformCallback;
   public MeleeJumpAttackPlanner.InPlace nestedState;
   public WalkPathExecutor.Controls stateValue;
   public int count;
   public boolean enabled;
   public int primaryCount;
   public double distance;
   public String text;
   public final SortedMap sortedMap;
   public static final List items;
   public static final List primaryItems;
   public static final List secondaryItems;
   public static final double DISTANCE = Math.cos(Math.toRadians(30.0));

   private void logText(String str, String str2) {
      if (!Objects.equals(str, this.text)) {
         this.text = str;
         NebulaChatLogger.logText("Melee Combat", str2);
      }
   }

   public final WalkPathExecutor.Controls resolveTargetEntity(LivingEntity livingEntity, MobMotionTracker mobMotionTracker, double doubleVal) {
      if (this.nestedState == null) {
         return null;
      } else {
         MeleeJumpAttackPlanner.InPlace nestedState2 = this.nestedState;
         int idx = this.count++;
         if (RotationController.INSTANCE.isEnabled()) {
            idx = this.primaryCount++;
         }

         if (!MinecraftAccessor.getPlayer().onGround() && this.count < 36) {
            if (this.count % 2 == 0 && !this.enabled) {
               this.processTarget(nestedState2, livingEntity, mobMotionTracker, doubleVal - 0.1);
            }

            WalkPathExecutor.Controls stateValue2 = this.stateValue;
            if (this.stateValue == null) {
               stateValue2 = nestedState2.resolveCount(this.count);
            }

            return stateValue2;
         } else {
            String str;
            if (this.count == 1) {
               str = "Jump " + nestedState2.getText() + " didn't leave the ground";
            } else {
               str = nestedState2.getText();
               String text2 = this.enabled ? "clicked the target" : "no click on the target";
               int primaryCount2 = this.primaryCount;
               int count2 = this.count;
               String text3 = str;
               str = "Jump " + text3 + " over after " + count2 + "t, view on it for " + primaryCount2 + "t, " + text2;
            }

            NebulaChatLogger.logText("Melee Combat", str);
            this.nestedState = null;
            this.stateValue = null;
            return null;
         }
      }
   }

   public static WalkPathExecutor.Controls invokeWithDefaults(MeleeJumpAttackPlanner meleeJumpAttackPlanner, String str, String str2, int idx, Object obj) {
      if ((idx & 2) != 0) {
         str2 = null;
      }

      return meleeJumpAttackPlanner.resolveText(str, str2);
   }

   public final void resetState() {
      this.nestedState = null;
      this.stateValue = null;
      this.count = 0;
      this.enabled = false;
      this.primaryCount = 0;
      this.distance = ((Number)CollectionsKt.first(secondaryItems)).doubleValue();
      this.text = null;
   }

   private int resolveCount(PlayerPhysicsSimulator playerPhysicsSimulator, LivingEntity livingEntity, MobMotionTracker mobMotionTracker, double doubleVal, Function1 callback) {
      ClientLevel level = MinecraftAccessor.getLevel();
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
      AABB boundingBox = livingEntity.getBoundingBox();
      double value = doubleVal * doubleVal;
      int idx = 0;
      int index = 0;

      for (int i = 36 - this.count; index < i; index++) {
         ((WalkPathExecutor.Controls)callback.invoke(index)).applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         if (!(Boolean)this.primaryTransformCallback.invoke(positionPrimary.getPosition())
            || JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, positionPrimary.getBoundingBox())
            || playerPhysicsSimulator.getDistanceAlternate() - positionPrimary.getDistanceAlternate() > 3.0) {
            return -1;
         }

         if (boundingBox.move(mobMotionTracker.predictDampedOffset((double)index + 1.0)).distanceToSqr(positionPrimary.getPosition().add(0.0, (double)positionPrimary.getFactor(), 0.0)) <= value) {
            idx++;
         }

         if (positionPrimary.isEnabled()) {
            break;
         }
      }

      return idx;
   }

   public final void processTarget() {
      this.enabled = true;
   }

   private List resolveItems(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
      List items2 = SlayerFootworkController.COMPANION.getItems();
      int idx = items2.indexOf(
         SlayerFootworkController.COMPANION
            .resolvePair(
               playerPhysicsSimulator.getFactorAlt(), vec.x - playerPhysicsSimulator.getDistanceSecondary(), vec.z - playerPhysicsSimulator.getDistanceInternal(), new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null)
            )
      );
      boolean flag = WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), vec) > 1.5;
      List listBuilder = CollectionsKt.createListBuilder();
      List list = listBuilder;
      listBuilder.add(new MeleeJumpAttackPlanner.InPlace(0, 0, false, 0));

      for (int i = -1; i < 2; i++) {
         int index = idx + i;
         int count2 = items2.size();
         int index2 = index % count2;
         Pair pair = (Pair)items2.get(index2 + (count2 & ((index2 ^ count2) & (index2 | -index2)) >> 31));
         index = ((Number)pair.component1()).intValue();
         count2 = ((Number)pair.component2()).intValue();
         Iterator it = primaryItems.iterator();

         while (it.hasNext()) {
            int index3 = ((Number)it.next()).intValue();
            list.add(new MeleeJumpAttackPlanner.InPlace(index, count2, false, index3));
            if (index > 0) {
               list.add(new MeleeJumpAttackPlanner.InPlace(index, count2, true, index3));
            }
         }

         if (flag && index > 0) {
            list.add(new MeleeJumpAttackPlanner.InPlace(index, count2, true, 36));
         }
      }

      return CollectionsKt.build(listBuilder);
   }

   private WalkPathExecutor.Controls resolveText(String str, String str2) {
      MeleeJumpAttackPlanner meleeJumpAttackPlanner = this;
      String text2 = str;
      String text3 = str;
      String text4;
      if (str2 != null) {
         String text5 = ", " + str2;
         meleeJumpAttackPlanner = this;
         text2 = str;
         text3 = str;
         text4 = text5;
      } else {
         text4 = null;
      }

      if (text4 == null) {
         text4 = "";
      }

      String text6 = text4;
      String text7 = text3;
      meleeJumpAttackPlanner.logText(text2, "No jump: " + text7 + text6);
      return null;
   }

   private MeleeJumpAttackPlanner.StateData resolveTarget(MeleeJumpAttackPlanner.PositionEntry positionEntry, int idx, LivingEntity livingEntity, List list, double doubleVal) {
      double value = doubleVal * doubleVal;
      AABB boundingBox = livingEntity.getBoundingBox();
      int index = 0;
      int index2 = 0;
      int index3 = 0;
      int index4 = 0;
      int index5 = 0;

      for (int i = positionEntry.getItems().size(); index5 < i; index5++) {
         boolean flag = boundingBox.move((Vec3)list.get(idx + index5 + 1)).distanceToSqr((Vec3)positionEntry.getItems().get(index5)) <= value;
         if (flag) {
            index3++;
         }

         index4 = flag ? index4 + 1 : 0;
         if (index4 > index2) {
            index2 = index4;
            index = index5 - index4 + 1;
         }
      }

      if (index2 < 2) {
         return null;
      } else {
         Iterable iterable = RangesKt.until(index, index + index2);
         int index6;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            index6 = 0;
         } else {
            int index7 = 0;
            Iterator it = iterable.iterator();

            while (it.hasNext()) {
               int index8 = ((IntIterator)it).nextInt();
               if (boundingBox.distanceToSqr((Vec3)positionEntry.getItems().get(index8)) <= value) {
                  if (++index7 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            index6 = index7;
         }

         index5 = index6;
         double value2 = (double)Math.min(index2, 5)
            + 0.5 * (double)Math.min(index3 - index2, 4)
            + (double)Math.min(index5, 5)
            - 0.25 * (double)idx
            - 0.5 * WorldUtils.horizontalDistance(positionEntry.getPosition(), livingEntity.position());
         return new MeleeJumpAttackPlanner.StateData(positionEntry, idx, index, index2, index3, index5, value2);
      }
   }

   private PlayerPhysicsSimulator resolvePosition(PlayerPhysicsSimulator playerPhysicsSimulator, WalkPathExecutor.Controls controls, int idx, boolean flag) {
      ClientLevel level = MinecraftAccessor.getLevel();
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();

      for (int i = 0; i < idx; i++) {
         controls.applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         if (!positionPrimary.isEnabled() || !(Boolean)this.primaryTransformCallback.invoke(positionPrimary.getPosition()) || flag && JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, positionPrimary.getBoundingBox())) {
            return null;
         }
      }

      return positionPrimary;
   }

   private WalkPathExecutor.Controls resolveTarget(MeleeJumpAttackPlanner.StateData stateData, LivingEntity livingEntity, List list, WalkPathExecutor.Controls controls) {
      MeleeJumpAttackPlanner.InPlace nestedState2 = stateData.getNestedState().getNestedState();
      Vec3 vec = livingEntity.position().add((Vec3)list.get(stateData.resolveCount(stateData.getPrimaryCount()))).add(0.0, (double)livingEntity.getBbHeight() * this.distance, 0.0);
      boolean flag = Rotation.COMPANION
            .getRotationSecondary()
            .getPosition()
            .dot(vec.subtract(MinecraftAccessor.getPlayer().getEyePosition()).normalize())
         >= DISTANCE;
      if (stateData.getCount() <= 0 && flag) {
         this.nestedState = nestedState2;
         this.stateValue = null;
         this.count = 0;
         this.enabled = false;
         this.primaryCount = 0;
         this.text = null;
         String text2 = nestedState2.getText();
         int secondaryCount = stateData.getSecondaryCount();
         int primaryCount2 = stateData.getPrimaryCount();
         int alternateCount = stateData.getAlternateCount();
         double value = NebulaRuntime.computeDistance(WorldUtils.horizontalDistance(stateData.getNestedState().getPosition(), livingEntity.position()), 1);
         int fallbackCount = stateData.getFallbackCount();
         int idx = alternateCount;
         int index = primaryCount2;
         int index2 = secondaryCount;
         String str = text2;
         NebulaChatLogger.logText(
            "Melee Combat",
            "Jump " + str + ":" + index2 + "t window from t" + index + ", " + idx + "t in all, " + fallbackCount + "t sure, lands " + value + " from the target"
         );
         return nestedState2.resolveCount(0);
      } else {
         String text4 = "wait " + nestedState2.getText();
         String text3 = nestedState2.getText();
         String text5 = flag ? stateData.getCount() + "t" : "view turning";
         int secondaryCount2 = stateData.getSecondaryCount();
         String text6 = text5;
         String text7 = text3;
         this.logText(text4, "Waiting to jump " + text7 + ", " + text6 + " (" + secondaryCount2 + "t window)");
         return controls;
      }
   }

   public final WalkPathExecutor.Controls resolveTargetEntity(LivingEntity livingEntity, MobMotionTracker mobMotionTracker, double doubleVal, boolean flag, WalkPathExecutor.Controls controls) {
      PlayerPhysicsSimulator position = SlayerFootworkController.COMPANION.getPosition();
      if (!this.isPlayerPhysicsSimulator(position, livingEntity, doubleVal)) {
         return invokeWithDefaults(this, "target out of range", null, 2, null);
      } else {
         boolean matched = !JumpTrajectorySimulator.INSTANCE.isWorldLevel(MinecraftAccessor.getLevel(), position.getBoundingBox());
         this.sortedMap.clear();
         Iterable iterable = this.resolveItems(position, livingEntity.position());
         Collection list = new ArrayList();
         int idx = 0;

         for (Object item : iterable) {
            MeleeJumpAttackPlanner.InPlace inPlace = (MeleeJumpAttackPlanner.InPlace)item;
            MeleeJumpAttackPlanner.PositionEntry positionEntry = this.resolvePlayerPhysicsSimulator(position, inPlace, matched);
            if (positionEntry != null) {
               MeleeJumpAttackPlanner.PositionEntry positionEntry2 = positionEntry;
               list.add(positionEntry2);
            }
         }

         List list2 = (List)list;
         List list3 = this.resolveItems(mobMotionTracker);
         double value = doubleVal - 0.1;
         boolean matched2 = position.getSecondaryPosition().horizontalDistance() < 0.01;
         MeleeJumpAttackPlanner.StateData stateData = this.resolveItems(list2, new IntRange(0, matched2 ? 6 : 0), livingEntity, list3, value);
         if (stateData != null) {
            return this.resolveTarget(stateData, livingEntity, list3, new WalkPathExecutor.Controls(flag));
         } else {
            if (!matched2 && controls != null) {
               WalkPathExecutor.Controls controls2 = WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, false, false, false, false, 59, null);
               Iterator it = items.iterator();

               while (it.hasNext()) {
                  idx = ((Number)it.next()).intValue();
                  PlayerPhysicsSimulator playerPhysicsSimulator = this.resolvePosition(position, controls2, idx, matched);
                  if (playerPhysicsSimulator == null) {
                     break;
                  }

                  PlayerPhysicsSimulator playerPhysicsSimulator2 = playerPhysicsSimulator;
                  Iterable iterable2 = this.resolveItems(playerPhysicsSimulator2, livingEntity.position());
                  Collection list4 = new ArrayList();

                  for (Object item2 : iterable2) {
                     MeleeJumpAttackPlanner.InPlace inPlace2 = (MeleeJumpAttackPlanner.InPlace)item2;
                     MeleeJumpAttackPlanner.PositionEntry positionEntry3 = this.resolvePlayerPhysicsSimulator(playerPhysicsSimulator2, inPlace2, matched);
                     if (positionEntry3 != null) {
                        MeleeJumpAttackPlanner.PositionEntry positionEntry4 = positionEntry3;
                        list4.add(positionEntry4);
                     }
                  }

                  List list5 = (List)list4;
                  MeleeJumpAttackPlanner.StateData stateData2 = this.resolveItems(list5, new IntRange(idx, idx), livingEntity, list3, value);
                  if (stateData2 != null) {
                     return this.resolveTarget(stateData2, livingEntity, list3, controls2);
                  }
               }
            }

            Vec3 position2 = position.getPosition();
            String str = "no hop out of " + list2.size() + " has 2t to click in, rejected " + this.sortedMap;
            double value2 = NebulaRuntime.computeDistance(position2.x, 2);
            double value3 = NebulaRuntime.computeDistance(position2.y, 2);
            double value4 = NebulaRuntime.computeDistance(position2.z, 2);
            double value5 = NebulaRuntime.computeDistance(position.getSecondaryPosition().horizontalDistance(), 2);
            double value6 = value4;
            double value7 = value3;
            double value8 = value2;
            return this.resolveText(str, "at " + value8 + " " + value7 + " " + value6 + ", speed " + value5);
         }
      }
   }

   private Double resolveValue(MeleeJumpAttackPlanner.StateData stateData, LivingEntity livingEntity, List list, double doubleVal) {
      Double value = null;
      int idx = 1;
      Iterator it = secondaryItems.iterator();

      while (it.hasNext()) {
         double value2 = ((Number)it.next()).doubleValue();
         Iterable iterable = RangesKt.until(stateData.getPrimaryCount(), stateData.getPrimaryCount() + stateData.getSecondaryCount());
         int index;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            index = 0;
         } else {
            int index2 = 0;
            Iterator it2 = iterable.iterator();

            while (it2.hasNext()) {
               int index3 = ((IntIterator)it2).nextInt();
               AABB bounds = livingEntity.getBoundingBox().move((Vec3)list.get(stateData.resolveCount(index3)));
               if (AimPointSampler.canReachAimPointDefault(
                  (Vec3)stateData.getNestedState().getItems().get(index3),
                  bounds,
                  new Vec3(bounds.getCenter().x, bounds.minY + bounds.getYsize() * value2, bounds.getCenter().z),
                  doubleVal,
                  livingEntity,
                  this.transformCallback,
                  null,
                  64,
                  null
               )) {
                  if (++index2 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            index = index2;
         }

         int index4 = index;
         if (index4 > idx) {
            value = value2;
            idx = index4;
         }
      }

      return value;
   }

   public MeleeJumpAttackPlanner(Function1 transformCallback2, Function1 primaryTransformCallback2) {
      this.transformCallback = transformCallback2;
      this.primaryTransformCallback = primaryTransformCallback2;
      this.distance = ((Number)CollectionsKt.first(secondaryItems)).doubleValue();
      this.sortedMap = MapsKt.sortedMapOf(new Pair[0]);
   }

   static {
      Integer[] intVals = new Integer[]{2, 4};
      items = CollectionsKt.listOf(intVals);
      intVals = new Integer[]{1, 4};
      primaryItems = CollectionsKt.listOf(intVals);
      Double[] doubleVals = new Double[]{0.5, 0.3, 0.15, 0.03};
      secondaryItems = CollectionsKt.listOf(doubleVals);
   }

   private boolean isPlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, LivingEntity livingEntity, double doubleVal) {
      double value = playerPhysicsSimulator.getDistanceAlternate() + 1.62 + MobHeadTextureUtil.resolveDistanceForPlayer(MinecraftAccessor.getPlayer());
      return livingEntity.getBoundingBox().minY - value <= doubleVal + 0.5 && WorldUtils.horizontalDistance(playerPhysicsSimulator.getPosition(), livingEntity.position()) <= doubleVal + 3.0;
   }

   private MeleeJumpAttackPlanner.PositionEntry resolvePlayerPhysicsSimulator(PlayerPhysicsSimulator playerPhysicsSimulator, MeleeJumpAttackPlanner.InPlace inPlace, boolean flag) {
      ClientLevel level = MinecraftAccessor.getLevel();
      PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
      ArrayList list = new ArrayList(36);

      for (int i = 0; i < 36; i++) {
         inPlace.resolveCount(i).applyPlayerPhysicsSimulator(positionPrimary);
         positionPrimary.processTargetExtended();
         String str = i == 0 && positionPrimary.isEnabled()
            ? "no takeoff"
            : (
               playerPhysicsSimulator.getDistanceAlternate() - positionPrimary.getDistanceAlternate() > 3.0
                  ? "drop"
                  : (
                     !level.isLoaded(BlockPos.containing(positionPrimary.getPosition()))
                        ? "unloaded"
                        : (
                           (!((Boolean)(this.primaryTransformCallback.invoke(positionPrimary.getPosition()))).booleanValue())
                              ? "blacklisted"
                              : (flag && JumpTrajectorySimulator.INSTANCE.isWorldLevel(level, positionPrimary.getBoundingBox()) ? "hazard" : null)
                        )
                  )
            );
         if (str != null) {
            return this.resolveText(str);
         }

         list.add(positionPrimary.getPosition().add(0.0, (double)positionPrimary.getFactor(), 0.0));
         if (positionPrimary.isEnabled()) {
            return new MeleeJumpAttackPlanner.PositionEntry(inPlace, list, positionPrimary.getPosition());
         }
      }

      return this.resolveText("no landing");
   }

   private List resolveItems(MobMotionTracker mobMotionTracker) {
      byte sizeDp = 44;
      ArrayList list = new ArrayList(sizeDp);

      for (int i = 0; i < sizeDp; i++) {
         list.add(mobMotionTracker.predictDampedOffset((double)i));
      }

      return list;
   }

   private void processTarget(MeleeJumpAttackPlanner.InPlace inPlace, LivingEntity livingEntity, MobMotionTracker mobMotionTracker, double doubleVal) {
      PlayerPhysicsSimulator position = SlayerFootworkController.COMPANION.getPosition();
      Vec3 vec = livingEntity.position();
      Pair pair = SlayerFootworkController.COMPANION
         .resolvePair(
            position.getFactorAlt(), vec.x - position.getDistanceSecondary(), vec.z - position.getDistanceInternal(), new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null)
         );
      int idx = ((Number)pair.component1()).intValue();
      int index = ((Number)pair.component2()).intValue();
      WalkPathExecutor.Controls stateValue2 = this.stateValue;
      int index2 = this.resolveCount(position, livingEntity, mobMotionTracker, doubleVal, ((kotlin.jvm.functions.Function1) number -> MeleeJumpAttackPlanner.resolveTargetAlt(stateValue2, inPlace, this, KotlinReflectBridge.unboxInt(number))));
      WalkPathExecutor.Controls[] controlsArr = new WalkPathExecutor.Controls[]{
         new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null),
         new WalkPathExecutor.Controls(idx, index),
         new WalkPathExecutor.Controls(-idx, -index)
      };
      Iterable iterable = CollectionsKt.listOf(controlsArr);
      int index3 = 0;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         WalkPathExecutor.Controls controls = (WalkPathExecutor.Controls)item;
         if (!Objects.equals(controls, stateValue2)) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Iterable iterable2 = list2;
      Iterator it = iterable2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item2 = it.next();
         if (!it.hasNext()) {
            obj = item2;
         } else {
            WalkPathExecutor.Controls controls2 = (WalkPathExecutor.Controls)item2;
            final WalkPathExecutor.Controls captured1 = controls2;
            int index4 = this.resolveCount(position, livingEntity, mobMotionTracker, doubleVal, ((kotlin.jvm.functions.Function1) number -> MeleeJumpAttackPlanner.resolveTargetPrimary(captured1, KotlinReflectBridge.unboxInt(number))));

            do {
               Object item3 = it.next();
               controls2 = (WalkPathExecutor.Controls)item3;
               final WalkPathExecutor.Controls captured2 = controls2;
               int index5 = this.resolveCount(position, livingEntity, mobMotionTracker, doubleVal, ((kotlin.jvm.functions.Function1) number -> MeleeJumpAttackPlanner.resolveTargetPrimary(captured2, KotlinReflectBridge.unboxInt(number))));
               if (index4 < index5) {
                  item2 = item3;
                  index4 = index5;
               }
            } while (it.hasNext());

            obj = item2;
         }
      }

      obj = (WalkPathExecutor.Controls)obj;
      if ((WalkPathExecutor.Controls)obj != null) {
         WalkPathExecutor.Controls controls3 = (WalkPathExecutor.Controls)obj;
         index3 = this.resolveCount(position, livingEntity, mobMotionTracker, doubleVal, ((kotlin.jvm.functions.Function1) number -> MeleeJumpAttackPlanner.resolveTarget(controls3, KotlinReflectBridge.unboxInt(number))));
         if (index3 >= index2 + 1) {
            this.stateValue = controls3;
            String text2 = inPlace.getText();
            int forward = controls3.getForward();
            int strafe = controls3.getStrafe();
            int count2 = this.count;
            int index6 = strafe;
            int index7 = forward;
            String str = text2;
            NebulaChatLogger.logText(
               "Melee Combat", "Jump " + str + " steered " + index7 + "," + index6 + " at t" + count2 + ": " + index3 + "t in reach, " + index2 + "t without"
            );
         }
      }
   }

   private MeleeJumpAttackPlanner.StateData resolveItems(List list, IntRange intRange, LivingEntity livingEntity, List list2, double doubleVal) {
      Iterable iterable = list;
      Collection list3 = new ArrayList();

      for (Object item : iterable) {
         MeleeJumpAttackPlanner.PositionEntry positionEntry = (MeleeJumpAttackPlanner.PositionEntry)item;
         Iterable iterable2 = intRange;
         Collection list4 = new ArrayList();
         Iterator it = iterable2.iterator();

         while (it.hasNext()) {
            int idx = ((IntIterator)it).nextInt();
            MeleeJumpAttackPlanner.StateData stateData = this.resolveTarget(positionEntry, idx, livingEntity, list2, doubleVal);
            if (stateData != null) {
               MeleeJumpAttackPlanner.StateData stateData2 = stateData;
               list4.add(stateData2);
            }
         }

         iterable2 = (List)list4;
         Iterator it2 = iterable2.iterator();
         Object obj;
         if (!it2.hasNext()) {
            obj = null;
         } else {
            Object item2 = it2.next();
            if (!it2.hasNext()) {
               obj = item2;
            } else {
               MeleeJumpAttackPlanner.StateData stateData3 = (MeleeJumpAttackPlanner.StateData)item2;
               double distance2 = stateData3.getDistance();

               do {
                  Object item3 = it2.next();
                  MeleeJumpAttackPlanner.StateData stateData4 = (MeleeJumpAttackPlanner.StateData)item3;
                  double distance3 = stateData4.getDistance();
                  if (Double.compare(distance2, distance3) < 0) {
                     item2 = item3;
                     distance2 = distance3;
                  }
               } while (it2.hasNext());

               obj = item2;
            }
         }

         obj = (MeleeJumpAttackPlanner.StateData)obj;
         if ((MeleeJumpAttackPlanner.StateData)obj != null) {
            MeleeJumpAttackPlanner.StateData stateData5 = (MeleeJumpAttackPlanner.StateData)obj;
            list3.add(stateData5);
         }
      }

      List list5 = (List)list3;
      Iterable iterable3 = list5;

      for (MeleeJumpAttackPlanner.StateData stateData6 : ((Iterable<MeleeJumpAttackPlanner.StateData>)(CollectionsKt.sortedWith(iterable3, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         MeleeJumpAttackPlanner.StateData cmpStateData = (MeleeJumpAttackPlanner.StateData)_cmpB1;
         Comparable cmpDistance2 = cmpStateData.getDistance();
         cmpStateData = (MeleeJumpAttackPlanner.StateData)_cmpA1;
         Comparable cmpComparable = cmpDistance2;
         return ComparisonsKt.compareValues(cmpComparable, cmpStateData.getDistance());
      }))))) {
         Double value = this.resolveValue(stateData6, livingEntity, list2, doubleVal);
         if (value != null) {
            this.distance = value;
            return stateData6;
         }
      }

      return null;
   }

   public static final WalkPathExecutor.Controls resolveTargetAlt(WalkPathExecutor.Controls controls, MeleeJumpAttackPlanner.InPlace inPlace, MeleeJumpAttackPlanner meleeJumpAttackPlanner, int idx) {
      WalkPathExecutor.Controls controls2 = controls;
      if (controls == null) {
         controls2 = inPlace.resolveCount(meleeJumpAttackPlanner.count + idx);
      }

      return controls2;
   }

   public final double getDistance() {
      return this.distance;
   }

   private MeleeJumpAttackPlanner.PositionEntry resolveText(String str) {
      this.sortedMap.put(str, ((Number)this.sortedMap.getOrDefault(str, Integer.valueOf(0))).intValue() + 1);
      return null;
   }

   public static final WalkPathExecutor.Controls resolveTarget(WalkPathExecutor.Controls controls, int idx) {
      return controls;
   }

   public final boolean hasState() {
      return this.nestedState != null;
   }

   public static final WalkPathExecutor.Controls resolveTargetPrimary(WalkPathExecutor.Controls controls, int idx) {
      return controls;
   }


   public static final class StateData {
      public final MeleeJumpAttackPlanner.PositionEntry nestedState;
      public final int count;
      public final int primaryCount;
      public final int secondaryCount;
      public final int alternateCount;
      public final int fallbackCount;
      public final double distance;
      public final int extendedCount;

      public StateData(MeleeJumpAttackPlanner.PositionEntry nestedState2, int count2, int primaryCount2, int secondaryCount2, int alternateCount2, int fallbackCount2, double distance2) {
         this.nestedState = nestedState2;
         this.count = count2;
         this.primaryCount = primaryCount2;
         this.secondaryCount = secondaryCount2;
         this.alternateCount = alternateCount2;
         this.fallbackCount = fallbackCount2;
         this.distance = distance2;
         this.extendedCount = this.primaryCount + this.secondaryCount / 2;
      }

      public final MeleeJumpAttackPlanner.PositionEntry getNestedState() {
         return this.nestedState;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      public final int getAlternateCount() {
         return this.alternateCount;
      }

      public final int getFallbackCount() {
         return this.fallbackCount;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final int resolveCount(int idx) {
         return this.count + idx + 1;
      }
   }

   public static final class PositionEntry {
      public final MeleeJumpAttackPlanner.InPlace nestedState;
      public final List items;
      public final Vec3 position;

      public PositionEntry(MeleeJumpAttackPlanner.InPlace nestedState2, List items2, Vec3 position2) {
         this.nestedState = nestedState2;
         this.items = items2;
         this.position = position2;
      }

      public final MeleeJumpAttackPlanner.InPlace getNestedState() {
         return this.nestedState;
      }

      public final List getItems() {
         return this.items;
      }

      public final Vec3 getPosition() {
         return this.position;
      }
   }

   public static final class InPlace {
      public final int count;
      public final int primaryCount;
      public final boolean enabled;
      public final int secondaryCount;
      public final String text;

      public InPlace(int count2, int primaryCount2, boolean enabled2, int secondaryCount2) {
         this.count = count2;
         this.primaryCount = primaryCount2;
         this.enabled = enabled2;
         this.secondaryCount = secondaryCount2;
         String str;
         if (this.secondaryCount == 0) {
            str = "in place";
         } else if (this.secondaryCount >= 36) {
            str = "sprint " + this.count + "," + this.primaryCount + " held";
         } else {
            str = this.enabled ? "sprint" : "walk";
            int secondaryCount3 = this.secondaryCount;
            int primaryCount3 = this.primaryCount;
            int count3 = this.count;
            str = str + " " + count3 + "," + primaryCount3 + " ~" + secondaryCount3;
         }

         this.text = str;
      }

      public final String getText() {
         return this.text;
      }

      public final WalkPathExecutor.Controls resolveCount(int idx) {
         boolean flag = idx == 0;
         return idx >= this.secondaryCount
            ? new WalkPathExecutor.Controls(0, 0, flag, false, false, false, 59, null)
            : new WalkPathExecutor.Controls(this.count, this.primaryCount, flag, this.enabled);
      }
   }

}
