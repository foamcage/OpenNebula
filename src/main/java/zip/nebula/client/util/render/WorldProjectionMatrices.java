package zip.nebula.client.util.render;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class WorldProjectionMatrices {
   public static final WorldProjectionMatrices INSTANCE = new WorldProjectionMatrices();
   public static Vec3 targetPosition;
   public static Vec3 activeTargetPosition;
   public static final Matrix4f MATRIX = new Matrix4f();
   public static final Matrix4f ACTIVE_MATRIX = new Matrix4f();
   public static final Matrix4f CURRENT_MATRIX = new Matrix4f();
   public static final Matrix4f PRIMARY_MATRIX = new Matrix4f();
   public static final Matrix4f SECONDARY_MATRIX = new Matrix4f();
   public static final Matrix4f CACHED_MATRIX = new Matrix4f();

   private Vec3 resolvePosition(Matrix4f matrix4f, Vec3 vec) {
      float amount = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne() ? 0.5F : 0.0F;
      Vector4f vector4f = new Vector4f(0.0F, 0.0F, amount, 1.0F).mul(matrix4f);
      if (vector4f.isFinite() && vector4f.w != 0.0F) {
         vector4f.div(vector4f.w);
         return vec.add((double)vector4f.x, (double)vector4f.y, (double)vector4f.z);
      } else {
         return null;
      }
   }

   public final Matrix4f getPRIMARY_MATRIX() {
      return PRIMARY_MATRIX;
   }

   public final Matrix4f getCACHED_MATRIX() {
      return CACHED_MATRIX;
   }

   public final Matrix4f getSECONDARY_MATRIX() {
      return SECONDARY_MATRIX;
   }

   public final Matrix4f getACTIVE_MATRIX() {
      return ACTIVE_MATRIX;
   }

   public final Matrix4f getCURRENT_MATRIX() {
      return CURRENT_MATRIX;
   }

   public final Vec3 getActiveTargetPosition() {
      return activeTargetPosition;
   }

   public final void handleMatrix(Matrix4f matrix4f, Matrix4f matrix4f2) {
      MATRIX.set(matrix4f);
      ACTIVE_MATRIX.set(matrix4f2);
      CURRENT_MATRIX.set(matrix4f2).scaleLocal(0.99609375F);
      PRIMARY_MATRIX.set(CURRENT_MATRIX);
      ProjectionType.PERSPECTIVE.applyLayeringTransform(PRIMARY_MATRIX, 1.0F);
      SECONDARY_MATRIX.set(matrix4f).mul(CURRENT_MATRIX).invert();
      CACHED_MATRIX.set(matrix4f).mul(PRIMARY_MATRIX).invert();
      Vec3 vec = MinecraftAccessor.getInstance().gameRenderer.mainCamera().position();
      targetPosition = this.resolvePosition(SECONDARY_MATRIX, vec);
      activeTargetPosition = this.resolvePosition(CACHED_MATRIX, vec);
   }

   public final Matrix4f getMATRIX() {
      return MATRIX;
   }

   public final Vec3 getTargetPosition() {
      return targetPosition;
   }
}
