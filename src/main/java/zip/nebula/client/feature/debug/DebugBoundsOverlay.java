package zip.nebula.client.feature.debug;

import java.awt.Color;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;

import net.minecraft.core.BlockPos;
public final class DebugBoundsOverlay {
   public static final DebugBoundsOverlay INSTANCE = new DebugBoundsOverlay();
   public static AABB bounds;
   public static AABB boundsPrimary;
   public static Vec3 vec;
   public static double distance;

   public final void setBounds(AABB bounds2) {
      bounds = bounds2;
   }

   public final void applyCount(int idx, int index, int offset, int step) {
      boundsPrimary = new AABB((double)(idx << 4), 0.0, (double)(index << 4), (double)(offset + 1 << 4), 256.0, (double)(step + 1 << 4));
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (bounds != null) {
         AABB bounds2 = bounds;
         WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            render3DEvent,
            bounds2,
            ColorUtil.withAlpha(Color.CYAN, 40),
            ColorUtil.withAlpha(Color.CYAN, 220),
            0.0,
            false,
            false,
            8,
            null
         );
      }

      if (boundsPrimary != null) {
         AABB bounds3 = boundsPrimary;
         WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            render3DEvent,
            bounds3,
            ColorUtil.withAlpha(Color.ORANGE, 20),
            ColorUtil.withAlpha(Color.ORANGE, 180),
            0.0,
            false,
            false,
            8,
            null
         );
      }

      if (vec != null) {
         Vec3 vec2 = vec;
         WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE, render3DEvent, vec2, distance, ColorUtil.withAlpha(Color.CYAN, 40), false, 0, 16, null
         );
      }
   }

   public final void updateState() {
      bounds = null;
   }

   public final void applyVec(Vec3 vec2, double doubleVal) {
      vec = vec2;
      distance = doubleVal;
   }

   public final void updateStatePrimary() {
      vec = null;
   }

   public final void applyBlockPos(BlockPos pos, BlockPos pos2) {
      this.setBounds(AABB.encapsulatingFullBlocks(pos, pos2));
   }

   public final void updateStateSecondary() {
      boundsPrimary = null;
   }
}
