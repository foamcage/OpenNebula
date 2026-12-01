package zip.nebula.client.feature.mining.vein.solver;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;
import net.minecraft.world.phys.Vec3;

import net.minecraft.core.BlockPos;
public final class VeinStandSpot {
   public final BlockPos blockPos;
   public final Vec3 vec;
   public final List items;
   @JvmField
   public static final int COMPOSE_STABILITY = 8;

   public VeinStandSpot(BlockPos blockPos2, Vec3 vec2, List items2) {
      this.blockPos = blockPos2;
      this.vec = vec2;
      this.items = items2;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final Vec3 getVec() {
      return this.vec;
   }

   public final List getItems() {
      return this.items;
   }
}
