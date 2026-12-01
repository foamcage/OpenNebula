package zip.nebula.client.util.rotation.core;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.RotationHandle;
public final class RotationDebugTracker {
   public static final RotationDebugTracker INSTANCE = new RotationDebugTracker();
   public static final MutableState stateHolder = ComposeStateUtils.mutableStateOf(new RotationDebugTracker.RotationState(0.0, null, null, 7, null));
   public static boolean active;

   public final RotationDebugTracker.RotationState getState() {
      androidx.compose.runtime.State state = stateHolder;
      return (RotationDebugTracker.RotationState)state.getValue();
   }

   private void setState(RotationDebugTracker.RotationState rotationState) {
      MutableState state = stateHolder;
      state.setValue(rotationState);
   }

   public final boolean isActive() {
      return active;
   }

   public final void recordRotationRequest(RotationSettings rotationSettings) {
      this.recordRotation(rotationSettings.getDurationModifier(), rotationSettings.isEntity() ? RotationTargetKind.ENTITY : rotationSettings.getDebugTargetType());
   }

   public final void recordRotation(double doubleVal, RotationTargetKind rotationTargetKind) {
      Object obj = null;
      RotationDebugTracker rotationDebugTracker;
      double value;
      RotationTargetKind rotationTargetKind2;
      String str;
      rotationDebugTracker = this;
      value = doubleVal;
      rotationTargetKind2 = rotationTargetKind;
      label58:
      if (NebulaClient.INSTANCE.isDevUser()) {
         Object[] stackTrace = new Throwable().getStackTrace();
         int idx = 0;
         int length = stackTrace.length;

         obj = null;
         for (; idx < length; idx++) {

            Object item = stackTrace[idx];
            StackTraceElement stackTraceElement = (StackTraceElement)item;
            if (stackTraceElement.getClassName().startsWith("zip.nebula.client.")
               && !stackTraceElement.getClassName().startsWith(INSTANCE.getClass().getName())
               && !stackTraceElement.getClassName().startsWith(RotationController.INSTANCE.getClass().getName())
               && !stackTraceElement.getClassName().startsWith(RotationHandle.class.getName())) {
               obj = item;
               break;
            }

            }

         Object item2 = obj;
         rotationDebugTracker = this;
         value = doubleVal;
         rotationTargetKind2 = rotationTargetKind;
         StackTraceElement stackTraceElement2 = (StackTraceElement)item2;
         if (stackTraceElement2 != null) {
            String className = stackTraceElement2.getClassName();
            if (className != null) {
               String text = KotlinStringUtils.substringAfterLast(className, '.');
               if (text != null) {
                  str = KotlinReflectBridge.StringsKt_substringBefore$default_2(text, '$', null, 2, null);
                  break label58;
               }
            }
         }

         str = null;
      } else {
         str = null;
      }

      String text2 = str;
      RotationTargetKind rotationTargetKind3 = rotationTargetKind2;
      double value2 = value;
      rotationDebugTracker.setState(new RotationDebugTracker.RotationState(value2, rotationTargetKind3, text2));
      active = true;
   }

   public final void markInactive() {
      active = false;
   }

   public static final class RotationState {
      public final double speedMultiplier;
      public final RotationTargetKind targetType;
      public final String caller;

      public RotationState(double speedMultiplier2, RotationTargetKind targetType2, String caller2) {
         this.speedMultiplier = speedMultiplier2;
         this.targetType = targetType2;
         this.caller = caller2;
      }

      public RotationState(double doubleVal, RotationTargetKind rotationTargetKind, String str, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            doubleVal = 1.0;
         }

         if ((idx & 2) != 0) {
            rotationTargetKind = RotationTargetKind.ROTATION;
         }

         if ((idx & 4) != 0) {
            str = null;
         }

         this(doubleVal, rotationTargetKind, str);
      }

      public final double getSpeedMultiplier() {
         return this.speedMultiplier;
      }

      public final RotationTargetKind getTargetType() {
         return this.targetType;
      }

      public final String getCaller() {
         return this.caller;
      }

      @Override
      public String toString() {
         String caller2 = this.caller;
         RotationTargetKind targetType2 = this.targetType;
         double speedMultiplier2 = this.speedMultiplier;
         return "State(speedMultiplier=" + speedMultiplier2 + ", targetType=" + targetType2 + ", caller=" + caller2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.speedMultiplier);
         idx = idx * 31 + this.targetType.hashCode();
         return idx * 31 + (this.caller == null ? 0 : this.caller.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RotationDebugTracker.RotationState)) {
            return false;
         } else {
            RotationDebugTracker.RotationState rotationState = (RotationDebugTracker.RotationState)other;
            if (Double.compare(this.speedMultiplier, rotationState.speedMultiplier) != 0) {
               return false;
            } else {
               return !(this.targetType != rotationState.targetType) && (Objects.equals(this.caller, rotationState.caller));
            }
         }
      }

      public RotationState() {
         this(0.0, null, null, 7, null);
      }
   }
}
