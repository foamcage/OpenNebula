package zip.nebula.client.feature.mining.powder;
import java.util.Objects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
public final class PowderBlockClassifier {
   public static final boolean isOpenOrWater(BlockState blockState) {
      return blockState.isAir() || Objects.equals(blockState.getBlock(), Blocks.WATER);
   }

   public static final boolean isSolidNonWeb(BlockState blockState) {
      return !isOpenOrWater(blockState) && !Objects.equals(blockState.getBlock(), Blocks.COBWEB);
   }

   public static final boolean isLava(BlockState blockState) {
      return Objects.equals(blockState.getBlock(), Blocks.LAVA);
   }
}
