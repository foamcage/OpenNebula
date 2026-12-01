package zip.nebula.client.util.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class WorldProjectionCache {
   public static final WorldProjectionCache INSTANCE = new WorldProjectionCache();
   public static final Matrix4f viewProjectionMatrix = new Matrix4f();
   public static final Matrix4f inverseViewProjectionMatrix = new Matrix4f();
   public static Vec3 cameraPosition = Vec3.ZERO;
   public static double scaledWidth;
   public static double scaledHeight;
   public static boolean isZZeroToOne;
   public static final Vec3 INVALID_VEC = new Vec3(Double.NaN, Double.NaN, Double.NaN);

   public final void captureFrameState() {
      RenderTarget renderTarget = MinecraftAccessor.getInstance().gameRenderer.mainRenderTarget();
      scaledWidth = (double)renderTarget.width / (double)MinecraftAccessor.getInstance().getWindow().getGuiScale();
      scaledHeight = (double)renderTarget.height / (double)MinecraftAccessor.getInstance().getWindow().getGuiScale();
      cameraPosition = MinecraftAccessor.getInstance().gameRenderer.mainCamera().position();
      isZZeroToOne = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne();
      viewProjectionMatrix.set(WorldProjectionMatrices.INSTANCE.getMATRIX()).mul(WorldProjectionMatrices.INSTANCE.getACTIVE_MATRIX());
      inverseViewProjectionMatrix.set(viewProjectionMatrix).invert();
   }
}
