package zip.nebula.client.feature.mining.vein.solver;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;
import net.minecraft.world.phys.Vec3;

import net.minecraft.core.BlockPos;
public final class VeinBreakSample {
   public final BlockPos blockPos;
   public final Vec3 vec;
   public final BlockPos blockPosPrimary;
   public final Vec3 vecPrimary;
   public final Vec3 vecSecondary;
   public final long timestamp;
   public final long timestampPrimary;
   public final List items;
   public final boolean enabled;

   public VeinBreakSample(
      BlockPos blockPos2, Vec3 vec2, BlockPos blockPosPrimary2, Vec3 vecPrimary2, Vec3 vecSecondary2, long timestamp2, long timestampPrimary2, List items2, boolean enabled2
   ) {
      this.blockPos = blockPos2;
      this.vec = vec2;
      this.blockPosPrimary = blockPosPrimary2;
      this.vecPrimary = vecPrimary2;
      this.vecSecondary = vecSecondary2;
      this.timestamp = timestamp2;
      this.timestampPrimary = timestampPrimary2;
      this.items = items2;
      this.enabled = enabled2;
   }

   public final BlockPos getBlockPos() {
      return this.blockPos;
   }

   public final Vec3 getVec() {
      return this.vec;
   }

   public final BlockPos getBlockPosPrimary() {
      return this.blockPosPrimary;
   }

   public final Vec3 getVecPrimary() {
      return this.vecPrimary;
   }

   public final Vec3 getVecSecondary() {
      return this.vecSecondary;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final long getTimestampPrimary() {
      return this.timestampPrimary;
   }

   public final List getItems() {
      return this.items;
   }
}
