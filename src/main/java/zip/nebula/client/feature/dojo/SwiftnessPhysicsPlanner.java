package zip.nebula.client.feature.dojo;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
public final class SwiftnessPhysicsPlanner {
   public static final SwiftnessPhysicsPlanner INSTANCE = new SwiftnessPhysicsPlanner();

   public final SwiftnessPhysicsPlanner.DataHolder computeDataHolder(SwiftnessArenaGraph.Step step) {
      PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.setCachedEnabled(true);
      if (step.getMoveType() == SwiftnessArenaGraph.WalkOption.WALK && !playerPhysicsSimulator.isEnabled()) {
         return null;
      } else {
         SwiftnessPhysicsPlanner.PositionHolder positionHolder = new SwiftnessPhysicsPlanner.PositionHolder(
            playerPhysicsSimulator,
            null,
            null,
            0,
            step.getMoveType() == SwiftnessArenaGraph.WalkOption.JUMP && !playerPhysicsSimulator.isEnabled() ? 0 : Integer.MAX_VALUE,
            step.getMoveType() == SwiftnessArenaGraph.WalkOption.JUMP && !playerPhysicsSimulator.isEnabled(),
            false,
            step.getMoveType() != SwiftnessArenaGraph.WalkOption.JUMP || !this.canHandleVecPrimary(playerPhysicsSimulator.getPosition(), step),
            Double.POSITIVE_INFINITY
         );
         if (this.resolvePositionHolderForItems(CollectionsKt.listOf(positionHolder), step) != null) {
            return new SwiftnessPhysicsPlanner.DataHolder(step, CollectionsKt.emptyList());
         } else {
            int idx = step.getMoveType() == SwiftnessArenaGraph.WalkOption.WALK ? 18 : 36;
            List list = CollectionsKt.listOf(positionHolder);

            for (int i = 0; i < idx; i++) {
               ArrayList list2 = new ArrayList(list.size() * 6);

               for (SwiftnessPhysicsPlanner.PositionHolder positionHolder2 : ((Iterable<SwiftnessPhysicsPlanner.PositionHolder>)(list))) {
                  for (SwiftnessPhysicsPlanner.Command command : ((Iterable<SwiftnessPhysicsPlanner.Command>)(INSTANCE.resolveItemsForPositionHolder(positionHolder2, step)))) {
                     SwiftnessPhysicsPlanner.PositionHolder positionHolder3 = INSTANCE.transformPositionHolder(positionHolder2, command, step);
                     if (positionHolder3 != null) {
                        SwiftnessPhysicsPlanner.PositionHolder positionHolder4 = positionHolder3;
                        list2.add(positionHolder4);
                     }
                  }
               }

               if (list2.isEmpty()) {
                  return null;
               }

               SwiftnessPhysicsPlanner.PositionHolder positionHolder5 = INSTANCE.resolvePositionHolderForItems(list2, step);
               if (positionHolder5 != null) {
                  SwiftnessPhysicsPlanner.PositionHolder positionHolder6 = positionHolder5;
                  return new SwiftnessPhysicsPlanner.DataHolder(step, INSTANCE.resolveItemsForPositionHolder(positionHolder6));
               }

               list = INSTANCE.transformItems(list2, step);
            }

            return null;
         }
      }
   }

   public final double resolveDistanceForBounds(AABB bounds, SwiftnessArenaGraph.Node node) {
      return this.resolveDistanceForBoundsAlt(bounds, SwiftnessArenaGraph.SupportArea.COMPANION.resolveSupportAreaForNode(node));
   }

   public final double resolveDistanceForBoundsAlt(AABB bounds, SwiftnessArenaGraph.SupportArea supportArea) {
      return Math.min(
         Math.min(bounds.minX - (double)supportArea.getMinX(), (double)supportArea.getMaxX() + 1.0 - bounds.maxX),
         Math.min(bounds.minZ - (double)supportArea.getMinZ(), (double)supportArea.getMaxZ() + 1.0 - bounds.maxZ)
      );
   }

   public final SwiftnessPhysicsPlanner.Command computeCommand(SwiftnessArenaGraph.SupportArea supportArea, boolean flag) {
      float amount = (float)(
         Math.atan2(-(supportArea.getDistance() - MinecraftAccessor.getPlayer().getX()), supportArea.getDistancePrimary() - MinecraftAccessor.getPlayer().getZ())
            * 180.0
            / Math.PI
      );
      float amount2 = flag ? MinecraftAccessor.getPlayer().getYRot() : this.transformRatio(MinecraftAccessor.getPlayer().getYRot(), amount);
      return this.resolveCommandForRatio(amount2, SwiftnessPhysicsPlanner.Input.copyWithDefaults(this.resolveInputForRatio(amount, amount2), 0.0F, 0.0F, false, true, 7, null));
   }

