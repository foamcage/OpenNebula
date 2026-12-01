package zip.nebula.client.util.rotation.core;

import net.minecraft.world.phys.Vec3;

public interface RotationTarget {
   ResolvedAimTarget resolveAimPoint(Vec3 vec, float floatVal);

   boolean isSameTargetType(RotationTarget rotationTarget);

   default boolean isInstantSnap() {
      return false;
   }

   boolean isAimWithinTolerance(Vec3 vec, Rotation rotation);
}
