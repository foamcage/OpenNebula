package zip.nebula.client.util.player;

import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
public final class MovementInputTracker {
   public static final MovementInputTracker INSTANCE = new MovementInputTracker();
   public static final Identifier SPRINTING = Identifier.withDefaultNamespace("sprinting");
   public static final MovementInputTracker.Measured measured = new MovementInputTracker.Measured(
      INSTANCE.resolveWaterForDistance(0.1, 0.0, false), computeDistance(INSTANCE, 0.1, 0.42, 0.0, 4, null)
   );

   public final MovementInputTracker.Measured getMeasured() {
      return measured;
   }

   public static double computeDistance(MovementInputTracker movementInputTracker, double doubleVal, double doubleVal2, double doubleVal3, int idx, Object obj) {
      if ((idx & 4) != 0) {
         doubleVal3 = 1.0;
      }

      return movementInputTracker.transformDistance(doubleVal, doubleVal2, doubleVal3);
   }

   public final double getDistance() {
      return 0.98 * this.getDistancePrimary() * 1.3 / 0.45399999999999996;
   }

   public final MovementInputTracker.Measured getMeasuredAlt() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return measured;
      } else {
         LocalPlayer player2 = player;
         double distancePrimary = this.getDistancePrimary();
         if (distancePrimary <= 0.0) {
            return null;
         } else {
            double attributeValue = player2.getAttributeValue(Attributes.JUMP_STRENGTH);
            MobEffectInstance effect = player2.getEffect(MobEffects.JUMP_BOOST);
            double value;
            if (effect != null) {
               MobEffectInstance mobEffectInstance = effect;
               double value2 = attributeValue;
               double value3 = 0.1 * (double)(mobEffectInstance.getAmplifier() + 1);
               attributeValue = value2;
               value = value3;
            } else {
               value = 0.0;
            }

            double value4 = attributeValue + value;
            return new MovementInputTracker.Measured(
               this.resolveWaterForDistance(distancePrimary, player2.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY), player2.hasEffect(MobEffects.DOLPHINS_GRACE)),
               computeDistance(this, distancePrimary, value4, 0.0, 4, null)
            );
         }
      }
   }

   public final double getDistancePrimary() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return 0.1;
      } else {
         LocalPlayer player2 = player;
         AttributeInstance attribute = player2.getAttribute(Attributes.MOVEMENT_SPEED);
         double value;
         if (attribute != null) {
            AttributeInstance attributeInstance = attribute;
            Iterable modifiers = attributeInstance.getModifiers();
            boolean flag;
            if (modifiers instanceof Collection && ((Collection)modifiers).isEmpty()) {
               flag = false;
            } else {
               Iterator it = modifiers.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  AttributeModifier attributeModifier = (AttributeModifier)obj;
                  if (Objects.equals(attributeModifier.id(), SPRINTING)) {
                     flag = true;
                     break;
                  }
               }
            }

            value = flag ? attributeInstance.getValue() / 1.3 : attributeInstance.getValue();
         } else {
            value = 0.1;
         }

         return value;
      }
   }

   public final MovementInputTracker.Water resolveWaterForDistance(double doubleVal, double doubleVal2, boolean flag) {
      double value = 0.98 * doubleVal * 1.3 / 0.45399999999999996;
      double value2 = flag ? 0.96 : 0.8 + -0.254 * doubleVal2;
      double value3 = 0.02 + (doubleVal - 0.02) * doubleVal2;
      double value4 = 0.98 * value3 / (1.0 - value2);
      int idx = value4 <= 0.0 ? 0 : MathKt.roundToInt(RangesKt.coerceAtLeast(value / value4 - 1.0, 0.0));
      return new MovementInputTracker.Water((double)idx, (double)(idx + 1) / 2.0 + 1.0);
   }

   public final double transformDistance(double doubleVal, double doubleVal2, double doubleVal3) {
      double value = 0.98 * doubleVal * 1.3;
      double value2 = value / 0.45399999999999996;
      double value3 = value2 * 0.546;
      double value4 = 0.0;
      double value5 = 0.0;
      double value6 = doubleVal2;
      double value7 = 0.0;
      int idx = 0;

      boolean flag;
      for (flag = false; idx < 200; value6 = (value6 - 0.08) * 0.98) {
         boolean matched = idx == 0;
         double value8 = value3 + (matched ? 0.2 + value : 0.02548);
         idx++;
         value7 += value8;
         value3 = value8 * (matched ? 0.546 : 0.91);
         double value9 = value4 + value6;
         value5 = Math.max(value5, value9);
         if (value6 < 0.0 && value9 <= doubleVal3) {
            flag = true;
            break;
         }

         value4 = value9;
      }

      if (flag && !(value5 < doubleVal3)) {
         double value10 = 0.0;

         for (int i = 0; i < 200; i++) {
            double value11 = value3 + value;
            if (value2 - value11 < 0.001) {
               break;
            }

            value10 += value2 - value11;
            value3 = value11 * 0.546;
         }

         return RangesKt.coerceIn((double)idx * value2 - value7 + value10, 0.0, 30.0);
      } else {
         return 0.0;
      }
   }

   public static final class Water {
      public final double step;
      public final double boundary;

      public final double getBoundary() {
         return this.boundary;
      }

      public Water(double step2, double boundary2) {
         this.step = step2;
         this.boundary = boundary2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementInputTracker.Water)) {
            return false;
         } else {
            MovementInputTracker.Water water = (MovementInputTracker.Water)other;
            return !(Double.compare(this.step, water.step) != 0) && (Double.compare(this.boundary, water.boundary) == 0);
         }
      }

      @Override
      public String toString() {
         double boundary2 = this.boundary;
         double step2 = this.step;
         return "Water(step=" + step2 + ", boundary=" + boundary2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.step);
         return idx * 31 + Double.hashCode(this.boundary);
      }

      public final double getStep() {
         return this.step;
      }
   }

   public static final class Measured {
      public final MovementInputTracker.Water water;
      public final double leap;

      public Measured(MovementInputTracker.Water water2, double leap2) {
         this.water = water2;
         this.leap = leap2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MovementInputTracker.Measured)) {
            return false;
         } else {
            MovementInputTracker.Measured measured2 = (MovementInputTracker.Measured)other;
            return (Objects.equals(this.water, measured2.water)) && (Double.compare(this.leap, measured2.leap) == 0);
         }
      }

      @Override
      public String toString() {
         double leap2 = this.leap;
         MovementInputTracker.Water water2 = this.water;
         return "Measured(water=" + water2 + ", leap=" + leap2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.water.hashCode();
         return idx * 31 + Double.hashCode(this.leap);
      }

      public final double getLeap() {
         return this.leap;
      }

      public final MovementInputTracker.Water getWater() {
         return this.water;
      }
   }
}
