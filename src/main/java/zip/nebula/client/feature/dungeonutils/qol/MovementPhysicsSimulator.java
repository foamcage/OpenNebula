package zip.nebula.client.feature.dungeonutils.qol;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Triple;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
public final class MovementPhysicsSimulator {
   public static final MovementPhysicsSimulator.Companion COMPANION = new MovementPhysicsSimulator.Companion(null);
   public final Vec3 position;
   public final Vec3 secondaryPosition;
   public final double amount;
   public final int count;
   public final int secondaryCount;
   public final List items;
   public final List secondaryItems;
   public final MovementPhysicsSimulator.Input entry;
   public final MovementPhysicsSimulator.Input secondaryEntry;
   public final MovementPhysicsSimulator.Input altEntry;
   public final MovementPhysicsSimulator.Input fallbackEntry;
   public List altItems;
   public double secondaryAmount;
   public static final MovementPhysicsSimulator.Input extraEntry = new MovementPhysicsSimulator.Input(true);

   public MovementPhysicsSimulator(Vec3 position2, WalkDirection walkDirection, Vec3 secondaryPosition2) {
      super();
      this.position = position2;
      this.secondaryPosition = secondaryPosition2;
      this.amount = this.position.subtract(this.secondaryPosition).horizontalDistance();

      this.count = switch (walkDirection) {
         case Forward -> 1;
         case Back -> -1;
         default -> 0;
      };

      this.secondaryCount = switch (walkDirection) {
         case Left -> 1;
         case Right -> -1;
         default -> 0;
      };
      List listBuilder = CollectionsKt.createListBuilder();
      if (this.count > 0) {
         listBuilder.add(new MovementPhysicsSimulator.Input(this.count, this.secondaryCount, true));
      }

      listBuilder.add(new MovementPhysicsSimulator.Input(this.count, this.secondaryCount));
      listBuilder.add(new MovementPhysicsSimulator.Input(0, 0, false, false, 15, null));
      listBuilder.add(new MovementPhysicsSimulator.Input(-this.count, -this.secondaryCount));
      listBuilder.add(new MovementPhysicsSimulator.Input(this.count, this.secondaryCount, false, true, 4, null));
      listBuilder.add(new MovementPhysicsSimulator.Input(true));
      listBuilder.add(new MovementPhysicsSimulator.Input(-this.count, -this.secondaryCount, false, true, 4, null));
      this.items = CollectionsKt.build(listBuilder);
      listBuilder = CollectionsKt.createListBuilder();
      List list = listBuilder;
      Integer[] intVals = new Integer[]{-1, 1};
      Iterator it = CollectionsKt.listOf(intVals).iterator();

      while (it.hasNext()) {
         int idx = ((Number)it.next()).intValue();
         list.add(new MovementPhysicsSimulator.Input(this.secondaryCount * idx, this.count * idx));
         list.add(new MovementPhysicsSimulator.Input(this.secondaryCount * idx, this.count * idx, false, true, 4, null));
      }

      this.secondaryItems = CollectionsKt.build(listBuilder);
      this.entry = new MovementPhysicsSimulator.Input(this.count, this.secondaryCount, this.count > 0);
      this.secondaryEntry = new MovementPhysicsSimulator.Input(this.count, this.secondaryCount, false, true, 4, null);
      this.altEntry = new MovementPhysicsSimulator.Input(-this.count, -this.secondaryCount);
      this.fallbackEntry = new MovementPhysicsSimulator.Input(-this.count, -this.secondaryCount, false, true, 4, null);
      this.altItems = CollectionsKt.emptyList();
      this.secondaryAmount = Double.NaN;
   }

   public final double resolveSecondaryPosition(MovementPhysicsSimulator.Contract contract) {
      return Math.abs(contract.getPosition().subtract(this.secondaryPosition).horizontalDistance() - this.amount);
   }

   public final boolean canHandleEntry(MovementPhysicsSimulator.Contract contract) {
      return this.resolveSecondaryPosition(contract) <= this.resolveSecondaryAmount(contract)
         && this.canHandleEntrySecondary(contract)
         && contract.getPosition().subtract(this.position).horizontalDistance() <= this.resolveSecondaryAmount(contract) + 0.15
         && contract.getPosition().subtract(this.secondaryPosition).multiply(1.0, 0.0, 1.0).dot(this.position.subtract(this.secondaryPosition).multiply(1.0, 0.0, 1.0)) >= 0.0;
   }