   private SwiftnessPhysicsPlanner.PositionHolder transformPositionHolder(SwiftnessPhysicsPlanner.PositionHolder positionHolder, SwiftnessPhysicsPlanner.Command command, SwiftnessArenaGraph.Step step) {
      PlayerPhysicsSimulator positionPrimary = positionHolder.getPosition().getPositionPrimary();
      boolean flag = false;
      positionPrimary.setFactor(command.getYaw());
      positionPrimary.setSecondaryFactor(command.isForward() ? 1.0F : (command.isBack() ? -1.0F : 0.0F));
      positionPrimary.setFallbackEnabled(command.isBack());
      positionPrimary.setAlternateFactor(command.isLeft() ? 1.0F : (command.isRight() ? -1.0F : 0.0F));
      positionPrimary.setExtendedEnabled(command.isJump());
      positionPrimary.setDirectEnabled(false);
      positionPrimary.setResolvedEnabled(command.isSprint());
      positionPrimary.processTargetExtended();
      boolean matched = !positionPrimary.isEnabled();
      boolean matched2 = !positionHolder.isEnabled() && matched;
      flag = positionHolder.isEnabled() || matched;
      if (step.getMoveType() == SwiftnessArenaGraph.WalkOption.JUMP && !positionHolder.isEnabled() && matched && positionPrimary.getSecondaryPosition().y <= 0.0) {
         return null;
      } else {
         boolean matched3 = positionHolder.isEnabledSecondary() || !positionHolder.isEnabled() && (command.isForward() || command.isJump());
         boolean isEnabledPrimary = positionHolder.isEnabledPrimary();
         double distance = positionHolder.getDistance();
         if (step.getMoveType() == SwiftnessArenaGraph.WalkOption.JUMP && flag && positionPrimary.isEnabled()) {
            double value = this.resolveDistanceForPosition(positionPrimary, step.getTargetSupport());
            if (Math.abs(positionPrimary.getDistanceAlternate() - (double)step.getTargetSupport().getFeetY()) > 0.08) {
               return null;
            }

            AABB boundingBox = positionPrimary.getBoundingBox();
            SwiftnessArenaGraph.SupportArea[] supportAreas = new SwiftnessArenaGraph.SupportArea[]{step.getTargetSupport()};
            if (this.resolveDistanceForBoundsExtra(boundingBox, supportAreas) <= 0.0) {
               return null;
            }

            isEnabledPrimary = true;
            distance = Math.min(distance, value);
         }

         if (isEnabledPrimary) {
            double value2 = this.resolveDistanceForPosition(positionPrimary, step.getTargetSupport());
            if (!positionPrimary.isEnabled()) {
               return null;
            }

            AABB boundingBox2 = positionPrimary.getBoundingBox();
            SwiftnessArenaGraph.SupportArea[] supportAreas2 = new SwiftnessArenaGraph.SupportArea[]{step.getTargetSupport()};
            if (this.resolveDistanceForBoundsExtra(boundingBox2, supportAreas2) <= 0.0) {
               return null;
            }

            distance = Math.min(distance, value2);
         }

         return !this.canHandlePosition(positionPrimary, step, flag, isEnabledPrimary)
            ? null
            : new SwiftnessPhysicsPlanner.PositionHolder(
               positionPrimary,
               positionHolder,
               new SwiftnessPhysicsPlanner.Frame(
                  command, new SwiftnessPhysicsPlanner.ExpectedState(positionPrimary.getPosition(), positionPrimary.getSecondaryPosition(), positionPrimary.isEnabled(), positionPrimary.isInternalEnabled())
               ),
               positionHolder.getCount() + 1,
               this.transformCount(positionHolder.getCountPrimary(), positionHolder.getCount() + 1, matched2),
               flag,
               isEnabledPrimary,
               matched3,
               distance
            );
      }
   }

   private boolean canHandlePosition(PlayerPhysicsSimulator playerPhysicsSimulator, SwiftnessArenaGraph.Step step, boolean flag, boolean flag2) {
      int idx = Math.min(step.getSourceSupport().getFeetY(), step.getTargetSupport().getFeetY());
      if (playerPhysicsSimulator.isPrimaryEnabled() || playerPhysicsSimulator.getDistanceAlternate() < (double)idx - 0.08) {
         return false;
      } else if (step.getMoveType() == SwiftnessArenaGraph.WalkOption.WALK) {
         if (playerPhysicsSimulator.isEnabled() && !(Math.abs(playerPhysicsSimulator.getDistanceAlternate() - (double)step.getTargetSupport().getFeetY()) > 0.08)) {
            AABB boundingBox = playerPhysicsSimulator.getBoundingBox();
            SwiftnessArenaGraph.SupportArea[] supportAreas = new SwiftnessArenaGraph.SupportArea[]{step.getSourceSupport(), step.getTargetSupport()};
            if (this.resolveDistanceForBoundsExtra(boundingBox, supportAreas) >= 0.08) {
               return true;
            }
         }

         return false;
      } else if (flag2) {
         return true;
      } else if (flag) {
         int index = step.isRotateBeforeStep() ? idx : step.getTargetSupport().getFeetY();
         return !playerPhysicsSimulator.isEnabled() && playerPhysicsSimulator.getDistanceAlternate() >= (double)index - 0.08;
      } else {
         if (playerPhysicsSimulator.isEnabled() && Math.abs(playerPhysicsSimulator.getDistanceAlternate() - (double)step.getSourceSupport().getFeetY()) <= 0.08) {
            AABB boundingBox2 = playerPhysicsSimulator.getBoundingBox();
            SwiftnessArenaGraph.SupportArea[] supportAreas2 = new SwiftnessArenaGraph.SupportArea[]{step.getSourceSupport()};
            if (this.resolveDistanceForBoundsExtra(boundingBox2, supportAreas2) > 0.0) {
               return true;
            }
         }

         return false;
      }
   }

