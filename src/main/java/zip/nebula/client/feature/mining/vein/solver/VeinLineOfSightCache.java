package zip.nebula.client.feature.mining.vein.solver;

import java.util.Map.Entry;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.jvm.functions.Function1;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.core.MiningAimCandidate;
public final class VeinLineOfSightCache {
   public final ConcurrentHashMap eye = new ConcurrentHashMap();
   public static final int COUNT = 8;

   public final void resetState() {
      this.eye.clear();
   }

   public static final boolean matchesFunction(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean matchesBlockPos(BlockPos pos, AABB bounds, Entry entry) {
      VeinLineOfSightCache.Key key = (VeinLineOfSightCache.Key)entry.getKey();
      MiningAimCandidate value = (MiningAimCandidate)entry.getValue();
      return Objects.equals(key.getBlock(), pos)
         || bounds.contains(key.getEye())
         || bounds.clip(key.getEye(), value.getHitPoint()).isPresent();
   }

   public final void applyBlockPos(BlockPos pos) {
      AABB bounds = new AABB(pos).inflate(0.2);
      final kotlin.jvm.functions.Function1 captured1 = entry -> VeinLineOfSightCache.matchesBlockPos(pos, bounds, (java.util.Map.Entry) entry);
      this.eye.entrySet().removeIf(((java.util.function.Predicate) arg -> VeinLineOfSightCache.matchesFunction(captured1, arg)));
   }

   public final void applyVec(Vec3 vec, BlockPos pos, MiningAimCandidate miningAimCandidate) {
      this.eye.put(new VeinLineOfSightCache.Key(vec, pos), miningAimCandidate);
   }

   public final MiningAimCandidate resolveContextForVec(Vec3 vec, BlockPos pos) {
      return (MiningAimCandidate)this.eye.get(new VeinLineOfSightCache.Key(vec, pos));
   }

   public static final class Key {
      public final Vec3 eye;
      public final BlockPos block;

      public Key(Vec3 eye2, BlockPos block2) {
         this.eye = eye2;
         this.block = block2;
      }

      public final Vec3 getEye() {
         return this.eye;
      }

      public final BlockPos getBlock() {
         return this.block;
      }

      @Override
      public String toString() {
         return "Key(eye=" + this.eye + ", block=" + this.block + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.eye.hashCode();
         return idx * 31 + this.block.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VeinLineOfSightCache.Key)) {
            return false;
         } else {
            VeinLineOfSightCache.Key key = (VeinLineOfSightCache.Key)other;
            return (Objects.equals(this.eye, key.eye)) && (Objects.equals(this.block, key.block));
         }
      }
   }
}
