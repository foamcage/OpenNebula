package zip.nebula.client.util.rotation.core;

import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.phys.Vec3;

public final class ResolvedAimTarget {
   public final Rotation targetRotation;
   public final float yawTolerance;
   public final float pitchTolerance;
   public final boolean instantSnap;
   public final RotationTolerance easingProfile;
   public final Vec3 aimWorldPoint;
   public final Vec3 eyeOrigin;

   public final boolean isInstantSnap() {
      return this.instantSnap;
   }

   public final Vec3 getEyeOrigin() {
      return this.eyeOrigin;
   }

   public final float getPitchTolerance() {
      return this.pitchTolerance;
   }

   public final RotationTolerance getEasingProfile() {
      return this.easingProfile;
   }

   public final Rotation getTargetRotation() {
      return this.targetRotation;
   }

   public ResolvedAimTarget(Rotation targetRotation2, float yawTolerance2, float pitchTolerance2, boolean instantSnap2, RotationTolerance easingProfile2, Vec3 aimWorldPoint2, Vec3 eyeOrigin2) {
      this.targetRotation = targetRotation2;
      this.yawTolerance = yawTolerance2;
      this.pitchTolerance = pitchTolerance2;
      this.instantSnap = instantSnap2;
      this.easingProfile = easingProfile2;
      this.aimWorldPoint = aimWorldPoint2;
      this.eyeOrigin = eyeOrigin2;
   }

   public ResolvedAimTarget(
      Rotation rotation, float floatVal, float floatVal2, boolean flag, RotationTolerance rotationTolerance, Vec3 vec, Vec3 vec2, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 8) != 0) {
         flag = false;
      }

      if ((idx & 16) != 0) {
         rotationTolerance = null;
      }

      if ((idx & 32) != 0) {
         vec = null;
      }

      if ((idx & 64) != 0) {
         vec2 = null;
      }

      this(rotation, floatVal, floatVal2, flag, rotationTolerance, vec, vec2);
   }

   public final Vec3 getAimWorldPoint() {
      return this.aimWorldPoint;
   }

   public final float getYawTolerance() {
      return this.yawTolerance;
   }

   public ResolvedAimTarget(Rotation rotation, float floatVal, float floatVal2, boolean flag) {
      this(rotation, floatVal, floatVal2, flag, (RotationTolerance) null, (Vec3) null, (Vec3) null, 112, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ResolvedAimTarget(Rotation rotation, float floatVal, float floatVal2) {
      this(rotation, floatVal, floatVal2, false, (RotationTolerance) null, (Vec3) null, (Vec3) null, 120, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ResolvedAimTarget(Rotation rotation, float floatVal, float floatVal2, RotationTolerance rotationTolerance, Vec3 vec, Vec3 vec2) {
      this(rotation, floatVal, floatVal2, false, rotationTolerance, vec, vec2, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public ResolvedAimTarget(Rotation rotation, float floatVal, float floatVal2, Vec3 vec) {
      this(rotation, floatVal, floatVal2, false, (RotationTolerance) null, vec, (Vec3) null, 88, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