   private SwiftnessPhysicsPlanner.PositionHolder resolvePositionHolderForItems(List list, SwiftnessArenaGraph.Step step) {
      Object sequence = SequencesKt.filter(
         SequencesKt.filter(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) positionHolder -> SwiftnessPhysicsPlanner.matchesEntryComparatorPrimary(step, (SwiftnessPhysicsPlanner.PositionHolder) positionHolder))), ((kotlin.jvm.functions.Function1) positionHolder -> SwiftnessPhysicsPlanner.matchesEntryComparatorPrimaryPrimary(step, (SwiftnessPhysicsPlanner.PositionHolder) positionHolder))
      );
      Comparator jumpPlanComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         SwiftnessPhysicsPlanner.PositionHolder cmpPositionHolder = (SwiftnessPhysicsPlanner.PositionHolder)_cmpA1;
         Comparable cmpCountPrimary = cmpPositionHolder.getCountPrimary();
         cmpPositionHolder = (SwiftnessPhysicsPlanner.PositionHolder)_cmpB1;
         Comparable cmpComparable = cmpCountPrimary;
         return ComparisonsKt.compareValues(cmpComparable, cmpPositionHolder.getCountPrimary());
      });
      jumpPlanComparator = new SwiftnessPhysicsPlanner.EntryComparatorSecondary(jumpPlanComparator, step);
      Sequence sequence2 = SequencesKt.sortedWith(((Sequence) sequence), new SwiftnessPhysicsPlanner.EntryComparator(jumpPlanComparator));
      Iterator it = sequence2.iterator();

      sequence = null;
      while (it.hasNext()) {
            Object obj = it.next();
            SwiftnessPhysicsPlanner.PositionHolder positionHolder2 = (SwiftnessPhysicsPlanner.PositionHolder)obj;
            if (!INSTANCE.canHandlePosition(positionHolder2.getPosition(), step.getTargetSupport(), step.isAllowRollingHandoff())) {
               continue;
            }

            sequence = obj;
            break;
         }

      return (SwiftnessPhysicsPlanner.PositionHolder)(sequence);
   }

   private boolean canHandlePosition(PlayerPhysicsSimulator playerPhysicsSimulator, SwiftnessArenaGraph.SupportArea supportArea, boolean flag) {
      if (!flag && !this.canHandleVec(playerPhysicsSimulator.getSecondaryPosition())) {
         return false;
      } else {
         PlayerPhysicsSimulator positionPrimary = playerPhysicsSimulator.getPositionPrimary();
         positionPrimary.setSecondaryFactor(0.0F);
         positionPrimary.setFallbackEnabled(false);
         positionPrimary.setAlternateFactor(0.0F);
         positionPrimary.setExtendedEnabled(false);
         positionPrimary.setDirectEnabled(false);
         positionPrimary.setResolvedEnabled(false);
         PlayerPhysicsSimulator playerPhysicsSimulator2 = positionPrimary;
         byte sizeDp = 6;

         for (int i = 0; i < sizeDp; i++) {
            playerPhysicsSimulator2.processTargetExtended();
            if (!INSTANCE.canHandlePosition(playerPhysicsSimulator2, supportArea)) {
               return false;
            }
         }

         return true;
      }
   }

   private boolean canHandlePosition(PlayerPhysicsSimulator playerPhysicsSimulator, SwiftnessArenaGraph.SupportArea supportArea) {
      return playerPhysicsSimulator.isEnabled() && Math.abs(playerPhysicsSimulator.getDistanceAlternate() - (double)supportArea.getFeetY()) <= 0.08 && this.resolveDistanceForPosition(playerPhysicsSimulator, supportArea) >= 0.035;
   }

   private double resolveDistanceForPosition(PlayerPhysicsSimulator playerPhysicsSimulator, SwiftnessArenaGraph.SupportArea supportArea) {
      return this.resolveDistanceForBoundsAlt(playerPhysicsSimulator.getBoundingBox(), supportArea);
   }

   private List resolveItemsForPositionHolder(SwiftnessPhysicsPlanner.PositionHolder positionHolder, SwiftnessArenaGraph.Step step) {
      float amount = this.resolveRatioForPosition(positionHolder.getPosition(), step.getTargetSupport());
      float amount2 = !positionHolder.isEnabledPrimary() && (!step.isRotateBeforeStep() || positionHolder.isEnabled() && positionHolder.getPositionHolder() != null)
         ? (
            step.isRotateBeforeStep() && step.getGapBlocks() > 0 && !this.canHandleVec(positionHolder.getPosition().getPosition(), step)
               ? new Rotation(
                     positionHolder.getPosition().getFactorAlt() + RangesKt.coerceIn(Mth.wrapDegrees(amount - positionHolder.getPosition().getFactorAlt()), -6.0F, 6.0F),
                     positionHolder.getPosition().getPrimaryFactor()
                  )
                  .getRotationAlt()
                  .getYaw()
               : (step.isRotateBeforeStep() ? positionHolder.getPosition().getFactorAlt() : this.transformRatio(positionHolder.getPosition().getFactorAlt(), amount))
         )
         : positionHolder.getPosition().getFactorAlt();
      SwiftnessPhysicsPlanner.Input input = this.resolveInputForRatio(amount, amount2);
      SwiftnessPhysicsPlanner.Input input2 = new SwiftnessPhysicsPlanner.Input(-input.getForward(), -input.getStrafe(), false, false);
      SwiftnessPhysicsPlanner.Input input3 = new SwiftnessPhysicsPlanner.Input(0.0F, 0.0F, false, false);
      if (positionHolder.isEnabled() && !positionHolder.isEnabledPrimary() && this.canHandleEntryComparatorPrimary(step) && !this.canHandleVec(positionHolder.getPosition().getPosition(), step)) {
         return CollectionsKt.listOf(this.resolveCommandForRatio(amount2, SwiftnessPhysicsPlanner.Input.copyWithDefaults(input, 0.0F, 0.0F, false, true, 7, null)));
      } else if (step.getMoveType() == SwiftnessArenaGraph.WalkOption.WALK || positionHolder.isEnabled() || positionHolder.isEnabledPrimary()) {
         SwiftnessPhysicsPlanner.Command[] commands = new SwiftnessPhysicsPlanner.Command[]{
            this.resolveCommandForRatio(amount2, SwiftnessPhysicsPlanner.Input.copyWithDefaults(input, 0.0F, 0.0F, false, false, 7, null)),
            this.resolveCommandForRatio(amount2, SwiftnessPhysicsPlanner.Input.copyWithDefaults(input, 0.0F, 0.0F, false, true, 7, null)),
            this.resolveCommandForRatio(amount2, input3),
            this.resolveCommandForRatio(amount2, input2)
         };
         return CollectionsKt.listOf(commands);
      } else if (this.canHandleEntryComparatorPrimary(step) && positionHolder.isEnabledSecondary()) {
         SwiftnessPhysicsPlanner.Command[] commands2 = new SwiftnessPhysicsPlanner.Command[]{
            this.resolveCommandForRatio(amount2, SwiftnessPhysicsPlanner.Input.copyWithDefaults(input, 0.0F, 0.0F, false, true, 7, null)),
            this.resolveCommandForRatio(amount2, SwiftnessPhysicsPlanner.Input.copyWithDefaults(input, 0.0F, 0.0F, true, true, 3, null))
         };
         return CollectionsKt.listOf(commands2);
      } else {
         List listBuilder = CollectionsKt.createListBuilder();
         List list = listBuilder;
         listBuilder.add(INSTANCE.resolveCommandForRatio(amount2, SwiftnessPhysicsPlanner.Input.copyWithDefaults(input, 0.0F, 0.0F, false, false, 7, null)));
         listBuilder.add(INSTANCE.resolveCommandForRatio(amount2, SwiftnessPhysicsPlanner.Input.copyWithDefaults(input, 0.0F, 0.0F, false, true, 7, null)));
         listBuilder.add(INSTANCE.resolveCommandForRatio(amount2, SwiftnessPhysicsPlanner.Input.copyWithDefaults(input, 0.0F, 0.0F, true, false, 3, null)));
         listBuilder.add(INSTANCE.resolveCommandForRatio(amount2, SwiftnessPhysicsPlanner.Input.copyWithDefaults(input, 0.0F, 0.0F, true, true, 3, null)));
         if (!positionHolder.isEnabledSecondary()) {
            Iterable iterable = INSTANCE.resolveItemsForInput(input2);

            for (Object item : iterable) {
               SwiftnessPhysicsPlanner.Input input4 = (SwiftnessPhysicsPlanner.Input)item;
               list.add(INSTANCE.resolveCommandForRatio(amount2, input4));
            }
         }

         return CollectionsKt.build(listBuilder);
      }
   }

   private List resolveItemsForInput(SwiftnessPhysicsPlanner.Input input) {
      SwiftnessPhysicsPlanner.Input[] inputs = new SwiftnessPhysicsPlanner.Input[]{
         input,
         SwiftnessPhysicsPlanner.Input.copyWithDefaults(input, 0.0F, 1.0F, false, false, 13, null),
         SwiftnessPhysicsPlanner.Input.copyWithDefaults(input, 0.0F, -1.0F, false, false, 13, null)
      };
      return CollectionsKt.listOf(inputs);
   }

   private int transformCount(int idx, int index, boolean flag) {
      return idx != Integer.MAX_VALUE ? idx : (flag ? index : Integer.MAX_VALUE);
   }

   private SwiftnessPhysicsPlanner.Command resolveCommandForRatio(float floatVal, SwiftnessPhysicsPlanner.Input input) {
      return new SwiftnessPhysicsPlanner.Command(
         floatVal,
         input.getForward() > 0.5F,
         input.getForward() < -0.5F,
         input.getStrafe() > 0.5F,
         input.getStrafe() < -0.5F,
         input.isJump(),
         input.isSprint() && input.getForward() > 0.5F
      );
   }

   private SwiftnessPhysicsPlanner.Input resolveInputForRatio(float floatVal, float floatVal2) {
      double value = Math.toRadians((double)Mth.wrapDegrees(floatVal - floatVal2));
      float amount = (float)Math.cos(value);
      float amount2 = -((float)Math.sin(value));
      return new SwiftnessPhysicsPlanner.Input(
         amount > 0.3827F ? 1.0F : (amount < -0.3827F ? -1.0F : 0.0F), amount2 > 0.3827F ? 1.0F : (amount2 < -0.3827F ? -1.0F : 0.0F), false, false
      );
   }

   private List transformItems(List list, SwiftnessArenaGraph.Step step) {
      HashMap map = new HashMap(list.size());

      for (SwiftnessPhysicsPlanner.PositionHolder positionHolder : ((Iterable<SwiftnessPhysicsPlanner.PositionHolder>)(list))) {
         SwiftnessPhysicsPlanner.StateKey stateKey = this.computeStateKey(positionHolder);
         SwiftnessPhysicsPlanner.PositionHolder positionHolder2 = (SwiftnessPhysicsPlanner.PositionHolder)map.get(stateKey);
         if (positionHolder2 == null || this.computeDistance(positionHolder, step) < this.computeDistance(positionHolder2, step)) {
            map.put(stateKey, positionHolder);
         }
      }

      Iterable values = map.values();
      List list2 = CollectionsKt.sortedWith(values, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         SwiftnessPhysicsPlanner.PositionHolder cmpPositionHolder = (SwiftnessPhysicsPlanner.PositionHolder)_cmpA2;
         Comparable cmpComparable = SwiftnessPhysicsPlanner.computeDistanceExtra(SwiftnessPhysicsPlanner.INSTANCE, cmpPositionHolder, (step));
         cmpPositionHolder = (SwiftnessPhysicsPlanner.PositionHolder)_cmpB2;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, SwiftnessPhysicsPlanner.computeDistanceExtra(SwiftnessPhysicsPlanner.INSTANCE, cmpPositionHolder, (step)));
      }));
      if (list2.size() <= 64) {
         return list2;
      } else {
         Iterable iterable = list2;
         Map map2 = new LinkedHashMap();

         for (Object item : iterable) {
            SwiftnessPhysicsPlanner.PositionHolder positionHolder3 = (SwiftnessPhysicsPlanner.PositionHolder)item;
            Integer intVal = INSTANCE.resolveCountForPositionHolder(positionHolder3, step);
            Object obj = map2.get(intVal);
            Object item3;
            if (obj == null) {
               List list3 = new ArrayList();
               map2.put(intVal, list3);
               item3 = list3;
            } else {
               item3 = obj;
            }

            List list4 = (List)item3;
            list4.add(item);
         }

         Iterable values2 = map2.values();
         Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(values2, 10));

         for (Object item2 : values2) {
            List list6 = (List)item2;
            list5.add((SwiftnessPhysicsPlanner.PositionHolder)CollectionsKt.first(list6));
         }

         List list7 = (List)list5;
         return CollectionsKt.take(CollectionsKt.distinct(CollectionsKt.plus(list7, list2)), 64);
      }
   }

   private SwiftnessPhysicsPlanner.StateKey computeStateKey(SwiftnessPhysicsPlanner.PositionHolder positionHolder) {
      return new SwiftnessPhysicsPlanner.StateKey(
         MathKt.roundToInt(positionHolder.getPosition().getDistanceSecondary() * (double)50),
         MathKt.roundToInt(positionHolder.getPosition().getDistanceAlternate() * (double)50),
         MathKt.roundToInt(positionHolder.getPosition().getDistanceInternal() * (double)50),
         MathKt.roundToInt(positionHolder.getPosition().getSecondaryPosition().x * (double)100),
         MathKt.roundToInt(positionHolder.getPosition().getSecondaryPosition().y * (double)100),
         MathKt.roundToInt(positionHolder.getPosition().getSecondaryPosition().z * (double)100),
         MathKt.roundToInt(Mth.wrapDegrees(positionHolder.getPosition().getFactorAlt()) / 3.0F),
         positionHolder.isEnabled(),
         positionHolder.isEnabledPrimary(),
         positionHolder.isEnabledSecondary(),
         positionHolder.getPosition().isInternalEnabled()
      );
   }

   private int resolveCountForPositionHolder(SwiftnessPhysicsPlanner.PositionHolder positionHolder, SwiftnessArenaGraph.Step step) {
      int idx = positionHolder.isEnabledPrimary() ? 2 : (positionHolder.isEnabled() ? 1 : 0);
      return idx * 10000 + MathKt.roundToInt(this.resolveDistanceForVec(positionHolder.getPosition().getPosition(), step) * (double)10);
   }

   private double computeDistance(SwiftnessPhysicsPlanner.PositionHolder positionHolder, SwiftnessArenaGraph.Step step) {
      double value = Math.hypot(
         step.getTargetSupport().getDistance() - positionHolder.getPosition().getDistanceSecondary(), step.getTargetSupport().getDistancePrimary() - positionHolder.getPosition().getDistanceInternal()
      );
      if (step.getMoveType() == SwiftnessArenaGraph.WalkOption.WALK) {
         return value * 8.0 + this.resolveDistanceForPosition(positionHolder.getPosition());
      } else if (positionHolder.isEnabledPrimary()) {
         return -100.0 - positionHolder.getDistance() * 10.0 + this.resolveDistanceForPosition(positionHolder.getPosition());
      } else if (positionHolder.isEnabled()) {
         return value * 5.0 + Math.abs(positionHolder.getPosition().getDistanceAlternate() - (double)step.getTargetSupport().getFeetY()) * 1.5;
      } else {
         double value2 = step.getGapBlocks() >= 3 ? -0.28 : 0.2;
         double value3 = this.resolveDistanceForVecPrimary(positionHolder.getPosition().getPosition(), step);
         return 20.0 + Math.abs(this.resolveDistanceForVec(positionHolder.getPosition().getPosition(), step) - value2) * 2.0 + value3 * 8.0;
      }
   }

   private List resolveItemsForPositionHolder(SwiftnessPhysicsPlanner.PositionHolder positionHolder) {
      ArrayList list = new ArrayList(positionHolder.getCount());

      for (SwiftnessPhysicsPlanner.PositionHolder positionHolder2 = positionHolder; (positionHolder2 != null ? positionHolder2.getFrame() : null) != null; positionHolder2 = positionHolder2.getPositionHolder()) {
         list.add(positionHolder2.getFrame());
      }

      CollectionsKt.reverse(list);
      return list;
   }

   private float resolveRatioForPosition(PlayerPhysicsSimulator playerPhysicsSimulator, SwiftnessArenaGraph.SupportArea supportArea) {
      return (float)(Math.atan2(-(supportArea.getDistance() - playerPhysicsSimulator.getDistanceSecondary()), supportArea.getDistancePrimary() - playerPhysicsSimulator.getDistanceInternal()) * 180.0 / Math.PI);
   }

   private float transformRatio(float floatVal, float floatVal2) {
      return floatVal + Mth.wrapDegrees(floatVal2 - floatVal);
   }

   private double resolveDistanceForVec(Vec3 vec, SwiftnessArenaGraph.Step step) {
      double value = step.getTargetSupport().getDistance() - step.getSourceSupport().getDistance();
      double value2 = step.getTargetSupport().getDistancePrimary() - step.getSourceSupport().getDistancePrimary();
      double value3 = Math.max(Math.hypot(value, value2), 1.0E-6);
      return ((vec.x - step.getSourceSupport().getDistance()) * value + (vec.z - step.getSourceSupport().getDistancePrimary()) * value2) / value3;
   }

   private boolean canHandleVec(Vec3 vec, SwiftnessArenaGraph.Step step) {
      double value = this.computeDistance(step);
      return this.resolveDistanceForVec(vec, step) >= value - 1.0;
   }

   private boolean canHandleEntryComparatorPrimary(SwiftnessArenaGraph.Step step) {
      return this.computeDistance(step) >= 2.75;
   }

   private double computeDistance(SwiftnessArenaGraph.Step step) {
      return Math.hypot(
         step.getTargetSupport().getDistance() - step.getSourceSupport().getDistance(), step.getTargetSupport().getDistancePrimary() - step.getSourceSupport().getDistancePrimary()
      );
   }

   private double resolveDistanceForVecPrimary(Vec3 vec, SwiftnessArenaGraph.Step step) {
      double value = step.getTargetSupport().getDistance() - step.getSourceSupport().getDistance();
      double value2 = step.getTargetSupport().getDistancePrimary() - step.getSourceSupport().getDistancePrimary();
      double value3 = Math.max(Math.hypot(value, value2), 1.0E-6);
      double value4 = vec.x - step.getSourceSupport().getDistance();
      double value5 = vec.z - step.getSourceSupport().getDistancePrimary();
      return Math.abs(value4 * value2 - value5 * value) / value3;
   }

   private boolean canHandleVecPrimary(Vec3 vec, SwiftnessArenaGraph.Step step) {
      return step.getGapBlocks() >= 3 || this.resolveDistanceForVec(vec, step) > (step.getGapBlocks() == 1 ? 0.55 : 0.65);
   }

   private double resolveDistanceForBoundsExtra(AABB bounds, SwiftnessArenaGraph.SupportArea... supportAreas) {
      SwiftnessArenaGraph.SupportArea[] supportAreas2 = supportAreas;
      if (supportAreas.length == 0) {
         throw new NoSuchElementException();
      } else {
         SwiftnessArenaGraph.SupportArea supportArea = supportAreas[0];
         int idx = 0;
         int minX = supportArea.getMinX();
         idx = 1;
         int lastIndex = ArraysKt.getLastIndex(supportAreas);
         for (; idx <= lastIndex; idx++) {
               SwiftnessArenaGraph.SupportArea supportArea2 = supportAreas2[idx];
               int minX2 = supportArea2.getMinX();
               if (minX > minX2) {
                  minX = minX2;
               }

         }

         double value = (double)minX;
         SwiftnessArenaGraph.SupportArea[] supportAreas3 = supportAreas;
         if (supportAreas.length == 0) {
            throw new NoSuchElementException();
         } else {
            SwiftnessArenaGraph.SupportArea supportArea3 = supportAreas[0];
            int index = 0;
            lastIndex = supportArea3.getMaxX();
            index = 1;
            int lastIndex2 = ArraysKt.getLastIndex(supportAreas);
            for (; index <= lastIndex2; index++) {
                  SwiftnessArenaGraph.SupportArea supportArea4 = supportAreas3[index];
                  int maxX = supportArea4.getMaxX();
                  if (lastIndex < maxX) {
                     lastIndex = maxX;
                  }

            }

            double value2 = (double)lastIndex + 1.0;
            SwiftnessArenaGraph.SupportArea[] supportAreas4 = supportAreas;
            if (supportAreas.length == 0) {
               throw new NoSuchElementException();
            } else {
               SwiftnessArenaGraph.SupportArea supportArea5 = supportAreas[0];
               int index2 = 0;
               lastIndex2 = supportArea5.getMinZ();
               index2 = 1;
               int lastIndex3 = ArraysKt.getLastIndex(supportAreas);
               for (; index2 <= lastIndex3; index2++) {
                     SwiftnessArenaGraph.SupportArea supportArea6 = supportAreas4[index2];
                     int minZ = supportArea6.getMinZ();
                     if (lastIndex2 > minZ) {
                        lastIndex2 = minZ;
                     }

               }

               double value3 = (double)lastIndex2;
               SwiftnessArenaGraph.SupportArea[] supportAreas5 = supportAreas;
               if (supportAreas.length == 0) {
                  throw new NoSuchElementException();
               } else {
                  SwiftnessArenaGraph.SupportArea supportArea7 = supportAreas[0];
                  int index3 = 0;
                  lastIndex3 = supportArea7.getMaxZ();
                  index3 = 1;
                  int lastIndex4 = ArraysKt.getLastIndex(supportAreas);
                  for (; index3 <= lastIndex4; index3++) {
                        SwiftnessArenaGraph.SupportArea supportArea8 = supportAreas5[index3];
                        int maxZ = supportArea8.getMaxZ();
                        if (lastIndex3 < maxZ) {
                           lastIndex3 = maxZ;
                        }

                  }

                  double value4 = (double)lastIndex3 + 1.0;
                  return Math.max(0.0, Math.min(bounds.maxX, value2) - Math.max(bounds.minX, value))
                     * Math.max(0.0, Math.min(bounds.maxZ, value4) - Math.max(bounds.minZ, value3));
               }
            }
         }
      }
   }

   private double resolveDistanceForPosition(PlayerPhysicsSimulator playerPhysicsSimulator) {
      return Math.hypot(playerPhysicsSimulator.getSecondaryPosition().x, playerPhysicsSimulator.getSecondaryPosition().z);
   }

   private boolean canHandleVec(Vec3 vec) {
      return Math.hypot(vec.x, vec.z) <= 0.02;
   }

   private double resolveDistanceForVecAlt(Vec3 vec, Vec3 vec2) {
      return Math.max(Math.abs(vec.x - vec2.x), Math.max(Math.abs(vec.y - vec2.y), Math.abs(vec.z - vec2.z)));
   }

   public static final boolean matchesEntryComparatorPrimary(SwiftnessArenaGraph.Step step, SwiftnessPhysicsPlanner.PositionHolder positionHolder) {
      return step.getMoveType() != SwiftnessArenaGraph.WalkOption.JUMP || positionHolder.isEnabledPrimary();
   }

   public static final boolean matchesEntryComparatorPrimaryPrimary(SwiftnessArenaGraph.Step step, SwiftnessPhysicsPlanner.PositionHolder positionHolder) {
      return INSTANCE.canHandlePosition(positionHolder.getPosition(), step.getTargetSupport());
   }

   public static final double computeDistance(SwiftnessPhysicsPlanner swiftnessPhysicsPlanner, Vec3 vec, Vec3 vec2) {
      return swiftnessPhysicsPlanner.resolveDistanceForVecAlt(vec, vec2);
   }

   public static final double computeDistanceAlt(SwiftnessPhysicsPlanner swiftnessPhysicsPlanner, PlayerPhysicsSimulator playerPhysicsSimulator, SwiftnessArenaGraph.SupportArea supportArea) {
      return swiftnessPhysicsPlanner.resolveDistanceForPosition(playerPhysicsSimulator, supportArea);
   }

   public static final double computeDistanceAlt(SwiftnessPhysicsPlanner swiftnessPhysicsPlanner, PlayerPhysicsSimulator playerPhysicsSimulator) {
      return swiftnessPhysicsPlanner.resolveDistanceForPosition(playerPhysicsSimulator);
   }

   public static final double computeDistanceExtra(SwiftnessPhysicsPlanner swiftnessPhysicsPlanner, SwiftnessPhysicsPlanner.PositionHolder positionHolder, SwiftnessArenaGraph.Step step) {
      return swiftnessPhysicsPlanner.computeDistance(positionHolder, step);
   }

   public static final class ExpectedState {
      public final Vec3 position;
      public final Vec3 velocity;
      public final boolean onGround;
      public final boolean sprinting;

      public ExpectedState(Vec3 position2, Vec3 velocity2, boolean onGround2, boolean sprinting2) {
         this.position = position2;
         this.velocity = velocity2;
         this.onGround = onGround2;
         this.sprinting = sprinting2;
      }

      public final boolean isOnGround() {
         return this.onGround;
      }

      public final boolean isSprinting() {
         return this.sprinting;
      }

      public final boolean isReady() {
         return SwiftnessPhysicsPlanner.computeDistance(SwiftnessPhysicsPlanner.INSTANCE, this.position, MinecraftAccessor.getPlayer().position()) <= 5.0E-4
            && SwiftnessPhysicsPlanner.computeDistance(SwiftnessPhysicsPlanner.INSTANCE, this.velocity, MinecraftAccessor.getPlayer().getDeltaMovement()) <= 5.0E-4
            && this.onGround == MinecraftAccessor.getPlayer().onGround();
      }

      @Override
      public String toString() {
         boolean sprinting2 = this.sprinting;
         boolean onGround2 = this.onGround;
         Vec3 velocity2 = this.velocity;
         Vec3 position2 = this.position;
         return "ExpectedState(position=" + position2 + ", velocity=" + velocity2 + ", onGround=" + onGround2 + ", sprinting=" + sprinting2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.position.hashCode();
         idx = idx * 31 + this.velocity.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.onGround);
         return idx * 31 + Boolean.hashCode(this.sprinting);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessPhysicsPlanner.ExpectedState)) {
            return false;
         } else {
            SwiftnessPhysicsPlanner.ExpectedState expectedState = (SwiftnessPhysicsPlanner.ExpectedState)other;
            if (!Objects.equals(this.position, expectedState.position)) {
               return false;
            } else if (!Objects.equals(this.velocity, expectedState.velocity)) {
               return false;
            } else {
               return !(this.onGround != expectedState.onGround) && (this.sprinting == expectedState.sprinting);
            }
         }
      }
   }

   public static final class Input {
      public final float forward;
      public final float strafe;
      public final boolean jump;
      public final boolean sprint;

      public Input(float forward2, float strafe2, boolean jump2, boolean sprint2) {
         this.forward = forward2;
         this.strafe = strafe2;
         this.jump = jump2;
         this.sprint = sprint2;
      }

      public final float getForward() {
         return this.forward;
      }

      public final float getStrafe() {
         return this.strafe;
      }

      public final boolean isJump() {
         return this.jump;
      }

      public final boolean isSprint() {
         return this.sprint;
      }

      public final SwiftnessPhysicsPlanner.Input resolveInputForRatio(float floatVal, float floatVal2, boolean flag, boolean flag2) {
         return new SwiftnessPhysicsPlanner.Input(floatVal, floatVal2, flag, flag2);
      }

      public static SwiftnessPhysicsPlanner.Input copyWithDefaults(
         SwiftnessPhysicsPlanner.Input input, float floatVal, float floatVal2, boolean flag, boolean flag2, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            floatVal = input.forward;
         }

         if ((idx & 2) != 0) {
            floatVal2 = input.strafe;
         }

         if ((idx & 4) != 0) {
            flag = input.jump;
         }

         if ((idx & 8) != 0) {
            flag2 = input.sprint;
         }

         return input.resolveInputForRatio(floatVal, floatVal2, flag, flag2);
      }

      @Override
      public String toString() {
         boolean sprint2 = this.sprint;
         boolean jump2 = this.jump;
         float strafe2 = this.strafe;
         float forward2 = this.forward;
         return "Input(forward=" + forward2 + ", strafe=" + strafe2 + ", jump=" + jump2 + ", sprint=" + sprint2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Float.hashCode(this.forward);
         idx = idx * 31 + Float.hashCode(this.strafe);
         idx = idx * 31 + Boolean.hashCode(this.jump);
         return idx * 31 + Boolean.hashCode(this.sprint);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessPhysicsPlanner.Input)) {
            return false;
         } else {
            SwiftnessPhysicsPlanner.Input input = (SwiftnessPhysicsPlanner.Input)other;
            if (Float.compare(this.forward, input.forward) != 0) {
               return false;
            } else if (Float.compare(this.strafe, input.strafe) != 0) {
               return false;
            } else {
               return !(this.jump != input.jump) && (this.sprint == input.sprint);
            }
         }
      }
   }

   public static final class DataHolder {
      public final SwiftnessArenaGraph.Step entryComparatorPrimary;
      public final List items;
      public int tickCounter;

      public DataHolder(SwiftnessArenaGraph.Step entryComparatorPrimary2, List items2) {
         this.entryComparatorPrimary = entryComparatorPrimary2;
         this.items = items2;
      }

      public final SwiftnessArenaGraph.Step getEntryComparatorPrimary() {
         return this.entryComparatorPrimary;
      }

      public final boolean isReady() {
         return this.tickCounter >= this.items.size();
      }

      public final boolean isReadyPrimary() {
         return this.entryComparatorPrimary.getMoveType() == SwiftnessArenaGraph.WalkOption.JUMP
            && this.tickCounter > 0
            && !((SwiftnessPhysicsPlanner.Frame)this.items.get(this.tickCounter - 1)).getExpected().isOnGround();
      }

      public final boolean isReadySecondary() {
         return this.tickCounter == 0 || ((SwiftnessPhysicsPlanner.Frame)this.items.get(this.tickCounter - 1)).getExpected().isReady();
      }

      public final SwiftnessPhysicsPlanner.Frame getFrame() {
         List items2 = this.items;
         int idx = this.tickCounter++;
         return (SwiftnessPhysicsPlanner.Frame)CollectionsKt.getOrNull(items2, idx);
      }
   }

   public static final class StateKey {
      public final int xValue;
      public final int yValue;
      public final int zValue;
      public final int velocityX;
      public final int velocityY;
      public final int velocityZ;
      public final int yaw;
      public final boolean airborne;
      public final boolean landed;
      public final boolean runupStarted;
      public final boolean sprinting;

      public StateKey(int xValue2, int yValue2, int zValue2, int velocityX2, int velocityY2, int velocityZ2, int yaw2, boolean airborne2, boolean landed2, boolean runupStarted2, boolean sprinting2) {
         this.xValue = xValue2;
         this.yValue = yValue2;
         this.zValue = zValue2;
         this.velocityX = velocityX2;
         this.velocityY = velocityY2;
         this.velocityZ = velocityZ2;
         this.yaw = yaw2;
         this.airborne = airborne2;
         this.landed = landed2;
         this.runupStarted = runupStarted2;
         this.sprinting = sprinting2;
      }

      @Override
      public String toString() {
         boolean sprinting2 = this.sprinting;
         boolean runupStarted2 = this.runupStarted;
         boolean landed2 = this.landed;
         boolean airborne2 = this.airborne;
         int yaw2 = this.yaw;
         int velocityZ2 = this.velocityZ;
         int velocityY2 = this.velocityY;
         int velocityX2 = this.velocityX;
         int zValue2 = this.zValue;
         int yValue2 = this.yValue;
         int xValue2 = this.xValue;
         return "StateKey(x="
            + xValue2
            + ", y="
            + yValue2
            + ", z="
            + zValue2
            + ", velocityX="
            + velocityX2
            + ", velocityY="
            + velocityY2
            + ", velocityZ="
            + velocityZ2
            + ", yaw="
            + yaw2
            + ", airborne="
            + airborne2
            + ", landed="
            + landed2
            + ", runupStarted="
            + runupStarted2
            + ", sprinting="
            + sprinting2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.xValue);
         idx = idx * 31 + Integer.hashCode(this.yValue);
         idx = idx * 31 + Integer.hashCode(this.zValue);
         idx = idx * 31 + Integer.hashCode(this.velocityX);
         idx = idx * 31 + Integer.hashCode(this.velocityY);
         idx = idx * 31 + Integer.hashCode(this.velocityZ);
         idx = idx * 31 + Integer.hashCode(this.yaw);
         idx = idx * 31 + Boolean.hashCode(this.airborne);
         idx = idx * 31 + Boolean.hashCode(this.landed);
         idx = idx * 31 + Boolean.hashCode(this.runupStarted);
         return idx * 31 + Boolean.hashCode(this.sprinting);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessPhysicsPlanner.StateKey)) {
            return false;
         } else {
            SwiftnessPhysicsPlanner.StateKey stateKey = (SwiftnessPhysicsPlanner.StateKey)other;
            if (this.xValue != stateKey.xValue) {
               return false;
            } else if (this.yValue != stateKey.yValue) {
               return false;
            } else if (this.zValue != stateKey.zValue) {
               return false;
            } else if (this.velocityX != stateKey.velocityX) {
               return false;
            } else if (this.velocityY != stateKey.velocityY) {
               return false;
            } else if (this.velocityZ != stateKey.velocityZ) {
               return false;
            } else if (this.yaw != stateKey.yaw) {
               return false;
            } else if (this.airborne != stateKey.airborne) {
               return false;
            } else if (this.landed != stateKey.landed) {
               return false;
            } else {
               return !(this.runupStarted != stateKey.runupStarted) && (this.sprinting == stateKey.sprinting);
            }
         }
      }
   }

   public static final class EntryComparator implements Comparator {
      public final Comparator comparator;

      public EntryComparator(Comparator comparator2) {
         this.comparator = comparator2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            SwiftnessPhysicsPlanner.PositionHolder positionHolder = (SwiftnessPhysicsPlanner.PositionHolder)obj;
            Comparable comparable = SwiftnessPhysicsPlanner.computeDistanceAlt(SwiftnessPhysicsPlanner.INSTANCE, positionHolder.getPosition());
            positionHolder = (SwiftnessPhysicsPlanner.PositionHolder)obj2;
            Comparable comparable2 = comparable;
            index = ComparisonsKt.compareValues(comparable2, SwiftnessPhysicsPlanner.computeDistanceAlt(SwiftnessPhysicsPlanner.INSTANCE, positionHolder.getPosition()));
         }

         return index;
      }
   }

   public static final class Frame {
      public final SwiftnessPhysicsPlanner.Command command;
      public final SwiftnessPhysicsPlanner.ExpectedState expected;

      public Frame(SwiftnessPhysicsPlanner.Command command2, SwiftnessPhysicsPlanner.ExpectedState expected2) {
         this.command = command2;
         this.expected = expected2;
      }

      public final SwiftnessPhysicsPlanner.Command getCommand() {
         return this.command;
      }

      public final SwiftnessPhysicsPlanner.ExpectedState getExpected() {
         return this.expected;
      }

      @Override
      public String toString() {
         return "Frame(command=" + this.command + ", expected=" + this.expected + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.command.hashCode();
         return idx * 31 + this.expected.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessPhysicsPlanner.Frame)) {
            return false;
         } else {
            SwiftnessPhysicsPlanner.Frame frame = (SwiftnessPhysicsPlanner.Frame)other;
            return (Objects.equals(this.command, frame.command)) && (Objects.equals(this.expected, frame.expected));
         }
      }
   }

   public static final class Command {
      public final float yaw;
      public final boolean forward;
      public final boolean back;
      public final boolean left;
      public final boolean right;
      public final boolean jump;
      public final boolean sprint;

      public Command(float yaw2, boolean forward2, boolean back2, boolean left2, boolean right2, boolean jump2, boolean sprint2) {
         this.yaw = yaw2;
         this.forward = forward2;
         this.back = back2;
         this.left = left2;
         this.right = right2;
         this.jump = jump2;
         this.sprint = sprint2;
      }

      public final float getYaw() {
         return this.yaw;
      }

      public final boolean isForward() {
         return this.forward;
      }

      public final boolean isBack() {
         return this.back;
      }

      public final boolean isLeft() {
         return this.left;
      }

      public final boolean isRight() {
         return this.right;
      }

      public final boolean isJump() {
         return this.jump;
      }

      public final boolean isSprint() {
         return this.sprint;
      }

      @Override
      public String toString() {
         boolean sprint2 = this.sprint;
         boolean jump2 = this.jump;
         boolean right2 = this.right;
         boolean left2 = this.left;
         boolean back2 = this.back;
         boolean forward2 = this.forward;
         float yaw2 = this.yaw;
         return "Command(yaw="
            + yaw2
            + ", forward="
            + forward2
            + ", back="
            + back2
            + ", left="
            + left2
            + ", right="
            + right2
            + ", jump="
            + jump2
            + ", sprint="
            + sprint2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Float.hashCode(this.yaw);
         idx = idx * 31 + Boolean.hashCode(this.forward);
         idx = idx * 31 + Boolean.hashCode(this.back);
         idx = idx * 31 + Boolean.hashCode(this.left);
         idx = idx * 31 + Boolean.hashCode(this.right);
         idx = idx * 31 + Boolean.hashCode(this.jump);
         return idx * 31 + Boolean.hashCode(this.sprint);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SwiftnessPhysicsPlanner.Command)) {
            return false;
         } else {
            SwiftnessPhysicsPlanner.Command command = (SwiftnessPhysicsPlanner.Command)other;
            if (Float.compare(this.yaw, command.yaw) != 0) {
               return false;
            } else if (this.forward != command.forward) {
               return false;
            } else if (this.back != command.back) {
               return false;
            } else if (this.left != command.left) {
               return false;
            } else if (this.right != command.right) {
               return false;
            } else {
               return !(this.jump != command.jump) && (this.sprint == command.sprint);
            }
         }
      }
   }

   public static final class PositionHolder {
      public final PlayerPhysicsSimulator position;
      public final SwiftnessPhysicsPlanner.PositionHolder positionHolder;
      public final SwiftnessPhysicsPlanner.Frame frame;
      public final int count;
      public final int countPrimary;
      public final boolean enabled;
      public final boolean enabledPrimary;
      public final boolean enabledSecondary;
      public final double distance;

      public PositionHolder(
         PlayerPhysicsSimulator position2,
         SwiftnessPhysicsPlanner.PositionHolder positionHolder2,
         SwiftnessPhysicsPlanner.Frame frame2,
         int count2,
         int countPrimary2,
         boolean enabled2,
         boolean enabledPrimary2,
         boolean enabledSecondary2,
         double distance2
      ) {
         this.position = position2;
         this.positionHolder = positionHolder2;
         this.frame = frame2;
         this.count = count2;
         this.countPrimary = countPrimary2;
         this.enabled = enabled2;
         this.enabledPrimary = enabledPrimary2;
         this.enabledSecondary = enabledSecondary2;
         this.distance = distance2;
      }

      public final PlayerPhysicsSimulator getPosition() {
         return this.position;
      }

      public final SwiftnessPhysicsPlanner.PositionHolder getPositionHolder() {
         return this.positionHolder;
      }

      public final SwiftnessPhysicsPlanner.Frame getFrame() {
         return this.frame;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final boolean isEnabledPrimary() {
         return this.enabledPrimary;
      }

      public final boolean isEnabledSecondary() {
         return this.enabledSecondary;
      }

      public final double getDistance() {
         return this.distance;
      }
   }


   public static final class EntryComparatorSecondary implements Comparator {
      public final Comparator comparator;
      public final SwiftnessArenaGraph.Step entryComparatorPrimary;

      public EntryComparatorSecondary(Comparator comparator2, SwiftnessArenaGraph.Step entryComparatorPrimary2) {
         this.comparator = comparator2;
         this.entryComparatorPrimary = entryComparatorPrimary2;
      }

      @Override
      public final int compare(Object obj, Object obj2) {
         int idx = this.comparator.compare(obj, obj2);
         int index;
         if (idx != 0) {
            index = idx;
         } else {
            SwiftnessPhysicsPlanner.PositionHolder positionHolder = (SwiftnessPhysicsPlanner.PositionHolder)obj2;
            Comparable comparable = Math.min(
               positionHolder.getDistance(), SwiftnessPhysicsPlanner.computeDistanceAlt(SwiftnessPhysicsPlanner.INSTANCE, positionHolder.getPosition(), this.entryComparatorPrimary.getTargetSupport())
            );
            positionHolder = (SwiftnessPhysicsPlanner.PositionHolder)obj;
            Comparable comparable2 = comparable;
            index = ComparisonsKt.compareValues(
               comparable2,
               Math.min(positionHolder.getDistance(), SwiftnessPhysicsPlanner.computeDistanceAlt(SwiftnessPhysicsPlanner.INSTANCE, positionHolder.getPosition(), this.entryComparatorPrimary.getTargetSupport()))
            );
         }

         return index;
      }
   }

}