   private double resolveSecondaryAmount(MovementPhysicsSimulator.Contract contract) {
      if (Double.isNaN(this.secondaryAmount)) {
         MovementPhysicsSimulator.Contract contract2 = null;
         contract2 = contract;
         double value = 0.0;
         byte sizeDp = 12;

         for (int i = 0; i < sizeDp; i++) {
            MovementPhysicsSimulator.Contract contract3 = contract2.simulateStep(this.secondaryEntry);
            value = contract3.getPosition().subtract(contract2.getPosition()).horizontalDistance();
            contract2 = contract3;
         }

         this.secondaryAmount = RangesKt.coerceIn(value / (double)2 + 0.02, 0.1, 0.25);
      }

      return this.secondaryAmount;
   }

   private boolean canHandleEntrySecondary(MovementPhysicsSimulator.Contract contract) {
      return contract.isOnGround() && contract.getVelocity().horizontalDistanceSqr() < 9.0E-6;
   }

   private MovementPhysicsSimulator.Key resolveEntry(MovementPhysicsSimulator.Contract contract) {
      return new MovementPhysicsSimulator.Key(
         MathKt.roundToInt(contract.getPosition().x * (double)200),
         MathKt.roundToInt(contract.getPosition().y * (double)200),
         MathKt.roundToInt(contract.getPosition().z * (double)200),
         MathKt.roundToInt(contract.getVelocity().x * (double)1000),
         MathKt.roundToInt(contract.getVelocity().y * (double)1000),
         MathKt.roundToInt(contract.getVelocity().z * (double)1000),
         contract.getMovementFlags(),
         contract.isOnGround()
      );
   }

   private double resolveAmount(MovementPhysicsSimulator.Contract contract) {
      return RangesKt.coerceAtLeast(this.resolveSecondaryPosition(contract) - this.resolveSecondaryAmount(contract), 0.0)
         + contract.getPosition().subtract(this.position).horizontalDistance() * 0.1
         + contract.getVelocity().horizontalDistance() * 0.6
         + (contract.isOnGround() ? 0.0 : 0.2 + Math.abs(contract.getVelocity().y) * 0.2);
   }

   private double resolvePosition(MovementPhysicsSimulator.Contract contract, Vec3 vec) {
      return contract.getPosition().subtract(this.position).dot(vec);
   }

   private MovementPhysicsSimulator.Entry findEntry(MovementPhysicsSimulator.Contract contract, MovementPhysicsSimulator.Contract contract2) {
      MovementPhysicsSimulator.Contract contract3 = contract2;

      for (int i = 0; i < 61; i++) {
         if (this.canHandleEntrySecondary(contract3)) {
            return new MovementPhysicsSimulator.Entry(contract3, i);
         }

         contract3 = contract3.simulateStep(extraEntry);
         if (!this.canHandleEntry(contract, contract3)) {
            return null;
         }
      }

      return null;
   }

   private boolean hasEntry(MovementPhysicsSimulator.Contract contract, List list) {
      MovementPhysicsSimulator.Contract contract2 = contract;

      for (MovementPhysicsSimulator.Input input : ((Iterable<MovementPhysicsSimulator.Input>)(list))) {
         contract2 = contract2.simulateStep(input);
         if (!this.canHandleEntry(contract, contract2)) {
            return false;
         }
      }

      MovementPhysicsSimulator.Entry entry2 = this.findEntry(contract, contract2);
      boolean flag;
      if (entry2 != null) {
         MovementPhysicsSimulator.Entry entry3 = entry2;
         flag = this.canHandleEntry(entry3.getEntry());
      } else {
         flag = false;
      }

      return flag;
   }

