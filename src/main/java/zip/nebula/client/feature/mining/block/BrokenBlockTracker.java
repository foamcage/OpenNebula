package zip.nebula.client.feature.mining.block;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.HashSet;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;

import net.minecraft.core.BlockPos;
public final class BrokenBlockTracker {
   public final HashSet localBrokenPositions = new HashSet();
   public static final com.github.benmanes.caffeine.cache.Cache recentBrokenCache = Caffeine.newBuilder()
      .maximumSize(8192L)
      .expireAfterWrite(15L, TimeUnit.SECONDS)
      .build();

   public final boolean isBroken(BlockPos pos) {
      return this.localBrokenPositions.contains(pos) || recentBrokenCache.getIfPresent(pos) != null;
   }

   public final void markBroken(BlockPos pos) {
      BlockPos pos2 = pos.immutable();
      this.localBrokenPositions.add(pos2);
      recentBrokenCache.put(pos2, Unit.INSTANCE);
   }

}
