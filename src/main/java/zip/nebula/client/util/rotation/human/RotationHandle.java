package zip.nebula.client.util.rotation.human;

import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.rotation.core.RotationTargetKind;
import zip.nebula.client.util.rotation.core.ViewAim;
public final class RotationHandle {
   public final RotationHandle rotationHandle;
   public RotationTarget clientInterface;
   public AimSettings clientClass;
   public static final int COUNT;
   public static int count;

   public final RotationHandle getRotationHandle() {
      return this.rotationHandle;
   }

   public static void invokeWithDefaults(RotationHandle rotationHandle2, RotationTarget rotationTarget, AimSettings aimSettings, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         aimSettings = rotationHandle2.clientClass;
      }

      if ((idx & 4) != 0) {
         flag = false;
      }

      rotationHandle2.processTarget(rotationTarget, aimSettings, flag);
   }

   public final boolean isState() {
      return this.isStateSecondary() && RotationController.INSTANCE.isPrimaryEnabled();
   }

   public static void setCount(int idx) {
      count = idx;
   }

   public final void processTarget(RotationTarget rotationTarget, AimSettings aimSettings, boolean flag) {
      if (Objects.equals(rotationTarget, this.clientInterface)) {
         this.clientClass = aimSettings;
         RotationController.INSTANCE.processRotationHandle(this, false, false, false);
      } else {
         boolean matched = !this.clientInterface.isSameTargetType(rotationTarget);
         boolean matched2 = true;
         boolean matched3 = flag || !(rotationTarget instanceof ViewAim) && !(rotationTarget instanceof ExactAim) && !(rotationTarget instanceof PositionAim);
         this.clientInterface = rotationTarget;
         this.clientClass = aimSettings;
         RotationController.INSTANCE.processRotationHandle(this, matched, matched2, matched3);
      }
   }

   public final boolean isStatePrimary() {
      return this.isStateSecondary() && RotationController.INSTANCE.isEnabled();
   }

   public final Rotation getState() {
      RotationTarget clientInterface2 = this.clientInterface;

      return switch ((Object) (clientInterface2)) {
         case zip.nebula.client.util.rotation.core.ViewAim _ -> ((ViewAim)clientInterface2).getRotation();
         case zip.nebula.client.util.rotation.core.ExactAim _ -> ((ExactAim)clientInterface2).getRotation();
         case null, default -> null;
      };
   }

   public final RotationTargetKind getBLOCKEnum() {
      return this.clientClass.getDebugTargetType() != RotationTargetKind.ROTATION
         ? this.clientClass.getDebugTargetType()
         : (this.clientInterface instanceof EntityAim ? RotationTargetKind.ENTITY : (this.clientInterface instanceof BlockAim ? RotationTargetKind.BLOCK : RotationTargetKind.ROTATION));
   }

   public final boolean isStateSecondary() {
      return RotationController.INSTANCE.getRotationHandle() == this;
   }

   public final RotationTarget getClientInterface() {
      return this.clientInterface;
   }

   public static int resolveCount() {
      return 109;
   }

   public final void processTarget() {
      RotationController.INSTANCE.applyRotationHandle(this);
   }

   public RotationHandle(RotationTarget rotationTarget, AimSettings aimSettings, RotationHandle rotationHandle2, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         rotationHandle2 = null;
      }

      this(rotationTarget, aimSettings, rotationHandle2);
   }

   public RotationHandle(RotationTarget clientInterface2, AimSettings clientClass2, RotationHandle rotationHandle2) {
      super();
      this.rotationHandle = rotationHandle2;
      this.clientInterface = clientInterface2;
      this.clientClass = clientClass2;
   }

   static {
      if (getCount() != 0) {
         setCount(107);
      }

      COUNT = 8;
   }

   public final AimSettings getClientClass() {
      return this.clientClass;
   }

   public static int getCount() {
      return count;
   }

   public RotationHandle(RotationTarget rotationTarget, AimSettings aimSettings) {
      this(rotationTarget, aimSettings, (RotationHandle) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