   public final MovementPhysicsSimulator.Input resolveAltItems(MovementPhysicsSimulator.Contract contract) {
      if (this.canHandleEntry(contract)) {
         return null;
      } else if (this.hasEntry(contract, this.altItems)) {
         MovementPhysicsSimulator.Input input = (MovementPhysicsSimulator.Input)CollectionsKt.firstOrNull(this.altItems);
         if (input == null) {
            input = extraEntry;
         }

         MovementPhysicsSimulator.Input input2 = input;
         this.altItems = CollectionsKt.drop(this.altItems, 1);
         return input2;
      } else {
         Vec3 vec = MovementPhysicsSimulator.Companion.resolvePosition(COMPANION, contract.getYRot(), this.count, this.secondaryCount);
         MovementPhysicsSimulator.Contract contract2 = contract.simulateStep(this.entry);
         if (this.canHandleEntry(contract, contract2)) {
            MovementPhysicsSimulator.Entry entry2 = this.findEntry(contract, contract2);
            if (entry2 != null && this.resolvePosition(entry2.getEntry(), vec) < -this.resolveSecondaryAmount(contract)) {
               this.altItems = CollectionsKt.emptyList();
               return this.entry;
            }
         }

         List list = this.resolveItems(contract, vec);
         if (list == null) {
            list = this.resolvePositionSecondary(contract, vec);
         }

         List list2 = list;
         this.altItems = CollectionsKt.drop(list2, 1);
         MovementPhysicsSimulator.Input input3 = (MovementPhysicsSimulator.Input)CollectionsKt.firstOrNull(list2);
         if (input3 == null) {
            input3 = extraEntry;
         }

         return input3;
      }
   }

   private List resolveItems(MovementPhysicsSimulator.Contract contract, Vec3 vec) {
      double value = this.resolveSecondaryAmount(contract);
      List list = null;
      double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;
      Triple[] triples = new Triple[]{new Triple(1, this.entry, this.secondaryEntry), new Triple(-1, this.altEntry, this.fallbackEntry)};

      for (Triple triple : CollectionsKt.listOf(triples)) {
         int idx = ((Number)triple.component1()).intValue();
         MovementPhysicsSimulator.Input input = (MovementPhysicsSimulator.Input)triple.component2();
         MovementPhysicsSimulator.Input input2 = (MovementPhysicsSimulator.Input)triple.component3();
         MovementPhysicsSimulator.Contract contract2 = contract;
         List list2 = new ArrayList();
         double NEGATIVE_INFINITY = Double.NEGATIVE_INFINITY;

         for (int i = 0; i < 21; i++) {
            if (i > 0) {
               contract2 = contract2.simulateStep(input);
               if (!this.canHandleEntry(contract, contract2)) {
                  break;
               }

               list2.add(input);
            }

            MovementPhysicsSimulator.Contract contract3 = contract2;
            List list3 = CollectionsKt.toMutableList(list2);
            double NEGATIVE_INFINITY2 = Double.NEGATIVE_INFINITY;
            double NaN = Double.NaN;

            for (int j = 0; j < 21; j++) {
               if (j > 0) {
                  contract3 = contract3.simulateStep(input2);
                  if (!this.canHandleEntry(contract, contract3)) {
                     break;
                  }

                  list3.add(input2);
               }

               MovementPhysicsSimulator.Entry entry2 = this.findEntry(contract, contract3);
               if (entry2 == null) {
                  break;
               }

               MovementPhysicsSimulator.Entry entry3 = entry2;
               if (this.canHandleEntry(entry3.getEntry())) {
                  double value2 = (double)(list3.size() + entry3.getCount()) + 3.0 * this.resolveSecondaryPosition(entry3.getEntry()) / value;
                  if (value2 < POSITIVE_INFINITY) {
                     POSITIVE_INFINITY = value2;
                     Collection collection = list3;
                     int count2 = entry3.getCount();
                     Collection collection2 = collection;
                     ArrayList list4 = new ArrayList(count2);

                     for (int k = 0; k < count2; k++) {
                        list4.add(extraEntry);
                     }

                     list = CollectionsKt.plus(collection2, list4);
                  }
               }

               double value3 = (double)idx * this.resolvePosition(entry3.getEntry(), vec);
               if (j == 0) {
                  NaN = value3;
               }

               if (value3 > value || value3 <= NEGATIVE_INFINITY2 + 1.0E-4) {
                  break;
               }

               NEGATIVE_INFINITY2 = value3;
            }

            if (Double.isNaN(NaN) || NaN > value || NaN <= NEGATIVE_INFINITY + 1.0E-4) {
               break;
            }

            NEGATIVE_INFINITY = NaN;
         }
      }

      return list;
   }

