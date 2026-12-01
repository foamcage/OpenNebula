package zip.nebula.client.feature.farming.macro;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.random.Random;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SignInputHelper;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SqueakyMousematController {
   public static final SqueakyMousematController INSTANCE = new SqueakyMousematController();
   public static SqueakyMousematController.State nestedState;
   public static SqueakyMousematController.MousematRotation primaryNestedState;

   public final boolean isText(String str) {
      if (nestedState == null) {
         return false;
      } else {
         SqueakyMousematController.State state = nestedState;
         if (!(MinecraftAccessor.getInstance().gui.screen() instanceof AbstractSignEditScreen)) {
            return false;
         } else {
            String[] strs = new String[]{String.valueOf(state.getTarget().getYaw()), "", "", String.valueOf(state.getTarget().getPitch())};
            SignInputHelper.INSTANCE.setTextArray(strs);
            MinecraftAccessor.getInstance().gui.screen().onClose();
            nestedState = SqueakyMousematController.State.copyWithDefaults(state, null, true, System.INSTANCE.now(), false, 9, null);
            NebulaChatLogger.logText(
               str, "Updated Squeaky Mousemat target yaw=" + state.getTarget().getYaw() + " pitch=" + state.getTarget().getPitch()
            );
            return true;
         }
      }
   }

   public final boolean isState(Rotation rotation, String str) {
      SqueakyMousematController.State state = null;
      String[] strs = new String[]{"SQUEAKY_MOUSEMAT"};
      Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
      if (intVal != null) {
         int idx = intVal;
         if (Rotation.COMPANION.getRotationSecondary().computeDistance(rotation) > 6.0F) {
            Rotation rotation2 = rotation.copy((float)Random.Default.nextDouble(-3.0, 3.0), (float)Random.Default.nextDouble(-2.0, 2.0));
            RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               new ViewAim(rotation2, 1.0F),
               new AimSettings(false),
               false,
               4,
               null
            );
            return true;
         } else {
            label79: {
               if (nestedState != null) {
                  SqueakyMousematController.State state2 = nestedState;
                  state = state2.getTarget().computeDistance(rotation) <= 0.1F ? state2 : null;
                  if (state != null) {
                     break label79;
                  }
               }

               SqueakyMousematController.State state3 = new SqueakyMousematController.State(rotation, false, Instant.Companion.getDISTANT_PAST());
               nestedState = state3;
               state = state3;
            }

            SqueakyMousematController.State state4 = state;
            if (!HotbarSlotStack.INSTANCE.isCount(idx, "farming-mousemat")) {
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "farming-mousemat", null, 4, null);
               return true;
            } else if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
               return true;
            } else {
               boolean isItemStack = this.isItemStack(MinecraftAccessor.getPlayer().getInventory().getItem(idx), rotation);
               if (!isItemStack && !state4.isConfigured()) {
                  if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), state4.getActionAt()), DurationKt.toDuration(500, DurationUnit.MILLISECONDS))
                     > 0) {
                     InputController.INSTANCE.rightClick();
                     nestedState = SqueakyMousematController.State.copyWithDefaults(state4, null, false, System.INSTANCE.now(), false, 11, null);
                  }

                  return true;
               } else {
                  long val = KotlinStdlib.instantMinus(System.INSTANCE.now(), state4.getActionAt());
                  if (KotlinStdlib.durationCompare(val, DurationKt.toDuration(3, DurationUnit.SECONDS)) > 0
                     || !state4.isSnapped()
                        && isItemStack
                        && KotlinStdlib.durationCompare(val, DurationKt.toDuration(500, DurationUnit.MILLISECONDS)) > 0) {
                     primaryNestedState = new SqueakyMousematController.MousematRotation(System.INSTANCE.now(), MinecraftAccessor.getPlayer().position(), rotation);
                     InputController.INSTANCE.leftClick();
                     nestedState = SqueakyMousematController.State.copyWithDefaults(state4, null, false, System.INSTANCE.now(), true, 3, null);
                     NebulaChatLogger.logText(str, "Snapping with Squeaky Mousemat yaw=" + rotation.getYaw() + " pitch=" + rotation.getPitch());
                  }

                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   public final boolean isSQUEAKYMOUSEMAT() {
      String[] strs = new String[]{"SQUEAKY_MOUSEMAT"};
      Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
      if (intVal == null) {
         return false;
      } else {
         int idx = intVal;
         boolean flag = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == idx && HotbarSlotStack.INSTANCE.isTextPrimary("farming-mousemat");
         HotbarSlotStack.INSTANCE.processCount(idx, "farming-mousemat");
         nestedState = null;
         return flag;
      }
   }

   public final void resetState() {
      nestedState = null;
      primaryNestedState = null;
   }

   public final boolean isStateAlt(Rotation rotation, Vec3 vec) {
      if (primaryNestedState == null) {
         return false;
      } else {
         SqueakyMousematController.MousematRotation mousematRotation = primaryNestedState;
         if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), mousematRotation.getTime()), DurationKt.toDuration(3, DurationUnit.SECONDS))
            > 0) {
            primaryNestedState = null;
            return false;
         } else if (!(mousematRotation.getPosition().distanceTo(vec) > 0.5) && !(mousematRotation.getRotation().computeDistance(rotation) > 2.5F)) {
            primaryNestedState = null;
            return true;
         } else {
            return false;
         }
      }
   }

   private boolean isItemStack(ItemStack stack, Rotation rotation) {
      CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(stack);
      if (compoundTag == null) {
         return false;
      } else {
         CompoundTag compoundTag2 = compoundTag;
         Double orNull = (Double)OptionalsKt.getOrNull(compoundTag2.getDouble("mousemat_yaw"));
         if (orNull != null) {
            float amount = (float)orNull.doubleValue();
            Double orNull2 = (Double)OptionalsKt.getOrNull(compoundTag2.getDouble("mousemat_pitch"));
            if (orNull2 == null) {
               return false;
            } else {
               float amount2 = (float)orNull2.doubleValue();
               return Math.abs(Rotation.COMPANION.resolveFactorAlt(amount - rotation.getYaw())) <= 0.1F && Math.abs(amount2 - rotation.getPitch()) <= 0.1F;
            }
         } else {
            return false;
         }
      }
   }

   public static final class MousematRotation {
      public final Instant time;
      public final Vec3 position;
      public final Rotation rotation;

      public MousematRotation(Instant time2, Vec3 position2, Rotation rotation2) {
         this.time = time2;
         this.position = position2;
         this.rotation = rotation2;
      }

      public final Instant getTime() {
         return this.time;
      }

      public final Vec3 getPosition() {
         return this.position;
      }

      public final Rotation getRotation() {
         return this.rotation;
      }

      @Override
      public String toString() {
         Rotation rotation2 = this.rotation;
         Vec3 position2 = this.position;
         Instant time2 = this.time;
         return "MousematRotation(time=" + time2 + ", position=" + position2 + ", rotation=" + rotation2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.time.hashCode();
         idx = idx * 31 + this.position.hashCode();
         return idx * 31 + this.rotation.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SqueakyMousematController.MousematRotation)) {
            return false;
         } else {
            SqueakyMousematController.MousematRotation mousematRotation = (SqueakyMousematController.MousematRotation)other;
            if (!Objects.equals(this.time, mousematRotation.time)) {
               return false;
            } else {
               return (Objects.equals(this.position, mousematRotation.position)) && (Objects.equals(this.rotation, mousematRotation.rotation));
            }
         }
      }
   }

   public static final class State {
      public final Rotation target;
      public final boolean configured;
      public final Instant actionAt;
      public final boolean snapped;

      public State(Rotation target2, boolean configured2, Instant actionAt2, boolean snapped2) {
         this.target = target2;
         this.configured = configured2;
         this.actionAt = actionAt2;
         this.snapped = snapped2;
      }

      public State(Rotation rotation, boolean flag, Instant instant, boolean flag2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 8) != 0) {
            flag2 = false;
         }

         this(rotation, flag, instant, flag2);
      }

      public final Rotation getTarget() {
         return this.target;
      }

      public final boolean isConfigured() {
         return this.configured;
      }

      public final Instant getActionAt() {
         return this.actionAt;
      }

      public final boolean isSnapped() {
         return this.snapped;
      }

      public final SqueakyMousematController.State createTarget(Rotation rotation, boolean flag, Instant instant, boolean flag2) {
         return new SqueakyMousematController.State(rotation, flag, instant, flag2);
      }

      public static SqueakyMousematController.State copyWithDefaults(
         SqueakyMousematController.State state, Rotation rotation, boolean flag, Instant instant, boolean flag2, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            rotation = state.target;
         }

         if ((idx & 2) != 0) {
            flag = state.configured;
         }

         if ((idx & 4) != 0) {
            instant = state.actionAt;
         }

         if ((idx & 8) != 0) {
            flag2 = state.snapped;
         }

         return state.createTarget(rotation, flag, instant, flag2);
      }

      @Override
      public String toString() {
         boolean snapped2 = this.snapped;
         Instant actionAt2 = this.actionAt;
         boolean configured2 = this.configured;
         Rotation target2 = this.target;
         return "State(target=" + target2 + ", configured=" + configured2 + ", actionAt=" + actionAt2 + ", snapped=" + snapped2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.target.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.configured);
         idx = idx * 31 + this.actionAt.hashCode();
         return idx * 31 + Boolean.hashCode(this.snapped);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SqueakyMousematController.State)) {
            return false;
         } else {
            SqueakyMousematController.State state = (SqueakyMousematController.State)other;
            if (!Objects.equals(this.target, state.target)) {
               return false;
            } else if (this.configured != state.configured) {
               return false;
            } else {
               return (Objects.equals(this.actionAt, state.actionAt)) && (this.snapped == state.snapped);
            }
         }
      }
   
      public State(Rotation rotation, boolean flag, kotlin.time.Instant instant) {
         this(rotation, flag, instant, false, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
