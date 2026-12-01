package zip.nebula.client.util.world;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.block.Blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class MutableBlockEntry {
   @JvmField
   public MutableBlockPos pos;
   @JvmField
   public BlockState state;

   public MutableBlockEntry(MutableBlockPos pos2, BlockState state2) {
      this.pos = pos2;
      this.state = state2;
   }

   public MutableBlockEntry(MutableBlockPos mutableBlockPos, BlockState blockState, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 1) != 0) {
         mutableBlockPos = new MutableBlockPos();
      }

      if ((idx & 2) != 0) {
         blockState = Blocks.AIR.defaultBlockState();
      }

      this(mutableBlockPos, blockState);
   }

   public final MutableBlockEntry set(int idx, int index, int offset, BlockState state2) {
      this.pos.set(idx, index, offset);
      this.state = state2;
      return this;
   }

   public final BlockPos getPos() {
      return this.pos;
   }

   public final BlockState getState() {
      return this.state;
   }

   public final BlockPos toImmutablePos() {
      return this.pos.immutable();
   }

   public MutableBlockEntry() {
      this(null, null, 3, null);
   }
}