   private List resolvePositionSecondary(MovementPhysicsSimulator.Contract contract, Vec3 vec) {
      List list = !(resolveAmount(vec, this.position.subtract(contract.getPosition())) > 0.03) && !(resolveAmount(vec, contract.getVelocity()) >= 0.003)
         ? this.items
         : CollectionsKt.plus(this.items, this.secondaryItems);
      ObjectRef objectRef = new ObjectRef();
      MovementPhysicsSimulator.Branch branch = new MovementPhysicsSimulator.Branch(contract, CollectionsKt.emptyList(), this.resolveAmount(contract));
      updateMovementPhysics(this, objectRef, contract, branch);
      if (!this.altItems.isEmpty()) {
         MovementPhysicsSimulator.Contract contract2 = contract;
         Iterator it = this.altItems.iterator();
         int idx = 0;

         while (it.hasNext()) {
            int index = idx++;
            MovementPhysicsSimulator.Input input = (MovementPhysicsSimulator.Input)it.next();
            contract2 = contract2.simulateStep(input);
            if (!this.canHandleEntry(contract, contract2)) {
               break;
            }

            MovementPhysicsSimulator.Branch branch2 = new MovementPhysicsSimulator.Branch(contract2, CollectionsKt.take(this.altItems, index + 1), this.resolveAmount(contract2));
            if (branch2.getScore() < branch.getScore()) {
               branch = branch2;
            }

            if (this.canHandleEntry(contract2)) {
               MovementPhysicsSimulator.Branch element = (MovementPhysicsSimulator.Branch)objectRef.element;
               if (element == null
                  || branch2.getInputs().size() < element.getInputs().size()
                  || branch2.getInputs().size() == element.getInputs().size() && this.resolveSecondaryPosition(contract2) < this.resolveSecondaryPosition(element.getState())) {
                  objectRef.element = branch2;
               }
               break;
            }
         }
      }

      List list2 = CollectionsKt.listOf(new MovementPhysicsSimulator.Branch(contract, CollectionsKt.emptyList(), this.resolveAmount(contract)));

      for (int i = 1; i < 25 && (objectRef.element == null || i <= ((MovementPhysicsSimulator.Branch)objectRef.element).getInputs().size()); i++) {
         HashMap map = new HashMap();

         for (MovementPhysicsSimulator.Branch branch3 : ((Iterable<MovementPhysicsSimulator.Branch>)(list2))) {
            MovementPhysicsSimulator.Contract stateComponent = branch3.getStateComponent();
            List inputsComponent = branch3.getInputsComponent();

            for (MovementPhysicsSimulator.Input input2 : ((Iterable<MovementPhysicsSimulator.Input>)(list))) {
               MovementPhysicsSimulator.Contract contract3 = stateComponent.simulateStep(input2);
               if (this.canHandleEntry(contract, contract3)) {
                  MovementPhysicsSimulator.Branch branch4 = new MovementPhysicsSimulator.Branch(contract3, CollectionsKt.plus(inputsComponent, input2), this.resolveAmount(contract3));
                  if (this.canHandleEntry(contract3)) {
                     MovementPhysicsSimulator.Branch element2 = (MovementPhysicsSimulator.Branch)objectRef.element;
                     if (element2 == null
                        || i < element2.getInputs().size()
                        || i == element2.getInputs().size() && this.resolveSecondaryPosition(contract3) < this.resolveSecondaryPosition(element2.getState())) {
                        objectRef.element = branch4;
                     }
                  }

                  if (branch4.getScore() < branch.getScore() - 1.0E-9
                     || Math.abs(branch4.getScore() - branch.getScore()) <= 1.0E-9 && branch4.getInputs().size() < branch.getInputs().size()) {
                     branch = branch4;
                  }

                  MovementPhysicsSimulator.Key key = this.resolveEntry(contract3);
                  MovementPhysicsSimulator.Branch branch5 = (MovementPhysicsSimulator.Branch)map.get(key);
                  if (branch5 == null || branch4.getScore() < branch5.getScore()) {
                     map.put(key, branch4);
                  }
               }
            }
         }

         if (objectRef.element != null && ((MovementPhysicsSimulator.Branch)objectRef.element).getInputs().size() <= i) {
            break;
         }

         Iterable values = map.values();
         list2 = CollectionsKt.take(CollectionsKt.sortedWith(values, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         MovementPhysicsSimulator.Branch cmpBranch = (MovementPhysicsSimulator.Branch)_cmpA1;
         Comparable cmpScore = cmpBranch.getScore();
         cmpBranch = (MovementPhysicsSimulator.Branch)_cmpB1;
         Comparable cmpComparable = cmpScore;
         return ComparisonsKt.compareValues(cmpComparable, cmpBranch.getScore());
      })), 24);
         values = CollectionsKt.take(list2, 4);

         for (Object item : values) {
            MovementPhysicsSimulator.Branch branch6 = (MovementPhysicsSimulator.Branch)item;
            updateMovementPhysics(this, objectRef, contract, branch6);
         }

         if (list2.isEmpty()) {
            break;
         }
      }

      MovementPhysicsSimulator.Branch element3 = (MovementPhysicsSimulator.Branch)objectRef.element;
      if ((MovementPhysicsSimulator.Branch)objectRef.element == null) {
         element3 = branch;
      }

      return element3.getInputs();
   }

   private boolean canHandleEntry(MovementPhysicsSimulator.Contract contract, MovementPhysicsSimulator.Contract contract2) {
      return Math.abs(contract2.getPosition().x) <= Double.MAX_VALUE
         && Math.abs(contract2.getPosition().y) <= Double.MAX_VALUE
         && Math.abs(contract2.getPosition().z) <= Double.MAX_VALUE
         && Math.abs(contract2.getVelocity().lengthSqr()) <= Double.MAX_VALUE
         && contract2.getPosition().y >= contract.getPosition().y - 0.6;
   }

   private static final double resolveAmount(Vec3 vec, Vec3 vec2) {
      return Math.abs(vec2.x * vec.z - vec2.z * vec.x);
   }

   private static final void updateMovementPhysics(MovementPhysicsSimulator movementPhysicsSimulator, ObjectRef objectRef, MovementPhysicsSimulator.Contract contract, MovementPhysicsSimulator.Branch branch) {
      if (!(movementPhysicsSimulator.resolveSecondaryPosition(branch.getState()) > 0.3)) {
         MovementPhysicsSimulator.Contract contract2 = null;
         contract2 = branch.getState();
         MovementPhysicsSimulator.Input input = (MovementPhysicsSimulator.Input)CollectionsKt.lastOrNull(branch.getInputs());
         MovementPhysicsSimulator.Input input2 = new MovementPhysicsSimulator.Input(((input != null) && (input.isSneak())));
         List list = CollectionsKt.toMutableList(branch.getInputs());
         byte sizeDp = 60;
         int idx = 0;

         for (; idx < sizeDp; idx++) {
            if (movementPhysicsSimulator.canHandleEntry(contract2)) {
               MovementPhysicsSimulator.Branch element = (MovementPhysicsSimulator.Branch)objectRef.element;
               if (element == null
                  || list.size() < element.getInputs().size()
                  || list.size() == element.getInputs().size() && movementPhysicsSimulator.resolveSecondaryPosition(contract2) < movementPhysicsSimulator.resolveSecondaryPosition(element.getState())) {
                  objectRef.element = new MovementPhysicsSimulator.Branch(contract2, CollectionsKt.toList(list), movementPhysicsSimulator.resolveAmount(contract2));
               }

               return;
            }

            if (movementPhysicsSimulator.canHandleEntrySecondary(contract2)) {
               break;
            }

            MovementPhysicsSimulator.Branch element2 = (MovementPhysicsSimulator.Branch)objectRef.element;
            boolean flag;
            if ((MovementPhysicsSimulator.Branch)objectRef.element != null) {
               MovementPhysicsSimulator.Branch branch2 = element2;
               flag = list.size() >= branch2.getInputs().size();
            } else {
               flag = false;
            }

            if (flag) {
               break;
            }

            contract2 = contract2.simulateStep(input2);
            if (!movementPhysicsSimulator.canHandleEntry(contract, contract2)) {
               return;
            }

            list.add(input2);
         }
      }
   }

   public static final class Companion {
      public Companion() {
      }

      private Vec3 resolvePosition(float floatVal, int idx, int index) {
         float amount2 = floatVal * (float) (Math.PI / 180.0);
         return new Vec3(
               (double)index * (double)Mth.cos((double)amount2) - (double)idx * (double)Mth.sin((double)amount2),
               0.0,
               (double)idx * (double)Mth.cos((double)amount2) + (double)index * (double)Mth.sin((double)amount2)
            )
            .normalize();
      }

      public final Vec3 resolvePosition(Vec3 vec, double doubleVal, Vec3 vec2, float floatVal, WalkDirection walkDirection) {
         if (!(Math.abs(doubleVal) <= Double.MAX_VALUE) || !(doubleVal >= 0.0) || !(Math.abs(floatVal) <= Float.MAX_VALUE)) {
            String str = "Invalid walk distance or rotation.";
            throw new IllegalArgumentException(str.toString());
         } else {
            byte sizeDp = switch (walkDirection) {
               case Forward -> 1;
               case Back -> -1;
               default -> 0;
            };

            byte sizeDp2 = switch (walkDirection) {
               case Left -> 1;
               case Right -> -1;
               default -> 0;
            };
            Vec3 vec3 = this.resolvePosition(floatVal, sizeDp, sizeDp2);
            Vec3 vec4 = vec2.subtract(vec).multiply(1.0, 0.0, 1.0);
            if (vec4.lengthSqr() >= doubleVal * doubleVal) {
               return vec2;
            } else {
               double value = vec4.dot(vec3);
               double value2 = -value + Math.sqrt(value * value + doubleVal * doubleVal - vec4.lengthSqr());
               return vec2.add(vec3.scale(value2));
            }
         }
      }

      public static final Vec3 resolvePosition(MovementPhysicsSimulator.Companion companion, float floatVal, int idx, int index) {
         return companion.resolvePosition(floatVal, idx, index);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      
   }

   public static final class Entry {
      public final MovementPhysicsSimulator.Contract entry;
      public final int count;

      public Entry(MovementPhysicsSimulator.Contract entry2, int count2) {
         this.entry = entry2;
         this.count = count2;
      }

      public final MovementPhysicsSimulator.Contract getEntry() {
         return this.entry;
      }

      public final int getCount() {
         return this.count;
      }
   }

   public static final class Input {
      public final int forward;
      public final int strafe;
      public final boolean sprint;
      public final boolean sneak;

      public Input(int forward2, int strafe2, boolean sprint2, boolean sneak2) {
         this.forward = forward2;
         this.strafe = strafe2;
         this.sprint = sprint2;
         this.sneak = sneak2;
      }

      public Input(int idx, int index, boolean flag, boolean flag2, int offset, DefaultConstructorMarker defaultMarker) {
         if ((offset & 1) != 0) {
            idx = 0;
         }

         if ((offset & 2) != 0) {
            index = 0;
         }

         if ((offset & 4) != 0) {
            flag = false;
         }

         if ((offset & 8) != 0) {
            flag2 = false;
         }

         this(idx, index, flag, flag2);
      }

      public final int getForward() {
         return this.forward;
      }

      public final int getStrafe() {
         return this.strafe;
      }

      public final boolean isSprint() {
         return this.sprint;
      }

      public final boolean isSneak() {
         return this.sneak;
      }

      public final MovementPhysicsSimulator.Input resolveEntry(int idx, int index, boolean flag, boolean flag2) {
         return new MovementPhysicsSimulator.Input(idx, index, flag, flag2);
      }

      public static MovementPhysicsSimulator.Input copyWithDefaults(
         MovementPhysicsSimulator.Input input, int idx, int index, boolean flag, boolean flag2, int offset, Object obj
      ) {
         if ((offset & 1) != 0) {
            idx = input.forward;
         }

         if ((offset & 2) != 0) {
            index = input.strafe;
         }

         if ((offset & 4) != 0) {
            flag = input.sprint;
         }

         if ((offset & 8) != 0) {
            flag2 = input.sneak;
         }

         return input.resolveEntry(idx, index, flag, flag2);
      }

      @Override
      public String toString() {
         boolean sneak2 = this.sneak;
         boolean sprint2 = this.sprint;
         int strafe2 = this.strafe;
         int forward2 = this.forward;
         return "Input(forward=" + forward2 + ", strafe=" + strafe2 + ", sprint=" + sprint2 + ", sneak=" + sneak2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.forward);
         idx = idx * 31 + Integer.hashCode(this.strafe);
         idx = idx * 31 + Boolean.hashCode(this.sprint);
         return idx * 31 + Boolean.hashCode(this.sneak);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementPhysicsSimulator.Input)) {
            return false;
         } else {
            MovementPhysicsSimulator.Input input = (MovementPhysicsSimulator.Input)other;
            if (this.forward != input.forward) {
               return false;
            } else if (this.strafe != input.strafe) {
               return false;
            } else {
               return !(this.sprint != input.sprint) && (this.sneak == input.sneak);
            }
         }
      }

      public Input() {
         this(0, 0, false, false, 15, null);
      }
   
      public Input(boolean flag) {
         this(0, 0, false, flag, 7, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Input(int idx, int index, boolean flag) {
         this(idx, index, flag, false, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public Input(int idx, int index) {
         this(idx, index, false, false, 12, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public interface Contract {
      Vec3 getPosition();

      Vec3 getVelocity();

      boolean isOnGround();

      float getYRot();

      int getMovementFlags();

      MovementPhysicsSimulator.Contract simulateStep(MovementPhysicsSimulator.Input input);
   }

   public static final class StateSnapshot implements MovementPhysicsSimulator.Contract {
      public final PlayerPhysicsSimulator position;
      public final LocalPlayer localPlayer;

      public StateSnapshot(PlayerPhysicsSimulator position2, LocalPlayer localPlayer2) {
         this.position = position2;
         this.localPlayer = localPlayer2;
      }

      @Override
      public Vec3 getPosition() {
         return this.position.getPosition();
      }

      @Override
      public Vec3 getVelocity() {
         return this.position.getSecondaryPosition();
      }

      @Override
      public boolean isOnGround() {
         return this.position.isEnabled();
      }

      @Override
      public float getYRot() {
         return this.position.getFactorAlt();
      }

      @Override
      public int getMovementFlags() {
         return (this.position.isDirectEnabled() ? 1 : 0) | (this.position.isFinalEnabled() ? 2 : 0) | (this.position.isInternalEnabled() ? 4 : 0);
      }

      public final MovementPhysicsSimulator.Input resolveLocalPlayer(MovementPhysicsSimulator.Input input) {
         if (!input.isSprint()) {
            return input;
         } else {
            boolean flag = !this.localPlayer.getAbilities().flying
               && !this.position.isPendingEnabled()
               && !this.localPlayer.isPassenger()
               && shouldLocalPlayer(this, Pose.CROUCHING)
               && (this.position.isDirectEnabled() || !this.localPlayer.isSleeping() && !shouldLocalPlayer(this, Pose.STANDING));
            boolean matched = flag || this.position.getPose() == Pose.SWIMMING && !this.position.getActiveEnabledComponent();
            boolean matched2 = this.localPlayer.isUsingItem()
               && ((UseEffects)this.localPlayer.getUseItem().getOrDefault(DataComponents.USE_EFFECTS, UseEffects.DEFAULT)).speedMultiplier() < 1.0F;
            boolean matched3 = !this.localPlayer.isMobilityRestricted()
               && (this.localPlayer.getAbilities().mayfly || this.localPlayer.getFoodData().getFoodLevel() > 6)
               && (this.localPlayer.getAbilities().flying || !this.position.getActiveEnabledComponent() || this.position.isCurrentEnabled());
            boolean matched4 = input.getForward() > 0
               && matched3
               && (!this.position.isPrimaryEnabled() || this.position.isStaticEnabled())
               && (
                  this.position.isInternalEnabled()
                     || !matched2 && (!this.localPlayer.isFallFlying() || this.position.isCurrentEnabled()) && (!matched || this.position.isCurrentEnabled())
               );
            return MovementPhysicsSimulator.Input.copyWithDefaults(input, 0, 0, matched4, false, 11, null);
         }
      }

      @Override
      public MovementPhysicsSimulator.Contract simulateStep(MovementPhysicsSimulator.Input input) {
         MovementPhysicsSimulator.Input input2 = this.resolveLocalPlayer(input);
         PlayerPhysicsSimulator positionPrimary = this.position.getPositionPrimary();
         positionPrimary.setSecondaryFactor((float)input.getForward());
         positionPrimary.setAlternateFactor((float)input.getStrafe());
         positionPrimary.setExtendedEnabled(false);
         positionPrimary.setDirectEnabled(input.isSneak());
         positionPrimary.setInternalEnabled(input2.isSprint());
         positionPrimary.processTargetExtended();
         LocalPlayer localPlayer2 = this.localPlayer;
         return new MovementPhysicsSimulator.StateSnapshot(positionPrimary, localPlayer2);
      }

      private static final boolean shouldLocalPlayer(MovementPhysicsSimulator.StateSnapshot stateSnapshot, Pose pose) {
         return stateSnapshot.localPlayer.level().noCollision(stateSnapshot.localPlayer, stateSnapshot.localPlayer.getDimensions(pose).makeBoundingBox(stateSnapshot.position.getPosition()).deflate(1.0E-7));
      }
   }

   public static final class Key {
      public final int x;
      public final int y;
      public final int z;
      public final int vx;
      public final int vy;
      public final int vz;
      public final int controls;
      public final boolean ground;

      public Key(int x2, int y2, int z2, int vx2, int vy2, int vz2, int controls2, boolean ground2) {
         this.x = x2;
         this.y = y2;
         this.z = z2;
         this.vx = vx2;
         this.vy = vy2;
         this.vz = vz2;
         this.controls = controls2;
         this.ground = ground2;
      }

      @Override
      public String toString() {
         boolean ground2 = this.ground;
         int controls2 = this.controls;
         int vz2 = this.vz;
         int vy2 = this.vy;
         int vx2 = this.vx;
         int z2 = this.z;
         int y2 = this.y;
         int x2 = this.x;
         return "Key(x="
            + x2
            + ", y="
            + y2
            + ", z="
            + z2
            + ", vx="
            + vx2
            + ", vy="
            + vy2
            + ", vz="
            + vz2
            + ", controls="
            + controls2
            + ", ground="
            + ground2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.x);
         idx = idx * 31 + Integer.hashCode(this.y);
         idx = idx * 31 + Integer.hashCode(this.z);
         idx = idx * 31 + Integer.hashCode(this.vx);
         idx = idx * 31 + Integer.hashCode(this.vy);
         idx = idx * 31 + Integer.hashCode(this.vz);
         idx = idx * 31 + Integer.hashCode(this.controls);
         return idx * 31 + Boolean.hashCode(this.ground);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementPhysicsSimulator.Key)) {
            return false;
         } else {
            MovementPhysicsSimulator.Key key = (MovementPhysicsSimulator.Key)other;
            if (this.x != key.x) {
               return false;
            } else if (this.y != key.y) {
               return false;
            } else if (this.z != key.z) {
               return false;
            } else if (this.vx != key.vx) {
               return false;
            } else if (this.vy != key.vy) {
               return false;
            } else if (this.vz != key.vz) {
               return false;
            } else {
               return !(this.controls != key.controls) && (this.ground == key.ground);
            }
         }
      }
   }

   public static final class Branch {
      public final MovementPhysicsSimulator.Contract state;
      public final List inputs;
      public final double score;

      public Branch(MovementPhysicsSimulator.Contract state2, List inputs2, double score2) {
         this.state = state2;
         this.inputs = inputs2;
         this.score = score2;
      }

      public final MovementPhysicsSimulator.Contract getState() {
         return this.state;
      }

      public final List getInputs() {
         return this.inputs;
      }

      public final double getScore() {
         return this.score;
      }

      public final MovementPhysicsSimulator.Contract getStateComponent() {
         return this.state;
      }

      public final List getInputsComponent() {
         return this.inputs;
      }

      @Override
      public String toString() {
         double score2 = this.score;
         List inputs2 = this.inputs;
         MovementPhysicsSimulator.Contract state2 = this.state;
         return "Branch(state=" + state2 + ", inputs=" + inputs2 + ", score=" + score2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.state.hashCode();
         idx = idx * 31 + this.inputs.hashCode();
         return idx * 31 + Double.hashCode(this.score);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementPhysicsSimulator.Branch)) {
            return false;
         } else {
            MovementPhysicsSimulator.Branch branch = (MovementPhysicsSimulator.Branch)other;
            if (!Objects.equals(this.state, branch.state)) {
               return false;
            } else {
               return (Objects.equals(this.inputs, branch.inputs)) && (Double.compare(this.score, branch.score) == 0);
            }
         }
      }
   }

   

}
